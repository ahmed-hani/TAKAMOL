/**
 * 
 */
package es.cls.dms.triggers;

import java.sql.Types;
import java.util.ArrayList;

import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.db.trigger.TriggerCommon;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.dbo.DmsDocumentView;
import es.cls.sis.IncIndexManager;

/**
 * @author ara
 *
 */
public class ConnectorAutoInc extends TriggerCommon {

	private UpdateLinksAndFT mOmaj = null;
	public ConnectorAutoInc(String strDBName, String strTableName, String strRecordKey)
	{
		super(strDBName , strTableName , strRecordKey);
		mOmaj = new UpdateLinksAndFT();
	}
	
    @Override
    public void handleDelete() throws Exception
    {
		ObjectsFactory<DmsDocumentView> documentViewFactory = new ObjectsFactory<DmsDocumentView>(DmsDocumentView.class,
				DmsDocumentView.getDMSDBName(), DmsDocumentView.TABLE.TABLE_NAME); 
    	
    	DBUtil dbUtil = null;
    	try
    	{
    		ArrayList<Field> whereParams = new ArrayList<DBUtil.Field>();
    		whereParams.add(new Field(DmsDocumentView.TABLE.OBJ_DKEY, this.strRecordKey, Types.VARCHAR));
    		DmsDocumentView documentView = documentViewFactory.GetObject(whereParams,null);
    		mOmaj.addTIJob(this.strDBName, "DMS_ATTACHMENT_CS", documentView.getDkey(), IncIndexManager.Operation.Deletion);
    		dbUtil = new DBUtil();
    		mOmaj.doTIJob(dbUtil);
    	}
    	finally {
    		if(null != dbUtil)
    			dbUtil.close();
		}
    	
    }
    
    @Override
    public void handleInsert() throws Exception
    {
		ObjectsFactory<DmsDocumentView> documentViewFactory = new ObjectsFactory<DmsDocumentView>(DmsDocumentView.class,
				DmsDocumentView.getDMSDBName(), DmsDocumentView.TABLE.TABLE_NAME); 
    	
    	DBUtil dbUtil = null;
    	try
    	{
    		ArrayList<Field> whereParams = new ArrayList<DBUtil.Field>();
    		whereParams.add(new Field(DmsDocumentView.TABLE.OBJ_DKEY, this.strRecordKey, Types.VARCHAR));
    		DmsDocumentView documentView = documentViewFactory.GetObject(whereParams,null);
    		mOmaj.addTIJob(this.strDBName, "DMS_ATTACHMENT_CS", documentView.getDkey(), IncIndexManager.Operation.Insertion);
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
		ObjectsFactory<DmsDocumentView> documentViewFactory = new ObjectsFactory<DmsDocumentView>(DmsDocumentView.class,
				DmsDocumentView.getDMSDBName(), DmsDocumentView.TABLE.TABLE_NAME); 
    	
    	DBUtil dbUtil = null;
    	try
    	{
    		ArrayList<Field> whereParams = new ArrayList<DBUtil.Field>();
    		whereParams.add(new Field(DmsDocumentView.TABLE.OBJ_DKEY, this.strRecordKey, Types.VARCHAR));
    		DmsDocumentView documentView = documentViewFactory.GetObject(whereParams,null);
    		mOmaj.addTIJob(this.strDBName, "DMS_ATTACHMENT_CS", documentView.getDkey(), IncIndexManager.Operation.Modification);
    		dbUtil = new DBUtil();
    		mOmaj.doTIJob(dbUtil);
    	}
    	finally {
    		if(null != dbUtil)
    			dbUtil.close();
		}

    }
}
