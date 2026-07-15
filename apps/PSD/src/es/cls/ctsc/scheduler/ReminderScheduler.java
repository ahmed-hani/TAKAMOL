package es.cls.ctsc.scheduler;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.schedule.ITask;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.services.CTSCService;
import es.srv.sms.IService;
import es.srv.sms.ServiceLocator;

public class ReminderScheduler implements ITask {

	@Override
	public void callFromScheduler(String[] arg0) {

		try {
			sendReminderEmail();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

/*
	public void sendReminderEmail() {
		String language = "AR";
		System.out.println("Executing scheduled task..");
		org.json.JSONObject reminderJson = null;
		Connection ctsConnection = null;
		DBUtil cts = null;
		PreparedStatement stmt = null;
		ResultSet rs = null;
		String query = "SELECT US.DKEY as USERID, US.USERCODE, US.EMAIL, CF.LABEL, CF.DKEY AS CSFOLDER_DKEY, CT.DUEDATE  as TRANSFER_DUEDATE, "
	             + "CF.REFERENCE_NUMBER, "
	             + "CT.TRANSFER_FROM, CT.TRANSFER_TO, CT.DKEY as CTS_TRANSFER_DKEY, CT.TRANSFER_TO_DEPT_ID, "
	             + "CFT.RECEIVE_DATE, CFT.transfer_from_dept_AR, CFT.transfer_from_dept_EN, "
	             + "CFT.TRANSFER_FROM_AR, CFT.TRANSFER_TO_AR, CFT.TRANSFER_TO_DEPT, CFT.TRANSFER_DATE, "
	             + "CFT.transfer_recipient_AR, CFT.transfer_recipient_EN, CFT.PARENT_TRANSFER, "
	             + "CDST.NAME_EN as SERVICE_NAME_EN, CDST.NAME_AR as SERVICE_NAME_AR, "
	             + "CFT.ISCONTACT, CFT.ISEXTERNAL, CFT.TARGET_GROUPS,CT.TRANSFER_PRIORITY as PRIORITY , "
	             + "CFT.TYPE, CFT.TYPE_AR, CFT.PRIVACY, "
	             + "CFT.TRANSFER_TO as CFT_TRANSFER_TO, CFT.TRANSFER_FROM as CFT_TRANSFER_FROM, CFT.userkey, "
	             + "COALESCE(US_FROM.FIRSTNAME, '') + ' ' + COALESCE(US_FROM.LASTNAME, '') AS FROM_NAME_EN, "
	             + "COALESCE(US_TO.FIRSTNAME, '') + ' ' + COALESCE(US_TO.LASTNAME, '') AS TO_NAME_EN, "
	             + "COALESCE(US_FROM.FIRSTNAME_AR, '') + ' ' + COALESCE(US_FROM.LASTNAME_AR, '') AS FROM_NAME_AR, "
	             + "COALESCE(US_TO.FIRSTNAME_AR, '') + ' ' + COALESCE(US_TO.LASTNAME_AR, '') AS TO_NAME_AR "
	             +" , CF.FOLDER_DUEDATE "
	             + " FROM CTS_TRANSFER CT "
	             + "LEFT JOIN CSFOLDER CF ON CT.FOLDER_ID = CF.DKEY " 
	             + "LEFT JOIN TAKAMOL_PORTAL..CSUSER US ON CT.TRANSFER_TO = US.USERCODE "
	             + "LEFT JOIN CTS_FOLDER_TRANSFER CFT ON CFT.transfer_id = CT.DKEY "
	             + "LEFT JOIN CTS_DOCUMENT_SERVICE_TYPE CDST ON CFT.SERVICE_TYPE = CDST.SERVICE_ID "
	             + "LEFT JOIN TAKAMOL_PORTAL..CSUSER US_FROM ON CT.TRANSFER_FROM = US_FROM.USERCODE "
	             + "LEFT JOIN TAKAMOL_PORTAL..CSUSER US_TO ON CT.TRANSFER_TO = US_TO.USERCODE "
	             + "WHERE CF.TYPE IN ('Incoming','Internal') "
	             + " AND ( "  
	             +"    CAST(TRY_CONVERT(DATE, CT.DUEDATE, 103) AS DATE) = DATEADD(DAY, 1, CAST(GETDATE() AS DATE)) "  
	             +"    OR CAST(TRY_CONVERT(DATE, CF.FOLDER_DUEDATE, 103) AS DATE) = DATEADD(DAY, 1, CAST(GETDATE() AS DATE)) " 
	             +" ) "	       
	             + " AND CT.TRANSFER_STATUS = 'Inbox' "
	             + " AND CT.TRANSFER_TYPE = 'TO'"
	           ;
		try {
			cts = new DBUtil("CTS");
			ctsConnection = cts.getConnection();
			stmt = ctsConnection.prepareStatement(query);
			System.out.println("QUERY >>>>>>>>>" + query);
			rs = stmt.executeQuery();
			String toEmail;
			while (rs.next()) {
				System.out.print("   start rs  ");
				if(!rs.getString("TRANSFER_TO").isEmpty() && rs.getString("TRANSFER_TO") != null){
				language = SqlTool.selectOneString("dPortal","select LANGUAGE from  CSUSER where usercode ='" + rs.getString("TRANSFER_TO")+"'");
				String from_name = rs.getString("FROM_NAME_EN");
				String to_name = rs.getString("TO_NAME_EN");
				String from_name_dept = rs.getString("transfer_from_dept_EN");
				String to_name_dept = rs.getString("transfer_recipient_EN");
				String label = rs.getString("LABEL");
				String email = rs.getString("EMAIL");
				String FOLDER_DUEDATE = rs.getString("FOLDER_DUEDATE");
				String TRANSFER_DUEDATE = rs.getString("TRANSFER_DUEDATE");
				SimpleDateFormat originalFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
				SimpleDateFormat targetFormat = new SimpleDateFormat("dd-MM-yyyy");
				 System.out.print("   inside rs  ");
				Date date = originalFormat.parse(TRANSFER_DUEDATE);
				 TRANSFER_DUEDATE = targetFormat.format(date);								
				String type = rs.getString("TYPE");
				if (language.equalsIgnoreCase("AR")) {
					 from_name = rs.getString("FROM_NAME_AR");
					 to_name = rs.getString("TO_NAME_AR");
					 from_name_dept = rs.getString("transfer_from_dept_AR");
					 to_name_dept = rs.getString("transfer_recipient_AR");
					 type = rs.getString("TYPE_AR");
					 System.out.print("   inside if  ");
				}		
				
				String referenceNumber = replaceCharacters(rs.getString("REFERENCE_NUMBER"));	
				System.out.print("   REFERENCE_NUMBER is sent =  " + referenceNumber);
				reminderJson = new org.json.JSONObject();
				reminderJson.put("label",label);
				reminderJson.put("type", type);
				reminderJson.put("referenceNumber", referenceNumber);
				reminderJson.put("TRANSFER_DUEDATE", TRANSFER_DUEDATE);
				reminderJson.put("FOLDER_DUEDATE", FOLDER_DUEDATE);
				reminderJson.put("email", email);				
				reminderJson.put("from_name_dept", from_name_dept);	
				reminderJson.put("from_name", from_name);	
				reminderJson.put("to_name_dept", to_name_dept);
				reminderJson.put("to_name", to_name);
				System.out.print("   inside reminder json   ");
				
				try {
					CTSMail.sendMailReminder(reminderJson);
	                System.out.println("Reminder email sent for transferId: " + rs.getString("CTS_TRANSFER_DKEY"));
	            } catch (Exception e) {
	                System.err.println("Failed to send reminder for transferId: " + rs.getString("CTS_TRANSFER_DKEY"));
	                e.printStackTrace();
	            }
				}else {
					List<String> list = CTSTransferEntity.getStructReceiversForStructure(rs.getString("TRANSFER_TO_DEPT_ID"));
					for(String user : list) {
						String from_name = rs.getString("FROM_NAME_AR");
						String from_name_dept = rs.getString("transfer_from_dept_AR");
						String to_name_dept = rs.getString("transfer_recipient_AR");
						String type = rs.getString("TYPE_AR");
						String FOLDER_DUEDATE = rs.getString("FOLDER_DUEDATE");
						String TRANSFER_DUEDATE = rs.getString("TRANSFER_DUEDATE");
						SimpleDateFormat originalFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
						SimpleDateFormat targetFormat = new SimpleDateFormat("dd-MM-yyyy");
						System.out.print("   inside rs  ");
						Date date = originalFormat.parse(TRANSFER_DUEDATE);
						TRANSFER_DUEDATE = targetFormat.format(date);
						String label = rs.getString("LABEL");
						String	email = new UserAPI(Long.parseLong(user)).getUser().getUserEMail();							String referenceNumber = replaceCharacters(rs.getString("REFERENCE_NUMBER"));	
						System.out.print("   REFERENCE_NUMBER is sent =  " + referenceNumber);
						reminderJson = new org.json.JSONObject();
						reminderJson.put("label",label);
						reminderJson.put("type", type);
						reminderJson.put("referenceNumber", referenceNumber);
						reminderJson.put("TRANSFER_DUEDATE", TRANSFER_DUEDATE);
						reminderJson.put("FOLDER_DUEDATE", FOLDER_DUEDATE);
						reminderJson.put("email", email);				
						reminderJson.put("from_name_dept", from_name_dept);	
						reminderJson.put("from_name", from_name);	
						reminderJson.put("to_name_dept", to_name_dept);
						reminderJson.put("to_name", "");
						System.out.print("   inside reminder json   ");
						
						try {
							CTSMail.sendMailReminder(reminderJson);
			                System.out.println("Reminder email sent for transferId: " + rs.getString("CTS_TRANSFER_DKEY"));
			            } catch (Exception e) {
			                System.err.println("Failed to send reminder for transferId: " + rs.getString("CTS_TRANSFER_DKEY"));
			                e.printStackTrace();
			            }
						
					}
				

			}
			}
		 
		}catch (SQLException e) {

				e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}finally {
			DBUtil.closeRS(rs);
			DBUtil.closePrepareStatement(stmt);
			DBUtil.close(cts);
		}
		
	}*/
	public void sendReminderEmail() {

	    System.out.println("Executing scheduled task..");

	    String query =
	        "SELECT US.DKEY as USERID, US.USERCODE, US.EMAIL, CF.LABEL, CF.DKEY AS CSFOLDER_DKEY, " +
	        "CT.DUEDATE as TRANSFER_DUEDATE, CF.REFERENCE_NUMBER, CT.TRANSFER_FROM, CT.TRANSFER_TO, " +
	        "CT.DKEY as CTS_TRANSFER_DKEY, CT.TRANSFER_TO_DEPT_ID, CFT.RECEIVE_DATE, " +
	        "CFT.transfer_from_dept_AR, CFT.transfer_from_dept_EN, CFT.TRANSFER_FROM_AR, " +
	        "CFT.TRANSFER_TO_AR, CFT.TRANSFER_TO_DEPT, CFT.TRANSFER_DATE, " +
	        "CFT.transfer_recipient_AR, CFT.transfer_recipient_EN, CFT.PARENT_TRANSFER, " +
	        "CDST.NAME_EN as SERVICE_NAME_EN, CDST.NAME_AR as SERVICE_NAME_AR, " +
	        "CFT.ISCONTACT, CFT.ISEXTERNAL, CFT.TARGET_GROUPS, CT.TRANSFER_PRIORITY as PRIORITY, " +
	        "CFT.TYPE, CFT.TYPE_AR, CFT.PRIVACY, CFT.TRANSFER_TO as CFT_TRANSFER_TO, " +
	        "CFT.TRANSFER_FROM as CFT_TRANSFER_FROM, CFT.userkey, " +
	        "COALESCE(US_FROM.FIRSTNAME, '') + ' ' + COALESCE(US_FROM.LASTNAME, '') AS FROM_NAME_EN, " +
	        "COALESCE(US_TO.FIRSTNAME, '') + ' ' + COALESCE(US_TO.LASTNAME, '') AS TO_NAME_EN, " +
	        "COALESCE(US_FROM.FIRSTNAME_AR, '') + ' ' + COALESCE(US_FROM.LASTNAME_AR, '') AS FROM_NAME_AR, " +
	        "COALESCE(US_TO.FIRSTNAME_AR, '') + ' ' + COALESCE(US_TO.LASTNAME_AR, '') AS TO_NAME_AR, " +
	        "CF.FOLDER_DUEDATE " +
	        "FROM CTS_TRANSFER CT " +
	        "LEFT JOIN CSFOLDER CF ON CT.FOLDER_ID = CF.DKEY " +
	        "LEFT JOIN TAKAMOL_PORTAL..CSUSER US ON CT.TRANSFER_TO = US.USERCODE " +
	        "LEFT JOIN CTS_FOLDER_TRANSFER CFT ON CFT.transfer_id = CT.DKEY " +
	        "LEFT JOIN CTS_DOCUMENT_SERVICE_TYPE CDST ON CFT.SERVICE_TYPE = CDST.SERVICE_ID " +
	        "LEFT JOIN TAKAMOL_PORTAL..CSUSER US_FROM ON CT.TRANSFER_FROM = US_FROM.USERCODE " +
	        "LEFT JOIN TAKAMOL_PORTAL..CSUSER US_TO ON CT.TRANSFER_TO = US_TO.USERCODE " +
	        "WHERE CF.TYPE IN ('Incoming','Internal') " +
	        "AND (CAST(TRY_CONVERT(DATE, CT.DUEDATE, 103) AS DATE) = DATEADD(DAY, 1, CAST(GETDATE() AS DATE)) " +
	        "OR CAST(TRY_CONVERT(DATE, CF.FOLDER_DUEDATE, 103) AS DATE) = DATEADD(DAY, 1, CAST(GETDATE() AS DATE))) " +
	        "AND CT.TRANSFER_STATUS = 'Inbox' " +
	        "AND CT.TRANSFER_TYPE = 'TO'";

	    DBUtil cts = null;
	    Connection conn = null;
	    PreparedStatement stmt = null;
	    ResultSet rs = null;

	    try {
	        cts = new DBUtil("CTS");
	        conn = cts.getConnection();
	        stmt = conn.prepareStatement(query);

	        System.out.println("QUERY >>>>>>>>>" + query);

	        rs = stmt.executeQuery();

	        while (rs.next()) {
	            processResultRow(rs);
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    } finally {
	        DBUtil.closeRS(rs);
	        DBUtil.closePrepareStatement(stmt);
	        DBUtil.close(cts);
	    }
	}
	private void processResultRow(ResultSet rs) throws Exception {

	    String transferTo = rs.getString("TRANSFER_TO");

	    if (transferTo != null && !transferTo.isEmpty()) {
	        processUserTransfer(rs, transferTo);
	    } else {
	        processStructureTransfer(rs);
	    }
	}
	private void processUserTransfer(ResultSet rs, String transferTo) throws Exception {

	    String language = SqlTool.selectOneString(
	        "dPortal",
	        "select LANGUAGE from CSUSER where usercode = '" + transferTo + "'"
	    );

	    boolean isArabic = "AR".equalsIgnoreCase(language);

	    String fromName = rs.getString(isArabic ? "FROM_NAME_AR" : "FROM_NAME_EN");
	    String toName = rs.getString(isArabic ? "TO_NAME_AR" : "TO_NAME_EN");
	    String fromDept = rs.getString(isArabic ? "transfer_from_dept_AR" : "transfer_from_dept_EN");
	    String toDept = rs.getString(isArabic ? "transfer_recipient_AR" : "transfer_recipient_EN");
	    String type = rs.getString(isArabic ? "TYPE_AR" : "TYPE");

	    sendReminder(rs, fromName, toName, fromDept, toDept, type, rs.getString("EMAIL"));
	}
	private void processStructureTransfer(ResultSet rs) throws Exception {

	    List<String> users = CTSTransferEntity
	        .getStructReceiversForStructure(rs.getString("TRANSFER_TO_DEPT_ID"));

	    for (String userId : users) {

	        if (userId == null || userId.trim().isEmpty()) {
	            continue; // تجاهل القيم الفاضية
	        }

	        try {
	            Long id = Long.parseLong(userId.trim());

	            UserAPI userApi = new UserAPI(id);

	            if (userApi.getUser() == null) {
	                continue;
	            }

	            String email = userApi.getUser().getUserEMail();

	            if (email != null && !email.isEmpty()) {
	                sendReminder(
	                    rs,
	                    rs.getString("FROM_NAME_AR"),
	                    "",
	                    rs.getString("transfer_from_dept_AR"),
	                    rs.getString("transfer_recipient_AR"),
	                    rs.getString("TYPE_AR"),
	                    email
	                );
	            }

	        } catch (NumberFormatException e) {
	            System.err.println("Invalid userId: " + userId);
	        } catch (Exception e) {
	            System.err.println("User not found for id: " + userId);
	        }
	    }
	}
	private void sendReminder(
	        ResultSet rs,
	        String fromName,
	        String toName,
	        String fromDept,
	        String toDept,
	        String type,
	        String email
	) throws Exception {
		String transferDueDate="";
		if(rs.getString("TRANSFER_DUEDATE") != null && !rs.getString("TRANSFER_DUEDATE").isEmpty() )
	     transferDueDate = formatDate(rs.getString("TRANSFER_DUEDATE"));
		
		String folderDueDate="";
		if(rs.getString("FOLDER_DUEDATE") != null && !rs.getString("FOLDER_DUEDATE").isEmpty() )
	     folderDueDate = rs.getString("FOLDER_DUEDATE");
		
	    String label = rs.getString("LABEL");
	    String referenceNumber = replaceCharacters(rs.getString("REFERENCE_NUMBER"));

	    org.json.JSONObject json = new org.json.JSONObject();
	    json.put("label", label);
	    json.put("type", type);
	    json.put("referenceNumber", referenceNumber);
	    json.put("TRANSFER_DUEDATE", transferDueDate);
	    json.put("FOLDER_DUEDATE", folderDueDate);
	    json.put("email", email);
	    json.put("from_name_dept", fromDept);
	    json.put("from_name", fromName);
	    json.put("to_name_dept", toDept);
	    json.put("to_name", toName);

	    try {
	        CTSMail.sendMailReminder(json);
	        System.out.println("Reminder email sent for transferId: " +
	                rs.getString("CTS_TRANSFER_DKEY"));
	    } catch (Exception e) {
	        System.err.println("Failed to send reminder for transferId: " +
	                rs.getString("CTS_TRANSFER_DKEY"));
	        e.printStackTrace();
	    }
	}
	private String formatDate(String dateStr) throws Exception {
	    SimpleDateFormat original = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
	    SimpleDateFormat target = new SimpleDateFormat("dd-MM-yyyy");
	    return target.format(original.parse(dateStr));
	}
	
	/*private String replaceCharacters(String param) {
		return param.replaceAll("0", "\\\u0660").replaceAll("1", "\\\u0661").replaceAll("2", "\\\u0662")
				.replaceAll("3", "\\\u0663").replaceAll("4", "\\\u0664").replaceAll("5", "\\\u0665")
				.replaceAll("6", "\\\u0666").replaceAll("7", "\\\u0667").replaceAll("8", "\\\u0668")
				.replaceAll("9", "\\\u0669");
	}*/
	private String replaceCharacters(String input) {
	    StringBuilder result = new StringBuilder();
	    for (char ch : input.toCharArray()) {
	        if (ch >= '0' && ch <= '9') {
	            result.append((char) (ch - '0' + 0x0660));
	        } else if (ch == '/') {
	            // اجعل الـ slash يتصرف LTR
	            result.append("\u200E/\u200E");
	        } else {
	            result.append(ch);
	        }
	    }
	    // اجعل النص كله LTR
	    return "\u202A" + result.toString() + "\u202C";
	}

	@Override
	public void cancel() {
		// TODO Auto-generated method stub

	}

	@Override
	public String getIdentity() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getName() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getResult() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setArguments(String[] arg0) {
		// TODO Auto-generated method stub

	}
	
}
