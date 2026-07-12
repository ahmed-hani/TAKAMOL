package es.ipadCts.attachment.attachmentBO;

import java.io.File;
import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.apache.commons.lang.StringUtils;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.json.JSONArray;

import com.aspose.pdf.Document;
import com.aspose.words.DocumentBuilder;
import com.aspose.words.WrapType;

import ects.cls.bo.correspondence.CorrespondenceBO;
import ects.cls.bo.template_management.Template;
import ects.cls.dao.LinkDAO;
import ects.cls.dao.TransferDAO;
import ects.cls.vo.transfer.TransferInsertVO;
import ects.pdfjs.annotations.AnnotationsBO;
import ects.pdfjs.doc.ESDocAPI;
import ects.srv.util.Utility;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.model.CTSCESDocAPI;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecord;
import es.cls.doc.ESDocRecordAPI;
import es.cls.pool.TmpFile;
import es.ipadCts.result.ResultVO;
import services.ReplyTemplate;

public class ApproveDocument  {
	

	public static ResultVO approvedocumentIPAD(String folderId,String attachmentId,String transferId,String csDocOldId,String language,String usercode) throws Exception
	{ 
		
		DBUtil db = null;
		ResultVO resultVO = new ResultVO();
		resultVO.setStatus(1);
		resultVO.setErrorMessage("");
		boolean canGenerateInternal = true;
		boolean isReplyLetter = false;
		int userId = Integer.parseInt(CurrentESSession.getAttributeString("ctsUserId", ""));
		 String recipients="";
		  String multipleLetter="";
		  Document pdfDocument1=new Document();
		  Document pdfDocument2 =new Document();
		try {
		db = new DBUtil("CTS");
		JSONObject objres= checkApprovePermission(folderId,attachmentId,db);
		String hasPermission=(String) objres.get("hasPermission");
		String serial=(String) objres.get("serial");
		String documentCategoryId=(String) objres.get("document_category_id");
		String viewName=(String) objres.get("viewName");
		String referenceNumber=(String) objres.get("referenceNumber");

		if(hasPermission.equals("true"))
		{
			boolean documentRegistered=true;
			if(serial.equals("1S"))
			{
				if(StringUtils.isEmpty(referenceNumber))
				{
					documentRegistered=false;
				}
			}
			else
			{
				isReplyLetter=true;
			}

			if(documentRegistered)
			{
				boolean isAttachmentTemplate = StringUtils.isNotEmpty(documentCategoryId);
				ESDocRecordAPI record = new ESDocRecordAPI(Template.DB_NAME, Template.TABLE_NAME, documentCategoryId);
				String templatePath = "";
				String ext="";
				File templateFile =null;
				AnnotationsBO annotationsBO = new AnnotationsBO();
				UserAPI userAPI = new UserAPI(userId);
				JSONArray allSignatures= annotationsBO.getAllSignaturesWithoutStamps(userAPI.getUser().getUserCode());
				JSONArray bookmarkKeys = new JSONArray();
				JSONArray bookmarkValues = new JSONArray();
				List<Integer> pagesSignatureAdded=new ArrayList<>();
				
				if(allSignatures.length() > 0)// If User Does Not have Signature,return Error
				{
					if (record != null) {
						ESDoc[] docs = ESDoc.fromRecord(record, null);
						CTSCESDocAPI esdoc1 = null;
						esdoc1 = new CTSCESDocAPI(docs[0]);
						File f = esdoc1.getFile();
						JSONObject Jobj = null;
						if (f.exists()) {
							 ext = f.getName().substring(f.getName().lastIndexOf("."));
							if (ext.toLowerCase().equals(".doc") || ext.toLowerCase().equals(".docx")) {
								templatePath = esdoc1.getFile().getAbsolutePath();
							}
						}
					}
					if(isAttachmentTemplate && !templatePath.isEmpty())
					{
						org.json.JSONObject keyValuesObj =new org.json.JSONObject();

						if(isReplyLetter){
							Template template=new Template();
							keyValuesObj = template.populateBookmarksAskeyValues(templatePath,
									serial, documentCategoryId, viewName, null);
						}else{
							ReplyTemplate replyTemplate = new ReplyTemplate();
							keyValuesObj = replyTemplate.populateBookmarksAskeyValues(templatePath,
									String.valueOf(folderId), documentCategoryId, viewName, null);
						}
						 bookmarkKeys = keyValuesObj.getJSONArray("keys");
						 bookmarkValues = keyValuesObj.getJSONArray("values");
						 templateFile = new File(templatePath);
						for (int i = 0; i < bookmarkKeys.length(); i++) {
							String key = bookmarkKeys.getString(i);
								String value = bookmarkValues.getString(i);
								if(key.equalsIgnoreCase("RECIPIENT_ENTITIES")){
			        				   recipients=value;
			        			   }
								else if(key.equalsIgnoreCase("MULTIPLE_LETTER")){
									
									multipleLetter=value;
									
								}
							}
						}else{
							canGenerateInternal=false;
						}
				 
				 if(canGenerateInternal && !isReplyLetter) //For Internal Draft
				 {
					 org.json.JSONObject generatedDoc = generateInternalCorrespondenceFromDraft(folderId,transferId);
					
					 if(isAttachmentTemplate && !templatePath.isEmpty())
					 {
					 	 TmpFile tmpFile = TmpFile.createNew("generated", "pdf", true);
						 if(multipleLetter!=null && multipleLetter.equals("1")){ //For Multiple Letters
							 
							  String recipientsArr[] = recipients.split("<tr>");
							 int page=1;
			        			for(int r=1;r<recipientsArr.length;r++){
        		   					String recipt=recipientsArr[0];
        		   					if(r==recipientsArr.length-1){
        		   						recipt=recipt+"<tr>"+recipientsArr[r];
        		   					}else{
        		   						recipt=	recipt+"<tr>"+recipientsArr[r]+ "</tbody></table>";
        		   						
        		   					}
        		   					DocumentBuilder buildert = null;
        		   					com.aspose.words.Document doct = null;
        		   			//		File templateFile = new File(templatePath);
        		   				//	TmpFile tmpfiletr = TmpFile.createNew(UUID.randomUUID().toString(), "."+ext, true);
        		   					//Files.copy(templateFile, tmpfiletr.getFileObject());
        							doct = new com.aspose.words.Document(templateFile.getCanonicalPath());
        							buildert = new DocumentBuilder(doct);
        		   				 Utility.addBookmarkValueToBuilder(buildert, "RECIPIENT_ENTITIES", recipt);
        		   				 Utility.addBookmarkValueToBuilder(buildert, "REFERENCE_NUMBER", generatedDoc.getString("REFERENCE_NUMBER"));
        		   				for (int i = 0; i < bookmarkKeys.length(); i++) {
        							String key = bookmarkKeys.getString(i);
        							if(!isReplyLetter && key.equalsIgnoreCase("REFERENCE_NUMBER"))
        							{

        							}
        							else if("CREATION_DATE_HIJRI".equals(key))
        							{
        								Calendar cal = Calendar.getInstance();
        								SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        								String gregorianDate = dateFormat.format(cal.getTime());
        								String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
        								Utility.addBookmarkValueToBuilder(buildert, key, hijriDate);
        							}
        							else
        							{
        								String value = bookmarkValues.getString(i);
        								if(key.equalsIgnoreCase("RECIPIENT_ENTITIES")){
        			        				  
        			        			   }
        								else if(key.equalsIgnoreCase("MULTIPLE_LETTER")){
        									
        								}else{
        			        				   Utility.addBookmarkValueToBuilder(buildert, key, value);
        			        			   }
        							}
        						}
        		   				int isSignatureAdded = SqlTool.selectOneInteger("CTS", "select 1 from CTS_ATTACHMENTS_SIGNATURE_LOGS where attachment_id = "+attachmentId+" "
        								+ "and sign_type = 'signature' and USERCODE='"+usercode+"' and PAGE='"+page+"'"  );
        						if(isSignatureAdded == 0)
        						{
        								String base64Signature = "";
        								for(int i=0 ;i<allSignatures.length(); i++)
        								{
        									String signatureStr = allSignatures.getString(i);
        									org.json.JSONObject signatureObj = new org.json.JSONObject(signatureStr);
        									base64Signature = signatureObj.getString("imageBase64");
        								}
        								// Add signature
        								buildert.moveToBookmark("SIGNATURE");
        								byte[] decodedImage = Base64.getDecoder().decode(base64Signature);
        								com.aspose.words.Shape shape =buildert.insertImage(decodedImage);
        								//	builder.insertBreak(BreakType.LINE_BREAK);
        									
        									shape.setWrapType(WrapType.NONE);
        									shape.setBehindText(true);
        									shape.setHorizontalAlignment(2);
        									shape.setVerticalAlignment(2);
        									pagesSignatureAdded.add(page);
        						 }
        		   				 
        		   			TmpFile tmpfilet = TmpFile.createNew(UUID.randomUUID().toString(), ".pdf", true);
        		   		    com.aspose.words.PdfSaveOptions optionst = new com.aspose.words.PdfSaveOptions();
   			                optionst.setNumeralFormat(1);
   			           
   			          doct.save(tmpfilet.getFileObject().getCanonicalPath(),optionst);
   			      
   			         if(r==1){
   			        	pdfDocument1= new Document(tmpfilet.getFileObject().getPath());
   			         }else{
   			      	 pdfDocument2 = new Document(tmpfilet.getFileObject().getPath());
						pdfDocument1.getPages().insert(r,pdfDocument2.getPages());
						
   			         }
   			             page++;
        		   				}
			        			
			        			pdfDocument1.save(tmpFile.getFileObject().getAbsolutePath());
			        			
						 }else{  // For Single Letter
							 
								DocumentBuilder builder = null;
    		   					com.aspose.words.Document doc = null;
								doc = new com.aspose.words.Document(templateFile.getCanonicalPath());
								builder = new DocumentBuilder(doc);

								for (int i = 0; i < bookmarkKeys.length(); i++) {
									String key = bookmarkKeys.getString(i);
									if(!isReplyLetter && key.equalsIgnoreCase("REFERENCE_NUMBER"))
									{

									}
									else if("CREATION_DATE_HIJRI".equals(key))
									{
										Calendar cal = Calendar.getInstance();
										SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
										String gregorianDate = dateFormat.format(cal.getTime());
										String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
										Utility.addBookmarkValueToBuilder(builder, key, hijriDate);
									}
									else
									{
										String value = bookmarkValues.getString(i);
										if(key.equalsIgnoreCase("RECIPIENT_ENTITIES")){
					        				  
					        			   }
										else if(key.equalsIgnoreCase("MULTIPLE_LETTER")){
											
											
											
										}else{
					        				   Utility.addBookmarkValueToBuilder(builder, key, value);
					        			   }
									}
								}
								int isSignatureAdded = SqlTool.selectOneInteger("CTS", "select 1 from CTS_ATTACHMENTS_SIGNATURE_LOGS where attachment_id = "+attachmentId+" "
        								+ "and sign_type = 'signature' and USERCODE='"+usercode+"'"  );
								if(isSignatureAdded == 0)
								{
										String base64Signature = "";
										for(int i=0 ;i<allSignatures.length(); i++)
										{
											String signatureStr = allSignatures.getString(i);
											org.json.JSONObject signatureObj = new org.json.JSONObject(signatureStr);
											base64Signature = signatureObj.getString("imageBase64");
										}
										// Add signature
										builder.moveToBookmark("SIGNATURE");
										byte[] decodedImage = Base64.getDecoder().decode(base64Signature);
										com.aspose.words.Shape shape =builder.insertImage(decodedImage);
										//	builder.insertBreak(BreakType.LINE_BREAK);
											
											shape.setWrapType(WrapType.NONE);
											shape.setBehindText(true);
											shape.setHorizontalAlignment(2);
											shape.setVerticalAlignment(2);
											pagesSignatureAdded.add(1);
								 }
							 Utility.addBookmarkValueToBuilder(builder, "REFERENCE_NUMBER", generatedDoc.getString("REFERENCE_NUMBER"));
							 Utility.addBookmarkValueToBuilder(builder, "RECIPIENT_ENTITIES", recipients);
							 com.aspose.words.PdfSaveOptions options = new com.aspose.words.PdfSaveOptions();
				               options.setNumeralFormat(1);
							 doc.save(tmpFile.getFileObject().getCanonicalPath(),options);
						 }
						 ESDocRecord docRec = new ESDocRecord("CTS", "CTS_ATTACHMENT", attachmentId);
						 ESDoc[] docs = ESDoc.fromRecord(docRec);
			
						 ESDoc lastDoc = null;
						 for (ESDoc esdoc : docs) {
					 		lastDoc = esdoc;
						 }
					 
						 ESDocAPI docAPI = new ESDocAPI("dPortal", lastDoc.getLatestRevision().getId());
						 ESDocParams docParams = new ESDocParams(tmpFile.getFileObject());
						 docParams.setDocName(lastDoc.getDocName());
						 docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
						 docParams.setUser(usercode);
			
						 try {
						 	docAPI.lock();
							docAPI.addRevision(docParams);
						} catch (Exception e) {
							e.printStackTrace();
						} finally {
							docAPI.unlock();
						}

						// Add signatures and ta2shira annotations on the resulted PDF.
						 	annotationsBO.burnPreviousSignatures(usercode, Integer.valueOf(attachmentId), Integer.valueOf(docAPI.getLatestRevision().getId()),db);
						
						 	//Linking Attachment to new Correspondence
							JSONObject objj= copyDraftAttachmentsToOriginal(folderId, generatedDoc.getString("documentId"), generatedDoc.getString("transferId"));
							String latestAttachmentId=(String) objj.get("attachmentId");
							String latestcsdocId=(String) objj.get("csdocId");
							
							//Saving signature logs for new Added Signature
							for (Iterator<Integer> iterator = pagesSignatureAdded.iterator(); iterator.hasNext();) {
								int page = (Integer) iterator.next();
								annotationsBO.saveAttachmentsSignatureLogs(latestAttachmentId, latestcsdocId, usercode, "signature",page);
							}
						
							//Add Old signature logs for new Added Attachment
							annotationsBO.addPeriviousSignatureLogs(latestcsdocId,latestAttachmentId,attachmentId,db);
							
							//Adding Old Annotations
							annotationsBO.updateAllAnnotationsAfterReply(csDocOldId, latestcsdocId, latestAttachmentId,db);
						
							//Update Approval Status of Attachment 
							annotationsBO.updateAttachmentApprovalStatus(attachmentId,db);
					}
				 
				 }else if(canGenerateInternal && isReplyLetter)
				{
					if(isAttachmentTemplate && !templatePath.isEmpty())
					{

						 
						if(isAttachmentTemplate && !templatePath.isEmpty())
						{
							generateReplytoLastTransfer(folderId,transferId);
							TmpFile tmpFile = TmpFile.createNew("generated", "pdf", true);
						
							 if(multipleLetter!=null && multipleLetter.equals("1")){ //For Multiple Letters
								 
								  String recipientsArr[] = recipients.split("<tr>");
								 int page=1;
				        			for(int r=1;r<recipientsArr.length;r++){
	       		   					String recipt=recipientsArr[0];
	       		   					if(r==recipientsArr.length-1){
	       		   						recipt=recipt+"<tr>"+recipientsArr[r];
	       		   					}else{
	       		   						recipt=	recipt+"<tr>"+recipientsArr[r]+ "</tbody></table>";
	       		   						
	       		   					}
	       		   					DocumentBuilder buildert = null;
	       		   					com.aspose.words.Document doct = null;
	       							doct = new com.aspose.words.Document(templateFile.getCanonicalPath());
	       							buildert = new DocumentBuilder(doct);
	       		   				 Utility.addBookmarkValueToBuilder(buildert, "RECIPIENT_ENTITIES", recipt);
	       		   				for (int i = 0; i < bookmarkKeys.length(); i++) {
	       							String key = bookmarkKeys.getString(i);
	       							if(!isReplyLetter && key.equalsIgnoreCase("REFERENCE_NUMBER"))
	       							{

	       							}
	       							else if("CREATION_DATE_HIJRI".equals(key))
	       							{
	       								Calendar cal = Calendar.getInstance();
	       								SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
	       								String gregorianDate = dateFormat.format(cal.getTime());
	       								String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
	       								Utility.addBookmarkValueToBuilder(buildert, key, hijriDate);
	       							}
	       							else
	       							{
	       								String value = bookmarkValues.getString(i);
	       								if(key.equalsIgnoreCase("RECIPIENT_ENTITIES")){
	       			        				  
	       			        			   }
	       								else if(key.equalsIgnoreCase("MULTIPLE_LETTER")){
	       									
	       									
	       									
	       								}else{
	       			        				   Utility.addBookmarkValueToBuilder(buildert, key, value);
	       			        			   }
	       							}
	       						}
	       		   				int isSignatureAdded = SqlTool.selectOneInteger("CTS", "select 1 from CTS_ATTACHMENTS_SIGNATURE_LOGS where attachment_id = "+attachmentId+" "
	       								+ "and sign_type = 'signature' and USERCODE='"+usercode+"' and PAGE='"+page+"'"  );
	       						if(isSignatureAdded == 0)
	       						{
	       								String base64Signature = "";
	       								for(int i=0 ;i<allSignatures.length(); i++)
	       								{
	       									String signatureStr = allSignatures.getString(i);
	       									org.json.JSONObject signatureObj = new org.json.JSONObject(signatureStr);
	       									base64Signature = signatureObj.getString("imageBase64");
	       								}
	       								// Add signature
	       								buildert.moveToBookmark("SIGNATURE");
	       								byte[] decodedImage = Base64.getDecoder().decode(base64Signature);
	       								com.aspose.words.Shape shape =buildert.insertImage(decodedImage);
	       								//	builder.insertBreak(BreakType.LINE_BREAK);
	       									
	       									shape.setWrapType(WrapType.NONE);
	       									shape.setBehindText(true);
	       									shape.setHorizontalAlignment(2);
	       									shape.setVerticalAlignment(2);
	       									pagesSignatureAdded.add(page);
	       						 }
	       		   				 
	       		   			TmpFile tmpfilet = TmpFile.createNew(UUID.randomUUID().toString(), ".pdf", true);
	       		   		    com.aspose.words.PdfSaveOptions optionst = new com.aspose.words.PdfSaveOptions();
	  			                optionst.setNumeralFormat(1);
	  			           
	  			          doct.save(tmpfilet.getFileObject().getCanonicalPath(),optionst);
	  			      
	  			         if(r==1){
	  			        	pdfDocument1= new Document(tmpfilet.getFileObject().getPath());
	  			         }else{
	  			      	 pdfDocument2 = new Document(tmpfilet.getFileObject().getPath());
							pdfDocument1.getPages().insert(r,pdfDocument2.getPages());
							
	  			         }
	  			             page++;
	       		   				}
				        			
				        			pdfDocument1.save(tmpFile.getFileObject().getAbsolutePath());
				        			
							 }else{ /// For Single LEtter
								 
									DocumentBuilder builder = null;
	   		   					com.aspose.words.Document doc = null;
									doc = new com.aspose.words.Document(templateFile.getCanonicalPath());
									builder = new DocumentBuilder(doc);

									for (int i = 0; i < bookmarkKeys.length(); i++) {
										String key = bookmarkKeys.getString(i);
										if(!isReplyLetter && key.equalsIgnoreCase("REFERENCE_NUMBER"))
										{

										}
										else if("CREATION_DATE_HIJRI".equals(key))
										{
											Calendar cal = Calendar.getInstance();
											SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
											String gregorianDate = dateFormat.format(cal.getTime());
											String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
											Utility.addBookmarkValueToBuilder(builder, key, hijriDate);
										}
										else
										{
											String value = bookmarkValues.getString(i);
											if(key.equalsIgnoreCase("RECIPIENT_ENTITIES")){
						        				  
						        			   }
											else if(key.equalsIgnoreCase("MULTIPLE_LETTER")){
												
												
												
											}else{
						        				   Utility.addBookmarkValueToBuilder(builder, key, value);
						        			   }
											
										
											
										}
									}
									int isSignatureAdded = SqlTool.selectOneInteger("CTS", "select 1 from CTS_ATTACHMENTS_SIGNATURE_LOGS where attachment_id = "+attachmentId+" "
	       								+ "and sign_type = 'signature' and USERCODE='"+usercode+"'"  );
									if(isSignatureAdded == 0)
									{
										
											String base64Signature = "";
											for(int i=0 ;i<allSignatures.length(); i++)
											{
												String signatureStr = allSignatures.getString(i);
												org.json.JSONObject signatureObj = new org.json.JSONObject(signatureStr);
												base64Signature = signatureObj.getString("imageBase64");
											}
											// Add signature
											builder.moveToBookmark("SIGNATURE");
											byte[] decodedImage = Base64.getDecoder().decode(base64Signature);
											com.aspose.words.Shape shape =builder.insertImage(decodedImage);
											//	builder.insertBreak(BreakType.LINE_BREAK);
												
												shape.setWrapType(WrapType.NONE);
												shape.setBehindText(true);
												shape.setHorizontalAlignment(2);
												shape.setVerticalAlignment(2);
												pagesSignatureAdded.add(1);
									 }
								 
								 Utility.addBookmarkValueToBuilder(builder, "RECIPIENT_ENTITIES", recipients);
								 com.aspose.words.PdfSaveOptions options = new com.aspose.words.PdfSaveOptions();
					               options.setNumeralFormat(1);
								 doc.save(tmpFile.getFileObject().getCanonicalPath(),options);
							 }
							
							ESDocRecord docRec = new ESDocRecord("CTS", "CTS_ATTACHMENT", attachmentId);
							ESDoc[] docs = ESDoc.fromRecord(docRec);

							ESDoc lastDoc = null;
							for (ESDoc esdoc : docs) {
								lastDoc = esdoc;
							}

							ESDocAPI docAPI = new ESDocAPI("dPortal", lastDoc.getLatestRevision().getId());
							ESDocParams docParams = new ESDocParams(tmpFile.getFileObject());
							docParams.setDocName(lastDoc.getDocName());
							docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
							docParams.setUser(usercode);

							try {
								docAPI.lock();
								docAPI.addRevision(docParams);
							} catch (Exception e) {
								e.printStackTrace();
							} finally {
								docAPI.unlock();
							}

							// Add signatures and ta2shira annotations on the resulted PDF.
							
							String latestcsdocId= annotationsBO.burnPreviousSignatures(usercode, Integer.valueOf(attachmentId), Integer.valueOf(docAPI.getLatestRevision().getId()),db);
							if(latestcsdocId.isEmpty()){
								latestcsdocId=docAPI.getLatestRevision().getId();
							}
							
							//Saving signature logs for new Added Signature
							for (Iterator<Integer> iterator = pagesSignatureAdded.iterator(); iterator.hasNext();) {
								int page = (Integer) iterator.next();
								annotationsBO.saveAttachmentsSignatureLogs(attachmentId, latestcsdocId, usercode, "signature",page);
							}
							
							//Adding Old Annotations
							annotationsBO.updateAllAnnotationsAfterReply(csDocOldId, latestcsdocId, attachmentId,db);
							
							//Update Approval Status of Attachment 
							annotationsBO.updateAttachmentApprovalStatus(attachmentId,db);
						} 
					
						
					} 
				}
			}
				else
				{
					resultVO.setStatus(0);
					resultVO.setErrorMessage(clsStaticData.transKeyWord("noSignaturesToApprove", language));
					canGenerateInternal = false;
				}
			}
			else
			{
				resultVO.setStatus(0);
				resultVO.setErrorMessage(clsStaticData.transKeyWord("documentNotRegistered", language));
			}
		}
		else
		{
			resultVO.setStatus(0);
			resultVO.setErrorMessage(clsStaticData.transKeyWord("noApprovePermission", language));
		}
	} catch (Exception e) {
		e.printStackTrace();
	} finally {
		DBUtil.close(db);
	}
		
		
		return resultVO;
	}

	
	public static JSONObject checkApprovePermission(String documentId,String attachmentId,DBUtil db) throws JSONException
	{
		boolean hasPermission=false;
		String serial="";
		String document_category_id="";
		String viewName="";
		String referenceNumber="";
		String draftApproveDept="0";
		JSONObject obj=new JSONObject();
		ResultSet res = null;
		ResultSet res2 = null;
		try {

			res = db.execQuery("select SERIAL, DOCUMENT_CATEGORY_ID,VIEW_NAME from CTS_ATTACHMENT where dkey = " + attachmentId);
			while(res.next())
			{
				serial = res.getString("SERIAL");
				document_category_id = res.getString("DOCUMENT_CATEGORY_ID");
				viewName = res.getString("VIEW_NAME");
			}
			res.close();
			if(serial!=null && !serial.isEmpty())
			{
				if (serial.equals("1S"))
				{
					res2 = db.execQuery("select DRAFT_APPROVE_DEPT,REFERENCE_NUMBER, DOCUMENT_CATEGORY_ID,TEMPLATE_VIEW AS VIEW_NAME from csfolder where dkey = " + documentId);
					while(res2.next())
					{
						draftApproveDept = res2.getString("DRAFT_APPROVE_DEPT");
						document_category_id = res2.getString("DOCUMENT_CATEGORY_ID");
						viewName = res2.getString("VIEW_NAME");
						referenceNumber = res2.getString("REFERENCE_NUMBER");
					}
					res2.close();
				}
				else
				{
					res2 = db.execQuery("select DRAFT_APPROVE_DEPT from CSFOLDER_TEMPLATE where dkey = " + serial);
					while(res2.next())
					{
						draftApproveDept = res2.getString("DRAFT_APPROVE_DEPT");
					}
					res2.close();
				}
				
			//	select 1 from CTS_ATTACHMENTS_SIGNATURE_LOGS where attachment_id = "+attachmentId+" and sign_type = 'signature'
				if(draftApproveDept!=null && !draftApproveDept.isEmpty())
				{
					int draftApproveDeptInt=Integer.valueOf(draftApproveDept);
					int currentDept = Integer.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", ""));
	
					String isManager = CurrentESSession.getAttributeString("cts_user_is_manager", "false");
					hasPermission = currentDept == draftApproveDeptInt && (isManager.equalsIgnoreCase("true") || isManager.equalsIgnoreCase("1"));
				}
				}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}finally {
			DBUtil.closeRS(res);
			DBUtil.closeRS(res2);
		}
		obj.put("hasPermission", String.valueOf(hasPermission));
		obj.put("serial", serial);
		obj.put("document_category_id", document_category_id);
		obj.put("viewName", viewName);
		obj.put("referenceNumber", referenceNumber);
		return obj;
	}
	
	private static org.json.JSONObject generateInternalCorrespondenceFromDraft(String documentId,String transferId) throws Exception {
		
		org.json.JSONObject jsonRet = null;
		DBUtil db = null;

		try {
			db = new DBUtil("CTS");
			db.setAutoCommit(false);

			jsonRet = new org.json.JSONObject();

			LinkDAO linkDao = new LinkDAO(db);

			SqlTool.execute("CTS", "update CTS_TRANSFER set transfer_status = 'Closed',CLOSEDBY_ID = 'link' "
		              +"where folder_id = "+documentId+" and transfer_type= 'TO'");
			Correspondence.completeMainCorrespondence(documentId);

			Map<String, String> draftMetadata = new HashMap<String, String>();
			SqlTool.selectOneRecordToMap("CTS", "select * from csfolder where dkey = " + documentId, draftMetadata);

			Map<String, String> metadata = new HashMap<String, String>();
			metadata.put("LABEL", draftMetadata.get("LABEL"));
			metadata.put("TYPE", "Internal");
			metadata.put("PRIVACY", draftMetadata.get("PRIVACY"));
			metadata.put("PRIORITY", draftMetadata.get("PRIORITY"));
			metadata.put("IMPORTANCE", draftMetadata.get("IMPORTANCE"));
			metadata.put("SECRECY", draftMetadata.get("SECRECY"));
			metadata.put("ATTACHMENT_DESCRIPTION", draftMetadata.get("ATTACHMENT_DESCRIPTION"));
			metadata.put("SERVICE_TYPE", draftMetadata.get("SERVICE_TYPE"));
			metadata.put("MAIN_SUBJECT", draftMetadata.get("MAIN_SUBJECT"));
			metadata.put("BODY", draftMetadata.get("BODY"));
			metadata.put("STATUS", "Created");

			Calendar cal = Calendar.getInstance();
			SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

			String gregorianDate = dateFormat.format(cal.getTime());
			String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
			metadata.put("CREATION_DATE", gregorianDate);
			metadata.put("RECEIVE_DATE", gregorianDate);
			metadata.put("FOLDER_DUEDATE", gregorianDate);
			metadata.put("CREATION_DATE_HIJRI", hijriDate);
			metadata.put("CREATED_BY", CurrentCTSPreferences.getCtsUser());

			String roleName = CurrentCTSPreferences.getUserDepartement();
			RoleAPI rapi = new RoleAPI(roleName);
			String orgId = String.valueOf(rapi.getRole().getRoleID());
			metadata.put("SOURCE", orgId);

			CorrespondenceBO correspondenceBO = new CorrespondenceBO();
			org.json.JSONObject newDocObj = correspondenceBO.createDraftCorrespondence(metadata);
			String newDocId = newDocObj.getString("documentId");
			String newTransferId = newDocObj.getString("transferId");
			
			// Copy links and persons
			List<Map<String,String>> links = new ArrayList<Map<String,String>>();
		//M3AMER Link Internal Draft to Iternal
//			Map<String,String> linkId = new HashMap<String, String>();
//			linkId.put("LINKED_FOLDER_ID", documentId);
//			linkId.put("LINKED_FOLDER_TYPE", "6");
//			linkId.put("ISLINKED", "0");
//			
//			links.add(linkId);
			JSONArray personsArr = new JSONArray();
			DBUtil dbUtil = null;
			ResultSet rs = null;
			try
			{
				dbUtil = new DBUtil("CTS");
				rs = dbUtil.execQuery("select LINKED_FOLDER_ID, LINKED_FOLDER_TYPE, ISLINKED from cts_folder_link where folder_id = " + documentId);
				while(rs.next())
				{
					Map<String,String> link = new HashMap<String, String>();
					link.put("LINKED_FOLDER_ID", rs.getString("LINKED_FOLDER_ID"));
					link.put("LINKED_FOLDER_TYPE", rs.getString("LINKED_FOLDER_TYPE"));
					link.put("ISLINKED", rs.getString("ISLINKED"));
					
					links.add(link);
				}
				DBUtil.closeRS(rs);
				
				rs = dbUtil.execQuery("select * from cts_persons where folder_id = " + documentId);
				while(rs.next())
				{
					org.json.JSONObject personObj = new org.json.JSONObject();
//					personObj.put("name", rs.getString("PERSON_NAME"));
//					personObj.put("nationalId", rs.getString("PERSON_NATIONAL_ID"));
//					personObj.put("mobile", rs.getString("PERSON_MOBILE_NUM"));
//					personObj.put("nationality", rs.getString("NATIONALITY"));
					
					personsArr.put(personObj);
				}
			}
			catch(Exception ex)
			{
				ex.printStackTrace();
			}
			finally
			{
				DBUtil.closeRS(rs);
				DBUtil.close(dbUtil);
			}
			
			org.json.JSONObject origDocObj = correspondenceBO.registerDocument(newDocId, metadata, null, links, false, personsArr, null);
			correspondenceBO.addLinkedDocs(newDocId, links, linkDao);
			
			
			int dkey     = Integer.valueOf(newTransferId);
			HashMap<String, Object> hashOld = new HashMap<>();
			TransferDAO dao = new TransferDAO(db);
			boolean   oldTransfer = dao.getTransferDetails(hashOld, Integer.valueOf(transferId));
			if(oldTransfer)
			{
				TransferInsertVO theNVO = prepareReplyObject(hashOld);
				theNVO.setFOLDER_ID(Integer.valueOf(newDocId));
				theNVO.setPARENT_TRANSFER(dkey+"");
				List<TransferInsertVO> a = new ArrayList();
				a.add(theNVO);
				dao.createOneTransfers(a);
			}
			db.commit();
			db.setAutoCommit(true);

			jsonRet.put("transferId", newTransferId);
			jsonRet.put("documentId", newDocId);
			jsonRet.put("REFERENCE_NUMBER", origDocObj.getString("REFERENCE_NUMBER"));

			return jsonRet;
		} catch (Exception e) {
			e.printStackTrace();
			db.getConnection().rollback();
			db.setAutoCommit(true);
			throw new Exception();
		} finally {
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
	}
	
	private static JSONObject copyDraftAttachmentsToOriginal(String oldDocId, String newDocId, String newTransferId) throws JSONException
	{
		String attachmentId="";
		String csdocId="";
		 JSONObject obj=new JSONObject();
		try
		{
			// add attachments
			Attachment att = new Attachment();
			List<Attachment> attRec = att.getAttachementByFoldIdOnly(oldDocId);

			if (attRec.size() > 0) {
				for (int i = 0; i < attRec.size(); i++) {
					Attachment a = new Attachment();

					a.setAttribute(Attachment.Table.FOLDERID, newDocId);
					if (attRec.get(i).getAttribute(Attachment.Table.TRANSFERID) == "") {
						a.setAttribute(Attachment.Table.TRANSFERID, "");
					} else {
						a.setAttribute(Attachment.Table.TRANSFERID, newTransferId);
					}

					a.setAttribute(Attachment.Table.TAG, attRec.get(i).getAttribute(Attachment.Table.TAG).toString());
					a.setAttribute(Attachment.Table.ATTACH_NAME,
							attRec.get(i).getAttribute(Attachment.Table.ATTACH_NAME));
					String attachType = "";
					if (attRec.get(i).getAttribute(Attachment.Table.TAG).toString().equalsIgnoreCase("1S")) {
						attachType = "C";
					} else {
						attachType = "A";
					}
					a.setAttribute(Attachment.Table.ATTACH_TYPE, attachType);
                    a.setAttribute(Attachment.Table.CREATED_BY, CurrentESSession.getAttributeString("ctsUserId", ""));
                    a.setAttribute(Attachment.Table.ROLEKEY, CurrentESSession.getAttributeString("ctsDepartmentID", ""));
					a.setAttribute(Attachment.Table.BRANCH_ID,CurrentESSession.getAttributeString("branch_id", ""));
                   
					a.save();
					attachmentId=a.getID();
					es.cls.doc.ESDocAPI[] docApi = attRec.get(i).getAttachedFiles();
					String sourceuri = docApi[0].getLatestRevision().getDocURI().toString();
					ESDocParams edp = new ESDocParams(sourceuri);
					a.attach(edp);
					csdocId=a.getAttachedFiles()[0].getId();
					if(!StringUtils.isEmpty(String.valueOf(attRec.get(i).getAttribute("VIEW_NAME"))))
					{
						// Add attachment details for the template attachment
						Document document = new Document(docApi[0].getLatestRevision().getFile().getCanonicalPath());
						int nbPages = document.getPages().size();
						//String description = draftMetadata.get("TEMPLATE_LABEL");
						
						Record record = new Record("CTS", "CTS_ATTACHMENT_PAGES_DETAIL");
						Hashtable<String, Object> meta = new Hashtable<String, Object>();
						meta.put("ATTACHMENT_ID", String.valueOf(a.getAttribute("DKEY")));
						meta.put("PAGES", String.valueOf(nbPages));
						meta.put("SUBJECT", "Template");
						
						record.addRecord(meta, new UpdateLinksAndFT());
						record.execute(new UpdateLinksAndFT());
					}
					else
					{
						// Update the attachment details of the old attachment
						DBUtil dbUtil2 = null;
						ResultSet rs2 = null;
						try
						{
							dbUtil2 = new DBUtil("CTS");
							String sql = "select * from CTS_ATTACHMENT_PAGES_DETAIL where attachment_id = " + attRec.get(i).getAttribute(Attachment.Table.DKEY);
							rs2 = dbUtil2.execQuery(sql);
							
							Record record = new Record("CTS", "CTS_ATTACHMENT_PAGES_DETAIL");
							while(rs2.next())
							{
								String pages = rs2.getString("PAGES");
								String subject = rs2.getString("SUBJECT");
								
								Hashtable<String, Object> meta = new Hashtable<String, Object>();
								meta.put("ATTACHMENT_ID", String.valueOf(a.getAttribute("DKEY")));
								meta.put("PAGES", pages);
								meta.put("SUBJECT", subject);
								
								record.addRecord(meta, new UpdateLinksAndFT());
							}
							record.execute(new UpdateLinksAndFT());
						}
						catch(Exception ex)
						{
							ex.printStackTrace();
						}
						finally
						{
							DBUtil.closeRS(rs2);
							DBUtil.close(dbUtil2);
						}
					}
				}
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		obj.put("attachmentId", attachmentId);
		obj.put("csdocId", csdocId);
		return obj;
	}
	private static org.json.JSONObject generateReplytoLastTransfer(String documentId,String transferId) throws Exception {

		org.json.JSONObject jsonRet = null;
		DBUtil db = null;

		try {
			db = new DBUtil("CTS");
			db.setAutoCommit(false);
			jsonRet = new org.json.JSONObject();

			HashMap<String, Object> hashOld = new HashMap<>();
			TransferDAO dao = new TransferDAO(db);
			boolean   oldTransfer = dao.getTransferDetails(hashOld, Integer.valueOf(transferId));
			if(oldTransfer)
			{
				TransferInsertVO theNVO = prepareReplyObject(hashOld);
				theNVO.setFOLDER_ID(Integer.valueOf(documentId));
				theNVO.setPARENT_TRANSFER(transferId);

				List<TransferInsertVO> a = new ArrayList();
				a.add(theNVO);
				int resp=	dao.createOneTransfers(a);
				resp=resp;
			}
			db.commit();
			db.setAutoCommit(true);



			return jsonRet;
		} catch (Exception e) {
			e.printStackTrace();
			db.getConnection().rollback();
			db.setAutoCommit(true);
			throw new Exception();
		} finally {
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
	}
	
	public static TransferInsertVO prepareReplyObject( HashMap<String, Object> theOldVO) throws Exception
	{

		TransferInsertVO theNVO = new TransferInsertVO();
		theNVO.setTRANSFER_FROM(CurrentESSession.getUserCode());
		theNVO.setTRANSFER_FROM_DEPT(CurrentESSession.getAttributeString("ctsDepartment", ""));
		theNVO.setTRANSFER_FROM_ID(Integer.valueOf(CurrentESSession.getAttributeString("userkey", "")));
		theNVO.setTRANSFER_FROM_DEPT_ID(Integer.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", "")));
		theNVO.setTRANSFER_FROM_BRANCH_ID(Integer.valueOf(CurrentESSession.getAttributeString("branch_id", "")));

		theNVO.setTRANSFER_TO((String)theOldVO.get("TRANSFER_FROM"));
		theNVO.setTRANSFER_TO_ID((String)theOldVO.get("TRANSFER_FROM_ID"));
		theNVO.setTRANSFER_TO_DEPT((String) theOldVO.get("TRANSFER_FROM_DEPT"));
		theNVO.setTRANSFER_TO_DEPT_ID(Integer.valueOf((String) theOldVO.get("TRANSFER_FROM_DEPT_ID")) );
		theNVO.setTRANSFER_TO_BRANCH_ID(Integer.valueOf( (String)theOldVO.get("TRANSFER_FROM_BRANCH_ID")));
		theNVO.setTRANSFER_BY(CurrentESSession.getUserCode());

		theNVO.setISEXTERNAL(Integer.valueOf((String)theOldVO.get("ISEXTERNAL")));
		theNVO.setIS_ELECTRONIC((String)theOldVO.get("IS_ELECTRONIC"));
		theNVO.setTRANSFER_TYPE((String)theOldVO.get("TRANSFER_TYPE"));

		DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
		Calendar cal = Calendar.getInstance();
		Date sysdate = new Date(cal.getTimeInMillis());
		String hijri_date = PSDManager.getHijriDate(sysdate, "dd-mm-yyyy");
		theNVO.setTRANSFER_TIME(dateFormat.format(cal.getTime()));
		theNVO.setTRANSFER_HIJRI_DATE(hijri_date);
		theNVO.setHIJRI_YEAR(Integer.valueOf(hijri_date.substring(hijri_date.lastIndexOf("-")+1,hijri_date.length())));
		theNVO.setIS_NEW("1");
		theNVO.setTRANSFER_STATUS("Inbox");
		theNVO.setTRANSFER_PURPOSE((String)theOldVO.get("TRANSFER_PURPOSE"));
		theNVO.setTRANSFER_PRIORITY((String)theOldVO.get("TRANSFER_PRIORITY"));
		return theNVO;
	}
}
