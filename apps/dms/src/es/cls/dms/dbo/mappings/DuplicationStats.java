package es.cls.dms.dbo.mappings;

import es.cls.dms.coreext.definitions.DBObject;
import es.cls.doc.ESDocAPI;

public class DuplicationStats
{
     private boolean  isDuplicated;
     private ESDocAPI document;
     private DBObject replacedObject;
     
     public boolean isDuplicated()
     {
          return isDuplicated;
     }
     
     public void setDuplicated(boolean isDuplicated)
     {
          this.isDuplicated = isDuplicated;
     }
     
     public ESDocAPI getDocument()
     {
          return document;
     }
     
     public void setDocument(ESDocAPI document)
     {
          this.document = document;
     }
     
     public DBObject getReplacedObject()
     {
          return replacedObject;
     }
     
     public void setReplacedObject(DBObject replacedObject)
     {
          this.replacedObject = replacedObject;
     }
     
}
