package es.cls.core.tools.lock;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Vector;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.sqlabstract.SQLTable;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.lock.DBStore.Connections;


/**
 *  Table to remember shared/exclusive locks.<br/>
 *  One locks can be used by more than one webapp.<br/>
 *  <br/>
 *  Table columns:<br/>
        JobName VARCHAR : Name of job<br/>
        JobXML  TEXT    : XML definition of the job
 *
 * </br>
 * $Revision: 1.18 $ </br>
 * $Date: 2015/09/08 15:37:35 $
 */
final class DBTable extends SQLTable {


    private static final String TABLENAME = "CSSELOCK";
    private static final String TABLEID = TABLENAME;
    
    private static final String COL_DKEY        = "DKey";
    private static final String COL_RESOURCEID  = "ResourceId";
    private static final String COL_LOCKMODE    = "LockMode";   // E/S/P for Exclusive/Shared/PreviousExclusive
    private static final String COL_SHAREID     = "ShareId";    // See comment below
    private static final String COL_USERCODE    = "UserCode";
    private static final String COL_CREATEDATE  = "CreateDate";
    private static final String COL_EXPIREDATE  = "ExpireDate";
    private static final String COL_OWNERWEBAPP = "OwnerWebApp";
    private static final String COL_OWNERINFO   = "OwnerInfo";
    
    // The column COL_SHAREID is part of a unique multi-index.
    // Due to this :
    // - Exclusive locks do not use COL_SHAREID value, but must be always SAME_VALUE when
    //   to avoid a same lock inserted twice. Once the exclusive lock exists into the table,
    //   its value may be changed. For example to SURVIVE_RESTART.
    // - To allow multiple shared locks insertion for a same resource, it is necessary that
    //   COL_SHAREID has a unique value. For example its dkey does the job.

    // Definitions for COL_SHAREID
    private static final long SAME_VALUE = -1;
    private static final long SURVIVE_RESTART = -2;

    /**
     *  Class used to return information to method caller.
     *
     */
    private static class Record extends LockStore.LockInfo {
        
        protected Record( long lockid, String resourceid, String lockmode, String usercode, Timestamp creationdate, Timestamp expiredate, String ownerwebapp, String ownerinfo ) {
            super( lockid, resourceid, lockmode, usercode, creationdate, expiredate, ownerwebapp, ownerinfo );
        }
    }

    
    //------------------------------------------
    //      Constructors
    
    protected DBTable( String dbname ) throws Exception {
        super( dbname, TABLENAME, TABLEID );
    }
    
    
    //------------------------------------------
    //      Writing locks
    
    protected long insertLock( Connections conn, String resourceid, String lockmode, Timestamp expiredate, String ownerinfo ) throws Exception {
        DBUtil dbutil = conn.getDButil(this);
        
        // New dkey
        Long dkey = new Long( conn.obtainNewKey( this ) );
        
        // Record information
        Vector<DBUtil.Field> fields = new Vector<DBUtil.Field>();
        fields.add( new DBUtil.Field( COL_DKEY       , dkey ) );
        fields.add( new DBUtil.Field( COL_RESOURCEID , resourceid ) );
        fields.add( new DBUtil.Field( COL_LOCKMODE   , lockmode ) );
        fields.add( new DBUtil.Field( COL_SHAREID    , lockmode.equalsIgnoreCase("e") ? new Long(SAME_VALUE) : dkey ) ); // NO_VALUE for unique index
        fields.add( new DBUtil.Field( COL_USERCODE   , CurrentESSession.getUserCode() ) );
        fields.add( new DBUtil.Field( COL_CREATEDATE , new Timestamp( System.currentTimeMillis() ) ) );
        fields.add( new DBUtil.Field( COL_EXPIREDATE , expiredate ) );
        fields.add( new DBUtil.Field( COL_OWNERWEBAPP, clsStaticData.getESWebAppName() ) );
        fields.add( new DBUtil.Field( COL_OWNERINFO  , ownerinfo ) );
        insertRecord( dbutil, fields );
        
        return dkey.longValue();
    }
    
    protected void updateLock( Connections conn, long dkey, Timestamp expiredate ) throws Exception {
        DBUtil dbutil = conn.getDButil(this);
        
        // Record information
        Vector<DBUtil.Field> fields = new Vector<DBUtil.Field>();
        fields.add( new DBUtil.Field( COL_EXPIREDATE, expiredate ) );
        updateRecord( dbutil, fields, COL_DKEY + "='" + dkey + "'" );
    }
    
    protected void updateLock( Connections conn, long dkey, String lockmode ) throws Exception {
        DBUtil dbutil = conn.getDButil(this);
        
        // Record information
        Vector<DBUtil.Field> fields = new Vector<DBUtil.Field>();
        fields.add( new DBUtil.Field( COL_LOCKMODE, lockmode ) );
        updateRecord( dbutil, fields, COL_DKEY + "='" + dkey + "'" );
    }

    protected void updateLockOwner( Connections conn, long dkey, String ownerinfo ) throws Exception {
        DBUtil dbutil = conn.getDButil(this);
        
        // Record information
        Vector<DBUtil.Field> fields = new Vector<DBUtil.Field>();
        fields.add( new DBUtil.Field( COL_OWNERINFO, ownerinfo ) );
        updateRecord( dbutil, fields, COL_DKEY + "='" + dkey + "'" );
    }
    
    /**
     * This must be called only for exclusive locks, which does not use COL_SHAREID value.<br/>
     * Because of unique index with COL_SHAREID, to allow multiple shared locks for a same
     *  resource, it is necessary that COL_SHAREID has a unique value. For example its dkey.
     * @param conn
     * @param dkey
     * @throws Exception
     */
    protected void updateLockExclusiveSurviveRestart( Connections conn, long dkey ) throws Exception {
        DBUtil dbutil = conn.getDButil(this);
        
        // Record information
        Vector<DBUtil.Field> fields = new Vector<DBUtil.Field>();
        fields.add( new DBUtil.Field( COL_SHAREID, new Long(SURVIVE_RESTART) ) );
        updateRecord( dbutil, fields, COL_DKEY + "='" + dkey + "'" );
    }
    
    //------------------------------------------
    //      retreiving locks

    public HashMap<String, LockStore.LockInfo[]> askForLocks( Connections conn, LockStore.LockInfo[] lockinfoArray ) throws Exception {
        // Evitation de les varninges
        Object dummy = lockinfoArray;
        lockinfoArray = (LockStore.LockInfo[])dummy;
        dummy = conn;
        conn = (Connections)dummy;
        return null;
    }
    
    protected LockStore.LockInfo[] getLocks( Connections conn ) throws Exception {
        
        return getLocks( conn, null, null, null, null );
    }

    protected LockStore.LockInfo getLock( Connections conn, long dkey ) throws Exception {
        LockStore.LockInfo result = null;
        
        String sqlrequest = "select * from " + getTableName() + " where " + COL_DKEY + "=?";
        Vector<DBUtil.Field> fields = new Vector<DBUtil.Field>();
        fields.add( new DBUtil.Field( COL_DKEY, new Long(dkey) ) );
        DBTable.Record[] recs = doSearch( conn, sqlrequest, fields );
        if (recs.length > 0) {
            result = recs[0];
        }
        
        return result;
    }

    protected LockStore.LockInfo[] getLocks( Connections conn, Timestamp fromdate, Timestamp todate ) throws Exception {

        StringBuffer sqlrequest = new StringBuffer();
        Vector<DBUtil.Field> fields = new Vector<DBUtil.Field>();
        
        sqlrequest.append( "select * from " );
        sqlrequest.append( getTableName() );
        sqlrequest.append( " where " );
        
        sqlrequest.append( COL_EXPIREDATE );
        sqlrequest.append( " is not null " );

        if (fromdate != null) {
            sqlrequest.append( " and " );
            sqlrequest.append( COL_EXPIREDATE );
            sqlrequest.append( ">?" );
            fields.add( new DBUtil.Field( COL_EXPIREDATE, fromdate ) );
        }
        if (todate != null) {
            sqlrequest.append( " and " );
            sqlrequest.append( COL_EXPIREDATE );
            sqlrequest.append( "<?" );
            fields.add( new DBUtil.Field( COL_EXPIREDATE, todate ) );
        }        
        
        return doSearch( conn, sqlrequest.toString(), fields );
    }

    protected LockStore.LockInfo[] getLocks( Connections conn, String resourceid ) throws Exception {
        
        return getLocks( conn, resourceid, null, null, null );
    }

    protected LockStore.LockInfo[] getLocks( Connections conn, String resourceid, String lockmode, String lockmode2, String ownerinfo ) throws Exception {
        
        String sqlrequest = "select * from " + getTableName();
        Vector<DBUtil.Field> fields = new Vector<DBUtil.Field>();
        
        if (resourceid != null || lockmode != null || lockmode2 != null || ownerinfo != null) {
            StringBuilder sb = new StringBuilder();
            
            if (resourceid != null && resourceid.length() > 0) {
                if (sb.length() > 0)
                    sb.append( " and " );
                sb.append( COL_RESOURCEID );
                sb.append( " like ? " );
                fields.add( new DBUtil.Field( COL_RESOURCEID, resourceid ) );
            }

            if (lockmode != null && lockmode.length() > 0) {
                if (sb.length() > 0)
                    sb.append( " and " );
                
                sb.append( "(" );
                sb.append( COL_LOCKMODE );
                sb.append( " like ? " );
                fields.add( new DBUtil.Field( COL_LOCKMODE, lockmode ) );
                
                if (lockmode2 != null && lockmode2.length() > 0) {
                    if (sb.length() > 0)
                        sb.append( " or " );
                    sb.append( COL_LOCKMODE );
                    sb.append( " like ? " );
                    fields.add( new DBUtil.Field( COL_LOCKMODE, lockmode2 ) );
                }

                sb.append( ")" );
            }
            
            if (ownerinfo != null && ownerinfo.length() > 0) {
                if (sb.length() > 0)
                    sb.append( " and " );
                sb.append( COL_OWNERINFO );
                sb.append( " like ? " );
                fields.add( new DBUtil.Field( COL_OWNERINFO, ownerinfo ) );
            }
            
            sqlrequest += " where " + sb.toString();
        }
        
        return doSearch( conn, sqlrequest, fields );
    }

    private DBTable.Record[] doSearch( Connections conn, String sqlrequest, Vector<DBUtil.Field> fields ) throws Exception {
        
//        DBUtil dbutil = conn.getDButil(this);
        Vector<DBTable.Record> result = new Vector<DBTable.Record>();
        return result.toArray(new DBTable.Record[result.size()]);

//        sqlrequest += " order by " + COL_CREATEDATE;
//        
//        ResultSet rs = null;
//        try {
//            rs = query( dbutil, sqlrequest, fields );
//            if (rs != null) {
//                while (rs.next()) {
//                    result.add( new DBTable.Record(
//                            rs.getLong( COL_DKEY ),
//                            rs.getString( COL_RESOURCEID ),
//                            rs.getString( COL_LOCKMODE ),
//                            //rs.getLong( COL_SHAREID ),
//                            rs.getString( COL_USERCODE ),
//                            rs.getTimestamp( COL_CREATEDATE ),
//                            rs.getTimestamp( COL_EXPIREDATE ),
//                            rs.getString( COL_OWNERWEBAPP ),
//                            rs.getString( COL_OWNERINFO )
//                            ) );
//                }
//            }
//        }
//        finally {
//            DBUtil.closeRS( rs );
//        }
//        
//        // If the result contains expired locks, they are removed before returning result
//        result = filterExpired( conn, result );
//        return result.toArray(new DBTable.Record[result.size()]);
    }
    
    private Vector<DBTable.Record> filterExpired( Connections conn, Vector<DBTable.Record> foundrecs ) throws Exception {
        Vector<DBTable.Record> result = foundrecs;

        boolean doRemove = false;
        DBTable.Record rec;
        long now = System.currentTimeMillis();
        
        // Just examine if at least one lock expired
        for (int i=0; i < foundrecs.size() && doRemove == false; i++) {
            
            rec = foundrecs.get(i);
            if (rec.expireDate != null && rec.expireDate.getTime() < now) {
                doRemove = true;
            }
        }
        
        // If nothing expired just return, else build another list with only the
        //  locks and delete the others from the database
        if (doRemove) {
            result = new Vector<DBTable.Record>();
            
            for (int i=0; i < foundrecs.size(); i++) {
                
                rec = foundrecs.get(i);
                if (rec.expireDate != null && rec.expireDate.getTime() < now) {
                    deleteLock( conn, rec.lockId );
                }
                else {
                    result.add( rec );
                }
            }
        }

        return result;
    }

    
    //------------------------------------------
    //      Info
    
    /**
     * @return List of WebApp names which currently lock or are waiting for lock
     */
    public String[] getLockingWebApps( Connections conn ) throws Exception {
        
        String sqlrequest = "select * from " + getTableName();
        DBTable.Record[] recs = doSearch( conn, sqlrequest, new Vector<DBUtil.Field>() );

        HashMap<String, Object> hm = new HashMap<String, Object>();
        for (int i = 0; i < recs.length; i++) {
            hm.put( recs[i].ownerWebApp, null );
        }
        
        return hm.keySet().toArray( new String[0] );
    }
    
    
    //------------------------------------------
    //      Deleting lock
    
    public void deleteLock( Connections conn, long dkey ) throws Exception {
        
        Vector<DBUtil.Field> fields = new Vector<DBUtil.Field>();
        fields.add( new DBUtil.Field( COL_DKEY, new Long(dkey) ) );
        deleteRecord( conn.getDButil(this), fields );
    }
    
    /**
     * Delete all locks owned by this webapp, but those which are marked to survive.
     * @param conn Connections ti use to access the database
     * @throws Exception
     */
    public void deleteWebAppLocks( Connections conn ) throws Exception {
        
        Vector<DBUtil.Field> fields = new Vector<DBUtil.Field>();
        fields.add( new DBUtil.Field( COL_OWNERWEBAPP, DBUtil.CMPOP_EQUAL    , clsStaticData.getESWebAppName() ) );
        fields.add( new DBUtil.Field( COL_SHAREID    , DBUtil.CMPOP_DIFFERENT, new Long(SURVIVE_RESTART) ) );
        deleteRecord( conn.getDButil(this), fields );
    }
}
