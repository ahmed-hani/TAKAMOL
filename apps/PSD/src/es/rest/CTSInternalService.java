 package es.rest;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;

import org.apache.commons.io.FileUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.sun.jersey.core.header.FormDataContentDisposition;
import com.sun.jersey.multipart.FormDataParam;

import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.token.es.ESToken;
import es.cls.core.tools.Base64String;
import es.cls.core.tools.HexString;
import es.cls.ctsc.bam.Audit;
import es.cls.ctsc.bam.EnumCTSAuditOperations;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.CTSAuditOperations;
import es.cls.ctsc.objects.CTSConfig;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.config.Configuration;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.objects.model.CTSValues;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecord;
import es.cls.fld.Folder;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import sun.misc.BASE64Decoder;

/**
 * 
 * @author rbe
 * @CTSService:Authenticate
 *
 */

@Path("CTSInternalService")
public class CTSInternalService {

	@GET
	@Path("Authenticate")
	public String Authenticate(@HeaderParam("Authorization") String Authorization) throws JSONException {
		String sUserCode = "";
		String sPassWord = "";
		String tokenId = "";
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		response.put("isSuccess", "true");
		mainObj.put("response", response);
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
				mainObj.put("tokenId", tokenId);
			} else {
				throw new RuntimeException("Error in decoding");
			}

		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "False");
			response.put("errorDescription", "User name or password is incorrect");
		}
		return mainObj.toString();
	}

	/**
	 * Search Document
	 * 
	 * @param DepCode
	 * @param userCode
	 * @param Token
	 * @return mainObj
	 * @throws Exception
	 */
	@GET
	@Path("SearchDocument")
	public String SearchDocument(@PathParam("depCode") String DepCode, @PathParam("userCode") String userCode,
			@HeaderParam("Token") String Token) throws Exception {
		DBUtil db = null;
		ResultSet rs = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		try {
			validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
				return response.toString();
			db = new DBUtil("CTS");
			JSONArray metadataArray = new JSONArray();
			String sqlQuery = "select t.label as LABEL,t.folder_id as folder_id,t.reference_number as reference_number ,t.creation_date_hijri as creation_date,t.transfer_from_dept as transfer_from_dept,t.transfer_to_dept as transfer_to_dept,t.created_by as created_by  from cts_folder_transfer t where t.transfer_status = 'Inbox' and t.transfer_to_dept ='"
					+ DepCode + "'";
			rs = db.execQuery(sqlQuery);
			while (rs.next()) {
				JSONObject metadata = new JSONObject();
				metadata.put("label", rs.getString("LABEL"));
				metadata.put("folder_id", rs.getInt("folder_id"));
				metadata.put("reference_number", rs.getString("reference_number"));
				metadata.put("creation_date", rs.getString("creation_date"));
				metadata.put("transfer_from_dept", rs.getString("transfer_from_dept"));
				metadata.put("transfer_to_dept", rs.getString("transfer_to_dept"));
				metadataArray.put(metadata);

			}
			mainObj.put("Metadata", metadataArray);
		} catch (Exception e) {
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to retrieve data");
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return mainObj.toString();
	}

	/**
	 * Visual Tracking
	 * 
	 * @param FolderId
	 * @param Token
	 * @return mainObj
	 * @throws Exception
	 */

	@GET
	@Path("getVisualTracking")
	public String getVisualTracking(@HeaderParam("Token") String Token,@QueryParam("ReferenceNumber") String FolderId)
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
		try {
			usercode = validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
			{
				return response.toString();
			}
			db = new DBUtil("CTS");
			String Query = "select t.folder_id,t.TRANSFER_ID,t.TRANSFER_FROM_DEPT,t.TRANSFER_TO_DEPT,t.transfer_from_dept_ar,t.transfer_to_dept_ar,t.transfer_date,t.transfer_note,t.parent_transfer  from (select * from cts_folder_transfer where TYPE='Incoming' and CREATED_BY='"+usercode+"' and REFERENCE_NUMBER = '"
					+ FolderId + "')t CONNECT BY PRIOR TRANSFER_ID = parent_transfer  START WITH parent_transfer IS NULL";
			rs = db.execQuery(Query);
			while (rs.next()) {
				metadata.put("folder_id", rs.getString("folder_id"));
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
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return mainObj.toString();
	}
	
	@GET
	@Path("getVisualTrackingByExternal")
	public String getVisualTrackingByExternal(@HeaderParam("Token") String Token,@QueryParam("ReferenceNumber") String ReferenceNumber,@QueryParam("External_role") String External_role)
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
		try {
			usercode = validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
			{
				return response.toString();
			}
			db = new DBUtil("CTS");
			String Query = "select t.folder_id,t.Reference_Number,t.label,t.TRANSFER_ID,t.TRANSFER_FROM_DEPT,t.TRANSFER_TO_DEPT,t.transfer_from_dept_ar,t.transfer_to_dept_ar,t.transfer_date,t.transfer_note,t.parent_transfer  from (select * from cts_folder_transfer where TYPE='Incoming' and Source='"+External_role+"' and External_Reference = '"
					+ ReferenceNumber + "')t CONNECT BY PRIOR TRANSFER_ID = parent_transfer  START WITH parent_transfer IS NULL";
			rs = db.execQuery(Query);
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
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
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

	@GET
	@Path("getAttachment")
	public String getAttachment(@QueryParam("FolderId") String FolderId, @HeaderParam("Token") String Token)
			throws Exception {
		DBUtil db = null;
		JSONArray Attachmnet = new JSONArray();
		JSONObject att = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		try {
			usercode = validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
				return response.toString();
			db = new DBUtil("CTS");
			String sql = "SELECT DKEY FROM CTS_ATTACHMENT WHERE FOLDER_ID =" + FolderId;
			ResultSet res = db.execQuery(sql);
			if (res.next()) {
				while (res.next()) {
					ESDocRecord docRec = new ESDocRecord("CTS", "CTS_ATTACHMENT",
							String.valueOf(res.getString("DKEY")));
					ESDoc[] docs = ESDoc.fromRecord(docRec);
					for (ESDoc esdoc : docs) {
						att = new JSONObject();
						att.put("NAME", esdoc.getDocName());
						att.put("AttachmentId", res.getString("DKEY"));
						FileUtils.readFileToByteArray(esdoc.getLatestRevision().getFile());
						Base64String arrBytes = new Base64String(
								FileUtils.readFileToByteArray(esdoc.getLatestRevision().getFile()));
						att.put("BYTES", arrBytes.toString());
						Attachmnet.put(att);
					}
				}
			} else {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Attachment Not Found");

			}
			mainObj.put("Metadata", Attachmnet);

		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.close(db);
		}
		return mainObj.toString();
	}

	@POST
	@Path("AddAttachment")
	@Consumes(MediaType.APPLICATION_JSON)
	public String AddAttachment(String obj, @HeaderParam("Token") String Token) throws Exception {
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		FileOutputStream fileOuputStream = null;
		try {
			usercode = validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
				return response.toString();
			JSONObject object = new JSONObject(obj);
			String FolderId = (String) object.get("FolderId");
			String FileName = (String) object.get("FileName");
			String Filedata = (String) object.get("arrBytes");
			BASE64Decoder decoder = new BASE64Decoder();
			byte[] byteContent = decoder.decodeBuffer(Filedata);
			TmpFile f = TmpFile.createNew(FileName, "pdf", true);
			fileOuputStream = new FileOutputStream(f.getFileObject());
			fileOuputStream.write(byteContent);
			cmd_upload(usercode, FolderId, FileName, f.getFileObject());

		} catch (Exception e) {
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Added  Attachment");
			e.printStackTrace();

		} finally {
			fileOuputStream.close();
		}
		return mainObj.toString();
	}

	/**
	 * Delete Attachment
	 * 
	 * @param Token
	 * @param folderId
	 * @param attachmentId
	 * @return mainObj
	 * @throws JSONException
	 */
	@GET
	@Path("DeleteAttachment")
	public String DeleteAttachment(@HeaderParam("Token") String Token, @QueryParam("AttachmentId") String AttachmentId)
			throws JSONException {
		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		try {
			usercode = validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
				return response.toString();
			db = new DBUtil("CTS");
			String selectQuery = " select * from cts_attachment where dkey=" + "'" + AttachmentId + "'";
			ResultSet res = db.execQuery(selectQuery);
			if (res.next()) {
				String sqlQuery = " delete from cts_attachment where dkey=" + "'" + AttachmentId + "'";
				db.executeUpdate(sqlQuery);
				db.commit();
			} else {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Attachmnet not found.");
			}
		} catch (Exception e) {
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to delete Attachment");
			e.printStackTrace();
		} finally {
			db.close();
		}
		return mainObj.toString();

	}

	@GET
	@Path("getTransferTo")
	public String getTransferTo(@HeaderParam("Token") String Token) throws Exception {
		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		JSONObject dep = null;
		JSONArray Mettadata = new JSONArray();
		String usercode = "";
		CTSCService ctscService = null;
		try {
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			String schemacts = ctscService.getParam("CTSSCHEMANAME").getValue();
			usercode = validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
				return response.toString();
			db = new DBUtil("CTS");
			String sql = "select  nvl(agency.DESCRIPTION_AR, '') || ' - ' || csr.DESCRIPTION_AR as FULL_NAME_AR ,subtbl.REC_DEPART_ID as REC_DEPART_ID"
					+ " from ( SELECT  RO.DKEY  AS  ROLEORGID, SR.REC_DEPART_NAME,SR.REC_ORG_ID,SR.REC_DEPART_ID,RO.PARENT_ROLE "
					+ " FROM  " +schemacts+".CTS_SEND_RULES  SR  INNER  JOIN  " +schemacts+".CTS_ROLE_ORG  RO  ON  RO.ROLE_NAME  = SR.REC_DEPART_NAME "
					+ " UNION  SELECT  SR.DKEY  AS  ROLEORGID, " + " SR.REC_DEPART_NAME, " + " SR.REC_ORG_ID, "
					+ " SR.REC_DEPART_ID, " + " SR.REC_DEPART_NAME " + " AS " + " PARENT_ROLE " + " FROM "
					+ " " +schemacts+".CTS_SEND_RULES " + " SR " + " WHERE " + " FLAG_RECEIVE " + " = " + " 0 " + " AND "
					+ " SR.REC_ORG_NAME " + " = " + " '-1' " + " UNION " + " SELECT " + " RO.DKEY " + " AS "
					+ " ROLEORGID, " + " SR.REC_DEPART_NAME, " + " SR.REC_ORG_ID, " + " SR.REC_DEPART_ID, "
					+ " RO.PARENT_ROLE " + " FROM " + " " +schemacts+".CTS_SEND_RULES " + " SR " + " INNER " + " JOIN "
					+ " " +schemacts+".CTS_ROLE_ORG " + " RO " + " ON " + " RO.ROLE_NAME " + " = " + " SR.REC_DEPART_NAME " + " ) "
					+ " subtbl " + " left " + " join " + schema+".CSROLE " + " csrP " + " on "
					+ " subtbl.PARENT_ROLE " + " = " + " csrP.name " + " LEFT " + " JOIN " +schema+".CSROLE "
					+ " agency " + " ON " + " agency.name " + " = " + " csrP.agency_code, " +schema+".CSROLE "
					+ " csr " + " where " + " csr.DKEY " + " = " + " subtbl.REC_DEPART_ID";
			ResultSet res = db.execQuery(sql);
			if (res.next() != false) {
				while (res.next()) {
					dep = new JSONObject();
					dep.put("ToDepartmentName", res.getString("FULL_NAME_AR"));
					dep.put("ToDepartmentId", res.getString("REC_DEPART_ID"));
					Mettadata.put(dep);

				}
			} else {
				response.put("isSuccess", "false");
				response.put("errorDescription", "List of Transfer To Not Found");
			}
			mainObj.put("Metadata", Mettadata);
		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.close(db);
		}
		return mainObj.toString();
	}

	@GET
	@Path("getPurposes")
	public String getPurposes(@HeaderParam("Token") String Token) throws Exception {
		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject purposes = null;
		JSONArray purposesArry = new JSONArray();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		try {
			usercode = validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
				return response.toString();
			for (int i = 0; i < CTSValues.getAllPurposes().length(); i++) {
				purposes = new JSONObject();
				JSONObject jsonObject1 = CTSValues.getAllPurposes().getJSONObject(i);
				String TextAr = jsonObject1.optString("TextAr");
				String Value = jsonObject1.optString("Value");
				purposes.put("PurposesName", TextAr);
				purposes.put("PurposesId", Value);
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
		return mainObj.toString();
	}

	@POST
	@Path("Transfer")
	@Consumes(MediaType.APPLICATION_JSON)
	public String Transfer(String obj, @HeaderParam("Token") String Token) throws Exception {
		DBUtil db = null;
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
		try {
			usercode = validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
				return response.toString();
			JSONObject object = new JSONObject(obj);
			String TransferId = (String) object.get("TransferId");
			String ToDepartment = (String) object.get("ToDepartment");
			String Purpose = (String) object.get("Purpose");
			db = new DBUtil("CTS");
			String sql = "select t.transfer_id as parentTransfer ,t.folder_id as document,t.transfer_priority as Priority,t.privacy as correspPrivacyLevel,t.transfer_from_dept as dep  from cts_folder_transfer t where t.transfer_id="
					+ "'" + TransferId + "'";
			ResultSet res = db.execQuery(sql);
			while (res.next()) {
				data = new JSONObject();
				transfer = new JSONObject();
				Date dueDate = new Date();
				data.put("token", Token);
				data.put("document", res.getString("document"));
				documentsIds = res.getString("document");
				data.put("parentTransfer", res.getString("parentTransfer"));
				data.put("fromWhere", "");
				data.put("isRetransfer", 0);
				data.put("user", usercode);
				data.put("dep", res.getString("dep"));
				transfer.put("CCed", false);
				transfer.put("Comments", "");
				transfer.put("TransferDueDate", dateFormat.format(dueDate));
				transfer.put("Purpose", Purpose);
				transfer.put("RecipientGctId", ToDepartment);
				transfer.put("RecipientIsContact", "false");
				transfer.put("RecipientIsGroup", "");
				transfer.put("DeliveryTypeId", "");
				transfer.put("AttachmentNb", "");
				transfer.put("FileNb", "");
				transfer.put("correspPrivacyLevel", res.getString("correspPrivacyLevel"));
				transfer.put("Priority", res.getString("Priority"));
				arry.put(transfer);
				data.put("transfers", arry);
			}
			TransferDocument.createMultiTransfers(data.toString());
			try {
				CTSMail.sendMailForTransfer(data.toString());
			} catch (Exception ex) {
				// Ignore the exception as it is printed out inside the
				// sendMailForTransfer() method.
			}
			try {
				refNumber = new Folder(documentsIds).getStringAttribute("REFERENCE_NUMBER");
				callAuditTrail(documentsIds, TransferId, refNumber, "", "SEND", "transfercorrespondence");

			} catch (Exception e) {
				e.printStackTrace();
			}
		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.close(db);
		}
		return mainObj.toString();
	}

	/**
	 * Validate Token
	 * 
	 * @param token
	 * @param object
	 * @return usercode
	 * @throws Exception
	 */
	public String validate(String token, JSONObject object) throws Exception {
		ESToken esToken = null;
		String usercode = null;
		try {
			esToken = new ESToken(new HexString(token));
			usercode = esToken.getUsercode();

		} catch (Exception e) {
			e.printStackTrace();
			object.put("isSuccess", "false");
			object.put("errorDescription", "Invalid Token.Please generate a new token");
		}
		return usercode;
	}

	private void cmd_upload(String usercode, String dkey, String fileName, File f) {
		ESDocParams esParams = new ESDocParams(f);
		Attachment attach;
		try {
			attach = new Attachment();
			attach.addFile(usercode, "2S", fileName, dkey, esParams, "C", Boolean.valueOf(false));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void callAuditTrail(String documentId, String transferId, String token, String comments,
			String action, String methodName) throws Exception {
		String sCmd = "";
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		if (methodName.startsWith("cmd_")) {
			sCmd = methodName.substring(4);
		} else {
			sCmd = methodName;
		}
		String sCmdLower = sCmd.toLowerCase();
		if (checkIfOperationExists(sCmdLower)) {
			String operationName = EnumCTSAuditOperations.valueOf(sCmdLower).getOperation().toString();
			CTSAuditOperations auditOperationObj = (CTSAuditOperations) ctscService.getOperationsHmList()
					.get(operationName);

			String operationId = auditOperationObj.getStringAttribute("DKEY", "0");

			String userCode = CurrentESSession.getUserCode();

			Calendar cal = Calendar.getInstance();
			SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:MM:ss");
			String gregorianOperationTime = dateFormat.format(cal.getTime());
			String hijriOperationTime = CTSUtilities.convertDateToHijri(gregorianOperationTime);

			InetAddress ip = InetAddress.getLocalHost();
			String ipAddress = ip.getHostAddress();

			String machineName = InetAddress.getLocalHost().getHostName();

			NetworkInterface network = NetworkInterface.getByInetAddress(ip);
			byte[] mac = network.getHardwareAddress();
			StringBuilder sb = new StringBuilder();
			if (mac != null)
				for (int i = 0; i < mac.length; i++) {
					sb.append(String.format("%02X%s",
							new Object[] { Byte.valueOf(mac[i]), i < mac.length - 1 ? "-" : "" }));
				}
			String macAddress = sb.toString();
			try {
				Audit audit = new Audit(operationId, userCode, gregorianOperationTime, ipAddress, documentId,
						transferId, machineName, macAddress, token, comments, action, hijriOperationTime);
				CTSUtilities.auditTrail(audit);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	public static boolean checkIfOperationExists(String str) {
		for (EnumCTSAuditOperations me : EnumCTSAuditOperations.values()) {
			if (me.name().equalsIgnoreCase(str))
				return true;
		}
		return false;
	}
	
	 
    @GET
    @Path("/testnew")
    public String tetsttt( @Context HttpServletResponse response, @Context HttpServletRequest request) throws Exception
    {
    	 JSONObject obj=new JSONObject();
        response.setCharacterEncoding("UTF-8");
        response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
        obj.put("Status", "Response is String11qqq");
      
   		return obj.toString();
    }
      ////////////////////////////////////////////////////////////////   web services 
    
    
   
 
	
    @GET
    @Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
    @Path("/Login")
    //http://localhost:8008/es/CTSIPADUtilities/action/Login?userCode=cts2user&password=123&includeIcons=true&language=EN
    // jhalap:8080/es/CTSMobileService/action/Login?userCode=admin&password=nzY1vLjyfKJuzxwygt2Oqg==&includeIcons=true&language=EN
    public Object login(@QueryParam("UserName") String UserName, @QueryParam("Password") String Password ) throws Exception
    { 

  		String tokenId = "";
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		response.put("isSuccess", "true");
		mainObj.put("response", response);
		try {

     			CheckUserConnect.Authenticate(UserName, Password);
				ESToken token = new ESToken(UserName, -1, 20, true, null);
				tokenId = token.toString();
				mainObj.put("Token", tokenId);
			 

		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "False");
			response.put("errorDescription", "User name or password is incorrect");
		}
		return mainObj.toString();
	
    }
    @GET
   	@Path("checkTokenValidity")
	public String checkTokenValidity(@HeaderParam("Token") String Token) throws Exception {
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		try {
			usercode = validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
				return response.toString();
		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		}
		return mainObj.toString();
	}
    
    
    @GET
	@Path("getAllServiceTypes")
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
 			usercode = validate(Token, response);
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
		return mainObj.toString();
	}
	
	
    @GET
  	@Path("getAllExternalOrganizations")
  	public String getAllExternalOrganizations(@HeaderParam("Token") String Token) throws Exception {
  		DBUtil db = null;
  		JSONObject mainObj = new JSONObject();
  		JSONObject purposes = null;
  		JSONArray purposesArry = new JSONArray();
  		JSONObject response = new JSONObject();
  		mainObj.put("response", response);
  		response.put("isSuccess", "true");
  		String usercode = "";
  		try {
   			usercode = validate(Token, response);
  			if ("false".equals(response.getString("isSuccess")))
  				return response.toString();
  			JSONArray JSONArray = CTSValues.getAllExternalOrganizations();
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
  		return mainObj.toString();
  	}
  	
  	

    @GET
  	@Path("getAllPrivacies")
  	public String getAllPrivacies(@HeaderParam("Token") String Token) throws Exception {
  		DBUtil db = null;
  		JSONObject mainObj = new JSONObject();
  		JSONObject purposes = null;
  		JSONArray purposesArry = new JSONArray();
  		JSONObject response = new JSONObject();
  		mainObj.put("response", response);
  		response.put("isSuccess", "true");
  		String usercode = "";
  		try {
   			usercode = validate(Token, response);
  			if ("false".equals(response.getString("isSuccess")))
  				return response.toString();
  			JSONArray JSONArray = CTSValues.getAllPrivacies();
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
  		return mainObj.toString();
  	}
  	

    @GET
  	@Path("getAllPriorities")
  	public String getAllPriorities(@HeaderParam("Token") String Token) throws Exception {
  		DBUtil db = null;
  		JSONObject mainObj = new JSONObject();
  		JSONObject purposes = null;
  		JSONArray purposesArry = new JSONArray();
  		JSONObject response = new JSONObject();
  		mainObj.put("response", response);
  		response.put("isSuccess", "true");
  		String usercode = "";
  		try {
   			usercode = validate(Token, response);
  			if ("false".equals(response.getString("isSuccess")))
  				return response.toString();
  			JSONArray JSONArray = CTSValues.getAllPriorities();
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
  		return mainObj.toString();
  	}
 	

    @GET
  	@Path("getAllInternalOrganizations")
  	public String getAllInternalOrganizations(@HeaderParam("Token") String Token) throws Exception {
  		DBUtil db = null;
  		JSONObject mainObj = new JSONObject();
  		JSONObject purposes = null;
  		JSONArray purposesArry = new JSONArray();
  		JSONObject response = new JSONObject();
  		mainObj.put("response", response);
  		response.put("isSuccess", "true");
  		String usercode = "";
  		try {
   			usercode = validate(Token, response);
  			if ("false".equals(response.getString("isSuccess")))
  				return response.toString();
  			JSONArray JSONArray = CTSValues.getAllCsRoles();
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
  		return mainObj.toString();
  	}

    @GET
  	@Path("getAllClassificaion")
  	public String  getAllClassificaion(@HeaderParam("Token") String Token) throws Exception {
  		DBUtil db = null;
  		JSONObject mainObj = new JSONObject();
  		JSONObject purposes = null;
  		JSONArray purposesArry = new JSONArray();
  		JSONObject response = new JSONObject();
  		mainObj.put("response", response);
  		response.put("isSuccess", "true");
  		String usercode = "";
  		try {
   			usercode = validate(Token, response);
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
  		return mainObj.toString();
  	}
  	
    @GET
  	@Path("getAllMainSubject")
  	public String  getAllMainSubject(@HeaderParam("Token") String Token) throws Exception {
  		DBUtil db = null;
  		JSONObject mainObj = new JSONObject();
  		JSONObject purposes = null;
  		JSONArray purposesArry = new JSONArray();
  		JSONObject response = new JSONObject();
  		mainObj.put("response", response);
  		response.put("isSuccess", "true");
  		String usercode = "";
  		try {
   			usercode = validate(Token, response);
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
  		return mainObj.toString();
  	}

    
    @GET
  	@Path("getAllSubSubejct")
  	public String  getAllSubSubejct(@HeaderParam("Token") String Token) throws Exception {
  		DBUtil db = null;
  		JSONObject mainObj = new JSONObject();
  		JSONObject purposes = null;
  		JSONArray purposesArry = new JSONArray();
  		JSONObject response = new JSONObject();
  		mainObj.put("response", response);
  		response.put("isSuccess", "true");
  		String usercode = "";
  		try {
   			usercode = validate(Token, response);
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
  		return mainObj.toString();
  	}

    
    
    @GET
  	@Path("getAllCorrespondenceType")
  	public String  getAllCorrespondenceType(@HeaderParam("Token") String Token) throws Exception {
  		DBUtil db = null;
  		JSONObject mainObj = new JSONObject();
  		JSONObject purposes = null;
  		JSONArray purposesArry = new JSONArray();
  		JSONObject response = new JSONObject();
  		mainObj.put("response", response);
  		response.put("isSuccess", "true");
  		String usercode = "";
  		try {
   			usercode = validate(Token, response);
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
  		return mainObj.toString();
  	}

    

    
    @POST
  	@Path("createInternalCorrespondence")
    @Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
    @Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
  	public String  createInternalCorrespondence( IncomingCorrespondence incomingCorrespondence,@HeaderParam("Token") String Token,@Context HttpServletRequest request) throws Exception {
    	
    	request.setCharacterEncoding("UTF-8");
  		DBUtil db = null;
  		JSONObject mainObj = new JSONObject();
  		org.json.JSONObject jsonRet = new JSONObject();
   		JSONObject response = new JSONObject();
  		mainObj.put("response", response);
  		response.put("isSuccess", "true");
			
   		String usercode = "";
		try {
			usercode = validate(Token, response);
			if ("false".equalsIgnoreCase(response.getString("isSuccess")))
				return response.toString();
			ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
					request.getSession());
			CurrentESSession.set(ess);
			CurrentESSession.loadUserInfo(usercode);
			String count ="0";
			String linkReferenceNumber =  incomingCorrespondence.getLinkedReferenceNumber();

			if(incomingCorrespondence.getSendingEntity() == 7497 && linkReferenceNumber != null && ! linkReferenceNumber.trim().equalsIgnoreCase("") ){
				  count = getIfDocumentExistjaddi(incomingCorrespondence);
			}else{
				  count = getIfDocumentExist(incomingCorrespondence);

			}
			

			if (!count.equals("0")) {
				org.json.JSONObject jsonRet12 = new JSONObject();
				if(incomingCorrespondence.getSendingEntity() == 7497 && linkReferenceNumber != null && ! linkReferenceNumber.trim().equalsIgnoreCase("") ){
					jsonRet12.put("Status",
							clsStaticData.transKeyWord("correspondence already Replied", CurrentESSession.getPreferedUserLanguage()));
				}else{
					jsonRet12.put("Status",
							clsStaticData.transKeyWord("File already exist", CurrentESSession.getPreferedUserLanguage()));
				}
				mainObj.put("Metadata", jsonRet12);
	  			response.put("isSuccess", "false");

			}else{

				jsonRet = createInterdocumentwithoutfile(incomingCorrespondence, usercode);
				mainObj.put("Metadata", jsonRet);
			}
		} catch (Exception e) {
  			e.printStackTrace();
  			response.put("isSuccess", "false");
  			response.put("errorDescription", "Error occured when trying to Retrieve Data");
  		} finally {
  			DBUtil.close(db);
  		}
  		return mainObj.toString();
  	}
    
    

     
    
    public JSONObject createdocumentwithoutfile(IncomingCorrespondence incomingCorrespondence,String usercode  ) throws Exception {
    	//	String token = getParamS("token", "");
    		String documentCategory ="Incoming";
    		org.json.JSONObject jsonRet = null;
     		try {
    			jsonRet = new org.json.JSONObject();
    			 
    				
    				List<ESDocParams> lstuploadedfiles = new ArrayList();
    				Configuration conf = CTSConfig.getConfigurationForAuser(new HashtableParams(),
    						usercode);
    				String itemtablebame = conf.getNode(documentCategory).getAttributes().getString("DETAILS_TABLE", "OTHERS");
    				String folderView = conf.getNode(documentCategory).getAttributes().getString("folderView", "CSFOLDER");
    				if ((itemtablebame == null) || (itemtablebame.length() == 0)) {
    					itemtablebame = "OTHERS";
    				}
    				CTSCService service = (CTSCService) clsStaticData.getService("ctsc");
    				ESURI dest = URISolver.resolve(ESDB.toURI(service.getDBName(), itemtablebame, ""));
    				HashMap<String, Object> htfolderdata = new HashMap();
    				htfolderdata.put("TYPE", documentCategory);
     				
    				int roleId = incomingCorrespondence.getReceivingEntity();
    				RoleAPI rapi = new RoleAPI(roleId);
    				String roleName = String.valueOf(rapi.getRole().getRoleName());
    				
    				int sendroleId = incomingCorrespondence.getSendingEntity();
    				  rapi = new RoleAPI(sendroleId);
    				String sendroleName = String.valueOf(rapi.getRole().getRoleName());
    				
    				
    				if ((roleName != null) && (roleName.length() > 0)) {
    					if (documentCategory.equalsIgnoreCase("incoming")) {
    						htfolderdata.put("TARGET_NAME", roleName);
    						htfolderdata.put("TARGET", roleId);
    						htfolderdata.put("SOURCE_NAME", incomingCorrespondence.getSendingEntity());
    						htfolderdata.put("SOURCE", incomingCorrespondence.getSendingEntity());
    					}  
    					Calendar cal = Calendar.getInstance();
    					SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    					String gregorianDate = dateFormat.format(cal.getTime());
    					String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
    					htfolderdata.put("CREATION_DATE", gregorianDate);
    					htfolderdata.put("CREATION_DATE_HIJRI", hijriDate);
    					
    					// Set the service type by default to "KHITAB"
    					htfolderdata.put("LABEL",incomingCorrespondence.getSubject());
    					htfolderdata.put("BODY",incomingCorrespondence.getBody());
    					htfolderdata.put("SERVICE_TYPE",incomingCorrespondence.getServiceType());
    					String version = incomingCorrespondence.getVersionNumber();
    					String ex_ref= incomingCorrespondence.getExternal_Reference_Number();
    					if( ex_ref != null && !ex_ref.trim().equalsIgnoreCase("") && version != null && !version.trim().equalsIgnoreCase("")){
    						ex_ref +="/"+version;
    					}
    					htfolderdata.put("EXTERNAL_REFERENCE",ex_ref);
    					htfolderdata.put("EXTERNAL_REF_DATE",incomingCorrespondence.getExternal_reference_date_greg());
    					htfolderdata.put("EXTERNAL_REF_DATE_HIJRI",incomingCorrespondence.getExternal_reference_date_hijri());
    					htfolderdata.put("PRIVACY",incomingCorrespondence.getPrivacy());
    					htfolderdata.put("Priority",incomingCorrespondence.getPriority());
    					htfolderdata.put("CLASSIFICATION",incomingCorrespondence.getClassification());
    					if(incomingCorrespondence.getNumberOfAttachment()==null)
    					{
    						htfolderdata.put("ATTACHMENT_DESCRIPTION","");
    						
    					}
    					else
    					{
    						htfolderdata.put("ATTACHMENT_DESCRIPTION",incomingCorrespondence.getNumberOfAttachment());
    						
    					}
    					if(incomingCorrespondence.getNote()==null)
    					{
    						htfolderdata.put("NOTE","");
    					}
    					else
    					{
    						htfolderdata.put("NOTE",incomingCorrespondence.getNote());
    					}
    					htfolderdata.put("NATIONAL_ID",incomingCorrespondence.getIdentityNumber());
    					if(incomingCorrespondence.getPhoneNumber()==null)
    					{
    						htfolderdata.put("PHONE_NUMBER","");
    					}
    					else
    					{
    						htfolderdata.put("PHONE_NUMBER",incomingCorrespondence.getPhoneNumber());
    					}
    					htfolderdata.put("MAIN_SUBJECT",incomingCorrespondence.getMainSubject());
    					htfolderdata.put("SUB_SUBJECT",incomingCorrespondence.getSubSubject());
    					
    					String linkReferenceNumber =  incomingCorrespondence.getLinkedReferenceNumber();
    					if(incomingCorrespondence.getAttachments() != null &&  !incomingCorrespondence.getAttachments().isEmpty()){
    						for(int  i=0 ;  i<  incomingCorrespondence.getAttachments().size() ;i++){
    							es.rest.IncomingCorrespondence.Attachment attachment	  =  incomingCorrespondence.getAttachments().get(i);
    							String property = "java.io.tmpdir";
    							String tempDir = System.getProperty(property);
    							File dir = new File(tempDir);
    							String str=URLEncoder.encode( attachment.getFileName(), "utf-8") ; 
    							File filename = File.createTempFile(attachment.getFileName().substring(0, attachment.getFileName().lastIndexOf(".")),".pdf", dir);
    							FileOutputStream fos = new FileOutputStream(filename); //change path of image according to you
    							byte  byteArray[]  = decodeImageByte(attachment.getContent());
    							fos.write(byteArray);
    							fos.flush();
    							fos.close();
    							ESDocParams esParams = new ESDocParams(filename);
    							esParams.setDocName(attachment.getFileName());
    							lstuploadedfiles.add(esParams);
    							filename.deleteOnExit();
    						}
    					}
    					
    					
    					
    					Correspondence c = new Correspondence(htfolderdata);
    					String transferid = c.createDraftFromWebService(usercode, "258",dest, htfolderdata,
    							(ESDocParams[]) lstuploadedfiles.toArray(new ESDocParams[lstuploadedfiles.size()]), "", "",linkReferenceNumber,false,null);
    					FolderTransfer foldTrans = new FolderTransfer().getFolderTransferFromDoc(c.getId());
    					String refNumber = foldTrans.getStringAttribute("REFERENCE_NUMBER", "");
//    				jsonRet.put("FolderId", String.valueOf(c.getId()));
//    				jsonRet.put("TransferId", String.valueOf(transferid));
//    				jsonRet.put("FolderView", folderView);
    				jsonRet.put("reference_number",refNumber);

//    				CTSConnectorActions.callAuditTrail(String.valueOf(c.getId()), transferid, "", "", "CREATECORRESPONDENCE",
//    						"createcorrespondence");
    			}
    		
    		} catch (Exception e) {
    			e.printStackTrace();
    			jsonRet.put("Error", e.getMessage());
    			throw e;
    		}
    		//processJsonO(jsonRet);
			return jsonRet;

    }
    
    public JSONObject createInterdocumentwithoutfile(IncomingCorrespondence incomingCorrespondence,String usercode  ) throws Exception {
    	//	String token = getParamS("token", "");
    		String documentCategory ="Internal";
    		org.json.JSONObject jsonRet = null;
     		try {
    			jsonRet = new org.json.JSONObject();
    			 
    				
    				List<ESDocParams> lstuploadedfiles = new ArrayList();
    				Configuration conf = CTSConfig.getConfigurationForAuser(new HashtableParams(),
    						usercode);
    				String itemtablebame = conf.getNode(documentCategory).getAttributes().getString("DETAILS_TABLE", "OTHERS");
    				String folderView = conf.getNode(documentCategory).getAttributes().getString("folderView", "CSFOLDER");
    				if ((itemtablebame == null) || (itemtablebame.length() == 0)) {
    					itemtablebame = "OTHERS";
    				}
    				CTSCService service = (CTSCService) clsStaticData.getService("ctsc");
    				ESURI dest = URISolver.resolve(ESDB.toURI(service.getDBName(), itemtablebame, ""));
    				HashMap<String, Object> htfolderdata = new HashMap();
    				htfolderdata.put("TYPE", documentCategory);
     				
    				int roleId = incomingCorrespondence.getReceivingEntity();
    				RoleAPI rapi = new RoleAPI(roleId);
    				String roleName = String.valueOf(rapi.getRole().getRoleName());
    				
    				int sendroleId = incomingCorrespondence.getSendingEntity();
    				rapi = new RoleAPI(sendroleId);
    				String sendroleName = String.valueOf(rapi.getRole().getRoleName());
    				
    				
    				if ((roleName != null) && (roleName.length() > 0)) {
     						htfolderdata.put("TARGET_NAME", roleName);
    						htfolderdata.put("TARGET", roleId);
    						htfolderdata.put("SOURCE_NAME", sendroleName);
    						htfolderdata.put("SOURCE", sendroleId);
    					  
    					Calendar cal = Calendar.getInstance();
    					SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    					String gregorianDate = dateFormat.format(cal.getTime());
    					String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
    					htfolderdata.put("CREATION_DATE", gregorianDate);
    					htfolderdata.put("CREATION_DATE_HIJRI", hijriDate);
    					
    					// Set the service type by default to "KHITAB"
    					htfolderdata.put("LABEL",incomingCorrespondence.getSubject());
    					htfolderdata.put("BODY",incomingCorrespondence.getBody());
    					htfolderdata.put("SERVICE_TYPE",incomingCorrespondence.getServiceType());
    					String version = incomingCorrespondence.getVersionNumber();
    					String ex_ref= incomingCorrespondence.getExternal_Reference_Number();
    					if( ex_ref != null && !ex_ref.trim().equalsIgnoreCase("") && version != null && !version.trim().equalsIgnoreCase("")){
    						ex_ref +="/"+version;
    					}
//    					htfolderdata.put("EXTERNAL_REFERENCE",ex_ref);
//    					htfolderdata.put("EXTERNAL_REF_DATE",incomingCorrespondence.getExternal_reference_date_greg());
//    					htfolderdata.put("EXTERNAL_REF_DATE_HIJRI",incomingCorrespondence.getExternal_reference_date_hijri());
    					htfolderdata.put("PRIVACY",incomingCorrespondence.getPrivacy());
    					htfolderdata.put("Priority",incomingCorrespondence.getPriority());
    					htfolderdata.put("CLASSIFICATION",incomingCorrespondence.getClassification());
    					if(incomingCorrespondence.getNumberOfAttachment()==null)
    					{
    						htfolderdata.put("ATTACHMENT_DESCRIPTION","");
    						
    					}
    					else
    					{
    						htfolderdata.put("ATTACHMENT_DESCRIPTION",incomingCorrespondence.getNumberOfAttachment());
    						
    					}
    					if(incomingCorrespondence.getNote()==null)
    					{
    						htfolderdata.put("NOTE","");
    					}
    					else
    					{
    						htfolderdata.put("NOTE",incomingCorrespondence.getNote());
    					}
    					htfolderdata.put("NATIONAL_ID",incomingCorrespondence.getIdentityNumber());
    					if(incomingCorrespondence.getPhoneNumber()==null)
    					{
    						htfolderdata.put("PHONE_NUMBER","");
    					}
    					else
    					{
    						htfolderdata.put("PHONE_NUMBER",incomingCorrespondence.getPhoneNumber());
    					}
    					htfolderdata.put("MAIN_SUBJECT",incomingCorrespondence.getMainSubject());
    					htfolderdata.put("SUB_SUBJECT",incomingCorrespondence.getSubSubject());
    					
    					String linkReferenceNumber =  incomingCorrespondence.getLinkedReferenceNumber();
    					if(incomingCorrespondence.getAttachments() != null &&  !incomingCorrespondence.getAttachments().isEmpty()){
    						for(int  i=0 ;  i<  incomingCorrespondence.getAttachments().size() ;i++){
    							es.rest.IncomingCorrespondence.Attachment attachment	  =  incomingCorrespondence.getAttachments().get(i);
    							String property = "java.io.tmpdir";
    							String tempDir = System.getProperty(property);
    							File dir = new File(tempDir);
    							String str=URLEncoder.encode( attachment.getFileName(), "utf-8") ; 
    							File filename = File.createTempFile(attachment.getFileName().substring(0, attachment.getFileName().lastIndexOf(".")),".pdf", dir);
    							FileOutputStream fos = new FileOutputStream(filename); //change path of image according to you
    							byte  byteArray[]  = decodeImageByte(attachment.getContent());
    							fos.write(byteArray);
    							fos.flush();
    							fos.close();
    							ESDocParams esParams = new ESDocParams(filename);
    							esParams.setDocName(attachment.getFileName());
    							lstuploadedfiles.add(esParams);
    							filename.deleteOnExit();
    						}
    					}
    					
    					
    					
    					Correspondence c = new Correspondence(htfolderdata);
    					String transferid = c.createInternalDraftFromWebService(usercode,  sendroleName ,roleName,dest, htfolderdata,
    							(ESDocParams[]) lstuploadedfiles.toArray(new ESDocParams[lstuploadedfiles.size()]), "", "",linkReferenceNumber);
    					FolderTransfer foldTrans = new FolderTransfer().getFolderTransferFromDoc(c.getId());
    					String refNumber = foldTrans.getStringAttribute("REFERENCE_NUMBER", "");
//    				jsonRet.put("FolderId", String.valueOf(c.getId()));
//    				jsonRet.put("TransferId", String.valueOf(transferid));
//    				jsonRet.put("FolderView", folderView);
    				jsonRet.put("reference_number",refNumber);

//    				CTSConnectorActions.callAuditTrail(String.valueOf(c.getId()), transferid, "", "", "CREATECORRESPONDENCE",
//    						"createcorrespondence");
    			}
    		
    		} catch (Exception e) {
    			e.printStackTrace();
    			jsonRet.put("Error", e.getMessage());
    			throw e;
    		}
    		//processJsonO(jsonRet);
			return jsonRet;

    }
    
    private  void writeToFile(String pFilename, StringBuffer  string)
	        throws IOException {

	    String property = "java.io.tmpdir";
	    String tempDir = System.getProperty(property);
	    File dir = new File(tempDir);
	    File filename = File.createTempFile(pFilename, ".tmp", dir);
	    FileWriter fileWriter = new FileWriter(filename.getName(), true);
	    System.out.println(filename.getAbsolutePath());
	    System.out.println(dir.getAbsolutePath());
 	    System.out.println(filename.getName());
	    BufferedWriter bw = new BufferedWriter(fileWriter);
	    bw.write(string.toString());
	    bw.close();
	    filename.deleteOnExit();
	    
	}
    
    public String getIfDocumentExist(IncomingCorrespondence incomingCorrespondence)
		    throws Exception
	{
		DBUtil db = null;
		ResultSet rs = null;
		String ExtRefNb = incomingCorrespondence.getExternal_Reference_Number();
		Integer source = incomingCorrespondence.getSendingEntity();
		String ExtRefDateHijri = incomingCorrespondence.getExternal_reference_date_hijri();
		String count = "";
		try {
			
			db = new DBUtil("CTS");
			JSONArray metadataArray = new JSONArray();
			String version = incomingCorrespondence.getVersionNumber();
			String ex_ref= incomingCorrespondence.getExternal_Reference_Number();
			if( ex_ref != null && !ex_ref.trim().equalsIgnoreCase("") && version != null && !version.trim().equalsIgnoreCase("")){
				ExtRefNb= 	ex_ref +"/"+version;
			}
			String sqlQuery = "select count(1) cnt from csfolder c where  c.EXTERNAL_REFERENCE ='" + ExtRefNb
					+ "' and c.SOURCE='" + source + "' and c.EXTERNAL_REF_DATE_HIJRI='" + ExtRefDateHijri + "'";
			rs = db.execQuery(sqlQuery);
			while (rs.next()) {
				count = rs.getString("cnt");
			}

		} catch (Exception e) {
			throw e;
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}

		return count;
	}
    
    public String getIfDocumentExistjaddi(IncomingCorrespondence incomingCorrespondence)
		    throws Exception
	{
		DBUtil db = null;
		ResultSet rs = null;
		String ExtRefNb = incomingCorrespondence.getExternal_Reference_Number();
		Integer source = incomingCorrespondence.getSendingEntity();
		String ExtRefDateHijri = incomingCorrespondence.getExternal_reference_date_hijri();
		String linkReferenceNumber =  incomingCorrespondence.getLinkedReferenceNumber();

		String count = "";
		try {
			
			db = new DBUtil("CTS");
			JSONArray metadataArray = new JSONArray();
			String version = incomingCorrespondence.getVersionNumber();
			String ex_ref= incomingCorrespondence.getExternal_Reference_Number();
			if( ex_ref != null && !ex_ref.trim().equalsIgnoreCase("") && version != null && !version.trim().equalsIgnoreCase("")){
				ExtRefNb= 	ex_ref +"/"+version;
			}
			String sqlQuery = "select count(1) cnt from csfolder c JOIN CTS_FOLDER_LINK  L  ON L.Folder_Id =c.Dkey"
					+ " JOIN csfolder  f  ON L.Linked_Folder_Id =F.Dkey  where  f.REFERENCE_NUMBER = '" + linkReferenceNumber + "' AND   f.TYPE = 'Outgoing' and   c.EXTERNAL_REFERENCE ='" + ExtRefNb
					+ "' and c.SOURCE='" + source + "' and c.EXTERNAL_REF_DATE_HIJRI='" + ExtRefDateHijri + "'";
			rs = db.execQuery(sqlQuery);
			while (rs.next()) {
				count = rs.getString("cnt");
			}

		} catch (Exception e) {
			throw e;
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}

		return count;
	}
    
    public static  String GetFodlerID(String  referenceNumber )
   	{

   		DBUtil db = null;
   		String FodlerID = "";
   		ResultSet res = null;

   		try {
   			db = new DBUtil("CTS");
   			try {
   				res = db.execQuery("SELECT DKEY  ,REFERENCE_NUMBER   from CSFOLDER_AUTOCOMPLETE WHERE REFERENCE_NUMBER = '" + referenceNumber
   						+ "' and TYPE = 'Outgoing' ");
   			} catch (Exception e) {
   				// TODO Auto-generated catch block
   				e.printStackTrace();
   			}
   			String lastestDkey = "";
   			while (res.next()) {
   				FodlerID = res.getString("dkey");
   			}

   		} catch (SQLException e) {
   			e.printStackTrace();
   		} finally {
   			DBUtil.closeRS(res);
   			DBUtil.close(db);
   		}
   		return FodlerID;
   	}  
    
    
    @POST
   	@Path("createIncomingCorrespondenceNew")
	@Consumes(MediaType.MULTIPART_FORM_DATA)
     @Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
   	public String  createIncomingCorrespondenceNew( IncomingCorrespondence incomingCorrespondence,@HeaderParam("Token") String Token,@Context HttpServletRequest request) throws Exception {
     
     	request.setCharacterEncoding("UTF-8");
   		DBUtil db = null;
   		JSONObject mainObj = new JSONObject();
   		org.json.JSONObject jsonRet = new JSONObject();
    		JSONObject response = new JSONObject();
   		mainObj.put("response", response);
   		response.put("isSuccess", "true");
 			
    		String usercode = "";
 		try {
 			usercode = validate(Token, response);
 			if ("false".equalsIgnoreCase(response.getString("isSuccess")))
 				return response.toString();
 			ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
 					request.getSession());
 			CurrentESSession.set(ess);
 			CurrentESSession.loadUserInfo(usercode);
 			String count ="0";
 			String linkReferenceNumber =  incomingCorrespondence.getLinkedReferenceNumber();

 			if(incomingCorrespondence.getSendingEntity() == 7497 && linkReferenceNumber != null && ! linkReferenceNumber.trim().equalsIgnoreCase("") ){
 				  count = getIfDocumentExistjaddi(incomingCorrespondence);
 			}else{
 				  count = getIfDocumentExist(incomingCorrespondence);

 			}
 			

 			if (!count.equals("0")) {
 				org.json.JSONObject jsonRet12 = new JSONObject();
 				if(incomingCorrespondence.getSendingEntity() == 7497 && linkReferenceNumber != null && ! linkReferenceNumber.trim().equalsIgnoreCase("") ){
 					jsonRet12.put("Status",
 							clsStaticData.transKeyWord("correspondence already Replied", CurrentESSession.getPreferedUserLanguage()));
 				}else{
 					jsonRet12.put("Status",
 							clsStaticData.transKeyWord("File already exist", CurrentESSession.getPreferedUserLanguage()));
 				}
 				mainObj.put("Metadata", jsonRet12);
 	  			response.put("isSuccess", "false");

 			}else{

 				jsonRet = createdocumentwithoutfile(incomingCorrespondence, usercode);
 				mainObj.put("Metadata", jsonRet);
 			}
 		} catch (Exception e) {
   			e.printStackTrace();
   			response.put("isSuccess", "false");
   			response.put("errorDescription", "Error occured when trying to Retrieve Data");
   		} finally {
   			DBUtil.close(db);
   		}
   		return mainObj.toString();
   	}
    
    
    static byte[] decodeImageByte(String image) throws IOException
	  {
		  BASE64Decoder decoder = new BASE64Decoder();
		  return decoder.decodeBuffer(image);
	  }
     
     

}
