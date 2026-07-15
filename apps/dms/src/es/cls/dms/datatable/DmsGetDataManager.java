package es.cls.dms.datatable;

import java.text.MessageFormat;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.google.common.base.Strings;

import es.cls.DMSGetData;
import es.cls.PrettyFacesWrappedRequest;
import es.cls.core.HashtableParams;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.RecordSigner;
import es.cls.core.db.RecordSigner.VerifyState;
import es.cls.core.db.TableDesc;
import es.cls.core.session.CurrentESSession;
import es.cls.coreext.exception.COREException;
import es.cls.dms.baseclass.DMSDocumentManager;
import es.cls.dms.baseclass.DmsContentTypeManager;
import es.cls.dms.constants.DmsGetRecordsDataTags;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.dbo.ContentTypeAttachDbObject;
import es.cls.dms.dbo.DMSObject;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.dbo.HdsDataListDbObject;
import es.cls.dms.dbo.Route;
import es.cls.dms.dbo.mappings.DataTablesParam;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.dms.utils.DmsJavaUtils;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocRevision;
import es.cls.hds.hdsNode;
import es.cls.hds.hdsTools;
import es.srv.GetDMSRecords;

public class DmsGetDataManager
{
     
     private String hdsDataLstTableName;
     private String connectorTableName;
     
     public DmsGetDataManager()
     {
          
     }
     
     public DmsGetDataManager(String dBName, String hdsDataLstTableName)
     {
          this.hdsDataLstTableName = hdsDataLstTableName;
     }
     
     public DmsGetDataManager(String dBName, String hdsDataLstTableName, String connectorTableName)
     {
          this.hdsDataLstTableName = hdsDataLstTableName;
          this.connectorTableName = connectorTableName;
     }
     
     public String getQueryXMLData(String dBName, String tableName, String query, HttpServletRequest request, HttpServletResponse response,
               String start, String length, String maxRows, TreeMap<String, String[]> extraParamsDt) throws Exception
     {
          GetDMSRecords esRec = new GetDMSRecords(query);
          clsParams params = null;
          try
          {
               
               TreeMap<String, String[]> extraParams = new TreeMap<String, String[]>();
               HttpServletRequest wrappedRequest;
               
               extraParams.put("TableName" , new String[] {
                         tableName });
               extraParams.put("DBName" , new String[] {
                         dBName });
               extraParams.put("LinkType" , new String[] {
                         "both" });
               extraParams.put("doBasicPaging" , new String[] {
                       "false"});
               
               if (start != null && length != null && start.length() > 0 && length.length() > 0)
               {
                    
                    String lastRec = Integer.toString((Integer.parseInt(start) + 1));
                    extraParams.put("LastRec" , new String[] {
                              lastRec });
                    DMSGetData.setMaxRows(Integer.parseInt(length));
                    extraParams.put("MaxRows" , new String[] {
                              length });
                    extraParams.put("Action" , new String[] {
                              "next" });
                    
               }
               else
               {
                    extraParams.put("maxRows" , new String[] {
                              "10" });
               }
               
               StringBuffer resXml = null;
               /*
                * extraParams.put("command" , new String[] { query });
                */
               
               /*
                * base Grid addition parameters to include in the request
                */
               if (extraParamsDt != null && extraParamsDt.size() > 0)
               {
                    extraParams.putAll(extraParamsDt);
               }
               
               wrappedRequest = new PrettyFacesWrappedRequest(request , extraParams);
               params = new clsParams(wrappedRequest , response , wrappedRequest.getServletContext());
               
               if (params.checkTemplate())
                    if (params.initParams())
                         if (params.checkParams())
                         {
                              
                              resXml = new StringBuffer(8192);
                              Vector<HashtableParams> vctParams = params.getVector();
                              for (int i = 0; i < vctParams.size(); i++)
                              {
                                   HashtableParams hsParam = vctParams.elementAt(i);
                                   esRec.doOneParamBlock(params , wrappedRequest , hsParam , i , resXml);
                              }
                              
                         }
               params.close();
               String resJson = DMSService.deleteXmlHeader(resXml.toString());
               esRec.destroy();
               
               return resJson;
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() + ": Error In getQueryXMLData() DmsDataTableData class");
               throw new DMSException(DMS_ERROR.ERROR , e);
          }
     }
     
     public JSONObject parseGetRecodsDataTable(String jsonStringGetRecordsData, String tableName, boolean isrecent) throws Exception
     {
          JSONObject dataJson = new JSONObject(jsonStringGetRecordsData);
          JSONObject recordsDataJson = null;
          JSONObject jsonRetVal = new JSONObject();
          JSONArray dataRecords = new JSONArray();
          JSONArray fieldSet = new JSONArray();
          
          JSONArray dataTableReturnRecords = new JSONArray();
          JSONObject singleRecord = new JSONObject();
          JSONObject dataTableReturnRecord = new JSONObject();
          JSONObject translatedFields = new JSONObject();
          DmsStaticData dmsStaticData = DmsStaticData.getInstance();
          
          DBUtil hdsDbUtil = null;
          hdsNode node = null;
          
          DBObject attachmentObject = null;
          
          String sessionLanguage = CurrentESSession.getPreferedUserLanguage();
          
          if (dataJson.has(tableName))
          {
               recordsDataJson = dataJson.getJSONObject(tableName);
               
               String DBName = DMSService.DBName , attachmentId;
               
               String numberOfRecords = recordsDataJson.getString(DmsGetRecordsDataTags.NUMBER_OF_RECORDS);
               String recordCount = recordsDataJson.getString(DmsGetRecordsDataTags.RECORDCOUNT);
               String page = recordsDataJson.getString(DmsGetRecordsDataTags.PAGE);
               String docsDBName = recordsDataJson.getString(DmsGetRecordsDataTags.DOCS_DBNAME);
               String documents = recordsDataJson.getString(DmsGetRecordsDataTags.DOCUMENTS);
               String maxRows = recordsDataJson.getString(DmsGetRecordsDataTags.MAX_ROWS);
               String lastRecNbr = recordsDataJson.getString(DmsGetRecordsDataTags.LAST_REC_NBR);
               String uKType = recordsDataJson.getString(DmsGetRecordsDataTags.UK_TYPE);
               String firstRecNbr = recordsDataJson.getString(DmsGetRecordsDataTags.FIRST_REC_NBR);
               String currentPage = recordsDataJson.getString(DmsGetRecordsDataTags.CURRENT_PAGE);
               String dBTable = recordsDataJson.getString(DmsGetRecordsDataTags.DB_TABLE);
               
               String profileCode = StringUtils.EMPTY;
               String tableId = StringUtils.EMPTY;
               DmsContentTypeObject contentTypeObject = null;
               TableDesc contentTableDesc = null;
               
               if (Integer.valueOf(numberOfRecords) == 1)
               {
                    
                    dataRecords.put(recordsDataJson.getJSONObject(DmsGetRecordsDataTags.RECORD));
               }
               else
               {
                    if (recordsDataJson.has(DmsGetRecordsDataTags.RECORD))
                         dataRecords = recordsDataJson.getJSONArray(DmsGetRecordsDataTags.RECORD);
                    else
                    {
                         return emptyDataTable();
                    }
               }
               
               String key = StringUtils.EMPTY;
               String value = StringUtils.EMPTY;
               
               String fieldString = StringUtils.EMPTY;
               Object singleField;
               TableDesc docsTable = new TableDesc("dPortal", "CSDOCS");
               for (int dataRecordsCounter = 0; dataRecordsCounter < dataRecords.length(); dataRecordsCounter++)
               {
                    
                    singleRecord = dataRecords.getJSONObject(dataRecordsCounter);
                    fieldSet = singleRecord.getJSONArray(DmsGetRecordsDataTags.FIELD_LIST);
                    
                    dataTableReturnRecord = new JSONObject();
                    for (int fieldSetCounter = 0; fieldSetCounter < fieldSet.length(); fieldSetCounter++)
                    {
                         fieldString = fieldSet.getJSONObject(fieldSetCounter).getString(DmsGetRecordsDataTags.PLAIN_LABEL);
                         key = fieldString;
                         String newValue = "";
                         if (singleRecord.has(fieldString))
                         {
                              singleField = singleRecord.get(fieldString);
                              
                              if (singleField instanceof JSONArray)
                              {
                                   for (int i = 0; i < ((JSONArray) singleField).length(); i++)
                                   {
                                        if (((JSONArray) singleField).getJSONObject(i).has(DmsGetRecordsDataTags.CONTENT))
                                        {
                                             value = ((JSONArray) singleField).getJSONObject(i).getString(DmsGetRecordsDataTags.CONTENT);
                                             if (fieldString.startsWith("HDT_"))
                                                  newValue = DmsStaticData.getLinks(fieldString.substring(4) , value ,
                                                            DmsStaticData.getInstance().getDmsTablesMap().get(hdsTools.T_HDSDATALST.TableName));
                                             if (fieldString.startsWith("DCS_"))
                                                 newValue = DmsStaticData.getLinks(fieldString.substring(4) , value ,
                                                		 docsTable);
                                             
                                             if (!newValue.isEmpty())
                                                  value = newValue;
                                             break;
                                        }
                                        else
                                        {
                                             value = clsStaticData.transKeyWord(DataTablesParam.DATATABLE_CONSTANTS.EMPTY , sessionLanguage);
                                        }
                                   }
                              }
                              else if (singleField instanceof JSONObject)
                              {
                                   if (((JSONObject) singleField).has(DmsGetRecordsDataTags.CONTENT))
                                   {
                                        value = ((JSONObject) singleField).getString(DmsGetRecordsDataTags.CONTENT);
                                        if (fieldString.startsWith("HDT_"))
                                            newValue = DmsStaticData.getLinks(fieldString.substring(4) , value ,
                                                      DmsStaticData.getInstance().getDmsTablesMap().get(hdsTools.T_HDSDATALST.TableName));
                                       if (fieldString.startsWith("DCS_"))
                                           newValue = DmsStaticData.getLinks(fieldString.substring(4) , value ,
                                          		 docsTable);
                                        
                                        if (!newValue.isEmpty())
                                             value = newValue;
                                        
                                   }
                                   else
                                   {
                                        value = clsStaticData.transKeyWord(DataTablesParam.DATATABLE_CONSTANTS.EMPTY , sessionLanguage);
                                   }
                              }
                         }
                         else
                         {
                              value = clsStaticData.transKeyWord(DataTablesParam.DATATABLE_CONSTANTS.EMPTY , sessionLanguage);
                         }
                         if (!translatedFields.has(key))
                         {
                             if (key.startsWith("HDT_") || key.startsWith("DCS_"))
                            	 translatedFields.put(key ,
                                         clsStaticData.transKeyWord(key.substring(4) , CurrentESSession.getPreferedUserLanguage()));                                   
                         }
                         dataTableReturnRecord.put(key , value);
                         if (true)
                         {
                              // dataTableReturnRecord.put("URIGETDOCS" , attachmentObject.getAttachedFiles()[0].getLatestRevision().getURIGETDOCS());
                              dataTableReturnRecord.put("URIGETDOCS" , "");
                              
                              if (!translatedFields.has("URIGETDOCS"))
                                   translatedFields.put("URIGETDOCS" ,
                                             clsStaticData.transKeyWord("URIGETDOCS" , CurrentESSession.getPreferedUserLanguage()));
                              
                              // dataTableReturnRecord.put("DocIcon" ,attachmentObject.getAttachedFiles()[0].getLatestRevision().getDocExtension(false));
/*                              dataTableReturnRecord.put("DocIcon" ,
                                        FilenameUtils.getExtension(attachmentObject.getStringAttribute(DmsAttachmentDBObject.TABLE.FILE_NAME , "")));
*/
                              if (!translatedFields.has("DocIcon"))
                                   translatedFields.put("DocIcon" ,
                                             clsStaticData.transKeyWord("DocIcon" , CurrentESSession.getPreferedUserLanguage()));
                              
                         }
                    }
                    if (dataTableReturnRecord.has(MessageFormat.format(DmsQueries.FIELD_NAME_SEPARATOR_CRITERIA , this.connectorTableName ,
                        ContentTypeAttachDbObject.TABLE.CONTENT_TYPE_TABLEID)) && dataTableReturnRecord.get(MessageFormat.format(DmsQueries.FIELD_NAME_SEPARATOR_CRITERIA ,
                        this.connectorTableName , ContentTypeAttachDbObject.TABLE.CONTENT_TYPE_TABLEID)) != null && !dataTableReturnRecord.getString(MessageFormat.format(DmsQueries.FIELD_NAME_SEPARATOR_CRITERIA ,
                        this.connectorTableName , ContentTypeAttachDbObject.TABLE.CONTENT_TYPE_TABLEID)).trim().isEmpty() ){
                			dataTableReturnRecord.put("ContentTableName" ,dmsStaticData.getDmsTablesMap()
                               .get(dataTableReturnRecord.get(MessageFormat.format(DmsQueries.FIELD_NAME_SEPARATOR_CRITERIA ,
                               this.connectorTableName , ContentTypeAttachDbObject.TABLE.CONTENT_TYPE_TABLEID))).getTableName());
                			if (!translatedFields.has("ContentTableName"))
                				translatedFields.put("ContentTableName" ,clsStaticData.transKeyWord("ContentTableName" , CurrentESSession.getPreferedUserLanguage()));

                			dataTableReturnRecord.put("AttacmentTableName" ,
                                 dmsStaticData.getDmsTablesMap()
                                 .get(dataTableReturnRecord.get(MessageFormat.format(DmsQueries.FIELD_NAME_SEPARATOR_CRITERIA ,
                                 this.connectorTableName , ContentTypeAttachDbObject.TABLE.ATTACHMENT_TABLEID)))
                                 .getTableName());
                       
                			if (!translatedFields.has("AttacmentTableName"))
                				translatedFields.put("AttacmentTableName" ,
                                clsStaticData.transKeyWord("AttacmentTableName" , CurrentESSession.getPreferedUserLanguage()));
                	}
                    
                    if (true)
                    {

                    	
					if (singleRecord.has("HDT_" + hdsTools.T_HDSDATALST.OBJ_TABLENAME)) {

						profileCode = singleRecord.getJSONObject("HDT_" + hdsTools.T_HDSDATALST.OBJ_TABLENAME)
								.getString(DmsGetRecordsDataTags.CONTENT);
						contentTypeObject = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap()
								.get(profileCode);
						tableId = contentTypeObject.getTableId();
						contentTableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(tableId);
					}
					if(!Strings.isNullOrEmpty(this.connectorTableName)) {
						dataTableReturnRecord.put("ContentTableName", this.connectorTableName);
					}else {
						dataTableReturnRecord.put("ContentTableName", contentTableDesc.getTableName());
					}
                    	

                         
                         if (!translatedFields.has("ContentTableName"))
                              translatedFields.put("ContentTableName" ,
                                        clsStaticData.transKeyWord("ContentTableName" , CurrentESSession.getPreferedUserLanguage()));
                    }
                    if (singleRecord.has("HDT_" + hdsTools.T_HDSDATALST.OBJ_TABLENAME))
                    {
                         
                         dataTableReturnRecord.put("ContentTypeId" ,
                        		 contentTypeObject.getID());
                         if (!translatedFields.has("ContentTypeId"))
                              translatedFields.put("ContentTypeId" ,
                                        clsStaticData.transKeyWord("ContentTypeId" , CurrentESSession.getPreferedUserLanguage()));
                         
                    }
                    // TODO
                    
                    dataTableReturnRecord.put("HdsDataLstTable" , this.hdsDataLstTableName);
                    if (!translatedFields.has("HdsDataLstTable"))
                         translatedFields.put("HdsDataLstTable" ,
                                   clsStaticData.transKeyWord("HdsDataLstTable" , CurrentESSession.getPreferedUserLanguage()));
                                        
                    if (dataTableReturnRecord.has("HDT_"+hdsTools.T_HDSDATALST.NAME))
                    {
                         dataTableReturnRecord.put("DocumentInfosLabel" , dataTableReturnRecord.get("HDT_"+hdsTools.T_HDSDATALST.NAME));
                         if (!translatedFields.has("DocumentInfosLabel"))
                              translatedFields.put("DocumentInfosLabel" ,
                                        clsStaticData.transKeyWord("DocumentInfosLabel" , CurrentESSession.getPreferedUserLanguage()));
                         
                    }
                    dataTableReturnRecord.put("CreatedByLabel" , "");
                    if (!translatedFields.has("CreatedByLabel"))
                         translatedFields.put("CreatedByLabel" ,
                                   clsStaticData.transKeyWord("CreatedByLabel" , CurrentESSession.getPreferedUserLanguage()));
                    
                    dataTableReturnRecord.put("LastModifiedLabel" , "");
                    if (!translatedFields.has("LastModifiedLabel"))
                         translatedFields.put("LastModifiedLabel" ,
                                   clsStaticData.transKeyWord("LastModifiedLabel" , CurrentESSession.getPreferedUserLanguage()));
                    
                    dataTableReturnRecord.put("CheckedOutLabel" , "");
                    if (!translatedFields.has("CheckedOutLabel"))
                         translatedFields.put("CheckedOutLabel" ,
                                   clsStaticData.transKeyWord("CheckedOutLabel" , CurrentESSession.getPreferedUserLanguage()));
                    
                    dataTableReturnRecord.put("totalRecords" , numberOfRecords);
                    if (!translatedFields.has("totalRecords"))
                         translatedFields.put("totalRecords" ,
                                   clsStaticData.transKeyWord("totalRecords" , CurrentESSession.getPreferedUserLanguage()));
                    
                    dataTableReturnRecord.put("displayRecords" , recordCount);
                    if (!translatedFields.has("displayRecords"))
                         translatedFields.put("displayRecords" ,
                                   clsStaticData.transKeyWord("displayRecords" , CurrentESSession.getPreferedUserLanguage()));
                    
                    /** Signature Checking */
                    String allowSignature = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , ParameterNames.ALLOW_SIGNATURE , "-99");
                    
                    if ("true".equalsIgnoreCase(allowSignature))
                    {
                         dataTableReturnRecord.put("containsSignature" , "true");
                         // hdsdatalst check
                         if (singleRecord.has("HDT_" + hdsTools.T_HDSDATALST.DKEY))
                         {
                              RecordSigner recordSigner = new RecordSigner(DMSService.DBName , this.hdsDataLstTableName ,
                                        singleRecord.getJSONObject("HDT_" + hdsTools.T_HDSDATALST.DKEY).getString("content"));
                              VerifyState verify = recordSigner.getVerifiedState();
                              
                         }
                         
                         // content table check
                         if (singleRecord.has("HDT_" + hdsTools.T_HDSDATALST.OBJ_DKEY))
                         {
                              RecordSigner recordSigner = new RecordSigner(DMSService.DBName , contentTableDesc.getTableName() , singleRecord
                                        .getJSONObject("HDT_" + hdsTools.T_HDSDATALST.OBJ_DKEY).getString("content"));
                              VerifyState verify = recordSigner.getVerifiedState();
                              dataTableReturnRecord.put("verifiedContent" , verify.getStatusCode());
                              
                         }
                         
                         // attachment table check
                         if (attachmentObject != null)
                         {
                              RecordSigner recordSigner = new RecordSigner("dPortal" , "CSDOCS" ,
                            		  singleRecord.getJSONObject("DCS_" + "DKEY").getString("content"));
                              VerifyState verify = recordSigner.getVerifiedState();
                              dataTableReturnRecord.put("verifiedAttachment" , verify.getStatusCode());
                              
                         }
                    }
                    else
                    {
                         dataTableReturnRecord.put("containsSignature" , "false");
                    }
                    /** Signature Checking End */
                    try
                    {
                         if (dataTableReturnRecord.has("HDT_"+hdsTools.T_HDSDATALST.NODE_ID))
                         {
                              String rootNode = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , ParameterNames.DMS_ROOT_FOLDER , "-99");
                              hdsDbUtil = new DBUtil(DMSService.DBName);
                              
                              node = new hdsNode(Long.valueOf(dataTableReturnRecord.getString("HDT_"+hdsTools.T_HDSDATALST.NODE_ID)) , hdsDbUtil , hdsDbUtil ,
                                        CurrentESSession.getUserCode());
                              
                              String idRootPath = node.getIDPathFromRoot();
                              
                              if (idRootPath.contains("/" + rootNode + "/") || idRootPath.startsWith(rootNode + "/") || idRootPath.equals(rootNode))
                              {
                                   if (idRootPath.contains("/" + rootNode + "/"))
                                   {
                                        dataTableReturnRecord
                                                  .put("PATH_ID" ,
                                                            idRootPath.substring(idRootPath.indexOf("/" + rootNode + "/") + rootNode.length() + 1 ,
                                                                      idRootPath.length()) + "/"
                                                                      + dataTableReturnRecord.getString("HDT_"+hdsTools.T_HDSDATALST.NODE_ID));
                                   }
                                   else if (idRootPath.startsWith(rootNode + "/"))
                                   {
                                        dataTableReturnRecord.put("PATH_ID" , idRootPath.substring(rootNode.length() + 1 , idRootPath.length()) + "/"
                                                  + dataTableReturnRecord.getString("HDT_"+hdsTools.T_HDSDATALST.NODE_ID));
                                   }
                                   else if (idRootPath.equals(rootNode))
                                   {
                                        dataTableReturnRecord.put("PATH_ID" , dataTableReturnRecord.getString("HDT_"+hdsTools.T_HDSDATALST.NODE_ID));
                                   }
                                   
                              }
                         }
                    }
                    catch (Exception e)
                    {
                         throw e;
                    }
                    finally
                    {
                         DBUtil.close(hdsDbUtil);
                         hdsNode.closeNodeCnx(node);
                    }
                    // }
                    if(dataTableReturnRecord.has("DCS_"+"FILESIZE"))
                    {
                        String fileSizeInBytes = dataTableReturnRecord
                                .getString("DCS_"+"FILESIZE");
                        if(fileSizeInBytes ==null || fileSizeInBytes.trim().isEmpty()) 
                        {
                        	fileSizeInBytes = "0";
                        }
                        dataTableReturnRecord.put("DCS_"+"FILESIZE" ,
                                DmsJavaUtils.readableFileSize(Long.valueOf(fileSizeInBytes.substring(0,fileSizeInBytes.length()-1))));
                    }

                    dataTableReturnRecord.put("TYPE" , "document");
                    dataTableReturnRecords.put(dataTableReturnRecord);
               }
               
               jsonRetVal.put("TranslatedFields" , translatedFields);
               jsonRetVal.put(DataTablesParam.SERVER_RESOPNSE_PARAMS.DATA , dataTableReturnRecords);
               jsonRetVal.put(DataTablesParam.SERVER_RESOPNSE_PARAMS.TOTAL_RECORDS , numberOfRecords);
               jsonRetVal.put(DataTablesParam.SERVER_RESOPNSE_PARAMS.TOTAL_DISPLAY_RECORDS , recordCount);
               
          }
          else
          {
               throw new DMSException(DMS_ERROR.PARSE_DATA_ERROR , DMSException
                         .CreateErrorMessage("Table Name not in getRecords JsonObject in: DmsGetDataManager -> parseGetRecodsDataTable() "));
          }
          
          return jsonRetVal;
          
     }
     
     public JSONObject getRecodsDataTableRoute(String routeChoice, String routeBox, String userCode, Map<String, String> orderMap) throws Exception
     {
          int nbRecords = 0;
          try
          {
               DBObject hdsRecord = null ;
               DMSObject attachmentObj = null; 
               JSONObject jsonRetVal = new JSONObject();
               String type = "";
               String wherecondetion = "" , tableName;
               DmsContentTypeObject tmp = null;
               ESDocAPI[] esDocs;
               DmsContentTypeManager manager = new DmsContentTypeManager();
               // -----------------------------------------------------------------------------------------------
               JSONArray ja = new JSONArray();
               JSONObject joTmp = new JSONObject();
               String profileCode = StringUtils.EMPTY;
               
               ObjectList<Route> routeList = null;
               wherecondetion = "'CLOSED','SEND','OVERDUE','REPLIES','NEW','REPLY'";
               
               if (!routeChoice.equalsIgnoreCase("all"))
               {
                    if (routeChoice.equalsIgnoreCase("REPLIES"))
                    {
                         wherecondetion = "'REPLY','REPLIED_ON'";
                    }
                    if (routeChoice.equalsIgnoreCase("SENT"))
                    {
                         wherecondetion = "'REPLY','REPLIED_ON','NEW'";
                    }
                    
                    else
                    {
                         wherecondetion = "'" + routeChoice.toUpperCase() + "'";
                    }
                    
               }
               
               if (routeBox.equalsIgnoreCase("0"))
               {
                    routeList = new Route().getRoute_OutBoxList(wherecondetion , userCode , orderMap);
                    
               }
               else
               {
                    routeList = new Route().getRoute_InBoxList(wherecondetion , userCode , orderMap);
                    
               }
               
               for (int i = 0; i < routeList.size(); i++)
               {
                    
                    joTmp = new JSONObject();
                    String hdsDataLSTDkey = routeList.get(i).getAttribute(Route.Table.DOC_ID).toString();
                    joTmp.put(Route.Table.DKEY , routeList.get(i).getAttribute(Route.Table.DKEY));
                    joTmp.put(Route.Table.DOC_ID , hdsDataLSTDkey);
                    joTmp.put(Route.Table.ROUTE_FROM , routeList.get(i).getAttribute(Route.Table.ROUTE_FROM));
                    joTmp.put(Route.Table.ROUTE_TO , routeList.get(i).getAttribute(Route.Table.ROUTE_TO));
                    joTmp.put(Route.Table.EXPIERY_DATE , routeList.get(i).getAttribute(Route.Table.EXPIERY_DATE));
                    joTmp.put(Route.Table.ROUTE_COMMENTS , routeList.get(i).getAttribute(Route.Table.ROUTE_COMMENTS));
                    joTmp.put(Route.Table.ROUTE_PARENT_ID , routeList.get(i).getAttribute(Route.Table.ROUTE_PARENT_ID));
                    joTmp.put(Route.Table.PURPOSE , routeList.get(i).getAttribute(Route.Table.PURPOSE));
                    joTmp.put(Route.Table.STATUS , routeList.get(i).getAttribute(Route.Table.STATUS));
                    joTmp.put(Route.Table.PURPOSE_NAME , routeList.get(i).getAttribute(Route.Table.PURPOSE_NAME));
                    joTmp.put(Route.Table.ROUTE_TRACK , routeList.get(i).getAttribute(Route.Table.ROUTE_TRACK));
                    joTmp.put(Route.Table.DESCRIPTION , routeList.get(i).getAttribute(Route.Table.DESCRIPTION));

                    if(routeList.get(i).getStringAttribute("TABLENAME", null) != null ){
                    	joTmp.put("TABLENAME" , routeList.get(i).getAttribute("TABLENAME"));
                    }
                    if(routeList.get(i).getStringAttribute("CNTNTID", null) != null ){
                    	joTmp.put("CNTNTID" , routeList.get(i).getAttribute("CNTNTID"));
                    }
                    if(routeList.get(i).getStringAttribute("USERCREAT", null) != null ){
                    	joTmp.put("USERCREAT" , routeList.get(i).getAttribute("USERCREAT"));
                    }
                    if(routeList.get(i).getStringAttribute("DATECREAT", null) != null ){
                    	joTmp.put("DATECREAT" , routeList.get(i).getAttribute("DATECREAT"));
                    }
                    if(routeList.get(i).getStringAttribute("DATEMODIF", null) != null ){
                    	joTmp.put("DATEMODIF" , routeList.get(i).getAttribute("DATEMODIF"));
                    }
                    if(routeList.get(i).getStringAttribute("NODE_ID", null) != null ){
                    	joTmp.put("NODE_ID" , routeList.get(i).getAttribute("NODE_ID"));
                    }
                    if(routeList.get(i).getStringAttribute("CODE", null) != null ){
                    	joTmp.put("CODE" , routeList.get(i).getAttribute("CODE"));
                    }
                    if(routeList.get(i).getStringAttribute("PERMISSION", null) != null ){
                    	joTmp.put("PERMISSION" , routeList.get(i).getAttribute("PERMISSION"));
                    }
                    
                    try
                    {
                         hdsRecord = new DBObject(DMSService.DBName , hdsTools.T_HDSDATALST.TableName , hdsDataLSTDkey , false,null);
                    }
                    catch (COREException coreExp)
                    {
                         if (!coreExp.getMsgCode().equals(COREException.ERR_ObjectNotFound))
                              throw coreExp;
                         continue;
                    }
                    joTmp.put("ROUTE_ON" , hdsRecord.getAttribute(hdsTools.T_HDSDATALST.NAME));
                    
                    tmp = manager.getContentTypeByProfile((String) hdsRecord.getAttribute(hdsTools.T_HDSDATALST.PRFCODE));
                    
                    type = (String) tmp.getAttribute(DmsContentTypeObject.TABLE.TYPE);
                    if (type.equalsIgnoreCase("D"))
                    {
                    	attachmentObj = new DMSDocumentManager().getObjectFromHds(hdsDataLSTDkey,profileCode);
                         
                         esDocs = attachmentObj.getAttachedFiles();
                         
                         if (esDocs.length >= 1)
                         {
                              joTmp.put("DocURI" , esDocs[0].getLatestRevision().getURIGETDOCS());// THIS IS THE DOCUMENT URI
                              
                         }
                    }
                    else
                    {
                         joTmp.put("DocURI" , "ISRECORD");// THIS IS THE RECOD URI
                    }
                    
                    ja.put(joTmp);
                    
                    joTmp = new JSONObject();
                    
               }
               
               nbRecords = Integer.valueOf(routeList.size());
               
               jsonRetVal.put("iTotalRecords" , nbRecords);
               jsonRetVal.put("iTotalDisplayRecords" , nbRecords);
               jsonRetVal.put(DataTablesParam.SERVER_RESOPNSE_PARAMS.DATA , ja);
               
               return jsonRetVal;
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.PARSE_DATA_ERROR , DMSException
                         .CreateErrorMessage("Table Name not in getRecords JsonObject in: DmsGetDataManager -> parseGetRecodsDataTable() "));
               
          }
          
     }
     
     public JSONObject getRecodsDataTableVersions(String fileId) throws Exception
     {
          try
          {
               
               JSONObject jsonRetVal = new JSONObject();
               
               // -----------------------------------------------------------------------------------------------
               JSONArray ja = new JSONArray();
               JSONObject joTmp = new JSONObject();
               List<ESDocRevision> revisions = null;
               
               ESDocRevision revision;

               revisions = new DmsContentTypeManager().getDocRevisionList(fileId , "ALL", null);
               
               String numberOfRecords = String.valueOf(revisions.size());
               String recordCount = String.valueOf(revisions.size());

                   for (int i = 0; i < revisions.size(); i++)
                   {
                        revision = revisions.get(i);
                        /*
                         * if (revision.isLocked() && !revision.getLockUser().equalsIgnoreCase(userCode)) continue;
                         */
                        
                        joTmp.put("VERSION_MAJ" , revision.getVersion());
                        joTmp.put("CREDATE" , revision.getCreationDate());
                        joTmp.put("CREUSER" , (revision.getUser() == null) ? "" : revision.getUser());
                        joTmp.put("FILESIZE" , (revision.getFileSize() / 1024) + " KB");
                        joTmp.put("DESCRIPTION" , (revision.getDescription() == null) ? "" : revision.getDescription());
                        joTmp.put("DKEY" , revision.getId());
                        joTmp.put("STATUS" , revision.getStatus());
                        joTmp.put("DOCNAME" , revision.getDocName());
                        
                        joTmp.put("isCurrentVersion" , revision.isLatest());
                        joTmp.put("ContentTypeDKEY" , revision.getRecord().getRecordKey());
                        joTmp.put("ContentTypeTableID" , revision.getRecord().getTableDesc().getTableKey());
                        joTmp.put("ContentTypeRecordID" , revision.getRecord().getRecordKey());
                        
                        joTmp.put("ObjTableName" , revision.getProfile().profile().getProfileCode());
                        
                        joTmp.put("ContentTableName" , revision.getRecord().getTableDesc().getTableName());
                        joTmp.put("ICON" , FilenameUtils.getExtension(revision.getDocName()));
                        joTmp.put("CheckedOutLabel" , revision.getLockUser());
                        joTmp.put("LastModified" , revision.getCreationDate());
                        
                        joTmp.put("HDSDATALSTID" , fileId);
                        
                        ja.put(joTmp);
                        
                        joTmp = new JSONObject();
                        
                   }            	   
               
               jsonRetVal.put(DataTablesParam.SERVER_RESOPNSE_PARAMS.DATA , ja);
               jsonRetVal.put(DataTablesParam.SERVER_RESOPNSE_PARAMS.TOTAL_RECORDS , numberOfRecords);
               jsonRetVal.put(DataTablesParam.SERVER_RESOPNSE_PARAMS.TOTAL_DISPLAY_RECORDS , recordCount);
               
               return jsonRetVal;
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.PARSE_DATA_ERROR , DMSException
                         
                         .CreateErrorMessage("Table Name not in getRecords JsonObject in: DmsGetDataManager -> parseGetRecodsDataTable() "));
          }
          
     }
     
     public JSONObject emptyDataTable() throws JSONException
     {
          JSONObject jsonRetVal = new JSONObject();
          jsonRetVal.put(DataTablesParam.SERVER_RESOPNSE_PARAMS.DATA , new JSONArray());
          jsonRetVal.put(DataTablesParam.SERVER_RESOPNSE_PARAMS.TOTAL_RECORDS , 0);
          jsonRetVal.put(DataTablesParam.SERVER_RESOPNSE_PARAMS.TOTAL_DISPLAY_RECORDS , 0);
          
          return jsonRetVal;
     }
     
     public String geturlrecord(String objectId, String objectTableName) throws Exception
     {
          
          String profileTableId;
          TableDesc profileTableDesc = null;
          String url = StringUtils.EMPTY;
          try
          {
        	  
        	  profileTableId = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(objectTableName).getTableId();
        	  profileTableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(profileTableId);
        	  HdsDataListDbObject hdsDataLst = new HdsDataListDbObject(objectId);
        	  DMSObject dbOject = new DMSObject(profileTableDesc.getTableName(), hdsDataLst.getObjDkey());
        	  if(dbOject != null && dbOject.exists())
        	  {
        		  url = dbOject.getAttachedFiles()[0].getLatestRevision().getURIGETDOCS().toString();
        	  }
          }
          catch (DMSException e)
          {
               clsStaticData.tra.error(e.getMessage());
          }
          return url;
          
     }
     
}