package es.cls.dms.dbo;

public class DmsLinkDBObject extends DMSObject
{
     
     public DmsLinkDBObject() throws Exception
     {
          super(TABLE.TABLE_NAME);
     }
     
     public DmsLinkDBObject(String Dkey) throws Exception
     {
          super(TABLE.TABLE_NAME , Dkey);
     }
     
     public class TABLE
     {
          public static final String TABLE_NAME         = "DMS_LINKS_TABLE";
          public static final String DKEY               = "DKEY";
          public static final String TABLE_ID_1         = "TABLE_ID_1";
          public static final String TABLE_RECORD_KEY_1 = "TABLE_RECORD_KEY_1";
          public static final String TABLE_ID_2         = "TABLE_ID_2";
          public static final String TABLE_RECORD_KEY_2 = "TABLE_RECORD_KEY_2";
          public static final String LINK_ID = "LINK_ID";
          
     }
     
     public String getTableId1()
     {
          return (String) this.getAttribute(TABLE.TABLE_ID_1);
     }
     
     public String getRecordId1()
     {
          
          return (String) this.getAttribute(TABLE.TABLE_RECORD_KEY_1);
     }
     public String getTableId2()
     {
          return (String) this.getAttribute(TABLE.TABLE_ID_2);
     }

     public String getRecordId2()
     {

          return (String) this.getAttribute(TABLE.TABLE_RECORD_KEY_2);
     }
     
     public String getLinkId()
     {

          return (String) this.getAttribute(TABLE.LINK_ID);
     }

     public void setRecordId1(String recordKey)
     {
          this.setAttribute(TABLE.TABLE_RECORD_KEY_1 , recordKey);
          
     }

     public void setTableId1(String tableKey)
     {
          this.setAttribute(TABLE.TABLE_ID_1 , tableKey);
          
     }
     public void setRecordId2(String recordKey)
     {
          this.setAttribute(TABLE.TABLE_RECORD_KEY_2 , recordKey);
          
     }
     
     public void setTableId2(String tableKey)
     {
          this.setAttribute(TABLE.TABLE_ID_2 , tableKey);
          
     }
     public void setLinkId(String linkId)
     {
          this.setAttribute(TABLE.LINK_ID , linkId);
          
     }
     
}
