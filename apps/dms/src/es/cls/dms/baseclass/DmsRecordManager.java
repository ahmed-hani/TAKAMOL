package es.cls.dms.baseclass;

import java.io.File;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.TreeMap;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.XML;

import com.sun.star.lang.IllegalArgumentException;

import es.cls.DMSGetData;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.StringUtil;
import es.cls.core.tools.clsESDateTool;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.coreext.definitions.RecordVersionDBObject;
import es.cls.dms.dbo.AuditTrailDbObject;
import es.cls.dms.dbo.DMSObject;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.dbo.HdsDataListDbObject;
import es.cls.dms.dbo.utilities.DMSAuditTrailEnum;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.doc.ESDocAPI;
import es.cls.hds.hdsNode;
import es.cls.hds.hdsTools;

public class DmsRecordManager
{
     
     public List<ESDocAPI> getRecordDocs(String hdsTableName, String hdsDataLstId, DMSModifyFcts modify) throws DMSException, Exception
     {
          HdsDataListDbObject hdsObj = null;
          
          List<ESDocAPI> esDocs = new ArrayList<ESDocAPI>();
          String objTableName = StringUtils.EMPTY;
          String objDkey = StringUtils.EMPTY;
          String tableName = StringUtils.EMPTY;
          
          hdsObj = new HdsDataListDbObject(hdsDataLstId);
          DMSObject recordObject = null;
          
          if(hdsObj != null && hdsObj.exists())
          {
        	objDkey = hdsObj.getObjDkey();
        	objTableName = hdsObj.getObjTablename();
        	tableName = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(objTableName).getTableId();
        	
        	recordObject = new DMSObject(DmsStaticData.getInstance().getDmsTablesMap().get(tableName).getTableName(), objDkey);
        	if(recordObject != null && recordObject.exists())
        	{
        		esDocs.addAll(Arrays.asList(recordObject.getAttachedFiles())); 
        	}
          }

          return esDocs;
          
     }
     
     public JSONObject getRecordsVersionsDataTable(clsParams params, String hdsDataLstId) throws Exception
     {
          
          HdsDataListDbObject hdsObject = new HdsDataListDbObject(hdsDataLstId);
          DmsContentTypeObject recordContentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(hdsObject.getObjTablename());
          TableDesc recTableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(recordContentType.getTableId());
          
          int totalNumberOfRecords = 0;
          int nbRecords = 0;
          // String rootNode = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , ParameterNames.DMS_ROOT_FOLDER , "-99");
          JSONObject finalRet = new JSONObject();
          JSONObject retObject = new JSONObject();
          hdsNode node = null;
          try
          {
               TableDesc tbApi = new TableDesc(clsStaticData.dPortalDBName , RecordVersionDBObject.TABLE.DB_TABLE_NAME);
               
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
               
               String resJson = DMSGetData.getTableXMLData(clsStaticData.dPortalDBName , RecordVersionDBObject.TABLE.DB_TABLE_NAME ,
                         RecordVersionDBObject.TABLE.DBKEY + DmsQueries.EQUAL_EXPRESSION + clsStaticData.getInstance().getDBKey(DMSService.DBName)
                                   + DmsQueries.AND_EXPRESSION + RecordVersionDBObject.TABLE.TABLEKEY + DmsQueries.EQUAL_EXPRESSION
                                   + recordContentType.getTableId() + DmsQueries.AND_EXPRESSION + RecordVersionDBObject.TABLE.RECORDKEY
                                   + DmsQueries.EQUAL_EXPRESSION + hdsObject.getObjDkey() ,
                         params , extraParams , false , null);
               
               JSONObject xmlJson = XML.toJSONObject(resJson.trim());
               
               String currtotalNumberOfRecords = xmlJson.getJSONObject(RecordVersionDBObject.TABLE.DB_TABLE_NAME).get("RecordCount").toString();
               totalNumberOfRecords = Integer.valueOf(totalNumberOfRecords) + Integer.valueOf(currtotalNumberOfRecords);
               
               nbRecords = Integer.valueOf(xmlJson.getJSONObject(RecordVersionDBObject.TABLE.DB_TABLE_NAME).get("NumberOfRecords").toString());
               
               JSONArray records = new JSONArray();
               if (nbRecords != 0)
               {
                    if (nbRecords > 1)
                         records = xmlJson.getJSONObject(RecordVersionDBObject.TABLE.DB_TABLE_NAME).getJSONArray("record");
                    else
                    {
                         
                         records.put(xmlJson.getJSONObject(RecordVersionDBObject.TABLE.DB_TABLE_NAME).getJSONObject("record"));
                    }
               }
               
               if (nbRecords > 0)
               {
                    DBObject object = new DBObject(hdsObject.getDBName() , recTableDesc.getTableName() , hdsObject.getObjDkey() , false,null);
                    
                    for (int recordNb = 0; recordNb < records.length(); recordNb++)
                    {
                         retObject = new JSONObject();
                         JSONObject fieldValue;
                         for (String field : tbApi.getAllFieldsCollection())
                         {
                              if (field.equals(RecordVersionDBObject.TABLE.CONTENT))
                              {
                                   fieldValue = records.getJSONObject(recordNb).getJSONObject(field);
                                   if (fieldValue.has("record"))
                                   {
                                        retObject.put("ContentJson" , fieldValue);
                                        retObject.put("isCurrentVersion" , "false");
                                   }
                                   else
                                   {
                                        retObject.put("ContentJson" ,
                                                  XML.toJSONObject(getXmlForVersion(recTableDesc , recTableDesc.getAllFieldsCollection() , object)));
                                        retObject.put("isCurrentVersion" , "true");
                                   }
                                   
                              }
                              if (records.getJSONObject(recordNb).has(field))
                              {
                                   fieldValue = records.getJSONObject(recordNb).getJSONObject(field);
                                   if (fieldValue.has("content"))
                                        retObject.put(field , fieldValue.getString("content"));
                                   else
                                        retObject.put(field , "");
                              }
                              
                         }
                         
                         finalRet.append("aaData" , retObject);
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
               throw new DMSException(DMS_ERROR.FOLDER_SEARCH_ERROR , e);
          }
          finally
          {
               hdsNode.closeNodeCnx(node);
          }
     }
     
     public void restoreRecordVersion(String hdsDataListId, String majorVersion, String minorVersion, String modificationVersion) throws Exception
     {
          HdsDataListDbObject hdsObject = new HdsDataListDbObject(hdsDataListId);
          String dbName = hdsObject.getDBName();
          String tableId = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(hdsObject.getObjTablename()).getTableId();
          String recordKey = hdsObject.getObjDkey();
          TableDesc recTableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(tableId);
          
          ObjectsFactory<RecordVersionDBObject> versionFactory = new ObjectsFactory<RecordVersionDBObject>(RecordVersionDBObject.class ,
                    clsStaticData.dPortalDBName , RecordVersionDBObject.TABLE.DB_TABLE_NAME);
          ArrayList<DBUtil.Field> whereCond = new ArrayList<DBUtil.Field>();
          
          int dbKey = clsStaticData.getInstance().getDBKey(DMSService.DBName);
          String tableKey = recTableDesc.getTableKey();
          whereCond.add(new Field(RecordVersionDBObject.TABLE.DBKEY , dbKey , Types.VARCHAR));
          whereCond.add(new Field(RecordVersionDBObject.TABLE.TABLEKEY , tableKey , Types.VARCHAR));
          whereCond.add(new Field(RecordVersionDBObject.TABLE.RECORDKEY , recordKey , Types.VARCHAR));
          whereCond.add(new Field(RecordVersionDBObject.TABLE.VERSION , majorVersion , Types.VARCHAR));
          whereCond.add(new Field(RecordVersionDBObject.TABLE.VERSION_MIN , minorVersion , Types.VARCHAR));
          
          ObjectList<RecordVersionDBObject> list = versionFactory.list(null , whereCond,null);
          if (list.size() == 1)
          {
               
               RecordVersionDBObject toRestoreFrom = list.get(0);
               
               DBObject object = new DBObject(dbName , recTableDesc.getTableName() , recordKey , false,null);
               
               String xmlContent = (String) toRestoreFrom.getAttribute(RecordVersionDBObject.TABLE.CONTENT);
               
               JSONObject jsonContent = XML.toJSONObject(xmlContent);
               if (jsonContent.has("record"))
               {
                    jsonContent = jsonContent.getJSONObject("record");
               }
               else
               {
                    throw new DMSException(DMS_ERROR.VERSON_RECORD_ERROR);
               }
               
               for (String field : recTableDesc.getAllFieldsCollection())
               {
                    if (!field.equals(recTableDesc.getUKField()))
                         object.setAttribute(field , jsonContent.get(field));
                    
               }
               object.save();
               
          }
          else
               throw new DMSException(DMS_ERROR.VERSON_RECORD_ERROR);
          
     }
     
     public void addNewRecordVersion(String dbName, String tableName, String recordKey) throws Exception
     {
          
          TableDesc recTableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(tableName);
          ObjectsFactory<RecordVersionDBObject> versionFactory = new ObjectsFactory<RecordVersionDBObject>(RecordVersionDBObject.class ,
                    clsStaticData.dPortalDBName , RecordVersionDBObject.TABLE.DB_TABLE_NAME);
          ArrayList<DBUtil.Field> whereCond = new ArrayList<DBUtil.Field>();
          
          int dbKey = clsStaticData.getInstance().getDBKey(DMSService.DBName);
          String tableKey = recTableDesc.getTableKey();
          whereCond.add(new Field(RecordVersionDBObject.TABLE.DBKEY , dbKey , Types.VARCHAR));
          whereCond.add(new Field(RecordVersionDBObject.TABLE.TABLEKEY , tableKey , Types.VARCHAR));
          whereCond.add(new Field(RecordVersionDBObject.TABLE.RECORDKEY , recordKey , Types.VARCHAR));
          
          StringBuffer query = new StringBuffer();
          
          query.append(DmsQueries.SELECT_EXPRESSION);
          query.append(DmsQueries.STAR);
          query.append(DmsQueries.FROM_EXPRESSION);
          query.append(RecordVersionDBObject.TABLE.DB_TABLE_NAME);
          query.append(DmsQueries.WHERE_EXPRESSION);
          query.append(RecordVersionDBObject.TABLE.DBKEY);
          query.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
          query.append(DmsQueries.AND_EXPRESSION);
          query.append(RecordVersionDBObject.TABLE.TABLEKEY);
          query.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
          query.append(DmsQueries.AND_EXPRESSION);
          query.append(RecordVersionDBObject.TABLE.RECORDKEY);
          query.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
          query.append(DmsQueries.AND_EXPRESSION);
          query.append(RecordVersionDBObject.TABLE.VERSION);
          query.append(DmsQueries.EQUAL_EXPRESSION);
          query.append("(SELECT  MAX(" + RecordVersionDBObject.TABLE.VERSION + ") FROM " + RecordVersionDBObject.TABLE.DB_TABLE_NAME + " where "
                    + RecordVersionDBObject.TABLE.DBKEY + " = " + dbKey + " AND " + RecordVersionDBObject.TABLE.TABLEKEY + " = " + tableKey + " AND "
                    + RecordVersionDBObject.TABLE.RECORDKEY + " = " + recordKey + " ) ");
          
          ObjectList<RecordVersionDBObject> list = versionFactory.listByStatment(query.toString() , whereCond,null);
          
          if (list.size() == 1)
          {
               
               RecordVersionDBObject toRestoreFrom = list.get(0);
               
               DBObject object = new DBObject(dbName , recTableDesc.getTableName() , recordKey , false,null);
               toRestoreFrom.setAttribute(RecordVersionDBObject.TABLE.CONTENT ,
                         getXmlForVersion(recTableDesc , recTableDesc.getAllFieldsCollection() , object));
               toRestoreFrom.save();
               RecordVersionDBObject newRevison = new RecordVersionDBObject();
               
               newRevison.setAttribute(RecordVersionDBObject.TABLE.DBKEY , dbKey);
               newRevison.setAttribute(RecordVersionDBObject.TABLE.TABLEKEY , tableKey);
               newRevison.setAttribute(RecordVersionDBObject.TABLE.RECORDKEY , recordKey);
               newRevison.setAttribute(RecordVersionDBObject.TABLE.VERSION ,
                         Integer.valueOf((String) toRestoreFrom.getAttribute(RecordVersionDBObject.TABLE.VERSION)) + 1);
               newRevison.setAttribute(RecordVersionDBObject.TABLE.CREDATE , clsESDateTool.dateToIso(new Date()));
               newRevison.setAttribute(RecordVersionDBObject.TABLE.USERCODE , CurrentESSession.getUserCode());
               newRevison.setAttribute(RecordVersionDBObject.TABLE.VERSION_MIN , 0);
               newRevison.setAttribute(RecordVersionDBObject.TABLE.VERSION_MDF , 0);
               // newRevison.setAttribute(RecordVersionDBObject.TABLE.CONTENT , null);
               
               newRevison.save();
               
          }
          else
               throw new DMSException(DMS_ERROR.VERSON_RECORD_ERROR);
          
     }
     
     public String getXmlForVersion(TableDesc tdesc, List<String> vFields, DBObject object) throws Exception
     {
          
          StringUtil utStr = new StringUtil();
          StringBuffer ret = new StringBuffer(8192);
          
          ret.append("<record>");
          for (String strFName : vFields)
          {
               ret.append("<" + strFName + ">");
               ret.append("<![CDATA[");
               
               String strValue = (String) object.getAttribute(strFName);
               ret.append(utStr.replace(strValue , "&" , "&amp;"));
               ret.append("]]>");
               ret.append("</" + strFName + ">");
               if (tdesc != null && tdesc.getDBTable() != "")
               {
                    if (strFName.equals(tdesc.getUKField()))
                    {
                         ret.append("<UniqueKeyValue>" + strValue + "</UniqueKeyValue>");
                    }
               }
          }
          ret.append("</record>");
          ret.append("\n");
          
          return ret.toString();
          
     }
     
     public File dowloadRecordsAsZip(JSONArray doumentIds) throws Exception
     {
          List<File> files = new ArrayList<File>();
          
          File newFile = null;
          File oldFile = null;
          String filePath = null;
          for (int i = 0; i < doumentIds.length(); i++)
          {
               List<ESDocAPI> esDocArray =  getRecordDocs(hdsTools.T_HDSDATALST.NAME, doumentIds.getString(i), null);
               for (ESDocAPI esDoc : esDocArray)
               {
                    oldFile = esDoc.getLatestRevision().getFile();
                    filePath = oldFile.getAbsolutePath();
                    newFile = new File(filePath);
                    
                    files.add(newFile);
               }
               AuditTrailDbObject.saveRecordActionsTrail(DMSAuditTrailEnum.downloaddocumentszip.toString(), null, AuditTrailDbObject.getProfileUri(doumentIds.getString(i),null), null, null);     
          }
          
          return ManagerUtils.zip(files , "tmpo");
          
     }
     
     private boolean checkSameNameRecordMode(DMSObject dmsObject, String documentName, DMSModifyFcts modify) throws Exception
     {
    	 boolean exists = false;
    	 if(dmsObject == null || !dmsObject.exists())
    	 {
    		throw new IllegalArgumentException(); 
    	 }
    	 
    	 ESDocAPI[] docList = dmsObject.getAttachedFiles(modify);
    	 
    	 if(docList!= null && docList.length > 0)
    	 {
    		 for(ESDocAPI doc : docList)
    		 {
    			 if(documentName.equals(doc.getDocName()))
    			 {
    				 exists = true;
    				 break;
    			 }
    		 }
    	 }
    	 
    	 return exists;
     }

     
}
