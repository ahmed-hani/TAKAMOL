/**
 * 
 */
package es.cls.dms.triggers;

import org.apache.commons.lang.StringUtils;

import es.cls.core.clsStaticData;
import es.cls.core.db.trigger.ITriggerDocument;
import es.cls.core.db.trigger.TriggerCommonDocument;
import es.cls.core.session.CurrentESSession;
import es.cls.dms.dbo.DmsAttachmentDBObject;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocAPIManager;
import es.cls.doc.ESDocRecord;
import es.cls.doc.ESDocRecordAPI;
import es.cls.doc.ESDocRevision;


/**
 * @author ara
 *
 */
public class TriggerCheckDuplicate extends TriggerCommonDocument implements ITriggerDocument {
	
    public TriggerCheckDuplicate (String strDBName, String strTableName, String strRecordKey,  ESDocRevision docRevision) {
        super (strDBName, strTableName, strRecordKey,  docRevision);
     }
    public void handleUpdate () throws Exception {
        clsStaticData.tra.info("UPDATE Document : " + this.toString());
        if(this.getDocRevision().isVirtual())
        {
        	this.getDocRevision().delete(true);
        	throw new DMSException(DMS_ERROR.DUPLICATE_DOCUMENT);
        }        
    }
    
    public void handleInsert () throws Exception {
        clsStaticData.tra.info("INSERT Document : " + this.toString()); 
        if(this.getDocRevision().isVirtual())
        {
        	//this.getDocRevision().delete(true);
        	ESDocRecord record = this.getDocRevision().getRecord();
        	ESDocAPIManager manager = new ESDocAPIManager(record.getDBName() , record.getTableName());
        	ESDocRecordAPI recordAPI = new ESDocRecordAPI(record);
        	ESDocAPI[] docs = manager.list(recordAPI , ESDocAPI.RIGHT_DELETE , StringUtils.EMPTY).toArray(new ESDocAPI[0]);
            for (ESDocAPI d : docs)
            {
                 d.delete(true);
            }

        	CurrentESSession.setAttribute("duplicate", "true");
        	throw new DMSException(DMS_ERROR.DUPLICATE_DOCUMENT);
        }
    }

    public void handleDelete () throws Exception {
        clsStaticData.tra.info("DELETE Document : " + this.toString());        
    }
    
    public void handleView() throws Exception {
        clsStaticData.tra.info("VIEW Document : " + this.toString());        
    }


}
