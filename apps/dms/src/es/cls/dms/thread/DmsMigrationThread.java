/**
 * 
 */
package es.cls.dms.thread;


import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentMap;

import org.apache.commons.lang.StringUtils;

import com.sun.star.lang.IllegalArgumentException;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.session.ESSessionHttp;
import es.cls.core.system.ITC;
import es.cls.core.tools.ESException;
import es.cls.dms.baseclass.DMSMigrationManager;
import es.cls.dms.baseclass.DmsContentTypeManager;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.dbo.DmsContentTypeObject;

/**
 * @author ara
 *
 */
public class DmsMigrationThread extends ITC.Task{
	
	public static final String           THREADNAME_PREFIX = "DMSMigration";
	
    private ESSession                    threadSession;
    
    private Timestamp                    dateStarted;
    private Timestamp                    dateEnded;
    private static DmsMigrationThread      dmsMigrationRunningThread    = null;
    
	private int type;
    private String profileCode;
    
    private DMSMigrationManager dmsMigrationManager = null;


	public static final int MIGRATE_NODE_CTTYPE = 1;
    public static final int MIGRATE_DOCUMENT_PROFILE   = 2;
	public static final int MIGRATE_RECORD_PROFILE = 3;
	public static final int MIGRATE_ALL_RECORD = 4;
	public static final int MIGRATE_ALL_DOCUMENT = 5;
	public static final int CLEANUP_CSDOCS = 6;
	
	
	
    
	public DmsMigrationThread() {
		super();
		// TODO Auto-generated constructor stub
	}

	public DmsMigrationThread(int type) throws IllegalArgumentException {
		
		switch (type) {
		case MIGRATE_ALL_DOCUMENT:
		case MIGRATE_ALL_RECORD:
		case CLEANUP_CSDOCS:
		case MIGRATE_NODE_CTTYPE:
			this.type = type;
			break;	
		case MIGRATE_DOCUMENT_PROFILE:
		case MIGRATE_RECORD_PROFILE:			
			throw new IllegalArgumentException("missing argument profile code");
		default:
			throw new IllegalArgumentException("Invalid Type " + type);
		}
		
		initMigrationThread();

	}
	
	public DmsMigrationThread(int type, String profileCode) throws IllegalArgumentException {
		
		switch (type) {

		case MIGRATE_DOCUMENT_PROFILE:
		case MIGRATE_RECORD_PROFILE:			
			this.type = type;
			break;	
		case MIGRATE_ALL_DOCUMENT:
		case MIGRATE_ALL_RECORD:
		case CLEANUP_CSDOCS:
		case MIGRATE_NODE_CTTYPE:
			throw new IllegalArgumentException("unecessary argument added");
		default:
			throw new IllegalArgumentException("Invalid Type " + type);
		}
		this.profileCode = profileCode;
		initMigrationThread();

	}

    // ------------------------------------------
    // Static Methods

    /**
     * @return The current Cleaning thread
     */
    static public DmsMigrationThread currentJobThread() {
        return dmsMigrationRunningThread;
    }
    
    /**
     * Reset the _runningThread(_runningThread=null).
     */
    static public void reset() {

        if (dmsMigrationRunningThread != null) {

        	dmsMigrationRunningThread.cancel();
        	dmsMigrationRunningThread = null;
        }

    }
    
    private void initMigrationThread()
    {
    	ESSession essession = null;
		String usercode = StringUtils.EMPTY;
        try {
            essession = CurrentESSession.get();
            dmsMigrationManager = new DMSMigrationManager();
            // Do not use an HTTPSession because it can be invalidated while a job is waiting
            
        	if(null != essession)
        	{
        		usercode = essession.getUserCode();
        	}
            if (essession instanceof ESSessionHttp) {
                essession = null;
            }
        } catch (ESException e) {
            // Normal if no ESSession
        }
        
        try
        {

        	
        	if (!usercode.equals(CurrentESSession.getUserCode()) || essession == null) {
                essession = CurrentESSession.createAndLoadUser(ESSession.RUNAS_BATCH, ESSession.RUNMODE_BACKGROUND, null, usercode);
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        threadSession = essession;
        
        dateStarted = new Timestamp(System.currentTimeMillis());
        dateEnded = null;
    }
    
    /**
     * @return The Date Started
     */
    public Timestamp getDateStarted() {
        return dateStarted;
    }

    /**
     * @return The End date
     */
    public Timestamp getDateEnded() {
        return dateEnded;
    }

    /**
     * (non-Javadoc)
     * @see java.lang.Thread#run()
     */
    public void run() {
    	dmsMigrationRunningThread = this;
    	try {
    		CurrentESSession.set(threadSession);
            // ------ Prepare job, call all init things to know here if an error occures
            // Attach the ESSession to the thread
    		switch(type){
            case CLEANUP_CSDOCS:
            	dmsMigrationManager.cleanupCsDocs();
                break;
            case MIGRATE_ALL_RECORD:
            	migrateAllRecordProfile();
            	break;
            case MIGRATE_RECORD_PROFILE:
            	dmsMigrationManager.migrateProfileDMS(profileCode);
            	break;
            case MIGRATE_NODE_CTTYPE:
            	dmsMigrationManager.migrateNodeContentType();
            	break;
            default:
                throw new Exception("Invalid Type " + type);

    		}

    	}
    	catch (Exception t) {

            String errmsg = "Error received [" + t.getClass().getName() + "], " + t.getMessage();
            clsStaticData.tra.error(errmsg, t);

        }
    	finally {

            try {
                // Put the job into the Ended queue
                dateEnded = new Timestamp(System.currentTimeMillis());

            } catch (Exception e) {
                clsStaticData.tra.error("", e);
            }

            // Detach the ESSession from the current thread. Do not pass the _ThreadSession as argument to avoid threads mismatch.
            CurrentESSession.dispose();
        }    	
    	
    }
    
    private ArrayList<String> getAllContentTypesByType(String contentType) throws Exception
    {
    	ArrayList<String> profileCodeList = new ArrayList<String>();
    	DmsStaticData dmsStaticData = DmsStaticData.getInstance(); 
    	ConcurrentMap<String, DmsContentTypeObject> ContentTypeProfileCodeMap = dmsStaticData.getDmsContentTypeProfileCodeMap();
    	
    	for(String profileCode : ContentTypeProfileCodeMap.keySet())
    	{
    		ContentTypeProfileCodeMap.get(profileCode).getType().equals(contentType);
    		profileCodeList.add(profileCode);
    	}
    	
    	return profileCodeList;
    }
    
    private void migrateAllRecordProfile() throws Exception
    {
    	
    	for (String profileCode : getAllContentTypesByType(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD))
    	{
    		dmsMigrationManager.migrateProfileDMS(profileCode);
    	}
    	
    	
    }

}
