package es.cls.hds;
import java.io.File;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import java.util.regex.Pattern;
import org.jdom.Element;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.security.right.Actor;
import es.cls.core.security.right.RelationalRightManager;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.Filter;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.TableAPI;
import es.cls.core.sysobjects.TableMng;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.template.Template;
import es.cls.core.tools.ESException;
import es.cls.core.tools.StringUtil;
import es.cls.dms.dbo.mappings.DocumentTypePrivilegeDbo;
import es.cls.dms.service.DMSService;
import es.cls.prf.prfProfileAPI;
import es.cls.prf.prfTools;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import esnet.cls.sync.CFDispatcher;
import hdsext.hdsNodeRightExt;

/**
 * Title:        HDSTools
 * Description:  HDS Tools and SQL Tables
 * <br/>$Revision: 1.111 $
 * <br/>$Date: 2015/10/12 15:21:44 $
 */
public class hdsTools {
	static String NbOfRecordsPerDIFolder = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "NbOfRecordsPerDIFolder", "");
	
    public static final String _CodeTables  = "HDS";
    public static final String getServiceName() {
        String sReturn;
        if (getHDSService() != null) {
            sReturn = getHDSService().getServiceName();
        } else {
            sReturn = ServiceManager.serviceList.STR_HDS;
        }
        return sReturn;
    }

    public static final class Category {
        public static final String _sHDSNODE  = "HDSNODE";
        public static final String _sHDSDATA  = "HDSDATA";
        public static final String _sHDSGRP   = "HDSGRP";
    }

    public static final class infoReturn {
        public static final int _lOk           = 0;
        public static final int _lError        = -1;
        public static final int _lLocked       = -2;
        public static final int _lNoRight      = -3;
        public static final int _lRootElt      = -4;
        public static final int _lEventError   = -5;
        public static final int _lDoesNotExist = -6;
        public static final int _lErrNull      = -7;
    }
    /**
     * Construction d'un element de gestion d'erreur
     * @param mode 0: OK / 1:ERROR / 2:LOCKED / 3:NORIGHT / 4:ROOTELT / 5:EVENT / 6:DoesNotExist / 7:Null value
     * @param sMsgArg Message d'erreur associe.
     * @return un Element
     */
    public static final Element eltReturn(int mode, String sMsgArg) {
        String sMsg;
        String sLang;
        sLang = CurrentESSession.getPreferedUserLanguage();
        Element eltReturn;

        sMsg = "";
        eltReturn = new Element("ERROR");
        switch (mode) {
            case hdsTools.infoReturn._lOk:
                eltReturn.setText("OK");
            break;
            //case 1:
            case hdsTools.infoReturn._lError:
                eltReturn.setText("ERROR");
                sMsg = clsStaticData.getInstance().translate("UnexpectedError",sLang);
            break;
            //case 2:
            case hdsTools.infoReturn._lLocked:
                eltReturn.setText("LOCKED");
                sMsg = clsStaticData.getInstance().translate("LockedNode",sLang);
            break;
            //case 3:
            case hdsTools.infoReturn._lNoRight:
                eltReturn.setText("NORIGHT");
                sMsg = clsStaticData.getInstance().translate("NoRight",sLang);
            break;
            //case 4:
            case hdsTools.infoReturn._lRootElt:
                eltReturn.setText("ROOTELT");
                sMsg = clsStaticData.getInstance().translate("RootNode_NoActionAvailable",sLang);
            break;
            //case 5:
            case hdsTools.infoReturn._lEventError:
                eltReturn.setText("EVENT");
                sMsg = clsStaticData.getInstance().translate("EventError",sLang);
            break;
            case hdsTools.infoReturn._lDoesNotExist:
                eltReturn.setText("DOESNOTEXIST");
                sMsg = clsStaticData.getInstance().translate("DoesNotExist",sLang);
            break;
            case hdsTools.infoReturn._lErrNull:
                eltReturn.setText("NULL");
                sMsg = clsStaticData.getInstance().translate("NullValue",sLang);
            break;
        }
        if (sMsgArg != null && sMsgArg.length() > 0) {
            eltReturn.setAttribute("Message",ESATools.translate(sMsgArg));
        }
        else {
            eltReturn.setAttribute("Message",sMsg);
        }
        return eltReturn;
    }

    private static long _lRootId = -1;
    /**
     * Clean a String (trim)
     * @param sValue String to clean
     * @return Cleaned String
     */
    public static String cleanString(String sValue) {
        String sReturn;
        sReturn = sValue;
        if (sReturn != null) {
            sReturn = sReturn.trim();
        }
        return sReturn;
    }
    /**
     * Element to String
     * @param elt Element DOM a transformer
     * @return Chaine XML de l'element
     */
    public static String JDOMToXmlString(Element elt)  {
        return ESATools.jdomToXmlString(elt,false);
    }
    /**
     * Decoder les chaines pour SQL
     * @param sString
     * @return Chaine traitee
     */
    public static String decodeName(String sString) {
        String sReturn;
        StringUtil decodName;

        decodName = new StringUtil(sString);
        sReturn = decodName.replace("'","''");
        return sReturn;
    }
    /**
     * Obtenir un chemin complet a partir d'un chemin relatif
     * (relatif webapp)
     * @param sPath Chemin
     * @return Chemin complet
     */
    public static String getRelativePath(String sPath) {
        String sReturn;
        sReturn = sPath;
        if (sPath.startsWith("./") || sPath.startsWith(".\\")) {
            String sContextPath = clsStaticData.getContextPath();
            if (sContextPath.endsWith("/") || sContextPath.endsWith("\\")) {
                sReturn = sContextPath + sPath.substring(2);
            } else {
                sReturn = sContextPath + sPath.substring(1);
            }
        }
        return sReturn;
    }
    /**
     * Creer un repertoire s'il n'existe pas
     * (pour l'instant uniquement repertoire)
     * @param sPath Chemin (non relatif)
     * @return true / false
     */
    public static boolean createPath(String sPath) {
        boolean bReturn;
        bReturn = false;
        File dir = new File(sPath);
        if (!dir.isDirectory()) {
            if (dir.mkdirs()) {
                bReturn = true;
            }
        }
        return bReturn;
    }
    /**
     * Admin HDS
     * @param sUserCode Code utilisateur pour la base HDS
     * @param hdsParamsObj Obj param HDS
     * @return true/false
     */
    public static boolean isHdsAdmin(String sUserCode, hdsParams hdsParamsObj) {
        boolean bReturn;
        bReturn = clsStaticData.isAdmin(sUserCode) || hdsParamsObj.getAdminUserCode().equalsIgnoreCase(sUserCode);
        return bReturn;
    }
    /**
     * Obtenir l'identifiant du Root de l'arbo
     * @param sHdsDBName Nom base HDS
     * @return Id root
     */
    public static long getRootId(String sHdsDBName) {
        if (_lRootId == -1) {
            String strSQL;
            ResultSet rs;
            DBUtil dbHds;
            dbHds = null;
            rs = null;
            try {
                dbHds = new DBUtil(sHdsDBName);
                strSQL = "SELECT "
                        + hdsTools.T_HDSNODE.DKEY
                        + " FROM "
                        + hdsTools.T_HDSNODE.TableName
                        + " WHERE " + hdsTools.T_HDSNODE.FATHER_ID + " = ?"
                        + " AND " + hdsTools.T_HDSNODE.DFLTASSOCTYPE + " = ?"
                        + " AND " + hdsTools.T_HDSNODE.NODE_TYPE + " = ?"
                        + " AND " + hdsTools.T_HDSNODE.DATA_URI + " = ?"
                        + " AND " + hdsTools.T_HDSNODE.SKELETON + " = ?"
                        + " AND " + hdsTools.T_HDSNODE.TEMPLATE + " = ?";
                List<DBUtil.Field> lFieldsWhere = new ArrayList<DBUtil.Field>();
                lFieldsWhere.add(new DBUtil.Field( hdsTools.T_HDSNODE.FATHER_ID, -1, java.sql.Types.NUMERIC));
                lFieldsWhere.add(new DBUtil.Field( hdsTools.T_HDSNODE.DFLTASSOCTYPE, -1, java.sql.Types.NUMERIC));
                lFieldsWhere.add(new DBUtil.Field( hdsTools.T_HDSNODE.NODE_TYPE, -1, java.sql.Types.NUMERIC));
                lFieldsWhere.add(new DBUtil.Field( hdsTools.T_HDSNODE.DATA_URI, "-1"));
                lFieldsWhere.add(new DBUtil.Field( hdsTools.T_HDSNODE.SKELETON, "-1"));
                lFieldsWhere.add(new DBUtil.Field( hdsTools.T_HDSNODE.TEMPLATE, "-1"));
                rs = dbHds.execQueryPrepareStatement(hdsTools.T_HDSNODE.TableName, strSQL,lFieldsWhere);
                if (rs!=null && rs.next()) {
                    _lRootId = rs.getLong(1);
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                DBUtil.closeRS(rs);
                DBUtil.close(dbHds);
            }
        }
        return _lRootId;
    }
    /**
     * Vector des roles de l'utilisateur
     * @param sUsrCode Code utilisateur
     * @param iRoleKeyName 1 (RoleKey), 2 (RoleName)
     * @deprecated use the getListRoles method that return a list
     * @return Vector
     */
    public static Vector<String> getRoles(String sUsrCode, int iRoleKeyName) {

    	Vector<String> vectRoles;
    	vectRoles = new Vector<String>();
    	
    	if(CurrentESSession.getAttribute("dmsUserDefaultDepartment")!=null && !CurrentESSession.getUserCode().equals("admin")) {
    		try {
    			String dmsRole = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "defaultDMSRole", "DMS User");
				RoleAPI DMSRole = new RoleAPI(dmsRole);
				vectRoles.add(DMSRole.getRole().getRoleID()+"");
			} catch (ESException e) {
				e.printStackTrace();
			}
    		vectRoles.add(CurrentESSession.getAttribute("dmsUserDefaultDepartment").toString());
        	return vectRoles;
        }
    	
    	try {
    		Vector<RoleAPI> vectRolesApi;
    		UserAPI objUser;
    		RoleAPI objRole;
    		objUser = new UserAPI(sUsrCode);
    		vectRolesApi = objUser.getRoles();
    		for (int i=0;i<vectRolesApi.size();i++) {
    			objRole = vectRolesApi.get(i);
    			if (iRoleKeyName == 1) {
    				vectRoles.add(String.valueOf(objRole.getRole().getRoleID()));
    			} else if (iRoleKeyName == 2) {
    				vectRoles.add(objRole.getRole().getRoleName());
    			}
    		}
    	} catch (Exception e) {
    		e.printStackTrace();
    	}
    	return vectRoles;
    }
    /**
     * Vector des roles de l'utilisateur
     * @param sUsrCode Code utilisateur
     * @param iRoleKeyName 1 (RoleKey), 2 (RoleName)
     * @deprecated use the getListRoles method that return a list
     * @return Vector
     */
    public static Vector<String> getRolesDI(String sUsrCode, int iRoleKeyName) {
    	
    	Vector<String> vectRoles;
    	vectRoles = new Vector<String>();
    	vectRoles.add(CurrentESSession.getAttribute("dmsUserDIDepartmentId").toString());
//    	vectRoles.add(CurrentESSession.getAttribute("dmsUserDefaultDepartmentId").toString());
		return vectRoles;
    }
    /**
     * Vector des roles de l'utilisateur
     * @param sUsrCode Code utilisateur
     * @param iRoleKeyName 1 (RoleKey), 2 (RoleName)
     * @return Vector
     */
    public static List<String> getListRoles(String sUsrCode, int iRoleKeyName) {
    	
        List<String> lstRoles;
        lstRoles = new ArrayList<String>();
        
        if(CurrentESSession.getAttribute("dmsUserDefaultDepartment")!=null && !CurrentESSession.getUserCode().equals("admin")) {
        	try {
        		String dmsRole = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "defaultDMSRole", "DMS User");
				RoleAPI DMSRole = new RoleAPI(dmsRole);
				lstRoles.add(DMSRole.getRole().getRoleID()+"");
			} catch (ESException e) {
				e.printStackTrace();
			}
        	lstRoles.add(CurrentESSession.getAttribute("dmsUserDefaultDepartment").toString());
        	return lstRoles;
        }
        try {
            Vector<RoleAPI> vectRolesApi;
            UserAPI objUser;
            RoleAPI objRole;
            objUser = new UserAPI(sUsrCode);
            vectRolesApi = objUser.getRoles();
            for (int i=0;i<vectRolesApi.size();i++) {
                objRole = vectRolesApi.get(i);
                if (iRoleKeyName == 1) {
                	lstRoles.add(String.valueOf(objRole.getRole().getRoleID()));
                } else if (iRoleKeyName == 2) {
                	lstRoles.add(objRole.getRole().getRoleName());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lstRoles;
    }
    /**
     * Vector des roles de l'utilisateur
     * @param sUsrCode Code utilisateur
     * @param iRoleKeyName 1 (RoleKey), 2 (RoleName)
     * @return Vector
     */
    public static List<String> getListRolesDI(String sUsrCode, int iRoleKeyName) {
    	
    	List<String> lstRoles = new ArrayList<String>();
	 	CFDispatcher.setDefaultDMSDepartment();
		lstRoles.add(CurrentESSession.getAttribute("dmsUserDIDepartmentId").toString());
//		lstRoles.add(CurrentESSession.getAttribute("dmsUserDefaultDepartmentId").toString());
    	return lstRoles;
    }
    /**
     * Obtenir l'identifiant du role
     * @param sRoleName Code role
     * @return Identifiant du role
     */
    public static long getRoleDkey(String sRoleName) {
        long lRoleCode;

        lRoleCode = -1;
        try {
            RoleAPI objRole;
            objRole = new RoleAPI(sRoleName);
            lRoleCode = objRole.getRole().getRoleID();
        } catch (Exception e) {
            e.printStackTrace();
            clsStaticData.tra.info("Role doesn't exist : "  + sRoleName);
        }
        return lRoleCode;
    }
    /**
     * Obtenir le nom du role
     * @param lRoleKey identifiant role
     * @return Nom du role
     */
    public static String getRoleName(long lRoleKey) {
        String sRoleName;
        sRoleName = "";

        try {
            RoleAPI objRole;
            objRole = new RoleAPI(lRoleKey);
            sRoleName = objRole.getRole().getRoleName();
        } catch (Exception e) {
            e.printStackTrace();
            clsStaticData.tra.info("RoleId doesn't exist : "  + String.valueOf(lRoleKey));
        }

        return sRoleName;
    }
    /**
     * Obtenir l'identifiant de l'utilisateur
     * @param sUsrCode Code utilisateur
     * @return Identifiant utilisateur
     */
    public static long getUserDkey(String sUsrCode) {
        long lUserCode;
        lUserCode = -1;
        try {
            UserAPI objUser;
            objUser = new UserAPI(sUsrCode);
            lUserCode = objUser.getUser().getUserID();
        } catch (Exception e) {
            e.printStackTrace();
            clsStaticData.tra.info("User doesn't exist : "  + sUsrCode);
        }
        return lUserCode;
    }
    /**
     * Obtenir le nom de l'utilisateur
     * @param lUsrKey Identifiant utilisateur
     * @return Code utilisateur
     */
    public static String getUserName(long lUsrKey) {
        String sUserCode;
        sUserCode = "";
        try {
            UserAPI objUser;
            objUser = new UserAPI(lUsrKey);
            sUserCode = objUser.getUser().getUserCode();
        } catch (Exception e) {
            e.printStackTrace();
            clsStaticData.tra.info("UserId doesn't exist : "  + String.valueOf(lUsrKey));
        }
        return sUserCode;
    }
    /**
     * Verifier l'initialisation de la table de gestion des droits des noeuds
     * @param sHdsDBName base HDS
     * @return true / false
     */
    public static boolean verifInitHdsNodeRight(String sHdsDBName) {
        boolean bReturn;
        hdsNodeRight nodeRight = null;
        ResultSet rsInitRight = null;
        bReturn = false;

        DBUtil dbHds;
        dbHds = null;
        try {
            dbHds = new DBUtil(sHdsDBName);
            nodeRight = new hdsNodeRight(dbHds,null);
            rsInitRight = nodeRight.rsRight(-1,-1,-1);
            if (rsInitRight != null) {
                bReturn = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeRS(rsInitRight);
            if (nodeRight != null) {
                nodeRight.close();
            }
            DBUtil.close(dbHds);
        }

        return bReturn;
    }
    /**
     * Verifier l'initialisation de la table de gestion des droits des objets
     * @param sHdsDBName base HDS
     * @return true / false
     */
    public static boolean verifInitHdsObjectRight(String sHdsDBName) {
        boolean bReturn;
        hdsObjectRight objectRight;
        ResultSet rsInitRight = null;
        bReturn = false;

        DBUtil dbHds;
        dbHds = null;
        try {
            dbHds = new DBUtil(sHdsDBName);
            objectRight = new hdsObjectRight(dbHds.getDBName());
            rsInitRight = objectRight.rsRight(dbHds,"","","-1",-1,-1);
            if (rsInitRight != null) {
                bReturn = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeRS(rsInitRight);
            DBUtil.close(dbHds);
        }

        return bReturn;
    }
    /**
     * Verifier l'existence d'une table
     * @param sDBName Table DBName
     * @param sTableName Nom de la table (DBTable)
     * @return true/false
     */
    public static boolean existTable(String sDBName, String sTableName) {
//        boolean bReturn;
//        bReturn = false;
//
//        DBUtil dbData;
//        dbData = null;
//        String dbDataSchema = "";
//        try {
//            dbData = new DBUtil(sDBName);
//            bReturn = dbData.existDBTable(sDBName,sTableName);
//        } catch (Exception e) {
//            e.printStackTrace();
//        } finally {
//            DBUtil.close(dbData);
//        }
//        if (bReturn) {
//            clsStaticData.tra.debug("Table exists : " + sTableName);
//        } else {
//            clsStaticData.tra.info("Table doesn't exist : " + sTableName);
//        }
//        return bReturn;
        return true;
    }
    /**
     * Obtenir la liste de toutes bases HDS (pas de verif de droits)
     * @return Vector des noms de bases
     */
    public static Vector<String> getAllHDSDBs() {
        return getDBs(null,true);
    }
    /**
     * Obtenir la liste de toutes les bases
     * @return Vector des noms de bases
     */
    public static Vector<String> getAllDBs() {
        return getDBs(null,false);
    }
    /**
     * Obtenir la liste des bases pour un utilisateur
     * @param sUserCode Code utilisateur
     * @param bHDSDB Verify if HDSNODE table exist
     * @return Vector des noms de bases
     */
    private static Vector<String> getDBs(String sUserCode, boolean bHDSDB) {
        Vector<String> vectReturn, vectDBs;
        vectDBs = null;
        if (sUserCode == null) {
            DBUtil dbSys;
            ResultSet rs;
            dbSys = null;
            rs = null;
            try {
                String sQry;
                dbSys = new DBUtil();
                sQry = "SELECT DBNAME FROM CSDATABASES ORDER BY DBNAME";
                rs = dbSys.execQueryPrepareStatement("CSDATABASES", sQry, new ArrayList<DBUtil.Field>());
                if (rs != null) {
                    vectDBs = new Vector<String>();
                    while (rs.next()) {
                        vectDBs.add(rs.getString(1));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                DBUtil.closeRS(rs);
                DBUtil.close(dbSys);
            }
        } else {
            RelationalRightManager rightManager = new RelationalRightManager(
                    clsStaticData.dPortalDBName, ServiceManager.serviceList.STR_CORE, false);
            Actor actor = new Actor (Actor.ActorType.STR_USER, sUserCode);
            try {
                vectDBs = rightManager.getDBList(actor, null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        vectReturn = new Vector<String>();
        if (vectDBs != null && vectDBs.size() > 0) {
            String sDBName;
            for (int i = 0; i < vectDBs.size();i++) {
                sDBName = vectDBs.get(i);
                if (sDBName != null && !sDBName.equals("")) {
                    if (bHDSDB) {
                        DBUtil db = null;
                        try {
                            db = new DBUtil(sDBName);
                            if (db.existDBTable(db.getDBShema(), T_HDSNODE.TableName )) {
                                TableDesc tdesc = new TableDesc (sDBName,T_HDSNODE.TableName);

                                if (tdesc != null) {
                                    vectReturn.add(sDBName);
                                }
                            }
                        } catch (Exception e) {
                            clsStaticData.tra.debug("Test " + db.getDBName() + "." + T_HDSNODE.TableName + "[" + e.getMessage() + "]");
                        } finally {
                            DBUtil.close(db);
                        }
                    } else {
                        vectReturn.add(sDBName);
                    }
                }
            }
        }
        return vectReturn;
    }

    /**
     * Obtenir la liste des bases HDS de l'utilisateur connecte
     * @return Vector des noms de bases
     */
    public static Vector<String> getUserHDSDBs() {
        String sUserCode  = CurrentESSession.getUserCode();
        return getDBs(sUserCode,true);
    }
    /**
     * Obtenir la liste des bases de l'utilisateur connecte
     * @return Vector des noms de bases
     */
    public static Vector<String> getUserDBs() {
        String sUserCode  = CurrentESSession.getUserCode();
        return getDBs(sUserCode,false);
    }
    /**
     * Undeclare table in ES
     * (DELETE from CSTABLES)
     * @param sDBName Database name (in ES)
     * @param sTableName Table Name declaration
     * @return true / false
     */
    public static boolean undeclareTable(String sDBName, String sTableName) {
        boolean bReturn;
        TableAPI objTable;
        bReturn = false;
        try {
            TableMng objTableMng;
            // Table Object
            objTable = new TableAPI(sDBName,sTableName);

            objTableMng = new TableMng();
            // If exist => delete in CSTABLES
            bReturn = objTableMng.deleteTable(objTable);
        } catch (Exception e) {
            // No message to print
        }
        return bReturn;
    }
    
    public static String getNodeClauseRight(String sUsrCode) {
        return getNodeClauseRight(sUsrCode, null);
    }
    
    /**
     * SQL join on rights table
     * @param sUsrCode User Code 
     * @param fieldsWhere Field filter (pstmt)
     * @return Clause Where SQL
     */
    public static String getNodeClauseRight(String sUsrCode, List<DBUtil.Field> fieldsWhere) {
        String sSqlWhereRight = null;
        long lUserCode = -1;
        List<String> lstRoles = null;
        StringBuffer sqlWhereRightSb = null;
        
        lUserCode   = hdsTools.getUserDkey(sUsrCode);
        lstRoles    = hdsTools.getListRoles(sUsrCode, 1);
        sqlWhereRightSb = new StringBuffer();
        sqlWhereRightSb.append(" AND ((").append(hdsTools.T_HDSNODERIGHT.TableName).append(".").append(hdsTools.T_HDSNODERIGHT.ACTORID).append("=");
        if (fieldsWhere != null) {
            sqlWhereRightSb.append('?');
            fieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.ACTORID, lUserCode, java.sql.Types.NUMERIC));
        }
        else { 
            sqlWhereRightSb.append(String.valueOf(lUserCode));
        }
        sqlWhereRightSb.append(String.valueOf(" AND ")).append(hdsTools.T_HDSNODERIGHT.TableName).append(".").append(hdsTools.T_HDSNODERIGHT.ACTORTYPE).append(" = ");

        if (fieldsWhere != null) {
            sqlWhereRightSb.append('?');
            fieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.ACTORTYPE, hdsTools.ActorRight.lActorUser, java.sql.Types.NUMERIC));
        }
        else {    
            sqlWhereRightSb.append(String.valueOf(hdsTools.ActorRight.lActorUser));
        }
        sqlWhereRightSb.append(")");
        if (lstRoles != null) {
            for (int i = 0; i < lstRoles.size(); i++) {
                sqlWhereRightSb.append(" OR (").append(hdsTools.T_HDSNODERIGHT.TableName).append(".").append(hdsTools.T_HDSNODERIGHT.ACTORID).append(" = ");

                if (fieldsWhere != null) {
                    sqlWhereRightSb.append('?');
                    fieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.ACTORID, Long.parseLong(lstRoles.get(i)), java.sql.Types.NUMERIC));
                }
                else { 
                    sqlWhereRightSb.append(String.valueOf(lstRoles.get(i)));
                }
                sqlWhereRightSb.append(" AND ").append(hdsTools.T_HDSNODERIGHT.TableName).append(".").append(hdsTools.T_HDSNODERIGHT.ACTORTYPE).append(" = ");

                if (fieldsWhere != null) {
                    sqlWhereRightSb.append('?');
                    fieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.ACTORTYPE, hdsTools.ActorRight.lActorRole, java.sql.Types.NUMERIC));
                }
                else {
                    sqlWhereRightSb.append(String.valueOf(hdsTools.ActorRight.lActorRole));
                } 
                
                sqlWhereRightSb.append(")");
            }
        }
        sqlWhereRightSb.append(")");
        sSqlWhereRight = sqlWhereRightSb.toString();
        return sSqlWhereRight;
    }
    /**
     * SQL join on rights table
     * @param sUsrCode User Code 
     * @param fieldsWhere Field filter (pstmt)
     * @return Clause Where SQL
     */
    public static String getNodeClauseRightDI(String sUsrCode, List<DBUtil.Field> fieldsWhere) {
    	String sSqlWhereRight = null;
    	long lUserCode = -1;
    	List<String> lstRoles = null;
    	StringBuffer sqlWhereRightSb = null;
    	
    	lUserCode   = hdsTools.getUserDkey(sUsrCode);
    	lstRoles    = hdsTools.getListRolesDI(sUsrCode, 1);
    	sqlWhereRightSb = new StringBuffer();
    	sqlWhereRightSb.append(" AND ((").append(hdsTools.T_HDSNODERIGHT.TableName).append(".").append(hdsTools.T_HDSNODERIGHT.ACTORID).append("=");
    	if (fieldsWhere != null) {
    		sqlWhereRightSb.append('?');
    		fieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.ACTORID, lUserCode, java.sql.Types.NUMERIC));
    	}
    	else { 
    		sqlWhereRightSb.append(String.valueOf(lUserCode));
    	}
    	sqlWhereRightSb.append(String.valueOf(" AND ")).append(hdsTools.T_HDSNODERIGHT.TableName).append(".").append(hdsTools.T_HDSNODERIGHT.ACTORTYPE).append(" = ");
    	
    	if (fieldsWhere != null) {
    		sqlWhereRightSb.append('?');
    		fieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.ACTORTYPE, hdsTools.ActorRight.lActorUser, java.sql.Types.NUMERIC));
    	}
    	else {    
    		sqlWhereRightSb.append(String.valueOf(hdsTools.ActorRight.lActorUser));
    	}
    	sqlWhereRightSb.append(")");
    	if (lstRoles != null) {
    		for (int i = 0; i < lstRoles.size(); i++) {
    			sqlWhereRightSb.append(" OR (").append(hdsTools.T_HDSNODERIGHT.TableName).append(".").append(hdsTools.T_HDSNODERIGHT.ACTORID).append(" = ");
    			
    			if (fieldsWhere != null) {
    				sqlWhereRightSb.append('?');
    				fieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.ACTORID, Long.parseLong(lstRoles.get(i)), java.sql.Types.NUMERIC));
    			}
    			else { 
    				sqlWhereRightSb.append(String.valueOf(lstRoles.get(i)));
    			}
    			sqlWhereRightSb.append(" AND ").append(hdsTools.T_HDSNODERIGHT.TableName).append(".").append(hdsTools.T_HDSNODERIGHT.ACTORTYPE).append(" = ");
    			
    			if (fieldsWhere != null) {
    				sqlWhereRightSb.append('?');
    				fieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.ACTORTYPE, hdsTools.ActorRight.lActorRole, java.sql.Types.NUMERIC));
    			}
    			else {
    				sqlWhereRightSb.append(String.valueOf(hdsTools.ActorRight.lActorRole));
    			} 
    			
    			sqlWhereRightSb.append(")");
    		}
    	}
    	sqlWhereRightSb.append(")");
    	sSqlWhereRight = sqlWhereRightSb.toString();
    	return sSqlWhereRight;
    }
    /**
     * SQL join on rights table
     * @param sUsrCode User Code 
     * @param fieldsWhere Field filter (pstmt)
     * @deprecated use getNodeClauseRight that take the fieldsWhere as a list argument
     * @return Clause Where SQL
     */
    public static String getNodeClauseRight(String sUsrCode, Vector<DBUtil.Field> fieldsWhere) {
        String sSqlWhereRight = "";
        long lUserCode;
        Vector<String> vectRoles;

        lUserCode = -1;
        vectRoles = null;

        lUserCode = hdsTools.getUserDkey(sUsrCode);
        vectRoles = hdsTools.getRoles(sUsrCode,1);
        
        if(fieldsWhere != null && fieldsWhere.size() > 0) {
        	String where = "";
        	sSqlWhereRight += " AND (";
        	for (DBUtil.Field field : fieldsWhere) {
        		if(!where.isEmpty())
        			where += " or ";
        		where += " lower(" + field.getName() + ") like ? ";
			}
        	if(where.isEmpty()) {
        		where = "1=1";
        	}
        	sSqlWhereRight += where+") ";
        }
        
        sSqlWhereRight += " AND (("
                + hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.ACTORID
                + "=";
        if (fieldsWhere != null) {
            sSqlWhereRight +='?';
            fieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.ACTORID, lUserCode, java.sql.Types.NUMERIC));
        }
        else { 
            sSqlWhereRight += String.valueOf(lUserCode);
        }               
                
        sSqlWhereRight += " AND "
                + hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.ACTORTYPE
                + " = ";
                
       if (fieldsWhere != null) {
           sSqlWhereRight +='?';
           fieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.ACTORTYPE, hdsTools.ActorRight.lActorUser, java.sql.Types.NUMERIC));
       }
       else {                
           sSqlWhereRight += String.valueOf(hdsTools.ActorRight.lActorUser);
       }        
                
       sSqlWhereRight += ")";
        // Clause des droits et roles
        if (vectRoles != null) {
            for (int i = 0; i < vectRoles.size(); i++) {
                sSqlWhereRight +=   " OR (";
                sSqlWhereRight +=   hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.ACTORID;
                sSqlWhereRight +=   "=";
                
                if (fieldsWhere != null) {
                    sSqlWhereRight +='?';
                    fieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.ACTORID, Long.parseLong(vectRoles.get(i)), java.sql.Types.NUMERIC));
                }
                else {                
                    sSqlWhereRight += String.valueOf(vectRoles.get(i));
                }                  
                
                sSqlWhereRight +=   " AND ";
                sSqlWhereRight +=   hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.ACTORTYPE;
                sSqlWhereRight +=   "=";
                
                if (fieldsWhere != null) {
                    sSqlWhereRight +='?';
                    fieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODERIGHT.TableName + "." + hdsTools.T_HDSNODERIGHT.ACTORTYPE, hdsTools.ActorRight.lActorRole, java.sql.Types.NUMERIC));
                }
                else {                
                    sSqlWhereRight += String.valueOf(hdsTools.ActorRight.lActorRole);
                } 
                
                sSqlWhereRight +=   ")";
            }
        }
        sSqlWhereRight += ")";
        return sSqlWhereRight;
    }
    /**
     * Obtenir la clause SQL pour jointure sur les droits
     * @param sUsrCode Code utilisateur
     * @return Clause Where SQL
     */
    public static String getObjectClauseRight(String sUsrCode) {
        return getObjectClauseRight(sUsrCode, new ArrayList<DBUtil.Field>());
    }
    /**
     * Obtenir la clause SQL pour jointure sur les droits
     * @param sUsrCode Code utilisateur
     * @param vFieldsWhere
     * @deprecated use getObjectClauseRight that take String , List as parameter
     * @return Clause Where SQL
     */
    public static String getObjectClauseRight(String sUsrCode, Vector<DBUtil.Field> vFieldsWhere) {
    	return getObjectClauseRight(sUsrCode , (List<DBUtil.Field>)vFieldsWhere);
    }
    /**
     * Obtenir la clause SQL pour jointure sur les droits
     * @param sUsrCode Code utilisateur
     * @param vFieldsWhere
     * @return Clause Where SQL
     */
    public static String getObjectClauseRight(String sUsrCode, List<DBUtil.Field> vFieldsWhere) {
        String sSqlWhereRight;
        long lUserCode;
        Vector<String> vectRoles;

        lUserCode = -1;
        vectRoles = null;
        lUserCode = hdsTools.getUserDkey(sUsrCode);
        vectRoles = hdsTools.getRoles(sUsrCode,1);
        sSqlWhereRight = " AND (("
                + hdsTools.T_HDSOBJECTRIGHT.TableName
                + "." + hdsTools.T_HDSOBJECTRIGHT.ACTORTYPE
                + " = ?"
                + " AND "
                + hdsTools.T_HDSOBJECTRIGHT.TableName
                + "." + hdsTools.T_HDSOBJECTRIGHT.ACTORID
                + " = ?"
                + ")";
        vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSOBJECTRIGHT.TableName
                                           + "." + hdsTools.T_HDSOBJECTRIGHT.ACTORTYPE,hdsTools.ActorRight.lActorUser,java.sql.Types.NUMERIC));
        vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSOBJECTRIGHT.TableName
                                          + "." + hdsTools.T_HDSOBJECTRIGHT.ACTORID,lUserCode,java.sql.Types.NUMERIC));

        
        // Clause des droits et roles
        if (vectRoles != null) {
            for (int i = 0; i < vectRoles.size(); i++) {
                sSqlWhereRight +=   " OR (";
                sSqlWhereRight +=   hdsTools.T_HDSOBJECTRIGHT.TableName
                                + "." + hdsTools.T_HDSOBJECTRIGHT.ACTORTYPE;
                sSqlWhereRight +=   " = ?";
                sSqlWhereRight +=   " AND ";
                sSqlWhereRight +=   hdsTools.T_HDSOBJECTRIGHT.TableName
                                + "." + hdsTools.T_HDSOBJECTRIGHT.ACTORID;
                sSqlWhereRight +=   " = ?";
                sSqlWhereRight +=   ")";
                vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSOBJECTRIGHT.TableName
                                                  + "." + hdsTools.T_HDSOBJECTRIGHT.ACTORTYPE,hdsTools.ActorRight.lActorRole,java.sql.Types.NUMERIC));
                vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSOBJECTRIGHT.TableName
                                                  + "." + hdsTools.T_HDSOBJECTRIGHT.ACTORID,vectRoles.get(i),java.sql.Types.NUMERIC));
            }
        }
        sSqlWhereRight += ")";
        return sSqlWhereRight;
    }
    /**
     * Obtenir la clause SQL pour jointure sur les droits
     * @param sUsrCode Code utilisateur
     * @param vFieldsWhere
     * @return Clause Where SQL
     */
    public static String getObjectClauseRightDI(String sUsrCode, List<DBUtil.Field> vFieldsWhere) {
    	String sSqlWhereRight;
    	long lUserCode;
    	Vector<String> vectRoles;
    	
    	lUserCode = -1;
    	vectRoles = null;
    	lUserCode = hdsTools.getUserDkey(sUsrCode);
    	vectRoles = hdsTools.getRolesDI(sUsrCode,1);
    	sSqlWhereRight = " AND (("
    			+ hdsTools.T_HDSOBJECTRIGHT.TableName
    			+ "." + hdsTools.T_HDSOBJECTRIGHT.ACTORTYPE
    			+ " = ?"
    			+ " AND "
    			+ hdsTools.T_HDSOBJECTRIGHT.TableName
    			+ "." + hdsTools.T_HDSOBJECTRIGHT.ACTORID
    			+ " = ?"
    			+ ")";
    	vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSOBJECTRIGHT.TableName
    			+ "." + hdsTools.T_HDSOBJECTRIGHT.ACTORTYPE,hdsTools.ActorRight.lActorUser,java.sql.Types.NUMERIC));
    	vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSOBJECTRIGHT.TableName
    			+ "." + hdsTools.T_HDSOBJECTRIGHT.ACTORID,lUserCode,java.sql.Types.NUMERIC));
    	
    	
    	// Clause des droits et roles
    	if (vectRoles != null) {
    		for (int i = 0; i < vectRoles.size(); i++) {
    			sSqlWhereRight +=   " OR (";
    			sSqlWhereRight +=   hdsTools.T_HDSOBJECTRIGHT.TableName
    					+ "." + hdsTools.T_HDSOBJECTRIGHT.ACTORTYPE;
    			sSqlWhereRight +=   " = ?";
    			sSqlWhereRight +=   " AND ";
    			sSqlWhereRight +=   hdsTools.T_HDSOBJECTRIGHT.TableName
    					+ "." + hdsTools.T_HDSOBJECTRIGHT.ACTORID;
    			sSqlWhereRight +=   " = ?";
    			sSqlWhereRight +=   ")";
    			vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSOBJECTRIGHT.TableName
    					+ "." + hdsTools.T_HDSOBJECTRIGHT.ACTORTYPE,hdsTools.ActorRight.lActorRole,java.sql.Types.NUMERIC));
    			vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSOBJECTRIGHT.TableName
    					+ "." + hdsTools.T_HDSOBJECTRIGHT.ACTORID,vectRoles.get(i),java.sql.Types.NUMERIC));
    		}
    	}
    	sSqlWhereRight += ")";
    	return sSqlWhereRight;
    }
    /**
     * verify and get profile of object
     * @param sObjectURI Object URI
     * @param sPrfURI Profile URI to verify
     * @return Profile URI
     */
    public static String verifyPrfURI(String sObjectURI, String sPrfURI) {
        String sReturn = sPrfURI;
        if (sObjectURI != null && sObjectURI.length() > 0) {
            if (sPrfURI == null || sPrfURI.length() == 0) {
                ESDB uriObject;
                try {
                    uriObject = (ESDB)URISolver.resolve(sObjectURI);
                    prfProfileAPI objPrf = prfTools.getProfile(prfTools.getPRFService().getPrfDBName(), uriObject);
                    if (objPrf != null) {
                        sReturn = objPrf.toURI().toString();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return sReturn;
    }
    /*********************************************************************************/
    /*********************************************************************************/
    /*********************************************************************************/
    /*********************************************************************************/
    /**
     * get indice of first right field
     * @param hdsParamsObj
     * @return 9 or 10
     * @see es.cls.hds.hdsTools Method(getSQLQryNodesChildren)
     */
    public static int getSQLQryNodesChildrenRightsIndice(hdsParams hdsParamsObj) {
        int iReturn = 9;
        if (hdsParamsObj.getRightNodeRef()) {
            iReturn = 10;
        }
        return iReturn;
    }
    /**
     * get sql query to get children nodes
     * @param hdsParamsObj parameters class
     * @param lParentId parent identifier
     * @param bShared shared nodes
     * @param bDefaultRight default right value
     * @param bNodeSortAsc ascending sort
     * @param sNodeSortArg field sort
     * @param sSqlWhereRight SQL where
     * @param vFieldsWhere
     * @return SQL query
     * @see es.cls.hds.hdsTools Method(getSQLQryNodesChildrenRightsIndice)
     */
    public static String getSQLQryNodesChildren(hdsParams hdsParamsObj,
            long lParentId,
            boolean bShared,
            boolean bDefaultRight,
            boolean bNodeSortAsc,
            String sNodeSortArg,
            String sSqlWhereRight,
            List<DBUtil.Field> lFieldsWhere) {
    	return getSQLQryNodesChildren(hdsParamsObj, lParentId, bShared, bDefaultRight, bNodeSortAsc, sNodeSortArg, sSqlWhereRight, lFieldsWhere, new Vector()) ;
    }
    public static String getSQLQryNodesChildren(hdsParams hdsParamsObj,
                                                long lParentId,
                                                boolean bShared,
                                                boolean bDefaultRight,
                                                boolean bNodeSortAsc,
                                                String sNodeSortArg,
                                                String sSqlWhereRight,
                                                List<DBUtil.Field> lFieldsWhere,
                                                Vector<DBUtil.Field> vSearchWhere) {
        String sReturn,sDfltRight;

        sReturn = "";
        if (bDefaultRight) {
            sDfltRight = ", 1, 1, 1, 1, 1, 1, 1, 1";//, 1, 1";
            sReturn += "SELECT -1 AS DKEYCOUNT"
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.DKEY
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.NAME
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.DFLTASSOCTYPE
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.NODE_TYPE
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.DATA_URI
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.SKELETON
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.TEMPLATE;
            if (hdsParamsObj.getRightNodeRef()) {
                sReturn += ", " + hdsTools.T_HDSNODE.TableName
                        + "." + hdsTools.T_HDSNODE.NODEREFID;
            }
            sReturn += sDfltRight;
            if (bShared) {
                sReturn += ", " + hdsTools.T_HDSNODELST.TableName
                    + "." + hdsTools.T_HDSNODELST.NUMORDER;
            }
            sReturn += " FROM " + hdsTools.T_HDSNODE.TableName;
            if (bShared) {
                sReturn +=  ", " + hdsTools.T_HDSNODELST.TableName;
            }
            sReturn += " WHERE ";
            if (bShared) {
                sReturn += hdsTools.T_HDSNODELST.TableName
                        + "." + hdsTools.T_HDSNODELST.FATHER_ID
                        + " = ?"
                        + " AND "
                        + hdsTools.T_HDSNODELST.TableName
                        + "." + hdsTools.T_HDSNODELST.NODE_ID
                        + " = "
                        + hdsTools.T_HDSNODE.TableName
                        + "." + hdsTools.T_HDSNODE.DKEY;
                lFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODELST.TableName
                                                  + "." + hdsTools.T_HDSNODELST.FATHER_ID,lParentId,java.sql.Types.NUMERIC));
            }
            else {
                sReturn += hdsTools.T_HDSNODE.TableName
                        + "." + hdsTools.T_HDSNODE.FATHER_ID
                        + " = ?";
                lFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODE.TableName
                                                  + "." + hdsTools.T_HDSNODE.FATHER_ID,lParentId,java.sql.Types.NUMERIC));
            }
            if(vSearchWhere.size() > 0 ) {
            	String where = "";
            	sReturn += " AND (";
            	for (DBUtil.Field field : vSearchWhere) {
            		if(!where.isEmpty()) {
            			where += " or ";
            		}
            		where += " lower(" + field.getName() + ") like ? ";
                    lFieldsWhere.add(field);
            	}
            	if(where.isEmpty()) {
            		where = "1=1";
            	}
            	sReturn += where + ") ";
            }
            sReturn += " UNION ";
        }
        sReturn += "SELECT "
                + "COUNT(" + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.DKEY + ") AS DKEYCOUNT"
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.DKEY
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.NAME
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.DFLTASSOCTYPE
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.NODE_TYPE
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.DATA_URI
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.SKELETON
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.TEMPLATE;
        if (hdsParamsObj.getRightNodeRef()) {
            sReturn += ", " + hdsTools.T_HDSNODE.TableName
                    + "." + hdsTools.T_HDSNODE.NODEREFID;
        }
        sReturn += ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                + "." + hdsTools.T_HDSNODERIGHT._0_READ + ")"
                + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                + "." + hdsTools.T_HDSNODERIGHT._1_WRITE + ")"
                + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                + "." + hdsTools.T_HDSNODERIGHT._2_LKNODE + ")"
                + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                + "." + hdsTools.T_HDSNODERIGHT._3_LKOBJ + ")"
                + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                + "." + hdsTools.T_HDSNODERIGHT._4_MOVE + ")"
                + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                + "." + hdsTools.T_HDSNODERIGHT._5_COPY + ")"
                + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                + "." + hdsTools.T_HDSNODERIGHT._6_DEL + ")"
                + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                + "." + hdsTools.T_HDSNODERIGHT._7_MNGRIGHTS + ")";
                //+ ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                //+ "." + hdsTools.T_HDSNODERIGHT.RIGHT8 + ")"
                //+ ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                //+ "." + hdsTools.T_HDSNODERIGHT.RIGHT9 + ")";
        if (bShared) {
            sReturn += ", " + hdsTools.T_HDSNODELST.TableName
                + "." + hdsTools.T_HDSNODELST.NUMORDER;
        }
        sReturn += " FROM " + hdsTools.T_HDSNODE.TableName
                + ", " + hdsTools.T_HDSNODERIGHT.TableName;
        if (bShared) {
            sReturn +=  ", " + hdsTools.T_HDSNODELST.TableName;
        }
        sReturn += " WHERE ";
        if (bShared) {
            sReturn += hdsTools.T_HDSNODELST.TableName
                    + "." + hdsTools.T_HDSNODELST.FATHER_ID
                    + " = ?"
                    + " AND "
                    + hdsTools.T_HDSNODELST.TableName
                    + "." + hdsTools.T_HDSNODELST.NODE_ID
                    + " = "
                    + hdsTools.T_HDSNODE.TableName
                    + "." + hdsTools.T_HDSNODE.DKEY;
            lFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODELST.TableName
                                              + "." + hdsTools.T_HDSNODELST.FATHER_ID,lParentId,java.sql.Types.NUMERIC));
        }
        else {
            sReturn += hdsTools.T_HDSNODE.TableName
                    + "." + hdsTools.T_HDSNODE.FATHER_ID
                    + " = ?";
            lFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODE.TableName
                                              + "." + hdsTools.T_HDSNODE.FATHER_ID,lParentId,java.sql.Types.NUMERIC));
        }
        sReturn += " AND (("
            + hdsTools.T_HDSNODERIGHT.TableName
            + "." + hdsTools.T_HDSNODERIGHT.NODEID
            + " = "
            + hdsTools.T_HDSNODE.TableName
            + "." + hdsTools.T_HDSNODE.DKEY
            + ")";
        if (hdsParamsObj.getRightNodeRef()) {
            sReturn += " OR ("
                 + hdsTools.T_HDSNODERIGHT.TableName
                 + "." + hdsTools.T_HDSNODERIGHT.NODEID
                 + " = "
                 + hdsTools.T_HDSNODE.TableName
                 + "." + hdsTools.T_HDSNODE.NODEREFID
                 + ")";
        }
        sReturn += ")";
        sReturn += sSqlWhereRight;
        sReturn += " GROUP BY " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.DKEY
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.NAME
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.DFLTASSOCTYPE
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.NODE_TYPE
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.DATA_URI
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.SKELETON
                + ", " + hdsTools.T_HDSNODE.TableName
                + "." + hdsTools.T_HDSNODE.TEMPLATE;
        if (hdsParamsObj.getRightNodeRef()) {
            sReturn += ", " + hdsTools.T_HDSNODE.TableName
                    + "." + hdsTools.T_HDSNODE.NODEREFID;

        }
        if (bShared) {
            sReturn += ", " + hdsTools.T_HDSNODELST.TableName
                    + "." + hdsTools.T_HDSNODELST.NUMORDER;
        }
        if (bShared) {
            if (hdsParamsObj.getRightNodeRef()) {
                sReturn += " ORDER BY 18 ASC, 1 DESC"; // Numero de colonne NumOrder
            } else {
                sReturn += " ORDER BY 17 ASC, 1 DESC"; // Numero de colonne NumOrder
            }
        } else {
            String sOrder,sSortNum;
            sOrder = " DESC";
            sSortNum = "2";
            if(bNodeSortAsc) {
                sOrder = " ASC";
            }
            if (sNodeSortArg.equalsIgnoreCase(hdsTools.T_HDSNODE.NAME) || sNodeSortArg.endsWith("."+hdsTools.T_HDSNODE.NAME)) {
                sSortNum = "3";
            }
            else if (sNodeSortArg.equalsIgnoreCase(hdsTools.T_HDSNODE.DFLTASSOCTYPE) || sNodeSortArg.endsWith("."+hdsTools.T_HDSNODE.DFLTASSOCTYPE)) {
                sSortNum = "4";
            }
            else if (sNodeSortArg.equalsIgnoreCase(hdsTools.T_HDSNODE.NODE_TYPE) || sNodeSortArg.endsWith("."+hdsTools.T_HDSNODE.NODE_TYPE)) {
                sSortNum = "5";
            }
            else if (sNodeSortArg.equalsIgnoreCase(hdsTools.T_HDSNODE.DATA_URI) || sNodeSortArg.endsWith("."+hdsTools.T_HDSNODE.DATA_URI)) {
                sSortNum = "6";
            }
            else if (sNodeSortArg.equalsIgnoreCase(hdsTools.T_HDSNODE.SKELETON) || sNodeSortArg.endsWith("."+hdsTools.T_HDSNODE.SKELETON)) {
                sSortNum = "7";
            }
            else if (sNodeSortArg.equalsIgnoreCase(hdsTools.T_HDSNODE.TEMPLATE) || sNodeSortArg.endsWith("."+hdsTools.T_HDSNODE.TEMPLATE)) {
                sSortNum = "8";
            }
            sReturn += " ORDER BY " + sSortNum + " " + sOrder;
            if (sSortNum.equals("2")) {
                sReturn += ", 1 DESC";
            }
            else {
                sReturn += ", 2 ASC, 1 DESC";
            }
        }
        return sReturn;
    }
    /**
     * truncate filter on label
     * @param sTruncNameValue truncate label
     * @return SQL WHERE
     */
    public static String getTruncNameObjLstLbl(String sTruncNameValue) {
        String sTruncNameQry = "";
        if (sTruncNameValue != null  && sTruncNameValue.length() > 0) {
            if (!sTruncNameValue.endsWith("%")) {
            	sTruncNameValue = sTruncNameValue+"%";
            }
            if (!sTruncNameValue.startsWith("%")) {
            	sTruncNameValue = "%"+sTruncNameValue;
            }
            sTruncNameQry = " AND " + hdsTools.T_HDSDATALST.NAME + " LIKE '" + sTruncNameValue + "'";
            try {
                clsParams.checkQuery(hdsTools.getHDSService().getHdsDBName(),hdsTools.T_HDSDATALST.TableName, "query", sTruncNameQry);
            } catch (Exception e) {
                sTruncNameQry = "";
                clsStaticData.tra.error(e.getMessage(),e);
            }
        }
        return sTruncNameQry;
    }
    /**
     * truncate filter on label
     * @param sTruncNameValue truncate label
     * @param vFieldsWhere
     * @return SQL WHERE
     */
    public static String getTruncNameObjLstLbl(String sTruncNameValue,List<DBUtil.Field> vFieldsWhere) {
        String sTruncNameQry = "";
        if (sTruncNameValue != null  && sTruncNameValue.length() > 0) {
            if (!sTruncNameValue.endsWith("%")) {
                sTruncNameValue = sTruncNameValue+"%";
            }
            if (!sTruncNameValue.startsWith("%")) {
                sTruncNameValue = "%"+sTruncNameValue;
            }
            sTruncNameQry = " AND " + hdsTools.T_HDSDATALST.NAME + " LIKE ?";
            vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSDATALST.NAME,sTruncNameValue));
        }
        return sTruncNameQry;
    }
    /**
     * get indice of first right field
     * @return 11
     * @see es.cls.hds.hdsTools Method(getSQLQryElementsChildren)
     */
    public static int getSQLQryElementsChildrenRightsIndice() {
        return 11;
    }
    /**
     * SQL query to get elements children
     * @param lNodeId parent node id
     * @param bDefaultRight default right
     * @param bObjSortAsc ascending sort or not
     * @param sObjSortArg sort field name
     * @param sTruncNameValue element label truncated or null
     * @param sSqlWhereRight WHERE right
     * @param vFieldsWhere
     * @return SQL Query
     * @see es.cls.hds.hdsTools Method(getSQLQryElementsChildrenRightsIndice)
     */
    public static String getSQLQryElementsChildren(long lNodeId, boolean bDefaultRight, boolean bObjSortAsc, String sObjSortArg, String sTruncNameValue,String sSqlWhereRight,List<DBUtil.Field> vFieldsWhere) {
        String sReturn,sDfltRight;
        String sTruncNameQry = hdsTools.getTruncNameObjLstLbl(sTruncNameValue,vFieldsWhere);
        sReturn = "";
        DBUtil dbUtil = null;
        hdsNodeRightExt nodeRight = null;
		try 
		{
			dbUtil = new DBUtil(DMSService.DBName);
			nodeRight = new hdsNodeRightExt(dbUtil, null);
            if (bDefaultRight) {
                sDfltRight = ", 1, 1, 1, 1, 1, 1";//, 1, 1", 1, 1";
                sReturn += "SELECT -1 AS DKEYCOUNT"
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DKEY
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.SRVPRFDB
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.PRFCODE
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.OBJ_DKEY
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.NAME
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DATECREAT
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DATEMODIF
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.NUMORDER
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.USERCREAT;
                sReturn += sDfltRight;
                sReturn += " FROM " + hdsTools.T_HDSDATALST.TableName;
                sReturn += " WHERE ";
                sReturn += hdsTools.T_HDSDATALST.TableName
                        + "." + hdsTools.T_HDSDATALST.NODE_ID
                        + " = ?"
                        + sTruncNameQry;
                sReturn += " UNION ";
                vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSDATALST.TableName
                                                  + "." + hdsTools.T_HDSDATALST.NODE_ID,lNodeId,java.sql.Types.NUMERIC));
            }
            sReturn += "SELECT "
                    + "COUNT(" + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DKEY + ") AS DKEYCOUNT"
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DKEY
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.SRVPRFDB
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.PRFCODE
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.OBJ_DKEY
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.NAME
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DATECREAT
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DATEMODIF
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.NUMORDER
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.USERCREAT;
            sReturn += ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                    + "." + hdsTools.T_HDSNODERIGHT._0_READ + ")"
                    + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                    + "." + hdsTools.T_HDSNODERIGHT._1_WRITE + ")"
                    + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                    + "." + hdsTools.T_HDSNODERIGHT._2_LKNODE + ")"//_2_MOVE ss
                    + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                    + "." + hdsTools.T_HDSNODERIGHT._3_LKOBJ + ")"
                    + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                    + "." + hdsTools.T_HDSNODERIGHT._4_MOVE + ")"
                    + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                    + "." + hdsTools.T_HDSNODERIGHT._5_COPY + ")";
                    //+ ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                    //+ "." + hdsTools.T_HDSNODERIGHT._6_RIGHT + ")"
                    //+ ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                    //+ "." + hdsTools.T_HDSNODERIGHT._7_RIGHT + ")"
                    //+ ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                    //+ "." + hdsTools.T_HDSNODERIGHT._8_RIGHT + ")"
                    //+ ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                    //+ "." + hdsTools.T_HDSNODERIGHT._9_RIGHT + ")";
            sReturn += " FROM " + hdsTools.T_HDSDATALST.TableName
                    + ", " + hdsTools.T_HDSNODERIGHT.TableName;
            sReturn += " WHERE ";
            sReturn += hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.NODE_ID
                    + " = ?"
                    + sTruncNameQry;
            vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSDATALST.TableName
                                              + "." + hdsTools.T_HDSDATALST.NODE_ID,lNodeId,java.sql.Types.NUMERIC));
            sReturn += " AND " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.NODE_ID
                    + " = "+hdsTools.T_HDSNODERIGHT.TableName+ "." +hdsTools.T_HDSNODERIGHT.NODEID;
            
	        if(!nodeRight.getArrayRightsDI(String.valueOf(lNodeId), false)[9])
	        {
	       		sReturn += " AND ( HDSDATALST." +  hdsTools.T_HDSDATALST.CREATED_BY_DEPT
	       				+ " = '" + CurrentESSession.getAttribute("dmsUserDIDepartmentId") 
	       				+ "' OR HDSDATALST." + hdsTools.T_HDSDATALST.CREATED_BY_DEPT + " IS NULL "
	       				+ " OR HDSDATALST." +  hdsTools.T_HDSDATALST.CREATED_BY_DEPT + " IN ("
	       				+ new DocumentTypePrivilegeDbo().getPvgRoleLstByDocTypeId(String.valueOf(lNodeId)) + " ) )";
	   			 
	       		if (!nodeRight.getArrayRightsDI(String.valueOf(lNodeId), false)[8]) {
	       			sReturn += " AND HDSDATALST." + hdsTools.T_HDSDATALST.USERCREAT 
	       					+ " = '" + CurrentESSession.getUserCode() + "'";
	   			 }
	    	}
	        if("".equals(NbOfRecordsPerDIFolder))
	        	NbOfRecordsPerDIFolder = "100";
	        sReturn += " and rownum < " + NbOfRecordsPerDIFolder + " ";
//            sReturn += " AND ("
//                    + hdsTools.T_HDSDATALST.TableName
//                    + "." + hdsTools.T_HDSDATALST.SRVPRFDB
//                    + " = "
//                    + hdsTools.T_HDSOBJECTRIGHT.TableName
//                    + "." + hdsTools.T_HDSOBJECTRIGHT.SRVPRFDB
//                    + " AND "
//                    + hdsTools.T_HDSDATALST.TableName
//                    + "." + hdsTools.T_HDSDATALST.PRFCODE
//                    + " = "
//                    + hdsTools.T_HDSOBJECTRIGHT.TableName
//                    + "." + hdsTools.T_HDSOBJECTRIGHT.PRFCODE
//                    + " AND ("
//                    + hdsTools.T_HDSDATALST.TableName
//                    + "." + hdsTools.T_HDSDATALST.OBJ_DKEY
//                    + " = "
//                    + hdsTools.T_HDSOBJECTRIGHT.TableName
//                    + "." + hdsTools.T_HDSOBJECTRIGHT.OBJDKEY
//                    + " OR "
//                    + hdsTools.T_HDSOBJECTRIGHT.TableName
//                    + "." + hdsTools.T_HDSOBJECTRIGHT.OBJDKEY
//                    + " = -1))";
            sReturn += sSqlWhereRight.toLowerCase().replaceAll("hdsobjectright", "hdsnoderight").replaceAll("hor_", "hnr_");
            sReturn += " GROUP BY "
                    + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DKEY
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.SRVPRFDB
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.PRFCODE
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.OBJ_DKEY
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.NAME
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DATECREAT
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DATEMODIF
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.NUMORDER
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.USERCREAT;
            {
                String sOrder,sSortNum;
                sOrder = " DESC";
                sSortNum = "6";
                if( bObjSortAsc) {
                    sOrder = " ASC";
                }
                if (sObjSortArg.equalsIgnoreCase(hdsTools.T_HDSDATALST.PRFCODE) || sObjSortArg.endsWith("."+hdsTools.T_HDSDATALST.PRFCODE)) {
                    sSortNum = "4";
                } else if (sObjSortArg.equalsIgnoreCase(hdsTools.T_HDSDATALST.OBJ_DKEY) || sObjSortArg.endsWith("."+hdsTools.T_HDSDATALST.OBJ_DKEY)) {
                    sSortNum = "5";
                } else if (sObjSortArg.equalsIgnoreCase(hdsTools.T_HDSDATALST.NAME) || sObjSortArg.endsWith("."+hdsTools.T_HDSDATALST.NAME)) {
                    sSortNum = "6";
                } else if (sObjSortArg.equalsIgnoreCase(hdsTools.T_HDSDATALST.DATECREAT) || sObjSortArg.endsWith("."+hdsTools.T_HDSDATALST.DATECREAT)) {
                    sSortNum = "7";
                } else if (sObjSortArg.equalsIgnoreCase(hdsTools.T_HDSDATALST.DATEMODIF) || sObjSortArg.endsWith("."+hdsTools.T_HDSDATALST.DATEMODIF)) {
                    sSortNum = "8";
                } else if (sObjSortArg.equalsIgnoreCase(hdsTools.T_HDSDATALST.NUMORDER) || sObjSortArg.endsWith("."+hdsTools.T_HDSDATALST.NUMORDER)) {
                    sSortNum = "9";
                } else if (sObjSortArg.equalsIgnoreCase(hdsTools.T_HDSDATALST.USERCREAT) || sObjSortArg.endsWith("."+hdsTools.T_HDSDATALST.USERCREAT)) {
                    sSortNum = "10";
                }
                
                TableDesc tdesc = new TableDesc("DMS",  hdsTools.T_HDSDATALST.TableName);
                String coreOrder = tdesc.getIdentFieldsWithSortOrder();
                if(coreOrder!= null && !"".equals(coreOrder) && !"null".equals(coreOrder))
                {
                	String[] orderSplit = coreOrder.split(",");
                	sReturn += " ORDER BY ";
                	for(int o = 0; o < orderSplit.length; o++){
                		sReturn += " " +hdsTools.T_HDSDATALST.TableName+ "."+ orderSplit[o];
                		if(o < (orderSplit.length)-1)
                			sReturn += ", "; 
                	}
                }
                else{
	                if (sSortNum.equals("4") || sSortNum.equals("5")) {
	                    sReturn += " ORDER BY 4 ASC, 5 ASC, 1 DESC";
	                } else {
	                    sReturn += " ORDER BY " + sSortNum + " " + sOrder;
	                    sReturn += ", 4 ASC, 5 ASC, 1 DESC";
	                }
                }
            }
		} 
		catch (Exception e) {
			e.printStackTrace();//ss
		}
		finally{
			nodeRight.close();
			dbUtil.close();
		}
        return sReturn;
    }
    /**
     * SQL query to get elements children
     * @param lNodeId parent node id
     * @param bDefaultRight default right
     * @param bObjSortAsc ascending sort or not
     * @param sObjSortArg sort field name
     * @param sTruncNameValue element label truncated or null
     * @param sSqlWhereRight WHERE right
     * @param vFieldsWhere
     * @return SQL Query
     * @deprecated use the same function that take an List instead of vector as an argument
     * @see es.cls.hds.hdsTools Method(getSQLQryElementsChildrenRightsIndice)
     */
    public static String getSQLQryElementsChildren(long lNodeId, boolean bDefaultRight, boolean bObjSortAsc, String sObjSortArg, String sTruncNameValue,String sSqlWhereRight,Vector<DBUtil.Field> vFieldsWhere) {
        		
    	String sReturn,sDfltRight;
        String sTruncNameQry = hdsTools.getTruncNameObjLstLbl(sTruncNameValue,vFieldsWhere);
        sReturn = "";
        DBUtil dbUtil = null;
        hdsNodeRightExt nodeRight = null;
		try 
		{
			dbUtil = new DBUtil(DMSService.DBName);
			nodeRight = new hdsNodeRightExt(dbUtil, null);
            if (bDefaultRight) {
                sDfltRight = ", 1, 1, 1, 1, 1, 1";//, 1, 1", 1, 1";
                sReturn += "SELECT -1 AS DKEYCOUNT"
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DKEY
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.SRVPRFDB
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.PRFCODE
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.OBJ_DKEY
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.NAME
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DATECREAT
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DATEMODIF
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.NUMORDER
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.USERCREAT;
                sReturn += sDfltRight;
                sReturn += " FROM " + hdsTools.T_HDSDATALST.TableName;
                sReturn += " WHERE ";
                sReturn += hdsTools.T_HDSDATALST.TableName
                        + "." + hdsTools.T_HDSDATALST.NODE_ID
                        + " = ?"
                        + sTruncNameQry;
                sReturn += " UNION ";
                vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSDATALST.TableName
                                                  + "." + hdsTools.T_HDSDATALST.NODE_ID,lNodeId,java.sql.Types.NUMERIC));
            }
            sReturn += "SELECT "
                    + "COUNT(" + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DKEY + ") AS DKEYCOUNT"
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DKEY
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.SRVPRFDB
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.PRFCODE
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.OBJ_DKEY
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.NAME
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DATECREAT
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DATEMODIF
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.NUMORDER
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.USERCREAT;
            sReturn += ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                    + "." + hdsTools.T_HDSNODERIGHT._0_READ + ")"
                    + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                    + "." + hdsTools.T_HDSNODERIGHT._1_WRITE + ")"
                    + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                    + "." + hdsTools.T_HDSNODERIGHT._2_LKNODE + ")"
                    + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                    + "." + hdsTools.T_HDSNODERIGHT._3_LKOBJ + ")"
                    + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                    + "." + hdsTools.T_HDSNODERIGHT._4_MOVE + ")"
                    + ", SUM(" + hdsTools.T_HDSNODERIGHT.TableName
                    + "." + hdsTools.T_HDSNODERIGHT._5_COPY + ")";
                    //+ ", SUM(" + hdsTools.T_HDSOBJECTRIGHT.TableName
                    //+ "." + hdsTools.T_HDSOBJECTRIGHT._6_RIGHT + ")"
                    //+ ", SUM(" + hdsTools.T_HDSOBJECTRIGHT.TableName
                    //+ "." + hdsTools.T_HDSOBJECTRIGHT._7_RIGHT + ")"
                    //+ ", SUM(" + hdsTools.T_HDSOBJECTRIGHT.TableName
                    //+ "." + hdsTools.T_HDSOBJECTRIGHT._8_RIGHT + ")"
                    //+ ", SUM(" + hdsTools.T_HDSOBJECTRIGHT.TableName
                    //+ "." + hdsTools.T_HDSOBJECTRIGHT._9_RIGHT + ")";
            sReturn += " FROM " + hdsTools.T_HDSDATALST.TableName
                    + ", " + hdsTools.T_HDSNODERIGHT.TableName;
            sReturn += " WHERE ";
            sReturn += hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.NODE_ID
                    + " = ?"
                    + sTruncNameQry;
            vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSDATALST.TableName
                                              + "." + hdsTools.T_HDSDATALST.NODE_ID,lNodeId,java.sql.Types.NUMERIC));
            
            sReturn += " AND " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.NODE_ID
                    + " = "+hdsTools.T_HDSNODERIGHT.TableName+ "." +hdsTools.T_HDSNODERIGHT.NODEID;
            
	        if(!nodeRight.getArrayRightsDI(String.valueOf(lNodeId), false)[9])
	        {
	       		sReturn += " AND ( HDSDATALST." +  hdsTools.T_HDSDATALST.CREATED_BY_DEPT
	       				+ " = '" + CurrentESSession.getAttribute("dmsUserDIDepartmentId") 
	       				+ "' OR HDSDATALST." + hdsTools.T_HDSDATALST.CREATED_BY_DEPT + " IS NULL "
	       				+ " OR HDSDATALST." +  hdsTools.T_HDSDATALST.CREATED_BY_DEPT + " IN ("
	       				+ new DocumentTypePrivilegeDbo().getPvgRoleLstByDocTypeId(String.valueOf(lNodeId)) + " ) )";
	   			 
	       		if (!nodeRight.getArrayRightsDI(String.valueOf(lNodeId), false)[8]) {
	       			sReturn += " AND HDSDATALST." + hdsTools.T_HDSDATALST.USERCREAT 
	       					+ " = '" + CurrentESSession.getUserCode() + "'";
	   			 }
	    	}
	        if("".equals(NbOfRecordsPerDIFolder))
	        	NbOfRecordsPerDIFolder = "100";
	        sReturn += " and rownum < " + NbOfRecordsPerDIFolder + " ";
//            sReturn += " AND ("
//                    + hdsTools.T_HDSDATALST.TableName
//                    + "." + hdsTools.T_HDSDATALST.SRVPRFDB
//                    + " = "
//                    + hdsTools.T_HDSOBJECTRIGHT.TableName
//                    + "." + hdsTools.T_HDSOBJECTRIGHT.SRVPRFDB
//                    + " AND "
//                    + hdsTools.T_HDSDATALST.TableName
//                    + "." + hdsTools.T_HDSDATALST.PRFCODE
//                    + " = "
//                    + hdsTools.T_HDSOBJECTRIGHT.TableName
//                    + "." + hdsTools.T_HDSOBJECTRIGHT.PRFCODE
//                    + " AND ("
//                    + hdsTools.T_HDSDATALST.TableName
//                    + "." + hdsTools.T_HDSDATALST.OBJ_DKEY
//                    + " = "
//                    + hdsTools.T_HDSOBJECTRIGHT.TableName
//                    + "." + hdsTools.T_HDSOBJECTRIGHT.OBJDKEY
//                    + " OR "
//                    + hdsTools.T_HDSOBJECTRIGHT.TableName
//                    + "." + hdsTools.T_HDSOBJECTRIGHT.OBJDKEY
//                    + " = -1))";
            sReturn += sSqlWhereRight.toLowerCase().replaceAll("hdsobjectright", "hdsnoderight").replaceAll("hor_", "hnr_");
            sReturn += " GROUP BY "
                    + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DKEY
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.SRVPRFDB
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.PRFCODE
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.OBJ_DKEY
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.NAME
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DATECREAT
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.DATEMODIF
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.NUMORDER
                    + ", " + hdsTools.T_HDSDATALST.TableName
                    + "." + hdsTools.T_HDSDATALST.USERCREAT;
            {
                String sOrder,sSortNum;
                sOrder = " DESC";
                sSortNum = "6";
                if( bObjSortAsc) {
                    sOrder = " ASC";
                }
                if (sObjSortArg.equalsIgnoreCase(hdsTools.T_HDSDATALST.PRFCODE) || sObjSortArg.endsWith("."+hdsTools.T_HDSDATALST.PRFCODE)) {
                    sSortNum = "4";
                } else if (sObjSortArg.equalsIgnoreCase(hdsTools.T_HDSDATALST.OBJ_DKEY) || sObjSortArg.endsWith("."+hdsTools.T_HDSDATALST.OBJ_DKEY)) {
                    sSortNum = "5";
                } else if (sObjSortArg.equalsIgnoreCase(hdsTools.T_HDSDATALST.NAME) || sObjSortArg.endsWith("."+hdsTools.T_HDSDATALST.NAME)) {
                    sSortNum = "6";
                } else if (sObjSortArg.equalsIgnoreCase(hdsTools.T_HDSDATALST.DATECREAT) || sObjSortArg.endsWith("."+hdsTools.T_HDSDATALST.DATECREAT)) {
                    sSortNum = "7";
                } else if (sObjSortArg.equalsIgnoreCase(hdsTools.T_HDSDATALST.DATEMODIF) || sObjSortArg.endsWith("."+hdsTools.T_HDSDATALST.DATEMODIF)) {
                    sSortNum = "8";
                } else if (sObjSortArg.equalsIgnoreCase(hdsTools.T_HDSDATALST.NUMORDER) || sObjSortArg.endsWith("."+hdsTools.T_HDSDATALST.NUMORDER)) {
                    sSortNum = "9";
                } else if (sObjSortArg.equalsIgnoreCase(hdsTools.T_HDSDATALST.USERCREAT) || sObjSortArg.endsWith("."+hdsTools.T_HDSDATALST.USERCREAT)) {
                    sSortNum = "10";
                }
                
                
                TableDesc tdesc = new TableDesc("DMS",  hdsTools.T_HDSDATALST.TableName);
                String coreOrder = tdesc.getIdentFieldsWithSortOrder();
                if(coreOrder!= null && !"".equals(coreOrder) && !"null".equals(coreOrder))
                {
                	String[] orderSplit = coreOrder.split(",");
                	sReturn += " ORDER BY ";
                	for(int o = 0; o < orderSplit.length; o++){
                		sReturn += " " +hdsTools.T_HDSDATALST.TableName+ "."+ orderSplit[o];
                		if(o < (orderSplit.length)-1)
                			sReturn += ", "; 
                	}
                }
                else{
	                if (sSortNum.equals("4") || sSortNum.equals("5")) {
	                    sReturn += " ORDER BY 4 ASC, 5 ASC, 1 DESC";
	                } else {
	                    sReturn += " ORDER BY " + sSortNum + " " + sOrder;
	                    sReturn += ", 4 ASC, 5 ASC, 1 DESC";
	                }
                }
            }
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		finally{
			nodeRight.close();
			dbUtil.close();
		}
        return sReturn;
    }
    /**
     * 
     * @param sDBName Record DBName
     * @param sTableName Record Tabkle Name
     * @param sbBufQuery SQL Query
     * @param sUserFilter User (GUI) filter
     * @param params Servlet parameters
     * @return true/false
     * @throws Exception
     */
    public static boolean getFilteredQuery(String sDBName, String sTableName, StringBuffer sbBufQuery, String sUserFilter, clsParams params) throws Exception {
        boolean bReturn;

        String strFilter,sLCaseCommand;
        Filter esFilter;
        esFilter = new Filter();
        strFilter = esFilter.getFilter(CurrentESSession.getUserCode(), Filter.STR_FILTER_TYPE_SQL, sDBName, sTableName);
        strFilter = strFilter.trim();
        if (sUserFilter != null && sUserFilter.length() > 0) {
            try {
                clsParams.checkQuery(sDBName,sTableName, "query", sUserFilter);
            } catch (Exception e) {
                sUserFilter = "";
                clsStaticData.tra.error(e.getMessage(),e);
            }
        }
        if (sUserFilter != null && sUserFilter.length() > 0) {
            if (strFilter.length() > 0) {
                strFilter = "(" + strFilter + ") AND (" + sUserFilter +")";
            } else {
                strFilter = sUserFilter;
            }
        }

        if (strFilter.length() > 0) {
            bReturn = true;

            int iIdxWhere, iIdxOrdGrp, iIdxOrd, iIdxGrp;
            Template tmpl;

            tmpl = new Template();
            // replace variables with request parameters / attributes
            if (params != null) {
                strFilter = tmpl.fillParams(strFilter, params.getReqObj());
            }
            // replace ${sd.xxx} variables with static data
            strFilter = tmpl.fillParams(strFilter);
            // replace ={se.xxx} variables with session variales
            strFilter = tmpl.fillParamsSession(strFilter);
            sLCaseCommand = sbBufQuery.toString().toLowerCase();

            iIdxWhere = -1;//sLCaseCommand.indexOf("where");
            iIdxOrd = -1;  //sLCaseCommand.indexOf("order by");
            iIdxGrp = -1;  //sLCaseCommand.indexOf("group by");

            // Find first Where
            Pattern tpWhere = Pattern.compile("\\bwhere\\b", Pattern.MULTILINE | Pattern.DOTALL);
            String[] sTabSplitWhere = tpWhere.split(new StringBuffer(sLCaseCommand));
            //String[] sTabSplitWhere2 = sLCaseCommand.split("\\bwhere\\b");
            if (sTabSplitWhere.length > 1) {
                iIdxWhere = sTabSplitWhere[0].length();
            }
            // Find first Order by
            Pattern tpOrderBy = Pattern.compile("\\border\\sby\\b", Pattern.MULTILINE | Pattern.DOTALL);
            String[] sTabSplitOrderBy = tpOrderBy.split(new StringBuffer(sLCaseCommand));
            //String[] sTabSplitOrderBy2 = sLCaseCommand.split("\\border\\sby\\b");
            if (sTabSplitOrderBy.length > 1) {
                iIdxOrd = sTabSplitOrderBy[0].length();
            }
            // Find first Group by
            Pattern tpGroupBy = Pattern.compile("\\bgroup\\sby\\b", Pattern.MULTILINE | Pattern.DOTALL);
            String[] sTabSplitGroupBy = tpGroupBy.split(new StringBuffer(sLCaseCommand));
            //String[] sTabSplitGroupBy2 = sLCaseCommand.split("\\bgroup\\sby\\b");
            if (sTabSplitGroupBy.length > 1) {
                iIdxGrp = sTabSplitGroupBy[0].length();
            }
            // Normalement ordre group by ... order by ...
            // Aucune raison de trouver order by ... group by ...
            // !!!!
            if (iIdxOrd != -1 && iIdxGrp != -1) {
                if (iIdxOrd < iIdxGrp) {
                    iIdxOrdGrp = iIdxOrd;
                } else {
                    iIdxOrdGrp = iIdxGrp;
                }
            } else {
                if (iIdxOrd != -1) {
                    iIdxOrdGrp = iIdxOrd;
                } else if (iIdxGrp != -1) {
                    iIdxOrdGrp = iIdxGrp;
                } else {
                    iIdxOrdGrp = -1;
                }
            }
            if (iIdxWhere == -1) {
                strFilter = " Where (" + strFilter + ") ";
            } else {
                sbBufQuery.insert(iIdxWhere+5, " (" );
                if (iIdxOrdGrp != -1) {
                    iIdxOrdGrp++;
                }
                strFilter = " ) And (" + strFilter + ") ";
            }
            if (iIdxOrdGrp == -1) {
                sbBufQuery.append(strFilter);
            } else {
                sbBufQuery.insert(iIdxOrdGrp, strFilter);
            }
        } else {
            bReturn = false;
        }
        return bReturn;
    }
    /**
     * Cet fonction verifie l'acces a l'element apres filtre
     * @param dbHds Hds Cnx
     * @param sDBName Base de donnees de l'element
     * @param sTableName Table de l'element
     * @param sRecordKey Identifiant de l'element
     * @param sUserFilter User filter
     * @param params Servlet parameters
     * @return Accessible ou non
     */
    public static boolean verifFilteredRcd(DBUtil dbHds,String sDBName, String sTableName, String sRecordKey, String sUserFilter, clsParams params) {
        boolean bReturn;
        bReturn = false;
        ResultSet rs = null;
        try {

            TableDesc tdesc = new TableDesc(sDBName, sTableName);
            String sQuery = "SELECT " + tdesc.getUKField()
                          + " FROM " + tdesc.getDBTable()
                          + " WHERE " + tdesc.getUKField()
                          + " = ?";
            StringBuffer buf;
            buf = new StringBuffer(sQuery);
            if (getFilteredQuery(sDBName, sTableName, buf, sUserFilter, params)) {
                List<DBUtil.Field> lFieldsWhere = new ArrayList<DBUtil.Field>();
                if(tdesc.isNumeric(tdesc.getUKField())){
                	lFieldsWhere.add(new DBUtil.Field(tdesc.getUKField(),sRecordKey,java.sql.Types.NUMERIC));
                }
                else{
                	lFieldsWhere.add(new DBUtil.Field(tdesc.getUKField(),sRecordKey));  
                }
                rs= dbHds.execQueryPrepareStatement(tdesc.getDBTable(),buf.toString(), lFieldsWhere);
                if (rs != null && rs.next()) {
                    bReturn = true;
                }
            } else {
                bReturn = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeRS(rs);
        }
        return bReturn;
    }


/*********************************************************************************/
/*********************************************************************************/
/*********************************************************************************/
/*********************************************************************************/
    /**
     * @return HDSService instance
     */
    public static HDSService getHDSService() {
        HDSService objHdsService = (HDSService)clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_HDS);
        return objHdsService;
    }
    /**
     * Verify if table is ES System table or customer table
     * @param sTable Table Name
     * @return true (customer table) / false (sysstem table)
     */
    public static boolean isCustTable(String sTable) {
        boolean bReturn;
        bReturn = false;
        if (sTable != null && !sTable.equals("")) {
            if (!sTable.startsWith("HDS")
                    &&!sTable.startsWith("PRF")
                    &&!sTable.startsWith("CS")
                    &&!sTable.startsWith("OSS")
                    &&!sTable.startsWith("CLD_")
                    &&!sTable.startsWith("MMS")
                    &&!sTable.startsWith("SCN")
                    &&!sTable.startsWith("THESAURUS")
                    &&!sTable.startsWith("XMLCONTENT")
                    &&!sTable.startsWith("Z3950_PARAMS")
                    ) {
                bReturn = true;
            }
        }
        return bReturn;

    }
    /**
     * Get HDSDBName value
     * @param sHdsDBName HDSDBName or null
     * @return HDSDBName (argument or parameter or dPortal)
     */
    public static String verifyHDSDBName(String sHdsDBName) {
        String sHdsDBNameReturn;
        if (sHdsDBName == null || sHdsDBName.equals("")) {
            HDSService objHdsService = getHDSService();
            if (objHdsService != null) {
                sHdsDBNameReturn = objHdsService.getHdsDBName();
            } else {
                sHdsDBNameReturn = clsStaticData.dPortalDBName;
            }
        } else {
            sHdsDBNameReturn = sHdsDBName;
        }
        return sHdsDBNameReturn;
    }

    public static final class ActorRight {
        public static final long lActorUser  = 0;
        public static final long lActorRole  = 1;
        public static final long lActorGroup = 2;
    }
    public static final class NodeRightLabel {
        public static final String R_READ  = "R_READ";
        public static final String R_WRITE  = "R_WRITE";
        public static final String R_MOVE  = "R_MOVE";
        public static final String R_COPY  = "R_COPY";
        public static final String R_DEL  = "R_DEL";
        public static final String R_LINK  = "R_LINK";
        public static final String R_LINKOBJ  = "R_LINKOBJ";
        public static final String R_RIGHTS  = "R_RIGHTS";
    }
    public static final class ObjectRightLabel {
        public static final String R_READ  = "R_READ";
        public static final String R_WRITE  = "R_WRITE";
        public static final String R_MOVE  = "R_MOVE";
        public static final String R_COPY  = "R_COPY";
        public static final String R_DEL  = "R_DEL";
        public static final String R_RIGHTS  = "R_RIGHTS";
    }
    public static final class T_HDSNODE {
        public static final String Code          = "HND";
        public static final String TableName     = "HDSNODE";
        public static final String DKEY          = "DKEY";
        public static final String FATHER_ID     = "FATHER_ID";
        public static final String NAME          = "NAME";
        public static final String DFLTASSOCTYPE = "DFLTASSOCTYPE";
        public static final String NODE_TYPE     = "NODE_TYPE";
        public static final String DATA_URI      = "DATA_URI";
        public static final String SKELETON      = "SKELETON";
        public static final String TEMPLATE      = "TEMPLATE";
        public static final String NODEREFID     = "NODEREFID";
        public static final String VALUECODE     = "VALUECODE";
    }
    public static final class T_HDSDATALST {
        public static final String Code          = "HDL";
        public static final String TableName     = "HDSDATALST";
        public static final String DKEY          = "DKEY";
        public static final String NAME          = "NAME";
        public static final String SRVPRFDB      = "OBJ_DBNAME";
        public static final String PRFCODE       = "OBJ_TABLENAME";
        /** NOT USED */
        public static final String OBJ_DBNAME    = "OBJ_DBNAME";
        /** NOT USED */
        public static final String OBJ_TABLENAME = "OBJ_TABLENAME";
        public static final String OBJ_DKEY      = "OBJ_DKEY";
        public static final String NODE_ID       = "NODE_ID";
        public static final String USERCREAT     = "USERCREAT";
        public static final String DATECREAT     = "DATECREAT";
        public static final String DATEMODIF     = "DATEMODIF";
        public static final String NUMORDER      = "NUMORDER";
        public static final String CREATED_BY_DEPT      = "CREATED_BY_DEPT";
    }
    /** NOT USED */
    public static final class T_HDSDATATYPE {
        public static final String Code           = "HDT";
        public static final String TableName      = "HDSDATATYPE";
        public static final String DKEY           = "DKEY";
        public static final String NAME           = "NAME";
        public static final String LABEL          = "LABEL";
        public static final String USERCREAT      = "USERCREAT";
        public static final String DATECREAT      = "DATECREAT";
        public static final String DATEMODIF      = "DATEMODIF";
        public static final String DFLTASSOCTYPE  = "DFLTASSOCTYPE";
        public static final String CATEGORY       = "CATEGORY";
        public static final String ATTR_DBNAME    = "ATTR_DBNAME";
        public static final String ATTR_TABLENAME = "ATTR_TABLENAME";
        public static final String ATTR_DKEYNAME  = "ATTR_DKEYNAME";
        public static final String PROCESS        = "PROCESS";
        public static final String BROWSEPATH     = "BROWSEPATH";
        public static final String WORKFLOW       = "WORKFLOW";
        public static final String STORAGE        = "STORAGE";
        public static final String INFO1          = "INFO1";
    }
    public static final class T_HDSNODELST {
        public static final String Code           = "HNL";
        public static final String TableName      = "HDSNODELST";
        public static final String DKEY           = "DKEY";
        public static final String FATHER_ID      = "FATHER_ID";
        public static final String NODE_ID        = "NODE_ID";
        public static final String NUMORDER       = "NUMORDER";
    }
    public static final class T_HDSSTAT {
        public static final String Code       = "HST";
        public static final String TableName  = "HDSSTAT";
        public static final String DKEY       = "DKEY";
        public static final String LINK       = "LINK";
        public static final String TYPE       = "TYPE";
        public static final String CMD        = "CMD";
        public static final String TABLES     = "HDSTABLES";
        public static final String CLASSNAME  = "CLASSNAME";
        public static final String METHODNAME = "METHODNAME";
        public static final String USERCODE   = "USERCODE";
        public static final String DATEHOUR   = "DATEHOUR";
        public static final String DATA_ID    = "DATA_ID";
        public static final String DATA_NAME  = "DATA_NAME";
        public static final String DATA       = "DATA";
        public static final String INFO       = "INFO";
    }
    public static final class T_HDSNODERIGHT {
        public static final String Code         = "HNR";
        public static final String TableName    = "HDSNODERIGHT";
        public static final String DKEY         = "HNR_DKEY";
        public static final String ACTORTYPE    = "HNR_ACTORTYPE";
        public static final String ACTORID      = "HNR_ACTORID";
        public static final String NODEID       = "HNR_NODEID";
        public static final String _0_READ      = "HNR_RIGHT0";
        public static final String _1_WRITE     = "HNR_RIGHT1";
        public static final String _2_LKNODE    = "HNR_RIGHT2";
        public static final String _3_LKOBJ     = "HNR_RIGHT3";
        public static final String _4_MOVE      = "HNR_RIGHT4";
        public static final String _5_COPY      = "HNR_RIGHT5";
        public static final String _6_DEL       = "HNR_RIGHT6";
        public static final String _7_MNGRIGHTS = "HNR_RIGHT7";
        public static final String _8_RIGHT     = "HNR_RIGHT8";
        public static final String _9_RIGHT     = "HNR_RIGHT9";
    }
    public static final class T_HDSOBJECTRIGHT {
        public static final String Code         = "HOR";
        public static final String TableName    = "HDSOBJECTRIGHT";
        public static final String DKEY         = "HOR_DKEY";
        public static final String ACTORTYPE    = "HOR_ACTORTYPE";
        public static final String ACTORID      = "HOR_ACTORID";
        public static final String SRVPRFDB     = "HOR_OBJDBNAME";
        public static final String PRFCODE      = "HOR_OBJTABLENAME";
        public static final String OBJDBNAME    = "HOR_OBJDBNAME";
        public static final String OBJTABLENAME = "HOR_OBJTABLENAME";
        public static final String OBJDKEY      = "HOR_OBJDKEY";
        public static final String _0_READ      = "HOR_RIGHT0";
        public static final String _1_WRITE     = "HOR_RIGHT1";
        public static final String _2_MOVE      = "HOR_RIGHT2";
        public static final String _3_COPY      = "HOR_RIGHT3";
        public static final String _4_DEL       = "HOR_RIGHT4";
        public static final String _5_MNGRIGHTS = "HOR_RIGHT5";
        public static final String _6_RIGHT     = "HOR_RIGHT6";
        public static final String _7_RIGHT     = "HOR_RIGHT7";
        public static final String _8_RIGHT     = "HOR_RIGHT8";
        public static final String _9_RIGHT     = "HOR_RIGHT9";
    }
    public static final class T_HDSRULESOBJ {
        public static final String Code          = "HRO";
        public static final String TableName     = "HDSRULESOBJ";
        public static final String DKEY          = "HRO_DKEY";
        public static final String NAME          = "HRO_NAME";
        public static final String SQLRULE       = "HRO_SQLRULE";
        public static final String NODENAME      = "HRO_NODENAME";
        public static final String NODESKEL      = "HRO_NODESKEL";
        public static final String NODEDEST      = "HRO_NODEDEST";
        public static final String PATH          = "HRO_PATH";
        public static final String TRUNCPATH     = "HRO_TRUNCPATH";
        public static final String SEPPATH       = "HRO_SEPPATH";
        public static final String DBNAME        = "HRO_DBNAME";
        public static final String TABLENAME     = "HRO_TABLENAME";
        public static final String DATATYPE      = "HRO_DATATYPE";
        public static final String MODE          = "HRO_MODE";
        public static final String AISREF        = "HRO_REFDOC";
    }
    public static final class T_HDSMNGSPL {
        public static final String TableName               = "HDSMNGSPL";
        public static final String SPLBASEID               = "SPLBASEID";
        public static final String SPLSPLOOLID             = "SPLSPLOOLID";
    }
    public static final class hdsAPIParams {
        public static final boolean isOnlyOneRule() {
            return getHDSService().getParamBoolValue("hdsOnlyOneRule",false);
        }
    }
    public static final class hdsParamsTpl {
//        public static final String csthdsAllowDisplayDoc  = "hdsAllowDisplayDoc";
//        public static final String csthdsDisplayFirstDoc  = "hdsDisplayFirstDoc";
//        public static final String csthdsModeShowObj      = "hdsModeShowObj";
//        public static final String csthdsShowObjDoc       = "hdsShowObjDoc";
//        public static final String csthdsModeShortLabel   = "hdsModeShortLabel";
//        public static final String csthdsMaxLgthName      = "hdsMaxLgthName";
//        public static final String csthdsPathTemplates    = "hdsPathTemplates";
        public static final String csthdsPath             = "hdsPath";
//        public static final String csthdsDetachOrDelete   = "hdsDetachOrDelete";
        public static final String csthdsFullObjAttr      = "hdsFullObjAttr";
//        public static final String csthdsCountPg          = "hdsCountPg";
        public static final String csthdsTreeCountPg      = "hdsTreeCountPg";
//        public static final String cstModeUpdFile         = "ModeUpdFile";
//        public static final String csthdsDispElt          = "hdsDispElt";
//        public static final String csthdsFieldList        = "hdsFieldList";
//        public static final String csthdsListSize         = "hdsListSize";
//        public static final String csthdsModePg           = "hdsModePg";
//        public static final String csthdsNodeSortArg      = "hdsNodeSortArg";
//        public static final String csthdsNodeSortAsc      = "hdsNodeSortAsc";
//        public static final String csthdsObjSortArg       = "hdsObjSortArg";
//        public static final String csthdsObjSortAsc       = "hdsObjSortAsc";
        public static final String csthdsDBName           = "hdsDBName";
        public static final String csthdsPurgeDelNode     = "hdsPurgeDelNode";
        public static final String csthdsReplaceString    = "hdsReplaceString";
        public static final String csthdsPatternString    = "hdsPatternString";
    }
    public static final class T_HDSCLASSIFICATION {
        public static final String _TableName   = "HDSCLASSIF";
        public static final String _Code        = "HCL";
        public static final String _DKEY        = _Code + "DKEY";
        public static final String _PART1       = _Code + "PART1";
        public static final String _PART2       = _Code + "PART2";
        public static final String _CODE        = _Code + "CODE";
        public static final String _LABEL       = _Code + "LABEL";
    }
    public static final class T_HDSJOURNAL {
        public static final String DKEY            = "DKEY";
        public static final String ITEM_RECORD     = "ITEM_RECORD";
        public static final String ITEM_URI        = "ITEM_URI";
        public static final String UPDATE_TIME     = "UPDATE_TIME";
        public static final String PARENT_URI      = "PARENT_URI";
        public static final String ACTION          = "ACTION";
        public static final String ITEM_TYPE       = "ITEM_TYPE";
        public static final String ROOT_FOLDER_URI = "ROOT_FOLDER_URI";
        public static final String TableName       = "HDSJOURNAL";
        public static final String Folder          = "FOLDER";
        public static final String Object          = "OBJECT";
        public static final String Document        = "DOCUMENT";
    }
}
