package ects.cls.followup;

import java.sql.ResultSet;

import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.RoleAPI.candidateRole;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.services.CTSCService;

public class FollowUpRules extends ACTSDBObject{
	
	private static final String dPortalDBName = "dPortal";
	private static final String ctsDBName = "CTS";
	
	public static final class Table{
		public static final String TableName = "CTS_FOLLOWUP_RULES";
	    public static final String DKEY = "DKEY";
	    public static final String IN_FROM_DEPT_ID = "IN_FROM_DEPT_ID";
	    public static final String IN_TO_DEPT_ID = "IN_TO_DEPT_ID";
	    public static final String IN_PRIVACY = "IN_PRIVACY";
	    public static final String IN_PRIORITY = "IN_PRIORITY";
	    public static final String OUT_DEPT_ID = "OUT_DEPT_ID";
	    public static final String OUT_USER_ID = "OUT_USER_ID";
	    public static final String TRANSFER_TYPE = "TRANSFER_TYPE";
	    public static final String INCOMING_EXT_ORG = "INCOMING_EXT_ORG";
	}
	
	public FollowUpRules() throws Exception{
	    super("CTS_FOLLOWUP_RULES");
	}
	
	public FollowUpRules(String dkey) throws Exception{
	    super("CTS_FOLLOWUP_RULES", dkey);
	}
	
	public JSONArray getOutputByFollowUpRules(String fromDeptId, String toDeptId, String privacy, String priority, int parentTransferId, String correspondenceType, String extOrg) {
		JSONArray jArr = new JSONArray();
		String sqlQuery = "";
		DBUtil db = null;
		ResultSet rs = null;
		switch(correspondenceType.toLowerCase()) {
		  case "incoming":
			  sqlQuery = "SELECT * FROM " + FollowUpRules.Table.TableName + " "
				  		+ "WHERE " + FollowUpRules.Table.IN_PRIVACY + " = '" + privacy + "' "
				  		+ "AND " + FollowUpRules.Table.IN_PRIORITY + " = '" + priority + "' "
				  		+ "AND " + FollowUpRules.Table.IN_FROM_DEPT_ID + " = '" + fromDeptId + "' "
				  		+ "AND " + FollowUpRules.Table.IN_FROM_DEPT_ID + " IS NOT NULL "
				  		+ "AND " + FollowUpRules.Table.IN_TO_DEPT_ID + " IS NULL "
				  		+ "AND " + FollowUpRules.Table.INCOMING_EXT_ORG + " = '" + extOrg + "' "
				  		+ "AND " + FollowUpRules.Table.TRANSFER_TYPE + " = 'Incoming' "
				  		+ "UNION ALL "
				  		+ "SELECT * FROM " + FollowUpRules.Table.TableName + " "
				  		+ "WHERE " + FollowUpRules.Table.IN_PRIVACY + " = '" + privacy + "' "
				  		+ "AND " + FollowUpRules.Table.IN_PRIORITY + " = '" + priority + "' "
				  		+ "AND " + FollowUpRules.Table.IN_TO_DEPT_ID + " = '" + toDeptId + "' "
				  		+ "AND " + FollowUpRules.Table.IN_TO_DEPT_ID + " IS NOT NULL "
				  		+ "AND " + FollowUpRules.Table.IN_FROM_DEPT_ID + " IS NULL "
				  		+ "AND " + FollowUpRules.Table.INCOMING_EXT_ORG + " = '" + extOrg + "' "
				  		+ "AND " + FollowUpRules.Table.TRANSFER_TYPE + " = 'Incoming' "
				  		+ "UNION ALL "
				  		+ "SELECT * FROM " + FollowUpRules.Table.TableName + " "
				  		+ "WHERE " + FollowUpRules.Table.IN_PRIVACY + " = '" + privacy + "' "
				  		+ "AND " + FollowUpRules.Table.IN_PRIORITY + " = '" + priority + "' "
				  		+ "AND " + FollowUpRules.Table.IN_FROM_DEPT_ID + " = '" + fromDeptId + "' "
				  		+ "AND " + FollowUpRules.Table.IN_FROM_DEPT_ID + " IS NOT NULL "
				  		+ "AND " + FollowUpRules.Table.IN_TO_DEPT_ID + " = '" + toDeptId + "' "
				  		+ "AND " + FollowUpRules.Table.IN_TO_DEPT_ID + " IS NOT NULL "
				  		+ "AND " + FollowUpRules.Table.INCOMING_EXT_ORG + " = '" + extOrg + "' "
				  		+ "AND " + FollowUpRules.Table.TRANSFER_TYPE + " = 'Incoming' ";
		    break;
		  default:
			  sqlQuery = "SELECT * FROM " + FollowUpRules.Table.TableName + " "
			  		+ "WHERE " + FollowUpRules.Table.IN_PRIVACY + " = '" + privacy + "' "
			  		+ "AND " + FollowUpRules.Table.IN_PRIORITY + " = '" + priority + "' "
			  		+ "AND " + FollowUpRules.Table.IN_FROM_DEPT_ID + " = '" + fromDeptId + "' "
			  		+ "AND " + FollowUpRules.Table.IN_FROM_DEPT_ID + " IS NOT NULL "
			  		+ "AND " + FollowUpRules.Table.IN_TO_DEPT_ID + " IS NULL "
			  		+ "AND " + FollowUpRules.Table.TRANSFER_TYPE + " = 'Internal' "
			  		+ "UNION ALL "
			  		+ "SELECT * FROM " + FollowUpRules.Table.TableName + " "
			  		+ "WHERE " + FollowUpRules.Table.IN_PRIVACY + " = '" + privacy + "' "
			  		+ "AND " + FollowUpRules.Table.IN_PRIORITY + " = '" + priority + "' "
			  		+ "AND " + FollowUpRules.Table.IN_TO_DEPT_ID + " = '" + toDeptId + "' "
			  		+ "AND " + FollowUpRules.Table.IN_TO_DEPT_ID + " IS NOT NULL "
			  		+ "AND " + FollowUpRules.Table.IN_FROM_DEPT_ID + " IS NULL "
			  		+ "AND " + FollowUpRules.Table.TRANSFER_TYPE + " = 'Internal' "
			  		+ "UNION ALL "
			  		+ "SELECT * FROM " + FollowUpRules.Table.TableName + " "
			  		+ "WHERE " + FollowUpRules.Table.IN_PRIVACY + " = '" + privacy + "' "
			  		+ "AND " + FollowUpRules.Table.IN_PRIORITY + " = '" + priority + "' "
			  		+ "AND " + FollowUpRules.Table.IN_FROM_DEPT_ID + " = '" + fromDeptId + "' "
			  		+ "AND " + FollowUpRules.Table.IN_FROM_DEPT_ID + " IS NOT NULL "
			  		+ "AND " + FollowUpRules.Table.IN_TO_DEPT_ID + " = '" + toDeptId + "' "
			  		+ "AND " + FollowUpRules.Table.IN_TO_DEPT_ID + " IS NOT NULL "
			  		+ "AND " + FollowUpRules.Table.TRANSFER_TYPE + " = 'Internal' ";
		}
		try {
			db = new DBUtil("CTS");
			rs = db.execQuery(sqlQuery);
			jArr = new JSONArray();
			while(rs.next()) {
				JSONObject output = new JSONObject();
				output.put("DeptId", rs.getString(FollowUpRules.Table.OUT_DEPT_ID));
				output.put("UserId", rs.getString(FollowUpRules.Table.OUT_USER_ID));
				jArr.put(output);
			}
		}catch (Exception e) {
			e.printStackTrace();
		}finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return jArr;
	}
	
	public void SaveFollowUpRules(String transferFromDept, String transferToDept, String destinationDept, String priority, String privacy, String type, String externalOrg) {
		try {
			setAttribute(FollowUpRules.Table.IN_FROM_DEPT_ID, Integer.valueOf(transferFromDept));
			setAttribute(FollowUpRules.Table.IN_TO_DEPT_ID, Integer.valueOf(transferToDept));
			setAttribute(FollowUpRules.Table.IN_PRIVACY, privacy);
			setAttribute(FollowUpRules.Table.IN_PRIORITY, priority);
			setAttribute(FollowUpRules.Table.OUT_DEPT_ID, Integer.valueOf(destinationDept));
			setAttribute(FollowUpRules.Table.TRANSFER_TYPE, type);
			setAttribute(FollowUpRules.Table.INCOMING_EXT_ORG, externalOrg);
			save();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	public JSONArray GetFollowUpRules() {
		JSONArray rulesList = new JSONArray();
		String sqlQuery = "";
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		DBUtil db = null;
		ResultSet rs = null;
		sqlQuery = "SELECT fur.*, priority.PRIORITY_NAME_AR, priority.PRIORITY_NAME_EN, privacy.PRIVACY_NAME_AR, privacy.PRIVACY_NAME_EN, "
				+ "eo.DKEY, eo.ORG_NAME, eo.ORG_NAME_AR, rFrom.NAME FROM_NAME, rFrom.DESCRIPTION FROM_NAME_EN, "
				+ "rFrom.DESCRIPTION_AR FROM_NAME_AR, rTO.NAME TO_NAME, rTO.DESCRIPTION TO_NAME_EN, rTo.DESCRIPTION_AR TO_NAME_AR, "
				+ "rOut.NAME OUT_NAME, rOut.DESCRIPTION OUT_NAME_EN, rOut.DESCRIPTION_AR OUT_NAME_AR "
				+ "FROM " + FollowUpRules.Table.TableName + " fur "
				+ "INNER JOIN "+schema+".CSROLE rFrom "
				+ "ON rFrom.DKEY = fur."+FollowUpRules.Table.IN_FROM_DEPT_ID + " "
				+ "INNER JOIN "+schema+".CSROLE rTo "
				+ "ON rTo.DKEY = fur."+FollowUpRules.Table.IN_TO_DEPT_ID + " "
				+ "INNER JOIN "+schema+".CSROLE rOut "
				+ "ON rOut.DKEY = fur."+FollowUpRules.Table.OUT_DEPT_ID + " "
				+ "INNER JOIN CTS_PRIVACY privacy "
				+ "ON privacy.DKEY = fur." + FollowUpRules.Table.IN_PRIVACY + " "
				+ "INNER JOIN CTS_TRANSFER_PRIORITY priority "
				+ "ON priority.DKEY = fur." + FollowUpRules.Table.IN_PRIORITY + " "
				+ "LEFT JOIN cts_ext_organization eo "
				+ "ON eo.DKEY = fur."+FollowUpRules.Table.INCOMING_EXT_ORG;
		if(!CurrentESSession.getUserCode().equalsIgnoreCase("admin")) {
			sqlQuery += " where rFrom.branch_id = '" + CurrentESSession.getAttributeString("branch_id", "0") + "'";
		}
		try {
			db = new DBUtil("CTS");
			rs = db.execQuery(sqlQuery);
			while(rs.next()) {
				candidateRole role = null;
				JSONObject output = new JSONObject();
				
				output.put("TransferFromDepartmentName", rs.getString("FROM_NAME"));
				if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {
					output.put("TransferFromDepartmentDescription", rs.getString("FROM_NAME_AR"));
				}else {
					output.put("TransferFromDepartmentDescription", rs.getString("FROM_NAME_EN"));
				}
				
				output.put("TransferToDepartmentName", rs.getString("TO_NAME"));
				if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {
					output.put("TransferToDepartmentDescription", rs.getString("TO_NAME_AR"));
				}else {
					output.put("TransferToDepartmentDescription", rs.getString("TO_NAME_EN"));
				}
				
				output.put("DestinationDepartmentName", rs.getString("OUT_NAME"));
				if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {
					output.put("DestinationDepartmentDescription", rs.getString("OUT_NAME_AR"));
				}else {
					output.put("DestinationDepartmentDescription", rs.getString("OUT_NAME_EN"));
				}
				
				output.put("Privacy", rs.getString(FollowUpRules.Table.IN_PRIVACY));
				if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {
					output.put("PrivacyName", rs.getString("PRIVACY_NAME_AR"));
				}else {
					output.put("PrivacyName", rs.getString("PRIVACY_NAME_EN"));
				}
				output.put("Priority", rs.getString(FollowUpRules.Table.IN_PRIORITY));
				if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {
					output.put("PriorityName", rs.getString("PRIORITY_NAME_AR"));
				}else {
					output.put("PriorityName", rs.getString("PRIORITY_NAME_EN"));
				}
				output.put("Type", rs.getString(FollowUpRules.Table.TRANSFER_TYPE));
				if(rs.getString(FollowUpRules.Table.TRANSFER_TYPE).equalsIgnoreCase("incoming")) {
					if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {
						output.put("ExternalOrganizationName", rs.getString("ORG_NAME_AR"));
					}else {
						output.put("ExternalOrganizationName", rs.getString("ORG_NAME"));
					}
					output.put("ExternalOrganizationId", rs.getString(FollowUpRules.Table.INCOMING_EXT_ORG));
				}
				output.put("Id", rs.getString(FollowUpRules.Table.DKEY));
				
				rulesList.put(output);
			}
		}catch (Exception e) {
			e.printStackTrace();
		}finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return rulesList;
	}
	
	public JSONObject GetFollowUpRuleById(String ids) {
		JSONObject output = new JSONObject();
		String sqlQuery = "";
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		DBUtil db = null;
		ResultSet rs = null;
		 int id=0;
         if(ids!=null && !ids.isEmpty()){
        	 id=Integer.parseInt(ids);
           }
		sqlQuery = "SELECT fur.*, priority.PRIORITY_NAME_AR, priority.PRIORITY_NAME_EN, privacy.PRIVACY_NAME_AR, privacy.PRIVACY_NAME_EN, "
				+ "eo.DKEY, eo.ORG_NAME, eo.ORG_NAME_AR, rFrom.NAME FROM_NAME, rFrom.DESCRIPTION FROM_NAME_EN, "
				+ "rFrom.DESCRIPTION_AR FROM_NAME_AR, rTO.NAME TO_NAME, rTO.DESCRIPTION TO_NAME_EN, rTo.DESCRIPTION_AR TO_NAME_AR, "
				+ "rOut.NAME OUT_NAME, rOut.DESCRIPTION OUT_NAME_EN, rOut.DESCRIPTION_AR OUT_NAME_AR "
				+ "FROM " + FollowUpRules.Table.TableName + " fur "
				+ "INNER JOIN "+schema+".CSROLE rFrom "
				+ "ON rFrom.DKEY = fur."+FollowUpRules.Table.IN_FROM_DEPT_ID + " "
				+ "INNER JOIN "+schema+".CSROLE rTo "
				+ "ON rTo.DKEY = fur."+FollowUpRules.Table.IN_TO_DEPT_ID + " "
				+ "INNER JOIN "+schema+".CSROLE rOut "
				+ "ON rOut.DKEY = fur."+FollowUpRules.Table.OUT_DEPT_ID + " "
				+ "INNER JOIN CTS_PRIVACY privacy "
				+ "ON privacy.DKEY = fur." + FollowUpRules.Table.IN_PRIVACY + " "
				+ "INNER JOIN CTS_TRANSFER_PRIORITY priority "
				+ "ON priority.DKEY = fur." + FollowUpRules.Table.IN_PRIORITY + " "
				+ "LEFT JOIN cts_ext_organization eo "
				+ "ON eo.DKEY = fur."+FollowUpRules.Table.INCOMING_EXT_ORG;
		if(!CurrentESSession.getUserCode().equalsIgnoreCase("admin")) {
			sqlQuery += " where rFrom.branch_id = '" + CurrentESSession.getAttributeString("branch_id", "0") + "' and fur.DKEY = '"+id+"'";
		} else {
			sqlQuery += " where fur.DKEY = '"+id+"'";
		}
		try {
			db = new DBUtil("CTS");
			rs = db.execQuery(sqlQuery);
			while(rs.next()) {
				candidateRole role = null;
				
				output.put("TransferFromDepartmentName", rs.getString("FROM_NAME"));
				if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {
					output.put("TransferFromDepartmentDescription", rs.getString("FROM_NAME_AR"));
				}else {
					output.put("TransferFromDepartmentDescription", rs.getString("FROM_NAME_EN"));
				}
				
				output.put("TransferToDepartmentName", rs.getString("TO_NAME"));
				if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {
					output.put("TransferToDepartmentDescription", rs.getString("TO_NAME_AR"));
				}else {
					output.put("TransferToDepartmentDescription", rs.getString("TO_NAME_EN"));
				}
				
				output.put("DestinationDepartmentName", rs.getString("OUT_NAME"));
				if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {
					output.put("DestinationDepartmentDescription", rs.getString("OUT_NAME_AR"));
				}else {
					output.put("DestinationDepartmentDescription", rs.getString("OUT_NAME_EN"));
				}
				
				output.put("Privacy", rs.getString(FollowUpRules.Table.IN_PRIVACY));
				if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {
					output.put("PrivacyName", rs.getString("PRIVACY_NAME_AR"));
				}else {
					output.put("PrivacyName", rs.getString("PRIVACY_NAME_EN"));
				}
				output.put("Priority", rs.getString(FollowUpRules.Table.IN_PRIORITY));
				if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {
					output.put("PriorityName", rs.getString("PRIORITY_NAME_AR"));
				}else {
					output.put("PriorityName", rs.getString("PRIORITY_NAME_EN"));
				}
				output.put("Type", rs.getString(FollowUpRules.Table.TRANSFER_TYPE));
				if(rs.getString(FollowUpRules.Table.TRANSFER_TYPE).equalsIgnoreCase("incoming")) {
					if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {
						output.put("ExternalOrganizationName", rs.getString("ORG_NAME_AR"));
					}else {
						output.put("ExternalOrganizationName", rs.getString("ORG_NAME"));
					}
					output.put("ExternalOrganizationId", rs.getString(FollowUpRules.Table.INCOMING_EXT_ORG));
				}
				output.put("Id", rs.getString(FollowUpRules.Table.DKEY));
				
			}
		}catch (Exception e) {
			e.printStackTrace();
		}finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return output;
	}
	
	public void deleteFollowUpRules(String rulesIds)throws Exception{
		 int rulesId=0;
         if(rulesIds!=null && !rulesIds.isEmpty()){
        	 rulesId=Integer.parseInt(rulesIds);
           }
		String sql = "delete from cts_followup_rules fur "
				+ "where DKEY = '"+rulesId+"' ";
		if(!CurrentESSession.getUserCode().equalsIgnoreCase("admin")) {
			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			sql += " and fur.in_from_dept_id in (select dkey "
												+ "from "+portalSchema+".csrole "
												+ "where branch_id = '" + CurrentESSession.getAttributeString("branch_id", "0") + "' "
													+ "and dkey = fur.in_from_dept_id)";
		}
        SqlTool.execute(ctsDBName, sql);
	}
}
