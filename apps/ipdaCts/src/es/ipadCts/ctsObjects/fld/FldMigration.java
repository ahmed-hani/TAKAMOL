package es.ipadCts.ctsObjects.fld;

import java.util.Hashtable;
import java.util.Vector;

import org.jdom.CDATA;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.output.XMLOutputter;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.db.sqlabstract.SQLField;
import es.cls.core.db.sqlabstract.SQLIndex;
import es.cls.core.db.sqlabstract.SQLTable;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.TableAPI;
import es.cls.core.sysobjects.TableMng;
import es.cls.core.tools.xml.clsJDOM;

public class FldMigration {
    public final static java.lang.String FldMigration_csRevision = "$Revision$";

    public final static java.lang.String FldMigration_csDate     = "$Date$";

    private String                       _DBName;

    public static final class CSFOLDER {

    	   public static final String TableName  = "CSFOLDER";

           public static final String DKEY       = "DKEY";
           
           public static final String DATECRE   = "DATECRE";

           public static final String DATEMOD   = "DATEMOD";

           public static final String USERCRE   = "USERCRE";

           public static final String USERMOD   = "USERMODE";

           public static final String LABEL      = "LABEL";

           public static final String REF_NUMBER = "REFERENCE_NUMBER";
           
           public static final String TYPE       = "TYPE";

           public static final String STATUS     = "STATUS";

           public static final String SOURCE     = "SOURCE";

           public static final String INCOMING  = "INCOMING";

           public static final String EXTID     = "EXTID";
           
           public static final String TARGET     = "TARGET";
           
           public static final String SENDER     = "SENDER";

           public static final String RECEIVER   = "RECEIVER";

           public static final String PRIORITY  		 = "PRIORITY";

           public static final String PRIVACY  		 = "PRIVACY";
           
           public static final String SERVICE_TYPE      = "SERVICE_TYPE";

           public static final String NOTE     		 = "NOTE";

           public static final String DELEGATE_FOR  	  = "DELEGATE_FOR";
           
           public static final String RECEIVE_DATE   	 = "RECEIVE_DATE";

           public static final String RECEIVE_DATE_HIJ	 = "RECEIVE_DATE_HIJRI";
           
           public static final String RECEIVEDATE   	 = "RECEIVEDATE";
           
           public static final String MODIFICATION_DATE   	 	 = "MODIFICATION_DATE";
           
           public static final String MODIFICATION_DATE_HIJRI	 = "MODIFICATION_DATE_HIJRI";
           
           public static final String CREATION_DATE   	 		 = "CREATION_DATE";
           
           public static final String CREATION_DATE_HIJRI	 	 = "CREATION_DATE_HIJRI";
           
           public static final String RECEIVEDATEHIGRI  = "RECEIVEDATEHIGRI";
           
           public static final String MODIFIED_BY	 	 		 = "MODIFIED_BY";
           
           public static final String FOLDER_DUEDATE    		 = "FOLDER_DUEDATE";
           
           public static final String REFERENCE_DATE       = "EXTERNAL_REF_DATE";
           
           public static final String ATTACHMENT_DESCRIPTION       = "ATTACHMENT_DESCRIPTION";
           
           public static final String REFERENCE_HIJRIDATE	 	 = "EXTERNAL_REF_DATE_HIJRI";
           
           public static final String CREATIONDATEHIGRI = "CREATIONDATEHIGRI";
           
           public static final String FOLDER_HIJRIDUEDATE	 	 = "FOLDER_HIJRIDUEDATE";

           
           public static final String FILLING_PLAN	 	  = "FILLING_PLAN";
           
           public static final String SOURCE_NAME	 	  = "SOURCE_NAME";
           
           public static final String TARGET_NAME	 	  = "TARGET_NAME";
           
           public static final String RECEIVER_NAME      = "RECEIVER_NAME";
           
           public static final String SENDER_NAME	 	  = "SENDER_NAME";
           
           public static final String CREATED_BY   	  = "CREATED_BY";
           public static final String CREATED_BY_ID      = "CREATED_BY_ID";
           
           public static final String CARBON_COPY        = "CARBON_COPY";
           
           public static final String EXTERNAL_REFERENCE = "EXTERNAL_REFERENCE";
           
           public static final String CLASSIFICATION     = "CLASSIFICATION";
           
           public static final String BODY        		  = "BODY";
           
           public static final String COMMENTS 		  = "COMMENTS";
           
           public static final String TAGS     	      = "TAGS";
           
           public static final String REGISTERED_BY      = "REGISTERED_BY";
           
           public static final String REGISTERED_DATE    = "REGISTERED_DATE";

           public static final String FOLDER_DATE  	  = "FOLDER_DATE";
           
           public static final String CREATIONDATE      = "CREATIONDATE";
   		
   		   public static final String PARENT_TYPE     = "PARENT_TYPE";
           
    }

    public static final class CSFOLDITEM {

        public static final String TableName  = "CSFOLDITEM";

        public static final String DKEY       = "DKEY";

        public static final String FOLDDBNAME = "FOLDDBNAME";

        public static final String FOLDTBNAME = "FOLDTBNAME";

        public static final String FOLDSUPPID = "FOLDSUPPID";

        public static final String ITEMDBNAME = "ITEMDBNAME";

        public static final String ITEMTBNAME = "ITEMTBNAME";

        public static final String ITEMSUPPID = "ITEMSUPPID";

        public static final String LABEL      = "LABEL";

        public static final String RANK       = "RANK";

        public static final String MASTERITEM = "MASTERITEM";

    }

    public static final class CSFOLDSTATUS {

        public static final String TableName = "CSFOLDSTATUS";

        public static final String DKEY      = "DKEY";

        public static final String CODE      = "CODE";

        public static final String LABEL     = "LABEL";

    }

    public static final class CSFOLDPRIORITY {

        public static final String TableName = "CSFOLDPRIORITY";

        public static final String DKEY      = "DKEY";

        public static final String CODE      = "CODE";

        public static final String LABEL     = "LABEL";
    }

    public static final class CSFOLDTYPE {

        public static final String TableName = "CSFOLDTYPE";

        public static final String DKEY      = "DKEY";

        public static final String CODE      = "CODE";

        public static final String LABEL     = "LABEL";
    }

    private Vector<String> _vectMsgs;

    // private JDBCDriverInfo _jdbcDriverInfo;

    public FldMigration(String DBName) {
        _vectMsgs = new Vector<String>();
        DBUtil dbFld = null;
        try {
            dbFld = new DBUtil(DBName);
            _DBName = DBName;
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            DBUtil.close(dbFld);
        }
    }

    /**
     * Verify if Pub SQL tables exist and are initialized
     * 
     * @return true / false
     */
    public boolean arePubTablesValid() {
        boolean bReturn;
        bReturn = true;
        if (!verifyCSFOLDERTable()) {
            bReturn = false;
        }
        if (!verifyCSFOLDITEMTable()) {
            bReturn = false;
        }
        if (!verifyCSFOLDSTATUSTable()) {
            bReturn = false;
        }
        if (!verifyCSFOLDPRIORITYTable()) {
            bReturn = false;
        }
        if (!verifyCSFOLDTYPETable()) {
            bReturn = false;
        }
        return bReturn;
    }

    /**
     * create Pub SQL tables and initialize them
     * 
     * @param bErase
     *            drop tables
     * @return true / false
     */
    public boolean createFldTables(boolean bErase) {
        boolean bReturn;
        if (bErase) {
            dropFldTables();
        }
        bReturn = createFldTables();
        return bReturn;
    }

    /**
     * Drop Fld SQL Tables
     * 
     * @return true / false
     */
    public boolean dropFldTables() {
        boolean bReturn;
        bReturn = true;
        if (!dropCSFOLDERTable()) {
            bReturn = false;
        }
        if (!dropCSFOLDITEMTable()) {
            bReturn = false;
        }
        if (!dropCSFOLDSTATUSTable()) {
            bReturn = false;
        }
        if (!dropCSFOLDPRIORITYTable()) {
            bReturn = false;
        }
        if (!dropCSFOLDTYPETable()) {
            bReturn = false;
        }
        return bReturn;
    }

    /**
     * Verify if Fld SQL tables exist and create them
     * 
     * @return true / false
     */
    private boolean createFldTables() {
        boolean bReturn;
        bReturn = true;

        if (!verifyCSFOLDERTable()) {
            bReturn = createCSFOLDERTable();
        }
        if (bReturn) {
            declCSFOLDER();
        }
        if (!verifyCSFOLDITEMTable()) {
            bReturn = createCSFOLDITEMTable();
        }
        if (bReturn) {
            declCSFOLDITEM();
        }
        if (!verifyCSFOLDSTATUSTable()) {
            bReturn = createCSFOLDSTATUSTable();
        }
        if (bReturn) {
            declCSFOLDSTATUS();
        }
        if (!verifyCSFOLDPRIORITYTable()) {
            bReturn = createCSFOLDPRIORITYTable();
        }
        if (bReturn) {
            declCSFOLDPRIORITY();
        }
        if (!verifyCSFOLDTYPETable()) {
            bReturn = createCSFOLDTYPETable();
        }
        if (bReturn) {
            declCSFOLDTYPE();
        }
        return bReturn;
    }

    /**
     * Verify if table is declared in ES
     * 
     * @param sTableName
     *            Table Name
     * @return TableAPI Instance
     */
    private TableAPI isTableDeclared(String sTableName) {
        TableAPI objTable;
        objTable = null;
        try {
            objTable = new TableAPI(clsStaticData.dPortalDBName, sTableName);
        }
        catch (Exception e) {
            // Do not display
            // e.printStackTrace();
        }

        return objTable;
    }

    /**
     * Get all messages in XML format
     * 
     * @return JDOM description <XMP> <Messages> <Message><![CDATA[]]></Message> </Messages> </XMP>
     */
    public Element getMessages() {
        Element eltReturn;
        eltReturn = new Element("Messages");
        if (_vectMsgs.size() > 0) {
            Element eltMsg;
            CDATA dataMsg;
            for (int i = 0; i < _vectMsgs.size(); i++) {
                eltMsg = new Element("Message");
                dataMsg = new CDATA(_vectMsgs.get(i));
                eltMsg.addContent(dataMsg);
                eltReturn.addContent(eltMsg);
            }
        }
        return eltReturn;
    }

    /**
     * Get last message
     * 
     * @return last message string
     */
    public String getLastMessage() {
        String sReturn;
        sReturn = "";
        if (_vectMsgs.size() > 0) {
            sReturn = _vectMsgs.lastElement();
        }
        return sReturn;
    }

    /**
     * Obtain Vector of Fields
     * 
     * @return Vector or null if error
     * @see SQLField
     */
    private Vector<SQLField> getCSFOLDER_Fields() {
        Vector<SQLField> vectReturn;

        int iJavaType;
        SQLField objSQLField;
        try {
            vectReturn = new Vector<SQLField>();
            // DKEY
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_INTEGER);
            objSQLField = new SQLField(CSFOLDER.DKEY, iJavaType, "10", true, true, true);
            vectReturn.add(objSQLField);
            // DATECRE
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDER.DATECRE, iJavaType, "12", true, false, false);
            vectReturn.add(objSQLField);
            // DATEMOD
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDER.DATEMOD, iJavaType, "12", false, false, false);
            vectReturn.add(objSQLField);

            // USERCRE
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDER.USERCRE, iJavaType, "10", true, false, false);
            vectReturn.add(objSQLField);
            // USERMOD
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDER.USERMOD, iJavaType, "10", false, false, false);
            vectReturn.add(objSQLField);
            // LABEL
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDER.LABEL, iJavaType, "50", false, false, false);
            vectReturn.add(objSQLField);

            // SOURCE
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDER.SOURCE, iJavaType, "50", false, false, false);
            vectReturn.add(objSQLField);

            // INCOMING
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDER.INCOMING, iJavaType, "4", false, false, false);
            vectReturn.add(objSQLField);

            // EXTID
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDER.EXTID, iJavaType, "100", false, false, false);
            vectReturn.add(objSQLField);
            // TARGET
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDER.TARGET, iJavaType, "100", false, false, false);
            vectReturn.add(objSQLField);
            // TYPE
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDER.TYPE, iJavaType, "10", false, false, false);
            vectReturn.add(objSQLField);
            // STATUS
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDER.STATUS, iJavaType, "10", false, false, false);
            vectReturn.add(objSQLField);
            // PRIORITY
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDER.PRIORITY, iJavaType, "10", false, false, false);
            vectReturn.add(objSQLField);
        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
            vectReturn = null;
        }
        return vectReturn;
    }

    /**
     * Obtain Vector of indices
     * 
     * @return Vector or null if error
     * @see SQLIndex
     */
    private Vector<SQLIndex> getCSFOLDER_Indices() {
        Vector<SQLIndex> vectReturn;
        String[] tabFieldsName;
        SQLIndex objSQLIdx;
        try {
            vectReturn = new Vector<SQLIndex>();
            // INDICES
            // ID
            tabFieldsName = new String[] { CSFOLDER.DKEY };
            objSQLIdx = new SQLIndex("IDX" + CSFOLDER.TableName + "ID", false, tabFieldsName);
            vectReturn.add(objSQLIdx);

        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
            vectReturn = null;
        }
        return vectReturn;
    }

    /**
     * Obtain SQLTable Object
     * 
     * @return SQLTable or null
     * @see SQLTable
     */
    private SQLTable getCSFOLDER_SQLTable() {
        SQLTable objSqlTable;
        try {
            Vector<SQLField> vectFields;
            Vector<SQLIndex> vectIndices;
            vectFields = getCSFOLDER_Fields();
            vectIndices = getCSFOLDER_Indices();
            if (vectFields != null && vectIndices != null) {
                SQLField[] tabFields;
                SQLIndex[] tabIndices;
                tabFields = vectFields.toArray(new SQLField[vectFields.size()]);
                tabIndices = vectIndices.toArray(new SQLIndex[vectIndices.size()]);
                objSqlTable = new SQLTable(_DBName, CSFOLDER.TableName, tabFields, tabIndices);
            }
            else {
                objSqlTable = null;
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
            objSqlTable = null;
        }
        return objSqlTable;
    }

    /**
     * Verify if CSFOLDER SQL table exists
     * 
     * @return true / false
     */
    private boolean verifyCSFOLDERTable() {
        boolean bReturn;
        bReturn = false;

        SQLTable objSqlTable;
        objSqlTable = getCSFOLDER_SQLTable();
        if (objSqlTable != null) {
            try {
                bReturn = objSqlTable.exists();
                if (bReturn) {
                    _vectMsgs.add(_DBName + "." + CSFOLDER.TableName + " exists.");
                }
                else {
                    _vectMsgs.add(_DBName + "." + CSFOLDER.TableName + " doesn't exist.");
                }
            }
            catch (Exception e) {
                e.printStackTrace();
                _vectMsgs.add(e.getMessage());
            }
        }
        return bReturn;
    }

    /**
     * Drop CSFOLDER table
     * 
     * @return true / false
     */
    private boolean dropCSFOLDERTable() {
        boolean bReturn;
        bReturn = false;

        SQLTable objSqlTable;
        objSqlTable = getCSFOLDER_SQLTable();
        if (objSqlTable != null) {
            try {
                // objSqlTable.dropAllIndices();
            }
            catch (Exception e) {
                e.printStackTrace();
                _vectMsgs.add(e.getMessage());
            }
            try {
                objSqlTable.drop();
                bReturn = true;
                _vectMsgs.add(_DBName + "." + CSFOLDER.TableName + " dropped.");
            }
            catch (Exception e) {
                e.printStackTrace();
                _vectMsgs.add(e.getMessage());
            }
        }
        return bReturn;
    }

    /**
     * CREATE CSFOLDER SQL TABLE
     * 
     * @return true / false
     */
    private boolean createCSFOLDERTable() {
        boolean bReturn;
        DBUtil dbBam;
        bReturn = false;

        dbBam = null;

        try {
            SQLTable objSqlTable;
            objSqlTable = getCSFOLDER_SQLTable();
            if (objSqlTable != null) {
                dbBam = new DBUtil(_DBName);
                // CREATE SQL TABLE
                dbBam.clearCacheForTable(dbBam.getDBShema(), CSFOLDER.TableName);

                objSqlTable.create();
                bReturn = true;
                _vectMsgs.add(_DBName + "." + CSFOLDER.TableName + " created.");
                try {
                    // objSqlTable.dropAllIndices();
                }
                catch (Exception e) {
                }
                objSqlTable.createAllIndices();
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
        }
        finally {
            DBUtil.close(dbBam);
        }

        return bReturn;
    }

    /**
     * declare CSFOLDER in ES
     */
    private void declCSFOLDER() {
        Element eltDeclFields;
        TableMng obTableMng;
        TableAPI objTable;
        Hashtable<String, TableMng.candidateField> hshFields;
        DBUtil dbFld;

        objTable = isTableDeclared(CSFOLDER.TableName);
        hshFields = getCSFOLDERFields();
        obTableMng = new TableMng();
        eltDeclFields = new Element("declCSFOLDER");
        dbFld = null;

        try {
            dbFld = new DBUtil(_DBName);
            eltDeclFields = obTableMng.getTableFields(dbFld,
                                                      CSFOLDER.TableName,
                                                      dbFld.getDBShema(),
                                                      hshFields,
                                                      _DBName);

            if (objTable == null) {
                obTableMng.generTableParams(_DBName,
                                            CSFOLDER.TableName,
                                            CSFOLDER.TableName,
                                            CSFOLDER.DKEY,
                                            ESATools.translateTableLabel(CSFOLDER.TableName),
                                            _DBName,
                                            hshFields,
                                            false,
                                            false);
            }
            else {
                String sDcharset, sXML;
                Document oDoc;
                XMLOutputter oOut;

                sDcharset = CurrentESSession.getEncoding();
                oDoc = new Document(eltDeclFields);
                oOut = clsJDOM.getXMLOutPutter("    ", true, sDcharset);
                sXML = oOut.outputString(oDoc);
                objTable.updateFieldTable(clsStaticData.getNewName("FIELDS"), sXML);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            DBUtil.close(dbFld);
        }
    }

    /**
     * get fields list of CSRIGHTFld SQL Table (controls, ...)
     * 
     * @return HashTable
     * @see TableMng.candidateField
     */
    private Hashtable<String, TableMng.candidateField> getCSFOLDERFields() {
        Hashtable<String, TableMng.candidateField> hshReturn;
        TableMng.candidateField objField;
        String sFieldLabel;
        hshReturn = new Hashtable<String, TableMng.candidateField>();
        // DKEY
        sFieldLabel = ESATools.translateFieldLabel(CSFOLDER.TableName, CSFOLDER.DKEY);
        objField = new TableMng.candidateField(
                CSFOLDER.DKEY,
                sFieldLabel,
                "",
                -1,
                null,
                false,
                "",
                false,
                false,
                false,
                true,
                true,
                null);
        hshReturn.put(CSFOLDER.DKEY, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDER.TableName, CSFOLDER.DATECRE);
        objField = new TableMng.candidateField(
                CSFOLDER.DATECRE,
                sFieldLabel,
                "",
                10,
                null,
                false,
                "",
                false,
                false,
                false,
                true,
                true,
                "date:insert");
        hshReturn.put(CSFOLDER.DATECRE, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDER.TableName, CSFOLDER.DATEMOD);
        objField = new TableMng.candidateField(
                CSFOLDER.DATEMOD,
                sFieldLabel,
                "",
                11,
                null,
                false,
                "",
                false,
                false,
                false,
                true,
                true,
                "date:update");
        hshReturn.put(CSFOLDER.DATEMOD, objField);
        sFieldLabel = ESATools.translateFieldLabel(CSFOLDER.TableName, CSFOLDER.USERCRE);
        objField = new TableMng.candidateField(
                CSFOLDER.USERCRE,
                sFieldLabel,
                "",
                12,
                null,
                false,
                "",
                false,
                false,
                false,
                true,
                true,
                "sessins:usercode");
        hshReturn.put(CSFOLDER.USERCRE, objField);
        sFieldLabel = ESATools.translateFieldLabel(CSFOLDER.TableName, CSFOLDER.USERMOD);
        objField = new TableMng.candidateField(
                CSFOLDER.USERMOD,
                sFieldLabel,
                "",
                13,
                null,
                false,
                "",
                false,
                false,
                false,
                true,
                true,
                "sessupd:usercode");
        hshReturn.put(CSFOLDER.USERMOD, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDER.TableName, CSFOLDER.LABEL);
        objField = new TableMng.candidateField(
                CSFOLDER.LABEL,
                sFieldLabel,
                "",
                2,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDER.LABEL, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDER.TableName, CSFOLDER.SOURCE);
        objField = new TableMng.candidateField(
                CSFOLDER.SOURCE,
                sFieldLabel,
                "",
                3,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDER.SOURCE, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDER.TableName, CSFOLDER.INCOMING);
        objField = new TableMng.candidateField(
                CSFOLDER.INCOMING,
                sFieldLabel,
                "",
                4,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDER.INCOMING, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDER.TableName, CSFOLDER.EXTID);
        objField = new TableMng.candidateField(
                CSFOLDER.EXTID,
                sFieldLabel,
                "",
                5,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDER.EXTID, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDER.TableName, CSFOLDER.TARGET);
        objField = new TableMng.candidateField(
                CSFOLDER.TARGET,
                sFieldLabel,
                "",
                6,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDER.TARGET, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDER.TableName, CSFOLDER.TYPE);
        objField = new TableMng.candidateField(
                CSFOLDER.TYPE,
                sFieldLabel,
                "",
                7,
                "ES_TextBox",
                false,
                "",
                false,
                true,
                true,
                true,
                true,null);
                //"link:DBName=" + _DBName + ";TableName=" + CSFOLDTYPE.TableName + ";PrfURI=;SrcFields=" + CSFOLDTYPE.LABEL + ";DestFields=TYPE_lbl;SearchField=" + CSFOLDTYPE.LABEL + ";ReturnField=" + CSFOLDTYPE.CODE + ";StyleKeys=hide;");
        hshReturn.put(CSFOLDER.TYPE, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDER.TableName, CSFOLDER.STATUS);
        objField = new TableMng.candidateField(
                CSFOLDER.STATUS,
                sFieldLabel,
                "",
                8,
                "ES_TextBox",
                false,
                "",
                false,
                true,
                true,
                true,
                true,null);
                //"link:DBName=" + _DBName + ";TableName=" + CSFOLDSTATUS.TableName + ";PrfURI=;SrcFields=" + CSFOLDSTATUS.LABEL + ";DestFields=STATUS_lbl;SearchField=" + CSFOLDSTATUS.LABEL + ";ReturnField=" + CSFOLDSTATUS.CODE + ";StyleKeys=hide;");
        hshReturn.put(CSFOLDER.STATUS, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDER.TableName, CSFOLDER.PRIORITY);
        objField = new TableMng.candidateField(
                CSFOLDER.PRIORITY,
                sFieldLabel,
                "",
                9,
                "ES_TextBox",
                false,
                "",
                false,
                true,
                true,
                true,
                true,null);
                //"link:DBName=" + _DBName + ";TableName=" + CSFOLDPRIORITY.TableName + ";PrfURI=;SrcFields=" + CSFOLDPRIORITY.LABEL + ";DestFields=PRIRORITY_lbl;SearchField=" + CSFOLDPRIORITY.LABEL + ";ReturnField=" + CSFOLDPRIORITY.CODE + ";StyleKeys=hide;");
        hshReturn.put(CSFOLDER.PRIORITY, objField);
        return hshReturn;
    }

    // CSFOLDITEM
    /**
     * Obtain Vector of Fields
     * 
     * @return Vector or null if error
     * @see SQLField
     */
    private Vector<SQLField> getCSFOLDITEM_Fields() {
        Vector<SQLField> vectReturn;

        int iJavaType;
        SQLField objSQLField;
        try {
            vectReturn = new Vector<SQLField>();
            // DKEY
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_INTEGER);
            objSQLField = new SQLField(CSFOLDITEM.DKEY, iJavaType, "10", true, true, true);
            vectReturn.add(objSQLField);
            // FOLDDBNAME
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDITEM.FOLDDBNAME, iJavaType, "30", true, false, false);
            vectReturn.add(objSQLField);
            // FOLDTBNAME
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDITEM.FOLDTBNAME, iJavaType, "30", true, false, false);
            vectReturn.add(objSQLField);
            // FOLDSUPPID
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_NUMERIC);
            objSQLField = new SQLField(CSFOLDITEM.FOLDSUPPID, iJavaType, "10", true, false, false);
            vectReturn.add(objSQLField);
            // ITEMDBNAME
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDITEM.ITEMDBNAME, iJavaType, "30", true, false, false);
            vectReturn.add(objSQLField);
            // ITEMTBNAME
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDITEM.ITEMTBNAME, iJavaType, "30", true, false, false);
            vectReturn.add(objSQLField);
            // ITEMSUPPID
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_NUMERIC);
            objSQLField = new SQLField(CSFOLDITEM.ITEMSUPPID, iJavaType, "10", true, false, false);
            vectReturn.add(objSQLField);
            // LABEL
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDITEM.LABEL, iJavaType, "30", false, false, false);
            vectReturn.add(objSQLField);
            // RANK
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_NUMERIC);
            objSQLField = new SQLField(CSFOLDITEM.RANK, iJavaType, "5", true, false, false);
            vectReturn.add(objSQLField);
            // MASTERITEM
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDITEM.MASTERITEM, iJavaType, "5", true, false, false);
            vectReturn.add(objSQLField);
        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
            vectReturn = null;
        }
        return vectReturn;
    }

    /**
     * Obtain Vector of indices
     * 
     * @return Vector or null if error
     * @see SQLIndex
     */
    private Vector<SQLIndex> getCSFOLDITEM_Indices() {
        Vector<SQLIndex> vectReturn;
        String[] tabFieldsName;
        SQLIndex objSQLIdx;
        try {
            vectReturn = new Vector<SQLIndex>();
            // INDICES
            // ID
            tabFieldsName = new String[] { CSFOLDITEM.DKEY, CSFOLDITEM.FOLDDBNAME,
                    CSFOLDITEM.FOLDTBNAME, CSFOLDITEM.FOLDSUPPID, CSFOLDITEM.ITEMDBNAME,
                    CSFOLDITEM.ITEMTBNAME, CSFOLDITEM.ITEMSUPPID };
            objSQLIdx = new SQLIndex("IDX" + CSFOLDITEM.TableName + "ID", false, tabFieldsName);
            vectReturn.add(objSQLIdx);

        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
            vectReturn = null;
        }
        return vectReturn;
    }

    /**
     * Obtain SQLTable Object
     * 
     * @return SQLTable or null
     * @see SQLTable
     */
    private SQLTable getCSFOLDITEM_SQLTable() {
        SQLTable objSqlTable;
        try {
            Vector<SQLField> vectFields;
            Vector<SQLIndex> vectIndices;
            vectFields = getCSFOLDITEM_Fields();
            vectIndices = getCSFOLDITEM_Indices();
            if (vectFields != null && vectIndices != null) {
                SQLField[] tabFields;
                SQLIndex[] tabIndices;
                tabFields = vectFields.toArray(new SQLField[vectFields.size()]);
                tabIndices = vectIndices.toArray(new SQLIndex[vectIndices.size()]);
                objSqlTable = new SQLTable(_DBName, CSFOLDITEM.TableName, tabFields, tabIndices);
            }
            else {
                objSqlTable = null;
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
            objSqlTable = null;
        }
        return objSqlTable;
    }

    /**
     * Verify if CSFOLDER SQL table exists
     * 
     * @return true / false
     */
    private boolean verifyCSFOLDITEMTable() {
        boolean bReturn;
        bReturn = false;

        SQLTable objSqlTable;
        objSqlTable = getCSFOLDITEM_SQLTable();
        if (objSqlTable != null) {
            try {
                bReturn = objSqlTable.exists();
                if (bReturn) {
                    _vectMsgs.add(_DBName + "." + CSFOLDITEM.TableName + " exists.");
                }
                else {
                    _vectMsgs.add(_DBName + "." + CSFOLDITEM.TableName + " doesn't exist.");
                }
            }
            catch (Exception e) {
                e.printStackTrace();
                _vectMsgs.add(e.getMessage());
            }
        }
        return bReturn;
    }

    /**
     * Drop CSFOLDER table
     * 
     * @return true / false
     */
    private boolean dropCSFOLDITEMTable() {
        boolean bReturn;
        bReturn = false;

        SQLTable objSqlTable;
        objSqlTable = getCSFOLDITEM_SQLTable();
        if (objSqlTable != null) {
            try {
                // objSqlTable.dropAllIndices();
            }
            catch (Exception e) {
                e.printStackTrace();
                _vectMsgs.add(e.getMessage());
            }
            try {
                objSqlTable.drop();
                bReturn = true;
                _vectMsgs.add(_DBName + "." + CSFOLDITEM.TableName + " dropped.");
            }
            catch (Exception e) {
                e.printStackTrace();
                _vectMsgs.add(e.getMessage());
            }
        }
        return bReturn;
    }

    /**
     * CREATE CSFOLDER SQL TABLE
     * 
     * @return true / false
     */
    private boolean createCSFOLDITEMTable() {
        boolean bReturn;
        DBUtil dbBam;
        bReturn = false;

        dbBam = null;

        try {
            SQLTable objSqlTable;
            objSqlTable = getCSFOLDITEM_SQLTable();
            if (objSqlTable != null) {
                dbBam = new DBUtil(_DBName);
                // CREATE SQL TABLE
                dbBam.clearCacheForTable(dbBam.getDBShema(), CSFOLDITEM.TableName);

                objSqlTable.create();
                bReturn = true;
                _vectMsgs.add(_DBName + "." + CSFOLDITEM.TableName + " created.");
                try {
                    // objSqlTable.dropAllIndices();
                }
                catch (Exception e) {
                }
                objSqlTable.createAllIndices();
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
        }
        finally {
            DBUtil.close(dbBam);
        }

        return bReturn;
    }

    /**
     * declare CSFOLDITEM in ES
     */
    private void declCSFOLDITEM() {
        Element eltDeclFields;
        TableMng obTableMng;
        TableAPI objTable;
        Hashtable<String, TableMng.candidateField> hshFields;
        DBUtil dbFld;

        objTable = isTableDeclared(CSFOLDITEM.TableName);
        hshFields = getCSFOLDITEMFields();
        obTableMng = new TableMng();
        eltDeclFields = new Element("declCSFOLDITEM");
        dbFld = null;

        try {
            dbFld = new DBUtil(_DBName);
            eltDeclFields = obTableMng.getTableFields(dbFld,
                                                      CSFOLDITEM.TableName,
                                                      dbFld.getDBShema(),
                                                      hshFields,
                                                      _DBName);

            if (objTable == null) {
                obTableMng.generTableParams(_DBName,
                                            CSFOLDITEM.TableName,
                                            CSFOLDITEM.TableName,
                                            CSFOLDITEM.DKEY,
                                            ESATools.translateTableLabel(CSFOLDITEM.TableName),
                                            _DBName,
                                            hshFields,
                                            false,
                                            false);
            }
            else {
                String sDcharset, sXML;
                Document oDoc;
                XMLOutputter oOut;

                sDcharset = CurrentESSession.getEncoding();
                oDoc = new Document(eltDeclFields);
                oOut = clsJDOM.getXMLOutPutter("    ", true, sDcharset);
                sXML = oOut.outputString(oDoc);
                objTable.updateFieldTable(clsStaticData.getNewName("FIELDS"), sXML);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            DBUtil.close(dbFld);
        }
    }

    /**
     * get fields list of CSRIGHTFld SQL Table (controls, ...)
     * 
     * @return HashTable
     * @see TableMng.candidateField
     */
    private Hashtable<String, TableMng.candidateField> getCSFOLDITEMFields() {
        Hashtable<String, TableMng.candidateField> hshReturn;
        TableMng.candidateField objField;
        String sFieldLabel;
        hshReturn = new Hashtable<String, TableMng.candidateField>();
        // DKEY
        sFieldLabel = ESATools.translateFieldLabel(CSFOLDITEM.TableName, CSFOLDITEM.DKEY);
        objField = new TableMng.candidateField(
                CSFOLDITEM.DKEY,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDITEM.DKEY, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDITEM.TableName, CSFOLDITEM.FOLDDBNAME);
        objField = new TableMng.candidateField(
                CSFOLDITEM.FOLDDBNAME,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDITEM.FOLDDBNAME, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDITEM.TableName, CSFOLDITEM.FOLDTBNAME);
        objField = new TableMng.candidateField(
                CSFOLDITEM.FOLDTBNAME,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDITEM.FOLDTBNAME, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDITEM.TableName, CSFOLDITEM.FOLDSUPPID);
        objField = new TableMng.candidateField(
                CSFOLDITEM.FOLDSUPPID,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDITEM.FOLDSUPPID, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDITEM.TableName, CSFOLDITEM.ITEMDBNAME);
        objField = new TableMng.candidateField(
                CSFOLDITEM.ITEMDBNAME,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDITEM.ITEMDBNAME, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDITEM.TableName, CSFOLDITEM.ITEMTBNAME);
        objField = new TableMng.candidateField(
                CSFOLDITEM.ITEMTBNAME,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDITEM.ITEMTBNAME, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDITEM.TableName, CSFOLDITEM.ITEMSUPPID);
        objField = new TableMng.candidateField(
                CSFOLDITEM.ITEMSUPPID,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDITEM.ITEMSUPPID, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDITEM.TableName, CSFOLDITEM.LABEL);
        objField = new TableMng.candidateField(
                CSFOLDITEM.LABEL,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDITEM.LABEL, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDITEM.TableName, CSFOLDITEM.RANK);
        objField = new TableMng.candidateField(
                CSFOLDITEM.RANK,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDITEM.LABEL, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDITEM.TableName, CSFOLDITEM.MASTERITEM);
        objField = new TableMng.candidateField(
                CSFOLDITEM.MASTERITEM,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDITEM.MASTERITEM, objField);
        return hshReturn;
    }

    // CSFOLDSTATUS
    /**
     * Obtain Vector of Fields
     * 
     * @return Vector or null if error
     * @see SQLField
     */
    private Vector<SQLField> getCSFOLDSTATUS_Fields() {
        Vector<SQLField> vectReturn;

        int iJavaType;
        SQLField objSQLField;
        try {
            vectReturn = new Vector<SQLField>();
            // DKEY
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_INTEGER);
            objSQLField = new SQLField(CSFOLDSTATUS.DKEY, iJavaType, "30", true, true, true);
            vectReturn.add(objSQLField);
            // CODE
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDSTATUS.CODE, iJavaType, "30", true, false, false);
            vectReturn.add(objSQLField);
            // LABEL
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDSTATUS.LABEL, iJavaType, "50", true, false, false);
            vectReturn.add(objSQLField);

        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
            vectReturn = null;
        }
        return vectReturn;
    }

    /**
     * Obtain Vector of indices
     * 
     * @return Vector or null if error
     * @see SQLIndex
     */
    private Vector<SQLIndex> getCSFOLDSTATUS_Indices() {
        Vector<SQLIndex> vectReturn;
        String[] tabFieldsName;
        SQLIndex objSQLIdx;
        try {
            vectReturn = new Vector<SQLIndex>();
            // INDICES
            // ID
            tabFieldsName = new String[] { CSFOLDSTATUS.DKEY };
            objSQLIdx = new SQLIndex("IDX" + CSFOLDSTATUS.TableName + "ID", false, tabFieldsName);
            vectReturn.add(objSQLIdx);

        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
            vectReturn = null;
        }
        return vectReturn;
    }

    /**
     * Obtain SQLTable Object
     * 
     * @return SQLTable or null
     * @see SQLTable
     */
    private SQLTable getCSFOLDSTATUS_SQLTable() {
        SQLTable objSqlTable;
        try {
            Vector<SQLField> vectFields;
            Vector<SQLIndex> vectIndices;
            vectFields = getCSFOLDSTATUS_Fields();
            vectIndices = getCSFOLDSTATUS_Indices();
            if (vectFields != null && vectIndices != null) {
                SQLField[] tabFields;
                SQLIndex[] tabIndices;
                tabFields = vectFields.toArray(new SQLField[vectFields.size()]);
                tabIndices = vectIndices.toArray(new SQLIndex[vectIndices.size()]);
                objSqlTable = new SQLTable(_DBName, CSFOLDSTATUS.TableName, tabFields, tabIndices);
            }
            else {
                objSqlTable = null;
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
            objSqlTable = null;
        }
        return objSqlTable;
    }

    /**
     * Verify if CSFOLDER SQL table exists
     * 
     * @return true / false
     */
    private boolean verifyCSFOLDSTATUSTable() {
        boolean bReturn;
        bReturn = false;

        SQLTable objSqlTable;
        objSqlTable = getCSFOLDSTATUS_SQLTable();
        if (objSqlTable != null) {
            try {
                bReturn = objSqlTable.exists();
                if (bReturn) {
                    _vectMsgs.add(_DBName + "." + CSFOLDSTATUS.TableName + " exists.");
                }
                else {
                    _vectMsgs.add(_DBName + "." + CSFOLDSTATUS.TableName + " doesn't exist.");
                }
            }
            catch (Exception e) {
                e.printStackTrace();
                _vectMsgs.add(e.getMessage());
            }
        }
        return bReturn;
    }

    /**
     * Drop CSFOLDER table
     * 
     * @return true / false
     */
    private boolean dropCSFOLDSTATUSTable() {
        boolean bReturn;
        bReturn = false;

        SQLTable objSqlTable;
        objSqlTable = getCSFOLDSTATUS_SQLTable();
        if (objSqlTable != null) {
            try {
                // objSqlTable.dropAllIndices();
            }
            catch (Exception e) {
                e.printStackTrace();
                _vectMsgs.add(e.getMessage());
            }
            try {
                objSqlTable.drop();
                bReturn = true;
                _vectMsgs.add(_DBName + "." + CSFOLDSTATUS.TableName + " dropped.");
            }
            catch (Exception e) {
                e.printStackTrace();
                _vectMsgs.add(e.getMessage());
            }
        }
        return bReturn;
    }

    /**
     * CREATE CSFOLDER SQL TABLE
     * 
     * @return true / false
     */
    private boolean createCSFOLDSTATUSTable() {
        boolean bReturn;
        DBUtil dbBam;
        bReturn = false;

        dbBam = null;

        try {
            SQLTable objSqlTable;
            objSqlTable = getCSFOLDSTATUS_SQLTable();
            if (objSqlTable != null) {
                dbBam = new DBUtil(_DBName);
                // CREATE SQL TABLE
                dbBam.clearCacheForTable(dbBam.getDBShema(), CSFOLDSTATUS.TableName);

                objSqlTable.create();
                bReturn = true;
                _vectMsgs.add(_DBName + "." + CSFOLDSTATUS.TableName + " created.");
                try {
                    // objSqlTable.dropAllIndices();
                }
                catch (Exception e) {
                }
                objSqlTable.createAllIndices();
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
        }
        finally {
            DBUtil.close(dbBam);
        }

        return bReturn;
    }

    private void declCSFOLDSTATUS() {
        Element eltDeclFields;
        TableMng obTableMng;
        TableAPI objTable;
        Hashtable<String, TableMng.candidateField> hshFields;
        DBUtil dbFld;

        objTable = isTableDeclared(CSFOLDSTATUS.TableName);
        hshFields = getCSFOLDSTATUSFields();
        obTableMng = new TableMng();
        eltDeclFields = new Element("declCSFOLDSTATUS");
        dbFld = null;

        try {
            dbFld = new DBUtil(_DBName);
            eltDeclFields = obTableMng.getTableFields(dbFld,
                                                      CSFOLDSTATUS.TableName,
                                                      dbFld.getDBShema(),
                                                      hshFields,
                                                      _DBName);

            if (objTable == null) {
                obTableMng.generTableParams(_DBName,
                                            CSFOLDSTATUS.TableName,
                                            CSFOLDSTATUS.TableName,
                                            CSFOLDSTATUS.DKEY,
                                            ESATools.translateTableLabel(CSFOLDSTATUS.TableName),
                                            _DBName,
                                            hshFields,
                                            false,
                                            false);
            }
            else {
                String sDcharset, sXML;
                Document oDoc;
                XMLOutputter oOut;

                sDcharset = CurrentESSession.getEncoding();
                oDoc = new Document(eltDeclFields);
                oOut = clsJDOM.getXMLOutPutter("    ", true, sDcharset);
                sXML = oOut.outputString(oDoc);
                objTable.updateFieldTable(clsStaticData.getNewName("FIELDS"), sXML);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            DBUtil.close(dbFld);
        }
    }

    /**
     * get fields list of CSRIGHTFld SQL Table (controls, ...)
     * 
     * @return HashTable
     * @see TableMng.candidateField
     */
    private Hashtable<String, TableMng.candidateField> getCSFOLDSTATUSFields() {
        Hashtable<String, TableMng.candidateField> hshReturn;
        TableMng.candidateField objField;
        String sFieldLabel;
        hshReturn = new Hashtable<String, TableMng.candidateField>();
        // DKEY
        sFieldLabel = ESATools.translateFieldLabel(CSFOLDSTATUS.TableName, CSFOLDSTATUS.DKEY);
        objField = new TableMng.candidateField(
                CSFOLDSTATUS.DKEY,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDSTATUS.DKEY, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDSTATUS.TableName, CSFOLDSTATUS.CODE);
        objField = new TableMng.candidateField(
                CSFOLDSTATUS.CODE,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDSTATUS.CODE, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDSTATUS.TableName, CSFOLDSTATUS.LABEL);
        objField = new TableMng.candidateField(
                CSFOLDSTATUS.LABEL,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDSTATUS.LABEL, objField);

        return hshReturn;
    }

    // CSFOLDPRIORITY
    /**
     * Obtain Vector of Fields
     * 
     * @return Vector or null if error
     * @see SQLField
     */
    private Vector<SQLField> getCSFOLDPRIORITY_Fields() {
        Vector<SQLField> vectReturn;

        int iJavaType;
        SQLField objSQLField;
        try {
            vectReturn = new Vector<SQLField>();
            // DKEY
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_INTEGER);
            objSQLField = new SQLField(CSFOLDPRIORITY.DKEY, iJavaType, "10", true, true, true);
            vectReturn.add(objSQLField);
            // CODE
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDPRIORITY.CODE, iJavaType, "30", true, false, false);
            vectReturn.add(objSQLField);
            // LABEL
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDPRIORITY.LABEL, iJavaType, "50", true, false, false);
            vectReturn.add(objSQLField);

        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
            vectReturn = null;
        }
        return vectReturn;
    }

    /**
     * Obtain Vector of indices
     * 
     * @return Vector or null if error
     * @see SQLIndex
     */
    private Vector<SQLIndex> getCSFOLDPRIORITY_Indices() {
        Vector<SQLIndex> vectReturn;
        String[] tabFieldsName;
        SQLIndex objSQLIdx;
        try {
            vectReturn = new Vector<SQLIndex>();
            // INDICES
            // ID
            tabFieldsName = new String[] { CSFOLDPRIORITY.DKEY };
            objSQLIdx = new SQLIndex("IDX" + CSFOLDPRIORITY.TableName + "ID", false, tabFieldsName);
            vectReturn.add(objSQLIdx);

        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
            vectReturn = null;
        }
        return vectReturn;
    }

    /**
     * Obtain SQLTable Object
     * 
     * @return SQLTable or null
     * @see SQLTable
     */
    private SQLTable getCSFOLDPRIORITY_SQLTable() {
        SQLTable objSqlTable;
        try {
            Vector<SQLField> vectFields;
            Vector<SQLIndex> vectIndices;
            vectFields = getCSFOLDPRIORITY_Fields();
            vectIndices = getCSFOLDPRIORITY_Indices();
            if (vectFields != null && vectIndices != null) {
                SQLField[] tabFields;
                SQLIndex[] tabIndices;
                tabFields = vectFields.toArray(new SQLField[vectFields.size()]);
                tabIndices = vectIndices.toArray(new SQLIndex[vectIndices.size()]);
                objSqlTable = new SQLTable(_DBName, CSFOLDPRIORITY.TableName, tabFields, tabIndices);
            }
            else {
                objSqlTable = null;
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
            objSqlTable = null;
        }
        return objSqlTable;
    }

    /**
     * Verify if CSFOLDER SQL table exists
     * 
     * @return true / false
     */
    private boolean verifyCSFOLDPRIORITYTable() {
        boolean bReturn;
        bReturn = false;

        SQLTable objSqlTable;
        objSqlTable = getCSFOLDPRIORITY_SQLTable();
        if (objSqlTable != null) {
            try {
                bReturn = objSqlTable.exists();
                if (bReturn) {
                    _vectMsgs.add(_DBName + "." + CSFOLDPRIORITY.TableName + " exists.");
                }
                else {
                    _vectMsgs.add(_DBName + "." + CSFOLDPRIORITY.TableName + " doesn't exist.");
                }
            }
            catch (Exception e) {
                e.printStackTrace();
                _vectMsgs.add(e.getMessage());
            }
        }
        return bReturn;
    }

    /**
     * Drop CSFOLDER table
     * 
     * @return true / false
     */
    private boolean dropCSFOLDPRIORITYTable() {
        boolean bReturn;
        bReturn = false;

        SQLTable objSqlTable;
        objSqlTable = getCSFOLDPRIORITY_SQLTable();
        if (objSqlTable != null) {
            try {
                // objSqlTable.dropAllIndices();
            }
            catch (Exception e) {
                e.printStackTrace();
                _vectMsgs.add(e.getMessage());
            }
            try {
                objSqlTable.drop();
                bReturn = true;
                _vectMsgs.add(_DBName + "." + CSFOLDPRIORITY.TableName + " dropped.");
            }
            catch (Exception e) {
                e.printStackTrace();
                _vectMsgs.add(e.getMessage());
            }
        }
        return bReturn;
    }

    /**
     * CREATE CSFOLDER SQL TABLE
     * 
     * @return true / false
     */
    private boolean createCSFOLDPRIORITYTable() {
        boolean bReturn;
        DBUtil dbBam;
        bReturn = false;

        dbBam = null;

        try {
            SQLTable objSqlTable;
            objSqlTable = getCSFOLDPRIORITY_SQLTable();
            if (objSqlTable != null) {
                dbBam = new DBUtil(_DBName);
                // CREATE SQL TABLE
                dbBam.clearCacheForTable(dbBam.getDBShema(), CSFOLDPRIORITY.TableName);

                objSqlTable.create();
                bReturn = true;
                _vectMsgs.add(_DBName + "." + CSFOLDPRIORITY.TableName + " created.");
                try {
                    // objSqlTable.dropAllIndices();
                }
                catch (Exception e) {
                }
                objSqlTable.createAllIndices();
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
        }
        finally {
            DBUtil.close(dbBam);
        }

        return bReturn;
    }

    /**
     * declare CSFOLDPRIORITY in ES
     */
    private void declCSFOLDPRIORITY() {
        Element eltDeclFields;
        TableMng obTableMng;
        TableAPI objTable;
        Hashtable<String, TableMng.candidateField> hshFields;
        DBUtil dbFld;

        objTable = isTableDeclared(CSFOLDPRIORITY.TableName);
        hshFields = getCSFOLDPRIORITYFields();
        obTableMng = new TableMng();
        eltDeclFields = new Element("declCSFOLDPRIORITY");
        dbFld = null;

        try {
            dbFld = new DBUtil(_DBName);
            eltDeclFields = obTableMng.getTableFields(dbFld,
                                                      CSFOLDPRIORITY.TableName,
                                                      dbFld.getDBShema(),
                                                      hshFields,
                                                      _DBName);

            if (objTable == null) {
                obTableMng.generTableParams(_DBName,
                                            CSFOLDPRIORITY.TableName,
                                            CSFOLDPRIORITY.TableName,
                                            CSFOLDPRIORITY.DKEY,
                                            ESATools.translateTableLabel(CSFOLDPRIORITY.TableName),
                                            _DBName,
                                            hshFields,
                                            false,
                                            false);
            }
            else {
                String sDcharset, sXML;
                Document oDoc;
                XMLOutputter oOut;

                sDcharset = CurrentESSession.getEncoding();
                oDoc = new Document(eltDeclFields);
                oOut = clsJDOM.getXMLOutPutter("    ", true, sDcharset);
                sXML = oOut.outputString(oDoc);
                objTable.updateFieldTable(clsStaticData.getNewName("FIELDS"), sXML);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            DBUtil.close(dbFld);
        }
    }

    /**
     * get fields list of CSRIGHTFld SQL Table (controls, ...)
     * 
     * @return HashTable
     * @see TableMng.candidateField
     */
    private Hashtable<String, TableMng.candidateField> getCSFOLDPRIORITYFields() {
        Hashtable<String, TableMng.candidateField> hshReturn;
        TableMng.candidateField objField;
        String sFieldLabel;
        hshReturn = new Hashtable<String, TableMng.candidateField>();
        // DKEY
        sFieldLabel = ESATools.translateFieldLabel(CSFOLDPRIORITY.TableName, CSFOLDPRIORITY.DKEY);
        objField = new TableMng.candidateField(
                CSFOLDPRIORITY.DKEY,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDPRIORITY.DKEY, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDPRIORITY.TableName, CSFOLDPRIORITY.CODE);
        objField = new TableMng.candidateField(
                CSFOLDPRIORITY.CODE,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDPRIORITY.CODE, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDPRIORITY.TableName, CSFOLDPRIORITY.LABEL);
        objField = new TableMng.candidateField(
                CSFOLDPRIORITY.LABEL,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDPRIORITY.LABEL, objField);

        return hshReturn;
    }

    // CSFOLDTYPE
    /**
     * Obtain Vector of Fields
     * 
     * @return Vector or null if error
     * @see SQLField
     */
    private Vector<SQLField> getCSFOLDTYPE_Fields() {
        Vector<SQLField> vectReturn;

        int iJavaType;
        SQLField objSQLField;
        try {
            vectReturn = new Vector<SQLField>();
            // DKEY
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_INTEGER);
            objSQLField = new SQLField(CSFOLDTYPE.DKEY, iJavaType, "10", true, true, true);
            vectReturn.add(objSQLField);
            // CODE
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDTYPE.CODE, iJavaType, "30", true, false, false);
            vectReturn.add(objSQLField);
            // LABEL
            iJavaType = SQLTable.getJavaTypeFromName(SQLTable.CT_VARCHAR);
            objSQLField = new SQLField(CSFOLDTYPE.LABEL, iJavaType, "50", true, false, false);
            vectReturn.add(objSQLField);

        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
            vectReturn = null;
        }
        return vectReturn;
    }

    /**
     * Obtain Vector of indices
     * 
     * @return Vector or null if error
     * @see SQLIndex
     */
    private Vector<SQLIndex> getCSFOLDTYPE_Indices() {
        Vector<SQLIndex> vectReturn;
        String[] tabFieldsName;
        SQLIndex objSQLIdx;
        try {
            vectReturn = new Vector<SQLIndex>();
            // INDICES
            // ID
            tabFieldsName = new String[] { CSFOLDTYPE.DKEY };
            objSQLIdx = new SQLIndex("IDX" + CSFOLDTYPE.TableName + "ID", false, tabFieldsName);
            vectReturn.add(objSQLIdx);

        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
            vectReturn = null;
        }
        return vectReturn;
    }

    /**
     * Obtain SQLTable Object
     * 
     * @return SQLTable or null
     * @see SQLTable
     */
    private SQLTable getCSFOLDTYPE_SQLTable() {
        SQLTable objSqlTable;
        try {
            Vector<SQLField> vectFields;
            Vector<SQLIndex> vectIndices;
            vectFields = getCSFOLDTYPE_Fields();
            vectIndices = getCSFOLDTYPE_Indices();
            if (vectFields != null && vectIndices != null) {
                SQLField[] tabFields;
                SQLIndex[] tabIndices;
                tabFields = vectFields.toArray(new SQLField[vectFields.size()]);
                tabIndices = vectIndices.toArray(new SQLIndex[vectIndices.size()]);
                objSqlTable = new SQLTable(_DBName, CSFOLDTYPE.TableName, tabFields, tabIndices);
            }
            else {
                objSqlTable = null;
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
            objSqlTable = null;
        }
        return objSqlTable;
    }

    /**
     * Verify if CSFOLDER SQL table exists
     * 
     * @return true / false
     */
    private boolean verifyCSFOLDTYPETable() {
        boolean bReturn;
        bReturn = false;

        SQLTable objSqlTable;
        objSqlTable = getCSFOLDTYPE_SQLTable();
        if (objSqlTable != null) {
            try {
                bReturn = objSqlTable.exists();
                if (bReturn) {
                    _vectMsgs.add(_DBName + "." + CSFOLDTYPE.TableName + " exists.");
                }
                else {
                    _vectMsgs.add(_DBName + "." + CSFOLDTYPE.TableName + " doesn't exist.");
                }
            }
            catch (Exception e) {
                e.printStackTrace();
                _vectMsgs.add(e.getMessage());
            }
        }
        return bReturn;
    }

    /**
     * Drop CSFOLDER table
     * 
     * @return true / false
     */
    private boolean dropCSFOLDTYPETable() {
        boolean bReturn;
        bReturn = false;

        SQLTable objSqlTable;
        objSqlTable = getCSFOLDTYPE_SQLTable();
        if (objSqlTable != null) {
            try {
                // objSqlTable.dropAllIndices();
            }
            catch (Exception e) {
                e.printStackTrace();
                _vectMsgs.add(e.getMessage());
            }
            try {
                objSqlTable.drop();
                bReturn = true;
                _vectMsgs.add(_DBName + "." + CSFOLDTYPE.TableName + " dropped.");
            }
            catch (Exception e) {
                e.printStackTrace();
                _vectMsgs.add(e.getMessage());
            }
        }
        return bReturn;
    }

    /**
     * CREATE CSFOLDER SQL TABLE
     * 
     * @return true / false
     */
    private boolean createCSFOLDTYPETable() {
        boolean bReturn;
        DBUtil dbBam;
        bReturn = false;

        dbBam = null;

        try {
            SQLTable objSqlTable;
            objSqlTable = getCSFOLDTYPE_SQLTable();
            if (objSqlTable != null) {
                dbBam = new DBUtil(_DBName);
                // CREATE SQL TABLE
                dbBam.clearCacheForTable(dbBam.getDBShema(), CSFOLDTYPE.TableName);

                objSqlTable.create();
                bReturn = true;
                _vectMsgs.add(_DBName + "." + CSFOLDTYPE.TableName + " created.");
                try {
                    // objSqlTable.dropAllIndices();
                }
                catch (Exception e) {
                }
                objSqlTable.createAllIndices();
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            _vectMsgs.add(e.getMessage());
        }
        finally {
            DBUtil.close(dbBam);
        }

        return bReturn;
    }

    /**
     * declare CSFOLDTYPE in ES
     */
    private void declCSFOLDTYPE() {
        Element eltDeclFields;
        TableMng obTableMng;
        TableAPI objTable;
        Hashtable<String, TableMng.candidateField> hshFields;
        DBUtil dbFld;

        objTable = isTableDeclared(CSFOLDTYPE.TableName);
        hshFields = getCSFOLDTYPEFields();
        obTableMng = new TableMng();
        eltDeclFields = new Element("declCSFOLDTYPE");
        dbFld = null;

        try {
            dbFld = new DBUtil(_DBName);
            eltDeclFields = obTableMng.getTableFields(dbFld,
                                                      CSFOLDTYPE.TableName,
                                                      dbFld.getDBShema(),
                                                      hshFields,
                                                      _DBName);

            if (objTable == null) {
                obTableMng.generTableParams(_DBName,
                                            CSFOLDTYPE.TableName,
                                            CSFOLDTYPE.TableName,
                                            CSFOLDTYPE.DKEY,
                                            ESATools.translateTableLabel(CSFOLDTYPE.TableName),
                                            _DBName,
                                            hshFields,
                                            false,
                                            false);
            }
            else {
                String sDcharset, sXML;
                Document oDoc;
                XMLOutputter oOut;

                sDcharset = CurrentESSession.getEncoding();
                oDoc = new Document(eltDeclFields);
                oOut = clsJDOM.getXMLOutPutter("    ", true, sDcharset);
                sXML = oOut.outputString(oDoc);
                objTable.updateFieldTable(clsStaticData.getNewName("FIELDS"), sXML);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            DBUtil.close(dbFld);
        }
    }

    /**
     * get fields list of CSRIGHTFld SQL Table (controls, ...)
     * 
     * @return HashTable
     * @see TableMng.candidateField
     */
    private Hashtable<String, TableMng.candidateField> getCSFOLDTYPEFields() {
        Hashtable<String, TableMng.candidateField> hshReturn;
        TableMng.candidateField objField;
        String sFieldLabel;
        hshReturn = new Hashtable<String, TableMng.candidateField>();
        // DKEY
        sFieldLabel = ESATools.translateFieldLabel(CSFOLDTYPE.TableName, CSFOLDTYPE.DKEY);
        objField = new TableMng.candidateField(
                CSFOLDTYPE.DKEY,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDTYPE.DKEY, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDTYPE.TableName, CSFOLDTYPE.CODE);
        objField = new TableMng.candidateField(
                CSFOLDTYPE.CODE,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDTYPE.CODE, objField);

        sFieldLabel = ESATools.translateFieldLabel(CSFOLDTYPE.TableName, CSFOLDTYPE.LABEL);
        objField = new TableMng.candidateField(
                CSFOLDTYPE.LABEL,
                sFieldLabel,
                "",
                1,
                null,
                false,
                "",
                false,
                true,
                true,
                true,
                true,
                null);
        hshReturn.put(CSFOLDTYPE.LABEL, objField);
        return hshReturn;
    }
}
