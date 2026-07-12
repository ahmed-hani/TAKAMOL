package es.cls.dms.coreext.definitions;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringReader;
import java.io.Writer;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import org.apache.commons.dbcp.DelegatingConnection;
import org.apache.commons.dbcp.DelegatingResultSet;

import es.cls.bam.bamTools;
import es.cls.bam.actions.bamActionsDflt;
import es.cls.control.ControlFactory;
import es.cls.control.ControlGeneric;
import es.cls.control.impl.ControlEncryption;
import es.cls.core.ESClass;
import es.cls.core.HashtableParams;
import es.cls.core.clsMessage;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.JDBCDriverInfo;
import es.cls.core.db.LockManager;
import es.cls.core.db.Record;
import es.cls.core.db.Record.StructRcd;
import es.cls.core.db.RecordSigner;
import es.cls.core.db.TableDesc;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.db.rcd.ESARcd;
import es.cls.core.db.trigger.TriggerDispatcher;
import es.cls.core.db.trigger.TriggerManager;
import es.cls.core.db.ukv.IUKValue;
import es.cls.core.db.ukv.ukvDefault;
import es.cls.core.db.ukv.ukvSelect;
import es.cls.core.db.ukv.ukvUpdSel;
import es.cls.core.security.Policy;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESException;
import es.cls.core.tools.MiscTool;
import es.cls.core.tools.clsESDateTool;
import es.cls.prf.prfObject;
import es.cls.prf.prfObjectManager;
import es.cls.prf.prfProfileAPI;
import es.cls.prf.prfRules;
import es.cls.prf.prfTools;
import es.cls.sis.IncIndexManager;
import es.cls.uri.Cleaner;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import oracle.jdbc.OracleResultSet;
import oracle.jdbc.OracleTypes;
import oracle.sql.BLOB;
import oracle.sql.CLOB;
import oracle.xdb.XMLType;

public class RecordExt extends ESClass {

    private String                                 strDBName         = "";
    private String                                 strTableName     = "";
    private String                                 strDBTable       = "";

    private Vector<Record.StructRcd>                      vctRecords; // a Vector of htRecord objects
    private Hashtable<String, Object>              htRecord; // a Hashtable of a record fields
    private TableDesc                              tableDesc;
    private static clsStaticData                   mSd              = clsStaticData.getInstance();
    private DBUtil                                 mDbProc          = null;
    private DBUtil                                 mDbSys           = null;
    private String                                 strFirstDone      = "";
    private String                                 strLastTried      = "";
    private static es.cls.core.tools.clsESDateTool mDato            = new es.cls.core.tools.clsESDateTool();
    private String                                 errorMsg          = null;
    private String                                 strQuote          = "";
    private String                                 strUser           = "";
    private String    sServicePolicy; // Gestion des droits Service
    private String    sActionPolicy; // Gestion des droits Action
    private boolean   checkunicity;   // Verify existence content or not



    /** structure to manage record, profile and key */
    /**
     * Simple constructor of the class
     */
    public RecordExt() {
        if (vctRecords == null) {
            vctRecords = new Vector<Record.StructRcd>();
        }

        sServicePolicy = "core-record";
        sActionPolicy = "update";

        if (CurrentESSession.getAttribute("usercode") != null) {
            strUser = CurrentESSession.getAttribute("usercode").toString();
        }
        else {
            strUser = clsStaticData.getGuestUserCode();
        }
        checkunicity = true;
    }
    /**
     * This constructor set database and tablename members
     *
     * @param strDBName
     *            The database name as declared in CSDATABASES table
     * @param strTableName
     *            The table name
     * @throws Exception
     */
    public RecordExt(String strDBName, String strTableName) throws Exception {
        this( strDBName, strTableName, true );
    }
    public RecordExt(String strDBName, String strTableName, boolean useTabledesc) throws Exception {
        if (vctRecords == null) {
            vctRecords = new Vector<Record.StructRcd>();
        }
        this.strDBName = strDBName;
        this.strTableName = strTableName;
        this.strDBTable = strTableName;
        // this.htRecord = htRecord;
        if (useTabledesc) {
            tableDesc = new TableDesc(strDBName, strTableName);
            if (null != tableDesc) {
            	String cvTableName = tableDesc.getCompViewTableName();
            	if (cvTableName != null && cvTableName.length()>0) {
            		TableDesc tdesc = new TableDesc(strDBName, cvTableName);
            		this.strDBTable = tdesc.getDBTable();
            	}
            	else {
            		this.strDBTable = tableDesc.getDBTable(); //so seems it besser to be
            	}
            }
        }
        sServicePolicy = "core-record";
        sActionPolicy = "update";

        if (CurrentESSession.getAttribute("usercode") != null) {
            strUser = CurrentESSession.getAttribute("usercode").toString();
        }
        else {
            strUser = clsStaticData.getGuestUserCode();
        }
        checkunicity = true;
    }


    public boolean isCheckunicity() {
        return checkunicity;
    }
    public void setCheckunicity(boolean check) {
        checkunicity = check;
    }


    /**
     * Get the last error
     * @return Result string
     */
    public String getErrorMsg() {
        return errorMsg;
    }
    /**
     * Get the database name
     * @return Result string
     */
    public String getDBName() {
        return strDBName;
    }
    /**
     * Get the sql table
     * @return Result string
     */
    public String getDBTable() {
        return strDBTable;
    }

    /**
     * Get the table name
     * @return Result string
     */
    public String getTableName() {
        return strTableName;
    }

    /**
     * Get the current record Hashtable object
     * @return Result hashtable
     */
    public Hashtable<String, Object> getCurrentRecord() {
        return htRecord;
    }
    /**
     *
     * @return Records count
     */
    public int countRecord() {
        return (vctRecords == null) ? 0 : vctRecords.size();
    }
    /**
     * Get a designed record Hashtable object
     *
     * @param recNbr
     *            The record number in the vector (minus 1 because it starts
     *            with 0)
     * @return Result hashtable
     */
    public Hashtable<String, Object> getARecord(int recNbr) {
        Hashtable<String, Object> hshReturn;
        if (recNbr >= vctRecords.size()) {
            hshReturn = null;
        }
        else {
        	Record.StructRcd objRcd;
            objRcd = vctRecords.get(recNbr);
            if (objRcd != null) {
                hshReturn = objRcd.getHtRcd();
            }
            else {
                hshReturn = null;
            }
        }
        return hshReturn;
    }
    /**
     * Get Record informations
     * @param recNbr The record number in the vector (minus 1 because it starts with 0)
     * @return Informations (HashTable, Profile, UK value)
     * @see StructRcd
     */
    public Record.StructRcd getARecordInfos(int recNbr) {
    	Record.StructRcd structReturn;
        if (recNbr >= vctRecords.size()) {
            structReturn = null;
        }
        else {
            structReturn = vctRecords.get(recNbr);
        }
        return structReturn;
    }
    /**
     * Get list of records, profiles and keys
     * @return Vector of informations
     */
    public Vector<Record.StructRcd> getVectInfos() {
        return vctRecords;
    }
    /**
     * Set the database name
     *
     * @param strDBName The database name as declared in CSDATABASES table
     */
    public void setDBName(String strDBName) {
        this.strDBName = strDBName;
    }
    /**
     * Set the data clsDBUtil
     *
     * @param dbProc The clsDBUtil object
     */
    public void setDBUtilProc(DBUtil dbProc) {
        mDbProc = dbProc;
    }
    /**
     * Set the proc clsDBUtil
     *
     * @param dbSys The clsDBUtil object
     */
    public void setDBUtilSys(DBUtil dbSys) {
        mDbSys = dbSys;
    }

    /**
     * Set the record Hashtable object and adds it to the record Vector
     * @param htRecord A hashtable object containg one record fields
     * @throws Exception
     */
    public void addRecord(Hashtable<String, Object> htRecord, UpdateLinksAndFT updateLinkAndFT) throws Exception {
        addRecord(htRecord, htRecord, null /*objProfile*/, "" /*sContext*/, updateLinkAndFT);
    }
    /**
     * Set the record Hashtable object and adds it to the record Vector
     * Set Record Profile
     * @param htRecord A hashtable object contains one record fields
     * @param htRecordUnchecked A hashtable object contains one record fields (Unchecked)
     * @param objProfile Profile of record
     * @param sContext Context Service
     * @throws Exception
     */
    public void addRecord(Hashtable<String, Object> htRecord, Hashtable<String, Object> htRecordUnchecked, prfProfileAPI objProfile, String sContext, UpdateLinksAndFT updateLinkAndFT) throws Exception {
        this.htRecord = htRecord;
        if (htRecord != null) {
        	Record.StructRcd record = new Record.StructRcd(htRecord, htRecordUnchecked, objProfile, sContext,this.strDBName, this.strTableName);
            RecordSigner recordSigner = new RecordSigner (record, this.mDbProc);
            if (isCheckunicity())  {
                recordSigner.checkUnicity();
            }

            // sau : Indexation associée aux anciennes valeurs des champs qui
            // disposent d'un contrôle link associé au contrôle details de type 1N
            String ukValue = (String) htRecord.get("#ukvalue#");
            if ( ukValue != null && ukValue.length() > 0 ) {
                updateLinkAndFT.addDetails1NAndLinkTiJobs(this.strDBName, this.strTableName, ukValue);
            }

            vctRecords.add(record);
        }
    }
    /**
     * Create a iterator on the list of the sorted keys
    * @param ht A hashtable object contains the keys to sort
     * @return sortedKeysIterator iterator on the list of the sorted keys
     */
    private Iterator<String> getSortedKeys(Hashtable<String, Object> ht) {
        List<String> listKeys;
        Iterator<String> sortedKeysIterator;

        listKeys = new Vector<String>(ht.keySet());
        Collections.sort(listKeys);
        sortedKeysIterator = listKeys.iterator();

        return sortedKeysIterator;
    }

    private ClsOneStatement prepareStatementInsert(String strJDBCDriverClassName, ResultSetMetaData rsmd, Hashtable<String, Object> htRec) {
        Iterator<String> itt;
        StringBuffer strTmp = new StringBuffer();
        StringBuffer strTmp2 = new StringBuffer();
        boolean bIsOracle = false;
        ClsOneStatement stm = new ClsOneStatement();

        bIsOracle = new JDBCDriverInfo(strJDBCDriverClassName).isOracle();
        strTmp.append("Insert into ").append(getDBTable()).append(" (");
        strTmp2.append(") values (");

        // Tri des clés pour corriger un bug si le terme #ukvalue# se trouve en fin de table de hash (xxx,yyy, )
        //TODO supprimer la fonction getSortedKeys et corriger la construction de la requête
        itt = getSortedKeys(htRec);
        while (itt.hasNext()) {
            stm.bNeedToCallSQLStatement = true;
            String strFieldName = itt.next().toString();
            if (!strFieldName.startsWith("#")) {
                int typ = stm.columnIsLOB(rsmd, strFieldName);
                if (bIsOracle && JDBCDriverInfo.isOracleXmlType(typ)) {
                    // OK we need to process according Oracle consideration

                    stm.bNeedToCallSQLStatement = true;
                    strTmp.append(strFieldName).append(" ");
                    Object value = htRec.get(strFieldName);
                    if ((value == null) || (value instanceof String && ((String) value).length() == 0)) {
                        strTmp2.append("?");
                    } else {
                        strTmp2.append(" XMLType(?) ");
                    }
                }
                else {
                    // on ajoute les noms de champ
                    strTmp.append(strFieldName).append(" ");
                    strTmp2.append("?");
                }
                if (itt.hasNext()) {
                    strTmp.append(", ");
                    strTmp2.append(", ");
                }
            }
            if (!itt.hasNext()) {
                strTmp2.append(")");
            }
        }
        strTmp.append(strTmp2.toString()); // .toString() pour assurer le fonctionnement avec la JVM 1.3.1_07
        stm.setSQLStatement(strTmp.toString());

        return stm;
    }

    private ClsOneStatement prepareStatementUpdate(String strJDBCDriverClassName, ResultSetMetaData rsmd, Hashtable<String, Object> htRec) throws Exception {
        Iterator<String> itt;
        StringBuffer strTmp = new StringBuffer();
        String strUKfield = tableDesc.getUKField();
        String strUKval = htRec.get("#ukvalue#").toString();
        boolean bIsOracle = false;
        ClsOneStatement stm = new ClsOneStatement();

        bIsOracle = new JDBCDriverInfo(strJDBCDriverClassName).isOracle();

        strTmp.append("Update ").append(getDBTable()).append(" set ");

        // Tri des clés pour corriger un bug si le terme #ukvalue# se trouve en fin de table de hash (xxx,yyy, )
        //TODO supprimer la fonction getSortedKeys et corriger la construction de la requête
        itt = getSortedKeys(htRec);
        while (itt.hasNext()) {
            // on ajoute les noms de champ
            String strFieldName = itt.next().toString();
            if (!strFieldName.startsWith("#")) {
                int typ = stm.columnIsLOB(rsmd, strFieldName);
                if (bIsOracle && JDBCDriverInfo.isOracleXmlType(typ)) {
                    // OK we need to process according Oracle consideration

                    stm.bNeedToCallSQLStatement = true;
                    Object value = htRec.get(strFieldName);
                    if ((value == null) || (value instanceof String && ((String) value).length() == 0)) {
                        strTmp.append(strFieldName).append(" = ? ");
                    } else {
                        strTmp.append(strFieldName).append(" = XMLType(?) ");
                    }
                    if (itt.hasNext()) {
                        strTmp.append(", ");
                    }
                }
                else {
                    strTmp.append(strFieldName).append(" = ? ");
                    stm.bNeedToCallSQLStatement = true;
                    if (itt.hasNext()) {
                        strTmp.append(", ");
                    }
                }
            }
            else {
                strUKval = htRec.get("#ukvalue#").toString();
            }
        }
        if (strTmp.substring(strTmp.length() - 2).compareTo(", ") == 0) {
            strTmp.delete(strTmp.length() - 2, strTmp.length());
        }
        setQuoteString();


        //ESDocRecord r = new ESDocRecord(tableDesc.getDBName(), tableDesc.getTableName(), strUKval);
        strTmp.append("Where " + strUKfield + " =  " + strQuote + strUKval + strQuote);
        stm.setSQLStatement(strTmp.toString());
        return stm;
    }
    private void setQuoteString() throws Exception {
        TableDesc tdesc = new TableDesc(strDBName, strDBTable);
        String strUKfield = tdesc.getUKField();
        String strType = tdesc.getFieldProp(strUKfield, "type");
        if (strType.equalsIgnoreCase("Numeric")) {
            strQuote = "";
        }
        else {
            strQuote = "'";
        }
    }

    public long incrementUKFieldCounter () {
        return incrementUKFieldCounterName ("-");
    }

    public long incrementUKFieldCounterName (String counterName) {
        Hashtable<String, Object> htRec;
        long       iKey;

        htRec = new Hashtable<String, Object>();
        htRec.put("CounterName", counterName);
        iKey  = incrementUKFieldCounter (htRec);

        return iKey;
    }


    /**
     * For insertion only, get the counted value defined for the table in CSCOUNT
     * and increment it
     * @param htRec Hashing of record value to insert/update
     */
    long incrementUKFieldCounter( Hashtable<String, Object> htRec ) {
        DBUtil dbSys;
        boolean initialAutoCommitState;
        long intKey;
        boolean useCounter;
        String strUniqueKeyField;
        String counterName;

        // Determine the unique key field
        if (tableDesc != null) {
            useCounter = (tableDesc.getUseCounter().equalsIgnoreCase( "yes" ));
            strUniqueKeyField = tableDesc.getUKField();
        }
        else {
            useCounter = true;
            strUniqueKeyField = null;
        }

        counterName = (String) htRec.get( "CounterName" );
        if (counterName == null || counterName.length() == 0) {
            counterName = "-";
        }

        intKey = 0;

        dbSys = null;
        initialAutoCommitState = true;
        ResultSet rs = null;
        try {
            // Open a connection only after obtained a lock, to not have 2 waiting connections
            dbSys = new DBUtil();
            initialAutoCommitState = dbSys.getAutoCommit();
            // mode transaction pour bloquer d'éventuelle autre demande
            dbSys.setAutoCommit( false );

            // Columns to include into resulset
            Vector<DBUtil.Field> resultsetFields = new Vector<DBUtil.Field>();
            resultsetFields.add( new DBUtil.Field( "MaxKey" ) );
            // Clause Where
            Vector<DBUtil.Field> whereFields = new Vector<DBUtil.Field>();
            whereFields.add( new DBUtil.Field( "DBName",      DBUtil.CMPOP_EQUAL, strDBName ) );
            whereFields.add( new DBUtil.Field( "TableName",   DBUtil.CMPOP_EQUAL, strDBTable ) );
            whereFields.add( new DBUtil.Field( "CounterName", DBUtil.CMPOP_EQUAL, counterName ) );

            String forceNewkey = (String) htRec.get( "#ukvalue#force" );
            if (forceNewkey != null) {

                long newkey = Long.parseLong( forceNewkey );

                // Update counter into CSCOUNT or create if necessary
                if (useCounter || counterName.compareTo( "-" ) != 0) {

                    // For insert
                    Vector<DBUtil.Field> insertFields = new Vector<DBUtil.Field>();
                    insertFields.addAll( whereFields );
                    insertFields.add( new DBUtil.Field( "MaxKey", newkey ) );
                    // "Select MaxKey From CSCOUNT Where DBName='" + strDBName + "' " + "and TableName='" + _strDBTable + "' and CounterName='" + counterName + "'";
                    // Returns a LockedResultSet instance, or null if empty
                    rs = dbSys.selectForUpdateOrInsertPrepareStatement( "CSCOUNT", resultsetFields, whereFields, insertFields );
                    if (rs != null) {

                        // Here the record is locked until rs is closed or autocommit is set to true
                        long current = rs.getLong( "MAXKEY" );
                        long maxkey = (newkey > current) ? newkey : current;

                        Vector<DBUtil.Field> updateFields = new Vector<DBUtil.Field>();
                        updateFields.add( new DBUtil.Field( "MaxKey", maxkey ) );
                        // "Update CSCOUNT Set MaxKey = " + newkey + " Where DBName = '" + strDBName + "' " + "and TableName = '" + _strDBTable + "' and CounterName = '" + counterName + "'";
                        dbSys.execUpdatePrepareStatement( "CSCOUNT", updateFields, whereFields );
                        // Set key to return if ok or <=
                        intKey = newkey;

                        // Release lock of "select for update"
                        DBUtil.closeRS( rs );
                        rs = null;
                    }
                }
                else {
                    intKey = newkey;
                }

                if (strUniqueKeyField != null) {
                    htRec.put( strUniqueKeyField, Long.toString( newkey ) );
                    intKey = newkey;
                }
            }
            else {
                // Update or create CSCOUNT if necessary
                if (useCounter || counterName.compareTo( "-" ) != 0) {

                    // For insert
                    Vector<DBUtil.Field> insertFields = new Vector<DBUtil.Field>();
                    insertFields.addAll( whereFields );
                    insertFields.add( new DBUtil.Field( "MaxKey", 0 ) );
                    // "select MAXKEY from CSCOUNT where DBNAME='" + strDBName + "' " + "and TABLENAME='" + _strDBTable + "' and COUNTERNAME='" + counterName + "'";
                    // Returns a LockedResultSet instance, or null if empty
                    rs = dbSys.selectForUpdateOrInsertPrepareStatement( "CSCOUNT", resultsetFields, whereFields, insertFields );
                    if (rs != null) {
                        /* Uncomment to debug
                        boolean okok = false;
                        if (! verif_lock( strDBName, _strDBTable, counterName )) {
                            clsStaticData.tra.error( "************ 1 verif_lock déjà présent : " + where_fields );
                        }
                        else {
                            okok = true;
                            remember_lock( strDBName, _strDBTable, counterName );
                        }
                        */

                        // Here the record is locked until rs is closed or autocommit is set to true
                        long maxkey = rs.getLong( "MaxKey" );
                        // Record exists
                        Vector<DBUtil.Field> updateFields = new Vector<DBUtil.Field>();
                        updateFields.add( new DBUtil.Field( "MaxKey", (maxkey + 1) ) );
                        // "update CSCOUNT set MAXKEY=" + (maxkey + 1) + " where DBNAME='" + strDBName + "' " + "and TABLENAME='" + _strDBTable + "' and COUNTERNAME='" + counterName + "'"
                        dbSys.execUpdatePrepareStatement( "CSCOUNT", updateFields, whereFields );
                        // Set key to return if ok
                        intKey = maxkey + 1;

                        // Release lock of "select for update"
                        DBUtil.closeRS( rs );
                        rs = null;

                        /* Uncomment to debug
                        if (okok) {
                            remove_lock( strDBName, _strDBTable, counterName );
                        }
                        if (! verif_lock( strDBName, _strDBTable, counterName )) {
                            clsStaticData.tra.error( "************ 2 verif_lock déjà présent : " + where_fields );
                        }
                        */
                    }

                    if (intKey == 0) {
                        throw new Exception( "*** Could not create unique key, " );
                    }

                    /* Uncomment to debug
                    if (clsStaticData.log4jDebugLevel <= Priority.DEBUG_INT) {
                        if (! verif_dkey( strDBName, _strDBTable, counterName, intKey )) {
                            throw new Exception( "*** Error created same key twice: " + intKey + " !" );
                        }
                        remember_key( strDBName, _strDBTable, counterName, intKey );
                    }
                    */

                    if (strUniqueKeyField != null) {
                        htRec.put( strUniqueKeyField, Long.toString( intKey ) );
                    }
                }
            }
            dbSys.commit();
        }
        catch (Exception e) {
            if (dbSys != null) {
                try {
                	dbSys.rollback(); 
                	} catch (SQLException e1) {
                		es.cls.core.clsStaticData.tra.error(e1.getMessage(),e1); 
                		}
            }
            intKey = 0;
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            try {
                if (dbSys != null) {
                    dbSys.setAutoCommit( initialAutoCommitState );
                }
                DBUtil.closeRS( rs );
                DBUtil.close( dbSys );
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
        }

        return intKey;
    }

    /* Uncomment to debug select for update lock
    private static TimedHashtable s_VerifLock = new TimedHashtable( 10000 );
    private static String build_verif_lock( String dbname, String tablename, String countername ) {
        StringBuffer sb = new StringBuffer();
        sb.append( dbname );
        sb.append( "|" );
        sb.append( tablename );
        sb.append( "|" );
        sb.append( countername );
        return sb.toString();
    }
    private static boolean verif_lock( String dbname, String tablename, String countername ) {
        return (s_VerifLock.get( build_verif_lock( dbname, tablename, countername ) ) == null);
    }
    private static void remember_lock( String dbname, String tablename, String countername ) {
        s_VerifLock.put( build_verif_lock( dbname, tablename, countername ), "" );
    }
    private static void remove_lock( String dbname, String tablename, String countername ) {
        s_VerifLock.remove( build_verif_lock( dbname, tablename, countername ) );
    }
    */

    /* Uncomment to debug select for update lock
    private static TimedHashtable s_VerifKeys = new TimedHashtable( 10000 );
    private static String build_verif_key( String dbname, String tablename, String countername, long dkey ) {
        StringBuffer sb = new StringBuffer();
        sb.append( dbname );
        sb.append( "|" );
        sb.append( tablename );
        sb.append( "|" );
        sb.append( countername );
        sb.append( "|" );
        sb.append( dkey );
        return sb.toString();
    }
    private static boolean verif_dkey( String dbname, String tablename, String countername, long dkey ) {
        return (dkey > 0 && s_VerifKeys.get( build_verif_key( dbname, tablename, countername, dkey ) ) == null);
    }
    private static void remember_key( String dbname, String tablename, String countername, long dkey ) {
        s_VerifKeys.put( build_verif_key( dbname, tablename, countername, dkey ), "" );
    }
    */

    private IUKValue getUKVClass( TableDesc tdesc ) {
        IUKValue objReturn = new ukvDefault( tdesc );
        String sUKVClass = clsStaticData.getCoreParamString( "UKVClass", ukvSelect.class.getName() );
        if (sUKVClass.equals( ukvSelect.class.getName() )) {
            objReturn = new ukvSelect( tdesc );
        }
        else if (sUKVClass.equals( ukvUpdSel.class.getName() )) {
            objReturn = new ukvUpdSel( tdesc );
        }
        else if (sUKVClass.equals( ukvDefault.class.getName() )) {
            objReturn = new ukvDefault( tdesc );
        }
        return objReturn;
    }

    /**
     * For each record-hash present in the vector,
     * execute an insert or update using a prepared statement
     * @param majLTI
     *
     * @return The number of insertion/upate processed
     * @throws Exception
     */
    public int execute(UpdateLinksAndFT majLTI) throws Exception {
        boolean bInsert = true;
        int nbDone = 0;
        String newKey = "";
        String oldKey = "";
        int i = 0;
        Hashtable<String, Object> htRec = null;
        Record.StructRcd infosRec = null;
        DBUtil dbSys = null;
        DBUtil dbProc = null;
        ResultSetMetaData rsmd = null;
        // Statement stmt = null;
        // ResultSet rs = null;
        errorMsg = null;
        boolean securityActivated = clsStaticData._SecurityParams.useSecRecord();
        TableDesc dsTable = null;

        // Must load the value of the param triggermanager before locking the table CSPARAMS (for
        // SQLServer) or it might cause interblock
        TriggerManager triggerManagerGlobal;
        boolean bTriggerParamExist;

        triggerManagerGlobal = new TriggerManager();
        bTriggerParamExist = triggerManagerGlobal.getValidy().booleanValue();

        try {
            if (mDbProc != null) {
                dbProc = mDbProc;
            }
            else {
                dbProc = new DBUtil(getDBName());
            }
            if (mDbSys != null) {
                dbSys = mDbSys;
            }
            else {
                dbSys = new DBUtil();
            }
            dsTable = new TableDesc(getDBName(), strDBTable);
            rsmd = dsTable.getMetaData();
            if (rsmd == null) {
                // dbSys.rsClose(rs);
                // La description des types de champs n'a pas pu être trouvée
                return 0;
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error("execute error", e);
            throw e;
        }

        PreparedStatement pstmt = null;
        ResultSet rsmax = null;
        ResultSet rsmax1 = null;
        try {
            strFirstDone = "";
            strLastTried = "";
            int iNbRcds = countRecord();
            for (i = 0; i < iNbRcds; i++) {
                infosRec = getARecordInfos(i);
                htRec = infosRec.getHtRcd();// getARecord(i);

                if (htRec.get("#ukvalue#") != null) {
                    bInsert = false;
                    if (securityActivated) {
                        if (!checkUpdateRights(dsTable, (String) htRec.get("#ukvalue#"))) {
                            if (mDbProc == null) {
                                DBUtil.close(dbProc);
                                dbProc = null;
                            }
                            if (mDbSys == null) {
                                DBUtil.close(dbSys);
                                dbSys = null;
                            }
                            // throws Exception if acces for update is denied
                            throw new ESException("CannotAccessTable", new String[] { dsTable.getTableName(), dsTable.getDBName(), "update" });
                        }
                    }
                }
                else {
                    bInsert = true;
                }
                if (bTriggerParamExist) {
                    htRec = callTriggersBefore(bInsert, infosRec);
                    infosRec.setHtRcd(htRec);
                }
                applyEncryption(htRec,dsTable);

                boolean bEsCounter = true;
                boolean bNotEsCounterIns = false;
                IUKValue objUkValueClass = null;

                if (!bInsert && htRec.size() == 1) {
                    // cas d'un control details : ajout de lien sur une notice existante sans
                    // modification de la notice
                    String sUKValue = (String) htRec.get("#ukvalue#");
                    infosRec.setUKValue(sUKValue, "M");
                    nbDone++;
                    if (strFirstDone.equals("")) {
                        strFirstDone = sUKValue;
                    }

                }
                else {
                    synchronized (this) {
                        int ival = 0;
                        // on récupère la connection
                        Connection cnx;
                        cnx = dbProc.getConnection();

                        if (dbProc.getJDBCDriverInfo().isOracle() && cnx instanceof DelegatingConnection) {
                            cnx = dbProc.getDelegateConnection();
                        }

                        // on construit le statement insert ou update suivant le besoin
                        String strSql = null;
                        ClsOneStatement stm = null;
                        if (bInsert) {
                            // incrémente CSCOUNT si nécessaire
                            // ajoute dans le Hash le champUK avec la valeur de la clé
                            // retourne le nouvelle clé
                            // insère dans CSINDEXSRC si le TI est actif
                            newKey = String.valueOf(incrementUKFieldCounter(htRec));

                            // ////////////////////////////////////////////////////////////////////////////////////////////
                            // ////////////////////////////////////////////////////////////////////////////////////////////
                            // dans le cas où il n'y a pas de compteur ES //
                            // et que la clé n'est pas forcée //
                            String strUKvalueForce = (String) htRec.get("#ukvalue#force");

                            if (strUKvalueForce == null) {
                                bEsCounter = ESARcd.isEsCounter(tableDesc, htRec); //
                                if (!bEsCounter) { //
                                    objUkValueClass = getUKVClass(tableDesc); //
                                    //bNotEsCounterIns = objUkValueClass.getTemporaryUniqueField(htRec); //
                                    bNotEsCounterIns = true;
                                } //
                            }
                            // ////////////////////////////////////////////////////////////////////////////////////////////
                            // ////////////////////////////////////////////////////////////////////////////////////////////

                            if (newKey.equals("0")) {
                                String strUKField = tableDesc.getUKField();
                                if (htRec.containsKey(strUKField)) {
                                    newKey = htRec.get(strUKField).toString();
                                    if (!tableDesc.getFieldProp(strUKField, "type").equalsIgnoreCase("Numeric")) {
                                        newKey = "'" + newKey + "'";
                                    }
                                }
                            }

                            // strSql = PrepareStringStatementInsert(htRec);
                            stm = prepareStatementInsert(dbProc.getDriverClassName(), rsmd, htRec);
                            strSql = stm.toString();// System.out.println(strSql);
                            strLastTried = newKey;
                        }	
                        else {
                            // in case of update insert the old record version
                            // into CSVERSIONS if applicable
                            if (tableDesc.getVersionCtrl().equalsIgnoreCase("yes")) {
                                String strUKvalue = (String) htRec.get("#ukvalue#");
                                Hashtable<String, Object> httest = infosRec.getHtRcdUnchecked();
                                String strVersionType = (String) httest.get("#VersionType#");
                                if (strVersionType == null) {
                                    strVersionType = "MAJ";
                                }
                                setQuoteString();
                                List<DBUtil.Field> vFields = new Vector<DBUtil.Field>();
                                if (strQuote.length() > 0){
                                    vFields.add(new DBUtil.Field(tableDesc.getUKField(), strUKvalue));
                                }else {
                                    vFields.add(new DBUtil.Field(tableDesc.getUKField(), strUKvalue, java.sql.Types.NUMERIC));
                                }
                                
                                String strWhere = tableDesc.getUKField() + " = ? ";
                                String strQry = "Select * From " + tableDesc.getDBTable() + " Where " + strWhere;
                                String strXml = dbProc.getXMLFromResultSet(tableDesc.getDBTable(), strQry, vFields, tableDesc);
                                int intDBKey = mSd.getDBKey(strDBName);
                                int intTableKey = new Integer(mSd.getTableKey(strDBName, tableDesc.getDBTable())).intValue();
                                int intVersion = 0;
                                int intVersionMin = 0;
                                int intVersionMdf = 0;
                                vFields = new Vector<DBUtil.Field>();
                                vFields.add(new DBUtil.Field("DBKey", intDBKey, java.sql.Types.NUMERIC));
                                vFields.add(new DBUtil.Field("TableKey", intTableKey, java.sql.Types.NUMERIC));
                                vFields.add(new DBUtil.Field("RecordKey", strUKvalue, java.sql.Types.NUMERIC));
                                String strQuery = "select max(DKEY) From CSVERSIONS Where DBKey = ? and TableKey = ? and RecordKey = ?";
                                rsmax1 = dbSys.execQueryPrepareStatement("CSVERSIONS", strQuery, vFields, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
                                
                                vFields = new Vector<DBUtil.Field>();
                                vFields.add(new DBUtil.Field("DBKey", intDBKey, java.sql.Types.NUMERIC));
                                vFields.add(new DBUtil.Field("TableKey", intTableKey, java.sql.Types.NUMERIC));
                                vFields.add(new DBUtil.Field("RecordKey", strUKvalue, java.sql.Types.NUMERIC));
                                strQuery = "Select Version,Version_Min,Version_Mdf From CSVERSIONS ";
                                strQuery += " Where DBKey = ?  and TableKey = ? and RecordKey = ? ";
                                if (rsmax1.next()){
                                    vFields.add(new DBUtil.Field("dkey", rsmax1.getInt(1), java.sql.Types.NUMERIC));
                                    strQuery += " and dkey = ? ";
                                }
                                DBUtil.closeRS(rsmax1);
                                rsmax1 = null;

                                rsmax = dbSys.execQueryPrepareStatement("CSVERSIONS", strQuery, vFields);
                                Vector<DBUtil.Field> previousVersion;
                                if (rsmax != null && rsmax.next()) {
                                    intVersion = rsmax.getInt("Version");
                                    intVersionMin = rsmax.getInt("Version_Min");
                                    intVersionMdf = rsmax.getInt("Version_Mdf");
                                    previousVersion = new Vector<DBUtil.Field>();
                                    previousVersion.add(new DBUtil.Field("CONTENT", strXml));

                                    strWhere = "DBKey = " + intDBKey + " and TableKey = " + intTableKey;
                                    strWhere += " and RecordKey = '" + strUKvalue + "' and Version =" + intVersion;
                                    strWhere += " and Version_Min=" + intVersionMin + " and Version_Mdf=" + intVersionMdf;
                                    dbSys.execUpdatePrepareStatement("CSVERSIONS", previousVersion, strWhere);
                                }
                                else {
                                    intVersion = 1;
                                    intVersionMin = 0;
                                    intVersionMdf = 0;
                                    previousVersion = new Vector<DBUtil.Field>();
                                    previousVersion.add(new DBUtil.Field("DBKEY", new Integer( intDBKey).toString()));
                                    previousVersion.add(new DBUtil.Field("TABLEKEY", new Integer( intTableKey).toString()));
                                    previousVersion.add(new DBUtil.Field("RECORDKEY", strUKvalue));
                                    previousVersion.add(new DBUtil.Field("VERSION", new Integer( intVersion).toString()));
                                    previousVersion.add(new DBUtil.Field( "VERSION_MIN", new Integer(intVersionMin).toString()));
                                    previousVersion.add(new DBUtil.Field( "VERSION_MDF", new Integer(intVersionMdf).toString()));
                                    previousVersion.add(new DBUtil.Field("CONTENT", strXml));
                                    dbSys.execInsertPrepareStatement("CSVERSIONS", previousVersion);
                                }
                                DBUtil.closeRS(rsmax);
                                rsmax = null;
                                if (strVersionType.equalsIgnoreCase("MIN")) {
                                    intVersionMin++;
                                    intVersionMdf = 0;
                                }
                                else if (strVersionType.equalsIgnoreCase("MDF")) {
                                    intVersionMdf++;
                                }
                                else {
                                    intVersion++;
                                    intVersionMin = 0;
                                    intVersionMdf = 0;
                                }

                                Vector<DBUtil.Field> fieldsVersion;

                                fieldsVersion = new Vector<DBUtil.Field>();
                                fieldsVersion.add(new DBUtil.Field( "DBKEY", new Integer(intDBKey).toString()));
                                fieldsVersion.add(new DBUtil.Field("TABLEKEY", new Integer( intTableKey).toString()));
                                fieldsVersion.add(new DBUtil.Field("RECORDKEY", strUKvalue));
                                fieldsVersion.add(new DBUtil.Field("VERSION", new Integer( intVersion).toString()));
                                fieldsVersion.add(new DBUtil.Field("VERSION_MIN", new Integer( intVersionMin).toString()));
                                fieldsVersion.add(new DBUtil.Field("VERSION_MDF", new Integer( intVersionMdf).toString()));
                                fieldsVersion.add(new DBUtil.Field("CREDATE", clsESDateTool.dateToIso(new Date())));
                                fieldsVersion.add(new DBUtil.Field("USERCODE", CurrentESSession.getUserCode()));
                                dbSys.execInsertPrepareStatement("CSVERSIONS", fieldsVersion);
                            }
                            // strSql = PrepareStringStatementUpdate(htRec);
                            String strUKvalue = (String) htRec.get("#ukvalue#");
                            strLastTried = strUKvalue;
                            stm = prepareStatementUpdate(dbProc.getDriverClassName(), rsmd, htRec);
                            strSql = stm.toString();
                        }
                        if (stm.needToCallSQLStatement()) {
                            int iNbUpdateFields;

                            iNbUpdateFields = htRec.size();
                            if (!bInsert) { // If we call for an update we must not take #ukvalue#
                                iNbUpdateFields--;
                            }
                            clsStaticData.tra.debug("iNbUpdateFields : " + iNbUpdateFields);

                            // on prépare le statement
                            
                            // prevent against exception for postgres databases that have version <= 8.2 : autogenerated_keys bnot supported
                            if( dbProc.getJDBCDriverInfo().isPostgreSql() && cnx.getMetaData().getDatabaseMajorVersion() <= 8 &&  cnx.getMetaData().getDatabaseMinorVersion()<2) {
                                pstmt = cnx.prepareStatement(strSql);
                            }
                            else {
                                pstmt = cnx.prepareStatement(strSql, Statement.RETURN_GENERATED_KEYS);
                            }

                            /* Sample code to use RETURN_GENERATED_KEYS
                             pstmt = cnx.prepareStatement(strSql, Statement.RETURN_GENERATED_KEYS);
                             */

                            // pour chaque élément de htCorrected on ajoute l'élément avec le type
                            // attendu
                            int j = 1;
                            Iterator<String> itt;

                            // Tri des clés pour corriger un bug si le terme #ukvalue# se trouve en
                            // fin de table de hash (xxx,yyy, )
                            // TODO supprimer la fonction getSortedKeys et corriger la construction
                            // de la requête
                            itt = getSortedKeys(htRec);
                            while (itt.hasNext()) {
                                String strFieldName = itt.next().toString();
                                Object strFieldValue = htRec.get(strFieldName);

                                if (!strFieldName.startsWith("#")) {

                                    // suivant le type de champ :
                                    stmtSetData(cnx,
                                                dbProc.getDriverClassName(),
                                                pstmt,
                                                rsmd,
                                                j,
                                                strFieldName,
                                                strFieldValue);


                                    j++;
                                }
                                else {
                                    try {
                                        // oldKey = new Integer(strFieldValue).intValue();
                                        if (strFieldName.equalsIgnoreCase("#ukvalue#")) { // !sic!!!!!
                                            oldKey = strFieldValue.toString();
                                        }
                                    }
                                    catch (Exception ex) {
                                    }
                                }
                            }
                            // on exécute le statement
                            // INFO : le driver JDBC pour SQLServer jnetdirect a un fonctionnement bizarre il ne renvoie pas d'exception
                            // lors d'un SetCharacterStream sur un champ TEXT mais à l'execute une exception concernant un problème de conversion remonte...
                            //
                            // Solution : Modifier la structure de la table passer par exemple les
                            // 'varchar' en 'nvarchar'
                            //
                            ival = pstmt.executeUpdate();


                            // ////////////////////////////////////////////////////////////////
                            // ////////////////////////////////////////////////////////////////
                            // dans le cas où il n'y a pas de compteur ES //
                            String sUKVal = null;
                            ResultSet rs = null;
                            if (bNotEsCounterIns) {
                                try {
                                    rs = pstmt.getGeneratedKeys();
                                    if (rs.next()) {
                                        sUKVal = rs.getString(1);
                                        if (dbProc.getJDBCDriverInfo().isOracle()) {
                                            DBUtil.closeRS(rs);
                                            List<DBUtil.Field> vFields = new Vector<DBUtil.Field>();
                                            vFields.add(new DBUtil.Field("rowid", sUKVal, java.sql.Types.NUMERIC));
                                            String strqry = "select " + tableDesc.getUKField() + " from " + tableDesc.getDBTable() + " where rowid = ?";
                                            rs = dbProc.execQueryPrepareStatement(tableDesc.getDBTable(), strqry, vFields);
                                            if (rs.next()) {
                                                sUKVal = rs.getString(1);
                                            }
                                        }
                                    }
                                }
                                finally {
                                    DBUtil.closeRS(rs);
                                }
                                if (sUKVal != null && sUKVal.length() > 0) {
                                    newKey = sUKVal;
                                }
                            }

                            // on ferme au plus tôt, si exception il sera fermé dans le finally
                            DBUtil.closePrepareStatement(pstmt);
                            pstmt = null;

                            if (bNotEsCounterIns && sUKVal == null) {
                                if (objUkValueClass != null) {
                                    sUKVal = objUkValueClass.getRecordKey(dbProc);
                                    if (sUKVal != null && sUKVal.length() > 0) {
                                        newKey = sUKVal;
                                    }
                                }
                            }
                            // ////////////////////////////////////////////////////////////////
                            // ////////////////////////////////////////////////////////////////

                            if (bInsert) {
                                try {
                                    if (tableDesc.getVersionCtrl().equalsIgnoreCase("yes")) {
                                        int intDBKey = mSd.getDBKey(strDBName);
                                        int intTableKey = new Integer(
                                                mSd.getTableKey(strDBName, tableDesc.getDBTable())).intValue();
                                        Vector<DBUtil.Field> fieldsVersion;

                                        fieldsVersion = new Vector<DBUtil.Field>();
                                        fieldsVersion.add(new DBUtil.Field("DBKEY", new Integer(
                                                intDBKey).toString()));
                                        fieldsVersion.add(new DBUtil.Field("TABLEKEY", new Integer(
                                                intTableKey).toString()));
                                        fieldsVersion.add(new DBUtil.Field("RECORDKEY", newKey));
                                        fieldsVersion.add(new DBUtil.Field("VERSION", "1"));
                                        fieldsVersion.add(new DBUtil.Field("VERSION_MIN", "0"));
                                        fieldsVersion.add(new DBUtil.Field("VERSION_MDF", "0"));
                                        dbSys.execInsertPrepareStatement("CSVERSIONS",
                                                                         fieldsVersion);
                                    }

                                }
                                catch (Exception e) {
                                    es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                                }

                            }

                        }
                        if (stm.hasWaitingLob()) {
                            ival = stm.updateWaitingLob(dbProc);
                        }
                        // si tout c'est bien passé on incrémente nbDone
                        nbDone += (ival != 0) ? 1 : 0;
                        // on met à jour la lable des liens, et indexation TI :
                        if (ival > 0) {
                            if (!bInsert) {
                                // adding LockManager functionnality
                                LockManager.getInstance().free(strUser,
                                                               getDBName(),
                                                               getDBTable(),
                                                               oldKey);
                            }
                            // if ((newKey > 0) || (oldKey > 0)) {
                            if ((!newKey.equals("")) || (!oldKey.equals(""))) {
                                if (strFirstDone.equals("")) {
                                    strFirstDone = (!newKey.equals("")) ? newKey : oldKey;
                                }
                                String strKey = "" + ((!newKey.equals("")) ? newKey : oldKey);
                                infosRec.setUKValue(strKey, (!newKey.equals("")) ? IncIndexManager.Operation.Insertion.getCode() : IncIndexManager.Operation.Modification.getCode());
                                IncIndexManager.Operation strOp = (!newKey.equals("")) ? IncIndexManager.Operation.Insertion : IncIndexManager.Operation.Modification;
                                majLTI.addLinksJob(tableDesc, dbProc, strKey);
                                majLTI.addTIJob(dbProc, getDBName(), getDBTable(), strKey, strOp, null);
                                addDetails1NAndLinkTiJobs(dsTable, htRec, majLTI);
                            }
                        }
                    }
                }
            }
        }
        catch (ESException e) {
            errorMsg = clsMessage.buildMessageString(e.getMsgCode(), e.getMsgArgs());
            clsStaticData.tra.error("execute error", e);
            throw e;
        }
        catch (Exception e) {
            errorMsg = e.getMessage();
            clsStaticData.tra.error("execute error", e);
            throw e;
        }
        finally {
            DBUtil.closePrepareStatement(pstmt);
            DBUtil.closeRS(rsmax);
            DBUtil.closeRS(rsmax1);

            if (mDbProc == null) {
                DBUtil.close(dbProc);
            }
            if (mDbSys == null) {
                DBUtil.close(dbSys);
            }
        }
        return nbDone;
    }

    /**
     * @param tdesc
     * @param htRec
     * @param majLTI
     * @throws Exception
     */
    private void addDetails1NAndLinkTiJobs(TableDesc tdesc, Hashtable<String, Object> htRec, UpdateLinksAndFT majLTI) throws Exception {
        if ( tdesc != null && htRec != null && htRec.size() > 0 ) {
            // Controle link associé au controle detail de type 1N
            Map<String, ControlGeneric> detailsAndLinkFields = tdesc.getDetails1NAndLinkCtrlFields();
            if (detailsAndLinkFields != null && !detailsAndLinkFields.isEmpty()) {
                // Lecture des champs liés
                for (Iterator<String> iterator = detailsAndLinkFields.keySet().iterator(); iterator.hasNext();) {
                    String linkFieldName = iterator.next();
                    ControlGeneric linkCtrl = detailsAndLinkFields.get(linkFieldName);
                    if (linkCtrl != null) {
                        String linkedKey = (String) htRec.get(linkFieldName);

                        // Ajout tâche d'indexation
                        if ( linkedKey != null && linkedKey.length() > 0) {
                           String linkedDbName = linkCtrl.getParameter("DBName");
                           String linkedTbName = linkCtrl.getParameter("TableName");
                           majLTI.addTIJob(linkedDbName, linkedTbName, linkedKey, IncIndexManager.Operation.Modification);
                        }
                    }
                }
            }
        }
    }

    private Hashtable<String, Object> callTriggersBefore(boolean bInsert, Record.StructRcd infosRec) {
        TriggerDispatcher triggerManagerbefore;

        DBUtil.Field[] updateFields = MiscTool.mapObjectToDBUtilFieldArray(infosRec.getHtRcd());
        if (bInsert) {
            triggerManagerbefore = new TriggerDispatcher(getDBName(),strDBTable,null, infosRec.getProfile());
            triggerManagerbefore.setInsert( updateFields);
        }
        else {
            triggerManagerbefore = new TriggerDispatcher(getDBName(),strDBTable,infosRec.getUKValue(), infosRec.getProfile());
            triggerManagerbefore.setUpdate( updateFields);
        }
        triggerManagerbefore.setSync(true);
        triggerManagerbefore.setBefore(true);
        triggerManagerbefore.run();
        DBUtil.Field[] flds = triggerManagerbefore.getFields();

        return MiscTool.dBUtilFieldArrayToHashtableObject( flds);
    }

    /**
     * Apply the encryption if the control encryption: exists
     * @param htRec The record field
     * @param tdesc The TableDescription
     * @throws Exception
     */
    private void applyEncryption(Hashtable<String, Object> htRec, TableDesc tdesc) throws Exception {
        if (htRec != null && tdesc != null) {
            Enumeration<String> en = htRec.keys();
            while (en.hasMoreElements()) {
                String fieldName = en.nextElement();
                if (tdesc.getFields().containsKey(fieldName)) {
                    ControlFactory ctrlFact = new ControlFactory(tdesc, fieldName);
                    ControlEncryption ctrlEncryption = ctrlFact.getEncryptionControl();
                    Object value = htRec.get(fieldName);
                    if (ctrlEncryption!=null && value instanceof String) {
                        String fieldValue = ctrlEncryption.encryptValue((String)value);
                        htRec.put(fieldName, fieldValue);
                    }
                }

            }
        }

    }
    /** @deprecated use doJob */
    public int doPrfJob(long lTime) throws Exception {
        return doJob(lTime);
    }
    /**
     * Call Objects Profile Manager to send object in each Profile/Service
     * Call BIS
     * @param lTime Time to process
     * @return Number of records send to Profiles/Services
     */
    public int doJob(long lTime) throws Exception {
        int iReturn, iNbRcds;
        Record.StructRcd infosRcd;
        prfObjectManager objMng;
        ESURI uri;
        iReturn = 0;
        iNbRcds = countRecord();
        boolean bRulesActivated = prfTools.getPRFService().getPrfRulesMode();
        for (int i = 0; i < iNbRcds; i++) {
            infosRcd = getARecordInfos(i);
            if (infosRcd.getProfile() != null && infosRcd.getUKValue() != null) {
                try {
                    if (infosRcd.getMode().equals("I") || infosRcd.getMode().equals("M")) {
                        uri = URISolver.resolve(ESDB.toURI(infosRcd.getProfile().profile().getProfileDBName(),
                                                           infosRcd.getProfile().profile().getProfileDBTable(),
                                                           infosRcd.getUKValue()));
                        objMng = new prfObjectManager(uri, infosRcd.getProfile());
                        objMng.attributes(infosRcd.getHtRcd());
                        if (infosRcd.getMode().equals("I")) {
                            objMng.doAction(prfObject.RMActions.CREATE, infosRcd.getContext(),infosRcd.getHtRcd()!=null?infosRcd.getHtRcd().toString():"","",iNbRcds==1?String.valueOf(lTime):"-1","1");
                        }
                        else if (infosRcd.getMode().equals("M")) {
                            objMng.doAction(prfObject.RMActions.MODIFY, infosRcd.getContext(),infosRcd.getHtRcd()!=null?infosRcd.getHtRcd().toString():"","",iNbRcds==1?String.valueOf(lTime):"-1","1");
                        }
                        iReturn++;
                        if (objMng!= null && objMng.getMessages().size() > 0) {
                            throw objMng.getMessages().get(0);
                        }
                    }
                }
                catch (Exception e) {
                    es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                    throw e;
                }
            } else {
                prfProfileAPI objNewProfile = null;
                if (bRulesActivated && infosRcd.getMode().equals("I")) {
                    // retrouver le profil dans les regles
                    try {
                        TableDesc tbDesc = new TableDesc(infosRcd.getDBName(),infosRcd.getTBName());
                        prfRules objPrfRules = new prfRules();
                        objNewProfile = objPrfRules.getInsertRuleProfileTarget(tbDesc,infosRcd.getUKValue());
                        if (objNewProfile != null) {
                            uri = URISolver.resolve(ESDB.toURI(infosRcd.getDBName(), infosRcd.getTBName(), infosRcd.getUKValue()));
                            objMng = new prfObjectManager(uri, objNewProfile);
                            objMng.attributes(infosRcd.getHtRcd());
                            objMng.doAction(prfObject.RMActions.CREATE, "PRF,Rules",infosRcd.getHtRcd()!=null?infosRcd.getHtRcd().toString():"","",iNbRcds==1?String.valueOf(lTime):"-1","1");
                            iReturn++;
                            if (objMng!= null && objMng.getMessages().size() > 0) {
                                throw objMng.getMessages().get(0);
                            }
                        }
                    } catch (Exception e) {
                        es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                        throw e;
                    }
                }
                // no profile
                if (objNewProfile == null) {
                    try {
                        uri = URISolver.resolve(ESDB.toURI(infosRcd.getDBName(), infosRcd.getTBName(), infosRcd.getUKValue()));
                        if (infosRcd.getMode().equals("I")) {
                            bamTools.logActionRcdCheckTableName(bamActionsDflt.CREATE, infosRcd.getContext(), infosRcd.getHtRcd() != null ? infosRcd.getHtRcd().toString() : "", "", uri, null, iNbRcds == 1 ? String.valueOf(lTime) : "-1", String.valueOf(iNbRcds));
                        }
                        else if (infosRcd.getMode().equals("M")) {
                            bamTools.logActionRcdCheckTableName(bamActionsDflt.MODIFY, infosRcd.getContext(), infosRcd.getHtRcd() != null ? infosRcd.getHtRcd().toString() : "", "", uri, null, iNbRcds == 1 ? String.valueOf(lTime) : "-1", String.valueOf(iNbRcds));
                        }
                    } catch (Exception e) {
                        es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                        throw e;
                    }
                }
            }
        }
        return iReturn;
    }

    public String getFirstKey() {
        return strFirstDone;
    }

    public String getLastTriedKey() {
        return strLastTried;
    }

    public static String stmtGetDataString (int i, int sqlType, CallableStatement stmt) throws SQLException {
        String ret = null;
        Object obj;
        obj = stmtGetData (i, sqlType, stmt);
        if (obj != null) {
            ret = obj.toString();
        }
        return ret;
    }

    public static Object stmtGetData (int i, int sqlType, CallableStatement stmt) throws SQLException {
        Object obj;

        switch (sqlType) {
           case Types.VARCHAR:
               obj = stmt.getString(i);
               break;
           case Types.NUMERIC:
               obj = stmt.getBigDecimal(i);
               break;
           case Types.INTEGER:
               obj = new Integer(stmt.getInt(i));
               break;
           case Types.BOOLEAN:
               obj = new Boolean (stmt.getBoolean(i));
               break;
           case Types.BIT:
               obj = new Boolean(stmt.getBoolean(i));
               break;
           default:
               obj = stmt.getString(i);
               break;
        }
        return obj;
    }

    /**
     * Processing the statement, set the given field value according
     * to SQL type found in the metadata
     *
     * @param cnx The connection
     * @param strJDBCDriverClassName
     * @param pstmt The prepared statement
     * @param rsmd Metadata (give acces to SQL type of field)
     * @param j Position of field to insert
     * @param strName Name of field
     * @param strValue Value
     * @return false if SQLException
     */
    public boolean stmtSetData(Connection cnx, String strJDBCDriverClassName, PreparedStatement pstmt, ResultSetMetaData rsmd, int j, String strName, Object  strValue) {
        int count = 0;
        int i = 0;
        int pos = -1;
        boolean bRet = true;

        JDBCDriverInfo jdbcDriverInfo;

        jdbcDriverInfo = new JDBCDriverInfo(strJDBCDriverClassName);

        try {

            count = rsmd.getColumnCount();
            // first : GetColumnIndex
            for (i = 1; (i <= count) && (pos < 0); i++) {
                if (rsmd.getColumnName(i).compareToIgnoreCase(strName) == 0) {
                    pos = i;
                }
            }

            int   type;
            String colTypeName;
            if (pos >= 0) {
                colTypeName = rsmd.getColumnTypeName(pos);
                type = rsmd.getColumnType(pos);

                if (jdbcDriverInfo.isOracle() && type == oracle.jdbc.OracleTypes.OTHER) {
                    if (colTypeName.equalsIgnoreCase("FLOAT")) {
                        type = Types.FLOAT;
                    }
                }
                if (jdbcDriverInfo.isPostgreSql() && colTypeName.equalsIgnoreCase("bool") && type == Types.BIT) {
                    type = Types.BOOLEAN;
                }
            }
            else {
                type          = Types.VARCHAR;
                colTypeName = "VARCHAR";

            }
                stmtSetData(cnx, jdbcDriverInfo, pstmt, j, strValue, type, colTypeName);
            }
        catch (SQLException e) {
            clsStaticData.tra.error("execute error (" + strName + " = " + strValue +")", e);
            bRet = false;
        }
        return bRet;
    }

    /**
     * Processing the statement, set the given field value according
     * to SQL type found in the metadata.
     * Can be called for a table which is not declared under EverSuite.
     * col_type_name can be null
     *
     * @param cnx The connection
     * @param jdbcDriverInfo Native database info
     * @param pstmt The prepared statement
     * @param j Position of field into the request, to insert the value
     * @param value Object value
     * @param type Type of the column, one of java.sql.Types
     * @param colTypeName Name of the native database type, can be null
     * @throws SQLException
     */
    public static void stmtSetData(Connection cnx, JDBCDriverInfo jdbcDriverInfo, PreparedStatement pstmt, int j, Object value, int type, String colTypeName) throws SQLException {

        String strValue = null;
        boolean processOK = false;

        boolean bIsSQLServer = false;
        boolean bIsMySQL = false;
        boolean bIsOracle = false;

        if (jdbcDriverInfo.isSqlServer()) {
            bIsSQLServer = true;
        }
        if (jdbcDriverInfo.isMySql()) {
            bIsMySQL = true;
        }
        if (jdbcDriverInfo.isOracle()) {
            bIsOracle = true;
        }

        /*
         * pb : quand on veut vider un champ : si le champ concerné à une contrainte de type
         * foreign_key, alors le mettre à "" dans le cas d'un varchar ne convient pas car ladite
         * contrainte n'est plus respectée. Donc quelque soit le type du champ, une valeur reçue égale à ""
         * entraine un setNull();
         */
        if ((value == null) || (value instanceof String && ((String) value).length() == 0)) {
            if (bIsSQLServer && type == JDBCDriverInfo.N_VARCHAR_TYPE) {
                pstmt.setNull(j, Types.VARCHAR);
            }
            else if (bIsOracle && JDBCDriverInfo.isOracleXmlType(type)) {
                pstmt.setNull(j, OracleTypes.VARCHAR);
            }
            else {
                pstmt.setNull(j, type);
            }
            processOK = true;
        }
        else {
            strValue = value.toString();
        }

        // ==========================================================================
        // Specific to each database
        if (!processOK) {
            // ------ MySQL
            if (bIsMySQL) {
                switch (type) {
                    case Types.LONGVARBINARY :
                    case Types.LONGVARCHAR :
                    case Types.VARCHAR :
                        try {
                            pstmt.setString(j, strValue);
                        }
                        catch (Exception e) {
                            pstmt.setCharacterStream(j, new StringReader(strValue), strValue.length());
                        }
                        processOK = true;
                        break;
                }
            }
            // ------ SQLServer
            if (bIsSQLServer) {
                if (colTypeName != null) {
                    if ((colTypeName.compareToIgnoreCase("NVARCHAR") == 0) || (colTypeName.compareToIgnoreCase("NCHAR") == 0)
                            || (colTypeName.compareToIgnoreCase("NTEXT") == 0)) {
                        try {
                            pstmt.setCharacterStream(j, new StringReader(strValue), strValue.length());
                        }
                        catch (Exception e) {
                            pstmt.setString(j, strValue);
                        }
                        processOK = true;
                    }
                    else if ((colTypeName.compareToIgnoreCase("VARCHAR") == 0) || (colTypeName.compareToIgnoreCase("CHAR") == 0)
                            || (colTypeName.compareToIgnoreCase("TEXT") == 0)) {
                        try {
                            pstmt.setString(j, strValue);
                        }
                        catch (Exception e) {
                        }
                        processOK = true;
                    }
                }
                else if (type == Types.BIT) {
                    try {
                        int val = 0;
                        try {
                            val = Integer.parseInt(strValue);
                        }
                        catch (NumberFormatException e) {
                        }
                        pstmt.setInt(j, val);
                        processOK = true;
                    }
                    catch (Exception e) {
                    }
                }
            }
            // ------ Oracle
            if (bIsOracle) {
                if (cnx instanceof DelegatingConnection) {
                    cnx = ((DelegatingConnection)cnx).getInnermostDelegate();
                }
                switch (type) {
                    case Types.OTHER :
                    case Types.CLOB :
                        // XMLType Update
                        CLOB tempClob = null;

                        try {

                            tempClob = CLOB.createTemporary(cnx, true, CLOB.DURATION_SESSION);
                            // Open the temporary CLOB in readwrite mode to enable writing
                            tempClob.open(CLOB.MODE_READWRITE);
                            // Get the output stream to write
                            Writer tempClobWriter = tempClob.setCharacterStream(0L);//getCharacterOutputStream();
                            // Write the data into the temporary CLOB
                            tempClobWriter.write(strValue);

                            // Flush and close the stream
                            tempClobWriter.flush();
                            tempClobWriter.close();

                            // Close the temporary CLOB
                            tempClob.close();
                        }
                        catch (SQLException sqlexp) {
                            sqlexp.printStackTrace();
                            tempClob.freeTemporary();
                        }
                        catch (Exception exp) {
                            exp.printStackTrace();
                            tempClob.freeTemporary();
                        }
                        pstmt.setObject(j, tempClob);
                        processOK = true;
                        break;
                    case Types.SQLXML:
                        //XMLType
                        XMLType poXML = XMLType.createXML(cnx, strValue);
                        // now bind the string..
                        pstmt.setObject(j,poXML);
                        processOK = true;
                        break;
                    case Types.BLOB :
                        BLOB tempBlob = null;
                        OutputStream outputStream = null;
                        InputStream inputStream = null;
                        try {
                            tempBlob = BLOB.createTemporary(cnx, true, BLOB.DURATION_SESSION);
                            // Get the output stream to write
                            outputStream = tempBlob.setBinaryStream(0L);

                            if (value instanceof byte[]) {
                                inputStream = new ByteArrayInputStream( (byte[])value );
                            }
                            else {
                                inputStream = new ByteArrayInputStream( strValue.getBytes() );
                            }
                            byte[] buffer = new byte[tempBlob.getBufferSize()];
                            int byteread = 0;
                            while ((byteread = inputStream.read(buffer)) != -1) {
                                outputStream.write(buffer, 0, byteread);
                            }
                            outputStream.flush();
                        }
                        catch (SQLException sqlexp) {
                            sqlexp.printStackTrace();
                            tempBlob.freeTemporary();
                        }
                        catch (Exception exp) {
                            exp.printStackTrace();
                            tempBlob.freeTemporary();
                        }
                        finally {
                            Cleaner.close( inputStream );
                            if (tempBlob != null) {
                                try {tempBlob.close();} catch (Exception e) {}
                            }
                        }
                        pstmt.setObject(j, tempBlob);
                        processOK = true;
                        break;
                }
            }
        }

        // ==========================================================================
        // For all databases
        if (!processOK) {

            switch (type) {
                /*
                 * TEST case -8:case -9:case -10: //NCHAR as type -8, //NVARCHAR as type -9, //NTEXT
                 * as -10 try { pstmt.setCharacterStream(j, new StringReader(strValue),
                 * strValue.length()); } catch (Exception e) { pstmt.setString(j, strValue); }
                 */
                case Types.DATE :
                    if (value instanceof java.util.Date) {
                        java.util.Date date = (java.util.Date) value;
                        java.sql.Date sqldate = new java.sql.Date(date.getTime());
                        pstmt.setDate(j, sqldate);
                    }
                    else if (value instanceof java.sql.Date) {
                        pstmt.setDate(j, (java.sql.Date) value);
                    }
                    else {
                        java.sql.Date da;
                        try {
                            da = java.sql.Date.valueOf(strValue);
                            pstmt.setDate(j, da);
                            break;
                        }
                        catch (Exception ex) {
                        }
                        try {
                            da = mDato.StringXDFToDate(strValue, clsStaticData.dfIDF);
                            pstmt.setDate(j, da);
                            break;
                        }
                        catch (Exception ex) {
                        }
                        try {
                            da = mDato.StringXDFToDate(strValue, clsStaticData.dfITF);
                            pstmt.setDate(j, da);
                            break;
                        }
                        catch (Exception ex) {
                        }
                        try {
                            da = mDato.StringXDFToDate(strValue, clsStaticData.dfSQL);
                            pstmt.setDate(j, da);
                            break;
                        }
                        catch (Exception ex) {
                        }
                    }
                    break;

                case Types.TIME :
                    if (value instanceof java.util.Date) {
                        java.util.Date date = (java.util.Date) value;
                        java.sql.Time sqlTime = new java.sql.Time(date.getTime());
                        pstmt.setTime(j, sqlTime);
                    }
                    else if (value instanceof java.sql.Time) {
                        pstmt.setTime(j, (java.sql.Time) value);
                        break;
                    }
                    else {
                        java.sql.Time ti;
                        try {
                            ti = java.sql.Time.valueOf(strValue);
                            pstmt.setTime(j, ti);
                            break;
                        }
                        catch (Exception ex) {
                        }
                        try {
                            ti = mDato.StringXDFToTime(strValue, clsStaticData.dfIDF);
                            pstmt.setTime(j, ti);
                            break;
                        }
                        catch (Exception ex) {
                        }
                        try {
                            ti = mDato.StringXDFToTime(strValue, clsStaticData.dfITF);
                            pstmt.setTime(j, ti);
                            break;
                        }
                        catch (Exception ex) {
                        }
                        try {
                            ti = mDato.StringXDFToTime(strValue, clsStaticData.dfSQL);
                            pstmt.setTime(j, ti);
                            break;
                        }
                        catch (Exception ex) {
                        }
                    }
                    break;

                case Types.TIMESTAMP :
                    if (value instanceof java.util.Date) {
                        java.util.Date date = (java.util.Date) value;
                        java.sql.Timestamp sqltimestamp = new java.sql.Timestamp(date.getTime());
                        //since SQLServer accuracy for timestamp is below millisecond
                        //we 'cut' millisecond information
                        //then precision remains to tenth of millisecond
                        clsESDateTool.removeMillisecondUnits( sqltimestamp);
                        pstmt.setTimestamp(j, sqltimestamp);
                    }
                    else if (value instanceof java.sql.Timestamp) {
                        //since SQLServer accuracy for timestamp is below millisecond
                        //we 'cut' millisecond information
                        //then precision remains to tenth of millisecond
                        clsESDateTool.removeMillisecondUnits((java.sql.Timestamp)value);
                        pstmt.setTimestamp(j, (java.sql.Timestamp) value);
                        break;
                    }
                    else {
                        java.sql.Timestamp ts;
                        try {
                            ts = java.sql.Timestamp.valueOf(strValue);
                            pstmt.setTimestamp(j, ts);
                            break;
                        }
                        catch (Exception ex) {
                        }
                        try {
                            ts = mDato.StringXDFToTimestamp(strValue, new SimpleDateFormat("yyyyMMddHHmmss"));
                            pstmt.setTimestamp(j, ts);
                            break;
                        }
                        catch (Exception ex) {
                        }
                        try {
                            ts = mDato.StringXDFToTimestamp(strValue, clsStaticData.dfIDF);
                            //since SQLServer accuracy for timestamp is below millisecond
                            //we 'cut' millisecond information
                            //then precision remains to tenth of millisecond
                            clsESDateTool.removeMillisecondUnits(ts);
                            pstmt.setTimestamp(j, ts);
                            break;
                        }
                        catch (Exception ex) {
                        }
                        try {
                            ts = mDato.StringXDFToTimestamp(strValue, clsStaticData.dfITF);
                            //since SQLServer accuracy for timestamp is below millisecond
                            //we 'cut' millisecond information
                            //then precision remains to tenth of millisecond
                            clsESDateTool.removeMillisecondUnits(ts);
                            pstmt.setTimestamp(j, ts);
                            break;
                        }
                        catch (Exception ex) {
                        }
                        try {
                            ts = mDato.StringXDFToTimestamp(strValue, clsStaticData.dfSQL);
                            //since SQLServer accuracy for timestamp is below millisecond
                            //we 'cut' millisecond information
                            //then precision remains to tenth of millisecond
                            clsESDateTool.removeMillisecondUnits(ts);
                            pstmt.setTimestamp(j, ts);
                            break;
                        }
                        catch (Exception ex) {
                        }
                    }
                    break;

                case Types.DOUBLE :
                case Types.FLOAT :
                    if (value instanceof java.lang.Double) {
                        pstmt.setDouble(j, ((Double) value).doubleValue());
                    }
                    else {
                        try {
                            pstmt.setDouble(j, (new Double(strValue).doubleValue()));
                        }
                        catch (NumberFormatException e) {
                          //Try to set String value for troncature for exemple (125%)
                            pstmt.setString(j, strValue);
                        }
                    }
                    break;

                case Types.REAL :
                    if (value instanceof java.lang.Float) {
                        pstmt.setFloat(j, ((Float) value).floatValue());
                    }
                    else {
                        try {
                            pstmt.setFloat(j, (new Float(strValue).floatValue()));
                        }
                        catch (NumberFormatException e) {
                          //Try to set String value for troncature for exemple (125%)
                            pstmt.setString(j, strValue);
                        }
                    }
                    break;

                case Types.BIGINT :
                    if (value instanceof java.lang.Long) {
                        pstmt.setLong(j, ((Long) value).longValue());
                    }
                    else {
                        try {
                            pstmt.setLong(j, (new Long(strValue).longValue()));
                        }
                        catch (NumberFormatException e) {
                          //Try to set String value for troncature for exemple (125%)
                            pstmt.setString(j, strValue);
                        }
                    }
                    break;

                case Types.INTEGER :
                    if (value instanceof java.lang.Integer) {
                        pstmt.setInt(j, ((Integer) value).intValue());
                    }
                    else {
                        try {
                            pstmt.setInt(j, (new Integer(strValue).intValue()));
                        }
                        catch (NumberFormatException e) {
                          //Try to set String value for troncature for exemple (125%)
                            pstmt.setString(j, strValue);
                        }
                    }
                    break;

                case Types.SMALLINT :
                    if (value instanceof java.lang.Short) {
                        pstmt.setShort(j, ((Short) value).shortValue());
                    }
                    else {
                        try {
                            pstmt.setShort(j, (new Integer(strValue).shortValue()));
                        }
                        catch (NumberFormatException e) {
                          //Try to set String value for troncature for exemple (125%)
                            pstmt.setString(j, strValue);
                        }
                    }
                    break;

                case Types.TINYINT :
                    if (value instanceof java.lang.Byte) {
                        pstmt.setByte(j, ((Byte) value).byteValue());
                    }
                    else {
                        try {
                            pstmt.setByte(j, (new Integer(strValue).byteValue()));
                        }
                        catch (NumberFormatException e) {
                          //Try to set String value for troncature for exemple (125%)
                            pstmt.setString(j, strValue);
                        }
                    }
                    break;

                case Types.BOOLEAN :
                    if (value instanceof java.lang.Boolean) {
                        pstmt.setBoolean(j, ((Boolean) value).booleanValue());
                    }
                    else {
                        if (strValue.equalsIgnoreCase("1") || strValue.equalsIgnoreCase("t")) {
                            pstmt.setBoolean(j, new Boolean(true));
                        } else {
                            pstmt.setBoolean(j, new Boolean(strValue));
                        }
                    }
                    break;
                case Types.NUMERIC :
                case Types.DECIMAL :
                    if (value instanceof java.math.BigDecimal) {
                        pstmt.setBigDecimal(j, (BigDecimal) value);
                    }
                    else {
                        try {
                        BigDecimal bd = new BigDecimal(strValue);
                        pstmt.setBigDecimal(j, bd);
                        }
                        catch (NumberFormatException e) {
                            //Try to set String value for troncature for exemple (125%)
                            pstmt.setString(j, strValue);
                        }
                    }
                    break;

                case Types.LONGVARBINARY :
                case Types.VARBINARY :
                case Types.BINARY :
                case Types.BLOB :
                    if (value instanceof byte[]) {
                        pstmt.setBytes(j, (byte[]) value);
                        break;
                    }
                    // If not a byte[] object, fall into the default processing for the String value
                    //$FALL-THROUGH$
                case Types.JAVA_OBJECT :
                case Types.LONGVARCHAR :
                case Types.CLOB :
                case Types.VARCHAR :




                case Types.OTHER :
                case Types.ARRAY :
                case Types.BIT :
                case Types.CHAR :
                case Types.DISTINCT :
                case Types.NULL :
                case Types.REF :
                case Types.STRUCT :
                default :
                    try {
                        pstmt.setCharacterStream(j, new StringReader(strValue), strValue.length());
                    }
                    catch (Exception e) {
                        pstmt.setString(j, strValue);
                    }
                    break;
            }
        }
    }

    /**
     * Simple constructor of the inner class
     *
     * used to store LOB to database (Oracle Only)
     */
    class ClsOneStatement {
        private String          strSQLStatement         = "";
        public static final int TYP_CLOB                = 1;
        public static final int TYP_BLOB                = 2;
        private Vector<Object>  lobs                    = null;
        public boolean          bNeedToCallSQLStatement = false;
        private String          tableName               = null;
        private String          uKFieldName             = null;
        private String          uKFieldVal              = null;

        public ClsOneStatement() {
        	
        }

        /**
         * @param strTableName
         * @param strUKFieldName
         * @param strUKFieldVal
         * @param type TYPE_CLOB, TYPE_BLOB
         * @param strLOBName Name of field CLOB/BLOB
         * @param strLOBval New value of field CLOB/BLOB
         */
        public void addLob(String strTableName, String strUKFieldName, String strUKFieldVal, int type, String strLOBName, String strLOBval) {
            if (lobs == null) {
                lobs = new Vector<Object>();
            }
            tableName = strTableName;
            uKFieldName = strUKFieldName;
            uKFieldVal = strUKFieldVal;
            lobs.add(new Integer(type));
            lobs.add(strLOBName);
            lobs.add(strLOBval);
        }
        /**
         *
         * @return true if a lob is waiting
         */
        public boolean hasWaitingLob() {
            boolean bRet = false;
            if ((lobs != null) && (!lobs.isEmpty()))
                bRet = true;
            return bRet;
        }
        /**
         * Check if it necessery to do first SQL call<br/>
         * i.e. there is other fields to insert/update except of
         * LOB ones
         *
         * @return true if first SQL call needed
         */
        public boolean needToCallSQLStatement() {
            return bNeedToCallSQLStatement;
        }
        /**
         *
         * @return The encapsulated SQL statement
         */
        public String toString() {
            return strSQLStatement;
        }
        /**
         * @param strSQL
         */
        public void setSQLStatement(String strSQL) {
            strSQLStatement = strSQL;
        }
        /**
         * Test from a ResultsetMetadata if one column type is CLOB or BLOB
         * @param rsmd Result set meta data
         * @param strColName Name of the column
         * @return clsOneStatement.TYP_BLOB or clsOneStatement.TYP_CLOB or 0
         */
        public int columnIsLOB(ResultSetMetaData rsmd, String strColName) {
            int iRet = 0;
            boolean bFound = false;
            try {
                int count = rsmd.getColumnCount();
                // first : GetColumnIndex
                for (int i = 1; (i <= count) && (!bFound); i++) {
                    if (rsmd.getColumnName(i).compareToIgnoreCase(strColName) == 0) {
                        bFound = true;
                        int t = rsmd.getColumnType(i);
                        if (t == Types.BLOB) {
                            iRet = TYP_BLOB;
                        }
                        else if (t == Types.CLOB) {
                            iRet = TYP_CLOB;
                        }
                        else if (t == oracle.jdbc.OracleTypes.OPAQUE) {
                            iRet = oracle.jdbc.OracleTypes.OPAQUE;
                        }
                        else if (t == oracle.jdbc.OracleTypes.OTHER) {
                            iRet = oracle.jdbc.OracleTypes.OTHER;
                        }
                    }
                }
            }
            catch (SQLException e) {
                // simply return
            }
            return iRet;
        }
        /**
         * Update LOB field in database like Oracle's way
         * @param dbProc
         * @return work state: 1=ok, 0=error
         */
        public int updateWaitingLob(DBUtil dbProc) {
            int iret = 0;
            int nbLobs = 0;
            String strQry = null;
            if ((lobs == null) || (lobs.isEmpty())) {
                return 0;
            }
            nbLobs = lobs.size() / 3;
            strQry = "select ";
            for (int i = 0; i < nbLobs; i++) {
                // le nom
                if (i > 0) {
                    strQry += ", ";
                }
                strQry += (String) lobs.get((i * 3) + 1);
            }
            
            ResultSet rs = null;
            ResultSet rset = null;
            List<DBUtil.Field> vFields = null;
            try {
                if (uKFieldVal.length() == 0) {
                    rs = dbProc.execQueryPrepareStatement(tableName, "select max(" + uKFieldName + ") from " + tableName, (ArrayList<DBUtil.Field>)null);
                    if (rs.next()) {
                        uKFieldVal = rs.getString(1);
                    }
                }

                vFields = new Vector<DBUtil.Field>();
                if (tableDesc.isNumeric(uKFieldName)) {
                    vFields.add(new DBUtil.Field(uKFieldName, uKFieldVal, java.sql.Types.NUMERIC));
                }
                else {
                    vFields.add(new DBUtil.Field(uKFieldName, uKFieldVal));
                }

                strQry += " from " + tableName + " where " + uKFieldName + " = ?";

                rset = dbProc.execQueryPrepareStatement(tableName, strQry, vFields);
                if (rset.next()) {
                    iret = 1;
                    for (int i = 0; i < nbLobs; i++) { // ARU may be never call, obosolete code ??????
                        int type = ((Integer) lobs.get(i * 3)).intValue();
                        if (type == TYP_BLOB) {
                            OutputStream ostream;
                            InputStream istream;
                            // Get the BLOB locator from the table

                            BLOB blob = ((OracleResultSet) (((DelegatingResultSet) rset).getInnermostDelegate())).getBLOB(i + 1);
                            // write the array of character data to a CLOB
                            ostream = blob.setBinaryStream(0L);// getBinaryOutputStream();
                            String strDa = (String) lobs.get((i * 3) + 2);
                            istream = new ByteArrayInputStream(strDa.getBytes());
                            byte[] buffer = new byte[1024];
                            int length = 0;
                            // Use the read() method to read the GIF file to the byte
                            // array buffer, then use the write() method to write it to
                            // the BLOB.
                            while ((length = istream.read(buffer)) != -1)
                                ostream.write(buffer, 0, length);
                            // Close the inputstream and outputstream
                            istream.close();
                            ostream.close();
                        }
                        else if (type == TYP_CLOB) {
                            java.io.Writer writer = null;
                            // Get the CLOB locator from the table
                            CLOB clob = ((OracleResultSet) (((DelegatingResultSet) rset).getInnermostDelegate())).getCLOB(i + 1);

                            // write the array of character data to a CLOB
                            writer = clob.setCharacterStream(0L);//getCharacterOutputStream();
                            writer.write((String) lobs.get((i * 3) + 2));
                            writer.flush();
                            writer.close();
                        }
                    }
                }
            }
            catch (Exception e) {
                clsStaticData.tra.error("updateWaitingLob error", e);
                iret = 0;
            } finally {
                DBUtil.closeRS(rset);
            }
            return iret;
        }
    }

    /**
     * Check access rights for the current read record
     *
       * @param params  The Servlet params object
       * @param tdesc   The TableDesc object used to read the DBTable name and the table name
       * @param rs      The ResultSet object used to read the unique key value
       * @param strMode The access mode (query, update, delete, etc...)
       *
     * @throws SQLException
     * @throws Exception
     */
    private boolean checkUpdateRights(TableDesc tdesc, String strKey) throws Exception {
        HashtableParams ht = new HashtableParams();
        // ht.put("Service", "core-record");
        String strURI = "esdb://" + tdesc.getDBName() + "/" + tdesc.getDBTable() + "/" + strKey;
        Policy policy = new Policy(ht);
        policy.setUri(strURI);
        policy.setActorType("user");
        policy.setActorName(strUser);
        policy.setService(sServicePolicy);
        return policy.canAccess(sActionPolicy);
    }

    /**
     * Set the bus Hashtable object and the user code private field
     * @param htParams    The bus Hashtable object
     */
    public void setParams(HashtableParams htParams) {
        this.htParams = htParams;
        strUser = getSessionValue("usercode", clsStaticData.getGuestUserCode());
    }

    /**
     * Mettre à jour les informations pour Policy
     * @param sServicePolicyArg Service Policy
     * @param sActionPolicyArg Action Policy
     */
    public void setPolicyArg(String sServicePolicyArg, String sActionPolicyArg) {
        sServicePolicy = sServicePolicyArg;
        sActionPolicy = sActionPolicyArg;
    }

    /**
     * Do job on commit
     * @param lTime time
     */
    public void doJobOnCommit(Long lTime) throws Exception {
    	doJob(lTime.longValue());
    	TriggerDispatcher.handleAction(null, vctRecords);
    }
}
