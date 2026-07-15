package es.cls.mmsc.objects.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.webdav.lib.properties.GetLastModifiedProperty;
import org.json.JSONArray;

import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.data.core.CoreDao;
import es.cls.data.core.CsUserObject;

public class Agenda {
	private int dkey;
	private String subject;
	private int discussionDuration;
	private int voteId;
	private int documentId;
	private String startDate;
	private String endDate;
	private String notes;
	private int isPaused;
	private String pauseDate;
	private String pausedTime;
	private String voteName;
	private int finalVoteId;
	private String finalVoteName;
	
	public Agenda() {
		super();
		// TODO Auto-generated constructor stub
	}
	
	public Agenda(String subject, int discussionDuration, int voteId, int documentId) {
		super();
		this.subject = subject;
		this.discussionDuration = discussionDuration;
		this.voteId  = voteId;
		this.documentId = documentId;
	}

	public int getDkey() {
		return dkey;
	}

	public void setDkey(int dkey) {
		this.dkey = dkey;
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public int getDiscussionDuration() {
		return discussionDuration;
	}

	public void setDiscussionDuration(int discussionDuration) {
		this.discussionDuration = discussionDuration;
	}

	public int getVoteId() {
		return voteId;
	}

	public void setVoteId(int voteId) {
		this.voteId = voteId;
	}

	public int getDocumentId() {
		return documentId;
	}

	public void setDocumentId(int documentId) {
		this.documentId = documentId;
	}
	

	public String getStartDate() {
		return startDate;
	}

	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}

	public String getEndDate() {
		return endDate;
	}

	public void setEndDate(String endDate) {
		this.endDate = endDate;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}

	public int getIsPaused() {
		return isPaused;
	}

	public void setIsPaused(int isPaused) {
		this.isPaused = isPaused;
	}

	public String getPauseDate() {
		return pauseDate;
	}

	public void setPauseDate(String pauseDate) {
		this.pauseDate = pauseDate;
	}

	public String getPausedTime() {
		return pausedTime;
	}

	public void setPausedTime(String pausedTime) {
		this.pausedTime = pausedTime;
	}

	public String getVoteName() {
		return voteName;
	}

	public void setVoteName(String voteName) {
		this.voteName = voteName;
	}
	
	public int getFinalVoteId() {
		return finalVoteId;
	}

	public void setFinalVoteId(int finalVoteId) {
		this.finalVoteId = finalVoteId;
	}
	
	public String getFinalVoteName() {
		return finalVoteName;
	}

	public void setFinalVoteName(String finalVoteName) {
		this.finalVoteName = finalVoteName;
	}

	public String addAgenda(){
		SqlTool.execute("CTS", "insert into MEETING_AGENDA  (DKEY,SUBJECT,DISCUSSION_DURATION,VOTE_ID,DOCUMENT_ID) "
					+ "values ((select nvl(max(dkey),0)+1 dkey from MEETING_AGENDA),'"+this.subject+"',"+this.discussionDuration+","+this.voteId+","+this.documentId+")");
		return "true";
	}
	public String editAgneda(int dkey){
		SqlTool.execute("CTS", "update MEETING_AGENDA set SUBJECT = '"+this.subject+"',DISCUSSION_DURATION='"+this.discussionDuration+"', "
				+ "VOTE_ID="+this.voteId+" where DKEY = "+dkey);
		return "true";
	}
	public String deleteAgneda(int dkey){
		SqlTool.execute("CTS", "delete from MEETING_AGENDA where DKEY = "+dkey);
		return "true";
	}
	public boolean canVote(String agendaId, String documentId) throws ParseException{
		String query = "Select * from MEETING_AGENDA where DOCUMENT_ID = ?  and DKEY = ? and VOTE_ID=1";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, Integer.parseInt(documentId));
			ps.setInt(2, Integer.parseInt(agendaId));
			rs = ps.executeQuery();
			if(rs.next()) {
				Agenda agenda = new Agenda();
				agenda = resultSetToAgenda(rs);
				if((agenda.getStartDate()==null && agenda.getEndDate()==null) 
						|| (agenda.getStartDate()!=null && agenda.getEndDate()!=null)){
					return false;
				}else{
					DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
					Date dateNow = new Date();
					Date startdate = dateFormat.parse(agenda.getStartDate());  
					if(dateNow.compareTo(startdate) > 0){
						return true;
					}
				}
			}else{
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
	public boolean updateStartDate(String agendaId, String documentId){
		String userCode = CurrentCTSPreferences.getCtsUser();
		String query = "Select MEETING_AGENDA.* "
						+ "from MEETING_AGENDA "
						+ "inner join CSFOLDER "
						+ "on CSFOLDER.DKEY = MEETING_AGENDA.DOCUMENT_ID "
						+ "where MEETING_AGENDA.DOCUMENT_ID = ? and MEETING_AGENDA.DKEY = ? "
						+ "and CSFOLDER.CREATED_BY = ?";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, Integer.parseInt(documentId));
			ps.setInt(2, Integer.parseInt(agendaId));
			ps.setString(3, userCode);
			rs = ps.executeQuery();
			if(rs.next()) {
				DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
				Date date = new Date();
				String startDate = dateFormat.format(date);
				SqlTool.execute("CTS", "update MEETING_AGENDA set START_DATE = '"+startDate+"' where DOCUMENT_ID = '"+documentId+"' and DKEY = '"+agendaId+"'");
			}else{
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
	public boolean updateEndDate(String agendaId, String documentId){
		String userCode = CurrentCTSPreferences.getCtsUser();
		String query = "Select MEETING_AGENDA.* "
						+ "from MEETING_AGENDA "
						+ "inner join CSFOLDER "
						+ "on CSFOLDER.DKEY = MEETING_AGENDA.DOCUMENT_ID "
						+ "where MEETING_AGENDA.DOCUMENT_ID = ? and MEETING_AGENDA.DKEY = ? "
						+ "and CSFOLDER.CREATED_BY = ?";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, Integer.parseInt(documentId));
			ps.setInt(2, Integer.parseInt(agendaId));
			ps.setString(3, userCode);
			rs = ps.executeQuery();
			if(rs.next()) {
				DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
				Date date = new Date();
				String endDate = dateFormat.format(date);
				SqlTool.execute("CTS", "update MEETING_AGENDA set END_DATE = '"+endDate+"' where DOCUMENT_ID = '"+documentId+"' and DKEY = '"+agendaId+"'");
			}else{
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
	public List<Agenda> getAllAgendaByDocumentId(int documentId){
		List<Agenda> agendaArray = new ArrayList<Agenda>();
		String query = "Select ma.*, mv.NAME_AR as VOTE_NAME_AR, mv.NAME_EN as VOTE_NAME_EN, "
				+ "mvo.NAME_AR as FINAL_VOTE_NAME_AR, mvo.NAME_EN as FINAL_VOTE_NAME_EN "
				+ "from MEETING_AGENDA ma "
				+ "inner join MEETING_VOTE mv "
				+ "on mv.DKEY = ma.VOTE_ID "
				+ "left join MEETING_VOTE_OPTION mvo "
				+ "on mvo.DKEY = ma.FINAL_VOTE_ID "
				+ "where ma.DOCUMENT_ID = ? order by ma.DKEY ASC";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, documentId);
			rs = ps.executeQuery();
			while(rs.next()) {
				Agenda agenda = new Agenda();
				agenda = resultSetToAgenda(rs);
				agendaArray.add(agenda);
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
		return agendaArray;
	}
	public Agenda getAgendaById(int documentId,int agendaId){
		Agenda agenda = null;
		String query = "Select ma.*, mv.NAME_AR as VOTE_NAME_AR, mv.NAME_EN as VOTE_NAME_EN "
				+ "from MEETING_AGENDA ma "
				+ "inner join MEETING_VOTE mv "
				+ "on mv.DKEY = ma.VOTE_ID "
				+ "where ma.DOCUMENT_ID = ? and ma.DKEY = ? "
				+ "order by ma.DKEY ASC";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, documentId);
			ps.setInt(2, agendaId);
			rs = ps.executeQuery();
			if(rs.next()) {
				agenda = new Agenda();
				agenda = resultSetToAgenda(rs);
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
		return agenda;
	}
	public void saveAgendaNote(int documentId,int agendaId,String note){
		String query = "update MEETING_AGENDA set NOTES = ? where DOCUMENT_ID = ? and DKEY = ?";
		PreparedStatement ps = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setString(1, note);
			ps.setInt(2, documentId);
			ps.setInt(3, agendaId);
			ps.executeQuery();
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			try {
				DBUtil.close(dbUtil);
				if (ps != null) {
					ps.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	public void selectFinalVote(int documentId,int agendaId,int voteId){
		String query = "update MEETING_AGENDA set FINAL_VOTE_ID = ? where DOCUMENT_ID = ? and DKEY = ?";
		PreparedStatement ps = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, voteId);
			ps.setInt(2, documentId);
			ps.setInt(3, agendaId);
			ps.executeQuery(); 
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			try {
				DBUtil.close(dbUtil);
				if (ps != null) {
					ps.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	public Agenda resultSetToAgenda(ResultSet rs){
		Agenda agenda = null;
		try {
			String language = CurrentESSession.getPreferedUserLanguage();
			agenda = new Agenda();
			agenda.setDkey(rs.getInt("DKEY"));
			agenda.setSubject(rs.getString("SUBJECT"));
			agenda.setVoteId(rs.getInt("VOTE_ID"));
			agenda.setDiscussionDuration(rs.getInt("DISCUSSION_DURATION"));
			agenda.setStartDate(rs.getString("START_DATE"));
			agenda.setEndDate(rs.getString("END_DATE"));
			agenda.setNotes(rs.getString("NOTES"));
			agenda.setPauseDate(rs.getString("PAUSE_DATE"));
			agenda.setPausedTime(rs.getString("PAUSED_TIME"));
			agenda.setIsPaused(rs.getInt("IS_PAUSED"));
			agenda.setVoteName(rs.getString("VOTE_NAME_"+language));
			if(rs.getString("FINAL_VOTE_ID") == null) {
				agenda.setFinalVoteId(0);
			}else {
				agenda.setFinalVoteId(rs.getInt("FINAL_VOTE_ID"));
			}
			if(rs.getString("FINAL_VOTE_NAME_"+language) == null) {
				agenda.setFinalVoteName("");
			}else {
				agenda.setFinalVoteName(rs.getString("FINAL_VOTE_NAME_"+language));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return agenda;
	}
}
