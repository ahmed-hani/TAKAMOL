package es.cls.dms.dbo;


public class DmsFolderContentTypeDBObject extends DMSObject
{
     
     public DmsFolderContentTypeDBObject() throws Exception
     {
          super(TABLE.TABLE_NAME);
     }
     
     public DmsFolderContentTypeDBObject(String Dkey) throws Exception
     {
          super(TABLE.TABLE_NAME , Dkey);
     }
     
     public static class TABLE
     {
          
          public static final String TABLE_NAME   = "DMSFOLDER_CTTYPE";
          public static final String DKEY         = "DKEY";
          public static final String NODE_ID      = "NODE_ID";
          public static final String CONTENT_TYPE = "CONTENT_TYPE";
          public static final String RECORD_KEY   = "RECORD_KEY";
          
     }
     
     public String getNodeId()
     {
          return (String)this.getAttribute(TABLE.NODE_ID);
     }
     
     
     public String getContentTypeId()
     {
          return (String)this.getAttribute(TABLE.CONTENT_TYPE);
     }

     
     public String getRecordKey()
     {
          return (String)this.getAttribute(TABLE.RECORD_KEY);
     }
}
