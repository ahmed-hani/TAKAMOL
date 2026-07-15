package es.ipadCts.sendingMail;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Hashtable;

import com.google.gson.Gson;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.bam.EnumCTSAuditOperations;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.CTSAuditOperations;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.doc.ESDocAPI;
import es.cls.services.CTSCService;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.ipadCts.result.ResultVO;
import es.pdfjs.Servlet.AnnotationsServlet;
// BO for sending mails from IPAD
// edited by mahmoud abdelsattar
public class SendingMailBO {
// new modify
	public Object sendMail(SendingMailRequestVO sendingMailRequestVO) throws Exception {
		ResultVO resultVO = new ResultVO();
		ResultVO validationResult = SendMailRequestValidation.validateRequestBody(sendingMailRequestVO);
		if (validationResult != null)
			return validationResult;
		String token = sendingMailRequestVO.getToken();
//		String token = CTSServiceUtil.validate(sendingMailRequestVO.getToken());
//		String token = sendingMailRequestVO.getToken();
		
		String subject = sendingMailRequestVO.getSubject();
		String body = sendingMailRequestVO.getBody();
//		 String from = CurrentESSession.getAttributeString("P_USEREMAIL", "");     //getting user mail from session
		String from = getUserMail(sendingMailRequestVO.getToken().toLowerCase());
		 
		String transferId = sendingMailRequestVO.getTransferId();
		String attachmentIds[] = sendingMailRequestVO.getAttachmentIds().split(",");
		
			
		String to = sendingMailRequestVO.getToEmail();
		String cc = sendingMailRequestVO.getCcEmail();
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		Gson gson = new Gson();
		ArrayList<ESURI> uriArray = geturiArrayArray(attachmentIds);
		if (uriArray == null) {
			resultVO.setStatus(0);
			resultVO.setErrorMessage("\u062D\u062F\u062B \u062E\u0637\u0623 \u0623\u062B\u0646\u0627\u0621 \u062A\u062D\u0645\u064A\u0644 \u0623\u062D\u062F \u0627\u0644\u0645\u0631\u0641\u0642\u0627\u062A");
			return gson.toJson(resultVO);
		}
		try {
			CTSMail ctsMail = new CTSMail(from, to, cc, subject, body, uriArray);

			ctsMail.send(); 
			resultVO.setStatus(1);
			resultVO.setErrorMessage("");
			callAuditTrail(getFolderIdFromTransFerId(transferId), transferId, token, "sendmailFromIPAD", "SEND", "sendMail");
			return gson.toJson(resultVO);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			resultVO.setStatus(0);
			resultVO.setErrorMessage("\u062D\u062F\u062B \u062E\u0637\u0623 \u0623\u062B\u0646\u0627\u0621 \u0639\u0645\u0644\u064A\u0629 \u0627\u0644\u0625\u0631\u0633\u0627\u0644");
			return gson.toJson(resultVO);
		}
		
	}

	public Object sendMailMany(SendingMailRequestManyReceiptsVO sendingMailRequestManyVO) {
		String token = sendingMailRequestManyVO.getToken();
		String subject = sendingMailRequestManyVO.getSubject();
		String body = sendingMailRequestManyVO.getBody();
//		String from = CurrentESSession.getAttributeString("P_USEREMAIL", "");  //getting user mail from session
		String from = getUserMail(token.toLowerCase());
		String transferId = sendingMailRequestManyVO.getTransferId();
		String attachmentIds[] = sendingMailRequestManyVO.getAttachmentIds().split(",");
		String[] to = sendingMailRequestManyVO.getToEmail();
		String[] cc = sendingMailRequestManyVO.getCcEmail();
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		ResultVO resultVO = new ResultVO();
		Gson gson = new Gson();
		ArrayList<ESURI> uriArray = geturiArrayArray(attachmentIds);
		if (uriArray == null) {
			resultVO.setStatus(0);
			resultVO.setErrorMessage("failed while getting the attachment file");
			return gson.toJson(resultVO);
		}
		try {
			String too = String.join(";", to);
			String ccc = String.join(";", cc);
			CTSMail ctsMail = new CTSMail(from, too, ccc, subject, body, uriArray);

			ctsMail.send();   // will be on live
			resultVO.setStatus(1);
			resultVO.setErrorMessage("");
			callAuditTrail(getFolderIdFromTransFerId(transferId), transferId, token, "sendmailFromIPAD", "SEND", "sendMail");
			return gson.toJson(resultVO);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			resultVO.setStatus(0);
			resultVO.setErrorMessage("failed while sending the mail");
			return gson.toJson(resultVO);
		}
	
	}

	private ArrayList<ESURI> geturiArrayArray(String[] attachmentIds) {
		String isWithoutWaterMark = CurrentESSession.getAttributeString("WITHOUT_PRINT_WATERMARK", "");
		AnnotationsServlet annotationsServlet = null;
		if (isWithoutWaterMark.equalsIgnoreCase("null") || isWithoutWaterMark.equalsIgnoreCase("false")) {
			annotationsServlet = new AnnotationsServlet();
		}
		ArrayList<ESURI> uriArray = new ArrayList();
		ESURI uri = null;
		for (int i = 0; i < attachmentIds.length; i++) {
			String fileName = "";

			String attachmentId = attachmentIds[i];
			if ((!attachmentId.equals("")) && (attachmentId != null)) {
				try {
					Attachment att = new Attachment(attachmentId);
					ESDocAPI[] esdoc = att.getAttachedFiles();
					if (isWithoutWaterMark.equalsIgnoreCase("null") || isWithoutWaterMark.equalsIgnoreCase("false")) {
						fileName = esdoc[0].getFile().getName();
						annotationsServlet.addWatermark(fileName, CurrentESSession.getUserCode(), "tmp\\");
						String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC,
								"RootDirectoryPath", "");
						uri = URISolver.resolve(url + "temp\\" + fileName);
					} else {
						uri = URISolver.resolve(esdoc[0].getURI());
					}
//					uri.setAttribute("Name", fileName);
					uri.setAttribute("Name", att.getAttribute(Attachment.Table.ATTACH_NAME).toString());
					uriArray.add(uri);
				} catch (Exception e) {
					e.printStackTrace();
					return null;
				}
			}
		}
		return uriArray;
	}
	private String getUserMail(String userCode){
		String sql = "select email from csuser where userCode = '"+userCode+"'";
		try {
			DBUtil dbUtil = new DBUtil();
			ResultSet rs = dbUtil.execQuery(sql);
			if (rs.next())
				return rs.getString("EMAIL");
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return "";
	}
	private String getFolderIdFromTransFerId(String transferId){
		String sql = "select folder_id from cts_transfer where dkey =  '"+transferId+"'";
		try {
			DBUtil dbUtil = new DBUtil();
			ResultSet rs = dbUtil.execQuery(sql);
			if (rs.next())
				return rs.getString("FOLDER_ID");
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return "";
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
//		if (checkIfOperationExists(sCmdLower)) {
		String operationId = "";
		try {
			EnumCTSAuditOperations eao = EnumCTSAuditOperations.valueOf(sCmdLower);
			if (eao != null) {
				String operationName = eao.getOperation().toString();
			CTSAuditOperations auditOperationObj = (CTSAuditOperations) ctscService.getOperationsHmList()
					.get(operationName);

				operationId = auditOperationObj.getStringAttribute("DKEY", "0");
			}
		} catch (Exception e) {

		}
			String userCode = CurrentESSession.getUserCode();

			Calendar cal = Calendar.getInstance();
			SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:MM:ss a");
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
				Record rec = new Record("LOG", "CTS_AUDIT");
				Hashtable ht = new Hashtable<>();
				ht.put("FOLDER_ID", documentId!=null?documentId:"");
				ht.put("TRANSFER_ID", transferId!=null?transferId:"");
				ht.put("USER_CODE", userCode);
				ht.put("DEPARTEMENT", CurrentCTSPreferences.getUserDepartement());
				ht.put("MACHINE_NAME", machineName);
				ht.put("ACTION_DATE", gregorianOperationTime);
				ht.put("ACTION_DATE_HIJRI", hijriOperationTime);
				ht.put("TOKEN", token);
				ht.put("MAC_ADDRESS", macAddress);
				ht.put("COMMENTS", comments);
				ht.put("ACTION", methodName);
				ht.put("FULLNAME", CurrentESSession.getAttributeString("ctsUserFullName", ""));
				rec.addRecord(ht, new UpdateLinksAndFT());
				rec.execute(new UpdateLinksAndFT());
//				Audit audit = new Audit(operationId, userCode, gregorianOperationTime, ipAddress, documentId,
//						transferId, machineName, macAddress, token, comments, methodName, hijriOperationTime);
//				CTSUtilities.auditTrail(audit);
			} catch (Exception e) {
				e.printStackTrace();
			}
//		}
		}

}
