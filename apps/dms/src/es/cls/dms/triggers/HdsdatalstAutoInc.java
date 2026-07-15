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
import es.cls.sis.IncIndexManager;

/**
 * @author ara
 *
 */
public class HdsdatalstAutoInc extends TriggerCommon {

	private UpdateLinksAndFT mOmaj = null;
	public HdsdatalstAutoInc(String strDBName, String strTableName, String strRecordKey)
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
    		
    		
    		if(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(this.getParams().get("OBJ_TABLENAME")) && DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(this.getParams().get("OBJ_TABLENAME")).getType().equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.DOCUMENT))
    		{
    			whereParams.add(new Field(DmsDocumentView.TABLE.HDS_DATALST_KEY, this.strRecordKey, Types.VARCHAR));
        		DmsDocumentView documentView = documentViewFactory.GetObject(whereParams,null);
        		mOmaj.addTIJob(this.strDBName, "DMS_ATTACHMENT_CS", documentView.getDkey(), IncIndexManager.Operation.Deletion);    			
    		}
    		
    		else if(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(this.getParams().get("OBJ_TABLENAME")) && DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(this.getParams().get("OBJ_TABLENAME")).getType().equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD))
    		{
        		mOmaj.addTIJob(this.strDBName, "DMS_RECORD_CS", this.strRecordKey, IncIndexManager.Operation.Deletion);    			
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
    		
    		
    		if(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(this.getParams().get("OBJ_TABLENAME")) && DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(this.getParams().get("OBJ_TABLENAME")).getType().equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.DOCUMENT))
    		{
    			whereParams.add(new Field(DmsDocumentView.TABLE.HDS_DATALST_KEY, this.strRecordKey, Types.VARCHAR));
        		DmsDocumentView documentView = documentViewFactory.GetObject(whereParams,null);
        		mOmaj.addTIJob(this.strDBName, "DMS_ATTACHMENT_CS", documentView.getDkey(), IncIndexManager.Operation.Modification);    			
    		}
    		
    		else if(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(this.getParams().get("OBJ_TABLENAME")) && DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(this.getParams().get("OBJ_TABLENAME")).getType().equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD))
    		{
        		mOmaj.addTIJob(this.strDBName, "DMS_RECORD_CS", this.strRecordKey, IncIndexManager.Operation.Modification);    			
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
