package es.cls.dms.dbo;

import es.cls.core.clsStaticData;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.service.DMSService;

public class DMSObject extends DBObject
{
     
     public DMSObject(String esdb, boolean usecache) throws Exception
     {
          super(esdb , usecache,null);
          
     }
     
     public DMSObject(String esdb, boolean usecache, String version) throws Exception
     {
          super(esdb , usecache,version);
          
     }
     
     public DMSObject(String tableName) throws Exception
     {
          super(((DMSService) clsStaticData.getService(DMSService.DMS_SERVICE_NAME)).getDMSDBName() , tableName , null , false,null);
     }
     
     public DMSObject(String tableName, String id) throws Exception
     {
          super(((DMSService) clsStaticData.getService(DMSService.DMS_SERVICE_NAME)).getDMSDBName() , tableName , id , false,null);
     }
     
     public DMSObject(String tableName, String id, String version) throws Exception
     {
          super(((DMSService) clsStaticData.getService(DMSService.DMS_SERVICE_NAME)).getDMSDBName() , tableName , id , false,version);
     }
     
     public DMSObject(String tableName, String id, boolean useCache) throws Exception
     {
          super(((DMSService) clsStaticData.getService(DMSService.DMS_SERVICE_NAME)).getDMSDBName() , tableName , id , useCache,null);
     }

     public DMSObject(String tableName, String id, boolean useCache, String version) throws Exception
     {
          super(((DMSService) clsStaticData.getService(DMSService.DMS_SERVICE_NAME)).getDMSDBName() , tableName , id , useCache,version);
     }
     
     protected DMSService getDMSService()
     {
          return (DMSService) clsStaticData.getService(DMSService.DMS_SERVICE_NAME);
     }
     
     public static String getDMSDBName()
     {
          return ((DMSService) clsStaticData.getService(DMSService.DMS_SERVICE_NAME)).getDMSDBName();
     }
     
     @Override
     public String getStringAttribute(String name, String defaultValue)
     {
          String ret = defaultValue;
          Object val = getAttributes().get(name);
          if (val != null && val.toString().length() > 0)
          {
               ret = DmsStaticData.getLinks(name , val.toString() , getTDesc());
          }
          return ret;
     }
     
     
     
     
     
     
     
}