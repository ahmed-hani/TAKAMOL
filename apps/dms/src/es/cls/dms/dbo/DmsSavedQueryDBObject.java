package es.cls.dms.dbo;


public class DmsSavedQueryDBObject extends DMSObject
{
     
     public DmsSavedQueryDBObject() throws Exception
     {
          super(TABLE.TABLE_NAME);
     }
     
     public DmsSavedQueryDBObject(String Dkey) throws Exception
     {
          super(TABLE.TABLE_NAME , Dkey);
     }
     
     public class TABLE
     {
          public static final String TABLE_NAME      = "DMS_SAVED_QUERY";
          public static final String DKEY            = "DKEY";
          public static final String QUERY           = "QUERY";
          public static final String NODE_ID         = "NODE_ID";
          public static final String CONTENT_TYPE_ID = "CONTENT_TYPE_ID";
          public static final String QUERY_NAME      = "QUERY_NAME";
          public static final String QUERY_DESC      = "QUERY_DESC";
          public static final String INCLUDE_SUB     = "INCLUDE_SUB";
          public static final String TABLENAME       = "TABLENAME";
          public static final String USER_CODE       = "USER_CODE";
          public static final String RELATED_VIEW_NAME      = "V_DMS_SAVED_QUERY";
          
     }
     
}
