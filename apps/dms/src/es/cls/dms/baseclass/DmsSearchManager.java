package es.cls.dms.baseclass;

import java.util.List;
import java.util.TreeMap;

import org.apache.commons.lang.StringEscapeUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.XML;

import es.cls.DMSGetData;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.session.CurrentESSession;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.dbo.DmsSavedQueryDBObject;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.hds.hdsNode;
import es.cls.hds.hdsTools;

public class DmsSearchManager
{
     /**
     * Save advanced Search Query
     * @param QUERY
     * @param NODE_ID
     * @param CONTENT_TYPE_ID
     * @param QUERY_NAME
     * @param QUERY_DESC
     * @param INCLUDE_SUB
     * @param TABLENAME
     * @throws DMSException
     */
    public void saveAdvSearchQuery(String QUERY, String NODE_ID, String CONTENT_TYPE_ID, String QUERY_NAME, String QUERY_DESC, String INCLUDE_SUB,
               String TABLENAME) throws DMSException
     {
          
          try
          {
               
               DmsSavedQueryDBObject savedQuery = new DmsSavedQueryDBObject();
               savedQuery.setAttribute(DmsSavedQueryDBObject.TABLE.QUERY , QUERY);
               
               savedQuery.setAttribute(DmsSavedQueryDBObject.TABLE.NODE_ID , NODE_ID);
               savedQuery.setAttribute(DmsSavedQueryDBObject.TABLE.CONTENT_TYPE_ID , CONTENT_TYPE_ID);
               savedQuery.setAttribute(DmsSavedQueryDBObject.TABLE.QUERY_NAME , QUERY_NAME);
               savedQuery.setAttribute(DmsSavedQueryDBObject.TABLE.QUERY_DESC , QUERY_DESC);
               savedQuery.setAttribute(DmsSavedQueryDBObject.TABLE.INCLUDE_SUB , INCLUDE_SUB);
               savedQuery.setAttribute(DmsSavedQueryDBObject.TABLE.TABLENAME , TABLENAME);
               savedQuery.setAttribute(DmsSavedQueryDBObject.TABLE.USER_CODE , CurrentESSession.getUserCode());
               
               savedQuery.save();
               
          }
          catch (Exception e)
          {
               e.printStackTrace();
               throw new DMSException(DMS_ERROR.DBSAVE_ERROR , e);
          }
          finally
          {
               
          }
          
     }
     
     /**
     * Delete Advanced Search Query 
     * @param queryIds
     * @throws DMSException
     */
    public void deleteAdvQueries(List<String> queryIds) throws DMSException
     {
          DmsSavedQueryDBObject savedQuery = null;
          
          ObjectsFactory<DmsSavedQueryDBObject> savedQueriesFactory = null;
          ObjectList<DmsSavedQueryDBObject> savedQueriestoDeleteList = null;
          try
          {
               
               savedQueriestoDeleteList = new ObjectList<DmsSavedQueryDBObject>();
               savedQueriesFactory = new ObjectsFactory<DmsSavedQueryDBObject>(DmsSavedQueryDBObject.class , DMSService.DBName ,
                         DmsSavedQueryDBObject.TABLE.TABLE_NAME);
               
               for (String queryId : queryIds)
               {
                    savedQuery = new DmsSavedQueryDBObject(queryId);
                    savedQueriestoDeleteList.add(savedQuery);
                    
               }
               
               savedQueriesFactory.deleteBatch(savedQueriestoDeleteList);
               
          }
          catch (Exception e)
          {
               e.printStackTrace();
               throw new DMSException(DMS_ERROR.DBSAVE_ERROR , e);
          }
          finally
          {
               
          }
          
     }
     
     /**
     * Get saved Queries datatable 
     * @param params
     * @return
     * @throws DMSException
     */
    public JSONObject getSavedQueries(clsParams params) throws DMSException
     {
          
          int totalNumberOfRecords = 0;
          int nbRecords = 0;
          JSONObject finalRet = new JSONObject();
          JSONObject retObject = new JSONObject();
          try
          {
               TableDesc tbApi = new TableDesc(DMSService.DBName , DmsSavedQueryDBObject.TABLE.RELATED_VIEW_NAME);
               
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
               
               String resJson = DMSGetData.getTableXMLData(DmsSavedQueryDBObject.TABLE.RELATED_VIEW_NAME ,
                         DmsSavedQueryDBObject.TABLE.USER_CODE + DmsQueries.EQUAL_EXPRESSION + "'" + CurrentESSession.getUserCode() + "'" , params ,
                         extraParams , false , null);
               
               JSONObject xmlJson = XML.toJSONObject(resJson.trim());
               System.out.println(xmlJson.toString());
               String currtotalNumberOfRecords = xmlJson.getJSONObject(DmsSavedQueryDBObject.TABLE.RELATED_VIEW_NAME).get("RecordCount").toString();
               totalNumberOfRecords = Integer.valueOf(totalNumberOfRecords) + Integer.valueOf(currtotalNumberOfRecords);
               
               nbRecords = Integer.valueOf(xmlJson.getJSONObject(DmsSavedQueryDBObject.TABLE.RELATED_VIEW_NAME).get("NumberOfRecords").toString());
               
               JSONArray records = new JSONArray();
               if (nbRecords != 0)
               {
                    if (nbRecords > 1)
                         records = xmlJson.getJSONObject(DmsSavedQueryDBObject.TABLE.RELATED_VIEW_NAME).getJSONArray("record");
                    else
                    {
                         
                         records.put(xmlJson.getJSONObject(DmsSavedQueryDBObject.TABLE.RELATED_VIEW_NAME).getJSONObject("record"));
                    }
               }
               
               if (nbRecords > 0)
               {
                    for (int recordNb = 0; recordNb < records.length(); recordNb++)
                    {
                         retObject = new JSONObject();
                         for (String field : tbApi.getAllFieldsCollection())
                         {
                              if (records.getJSONObject(recordNb).has(field))
                                   if (records.getJSONObject(recordNb).getJSONObject(field).has("content"))
                                        retObject.put(field , records.getJSONObject(recordNb).getJSONObject(field).getString("content"));
                                   else
                                   {
                                        if (records.getJSONObject(recordNb).getJSONObject(field).has("CRITERIA"))
                                             retObject.put(field , XML.toString(records.getJSONObject(recordNb).getJSONObject(field)));
                                        else
                                             retObject.put(field , "");
                                        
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
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.FOLDER_SEARCH_ERROR , e);
          }
          finally
          {}
     }
     
     public JSONObject getFolderSearchRecords(clsParams params, String nameSearch) throws DMSException
     {
          
          int totalNumberOfRecords = 0;
          int nbRecords = 0;
          String rootNode = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , ParameterNames.DMS_ROOT_FOLDER , "-99");
          DBUtil hdsDbUtil = null;
          JSONObject finalRet = new JSONObject();
          JSONObject retObject = new JSONObject();
          hdsNode node = null;
          String folderSearchTableView = hdsTools.T_HDSNODE.TableName+"_FOLDER_SEARCH";
          try
          {
               hdsDbUtil = new DBUtil(DMSService.DBName);
               TableDesc tbApi = new TableDesc(DMSService.DBName , folderSearchTableView);
               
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
               
               String resJson = DMSGetData.getTableXMLData(folderSearchTableView ,
                       " lower(" + hdsTools.T_HDSNODE.NAME + ") " + DmsQueries.LIKE + "N'%" + StringEscapeUtils.escapeSql(nameSearch) + "%' or lower(NAME_AR) like N'%"+ StringEscapeUtils.escapeSql(nameSearch) +"%' " , params , extraParams ,
                       false , null);
               resJson = resJson.replaceAll("&", "&amp;");
               JSONObject xmlJson = XML.toJSONObject(resJson.trim());
               
               String currtotalNumberOfRecords = xmlJson.getJSONObject(folderSearchTableView).get("RecordCount").toString();
               totalNumberOfRecords = Integer.valueOf(totalNumberOfRecords) + Integer.valueOf(currtotalNumberOfRecords);
               
               nbRecords = Integer.valueOf(xmlJson.getJSONObject(folderSearchTableView).get("NumberOfRecords").toString());
               
               JSONArray records = new JSONArray();
               if (nbRecords != 0)
               {
                    if (nbRecords > 1)
                         records = xmlJson.getJSONObject(folderSearchTableView).getJSONArray("record");
                    else
                    {
                         
                         records.put(xmlJson.getJSONObject(folderSearchTableView).getJSONObject("record"));
                    }
               }
               
               if (nbRecords > 0)
               {
                    for (int recordNb = 0; recordNb < records.length(); recordNb++)
                    {
                         retObject = new JSONObject();
                         for (String field : tbApi.getAllFieldsCollection())
                         {
                              if (records.getJSONObject(recordNb).has(field))
                                   retObject.put(field , records.getJSONObject(recordNb).getJSONObject(field).getString("content"));
                              
                         }
                         
                         node = new hdsNode(Long.valueOf(retObject.getString("DKEY")) , hdsDbUtil , hdsDbUtil , CurrentESSession.getUserCode());
                         
                         String idRootPath = node.getIDPathFromRoot();
                         
                         if (idRootPath.contains("/" + rootNode + "/") || idRootPath.startsWith(rootNode + "/") || idRootPath.equals(rootNode))
                         {
                              if (idRootPath.contains("/" + rootNode + "/"))
                              {
                                   retObject.put("PATH_ID" , idRootPath.substring(idRootPath.indexOf("/" + rootNode + "/") + rootNode.length() + 1 ,
                                             idRootPath.length()) + "/" + retObject.getString("DKEY"));
                              }
                              else if (idRootPath.startsWith(rootNode + "/"))
                              {
                                   retObject.put("PATH_ID" ,
                                             idRootPath.substring(rootNode.length() + 1 , idRootPath.length()) + "/" + retObject.getString("DKEY"));
                              }
                              else if (idRootPath.equals(rootNode))
                              {
                                   retObject.put("PATH_ID" , retObject.getString("DKEY"));
                              }
                              
                              finalRet.append("aaData" , retObject);
                         }
                         
                         hdsNode.closeNodeCnx(node);
                    }
                    
               }
               
               if (nbRecords == 0 || !finalRet.has("aaData"))
               {
                    finalRet.put("aaData" , new JSONObject());
                    finalRet.put("iTotalRecords" , nbRecords);
                    finalRet.put("iTotalDisplayRecords" , totalNumberOfRecords);
               }
               
               finalRet.put("iTotalRecords" , nbRecords);
               finalRet.put("iTotalDisplayRecords" , totalNumberOfRecords);
               
               return finalRet;
          }
          catch (Exception e)
          {
        	  e.printStackTrace();
               throw new DMSException(DMS_ERROR.FOLDER_SEARCH_ERROR , e);
          }
          finally
          {
               DBUtil.close(hdsDbUtil);
               hdsNode.closeNodeCnx(node);
          }
     }

}
