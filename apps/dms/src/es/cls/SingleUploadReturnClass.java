package es.cls;

import es.cls.doc.ESDocAPI;

public class SingleUploadReturnClass
{
     private String   DKEY;
     private ESDocAPI esDoc;
     private String   tableName;
     
     public SingleUploadReturnClass()
     {
     }
     
     public SingleUploadReturnClass(String DKEY, ESDocAPI esDoc, String tableName)
     {
          this.DKEY = DKEY;
          this.esDoc = esDoc;
          this.tableName = tableName;
     }
     
     public String getDKEY()
     {
          return DKEY;
     }
     
     public ESDocAPI getesDoc()
     {
          return esDoc;
     }
     
     public String getTableName()
     {
          return tableName;
     }
}
