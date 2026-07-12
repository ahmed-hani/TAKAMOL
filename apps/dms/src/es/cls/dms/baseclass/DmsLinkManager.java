package es.cls.dms.baseclass;

import java.io.File;
import java.sql.Types;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;
import org.apache.commons.io.FilenameUtils;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.json.JSONArray;
import org.json.JSONObject;
import com.aspose.words.Document;
import com.google.common.base.Strings;
import com.itextpdf.text.pdf.RandomAccessFileOrArray;
import com.itextpdf.text.pdf.codec.TiffImage;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.core.db.TableDesc.RealDesc.EsDbField;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.dms.coreext.definitions.HdsTrVwExt;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.dbo.AuditTrailDbObject;
import es.cls.dms.dbo.DMSObject;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.dbo.DmsLinkDBObject;
import es.cls.dms.dbo.DmsMetaSearchDbObject;
import es.cls.dms.dbo.DmsSessionVariables;
import es.cls.dms.dbo.HdsDataListDbObject;
import es.cls.dms.dbo.utilities.DMSAuditTrailEnum;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.dms.utils.SessionFile;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.hds.hdsTools;
import es.cls.prf.prfProfileAPI;

public class DmsLinkManager
{
     
     List<String> parentList = new ArrayList<String>();

     public long saveNewLinkPrepare(String nodeId, String newLinkId, String tableName, String ContentType, String comments) throws Exception
     {
         HdsTrVwExt hdsTrVw = null;
         DmsMetaSearchDbObject metaSearch = null;
         DmsHdsRightManager dmsRightManager = null;
     	 ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
     	 DMSModifyFcts modify = null;

         try
         {
	       	  long lBegin = System.currentTimeMillis();        			  
	       	  modify = new DMSModifyFcts(arrerr);
              dmsRightManager = new DmsHdsRightManager(DMSService.DBName);
              hdsTrVw = new HdsTrVwExt(CurrentESSession.getUserCode() , DMSService.DBName);
              DmsContentTypeObject contentTypeObject = new DmsContentTypeObject(ContentType);
              Object sessionFiles = CurrentESSession.getAttribute(DmsSessionVariables.MULTI_UPLOAD_FILES);
              long objectAdded = 0;
              
              if(!"copiedFrom".equals(comments)) {
              if (sessionFiles == null){
	              if (null != contentTypeObject.getMandatoryAttachment() && contentTypeObject.getMandatoryAttachment().equalsIgnoreCase("TRUE")){
	            	  throw new DMSException(DMS_ERROR.ATTACHMENTS_MANDATORY);
	              }
              }
              }
              
              DMSObject lnkType = new DMSObject(tableName , newLinkId);
              prfProfileAPI profileApi = new prfProfileAPI(contentTypeObject.getHdsprofile());
              
              if (!"TRUE".equals(CurrentESSession.getAttribute(DmsSessionVariables.CONTAINS_PLAN)))
              {
                   objectAdded = hdsTrVw.addObjToNode(Long.valueOf(nodeId) , lnkType.getURI() , profileApi.toURI().toString() , lnkType.getID() ,
                             false, modify);
                   
                   //dmsRightManager.setObjectRightByInheretance(String.valueOf(newLinkId) , nodeId , profileApi.profile().getProfileCode());
                   
                   ArrayList<DBUtil.Field> fieldList = new ArrayList<DBUtil.Field>();
                   fieldList.add(new Field(DmsMetaSearchDbObject.TABLE.HDSLST_DKEY , new Long(objectAdded).toString()));
                   metaSearch = new ObjectsFactory<DmsMetaSearchDbObject>(DmsMetaSearchDbObject.class , DmsMetaSearchDbObject.getDMSDBName() ,
                             DmsMetaSearchDbObject.TABLE.DB_TABLE_NAME).GetObject(fieldList,null);
                   if (!(null != metaSearch && null != metaSearch.getDKEY() && !metaSearch.getDKEY().isEmpty()))
                   {
                        metaSearch = new DmsMetaSearchDbObject();
                   }
                   
                   DMSObject ctObject2 = new DMSObject(DmsStaticData.getInstance().getDmsTablesMap()
                             .get(contentTypeObject.getAttribute(DmsContentTypeObject.TABLE.TABLE_ID)).getTableName() , newLinkId);
                   metaSearch.setHDSLST_DKEY(new Long(objectAdded).toString());
                   metaSearch.setCHKOUT_METADATA(ctObject2.getFullSearchJson().toString());
                   metaSearch.setSEARCH_METADATA(ctObject2.getFullSearchString());
                   metaSearch.setCHKIN_METADATA("");
                   metaSearch.save(modify);
                   
              }
              else
              {
                   
                   ArrayList<Field> vFieldsWhereHdsOb = new ArrayList<>();
                   vFieldsWhereHdsOb.add(new Field(hdsTools.T_HDSDATALST.OBJ_TABLENAME , contentTypeObject.getHdsprofile() , Types.VARCHAR));
                   vFieldsWhereHdsOb.add(new Field(hdsTools.T_HDSDATALST.OBJ_DKEY , newLinkId , Types.VARCHAR));
                   // vFieldsWhereHdsOb.add(new Field(hdsTools.T_HDSDATALST.NODE_ID
                   // , nodeId , Types.VARCHAR));
                   System.out.println("\n\n\n"+contentTypeObject.getHdsprofile()+" -- "+newLinkId+"\n\n\n");
                   objectAdded = Long.valueOf(
                             new ObjectsFactory<HdsDataListDbObject>(HdsDataListDbObject.class , DMSService.DBName , hdsTools.T_HDSDATALST.TableName)
                                       .GetObject(vFieldsWhereHdsOb,null).getID());
              }
              
              CurrentESSession.setAttribute(DmsSessionVariables.CONTAINS_PLAN , null);
              modify.doSignJob();
              modify.commitDBUtilPool();
              

              List<SessionFile> filesData = null;
              File attachmentFile = null;
              ESDocParams docParams = null;
              Hashtable<String, String> metadata = new Hashtable<String, String>();
              String newName = "";
              boolean existsName = false;
              String isChecked = "false";
              HdsDataListDbObject hdsObj = new HdsDataListDbObject(objectAdded+"");
              String objDkey = hdsObj.getObjDkey();
              String objProfileName = hdsObj.getObjTablename();
     		  DmsContentTypeObject recordCttype = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(objProfileName);
     		  TableDesc cttypeTblDesc = DmsStaticData.getInstance().getDmsTablesMap().get(recordCttype.getTableId());
     		  DMSObject recordObject = new DMSObject(cttypeTblDesc.getTableName(), objDkey);
     		  int i = 1;
              
              
              if (sessionFiles != null)
              {
                   if (sessionFiles instanceof List<?>)
                   {
                        filesData = (List<SessionFile>) sessionFiles;
                        DmsLinkDBObject linkObj = null;
                        
                        for (SessionFile singleObjectPath : filesData)
                        {
//                             DmsContentTypeObject dmsCttObject = new DmsContentTypeObject(
//                                       clsStaticData.getParamString(ParameterNames.NODE_DEFAULT_CONTENT_TYPE , "1"));
//                             
//                             DMSObject dmsObj = new DMSObject(
//                                       DmsStaticData.getInstance().getDmsTablesMap().get(dmsCttObject.getTableId()).getTableName() , null);
//                             dmsObj.save(modify);
//                             ContentTypeAttachDbObject singleObjcet = (ContentTypeAttachDbObject) new DMSDocumentManager().uploadFile(
//                                       Long.valueOf(nodeId) , new File(singleObjectPath.getFileName()) , true , "AddToRecord" ,
//                                       clsStaticData.getParamString(ParameterNames.NODE_DEFAULT_CONTENT_TYPE , "1") , dmsObj.getID(),true,modify);
//                             
//                             linkObj = new DmsLinkDBObject();
//                             linkObj.setTableId1(DmsStaticData.getInstance().getDmsTablesMap().get(hdsTools.T_HDSDATALST.TableName).getTableKey());
//                             linkObj.setRecordId1(String.valueOf(objectAdded));
//                             linkObj.setTableId2(DmsStaticData.getInstance().getDmsTablesMap().get(hdsTools.T_HDSDATALST.TableName).getTableKey());
//                             linkObj.setRecordId2(singleObjcet.getHDS_DATALST_KEY());
//                             linkObj.setAttribute("NB_PAGES", singleObjectPath.getNbPages());
//                             
//                             linkObj.save(modify);
//                             AuditTrailDbObject.saveRecordActionsTrail(DMSAuditTrailEnum.savenewlink.toString(),
//										nodeId, AuditTrailDbObject.getProfileUri(String.valueOf(objectAdded),modify),
//										singleObjcet.getHDS_DATALST_KEY(), modify);
                        	

       					 attachmentFile = new File(singleObjectPath.getFileName());
       					 docParams = new ESDocParams(attachmentFile);

       					 
       					 if (singleObjectPath.getNbPages() > 0 ) {
            				 	 metadata.put("NB_PAGES", new Integer(singleObjectPath.getNbPages()).toString());

       					 }else {
           					 int pc = 1;
           					 //osaid
           					 String fileExt = singleObjectPath.getFileName().substring(singleObjectPath.getFileName().lastIndexOf(".")).toLowerCase();
           					
           					 if (fileExt.equals(".pdf")) {
           						
               					 PDDocument pd =  Loader.loadPDF(attachmentFile);
                					  pc =pd.getPages().getCount();
           					 }
           					 
           					 //osaid
           					 if (fileExt.equals(".doc") || fileExt.equals(".docx")) {
           						 Document doc = new Document(singleObjectPath.getFileName());
                					  pc = doc.getPageCount();
           					 }
							 
           					 if(fileExt.equals(".tiff") || fileExt.equals(".tif")){
           						pc = TiffImage.getNumberOfPages(new RandomAccessFileOrArray(attachmentFile.getAbsolutePath()));
           					 }
           					
           					 metadata.put("NB_PAGES", new Integer(pc).toString());
       					 }
       					 


       					 
       					 docParams.setMetadata(metadata);
       					 newName = attachmentFile.getName();
       					 
       					 if(isChecked != null && !"".equals(isChecked) && !"null".equals(isChecked) && "false".equals(isChecked)){
	        					 ArrayList atachments = null;
	    						 String itemIds = objectAdded+"";
//	    						 String itemIds = hdsObj.getID();
	    						 atachments = new ArrayList();
	    						 String[] items = itemIds.split(",");
	    						 DmsRecordManager dmsRecMngr = null;
	    						 for (String anitem : items) {
	    							dmsRecMngr = new DmsRecordManager();
	    							for (ESDocAPI esDoc : dmsRecMngr.getRecordDocs(hdsTools.T_HDSDATALST.TableName, anitem, null)) {
	    								atachments.add(esDoc.getLatestRevision().getDocName());
	    								if(esDoc.getLatestRevision().getDocName().equalsIgnoreCase(attachmentFile.getName()))
	    									existsName = true;
	    							}
	    						 }
	    						 
	    						 if(existsName)
	    						 {
	    							 String originalName = newName.substring(0,newName.lastIndexOf("."));
	    							 String extension = newName.substring(newName.lastIndexOf("."));
	    							 
	    							 for(int k=0; k<atachments.size(); k++)
	    							 {
//	    								 if((newName).equalsIgnoreCase(atachments.get(k).toString())){
	    								 if(atachments.contains(newName)) {
	    									 newName = originalName + "_" + (i) + extension;
	    									 i++;
	    								 }
	    							 }
	    						 }
	    						 docParams.setDocName(newName);
       				 	 }
       					 
                         String uploadedUser = CurrentESSession.getAttributeString(DmsSessionVariables.UPLOADED_USER,"");
       					 if(uploadedUser != null && !"".equals(uploadedUser) && uploadedUser.equals(CurrentESSession.getUserCode()))
       					 {
       						comments = CurrentESSession.getAttributeString(DmsSessionVariables.UPLOADED_COMMENT,"");
       					 }
       					 
       					 if(comments != null && !comments.isEmpty())
       					 {
       						docParams.setDescription(comments);
       					 }
       					 
       					 docParams.setMetadata(metadata);		
       					 ESDocAPI docAPI = recordObject.attach(docParams,modify);
       					 AuditTrailDbObject.saveRecordActionsTrail(DMSAuditTrailEnum.addtosinglelink.toString(), nodeId, AuditTrailDbObject.getProfileUri(hdsObj.getID(), modify) , docAPI.getURI(), modify);
       				 
       					// OCRThread ocrThread = new OCRThread(docAPI,hdsObj.getDkey());
     					//	 ocrThread.start(); 
       				 
                             
                        }
                   }
              }
              else
              {
                  AuditTrailDbObject.saveRecordActionsTrail(DMSAuditTrailEnum.savenewlink.toString(),
								nodeId, AuditTrailDbObject.getProfileUri(String.valueOf(objectAdded),modify),
								null, modify);            	   
              }
              
              CurrentESSession.setAttribute(DmsSessionVariables.MULTI_UPLOAD_FILES , null);
              CurrentESSession.setAttribute(DmsSessionVariables.UPLOADED_COMMENT , null);
              CurrentESSession.setAttribute(DmsSessionVariables.UPLOADED_USER , null);
              /*
               * DmsLinkDBObject linkObj = new DmsLinkDBObject();
               * 
               * 
               * linkObj.setTableId1(DmsStaticData.getInstance().getDmsTablesMap() .get("DMS_DFLT_LINK").getTableKey()); linkObj.setRecordId1(hdsObj.getObjDkey()); linkObj.setTableId2(DmsStaticData.getInstance().getDmsTablesMap() .get(hdsTools.T_HDSDATALST.TableName).getTableKey()); linkObj.setRecordId2(itemId);
               * 
               * linkObj.save();
               */
              modify.doSignJob();
              modify.commitDBUtilPool();
              long lEnd = System.currentTimeMillis();
              modify.doJobOnCommit(lEnd-lBegin);
              return objectAdded;
              
         }
         catch (DMSException e)
         {
       	  modify.rollBackDBUtilPool();
              throw e;
         }          
         catch (Exception e)
         {
       	  modify.rollBackDBUtilPool();
       	  e.printStackTrace();
              throw new DMSException(DMS_ERROR.GET_LINKS_ERROR , e);
         }
         finally
         {
        	  CurrentESSession.setAttribute(DmsSessionVariables.CONTAINS_PLAN , null);
              hdsTrVw.close();
              if(modify != null)
              {
           	   modify.close();
           	   modify.closeDBUtilPool();
              }
              
         }
         
    }
     
     public void editLinkProperties(String hdsDataLst, String nodeId, String newLinkId, String tableName, String ContentType) throws Exception
     {
     	 ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
     	 DMSModifyFcts modify = null;          
          try
          {
        	  modify = new DMSModifyFcts(arrerr);
               HdsDataListDbObject hdsObject = new HdsDataListDbObject(hdsDataLst);
               DmsMetaSearchDbObject metaSearch = null;
               
               DmsContentTypeObject contentTypeHds = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(hdsObject.getObjTablename());
               DmsContentTypeObject newContentType = new DmsContentTypeObject(ContentType);
               
               if (!contentTypeHds.getID().equals(ContentType))
               {
                    DMSObject oldObject = new DMSObject(
                              DmsStaticData.getInstance().getDmsTablesMap().get(contentTypeHds.getTableId()).getTableName() , hdsObject.getObjDkey());
                    oldObject.delete(modify);
                    hdsObject.setAttribute(hdsTools.T_HDSDATALST.OBJ_DKEY , newLinkId);
                    hdsObject.setAttribute(hdsTools.T_HDSDATALST.OBJ_TABLENAME , newContentType.getHdsprofile());
                    hdsObject.setAttribute(hdsTools.T_HDSDATALST.DATEMODIF , new SimpleDateFormat("yyyyMMdd").format(new Date()));
                    
                    hdsObject.save(modify);
					AuditTrailDbObject.saveRecordActionsTrail(DMSAuditTrailEnum.editlink.toString(), nodeId,
							AuditTrailDbObject.getProfileUri(hdsObject.getObjDbname(), newContentType.getHdsprofile(),
									newLinkId),
							null, modify);                    
                    
                    // hdsObject.setAttribute(fieldName , value);
               }
               else
               {
					AuditTrailDbObject.saveRecordActionsTrail(DMSAuditTrailEnum.editlink.toString(), nodeId,
							AuditTrailDbObject.getProfileUri(hdsObject.getObjDbname(), newContentType.getHdsprofile(),
									newLinkId),
							null, modify);  
               }
               
               ArrayList<DBUtil.Field> fieldList = new ArrayList<DBUtil.Field>();
               fieldList.add(new Field(DmsMetaSearchDbObject.TABLE.HDSLST_DKEY , new Long(hdsDataLst).toString()));
               metaSearch = new ObjectsFactory<DmsMetaSearchDbObject>(DmsMetaSearchDbObject.class , DmsMetaSearchDbObject.getDMSDBName() ,
                         DmsMetaSearchDbObject.TABLE.DB_TABLE_NAME).GetObject(fieldList,null);
               if (!(null != metaSearch && null != metaSearch.getDKEY() && !metaSearch.getDKEY().isEmpty()))
               {
                    metaSearch = new DmsMetaSearchDbObject();
               }
               
               DMSObject ctObject = new DMSObject(DmsStaticData.getInstance().getDmsTablesMap()
                         .get(newContentType.getAttribute(DmsContentTypeObject.TABLE.TABLE_ID)).getTableName() , newLinkId);
               metaSearch.setHDSLST_DKEY(hdsDataLst);
               metaSearch.setCHKOUT_METADATA(ctObject.getFullSearchJson().toString());
               metaSearch.setSEARCH_METADATA(ctObject.getFullSearchString());
               metaSearch.setCHKIN_METADATA("");
               metaSearch.save(modify);
               
               modify.commitDBUtilPool();
               
          }
          catch (DMSException dmsExp)
          {
        	  modify.rollBackDBUtilPool();
               throw dmsExp;
          }
          catch (Exception e)
          {
        	  modify.rollBackDBUtilPool();
               throw new DMSException(DMS_ERROR.GET_LINKS_ERROR , e);
          }
          finally
          {
        	  if(modify != null)
        	  {
        		  modify.close();
        		  modify.closeDBUtilPool();
        	  }
          }
          
     }
     
     public int getAttachmentsCount(String tablename, String uniqueKey) throws DMSException
     {
          try
          {
               
               ArrayList<Field> linksWhereCond = new ArrayList<DBUtil.Field>();
               linksWhereCond.add(new Field(DmsLinkDBObject.TABLE.TABLE_ID_1 ,
                         DmsStaticData.getInstance().getDmsTablesMap().get(tablename).getTableKey() , Types.VARCHAR));
               
               linksWhereCond.add(new Field(DmsLinkDBObject.TABLE.TABLE_RECORD_KEY_1 , uniqueKey , Types.VARCHAR));
               ObjectList<DmsLinkDBObject> links = new ObjectsFactory<DmsLinkDBObject>(DmsLinkDBObject.class , DMSService.DBName ,
                         DmsLinkDBObject.TABLE.TABLE_NAME).list(null , linksWhereCond,null);
               
               return links.size();
               
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.GET_LINKS_ERROR , e);
          }
          finally
          {
               
          }
     }
     
     
     public JSONArray getLinkAttachmentsForJSTree(String hdsDataListKey, boolean isFirst,String nodeParent) throws Exception
     {
    	  Map<String, Vector<String>> map = new HashMap<String, Vector<String>>();
          ConcurrentHashMap<String, DmsContentTypeObject> profilesMap = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap();
          ConcurrentHashMap<String, TableDesc> tableMap = DmsStaticData.getInstance().getDmsTablesMap();
          JSONArray allTreeNodes = new JSONArray();
          List<String> descriptionList = new ArrayList<>();
          HdsDataListDbObject hdsObj = null;
          ESDocAPI docApi = null;
          if(nodeParent!=null && !"".equals(nodeParent) && !"null".equals(nodeParent))
        	  return allTreeNodes;
          hdsObj = new HdsDataListDbObject(hdsDataListKey);
          JSONObject mainObj = new JSONObject();
          JSONObject state = new JSONObject();
          String Description="";
          mainObj.put("id" , hdsDataListKey);
          DmsContentTypeObject ctt = profilesMap.get(hdsObj.getObjTablename());
          TableDesc tableDesc = tableMap.get(ctt.getTableId());
          DMSObject ctObject = null;
          String descriptionId = "";
          String pathOriginalDownload = "";
          
          JSONObject properties = new JSONObject();
          String text = "";
          if (ctt.getType().contentEquals(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD))
          {
               ctObject = new DMSObject(tableDesc.getTableName() , hdsObj.getObjDkey());
               mainObj.put("type" , DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD);
               mainObj.put("icon" , "CabinetRecordFolder");
               
               text = (String) ctObject.getAttribute(getLabelField(tableDesc));
               if (isFirst)
                    text = clsStaticData.transKeyWord("AllRecordsAndAttachments" , CurrentESSession.getUserCode());
               if (!text.isEmpty())
                    mainObj.put("text" , text);
               else
                    mainObj.put("text" , ctObject.getAttribute(tableDesc.getUKField()));
               properties.put("TableName" , tableDesc.getTableName());
               properties.put("choosenContent" , tableDesc.getTableKey());
               properties.put("DocumentTitleLabel" , hdsObj.getName());
               properties.put("icon" , "link");
               properties.put("DocumentInfosLabel" , "DocumentInfosLabel");
               properties.put("CreatedBy" , hdsObj.getUsercreat());
               properties.put("CreatedOn" , hdsObj.getDatecreat());
               properties.put("CheckedOutLabel" , "");
               properties.put("NODEID" , hdsObj.getNodeId());
               properties.put("Code" , ctObject.getID());
               properties.put("hdsListRecord" , hdsDataListKey);
               properties.put("AttachmentKey" , "");
               mainObj.put("propertiesData" , properties);
          }
          else if (ctt.getType().contentEquals(DmsContentTypeManager.CONTENT_OBJECT_TYPE.DOCUMENT))
          {
               ctObject = new DMSObject(tableDesc.getTableName() , hdsObj.getObjDkey());
               docApi = ctObject.getAttachedFiles()[0]; 
               mainObj.put("attchUri" , docApi.getURI());
               mainObj.put("type" , DmsContentTypeManager.CONTENT_OBJECT_TYPE.DOCUMENT);
               
               if(docApi.getDescription() != null && !docApi.getDescription().isEmpty())
               {
            	   String label = "";
            	   if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar"))
            	   {
//            		   label = "<span>" + hdsObj.getName() + "-" + "<b style='color:#158989;'>"+clsStaticData.transKeyWord(docApi.getDescription(), CurrentESSession.getPreferedUserLanguage())+"</b></span>";
            		   label = "<span>" +  "<b style='color:#158989;'>"+clsStaticData.transKeyWord(Description, CurrentESSession.getPreferedUserLanguage())+"</b>" + "-" + hdsObj.getName()+"</span>";
            	   }
            	   else
            	   {
            		   label = "<span>" +  "<b style='color:#158989;'>"+clsStaticData.transKeyWord(Description, CurrentESSession.getPreferedUserLanguage())+"</b>" + "-" + hdsObj.getName()+"</span>";
            	   }
            	
            	   mainObj.put("text" , label);
               }
               else
               {
            	   mainObj.put("text" , hdsObj.getName());
               }
//               mainObj.put("text" , docApi.getDocName());
               //mainObj.put("icon" , FilenameUtils.getExtension(attach.getAttachedFiles()[0].getDocName()));
               mainObj.put("icon" , "AisManager?Action=ViewThumbnail&Location="+docApi.getURI());
               
               properties.put("TableName" , tableDesc.getDBTable());
               properties.put("choosenContent" , tableDesc.getTableKey());
               properties.put("DocumentTitleLabel" , hdsObj.getName());
               properties.put("icon" , FilenameUtils.getExtension(docApi.getDocName()));
               properties.put("DocumentInfosLabel" , "DocumentInfosLabel");
               properties.put("CreatedBy" , hdsObj.getUsercreat());
               properties.put("CreatedOn" , hdsObj.getDatecreat());
               properties.put("CheckedOutLabel" , docApi.getLatestRevision().getLockUser());
               properties.put("NODEID" , hdsObj.getNodeId());
               properties.put("Code" , ctObject.getID());
               properties.put("hdsListRecord" , hdsDataListKey);
               properties.put("AttachmentKey" , docApi.getId());
               mainObj.put("propertiesData" , properties);
          }
          
          state.put("selected" , true);
          state.put("disabled" , false);
          state.put("opened" , true);
          mainObj.put("state" , state);
          
          JSONArray childerns = new JSONArray(); // attachments with categories
          JSONArray childernsWithoutCat = new JSONArray();// attachments without categories to be added after categories
          String updatedName = "";
          String extension = "";
          String alignExt = "";
          for (ESDocAPI docApi1 : ctObject.getAttachedFiles())
          {
	       	   JSONArray childernsDesc = new JSONArray();
	           boolean useChildFolderDescription = false;
	           String existedChildFolderDescription = "";
           
               JSONObject child = new JSONObject();
               JSONObject childFolderDescription = new JSONObject();
               JSONObject childState = new JSONObject();
               properties = new JSONObject();
               
               child.put("id" , docApi1.getId());
               
               if(docApi1.getDescription() != null && !docApi1.getDescription().isEmpty())
               {
            	   useChildFolderDescription = true;
	       		   map = new HashMap<String, Vector<String>>();
	       		   String attachTypeQuery = "select DKEY, TYPE_EN, TYPE_AR from  DMS_ATTACHMENT_TYPE where dkey= " + docApi1.getDescription();
				   map = SqlTool.selectToMapOfVectors("DMS", attachTypeQuery, map);
				   descriptionId = "";
				   for(Entry<String , Vector<String> > object : map.entrySet())
				   {
					   if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar"))
		               {
						   Description= object.getValue().get(2);
		               }
					   else{
						   Description= object.getValue().get(1);
					   }
	      			   descriptionId= object.getValue().get(0);
				   }
	       		    
	           	   if(descriptionList.contains(Description)){
	           	    	existedChildFolderDescription = descriptionId;
	               }else{
	               		descriptionList.add(Description);
	               		childFolderDescription.put("text" , Description);
	               		childFolderDescription.put("icon" , "ClosedMainRecordFolder");
	               		childFolderDescription.put("id" , docApi1.getDescription());
	               }	
	       	    }
               	else{
	       		   useChildFolderDescription = false;
	       	    }
               
               child.put("attchUri" , docApi1.getURI());
               //sh download original link prepare
               String dPortalSchema = "";
               String concatPath = "";
               DBUtil dbUtilSys = new DBUtil();
               boolean isSqlServer = dbUtilSys.getJDBCDriverInfo().isSqlServer();
               if(isSqlServer){
            	   dPortalSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "")+".";
            	   concatPath = " CONCAT('getdocs:///DocMapCSDOCS.dPortal/', DKEY) ";
               }
               else{
            	   dPortalSchema = dbUtilSys.getDBShema();
            	   concatPath = " 'getdocs:///DocMapCSDOCS.dPortal/' || DKEY ";
               }
               DBUtil.close(dbUtilSys);
               
               pathOriginalDownload = SqlTool.selectOneString("dPortal", "select " + concatPath
               		+ " from "+dPortalSchema+".CSDOCS where TABLENAME = '"+ docApi1.getRecord().getMainDBTable() 
               		+ "' and RECORDKEY = " + docApi1.getRecord().getMainRecordKey() 
               		+ " and VERSION_MAJ = " + docApi1.getLatestRevision().getVersion().getVersionMAJ() + " and VERSION_MIN = 0"
               		+ " and DKEY  = (select first_version from CSDOCS where dkey = "+docApi1.getId()+")");
               
               if(!Strings.isNullOrEmpty(pathOriginalDownload)){
            	   child.put("originUri" , pathOriginalDownload);
               }else{
            	   child.put("originUri" , docApi1.getURI());
               }
               
               child.put("type" , DmsContentTypeManager.CONTENT_OBJECT_TYPE.DOCUMENT);
               updatedName = docApi1.getDocName();
               extension = updatedName.substring(updatedName.lastIndexOf(".")+1);
               alignExt="left:9px;";
               if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar"))
            	   alignExt="right:13px;";
            	   
//               extension = "";
               child.put("text" , MessageFormat.format("<img title=''{0}'' style=''cursor:pointer;width:80px;'' src=''apps/dms/scripts/css/images/FileExt.png''/>"
               		+ "<div class='extensionNameThum' style='width:100px;position:absolute;color:white;top:43px;"+alignExt+"font-weight:bold;text-align:center;'>"+extension.toUpperCase()+"</div>"
       				+ "<span style=''position: absolute;margin-top: 30%;font-weight: bold;''>{0}</span>", updatedName) );
//               child.put("text" , MessageFormat.format("<img title=''{0}'' style=''cursor:pointer;'' src=''{1}''/> <span style=''position: absolute;margin-top: 30%;font-weight: bold;''>{2}</span>", docApi1.getDocName(),"AisManager?Action=ViewThumbnail&Location="+docApi1.getURI(), docApi1.getDocName()) );
               child.put("icon" , "/");
               child.put("li_attr", new JSONObject().put("style", "min-height:76px;line-height:76px;"));
               
               properties.put("icon" , FilenameUtils.getExtension(docApi1.getDocName()));
               properties.put("CreatedBy" , docApi1.getLatestRevision().getUser());
               properties.put("CreatedOn" , docApi1.getLatestRevision().getCreationDate());
               properties.put("DocumentInfosLabel" , "DocumentInfosLabel");
               properties.put("CheckedOutLabel" , docApi1.getLatestRevision().getLockUser());
               properties.put("NODEID" , hdsObj.getNodeId());
               properties.put("Code" , docApi1.getId());
               properties.put("TableName" , tableDesc.getTableName());
               properties.put("DBName" , tableDesc.getDBName());
               properties.put("DocsDBName" , tableDesc.getDocsDBName());
               childState.put("selected" , true);
               childState.put("disabled" , false);
               childState.put("opened" , true);
               
               child.put("propertiesData" , properties);
               child.put("state" , childState);
               
               child.put("children" , true);
               
//               currentUser=CurrentESSession.getUserCode();
//               creater= hdsObj.getUsercreat();
//          	   if(/*permission.equals("false") && */!creater.equals(currentUser))
//          	   {
//          		   child = new JSONObject()  ;
//          	   }
               if(useChildFolderDescription && existedChildFolderDescription.equals("")){
	          	   childernsDesc.put(child);
	          	   childFolderDescription.put("children" , childernsDesc);
	          	   childerns.put(childFolderDescription);
               }
             
               if(useChildFolderDescription && !existedChildFolderDescription.equals("")){
	          	    for (int js = 0 ; js < childerns.length(); js++) {
	          	        if(childerns.getJSONObject(js).getString("id").equals(existedChildFolderDescription)){
	          	        	childerns.getJSONObject(js).getJSONArray("children").put(child);
	          	        }
	          	    }
               }
             
               if(!useChildFolderDescription){
//            	   childerns.put(child);
            	   childernsWithoutCat.put(child);
               }
           }//for
          // sh : add the attachment without categories after the one with categories
          for (int i = 0; i < childernsWithoutCat.length(); i++) {
        	  childerns.put(childernsWithoutCat.get(i));
          }
          mainObj.put("children" , childerns);
    	  return allTreeNodes.put(mainObj);
     }
     
     public String getLabelField(TableDesc tableDesc)
     {
          List<EsDbField> minFields = tableDesc.getMinFields();
          String defaultField = tableDesc.getUKField();
          for (EsDbField dbField : minFields)
          {
               String fieldControl = tableDesc.getFieldProp(dbField.getName() , "control");
               if (!dbField.getName().equals(tableDesc.getUKField()))
               {
                    defaultField = dbField.getName();
               }
               if (fieldControl.contains("dms:labelField;"))
               {
                    return dbField.getName();
               }
          }
          
          return defaultField;
          
     }
     
}
