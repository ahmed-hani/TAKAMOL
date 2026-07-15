package es.cls.dms.dbo.mappings;

import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.dbo.DmsAttachmentDBObject;

public class UploadResult
{
     
     private DBObject              contentTypeObject;
     private String                connectorId;
     private DmsAttachmentDBObject attachmentObject;
     private String                hdsDataLstId;
     private int                   versionState;
     private int                   result;
     
     public class VERION_STATE
     {
          public static final int NEW_VERSION    = 0;
          public static final int MAJOR_VERSION  = 1;
          public static final int MINOR_VERSION  = 2;
          public static final int RELACE_VERSION = 3;
          
     }
     
     public DBObject getContentTypeObject()
     {
          return contentTypeObject;
     }
     
     public void setContentTypeObject(DBObject contentTypeObject)
     {
          this.contentTypeObject = contentTypeObject;
     }
     
     public String getConnectorId()
     {
          return connectorId;
     }
     
     public void setConnectorId(String connectorObject)
     {
          this.connectorId = connectorObject;
     }
     
     public DmsAttachmentDBObject getAttachmentObject()
     {
          return attachmentObject;
     }
     
     public void setAttachmentObject(DmsAttachmentDBObject attachmentObject)
     {
          this.attachmentObject = attachmentObject;
     }
     
     public int getVersionState()
     {
          return versionState;
     }
     
     public void setVersionState(int versionState)
     {
          this.versionState = versionState;
     }
     
     public int getResult()
     {
          return result;
     }
     
     public void setResult(int result)
     {
          this.result = result;
     }
     
     public String getHdsDataLstId()
     {
          return hdsDataLstId;
     }
     
     public void setHdsDataLstId(String hdsDataLstId)
     {
          this.hdsDataLstId = hdsDataLstId;
     }
     
}
