package es.cls.mmsc.objects.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.webdav.lib.properties.GetLastModifiedProperty;
import org.json.JSONArray;

import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.data.core.CoreDao;
import es.cls.data.core.CsUserObject;

public class Attendance {
	private int dkey;
	private int userId;
	private String userName;
	private int documentId;
	private int needConfirmation;
	private int confirmed;
	private String role;
	
	public Attendance() {
		super();
		// TODO Auto-generated constructor stub
	}
	public Attendance(int userId, int documentId, String role, int needConfirmation) {
		super();
		this.userId = userId;
		this.documentId = documentId;
		this.role = role;
		this.needConfirmation = needConfirmation;
		this.confirmed = 0;
	}
	public int getDkey() {
		return dkey;
	}
	public void setDkey(int dkey) {
		this.dkey = dkey;
	}
	public int getUserId() {
		return userId;
	}
	public void setUserId(int userId) {
		this.userId = userId;
	}
	public int getDocumentId() {
		return documentId;
	}
	public void setDocumentId(int documentId) {
		this.documentId = documentId;
	}
	public String getRole() {
		return role;
	}
	public void setRole(String role) {
		this.role = role;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public int getNeedConfirmation() {
		return needConfirmation;
	}
	public void setNeedConfirmation(int needConfirmation) {
		this.needConfirmation = needConfirmation;
	}
	public int getConfirmed() {
		return confirmed;
	}
	public void setConfirmed(int confirmed) {
		this.confirmed = confirmed;
	}
	public boolean checkExist(){
		boolean exist = false;
		String query = "Select * from MEETING_ATTENDANCE where USERID = ? and DOCUMENT_ID = ?";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, this.userId);
			ps.setInt(2, this.documentId);
			rs = ps.executeQuery();
			if (rs.next()) {
				exist = true;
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
		return exist;
	}
	public boolean checkExistWithDkey(int dkey){
		boolean exist = false;
		String query = "Select * from MEETING_ATTENDANCE where USERID = ? and DOCUMENT_ID = ? and not DKEY = ?";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, this.userId);
			ps.setInt(2, this.documentId);
			ps.setInt(3, dkey);
			rs = ps.executeQuery();
			if (rs.next()) {
				exist = true;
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
		return exist;
	}
	public String addAttendance(){
		if(checkExist()==false){
			SqlTool.execute("CTS", "insert into MEETING_ATTENDANCE  (DKEY,USERID,DOCUMENT_ID,ROLE,NEED_CONFIRMATION,CONFIRMED) "
					+ "values ((select nvl(max(dkey),0)+1 dkey from MEETING_ATTENDANCE),"+this.userId+","+this.documentId+",'"+this.role+"',"+this.needConfirmation+","+this.confirmed+")");
			return "true";
		}
		return "false";
	}
	public String editAttendance(int dkey){
		if(checkExistWithDkey(dkey)==false){
			SqlTool.execute("CTS", "update MEETING_ATTENDANCE set USERID = "+this.userId+",ROLE='"+this.role+"',NEED_CONFIRMATION="+this.needConfirmation+" "
					+ ",CONFIRMED=0 where DKEY = "+dkey);
			return "true";
		}
		return "false";
	}
	public String deleteAttendance(int dkey){
		SqlTool.execute("CTS", "delete from MEETING_ATTENDANCE where DKEY = "+dkey);
		return "true";
	}
	public boolean checkAllConfirmedByDocumentId(int documentId){
		String query = "Select * from MEETING_ATTENDANCE where NEED_CONFIRMATION = 1 and CONFIRMED = 0 and DOCUMENT_ID = ?";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, documentId);
			rs = ps.executeQuery();
			if(rs.next()) {
				return false;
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
		return true;
	}
	public boolean checkMeetingConfirmedByDocumentId(int documentId){
//		String query = "Select * from csfolder where Status = 'Closed' and dkey = ? and CREATED_BY = ?";
		String query = "Select * from csfolder where Status = 'Closed' and dkey = ?";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, documentId);
//			ps.setString(2, CurrentCTSPreferences.getCtsUser());
			rs = ps.executeQuery();
			if(rs.next()) {
				return true;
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
	public boolean hasAttendance(int documentId){
		String query = "Select * from MEETING_ATTENDANCE where DOCUMENT_ID = ?";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, documentId);
			rs = ps.executeQuery();
			if(rs.next()) {
				return true;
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
	public boolean userCanConfirmMeeting(int userId,int documentId){
		String query = "Select * from MEETING_ATTENDANCE where NEED_CONFIRMATION = 1 and DOCUMENT_ID = ? and USERID = ?";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, documentId);
			ps.setInt(2, userId);
			rs = ps.executeQuery();
			if(rs.next()) {
				return true;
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
	public List<Attendance> getAllAttendanceByDocumentId(int documentId){
		List<Attendance> attendanceArray = new ArrayList<Attendance>();
		String query = "Select * from MEETING_ATTENDANCE where DOCUMENT_ID = ?";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, documentId);
			rs = ps.executeQuery();
			while(rs.next()) {
				Attendance attendance = new Attendance();
				attendance = resultSetToAttendance(rs);
				attendanceArray.add(attendance);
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
		return attendanceArray;
	}
	public List<Attendance> getAllAttendanceNeedConfirmationByDocumentId(int documentId){
		List<Attendance> attendanceArray = new ArrayList<Attendance>();
		String query = "Select * from MEETING_ATTENDANCE where DOCUMENT_ID = ? and NEED_CONFIRMATION = 1";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, documentId);
			rs = ps.executeQuery();
			while(rs.next()) {
				Attendance attendance = new Attendance();
				attendance = resultSetToAttendance(rs);
				attendanceArray.add(attendance);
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
		return attendanceArray;
	}
	public List<Attendance> getAllAttendanceByUserId(int userId){
		List<Attendance> attendanceArray = new ArrayList<Attendance>();
		String query = "Select * from MEETING_ATTENDANCE where USERID = ?";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, userId);
			rs = ps.executeQuery();
			while(rs.next()) {
				Attendance attendance = new Attendance();
				attendance = resultSetToAttendance(rs);
				attendanceArray.add(attendance);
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
		return attendanceArray;
	}
	public Attendance resultSetToAttendance(ResultSet rs){
		Attendance attendance = null;
		try {
			attendance = new Attendance();
			attendance.setDkey(rs.getInt("DKEY"));
			attendance.setUserId(rs.getInt("USERID"));
			String fullname = CoreDao.getUserByDkey(Long.parseLong(rs.getString("USERID"))).getFirstnameAr()+" "+CoreDao.getUserByDkey(Long.parseLong(rs.getString("USERID"))).getLastnameAr();
			attendance.setUserName(fullname);
			attendance.setRole(rs.getString("ROLE") != null ? rs.getString("ROLE") : "");
			attendance.setNeedConfirmation(rs.getInt("NEED_CONFIRMATION"));
			if(rs.getInt("NEED_CONFIRMATION") == 0) {
				attendance.setConfirmed(1);
			}else {
				attendance.setConfirmed(rs.getInt("CONFIRMED"));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return attendance;
	}
}
