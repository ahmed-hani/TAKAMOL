package es.ipadCts.attachment.attachmentBO;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.URLDecoder;
import java.net.UnknownHostException;
import java.nio.file.Files;
import java.sql.Clob;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;

import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.jdom.Element;
import org.json.JSONArray;

import com.aspose.pdf.Document;
import com.aspose.pdf.MarginInfo;
import com.aspose.pdf.Page;
import com.aspose.pdf.SignatureField;
import com.aspose.pdf.WidgetAnnotation;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.lowagie.text.pdf.PdfReader;
import com.sun.image.codec.jpeg.JPEGCodec;
import com.sun.image.codec.jpeg.JPEGEncodeParam;
import com.sun.image.codec.jpeg.JPEGImageEncoder;

import es.cls.constants.CtsStaticData;
import es.cls.constants.LookupBean;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.MOE.apps.MOMRA.src.es.cls.ctsc.objects.model.CTSDocumentAttachment;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.CTSAttachmentStructure;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.ctsc.utilities.MOMRAUtils;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocRevisionRights;
import es.cls.doc.ipad.ESDocAPI;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import es.ipadCts.annotations.AnnotationsVO;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.ctsObjects.objects.AttachmentTags;
import es.ipadCts.folderattachment.objects.AttachmentStatus;
import es.ipadCts.result.ResultVO;
import es.java.util.Base64;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

public class GetAttachmentBO extends BaseAction {
	private String path;
	public int _annotCount = 0;

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}
 
	public List<String> getRecipients(String folderId, String transferId, String sUserCode, HttpServletRequest request,
			String language) throws Exception {
		List<String> recipientsList = new ArrayList<String>();
		// DBUtil dbUtil = null;
		// String sql = null;
		// ResultSet resSet = null;
		// try
		// {
		recipientsList.add("cts2user");
		// }
		// catch (Exception e)
		// {
		// e.printStackTrace();
		// }
		// finally
		// {
		// resSet.close();
		// dbUtil.close();
		// }
		return recipientsList;
	}

	public AttachmentVO getSingleFileAttachment(String sUserCode, String correspondenceId, String fileName,
			String fileId, HttpServletRequest request, String language,String inboxId) {
		AttachmentVO attachmentVO = new AttachmentVO();
		ESDocAPI doc = null;
		DBUtil dbUtil = null;
		Map annotHash = new HashMap();
		try {
			dbUtil = new DBUtil("CTS");
			String dbname = dbUtil.getDBName();

			Attachment tag = new Attachment();
			List<Attachment> attRecList = tag.getattachmentByFileID(fileId, correspondenceId, fileName);

			for (int j = 0; j < attRecList.size(); j++) {
				Attachment attachRec = new Attachment();
				attachRec = attRecList.get(j);
				ESDocAPI[] srcdocs = ESDocAPI.fromRecord(dbname, Attachment.Table.TableName,
						attachRec.getAttribute(Attachment.Table.DKEY).toString(), ESDocAPI.RIGHT_VIEW);
				for (ESDocAPI docSrc : srcdocs) {
					attachmentVO = new AttachmentVO();
					doc = new ESDocAPI(docSrc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS));

					// getAnnotations(annotHash,folderId,transferId);
					attachmentVO.setAttachmentId(
							Integer.parseInt(attachRec.getAttribute(Attachment.Table.DKEY).toString()));
					attachmentVO.setDocId(Integer.parseInt(correspondenceId));
					attachmentVO.setCsDocId(Integer.parseInt(docSrc.getId()));

					fileName = clsStaticData.transKeyWord(docSrc.getLatestRevision().getDocName(),
							CurrentESSession.getPreferedUserLanguage());

					getAttachments(doc, attachmentVO, request, annotHash, correspondenceId,
							Integer.parseInt(attachRec.getAttribute(Attachment.Table.DKEY).toString()), sUserCode);
					// getAnnotations(annotHash, folderId, request,
					// fileName,
					// Integer.parseInt(tmpElement.getAttribute("idkey").getValue()));

					 attachmentVO.setAnnotations(gson.toJson(annotHash));
					//attachmentVO.setAnnotations("{}"); // static
					attachmentVO.setFileName(clsStaticData.transKeyWord(docSrc.getLatestRevision().getDocName(),
							CurrentESSession.getPreferedUserLanguage()));
					attachmentVO.setIsOriginalMail(Boolean.FALSE);
					attachmentVO.setServerFileInfo(null); // static
					attachmentVO.setFolderId(correspondenceId);
					
					//to assign value to showApproveButton when switch file 
					ResultSet res = null;
					String sql = "select SERIAL,APPROVAL_STATUS,FOLDER_ID from CTS_ATTACHMENT where dkey = " + attachmentVO.getAttachmentId();
			 		
					try{
						res = dbUtil.execQuery(sql);			
						Boolean showApproveButton=false;
					
					while(res.next()){

						String SERIAL=res.getString("SERIAL");
						String APPROVAL_STATUS=res.getString("APPROVAL_STATUS");
						if(inboxId!=null && !inboxId.isEmpty() && !inboxId.equals("10") && !inboxId.equals("11") && SERIAL!=null && !SERIAL.isEmpty() && (APPROVAL_STATUS==null || APPROVAL_STATUS.isEmpty() || (APPROVAL_STATUS !=null && APPROVAL_STATUS.equals("false"))))
						{
							try{
								ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,request.getSession());
						 		CurrentESSession.set(ess);
						 		CurrentESSession.loadUserInfo(sUserCode.toString().toLowerCase());
						 		CurrentCTSPreferences.process();
								JSONObject objj=  ApproveDocument.checkApprovePermission(res.getString("FOLDER_ID") ,attachmentVO.getAttachmentId()+"",dbUtil);
								String hasPermissionS=(String) objj.get("hasPermission");
							if(hasPermissionS.equals("true"))
							{
								showApproveButton=true;
							}
							}catch (Exception e) 
							{
								e.printStackTrace();
							}finally{
								CurrentESSession.dispose();
							}
						}
					}
					attachmentVO.setShowApproveButton(showApproveButton);
					}catch (Exception e) {
						e.printStackTrace();
					} 
					finally {
					  DBUtil.closeRS(res);
					  DBUtil.close(dbUtil);
					}
					
//					// attachmentVO.setTransferId(transferId);
					// attachmentVO.setFileSize("82KB");
					// eltNodeAttach = new Element("NODE");
					// eltNodeAttach.setAttribute("ID",
					// docSrc.getLatestRevision().getDocPath());
					// eltNodeAttach.setAttribute("NAME",
					// docSrc.getLatestRevision().getDocName());
					// eltNodeAttach.setAttribute("LABEL",
					// clsStaticData.transKeyWord(docSrc.getLatestRevision().getDocName(),
					// CurrentESSession.getPreferedUserLanguage()));
					// eltNodeAttach.setAttribute("Path",
					// docSrc.getLatestRevision().getDocPath());
					// eltNodeAttach.setAttribute("getDoc",
					// docSrc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS));
					// eltNodeAttach.setAttribute("idkey",
					// attachRec.getAttribute(Attachment.Table.DKEY).toString());
					// eltNodeAttach.setAttribute("type", "ATTACHEMENT");
					// eltNodeAttach.setAttribute("ATTACH_TYPE", "A");
					// eltNodeAttach.setAttribute("ATTACH_OWNER",attachRec.getAttribute(Attachment.Table.ATTACH_OWNER).toString());
					// eltOther.addContent(eltNodeAttach);
				}
			}
			DBUtil.close(dbUtil);

		} catch (Exception e) {
			DBUtil.close(dbUtil);
			e.printStackTrace();
		}
		return attachmentVO;
	}

	public List<Map<String, String>> allUserTags(String folderId, String transferId) throws Exception {
		List<Map<String, String>> allUserTags = new ArrayList<Map<String, String>>();
		Map<String, String> tag = new HashMap<String, String>();
		AttachmentTags attTag = new AttachmentTags();
		Element eltRoot = attTag.getJDOMTagStructure(folderId, transferId);
		String xml = ESATools.jdomToXmlString(eltRoot, true);
		List<Element> eltTree = getXMLElements(xml, "TAG");
		return allUserTags;
	}
	
	
	
	
	public List<Map<String, Object>> getFolderJSON(String folderId, String transferId, String sUserCode,
			HttpServletRequest request, String language,String inboxId) throws Exception {
		List<Map<String, Object>> folderList = new ArrayList<Map<String, Object>>();
		Map<String, Object> folderHash = null;
		AttachmentTags attTag = new AttachmentTags();
		DBUtil dbUtil = null;
		String sql = null;
		ResultSet resSet = null;
		AttachmentVO attachmentVO = new AttachmentVO();
		List childrenAttachmentsList =null;
		ESDocAPI doc = null;
		int att = 0;

		Gson gson = new GsonBuilder().disableHtmlEscaping().create();
		AttachmentVO theFirst = null;
		
		try
		{
			dbUtil = new DBUtil(clsStaticData.getServiceParamValue("ctsc", "CTSEXTDBNAME", ""));

			request.getSession().setAttribute("language1", language.toUpperCase());
			request.getSession().setAttribute("language", language.toUpperCase());
			
			//JSONArray jsonRet = new JSONArray();
			JSONObject obj = null;
			List<LookupBean> allAttStruct = CtsStaticData.getInstance().getCtsLookupMap().get("ATTACHMENT_STRUCT");
			for (int i = 0; i < allAttStruct.size(); i++) {
				folderHash = new HashMap<String, Object>();
				childrenAttachmentsList = new ArrayList<>();
//				obj.put("CreatedBy", "admin");
//				obj.put("FolderId",allAttStruct.get(i).getId() + "S");
//				obj.put("Id", "-1");
//				obj.put("IsFile", "false");
//				obj.put("IsOriginalMail", "false");
//				obj.put("ItemId", "");
//				obj.put("Name",allAttStruct.get(i).getDescriptionAr());
//				obj.put("ParentAttachmentId", "");
//				obj.put("SiteUrl", "");
				folderHash.put("Id", allAttStruct.get(i).getId() + "S");
				folderHash.put("Name", allAttStruct.get(i).getDescriptionAr());
				folderHash.put("TransferId", transferId);
				folderHash.put("Attachments", childrenAttachmentsList);
				folderList.add(folderHash);
				
			}
			
			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		//	DBUtil db  = null;
			ResultSet res = null;
			Map annotHash = new HashMap();
			String transfersQuery = null;
			//PreparedStatement transfersSt = null;
			ResultSet transfersRes = null;
			ArrayList<String> transfersIdsArray = new ArrayList<>();
			String transfersIds = null;
			//db = new DBUtil("CTS");
			String attachTagQuery = " SELECT * FROM CTS_ATTACHMENT_TAG WHERE FOLDER_ID = " + folderId + " ORDER BY DKEY";
			StringBuilder attachQuery = new StringBuilder();
			transfersQuery = "WITH RESULT (DKEY, PARENT_TRANSFER) AS ( " + 
					 "SELECT DKEY, PARENT_TRANSFER FROM CTS_TRANSFER WHERE DKEY =  " +transferId+
					 " UNION ALL " +
					 "SELECT T.DKEY, T.PARENT_TRANSFER FROM CTS_TRANSFER AS T JOIN RESULT ON RESULT.PARENT_TRANSFER = T.DKEY ) " +
					 "SELECT * FROM RESULT ";
	
	//transfersSt = db.getConnection().prepareStatement(transfersQuery.toString());
	
	//transfersRes = transfersSt.executeQuery();
	transfersRes = dbUtil.execQuery(transfersQuery.toString());			
	while(transfersRes.next()) {
		transfersIdsArray.add(transfersRes.getString("DKEY"));
	}
	
	transfersIds = String.join(",", transfersIdsArray);
	
	attachQuery.append(" SELECT ATT.PERSON AS CreatedBy  , DOC.DKEY AS ItemId , ATT.SERIAL AS SERIAL , ATT.DOCUMENT_CATEGORY_ID AS DOCUMENT_CATEGORY_ID ,  ATT.VIEW_NAME AS VIEW_NAME , ");
	attachQuery.append(" 'true' as IsFile , CASE WHEN ATT.ATTACH_TYPE = 'C' THEN 'true' ELSE 'false' END AS IsOriginalMail , ");
	attachQuery.append(" ATT.CREATION_DATE AS creationDate , CASE WHEN ATT.TAG IS NOT NULL THEN ATT.TAG ELSE '2S' END AS ParentAttachmentId , ");
	attachQuery.append(" ATT.FOLDER_ID AS documentId,  CASE WHEN ATT.TEMPLATE_URI IS NOT NULL THEN 'Template' ELSE 'File' END AS attachmentType , ");
	attachQuery.append(" ATT.BRANCH_ID AS branch , ATT.PERSON AS createdByUser,  R.DESCRIPTION_AR AS createdByDept , ATT.ATTACH_NAME AS Name , ATT.DKEY AS Id ,ATT.APPROVAL_STATUS ");
	attachQuery.append(" FROM CTS_ATTACHMENT ATT INNER JOIN "+schema+".CSDOCS DOC ON (DOC.RECORDKEY =  ATT.DKEY AND DOC.TABLENAME = 'CTS_ATTACHMENT') ");
	attachQuery.append(" LEFT JOIN "+schema+".CSROLE R ON (R.DKEY = ATT.ROLEKEY) WHERE DOC.CURRENT_VERSION = 'true' AND ATT.FOLDER_ID =  "+folderId);
	attachQuery.append(" AND ATT.TRANSFER_ID IN (" + transfersIds + ") AND  ATT.TAG <> '99S' ORDER BY ATT.DKEY DESC ");
	
			res = dbUtil.execQuery(attachTagQuery);			
			
			while(res.next()){
				obj = new JSONObject();
				obj.put("Content", "");
				obj.put("CreatedBy", "admin");
				obj.put("FolderId", res.getString("DKEY"));
				obj.put("FullPath", "");
				obj.put("Id", "-1");
				obj.put("IsFile", "false");
				obj.put("IsOriginalMail", "false");
				obj.put("ItemId", "");
				obj.put("Name",res.getString("TAG_NAME"));
				obj.put("ParentAttachmentId", res.getString("PARENT_DKEY") != null ? res.getString("TAG_NAME"): "2S");
				obj.put("SiteUrl", "");
				
				
				folderHash = new HashMap<String, Object>();
				
				folderHash.put("Id", res.getString("DKEY"));
				folderHash.put("Name", clsStaticData.transKeyWord(res.getString("TAG_NAME"),
						CurrentESSession.getPreferedUserLanguage()));
				folderHash.put("TransferId", transferId);
				folderHash.put("Attachments", childrenAttachmentsList);
				folderList.add(folderHash);
				
			}
			
			res = dbUtil.execQuery(attachQuery.toString());
			int cp = 0;
			while(res.next())
			{
				obj = new JSONObject();
				attachmentVO = new AttachmentVO();
				attachmentVO.setAttachmentId(Integer.parseInt(res.getString("Id")));
				attachmentVO.setDocId(Integer.parseInt(folderId));
				
				Boolean showApproveButton=false;
				String SERIAL=res.getString("SERIAL");
				String APPROVAL_STATUS=res.getString("APPROVAL_STATUS");
				if(inboxId!=null && !inboxId.isEmpty() && !inboxId.equals("10") && !inboxId.equals("11") && SERIAL!=null && !SERIAL.isEmpty() && (APPROVAL_STATUS==null || APPROVAL_STATUS.isEmpty() || (APPROVAL_STATUS !=null && APPROVAL_STATUS.equals("false"))))
				{
					JSONObject objj=  ApproveDocument.checkApprovePermission(folderId ,res.getString("Id"),dbUtil );
					 String hasPermissionS=(String) objj.get("hasPermission");
					 if(hasPermissionS.equals("true"))
					 {
                   	  	showApproveButton=true;
					 }
				}
				
				attachmentVO.setShowApproveButton(showApproveButton);
				attachmentVO.setCsDocId(Integer.parseInt(res.getString("ItemId")));
				if(cp == 0)
				{
					doc = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+attachmentVO.getCsDocId()+"");
					getAttachments(doc, attachmentVO, request, annotHash, folderId,
							Integer.parseInt(res.getString("Id")), sUserCode);
					attachmentVO.setAnnotations(gson.toJson(annotHash));
				}
				else
				{
					attachmentVO.setAnnotations("{}");
				}
				 // static
				attachmentVO.setFileName(res.getString("Name"));
				attachmentVO.setIsOriginalMail("true".equals(res.getString("IsOriginalMail"))?true:false);
				attachmentVO.setServerFileInfo(null); // static
				attachmentVO.setFolderId(folderId);
				attachmentVO.setTransferId(transferId);
				String TAG = res.getString("ParentAttachmentId");
				
				for(int i = 0 ; i< folderList.size();i++)
				{
					HashMap m = (HashMap) folderList.get(i);
					if(TAG.equals(m.get("Id")))
					{
						if(m.get("Id").equals("1S") || m.get("Id").equals("2S") || m.get("Id").equals("3S")){
						
						List children =  (List) m.get("Attachments");
						children.add(attachmentVO);
						}else{
							
							List children =  (List) m.get("Attachments");
							children.add(attachmentVO);
						}
					}
				}
				if(cp == 0)
				{
					theFirst = attachmentVO;
				}
				cp++;
			}
			
			
			if(cp == 0)
			{
				if (att == 0) {
					AttachmentVO emptyAttachmentVO = new AttachmentVO();
					List emptyList = new ArrayList();

					emptyAttachmentVO.setStatus(AttachmentStatus.NOTSUPPORTED.ordinal());
					emptyAttachmentVO.setAttachmentId(70105);
					emptyAttachmentVO.setServerFileInfo(null);
					emptyAttachmentVO.setIsOriginalMail(false);
					emptyAttachmentVO.setDocId(4117);
					emptyAttachmentVO.setCsDocId(23);
					emptyAttachmentVO.setShowApproveButton(false);
					emptyAttachmentVO.setFileName("empty.pdf");
					emptyAttachmentVO.setAnnotations("{}");
					emptyAttachmentVO.setFolderId(null);
					emptyAttachmentVO.setTransferId(null);
					emptyAttachmentVO.setFileSize("82KB");
					com.aspose.pdf.Document pdfDocument = new com.aspose.pdf.Document(clsStaticData.getContextPath()
							+ "/apps/ipdaCts/images/ipad/" + language.toLowerCase() + ".pdf");
					TmpFile tmpfile = TmpFile.createNew("noAttach", ".pdf", true);

					pdfDocument.save(tmpfile.getFileObject().getPath());

					createUrl(tmpfile, request, emptyAttachmentVO, sUserCode);

					emptyList.add(emptyAttachmentVO);

					folderHash.put("Attachments", emptyList);
					folderHash.put("Id", "10284");
					folderHash.put("Name", "Empty");
					folderHash.put("TransferId", null);

					folderList.add(folderHash);
				}
			}
			else
			{
				/*for(int i = 0 ; i< folderList.size();i++)
				{
					HashMap m = (HashMap) folderList.get(i);
					if("1S".equals(m.get("Id")))
					{
						List children =  (List) m.get("Attachments");
						AttachmentVO theVO = (AttachmentVO) children.get(0);
						if(theVO.getURL() == null)
						{
							children.remove(0);
							children.add(0, theFirst);
						}
					}
				}*/
			}
				
		} 
		catch (Exception e) 
		{
			e.printStackTrace();
		} 
		finally 
		{
		  DBUtil.closeRS(resSet);
		  DBUtil.close(dbUtil);
		}
		return folderList;
	}
	
	
	
	
	//changed by mahmoud abdelsattar for new IPAD
	public List<Map<String, Object>> getFolder(String folderId, String transferId, String sUserCode,
			HttpServletRequest request, String language,String inboxId) throws Exception {
		List<Map<String, Object>> folderList = new ArrayList<Map<String, Object>>();
		Map<String, Object> folderHash = new HashMap<String, Object>();
		AttachmentTags attTag = new AttachmentTags();
		DBUtil dbUtil = null;
		String sql = null;
		ResultSet resSet = null;
		AttachmentVO attachmentVO = new AttachmentVO();
		int att = 0;

		Gson gson = new GsonBuilder().disableHtmlEscaping().create();
		try {
			dbUtil = new DBUtil(clsStaticData.getServiceParamValue("ctsc", "CTSEXTDBNAME", ""));

			request.getSession().setAttribute("language1", language.toUpperCase());
			request.getSession().setAttribute("language", language.toUpperCase());
			

			//AnnotationsVO annotationsVO = new AnnotationsVO();
			Element eltRoot = attTag.getJDOMTagStructure(folderId, transferId);
		//	String eltRootxml = ESATools.jdomToXmlString(eltRoot, true);

			//Element eltOther = attTag.getOtherTagAttachements(folderId, transferId);
			//String eltOtherxml = ESATools.jdomToXmlString(eltOther, true);
			//Element eltCorres = attTag.getCorrespondenceTag(folderId, transferId, sUserCode);
		//	String eltCorresxml = ESATools.jdomToXmlString(eltCorres, true);
			// Element eltCorres2 =
			// attTag.getOtherTagAttachements2(folderId,transferId);

			// eltRoot.addContent(eltOther);
			// eltRoot.addContent(0, eltCorres);
			// eltRoot.addContent(1, eltCorres2);

			String xml = ESATools.jdomToXmlString(eltRoot, true);
			List<Element> childrenElement = new ArrayList<Element>();
			List childrenAttachmentsList = new ArrayList();
			List InnerFolders = new ArrayList();
			// Map childrenAttachmentsMap = new HashMap<String, Object>();
			String parentNodeName = null;
			Element tmpElement = null;
			ESDocAPI doc = null;
			List tmpList = new ArrayList();
			List<Element> eltTree = getXMLElements(xml, "TAG");
			String tmpUrl = null;
			String fileName = null;
			// annotations objects
			Map annotHash = new HashMap();

			for (int i = 0; i < eltTree.size(); i++) {
				String elem = ESATools.jdomToXmlString(eltTree.get(i), true);
				childrenAttachmentsList = new ArrayList<>();
				parentNodeName = eltTree.get(i).getAttribute("LABEL").getValue();
				tmpList = eltTree.get(i).getChildren("NODE");
				if (tmpList.size() > 0) {
					childrenElement = eltTree.get(i).getChildren("NODE");
					for (int j = 0; j < childrenElement.size(); j++) {
						annotHash = new HashMap();
						attachmentVO = new AttachmentVO();
						// childrenAttachmentsList = new ArrayList<>();
						tmpElement = childrenElement.get(j);
						doc = new ESDocAPI(tmpElement.getAttribute("getDoc").getValue());
						// getAnnotations(annotHash,folderId,transferId);
						attachmentVO.setAttachmentId(Integer.parseInt(tmpElement.getAttribute("idkey").getValue()));
						attachmentVO.setDocId(Integer.parseInt(folderId));
						
						Boolean showApproveButton=false;
						String SERIAL=tmpElement.getAttribute("SERIAL").getValue();
						String APPROVAL_STATUS=tmpElement.getAttribute("APPROVAL_STATUS").getValue();
						if(inboxId!=null && !inboxId.isEmpty() && !inboxId.equals("10") && !inboxId.equals("11") && SERIAL!=null && !SERIAL.isEmpty() && (APPROVAL_STATUS==null || APPROVAL_STATUS.isEmpty() || (APPROVAL_STATUS !=null && APPROVAL_STATUS.equals("false")))){
							//Approval Required
						DBUtil db = null;
						try {
							db = new DBUtil("CTS");
							
							JSONObject objj=  ApproveDocument.checkApprovePermission(folderId ,tmpElement.getAttribute("idkey").getValue(),db );
							 String hasPermissionS=(String) objj.get("hasPermission");
                      if(hasPermissionS.equals("true")){
                    	  showApproveButton=true;
                         }
						} catch (Exception e) {
							e.printStackTrace();
						} finally {
							DBUtil.close(db);
						}
						}
						attachmentVO.setShowApproveButton(showApproveButton);
						attachmentVO.setCsDocId(Integer.parseInt(doc.getId()));
						
						fileName = tmpElement.getAttribute("LABEL").getValue();

						getAttachments(doc, attachmentVO, request, annotHash, folderId,
								Integer.parseInt(tmpElement.getAttribute("idkey").getValue()), sUserCode);
						// getAnnotations(annotHash, folderId, request,
						// fileName,
						// Integer.parseInt(tmpElement.getAttribute("idkey").getValue()));

						// attachmentVO.setAnnotations(annotHash);
						attachmentVO.setAnnotations(gson.toJson(annotHash)); // static
						attachmentVO.setFileName(tmpElement.getAttribute("LABEL").getValue());
						attachmentVO.setIsOriginalMail(
								parentNodeName.equals("Ø§Ù„Ø¨Ø±ÙŠØ¯ Ø§Ù„Ø£ØµÙ„ÙŠ") || parentNodeName.equals("Original Mail")
										? Boolean.TRUE : Boolean.FALSE);
						attachmentVO.setServerFileInfo(null); // static
						attachmentVO.setFolderId(folderId);
						attachmentVO.setTransferId(transferId);
						// attachmentVO.setFileSize("82KB");
						childrenAttachmentsList.add(attachmentVO);

						attachmentVO = new AttachmentVO();
						tmpElement = null;
					}

					folderHash.put("Attachments", childrenAttachmentsList);

				} 
				List<Element> childrenElements = eltTree.get(i).getChildren("TAG");
				List<Map<String, Object>> innerFolders = new ArrayList<Map<String, Object>>();
				if (childrenElements.size() > 0) {
					innerFolders = addChilds(folderHash, eltTree.get(i), childrenElements, sUserCode, request,
							folderId, transferId, language);
				} else {
					folderHash.put("InnerFolders", innerFolders);
				}
				folderHash.put("Id", eltTree.get(i).getAttribute("id").getValue() + "");
				folderHash.put("Name", clsStaticData.transKeyWord(parentNodeName, language.toUpperCase()));
				folderHash.put("TransferId", transferId);
				folderHash.put("Attachments", childrenAttachmentsList);
				folderList.add(folderHash);
				folderHash = new HashMap<String, Object>();

				tmpList = new ArrayList<>();
				childrenElement = new ArrayList<Element>();
			}
			sql = "select count(*) as numb from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID
					+ " = " + folderId;
			resSet = dbUtil.execQuery(sql);

			while (resSet.next()) {
				att = resSet.getInt("numb");
			}

			if (att == 0) {
				AttachmentVO emptyAttachmentVO = new AttachmentVO();
				List emptyList = new ArrayList();

				emptyAttachmentVO.setStatus(AttachmentStatus.NOTSUPPORTED.ordinal());
				emptyAttachmentVO.setAttachmentId(70105);
				emptyAttachmentVO.setServerFileInfo(null);
				emptyAttachmentVO.setIsOriginalMail(false);
				emptyAttachmentVO.setDocId(4117);
				emptyAttachmentVO.setCsDocId(23);
				emptyAttachmentVO.setShowApproveButton(false);
				emptyAttachmentVO.setFileName("empty.pdf");
				emptyAttachmentVO.setAnnotations("{}");
				emptyAttachmentVO.setFolderId(null);
				emptyAttachmentVO.setTransferId(null);
				emptyAttachmentVO.setFileSize("82KB");
				com.aspose.pdf.Document pdfDocument = new com.aspose.pdf.Document(clsStaticData.getContextPath()
						+ "/apps/ipdaCts/images/ipad/" + language.toLowerCase() + ".pdf");
				TmpFile tmpfile = TmpFile.createNew("noAttach", ".pdf", true);

				pdfDocument.save(tmpfile.getFileObject().getPath());

				createUrl(tmpfile, request, emptyAttachmentVO, sUserCode);

				emptyList.add(emptyAttachmentVO);

				folderHash.put("Attachments", emptyList);
				folderHash.put("Id", "10284");
				folderHash.put("Name", "Ù„Ø§ ØªÙˆØ¬Ø¯ Ù…Ø±Ù�Ù‚Ø§Øª");
				folderHash.put("TransferId", null);

				folderList.add(folderHash);
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(resSet);
			DBUtil.close(dbUtil);
		}
		return folderList;
	}
	//changed by mahmoud abdelsattar for new IPAD
	public List<Map<String, Object>> addChilds(Map<String, Object> folderHash, Element parentElemet,
			List<Element> childElements, String sUserCode, HttpServletRequest request, String folderId,
			String transferId, String language) {
		List<Map<String, Object>> tfolderHasharr = new ArrayList<Map<String, Object>>();
		Map<String, Object> tfolderHash = new HashMap<String, Object>();
		
		List<Element> tmpList = new ArrayList<Element>();
		List InnerFolders = new ArrayList();
		for (int i = 0; i < childElements.size(); i++) {
			List<AttachmentVO> childrenAttachmentsList = new ArrayList<AttachmentVO>();
			String parentNodeName = childElements.get(i).getAttribute("LABEL").getValue();
			tmpList = childElements.get(i).getChildren("NODE");
			List<Element> childrenElement = new ArrayList<Element>();
			Map annotHash = null;
			if (tmpList.size() > 0) {
				childrenElement = childElements.get(i).getChildren("NODE");
				for (int j = 0; j < childrenElement.size(); j++) {
					annotHash = new HashMap();
					AttachmentVO attachmentVO = new AttachmentVO();
					// childrenAttachmentsList = new ArrayList<>();
					Element tmpElement = null;
					tmpElement = childrenElement.get(j);
					ESDocAPI doc = null;
					try {
						doc = new ESDocAPI(tmpElement.getAttribute("getDoc").getValue());
					} catch (Exception e) {
						e.printStackTrace();
					}
					// getAnnotations(annotHash,folderId,transferId);
					attachmentVO.setAttachmentId(Integer.parseInt(tmpElement.getAttribute("idkey").getValue()));
					attachmentVO.setDocId(Integer.parseInt(folderId));

					String fileName = tmpElement.getAttribute("LABEL").getValue();

					getAttachments(doc, attachmentVO, request, annotHash, folderId,
							Integer.parseInt(tmpElement.getAttribute("idkey").getValue()), sUserCode);
					// getAnnotations(annotHash, folderId, request,
					// fileName,
					// Integer.parseInt(tmpElement.getAttribute("idkey").getValue()));

					// attachmentVO.setAnnotations(annotHash);
					attachmentVO.setAnnotations(gson.toJson(annotHash)); // static
					attachmentVO.setFileName(tmpElement.getAttribute("LABEL").getValue());
					attachmentVO.setIsOriginalMail(
							parentNodeName.equals("courrier Originale") ? Boolean.TRUE : Boolean.FALSE);
					attachmentVO.setServerFileInfo(null); // static
					attachmentVO.setFolderId(folderId);
					attachmentVO.setTransferId(transferId);
					// attachmentVO.setFileSize("82KB");
					childrenAttachmentsList.add(attachmentVO);

					attachmentVO = new AttachmentVO();
					tmpElement = null;
				}

				
			}
			tfolderHash.put("Attachments", childrenAttachmentsList);
			List<Element> childrenElements = childElements.get(i).getChildren("TAG");
			if (childrenElements.size() > 0) {
				tfolderHash.put("Id", childElements.get(i).getAttribute("id").getValue() + "");
				tfolderHash.put("Name", clsStaticData.transKeyWord(parentNodeName, language.toUpperCase()));
				tfolderHash.put("TransferId", transferId);
				tfolderHash.put("InnerFolders",addChilds(folderHash, childElements.get(i), childrenElements, sUserCode, request, folderId,
						transferId, language));
			} else
				tfolderHash.put("InnerFolders", InnerFolders);
			tfolderHash.put("Id", childElements.get(i).getAttribute("id").getValue() + "");
			tfolderHash.put("Name", clsStaticData.transKeyWord(parentNodeName, language.toUpperCase()));
			tfolderHash.put("TransferId", transferId);
			tfolderHasharr.add(tfolderHash);
			folderHash.put("InnerFolders", tfolderHasharr);
			
			tfolderHash = new HashMap<String, Object>();
			tmpList = new ArrayList<>();
			childrenElement = new ArrayList<Element>();
		}
		return tfolderHasharr;

	}

	public Map getAnnotations(String folderId, HttpServletRequest request, String fileName, int attachmentId,
			String filePath, String token) throws SQLException, Exception {
		DBUtil db = null;
		DBUtil dbIpad = null;
		String sql = "";
		ResultSet rs = null;
		// List ctsAttachDkey = new ArrayList();
		List csdocsDkey = new ArrayList();
		String type = null;
		int signNumb = 0;
		List Notes = new ArrayList();
		List Highlights = new ArrayList();
		List Signatures = new ArrayList();
		Map notesMap = new HashMap();
		Map annotMap = new HashMap();
		Map highlightsMap = new HashMap();
		Map signatureMap = new HashMap();

		double tmpWidth;
		double tmpHeight;
		double tmpX;
		double tmpY;
		double tmpPageWidth;
		double tmpPageHeight;

		Map tmpPosMap = null;
		Map<String, Object> annotsPos = null;

		Map<String, Object> annotationsResult = new HashMap<String, Object>();
		ObjectMapper objectMapper = new ObjectMapper();
		try {
			db = new DBUtil();
			dbIpad = new DBUtil("CTS");
			sql = "select dkey from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = "
					+ folderId;
			rs = dbIpad.execQuery(sql);
			csdocsDkey = new ArrayList();
			Highlights = new ArrayList();
			sql = "select dkey from csdocs where recordkey = " + attachmentId
					+ " AND TABLENAME = 'CTS_ATTACHMENT' and current_version = 'true'";
			rs = db.execQuery(sql);
			int k = 100;
			while (rs != null && rs.next()) {
				csdocsDkey.add(rs.getString("dkey"));
			}
			for (int j = 0; j < csdocsDkey.size(); j++) {
				signatureMap = new HashMap();
				highlightsMap = new HashMap();
				notesMap = new HashMap();
				annotsPos = new HashMap();
				tmpPosMap = new HashMap();
				sql = "select * from CSVIEWER_ANNOTS where DOCURI like '%" + csdocsDkey.get(j) + "'";
				rs = db.execQuery(sql);
				while (rs != null && rs.next()) {
					highlightsMap = new HashMap<>();
					notesMap = new HashMap<>();
					k = k + 100;
					annotMap = new HashMap();
					type = rs.getString("type");
					tmpWidth = rs.getDouble("Width");
					tmpHeight = rs.getDouble("Height");
					tmpX = rs.getDouble("POSX");
					tmpY = rs.getDouble("POSY");
					tmpPageWidth = rs.getDouble("PAGE_WIDTH");
					tmpPageHeight = rs.getDouble("PAGE_HEIGHT");

					tmpPosMap.put("tmpWidth", tmpWidth);
					tmpPosMap.put("tmpHeight", tmpHeight);
					tmpPosMap.put("tmpX", tmpX);
					tmpPosMap.put("tmpY", tmpY);
					tmpPosMap.put("type", type);
					tmpPosMap.put("tmpPageWidth", tmpPageWidth);
					tmpPosMap.put("tmpPageHeight", tmpPageHeight);
					tmpPosMap.put("FilePath", filePath);

					annotsPos = annotationsCalculations(tmpPosMap);

					if (type.equals("highlight")) {
						annotMap.put("Id", Integer.parseInt(rs.getString("dkey")));
						annotMap.put("Type", 2);
						annotMap.put("Height", annotsPos.get("Height"));
						annotMap.put("Page", rs.getString("Page"));
						annotMap.put("X", annotsPos.get("X"));
						annotMap.put("Y", annotsPos.get("Y"));
						annotMap.put("Width", annotsPos.get("Width"));
						annotMap.put("ParentWidth", 0);
						annotMap.put("ParentHeight", 0);
						annotMap.put("UserId", rs.getString("createdby"));
						/*
						 * annotMap.put("Text", ""); annotMap.put("UserId", rs.getString("createdby"));
						 */

						// List<Element> eltTree =
						// getXMLElements(rs.getString("ANNOTATION_DATA"),
						// "image");
						// String imageBytes = null;
						// for (int z = 0; z < eltTree.size(); z++)
						// {
						// imageBytes = eltTree.get(z).getValue();
						// }
						// annotMap.put("ImageByte", imageBytes);

						Clob dsdsd = rs.getClob("ANNOTATION_DATA");
						if (dsdsd != null) {
							StringBuilder str = new StringBuilder();
							String strng;
							BufferedReader bufferRead = new BufferedReader(dsdsd.getCharacterStream());

							while ((strng = bufferRead.readLine()) != null)
								str.append(strng);

							List<org.jdom.Element> eltTree = getXMLElements(str.toString(), "image");
							String imageBytes = null;
							for (int z = 0; z < eltTree.size(); z++) {
								imageBytes = eltTree.get(z).getValue();
							}
							annotMap.put("ImageByte", imageBytes);
						}

						annotMap.put("ImageName", "HighlightAnnotation");
						annotMap.put("Hidden", false);

						String creatingUser = rs.getString("createdby");
						annotMap.put("Readonly", !creatingUser.equalsIgnoreCase(token));

						/*
						 * String test =
						 * "{\"Id\":2263,\"Page\":1,\"X\":0.31792718172073364,\"Y\":0.38019803166389465,\"Type\":2,\"Width\":0.09803922,\"Height\"
						 * :0.03960396,
						 * \"ParentWidth\":0,\"ParentHeight\":0,\"ImageByte\":\"data:image\\/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEYAAAAoCAYAAABD0IyuAAAATElEQVR42u3QMQ0AAAgDsPmXg8AFAQjg6VEDTZvhigQxYsSIESNGjBgxYsQgRowYMWLEiBEjRowYxIgRI0aMGDFixIgRgxgxYsSI+bM4i1DUxHBIewAAAABJRU5ErkJggg==\",
						 * \"ImageName\":\"HighlightAnnotation\",\"Text\":\"\",\"Readonly\":false,\"UserId\":\"46\",\"Hidden\":false,\"Owner\":\"\",\"UserName\":\"\",\"FontSize\":\"\",\"Property\":\"\"}";
						 * JSONObject object = new JSONObject(test); annotMap = toMap(object);
						 */
					} else if (type.equals("text")) {
						annotMap.put("Id", Integer.parseInt(rs.getString("dkey")));
						annotMap.put("Type", 3);
						annotMap.put("Height", annotsPos.get("Height"));
						annotMap.put("Page", rs.getString("Page"));
						annotMap.put("X", annotsPos.get("X"));
						annotMap.put("Y", annotsPos.get("Y"));
						annotMap.put("Width", annotsPos.get("Width"));
						annotMap.put("ParentWidth", 0);
						annotMap.put("ParentHeight", 0);
						annotMap.put("UserId", rs.getString("createdby"));
						/*
						 * annotMap.put("Text", ""); annotMap.put("UserId", rs.getString("createdby"));
						 */

						List<Element> eltTree = getXMLElements(rs.getString("ANNOTATION_DATA"), "text");
						String text = null;
						for (int z = 0; z < eltTree.size(); z++) {
							text = eltTree.get(z).getValue();
						}
						annotMap.put("ImageByte", "");
						annotMap.put("ImageName", "");
						annotMap.put("Hidden", false);
						String creatingUser = rs.getString("createdby");
						annotMap.put("Readonly", !creatingUser.equalsIgnoreCase(token));
						getNotesText(annotMap, rs.getString("annotation_data"));

					} else if (type.equals("image") || type.equals("signatureContainer")) {
						annotMap.put("Id", rs.getString("dkey"));
						if (type.equals("image"))
							annotMap.put("Type", "1");
						else
							annotMap.put("Type", "66");
						annotMap.put("Page", rs.getString("Page"));
						annotMap.put("X", annotsPos.get("X"));
						annotMap.put("Y", annotsPos.get("Y"));
						annotMap.put("Width", annotsPos.get("Width"));
						annotMap.put("Height", annotsPos.get("Height"));
						annotMap.put("ParentWidth", 0);
						annotMap.put("ParentHeight", 0);
						annotMap.put("UserId", rs.getString("createdby"));
						List<Element> eltTree = getXMLElements(rs.getString("ANNOTATION_DATA"), "imageBytes");
						String imageBytes = null;
						for (int z = 0; z < eltTree.size(); z++) {
							imageBytes = eltTree.get(z).getValue();
						}
						imageBytes = imageBytes.replaceAll("\r", "").replaceAll("\n", "").replaceAll("\t", "");

						List<Element> imageNameElt = getXMLElements(rs.getString("ANNOTATION_DATA"), "image");
						String imageName = null;
						for (int z = 0; z < imageNameElt.size(); z++) {
							imageName = imageNameElt.get(z).getValue();
						}
						annotMap.put("ImageByte", imageBytes);
						annotMap.put("ImageName", imageName);
						annotMap.put("Hidden", false);
						String creatingUser = rs.getString("createdby");
						annotMap.put("Readonly", !creatingUser.equalsIgnoreCase(token));

						Clob dsdsd = rs.getClob("ANNOTATION_DATA");
						StringBuilder str = new StringBuilder();
						String strng;
						BufferedReader bufferRead = new BufferedReader(dsdsd.getCharacterStream());

						while ((strng = bufferRead.readLine()) != null)
							str.append(strng);

						if (imageName.contains("Hide") || imageName.contains("SignatureContainer")) {
							List<org.jdom.Element> PermittedDeptsElt = getXMLElements(str.toString(), "PermittedDepts");
							String PermittedDepts = null;
							for (int z = 0; z < PermittedDeptsElt.size(); z++) {
								PermittedDepts = PermittedDeptsElt.get(z).getValue();
							}
							annotMap.put("PermittedDepts", PermittedDepts);

							String[] PermittedDeptsArray = null;
							// boolean foundDept=false;
							if (PermittedDepts == null) {

							} else {
								PermittedDeptsArray = PermittedDepts.split(",");
								// String ctsDepartmentID =
								// CurrentESSession.getAttributeString("ctsDepartmentID", "");
								// foundDept = Arrays.asList( PermittedDeptsArray ).contains( ctsDepartmentID );
							}

							List<org.jdom.Element> PermittedDeptsArrayElt = getXMLElements(str.toString(),
									"PermittedDeptsArray");
							String PermittedDeptsArrayList = null;
							for (int z = 0; z < PermittedDeptsArrayElt.size(); z++) {
								PermittedDeptsArrayList = PermittedDeptsArrayElt.get(z).getValue();
							}
							annotMap.put("PermittedDeptsArray", PermittedDeptsArrayList);
						}
					} else if (type.equals("handWritingMoveable")) {
						annotMap.put("Id", Integer.parseInt(rs.getString("dkey")));
						annotMap.put("Type", 27);
						annotMap.put("Created", true);
						annotMap.put("Height", annotsPos.get("Height"));
						annotMap.put("Page", rs.getString("Page"));
						annotMap.put("X", annotsPos.get("X"));
						annotMap.put("Y", annotsPos.get("Y"));
						annotMap.put("Width", annotsPos.get("Width"));
						annotMap.put("ParentWidth", rs.getString("Page_WIDTH"));
						annotMap.put("ParentHeight", rs.getString("Page_HEIGHT"));
						/* annotMap.put("Text", ""); */
						annotMap.put("UserId", rs.getString("createdby"));
						Clob dsdsd = rs.getClob("ANNOTATION_DATA");
						String handWritingImageByte = "";
						if (dsdsd != null) {
							StringBuilder str = new StringBuilder();
							String strng;
							BufferedReader bufferRead = new BufferedReader(dsdsd.getCharacterStream());

							while ((strng = bufferRead.readLine()) != null)
								str.append(strng);

							List<org.jdom.Element> eltTree = getXMLElements(str.toString(), "image");

							for (int z = 0; z < eltTree.size(); z++) {
								handWritingImageByte = eltTree.get(z).getValue();// annotMap.put("HandWriting",
																					// eltTree.get(z).getValue());
							}

							annotMap.put("handWritingImageByte", handWritingImageByte);
							annotMap.put("ImageByte", "");
						}
						annotMap.put("ImageName", "");
						annotMap.put("Hidden", false);

						String creatingUser = rs.getString("createdby");
						annotMap.put("Readonly", !creatingUser.equalsIgnoreCase(token));// !creatingUser.equalsIgnoreCase(token)

					} else {
						if (type.equals("barcode")) {
							byte[] barcodeBytes = getBarcodeInBytes(String.valueOf(csdocsDkey.get(j)));
							BASE64Encoder encoder = new BASE64Encoder();
							String imageBytes = encoder.encode(barcodeBytes);
							imageBytes = imageBytes.replaceAll("\r", "").replaceAll("\n", "").replaceAll("\t", "");

							annotMap.put("Id", Integer.parseInt(rs.getString("dkey")));
							// Consider barcode as signature annotation
							annotMap.put("Type", 8);
							annotMap.put("Page", rs.getString("Page"));
							annotMap.put("X", annotsPos.get("X"));
							annotMap.put("Y", annotsPos.get("Y"));
							annotMap.put("Width", annotsPos.get("Width"));
							annotMap.put("Height", annotsPos.get("Height"));
							annotMap.put("UserId", rs.getString("createdby"));
							/*
							 * annotMap.put("X", 0.31792718172073364); annotMap.put("Y",
							 * 0.38019803166389465); annotMap.put("Width", 0.09803922);
							 * annotMap.put("Height", 0.03960396);
							 */ annotMap.put("ParentWidth", 0);
							annotMap.put("ParentHeight", 0);
							annotMap.put("ImageByte", "data:image/png;base64," + imageBytes);
							annotMap.put("ImageName", "Barcode");
							annotMap.put("Hidden", false);
							annotMap.put("Readonly", true);

							/*
							 * String test =
							 * "{\"Id\":2263,\"Page\":1,\"X\":0.31792718172073364,\"Y\":0.38019803166389465,\"Type\":2,\"Width\":0.09803922,\"Height\":0.03960396,\"ParentWidth\":0,\"ParentHeight\":0,\"ImageByte\":\"data:image\\/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEYAAAAoCAYAAABD0IyuAAAATElEQVR42u3QMQ0AAAgDsPmXg8AFAQjg6VEDTZvhigQxYsSIESNGjBgxYsQgRowYMWLEiBEjRowYxIgRI0aMGDFixIgRgxgxYsSI+bM4i1DUxHBIewAAAABJRU5ErkJggg==\",\"ImageName\":\"HighlightAnnotation\",\"Text\":\"\",\"Readonly\":false,\"UserId\":\"46\",\"Hidden\":false,\"Owner\":\"\",\"UserName\":\"\",\"FontSize\":\"\",\"Property\":\"\"}";
							 * JSONObject object = new JSONObject(test); annotMap = toMap(object);
							 */

							/* getImageInfo(annotMap, imageBytes, request); */
						}
					}

					List annotsPerPage = new ArrayList();
					if (annotationsResult.get("'" + rs.getString("Page") + "'") != null) {
						annotsPerPage = (List) annotationsResult.get("'" + rs.getString("Page") + "'");
					}
					annotsPerPage.add(annotMap);
					annotationsResult.put("'" + rs.getString("Page") + "'", annotsPerPage);
				}
			}
			// extractSignatureFromPDFImage(path,Signatures,attachmentId);
			// exctractSign(filePath, Signatures, attachmentId, request);

			/*
			 * annotHash.put("Highlights", Highlights); annotHash.put("Notes",
			 * Notes); annotHash.put("Signatures", Signatures);
			 * annotHash.put("PageInfo", null);
			 */
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
			DBUtil.close(dbIpad);
		}
		return annotationsResult;
	}

	public static Map<String, Object> toMap(JSONObject object) throws JSONException {
		Map<String, Object> map = new HashMap<String, Object>();

		Iterator<String> keysItr = object.keys();
		while (keysItr.hasNext()) {
			String key = keysItr.next();
			Object value = object.get(key);

			if (value instanceof JSONObject) {
				value = toMap((JSONObject) value);
			}
			map.put(key, value);
		}
		return map;
	}

	private Map annotationsCalculations(Map<String, Object> tmpPosMap) {
		Map annotsPos = new HashMap();
		double X;
		double Y;
		double width;
		double height;

		double pageHeight = Double.valueOf(tmpPosMap.get("tmpPageHeight").toString());
		double pageWidth = Double.valueOf(tmpPosMap.get("tmpPageWidth").toString());

		width = (Double) tmpPosMap.get("tmpWidth") / pageWidth;
		height = (Double) tmpPosMap.get("tmpHeight") / pageHeight;
		X = (Double) tmpPosMap.get("tmpX") / pageWidth;
		Y = (Double) tmpPosMap.get("tmpY") / pageHeight;
		annotsPos.put("X", X);
		annotsPos.put("Y", Y);
		annotsPos.put("Width", width);
		annotsPos.put("Height", height);

		/*
		 * if (tmpPosMap.get("type").equals("highlight")) {
		 * 
		 * if((Double)tmpPosMap.get("tmpPageWidth") == 0) // from web viewer to
		 * be removed later on { _annotCount = _annotCount+10; annotsPos.put("X"
		 * ,1); annotsPos.put("Y" ,1); annotsPos.put("Width",1);
		 * annotsPos.put("Height",1); } else { _annotCount = _annotCount+10;
		 * annotsPos.put("X" , (Double)tmpPosMap
		 * .get("tmpX")/(Double)tmpPosMap.get("tmpPageWidth"));
		 * annotsPos.put("Y" , (Double)tmpPosMap.get("tmpY")/(Double)tmpPosMap
		 * .get("tmpPageHeight")); annotsPos.put("Width", (Double)tmpPosMap.get
		 * ("tmpWidth")/(Double)tmpPosMap.get("tmpPageWidth"));
		 * annotsPos.put("Height", (Double)tmpPosMap.get("tmpHeight")/(Double
		 * )tmpPosMap.get("tmpPageHeight")); }
		 * 
		 * _annotCount = _annotCount + 10;
		 * 
		 * annotsPos.put("X", tmpPosMap.get("tmpX")); annotsPos.put("Y",
		 * tmpPosMap.get("tmpY")); annotsPos.put("Width",
		 * tmpPosMap.get("tmpWidth")); annotsPos.put("Height",
		 * tmpPosMap.get("tmpHeight")); } else if
		 * (tmpPosMap.get("type").equals("handDraw") ||
		 * tmpPosMap.get("type").equals("barcode")) {
		 * 
		 * double pageHeight =
		 * Double.valueOf(tmpPosMap.get("tmpPageHeight").toString()); double
		 * pageWidth = Double.valueOf(tmpPosMap.get("tmpPageWidth").toString());
		 * // width = (Double)tmpPosMap.get("tmpWidth")/pageWidth; // height =
		 * (Double)tmpPosMap.get("tmpHeight")/pageHeight; // X =
		 * (Double)tmpPosMap.get("tmpX")/pageWidth; // Y =
		 * ((pageHeight-(Double)tmpPosMap.get("tmpY"))/pageHeight);
		 * 
		 * 
		 * width = ((Double)tmpPosMap.get("tmpWidth"))/pageWidth; height =
		 * ((Double)tmpPosMap.get("tmpHeight"))/pageHeight; X =
		 * ((Double)tmpPosMap.get("tmpX"))/pageWidth; Y =
		 * ((pageHeight-(Double)tmpPosMap.get("tmpY"))/pageHeight);
		 * 
		 * 
		 * // annotsPos.put("X", X); // annotsPos.put("Y", Y); //
		 * annotsPos.put("Width", width); // annotsPos.put("Height", height);
		 * 
		 * 
		 * width = (Double) tmpPosMap.get("tmpWidth") / pageWidth; height =
		 * (Double) tmpPosMap.get("tmpHeight") / pageHeight; X = (Double)
		 * tmpPosMap.get("tmpX") / pageWidth; Y = (Double) tmpPosMap.get("tmpY")
		 * / pageHeight; annotsPos.put("X",X); annotsPos.put("Y", Y);
		 * annotsPos.put("Width", width); annotsPos.put("Height", height);
		 * 
		 * annotsPos.put("X" , tmpPosMap.get("tmpX")); annotsPos.put("Y" ,
		 * tmpPosMap.get("tmpY")); annotsPos.put("Width",
		 * tmpPosMap.get("tmpWidth")); annotsPos.put("Height",
		 * tmpPosMap.get("tmpHeight"));
		 * 
		 * 
		 * com.aspose.pdf.Document pdfDocument = new
		 * com.aspose.pdf.Document(tmpPosMap.get("FilePath").toString()); double
		 * pageHeight = pdfDocument.getPageInfo().getHeight(); double pageWidth
		 * = pdfDocument.getPageInfo().getWidth(); width =
		 * (Double)tmpPosMap.get("tmpWidth"); height =
		 * (Double)tmpPosMap.get("tmpHeight"); X =
		 * (Double)tmpPosMap.get("tmpX"); Y = (double) (tmpPosMap.get("tmpY"));
		 * annotsPos.put("X", X); annotsPos.put("Y", Y); annotsPos.put("Width",
		 * width); annotsPos.put("Height", height);
		 * 
		 * 
		 * // com.aspose.pdf.Document pdfDocument = new //
		 * com.aspose.pdf.Document(tmpPosMap.get("FilePath").toString()); //
		 * /*double pageHeight = pdfDocument.getPageInfo().getHeight(); //
		 * double pageWidth = pdfDocument.getPageInfo().getWidth();
		 */
		// width = (Double)tmpPosMap.get("tmpWidth");
		// height = (Double)tmpPosMap.get("tmpHeight");
		// X = (Double)tmpPosMap.get("tmpX");
		// Y = (Double)tmpPosMap.get("tmpY");
		// annotsPos.put("X", X);
		// annotsPos.put("Y", Y);
		// annotsPos.put("Width", width);
		// annotsPos.put("Height", height);

		// X = X li msayava / pagewidth
		// y = (pageheight - y li msayava)/pageheight
		/*
		 * } else if (tmpPosMap.get("type").equals("text")) {
		 * 
		 * if((Double)tmpPosMap.get("tmpPageWidth") == 0) // from web viewer to
		 * be removed later on { annotsPos.put("X" , _annotCount);
		 * annotsPos.put("Y" , _annotCount); annotsPos.put("Width",
		 * _annotCount); annotsPos.put("Height", _annotCount); } else { X = (
		 * Double)tmpPosMap.get("tmpX")/(Double)tmpPosMap.get("tmpPageWidth" );
		 * Y =
		 * (Double)tmpPosMap.get("tmpY")/(Double)tmpPosMap.get("tmpPageHeight"
		 * ); width = (Double)tmpPosMap.get("tmpWidth")/(Double)tmpPosMap.get
		 * ("tmpPageWidth"); height = (Double)tmpPosMap.get("tmpHeight")/(Double
		 * )tmpPosMap.get("tmpPageHeight");
		 * 
		 * annotsPos.put("X", X+width/2); annotsPos.put("Y", Y+height/2);
		 * annotsPos.put("Width", width); annotsPos.put("Height", height); }
		 * 
		 * 
		 * X = (Double) tmpPosMap.get("tmpX"); Y = (Double)
		 * tmpPosMap.get("tmpY"); width = (Double) tmpPosMap.get("tmpWidth");
		 * height = (Double) tmpPosMap.get("tmpHeight");
		 * 
		 * annotsPos.put("X", X); annotsPos.put("Y", Y); annotsPos.put("Width",
		 * width); annotsPos.put("Height", height);
		 * 
		 * }
		 */
		return annotsPos;
	}

	private void getImageInfo(Map imagesMap, String string, HttpServletRequest request) {
		String encodedImage = null;
		try {
			List<Element> eltTree = getXMLElements(string, "image");

			for (int z = 0; z < eltTree.size(); z++) {
				encodedImage = eltTree.get(z).getValue();

				decodeToImage(encodedImage, imagesMap, request);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		// return signatures;
	}

	private void getNotesText(Map notesMap, String string) {
		try {
			List<Element> eltTree = getXMLElements(string, "text");

			for (int z = 0; z < eltTree.size(); z++) {
				notesMap.put("Text", URLDecoder.decode(eltTree.get(z).getValue(), "UTF-8") );
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void getAttachments(ESDocAPI docApi, AttachmentVO attachmentVO, HttpServletRequest request, Map annotHash,
			String folderId, int attachmentId, String sUserCode) {
		String fileName;
		TmpFile tmpfile = null;
		String noExtfileName = null;
		String url = "";
		try {
			fileName = docApi.getFile().getName();

			if (fileName.toLowerCase().endsWith(".jpg") || fileName.toLowerCase().endsWith(".jpeg")
					|| fileName.toLowerCase().endsWith(".gif") || fileName.toLowerCase().endsWith(".bmp")
					|| fileName.toLowerCase().endsWith(".png") || fileName.toLowerCase()
							.endsWith(".tiff") /*
												 * || fileName.endsWith (".xls")
												 */) {
				com.aspose.pdf.Document doc = new com.aspose.pdf.Document();
				com.aspose.pdf.Page docPage = doc.getPages().add();
				BufferedImage originalImage = ImageIO.read(docApi.getFile());
				ByteArrayOutputStream baos = new ByteArrayOutputStream();

				ImageIO.write(originalImage, docApi.getLatestRevision().getDocExtension(false), baos);

				baos.flush();

				InputStream inputStream = new ByteArrayInputStream(baos.toByteArray());

				baos.close();

				// Set margins so image will fit, etc.
				docPage.getPageInfo().getMargin().setBottom(10);
				docPage.getPageInfo().getMargin().setTop(10);
				docPage.getPageInfo().getMargin().setLeft(10);
				docPage.getPageInfo().getMargin().setRight(10);
				docPage.setCropBox(new com.aspose.pdf.Rectangle(0, 0, 2560, 1600));

				// Create an image object
				com.aspose.pdf.Image pdfImg = new com.aspose.pdf.Image();
				// Add the image into paragraphs collection of the section
				docPage.getParagraphs().add(pdfImg);
				// Set the image file stream
				pdfImg.setImageStream(inputStream);

				noExtfileName = docApi.getLatestRevision().getDocName().substring(0,
						docApi.getLatestRevision().getDocName().indexOf("."));
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);

				attachmentVO.setStatus(AttachmentStatus.NOTPDF.ordinal());
				doc.save(tmpfile.getFileObject().getAbsolutePath());
				doc.dispose();
			} else if (fileName.toLowerCase().endsWith(".docs") || fileName.toLowerCase().endsWith(".docx")
					|| fileName.toLowerCase().endsWith(".doc")) {
				com.aspose.words.Document wordDocument = new com.aspose.words.Document(docApi.getFile().getPath());
				noExtfileName = docApi.getLatestRevision().getDocName().substring(0,
						docApi.getLatestRevision().getDocName().indexOf("."));
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);

				attachmentVO.setStatus(AttachmentStatus.NOTPDF.ordinal());
				wordDocument.save(tmpfile.getFileObject().getPath());
			} else if (fileName.toLowerCase().endsWith(".xlsx")) {
				com.aspose.cells.Workbook excelDocument = new com.aspose.cells.Workbook(docApi.getFile().getPath());
				noExtfileName = docApi.getLatestRevision().getDocName().substring(0,
						docApi.getLatestRevision().getDocName().indexOf("."));

				attachmentVO.setStatus(AttachmentStatus.NOTPDF.ordinal());

				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);

				excelDocument.save(tmpfile.getFileObject().getPath());
			} else if (fileName.toLowerCase().endsWith(".pdf")) {
				com.aspose.pdf.Document pdfDocument = new com.aspose.pdf.Document(docApi.getFile().getPath());
				noExtfileName = docApi.getLatestRevision().getDocName().substring(0,
						docApi.getLatestRevision().getDocName().indexOf("."));
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);

				attachmentVO.setStatus(AttachmentStatus.ALL.ordinal());
				pdfDocument.save(tmpfile.getFileObject().getPath());
			} else {
				attachmentVO.setStatus(AttachmentStatus.NOTSUPPORTED.ordinal());
			}

			createUrl(tmpfile, request, attachmentVO, sUserCode);
			// System.out.println(request.getSession().getId());
			// request.getSession().setAttribute("Path",
			// tmpfile.getFileObject().getAbsolutePath());
			// setPath(tmpfile.getFileObject().getAbsolutePath());

			// TestClass.filePath .put(1,request.getSession());
			// TestClass.filePath.put(sUserCode,
			// tmpfile.getFileObject().getAbsolutePath());

			// System.out.println(request.getSession().getId());

			// TestClass.filePath.re =
			// tmpfile.getFileObject().getAbsolutePath();
			annotHash.putAll(getAnnotations(folderId, request, fileName, attachmentId,
					tmpfile.getFileObject().getAbsolutePath(), sUserCode));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void createUrl(TmpFile tmpfile, HttpServletRequest request, AttachmentVO attachmentVO, String sUserCode)
			throws UnknownHostException {
		try {
			String ip = "";
			String tmpUrl = "";
			int port;
			String ctxtPath;
			ip = InetAddress.getLocalHost().getHostAddress();
			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		    ip = ctscService.getParam("HostName").getValue();
		    //ip = "aamali.moe.gov.sa";
//		    ip = "aamali-stg.moe.gov.sa";
//		    ip="10.0.188.140:9899";
		 //   ip="192.168.2.131:8090";
		  // ip="192.168.0.57:9999";
		  //  ip="omardev.pagekite.me";
		    //ip="dc2c-2001-16a2-c0s03-e3da-1000-5e08-a387-6783.ngrok.io";
			port = request.getServerPort();
			
			ctxtPath = request.getContextPath();

			String url = "";
			String newwfilename = tmpfile.getFileObject().getName();
			String UsingNameWaterMarkonTemplate = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC,
					"UsingNameWaterMarkonTemplate", "");

			tmpUrl = "/tmp/" + newwfilename;
			// Stop watermark for IPAD as NWC request
			/*
			 * if(UsingNameWaterMarkonTemplate.equalsIgnoreCase("yes")){
			 * 
			 * addWatermark(newwfilename,sUserCode,"tmp\\"); url=ctxtPath +
			 * "/tmp/"+ "watermarked"+newwfilename; tmpUrl="/tmp/"+
			 * "watermarked"+newwfilename; }
			 */
			// ip = "92107a430300.ngrok.io";
			// NGROk
			// tmpUrl =
			// "http://cdcbaf6b.ngrok.io/es/apps/ipdaCts/Viewer/Viewer/Viewer/web/VIPViewer.html?file=http://cdcbaf6b.ngrok.io/es"+tmpUrl;
			// local
	            //to ios 
			 tmpUrl = ip +""+ctxtPath+"/apps/ipdaCts/Viewer/Viewer/Viewer/web/VIPViewer.html?file="+ ip+ "" + ctxtPath + tmpUrl;
			//to android
//			  File file = new File(clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "") + tmpUrl);
//	          byte[] fileContent = Files.readAllBytes(file.toPath());
//			  tmpUrl = "http://"+ip +"/"+ctxtPath+"/apps/ipdaCts/Viewer/Viewer/Viewer/web/VIPViewer.html?file="+Base64.getEncoder().encodeToString(fileContent);
//			 
			 
			 
			 //			 tmpUrl = ip
			// +"/apps/ipdaCts/Viewer/Viewer/Viewer/web/VIPViewer.html?file=" +
			// ip + tmpUrl;
			// Test
			// tmpUrl =
			// "https://ctstest.momra.gov.sa:8443/es/apps/ipdaCts/Viewer/Viewer/Viewer/web/VIPViewer.html?file=https://ctstest.momra.gov.sa:8443/es"+tmpUrl;
			// Live
//			tmpUrl = "https://7b9d0f5da2a3.ngrok.io/es/apps/ipdaCts/Viewer/Viewer/Viewer/web/VIPViewer.html?file=https://7b9d0f5da2a3.ngrok.io"
//					+ tmpUrl;
			// tmpUrl =
			// "http://192.168.2.22:9100/es/apps/ipdaCts/Viewer/Viewer/Viewer/web/VIPViewer.html?file=http://192.168.2.22:9100/es"+tmpUrl;
			System.out.println("url najib[" + tmpUrl + "]");
			attachmentVO.setURL(tmpUrl);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void addWatermark(String filename, String sUserCode, String folderPath) throws Exception {

		String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");// clsStaticData.getCoreParamString("DocJAIPrefix",
																												// "");

		// TODO Auto-generated method stub
		com.aspose.pdf.facades.PdfFileStamp fileStamp = new com.aspose.pdf.facades.PdfFileStamp(
				url + folderPath + filename, url + "tmp\\" + "watermarked" + filename);

		double Pageheight = 0.0;
		double Pagewidth = 1000.0;
		double PureHeight = 0.0;
		Document pdfDocument = new Document(url + folderPath + filename);

		int sizeee = pdfDocument.getPages().size();

		for (int rr = 1; rr <= sizeee; rr++) {
			Page originalPage = pdfDocument.getPages().get_Item(rr);

			if (originalPage.getPageInfo().getPureHeight() > PureHeight)
				PureHeight = originalPage.getPageInfo().getPureHeight();

			double currentHeightt = originalPage.getPageInfo().getHeight();
			double currentWidthh = originalPage.getPageInfo().getWidth();
			MarginInfo sdfds = originalPage.getPageInfo().getMargin();
			double leftt = sdfds.getLeft();
			double rightt = sdfds.getRight();
			double topp = sdfds.getTop();
			double bottomm = sdfds.getBottom();

			currentHeightt = currentHeightt + topp + bottomm;
			if (currentHeightt > Pageheight)
				Pageheight = currentHeightt;

			currentWidthh = currentWidthh + leftt + rightt;
			if (currentWidthh > Pagewidth)
				Pagewidth = currentWidthh;

		}

		// create stamp object

		com.aspose.pdf.facades.Stamp watermarkStamp = new com.aspose.pdf.facades.Stamp();

		// AnnotationsBO annotationsBO = new AnnotationsBO();
		byte[] imageBytee = createWatermarkImage(sUserCode, (int) Pagewidth, (int) Pageheight);

		BufferedImage image = null;

		ByteArrayInputStream bis = new ByteArrayInputStream(imageBytee);
		image = ImageIO.read(bis);
		bis.close();

		String watermarkimage = "watermarkimage" + UUID.randomUUID().toString() + ".png";
		File tmpImage = new File(url + "tmp\\" + watermarkimage);
		ImageIO.write(image, "png", tmpImage);

		watermarkStamp.bindImage(url + "tmp\\" + watermarkimage);
		// watermarkStamp.setImageSize(800, 4000);

		// watermarkStamp.setOrigin(0, 0);

		watermarkStamp.setOpacity((float) 0.3);

		fileStamp.addStamp(watermarkStamp);

		fileStamp.close();

	}

	public byte[] createWatermarkImage(String watermarkText, int width, int height) {
		// create graphics context and enable anti-aliasing
		byte[] imageInByte = null;
		BufferedImage original = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2d = original.createGraphics();
		g2d.scale(1, 1);
		g2d.addRenderingHints(new RenderingHints(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON));
		g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		// create watermark text shape for rendering
		Font font = new Font(Font.SANS_SERIF, Font.ITALIC, 13);
		GlyphVector fontGV = font.createGlyphVector(g2d.getFontRenderContext(), watermarkText);
		Rectangle size = fontGV.getPixelBounds(g2d.getFontRenderContext(), 0, 0);
		Shape textShape = fontGV.getOutline();
		double textWidth = size.getWidth();
		double textHeight = size.getHeight();
		AffineTransform rotate45 = AffineTransform.getRotateInstance(Math.PI / 4d);
		Shape rotatedText = rotate45.createTransformedShape(textShape);

		// use a gradient that repeats 4 times
		g2d.setPaint(new GradientPaint(0, 0, new Color(0f, 0f, 0f, 0.3f), original.getWidth() / 2,
				original.getHeight() / 2, new Color(1f, 1f, 1f, 0.3f)));
		g2d.setStroke(new BasicStroke(0.5f));

		// step in y direction is calc'ed using pythagoras + 5 pixel padding
		double yStep = Math.sqrt(textWidth * textWidth / 2) + 15;

		// step over image rendering watermark text
		for (double x = -textHeight * 3; x < original.getWidth(); x += (textHeight * 3)) {
			double y = -yStep;
			for (; y < original.getHeight(); y += yStep) {
				g2d.draw(rotatedText);
				g2d.fill(rotatedText);
				g2d.translate(0, yStep);
			}
			g2d.translate(textHeight * 3, -(y + yStep));
		}

		try {
			// ByteArrayOutputStream baos = new ByteArrayOutputStream();
			// ImageIO.write( original, "png", baos );
			// baos.flush();

			// imageInByte = baos.toByteArray();
			// baos.close();
			// bis.close();

			ByteArrayOutputStream baos = new ByteArrayOutputStream(
					(int) ((float) original.getWidth() * original.getHeight() / 4));
			JPEGImageEncoder encoder = JPEGCodec.createJPEGEncoder(baos);
			JPEGEncodeParam param = encoder.getDefaultJPEGEncodeParam(original);
			int quality = Math.max(0, Math.min(90, 100));
			param.setQuality((float) quality / 100.0f, false);
			encoder.setJPEGEncodeParam(param);
			encoder.encode(original);
			imageInByte = baos.toByteArray();
			baos.close();

			// ImageIO.write(img, "png", new File(filePathtemp,"Text.png"));
		} catch (IOException ex) {
			ex.printStackTrace();
		}

		return imageInByte;
	}

	/*
	 * public void extractSignatureFromPDFImage(String src, List signatures, int
	 * attachmentId) { try { // create pdf reader object PdfReader pr = new
	 * PdfReader(src); // AcroFields acroFields = pr.getAcroFields(); PRStream
	 * pst; PdfImageObject pio; PdfObject po; int n = pr.getXrefSize(); //
	 * number of objects in pdf document for (int i = 0; i < n; i++) { po =
	 * pr.getPdfObject(i); // get the object at the index i in the // objects
	 * collection if (po == null || !po.isStream()) // object not found so { //
	 * continue continue; } pst = (PRStream) po; // cast object to stream
	 * PdfObject type = pst.get(PdfName.SUBTYPE); // get the object type //
	 * check if the object is the image type object if (type != null &&
	 * type.toString().equals(PdfName.IMAGE.toString())) { pio = new
	 * PdfImageObject(pst); BufferedImage bi = pio.getBufferedImage(); String
	 * test = encodeToString(bi,"jpg"); // ImageIO.write(bi, "jpg", new
	 * File("C:\\Users\\jsa\\Desktop\\testing\\image" + i + ".jpg")); // write }
	 * }
	 * 
	 * } catch (Exception e) { e.printStackTrace(); }
	 * 
	 * }
	 */
	public String encodeToString(BufferedImage image, String type) {
		String imageString = null;
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		try {
			ImageIO.write(image, type, bos);

			byte[] imageBytes = bos.toByteArray();
			BASE64Encoder encoder = new BASE64Encoder();
			imageString = encoder.encode(imageBytes);

			bos.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return imageString;
	}

	public String exctractSign(String myDir, List signatures, int attachmentId, HttpServletRequest request)
			throws IOException {
		try {
			Document pdfDocument = new Document(myDir);
			ByteArrayOutputStream bos = new ByteArrayOutputStream();
			String imageString = null;
			PdfReader reader = new PdfReader(myDir);
			int i = 0;
			// AcroFields form = reader.getAcroFields();
			// ArrayList<String> signatures = form.getSignatureNames();
			int red;
			int newPixel;
			int alpha;
			// TmpFile tmpFile = null;

			for (WidgetAnnotation field : pdfDocument.getForm()) {
				if (SignatureField.class.isInstance(field)) {
					Map imagesMap = new HashMap();
					SignatureField sf = SignatureField.class.cast(field);
					InputStream imageStream2 = sf.extractImage();
					// tmpFile = TmpFile.createNew("signa", "png", true);
					// FileOutputStream output = new
					// FileOutputStream(tmpFile.getFileObject().getAbsolutePath());
					BufferedImage originalImage = ImageIO.read(imageStream2);

					// ImageIO.write(originalImage, "png", output);
					BufferedImage binarized = new BufferedImage(originalImage.getWidth(), originalImage.getHeight(),
							BufferedImage.TYPE_BYTE_BINARY);

					for (int ik = 0; ik < originalImage.getWidth(); ik++) {
						for (int ij = 0; ij < originalImage.getHeight(); ij++) {
							red = new Color(originalImage.getRGB(ik, ij)).getRed();
							int blue = new Color(originalImage.getRGB(ik, ij)).getBlue();
							int green = new Color(originalImage.getRGB(ik, ij)).getGreen();

							if (red < 100 && blue < 100 && green < 100) {
								newPixel = 255;
								alpha = new Color(originalImage.getRGB(ik, ij)).getAlpha();
								newPixel = colorToRGB(0, 0, 0, 0);

								binarized.setRGB(ik, ij, newPixel);
							} else if (red > 200 && blue > 200 && green > 200) {
								newPixel = 255;
								alpha = new Color(originalImage.getRGB(ik, ij)).getAlpha();
								newPixel = colorToRGB(0, 255, 255, 255);

								binarized.setRGB(ik, ij, newPixel);
							}
						}
					}

					imageString = encodeToString(binarized, "png");

					decodeToImage(imageString, imagesMap, request);

					// imagesMap.put("AnnotationId", rs.getString("dkey"));
					imagesMap.put("AttachmentId", attachmentId);
					imagesMap.put("Page", field.getPageIndex());
					imagesMap.put("Width",
							field.getRect().getWidth() / reader.getPageSize(sf.getPageIndex()).getWidth());
					imagesMap.put("Height",
							field.getRect().getHeight() / reader.getPageSize(sf.getPageIndex()).getHeight());
					imagesMap.put("X", field.getRect().getLLX() / reader.getPageSize(sf.getPageIndex()).getWidth());

					float y = (float) ((reader.getPageSize(sf.getPageIndex()).getHeight() - sf.getRect().getLLY()
							- sf.getRect().getHeight()) / (reader.getPageSize(sf.getPageIndex()).getHeight()));

					imagesMap.put("Y", y);
					imagesMap.put("Z", 0);
					// getImageInfo(imagesMap,
					// rs.getString("annotation_data"),request);
					signatures.add(imagesMap);
					// ImageIO.write(binarized, "png", bos);
					// imageString = encoder.encode(imageBytes);
					// BASE64Encoder encoder = new BASE64Encoder();
					// byte[] imageBytes = bos.toByteArray();

					// bos.close();
				}
				i++;
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return "";
	}

	// zja
	/*
	 * public String exctractSign(String myDir, List signatures, int
	 * attachmentId, HttpServletRequest request) throws IOException { try {
	 * Document pdfDocument = new Document(myDir); ByteArrayOutputStream bos =
	 * new ByteArrayOutputStream(); String imageString = null;
	 * 
	 * int i = 0;
	 * 
	 * int red; int newPixel; int alpha ;
	 * 
	 * for(Field field : (Iterable<Field>) pdfDocument.getForm()) {
	 * if(SignatureField.class.isInstance(field)) { Map imagesMap = new
	 * HashMap(); SignatureField sf = SignatureField.class.cast(field); //
	 * InputStream imageStream2 = sf.extractImage(); // BufferedImage
	 * originalImage = ImageIO.read(imageStream2); // // BufferedImage binarized
	 * = new BufferedImage(originalImage.getWidth(),
	 * originalImage.getHeight(),BufferedImage.TYPE_BYTE_BINARY); // for(int
	 * ik=0; ik<originalImage.getWidth(); ik++) // { // for(int ij=0;
	 * ij<originalImage.getHeight(); ij++) // { // red = new
	 * Color(originalImage.getRGB(ik, ij)).getRed(); // if(red == 0) // { //
	 * newPixel = 255; // alpha = new Color(originalImage.getRGB(ik,
	 * ij)).getAlpha(); // newPixel = colorToRGB(alpha, newPixel, newPixel,
	 * newPixel); // binarized.setRGB(ik, ij, newPixel); // } // } // } // //
	 * imageString = encodeToString(binarized,"png");
	 * //decodeToImage(imageString,imagesMap,request);
	 * 
	 * //---------------//
	 * 
	 * TmpFile tmpfile = null; String relativePath = null; BASE64Decoder dec =
	 * new BASE64Decoder(); try { tmpfile = TmpFile.createNew("test","png" ,
	 * true) ; relativePath = "tmp"+File.separator+tmpfile.getBaseName();
	 * 
	 * // FileOutputStream fo = new FileOutputStream(tmpfile.getPathName()); //
	 * fo.write(dec.decodeBuffer(imageString)); // fo.close();
	 * 
	 * String ip = ""; String tmpUrl = ""; int port ; String ctxtPath;
	 * 
	 * ip = InetAddress.getLocalHost().getHostAddress(); port =
	 * request.getServerPort(); ctxtPath = request.getContextPath();
	 * 
	 * //tmpUrl =
	 * "http://"+ip+":"+port+""+ctxtPath+"/tmp/"+tmpfile.getFileObject
	 * ().getName(); tmpUrl =
	 * "http://192.168.1.66:"+port+""+ctxtPath+"/tmp/"+tmpfile
	 * .getFileObject().getName();
	 * 
	 * FileOutputStream fo = new FileOutputStream(tmpfile.getPathName());
	 * InputStream tempStream = sf.extractImage(); byte[] b = new byte[
	 * tempStream.available()]; tempStream.read(b); fo.write(b); fo.close();
	 * 
	 * imagesMap.put("URL",tmpUrl);
	 * imagesMap.put("ImageName",tmpUrl.substring(tmpUrl
	 * .lastIndexOf("/")+1,tmpUrl.length())); } catch (Exception e) {
	 * e.printStackTrace(); }
	 * 
	 * //---------------//
	 * 
	 * // FileOutputStream output = new FileOutputStream(myDir + "im"+i+".png");
	 * // InputStream tempStream = sf.extractImage(); // byte[] b = new byte[
	 * tempStream.available()]; // tempStream.read(b); // output.write(b);
	 * 
	 * // imagesMap.put("URL",""); // imagesMap.put("ImageName","");
	 * 
	 * // imagesMap.put("AnnotationId", rs.getString("dkey"));
	 * imagesMap.put("AttachmentId", attachmentId); //imagesMap.put("Width",
	 * 130); //imagesMap.put("Height", 80); imagesMap.put("Width",
	 * sf.getRect().getWidth()); imagesMap.put("Height",
	 * sf.getRect().getHeight()); imagesMap.put("Page", sf.getPageIndex());
	 * imagesMap.put("X", sf.getRect().getLLX()); imagesMap.put("Y",
	 * sf.getRect().getLLY()); imagesMap.put("Z", 0); // getImageInfo(imagesMap,
	 * rs.getString("annotation_data"),request); signatures.add(imagesMap);
	 * 
	 * 
	 * } i++; } } catch(Exception ex) { ex.printStackTrace(); } return ""; }
	 */
	private void decodeToImage(String fileContent, Map imagesMap, HttpServletRequest request) {
		TmpFile tmpfile = null;
		BASE64Decoder dec = new BASE64Decoder();
		try {
			tmpfile = TmpFile.createNew("test", ".png", true);
			FileOutputStream fo = new FileOutputStream(tmpfile.getPathName());

			fileContent = fileContent.split(",")[1];
			byte[] bytes = dec.decodeBuffer(fileContent);
			for (int i = 0; i < bytes.length; ++i) {
				if (bytes[i] < 0) {
					bytes[i] += 256;
				}
			}
			fo.write(bytes);
			fo.flush();
			fo.close();
			String ip = "";
			String tmpUrl = "";
			int port;
			String ctxtPath;

			ip = InetAddress.getLocalHost().getHostAddress();
			port = request.getServerPort();
			ctxtPath = request.getContextPath();

			tmpUrl = "http://" + ip + ":" + port + "" + ctxtPath + "/tmp/" + tmpfile.getFileObject().getName();

			imagesMap.put("URL", tmpUrl);
			imagesMap.put("ImageName", tmpUrl.substring(tmpUrl.lastIndexOf("/") + 1, tmpUrl.length()));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private static int colorToRGB(int alpha, int red, int green, int blue) {
		int newPixel = 0;
		newPixel += alpha;
		newPixel = newPixel << 8;
		newPixel += red;
		newPixel = newPixel << 8;
		newPixel += green;
		newPixel = newPixel << 8;
		newPixel += blue;

		return newPixel;
	}

	private byte[] getBarcodeInBytes(String csdocsKey) throws Exception {
		DBUtil dbUtil = null;
		ResultSet rs = null;
		try {
			dbUtil = new DBUtil("CTS");
			// Use the dkey of the current attachment to get the folder id of
			// the correspondence and hence get its barcode.
			/*
			 * String[] splittedUri = super.docUri.toString().split("/"); String
			 * csdocsKey = splittedUri[splittedUri.length - 1];
			 */
			String sql = "select b.dkey from CTS_BARCODE b join csfolder f on b.folder_id = f.dkey join cts_attachment a on a.folder_id = f.dkey join es510..csdocs docs on docs.recordkey = a.dkey where docs.dkey = "
					+ csdocsKey + " order by b.dkey desc";
			rs = dbUtil.execQuery(sql);
			String barcodeKey = "";
			while (rs.next()) {
				barcodeKey = rs.getString("dkey");
				break;
			}

			ESDocAPI[] attachments = ESDocAPI.fromRecord(dbUtil.getDBName(), "CTS_BARCODE", barcodeKey,
					ESDocRevisionRights.RIGHT_VIEW);

			String imgPath = "";
			for (ESDocAPI item : attachments) {
				imgPath = item.getLatestRevision().getFile().getPath();
				break;
			}

			BufferedImage img = ImageIO.read(new File(imgPath));
			BufferedImage bufferedImg = new BufferedImage(220, 150, BufferedImage.TYPE_INT_ARGB);
			Graphics2D graphics = (Graphics2D) bufferedImg.getGraphics();
			graphics.drawImage(img, 0, 0, 220, 150, null);
			graphics.dispose();

			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			ImageIO.write(bufferedImg, "png", baos);
			baos.flush();

			byte[] imageInByte = baos.toByteArray();
			baos.close();

			return imageInByte;
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
	}
//mahmoud
	public ResultVO removeSignaturesFromAttachment(String attachmentId) throws JSONException {
		ResultVO resultVO = new ResultVO();
		DBUtil dbUtil = null;
		ResultSet rs = null;
		PreparedStatement preStm = null;
		
		try {
			// Remove all signature versions
			dbUtil = new DBUtil("dPortal");
			String sql = "delete from csdocs where tablename = 'CTS_ATTACHMENT' and recordkey = ? and description in('Signature','IPAD new revision')";
			preStm = dbUtil.getConnection().prepareStatement(sql);
			preStm.setString(1, attachmentId);
			preStm.executeUpdate();
		
			
			String sql2 = "delete from CSVIEWER_ANNOTS where TYPE = 'SignatureStamp' and ATTACHMENT_ID = ? ";
			preStm = dbUtil.getConnection().prepareStatement(sql2);
			preStm.setString(1, attachmentId);
			preStm.executeUpdate();
		
			String sql3 = "delete from CTS_ATTACHMENTS_SIGNATURE_LOGS where  ATTACHMENT_ID = ? ";
			preStm = dbUtil.getConnection().prepareStatement(sql2);
			preStm.setString(1, attachmentId);
			preStm.executeUpdate();
		
			sql = "select max(dkey) dkey from csdocs where tablename = 'CTS_ATTACHMENT' and recordkey = ?";
			preStm = dbUtil.getConnection().prepareStatement(sql);	
			preStm.setString(1, attachmentId);
			rs = preStm.executeQuery();
			String latestDocWithoutSign = "";
			if (rs.next()) {
				latestDocWithoutSign = rs.getString("dkey");
			}
			DBUtil.closeRS(rs);
			
			// Set the latest version which doesn't have signature as the
			// current version.
			if (!latestDocWithoutSign.isEmpty()) {
			
				sql = "update csdocs set current_version = 'true' where dkey = " + latestDocWithoutSign;
				dbUtil.executeUpdate(sql);
				
				dbUtil.executeUpdate( "update csviewer_annots  set CSDOCID="+latestDocWithoutSign +",docuri='getdocs:///DocMapCSDOCS.dPortal/" + latestDocWithoutSign + "'  where ATTACHMENT_ID = "+attachmentId);
			}
			preStm.close();
			DBUtil.close(dbUtil);
		} catch (Exception ex) {
			ex.printStackTrace();
			resultVO.setErrorMessage("An Internal server error occurs");
			resultVO.setStatus(0);
			return resultVO;
		} finally {
			
			DBUtil.close(dbUtil);
		}
		resultVO.setStatus(1);
		return resultVO;
	}

	// edited by mahmoud build attachment tree just 2 levels
	public List<Map<String, Object>> getFolders(String documentId, String transferId, String sUserCode,
			HttpServletRequest request, String language) throws Exception {

		List<CTSAttachmentStructure> allAttStruct = CTSAttachmentStructure.getAttachmentsStructure();
		boolean Consultants = false;//MOMRAUtils.isDepartmentBelongToMinistryOffice(CurrentCTSPreferences.getUserDepartement());
		boolean Minister = false;//MOMRAUtils.isDepartmentBelongToPrivateMinistryOffice(CurrentCTSPreferences.getCtsUserId());
		boolean secretOffice = false;//MOMRAUtils.isDepartmentBelongToSecretOffice(CurrentCTSPreferences.getCtsUserId());
		boolean generalConsultant = false ;//MOMRAUtils.isDepartmentBelongToGenerealConsultant(CurrentCTSPreferences.getCtsUserId());
		boolean agancy97 = false;//MOMRAUtils.isDepartmentBelongToGAgency97(CurrentCTSPreferences.getCtsUserId());

		List<Map<String, Object>> folders = new ArrayList<Map<String, Object>>();

		for (int i = 0; i < allAttStruct.size(); i++) {
			Map<String, Object> foldersMaps = new HashMap<String, Object>();

			// Consultants folder is only shown to Miniter Office
			CTSAttachmentStructure attachmentStruct = (CTSAttachmentStructure) allAttStruct.get(i);
			Object structureCategory = attachmentStruct.getAttributes().get("CATEGORY_ID");
			CTSDocumentAttachment folderListItemObject = new CTSDocumentAttachment(
					(CTSAttachmentStructure) allAttStruct.get(i));
			if (structureCategory != null) {
				String structureCategoryStr = structureCategory.toString();
				if (structureCategoryStr.equalsIgnoreCase("Consultants")) {
					if (!Consultants) {
						continue;
					}
				}
				if (structureCategoryStr.equalsIgnoreCase("Minister's Office")) {
					if (!Minister) {
						continue;
					}
				}
				if (structureCategoryStr.equalsIgnoreCase("SeretOfficce")) {
					if (!secretOffice) {
						continue;
					}

				}
				if (structureCategoryStr.equalsIgnoreCase("GeneralConsultant")) {
					if (!generalConsultant) {
						continue;
					}
				}
				if (structureCategoryStr.equalsIgnoreCase("Agency97")) {
					if (!agancy97) {
						continue;
					}
				}
			}
			foldersMaps.put("Tag", folderListItemObject.getFolderId());
			foldersMaps.put("Name", folderListItemObject.getName());
			folders.add(foldersMaps);
		}

		for (int i = 0; i < folders.size(); i++) {

			Map<String, Object> folderObj = (Map<String, Object>) folders.get(i);
			String curFolderId = folderObj.get("Tag") == null ? "" : (String) folderObj.get("Tag");
			List<AttachmentTags> allAttTags = new AttachmentTags().getTagsbyFolderID(documentId);
			List<Map<String, Object>> tagList = new ArrayList<Map<String, Object>>();
			for (int j = 0; j < allAttTags.size(); j++) {
				// Don't load consultant attachments if the selected department
				// doesn't belong to Minister Office.
				Map<String, Object> tagListItem = new HashMap<String, Object>();
				AttachmentTags attachmentTag = (AttachmentTags) allAttTags.get(j);
				Object tag = attachmentTag.getAttribute(AttachmentTags.Table.DKEY);
				if (tag != null) {
					String tagStrName = MOMRAUtils.isAttachmentTagBelongToDepartment(tag.toString());
					if (tagStrName.equalsIgnoreCase("3S") || tagStrName.equalsIgnoreCase("4S")) {
						if (tagStrName.equalsIgnoreCase("3S") && !Consultants) {
							continue;
						} else if (tagStrName.equalsIgnoreCase("4S") && !Minister) {
							continue;
						} else if (tagStrName.equalsIgnoreCase("5S") && !secretOffice) {
							continue;
						} else if (tagStrName.equalsIgnoreCase("7S") && !generalConsultant) {
							continue;
						} else if (tagStrName.equalsIgnoreCase("8S") && !agancy97) {
							continue;
						}
					}
				}

				String tagParent = attachmentTag.getAttribute(AttachmentTags.Table.PARENT_DKEY) == null ? ""
						: (String) attachmentTag.getAttribute(AttachmentTags.Table.PARENT_DKEY);
				if (tagParent.equalsIgnoreCase(curFolderId)) {

					tagListItem.put("Tag", (String) attachmentTag.getAttribute("DKEY"));
					tagListItem.put("Name", (String) attachmentTag.getAttribute("TAG_NAME"));
					tagListItem.put("ParentTag", (String) attachmentTag.getAttribute("PARENT_DKEY"));

					// add tagAttachments
					List<Attachment> allAtt = new Attachment().getAttachementByFolderIdOnly(documentId);
					List<AttachmentVO> childrenAttachmentsList = new ArrayList<AttachmentVO>();
					for (int k = 0; k < allAtt.size(); k++) {

						// Don't load consultant attachments if the selected
						// department doesn't belong to Minister Office.

						Attachment attachment = (Attachment) allAtt.get(k);
						Object atttag = attachment.getAttribute("TAG");
						if (atttag != null) {
							String tagStr = atttag.toString();
							String tagStrName = MOMRAUtils.isAttachmentBelongToDepartment(tagStr);
							if (tagStr.equalsIgnoreCase("3S") || tagStrName.equalsIgnoreCase("3S")
									|| tagStr.equalsIgnoreCase("4S") || tagStrName.equalsIgnoreCase("4S")
									|| tagStr.equalsIgnoreCase("5S") || tagStrName.equalsIgnoreCase("5S")
									|| tagStr.equalsIgnoreCase("99S")) {
								if ((tagStr.equalsIgnoreCase("3S") || tagStrName.equalsIgnoreCase("3S"))
										&& !Consultants) {
									continue;
								} else if ((tagStr.equalsIgnoreCase("4S") || tagStrName.equalsIgnoreCase("4S"))
										&& !Minister) {
									continue;
								} else if ((tagStr.equalsIgnoreCase("5S") || tagStrName.equalsIgnoreCase("5S"))
										&& !secretOffice) {
									continue;
								} else if ((tagStr.equalsIgnoreCase("7S") || tagStrName.equalsIgnoreCase("7S"))
										&& !generalConsultant) {
									continue;
								} else if ((tagStr.equalsIgnoreCase("8S") || tagStrName.equalsIgnoreCase("8S"))
										&& !agancy97) {
									continue;
								} else if (tagStr.equalsIgnoreCase("99S")) {
									continue;
								}
							}
							if (tagStr.equalsIgnoreCase((String) tagListItem.get("Tag"))) {

								AttachmentVO attachmentVO = new AttachmentVO();
								attachmentVO
										.setAttachmentId(Integer.parseInt(attachment.getAttribute("DKEY").toString()));
								attachmentVO.setFolderId(attachment.getAttribute("FOLDER_ID").toString());
								attachmentVO.setTransferId(attachment.getAttribute("TRANSFER_ID").toString());
								attachmentVO.setFileName(attachment.getAttribute("ATTACH_NAME").toString());
								attachmentVO
										.setDocId(Integer.parseInt(attachment.getAttribute("FOLDER_ID").toString()));
								childrenAttachmentsList.add(attachmentVO);
							}
						}
					}
					tagListItem.put("AttachmentList", childrenAttachmentsList);
					tagList.add(tagListItem);

					String innerTagList = tagListItem.get("Tag") == null ? "" : (String) tagListItem.get("Tag");
					List<AttachmentTags> allAttTags2 = new AttachmentTags().getTagsbyFolderID(documentId);
					List<Map<String, Object>> tagList2 = new ArrayList<Map<String, Object>>();
					for (int k = 0; k < allAttTags2.size(); k++) {
						// Don't load consultant attachments if the selected
						// department
						// doesn't belong to Minister Office.
						Map<String, Object> tagListItem2 = new HashMap<String, Object>();
						AttachmentTags attachmentTag2 = (AttachmentTags) allAttTags2.get(k);
						Object tag2 = attachmentTag2.getAttribute(AttachmentTags.Table.DKEY);
						if (tag2 != null) {
							String tagStrName2 = MOMRAUtils.isAttachmentTagBelongToDepartment(tag.toString());
							if (tagStrName2.equalsIgnoreCase("3S") || tagStrName2.equalsIgnoreCase("4S")) {
								if (tagStrName2.equalsIgnoreCase("3S") && !Consultants) {
									continue;
								} else if (tagStrName2.equalsIgnoreCase("4S") && !Minister) {
									continue;
								} else if (tagStrName2.equalsIgnoreCase("5S") && !secretOffice) {
									continue;
								} else if (tagStrName2.equalsIgnoreCase("7S") && !generalConsultant) {
									continue;
								} else if (tagStrName2.equalsIgnoreCase("8S") && !agancy97) {
									continue;
								}
							}
						}

						String tagParent2 = attachmentTag2.getAttribute(AttachmentTags.Table.PARENT_DKEY) == null ? ""
								: (String) attachmentTag2.getAttribute(AttachmentTags.Table.PARENT_DKEY);
						if (tagParent2.equalsIgnoreCase(innerTagList)) {

							tagListItem2.put("Tag", (String) attachmentTag2.getAttribute("DKEY"));
							tagListItem2.put("Name", (String) attachmentTag2.getAttribute("TAG_NAME"));
							tagListItem2.put("ParentTag", (String) attachmentTag2.getAttribute("PARENT_DKEY"));

							// add tagAttachments
							List<Attachment> allAtt2 = new Attachment().getAttachementByFolderIdOnly(documentId);
							List<AttachmentVO> childrenAttachmentsList2 = new ArrayList<AttachmentVO>();
							for (int n = 0; n < allAtt.size(); n++) {

								// Don't load consultant attachments if the
								// selected department doesn't belong to
								// Minister Office.

								Attachment attachment2 = (Attachment) allAtt.get(n);
								Object atttag2 = attachment2.getAttribute("TAG");
								if (atttag2 != null) {
									String tagStr2 = atttag2.toString();
									String tagStrName2 = MOMRAUtils.isAttachmentBelongToDepartment(tagStr2);
									if (tagStr2.equalsIgnoreCase("3S") || tagStrName2.equalsIgnoreCase("3S")
											|| tagStr2.equalsIgnoreCase("4S") || tagStrName2.equalsIgnoreCase("4S")
											|| tagStr2.equalsIgnoreCase("5S") || tagStrName2.equalsIgnoreCase("5S")
											|| tagStr2.equalsIgnoreCase("99S")) {
										if ((tagStr2.equalsIgnoreCase("3S") || tagStrName2.equalsIgnoreCase("3S"))
												&& !Consultants) {
											continue;
										} else if ((tagStr2.equalsIgnoreCase("4S")
												|| tagStrName2.equalsIgnoreCase("4S")) && !Minister) {
											continue;
										} else if ((tagStr2.equalsIgnoreCase("5S")
												|| tagStrName2.equalsIgnoreCase("5S")) && !secretOffice) {
											continue;
										} else if ((tagStr2.equalsIgnoreCase("7S")
												|| tagStrName2.equalsIgnoreCase("7S")) && !generalConsultant) {
											continue;
										} else if ((tagStr2.equalsIgnoreCase("8S")
												|| tagStrName2.equalsIgnoreCase("8S")) && !agancy97) {
											continue;
										} else if (tagStr2.equalsIgnoreCase("99S")) {
											continue;
										}
									}
									if (tagStr2.equalsIgnoreCase((String) tagListItem2.get("Tag"))) {

										AttachmentVO attachmentVO = new AttachmentVO();
										attachmentVO.setAttachmentId(
												Integer.parseInt(attachment2.getAttribute("DKEY").toString()));
										attachmentVO.setFolderId(attachment2.getAttribute("FOLDER_ID").toString());
										attachmentVO.setTransferId(attachment2.getAttribute("TRANSFER_ID").toString());
										attachmentVO.setFileName(attachment2.getAttribute("ATTACH_NAME").toString());
										attachmentVO.setDocId(
												Integer.parseInt(attachment2.getAttribute("FOLDER_ID").toString()));
										childrenAttachmentsList2.add(attachmentVO);
									}
								}
							}
							tagListItem2.put("AttachmentList", childrenAttachmentsList2);
							tagList2.add(tagListItem2);
						}
						tagListItem.put("InnerFolders", tagList2);
					}
				}
			}
			List<Attachment> allAtt = new Attachment().getAttachementByFolderIdOnly(documentId);
			List<AttachmentVO> childrenAttachmentsList = new ArrayList<AttachmentVO>();
			for (int k = 0; k < allAtt.size(); k++) {

				// Don't load consultant attachments if the selected department
				// doesn't belong to Minister Office.

				Attachment attachment = (Attachment) allAtt.get(k);
				Object atttag = attachment.getAttribute("TAG");
				if (atttag != null) {
					String tagStr = atttag.toString();
					String tagStrName = MOMRAUtils.isAttachmentBelongToDepartment(tagStr);
					if (tagStr.equalsIgnoreCase("3S") || tagStrName.equalsIgnoreCase("3S")
							|| tagStr.equalsIgnoreCase("4S") || tagStrName.equalsIgnoreCase("4S")
							|| tagStr.equalsIgnoreCase("5S") || tagStrName.equalsIgnoreCase("5S")
							|| tagStr.equalsIgnoreCase("99S")) {
						if ((tagStr.equalsIgnoreCase("3S") || tagStrName.equalsIgnoreCase("3S")) && !Consultants) {
							continue;
						} else if ((tagStr.equalsIgnoreCase("4S") || tagStrName.equalsIgnoreCase("4S")) && !Minister) {
							continue;
						} else if ((tagStr.equalsIgnoreCase("5S") || tagStrName.equalsIgnoreCase("5S"))
								&& !secretOffice) {
							continue;
						} else if ((tagStr.equalsIgnoreCase("7S") || tagStrName.equalsIgnoreCase("7S"))
								&& !generalConsultant) {
							continue;
						} else if ((tagStr.equalsIgnoreCase("8S") || tagStrName.equalsIgnoreCase("8S")) && !agancy97) {
							continue;
						} else if (tagStr.equalsIgnoreCase("99S")) {
							continue;
						}
					}
					if (tagStr.equalsIgnoreCase((String) folderObj.get("Tag"))) {

						AttachmentVO attachmentVO = new AttachmentVO();
						attachmentVO.setAttachmentId(Integer.parseInt(attachment.getAttribute("DKEY").toString()));
						attachmentVO.setFolderId(attachment.getAttribute("FOLDER_ID").toString());
						attachmentVO.setTransferId(attachment.getAttribute("TRANSFER_ID").toString());
						attachmentVO.setFileName(attachment.getAttribute("ATTACH_NAME").toString());
						attachmentVO.setDocId(Integer.parseInt(attachment.getAttribute("FOLDER_ID").toString()));
						childrenAttachmentsList.add(attachmentVO);
					}
				}
			}
			folderObj.put("InnerFolders", tagList);
			folderObj.put("AttachmentList", childrenAttachmentsList);

			// add mainFolders attachments
		}

		return folders;
	}

	public ResultVO changeAttachmentFolder(int attachmentId, String tagId) {
		ResultVO resVO = new ResultVO();
		try {
			String str = "UPDATE CTS_ATTACHMENT SET TAG = '" + tagId + "' where dkey = " + attachmentId;
			SqlTool.execute("CTS", str);
		} catch (Exception e) {
			resVO.setErrorMessage(
					"\u062D\u062F\u062B \u062E\u0637\u0623 \u0623\u062B\u0646\u0627\u0621 \u062A\u0646\u0641\u064A\u0630 \u062C\u0645\u0644\u0629 \u0627\u0644\u062A\u062D\u062F\u064A\u062B");
			resVO.setStatus(2);
		}
		resVO.setStatus(1);
		resVO.setErrorMessage("");
		return resVO;
	}
}
