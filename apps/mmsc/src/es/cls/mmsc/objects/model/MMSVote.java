package es.cls.mmsc.objects.model;

import java.sql.ResultSet;

import org.json.JSONArray;

import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;

public class MMSVote {

	public MMSVote() {
		super();
		// TODO Auto-generated constructor stub
	}
		
	public JSONArray getVoteList(String onlyActive) {
		JSONArray jArr = new JSONArray();
		DBUtil db = null;
		ResultSet res = null;
		try {
			db = new DBUtil("CTS");
			org.json.JSONObject jObj = new org.json.JSONObject();
			String sql = "SELECT * FROM MEETING_VOTE";
			if(onlyActive.equalsIgnoreCase("true")) {
				sql +=  " where ACTIVE = 'true'";
			}
			res = db.execQuery(sql);
			String language = (String) CurrentESSession.getAttribute("language");
			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("id", res.getString("DKEY"));
				jObj.put("text", res.getString("NAME_" + language));
				jObj.put("active", res.getString("ACTIVE"));
				jObj.put("default", res.getString("IS_DEFAULT"));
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
