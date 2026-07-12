package es.rest;

import java.io.File;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.jsoup.internal.StringUtil;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.token.es.ESToken;
import es.cls.core.tools.Base64String;
import es.cls.core.tools.SqlTool;
import es.cls.core.webservice.DocumentDetails;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.FolderLock;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.UserAPI;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.ctsc.objects.model.CTSValues;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocRecord;
import es.cls.fld.Folder;
import es.cls.services.CTSCService;
import es.pdfjs.Servlet.AnnotationsServlet;
import es.rest.DepartmentUserCount.DepartmentCount;
import es.rest.DocumentDetails.Document;
import es.rest.requestObjects.DocumentDetailsPortalRequest;

/**
 * 
 * @author rbe
 * @CTSService2:Authenticate
 *
 */
@Path("CTSService2")
public class CTSService2 {

	/**
	 * Search Document
	 * 
	 * @param DepCode
	 * @param userCode
	 * @param Token
	 * @return mainObj
	 * @throws Exception
	 */

	/*
	 * @GET
	 * 
	 * @Path("SearchDocument") public String SearchDocument(@PathParam("depCode")
	 * String DepCode, @PathParam("userCode") String userCode,
	 * 
	 * @HeaderParam("Token") String Token) throws Exception { DBUtil db = null;
	 * ResultSet rs = null; JSONObject mainObj = new JSONObject(); JSONObject
	 * response = new JSONObject(); mainObj.put("response", response);
	 * response.put("isSuccess", "true"); try { CTSServiceUtil.validate(Token,
	 * response); if ("false".equals(response.getString("isSuccess"))) return
	 * response.toString(); db = new DBUtil("CTS"); JSONArray metadataArray = new
	 * JSONArray(); String sqlQuery =
	 * "select t.label as LABEL,t.folder_id as folder_id,t.reference_number as reference_number ,t.creation_date_hijri as creation_date,t.transfer_from_dept as transfer_from_dept,t.transfer_to_dept as transfer_to_dept,t.created_by as created_by  from CTS_FOLDER_TRANSFER_INBOX t where t.transfer_status = 'Inbox' and t.transfer_to_dept ='"
	 * + DepCode + "'"; rs = db.execQuery(sqlQuery); while (rs.next()) { JSONObject
	 * metadata = new JSONObject(); metadata.put("label", rs.getString("LABEL"));
	 * metadata.put("folder_id", rs.getInt("folder_id"));
	 * metadata.put("reference_number", rs.getString("reference_number"));
	 * metadata.put("creation_date", rs.getString("creation_date"));
	 * metadata.put("transfer_from_dept", rs.getString("transfer_from_dept"));
	 * metadata.put("transfer_to_dept", rs.getString("transfer_to_dept"));
	 * metadataArray.put(metadata);
	 * 
	 * } mainObj.put("Metadata", metadataArray); } catch (Exception e) {
	 * response.put("isSuccess", "false"); response.put("errorDescription",
	 * "Error occured when trying to retrieve data"); e.printStackTrace(); } finally
	 * { DBUtil.closeRS(rs); DBUtil.close(db); }
	 * 
	 * CTSServiceUtil.insertToWSLogs("SearchDocument", userCode, "SUCCESS", "");
	 * 
	 * return mainObj.toString(); }
	 */

	/**
	 * Visual Tracking
	 * 
	 * @param FolderId
	 * @param Token
	 * @return mainObj
	 * @throws Exception
	 */

	@POST
	@Path("getVisualTracking")
	public Object getVisualTracking(@HeaderParam("Token") String Token, IncomingCorrespondence IncomingCorrespondence)
			throws Exception {
		DBUtil db = null;
		ResultSet rs = null;
		ResponseVO theVO = new ResponseVO();
		HashMap<String, Object> map = new HashMap<String, Object>();
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		// JSONObject metadata = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		List<Object> label = new ArrayList<Object>();
		String usercode = "";
		RestVTObject restVtO = null;
		PreparedStatement preparedStatement = null;
		String FolderId = IncomingCorrespondence.getReferenceNumber();
		if (StringUtil.isBlank(FolderId)) {
			theVO.setErrorCode("037");
			theVO.setErrorDescription("Missing fields: " + "[ReferenceNumber]");
			theVO.setSuccess(false);
			return Response.status(400).entity(theVO).build();
		}

		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				theVO.setErrorCode("401");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}
			db = new DBUtil("CTS");
			String Query = "select t.folder_id,t.TRANSFER_ID,t.TRANSFER_FROM_AR,t.TRANSFER_TO_AR,t.TRANSFER_FROM_DEPT_AR,t.TRANSFER_RECIPIENT_AR,t.TRANSFER_DATE,t.TRANSFER_NOTE,t.PARENT_TRANSFER  from (select * from CTS_FOLDER_TRANSFER_INBOX where  CREATED_BY='"
					+ usercode
					+ "' and REFERENCE_NUMBER = ?)t CONNECT BY PRIOR TRANSFER_ID = parent_transfer  START WITH parent_transfer IS NULL  ORDER BY T.TRANSFER_ID DESC ";

			preparedStatement = db.getConnection().prepareStatement(Query);

			preparedStatement.setString(1, FolderId);

			rs = preparedStatement.executeQuery();

			// rs = db.execQuery(Query);

			org.json.JSONArray responsejars = new org.json.JSONArray();

			if (rs.next()) {
				while (rs.next()) {
					restVtO = new RestVTObject();
					restVtO.setFolder_id(rs.getString("FOLDER_ID"));
					restVtO.setTransfer_id(rs.getString("TRANSFER_ID"));
					restVtO.setTransfer_from_ar(rs.getString("TRANSFER_FROM_AR"));
					restVtO.setTransfer_to_ar(rs.getString("TRANSFER_TO_AR"));
					restVtO.setTransfer_from_dept_ar(rs.getString("TRANSFER_FROM_DEPT_AR"));
					restVtO.setTransfer_to_dept_ar(rs.getString("TRANSFER_RECIPIENT_AR"));
					restVtO.setTransfer_date(rs.getString("TRANSFER_DATE"));
					restVtO.setTransfer_note(rs.getString("TRANSFER_NOTE"));
					restVtO.setParent_transfer(rs.getString("PARENT_TRANSFER"));
					label.add(restVtO);

				}
			} else {
				theVO.setErrorCode("1404");
				theVO.setSuccess(false);
				theVO.setErrorDescription("No data found");
				return Response.status(400).entity(theVO).build();
			}
			map.put("VisualTracking", label);
			theVO.setMetaData(map);
			theVO.setSuccess(true);
//			mainObj.put("Metadata", responsejars);
		} catch (Exception e) {
			theVO.setSuccess(false);
			theVO.setErrorCode("500");
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");
			return Response.status(500).entity(theVO).build();
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);

			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getVisualTracking", usercode, "SUCCESS", "");

		return Response.status(200).entity(theVO).build();
	}

	@GET
	@Path("getVisualTrackingByExternal")
	public String getVisualTrackingByExternal(@HeaderParam("Token") String Token,
			@QueryParam("ReferenceNumber") String ReferenceNumber, @QueryParam("External_role") String External_role)
			throws Exception {
		DBUtil db = null;
		ResultSet rs = null;
		JSONObject parentObj = new JSONObject();
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		JSONObject metadata = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";

		PreparedStatement preparedStatement = null;

		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				return response.toString();
			}
			db = new DBUtil("CTS");
			String Query = "select t.folder_id,t.Reference_Number,t.label,t.TRANSFER_ID,t.TRANSFER_FROM_DEPT,t.TRANSFER_TO_DEPT,t.transfer_from_dept_ar,t.transfer_to_dept_ar,t.transfer_date,t.transfer_note,t.parent_transfer  from (select * from CTS_FOLDER_TRANSFER_INBOX where TYPE='Incoming' and Source=?"
					+ " and External_Reference = ?)t CONNECT BY PRIOR TRANSFER_ID = parent_transfer  START WITH parent_transfer IS NULL";

			preparedStatement = db.getConnection().prepareStatement(Query);
			preparedStatement.setString(1, External_role);
			preparedStatement.setString(2, ReferenceNumber);

			rs = preparedStatement.executeQuery();

			// rs = db.execQuery(Query);
			while (rs.next()) {
				metadata.put("folder_id", rs.getString("folder_id"));
				metadata.put("Reference_Number", rs.getString("Reference_Number"));
				metadata.put("Subject", rs.getString("label"));
				metadata.put("TRANSFER_ID", rs.getInt("TRANSFER_ID"));
				metadata.put("transfer_from_ar", rs.getString("TRANSFER_FROM_DEPT"));
				metadata.put("transfer_to_ar", rs.getString("TRANSFER_TO_DEPT"));
				metadata.put("transfer_from_dept_ar", rs.getString("transfer_from_dept_ar"));
				metadata.put("transfer_to_dept_ar", rs.getString("transfer_to_dept_ar"));
				metadata.put("transfer_date", rs.getString("transfer_date"));
				metadata.put("transfer_note", rs.getString("transfer_note"));
				metadata.put("parent_transfer", rs.getString("parent_transfer"));
				if (rs.getString("parent_transfer") != null) {
					parentObj.put("Parent", metadata);
				} else {
					parentObj.put("Children", metadata);
				}
			}
			mainObj.put("Metadata", parentObj);
		} catch (Exception e) {
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
			e.printStackTrace();
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);

			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getVisualTrackingByExternal", usercode, "SUCCESS", "");

		return mainObj.toString();
	}

	/**
	 * Attachment Search by folder Id
	 * 
	 * @param FolderId
	 * @param Authorization
	 * @return mainObj
	 * @throws Exception
	 */
	/*
	 * @GET
	 * 
	 * @Path("getAttachment") public String getAttachment(@QueryParam("FolderId")
	 * String FolderId, @HeaderParam("Token") String Token) throws Exception {
	 * DBUtil db = null; JSONArray Attachmnet = new JSONArray(); JSONObject att =
	 * null; JSONObject mainObj = new JSONObject(); JSONObject response = new
	 * JSONObject(); mainObj.put("response", response); response.put("isSuccess",
	 * "true"); String usercode = ""; try { usercode =
	 * CTSServiceUtil.validate(Token, response); if
	 * ("false".equals(response.getString("isSuccess"))) return response.toString();
	 * db = new DBUtil("CTS"); String sql =
	 * "SELECT DKEY FROM CTS_ATTACHMENT WHERE FOLDER_ID =" + FolderId; ResultSet res
	 * = db.execQuery(sql); if (res.next()) { while (res.next()) { ESDocRecord
	 * docRec = new ESDocRecord("CTS", "CTS_ATTACHMENT",
	 * String.valueOf(res.getString("DKEY"))); ESDoc[] docs =
	 * ESDoc.fromRecord(docRec); for (ESDoc esdoc : docs) { att = new JSONObject();
	 * att.put("NAME", esdoc.getDocName()); att.put("AttachmentId",
	 * res.getString("DKEY"));
	 * FileUtils.readFileToByteArray(esdoc.getLatestRevision().getFile());
	 * Base64String arrBytes = new Base64String(
	 * FileUtils.readFileToByteArray(esdoc.getLatestRevision().getFile()));
	 * att.put("BYTES", arrBytes.toString()); Attachmnet.put(att); } } } else {
	 * response.put("isSuccess", "false"); response.put("errorDescription",
	 * "Attachment Not Found");
	 * 
	 * } mainObj.put("Metadata", Attachmnet);
	 * 
	 * } catch (Exception e) { e.printStackTrace(); response.put("isSuccess",
	 * "false"); response.put("errorDescription",
	 * "Error occured when trying to Retrieve Data"); } finally { DBUtil.close(db);
	 * }
	 * 
	 * CTSServiceUtil.insertToWSLogs("getAttachment", usercode, "SUCCESS", "");
	 * 
	 * return mainObj.toString(); }
	 */

	@POST
	@Path("getDocumentAttachments")
	public Object getDocumentAttachments(IncomingCorrespondence IncomingCorrespondence,
			@HeaderParam("Token") String Token) throws Exception {
		DBUtil db = null;
		ResponseVO theVO = new ResponseVO();
		HashMap<String, Object> map = new HashMap<String, Object>();
		AttachmentMetaData attMetaData = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		List <Object> attachList =  new ArrayList <>();
		String usercode = "";
		ResultSet res = null;
		PreparedStatement preparedStatement = null;
		String ReferenceNumber = IncomingCorrespondence.getReferenceNumber();
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				theVO.setErrorCode("401");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}

			if (StringUtils.isBlank(ReferenceNumber)) {
				theVO.setErrorCode("037");
				theVO.setErrorDescription("Missing fields: " + "[ReferenceNumber]");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}
			if (StringUtils.isNotBlank(ReferenceNumber) && !CTSServiceUtil.validateReferenceNumber(ReferenceNumber)) {
				theVO.setErrorCode("006");
				theVO.setSuccess(false);
				theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid Reference Number",
						CurrentESSession.getPreferedUserLanguage()));
				return Response.status(400).entity(theVO).build();
			}

			Vector<RoleAPI> userRoles = new UserAPI(usercode).getRoles();

			ArrayList<String> roleIds = new ArrayList<String>();
			for (RoleAPI roleAPI : userRoles) {
				roleIds.add("'" + roleAPI.getRole().getRoleID() + "'");
			}

			String roleIdsS = roleIds.toString().replace("[", "").replace("]", "");

			db = new DBUtil("CTS");

			/*String folderSQL = "  SELECT  max (t.folder_id) folder_id, max (T.PRIVACY)   PRIVACY   \r\n "
					+ "  FROM CTS_FOLDER_TRANSFER_INBOX t \r\n " + "  WHERE T.REFERENCE_NUMBER =  ? "
					+ "  and (T.TRANSFER_TO_DEPT_ID in (" + roleIdsS + ") or T.TRANSFER_FROM_DEPT_ID in (" + roleIdsS
					+ ")) ";
			*/
			String folderSQL = "  SELECT  f.dkey folder_id "
					+ "  FROM CSFOLDER f  WHERE f.REFERENCE_NUMBER =  ? ";
			preparedStatement = db.getConnection().prepareStatement(folderSQL);
			preparedStatement.setString(1, ReferenceNumber);
			res = preparedStatement.executeQuery();

			if (res.next()) {

				if (StringUtils.isNotBlank(res.getString("folder_id"))) {

					/*if (res.getInt("PRIVACY") > 1) {
						org.json.JSONObject jsonRet12 = new JSONObject();

						theVO.setErrorCode("021");
						theVO.setSuccess(false);
						theVO.setErrorDescription(clsStaticData.transKeyWord("cannot_get_attachment_of_secrit_corr",
								CurrentESSession.getPreferedUserLanguage()));
						return Response.status(400).entity(theVO).build();
					}*/

					List<es.cls.ctsc.objects.Attachment> listAttachment = new es.cls.ctsc.objects.Attachment()
							.getExistAttachementByFolderIdOnly(res.getString("folder_id"));

					if (listAttachment.isEmpty()) {

						theVO.setErrorCode("020");
						theVO.setSuccess(false);
						theVO.setErrorDescription(clsStaticData.transKeyWord("Correspondence has not attachments",
								CurrentESSession.getPreferedUserLanguage()));
						return Response.status(400).entity(theVO).build();

					} else {
						for (Attachment attachment : listAttachment) {
							attMetaData = new AttachmentMetaData();
							ESDocRecord docRec = new ESDocRecord("CTS", "CTS_ATTACHMENT", attachment.getID());
							ESDoc[] docs = ESDoc.fromRecord(docRec);
							for (ESDoc esdoc : docs) {
								FileUtils.readFileToByteArray(esdoc.getLatestRevision().getFile());
								Base64String arrBytes = new Base64String(
										FileUtils.readFileToByteArray(esdoc.getLatestRevision().getFile()));
								attMetaData.setNAME(esdoc.getDocName());
								attMetaData.setAttachmentId(attachment.getID());
								attMetaData.setBYTES(arrBytes.toString());
								attachList.add(attMetaData);
								
							}

						}
						map.put("attachments", attachList);
						theVO.setMetaData(map);
						theVO.setSuccess(true);

					}
				} else {

					theVO.setErrorCode("013");
					theVO.setSuccess(false);
					theVO.setErrorDescription(clsStaticData.transKeyWord("Document_Not_Found_For_Selected_User",
							CurrentESSession.getPreferedUserLanguage()));
					return Response.status(400).entity(theVO).build();

				}
			} else {
				theVO.setErrorCode("013");
				theVO.setSuccess(false);
				theVO.setErrorDescription(clsStaticData.transKeyWord("Document_Not_Found_For_Selected_User",
						CurrentESSession.getPreferedUserLanguage()));
				return Response.status(200).entity(theVO).build();
			}

		} catch (Exception e) {
			e.printStackTrace();
			theVO.setErrorCode("500");
			theVO.setSuccess(false);
			theVO.setErrorDescription(clsStaticData.transKeyWord("Error occured when trying to Retrieve Data",
					CurrentESSession.getPreferedUserLanguage()));
			return Response.status(500).entity(theVO).build();
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getDocumentAttachments", usercode, "SUCCESS", "");
		return Response.status(200).entity(theVO).build();
	}
	/*
	 * @POST
	 * 
	 * @Path("AddAttachment")
	 * 
	 * @Consumes(MediaType.APPLICATION_JSON) public String AddAttachment(String
	 * obj, @HeaderParam("Token") String Token) throws Exception { JSONObject
	 * mainObj = new JSONObject(); JSONObject response = new JSONObject();
	 * mainObj.put("response", response); response.put("isSuccess", "true"); String
	 * usercode = ""; FileOutputStream fileOuputStream = null; try { usercode =
	 * CTSServiceUtil.validate(Token, response); if
	 * ("false".equals(response.getString("isSuccess"))) return response.toString();
	 * JSONObject object = new JSONObject(obj); String FolderId = (String)
	 * object.get("FolderId"); String FileName = (String) object.get("FileName");
	 * String Filedata = (String) object.get("arrBytes"); BASE64Decoder decoder =
	 * new BASE64Decoder(); byte[] byteContent = decoder.decodeBuffer(Filedata);
	 * TmpFile f = TmpFile.createNew(FileName, "pdf", true); fileOuputStream = new
	 * FileOutputStream(f.getFileObject()); fileOuputStream.write(byteContent);
	 * CTSServiceUtil.cmd_upload(usercode, FolderId, FileName, f.getFileObject());
	 * 
	 * } catch (Exception e) { response.put("isSuccess", "false");
	 * response.put("errorDescription",
	 * "Error occured when trying to Added  Attachment"); e.printStackTrace();
	 * 
	 * } finally { fileOuputStream.close(); }
	 * 
	 * CTSServiceUtil.insertToWSLogs("AddAttachment", usercode, "SUCCESS", "");
	 * 
	 * return mainObj.toString(); }
	 */

	/**
	 * Delete Attachment
	 * 
	 * @param Token
	 * @param folderId
	 * @param attachmentId
	 * @return mainObj
	 * @throws JSONException
	 */
	/*
	 * @GET
	 * 
	 * @Path("DeleteAttachment") public String
	 * DeleteAttachment(@HeaderParam("Token") String
	 * Token, @QueryParam("AttachmentId") String AttachmentId) throws JSONException
	 * { DBUtil db = null; JSONObject mainObj = new JSONObject(); JSONObject
	 * response = new JSONObject(); mainObj.put("response", response);
	 * response.put("isSuccess", "true"); String usercode = ""; try { usercode =
	 * CTSServiceUtil.validate(Token, response); if
	 * ("false".equals(response.getString("isSuccess"))) return response.toString();
	 * db = new DBUtil("CTS"); String selectQuery =
	 * " select * from cts_attachment where dkey=" + "'" + AttachmentId + "'";
	 * ResultSet res = db.execQuery(selectQuery); if (res.next()) { String sqlQuery
	 * = " delete from cts_attachment where dkey=" + "'" + AttachmentId + "'";
	 * db.executeUpdate(sqlQuery); db.commit(); } else { response.put("isSuccess",
	 * "false"); response.put("errorDescription", "Attachmnet not found."); } }
	 * catch (Exception e) { response.put("isSuccess", "false");
	 * response.put("errorDescription",
	 * "Error occured when trying to delete Attachment"); e.printStackTrace(); }
	 * finally { db.close(); }
	 * 
	 * CTSServiceUtil.insertToWSLogs("DeleteAttachment", usercode, "SUCCESS", "");
	 * 
	 * return mainObj.toString();
	 * 
	 * }
	 */

	/*
	 * @GET
	 * 
	 * @Path("getTransferTo") public String getTransferTo(@HeaderParam("Token")
	 * String Token) throws Exception { DBUtil db = null; JSONObject mainObj = new
	 * JSONObject(); JSONObject response = new JSONObject(); mainObj.put("response",
	 * response); response.put("isSuccess", "true"); JSONObject dep = null;
	 * JSONArray Mettadata = new JSONArray(); String usercode = ""; CTSCService
	 * ctscService = null; try { ctscService = (CTSCService)
	 * clsStaticData.getService("ctsc"); String schema =
	 * ctscService.getParam("DPORTALSCHEMANAME").getValue(); String schemacts =
	 * ctscService.getParam("CTSSCHEMANAME").getValue(); usercode =
	 * CTSServiceUtil.validate(Token, response); if
	 * ("false".equals(response.getString("isSuccess"))) return response.toString();
	 * db = new DBUtil("CTS"); String sql =
	 * "select  nvl(agency.DESCRIPTION_AR, '') || ' - ' || csr.DESCRIPTION_AR as FULL_NAME_AR ,subtbl.REC_DEPART_ID as REC_DEPART_ID"
	 * +
	 * " from ( SELECT  RO.DKEY  AS  ROLEORGID, SR.REC_DEPART_NAME,SR.REC_ORG_ID,SR.REC_DEPART_ID,RO.PARENT_ROLE "
	 * + " FROM  " +schemacts+".CTS_SEND_RULES  SR  INNER  JOIN  "
	 * +schemacts+".CTS_ROLE_ORG  RO  ON  RO.ROLE_NAME  = SR.REC_DEPART_NAME " +
	 * " UNION  SELECT  SR.DKEY  AS  ROLEORGID, " + " SR.REC_DEPART_NAME, " +
	 * " SR.REC_ORG_ID, " + " SR.REC_DEPART_ID, " + " SR.REC_DEPART_NAME " + " AS "
	 * + " PARENT_ROLE " + " FROM " + " " +schemacts+".CTS_SEND_RULES " + " SR " +
	 * " WHERE " + " FLAG_RECEIVE " + " = " + " 0 " + " AND " + " SR.REC_ORG_NAME "
	 * + " = " + " '-1' " + " UNION " + " SELECT " + " RO.DKEY " + " AS " +
	 * " ROLEORGID, " + " SR.REC_DEPART_NAME, " + " SR.REC_ORG_ID, " +
	 * " SR.REC_DEPART_ID, " + " RO.PARENT_ROLE " + " FROM " + " "
	 * +schemacts+".CTS_SEND_RULES " + " SR " + " INNER " + " JOIN " + " "
	 * +schemacts+".CTS_ROLE_ORG " + " RO " + " ON " + " RO.ROLE_NAME " + " = " +
	 * " SR.REC_DEPART_NAME " + " ) " + " subtbl " + " left " + " join " +
	 * schema+".CSROLE " + " csrP " + " on " + " subtbl.PARENT_ROLE " + " = " +
	 * " csrP.name " + " LEFT " + " JOIN " +schema+".CSROLE " + " agency " + " ON "
	 * + " agency.name " + " = " + " csrP.agency_code, " +schema+".CSROLE " +
	 * " csr " + " where " + " csr.DKEY " + " = " + " subtbl.REC_DEPART_ID";
	 * ResultSet res = db.execQuery(sql); if (res.next() != false) { while
	 * (res.next()) { dep = new JSONObject(); dep.put("ToDepartmentName",
	 * res.getString("FULL_NAME_AR")); dep.put("ToDepartmentId",
	 * res.getString("REC_DEPART_ID")); Mettadata.put(dep);
	 * 
	 * } } else { response.put("isSuccess", "false");
	 * response.put("errorDescription", "List of Transfer To Not Found"); }
	 * mainObj.put("Metadata", Mettadata); } catch (Exception e) {
	 * e.printStackTrace(); response.put("isSuccess", "false");
	 * response.put("errorDescription",
	 * "Error occured when trying to Retrieve Data"); } finally { DBUtil.close(db);
	 * }
	 * 
	 * CTSServiceUtil.insertToWSLogs("getTransferTo", usercode, "SUCCESS", "");
	 * 
	 * return mainObj.toString(); }
	 */
	@GET
	@Path("getPurposes")
	public Object getPurposes(@HeaderParam("Token") String Token) throws Exception {
		DBUtil db = null;
		ResponseVO theVO = new ResponseVO();
		HashMap<String, Object> map = new HashMap<String, Object>();
		MetaDataObject metaData = null;
		JSONObject mainObj = new JSONObject();
		JSONObject purposes = null;
		JSONArray purposesArry = new JSONArray();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		List<Object> label = new ArrayList<Object>();
		String usercode = "";
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				theVO.setErrorCode("401");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}
			JSONArray JSONArray = CTSValues.getAllPurposes();
			String Text = "";
			String TextAr = "";
			String Value = "";
			for (int i = 0; i < JSONArray.length(); i++) {
				metaData = new MetaDataObject();
				JSONObject jsonObject1 = JSONArray.getJSONObject(i);
				metaData.setValue(jsonObject1.optString("Value"));
				metaData.setText(jsonObject1.optString("Text"));
				metaData.setTextAr(jsonObject1.optString("TextAr"));
				label.add(metaData);
			}
			map.put("Purposes", label);
			theVO.setMetaData(map);
			theVO.setSuccess(true);
//			mainObj.put("Metadata", purposesArry);
		} catch (Exception e) {
			e.printStackTrace();
			theVO.setErrorCode("500");
			theVO.setSuccess(false);
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");
			return Response.status(500).entity(theVO).build();
		} finally {
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getPurposes", usercode, "SUCCESS", "");
		return Response.status(200).entity(theVO).build();
	}

	@POST
	@Path("TransferDocument")
	@Consumes(MediaType.APPLICATION_JSON)
	public Object TransferDocument(TransferObject transferObject, @HeaderParam("Token") String Token,
			@Context HttpServletRequest request) throws Exception {
		DBUtil db = null;
		ResponseVO theVO = new ResponseVO();
		HashMap<String, Object> map = new HashMap<String, Object>();
		DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		JSONArray arry = new JSONArray();
		JSONObject data = null;
		JSONObject transfer = null;
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		String refNumber = "";
		String documentsIds = "";
		PreparedStatement preparedStatement = null;
		ResultSet res = null;
		theVO.setSuccess(true);
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				theVO.setErrorCode("401");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}

			if (!checkPurposes(transferObject.getPurpose())) {
				theVO.setErrorCode("0372");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Wrong purpose");
				return Response.status(400).entity(theVO).build();
			}
			if (!checkPriority(transferObject.getPriority())) {
				theVO.setErrorCode("0372");
				theVO.setErrorDescription("Wrong priority");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}
			ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
					request.getSession());
			CurrentESSession.set(ess);
			CurrentESSession.loadUserInfo(usercode);
			CurrentCTSPreferences.validate();

			int loginUser = (int) new UserAPI(usercode).getUser().getUserID();
			if (StringUtils.isBlank(transferObject.getActionByUser())) {
				transferObject.setActionByUser(usercode);

			}
			if (!CTSServiceUtil.validateUserDepartment(transferObject.getSendingEntity(), loginUser)) {
				org.json.JSONObject jsonRet12 = new JSONObject();
				CTSServiceUtil.insertToWSLogs("TransferDocument", usercode, "FAILED",
						"loginUser_Must_Be_In_Receiving_Department");

				theVO.setErrorCode("017");
				theVO.setErrorDescription("loginUser_Must_Be_In_Receiving_Department");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}

			int actionUser = (int) new UserAPI(transferObject.getActionByUser()).getUser().getUserID();

			if (!CTSServiceUtil.validateUserDepartment(transferObject.getSendingEntity(), actionUser)) {
				CTSServiceUtil.insertToWSLogs("TransferDocument", usercode, "FAILED",
						"action_by_User_Must_Be_In_Sending_Department");

				theVO.setErrorCode("016");
				theVO.setErrorDescription(clsStaticData.transKeyWord("action_by_User_Must_Be_In_Sending_Department",
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}

			if (!CTSServiceUtil.validateInternalEntity(transferObject.getSendingEntity())) {
				CTSServiceUtil.insertToWSLogs("TransferDocument", usercode, "FAILED", "Invalid_Sending_Entity");
				theVO.setErrorCode("001");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Sending_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}

			if (transferObject.getTargets() != null) {
				int countTo = 0;
				for (Target target : transferObject.getTargets()) {

					if (target.getIsContact().toLowerCase().equals("true")) {

						UserAPI user = new UserAPI(target.getReceivingEntity());
						if (user != null) {

							if (!CTSServiceUtil.validateUserDepartment(transferObject.getSendingEntity(),
									target.getReceivingEntity())) {
								CTSServiceUtil.insertToWSLogs("TransferDocument", usercode, "FAILED",
										"Selected_User_Must_Be_In_Sending_Department");
								theVO.setErrorCode("011");
								theVO.setErrorDescription(
										clsStaticData.transKeyWord("Selected_User_Must_Be_In_Sending_Department",
												CurrentESSession.getPreferedUserLanguage()));
								theVO.setSuccess(false);
								return Response.status(400).entity(theVO).build();
							}
						} else {
							CTSServiceUtil.insertToWSLogs("TransferDocument", usercode, "FAILED",
									"Target_User_Not_Found");
							theVO.setErrorCode("012");
							theVO.setErrorDescription(clsStaticData.transKeyWord("Target_User_Not_Found",
									CurrentESSession.getPreferedUserLanguage()));
							theVO.setSuccess(false);
							return Response.status(400).entity(theVO).build();
						}

					} else {
						if (!CTSServiceUtil.validateInternalEntity(target.getReceivingEntity())) {
							CTSServiceUtil.insertToWSLogs("TransferDocument", usercode, "FAILED",
									"Invalid_Receiving_Entity");
							theVO.setErrorCode("002");
							theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Receiving_Entity",
									CurrentESSession.getPreferedUserLanguage()));
							theVO.setSuccess(false);
							return Response.status(400).entity(theVO).build();
						}

						if (!CTSServiceUtil.validateInternalSendingRules(transferObject.getSendingEntity(),
								target.getReceivingEntity())) {

							CTSServiceUtil.insertToWSLogs("TransferDocument", usercode, "FAILED",
									"NO_Privileges_For_Receiving_Entity");
							theVO.setErrorCode("009");
							theVO.setErrorDescription(clsStaticData.transKeyWord("NO_Privileges_For_Receiving_Entity",
									CurrentESSession.getPreferedUserLanguage()));
							theVO.setSuccess(false);
							return Response.status(400).entity(theVO).build();

						}
					}

					if (target.getTransferType().toLowerCase().equals("to")
							|| target.getTransferType().toLowerCase().equals("cc")) {
						if (target.getTransferType().toLowerCase().equals("to")) {
							countTo++;
						}
					} else {
						CTSServiceUtil.insertToWSLogs("TransferDocument", usercode, "FAILED",
								"Invalid_Transfer_Target_Type");
						theVO.setErrorCode("014");
						theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Transfer_Target_Type",
								CurrentESSession.getPreferedUserLanguage()));
						theVO.setSuccess(false);
						return Response.status(400).entity(theVO).build();
					}

				}

				if (countTo > 1) {
					CTSServiceUtil.insertToWSLogs("TransferDocument", usercode, "FAILED",
							"cannot Send Multi (TO) Transfers");
					theVO.setErrorCode("0141");
					theVO.setErrorDescription(clsStaticData.transKeyWord("cannot Send Multi (TO) Transfers",
							CurrentESSession.getPreferedUserLanguage()));
					theVO.setSuccess(false);
					return Response.status(400).entity(theVO).build();
				}

				if (countTo < 1) {
					CTSServiceUtil.insertToWSLogs("TransferDocument", usercode, "FAILED", "Must Add one (TO) Transfer");
					theVO.setErrorCode("015");
					theVO.setErrorDescription(clsStaticData.transKeyWord("Must Add one (TO) Transfer",
							CurrentESSession.getPreferedUserLanguage()));
					theVO.setSuccess(false);
					return Response.status(400).entity(theVO).build();
				}

			} else {
				CTSServiceUtil.insertToWSLogs("TransferDocument", usercode, "FAILED", "Targets_Cannot_be_null");
				theVO.setErrorCode("0142");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Targets_Cannot_be_null",
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();

			}
			// JSONObject object = new JSONObject(obj);
			// String TransferId = (String) object.get("TransferId");
			// String ToDepartment = (String) object.get("ToDepartment");
			String Purpose = transferObject.getPurpose();
			db = new DBUtil("CTS");
			String sql = "SELECT t.accepted,t.transfer_id AS parentTransfer,\r\n" + "       t.folder_id,\r\n"
					+ "       t.transfer_priority,\r\n" + "       t.privacy,\r\n" + "       t.transfer_from_dept,\r\n"
					+ "       T.TRANSFER_TYPE\r\n" + "       \r\n" + "  FROM CTS_FOLDER_TRANSFER_INBOX t\r\n"
					+ " WHERE T.REFERENCE_NUMBER = ? "
					+ " and T.TRANSFER_STATUS = 'Inbox' and T.TRANSFER_TO_DEPT_ID = ?";
			preparedStatement = db.getConnection().prepareStatement(sql);
			preparedStatement.setString(1, transferObject.getReferenceNumber());
			preparedStatement.setInt(2, transferObject.getSendingEntity());

			res = preparedStatement.executeQuery();

			// ResultSet res = db.execQuery(sql);
			if (res.next()) {
				data = new JSONObject();

				Date dueDate = new Date();

				data.put("token", Token);
				data.put("document", res.getString("folder_id"));
				documentsIds = res.getString("folder_id");
				data.put("parentTransfer", res.getString("parentTransfer"));
				data.put("fromWhere", "");
				data.put("isRetransfer", 0);
				data.put("user", transferObject.getActionByUser());
				data.put("delegateFor", transferObject.getActionByUser());

				RoleAPI rapi = new RoleAPI(transferObject.getSendingEntity());
				String sendingRoleName = String.valueOf(rapi.getRole().getRoleName());

				data.put("dep", sendingRoleName);
				data.put("delegateUserGctId", transferObject.getActionByUser());
				data.put("delegateStructureGctId", sendingRoleName);

				for (Target target : transferObject.getTargets()) {
					transfer = new JSONObject();
					if (target.getTransferType().toLowerCase().equals("to")) {
						transfer.put("CCed", false);
					} else {
						transfer.put("CCed", true);
					}

					transfer.put("Comments", "");
					transfer.put("TransferDueDate", dateFormat.format(dueDate));
					transfer.put("Purpose", Purpose);
					transfer.put("RecipientGctId", target.getReceivingEntity());
					transfer.put("RecipientIsContact",
							target.getIsContact().toLowerCase().equals("true") ? "true" : "false");
					transfer.put("RecipientIsGroup", "");
					transfer.put("DeliveryTypeId", "");
					transfer.put("AttachmentNb", "");
					transfer.put("FileNb", "");
					transfer.put("PhysicPaper", "0");
					transfer.put("Originaldocs", "");

					transfer.put("correspPrivacyLevel", res.getString("privacy"));
					transfer.put("Priority", res.getString("transfer_priority"));
					arry.put(transfer);

				}
				data.put("transfers", arry);
				boolean accepted = false;
				if (res.getInt("accepted") == 0) {
					accepted = TransferDocument.accepttransfers(res.getString("parentTransfer"),
							transferObject.getActionByUser());
				} else {
					accepted = true;
				}

				if (accepted) {
					TransferDocument.createMultiTransfers(data.toString());
				}

				try {
					CTSMail.sendMailForTransfer(data.toString());
				} catch (Exception ex) {
					ex.printStackTrace();
				}
				try {
					refNumber = new Folder(documentsIds).getStringAttribute("REFERENCE_NUMBER");
					CTSServiceUtil.callAuditTrail(documentsIds, res.getString("parentTransfer"), refNumber, "", "SEND",
							"transfercorrespondence");

				} catch (Exception e) {
					e.printStackTrace();
				}

			} else {

				CTSServiceUtil.insertToWSLogs("TransferDocument", usercode, "FAILED",
						"Document_Not_Found_For_The_Selected_Dept");
				theVO.setErrorCode("013");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Document_Not_Found_For_The_Selected_Dept",
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}

		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
			theVO.setErrorDescription(clsStaticData.transKeyWord("Error occured when trying to Retrieve Data",
					CurrentESSession.getPreferedUserLanguage()));
			theVO.setSuccess(false);
			CTSServiceUtil.insertToWSLogs("TransferDocument", usercode, "FAILED", e.getMessage());
			return Response.status(500).entity(theVO).build();

		} finally {
			DBUtil.closePrepareStatement(preparedStatement);
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("TransferDocument", usercode, "SUCCESS", mainObj.toString());
		return Response.status(200).entity(theVO).build();
	}

	public ArrayList<String> checkCompleteDocument(CompleteTransferObject completeTransferObject) {
		ArrayList<String> missing = new ArrayList<String>();
		if (completeTransferObject.getDepartment() == 0) {
			missing.add("Department");
		}

		if (StringUtils.isBlank(completeTransferObject.getReferenceNumber())) {
			missing.add("ReferenceNumber");
		}
		if (StringUtils.isBlank(completeTransferObject.getNote())) {
			missing.add("Note");
		}

		if (StringUtils.isBlank(completeTransferObject.getActionByUser())) {
			missing.add("ActionByUser");
		}

		return missing;
	}

	@POST
	@Path("CompleteDocument")
	@Consumes(MediaType.APPLICATION_JSON)
	public Object CompleteDocument(CompleteTransferObject completeTransferObject, @HeaderParam("Token") String Token,
			@Context HttpServletRequest request) throws Exception {
		DBUtil db = null;
		ResponseVO theVO = new ResponseVO();
		HashMap<String, Object> map = new HashMap<String, Object>();
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		PreparedStatement preparedStatement = null;
		ResultSet res = null;
		theVO.setSuccess(true);
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				theVO.setErrorCode("401");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}

			ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
					request.getSession());
			CurrentESSession.set(ess);
			CurrentESSession.loadUserInfo(usercode);
			CurrentCTSPreferences.validate();

			int loginUser = (int) new UserAPI(usercode).getUser().getUserID();
			if (StringUtils.isBlank(completeTransferObject.getActionByUser())) {
				completeTransferObject.setActionByUser(usercode);

			}
			ArrayList<String> missingList = checkCompleteDocument(completeTransferObject);
			if (!missingList.isEmpty()) {
				theVO.setErrorCode("037");
				theVO.setErrorDescription("Missing fields: " + missingList);
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();

			}
			if (!CTSServiceUtil.validateUserDepartment(completeTransferObject.getDepartment(), loginUser)) {
				CTSServiceUtil.insertToWSLogs("CompleteDocument", usercode, "FAILED",
						"loginUser_Must_Be_In_Receiving_Department");

				theVO.setErrorCode("017");
				theVO.setErrorDescription("loginUser_Must_Be_In_Receiving_Department");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}

			int actionUser = (int) new UserAPI(completeTransferObject.getActionByUser()).getUser().getUserID();

			if (!CTSServiceUtil.validateUserDepartment(completeTransferObject.getDepartment(), actionUser)) {
				CTSServiceUtil.insertToWSLogs("CompleteDocument", usercode, "FAILED",
						"action_by_User_Must_Be_In_Sending_Department");
				theVO.setErrorCode("016");
				theVO.setErrorDescription("action_by_User_Must_Be_In_Sending_Department");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}
			if (!CTSServiceUtil.validateInternalEntity(completeTransferObject.getDepartment())) {

				CTSServiceUtil.insertToWSLogs("CompleteDocument", usercode, "FAILED", "Invalid_Sending_Entity");
				theVO.setErrorCode("001");
				theVO.setErrorDescription("Invalid_Sending_Entity");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}

			db = new DBUtil("CTS");
			String sql = "SELECT t.accepted,t.transfer_id AS parentTransfer,\r\n" + "       t.folder_id,\r\n"
					+ "       t.transfer_priority,\r\n" + "       t.privacy,\r\n" + "       t.transfer_from_dept,\r\n"
					+ "       T.TRANSFER_TYPE\r\n" + "       \r\n" + "  FROM CTS_FOLDER_TRANSFER_INBOX t\r\n"
					+ " WHERE T.REFERENCE_NUMBER = ? " + "and T.TRANSFER_STATUS = 'Inbox' "
					+ "and T.TRANSFER_TO_DEPT_ID =? ";
			// ResultSet res = db.execQuery(sql);

			preparedStatement = db.getConnection().prepareStatement(sql);

			preparedStatement.setString(1, completeTransferObject.getReferenceNumber());
			preparedStatement.setInt(2, completeTransferObject.getDepartment());

			res = preparedStatement.executeQuery();

			if (res.next()) {

				boolean accepted = false;
				if (res.getInt("accepted") == 0) {
					accepted = TransferDocument.accepttransfers(res.getString("parentTransfer"),
							completeTransferObject.getActionByUser());
				} else {
					accepted = true;
				}

				if (accepted) {

					String folderId = res.getString("folder_id");
					String transferId = res.getString("parentTransfer");
					String note = "";

					if (StringUtils.isNotBlank(completeTransferObject.getNote())) {
						note = completeTransferObject.getNote();
					} else {
						note = clsStaticData.transKeyWord("Closed by Webservice by user", "AR") + " : " + usercode;
					}

					String delegatedUserGctId = completeTransferObject.getActionByUser();

					Transfer transfer1 = new Transfer(transferId);
					if ((!delegatedUserGctId.equals("")) && (!delegatedUserGctId.equals("0"))) {
						String userId = String.valueOf(new UserAPI(delegatedUserGctId).getUser().getUserID());
						transfer1.changeStatus("Closed", note, userId);
					} else {
						transfer1.changeStatus("Closed", note, completeTransferObject.getActionByUser());
					}
					boolean result = Correspondence.completeMainCorrespondence(folderId);
					FolderLock lock = new FolderLock();
					lock.setAttribute("TRANSFER_ID", transferId);
					lock.setAttribute("FOLDER_ID", folderId);
					lock.deleteLock();

					// if (!delegatedUserGctId.equalsIgnoreCase("0")) {
					// transfer1.setAttribute("DELEGATE_FOR", delegatedUserGctId);
					// transfer1.save();
					// }
					// String referenceNumber = new
					// Folder(folderId).getStringAttribute("REFERENCE_NUMBER");
					// callAuditTrail(folderId, transferId, referenceNumber, "", "COMPLETETRANSFER",
					// "compeletdraftcorrespondence");
					// processString("true");

					// mainObj.put("isSuccess", "true");
					// return mainObj.toString();

				}

			} else {

				org.json.JSONObject jsonRet12 = new JSONObject();
				CTSServiceUtil.insertToWSLogs("CompleteDocument", usercode, "FAILED",
						"Document_Not_Found_For_The_Selected_Dept");
				theVO.setErrorCode("0136");
				theVO.setErrorDescription("Document_Not_Found_For_The_Selected_Dept");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();

			}

		} catch (Exception e) {
			e.printStackTrace();
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");
			theVO.setSuccess(false);
			CTSServiceUtil.insertToWSLogs("CompleteDocument", usercode, "FAILED", e.getMessage());

		} finally {
			DBUtil.closePrepareStatement(preparedStatement);

			DBUtil.closeRS(res);

			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("CompleteDocument", usercode, "SUCCESS", mainObj.toString());
		return Response.status(200).entity(theVO).build();
	}

	/*
	 * @POST
	 * 
	 * @Path("Transfer")
	 * 
	 * @Consumes(MediaType.APPLICATION_JSON) public String Transfer(String
	 * obj, @HeaderParam("Token") String Token) throws Exception { DBUtil db = null;
	 * DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy"); JSONObject
	 * mainObj = new JSONObject(); JSONObject response = new JSONObject(); JSONArray
	 * arry = new JSONArray(); JSONObject data = null; JSONObject transfer = null;
	 * mainObj.put("response", response); response.put("isSuccess", "true"); String
	 * usercode = ""; String refNumber = ""; String documentsIds = ""; try {
	 * usercode = CTSServiceUtil.validate(Token, response); if
	 * ("false".equals(response.getString("isSuccess"))) return response.toString();
	 * JSONObject object = new JSONObject(obj); String TransferId = (String)
	 * object.get("TransferId"); String ToDepartment = (String)
	 * object.get("ToDepartment"); String Purpose = (String) object.get("Purpose");
	 * db = new DBUtil("CTS"); String sql =
	 * "select t.transfer_id as parentTransfer ,t.folder_id as document,t.transfer_priority as Priority,t.privacy as correspPrivacyLevel,t.transfer_from_dept as dep  from CTS_FOLDER_TRANSFER_INBOX t where t.transfer_id="
	 * + "'" + TransferId + "'"; ResultSet res = db.execQuery(sql); while
	 * (res.next()) { data = new JSONObject(); transfer = new JSONObject(); Date
	 * dueDate = new Date(); data.put("token", Token); data.put("document",
	 * res.getString("document")); documentsIds = res.getString("document");
	 * data.put("parentTransfer", res.getString("parentTransfer"));
	 * data.put("fromWhere", ""); data.put("isRetransfer", 0); data.put("user",
	 * usercode); data.put("dep", res.getString("dep")); transfer.put("CCed",
	 * false); transfer.put("Comments", ""); transfer.put("TransferDueDate",
	 * dateFormat.format(dueDate)); transfer.put("Purpose", Purpose);
	 * transfer.put("RecipientGctId", ToDepartment);
	 * transfer.put("RecipientIsContact", "false"); transfer.put("RecipientIsGroup",
	 * ""); transfer.put("DeliveryTypeId", ""); transfer.put("AttachmentNb", "");
	 * transfer.put("FileNb", ""); transfer.put("correspPrivacyLevel",
	 * res.getString("correspPrivacyLevel")); transfer.put("Priority",
	 * res.getString("Priority")); arry.put(transfer); data.put("transfers", arry);
	 * } TransferDocument.createMultiTransfers(data.toString()); try {
	 * CTSMail.sendMailForTransfer(data.toString()); } catch (Exception ex) { //
	 * Ignore the exception as it is printed out inside the // sendMailForTransfer()
	 * method. } try { refNumber = new
	 * Folder(documentsIds).getStringAttribute("REFERENCE_NUMBER");
	 * CTSServiceUtil.callAuditTrail(documentsIds, TransferId, refNumber, "",
	 * "SEND", "transfercorrespondence");
	 * 
	 * } catch (Exception e) { e.printStackTrace(); } } catch (Exception e) {
	 * e.printStackTrace(); response.put("isSuccess", "false");
	 * response.put("errorDescription",
	 * "Error occured when trying to Retrieve Data"); } finally { DBUtil.close(db);
	 * }
	 * 
	 * CTSServiceUtil.insertToWSLogs("Transfer", usercode, "SUCCESS", "");
	 * 
	 * return mainObj.toString(); }
	 * 
	 * 
	 */
	/*
	 * 
	 * @GET
	 * 
	 * @Path("/testnew") public String tetsttt( @Context HttpServletResponse
	 * response, @Context HttpServletRequest request) throws Exception { JSONObject
	 * obj=new JSONObject(); response.setCharacterEncoding("UTF-8");
	 * response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
	 * obj.put("Status", "Response is String11qqq");
	 * 
	 * return obj.toString(); }
	 * //////////////////////////////////////////////////////////////// web services
	 * 
	 */

	/*
	 * @GET
	 * 
	 * @Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	 * 
	 * @Path("/Login")
	 * //http://localhost:8008/es/CTSIPADUtilities/action/Login?userCode=cts2user&
	 * password=123&includeIcons=true&language=EN //
	 * jhalap:8080/es/CTSMobileService/action/Login?userCode=admin&password=
	 * nzY1vLjyfKJuzxwygt2Oqg==&includeIcons=true&language=EN public Object
	 * login(@QueryParam("UserName") String UserName, @QueryParam("Password") String
	 * Password ) throws Exception {
	 * 
	 * 
	 * 
	 * String tokenId = ""; JSONObject mainObj = new JSONObject(); JSONObject
	 * response = new JSONObject(); response.put("isSuccess", "true");
	 * mainObj.put("response", response); try {
	 * 
	 * CheckUserConnect.Authenticate(UserName, Password); ESToken token = new
	 * ESToken(UserName, -1, 20, true, null); tokenId = token.toString();
	 * mainObj.put("Token", tokenId);
	 * 
	 * 
	 * } catch (Exception e) { e.printStackTrace(); response.put("isSuccess",
	 * "False"); response.put("errorDescription",
	 * "User name or password is incorrect"); CTSServiceUtil.insertToWSLogs("Login",
	 * UserName, "FAILED",response.toString()); }
	 * 
	 * CTSServiceUtil.insertToWSLogs("Login", UserName, "SUCCESS", "");
	 * 
	 * return mainObj.toString();
	 * 
	 * }
	 * 
	 */
	@GET
	@Path("checkTokenValidity")
	public String checkTokenValidity(@HeaderParam("Token") String Token) throws Exception {
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
				return response.toString();
		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		}

		CTSServiceUtil.insertToWSLogs("checkTokenValidity", usercode, "SUCCESS", mainObj.toString());

		return mainObj.toString();
	}

	@GET
	@Path("getAllServiceTypesStopped")
	public String getAllServiceTypes(@HeaderParam("Token") String Token) throws Exception {
		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject purposes = null;
		JSONArray purposesArry = new JSONArray();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
				return response.toString();
			JSONArray JSONArray = CTSValues.getAllServiceTypes();
			for (int i = 0; i < JSONArray.length(); i++) {
				purposes = new JSONObject();
				JSONObject jsonObject1 = JSONArray.getJSONObject(i);
				String Text = jsonObject1.optString("Text");
				String TextAr = jsonObject1.optString("TextAr");
				String Value = jsonObject1.optString("Value");
				purposes.put("Text", Text);
				purposes.put("TextAr", TextAr);
				purposes.put("Value", Value);
				purposesArry.put(purposes);
			}
			mainObj.put("Metadata", purposesArry);
		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getAllServiceTypes", usercode, "SUCCESS", "");
		return mainObj.toString();
	}

	@POST
	@Path("getAllExternalOrganizations")
	public Object getAllExternalOrganizations(IncomingCorrespondence IncomingCorrespondence,
			@HeaderParam("Token") String Token) throws Exception {
		DBUtil db = null;
		ResponseVO theVO = new ResponseVO();
		HashMap<String, Object> map = new HashMap<String, Object>();
		PreparedStatement preparedStatement = null;
		ResultSet res = null;
		MetaDataObject metaData = null;
		JSONObject mainObj = new JSONObject();
		JSONObject purposes = null;
		JSONArray purposesArry = new JSONArray();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		List<Object> label = new ArrayList<Object>();
		response.put("isSuccess", "true");
		String usercode = "";
		String OrgName = IncomingCorrespondence.getOrgName();
//		if (OrgName.length() < 1) {
//			IncomingCorrespondence.setOrgName("");
//		}
		int page = IncomingCorrespondence.getIndex();
		int total = 0;
		if (page == 0) {
			IncomingCorrespondence.setIndex(1);
			page = IncomingCorrespondence.getIndex();
		}
		int lRowNum = IncomingCorrespondence.getSize();
		if (lRowNum == 0) {
			IncomingCorrespondence.setSize(50);
			lRowNum = IncomingCorrespondence.getSize();
		}
		int hRowNum = page * lRowNum;
		int range = hRowNum - lRowNum;
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				theVO.setErrorCode("401");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}
			ArrayList<String> missingList = checkGetAllInternalOrganizations(IncomingCorrespondence);
			if (!missingList.isEmpty()) {
				theVO.setErrorCode("037");
				theVO.setErrorDescription("Missing fields: " + missingList);
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}
			Integer[] intArray = new Integer[] { 50, 100, 150, 200, 250 };
			List<Integer> intList = new ArrayList<>(Arrays.asList(intArray));
			if (!intList.contains(lRowNum)) {
				theVO.setErrorCode("105");
				theVO.setErrorDescription("Wrong Row Size it should be one of: {50, 100, 150, 200, 250}");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();

			}
//			total = SqlTool.selectOneInteger("CTS", "select COUNT(*) from CTS_EXT_ORGANIZATION where org_name_ar LIKE '%"+OrgName.toLowerCase()+"%' or  rg_name LIKE '%"+OrgName.toLowerCase()+"%' ");
			db = new DBUtil("CTS");
			String sql = "";
			if (StringUtils.isBlank(OrgName)) {
				sql = "SELECT * FROM(select DKEY,ORG_NAME,ORG_NAME_AR,ROWNUM R from CTS_EXT_ORGANIZATION  ORDER BY DKEY DESC) where R > ? and R <= ? ";
				preparedStatement = db.getConnection().prepareStatement(sql);
				preparedStatement.setInt(1, range);
				preparedStatement.setInt(2, hRowNum);
				total = SqlTool.selectOneInteger("CTS", "select COUNT(*) from CTS_EXT_ORGANIZATION ");
			} else {

				sql = "SELECT * FROM(select DKEY,ORG_NAME,ORG_NAME_AR,ROWNUM R from CTS_EXT_ORGANIZATION where (ORG_NAME like ? or ORG_NAME_AR like ?) ORDER BY DKEY DESC) where R > ? and R <= ? ";
				preparedStatement = db.getConnection().prepareStatement(sql);
				preparedStatement.setString(1, "%" + OrgName.toLowerCase() + "%");
				preparedStatement.setString(2, "%" + OrgName.toLowerCase() + "%");
				preparedStatement.setInt(3, range);
				preparedStatement.setInt(4, hRowNum);
				total = SqlTool.selectOneInteger("CTS",
						"select COUNT(*) from CTS_EXT_ORGANIZATION where org_name_ar LIKE '%" + OrgName.toLowerCase()
								+ "%' or  org_name LIKE '%" + OrgName.toLowerCase() + "%' ");
			}

			res = preparedStatement.executeQuery();
			if (res.next()) {
				do {
					metaData = new MetaDataObject();
					metaData.setValue(res.getString("DKEY"));
					metaData.setText(res.getString("ORG_NAME"));
					metaData.setTextAr(res.getString("ORG_NAME_AR"));
					label.add(metaData);
				}
				while (res.next());
			} else {
				theVO.setErrorCode("104");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Out Of Range Index");
				return Response.status(400).entity(theVO).build();
			}
			map.put("Index", page);
			map.put("Size", lRowNum);
			map.put("Total", total);
			map.put("ExternalOrganizations", label);
			theVO.setMetaData(map);
			theVO.setSuccess(true);

		} catch (Exception e) {
			e.printStackTrace();
			theVO.setSuccess(false);
			theVO.setErrorCode("500");
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");
			return Response.status(500).entity(theVO).build();
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getAllExternalOrganizations", usercode, "SUCCESS", "");
		return Response.status(200).entity(theVO).build();
	}
//RIBAL
	@POST
	@Path("getAllInternalOrganizations")
	public Object getAllInternalOrganizations(IncomingCorrespondence IncomingCorrespondence,
			@HeaderParam("Token") String Token) throws Exception {

		DBUtil db = null;
		ResponseVO theVO = new ResponseVO();
		HashMap<String, Object> map = new HashMap<String, Object>();
		PreparedStatement preparedStatement = null;
		ResultSet res = null;
		MetaDataObject metaData = null;
		JSONObject mainObj = new JSONObject();
		JSONObject purposes = null;
		JSONArray purposesArry = new JSONArray();
		JSONObject response = new JSONObject();
		List<Object> label = new ArrayList<Object>();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		String OrgName = IncomingCorrespondence.getOrgName();
//		if (OrgName.length() < 1) {
//			IncomingCorrespondence.setOrgName("");
//		}
		int page = IncomingCorrespondence.getIndex();
		int total = 0;
		if (page == 0) {
			IncomingCorrespondence.setIndex(1);
			page = IncomingCorrespondence.getIndex();
		}
		int lRowNum = IncomingCorrespondence.getSize();
		if (lRowNum == 0) {
			IncomingCorrespondence.setSize(50);
			lRowNum = IncomingCorrespondence.getSize();
		}
		int hRowNum = page * lRowNum;
		int range = hRowNum - lRowNum;
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				theVO.setErrorCode("401");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}

			ArrayList<String> missingList = checkGetAllInternalOrganizations(IncomingCorrespondence);
			if (!missingList.isEmpty()) {
				theVO.setErrorCode("037");
				theVO.setErrorDescription("Missing fields: " + missingList);
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}

			Integer[] intArray = new Integer[] { 50, 100, 150, 200, 250 };
			List<Integer> intList = new ArrayList<>(Arrays.asList(intArray));
			if (!intList.contains(lRowNum)) {
				theVO.setErrorCode("105");
				theVO.setErrorDescription("Wrong Row Size it should be one of: {50, 100, 150, 200, 250}");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();

			}

			total = SqlTool.selectOneInteger("dPortal", "select COUNT(*) from CSROLE where dkey>600");
			db = new DBUtil("dPortal");

			String sql = "";
			if (StringUtils.isBlank(OrgName)) {
				sql = "SELECT * FROM (select DKEY,NAME,DESCRIPTION,DESCRIPTION_AR,ROW_NUMBER() over (order by DKEY asc) R from CSROLE) recent WHERE R> ? and R <=? and dkey>600";
				preparedStatement = db.getConnection().prepareStatement(sql);
				preparedStatement.setInt(1, range);
				preparedStatement.setInt(2, hRowNum);
				total = SqlTool.selectOneInteger("dPortal", "select COUNT(*) from CSROLE where dkey>600");
			} else {

				sql = "SELECT * FROM (select DKEY,NAME,DESCRIPTION,DESCRIPTION_AR,ROW_NUMBER() over (order by DKEY asc) R from CSROLE  where (DESCRIPTION_AR like ? or DESCRIPTION like ? OR NAME LIKE ?)) recent WHERE R> ? and R <=? ";
				preparedStatement = db.getConnection().prepareStatement(sql);
				preparedStatement.setString(1, "%" + OrgName.toLowerCase() + "%");
				preparedStatement.setString(2, "%" + OrgName.toLowerCase() + "%");
				preparedStatement.setString(3, "%" + OrgName.toLowerCase() + "%");
				preparedStatement.setInt(4, range);
				preparedStatement.setInt(5, hRowNum);
				total = SqlTool.selectOneInteger("dPortal", "select COUNT(*) from CSROLE where DESCRIPTION_AR LIKE '%"
						+ OrgName.toLowerCase() + "%' or  DESCRIPTION LIKE '%" + OrgName.toLowerCase() + "%' or NAME LIKE '%" + OrgName.toLowerCase() + "%' ");
			}
			res = preparedStatement.executeQuery();
			if (res.next()) {
				do {
					metaData = new MetaDataObject();
					metaData.setValue(res.getString("DKEY"));
					metaData.setText(res.getString("DESCRIPTION"));
					metaData.setTextAr(res.getString("DESCRIPTION_AR"));
					label.add(metaData);
				} 
				while (res.next()) ;
			} else {
				theVO.setErrorCode("104");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Out Of Range Index");
				return Response.status(400).entity(theVO).build();
			}
			map.put("Index", page);
			map.put("Size", lRowNum);
			map.put("Total", total);
			map.put("InternalOrganizations", label);
			theVO.setMetaData(map);
			theVO.setSuccess(true);

		} catch (Exception e) {
			e.printStackTrace();
			theVO.setSuccess(false);
			theVO.setErrorCode("500");
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		CTSServiceUtil.insertToWSLogs("getAllInternalOrganizations", usercode, "SUCCESS", "");
		return Response.status(200).entity(theVO).build();
	}

	@POST
	@Path("getUserOrganizations")
	public Object getUsersOrganizations(IncomingCorrespondence IncomingCorrespondence,
			@HeaderParam("Token") String Token) throws Exception {

		DBUtil db = null;
		ResponseVO theVO = new ResponseVO();
		HashMap<String, Object> map = new HashMap<String, Object>();
		PreparedStatement preparedStatement = null;
		ResultSet res = null;
		MetaDataObject metaData = null;
		JSONObject mainObj = new JSONObject();
		JSONObject purposes = null;
		JSONArray purposesArry = new JSONArray();
		JSONObject response = new JSONObject();
		List<Object> label = new ArrayList<Object>();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		String userName = IncomingCorrespondence.getUserName();
//		if (OrgName.length() < 1) {
//			IncomingCorrespondence.setOrgName("");
//		}
		int page = IncomingCorrespondence.getIndex();
		int total = 0;
		if (page == 0) {
			IncomingCorrespondence.setIndex(1);
			page = IncomingCorrespondence.getIndex();
		}
		int lRowNum = IncomingCorrespondence.getSize();
		if (lRowNum == 0) {
			IncomingCorrespondence.setSize(50);
			lRowNum = IncomingCorrespondence.getSize();
		}
		int hRowNum = page * lRowNum;
		int range = hRowNum - lRowNum;
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				theVO.setErrorCode("401");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}

			ArrayList<String> missingList = checkGetUsersOrganizations(IncomingCorrespondence);
			if (!missingList.isEmpty()) {
				theVO.setErrorCode("037");
				theVO.setErrorDescription("Missing fields: " + missingList);
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}

			Integer[] intArray = new Integer[] { 50, 100, 150, 200, 250 };
			List<Integer> intList = new ArrayList<>(Arrays.asList(intArray));
			if (!intList.contains(lRowNum)) {
				theVO.setErrorCode("105");
				theVO.setErrorDescription("Wrong Row Size it should be one of: {50, 100, 150, 200, 250}");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();

			}

			total = SqlTool.selectOneInteger("dPortal", "select COUNT(*) from CSROLE where dkey>600");
			db = new DBUtil("dPortal");

			String sql = "";
			
				sql = "SELECT * FROM (select DKEY,NAME,DESCRIPTION,DESCRIPTION_AR,ROW_NUMBER() over (order by DKEY asc) R from CSROLE) recent WHERE R> ? and R <=? and dkey>600 and dkey in ("
						+ "select rolekey from csuserroles where userkey in (select dkey from csuser where usercode='"+userName+"'))";
				preparedStatement = db.getConnection().prepareStatement(sql);
				preparedStatement.setInt(1, range);
				preparedStatement.setInt(2, hRowNum);
				total = SqlTool.selectOneInteger("dPortal", "SELECT count(*) FROM (select DKEY,NAME,DESCRIPTION,DESCRIPTION_AR,ROW_NUMBER() over (order by DKEY asc) R from CSROLE) recent WHERE R> ? and R <=? and dkey>600 and dkey in ("
						+ "select rolekey from csuserroles where userkey in (select dkey from csuser where usercode='"+userName+"'))");
			
			res = preparedStatement.executeQuery();
			if (res.next()) {
				do {
					metaData = new MetaDataObject();
					metaData.setValue(res.getString("DKEY"));
					metaData.setText(res.getString("DESCRIPTION"));
					metaData.setTextAr(res.getString("DESCRIPTION_AR"));
					label.add(metaData);
				} 
				while (res.next()) ;
			} else {
				theVO.setErrorCode("109");
				theVO.setSuccess(false);
				theVO.setErrorDescription("User Does not assigned to any department");
				return Response.status(400).entity(theVO).build();
			}
			map.put("Index", page);
			map.put("Size", lRowNum);
			map.put("Total", total);
			map.put("UserName", userName);
			map.put("UserInternalOrganizations", label);
			theVO.setMetaData(map);
			theVO.setSuccess(true);

		} catch (Exception e) {
			e.printStackTrace();
			theVO.setSuccess(false);
			theVO.setErrorCode("500");
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		CTSServiceUtil.insertToWSLogs("getAllInternalOrganizations", usercode, "SUCCESS", "");
		return Response.status(200).entity(theVO).build();
	}
	
	
	@GET
	@Path("getAllPrivacies")
	public Object getAllPrivacies(@HeaderParam("Token") String Token) throws Exception {

		DBUtil db = null;
		ResponseVO theVO = new ResponseVO();
		HashMap<String, Object> map = new HashMap<String, Object>();
		JSONObject response = new JSONObject();
		response.put("isSuccess", "true");
		String usercode = "";
		List<Object> label = new ArrayList<Object>();
		MetaDataObject metaData = null;
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				theVO.setErrorCode("401");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}
			JSONArray JSONArray = CTSValues.getAllPrivacies();
			String Text = "";
			String TextAr = "";
			String Value = "";
			for (int i = 0; i < JSONArray.length(); i++) {
				metaData = new MetaDataObject();
				JSONObject jsonObject1 = JSONArray.getJSONObject(i);
				metaData.setValue(jsonObject1.optString("Value"));
				metaData.setText(jsonObject1.optString("Text"));
				metaData.setTextAr(jsonObject1.optString("TextAr"));
				label.add(metaData);
			}

			map.put("AllPrivacies", label);
			theVO.setMetaData(map);
			theVO.setSuccess(true);
		} catch (Exception e) {
			theVO.setErrorCode("500");
			theVO.setSuccess(false);
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");

			e.printStackTrace();
		} finally {
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getAllPrivacies", usercode, "SUCCESS", "");
		return Response.status(200).entity(theVO).build();
	}

	@GET
	@Path("getAllPriorities")
	public Object getAllPriorities(@HeaderParam("Token") String Token) throws Exception {
		DBUtil db = null;
		ResponseVO theVO = new ResponseVO();
		HashMap<String, Object> map = new HashMap<String, Object>();
		List<Object> label = new ArrayList<Object>();
		JSONObject response = new JSONObject();
		response.put("isSuccess", "true");
		String usercode = "";
		MetaDataObject metaData = null;
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				theVO.setErrorCode("401");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}

			JSONArray JSONArray = CTSValues.getAllPriorities();
			String Text = "";
			String TextAr = "";
			String Value = "";
			for (int i = 0; i < JSONArray.length(); i++) {
				metaData = new MetaDataObject();
//  				purposes = new JSONObject();
				JSONObject jsonObject1 = JSONArray.getJSONObject(i);

				metaData.setValue(jsonObject1.optString("Value"));
				metaData.setText(jsonObject1.optString("Text"));
				metaData.setTextAr(jsonObject1.optString("TextAr"));
				label.add(metaData);
//  				 Text = jsonObject1.optString("Text");
//  				 TextAr = jsonObject1.optString("TextAr");
//				 Value = jsonObject1.optString("Value");
//				purposes.put("Text", Text);
//				purposes.put("TextAr", TextAr);
//				purposes.put("Value", Value);
//  				purposesArry.put(metaData);

			}
			map.put("AllPriorities", label);
			theVO.setMetaData(map);
			theVO.setSuccess(true);
//  			mainObj.put("Metadata", purposesArry);
		} catch (Exception e) {
			theVO.setErrorCode("500");
			theVO.setSuccess(false);
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");
			e.printStackTrace();
//  			response.put("isSuccess", "false");
//  			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getAllPrivacies", usercode, "SUCCESS", "");
		return Response.status(200).entity(theVO).build();
	}

	public ArrayList<String> checkGetAllInternalOrganizations(IncomingCorrespondence incomingCorrespondence) {
		ArrayList<String> missing = new ArrayList<String>();
		if (incomingCorrespondence.getIndex() == 0) {
			missing.add("Index");
		}
//		if (StringUtils.isBlank(incomingCorrespondence.getOrgName())) {
//			missing.add("OrgName");
//		}

		return missing;
	}
	
	public ArrayList<String> checkGetUsersOrganizations(IncomingCorrespondence incomingCorrespondence) {
		ArrayList<String> missing = new ArrayList<String>();
		if (incomingCorrespondence.getIndex() == 0) {
			missing.add("Index");
		}
	if (StringUtils.isBlank(incomingCorrespondence.getUserName())) {
			missing.add("UserName");
		}

		return missing;
	}

	@POST
	@Path("getSendingRulesForOrganization")
	public Object getSendingRulesForOrganization(IncomingCorrespondence IncomingCorrespondence,
			@HeaderParam("Token") String Token) throws Exception {

		DBUtil db = null;
		ResponseVO theVO = new ResponseVO();
		HashMap<String, Object> map = new HashMap<String, Object>();
		PreparedStatement preparedStatement = null;
		ResultSet res = null;
		MetaDataObject metaData = null;
		JSONObject mainObj = new JSONObject();
		JSONObject purposes = null;
		JSONArray purposesArry = new JSONArray();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		List<Object> label = new ArrayList<Object>();
		response.put("isSuccess", "true");
		String usercode = "";
		int SendingENtity = IncomingCorrespondence.getSendingEntity();
		if (SendingENtity == 0) {
			theVO.setErrorCode("037");
			theVO.setErrorDescription("Missing fields: " + "[SendingEntity]");
			theVO.setSuccess(false);
			return Response.status(400).entity(theVO).build();
		}
		int page = IncomingCorrespondence.getIndex();
		int total = 0;
		if (page == 0) {
			IncomingCorrespondence.setIndex(1);
			page = IncomingCorrespondence.getIndex();
		}
		int lRowNum = IncomingCorrespondence.getSize();
		if (lRowNum == 0) {
			IncomingCorrespondence.setSize(10);
			lRowNum = IncomingCorrespondence.getSize();
		}

		int hRowNum = page * lRowNum;
		int range = hRowNum - lRowNum;
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				theVO.setErrorCode("401");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}
			Integer[] intArray = new Integer[] { 10, 20, 30, 40, 50 };
			List<Integer> intList = new ArrayList<>(Arrays.asList(intArray));
			if (!intList.contains(lRowNum)) {
				theVO.setErrorCode("105");
				theVO.setErrorDescription("Wrong Row Size it should be one of: {10, 20, 30, 40, 50}");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();

			}
			total = SqlTool.selectOneInteger("CTS", "select COUNT(*) from CTS_SEND_RULES_LAN where SEND_DEPART_ID = "
					+ SendingENtity + " ORDER BY DKEY ");
			db = new DBUtil("CTS");
			String sql = "SELECT * FROM (select DKEY,REC_DEPART_ID,RECROLENAME_AR,RECROLENAME_EN,ROWNUM R from CTS_SEND_RULES_LAN where SEND_DEPART_ID = ? ORDER BY DKEY ) WHERE R> ? and R <=? ";
			preparedStatement = db.getConnection().prepareStatement(sql);
			preparedStatement.setInt(1, SendingENtity);
			preparedStatement.setInt(2, range);
			preparedStatement.setInt(3, hRowNum);
			res = preparedStatement.executeQuery();
			if (res.next()) {
				while (res.next()) {
					metaData = new MetaDataObject();
					metaData.setValue(res.getString("REC_DEPART_ID"));
					metaData.setText(res.getString("RECROLENAME_EN"));
					metaData.setTextAr(res.getString("RECROLENAME_AR"));
					label.add(metaData);
				}
			} else {
				theVO.setErrorCode("104");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Out Of Range Index");
				return Response.status(400).entity(theVO).build();
			}
			map.put("Index", page);
			map.put("Size", lRowNum);
			map.put("Total", total);
			map.put("SendingRulesForOrganization", label);
			theVO.setMetaData(map);
			theVO.setSuccess(true);

		} catch (Exception e) {
			e.printStackTrace();
			theVO.setSuccess(false);
			theVO.setErrorCode("500");
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		CTSServiceUtil.insertToWSLogs("getAllInternalOrganizations", usercode, "SUCCESS", "");
		return Response.status(200).entity(theVO).build();
	}

	@GET
	@Path("getAllClassificaionStopped")
	public String getAllClassificaion(@HeaderParam("Token") String Token) throws Exception {
		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject purposes = null;
		JSONArray purposesArry = new JSONArray();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
				return response.toString();
			JSONArray JSONArray = CTSValues.getAllClassifications();
			for (int i = 0; i < JSONArray.length(); i++) {
				purposes = new JSONObject();
				JSONObject jsonObject1 = JSONArray.getJSONObject(i);
				String Text = jsonObject1.optString("Text");
				String TextAr = jsonObject1.optString("TextAr");
				String Value = jsonObject1.optString("Value");
				purposes.put("Text", Text);
				purposes.put("TextAr", TextAr);
				purposes.put("Value", Value);
				purposesArry.put(purposes);
			}
			mainObj.put("Metadata", purposesArry);
		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getAllClassificaion", usercode, "SUCCESS", "");
		return mainObj.toString();
	}

	@GET
	@Path("getAllMainSubjectStopped")
	public String getAllMainSubject(@HeaderParam("Token") String Token) throws Exception {
		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject purposes = null;
		JSONArray purposesArry = new JSONArray();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
				return response.toString();
			JSONArray JSONArray = CTSValues.getAllMainSubjects();
			for (int i = 0; i < JSONArray.length(); i++) {
				purposes = new JSONObject();
				JSONObject jsonObject1 = JSONArray.getJSONObject(i);
				String Text = jsonObject1.optString("Text");
				String TextAr = jsonObject1.optString("TextAr");
				String Value = jsonObject1.optString("Value");
				purposes.put("Text", Text);
				purposes.put("TextAr", TextAr);
				purposes.put("Value", Value);
				purposesArry.put(purposes);
			}
			mainObj.put("Metadata", purposesArry);
		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getAllMainSubject", usercode, "SUCCESS", "");
		return mainObj.toString();
	}

	@GET
	@Path("getAllSubSubejctStopped")
	public String getAllSubSubejct(@HeaderParam("Token") String Token) throws Exception {
		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject purposes = null;
		JSONArray purposesArry = new JSONArray();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
				return response.toString();
			JSONArray JSONArray = CTSValues.getAllSubSubjects();
			for (int i = 0; i < JSONArray.length(); i++) {
				purposes = new JSONObject();
				JSONObject jsonObject1 = JSONArray.getJSONObject(i);
				String Text = jsonObject1.optString("Text");
				String TextAr = jsonObject1.optString("TextAr");
				String Value = jsonObject1.optString("Value");
				purposes.put("Text", Text);
				purposes.put("TextAr", TextAr);
				purposes.put("Value", Value);
				purposesArry.put(purposes);
			}
			mainObj.put("Metadata", purposesArry);
		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getAllSubSubejct", usercode, "SUCCESS", "");
		return mainObj.toString();
	}

	@GET
	@Path("getAllCorrespondenceTypeStopped")
	public String getAllCorrespondenceType(@HeaderParam("Token") String Token) throws Exception {
		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject purposes = null;
		JSONArray purposesArry = new JSONArray();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
				return response.toString();
			JSONArray JSONArray = CTSValues.getAllFolderType();
			for (int i = 0; i < JSONArray.length(); i++) {
				purposes = new JSONObject();
				JSONObject jsonObject1 = JSONArray.getJSONObject(i);
				String Text = jsonObject1.optString("Text");
				String TextAr = jsonObject1.optString("TextAr");
				String Value = jsonObject1.optString("Value");
				purposes.put("Text", Text);
				purposes.put("TextAr", TextAr);
				purposes.put("Value", Value);
				purposesArry.put(purposes);
			}
			mainObj.put("Metadata", purposesArry);
		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getAllCorrespondenceType", usercode, "SUCCESS", "");
		return mainObj.toString();
	}

	public ArrayList<String> checkCreateIncomingCorrespondence(IncomingCorrespondence incomingCorrespondence) {
		String mandFields[] = { "Subject", "ReceivingEntity", "SendingEntity", "External_Reference_Number",
				"ActionByUser", "External_reference_date_greg", "External_reference_date_hijri", "Privacy",
				"Priority" };
		ArrayList<String> missing = new ArrayList<String>();
		if (incomingCorrespondence.getPriority() == 0) {
			missing.add("Priority");
		}
		if (incomingCorrespondence.getPrivacy() == 0) {
			missing.add("Privacy");
		}
		if (StringUtils.isBlank(incomingCorrespondence.getExternal_reference_date_hijri())) {
			missing.add("External_reference_date_hijri");
		}
		if (StringUtils.isBlank(incomingCorrespondence.getExternal_reference_date_greg())) {
			missing.add("External_reference_date_greg");
		}
		if (StringUtils.isBlank(incomingCorrespondence.getActionByUser())) {
			missing.add("ActionByUser");
		}
		if (StringUtils.isBlank(incomingCorrespondence.getExternal_Reference_Number())) {
			missing.add("External_Reference_Number");
		}
		if (incomingCorrespondence.getSendingEntity() == 0) {
			missing.add("SendingEntity");
		}
		if (incomingCorrespondence.getReceivingEntity() == 0) {
			missing.add("ReceivingEntity");
		}
		if (StringUtils.isBlank(incomingCorrespondence.getSubject())) {
			missing.add("Subject");
		}

		return missing;
	}

	@POST
	@Path("createIncomingCorrespondence")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public Object createIncomingCorrespondence(IncomingCorrespondence incomingCorrespondence,
			@HeaderParam("Token") String Token, @Context HttpServletRequest request) throws Exception {

		request.setCharacterEncoding("UTF-8");
		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		ResponseVO theVO = new ResponseVO();
		JSONObject response = new JSONObject();
		org.json.JSONObject jsonRet = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		theVO.setSuccess(true);
		String privacyAllowedDept = clsStaticData.getParamString("wsPrivacyAllowedDept");

		String usercode = "";
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				theVO.setErrorCode("401");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}
			ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
					request.getSession());
			CurrentESSession.set(ess);
			CurrentESSession.loadUserInfo(usercode);
			CurrentCTSPreferences.validate();
			Gson gson = new GsonBuilder().serializeNulls().create();
			String json = gson.toJson(incomingCorrespondence);
			JSONObject attachmObj = new JSONObject(json);
			attachmObj.remove("attachments");

			ArrayList<String> missingList = checkCreateIncomingCorrespondence(incomingCorrespondence);
			if (!missingList.isEmpty()) {
				theVO.setErrorCode("037");
				theVO.setErrorDescription("Missing fields: " + missingList);
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();

			}

			if (!checkPrivacy(incomingCorrespondence.getPrivacy())) {

				theVO.setErrorCode("0371");
				theVO.setErrorDescription("Wrong privacy");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}

			if (!checkPriority(incomingCorrespondence.getPriority())) {

				theVO.setErrorCode("0372");
				theVO.setErrorDescription("Wrong priority");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}
			System.out.println("usercode :" + usercode + "  json: " + attachmObj);
			String count = "0";

			if (StringUtils.isBlank(incomingCorrespondence.getActionByUser())) {
				incomingCorrespondence.setActionByUser(usercode);

			}

			int loginUser = (int) new UserAPI(usercode).getUser().getUserID();
			ArrayList<String> allowedLinkedAmanatUsers = new ArrayList<String>();

			if (!allowedLinkedAmanatUsers.contains(usercode)) {

				if (!CTSServiceUtil.validateUserDepartment(incomingCorrespondence.getReceivingEntity(), loginUser)) {
					org.json.JSONObject jsonRet12 = new JSONObject();
					theVO.setErrorCode("017");
					theVO.setErrorDescription("loginUser_Must_Be_In_Receiving_Department");
					theVO.setSuccess(false);
					// jsonRet12.put("Status",clsStaticData.transKeyWord("loginUser_Must_Be_In_Receiving_Department",CurrentESSession.getPreferedUserLanguage()));

					// jsonRet12.put("ErrorCode", "017");

//						mainObj.put("Metadata", jsonRet12);
//						response.put("isSuccess", "false");
					CTSServiceUtil.insertToWSLogs("createIncomingCorrespondence", usercode, "FAILED",
							jsonRet12.toString());
					return Response.status(400).entity(theVO).build();
				}

				int actionUser = (int) new UserAPI(incomingCorrespondence.getActionByUser()).getUser().getUserID();

				if (!CTSServiceUtil.validateUserDepartment(incomingCorrespondence.getReceivingEntity(), actionUser)) {
					theVO.setErrorDescription("action_by_User_Must_Be_In_Receiving_Department");
					theVO.setErrorCode("016");
					theVO.setSuccess(false);
					CTSServiceUtil.insertToWSLogs("createIncomingCorrespondence", usercode, "FAILED",
							"action_by_User_Must_Be_In_Receiving_Department");
					return Response.status(400).entity(theVO).build();
				}
			}

			String linkReferenceNumber = incomingCorrespondence.getLinkedReferenceNumber();

			if (StringUtils.isNotBlank(linkReferenceNumber)
					&& !CTSServiceUtil.validateLinkedReferenceNumber(incomingCorrespondence)) {
				theVO.setErrorDescription("LinkedReferenceNumber");
				theVO.setErrorCode("022");
				theVO.setSuccess(false);
				CTSServiceUtil.insertToWSLogs("createIncomingCorrespondence", usercode, "FAILED",
						"LinkedReferenceNumber");
				return Response.status(400).entity(theVO).build();
			}

			if (StringUtils.isNotBlank(incomingCorrespondence.getPhoneNumber())
					&& !CTSServiceUtil.validatePhoneNumber(incomingCorrespondence.getPhoneNumber())) {
				org.json.JSONObject jsonRet12 = new JSONObject();
				jsonRet12.put("Status", "Invalid  PhoneNumber");

				jsonRet12.put("ErrorCode", "023");

				mainObj.put("Metadata", jsonRet12);
				response.put("isSuccess", "false");
				CTSServiceUtil.insertToWSLogs("createIncomingCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return mainObj;
			}

			if (linkReferenceNumber != null && !linkReferenceNumber.trim().equalsIgnoreCase("")) {
				count = CTSServiceUtil.getIfDocumentExist(incomingCorrespondence);
			}
			String isAttValid = CTSServiceUtil.validateAttachments(incomingCorrespondence.getAttachments());
			System.out.println("--------------------2058"
					+ CTSServiceUtil.validateExternalEntity(incomingCorrespondence.getSendingEntity()));
			System.out.println("-----------!---------2058"
					+ !CTSServiceUtil.validateExternalEntity(incomingCorrespondence.getSendingEntity()));
			if (!CTSServiceUtil.validateExternalEntity(incomingCorrespondence.getSendingEntity())) {
				org.json.JSONObject jsonRet12 = new JSONObject();
				theVO.setSuccess(false);
				theVO.setErrorCode("001");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Sending_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid_Sending_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "001");
				CTSServiceUtil.insertToWSLogs("createIncomingCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			} else if (!CTSServiceUtil.validateInternalEntity(incomingCorrespondence.getReceivingEntity())) {
				org.json.JSONObject jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid_Receiving_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "002");
				theVO.setSuccess(false);
				theVO.setErrorCode("002");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Receiving_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				CTSServiceUtil.insertToWSLogs("createIncomingCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			} else if (incomingCorrespondence.getAttachments() != null && !isAttValid.equals("true")) {
				org.json.JSONObject jsonRet12 = new JSONObject();
				jsonRet12.put("Status",
						clsStaticData.transKeyWord(isAttValid, CurrentESSession.getPreferedUserLanguage()));
				if (isAttValid.contains("Invalid_Att_Doctype")) {
					jsonRet12.put("ErrorCode", "003");
					theVO.setErrorCode("003");
				} else if (isAttValid.contains("Invalid_Att_Ext")) {
					jsonRet12.put("ErrorCode", "004");
					theVO.setErrorCode("004");
				}
				theVO.setErrorDescription(
						clsStaticData.transKeyWord(isAttValid, CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				CTSServiceUtil.insertToWSLogs("createIncomingCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			} else if (incomingCorrespondence.getPrivacy() > 1
					&& !privacyAllowedDept.contains("-" + incomingCorrespondence.getReceivingEntity() + "-")
					&& allowedLinkedAmanatUsers.contains(usercode)) {
				org.json.JSONObject jsonRet12 = new JSONObject();
				jsonRet12.put("Status",
						clsStaticData.transKeyWord("Secrit Correspondences Can Only Send to Secrit Office",
								CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "005");
				theVO.setSuccess(false);
				theVO.setErrorCode("005");
				theVO.setErrorDescription(
						clsStaticData.transKeyWord("Secrit Correspondences Can Only Send to Secrit Office",
								CurrentESSession.getPreferedUserLanguage()));
				CTSServiceUtil.insertToWSLogs("createIncomingCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			} else if (!count.equals("0")) {
				org.json.JSONObject jsonRet12 = new JSONObject();
				if ((incomingCorrespondence.getSendingEntity() == 7497
						|| incomingCorrespondence.getSendingEntity() == 7730
						|| incomingCorrespondence.getSendingEntity() == 8020) && linkReferenceNumber != null
						&& !linkReferenceNumber.trim().equalsIgnoreCase("")) {
					jsonRet12.put("Status", clsStaticData.transKeyWord("correspondence already Replied",
							CurrentESSession.getPreferedUserLanguage()));
					jsonRet12.put("ErrorCode", "006");
					theVO.setErrorCode("006");
					theVO.setErrorDescription(clsStaticData.transKeyWord("correspondence already Replied",
							CurrentESSession.getPreferedUserLanguage()));
				} else {
					jsonRet12.put("Status", clsStaticData.transKeyWord("File already exist",
							CurrentESSession.getPreferedUserLanguage()));
					jsonRet12.put("ErrorCode", "007");
					theVO.setErrorCode("007");
					theVO.setErrorDescription(clsStaticData.transKeyWord("File already exist",
							CurrentESSession.getPreferedUserLanguage()));
				}
				theVO.setSuccess(false);
				CTSServiceUtil.insertToWSLogs("createIncomingCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			} else if (StringUtils.isBlank(incomingCorrespondence.getSubject())) {
				org.json.JSONObject jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid_Empty_Subject",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "008");
				CTSServiceUtil.insertToWSLogs("createIncomingCorrespondence", usercode, "FAILED", jsonRet12.toString());
				theVO.setSuccess(false);
				theVO.setErrorCode("008");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Empty_Subject",
						CurrentESSession.getPreferedUserLanguage()));
				return Response.status(400).entity(theVO).build();
			} else {
				if (StringUtils.isNotBlank(incomingCorrespondence.getSendingEntity() + "")) {
					System.out.println(" -- getSendingEntity(): " + incomingCorrespondence.getSendingEntity());
				}
				if (StringUtils.isNotBlank(incomingCorrespondence.getReceivingEntity() + "")) {
					System.out.println(" -- getReceivingEntity(): " + incomingCorrespondence.getReceivingEntity());
				}
				if (StringUtils.isNotBlank(incomingCorrespondence.getReferenceNumber())) {
					System.out.println(" -- getReferenceNumber(): " + incomingCorrespondence.getReferenceNumber());
				}

				if (StringUtils.isNotBlank(incomingCorrespondence.getAcceptOriginal())) {
					System.out.println(" -- getAcceptOriginal(): " + incomingCorrespondence.getAcceptOriginal());
				}
				if (StringUtils.isNotBlank(incomingCorrespondence.getLinkedReferenceNumber())) {
					System.out.println(
							" -- getLinkedReferenceNumber(): " + incomingCorrespondence.getLinkedReferenceNumber());
				}
				if (StringUtils.isNotBlank(incomingCorrespondence.getVersionNumber())) {
					System.out.println(" -- getVersionNumber(): " + incomingCorrespondence.getVersionNumber());
				}
				if (StringUtils.isNotBlank(incomingCorrespondence.getPrivacy() + "")) {
					System.out.println(" -- getPrivacy(): " + incomingCorrespondence.getPrivacy());
				}
				if (StringUtils.isNotBlank(incomingCorrespondence.getExternal_Reference_Number())) {
					System.out.println(" -- getExternal_Reference_Number(): "
							+ incomingCorrespondence.getExternal_Reference_Number());
				}
				jsonRet = CTSServiceUtil.createdocumentwithoutfile(incomingCorrespondence, usercode);
//				mainObj.put("Metadata", jsonRet);
				Iterator<String> keys = jsonRet.keys();
				HashMap<String, Object> map = new HashMap<String, Object>();

				while (keys.hasNext()) {
					String key = keys.next();
//				    if (jsonRet.get(key) instanceof JSONObject) 
//				    {
					map.put(key, jsonRet.get(key)); // do something with jsonObject here
//				    }
				}
				theVO.setMetaData(map);
				CTSServiceUtil.insertToWSLogs("createIncomingCorrespondence", usercode, "SUCCESS", jsonRet.toString());
			}
		} catch (Exception e) {
			e.printStackTrace();
			if (StringUtils.isNotBlank(incomingCorrespondence.getExternal_Reference_Number())) {
				System.out.println(e.getMessage()
						+ " -- Error occured when trying to Retrieve Data -- getExternal_Reference_Number(): "
						+ incomingCorrespondence.getExternal_Reference_Number());
			}
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
			response.put("ErrorCode", "500");
			CTSServiceUtil.insertToWSLogs("createIncomingCorrespondence", usercode, "FAILED", e.getMessage());
			theVO.setErrorCode("500");
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");
			theVO.setSuccess(false);
			return Response.status(400).entity(theVO).build();
		} finally {
			DBUtil.close(db);
		}

		System.out.println("createIncomingCorrespondence -- " + usercode + " -- responce --" + mainObj.toString());
		return Response.status(200).entity(theVO).build();
	}

	/*
	 * @POST
	 * 
	 * @Path("createIncomingCorrespondenceNew")
	 * 
	 * @Consumes(MediaType.MULTIPART_FORM_DATA)
	 * 
	 * @Produces(MediaType.APPLICATION_JSON + ";charset=utf-8") public String
	 * createIncomingCorrespondenceNew( IncomingCorrespondence
	 * incomingCorrespondence,@HeaderParam("Token") String Token,@Context
	 * HttpServletRequest request) throws Exception {
	 * 
	 * request.setCharacterEncoding("UTF-8"); DBUtil db = null; JSONObject mainObj =
	 * new JSONObject(); org.json.JSONObject jsonRet = new JSONObject(); JSONObject
	 * response = new JSONObject(); mainObj.put("response", response);
	 * response.put("isSuccess", "true");
	 * 
	 * String usercode = ""; try { usercode = CTSServiceUtil.validate(Token,
	 * response); if ("false".equalsIgnoreCase(response.getString("isSuccess")))
	 * return response.toString(); ESSession ess =
	 * CurrentESSession.create(ESSession.RUNAS_SERVLET,
	 * ESSession.RUNMODE_BACKGROUND, request.getSession());
	 * CurrentESSession.set(ess); CurrentESSession.loadUserInfo(usercode); String
	 * count ="0";
	 * 
	 * String linkReferenceNumber =
	 * incomingCorrespondence.getLinkedReferenceNumber();
	 * 
	 * if( (incomingCorrespondence.getSendingEntity() == 7497 ||
	 * incomingCorrespondence.getSendingEntity() == 7730 ||
	 * incomingCorrespondence.getSendingEntity() == 8020) && linkReferenceNumber !=
	 * null && ! linkReferenceNumber.trim().equalsIgnoreCase("") ){ count =
	 * CTSServiceUtil.getIfDocumentExistjaddah_dammam_alahsaa(incomingCorrespondence
	 * ); }else{ count = CTSServiceUtil.getIfDocumentExist(incomingCorrespondence);
	 * 
	 * }
	 * 
	 * 
	 * if (!count.equals("0")) { org.json.JSONObject jsonRet12 = new JSONObject();
	 * if((incomingCorrespondence.getSendingEntity() == 7497 ||
	 * incomingCorrespondence.getSendingEntity() == 7730 ||
	 * incomingCorrespondence.getSendingEntity() == 8020) && linkReferenceNumber !=
	 * null && ! linkReferenceNumber.trim().equalsIgnoreCase("") ){
	 * jsonRet12.put("Status",
	 * clsStaticData.transKeyWord("correspondence already Replied",
	 * CurrentESSession.getPreferedUserLanguage())); }else{ jsonRet12.put("Status",
	 * clsStaticData.transKeyWord("File already exist",
	 * CurrentESSession.getPreferedUserLanguage())); } mainObj.put("Metadata",
	 * jsonRet12); response.put("isSuccess", "false");
	 * 
	 * }else{
	 * 
	 * jsonRet = CTSServiceUtil.createdocumentwithoutfile(incomingCorrespondence,
	 * usercode); mainObj.put("Metadata", jsonRet); } } catch (Exception e) {
	 * e.printStackTrace(); response.put("isSuccess", "false");
	 * response.put("errorDescription",
	 * "Error occured when trying to Retrieve Data"); } finally { DBUtil.close(db);
	 * }
	 * 
	 * CTSServiceUtil.insertToWSLogs("createIncomingCorrespondenceNew", usercode,
	 * "SUCCESS", mainObj.toString()); return mainObj.toString(); }
	 * 
	 */

	@GET
	@Path("getExternalDocumentInfo")
	public String getExternalDocumentInfo(IncomingCorrespondence incomingCorrespondence,
			@HeaderParam("Token") String Token) throws Exception {
		DBUtil db = null;
		ResultSet rs = null;
		JSONObject parentObj = new JSONObject();
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		JSONObject metadata = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		PreparedStatement preparedStatement = null;
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				return response.toString();
			}
			db = new DBUtil("CTS");

			String ExtRefNb = incomingCorrespondence.getExternal_Reference_Number();
			Integer source = incomingCorrespondence.getSendingEntity();
			String ExtRefDateHijri = incomingCorrespondence.getExternal_reference_date_hijri();
			String version = incomingCorrespondence.getVersionNumber();

			String ex_ref = incomingCorrespondence.getExternal_Reference_Number();
			if (ex_ref != null && !ex_ref.trim().equalsIgnoreCase("") && version != null
					&& !version.trim().equalsIgnoreCase("")) {
				ExtRefNb = ex_ref + "/" + version;
			}

			String sqlQuery = "select reference_number from csfolder c where c.REFERENCE_NUMBER  is  not  null and  c.EXTERNAL_REFERENCE ='"
					+ ExtRefNb + "' and c.SOURCE=? and c.EXTERNAL_REF_DATE_HIJRI=?";

			preparedStatement = db.getConnection().prepareStatement(sqlQuery);

			System.out.println("getExternalDocumentInfo -- >> " + sqlQuery);
//			String linkReferenceNumber =  incomingCorrespondence.getLinkedReferenceNumber();
//			if (incomingCorrespondence.getSendingEntity() == 7497 && linkReferenceNumber != null && ! linkReferenceNumber.trim().equalsIgnoreCase("") ) {
//				sqlQuery = "select reference_number from csfolder c JOIN CTS_FOLDER_LINK  L  ON L.Folder_Id =c.Dkey"
//						+ " JOIN csfolder  f  ON L.Linked_Folder_Id =F.Dkey  where f.REFERENCE_NUMBER  is  not  null and    f.REFERENCE_NUMBER = '" + linkReferenceNumber + "' AND   f.TYPE = 'Outgoing' and   c.EXTERNAL_REFERENCE ='" + ExtRefNb
//						+ "' and c.SOURCE='" + source + "' and c.EXTERNAL_REF_DATE_HIJRI='" + ExtRefDateHijri + "'";
//			}
			// rs = db.execQuery(sqlQuery);

			preparedStatement.setInt(1, source);

			preparedStatement.setString(2, ExtRefDateHijri);

			rs = preparedStatement.executeQuery();
			if (rs.next()) {
				System.out.println("getExternalDocumentInfo  1234");
				metadata.put("reference_number", rs.getString("reference_number"));
			}
			mainObj.put("Metadata", metadata);
		} catch (Exception e) {
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
			e.printStackTrace();
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);

			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getExternalDocumentInfo", usercode, "SUCCESS", "");

		return mainObj.toString();
	}

	/*
	 * @POST
	 * 
	 * @Path("updateOutgoingDocumentResponse")
	 * 
	 * @Consumes(MediaType.APPLICATION_JSON) public String
	 * updateOutgoingDocumentResponse(String obj, @HeaderParam("Token") String
	 * Token) throws Exception { DBUtil db = null; JSONObject mainObj = new
	 * JSONObject(); JSONObject response = new JSONObject();
	 * 
	 * response.put("isSuccess", "true"); mainObj.put("response", response); String
	 * usercode = "";
	 * 
	 * try { usercode = CTSServiceUtil.validate(Token, response); if
	 * ("false".equals(response.getString("isSuccess"))) return response.toString();
	 * JSONObject object = new JSONObject(obj); String MomraReferenceNumber =
	 * (String) object.get("MomraReferenceNumber"); String ExternalReferenceNumber =
	 * (String) object.get("ExternalReferenceNumber");
	 * 
	 * if (StringUtils.isNotBlank((String) object.get("VersionNumber"))) {
	 * ExternalReferenceNumber += "/" + (String) object.get("VersionNumber"); }
	 * 
	 * String SendingEntity = (String) object.get("SendingEntity"); db = new
	 * DBUtil("CTS"); String sql = " UPDATE TAKAMOL_CTS..CTS_TRANSFER TT \r\n" +
	 * "   SET TT.EXTERNAL_REFERENCE = '" + ExternalReferenceNumber + "' \r\n" +
	 * " WHERE TT.DKEY =\r\n" + "          (SELECT T.DKEY\r\n" +
	 * "             FROM TAKAMOL_CTS..CTS_TRANSFER T \r\n" +
	 * "                  INNER JOIN TAKAMOL_CTS..CSFOLDER F ON F.DKEY = T.FOLDER_ID \r\n"
	 * + "            WHERE     F.REFERENCE_NUMBER = '" + MomraReferenceNumber +
	 * "' \r\n" + "                  AND T.Transfer_To_Dept IN ('" + SendingEntity +
	 * "')\r\n" + "                  AND T.EXTERNAL_REFERENCE = 'false')";
	 * System.out.println(
	 * "-------------------------------------------------------------");
	 * System.out.println(sql);
	 * 
	 * System.out.println(
	 * "-------------------------------------------------------------");
	 * 
	 * System.out.println(
	 * "-------------------------------------------------------------");
	 * 
	 * System.out.println(
	 * "-------------------------------------------------------------"); int res =
	 * db.execModify(sql); System.out.println(
	 * "updateOutgoingDocumentResponse --  MomraReferenceNumber -- " +
	 * MomraReferenceNumber +
	 * " ----- ExternalReferenceNumber "+ExternalReferenceNumber); } catch
	 * (Exception e) { e.printStackTrace(); response.put("isSuccess", "false");
	 * response.put("errorDescription",
	 * "Error occured when trying to Retrieve Data"); } finally { DBUtil.close(db);
	 * }
	 * 
	 * CTSServiceUtil.insertToWSLogs("updateOutgoingDocumentResponse", usercode,
	 * "SUCCESS", "");
	 * 
	 * return mainObj.toString(); }
	 * 
	 * 
	 * 
	 * 
	 */

	@GET
	@Path("getBranchDocumentDetails")
	public String getBranchDocumentDetails(@HeaderParam("Token") String Token,
			@QueryParam("referenceNumber") String referenceNumber, @QueryParam("year") String year) {
		DBUtil dbDocument = null;
		ResultSet resultsetDocument = null;
		es.rest.DocumentDetails documentDetails = new es.rest.DocumentDetails();
		Gson gson = new GsonBuilder().serializeNulls().create();

		String usercode = "";
		PreparedStatement preparedStatement = null;
		PreparedStatement transPreparedStatement = null;

		try {

			if (StringUtils.isNotBlank(referenceNumber) && !CTSServiceUtil.validateReferenceNumber(referenceNumber)) {

				documentDetails.setScucess(false);
				documentDetails.setMessage(clsStaticData.transKeyWord("Invalid Reference Number",
						CurrentESSession.getPreferedUserLanguage()));

				String json = gson.toJson(documentDetails);
				return json;
			}

			if (StringUtils.isBlank(year) || !CTSServiceUtil.validateYear(year)) {

				documentDetails.setScucess(false);
				documentDetails.setMessage(
						clsStaticData.transKeyWord("Invalid Year", CurrentESSession.getPreferedUserLanguage()));
				String json = gson.toJson(documentDetails);
				return json;

			}

			JSONObject response = new JSONObject();
			response.put("isSuccess", "true");

			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				return response.toString();
			}
		} catch (Exception e) {
			e.printStackTrace();
			documentDetails.setScucess(false);
			documentDetails.setMessage("Invalid account");
			String json = gson.toJson(documentDetails);
			return json;
		}
		try {
			CTSCService ctscService = null;
			String fullRefNumber = year + "/" + referenceNumber;

			List<es.rest.DocumentDetails.Document> documents = new ArrayList<es.rest.DocumentDetails.Document>();
			documentDetails.setScucess(true);
			documentDetails.setMessage("");
			int branch = CTSServiceUtil.getbranchUser(usercode);

			if (branch == 0) {
				;
				throw new Exception();
			}
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			dbDocument = new DBUtil("CTS");
			String sql = "select unique(F.Folder_Id),f.REFERENCE_NUMBER,f.TYPE_NAME_AR,f.LABEL,f.NOTE,f.CREATION_DATE,f.creation_Date_Hijri,f.privacy"
					+ "  ,f.priority,f.attachment_Description,f.creation_Date_Hijri,f.NATIONAL_ID,f.PHONE_NUMBER,f.EXTERNAL_REFERENCE,f.EXTERNAL_REF_DATE,f.EXTERNAL_REF_DATE_HIJRI  "
					+ " from  CTS_FOLDER_TRANSFER_INBOX f where   (TRANSFER_FROM_BRANCH_ID = ? or TRANSFER_TO_BRANCH_ID =?)"
					+ "  and     (  f.Reference_Number =? or f.Reference_Number =?   )     and HIJRI_YEAR =?";

			preparedStatement = dbDocument.getConnection().prepareStatement(sql);
			preparedStatement.setInt(1, branch);
			preparedStatement.setInt(2, branch);
			preparedStatement.setString(3, fullRefNumber);
			preparedStatement.setString(4, referenceNumber);
			preparedStatement.setString(5, year);

			resultsetDocument = preparedStatement.executeQuery();

			while (resultsetDocument.next()) {
				Document document = documentDetails.new Document();
				document.setFolder_Id(resultsetDocument.getString("FOLDER_ID"));
				document.setReference_Number(resultsetDocument.getString("REFERENCE_NUMBER"));
				document.setType(resultsetDocument.getString("TYPE_NAME_AR"));
				document.setSubject(resultsetDocument.getString("LABEL"));
				document.setNote(resultsetDocument.getString("NOTE"));
				document.setCreation_Date(resultsetDocument.getString("CREATION_DATE"));
				document.setCreation_Date_Hijri(resultsetDocument.getString("creation_Date_Hijri"));
				document.setPrivacy(resultsetDocument.getString("privacy"));
				document.setPriority(resultsetDocument.getString("priority"));
//				document.setAttachment_Description(resultsetDocument.getString("attachment_Description"));
//				document.setNational_Id(resultsetDocument.getString("NATIONAL_ID"));
//				document.setPhone_Number(resultsetDocument.getString("PHONE_NUMBER"));
				document.seteXTERNAL_REFERENCE(resultsetDocument.getString("EXTERNAL_REFERENCE"));
				document.seteXTERNAL_REF_DATE(resultsetDocument.getString("EXTERNAL_REF_DATE"));
				document.seteXTERNAL_REF_DATE_HIJRI(resultsetDocument.getString("EXTERNAL_REF_DATE_HIJRI"));

				DBUtil dbTransfer = null;
				ResultSet resultsetTransfer = null;
				List<es.rest.DocumentDetails.Transfer> transfers = new ArrayList<es.rest.DocumentDetails.Transfer>();
				try {
					dbTransfer = new DBUtil("CTS");
					String transSql = "select * from TAKAMOL_CTS..CTS_FOLDER_TRANSFER_INBOX f where FOLDER_ID =? and HIJRI_YEAR >=?   "
							+ " and  (TRANSFER_FROM_BRANCH_ID = ? or TRANSFER_TO_BRANCH_ID =?)";

					transPreparedStatement = dbTransfer.getConnection().prepareStatement(transSql);
					transPreparedStatement.setString(1, document.getFolder_Id());
					transPreparedStatement.setString(2, year);

					transPreparedStatement.setInt(3, branch);

					transPreparedStatement.setInt(4, branch);

					resultsetTransfer = transPreparedStatement.executeQuery();

					while (resultsetTransfer.next()) {

						es.rest.DocumentDetails.Transfer transfer = documentDetails.new Transfer();
						transfer.setTransfer_Id(resultsetTransfer.getString("TRANSFER_ID"));
						transfer.setTRANSFER_TYPE(resultsetTransfer.getString("TRANSFER_TYPE_TEXT"));
						transfer.setTRANSFER_FROM_DEPT(resultsetTransfer.getString("TRANSFER_FROM_DEPT_AR"));
						transfer.setTRANSFER_TO_DEPT(resultsetTransfer.getString("TRANSFER_TO_DEPT_AR"));
						transfer.setTRANSFER_SUBJECT(resultsetTransfer.getString("TRANSFER_SUBJECT"));
						transfer.setTRANSFER_STATUS(resultsetTransfer.getString("TRANSFER_STATUS"));
						transfer.setACCEPTED(resultsetTransfer.getString("ACCEPTED"));
						transfer.setPARENT_TRANSFER(resultsetTransfer.getString("PARENT_TRANSFER"));
						transfer.setTRANSFER_FROM(resultsetTransfer.getString("TRANSFER_FROM_AR"));
						transfer.setTRANSFER_TO(resultsetTransfer.getString("TRANSFER_TO_AR"));
						transfer.setTRANSFER_DATE(resultsetTransfer.getString("EXTERNAL_REF_DATE"));
						transfer.setTRANSFER_HIJRI_DATE(resultsetTransfer.getString("TRANSFER_HIJRI_DATE"));
						transfer.setEXTERNAL_REFERENCE(resultsetTransfer.getString("T_EXTERNAL_REFERENCE"));
						transfers.add(transfer);
					}
				} catch (Exception e) {
					e.printStackTrace();
				} finally {

					DBUtil.closePrepareStatement(transPreparedStatement);

					DBUtil.closeRS(resultsetTransfer);
					DBUtil.close(dbTransfer);
				}
				document.setTransfers(transfers);
				documents.add(document);

			}

			documentDetails.setScucess(true);
			documentDetails.setMessage("" + documents.size());
			documentDetails.setDocuments(documents);
		} catch (Exception e) {
			e.printStackTrace();
			documentDetails.setScucess(false);
			documentDetails.setMessage(e.getMessage());
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);

			DBUtil.closeRS(resultsetDocument);
			DBUtil.close(dbDocument);
		}
		String json = gson.toJson(documentDetails);

		CTSServiceUtil.insertToWSLogs("getBranchDocumentDetails", usercode, "SUCCESS", "");

		return json;
	}

	@GET
	@Path("getDepartmentUserCount")
	public String getDepartmentUserCount(@HeaderParam("Token") String Token, @QueryParam("USERCODE") String USERCODE,
			@QueryParam("USERNUMBER") String USERNUMBER) throws Exception {
		DBUtil db = null;
		ResultSet rs = null;
		DepartmentUserCount departmentUserCount = new DepartmentUserCount();
		Gson gson = new GsonBuilder().serializeNulls().create();
		List<es.rest.DepartmentUserCount.DepartmentCount> departmentCounts = new ArrayList<es.rest.DepartmentUserCount.DepartmentCount>();
		departmentUserCount.setScucess(true);
		departmentUserCount.setMessage("");
		String usercodefrotoken = "";
		int count = 0;
		JSONObject response = new JSONObject();
		response.put("isSuccess", "true");
		PreparedStatement preparedStatement = null;

		try {
			try {
				usercodefrotoken = CTSServiceUtil.validate(Token, response);

				if ("false".equals(response.getString("isSuccess"))) {
					return response.toString();
				}
			} catch (Exception e) {
				e.printStackTrace();
				departmentUserCount.setScucess(false);
				departmentUserCount.setMessage("Invalid account");
				String json = gson.toJson(departmentUserCount);
				return json;
			}

			int branch = CTSServiceUtil.getbranchUser(usercodefrotoken);
			int userdkey = CTSServiceUtil.getUserNumber(USERCODE, USERNUMBER, branch);

			db = new DBUtil("CTS");
			String Query = " Select  r.name ,R.Description_Ar ,count(t.dkey) as  count From TAKAMOL_CTS..Cts_Transfer t "
					+ " join  TAKAMOL_PORTAL..Csrole  r  on r.dkey =T.Transfer_To_Dept_Id "
					+ " where Transfer_To_Id  =? and TRANSFER_STATUS  ='Inbox'  and  Transfer_To_Branch_Id=? Group By  r.name ,R.Description_Ar";
			// rs = db.execQuery(Query);

			preparedStatement = db.getConnection().prepareStatement(Query);
			preparedStatement.setInt(1, userdkey);
			preparedStatement.setInt(2, branch);

			rs = preparedStatement.executeQuery();

			while (rs.next()) {
				DepartmentCount document = departmentUserCount.new DepartmentCount();
				document.setName(rs.getString("name"));
				document.setDescription_Ar(rs.getString("Description_Ar"));
				document.setCount(rs.getString("count"));
				departmentCounts.add(document);
				count++;
			}
			departmentUserCount.setDocuments(departmentCounts);
			departmentUserCount.setCount(String.valueOf(count));
		} catch (Exception e) {
			e.printStackTrace();
			departmentUserCount.setScucess(false);
			departmentUserCount.setMessage("Invalid account");
			String json = gson.toJson(departmentUserCount);
			return json;
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);

			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		String json = gson.toJson(departmentUserCount);

		CTSServiceUtil.insertToWSLogs("getDepartmentUserCount", usercodefrotoken, "SUCCESS", "");

		return json;
	}

	@GET
	@Path("getDepartmentDocumentTransfer")
	public String getDepartmentDocumentTransfer(@HeaderParam("Token") String Token,
			@QueryParam("ReferenceNumber") String referenceNumber, @QueryParam("year") String year,
			@QueryParam("Transfer_To_Dept") String Transfer_To_Dept,
			@QueryParam("Transfer_From_Dept") String Transfer_From_Dept) throws Exception {
		DBUtil db = null;
		ResultSet resultsetTransfer = null;
		DepartmentTransfers departmentUserCount = new DepartmentTransfers();
		Gson gson = new GsonBuilder().serializeNulls().create();
		List<es.rest.DepartmentTransfers.Transfer> transfers = new ArrayList<es.rest.DepartmentTransfers.Transfer>();
		departmentUserCount.setScucess(true);
		departmentUserCount.setMessage("");
		String usercodefrotoken = "";
		int count = 0;
		JSONObject response = new JSONObject();
		response.put("isSuccess", "true");
		PreparedStatement preparedStatement = null;

		try {

			if (StringUtils.isNotBlank(referenceNumber) && !CTSServiceUtil.validateReferenceNumber(referenceNumber)) {

				departmentUserCount.setScucess(false);
				departmentUserCount.setMessage(clsStaticData.transKeyWord("Invalid Reference Number",
						CurrentESSession.getPreferedUserLanguage()));

				String json = gson.toJson(departmentUserCount);
				return json;
			}

			if (StringUtils.isBlank(year) || !CTSServiceUtil.validateYear(year)) {

				departmentUserCount.setScucess(false);
				departmentUserCount.setMessage(
						clsStaticData.transKeyWord("Invalid Year", CurrentESSession.getPreferedUserLanguage()));
				String json = gson.toJson(departmentUserCount);
				return json;

			}
			try {
				usercodefrotoken = CTSServiceUtil.validate(Token, response);

				if ("false".equals(response.getString("isSuccess"))) {
					return response.toString();
				}
			} catch (Exception e) {
				e.printStackTrace();
				departmentUserCount.setScucess(false);
				departmentUserCount.setMessage("Invalid account");
				String json = gson.toJson(departmentUserCount);
				return json;
			}

			db = new DBUtil("CTS");
			String Query = "  select *  from  CTS_FOLDER_TRANSFER_INBOX  where Reference_Number = ? and  year = ? and TRANSFER_FROM_DEPT =?  and  TRANSFER_TO_DEPT  =? order  by Transfer_Id desc";
			// resultsetTransfer = db.execQuery(Query);

			preparedStatement = db.getConnection().prepareStatement(Query);
			preparedStatement.setString(1, referenceNumber);
			preparedStatement.setString(2, year);
			preparedStatement.setString(3, Transfer_From_Dept);
			preparedStatement.setString(4, Transfer_To_Dept);

			resultsetTransfer = preparedStatement.executeQuery();

			while (resultsetTransfer.next()) {
				es.rest.DepartmentTransfers.Transfer transfer = departmentUserCount.new Transfer();
				transfer.setTransfer_Id(resultsetTransfer.getString("TRANSFER_ID"));
				transfer.setTRANSFER_TYPE(resultsetTransfer.getString("TRANSFER_TYPE_TEXT"));
				transfer.setTRANSFER_FROM_DEPT(resultsetTransfer.getString("TRANSFER_FROM_DEPT_AR"));
				transfer.setTRANSFER_TO_DEPT(resultsetTransfer.getString("TRANSFER_TO_DEPT_AR"));
				transfer.setTRANSFER_SUBJECT(resultsetTransfer.getString("TRANSFER_SUBJECT"));
				transfer.setTRANSFER_STATUS(resultsetTransfer.getString("TRANSFER_STATUS"));
				transfer.setACCEPTED(resultsetTransfer.getString("ACCEPTED"));
				transfer.setPARENT_TRANSFER(resultsetTransfer.getString("PARENT_TRANSFER"));
				transfer.setTRANSFER_FROM(resultsetTransfer.getString("TRANSFER_FROM_AR"));
				transfer.setTRANSFER_TO(resultsetTransfer.getString("TRANSFER_TO_AR"));
				transfer.setTRANSFER_DATE(resultsetTransfer.getString("EXTERNAL_REF_DATE"));
				transfer.setTRANSFER_HIJRI_DATE(resultsetTransfer.getString("TRANSFER_HIJRI_DATE"));
				transfer.setEXTERNAL_REFERENCE(resultsetTransfer.getString("T_EXTERNAL_REFERENCE"));
				transfers.add(transfer);
			}
			departmentUserCount.setTransfers(transfers);
			departmentUserCount.setCount("" + transfers.size());
		} catch (Exception e) {
			e.printStackTrace();
			departmentUserCount.setScucess(false);
			departmentUserCount.setMessage("0");
			String json = gson.toJson(departmentUserCount);
			return json;
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);

			DBUtil.closeRS(resultsetTransfer);
			DBUtil.close(db);
		}
		String json = gson.toJson(departmentUserCount);

		CTSServiceUtil.insertToWSLogs("getDepartmentDocumentTransfer", usercodefrotoken, "SUCCESS", "");

		return json;

	}

	public ArrayList<String> checkDocumentReviewCardDetails(IncomingCorrespondence incomingCorrespondence) {
		ArrayList<String> missing = new ArrayList<String>();
		if (StringUtils.isBlank(incomingCorrespondence.getYear())) {
			missing.add("Year");
		}
		if (StringUtils.isBlank(incomingCorrespondence.getReferenceNumber())) {
			missing.add("ReferenceNumber");
		}

		return missing;
	}

	@POST
	@Path("getDocumentReviewCardDetails")
	public Object getDocumentReviewCardDetails(@HeaderParam("Token") String Token,
			IncomingCorrespondence IncomingCorrespondence) throws Exception {
		DBUtil dbDocument = null;
		ResponseVO theVO = new ResponseVO();
		HashMap<String, Object> map = new HashMap<String, Object>();
		theVO.setSuccess(true);
		ResultSet resultsetDocument = null;
		PreparedStatement preparedStatement = null;
		es.rest.DocumentDetails documentDetails = new es.rest.DocumentDetails();
		Gson gson = new GsonBuilder().serializeNulls().create();
		JSONObject response = new JSONObject();
		response.put("isSuccess", "true");
		String usercodefrotoken = "";
		Document document = documentDetails.new Document();
		String year = IncomingCorrespondence.getYear();
		String referenceNumber = IncomingCorrespondence.getReferenceNumber();
		try {
			if ("false".equals(response.getString("isSuccess"))) {
				theVO.setErrorCode("401");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}

			ArrayList<String> missingList = checkDocumentReviewCardDetails(IncomingCorrespondence);
			if (!missingList.isEmpty()) {
				theVO.setErrorCode("037");
				theVO.setErrorDescription("Missing fields: " + missingList);
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();

			}

			if (StringUtils.isBlank(referenceNumber)) {
				theVO.setSuccess(false);
				theVO.setErrorDescription("referenceNumber must be filled");
				return Response.status(400).entity(theVO).build();
			}

			if (StringUtils.isBlank(year) || !CTSServiceUtil.validateYear(year)) {
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Year");
				return Response.status(400).entity(theVO).build();
			}

			List<es.rest.DocumentDetails.Document> documents = new ArrayList<es.rest.DocumentDetails.Document>();
			documentDetails.setScucess(true);
			documentDetails.setMessage("");
			dbDocument = new DBUtil("CTS");
		/*	String sql = "SELECT   F.DKEY , reference_number,F.priority ,F.NOTE , decode(F.privacy,1,F.LABEL,'.............') AS SUBJECT,  "
					+ " F.CREATION_DATE,F.creation_date_hijri,  FROM_DEP.DESCRIPTION_AR AS transfer_from_dept_AR,"
					+ " nvl(TO_DEP.DESCRIPTION_AR,EXT.ORG_NAME_AR)    TRANSFER_TO_DEPT_AR,"
					+ " FROM_USER.FIRSTNAME_AR || ' ' || FROM_USER.LASTNAME_AR      AS TRANSFER_FROM_AR,"
					+ " TO_USER.FIRSTNAME_AR || ' ' || TO_USER.LASTNAME_AR      AS TRANSFER_TO_AR,"
					+ " Registered_By.FIRSTNAME_AR || ' ' || Registered_By.LASTNAME_AR      AS Registered_By,"
					+ " nvl(r1e.DESCRIPTION_AR, extOrg2.org_name_ar)    source,nvl(r1we.DESCRIPTION_AR,"
					+ " extOrg1.org_name_ar) target, r2.DESCRIPTION_AR AGENCY_DESCRIPTION,"
					+ "  Br.Branch_Name Branch_Name, F.EXTERNAL_REF_DATE_HIJRI , F.EXTERNAL_REFERENCE   ,"
					+ "    F.Type   " + "         ,F.privacy " + " FROM TAKAMOL_CTS..Csfolder F "
//  							+ " join  TAKAMOL_CTS..Cts_Folder_Type  ftype on F.Type = ftype.TYPE_NAME"
					+ " left  JOIN TAKAMOL_CTS..CTS_EXT_ORGANIZATION extOrg1 ON "
					+ " (extOrg1.dkey = F.target  and F.Type ='Outgoing' ) " + "  left JOIN TAKAMOL_PORTAL..csrole r1e on "
					+ "   (r1e.dkey = F.SOURCE    and F.Type <> 'Incoming' )"
					+ "   left JOIN TAKAMOL_CTS..CTS_EXT_ORGANIZATION extOrg2 ON"
					+ " (extOrg2.dkey = F.source  and F.Type ='Incoming' ) " + " left  JOIN TAKAMOL_PORTAL..csrole r1we on "
					+ "   (r1we.dkey = F.target    and F.Type   <> 'Outgoing')"
					+ " join TAKAMOL_CTS..Cts_Transfer  t  on T.Folder_Id =f.dkey  " + " JOIN TAKAMOL_PORTAL..CSROLE FROM_DEP   "
					+ "   ON t.TRANSFER_FROM_DEPT_ID = FROM_DEP.dkey  " + " left JOIN TAKAMOL_PORTAL..CSUSER FROM_USER  "
					+ " ON t.TRANSFER_FROM_ID = FROM_USER.dkey "
					+ " LEFT JOIN TAKAMOL_PORTAL..CSUSER TO_USER ON t.TRANSFER_TO_ID = TO_USER.dkey "
					+ " LEFT JOIN TAKAMOL_PORTAL..CSUSER Registered_By ON F.REGISTERED_BY = Registered_By.USERCODE "
					+ "  LEFT JOIN TAKAMOL_CTS..CTS_EXT_ORGANIZATION EXT "
					+ " ON T.TRANSFER_TO_DEPT_ID = EXT.DKEY and t.TRANSFER_TO_DEPT is not null  and t.isExternal = 1"
					+ "  LEFT JOIN TAKAMOL_PORTAL..CSROLE TO_DEP   ON t.TRANSFER_TO_DEPT_ID = TO_DEP.dkey and t.isexternal =0"
					+ " left join TAKAMOL_PORTAL..csrole r1 on  ((r1.dkey = F.SOURCE  and F.Type ='Outgoing')"
					+ " or (r1.dkey = F.target  and F.Type  in ('Incoming','Internal') ) )"
					+ "  left join TAKAMOL_CTS..Cts_Lookup_Branch br on "
					+ " ((R1.Branch_Id = Br.Branch_Id  and F.Type ='Outgoing')"
					+ " or (r1.Branch_Id = Br.Branch_Id   and F.Type  in ('Incoming','Internal') ) )"
					+ " left join TAKAMOL_PORTAL..csrole r2 on " + "  ( (r2.name = r1.agency_code and F.Type ='Outgoing' )"
					+ " or (r2.name = r1.agency_code and F.Type in ('Incoming','Internal') ))"
					+ "  WHERE   t.HIJRI_YEAR >= ?" + "  and  (F.Reference_Number = ? " + "      )"
					+ "    and   t.dkey  = (    SELECT MAX(dkey)    FROM TAKAMOL_CTS..Cts_Transfer   maxtest "
					+ " WHERE maxtest.Folder_Id = f.dkey   and TRANSFER_TYPE ='TO' "
					+ " and  maxtest.HIJRI_YEAR >= ? )   " + "order  by TRUNC(to_date(f.CREATION_DATE, 'dd/MM/yyyy'))";*/
			String sql ="SELECT  F.DKEY , reference_number,F.priority ,F.NOTE,CASE F.privacy WHEN '1' THEN F.LABEL ELSE '...........' end as SUBJECT,"
					+ " F.CREATION_DATE,F.creation_date_hijri,"  
					+ " FROM_DEP.DESCRIPTION_AR AS transfer_from_dept_AR, "
					//+ " CASE WHEN TO_DEP.DESCRIPTION_AR is NOT NULL  THEN  EXT.ORG_NAME_AR ELSE TO_DEP.DESCRIPTION_AR END AS TRANSFER_TO_DEPT_AR, "
					+ " ISNULL(TO_DEP.DESCRIPTION_AR, EXT.ORG_NAME_AR) AS TRANSFER_TO_DEPT_AR, "
					+ " CONCAT(FROM_USER.FIRSTNAME_AR,' ', FROM_USER.LASTNAME_AR) AS TRANSFER_FROM_AR,"
					+ " CONCAT(TO_USER.FIRSTNAME_AR ,' ', TO_USER.LASTNAME_AR) AS TRANSFER_TO_AR,"
					+ " CONCAT(Registered_By.FIRSTNAME_AR ,' ', Registered_By.LASTNAME_AR) AS Registered_By,"
				//	+ " CASE WHEN r1e.DESCRIPTION_AR is NOT NULL  THEN  extOrg2.org_name_ar ELSE r1e.DESCRIPTION_AR END source," 
				    + " ISNULL(r1e.DESCRIPTION_AR, extOrg2.org_name_ar) AS source, "
				//    + " CASE WHEN r1we.DESCRIPTION_AR is NOT NULL  THEN  extOrg1.org_name_ar ELSE r1we.DESCRIPTION_AR END  target,"
			        + " ISNULL(r1we.DESCRIPTION_AR, extOrg1.org_name_ar) AS target, "
					+ " r2.DESCRIPTION_AR AGENCY_DESCRIPTION,  Br.Branch_Name Branch_Name, "
					+ " F.EXTERNAL_REF_DATE_HIJRI , F.EXTERNAL_REFERENCE   ,"   
					+ " F.Type            ,F.privacy "
					+ " FROM TAKAMOL_CTS.dbo.Csfolder F " 
					+ " left  JOIN TAKAMOL_CTS.dbo.CTS_EXT_ORGANIZATION extOrg1 "
					+ " ON  (extOrg1.dkey = F.target  and F.Type ='Outgoing' ) "  
					+ " left JOIN TAKAMOL_PORTAL.dbo.csrole r1e on    (r1e.dkey = F.SOURCE    and F.Type <> 'Incoming' )"   
					+ " left JOIN TAKAMOL_CTS.dbo.CTS_EXT_ORGANIZATION extOrg2 ON (extOrg2.dkey = F.source  and F.Type ='Incoming' ) " 
					+ " left  JOIN TAKAMOL_PORTAL.dbo.csrole r1we on    (r1we.dkey = F.target    and F.Type   <> 'Outgoing') "
					+ " join TAKAMOL_CTS.dbo.Cts_Transfer  t  on T.Folder_Id =f.dkey "  
					+ " JOIN TAKAMOL_PORTAL.dbo.CSROLE FROM_DEP      ON t.TRANSFER_FROM_DEPT_ID = FROM_DEP.dkey"   
					+ " left JOIN TAKAMOL_PORTAL.dbo.CSUSER FROM_USER   ON t.TRANSFER_FROM_ID = FROM_USER.dkey"  
					+ " LEFT JOIN TAKAMOL_PORTAL.dbo.CSUSER TO_USER ON t.TRANSFER_TO_ID = TO_USER.dkey " 
					+ " LEFT JOIN TAKAMOL_PORTAL.dbo.CSUSER Registered_By ON F.REGISTERED_BY = Registered_By.USERCODE "  
					+ " LEFT JOIN TAKAMOL_CTS.dbo.CTS_EXT_ORGANIZATION EXT  ON T.TRANSFER_TO_DEPT_ID = EXT.DKEY and t.TRANSFER_TO_DEPT is not null  and t.isExternal = 1" 
					+ " LEFT JOIN TAKAMOL_PORTAL.dbo.CSROLE TO_DEP   ON t.TRANSFER_TO_DEPT_ID = TO_DEP.dkey and t.isexternal =0 "
					+ " left join TAKAMOL_PORTAL.dbo.csrole r1 on  ((r1.dkey = F.SOURCE  and F.Type ='Outgoing') or (r1.dkey = F.target  and F.Type  in ('Incoming','Internal') ) )"  
					+ " left join TAKAMOL_CTS.dbo.Cts_Lookup_Branch br on  ((R1.Branch_Id = Br.Branch_Id  and F.Type ='Outgoing') or (r1.Branch_Id = Br.Branch_Id   and F.Type  in ('Incoming','Internal') ) )" 
					+ " left join TAKAMOL_PORTAL.dbo.csrole r2 on   ( (r2.name = r1.agency_code and F.Type ='Outgoing' ) or (r2.name = r1.agency_code and F.Type in ('Incoming','Internal') )) " 
					+ " WHERE   t.HIJRI_YEAR >= ?" + " and  (F.Reference_Number = ? " + "      )"    
					+ " and   t.dkey  = (    SELECT MAX(dkey)    FROM TAKAMOL_CTS.dbo.Cts_Transfer   maxtest "
					+ " WHERE maxtest.Folder_Id = f.dkey   and TRANSFER_TYPE ='TO' "
					+ " and  maxtest.HIJRI_YEAR >= ? )   " + " ORDER BY CAST(CONVERT(DATETIME, f.CREATION_DATE,103) AS date)";
			

			preparedStatement = dbDocument.getConnection().prepareStatement(sql);

			preparedStatement.setString(1, year);
			preparedStatement.setString(2, referenceNumber);
			preparedStatement.setString(3, year);

			resultsetDocument = preparedStatement.executeQuery();
			if (resultsetDocument.next()) {
				do {

					document.setFolder_Id(resultsetDocument.getString("DKEY"));
					document.setReference_Number(resultsetDocument.getString("REFERENCE_NUMBER"));
					document.setType(resultsetDocument.getString("TYPE"));
//				document.setType_ar(resultsetDocument.getString("TYPE_NAME_AR"));
					document.setSubject(resultsetDocument.getString("SUBJECT"));
					document.setCreation_Date(resultsetDocument.getString("CREATION_DATE"));
					document.setCreation_Date_Hijri(resultsetDocument.getString("creation_Date_Hijri"));
					document.seteXTERNAL_REFERENCE(resultsetDocument.getString("EXTERNAL_REFERENCE"));
					document.seteXTERNAL_REF_DATE_HIJRI(resultsetDocument.getString("EXTERNAL_REF_DATE_HIJRI"));
					document.setSource(resultsetDocument.getString("SOURCE"));
//				document.setAgency(resultsetDocument.getString("AGENCY_DESCRIPTION"));
					document.setBranchname(resultsetDocument.getString("BRANCH_NAME"));
					document.setTarget(resultsetDocument.getString("TARGET"));
					document.setPriority(resultsetDocument.getString("PRIORITY"));
					document.setNote(resultsetDocument.getString("NOTE"));
					document.setTransfer_from_dept_AR(resultsetDocument.getString("TRANSFER_FROM_DEPT_AR"));
					document.setTransfer_To_dept_AR(resultsetDocument.getString("TRANSFER_TO_DEPT_AR"));
					document.setTransfer_from_AR(resultsetDocument.getString("TRANSFER_FROM_AR"));
					document.setTransfer_To__AR(resultsetDocument.getString("TRANSFER_TO_AR"));
					document.setRegistered_By(resultsetDocument.getString("REGISTERED_BY"));
					document.setPrivacy(resultsetDocument.getString("PRIVACY"));
					List<es.cls.ctsc.objects.Attachment> listAttachment = new es.cls.ctsc.objects.Attachment()
							.getExistAttachementByFolderIdOnly(resultsetDocument.getString("DKEY"));
					document.setAttachmentsCount(listAttachment.size() + "");
					documents.add(document);
					map.put("Documents", documents);

				} while (resultsetDocument.next());
			} else {
				theVO.setErrorCode("1404");
				theVO.setSuccess(false);
				theVO.setErrorDescription("No data found");
				return Response.status(400).entity(theVO).build();
			}
			documentDetails.setScucess(true);
			documentDetails.setMessage("" + documents.size());
			documentDetails.setDocuments(documents);
			theVO.setMetaData(map);

		} catch (Exception e) {
			e.printStackTrace();
			documentDetails.setScucess(false);
			documentDetails.setMessage(e.getMessage());
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);

			DBUtil.closeRS(resultsetDocument);
			DBUtil.close(dbDocument);
		}
		String json = gson.toJson(documentDetails);

		CTSServiceUtil.insertToWSLogs("getDocumentReviewCardDetails", usercodefrotoken, "SUCCESS", "");

		return Response.status(200).entity(theVO).build();
	}

	@POST
	@Path("getUserCodeByEmpNo")
	public Object getUserCodeByEmpNo(IncomingCorrespondence IncomingCorrespondence, @HeaderParam("Token") String Token)
			throws Exception {
		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		ResponseVO theVO = new ResponseVO();
		HashMap<String, Object> map = new HashMap<String, Object>();
//			mainObj.put("response", response);
		response.put("isSuccess", "true");
		JSONObject user = null;
		JSONArray Mettadata = new JSONArray();
		String usercode = "";
		String EmpNo = IncomingCorrespondence.getEmpNo();
		if (StringUtil.isBlank(EmpNo)) {
			theVO.setErrorCode("037");
			theVO.setErrorDescription("Missing fields: " + "[empNo]");
			theVO.setSuccess(false);
			return Response.status(400).entity(theVO).build();
		}
		PreparedStatement preparedStatement = null;
		ResultSet res = null;
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				theVO.setErrorCode("401");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}
			db = new DBUtil("dPortal");
			String sql = " SELECT USERCODE FROM CSUSER U WHERE lower(U.NATIONAL_ID) = ? ";
			preparedStatement = db.getConnection().prepareStatement(sql);
			preparedStatement.setString(1, EmpNo.toLowerCase());
			res = preparedStatement.executeQuery();
			if (res.next()) {
				map.put("USERCODE", res.getString("USERCODE"));
				user = new JSONObject();
				user.put("USERCODE", res.getString("USERCODE"));
				Mettadata.put(user);
			} else {
				theVO.setSuccess(false);
				theVO.setErrorCode("404");
				theVO.setErrorDescription("User Not Found");
				return Response.status(400).entity(theVO).build();
			}
			theVO.setMetaData(map);
			theVO.setSuccess(true);
			mainObj.put("Metadata", Mettadata);
		} catch (Exception e) {
			e.printStackTrace();
			theVO.setSuccess(false);
			theVO.setErrorCode("500");
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		CTSServiceUtil.insertToWSLogs("getUserCodeByEmpNo", usercode, "SUCCESS", "");
		return Response.status(200).entity(theVO).build();
	}

	@GET
	@Path("getDocumentReferenceNumber")
	public String getDocumentReferenceNumber(@HeaderParam("Token") String Token,
			@QueryParam("FolderId") String folderId) throws Exception {
		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		JSONObject retJ = null;
		JSONArray Mettadata = new JSONArray();
		String usercode = "";
		PreparedStatement preparedStatement = null;
		ResultSet res = null;
		try {

			if (StringUtils.isBlank(folderId)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Invalid Folder id");
				response.put("ErrorCode", "001");
			}
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
				return response.toString();

			db = new DBUtil("CTS");
			String sql = "      Select F.dkey, f.reference_number, F.STATUS, F.REMARK NOTES  From TAKAMOL_CTS..Csfolder F \r\n"
					+ "      Inner Join TAKAMOL_CTS..Cts_Transfer  T On T.Folder_Id = F.Dkey \r\n"
					+ "      and t.transfer_from_branch_id =  ?     where f.dkey =  ? ";
			// ResultSet res = db.execQuery(sql);

			preparedStatement = db.getConnection().prepareStatement(sql);
			preparedStatement.setInt(1, CTSServiceUtil.getbranchUser(usercode));
			preparedStatement.setString(2, folderId);

			res = preparedStatement.executeQuery();

			if (res.next()) {

				retJ = new JSONObject();
				retJ.put("folder_id", res.getString("DKEY"));
				retJ.put("reference_number",
						StringUtils.isNotBlank(res.getString("reference_number")) ? res.getString("reference_number")
								: "-");
				retJ.put("status", StringUtils.isNotBlank(res.getString("STATUS")) ? res.getString("STATUS") : "-");
				retJ.put("notes", StringUtils.isNotBlank(res.getString("NOTES")) ? res.getString("NOTES") : "-");

				Mettadata.put(retJ);

			} else {
				response.put("isSuccess", "true");
				response.put("errorDescription", "Document Not Found");
			}
			mainObj.put("Metadata", Mettadata);
		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
			response.put("ErrorCode", "500");

		} finally {
			DBUtil.closePrepareStatement(preparedStatement);

			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getDocumentReferenceNumber", usercode, "SUCCESS", "");

		return mainObj.toString();
	}

	@POST
	@Path("getDocumentDetails")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")

	public String GetDocumentDetails(String docReqJsonRequest, @HeaderParam("Token") String Token)
			throws IOException, JSONException {
		DBUtil db = null;
		ResultSet resultsetDocument = null;
		ResultSet resultsetTransfer = null;

		PreparedStatement preparedStatement = null;
		PreparedStatement transferPreparedStatement = null;
		String usercode = "";

		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();

		try {
			DocumentDetailsPortalRequest docReq = new DocumentDetailsPortalRequest();
			Gson gson1 = new GsonBuilder().serializeNulls().create();

			docReq = gson1.fromJson(docReqJsonRequest, DocumentDetailsPortalRequest.class);

			mainObj.put("response", response);
			response.put("isSuccess", "true");

			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				return response.toString();
			}

			if (StringUtils.isBlank(docReq.getReferenceNumber()) && StringUtils.isBlank(docReq.getExternal_ref())) {
				org.json.JSONObject jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("referenceNumber or external_ref must be filled",
						CurrentESSession.getPreferedUserLanguage()));

				jsonRet12.put("ErrorCode", "001");

				mainObj.put("Metadata", jsonRet12);
				response.put("isSuccess", "false");
				return mainObj.toString();
			} else {

				if (StringUtils.isBlank(docReq.getType())
						|| !CTSServiceUtil.validateCorrespondenceType(docReq.getType())) {
					org.json.JSONObject jsonRet12 = new JSONObject();
					jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid Correspondence Type",
							CurrentESSession.getPreferedUserLanguage()));

					jsonRet12.put("ErrorCode", "002");

					mainObj.put("Metadata", jsonRet12);
					response.put("isSuccess", "false");
					return mainObj.toString();
				}

				if (StringUtils.isBlank(docReq.getYear()) || !CTSServiceUtil.validateYear(docReq.getYear())) {
					org.json.JSONObject jsonRet12 = new JSONObject();
					jsonRet12.put("Status",
							clsStaticData.transKeyWord("Invalid Year", CurrentESSession.getPreferedUserLanguage()));

					jsonRet12.put("ErrorCode", "003");

					mainObj.put("Metadata", jsonRet12);
					response.put("isSuccess", "false");
					return mainObj.toString();
				}

				if (StringUtils.isNotBlank(docReq.getExternal_ref())) {

					if (StringUtils.isNotBlank(docReq.getPhoneNumber())
							&& !CTSServiceUtil.validatePhoneNumber(docReq.getPhoneNumber())) {
						org.json.JSONObject jsonRet12 = new JSONObject();
						jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid Phone Number",
								CurrentESSession.getPreferedUserLanguage()));

						jsonRet12.put("ErrorCode", "004");

						mainObj.put("Metadata", jsonRet12);
						response.put("isSuccess", "false");
						return mainObj.toString();
					}

					if (StringUtils.isBlank(docReq.getSource()) && StringUtils.isBlank(docReq.getPhoneNumber())) {
						org.json.JSONObject jsonRet12 = new JSONObject();
						jsonRet12.put("Status", clsStaticData.transKeyWord("source or phoneNumber must be filled",
								CurrentESSession.getPreferedUserLanguage()));

						jsonRet12.put("ErrorCode", "005");

						mainObj.put("Metadata", jsonRet12);
						response.put("isSuccess", "false");
						return mainObj.toString();
					}
				}

				if (StringUtils.isNotBlank(docReq.getReferenceNumber())
						&& !CTSServiceUtil.validateReferenceNumber(docReq.getReferenceNumber())) {
					org.json.JSONObject jsonRet12 = new JSONObject();
					jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid Reference Number",
							CurrentESSession.getPreferedUserLanguage()));

					jsonRet12.put("ErrorCode", "006");

					mainObj.put("Metadata", jsonRet12);
					response.put("isSuccess", "false");
					return mainObj.toString();
				}

			}

			CTSCService ctscService = null;
			String fullRefNumber = docReq.getYear() + "/" + docReq.getReferenceNumber();

			String typeStr = docReq.getType().equals("1") ? "Incoming"
					: docReq.getType().equals("2") ? "Internal" : "Outgoing";

			int branch = CTSServiceUtil.getbranchUser(usercode);

			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			db = new DBUtil("CTS");
			/*
			 * String sql = "SELECT p.privacy_name_ar AS privacy, " +
			 * "  tp.priority_name_ar    AS priority, " +
			 * "  CASE f.STATUS WHEN 'Created' THEN '" +
			 * clsStaticData.transKeyWord("CreatedStatusAR", "AR") + "'  ELSE '" +
			 * clsStaticData.transKeyWord("ClosedStatusAr", "AR") +
			 * "' END    as status  ,  " +
			 * "  decode(f.TYPE,'Internal',(select E.DESCRIPTION_AR  from " + schema +
			 * ".CSROLE E where E.DKEY = f.source), " +
			 * "(select cts_ext_organization.ORG_NAME_AR  from cts_ext_organization where f.source = cts_ext_organization.dkey)) as source, "
			 * + "  f.CREATION_DATE_HIJRI, " + "  f.external_ref_date, " + "  f.label, " +
			 * "  f.external_reference, " + "  f.reference_number, " +
			 * "  f2.reference_number as outgoing_number, " +
			 * "  nvl(ext.org_name_ar , (select  GET_DOCUMENT_FINAL_DESTINATION(f.dkey) from dual)) as final_destination "
			 * + "FROM csfolder f " + "left JOIN cts_privacy p " + "ON p.dkey = f.privacy "
			 * + "left JOIN CTS_TRANSFER_PRIORITY tp " + "ON tp.dkey = f.priority " +
			 * "left join cts_folder_link fl on fl.linked_folder_id = f.dkey and fl.islinked = 1 "
			 * + "left join csfolder f2 on f2.dkey = fl.folder_id and f2.type = 'Outgoing' "
			 * + "  AND F2.DKEY IN (SELECT folder_id\r\n" +
			 * "                               FROM TAKAMOL_CTS..CTS_TRANSFER t\r\n" +
			 * "                              WHERE t.folder_id = f2.dkey AND isexternal = 1) "
			 * + "left join cts_ext_organization ext on f2.target = ext.dkey " +
			 * "where ((f.EXTERNAL_REFERENCE = ? and ( f.Phone_Number =? or f.SOURCE =?  ) )  or (  f.Reference_Number =? or f.Reference_Number =?   )  and f.type = ? ) and f.year = ? and f.privacy = 1 "
			 * + " and f.dkey in (SELECT folder_id " + " FROM TAKAMOL_CTS..CTS_TRANSFER t " +
			 * " WHERE t.folder_id = f.dkey and t.TRANSFER_FROM_BRANCH_ID = ? or t.TRANSFER_TO_BRANCH_ID =?)"
			 * ;
			 */

			String sql = "select unique(F.Folder_Id),f.SOURCE,f.REFERENCE_NUMBER,f.TYPE_NAME_AR, "
					+ "  CASE f.STATUS WHEN 'Created' THEN '" + clsStaticData.transKeyWord("CreatedStatusAR", "AR")
					+ "'  ELSE '" + clsStaticData.transKeyWord("ClosedStatusAr", "AR") + "' END    as status  ,  "
					+ "f.LABEL,f.NOTE,f.CREATION_DATE,f.creation_Date_Hijri,f.privacy, "
					+ "f.priority,f.attachment_Description,f.creation_Date_Hijri, "
					+ "f.NATIONAL_ID,f.PHONE_NUMBER,f.EXTERNAL_REFERENCE,f.EXTERNAL_REF_DATE, "
					+ "f.EXTERNAL_REF_DATE_HIJRI,  " + "f2.reference_number as outgoing_number, "
					+ "nvl(ext.org_name_ar , (select  GET_DOCUMENT_FINAL_DESTINATION(f.folder_id) from dual)) as final_destination "
					+ "from  CTS_FOLDER_TRANSFER_INBOX f    "
					+ "left join cts_folder_link fl on fl.linked_folder_id = f.folder_id and fl.islinked = 1 "
					+ "left join csfolder f2 on f2.dkey = fl.folder_id and f2.type = 'Outgoing' "
					+ "  AND F2.DKEY IN (SELECT folder_id "
					+ "                               FROM TAKAMOL_CTS..CTS_TRANSFER t "
					+ "                              WHERE t.folder_id = f2.dkey AND isexternal = 1) "
					+ "left join cts_ext_organization ext on f2.target = ext.dkey "
					+ " where (TRANSFER_FROM_BRANCH_ID = ? or TRANSFER_TO_BRANCH_ID =?) "
					+ "  and  ((f.EXTERNAL_REFERENCE = ? and ( f.Phone_Number =? or f.SOURCE =?  ) )  or (  f.Reference_Number =? or f.Reference_Number =?   )  and f.type = ? ) and HIJRI_YEAR =?";

			preparedStatement = db.getConnection().prepareStatement(sql);

			preparedStatement.setInt(1, branch);
			preparedStatement.setInt(2, branch);
			preparedStatement.setString(3, docReq.getExternal_ref());
			preparedStatement.setString(4, docReq.getPhoneNumber());
			preparedStatement.setString(5, docReq.getSource());
			preparedStatement.setString(6, fullRefNumber);
			preparedStatement.setString(7, docReq.getReferenceNumber());
			preparedStatement.setString(8, typeStr);
			preparedStatement.setString(9, docReq.getYear());

			resultsetDocument = preparedStatement.executeQuery();

			DocumentDetails documentDetails = new DocumentDetails();
			List<DocumentDetails.Document> documents = new ArrayList<DocumentDetails.Document>();

			while (resultsetDocument.next()) {

//				
//	        	es.cls.core.webservice.DocumentDetails.Document document  =   documentDetails.new Document(); 
//	        	document.setFolder_Id(resultsetDocument.getString("FOLDER_ID"));
//	        	document.setReference_Number(resultsetDocument.getString("REFERENCE_NUMBER"));
//	        	document.setType(resultsetDocument.getString("TYPE_NAME_AR"));
//	        	document.setSubject(resultsetDocument.getString("LABEL"));
//	        	document.setNote(resultsetDocument.getString("NOTE"));
//	        	document.setCreation_Date(resultsetDocument.getString("CREATION_DATE"));
//	        	document.setCreation_Date_Hijri(resultsetDocument.getString("creation_Date_Hijri"));
//	        	document.setPrivacy(resultsetDocument.getString("privacy"));
//	        	document.setPriority(resultsetDocument.getString("priority"));
//	        	document.setAttachment_Description(resultsetDocument.getString("attachment_Description"));
//	        	document.setNational_Id(resultsetDocument.getString("NATIONAL_ID"));
//	        	document.setPhone_Number(resultsetDocument.getString("PHONE_NUMBER"));
//	        	document.seteXTERNAL_REFERENCE(resultsetDocument.getString("EXTERNAL_REFERENCE"));
//	        	document.seteXTERNAL_REF_DATE(resultsetDocument.getString("EXTERNAL_REF_DATE"));
//	        	document.seteXTERNAL_REF_DATE_HIJRI(resultsetDocument.getString("EXTERNAL_REF_DATE_HIJRI"));
//	        	document.setSource(resultsetDocument.getString("SOURCE"));   
//				document.setStatus(resultsetDocument.getString("status"));
//				document.setOutgoing_number(resultsetDocument.getString("outgoing_number"));
//				document.setFinal_destination(resultsetDocument.getString("final_destination"));
//				
//	         	List<es.cls.core.webservice.DocumentDetails.Transfer> transfers =  new  ArrayList<DocumentDetails.Transfer>();
//
//	         	 
// 	     		
//	     		String transferSql = "select * from TAKAMOL_CTS..CTS_FOLDER_TRANSFER_INBOX f "
//	     				+ "where FOLDER_ID =? and HIJRI_YEAR =?   "
//	     				+ "and  (TRANSFER_FROM_BRANCH_ID = ? or TRANSFER_TO_BRANCH_ID =?) " ;
//	     		
//	     		transferPreparedStatement = db.getConnection().prepareStatement(transferSql);
//
//	     		transferPreparedStatement.setString(1, document.getFolder_Id());
//	     		transferPreparedStatement.setString(2, docReq.getYear());
//	     		transferPreparedStatement.setInt(3, branch);
//	     		transferPreparedStatement.setInt(4, branch);
//	     	 
//	     		resultsetTransfer = transferPreparedStatement.executeQuery();
//
// 			        while (resultsetTransfer.next()) 
//		        {		        
//		        
//		        	es.cls.core.webservice.DocumentDetails.Transfer transfer  =   documentDetails.new Transfer(); 
//		        	TransferInsertVO theVO = new TransferInsertVO();
//		        	theVO.setTransferId(Integer.valueOf(resultsetTransfer.getString("TRANSFER_ID")));
//		        	theVO.setTRANSFER_TYPE(resultsetTransfer.getString("TRANSFER_TYPE_TEXT"));
//		        	theVO.setTRANSFER_FROM_DEPT(resultsetTransfer.getString("TRANSFER_FROM_DEPT_AR"));
//		        	theVO.setTRANSFER_TO_DEPT(resultsetTransfer.getString("TRANSFER_TO_DEPT_AR"));
//		        	theVO.setTRANSFER_SUBJECT(resultsetTransfer.getString("TRANSFER_SUBJECT"));
//		        	theVO.setTRANSFER_STATUS(resultsetTransfer.getString("TRANSFER_STATUS"));
//		        	theVO.setACCEPTED(Integer.valueOf(resultsetTransfer.getString("ACCEPTED")));
//		        	theVO.setPARENT_TRANSFER(resultsetTransfer.getString("PARENT_TRANSFER"));
//		        	theVO.setTRANSFER_FROM(resultsetTransfer.getString("TRANSFER_FROM_AR"));
//		        	theVO.setTRANSFER_TO(resultsetTransfer.getString("TRANSFER_TO_AR"));
//		        	theVO.setTRANSFER_DATE(resultsetTransfer.getString("EXTERNAL_REF_DATE"));
//		        	theVO.setTRANSFER_HIJRI_DATE(resultsetTransfer.getString("TRANSFER_HIJRI_DATE")); 
//		        	theVO.setEXTERNAL_REFERENCE(resultsetTransfer.getString("T_EXTERNAL_REFERENCE"));
//		        	transfers.add(transfer);
//		         }
// 			        
// 			       document.setTransfers(transfers);
// 			       documents.add(document);
// 					DBUtil.closePrepareStatement(transferPreparedStatement);

			}

			documentDetails.setScucess(true);
			documentDetails.setMessage("" + documents.size());
			documentDetails.setDocuments(documents);

			Gson gson = new GsonBuilder().serializeNulls().create();

			String json = gson.toJson(documentDetails);
			mainObj.put("Metadata", json);
		} catch (com.google.gson.JsonSyntaxException e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Invalid Json Format");
			response.put("ErrorCode", "100");
			return response.toString();
		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
			response.put("ErrorCode", "500");
			return response.toString();
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);

			DBUtil.closeRS(resultsetDocument);
			DBUtil.closeRS(resultsetTransfer);

			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getDocumentDetails", usercode, "getDocumentDetails", "");

		return mainObj.toString();
	}

	@POST
	@Path("getDocumentAttachmentById")
	public String getDocumentAttachmentById(@QueryParam("ReferenceNumber") String ReferenceNumber,
			@QueryParam("AttachmentId") String attachmentId, @HeaderParam("Token") String Token) throws Exception {
		DBUtil db = null;
		JSONArray Attachmnet = new JSONArray();
		JSONObject att = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		ResultSet res = null;
		PreparedStatement preparedStatement = null;
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
				return response.toString();

			if (StringUtils.isNotBlank(ReferenceNumber) && !CTSServiceUtil.validateReferenceNumber(ReferenceNumber)) {
				org.json.JSONObject jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid Reference Number",
						CurrentESSession.getPreferedUserLanguage()));

				jsonRet12.put("ErrorCode", "006");

				mainObj.put("Metadata", jsonRet12);
				response.put("isSuccess", "false");
				return mainObj.toString();
			}

			ArrayList<String> allowedLinkedAmanatUsers = new ArrayList<String>();
			allowedLinkedAmanatUsers.add("amjeddah");
			allowedLinkedAmanatUsers.add("amalriyadh");
			allowedLinkedAmanatUsers.add("amaseer");
			allowedLinkedAmanatUsers.add("amalhasa");
			allowedLinkedAmanatUsers.add("amdammam");
			allowedLinkedAmanatUsers.add("ammaka");

			String roleIdsS = "";
			if (!allowedLinkedAmanatUsers.contains(usercode)) {
				Vector<RoleAPI> userRoles = new UserAPI(usercode).getRoles();
				ArrayList<String> roleIds = new ArrayList<String>();

				for (RoleAPI roleAPI : userRoles) {
					roleIds.add("'" + roleAPI.getRole().getRoleID() + "'");
				}

				roleIdsS = roleIds.toString().replace("[", "").replace("]", "");
			} else {
				switch (usercode) {
				case "amjeddah":
					roleIdsS = "7497";
					break;

				case "amalriyadh":
					roleIdsS = "7424";
					break;

				case "amaseer":
					roleIdsS = "7980";
					break;

				case "amalhasa":
					roleIdsS = "8020";
					break;

				case "amdammam":
					roleIdsS = "7730";
					break;

				case "ammaka":
					roleIdsS = "7568";
					break;

				default:
					break;
				}
			}

			db = new DBUtil("CTS");

			String folderSQL = "  SELECT  t.folder_id folder_id, T.PRIVACY   PRIVACY, T.TRANSFER_FROM_DEPT_ID   \r\n"
					+ "                             FROM TAKAMOL_CTS..CTS_FOLDER_TRANSFER_INBOX t \r\n"
					+ "                      inner join TAKAMOL_CTS..CTS_ATTACHMENT att on ATT.FOLDER_ID = T.FOLDER_ID and ATT.DKEY = ? \r\n"
					+ "                      WHERE T.REFERENCE_NUMBER =  ?"
					+ "                      and (T.TRANSFER_TO_DEPT_ID in (?) or T.TRANSFER_FROM_DEPT_ID in (?)) order by t.transfer_id desc";

			preparedStatement = db.getConnection().prepareStatement(folderSQL);
			preparedStatement.setString(1, attachmentId);
			preparedStatement.setString(2, ReferenceNumber);
			preparedStatement.setString(3, roleIdsS);
			preparedStatement.setString(4, roleIdsS);

			res = preparedStatement.executeQuery();

			// res = db.execQuery(folderSQL);
			if (res.next()) {
				if (StringUtils.isNotBlank(res.getString("folder_id"))) {

					if (res.getInt("PRIVACY") > 1 && !allowedLinkedAmanatUsers.contains(usercode)) {
						org.json.JSONObject jsonRet12 = new JSONObject();
						jsonRet12.put("Status", clsStaticData.transKeyWord("cannot_get_attachment_of_secrit_corr",
								CurrentESSession.getPreferedUserLanguage()));

						jsonRet12.put("ErrorCode", "021");

						mainObj.put("Metadata", jsonRet12);
						response.put("isSuccess", "false");
						return mainObj.toString();
					}

					ESDocRecord docRec = new ESDocRecord("CTS", "CTS_ATTACHMENT", attachmentId);

					ESDoc[] docs = ESDoc.fromRecord(docRec);

					for (ESDoc esdoc : docs) {
						att = new JSONObject();
						att.put("FileName", esdoc.getDocName());
						att.put("AttachmentId", attachmentId);

						File f = null;

						f = esdoc.getFile();

						try {

							UserAPI u = new UserAPI(usercode);
							String ctsUserId = u.getUser().getUserID() + "";

							String ctsDepartmentId = res.getString("TRANSFER_FROM_DEPT_ID");
							AnnotationsServlet s = new AnnotationsServlet();

//								f = s.PrintPDFwithAnnotationsWS(usercode,
//										Integer.parseInt(esdoc.getLatestRevision().getId()),
//										Integer.parseInt(res.getString("folder_id")), Integer.parseInt(attachmentId),
//										"ar", ctsDepartmentId, ctsUserId);

						} catch (Exception e) {
							e.printStackTrace();
						}

						att.put("Content", CTSServiceUtil.encodeFileToBase64Binary(f.getAbsolutePath()));
						Attachmnet.put(att);
					}

				} else {

					org.json.JSONObject jsonRet12 = new JSONObject();
					jsonRet12.put("Status", clsStaticData.transKeyWord("Document_Not_Found_For_Selected_User",
							CurrentESSession.getPreferedUserLanguage()));

					jsonRet12.put("ErrorCode", "013");

					mainObj.put("Metadata", jsonRet12);
					response.put("isSuccess", "false");
					return mainObj.toString();

				}
			} else {
				org.json.JSONObject jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("Document_Not_Found_For_Selected_User",
						CurrentESSession.getPreferedUserLanguage()));

				jsonRet12.put("ErrorCode", "013");

				mainObj.put("Metadata", jsonRet12);
				response.put("isSuccess", "false");
				return mainObj.toString();
			}

			mainObj.put("Metadata", Attachmnet);

		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
			response.put("ErrorCode", "500");
			CTSServiceUtil.insertToWSLogs("getDocumentAttachmentById", usercode, "FAILED", e.getMessage());

		} finally {
			DBUtil.closePrepareStatement(preparedStatement);

			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getDocumentAttachmentById", usercode, "SUCCESS", "");

		return mainObj.toString();
	}

	@POST
	@Path("Authenticate")
	public Object Authenticate(@HeaderParam("Authorization") String Authorization, @Context HttpServletRequest request)
			throws JSONException {
		String sUserCode = "";
		String sPassWord = "";
		String tokenId = "";
		ResponseVO theVO = new ResponseVO();
		HashMap<String, Object> map = new HashMap<String, Object>();
		JSONObject mainObj = new JSONObject();
		theVO.setSuccess(false);
		try {
			String decodedText = Authorization.substring(5);
			byte[] decodedBytes = Base64.getMimeDecoder().decode(decodedText);
			String credentials = new String(decodedBytes);
			int p = credentials.indexOf(":");
			if (p > -1) {
				sUserCode = credentials.substring(0, p);
				sPassWord = credentials.substring(p + 1);
				CheckUserConnect.Authenticate(sUserCode, sPassWord);
				ESToken token = new ESToken(sUserCode, -1, 20, true, null);
				tokenId = token.toString();
//			mainObj.put("Token", tokenId);
				map.put("Token", tokenId);
				theVO.setMetaData(map);
				theVO.setSuccess(true);
			} else {
				throw new RuntimeException("Error in decoding");
			}
		} catch (Exception e) {
			e.printStackTrace();
			theVO.setSuccess(false);
			theVO.setErrorDescription("User name or password is incorrect");
			return Response.status(401).entity(theVO).build();
		}
		CTSServiceUtil.insertToWSLogs("Authenticate", sUserCode, "SUCCESS", "");
		return Response.status(200).entity(theVO).build();
	}

	@POST
	@Path("createInternalDraft")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public Object createInternalDraft(IncomingCorrespondence incomingCorrespondence, @HeaderParam("Token") String Token,
			@Context HttpServletRequest request) throws Exception {

		
		System.out.println("---------------- Token"+Token);
		request.setCharacterEncoding("UTF-8");
		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject jsonRet = new JSONObject();
		JSONObject jsonRet12 = new JSONObject();
		JSONObject response = new JSONObject();
		ResponseVO theVO = new ResponseVO();
//		boolean skipValid = false;
		String usercode = "";
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		theVO.setSuccess(true);
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equalsIgnoreCase(response.getString("isSuccess"))) {
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}
//			if ("acc".equals(usercode)) {
//				skipValid = true;
//			}
			ArrayList<String> missingList = checkCreateOutgoingCorrespondence(incomingCorrespondence);
			if (!missingList.isEmpty()) {
				theVO.setErrorCode("037");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Missing fields: " + missingList,
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();

			}
			if (!checkPrivacy(incomingCorrespondence.getPrivacy())) {

				theVO.setErrorCode("0371");
				theVO.setErrorDescription("Wrong privacy");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}

			if (!checkPriority(incomingCorrespondence.getPriority())) {

				theVO.setErrorCode("0372");
				theVO.setErrorDescription("Wrong priority");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}
			ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
					request.getSession());
			CurrentESSession.set(ess);
			CurrentESSession.loadUserInfo(usercode);
			CurrentCTSPreferences.validate();
			String count = "0";
			String linkReferenceNumber = incomingCorrespondence.getLinkedReferenceNumber();
			if (StringUtils.isBlank(incomingCorrespondence.getActionByUser())) {
				incomingCorrespondence.setActionByUser(usercode);
			}
			int loginUser = (int) new UserAPI(usercode).getUser().getUserID();
			if (!CTSServiceUtil.validateUserDepartment(incomingCorrespondence.getSendingEntity(), loginUser)
					) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("loginUser_Must_Be_In_Sending_Department",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "017");
				theVO.setSuccess(false);
				theVO.setErrorCode("017");
				theVO.setErrorDescription(clsStaticData.transKeyWord("loginUser_Must_Be_In_Sending_Department",
						CurrentESSession.getPreferedUserLanguage()));
				CTSServiceUtil.insertToWSLogs("createInternalDraft", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			int actionUser = (int) new UserAPI(incomingCorrespondence.getActionByUser()).getUser().getUserID();
			if (!CTSServiceUtil.validateUserDepartment(incomingCorrespondence.getSendingEntity(), actionUser)
					) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("action_by_User_Must_Be_In_Sending_Department",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "016");
				theVO.setSuccess(false);
				theVO.setErrorCode("016");
				theVO.setErrorDescription(clsStaticData.transKeyWord("action_by_User_Must_Be_In_Sending_Department",
						CurrentESSession.getPreferedUserLanguage()));
				CTSServiceUtil.insertToWSLogs("createInternalDraft", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			if (!CTSServiceUtil.validateInternalEntity(incomingCorrespondence.getSendingEntity()) ) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid_Sending_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "001");
				theVO.setSuccess(false);
				theVO.setErrorCode("001");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Sending_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				CTSServiceUtil.insertToWSLogs("createInternalDraft", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			if ((StringUtils.isBlank(incomingCorrespondence.getIsDraft())
					|| incomingCorrespondence.getIsDraft().toLowerCase().equals("false"))
					&& !CTSServiceUtil.validateInternalEntity(incomingCorrespondence.getReceivingEntity())) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid_Receiving_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "002");
				theVO.setSuccess(false);
				theVO.setErrorCode("002");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Receiving_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				CTSServiceUtil.insertToWSLogs("createInternalDraft", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			if (StringUtils.isBlank(incomingCorrespondence.getSubject())) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid_Empty_Subject",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "008");
				theVO.setSuccess(false);
				theVO.setErrorCode("008");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Empty_Subject",
						CurrentESSession.getPreferedUserLanguage()));
				CTSServiceUtil.insertToWSLogs("createInternalDraft", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			if ((StringUtils.isBlank(incomingCorrespondence.getIsDraft())
					|| incomingCorrespondence.getIsDraft().toLowerCase().equals("false"))
					&& !CTSServiceUtil.validateInternalSendingRules(incomingCorrespondence.getSendingEntity(),
							incomingCorrespondence.getReceivingEntity())
					 ) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("NO_Privileges_To_Send_To_Receiving_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "009");
				theVO.setSuccess(false);
				theVO.setErrorCode("009");
				theVO.setErrorDescription(clsStaticData.transKeyWord("NO_Privileges_To_Send_To_Receiving_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				CTSServiceUtil.insertToWSLogs("createInternalDraft", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			jsonRet = CTSServiceUtil.createInternalDraft(incomingCorrespondence, usercode);
			CTSServiceUtil.insertToWSLogs("createInternalDraft", usercode, "SUCCESS", jsonRet.toString());
			Iterator<String> keys = jsonRet.keys();
			HashMap<String, Object> map = new HashMap<String, Object>();
			while (keys.hasNext()) {
				String key = keys.next();
				if (jsonRet.has(key)) {
					map.put(key, (Object) jsonRet.get(key)); // do something with jsonObject here
				}
			}
			theVO.setMetaData(map);
		} catch (Exception e) {
			e.printStackTrace();
			CTSServiceUtil.insertToWSLogs("createInternalDraft", usercode, "FAILED", e.getMessage());
			theVO.setErrorCode("500");
			theVO.setSuccess(false);
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");
			CTSServiceUtil.insertToWSLogs("attachOnDraft", usercode, "FAILED", e.getMessage());
			return Response.status(400).entity(theVO).build();
		} finally {
			DBUtil.close(db);
		}
		return Response.status(200).entity(theVO).build();
	}

	@POST
	@Path("createOutgoingDraft")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public Object createOutgoingDraft(IncomingCorrespondence incomingCorrespondence, @HeaderParam("Token") String Token,
			@Context HttpServletRequest request) throws Exception {
		request.setCharacterEncoding("UTF-8");
		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject jsonRet = new JSONObject();
		JSONObject jsonRet12 = new JSONObject();
		JSONObject response = new JSONObject();
		ResponseVO theVO = new ResponseVO();
		String usercode = "";
//		boolean skipValid = false;
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		theVO.setSuccess(true);
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equalsIgnoreCase(response.getString("isSuccess"))) {
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}
//			if ("acc".equals(usercode)) {
//				skipValid = true;
//			}

			ArrayList<String> missingList = checkCreateOutgoingCorrespondence(incomingCorrespondence);
			if (!missingList.isEmpty()) {
				theVO.setErrorCode("037");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Missing fields: " + missingList,
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();

			}
			if (!checkPrivacy(incomingCorrespondence.getPrivacy())) {

				theVO.setErrorCode("0371");
				theVO.setErrorDescription("Wrong privacy");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}

			if (!checkPriority(incomingCorrespondence.getPriority())) {

				theVO.setErrorCode("0372");
				theVO.setErrorDescription("Wrong priority");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}

			ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
					request.getSession());
			CurrentESSession.set(ess);
			CurrentESSession.loadUserInfo(usercode);
			CurrentCTSPreferences.validate();
			String count = "0";
			String linkReferenceNumber = incomingCorrespondence.getLinkedReferenceNumber();
			if (StringUtils.isBlank(incomingCorrespondence.getActionByUser())) {
				incomingCorrespondence.setActionByUser(usercode);
			}
			int loginUser = (int) new UserAPI(usercode).getUser().getUserID();
			if (!CTSServiceUtil.validateUserDepartment(incomingCorrespondence.getSendingEntity(), loginUser)
					 ) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("loginUser_Must_Be_In_Sending_Department",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "017");
				theVO.setErrorCode("017");
				theVO.setErrorDescription(clsStaticData.transKeyWord("loginUser_Must_Be_In_Sending_Department",
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				CTSServiceUtil.insertToWSLogs("createOutgoingDraft", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			int actionUser = (int) new UserAPI(incomingCorrespondence.getActionByUser()).getUser().getUserID();
			if (!CTSServiceUtil.validateUserDepartment(incomingCorrespondence.getSendingEntity(), actionUser)
					 ) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("action_by_User_Must_Be_In_Sending_Department",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "016");
				theVO.setErrorCode("016");
				theVO.setErrorDescription(clsStaticData.transKeyWord("action_by_User_Must_Be_In_Sending_Department",
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				CTSServiceUtil.insertToWSLogs("createOutgoingDraft", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			if (!CTSServiceUtil.validateInternalEntity(incomingCorrespondence.getSendingEntity()) 	) {

				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid_Sending_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "001");
				theVO.setErrorCode("001");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Sending_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				CTSServiceUtil.insertToWSLogs("createOutgoingDraft", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			if (!CTSServiceUtil.validateExternalEntity(incomingCorrespondence.getReceivingEntity()) 	) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid_Receiving_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "002");
				theVO.setErrorCode("002");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Receiving_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				CTSServiceUtil.insertToWSLogs("createOutgoingCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			if (StringUtils.isBlank(incomingCorrespondence.getSubject())) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid_Empty_Subject",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "008");
				theVO.setErrorCode("008");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Empty_Subject",
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				CTSServiceUtil.insertToWSLogs("createOutgoingDraft", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			jsonRet = CTSServiceUtil.createOutgoingDraft(incomingCorrespondence, usercode);
			mainObj.put("Metadata", jsonRet);
			CTSServiceUtil.insertToWSLogs("createOutgoingDraft", usercode, "SUCCESS", jsonRet.toString());
			Iterator<String> keys = jsonRet.keys();
			HashMap<String, Object> map = new HashMap<String, Object>();
			while (keys.hasNext()) {
				String key = keys.next();
				if (jsonRet.has(key)) {
					map.put(key, (Object) jsonRet.get(key)); // do something with jsonObject here
				}
			}
			theVO.setMetaData(map);
		} catch (Exception e) {
			e.printStackTrace();
			CTSServiceUtil.insertToWSLogs("createOutgoingDraft", usercode, "FAILED", e.getMessage());
			theVO.setErrorCode("500");
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");
			CTSServiceUtil.insertToWSLogs("attachOnDraft", usercode, "FAILED", e.getMessage());
			return Response.status(400).entity(theVO).build();
		} finally {
			DBUtil.close(db);
		}
		return Response.status(200).entity(theVO).build();
	}

	public ArrayList<String> checkCreateOutgoingCorrespondence(IncomingCorrespondence incomingCorrespondence) {
		ArrayList<String> missing = new ArrayList<String>();
		if (incomingCorrespondence.getPriority() == 0) {
			missing.add("Priority");
		}
		if (incomingCorrespondence.getPrivacy() == 0) {
			missing.add("Privacy");
		}
		if (StringUtils.isBlank(incomingCorrespondence.getActionByUser())) {
			missing.add("ActionByUser");
		}
		if (incomingCorrespondence.getSendingEntity() == 0) {
			missing.add("SendingEntity");
		}
		if (incomingCorrespondence.getReceivingEntity() == 0) {
			missing.add("ReceivingEntity");
		}
		if (StringUtils.isBlank(incomingCorrespondence.getSubject())) {
			missing.add("Subject");
		}
		if (StringUtils.isBlank(incomingCorrespondence.getBody())) {
			missing.add("Body");
		}

		return missing;
	}

	@POST
	@Path("createOutgoingCorrespondence")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public Object createOutgoingCorrespondence(IncomingCorrespondence outgoingCorrespondence,
			@HeaderParam("Token") String Token, @Context HttpServletRequest request) throws Exception {
		request.setCharacterEncoding("UTF-8");
		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject jsonRet = new JSONObject();
		JSONObject jsonRet12 = new JSONObject();
		JSONObject response = new JSONObject();
		ResultSet res = null;
		PreparedStatement preparedStatement = null;
		ResponseVO theVO = new ResponseVO();
		boolean isLinkedFolderAccepted = false;
//		boolean skipValid = false;
		String linkedTransferId = "";
		String linkedFolderId = "";
		String usercode = "";
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		theVO.setSuccess(true);

		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equalsIgnoreCase(response.getString("isSuccess"))) {
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}
//			if ("acc".equals(usercode)) {
//				skipValid = true;
//			}
			ArrayList<String> missingList = checkCreateOutgoingCorrespondence(outgoingCorrespondence);
			if (!missingList.isEmpty()) {
				theVO.setErrorCode("037");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Missing fields: " + missingList,
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();

			}

			if (!checkPrivacy(outgoingCorrespondence.getPrivacy())) {

				theVO.setErrorCode("0371");
				theVO.setErrorDescription("Wrong privacy");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}

			if (!checkPriority(outgoingCorrespondence.getPriority())) {

				theVO.setErrorCode("0372");
				theVO.setErrorDescription("Wrong priority");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}
			ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
					request.getSession());
			CurrentESSession.set(ess);
			CurrentESSession.loadUserInfo(usercode);
			CurrentCTSPreferences.validate();
			Gson gson = new GsonBuilder().serializeNulls().create();
			String json = gson.toJson(outgoingCorrespondence);
			JSONObject attachmObj = new JSONObject(json);
			attachmObj.remove("attachments");
			int loginUser = (int) new UserAPI(usercode).getUser().getUserID();
			if (StringUtils.isBlank(outgoingCorrespondence.getActionByUser())) {
				outgoingCorrespondence.setActionByUser(usercode);
			}
			if (!CTSServiceUtil.validateUserDepartment(outgoingCorrespondence.getSendingEntity(), loginUser)) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("loginUser_Must_Be_In_Sending_Department",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "017");
				theVO.setErrorCode("017");
				theVO.setErrorDescription(clsStaticData.transKeyWord("loginUser_Must_Be_In_Sending_Department",
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				CTSServiceUtil.insertToWSLogs("createOutgoingCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			int actionUser = (int) new UserAPI(outgoingCorrespondence.getActionByUser()).getUser().getUserID();
			if (!CTSServiceUtil.validateUserDepartment(outgoingCorrespondence.getSendingEntity(), actionUser)	) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("action_by_User_Must_Be_In_Sending_Department",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "016");
				theVO.setErrorCode("016");
				theVO.setErrorDescription(clsStaticData.transKeyWord("action_by_User_Must_Be_In_Sending_Department",
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				CTSServiceUtil.insertToWSLogs("createOutgoingCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			String linkReferenceNumber = outgoingCorrespondence.getLinkedReferenceNumber();
			if (StringUtils.isNotBlank(linkReferenceNumber)) {

				linkedFolderId = Correspondence.GetFodlerID(linkReferenceNumber);
				if (StringUtils.isNotBlank(linkedFolderId)) {

					db = new DBUtil("CTS");
					String sql = "SELECT t.LABEL,t.accepted,t.transfer_id AS parentTransfer,\r\n"
							+ "       t.folder_id,\r\n" + "       t.transfer_priority,\r\n" + "       t.privacy,\r\n"
							+ "       t.transfer_from_dept, \r\n" + "       T.TRANSFER_TYPE\r\n" + "       \r\n"
							+ "  FROM TAKAMOL_CTS..CTS_FOLDER_TRANSFER_INBOX t\r\n"
							+ " WHERE T.FOLDER_ID = ? and T.TRANSFER_STATUS = 'Inbox'"
							+ " and T.TRANSFER_TO_DEPT_ID = ? ";

					preparedStatement = db.getConnection().prepareStatement(sql);
					preparedStatement.setString(1, linkedFolderId);
					preparedStatement.setInt(2, outgoingCorrespondence.getSendingEntity());
					res = preparedStatement.executeQuery();
					if (res.next()) {
						linkedTransferId = res.getString("parentTransfer");
						isLinkedFolderAccepted = res.getInt("accepted") == 1;
						if (StringUtils.isBlank(outgoingCorrespondence.getSubject())) {
							outgoingCorrespondence.setSubject(res.getString("LABEL"));
						}
					} else {
						jsonRet12 = new JSONObject();
						jsonRet12.put("Status",
								clsStaticData.transKeyWord("Linked_Document_Not_Found_For_The_Selected_Dept",
										CurrentESSession.getPreferedUserLanguage()));
						jsonRet12.put("ErrorCode", "018");
						theVO.setErrorCode("018");
						theVO.setErrorDescription(
								clsStaticData.transKeyWord("Linked_Document_Not_Found_For_The_Selected_Dept",
										CurrentESSession.getPreferedUserLanguage()));
						theVO.setSuccess(false);
						CTSServiceUtil.insertToWSLogs("createOutgoingCorrespondence", usercode, "FAILED",
								jsonRet12.toString());
						return Response.status(400).entity(theVO).build();
					}
				} else {
					jsonRet12 = new JSONObject();
					jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid_link_reference_number",
							CurrentESSession.getPreferedUserLanguage()));
					jsonRet12.put("ErrorCode", "019");
					theVO.setErrorCode("019");
					theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_link_reference_number",
							CurrentESSession.getPreferedUserLanguage()));
					theVO.setSuccess(false);
					CTSServiceUtil.insertToWSLogs("createOutgoingCorrespondence", usercode, "FAILED",
							jsonRet12.toString());

				}
			}
			String isAttValid = CTSServiceUtil.validateAttachments(outgoingCorrespondence.getAttachments());
			if (!CTSServiceUtil.validateInternalEntity(outgoingCorrespondence.getSendingEntity()) ) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid_Sending_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "001");
				theVO.setErrorCode("001");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Sending_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				CTSServiceUtil.insertToWSLogs("createOutgoingCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			if (!CTSServiceUtil.validateExternalEntity(outgoingCorrespondence.getReceivingEntity())  ) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid_Receiving_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "002");
				theVO.setErrorCode("002");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Receiving_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				CTSServiceUtil.insertToWSLogs("createOutgoingCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			if (outgoingCorrespondence.getAttachments() != null && !isAttValid.equals("true")  ) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status",
						clsStaticData.transKeyWord(isAttValid, CurrentESSession.getPreferedUserLanguage()));
				if (isAttValid.contains("Invalid_Att_Doctype")) {
					jsonRet12.put("ErrorCode", "003");
					theVO.setErrorCode("003");
				} else if (isAttValid.contains("Invalid_Att_Ext")) {
					jsonRet12.put("ErrorCode", "004");
					theVO.setErrorCode("004");
				}
				theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Receiving_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				CTSServiceUtil.insertToWSLogs("createOutgoingCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			if (StringUtils.isBlank(outgoingCorrespondence.getSubject()) && StringUtils.isBlank(linkedFolderId)) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid_Empty_Subject",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "008");
				theVO.setErrorCode("008");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Empty_Subject",
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				;
				CTSServiceUtil.insertToWSLogs("createOutgoingCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			if (StringUtils.isNotBlank(outgoingCorrespondence.getSendingEntity() + "")) {
				System.out.println(" -- getSendingEntity(): " + outgoingCorrespondence.getSendingEntity());
			}
			if (StringUtils.isNotBlank(outgoingCorrespondence.getReceivingEntity() + "")) {
				System.out.println(" -- getReceivingEntity(): " + outgoingCorrespondence.getReceivingEntity());
			}
			if (StringUtils.isNotBlank(outgoingCorrespondence.getReferenceNumber())) {
				System.out.println(" -- getReferenceNumber(): " + outgoingCorrespondence.getReferenceNumber());
			}
			if (StringUtils.isNotBlank(outgoingCorrespondence.getAcceptOriginal())) {
				System.out.println(" -- getAcceptOriginal(): " + outgoingCorrespondence.getAcceptOriginal());
			}
			if (StringUtils.isNotBlank(outgoingCorrespondence.getLinkedReferenceNumber())) {
				System.out.println(
						" -- getLinkedReferenceNumber(): " + outgoingCorrespondence.getLinkedReferenceNumber());
			}
			if (StringUtils.isNotBlank(outgoingCorrespondence.getPrivacy() + "")) {
				System.out.println(" -- getPrivacy(): " + outgoingCorrespondence.getPrivacy());
			}
			if (StringUtils.isNotBlank(outgoingCorrespondence.getExternal_Reference_Number())) {
				System.out.println(
						" -- getExternal_Reference_Number(): " + outgoingCorrespondence.getExternal_Reference_Number());
			}
			jsonRet = CTSServiceUtil.createOutgoingDocumentwithoutfile(outgoingCorrespondence,
					outgoingCorrespondence.getActionByUser(), linkedFolderId, linkedTransferId, isLinkedFolderAccepted);
			CTSServiceUtil.insertToWSLogs("createOutgoingCorrespondence", usercode, "SUCCESS", jsonRet.toString());
			Iterator<String> keys = jsonRet.keys();
			HashMap<String, Object> map = new HashMap<String, Object>();
			while (keys.hasNext()) {
				String key = keys.next();
				if (jsonRet.has(key)) {
					map.put(key, (Object) jsonRet.get(key)); // do something with jsonObject here
				}
			}
			theVO.setMetaData(map);

		} catch (Exception e) {
			e.printStackTrace();
			if (StringUtils.isNotBlank(outgoingCorrespondence.getExternal_Reference_Number())) {
				System.out.println(e.getMessage()
						+ " -- Error occured when trying to Retrieve Data -- getExternal_Reference_Number(): "
						+ outgoingCorrespondence.getExternal_Reference_Number());
			}
			e.printStackTrace();
			CTSServiceUtil.insertToWSLogs("createInternalDraft", usercode, "FAILED", e.getMessage());
			theVO.setErrorCode("500");
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");
			CTSServiceUtil.insertToWSLogs("attachOnDraft", usercode, "FAILED", e.getMessage());
			return Response.status(500).entity(theVO).build();
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		return Response.status(200).entity(theVO).build();
	}

	public ArrayList<String> checkAttachOnDraft(IncomingCorrespondence incomingCorrespondence) {
		ArrayList<String> missing = new ArrayList<String>();
		if (StringUtils.isBlank(incomingCorrespondence.getActionByUser())) {
			missing.add("ActionByUser");
		}
		if (StringUtils.isBlank(incomingCorrespondence.getReferenceNumber())) {
			missing.add("ReferenceNumber");
		}

		return missing;
	}

	@POST
	@Path("attachOnDraft")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public Object attachOnDraft(IncomingCorrespondence outgoingCorrespondence, @HeaderParam("Token") String Token,
			@Context HttpServletRequest request) throws Exception {

		request.setCharacterEncoding("UTF-8");
		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject jsonRet = new JSONObject();
		JSONObject jsonRet12 = new JSONObject();
		JSONObject response = new JSONObject();
		ResultSet res = null;
		PreparedStatement preparedStatement = null;
		ResponseVO theVO = new ResponseVO();
		String usercode = "";
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		theVO.setSuccess(true);

		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equalsIgnoreCase(response.getString("isSuccess"))) {
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}
			String FolderId = outgoingCorrespondence.getReferenceNumber();
			if (StringUtil.isBlank(FolderId)) {
				theVO.setErrorCode("037");
				theVO.setErrorDescription("Missing fields: " + "[ReferenceNumber]");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}
			ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
					request.getSession());
			CurrentESSession.set(ess);
			CurrentESSession.loadUserInfo(usercode);
			CurrentCTSPreferences.validate();
			Gson gson = new GsonBuilder().serializeNulls().create();
			String json = gson.toJson(outgoingCorrespondence);
			JSONObject attachmObj = new JSONObject(json);
			attachmObj.remove("attachments");
			System.out.println("usercode :" + usercode + "  json: " + attachmObj);
			int loginUser = (int) new UserAPI(usercode).getUser().getUserID();
			int actionUser = (int) new UserAPI(outgoingCorrespondence.getActionByUser()).getUser().getUserID();
			String isAttValid = CTSServiceUtil.validateAttachments(outgoingCorrespondence.getAttachments());
			if (outgoingCorrespondence.getAttachments() != null && !isAttValid.equals("true")) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status",
						clsStaticData.transKeyWord(isAttValid, CurrentESSession.getPreferedUserLanguage()));
				if (isAttValid.contains("Invalid_Att_Doctype")) {
					jsonRet12.put("ErrorCode", "003");
					theVO.setErrorCode("003");
				} else if (isAttValid.contains("Invalid_Att_Ext")) {
					jsonRet12.put("ErrorCode", "004");
					theVO.setErrorCode("004");
				}
				theVO.setSuccess(false);
				theVO.setErrorDescription(
						clsStaticData.transKeyWord(isAttValid, CurrentESSession.getPreferedUserLanguage()));
				CTSServiceUtil.insertToWSLogs("attachOnDraft", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			jsonRet = CTSServiceUtil.AttachDocumentOnDraft(outgoingCorrespondence,
					outgoingCorrespondence.getActionByUser());
			if (jsonRet.has("ERROR")) {
				if ("555".equals(jsonRet.get("ERROR"))) {
					theVO.setErrorCode("555");
					theVO.setSuccess(false);
					theVO.setErrorDescription("Document already Sent");
					return Response.status(400).entity(theVO).build();
				}
			}
			Iterator<String> keys = jsonRet.keys();
			HashMap<String, Object> map = new HashMap<String, Object>();
			while (keys.hasNext()) {
				String key = keys.next();
				if (jsonRet.has(key)) {
					map.put(key, (Object) jsonRet.get(key)); // do something with jsonObject here
				}
			}
			theVO.setMetaData(map);
			CTSServiceUtil.insertToWSLogs("attachOnDraft", usercode, "SUCCESS", jsonRet.toString());

		} catch (Exception e) {
			if (StringUtils.isNotBlank(outgoingCorrespondence.getExternal_Reference_Number())) {
				System.out.println(e.getMessage()
						+ " -- Error occured when trying to Retrieve Data -- getExternal_Reference_Number(): "
						+ outgoingCorrespondence.getExternal_Reference_Number());
			}
			e.printStackTrace();
			theVO.setErrorCode("500");
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");
			CTSServiceUtil.insertToWSLogs("attachOnDraft", usercode, "FAILED", e.getMessage());
			return Response.status(500).entity(theVO).build();

		} finally {
			DBUtil.closePrepareStatement(preparedStatement);
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		return Response.status(200).entity(theVO).build();
	}

	public ArrayList<String> checkCreateInternalCorrespondence(IncomingCorrespondence incomingCorrespondence) {
		ArrayList<String> missing = new ArrayList<String>();
		if (incomingCorrespondence.getPriority() == 0) {
			missing.add("Priority");
		}
		if (incomingCorrespondence.getPrivacy() == 0) {
			missing.add("Privacy");
		}
		if (StringUtils.isBlank(incomingCorrespondence.getActionByUser())) {
			missing.add("ActionByUser");
		}
		if (incomingCorrespondence.getSendingEntity() == 0) {
			missing.add("SendingEntity");
		}
		if (incomingCorrespondence.getReceivingEntity() == 0) {
			missing.add("ReceivingEntity");
		}
		if (StringUtils.isBlank(incomingCorrespondence.getSubject())) {
			missing.add("Subject");
		}
		if (StringUtils.isBlank(incomingCorrespondence.getBody())) {
			missing.add("Body");
		}

		return missing;
	}

	@POST
	@Path("createInternalCorrespondence")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public Object createInternalCorrespondence(IncomingCorrespondence incomingCorrespondence,
			@HeaderParam("Token") String Token, @Context HttpServletRequest request) throws Exception {

		request.setCharacterEncoding("UTF-8");
		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject jsonRet = new JSONObject();
		JSONObject jsonRet12 = new JSONObject();
		JSONObject response = new JSONObject();
		ResponseVO theVO = new ResponseVO();
		boolean isLinkedFolderAccepted = false;
//		boolean skipValid = false;
		String usercode = "";
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		theVO.setSuccess(true);
		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equalsIgnoreCase(response.getString("isSuccess"))) {
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}
//			if ("acc".equals(usercode)) {
//				skipValid = true;
//			}
			ArrayList<String> missingList = checkCreateInternalCorrespondence(incomingCorrespondence);

			if (!missingList.isEmpty()) {
				theVO.setErrorCode("037");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Missing fields: " + missingList,
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();

			}

			if (!checkPrivacy(incomingCorrespondence.getPrivacy())) {

				theVO.setErrorCode("0371");
				theVO.setErrorDescription("Wrong privacy");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}

			if (!checkPriority(incomingCorrespondence.getPriority())) {

				theVO.setErrorCode("0372");
				theVO.setErrorDescription("Wrong priority");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();
			}

			ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
					request.getSession());
			CurrentESSession.set(ess);
			CurrentESSession.loadUserInfo(usercode);
			CurrentCTSPreferences.validate();
			String count = "0";
			String linkReferenceNumber = incomingCorrespondence.getLinkedReferenceNumber();
			String isAttValid = CTSServiceUtil.validateAttachments(incomingCorrespondence.getAttachments());
			if (StringUtils.isBlank(incomingCorrespondence.getActionByUser())) {
				incomingCorrespondence.setActionByUser(usercode);

			}
			int loginUser = (int) new UserAPI(usercode).getUser().getUserID();
			if (!CTSServiceUtil.validateUserDepartment(incomingCorrespondence.getSendingEntity(), loginUser)
					) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("loginUser_Must_Be_In_Sending_Department",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "017");
				theVO.setSuccess(false);
				theVO.setErrorCode("017");
				theVO.setErrorDescription(clsStaticData.transKeyWord("loginUser_Must_Be_In_Sending_Department",
						CurrentESSession.getPreferedUserLanguage()));
				CTSServiceUtil.insertToWSLogs("createInternalCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			int actionUser = (int) new UserAPI(incomingCorrespondence.getActionByUser()).getUser().getUserID();
			if (!CTSServiceUtil.validateInternalEntity(incomingCorrespondence.getSendingEntity())) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid_Sending_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "001");
				theVO.setErrorCode("001");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Sending_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				CTSServiceUtil.insertToWSLogs("createInternalCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			if (StringUtils.isNotBlank(incomingCorrespondence.getPhoneNumber())
					&& !CTSServiceUtil.validatePhoneNumber(incomingCorrespondence.getPhoneNumber())) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status",
						clsStaticData.transKeyWord("Invalid  PhoneNumber", CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "023");
				theVO.setSuccess(false);
				theVO.setErrorCode("023");
				theVO.setErrorDescription(
						clsStaticData.transKeyWord("Invalid  PhoneNumber", CurrentESSession.getPreferedUserLanguage()));
				CTSServiceUtil.insertToWSLogs("createInternalCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			if (!CTSServiceUtil.validateInternalEntity(incomingCorrespondence.getReceivingEntity())) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid_Receiving_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "002");
				theVO.setErrorCode("002");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Receiving_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				CTSServiceUtil.insertToWSLogs("createInternalCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			if (incomingCorrespondence.getAttachments() != null && !isAttValid.equals("true")) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status",
						clsStaticData.transKeyWord(isAttValid, CurrentESSession.getPreferedUserLanguage()));
				if (isAttValid.contains("Invalid_Att_Doctype")) {
					jsonRet12.put("ErrorCode", "003");
					theVO.setErrorCode("003");
				} else if (isAttValid.contains("Invalid_Att_Ext")) {
					jsonRet12.put("ErrorCode", "004");
					theVO.setErrorCode("004");
				}
				theVO.setSuccess(false);
				theVO.setErrorDescription(
						clsStaticData.transKeyWord(isAttValid, CurrentESSession.getPreferedUserLanguage()));
				CTSServiceUtil.insertToWSLogs("createInternalCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			if (StringUtils.isBlank(incomingCorrespondence.getSubject())) {
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("Invalid_Empty_Subject",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "008");
				theVO.setErrorCode("008");
				theVO.setErrorDescription(clsStaticData.transKeyWord("Invalid_Empty_Subject",
						CurrentESSession.getPreferedUserLanguage()));
				theVO.setSuccess(false);
				CTSServiceUtil.insertToWSLogs("createInternalCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			if (!CTSServiceUtil.validateInternalSendingRules(incomingCorrespondence.getSendingEntity(),	incomingCorrespondence.getReceivingEntity())) {
				
				jsonRet12 = new JSONObject();
				jsonRet12.put("Status", clsStaticData.transKeyWord("NO_Privileges_To_Send_To_Receiving_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				jsonRet12.put("ErrorCode", "009");
				theVO.setSuccess(false);
				theVO.setErrorCode("009");
				theVO.setErrorDescription(clsStaticData.transKeyWord("NO_Privileges_To_Send_To_Receiving_Entity",
						CurrentESSession.getPreferedUserLanguage()));
				CTSServiceUtil.insertToWSLogs("createInternalCorrespondence", usercode, "FAILED", jsonRet12.toString());
				return Response.status(400).entity(theVO).build();
			}
			jsonRet = CTSServiceUtil.createInterdocumentwithoutfile(incomingCorrespondence, usercode);
			Iterator<String> keys = jsonRet.keys();
			HashMap<String, Object> map = new HashMap<String, Object>();
			while (keys.hasNext()) {
				String key = keys.next();
				if (jsonRet.has(key)) {
					map.put(key, (Object) jsonRet.get(key)); // do something with jsonObject here
				}
			}
			theVO.setMetaData(map);
			CTSServiceUtil.insertToWSLogs("createInternalCorrespondence", usercode, "SUCCESS", jsonRet.toString());
		} catch (Exception e) {
			e.printStackTrace();
			theVO.setErrorCode("500");
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");
			CTSServiceUtil.insertToWSLogs("createInternalCorrespondence", usercode, "FAILED", e.getMessage());
			return Response.status(500).entity(theVO).build();
		} finally {
			DBUtil.close(db);
		}
		return Response.status(200).entity(theVO).build();
	}

	public boolean checkUser(String Username) throws Exception {
		DBUtil db = null;
		boolean userExsit = false;
		String usercode = "";
//	CTSCService ctscService = null;
		PreparedStatement preparedStatement = null;
		ResultSet res = null;
		try {
			db = new DBUtil("dPortal");
			String sql = " SELECT USERCODE FROM CSUSER U WHERE lower(U.USERCODE) = ? ";
			preparedStatement = db.getConnection().prepareStatement(sql);
			preparedStatement.setString(1, Username.toLowerCase());
			res = preparedStatement.executeQuery();
			if (res.next()) {
				userExsit = true;
			} else {
				userExsit = false;
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		return userExsit;
	}

	@POST
	@Path("GetPendingCasesCount")
	public Object getUserInboxCount(IncomingCorrespondence IncomingCorrespondence, @HeaderParam("Token") String Token)
			throws Exception {
		DBUtil db = null;
		ResponseVO theVO = new ResponseVO();
		HashMap<String, Object> map = new HashMap<String, Object>();
		PreparedStatement preparedStatement = null;
		ResultSet res = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		int departmentId=0;
		int userId = 0;
		String userName = IncomingCorrespondence.getUserName();
		departmentId=IncomingCorrespondence.getReceivingEntity();
		if (StringUtils.isBlank(IncomingCorrespondence.getUserName()) && departmentId==0) {
			theVO.setErrorCode("037");
			theVO.setErrorDescription("Missing fields: " + "[UserName] and [departmentId]");
			theVO.setSuccess(false);
			return Response.status(400).entity(theVO).build();
			
		}
		if(!StringUtils.isBlank(IncomingCorrespondence.getUserName()))
		{
			
			if (checkUser(userName)) {
				userId = (int) new UserAPI(userName).getUser().getUserID();
			} else {
				theVO.setErrorCode("443");
				theVO.setSuccess(false);
				theVO.setErrorDescription("User Not Exsit");
				return Response.status(400).entity(theVO).build();
			}
		}

		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				theVO.setErrorCode("401");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}

			db = new DBUtil("CTS");
			
			if(userId!=0 && departmentId!=0)
			{
				String sql = "select COUNT(*) as COUNT from CTS_TRANSFER where TRANSFER_STATUS='Inbox' and parent_transfer is not null and transfer_to_id =? and TRANSFER_TO_DEPT_ID =? ";
				preparedStatement = db.getConnection().prepareStatement(sql);
				preparedStatement.setInt(1, userId);
				preparedStatement.setInt(2, departmentId);
				
			}
			else
			{
				if(userId==0 && departmentId!=0)
				{
					String sql = "select COUNT(*) as COUNT from CTS_TRANSFER where TRANSFER_STATUS='Inbox' and parent_transfer is not null and TRANSFER_TO_DEPT_ID =?";
					preparedStatement = db.getConnection().prepareStatement(sql);
					preparedStatement.setInt(1, departmentId);
					
				}
				else
				{
					if(userId!=0 && departmentId==0)
					{
						String sql = "select COUNT(*) as COUNT from CTS_TRANSFER where TRANSFER_STATUS='Inbox' and parent_transfer is not null and transfer_to_id =?";
						preparedStatement = db.getConnection().prepareStatement(sql);
						preparedStatement.setInt(1, userId);
						
					}
					
				}
				
			}
		
			res = preparedStatement.executeQuery();
			while (res.next()) {

				map.put("Count", res.getInt("COUNT"));
			}
			theVO.setMetaData(map);
			theVO.setSuccess(true);

		} catch (Exception e) {
			e.printStackTrace();
			theVO.setSuccess(false);
			theVO.setErrorCode("500");
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");
			return Response.status(500).entity(theVO).build();
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getUserInboxCount", usercode, "SUCCESS", "");
		return Response.status(200).entity(theVO).build();
	}

	public ArrayList<String> checkGetPendingCasesList(IncomingCorrespondence incomingCorrespondence) {
		ArrayList<String> missing = new ArrayList<String>();
		if (incomingCorrespondence.getIndex() == 0) {
			missing.add("Index");
		}
		if (incomingCorrespondence.getSize() == 0) {
			missing.add("Size");
		}
		if (StringUtils.isBlank(incomingCorrespondence.getUserName())) {
			missing.add("UserName");
		}

		return missing;
	}

	@POST
	@Path("GetPendingCasesList")
	public Object getUserInboxDetails(IncomingCorrespondence IncomingCorrespondence, @HeaderParam("Token") String Token)
			throws Exception {
		DBUtil db = null;
		ResponseVO theVO = new ResponseVO();
		HashMap<String, Object> map = new HashMap<String, Object>();
		PreparedStatement preparedStatement = null;
		ResultSet res = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		List<Object> label = new ArrayList<Object>();
		String userName = IncomingCorrespondence.getUserName();
		int page = IncomingCorrespondence.getIndex();
		int total = 0;
		if (page == 0) {
			IncomingCorrespondence.setIndex(1);
			page = IncomingCorrespondence.getIndex();
		}
		int lRowNum = IncomingCorrespondence.getSize();
		if (lRowNum == 0) {
			IncomingCorrespondence.setSize(10);
			lRowNum = IncomingCorrespondence.getSize();
		}
		Integer[] intArray = new Integer[] { 10, 20, 30, 40, 50 };
		List<Integer> intList = new ArrayList<>(Arrays.asList(intArray));
		if (!intList.contains(lRowNum)) {
			theVO.setErrorCode("105");
			theVO.setErrorDescription("Wrong Row Size it should be one of: {10, 20, 30, 40, 50}");
			theVO.setSuccess(false);
			return Response.status(400).entity(theVO).build();

		}
		int hRowNum = page * lRowNum;
		int range = hRowNum - lRowNum;
		UserInboxDetails inboxDetails = null;
		int userId = 0;
		ArrayList<String> missingList = checkGetPendingCasesList(IncomingCorrespondence);
		if (!missingList.isEmpty()) {
			theVO.setErrorCode("037");
			theVO.setErrorDescription("Missing fields: " + missingList);
			theVO.setSuccess(false);
			return Response.status(400).entity(theVO).build();

		}
		if (checkUser(userName)) {
			userId = (int) new UserAPI(userName).getUser().getUserID();
		} else {
			theVO.setErrorCode("443");
			theVO.setSuccess(false);
			theVO.setErrorDescription("User Not Exsit");
			return Response.status(400).entity(theVO).build();
		}

		try {
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				theVO.setErrorCode("401");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}

			total = SqlTool.selectOneInteger("CTS",
					"select COUNT(*) from CTS_TRANSFER where TRANSFER_STATUS='Inbox' and parent_transfer is not null and transfer_to_id ="
							+ userId);
			db = new DBUtil("CTS");
			String sql = "SELECT * FROM (select TRANSFER_ID,REFERENCE_NUMBER,LABEL,TRANSFER_DATE,ROW_NUMBER() over (order by TRANSFER_ID desc) R  from CTS_FOLDER_TRANSFER_INBOX where TRANSFER_STATUS='Inbox' and parent_transfer is not null and transfer_to_id =?  "
					+ "  )recent  where R > ? and R <= ? ";
			preparedStatement = db.getConnection().prepareStatement(sql);
			preparedStatement.setInt(1, userId);
			preparedStatement.setInt(2, range);
			preparedStatement.setInt(3, hRowNum);
			res = preparedStatement.executeQuery();
			DateFormat myFormatObj = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
			if (res.next()) {
				do {
					inboxDetails = new UserInboxDetails();
					inboxDetails.setRefrenceNumber(res.getString("REFERENCE_NUMBER"));
					inboxDetails.setLabel(res.getString("LABEL"));
					inboxDetails.setTransferDate(res.getString("TRANSFER_DATE"));
					label.add(inboxDetails);

				} while (res.next());
			} else {
				theVO.setErrorCode("104");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Out Of Range Index");
				return Response.status(400).entity(theVO).build();

			}
			map.put("Index", page);
			map.put("Size", lRowNum);
			map.put("Total", total);
			map.put("Correspondence", label);
			theVO.setMetaData(map);
			theVO.setSuccess(true);

		} catch (Exception e) {
			e.printStackTrace();
			theVO.setSuccess(false);
			theVO.setErrorCode("500");
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");
			return Response.status(500).entity(theVO).build();
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getUserInboxCount", usercode, "SUCCESS", "");
		return Response.status(200).entity(theVO).build();
	}

	public boolean checkPrivacy(int value) throws Exception {

		JSONArray JSONArray = CTSValues.getAllPrivacies();
		return JSONArray.toString().contains("\"Value\":\"" + value + "\"");

	}

	public boolean checkPriority(int value) throws Exception {

		JSONArray JSONArray = CTSValues.getAllPriorities();
		return JSONArray.toString().contains("\"Value\":\"" + value + "\"");

	}

	public boolean checkPurposes(String value) throws Exception {

		JSONArray JSONArray = CTSValues.getAllPurposes();
		return JSONArray.toString().contains("\"Value\":\"" + value + "\"");

	}
	
	
	public ArrayList<String> checkgetCorrespondenceList(IncomingCorrespondence incomingCorrespondence) {
		ArrayList<String> missing = new ArrayList<String>();
		if (incomingCorrespondence.getIndex() == 0) {
			missing.add("Index");
		}
		if (incomingCorrespondence.getSize() == 0) {
			missing.add("Size");
		}
//		if (StringUtils.isBlank(incomingCorrespondence.getUserName())) {
//			missing.add("UserName");
//		}

		return missing;
	}
	
	@POST
	@Path("getCorrespondence")
	public Object getCorrespondence(IncomingCorrespondence IncomingCorrespondence,
			@HeaderParam("Token") String Token) throws Exception {
		DBUtil db = null;
		ResponseVO theVO = new ResponseVO();
		HashMap<String, Object> map = new HashMap<String, Object>();
		AttachmentMetaData attMetaData = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		List <Object> attachList =  new ArrayList <>();
		String usercode = "";
		ResultSet res = null;
		PreparedStatement preparedStatement = null;
		String ReferenceNumber = IncomingCorrespondence.getReferenceNumber();
		try {
			List<Object> label = new ArrayList<Object>();
			int page = IncomingCorrespondence.getIndex();
			int total = 0;
			if (page == 0) {
				IncomingCorrespondence.setIndex(1);
				page = IncomingCorrespondence.getIndex();
			}
			int lRowNum = IncomingCorrespondence.getSize();
			if (lRowNum == 0) {
				IncomingCorrespondence.setSize(10);
				lRowNum = IncomingCorrespondence.getSize();
			}
			Integer[] intArray = new Integer[] { 10, 20, 30, 40, 50 };
			List<Integer> intList = new ArrayList<>(Arrays.asList(intArray));
			if (!intList.contains(lRowNum)) {
				theVO.setErrorCode("105");
				theVO.setErrorDescription("Wrong Row Size it should be one of: {10, 20, 30, 40, 50}");
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();

			}
			int hRowNum = page * lRowNum;
			int range = hRowNum - lRowNum;
			UserInboxDetails inboxDetails = null;
			int userId = 0;
			ArrayList<String> missingList = checkgetCorrespondenceList(IncomingCorrespondence);
			if (!missingList.isEmpty()) {
				theVO.setErrorCode("037");
				theVO.setErrorDescription("Missing fields: " + missingList);
				theVO.setSuccess(false);
				return Response.status(400).entity(theVO).build();

			}
			
			usercode = CTSServiceUtil.validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				theVO.setErrorCode("401");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Invalid Token.Please generate a new token");
				return Response.status(401).entity(theVO).build();
			}


			Vector<RoleAPI> userRoles = new UserAPI(usercode).getRoles();

			ArrayList<String> roleIds = new ArrayList<String>();
			for (RoleAPI roleAPI : userRoles) {
				roleIds.add("'" + roleAPI.getRole().getRoleID() + "'");
			}

			String roleIdsS = roleIds.toString().replace("[", "").replace("]", "");

			total = SqlTool.selectOneInteger("CTS",
					"select COUNT(*) from CTS_TRANSFER where TRANSFER_STATUS='Inbox' and parent_transfer is not null and TRANSFER_FROM_DEPT_ID in("
							+ roleIdsS + ")");
			db = new DBUtil("CTS");
			String sql = "SELECT * FROM (select TRANSFER_ID,REFERENCE_NUMBER,LABEL,TRANSFER_DATE,ROWNUM R from CTS_FOLDER_TRANSFER_INBOX where TRANSFER_STATUS='Inbox' and parent_transfer is not null and TRANSFER_TO_DEPT_ID in (" + roleIdsS + ")  "
					+ "  order by transfer_id desc) where R > ? and R <= ? ";
			preparedStatement = db.getConnection().prepareStatement(sql);
//			preparedStatement.setString(1, roleIdsS);
			preparedStatement.setInt(1, range);
			preparedStatement.setInt(2, hRowNum);
			res = preparedStatement.executeQuery();
			DateFormat myFormatObj = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
			if (res.next()) {
				do {
					inboxDetails = new UserInboxDetails();
					inboxDetails.setRefrenceNumber(res.getString("REFERENCE_NUMBER"));
					inboxDetails.setLabel(res.getString("LABEL"));
					inboxDetails.setTransferDate(res.getString("TRANSFER_DATE"));
					label.add(inboxDetails);

				} while (res.next());
			} else {
				theVO.setErrorCode("104");
				theVO.setSuccess(false);
				theVO.setErrorDescription("Out Of Range Index");
				return Response.status(400).entity(theVO).build();

			}
			map.put("Index", page);
			map.put("Size", lRowNum);
			map.put("Total", total);
			map.put("Correspondence", label);
			theVO.setMetaData(map);
			theVO.setSuccess(true);

		} catch (Exception e) {
			e.printStackTrace();
			theVO.setSuccess(false);
			theVO.setErrorCode("500");
			theVO.setErrorDescription("Error occured when trying to Retrieve Data");
			return Response.status(500).entity(theVO).build();
		} finally {
			DBUtil.closePrepareStatement(preparedStatement);
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		CTSServiceUtil.insertToWSLogs("getCorrespondence", usercode, "SUCCESS", "");
		return Response.status(200).entity(theVO).build();
	}
	
//	@POST
//	@Path("getPrinted")
//	public Object getPrintedFiles(@HeaderParam("Token") String Token ,PrintAttachmentVo printAttachmentVo , @Context HttpServletRequest request) throws Exception {
//		HashMap map = new HashMap();
//		PrintAttachmentBO printAttachmentBO =  new PrintAttachmentBO();
//		map = printAttachmentBO.printAttachments(printAttachmentVo,request);
//		return map ;
//	}
}
