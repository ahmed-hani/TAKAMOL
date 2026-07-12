package es.cls.mmsc.objects.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.services.CTSCService;

public class MeetingAgendaVote {
	private int dkey;
	private int agendaId;
	private int documentId;
	private int userId;
	private String vote;
	private String userFirstName;
	private String userLastName;
	public int getDkey() {
		return dkey;
	}
	public void setDkey(int dkey) {
		this.dkey = dkey;
	}
	public int getAgendaId() {
		return agendaId;
	}
	public void setAgendaId(int agendaId) {
		this.agendaId = agendaId;
	}
	public int getDocumentId() {
		return documentId;
	}
	public void setDocumentId(int documentId) {
		this.documentId = documentId;
	}
	public int getUserId() {
		return userId;
	}
	public void setUserId(int userId) {
		this.userId = userId;
	}
	public String getVote() {
		return vote;
	}
	public void setVote(String vote) {
		this.vote = vote;
	}
	public String getUserFirstName() {
		return userFirstName;
	}
	public void setUserFirstName(String userFirstName) {
		this.userFirstName = userFirstName;
	}
	public String getUserLastName() {
		return userLastName;
	}
	public void setUserLastName(String userLastName) {
		this.userLastName = userLastName;
	}
	public MeetingAgendaVote() {
		super();
		// TODO Auto-generated constructor stub
	}
	public void vote(String agendaId, String userId, String documentId, String vote){
		String query = "Select * from MEETING_AGENDA_VOTE where DOCUMENT_ID = ? and USERID = ? and AGENDA_ID = ?";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, Integer.parseInt(documentId));
			ps.setInt(2, Integer.parseInt(userId));
			ps.setInt(3, Integer.parseInt(agendaId));
			rs = ps.executeQuery();
			if(rs.next()) {
				SqlTool.execute("CTS", "update MEETING_AGENDA_VOTE set VOTE_ID = '"+vote+"' where DOCUMENT_ID = '"+documentId+"' and USERID = '"+userId+"' and AGENDA_ID = '"+agendaId+"'");
			}else{
				SqlTool.execute("CTS", "insert into MEETING_AGENDA_VOTE values ((select COALESCE(MAX(dkey), 0)+1 from MEETING_AGENDA_VOTE),'"+agendaId+"','"+documentId+"','"+userId+"','"+vote+"')");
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
	}
	public JSONObject getAgendaVote(String agendaId,String documentId) throws JSONException{
		JSONObject jsonObj = new JSONObject();
		String query = "select VOTE_ID, count(1) cnt from MEETING_AGENDA_VOTE "
					+ "where document_id = "+documentId+" and agenda_id = "+agendaId+" "
					+ "group by VOTE_ID";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			rs = ps.executeQuery();
			while(rs.next()){
				jsonObj.put(rs.getString("VOTE_ID"), rs.getString("cnt"));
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
		return jsonObj;
	}
	public JSONArray getAgendaDetailedVote(String documentId) throws JSONException{
		JSONArray jRet = new JSONArray();
		JSONObject jsonAgenda = new JSONObject();
		JSONArray jsonVoteArray = new JSONArray();
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		String query = "select mag.dkey, mag.subject, mag.vote_id, mat.role, " + 
						"mat.userID, cu.firstname || ' ' || cu.lastname username, " + 
						"(select mvo.Name_ar from meeting_agenda_vote mav " +
							"left join meeting_vote_option mvo " + 
							"on mvo.dkey = mav.vote_id " + 
							"where mav.userid = mat.userId and mav.agenda_id = mag.dkey) voteOption " + 
						"from meeting_agenda mag " + 
						"inner join meeting_attendance mat " + 
						"on mat.document_id = mag.document_id " + 
						"inner join "+portalSchema+".csuser cu " + 
						"on cu.dkey = mat.userid " + 
						"where mag.document_id = '"+documentId+"' " + 
						"order by mag.dkey asc";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			rs = ps.executeQuery();
			String agendaId = "0";
			while(rs.next()){
				if(!agendaId.equals(rs.getString("dkey"))){
					if(!agendaId.equals("0")) {
						jsonAgenda.put("VoteDetail", jsonVoteArray);
						jRet.put(jsonAgenda);
					}
					agendaId = rs.getString("dkey");
					jsonAgenda = new JSONObject();
					jsonAgenda.put("Subject", rs.getString("subject"));
					jsonVoteArray = new JSONArray();
				}
				JSONObject jsonVote = new JSONObject();
				jsonVote.put("Username", rs.getString("username"));
				jsonVote.put("Role", rs.getString("role"));
				jsonVote.put("Vote", rs.getString("voteOption"));
				jsonVoteArray.put(jsonVote);
			}
			jsonAgenda.put("VoteDetail", jsonVoteArray);
			jRet.put(jsonAgenda);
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
		return jRet;
	}
	public List<MeetingAgendaVote> getAgendaVoteList(String agendaId,String documentId) throws JSONException{
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		List<MeetingAgendaVote> meetingAgendaVoteList = new ArrayList<MeetingAgendaVote>();
		String query = "SELECT mav.*,cu.FIRSTNAME_AR,cu.LASTNAME_AR,cu.FIRSTNAME,cu.LASTNAME "
				+ "FROM MEETING_AGENDA_VOTE mav "
				+ "INNER JOIN "+portalSchema+".CSUSER cu "
				+ "ON cu.DKEY = mav.USERID "
				+ "WHERE document_id = "+documentId+" and agenda_id = "+agendaId;
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			rs = ps.executeQuery();
			while(rs.next()){
				MeetingAgendaVote meetingAgendaVote = new MeetingAgendaVote();
				meetingAgendaVote = resultSetToMeetingAgendaVote(rs);
				meetingAgendaVoteList.add(meetingAgendaVote);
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
		return meetingAgendaVoteList;
	}
	public List<MeetingAgendaVote> getAgendaVoteListByUserId(String documentId,String userId) throws JSONException{
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		List<MeetingAgendaVote> meetingAgendaVoteList = new ArrayList<MeetingAgendaVote>();
		String query = "SELECT mav.*,cu.FIRSTNAME_AR,cu.LASTNAME_AR,cu.FIRSTNAME,cu.LASTNAME "
				+ "FROM MEETING_AGENDA_VOTE mav "
				+ "INNER JOIN "+portalSchema+".CSUSER cu "
				+ "ON cu.DKEY = mav.USERID "
				+ "WHERE document_id = "+documentId+" and userid = " + userId;
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			rs = ps.executeQuery();
			while(rs.next()){
				MeetingAgendaVote meetingAgendaVote = new MeetingAgendaVote();
				meetingAgendaVote.setAgendaId(rs.getInt("AGENDA_ID"));
				meetingAgendaVote.setVote(rs.getString("VOTE_ID"));
				meetingAgendaVoteList.add(meetingAgendaVote);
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
		return meetingAgendaVoteList;
	}
	public MeetingAgendaVote resultSetToMeetingAgendaVote(ResultSet rs){
		MeetingAgendaVote meetingAgendaVote = null;
		try {
			meetingAgendaVote = new MeetingAgendaVote();
			meetingAgendaVote.setDkey(rs.getInt("DKEY"));
			meetingAgendaVote.setAgendaId(rs.getInt("AGENDA_ID"));
			meetingAgendaVote.setDocumentId(rs.getInt("DOCUMENT_ID"));
			meetingAgendaVote.setUserId(rs.getInt("USERID"));
			if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("en")){
				meetingAgendaVote.setUserFirstName(rs.getString("FIRSTNAME"));
				meetingAgendaVote.setUserLastName(rs.getString("LASTNAME"));
			}else{
				meetingAgendaVote.setUserFirstName(rs.getString("FIRSTNAME_AR"));
				meetingAgendaVote.setUserLastName(rs.getString("LASTNAME_AR"));
			}
			meetingAgendaVote.setVote(rs.getString("VOTE_ID"));
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return meetingAgendaVote;
	}
}
