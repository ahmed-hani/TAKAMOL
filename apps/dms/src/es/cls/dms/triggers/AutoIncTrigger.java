/**
 * 
 */
package es.cls.dms.triggers;

import es.cls.core.db.DBUtil;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.db.trigger.TriggerCommon;
import es.cls.sis.IncIndexManager;

/**
 * @author ara
 *
 */
public class AutoIncTrigger extends TriggerCommon {

	private UpdateLinksAndFT mOmaj = null;
	public AutoIncTrigger(String strDBName, String strTableName, String strRecordKey)
	{
		super(strDBName , strTableName , strRecordKey);
		mOmaj = new UpdateLinksAndFT();
	}
	
    @Override
    public void handleDelete() throws Exception
    {
    	
    }
    
    @Override
    public void handleInsert() throws Exception
    {
    	
    	mOmaj.addTIJob(this.strDBName, "DMS_RECORD_CS", this.getUpdateFields()[0].getValue().toString(), IncIndexManager.Operation.Insertion);
    	
    	DBUtil dbUtil = null;
    	try
    	{
    		dbUtil = new DBUtil();
    		mOmaj.doTIJob(dbUtil);
    	}
    	finally {
    		if(null != dbUtil)
    			dbUtil.close();
		}
    }
    
    @Override
    public void handleUpdate() throws Exception
    {
    	mOmaj.addTIJob(this.strDBName, "DMS_RECORD_CS", this.getUpdateFields()[0].getValue().toString(), IncIndexManager.Operation.Modification);
    	DBUtil dbUtil = null;
    	try
    	{
    		dbUtil = new DBUtil();
    		mOmaj.doTIJob(dbUtil);
    	}
    	finally {
    		if(null != dbUtil)
    			dbUtil.close();
		}
    }
}
