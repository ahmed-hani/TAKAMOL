package es.cls.dms.dbo;

public class ModificationStatusDbObject extends DMSObject
{
     
     public class TABLE
     {
          public static final String DB_TABLE_NAME = "DMS_MODIFSTATUS";
          public static final String UNIQUE_KEY    = "DKEY";
          public static final String MODIF_ID      = "MODIF_ID";
          public static final String STATUS        = "STATUS";
          public static final String USER_CODE     = "USER_CODE";
     }
     
     public enum Status {
          Sent, NotSent
     }
     
     public ModificationStatusDbObject() throws Exception
     {
          super(TABLE.DB_TABLE_NAME);
     }
     
     public ModificationStatusDbObject(String Id) throws Exception
     {
          super(TABLE.DB_TABLE_NAME , Id);
     }
     
     public void setUniqueKey(String value)
     {
          this.setAttribute(TABLE.UNIQUE_KEY , value);
     }
     
     public void setModifID(String value)
     {
          this.setAttribute(TABLE.MODIF_ID , value);
     }
     
     public void setStatus(Status sent)
     {
          this.setAttribute(TABLE.STATUS , sent);
     }
     
     public void setUserCode(String value)
     {
          this.setAttribute(TABLE.USER_CODE , value);
     }
     
     public void getUniqueKey()
     {
          this.getAttribute(TABLE.UNIQUE_KEY);
     }
     
     public void getModifID()
     {
          this.getAttribute(TABLE.MODIF_ID);
     }
     
     public void getStatus()
     {
          this.getAttribute(TABLE.STATUS);
     }
     
     public void getUserCode()
     {
          this.getAttribute(TABLE.USER_CODE);
     }
     
}
