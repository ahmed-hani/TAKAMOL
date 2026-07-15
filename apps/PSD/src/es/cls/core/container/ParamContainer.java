package es.cls.core.container;

import java.io.File;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import org.jdom.Element;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.deploy.IDeploy;
import es.cls.core.security.force.ForceDefaultSecurity;
import es.cls.core.tools.xml.clsJDOM;

/**
 * <br/>$Revision: 1.29.2.1 $
 * <br/>$Date: 2016/02/17 17:22:19 $
 */
public class ParamContainer extends Container implements IContainer {
    static public final String STR_FIELD_PARAM_SEQ    = "PARAMSEQ";
    static public final String STR_FIELD_PARAM_CODE   = "PARAMCODE";
    static public final String STR_FIELD_USER_CODE    = "USERCODE";
    static public final String STR_FIELD_DESCRIPTION = "DESCRIPTION";
    static public final String STR_FIELD_CONTENT     = "CONTENT";
    static public final String STR_FIELD_CUSTOMISABLE     = "CUSTOMISABLE";
    static public final String STR_FIELD_CONTROL     = "CONTROL";

    static public final String ATTR_MULTILINES     = "multilines";  // Parameter content contains newlines
    static public final String ATTR_XMLPARAM       = "xmlparam";    // Parameter content starts with "<?xml version="

    static public final String TAGNAME_ROOT        = "params";
    static public final String TAGNAME_PARAM        = "param";
    static public final String TAGNAME_SUBXML      = "subxml";      // The root objet for XML encapsulated into parameter content

    static public final String TAGVALUE_CUSTOMISABLE_ADMIN = clsStaticData.getAdminUserCode();
    static public final String TAGVALUE_CUSTOMISABLE_USER  = "user";
    static final String STR_TABLE_NAME = "CSPARAMS";
    
    private static String handleCustomisable = "";
    
    /**
     * clear parameters for a given service
     * @param serviceName
     */
     public void clearCache(String serviceName) {
         
         if(clsStaticData.isWorkspaceApartFromWebApp() && getConfile()!=null) {
             
             String paramsPath = "apps/"+serviceName+"/conf/param.xml";
             initFromWorkspaceAndWebbApp(paramsPath,TAGNAME_ROOT,TAGNAME_PARAM,STR_FIELD_PARAM_SEQ); 
         }
         else {
             clearCache();
         } 
     }


    public static boolean handleCustomisable() {
        if (handleCustomisable.equalsIgnoreCase("")) {
            DBUtil    db = null;
            ResultSet rs = null;
            try {
                db = new DBUtil();
                String strSql = "select " + STR_FIELD_CUSTOMISABLE + ", " + STR_FIELD_CONTROL + " from CSPARAMS";
                rs = db.execQueryPrepareStatement("CSPARAMS", strSql,  (ArrayList<DBUtil.Field>)null);
               // DBUtil.closeRS(rs);
                handleCustomisable = "true";
            }
            catch (Exception e) {
                handleCustomisable = "false";
            }
            finally {
                DBUtil.closeRS(rs);
                DBUtil.close(db);
            }
        }
        return "true".equalsIgnoreCase(handleCustomisable);
    }

    public static void resetCustomisable() {
        handleCustomisable = "";
    }

    static public class Param extends Container.ContainerObject implements IContainerObject {
        private String fieldPARAMSEQ;
        private String fieldUSERCODE;
        private String fieldDESCRIPTION;
        private String fieldCONTENT;
        private String fieldCUSTOMISABLE;
        private String fieldCONTROL;

        public Param (int referer, String fieldPARAMSEQ, String fieldUSERCODE,  String fieldDESCRIPTION, String fieldCONTENT, String priority) {
            this( referer, fieldPARAMSEQ, fieldUSERCODE,  fieldDESCRIPTION, fieldCONTENT, "", "", priority);
        }

        public Param (int referer, String fieldPARAMSEQ, String fieldUSERCODE,  String fieldDESCRIPTION, String fieldCONTENT, String fieldCUSTOMISABLE, String fieldCONTROL, String priority) {
            super (fieldPARAMSEQ, referer, priority);
            this.fieldPARAMSEQ    = fieldPARAMSEQ;
            this.fieldUSERCODE    = fieldUSERCODE;
            this.fieldDESCRIPTION = fieldDESCRIPTION;
            this.fieldCONTENT     = fieldCONTENT;
            this.fieldCUSTOMISABLE     = fieldCUSTOMISABLE;
            this.fieldCONTROL     = fieldCONTROL;
        }

        public String getValue () {
            return fieldCONTENT;
        }
        public String setValue (String newvalue) {
            ForceDefaultSecurity forcedSecurity = new ForceDefaultSecurity();
            if (!forcedSecurity.isForcedContainerValue(this)) {
                fieldCONTENT = newvalue;
            }

            return fieldCONTENT;
        }

        public String getDesc () {
            return fieldDESCRIPTION;
        }

        public String setDesc (String newvalue) {
            return fieldDESCRIPTION = newvalue;
        }
        public boolean isCustomisableByUser () {
            return TAGVALUE_CUSTOMISABLE_USER.equals(fieldCUSTOMISABLE);
        }

        public boolean isCustomisableByAdmin () {
            return TAGVALUE_CUSTOMISABLE_ADMIN.equals(fieldCUSTOMISABLE);
        }

        public String getCustomisable () {
            return fieldCUSTOMISABLE;
        }

        public void setCustomisable (String val) {
            fieldCUSTOMISABLE = val;
        }

        public String getControl () {
            return fieldCONTROL;
        }

        public void setControl (String val) {
            fieldCONTROL = val;
        }

        @Override
        public int hashCode() {
        	//
        	return super.hashCode();
        }
        public boolean equals(Object obj) {
            boolean result = false;
            if (obj != null) {
                // TODO jmf : ça retournait false dans tous les cas, faut-il ajouter le test de la valeur ?
            }
            return result;
        }
        public void updateDBCache() {
            ForceDefaultSecurity forcedSecurity = new ForceDefaultSecurity();
            if (!forcedSecurity.isForcedContainerValue(this)) {
                clsStaticData.setParamString (this.getId(), this.getValue(), false);
            }
        }
        public boolean saveToDB () {
            DBUtil    dbUtil;
            ResultSet rs;
            boolean   bAllOk = false;

            rs     = null;
            dbUtil = null;
            ForceDefaultSecurity forcedSecurity = new ForceDefaultSecurity();
            if (!forcedSecurity.isForcedContainerValue(this)) {
                try {
                    dbUtil = new DBUtil ();
    
                    Vector<DBUtil.Field> vFields = new Vector<DBUtil.Field>();
                    vFields.add(new DBUtil.Field(STR_FIELD_USER_CODE   , fieldUSERCODE   ));
                    vFields.add(new DBUtil.Field(STR_FIELD_DESCRIPTION, fieldDESCRIPTION));
                    vFields.add(new DBUtil.Field(STR_FIELD_CONTENT    , fieldCONTENT    ));
                    vFields.add(new DBUtil.Field(STR_FIELD_PARAM_CODE  , "PARAM"         ));
                    if(handleCustomisable()) {
                        vFields.add(new DBUtil.Field(STR_FIELD_CUSTOMISABLE    , fieldCUSTOMISABLE    ));
                        vFields.add(new DBUtil.Field(STR_FIELD_CONTROL    , fieldCONTROL    ));
                    }
    
                    if (!existsInDB()) {
                        vFields.add(new DBUtil.Field(STR_FIELD_PARAM_SEQ , fieldPARAMSEQ));
                        dbUtil.execInsertPrepareStatement(STR_TABLE_NAME, vFields);
                    }
                    else {
                        dbUtil.execUpdatePrepareStatement(STR_TABLE_NAME, vFields, STR_FIELD_PARAM_SEQ +"='" + fieldPARAMSEQ + "'");
                    }
                    referer = Referer.I_DB;
                    bAllOk  = true;
                    updateDBCache();
                }
                catch (SQLException e) {
                    es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                    bAllOk = false;
                }
                catch (Exception e) {
                    es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                    bAllOk = false;
                }
                finally {
                    DBUtil.closeRS(rs);
                    DBUtil.close(dbUtil);
                }
            }
            return bAllOk;
        }


        public boolean existsInDB () {
            DBUtil    dbUtil = null;
            ResultSet rs = null;

            boolean bExist = false;
            try {
                dbUtil = new DBUtil ();
                String strSQL = "select " + STR_FIELD_PARAM_SEQ + " from " + STR_TABLE_NAME + " where " + STR_FIELD_PARAM_SEQ +"= ?";
                List<Field> vFields = new Vector<Field>();
                vFields.add(new Field(STR_FIELD_PARAM_SEQ, fieldPARAMSEQ));
                rs = dbUtil.execQueryPrepareStatement(null, strSQL, vFields);

                bExist = rs.next ();
            }
            catch (Exception e) {

            }
            finally {
                DBUtil.closeRS(rs);
                DBUtil.close(dbUtil);
            }
            return bExist;
        }


        public String toString () {
            StringBuffer str = new StringBuffer();
            str.append("[");
            str.append(hasPriority());
            str.append("]");
            str.append(fieldPARAMSEQ);
            str.append(":");
            str.append(fieldUSERCODE);
            str.append(":");
            str.append(fieldDESCRIPTION);
            str.append(":");
            str.append(fieldCONTENT);
            if(handleCustomisable()) {
                str.append(":");
                str.append(fieldCUSTOMISABLE);
                str.append(":");
                str.append(fieldCONTROL);
            }
            return str.toString();
        }

        public Element toJDOM () {
            Element root;
            root = super.toJDOM();

            Element values = new Element(TAGNAME_VALUES);
            root.addContent(values);

            values.setAttribute(ATTR_PRIORITY,new Boolean(hasPriority()).toString());

            addFields(values, true);
            return root;
        }

        private void addFields(Element eltParam, boolean multilines) {
            Element eltTag = new Element (STR_FIELD_PARAM_SEQ);
            eltTag.addContent(fieldPARAMSEQ);
            eltParam.addContent(eltTag);

            eltTag = new Element (STR_FIELD_USER_CODE);
            eltTag.addContent(fieldUSERCODE);
            eltParam.addContent(eltTag);

            eltTag = new Element (STR_FIELD_DESCRIPTION);
            eltTag.addContent(ESATools.translate(fieldDESCRIPTION));
            eltParam.addContent(eltTag);

            eltTag = new Element (STR_FIELD_CONTENT);
            eltTag.addContent(fieldCONTENT);
            eltParam.addContent(eltTag);

            if(multilines) {
                // Attributes
                eltTag.setAttribute(ATTR_MULTILINES,"false");
                eltTag.setAttribute(ATTR_XMLPARAM,"false");

                String lowerContent = fieldCONTENT.toLowerCase();
                if (lowerContent.startsWith("<?xml version=") && lowerContent.indexOf("<param") != -1) {
                    eltTag.setAttribute(ATTR_XMLPARAM,"true");
                    eltTag.setAttribute(ATTR_MULTILINES,"true");
                }
                else if (fieldCONTENT.indexOf('\n') != -1) {
                    eltTag.setAttribute(ATTR_MULTILINES,"true");
                }
            }

            if(handleCustomisable()) {
                eltTag = new Element (STR_FIELD_CUSTOMISABLE);
                eltTag.addContent(fieldCUSTOMISABLE);
                eltParam.addContent(eltTag);

                eltTag = new Element (STR_FIELD_CONTROL);
                eltTag.addContent(fieldCONTROL);
                eltParam.addContent(eltTag);
            }
        }

        public void addFields(Element eltParam) {
            addFields(eltParam, true);
        }
    }



    /**
     *
     * @return Vector of the param existing in param.xml but never loaded
     */
    public Vector<ParamContainer.Param> getNotLoadedXMLObject () {
        clsJDOM  jdom;
        Vector<ParamContainer.Param>   vContainerObject;

        vContainerObject = new Vector<ParamContainer.Param>();
        jdom  = getDOMConf();
        if (jdom != null && jdom.getDocument() != null) {
            Iterator<Element> itParam;

            itParam = jdom.getRootElement().getChildren().iterator();
            while (itParam.hasNext()) {
                Element              elt;
                ParamContainer.Param param;
                String               strParamSeq;

                elt            = itParam.next ();
                strParamSeq    = elt.getChildTextTrim(STR_FIELD_PARAM_SEQ);

                if (!existContainerObject(strParamSeq)) {
                    param = getParamFromXML(elt);
                    vContainerObject.add (param);
                }
            }
        }
        return vContainerObject;
    }

    public Container.ContainerObject getContainerObjectFromEnv (String id) {
        ParamContainer.Param param;
        String               strValue;

        strValue = System.getProperty(id);
        if (strValue != null) {
           param    = new Param (Referer.I_ENV, id, clsStaticData.getAdminUserCode(), "env param" + id, strValue, "", "", "true");
        }
        else {
            param   = null;
        }

        return param;
    }

    public Container.ContainerObject getContainerObjectFromXML (String id) throws Exception {
        ParamContainer.Param param;
        clsJDOM              jdom;

        param = null;
        jdom  = getDOMConf();
        
        
        if (jdom != null && jdom.getDocument() != null) {
            Iterator<Element> itParam;

            itParam = jdom.getRootElement().getChildren().iterator();
            
            while (param == null && itParam.hasNext()) {
                Element elt;
                String  strParamSeq;

                elt = itParam.next();

                strParamSeq = elt.getChildTextTrim(STR_FIELD_PARAM_SEQ);
                if (strParamSeq.equals(id)) {
                    param = getParamFromXML (elt);
                }
            }
        }
        return param;
    }

    public Container.ContainerObject getContainerObjectFromDB (String id) throws Exception {
        DBUtil    dbSys = null;
        ResultSet rs    = null;
        Param     param;

        try {
            dbSys = new DBUtil ();
            String sSQL = null;
            List<Field> vFields = new Vector<Field>();
            if(handleCustomisable()) {
                sSQL = "select " + STR_FIELD_USER_CODE + ", " + STR_FIELD_DESCRIPTION + ", " + STR_FIELD_CONTENT + " , " + STR_FIELD_CUSTOMISABLE + " , " + STR_FIELD_CONTROL + " from " + STR_TABLE_NAME + " where " + STR_FIELD_PARAM_SEQ + "= ?";
            }
            else {
                sSQL = "select " + STR_FIELD_USER_CODE + ", " + STR_FIELD_DESCRIPTION + ", " + STR_FIELD_CONTENT + " from " + STR_TABLE_NAME + " where " + STR_FIELD_PARAM_SEQ + "= ?";
            }
            vFields.add(new Field(STR_FIELD_PARAM_SEQ, id));
            rs = dbSys.execQueryPrepareStatement(null, sSQL, vFields);
            if (rs.next ()) {
                String strUSERCODE;
                String strDESCRIPTION;
                String strCONTENT;
                String strCUSTOMISABLE = "";
                String strCONTROL = "";

                strUSERCODE     = dbSys.getFieldValue(rs, STR_FIELD_USER_CODE);
                strDESCRIPTION  = dbSys.getFieldValue(rs, STR_FIELD_DESCRIPTION);
                strCONTENT      = dbSys.getFieldValue(rs, STR_FIELD_CONTENT);
                if(handleCustomisable()) {
                    strCUSTOMISABLE      = dbSys.getFieldValue(rs, STR_FIELD_CUSTOMISABLE);
                    strCONTROL      = dbSys.getFieldValue(rs, STR_FIELD_CONTROL);
                }

                param = new Param (Container.Referer.I_DB, id, strUSERCODE, strDESCRIPTION, strCONTENT, strCUSTOMISABLE, strCONTROL, "false");
            }
            else {
                param = null;
            }
        }
        catch (SQLException e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            param = null;
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(dbSys);
        }

        return param;
    }

    /* (non-Javadoc)
     * @see es.cls.core.container.IContainer#updateDBCache(es.cls.core.container.Container.ContainerObject)
     */
    public void updateDBCache (Container.ContainerObject containerObject) throws Exception {
        ParamContainer.Param param = (ParamContainer.Param) containerObject;
        // Update only the clsStaticData Hashtable to sync with cache content
        param.updateDBCache();
    }

    /* (non-Javadoc)
     * @see es.cls.core.container.IContainer#updateContainerObject(es.cls.core.container.Container.ContainerObject, java.lang.Object)
     */
    public boolean updateContainerObject (Container.ContainerObject containerObject, Object updateObj) throws Exception {
        boolean isupdated = false;

        ParamContainer.Param param = (ParamContainer.Param) containerObject;
        String paramvalue = param.getValue();
        String newvalue = (String) updateObj;

        // If the new value is different than old
        if (! paramvalue.equals(newvalue)) {

            // Change the param content
            param.setValue(newvalue);

            // Save the param depending on from where it was loaded
            int referer = param.getReferer();
            switch (referer) {
                case Referer.I_DB:
                    // Update an existing value into the table
                    if (!param.saveToDB()) {
                        isupdated = false;
                        param.setValue(paramvalue);
                    }
                    else {
                        isupdated = true;
                    }
                    //updateDBCache(param);
                    break;
                case Referer.I_XML:
                    // Updating a param store in an xml file updates only the memory cache
                    param.updateDBCache();
                    isupdated = true;
                    break;
                case Referer.I_DYN:
                    // No save for now
                    isupdated = true;
                    break;
                default:
                    isupdated = true;
                    break;
            }

            // Update done
            isupdated = true;
        }

        return isupdated;
    }

    public Param getParam (String id) {
        Param param = (Param) getContainerObject(id);
        ForceDefaultSecurity forcedSecurity = new ForceDefaultSecurity();
        if (forcedSecurity.isForcedContainerValue(param)) {
            param.fieldCONTENT = forcedSecurity.getContainerValue(param);
        }
        return param;
    }

    public void LoadPrioritizedObjectsFromXML() {

        clsJDOM jdom = getDOMConf();
        if (jdom != null && jdom.getDocument() != null) {

            Iterator<Element> itParam = jdom.getRootElement().getChildren().iterator();
            while (itParam.hasNext()) {

                Element elt = itParam.next ();
                String strAttrPriority = elt.getAttributeValue(ATTR_PRIORITY,"false");
                if (strAttrPriority.equalsIgnoreCase("true")) {

                    String strParamSeq = elt.getChildTextTrim(STR_FIELD_PARAM_SEQ);
                    // Get from XML and update others caches
                    getContainerObject( strParamSeq );
                }
            }
        }
    }
    

    public ParamContainer (File confFile) {
        init(confFile);
        LoadPrioritizedObjectsFromXML();
    }

    public ParamContainer (String strConfFile) {
        
        if(clsStaticData.isWorkspaceApartFromWebApp()){
            
            initFromWorkspaceAndWebbApp(strConfFile,TAGNAME_ROOT,TAGNAME_PARAM,STR_FIELD_PARAM_SEQ);
        }
        else{
            
            init(new File(clsStaticData.getResource(strConfFile)));
        }
        
        LoadPrioritizedObjectsFromXML();
    }


    protected Vector<ParamContainer.Param> listFromXML() {
        Vector<ParamContainer.Param> vContainerObject = new Vector<ParamContainer.Param> ();
        clsJDOM jdom  = getDOMConf();
        if (jdom != null && jdom.getDocument() != null) {
            Iterator<Element> itTable;

            itTable = jdom.getRootElement().getChildren().iterator();
            while (itTable.hasNext()) {
                Element elt = itTable.next();
                ParamContainer.Param param = getParamFromXML(elt);
                vContainerObject.add (param);
            }
        }
        return vContainerObject;
    }

    protected Vector<ParamContainer.Param> listFromDB( ) throws Exception {
        return listFromDB(null);
    }

    protected Vector<ParamContainer.Param> listFromDB(Vector<String> ids ) throws Exception{
        Vector<ParamContainer.Param> params = new Vector<ParamContainer.Param>();

        DBUtil dbsys = null;
        ResultSet rs = null;
        Param param = null;
        try {
            dbsys = new DBUtil();
            String request = "Select " + STR_FIELD_PARAM_SEQ + ", " + STR_FIELD_USER_CODE + ", " + STR_FIELD_DESCRIPTION + ',' + STR_FIELD_CONTENT;
            if(handleCustomisable()) {
                request += ", " + STR_FIELD_CUSTOMISABLE+ ',' + STR_FIELD_CONTROL;
            }
            request += " from " + STR_TABLE_NAME;

            rs = dbsys.execQueryPrepareStatement(STR_TABLE_NAME, request,  (ArrayList<DBUtil.Field>)null);
            while (rs!=null && rs.next()) {
               if(handleCustomisable()) {
                   param = new Param(Container.Referer.I_DB, rs.getString(STR_FIELD_PARAM_SEQ), rs.getString(STR_FIELD_USER_CODE),rs.getString(STR_FIELD_DESCRIPTION), rs.getString(STR_FIELD_CONTENT), rs.getString(STR_FIELD_CUSTOMISABLE), rs.getString(STR_FIELD_CONTROL),  "false");
               }
               else {
                   param = new Param(Container.Referer.I_DB, rs.getString(STR_FIELD_PARAM_SEQ), rs.getString(STR_FIELD_USER_CODE),rs.getString(STR_FIELD_DESCRIPTION), rs.getString(STR_FIELD_CONTENT), "", "",  "false");
               }
               if ((ids==null) || ids.contains(param.getId())) {
                   params.add(param);
               }
            }
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(dbsys);
        }

        return params;
    }


    private ParamContainer.Param getParamFromXML (Element eltParam) {
        Param param = null;
        if (eltParam != null) {
            String strParamSeq;
            String strUSERCODE;
            String strDESCRIPTION;
            String strCONTENT;
            String strAttrPriority;
            String strCUSTOMISABLE = "";
            String strCONTROL = "";

            strUSERCODE    = eltParam.getChildTextTrim(STR_FIELD_USER_CODE);
            strDESCRIPTION = eltParam.getChildTextTrim(STR_FIELD_DESCRIPTION);
            strCONTENT     = eltParam.getChildTextTrim(STR_FIELD_CONTENT);
            strAttrPriority= eltParam.getAttributeValue(ATTR_PRIORITY,"false");
            strParamSeq =    eltParam.getChildTextTrim(STR_FIELD_PARAM_SEQ);
            String val = eltParam.getChildTextTrim(STR_FIELD_CUSTOMISABLE);
            if(val != null) {
                strCUSTOMISABLE     = val;
            }
            val = eltParam.getChildTextTrim(STR_FIELD_CONTROL);
            if(val != null) {
                strCONTROL     = val;
            }

            param = new Param (Container.Referer.I_XML, strParamSeq, strUSERCODE, strDESCRIPTION, strCONTENT, strCUSTOMISABLE, strCONTROL, strAttrPriority);
        }
        return param;
     }

    public static class ImpExpParams  {

        public static void dumpParams(String exportPath, ParamContainer.Param[] params) throws Exception {
            Element root =  new Element (TAGNAME_ROOT);

            for (int i=0; i<params.length; i++) {
                Element eltParam = new Element (TAGNAME_PARAM);
                root.addContent(eltParam);
                Param param = params[i];
                param.addFields(eltParam, false);
            }
            Container.dumpObjects(root, IDeploy.S_CST_PARAM_XML_FILE, IDeploy.S_CST_PARAM_DTD_FILE, exportPath);
        }
    }


}
