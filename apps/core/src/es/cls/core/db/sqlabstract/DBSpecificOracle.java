package es.cls.core.db.sqlabstract;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Vector;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;

/**
 * <br>
 * $Revision: 1.32.2.3 $ <br>
 * $Date: 2016/05/20 08:49:41 $
 */
public class DBSpecificOracle extends DBSpecific {
    
    private static final int MAX_SEQUENCE_NAME_LENGTH = 30;

    private static final int MAX_TRIGGER_NAME_LENGTH  = 30;

    public enum SQL_KEY_WORDS {

        ROWNUM("rownum"),
        RNUM("rnum"),

        OFFSET("offset"),
        FETCH("fetch");

        private String sqlKeyWord;

        SQL_KEY_WORDS(String sqlKeyWord) {
            this.sqlKeyWord = sqlKeyWord;
        }

        public String get() {
            return sqlKeyWord;
        }

        public static SQL_KEY_WORDS get(String sqlKeyWord) {
            SQL_KEY_WORDS ret = null;
            for (SQL_KEY_WORDS keyWord : SQL_KEY_WORDS.values()) {
                if (keyWord.get().equals(sqlKeyWord)) {
                    ret = keyWord;
                    break;
                }
            }
            return ret;
        }

        @Override
        public String toString() {
            return sqlKeyWord;
        }
    }

    // ------------------ Global methods for handlers
    // There are generic default methods in DBSpecific base class,
    // which can be overriden by every specific derived handler

    /* (non-Javadoc)
     * @see es.cls.core.db.sqlabstract.DBSpecific#getCreateSQLRequests(java.lang.String, es.cls.core.db.sqlabstract.SQLField[])
     */
    protected String[] getCreateSQLRequests(String argTablename, SQLField[] fields)
                                                                                   throws Exception {

        int longvarcharCount = 0;
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getJavaType() == java.sql.Types.LONGVARCHAR) {
                longvarcharCount++;
            }
        }
        if (longvarcharCount > 1) {
            throw new Exception("Oracle can have only one column of type LONG");
        }

        return super.getCreateSQLRequests(argTablename, fields);
    }

    /* (non-Javadoc)
     * @see es.cls.core.db.sqlabstract.DBSpecific#getDropSQLRequests(java.lang.String, es.cls.core.db.sqlabstract.SQLField[])
     */
    protected String[] getDropSQLRequests(String argTblename, SQLField[] fields) {
        return super.getDropSQLRequests(argTblename, fields);
    }

    // ------------------ Methods to be implemented by specific derived handlers
    // They are called by the get...SQLRequest() global methods
    // They must be implemented

    /* (non-Javadoc)
     * @see es.cls.core.db.sqlabstract.DBSpecific#getColumnType(java.lang.String, java.lang.String, boolean)
     */
    protected String getColumnType(String type, String length, boolean isAutoinc) throws Exception {
        String resultDesc = "";

        // Length

        int len = 0;
        if (!length.equalsIgnoreCase("null") && length.length() > 0 && !length.equals("-1")) {
            try {
                len = Integer.parseInt(length);
            }
            catch (NumberFormatException e) {
                throw new Exception(
                        "Bad numeric format for length (" + length + "), for column type " + type);
            }
        }
        if (len == 0) {
            if (!type.equalsIgnoreCase(SQLTable.CT_INTEGER) && !type.equalsIgnoreCase(SQLTable.CT_NUMERIC) && !type.equalsIgnoreCase(SQLTable.CT_BIGINT) && !type.equalsIgnoreCase(SQLTable.CT_TEXT) && !type.equalsIgnoreCase(SQLTable.CT_DATE) && !type.equalsIgnoreCase(SQLTable.CT_TIMESTAMP) && !type.equalsIgnoreCase(SQLTable.CT_CLOB) && !type.equalsIgnoreCase(SQLTable.CT_BLOB)) {

                throw new Exception("Bad length (" + length + ") for column type " + type);
            }
        }
        if (len > 4000 && type.equalsIgnoreCase(SQLTable.CT_VARCHAR)) {
            type = SQLTable.CT_TEXT;
        }

        // Type

        if (type.equalsIgnoreCase(SQLTable.CT_INTEGER)) {
            resultDesc = "INTEGER";
        }
        else if (type.equalsIgnoreCase(SQLTable.CT_BIGINT)) {
            resultDesc = "NUMBER(19,0)";
        }
        else if (type.equalsIgnoreCase(SQLTable.CT_TIMESTAMP)) {
            resultDesc = "TIMESTAMP";
        }
        else if (type.equalsIgnoreCase(SQLTable.CT_DATE)) {
            resultDesc = "DATE";
        }
        else if (type.equalsIgnoreCase(SQLTable.CT_TEXT)) {
            resultDesc = "LONG";
        }
        else if (type.equalsIgnoreCase(SQLTable.CT_FLOAT)) {
            resultDesc = "FLOAT(" + length + ")";
        }
        else if (type.equalsIgnoreCase(SQLTable.CT_CHAR)) {
            resultDesc = "CHAR(" + length + ")";
        }
        else if (type.equalsIgnoreCase(SQLTable.CT_VARCHAR)) {
            resultDesc = "VARCHAR2(" + length + ")";
        }
        else if (type.equalsIgnoreCase(SQLTable.CT_NUMERIC)) {
            if (len == 0) {
                resultDesc = "INTEGER";
            }
            else {
                resultDesc = "NUMERIC(" + length + ")";
            }
        }
        else if (type.equalsIgnoreCase(SQLTable.CT_CLOB)) {
            resultDesc = "CLOB";
        }
        else if (type.equalsIgnoreCase(SQLTable.CT_BLOB)) {
            resultDesc = "BLOB";
        }

        return resultDesc;
    }

    /* (non-Javadoc)
     * @see es.cls.core.db.sqlabstract.DBSpecific#getColumnAttrs(boolean, boolean, boolean)
     */
    protected String getColumnAttrs(boolean isNotnull, boolean isAutoinc, boolean isPrimary) {
        String resultAttrs = "";

        // Nullable
        if (isNotnull) {
            resultAttrs += " NOT NULL";
        }

        // Auto increment
        if (isAutoinc) {
            resultAttrs += "";
        }

        // Primary key
        if (isPrimary) {
            resultAttrs += " PRIMARY KEY";
        }

        return resultAttrs;
    }

    /* (non-Javadoc)
     * @see es.cls.core.db.sqlabstract.DBSpecific#getAutoIncRequests(java.lang.String, java.lang.String)
     */
    protected Vector<String> getAutoIncCreateRequests(String tablename, String fieldname) {
        return getAutoIncCreateRequests(tablename, fieldname, 1);
    }

    protected Vector<String> getAutoIncCreateRequests(
                                                      String tablename,
                                                      String fieldname,
                                                      int startwith) {
        Vector<String> sqlrequests = new Vector<String>();

        String sequenceName = buildSequenceName(tablename, fieldname);
        sequenceName = (sequenceName.length() > MAX_SEQUENCE_NAME_LENGTH ? sequenceName.substring(0,
                                                                                                  MAX_SEQUENCE_NAME_LENGTH) + "\"" : sequenceName);
        sqlrequests.add("CREATE SEQUENCE " + sequenceName + " INCREMENT BY 1 START WITH " + startwith + getRequestTerminator());

        String triggerName = buildTriggerName(tablename, fieldname);
        triggerName = (triggerName.length() > MAX_TRIGGER_NAME_LENGTH ? triggerName.substring(0,
                                                                                              MAX_TRIGGER_NAME_LENGTH) + "\"" : triggerName);
        sqlrequests.add("CREATE OR REPLACE TRIGGER " + triggerName + " BEFORE INSERT ON " + tablename + " FOR EACH ROW" + " begin select " + sequenceName + ".nextval into :new." + fieldname + " from dual; end;" + getRequestTerminator());

        return sqlrequests;
    }

    protected String[] getAutoIncSqlRequests(String tablename, String fieldname, int startwith) {
        Vector<String> req = getAutoIncCreateRequests(tablename, fieldname, startwith);
        return req.toArray(new String[req.size()]);
    }

    /* (non-Javadoc)
     * @see es.cls.core.db.sqlabstract.DBSpecific#getAutoIncDropRequests(java.lang.String, java.lang.String)
     */
    protected Vector<String> getAutoIncDropRequests(String tablename, String fieldname) {
        Vector<String> sqlrequests = new Vector<String>();

        String sequenceName = buildSequenceName(tablename, fieldname);
        sqlrequests.add("DROP SEQUENCE " + sequenceName + getRequestTerminator());

        String triggerName = buildTriggerName(tablename, fieldname);
        sqlrequests.add("DROP TRIGGER " + triggerName + getRequestTerminator());

        return sqlrequests;
    }

    /* (non-Javadoc)
     * @see es.cls.core.db.sqlabstract.DBSpecific#getCreateEnd()
     */
    protected String getCreateEnd() {
        return "";
    }

    /* (non-Javadoc)
     * @see es.cls.core.db.sqlabstract.DBSpecific#getRequestTerminator()
     */
    protected String getRequestTerminator() {
        return "";
    }

    /* (non-Javadoc)
     * @see es.cls.core.db.sqlabstract.DBSpecific#getCreateIndexRequest(java.lang.String, es.cls.core.db.sqlabstract.SQLIndex)
     */
    protected String getCreateIndexRequest(String tablename, SQLIndex index) {
        String ret = "";
        if (index.getArrayNativeFieldNames() != null && index.getArrayNativeFieldNames().length > 0) {
            StringBuffer sqlrequest = new StringBuffer("CREATE");

            sqlrequest.append((index.isUnique() ? " UNIQUE" : ""));
            sqlrequest.append(" INDEX ");
            sqlrequest.append(index.getNativeName());
            sqlrequest.append(" ON ");
            sqlrequest.append(tablename);
            sqlrequest.append(" (");
            sqlrequest.append(index.getNativeFieldNames());
            sqlrequest.append(")");
            sqlrequest.append(getRequestTerminator());

            ret = sqlrequest.toString();
        }
        return ret;
    }

    /* (non-Javadoc)
     * @see es.cls.core.db.sqlabstract.DBSpecific#getDropIndexRequest(java.lang.String, es.cls.core.db.sqlabstract.SQLIndex)
     */
    protected String getDropIndexRequest(String tablename, SQLIndex index) {
        StringBuffer sqlrequest = new StringBuffer("DROP INDEX ");

        sqlrequest.append(index.getNativeName());
        sqlrequest.append(getRequestTerminator());

        return sqlrequest.toString();
    }

    /* (non-Javadoc)
     * @see es.cls.core.db.sqlabstract.DBSpecific#getExistIndexRequest(java.lang.String, es.cls.core.db.sqlabstract.SQLIndex)
     */
    protected String getExistIndexRequest(String tablename, SQLIndex index) {
        StringBuffer sqlrequest = new StringBuffer();

        sqlrequest.append("SELECT INDEX_NAME FROM ALL_INDEXES WHERE  OWNER = '");
        sqlrequest.append(getDBSchema());
        sqlrequest.append("' AND TABLE_NAME = '");
        sqlrequest.append(tablename);
        sqlrequest.append("' AND INDEX_NAME = '");
        sqlrequest.append(index.getNativeName());
        sqlrequest.append("'");
        sqlrequest.append(getRequestTerminator());

        return sqlrequest.toString();
    }

    /* (non-Javadoc)
     * @see es.cls.core.db.sqlabstract.DBSpecific#getExistIndexColumnToTest()
     */
    protected String getExistIndexColumnToTest() {
        return "";
    }

    /* (non-Javadoc)
     * @see es.cls.core.db.sqlabstract.DBSpecific#getAlterAddColumnRequest(java.lang.String, es.cls.core.db.sqlabstract.SQLField)
     */
    protected String getAlterAddColumnRequest(String tablename, SQLField field) {
        StringBuffer sqlrequest = new StringBuffer();

        sqlrequest.append("ALTER TABLE " + tablename + " ADD ");
        sqlrequest.append(field.getNativeName());
        sqlrequest.append(" ");
        sqlrequest.append(field.getNativeType());
        sqlrequest.append(field.getNativeAttrs());
        sqlrequest.append(getRequestTerminator());

        return sqlrequest.toString();
    }

    /**
     * works for 9i and above
     */
    protected String[] getAlterRenameColumnSQLRequests(
                                                       String tableName,
                                                       Hashtable<String, SQLField> htFields) {
        Vector<String> sqlrequests = new Vector<String>();
        if (htFields != null && !htFields.isEmpty()) {
            // ALTER TABLE SSETEST RENAME COLUMN SSEFILED to SSEFIELD;
            Enumeration<String> ekeys = htFields.keys();
            while (ekeys.hasMoreElements()) {
                String oldname = ekeys.nextElement();
                SQLField newField = htFields.get(oldname);
                StringBuffer sqlrequest = new StringBuffer();
                sqlrequest.append("ALTER TABLE " + tableName + " RENAME COLUMN ");
                sqlrequest.append(oldname);
                sqlrequest.append(" to ");
                sqlrequest.append(newField.getNativeName());
                sqlrequest.append(getRequestTerminator());
                sqlrequests.add(sqlrequest.toString());
            }
        }
        return sqlrequests.toArray(new String[sqlrequests.size()]);
    }

    @Override
    public HashMap<String, Object> insertLimitationFilter(
                                                          String initialQuery,
                                                          List<Field> initialParameters,
                                                          int limit,
                                                          int defaultOffset,
                                                          Connection cnn)
                                                                         throws NumberFormatException,
                                                                         SQLException {

        // String query=initialQuery.toUpperCase();
        String query = initialQuery;
        List<Field> parameters = new ArrayList<Field>();
        HashMap<String, Object> data = new HashMap<String, Object>();

        // ORACLE specification : correct offset value must be increased by 1
        int rnum = defaultOffset;

        if (initialParameters != null) {
            parameters.addAll(initialParameters);
        }

        Field limitField = null;
        Field offsetField = null;

        int majorDatabaseVersion = 0;
        int minorDatabaseVersion = 0;
        
        if (cnn != null) {
            majorDatabaseVersion = cnn.getMetaData().getDatabaseMajorVersion();
            minorDatabaseVersion = cnn.getMetaData().getDatabaseMinorVersion();
        }

        if (majorDatabaseVersion >= 12 && minorDatabaseVersion >=1) {

            String filter = SQL_KEY_WORDS.OFFSET.toString() + " ? rows " + SQL_KEY_WORDS.FETCH.toString() + " first ? rows only";
            String Plainfilter = SQL_KEY_WORDS.OFFSET.toString() + " "+rnum+" rows " + SQL_KEY_WORDS.FETCH.toString() + " first "+limit+" rows only";
            limitField = new Field(SQL_KEY_WORDS.OFFSET.toString(), rnum);
            offsetField = new Field(SQL_KEY_WORDS.FETCH.toString(), limit);
            String plainQuery = query + " "+Plainfilter;
            data.put("PLAIN_QUERY", plainQuery);
            if (clsStaticData.dPortalUpperCase()) {

                filter = filter.toUpperCase();
            }

            if (!query.contains(filter)) {
                query += " " + filter;
            }
            
           

        }
        else {

            if (!query.toLowerCase().endsWith("update")) {

                String selectClause = "select * from (select " + SQL_KEY_WORDS.ROWNUM.toString() + " " + SQL_KEY_WORDS.RNUM.toString() + ", a.* from (";
                String whereClause = ") a where " + SQL_KEY_WORDS.ROWNUM.toString() + " <= ?) WHERE " + SQL_KEY_WORDS.RNUM.toString() + " >= ?";

                limitField = new Field(SQL_KEY_WORDS.ROWNUM.toString(), (limit + rnum));
                offsetField = new Field(SQL_KEY_WORDS.RNUM.toString(), rnum);

                if (clsStaticData.dPortalUpperCase()) {

                    selectClause = selectClause.toUpperCase();
                    whereClause = whereClause.toUpperCase();
                }

                if (!query.contains(selectClause)) {

                    query = selectClause + query + whereClause;

                }
            }
        }

        if (parameters.size() == 0 || ((limitField != null && !limitField.containedInList(initialParameters)) && (offsetField != null && !offsetField.containedInList(initialParameters)))) {
            parameters.add(limitField);
            parameters.add(offsetField);
        }

        
        // data.put("QUERY", query.toUpperCase());
        data.put("QUERY", query);
        data.put("PARAMETERS", parameters);

        return data;
    }

    @Override
    protected HashMap<String, Object> prepareConstraintNamesQuery(String tableName, SQLIndex index) {
       
        String query = "SELECT CONSTRAINT_NAME from USER_CONSTRAINTS where TABLE_NAME= ? and INDEX_NAME= ? ";
        
        List<DBUtil.Field> parameters = new ArrayList<DBUtil.Field>(); 
        parameters.add( new DBUtil.Field("TABLE_NAME", tableName) );
        parameters.add( new DBUtil.Field("INDEX_NAME", index.getNativeName()) );
        
        HashMap<String, Object> data = new HashMap<String, Object>();
        data.put("QUERY", query);
        data.put("PARAMETERS", parameters);
        
        return data;
    }
}
