package es.cls.dms.dbo;

public class DmsFavoriteObject extends DMSObject
{
     public DmsFavoriteObject() throws Exception
     {
          super(TABLE.TABLE_NAME);
     }
     
     public DmsFavoriteObject(String Dkey) throws Exception
     {
          super(TABLE.TABLE_NAME , Dkey);
     }
     
     public static class TABLE
     {
         
          public static final String TABLE_NAME           = "DMSFAVORITESTABLE";
          
          public static final String DKEY                 = "DKEY";
          public static final String NAME                 = "NAME";
          public static final String DATA_URI             = "DATA_URI";
          public static final String NODE_TYPE            = "NODE_TYPE";
          public static final String NODE_ID              = "NODE_ID";
          public static final String HDSDATALST_ID        = "HDSDATALST_ID";
       //   public static final String LOCATION             = "LOCATION";     //HDSDATALST_Id  %% NODE_Id
          public static final String PARENT               = "PARENT";
          public static final String CREUSER              = "CREUSER";
          
     }
     
}
