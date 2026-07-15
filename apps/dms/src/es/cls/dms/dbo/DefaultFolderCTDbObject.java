package es.cls.dms.dbo;

import java.sql.Types;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

import org.json.JSONObject;

import es.cls.core.clsStaticData;

import es.cls.core.db.TableDesc;
import es.cls.core.db.DBUtil.Field;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;

public class DefaultFolderCTDbObject extends DMSObject
{
     
     public DefaultFolderCTDbObject() throws Exception
     {
          super(TABLE.TABLE_NAME);
     }
     
     public DefaultFolderCTDbObject(String Dkey) throws Exception
     {
          super(TABLE.TABLE_NAME , Dkey);
     }
     
     // public static final String DEAFULT_FOLDER_CT_ID = "4";
     
     public static final String DEAFULT_FOLDER_CT_ID = "1";
     
     public class TABLE
     {
          public static final String TABLE_NAME = "DMSFOLDER";
          public static final String DKEY       = "DKEY";
          public static final String NAME       = "NAME";
          public static final String NODEID     = "NODEID";
          
     }
     
     public class HDS_CT_TABLE
     {
          public static final String TABLE_NAME   = "DMSFOLDER_CTTYPE";
          public static final String DKEY         = "DKEY";
          public static final String NODE_ID      = "NODE_ID";
          public static final String CONTENT_TYPE = "CONTENT_TYPE";
          public static final String RECORD_KEY   = "RECORD_KEY";
     }
     
     public static boolean addFolderContentTypeFromParent(String parentFolderId, String nodeId, String name)
     {
          boolean success = false;
          DBObject tableObject = null , folderCt = null;
          
          String tableId;
          TableDesc tableDesc;
          try
          {
               
               DmsContentTypeObject contentType = null;
               // for (DmsContentTypeObject contentType : dmsContentTypeManagerObject.getContentTypesOfFolderByType(parentFolderId,"F"))
               // ObjectList<DmsContentTypeObject> contentTypes = dmsContentTypeManagerObject.getContentTypesOfFolderByType(parentFolderId);
               
               /*
                * if (contentTypes.size() >=1) {
                */
               /* contentType = contentTypes.get(0); */
               contentType = new DmsContentTypeObject(
                         clsStaticData.getServiceParamValue(DMSService.DMS_APPLICATION_NAME , ParameterNames.NODE_DEFAULT_FOLDER_CONTENT_TYPE , ""));
               tableId = (String) contentType.getTableId();
               tableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(tableId);
               
               // ----------Insert To DMS_FOLDER
               tableObject = new DBObject(DMSService.DBName , tableDesc.getTableName() , null , false,null);
               tableObject.setAttribute(TABLE.NAME , name);
               fillDefaultFolderContentType(tableObject);
               tableObject.save();
               
               // ----------Insert To DMS_FOLDER_CTTYPE
               folderCt = new DBObject(DMSService.DBName , HDS_CT_TABLE.TABLE_NAME , null , false,null);
               folderCt.setAttribute(HDS_CT_TABLE.NODE_ID , nodeId);
               folderCt.setAttribute(HDS_CT_TABLE.CONTENT_TYPE , contentType.getDkey());
               folderCt.setAttribute(HDS_CT_TABLE.RECORD_KEY , tableObject.getID());
               folderCt.save();
               
               /*
                * }
                */
               
               // ----------Get From CTTYPE2 By DKEY From Parma.xml
               // String contentTypeDefaulFolder=es.cls.dms.baseclass.DMSBaseClass.NODEDEFAULT_FOLDER_CONTENTTYPEID;
               // String contentTypeFolder = Get the ALL Parent "Folder Content Types (WHERE TYPE = 'F')" and choose the first ( smallest order );
               
               // contentTypeFolder = new DBObject(DMSService.DBName,DmsContentTypeObject.TABLE.TABLE_NAME,contentTypeFolder,false);
               
               /*
                * Get From DMSCTTYP2 DEAFULT CONTENTTYPE (1) GET TABLE NAME FROM IT
                * 
                * 
                * INSERT IN THIS TABLE NAME (A)
                * 
                * 
                * IN DMS_FOLDER CONTENT TYPE : Add nodeId add ContentType DKEY (here is the default) aDD record key of the new Insert from (A)
                */
               
               /*
                * The Old Code
                * 
                * DBObject tableObject = new DBObject(DMSService.DBName , tableName, null , false); tableObject.setAttribute(TABLE.NAME , name); tableObject.setAttribute(TABLE.NODEID , nodeId); tableObject.save();
                * 
                * 
                * DefaultFolderCTDbObject dfFolder = new DefaultFolderCTDbObject(); dfFolder.setAttribute(TABLE.NAME , name); dfFolder.save(); insert FROM CTType2 (dEF)
                */
               
          }
          catch (Exception e)
          {
               e.printStackTrace();
               clsStaticData.tra.error(e.getStackTrace().toString());
               success = false;
          }
          
          return success;
          
     }
     
     private static void fillDefaultFolderContentType(DBObject tableObject)
     {
          // TODO Auto-generated method stub
          
          // Add Specific Data for ContentType Fields when needed
     }
     
     public static boolean addDeafultFolderContentType(String nodeId, String name) throws DMSException
     {
          boolean success = false;
          DBObject contentTypeFolder;
          
          try
          {
               // ----------Get From CTTYPE2 By DKEY From Parma.xml
               // String contentTypeDefaulFolder=es.cls.dms.baseclass.DMSBaseClass.NODEDEFAULT_FOLDER_CONTENTTYPEID;
               String contentTypeDefaulFolder = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , ParameterNames.NODE_DEFAULT_FOLDER_CONTENT_TYPE ,
                         "1");
               
               contentTypeFolder = new DBObject(DMSService.DBName , DmsContentTypeObject.TABLE.TABLE_NAME , contentTypeDefaulFolder , false,null);
               
               String tableId = (String) contentTypeFolder.getAttribute(DmsContentTypeObject.TABLE.TABLE_ID);
               String tableName = DmsStaticData.getInstance().getDmsTablesMap().get(tableId).getTableName();
               
               // ----------Insert To DMS_FOLDER
               DBObject tableObject = new DBObject(DMSService.DBName , tableName , null , false,null);
               tableObject.setAttribute(TABLE.NAME , name);
               tableObject.setAttribute(TABLE.NODEID , nodeId);
               tableObject.save();
               String tableObjectDKEY = tableObject.getID();
               
               // ----------Insert To DMS_FOLDER_CTTYPE
               DBObject folderCt = new DBObject(DMSService.DBName , HDS_CT_TABLE.TABLE_NAME , null , false,null);
               folderCt.setAttribute(HDS_CT_TABLE.NODE_ID , nodeId);
               folderCt.setAttribute(HDS_CT_TABLE.CONTENT_TYPE , contentTypeDefaulFolder);
               folderCt.setAttribute(HDS_CT_TABLE.RECORD_KEY , tableObjectDKEY);
               folderCt.save();
               
               /*
                * Get From DMSCTTYP2 DEAFULT CONTENTTYPE (1) GET TABLE NAME FROM IT
                * 
                * 
                * INSERT IN THIS TABLE NAME (A)
                * 
                * 
                * IN DMS_FOLDER CONTENT TYPE : Add nodeId add ContentType DKEY (here is the default) aDD record key of the new Insert from (A)
                */
               
               /*
                * The Old Code
                * 
                * DBObject tableObject = new DBObject(DMSService.DBName , tableName, null , false); tableObject.setAttribute(TABLE.NAME , name); tableObject.setAttribute(TABLE.NODEID , nodeId); tableObject.save();
                * 
                * 
                * DefaultFolderCTDbObject dfFolder = new DefaultFolderCTDbObject(); dfFolder.setAttribute(TABLE.NAME , name); dfFolder.save(); insert FROM CTType2 (dEF)
                */
               
          }
          catch (Exception e)
          {
               e.printStackTrace();
               clsStaticData.tra.error(e.getStackTrace().toString());
               throw new DMSException(DMS_ERROR.CONTENTTYPE_GET , e);
               
          }
          
          return success;
          
     }
     
     public static void rollBackRename(long folderId, String oldName)
     {
          try
          {
               JSONObject contentType = ContentTypeDBObject.getFolderContentTypeDataKey(folderId + "");
               DBObject ctObject = new DBObject(DMSService.DBName , contentType.getString("tableName") , contentType.getString("recordKey") , false,null);
               ctObject.setAttribute(DefaultFolderCTDbObject.TABLE.NAME , oldName);
               ctObject.save();
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
          }
          
     }
     
     public static void renameInContetType(long folderId, String newName) throws Exception
     {
          try
          {
               ConcurrentHashMap<String, TableDesc> dmsTablesMap = DmsStaticData.getInstance().getDmsTablesMap();
               ArrayList<Field> folderContentTypeWhere = new ArrayList<>();
               ObjectsFactory<DmsFolderContentTypeDBObject> folderContentTypeObjectsFact = new ObjectsFactory<DmsFolderContentTypeDBObject>(
                         DmsFolderContentTypeDBObject.class , DMSService.DBName , DmsFolderContentTypeDBObject.TABLE.TABLE_NAME);
               
               folderContentTypeWhere.add(new Field(DmsFolderContentTypeDBObject.TABLE.NODE_ID , folderId , Types.VARCHAR));
               
               DmsFolderContentTypeDBObject foldeContentTypeObj = folderContentTypeObjectsFact.GetObject(folderContentTypeWhere,null);
               
               DmsContentTypeObject dmsContentType = new DmsContentTypeObject(foldeContentTypeObj.getContentTypeId());
               
               DBObject ctObject = new DBObject(DMSService.DBName , dmsTablesMap.get(dmsContentType.getTableId()).getTableName() ,
                         foldeContentTypeObj.getRecordKey() , false,null);
               ctObject.setAttribute(DefaultFolderCTDbObject.TABLE.NAME , newName);
               ctObject.save();
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
               throw e;
          }
          
     }     
}
