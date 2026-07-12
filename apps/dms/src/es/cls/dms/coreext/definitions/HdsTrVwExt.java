package es.cls.dms.coreext.definitions;

import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import com.google.common.base.Strings;
 
import es.cls.bam.bamTools;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.LockManager;

import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.hds.HdsTrVw;
import es.cls.hds.hdsNode;
import es.cls.hds.hdsTools;
import es.cls.hds.prf.bamActionsHDS;
import es.cls.hds.prf.prfProfileHDSAPI;
import es.cls.prf.prfFactory;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.cls.uri.driver.ESPRF;

public class HdsTrVwExt extends HdsTrVw
{
     
     private final static String SELECT = "SELECT ";
     private final static String WHERE  = " WHERE ";
     private final static String FROM   = " FROM ";
     private final static String DESC   = " DESC";
     
     public HdsTrVwExt(String sUserCodeArg, String sHdsDBName)
     {
          super(sUserCodeArg , sHdsDBName);
     }
     
     /**
      * Add Object to node (No tree information)
      * 
      * @param lNodeIdArg
      *             Parent Node Identifier
      * @param sObjectURI
      *             Object URI
      * @param sPrfURI
      *             Profile URI
      * @param sObjName
      *             Object name
      * @param bBatch
      *             Batch Mode
      * @return -1 or link id
      */
     public long addObjToNode(long lNodeIdArg, String sObjectURI, String sPrfURI, String sObjName, boolean bBatch, DMSModifyFcts modify)
     {
          DBUtil dbHds , dbSys;
          long lReturn = hdsTools.infoReturn._lError;
          hdsNode node;
          node = null;
          LockManager lckmng = LockManager.getInstance();
          dbHds = null;
          dbSys = null;
          try
          {
        	  if(modify != null)
        	  {
                  dbHds = modify.getFromDBUtilPool(getHdsDBName());
                  dbSys = modify.getFromDBUtilPool(clsStaticData.dPortalDBName);    
                  dbSys.setAutoCommit(false);
                  dbHds.setAutoCommit(false);
        	  }
        	  else
        	  {
                  dbHds = new DBUtil(getHdsDBName());
                  dbSys = new DBUtil(clsStaticData.dPortalDBName);        		  
        	  }

               ESURI uriObject = URISolver.resolve(sObjectURI);
               // Verifier la validite de l'objet
               uriObject.isValid();
               String sPart1 , sPart2 , sPart3;
               sPart1 = uriObject.getPart(ESDB.PART_DBNAME);
               sPart2 = uriObject.getPart(ESDB.PART_TABLENAME);
               sPart3 = uriObject.getPart(ESDB.PART_CODE);
               prfProfileHDSAPI objHDsPrf;
               // objHDsPrf = getHDSProfile(sPrfURI); ajd(94198) ---> DMS Fix the
               // getProfile
               objHDsPrf = (prfProfileHDSAPI) prfFactory.getProfileServiceAPIInstance(new ESPRF(sPrfURI).getPart(ESPRF.PART_PRFDBNAME) , hdsTools
                         .getHDSService().getServiceName() , new ESPRF(sPrfURI).getPart(ESPRF.PART_PRFCODE)); // From
                                                                                                              // HdsTrVw
               
               sPart1 = objHDsPrf.prfDBName();
               sPart2 = objHDsPrf.profileService().getPrfServProfileCode();
               sPart3 = uriObject.getPart(ESDB.PART_CODE);
               try
               {
                    node = new hdsNode(lNodeIdArg , dbSys , dbHds , bBatch ? null : getUserCode() , getClauseRight());
                    if (node != null && node._bIsLoad /*&& (node.Rights().LkObject() || bBatch)*/)
                    {
                         /*if (lckmng.lock(getUserCode() , getHdsDBName() , hdsTools.T_HDSNODE.TableName , String.valueOf(lNodeIdArg)))
                         {*/
                              lReturn = addObjToNode(lNodeIdArg , sPart1 , sPart2 , sPart3 , sObjName , -1 , modify);
                              //lckmng.free(getUserCode() , getHdsDBName() , hdsTools.T_HDSNODE.TableName , String.valueOf(lNodeIdArg));
                         /*}*/
                    
                    }
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error(e.getMessage() , e);
               }
               finally
               {
                    hdsNode.closeNodeCnx(node);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
        	  if(modify == null)
        	  {
                  DBUtil.close(dbSys);
                  DBUtil.close(dbHds);        		  
        	  }

          }
          return lReturn;
     }
     
     /**
      * Add Object to node (Only SQL code)
      * 
      * @param lNodeIdArg
      *             Parent Node identifier
      * @param sProfileDBName
      *             Object Database Name or Profile Service Database Name
      * @param sProfileCode
      *             Object TableName or Profile Code
      * @param sObjectId
      *             Object Identifier
      * @param sObjName
      *             Object Name
      * @return HDSDATALST Identifier (list Id)
      */
     private long addObjToNode(long lNodeIdArg, String sProfileDBName, String sProfileCode, String sObjectId, String sObjName, int iNumOrder,
               DMSModifyFcts modify)
     {
          long lReturn;
          ResultSet rsMaxNumOrder , rs;
          String sSQL;
          long lBegin = System.currentTimeMillis();
          // Build a standart yyyyMMdd date
          Date date;
          SimpleDateFormat df;
          String sDateModif , sDateCreat;
          String sRetentionDate, sRetentionDateHij;
          date = new Date();
          df = new SimpleDateFormat("yyyyMMdd");
          sDateModif = df.format(date);
          sDateCreat = df.format(date);
          
          lReturn = hdsTools.infoReturn._lError;
          DBUtil dbHds = null;
          DBUtil portalDB = null;
          rs = null;
          rsMaxNumOrder = null;
          String dPortalSchema = "";
          String retentionColExist = "";
          try
          {
        	  portalDB = new DBUtil();
        	  boolean isSqlServer = portalDB.getJDBCDriverInfo().isSqlServer();
  			  if(isSqlServer)
  				  dPortalSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "")+".";
  			  else
  				  dPortalSchema = portalDB.getDBShema();
  			  
        	  if(modify != null)
        	  {
        		  dbHds = modify.getFromDBUtilPool(getHdsDBName());
        		  dbHds.setAutoCommit(false);
        	  }
        	  else
        	  {
        		  dbHds = new DBUtil(getHdsDBName());
        	  }
               
               int iMaxNumOrder;
               iNumOrder = 0;
               if (iNumOrder == -1)
               {
                    iMaxNumOrder = 1; // S'il n'existe pas d'enregistrement on
                                      // le place en position 1.
                    // Recuperation du numero d'ordre du dernier element de la
                    // liste
                    sSQL = "SELECT MAX(" + hdsTools.T_HDSDATALST.NUMORDER + ") FROM " + hdsTools.T_HDSDATALST.TableName + WHERE
                              + hdsTools.T_HDSDATALST.NODE_ID + " = ?";
                    clsStaticData.tra.debug("addObjToNode query : " + sSQL);
                    List<DBUtil.Field> lFieldsWhere = new ArrayList<DBUtil.Field>();
                    lFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSDATALST.NODE_ID , lNodeIdArg , java.sql.Types.NUMERIC));
                    rsMaxNumOrder = dbHds.execQueryPrepareStatement(hdsTools.T_HDSDATALST.TableName , sSQL , lFieldsWhere);
                    if (rsMaxNumOrder.next())
                    {
                         iMaxNumOrder = rsMaxNumOrder.getInt(1) + 1;
                    }
                    
               }
               else
               {
                    iMaxNumOrder = iNumOrder;
               }
               if (iNumOrder != -1)
               {
                    // Re numeroter
                    updNumOrder(dbHds , lNodeIdArg , iNumOrder , true);
               }
               // On ajoute en fin de liste
               
               /*RETENTION_DATE*/
               Vector<DBUtil.Field> vectFields = new Vector<DBUtil.Field>();
               String tableName = SqlTool.selectOneString("DMS", "select c.TABLENAME from DMSNODE_CTTYPE2 dc , DMS_CTTYPE2 ct, "+dPortalSchema+".CSTABLES c "
            		   + " where dc.CONTENTTYPE_ID = ct.dkey and ct.TABLE_ID = c.dkey and ct.HDSPROFILE = '"+sProfileCode+"' and dc.NODE_ID = "+lNodeIdArg);
               Map<String, String> res = new HashMap<String, String>();
               
               if(!"".equals(tableName))
               {
	       			if(portalDB.getJDBCDriverInfo().isSqlServer())
	    				retentionColExist = SqlTool.selectOneString("DMS" ,"SELECT COUNT(*) FROM information_schema.columns "
	    						+ "WHERE column_name = 'RETENTION_DATE' AND table_name = '"+tableName+"'");
	       			else
	    				retentionColExist = SqlTool.selectOneString("DMS" ,"SELECT COUNT(*) FROM SYS.user_tab_cols "
	    						+ "WHERE column_name = 'RETENTION_DATE' AND table_name = '"+tableName+"'");
                   
                   if("1".equals(retentionColExist)) {
	            	   SqlTool.selectOneRecordToMap("DMS" ,"select RETENTION_DATE, RETENTION_DATE_HIJRI from "+tableName+" where dkey ="+sObjectId, res);
	            	   sRetentionDate = /*df.format(*/res.get("RETENTION_DATE")/*)*/;
	            	   sRetentionDateHij = /*df.format(*/res.get("RETENTION_DATE_HIJRI")/*)*/;
	            	   if(!"".equals(sRetentionDate)) {
	            		   vectFields.add(new DBUtil.Field("RETENTION_DATE" , sRetentionDate));
	            		   vectFields.add(new DBUtil.Field("RETENTION_DATE_HIJRI" , sRetentionDateHij));
	            	   }
	                   else {
		        		    //columns exist but no value--> to get default values and add it on creation date
		         		    SqlTool.execute("DMS", "update " +tableName+ " set RETENTION_DATE ='"+sRetentionDate+"',"
		         		    		+"RETENTION_DATE_HIJRI = '"+ sRetentionDateHij +"' where dkey = " + sObjectId);
		           			String result = "0";
		    				result = SqlTool.selectOneString("DMS", "select (r.NB_DAYS/365) RES from HDSNODE h,RETENTION_PERIODS r "
		        						+ "where h.RETENTIONID = r.DKEY and h.dkey = " + lNodeIdArg);
		    				if("0".equals(result) || "".equals(result) || Strings.isNullOrEmpty(result))
		    					result = "1";
		    				date.setYear(date.getYear()+Integer.parseInt(result));
		    				SimpleDateFormat df1 = new SimpleDateFormat("dd/MM/yyyy");
		    				sRetentionDate = df1.format(date);
		         		    vectFields.add(new DBUtil.Field("RETENTION_DATE" , sRetentionDate));
		         		    sRetentionDateHij = CTSUtilities.convertDateToHijri(sRetentionDate);
		         		    vectFields.add(new DBUtil.Field("RETENTION_DATE_HIJRI" , sRetentionDateHij));
	                   }
                   }
            	   else {
	        		    //columns doesn't exist --> to get default values and add it on creation date
	           			String result = "0";
	    				result = SqlTool.selectOneString("DMS", "select (r.NB_DAYS/365) RES from HDSNODE h,RETENTION_PERIODS r "
	        						+ "where h.RETENTIONID = r.DKEY and h.dkey = " + lNodeIdArg);
	    				if("0".equals(result) || "".equals(result) || Strings.isNullOrEmpty(result))
	    					result = "1";
	    				date.setYear(date.getYear()+Integer.parseInt(result));
	    				SimpleDateFormat df1 = new SimpleDateFormat("dd/MM/yyyy");
	    				sRetentionDate = df1.format(date);
	         		    vectFields.add(new DBUtil.Field("RETENTION_DATE" , sRetentionDate));
	         		    sRetentionDateHij = CTSUtilities.convertDateToHijri(sRetentionDate);
	         		    vectFields.add(new DBUtil.Field("RETENTION_DATE_HIJRI" , sRetentionDateHij));
            	   }
               }
               vectFields.add(new DBUtil.Field(hdsTools.T_HDSDATALST.NODE_ID , String.valueOf(lNodeIdArg)));
               vectFields.add(new DBUtil.Field(hdsTools.T_HDSDATALST.SRVPRFDB , sProfileDBName));
               vectFields.add(new DBUtil.Field(hdsTools.T_HDSDATALST.PRFCODE , sProfileCode));
               vectFields.add(new DBUtil.Field(hdsTools.T_HDSDATALST.OBJ_DKEY , Long.valueOf(sObjectId) , java.sql.Types.NUMERIC));
               vectFields.add(new DBUtil.Field(hdsTools.T_HDSDATALST.NAME , sObjName));
               vectFields.add(new DBUtil.Field(hdsTools.T_HDSDATALST.NUMORDER , String.valueOf(iMaxNumOrder)));
               vectFields.add(new DBUtil.Field(hdsTools.T_HDSDATALST.USERCREAT , getUserCode()));
               vectFields.add(new DBUtil.Field(hdsTools.T_HDSDATALST.CREATED_BY_DEPT ,CurrentESSession.getAttributeString("dmsUserDefaultDepartmentId", "1")));
               vectFields.add(new DBUtil.Field(hdsTools.T_HDSDATALST.DATECREAT , sDateCreat));
               vectFields.add(new DBUtil.Field(hdsTools.T_HDSDATALST.DATEMODIF , sDateModif));
               dbHds.execInsertPrepareStatement(hdsTools.T_HDSDATALST.TableName , vectFields);
               
               List<DBUtil.Field> lFields2 = new ArrayList<DBUtil.Field>();
               lFields2.add(new DBUtil.Field(hdsTools.T_HDSDATALST.NODE_ID , String.valueOf(lNodeIdArg)));
               lFields2.add(new DBUtil.Field(hdsTools.T_HDSDATALST.SRVPRFDB , sProfileDBName));
               lFields2.add(new DBUtil.Field(hdsTools.T_HDSDATALST.PRFCODE , sProfileCode));
               lFields2.add(new DBUtil.Field(hdsTools.T_HDSDATALST.OBJ_DKEY , Long.valueOf(sObjectId) , java.sql.Types.NUMERIC));
               lFields2.add(new DBUtil.Field(hdsTools.T_HDSDATALST.NAME , sObjName));
               lFields2.add(new DBUtil.Field(hdsTools.T_HDSDATALST.USERCREAT , getUserCode()));
               vectFields.add(new DBUtil.Field(hdsTools.T_HDSDATALST.CREATED_BY_DEPT ,CurrentESSession.getAttributeString("dmsUserDefaultDepartmentId", "1")));
               lFields2.add(new DBUtil.Field(hdsTools.T_HDSDATALST.DATECREAT , sDateCreat));
               lFields2.add(new DBUtil.Field(hdsTools.T_HDSDATALST.NUMORDER , String.valueOf(iMaxNumOrder)));
               
               sSQL = SELECT + hdsTools.T_HDSDATALST.DKEY + FROM + hdsTools.T_HDSDATALST.TableName + WHERE + hdsTools.T_HDSDATALST.NODE_ID + " = ?"
                         + " AND " + hdsTools.T_HDSDATALST.SRVPRFDB + " = ?" + " AND " + hdsTools.T_HDSDATALST.PRFCODE + " = ?" + " AND "
                         + hdsTools.T_HDSDATALST.OBJ_DKEY + " = ?" + " AND " + hdsTools.T_HDSDATALST.NAME + " = ?" + " AND "
                         + hdsTools.T_HDSDATALST.USERCREAT + " = ?" + " AND " + hdsTools.T_HDSDATALST.DATECREAT + " = ?" + " AND "
                         + hdsTools.T_HDSDATALST.NUMORDER + " = ?" + " ORDER BY " + hdsTools.T_HDSDATALST.DKEY + DESC;
               clsStaticData.tra.debug("addObjToNode query : " + sSQL);
               rs = dbHds.execQueryPrepareStatement(hdsTools.T_HDSDATALST.TableName , sSQL , lFields2);
               if ((rs != null) && (rs.next()))
               {
                    long lEnd = System.currentTimeMillis();
                    ESPRF prfURI = new ESPRF(ESPRF.toURI(sProfileDBName , sProfileCode , ""));
                    bamTools.logActionSrv(bamActionsHDS.TREEActions.SHAREOBJ , ServiceManager.serviceList.STR_HDS , "" , String.valueOf(lNodeIdArg) ,
                              sObjName , "" , null , prfURI , lEnd - lBegin , "1" , null);
                    lReturn = rs.getLong(1);
               }
               
          }
          catch (Exception e)
          {
               lReturn = hdsTools.infoReturn._lError;
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               
               DBUtil.closeRS(rsMaxNumOrder);
               DBUtil.closeRS(rs);
               portalDB.close();
               if(modify == null)
               {
            	   dbHds.close();
               }
          }
          return lReturn;
     }
     
     /**
      * Mettre a jour les numeros d'ordre
      * 
      * @param dbHds
      *             Hds Cnx
      * @param lNodeIdArg
      *             identifiant du noeud parent
      * @param lNumOrderStart
      *             A prtir de quel rang
      * @param bPlus
      *             + ou -
      * @return true/false
      */
     private boolean updNumOrder(DBUtil dbHds, long lNodeIdArg, long lNumOrderStart, boolean bPlus)
     {
//          boolean bReturn;
//          String sSql , sOperation , sOperator;
//          bReturn = false;
//          try
//          {
//               if (bPlus)
//               {
//                    sOperation = "+";
//               }
//               else
//               {
//                    sOperation = "-";
//               }
//               if (lNumOrderStart == 1)
//               {
//                    sOperator = ">";
//               }
//               else
//               {
//                    sOperator = ">";
//               }
//               sSql = "UPDATE " + hdsTools.T_HDSDATALST.TableName + " SET " + hdsTools.T_HDSDATALST.NUMORDER + " = " + hdsTools.T_HDSDATALST.NUMORDER
//                         + sOperation + "1 WHERE " + hdsTools.T_HDSDATALST.NODE_ID + " = " + String.valueOf(lNodeIdArg) + " AND "
//                         + hdsTools.T_HDSDATALST.NUMORDER + sOperator + String.valueOf(lNumOrderStart);
//               clsStaticData.tra.debug("updNumOrder query : " + sSql);
//               if (dbHds.execModify(sSql) > 0)
//               {
//                    bReturn = true;
//               }
//          }
//          catch (Exception e)
//          {
//               clsStaticData.tra.error(e.getMessage() , e);
//          }
          
          return true;
     }
     
}