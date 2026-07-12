package ects.cls.dao.home;

import java.sql.ResultSet;

import org.json.JSONArray;

import com.aspose.email.system.collections.Hashtable;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.services.CTSCService;

public class HomeDAO 
{
	public static JSONArray getAllRolesByUserId(String token,String filter) throws Exception {
		JSONArray jsonRet = new JSONArray();
		DBUtil db = null;
		ResultSet rs = null;
		CTSCService ctscService = null;
		try {
			db = new DBUtil("dPortal");
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			//schema = "CTS";
			String strSQL = "SELECT "+schema+".CTS_ROLE_ORG"
					+ ".*, roleT.DESCRIPTION as DESCRIPTION_EN, roleT.DESCRIPTION_AR, roleT.CODE "
					+ " FROM CSROLE roleT, CSUSERROLES usrrole, "+schema+".CTS_ROLE_ORG"
					+ " WHERE usrrole.USERKEY='" + token + "' " + "AND roleT.DKEY = usrrole.ROLEKEY "
					+ "AND usrrole.PERM='yes' " + "AND "+schema+".CTS_ROLE_ORG"
					+ ".ROLE_NAME = roleT.NAME";
			if(filter.length() > 0)
			{
				strSQL += " and (roleT.DESCRIPTION_AR like N'%"+filter+"%' or roleT.NAME like '"+filter+"' ) " ;
			}
			rs = db.execQuery(strSQL);
			//System.out.println("HomeDAO - getAllRolesByUserId - strSQL : "+strSQL);
			while (rs.next()) {
				Hashtable roles = new Hashtable();
				roles.put("RoleKey", rs.getString("ROLE_NAME"));
				roles.put("RoleCode", rs.getString("CODE"));
				roles.put("RoleNameAR", rs.getString("DESCRIPTION_AR"));
				roles.put("RoleNameEN", rs.getString("DESCRIPTION_En"));
				jsonRet.put(roles);
			}
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
		//System.out.println("HomeDAO - getAllRolesByUserId - jsonRet : "+jsonRet);
		return jsonRet;
	}

}
