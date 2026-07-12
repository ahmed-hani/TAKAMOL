package es.cls.dms.dbo.utilities;

import es.cls.core.db.TableDesc;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.prf.prfProfileAPI;

public class DboUtilties
{
     
     public static DBObject duplicateRecordWithOutAttachments(DBObject objectToDuplicate) throws Exception
     {
          DBObject duplicatedObject = new DBObject(objectToDuplicate.getDBName() , objectToDuplicate.getTableName() , false , null);
          TableDesc tableDesc = new TableDesc(objectToDuplicate.getDBName() , objectToDuplicate.getTableName());
          
          for (String field : tableDesc.getAllFieldsCollection())
          {
               if (!field.equalsIgnoreCase(tableDesc.getUKField()))
               {
                    duplicatedObject.setAttribute(field , objectToDuplicate.getAttribute(field));
               }
          }
          duplicatedObject.save();
          return duplicatedObject;
     }
     
     public static DBObject duplicateRecordWithOutAttachments(DBObject objectToDuplicate,String profile) throws Exception
     {
          prfProfileAPI prof = new prfProfileAPI(profile);
//          DBObject duplicatedObject = new DBObject(objectToDuplicate.getDBName() , objectToDuplicate.getTableName(), objectToDuplicate.getID() , false , null);
          DBObject newDBObj = new DBObject(objectToDuplicate.getDBName() , objectToDuplicate.getTableName(), null , false , null);
          TableDesc tableDesc = new TableDesc(objectToDuplicate.getDBName() , objectToDuplicate.getTableName());
          
          for (String field : tableDesc.getAllFieldsCollection())
          {
               if (!field.equals(tableDesc.getUKField()))
               {
            	   newDBObj.setAttribute(field , objectToDuplicate.getAttribute(field));
               }
          }
          newDBObj.save(prof,"hds,Tree");
          return newDBObj;
     }
}
