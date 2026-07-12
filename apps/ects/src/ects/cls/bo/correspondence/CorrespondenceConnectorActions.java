package ects.cls.bo.correspondence;

 import java.io.File;
import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import ects.cls.bo.transfer.TransferBO;
import ects.cls.bo.transfer.impl.TransferBOImpl;
import ects.cls.dao.LinkDAO;
import ects.cls.dao.PhysicalAttachmentsDAO;
import ects.pdfjs.Servlet.EctsAnnotationsServlet;
import es.cls.constants.CtsStaticData;
import es.cls.constants.LookupBean;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.CTSArchiveStructure;
import es.cls.ctsc.objects.Correspondence.CSFOLDER_CTSC;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.doc.ESDocAPI;
import es.cls.fld.Folder;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import es.esclation.procedure.AddFolderProcedure;
import es.esclation.procedure.EsclationApproveService;
import es.ux.stamp.GenerateDocumentBarcode;

public class CorrespondenceConnectorActions extends BaseDispatcher {
	
	public void cmd_savedocument() throws Exception {
		
		String metadataReq = getParamS("metadata", "");
		String documentId = getParamS("documentId", "");
		boolean isDraft = getParamB("isDraft", true);
    	
		JSONObject metadataJson = new JSONObject(metadataReq);
		String referenceNumber = "";
		
		Map<String, String> metadata = new HashMap<String, String>();
		List<Map<String, String>> linkTableData = new ArrayList<Map<String, String>>();
		JSONArray mainMetadata = (JSONArray)metadataJson.get("main-section");
		JSONArray personsJsonArray = null;
		JSONArray casesJsonArray = null;
		for(int i=0; i<mainMetadata.length(); i++)
	    {
	    	JSONObject tableMetadata = mainMetadata.getJSONObject(i);
	    	
	    	String code = tableMetadata.getString("id");
	    	String value = tableMetadata.getString("value").equals("null") || tableMetadata.getString("value").equals("") ? null : tableMetadata.getString("value");
	    	
	    	if(tableMetadata.has("LINK_TABLE"))
	    	{
	    		JSONObject linkTableObj = tableMetadata.getJSONObject("LINK_TABLE");
	    		Map<String, String> linkTableMap = populateLinkTableData(linkTableObj, value);
	    		linkTableData.add(linkTableMap);
	    	}
	    	else
	    	{
	    		metadata.put(code, value);
	    	}
	    }
		
		boolean exists = false;
		if(StringUtils.isEmpty(metadata.get("REFERENCE_NUMBER")))
		{
			exists = isExtIncDocumentRegistered(metadata, "");
		}
		
		if(!exists)
		{
			if(metadataJson.has("extra-section"))
			{
				JSONArray extraMetadataObj = (JSONArray)metadataJson.get("extra-section");
				for(int i=0; i<extraMetadataObj.length(); i++)
				{
					JSONObject tableMetadata = extraMetadataObj.getJSONObject(i);
					
					String code = tableMetadata.getString("id");
					String value = tableMetadata.getString("value");
					
					if(tableMetadata.has("LINK_TABLE"))
					{
						JSONObject linkTableObj = tableMetadata.getJSONObject("LINK_TABLE");
						Map<String, String> linkTableMap = populateLinkTableData(linkTableObj, value);
						linkTableData.add(linkTableMap);
					}
					else if(tableMetadata.has("PERSONS")) {
						personsJsonArray = tableMetadata.getJSONArray("PERSONS");
					}
					else if(tableMetadata.has("CASES")) {
						casesJsonArray = tableMetadata.getJSONArray("CASES");
					}
					else
					{
						metadata.put(code, value);
					}
				}
			}
			
			// Apply Esclation business 
			JSONObject formObj = new JSONObject();
			formObj.put("folderId", documentId);
			formObj.put("PRIORITY", metadata.get("PRIORITY"));
			formObj.put("TYPE", metadata.get("TYPE"));
			formObj.put("SOURCE", metadata.get("SOURCE") == null ? "" : metadata.get("SOURCE"));
			formObj.put("PERIOD", metadata.get("PERIOD") == null ? "" : metadata.get("PERIOD"));
			formObj.put("IS_REPLY_REQUIRED", metadata.get("IS_REPLY_REQUIRED"));
			formObj.put("MAIN_SUBJECT", metadata.get("MAIN_SUBJECT") == null ? "" : metadata.get("MAIN_SUBJECT"));
			//applyEscalation(formObj, metadata);
			
			List<Map<String, String>> links = new ArrayList<Map<String, String>>();
			if(metadata.get("PRIVACY") != null && !metadata.get("PRIVACY").toString().equals("4")) 
			{
			    if(metadataJson.has("links-section"))
				{
					JSONArray linksSection = (JSONArray)metadataJson.get("links-section");
					for(int i=0; i<linksSection.length(); i++)
					{
						JSONObject tableMetadata = linksSection.getJSONObject(i);
						
						String linkedDocId = tableMetadata.getString("LINKED_FOLDER_ID");
						String linkedType = tableMetadata.getString("LINKEDED_FOLDER_TYPE");
						int islinked = Boolean.valueOf(tableMetadata.getString("ISLINKED")) ? 1 : 0;
						
						Map<String, String> link = new HashMap<String, String>();
						link.put("LINKED_FOLDER_ID", linkedDocId);
						link.put("LINKED_FOLDER_TYPE", linkedType);
						link.put("ISLINKED", String.valueOf(islinked));
						
						links.add(link);
					}
				}
			}
			
			List<Map<String, String>> physicalAttachments = new ArrayList<Map<String, String>>();
			if(metadataJson.has("physAttachments-section"))
			{
				JSONArray physicalAttachmentsSection = (JSONArray)metadataJson.get("physAttachments-section");
				for(int i=0; i<physicalAttachmentsSection.length(); i++)
				{
					JSONObject tableMetadata = physicalAttachmentsSection.getJSONObject(i);
					
					String type = tableMetadata.getString("ATT_TYPE");
					String description = tableMetadata.getString("ATT_DESCRIPTION");
					String quantity = tableMetadata.getString("ATT_QUANTITY");
					
					Map<String, String> physicalAtt = new HashMap<String, String>();
					physicalAtt.put("ATT_TYPE", type);
					physicalAtt.put("ATT_DESCRIPTION", description);
					physicalAtt.put("ATT_QUANTITY", quantity);
					
					physicalAttachments.add(physicalAtt);
				}
			}
			
			CorrespondenceBO correspondenceManager = new CorrespondenceBO();
			JSONObject registeredDoc = correspondenceManager.registerDocument(documentId, metadata, linkTableData, links, isDraft, personsJsonArray, casesJsonArray);
			referenceNumber = registeredDoc.getString("REFERENCE_NUMBER");
			
			DBUtil db  = null;
			try
			{
				db = new DBUtil("CTS");
				db.setAutoCommit(false);
				
				LinkDAO linkDao = new LinkDAO(db);
				PhysicalAttachmentsDAO physicalAttachmentsDao = new PhysicalAttachmentsDAO(db);
				
				correspondenceManager.removeExistingLinksAndAttachments(documentId, linkDao, physicalAttachmentsDao);
				correspondenceManager.addLinkedDocs(documentId, links, linkDao);
				correspondenceManager.addPhysicalAttachments(documentId, physicalAttachments, physicalAttachmentsDao);
				
				db.commit();
				db.setAutoCommit(true);
				
				JSONObject responseObj = new JSONObject();
				responseObj.put("referenceNumber", referenceNumber);
				
				if(registeredDoc.has("DECISION_REFERENCE_NUMBER"))
				{
					String decisionReferenceNumber = registeredDoc.getString("DECISION_REFERENCE_NUMBER");
					responseObj.put("decisionReferenceNumber", decisionReferenceNumber);
				}
				
				responseObj.put("exists", "false");
				processJsonO(responseObj);
			}
			catch(Exception e) {
				e.printStackTrace();
				db.getConnection().rollback();
				db.setAutoCommit(true);
				throw new Exception();
			}
			finally {
				db.commit();
				db.setAutoCommit(true);
				DBUtil.close(db);
			}
		}
		else
		{
			JSONObject responseObj = new JSONObject();
			responseObj.put("exists", "true");
			processJsonO(responseObj);
		}
	}
	
	private boolean isExtIncDocumentRegistered(Map<String, String> metadata, String folderId) {
		
		boolean exists = false;
		String externalReference = metadata.get("EXTERNAL_REFERENCE");
		String externalReferenceDate = metadata.get("EXTERNAL_REF_DATE");
		if(StringUtils.isNotEmpty(externalReference) && StringUtils.isNotEmpty(externalReferenceDate)) {
			String source = metadata.get("SOURCE");
			String externalReferenceYear = externalReferenceDate.split("-")[2];
			String referenceNumber = SqlTool.selectOneString("CTS", "SELECT REFERENCE_NUMBER FROM CSFOLDER WHERE SOURCE = '" + source + "' AND EXTERNAL_REFERENCE = '" + externalReference + "' AND EXTERNAL_REF_DATE = '" + externalReferenceDate + "'");
			exists = referenceNumber != null;
		}
		return exists;
	}
	
	private Map<String, String> populateLinkTableData(JSONObject linkTableObj, String value) throws JSONException
	{
		Map<String, String> linkTableMap = new HashMap<String, String>();
		linkTableMap.put("linkTable", linkTableObj.getString("linkTable"));
		linkTableMap.put("dbName", linkTableObj.getString("dbName"));
		linkTableMap.put("linkKey", linkTableObj.getString("linkKey"));
		linkTableMap.put("linkColumn", linkTableObj.getString("linkValue"));
		linkTableMap.put("value", value);
		
		return linkTableMap;
	}
	
	public void cmd_getdocumentattachements() throws Exception {
		@SuppressWarnings("unused")
		String token = getParamS("token", "");
		String documentId = getParamS("documentId", "");
		String transferId = getParamS("transferId", "");
		String viewMode = getParamS("viewMode", "");
		
		// TODO: get parent transfer id as parameter and remove the query
		String parentTransferId = SqlTool.selectOneString("CTS", "SELECT PARENT_TRANSFER FROM CTS_TRANSFER WHERE DKEY = " + transferId);
		
		AttachmentBO attachmentManager = new AttachmentBO();
		JSONArray documentAttachments = attachmentManager.getFolders(documentId, transferId,  parentTransferId, viewMode);
		processJsonO(new JSONObject().put("GetDocumentAttachementsResult", attachmentManager.processAttachments(documentAttachments)));
	}
	
 	public void cmd_getattachment() throws Exception {
 		
		String itemId = getParamS("itemId", "");
		String withBarcode = getParamS("withBarcode", "");
		String withWatermark = getParamS("withWatermark", "");
		
 		ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/" + itemId);
		
 		String usercode = CurrentESSession.getAttributeString("ctsUser", "");
		String tmpUrl = null;
		
		File docFile = docApi.getFile();
		if(withBarcode.equals("1")) {
			GenerateDocumentBarcode gdb = new GenerateDocumentBarcode();
			HashMap map = getDocumentData(docApi.getRecord().getRecordKey());
			docFile = gdb.getDocWithBarcode(docApi, map);
		}
		
		TmpFile tmpFile = TmpFile.createNew(docFile.getName(), ".pdf", true);
		FileUtils.copyFile(docFile, tmpFile.getFileObject());
		String tmpFileName = tmpFile.getFileObject().getName();
		if(withWatermark.equals("1")) {
			EctsAnnotationsServlet s = new EctsAnnotationsServlet();
			String response = s.addWatermark(tmpFileName, usercode, "/tmp/", "", "");
			if (response.equals("done")) {
				tmpFileName = usercode + tmpFileName;
			}
			tmpUrl = clsStaticData.getESContext() + "/temp/" + tmpFileName;
		}
		else {
			tmpUrl = clsStaticData.getESContext() + "/tmp/" + tmpFileName;
		}
		
 		processString(tmpUrl);
 	}
 	
 	public void cmd_multitransferswithstringdocumentids() throws Exception {
		String data = getParamS("data", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		org.json.JSONObject jsonData = new org.json.JSONObject(data);
		String documentId = jsonData.getString("document");
		String transferId = jsonData.getString("parentTransfer");
		String[] documentsIds = documentId.split(",");
		String[] transferIds = transferId.split(",");
		String refNumber = ""; 
		String fromWhere = "";
		String isceda="";
		  if(jsonData.has("fromWhere")){
			  
			  fromWhere=  jsonData.getString("fromWhere");
		  }
		
		if("Search".equals(fromWhere) || "SearchCC".equals(fromWhere))
		{
			jsonRet.put("MultiTransfersWithStringDocumentIdsResult", Transfer.createMultiTransfersSearch(data,fromWhere));
		}
		else
		{
			TransferBOImpl theBO = new TransferBOImpl();
			jsonRet.put("result", theBO.CreateMultiTransfer(data , transferId));
		}

		try
		{
			CTSMail.sendMailForTransfer(data);
		}
		catch(Exception ex)
		{
			// Ignore the exception as it is printed out inside the sendMailForTransfer() method.
		}
		
		processJsonO(jsonRet);
//		for (int i = 0; i < documentsIds.length; i++) 
//		{
//		    Folder f = new Folder(documentsIds[i]);
//			refNumber = f.getStringAttribute("REFERENCE_NUMBER");
//			isceda=f.getStringAttribute("ISCEDA");
//			jsonData.put("isceda", isceda);
//			data=jsonData.toString();
//		}
	}
 	
 	public void cmd_sendtoreceivingentities() throws Exception
	{
        String token  = getParamS("token", "");
        String documentId  = getParamS("documentId", "");
        String transferId  = getParamS("transferId", "");
        String circularTo  = getParamS("circularTo", "");
        String from        = getParamS("from", "");
        
		String delegatedUserGctId  	   = "";
		String delegatedDeptId  	   = "";
		String note = "";
		
//		PSDManager manager = new PSDManager();
//		manager.sendToReceivingEntities(transferId, note, documentId, delegatedUserGctId, delegatedDeptId,token);
		TransferBOImpl theBO = new TransferBOImpl();
		if("grid".equalsIgnoreCase(from))
		{
			theBO.SendTransfer(transferId , documentId,token,from);
		}
		else
		{
			theBO.SendTransfer(transferId , documentId,token);
		}
		
		String branchId = "";
		
//		if(!circularTo.isEmpty()) {
//				if( circularTo.equals("1")) {
//					branchId =CurrentESSession.getAttributeString("branch_id", "");
//				}
//				
//				Hashtable<String, Object> metadata1 = new Hashtable<String, Object>();
//				Record CtsTransferRecord = new Record("CTS", "CTS_TRANSFER");
//				metadata1.put("#ukvalue#", transferId);
//				metadata1.put("TRANSFER_STATUS", "Inbox_All");
//				metadata1.put("CIRCULAR_BRANCH", branchId);
//				
//				CtsTransferRecord.addRecord(metadata1, new UpdateLinksAndFT());
//				CtsTransferRecord.execute(new UpdateLinksAndFT());
//		}
		
//		YesserManager yesserManager = new YesserManager();
//		yesserManager.sendOutgoing(documentId, false);
		
		processString("true");		
 		TransferBOImpl transferBO = new TransferBOImpl();
        transferBO.archiveOutGoingTransfers(documentId);
	}
 	
 	public void cmd_sendcircularall() throws Exception
 	{
 		String token  = getParamS("token", "");
 		String documentId  = getParamS("documentId", "");
 		String transferId  = getParamS("transferId", "");
 		SqlTool.execute("CTS", "update CTS_TRANSFER set TRANSFER_STATUS = 'InboxAll' where dkey = " + transferId);
 		processString("true");
 	}
 	
 	public void cmd_getattachmentstructures() throws Exception {
 		
 		CorrespondenceBO correspondenceBO = new CorrespondenceBO();
 		processJsonA(correspondenceBO.getAllAttachmentStructures());
 	}
 	
 	public void cmd_getattachmenttypes() throws Exception {
 		
 		CorrespondenceBO correspondenceBO = new CorrespondenceBO();
 		processJsonA(correspondenceBO.getAllAttachmentTypes());
 	}
 	
 	public void cmd_savelink() throws Exception {
		String documentId = getParamS("documentId", "");
		String linkId = getParamS("linkId", "");
		String linkedFolderType = getParamS("linkedFolderType", "");
		int islinked = Boolean.valueOf(getParamS("isLinked", "")) ? 1 : 0;
		List<Map<String, String>> links = new ArrayList<Map<String, String>>();
		    	
		Map<String, String> link = new HashMap<String, String>();
		link.put("LINKED_FOLDER_ID", linkId);
		link.put("LINKED_FOLDER_TYPE", linkedFolderType);
		link.put("ISLINKED", String.valueOf(islinked));

		links.add(link);
		
		DBUtil db  = null;
		try
		{
			db = new DBUtil("CTS");
			db.setAutoCommit(false);
			
			LinkDAO linkDAO = new LinkDAO(db);
			
			CorrespondenceBO correspondenceManager = new CorrespondenceBO();
			correspondenceManager.addLinkedDocs(documentId, links,linkDAO);
			
			db.commit();
			db.setAutoCommit(true);
			processString("true");
		}
		catch(Exception e) {
			e.printStackTrace();
			db.getConnection().rollback();
			db.setAutoCommit(true);
			throw new Exception();
		}
		finally {
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
	}
	
	public void cmd_getdocumentlinks() throws Exception {
		
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String dPortalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		
		String documentId = getParamS("documentId", "");
		
		JSONArray jsonAr  = new JSONArray();
		DBUtil db = null;
		ResultSet rs = null;
		try
		{
			db = new DBUtil("CTS");
			
			StringBuilder query = new StringBuilder();
			query.append(" SELECT f.dkey, f.type, f.reference_number, l.LINKED_FOLDER_TYPE, l.folder_id, l.LINKED_FOLDER_ID, 'mainLink' AS classification, ");
			if(db.getJDBCDriverInfo().isSqlServer()){
				query.append(" (SELECT concat(R.FIRSTNAME_AR ,' ', R.LASTNAME_AR) FROM "+dPortalSchema+".CSUSER R WHERE R.USERCODE = l.LINKED_BY) AS LINKED_BY ");
			}
			else{
				query.append(" (SELECT R.FIRSTNAME_AR ||' '|| R.LASTNAME_AR FROM "+dPortalSchema+".CSUSER R WHERE R.USERCODE = l.LINKED_BY) AS LINKED_BY ");
			}
			query.append(" FROM cts_folder_link l JOIN csfolder f ON l.linked_folder_id = f.dkey WHERE l.folder_id = " + documentId);
			query.append(" UNION (SELECT f.dkey, f.type, f.reference_number, l.LINKED_FOLDER_TYPE, l.folder_id, l.LINKED_FOLDER_ID, ");
			if(db.getJDBCDriverInfo().isSqlServer()){
				query.append(" 'reverseLink' AS classification , (SELECT concat(R.FIRSTNAME_AR ,' ', R.LASTNAME_AR) FROM "+dPortalSchema+".CSUSER R WHERE R.USERCODE = l.LINKED_BY) AS LINKED_BY  FROM cts_folder_link l JOIN csfolder f ON l.folder_id = f.dkey ");
			}
			else{
				query.append(" 'reverseLink' AS classification , (SELECT R.FIRSTNAME_AR ||' '|| R.LASTNAME_AR FROM "+dPortalSchema+".CSUSER R WHERE R.USERCODE = l.LINKED_BY) AS LINKED_BY  FROM cts_folder_link l JOIN csfolder f ON l.folder_id = f.dkey ");
			}
			query.append(" WHERE l.LINKED_FOLDER_ID = "+documentId+" ) ORDER BY classification ");
			
			rs = db.execQuery(query.toString());
			
			while(rs.next())
			{
				JSONObject obj = new JSONObject();
				obj.put("id", rs.getString("DKEY"));
				obj.put("type", clsStaticData.transKeyWord(rs.getString("TYPE"), "AR"));
				obj.put("referenceNumber", rs.getString("REFERENCE_NUMBER"));
				obj.put("linkedFolderType", rs.getString("LINKED_FOLDER_TYPE"));
				obj.put("classification", rs.getString("classification"));
				obj.put("linkedBy", rs.getString("LINKED_BY"));
				jsonAr.put(obj);
			}
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		processJsonA(jsonAr);
	}
	
	public void cmd_deletelink() throws Exception {
		String documentId = getParamS("documentId", "");
		String linkDocumentId = getParamS("linkDocumentId", "");
		CorrespondenceBO correspondenceManager = new CorrespondenceBO();
		correspondenceManager.removeLink(documentId, linkDocumentId);
		processString("true");
	}
	
	public void cmd_filingplanlist() throws Exception {
		
		CorrespondenceBO correspondenceBO = new CorrespondenceBO();
		processJsonA(correspondenceBO.getFilingPlan());
	}
	
	public void cmd_addfilingplan() throws Exception {
		String nodeText = getParamS("nodeText", "");
		String parentId = getParamS("parentId", "");
		String nodeLevel = getParamS("nodeLevel", "");
		String nodeType = getParamS("nodeType", "");
		CTSArchiveStructure obj = new CTSArchiveStructure();
		obj.addFilingPlan(nodeText, "", parentId, nodeLevel, nodeType);
		
		String addedNodeId = SqlTool.selectOneString("CTS", "select MAX(DKEY) from cts_arch_struct");
		processString(addedNodeId);
	}
	
	public void cmd_editfilingplan() throws Exception {
		String nodeId = getParamS("nodeId", "");
		String nodeText = getParamS("nodeText", "");
		CTSArchiveStructure obj = new CTSArchiveStructure(nodeId);
		obj.editFilingPlan(nodeText, "" , "");
	}	
	
	public void cmd_deletefilingplan() throws Exception {
		String nodeId = getParamS("nodeId", "");
		new CTSArchiveStructure(nodeId).delete();
	}
	
	public void cmd_checkdocumentexisting() throws Exception {
		String externalReferenceNumber = getParamS("externalReferenceNumber", "");
		String External_Ref_Date_Hijri = getParamS("EXTERNAL_REF_DATE_HIJRI", "");
		String sendingEntity = getParamS("sendingEntity", "");
		String hijriYear = getParamS("hijriYear", "");
		String result = "";
		int index = 0;
		String sql = "select Reference_Number from csfolder where  year = '" + hijriYear+"'  and    external_reference like '" + externalReferenceNumber
				+ "' and REFERENCE_NUMBER is not null   and source =     '" + sendingEntity + "' ";
		DBUtil db = null;
		ResultSet res = null;
		try {
			db = new DBUtil("CTS");
			res = db.execQuery(sql);
			while (res != null && res.next()) {
				if(index != 0){
					result +=" , ";
				}
				result += res.getString("Reference_Number");
 				index++;
			}
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		processString(result);
	}
	
	public void cmd_getdraftsendingrules() throws Exception {
		System.out.println("CorrespondenceConnectorActions - cmd_getdraftsendingrules() - search : "+getParamS("search", ""));
		System.out.println("CorrespondenceConnectorActions - cmd_getdraftsendingrules() - creatorDeptType : "+getParamS("creatorDeptType", ""));
		CorrespondenceBO correspondenceBO = new CorrespondenceBO();
		processJsonA(correspondenceBO.getDraftSendingRules(getParamS("search", ""), getParamS("creatorDeptType", "")));
	}
	
	private void applyEscalation(JSONObject formObj , Map<String, String> metadata ) throws Exception
	{
		int isReplyRequired = 0;
		int period = 0;

		if (!formObj.isNull("IS_REPLY_REQUIRED")) {
			isReplyRequired = Integer.valueOf((String) formObj.get("IS_REPLY_REQUIRED"));

			if (formObj.getLong("PRIORITY") >= 4) {
				isReplyRequired = 1;
			}

			metadata.put("IS_REPLY_REQUIRED", String.valueOf(isReplyRequired));
		}

		if (!formObj.isNull("PERIOD") &&  !"".equals(formObj.get("PERIOD")) ) {

			period = Integer.valueOf(formObj.get("PERIOD").toString());
			metadata.put("PERIOD", String.valueOf(period));
		}
		
		String folderId =  (String) formObj.get("folderId");
		Folder folder = new Folder(folderId);

		DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

		Calendar cal = Calendar.getInstance();
		cal.setTime(dateFormat.parse((String) folder.getAttribute("CREATION_DATE")));
		Date creationDate = cal.getTime();

		Date currDate = new Date();
		long diff = currDate.getTime() - creationDate.getTime();
		int diffDays = (int) (diff / (24 * 60 * 60 * 1000));
		if(diffDays < 3)
		{
			AddFolderProcedure addFolderProcedure = new AddFolderProcedure();
			if(isReplyRequired > 0)
			{
				if(!formObj.isNull("TYPE")  && ("Incoming".equals(formObj.get("TYPE")) || "Internal".equals(formObj.get("TYPE"))))
				{
					String branch_id=CurrentESSession.getAttributeString("branch_id", "");
					org.json.JSONObject obj = addFolderProcedure.checkFolderEsclation(formObj,branch_id);

					if (obj != null) {
						if (period == 0) {
							period = obj.getInt("period");
						}

						String dueDate = addFolderProcedure.addEvent(obj.getLong("id"), Long.parseLong((String) formObj.get("folderId")), period, dateFormat.format(creationDate));
						metadata.put("FOLDER_DUEDATE", dueDate);
						metadata.put("FOLDER_HIJRIDUEDATE", PSDManager.convertDateToHijri(dueDate));
				
					}else{
						addFolderProcedure.deleteEvent(Long.parseLong((String) formObj.get("folderId")));
					}
				}
			}
			else
			{
				cal.add(Calendar.DATE, 1);					
				metadata.put("FOLDER_DUEDATE", dateFormat.format(cal.getTime()));
				addFolderProcedure.deleteEvent(Long.parseLong((String) formObj.get("folderId")));
			}
		}
		else
		{
			int currPeriod = folder.getAttribute("PERIOD") == null ? 0 : Integer.parseInt((String) folder.getAttribute("PERIOD"));
			int currIsReplyRequired = folder.getAttribute("IS_REPLY_REQUIRED") == null ? 0 : Integer.parseInt((String) folder.getAttribute("IS_REPLY_REQUIRED"));
			long currPriority = Long.parseLong((String) folder.getAttribute("PRIORITY"));

			int updatedPeriod = period == 0 ? 0 : Integer.parseInt((String) formObj.get("PERIOD"));
			int updatedIsReplyRequired = isReplyRequired == 0 ? 0 : isReplyRequired;
			long updatedPriority = Long.parseLong((String) formObj.get("PRIORITY"));

			if (currIsReplyRequired != updatedIsReplyRequired || currPeriod != updatedPeriod || currPriority != updatedPriority) {

				EsclationApproveService approveService = new EsclationApproveService();

				boolean result = approveService.checkOpenedEsclationApproveByFolderId(Long.parseLong(folderId));

				if (!result) {
					approveService.addEsclationApproveRecord(Long.parseLong(folderId),
							CurrentESSession.getUserCode(), updatedPeriod, updatedIsReplyRequired, updatedPriority, "2");
				}

				metadata.put("PERIOD", String.valueOf(currPeriod));
				metadata.put("IS_REPLY_REQUIRED", String.valueOf(currIsReplyRequired));
				metadata.put("PRIORITY", String.valueOf(currPriority));
				metadata.put("FOLDER_DUEDATE", String.valueOf(folder.getAttribute(CSFOLDER_CTSC.FOLDER_DUEDATE)));

			}
		}
	}
	
	private HashMap getDocumentData(String docRecordKey) {
		HashMap map = new HashMap();
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		SqlTool.selectOneRecordToMap("CTS", "select f.REFERENCE_NUMBER, f.CREATION_DATE_HIJRI,f.CREATION_DATE, f.ATTACHMENT_DESCRIPTION "
				+ "from "+ctsSchema+".CTS_ATTACHMENT at, "+ctsSchema+".csfolder f where at.folder_id = f.dkey and at.dkey ="+docRecordKey,map);
		return map;
	}
	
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
	
	public void cmd_getdocumentbyid() throws Exception {
		String documentId = getParamS("documentId", "");
		String category = getParamS("category", "");
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String dPortalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		HashMap map = new HashMap();
		String query = "select F.REFERENCE_NUMBER,F.SERVICE_TYPE,F.MAIN_SUBJECT,M.SUBJ_NAME_AR,F.LABEL,F.SECRECY,F.PRIVACY,F.IMPORTANCE,F.PRIORITY,"
				+ "F.FOLDER_DUEDATE,F.FOLDER_HIJRIDUEDATE,F.ATTACHMENT_DESCRIPTION,O.BODY,F.EXTERNAL_REFERENCE,F.EXTERNAL_REF_DATE_HIJRI,F.EXTERNAL_REF_DATE,F.CCINTERNAL,"
				+ "F.SENDING_TYPE,F.SOURCE,E.ORG_NAME_AR AS SOURCE_AR ";
		if(category.equalsIgnoreCase("incoming")) {
			query += ",F.TARGET,R.DESCRIPTION_AR AS TARGET_AR ";
		}
		else if(category.equalsIgnoreCase("outgoing")) {
			query += ",F.TARGET,E2.ORG_NAME_AR AS TARGET_AR ";
		}
		query += " from csfolder F left join cts_main_subject M on F.MAIN_SUBJECT = M.DKEY left join OTHERS O on F.DKEY = O.FOLDER_ID "
				+ " left join CTS_EXT_ORGANIZATION E on E.DKEY = F.SOURCE ";
		if(category.equalsIgnoreCase("incoming")) {
			query += " left join "+dPortalSchema+".CSROLE R on R.DKEY = F.TARGET ";
		}
		else if(category.equalsIgnoreCase("outgoing")) {
			query += " left join CTS_EXT_ORGANIZATION E2 on E2.DKEY = F.TARGET ";
		}
		query += " where F.dkey = " + documentId;
		SqlTool.selectOneRecordToMap("CTS", query, map);
		JSONObject result = new JSONObject(map);
		processJsonO(new JSONObject().put("result", result));
	}

 	public void cmd_savecitizen() throws Exception {
        String nationalId  = getParamS("nationalId", "");
        String name  = getParamS("name", "");
        String mobile  = getParamS("mobile", "");
        String nationality  = getParamS("nationality", "");
				
		Hashtable<String, Object> metadata = new Hashtable<String, Object>();
		Record record = new Record("CTS", "CTS_CITIZENS");
		metadata.put("CITIZEN_NATIONAL_ID", nationalId);
		metadata.put("CITIZEN_NAME", name);
		metadata.put("CITIZEN_MOBILE_NUM", mobile);
		metadata.put("CITIZEN_NATIONALITY", nationality);
		String id=getParamS("id", "");
		HashMap map = new HashMap<String, String>();
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		SqlTool.selectOneRecordToMap("CTS", "select dkey ,CITIZEN_NATIONAL_ID "
				+ "from "+ctsSchema+".CTS_CITIZENS  where DKEY  ="+ id ,map);
		String updatePerson=CurrentESSession.getAttributeString("CAN_UPDATE_PERSON", "");
		if(updatePerson.equalsIgnoreCase("TRUE")) { 
	if(!map.isEmpty()) {
		SqlTool.execute("CTS", "update "+ctsSchema+".CTS_CITIZENS set CITIZEN_NAME = '" + name 
				+"' , CITIZEN_MOBILE_NUM = '"+ mobile +"' , CITIZEN_NATIONALITY = '"+ nationality +"' , CITIZEN_NATIONAL_ID = '"+nationalId
				+"' where DKEY = '" + id +"'");
	 id=(String) map.get("DKEY");
	}
		}else {
		
		record.addRecord(metadata, new UpdateLinksAndFT());
		record.execute(new UpdateLinksAndFT());
		 id = record.getFirstKey();
	}
		

		processString(id);
	}
 	
 	
 	
 	
 	public void cmd_checkusertransferpermission() throws Exception {
       
 		String transferId  = getParamS("transferId", "");
        
        TransferBO transferBO = new TransferBOImpl();
        JSONObject object = new JSONObject();
        object.put("result", transferBO.checkUserTransferPermission(transferId));
		processJsonO(object);
	}
 	
 	public void cmd_getprivacyandpriority() throws Exception {
        
 		JSONObject fobj = new JSONObject();
		
		JSONArray jsonPrivacies = new JSONArray();
		JSONArray jsonPriorties = new JSONArray();
		
		DBUtil dbUtil = null;
		ResultSet rs = null;
		String sql = "";
		
		
		try {
			
			dbUtil = new DBUtil("CTS");
			
			Map<String, List<LookupBean>> ctsLookupMap = CtsStaticData.getInstance().getCtsLookupMap();
			//GET Priorties
			
				if (ctsLookupMap != null && ctsLookupMap.get("PRIORITY") != null) 
				{
					List<LookupBean> cachedLst = ctsLookupMap.get("PRIORITY");
					for (LookupBean lookupBean : cachedLst) 
					{

						JSONObject obj = new JSONObject();
						obj.put("Value", String.valueOf(lookupBean.getId()));
						obj.put("Text", lookupBean.getDescriptionEn());
						obj.put("TextAr", lookupBean.getDescriptionAr());
						jsonPriorties.put(obj);
					}
				}
				else
				{
					sql = "SELECT DKEY , PRIORITY_NAME , PRIORITY_NAME_AR FROM CTS_TRANSFER_PRIORITY ";
					rs = dbUtil.execQuery(sql);
					while (rs.next()) {
						JSONObject obj = new JSONObject();
						obj.put("Value", rs.getString("DKEY"));
						obj.put("Text", rs.getString("PRIORITY_NAME"));
						obj.put("TextAr", rs.getString("PRIORITY_NAME_AR"));
						jsonPriorties.put(obj);
					}
				}
				
				//GET Privacies
				if (ctsLookupMap != null && ctsLookupMap.get("PRIVACY") != null) 
				{
					List<LookupBean> cachedLst = ctsLookupMap.get("PRIVACY");
					for (LookupBean lookupBean : cachedLst) 
					{

						JSONObject obj = new JSONObject();
						obj.put("Value", String.valueOf(lookupBean.getId()));
						obj.put("Text", lookupBean.getDescriptionEn());
						obj.put("TextAr", lookupBean.getDescriptionAr());
						jsonPrivacies.put(obj);
					}
				}
				else
				{
					sql = "select DKEY,PRIVACY_NAME_AR, PRIVACY_NAME_EN from cts_privacy ";
					rs = dbUtil.execQuery(sql);
					while (rs.next()) {
						JSONObject obj = new JSONObject();
						obj.put("Value", rs.getString("DKEY"));
						obj.put("Text", rs.getString("PRIVACY_NAME_EN"));
						obj.put("TextAr", rs.getString("PRIVACY_NAME_AR"));
						jsonPrivacies.put(obj);
					}
				}
				
				
				
				fobj.put("Priorties", jsonPriorties);
				fobj.put("Privacies", jsonPrivacies);
			
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		
		processJsonO(fobj);
	}
 	
	/*
	 * public void cmd_archivecorrespondence() throws Exception {
	 * 
	 * String Label = getParamS("Label", ""); String H_date = getParamS("H_date",
	 * ""); String G_date = getParamS("G_date", ""); String Notes =
	 * getParamS("Notes", ""); String transferId = getParamS("transferId", "");
	 * TransferBOImpl transferBO = new TransferBOImpl(); JSONObject object = new
	 * JSONObject(); object.put("result",
	 * transferBO.ArchiveTransfer(Label,H_date,G_date,Notes,transferId));
	 * processJsonO(object); }
	 */
 	
 	
 	
 	public void cmd_archivecorrespondence() throws Exception {
       	String transferId  = getParamS("transferId", "");
 		TransferBOImpl transferBO = new TransferBOImpl();
        JSONObject object = new JSONObject();
        object.put("result", transferBO.archiveOldClosedTransfers(transferId));
		processJsonO(object);
	}
 	
 	public void cmd_archiveoutgoingcorrespondence() throws Exception {
       	String transferId  = getParamS("transferId", "");
 		TransferBOImpl transferBO = new TransferBOImpl();
        JSONObject object = new JSONObject();
        object.put("result", transferBO.archiveOutGoingTransfers(transferId));
		processJsonO(object);
	}
 	
}
