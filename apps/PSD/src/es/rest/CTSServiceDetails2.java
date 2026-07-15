package es.rest;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Vector;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;

import org.apache.commons.io.FileUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.jersey.core.header.FormDataContentDisposition;
import com.sun.jersey.multipart.BodyPartEntity;
import com.sun.jersey.multipart.FormDataBodyPart;
import com.sun.jersey.multipart.FormDataMultiPart;
import com.sun.jersey.multipart.FormDataParam;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.token.es.ESToken;
import es.cls.core.tools.Base64String;
import es.cls.core.tools.HexString;
import es.cls.ctsc.bam.Audit;
import es.cls.ctsc.bam.EnumCTSAuditOperations;
import es.cls.ctsc.objects.CTSAuditOperations;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.objects.model.CTSValues;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocRecord;
import es.cls.services.CTSCService;
import es.ipadCts.attachment.GetAttachment;
import es.ipadCts.attachment.attachmentBO.GetAttachmentVO;

/**
 * 
 * @author rbe
 * @CTSService:Authenticate
 *
 */

@Path("CTSServiceDetails2")
public class CTSServiceDetails2 {

	private IncomingCorrespondence meta;

	@GET
	@Path("SearchDocument")
	public String SearchDocument(@HeaderParam("Token") String Token,
			@QueryParam("ReferenceNumber") String referenceNumber) throws Exception {
		DBUtil db = null;
		ResultSet rs = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String folder_Id = "";
		String usercode = "";
		CTSCService ctscService = null;

		try {
			usercode = validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
				return response.toString();

			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String dportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
 			folder_Id = GetFodlerID(usercode, referenceNumber);

			db = new DBUtil("CTS");
			JSONArray metadataArray = new JSONArray();
			String sqlQuery = " select  f .Dkey,f .Reference_Number,f .Creation_Date,f .Creation_Date_Hijri,f .External_Reference,"
					+ "f .External_Ref_Date, f .External_Ref_Date_Hijri,f .Source ,CASE TYPE WHEN 'Incoming' THEN "
					+ " (select Cts_Ext_Organization.Org_Name_Ar from  CTS_EXT_ORGANIZATION where dkey = f.Source  ) "
					+ "ELSE (select R.Description_Ar  from " + dportal
					+ ".Csrole r where r.dkey = f.Source  ) END   as Source_ar "
					+ ",Target, CASE TYPE WHEN 'Outgoing' THEN  (select Cts_Ext_Organization.Org_Name_Ar from CTS_EXT_ORGANIZATION "
					+ "where dkey = f.Target  )   ELSE (select R.Description_Ar  from " + dportal+ ".Csrole r where r.dkey = f.Target  ) END "
					+ "   as Target_ar,  decode(type, 'Incoming', 'وارد', 'Internal', 'داخلي', 'Outgoing', 'صادر') as TYPE_NAME_AR,f.Privacy ,"
					+ " pri.PRIVACY_NAME_AR  ,f.Priority, pro.PRIORITY_NAME_AR,(select count(t.dkey) from Cts_Attachment t"
					+ " where tag<>'99S' and  T.Folder_Id = f.dkey) AS Cts_Attachment, f.Folder_Duedate,f.Label,f.Registered_By,"
					+ "f.Phone_Number,f.National_Id from Csfolder    f join    Cts_Privacy    pri  on "
					+ " pri.dkey= F.Privacy   join    Cts_Transfer_Priority    pro  on  pro.dkey= F.Priority  "
					+ " where f.dkey='" + folder_Id + "'";

			rs = db.execQuery(sqlQuery);
			while (rs.next()) {
				JSONObject metadata = new JSONObject();
				metadata.put("dkey", rs.getString("dkey"));
				metadata.put("reference_number", rs.getString("reference_number"));
				metadata.put("creation_date", rs.getString("creation_date"));
				metadata.put("creation_date_hijri", rs.getString("creation_date_hijri"));
				metadata.put("external_reference", rs.getString("external_reference"));
				metadata.put("external_ref_date", rs.getString("external_ref_date"));
				metadata.put("external_ref_date_hijri", rs.getString("external_ref_date_hijri"));
				metadata.put("source", rs.getString("source"));
				metadata.put("source_ar", rs.getString("source_ar"));
				metadata.put("target", rs.getString("target"));
				metadata.put("target_ar", rs.getString("target_ar"));
				metadata.put("type_name_ar", rs.getString("type_name_ar"));
				metadata.put("privacy", rs.getString("privacy"));
				metadata.put("privacy_name_ar", rs.getString("privacy_name_ar"));
				metadata.put("priority", rs.getString("priority"));
				metadata.put("priority_name_ar", rs.getString("priority_name_ar"));
				metadata.put("cts_attachment", rs.getString("cts_attachment"));
				metadata.put("folder_duedate", rs.getString("folder_duedate"));
				metadata.put("subject", rs.getString("label"));
				metadata.put("registered_by", rs.getString("registered_by"));
				metadata.put("phone_number", rs.getString("phone_number"));
				metadata.put("national_id", rs.getString("national_id"));
				metadataArray.put(metadata);

			}
			if (metadataArray.length() == 0) {
				response.put("isSuccess", "false");
				response.put("errorDescription", " NO data");
			} else {
				mainObj.put("Metadata", metadataArray);
			}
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
	public String getVisualTracking(@HeaderParam("Token") String Token,
			@QueryParam("ReferenceNumber") String referenceNumber) throws Exception {
		DBUtil db = null;
		ResultSet rs = null;
		JSONObject parentObj = new JSONObject();
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		JSONObject metadata = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		String folder_Id = "";

		try {
			usercode = validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				return response.toString();
			}
			db = new DBUtil("CTS");
			folder_Id = GetFodlerID(usercode, referenceNumber);

			String Query = "select t.folder_id,t.TRANSFER_ID,t.TRANSFER_FROM_DEPT,t.TRANSFER_TO_DEPT,t.transfer_from_dept_ar,t.transfer_to_dept_ar,t.transfer_date,t.transfer_note,t.parent_transfer  from (select * from cts_folder_transfer where  folder_id = '"
					+ folder_Id
					+ "')t CONNECT BY PRIOR TRANSFER_ID = parent_transfer  START WITH parent_transfer IS NULL";
			rs = db.execQuery(Query);
			if (rs.next()) {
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
			} else {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Transfers Not Found");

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
	public String getAttachment(@HeaderParam("Token") String Token,
			@QueryParam("ReferenceNumber") String referenceNumber) throws Exception {
		DBUtil db = null;
		JSONArray Attachmnet = new JSONArray();
		JSONObject att = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String folder_Id = "";
		String usercode = "";
		try {
			usercode = validate(Token, response);
			if ("false".equals(response.getString("isSuccess")))
				return response.toString();
			db = new DBUtil("CTS");
			folder_Id = GetFodlerID(usercode, referenceNumber);

			String sql = "SELECT DKEY FROM CTS_ATTACHMENT    where folder_id = '" + folder_Id + "'";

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
	public String tetsttt(@Context HttpServletResponse response, @Context HttpServletRequest request) throws Exception {
		JSONObject obj = new JSONObject();
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		obj.put("Status", "Response is String11qqq");

		return obj.toString();
	}
	//////////////////////////////////////////////////////////////// web
	//////////////////////////////////////////////////////////////// services

	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/Login")
	// http://localhost:8008/es/CTSIPADUtilities/action/Login?userCode=cts2user&password=123&includeIcons=true&language=EN
	// jhalap:8080/es/CTSMobileService/action/Login?userCode=admin&password=nzY1vLjyfKJuzxwygt2Oqg==&includeIcons=true&language=EN
	public Object login(@QueryParam("UserName") String UserName, @QueryParam("Password") String Password)
			throws Exception {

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
	public String getAllExternalOrganizations(@HeaderParam("Token") String Token, @QueryParam("Branch") String branch)
			throws Exception {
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
	public String getAllInternalOrganizations(@HeaderParam("Token") String Token, @QueryParam("Branch") String branch)
			throws Exception {
		DBUtil db = null;
		ResultSet res = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		JSONArray metadataArray = new JSONArray();
		CTSCService ctscService = null;

		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		try {
			usercode = validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				return response.toString();
			}
			db = new DBUtil("CTS");
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String dportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();

			String Query = "SELECT RO.ROLE_NAME , RO.ROLE_ID , RO.PARENT_ROLE , RO.PARENT_ROLE_ID , RO.ROLENAME_AR  ,  NVL(RO3.NODES , 0)NODES FROM CTS_ROLE_ORG_LAN RO  LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3  ON(RO3.ROLE_NAME = RO.ROLE_NAME)    join  " + dportal+ ".Csrole r  on   r.name =RO.ROLE_NAME    WHERE R.Branch_Id ="+branch+" ORDER BY RO.ROLE_ID";

			res = db.execQuery(Query);
			if (res.next()) {
				while (res.next()) {
					JSONObject metadata = new JSONObject();
					metadata.put("ROLE_ID", res.getString("ROLE_ID"));
					metadata.put("ROLE_NAME", res.getString("ROLE_NAME"));
					metadata.put("PARENT_ROLE", res.getString("PARENT_ROLE"));
					metadata.put("PARENT_ROLE_ID", res.getString("PARENT_ROLE_ID"));
					metadata.put("ROLENAME_AR", res.getString("ROLENAME_AR"));
					metadata.put("NODES", res.getString("NODES"));
					metadataArray.put(metadata);
 

				}
			} else {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Roles Not Found");

			}
			mainObj.put("Metadata", metadataArray);
		} catch (Exception e) {
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		return mainObj.toString();
	}

	@GET
	@Path("getAllInternalEmployees")
	public String getAllInternalEmployees(@HeaderParam("Token") String Token, @QueryParam("Branch") String branch)
			throws Exception {
		DBUtil db = null;
		ResultSet res = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		JSONArray metadataArray = new JSONArray();

		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String usercode = "";
		CTSCService ctscService = null;

		try {
			usercode = validate(Token, response);
			if ("false".equals(response.getString("isSuccess"))) {
				return response.toString();
			}
			db = new DBUtil("CTS");
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String dportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			String Query = " select Distinct(u.dkey),concat(U.Firstname_Ar,U.Lastname_Ar) as name_ar ,concat(U.Firstname,U.Lastname) as name,U.Email,U.Phonenbr    from  " + dportal+ ".Csrole   r   join " + dportal+ ".Csuserroles ur on Ur.Rolekey=r.dkey join " + dportal+ ".Csuser u on Ur.Userkey=u.dkey  where  r.Branch_Id=1";

			res = db.execQuery(Query);
			if (res.next()) {
				while (res.next()) {
					JSONObject metadata = new JSONObject();
					metadata.put("name_ar", res.getString("name_ar"));
					metadata.put("name", res.getString("name"));
					metadata.put("Email", res.getString("Email"));
					metadata.put("Phonenbr", res.getString("Phonenbr"));
  					metadataArray.put(metadata);
 

				}
			} else {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Emplyees Not Found");

			}
			mainObj.put("Metadata", metadataArray);
		} catch (Exception e) {
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		return mainObj.toString();
	}

	@GET
	@Path("getAllClassificaion")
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

	@GET
	@Path("VisualTracking")
	public String VisualTracking(@HeaderParam("Token") String Token,
			@QueryParam("ReferenceNumber") String ReferenceNumber) throws Exception {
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

	public static String getRolesNames(String usercode) {
		String rolesnames = "";

		try {

			UserAPI uapi = new UserAPI(usercode);
			Vector<RoleAPI> vroles = uapi.getRoles();
			if (vroles.size() > 0) {
				for (int i = 0; i < vroles.size(); i++) {
					if (i == 0) {
						rolesnames = "'" + ((RoleAPI) vroles.get(i)).getRole().getRoleName() + "'";
					} else {
						rolesnames = rolesnames + ",'" + ((RoleAPI) vroles.get(i)).getRole().getRoleName() + "'";
					}
				}
			} else {
				rolesnames = "''";
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return rolesnames;
	}

	public static String GetFodlerID(String usercode, String referenceNumber) {

		DBUtil db = null;
		String FodlerID = "";
		ResultSet res = null;

		try {
			db = new DBUtil("CTS");

			String roles = getRolesNames(usercode);
			String query = "select distinct(f.dkey) from Cts_Transfer t join  Csfolder f  on f.dkey= t.folder_id  where      F.Reference_Number = '"
					+ referenceNumber + "' and (t.TRANSFER_TO_DEPT in(" + roles + ") or t.TRANSFER_FROM_DEPT IN ("
					+ roles + ")) ";
			res = db.execQuery(query);

			while (res.next()) {
				FodlerID = res.getString("dkey");
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		return FodlerID;
	}
	
	
	@POST
	@Path("/recieveAttachmentFiles")
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	@Produces(MediaType.APPLICATION_JSON)
	public String recieveAttachmentFiles(
			@FormDataParam("file") InputStream uploadedInputStream,
			@FormDataParam("file") FormDataContentDisposition fileDetails) {

	   String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
	   String uploadedFileLocation = url + fileDetails.getFileName();
	   System.out.println("uploadedFileLocation   :   "+uploadedFileLocation);

	   try {
		   OutputStream out = new FileOutputStream(new File(uploadedFileLocation));
		   int read = 0;
		   byte[] bytes = new byte[1024];

		   out = new FileOutputStream(new File(uploadedFileLocation));
		   while ((read = uploadedInputStream.read(bytes)) != -1) {
			  out.write(bytes, 0, read);
		   }
		   System.out.println("File uploaded to : " + uploadedFileLocation);
		   out.flush();
		   out.close();
		} catch (IOException e) {
		   e.printStackTrace();
		}

	   Gson gson = new GsonBuilder().disableHtmlEscaping().create();
	   
 
 	   
	   return gson.toJson(uploadedFileLocation);
	}
	@POST
	@Path("/recieveAttachmentFilesone")
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	@Produces(MediaType.APPLICATION_JSON)
	public String recieveAttachmentFilesone(
			@FormDataParam("files") List<FormDataBodyPart> bodyParts,
			@FormDataParam("files")  List<FormDataContentDisposition> fileDispositions) {

	   String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
//	   String uploadedFileLocation = url + fileDetails.getFileName();
//	   System.out.println("uploadedFileLocation   :   "+uploadedFileLocation);
		StringBuffer fileDetails = new StringBuffer("");

	   try {
		 
			for (int i = 0; i < bodyParts.size(); i++) {
				/*
				 * Casting FormDataBodyPart to BodyPartEntity, which can give us
				 * InputStream for uploaded file
				 */
				BodyPartEntity bodyPartEntity = (BodyPartEntity) bodyParts.get(i).getEntity();
				String fileName = bodyParts.get(i).getContentDisposition().getFileName();

				saveFile(bodyPartEntity.getInputStream(), fileName);

			//	fileDetails.append(" File saved at /Volumes/Drive2/temp/file/" + fileName);
			}

 		   
		} catch (Exception e) {
		   e.printStackTrace();
		}

	   Gson gson = new GsonBuilder().disableHtmlEscaping().create();
	   
 
 	   
	   return gson.toJson( "");
	}
	
	
	@POST
	@Path("/recieveAttachmentFilesTwo")
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	@Produces(MediaType.APPLICATION_JSON)
	public String recieveAttachmentFilesTwo(
			@FormDataParam("files") List<FormDataMultiPart > bodyParts,
			@FormDataParam("files")  List<FormDataContentDisposition> fileDispositions) {

	   String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
//	   String uploadedFileLocation = url + fileDetails.getFileName();
//	   System.out.println("uploadedFileLocation   :   "+uploadedFileLocation);
		StringBuffer fileDetails = new StringBuffer("");

	   try { 
		   
		   
	   } catch (Exception e) {
		   e.printStackTrace();
		}

	   Gson gson = new GsonBuilder().disableHtmlEscaping().create();
	   
 
 	   
	   return gson.toJson( "");
	}
	
//	@POST
//	@Path("/recieveAttachmentFilesThree")
//	@Consumes(MediaType.MULTIPART_FORM_DATA)
//	@Produces(MediaType.APPLICATION_JSON)
//	public String recieveAttachmentFilesThree(@FormDataParam("IncomingCorrespondence")  IncomingCorrespondence  part,
//			@FormDataParam("files") List<FormDataBodyPart> bodyParts,
//			@FormDataParam("files")  List<FormDataContentDisposition> fileDispositions) {
//
//	   String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
////	   String uploadedFileLocation = url + fileDetails.getFileName();
////	   System.out.println("uploadedFileLocation   :   "+uploadedFileLocation);
//		StringBuffer fileDetails = new StringBuffer("");
//
//	   try {
// 		   
//			for (int i = 0; i < bodyParts.size(); i++) {
//				/*
//				 * Casting FormDataBodyPart to BodyPartEntity, which can give us
//				 * InputStream for uploaded file
//				 */
//				String fileName = bodyParts.get(i).getContentDisposition().getFileName();
//
//				String uploadedFileLocation = url + fileName;
//				   System.out.println("uploadedFileLocation   :   "+uploadedFileLocation);
//				 
//				BodyPartEntity bodyPartEntity = (BodyPartEntity) bodyParts.get(i).getEntity();
//
//				saveFile(bodyPartEntity.getInputStream(), uploadedFileLocation);
//
//			//	fileDetails.append(" File saved at /Volumes/Drive2/temp/file/" + fileName);
//			}
//
// 		   
//		} catch (Exception e) {
//		   e.printStackTrace();
//		}
//
//	   Gson gson = new GsonBuilder().disableHtmlEscaping().create();
//	   
// 
// 	   
//	   return gson.toJson( "");
//	}

	@POST
	@Path("/recieveAttachments")
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	//http://localhost:9090/es/CTSIPADUtilities/action/recieveAttachments
	public String recieveAttachments(
		 @FormDataParam("Token") String sUserCode,
		 @FormDataParam("userId") String userId,
		 @FormDataParam("docId") String folderId,
		 @FormDataParam("transferId") String transferId,
	@FormDataParam("language")  String language,
	@Context HttpServletResponse response, 
			@Context HttpServletRequest request) throws Exception {
		Gson gson = new GsonBuilder().disableHtmlEscaping().create();
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		
		GetAttachment getAttachment = new GetAttachment();
		return gson.toJson(getAttachment.attachmentResult(userId, folderId, transferId, sUserCode, language, request,""));
	}
	
	
	@POST
	@Path("/recieveAttachmentsInc")
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	//http://localhost:9090/es/CTSIPADUtilities/action/recieveAttachments
	public String recieveAttachmentsInc(
		 @FormDataParam("Token") String sUserCode,
		 @FormDataParam("userId") String userId, 
	@Context HttpServletResponse response, 
			@Context HttpServletRequest request) throws Exception {
		Gson gson = new GsonBuilder().disableHtmlEscaping().create();
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		
		GetAttachment getAttachment = new GetAttachment();
		return gson.toJson(getAttachment.attachmentResult(userId, "", "", sUserCode, "", request,""));
	}
	
	@POST
	@Path("/recieveAttachmentsIncob")
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	//http://localhost:9090/es/CTSIPADUtilities/action/recieveAttachments
	public String recieveAttachmentsIncob(@FormDataParam("IncomingCorrespondence") FormDataBodyPart part,
		 @FormDataParam("userId") String userId, 
	@Context HttpServletResponse response, 
			@Context HttpServletRequest request) throws Exception {
	 	part.setMediaType(MediaType.APPLICATION_JSON_TYPE);
	 	meta = part.getValueAs(IncomingCorrespondence.class);
	 	System.out.println("meta.getSubject()    "+meta.getSubject());
		Gson gson = new GsonBuilder().disableHtmlEscaping().create();
//		response.setCharacterEncoding("UTF-8");
//		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
//		
		GetAttachment getAttachment = new GetAttachment();
		return gson.toJson(getAttachment.attachmentResult(userId, "", "", "", "", request,""));
	}
	@POST
	@Path("/recieveAttachmentsIncob2")
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	//http://localhost:9090/es/CTSIPADUtilities/action/recieveAttachments
	public String recieveAttachmentsIncob2(@FormDataParam("IncomingCorrespondence")  IncomingCorrespondence  part,
		 @FormDataParam("userId") String userId, 
	@Context HttpServletResponse response, 
			@Context HttpServletRequest request) throws Exception {
 	 	System.out.println("meta.getSubject()    "+part.getSubject());
		Gson gson = new GsonBuilder().disableHtmlEscaping().create();
//		response.setCharacterEncoding("UTF-8");
//		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
//		
		GetAttachment getAttachment = new GetAttachment();
		return gson.toJson(getAttachment.attachmentResult(userId, "", "", "", "", request,""));
	}
	
	
	
	
	private void saveFile(InputStream file, String name) {
		try {
			/* Change directory path */
			java.nio.file.Path path = FileSystems.getDefault().getPath(name);
			/* Save InputStream as file */
			Files.copy(file, path);
		} catch (IOException ie) {
			ie.printStackTrace();
		}
	}
	 
}
