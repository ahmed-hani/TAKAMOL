package es.cls;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.security.cert.X509Certificate;
import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.XML;

import es.cls.core.HashtableParams;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.service.ServiceImpl;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.Filter;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.dms.baseclass.DMSBaseClass;
import es.cls.dms.baseclass.DMSCabinetProp;
import es.cls.dms.baseclass.DMSFolderObjects;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.dbo.ContentTypeDBObject;
import es.cls.dms.dbo.ContentTypedDocument;
import es.cls.dms.dbo.DefaultFolderCTDbObject;
import es.cls.dms.dbo.NodePropertiesDBObject;
import es.cls.dms.service.DMSService;
import es.cls.doc.ESDocAPI;
import es.cls.doc.RevisionDataSetManagerImpl.CSDOCS;
import es.cls.hds.HdsTrVw;
import es.cls.hds.hdsNode;
//import org.apache.solr.request.SolrQueryRequest;
//import org.apache.solr.response.SolrQueryResponse;

public class DMSSearch extends DMSBaseClass
{
     String userCode = null;
     
     public enum SUGG_TYPE {
          INFIX, FUZZY
     };
     
     public DMSSearch()
     {
     }
     
     public JSONObject simpleSearch(String textToSearch, String _userCode, clsParams _params) throws Exception
     {
          JSONObject jo = new JSONObject();
          try
          {
               int indexOfContextPath = _params.getReqObj().getRequestURL().indexOf(_params.getReqObj().getContextPath());
               String serverContextName = _params.getReqObj().getRequestURL().substring(0 , indexOfContextPath)
                         + _params.getReqObj().getContextPath();
               String webServiceUrl = serverContextName + "/apps/esci/DMS/select?q=" + textToSearch.replace(" " , "%20") + "&wt=json";
               HttpClient httpClient = new DefaultHttpClient();
               HttpGet httpPost = new HttpGet(webServiceUrl);
               
               Enumeration<String> enumer = _params.getReqObj().getHeaderNames();
               if (enumer != null)
               {
                    while (enumer.hasMoreElements())
                    {
                         String headerName = enumer.nextElement();
                         httpPost.setHeader(headerName , _params.getReqObj().getHeader(headerName));
                    }
               }
               
               HttpResponse response = httpClient.execute(httpPost);
               HttpEntity result = response.getEntity();
               
               String responseString = EntityUtils.toString(result , "UTF-8");
               JSONObject responseJson = new JSONObject(responseString);
               JSONObject responseJsonResponse = responseJson.getJSONObject("response");
               
               String FilePath = null , extension = null , FileName = null , convertedDate;
               String tableName = null , recordKey = null;
               String uri = null;
               DateFormat dateFormatNeeded;
               ESDocAPI esDoc = null;
               if (Integer.parseInt(responseJsonResponse.getString("numFound")) > 0)
               {
                    JSONObject jsonAnswersArray = getSimpleSearchHeaders();
                    JSONArray jsonAnswers = responseJsonResponse.getJSONArray("docs");
                    JSONObject joAnswer , joTmp;
                    for (int i = 0; i < jsonAnswers.length(); i++)
                    {
                         joAnswer = jsonAnswers.getJSONObject(i);
                         joTmp = new JSONObject();
                         tableName = joAnswer.getString("TableName");
                         recordKey = joAnswer.getJSONArray("cs_UKValue").getString(0);
                         uri = ESDocAPI.getFirstDocURI(DMSService.DBName , tableName , recordKey , "");
                         
                         if (uri != "" && uri != null)
                         {
                              esDoc = new ESDocAPI(uri);
                              FilePath = esDoc.getFileName();
                              extension = FilenameUtils.getExtension(FilePath);
                              FileName = esDoc.getDocName();
                              joTmp.put("DocIcon" , extension.toLowerCase());
                              joTmp.put("Title" , FileName);
                              dateFormatNeeded = new SimpleDateFormat("MM-dd-yyyy hh:mm:ss");
                              convertedDate = dateFormatNeeded.format(esDoc.getLatestRevision().getCreationDate());
                              joTmp.put("Created" , ""
                                        + dateFormatNeeded.format(esDoc.getRevisions().get(esDoc.getRevisions().size() - 1).getCreationDate()) + "");
                              joTmp.put("Author" , esDoc.getRevisions().get(esDoc.getRevisions().size() - 1).getUser());
                              joTmp.put("UniqueId" , tableName + DMSGetData.recordSeparator + recordKey);
                              joTmp.put("LastModifiedTime" , convertedDate);
                              joTmp.put("EditorOWSUSER" , esDoc.getLatestRevision().getUser());
                              joTmp.put("Path" , esDoc.getURL());
                              try
                              {
                                   String content = String.valueOf(joAnswer.getJSONArray("cs_docs").get(0));
                                   int indexOfWord = content.toLowerCase().indexOf(textToSearch.replace("%20" , " ").toLowerCase());
                                   joTmp.put("HitHighlightedSummary" , "..."
                                             + content.substring(indexOfWord ,
                                                       content.length() < 100 ? content.length()
                                                                 : (indexOfWord + 100 > content.length() ? content.length() : indexOfWord + 100))
                                             + "...");
                              }
                              catch (Exception e)
                              {
                                   joTmp.put("HitHighlightedSummary" , joAnswer.getJSONArray("cs_docs").get(0));
                              }
                              jsonAnswersArray.append("DataSource" , joTmp);
                         }
                    }
                    jsonAnswersArray.put("IndexNumber" , Integer.parseInt(responseJsonResponse.getString("numFound")));
                    jo.put("d" , jsonAnswersArray);
               }
               else
               {
                    jo.put("d" , "</error>  No results Found");
               }
          }
          catch (Exception ex)
          {
               ex.printStackTrace();
          }
          return jo;
     }
     
     private JSONObject getSimpleSearchHeaders() throws Exception
     {
          
          JSONObject joHeader = new JSONObject();
          JSONObject joTmp = new JSONObject();
          joTmp.put("Name" ,
                    "\u003ca class=\u0027GridPreviewIcon\u0027 id=\u0027ToggleFilter\u0027\u003e\u003ci class=\"fa fa-lg FilterIcon GridIconLeft\"\u003e\u003c/i\u003e\u003c/a\u003e");
          
          joTmp.put("Value" , "DocIcon");
          
          joTmp.put("Type" , "Icon");
          
          joTmp.put("Hidden" , false);
          
          joHeader.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          
          joTmp.put("Name" , "");
          
          joTmp.put("Value" , "Path");
          
          joTmp.put("Type" , "Path");
          
          joTmp.put("Hidden" , false);
          
          joHeader.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          
          joTmp.put("Name" , clsStaticData.transKeyWord("Name" , CurrentESSession.getPreferedUserLanguage()));
          
          joTmp.put("Value" , "Title");
          
          joTmp.put("Type" , "Text");
          
          joTmp.put("Hidden" , false);
          
          joHeader.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          
          joTmp.put("Name" , clsStaticData.transKeyWord("Content" , CurrentESSession.getPreferedUserLanguage()));
          
          joTmp.put("Value" , "HitHighlightedSummary");
          
          joTmp.put("Type" , "Text");
          
          joTmp.put("Hidden" , false);
          
          joHeader.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          
          joTmp.put("Name" , clsStaticData.transKeyWord("Created" , CurrentESSession.getPreferedUserLanguage()));
          
          joTmp.put("Value" , "Created");
          
          joTmp.put("Type" , "DateTime");
          
          joTmp.put("Hidden" , false);
          
          joHeader.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          
          joTmp.put("Name" , clsStaticData.transKeyWord("Created_By" , CurrentESSession.getPreferedUserLanguage()));
          
          joTmp.put("Value" , "Author");
          
          joTmp.put("Type" , "Author");
          
          joTmp.put("Hidden" , false);
          
          joHeader.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          
          joTmp.put("Name" , clsStaticData.transKeyWord("Modified" , CurrentESSession.getPreferedUserLanguage()));
          
          joTmp.put("Value" , "LastModifiedTime");
          
          joTmp.put("Type" , "DateTime");
          
          joTmp.put("Hidden" , false);
          
          joHeader.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          
          joTmp.put("Name" , clsStaticData.transKeyWord("Modified_By" , CurrentESSession.getPreferedUserLanguage()));
          
          joTmp.put("Value" , "EditorOWSUSER");
          
          joTmp.put("Type" , "Editor");
          
          joTmp.put("Hidden" , false);
          
          joHeader.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          
          return joHeader;
     }
     
     public JSONObject advSearchForm(String folderId, String contentTypeId, String contenttypestype, String userCode, clsParams params,
               String metasearch) throws Exception
     {
          JSONObject retVal = new JSONObject();
          String recordContentType = StringUtils.EMPTY;
          if (contentTypeId.isEmpty() && contenttypestype.equals("2"))
               contentTypeId = DefaultFolderCTDbObject.DEAFULT_FOLDER_CT_ID;
          else if (contentTypeId.isEmpty() && contenttypestype.equals("3"))
          {
               recordContentType = SqlTool.selectOneString(DMSService.DBName , DmsQueries.GET_RECORD_CONTENT_TYPE);
               contentTypeId = (contentTypeId.contains("undefined") || contentTypeId == "") ? recordContentType : contentTypeId;
          }
          else
               contentTypeId = (contentTypeId.contains("undefined") || contentTypeId == "") ? "1" : contentTypeId;
          
          JSONObject joTmp = new JSONObject();
          
          JSONObject joTmpRec = new JSONObject();
          String strTableName = "";
          if (contenttypestype.isEmpty())
               contenttypestype = "1";
          retVal.put("contentTypes" , DMSFolderObjects.getAllContentTypes(contenttypestype));
          retVal.put("defaultContentTypeId" , DMSFolderObjects.defaultDMSContentTypeId);
          JSONObject joTmp2 = new JSONObject();
          
          JSONArray ja = retVal.getJSONArray("contentTypes");
          
          for (int i = 0; i < ja.length(); i++)
          {
               joTmp2 = ja.getJSONObject(i);
               
               if (joTmp2.getString("Id").equals(contentTypeId))
               {
                    
                    retVal.put("contentTypeFieldId" , "cntn" + joTmp2.getString("Id"));
                    
                    joTmp.put("FieldId" , "cntn" + joTmp2.getString("Id"));
                    
                    joTmp.put("ValueAsHTML" , joTmp2.getString("Name"));
                    
                    joTmp.put("Id" , "cntn" + joTmp2.getString("Id"));
                    
                    joTmp.put("Title" , clsStaticData.transKeyWord("ContentType" , CurrentESSession.getPreferedUserLanguage()));
                    
                    joTmp.put("Hidden" , false);
                    
                    joTmp.put("IMEMode" , "null");
                    
                    joTmp.put("Name" , "ContentType");
                    
                    joTmp.put("Required" , false);
                    
                    joTmp.put("Direction" , "none");
                    
                    joTmp.put("FieldType" , "Computed");
                    
                    joTmp.put("Description" , "");
                    
                    joTmp.put("ReadOnlyField" , false);
                    
                    joTmp.put("Type" , "Computed");
                    
                    // joTmp.put("JsonClientFormFieldSchema", joTmpChild);
                    
                    joTmp.put("Include" , "true");
                    
                    retVal.append("fields" , joTmp);
               }
               joTmp = new JSONObject();
               
               joTmpRec = new JSONObject();
          }
          
          // strTableName = DMSGetData.getTableNameFromContentId(contentTypeId);
          
          strTableName = ContentTypeDBObject.getTableNameByCTID(contentTypeId);
          TableDesc tdesc = new TableDesc(strTableName);
          
          String fields = tdesc.getAllFields("search"); // query , update
          List<String> allFields = new ArrayList<String>();
          String[] csDocsfields = null;
          String[] fieldNames = null;
          boolean isMetaChecked = false;
          String[] contentTypeFieldNames = fields.split(",");
          boolean isMultipleContentType = false;
          
          if (!folderId.isEmpty())
          {
               if (!folderId.contains("-"))
               {
                    JSONObject nodeProps = new DMSCabinetProp().getNodeProperties(folderId , false);
                    isMultipleContentType = (nodeProps.getString(NodePropertiesDBObject.TABLE.ISADOCUMENT).equals("0")) ? false : true;
               }
               else
               {
                    isMultipleContentType = true;
               }
          }
          
          if (isMultipleContentType)
          {
               TableDesc csDocstdesc = new TableDesc(DMSService.DBName , CSDOCS.TABLENAME);
               
               String csDocsfieldsString = csDocstdesc.getAllFields("search"); // query
                                                                               // ,
                                                                               // update
               csDocsfields = csDocsfieldsString.split(",");
               
          }
          
          if (metasearch.equals("false"))
          {
               isMetaChecked = false;
               for (String field : contentTypeFieldNames)
               {
                    allFields.add(field);
               }
          }
          else
          {
               isMetaChecked = true;
               if (csDocsfields != null)
                    for (String field : csDocsfields)
                    {
                         allFields.add(field);
                    }
          }
          fieldNames = new String[allFields.size()];
          allFields.toArray(fieldNames);
          int size = fieldNames.length;
          
          String fieldName;
          for (int i = 0; i < size; i++)
          {
               
               fieldName = fieldNames[i].trim();
               
               String transHeader , fieldDesc;
               try
               {
                    fieldDesc = joTmpRec.getJSONObject(fieldName).getString("label");
                    
                    if (clsStaticData.getInstance().getParamValue("FieldDesc").equalsIgnoreCase("dico"))
                    {
                         transHeader = clsStaticData.transKeyWord(fieldDesc , CurrentESSession.getAttributeString("language1" , "EN") , fieldName);
                    }
                    else
                    {
                         transHeader = fieldName;
                    }
               }
               catch (Exception ex)
               {
                    // valueAsHtml = "";
                    if (clsStaticData.getInstance().getParamValue("FieldDesc").equalsIgnoreCase("dico"))
                    {
                         transHeader = clsStaticData.transKeyWord(fieldName , CurrentESSession.getAttributeString("language1" , "EN") , fieldName);
                    }
                    else
                    {
                         transHeader = fieldName;
                    }
               }
               
               joTmp.put("FieldId" , fieldName);
               
               joTmp.put("Id" , fieldName);
               
               joTmp.put("Title" , transHeader);
               
               joTmp.put("Hidden" , (tdesc.getUKField() == fieldName));
               
               joTmp.put("IMEMode" , "null");
               
               joTmp.put("Name" , fieldName);
               
               joTmp.put("Required" , String.valueOf(tdesc.isMandatory(fieldName)));
               
               joTmp.put("Direction" , "none");
               
               joTmp.put("FieldType" , DMSGetData.getFieldType(tdesc , fieldName));
               
               if (DMSGetData.getFieldType(tdesc , fieldName).equalsIgnoreCase("datetime"))
               {
                    joTmp.put("DisplayFormat" , 1);
                    joTmp.put("CalendarType" , 1);
               }
               
               // joTmpChild.put("Description", tdesc.getFieldProp(fieldName,
               // "desc"));
               joTmp.put("Description" , "");
               
               joTmp.put("ReadOnlyField" , String.valueOf(tdesc.isUpdatable(fieldName)));
               
               joTmp.put("Type" , DMSGetData.getFieldType(tdesc , fieldName));
               
               // joTmp.put("JsonClientFormFieldSchema", joTmpChild);
               
               joTmp.put("Include" , "true");
               
               retVal.append("fields" , joTmp);
               
               joTmp = new JSONObject();
               
          }
          
          retVal.put("isMetaChecked" , isMetaChecked);
          return retVal;
     }
     
     public static JSONObject advSearchGetDataQuery(String folderId, String contentTypeId, String includeSubFolder, String viewId, String viewFields,
               String queryText, String userCode, clsParams _params) throws Exception
     {
          JSONObject xmlQueryJson = XML.toJSONObject(queryText.trim().replace("\\" , ""));
          JSONObject ja;
          DBUtil dbUtil = null;
          ResultSet rs = null;
          JSONObject jo = new JSONObject();
          String whereConditions = "";
          try
          {
               dbUtil = new DBUtil(DMSService.DBName);
               
               try
               {
                    ja = xmlQueryJson.getJSONObject("Where").getJSONObject("And").getJSONObject("And");
               }
               catch (Exception es)
               {
                    if (xmlQueryJson.getJSONObject("Where").has("And"))
                    {
                         ja = xmlQueryJson.getJSONObject("Where").getJSONObject("And");
                         
                         String[] names = JSONObject.getNames(ja);
                         
                         if (!names[0].contains("BeginsWith"))
                         {
                              ja.remove(names[1]);
                         }
                         else
                         {
                              ja.remove(names[0]);
                         }
                    }
                    else
                    {
                         ja = new JSONObject();
                    }
               }
               
               if (ja.length() > 0)
                    whereConditions = getQuery(ja , "");
               
               String TableId = ContentTypeDBObject.getTableNameByCTID(contentTypeId);
               rs = dbUtil.execQueryPrepareStatement("CSTABLES" , "SELECT TABLENAME FROM CSTABLES WHERE DKEY =  '" + TableId + "'" , null ,
                         ResultSet.TYPE_SCROLL_SENSITIVE , ResultSet.CONCUR_READ_ONLY);
               rs.next();
               jo.put("query" , whereConditions);
               jo.put("tableName" , dbUtil.getFieldValue(rs , 1));
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace());
          }
          finally
          {
               if (rs != null)
                    rs.close();
               DBUtil.close(dbUtil);
          }
          return jo;
     }
     
     public JSONObject advSearchGetData(String folderId, String contentTypeId, String includeSubFolder, String viewId, String viewFields,
               String queryText, String userCode, clsParams _params) throws Exception
     {
          JSONObject xmlQueryJson = XML.toJSONObject(queryText.trim().replace("\\" , ""));
          JSONObject ja;
          ResultSet rs = null;
          JSONObject jo = new JSONObject();
          try
          {
        	  openConnection(DMSService.DBName);
        	  DBUtil dbUtil = modify.getFromDBUtilPool(DMSService.DBName);
        	  dbUtil.setAutoCommit(false);
               try
               {
                    ja = xmlQueryJson.getJSONObject("Where").getJSONObject("And").getJSONObject("And");
               }
               catch (Exception es)
               {
                    if (xmlQueryJson.getJSONObject("Where").has("And"))
                    {
                         ja = xmlQueryJson.getJSONObject("Where").getJSONObject("And");
                         
                         String[] names = JSONObject.getNames(ja);
                         
                         if (!names[0].contains("BeginsWith"))
                         {
                              ja.remove(names[1]);
                         }
                         else
                         {
                              ja.remove(names[0]);
                         }
                    }
                    else
                    {
                         ja = new JSONObject();
                    }
               }
               
               String whereConditions = "";
               if (ja.length() > 0)
                    whereConditions = getQuery(ja , "");
               
               
               
               String TableId = ContentTypeDBObject.getTableNameByCTID(contentTypeId);
               rs = dbUtil.execQueryPrepareStatement("CSTABLES" , "SELECT TABLENAME FROM CSTABLES WHERE DKEY =  '" + TableId + "'" , null ,
                         ResultSet.TYPE_SCROLL_SENSITIVE , ResultSet.CONCUR_READ_ONLY);
               
               JSONObject joTmp = new JSONObject();
               JSONObject joTmp2 = new JSONObject();
               
               JSONArray ja2 = new JSONArray();
               jo = DMSGetData.getStaticTableHeaders();
               
               jo.getJSONArray("ColumnsHeader").getJSONObject(1).put("Name" , "");
               jo.getJSONArray("ColumnsHeader").getJSONObject(1).put("Value" , "Path");
               jo.getJSONArray("ColumnsHeader").getJSONObject(1).put("Type" , "Path");
               
               joTmp = new JSONObject();
               
               String strTableName = "";
               /*
                * while (rs.next()) {
                */
               rs.next();
               try
               {
                    strTableName = dbUtil.getFieldValue(rs , 1);
                    
                    System.out.println("-------------------------" + strTableName + "----------------------------");
                    String resJson = DMSGetData.getTableXMLData(strTableName , whereConditions , _params , null , false , null);
                    if (resJson == "" || resJson == null)
                         return null;
                    JSONObject xmlJson = XML.toJSONObject(resJson.trim());
                    // if(xmlJson.getJSONObject(strTableName).getJSONArray("record").length()
                    // > 0){
                    int nbRecords = Integer.valueOf(xmlJson.getJSONObject(strTableName).get("NumberOfRecords").toString());
                    if (nbRecords > 0)
                    {
                         
                         String uri = "";
                         String recID;
                         String extension = "";
                         String FileName = "" , FilePath = "";
                         ESDocAPI esDoc;
                         try
                         {
                              ja2 = xmlJson.getJSONObject(strTableName).getJSONArray("record");
                         }
                         catch (Exception e)
                         {
                              ja2 = new JSONArray().put(xmlJson.getJSONObject(strTableName).getJSONObject("record"));
                         }
                         ContentTypedDocument document;
                         for (int j = 0; j < ja2.length(); j++)
                         {
                              
                              joTmp2 = ja2.getJSONObject(j);// new JSONObject();
                              
                              recID = joTmp2.getString("UniqueKeyValue");
                              
                              uri = ESDocAPI.getFirstDocURI(DMSService.DBName , strTableName , recID , "");
                              
                              if (uri != "" && uri != null)
                              {
                                   
                                   esDoc = new ESDocAPI(uri);
                                   FilePath = esDoc.getFileName();
                                   extension = FilenameUtils.getExtension(FilePath);
                                   FileName = esDoc.getDocName();
                                   
                                   joTmp.put("DocIcon" , extension.toLowerCase());
                                   joTmp.put("Icon" , extension.toLowerCase());
                                   
                                   joTmp.put("FileLeafRef" , FileName);
                                   DateFormat dateFormatNeeded = new SimpleDateFormat("MM-dd-yyyy hh:mm:ss");
                                   String convertedDate = dateFormatNeeded.format(esDoc.getLatestRevision().getCreationDate());
                                   
                                   joTmp.put("Modified" , convertedDate);
                                   
                                   joTmp.put("Editor" , esDoc.getLatestRevision().getUser());
                                   
                                   joTmp.put("LinkFilename" , FileName);
                                   
                                   joTmp.put("LinkFilenameNoMenu" , FileName);
                                   
                                   joTmp.put("UniqueId" , strTableName + DMSGetData.recordSeparator + recID);
                                   
                                   joTmp.put("PermMask" , "0x7fffffffffffffff");
                                   
                                   joTmp.put("Created" ,
                                             dateFormatNeeded.format(esDoc.getRevisions().get(esDoc.getRevisions().size() - 1).getCreationDate()));
                                   
                                   joTmp.put("FileRef" , uri);
                                   
                                   joTmp.put("ID" , strTableName + DMSGetData.recordSeparator + recID);
                                   
                                   joTmp.put("CheckoutUser" ,
                                             (esDoc.getLatestRevision().getLockUser() == null && !esDoc.getLatestRevision().isLocked()) ? ""
                                                       : esDoc.getLatestRevision().getLockUser());
                              }
                              else
                              {
                                   joTmp.put("DocIcon" , "");
                                   
                                   joTmp.put("FileLeafRef" , "");
                                   
                                   joTmp.put("Modified" , "");
                                   
                                   joTmp.put("Editor" , "");
                                   
                                   joTmp.put("LinkFilename" , "");
                                   
                                   joTmp.put("LinkFilenameNoMenu" , "");
                                   
                                   joTmp.put("UniqueId" , recID);
                                   
                                   joTmp.put("PermMask" , "0x7fffffffffffffff");
                                   
                                   joTmp.put("Created" , "");
                                   
                                   joTmp.put("FileRef" , "");
                                   
                                   joTmp.put("ID" , recID);
                                   
                                   joTmp.put("CheckoutUser" , "");
                              }
                              document = new ContentTypedDocument(strTableName , recID);
                              joTmp.put("nodeId" , document.getNodeId());
                              
                              jo.append("DataSource" , joTmp);
                              joTmp2 = new JSONObject();
                              joTmp = new JSONObject();
                         }
                    }
               }
               catch (Exception ex)
               {
                    clsStaticData.tra.error(ex.getStackTrace().toString());
               }
               // }
               
               // if (noRecords)
               // jo.put("DataSource", joTmp);
          }
          catch (Exception e)
          {
               e.printStackTrace();
          }
          finally
          {
               // dbUtil.close();
              
               DBUtil.closeRS(rs);
               
               closeConnection();
          }
          return new JSONObject().put("d" , jo);
     }
     
     public static String getQuery(JSONObject ja, String query) throws Exception
     {
          String tempQuery = " ";
          
          String[] names = JSONObject.getNames(ja);
          
          if (!names[0].contains("And"))
          {
               try
               {
                    tempQuery += "  " + getOperatorValue(ja.get(names[0]) , GetOperatorString(names[0] , ""));
               }
               catch (Exception joExcp)
               {
                    
               }
          }
          if (names[0].contains("And"))
               tempQuery += " And " + getQuery(ja.getJSONObject(names[0]) , tempQuery);
          if (names.length > 1)
          {
               
               if (!names[0].contains("And") && !names[1].contains("And"))
                    tempQuery += " AND  ";
               
               if (!names[1].contains("And"))
                    tempQuery += "  " + getOperatorValue(ja.get(names[1]) , GetOperatorString(names[1] , ""));
               
               if (names[1].contains("And"))
                    tempQuery += " And " + getQuery(ja.getJSONObject(names[1]) , tempQuery);
               
          }
          return tempQuery;// +" "+query;
     }
     
     public static String getOperatorValue(Object _jo, String queryFormat) throws Exception
     {
          String retVal = "";
          if (_jo instanceof JSONArray)
          {
               JSONArray ja = (JSONArray) _jo;
               for (int i = 0; i < ja.length(); i++)
               {
                    if (i > 0)
                    {
                         retVal += " AND ";
                    }
                    
                    retVal += getOperatorValue(ja.getJSONObject(i) , queryFormat);
                    
               }
          }
          else
          {
               if (_jo instanceof JSONObject)
               {
                    JSONObject jo = (JSONObject) _jo;
                    if (jo.has("Value"))
                    {
                         if (jo.getJSONObject("Value").getString("Type").toLowerCase().contains("datetime"))
                         {
                              DateFormat dateFormatNeeded = new SimpleDateFormat("dd/MMM/yyyy hh:mm:ssa");
                              DateFormat userDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                              String val = jo.getJSONObject("Value").getString("content").split("T")[0] + " "
                                        + jo.getJSONObject("Value").getString("content").split("T")[1].substring(0 ,
                                                  jo.getJSONObject("Value").getString("content").split("T")[1].lastIndexOf('Z'));
                              Date date = userDateFormat.parse(val);
                              
                              String convertedDate = dateFormatNeeded.format(date);
                              return String.format(queryFormat , jo.getJSONObject("FieldRef").getString("Name") , "'" + convertedDate + "'");
                         }
                         retVal = String.format(queryFormat , jo.getJSONObject("FieldRef").getString("Name") ,
                                   jo.getJSONObject("Value").getString("content"));
                    }
                    else
                    {
                         retVal = String.format(queryFormat , jo.getJSONObject("FieldRef").getString("Name"));
                    }
               }
          }
          
          return retVal;// String.format(queryFormat,jo.getJSONObject("FieldRef").getString("Name"),jo.ge
          // tJSONObject("Value").getString("content"));
     }
     
     public static String GetOperatorString(String tagName, String operatorType)
     {
          String operatorString = "";
          
          switch (tagName) {
               case "Or":
                    operatorString = "OR";
                    operatorType = "statement";
                    break;
               case "And":
                    operatorString = "AND";
                    operatorType = "statement";
                    break;
               case "Eq":
                    operatorString = "%s = '%s'";
                    operatorType = "value";
                    break;
               case "Neq":
                    operatorString = "%s != '%s'";
                    operatorType = "value";
                    break;
               case "Gt":
                    operatorString = "%s > %s";
                    operatorType = "value";
                    break;
               case "Lt":
                    operatorString = "%s < %s";
                    operatorType = "value";
                    break;
               case "Geq":
                    operatorString = "%s >= %s";
                    operatorType = "value";
                    break;
               case "Leq":
                    operatorString = "%s <= %s";
                    operatorType = "value";
                    break;
               case "BeginsWith":
                    operatorString = "LOWER(%s) LIKE LOWER('%s%%')";
                    operatorType = "value";
                    break;
               case "Contains":
                    operatorString = "LOWER(%s) LIKE LOWER('%%%s%%')";
                    operatorType = "value";
                    break;
               case "IsNotNull":
                    operatorString = "%s IS NOT NULL";
                    operatorType = "value";
                    break;
               case "IsNull":
                    operatorString = "%s IS  NULL";
                    operatorType = "value";
                    break;
               default:
                    operatorString = "";
                    operatorType = "";
                    break;
          }
          
          return operatorString;
     }
     
     public JSONObject folderSearch(String filterText, String userCode, String folderId) throws Exception
     {
          
          JSONObject retVal = new JSONObject();
          JSONObject joTmp = new JSONObject();
          JSONObject nodeProps = null;
          
          joTmp.put("Name" ,
                    "\u003ca class=\u0027GridPreviewIcon\u0027 id=\u0027ToggleFilter\u0027\u003e\u003ci class=\"fa fa-lg FilterIcon GridIconLeft\"\u003e\u003c/i\u003e\u003c/a\u003e");
          
          joTmp.put("Value" , "DocIcon");
          
          joTmp.put("Type" , "Icon");
          
          joTmp.put("Hidden" , false);
          
          retVal.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          
          joTmp.put("Name" , "");
          
          joTmp.put("Value" , "FolderPath");
          
          joTmp.put("Type" , "FolderPath");
          
          joTmp.put("Hidden" , false);
          
          retVal.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          
          joTmp.put("Name" , clsStaticData.transKeyWord("Name" , CurrentESSession.getPreferedUserLanguage()));
          
          joTmp.put("Value" , "FileLeafRef");
          
          joTmp.put("Type" , "File");
          
          joTmp.put("Hidden" , false);
          
          retVal.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          
          joTmp.put("Name" , clsStaticData.transKeyWord("Title" , CurrentESSession.getPreferedUserLanguage()));
          
          joTmp.put("Value" , "Title");
          
          joTmp.put("Type" , "Text");
          
          joTmp.put("Hidden" , false);
          
          retVal.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          
          joTmp.put("Name" , clsStaticData.transKeyWord("Path" , CurrentESSession.getPreferedUserLanguage()));
          
          joTmp.put("Value" , "FileRef");
          
          joTmp.put("Type" , "FileRef");
          
          joTmp.put("Hidden" , false);
          
          retVal.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          
          // retVal.put("DataSource",new JSONObject());
          
          openConnection(DMSService.DBName);
          ResultSet rs = null;
          DBUtil tmpCon = null;
          try
          {
        	  openConnection(DMSService.DBName);
        	  DBUtil dbUtil = modify.getFromDBUtilPool(DMSService.DBName);
        	  dbUtil.setAutoCommit(false);
               tmpCon = new DBUtil();
               if (folderId.equalsIgnoreCase("00000000-0000-0000-0000-000000000000"))
                    rs = dbUtil.execQuery(
                              "SELECT DKEY,NAME,FATHER_ID FROM HDSNODE WHERE SKELETON=1 AND LOWER(NAME) LIKE LOWER('%" + filterText + "%')");
               else
               {
                    // folderId = String.valueOf(DMSBaseClass.hdsDefaultRootId);
                    int FATHERID = Integer.parseInt(folderId);
                    List<String> matches = new ArrayList<String>();
                    matches = findFolderSearch(FATHERID , matches , filterText);
                    
                    String Ids = toCommaSeprated(matches);
                    /*
                     * HDSTreeView treeView = new HDSTreeView(); HdsTrVw hdsTreeView = new HdsTrVw(userCode, DMSService.DBName); Vector<String> children = hdsTreeView.getChildren(FATHERID); Element achild = null; for(String child : children) { achild = hdsTreeView.getNodeByInfos(child, null, null, null, null, null, null); achild.getAttributes();
                     * 
                     * 
                     * }
                     */
                    
                    rs = dbUtil.execQuery("SELECT DKEY,NAME,FATHER_ID FROM HDSNODE WHERE SKELETON=1 AND DKEY IN (" + Ids
                              + ") AND LOWER(NAME) LIKE LOWER('%" + filterText + "%')");
               }
               
               String name , key;
               hdsNode node;
               
               while (rs.next())
               {
                    key = rs.getString("DKEY");
                    name = rs.getString("NAME");
                    
                    node = new hdsNode(Long.valueOf(key) , dbUtil , tmpCon , CurrentESSession.getUserCode());
                    
                    nodeProps = new DMSCabinetProp().getNodeProperties(key , false);
                    
                    joTmp.put("nodeType" , nodeProps.getString("NODETYPE").toLowerCase());
                    joTmp.put("ID" , false);
                    joTmp.put("FileLeafRef" , /* key + ";#" + */name);
                    joTmp.put("Title" , "");
                    joTmp.put("UniqueId" , key + ";#" + key);// {"+name+"-"+father+"}");
                    joTmp.put("PermMask" , "0x7fffffffffffffff");
                    joTmp.put("ContentTypeId" , "0x012000A5ABC10637B9964CB54AEF827C661507");
                    joTmp.put("Created" , "");
                    joTmp.put("FileRef" , node.getPathFromRoot(false));
                    retVal.append("DataSource" , joTmp);
                    joTmp = new JSONObject();
                    node.close();
                    
               }
               
          }
          catch (Exception ex)
          {
               ex.printStackTrace();
          }
          finally
          {
               DBUtil.close(tmpCon);
               DBUtil.closeRS(rs);
               closeConnection();
          }
          
          return new JSONObject().put("d" , retVal);
     }
     
     private String toCommaSeprated(List<String> matches)
     {
          StringBuffer sb = new StringBuffer();
          sb.append("'");
          for (String match : matches)
          {
               sb.append(match);
               sb.append("','");
               
          }
          sb.append("'");
          sb.replace(sb.length() - 3 , sb.length() , "");
          return sb.toString();
     }
     
     public List<String> findFolderSearch(int Id, List<String> matchNodes, String filter) throws JSONException, NumberFormatException, ESException
     {
          
          HdsTrVw hdsTreeView = new HdsTrVw(userCode , DMSService.DBName);
          Vector<String> children = hdsTreeView.getChildren(Id);
          Vector<String> newChildren = null;
          for (String child : children)
          {
               try
               {
                    newChildren = hdsTreeView.getChildren(Long.valueOf(child));
                    matchNodes.add(child);
                    
               }
               catch (Exception e)
               {
                    e.printStackTrace();
               }
               finally
               {
                    hdsTreeView.close();
               }
               
               if (newChildren.size() > 0)
               {
                    matchNodes = findFolderSearch(Integer.valueOf(child) , matchNodes , filter);
               }
               
          }
          
          return matchNodes;
          
     }
     
     public List<String> findImmediateChildren(int Id)
     {
          List<String> matchNodes = new ArrayList<String>();
          HdsTrVw hdsTreeView = new HdsTrVw(userCode , DMSService.DBName);
          Vector<String> children = hdsTreeView.getChildren(Id);
          for (String child : children)
          {
               matchNodes.add(child);
          }
          hdsTreeView.close();
          return matchNodes;
          
     }
     
     
     
     
     private String getQuery(List<NameValuePair> params) throws UnsupportedEncodingException
     {
         StringBuilder result = new StringBuilder();
         boolean first = true;

         
         
         for (NameValuePair pair : params)
         {
             if (first)
                 first = false;
             else
                 result.append("&");

             result.append(URLEncoder.encode(pair.getName(), "UTF-8"));
             result.append("=");
             result.append(URLEncoder.encode(pair.getValue(), "UTF-8"));
         }

         return result.toString();
     }
     
     
     

     public String testSimpleSearch(clsParams _params, String contentSearchText, ArrayList<String> nodeList) throws Exception
	{
    	return testSimpleSearch(_params, contentSearchText, nodeList, "false");
	}
     
     public String testSimpleSearch(clsParams _params, String contentSearchText, ArrayList<String> nodeList, String searchOCR) throws Exception
	{
    	 
    	 System.out.println("\n\n\n SOLR SEARCH----------------- \n\n\n");
 	    //for localhost testing only
 	    javax.net.ssl.HttpsURLConnection.setDefaultHostnameVerifier(
 	    new javax.net.ssl.HostnameVerifier(){

 	        public boolean verify(String hostname,
 	                javax.net.ssl.SSLSession sslSession) {
 	            if (hostname.equals("localhost")) {
 	                return true;
 	            }
 	            return false;
 	        }
 	    });
 	    
 	    
        // Create a trust manager that does not validate certificate chains
 	    try {
        TrustManager[] trustAllCerts = new TrustManager[] {new X509TrustManager() {
            public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                return null;
            }
            public void checkClientTrusted(X509Certificate[] certs, String authType) {
            }
            public void checkServerTrusted(X509Certificate[] certs, String authType) {
            }
        }
        };

        // Install the all-trusting trust manager
        SSLContext sc = SSLContext.getInstance("SSL");
        sc.init(null, trustAllCerts, new java.security.SecureRandom());
        HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

        // Create all-trusting host name verifier
        HostnameVerifier allHostsValid = new HostnameVerifier() {
 

			@Override
			public boolean verify(String hostname, SSLSession session) {
				// TODO Auto-generated method stub
				return false;
			}
        };
 	    }catch (Exception e) {
			// TODO: handle exception
		}
 	    
//		String serverContextName = clsStaticData.getParamString("localhost_Link")//"http://localhost:8090"
//				+ _params.getReqObj().getContextPath();// clsStaticData.getParamString("core-contexturl");
//														// //"http://localhost:9090" +
														// _params.getReqObj().getContextPath();
        String serverContextName = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "solr-contexturl", "");
		ServiceImpl dmsService = (ServiceImpl) clsStaticData._serviceManager.getService(DMSService.DMS_SERVICE_NAME);
		String indexName = dmsService.getParamValue(ParameterNames.CONTENT_SEARCH_INDEX);//"attachIndex"

		String webServiceUrl = serverContextName + "/rest/collections/" + indexName + "/select";
//		webServiceUrl += "?user_token=6fb3360d55bc1b9cafb7ed4aceacd36643d2bbb42236ef81170c7f2c5f5ccfc7329cce65926e306e69528c98c812b33b";
		
		System.out.println("\n\n\n solr path index =========== " + webServiceUrl+"\n\n\n");
		ArrayList<NameValuePair> postParameters = new ArrayList<NameValuePair>();

//		String dep = "";
//
//		if (CurrentESSession.getAttribute("dmsUserDefaultDepartmentId") != null
//				&& StringUtils.isNotBlank(CurrentESSession.getAttribute("dmsUserDefaultDepartmentId").toString())) {
//
//			dep = " AND DEPARTMENT_CREATED:" + CurrentESSession.getAttribute("dmsUserDefaultDepartmentId").toString();
//
//		}
//		if (!contentSearchText.equalsIgnoreCase("*")) {
//			// postParameters.add(new BasicNameValuePair("q" , URLEncoder.encode("*" +
//			// contentSearchText + "*", CurrentESSession.getEncoding()) ));
//			postParameters.add(new BasicNameValuePair("q", "(cs_contents:" + escapeSolrValue(contentSearchText) + ") AND (TableName:DMS_ATTACHMES_CONT_SEARCH OR TableName:DMS_RECORD_CS ) " + buildNodeRightFilter(nodeList)));
//			clsStaticData.tra.fatal("(cs_contents:" + escapeSolrValue(contentSearchText) + ") AND (TableName:DMS_ATTACHMES_CONT_SEARCH OR TableName:DMS_RECORD_CS ) " + buildNodeRightFilter(nodeList));
//		} else {
//			postParameters.add(new BasicNameValuePair("q", "*" + " AND " + " (TableName:DMS_ATTACHMES_CONT_SEARCH OR TableName:DMS_RECORD_CS ) "  + buildNodeRightFilter(nodeList)));
//		}
		
		if (!contentSearchText.equalsIgnoreCase("*") && searchOCR.equalsIgnoreCase("false")) 
		{
//			if(CurrentESSession.getUserCode().equals("admin")) {
//				postParameters.add(new BasicNameValuePair("q", "(*" + escapeSolrValue(contentSearchText) + "*) AND " + " (TableName:DMS_ATTACHMES_CONT_SEARCH OR TableName:DMS_RECORD_CS ) " ));
//			}else {
			String searchText = "";
			/*if(contentSearchText.indexOf(" ") > -1) {
				for(String text : contentSearchText.split(" ")) {
					searchText += "(SEARCH_METADATA:*" + escapeSolrValue(text) + "*) AND ";
				}
			}else {
				searchText = "(SEARCH_METADATA:*" + escapeSolrValue(contentSearchText) + "*) AND ";
			}*/
	       searchText = "(SEARCH_METADATA:*" +contentSearchText+ "*) AND ";
			System.out.println("\n\n\n\n searchText ----------------- " + searchText+"\n\n\n\n ");
			postParameters.add(new BasicNameValuePair("q", searchText + " (TableName:DMS_ATTACHMES_CONT_SEARCH OR TableName:DMS_RECORD_CS ) " ));//+ buildNodeRightFilter(nodeList) ));
//			}
			clsStaticData.tra.fatal("(SEARCH_METADATA:*" + escapeSolrValue(contentSearchText) + "*) AND " + " (TableName:DMS_ATTACHMES_CONT_SEARCH OR TableName:DMS_RECORD_CS ) "  + buildNodeRightFilter(nodeList));
		} else {
			postParameters.add(new BasicNameValuePair("q", "*" + " AND " + " (TableName:DMS_ATTACHMES_CONT_SEARCH OR TableName:DMS_RECORD_CS ) " ));//  + buildNodeRightFilter(nodeList) ));
		}

		Filter filter = new Filter();
		filter.setParams(new HashtableParams());
		String userCode = CurrentESSession.getUserCode();
		String filterText = filter.getFTFilter(userCode, indexName);

		postParameters.add(new BasicNameValuePair("wt", "json"));

		postParameters.add(new BasicNameValuePair("fl", "OBJ_DKEY"));
		postParameters.add(new BasicNameValuePair("group", "true"));
		postParameters.add(new BasicNameValuePair("group.field", "NODE_ID"));
		postParameters.add(new BasicNameValuePair("group.limit", "400"));
		postParameters.add(new BasicNameValuePair("rows", "1000"));
		if(contentSearchText!=null && !contentSearchText.isEmpty() &&  searchOCR.equalsIgnoreCase("true")){
			 String ocrText=contentSearchText.trim();
			// ocrText= "\"" + ocrText + "\"";
		//	 ocrText=ocrText.replace(" ", "*");
			// ocrText=ocrText.replace("\\", "*");
			String fq="{!join method=\"crossCollection\" from=HDSDKEY to=DKEY fromIndex=DMSOCRINDEX}OCR:*" + ocrText + "*";
			postParameters.add(new BasicNameValuePair("fq", fq));
		}
		URL url = new URL(webServiceUrl);
//		HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
		HttpURLConnection conn = (HttpURLConnection) url.openConnection();

		conn.setConnectTimeout(20000);
		conn.setDoOutput(true);
		conn.setRequestMethod("POST");
		conn.setRequestProperty("User-Agent", "Mozilla/5.0");
		conn.setRequestProperty("Content-Type", "application/json");
		System.out.println("\n\n Before Call" + conn.getConnectTimeout());
		System.out.println("\n\n Before Call" + conn.getURL());
		// System.out.println("\n\n incoming \n"+incoming);

		Enumeration<String> enumer = _params.getReqObj().getHeaderNames();
		if (enumer != null) {
			while (enumer.hasMoreElements()) {
				String headerName = enumer.nextElement();
				if (!"content-length".equals(headerName))
					conn.setRequestProperty(headerName, _params.getReqObj().getHeader(headerName));

			}
		}

		DataOutputStream wr = new DataOutputStream(conn.getOutputStream());
		BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(wr, "UTF-8"));
		writer.write(getQuery(postParameters));
		writer.flush();

		BufferedReader br = new BufferedReader(new InputStreamReader((conn.getInputStream())));
		System.out.println("\n\n After Call");
		String output;
		String reponsedata = "";
		System.out.println("Output from Server .... \n");
		while ((output = br.readLine()) != null) {
			System.out.println("WEBSERVICE Document     output " + output);

			reponsedata = reponsedata.concat(output);
		}
		conn.disconnect();
		System.out.println("reponsedata  -----------------   " + reponsedata);

		return reponsedata;

	}
     
     
     
     public String testSimpleSearch_old(clsParams _params, String contentSearchText, ArrayList<String> nodeList) throws Exception
     {
          int indexOfContextPath = _params.getReqObj().getRequestURL().indexOf(_params.getReqObj().getContextPath());
          ServiceImpl dmsService = (ServiceImpl) clsStaticData._serviceManager.getService(DMSService.DMS_SERVICE_NAME);
         
          String serverContextName = clsStaticData.getParamString("localhost_Link")+ _params.getReqObj().getContextPath();// clsStaticData.getParamString("core-contexturl"); //"http://localhost:9090"  + _params.getReqObj().getContextPath();

          String indexName = dmsService.getParamValue(ParameterNames.CONTENT_SEARCH_INDEX);//"attachIndex"
          
          String webServiceUrl = serverContextName + "/rest/collections/" + indexName + "/select";
          
          
          HttpClient httpClient = HttpClientBuilder.create().build();
          clsStaticData.tra.error(webServiceUrl);
          HttpPost httpPost = new HttpPost(webServiceUrl);
          ArrayList<NameValuePair> postParameters = new ArrayList<NameValuePair>();
          
          String dep = "";
          
          if (CurrentESSession.getAttribute("dmsUserDefaultDepartmentId")!= null && StringUtils.isNotBlank(CurrentESSession.getAttribute("dmsUserDefaultDepartmentId").toString())){              
        	  
        	  dep =   " AND DEPARTMENT_CREATED:"+CurrentESSession.getAttribute("dmsUserDefaultDepartmentId").toString();
        	  
          }
          if(!contentSearchText.equalsIgnoreCase("*"))
          {
        	  
        	  
        	 // postParameters.add(new BasicNameValuePair("q" , URLEncoder.encode("*" + contentSearchText + "*", CurrentESSession.getEncoding()) ));
        	  postParameters.add(new BasicNameValuePair("q" ,  "("+escapeSolrValue(contentSearchText) + ") AND " + " (TableName:DMS_ATTACHMES_CONT_SEARCH OR TableName:DMS_RECORD_CS ) "+dep+" " +buildNodeRightFilter(nodeList) ));
        	  clsStaticData.tra.fatal("("+escapeSolrValue(contentSearchText) + ") AND " + " (TableName:DMS_ATTACHMES_CONT_SEARCH OR TableName:DMS_RECORD_CS ) "+dep+" " + buildNodeRightFilter(nodeList));
          }
          else
          {
        	  postParameters.add(new BasicNameValuePair("q" , "*" + " AND " + " (TableName:DMS_ATTACHMES_CONT_SEARCH OR TableName:DMS_RECORD_CS ) "+dep+" "+ buildNodeRightFilter(nodeList)));  
          }
          
          Filter filter = new Filter();
          filter.setParams(new HashtableParams());
          String userCode = CurrentESSession.getUserCode();
          String filterText = filter.getFTFilter(userCode, indexName);

          postParameters.add(new BasicNameValuePair("wt" , "json"));
//          postParameters.add(new BasicNameValuePair("rows" , new Integer( Integer.MAX_VALUE).toString()));
//          postParameters.add(new BasicNameValuePair("hl" , "on"));
//          postParameters.add(new BasicNameValuePair("hl.fl" , "cs_contents,cs_docs"));
          
          postParameters.add(new BasicNameValuePair("fl" , "OBJ_DKEY"));
          postParameters.add(new BasicNameValuePair("group" , "true"));
          postParameters.add(new BasicNameValuePair("group.field" , "NODE_ID"));
          postParameters.add(new BasicNameValuePair("group.limit" , "-1"));
          
          httpPost.setEntity(new UrlEncodedFormEntity(postParameters , "UTF-8"));
          Enumeration<String> enumer = _params.getReqObj().getHeaderNames();
          if (enumer != null)
          {
               while (enumer.hasMoreElements())
               {
                    String headerName = enumer.nextElement();
                    if (!"content-length".equals(headerName))
                         httpPost.setHeader(headerName , _params.getReqObj().getHeader(headerName));
                     
               }
          }
          
          HttpResponse response = httpClient.execute(httpPost);
          HttpEntity result = response.getEntity();
          String responseStr = EntityUtils.toString(result , "UTF-8");
          return responseStr;
          
     }
     
	static public String buildNodeRightFilter( ArrayList<String> nodeList){
		
		String nodeFilter = "";
		if(nodeList.size() <= 10)
		{
			for (String nodeId: nodeList)
			{
				if(StringUtils.isEmpty(nodeFilter))
					nodeFilter = nodeId;
				else
					nodeFilter += " OR "+nodeId;
			}

			if(!StringUtils.isEmpty(nodeFilter))
				return " AND NODE_ID:("+nodeFilter+")";
			else
				return "";			
		}
		else
		{
			return "";
		}

	}     
     
     static public String escapeSolrValue(String value)
     {
    	 String ret = "";
         //String[] match = {"\\", "+", "-", "&", "|", "!", "(", ")", "{", "}", "[", "]", "^", "~", "*", "?", ":", "\"", ";", " "};
         //String[] replace = {"\\\\", "\\+", "\\-", "\\&", "\\|", "\\!", "\\(", "\\)", "\\{", "\\}", "\\[", "\\]", "\\^", "\\~", "\\*", "\\?", "\\:", "\\\"", "\\;", "\\ "};
    	 ret = ret.replaceAll("\\\\", "\\*");
    	 ret = value.replaceAll("،", "\\*");
         ret = ret.replaceAll("\\+", "\\*");
         ret = ret.replaceAll("\\-", "\\*");
         ret = ret.replaceAll("\\&", "\\*");
         ret = ret.replaceAll("\\|", "\\*");
         ret = ret.replaceAll("\\!", "\\*");
         ret = ret.replaceAll("\\(", "\\*");
         ret = ret.replaceAll("\\)", "\\*");
         ret = ret.replaceAll("\\}", "\\*");
         ret = ret.replaceAll("\\{", "\\*");
         ret = ret.replaceAll("\\[", "\\*");
         ret = ret.replaceAll("\\]", "\\*");
         ret = ret.replaceAll("\\^", "\\*");
         ret = ret.replaceAll("\\~", "\\*");
         ret = ret.replaceAll("\\*", "\\*");
         ret = ret.replaceAll("\\?", "\\*");
         ret = ret.replaceAll("\\:", "\\*");
         ret = ret.replaceAll("\"", "\\*");
         ret = ret.replaceAll(";", "\\*");
         ret = ret.replaceAll(" ", "\\* \\*");
         
         return ret;
     }
     
     public JSONObject execSavedQuery(String queryId, clsParams _params) throws Exception
     {
          
          ResultSet rs = null;
          
          String folderId = null , contentTypeId = null , includeSubFolder = null , viewId = null , viewFields = null , queryText = null;
          userCode = CurrentESSession.getUserCode();
          
          try
          {
        	  openConnection(DMSService.DBName);
        	  DBUtil dbUtil = modify.getFromDBUtilPool(DMSService.DBName);
        	  dbUtil.setAutoCommit(false);
               rs = dbUtil.execQueryPrepareStatement("DMSSAVEQUERY" ,
                         "SELECT FOLDERID,CONTENTTYPEID,INCLUDESUBFOLDERS,VIEWID,VIEWFIELDS,QUERYCAML FROM DMSSAVEQUERY WHERE DKEY='" + queryId
                                   + "'" ,
                         null , ResultSet.TYPE_SCROLL_INSENSITIVE , ResultSet.CONCUR_READ_ONLY);
               
               rs.next();
               
               folderId = rs.getString("FOLDERID");
               contentTypeId = rs.getString("CONTENTTYPEID");
               includeSubFolder = rs.getString("INCLUDESUBFOLDERS");
               viewId = rs.getString("VIEWID");
               viewFields = rs.getString("VIEWFIELDS");
               queryText = rs.getString("QUERYCAML");
               
          }
          catch (Exception e)
          {
               e.printStackTrace();
               DBUtil.closeRS(rs);
               closeConnection();
               return new JSONObject();
          }
          finally
          {
               DBUtil.closeRS(rs);
               
          }
          
          return advSearchGetData(folderId , contentTypeId , includeSubFolder , viewId , viewFields , queryText , userCode , _params);
     }
     
     public String getSuggustions(clsParams _params, String searchTerm, String suggesterIndexName, String dictionary, boolean build)
               throws ClientProtocolException, IOException
     {
          
          int indexOfContextPath = _params.getReqObj().getRequestURL().indexOf(_params.getReqObj().getContextPath());
          String serverContextName = _params.getReqObj().getRequestURL().substring(0 , indexOfContextPath) + _params.getReqObj().getContextPath();
          
          String webServiceUrl = serverContextName + "/rest/collections/" + suggesterIndexName + "/suggest";
          HttpClient httpClient = HttpClientBuilder.create().build();
          HttpPost httpPost = new HttpPost(webServiceUrl);
          ArrayList<NameValuePair> postParameters = new ArrayList<NameValuePair>();
          postParameters.add(new BasicNameValuePair("q" , escapeSolrValue(searchTerm)));
          
          postParameters.add(new BasicNameValuePair("wt" , "json"));
          postParameters.add(new BasicNameValuePair("suggest" , "true"));
          postParameters.add(new BasicNameValuePair("suggest.build" , String.valueOf(true)));// "true"
          postParameters.add(new BasicNameValuePair("suggest.dictionary" , dictionary)); // "diseInf"
          
          httpPost.setEntity(new UrlEncodedFormEntity(postParameters , "UTF-8"));
          Enumeration<String> enumer = _params.getReqObj().getHeaderNames();
          if (enumer != null)
          {
               while (enumer.hasMoreElements())
               {
                    String headerName = enumer.nextElement();
                    if (!"content-length".equals(headerName))
                         httpPost.setHeader(headerName , _params.getReqObj().getHeader(headerName));
                    
               }
          }
          
           HttpResponse response = httpClient.execute(httpPost);
          HttpEntity result = response.getEntity();
          return EntityUtils.toString(result , "UTF-8");
          
     }
     
     public List<String> getMarkedTextLists(String text, String prefixMark, String suffixMark, int prefixWordCount, int suffixWordCount)
     {
          HashSet<String> betweensSet = null;
          ArrayList<String> returnTextList = null;
          returnTextList = new ArrayList<String>();
          
          // Get All words between the Marks example: <b>ali</b> and put into a Unique Collection (Set)
          String[] betweensArray = StringUtils.substringsBetween(text.toLowerCase() , prefixMark , suffixMark);
          betweensSet = new HashSet<String>(Arrays.asList(betweensArray));
          
          String guess;
          int guessLength;
          // all Text Length
          int textLength = text.length();
          
          // Loop over all Unique betweens
          for (String between : betweensSet)
          {
               
               guess = prefixMark + between.toLowerCase() + suffixMark;
               guessLength = guess.length();
               
               StringTokenizer st;
               int LoopCount = 0;
               // find the indexes of all occurrences in text
               for (int index = text.toLowerCase().indexOf(guess); index >= 0; /*index = text.indexOf(guess , index + 1)*/)
               {
                    /*
                     * int leftIndex = 0; int rightIndex = 0;
                     */
                    if (LoopCount > 10)
                         break;
                    LoopCount++;
                    
                    String prefixString = StringUtils.EMPTY;
                    String suffixString = StringUtils.EMPTY;
                    
                    st = new StringTokenizer(text.substring(0 , index)," /.,?");
                    int intialCount = st.countTokens();
                    for (int i = 0; i < intialCount && st.hasMoreTokens(); i++)
                    {
                         if (i > (intialCount - prefixWordCount))
                         {
                              if (i == intialCount)
                                   prefixString += st.nextToken();
                              else
                                   prefixString += st.nextToken() + " ";
                         }
                         else
                         {
                              st.nextToken();
                         }
                         
                    }
                    st = new StringTokenizer(text.substring(index , textLength));
                    for (int i = 0; i < suffixWordCount && st.hasMoreTokens(); i++)
                    {
                         if (i == 0)
                              suffixString += st.nextToken();
                         else
                              suffixString += " " + st.nextToken();
                         
                    }   

                  /*  index = text.indexOf(guess , index + 1);*/
                    index = text.toLowerCase().indexOf(guess ,index + (suffixString.length()+guess.length()));
                    returnTextList.add("... "+prefixString + suffixString+" ...");
                    
                    /*
                     * if (index > prefixCount) { // if left content of hit is bigger than the window size leftIndex = index - prefixCount;
                     * 
                     * if ((index + guessLength + suffixCount) > textLength) { // the right content is less that the length rightIndex = textLength; } else { rightIndex = index + guessLength + suffixCount; }
                     * 
                     * } else { leftIndex = 0; if ((index + guessLength + suffixCount) > textLength) { // the right content is less that the length rightIndex = textLength; } else { rightIndex = index + guessLength + suffixCount; } }
                     * 
                     * returnTextList.add(text.substring(leftIndex , rightIndex));
                     */
               }
               
          }
          
          return returnTextList;
          
     }
}
