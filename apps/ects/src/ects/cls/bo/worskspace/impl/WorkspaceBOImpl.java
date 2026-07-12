package ects.cls.bo.worskspace.impl;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.util.Calendar;
import java.util.Date;
//import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import ects.cls.bo.transfer.impl.TransferBOImpl;
import ects.cls.bo.workspace.WorkspaceBO;
import ects.cls.dao.FolderDAO;
import ects.cls.dao.LinkDAO;
import ects.cls.dao.PhysicalAttachmentsDAO;
import ects.cls.dao.TransferDAO;
import ects.cls.followup.FollowUp;
import ects.cls.followup.FollowUpHistory;
import ects.cls.notifications.CTSNotificationsCenter;
import ects.cls.objects.model.CTSTracking;
import ects.cls.vo.correspondence.FolderVO;
import ects.cls.vo.correspondence.LinkVO;
import ects.cls.vo.correspondence.PhysicalAttachmentVO;
import ects.cls.vo.transfer.TransferInsertVO;
import ects.pdfjs.annotations.AnnotationsBO;
import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.MultiValue;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.CTSNonArchivedAttachment;
import es.cls.ctsc.objects.CTSOtherAttachmentTypes;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.FolderLock;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.TransferHistory;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.objects.model.CTSValues;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.ctsc.utilities.PSDUtils;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import services.CTSTemplate;
import services.ReplyTemplate;

public class WorkspaceBOImpl extends BaseDispatcher implements WorkspaceBO 
{
	String token      = StringUtils.EMPTY;
	String transferId = StringUtils.EMPTY;
	String folderId   = StringUtils.EMPTY;
	
	@Override
	protected Element buildDefaultRootElement() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected String getFMRoot() {
		// TODO Auto-generated method stub
		return null;
	}
	
	
	public void cmd_templatesnew() throws IOException, Exception
	{
		// String documentId = getParamS("documentId", "");
		String documentCategory = getParamS("documentCategory", "");
		String istemplate = getParamS("IsTemplate", "");
		processJsonA(CTSTemplate.getTemplatesforATypeNew(documentCategory,istemplate));
	}
	
	public void cmd_gettemplatedetails() throws IOException, Exception {
		
		String attachmentId = getParamS("attachmentId", "");
		
		ReplyTemplate replyTemplate=new ReplyTemplate();
		
		JSONObject mainObj=replyTemplate.getTemplateInfoForAttachment(attachmentId);
		
		
		processJsonO(mainObj);
		
		
	}
	public void cmd_createletterreply() throws IOException, JSONException 
	{

		JSONArray arr = new JSONArray();
		
		try {
		String metadataReq = getParamS("metadata", "");
		String documentCategoryId = getParamS("documentCategoryId", "");
		String templateView = getParamS("templateView", "");
		String documentId = getParamS("documentId", "");
		String transferId = getParamS("transferId", "");
		String folderTemplateId = getParamS("folderTemplateId", "");
		
		
		JSONObject metadataJson = new JSONObject(metadataReq);
		
		Map<String, String> metadata = new HashMap<String, String>();
		
		Hashtable ht=new Hashtable<>();
		
		
		JSONArray mainMetadata = (JSONArray)metadataJson.get("main-section");
	
		for(int i=0; i<mainMetadata.length(); i++)
	    {
	    	JSONObject tableMetadata = mainMetadata.getJSONObject(i);
	    	
	    	String code = tableMetadata.getString("id");
	    	String value = !tableMetadata.isNull("value")?tableMetadata.getString("value"):"";
	    	ht.put(code, value);
	    	metadata.put(code, value);
	    }
	
		ReplyTemplate replyTemplate=new ReplyTemplate();
	
		org.json.JSONObject objj=replyTemplate.generateletterReply(ht,documentCategoryId,templateView,documentId,transferId,folderTemplateId,params);
	
		processJsonO(objj);
		
		} catch (Exception e) {
			e.printStackTrace();
			processJsonA(arr.put("failed"));
		}
	}
	
	public void cmd_createletter() throws IOException, JSONException 
	{
		JSONArray arr = new JSONArray();
		
		try {
			String metadataReq = getParamS("metadata", "");
			String documentCategoryId = getParamS("documentCategoryId", "");
			String templateView = getParamS("templateView", "");
			String documentId = getParamS("documentId", "");
			String transferId = getParamS("transferId", "");
			String folderTemplateId = getParamS("folderTemplateId", "");
			
			
			JSONObject metadataJson = new JSONObject(metadataReq);
			
			Map<String, String> metadata = new HashMap<String, String>();
			
			Hashtable ht=new Hashtable<>();
			
			
			JSONArray mainMetadata = (JSONArray)metadataJson.get("main-section");
			
			for(int i=0; i<mainMetadata.length(); i++)
			{
				JSONObject tableMetadata = mainMetadata.getJSONObject(i);
				
				String code = tableMetadata.getString("id");
				String value = !tableMetadata.isNull("value")?tableMetadata.getString("value"):"";
				ht.put(code, value);
				metadata.put(code, value);
			}
			
			ReplyTemplate replyTemplate=new ReplyTemplate();
			
			org.json.JSONObject objj=replyTemplate.generateLetter(ht,documentCategoryId,templateView,documentId,transferId,folderTemplateId,params);
			
			processJsonO(objj);
			
		} catch (Exception e) {
			e.printStackTrace();
			processJsonA(arr.put("failed"));
		}
	}
	
	
	public void cmd_templatesiew() throws Exception 
	{

		String viewName = getParamS("viewName", "");
		String documentCategory = getParamS("documentCategory", "");
		String cts_folder_template_id = getParamS("cts_folder_template_id", "");
		
		ReplyTemplate replyTemplate = new ReplyTemplate();
		Map<String, String> templateMap = replyTemplate.getTemplate(viewName, documentCategory,cts_folder_template_id);
		
		JSONObject jsonObject =new JSONObject(templateMap);
		processJsonO(jsonObject);

	}
	
	public void cmd_rejecttransfers()throws Exception
	{
		String transferIds = getParamS("transferIds","");
		String rejectReason = getParamS("rejectReason","");
		JSONArray transferId = new JSONArray(transferIds);
		DBUtil db  = null;
		try
		{
			db = new DBUtil("CTS");
			db.setAutoCommit(false);
			for (int i = 0 ; i<transferId.length();i++)
			{
				
				int dkey     = Integer.valueOf(transferId.getString(i));
				HashMap<String, Object> hash = new HashMap<>();
				TransferDAO dao = new TransferDAO(db);
				boolean  success  = dao.getTransferDetails(hash, dkey);
				if(success)
				{
					TransferInsertVO theNVO = prepareRejectionObject(hash,true);
					theNVO.setPARENT_TRANSFER(dkey+"");
					//theNVO.setREJECTION_REASON(rejectReason);
					List<TransferInsertVO> a = new ArrayList();
					a.add(theNVO);
					dao.createOneTransfers(a);
					TransferInsertVO theVO = new TransferInsertVO(); 
					theVO.setREJECTED(1);
					theVO.setTRANSFER_STATUS("Closed");
					theVO.setREJECTION_REASON(rejectReason);
					dao.updateOneTransfers(theVO, dkey);
				}
				//int newTransferId = replyToUsersRejection(dkey,rejectReason);
				//updateCurrentTransfer(Integer.valueOf(dkey),newTransferId);
				//callAuditTrail("", dkey, "", "", "", "cmd_rejecttransfers");
			}
			
			processJsonA(new JSONArray());
		}
		catch(Exception e)
		{
			db.getConnection().rollback();
			db.setAutoCommit(true);
			throw new Exception();
		}
		finally
		{
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
		
	}
	
	public void cmd_replytouser()throws Exception
	{
		String transferIds = getParamS("transferIds","");
		String replyComment = getParamS("replyComment","");
		DBUtil db  = null;
		try
		{
			db = new DBUtil("CTS");
			db.setAutoCommit(false);
			int dkey     = Integer.valueOf(transferIds);
			HashMap<String, Object> hash = new HashMap<>();
			TransferDAO dao = new TransferDAO(db);
			boolean  success  = dao.getTransferDetails(hash, dkey);
			if(success)
			{
				TransferInsertVO theNVO = prepareRejectionObject(hash,false);
				theNVO.setREJECTED(0);
				theNVO.setPARENT_TRANSFER(dkey+"");
				theNVO.setTRANSFER_SUBJECT(replyComment);
				List<TransferInsertVO> a = new ArrayList();
				a.add(theNVO);
				dao.createOneTransfers(a);
				TransferInsertVO theVO = new TransferInsertVO(); 
				theVO.setTRANSFER_STATUS("Closed");
				dao.updateOneTransfers(theVO, dkey);
			}
			//int newTransferId = replyToUsersRejection(dkey,rejectReason);
			//updateCurrentTransfer(Integer.valueOf(dkey),newTransferId);
			//callAuditTrail("", dkey, "", "", "", "cmd_rejecttransfers");
			
			processJsonA(new JSONArray());
		}
		catch(Exception e)
		{
			db.getConnection().rollback();
			db.setAutoCommit(true);
			throw new Exception();
		}
		finally
		{
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
		
	}
	
	public TransferInsertVO prepareRejectionObject(HashMap<String, Object> theVO,boolean comingfromReject) throws Exception { 		
		TransferInsertVO theNVO = new TransferInsertVO(); 		
		System.out.println("WorkspaceBOImpl - prepareRejectionObject - IS_MIGRATED : "+theVO.get("IS_MIGRATED"));			
		theNVO.setTRANSFER_FROM(CurrentESSession.getUserCode());
		theNVO.setTRANSFER_FROM_DEPT(CurrentESSession.getAttributeString("ctsDepartment", ""));
		theNVO.setTRANSFER_FROM_ID(Integer.valueOf(CurrentESSession.getAttributeString("userkey", "")));
		theNVO.setTRANSFER_FROM_DEPT_ID(Integer.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", "")));
		theNVO.setTRANSFER_FROM_BRANCH_ID(Integer.valueOf(CurrentESSession.getAttributeString("branch_id", "")));
		
		if( (comingfromReject && theVO.get("IS_MIGRATED") !=null)  ) { 			
			theNVO.setTRANSFER_TO_DEPT("1308");
			theNVO.setTRANSFER_TO_DEPT_ID(1308);
			theNVO.setTRANSFER_TO_BRANCH_ID(1);
		
		}else {			
			theNVO.setTRANSFER_TO((String)theVO.get("TRANSFER_FROM"));
			theNVO.setTRANSFER_TO_ID((String)theVO.get("TRANSFER_FROM_ID"));
			theNVO.setTRANSFER_TO_DEPT((String) theVO.get("TRANSFER_FROM_DEPT"));
			theNVO.setTRANSFER_TO_DEPT_ID(Integer.valueOf((String) theVO.get("TRANSFER_FROM_DEPT_ID")) );
			theNVO.setTRANSFER_TO_BRANCH_ID(Integer.valueOf( (String)theVO.get("TRANSFER_FROM_BRANCH_ID")));			
		}		
		
		theNVO.setTRANSFER_BY(CurrentESSession.getUserCode());
		
		theNVO.setISEXTERNAL(Integer.valueOf((String)theVO.get("ISEXTERNAL")));
		theNVO.setIS_ELECTRONIC((String)theVO.get("IS_ELECTRONIC"));
		theNVO.setTRANSFER_TYPE((String)theVO.get("TRANSFER_TYPE"));
		
		 DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
		 Calendar cal = Calendar.getInstance();
		 Date sysdate = new Date(cal.getTimeInMillis());
		 String hijri_date = PSDManager.getHijriDate(sysdate, "dd-mm-yyyy");
		 theNVO.setTRANSFER_TIME(dateFormat.format(cal.getTime()));
		 theNVO.setTRANSFER_HIJRI_DATE(hijri_date);
		 theNVO.setHIJRI_YEAR(Integer.valueOf(hijri_date.substring(hijri_date.lastIndexOf("-")+1,hijri_date.length())));
		 theNVO.setIS_NEW("1");
		 theNVO.setTRANSFER_STATUS((String)theVO.get("TRANSFER_STATUS"));
		 theNVO.setTRANSFER_PURPOSE((String)theVO.get("TRANSFER_PURPOSE"));
		 theNVO.setTRANSFER_PRIORITY((String)theVO.get("TRANSFER_PRIORITY"));
		 theNVO.setREJECTED(0);
		 theNVO.setFOLDER_ID(Integer.valueOf((String) theVO.get("FOLDER_ID")));
		 if(theVO.get("DUEDATE")!=null) {
		 SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
		 theNVO.setDUEDATE(new java.sql.Date(dateFormat2.parse((String) theVO.get("DUEDATE")).getTime()));
		 }
		 return theNVO;
	}
	
	
	public void cmd_gettransferbyid() throws Exception {
		String language = CurrentESSession.getPreferedUserLanguage().toUpperCase();
		token = getParamS("token", "");
		transferId = getParamS("transferId", "");
		folderId = getParamS("documentId", "");
		String documentCatgeory = getParamS("documentCatgeory", "");
		if ("".equals(documentCatgeory)) {
			documentCatgeory = "Internal";
		}
		org.json.JSONArray jArray = new org.json.JSONArray();
		TransferBOImpl transferService=new TransferBOImpl();
		jArray=transferService.getTransferandFolderObjectsforTransfer(folderId,transferId, documentCatgeory, language);
				processJsonA(jArray);
			
		
	}
	
	
	public void cmd_getattachmentdetailsbydocumentid() throws Exception {
		token = getParamS("token", "");
		String documentId = getParamS("documentId", "");
		String transferId = getParamS("transferId", "");
		org.json.JSONObject jsonObject = new org.json.JSONObject();
		DBUtil db  = null;
		ResultSet res = null;
		ResultSet res2 = null;
		String attachmentId ="";
		String approvalStatus ="";
		String serial ="";
		String isApproveRequired ="false";
		String itemId="";
		PreparedStatement pre = null;

		String transfersQuery = null;
		PreparedStatement transfersSt = null;
		ResultSet transfersRes = null;
		ArrayList<String> transfersIdsArray = new ArrayList<>();
		String transfersIds = null;
		try
		{
			db = new DBUtil("CTS");
			
			if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				transfersQuery = "WITH RESULT (DKEY, PARENT_TRANSFER) AS ( " + 
								 "SELECT DKEY, PARENT_TRANSFER FROM CTS_TRANSFER WHERE DKEY = ? " +
								 "UNION ALL " +
								 "SELECT T.DKEY, T.PARENT_TRANSFER FROM CTS_TRANSFER AS T JOIN RESULT ON RESULT.PARENT_TRANSFER = T.DKEY ) " +
								 "SELECT * FROM RESULT ";
		
				transfersSt = db.getConnection().prepareStatement(transfersQuery.toString());
				transfersSt.setString(1, transferId);
				transfersRes = transfersSt.executeQuery();
				
				while(transfersRes.next()) {
					transfersIdsArray.add(transfersRes.getString("DKEY"));
				}
				
				transfersIds = String.join(",", transfersIdsArray);
				
				String query = "select top 1 dkey,APPROVAL_STATUS,SERIAL FROM CTS_ATTACHMENT WHERE TAG <> '99S'  and FOLDER_ID= ? AND TRANSFER_ID IN (" + transfersIds + ") and exists (select 1 from csfolder where folder_id = ? ) order by document_category_id, dkey desc ";
				pre = db.getConnection().prepareStatement(query);
				pre.setString(1, documentId);
				pre.setString(2, documentId);
			}
			else {				
				String query = "select dkey,APPROVAL_STATUS,SERIAL from (select dkey,APPROVAL_STATUS,SERIAL FROM CTS_ATTACHMENT WHERE TAG <> '99S'  and FOLDER_ID= ? AND TRANSFER_ID IN (SELECT DKEY FROM   CTS_TRANSFER START WITH dkey = ? CONNECT BY PRIOR PARENT_TRANSFER = DKEY) and exists (select 1 from csfolder where folder_id = ? ) order by document_category_id, dkey desc nulls last) where rownum = 1";
				pre = db.getConnection().prepareStatement(query);
				pre.setString(1, documentId);
				pre.setString(2, transferId);
				pre.setString(3, documentId);
				
			}
			res = pre.executeQuery();
			
			
		
			while(res.next())
			{
				attachmentId = res.getString("DKEY");
				approvalStatus = res.getString("APPROVAL_STATUS");
				serial = res.getString("SERIAL");
			}
			DBUtil.closeRS(res);
			if(attachmentId != null && !attachmentId.isEmpty()) {
				CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
				String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
				res2 = db.execQuery("SELECT MAX(DKEY) as itemId FROM "+portalSchema+".CSDOCS WHERE TABLENAME = 'CTS_ATTACHMENT' AND CURRENT_VERSION = 'true' AND RECORDKEY='" + attachmentId + "'");
				while(res2.next())
				{
					itemId = res2.getString("itemId");
				}
				DBUtil.closeRS(res2);
			}
			
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			DBUtil.closePrepareStatement(pre);
			DBUtil.closeRS(res);
			DBUtil.closeRS(res2);
			DBUtil.close(db);
		}
			
		if(serial!=null && !serial.isEmpty() && (approvalStatus==null || (approvalStatus !=null && approvalStatus.equals("false")))){
				isApproveRequired="true";
			}
			
			jsonObject.put("itemId", itemId);			
			jsonObject.put("attachmentId", attachmentId);
			jsonObject.put("isApproveRequired", isApproveRequired);
			processJsonO(jsonObject);
	}
	
	
	
	public void cmd_getattachmentdetailsbyattachmentid() throws Exception {
		token = getParamS("token", "");
		String attachmentIds = getParamS("attachmentId", "");
		org.json.JSONObject jsonObject = new org.json.JSONObject();
		
	//	String attachmentId = SqlTool.selectOneString("CTS", "SELECT MAX(DKEY) FROM CTS_ATTACHMENT WHERE FOLDER_ID='" + documentId + "'");
		if(attachmentIds != null) {
			 int attachmentId=0;
             if(attachmentIds!=null && !attachmentIds.isEmpty()){
            	 attachmentId=Integer.parseInt(attachmentIds);
               }
			String itemId = SqlTool.selectOneString("dPortal", "SELECT MAX(DKEY)  FROM CSDOCS WHERE TABLENAME = 'CTS_ATTACHMENT' AND CURRENT_VERSION = 'true' AND RECORDKEY='" + attachmentId + "'");
			jsonObject.put("itemId", itemId);
			jsonObject.put("attachmentId", attachmentId);
		}
		else {
			jsonObject.put("itemId", "");			
			jsonObject.put("attachmentId", "");
		}
		processJsonO(jsonObject);
	}
	
	public void cmd_recalltransfer() throws Exception {
		try {
			token = getParamS("token", "");
			folderId = getParamS("documentId", "");
			transferId = getParamS("transferId", "");
			Transfer transfer = new Transfer(transferId);
			String parentTransfer = transfer.getParentID();
			if (transfer.getType().equals("TO") ) 
			{
				List<Transfer> transf = transfer.getTransferChildren(parentTransfer);
				if (transf.size() >= 1) {
					for (int i = 0; i < transf.size(); i++) {
						Transfer tr = (Transfer) transf.get(i);
						transfer.updateStatus(tr.getID(), "Withdrawn");
					}
				}
				
				if(new Transfer(parentTransfer).getParentID().equalsIgnoreCase("-1")) {
					transfer.updateStatus(parentTransfer, "Created");
				}else {
					transfer.updateStatus(parentTransfer, "Inbox");
				}
			}
			else
			{
				transfer.updateStatus(transferId, "Withdrawn");
				Transfer parentTransferObj = new Transfer(parentTransfer);
				// Reopen the parent transfer just in case it was CC
				if(parentTransferObj.getAttribute("TRANSFER_TYPE").equals("CC")) {
					transfer.updateStatus(parentTransfer, "Inbox");
				}
			}
			//handleNotifications(folderId);
			processString("true");
			SqlTool.execute("CTS", "update CSFOLDER set IS_ARCHIVED = null where dkey=" + folderId);
		} catch (Exception e) {
			System.out.println("Failed to recall transfer " + transferId + " due to the following error: " + e.getMessage());
		}
	}
	
	private void deleteTransfer(Transfer t) throws Exception {
		Attachment attachment = new Attachment();
		TransferHistory transferHistory = new TransferHistory();
		List<Attachment> attRec = attachment.getAttachementRecByTransfer(folderId, t.getID());
		for (int j = 0; j < attRec.size(); j++) {
			Attachment a = new Attachment();
			a = (Attachment) attRec.get(j);
			a.deleteAttachedFiles();
			a.delete();
		}
		transferHistory.deleteParentTranferHistory(t.getID());
		t.delete();
	}
	
	

	public void cmd_deleteattachement() throws Exception {
		String attachmentID = getParamS("attachmentId", "");
		DBUtil db =null;
		PreparedStatement  pupd = null;
		try {
			db = new DBUtil("CTS");
			DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
			Date 	date = new Date();
			String delete = dateFormat.format(date);
			java.sql.Date dated= new java.sql.Date(CTSUtilities.converStringDate(delete).getTime());
			String SqlUpdate = "UPDATE CTS_ATTACHMENT set TAG = '99S' , DELETED_BY  = '"+CurrentESSession.getUserCode()+"', DELETED_DATE = ? WHERE DKEY = ? ";
			pupd = db.getConnection().prepareStatement(SqlUpdate); 
			pupd.setDate(1, dated);
			pupd.setString(2, attachmentID);
			pupd.execute();
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		finally
		{
			DBUtil.closePrepareStatement(pupd);
			DBUtil.close(db);
		}
		processJsonO(new org.json.JSONObject());
	}
	
	
	public void cmd_compeletcorrespondence() throws Exception {
		token = getParamS("token", "");
		
		String transferIds = getParamS("transferIds","");
		String folderIds = getParamS("documentIds","");

		JSONArray transferIdArray = new JSONArray(transferIds);
		JSONArray folderIdArray = new JSONArray(folderIds);
		
		String note = getParamS("note", "");
		String delegatedUserGctId = getParamS("delegatedUserGctId", "");
		DBUtil db = null;
		try
		{
			
			db = new DBUtil("CTS");
			db.setAutoCommit(false);
			
			TransferDAO transferDao = new TransferDAO(db);
			FolderDAO folderDao = new FolderDAO(db);
			for (int i = 0 ; i<transferIdArray.length();i++)
			{
				folderId=folderIdArray.getString(i);
				transferId=transferIdArray.getString(i);
				Transfer transfer = new Transfer(transferId);
				if ((!delegatedUserGctId.equals("")) && (!delegatedUserGctId.equals("0"))) 
				{
					String userId = String.valueOf(new UserAPI(delegatedUserGctId).getUser().getUserID());
					transfer.changeStatus("Closed", note, userId);
				} 
				else 
				{
					java.sql.Date date = new java.sql.Date(Calendar.getInstance().getTime().getTime());
					TransferInsertVO theVO = new TransferInsertVO();
					theVO.setTRANSFER_STATUS("Closed");
					theVO.setCLOSE_REASON(note);
					theVO.setCLOSEDBY_ID(token);
					theVO.setCLOSED_DATE(date);
					
					transferDao.updateOneTransfers(theVO, Integer.valueOf(transferId));
				}
				if("TO".equals(transfer.getType()))
				{
					FolderVO theVO = new FolderVO();
					theVO.setSTATUS("Closed");
					boolean result = folderDao.updateOneFolder(theVO, Integer.valueOf(folderId));
				}
			
				processJsonO(new org.json.JSONObject());
			}
		}
		catch(Exception e) {
			e.printStackTrace();
			db.getConnection().rollback();
			db.setAutoCommit(true);
			throw new Exception();
		}
		finally 
		{
			
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
	}
	
	public void cmd_createdraftcorrespondence() throws Exception {
		token = getParamS("token", "");
		folderId = getParamS("folderId", "");
		transferId = getParamS("transferId", "");
		String categoryName=getParamS("categoryName", "");
		String createCorrespondenceType=getParamS("createCorrespondenceType", "");
		//String moveAttachments = getParamS("moveAttachments", "");
		String delegatedUserGctId = getParamS("delegatedUserGctId", "");
		int newFolderId = 0;
		JSONObject jsonRet = null;
		DBUtil db  = null;
		ResultSet rs = null;
		String sql = null;
		String AttachSelected = getParamS("AttachSelected", "");
		JSONArray jsonAttachSelected = new JSONArray(AttachSelected);
		try {
			db = new DBUtil("CTS");
			db.setAutoCommit(false);
			
			jsonRet = new JSONObject();

			FolderDAO folderDao = new FolderDAO(db);
			TransferDAO transferDao = new TransferDAO(db);
			LinkDAO linkDao = new LinkDAO(db);
			
			// close old transfer
			TransferInsertVO theVO = new TransferInsertVO();
			theVO.setTRANSFER_STATUS("Closed");
			theVO.setTRANSFER_NOTE("Create "+createCorrespondenceType+" From "+categoryName);
			theVO.setCLOSEDBY_ID(token);
			transferDao.updateOneTransfers(theVO, Integer.valueOf(transferId));
			
			// create draft correspondence
			FolderVO folder = prepareDraftCorrespondence(folderId, delegatedUserGctId, folderDao,createCorrespondenceType);
			newFolderId = folderDao.createOneFolder(folder);
			
			// Increment copy_count of original document
			FolderVO originalDocument = new FolderVO();
			
			String[] splitReferenceNumber = folder.getREFERENCE_NUMBER().split("/");
			String newCopyCount = splitReferenceNumber[splitReferenceNumber.length-1];
			
			originalDocument.setCOPY_COUNT(Integer.valueOf(newCopyCount));
			folderDao.updateOneFolder(originalDocument, folder.getORIGINAL_DOCUMENT());
			
			// link between the old and new documents
			LinkVO linkVO = new LinkVO();
			linkVO.setFOLDER_ID(String.valueOf(newFolderId));
			linkVO.setLINKED_FOLDER_ID(folderId);
			linkVO.setISLINKED("1");
			linkVO.setLINKED_FOLDER_TYPE("2");
			linkVO.setLINKED_BY(CurrentESSession.getUserCode());
			int newLinkId = linkDao.createOneLink(linkVO);
			
			TransferInsertVO transferVO = new TransferInsertVO();
			DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
			Calendar cal = Calendar.getInstance();
			java.util.Date sysdate = new java.util.Date();
			
			transferVO.setFOLDER_ID(newFolderId);			
			
			transferVO.setTRANSFER_TIME(dateFormat.format(cal.getTime()));
			String HijriDate = PSDManager.getHijriDate(sysdate, "dd-mm-yyyy");
			transferVO.setTRANSFER_HIJRI_DATE(HijriDate);
			transferVO.setHIJRI_YEAR(Integer.valueOf(HijriDate.substring(HijriDate.lastIndexOf("-")+1,HijriDate.length())));
			transferVO.setTRANSFER_PRIORITY("1");
			transferVO.setTRANSFER_TYPE("TO");
			transferVO.setTRANSFER_BY(CurrentESSession.getUserCode());
			transferVO.setISEXTERNAL(0);
			transferVO.setISCONTACT(1);
			transferVO.setTRANSFER_FROM_ID(Integer.valueOf(CurrentESSession.getAttributeString("userkey", "")));
			transferVO.setTRANSFER_TO_ID(Integer.valueOf(CurrentESSession.getAttributeString("userkey", ""))+"");
			transferVO.setTRANSFER_FROM_BRANCH_ID(Integer.valueOf(CurrentESSession.getAttributeString("branch_id", "")));
			transferVO.setTRANSFER_TO_BRANCH_ID(Integer.valueOf(CurrentESSession.getAttributeString("branch_id", "")));
			
			transferVO.setIS_NEW("1");
			transferVO.setTRANSFER_FROM(CurrentESSession.getUserCode());
			transferVO.setTRANSFER_FROM_DEPT(CurrentCTSPreferences.getUserDepartement());
			transferVO.setTRANSFER_TO_DEPT_ID(Integer.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", "")));
			transferVO.setTRANSFER_FROM_DEPT_ID(Integer.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", "")));
			transferVO.setTRANSFER_SUBJECT(folder.getLABEL());
			transferVO.setTRANSFER_STATUS("Created");
			
			System.out.println("year : "+transferVO.getHIJRI_YEAR());
			System.out.println("from : "+transferVO.getTRANSFER_FROM_BRANCH_ID());
			System.out.println("to : "+transferVO.getTRANSFER_TO_BRANCH_ID());
			
			List<TransferInsertVO> transfers = new ArrayList<>();
			transfers.add(transferVO);
			int newTransferId = transferDao.createOneTransfers(transfers);
			
			db.commit();
			db.setAutoCommit(true);
			
	    	// add attachments
			
			
			if(jsonAttachSelected.length()>0){
				Hashtable<String, Object> allparams = new Hashtable<String, Object>();
    			String cuID = CurrentESSession.getAttributeString("userkey", "");
    			allparams.put("CTS_ATTACHMENT_TAG" + "." + "TAG_NAME", "Old Attachments");
    			allparams.put("CTS_ATTACHMENT_TAG" + "." + "PARENT_DKEY", "2S");
    			allparams.put("CTS_ATTACHMENT_TAG" + "." + "FOLDER_ID", newFolderId);
    			allparams.put("CTS_ATTACHMENT_TAG" + "." + "ADDED_BY", cuID);

    			es.cls.core.db.Record record = new es.cls.core.db.Record("CTS", "CTS_ATTACHMENT_TAG");
    			record.addRecord(allparams, new es.cls.core.db.UpdateLinksAndFT());

    			record.execute(new es.cls.core.db.UpdateLinksAndFT());

			}
			for(int i=0; i< jsonAttachSelected.length(); i++)
			{
				org.json.JSONObject obj = jsonAttachSelected.getJSONObject(i);
				String csDocId = obj.getString("csDocId");
				String attachId = obj.getString("id");
				String tag = obj.getString("tag");
				String attTransferId = obj.getString("transferId");
				String attName = obj.getString("name");
				
				Attachment a = new Attachment();
				
				a.setAttribute(Attachment.Table.FOLDERID, newFolderId);
				if (attTransferId == "0") {
					a.setAttribute(Attachment.Table.TRANSFERID, "");
				} else {
					a.setAttribute(Attachment.Table.TRANSFERID, newTransferId);
				}

				a.setAttribute(Attachment.Table.TAG, tag);
				a.setAttribute(Attachment.Table.ATTACH_NAME, attName);
				String attachType = "";
				if (tag.equalsIgnoreCase("1S")) {
					attachType = "C";
				} else {
					attachType = "A";
				}
				a.setAttribute(Attachment.Table.ATTACH_TYPE, attachType);

				a.save();
				ESDocAPI esdoc = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+csDocId+"");
				String sourceuri = esdoc.getLatestRevision().getDocURI().toString();
				ESDocParams edp = new ESDocParams(sourceuri);
				a.attach(edp);
				
				
			}
			
	/*    	if(moveAttachments.equalsIgnoreCase("true")) {
	    		Attachment att = new Attachment();
	    		List<Attachment> attRec = att.getAttachementByFoldIdOnly(folderId);

	    		if (attRec.size() > 0) {
	    			Hashtable<String, Object> allparams = new Hashtable<String, Object>();
	    			String cuID = CurrentESSession.getAttributeString("userkey", "");
	    			allparams.put("CTS_ATTACHMENT_TAG" + "." + "TAG_NAME", "Old Attachments");
	    			allparams.put("CTS_ATTACHMENT_TAG" + "." + "PARENT_DKEY", "2S");
	    			allparams.put("CTS_ATTACHMENT_TAG" + "." + "FOLDER_ID", newFolderId);
	    			allparams.put("CTS_ATTACHMENT_TAG" + "." + "ADDED_BY", cuID);

	    			es.cls.core.db.Record record = new es.cls.core.db.Record("CTS", "CTS_ATTACHMENT_TAG");
	    			record.addRecord(allparams, new es.cls.core.db.UpdateLinksAndFT());

	    			record.execute(new es.cls.core.db.UpdateLinksAndFT());

	    			for (int i = 0; i < attRec.size(); i++) {
	    				Attachment a = new Attachment();

	    				a.setAttribute(Attachment.Table.FOLDERID, newFolderId);
	    				if (attRec.get(i).getAttribute(Attachment.Table.TRANSFERID) == "") {
	    					a.setAttribute(Attachment.Table.TRANSFERID, "");
	    				} else {
	    					a.setAttribute(Attachment.Table.TRANSFERID, newTransferId);
	    				}

	    				a.setAttribute(Attachment.Table.TAG, attRec.get(i).getAttribute(Attachment.Table.TAG).toString());
	    				a.setAttribute(Attachment.Table.ATTACH_NAME, attRec.get(i).getAttribute(Attachment.Table.ATTACH_NAME));
	    				String attachType = "";
	    				if (attRec.get(i).getAttribute(Attachment.Table.TAG).toString().equalsIgnoreCase("1S")) {
							attachType = "C";
						} else {
							attachType = "A";
						}
	    				a.setAttribute(Attachment.Table.ATTACH_TYPE, attachType);

	    				a.save();

	    				ESDocAPI[] docApi = attRec.get(i).getAttachedFiles();
	    				String sourceuri = docApi[0].getLatestRevision().getDocURI().toString();
	    				ESDocParams edp = new ESDocParams(sourceuri);
	    				a.attach(edp);
	    			}
				}
	    	}*/
	    	
	    	// add extraMeta data
	    	
		    sql = "select * from CTS_PERSONS where folder_id = " + Integer.valueOf(folderId);
			rs = db.execQuery(sql);
			
			if(rs != null){
				
				Record personsRecords = new Record("CTS", "CTS_PERSONS");
				
				while(rs.next()){
										
					Hashtable<String, Object> recordMetadata = new Hashtable<String, Object>();
					recordMetadata.put("FOLDER_ID", newFolderId);
					recordMetadata.put("CITIZEN_ID", rs.getString("CITIZEN_ID"));
					personsRecords.addRecord(recordMetadata, new UpdateLinksAndFT());
				}
				
				personsRecords.execute(new UpdateLinksAndFT());
			}

			
	    	
			jsonRet.put("transferId", newTransferId);
			jsonRet.put("documentId", newFolderId);
			String language = CurrentESSession.getPreferedUserLanguage().toUpperCase();
		//	jsonRet.put("FolderView", "CSFOLDER_OUTGOING_" + language + "2");
			
			//gazar for add archieve which convert to outgoing.
			TransferBOImpl transferBO = new TransferBOImpl();
	        transferBO.archiveOldClosedTransfers(folderId);
			
			processJsonO(jsonRet);
			
		}
		catch(Exception e) {
			e.printStackTrace();
			db.getConnection().rollback();
			db.setAutoCommit(true);
			throw new Exception();
		}
		finally {
			
			if(rs != null)
				DBUtil.closeRS(rs);
			
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
	}
	
	private FolderVO prepareDraftCorrespondence(String folderId, String delegatedUserGctId, FolderDAO dao,String createCorrespondenceType) throws Exception {
	    String source = "";
	    String target = "";
	    String sender = "";
	    String receiver = "";
	    String carbonCopy = "";
	    String serviceType = "";
	    String dueDate = "";
	    int serviceId = 0;
	    int senderId = 0;
	    int receiverId = 0;
	    int year = 0;
	    
		FolderVO folder = new FolderVO();
		HashMap<String, Object> cls = new HashMap<>();
		
		dao.getFolderDetails(cls, Integer.valueOf(folderId));
		
		if (cls.get("SOURCE") != null) {
    		source = cls.get("SOURCE").toString();
    	}
    	if (cls.get("TARGET") != null) {
    		target = cls.get("TARGET").toString();
    	}
    	if (cls.get("SENDER") != null) {
    		sender = cls.get("SENDER").toString();
    		senderId = Integer.parseInt(sender);
    	}
    	if (cls.get("RECEIVER") != null) {
    		receiver = cls.get("RECEIVER").toString();
    		receiverId = Integer.parseInt(receiver);
    	}
    	if (cls.get("FOLDER_DUEDATE") != null) {
    		dueDate = cls.get("FOLDER_DUEDATE").toString();
    	}
    	if (cls.get("SERVICE_TYPE") != null) {
    		serviceType = cls.get("SERVICE_TYPE").toString();
    		serviceId = Integer.parseInt(serviceType);
    	}
    	
    	if(cls.get("YEAR") != null){
    		year = Integer.parseInt(cls.get("YEAR").toString());
    	}
    	
    	if(cls.get("DECISION_REFERENCE_NUMBER") != null)
    	{
    		folder.setDECISION_REFERENCE_NUMBER(cls.get("DECISION_REFERENCE_NUMBER").toString());
    	}
    	if(cls.get("CCINTERNAL") != null)
    	{
    		folder.setCCInternal(cls.get("CCINTERNAL").toString());
    	}
    	
    	String linkedReferenceNumber = cls.get("REFERENCE_NUMBER").toString();
    	int copyCount = 0;
    	String originalDocument = null;
    	if(cls.get("ORIGINAL_DOCUMENT") != null)
    	{
    		originalDocument = String.valueOf(cls.get("ORIGINAL_DOCUMENT"));
    		// Get the copy count of the original document
    		HashMap<String, Object> originalDocMetadata = new HashMap<String, Object>();
    		dao.getFolderDetails(originalDocMetadata, Integer.valueOf(originalDocument));
    		
    		copyCount = Integer.valueOf(originalDocMetadata.get("COPY_COUNT").toString());
    		linkedReferenceNumber = originalDocMetadata.get("REFERENCE_NUMBER").toString();
    	}
    	else
    	{
    		originalDocument = folderId;
    	}
    	
    	String referenceNumber = linkedReferenceNumber + "/" + (++copyCount);
    	
    	folder.setREFERENCE_NUMBER(referenceNumber);
    	folder.setORIGINAL_DOCUMENT(Integer.valueOf(originalDocument));
        folder.setTYPE(createCorrespondenceType);
        if(createCorrespondenceType.equals("Outgoing")){
        	folder.setSOURCE(target);
        	if(cls.get("TYPE") != null && cls.get("TYPE").toString().equals("Incoming")) {
        		folder.setTARGET(source);    		
        	}
        }else {
        	folder.setSOURCE(CurrentESSession.getAttributeString("ctsDepartmentID", ""));
        	if(createCorrespondenceType.equals("Internal")){
        		folder.setTARGET(CurrentESSession.getAttributeString("ctsDepartmentID", ""));	
        	}
        }
    	
    	folder.setSENDER(receiverId == 0 ? "" : String.valueOf(receiverId));
    	folder.setRECEIVER(senderId == 0 ? "" : String.valueOf(senderId));
        folder.setCARBON_COPY(carbonCopy);
        folder.setLABEL(cls.get("LABEL").toString());
        folder.setSTATUS("Created");
        folder.setPRIVACY(cls.get("PRIVACY").toString());
        folder.setPRIORITY(cls.get("PRIORITY").toString());
        folder.setFOLDER_DUEDATE(dueDate);
//        folder.setSECRECY(Integer.parseInt(String.valueOf(cls.get("SECRECY"))));
//        folder.setIMPORTANCE(Integer.parseInt(String.valueOf(cls.get("IMPORTANCE"))));
//        folder.setMAIN_SUBJECT(Integer.parseInt(String.valueOf(cls.get("MAIN_SUBJECT"))));
        
        folder.setCREATED_BY(CurrentESSession.getUserCode()); 
        
        Calendar cal = Calendar.getInstance();
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		
		String gregorianDate = dateFormat.format(cal.getTime());
		String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
		
        folder.setCREATION_DATE(gregorianDate);
        folder.setCREATION_DATE_HIJRI(hijriDate);
        folder.setYEAR(year);
    
        folder.setSERVICE_TYPE(serviceId == 0 ? "" : String.valueOf(serviceId));
        return folder;
	}
	
	public void cmd_documenttracking() throws Exception {
		token = getParamS("token", "");
		folderId = getParamS("documentId", "");
		String delegatedId = getParamS("delegatedId", "");
		processJsonA(new CTSTracking().getTracking(folderId));
	}
	
	public void cmd_documentquicktracking() throws Exception {
		token = getParamS("token", "");
		folderId = getParamS("documentId", "");
		String delegatedId = getParamS("delegatedId", "");
		processJsonA(new CTSTracking().getQuickTracking(folderId));
	}
	
	public void cmd_gettypes() throws Exception {
		try {
			processJsonA(CTSValues.getAllAttachmentTypes());
		} catch (Exception e) {
			processJsonA(new org.json.JSONArray().put(e.getMessage()));
			e.printStackTrace();
		}
	}
	
	public void cmd_getotherattachments() throws Exception {
		folderId = getParamS("docId", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		org.json.JSONObject jsonAttObj = null;
		org.json.JSONArray jsonAttArray = null;
		try {
			jsonAttArray = new org.json.JSONArray();
			List<CTSNonArchivedAttachment> listAttachments = CTSNonArchivedAttachment
					.getAllAttachmentForAFolder(folderId);
			for (CTSNonArchivedAttachment attachment : listAttachments) {
				jsonAttObj = new org.json.JSONObject();
				jsonAttObj.put("CreatedBy", attachment.getAttCreatedBy());
				jsonAttObj.put("Description", attachment.getAttDesc());
				jsonAttObj.put("Id", attachment.getAttId());
				jsonAttObj.put("Quantity", attachment.getAttQuantity());
				jsonAttObj.put("Type", CTSUtilities
						.getJsonObjectData(new CTSValues(new CTSOtherAttachmentTypes(attachment.getAttType()))));
				jsonAttArray.put(jsonAttObj);
			}
			jsonRet.put("GetOtherAttachmentsResult", jsonAttArray);
			processJsonO(jsonRet);
		} catch (Exception e) {
			processJsonA(new org.json.JSONArray().put(e.getMessage()));
			e.printStackTrace();
		}
	}

	public void cmd_addotherattachment() throws Exception {
		token = getParamS("token", "");
		String quantity = getParamS("quantity", "");
		String description = getParamS("description", "");
		folderId = getParamS("docId", "");
		transferId = getParamS("transferId", "");
		String type = getParamS("type", "");
		DBUtil db  = null;
		try {
			
			db = new DBUtil("CTS");
			db.setAutoCommit(false);
				
			PhysicalAttachmentsDAO physicalAttachmentsDao = new PhysicalAttachmentsDAO(db);
			
			PhysicalAttachmentVO physicalAttachmentVO = new PhysicalAttachmentVO();
			physicalAttachmentVO.setFOLDER_ID(folderId);
			physicalAttachmentVO.setATT_DESCRIPTION(description);
			physicalAttachmentVO.setATT_TYPE(type);
			physicalAttachmentVO.setATT_QUANTITY(quantity);
			physicalAttachmentVO.setCREATED_BY(CurrentESSession.getUserCode());
			
			physicalAttachmentsDao.createOneAttachment(physicalAttachmentVO);
			
			processJsonO(new org.json.JSONObject());
		} catch (Exception e) {
			db.getConnection().rollback();
			db.setAutoCommit(true);
			processJsonA(new org.json.JSONArray().put(e.getMessage()));
			e.printStackTrace();
		}
		finally {
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
	}

	public void cmd_editotherattachment() throws Exception {
		token = getParamS("token", "");
		String quantity = getParamS("quantity", "");
		String description = getParamS("description", "");
		folderId = getParamS("docId", "");
		transferId = getParamS("transferId", "");
		String type = getParamS("type", "");
		String id = getParamS("id", "");
		try {
			new CTSNonArchivedAttachment(id).saveAttachmentType(folderId, transferId, description, type, quantity);
			//callAuditTrail(folderId, transferId, description, "", "SEND", "editotherattachment");
			processJsonO(new org.json.JSONObject());
		} catch (Exception e) {
			processJsonA(new org.json.JSONArray().put(e.getMessage()));
			e.printStackTrace();
		}
	}

	public void cmd_deleteotherattachment() throws Exception {
		token = getParamS("token", "");
		String attachId = getParamS("id", "");
		try {
			String[] arrayAttachId = attachId.split(",", -1);
			for (int i = 0; i <= arrayAttachId.length; i++) {
				CTSNonArchivedAttachment attach = new CTSNonArchivedAttachment(arrayAttachId[i]);

				String folderId = attach.getStringAttribute("FOLDER_ID", "");
				String transferId = attach.getStringAttribute("TRANSFER_ID", "");
				String attachName = attach.getStringAttribute("ATT_DESCRIPTION", "");

				new CTSNonArchivedAttachment(arrayAttachId[i]).delete();

				//callAuditTrail(folderId, transferId, attachName, "", "SEND", "deleteotherattachment");
				processJsonO(new org.json.JSONObject().put("DeleteOtherAttachmentResult", true));
			}
			String comments = "Deleted Attachment ID's: " + arrayAttachId;
		} catch (Exception e) {
			processJsonO(new org.json.JSONObject().put("DeleteOtherAttachmentResult", e.getMessage()));
			e.printStackTrace();
		}
	}
	
	
	public void cmd_deletemultiplecorrespondences() throws Exception 
	{
		MultiValue<Object> documentIds = this.params.getParamMultiValue("documentIds[]");
		DBUtil db = null;
		try
		{
			db = new DBUtil("CTS");
			db.setAutoCommit(false);
			FolderDAO theFolder = new FolderDAO(db);
			
			for (Object id : documentIds) 
			{
				theFolder.deleteFolder(Integer.valueOf((String) id));
			}
		}
		catch(Exception e)
		{
			db.getConnection().rollback();
			db.setAutoCommit(true);
			e.printStackTrace();
		}
		finally
		{
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
		processJsonO(new JSONObject());
	}
	
	
	public void cmd_reactivatecorrespondence() throws Exception 
	{
		token = getParamS("token", "");
		String reactivateGridList = getParamS("reactivateGridList", "");
		DBUtil db = null;
		try
		{
			db  = new DBUtil("CTS");
			db.setAutoCommit(false);
			boolean isDocumentLinked = checkdocumentislinked(reactivateGridList,db);
			if (isDocumentLinked) 
			{
				processString("DocumentLink");
			} 
			else 
			{
				TransferDAO theDAO = new TransferDAO(db);
				theDAO.reactivateCorrespondence(token, reactivateGridList);
			}
		}
		catch(Exception e)
		{
			db.getConnection().rollback();
			db.setAutoCommit(true);
			e.printStackTrace();
		}
		finally
		{
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
		processString("true");
	}
	
	
	public boolean checkdocumentislinked(String reactivateGridList,DBUtil db) throws Exception {
		String documnetIdLst = "";
		JSONObject jsnobject = new JSONObject(reactivateGridList);

		JSONArray jsonArray = jsnobject.getJSONArray("reactivateGridList");
		JSONObject explrObject = null;

		int ii = 0;
		for (int i = 0; i < jsonArray.length(); i++) {
			explrObject = jsonArray.getJSONObject(i);
			String documentId = (String) explrObject.get("documentId");

			if (ii == 0) {
				documnetIdLst += documentId;
			} else {
				documnetIdLst = documnetIdLst + "," + documentId;
			}
			ii++;
		}

		ResultSet rs = null;
		try {
			String sql = "select * from cts_folder_link where linked_folder_id in (" + documnetIdLst
					+ ") and islinked = 1";
			rs = db.execQuery(sql);
			return rs.next();
		} finally {
			DBUtil.closeRS(rs);
		}
	}
	
	
	
	
	public void cmd_accepttransfers() throws Exception
	{
		String transferIds = getParamS("transferIds","");
		String ACCEPT_ORIGINAL = getParamS("ACCEPT_ORIGINAL","");
		JSONArray transferIdsArray = new JSONArray(transferIds);
		DBUtil db = null;
		StringBuffer sb = new StringBuffer();
		List<Integer> smsList = new ArrayList<Integer>();
		for (int i = 0 ; i< transferIdsArray.length(); i++)
		{
			int dkey = Integer.parseInt(transferIdsArray.getString(i));
			Transfer transfer = new Transfer(dkey+"");
			if(i == 0)
			{
				sb.append(dkey);
			}
			else
			{
				sb.append(",").append(dkey);
			}
			smsList.add(dkey);
		}
		PreparedStatement preparedStatement = null;
		try  {   
			db = new DBUtil("CTS"); 
			String sqll="";
			String sqlTimestampInsertStatement = "UPDATE CTS_TRANSFER set accepted = ? ,accepted_date = ?,accepted_date_hijri = ?,"
					+ "accepted_by=?,accepted_by_id=?, ACCEPT_ORIGINAL = ?  ";
					if(ACCEPT_ORIGINAL!=null && ACCEPT_ORIGINAL.equals("1")){
						sqlTimestampInsertStatement=sqlTimestampInsertStatement+", IS_ELECTRONIC = '4'  ";
					}
					sqlTimestampInsertStatement=sqlTimestampInsertStatement+ "where dkey in ("+sb.toString()+")";    
		
			
			preparedStatement  = db.getConnection().prepareStatement(sqlTimestampInsertStatement);       
			preparedStatement.setString(1, "1");       
			preparedStatement.setTimestamp(2, getTodayTimestamp()); 
			
			Calendar cal = Calendar.getInstance();
			SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:MM:ss");
			String gregorianOperationTime = dateFormat.format(cal.getTime());
			String acceptDateHijri = PSDManager.convertDateToHijri(gregorianOperationTime);
			
			preparedStatement.setString(3, acceptDateHijri); 
			preparedStatement.setString(4, CurrentESSession.getUserCode());       //CurrentESSession.getAttributeString("userkey", "")
			preparedStatement.setString(5, CurrentESSession.getAttributeString("userkey", ""));
			preparedStatement.setString(6, "0");    
			preparedStatement.executeUpdate();
			
			// Send SMS in case the document is incoming and phone number is registered, and the transfer is TO 
			PSDUtils.sendSMS(smsList);
		}  
		finally  
		{  
			DBUtil.closePrepareStatement(preparedStatement);  
			DBUtil.close(db);   
		}
		org.json.JSONObject jsonObject = new org.json.JSONObject();
		jsonObject.put("response", "success");
		processJsonO(jsonObject);
	}
	
	
	
	public Timestamp getTodayTimestamp() {
		java.util.Date date = null;
		java.sql.Timestamp timeStamp = null;
		try {
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(new java.util.Date());
			java.sql.Date dt = new java.sql.Date(calendar.getTimeInMillis());
			java.sql.Time sqlTime = new java.sql.Time(calendar.getTime().getTime());
			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
			date = simpleDateFormat.parse(dt.toString() + " " + sqlTime.toString());
			timeStamp = new java.sql.Timestamp(date.getTime());
		} catch (Exception e) {
		}
		return timeStamp;
	}
	
	public void cmd_renameattachment() throws Exception {
		String attachmentID = getParamS("attachmentId", "");
		String newName = getParamS("newName", "");
		try {
			Attachment obj = new Attachment(attachmentID);
			obj.setAttribute("ATTACH_NAME", newName);
			obj.save();
		} catch (Exception e) {
			e.printStackTrace();
		}
		processJsonO(new org.json.JSONObject());
	}
	
	public void cmd_getattachmentnuminmainmailbydocumentid() throws Exception {
		String documentIds = getParamS("documentId", "");
		org.json.JSONObject jsonObject = new org.json.JSONObject();
		 int documentId=0;
         if(documentIds!=null && !documentIds.isEmpty()){
        	 documentId=Integer.parseInt(documentIds);
           }
		String attachmentId = SqlTool.selectOneString("CTS", "SELECT MAX(DKEY) FROM CTS_ATTACHMENT WHERE TAG = '1S'  and FOLDER_ID=" + documentId);
		if(attachmentId != null) {
			jsonObject.put("count", attachmentId);
		}
		else {
			jsonObject.put("count", "0");			
		}
		processJsonO(jsonObject);
	}
	
	public void cmd_getdocumentmetadata() throws Exception {
		String documentIds = getParamS("documentId", "");
		org.json.JSONObject jsonObject = new org.json.JSONObject();
		
		DBUtil dbUtil = null;
		ResultSet rs = null;
		try
		{
			 int documentId=0;
	         if(documentIds!=null && !documentIds.isEmpty()){
	        	 documentId=Integer.parseInt(documentIds);
	           }
			dbUtil = new DBUtil("CTS");
			String sql = "select * from csfolder where dkey = " + documentId;
			rs = dbUtil.execQuery(sql);
			ResultSetMetaData md = rs.getMetaData();
			int columns = md.getColumnCount();
			while (rs.next()) {
				for (int i = 1; i <= columns; ++i) {
					jsonObject.put(md.getColumnName(i), rs.getObject(i));
				}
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
		processJsonO(jsonObject);
	}
	
	public void cmd_saveattachmentdetails() throws SQLException, ESException, Exception {
		String AttachmentDetailsArray = getParamS("AttachmentDetailsArray", "");
		org.json.JSONObject jsonObject = new org.json.JSONObject();
		DBUtil dbUtil = null;
		PreparedStatement pre = null;
		try {
			CTSCService ctscService = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
			dbUtil = new DBUtil(ctscService.getDBName());

			if (AttachmentDetailsArray != null && !AttachmentDetailsArray.isEmpty()) {
				JSONObject objj = new JSONObject(AttachmentDetailsArray);
				String referenceNumber = objj.getString("referenceNumber");
				String attachId = objj.getString("attachmentId");
			
				String query="UPDATE CTS_ATTACHMENT SET A_REFERENCE_NUMBER= ? WHERE DKEY  = ?";
				pre = dbUtil.getConnection().prepareStatement(query);
				pre.setString(1, referenceNumber);
				pre.setString(2, attachId);
				pre.executeUpdate();
				JSONArray attachmentPagesDetails = new JSONArray(objj.getString("PagesDetailsArray"));
				for (int qq = 0; qq < attachmentPagesDetails.length(); qq++) {
					JSONObject obj = (JSONObject) attachmentPagesDetails.get(qq);
					String Pages = obj.getString("Pages");
					String Subject = URLDecoder.decode(obj.getString("Subject"), "UTF-8");
					Hashtable<String, Object> allparams = new Hashtable<String, Object>();
					allparams.put("CTS_ATTACHMENT_PAGES_DETAIL" + "." + "ATTACHMENT_ID", attachId);
					allparams.put("CTS_ATTACHMENT_PAGES_DETAIL" + "." + "PAGES", Pages);
					allparams.put("CTS_ATTACHMENT_PAGES_DETAIL" + "." + "SUBJECT", Subject);

					dbUtil.updateRecord(new HashtableParams(), allparams, "CTS_ATTACHMENT_PAGES_DETAIL");
				}
			}
		} catch (org.codehaus.jettison.json.JSONException e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(dbUtil);
		}
		processJsonO(jsonObject);
	}
	
	
	public void cmd_saverecieptreportcounter() throws Exception {
		
		String transferIds = getParamS("transferIds","");
		String reportName = getParamS("reportName","");
        int REPORT_COUNT=0;
		JSONArray transferIdArray = new JSONArray(transferIds);
		String transferIdsArray="";
		
		for (int i = 0 ; i<transferIdArray.length();i++)
		{
			if(i==0)
			transferIdsArray=transferIdArray.getString(i);
			else
				transferIdsArray+=","+transferIdArray.getString(i);
		}
		
		Hashtable <String,Object>allparams = new Hashtable<String,Object>();

		DBUtil dbUtil = null;
		ResultSet res = null;
		try 
		{
			CTSCService ctscService = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
			dbUtil = new DBUtil(ctscService.getDBName());
			
			if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				res = dbUtil.execQuery("select top 1 REPORT_COUNT from RECIEPT_REPORTS_COUNTER order by dkey desc");
			}
			else {
				res = dbUtil.execQuery("SELECT * FROM (select REPORT_COUNT from RECIEPT_REPORTS_COUNTER order by dkey desc) where rownum=1");
			}

			while(res.next())
			{
				REPORT_COUNT = res.getInt("REPORT_COUNT");
			}
			REPORT_COUNT++;
			
			allparams.put("RECIEPT_REPORTS_COUNTER" + "." + "REPORT_NAME", reportName);
			allparams.put("RECIEPT_REPORTS_COUNTER" + "." + "REPORT_COUNT", REPORT_COUNT);

			Calendar cal = Calendar.getInstance();
			java.util.Date date=cal.getTime();
			DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy  HH:mm:ss");
			String formattedDate=dateFormat.format(date);

			allparams.put("RECIEPT_REPORTS_COUNTER" + "." + "CREATION_DATE", formattedDate);

			Record rec = new Record("CTS","RECIEPT_REPORTS_COUNTER");
			rec.addRecord(allparams, new UpdateLinksAndFT());
			rec.execute(new UpdateLinksAndFT());
			String counterDkey=rec.getFirstKey();
			dbUtil.executeUpdate( "update cts_transfer  set RECIEPT_REPORT_COUNTER_ID=" + counterDkey + "  where dkey in(" + transferIdsArray + ")");
			
			Record rec2 = new Record("CTS","CTS_REPORT_PRINT_HISTORY");
			Hashtable <String,Object> allparams2 = null;			
			for(String transferId : transferIdsArray.split(",")){
				allparams2 = new Hashtable<String,Object>();	
				allparams2.put("USERCODE", CurrentESSession.getUserCode());
				allparams2.put("USER_DKEY", CurrentESSession.getAttributeString("userkey", ""));
				allparams2.put("REPORT_NAME", reportName);
				allparams2.put("REPORT_COUNT", counterDkey);
				allparams2.put("PRINT_HIJRI_DATE", PSDManager.getHijriDate(new Date(cal.getTimeInMillis()), "dd-mm-yyyy"));
				allparams2.put("TRANSFER_ID", transferId);
				rec2.addRecord(allparams2, new UpdateLinksAndFT());
			}
			rec2.execute(new UpdateLinksAndFT());
		}
		catch (Exception e )
		{
			e.printStackTrace();
		}
		finally
		{
			DBUtil.close(dbUtil);
			DBUtil.closeRS(res);
		}
		
		
		org.json.JSONObject	objj=new org.json.JSONObject();
		
		objj.put("REPORT_COUNT",REPORT_COUNT);
		processJsonO(objj);
	}
	
	public void cmd_getattachmentpagesdetails() throws Exception {
		folderId = getParamS("docId", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		org.json.JSONObject jsonAttObj = null;
		org.json.JSONArray jsonAttArray = null;
		DBUtil db = null;
		ResultSet rs = null;
		try {
			jsonAttArray = new org.json.JSONArray();
			db = new DBUtil("CTS");
			String query = "select PD.DKEY, PD.PAGES, PD.SUBJECT, A.ATTACH_NAME From cts_attachment_pages_detail PD, cts_attachment A where A.DKEY = PD.Attachment_id and A.FOLDER_ID = " + folderId;
			rs = db.execQuery(query);
			while(rs.next()) {
				jsonAttObj = new org.json.JSONObject();
				jsonAttObj.put("Id", rs.getString("DKEY"));
				jsonAttObj.put("Pages", rs.getString("PAGES"));
				jsonAttObj.put("Subject", rs.getString("SUBJECT"));
				jsonAttObj.put("Name", rs.getString("ATTACH_NAME"));
				jsonAttArray.put(jsonAttObj);
			}
			jsonRet.put("GetAttachmentPagesDetails", jsonAttArray);
			processJsonO(jsonRet);
		} catch (Exception e) {
			processJsonA(new org.json.JSONArray().put(e.getMessage()));
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
	}
	
	public void cmd_editattachmentpagesdetails() throws Exception {
		token = getParamS("token", "");
		String pages = getParamS("pages", "");
		String subject = getParamS("subject", "");
		String id = getParamS("id", "");
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			dbUtil.executeUpdate("UPDATE CTS_ATTACHMENT_PAGES_DETAIL SET PAGES= '" + pages + "', SUBJECT = '" + subject + "' WHERE DKEY = " + id);
			processJsonO(new org.json.JSONObject());
		} catch (Exception e) {
			processJsonA(new org.json.JSONArray().put(e.getMessage()));
			e.printStackTrace();
		} finally {
			DBUtil.close(dbUtil);
		}
	}
	
	public void cmd_requestoriginal() throws Exception
	{
		String transferIds = getParamS("transferId","");
		String folderIds = getParamS("folderId","");
		String requestComment = getParamS("requestComment","");
		String userIds = getParamS("userId","");
		DBUtil db  = null;
		String transferFromDeptId = null;
		String transferToDeptId = null;
		try {
			 int transferId=0;
             int folderId=0;
             int userId=0;
             if(transferIds!=null && !transferIds.isEmpty()){
            	 transferId=Integer.parseInt(transferIds);
               }
             if(folderIds!=null && !folderIds.isEmpty()){
            	 folderId=Integer.parseInt(folderIds);
               }
             if(userIds!=null && !userIds.isEmpty()){
            	 userId=Integer.parseInt(userIds);
               }
			db = new DBUtil("CTS");
			String sqlPending = "SELECT 1 FROM CTS_ORIGINAL_PAPER_REQUESTS WHERE TRANSFER_ID = '" + transferId + "' AND REQUESTED_BY = '" + userId + "' AND (ACCEPTED IS NULL OR (ACCEPTED = 1 AND CONFIRMED IS NULL))";
			String result = SqlTool.selectOneString("CTS", sqlPending);
			if(result != null && !result.isEmpty()) {
				processJsonO(new org.json.JSONObject().put("result", "pending"));
			}
			else {
				String sqlLatest = "SELECT MAX(DKEY) AS LATEST_DKEY FROM CTS_ORIGINAL_PAPER_REQUESTS WHERE CONFIRMED = 1 AND FOLDER_ID = " + folderId;
				String maxDkey = SqlTool.selectOneString("CTS", sqlLatest);
				if(maxDkey == null || maxDkey.isEmpty()) {
					transferFromDeptId = SqlTool.selectOneString("CTS", "select TRANSFER_FROM_DEPT_ID from cts_transfer where folder_id = " + folderId + " AND parent_transfer is null");
				}
				else {
					transferFromDeptId = SqlTool.selectOneString("CTS", "select TRANSFER_TO_DEPT_ID from CTS_ORIGINAL_PAPER_REQUESTS where dkey = " + maxDkey);
				}
				transferToDeptId = SqlTool.selectOneString("CTS", "select TRANSFER_TO_DEPT_ID from cts_transfer where DKEY = " + transferId);
				
				Hashtable<String, Object> allparams = new Hashtable<String, Object>();
				allparams.put("CTS_ORIGINAL_PAPER_REQUESTS" + "." + "TRANSFER_ID", transferId);
				allparams.put("CTS_ORIGINAL_PAPER_REQUESTS" + "." + "FOLDER_ID", folderId);
				allparams.put("CTS_ORIGINAL_PAPER_REQUESTS" + "." + "TRANSFER_FROM_DEPT_ID", transferFromDeptId);
				allparams.put("CTS_ORIGINAL_PAPER_REQUESTS" + "." + "TRANSFER_TO_DEPT_ID", transferToDeptId);
				allparams.put("CTS_ORIGINAL_PAPER_REQUESTS" + "." + "REQUESTED_BY", userId);
				allparams.put("CTS_ORIGINAL_PAPER_REQUESTS" + "." + "COMMENTS", requestComment);
	
				db.updateRecord(new HashtableParams(), allparams, "CTS_ORIGINAL_PAPER_REQUESTS");
				processJsonO(new org.json.JSONObject().put("result", "success"));
			}
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		finally {
			DBUtil.close(db);
		}
		
	}
	
	public void cmd_getpersonsbyfolderid() throws Exception {

		String folderIds = getParamS("folderId", "");
		DBUtil dbUtil = null;
		ResultSet rs = null;
		JSONObject result = new JSONObject();
		try {
			dbUtil = new DBUtil("CTS");
			 int folderId=0;
             if(folderIds!=null && !folderIds.isEmpty()){
            	 folderId=Integer.parseInt(folderIds);
               }
			String sql = "select * from CTS_PERSONS where folder_id = " + folderId;
			rs = dbUtil.execQuery(sql);

			ResultSetMetaData md = rs.getMetaData();
			int columns = md.getColumnCount();
			List<Map<String, Object>> persons = new ArrayList<Map<String, Object>>();
			while (rs.next()) {
				Map<String, Object> person = new HashMap<String, Object>(columns);
				for (int i = 1; i <= columns; ++i) {
					person.put(md.getColumnName(i), rs.getObject(i));
				}
				persons.add(person);
			}
			result.put("persons", new JSONArray(persons));
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		
		processJsonO(result);
	}
	
	public void cmd_getreportprinthistory() throws Exception {

		String transferId = getParamS("transferId", "");
		String reportName =  getParamS("reportName", "");
		
		DBUtil dbUtil = null;
		ResultSet rs = null;
		
		JSONObject result = new JSONObject();
		PreparedStatement pre =null;
		
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		try {
			dbUtil = new DBUtil("CTS");

			StringBuilder query = new StringBuilder();
			if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				query.append(" SELECT H.USERCODE , CONCAT(U.FIRSTNAME_AR,' ', CASE WHEN U.LASTNAME_AR IS NOT NULL THEN U.LASTNAME_AR ELSE '' END) AS FULL_NAME  , ");
				query.append(" H.PRINT_HIJRI_DATE , H.REPORT_COUNT FROM CTS_REPORT_PRINT_HISTORY H  INNER JOIN " + portalSchema + ".CSUSER U ON (H.USERCODE = U.USERCODE) ");
				query.append(" WHERE H.TRANSFER_ID = ? AND H.REPORT_NAME=? ORDER BY H.DKEY DESC ");
			}
			else {
				query.append(" SELECT H.USERCODE , U.FIRSTNAME_AR || NVL2(U.LASTNAME_AR, U.LASTNAME_AR, '') AS FULL_NAME  , ");
				query.append(" H.PRINT_HIJRI_DATE , H.REPORT_COUNT FROM CTS_REPORT_PRINT_HISTORY H  INNER JOIN TAKAMOL_PORTAL..CSUSER U ON (H.USERCODE = U.USERCODE) ");
				query.append(" WHERE H.TRANSFER_ID = ? AND H.REPORT_NAME=? ORDER BY H.DKEY DESC ");
			}
			pre = dbUtil.getConnection().prepareStatement(query.toString());
			pre.setString(1, transferId);
			pre.setString(2, reportName);
			rs = pre.executeQuery();
			ResultSetMetaData md = rs.getMetaData();
			int columns = md.getColumnCount();
			List<Map<String, Object>> history = new ArrayList<Map<String, Object>>();
			while (rs.next()) {
				Map<String, Object> record = new HashMap<String, Object>(columns);
				for (int i = 1; i <= columns; ++i) {
					record.put(md.getColumnName(i), rs.getObject(i));
				}
				history.add(record);
			}
			result.put("history", new JSONArray(history));
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
			DBUtil.closePrepareStatement(pre);
		}
		
		processJsonO(result);
	}


	public void cmd_citizenslist() throws Exception {
		JSONArray jsonRet = new JSONArray();
		DBUtil dbUtil = null;
		ResultSet rs = null;
		try {
			dbUtil = new DBUtil("CTS");
			String sql = "SELECT DKEY, CITIZEN_NATIONAL_ID FROM CTS_CITIZENS";
			rs = dbUtil.execQuery(sql);
			while (rs.next()) {
				JSONObject obj = new JSONObject();
				obj.put("Value", rs.getString("DKEY"));
				obj.put("Text", rs.getString("CITIZEN_NATIONAL_ID"));
				jsonRet.put(obj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}

		processJsonA(jsonRet);
	}
	
	public void cmd_getcitizendetails() throws Exception {
		String nationalId = getParamS("nationalId", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		org.json.JSONObject jsonAttObj = null;
		DBUtil db = null;
		ResultSet rs = null;
		PreparedStatement pre = null;
		try {
			jsonAttObj = new org.json.JSONObject();
			db = new DBUtil("CTS");
			String query = "select CITIZEN_NATIONALITY, CITIZEN_NAME, CITIZEN_MOBILE_NUM From cts_citizens where CITIZEN_NATIONAL_ID = ? " ;
			pre = db.getConnection().prepareStatement(query);
			pre.setString(1, nationalId);
			rs = pre.executeQuery();
			while(rs.next()) {
				jsonAttObj.put("Nationality", rs.getString("CITIZEN_NATIONALITY"));
				jsonAttObj.put("Name", rs.getString("CITIZEN_NAME"));
				jsonAttObj.put("PhoneNumber", rs.getString("CITIZEN_MOBILE_NUM"));
			}
			jsonRet.put("GetCitizenDetails", jsonAttObj);
			processJsonO(jsonRet);
		} catch (Exception e) {
			processJsonA(new org.json.JSONArray().put(e.getMessage()));
			e.printStackTrace();
		} finally {
			DBUtil.closePrepareStatement(pre);
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
	}
	
	
	public void cmd_getfollowupclosereason() throws Exception{
		ResultSet rs = null;
		DBUtil db  = null;
		String sqlQuery = "SELECT * FROM CTS_FOLLOWUP_CLOSE_REASON_LKP WHERE ACTIVE = 1 ORDER BY RANK ASC";
		JSONArray arr  = new JSONArray();
		try{
			db = new DBUtil("CTS");
			rs = db.execQuery(sqlQuery);
			while(rs.next()){
				JSONObject obj = new JSONObject();
				obj.put("Id", rs.getString("DKEY"));
				if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {
					obj.put("Reason", rs.getString("REASON_AR"));					
				}else {
					obj.put("Reason", rs.getString("REASON_EN"));					
				}
				arr.put(obj);
			}
		}finally{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		processJsonA(arr);
	}

	
	public void cmd_rejectextensionrequest() throws Exception {
		JSONObject jRet = new JSONObject();
		String transferIds = getParamS("transferIds","");
		String folderIds = getParamS("documentIds","");
		
		String transferToId = getParamS("transferToId","");
		String transferToDeptId = getParamS("transferToDeptId","");
		String referenceNumber=getParamS("referenceNumber","");
		
		JSONArray transferIdArray = new JSONArray(transferIds);
		JSONArray folderIdArray = new JSONArray(folderIds);
		String comment = getParamS("comment", "");
		String delegatedfor = CurrentESSession.getAttributeString("delegate_for", "");
		String fromUsercode = CurrentESSession.getUserCode();
		DBUtil dbUtil = null;
		Boolean recordInserted=false;
		ResultSet rs = null;
		try{
			dbUtil = new DBUtil("CTS");
		for (int i = 0 ; i<transferIdArray.length();i++){
			folderId=folderIdArray.getString(i);
			transferId=transferIdArray.getString(i);
			FollowUpHistory fuh = new FollowUpHistory(transferId, "RejectExtensionRequest", comment, fromUsercode, "", delegatedfor, "",dbUtil);
			org.codehaus.jettison.json.JSONObject ret = fuh.insertFollowUpHistory(dbUtil);
			 recordInserted=(Boolean) ret.get("recordInserted");
			if(recordInserted){
				new FollowUp().updateFollowUpExtensionRequest(transferId, "3",dbUtil);
			
				String  FOHId=(String) ret.get("DKEY");
	              String fromUserId=CurrentCTSPreferences.getCtsUserId();
	              String toUserId=transferToId;
	              String fromDeptId=CurrentESSession.getAttributeString("ctsDepartmentID", "");
	              String toDeptId=transferToDeptId;
	              String text=referenceNumber;
						CTSNotificationsCenter.saveNotification(FOHId, "CTS_FOLLOWUP_HISTORY", "RejectExtensionRequest", transferId, folderId,
								fromUserId, toUserId, fromDeptId, toDeptId, text,delegatedfor,dbUtil);
			
			}
		}
		
		}catch (Exception e) {
			e.printStackTrace();
		}
		finally {
			if(rs!=null)
			DBUtil.closeRS(rs);
			if(dbUtil!=null)
			DBUtil.close(dbUtil);
		}
			jRet.put("Success", recordInserted);
		
		processJsonO(jRet);
	}
	public void cmd_requestclosefollowup() throws Exception {
		JSONObject jRet = new JSONObject();
		String transferIds = getParamS("transferIds","");
		String folderIds = getParamS("documentIds","");
		
		String transferFromId = getParamS("transferFromId","");
		String transferToId = getParamS("transferToId","");
		String transferFromDeptId = getParamS("transferFromDeptId","");
		String transferToDeptId = getParamS("transferToDeptId","");
		String referenceNumber=getParamS("referenceNumber","");
		
		JSONArray transferIdArray = new JSONArray(transferIds);
		JSONArray folderIdArray = new JSONArray(folderIds);
		String comment = getParamS("comment", "");
		String delegatedfor = CurrentESSession.getAttributeString("delegate_for", "");
		String fromUsercode = CurrentESSession.getUserCode();
		String closeReason = getParamS("closeReason", "");
		DBUtil dbUtil = null;
		Boolean recordInserted=false;
		ResultSet rs = null;
		try{
			dbUtil = new DBUtil("CTS");
		for (int i = 0 ; i<transferIdArray.length();i++){
			folderId=folderIdArray.getString(i);
			transferId=transferIdArray.getString(i);
			FollowUpHistory fuh = new FollowUpHistory(transferId, "RequestCloseFollowUp", comment, fromUsercode, "", delegatedfor, closeReason,dbUtil);
			org.codehaus.jettison.json.JSONObject ret = fuh.insertFollowUpHistory(dbUtil);
			 recordInserted=(Boolean) ret.get("recordInserted");
			if(recordInserted){
				new FollowUp().updateFollowUpFinishRequest(transferId, "1",dbUtil);
				
				String  FOHId=(String) ret.get("DKEY");
	              String fromUserId=CurrentCTSPreferences.getCtsUserId();
	              String toUserId=transferFromId;
	              String fromDeptId=CurrentESSession.getAttributeString("ctsDepartmentID", "");
	              String toDeptId=transferFromDeptId;
	              String text=referenceNumber;
						
						CTSNotificationsCenter.saveNotification(FOHId, "CTS_FOLLOWUP_HISTORY", "RequestCloseFollowUp", transferId, folderId,
								fromUserId, toUserId, fromDeptId, toDeptId, text,delegatedfor,dbUtil);
			}
			
			jRet.put("Success", recordInserted);
		}
		
		}catch (Exception e) {
			e.printStackTrace();
		}
		finally {
			if(rs!=null)
			DBUtil.closeRS(rs);
			if(dbUtil!=null)
			DBUtil.close(dbUtil);
		}
		processJsonO(jRet);
	}
	public void cmd_replystatementrequest() throws Exception {
		JSONObject jRet = new JSONObject();
		String transferIds = getParamS("transferIds","");
		String folderIds = getParamS("documentIds","");
		
		String transferFromId = getParamS("transferFromId","");
		String transferToId = getParamS("transferToId","");
		String transferFromDeptId = getParamS("transferFromDeptId","");
		String transferToDeptId = getParamS("transferToDeptId","");
		String referenceNumber=getParamS("referenceNumber","");
		
		JSONArray transferIdArray = new JSONArray(transferIds);
		JSONArray folderIdArray = new JSONArray(folderIds);
		String comment = getParamS("comment", "");
		String delegatedfor = CurrentESSession.getAttributeString("delegate_for", "");
		String fromUsercode = CurrentESSession.getUserCode();
		DBUtil dbUtil = null;
		Boolean recordInserted=false;
		ResultSet rs = null;
		try{
			dbUtil = new DBUtil("CTS");
		for (int i = 0 ; i<transferIdArray.length();i++){
			folderId=folderIdArray.getString(i);
			transferId=transferIdArray.getString(i);
			FollowUpHistory fuh = new FollowUpHistory(transferId, "ReplyStatementRequest", comment, fromUsercode, "", delegatedfor, "",dbUtil);
			org.codehaus.jettison.json.JSONObject ret = fuh.insertFollowUpHistory(dbUtil);
			 recordInserted=(Boolean) ret.get("recordInserted");
			if(recordInserted){
				new FollowUp().updateFollowUpStatementRequest(transferId, "2",dbUtil);
				
				String  FOHId=(String) ret.get("DKEY");
	              String fromUserId=CurrentCTSPreferences.getCtsUserId();
	              String toUserId=transferFromId;
	              String fromDeptId=CurrentESSession.getAttributeString("ctsDepartmentID", "");
	              String toDeptId=transferFromDeptId;
	              String text=referenceNumber;
						
						CTSNotificationsCenter.saveNotification(FOHId, "CTS_FOLLOWUP_HISTORY", "ReplyStatementRequest", transferId, folderId,
								fromUserId, toUserId, fromDeptId, toDeptId, text,delegatedfor,dbUtil);
				
			}
			
			jRet.put("Success", recordInserted);
		
		}
		
		}catch (Exception e) {
			e.printStackTrace();
		}
		finally {
			if(rs!=null)
			DBUtil.closeRS(rs);
			if(dbUtil!=null)
			DBUtil.close(dbUtil);
		}
		processJsonO(jRet);
	}
	public void cmd_requestextension() throws Exception {
		JSONObject jRet = new JSONObject();
		String transferIds = getParamS("transferIds","");
		String folderIds = getParamS("documentIds","");
		
		String transferFromId = getParamS("transferFromId","");
		String transferToId = getParamS("transferToId","");
		String transferFromDeptId = getParamS("transferFromDeptId","");
		String transferToDeptId = getParamS("transferToDeptId","");
		String referenceNumber=getParamS("referenceNumber","");
		
		JSONArray transferIdArray = new JSONArray(transferIds);
		JSONArray folderIdArray = new JSONArray(folderIds);
		String comment = getParamS("comment", "");
		String delegatedfor = CurrentESSession.getAttributeString("delegate_for", "");
		String fromUsercode = CurrentESSession.getUserCode();
		DBUtil dbUtil = null;
		Boolean recordInserted=false;
		ResultSet rs = null;
		try{
			dbUtil = new DBUtil("CTS");
		for (int i = 0 ; i<transferIdArray.length();i++){
			folderId=folderIdArray.getString(i);
			transferId=transferIdArray.getString(i);
			FollowUpHistory fuh = new FollowUpHistory(transferId, "RequestExtension", comment, fromUsercode, "", delegatedfor, "",dbUtil);
			org.codehaus.jettison.json.JSONObject ret = fuh.insertFollowUpHistory(dbUtil);
			 recordInserted=(Boolean) ret.get("recordInserted");
			if(recordInserted){
				new FollowUp().updateFollowUpExtensionRequest(transferId, "1",dbUtil);
				
				String  FOHId=(String) ret.get("DKEY");
	              String fromUserId=CurrentCTSPreferences.getCtsUserId();
	              String toUserId=transferFromId;
	              String fromDeptId=CurrentESSession.getAttributeString("ctsDepartmentID", "");
	              String toDeptId=transferFromDeptId;
	              String text=referenceNumber;
	              
						CTSNotificationsCenter.saveNotification(FOHId, "CTS_FOLLOWUP_HISTORY", "RequestExtension", transferId, folderId,
								fromUserId, toUserId, fromDeptId, toDeptId, text,delegatedfor,dbUtil);
			}
			
			jRet.put("Success", recordInserted);
			
		}
		}catch (Exception e) {
			e.printStackTrace();
		}
		finally {
			if(rs!=null)
			DBUtil.closeRS(rs);
			if(dbUtil!=null)
			DBUtil.close(dbUtil);
		}
		processJsonO(jRet);
	}
	public void cmd_acceptextensionrequest() throws Exception {
		JSONObject jRet = new JSONObject();
		String transferIds = getParamS("transferIds","");
		String folderIds = getParamS("documentIds","");
		
		String transferFromId = getParamS("transferFromId","");
		String transferToId = getParamS("transferToId","");
		String transferFromDeptId = getParamS("transferFromDeptId","");
		String transferToDeptId = getParamS("transferToDeptId","");
		String referenceNumber=getParamS("referenceNumber","");
		
		JSONArray transferIdArray = new JSONArray(transferIds);
		JSONArray folderIdArray = new JSONArray(folderIds);
		String comment = getParamS("comment", "");
		String dueDate = getParamS("dueDate", "");
		String delegatedfor = CurrentESSession.getAttributeString("delegate_for", "");
		String fromUsercode = CurrentESSession.getUserCode();
		DBUtil dbUtil = null;
		Boolean recordInserted=false;
		ResultSet rs = null;
		try{
			dbUtil = new DBUtil("CTS");
		for (int i = 0 ; i<transferIdArray.length();i++){
			folderId=folderIdArray.getString(i);
			transferId=transferIdArray.getString(i);
			FollowUpHistory fuh = new FollowUpHistory(transferId, "AcceptExtensionRequest", comment, fromUsercode, "", delegatedfor, "",dbUtil);
			org.codehaus.jettison.json.JSONObject ret = fuh.insertFollowUpHistory(dbUtil);
			 recordInserted=(Boolean) ret.get("recordInserted");
			if(recordInserted){
				new FollowUp().changeFollowUpEndDate(transferId, dueDate,dbUtil);
				new FollowUp().updateFollowUpExtensionRequest(transferId, "2",dbUtil);
				
				String  FOHId=(String) ret.get("DKEY");
	              String fromUserId=CurrentCTSPreferences.getCtsUserId();
	              String toUserId=transferToId;
	              String fromDeptId=CurrentESSession.getAttributeString("ctsDepartmentID", "");
	              String toDeptId=transferToDeptId;
	              String text=referenceNumber;
						
						CTSNotificationsCenter.saveNotification(FOHId, "CTS_FOLLOWUP_HISTORY", "AcceptExtensionRequest", transferId, folderId,
								fromUserId, toUserId, fromDeptId, toDeptId, text,delegatedfor,dbUtil);
				
			}
			
			jRet.put("Success", recordInserted);
			
		}
		}catch (Exception e) {
			e.printStackTrace();
		}
		finally {
			if(rs!=null)
			DBUtil.closeRS(rs);
			if(dbUtil!=null)
			DBUtil.close(dbUtil);
		}
		processJsonO(jRet);
	}
	public void cmd_closefollowup() throws Exception {
		JSONObject jRet = new JSONObject();
		String transferIds = getParamS("transferIds","");
		String folderIds = getParamS("documentIds","");
		
		String transferFromId = getParamS("transferFromId","");
		String transferToId = getParamS("transferToId","");
		String transferFromDeptId = getParamS("transferFromDeptId","");
		String transferToDeptId = getParamS("transferToDeptId","");
		String referenceNumber=getParamS("referenceNumber","");
		
		JSONArray transferIdArray = new JSONArray(transferIds);
		JSONArray folderIdArray = new JSONArray(folderIds);
		String comment = getParamS("comment", "");
		String delegatedfor = CurrentESSession.getAttributeString("delegate_for", "");
		String fromUsercode = CurrentESSession.getUserCode();
		String closeReason = getParamS("closeReason", "");
		DBUtil dbUtil = null;
		Boolean recordInserted=false;
		ResultSet rs = null;
		try{
			dbUtil = new DBUtil("CTS");
		for (int i = 0 ; i<transferIdArray.length();i++){
			folderId=folderIdArray.getString(i);
			transferId=transferIdArray.getString(i);
			new FollowUp().closeFollowUp(transferId,dbUtil);
			FollowUpHistory fuh = new FollowUpHistory(transferId, "CloseFollowUp", comment, fromUsercode, "", delegatedfor, closeReason,dbUtil);
			org.codehaus.jettison.json.JSONObject ret = fuh.insertFollowUpHistory(dbUtil);
			 recordInserted=(Boolean) ret.get("recordInserted");
			if(recordInserted){
				String  FOHId=(String) ret.get("DKEY");
	              String fromUserId=CurrentCTSPreferences.getCtsUserId();
	              String toUserId=transferToId;
	              String fromDeptId=CurrentESSession.getAttributeString("ctsDepartmentID", "");
	              String toDeptId=transferToDeptId;
	              String text=referenceNumber;
						
						CTSNotificationsCenter.saveNotification(FOHId, "CTS_FOLLOWUP_HISTORY", "CloseFollowUp", transferId, folderId,
								fromUserId, toUserId, fromDeptId, toDeptId, text,delegatedfor,dbUtil);
			}
			
			jRet.put("Success", recordInserted);
		
		}
	}catch (Exception e) {
		e.printStackTrace();
	}
		finally {
			if(rs!=null)
			DBUtil.closeRS(rs);
			if(dbUtil!=null)
			DBUtil.close(dbUtil);
		}
		processJsonO(jRet);
	}
	public void cmd_requeststatement() throws Exception {
		JSONObject jRet = new JSONObject();
		DBUtil dbUtil = null;
		ResultSet rs = null;
		try {
			dbUtil = new DBUtil("CTS");
		String transferIds = getParamS("transferIds","");
		String folderIds = getParamS("documentIds","");
		
		String transferFromId = getParamS("transferFromId","");
		String transferToId = getParamS("transferToId","");
		String transferFromDeptId = getParamS("transferFromDeptId","");
		String transferToDeptId = getParamS("transferToDeptId","");
		String referenceNumber=getParamS("referenceNumber","");
		
		JSONArray transferIdArray = new JSONArray(transferIds);
		JSONArray folderIdArray = new JSONArray(folderIds);
		String comment = getParamS("comment", "");
		String delegatedfor = CurrentESSession.getAttributeString("delegate_for", "");
		String fromUsercode = CurrentESSession.getUserCode();
		for (int i = 0 ; i<transferIdArray.length();i++){
			folderId=folderIdArray.getString(i);
			transferId=transferIdArray.getString(i);
			FollowUpHistory fuh = new FollowUpHistory(transferId, "RequestStatement", comment, fromUsercode, "", delegatedfor, "",dbUtil);
			org.codehaus.jettison.json.JSONObject ret = fuh.insertFollowUpHistory(dbUtil);
			Boolean recordInserted=(Boolean) ret.get("recordInserted");
			if(recordInserted){
				new FollowUp().updateFollowUpStatementRequest(transferId, "1",dbUtil);
				
			  String  FOHId=(String) ret.get("DKEY");
              String fromUserId=CurrentCTSPreferences.getCtsUserId();
              String toUserId=transferToId;
              String fromDeptId=CurrentESSession.getAttributeString("ctsDepartmentID", "");
              String toDeptId=transferToDeptId;
              String text=referenceNumber;
					
					CTSNotificationsCenter.saveNotification(FOHId, "CTS_FOLLOWUP_HISTORY", "RequestStatement", transferId, folderId,
							fromUserId, toUserId, fromDeptId, toDeptId, text,delegatedfor,dbUtil);
			}
			
			jRet.put("Success", recordInserted);
		}
		
			
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			if(rs!=null)
			DBUtil.closeRS(rs);
			if(dbUtil!=null)
			DBUtil.close(dbUtil);
		}
		
		
		
		processJsonO(jRet);
	}
	public void cmd_openfollowup() throws Exception {
		JSONObject jRet = new JSONObject();
		String transferIds = getParamS("transferIds","");
		String folderIds = getParamS("documentIds","");
		
		String transferFromId = getParamS("transferFromId","");
		String transferToId = getParamS("transferToId","");
		String transferFromDeptId = getParamS("transferFromDeptId","");
		String transferToDeptId = getParamS("transferToDeptId","");
		String referenceNumber=getParamS("referenceNumber","");
		
		JSONArray transferIdArray = new JSONArray(transferIds);
		JSONArray folderIdArray = new JSONArray(folderIds);
		String comment = getParamS("comment", "");
		String delegatedfor = CurrentESSession.getAttributeString("delegate_for", "");
		String fromUsercode = CurrentESSession.getUserCode();
		DBUtil dbUtil = null;
		Boolean recordInserted=false;
		ResultSet rs = null;
		try{
			dbUtil = new DBUtil("CTS");
		for (int i = 0 ; i<transferIdArray.length();i++){
			folderId=folderIdArray.getString(i);
			transferId=transferIdArray.getString(i);
			new FollowUp().openFollowUp(transferId,dbUtil);
			FollowUpHistory fuh = new FollowUpHistory(transferId, "OpenFollowUp", comment, fromUsercode, "", delegatedfor, "",dbUtil);
			org.codehaus.jettison.json.JSONObject ret = fuh.insertFollowUpHistory(dbUtil);
			 recordInserted=(Boolean) ret.get("recordInserted");
			if(recordInserted){
				new FollowUp().updateFollowUpStatementRequest(transferId, "1",dbUtil);
				
				  String  FOHId=(String) ret.get("DKEY");
	              String fromUserId=CurrentCTSPreferences.getCtsUserId();
	              String toUserId=transferToId;
	              String fromDeptId=CurrentESSession.getAttributeString("ctsDepartmentID", "");
	              String toDeptId=transferToDeptId;
	              String text=referenceNumber;
						
						CTSNotificationsCenter.saveNotification(FOHId, "CTS_FOLLOWUP_HISTORY", "OpenFollowUp", transferId, folderId,
								fromUserId, toUserId, fromDeptId, toDeptId, text,delegatedfor,dbUtil);
			}
			
			jRet.put("Success", recordInserted);
		}
	}catch (Exception e) {
		e.printStackTrace();
	}
		finally {
			if(rs!=null)
			DBUtil.closeRS(rs);
			if(dbUtil!=null)
			DBUtil.close(dbUtil);
		}
		processJsonO(jRet);
	}
	public void cmd_setfollowupduedate() throws Exception {
		JSONObject jRet = new JSONObject();
		String transferIds = getParamS("transferIds","");
		String folderIds = getParamS("documentIds","");
		JSONArray transferIdArray = new JSONArray(transferIds);
		JSONArray folderIdArray = new JSONArray(folderIds);
		String comment = getParamS("comment", "");
		String dueDate = getParamS("dueDate", "");
		String delegatedfor = CurrentESSession.getAttributeString("delegate_for", "");
		String fromUsercode = CurrentESSession.getUserCode();
		DBUtil dbUtil = null;
		Boolean recordInserted=false;
		ResultSet rs = null;
		try{
			dbUtil = new DBUtil("CTS");
		for (int i = 0 ; i<transferIdArray.length();i++){
			folderId=folderIdArray.getString(i);
			transferId=transferIdArray.getString(i);
			Transfer transfer = new Transfer(transferId);
			new FollowUp().changeFollowUpEndDate(transferId, dueDate,dbUtil);
			FollowUpHistory fuh = new FollowUpHistory(transferId, "ChangeFollowUpEndDate", comment, fromUsercode, "", delegatedfor, "",dbUtil);
			org.codehaus.jettison.json.JSONObject ret = fuh.insertFollowUpHistory(dbUtil);
			 recordInserted=(Boolean) ret.get("recordInserted");
			if(recordInserted){
				
			}
			
			jRet.put("Success", recordInserted);
		}
	}catch (Exception e) {
		e.printStackTrace();
	}
		finally {
			if(rs!=null)
			DBUtil.closeRS(rs);
			if(dbUtil!=null)
			DBUtil.close(dbUtil);
		}
		processJsonO(jRet);
	}
	public void cmd_getfollowuptrackinginformation() throws Exception {
		String transferId = getParamS("transferId","");
		String nodeId = getParamS("nodeId","");
		FollowUpHistory fuh = new FollowUpHistory(transferId);
		processJsonA(fuh.getFollowUpHistory(nodeId));
	}
	
	
	public void cmd_getemailsforfollowup() throws Exception{
		String transferId = getParamS("transferId","");
		String folderId = getParamS("folderId","");
		String nodeId = getParamS("nodeId","");
		String transferFromId = getParamS("transferFromId","");
		String transferToId = getParamS("transferToId","");
		String transferFromDeptId = getParamS("transferFromDeptId","");
		String transferToDeptId = getParamS("transferToDeptId","");
		 String currentUserId=CurrentCTSPreferences.getCtsUserId();
		 String fromEmail="";
			JSONObject obj = new JSONObject();
			JSONArray toEmails  = new JSONArray();
		ResultSet rs = null;
		DBUtil db  = null;
		String sqlQuery = "SELECT * FROM TAKAMOL_PORTAL..CSUSER WHERE DKEY = "+currentUserId;
		
		try{
			db = new DBUtil("CTS");
			rs = db.execQuery(sqlQuery);
			while(rs.next()){
			
				fromEmail=rs.getString("EMAIL");
			
			}
			String recId="";
			String recDeptId="";
			if(nodeId.equals("6635")){

				recId=transferFromId;
				recDeptId=transferFromDeptId;
			}else{
				
				recId=transferToId;
				recDeptId=transferToDeptId;
			}
			
			
			if(recId!=null && !recId.isEmpty()){
				sqlQuery = "SELECT * FROM TAKAMOL_PORTAL..CSUSER WHERE DKEY = "+Integer.parseInt(recId);
				rs = db.execQuery(sqlQuery);
				while(rs.next()){
					JSONObject object = new JSONObject();
					String toEmail=rs.getString("EMAIL");
					object.put("toEmail", toEmail);
					toEmails.put(object);
				}
			}else{
				
				sqlQuery = "SELECT * FROM TAKAMOL_PORTAL..CSUSER  WHERE DKEY in (select userkey from TAKAMOL_PORTAL..CSUSERROLES where ROLEKEY="+Integer.parseInt(recDeptId)+" and IS_MANAGER='true' and USERKEY not in ("+currentUserId+"))";
				rs = db.execQuery(sqlQuery);
				while(rs.next()){
					JSONObject object = new JSONObject();
					String toEmail=rs.getString("EMAIL");
					if(toEmail!=null && !toEmail.isEmpty()){
					object.put("toEmail", toEmail);
					toEmails.put(object);
					}
				}
			}
			
			
			
			
		}finally{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		obj.put("fromEmail", fromEmail);
		obj.put("toEmails", toEmails);
		processJsonO(obj);
	}
}


