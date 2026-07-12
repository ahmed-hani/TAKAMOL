package es.cls.dms.baseclass;

import java.sql.ResultSet;
import java.sql.Types;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.XML;

import es.cls.DMSGetData;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.TableAPI;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.dbo.DmsFavoriteObject;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.doc.ESDocAPI;
import es.cls.hds.hdsTools;

public class DMSFavorites extends DMSBaseClass
{
     
     // private DBUtil dbUtil = null;
     
     public DMSFavorites()
     {
          // TODO Auto-generated constructor stub
     }
     
     public JSONArray getFavoritesTree(String parentNodeID, String userCode) throws Exception
     {
          
          JSONArray array1 = new JSONArray();
          JSONArray childrenArray = new JSONArray();
          
          String text = null;
          String parentText = null;
          JSONObject state = new JSONObject();
          DmsFavoriteObject parentObject = null;
          String language = CurrentESSession.getAttributeString("language1", "");
          try
          {
               openConnection(DMSService.DBName);
               
               if (parentNodeID == null || parentNodeID == "")
                    parentNodeID = "-1";
               for (DmsFavoriteObject favoriteObjectItem : getFavoritecontent(parentNodeID , userCode))
               {
                    JSONObject jo = new JSONObject();
                    jo.put("id" , favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.DKEY).toString());
                    text = (String) favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.NAME);
                    
                    if (!favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.NODE_TYPE).toString().equals("1"))
                    {
                         if (null != favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.DATA_URI).toString()
                                   && !favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.DATA_URI).toString().isEmpty())
                         {
                              jo.put("text" ,
                                        "\u003ca href=\u0027AisManager?Action=ViewDoc&Location="
                                                  + favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.DATA_URI).toString()
                                                  + "\u0027 onclick=\"OpenFavoriteFile(this,event,\u0027"
                                                  + favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.DATA_URI).toString()
                                                  + " \u0027); return false;\"  \u003e" + text + "\u003c/a\u003e");
                              jo.put("TYPE" , "document");
                         }
                         else
                         {
                              if(!parentNodeID.equals("-1")){
                              parentObject = new DmsFavoriteObject(parentNodeID);
                              parentText = (String) parentObject.getAttribute(DmsFavoriteObject.TABLE.NAME);
                              jo.put("parentText" , parentText);}
                              jo.put("text" , text);
                              jo.put("TYPE" , "record");
                             
                         }
                         jo.put("icon" , "FavoriteFile");
                         jo.put("nodeId" , favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.NODE_ID).toString());
                         jo.put("itemId" , favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.HDSDATALST_ID).toString());
                         state = new JSONObject();
                         state.put("opened" , true);
                         state.put("disabled" , false);
                         state.put("selected" , false);
                         jo.put("state" , state);
                    }
                    else
                    {
                         jo.put("text" , text);
                         jo.put("icon" , "FavoriteFolder");
                         state = new JSONObject();
                         state.put("opened" , false);
                         state.put("disabled" , false);
                         state.put("selected" , false);
                         jo.put("state" , state);
                    }
                    
                   
                    
                    jo.put("canberenamed" , false);
                    jo.put("hasuniquepermission" , false);
                   
                    jo.put("children" , true);
                    jo.put("data" , "");
                    jo.put("menus" , "");
                    
                    array1.put(jo);
               }
               
               childrenArray = new JSONArray();
               if (parentNodeID == "-1")
               {
                    
                    JSONObject childrenObject = new JSONObject();
                    
                    childrenObject.put("id" , -1);
                    childrenObject.put("text", clsStaticData.transKeyWord("MyFavorites", language));
                    childrenObject.put("icon" , "FavoriteFolder");
                    state.put("opened" , true);
                    childrenObject.put("state" , state);
                    childrenObject.put("children" , array1);
                    childrenObject.put("canberenamed" , false);
                    childrenObject.put("hasuniquepermission" , false);
                    
                    childrenArray.put(childrenObject);
               }
               else
               {
                    childrenArray = array1;
               }
          }
          finally
          {
               closeConnection();
          }
          return childrenArray;
     }
     
     public JSONObject getFavoritesRecords(String strParentNodeId, String userCode) throws Exception
     {
          JSONObject retVal = new JSONObject();
          JSONArray ja = new JSONArray();
          JSONObject tmpRetVal = new JSONObject();
          
          openConnection(DMSService.DBName);
          // ResultSet rs = null;
          try
          {
               
               ESDocAPI esDoc;
               
               for (DmsFavoriteObject favoriteObjectItem : getFavoritecontentWithType(strParentNodeId , userCode , "2"))
               {
                    
                    if (null != favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.DATA_URI).toString()
                              && !favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.DATA_URI).toString().isEmpty())
                    {
                         esDoc = new ESDocAPI(favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.DATA_URI).toString());
                         tmpRetVal.put("Name" , "\u003ca target='_blank' href='AisManager?Action=ViewDoc&Location=" + esDoc.getURI() + "' \u003e"
                                   + esDoc.getDocName() + "\u003c/a\u003e");
                         tmpRetVal.put("Uri" , esDoc.getURI());
                    }
                    else
                    {
                         tmpRetVal.put("Name" , favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.NAME).toString());
                    }
                    
                    tmpRetVal.put("NODE_ID" , favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.NODE_ID).toString());
                    tmpRetVal.put("HDSDATALST_ID" , favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.HDSDATALST_ID).toString());
                    // tmpRetVal.put("FavoriteId" , rs.getString("LOCATION"));
                    
                    tmpRetVal.put("Type" , favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.NODE_TYPE).toString());
                    
                    tmpRetVal.put("OwnerLoginName" , userCode);
                    tmpRetVal.put("SiteId" , favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.DKEY).toString());
                    tmpRetVal.put("WebId" , favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.DKEY).toString());
                    tmpRetVal.put("ParentListId" , strParentNodeId);
                    tmpRetVal.put("ItemId" , favoriteObjectItem.getAttribute(DmsFavoriteObject.TABLE.DKEY).toString());
                    tmpRetVal.put("ParentId" , strParentNodeId);
                    
                    ja.put(tmpRetVal);
                    tmpRetVal = new JSONObject();
                    
               }
               
          }
          finally
          {
               // dbUtil.close();
               closeConnection();
          }
          tmpRetVal.put("Name" , "");
          
          tmpRetVal.put("Value" , "FavoriteActions");
          
          tmpRetVal.put("Type" , "FavoriteActions");
          
          tmpRetVal.put("Hidden" , false);
          
          retVal.append("ColumnsHeader" , tmpRetVal);
          
          tmpRetVal = new JSONObject();
          
          tmpRetVal.put("Name" , "Name");
          
          tmpRetVal.put("Value" , "Name");
          
          tmpRetVal.put("Type" , "text");
          
          tmpRetVal.put("Hidden" , false);
          
          retVal.append("ColumnsHeader" , tmpRetVal);
          retVal.put("DataSource" , ja);
          
          return retVal;
     }
     
     public JSONObject addFavoriteFolder(String strParentNode, String favName, String userCode) throws Exception
     {
          openConnection(DMSService.DBName);
          JSONObject jo = new JSONObject();
          String dataUri = null;
          
          String strNodeType = "1";
          String strCreUser = userCode;
          
          ResultSet rs = null;
          try
          {
               if (cheackFileNameInFavorite(strParentNode , favName , userCode))
               {
                    jo.put("d" , "</exists>");
               }
               /*
                * rs = dbUtil.execQueryPrepareStatement(strFavTableName , "SELECT * FROM " + strFavTableName + " WHERE PARENT='" + strParentNode + "' AND CREUSER='" + strCreUser + "' AND NAME='" + favName + "'" , null , ResultSet.TYPE_SCROLL_INSENSITIVE , ResultSet.CONCUR_READ_ONLY); // rs = dbUtil.execQuery("SELECT * FROM '"+strFavTableName+"' WHERE CREUSER='"+strCreUser+"' AND NAME='"+favName+"' AND PARENT='"+strParentNode+"'");
                * 
                * if (rs.next()) { jo.put("d" , "</exists>"); // jo.put("d","The file or folder name already exists"); }
                */
               else
               {
                    DmsFavoriteObject favoriteObject = new DmsFavoriteObject();
                    favoriteObject.setAttribute(DmsFavoriteObject.TABLE.NAME , favName);
                    favoriteObject.setAttribute(DmsFavoriteObject.TABLE.DATA_URI , dataUri);
                    favoriteObject.setAttribute(DmsFavoriteObject.TABLE.NODE_TYPE , strNodeType);
                    /*
                     * favoriteObject.setAttribute(DmsFavoriteObject.TABLE.NODE_ID , strLocation); favoriteObject.setAttribute(DmsFavoriteObject.TABLE.HDSDATALST_ID, strLocation);
                     */
                    favoriteObject.setAttribute(DmsFavoriteObject.TABLE.PARENT , strParentNode);
                    favoriteObject.setAttribute(DmsFavoriteObject.TABLE.CREUSER , strCreUser);
                    favoriteObject.save();
                    
                    if (favoriteObject.getID() != null)
                    {
                         jo.put("d" , "1");
                    }
                    else
                    {
                         jo.put("d" , "Error Saving");
                    }
                    
               }
          }
          catch (Exception ex)
          {
               ex.printStackTrace();
          }
          finally
          {
               DBUtil.closeRS(rs);
               closeConnection();
          }
          return jo;
          
     }
     
     public JSONObject deleteFavoriteFolder(String folderid, String userCode) throws Exception
     {
          DmsFavoriteObject favoriteObject = new DmsFavoriteObject(folderid);
          if (favoriteObject.getAttribute("CREUSER").equals(userCode))
               favoriteObject.delete();
          return new JSONObject().put("d" , "1");
     }
     
     public JSONObject saveFavorites(long nodeID, String parentFolderFavoritId, String fileId, String favName, String userCode, boolean isDocument)
               throws Exception
     {
          JSONObject jo = new JSONObject();
          
          String dataUri = null;
          String strNodeType = "2";

          List<ESDocAPI> esDocs = null;
          
          if (isDocument)
          {
               esDocs = new DmsRecordManager().getRecordDocs(hdsTools.T_HDSDATALST.TableName, fileId, null); 
               dataUri = esDocs.get(0).getURI();
          }
          else
          {
               dataUri = "";
          }
          
          try
          {
               
               if (cheackFileNameInFavorite(parentFolderFavoritId , favName , userCode))
               {
                    jo.put("d" , "</exists>");
               }
               else
               {
                    DmsFavoriteObject favoriteObject = new DmsFavoriteObject();
                    favoriteObject.setAttribute(DmsFavoriteObject.TABLE.NAME , favName);
                    favoriteObject.setAttribute(DmsFavoriteObject.TABLE.DATA_URI , dataUri);
                    favoriteObject.setAttribute(DmsFavoriteObject.TABLE.NODE_TYPE , strNodeType);
                    favoriteObject.setAttribute(DmsFavoriteObject.TABLE.NODE_ID , nodeID);
                    favoriteObject.setAttribute(DmsFavoriteObject.TABLE.PARENT , parentFolderFavoritId);
                    favoriteObject.setAttribute(DmsFavoriteObject.TABLE.CREUSER , userCode);
                    favoriteObject.setAttribute(DmsFavoriteObject.TABLE.HDSDATALST_ID , fileId);
                    
                    favoriteObject.save();
                    
                    if (favoriteObject.getID() != null)
                    {
                         jo.put("d" , "1");
                    }
                    else
                    {
                         jo.put("d" , "2");
                    }
               }
          }
          catch (Exception ex)
          {
               ex.printStackTrace();
               throw ex;
          }
          return jo;
     }
     
     public boolean cheackFileNameInFavorite(String favorideId, String FileName, String userCode) throws DMSException
     {
          
          /*
           * 
           * SELECT * FROM DMSFAVORITESTABLE WHERE PARENT='favorideId'AND CREUSER='admin' AND NAME='FileOrFavoridName'
           */
          boolean cheack = false;
          try
          {
               
               List<Field> vFieldsWhereNodeId = new ArrayList<>();
               vFieldsWhereNodeId.add(new Field(DmsFavoriteObject.TABLE.PARENT , favorideId , Types.INTEGER));
               vFieldsWhereNodeId.add(new Field(DmsFavoriteObject.TABLE.CREUSER , userCode , Types.INTEGER));
               vFieldsWhereNodeId.add(new Field(DmsFavoriteObject.TABLE.NAME , FileName , Types.INTEGER));
               
               StringBuffer queryBuffer = new StringBuffer();
               
               queryBuffer.append(DmsQueries.SELECT_EXPRESSION);
               queryBuffer.append(DmsQueries.STAR);
               
               queryBuffer.append(DmsQueries.FROM_EXPRESSION);
               queryBuffer.append(DmsFavoriteObject.TABLE.TABLE_NAME);
               
               queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
               queryBuffer.append(
                         MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsFavoriteObject.TABLE.TABLE_NAME , DmsFavoriteObject.TABLE.PARENT));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               queryBuffer.append(DmsQueries.AND_EXPRESSION);
               
               queryBuffer.append(
                         MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsFavoriteObject.TABLE.TABLE_NAME , DmsFavoriteObject.TABLE.CREUSER));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               queryBuffer.append(DmsQueries.AND_EXPRESSION);
               
               queryBuffer.append(
                         MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsFavoriteObject.TABLE.TABLE_NAME , DmsFavoriteObject.TABLE.NAME));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               
               ObjectList<DmsFavoriteObject> listDmsFavorite = new ObjectsFactory<DmsFavoriteObject>(DmsFavoriteObject.class , DMSService.DBName ,
                         DmsFavoriteObject.TABLE.TABLE_NAME).listByStatment(queryBuffer.toString() , vFieldsWhereNodeId,null);
               if (listDmsFavorite.size() > 0)
               {
                    
                    cheack = true;
               }
          }
          catch (Exception e)
          {
               cheack = true;
               throw new DMSException(DMS_ERROR.GetNodeContenTypeSelected , e);
          }
          
          return cheack;
          
     }
     
     public ObjectList<DmsFavoriteObject> getFavoritecontent(String favorideId, String userCode) throws DMSException
     {
          
          /*
           * 
           * SELECT * FROM DMSFAVORITESTABLE WHERE PARENT='favorideId'AND CREUSER='admin'
           */
          
          try
          {
               
               List<Field> vFieldsWhereNodeId = new ArrayList<>();
               vFieldsWhereNodeId.add(new Field(DmsFavoriteObject.TABLE.PARENT , favorideId , Types.INTEGER));
               vFieldsWhereNodeId.add(new Field(DmsFavoriteObject.TABLE.CREUSER , userCode , Types.INTEGER));
               
               StringBuffer queryBuffer = new StringBuffer();
               
               queryBuffer.append(DmsQueries.SELECT_EXPRESSION);
               queryBuffer.append(DmsQueries.STAR);
               
               queryBuffer.append(DmsQueries.FROM_EXPRESSION);
               queryBuffer.append(DmsFavoriteObject.TABLE.TABLE_NAME);
               
               queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
               queryBuffer.append(
                         MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsFavoriteObject.TABLE.TABLE_NAME , DmsFavoriteObject.TABLE.PARENT));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               queryBuffer.append(DmsQueries.AND_EXPRESSION);
               
               queryBuffer.append(
                         MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsFavoriteObject.TABLE.TABLE_NAME , DmsFavoriteObject.TABLE.CREUSER));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               
               queryBuffer.append(DmsQueries.AND_EXPRESSION);
               queryBuffer.append(DmsQueries.OPENING_BRACKET);
               queryBuffer.append(DmsFavoriteObject.TABLE.NODE_TYPE);
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
               queryBuffer.append("1");
               
               queryBuffer.append(DmsQueries.OR_EXPRESSION);
               
               queryBuffer.append(DmsQueries.OPENING_BRACKET);
               queryBuffer.append(DmsFavoriteObject.TABLE.NODE_TYPE);
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
               queryBuffer.append("2");
               queryBuffer.append(DmsQueries.AND_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsFavoriteObject.TABLE.TABLE_NAME ,
                         DmsFavoriteObject.TABLE.HDSDATALST_ID));
               queryBuffer.append(DmsQueries.IN_EXPRESSION);
               queryBuffer.append(DmsQueries.OPENING_BRACKET);
               queryBuffer.append(DmsQueries.SELECT_EXPRESSION);
               queryBuffer.append(hdsTools.T_HDSDATALST.DKEY);
               
               queryBuffer.append(DmsQueries.FROM_EXPRESSION);
               
               queryBuffer.append(hdsTools.T_HDSDATALST.TableName);
               
               queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
               
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , hdsTools.T_HDSDATALST.TableName , hdsTools.T_HDSDATALST.NODE_ID));
               queryBuffer.append(DmsQueries.NOT_EQUAL_EXPRESSION);
               
               queryBuffer.append(DmsQueries.SIMPLE_QUOTE);
               queryBuffer.append(clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , ParameterNames.RECYCLE_BIN_FOLDER , "1"));
               queryBuffer.append(DmsQueries.SIMPLE_QUOTE);

               queryBuffer.append(" and HDSDATALST.CREATED_BY_DEPT = '"+CurrentESSession.getAttribute("dmsUserDefaultDepartmentId")+"' ");
               
               queryBuffer.append(DmsQueries.CLOSING_BRACKET);
               queryBuffer.append(DmsQueries.CLOSING_BRACKET);
               queryBuffer.append(DmsQueries.CLOSING_BRACKET);
               
               ObjectList<DmsFavoriteObject> listFavorite = new ObjectsFactory<DmsFavoriteObject>(DmsFavoriteObject.class , DMSService.DBName ,
                         DmsFavoriteObject.TABLE.TABLE_NAME).listByStatment(queryBuffer.toString() , vFieldsWhereNodeId,null);
               
               return listFavorite;
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.GetNodeContenTypeSelected , e);
          }
          
     }
     
     public ObjectList<DmsFavoriteObject> getFavoritecontentWithType(String favorideId, String userCode, String nodeType) throws DMSException
     {
          
          /*
           * 
           * SELECT * FROM DMSFAVORITESTABLE WHERE PARENT='favorideId'AND CREUSER='admin'
           */
          
          try
          {
               
               List<Field> vFieldsWhereNodeId = new ArrayList<>();
               vFieldsWhereNodeId.add(new Field(DmsFavoriteObject.TABLE.PARENT , favorideId , Types.INTEGER));
               vFieldsWhereNodeId.add(new Field(DmsFavoriteObject.TABLE.CREUSER , userCode , Types.INTEGER));
               vFieldsWhereNodeId.add(new Field(DmsFavoriteObject.TABLE.NODE_TYPE , nodeType , Types.INTEGER));
               
               StringBuffer queryBuffer = new StringBuffer();
               
               queryBuffer.append(DmsQueries.SELECT_EXPRESSION);
               queryBuffer.append(DmsQueries.STAR);
               
               queryBuffer.append(DmsQueries.FROM_EXPRESSION);
               queryBuffer.append(DmsFavoriteObject.TABLE.TABLE_NAME);
               
               queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
               queryBuffer.append(
                         MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsFavoriteObject.TABLE.TABLE_NAME , DmsFavoriteObject.TABLE.PARENT));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               queryBuffer.append(DmsQueries.AND_EXPRESSION);
               
               queryBuffer.append(
                         MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsFavoriteObject.TABLE.TABLE_NAME , DmsFavoriteObject.TABLE.CREUSER));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               queryBuffer.append(DmsQueries.AND_EXPRESSION);
               
               queryBuffer.append(
                         MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsFavoriteObject.TABLE.TABLE_NAME , DmsFavoriteObject.TABLE.NODE_TYPE));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               
               ObjectList<DmsFavoriteObject> listFavorite = new ObjectsFactory<DmsFavoriteObject>(DmsFavoriteObject.class , DMSService.DBName ,
                         DmsFavoriteObject.TABLE.TABLE_NAME).listByStatment(queryBuffer.toString() , vFieldsWhereNodeId,null);
               
               return listFavorite;
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.GetNodeContenTypeSelected , e);
          }
          
     }
     
     public JSONObject getFavDataTableRecs(String maxRows2, String filterConditions, clsParams params, String userCode2) throws Exception
     {
          int totalNumberOfRecords = 0;
          int nbRecords = 0;
          JSONObject finalRet = new JSONObject();
          JSONObject retObject = new JSONObject();
          TableAPI tbApi = new TableAPI(DMSService.DBName , strFavTableName);
          JSONObject tableHeads = DMSGetData.geNodeContentTypeMinHeaders(tbApi.getTable().getTableID());
          JSONArray headers = tableHeads.getJSONArray("ColumnsHeader");
          
          int column = Integer.valueOf(params.getParam("order[0][column]"));
          String orderBycolumnName = params.getParam("columns[" + column + "][data]");
          String dir = params.getParam("order[0][dir]");
          
          TreeMap<String, String[]> extraParams = null;
          if (column >= 2)
          {
               
               extraParams = new TreeMap<String, String[]>();
               
               extraParams.put("OrderBy" , new String[] {
                         orderBycolumnName });
               extraParams.put("SortType" , new String[] {
                         dir });
               
          }
          
          String resJson = DMSGetData.getTableXMLData(strFavTableName , filterConditions , params , extraParams , false , null);
          
          JSONObject xmlJson = XML.toJSONObject(resJson.trim());
          
          String currtotalNumberOfRecords = xmlJson.getJSONObject(strFavTableName).get("RecordCount").toString();
          totalNumberOfRecords = Integer.valueOf(totalNumberOfRecords) + Integer.valueOf(currtotalNumberOfRecords);
          
          nbRecords = Integer.valueOf(xmlJson.getJSONObject(strFavTableName).get("NumberOfRecords").toString());
          
          JSONArray records = new JSONArray();
          if (nbRecords != 0)
          {
               if (nbRecords > 1)
                    records = xmlJson.getJSONObject(strFavTableName).getJSONArray("record");
               else
               {
                    
                    records.put(xmlJson.getJSONObject(strFavTableName).getJSONObject("record"));
               }
          }
          
          if (nbRecords > 0)
          {
               for (int recordNb = 0; recordNb < records.length(); recordNb++)
               {
                    
                    JSONObject header = null;
                    String value = "";
                    boolean hidden;
                    
                    retObject = new JSONObject();
                    for (int i = 0; i < headers.length(); i++)
                    {
                         header = headers.getJSONObject(i);
                         value = header.getString("Value");
                         hidden = Boolean.valueOf(header.getString("Hidden"));
                         if (header.has("is") && !hidden)
                         {
                              if (records.getJSONObject(recordNb).getJSONObject(value).has("content"))
                              {
                                   
                                   retObject.put(value , records.getJSONObject(recordNb).getJSONObject(value).getString("content"));
                              }
                         }
                         
                    }
                    finalRet.append("aaData" , retObject);
               }
               
          }
          
          if (nbRecords == 0)
          {
               finalRet.put("aaData" , new JSONObject());
               finalRet.put("iTotalRecords" , nbRecords);
               finalRet.put("iTotalDisplayRecords" , totalNumberOfRecords);
          }
          
          finalRet.put("iTotalRecords" , nbRecords);
          finalRet.put("iTotalDisplayRecords" , totalNumberOfRecords);
          
          return finalRet;
     }     
     
}
