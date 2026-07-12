package es.cls.mmsc.objects.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Hashtable;
import java.util.List;

import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.transaction.RecordSet.Record;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.Transfer;
import es.cls.data.core.CoreDao;
import es.cls.fld.FldMigration;
import es.cls.services.CTSCService;

public class MMSFolder {
	public MMSFolder() {
		super();
		// TODO Auto-generated constructor stub
	}
	public JSONObject getFolderById(int folderId) throws Exception{
		JSONObject jsonO = null;
		String query = "Select * from CSFOLDER where DKEY = ?";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, folderId);
			rs = ps.executeQuery();
			jsonO = new JSONObject();
			jsonO = MMSUtilities.convertToJSONObject(rs);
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
		return jsonO;
	}
	public boolean checkMeetingStartedById(int folderId) throws Exception{
		String query = "Select STARTED from CSFOLDER where DKEY = ?";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, folderId);
			rs = ps.executeQuery();
			if(rs.next()){
				if(rs.getInt("STARTED")==1){
					return true;
				}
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
		return false;
	}
	public static boolean completeMainMeeting(String documentId) throws Exception{
		boolean result = false;
		List<Transfer> list = Correspondence.getInboxTransfers(documentId);
		if (list.isEmpty()){
			result=true;
			Hashtable<String, Object> fields = new Hashtable<String, Object>();
			fields.put(FldMigration.CSFOLDER.STATUS, "Closed");
			
			CTSCService ctscService = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
			Record record = new Record(ctscService.getDBName(), FldMigration.CSFOLDER.TableName, null, null, documentId, fields);
			record.save();
//			sendMeetingMail(documentId);
		}
		return result;
	}
	public static JSONObject checkConflictMeetingByUserCodeAndFolderId(int documentId,String usercode) throws Exception{
		JSONObject jRet = new JSONObject();
		boolean result = false;
		JSONObject meeting = new JSONObject();
		meeting = new MMSFolder().getFolderById(documentId);
		int meetingBeginTime = MMSUtilities.convertTimeToMinutes(meeting.getString("begin_time"));
		int meetingEndTime = MMSUtilities.convertTimeToMinutes(meeting.getString("end_time"));
		String query = "Select * from cts_folder_transfer "
				+ "where ((type  = 'Meeting' and TRANSFER_STATUS = 'Pending' and status='Closed' "
				+ "and folder_id in (select document_id from MEETING_AGENDA where MEETING_AGENDA.END_DATE is null)) "
				+ "or (type  = 'Appointment' and TRANSFER_STATUS = 'Pending' and status='Created' )) "
				+ "and transfer_to = ?  and receive_date = ? and (MEETING_FOR_APPROVAL not in ('1','2') or MEETING_FOR_APPROVAL is null)";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setString(1, usercode);
			ps.setString(2, meeting.getString("receive_date"));
			rs = ps.executeQuery();
			while(rs.next()){
				if(result==false){
					int beginTimeMinutes = MMSUtilities.convertTimeToMinutes(rs.getString("begin_time"));
					int endTimeMinutes = MMSUtilities.convertTimeToMinutes(rs.getString("end_time"));
					result = MMSUtilities.checkConflictTimes(meetingBeginTime, meetingEndTime, beginTimeMinutes, endTimeMinutes);
					if(result==true){
						jRet.put("ConflictStartTime", rs.getString("begin_time"));
						jRet.put("ConflictEndTime", rs.getString("end_time"));
						jRet.put("ConflictSubject", rs.getString("label"));
					}
				}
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
		jRet.put("Conflict", result);
		return jRet;
	}
	public static JSONObject checkConflictMeetingByUserCodeAndDateAndBeginTimeAndEndTime(String date, String beginTime, String endTime ,String usercode, String transferId) throws Exception{
		JSONObject jRet = new JSONObject();
		boolean result = false;
		int meetingBeginTime = MMSUtilities.convertTimeToMinutes(beginTime);
		int meetingEndTime = MMSUtilities.convertTimeToMinutes(endTime);
		String query = "Select * from cts_folder_transfer "
				+ "where ((type  = 'Meeting' and TRANSFER_STATUS = 'Pending' and status='Closed' "
				+ "and folder_id in (select document_id from MEETING_AGENDA where MEETING_AGENDA.END_DATE is null)) "
				+ "or (type  = 'Appointment' and TRANSFER_STATUS = 'Pending' and status='Created' )) "
				+ "and transfer_to = ?  and receive_date = ? "
				+ "and (MEETING_FOR_APPROVAL not in ('1','2') or MEETING_FOR_APPROVAL is null) "
				+ "and transfer_id != ?";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setString(1, usercode);
			ps.setString(2, date);
			ps.setString(3, transferId);
			rs = ps.executeQuery();
			while(rs.next()){
				if(result==false){
					int beginTimeMinutes = MMSUtilities.convertTimeToMinutes(rs.getString("begin_time"));
					int endTimeMinutes = MMSUtilities.convertTimeToMinutes(rs.getString("end_time"));
					result = MMSUtilities.checkConflictTimes(meetingBeginTime, meetingEndTime, beginTimeMinutes, endTimeMinutes);
					if(result==true){
						jRet.put("ConflictStartTime", rs.getString("begin_time"));
						jRet.put("ConflictEndTime", rs.getString("end_time"));
						jRet.put("ConflictSubject", rs.getString("label"));
					}
				}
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
		jRet.put("Conflict", result);
		return jRet;
	}
}
