package es.cls.mmsc.objects.model;

import java.sql.ResultSet;

import org.json.JSONArray;

import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;

public class MMSVoteOptions {

	public MMSVoteOptions() {
		super();
		// TODO Auto-generated constructor stub
	}
		
	public JSONArray getVoteOptionList(String documentId) {
		JSONArray jArr = new JSONArray();
		DBUtil db = null;
		ResultSet res = null;
		try {
			db = new DBUtil("CTS");
			org.json.JSONObject jObj = new org.json.JSONObject();
			String strUserCode = CurrentESSession.getUserCode();
			String sql = "SELECT distinct mvo.*, mv.DKEY as VOTE_ID from meeting_vote_option mvo "
					+ "inner join meeting_vote mv "
					+ "on mvo.meeting_vote_id = mv.dkey "
					+ "inner join meeting_agenda ma "
					+ "on mv.dkey = ma.vote_id "
					+ "where ma.document_id = '"+documentId+"' and mvo.ACTIVE = 'true' "
					+ "order by mvo.meeting_vote_id, mvo.rank";
			res = db.execQuery(sql);
			String language = (String) CurrentESSession.getAttribute("language");
			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("id", res.getString("DKEY"));
				jObj.put("text", res.getString("NAME_" + language));
				jObj.put("voteId", res.getString("VOTE_ID"));
				jArr.put(jObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(res);
		}
		return jArr;
	}
}
