package es.cls.dms.dbo;

public class DmsAttachmentDBObject extends DMSObject
{
     
     public DmsAttachmentDBObject() throws Exception
     {
          super(TABLE.DB_TABLE_NAME);
     }
     
     public DmsAttachmentDBObject(String Id) throws Exception
     {
          super(TABLE.DB_TABLE_NAME , Id);
     }
     
     public class TABLE
     {
          public static final String DB_TABLE_NAME = "DMS_ATTACHMENT";
          public static final String UNIQUE_KEY    = "DKEY";
          public static final String FILE_NAME     = "FILE_NAME";
          public static final String FILE_SIZE     = "FILE_SIZE";
          
     }
     
     public void setFILE_NAME(String fileName)
     {
          this.setAttribute(TABLE.FILE_NAME , fileName);
     }
     
     public void setUNIQUE_KEY(String id)
     {
          this.setAttribute(TABLE.UNIQUE_KEY , id);
     }
     
     public String getFILE_NAME()
     {
          return (String) this.getAttribute(TABLE.FILE_NAME);
          
     }
     
     public String getUNIQUE_KEY()
     {
          return (String) this.getAttribute(TABLE.UNIQUE_KEY);
          
     }
     
}
