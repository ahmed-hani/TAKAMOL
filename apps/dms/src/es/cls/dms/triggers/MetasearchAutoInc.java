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
import es.cls.dms.baseclass.DmsContentTypeManager;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.dbo.DmsDocumentView;
import es.cls.dms.dbo.HdsDataListDbObject;
import es.cls.sis.IncIndexManager;

/**
 * @author ara
 *
 */
public class MetasearchAutoInc extends TriggerCommon {

	private UpdateLinksAndFT mOmaj = null;
	public MetasearchAutoInc(String strDBName, String strTableName, String strRecordKey)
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
    		HdsDataListDbObject hdsDtLstObject = new HdsDataListDbObject(this.getParams().get("HDSLST_DKEY"));
    		if(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(hdsDtLstObject.getObjTablename()) && DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(hdsDtLstObject.getObjTablename()).getType().equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.DOCUMENT))
    		{
    			whereParams.add(new Field(DmsDocumentView.TABLE.HDS_DATALST_KEY, this.getParams().get("HDSLST_DKEY"), Types.VARCHAR));
        		DmsDocumentView documentView = documentViewFactory.GetObject(whereParams,null);
        		mOmaj.addTIJob(this.strDBName, "DMS_ATTACHMENT_CS", documentView.getDkey(), IncIndexManager.Operation.Deletion);    			
    		}
    		
    		else if(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(hdsDtLstObject.getObjTablename()) && DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(hdsDtLstObject.getObjTablename()).getType().equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD))
    		{
        		mOmaj.addTIJob(this.strDBName, "DMS_RECORD_CS", this.getParams().get("HDSLST_DKEY"), IncIndexManager.Operation.Deletion);    			
    		}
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
    	DBUtil dbUtil = null;
    	try
    	{
    		HdsDataListDbObject hdsDtLstObject = new HdsDataListDbObject(this.getParams().get("HDSLST_DKEY"));

    		if(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(hdsDtLstObject.getObjTablename()) && DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(hdsDtLstObject.getObjTablename()).getType().equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD))
    		{
        		mOmaj.addTIJob(this.strDBName, "DMS_RECORD_CS", this.getParams().get("HDSLST_DKEY"), IncIndexManager.Operation.Insertion);    			
    		}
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
    		HdsDataListDbObject hdsDtLstObject = new HdsDataListDbObject(this.getParams().get("HDSLST_DKEY"));
    		if(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(hdsDtLstObject.getObjTablename()) && DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(hdsDtLstObject.getObjTablename()).getType().equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.DOCUMENT))
    		{
    			whereParams.add(new Field(DmsDocumentView.TABLE.HDS_DATALST_KEY, this.getParams().get("HDSLST_DKEY"), Types.VARCHAR));
        		DmsDocumentView documentView = documentViewFactory.GetObject(whereParams,null);
        		mOmaj.addTIJob(this.strDBName, "DMS_ATTACHMENT_CS", documentView.getDkey(), IncIndexManager.Operation.Modification);    			
    		}
    		
    		else if(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(hdsDtLstObject.getObjTablename()) && DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(hdsDtLstObject.getObjTablename()).getType().equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD))
    		{
        		mOmaj.addTIJob(this.strDBName, "DMS_RECORD_CS", this.getParams().get("HDSLST_DKEY"), IncIndexManager.Operation.Modification);    			
    		}
    		dbUtil = new DBUtil();
    		mOmaj.doTIJob(dbUtil);
    	}
    	finally {
    		if(null != dbUtil)
    			dbUtil.close();
		}

    }
}
