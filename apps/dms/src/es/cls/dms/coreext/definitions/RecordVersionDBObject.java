package es.cls.dms.coreext.definitions;

import es.cls.core.clsStaticData;
import es.cls.dms.service.DMSService;

public class RecordVersionDBObject extends DBObject
{
     
     public static class TABLE
     {
          
          public static final String DB_TABLE_NAME = "CSVERSIONS";
          public static final String DKEY          = "DKEY";
          public static final String DBKEY          = "DBKEY";
          public static final String TABLEKEY      = "TABLEKEY";
          public static final String RECORDKEY     = "RECORDKEY";
          public static final String VERSION       = "VERSION";
          public static final String CREDATE       = "CREDATE";
          public static final String USERCODE      = "USERCODE";
          public static final String CONTENT       = "CONTENT";
          public static final String VERSION_MIN   = "VERSION_MIN";
          public static final String VERSION_MDF   = "VERSION_MDF";
     }
     public RecordVersionDBObject() throws Exception
     {

          super(clsStaticData.dPortalDBName , TABLE.DB_TABLE_NAME , null , false,null);
          
     }
     public RecordVersionDBObject(String esdb, boolean usecache) throws Exception
     {
          super(esdb , usecache,null);
          
     }
     
     public RecordVersionDBObject(String id) throws Exception
     {
          super(clsStaticData.dPortalDBName , TABLE.DB_TABLE_NAME , id , false,null);
     }
     
}
