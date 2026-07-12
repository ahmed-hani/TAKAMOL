/*
 * Created on 25 mars 2005
 */
package es.cls.core.sysobjects;

import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import org.jdom.Element;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.container.RightServiceContainer;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.search.sql.ESASQL;
import es.cls.core.sysobjects.MenuAPI.candidateMenu;
import es.cls.core.sysobjects.RoleAPI.RoleTablesFields;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.srv.core.sysobjects.CoreMng;

/**
 * </br>
 * $Revision: 1.35.2.2 $ </br>
 * $Date: 2016/03/02 15:14:48 $
 */
public class AppAPI {

    /**
     * Table CSAPPS
     */
    public static final class AppFields {
        public static final String S_CST_TABLENAME   = "CSAPPS";

        public static final String S_CST_DKEY        = "DKEY";

        public static final String S_CST_APP_NAME    = "APPNAME";

        public static final String S_CST_APPCAPTION  = "APPCAPTION";

        public static final String S_CST_APPTITLE    = "APPTITLE";

        public static final String SCST_APPDATE      = "APPDATE";

        public static final String S_CST_APPUPD      = "APPUPD";

        public static final String S_CST_APPOWNER    = "APPOWNER";

        public static final String S_CST_APPICON     = "APPICON";

        public static final String S_CST_APPDESC     = "APPDESC";

        public static final String S_CST_APPMENUNAME = "APPMENUNAME";

    }

    /**
     * Table CSAPPTABLES
     */
    public static final class AppTablesFields {
        public static final String S_CST_TABLENAME = "CSAPPTABLES";

        public static final String S_CST_DKEY      = "DKEY";

        public static final String S_CST_APPKEY    = "APPKEY";

        public static final String S_CST_TABLEKEY  = "TABLEKEY";

        public static final String S_CST_PERM      = "PERM";
    }

    /**
     * Table CSAPPMENUS
     */
    public static final class AppMenusFields {
        public static final String S_CST_TABLENAME = "CSAPPMENUS";

        public static final String S_CST_DKEY      = "DKEY";

        public static final String S_CST_APPKEY    = "APPKEY";

        public static final String S_CST_MENUKEY   = "MENUKEY";

        public static final String S_CST_PERM      = "PERM";
    }

    /**
     * Table CSAPPSTYLES
     */
    public static final class AppStylesFields {
        public static final String S_CST_TABLENAME = "CSAPPSTYLES";

        public static final String S_CST_DKEY      = "DKEY";

        public static final String S_CST_APPKEY    = "APPKEY";

        public static final String S_CST_CSSKEY    = "CSSKEY";

        public static final String S_CST_PERM      = "PERM";
    }

    /**
     * Table CSAPPFORMS
     */
    public static final class AppFormsFields {
        public static final String S_CST_TABLENAME = "CSAPPFORMS";

        public static final String S_CST_DKEY      = "DKEY";

        public static final String S_CST_APPKEY    = "APPKEY";

        public static final String S_CST_FORMKEY   = "FORMKEY";

        public static final String S_CST_PERM      = "PERM";
    }

    public static final class AppRightServiceFields {
        public static final String FIELD_R_ACTORTYPE = "R_ACTORTYPE";

        public static final String FIELD_R_ACTOR     = "R_ACTOR";

        public static final String FIELD_R_DBNAME    = "R_DBNAME";

        public static final String FIELD_R_TABLENAME = "R_TABLENAME";

        public static final String FIELD_R_RECORDKEY = "R_RECORDKEY";

        public static final String FIELD_R_SUPPID    = "R_SUPPID";

        public static final String FIELD_R_RULENAME  = "R_RULENAME";

        public static final String FIELD_R_VALUE     = "R_VALUE";

    }

    public static class candidateApp {

        private long   lAppID;

        private String sAppName;

        private String sAppCaption;

        private String sAppTitle;

        private String sAppDate;

        private String sAppUpd;

        private String sAppOwner;

        private String sAppIcon;

        private String sAppDesc;

        private String sAppMenu;

        public candidateApp() {
            lAppID = -1;
            sAppName = null;
        }

        public long getAppID() {
            return lAppID;
        }

        public String getAppName() {
            return sAppName;
        }

        public String getAppCaption() {
            return sAppCaption;
        }

        public String getAppTitle() {
            return sAppTitle;
        }

        public String getAppDate() {
            return sAppDate;
        }

        public String getAppUpd() {
            return sAppUpd;
        }

        public String getAppOwner() {
            return sAppOwner;
        }

        public String getAppIcon() {
            return sAppIcon;
        }

        public String getAppDesc() {
            return sAppDesc;
        }

        public String getAppMenu() {
            return sAppMenu;
        }
    }

    private static String        _sCstApplication = "Application";

    private candidateApp         theApp;

    private boolean              bIsValid;

    private Vector<DBUtil.Field> vectFields;

    protected int                iFrom;

    /**
     * Constructeur
     * 
     * @param lAppId
     *            Identifiant application
     * @throws ESException
     */
    public AppAPI(long lAppId) throws ESException {
        iFrom = ToolsAPI.LoadFrom.I_CST_UNKNOWN;
        theApp = new candidateApp();
        theApp.lAppID = lAppId;
        bIsValid = load();
        vectFields = new Vector<DBUtil.Field>();
        if (!bIsValid) {
            throw new ESException(
                    "ApplicationNotFound",
                    new String[] { String.valueOf(theApp.lAppID) });
        }
    }

    /**
     * Constructeur
     * 
     * @param sAppName
     *            Nom de l'application
     * @throws ESException
     */
    public AppAPI(String sAppName) throws ESException {
        iFrom = ToolsAPI.LoadFrom.I_CST_UNKNOWN;
        theApp = new candidateApp();
        theApp.sAppName = sAppName;
        bIsValid = load();
        vectFields = new Vector<DBUtil.Field>();
        if (!bIsValid) {
            throw new ESException("ApplicationNotFound", new String[] { theApp.sAppName });
        }
    }

    /**
     * Initialisation d'un CNX JDBC (DBUtil)
     * 
     * @return DBUtil
     */
    private DBUtil initCnx() throws Exception {
        DBUtil dbReturn;
        dbReturn = null;
        dbReturn = new DBUtil(clsStaticData.strSecurityDB);
        return dbReturn;
    }

    /**
     * Fermer connexion
     * 
     * @param dbCnx
     *            DBUtil
     */
    private void closeCnx(DBUtil dbCnx) {
        DBUtil.close(dbCnx);
    }

    /**
     * Charger le rôle
     * 
     * @return true/false
     */
    private boolean load() {
        boolean bReturn;
        bReturn = execQry();
        if (!bReturn) {
            // Load from XML ?
            iFrom = ToolsAPI.LoadFrom.I_CST_XML;
            // TODO LOAD FROM ?
        }
        return bReturn;
    }

    /**
     * Select de l'application
     * 
     * @return true/false
     */
    private boolean execQry() {
        boolean bReturn;
        ResultSet rsApp;
        DBUtil dbCnx;
        dbCnx = null;

        bReturn = false;
        List<Field> vFieldsRS = new ArrayList<>();
        vFieldsRS.add(new Field(AppFields.S_CST_DKEY));
        vFieldsRS.add(new Field(AppFields.S_CST_APP_NAME));
        vFieldsRS.add(new Field(AppFields.S_CST_APPCAPTION));
        vFieldsRS.add(new Field(AppFields.S_CST_APPTITLE));
        vFieldsRS.add(new Field(AppFields.SCST_APPDATE));
        vFieldsRS.add(new Field(AppFields.S_CST_APPUPD));
        vFieldsRS.add(new Field(AppFields.S_CST_APPOWNER));
        vFieldsRS.add(new Field(AppFields.S_CST_APPICON));
        vFieldsRS.add(new Field(AppFields.S_CST_APPDESC));
        vFieldsRS.add(new Field(AppFields.S_CST_APPMENUNAME));

        List<Field> vFieldsWhere = new ArrayList<>();
        if (theApp.lAppID != -1) {
            vFieldsWhere.add(new Field(AppFields.S_CST_DKEY, theApp.lAppID, Types.BIGINT));
        }
        else {
            vFieldsWhere.add(new Field(AppFields.S_CST_APP_NAME, theApp.sAppName, Types.VARCHAR));
        }
        rsApp = null;
        try {
            dbCnx = initCnx();
            rsApp = dbCnx.execQueryPrepareStatement(AppFields.S_CST_TABLENAME,
                                                    vFieldsRS,
                                                    vFieldsWhere);

            if (rsApp != null) {
                if (rsApp.next()) {
                    theApp.lAppID = rsApp.getLong(AppFields.S_CST_DKEY);
                    theApp.sAppName = rsApp.getString(AppFields.S_CST_APP_NAME);
                    theApp.sAppCaption = rsApp.getString(AppFields.S_CST_APPCAPTION);
                    theApp.sAppTitle = rsApp.getString(AppFields.S_CST_APPTITLE);
                    theApp.sAppDate = rsApp.getString(AppFields.SCST_APPDATE);
                    theApp.sAppUpd = rsApp.getString(AppFields.S_CST_APPUPD);
                    theApp.sAppOwner = rsApp.getString(AppFields.S_CST_APPOWNER);
                    theApp.sAppIcon = rsApp.getString(AppFields.S_CST_APPICON);
                    theApp.sAppDesc = rsApp.getString(AppFields.S_CST_APPDESC);
                    theApp.sAppMenu = rsApp.getString(AppFields.S_CST_APPMENUNAME);
                    bReturn = true;
                    iFrom = ToolsAPI.LoadFrom.I_CST_SQL;
                }
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rsApp);
            closeCnx(dbCnx);
        }
        return bReturn;
    }

    /**
     * Application valide ou non
     * 
     * @return true/false
     */
    public boolean isValid() {
        return bIsValid;
    }

    /**
     * Fermer
     */
    public void close() {
    }

    /**
     * (non-Javadoc)
     * 
     * @see java.lang.Object#finalize()
     */
    @Override
    protected void finalize() throws Throwable {
        try {
            close();
        }
        finally {
            super.finalize();
        }
    }

    /**
     * Obtenir l'application
     * 
     * @return candidateApp
     */
    public candidateApp getApp() {
        return theApp;
    }

    /**
     * Renseigner l'élément DOM
     * 
     * @param elt
     *            Element DOM à mettre à jour
     * @param sInfo
     *            Tag de l'info
     * @param sValue
     *            Valeur de l'info
     * @see getXml
     */
    private void addInfo(Element elt, String sInfo, String sValue) {
        Element eltInfo;
        eltInfo = new Element(sInfo);
        eltInfo.setText(sValue);
        elt.addContent(eltInfo);
    }

    /**
     * Description JDOM de l'objet
     * 
     * @return Element JDOM
     */
    public Element getJDOM() {
        Element eltReturn;
        eltReturn = new Element(_sCstApplication);
        addInfo(eltReturn, AppFields.S_CST_DKEY, String.valueOf(theApp.lAppID));
        addInfo(eltReturn, AppFields.S_CST_APP_NAME, theApp.sAppName);
        addInfo(eltReturn, AppFields.S_CST_APPCAPTION, ESATools.translate(theApp.sAppCaption));
        addInfo(eltReturn, AppFields.S_CST_APPTITLE, ESATools.translate(theApp.sAppTitle));
        addInfo(eltReturn, AppFields.SCST_APPDATE, theApp.sAppDate);
        addInfo(eltReturn, AppFields.S_CST_APPUPD, theApp.sAppUpd);
        addInfo(eltReturn, AppFields.S_CST_APPOWNER, theApp.sAppOwner);
        addInfo(eltReturn, AppFields.S_CST_APPICON, theApp.sAppIcon);
        addInfo(eltReturn, AppFields.S_CST_APPDESC, theApp.sAppDesc);
        addInfo(eltReturn, AppFields.S_CST_APPMENUNAME, theApp.sAppMenu);
        return eltReturn;
    }

    /**
     * Prépare et met à jour un champ
     * 
     * @param sFieldName
     *            Nom du champ
     * @param sFieldValue
     *            Valeur du champ
     * @return true / false
     * @see AppAPI.AppFields
     */
    public boolean updateFieldApp(String sFieldName, String sFieldValue) {
        prepareUpdateApp(sFieldName, sFieldValue);
        return doUpdateApp();
    }

    /**
     * Prépare la mise à jour d'un champ de la table
     * 
     * @param sFieldName
     *            Nom du champ AppAPI
     * @param sFieldValue
     *            Valeur du champ
     * @see AppAPI.AppFields
     */
    public void prepareUpdateApp(String sFieldName, String sFieldValue) {
        if (!sFieldName.equals(AppFields.S_CST_DKEY)) {
            vectFields.add(new DBUtil.Field(sFieldName, sFieldValue));
        }
    }

    /**
     * Modifier l'application
     * 
     * @return true/false
     */
    public boolean doUpdateApp() {
        boolean bReturn;

        bReturn = false;
        if (vectFields.size() > 0) {
            DBUtil dbCnx;

            dbCnx = null;
            try {
                dbCnx = initCnx();
                dbCnx.execUpdatePrepareStatement(AppFields.S_CST_TABLENAME,
                                                 vectFields,
                                                 AppFields.S_CST_DKEY + " = " + theApp.lAppID);
                bReturn = true;
                // re init App
                execQry();
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            finally {
                closeCnx(dbCnx);
            }
            vectFields.clear();
        }
        return bReturn;
    }

    /**
     * Ajouter une table à l'application
     * 
     * @param objTable
     *            Objet table
     * @return Nombre de tables ajoutées à l'application
     * @see TableAPI
     */
    public int assignTable(TableAPI objTable) {
        Vector<TableAPI> vectTable;
        vectTable = new Vector<TableAPI>();
        vectTable.add(objTable);
        return assignTables(vectTable);
    }

    /**
     * L'application accède à la table
     * 
     * @param objTable
     *            Objet Table
     * @return Id droit ou -1
     * @see TableAPI
     */
    private long existTable(TableAPI objTable) {
        long lReturn;
        lReturn = -1;
        if (objTable.isValid()) {
            DBUtil dbCnx;
            ResultSet rs;
            List<Field> vFieldsRS = new ArrayList<>();
            vFieldsRS.add(new Field(AppTablesFields.S_CST_DKEY));
            List<Field> vFieldsWhere = new ArrayList<>();
            vFieldsWhere.add(new Field(
                    AppTablesFields.S_CST_TABLEKEY,
                    objTable.getTable().getTableID(),
                    Types.BIGINT));
            vFieldsWhere.add(new Field(AppTablesFields.S_CST_APPKEY, theApp.lAppID, Types.BIGINT));
            dbCnx = null;
            rs = null;
            try {
                dbCnx = initCnx();
                rs = dbCnx.execQueryPrepareStatement(AppTablesFields.S_CST_TABLENAME,
                                                     vFieldsRS,
                                                     vFieldsWhere);
                if (rs != null) {
                    if (rs.next()) {
                        lReturn = rs.getLong(AppTablesFields.S_CST_DKEY);
                    }
                }
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            finally {
                DBUtil.closeRS(rs);
                closeCnx(dbCnx);
            }
        }
        return lReturn;
    }

    /**
     * Ajouter les tables à l'application
     * 
     * @param vectTables
     *            Vector des tables
     * @return Nombre de tables ajoutées à l'application
     * @see TableAPI
     */
    public int assignTables(Vector<TableAPI> vectTables) {
        int iReturn;
        Vector<DBUtil.Field> vectFields;
        TableAPI objTable;
        iReturn = 0;
        if (vectTables != null && vectTables.size() > 0) {
            DBUtil dbCnx;
            dbCnx = null;
            try {
                dbCnx = initCnx();
                for (int i = 0; i < vectTables.size(); i++) {
                    objTable = vectTables.get(i);
                    if (objTable.isValid()) {
                        vectFields = new Vector<DBUtil.Field>();
                        vectFields.add(new DBUtil.Field(
                                AppTablesFields.S_CST_APPKEY,
                                String.valueOf(theApp.lAppID)));
                        vectFields.add(new DBUtil.Field(
                                AppTablesFields.S_CST_TABLEKEY,
                                String.valueOf(objTable.getTable().getTableID())));
                        vectFields.add(new DBUtil.Field(
                                AppTablesFields.S_CST_PERM,
                                ToolsAPI.FieldsValues.S_CST_PERMYES));
                        try {
                            long lID;
                            lID = existTable(objTable);
                            if (lID == -1) {
                                dbCnx.execInsertPrepareStatement(AppTablesFields.S_CST_TABLENAME,
                                                                 vectFields);
                            }
                            else {
                                dbCnx.execUpdatePrepareStatement(AppTablesFields.S_CST_TABLENAME,
                                                                 vectFields,
                                                                 AppTablesFields.S_CST_DKEY + "=" + String.valueOf(lID));
                            }
                            iReturn++;
                        }
                        catch (Exception e2) {
                            es.cls.core.clsStaticData.tra.error(e2.getMessage(),e2);
                        }
                    }
                }
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            finally {
                closeCnx(dbCnx);
            }
        }
        return iReturn;
    }

    /**
     * Supprimer le lien Application/Menu
     * 
     * @param objMenu
     *            Objet menu
     * @return true/false
     */
    public boolean removeMenu(MenuAPI objMenu) throws ESException {
        boolean bReturn;
        bReturn = false;
        if (objMenu.isValid()) {
            List<Field> whereFields = new ArrayList<>();
            whereFields.add(new Field(
                    AppAPI.AppMenusFields.S_CST_APPKEY,
                    theApp.lAppID,
                    Types.BIGINT));
            whereFields.add(new Field(
                    AppAPI.AppMenusFields.S_CST_MENUKEY,
                    objMenu.getMenu().getMenuID(),
                    Types.BIGINT));
            DBUtil dbCnx;
            dbCnx = null;
            try {
                dbCnx = initCnx();
                if (SqlTool.selectCount(dbCnx, AppAPI.AppMenusFields.S_CST_TABLENAME, whereFields) > 0) {
                    dbCnx.execDeletePrepareStatement(AppAPI.AppMenusFields.S_CST_TABLENAME,
                                                     whereFields);
                }
                bReturn = true;
            }
            catch (Exception e) {
                throw new ESException(e.getMessage(), null);
            }
            finally {
                closeCnx(dbCnx);
            }
        }
        return bReturn;
    }

    /**
     * Supprimer le lien Application/table
     * 
     * @param objTable
     *            Objet table
     * @return true/false
     */
    public boolean removeTable(TableAPI objTable) throws ESException {
        boolean bReturn;
        bReturn = false;
        if (objTable.isValid()) {
            DBUtil dbCnx;
            dbCnx = null;
            List<Field> whereFields = new ArrayList<>();
            whereFields.add(new Field(
                    AppAPI.AppTablesFields.S_CST_APPKEY,
                    theApp.lAppID,
                    Types.BIGINT));
            whereFields.add(new Field(
                    AppAPI.AppTablesFields.S_CST_TABLEKEY,
                    objTable.getTable().getTableID(),
                    Types.BIGINT));
            try {
                dbCnx = initCnx();
                if (SqlTool.selectCount(dbCnx, AppAPI.AppTablesFields.S_CST_TABLENAME, whereFields) > 0) {
                    dbCnx.execDeletePrepareStatement(AppAPI.AppTablesFields.S_CST_TABLENAME,
                                                     whereFields);
                }
                bReturn = true;
            }
            catch (Exception e) {
                throw new ESException(e.getMessage(), null);
            }
            finally {
                closeCnx(dbCnx);
            }
        }
        return bReturn;
    }

    /**
     * Ajouter un menu à l'application
     * 
     * @param objMenu
     *            Objet menu
     * @return Nombre de menus ajoutés à l'application
     * @see MenuAPI
     */
    public int assignMenu(MenuAPI objMenu) {
        Vector<MenuAPI> vectMenus;
        vectMenus = new Vector<MenuAPI>();
        vectMenus.add(objMenu);
        return assignMenus(vectMenus);
    }

    /**
     * Le app accède au menu
     * 
     * @param objMenu
     *            Objet Menu
     * @return Id droit ou -1
     * @see MenuAPI
     */
    private long existMenu(MenuAPI objMenu) {
        long lReturn;
        lReturn = -1;
        if (objMenu.isValid()) {
            DBUtil dbCnx;
            ResultSet rs;
            List<Field> vFieldsRS = new ArrayList<>();
            vFieldsRS.add(new Field(AppMenusFields.S_CST_DKEY));
            List<Field> vFieldsWhere = new ArrayList<>();
            vFieldsWhere.add(new Field(
                    AppMenusFields.S_CST_MENUKEY,
                    objMenu.getMenu().getMenuID(),
                    Types.BIGINT));
            vFieldsWhere.add(new Field(AppMenusFields.S_CST_APPKEY, theApp.lAppID, Types.BIGINT));
            dbCnx = null;
            rs = null;
            try {
                dbCnx = initCnx();

                rs = dbCnx.execQueryPrepareStatement(AppMenusFields.S_CST_TABLENAME,
                                                     vFieldsRS,
                                                     vFieldsWhere);
                if (rs != null) {
                    if (rs.next()) {
                        lReturn = rs.getLong(RoleTablesFields.S_CST_DKEY);
                    }
                }
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            finally {
                DBUtil.closeRS(rs);
                closeCnx(dbCnx);
            }
        }
        return lReturn;
    }

    /**
     * Ajouter les menus à l'application
     * 
     * @param vectMenus
     *            Vector des menus
     * @return Nombre de menus ajoutés à l'application
     * @see MenuAPI
     */
    public int assignMenus(Vector<MenuAPI> vectMenus) {
        int iReturn;
        Vector<DBUtil.Field> vectFields;
        MenuAPI objMenu;
        iReturn = 0;
        if (vectMenus != null && vectMenus.size() > 0) {
            DBUtil dbCnx;
            dbCnx = null;
            try {
                dbCnx = initCnx();
                for (int i = 0; i < vectMenus.size(); i++) {
                    objMenu = vectMenus.get(i);
                    if (objMenu.isValid()) {
                        vectFields = new Vector<DBUtil.Field>();
                        vectFields.add(new DBUtil.Field(
                                AppMenusFields.S_CST_APPKEY,
                                String.valueOf(theApp.lAppID)));
                        vectFields.add(new DBUtil.Field(
                                AppMenusFields.S_CST_MENUKEY,
                                String.valueOf(objMenu.getMenu().getMenuID())));
                        vectFields.add(new DBUtil.Field(
                                AppMenusFields.S_CST_PERM,
                                ToolsAPI.FieldsValues.S_CST_PERMYES));
                        try {

                            long lId;
                            lId = existMenu(objMenu);
                            if (lId == -1) {
                                dbCnx.execInsertPrepareStatement(AppMenusFields.S_CST_TABLENAME,
                                                                 vectFields);
                            }
                            else {
                                dbCnx.execUpdatePrepareStatement(AppMenusFields.S_CST_TABLENAME,
                                                                 vectFields,
                                                                 AppMenusFields.S_CST_DKEY + " = " + String.valueOf(lId));
                            }
                            iReturn++;
                        }
                        catch (Exception e2) {
                            es.cls.core.clsStaticData.tra.error(e2.getMessage(),e2);
                        }
                    }
                }
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            finally {
                closeCnx(dbCnx);
            }
        }
        return iReturn;
    }

    /**
     * Obtenir la liste de menus de l'application
     * 
     * @return Vector des menus
     * @see MenuAPI
     */
    public Vector<MenuAPI> getMenus() {
        return getMenus(null, true, null);
    }

    public Vector<Long> getMenusId() {
        return getMenusId(null, true, null);
    }

    /**
     * Obtenir la liste de menus de l'application
     * 
     * @param sFieldOrderBy
     *            CSMENU field name
     * @param bAsc
     *            Order by Asc or Desc
     * @param sFilter
     *            Filter value
     * @return Vector des menus
     * @see MenuAPI
     */
    public Vector<MenuAPI> getMenus(String sFieldOrderBy, boolean bAsc, String sFilter) {
        Vector<MenuAPI> vectReturn;
        String sQryMenus;
        ResultSet rsMenus;
        DBUtil dbCnx;
        dbCnx = null;
        vectReturn = new Vector<MenuAPI>();
        List<Field> vFields = new ArrayList<>();
        if (sFieldOrderBy == null || sFieldOrderBy.length() == 0) {
            sFieldOrderBy = MenuAPI.MenuFields.S_CST_MENUNAME;
        }
        
        sQryMenus = "SELECT " + " appmenus." + AppMenusFields.S_CST_MENUKEY + " , menus." + sFieldOrderBy + " ,menus."+MenuAPI.MenuFields.S_CST_MENUNAME+", menus."+MenuAPI.MenuFields.S_CST_MENUCAPTION+", menus."+MenuAPI.MenuFields.S_CST_MENUTITLE+", menus."+MenuAPI.MenuFields.S_CST_MENUICON+",  menus."+MenuAPI.MenuFields.S_CST_MENUADMIN+", menus."+MenuAPI.MenuFields.S_CST_MENUPARENTMENU+", menus.RANK"+", menus."+MenuAPI.MenuFields.S_CST_MENUACTION+", menus."+MenuAPI.MenuFields.S_CST_MENUTARGET+", menus."+MenuAPI.MenuFields.S_CST_MENUJSBLOC+", menus."+MenuAPI.MenuFields.S_CST_MENUEXMODE+", menus."+MenuAPI.MenuFields.S_CST_MENUAPPLIC+", menus."+MenuAPI.MenuFields.S_CST_MENUDDEFAULT+", menus."+MenuAPI.MenuFields.S_CST_MENUMOUSEOVER+", menus."+MenuAPI.MenuFields.S_CST_MENUCLICK+", menus."+MenuAPI.MenuFields.S_CST_MENUSELECTED+", menus."+MenuAPI.MenuFields.S_CST_MENUINACTIVE+" "+ ESASQL.SQLSyntax.CST_FROM + " " + MenuAPI.MenuFields.S_CST_TABLENAME + " menus, " + AppMenusFields.S_CST_TABLENAME + " appmenus " + " WHERE " + " appmenus." + AppMenusFields.S_CST_PERM + " = ? " + " AND " + " appmenus." + AppMenusFields.S_CST_MENUKEY + " = " + " menus." + MenuAPI.MenuFields.S_CST_DKEY + " AND " + " appmenus." + AppMenusFields.S_CST_APPKEY + " = ? ";

        vFields.add(new Field(
                AppMenusFields.S_CST_PERM,
                ToolsAPI.FieldsValues.S_CST_PERMYES,
                Types.VARCHAR));
        vFields.add(new Field(AppMenusFields.S_CST_APPKEY, theApp.lAppID, Types.BIGINT));
        if (sFilter != null && sFilter.length() > 0) {
            if (sFilter.indexOf("%") == -1) {
                sFilter += "%";
            }
            sQryMenus += " " + ESASQL.SQLSyntax.CST_AND + " menus." + sFieldOrderBy + " " + ESASQL.SQLSyntax.CST_LIKE + " ? ";
            vFields.add(new Field(sFieldOrderBy, sFilter, Types.VARCHAR));
        }
        sQryMenus += " " + ESASQL.SQLSyntax.CST_ORDERBY + " 2 " + (bAsc ? ESASQL.SQLSyntax.CST_ASC : ESASQL.SQLSyntax.CST_DESC);
        if("DMS".equalsIgnoreCase(this.getApp().getAppName())){
        	sQryMenus += " , MENUKEY asc";
        }
        rsMenus = null;
        try {
            dbCnx = initCnx();
            rsMenus = dbCnx.execQueryPrepareStatement(MenuAPI.MenuFields.S_CST_TABLENAME,
                                                      sQryMenus,
                                                      vFields);
            if (rsMenus != null) {
                MenuAPI objMenu;
                while (rsMenus.next()) {
                	
                    objMenu = new MenuAPI();
                    objMenu.getMenu().setlMenuID(rsMenus.getLong(AppMenusFields.S_CST_MENUKEY));
                    objMenu.getMenu().setsMenuName(rsMenus.getString("NAME"));
                    objMenu.getMenu().setsMenuCaption(rsMenus.getString("CAPTION"));
                    objMenu.getMenu().setsMenuTitle(rsMenus.getString("TITLE"));
                    objMenu.getMenu().setsMenuIcon(rsMenus.getString("ICON"));
                    objMenu.getMenu().setlMenuRank(rsMenus.getLong("RANK"));
                    objMenu.getMenu().setsMenuAdmin(rsMenus.getString("ADMIN"));
                    objMenu.getMenu().setsMenuParentMenu(rsMenus.getString("PARENTMENU"));
                    objMenu.getMenu().setsMenuAction(rsMenus.getString("ACTION"));
                    objMenu.getMenu().setsMenuTarget(rsMenus.getString("TARGET"));
                    objMenu.getMenu().setsMenuJsBloc(rsMenus.getString("JSBLOC"));
                    objMenu.getMenu().setsMenuExMode(rsMenus.getString("EXMODE"));
                    objMenu.getMenu().setsMenuApplic(rsMenus.getString("APPLIC"));
                    objMenu.getMenu().setsMenuDefault(rsMenus.getString("DDEFAULT"));
                    objMenu.getMenu().setsMenuMouseOver(rsMenus.getString("MOUSEOVER"));
                    objMenu.getMenu().setsMenuClick(rsMenus.getString("CLICK"));
                    objMenu.getMenu().setsMenuSelected(rsMenus.getString("SELECTED"));
                    objMenu.getMenu().setsMenuInactive(rsMenus.getString("INACTIVE"));
                        
                    vectReturn.add(objMenu);

                }
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rsMenus);
            closeCnx(dbCnx);
        }
        return vectReturn;
    }

    public Vector<Long> getMenusId(String sFieldOrderBy, boolean bAsc, String sFilter) {
        Vector<Long> vectReturn;
        String sQryMenus;
        ResultSet rsMenus;
        DBUtil dbCnx;
        dbCnx = null;
        vectReturn = new Vector<Long>();
        List<Field> vFields = new ArrayList<>();
        if (sFieldOrderBy == null || sFieldOrderBy.length() == 0) {
            sFieldOrderBy = MenuAPI.MenuFields.S_CST_MENUNAME;
        }
        sQryMenus = "SELECT " + " appmenus." + AppMenusFields.S_CST_MENUKEY + " , menus." + sFieldOrderBy + " " + ESASQL.SQLSyntax.CST_FROM + " " + MenuAPI.MenuFields.S_CST_TABLENAME + " menus, " + AppMenusFields.S_CST_TABLENAME + " appmenus " + " WHERE " + " appmenus." + AppMenusFields.S_CST_PERM + " = ? " + " AND " + " appmenus." + AppMenusFields.S_CST_MENUKEY + " = " + " menus." + MenuAPI.MenuFields.S_CST_DKEY + " AND " + " appmenus." + AppMenusFields.S_CST_APPKEY + " = ? ";

        vFields.add(new Field(
                AppMenusFields.S_CST_PERM,
                ToolsAPI.FieldsValues.S_CST_PERMYES,
                Types.VARCHAR));
        vFields.add(new Field(AppMenusFields.S_CST_APPKEY, theApp.lAppID, Types.BIGINT));
        if (sFilter != null && sFilter.length() > 0) {
            if (sFilter.indexOf("%") == -1) {
                sFilter += "%";
            }
            sQryMenus += " " + ESASQL.SQLSyntax.CST_AND + " menus." + sFieldOrderBy + " " + ESASQL.SQLSyntax.CST_LIKE + " ? ";
            vFields.add(new Field(sFieldOrderBy, sFilter, Types.VARCHAR));
        }
        sQryMenus += " " + ESASQL.SQLSyntax.CST_ORDERBY + " 2 " + (bAsc ? ESASQL.SQLSyntax.CST_ASC : ESASQL.SQLSyntax.CST_DESC);
        rsMenus = null;
        try {
            dbCnx = initCnx();
            rsMenus = dbCnx.execQueryPrepareStatement(MenuAPI.MenuFields.S_CST_TABLENAME,
                                                      sQryMenus,
                                                      vFields);
            if (rsMenus != null) {
                MenuAPI objMenu;
                while (rsMenus.next()) {
                        vectReturn.add(rsMenus.getLong(AppMenusFields.S_CST_MENUKEY));
                }
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rsMenus);
            closeCnx(dbCnx);
        }
        return vectReturn;
    }

    
    /**
     * Obtenir la liste de menus dont le champ application est renseigné
     * 
     * @return Vector des menus
     * @see MenuAPI
     */
    public Vector<MenuAPI> getMenusApplic() {
        Vector<MenuAPI> vectReturn;
        ResultSet rsMenus;
        DBUtil dbCnx;
        dbCnx = null;
        vectReturn = new Vector<MenuAPI>();
        List<Field> vFieldsRS = new ArrayList<>();
        vFieldsRS.add(new Field(MenuAPI.MenuFields.S_CST_DKEY));
        List<Field> vFieldsWhere = new ArrayList<>();
        vFieldsWhere.add(new Field(
                MenuAPI.MenuFields.S_CST_MENUAPPLIC,
                getApp().sAppName,
                Types.VARCHAR));
        rsMenus = null;
        try {
            dbCnx = initCnx();
            rsMenus = dbCnx.execQueryPrepareStatement(MenuAPI.MenuFields.S_CST_TABLENAME,
                                                      vFieldsRS,
                                                      vFieldsWhere);
            if (rsMenus != null) {
                MenuAPI objMenu;
                while (rsMenus.next()) {
                    objMenu = new MenuAPI(rsMenus.getLong(MenuAPI.MenuFields.S_CST_DKEY));
                    if (objMenu.isValid()) {
                        vectReturn.add(objMenu);
                    }
                }
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rsMenus);
            closeCnx(dbCnx);
        }
        return vectReturn;
    }

    /**
     * Ajouter un formulaire à l'application
     * 
     * @param objForm
     *            Objet form
     * @return Nombre de formulaires ajoutés à l'application
     * @see FormAPI
     */
    public int assignForm(FormAPI objForm) {
        List<FormAPI> listForms;
        listForms = new ArrayList<FormAPI>();
        listForms.add(objForm);
        return assignForms(listForms);
    }

    public int assignForms(List<FormAPI> listForms) {
        int iReturn;
        Vector<DBUtil.Field> vectFields;
        FormAPI objForm;
        iReturn = 0;
        if (listForms != null && listForms.size() > 0) {
            DBUtil dbCnx;
            dbCnx = null;
            try {
                dbCnx = initCnx();
                for (FormAPI formAPI : listForms) {
                    objForm = formAPI;
                    if (objForm.isValid()) {
                        vectFields = new Vector<DBUtil.Field>();
                        vectFields.add(new DBUtil.Field(
                                AppFormsFields.S_CST_APPKEY,
                                String.valueOf(theApp.lAppID)));
                        vectFields.add(new DBUtil.Field(
                                AppFormsFields.S_CST_FORMKEY,
                                String.valueOf(objForm.getForm().getlFormID())));
                        vectFields.add(new DBUtil.Field(
                                AppFormsFields.S_CST_PERM,
                                ToolsAPI.FieldsValues.S_CST_PERMYES));
                        try {
                            long lId;
                            lId = existForm(objForm);
                            if (lId == -1) {
                                dbCnx.execInsertPrepareStatement(AppFormsFields.S_CST_TABLENAME,
                                                                 vectFields);
                            }
                            else {
                                dbCnx.execUpdatePrepareStatement(AppFormsFields.S_CST_TABLENAME,
                                                                 vectFields,
                                                                 AppFormsFields.S_CST_DKEY + " = " + String.valueOf(lId));
                            }
                            iReturn++;
                        }
                        catch (Exception e2) {
                            es.cls.core.clsStaticData.tra.error(e2.getMessage(),e2);
                        }
                    }
                }
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            finally {
                closeCnx(dbCnx);
            }
        }
        return iReturn;
    }

    /**
     * Le app accède au formulaire
     * 
     * @param objForm
     *            Objet Form
     * @return Id droit ou -1
     * @see FormAPI
     */
    private long existForm(FormAPI objForm) {
        long lReturn;
        lReturn = -1;
        if (objForm.isValid()) {
            DBUtil dbCnx;
            ResultSet rs;
            List<Field> lFieldsRS = new ArrayList<>();
            lFieldsRS.add(new Field(AppFormsFields.S_CST_DKEY));
            List<Field> lFieldsWhere = new ArrayList<>();
            lFieldsWhere.add(new Field(
                    AppFormsFields.S_CST_FORMKEY,
                    objForm.getForm().getlFormID(),
                    Types.BIGINT));
            lFieldsWhere.add(new Field(AppFormsFields.S_CST_APPKEY, theApp.lAppID, Types.BIGINT));
            dbCnx = null;
            rs = null;
            try {
                dbCnx = initCnx();
                rs = dbCnx.execQueryPrepareStatement(AppFormsFields.S_CST_TABLENAME,
                                                     lFieldsRS,
                                                     lFieldsWhere);
                if (rs != null) {
                    if (rs.next()) {
                        lReturn = rs.getLong(RoleTablesFields.S_CST_DKEY);
                    }
                }
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            finally {
                DBUtil.closeRS(rs);
                closeCnx(dbCnx);
            }
        }
        return lReturn;
    }

    /**
     * Obtenir la liste de formulaires de l'application
     * 
     * @return List des forms
     * @see FromAPI
     */
    public List<FormAPI> getForms() {
        return getForms(null, true, null);
    }

    /**
     * Obtenir la liste de formulaires de l'application
     * 
     * @param sFieldOrderBy
     *            CSFORMS field name
     * @param bAsc
     *            Order by Asc or Desc
     * @param sFilter
     *            Filter value
     * @return List des formulaires
     * @see FormAPI
     */
    private List<FormAPI> getForms(String sFieldOrderBy, boolean bAsc, String sFilter) {
        List<FormAPI> listReturn;
        String sQryForms;
        ResultSet rsForms;
        DBUtil dbCnx;
        dbCnx = null;
        listReturn = new ArrayList<FormAPI>();
        List<Field> vFields = new ArrayList<>();
        if (sFieldOrderBy == null || sFieldOrderBy.length() == 0) {
            sFieldOrderBy = FormAPI.FormFields.S_CST_FORMNAME;
        }
        sQryForms = "SELECT " + " appforms." + AppFormsFields.S_CST_FORMKEY + " , forms." + sFieldOrderBy + " " + ESASQL.SQLSyntax.CST_FROM + " " + FormAPI.FormFields.S_CST_TABLENAME + " forms, " + AppFormsFields.S_CST_TABLENAME + " appforms " + " WHERE " + " appforms." + AppFormsFields.S_CST_PERM + " = ? " + " AND " + " appforms." + AppFormsFields.S_CST_FORMKEY + " = " + " forms." + FormAPI.FormFields.S_CST_DKEY + " AND " + " appforms." + AppFormsFields.S_CST_APPKEY + " = ? ";

        vFields.add(new Field(
                AppMenusFields.S_CST_PERM,
                ToolsAPI.FieldsValues.S_CST_PERMYES,
                Types.VARCHAR));
        vFields.add(new Field(AppMenusFields.S_CST_APPKEY, theApp.lAppID, Types.BIGINT));
        if (sFilter != null && sFilter.length() > 0) {
            if (sFilter.indexOf("%") == -1) {
                sFilter += "%";
            }
            sQryForms += " " + ESASQL.SQLSyntax.CST_AND + " forms." + sFieldOrderBy + " " + ESASQL.SQLSyntax.CST_LIKE + " ? ";
            vFields.add(new Field(sFieldOrderBy, sFilter, Types.VARCHAR));
        }
        sQryForms += " " + ESASQL.SQLSyntax.CST_ORDERBY + " 2 " + (bAsc ? ESASQL.SQLSyntax.CST_ASC : ESASQL.SQLSyntax.CST_DESC);
        rsForms = null;
        try {
            dbCnx = initCnx();
            rsForms = dbCnx.execQueryPrepareStatement(FormAPI.FormFields.S_CST_TABLENAME,
                                                      sQryForms,
                                                      vFields);
            FormAPI objForm;
            if (rsForms != null) {
                while (rsForms.next()) {
                    objForm = new FormAPI(rsForms.getLong(AppFormsFields.S_CST_FORMKEY));
                    if (objForm.isValid()) {
                        listReturn.add(objForm);
                    }
                }
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rsForms);
            closeCnx(dbCnx);
        }
        return listReturn;
    }

    /**
     * appName peut etre : Public, Demo
     * serviceName peut etre : ais,mms,...
     * 
     * @return Les enregistrements qui sont dans la table csright_serviceName
     */
    public List<CsRightServiceAPI> getRightServices(String tableName, String appName) {
        return getRightServices(null, true, appName, tableName);
    }

    private List<CsRightServiceAPI> getRightServices(
                                                     String sFieldOrderBy,
                                                     boolean bAsc,
                                                     String sFilter,
                                                     String tableName) {
        List<CsRightServiceAPI> listReturn;
        String sQryCsRightServices;
        ResultSet rsCsRightServices;
        DBUtil dbCnx;
        dbCnx = null;
        listReturn = new ArrayList<CsRightServiceAPI>();
        List<Field> vFields = new ArrayList<>();
        if (sFieldOrderBy == null || sFieldOrderBy.length() == 0) {
            sFieldOrderBy = CsRightServiceAPI.CsRightServiceFields.S_CST_R_KEY;
        }
        sQryCsRightServices = ESASQL.SQLSyntax.CST_SELECT + " " + RightServiceContainer.getFieldList() + " " + ESASQL.SQLSyntax.CST_FROM + " " + tableName;
        if (sFilter != null && sFilter.length() > 0) {
            if (sFilter.indexOf("%") == -1) {
                sFilter += "%";
            }
            sQryCsRightServices += " Where " + AppRightServiceFields.FIELD_R_ACTOR + " " + ESASQL.SQLSyntax.CST_LIKE + " ? ";
            vFields.add(new Field(AppRightServiceFields.FIELD_R_ACTOR, sFilter, Types.VARCHAR));
        }
        sQryCsRightServices += " " + ESASQL.SQLSyntax.CST_ORDERBY + " 2 " + (bAsc ? ESASQL.SQLSyntax.CST_ASC : ESASQL.SQLSyntax.CST_DESC);
        rsCsRightServices = null;
        try {
            dbCnx = initCnx();
            rsCsRightServices = dbCnx.execQueryPrepareStatement(tableName,
                                                                sQryCsRightServices,
                                                                vFields);
            CsRightServiceAPI objRightService;
            if (rsCsRightServices != null) {
                while (rsCsRightServices.next()) {
                    objRightService = new CsRightServiceAPI(
                            rsCsRightServices.getString(AppRightServiceFields.FIELD_R_ACTORTYPE),
                            rsCsRightServices.getString(AppRightServiceFields.FIELD_R_ACTOR),
                            rsCsRightServices.getString(AppRightServiceFields.FIELD_R_DBNAME),
                            rsCsRightServices.getString(AppRightServiceFields.FIELD_R_TABLENAME),
                            rsCsRightServices.getString(AppRightServiceFields.FIELD_R_RECORDKEY),
                            rsCsRightServices.getString(AppRightServiceFields.FIELD_R_SUPPID),
                            rsCsRightServices.getString(AppRightServiceFields.FIELD_R_RULENAME),
                            rsCsRightServices.getString(AppRightServiceFields.FIELD_R_VALUE),
                            tableName);
                    if (objRightService.isValid()) {
                        listReturn.add(objRightService);
                    }
                }
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rsCsRightServices);
            closeCnx(dbCnx);
        }
        return listReturn;
    }

    /**
     * Obtenir la liste des tables d'une application
     * 
     * @param sDBName
     *            Nom de la base concernée
     * @return Vector des tables
     * @see TableAPI
     */
    public Vector<TableAPI> getTables(String sDBName) {
        Vector<TableAPI> vectReturn;
        String sQryTables;
        ResultSet rsTables;
        DBUtil dbCnx;
        dbCnx = null;
        vectReturn = new Vector<TableAPI>();
        List<Field> vFields = new ArrayList<>();
        sQryTables = "SELECT appTables." + AppTablesFields.S_CST_TABLEKEY + ", estables." + TableAPI.TableFields.S_CST_TABLE_DBNAME + ", estables." + TableAPI.TableFields.S_CST_TABLE_TABLENAME + " FROM " + AppTablesFields.S_CST_TABLENAME + " appTables, " + TableAPI.TableFields.S_CST_TABLENAME + " estables" + " WHERE " + "estables." + TableAPI.TableFields.S_CST_DKEY + " = " + "appTables." + AppTablesFields.S_CST_TABLEKEY + " AND " + "appTables." + AppTablesFields.S_CST_APPKEY + " = ? " + " AND " + "appTables." + AppTablesFields.S_CST_PERM + " = ? ";
        vFields.add(new Field(AppTablesFields.S_CST_APPKEY, theApp.lAppID, Types.BIGINT));
        vFields.add(new Field(
                AppTablesFields.S_CST_PERM,
                ToolsAPI.FieldsValues.S_CST_PERMYES,
                Types.VARCHAR));
        if (sDBName != null && !sDBName.equals("")) {
            sQryTables += " AND " + "estables." + TableAPI.TableFields.S_CST_TABLE_DBNAME + " = ?";
            vFields.add(new Field(TableAPI.TableFields.S_CST_TABLE_DBNAME, sDBName, Types.VARCHAR));
        }
        sQryTables += " " + ESASQL.SQLSyntax.CST_ORDERBY + " 2,3 " + ESASQL.SQLSyntax.CST_ASC;
        rsTables = null;
        try {
            dbCnx = initCnx();
            rsTables = dbCnx.execQueryPrepareStatement(AppTablesFields.S_CST_TABLENAME,
                                                       sQryTables,
                                                       vFields);
            if (rsTables != null) {
                TableAPI objTable;
                while (rsTables.next()) {
                    objTable = new TableAPI(
                            rsTables.getLong(RoleAPI.RoleTablesFields.S_CST_TABLEKEY));
                    if (objTable.isValid()) {
                        vectReturn.add(objTable);
                    }
                }
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rsTables);
            closeCnx(dbCnx);
        }
        return vectReturn;
    }

    /**
     * Obtenir la liste des rôles
     * 
     * @return Vector des rôles
     * @see RoleAPI
     */
    public Vector<RoleAPI> getRoles() {
        Vector<RoleAPI> vectReturn;
        String sQryRoles;
        ResultSet rsRoles;
        DBUtil dbCnx;
        dbCnx = null;
        vectReturn = new Vector<RoleAPI>();

        sQryRoles = "SELECT roleapp." + RoleAPI.RoleAppsFields.S_CST_ROLEKEY + ", roleT." + RoleAPI.RoleFields.S_CST_ROLENAME + " FROM " + RoleAPI.RoleAppsFields.S_CST_TABLENAME + " roleapp" + " , " + RoleAPI.RoleFields.S_CST_TABLENAME + " roleT" + " WHERE roleapp." + RoleAPI.RoleAppsFields.S_CST_APPKEY + " = ? " + " AND roleapp." + RoleAPI.RoleAppsFields.S_CST_ROLEKEY + " = roleT." + RoleAPI.RoleFields.S_CST_DKEY;
        sQryRoles += " " + ESASQL.SQLSyntax.CST_ORDERBY + " 2 " + ESASQL.SQLSyntax.CST_ASC;

        List<Field> vFields = new ArrayList<>();
        vFields.add(new Field(RoleAPI.RoleAppsFields.S_CST_APPKEY, theApp.lAppID, Types.BIGINT));
        rsRoles = null;
        try {
            dbCnx = initCnx();
            rsRoles = dbCnx.execQueryPrepareStatement(RoleAPI.RoleAppsFields.S_CST_TABLENAME,
                                                      sQryRoles,
                                                      vFields);
            if (rsRoles != null) {
                RoleAPI objRole;
                while (rsRoles.next()) {
                    objRole = new RoleAPI(rsRoles.getLong(RoleAPI.RoleAppsFields.S_CST_ROLEKEY));
                    if (objRole.isValid()) {
                        vectReturn.add(objRole);
                    }
                }
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rsRoles);
            closeCnx(dbCnx);
        }
        return vectReturn;
    }

    /**
     * Supprimer le lien Application/Rôle
     * 
     * @return true/false
     */
    public boolean removeAppRoles() {
        boolean bReturn;
        DBUtil dbCnx;
        dbCnx = null;

        bReturn = false;
        List<Field> whereFields = new ArrayList<>();
        whereFields.add(new Field(RoleAPI.RoleAppsFields.S_CST_APPKEY, theApp.lAppID, Types.BIGINT));
        try {
            dbCnx = initCnx();
            dbCnx.execDeletePrepareStatement(RoleAPI.RoleAppsFields.S_CST_TABLENAME, whereFields);
            bReturn = true;
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            closeCnx(dbCnx);
        }
        return bReturn;
    }

    /**
     * Supprimer le lien Application/Menu
     * 
     * @return true/false
     */
    public boolean removeAppMenus() {
        boolean bReturn;
        DBUtil dbCnx;
        dbCnx = null;

        bReturn = false;
        try {
            dbCnx = initCnx();
            List<Field> whereFields = new ArrayList<>();
            whereFields.add(new Field(
                    AppAPI.AppMenusFields.S_CST_APPKEY,
                    theApp.lAppID,
                    Types.BIGINT));
            dbCnx.execDeletePrepareStatement(AppAPI.AppMenusFields.S_CST_TABLENAME, whereFields);

            List<Field> vFields = new ArrayList<>();
            vFields.add(new Field(MenuAPI.MenuFields.S_CST_MENUAPPLIC, "Admin", Types.VARCHAR));

            whereFields.clear();
            whereFields.add(new Field(
                    MenuAPI.MenuFields.S_CST_MENUAPPLIC,
                    theApp.sAppName,
                    Types.VARCHAR));
            dbCnx.execUpdatePrepareStatement(MenuAPI.MenuFields.S_CST_TABLENAME,
                                             vFields,
                                             whereFields);
            bReturn = true;
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            closeCnx(dbCnx);
        }
        return bReturn;
    }

    /**
     * Supprimer le lien Application/Table
     * 
     * @return true/false
     */
    public boolean removeAppTables() {
        boolean bReturn;
        DBUtil dbCnx;
        dbCnx = null;

        bReturn = false;
        List<Field> whereFields = new ArrayList<>();
        whereFields.add(new Field(AppAPI.AppTablesFields.S_CST_APPKEY, theApp.lAppID, Types.BIGINT));
        try {
            dbCnx = initCnx();
            dbCnx.execDeletePrepareStatement(AppAPI.AppTablesFields.S_CST_TABLENAME, whereFields);
            bReturn = true;
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            closeCnx(dbCnx);
        }
        return bReturn;
    }

    /**
     * Supprimer le lien Application/Form
     * 
     * @return true/false
     */
    public boolean removeAppForms() {
        boolean bReturn;
        DBUtil dbCnx;
        dbCnx = null;

        bReturn = false;
        List<Field> whereFields = new ArrayList<>();
        whereFields.add(new Field(AppAPI.AppFormsFields.S_CST_APPKEY, theApp.lAppID, Types.BIGINT));
        try {
            dbCnx = initCnx();
            dbCnx.execDeletePrepareStatement(AppAPI.AppFormsFields.S_CST_TABLENAME, whereFields);
            bReturn = true;
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            closeCnx(dbCnx);
        }
        return bReturn;
    }

    /**
     * Supprimer le lien Application/CSS (style)
     * 
     * @return true/false
     */
    public boolean removeAppStyles() {
        boolean bReturn;
        DBUtil dbCnx;
        dbCnx = null;

        bReturn = false;
        List<Field> whereFields = new ArrayList<>();
        whereFields.add(new Field(AppAPI.AppStylesFields.S_CST_APPKEY, theApp.lAppID, Types.BIGINT));
        try {
            dbCnx = initCnx();
            dbCnx.execDeletePrepareStatement(AppAPI.AppStylesFields.S_CST_TABLENAME, whereFields);
            bReturn = true;
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            closeCnx(dbCnx);
        }
        return bReturn;
    }

    /**
     * Add a resource directory name to the current application
     * 
     * @param sResType
     *            The resource type. It may be one of the following : "DO",
     *            "MENU", "FORM", "CSS", "FLOW"
     * @param sResName
     *            The resource name (directory or file name). EverSuite is able
     *            to detect the nature of the resource (directory or file)
     * @return Number of inserted records
     */
    public int assignResource(String sResType, String sResName) {

        // following line to suppress warning
        sResType = sResType + "nowarning";
        sResName = sResName + "nowarning";

        int intNbr = 0;
        // TODO
        return intNbr;
    }

    /**
     * Remove a resource directory name from the current application data
     * 
     * @param sResType
     *            The resource type. It may be one of the following: "DO",
     *            "MENU", "FORM", "CSS", "FLOW"
     * @param sResName
     *            The resource name to remove
     * @return Number of deleted records
     */
    public int removeResource(String sResType, String sResName) {

        // following line to suppress warning
        sResType = sResType + "nowarning";
        sResName = sResName + "nowarning";

        int intNbr = 0;
        // TODO
        return intNbr;
    }

    /**
     * List all resources for a given resource type
     * 
     * @param sResType
     *            The resource type. It may be one of the following: "DO",
     *            "MENU", "FORM", "CSS", "FLOW", "*"
     * @return The XML string of the requested resources
     */
    public String listResources(String sResType) {
        // following line to suppress warning
        sResType = sResType + "nowarning";

        String strXml = "";
        // TODO
        return strXml;
    }

    /**
     * Mettre à jour la description de la table pour faire apparaître les droits
     * 
     * @param eltDom
     *            Elément DOM de description de la table
     * @param sLabelRight
     *            Libellé du droit
     * @param bRightValue
     *            Valeur du droit
     */
    private void addTableRight(Element eltDom, String sLabelRight, Boolean bRightValue) {
        eltDom.setAttribute(sLabelRight, ToolsAPI.FieldsValues.getPerm(bRightValue.booleanValue()));
    }

    public Element toJDOMReport() {
        Element eltReturn = getJDOM();
        Vector<RoleAPI> vectRoles = getRoles();

        RoleAPI objRole;
        Element eltRoles = new Element(CoreMng.Params._sCstRolesCategory);
        for (int i = 0; i < vectRoles.size(); i++) {
            objRole = vectRoles.get(i);
            Element eltRole = objRole.getJDOM();
            // /////////////////////////////////////
            Vector<MenuAPI> vectMenusRole = objRole.getMenus(this);
            MenuAPI objMenuRole;
            Element eltMenusRole = new Element(CoreMng.Params._sCstMenusCategory);
            for (int j = 0; j < vectMenusRole.size(); j++) {
                objMenuRole = vectMenusRole.get(j);
                eltMenusRole.addContent(objMenuRole.getJDOM());
            }
            eltRole.addContent(eltMenusRole);

            Vector<RoleAPI.TableRight> vectTablesRole = objRole.getTablesRights(this, null);
            RoleAPI.TableRight objTableRightRole;
            Element eltTables = new Element(CoreMng.Params._sCstTablesCategory);
            for (int j = 0; j < vectTablesRole.size(); j++) {
                objTableRightRole = vectTablesRole.get(j);

                Element eltTableRight = objTableRightRole.getObjTable().getJDOM();
                addTableRight(eltTableRight,
                              RoleAPI.RoleTablesFields.S_CST_QUERYPERM,
                              objTableRightRole.getRightQuery());
                addTableRight(eltTableRight,
                              RoleAPI.RoleTablesFields.S_CST_UPDATEPERM,
                              objTableRightRole.getRightUpdate());
                addTableRight(eltTableRight,
                              RoleAPI.RoleTablesFields.S_CST_DELETEPERM,
                              objTableRightRole.getRightDelete());
                addTableRight(eltTableRight,
                              RoleAPI.RoleTablesFields.S_CST_INSERTPERM,
                              objTableRightRole.getRightInsert());

                eltTables.addContent(eltTableRight);
            }
            eltRole.addContent(eltTables);

            Vector<UserAPI> vectUsersRole = objRole.getUsers(this, null, null, -1, -1);
            UserAPI objUserRole;
            Element eltUsers = new Element(CoreMng.Params._sCstUsersCategory);
            for (int j = 0; j < vectUsersRole.size(); j++) {
                objUserRole = vectUsersRole.get(j);
                eltUsers.addContent(objUserRole.getJDOM());
            }
            eltRole.addContent(eltUsers);
            // /////////////////////////////////////
            eltRoles.addContent(eltRole);
        }
        eltReturn.addContent(eltRoles);

        Vector<TableAPI> vectTables = getTables(null);
        TableAPI objTable;
        Element eltTables = new Element(CoreMng.Params._sCstTablesCategory);
        for (int i = 0; i < vectTables.size(); i++) {
            objTable = vectTables.get(i);
            eltTables.addContent(objTable.getJDOM());
        }
        eltReturn.addContent(eltTables);

        Vector<MenuAPI> vectMenus = getMenus(null, true, null);
        MenuAPI objMenu;
        Element eltMenus = new Element(CoreMng.Params._sCstMenusCategory);
        for (int i = 0; i < vectMenus.size(); i++) {
            objMenu = vectMenus.get(i);
            eltMenus.addContent(objMenu.getJDOM());
        }
        eltReturn.addContent(eltMenus);

        return eltReturn;
    }

}
