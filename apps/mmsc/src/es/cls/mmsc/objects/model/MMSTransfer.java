package es.cls.mmsc.objects.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.db.DBUtil;
import es.cls.ctsc.preference.CurrentCTSPreferences;

public class MMSTransfer {
	public MMSTransfer() {
		super();
		// TODO Auto-generated constructor stub
	}
	public JSONArray getMeetingTransferByUserCode(String userCode) throws Exception{
		JSONArray jsonArray = new JSONArray();
		String closedMeetingQuery = "select t.*, F.BEGIN_TIME, F.END_TIME, F.PLACE, 'Closed' EVENT_TYPE, F.FOR_APPROVAL, t.TRANSFER_STATUS "
				+ "from CTS_MEETING_TRANSFER t "
				+ "inner join csfolder f "
				+ "on f.dkey = t.folder_id "
				+ "where t.TRANSFER_TO = ? and f.TYPE = 'Meeting' "
				+ "and F.BEGIN_TIME is not null and F.END_TIME is not null "
				+ "and F.PLACE is not null "
				+ "and t.TRANSFER_STATUS = 'Pending' and t.STATUS = 'Closed' "
				+ "and t.folder_id in (select document_id from MEETING_AGENDA where MEETING_AGENDA.END_DATE is not null) "
				+ "and F.FOR_APPROVAL is null";
		String rejectedMeetingquery = "select t.*, F.BEGIN_TIME, F.END_TIME, F.PLACE, 'Rejected' EVENT_TYPE, F.FOR_APPROVAL, t.TRANSFER_STATUS "
				+ "from CTS_MEETING_TRANSFER t "
				+ "inner join csfolder f "
				+ "on f.dkey = t.folder_id "
				+ "where t.TRANSFER_TO = ? and f.TYPE = 'Meeting' "
				+ "and F.BEGIN_TIME is not null and F.END_TIME is not null "
				+ "and F.PLACE is not null "
				+ "and ((t.TRANSFER_STATUS IN ('Inbox') and t.TRANSFER_SUBJECT is not null) "
				+ "or t.TRANSFER_STATUS IN ('Canceled')) "
				+ "and F.FOR_APPROVAL is null";
		String acceptedMeetingQuery = "select t.*, F.BEGIN_TIME, F.END_TIME, F.PLACE, 'Accepted' EVENT_TYPE, F.FOR_APPROVAL, t.TRANSFER_STATUS "
				+ "from CTS_MEETING_TRANSFER t "
				+ "inner join csfolder f "
				+ "on f.dkey = t.folder_id "
				+ "where t.TRANSFER_TO = ? and f.TYPE = 'Meeting' "
				+ "and F.BEGIN_TIME is not null and F.END_TIME is not null "
				+ "and F.PLACE is not null "
				+ "and t.TRANSFER_STATUS = 'Pending' and t.STATUS = 'Closed' "
				+ "and t.folder_id in (select document_id from MEETING_AGENDA where MEETING_AGENDA.END_DATE is null) "
				+ "and F.FOR_APPROVAL is null";
		String finalReportMeetingQuery = "select t.*, F.BEGIN_TIME, F.END_TIME, F.PLACE, 'FinalReport' EVENT_TYPE, F.FOR_APPROVAL, t.TRANSFER_STATUS "
				+ "from CTS_MEETING_TRANSFER t "
				+ "inner join csfolder f "
				+ "on f.dkey = t.folder_id "
				+ "where t.TRANSFER_TO = ? and f.TYPE = 'Meeting' "
				+ "and F.BEGIN_TIME is not null and F.END_TIME is not null "
				+ "and F.PLACE is not null "
				+ "and t.TRANSFER_STATUS = 'Inbox' and t.STATUS = 'Closed' "
				+ "and t.folder_id in (select document_id from MEETING_AGENDA where MEETING_AGENDA.END_DATE is not null) "
				+ "and F.FOR_APPROVAL in ('1','2')";
		String appointmentQuery = "select t.*, F.BEGIN_TIME, F.END_TIME, F.PLACE, 'Appointment' EVENT_TYPE, F.FOR_APPROVAL, t.TRANSFER_STATUS "
				+ "from CTS_MEETING_TRANSFER t "
				+ "inner join csfolder f "
				+ "on f.dkey = t.folder_id "
				+ "where t.TRANSFER_TO = ? and f.TYPE = 'Appointment' "
				+ "and F.BEGIN_TIME is not null and F.END_TIME is not null "
				+ "and F.PLACE is not null "
				+ "and t.TRANSFER_STATUS in ('Pending','Completed') and t.STATUS = 'Created'";
//		String inboxMeetingQuery = "select t.*, F.BEGIN_TIME, F.END_TIME, F.PLACE, 'Inbox' EVENT_TYPE "
//				+ "from CTS_MEETING_TRANSFER t "
//				+ "inner join csfolder f "
//				+ "on f.dkey = t.folder_id "
//				+ "where t.TRANSFER_TO = ? and f.TYPE = 'Meeting' "
//				+ "and F.BEGIN_TIME is not null and F.END_TIME is not null "
//				+ "and F.PLACE is not null "
//				+ "and t.TRANSFER_STATUS IN ('Inbox') and t.TRANSFER_SUBJECT is null ";
		//String query = closedMeetingQuery + " union " + rejectedMeetingquery + " union " + acceptedMeetingQuery+ " union " + inboxMeetingQuery;
		String query = closedMeetingQuery + " union " + rejectedMeetingquery + " union " + acceptedMeetingQuery + " union " + finalReportMeetingQuery;
		query += " union " + appointmentQuery;
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setString(1, userCode);
			ps.setString(2, userCode);
			ps.setString(3, userCode);
			ps.setString(4, userCode);
			ps.setString(5, userCode);
			rs = ps.executeQuery();
			jsonArray = MMSUtilities.convertToJSONArray(rs);
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			try {
				DBUtil.close(dbUtil);
				if (ps != null) {
					ps.close();
				}
				if (rs != null) {
					rs.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return jsonArray;
	}
//	public JSONArray getClosedMeetingTransferByUserCode(String userCode) throws Exception{
//		JSONArray jsonArray = new JSONArray();
//		String query = "select t.*, F.BEGIN_TIME, F.END_TIME, F.PLACE, F.FOR_APPROVAL "
//						+ "from CTS_MEETING_TRANSFER t "
//						+ "inner join csfolder f "
//						+ "on f.dkey = t.folder_id "
//						+ "where t.TRANSFER_TO = ? and f.TYPE = 'Meeting' "
//						+ "and F.BEGIN_TIME is not null and F.END_TIME is not null "
//						+ "and F.PLACE is not null "
//						+ "and t.TRANSFER_STATUS = 'Pending' and t.STATUS = 'Closed' "
//						+ "and t.folder_id in (select document_id from MEETING_AGENDA where MEETING_AGENDA.END_DATE is not null) "
//						+ "and F.FOR_APPROVAL is null";
//		PreparedStatement ps = null;
//		ResultSet rs = null;
//		DBUtil dbUtil = null;
//		try {
//			dbUtil = new DBUtil("CTS");
//			ps = dbUtil.getConnection().prepareStatement(query);
//			ps.setString(1, userCode);
//			rs = ps.executeQuery();
//			jsonArray = MMSUtilities.convertToJSONArray(rs);
//		} catch (SQLException e) {
//			e.printStackTrace();
//		} finally {
//			try {
//				DBUtil.close(dbUtil);
//				if (ps != null) {
//					ps.close();
//				}
//				if (rs != null) {
//					rs.close();
//				}
//			} catch (SQLException e) {
//				e.printStackTrace();
//			}
//		}
//		return jsonArray;
//	}
//	public JSONArray getRejectedMeetingTransferByUserCode(String userCode) throws Exception{
//		JSONArray jsonArray = new JSONArray();
//		String query = "select t.*, F.BEGIN_TIME, F.END_TIME, F.PLACE, F.FOR_APPROVAL "
//						+ "from CTS_MEETING_TRANSFER t "
//						+ "inner join csfolder f "
//						+ "on f.dkey = t.folder_id "
//						+ "where t.TRANSFER_TO = ? and f.TYPE = 'Meeting' "
//						+ "and F.BEGIN_TIME is not null and F.END_TIME is not null "
//						+ "and F.PLACE is not null "
//						+ "and t.TRANSFER_STATUS IN ('Inbox') and t.TRANSFER_SUBJECT is not null "
//						+ "and F.FOR_APPROVAL is null";
//		PreparedStatement ps = null;
//		ResultSet rs = null;
//		DBUtil dbUtil = null;
//		try {
//			dbUtil = new DBUtil("CTS");
//			ps = dbUtil.getConnection().prepareStatement(query);
//			ps.setString(1, userCode);
//			rs = ps.executeQuery();
//			jsonArray = MMSUtilities.convertToJSONArray(rs);
//		} catch (SQLException e) {
//			e.printStackTrace();
//		} finally {
//			try {
//				DBUtil.close(dbUtil);
//				if (ps != null) {
//					ps.close();
//				}
//				if (rs != null) {
//					rs.close();
//				}
//			} catch (SQLException e) {
//				e.printStackTrace();
//			}
//		}
//		return jsonArray;
//	}
//	public JSONArray getAcceptedMeetingTransferByUserCode(String userCode) throws Exception{
//		JSONArray jsonArray = new JSONArray();
//		String query = "select t.*, F.BEGIN_TIME, F.END_TIME, F.PLACE, F.FOR_APPROVAL "
//				+ "from CTS_MEETING_TRANSFER t "
//				+ "inner join csfolder f "
//				+ "on f.dkey = t.folder_id "
//				+ "where t.TRANSFER_TO = ? and f.TYPE = 'Meeting' "
//				+ "and F.BEGIN_TIME is not null and F.END_TIME is not null "
//				+ "and F.PLACE is not null "
//				+ "and t.TRANSFER_STATUS = 'Pending' and t.STATUS = 'Closed' "
//				+ "and t.folder_id in (select document_id from MEETING_AGENDA where MEETING_AGENDA.END_DATE is null) "
//				+ "and F.FOR_APPROVAL is null";
//		PreparedStatement ps = null;
//		ResultSet rs = null;
//		DBUtil dbUtil = null;
//		try {
//			dbUtil = new DBUtil("CTS");
//			ps = dbUtil.getConnection().prepareStatement(query);
//			ps.setString(1, userCode);
//			rs = ps.executeQuery();
//			jsonArray = MMSUtilities.convertToJSONArray(rs);
//		} catch (SQLException e) {
//			e.printStackTrace();
//		} finally {
//			try {
//				DBUtil.close(dbUtil);
//				if (ps != null) {
//					ps.close();
//				}
//				if (rs != null) {
//					rs.close();
//				}
//			} catch (SQLException e) {
//				e.printStackTrace();
//			}
//		}
//		return jsonArray;
//	}
	public JSONArray getRejectedTransferByDocumentId(int documentId) throws Exception{
		JSONArray jsonArray = new JSONArray();
		DBUtil dbUtil1 = new DBUtil();
		String query = "Select t.TEMPLATE_VERSION,t.TRANSFER_SUBJECT,u.FIRSTNAME_AR,u.LASTNAME_AR, t.closedby_id , t.RETRANSFER_COMMENT , ATT.NEED_CONFIRMATION, ATT.CONFIRMED"
				+ " from CTS_MEETING_TRANSFER t "
				+ " inner join "+dbUtil1.getDBShema()+".CSUSER u "
				+ " on u.USERCODE = t.TRANSFER_TO "
				+ " INNER JOIN MEETING_ATTENDANCE ATT ON ATT.USERID = u.DKEY AND t.FOLDER_ID = ATT.DOCUMENT_ID "
				+ " where t.FOLDER_ID = ? and t.TYPE = 'Meeting' "
//				+ "and t.TRANSFER_SUBJECT is not null and t.TEMPLATE_VERSION > 0 "
				+ " and (t.TRANSFER_SUBJECT is not null or (t.TRANSFER_SUBJECT is null and t.TRANSFER_STATUS in ('Pending', 'Closed') and t.closedby_id is not null)) "
				+ " and t.TEMPLATE_VERSION is not null "
				+ " order by t.TEMPLATE_VERSION desc";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setString(1, String.valueOf(documentId));
//			ps.setString(2, CurrentCTSPreferences.getCtsUser());
			rs = ps.executeQuery();
			jsonArray = MMSUtilities.convertToJSONArray(rs);
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			try {
				DBUtil.close(dbUtil1);
				DBUtil.close(dbUtil);
				if (ps != null) {
					ps.close();
				}
				if (rs != null) {
					rs.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return jsonArray;
	}
	public Boolean checkAllApproveReport(int documentId) throws Exception{
		Boolean ret = true;
		DBUtil dbUtil = null;
		String query = "Select t.* "
				+ "from CTS_MEETING_TRANSFER t "
				+ "where t.FOLDER_ID = ? and t.TYPE = 'Meeting' "
				+ "and t.CREATED_BY != t.TRANSFER_TO and t.TRANSFER_STATUS = 'Inbox' and t.TRANSFER_FOR_APPROVAL = '1'";
		PreparedStatement ps = null;
		ResultSet rs = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setString(1, String.valueOf(documentId));
			rs = ps.executeQuery();
			if(rs.next()){
				ret = false;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			try {
				DBUtil.close(dbUtil);
				if (ps != null) {
					ps.close();
				}
				if (rs != null) {
					rs.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return ret;
	}
	public JSONArray getApprovalCommentsByDocumentId(int documentId) throws Exception{
		JSONArray jsonArray = new JSONArray();
		DBUtil dbUtil = null;
		DBUtil dbUtil1 = new DBUtil();
		String query = "Select t.TEMPLATE_VERSION,t.APPROVAL_COMMENT,u.FIRSTNAME_AR,u.LASTNAME_AR "
				+ "from CTS_MEETING_TRANSFER t "
				+ "inner join "+dbUtil1.getDBShema()+".CSUSER u "
				+ "on u.USERCODE = t.TRANSFER_TO "
				+ "where t.FOLDER_ID = ? and t.TYPE = 'Meeting' "
				+ "and t.TRANSFER_FOR_APPROVAL = '2' and t.TEMPLATE_VERSION > 0 "
				+ "order by t.TEMPLATE_VERSION asc";
		PreparedStatement ps = null;
		ResultSet rs = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setString(1, String.valueOf(documentId));
//			ps.setString(2, CurrentCTSPreferences.getCtsUser());
			rs = ps.executeQuery();
			jsonArray = MMSUtilities.convertToJSONArray(rs);
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			try {
				DBUtil.close(dbUtil);
				DBUtil.close(dbUtil1);
				if (ps != null) {
					ps.close();
				}
				if (rs != null) {
					rs.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return jsonArray;
	}
	public JSONArray getMeetingTransferByUserCodeAndStatus(String userCode,String status) throws Exception{
		JSONArray jsonArray = new JSONArray();
		String query = "";
		if(status.equalsIgnoreCase("final report")){
			query = "select t.*, F.BEGIN_TIME, F.END_TIME, F.PLACE, F.FOR_APPROVAL, t.TRANSFER_STATUS "
					+ "from CTS_MEETING_TRANSFER t "
					+ "inner join csfolder f "
					+ "on f.dkey = t.folder_id "
					+ "where t.TRANSFER_TO = ? and f.TYPE = 'Meeting' "
					+ "and F.BEGIN_TIME is not null and F.END_TIME is not null "
					+ "and F.PLACE is not null "
					+ "and t.TRANSFER_STATUS = 'Inbox' and t.STATUS = 'Closed' "
					+ "and t.folder_id in (select document_id from MEETING_AGENDA where MEETING_AGENDA.END_DATE is not null) "
					+ "and F.FOR_APPROVAL in ('2')";
		}else if(status.equalsIgnoreCase("final report for approval")){
			query = "select t.*, F.BEGIN_TIME, F.END_TIME, F.PLACE, F.FOR_APPROVAL, t.TRANSFER_STATUS "
					+ "from CTS_MEETING_TRANSFER t "
					+ "inner join csfolder f "
					+ "on f.dkey = t.folder_id "
					+ "where t.TRANSFER_TO = ? and f.TYPE = 'Meeting' "
					+ "and F.BEGIN_TIME is not null and F.END_TIME is not null "
					+ "and F.PLACE is not null "
					+ "and t.TRANSFER_STATUS = 'Inbox' and t.STATUS = 'Closed' "
					+ "and t.folder_id in (select document_id from MEETING_AGENDA where MEETING_AGENDA.END_DATE is not null) "
					+ "and F.FOR_APPROVAL in ('1')";
		}else if(status.equalsIgnoreCase("closed")){
			query = "select t.*, F.BEGIN_TIME, F.END_TIME, F.PLACE, F.FOR_APPROVAL, t.TRANSFER_STATUS "
					+ "from CTS_MEETING_TRANSFER t "
					+ "inner join csfolder f "
					+ "on f.dkey = t.folder_id "
					+ "where t.TRANSFER_TO = ? and f.TYPE = 'Meeting' "
					+ "and F.BEGIN_TIME is not null and F.END_TIME is not null "
					+ "and F.PLACE is not null "
					+ "and t.TRANSFER_STATUS = 'Pending' and t.STATUS = 'Closed' "
					+ "and t.folder_id in (select document_id from MEETING_AGENDA where MEETING_AGENDA.END_DATE is not null) "
					+ "and F.FOR_APPROVAL is null";
		}else if(status.equalsIgnoreCase("rejected")){
			query = "select t.*, F.BEGIN_TIME, F.END_TIME, F.PLACE, F.FOR_APPROVAL, t.TRANSFER_STATUS "
					+ "from CTS_MEETING_TRANSFER t "
					+ "inner join csfolder f "
					+ "on f.dkey = t.folder_id "
					+ "where t.TRANSFER_TO = ? and f.TYPE = 'Meeting' "
					+ "and F.BEGIN_TIME is not null and F.END_TIME is not null "
					+ "and F.PLACE is not null "
					+ "and ((t.TRANSFER_STATUS IN ('Inbox') and t.TRANSFER_SUBJECT is not null) "
					+ "or t.TRANSFER_STATUS IN ('Canceled')) "
					+ "and F.FOR_APPROVAL is null";
		}else if(status.equalsIgnoreCase("accepted")){
			query = "select t.*, F.BEGIN_TIME, F.END_TIME, F.PLACE, F.FOR_APPROVAL, t.TRANSFER_STATUS "
					+ "from CTS_MEETING_TRANSFER t "
					+ "inner join csfolder f "
					+ "on f.dkey = t.folder_id "
					+ "where t.TRANSFER_TO = ? and f.TYPE = 'Meeting' "
					+ "and F.BEGIN_TIME is not null and F.END_TIME is not null "
					+ "and F.PLACE is not null "
					+ "and t.TRANSFER_STATUS = 'Pending' and t.STATUS = 'Closed' "
					+ "and t.folder_id in (select document_id from MEETING_AGENDA where MEETING_AGENDA.END_DATE is null) "
					+ "and F.FOR_APPROVAL is null";
		}else if(status.equalsIgnoreCase("pending appointment")){
			query = "select t.*, F.BEGIN_TIME, F.END_TIME, F.PLACE, F.FOR_APPROVAL, t.TRANSFER_STATUS "
					+ "from CTS_MEETING_TRANSFER t "
					+ "inner join csfolder f "
					+ "on f.dkey = t.folder_id "
					+ "where t.TRANSFER_TO = ? and f.TYPE = 'Appointment' "
					+ "and F.BEGIN_TIME is not null and F.END_TIME is not null "
					+ "and F.PLACE is not null "
					+ "and t.TRANSFER_STATUS = 'Pending' and t.STATUS = 'Created'";
		}else if(status.equalsIgnoreCase("all appointment")){
			query = "select t.*, F.BEGIN_TIME, F.END_TIME, F.PLACE, F.FOR_APPROVAL, t.TRANSFER_STATUS "
					+ "from CTS_MEETING_TRANSFER t "
					+ "inner join csfolder f "
					+ "on f.dkey = t.folder_id "
					+ "where t.TRANSFER_TO = ? and f.TYPE = 'Appointment' "
					+ "and F.BEGIN_TIME is not null and F.END_TIME is not null "
					+ "and F.PLACE is not null "
					+ "and t.TRANSFER_STATUS in ('Pending','Completed') and t.STATUS = 'Created'";
		}
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setString(1, userCode);
			rs = ps.executeQuery();
			jsonArray = MMSUtilities.convertToJSONArray(rs);
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			try {
				DBUtil.close(dbUtil);
				if (ps != null) {
					ps.close();
				}
				if (rs != null) {
					rs.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return jsonArray;
	}
	public int getMaxTemplateVersion(int documentId,boolean forApproval) throws Exception{
		int version = 0;
		DBUtil dbUtil = null;
		DBUtil dbUtil1 = new DBUtil();
		String query = "Select max(TEMPLATE_VERSION) version from cts_transfer "
				+ "where FOLDER_ID = ?";
		if(forApproval){
			query += " and for_approval is not null";
		}else{
			query += " and for_approval is null";
		}
		PreparedStatement ps = null;
		ResultSet rs = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setString(1, String.valueOf(documentId));
			rs = ps.executeQuery();
			if(rs.next()){
				version = rs.getInt("version");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			try {
				DBUtil.close(dbUtil);
				DBUtil.close(dbUtil1);
				if (ps != null) {
					ps.close();
				}
				if (rs != null) {
					rs.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return version+1;
	}
}
