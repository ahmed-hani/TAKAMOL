package es.cls.dms.utils;

import java.io.File;

import es.cls.dms.baseclass.DMSDocumentManager;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.dbo.DMSObject;
import es.cls.dms.dbo.utilities.DboUtilties;
import es.cls.dms.exception.DMSException;

public class DmsDocumentUtils
{
     public static void DmsfiyRecord(String tableName, String RecordKey, File esDocFile, String nodeId, String contentTypeId)
               throws NumberFormatException, DMSException, Exception
     {
          boolean isAttachment = false;
          DMSObject dmsObj = new DMSObject(tableName , RecordKey);
          dmsObj.save();
          
          DBObject newCopiedDbObject = DboUtilties.duplicateRecordWithOutAttachments(dmsObj);
          
          new DMSDocumentManager().uploadFilePlan(Long.valueOf(nodeId) , esDocFile , true , "DmsfiyRecord" , contentTypeId ,
                    newCopiedDbObject.getID() , true,false);
          
     }
}
