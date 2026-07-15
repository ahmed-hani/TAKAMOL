package es.cls.core.db;

import java.sql.Clob;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.SQLXML;
import java.sql.Statement;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.apache.commons.dbcp.DelegatingConnection;
import org.apache.log4j.Priority;

import es.cls.core.CoreService;
import es.cls.core.HashtableParams;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.rs.CachedResultSet;
import es.cls.core.db.rs.CachedResultSetUK;
import es.cls.core.db.rs.ESResultSet;
import es.cls.core.db.rs.ESResultSetBridge;
import es.cls.core.db.rs.LockedResultSet;
import es.cls.core.db.sql.ParseProtectSelect;
import es.cls.core.db.sqlabstract.SQLTable;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.tools.ESException;
import es.cls.core.tools.StringUtil;
import es.cls.doc.ESDocRecord;
import es.cls.sis.IncIndexManager;

/**
 * Usual db functions (connect, read, write, ...)
 *
 * <br/>$Revision: 1.150.2.8 $
 * <br/>$Date: 2016/06/02 12:17:48 $
 */
public class DBUtil implements java.lang.AutoCloseable {
	
    //===========================================================================
    //      Instance

    private String strDBName = "";
    private boolean blnIntDate = false;
    private static StringUtil utStr = new StringUtil();
    private static clsStaticData sd = clsStaticData.getInstance();

    private JDBCDriverInfo jdbcDriverInfo = null;
    private DBConnectionManager connMgr;
    private Connection cnx = null;
    private boolean bClosed = false;
    private boolean bTraceErrors=true;
    private int dBMaxTableNameLength = -1;
    private int dbMaxColumnNameLength = -1;
    protected boolean autocommitInitial;

    // Variable used as a flag to check if some piece of code can be read later
    // Used to prevent of infinite loops
    private static boolean access = true;
    /**
     * Default constructor
     * @exception SQLException Description of the Exception
     */
    // Default constructor
    public DBUtil() throws SQLException {
        this(null);
    }

    /**
     * Constructor for a specific database URL
     * @param strDBName Description of the parameter
     * @exception SQLException Description of the Exception
     */
    public DBUtil(String strDBName) throws SQLException {

        connMgr = DBConnectionManager.getInstance();
        
        if (strDBName == null || "".equals(strDBName)) {
            this.strDBName = clsStaticData.dPortalDBName;
        }
        else {
            this.strDBName = strDBName;
        }
        connect();
        autocommitInitial = getAutoCommit();
        
        if (DBConnectionManager.getInstance() == DBConnectionManager.getStaticInstance()) {
            clsStaticData.setParamString(this.strDBName+"-DBType", getJDBCDriverInfo().getDBType().getType(),false);
        }
    }

    
    public class ColumnTypes extends HashMap<String, Object> {
    
        private static final long serialVersionUID = 1L;

        public Object get(String key) {
            return super.get(key.toUpperCase());
        }

        @Override
        public Object put(String key, Object value) {
            return super.put(key.toUpperCase(), value);
        }
    }

    /** List to remember structures (synchronised with s_SyncObjectForDBCache) */
    private static class DBObjectsCache extends HashMap<String, Object> {

        /**
         *
         */
        private static final long serialVersionUID = 1L;

        /** Structure to be remembered */
        private class TimeLimitedRemembered {
            private final Object object;
            private final long   lifeTime;
            private final long   birthTime;

            public TimeLimitedRemembered(Object obj) {
                object = obj;
                lifeTime = Long.parseLong( clsStaticData.getParamString("CoreDBCacheTime","5") ) * 1000; // 5 * 1000 = 5 seconds in millisecs;
                birthTime = new java.util.Date().getTime();
            }
        }

        public Object get(String key) {
            TimeLimitedRemembered rememberedObject = (TimeLimitedRemembered) super.get(key);
            if (rememberedObject != null) {
                long actualtime = new java.util.Date().getTime();
                if (actualtime - rememberedObject.birthTime >= rememberedObject.lifeTime) {
                    super.remove(key);
                    rememberedObject = null;
                }
            }
            return (rememberedObject != null) ? rememberedObject.object : null;
        }

        @Override
        public Object put(String key, Object objtoput) {
            super.put(key, new TimeLimitedRemembered(objtoput));
            return objtoput;
        }
    }

    public static class Field {
        protected String name;
        protected Object fieldValue;
        protected int    javaType;
        protected String cmpOperator;

        public Field(String name) {
            init(name, CMPOP_EQUAL, "nop", java.sql.Types.NULL);
        }

        public Field(String name, Object value) {
            init(name, CMPOP_EQUAL, value, java.sql.Types.NULL);
        }

        public Field(String strName, Object value, int javatype) {
            init(strName, CMPOP_EQUAL, value, javatype);
        }

        public Field(String strName, String cmpOperator, Object strValue) {
            init(strName, cmpOperator, strValue, java.sql.Types.NULL);
        }

        public Field(String strName, String cmpOp, Object strValue, int javatype) {
            init(strName, cmpOp, strValue, javatype);
        }

        public Field( DBUtil.Field f ) {
            init( f.name, f.cmpOperator, f.fieldValue, f.javaType );
        }

        public String getCmpOperator() {
            return cmpOperator;
        }

        public int getJavaType() {
            return javaType;
        }

        public String getName() {
            return name;
        }

        public Object getValue() {
            return fieldValue;
        }

        private void init(String strName, String cmpOp, Object strValue, int javatype) {
            name = strName;
            fieldValue = strValue;
            javaType = javatype;
            cmpOperator = cmpOp;
        }

        public void setJavaType(int javatype) {
            javaType = javatype;
        }

        public void setValue(Object value) {
            int type = getJavaType();
            fieldValue = value;
            if (value != null  &&  ( type == Types.TIMESTAMP || type == Types.DATE || type == Types.TIME)) {
                if (value instanceof java.util.Date) {
                    java.util.Date d = (java.util.Date) value;
                    if (d != null) {
                        Calendar c = Calendar.getInstance();
                        c.setTime(d);
                        switch(type) {
                            case Types.TIMESTAMP:
                                //remove nanos seconds (SQLSERVER)
                                int ms = c.get(Calendar.MILLISECOND);
                                c.set(Calendar.MILLISECOND, (ms/10)*10);
                                break;
                            case Types.DATE:
                                c.set(Calendar.HOUR_OF_DAY,0);
                                c.set(Calendar.MINUTE,0);
                                c.set(Calendar.SECOND,0);
                                c.set(Calendar.MILLISECOND,0);
                                break;
                            case Types.TIME:
                                c.set(Calendar.DAY_OF_YEAR,1);
                                c.set(Calendar.YEAR,1970);
                                break;
                        }
                        fieldValue = c.getTime();
                    }
                }
            }
        }

        public void setValue(TableDesc tdesc, Object value) throws Exception {

            int type = getJavaType();

            if (value != null  &&  ( type == Types.TIMESTAMP || type == Types.DATE || type == Types.TIME)) {
                java.util.Date date = null;
                if (value instanceof String ) {
                    String sValue = (String) value;
                    if (sValue.length()>0) {
                        SimpleDateFormat dfIF = tdesc.getInternalDateFormat(getName().toUpperCase());
                        date = dfIF.parse(sValue);
                    }
                }
                else if (value instanceof java.util.Date) {
                    date = (java.util.Date) value ;
                }

                if ( date != null ) {
                    setValue(date);
                }
            }
            // XMLTYPE Oraclev9 (1111)
            // CLOB
            // Others
            else {
                setValue(value);
            }
        }

        @Override
        public String toString() {
            String type;

            switch (javaType) {
            case java.sql.Types.ARRAY:
                type = ":ARRAY";
                break;
            case java.sql.Types.BIGINT:
                type = ":BIGINT";
                break;
            case java.sql.Types.BINARY:
                type = ":BINARY";
                break;
            case java.sql.Types.BIT:
                type = ":BIT";
                break;
            case java.sql.Types.BLOB:
                type = ":BLOB";
                break;
            case java.sql.Types.BOOLEAN:
                type = ":BOOLEAN";
                break;
            case java.sql.Types.CHAR:
                type = ":CHAR";
                break;
            case java.sql.Types.CLOB:
                type = ":CLOB";
                break;
            case java.sql.Types.DATALINK:
                type = ":DATALINK";
                break;
            case java.sql.Types.DATE:
                type = ":DATE";
                break;
            case java.sql.Types.DECIMAL:
                type = ":DECIMAL";
                break;
            case java.sql.Types.DISTINCT:
                type = ":DISTINCT";
                break;
            case java.sql.Types.DOUBLE:
                type = ":DOUBLE";
                break;
            case java.sql.Types.FLOAT:
                type = ":FLOAT";
                break;
            case java.sql.Types.INTEGER:
                type = ":INTEGER";
                break;
            case java.sql.Types.JAVA_OBJECT:
                type = ":JAVA_OBJECT";
                break;
            case java.sql.Types.LONGVARBINARY:
                type = ":LONGVARBINARY";
                break;
            case java.sql.Types.LONGVARCHAR:
                type = ":LONGVARCHAR";
                break;
            case java.sql.Types.NUMERIC:
                type = ":NUMERIC";
                break;
            case java.sql.Types.OTHER:
                type = ":OTHER";
                break;
            case java.sql.Types.REAL:
                type = ":REAL";
                break;
            case java.sql.Types.REF:
                type = ":REF";
                break;
            case java.sql.Types.SMALLINT:
                type = ":SMALLINT";
                break;
            case java.sql.Types.STRUCT:
                type = ":STRUCT";
                break;
            case java.sql.Types.TIME:
                type = ":TIME";
                break;
            case java.sql.Types.TIMESTAMP:
                type = ":TIMESTAMP";
                break;
            case java.sql.Types.TINYINT:
                type = ":TINYINT";
                break;
            case java.sql.Types.VARBINARY:
                type = ":VARBINARY";
                break;
            case java.sql.Types.VARCHAR:
                type = ":VARCHAR";
                break;

            case java.sql.Types.NULL:
            default:
                type = "";
                break;
            }

            return name + ":" + fieldValue + type;
        }
        
        /**
         * method used has a filter, in order to know whether object is contained in a list or not
         * compare on name attribute
         * @param list
         */
        public boolean containedInList(List<Field> list) {

            boolean contained=false;
            for (Field field : list) {
                if (this.name.equals(field.getName())) {
                    contained = true;
                    break;
                }
            }

            return contained;
        }
    }
    public static final String CMPOP_EQUAL        = "=";
    public static final String CMPOP_DIFFERENT    = "<>";
    public static final String CMPOP_LIKE         = "LIKE";
    public static final String CMPOP_GREATER      = ">";
    public static final String CMPOP_GREATEREQUAL = ">=";
    public static final String CMPOP_LESS         = "<";
    public static final String CMPOP_LESSEQUAL    = "<=";

    /** A simple object used to synchronize doesTableExist() execution */
    private static Object staticCacheLock = new Object();
    /**
     * Remember the tables of a database during some minutes to speed up access and avoid temp
     * tables
     */
    private static DBObjectsCache s_DBObjectsCache = null;

    static {
        s_DBObjectsCache = new DBObjectsCache();
    }
    /**
     * This method is a facility to allow a clean connection close
     *
     * @param dbUtil
     *            The dbUtil object to be closed and released
     */
    public static void close(DBUtil dbUtil) {
        if (dbUtil != null) {
            
            dbUtil.close();
            dbUtil = null;
        }
    }
    
    /**
     * This method can be used to initialize autocommit property.
     * It must be used if the connexion is transactional (setAutoCommit(false))
     * It's easier for the caller than memorize status after instantiation and set befaore close.
     *
     * @param dbUtil  The dbUtil object to initialize autocommit property
     */
    public  static void setAutoCommitInitial(DBUtil dbUtil ) {
        if (dbUtil != null) {
            dbUtil.setAutoCommitInitial(false);
        }
    }
    

    
    /**
     * Check autocommit property.
     * It's used before returning connexion
     * If it's not a closing context, set the autocommit property by initial value (generally true )
     * 
     * @param dbUtil    The dbUtil object to check
     * @param onClose   true if it's a closing context, false otherwise
     */
    private  void setAutoCommitInitial(boolean onClose) {
        try {
            boolean autocommitFinal = getAutoCommit();
            if (autocommitFinal != autocommitInitial) {
                if (onClose) {
                    clsStaticData.tra.warn("Missing DBUtil.setInitialAutocommit() : " + DBConnectionManager.getInstance().getCallStack(cnx));
                }
                else {
                    setAutoCommit(autocommitInitial);
                }
            }
        }
        catch (SQLException e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }
    }
    
    
    
    
    public static void closePrepareStatement(PreparedStatement pstmt) {
        if (pstmt != null) {
            try {
                pstmt.close();
            }
            catch (SQLException e) {
                clsStaticData.tra.error(e.getMessage(),e);
            }
            pstmt = null;
        }
    }
    public static void closeRS(ResultSet rs) {
        try {
            if (rs != null) {
                if (rs.getStatement() == null) {
                    rs.close();
                }
                else {
                    rs.getStatement().close();

                    if (rs instanceof ESResultSetBridge) {
                        // ESResultSetBridge and its Subclasses which encapsulate a ResultSet need
                        //  to close their own resources. A call to isClosed() prevent to close twice
                        //  the inner ResultSet already closed by rs.getStatement().close().
                        rs.close();
                    }
                }
                rs = null;
            }
        }
        catch (Exception e) {
            if (rs instanceof CachedResultSet) {
                // nothing to do CachedResulSet does not need to be closed
            }
            else {
                clsStaticData.tra.error("Exception in closing a ResultSet Object: " + e.getMessage(),e);
            }
        }
    }
    public static void closeStatement(Statement stmt) {
        if (stmt != null) {
            try {
                stmt.close();
            }
            catch (SQLException e) {
                clsStaticData.tra.error( e.getMessage(), e );
            }
            stmt = null;
        }
    }
    /**
     * Get the DataSource object using the DBConnectionManager
     *
     * @param dbName
     *            The database name
     * @return A DataSource object
     */
    public static ESDataSource getESDataSource(String dbName) {
        if (clsStaticData.isDBUsed()) {
            return DBConnectionManager.getInstance().getESDataSource(dbName);
        }
        else {
            return null;
        }
    }
    /**
     * Returns a string containing a given field value. <br/>
     * If the value is null, it returns an empty string. <br/>
     * For the <b>Date</b> field type, the value is transformed by the formater
     *
     * @param field
     *            The field to obtain fieldValue
     * @param dfVDF
     *            The date formatter use to format date or time fields
     * @return A string containing the field value
     * @throws Exception
     */
    public static String getFieldValue(DBUtil.Field field, SimpleDateFormat dfVDF) throws Exception {
        String strValue = "";

        Object objectValue = field.getValue();
        int javatype = field.getJavaType();

        // If value is updated by setValue method
        if (objectValue instanceof String) {
            strValue = (String) objectValue;
        }
        else {
            // Colonne de type XMLTYPE Oraclev9 (1111)
            if (field.getJavaType() == Types.SQLXML ||
                field.getJavaType()  == 2007   ) { //back compatibility for old oracle drivers version
                SQLXML xmlType;

                xmlType = (SQLXML) field.getValue();
                if (xmlType != null) {
                    strValue = xmlType.getString();
                }
                else {
                    strValue = "";
                }
            }
            else {
                if (field.getJavaType() == Types.CLOB) {
                    Clob clob;

                    clob = (Clob) field.getValue();
                    if (clob == null) {
                        strValue = "";
                    }
                    else {
                        long lng = clob.length();
                        int intLen = new Long(lng).intValue();
                        strValue = clob.getSubString(1, intLen);
                    }
                }
                else if (javatype == Types.TIMESTAMP || javatype == Types.TIME || javatype == Types.DATE) {
                    String sVal;
                    java.util.Date d = (java.util.Date) field.getValue();

                    if (d != null) {
                        if ((null != (sVal = dfVDF.format(d.getTime())))) {
                                strValue = sVal;
                        }
                    }
                }
                else if (javatype == Types.BOOLEAN ) {

                    Boolean b = (Boolean) field.getValue();
                    strValue = b.toString();
                }
                else {
                    if (field.getValue() != null) {
                        strValue = String.valueOf(field.getValue());
                    }
                }
            }
        }
        if (strValue == null) {
            strValue = "";
        }

        return strValue;
    }

    /**
     * Get auto increment field
     *
     * @param rsmd
     *            ResultSetMetaData
     * @return Auto increment field
     */
    public static String getIdentityField(ResultSetMetaData rsmd) {
        String ret = null;
        int columnCount;
        try {
            columnCount = rsmd.getColumnCount();

            for (int i = 1; i <= columnCount; i++) {
                if (rsmd.isAutoIncrement(i)) {
                    ret = rsmd.getColumnName(i).toUpperCase();
                    break;
                }
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
        }

        return ret;
    }

    /**
     * Permet d'ins�rer un enregistrement et de r�cuperer un champ sur cet enregistrement
     * sous condition que la liste des champs pass� en param�tre consitue un identifiant unique de
     * cet enregistrement
     *
     * @param dBName
     * @param tableName
     * @param fields
     * @return New key as String
     * @throws Exception
     */
    public static final String getKeyInsert(String dBName, String tableName, Hashtable<String, String> fields) throws Exception {
        return getKeyInsert(null, dBName, tableName, fields);
    }
    public static final String getKeyInsert(ESDocRecord record, String dBName, String tableName, Hashtable<String, String> fields) throws Exception {
        StringBuffer query;
        DBUtil db;
        DBUtil dbSys;
        String insertedKey;
        Vector<Field> vFields;
        Vector<Field> vQueryFields;

        vFields = new Vector<Field>();
        vQueryFields = new Vector<Field>();
        insertedKey = "";
        query = new StringBuffer("");
        getKeyInsertPrepare(dBName, tableName, fields, vFields, vQueryFields, query);

        db = null;
        dbSys = null;
        ResultSet rs = null;
        try {
            int nbRecord;
            db = new DBUtil(dBName);
            db.setAutoCommit(true);

            synchronized (db) {
                db.execInsertPrepareStatement(tableName, vFields);
                rs = db.execQueryPrepareStatement(tableName, query.toString(), vQueryFields);
            }
            nbRecord = 0;
            while (rs.next()) {
                insertedKey = rs.getString(1);
                nbRecord++;
            }
            if (nbRecord > 1) {
                clsStaticData.tra.error("Record is not unique");
            }
            // @TODO : ARU : Si le compteur de la table est g�r� par EverSuite
            // MAJ de CSCOUNT
            UpdateLinksAndFT majRecord;

            majRecord = new UpdateLinksAndFT();
            majRecord.addTIJob(db, record, dBName, tableName, insertedKey, IncIndexManager.Operation.Insertion);
            if (record != null && record.getDbSys() != null) {
                majRecord.doTIJob(record.getDbSys());
            }
            else {
                if (!db.isSystemDatabase()) {
                    dbSys = new DBUtil();
                    majRecord.doTIJob(dbSys);
                }
                else {
                    majRecord.doTIJob(db);
                }
            }
        }
        catch (Exception e) {
            throw e;
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(db);
            DBUtil.close(dbSys);
        }
        return insertedKey;
    }

    public static void getKeyInsertPrepare(
                                           String dBName,
                                           String tableName,
                                           Hashtable<String, String> hashFields,
                                           Vector<Field> updateFields,
                                           Vector<Field> queryFields,
                                           StringBuffer querySQL) throws Exception {
        Enumeration<String> keysField;

        keysField = hashFields.keys();
        TableDesc tdesc = new TableDesc(dBName, tableName);
        String uniqKeyField = tdesc.getUKField();

        querySQL.append("select max(").append(uniqKeyField).append(") from ").append(tableName).append(" where ");

        while (keysField.hasMoreElements()) {
            String name;
            String value;
            boolean isValueNull;
            DBUtil.Field field;

            name = keysField.nextElement();
            value = hashFields.get(name);

            field = new DBUtil.Field(name, value);
            updateFields.add(field);

            isValueNull = value.equalsIgnoreCase("null");
            if (queryFields.size() > 0) {
                if (querySQL.length() > 0 && !isValueNull && !value.equalsIgnoreCase("")) {
                    querySQL.append(" and ");
                }
            }
            if (!isValueNull) {
                value = "'" + value.replaceAll("'", "''") + "'";
            }

            if (!isValueNull && !value.equalsIgnoreCase("''")) {
                querySQL.append(name).append("=?");
                queryFields.add(field);
            }
        }
    }

    /**
     * Must not throw Exception to not avoid insert by Record.execute(...)
     *
     * @param dbName
     * @param tableName
     * @param htRec
     * @return New key as String
     */
    public static String getNewKey(String dbName, String tableName, Hashtable<String, String> htRec) {
        StringBuffer querySQL;
        Vector<Field> updateFields;
        Vector<Field> queryFields;
        String newKey;
        ResultSet rsUK;
        DBUtil dBData;

        querySQL = new StringBuffer();
        updateFields = new Vector<Field>();
        queryFields = new Vector<Field>();
        newKey = "";

        dBData = null;
        rsUK = null;
        try {
            DBUtil.getKeyInsertPrepare(dbName,
                                       tableName,
                                       htRec,
                                       updateFields,
                                       queryFields,
                                       querySQL);
            dBData = new DBUtil(dbName);
            rsUK = dBData.execQueryPrepareStatement(tableName, querySQL.toString(), queryFields);
            if (rsUK.next()) {
                newKey = dBData.getFieldValue(rsUK, 1);
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
        }
        finally {
            DBUtil.closeRS(rsUK);
            DBUtil.close(dBData);
        }

        return newKey;
    }

    public static void setFieldValue(ResultSet rs, String strFieldName, String strFieldValue) throws SQLException {
        rs.updateString(strFieldName, strFieldValue);
        rs.updateRow();
    }




    public void setTraceErrors(boolean bTraceErrors) {
        this.bTraceErrors = bTraceErrors;
    }

    public boolean getTraceErrors() {
        return this.bTraceErrors;
    }

    /**
     *
     * @param arTD
     * @param pos
     * @return size
     */
    public int asnGetIntSize(byte[] arTD, int pos) {
        int i = pos;
        int p = 0;
        if (abs(arTD[i]) > 128) {
            p = arTD[i] - (byte) 128 + 1;
        }
        else {
            p = 1;
        }
        return p;
    }

    /**
     *
     * @param arTD
     * @param pos
     * @return int
     */
    public int asnGetTagSize(byte[] arTD, int pos) {
        int i = pos;
        while (abs(arTD[i]) > 128) {
            i++;
        }
        i = i - pos + 1;
        return i;
    }

    /**
     *
     * @param arTD
     * @param pos
     * @return int
     */
    public int asnLitInt(byte[] arTD, int pos) {
        int i = pos;
        int p = 0;
        int s = 0;
        if (abs(arTD[i]) > 128) {
            p = arTD[i] - (byte) 128;
            int s1 = abs(arTD[i + 1]);
            int s2 = abs(arTD[i + 2]);
            int s3 = abs(arTD[i + 3]);
            int s4 = abs(arTD[i + 4]);
            switch (p) {
            case 1:
                s = s1;
                break;
            case 2:
                s = s1 * 256 + s2;
                break;
            case 3:
                s = s1 * 65536 + s2 * 256 + s3;
                break;
            case 4:
                s = s1 * 16777216 + s2 * 65536 + s3 * 256 + s4;
                break;
            default:
                break;
            }
        }
        else {
            p = 0;
            s = arTD[i];
        }
        return s;
    }

    /**
     *
     * @param arTD
     * @param pos
     * @return int
     */
    public int asnLitTag(byte[] arTD, int pos) {
        int i = pos;
        int p = 0;
        int s = 0;
        while (abs(arTD[i]) > 128) {
            p = arTD[i] - (byte) 128;
            s = s + (p * 128);
            i++;
        }
        s = s + arTD[i];
        return s;
    }

    /**
     * Description of the method
     *
     *@param b
     *            Description of the parameter
     *@return Description of the return value
     */
    private int abs(byte b) {
        if (b >= 0) {
            return b;
        }
        else {
            return b + 256;
        }
    }

    /**
     *
     * @param strLabelRoot
     * @param tag
     * @return String
     */
    public String blocTagToString(StringBuffer strLabelRoot, int tag) {
        StringBuffer str = new StringBuffer(64);
        str.append(strLabelRoot.toString());
        if (tag < 10) {
            str.append("00").append(tag);
        }
        else if (tag < 100) {
            str.append("0").append(tag);
        }
        else {
            str.append(String.valueOf(tag));
        }
        return str.toString();
    }

    private String buildWhereClause( Vector<Field> wherefields, String logicalOperator ) {
        StringBuffer sb = new StringBuffer();

        Vector<Field> tmpfields = new Vector<Field>();

        for (int i = 0, max = wherefields.size(); i < max; i++) {
            DBUtil.Field field = wherefields.get(i);

            if (i > 0) {
                sb.append( ' ' );
                sb.append( logicalOperator );
            }

            if (field.getValue() == null) {
                sb.append( ' ' );
                sb.append( field.getName() );
                sb.append( ' ' );
                if (field.getCmpOperator() == CMPOP_EQUAL) {
                    sb.append( "is null" );
                }
                else {
                    sb.append( "is not null" );
                }
            }
            else {
                sb.append( ' ' );
                sb.append( field.getName() );
                sb.append( ' ' );
                sb.append( field.getCmpOperator() );
                sb.append( ' ' );
                sb.append( '?' );
                tmpfields.add( field );
            }
        }

        // Only not null fields
        wherefields.clear();
        wherefields.addAll( tmpfields );

        return sb.toString();
    }

    /**
     * Check if the sql command is a SELECT one and not contains any update
     * instructions
     *
     * @param strCommand
     *            The SQL command string
     * @exception Exception
     */
    public void checkQuery(String strCommand) throws Exception {
    	checkQuery(strCommand, null);
    }

    
    public void checkQuery( String strCommand, final String tableName ) throws Exception {

        boolean bSafe = ((CoreService) clsStaticData._serviceManager.getService(serviceList.STR_CORE)).getParamBoolValue("ExecQuerySafe", false);
        if (bSafe) {
            clsStaticData.tra.info("Checking query: " + strCommand);
            if (strCommand.length() > 0) {
                ParseProtectSelect pps = new ParseProtectSelect();
                // Parse and verify the request
                pps.parseVerify( strCommand );
                // If OK, then verify that the tablename is in the request
                if (tableName != null) {
                    Vector<String> tables =  pps.getTablesList();
                    // If tablename is given, must be only this tablename into the result
                    if (! tables.contains( tableName.toUpperCase() )) {
                        throw new ESException( "BadTableIntoQuery", null );
                    }
                }
            }
        }
    }

    public void clearCacheForTable(String schema, String tablename) {
        String key = getTableCacheKey(schema, tablename);
        if (s_DBObjectsCache != null) {
            synchronized (staticCacheLock) {
                s_DBObjectsCache.remove(key);
            }
        }
    }

    /**
     * This function closes the open connection
     */
    @Override
    public void close() {
        if (!bClosed) {
            setAutoCommitInitial(true);
            connMgr.freeConnection(cnx);
            bClosed = true;
        }
    }

    /**
     * Termine l'ex�cution de la requ�te 'in'
     *
     * @param pHt
     *            La table de hash des param�tres
     **/
    public void closeQueryIn(Hashtable<String, Object> pHt) {
        if (null != pHt) {
            ResultSet rs = null;
            if (null != (rs = (ResultSet) (pHt.get("rs")))) {
                DBUtil.closeRS(rs);
            }
            pHt.remove("iCnt");
            pHt.remove("rs");
        }
        return;
    }

    /**
     * Commits the current transaction (AutoCommit mode must be <b>false</b>)
     *
     * @throws SQLException
     */
    public void commit() throws SQLException {
        // Test to avoid org.postgresql.util.PSQLException: Cannot commit when autoCommit is enabled.
        if (cnx.getAutoCommit() == false) {
            cnx.commit();
        }
    }

    /**
     *
     * @exception SQLException
     */
    public void connect() throws SQLException {

        cnx = connMgr.getConnection(strDBName);
        /*
        while (cnx != null && cnx.isClosed()) {
            clsStaticData.tra.debug("Connexion closed to early : " + connMgr.getCallStack(cnx));
            connMgr.freeConnection(cnx); // somebody has call con.close from extern java
            cnx = connMgr.getConnection(strDBName);
        }
         */

        if (cnx == null) {
            throw new SQLException("Connexion to database '" + strDBName + "' failed");
        }

        bClosed = false;
    }

    /*
     * can be call with
     *
          DBUtil dbSource = null;
          try {
              String dbSourceName = "vesta_dportal";
              String dbTargetName = "esprod";
              String tableName = request.getParameter("tablename");

              dbSource = new DBUtil(dbSourceName);
              dbSource.copyTable(dbTargetName, tableName);
          }
          catch (Exception e) {
              clsStaticData.tra.error( e.getMessage(), e );
          }
          finally {
              DBUtil.close(dbSource);
          }
     *
     *
     *
     */
    public void copyTable(String targetDBName, String tableName) {

        ResultSet rs = null;
        DBUtil dbTarget = null;
        try {
            dbTarget = new DBUtil(targetDBName);
            TableDesc tdesc = new TableDesc(targetDBName, tableName);
            Hashtable<String, Hashtable<String, String>> fields = tdesc.getFields();
            Enumeration<String> eField = fields.keys();

            String fieldList = "";
            Vector<Field> vField = new Vector<Field> ();
            while (eField.hasMoreElements()) {
                String fieldName = eField.nextElement();
                if (vField.size() > 0) {
                    fieldList += ",";
                }

                fieldList += fieldName;
                Field field;

                field = new Field (fieldName, "");
                vField.add(field);
            }

            String sqlSelect = "select " + fieldList + " from " + tableName;
            clsStaticData.tra.debug("select: " + sqlSelect);

            dbTarget.executeUpdate("delete from " + tableName);

            rs = execQuery(sqlSelect);
            while (rs.next()) {

                for (int j = 0; j < vField.size(); j++) {
                    String value;
                    Field field;

                    field = vField.get(j);
                    value = getFieldValue(rs, j + 1);
                    field.setValue(value);

                    clsStaticData.tra.debug("name:" + field.getName() + ", value:" + field.getValue());
                }
                dbTarget.execInsertPrepareStatement(tableName, vField);
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(dbTarget);
        }
    }

    /**
     * Verify if a table exists
     *
     * @param tablename
     * @return true if exists
     * @throws ESException
     */
    public boolean doesTableExistWithCache( String tablename ) throws ESException {
        boolean tableExists = false;

        synchronized (staticCacheLock) {

            String schema = getDBShema();
            // Try to get the table state from the remembering machine
            String key = getTableCacheKey( schema, tablename );
            Boolean obj = null;
            if (s_DBObjectsCache != null) {
                obj = (Boolean) s_DBObjectsCache.get( key );
            }

            // If found and valid, take the value
            if (obj != null) {
                tableExists = obj.booleanValue();
            }
            // If not found or if outdated, search again
            else { // (obj == null)

                ResultSet rs = null;
                DatabaseMetaData md = null;
                String[] tblType = { "TABLE", "VIEW" };
                try {
                    // A table may not have a schema : case of an access database
                    boolean retry = false;
                    do {
                        md = getConnection().getMetaData();
                        if (schema != null && schema.length() == 0) {
                            schema = null;
                        }

                        try {
                            rs = md.getTables( null, schema, tablename, tblType );
                            retry = false;
                        }
                        catch (SQLException e) {
                        	closeRS(rs);
                            rs = null;

                            try {
                                rs = md.getTables( null, null, tablename, tblType );
                                retry = false;
                            }
                            catch (SQLException e1) {
                            	closeRS(rs);
                                rs = null;
                                // Chance to have a not valid connection (database may have been restarted)
                                // and for example this exception:
                                //  java.sql.SQLException: System or internal error java.net.SocketException: Software caused connection abort: socket write error
                                retry = !retry;
                                if (retry) {
                                    close();
                                    DBConnectionManager.getInstance().refreshDataSource( getDBName() );
                                    connect();
                                }
                            }
                        }
                    }
                    while (retry);

                    String foundname = null;
                    if (rs != null) {
                        if (!rs.next()) {
                            closeRS(rs);
                            rs = null;
                            // PostgreSQL needs to query with lowercase
                            rs = md.getTables( null, schema, tablename.toLowerCase(), tblType );
                            if (rs != null && rs.next()) {
                                foundname = rs.getString( "TABLE_NAME" );
                            }
                        }
                        else {
                            foundname = rs.getString( "TABLE_NAME" );
                        }
                        // Informix return a table name with several spaces at the end
                        if (foundname != null) {
                            foundname = foundname.trim();
                        }
                    }

                    if (foundname != null && foundname.equalsIgnoreCase( tablename )) {
                        tableExists = true;
                    }
                }
                catch (Exception e) {
                    throw new ESException( "Exception occured in doesTableExistWithCache(), tablename=" + tablename + ", msg: " + e.getMessage(), null );
                }
                finally {
                    closeRS(rs);
                    rs = null;
                }

                // Remember it for some time
                if (s_DBObjectsCache != null) {
                    s_DBObjectsCache.put( key, new Boolean( tableExists ) );
                }
            }
        }

        return tableExists;
    }

    public int execDeletePrepareStatement(String strTableName, List<Field> wherefields) throws SQLException, ESException {
        return execDeletePrepareStatement(strTableName, new Vector<Field>(wherefields));
    }

    public int execDeletePrepareStatement(String strTableName, Vector<Field> wherefields) throws SQLException, ESException {
        return execPrepareStatement("DELETE", strTableName, new Vector<DBUtil.Field>(), wherefields, null);
    }

    public int execDeletePrepareStatement(String strTableName, Vector<Field> vFields, String strWhere) throws SQLException, ESException {
        return execPrepareStatement("DELETE", strTableName, vFields, null, strWhere);
    }

    /**
     * Executes an <b>insert</b> instruction and return the number of inserted
     * records
     *
     *@param strSQL
     *            The SQL command string
     *@return Number of inserted records
     *@exception Exception
     *                Description of the Exception
     *@exception SQLException
     *                Description of the Exception
     */
    public int execInsert(String strSQL) throws Exception, SQLException {
        Statement stmt;
        int rowCount;

        stmt = null;
        rowCount = 0;
        try {
            stmt = cnx.createStatement();
            rowCount = stmt.executeUpdate(strSQL);
        }
        catch (Exception e) {
            throw e;
        }
        finally {
            closeStatement(stmt);
        }

        return rowCount;
    }

    public int execInsertPrepareStatement(String strTableNameInit, List<Field> vFields) throws SQLException, ESException {
        return execInsertPrepareStatement (strTableNameInit, new Vector<Field>(vFields));
    }

    public int execInsertPrepareStatement(String strTableNameInit, Vector<Field> vFields) throws SQLException, ESException {
        return execPrepareStatement("INSERT", strTableNameInit, vFields, null, null);
    }

    /**
     * Attention, le champ de cl� principale (UniqueKeyValue) ne doit pas �tre cit� ! Il est
     * d�termin� � partir de la d�claration de la table
     *
     * @param strTableNameLocal
     * @param vFields
     * @return SQL result
     * @throws SQLException
     * @throws Exception
     */
    public long execInsertPrepareStatementCounterES(String strTableNameLocal, List<Field> vFields) throws SQLException, Exception {
        DBUtil.Field f;
        long iNewKey;
        TableDesc tableDesc;

        iNewKey = getCounterValue(strTableNameLocal);
        tableDesc = new TableDesc(strDBName, strTableNameLocal);
        f = new DBUtil.Field(tableDesc.getUKField(), new Long(iNewKey).toString());
        vFields.add(f);

        execInsertPrepareStatement(strTableNameLocal, vFields);
        return iNewKey;
    }

    /**
     * Executes a data manipulation instruction (insert, update or delete) and
     * returns the number of concerned records
     *
     *@param strSQL
     *            Description of the Parameter
     *@return The number of concerned records
     *@exception Exception
     *                Description of the Exception
     *@exception SQLException
     *                Description of the Exception
     */
    public int execModify(String strSQL) throws Exception, SQLException {
        Statement stmt;
        int rowCount;

        stmt = null;
        rowCount = 0;
        try {
            stmt = cnx.createStatement();
            rowCount = stmt.executeUpdate(strSQL);
        }
        catch (Exception e) {
            if (bTraceErrors) {
                clsStaticData.tra.error(strSQL);
            }
            throw e;
        }
        finally {
            closeStatement(stmt);
        }
        return rowCount;
    }

    public String getPrepareStatementString(
                                            String strType,
                                            String strTableName,
                                            Vector<Field> vFields,
                                            Vector<Field> wherefields,
                                            String strWhere) throws ESException {
        String strStatement;
        Field field;
        Enumeration<Field> eFields;

        strStatement = "";
        // --------------------------------- INSERT
        if (strType.equalsIgnoreCase("insert")) {
            String strNames;
            String strValues;

            eFields = vFields.elements();
            strNames = "";
            strValues = "";
            while (eFields.hasMoreElements()) {
                field = eFields.nextElement();

                if (strNames.length() != 0) {
                    strNames += ",";
                    strValues += ",";
                }
                strNames += field.name;
                strValues += "?";
            }
            strStatement += "insert into " + strTableName + " (" + strNames + ") values (" + strValues + ")";
        }
        // --------------------------------- UPDATE
        else if (strType.equalsIgnoreCase("update")) {
            eFields = vFields.elements();
            while (eFields.hasMoreElements()) {
                field = eFields.nextElement();

                if (strStatement.length() != 0) {
                    strStatement += ",";
                }
                strStatement += field.name + "=?";
            }
            strStatement = "update " + strTableName + " set " + strStatement;
            if (wherefields != null) {
                strStatement += " where " + buildWhereClause(wherefields, "and");
            }
            else if (strWhere != null && strWhere.length() > 0) {
                strStatement += " where " + strWhere;
            }
        }
        // --------------------------------- UPDATEINC
        else if (strType.equalsIgnoreCase("updateinc")) {
            eFields = vFields.elements();
            while (eFields.hasMoreElements()) {
                field = eFields.nextElement();

                if (strStatement.length() != 0) {
                    strStatement += ",";
                }
                strStatement += field.name + "=" + field.name + "+?";
            }
            strStatement = "update " + strTableName + " set " + strStatement;
            if (wherefields != null) {
                strStatement += " where " + buildWhereClause(wherefields, "and");
            }
            else if (strWhere != null && strWhere.length() > 0) {
                strStatement += " where " + strWhere;
            }
        }
        // --------------------------------- DELETE
        else if (strType.equalsIgnoreCase("delete")) {

            strStatement = "delete from " + strTableName;
            if (wherefields == null && (strWhere == null || strWhere.length() == 0)) {
                throw new ESException( "Where clause is mandatory for execPrepareStatement() DELETE", null);
            }

            if (wherefields != null) {
                strStatement += " where " + buildWhereClause(wherefields, "and");
            }
            else {
                strStatement += " where " + strWhere;
            }
        }
        else {
            throw new ESException( "Invalid exec type '{0}' for execPrepareStatement()", new Object[] { strType });
        }

        return strStatement;
    }

    /**
     * Execute un INSERT, un UPDATE ou un DELETE via un prepareStatement.<br/>
     * Permet par exemple l'update ou l'insert de BLOB.<br/>
     * Parse un vecteur qui contient des instances de DBUtil.Field
     *
     * @param strType
     *            (INSERT|UPDATE|DELETE)
     * @param strTableName
     * @param vFields
     *            La liste des noms des champs avec leur valeur Vector(Hashtable)
     * @param wherefields
     *            A vector of fields to use for the where clause
     * @param strWhere
     *            If 'wherefields' is null, this string is used as a where clause
     */
    private int execPrepareStatement(
                                     String strType,
                                     String strTableName,
                                     Vector<Field> vFields,
                                     Vector<Field> wherefields,
                                     String strWhere)
 throws SQLException, ESException {
        String strStatement;

        strStatement = getPrepareStatementString(strType,
                                                 strTableName,
                                                 vFields,
                                                 wherefields,
                                                 strWhere);

        return execUpdatePrepareStatement(strTableName, strStatement, vFields, wherefields);
    }

    /**
     * Returns a ResultSet object after executing the Sql parameter
     * no security applied on this method
     * @param strSQL The SQL command string
     * @return A ResultSet object to access found records
     * @exception Exception Description of the Exception
     * @deprecated
     * @see DBUtil.execQueryWithCheckTableQuery
     * @see DBUtil.execQueryPrepareStatement
     */
    public ResultSet execQuery(String strSQL) throws Exception {
        return execQuery(strSQL, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
    }

    /**
     * Returns a ResultSet object after executing the Sql parameter
     * no security applied on this method
     * @param strSQL The SQL command string
     * @param rsType
     * @param rsConcurrency
     * @return A ResultSet object to access found records
     * @exception Exception Description of the Exception
     * @throws SQLException
     * @deprecated
     * @see DBUtil.execQueryWithCheckTableQuery
     * @see DBUtil.execQueryPrepareStatement
     */
    public ResultSet execQuery(String strSQL, int rsType, int rsConcurrency) throws Exception, SQLException {
        ResultSet rs = null;
        if (strSQL.equalsIgnoreCase("GetTables")) {
            rs = execGetTables();
        }
        else {
            rs = execQueryWithoutCheckTableQuery(strSQL, rsType, rsConcurrency);
        }
        return rs;

    }
    /**
     * Returns a ResultSet of getMetaData
     *
     * @return A ResultSet object to access found tables
     * @exception Exception Description of the Exception
     * @throws SQLException
     */
    public ResultSet execGetTables() throws Exception, SQLException {
        ResultSet rs = null;
        try {
            DatabaseMetaData md = cnx.getMetaData();
            String[] tblType = { "TABLE", "VIEW" };
            rs = md.getTables(null, null, "%", tblType);
        }
        catch (Exception e) {
            DBUtil.closeRS(rs);
            if (bTraceErrors) {
                clsStaticData.tra.error("DBName = " + strDBName + " : Sql = GetTables", e);
            }
            throw e;
        }
        return rs;
    }
    
    public ResultSet execQueryWithCheckTableQuery(String strTableName, String strSQL, int rsType, int rsConcurrency) throws Exception, SQLException {
        clsParams.checkQuery(this.strDBName, strTableName, "query", strSQL);
        return execQueryWithoutCheckTableQuery(strSQL, rsType, rsConcurrency);
    }
    /**
     * Returns a ResultSet object after executing the Sql parameter
     *
     * @param strSQL The SQL command string
     * @param rsType
     * @param rsConcurrency
     * @return A ResultSet object to access found records
     * @exception Exception Description of the Exception
     * @throws SQLException
     */
    private ResultSet execQueryWithoutCheckTableQuery(String strSQL, int rsType, int rsConcurrency) throws Exception, SQLException {
        ResultSet rs = null;
        Statement stmt = null;
        try {
            try {
                stmt = cnx.createStatement(rsType, rsConcurrency);
                rs = stmt.executeQuery(strSQL);
            }
            catch (SQLException e) {
                //
                // Pour gerer les exceptions INFORMIX du type
                // java.sql.SQLException: Scroll cursor can't select blob columns.
                //
                closeStatement(stmt);

                stmt = null;
                stmt = cnx.createStatement(ResultSet.TYPE_FORWARD_ONLY, rsConcurrency);
                try {
                    rs = stmt.executeQuery(strSQL);
                }
                catch (SQLException eRead) {
                    //
                    // Pour gerer les exceptions INFORMIX du type
                    // java.sql.SQLException: : Could not do a physical-order read to fetch next row.
                    //
                    closeStatement(stmt);
                    stmt = null;

                    stmt = cnx.createStatement(ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY);
                    rs = stmt.executeQuery(strSQL);
                }
            }
        }
        catch (Exception e) {
            DBUtil.closeRS(rs);
            if (bTraceErrors) {
                clsStaticData.tra.error("DBName = " + strDBName + " : Sql = " + strSQL, e);
            }
            throw e;
        }
        return rs;
    }

    /**
     * Permet d'ex�cuter une requ�te
     * select avec la condition where z in ({list})
     * par paquets, car en effet certains sgbdr (oracle...) plantent si cette
     * 'list' est trop longue. Renvoie un objet CacheResultSet.
     *
     * @param req
     *            La requ�te : La requ�te : "select x from y where z in ("
     * @param tdesc
     *            La description de la table
     * @param paket
     *            La longueur d'un paquet (entre un et mille, ceci peut d�pendre du sgbdr)
     * @return Renvoie un objet CacheResultSet
     **/
    public CachedResultSet execQueryIn(String req, TableDesc tdesc, int paket) {
        return execQueryIn(req, tdesc, paket, false, null);
    }

    public CachedResultSet execQueryIn(String req, TableDesc tdesc, int paket, boolean unicity, Vector<Field> vFields) {
        CachedResultSet cachedRs = null; // The cached rs to populate with multiple standard rs
        ResultSet rs = null; // The standard resultset to search into the database
        try {
            if (paket <= 0) {
                paket = 100;
            }
            String ukField = tdesc.getUKField();
            // Create a CachedResultSet to remember all the results
            if (unicity) {
                cachedRs = new CachedResultSetUK(ukField);
            }
            else {
                cachedRs = new CachedResultSet();
            }
            cachedRs.setDbName(getDBName());
            // Find first Where
            Pattern tpIn = Pattern.compile("\\p{Blank}in\\p{Blank}", Pattern.MULTILINE | Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
            String[] sTabSplitIn = tpIn.split(new StringBuffer(req));
            // Find first Order by
            Pattern tpOrderBy = Pattern.compile("\\border\\sby\\b", Pattern.MULTILINE | Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
            String[] sTabSplitOrderBy = tpOrderBy.split(new StringBuffer(req));
            Vector<Field> vAllFields = new Vector<DBUtil.Field>();
            if (sTabSplitIn.length > 1) {
                boolean bNumericUkField = false;
                if (vFields != null) {
                    vAllFields.addAll(vFields);
                }
                if (tdesc.isNumeric(ukField)) {
                    bNumericUkField = true;
                }
                String reqBeforeIn;
                String reqAfterIn;
                reqBeforeIn = sTabSplitIn[0];
                reqAfterIn = sTabSplitIn[1].substring(sTabSplitIn[1].indexOf(')') + 1);
                String keys = sTabSplitIn[1].substring(sTabSplitIn[1].indexOf('(') + 1, sTabSplitIn[1].indexOf(')'));
                KeysSplitter ks = new KeysSplitter(keys, paket, ',');
                Vector<String> keysBlocks = ks.getKeysBlocks();
                for (int j = 2; j < sTabSplitIn.length; j++) {
                    reqAfterIn += " in" + sTabSplitIn[j];
                }
                if (keysBlocks != null && keysBlocks.size() > 0) {
                    String strCommand;
                    String[] akeys = keysBlocks.get(0).split(",");
                    strCommand = reqBeforeIn;
                    for (int i = 0; i < akeys.length; i++) {
                        String keyValue = unquote(akeys[i]);
                        if (i == 0) {
                            strCommand += " = ?" ;
                        }
                        else {
                            strCommand += " or " + ukField+ " = ?";
                        }
                        if (bNumericUkField) {
                            vAllFields.add(new Field(ukField, keyValue, java.sql.Types.NUMERIC));
                        }
                        else {
                            vAllFields.add(new Field(ukField, keyValue));
                        }
                    }
                    if (reqAfterIn.length() >= 1) {
                        strCommand += reqAfterIn;
                    }
                    if (sTabSplitOrderBy.length <= 1) {
                        strCommand += " order by " + ukField;
                    }
                    // Execute the first block of keys already in the command
                    rs = execQueryPrepareStatement(tdesc.getDBTable(), strCommand, vAllFields, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY );
                    cachedRs.populate(rs, 1, 0);
                    // More than one block of keys exist, must execute several request
                    // Starts at 1
                    for (int i = 1; i < keysBlocks.size(); i++) {
                        vAllFields = new Vector<DBUtil.Field>();
                        if (vFields != null) {
                            vAllFields.addAll(vFields);
                        }
                        // Close the previous ResultSet
                        closeRS(rs);
                        // Obtain a new one
                        akeys = keysBlocks.get(i).split(",");
                        strCommand = reqBeforeIn;
                        for (int j = 0; j < akeys.length; j++) {
                            String keyValue = unquote(akeys[j]);
                            if (j == 0) {
                                strCommand += " = ?" ;
                            }
                            else {
                                strCommand += " or " + ukField+ " =  ?";
                            }
                            if (bNumericUkField) {
                                vAllFields.add(new Field(ukField, keyValue, java.sql.Types.NUMERIC));
                            }
                            else {
                                vAllFields.add(new Field(ukField, keyValue));
                            }
                        }
                        if (reqAfterIn.length() >= 1) {
                            strCommand += reqAfterIn;
                        }
                        if (sTabSplitOrderBy.length <= 1) {
                            strCommand += " order by " + ukField;
                        }
                        rs = execQueryPrepareStatement(tdesc.getDBTable(), strCommand, vAllFields, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
                        // And add population to the CachedResultSet
                        cachedRs.populateMore(rs);
                    }
                }
            }
            // The last rs will be closed at the end of this method
        }
        catch (Exception e) {
            clsStaticData.tra.error("Error", e);
        }
        finally {
            closeRS(rs);
        }
        return cachedRs;
    }

    private String unquote(String value) {
        String unquotedValue = value;
        if (unquotedValue.startsWith("'") && unquotedValue.endsWith("'")) {
            unquotedValue = unquotedValue.substring(1, unquotedValue.length() - 1);
        }
        return unquotedValue;
    }
    public ResultSet execQueryPrepareStatement(String strTableName, String strStatement, List<Field> lFields) throws SQLException, ESException {
     	return execQueryPrepareStatement (strTableName, strStatement, lFields, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY);
    }

    /**
     * Execute a SELECT via a PreparedStatement.
     * Parse a vector of DBUtil.Field values
     *
     * @param strTableName
     *            Name of the table, to obtain a TableDesc
     * @param strStatement
     *            The request containing '?'
     * @param vFields
     *            List of fields, which values will replace '?'
     * @return ResultSet
     * @exception SQLException
     *                , ESException
     * @deprecated use the method that has fields as list
     * @throws ESException
     */
    public ResultSet execQueryPrepareStatement(String strTableName, String strStatement, Vector<Field> vFields) throws SQLException, ESException {
        return execQueryPrepareStatement(strTableName, strStatement, vFields, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY);
    }

    /**
     * Execute a SELECT via a PreparedStatement.
     * Parse a vector of DBUtil.Field values
     *
     * @param strTableName
     *            Name of the table, to obtain a TableDesc
     * @param strStatement
     *            The request containing '?'
     * @param vFields
     *            List of fields, which values will replace '?'
     * @param rsType
     * @param rsConcurrency
     * @return ResultSet
     * @exception SQLException
     *                , ESException
     * @throws ESException
     */
    public ResultSet execQueryPrepareStatement(
                                               String strTableName,
                                               String strStatement,
                                               List<Field> vFields,
                                               int rsType,
                                               int rsConcurrency) throws ESException, SQLException
    {
        // no limit by default
        int coreQueryLimit = 0;

        if (access) {
            access = false;
            coreQueryLimit = Integer.parseInt( clsStaticData.getCoreParamString("coreQueryLimit", "0"));
            access = true;
        }
        
        return execQueryPrepareStatement(strTableName, strStatement, vFields, rsType, rsConcurrency,coreQueryLimit);
    }
    
    
    /**
    * Execute a SELECT via a PreparedStatement.
    * Parse a vector of DBUtil.Field values
    *
    * @param strTableName
    *            Name of the table, to obtain a TableDesc
    * @param strStatement
    *            The request containing '?'
    * @param vFields
    *            List of fields, which values will replace '?'
    * @param rsType
    * @param rsConcurrency
    * @return ResultSet
    * @throws SQLException 
    * @throws ESException 
    * @throws Exception 
    */
   public ResultSet execQueryPrepareStatement(
                                              String strTableName,
                                              String strStatement,
                                              List<Field> vFields,
                                              int rsType,
                                              int rsConcurrency,
                                              int coreQueryLimit) throws SQLException, ESException 
   {
       ResultSet result = null;

       // Si autre chose que TYPE_FORWARD_ONLY et CONCUR_READ_ONLY, voir execQuery() pour INFORMIX
       try {
           if (coreQueryLimit > 0) {
               result = new ESResultSet(strStatement, vFields, rsType, rsConcurrency, coreQueryLimit,this);
           }
           else {
               result = query( getDBConnection(), strStatement, strTableName, vFields, rsType, rsConcurrency, 0);
           }
       }
       catch (SQLException e) {

           if (bTraceErrors) {
               String errMsg = "Exception DButil.execQueryPrepareStatement '" + strStatement + "', message: ";
               clsStaticData.tra.error(errMsg + e.getMessage(), e);
           }

           throw e;
       }
       finally {
           // Do not close the statement here to let caller to parse the ResultSet.
           // In order to nicely close the statement, the caller will have to close
           //  the ResultSet with DBUtil.closeRS( rs );
       }

       return result;
   }

    public ResultSet query( String query, List<Field> fields, int scrollType, int concurrencyType) throws SQLException, ESException{
        return query( getDBConnection(), query, null, fields, scrollType,  concurrencyType, 0);
    }

    /**
     * execute a query
     * @param query
     * @param tableName
     * @param fields
     * @param scrollType
     * @param concurrencyType
     * @param fetchSize
     * @return
     * @throws SQLException
     * @throws ESException
     */
    public ResultSet query( Connection connection, String query, String tableName, List<Field> fields, int scrollType, int concurrencyType, int fetchSize) throws SQLException, ESException   {
        ResultSet rs = null;
        PreparedStatement pstmt = null;
        Connection cnn = null;
        try {
            cnn = connection;
            pstmt = cnn.prepareStatement(query, scrollType, concurrencyType);
            List<Field> parameters = fields;

            
            if (fetchSize > 0) {
                pstmt.setFetchSize(fetchSize);
            }

            if (parameters != null) {
                substituteValues(pstmt, tableName, parameters);
            }
            if (clsStaticData.log4jDebugLevel <= Priority.DEBUG_INT) {
                // pour les test JUnit on affiche pas la trace ==> 'error'
                if (clsStaticData.getJUnitSafe().booleanValue()) {
                    clsStaticData.tra.debug("Query : [" + query + "]     fields : " + fields);
                }
            }
            rs = pstmt.executeQuery();

        }
        catch (SQLException e) {

        	e.printStackTrace();
            if (cnn != null) {
                cnn = null;
            }

            // Manage some Informix exceptions (may be caused by driver version)

            if (e.getMessage().equals("Scroll cursor can't select blob columns.")) {
                rs = query(connection,query,tableName,fields,ResultSet.TYPE_FORWARD_ONLY,concurrencyType,fetchSize);
            }
            else {
                if (e.getMessage().equals("Could not do a physical-order read to fetch next row.")) {
                    rs = query(connection,query,tableName,fields,ResultSet.TYPE_FORWARD_ONLY,ResultSet.CONCUR_READ_ONLY,fetchSize);
                }
                else {
                    throw e;
                }
            }
        } 
        finally {
            if (pstmt != null) {
                pstmt = null;
            }
        }

        return rs;
    }

    /**
     * Lock access to records using a request "select ... for update".<br/>
     * Closing the LockedResultSet will unlock the corresponding records.<br/>
     * When the method returns, the result is null if the resultset is empty.<br/>
     * Else next() has already been called and the current position is on the first record.<br/>
     * The record must exist, else no lock is done.
     * If the record may not exist, use the other method selectForUpdateOrInsertPrepareStatement()
     * @param tablename
     * @param resultFields
     * @param whereFields
     * @return The LockedResultSet instance, null if empty
     * @throws Exception
     */
    public LockedResultSet selectForUpdatePrepareStatement(
                                                        String tablename,
                                                        Vector<Field> resultFields,
                                                        Vector<Field> whereFields ) throws Exception {
        LockedResultSet result = null;

        // Initialize a "do-nothing" instance for all databases but MySQL.
        // Do it before executing the "select" statement, to have it done atomically.
        LockedResultSet.LRSRemember lrsr = LockedResultSet.forUpdate( this, tablename, whereFields );

        ResultSet rs = null;
        try {
            // Set true to allow to lock with "for update", set false if a lock is provided by forUpdate() before, like with MySQL
            rs = execQueryPrepareStatement( tablename, resultFields, whereFields, "and", null, "asc", !lrsr.isLockProvided() );
            if (rs != null && rs.next()) {

                // The records exist, return position to first
                result = new LockedResultSet( rs, lrsr );
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
            throw e;
        }
        finally {
            if (result == null) {
                DBUtil.closeRS( rs );
            }
        }

        return result;
    }

    /**
     * Lock access to records using a request "select ... for update".<br/>
     * Closing the LockedResultSet will unlock the corresponding records.<br/>
     * When the method returns, the result is null if the resultset is empty.<br/>
     * Else next() has already been called and the current position is on the first record.<br/>
     * <br/>
     * If the record does not exist at the first select attempt it is created, then
     * the select is tempted a second time
     * @param tablename
     * @param resultFields
     * @param whereFields
     * @return The LockedResultSet instance, closing it will unlock the corresponding record(s)
     * @throws Exception
     */

    public LockedResultSet selectForUpdateOrInsertPrepareStatement(
                                                        String tablename,
                                                        Vector<Field> resultFields,
                                                        Vector<Field> whereFields,
                                                        Vector<Field> insertFields ) throws Exception {
        LockedResultSet result = null;

        // Initialize a "do-nothing" instance for all databases but MySQL. MySQL send a GET_LOCK request
        // Do it before executing the "select" statement, to have it done atomically with a next update.
        LockedResultSet.LRSRemember lrsr = LockedResultSet.forUpdate( this, tablename, whereFields );

        ResultSet rs = null;
        try {
            // Must try a second time if insert done the first time
            for (int try_count = 0; try_count < 2; try_count++) {

                // Set true to allow to lock with "for update", set false if a lock is provided by forUpdate() before, like with MySQL
                rs = execQueryPrepareStatement( tablename, resultFields, whereFields, "and", null, "asc", !lrsr.isLockProvided() );
                if (rs != null && rs.next()) {

                    // The records exist, return position to first
                    result = new LockedResultSet( rs, lrsr );
                    break;
                }
                else {
                    // Failed, delete the empty rs
                    DBUtil.closeRS( rs );
                    rs = null;
                    // The selection does not exist, insert a new record
                    try {
                        execInsertPrepareStatement( tablename, insertFields );
                    }
                    catch (Exception e) {
                        if (try_count == 0 && (e instanceof SQLException)
                                && ((SQLException)e).getSQLState().equals( "23000" )) {
                            // Integrity violation detected if 2 inserts are done at the same time So retry.
                            if (getJDBCDriverInfo().isPostgreSql()) {
                                // PostgreSQL needs connection t be restarted
                                boolean autoValue = getAutoCommit();
                                close();
                                connect();
                                setAutoCommit( autoValue );
                            }
                        }
                        else {
                            throw e;
                        }
                    }
                }
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
            throw e;
        }
        finally {
            if (result == null) {
                DBUtil.closeRS( rs );
            }
        }

        return result;
    }




    /**
     * @param strTableName
     * @param vFieldsRS
     * @param vFieldsWhere
     * @return ResultSet
     * @throws ESException
     * @throws SQLException
     * @throws SQLException
     * @throws ESException
     * <XMP>
     *  SAMPLE:
            DBUtil    db;
            ResultSet rsSample;

            db       = null;
            rsSample = null;
            try {
                db = new DBUtil ();

                Vector fieldsResult = new Vector();
                fieldsResult.add(new DBUtil.Field("USERCODE", "nop"));
                fieldsResult.add(new DBUtil.Field("DKEY"    , "nop"));

                Vector fieldsWhere = new Vector();
                fieldsWhere.add(new DBUtil.Field("USERCODE", "admin"));
                fieldsWhere.add(new DBUtil.Field("LANGUAGE", "FR"));

                rsSample = db.execQueryPrepareStatement("CSUSER", fieldsResult, fieldsWhere);
                rsSample.next();
                clsStaticData.tra.debug ("USERCODE : " + rsSample.getString("USERCODE"));
                clsStaticData.tra.debug ("DKEY     : " + rsSample.getString("DKEY"));

            }
            catch (Exception e) {
                clsStaticData.tra.error( e.getMessage(), e );
            }
            finally {
                DBUtil.closeRS (rsSample);
                DBUtil.close (db);
            }
       </XMP>
     */

    public ResultSet execQueryForUpdatePrepareStatement(
                                                        String strTableName,
                                                        Vector<Field> vFieldsRS,
                                                        Vector<Field> vFieldsWhere) throws SQLException, ESException {

        return execQueryPrepareStatement( strTableName, vFieldsRS, vFieldsWhere, "and", null, "asc", true );
    }

    public ResultSet execQueryPrepareStatement(
                                               String strTableName,
                                               List<Field> vFieldsRS,
                                               List<Field> vFieldsWhere) throws SQLException, ESException {
        // vFieldsRS can be null, which means "select *"
        return execQueryPrepareStatement (strTableName, (vFieldsRS != null)?new Vector<Field>(vFieldsRS):null, new Vector<Field>(vFieldsWhere));
    }

    public ResultSet execQueryPrepareStatement(
                                               String strTableName,
                                               Vector<Field> vFieldsRS,
                                               Vector<Field> vFieldsWhere) throws SQLException, ESException {

        return execQueryPrepareStatement( strTableName, vFieldsRS, vFieldsWhere, "and", null, "asc", false );
    }

    public ResultSet execQueryPrepareStatement(String strTableName,
                                               List<Field> vFieldsRS,
                                               List<Field> vFieldsWhere,
                                               List<Field> vFieldOrderBy,
                                               boolean sortAsc ) throws SQLException, ESException {
        // vFieldsRS can be null, which means "select *"
        return execQueryPrepareStatement (strTableName, (vFieldsRS != null)?new Vector<Field>(vFieldsRS):null, new Vector<Field>(vFieldsWhere), (vFieldOrderBy != null)?new Vector<Field>(vFieldOrderBy):null, sortAsc);
    }


    public ResultSet execQueryPrepareStatement(String strTableName,
                                               Vector<Field> vFieldsRS,
                                               Vector<Field> vFieldsWhere,
                                               Vector<Field> vFieldOrderBy,
                                               boolean sortAsc ) throws SQLException, ESException {

        return execQueryPrepareStatement( strTableName, vFieldsRS, vFieldsWhere, "and", vFieldOrderBy, sortAsc ? "asc" : "desc", false );
    }

	/**
	 * 
	 * @param strTableName
	 * @param vFieldsRS
	 * @param vFieldsWhere
	 * @param operator
	 * @param vFieldOrderBy
	 * @param direction
	 * @return
	 * @throws SQLException
	 * @throws ESException
	 * @deprecated use the method execQueryPrepareStatement that takes List as parameter
	 */
    public ResultSet execQueryPrepareStatement(
                                               String strTableName,
                                               Vector<Field> vFieldsRS,
                                               Vector<Field> vFieldsWhere,
                                               String operator,
                                               Vector<Field> vFieldOrderBy,
                                               String direction) throws SQLException, ESException {

        return execQueryPrepareStatement( strTableName, vFieldsRS, vFieldsWhere, operator, vFieldOrderBy, direction, false );
    }
    /**
     * 
     * @param strTableName
     * @param lFieldsRS
     * @param lFieldsWhere
     * @param operator
     * @param lFieldOrderBy
     * @param direction
     * @return
     * @throws SQLException
     * @throws ESException
     */
    public ResultSet execQueryPrepareStatement(
    		String strTableName,
    		List<Field> lFieldsRS,
    		List<Field> lFieldsWhere,
    		String operator,
    		List<Field> lFieldOrderBy,
    		String direction) throws SQLException, ESException {
    	
    	return execQueryPrepareStatement( strTableName, lFieldsRS, lFieldsWhere, operator, lFieldOrderBy, direction, false );
    }


    // This method is private because the parameter "lock_for_update" should not be
    //  used by client with value "true", but only by the API methods
    //  selectForUpdatePrepareStatement() or selectForUpdateOrInsertPrepareStatement(),
    //  because somme database like MySQL could not work with "true".
    private ResultSet execQueryPrepareStatement(
    		String strTableName,
    		List<Field> lFieldsRS,
    		List<Field> lFieldsWhere,
    		String operator,
    		List<Field> lFieldOrderBy,
    		String direction,
    		boolean lockForUpdate ) throws SQLException, ESException {
    	StringBuffer sql;
    	Field field;
    	
    	JDBCDriverInfo di = getJDBCDriverInfo();
    	
    	sql = new StringBuffer("select ");
    	
    	if (lFieldsRS != null) {
    		for (int i = 0; i < lFieldsRS.size(); i++) {
    			if (i > 0) {
    				sql.append(", ");
    			}
    			sql.append(( lFieldsRS.get(i)).getName());
    		}
    	}
    	else {
    		sql.append("*");
    	}
    	
    	sql.append(" from ").append(strTableName);
    	if (lockForUpdate && di.isSqlServer()) {
    		sql.append( " with (ROWLOCK XLOCK HOLDLOCK)" );
    	}
    	
    	if (lFieldsWhere.size() > 0) {
    		sql.append(" where");
    	}
    	
    	List<Field> lTmpfields = new ArrayList<Field>();
    	
    	for (int i = 0; i < lFieldsWhere.size(); i++) {
    		field = lFieldsWhere.get(i);
    		
    		if (i > 0) {
    			sql.append(" ").append(operator);
    		}
    		
    		if (field.getValue() == null) {
    			sql.append( ' ' );
    			sql.append( field.getName() );
    			sql.append( ' ' );
    			if (field.getCmpOperator() == CMPOP_EQUAL) {
    				sql.append( "is null" );
    			}
    			else {
    				sql.append( "is not null" );
    			}
    		}
    		else {
    			sql.append( ' ' );
    			sql.append( field.getName() );
    			sql.append( ' ' );
    			sql.append( field.getCmpOperator() );
    			sql.append( ' ' );
    			sql.append( '?' );
    			lTmpfields.add( field );
    		}
    	}
    	
    	// Only not null fields
    	lFieldsWhere.clear();
    	lFieldsWhere.addAll( lTmpfields );
    	
    	if (lFieldOrderBy != null) {
    		sql.append(" order by ");
    		for (int i = 0; i < lFieldOrderBy.size(); i++) {
    			if (i > 0) {
    				sql.append(", ");
    			}
    			sql.append(lFieldOrderBy.get(i).getName());
    			sql.append(" ").append(direction);
    		}
    	}
    	
    	if (lockForUpdate && (!di.isHSQLDB() && !di.isSqlServer())) {
    		sql.append( " for update" );
    	}
    	
    	return execQueryPrepareStatement(strTableName, sql.toString(), lFieldsWhere);
    }
    // This method is private because the parameter "lock_for_update" should not be
    //  used by client with value "true", but only by the API methods
    //  selectForUpdatePrepareStatement() or selectForUpdateOrInsertPrepareStatement(),
    //  because somme database like MySQL could not work with "true".
    private ResultSet execQueryPrepareStatement(
                                               String strTableName,
                                               Vector<Field> vFieldsRS,
                                               Vector<Field> vFieldsWhere,
                                               String operator,
                                               Vector<Field> vFieldOrderBy,
                                               String direction,
                                               boolean lockForUpdate ) throws SQLException, ESException {
        StringBuffer sql;
        Field field;

        JDBCDriverInfo di = getJDBCDriverInfo();

        sql = new StringBuffer("select ");

        if (vFieldsRS != null && vFieldsRS.size() > 0) {
            for (int i = 0; i < vFieldsRS.size(); i++) {
                if (i > 0) {
                    sql.append(", ");
                }
                sql.append(( vFieldsRS.get(i)).getName());
            }
        }
        else {
            sql.append("*");
        }

        sql.append(" from ").append(strTableName);
        if (lockForUpdate && di.isSqlServer()) {
            sql.append( " with (ROWLOCK XLOCK HOLDLOCK)" );
        }

        if (vFieldsWhere.size() > 0) {
            sql.append(" where");
        }

        Vector<Field> tmpfields = new Vector<Field>();

        for (int i = 0; i < vFieldsWhere.size(); i++) {
            field = vFieldsWhere.get(i);

            if (i > 0) {
                sql.append(" ").append(operator);
            }

            if (field.getValue() == null) {
                sql.append( ' ' );
                sql.append( field.getName() );
                sql.append( ' ' );
                if (field.getCmpOperator() == CMPOP_EQUAL) {
                    sql.append( "is null" );
                }
                else {
                    sql.append( "is not null" );
                }
            }
            else {
                sql.append( ' ' );
                sql.append( field.getName() );
                sql.append( ' ' );
                sql.append( field.getCmpOperator() );
                sql.append( ' ' );
                sql.append( '?' );
                tmpfields.add( field );
            }
        }

        // Only not null fields
        vFieldsWhere.clear();
        vFieldsWhere.addAll( tmpfields );

        if (vFieldOrderBy != null) {
            sql.append(" order by ");
            for (int i = 0; i < vFieldOrderBy.size(); i++) {
                if (i > 0) {
                    sql.append(", ");
                }
                sql.append(vFieldOrderBy.get(i).getName());
                sql.append(" ").append(direction);
            }
        }

        if (lockForUpdate && (!di.isHSQLDB() && !di.isSqlServer())) {
            sql.append( " for update" );
        }

        return execQueryPrepareStatement(strTableName, sql.toString(), vFieldsWhere);
    }

    public int execUpdatePrepareStatement( String strTableName, String sql, List<Field> vFields ) throws SQLException, ESException {
        return execUpdatePrepareStatement( strTableName, sql, new Vector<Field>(vFields));
    }

    public int execUpdatePrepareStatement( String strTableName, String sql, Vector<Field> vFields ) throws SQLException, ESException {
        return execUpdatePrepareStatement( strTableName, sql, vFields, null );
    }

    public int execUpdatePrepareStatement (String strTableName, String sql, List<Field> vFields, List<Field> wherefields ) throws SQLException, ESException {
        return execUpdatePrepareStatement (strTableName, sql, new Vector<Field>(vFields), new Vector<Field>(wherefields));
    }

    public int execUpdatePrepareStatement( String strTableName, String sql, Vector<Field> vFields, Vector<Field> wherefields ) throws SQLException, ESException {
        PreparedStatement pstmt = null;
        int result = 0;

        try {
            if (clsStaticData.log4jDebugLevel <= Priority.DEBUG_INT) {
                // pour les test JUnit on affiche pas la trace ==> 'error'
                if (clsStaticData.getJUnitSafe().booleanValue()) {
                    clsStaticData.tra.debug("PrepareStatement : [" + sql + "]     fields: " + vFields + " wherefields: " + wherefields);
                }
            }

            // Get a Connection & PreparedStatement
            Connection cnxDelegate;

            cnxDelegate = getDBConnection();
            pstmt = cnxDelegate.prepareStatement(sql);

            // Set each '?' with values
            if (wherefields != null) {
                Vector<Field> allField = new Vector<Field>();
                if (vFields != null) { // vFields is null when statement is a DELETE
                    allField.addAll(vFields);
                }
                allField.addAll(wherefields);
                substituteValues(pstmt, strTableName, allField);
            }
            else if (vFields != null) {
                substituteValues(pstmt, strTableName, vFields);
            }

            // Execute the request
            result = pstmt.executeUpdate();
        }
        catch (SQLException e) {
            String errMsg = "Exception DButil.execPrepareStatement '" + sql + " : " + vFields;
            if (bTraceErrors) {
                clsStaticData.tra.error(errMsg + e.getMessage(), e);
            }
            throw e;
        }
        finally {

            DBUtil.closePrepareStatement(pstmt);
        }
        return result;
    }

    public int execDeleteKeysInPrepareStatement( TableDesc tdesc, Vector<String>vukFieldsValues) throws SQLException, ESException {
        PreparedStatement pstmt = null;
        int result = 0;
        String strTableName = tdesc.getDBTable();
        String ukfield = tdesc.getUKField();
        boolean isNumeric = tdesc.isNumeric(ukfield);
        
        
        String sql = "delete from "+ strTableName + " where "+ ukfield + " =  ?";

        try {
            clsStaticData.tra.debug("execDeletePrepareStatement : [" + sql + "]     #" + vukFieldsValues.size() + " records");
            JDBCDriverInfo jdbcDriverInfo = getJDBCDriverInfo();

            // Get a Connection & PreparedStatement
            Connection cnxDelegate;

            cnxDelegate = getDBConnection();
            pstmt = cnxDelegate.prepareStatement(sql);

            for(int j = 0; j < vukFieldsValues.size(); j++) {
                String value = vukFieldsValues.get(j);
                if (isNumeric) {
                    Record.stmtSetData(cnxDelegate, jdbcDriverInfo, pstmt, 1, Integer.valueOf(value), java.sql.Types.INTEGER, null);
                }
                else {
                    if (value.startsWith("'")) {
                        value = value.substring(1);
                    }
                    if (value.endsWith("'")) {
                        value = value.substring(0, value.length() - 1);
                    }
                    Record.stmtSetData(cnxDelegate, jdbcDriverInfo, pstmt, 1, value, java.sql.Types.VARCHAR, null);
                }
                // Execute the request
                result = pstmt.executeUpdate();
            }
        }
        catch (SQLException e) {
            String errMsg = "Exception DButil.execDeletePrepareStatement : [" + sql + "]     #" + vukFieldsValues.size() + " records";
            if (bTraceErrors) {
                clsStaticData.tra.error(errMsg + e.getMessage(), e);
            }
            throw e;
        }
        finally {

            DBUtil.closePrepareStatement(pstmt);
        }
        return result;
    }

    public int execUpdatePrepareStatement(String strTableName, Vector<Field> vFields, String strWhere) throws SQLException, ESException {
        return execPrepareStatement("UPDATE", strTableName, vFields, null, strWhere);
    }

    public int execUpdatePrepareStatement(String strTableName, List<Field> vFields, List<Field> wherefields) throws SQLException, ESException {
        return execUpdatePrepareStatement (strTableName, new Vector<Field>(vFields), new Vector<Field>(wherefields));
    }

    public int execUpdatePrepareStatement(String strTableName, Vector<Field> vFields, Vector<Field> wherefields) throws SQLException, ESException {
        return execPrepareStatement("UPDATE", strTableName, vFields, wherefields, null);
    }

    public int execUpdateIncPrepareStatement(String strTableName, Vector<Field> vFields, Vector<Field> wherefields) throws SQLException, ESException {
        return execPrepareStatement("UPDATEINC", strTableName, vFields, wherefields, null);
    }

    /**
     * Executes a data manipulation instruction (insert, update or delete)
     *
     * @param strSql
     *            The SQL command string
     * @return SQL result
     * @throws SQLException
     * @throws ESException
     * @exception Exception
     *                Description of the Exception
     */

    public int executeUpdate(String strSql) throws SQLException, ESException, Exception {
        int result;

        result = execModify(strSql);
        clsStaticData.tra.debug(result + " : " + strSql);

        return result;
        /*
        assert_open();
        Statement stmt;

        stmt = null;
        try {
            stmt = cnx.createStatement();
            stmt.executeUpdate(strSql);
        }
        catch (SQLException e) {
            throw e;
        }
        finally {
            if (stmt != null) {
                stmt.close();
                stmt = null;
            }
        }
         */
    }

    public boolean existDBTable(String strDBTableName) throws SQLException {
        return existDBTable(null, strDBTableName);
    }

    public boolean existDBTableIntoSchema( String strDBTableName ) throws Exception {
        return existDBTable(  getDBShema(), strDBTableName );
    }

    public boolean existDBTable(String strSchema, String strDBTableName) throws SQLException {
        Vector<String> vTables;

        vTables = getDBTableList(strSchema);

        // With MySql DB, tablename create in uppercase may be store in lower
        return vTables.contains(strDBTableName) || vTables.contains(strDBTableName.toUpperCase()) || vTables.contains(strDBTableName.toLowerCase());
    }

    @Override
    protected void finalize() throws Throwable {
        try {
            if (!bClosed) {
                clsStaticData.tra.warn("Missing DBUtil.close() : " + DBConnectionManager.getInstance().getCallStack(cnx));
                close();
            }
        }
        finally {
            super.finalize();
        }
    }

    /**
     * Returns the <b>boolean</b> object
     *
     * @return The <b>boolean</b> object
     * @throws SQLException
     */
    public boolean getAutoCommit() throws SQLException {
        return cnx.getAutoCommit();
    }

    /**
     * Retrieves a description of table columns available in the specified catalog.
     * Common getColumns
     *
     * @param md
     *            DatabaseMetaData of connection
     * @param sCatalog
     *            a catalog name; must match the catalog name as it is stored in the database; ""
     *            retrieves those without a catalog; null means that the catalog name should not be
     *            used to narrow the search
     * @param sSchemaPattern
     *            a schema name pattern; must match the schema name as it is stored in the database;
     *            "" retrieves those without a schema; null means that the schema name should not be
     *            used to narrow the search
     * @param sTableNamePattern
     *            a table name pattern; must match the table name as it is stored in the database
     * @param sColumnNamePattern
     *            a column name pattern; must match the column name as it is stored in the database
     * @return ResultSet - each row is a column description
     * @throws SQLException
     */
    public ResultSet getColumns(
                                DatabaseMetaData md,
                                String sCatalog,
                                String sSchemaPattern,
                                String sTableNamePattern,
                                String sColumnNamePattern) throws SQLException {
        ResultSet rsReturn;
        if (sSchemaPattern != null && sSchemaPattern.length() == 0) {
            // If an empty schema is passed to getColumns(), the resultset
            //  returned is empty (with SQLServer)
            sSchemaPattern = null;
        }
        if (getJDBCDriverInfo().isPostgreSql()) {
            rsReturn = md.getColumns(sCatalog,
                                     sSchemaPattern,
                                     sTableNamePattern.toLowerCase(),
                                     sColumnNamePattern);
        }
        else {
            rsReturn = md.getColumns(sCatalog,
                                     sSchemaPattern,
                                     sTableNamePattern,
                                     sColumnNamePattern);
        }
        return rsReturn;
    }

    /**
     * Return the simplified column type (Numeric, Date/Time or String)
     *
     * @param strSqlDataType
     *            not used
     * @param intDType
     *            The sql data type of a column
     * @return The simplified type string
     * @throws Exception
     */
    public String getColumnType(String strSqlDataType, int intDType) throws Exception {
        // Pour eviter le warning
        if (strSqlDataType != null) {
        }
        String strTmp = null;
        String strType = "String";
        if (strTmp == null || strTmp.equals("0")) {
            switch (intDType) {
                case Types.BIGINT:
                case Types.DECIMAL:
                case Types.DOUBLE:
                case Types.FLOAT:
                case Types.INTEGER:
                case Types.NUMERIC:
                case Types.REAL:
                case Types.SMALLINT:
                case Types.TINYINT:
                    strType = "Numeric";
                    break;
                case Types.DATE:
                    strType = "Date";
                    break;
                case Types.TIME:
                    strType = "Time";
                    break;
                case Types.TIMESTAMP:
                    strType = "Date/Time";
                    break;
                case Types.BIT:
                    strType = "Boolean";
                    break;
                case Types.BOOLEAN:
                    strType = "Boolean";
                    break;
                default:
                    strType = "String";
            }
        }
        return strType;
    }

    /**
     * Get the list of column types as Integers. They are java types as
     * java.sql.Types.
     * The column names (keys of Hashtable) are made uppercase to make the case
     * database independent
     *
     * @param strDBTable
     *            Table name
     * @return Hashtable containing the column names associated to java.sql.Types
     * @throws SQLException
     * @throws ESException
     */
    public ColumnTypes getColumnTypes(String strDBTable) throws SQLException, ESException {
        ResultSet rs = null;
        ColumnTypes columntypes;

        try {
            rs = getColumns(cnx.getMetaData(), null, getDBShema(), strDBTable, "%");
            columntypes = new ColumnTypes();

            while (rs != null && rs.next()) {
                String strColumnName;
                String strColumnType;

                strColumnName = rs.getString("COLUMN_NAME");
                strColumnType = rs.getString("DATA_TYPE");
                columntypes.put(strColumnName, new Integer(strColumnType));
            }
        }
        finally {
            DBUtil.closeRS(rs);
        }
        return columntypes;
    }


    public String normalizeTableName( String name ) {

        int namelen = name.length();
        int maxlen = getDBMaxTableNameLength();
        if (namelen > maxlen) {
            name = name.substring( 0, maxlen );
        }

        return name;
    }

    public String normalizeColumnName( String name ) {

        int namelen = name.length();
        int maxlen = getDBMaxColumnNameLength();
        if (namelen > maxlen) {
            name = name.substring( 0, maxlen );
        }

        return name;
    }

    public int getDBMaxTableNameLength() {

        if (dBMaxTableNameLength == -1) {

            int maxlen = CoreService.getInstance().getParamIntValue( "DBMaxTableNameLength", 18 );
            try {
                DatabaseMetaData md = this.getConnection().getMetaData();
                if (md != null) {
                    int dbMaxlen = md.getMaxTableNameLength();
                    if (dbMaxlen > 0 && maxlen > dbMaxlen) {
                        maxlen = dbMaxlen;
                        clsStaticData.tra.warn( "DBMaxTableNameLength is greater than SGBDR limit. DBMaxTableNameLength = " + dbMaxlen );
                    }
                }
            }
            catch (SQLException e) {
                clsStaticData.tra.error( e.getMessage(), e );
            }
            dBMaxTableNameLength = maxlen;
        }

        return dBMaxTableNameLength;
    }

    public int getDBMaxColumnNameLength() {

        if (dbMaxColumnNameLength == -1) {

            int maxlen = CoreService.getInstance().getParamIntValue( "DBMaxColumnNameLength", 18 );
            try {
                DatabaseMetaData md = this.getConnection().getMetaData();
                if (md != null) {
                    int dbMaxlen = md.getMaxColumnNameLength();
                    if (dbMaxlen > 0 && maxlen > dbMaxlen) {
                        maxlen = dbMaxlen;
                        clsStaticData.tra.warn( "DBMaxColumnNameLength is greater than SGBDR limit. DBMaxColumnNameLength = " + dbMaxlen );
                    }
                }
            }
            catch (SQLException e) {
                clsStaticData.tra.error( e.getMessage(), e );
            }
            dbMaxColumnNameLength = maxlen;
        }

        return dbMaxColumnNameLength;
    }


    /**
     * Returns the <b>Connection</b> object
     *
     * @return The <b>Connection</b> object
     * @throws SQLException
     */
    public Connection getConnection() throws SQLException {
        if (cnx == null) {
            connect();
        }
        return cnx;
    }

    public long getCounterValue(String strTableName) throws Exception {
        return getCounterValue(strDBName, strTableName);
    }

    /**
     * Get the counter value of a given Database, Table and Counter name if the
     * counter does not exist, it is created with the value [1] otherwise, this
     * function increments the counter and returns it
     *
     *@param strDBNameInit
     *            The database URL
     *@param strTableName
     *            The table name
     *@return The counter value
     *@exception Exception
     *                Description of the Exception
     */
    public synchronized long getCounterValue(String strDBNameInit, String strTableName) throws Exception {
        Record record = new Record(strDBNameInit, strTableName);
        return record.incrementUKFieldCounter();
    }

    public synchronized long getCounterValue(String strDBNameInit, String strTableName, String counterName) throws Exception {
        Record record = new Record(strDBNameInit, strTableName);
        return record.incrementUKFieldCounterName(counterName);
    }

    public Connection getDBConnection() throws ESException {
        Connection cnxDelegate = null;

        try {
            if (getJDBCDriverInfo().isOracle()) {
                cnxDelegate = getDelegateConnection();
            }

            if (cnxDelegate == null) {
                cnxDelegate = getConnection();
            }
        }
        catch (Exception e) {
            throw new ESException("Bad connection", null);
        }

        return cnxDelegate;
    }

    /**
     * This function returns the database name
     *@return Database name (URL)
     */
    public String getDBName() {
        return strDBName;
    }

    /**
     * @return The DBConnectionManager used to obtain this connection
     */
    public DBConnectionManager getDBConnectionManager() {
        return connMgr;
    }

    /**
     * Get the Schema name associated with this database instance
     * @return Name of the shema or null if not found
     * @throws ESException
     */
    public String getDBShema() throws ESException {
        return connMgr.getSchema(getDBName());
    }

    public Vector<String> getDBTableList() throws SQLException {
        return getDBTableList(null);
    }

    public Vector<String> getDBTableListFromSchema() throws Exception {
        return getDBTableList( getDBShema() );
    }

    private Vector<String> getDBTableList( String strSchema ) throws SQLException {
        DatabaseMetaData dataBaseMetaData;
        String[] tblType = { "TABLE", "VIEW" };
        ResultSet rs = null;
        Vector<String> vTables;

        try {
            // La table peut ne pas contenir pas de shema : cas d'une base access
            if (strSchema != null && strSchema.length() == 0) {
                strSchema = null;
            }
            dataBaseMetaData = getMetaData();
            rs = dataBaseMetaData.getTables(null, strSchema, "%", tblType);
            vTables = new Vector<String>();
            while (rs.next()) {
                String strDBTableName;

                strDBTableName = rs.getString("TABLE_NAME");
                vTables.add(strDBTableName);
            }
        }
        finally {
            DBUtil.closeRS(rs);
        }
        return vTables;
    }

    public Connection getDelegateConnection() {

        Connection result;

        // Not all connections can be casted as DelegatingConnection, for example:
        // weblogic.jdbc.wrapper.PoolConnection_oracle_jdbc_driver_T4CConnection
        try {
            result = ((DelegatingConnection) cnx).getInnermostDelegate();
        }
        catch (Exception e) {
            result = null;
        }

        return result;
    }

    /**
     * Returns an String representing the displays of keys.
     * This function get the min description first field as reference
     *
     * @param tableName
     * @param keys
     *            The keys list
     *            (ex: 10, 20, 50, ...)
     * @return The keys display
     * @throws Exception
     */
    public String getDisplay(String tableName, String keys) throws Exception {
        String sRet = "";
        if (!keys.equals("")) {
            String dbName = this.strDBName;
            TableDesc tdesc = new TableDesc(dbName, tableName);
            String strFields = tdesc.getIdentFields();
            String ukField = tdesc.getUKField();
            String sqlRequest;
            Vector<DBUtil.Field> vFields = new Vector<DBUtil.Field>();
            if (strFields.toUpperCase().indexOf(ukField.toUpperCase()) == -1) {
                sqlRequest = "Select " + ukField + ", " + strFields + " from " + tableName + " Where ";
            }
            else {
                sqlRequest = "Select " + strFields + " from " + tableName + " Where ";
            }
            String key[] = keys.split(",");
            for (int i = 0; i < key.length; i++) {
                if (i > 0) {
                    sqlRequest += " or ";
                }
                vFields.add(new DBUtil.Field(ukField, key[i]));
                sqlRequest += ukField + " = ? ";
            }
            sqlRequest += " order by " + ukField;
            ResultSet rs = null;
            try {
                rs = execQueryPrepareStatement(tableName, sqlRequest, vFields);
                if (rs != null) {
                    while (rs.next()) {
                        String display = null;
                        if (rs.getMetaData().getColumnCount() > 1) {
                            display = rs.getString(2);
                        }
                        if (sRet.trim().length() > 0) {
                            sRet += ", ";
                        }
                        if (display == null) {
                            display = rs.getString(1);
                        }
                        sRet += display;
                    }
                }
            }
            finally {
                closeRS(rs);
            }
        }
        return sRet;
    }

    public String getDriverClassName() {
        String strDriverClassName;

        connMgr = DBConnectionManager.getInstance();
        strDriverClassName = connMgr.getDriverClassName(strDBName);

        return strDriverClassName;
    }

    private DBUtil.Field getField(ResultSet rs, ResultSetMetaData rsmd, int i) throws Exception, SQLException {

        DBUtil.Field field = null;
        Object value = getFieldObject(rs, rsmd, i);

        field = new DBUtil.Field(rsmd.getColumnName(i), value);

        if (rsmd.getColumnType(i) == Types.BIT) {
            field.setJavaType(Types.BOOLEAN);
        }
        else {
            field.setJavaType(rsmd.getColumnType(i));
        }

        return field;
    }

    public DBUtil.Field[] getFieldList(String dbname, String tablename) throws Exception {
        TableDesc tdesc = new TableDesc(dbname, tablename);

        return getFieldList(tdesc);
    }

    public DBUtil.Field[] getFieldList(String dbname, String tablename, String code) throws Exception {
        Vector<Field> fields = getFieldListVector(dbname, tablename, code);
        return fields.toArray(new Field[fields.size()]);
    }

    private DBUtil.Field[] getFieldList(TableDesc tdesc) throws Exception, SQLException {
        Vector<Field> fields = new Vector<Field>();

        DBUtil dbUtil = null;
        ResultSet rs = null;

        try {
            dbUtil = new DBUtil(tdesc.getDBName());

            if ((rs = dbUtil.getColumns(dbUtil.getMetaData(), null, dbUtil.getDBShema(), tdesc.getDBTable(), null)) != null) {
                while (rs.next()) {
                    DBUtil.Field field = new DBUtil.Field(rs.getString("COLUMN_NAME"), null);
                    field.setJavaType(rs.getInt("DATA_TYPE"));
                    fields.add(field);
                }
            }
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(dbUtil);
        }
        return fields.toArray(new DBUtil.Field[fields.size()]);
    }

    public Vector<Field> getFieldListVector(String dbname, String tablename, String code) throws Exception {
        Vector<Field> fieldList = new Vector<Field>();
        String sColumnsName = "";

        TableDesc tdesc = new TableDesc(dbname, tablename);
        DBUtil.Field[] columns = getFieldList(tdesc);

        for (int i = 0; i < columns.length; i++) {
            if (sColumnsName.length() > 0) {
                sColumnsName += ",";
            }
            sColumnsName += columns[i].getName();
        }

        String statement = "SELECT " + sColumnsName
        + " FROM " + tdesc.getDBTable()
        + " WHERE " + tdesc.getUKField() + " = ?";

        Vector<Field> fields = new Vector<Field>();
        fields.add(new DBUtil.Field(tdesc.getUKField(), code));

        ResultSet rs = null;

        try {
            rs= execQueryPrepareStatement(tdesc.getTableName(), statement, fields);

            while (rs.next()) {
                ResultSetMetaData rsmd = rs.getMetaData();
                for (int i = 1; i <= rsmd.getColumnCount(); i++) {
                    DBUtil.Field field = getField(rs, rsmd, i);

                    fieldList.add(field);
                }
            }
        }
        finally {
            DBUtil.closeRS(rs);
        }
        return fieldList;
    }

    public Object getFieldObject(ResultSet rs, ResultSetMetaData rsmd, int i) throws Exception, SQLException {
        Object value = null;
        
        int columntype = rsmd.getColumnType(i);
        
        // Colonne de type XMLTYPE Oraclev9 (1111)
        if (columntype == Types.SQLXML || columntype == 2007   ) { //back compatibility for old oracle drivers version
            value = rs.getObject(i);
        }
        else {
            if (columntype == Types.CLOB) {
                value = rs.getClob(i);
            }
            else if (columntype == Types.TIMESTAMP) {
                value = rs.getTimestamp(i);
            }
            else if (columntype == Types.TIME) {
                value = rs.getTime(i);
            }
            else if (columntype == Types.DATE) {
                value = rs.getDate(i);
            }
            else if (columntype == Types.BOOLEAN || (getJDBCDriverInfo().isPostgreSql() && columntype == Types.BIT) ) {
                value = rs.getBoolean(i);
            }
            else {
                try {
                    value = rs.getString(i);
                }
                catch (SQLException e) {
                    value = "";
                }
            }
        }
        
        return value;
    }

    public String getFieldValue(ResultSet rs, int colNumber) throws Exception, SQLException {
        String strValue;

        strValue = getFieldValue(rs, rs.getMetaData(), colNumber, null);

        return strValue;
    }

    public String getFieldValue(ResultSet rs, ResultSetMetaData rsmd, int i, TableDesc tdesc)  throws Exception, SQLException {
        String strValue = "";

        String strFName = rsmd.getColumnName(i).toUpperCase();
        SimpleDateFormat dfIDF = clsStaticData.dfIDF;
        SimpleDateFormat dfVDF = clsStaticData.dfVDF;
        boolean bFormat = false;
        if (tdesc != null) {
            String strIDF = tdesc.getControlItem(strFName, "InternalFormat", "");
            String strVDF = tdesc.getControlItem(strFName, "VisibleFormat", "");
            if (!strIDF.equals("")) {
                dfIDF = new SimpleDateFormat(strIDF);
                bFormat = true;
            }
            if (!strVDF.equals("")) {
                dfVDF = new SimpleDateFormat(strVDF);
                bFormat = true;
            }
        }
        try {
            strValue = getFieldValue(rs, rsmd, i, tdesc, dfVDF, dfIDF, bFormat);
        }
        catch (Exception e) {
            if (tdesc != null) {
                clsStaticData.tra.debug("Table : " + tdesc.getDBTable());
            }
            clsStaticData.tra.warn("Exception in reading a field value (" + rsmd.getColumnName(i) + ") \n" + e.getMessage());
        }
        return strValue;
    }

    /**
     * Returns a string containing a given field value.
     * If the value is null, it returns an empty string.<br/>
     * For the <b>Date</b> field type, the value is transformed from the inner
     * to the visible field format
     *
     * @param rs
     *            A ResultSet object
     * @param rsmd
     *            A ResultSetMetaData object of the rs
     * @param i
     *            The field number
     * @param tdesc
     *            A clsTableDesc object containing the table description
     * @param dfVDF
     * @param dfIDF
     * @param bFormat
     * @return A string containing the field value
     * @exception Exception
     *                Description of the Exception
     * @exception SQLException
     *                Description of the Exception
     */
    public String getFieldValue(
                                ResultSet rs,
                                ResultSetMetaData rsmd,
                                int i,
                                TableDesc tdesc,
                                SimpleDateFormat dfVDF,
                                SimpleDateFormat dfIDF,
                                boolean bFormat) throws Exception, SQLException {
        boolean bDone = false;
        DBUtil.Field field = getField(rs, rsmd, i);
        String strValue = getFieldValue(field, dfVDF);

        if (tdesc != null && (!sd.sameDateFormat() || bFormat) && blnIntDate == false && (!bDone)) {
            String strFName = field.getName().toUpperCase();
            if (!strValue.equals("") && tdesc.isDate(strFName)) {
                int intType = field.getJavaType();
                java.util.Date date = null;
                try {
                	if(strValue.contains("-"))
                	{
                		strValue = strValue.replace("-", "/");
                	}
                	
                    if (intType == Types.DATE || intType == Types.TIME || intType == Types.TIMESTAMP) {
                        date = dfVDF.parse(strValue);
                    }
                    else {
                        date = dfIDF.parse(strValue);
                    }
                }
                catch (Exception e) {
                    clsStaticData.tra.error( e.getMessage(), e );
                }
                if (date != null) {
                    strValue = dfVDF.format(date);
                }
            }
        }
        return strValue;

    }

    /**
     * Returns a string containing a given field value
     *
     *@param rs
     *            A ResultSet object
     *@param strFieldName
     *            A field name
     *@return A string containing the field value
     *@exception Exception
     *                Description of the Exception
     *@exception SQLException
     *                Description of the Exception
     */
    public String getFieldValue(ResultSet rs, String strFieldName) throws Exception, SQLException {
        String strValue;
        int iColNumber;

        iColNumber = rs.findColumn(strFieldName);
        strValue = getFieldValue(rs, rs.getMetaData(), iColNumber, null);

        return strValue;
    }

    /**
    * This function reads the <b>Login</b> and <b>PassWord</b> values and put
    * them in private fields.<br/>
    * Return the first field value in string format
    * @param tableName
    * @param strSql
    * @param vFieldsWhere
    * @return A String containing the first field value
    * @exception Exception
    *                Description of the Exception
    */
    public String getFirstString(String tableName, String strSql, List<DBUtil.Field> vFieldsWhere) throws Exception {
        String strRet = "";
        ResultSet rs = null;
        try {
            rs = execQueryPrepareStatement(tableName, strSql, vFieldsWhere);
            if (rs.next()) {
                strRet = rs.getString(1);
            }
        }
        catch (SQLException e) {
            String errMsg = "Exception DButil.getFirstString ";
            clsStaticData.tra.error(errMsg + ": " + e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rs);
        }
        return strRet;
    }

    /**
     * Prepares a ResultSet object used to insert a new record.
     * The expected strSQL command is a select
     *
     * @param strSQL
     *            The SQL command string
     * @return A ResultSet object read to insert a new record
     * @exception Exception
     *                Description of the Exception
     */
    public ResultSet getInsertRow(String strSQL) throws Exception {
        ResultSet rs = null;
        try {
            Statement stmt = cnx.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE,
                                                 ResultSet.CONCUR_UPDATABLE);
            stmt.setFetchSize(1);
            rs = stmt.executeQuery(strSQL);
            rs.moveToInsertRow();
            return rs;
        }
        catch (SQLException e) {
            System.out.println(e.toString() + "\n" + strDBName + "\n" + strSQL);
            return null;
        }
    }

    public JDBCDriverInfo getJDBCDriverInfo() {

        if (jdbcDriverInfo == null) {

            String strDriverClassName = getDriverClassName();
            jdbcDriverInfo = new JDBCDriverInfo( strDriverClassName );
        }

        return jdbcDriverInfo;
    }

    /**
     * Returns an Array containing all link values.
     * If the value is null, it returns an empty array
     *
     * @param rs
     *            A ResultSet object
     * @param fieldName
     *            A field name
     * @param tdesc
     *            A clsTableDesc object containing the table
     * @return An array containing all link values
     * @throws SQLException
     * @throws Exception
     */
    public List<String> getLinkValues(ResultSet rs, String fieldName, TableDesc tdesc) throws SQLException, Exception {
        ArrayList<String> aRet = new ArrayList<String>();
        String fieldValue = getFieldValue(rs, fieldName);
        String separator = tdesc.getSeparator(fieldName);
        if (!separator.equals("")) {
            StringTokenizer fieldValues = new StringTokenizer(fieldValue, separator);
            while (fieldValues.hasMoreTokens()) {
                aRet.add(fieldValues.nextToken());
            }
        }
        else {
            aRet.add(fieldValue);
        }
        return aRet;
    }

    public DatabaseMetaData getMetaData() {
        DatabaseMetaData dataBaseMetaData;

        try {
            dataBaseMetaData = cnx.getMetaData();
        }
        catch (SQLException e) {
            clsStaticData.tra.error( e.getMessage(), e );
            dataBaseMetaData = null;
        }
        return dataBaseMetaData;
    }

    /**
     * This function returns a ResultSet object containing one record of the
     * <b>CSPARAMS</b> table
     *
     *@param strUserCode
     *            The user code field value
     *@param strParamCode
     *            The ParamCode field value
     *@param strParamSeq
     *            The ParamSeq field value
     *@return ResultSet object
     *@exception Exception
     *                Description of the Exception
     *@exception SQLException
     *                Description of the Exception
     */
    public ResultSet getParamsRS(String strUserCode, String strParamCode, String strParamSeq)
    throws Exception,
    SQLException {
        String strSQL = "Select * From CSPARAMS Where UserCode = '" + strUserCode + "' and ParamCode = '" + strParamCode + "' and ParamSeq = '" + strParamSeq + "'";
        Statement stmParams = null;
        stmParams = cnx.createStatement(ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY);
        ResultSet rsParams = stmParams.executeQuery(strSQL);
        return rsParams;
    }

    /**
     * This function returns the content of the CSPARAMS [Content] field
     *
     *@param strUserCode
     *            The user code field value
     *@param strParamCode
     *            The ParamCode field value
     *@param strParamSeq
     *            The ParamSeq field value
     *@return The "Content" field value
     *@exception Exception
     *                Description of the Exception
     *@exception SQLException
     *                Description of the Exception
     */
    public String getParamText(String strUserCode, String strParamCode, String strParamSeq)
    throws Exception,
    SQLException {
        String strSQL = "Select * From CSPARAMS Where UserCode = '" + strUserCode + "' and ParamCode = '" + strParamCode + "' and ParamSeq = '" + strParamSeq + "'";
        Statement stmParams = null;
        ResultSet rsParams =  null;
        String strContent = "";
        try {
            stmParams = cnx.createStatement(ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY);
            rsParams = stmParams.executeQuery(strSQL);
            if (rsParams.next()) {
                strContent = rsParams.getString("Content");
            }
        }
        finally {
            closeRS(rsParams);
        }
        return strContent;
    }

    private String getTableCacheKey(String schema, String tablename) {
        if (schema != null && schema.length() == 0) {
            schema = null;
        }
        String dbmid = Integer.toHexString( connMgr.hashCode() );
        return "doesTableExist()_" + dbmid + "." + getDBName() + "." + schema + "." + tablename;
    }

    /**
     * Prepares the full table description in a XML string
     *
     * @param strTableName
     *            The table name
     * @param schema
     * @param addESType Add ES SQL data type mapping to the table description
     * @return XML string containing the full description
     * @exception Exception
     *                Description of the Exception
     * @exception SQLException
     *                Description of the Exception
     */
    public String getTableFields(String strTableName, String schema , boolean addESType) throws Exception, SQLException {
        
        String strSchema = (schema != null && schema.equals("")) ? null : schema;
        String tablename = (getJDBCDriverInfo().isPostgreSql()) ? strTableName.toLowerCase() : strTableName;
        
        DatabaseMetaData md = cnx.getMetaData();
        ResultSet rs = null;
        Hashtable<String, String> htPrim = new Hashtable<String, String>();
        try {
            rs = md.getImportedKeys(null, null, tablename);
            while (rs != null && rs.next()) {
                String strFName = rs.getString("FKCOLUMN_NAME");
                String strPKTable = rs.getString("PKTABLE_NAME");
                String strPKName = rs.getString("PKCOLUMN_NAME");
                htPrim.put(strFName, strPKTable + ";" + strPKName);
            }
        }
        catch (Exception e) {
            clsStaticData.tra.warn(e.getMessage());
        }
        finally {
            DBUtil.closeRS(rs);
        }

        // Recup�ration du nom du champ de type PRIMARY KEY
        String pkfName = null;
        ResultSet rsPK = null;
        try {
            rsPK = md.getPrimaryKeys(null, strSchema, tablename);
            if (rsPK.next()) {
                pkfName = rsPK.getString("COLUMN_NAME");
            }
        }
        catch (Exception e) {
            pkfName = "";
        }
        finally {
            DBUtil.closeRS(rsPK);
        }

        ResultSet rsmd = null;

        StringBuffer strBuf;
        try {
            rsmd = getColumns(md, null, strSchema, tablename, "%");

            String sIdentityField = getIdentityField(rsmd.getMetaData());
            String esType  = null;

            strBuf = new StringBuffer(8192);
            boolean blnMin = false;
            strBuf.append(clsStaticData.getDefaultXmlHeader() + "\n");
            strBuf.append("<table AccessDataSource=\"YES\" TableExists=\"YES\" DescToSynchronize=\"NO\" DocsDBName=\"dPortal\">\n");
            int i = 0;
            while (rsmd != null && rsmd.next()) {
                i++;
                String strFName = rsmd.getString("COLUMN_NAME");
                strBuf.append("  <field>\n");
                strBuf.append("    <order>" + i + "</order>\n");
                strBuf.append("    <name>" + strFName + "</name>\n");
                strBuf.append("    <desc>" + strFName + "</desc>\n");
                String strTmp = rsmd.getString("SQL_DATA_TYPE");
                int intDType = rsmd.getInt("DATA_TYPE");
                String strType = getColumnType(strTmp, intDType);
                strBuf.append("    <type>" + strType + "</type>\n");
                int intSize = rsmd.getInt("COLUMN_SIZE");
                if (intSize == 0) {
                    switch (intDType) {
                    case Types.INTEGER:
                        intSize = 9;
                        break;
                    case Types.DATE:
                        intSize = 15;
                        break;
                    default:
                        intSize = 30;
                        break;
                    }
                }
                int intFSize = intSize;

                boolean isLarge = false;
                switch (intDType) {
                case Types.LONGVARCHAR:
                case Types.LONGVARBINARY:
                    isLarge = true;

                }
                if (!blnMin && !isLarge && intSize < 250 && strType.equals("String")) {
                    blnMin = true;
                    strBuf.append("    <min>1</min>\n");
                }
                else {
                    strBuf.append("    <min></min>\n");
                }

                String strWebComp = "ES_TextBox";
                if (isLarge || intSize > 80) {
                    strWebComp = "ES_TextArea";
                    intSize = 80;
                }

                if (htPrim.containsKey(strFName)) {
                    strWebComp = "ES_TextBox";
                }
                strBuf.append("    <formType>" + strWebComp + "</formType>\n");
                strBuf.append("    <fsize>" + intFSize + "</fsize>\n");
                strBuf.append("    <size>" + intSize + "</size>\n");
                strBuf.append("    <multi>unchecked</multi>\n");
                strBuf.append("    <separ></separ>\n");

                boolean bMandatory = false;
                boolean bInsert = true;
                boolean bUpdate = true;
                if (strFName.equals(sIdentityField)) {
                    bMandatory = false;
                    bInsert = false;
                    bUpdate = false;
                }
                else {
                    if (rsmd.getInt("NULLABLE") == 0 || rsmd.getString("IS_NULLABLE").toUpperCase().equals("NO")) {
                        bMandatory = true;
                        bInsert = true;
                    }
                }

                strBuf.append("    <mandatory>" + (!bMandatory ? "unchecked" : "checked") + "</mandatory>\n");
                strBuf.append("    <insert>" + (!bInsert ? "unchecked" : "checked") + "</insert>\n");
                strBuf.append("    <update>" + (!bUpdate ? "unchecked" : "checked") + "</update>\n");
                strBuf.append("    <search>checked</search>\n");
                strBuf.append("    <show>checked</show>\n");
                String strCtrl = "";
                if (htPrim.containsKey(strFName)) {
                    strCtrl = htPrim.get(strFName).toString();
                    int p = strCtrl.indexOf(";");
                    String strPKTable = strCtrl.substring(0, p);
                    String strSearchField = strFName;

                    TableDesc td;

                    try {
                        td = new TableDesc(strDBName, strPKTable);
                    }
                    catch (ESException e) {
                        // par exemple quand une table d�finit une contrainte sur elle-m�me
                        // et qu'on essaie de r�cuperer la declaration de la table qu'on est en train de d�clarer
                        td = null;
                    }

                    if (td == null || td.getDBName().equals("")) {
                        rs = getColumns(md, null, strSchema, strPKTable, "%");
                        try {
                            while (rs != null && rs.next()) {
                                int intType2 = rs.getInt("SQL_DATA_TYPE");
                                int intDType2 = rs.getInt("DATA_TYPE");
                                String strType2 = getColumnType(intType2 + "", intDType2);
                                int intSize2 = rs.getInt("COLUMN_SIZE");
                                if (intSize2 < 250 && strType2.equals("String")) {
                                    strSearchField = rs.getString("COLUMN_NAME");
                                    break;
                                }
                            } // while
                        }
                        finally {
                            closeRS(rs);
                        }
                    }
                    else {
                        String strMinFields = td.getIdentFields();
                        int p2 = strMinFields.indexOf(",");
                        if (p2 == -1) {
                            if (!strMinFields.equals("")) {
                                strSearchField = strMinFields;
                            }
                        }
                        else {
                            strSearchField = strMinFields.substring(0, p2);
                        }
                    }
                    strCtrl =
                        "link:DBName="
                        + strDBName
                        + ";TableName="
                        + strPKTable
                        + ";ReturnField="
                        + strCtrl.substring(p + 1)
                        + ";SearchField="
                        + strSearchField
                        + ";SrcFields="
                        + strSearchField
                        + ";DestFields="
                        + strFName
                        + "_lbl;StyleKeys=hide;";
                }
                strBuf.append("    <control>" + strCtrl + "</control>\n");

                // R�cup�ration des attributs SQL des champs
                StringBuffer strBufOtherAttributes = new StringBuffer(1024);
                // Position
                strBuf.append("    <sqlOrder>" + rsmd.getInt("ORDINAL_POSITION") + "</sqlOrder>\n");

                // Type du champ
                String strFType = rsmd.getString("TYPE_NAME").toUpperCase();

                if (addESType) {
                    esType = SQLTable.getNameFromJavaType( intDType );
                    strBuf.append("    <EStype>" + esType + "</EStype>\n");
                }
                // Seul le premier �l�ment est conserv�
                int posFirstSpace;
                if ((posFirstSpace = strFType.indexOf(' ')) > 0) {
                    strBuf.append("    <sqlType>" + strFType.substring(0, posFirstSpace) + "</sqlType>\n");
                }
                else if ((posFirstSpace = strFType.indexOf('(')) > 0) {
                    strBuf.append("    <sqlType>" + strFType.substring(0, posFirstSpace) + "</sqlType>\n");
                }
                else {
                    strBuf.append("    <sqlType>" + strFType + "</sqlType>\n");
                }

                strBuf.append("    <javaType>" + intDType + "</javaType>\n");

                // Taille du champ
                strBuf.append("    <sqlSize>" + rsmd.getString("COLUMN_SIZE") + "</sqlSize>\n");

                // Cas des autres attributs
                if ((posFirstSpace = strFType.indexOf(' ')) > 0) {
                    strBufOtherAttributes.append(strFType.substring(posFirstSpace + 1));
                }

                // Primary key
                if (strFName.equals(pkfName)) {
                    strBuf.append("    <sqlPK>checked</sqlPK>\n");
                }
                else {
                    strBuf.append("    <sqlPK>unchecked</sqlPK>\n");
                }

                // Champs acceptant les valeurs nulles oui ou non
                if (rsmd.getInt("NULLABLE") == 0 || rsmd.getString("IS_NULLABLE").toUpperCase().equals("NO")) {
                    strBuf.append("    <sqlNullable>unchecked</sqlNullable>\n");
                }
                else {
                    strBuf.append("    <sqlNullable>checked</sqlNullable>\n");
                }

                strBuf.append("    <sqlAttributes>" + strBufOtherAttributes + "</sqlAttributes>\n");
                // Fin de r�cup�ration des attributs SQL

                strBuf.append("  </field>\n");
            }
            strBuf.append("</table>\n");
        }
        finally  {
            closeRS(rsmd);
        }
        return strBuf.toString();
    }

    /**
     * Get the SQL attributes of fields in a XML string
     *
     *@param dbtable
     *            The real table name
     *@param schema
     *            The schema name
     *@return XML string containing the SQL attributes of fields + ES type
     *@exception Exception
     *                Description of the Exception
     *@exception SQLException
     *                Description of the Exception
     *
     * <XMP>
     * Exemple de chaine XML retourn�e :
     * <?xml version="1.0" encoding="UTF-8"?>
     *   <table>
     *     <DKEY>
     *       <type>Numeric</type>
     *       <name>DKEY</name>
     *       <sqlOrder>1</sqlOrder>
     *       <sqlType>INT</sqlType>
     *       <sqlSize>10</sqlSize>
     *       <sqlPK>checked</sqlPK>
     *       <sqlNullable>unchecked</sqlNullable>
     *       <sqlAttributes>IDENTITY</sqlAttributes>
     *    </DKEY>
     *    <DIFFID>
     *       <type>String</type>
     *       <name>DIFFID</name>
     *       <sqlOrder>2</sqlOrder>
     *       <sqlType>NVARCHAR</sqlType>
     *       <sqlSize>50</sqlSize>
     *       <sqlPK>unchecked</sqlPK>
     *       <sqlNullable>checked</sqlNullable>
     *       <sqlAttributes/>
     *    </DIFFID>
     * </table>
     * </XMP>
     */
    public String getTableFieldsSqlDesc(String dbtable, String schema) throws Exception, SQLException {
        String strSchema = (schema != null && schema.equals("")) ? null : schema;
        String strDBTable = (getJDBCDriverInfo().isPostgreSql()) ? dbtable.toLowerCase() : dbtable;

        DatabaseMetaData md = null;
        StringBuffer strBuf = new StringBuffer(8192);

        try {
            md = cnx.getMetaData();
        }
        catch (Exception e) {
            strBuf.append(clsStaticData.getDefaultXmlHeader() + "\n");
            strBuf.append("<table AccessDataSource=\"NO\" TableExists=\"UNKNOW\" >\n");
            strBuf.append("</table>\n");
            return strBuf.toString();
        }

        // Recup�ration du nom du champ de type PRIMARY KEY
        String pkfName = null;
        ResultSet rsPK = null;
        try {
            rsPK = md.getPrimaryKeys(null, strSchema, strDBTable);
            if (rsPK.next()) {
                pkfName = rsPK.getString("COLUMN_NAME");
            }
        }
        catch (Exception e) {
            pkfName = "";
        }
        finally {
            closeRS(rsPK);
        }

        // R�cup�rations des attributs SQL des champs
        ResultSet rsmd = null;

        try {
            rsmd = getColumns(md, null, strSchema, strDBTable, "%");

            while (rsmd != null && rsmd.next()) {
                StringBuffer strBufOtherAttributes = new StringBuffer(1024);
                String strFName = rsmd.getString("COLUMN_NAME");

                // Nom du champ
                // strBuf.append("  <field>\n");
                // strBuf.append("    <sqlName>" + strFName + "</sqlName>\n");
                strBuf.append("  <" + strFName.toUpperCase() + ">\n");

                // R�cup�ration du type EverSuite
                // But : dans le cas o� le type ES propos� par d�faut a �t� modifi�
                // on informe l'utilisateur qu'il doit ex�cuter une synchronisation
                String strTmp = rsmd.getString("SQL_DATA_TYPE");
                int intDType = rsmd.getInt("DATA_TYPE");

                String strType = getColumnType(strTmp, intDType);
                strBuf.append("    <type>" + strType + "</type>\n");

                // Nom du champ
                String strUName = strFName;
                if (clsStaticData.dPortalUpperCase()) {
                    strUName = strFName.toUpperCase();
                }
                strBuf.append("    <name>" + strUName + "</name>\n");
                // Position
                strBuf.append("    <sqlOrder>" + rsmd.getInt("ORDINAL_POSITION") + "</sqlOrder>\n");

                // Type du champ
                String strFType = rsmd.getString("TYPE_NAME").toUpperCase();
                // Seul le premier �l�ment est conserv�
                int posFirstSpace;
                if ((posFirstSpace = strFType.indexOf(' ')) > 0) {
                    strBuf.append("    <sqlType>" + strFType.substring(0, posFirstSpace) + "</sqlType>\n");
                }
                else {
                    strBuf.append("    <sqlType>" + strFType + "</sqlType>\n");
                }

                strBuf.append("    <javaType>" + intDType + "</javaType>\n");

                // Taille du champ
                strBuf.append("    <sqlSize>" + rsmd.getString("COLUMN_SIZE") + "</sqlSize>\n");

                // Cas des autres attributs
                if ((posFirstSpace = strFType.indexOf(' ')) > 0) {
                    strBufOtherAttributes.append(strFType.substring(posFirstSpace + 1));
                }

                // Primary key
                if (strFName.equals(pkfName)) {
                    strBuf.append("    <sqlPK>checked</sqlPK>\n");
                }
                else {
                    strBuf.append("    <sqlPK>unchecked</sqlPK>\n");
                }

                // Champs acceptant les valeurs nulles oui ou non
                if (rsmd.getInt("NULLABLE") == 0 || rsmd.getString("IS_NULLABLE").toUpperCase().equals("NO")) {
                    strBuf.append("    <sqlNullable>unchecked</sqlNullable>\n");
                }
                else {
                    strBuf.append("    <sqlNullable>checked</sqlNullable>\n");
                }

                strBuf.append("    <sqlAttributes>" + strBufOtherAttributes + "</sqlAttributes>\n");
                // strBuf.append("  </field>\n");
                strBuf.append("  </" + strFName.toUpperCase() + ">\n");
            }
            if (strBuf.toString().equals("")) {
                strBuf.append(clsStaticData.getDefaultXmlHeader() + "\n");
                strBuf.append("<table AccessDataSource=\"YES\" TableExists=\"NO\">\n");
            }
            else {
                strBuf.insert(0, "<table AccessDataSource=\"YES\" TableExists=\"YES\">\n");
                strBuf.insert(0, clsStaticData.getDefaultXmlHeader() + "\n");
            }
            strBuf.append("</table>\n");
        }
        finally {
            closeRS(rsmd);
        }
        return strBuf.toString();
    }

    /**
     * Return a Hashtable object containing the field types of a given table
     *
     *@param strTableName
     *            The table name
     *@return A Hashtable object containing the requested
     *         types
     *@exception Exception
     *                Description of the Exception
     *@exception SQLException
     *                Description of the Exception
     */
    Hashtable<String, Integer> getTableTypes(String strTableName) throws Exception, SQLException {
        Statement stmt = cnx.createStatement();
        ResultSet rs = null;

        Hashtable<String, Integer> hshColTypes;
        try {
            rs = stmt.executeQuery("Select * From " + strTableName);
            ResultSetMetaData rsmd = rs.getMetaData();
            int nbr = rsmd.getColumnCount();
            hshColTypes = new Hashtable<String, Integer>(25);
            for (int i = 1; i <= nbr; i++) {
                String strColName = rsmd.getColumnName(i).toUpperCase();
                int intSqlType = rsmd.getColumnType(i);
                hshColTypes.put(strColName, new Integer(intSqlType));
            }
        }
        finally  {
            DBUtil.closeRS(rs);
        }
        return hshColTypes;
    }

    /**
     * This function returns an XML string from a ResultSet
     *
     * @param tableName
     * @param strSql
     *            The SQL command string
     * @param vFields
     * @param tdesc
     *            The table description object
     * @return An XML string of the ResultSet
     * @exception Exception
     *                Description of the Exception
     */
    public String getXMLFromResultSet(String tableName, String strSql, List<DBUtil.Field> vFields, TableDesc tdesc) throws Exception {
        ResultSet rs =  execQueryPrepareStatement(tableName, strSql, vFields);

        try {
            ResultSetMetaData rsmd = rs.getMetaData();
            int numberOfColumns = rsmd.getColumnCount();
            StringBuffer buf = new StringBuffer(8192);
            StringBuffer ret = new StringBuffer(8192);
            buf.append(clsStaticData.getDefaultXmlHeader());
            buf.append("\n");
            buf.append("<records>");
            buf.append("\n");
            int  nbr = 0;
            int intQueryMaxRows = 30;
            if (tdesc != null) {
                intQueryMaxRows = tdesc.getQueryMaxRows();
            }
            while ((rs.next()) && (nbr < intQueryMaxRows)) {
                nbr++;
                ret.append("<record>");
                for (int i = 1; i <= numberOfColumns; i++) {
                    String strFName = rsmd.getColumnName(i).toUpperCase();
                    ret.append("<" + strFName + ">");
                    /*** Finalement, �a ne sert � rien
                     *         //ajouter, sous forme d'attributs des balises xml, les propri�t�s des
                     *         //champs
                     *         ret.append("<" + strFName);
                     *         Hashtable htFlds=null, htFld=null;
                     *         Set keySet=null;
                     *         Iterator it=null;
                     *         String sAttName, sAttVal;
                     *         if(null!=(htFlds=(Hashtable)(tdesc.getFields())))
                     *           if(null!=(htFld=(Hashtable)(htFlds.get(strFName))))
                     *             if(null!=(keySet=htFld.keySet()))
                     *               it=keySet.iterator();
                     *         if(null!=it) {
                     *           while(it.hasNext()) {
                     *             sAttName=(String)(it.next());
                     *             sAttVal=(String)(htFld.get(sAttName));
                     *             ret.append(" "+sAttName+"=\""+sAttVal+"\"");
                     *           } //while
                     *         } //if
                     *         ret.append(">"); ************************************/
                    String strValue = getFieldValue(rs, rsmd, i, tdesc);
                    ret.append(utStr.replace(strValue, "&", "&amp;"));
                    ret.append("</" + strFName + ">");
                    if (tdesc != null && tdesc.getDBTable() != "") {
                        if (strFName.equals(tdesc.getUKField())) {
                            ret.append("<UniqueKeyValue>" + strValue + "</UniqueKeyValue>");
                        }
                    }
                }
                ret.append("</record>");
                ret.append("\n");
            }
            if (nbr > 1) {
                return buf.toString() + ret.toString() + "</records>";
            }
            else {
                return ret.toString();
            }
        }
        finally  {
            closeRS(rs);
        }
    }

    /**
     * Renvoie le r�sultat de la requ�te au format XML
     *
     * @param pSsql
     *            La requ�te
     *@param pDsTab
     *            La description de la table
     *@return Une string XML
     *<XMP>
     *  <?xml version='1.0'?>
     *  <records>
     *    <record>
     *      <field_name>field_value</field_name>
     *      ...
     *    </record>
     *  </records>
     * </XMP>
     *@throws Exception
     */
    public String getXmlFromRS(String tableName, String pSsql, Vector<DBUtil.Field> vFields, TableDesc pDsTab) throws Exception {
        StringBuffer sbRet = new StringBuffer(8192);

        String sHeader = clsStaticData.getDefaultXmlHeader();
        if (!utStr.isEmpty2(sHeader)) {
            sbRet.append(sHeader);
        }
        else {
            sbRet.append("<?xml version='1.0'?>");
        }
        sbRet.append("\n<records>\n");

        ResultSet rs = execQueryPrepareStatement(tableName, pSsql, vFields);
        try {
            if (rs != null) {

                ResultSetMetaData rsmd = rs.getMetaData();
                int nbCol = rsmd.getColumnCount();
                String sUKField = null;
                if (pDsTab != null) {
                    sUKField = pDsTab.getUKField().toUpperCase();
                }
                // sr.add("&", "&amp;");
                // sr.add("<", "&lt;");
                // sr.add(">", "&gt;");
                while (rs.next()) {
                    sbRet.append("  <record>\n");
                    for (int iCol = 1; iCol <= nbCol; iCol++) {
                        String sFName = rsmd.getColumnName(iCol).toUpperCase();
                        String sValue = getFieldValue(rs, rsmd, iCol, pDsTab);
                        if (utStr.areEquals(sFName, sUKField)) {
                            sbRet.append("    <UniqueKeyValue>");
                            sbRet.append(sValue);
                            sbRet.append("</UniqueKeyValue>\n");
                        }
                        sbRet.append("    <");
                        sbRet.append(sFName);
                        if (utStr.isEmpty2(sValue)) {
                            sbRet.append("/>\n");
                        }
                        else {
                            sbRet.append("><![CDATA[");
                            sbRet.append(sValue);
                            sbRet.append("]]></");
                            sbRet.append(sFName);
                            sbRet.append(">\n");
                        }
                    } // for
                    sbRet.append("  </record>\n");
                } // while

            }
        }
        finally {
            DBUtil.closeRS(rs);
        }
        sbRet.append("</records>\n");
        return sbRet == null ? "" : sbRet.toString();
    }

    /**
     * Inserts a record into the <b>CSPARAMS</b> table
     *
     *@param strUserCode
     *            The user code field value
     *@param strParamCode
     *            The ParamCode field value
     *@param strParamSeq
     *            The ParamSeq field value
     *@param strDesc
     *            The Description field value
     *@param strContent
     *            The Content field value
     *@exception Exception
     *                Description of the Exception
     *@exception SQLException
     *                Description of the Exception
     */
    public void insertParamFields(
                                  String strUserCode,
                                  String strParamCode,
                                  String strParamSeq,
                                  String strDesc,
                                  String strContent) throws Exception, SQLException {
        Statement stmt = cnx.createStatement();
        try {
            String strInsert = "Insert into CSPARAMS " + "(UserCode, ParamCode, ParamSeq, Description, Content) " + "Values('" + strUserCode + "', '" + strParamCode + "', '" + strParamSeq + "', '" + strDesc + "', '" + strContent + "')";
            stmt.executeUpdate(strInsert);
        }
        finally {
            closeStatement(stmt);
        }
    }

    /**
     * Allows to determine if the connection is open on the system database
     *
     * @return true if the connection is open on system database, false otherwise
     */
    public boolean isSystemDatabase() {
        boolean bRet = false;
        if (strDBName.equals(clsStaticData.dPortalDBName)) {
            bRet = true;
        }
        return bRet;
    }

    /**
     *
     * @param strLabelRoot
     * @param tag
     * @return String
     */
    public String leafTagToString(String strLabelRoot, int tag) {
        StringBuffer str = new StringBuffer(64);
        str.append(strLabelRoot);
        if (tag == 1) {
            str.append("ind1");
        }
        else if (tag == 2) {
            str.append("ind2");
        }
        else if ((tag >= 10) && (tag <= 19)) {
            str.append(String.valueOf((char) ('0' - 10 + tag)));
        }
        else if ((tag >= 20) && (tag <= 45)) {
            str.append(String.valueOf((char) ('a' - 20 + tag)));
        }
        return str.toString();
    }

    /**
     *
     * @param strName
     * @param strLang
     * @return String
     */
    public String nameToNameAndLabel(String strName, String strLang) {
        StringBuffer str = new StringBuffer(64);
        str.append(strName).append(" label = \"").append(clsStaticData.transKeyWord(strName, strLang)).append("\"");
        return str.toString();
    }


    /**
     * Rollbacks the current transaction (AutoCommit mode must be <b>false</b>)
     *
     * @throws SQLException
     */
    public void rollback() throws SQLException {
        cnx.rollback();
    }

    /**
     *
     * @param rs
     * @deprecated
     */
    public void rsClose(ResultSet rs) {
        DBUtil.closeRS(rs);
    }

    /**
     * This method sets the Connection object AutoCommit mode
     *
     *@param blnAutoCommitType
     *            The AutoCommit type true/false
     */
    public void setAutoCommit(boolean blnAutoCommitType) {
        try {
            cnx.setAutoCommit(blnAutoCommitType);
        }
        catch (Exception e) {
            clsStaticData.tra.warn(e.getMessage());
        }
    }


    /**
     * This function set the internal date read to use in getFieldValue
     *
     *@param blnIntDate
     *            True: get the raw string in the field.
     *            False: translate the string to the visible date format
     */
    public void setIntDate(boolean blnIntDate) {
        this.blnIntDate = blnIntDate;
    }



    private void substituteValues(PreparedStatement pstmt, String strTableName, List<Field> vFields)
    throws SQLException {

        JDBCDriverInfo jdbcinfo = getJDBCDriverInfo();

        // ------ Try to obtain ResultSetMetaData from the TableDesc if declared
        ResultSetMetaData rsmd = null;
        Record record = null;
        boolean isDeclared = false;
        Field field;
        try {
            if (strTableName!= null) {
                rsmd = new TableDesc(this.strDBName, strTableName).getMetaData();
                record = new Record();
                isDeclared = true;
            }
            else {
                try {
                    rsmd = pstmt.getMetaData();
                }
                catch (Exception e) {
                	e.printStackTrace();
                    rsmd = null;
                }
            }
        }
        catch (Exception exception) {
            try {
            	exception.printStackTrace();
                rsmd = pstmt.getMetaData();
            }
            catch (Exception e) {
                rsmd = null;
                e.printStackTrace();
            }
        }

        // ------ Set columns values

        // If the table is declared, but if there is a type into the new DBUtil.Field._JavaType
        //  and an object which is not a String, go to the "else" way.
        // For example, a Date object should be inserted asis, without being Transformed into a
        //  String object.
        // This allows the work to be done the same way if a user decide to declare a table.
        boolean objectWay;

        if (isDeclared) {
            objectWay = false;

            for (int i = 0; i < vFields.size(); i++) {
                field = vFields.get(i);
                if (field.fieldValue != null
                        && field.javaType != java.sql.Types.NULL
                        && !(field.fieldValue instanceof java.lang.String)) {
                    objectWay = true;
                    break;
                }
            }
        }
        else {
            objectWay = true;
        }

        // Set the field values into the statement
        if (objectWay == false) {

            // >>>>>> Table is declared within ES, all values are Strings, types are unknown
            StringBuffer fieldsValue = null;
            if (clsStaticData.log4jDebugLevel <= Priority.DEBUG_INT) {
                fieldsValue = new StringBuffer();
            }

            for (int i = 0; i < vFields.size(); i++) {
                field = vFields.get(i);

                if (clsStaticData.log4jDebugLevel <= Priority.DEBUG_INT) {
                    fieldsValue.append(field.name).append(':').append(field.fieldValue).append(' ');
                }

                record.stmtSetData( pstmt.getConnection(), jdbcinfo.getDriverClass(), pstmt, rsmd, i+1, field.name, field.fieldValue );
            }

            if (clsStaticData.log4jDebugLevel <= Priority.DEBUG_INT) {
                // pour les test JUnit on affiche pas la trace ==> 'error'
                if (clsStaticData.getJUnitSafe().booleanValue()) {
                    clsStaticData.tra.debug ("value: " + fieldsValue);
                }
            }

            // >>>>>>
        }
        else {
            // Try to have a type if none is given
            ColumnTypes colTypes = null;
            boolean typesSearchDone = false;

            // >>>>>> Table isn't declared within ES
            Object colvalue;
            for (int i = 0; i < vFields.size(); i++) {

                // Get value and type from Field class
                field = vFields.get(i);
                colvalue = field.fieldValue;
                int coltype = field.javaType;

                // If no type, try to find one
                if (coltype == java.sql.Types.NULL) {
                    int count = -1;

                    if (rsmd != null) {
                        // The MySQL driver can give a not null RSMD, but without
                        // fields into it, so rsmd.getColumnCount() can throw
                        // a NullPointerException.
                        try {
                            count = rsmd.getColumnCount();
                        }
                        catch (NullPointerException e) {
                        	e.printStackTrace();
                            // If bad RSMD, set it to null
                            rsmd = null;
                        }
                    }

                    // Must re-test RSMD
                    if (rsmd != null && count != -1) {
                        // Use the found statement RSMD to obtain the java type
                        for (int col = 1; col <= count; col++) {
                            if (rsmd.getColumnName(col).equalsIgnoreCase(field.getName())) {
                                coltype = rsmd.getColumnType(col);
                                break;
                            }
                        }
                    }
                    else {
                        // Try to ask to the database only if no type and no rsmd
                        if (typesSearchDone == false) {
                            // Do the search only once for all loops
                            typesSearchDone = true;
                            try { 
                            	colTypes = getColumnTypes( strTableName ); 
                            	}
                            catch (Exception e) {
                            	e.printStackTrace();
                            }
                        }

                        if (colTypes != null) {
                            // Types were found
                            Integer obj = (Integer) colTypes.get(field.getName());
                            if (obj != null) {
                                coltype = obj.intValue();
                            }
                        }

                        if (coltype == java.sql.Types.NULL) {
                            // Use a default, will produce bad things with numbers for MySQL or PostgreSQL
                            coltype = java.sql.Types.VARCHAR;
                        }
                    }
                }

                // Put the value into the field
                Record.stmtSetData(cnx, jdbcinfo, pstmt, i + 1, colvalue, coltype, null);
            }
            // >>>>>>
        }
    }

    /**
     * Updates a record in the <b>CSPARAMS</b> table
     *
     *@param strUserCode
     *            The user code field value
     *@param strParamCode
     *            The ParamCode field value
     *@param strParamSeq
     *            The ParamSeq field value
     *@param strDesc
     *            The Description field value
     *@param strContent
     *            The Content field value
     *@exception Exception
     *                Description of the Exception
     *@exception SQLException
     *                Description of the Exception
     */
    public void updateParamFields(
                                  String strUserCode,
                                  String strParamCode,
                                  String strParamSeq,
                                  String strDesc,
                                  String strContent) throws Exception, SQLException {
        Statement stmt = cnx.createStatement();
        try {
            String strUpdate = "Update CSPARAMS " + "Set Description = '" + strDesc + "', " + "Content = '" + strContent + "' " + "Where UserCode = '" + strUserCode + "' " + "and ParamCode = '" + strParamCode + "' " + "and ParamSeq  = '" + strParamSeq + "'";
            stmt.executeUpdate(strUpdate);
        }
        finally {
            closeStatement(stmt);
        }
    }

    /**
     * Insert/Modify a record using the Record class
     *
     * @param htParams
     *            The Hashtable object containing all servlet parameters
     * @param ht
     *            The Hashtable object containing all field values
     * @param tableName
     *            The table name
     * @return The number of modified records or the key of the new record
     * @throws Exception
     */
    public int updateRecord(HashtableParams htParams, Hashtable<String, Object> ht, String tableName) throws Exception {
        long lBegin = System.currentTimeMillis();
        String dbName = getDBName();
        TableDesc tdesc = new TableDesc(dbName, tableName);
        String keyField = tdesc.getUKField();
        CheckFields chkFields = new CheckFields(dbName, tableName);
        Hashtable<String, Object> htMod = new Hashtable<String, Object>();
        Record record = new Record(dbName, tableName);
        if (!chkFields.execute(ht, htMod, true)) {
            if (bTraceErrors) {
                clsStaticData.tra.error("CheckFieldsError : " + chkFields.getErrorMessages());
            }
            throw new ESException("CheckFieldsError", new String[] { tdesc.getDBName(), tdesc.getTableName(), chkFields.getErrorMessages() });
        }
        record.setParams(htParams);
        UpdateLinksAndFT upd = new UpdateLinksAndFT();
        record.addRecord(htMod, upd);
        int intNbr = record.execute(upd);
        if (!this.isSystemDatabase()) {
            DBUtil dbsys = null;
            try {
                dbsys = new DBUtil();
                upd.doTIJob(dbsys);
            }
            catch (Exception e) {
                clsStaticData.tra.error("Can't add Full-Text Incremental Indexation task", e);
            }
            finally {
                DBUtil.close(dbsys);
            }
        }
        else {
            upd.doTIJob(this);
        }
        long lEnd = System.currentTimeMillis();
        record.doJobOnCommit(new Long(lBegin - lEnd));
        if (!htMod.containsKey("#ukvalue#") && htMod.containsKey(keyField)) {
            String strKey = htMod.get(keyField).toString();
            intNbr = Integer.parseInt(strKey);
        }
        return intNbr;
    }
}
