package es.cls.dms.baseclass;

import java.io.File;
import java.sql.Types;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang.StringUtils;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.json.JSONArray;
import org.json.JSONObject;
import com.itextpdf.text.pdf.RandomAccessFileOrArray;
import com.itextpdf.text.pdf.codec.TiffImage;
import com.aspose.words.Document;
import com.google.common.base.Strings;
import com.sun.star.lang.IllegalArgumentException;

import es.cls.DMSGetData;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.MiscTool;
import es.cls.core.tools.SqlTool;
import es.cls.dms.baseclass.DmsContentTypeManager.CONTENT_OBJECT_TYPE;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.coreext.definitions.ViewList;
import es.cls.dms.dbo.AuditTrailDbObject;
import es.cls.dms.dbo.DMSObject;
import es.cls.dms.dbo.DmsAttachmentDBObject;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.dbo.DmsNodeContentTypeViewObject;
import es.cls.dms.dbo.DmsRuleDBObject;
import es.cls.dms.dbo.DmsSessionVariables;
import es.cls.dms.dbo.HdsDataListDbObject;
import es.cls.dms.dbo.utilities.DMSAuditTrailEnum;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.dms.utils.SessionFile;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.hds.hdsNode;
import es.cls.hds.hdsTools;
import es.cls.hds.prf.prfProfileHDSAPI;
import es.cls.prf.prfProfileAPI;
import es.srv.core.ESServlet;

public class DMSDocumentManager extends DMSBaseClass
{
     
     public static int     count     = 0;
     public static int     position  = 0;
     public static boolean flag      = false;
     public static int     fileCount = 0;
     
     public DMSDocumentManager()
     {
     }
     
     public Map<String, String> buildAttachmentMap(List<String> recordKeyList, String tableName, String dbName) throws Exception
     {
    	 Map<String, String> attachmentMap = new HashMap<String, String>();
    	 try
    	 {
        	 
        	 
        	 TableDesc tableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(tableName);
        	 
        	 String docsDbName = tableDesc.getDocsDBName();
        	 String attachmentNbQuery = "SELECT RECORDKEY, COUNT(1) FROM CSDOCS WHERE (TABLENAME = ''{0}'' OR TABLENAME = ''{1}'') AND CURRENT_VERSION = ''true'' AND DBNAME = ''{2}'' AND RECORDKEY IN ({3}) GROUP BY RECORDKEY";
        	 
        	 String filledAttachmentNbQuery = MessageFormat.format(attachmentNbQuery, tableDesc.getDBTable(), tableDesc.getTableName(), dbName, MiscTool.collectionToString(recordKeyList, ","));

        	 attachmentMap = SqlTool.selectFirstAndSecondColumnToMap(docsDbName, filledAttachmentNbQuery);
    	 }
    	 
    	 catch (Exception e) {
			// TODO: handle exception
		}
    	 
    	 return attachmentMap;
     }
     
     public String prepareAttachOn(String userCode,long nodeId, String hdsDataLst, clsParams params, String isChecked, String comments, Long nbPages) throws Exception
     {
          try
          {
               /*
                * DBObject obj = null; obj = uploadFile(nodeId , params , isChecked);
                */
        	  List<SessionFile> filesData = null;
               
               Object sessionFiles = CurrentESSession.getAttribute(DmsSessionVariables.MULTI_UPLOAD_FILES);
               if (sessionFiles != null)
               {
                    if (sessionFiles instanceof List<?>)
                    {
                         filesData = (List<SessionFile>) sessionFiles;
                         SessionFile tmp = new SessionFile(ESServlet.getUploadedFilePath(params , ""), nbPages.intValue());
                         filesData.add(tmp);
                         
                         CurrentESSession.setAttribute(DmsSessionVariables.MULTI_UPLOAD_FILES , filesData);
                         CurrentESSession.setAttribute(DmsSessionVariables.UPLOADED_COMMENT , comments);
                         CurrentESSession.setAttribute(DmsSessionVariables.UPLOADED_USER , userCode);
                    }
                    else
                    {
                         throw new DMSException(DMS_ERROR.MULTI_UPLOAD_ERROR , "SESSION_DATA_FAIL");
                    }
               }
               else
               {
            	   filesData = new ArrayList<SessionFile>();
                   SessionFile tmp = new SessionFile(ESServlet.getUploadedFilePath(params , ""), nbPages.intValue());
                   filesData.add(tmp);
                    CurrentESSession.setAttribute(DmsSessionVariables.MULTI_UPLOAD_FILES , filesData);
               }
               
               if (!hdsDataLst.isEmpty())
               
               {
                    
                    HdsDataListDbObject hdsObj = new HdsDataListDbObject(hdsDataLst);                    
                    attachMultipleFiles(hdsObj, new Long( nodeId).toString(), comments, null,isChecked);
               }
               return "resources_FileAddedSuccessfully";
          }
          
          catch (Exception e)
          {
               clsStaticData.tra.error("error in DMSDocumentManager attachMultiple: " + e.getMessage() , e);
               return "No Permission to create new version";
          }
          
     }
     public String prepareAttachOn(long nodeId, String hdsDataLst, clsParams params, String isChecked, String comments, Long nbPages, String attachUri) throws Exception{
          try{
        	  List<SessionFile> filesData = null;
        	  Object sessionFiles = CurrentESSession.getAttribute(DmsSessionVariables.MULTI_UPLOAD_FILES);
        	  if (sessionFiles != null){
        		  if (sessionFiles instanceof List<?>){
        			  filesData = (List<SessionFile>) sessionFiles;
        			  SessionFile tmp = new SessionFile(ESServlet.getUploadedFilePath(params , ""), nbPages.intValue());
        			  filesData.add(tmp);
        			  CurrentESSession.setAttribute(DmsSessionVariables.MULTI_UPLOAD_FILES , filesData);
                      CurrentESSession.setAttribute(DmsSessionVariables.UPLOADED_COMMENT , comments);
                      CurrentESSession.setAttribute(DmsSessionVariables.UPLOADED_USER , CurrentESSession.getUserCode());
        		  }else{
        			  throw new DMSException(DMS_ERROR.MULTI_UPLOAD_ERROR , "SESSION_DATA_FAIL");
        		  }
        	  }else{
        		  filesData = new ArrayList<SessionFile>();
        		  SessionFile tmp = new SessionFile(ESServlet.getUploadedFilePath(params , ""), nbPages.intValue());
        		  filesData.add(tmp);
        		  CurrentESSession.setAttribute(DmsSessionVariables.MULTI_UPLOAD_FILES , filesData);
        	  }
        	  if (!hdsDataLst.isEmpty()){
                    HdsDataListDbObject hdsObj = new HdsDataListDbObject(hdsDataLst);                    
                    attachMultipleFiles(hdsObj, new Long( nodeId).toString(), comments, null,isChecked, attachUri);
               }
               return "resources_FileAddedSuccessfully";
          }catch (Exception e){
               clsStaticData.tra.error("error in DMSDocumentManager attachMultiple: " + e.getMessage() , e);
               return "No Permission to create new version";
          }
     }
     
     public void attachMultipleFiles(HdsDataListDbObject hdsObj, String nodeId, String comments, DMSModifyFcts modify,String isChecked)
     {
    	 try
    	 {
    		 List<SessionFile> filesData = null;
    		 File attachmentFile = null;
    		 Object sessionFiles = CurrentESSession.getAttribute(DmsSessionVariables.MULTI_UPLOAD_FILES);
    		 int i = 1;
    		 String newName = "";
    		 boolean existsName = false;
    		 //Get the record
    		 String objProfileName = hdsObj.getObjTablename();
    		 String objDkey = hdsObj.getObjDkey();
    		 DmsContentTypeObject recordCttype = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(objProfileName);
    		 TableDesc cttypeTblDesc = DmsStaticData.getInstance().getDmsTablesMap().get(recordCttype.getTableId());
    		 Hashtable<String, String> metadata = new Hashtable<String, String>();
    		 
    		 DMSObject recordObject = new DMSObject(cttypeTblDesc.getTableName(), objDkey);
    		 ESDocParams docParams = null;
    		 if(null != recordObject && recordObject.exists())
    		 {
        		 if (sessionFiles != null)
        		 {
        			 if (sessionFiles instanceof List<?>)
                     {
        				 filesData = (List<SessionFile>) sessionFiles;
        				 for (SessionFile singleObjectPath : filesData)
        				 {
        					 attachmentFile = new File(singleObjectPath.getFileName());
        					 docParams = new ESDocParams(attachmentFile);

        					 
        					 if (singleObjectPath.getNbPages() > 0 ) {
             				 	 metadata.put("NB_PAGES", new Integer(singleObjectPath.getNbPages()).toString());

        					 }else {
            					 int pc = 1;
            					 //osaid
            					 String fileExt = singleObjectPath.getFileName().substring(singleObjectPath.getFileName().lastIndexOf(".")).toLowerCase();
            					
            					 if (fileExt.equals(".pdf")) {
            						 PDDocument pd = Loader.loadPDF(attachmentFile);
            							pc = pd.getPages().getCount();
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
	    						 String itemIds = hdsObj.getID();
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
        					 if(comments != null && !comments.isEmpty())
        					 {
        						docParams.setDescription(comments);
        					 }
        					 
        					 docParams.setMetadata(metadata);		
        					 ESDocAPI docAPI = recordObject.attachWithoutModify(docParams);
        					 AuditTrailDbObject.saveRecordActionsTrail(DMSAuditTrailEnum.addtosinglelink.toString(), nodeId, AuditTrailDbObject.getProfileUri(hdsObj.getID(), modify) , docAPI.getURI(), modify);
        				 
        				//	 OCRThread ocrThread = new OCRThread(docAPI,hdsObj.getDkey());
      					//	 ocrThread.start(); 
        				 }
                     }
            		 else
            		 {
            			throw new IllegalArgumentException("Wrong format");
            		 }        			 
        			 
        		 }
        		 else
        		 {
        			throw new IllegalArgumentException("no Attachments found");
        		 }
    		 }
    		 else
    		 {
    			 throw new IllegalArgumentException("record not Found");
    		 }
    	 }
    	 catch (Exception e) {
    		 e.printStackTrace();
			clsStaticData.tra.fatal(e.getMessage(),e);
		}
    	finally {
    		CurrentESSession.setAttribute(DmsSessionVariables.MULTI_UPLOAD_FILES,null);
		}
     }
     public void attachMultipleFiles(HdsDataListDbObject hdsObj, String nodeId, String comments, DMSModifyFcts modify,String isChecked, String attachUri){
    	 try{
    		 List<SessionFile> filesData = null;
    		 File attachmentFile = null;
    		 Object sessionFiles = CurrentESSession.getAttribute(DmsSessionVariables.MULTI_UPLOAD_FILES);
    		 int i = 1;
    		 String newName = "";
    		 boolean existsName = false;
    		 ESDocAPI docAPI = null;
    		 //Get the record
    		 String objProfileName = hdsObj.getObjTablename();
    		 String objDkey = hdsObj.getObjDkey();
    		 DmsContentTypeObject recordCttype = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(objProfileName);
    		 TableDesc cttypeTblDesc = DmsStaticData.getInstance().getDmsTablesMap().get(recordCttype.getTableId());
    		 Hashtable<String, String> metadata = new Hashtable<String, String>();
    		 
    		 DMSObject recordObject = new DMSObject(cttypeTblDesc.getTableName(), objDkey);
    		 ESDocParams docParams = null;
    		 if(null != recordObject && recordObject.exists()){
        		 if (sessionFiles != null){
        			 if (sessionFiles instanceof List<?>){
        				 filesData = (List<SessionFile>) sessionFiles;
        				 for (SessionFile singleObjectPath : filesData){
        					 attachmentFile = new File(singleObjectPath.getFileName());
        					 if(Strings.isNullOrEmpty(attachUri)) {
            					 docParams = new ESDocParams(attachmentFile);
        					 }else {
        						 docAPI = new ESDocAPI(attachUri);
//        						 docParams.setDescription(docAPI.getDescription());
        					 }
        					 docParams = new ESDocParams(attachmentFile);
        					 if(docAPI != null) {
        						 docParams.setDescription(docAPI.getDescription());
        					 }
        					 if (singleObjectPath.getNbPages() > 0 ) {
             				 	 metadata.put("NB_PAGES", new Integer(singleObjectPath.getNbPages()).toString());
        					 }else {
            					 int pc = 1;
            					 //osaid
            					 String fileExt = singleObjectPath.getFileName().substring(singleObjectPath.getFileName().lastIndexOf(".")).toLowerCase();
            					 if (fileExt.equals(".pdf")) {
            						 PDDocument pd = Loader.loadPDF(attachmentFile);
            							pc = pd.getPages().getCount();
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
	    						 String itemIds = hdsObj.getID();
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
	    						 if(existsName){
	    							 String originalName = newName.substring(0,newName.lastIndexOf("."));
	    							 String extension = newName.substring(newName.lastIndexOf("."));
	    							 for(int k=0; k<atachments.size(); k++){
//	    								 if((newName).equalsIgnoreCase(atachments.get(k).toString())){
	    								 if(atachments.contains(newName)) {
	    									 newName = originalName + "_" + (i) + extension;
	    									 i++;
	    								 }
	    							 }
	    						 }
        				 	 }
        					 docParams.setDocName(newName);
        					 if(comments != null && !comments.isEmpty()){
        						docParams.setDescription(comments);
        					 }
        					 docParams.setMetadata(metadata);	
//        					 ESDocAPI docAPI = recordObject.attach(docParams,modify);
        					 if(docAPI == null) {
            					 docAPI = recordObject.attach(docParams,modify);
        					 }else {
            					 docAPI.lock();
            					 docAPI.addRevision(docParams);
        					 }
        					 AuditTrailDbObject.saveRecordActionsTrail(DMSAuditTrailEnum.addtosinglelink.toString(), nodeId, AuditTrailDbObject.getProfileUri(hdsObj.getID(), modify) , docAPI.getURI(), modify);
        				//	 OCRThread ocrThread = new OCRThread(docAPI,hdsObj.getDkey());
      					//	 ocrThread.start(); 
        				 }
                     }
            		 else
            		 {
            			throw new IllegalArgumentException("Wrong format");
            		 }        			 
        			 
        		 }
        		 else
        		 {
        			throw new IllegalArgumentException("no Attachments found");
        		 }
    		 }
    		 else
    		 {
    			 throw new IllegalArgumentException("record not Found");
    		 }
    	 }
    	 catch (Exception e) {
    		 e.printStackTrace();
			clsStaticData.tra.fatal(e.getMessage(),e);
		}
    	finally {
    		CurrentESSession.setAttribute(DmsSessionVariables.MULTI_UPLOAD_FILES,null);
		}
     }
     
     public JSONObject attachMultiple(long nodeId, String _userCode, String file, clsParams params, String isChecked, String defaultContentTypeId, boolean isAttahcment)
               throws Exception
     {
          JSONObject jsonObject = new JSONObject();
          try
          {
               
               uploadFile(nodeId , params , isChecked, isAttahcment);
               jsonObject.put("uploadMessage" , "resources_FileAddedSuccessfully");
               jsonObject.put("uploadStatus" , "1");
               return jsonObject;
          }
          catch (DMSException dmsExp)
          {
               if (dmsExp.getEnumError() == DMS_ERROR.FILE_EXIST)
               {
                    jsonObject.put("uploadMessage" ,
                              clsStaticData.transKeyWord(dmsExp.getEnumError().getMessage() , CurrentESSession.getPreferedUserLanguage()));
                    jsonObject.put("uploadStatus" , "0");
                    return jsonObject;
               }
               
               throw dmsExp;
          }
          catch (Exception e)
          {
               clsStaticData.tra.error("error in DMSDocumentManager attachMultiple: " + e.getMessage() , e);
               jsonObject.put("uploadMessage" , e.getMessage());
               jsonObject.put("uploadStatus" , "0");
               return jsonObject;
          }
          
     }
     
     public void attachMultipleSim(long nodeId, String userCode2, String path, Enumeration<String> files) throws Exception
     {
          openConnection(DMSService.DBName);
          String tableName = getDefaultContentType(nodeId);
          userCode = userCode2;
          
          while (files.hasMoreElements())
          {
               DBObject dbO = new DBObject(DMSService.DBName , tableName , null , false, null);
               
               dbO.save();
               
               String file = files.nextElement();
               File f = new File(path + file);
               ESDocParams esParams = new ESDocParams(f);
               try
               {
                    ESDocAPI esDoc = new ESDocAPI(dbO.attach(esParams));
                    esDoc.lock();
                    
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error("error in DMSDocumentManager attachMultipleSim: " + e.getMessage() , e);
               }
          }
          closeConnection();
     }
     
     /**
     * get default content type of node 
     * @param nodeId
     * @return
     * @throws Exception
     */
    public String getDefaultContentType(long nodeId) throws Exception
     {    
          hdsNode node = null;
          String strTable = "";
          try
          {
              openConnection(DMSService.DBName);
              DBUtil dbUtil = modify.getFromDBUtilPool(DMSService.DBName);
              dbUtil.setAutoCommit(false);
               node = new hdsNode(nodeId , "" , userCode , "");
               
               strTable = DMSFolderObjects.getNodePRFTblName(Long.valueOf(node.SystAttr().DfltAssocType()) , dbUtil);
          }
          catch (Exception e)
          {
               clsStaticData.tra.error("error in DMSDocumentManager getDefaultContentType: " + e.getMessage() , e);
          }
          finally
          {
               if (node != null)
                    node.close();
               closeConnection();
          }
                    
          return strTable;
     }
     
     /**
     * Upload file under a folder without docname
     * @param nodeId
     * @param attachment
     * @param override_CreateNewVersion
     * @param Comments
     * @param contentTypeId
     * @param contentTypeDkey
     * @return
     * @throws DMSException
     */
    public DBObject uploadFile(long nodeId, File attachment, boolean override_CreateNewVersion, String Comments, String contentTypeId,
               String contentTypeDkey, boolean isAttachment, DMSModifyFcts modify) throws DMSException
     {
          return uploadFile(nodeId , attachment , override_CreateNewVersion , Comments , contentTypeId , contentTypeDkey , null,isAttachment, modify);
          
     }
     
     /**
     * Upload file under a folder without docname 
     * @param nodeId
     * @param attachment
     * @param override_CreateNewVersion
     * @param Comments
     * @param contentTypeId
     * @param contentTypeDkey
     * @param DocName
     * @return
     * @throws DMSException
     */
    public DBObject uploadFile(long nodeId, File attachment, boolean override_CreateNewVersion, String Comments, String contentTypeId,
               String contentTypeDkey, String DocName, boolean isAttachment, DMSModifyFcts modify) throws DMSException
     {
          try
          {
               
               
               DmsContentTypeObject contentTypeObject = new DmsContentTypeObject(contentTypeId);
               
               prfProfileAPI profileApi = new prfProfileAPI(contentTypeObject.getHdsprofile());
               TableDesc ct_table = DmsStaticData.getInstance().getDmsTablesMap().get(contentTypeObject.getTableId());
               
               //DMSObject ctObject = new DMSObject(ct_table.getTableName() , contentTypeDkey);
               ObjectsFactory<DBObject> cttobjectFac = new ObjectsFactory<DBObject>(DBObject.class, ct_table.getDBName(), ct_table.getTableName());
               ArrayList<DBUtil.Field> fieldList = new ArrayList<DBUtil.Field>();
               fieldList.add(new DBUtil.Field(ct_table.getUKField(), contentTypeDkey, Types.VARCHAR));
               DBObject ctObject = cttobjectFac.GetObject(fieldList, modify);
               //return docMngr.createObjectWithAttachment(DMSService.DBName , nodeId , profileApi , attachment , DocName , ct_table  ,
               //          Comments , override_CreateNewVersion , null , ctObject, false, isAttachment, modify, contentTypeDkey);
               return ctObject;
               
          }
          catch (DMSException dmsException)
          {
               throw dmsException;
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.ERROR , e);
          }
          
     }
    
    /**
    * Upload file under a folder without docname 
    * @param nodeId
    * @param attachment
    * @param override_CreateNewVersion
    * @param Comments
    * @param contentTypeId
    * @param contentTypeDkey
    * @param DocName
    * @return
    * @throws DMSException
    */
   public DBObject newUploadFile(long nodeId, File attachment, boolean override_CreateNewVersion, String Comments, String contentTypeId,
              String contentTypeDkey, String DocName, boolean isAttachment, DMSModifyFcts modify) throws DMSException
    {
         try
         {
              
              
              DmsContentTypeObject contentTypeObject = new DmsContentTypeObject(contentTypeId);
              
              prfProfileAPI profileApi = new prfProfileAPI(contentTypeObject.getHdsprofile());
              TableDesc ct_table = DmsStaticData.getInstance().getDmsTablesMap().get(contentTypeObject.getTableId());
              
              //DMSObject ctObject = new DMSObject(ct_table.getTableName() , contentTypeDkey);
              ObjectsFactory<DBObject> cttobjectFac = new ObjectsFactory<DBObject>(DBObject.class, ct_table.getDBName(), ct_table.getTableName());
              ArrayList<DBUtil.Field> fieldList = new ArrayList<DBUtil.Field>();
              fieldList.add(new DBUtil.Field(ct_table.getUKField(), contentTypeDkey, Types.VARCHAR));
              DBObject ctObject = cttobjectFac.GetObject(fieldList, modify);
              //return docMngr.createObjectWithAttachment(DMSService.DBName , nodeId , profileApi , attachment , DocName , ct_table  ,
              //          Comments , override_CreateNewVersion , null , ctObject, false, isAttachment, modify, contentTypeDkey);
              return ctObject;
              
         }
         catch (DMSException dmsException)
         {
              throw dmsException;
         }
         catch (Exception e)
         {
              throw new DMSException(DMS_ERROR.ERROR , e);
         }
         
    }    
     
     /**
     * Upload a file under a folder with filing plan 
     * @param nodeId
     * @param attachment
     * @param override_CreateNewVersion
     * @param Comments
     * @param contentTypeId
     * @param contentTypeDkey
     * @param plan
     * @return
     * @throws DMSException
     */
    public DBObject uploadFilePlan(long nodeId, File attachment, boolean override_CreateNewVersion, String Comments, String contentTypeId,
               String contentTypeDkey, boolean plan, boolean isAttachment) throws DMSException
     {
          DmsDocumentManagerExt docMngr = null;
          DmsRuleManager ruleManager = null;
          try
          {
               
               docMngr = new DmsDocumentManagerExt();
               ruleManager = new DmsRuleManager();
               TableDesc at_table = new TableDesc(DMSService.DBName , DmsAttachmentDBObject.TABLE.DB_TABLE_NAME);
               
               DmsContentTypeObject contentTypeObject = new DmsContentTypeObject(contentTypeId);
               
               prfProfileAPI profileApi = new prfProfileAPI(contentTypeObject.getHdsprofile());
               TableDesc ct_table = DmsStaticData.getInstance().getDmsTablesMap().get(contentTypeObject.getTableId());
               
               // Checking if new object contains necessary fields for filing plan save
               
               prfProfileHDSAPI hdsProfileApi = new prfProfileHDSAPI("hds" , contentTypeObject.getHdsprofile());
               
               ObjectList<DmsRuleDBObject> rules = ruleManager.getRulesOfDataType(hdsProfileApi.profileService().getId());
               
               if(rules.size() == 0)
               {
                    throw new DMSException(DMS_ERROR.NO_PLAN_FOR_CT);
               }
                    
               ///
                    
               DMSObject ctObject = new DMSObject(ct_table.getTableName() , contentTypeDkey);
               
            
               
               Set<String> constraintFields = ruleManager.getUsedFolderObjectFieldsFromRules(rules);
               String fieldValue;
               List<String> emptyFields = new ArrayList<String>();
               boolean containsError = false;
               for (String constraintField : constraintFields)
               {
                    fieldValue = (String) ctObject.getAttribute(constraintField);
                    if (fieldValue != null)
                         if (fieldValue.isEmpty() || " ".equals(fieldValue.trim()))
                         {
                              emptyFields.add(clsStaticData.transKeyWord(constraintField,CurrentESSession.getPreferedUserLanguage()));
                              containsError = true;
                              
                         }
               }
               if (containsError)
               {
                    ctObject.delete();
                    throw new DMSException(DMS_ERROR.PLAN_FIELD_NOT_STAISFIED ,StringUtils.join(emptyFields , ",") );
               }
               DMSObject object = new DMSObject(ctObject.getTableName(), contentTypeDkey);
               return docMngr.addSingleDocument(nodeId, contentTypeObject, attachment, null, 
            		   Comments, object,plan, null);
               
          }
          catch (DMSException dmsException)
          {
               throw dmsException;
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.ERROR , e);
          }
          
     }
     
     /**
     * Upload a file under a folder using clsParams 
     * @param nodeId
     * @param params
     * @param isChecked
     * @return
     * @throws DMSException
     */
    public DBObject uploadFile(long nodeId, clsParams params, String isChecked, boolean isAttahcment) throws DMSException
     {
          File attachment = null;
          DmsDocumentManagerExt docMngr = null;
          DmsContentTypeManager dmsCtMngr = null;
          try
          {
               boolean override_CreateNewVersion = isChecked.equalsIgnoreCase("true") ? true : false;
               dmsCtMngr = new DmsContentTypeManager();
               docMngr = new DmsDocumentManagerExt();
               attachment = new File(ESServlet.getUploadedFilePath(params , ""));
               prfProfileAPI profileApi = null;// D:\EverTeam\software\GNE\Apache Software Foundation\Tomcat 7.0\temp\2e0f1a7c25373d6cd0b8346c185e70b6dd6f8ec7e2e0fb64d7d79758152d23ea
               
               TableDesc ct_table = null;
               // profileApi = new prfProfileAPI(DMSService.DBName , clsStaticData.getParamString(ParameterNames.DEFAULT_PROFILE));
               
               ViewList<DmsNodeContentTypeViewObject> selectedContentTypes = dmsCtMngr.getNodeContenTypeSelected(String.valueOf(nodeId));
               
               while(selectedContentTypes.size() > 1 && selectedContentTypes.get(0).getType().equalsIgnoreCase(CONTENT_OBJECT_TYPE.FOLDER))
               {
            	   selectedContentTypes.remove(0);
               }
               
               if (selectedContentTypes.size() > 0)
               {                    
                    profileApi = new prfProfileAPI(DMSService.DBName , selectedContentTypes.get(0).getHdsprofile());
                    DmsContentTypeObject cttypeObject = new DmsContentTypeObject(selectedContentTypes.get(0).getContenttypeId());  
                    ct_table = DmsStaticData.getInstance().getDmsTablesMap().get(selectedContentTypes.get(0).getTableId());
                    String[] hdsDataLstKey = {""}; 
                    DMSObject object = new DMSObject(ct_table.getTableName());
                    fillDefaultObject(object);
                    object.save(profileApi, "hds");
                    
                    object = new DmsDocumentManagerExt().uploadFile(new Long(nodeId).toString(), object, attachment, profileApi, ct_table, params.getParam("Comments") , false, hdsDataLstKey);
                    return object;
               }
               else
               {
                    throw new DMSException(DMS_ERROR.ERROR);
               }
               
          }
          catch (DMSException dmsException)
          {
               throw dmsException;
          }
          catch (Exception e)
          {
        	  clsStaticData.tra.fatal(e.getMessage(), e);
               throw new DMSException(DMS_ERROR.ERROR , e);
          }
          
     }
    
    private DMSObject fillDefaultObject(DMSObject object)
    {
    	for(String field: object.getTDesc().getAllFieldsCollection())
    	{
    		if(object.getAttribute(field) != null)
    		{
    			break;
    		}
    		if( object.getTDesc().getFieldProp(field, "type").equalsIgnoreCase("string") && object.getTDesc().getFieldProp(field, "control").isEmpty())
    		{
    			object.setAttribute(field, "");
    			break;
    		}
    	}
    	
    	return object;
    }
     
     /**
     * @SUSPECT 
     * @param nodeId
     * @param params
     * @param _userCode
     * @param isChecked
     * @return
     * @throws Exception
     */
    public JSONObject attachDocumentNEW(long nodeId, clsParams params, String _userCode, String isChecked) throws Exception
     {
          userCode = _userCode;
          JSONObject jo = new JSONObject();
          JSONObject joTmp = new JSONObject();
          hdsNode node = new hdsNode(nodeId , "" , userCode , "");
          String nodeName = node.SystAttr().Name();
          DBObject dbO = null;
          try
          {
               node.close();
               hdsNode.closeNodeCnx(node);
               
               File f = new File(ESServlet.getUploadedFilePath(params , ""));
               
               if (f.length() == 0)
               {
                    nodeName = "Empty";
                    joTmp.put("ID" , 0);
                    joTmp.put("nodeName" , nodeName);
                    joTmp.put("fromUpload" , "1");
                    jo.put("d" , joTmp);
                    return jo;
               }
               
               dbO = new DBObject(DMSService.DBName , tempAttachTable , null , false, null);
               dbO.setAttribute("NODEID" , nodeId);
               dbO.setAttribute("TO_REPLACE" , isChecked);
               dbO.save();
               
               ESDocParams esParams = new ESDocParams(f);
               esParams.setRevisionType("MAJ");
               esParams.setDocName(f.getName());
               esParams.setDescription(params.getParam("Comments"));
               dbO.attach(esParams);
               if (null != dbO)
               {
                    joTmp.put("ID" , dbO.getID());
               }
               joTmp.put("nodeName" , nodeName);
               joTmp.put("fromUpload" , "1");
          }
          catch (Exception e)
          {
               clsStaticData.tra.error("error in DMSDocumentManager attachDocumentNEW: " + e.getMessage() , e);
               nodeName = "Error";
               if (null != dbO)
               {
                    joTmp.put("ID" , dbO.getID());
               }
               joTmp.put("nodeName" , nodeName);
               joTmp.put("fromUpload" , "1");
          }
          
          jo.put("d" , joTmp);
          return jo;
     }
     
     @SuppressWarnings("unused")
     public JSONObject checkInDocFromNode(long nodeID, String recId, String comment, String revisionType, String userCode) throws Exception
     {
          // TODO not final
          JSONObject jo = new JSONObject();
          String[] recIds = {
                    recId };
          String uri = StringUtils.EMPTY;
          if (recId.indexOf(',') > 0)
          {
               recIds = recId.split(",");
          }
          String RetVal = "";
          for (int i = 0; i < recIds.length; i++)
          {
               recId = recIds[i];
               String tblName = recId.split(DMSGetData.recordSeparator)[0];
               recId = recId.split(DMSGetData.recordSeparator)[1];
               
               uri = ManagerUtils.getFirstDocURI(DMSService.DBName , tblName , recId , StringUtils.EMPTY);
               
               new DMSBamLogs().logAction(DMSBamLogs.Actions.CHECKIN , "" , recId , tblName , String.valueOf(nodeID) , "");
          }
          if (!jo.has("d"))
          {
               jo.put("d" , RetVal);
          }
          return jo;
     }
     
     /**
     * Used for go to location 
     * @param nodeId
     * @return
     * @throws Exception
     */
    public JSONObject getLocation(String nodeId) throws Exception
     {
          JSONObject jo = new JSONObject();
          JSONObject joTmp = new JSONObject();
          JSONArray jsArray = new JSONArray();
          joTmp.put("Id" , nodeId);
          joTmp.put("ParentId" , "");
          
          hdsNode node = null;
          DBUtil dbUtil = null;
          try
          {
               dbUtil = new DBUtil(DMSService.DBName);
               node = new hdsNode(Long.valueOf(nodeId) , dbUtil , dbUtil , CurrentESSession.getUserCode());
               String idPath = node.getIDPathFromRoot() + "/" + nodeId;
               
               String[] Ids = idPath.split("/");
               for (int i = 1; i < Ids.length; i++)
               {
                    joTmp = new JSONObject();
                    joTmp.put("Id" , Ids[i]);
                    joTmp.put("ParentId" , Ids[i - 1]);
                    jsArray.put(joTmp);
               }
          }
          catch (Exception e)
          {
               
               clsStaticData.tra.error(e.getStackTrace().toString());
          }
          finally
          {
               
               if (node != null)
                    node.close();
               DBUtil.close(dbUtil);
          }
          jo.put("d" , jsArray);
          
          return jo;
     }
    
	public File dowloadDocumentsAsZip(JSONArray doumentIds) throws Exception {
		List<File> files = new ArrayList<File>();

		File newFile = null;
		File oldFile = null;
		String filePath = null;

		ESDocAPI[] esDocs = null;
		DMSObject object = null;
		String profileCode = StringUtils.EMPTY;
		for (int i = 0; i < doumentIds.length(); i++) {

			object = getObjectFromHds(doumentIds.getString(i),profileCode);
			esDocs = object.getAttachedFiles();

			for (ESDocAPI doc : esDocs) {

				oldFile = doc.getLatestRevision().getFile();
				filePath = oldFile.getAbsolutePath();
				newFile = new File(filePath);

				files.add(newFile);

			}
		}
		return ManagerUtils.zip(files, "tmpo");

	}
    
    public List<ESDocAPI> dowloadDocuments(JSONArray doumentIds) throws Exception
    {
         List<ESDocAPI> files = new ArrayList<ESDocAPI>();
                  
         ESDocAPI[] esDocs = null;
         
         DMSObject object = null;
         String profileCode = StringUtils.EMPTY;
         
         for (int i = 0; i < doumentIds.length(); i++)
         {
        		 object = getObjectFromHds(doumentIds.getString(i),profileCode);
        		 esDocs = object.getAttachedFiles();
        		 for (ESDocAPI doc : esDocs)
        		 {
        			 files.add(doc);
        		 }
        		 
       			AuditTrailDbObject.saveRecordActionsTrail(DMSAuditTrailEnum.downloaddocuments.toString(), null, null,
    					AuditTrailDbObject.getProfileUri(DMSObject.getDMSDBName(),
    							profileCode,
    							object.getID()),
    					null);
         }
         return files;
         
    }         
    
    public DMSObject getObjectFromHds(String hdsId, String objTableName) throws Exception
    {
    	HdsDataListDbObject hdsRecord = null;
        
        String profileTableId = StringUtils.EMPTY;
        TableDesc profileTableDesc = null;
        DMSObject object = null;
        
        hdsRecord = new HdsDataListDbObject(hdsId);
        if(hdsRecord != null && hdsRecord.exists())
        {
            profileTableId = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(hdsRecord.getObjTablename()).getTableId();
            profileTableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(profileTableId);
            object = new DMSObject(profileTableDesc.getTableName(), hdsRecord.getObjDkey());
            objTableName += hdsRecord.getObjTablename();
        }
        
        

    	return object;
    }

}
