package es.cls.ctsc.objects.model;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import com.google.gson.Gson;

import java.util.Arrays;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.SqlTool;
import es.cls.services.CTSCService;
import es.cls.uri.ESURI;

public class CTSMailTask implements Runnable {

	private String mailType;
	private String data;
	private String workFlowType;
	
	public CTSMailTask(String data, String mailType) {
		this.data = data;
		this.mailType = mailType;
	}
	public CTSMailTask(String data, String mailType,String workFlowType) {
		this.data = data;
		this.mailType = mailType;
		this.workFlowType = workFlowType;
	}

	@Override
	public void run() {
		try {

			switch (mailType) {
			case "Transfer":
				sendTransfer();
				break;
			case "FastReply":
				sendFastReplyNotification();
				break;
			case "ExprtReply":
				sendExpertsNotification();
				break;
			case "Managers":
				sendMailToManagers();
				break;
			case "Delegation":
				sendDelegationMail();
				break;
			case "ApproveDocument":
				sendApproveDocumentMail();
				break;
			case "WorkFlow":
				sendTransferWorkFlow();
				break;
			default:
				System.out.println("CTSMailTask  no  match");
			}

		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	private void sendTransfer() {
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		String lang =  CurrentESSession.getPreferedUserLanguage();
		try {
			JSONObject jsonOb = new JSONObject(data);
			String docId = jsonOb.get("parentTransfer").toString();
			JSONArray jsonTransfers = jsonOb.getJSONArray("transfers");
		/*	String sql = "select CFT.FOLDER_DUEDATE,CFT.LABEL,CFT.REFERENCE_NUMBER,CFT.Folder_id,CFT.RECEIVE_DATE,CFT.transfer_from_dept_AR,CFT.transfer_from_dept_EN,CFT.TRANSFER_FROM_AR," + 
					"  CFT.TRANSFER_TO_AR,CFT.TRANSFER_TO_DEPT,CFT.TRANSFER_TO_DEPT_ID,CFT.TRANSFER_DATE,CFT.transfer_id,CFT.transfer_recipient_AR,CFT.transfer_recipient_EN,CFT.PARENT_TRANSFER," + 
					"  CDST.NAME_EN as SERVICE_NAME_EN, CDST.NAME_AR AS SERVICE_NAME_AR,CFT.ISCONTACT,CFT.ISEXTERNAL,CFT.TARGET_GROUPS,"
					+ "CFT.PRIORITY,CFT.TYPE,CFT.PRIVACY,CFT.TRANSFER_TO,CFT.userkey , USFROM.FIRSTNAME +' '+USFROM.LASTNAME  TRANSFER_FROM_EN, "
					+ "	USTO.FIRSTNAME +' '+USTO.LASTNAME TRANSFER_TO_EN   from CTS_FOLDER_TRANSFER CFT "
					+ "left join CTS_DOCUMENT_SERVICE_TYPE CDST on CFT.SERVICE_TYPE = CDST.SERVICE_ID"
					+ "LEFT JOIN TAKAMOL_PORTAL..CSUSER USFROM ON USFROM.USERCODE=CFT.TRANSFER_FROM 	"
					+ "LEFT JOIN TAKAMOL_PORTAL..CSUSER USTO ON USTO.USERCODE=CFT.TRANSFER_TO	"
					+"  where CFT.PARENT_TRANSFER ="+docId;*/
			String sql = 
				    "SELECT " +
				    "    CFT.FOLDER_DUEDATE, " +
				    "    CFT.LABEL, " +
				    "    CFT.REFERENCE_NUMBER, " +
				    "    CFT.Folder_id, " +
				    "    CFT.RECEIVE_DATE, " +
				    "    CFT.transfer_from_dept_AR, " +
				    "    CFT.transfer_from_dept_EN, " +
				    "    CFT.TRANSFER_FROM_AR, " +
				    "    CFT.TRANSFER_TO_AR, " +
				    "    CFT.TRANSFER_TO_DEPT, " +
				    "    CFT.TRANSFER_TO_DEPT_ID, " +
				    "    CFT.TRANSFER_DATE, " +
				    "    CFT.transfer_id, " +
				    "    CFT.transfer_recipient_AR, " +
				    "    CFT.transfer_recipient_EN, " +
				    "    CFT.PARENT_TRANSFER, " +
				    "    CDST.NAME_EN AS SERVICE_NAME_EN, " +
				    "    CDST.NAME_AR AS SERVICE_NAME_AR, " +
				    "    CFT.ISCONTACT, " +
				    "    CFT.ISEXTERNAL, " +
				    "    CFT.TARGET_GROUPS, " +
				    "    CFT.PRIORITY, " +
				    "    CFT.TYPE, " +
				    "    CFT.PRIVACY, " +
				    "    CFT.TRANSFER_TO, " +
				    "    CFT.userkey, " +
				    "    USFROM.FIRSTNAME + ' ' + USFROM.LASTNAME AS TRANSFER_FROM_EN, " +
				    "    USTO.FIRSTNAME + ' ' + USTO.LASTNAME AS TRANSFER_TO_EN " +
				    "FROM CTS_FOLDER_TRANSFER AS CFT " +
				    "LEFT JOIN CTS_DOCUMENT_SERVICE_TYPE AS CDST ON CFT.SERVICE_TYPE = CDST.SERVICE_ID " +
				    "LEFT JOIN TAKAMOL_PORTAL..CSUSER AS USFROM ON USFROM.USERCODE = CFT.TRANSFER_FROM " +
				    "LEFT JOIN TAKAMOL_PORTAL..CSUSER AS USTO ON USTO.USERCODE = CFT.TRANSFER_TO " +
				    "WHERE CFT.PARENT_TRANSFER = " + docId;

			DBUtil db = new DBUtil("CTS");
			ResultSet rs = db.execQuery(sql);
			while(rs.next()){
				String toEmail = "";
				String toContact = "";
				String refereneceNumber = "";
				String subjectCorr = "";
				String sendingOrg = "";
				String creationDate = "";
				String body_ar = "";
				String body_en = "";
				String isGroup = rs.getString("TARGET_GROUPS");
				String isExternal = rs.getString("ISEXTERNAL");
				if(rs.getString("ISCONTACT").equalsIgnoreCase("1"))
					lang = SqlTool.selectOneString("dPortal","select LANGUAGE from  CSUSER where usercode='" + rs.getString("TRANSFER_TO")+"'");
				String priority = rs.getString("PRIORITY");
				String type = rs.getString("TYPE");
				String isContact = rs.getString("ISCONTACT");
				if ( priority != null && type != null && type.equalsIgnoreCase("Incoming") && !priority.equals("1")
				) {
					String fromUser = "cms@takamol.sa";

					if ((isGroup == null) && (!isExternal.equalsIgnoreCase("1"))) {
						if (isContact.equalsIgnoreCase("1")) {
							if (lang.equalsIgnoreCase("AR")) {
							toContact = rs.getString("TRANSFER_TO_AR");}
							else {
							toContact = rs.getString("TRANSFER_TO_EN");}
							String canReciveEmail = SqlTool.selectOneString("dPortal","select SRV_EMAIL from  CSUSER where usercode='" + rs.getString("TRANSFER_TO")+"'");
							if (canReciveEmail.equalsIgnoreCase("true")) {
								UserAPI userAPI = new UserAPI(Long.parseLong(rs.getString("userkey")));
								HashMap<String, String> map = getEmailsAfterCheckingDelegation(
										"'" + userAPI.getUser().getUserCode() + "'");
								if (map.get(userAPI.getUser().getUserCode()) != null)
									toEmail = map.get(userAPI.getUser().getUserCode());
								else
									toEmail = userAPI.getUser().getUserEMail();
							}
						} else {
							
							List<String> list = CTSTransferEntity.getStructReceiversForStructure(rs.getString("TRANSFER_TO_DEPT_ID"));
							// String roleName = new
							// RoleAPI(Long.parseLong(recId)).getRole().getRoleName();
							lang="AR";
							List<Object> listTo = new ArrayList();
							for (String user : list) {
								if (CTSUtilities.checkServiceEmail(user)) {
									String email = new UserAPI(Long.parseLong(user)).getUser().getUserCode();
									listTo.add(email);
								}
							}
							if (!listTo.isEmpty()) {
								String usersCode = "'";
								usersCode += StringUtils.join(listTo, "','");
								usersCode += "'";
								listTo = new ArrayList();
								HashMap<String, String> map = getEmailsAfterCheckingDelegation(usersCode);
								for (String user : list) {
									if (CTSUtilities.checkServiceEmail(user)) {
										String email;
										String code = new UserAPI(Long.parseLong(user)).getUser().getUserCode();
										if (map.get(code) != null)
											email = map.get(code);
										else
											email = new UserAPI(Long.parseLong(user)).getUser().getUserEMail();
										
										listTo.add(email);
									}
								}
								toEmail = StringUtils.join(listTo, ";");
							}
						}
					}
					String toDept = rs.getString("transfer_recipient_EN");
					String Service_Type = rs.getString("SERVICE_NAME_EN");
					refereneceNumber =rs.getString("REFERENCE_NUMBER");
					sendingOrg = rs.getString("TRANSFER_FROM_EN")+" - "+  rs.getString("transfer_from_dept_EN");
					subjectCorr = rs.getString("LABEL");
					creationDate = rs.getString("FOLDER_DUEDATE");
					if (lang.equalsIgnoreCase("AR")) {
					refereneceNumber = replaceCharacters(rs.getString("REFERENCE_NUMBER"));
					sendingOrg =rs.getString("transfer_from_AR")+" - "+ rs.getString("transfer_from_dept_AR");
					toDept = rs.getString("transfer_recipient_AR");
					Service_Type = rs.getString("SERVICE_NAME_AR");
					}	
					if(toContact!=null && !toContact.isEmpty()){
						toDept=toContact+" - "+toDept;
					}
					String dear = "";
					if (isContact.equalsIgnoreCase("true")) {
						dear = " عزيزي المستخدم " + toContact;
					} else {
						dear = " أعزائي مستخدمي إدارة " + toDept;
					}
					body_ar = "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Transitional//EN\" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd\">\r\n"
							+ "<html xmlns=\"http://www.w3.org/1999/xhtml\" lang=\"ar\">\r\n" + "\r\n" + "<head>\r\n"
							+ "    <meta http-equiv=\"Content-Type\" content=\"text/html; charset=utf-8\">\r\n"
							+ "    <!--[if !mso]><!-->\r\n"
							+ "    <meta http-equiv=\"X-UA-Compatible\" content=\"IE=edge\">\r\n"
							+ "    <!--<![endif]-->\r\n"
							+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
							+ "    <title>Takamol Dynamics Notifications</title>\r\n" + "</head>\r\n" + "\r\n"
							+ "<style>\r\n" + "    body {\r\n"
							+ "        font-family: Arial, Helvetica, sans-serif;\r\n" + "        font-size: 12px;\r\n"
							+ "        text-align: right;\r\n" + "        direction: rtl;\r\n" + "    }\r\n"
							+ "</style>\r\n" + "\r\n" + "\r\n"
							+ "<body style=\"padding: 0; margin: 0 !important;\" dir=\"rtl\">\r\n" + "\r\n"
							+ "    <table style=\"width: 600px; margin: 0 auto; border: 1px solid #2d2e80; padding: 12px;\">\r\n"
							+ "        <tr>\r\n" + "            <td>\r\n" + "\r\n"
							+ "                <table style=\"margin: 0;width: 600px; height: 73px; border-collapse: collapse;\">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <th style=\"background-color: #2d2e80; width: 60%; padding: 12px 40px 10px 0; font-size: 16px; color: #f3ce5f; font-weight: 600; text-align: right;\">\r\n"
							+ "                            إشعارات الطلبات\r\n" + "                        </th>\r\n"
							+ "                        <td style=\"background-color: #2d2e80; padding: 12px 0 10px 40px; text-align: left;\">\r\n"
							+ "                            <img src= "
							+ "\"data:image/png;base64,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\""
							+ " alt=\"Takamol Logo\" height=\"40\" style=\"height: 40px; width: auto;\">\r\n"
							+ "                        </td>\r\n" + "                    </tr>\r\n" + "\r\n"
							+ "                </table>\r\n" + "                <br>\r\n" + "                <br>\r\n"
							+ "                <table style=\"width: 600px; text-align: right; font-size: 13px;\">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <td style=\"padding: 10px 10px 15px 10px;\">لديك طلب جديد</td>\r\n"
							+ "                    </tr>\r\n" + "                </table>\r\n"
							+ "                <br>\r\n" + "\r\n"
							+ "                <table style=\"text-align: right; width: 100%;border: 1px solid #dddddd; background-color: #f8f8f8; \">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <th style=\"width: 20%; padding: 10px 10px 10px 5px; text-align: right;color: #5a5cff; font-size: 14px;\">الموضوع:</th>\r\n"
							+ "                        <td colspan=\"3\" style=\"padding:10px 10px 10px 5px; text-align: right;font-size: 14px;\">"
							+ subjectCorr + "</td>\r\n" + "                    </tr>\r\n"
							+ "                </table>\r\n" + "\r\n"
							+ "                <table style=\"width: 600px !important; \">\r\n" + "                \r\n"
							+ "                    <tr>\r\n" + "                        <td>\r\n"
							+ "                            <table style=\"text-align: right; width: 100%;\">\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">من <br><span style=\"font-size: 10px;color:#aaa\"></span></th>\r\n"
							+ "                                    <td colspan=\"3\"  style=\"padding: 10px 5px 5px 5px; text-align: right;\">"
							+ sendingOrg + "</td>\r\n" + "                                </tr>\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">إلى <br><span style=\"font-size: 10px;color:#aaa\"></span></th>\r\n"
							+ "                                    <td colspan=\"3\" style=\"padding: 10px 5px 5px 5px; text-align: right;\">"
							+ (toDept) + "</td>\r\n"
							+ "                                </tr>\r\n" + "                            </table>\r\n"
							+ "                            <br>\r\n" + "\r\n"
							+ "                            <table style=\"text-align: right; width: 100%; \">\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">رقم الطلب</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">"
							+ refereneceNumber + "</td>\r\n" + "\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">نوع الخدمة</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">"+Service_Type+"</td>\r\n"
							+ "                                </tr>\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">تاريخ الإستحقاق</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">"
							+ creationDate + "</td>\r\n" + "\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">حالة الطلب</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">طلب جديد</td>\r\n"
							+ "                                </tr>\r\n" + "                            </table>\r\n"
							+ "\r\n" + "                            <br>\r\n" + "                            <br>\r\n"
							+ "\r\n"
							+ "                            <table style=\"width: 100%; text-align: right; border-collapse: collapse; \">\r\n"
							+ "                                <tr>\r\n"
							+ "                                    <td colspan=\"2 \" style=\"border-top: 1px solid #dddddd; width: 100%; padding-top: 15px; \"></td>\r\n"
							+ "                                </tr>\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <td style=\" padding: 10px 5px 5px 10px; text-align: right;\">للوصول إلى النظام الرجاء الضغط على التالي:</td>"
							
							+ "<a href=\"https://dms.takamol.sa/\" "
							+ "style=\"color:#2d2e80; text-decoration:underline; font-size:13px; \">"
							+ "الدخول إلى النظام"
							+ "</a>\r\n"
							+ "</td>\r\n"
							
							+ "                                </tr>\r\n" + "                            </table>\r\n"
							+ "                        </td>\r\n" + "                    </tr>\r\n"
							+ "                </table>\r\n" + "                <table>\r\n"
							+ "                    <tr>\r\n"
							+ "                        <td style=\" padding: 10px 5px 5px 10px; text-align: right;\">\r\n"
						//	+ "                            <a href=\"https://dms.takamol.sa\">\r\n"
						 	
							+ "                                <img src= "
							+ "\"data:image/png;base64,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\""
							+ " alt=\"View Details Button\" height=\"36\">\r\n"
						//	+ "                            </a>\r\n" + " 
							+ "                       </td>\r\n"
							+ "                    </tr>\r\n" + "                </table>\r\n" + "\r\n"
							+ "                <br>\r\n" + "                <br>\r\n" + "                <br>\r\n"
							+ "\r\n" + "                <table style=\"width: 600px; \">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <td cellpadding=\"20\" style=\"background-color:#2d2e80; height: 28px; width: 100%; text-align: right; padding-right: 20px;\">\r\n"
							+ "                            <a style=\"color: white; display:inline-block; text-decoration: none; font-size: 11px; font-weight:normal;\" target=\"_blank\" href=\"https://takamol.sa/ \"></a>\r\n"
							+ "                        </td>\r\n" + "                    </tr>\r\n" + "\r\n"
							+ "                </table>\r\n" + "                <!-- End of Content-->\r\n" + "\r\n"
							+ "\r\n" + "            </td>\r\n" + "        </tr>\r\n" + "    </table>\r\n"
							+ "</body>\r\n" + "\r\n" + "</html>";

					body_en = "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Transitional//EN\" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd\">\r\n"
							+ "<html xmlns=\"http://www.w3.org/1999/xhtml\">\r\n" + "\r\n" + "<head>\r\n"
							+ "    <meta http-equiv=\"Content-Type\" content=\"text/html; charset=utf-8\">\r\n"
							+ "    <!--[if !mso]><!-->\r\n"
							+ "    <meta http-equiv=\"X-UA-Compatible\" content=\"IE=edge\">\r\n"
							+ "    <!--<![endif]-->\r\n"
							+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
							+ "    <title>Takamol Dynamics Notifications</title>\r\n" + "</head>\r\n" + "\r\n"
							+ "<style>\r\n" + "    body {\r\n"
							+ "        font-family: Arial, Helvetica, sans-serif;\r\n" + "        font-size: 12px;\r\n"
							+ "        text-align: left;\r\n" + "    }\r\n" + "</style>\r\n" + "\r\n" + "\r\n"
							+ "<body style=\"padding: 0; margin: 0 !important;\" dir=\"ltr\">\r\n" + "\r\n"
							+ "    <table style=\"width: 600px; margin: 0 auto; border: 1px solid #2d2e80; padding: 12px;\">\r\n"
							+ "        <tr>\r\n" + "            <td>\r\n" + "\r\n"
							+ "                <table style=\"margin: 0;width: 600px; height: 73px; border-collapse: collapse;\">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <th style=\"background-color: #2d2e80; width: 60%; padding: 12px 0px 10px 40px; font-size: 16px; color: #f3ce5f; font-weight: 600; text-align: left;\">\r\n"
							+ "                            Request Notifications\r\n"
							+ "                        </th>\r\n"
							+ "                        <td style=\"background-color: #2d2e80; padding: 12px 40px 10px 0px; text-align: right;\">\r\n"
							+ "                            <img src= "
							+ "\"data:image/png;base64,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\""
							+ " alt=\"Takamol Logo\" height=\"40\" style=\"height: 40px; width: auto;\">\r\n"
							+ "                        </td>\r\n" + "                    </tr>\r\n" + "\r\n"
							+ "                </table>\r\n" + "                <br>\r\n" + "                <br>\r\n"
							+ "                <table style=\"width: 600px; text-align: left; font-size: 13px;\">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <td style=\"padding: 10px 10px 15px 10px;\">You have a new Request</td>\r\n"
							+ "                    </tr>\r\n" + "                </table>\r\n"
							+ "                <br>\r\n" + "\r\n"
							+ "                <table style=\"text-align: left; width: 100%;border: 1px solid #dddddd; background-color: #f8f8f8; \">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <th style=\"width: 20%; padding: 10px 5px 10px 10px; text-align: left;color: #5a5cff; font-size: 14px;\">Subject:</th>\r\n"
							+ "                        <td colspan=\"3\" style=\"padding:10px 5px 10px 10px; text-align: left;font-size: 14px;\">"
							+ subjectCorr + "</td>\r\n" + "                    </tr>\r\n"
							+ "                </table>\r\n" + "\r\n"
							+ "                <table style=\"width: 600px !important; \">\r\n" + "                \r\n"
							+ "                    <tr>\r\n" + "                        <td>\r\n"
							+ "                            <table style=\"text-align: left; width: 100%;\">\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">From <br><span style=\"font-size: 10px;color:#aaa\"></span></th>\r\n"
							+ "                                    <td colspan=\"3\"  style=\"padding: 10px 5px 5px 5px; text-align: left;\">"
							+ sendingOrg + "</td>\r\n" + "                                </tr>\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">To <br><span style=\"font-size: 10px;color:#aaa\"></span></th>\r\n"
							+ "                                    <td colspan=\"3\" style=\"padding: 10px 5px 5px 5px; text-align: left;\">"+ (toDept) + "</td>\r\n"
							+ "                                </tr>\r\n" + "                            </table>\r\n"
							+ "                            <br>\r\n" + "\r\n"
							+ "                            <table style=\"text-align: left; width: 100%; \">\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">Request Number</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: left;\">"
							+ refereneceNumber + "</td>\r\n" + "\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">Service Type</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: left;\">"+Service_Type+"</td>\r\n"
							+ "                                </tr>\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">Due Date</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: left;\">"
							+ creationDate + "</td>\r\n" + "\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">Request Status</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: left;\">New</td>\r\n"
							+ "                                </tr>\r\n" + "                            </table>\r\n"
							+ "\r\n" + "                            <br>\r\n" + "                            <br>\r\n"
							+ "\r\n"
							+ "                            <table style=\"width: 100%; text-align: left; border-collapse: collapse; \">\r\n"
							+ "                                <tr>\r\n"
							+ "                                    <td colspan=\"2 \" style=\"border-top: 1px solid #dddddd; width: 100%; padding-top: 15px; \"></td>\r\n"
							+ "                                </tr>\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <td style=\" padding: 10px 5px 5px 10px; text-align: left;\">To access the system, please click the button below:</td>\r\n"
							+ "                                </tr>\r\n" + "                            </table>\r\n"
							+ "                        </td>\r\n" + "                    </tr>\r\n"
							+ "                </table>\r\n" + "                <table>\r\n"
							+ "                    <tr>\r\n"
							+ "                        <td style=\" padding: 10px 5px 5px 10px; text-align: left;\">\r\n"
							+ "                            <a href=\"https://dms.takamol.sa/\">\r\n"
							+ "                                <img src="
							+ "\"data:image/png;base64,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\""
							+ " alt=\"View Details Button\" height=\"36\">\r\n"
							+ "                            </a>\r\n" + "                        </td>\r\n"
							+ "                    </tr>\r\n" + "                </table>\r\n" + "\r\n"
							+ "                <br>\r\n" + "                <br>\r\n" + "                <br>\r\n"
							+ "\r\n" + "                <table style=\"width: 600px; \">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <td cellpadding=\"20\" style=\"background-color:#2d2e80; height: 28px; width: 100%; text-align: left; padding-left: 20px;\">\r\n"
							+ "                            <a style=\"color: white; display:inline-block; text-decoration: none; font-size: 11px; font-weight:normal;\" target=\"_blank\" href=\"https://takamol.sa/ \"></a>\r\n"
							+ "                        </td>\r\n" + "                    </tr>\r\n" + "\r\n"
							+ "                </table>\r\n" + "                <!-- End of Content-->\r\n" + "\r\n"
							+ "\r\n" + "            </td>\r\n" + "        </tr>\r\n" + "    </table>\r\n"
							+ "</body>\r\n" + "\r\n" + "</html>";
					String value = "Document Management System - Request No. (" + refereneceNumber + ") New Request ";
					String body = body_en;
					if (lang.equalsIgnoreCase("AR")) {
						value = "طلب جديد فى نظام إدارة الوثائق رقم (" + refereneceNumber + ")";
						body = body_ar;
					}

					/* byte[] ptext = value.getBytes(); */
					String subjectMail = value;
					ArrayList<ESURI> att = new ArrayList();
					if (!toEmail.equalsIgnoreCase("")) {
						System.out.println("-------------------------"+fromUser +"------");
						System.out.println("-------------------------"+toEmail +"------");
						System.out.println("-------------------------"+subjectMail +"------");

						CTSMail ctsMail = new CTSMail(fromUser, toEmail, "", subjectMail, body, att);
						ctsMail.send();
					}
				} else{
					// System.out.println("-------------------------"+isContact +"------");

					String fromUser = "cms@takamol.sa";
					if (isGroup == null && (!isExternal.equalsIgnoreCase("1"))) {
						if (isContact.equalsIgnoreCase("1")) {
							if (lang.equalsIgnoreCase("AR")) {
								toContact = rs.getString("TRANSFER_TO_AR");}
								else {
								toContact = rs.getString("TRANSFER_TO_EN");}
							String canReciveEmail = SqlTool.selectOneString("dPortal","select SRV_EMAIL from  CSUSER where usercode='" + rs.getString("TRANSFER_TO")+"'");
							if (canReciveEmail.equalsIgnoreCase("true")) {
								UserAPI userAPI = new UserAPI(Long.parseLong(rs.getString("userkey")));
								HashMap<String, String> map = getEmailsAfterCheckingDelegation(
										"'" + userAPI.getUser().getUserCode() + "'");
								if (map.get(userAPI.getUser().getUserCode()) != null)
									toEmail = map.get(userAPI.getUser().getUserCode());
								else
									toEmail = userAPI.getUser().getUserEMail();
							}
						}else {
							
							List<String> list = CTSTransferEntity.getStructReceiversForStructure(rs.getString("TRANSFER_TO_DEPT_ID"));
							// String roleName = new
							// RoleAPI(Long.parseLong(recId)).getRole().getRoleName();
							lang="AR";
							List<Object> listTo = new ArrayList();
							for (String user : list) {
								if (CTSUtilities.checkServiceEmail(user)) {
									String email = new UserAPI(Long.parseLong(user)).getUser().getUserCode();
									listTo.add(email);
								}
							}
							if (!listTo.isEmpty()) {
								String usersCode = "'";
								usersCode += StringUtils.join(listTo, "','");
								usersCode += "'";
								listTo = new ArrayList();
								HashMap<String, String> map = getEmailsAfterCheckingDelegation(usersCode);
								for (String user : list) {
									if (CTSUtilities.checkServiceEmail(user)) {
										String email;
										String code = new UserAPI(Long.parseLong(user)).getUser().getUserCode();
										if (map.get(code) != null)
											email = map.get(code);
										else
											email = new UserAPI(Long.parseLong(user)).getUser().getUserEMail();
										
										
										listTo.add(email);
									}
								}
								toEmail = StringUtils.join(listTo, ";");
							}
						}
					}
					String toDept = rs.getString("transfer_recipient_EN");
					String Service_Type = rs.getString("SERVICE_NAME_EN");
					refereneceNumber =rs.getString("REFERENCE_NUMBER");
					sendingOrg =  rs.getString("transfer_from_EN")+" - "+  rs.getString("transfer_from_dept_EN");
					subjectCorr = rs.getString("LABEL");
					creationDate = rs.getString("FOLDER_DUEDATE");
					if (lang.equalsIgnoreCase("AR")) {
					refereneceNumber = replaceCharacters(rs.getString("REFERENCE_NUMBER"));
					sendingOrg =  rs.getString("transfer_from_AR")+" - "+  rs.getString("transfer_from_dept_AR");
					toDept = rs.getString("transfer_recipient_AR");
					Service_Type = rs.getString("SERVICE_NAME_AR");
					}	
					if(toContact!=null && !toContact.isEmpty()){
						toDept=toContact+" - "+toDept;
					}
					
					String dear = "";
					// if (isContact.equalsIgnoreCase("true")) {
					//
					// } else {
					// dear = " أعزائي مستخدمي إدارة " + toDept;
					// }
					body_ar = "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Transitional//EN\" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd\">\r\n"
							+ "<html xmlns=\"http://www.w3.org/1999/xhtml\" lang=\"ar\">\r\n" + "\r\n" + "<head>\r\n"
							+ "    <meta http-equiv=\"Content-Type\" content=\"text/html; charset=utf-8\">\r\n"
							+ "    <!--[if !mso]><!-->\r\n"
							+ "    <meta http-equiv=\"X-UA-Compatible\" content=\"IE=edge\">\r\n"
							+ "    <!--<![endif]-->\r\n"
							+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
							+ "    <title>Takamol Dynamics Notifications</title>\r\n" + "</head>\r\n" + "\r\n"
							+ "<style>\r\n" + "    body {\r\n"
							+ "        font-family: Arial, Helvetica, sans-serif;\r\n" + "        font-size: 12px;\r\n"
							+ "        text-align: right;\r\n" + "        direction: rtl;\r\n" + "    }\r\n"
							+ "</style>\r\n" + "\r\n" + "\r\n"
							+ "<body style=\"padding: 0; margin: 0 !important;\" dir=\"rtl\">\r\n" + "\r\n"
							+ "    <table style=\"width: 600px; margin: 0 auto; border: 1px solid #2d2e80; padding: 12px;\">\r\n"
							+ "        <tr>\r\n" + "            <td>\r\n" + "\r\n"
							+ "                <table style=\"margin: 0;width: 600px; height: 73px; border-collapse: collapse;\">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <th style=\"background-color: #2d2e80; width: 60%; padding: 12px 40px 10px 0; font-size: 16px; color: #f3ce5f; font-weight: 600; text-align: right;\">\r\n"
							+ "                            إشعارات الطلبات\r\n" + "                        </th>\r\n"
							+ "                        <td style=\"background-color: #2d2e80; padding: 12px 0 10px 40px; text-align: left;\">\r\n"
							+ "                            <img src= "
							+ "\"data:image/png;base64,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\""
							+ " alt=\"Takamol Logo\" height=\"40\" style=\"height: 40px; width: auto;\">\r\n"
							+ "                        </td>\r\n" + "                    </tr>\r\n" + "\r\n"
							+ "                </table>\r\n" + "                <br>\r\n" + "                <br>\r\n"
							+ "                <table style=\"width: 600px; text-align: right; font-size: 13px;\">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <td style=\"padding: 10px 10px 15px 10px;\">لديك طلب جديد</td>\r\n"
							+ "                    </tr>\r\n" + "                </table>\r\n"
							+ "                <br>\r\n" + "\r\n"
							+ "                <table style=\"text-align: right; width: 100%;border: 1px solid #dddddd; background-color: #f8f8f8; \">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <th style=\"width: 20%; padding: 10px 10px 10px 5px; text-align: right;color: #5a5cff; font-size: 14px;\">الموضوع:</th>\r\n"
							+ "                        <td colspan=\"3\" style=\"padding:10px 10px 10px 5px; text-align: right;font-size: 14px;\">"
							+ subjectCorr + "</td>\r\n" + "                    </tr>\r\n"
							+ "                </table>\r\n" + "\r\n"
							+ "                <table style=\"width: 600px !important; \">\r\n" + "                \r\n"
							+ "                    <tr>\r\n" + "                        <td>\r\n"
							+ "                            <table style=\"text-align: right; width: 100%;\">\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">من <br><span style=\"font-size: 10px;color:#aaa\"></span></th>\r\n"
							+ "                                    <td colspan=\"3\"  style=\"padding: 10px 5px 5px 5px; text-align: right;\">"
							+ sendingOrg + "</td>\r\n" + "                                </tr>\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">إلى <br><span style=\"font-size: 10px;color:#aaa\"></span></th>\r\n"
							+ "                                    <td colspan=\"3\" style=\"padding: 10px 5px 5px 5px; text-align: right;\">"
							+ (toDept) + "</td>\r\n"
							+ "                                </tr>\r\n" + "                            </table>\r\n"
							+ "                            <br>\r\n" + "\r\n"
							+ "                            <table style=\"text-align: right; width: 100%; \">\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">رقم الطلب</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">"
							+ refereneceNumber + "</td>\r\n" + "\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">نوع الخدمة</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">"+Service_Type+"</td>\r\n"
							+ "                                </tr>\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">تاريخ الإستحقاق</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">"
							+ creationDate + "</td>\r\n" + "\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">حالة الطلب</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">طلب جديد</td>\r\n"
							+ "                                </tr>\r\n" + "                            </table>\r\n"
							+ "\r\n" + "                            <br>\r\n" + "                            <br>\r\n"
							+ "\r\n"
							+ "                            <table style=\"width: 100%; text-align: right; border-collapse: collapse; \">\r\n"
							+ "                                <tr>\r\n"
							+ "                                    <td colspan=\"2 \" style=\"border-top: 1px solid #dddddd; width: 100%; padding-top: 15px; \"></td>\r\n"
							+ "                                </tr>\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <td style=\" padding: 10px 5px 5px 10px; text-align: right;\">للوصول إلى النظام الرجاء الضغط على التالي: \r\r\r\r\r"
							+ "<a href=\"https://dms.takamol.sa/\" "
							+ "style=\"color:#2d2e80; text-decoration:underline;  font-size:13px; \">"
							+ "الدخول إلى النظام"
							+ "</a>\r\n"
							+ "</td>\r\n"
							+ "                                </tr>\r\n" + "                            </table>\r\n"
							+ "                        </td>\r\n" + "                    </tr>\r\n"
							+ "                </table>\r\n" + "                <table>\r\n"
							+ "                    <tr>\r\n"
							+ "                        <td style=\" padding: 10px 5px 5px 10px; text-align: right;\">\r\n"
					//		+ "                            <a href=\"https://dms.takamol.sa/\">\r\n"
							+ "                                <img src= "
							+ "\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAGAAAAAyCAYAAACj3t7EAAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAAAJcEhZcwAADsMAAA7DAcdvqGQAABXVSURBVHhe7VwLdB1Vud6vmTmPPPtuaZs+kpwktYCW+9J1qV6vAop4ESpaChVQSistCj6gqF10CVQohUKpCkgRFi6vrYo8RMrjrlz16lXwirZpzslJaEttG/pK8ziPmT173//fMydN0qQ5KdF2ufhO9zkze+/Zs+d//3tPSsnbB62tvbklYtuzfBhNq55k0/Z76sO2vzlqZ13/Pite+d+ccKapJl25rk/tTK37z7D5JDBf1NTPu5tI96WWlg3PhZWjBhb+vi0wxksoZRQLsKA0rD4l0FxxRln4XDgdGgmOTw7Vs8660RYlK4RV+eMZ05dfAVWjIbS9GBUGAMyk8GtUZ3cykExr+AFpCM7fBmbOXPrRSLTiDspAxizulMRLH66dtfC9YfOoYLQYcBpBmm9t2HDyDzhz5mdrI5GxjxFBwZYpGFDqvJJPp9pqfhN2OSHOOmtxRV3d0k8k5lx3SSLxOSiXJqAazPXlH5yT+Pwlc6C+vn7ZR0adAfDYwZOfIiD5aT9dHLkqVFUtrrCtih9bwh4HbgSYKYiX815zc+1XEnIbcGN4ZLNl/8z4uB9ZfMIWKzJxsy9nXFNdfb5N6aRHiT12M+Pjt3Ax4dlRYkCfZwwl79QimM+IKW+wgNt2+SbHLp+jqQRp8okr3fZ8fv+CXbu+nws7DQufWpqj6dJAYi2ooCVmOlTHwDoKsGqUMKrgd1RwOhC9L47NhzMeHhWHRGLWKhGJf1wDmTThxJck4+U7FwLxd4ZdigOoomKKKCC7ojAH4RoGaO5SjXUwtgLlHB0G9KX/yYnd6EGI3umMVCxqa5d/UnBnJWcOUCZPfF/5npv9clvbhlfCLkWDUi9HvOhhUIXD2ncP+fpId3n5dKWVf0ip/GEtySEt5f5R9wGnGsLIHEKPSBZqapadzUXZo4wLjiKqNdO+l3k0nb5nY9hlREinH2jU5PUpSm+bTFXzlJbkhNWvvfaQN3nS78+hfmqyItumjBv3q2l/dwwI0Ef2lR8eDI2qqmWTLKviKS5EnFAfrtZEysz/5PNvrQi7nBSamja7hVJw3o2NjbJQh8d/lwwYieTPm3etFY1aT3AWqwIPCbxzCPG8nURlPj4Sp3uyGA2LTesSt+53bGsCKr8vj+5parp3Wth2Qsyuuun9BPNUcFjGdID9RgTfhYj+GJjyJLW6tjc1fe9wWHUcampuONeJVjQy9HTwrzvbeVVby7rHwuaBoLXVN94fiZZer8FRanCNWnnd+dyhc9Pp7/xf2Oevir8CAzqBAeuKYkBDYqVLI9yiOgIhmQsPP0TEEs4yIJDvKpnZorLdtyZ3ffe4yAQZANlrowk1hmEA9L3SiVRuAo8JUSEmW0rns/oFSjueUaQEYsgcFUYcZLf23FdjFTKFdjy4ung01Hz2bK3j/4LGkIFXdlX7k21tm49i2+iYIAin8HmD4+KZCjmmCcQw08TMlYL9NWYA4m+0xYYoWIDwWExfxmxhxxeKWOX/JhKfmWsGGgDjRHFOeOIP/YgWj15ImWLY09wWxMBx+HlOZMyD0UjkQceu3MDtUihlj1mxyj9lMhN2JBLLLsdcIRyiKPhMXGzFKjY60bEbrWj5BkojDWHT6DCgj8sbEcDVGakOCMzgG6eDoyEPA6b2LaaNevBtE2ZFJgg++anJk6+NYUtfmK5FQME4CiQ8mD/eGxSB4YIi/kN5LTwZpk0WEzadbdnlj9clzgCNKp4JuEqJK7PhCbGs4BAxOhrQO1HESFJhJDwC8k2pj0rPf8GXma2g7lt96W5VXn4rgaK93Iv4q9zcH4nP4SJkgiBMWLNKSyPHRSrFTkDpnFRS+0pL5fcWT0GF8n1qzkFI4IHgYxw0kIuWMuGUL6qrm3RnOMywAK3tNynQ9l4ZGRUGwHgjIHofaBAiLDg76rc271h9flPTXedt23HneU1Nd0C587xtULY3rfmw+W2+8z1eNruCIT1oFq4Dk8RLPmXGGgL8BHKq/L9c19O1Zxr43anK6zKlG467ZefU7s7OqbmezpluT/Zimcs/5iuZI+CnKIGIEsjHRemymTOvmRgOddIYFQYUbChyYaRLQegyQCvxmYqBjld0PuRLr51oG04ZEJjNxFAyaA5gphDO40RZQDr9ZOfu3Q/va26+r7fsLpTd9+1ra7t/d6p17c+aU2uuyroHPqSlk9VgmkAAQKqduC3ii8KhhscQDzg6Jqgv0UfAAGq4haVI8gNMFEIJECK8Viu6d+/ePgyAICVkaDBqwcy9PbSlHvqV63d8i2gB48KYcGsu7KL2BlQ4BTRlAzE6DDhZFE/3ATj+QY4B5fOvg0y+4ycQ0gT0BLWlxK4yDcOAUnAl0Huwx+3LAFpVtfhtbd+NFL0TGqndOkXQrneEkBxMloEIQKisydiwqTigrR2AXgYkEksWx6Lj0zU1n71yoE0dFictyccuPLkhBmOcOsmIoBhkYKLghJFsJj/BsGgEGGRiZoDq6svLGKm8w7JiZ1jO1E09PZHfzJq1oNz0KAJBmIZENHF0WFscjgnFsdBsOLBeEg9N6sJoI8qYhkE0CikH5MYICrQf3KgMBqSJoVJw2rvYEjJAiMpF3OaTNJxyhh/ba2tr6DI9igJOBAeHbNWsARSLoQk4DOAeeG0xtxqZQAyP4DmPZenDAyxsn4n2t0MwuwUQyZXeAFlNwFDdo/Kuf3Oxe58I44+Ci+F7EEM3BCBDhEAIHii4oujrdCF3GPSSkVnPkUBrCTfEewf3BYEFmzQ8gCJDShqrr590JiHObPNAEONKSf+UTpf9MmwfEYIEj4MjLy5NB+Jn8VlCHzztzDMXxc3RcDAMKA6ajda2K1gKX8TAzMJ4OCSuHHF8B2owKRiAQJYLHSn1exnCfJ99OFiQAslBn6J6HhuJ9CNwYCOPaJupVZlITL3MNAyBmoZL/xF+qK/crfgwuHAmmBgr5cSfVFcvaZg7d2Hl3OlLj5W5QWlouGZMQ8MXx1CWAzeAkYi5qxmzAB8QEChIDgUVs4KWtw9tl3wEolyYLSZjeH82qbp66YVh85DQKj4FfxXzQdgUyJ3fbRoAtD5x0zPcjl9IcD1ceX5XZ/s0zA7D9mJA6+q+tt+yxYSADbgk7Urfk/e7svuHtrIPcI4v1kCrI8HkOO8BLdmgVOcHLRappmLc0yBKIKYuMELABPO4kw15FjiqMNkyZqoALYACgiMhcNVU+bLr8OHXJ+3b96wxBzU115/lOBP/QJkHQgWk8vMHXDe30PdVylxvMHCfBaNvrMPljQKi5ttxSqnrZktsm18gRNntMEebg0TjWpQCi+G7KuN72Xt9fegnth87lGeyd7JKSWpZYp5jjX+c8kgcN+mpR6TnvzYmmXza+Fhal1iZshyrBgVJSXfv9u3p6YRsPlEGPxC0HhggDAMKCKQSbCYQE2hlTnHSuOKJeuJpJTsfbm6uXNZQ37VZiNJPKCA+tmL4EmS5yLP+0n2sHqUbpRyu8L1+DJhP5ouDdee2U5uNYdgO11CUOgLJkMLlCxwfl/TNYAYYNwRmGsYuBBH4jYdY8JVL+GjjXzyjX6BnUjEXJMfhYFFAsPOKESe4DudHlbmC6AhMIw/1uNUJ88nrPzU1334W9kJA2sgmBzeDsIrq9hESPwBOLwQ8Kc4mkFlc8Bc+0xwL3MAs51MKXh8irfJrZs/ef+6hw3++0vM6tmiShUvg1kAcVHEc0Kwx9S04KNh/anyAmTQWqlRF7/0bSaP0yKH7sRmvQsAzwgw5hHiuKUBP/PBCIVxxGBJmKLimDuhWBOgChVpgacDmA1NwJNTSwl0999AjOi9/jsqNwQTnMU4tySmMBbcCqbOQoPDESE7kBbg3zbQr998HFb2ATipibCn8A+Lg2CcFsz6CHNb5A56be9z3PbQphggYteB7MJpBEoN1Zgk424bL5O3tL/bsaF7/yVwuc3HOyz0rldzp+v4eMGJvulLCr9zjSd8UMGt7lOftAbXfI139pvTUm1rKvYx19Ju3knxNLnfkCa1yMAeoMFTDLwGEwAJVICKFgvM2nUwDbgbhiicWFAgkDT4H7sYx0FzZ43qdG1Mt+6/P5tuvdHMdP1UwKU1cICPG90Y/gPZIeNSYYGpSZjO5XPfadPqRfrtzYL+/0S0cGkfNAxOU2t5k1Y/MCS/gDfWJdssiYxXcUKojO3Zsu29OVc01dZYeP58oUU6YB9O3cFLS4tkuj3b/uiLGhtjeW8XmzdtXfJgDGGKbkM6YcfV0zss+BIQvA/NlBTJi7AJy43gosJjwgyQsfAfQoBxeF9iPg7btvzxgT5pWVV1RZ1mT5sMl5WYMNADGrzkg1DKv9cEOKTPPv/HGD8HC9Aed07CqjQo2Ey2zln4+k22eWNivLAa4Jh6NTtlpcRoBI0h8Tz3T1PTNi8LmdzAMwARl/4gKFmgitW0x/uqgqTgIJ/JeJpiD6kvB4fqe3xI2vYMiwLT2niEaEwP0GRDgWWW3TK+7fHLYfkLgop2g8ZUaPBl6eJB/cEkHnw9a30ExAKp1/gxjQtzpwTSb8ej4GJvwYm3ttXVBl8GRSFxd2tkZ3cSt2DmUQDyubQgJ821lZbQx7PIOioBxRnV1X/28ZcUegHgVrBFmxOCPfC+nlfuQ9uUWyERaXOtoxrYjQmXLxxFLf4Rx5yYhYlMxGYEwE4Sf61xPx2daW9c/bkYeAvW1X/iKzyvOUjwPMZAAlgevoCgNVgw0yPMdkIeDz7+RfuDJ8JIh0dCwrITq8RukOvxsMvnAlrD6tEZDwwJbyoZHtXtoa8vODY8bVz9xYuS7vux8iuJrebjXCmyBMDYCGfIKESlrZGVlu2xn2m7KJu4W8dgOqLuXWXEgPsbs0N1zgPg9m4D4T+B4JwKw6p+UUh8HWl8E1P4YhN+Xce0soL64CLLVj2mlLgJ/Muj7PgOhVJfjM/9SIorrfzrgyJGsYHb2Murwf8Bzw4DGxtuk67mf9r3OxxQ5CikjBr/hmjUV4BliNhNWOWUiTlkEshr0FznoZUFGqGUud+ARSrctg95B0HsCpFL3XZpOri5N71hT2pKyyn2d7VYq96vm5m+UtjSvKW9L3Vb+RsuGW8LuwwM1VkUHDytPUwhtUQaajseGAYh0+oH89h33XC1deTFow6tgemSw6ohZKWSAuKSAS7EaLBOBTEpSz8tmX83njl6STt+/JJ3+BeTbRQFvHBbMN2zqUwsIiPF537Ze0HCHbhAil0HlwDdIT4z581eBZK3qfe6hgPcM+vYF5ig4l+GvP/7aPjDLHcEjDiE5q1h19eGZEcv+qFT6HELj5ZBMA4U8yDHyHRCtvgoJ4fPp9Jg3RrpyOhAN9V/thKH/0NS05v1hlUFV1eIZkciklZawz4ObgoPgGc/v+lF3Z2p1Yd2nru6KsZRP26Wkvy6Z/NY3sA79gvTFg8rPHkynH74J66ZOvTQaK5mxlDNxFWjtWM18X3qZV738gZt37nwyiX0KqK7+/IdsUfotyI0mBwIo00e69y6PR8dc4DBnqSZRmIsnPdf9BWUHv5BMPtpv46q6+qZLhUNu5dSaBJlzh+9n1ieT5Q8V6DR53oWxMfkzu6Trbkym1i4fgku3qXSatMLB/cH53x4lsfHXSZK7wPX8n4OiHvS1Pse2S79UVjG7ct8+siToVYbvVAMCGVgAWfmfaekmsJH/lveOvs9UAuLx8e8GmVvl+e7LoG8/81x6BhORiyLOGc8Bc+bu2bPFLIPOmnXdu7hV+ZRSQvpudyOIXJTRivkVpWf8DoSES4/t1frwK4RE3kV57Arljx0Pl/UmnYnqpddpEV0vPbVLafdlzflcwcs3JOoPzEjuIDeH3QzAiIe/pwHMWtQA7Fep2zs7WhOp1NolqdRdt7a23H2+UplXuMalhb4mANdaDQPoHxNTv8609THt5a7atev7zaYZkEx++zc9nb+fk06u+0RT891fS6fvuoqozFc4FdMibOzMsBthonyxZq7tybcua0mtvSiVvAfu1X6jICWCeHRvXPW8O5lc/+lksu1sX3e9TIn9wRkzFppXU/CNEnCTq8Awv05U19xUy9pFLc2/nefr3HOEVNwAzO1dLTakN4729GAA0N/Y/344lHy6q2BqQuBGxq9h2nZDQ9MxzcUUnimQ3i/+B2exm3Myd3uydf3TYWsB+i9/adwTHhu4bvRVD8ILybLjwirChVtNfWdva+uBF8MqCDK8nyqSAb+Xfe611LqDQe1mUEj/B5xry3HcMqxhjqj1CB+rSeaH6E9NN9IolTryCBfcsRnBTag+CLT2lDMAN1ugHMeA6dMXVtbU3Hhrff0tLzTMWfkS/KLEXQG8CnQ3BERk2vNIgovIwwrSSK3lIGZ1Aa9O3LggUXPzTxMNK1+sa/jyi5blfJsa59+Hl4RzSlUHELjXr/l+CcTaTFLO++3/CpHJCfMnmLjHQIglyqYIanFFs302fjC1tXai1yWC1ZiKvXgfuG248nx6mKABGoDJiuNMeYkx50tadx+k5GgbY0fTQI5DYZdeKEjhLBG/GJxlChzvzx1RelP1tOWzw2aD2TXVX6ck9jhoSozozp2CdrQR4oFGDPq3FscJA8oI3KZ/PS4caLD0Lr4nBITWoE9IzQHsx/1fyK+A4n1eVsChgk3C00IDgt2OPujpGTsHMu05Unbd0Nz8wOXbtz947fbtG5cwyp4HqxH2CmA2fyQ7oPzuy6SbWQGnksTsu6Ep7LiK2YxdR3z3hWTyrvOTOzZ8btv2h5dkpPdNePx+RMW5AMKzAnrQRiKjw/NjCM24gdai3VcQM/qRGWGVAQU/g3sMnspjUGOA705BMmqOTwsNAPSjKqR9NuegtJbbu3mNZkQz9QEMh8MK0gkf3Cbk1tHvtbZ++82dOzfuIqRjPaPRC6qrl/x70KsJ8kcSZZzjpm8vdSMs/68Md8MI73NvXI4cKA4GYPf6a6mPKZF5SSswQd0VdAdETUcZsS8JcgXEAk50dBHEvJ6WefM3Z5xHkMmUcWEuPPUagAXENjgL4Om2HSBKhyw6ZWNN3Q23zK674XOJutlbtYqeXdjtRJTBxzKviRx7pbWnZ/8aJr291KpYF7zrutn3dM9TiomLa2tXfKe6dsWiRM2XN3BRvppSt/B3gQaYaoIoDGAAbiUKsEC8PwP8UvxTYkgrgkB4z2/vzSqZX8NEyfu6eyp/Vz/n64/WNdT+F+Oxy4jfvamt7Yndph+GvJrud3X8kpq6rwZrQacSoLaNnp//Q3hqAFl1Zya//wJFjrZG7MrVpZEJaznLpjTJ3eh5+V+OH/+W0V+ts64nMy/n88fUGx/QV13LtZJ7OI+bXEC5/nKq8z9wrMqFsciE73Gh3yW9jkXKY69AHARONwAE/6/n3eyA/w2lK+96uZdz+e5+CZtW2bc8N/+Sr1mvliaTa9d58uByLlhcCL7YEmqW5+1fPXFy+fVhF4Oc3HOV4H5bRWn8A/8PhqX93A1U5BcAAAAASUVORK5CYII=\""
							+ " alt=\"View Details Button\" height=\"36\">\r\n"
					//		+ "                            </a>\r\n"
							+ "                        </td>\r\n"
											
							
							+ "                    </tr>\r\n" + "                </table>\r\n" + "\r\n"
							+ "                <br>\r\n" + "                <br>\r\n" + "                <br>\r\n"
							+ "\r\n" + "                <table style=\"width: 600px; \">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <td cellpadding=\"20\" style=\"background-color:#2d2e80; height: 28px; width: 100%; text-align: right; padding-right: 20px;\">\r\n"
							+ "                            <a style=\"color: white; display:inline-block; text-decoration: none; font-size: 11px; font-weight:normal;\" target=\"_blank\" href=\"https://takamol.sa/ \"></a>\r\n"
							+ "                        </td>\r\n" + "                    </tr>\r\n" + "\r\n"
							+ "                </table>\r\n" + "                <!-- End of Content-->\r\n" + "\r\n"
							+ "\r\n" + "            </td>\r\n" + "        </tr>\r\n" + "    </table>\r\n"
							+ "</body>\r\n" + "\r\n" + "</html>";

					body_en = "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Transitional//EN\" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd\">\r\n"
							+ "<html xmlns=\"http://www.w3.org/1999/xhtml\">\r\n" + "\r\n" + "<head>\r\n"
							+ "    <meta http-equiv=\"Content-Type\" content=\"text/html; charset=utf-8\">\r\n"
							+ "    <!--[if !mso]><!-->\r\n"
							+ "    <meta http-equiv=\"X-UA-Compatible\" content=\"IE=edge\">\r\n"
							+ "    <!--<![endif]-->\r\n"
							+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
							+ "    <title>Takamol Dynamics Notifications</title>\r\n" + "</head>\r\n" + "\r\n"
							+ "<style>\r\n" + "    body {\r\n"
							+ "        font-family: Arial, Helvetica, sans-serif;\r\n" + "        font-size: 12px;\r\n"
							+ "        text-align: left;\r\n" + "    }\r\n" + "</style>\r\n" + "\r\n" + "\r\n"
							+ "<body style=\"padding: 0; margin: 0 !important;\" dir=\"ltr\">\r\n" + "\r\n"
							+ "    <table style=\"width: 600px; margin: 0 auto; border: 1px solid #2d2e80; padding: 12px;\">\r\n"
							+ "        <tr>\r\n" + "            <td>\r\n" + "\r\n"
							+ "                <table style=\"margin: 0;width: 600px; height: 73px; border-collapse: collapse;\">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <th style=\"background-color: #2d2e80; width: 60%; padding: 12px 0px 10px 40px; font-size: 16px; color: #f3ce5f; font-weight: 600; text-align: left;\">\r\n"
							+ "                            Request Notifications\r\n"
							+ "                        </th>\r\n"
							+ "                        <td style=\"background-color: #2d2e80; padding: 12px 40px 10px 0px; text-align: right;\">\r\n"
							+ "                            <img src= "
							+ "\"data:image/png;base64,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\""
							+ " alt=\"Takamol Logo\" height=\"40\" style=\"height: 40px; width: auto;\">\r\n"
							+ "                        </td>\r\n" + "                    </tr>\r\n" + "\r\n"
							+ "                </table>\r\n" + "                <br>\r\n" + "                <br>\r\n"
							+ "                <table style=\"width: 600px; text-align: left; font-size: 13px;\">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <td style=\"padding: 10px 10px 15px 10px;\">You have a new Request</td>\r\n"
							+ "                    </tr>\r\n" + "                </table>\r\n"
							+ "                <br>\r\n" + "\r\n"
							+ "                <table style=\"text-align: left; width: 100%;border: 1px solid #dddddd; background-color: #f8f8f8; \">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <th style=\"width: 20%; padding: 10px 5px 10px 10px; text-align: left;color: #5a5cff; font-size: 14px;\">Subject:</th>\r\n"
							+ "                        <td colspan=\"3\" style=\"padding:10px 5px 10px 10px; text-align: left;font-size: 14px;\">"
							+ subjectCorr + "</td>\r\n" + "                    </tr>\r\n"
							+ "                </table>\r\n" + "\r\n"
							+ "                <table style=\"width: 600px !important; \">\r\n" + "                \r\n"
							+ "                    <tr>\r\n" + "                        <td>\r\n"
							+ "                            <table style=\"text-align: left; width: 100%;\">\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">From <br><span style=\"font-size: 10px;color:#aaa\"></span></th>\r\n"
							+ "                                    <td colspan=\"3\"  style=\"padding: 10px 5px 5px 5px; text-align: left;\">"
							+ sendingOrg + "</td>\r\n" + "                                </tr>\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">To <br><span style=\"font-size: 10px;color:#aaa\"></span></th>\r\n"
							+ "                                    <td colspan=\"3\" style=\"padding: 10px 5px 5px 5px; text-align: left;\">"+ (toDept) + "</td>\r\n"
							+ "                                </tr>\r\n" + "                            </table>\r\n"
							+ "                            <br>\r\n" + "\r\n"
							+ "                            <table style=\"text-align: left; width: 100%; \">\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">Request Number</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: left;\">"
							+ refereneceNumber + "</td>\r\n" + "\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">Service Type</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: left;\">"+Service_Type+"</td>\r\n"
							+ "                                </tr>\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">Due Date</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: left;\">"
							+ creationDate + "</td>\r\n" + "\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">Request Status</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: left;\">New</td>\r\n"
							+ "                                </tr>\r\n" + "                            </table>\r\n"
							+ "\r\n" + "                            <br>\r\n" + "                            <br>\r\n"
							+ "\r\n"
							+ "                            <table style=\"width: 100%; text-align: left; border-collapse: collapse; \">\r\n"
							+ "                                <tr>\r\n"
							+ "                                    <td colspan=\"2 \" style=\"border-top: 1px solid #dddddd; width: 100%; padding-top: 15px; \"></td>\r\n"
							+ "                                </tr>\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <td style=\" padding: 10px 5px 5px 10px; text-align: left;\">To access the system, please click the button :   "
							
							+ "<a href=\"https://dms.takamol.sa/\" "
							+ "style=\"color:#2d2e80; text-decoration:underline; font-size:12px; \">"
							+ "Go To The System"
							+ "</a>\r\n"
							
							
							+ "</td>\r\n"
							+ "                                </tr>\r\n" + "                            </table>\r\n"
							+ "                        </td>\r\n" + "                    </tr>\r\n"
							+ "                </table>\r\n" + "                <table>\r\n"
							+ "                    <tr>\r\n"
							+ "                        <td style=\" padding: 10px 5px 5px 10px; text-align: left;\">\r\n"
						//	+ "                            <a href=\"https://dms.takamol.sa\">\r\n"
							+ "                                <img src= "
							+ "\"data:image/png;base64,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\""
							+ " alt=\"View Details Button\" height=\"36\">\r\n"
						//	+ "                            </a>\r\n"
							+ "                        </td>\r\n"
							+ "                    </tr>\r\n" + "                </table>\r\n" + "\r\n"
							+ "                <br>\r\n" + "                <br>\r\n" + "                <br>\r\n"
							+ "\r\n" + "                <table style=\"width: 600px; \">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <td cellpadding=\"20\" style=\"background-color:#2d2e80; height: 28px; width: 100%; text-align: left; padding-left: 20px;\">\r\n"
							+ "                            <a style=\"color: white; display:inline-block; text-decoration: none; font-size: 11px; font-weight:normal;\" target=\"_blank\" href=\"https://takamol.sa/ \"></a>\r\n"
							+ "                        </td>\r\n" + "                    </tr>\r\n" + "\r\n"
							+ "                </table>\r\n" + "                <!-- End of Content-->\r\n" + "\r\n"
							+ "\r\n" + "            </td>\r\n" + "        </tr>\r\n" + "    </table>\r\n"
							+ "</body>\r\n" + "\r\n" + "</html>";


					String value = "Document Management System - Request No. (" + refereneceNumber + ") New Request ";
					String body = body_en;
					if (lang.equalsIgnoreCase("AR")) {
						value = "طلب جديد فى نظام إدارة الوثائق رقم (" + refereneceNumber + ")";
						body = body_ar;
					}

					/* byte[] ptext = value.getBytes(); */
					String subjectMail = value;
					ArrayList<ESURI> att = new ArrayList();
					if (!toEmail.equalsIgnoreCase("")) {
						System.out.println("-------------------------"+fromUser +"------");
						System.out.println("-------------------------"+toEmail +"------");
						System.out.println("-------------------------"+subjectMail +"------");
						CTSMail ctsMail = new CTSMail(fromUser, toEmail, "", subjectMail, body, att);
						ctsMail.send();
					}

				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	private void sendFastReplyNotification() {
		try {
			JSONObject jsonOb = new JSONObject(data);

			String referenceNumber = jsonOb.getString("REFERENCE_NUMBER");
			String subject = jsonOb.getString("SUBJECT");
			String transferToDept = jsonOb.getString("TRANSFER_TO_DEPT");

			String transferToUser = null;
			if (jsonOb.has("TRANSFER_TO_USER")) {
				transferToUser = jsonOb.getString("TRANSFER_TO_USER");
			}

			String transferToUserId = null;
			if (jsonOb.has("TRANSFER_TO_USER_ID")) {
				transferToUserId = jsonOb.getString("TRANSFER_TO_USER_ID");
			}

			String transferToDeptId = jsonOb.getString("TRANSFER_TO_DEPT_ID");

			String toEmail = "";
			if (transferToUserId != null) {
				if (CTSUtilities.checkServiceEmail(transferToUserId)) {
					UserAPI userAPI = new UserAPI(Long.parseLong(transferToUserId));
					toEmail = userAPI.getUser().getUserEMail();
				}
			} else {
				List<String> list = CTSTransferEntity.getStructReceiversForStructure(transferToDeptId);
				List<Object> listTo = new ArrayList();
				for (String user : list) {
					if (CTSUtilities.checkServiceEmail(user)) {
						String email = new UserAPI(Long.parseLong(user)).getUser().getUserCode();
						listTo.add(email);
					}
				}
				if (!listTo.isEmpty()) {
					String usersCode = "'";
					usersCode += StringUtils.join(listTo, "','");
					usersCode += "'";
					listTo = new ArrayList();
					HashMap<String, String> map = getEmailsAfterCheckingDelegation(usersCode);
					for (String user : list) {
						if (CTSUtilities.checkServiceEmail(user)) {
							String email;
							String code = new UserAPI(Long.parseLong(user)).getUser().getUserCode();
							if (map.get(code) != null)
								email = map.get(code);
							else
								email = new UserAPI(Long.parseLong(user)).getUser().getUserEMail();
							listTo.add(email);
						}
					}
					toEmail = StringUtils.join(listTo, ";");
				}
			}

			String dear = "";
			String body = "";
			if (transferToUserId != null) {
				dear = " عزيزي المستخدم " + transferToUser;
			} else {
				dear = " أعزائي مستخدمي إدارة " + transferToDept;
			}

			body = "<html lang='ar' dir='rtl'>" + "<head>" + "<title></title> " + "</head> " + "<body>    "
					+ "		<table border= '0'  cellspacing= '0'  cellpadding= '0'  style= 'width: 100%; font-family: Calibri;font-size: 18px' >    "
					+ "        	<tr> " + "            	<td></td>    " + "            </tr>    " + "            <tr>"
					+ "            	<td style= 'padding: 10px 10px 10px 10px; text-align: justify;' >      " + dear
					+ "<br/>" + "السلام عليكم و رحمة الله و بركاته" + "<br/>"
					+ "نود اشعارك ان الطلب ادناه متأخرة ويجب اخاذ الاجراء عليها" + "                </td>"
					+ "			</tr>" + "            <tr>"
					+ "            <td style= 'padding: 10px 20px 10px 20px; text-align: right;' >  "
					+ "            	<table border= '0'  style= ' width: 100%; font-family:Calibri;font-size: 16px' > "
					+ "                  <tbody style= 'background-color: #efefef; line-height: 30px;' >   "
					+ "                  	<tr>  "
					+ "                        <td style= 'background-color: #efefef;width:100px;padding: 0px 20px' >  "
					+ "                            	<b>رقم الطلب</b>  " + "                        </td> "
					+ "                        <td style= 'padding: 0px 20px'> " + referenceNumber + " </td> "
					+ "                    </tr>" + "                    <tr>    "
					+ "                        <td style= 'background-color: #efefef;width:100px;padding: 0px 20px' > "
					+ "                            	<b>الموضوع</b> " + "                        </td> "
					+ "                        <td style= 'padding: 0px 20px'>" + subject + "</td>"
					+ "                    </tr>" + "    <tr>   "
					+ "    		<td style= 'padding: 10px 10px 20px 10px; text-align: justify;' >"
					+ "                   <a href= 'http://cts.momra.gov.sa' target= _blank>"
					+ "الدخول السريع للطلب  " + "  </a>   <br/><br />تقبل تقديرنا  " + "            </td>    "
					+ "     </tr>  " + "		</table> " + "</body> " + "</html>";
			String value = "CMS - Request No. " + referenceNumber + " New Request ";
			/* byte[] ptext = value.getBytes(); */
			String subjectMail = value;
			ArrayList<ESURI> att = new ArrayList();
			if (!toEmail.equalsIgnoreCase("")) {
				CTSMail ctsMail = new CTSMail("cms@takamol.sa", toEmail, "", subjectMail, body, att);
				ctsMail.send();
			}

		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	private void sendExpertsNotification() {
		try {
			JSONObject jsonOb = new JSONObject(data);

			String referenceNumber = jsonOb.getString("REFERENCE_NUMBER");
			String subject = jsonOb.getString("SUBJECT");

			String toEmail = "";

			if (referenceNumber != null && !referenceNumber.equalsIgnoreCase("")) {
				List<String> list = CTSTransferEntity.getStructReceiversForStructure("" + 8542);
				List<Object> listTo = new ArrayList();
				for (String user : list) {
					if (CTSUtilities.checkServiceEmail(user)) {
						String email = new UserAPI(Long.parseLong(user)).getUser().getUserCode();
						listTo.add(email);
					}
				}
				if (!listTo.isEmpty()) {
					String usersCode = "'";
					usersCode += StringUtils.join(listTo, "','");
					usersCode += "'";
					listTo = new ArrayList();
					HashMap<String, String> map = getEmailsAfterCheckingDelegation(usersCode);
					for (String user : list) {
						if (CTSUtilities.checkServiceEmail(user)) {
							String email;
							String code = new UserAPI(Long.parseLong(user)).getUser().getUserCode();
							if (map.get(code) != null)
								email = map.get(code);
							else
								email = new UserAPI(Long.parseLong(user)).getUser().getUserEMail();
							listTo.add(email);
						}
					}
					toEmail = StringUtils.join(listTo, ";");
				}
			}

			String dear = "";
			String body = "";

			dear = " أعزائي مستخدمي إدارة صادر ووارد  هيئه الخبراء ";

			body = "<html lang='ar' dir='rtl'>" + "<head>" + "<title></title> " + "</head> " + "<body>    "
					+ "		<table border= '0'  cellspacing= '0'  cellpadding= '0'  style= 'width: 100%; font-family: Calibri;font-size: 18px' >    "
					+ "        	<tr> " + "            	<td></td>    " + "            </tr>    " + "            <tr>"
					+ "            	<td style= 'padding: 10px 10px 10px 10px; text-align: justify;' >      " + dear
					+ "<br/>" + "السلام عليكم و رحمة الله و بركاته" + "<br/>" + "نود اشعارك ان الطلب   "
					+ "                </td>" + "			</tr>" + "            <tr>"
					+ "            <td style= 'padding: 10px 20px 10px 20px; text-align: right;' >  "
					+ "            	<table border= '0'  style= ' width: 100%; font-family:Calibri;font-size: 16px' > "
					+ "                  <tbody style= 'background-color: #efefef; line-height: 30px;' >   "
					+ "                  	<tr>  "
					+ "                        <td style= 'background-color: #efefef;width:100px;padding: 0px 20px' >  "
					+ "                            	<b>رقم الطلب</b>  " + "                        </td> "
					+ "                        <td style= 'padding: 0px 20px'> " + referenceNumber + " </td> "
					+ "                    </tr>" + "                    <tr>    "
					+ "                        <td style= 'background-color: #efefef;width:100px;padding: 0px 20px' > "
					+ "                            	<b>الموضوع</b> " + "                        </td> "
					+ "                        <td style= 'padding: 0px 20px'>" + subject + "</td>"
					+ "                    </tr>" + "    <tr>   "
					+ "    		<td style= 'padding: 10px 10px 20px 10px; text-align: justify;' >"
					+ "                   <a href= 'http://cts.momra.gov.sa' target= _blank>"
					+ "الدخول السريع للطلب  " + "  </a>   <br/><br />تقبل تقديرنا  " + "            </td>    "
					+ "     </tr>  " + "		</table> " + "</body> " + "</html>";
			String value = "CMS - Request No. " + referenceNumber + " New Request ";
			/* byte[] ptext = value.getBytes(); */
			String subjectMail = value;
			ArrayList<ESURI> att = new ArrayList();
			if (!toEmail.equalsIgnoreCase("")) {
				CTSMail ctsMail = new CTSMail("cms@takamol.sa", toEmail, "", subjectMail, body, att);
				ctsMail.send();
			}

		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	private String replaceCharacters(String param) {
		return param.replaceAll("0", "\\\u0660").replaceAll("1", "\\\u0661").replaceAll("2", "\\\u0662")
				.replaceAll("3", "\\\u0663").replaceAll("4", "\\\u0664").replaceAll("5", "\\\u0665")
				.replaceAll("6", "\\\u0666").replaceAll("7", "\\\u0667").replaceAll("8", "\\\u0668")
				.replaceAll("9", "\\\u0669");
	}

	private HashMap<String, String> getEmailsAfterCheckingDelegation(String usersCode) {
		DBUtil db = null;
		ResultSet rs = null;
		HashMap<String, String> map = new HashMap<String, String>();
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		try {
			db = new DBUtil("CTS");
			String sqlQuery = "SELECT EMAIL ,d.USER_ID as USERCODE " + "FROM CTS_USER_DELEGATION d join " + portalSchema
					+ ".CSUSER u on d.DELEGATE_ID = u.USERCODE  " + "WHERE  d.USER_ID in  (" + usersCode + ") "
					+ "and CONVERT(VARCHAR(10), CONVERT(DATE,d.START_DATE, 103), 120)  <= CAST(GETDATE() AS DATE)  and CONVERT(VARCHAR(10), CONVERT(DATE,d.END_DATE, 103), 120) >= CAST(GETDATE() AS DATE)";
			System.out.println(">>>>>>>>>>>>>sqlQuery = " + sqlQuery);

			rs = db.execQuery(sqlQuery);
			while (rs.next()) {
				map.put(rs.getString("USERCODE"), rs.getString("EMAIL"));
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
		return map;
	}

	private void sendMailToManagers() {
		DBUtil dbUtil = null;
		ResultSet rs = null;
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		HashMap<String, String> roleList = new HashMap<String, String>();
		try {
			JSONObject jsonOb = new JSONObject(data);
			roleList = new Gson().fromJson(jsonOb.get("roles").toString(), HashMap.class);

			for (String role : roleList.keySet()) {
				dbUtil = new DBUtil("CTS");
				String query = "select  " + "U.EMAIL, " + "R.DESCRIPTION_AR " + "from  " + "" + portalSchema
						+ ".csuserroles UR  " + "left join " + portalSchema + ".csrole R on (R.dkey = UR.ROLEKEY)  "
						+ "left join " + portalSchema + ".CSUSER U on (U.dkey = UR.USERKEY) " + "where  "
						+ "UR.IS_MANAGER = 'true'  " + "and U.SRV_EMAIL = 'true' " + "and U.EMAIL is not null "
						+ "and R.name='" + role + "'";

				rs = dbUtil.execQuery(query);

				while (rs.next()) {
					String dear = " مدير إدارة " + rs.getString("DESCRIPTION_AR") + " ";
					String body = "<html lang='ar' dir='rtl'>" + "<head>" + "<title></title> " + "</head> "
							+ "<body>    "
							+ "		<table border= '0'  cellspacing= '0'  cellpadding= '0'  style= 'width: 100%; font-family: Calibri;font-size: 18px' >    "
							+ "        	<tr> " + "            	<td></td>    " + "            </tr>    "
							+ "            <tr>"
							+ "            	<td style= 'padding: 10px 10px 10px 10px; text-align: justify;' >      "
							+ dear + "<br/>" + "السلام عليكم و رحمة الله و بركاته" + "<br/>" + "نود اشعارك انه يوجد "
							+ roleList.get(role) + " غير مستلمة في الادارة " + rs.getString("DESCRIPTION_AR") + "   "
							+ "                </td>" + "			</tr>" + "            <tr>"
							+ "            <td style= 'padding: 10px 20px 10px 20px; text-align: right;' >  "
							+ "            	<table border= '0'  style= ' width: 100%; font-family:Calibri;font-size: 16px' > "
							+ "                  <tbody style= 'background-color: #efefef; line-height: 30px;' >   "
							+ "    <tr>   "
							+ "    		<td style= 'padding: 10px 10px 20px 10px; text-align: justify;' >"
							+ "                   <a href= 'http://cts.momra.gov.sa' target= _blank>" + "  "
							+ "  </a>   <br/><br />تقبل تقديرنا  " + "            </td>    " + "     </tr>  "
							+ "		</table> " + "</body> " + "</html>";
					ArrayList<ESURI> att = new ArrayList();
					CTSMail ctsMail = new CTSMail("cms@takamol.sa", rs.getString("EMAIL"), "", "معاملات متأخرة", body,
							att);
					ctsMail.send();
				}

			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			DBUtil.close(dbUtil);
			DBUtil.closeRS(rs);
		}
	}

	private void sendDelegationMail() {
		try {
			JSONObject jsonOb = new JSONObject(data);

			String fromUserCode = jsonOb.getString("FROM_USER_CODE");
			String toUserCode = jsonOb.getString("TO_USER_CODE");
			String toUserId = jsonOb.getString("TO_USER_ID");
			String startHijriDate = jsonOb.getString("START_HIGRI_DATE");
			String endHijriDate = jsonOb.getString("END_HIGRI_DATE");
			if (endHijriDate == null || "".equals(endHijriDate)) {
				endHijriDate = "غير محدد";
			}
			String type = jsonOb.getString("TYPE");

			String toEmail = "";
			if (CTSUtilities.checkServiceEmail(toUserId)) {
				UserAPI userAPI = new UserAPI(Long.parseLong(toUserId));
				toEmail = userAPI.getUser().getUserEMail();
			}
			String dear = "";
			String body = "";

			dear = " عزيزي المستخدم " + toUserCode;

			body = "<html lang='ar' dir='rtl'>" + "<head>" + "<title></title> " + "</head> " + "<body>    "
					+ "		<table border= '0'  cellspacing= '0'  cellpadding= '0'  style= 'width: 100%; font-family: Calibri;font-size: 18px' >    "
					+ "        	<tr> " + "            	<td></td>    " + "            </tr>    " + "            <tr>"
					+ "            	<td style= 'padding: 10px 10px 10px 10px; text-align: justify;' >      " + dear
					+ "<br/>" + "السلام عليكم و رحمة الله و بركاته" + "<br/>" + "نود اشعارك انه تم تفويضك من قبل "
					+ fromUserCode + " من تاريخ " + startHijriDate + " الى تاريخ " + endHijriDate
					+ "                </td>" + "			</tr>" + "</body> " + "</html>";
			String value = "Document Management System - " + type + " Delegation From " + fromUserCode;
			String subjectMail = value;
			ArrayList<ESURI> att = new ArrayList();
			if (!toEmail.equalsIgnoreCase("")) {
				CTSMail ctsMail = new CTSMail("cms@takamol.sa", toEmail, "", subjectMail, body, att);
				ctsMail.send();
			}

		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}
	
	private void sendApproveDocumentMail() {
		try {
			
			JSONObject jsonOb = new JSONObject(data);
			
			String lang =  jsonOb.getString("language");
			
			String userid =  SqlTool.selectOneString("CTS", "select TRANSFER_FROM_ID from CTS_TRANSFER where DKEY = "+jsonOb.getString("transferId"));
			String ReferenceNumber =  SqlTool.selectOneString("CTS", "select REFERENCE_NUMBER from CSFOLDER where DKEY = "+jsonOb.getString("folderId"));
			
			String UserFullName_ar =  SqlTool.selectOneString("dPortal", "select CONCAT(FIRSTNAME_AR,' ',LASTNAME_AR) as FULLNAME  from CSUSER where dkey = "+userid);
			String UserFullName_en =  SqlTool.selectOneString("dPortal", "select CONCAT(FIRSTNAME,' ',LASTNAME) as FULLNAME  from CSUSER where dkey = "+userid);
			
			String ApprovedbyUserFullName_ar = SqlTool.selectOneString("dPortal", "select CONCAT(FIRSTNAME_AR,' ',LASTNAME_AR) as FULLNAME  from CSUSER where dkey = "+jsonOb.getString("userId"));
			String ApprovedbyUserFullName_en = SqlTool.selectOneString("dPortal", "select CONCAT(FIRSTNAME,' ',LASTNAME) as FULLNAME  from CSUSER where dkey = "+jsonOb.getString("userId"));

			if (lang.equalsIgnoreCase("AR")) {
				ReferenceNumber = replaceCharacters(ReferenceNumber);
				}

			String toEmail = "";
			if (CTSUtilities.checkServiceEmail(userid)) {
				UserAPI userAPI = new UserAPI(Long.parseLong(userid));
				toEmail = userAPI.getUser().getUserEMail();
			}
			String dear_ar = "";
			String dear_en = "";
			String body = "";
			String body_ar = "";
			String body_en = "";

			dear_ar = " عزيزي المستخدم   " + UserFullName_ar;
			
			dear_en = " Dear   " + UserFullName_en;

			
			 body_ar = ""
					+ "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Transitional//EN\" "
					+ "\"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd\">\r\n"
					+ "<html xmlns=\"http://www.w3.org/1999/xhtml\" lang=\"ar\">\r\n"
					+ "<head>\r\n"
					+ "    <meta http-equiv=\"Content-Type\" content=\"text/html; charset=utf-8\">\r\n"
					+ "    <meta http-equiv=\"X-UA-Compatible\" content=\"IE=edge\">\r\n"
					+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
					+ "    <title>Takamol Dynamics Notifications</title>\r\n"
					+ "    <style>\r\n"
					+ "        body { font-family: Arial, Helvetica, sans-serif; font-size: 12px; "
					+ "               text-align: right; direction: rtl; }\r\n"
					+ "    </style>\r\n"
					+ "</head>\r\n"
					+ "<body style=\"padding:0; margin:0 !important;\" dir=\"rtl\">\r\n"

					+ "    <table style=\"width:600px; margin:0 auto; border:1px solid #2d2e80; padding:12px;\">\r\n"
					+ "        <tr><td>\r\n"

					+ "            <table style=\"margin:0; width:600px; height:73px; border-collapse:collapse;\">\r\n"
					+ "                <tr>\r\n"
					+ "                    <th style=\"background-color:#2d2e80; width:60%; padding:12px 40px 10px 0; "
					+ "                        font-size:16px; color:#f3ce5f; font-weight:600; text-align:right;\">\r\n"
					+ "                        إشعارات الطلبات\r\n"
					+ "                    </th>\r\n"
					+ "                    <td style=\"background-color:#2d2e80; padding:12px 0 10px 40px; text-align:left;\">\r\n"
					+ "                            <img src= "
					+ "\"data:image/png;base64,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\""
					+ "                             alt=\"Takamol Logo\" height=\"40\" style=\"height:40px; width:auto;\">\r\n"
					+ "                    </td>\r\n"
					+ "                </tr>\r\n"
					+ "            </table>\r\n"

					+ "            <br><br>\r\n"

					 +"<table border='0' cellspacing='0' cellpadding='0' style='width:100%; font-size:13px;'>\n" +
					 "    <tr><td></td></tr>\n" +
					 "    <tr>\n" +
					 "        <td style='padding:10px; text-align:justify;'>\n" +
					             dear_ar+",<br/><br/>\n" +  // تم إضافة فاصلة ومسافة
					 "            السلام عليكم و رحمة الله و بركاته<br/><br/>\n" +
					 "            نود اشعارك انه تم اعتماد الخطاب رقم " + ReferenceNumber + " " +
					 "            من قبل " + ApprovedbyUserFullName_ar + "\n" +
					 "        </td>\n" +
					 "    </tr>\n" +
					 "</table>\n"

					+ "            <table style='width:100%; text-align:right; border-collapse:collapse;'>\r\n"
					+ "                <tr>\r\n"
					+ "                    <td colspan='2' style='border-top:1px solid #ddd; width:100%; padding-top:15px;'></td>\r\n"
					+ "                </tr>\r\n"
					+ "                <tr style='vertical-align:top;'>\r\n"
					+ "                    <td style='padding:10px 5px 5px 10px;'>\r\n"
					+ "                        للوصول إلى النظام الرجاء الضغط على التالي:\r\n"
					+ "                        <a href='https://dms.takamol.sa/' "
					+ "                           style='color:#2d2e80; text-decoration:underline; font-size:13px;'>\r\n"
					+ "                            الدخول إلى النظام\r\n"
					+ "                        </a>\r\n"
					+ "                    </td>\r\n"
					+ "                </tr>\r\n"
					+ "            </table>\r\n"

					+ "            <br/>\r\n"

					+ "            <table style='width:100%;'>\r\n"
					+ "                <tr>\r\n"
					+ "                    <td style='padding:10px 5px 5px 10px; text-align:right;'>\r\n"
					+ "                            <img src= "
					+ "\"data:image/png;base64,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\""
					+ "                             alt=\"Footer Logo\" height='40' style='height:40px; width:auto;'>\r\n"
					+ "                    </td>\r\n"
					+ "                </tr>\r\n"
					+ "            </table>\r\n"
					+ "<br><br>\r\n"
					+ "<table style='width:100%; border-collapse:collapse; margin-top:20px;'>\r\n"
					+ "    <tr>\r\n"
					+ "        <td style='background-color:#2d2e80; padding:15px; text-align:center; "
					+ "                   color:#ffffff; font-size:12px;'>\r\n"					
					+ "        </td>\r\n"
					+ "    </tr>\r\n"
					+ "</table>\r\n"

					+ "        </td></tr>\r\n"
					+ "    </table>\r\n"

					+ "</body>\r\n"
					+ "</html>";

			
			 body_en = ""
					+ "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Transitional//EN\" "
					+ "\"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd\">\r\n"
					+ "<html xmlns=\"http://www.w3.org/1999/xhtml\" lang=\"en\">\r\n"
					+ "<head>\r\n"
					+ "    <meta http-equiv=\"Content-Type\" content=\"text/html; charset=utf-8\">\r\n"
					+ "    <meta http-equiv=\"X-UA-Compatible\" content=\"IE=edge\">\r\n"
					+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
					+ "    <title>Takamol Dynamics Notifications</title>\r\n"
					+ "    <style>\r\n"
					+ "        body { font-family: Arial, Helvetica, sans-serif; font-size: 13px; "
					+ "               text-align: left; direction: ltr; }\r\n"
					+ "    </style>\r\n"
					+ "</head>\r\n"
					+ "<body style=\"padding:0; margin:0 !important;\" dir=\"ltr\">\r\n"

					+ "    <table style=\"width:600px; margin:0 auto; border:1px solid #2d2e80; padding:12px;\">\r\n"
					+ "        <tr><td>\r\n"

					+ "            <table style=\"margin:0; width:600px; height:73px; border-collapse:collapse;\">\r\n"
					+ "                <tr>\r\n"
					+ "                    <th style=\"background-color:#2d2e80; width:60%; padding:12px 0 10px 40px; "
					+ "                        font-size:13px; color:#f3ce5f; font-weight:600; text-align:left;\">\r\n"
					+ "                        Requests Notifications\r\n"
					+ "                    </th>\r\n"
					+ "                    <td style=\"background-color:#2d2e80; padding:12px 40px 10px 0; text-align:right;\">\r\n"
					+ "                        <!-- Add your logo Base64 here -->\r\n"
					+ "                            <img src= "
					+ "\"data:image/png;base64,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\""
					+ "                             alt=\"Takamol Logo\" height=\"40\" style=\"height:40px; width:auto;\">\r\n"
					+ "                    </td>\r\n"
					+ "                </tr>\r\n"
					+ "            </table>\r\n"

					+ "            <br><br>\r\n"

					+ "            <table border='0' cellspacing='0' cellpadding='0' "
					+ "                   style='width:100%; font-size:13px;'>\r\n"
					+ "                <tr><td></td></tr>\r\n"
					+ "                <tr>\r\n"
					+ "                    <td style='padding:10px; text-align:justify;'>\r\n"
					+                         dear_en + "<br/>"
					+ "                        Greetings,<br/><br/>\r\n"
					+ "                        We would like to inform you that the letter with reference number "
					+                         ReferenceNumber 
					+ "                        has been approved by "
					+                         ApprovedbyUserFullName_en 
					+ ".\r\n"
					+ "                    </td>\r\n"
					+ "                </tr>\r\n"
					+ "            </table>\r\n"

					+ "            <table style='width:100%; text-align:left; border-collapse:collapse;'>\r\n"
					+ "                <tr>\r\n"
					+ "                    <td colspan='2' style='border-top:1px solid #ddd; width:100%; padding-top:15px;'></td>\r\n"
					+ "                </tr>\r\n"
					+ "                <tr style='vertical-align:top;'>\r\n"
					+ "                    <td style='padding:10px 10px 5px 5px;'>\r\n"
					+ "                        To access the system, please click the link below:  "
					+ "                        <a href='https://dms.takamol.sa/' "
					+ "                           style='color:#2d2e80; text-decoration:underline; font-size:13px;'>\r\n"
					+ "                             Go to the system \r\n"
					+ "                        </a>\r\n"
					+ "                    </td>\r\n"
					+ "                </tr>\r\n"
					+ "            </table>\r\n"

					+ "            <br/>\r\n"

					+ "            <table style='width:100%;'>\r\n"
					+ "                <tr>\r\n"
					+ "                    <td style='padding:10px 10px 5px 5px; text-align:left;'>\r\n"
					+ "                        <!-- Add your footer logo Base64 here -->\r\n"
					+"<img src= "
							+ "\"data:image/png;base64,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\""
					+ "                             alt=\"Footer Logo\" height='40' style='height:40px; width:auto;'>\r\n"
					+ "                    </td>\r\n"
					+ "                </tr>\r\n"
					+ "            </table>\r\n"

					+ "            <br><br>\r\n"

					+ "            <table style='width:100%; border-collapse:collapse; margin-top:20px;'>\r\n"
					+ "                <tr>\r\n"
					+ "                    <td style='background-color:#2d2e80; padding:15px; text-align:center; "
					+ "                               color:#ffffff; font-size:13px;'>\r\n"
					+ "                    </td>\r\n"
					+ "                </tr>\r\n"
					+ "            </table>\r\n"

					+ "        </td></tr>\r\n"
					+ "    </table>\r\n"

					+ "</body>\r\n"
					+ "</html>";

			
			
			
			
			
			
			
			
			
			
			
			
			
						
			String value = "Document Management System - Approve Document No. (" + ReferenceNumber + ") ";
			 body = body_en;
			if (lang.equalsIgnoreCase("AR")) {
				value = "تم اعتماد مستند في نظام إدارة الوثائق رقم (" + ReferenceNumber + ")";
				body = body_ar;
			}
			
			String subjectMail = value;
			ArrayList<ESURI> att = new ArrayList();
			if (!toEmail.equalsIgnoreCase("")) {
				CTSMail ctsMail = new CTSMail("cms@takamol.sa", toEmail, "", subjectMail, body, att);
				ctsMail.send();
			}

		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}
	private void sendTransferWorkFlow() {
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		String lang =  CurrentESSession.getPreferedUserLanguage();
		try {
		//	JSONObject jsonOb = new JSONObject(data);
			String docId = data;
	//		JSONArray jsonTransfers = jsonOb.getJSONArray("transfers");
			String sql = "select CFT.FOLDER_DUEDATE,CFT.LABEL,CFT.REFERENCE_NUMBER,CFT.Folder_id,CFT.RECEIVE_DATE,CFT.transfer_from_dept_AR,CFT.transfer_from_dept_EN,CFT.TRANSFER_FROM_AR," + 
					"  CFT.TRANSFER_TO_AR,CFT.TRANSFER_TO_DEPT,CFT.TRANSFER_TO_DEPT_ID,CFT.TRANSFER_DATE,CFT.transfer_id,CFT.transfer_recipient_AR,CFT.transfer_recipient_EN,CFT.PARENT_TRANSFER," + 
					"  CDST.NAME_EN as SERVICE_NAME_EN, CDST.NAME_AR AS SERVICE_NAME_AR,CFT.ISCONTACT,CFT.ISEXTERNAL,CFT.TARGET_GROUPS,"
					+ "CFT.PRIORITY,CFT.TYPE,CFT.PRIVACY,CFT.TRANSFER_TO,CFT.userkey   from CTS_FOLDER_TRANSFER CFT "
					+ "left join CTS_DOCUMENT_SERVICE_TYPE CDST on CFT.SERVICE_TYPE = CDST.SERVICE_ID " + 
					"  where CFT.PARENT_TRANSFER ="+docId;
			DBUtil db = new DBUtil("CTS");
			ResultSet rs = db.execQuery(sql);
			while(rs.next()){
				String toEmail = "";
				String toContact = "";
				String refereneceNumber = "";
				String subjectCorr = "";
				String sendingOrg = "";
				String creationDate = "";
				String body_ar = "";
				String body_en = "";
				String isGroup = rs.getString("TARGET_GROUPS");
				String isExternal = rs.getString("ISEXTERNAL");
//				if(rs.getString("ISCONTACT").equalsIgnoreCase("1"))
//					lang = SqlTool.selectOneString("dPortal","select LANGUAGE from  CSUSER where usercode='" + rs.getString("TRANSFER_TO")+"'");
				String priority = rs.getString("PRIORITY");
				String type = rs.getString("TYPE");
				String isContact = rs.getString("ISCONTACT");
//				if ( priority != null && type != null && type.equalsIgnoreCase("Incoming") && !priority.equals("1")
//				) {
//					String fromUser = "cms@takamol.sa";
//
//					if ((isGroup == null) && (!isExternal.equalsIgnoreCase("1"))) {
//						if (isContact.equalsIgnoreCase("1")) {
//							toContact = rs.getString("TRANSFER_TO_AR");
//							String canReciveEmail = SqlTool.selectOneString("dPortal","select SRV_EMAIL from  CSUSER where usercode='" + rs.getString("TRANSFER_TO")+"'");
//							if (canReciveEmail.equalsIgnoreCase("true")) {
//								UserAPI userAPI = new UserAPI(Long.parseLong(rs.getString("userkey")));
//								HashMap<String, String> map = getEmailsAfterCheckingDelegation(
//										"'" + userAPI.getUser().getUserCode() + "'");
//								if (map.get(userAPI.getUser().getUserCode()) != null)
//									toEmail = map.get(userAPI.getUser().getUserCode());
//								else
//									toEmail = userAPI.getUser().getUserEMail();
//							}
//						} else {
//							
//							List<String> list = CTSTransferEntity.getStructReceiversForStructure(rs.getString("TRANSFER_TO_DEPT_ID"));
//							// String roleName = new
//							// RoleAPI(Long.parseLong(recId)).getRole().getRoleName();
//							List<Object> listTo = new ArrayList();
//							for (String user : list) {
//								if (CTSUtilities.checkServiceEmail(user)) {
//									String email = new UserAPI(Long.parseLong(user)).getUser().getUserCode();
//									listTo.add(email);
//								}
//							}
//							if (!listTo.isEmpty()) {
//								String usersCode = "'";
//								usersCode += StringUtils.join(listTo, "','");
//								usersCode += "'";
//								listTo = new ArrayList();
//								HashMap<String, String> map = getEmailsAfterCheckingDelegation(usersCode);
//								for (String user : list) {
//									if (CTSUtilities.checkServiceEmail(user)) {
//										String email;
//										String code = new UserAPI(Long.parseLong(user)).getUser().getUserCode();
//										if (map.get(code) != null)
//											email = map.get(code);
//										else
//											email = new UserAPI(Long.parseLong(user)).getUser().getUserEMail();
//										
//										listTo.add(email);
//									}
//								}
//								toEmail = StringUtils.join(listTo, ";");
//							}
//						}
//					}
//					String toDept = rs.getString("transfer_recipient_EN");
//					String Service_Type = rs.getString("SERVICE_NAME_EN");
//					refereneceNumber =rs.getString("REFERENCE_NUMBER");
//					sendingOrg = rs.getString("transfer_from_AR")+" - "+  rs.getString("transfer_from_dept_EN");
//					subjectCorr = rs.getString("LABEL");
//					creationDate = rs.getString("FOLDER_DUEDATE");
//					if (lang.equalsIgnoreCase("AR")) {
//					refereneceNumber = replaceCharacters(rs.getString("REFERENCE_NUMBER"));
//					sendingOrg =rs.getString("transfer_from_AR")+" - "+ rs.getString("transfer_from_dept_AR");
//					toDept = rs.getString("transfer_recipient_AR");
//					Service_Type = rs.getString("SERVICE_NAME_AR");
//					}	
//					if(toContact!=null && !toContact.isEmpty()){
//						toDept=toContact+" - "+toDept;
//					}
//					String dear = "";
//					if (isContact.equalsIgnoreCase("true")) {
//						dear = " عزيزي المستخدم " + toContact;
//					} else {
//						dear = " أعزائي مستخدمي إدارة " + toDept;
//					}
//					body_ar = "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Transitional//EN\" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd\">\r\n"
//							+ "<html xmlns=\"http://www.w3.org/1999/xhtml\" lang=\"ar\">\r\n" + "\r\n" + "<head>\r\n"
//							+ "    <meta http-equiv=\"Content-Type\" content=\"text/html; charset=utf-8\">\r\n"
//							+ "    <!--[if !mso]><!-->\r\n"
//							+ "    <meta http-equiv=\"X-UA-Compatible\" content=\"IE=edge\">\r\n"
//							+ "    <!--<![endif]-->\r\n"
//							+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
//							+ "    <title>Takamol Dynamics Notifications</title>\r\n" + "</head>\r\n" + "\r\n"
//							+ "<style>\r\n" + "    body {\r\n"
//							+ "        font-family: Arial, Helvetica, sans-serif;\r\n" + "        font-size: 12px;\r\n"
//							+ "        text-align: right;\r\n" + "        direction: rtl;\r\n" + "    }\r\n"
//							+ "</style>\r\n" + "\r\n" + "\r\n"
//							+ "<body style=\"padding: 0; margin: 0 !important;\" dir=\"rtl\">\r\n" + "\r\n"
//							+ "    <table style=\"width: 600px; margin: 0 auto; border: 1px solid #2d2e80; padding: 12px;\">\r\n"
//							+ "        <tr>\r\n" + "            <td>\r\n" + "\r\n"
//							+ "                <table style=\"margin: 0;width: 600px; height: 73px; border-collapse: collapse;\">\r\n"
//							+ "                    <tr>\r\n"
//							+ "                        <th style=\"background-color: #2d2e80; width: 60%; padding: 12px 40px 10px 0; font-size: 16px; color: #f3ce5f; font-weight: 600; text-align: right;\">\r\n"
//							+ "                            إشعارات الطلبات\r\n" + "                        </th>\r\n"
//							+ "                        <td style=\"background-color: #2d2e80; padding: 12px 0 10px 40px; text-align: left;\">\r\n"
//							+ "                            <img src=\"https://takamolholding.com/wp-content/uploads/2023/03/Takamol-logo-white.png\" alt=\"Takamol Logo\" height=\"40\" style=\"height: 40px; width: auto;\">\r\n"
//							+ "                        </td>\r\n" + "                    </tr>\r\n" + "\r\n"
//							+ "                </table>\r\n" + "                <br>\r\n" + "                <br>\r\n"
//							+ "                <table style=\"width: 600px; text-align: right; font-size: 13px;\">\r\n"
//							+ "                    <tr>\r\n"
//							+ "                        <td style=\"padding: 10px 10px 15px 10px;\">لديك طلب جديد</td>\r\n"
//							+ "                    </tr>\r\n" + "                </table>\r\n"
//							+ "                <br>\r\n" + "\r\n"
//							+ "                <table style=\"text-align: right; width: 100%;border: 1px solid #dddddd; background-color: #f8f8f8; \">\r\n"
//							+ "                    <tr>\r\n"
//							+ "                        <th style=\"width: 20%; padding: 10px 10px 10px 5px; text-align: right;color: #5a5cff; font-size: 14px;\">الموضوع:</th>\r\n"
//							+ "                        <td colspan=\"3\" style=\"padding:10px 10px 10px 5px; text-align: right;font-size: 14px;\">"
//							+ subjectCorr + "</td>\r\n" + "                    </tr>\r\n"
//							+ "                </table>\r\n" + "\r\n"
//							+ "                <table style=\"width: 600px !important; \">\r\n" + "                \r\n"
//							+ "                    <tr>\r\n" + "                        <td>\r\n"
//							+ "                            <table style=\"text-align: right; width: 100%;\">\r\n"
//							+ "                                <tr style=\"vertical-align: top; \">\r\n"
//							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">من <br><span style=\"font-size: 10px;color:#aaa\"></span></th>\r\n"
//							+ "                                    <td colspan=\"3\"  style=\"padding: 10px 5px 5px 5px; text-align: right;\">"
//							+ sendingOrg + "</td>\r\n" + "                                </tr>\r\n"
//							+ "                                <tr style=\"vertical-align: top; \">\r\n"
//							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">إلى <br><span style=\"font-size: 10px;color:#aaa\"></span></th>\r\n"
//							+ "                                    <td colspan=\"3\" style=\"padding: 10px 5px 5px 5px; text-align: right;\">"
//							+ (toDept) + "</td>\r\n"
//							+ "                                </tr>\r\n" + "                            </table>\r\n"
//							+ "                            <br>\r\n" + "\r\n"
//							+ "                            <table style=\"text-align: right; width: 100%; \">\r\n"
//							+ "                                <tr style=\"vertical-align: top; \">\r\n"
//							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">رقم الطلب</th>\r\n"
//							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">"
//							+ refereneceNumber + "</td>\r\n" + "\r\n"
//							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">نوع الخدمة</th>\r\n"
//							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">"+Service_Type+"</td>\r\n"
//							+ "                                </tr>\r\n"
//							+ "                                <tr style=\"vertical-align: top; \">\r\n"
//							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">تاريخ الإستحقاق</th>\r\n"
//							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">"
//							+ creationDate + "</td>\r\n" + "\r\n"
//							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">حالة الطلب</th>\r\n"
//							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">طلب جديد</td>\r\n"
//							+ "                                </tr>\r\n" + "                            </table>\r\n"
//							+ "\r\n" + "                            <br>\r\n" + "                            <br>\r\n"
//							+ "\r\n"
//							+ "                            <table style=\"width: 100%; text-align: right; border-collapse: collapse; \">\r\n"
//							+ "                                <tr>\r\n"
//							+ "                                    <td colspan=\"2 \" style=\"border-top: 1px solid #dddddd; width: 100%; padding-top: 15px; \"></td>\r\n"
//							+ "                                </tr>\r\n"
//							+ "                                <tr style=\"vertical-align: top; \">\r\n"
//							+ "                                    <td style=\" padding: 10px 5px 5px 10px; text-align: right;\">للوصول إلى النظام الرجاء الضغط على التالي:</td>\r\n"
//							+ "                                </tr>\r\n" + "                            </table>\r\n"
//							+ "                        </td>\r\n" + "                    </tr>\r\n"
//							+ "                </table>\r\n" + "                <table>\r\n"
//							+ "                    <tr>\r\n"
//							+ "                        <td style=\" padding: 10px 5px 5px 10px; text-align: right;\">\r\n"
//							+ "                            <a href=\"https://dms.takamol.sa\">\r\n"
//							+ "                                <img src=\"https://takamolholding.com/wp-content/uploads/2024/12/view-details-arabic.png\" alt=\"View Details Button\" height=\"36\">\r\n"
//							+ "                            </a>\r\n" + "                        </td>\r\n"
//							+ "                    </tr>\r\n" + "                </table>\r\n" + "\r\n"
//							+ "                <br>\r\n" + "                <br>\r\n" + "                <br>\r\n"
//							+ "\r\n" + "                <table style=\"width: 600px; \">\r\n"
//							+ "                    <tr>\r\n"
//							+ "                        <td cellpadding=\"20\" style=\"background-color:#2d2e80; height: 28px; width: 100%; text-align: right; padding-right: 20px;\">\r\n"
//							+ "                            <a style=\"color: white; display:inline-block; text-decoration: none; font-size: 11px; font-weight:normal;\" target=\"_blank\" href=\"https://takamol.sa/ \"></a>\r\n"
//							+ "                        </td>\r\n" + "                    </tr>\r\n" + "\r\n"
//							+ "                </table>\r\n" + "                <!-- End of Content-->\r\n" + "\r\n"
//							+ "\r\n" + "            </td>\r\n" + "        </tr>\r\n" + "    </table>\r\n"
//							+ "</body>\r\n" + "\r\n" + "</html>";
//
//					body_en = "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Transitional//EN\" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd\">\r\n"
//							+ "<html xmlns=\"http://www.w3.org/1999/xhtml\">\r\n" + "\r\n" + "<head>\r\n"
//							+ "    <meta http-equiv=\"Content-Type\" content=\"text/html; charset=utf-8\">\r\n"
//							+ "    <!--[if !mso]><!-->\r\n"
//							+ "    <meta http-equiv=\"X-UA-Compatible\" content=\"IE=edge\">\r\n"
//							+ "    <!--<![endif]-->\r\n"
//							+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
//							+ "    <title>Takamol Dynamics Notifications</title>\r\n" + "</head>\r\n" + "\r\n"
//							+ "<style>\r\n" + "    body {\r\n"
//							+ "        font-family: Arial, Helvetica, sans-serif;\r\n" + "        font-size: 12px;\r\n"
//							+ "        text-align: left;\r\n" + "    }\r\n" + "</style>\r\n" + "\r\n" + "\r\n"
//							+ "<body style=\"padding: 0; margin: 0 !important;\" dir=\"ltr\">\r\n" + "\r\n"
//							+ "    <table style=\"width: 600px; margin: 0 auto; border: 1px solid #2d2e80; padding: 12px;\">\r\n"
//							+ "        <tr>\r\n" + "            <td>\r\n" + "\r\n"
//							+ "                <table style=\"margin: 0;width: 600px; height: 73px; border-collapse: collapse;\">\r\n"
//							+ "                    <tr>\r\n"
//							+ "                        <th style=\"background-color: #2d2e80; width: 60%; padding: 12px 0px 10px 40px; font-size: 16px; color: #f3ce5f; font-weight: 600; text-align: left;\">\r\n"
//							+ "                            Request Notifications\r\n"
//							+ "                        </th>\r\n"
//							+ "                        <td style=\"background-color: #2d2e80; padding: 12px 40px 10px 0px; text-align: right;\">\r\n"
//							+ "                            <img src=\"https://takamolholding.com/wp-content/uploads/2023/03/Takamol-logo-white.png\" alt=\"Takamol Logo\" height=\"40\" style=\"height: 40px; width: auto;\">\r\n"
//							+ "                        </td>\r\n" + "                    </tr>\r\n" + "\r\n"
//							+ "                </table>\r\n" + "                <br>\r\n" + "                <br>\r\n"
//							+ "                <table style=\"width: 600px; text-align: left; font-size: 13px;\">\r\n"
//							+ "                    <tr>\r\n"
//							+ "                        <td style=\"padding: 10px 10px 15px 10px;\">You have a new Request</td>\r\n"
//							+ "                    </tr>\r\n" + "                </table>\r\n"
//							+ "                <br>\r\n" + "\r\n"
//							+ "                <table style=\"text-align: left; width: 100%;border: 1px solid #dddddd; background-color: #f8f8f8; \">\r\n"
//							+ "                    <tr>\r\n"
//							+ "                        <th style=\"width: 20%; padding: 10px 5px 10px 10px; text-align: left;color: #5a5cff; font-size: 14px;\">Subject:</th>\r\n"
//							+ "                        <td colspan=\"3\" style=\"padding:10px 5px 10px 10px; text-align: left;font-size: 14px;\">"
//							+ subjectCorr + "</td>\r\n" + "                    </tr>\r\n"
//							+ "                </table>\r\n" + "\r\n"
//							+ "                <table style=\"width: 600px !important; \">\r\n" + "                \r\n"
//							+ "                    <tr>\r\n" + "                        <td>\r\n"
//							+ "                            <table style=\"text-align: left; width: 100%;\">\r\n"
//							+ "                                <tr style=\"vertical-align: top; \">\r\n"
//							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">From <br><span style=\"font-size: 10px;color:#aaa\"></span></th>\r\n"
//							+ "                                    <td colspan=\"3\"  style=\"padding: 10px 5px 5px 5px; text-align: left;\">"
//							+ sendingOrg + "</td>\r\n" + "                                </tr>\r\n"
//							+ "                                <tr style=\"vertical-align: top; \">\r\n"
//							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">To <br><span style=\"font-size: 10px;color:#aaa\"></span></th>\r\n"
//							+ "                                    <td colspan=\"3\" style=\"padding: 10px 5px 5px 5px; text-align: left;\">"+ (toDept) + "</td>\r\n"
//							+ "                                </tr>\r\n" + "                            </table>\r\n"
//							+ "                            <br>\r\n" + "\r\n"
//							+ "                            <table style=\"text-align: left; width: 100%; \">\r\n"
//							+ "                                <tr style=\"vertical-align: top; \">\r\n"
//							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">Request Number</th>\r\n"
//							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: left;\">"
//							+ refereneceNumber + "</td>\r\n" + "\r\n"
//							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">Service Type</th>\r\n"
//							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: left;\">"+Service_Type+"</td>\r\n"
//							+ "                                </tr>\r\n"
//							+ "                                <tr style=\"vertical-align: top; \">\r\n"
//							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">Due Date</th>\r\n"
//							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: left;\">"
//							+ creationDate + "</td>\r\n" + "\r\n"
//							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">Request Status</th>\r\n"
//							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: left;\">New</td>\r\n"
//							+ "                                </tr>\r\n" + "                            </table>\r\n"
//							+ "\r\n" + "                            <br>\r\n" + "                            <br>\r\n"
//							+ "\r\n"
//							+ "                            <table style=\"width: 100%; text-align: left; border-collapse: collapse; \">\r\n"
//							+ "                                <tr>\r\n"
//							+ "                                    <td colspan=\"2 \" style=\"border-top: 1px solid #dddddd; width: 100%; padding-top: 15px; \"></td>\r\n"
//							+ "                                </tr>\r\n"
//							+ "                                <tr style=\"vertical-align: top; \">\r\n"
//							+ "                                    <td style=\" padding: 10px 5px 5px 10px; text-align: left;\">To access the system, please click the button below:</td>\r\n"
//							+ "                                </tr>\r\n" + "                            </table>\r\n"
//							+ "                        </td>\r\n" + "                    </tr>\r\n"
//							+ "                </table>\r\n" + "                <table>\r\n"
//							+ "                    <tr>\r\n"
//							+ "                        <td style=\" padding: 10px 5px 5px 10px; text-align: left;\">\r\n"
//							+ "                            <a href=\"https://dms.takamol.sa/\">\r\n"
//							+ "                                <img src=\"https://takamolholding.com/wp-content/uploads/2023/04/view-details-btn-1.png\" alt=\"View Details Button\" height=\"36\">\r\n"
//							+ "                            </a>\r\n" + "                        </td>\r\n"
//							+ "                    </tr>\r\n" + "                </table>\r\n" + "\r\n"
//							+ "                <br>\r\n" + "                <br>\r\n" + "                <br>\r\n"
//							+ "\r\n" + "                <table style=\"width: 600px; \">\r\n"
//							+ "                    <tr>\r\n"
//							+ "                        <td cellpadding=\"20\" style=\"background-color:#2d2e80; height: 28px; width: 100%; text-align: left; padding-left: 20px;\">\r\n"
//							+ "                            <a style=\"color: white; display:inline-block; text-decoration: none; font-size: 11px; font-weight:normal;\" target=\"_blank\" href=\"https://takamol.sa/ \"></a>\r\n"
//							+ "                        </td>\r\n" + "                    </tr>\r\n" + "\r\n"
//							+ "                </table>\r\n" + "                <!-- End of Content-->\r\n" + "\r\n"
//							+ "\r\n" + "            </td>\r\n" + "        </tr>\r\n" + "    </table>\r\n"
//							+ "</body>\r\n" + "\r\n" + "</html>";
//					String value = "New request in the Workflow Request Box - Request No. (" + refereneceNumber + ")";
//					String body = body_en;
//					if (lang.equalsIgnoreCase("AR")) {
//						value = "طلب جديد فى صندوق طلبات المخططات  رقم (" + refereneceNumber + ")";
//						body = body_ar;
//					}
//
//					/* byte[] ptext = value.getBytes(); */
//					String subjectMail = value;
//					ArrayList<ESURI> att = new ArrayList();
//					if (!toEmail.equalsIgnoreCase("")) {
//						System.out.println("-------------------------"+fromUser +"------");
//						System.out.println("-------------------------"+toEmail +"------");
//						System.out.println("-------------------------"+subjectMail +"------");
//
//						CTSMail ctsMail = new CTSMail(fromUser, toEmail, "", subjectMail, body, att);
//						ctsMail.send();
//					}
//				} else{
					// System.out.println("-------------------------"+isContact +"------");

					String fromUser = "cms@takamol.sa";
					List<Object> listTo2 = new ArrayList();
					List<Object> listTo3 = new ArrayList();
					if (isGroup == null && (!isExternal.equalsIgnoreCase("1"))) {
//						if (isContact.equalsIgnoreCase("1")) {
//							toContact = rs.getString("TRANSFER_TO_AR");
//							String canReciveEmail = SqlTool.selectOneString("dPortal","select SRV_EMAIL from  CSUSER where usercode='" + rs.getString("TRANSFER_TO")+"'");
//							if (canReciveEmail.equalsIgnoreCase("true")) {
//								UserAPI userAPI = new UserAPI(Long.parseLong(rs.getString("userkey")));
//								HashMap<String, String> map = getEmailsAfterCheckingDelegation(
//										"'" + userAPI.getUser().getUserCode() + "'");
//								if (map.get(userAPI.getUser().getUserCode()) != null)
//									toEmail = map.get(userAPI.getUser().getUserCode());
//								else
//									toEmail = userAPI.getUser().getUserEMail();
//							}
//						}else {
							
							List<String> list = CTSTransferEntity.getStructReceiversForStructure(rs.getString("TRANSFER_TO_DEPT_ID"));
							// String roleName = new
							// RoleAPI(Long.parseLong(recId)).getRole().getRoleName();
							List<Object> listTo = new ArrayList();
							for (String user : list) {
								if (CTSUtilities.checkServiceEmail(user)) {
									String email = new UserAPI(Long.parseLong(user)).getUser().getUserCode();
     								String lang1 = SqlTool.selectOneString("dPortal","select LANGUAGE from  CSUSER where DKEY='" +user+"'");
     								listTo3.add(lang1);
									listTo.add(email);							
								}
							}
							if (!listTo.isEmpty()) {
								String usersCode = "'";
								usersCode += StringUtils.join(listTo, "','");
								usersCode += "'";
								listTo = new ArrayList();
								HashMap<String, String> map = getEmailsAfterCheckingDelegation(usersCode);
								for (String user : list) {
									if (CTSUtilities.checkServiceEmail(user)) {
										String email;
										String code = new UserAPI(Long.parseLong(user)).getUser().getUserCode();
										if (map.get(code) != null) {
											email = map.get(code);
										}else {
											email = new UserAPI(Long.parseLong(user)).getUser().getUserEMail();
										}
										listTo.add(email);
										listTo2.add(email);
									}
								}
								toEmail = StringUtils.join(listTo, ";");
							}
					//	}
					}
					 // Convert to String[]
			        String[] arrofemail = listTo2.stream().map(Object::toString).toArray(String[]::new);
			        String[] arroflang= listTo3.stream().map(Object::toString).toArray(String[]::new);
					for(int i=0; i< arrofemail.length;i++) {
					String toDept = rs.getString("transfer_recipient_EN");
					String Service_Type = rs.getString("SERVICE_NAME_EN");
					refereneceNumber =rs.getString("REFERENCE_NUMBER");
					sendingOrg =  rs.getString("transfer_from_AR")+" - "+  rs.getString("transfer_from_dept_EN");
					subjectCorr = rs.getString("LABEL");
					creationDate = rs.getString("FOLDER_DUEDATE");
					String Status ="";
					if(workFlowType.equalsIgnoreCase("1")) {
						Status = "New Request";
					}
					if(workFlowType.equalsIgnoreCase("2")) {
						Status = "Workflow Returned";
					}
					if(workFlowType.equalsIgnoreCase("3")) {
						Status = "Request Rejected";
					}
					if(workFlowType.equalsIgnoreCase("4")) {
						Status = "Workflow Completed";
					}
					if (arroflang[i].equalsIgnoreCase("AR")) {
					refereneceNumber = replaceCharacters(rs.getString("REFERENCE_NUMBER"));
					sendingOrg =  rs.getString("transfer_from_AR")+" - "+  rs.getString("transfer_from_dept_AR");
					toDept = rs.getString("transfer_recipient_AR");
					Service_Type = rs.getString("SERVICE_NAME_AR");
					
					if(workFlowType.equalsIgnoreCase("1")) {
						Status = "طلب جديد";
					   }
					   if(workFlowType.equalsIgnoreCase("2")) {
						   Status = "ارجاع سير العمل";
						   }
					   if(workFlowType.equalsIgnoreCase("3")) {
						   Status = "رفض الطلب";
						   }
					   if(workFlowType.equalsIgnoreCase("4")) {
						   Status = "إنهاء سير العمل";
					   }
					}	
					if(toContact!=null && !toContact.isEmpty()){
						toDept=toContact+" - "+toDept;
					}
					
					String dear = "";
					// if (isContact.equalsIgnoreCase("true")) {
					//
					// } else {
					// dear = " أعزائي مستخدمي إدارة " + toDept;
					// }
					body_ar = "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Transitional//EN\" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd\">\r\n"
							+ "<html xmlns=\"http://www.w3.org/1999/xhtml\" lang=\"ar\">\r\n" + "\r\n" + "<head>\r\n"
							+ "    <meta http-equiv=\"Content-Type\" content=\"text/html; charset=utf-8\">\r\n"
							+ "    <!--[if !mso]><!-->\r\n"
							+ "    <meta http-equiv=\"X-UA-Compatible\" content=\"IE=edge\">\r\n"
							+ "    <!--<![endif]-->\r\n"
							+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
							+ "    <title>Takamol Dynamics Notifications</title>\r\n" + "</head>\r\n" + "\r\n"
							+ "<style>\r\n" + "    body {\r\n"
							+ "        font-family: Arial, Helvetica, sans-serif;\r\n" + "        font-size: 12px;\r\n"
							+ "        text-align: right;\r\n" + "        direction: rtl;\r\n" + "    }\r\n"
							+ "</style>\r\n" + "\r\n" + "\r\n"
							+ "<body style=\"padding: 0; margin: 0 !important;\" dir=\"rtl\">\r\n" + "\r\n"
							+ "    <table style=\"width: 600px; margin: 0 auto; border: 1px solid #2d2e80; padding: 12px;\">\r\n"
							+ "        <tr>\r\n" + "            <td>\r\n" + "\r\n"
							+ "                <table style=\"margin: 0;width: 600px; height: 73px; border-collapse: collapse;\">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <th style=\"background-color: #2d2e80; width: 60%; padding: 12px 40px 10px 0; font-size: 16px; color: #f3ce5f; font-weight: 600; text-align: right;\">\r\n"
							+ "                            إشعارات الطلبات\r\n" + "                        </th>\r\n"
							+ "                        <td style=\"background-color: #2d2e80; padding: 12px 0 10px 40px; text-align: left;\">\r\n"
							+ "                            <img src= "
							+ " \"data:image/png;base64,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\""
							+ "                            alt=\"Takamol Logo\" height=\"40\" style=\"height: 40px; width: auto;\">\r\n"
							+ "                        </td>\r\n" + "                    </tr>\r\n" + "\r\n"
							+ "                </table>\r\n" + "                <br>\r\n" + "                <br>\r\n"
							+ "                <table style=\"width: 600px; text-align: right; font-size: 13px;\">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <td style=\"padding: 10px 10px 15px 10px;\">لديك إشعار جديد</td>\r\n"
							+ "                    </tr>\r\n" + "                </table>\r\n"
							+ "                <br>\r\n" + "\r\n"
							+ "                <table style=\"text-align: right; width: 100%;border: 1px solid #dddddd; background-color: #f8f8f8; \">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <th style=\"width: 20%; padding: 10px 10px 10px 5px; text-align: right;color: #5a5cff; font-size: 14px;\">الموضوع:</th>\r\n"
							+ "                        <td colspan=\"3\" style=\"padding:10px 10px 10px 5px; text-align: right;font-size: 14px;\">"
							+ subjectCorr + "</td>\r\n" + "                    </tr>\r\n"
							+ "                </table>\r\n" + "\r\n"
							+ "                <table style=\"width: 600px !important; \">\r\n" + "                \r\n"
							+ "                    <tr>\r\n" + "                        <td>\r\n"
							+ "                            <table style=\"text-align: right; width: 100%;\">\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">من <br><span style=\"font-size: 10px;color:#aaa\"></span></th>\r\n"
							+ "                                    <td colspan=\"3\"  style=\"padding: 10px 5px 5px 5px; text-align: right;\">"
							+ sendingOrg + "</td>\r\n" + "                                </tr>\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">إلى <br><span style=\"font-size: 10px;color:#aaa\"></span></th>\r\n"
							+ "                                    <td colspan=\"3\" style=\"padding: 10px 5px 5px 5px; text-align: right;\">"
							+ (toDept) + "</td>\r\n"
							+ "                                </tr>\r\n" + "                            </table>\r\n"
							+ "                            <br>\r\n" + "\r\n"
							+ "                            <table style=\"text-align: right; width: 100%; \">\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">رقم الطلب</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">"
							+ refereneceNumber + "</td>\r\n" + "\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">نوع الخدمة</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">"+Service_Type+"</td>\r\n"
							+ "                                </tr>\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">تاريخ الإستحقاق</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">"
							+ creationDate + "</td>\r\n" + "\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">حالة الطلب</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">"+Status+"</td>\r\n"
							+ "                                </tr>\r\n" + "                            </table>\r\n"
							+ "\r\n" + "                            <br>\r\n" + "                            <br>\r\n"
							+ "\r\n"
							+ "                            <table style=\"width: 100%; text-align: right; border-collapse: collapse; \">\r\n"
							+ "                                <tr>\r\n"
							+ "                                    <td colspan=\"2 \" style=\"border-top: 1px solid #dddddd; width: 100%; padding-top: 15px; \"></td>\r\n"
							+ "                                </tr>\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <td style=\" padding: 10px 5px 5px 10px; text-align: right;\">للوصول إلى النظام الرجاء الضغط على التالي:</td>\r\n"
							+ "                                </tr>\r\n" + "                            </table>\r\n"
							+ "                        </td>\r\n" + "                    </tr>\r\n"
							+ "                </table>\r\n" + "                <table>\r\n"
							+ "                    <tr>\r\n"
							+ "                        <td style=\" padding: 10px 5px 5px 10px; text-align: right;\">\r\n"
							+ "                            <a href=\"https://dms.takamol.sa/\">\r\n"
							+ "                                <img src="
							+ "\"data:image/png;base64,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\""
							+ " alt=\"View Details Button\" height=\"36\">\r\n"
							+ "                            </a>\r\n" + "                        </td>\r\n"
							+ "                    </tr>\r\n" + "                </table>\r\n" + "\r\n"
							+ "                <br>\r\n" + "                <br>\r\n" + "                <br>\r\n"
							+ "\r\n" + "                <table style=\"width: 600px; \">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <td cellpadding=\"20\" style=\"background-color:#2d2e80; height: 28px; width: 100%; text-align: right; padding-right: 20px;\">\r\n"
							+ "                            <a style=\"color: white; display:inline-block; text-decoration: none; font-size: 11px; font-weight:normal;\" target=\"_blank\" href=\"https://takamol.sa/ \"></a>\r\n"
							+ "                        </td>\r\n" + "                    </tr>\r\n" + "\r\n"
							+ "                </table>\r\n" + "                <!-- End of Content-->\r\n" + "\r\n"
							+ "\r\n" + "            </td>\r\n" + "        </tr>\r\n" + "    </table>\r\n"
							+ "</body>\r\n" + "\r\n" + "</html>";

					body_en = "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Transitional//EN\" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd\">\r\n"
							+ "<html xmlns=\"http://www.w3.org/1999/xhtml\">\r\n" + "\r\n" + "<head>\r\n"
							+ "    <meta http-equiv=\"Content-Type\" content=\"text/html; charset=utf-8\">\r\n"
							+ "    <!--[if !mso]><!-->\r\n"
							+ "    <meta http-equiv=\"X-UA-Compatible\" content=\"IE=edge\">\r\n"
							+ "    <!--<![endif]-->\r\n"
							+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
							+ "    <title>Takamol Dynamics Notifications</title>\r\n" + "</head>\r\n" + "\r\n"
							+ "<style>\r\n" + "    body {\r\n"
							+ "        font-family: Arial, Helvetica, sans-serif;\r\n" + "        font-size: 12px;\r\n"
							+ "        text-align: left;\r\n" + "    }\r\n" + "</style>\r\n" + "\r\n" + "\r\n"
							+ "<body style=\"padding: 0; margin: 0 !important;\" dir=\"ltr\">\r\n" + "\r\n"
							+ "    <table style=\"width: 600px; margin: 0 auto; border: 1px solid #2d2e80; padding: 12px;\">\r\n"
							+ "        <tr>\r\n" + "            <td>\r\n" + "\r\n"
							+ "                <table style=\"margin: 0;width: 600px; height: 73px; border-collapse: collapse;\">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <th style=\"background-color: #2d2e80; width: 60%; padding: 12px 0px 10px 40px; font-size: 16px; color: #f3ce5f; font-weight: 600; text-align: left;\">\r\n"
							+ "                            Request Notifications\r\n"
							+ "                        </th>\r\n"
							+ "                        <td style=\"background-color: #2d2e80; padding: 12px 40px 10px 0px; text-align: right;\">\r\n"
							+ "                            <img src="
							+ "\"data:image/png;base64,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\""
							+ " alt=\"Takamol Logo\" height=\"40\" style=\"height: 40px; width: auto;\">\r\n"
							+ "                        </td>\r\n" + "                    </tr>\r\n" + "\r\n"
							+ "                </table>\r\n" + "                <br>\r\n" + "                <br>\r\n"
							+ "                <table style=\"width: 600px; text-align: left; font-size: 13px;\">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <td style=\"padding: 10px 10px 15px 10px;\">You have a new Request</td>\r\n"
							+ "                    </tr>\r\n" + "                </table>\r\n"
							+ "                <br>\r\n" + "\r\n"
							+ "                <table style=\"text-align: left; width: 100%;border: 1px solid #dddddd; background-color: #f8f8f8; \">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <th style=\"width: 20%; padding: 10px 5px 10px 10px; text-align: left;color: #5a5cff; font-size: 14px;\">Subject:</th>\r\n"
							+ "                        <td colspan=\"3\" style=\"padding:10px 5px 10px 10px; text-align: left;font-size: 14px;\">"
							+ subjectCorr + "</td>\r\n" + "                    </tr>\r\n"
							+ "                </table>\r\n" + "\r\n"
							+ "                <table style=\"width: 600px !important; \">\r\n" + "                \r\n"
							+ "                    <tr>\r\n" + "                        <td>\r\n"
							+ "                            <table style=\"text-align: left; width: 100%;\">\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">From <br><span style=\"font-size: 10px;color:#aaa\"></span></th>\r\n"
							+ "                                    <td colspan=\"3\"  style=\"padding: 10px 5px 5px 5px; text-align: left;\">"
							+ sendingOrg + "</td>\r\n" + "                                </tr>\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">To <br><span style=\"font-size: 10px;color:#aaa\"></span></th>\r\n"
							+ "                                    <td colspan=\"3\" style=\"padding: 10px 5px 5px 5px; text-align: left;\">"+ (toDept) + "</td>\r\n"
							+ "                                </tr>\r\n" + "                            </table>\r\n"
							+ "                            <br>\r\n" + "\r\n"
							+ "                            <table style=\"text-align: left; width: 100%; \">\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">Request Number</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: left;\">"
							+ refereneceNumber + "</td>\r\n" + "\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">Service Type</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: left;\">"+Service_Type+"</td>\r\n"
							+ "                                </tr>\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">Due Date</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: left;\">"
							+ creationDate + "</td>\r\n" + "\r\n"
							+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: left;\">"+Status+"</th>\r\n"
							+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: left;\">New</td>\r\n"
							+ "                                </tr>\r\n" + "                            </table>\r\n"
							+ "\r\n" + "                            <br>\r\n" + "                            <br>\r\n"
							+ "\r\n"
							+ "                            <table style=\"width: 100%; text-align: left; border-collapse: collapse; \">\r\n"
							+ "                                <tr>\r\n"
							+ "                                    <td colspan=\"2 \" style=\"border-top: 1px solid #dddddd; width: 100%; padding-top: 15px; \"></td>\r\n"
							+ "                                </tr>\r\n"
							+ "                                <tr style=\"vertical-align: top; \">\r\n"
							+ "                                    <td style=\" padding: 10px 5px 5px 10px; text-align: left;\">To access the system, please click the button below:</td>\r\n"
							+ "                                </tr>\r\n" + "                            </table>\r\n"
							+ "                        </td>\r\n" + "                    </tr>\r\n"
							+ "                </table>\r\n" + "                <table>\r\n"
							+ "                    <tr>\r\n"
							+ "                        <td style=\" padding: 10px 5px 5px 10px; text-align: left;\">\r\n"
							+ "                            <a href=\"https://dms.takamol.sa\">\r\n"
							+ "                                <img src="
							+ "\"data:image/png;base64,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\""
							+ " height=\"36\">\r\n"
							+ "                            </a>\r\n" + "                        </td>\r\n"
							+ "                    </tr>\r\n" + "                </table>\r\n" + "\r\n"
							+ "                <br>\r\n" + "                <br>\r\n" + "                <br>\r\n"
							+ "\r\n" + "                <table style=\"width: 600px; \">\r\n"
							+ "                    <tr>\r\n"
							+ "                        <td cellpadding=\"20\" style=\"background-color:#2d2e80; height: 28px; width: 100%; text-align: left; padding-left: 20px;\">\r\n"
							+ "                            <a style=\"color: white; display:inline-block; text-decoration: none; font-size: 11px; font-weight:normal;\" target=\"_blank\" href=\"https://takamol.sa/ \"></a>\r\n"
							+ "                        </td>\r\n" + "                    </tr>\r\n" + "\r\n"
							+ "                </table>\r\n" + "                <!-- End of Content-->\r\n" + "\r\n"
							+ "\r\n" + "            </td>\r\n" + "        </tr>\r\n" + "    </table>\r\n"
							+ "</body>\r\n" + "\r\n" + "</html>";

					String value ="";
					if(workFlowType.equalsIgnoreCase("1")) {
					    value = "New request in the Workflow Requests Inbox, reference number (" + refereneceNumber + ")";
					}
					if(workFlowType.equalsIgnoreCase("2")) {
					    value = "Workflow returned, reference number (" + refereneceNumber + ")";
					}
					if(workFlowType.equalsIgnoreCase("3")) {
					    value = "Request rejected in the Workflow Requests Inbox, reference number (" + refereneceNumber + ")";
					}
					if(workFlowType.equalsIgnoreCase("4")) {
					    value = "Workflow completed, reference number (" + refereneceNumber + ")";
					}
					String body = body_en;
					if (arroflang[i].equalsIgnoreCase("AR")) {
						 if(workFlowType.equalsIgnoreCase("1")) {
							   value = "طلب جديد فى صندوق طلبات سير العمل  رقم (" + refereneceNumber + ")";
							   }
							   if(workFlowType.equalsIgnoreCase("2")) {
								   value = " ارجاع سير العمل  رقم (" + refereneceNumber + ")";
								   }
							   if(workFlowType.equalsIgnoreCase("3")) {
								   value = "رفض الطلب فى صندوق طلبات سير العمل  رقم (" + refereneceNumber + ")";
								   }
							   if(workFlowType.equalsIgnoreCase("4")) {
								   value = "إنهاء سير العمل  رقم (" + refereneceNumber + ")";
								   }
						body = body_ar;
					}

					/* byte[] ptext = value.getBytes(); */
					String subjectMail = value;
					ArrayList<ESURI> att = new ArrayList();
					if (!toEmail.equalsIgnoreCase("")) {
						System.out.println("-------------------------"+fromUser +"------");
						System.out.println("-------------------------"+arrofemail[i] +"------");
						System.out.println("-------------------------"+subjectMail +"------");
						CTSMail ctsMail = new CTSMail(fromUser, arrofemail[i], "", subjectMail, body, att);
						ctsMail.send();
					}

			//	}
			}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}
}
