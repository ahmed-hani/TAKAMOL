package ects.cls.history;

import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Hashtable;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;

public class SentHistory extends ACTSDBObject{
	private static final String dPortalDBName = "dPortal";
	private static final String ctsDBName = "CTS";
	
	public static final class Table{
		public static final String TableName = "CTS_SENT_HISTORY";
	    public static final String DKEY = "DKEY";
	    public static final String TRANSFER_ID = "TRANSFER_ID";
	    public static final String FOLDER_ID = "FOLDER_ID";
	    public static final String SENT_BY_ID = "SENT_BY_ID";
	    public static final String SENT_BY_EMAIL = "SENT_BY_EMAIL";
	    public static final String SENT_TO_EMAIL = "SENT_TO_EMAIL";
	    public static final String SENT_CC_EMAIL = "SENT_CC_EMAIL";
	    public static final String SUBJECT = "SUBJECT";
	    public static final String ATTACHMENTS = "ATTACHMENTS";
	    public static final String BODY = "BODY";
	    public static final String TYPE = "TYPE";
	    public static final String SENT_DATE = "SENT_DATE";
	    public static final String SENT_DATE_HIJRI = "SENT_DATE_HIJRI";
	    public static final String SENT_TIME = "SENT_TIME";
	}
	
	public SentHistory() throws Exception{
	    super("CTS_SENT_HISTORY");
	}

	public void InsertHistory(String folderId, String transferId, String sentByEmail, String toEmail, String ccEmail, String subject, String attachments, String body, String type) {
		try {
			Calendar cal = Calendar.getInstance();
			String dateString = new SimpleDateFormat("dd/MM/yyyy").format(cal.getTime());
			CTSUtilities.convertDateFormatTime(dateString);
			java.sql.Date sentDate = new java.sql.Date(CTSUtilities.converStringDate(dateString).getTime());
			String sentDateHijri = PSDManager.getHijriDate(sentDate, "dd-mm-yyyy");
			DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
			String sentTime = dateFormat.format(cal.getTime());
			
			setAttribute(SentHistory.Table.TRANSFER_ID, transferId);
			setAttribute(SentHistory.Table.FOLDER_ID, folderId);
			setAttribute(SentHistory.Table.SENT_BY_ID, CurrentCTSPreferences.getCtsUserId());
			setAttribute(SentHistory.Table.SENT_BY_EMAIL, sentByEmail);
			setAttribute(SentHistory.Table.SENT_TO_EMAIL, toEmail);
			setAttribute(SentHistory.Table.SENT_CC_EMAIL, ccEmail);
			setAttribute(SentHistory.Table.SUBJECT, subject);
			setAttribute(SentHistory.Table.ATTACHMENTS, attachments);
			setAttribute(SentHistory.Table.BODY, body);
			setAttribute(SentHistory.Table.TYPE, type);
			setAttribute(SentHistory.Table.SENT_DATE, sentDate);
			setAttribute(SentHistory.Table.SENT_DATE_HIJRI, sentDateHijri);
			setAttribute(SentHistory.Table.SENT_TIME, sentTime);
			save();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public JSONArray getHistoryByDocumentId(String documentId) {
		JSONArray historyArray = new JSONArray();
		String currUserId = CurrentCTSPreferences.getCtsUserId();
		String dbName;
		ResultSet rs = null;
		DBUtil db  = null;
		Hashtable attachmentsName = new Hashtable();
		try {
			db = new DBUtil("CTS");
			String sqlQuery = "SELECT * FROM CTS_SENT_HISTORY WHERE FOLDER_ID = '"+documentId+"' ";
			if(db.getJDBCDriverInfo().isOracle()){
				sqlQuery += " order by SENT_DATE DESC, TO_DATE(SENT_TIME, 'hh24:MI:SS') DESC ";
			}
			else{
				sqlQuery += " order by SENT_DATE DESC, convert(varchar, SENT_TIME, 108) DESC ";
			}
			rs = db.execQuery(sqlQuery);
			String emailTr = clsStaticData.transKeyWord("SentViaEmail", CurrentESSession.getAttributeString("language1", "AR"));
			String faxTr = clsStaticData.transKeyWord("SentViaFax", CurrentESSession.getAttributeString("language1", "AR"));
			while(rs.next()){
				JSONObject historyObject = new JSONObject();
				UserAPI user = new UserAPI(Long.parseLong(rs.getString("SENT_BY_ID")));
				String attachments = "";
				if(rs.getString("ATTACHMENTS") != null) {
					String attachmentsIdsStr = "";
					List<String> attachmentsIds =  Arrays.asList(rs.getString("ATTACHMENTS").split(";"));
					for(int i = 0; i < attachmentsIds.size(); i++){
						if(!attachmentsName.containsKey(attachmentsIds.get(i))) {
							String sqlAttachmentQuery = "SELECT ATTACH_NAME FROM CTS_ATTACHMENT WHERE DKEY = '"+attachmentsIds.get(i)+"'";
							String attachmentName = SqlTool.selectOneString("CTS", sqlAttachmentQuery);
							attachmentsName.put(attachmentsIds.get(i), attachmentName);
						}
						attachments += attachmentsName.get(attachmentsIds.get(i)) + ";";
					}
				}
				historyObject.put("SentFrom", user.getUser().getUserCode());
				historyObject.put("SentByEmail", rs.getString("SENT_BY_EMAIL"));
				historyObject.put("SentTo", rs.getString("SENT_TO_EMAIL"));
				historyObject.put("SentCC", rs.getString("SENT_CC_EMAIL"));
				historyObject.put("Subject", rs.getString("SUBJECT"));
				historyObject.put("Body", rs.getString("BODY"));
				historyObject.put("SentDate", rs.getString("SENT_DATE"));
				historyObject.put("SentDateHijri", rs.getString("SENT_DATE_HIJRI"));
				historyObject.put("SentTime", rs.getString("SENT_TIME"));
				historyObject.put("Type", rs.getString("TYPE").equals("Email") ? emailTr : faxTr);
				historyObject.put("SentType", rs.getString("TYPE"));
				historyObject.put("Attachments", attachments);
				historyArray.put(historyObject);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return historyArray;
	}
	
}
