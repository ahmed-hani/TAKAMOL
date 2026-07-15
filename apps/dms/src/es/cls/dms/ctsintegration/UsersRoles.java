package es.cls.dms.ctsintegration;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.json.JSONArray;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.objects.CTSGroups;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.services.CTSCService;

public class UsersRoles {
	private String Code;
	private String ForGrouping;
	private String FullName;
	private String FullNameAr;
	private String GctId;
	private String Id;
	private String IsContact;
	private String IsCustomStructure;
	private String IsDefaultSender;
	private String ParentId;
	private String PrivacyLevel;
	private String StructureReceiver;
	private String StructureSender;
	private String Type;
	private String RoleName;
	private String RoleNameAr;
	private String Disabled;
	
	public static JSONArray getAllOrganizationsAndContacts(String allowUsers) throws Exception {
		CTSCService ctscService = null;
		DBUtil dbUtil = null;
		DBUtil dbUtilCts = null;
		DBUtil dbUtilCts2 = null;
		ResultSet rs = null;
		ResultSet rs2 = null;
		ResultSet rs3 = null;
		JSONArray jsonRet = null;
		boolean parentGroup = true;
		String sqlQuery = "";
		String parentRoleId = "";
		String roleId = "";
		String fullNameAr = "";
		String receivingDep = "";
		String dPortalSchema = "";
		try {
			dbUtil = new DBUtil();
			
			boolean isSqlServer = dbUtil.getJDBCDriverInfo().isSqlServer();
			if(isSqlServer)
				dPortalSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "")+".";
			else
				dPortalSchema = dbUtil.getDBShema();
			
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			dbUtilCts = new DBUtil(ctscService.getDBName());
			jsonRet = new JSONArray();
			
			String langStr = "";
			if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")){
				langStr = "_AR";
			}
			
			sqlQuery = "select subtbl.*,csr.dkey as role_id, csr.DESCRIPTION"+ langStr +" FULL_NAME, csrP.dkey PARENT_ROLE_ID  "
			+ " from ( SELECT RO.DKEY AS ROLEORGID,  RO.PARENT_ROLE ,RO.ROLE_NAME FROM CTS_ROLE_ORG RO where IS_DISABLE='false') subtbl "
			+ "  left join "+dPortalSchema+".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name "
			+ ", "+dPortalSchema+".CSROLE csr where csr.name = subtbl.ROLE_NAME ";
//			+ " and subtbl.ROLE_NAME in ('CTS_ROLE',251,40873,40885)";
				
			rs = dbUtilCts.execQuery(sqlQuery);
			String sqlUserRole = "";
			if(isSqlServer){
				sqlUserRole = "SELECT u.dkey USERKEY, u.USERCODE, " + 
						"  CONCAT(u.FIRSTNAME_AR,' ', u.LASTNAME_AR) FULL_NAME_AR, " + 
						"  CONCAT(u.FIRSTNAME,' ', u.LASTNAME) FULL_NAME_EN, " + 
						"  ur.PRIVACY, " + 
						"  ur.ROLEKEY, " + 
						" r.DESCRIPTION " + 
						"FROM "+dPortalSchema+".CSUSERROLES ur, "+dPortalSchema+".CSUSER u, " +dPortalSchema+".CSROLE r " + 
						"WHERE ur.USERKEY = u.dkey and u.usrstatus='VALID' and ur.ROLEKEY = r.DKEY "
						+ "and ur.rolekey in (select ROLE_ID from ("+sqlQuery+") tbl2) ";
			}
			else{
			sqlUserRole = "SELECT u.dkey USERKEY, u.USERCODE, " + 
				"  u.FIRSTNAME_AR||' '|| u.LASTNAME_AR FULL_NAME_AR, " + 
				"  u.FIRSTNAME||' '|| u.LASTNAME FULL_NAME_EN, " + 
				"  ur.PRIVACY, " + 
				"  ur.ROLEKEY, " + 
				" r.DESCRIPTION " + 
				"FROM "+dPortalSchema+".CSUSERROLES ur, "+dPortalSchema+".CSUSER u, " +dPortalSchema+".CSROLE r " + 
				"WHERE ur.USERKEY = u.dkey and u.usrstatus='VALID' and ur.ROLEKEY = r.DKEY "
				+ "and ur.rolekey in (select ROLE_ID from ("+sqlQuery+")) ";
			}
			dbUtilCts2 = new DBUtil(ctscService.getDBName());
			rs3 = dbUtilCts2.execQuery(sqlUserRole);
			
			while (rs.next()) {
				receivingDep = rs.getString("role_id");//ROLE_NAME
				if (rs.getString("role_id").equalsIgnoreCase("-1")) {
					if (parentGroup) {
						jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(new CTSGroups(), "parentgroup")));
					}
					parentGroup = false;
					String groupId = rs.getString("REC_DEPART_ID");
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(new CTSGroups(groupId), "group")));
				} else {
					parentRoleId = rs.getString("PARENT_ROLE_ID");
					roleId = rs.getString("role_id");
					fullNameAr = rs.getString("FULL_NAME");
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(roleId, receivingDep, fullNameAr , parentRoleId, "false")));
				}
			}
			while (rs3.next()) {
				if(rs3.getString("USERCODE")!="admin" && rs3.getString("USERCODE")!="guest") {
					jsonRet.put(CTSUtilities.getJsonObjectData(new UsersRoles(rs3)));
				}
			}
			
//			String sqlQuery2 = "select subtbl.*, csr.DESCRIPTION FULL_NAME, csrP.dkey PARENT_ROLE_ID,csr.dkey ROLEKEY   from ("
//					+ "SELECT * from CTS_ROLE_ORG WHERE ROLE_NAME NOT IN (select ROLE_NAME from ("+sqlQuery+"))"+
//					" ) subtbl left join "+dbUtil.getDBShema()+".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+dbUtil.getDBShema()+".CSROLE csr  " + 
//					"where csr.name = subtbl.ROLE_NAME and subtbl.ROLE_NAME <> 'CTS_ROLE'";
//			rs2 = dbUtilCts.execQuery(sqlQuery2);
//			while (rs2.next()) {
//				parentRoleId = rs2.getString("PARENT_ROLE_ID");
//				roleId = rs2.getString("ROLEKEY");
//				fullNameAr = rs2.getString("FULL_NAME");
//				receivingDep = rs2.getString("ROLE_NAME");
//				jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(roleId, receivingDep, fullNameAr , parentRoleId, "true")));
//			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(dbUtil);
			DBUtil.close(dbUtilCts);
			DBUtil.close(dbUtilCts2);
			DBUtil.closeRS(rs);
			DBUtil.closeRS(rs2);
			DBUtil.closeRS(rs3);
		}
		return jsonRet;
	}
	public UsersRoles(ResultSet rs/*, String parentId*/) throws SQLException {
		String parentId = rs.getString("ROLEKEY");
		String id = rs.getString("USERKEY");
		if (!parentId.isEmpty()) {
			id = parentId + "_" + id;
		}
		this.Code = rs.getString("USERCODE");
		this.ForGrouping = "false";
		this.FullName = rs.getString("FULL_NAME_EN") + " - " + rs.getString("DESCRIPTION");
		this.FullNameAr = rs.getString("FULL_NAME_AR") + " - " + rs.getString("DESCRIPTION");
		this.GctId = rs.getString("USERKEY");
		this.Id = id;
		this.IsContact = "true";
		this.IsCustomStructure = "false";
		this.IsDefaultSender = null;
		this.ParentId = parentId;
		this.PrivacyLevel = rs.getString("PRIVACY");
		this.StructureReceiver = "";//rs.getString("STRUC_RECEIVER");
		this.StructureSender = "";//rs.getString("STRUC_SENDER");
		this.Type = "User";
	}
}
