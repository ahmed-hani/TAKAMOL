package es.cls.dms.dbo;

import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.core.tools.SqlTool;
import es.cls.dms.baseclass.DmsContentTypeManager;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.coreext.definitions.FilteredTableDesc;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.coreext.definitions.ViewList;
import es.cls.dms.coreext.definitions.ViewObject;
import es.cls.dms.coreext.definitions.ViewsFactory;
import es.cls.dms.dbo.mappings.ContentType;
import es.cls.dms.exception.DMSException;
import es.cls.dms.service.DMSService;

public class ContentTypeDBObject extends DMSObject
{
     
     public ContentTypeDBObject() throws Exception
     {
          super(TABLE.TABLE_NAME);
     }
     
     public ContentTypeDBObject(String Dkey) throws Exception
     {
          super(TABLE.TABLE_NAME , Dkey);
     }
     
     public static final String Folder   = "4";
     public static final String Record   = "3";
     
     public static final String Document = "1";
     
     public class TABLE
     {
          public static final String TABLE_NAME  = "DMSCONTENTTYPE";
          public static final String DKEY        = "DKEY";
          public static final String NAME        = "NAME";
          public static final String DESCRIPTION = "DESCRIPTION";
          public static final String CSTABLENAME = "CSTABLENAME";
          public static final String CSTABLEID   = "CSTABLEID";
          public static final String CREUSER     = "CREUSER";
          public static final String CREDATE     = "CREDATE";
          public static final String TYPE        = "TYPE";
          
     }
     
     public static String getTableNameByCTID(String contentTypeId) throws Exception
     {
          ContentTypeDBObject aContentType = new ContentTypeDBObject(contentTypeId);
          return aContentType.getStringAttribute(TABLE.CSTABLEID , null);
     }
     
     public String getCsTableName()
     {
          return (String) this.getAttribute(TABLE.CSTABLENAME);
          
     }
     
     public String getTableId()
     {
          return (String) this.getAttribute(TABLE.CSTABLEID);
          
     }
     
     public String getDkey()
     {
          return (String) this.getAttribute(TABLE.DKEY);
          
     }
     
     public String getDescription()
     {
          return (String) this.getAttribute(TABLE.DESCRIPTION);
          
     }
     
     public String getName()
     {
          return (String) this.getAttribute(TABLE.NAME);
          
     }
     
     public static List<ContentType> getAllContentTypes(String type) throws DMSException
     {
          List<ContentType> retContentTypes = new ArrayList<ContentType>();
          
          ContentType contentType = null;
          try
          {
               ObjectsFactory<ContentTypeDBObject> objectFactory = new ObjectsFactory<ContentTypeDBObject>(ContentTypeDBObject.class ,
                         getDMSDBName() , TABLE.TABLE_NAME);
               
               ObjectList<ContentTypeDBObject> objectList;
               
               List<Field> vFieldsRS = new ArrayList<>();
               vFieldsRS.add(new Field(TABLE.CSTABLEID));
               vFieldsRS.add(new Field(TABLE.NAME));
               vFieldsRS.add(new Field(TABLE.DESCRIPTION));
               vFieldsRS.add(new Field(TABLE.CREUSER));
               vFieldsRS.add(new Field(TABLE.TYPE));
               vFieldsRS.add(new Field(TABLE.CREDATE));
               vFieldsRS.add(new Field(TABLE.DKEY));
               
               List<Field> vFieldsWhere = new ArrayList<>();
               vFieldsWhere.add(new Field(TABLE.TYPE , type , Types.VARCHAR));
               
               objectList = objectFactory.list(vFieldsRS , vFieldsWhere,null);
               
               for (ContentTypeDBObject object : objectList)
               {
                    contentType = new ContentType();
                    contentType.setCsTableId(object.getStringAttribute(TABLE.CSTABLEID , null));
                    contentType.setName(object.getStringAttribute(TABLE.NAME , null));
                    contentType.setDescription(object.getStringAttribute(TABLE.DESCRIPTION , null));
                    contentType.setDKey(object.getStringAttribute(TABLE.DKEY , null));
                    retContentTypes.add(contentType);
                    
               }
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
               throw new DMSException(e.getMessage() , e.getStackTrace());
          }
          return retContentTypes;
     }
     
     public static JSONObject getFolderContentTypeDataKey(String nodeId) throws DMSException
     {
          
          String recordKey = "";
          String tableName = "";
          String contentTypeId = "";
          JSONObject data = null;
          try
          {
               ViewsFactory<ViewObject> viewFactory = new ViewsFactory<ViewObject>(ViewObject.class , getDMSDBName());
               
               ViewList<ViewObject> viewList;
               ObjectList<ContentTypeDBObject> objectList;
               List<Field> vFieldsWhere = null;
               List<Field> vFieldsRS = null;
               vFieldsWhere = new ArrayList<>();
               vFieldsWhere.add(new Field("NODEID" , nodeId , Types.VARCHAR));
               List<FilteredTableDesc> filteredList = new ArrayList<FilteredTableDesc>();
               
               FilteredTableDesc ctTypeTbl = new FilteredTableDesc(new TableDesc(getDMSDBName() , "DMSCONTENTTYPE") , null);
               FilteredTableDesc folderCtType = new FilteredTableDesc(new TableDesc(getDMSDBName() , "DMSFOLDER_CTTYPE") , null);
               filteredList.add(ctTypeTbl);
               filteredList.add(folderCtType);
               
               String sql = "SELECT DMSCONTENTTYPE.DKEY, DMSCONTENTTYPE.CSTABLENAME FROM  DMSCONTENTTYPE,DMSFOLDER_CTTYPE WHERE DMSFOLDER_CTTYPE.CONTENT_TYPE = DMSCONTENTTYPE.DKEY AND DMSFOLDER_CTTYPE.NODE_ID = ?";
               
               viewList = viewFactory.list(sql , filteredList , vFieldsWhere, null);
               
               for (ViewObject object : viewList)
               {
                    tableName = object.getStringAttribute("CSTABLENAME" , null);
                    contentTypeId = object.getStringAttribute("DKEY" , null);
                    break;
               }
               
               vFieldsRS = new ArrayList<>();
               vFieldsRS.add(new Field(TABLE.DKEY));
               
               ObjectsFactory<ContentTypeDBObject> objectFactory = new ObjectsFactory<ContentTypeDBObject>(ContentTypeDBObject.class ,
                         getDMSDBName() , tableName);
               objectList = objectFactory.list(vFieldsRS , vFieldsWhere,null);
               
               for (ContentTypeDBObject object : objectList)
               {
                    recordKey = object.getStringAttribute(TABLE.DKEY , null);
                    
               }
               
               data = new JSONObject();
               data.put("tableName" , tableName);
               data.put("recordKey" , recordKey);
               data.put("contentTypeId" , contentTypeId);
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
               throw new DMSException(e.getMessage() , e.getStackTrace());
          }
          
          return data;
          
     }
     
     public static void changeFolderContentType(long folderId, String name, String requestedContentType) throws DMSException
     {
          JSONObject folderData = ContentTypeDBObject.getFolderContentTypeDataKey(String.valueOf(folderId));
          DBUtil dbUtil = null;
          ResultSet result = null;
          DBObject dmsObj = null;
          DBObject newCtDbObject = null;
          try
          {
               if (!folderData.getString("contentTypeId").equalsIgnoreCase(requestedContentType))
               {
                    dbUtil = new DBUtil(getDMSDBName());
                    
                    List<Field> vFieldsRS = new ArrayList<>();
                    vFieldsRS.add(new Field(TABLE.DKEY));
                    
                    List<Field> vFieldsWhere = new ArrayList<>();
                    vFieldsWhere.add(new Field(DefaultFolderCTDbObject.HDS_CT_TABLE.NODE_ID , folderId , Types.VARCHAR));
                    result = dbUtil.execQueryPrepareStatement(DefaultFolderCTDbObject.HDS_CT_TABLE.TABLE_NAME , vFieldsRS , vFieldsWhere);
                    while (result.next())
                    {
                         dmsObj = new DBObject(DMSService.DBName , DefaultFolderCTDbObject.HDS_CT_TABLE.TABLE_NAME , result.getString(TABLE.DKEY) ,
                                   false,null);
                         dmsObj.setAttribute(DefaultFolderCTDbObject.HDS_CT_TABLE.CONTENT_TYPE , requestedContentType);
                         dmsObj.save();
                    }
                    
                    ContentTypeDBObject ct = new ContentTypeDBObject(requestedContentType);
                    
                    newCtDbObject = new DBObject(DMSService.DBName , ct.getCsTableName() , null , false,null);
                    newCtDbObject.setAttribute(DefaultFolderCTDbObject.TABLE.NODEID , folderId);
                    newCtDbObject.setAttribute(DefaultFolderCTDbObject.TABLE.NAME , name);
                    newCtDbObject.save();
                    SqlTool.deleteRecords(DMSService.DBName , folderData.getString("tableName") , DefaultFolderCTDbObject.TABLE.NODEID + " = '"
                              + folderId + "'");
                    
               }
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
               
          }
          finally
          {
               DBUtil.close(dbUtil);
               DBUtil.closeRS(result);
          }
          
     }
     
     public static void changeContentTypeIfChanged(long folderId, String newName, String record_Key, String requestedContentType)
               throws Exception
     {
         // JSONObject folderData = ContentTypeDBObject.getFolderContentTypeDataKey(String.valueOf(folderId));
       
          
          DefaultFolderCTDbObject contentTypeObject= new DmsContentTypeManager().getContentTypesFolder(String.valueOf(folderId));
          
          String contentTypeFolder=contentTypeObject.getAttribute(DefaultFolderCTDbObject.HDS_CT_TABLE.CONTENT_TYPE).toString();
        /*  
          String recordKey=   contentTypeObject.getAttribute(DefaultFolderCTDbObject.HDS_CT_TABLE.RECORD_KEY).toString();
          String FolderDKEY=contentTypeObject.getAttribute(DefaultFolderCTDbObject.HDS_CT_TABLE.DKEY).toString();
         */ 
          DBObject cttype=new DBObject(DMSService.DBName ,DmsContentTypeObject.TABLE.TABLE_NAME,contentTypeFolder,false,null);
          
          String tableID=cttype.getAttribute(DmsContentTypeObject.TABLE.TABLE_ID).toString();
          String tableName= DmsStaticData.getInstance().getDmsTablesMap().get(tableID).getTableName();

          
          DBUtil dbUtil = null;
          ResultSet result = null;
          DBObject dmsObj = null;
          try
          {
               if (!contentTypeFolder.equalsIgnoreCase(requestedContentType))
               {
                    dbUtil = new DBUtil(getDMSDBName());
                    
                    List<Field> vFieldsRS = new ArrayList<>();
                    vFieldsRS.add(new Field(TABLE.DKEY));
                    

                    //-------------------DMSFOLDER
                    DBObject newCtDbObject = new DBObject(DMSService.DBName ,tableName,null ,false,null );
                    newCtDbObject.setAttribute(DefaultFolderCTDbObject.TABLE.NODEID , folderId);
                    newCtDbObject.setAttribute(DefaultFolderCTDbObject.TABLE.NAME , newName);
                    newCtDbObject.save();
                    String newRECORD_KEY=  newCtDbObject.getID(); 
                    
                    List<Field> vFieldsWhere = new ArrayList<>();
                    vFieldsWhere.add(new Field(DefaultFolderCTDbObject.HDS_CT_TABLE.NODE_ID , folderId , Types.VARCHAR));
                    result = dbUtil.execQueryPrepareStatement(DefaultFolderCTDbObject.HDS_CT_TABLE.TABLE_NAME , vFieldsRS , vFieldsWhere);
                    
                    while (result.next())
                    {
                         dmsObj = new DBObject(DMSService.DBName , DefaultFolderCTDbObject.HDS_CT_TABLE.TABLE_NAME , result.getString(TABLE.DKEY) ,
                                   false,null);

                         //-------------DMSFOLDER_CTTYPE
                         dmsObj.setAttribute(DefaultFolderCTDbObject.HDS_CT_TABLE.CONTENT_TYPE , requestedContentType);
                         dmsObj.setAttribute(DefaultFolderCTDbObject.HDS_CT_TABLE.RECORD_KEY ,newRECORD_KEY);
                         dmsObj.save();
                    }
                    
                    //ContentTypeDBObject ct = new ContentTypeDBObject(requestedContentType);
      
                    SqlTool.deleteRecords(DMSService.DBName ,tableName, DefaultFolderCTDbObject.TABLE.DKEY + " = '"+ record_Key + "'");
               }
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
          }
          finally
          {
               DBUtil.close(dbUtil);
               DBUtil.closeRS(result);
          }
          
     }
          
}
