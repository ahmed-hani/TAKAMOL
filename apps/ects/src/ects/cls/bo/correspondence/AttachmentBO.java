package ects.cls.bo.correspondence;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import com.google.gwt.dev.util.Strings;

import ects.cls.vo.correspondence.AttachmentVO;
import es.cls.constants.CtsStaticData;
import es.cls.constants.LookupBean;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.AttachmentTags;
import es.cls.ctsc.objects.CTSAttachmentStructure;
import es.cls.ctsc.objects.model.CTSBranch;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.services.CTSCService;

public class AttachmentBO {

//	public JSONArray getFolders(String documentId, String transferId, String parentTransferId, String viewMode) throws Exception {
//
//		JSONArray jsonRet = new JSONArray();
//		//MBA can be removed cache
//		List<CTSAttachmentStructure> allAttStruct = CTSAttachmentStructure.getAttachmentsStructure();
//		for (int i = 0; i < allAttStruct.size(); i++) {
//			jsonRet.put(CTSUtilities.getJsonObjectData(new AttachmentVO(allAttStruct.get(i))));
//		}
//		
//		List<AttachmentTags> allAttTags = new AttachmentTags().getTagsbyFolderID(documentId);
//		for (int i = 0; i < allAttTags.size(); i++) {
//			jsonRet.put(CTSUtilities.getJsonObjectData(new AttachmentVO(allAttTags.get(i))));
//		}
//		 
//		HashMap <String, String> branches = new CTSBranch().getBranchMap();
//		List<Attachment> allAtt = null;
//		if (viewMode.equalsIgnoreCase("inbox")) {
//			allAtt = new Attachment().getAttachementByFolderIdAndTransferIdWithParents(documentId, transferId);
//		}
//		else {
//			allAtt = new Attachment().getAttachementByFolderIdAndTransferId(documentId, parentTransferId);
//		}
//		for (int i = 0; i < allAtt.size(); i++) {
////			jsonRet.put(CTSUtilities.getJsonObjectData(new AttachmentVO(allAtt.get(i))));
//			jsonRet.put(CTSUtilities.getJsonObjectData(new AttachmentVO(allAtt.get(i), branches)));
//		}
//
//		return jsonRet;
//	}
//	
	
	public JSONArray getFolders(String documentId, String transferId, String parentTransferId, String viewMode) throws Exception {

		JSONArray jsonRet = new JSONArray();
		JSONObject obj = null;
		List<LookupBean> allAttStruct = CtsStaticData.getInstance().getCtsLookupMap().get("ATTACHMENT_STRUCT");
		for (int i = 0; i < allAttStruct.size(); i++) {
			
			obj = new JSONObject();
			obj.put("CreatedBy", "admin");
			obj.put("FolderId",allAttStruct.get(i).getId() + "S");
			obj.put("Id", "-1");
			obj.put("IsFile", "false");
			obj.put("IsOriginalMail", "false");
			obj.put("ItemId", "");
			if (CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("EN")) {
				obj.put("Name",allAttStruct.get(i).getDescriptionEn());
			}else{
				obj.put("Name",allAttStruct.get(i).getDescriptionAr());
			}			
			obj.put("ParentAttachmentId", "");
			obj.put("SiteUrl", "");
			jsonRet.put(obj);				
		}
		
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

		DBUtil db  = null;
		ResultSet res = null;
		PreparedStatement pst = null;
		PreparedStatement pre = null;
		
		String transfersQuery = null;
		PreparedStatement transfersSt = null;
		ResultSet transfersRes = null;
		ArrayList<String> transfersIdsArray = new ArrayList<>();
		String transfersIds = null;

		String attachTagQuery = " SELECT * FROM CTS_ATTACHMENT_TAG WHERE FOLDER_ID = ? ORDER BY DKEY";
		
		StringBuilder attachQuery = new StringBuilder();
		
		try {
			db = new DBUtil("CTS");
			
			// if sql server : get all transfer id's with children, then put the result in the connect by statement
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
				
			/*	
				attachQuery.append(" SELECT ATT.PERSON AS CreatedBy  , DOC.DKEY AS ItemId , ATT.SERIAL AS SERIAL , ATT.DOCUMENT_CATEGORY_ID AS DOCUMENT_CATEGORY_ID ,  ATT.VIEW_NAME AS VIEW_NAME , ");
				attachQuery.append(" 'true' as IsFile , CASE WHEN ATT.ATTACH_TYPE = 'C' THEN 'true' ELSE 'false' END AS IsOriginalMail , ");
				attachQuery.append(" ATT.CREATION_DATE AS creationDate , CASE WHEN ATT.TAG IS NOT NULL THEN ATT.TAG ELSE '2S' END AS ParentAttachmentId , ");
				attachQuery.append(" ATT.FOLDER_ID AS documentId,  CASE WHEN ATT.TEMPLATE_URI IS NOT NULL THEN 'Template' ELSE 'File' END AS attachmentType , ");
				attachQuery.append(" ATT.BRANCH_ID AS branch , ATT.PERSON AS createdByUser,  R.DESCRIPTION_AR AS createdByDept , ATT.ATTACH_NAME AS Name , ATT.DKEY AS Id ,ATT.APPROVAL_STATUS ");
				attachQuery.append(" FROM CTS_ATTACHMENT ATT INNER JOIN "+schema+".CSDOCS DOC ON (DOC.RECORDKEY =  ATT.DKEY AND DOC.TABLENAME = 'CTS_ATTACHMENT') ");
				attachQuery.append(" LEFT JOIN "+schema+".CSROLE R ON (R.DKEY = ATT.ROLEKEY) WHERE DOC.CURRENT_VERSION = 'true' AND ATT.FOLDER_ID = ? ");
				attachQuery.append(" AND  ATT.TAG <> '99S' ");
				int folderId = Integer.parseInt(documentId);
				if( folderId <= 165422 && folderId >= 1540214 ){
					attachQuery.append(" AND ATT.TRANSFER_ID IN (" + transfersIds + ") ");
				}
				attachQuery.append(" ORDER BY ATT.DKEY DESC ");

				pre = db.getConnection().prepareStatement(attachTagQuery);
				pre.setString(1, documentId);
				res = pre.executeQuery();	
				*/
				
				String queryhiddenAtt=" And TRANSFER_ID not in ("+transferId+") ";
				String queryAtt="";
				/*if(menuMode!=null && menuMode.equalsIgnoreCase("Sent")  && parentTransferId!=null && !parentTransferId.isEmpty()){
					queryhiddenAtt+=" And TRANSFER_ID not in ("+parentTransferId+") ";
					queryAtt=" And TRANSFER_ID not in ("+transferId+") ";
				}*/
				queryAtt=" OR ATT.TRANSFER_ID in (SELECT DKEY FROM CTS_TRANSFER WHERE PARENT_TRANSFER in ("+transferId+") and ISEXTERNAL=1 ) ";
				
				attachQuery.append(" SELECT DOC.DOCNAME as DocName,ATT.PERSON AS CreatedBy  , DOC.DKEY AS ItemId , ATT.SERIAL AS SERIAL , ATT.DOCUMENT_CATEGORY_ID AS DOCUMENT_CATEGORY_ID ,  ATT.VIEW_NAME AS VIEW_NAME , ");
				attachQuery.append(" 'true' as IsFile , CASE WHEN ATT.ATTACH_TYPE = 'C' THEN 'true' ELSE 'false' END AS IsOriginalMail , ");
				attachQuery.append(" ATT.CREATION_DATE AS creationDate , CASE WHEN ATT.TAG IS NOT NULL THEN ATT.TAG ELSE '2S' END AS ParentAttachmentId , ");
				attachQuery.append(" ATT.FOLDER_ID AS documentId,  CASE WHEN ATT.TEMPLATE_URI IS NOT NULL THEN 'Template' ELSE 'File' END AS attachmentType , ");
				attachQuery.append(" ATT.BRANCH_ID AS branch , ATT.PERSON AS createdByUser,  R.DESCRIPTION_AR AS createdByDept , ATT.ATTACH_NAME AS Name , ATT.DKEY AS Id ,ATT.APPROVAL_STATUS ");
				attachQuery.append(" FROM CTS_ATTACHMENT ATT INNER JOIN "+schema+".CSDOCS DOC ON (DOC.RECORDKEY =  ATT.DKEY AND DOC.TABLENAME = 'CTS_ATTACHMENT') ");
				attachQuery.append(" LEFT JOIN "+schema+".CSROLE R ON (R.DKEY = ATT.ROLEKEY) WHERE DOC.CURRENT_VERSION = 'true' AND ATT.FOLDER_ID = ? ");
				attachQuery.append(" AND (ATT.TRANSFER_ID IN (" + transfersIds + ") "+queryAtt+") AND  ATT.TAG <> '99S' ");
				attachQuery.append(" AND ATT.DKEY not in (select ATTACHEMENT_ID from CTS_ATTACHMENT_HIDE where TRANSFER_ID in (" + transfersIds + ") "+queryhiddenAtt+")  ");
				attachQuery.append(" ORDER BY ATT.TAG ASC");
				pre = db.getConnection().prepareStatement(attachTagQuery);
				pre.setString(1, documentId);
				res = pre.executeQuery();	
			}
			else {
				attachQuery.append(" SELECT ATT.PERSON AS CreatedBy  , DOC.DKEY AS ItemId , ATT.SERIAL AS SERIAL , ATT.DOCUMENT_CATEGORY_ID AS DOCUMENT_CATEGORY_ID , ");
				attachQuery.append(" ATT.VIEW_NAME AS VIEW_NAME , 'true' as IsFile , DECODE(ATT.ATTACH_TYPE , 'C' , 'true' , 'false') AS IsOriginalMail ,  ");
				attachQuery.append(" ATT.CREATION_DATE AS creationDate , NVL2(ATT.TAG, ATT.TAG, '2S') AS ParentAttachmentId , ATT.FOLDER_ID AS documentId, ");
				attachQuery.append(" NVL2(ATT.TEMPLATE_URI , 'Template' , 'File') AS attachmentType , ATT.BRANCH_ID AS branch , ATT.PERSON AS createdByUser, ");
				attachQuery.append(" R.DESCRIPTION_AR AS createdByDept , ATT.ATTACH_NAME AS Name , ATT.DKEY AS Id ,ATT.APPROVAL_STATUS   FROM CTS_ATTACHMENT ATT INNER JOIN "+schema+".CSDOCS DOC ON (DOC.RECORDKEY =  ATT.DKEY AND DOC.TABLENAME = 'CTS_ATTACHMENT') ");
				attachQuery.append(" LEFT JOIN "+schema+".CSROLE R ON (R.DKEY = ATT.ROLEKEY) WHERE DOC.CURRENT_VERSION = 'true' AND ATT.FOLDER_ID = ? " );
				attachQuery.append(" AND ATT.TRANSFER_ID IN (SELECT T.DKEY FROM   CTS_TRANSFER T START WITH T.dkey = ? CONNECT BY PRIOR T.PARENT_TRANSFER = T.DKEY) ");
				attachQuery.append(" AND  ATT.TAG <> '99S' ");
				attachQuery.append(" ORDER BY ATT.DKEY DESC ");
				
			}
			
			pre = db.getConnection().prepareStatement(attachTagQuery);
			pre.setString(1, documentId);
			res = pre.executeQuery();			
			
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
				jsonRet.put(obj);				
			}
			
			res.close();
			System.out.println("AttachmentBO - getFolders - attachQuery : \n"+attachQuery.toString());
			
			pst = db.getConnection().prepareStatement(attachQuery.toString());
			pst.setString(1, documentId);
			if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("oracle")) {
				pst.setString(2, transferId);
			}
			res = pst.executeQuery();
			
			while(res.next()){
				obj = new JSONObject();
				obj.put("CreatedBy", res.getString("CreatedBy"));
				obj.put("ItemId", res.getString("ItemId"));
				obj.put("SERIAL", res.getString("SERIAL"));
				obj.put("DOCUMENT_CATEGORY_ID", res.getString("DOCUMENT_CATEGORY_ID"));
				obj.put("IsFile", res.getString("IsFile"));
				obj.put("IsOriginalMail", res.getString("IsOriginalMail"));
				obj.put("creationDate", res.getString("creationDate").split(" ")[0]);
				obj.put("ParentAttachmentId", res.getString("ParentAttachmentId"));
				obj.put("documentId", res.getString("documentId"));
				
				if (CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("EN")) {
					obj.put("attachmentType", res.getString("attachmentType"));
				}else{
					if(res.getString("attachmentType").equalsIgnoreCase("File"))
						obj.put("attachmentType", "ملف");
					else
						obj.put("attachmentType", "نموذج");
				}	
				
				
				
				obj.put("branch", res.getString("branch"));
				obj.put("createdByUser", res.getString("createdByUser"));
				obj.put("createdByDept", res.getString("createdByDept"));
				obj.put("Name", res.getString("Name"));
				obj.put("Id", res.getString("Id"));
				obj.put("APPROVAL_STATUS",res.getString("APPROVAL_STATUS"));
				jsonRet.put(obj);				
			}

		} catch (Exception e) {
			e.printStackTrace();
		}finally {
			DBUtil.closePrepareStatement(pst);
			DBUtil.closePrepareStatement(pre);
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return jsonRet;
	}

	public JSONArray processAttachments(JSONArray documentAttachments) {
		JSONArray result = new JSONArray();
		try {
			int i;
			for (i = 0; i < documentAttachments.length(); i++) {
				JSONObject attachment = documentAttachments.getJSONObject(i);
				if (attachment.getString("IsFile").equals("false")) {
					JSONObject object = new JSONObject();
					object.put("key", clsStaticData.transKeyWord(attachment.getString("Name"),
							CurrentESSession.getPreferedUserLanguage()));
					object.put("tag", attachment.getString("FolderId"));
					object.put("attachments", new JSONArray());
					result.put(object);
				} else {
					break;
				}
			}
			for (int j = i; j < documentAttachments.length(); j++) {
				JSONObject attachment = documentAttachments.getJSONObject(j);
				int parentAttachmentDkey = Integer.valueOf(attachment.getString("ParentAttachmentId").replace("S", ""));
				if(parentAttachmentDkey != 99) // check if attachment is not deleted
					result.getJSONObject(parentAttachmentDkey - 1).getJSONArray("attachments").put(attachment);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return result;
	}

}
