package es.cls.mmsc.objects.model;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.preference.CurrentCTSPreferences;

public class MMSGroup {
	
	public MMSGroup() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Boolean addGroup(String groupName, String groupNameAr){
		SqlTool.execute("CTS", "insert into MMS_GROUP (GROUP_NAME, GROUP_NAME_EN, GROUP_NAME_AR, GROUP_NAME_FR, USER_CODE) "
					+ "values ('"+groupName+"','"+groupName+"','"+groupNameAr+"','"+groupName+"','"+CurrentESSession.getUserCode()+"')");
		return true;
	}	
	
	public Boolean editGroup(String groupId, String groupName, String groupNameAr){
		SqlTool.execute("CTS", "update MMS_GROUP set GROUP_NAME = '"+groupName+"', GROUP_NAME_EN = '"+groupName+"', "
				+ "GROUP_NAME_AR = '"+groupNameAr+"', GROUP_NAME_FR = '"+groupName+"' "
				+ "WHERE USER_CODE = '"+CurrentESSession.getUserCode()+"' and DKEY = '"+groupId+"'");
		return true;
	}
	
	public Boolean deleteGroup(String groupId) throws Exception{
		String sql = "select user_code from MMS_GROUP where DKEY = '"+groupId+"'";
		if(SqlTool.selectOneString("CTS", sql).equals(CurrentESSession.getUserCode())) {
			SqlTool.execute("CTS", "delete from MMS_GROUP where DKEY = '"+groupId+"'");
			new MMSGroupDetails().deleteGroupDetails(groupId);
			return true;
		}else {
			return false;
		}
	}
	
	public JSONArray getGroupList() {
		DBUtil db = null;
		org.json.JSONArray jArray = null;
		ResultSet res = null;
		try {
			db = new DBUtil("CTS");
			jArray = new org.json.JSONArray();
			org.json.JSONObject jObj = new org.json.JSONObject();
			String strUserCode = CurrentESSession.getUserCode();
			String sql = "SELECT * FROM MMS_GROUP where USER_CODE = '"+CurrentESSession.getUserCode()+"' ORDER BY DKEY";
			res = db.execQuery(sql);
			String language = (String) CurrentESSession.getAttribute("language");
			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("id", res.getString("DKEY"));
				jObj.put("name", res.getString("GROUP_NAME"));
				jObj.put("name_ar", res.getString("GROUP_NAME_AR"));
				jObj.put("name_en", res.getString("GROUP_NAME_EN"));
				jObj.put("text", res.getString("GROUP_NAME_" + language));
				jArray.put(jObj);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(res);
		}
		return jArray;
	}
}
