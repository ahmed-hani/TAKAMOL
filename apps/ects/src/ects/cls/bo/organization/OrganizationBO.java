package ects.cls.bo.organization;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import ects.cls.util.TreeViewModel;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.SqlTool;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.organization.OrganizationSendingRules;
import es.cls.ctsc.organization.UserSearch;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.services.CTSCService;

public class OrganizationBO {

	public final static String SUPER_ADMIN = "SUPER_ADMIN";
	public final static String AMANA_ADMIN = "AMANA_ADMIN";
	public final static String BALADIA_ADMIN = "BALADIA_ADMIN";
	public final static String MANAGER = "MANAGER";
	public final static String PERMISSION_MANAGER = "PERMISSION_MANAGER";
	public final static String ADD_USER_ONLY_PERM = "ADD_USER_ONLY_PERM";

	public static JSONObject getRoleAndEmpCounts(String branchId, String subBranchId) throws Exception {

		JSONObject obj = new JSONObject();
		
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();

		StringBuilder query = new StringBuilder();
		query.append(" SELECT SUM(ROLE_COUNT) AS ROLE_COUNT , SUM(EMP_COUNT) AS EMP_COUNT FROM ( ");
		// query.append(" SELECT COUNT(DKEY) AS ROLE_COUNT , 0 AS EMP_COUNT FROM "+schemaportal+".CSROLE WHERE BRANCH_ID = " + branchId);
		query.append(" SELECT COUNT(DKEY) AS ROLE_COUNT , 0 AS EMP_COUNT FROM "+ctsSchema+".CTS_ROLE_ORG ");
		
		if (subBranchId != null && !subBranchId.isEmpty() && "0".equalsIgnoreCase(subBranchId))
			query.append(" AND SUB_BRANCH_ID = " + subBranchId);

		query.append(" UNION ");

		query.append(" SELECT 0 AS ROLE_COUNT , COUNT(DISTINCT USERKEY) AS EMP_COUNT FROM "+schemaportal+".CSUSERROLES ");
		query.append(" WHERE (ACTIVE = 'true' OR ACTIVE = '1') AND ROLEKEY IN (SELECT DKEY FROM "+schemaportal+".CSROLE WHERE BRANCH_ID = " + branchId);

		if (subBranchId != null && !subBranchId.isEmpty() && "0".equalsIgnoreCase(subBranchId))
			query.append(" AND SUB_BRANCH_ID = " + subBranchId);

		query.append(" )) ");
		
		if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
			query.append(" RESULT ");
		}

		DBUtil db = null;
		ResultSet rs = null;

		try {
			db = new DBUtil("CTS");
			rs = db.execQuery(query.toString());

			while (rs.next()) {

				obj.put("roleCount", rs.getInt("ROLE_COUNT"));
				obj.put("empCount", rs.getInt("EMP_COUNT"));
			}

		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}

		return obj;
	}

	public static List<TreeViewModel> getOrganizationNodesTreeById(String id) throws Exception {

		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;

		List<TreeViewModel> list = new ArrayList<TreeViewModel>();
		TreeViewModel node = null;
		PreparedStatement pst = null;

		try {
			int cp = 0;
			StringBuilder query = new StringBuilder();
			query.append(" SELECT  RO.DKEY , RO.CODE, RO.ROLE_ID, RO.ROLE_NAME , RO.ROLE_ID , RO.PARENT_ROLE , RO.PARENT_ROLE_ID , RO.ROLENAME_AR, RO.ROLENAME_EN  ");
			if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				query.append(" , ISNULL(RO3.NODES , 0) NODES ");
			}else {
				query.append(" , NVL(RO3.NODES , 0) NODES ");
			}
			query.append(" FROM CTS_ROLE_ORG_LAN RO  LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 ");
			query.append(" ON(RO3.ROLE_NAME = RO.ROLE_NAME) WHERE ");
			
			if (id.equals("#") || id.isEmpty())
			{
				query.append(" RO.PARENT_ROLE IS NULL ");
			}
			else
			{
				cp++;
				query.append(" RO.PARENT_ROLE = ? ");
			}
			query.append(" ORDER BY RO.ROLE_ID ");
			
			pst = db.getConnection().prepareStatement(query.toString());
			if(cp == 1 )
			{
				pst.setString(1, id);
			}
			res = pst.executeQuery();

			while (res.next()) {
				node = new TreeViewModel();
				node.setLazyLoad(res.getLong("NODES") == 0 ? false : true);
				node.setName(res.getString("ROLE_NAME"));
				node.setParent(res.getString("PARENT_ROLE") == null ? "#" : res.getString("PARENT_ROLE"));
				if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")){
					node.setText(res.getString("ROLENAME_AR") + "-" + res.getString("CODE"));
				}
				else{
					node.setText(res.getString("ROLENAME_EN") + "-" + res.getString("CODE"));
				}
				node.setSelectable(true);
				node.setId(res.getString("ROLE_ID"));
				node.setDkey(res.getString("DKEY"));

				list.add(node);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closePrepareStatement(pst);
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return list;
	}
	public static List<TreeViewModel> getSendingRolesdd(String branchId, String subBranchId, String deptId)
			throws Exception {

		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;

		List<TreeViewModel> list = new ArrayList<TreeViewModel>();
		TreeViewModel node = null;

		try {
			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
			StringBuilder query = new StringBuilder();
			query.append(" SELECT ROLE_NAME , PARENT_ROLE , ROLENAME_AR,ROLENAME_EN,CODE, ROLE_ID, TYPE_AR, TYPE_EN,  NVL(RULESTAB.STATUS ,0) CHECKED , 'ORGANIZATION'TYPE ");
			query.append(" FROM "+ctsSchema+".CTS_ROLE_ORG_LAN OL LEFT JOIN (SELECT 1 STATUS  , sr.REC_DEPART_NAME REC_DEPART_NAME FROM "+ctsSchema+".CTS_SEND_RULES sr ");
			query.append(" where sr.SEND_DEPART_ID = " + deptId);
			query.append(" and rec_org_name = 'Ever Team') RULESTAB ON( OL.Role_Name = RULESTAB.REC_DEPART_NAME) ");
			query.append(" ORDER BY to_number(RANK) ");
			res = db.execQuery(query.toString());

			while (res.next()) {
				node = new TreeViewModel();
				node.setName(res.getString("ROLE_NAME"));
				node.setParent(res.getString("PARENT_ROLE"));
				if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {
					String type = res.getString("TYPE_AR") == null ? "" : " - " + res.getString("TYPE_AR");
					node.setText(res.getString("ROLENAME_AR") + "-" + res.getString("CODE") + type);
				}else {
					String type = res.getString("TYPE_EN") == null ? "" : " - " + res.getString("TYPE_EN");
					node.setText(res.getString("ROLENAME_EN") + "-" + res.getString("CODE") + type);
				}
				node.setId(res.getString("ROLE_NAME"));
				node.setDkey(res.getString("ROLE_ID"));
				node.setChecked(res.getString("CHECKED"));
				node.setSelectable(true);

				String type = res.getString("TYPE");
				if ("ORGANIZATION".equals(type)) {
					node.setType("organization");
				} else {
					node.setType("group");
				}

				list.add(node);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return list;
	}

	public static List<TreeViewModel> getReceivingRolesdd(String branchId, String subBranchId, String deptId)
			throws Exception {
		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;
		List<TreeViewModel> list = new ArrayList<TreeViewModel>();
		TreeViewModel node = null;
		try {
			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
			StringBuilder query = new StringBuilder();
			query.append(" SELECT ROLE_NAME , PARENT_ROLE , ROLENAME_AR,ROLENAME_EN,CODE, ROLE_ID ,  NVL(RULESTAB.STATUS ,0) CHECKED , 'ORGANIZATION'TYPE ");
			query.append(" FROM "+ctsSchema+".CTS_ROLE_ORG_LAN OL LEFT JOIN (SELECT 1 STATUS  , sr.SEND_DEPART_NAME SEND_DEPART_NAME FROM "+ctsSchema+".CTS_SEND_RULES sr ");
			query.append(" where sr.REC_DEPART_ID = " + deptId);
			query.append(" and send_org_name = 'Ever Team') RULESTAB ON( OL.Role_Name = RULESTAB.SEND_DEPART_NAME) ");
			query.append(" ORDER BY  to_number(RANK) ");
			res = db.execQuery(query.toString());
			while (res.next()) {
				node = new TreeViewModel();
				node.setName(res.getString("ROLE_NAME"));
				node.setParent(res.getString("PARENT_ROLE"));
				if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {
					node.setText(res.getString("ROLENAME_AR") + "-" + res.getString("CODE"));
				}else {
					node.setText(res.getString("ROLENAME_EN") + "-" + res.getString("CODE"));
				}
				node.setId(res.getString("ROLE_NAME"));
				node.setDkey(res.getString("ROLE_ID"));
				node.setChecked(res.getString("CHECKED"));
				node.setSelectable(true);

				String type = res.getString("TYPE");
				if ("ORGANIZATION".equals(type)) {
					node.setType("organization");
				} else {
					node.setType("group");
				}
				list.add(node);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		return list;
	}
	
	public static List<TreeViewModel> getReceivingRoles(String branchId, String subBranchId, String deptId )
			throws Exception {

		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;

		List<TreeViewModel> list = new ArrayList<TreeViewModel>();
		TreeViewModel node = null;
        PreparedStatement preparedStatement=null; 
		try {

			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schemaCTS = ctscService.getParam("CTSSCHEMANAME").getValue();
			String schemaDportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			
			StringBuilder query = new StringBuilder();

			query.append(" SELECT ROLE_NAME , PARENT_ROLE , ROLENAME_AR, ROLE_ID , 'ORGANIZATION'TYPE,  ");
			if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				query.append(" ISNULL(RULESTAB.STATUS ,0) CHECKED ");
			}else {
				query.append(" NVL(RULESTAB.STATUS ,0) CHECKED ");
			}
			query.append(" FROM "+schemaCTS+".CTS_ROLE_ORG_LAN OL LEFT JOIN (SELECT 1 STATUS  , sr.SEND_DEPART_NAME SEND_DEPART_NAME FROM "+schemaCTS+".CTS_SEND_RULES sr ");
			query.append(" where sr.REC_DEPART_ID = ?" );
			query.append(" and rec_org_name = 'Ever Team') RULESTAB ON( OL.Role_Name = RULESTAB.SEND_DEPART_NAME) ");
			
			// Show sending rules tree based on admin type
			String adminType = CurrentESSession.getAttributeString("adminType", "");
			if(!adminType.equalsIgnoreCase("USER") && !adminType.equalsIgnoreCase(OrganizationBO.ADD_USER_ONLY_PERM))
			{
				
				query.append(" ORDER BY ROLE_ID ");
				preparedStatement = db.getConnection().prepareStatement(query.toString());
				preparedStatement.setString(1, deptId);
			
				res = preparedStatement.executeQuery();

				while (res.next()) {
					/*node = new TreeViewModel();
					node.setName(res.getString("ROLE_NAME"));
					node.setParent(res.getString("PARENT_ROLE") != null ? res.getString("PARENT_ROLE") : "#");
					node.setText(res.getString("ROLENAME_AR") + "-" + res.getString("ROLE_NAME"));
					node.setId(res.getString("ROLE_NAME"));
					node.setDkey(res.getString("ROLE_ID"));
					node.setChecked(res.getString("CHECKED"));
					
					node.setSelectable(true);
					node.setLazyLoad(true);

					String type = res.getString("TYPE");
					if ("ORGANIZATION".equals(type)) {
						node.setType("organization");
					} else {
						node.setType("group");
					}

					list.add(node);
					
					
					
					
					
					*/
					
					node = new TreeViewModel();
					node.setName(res.getString("ROLE_NAME"));
					node.setParent(res.getString("PARENT_ROLE"));
					node.setText(res.getString("ROLENAME_AR") + "-" + res.getString("ROLE_NAME"));
					node.setId(res.getString("ROLE_NAME"));
					node.setDkey(res.getString("ROLE_ID"));
					node.setChecked(res.getString("CHECKED"));
					node.setSelectable(true);

					String type = res.getString("TYPE");
					if ("ORGANIZATION".equals(type)) {
						node.setType("organization");
					} else {
						node.setType("group");
					}

					list.add(node);
					
					
					
					
					
					
				}
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
			DBUtil.closePrepareStatement(preparedStatement);
		}

		return list;
	}
	
	public static List<TreeViewModel> getSendingRoles(String branchId, String subBranchId, String deptId )
			throws Exception {

		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;

		List<TreeViewModel> list = new ArrayList<TreeViewModel>();
		TreeViewModel node = null;
        PreparedStatement preparedStatement=null; 
		try {

			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schemaCTS = ctscService.getParam("CTSSCHEMANAME").getValue();
			String schemaDportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			
			StringBuilder query = new StringBuilder();

			query.append(" SELECT ROLE_NAME , PARENT_ROLE , ROLENAME_AR, ROLE_ID , 'ORGANIZATION'TYPE,  ");
			if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				query.append(" ISNULL(RULESTAB.STATUS ,0) CHECKED ");
			}else {
				query.append(" NVL(RULESTAB.STATUS ,0) CHECKED ");
			}
			query.append(" FROM "+schemaCTS+".CTS_ROLE_ORG_LAN OL LEFT JOIN (SELECT 1 STATUS  , sr.REC_DEPART_NAME REC_DEPART_NAME FROM "+schemaCTS+".CTS_SEND_RULES sr ");
			query.append(" where sr.SEND_DEPART_ID = ?" );
			query.append(" and rec_org_name = 'Ever Team') RULESTAB ON( OL.Role_Name = RULESTAB.REC_DEPART_NAME) ");
			
			// Show sending rules tree based on admin type
			String adminType = CurrentESSession.getAttributeString("adminType", "");
			if(!adminType.equalsIgnoreCase("USER") && !adminType.equalsIgnoreCase(OrganizationBO.ADD_USER_ONLY_PERM))
			{
				
				query.append(" ORDER BY ROLE_ID ");
				preparedStatement = db.getConnection().prepareStatement(query.toString());
				preparedStatement.setString(1, deptId);
			
				res = preparedStatement.executeQuery();

				while (res.next()) {
					/*node = new TreeViewModel();
					node.setName(res.getString("ROLE_NAME"));
					node.setParent(res.getString("PARENT_ROLE") != null ? res.getString("PARENT_ROLE") : "#");
					node.setText(res.getString("ROLENAME_AR") + "-" + res.getString("ROLE_NAME"));
					node.setId(res.getString("ROLE_NAME"));
					node.setDkey(res.getString("ROLE_ID"));
					node.setChecked(res.getString("CHECKED"));
					
					node.setSelectable(true);
					node.setLazyLoad(true);

					String type = res.getString("TYPE");
					if ("ORGANIZATION".equals(type)) {
						node.setType("organization");
					} else {
						node.setType("group");
					}

					list.add(node);
					
					
					
					
					
					*/
					
					node = new TreeViewModel();
					node.setName(res.getString("ROLE_NAME"));
					node.setParent(res.getString("PARENT_ROLE"));
					node.setText(res.getString("ROLENAME_AR") + "-" + res.getString("ROLE_NAME"));
					node.setId(res.getString("ROLE_NAME"));
					node.setDkey(res.getString("ROLE_ID"));
					node.setChecked(res.getString("CHECKED"));
					node.setSelectable(true);

					String type = res.getString("TYPE");
					if ("ORGANIZATION".equals(type)) {
						node.setType("organization");
					} else {
						node.setType("group");
					}

					list.add(node);
					
					
					
					
					
					
				}
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
			DBUtil.closePrepareStatement(preparedStatement);
		}

		return list;
	}

	public static List<TreeViewModel> getUserSearchRoles(String branchId, String subBranchId, String userId)
			throws Exception {

		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;

		List<TreeViewModel> list = new ArrayList<TreeViewModel>();
		TreeViewModel node = null;

		try {

			StringBuilder query = new StringBuilder();
			query.append(" SELECT ROLE_NAME , PARENT_ROLE , ROLENAME_EN , ROLENAME_AR, ROLE_ID , SUB_BRANCH_ID  , ");
			query.append(" nvl((select 1 from  cts_user_search us where us.role_id = ol.role_id and us.user_id = " + userId);
			query.append(" ) , 0) isChecked , 'ORGANIZATION'TYPE FROM CTS_ROLE_ORG_LAN OL where OL.BRANCH_ID = '"+branchId+"' AND OL.role_name != 'CTS_ROLE' ");
			
			if(subBranchId != null && !subBranchId.isEmpty() && subBranchId.equalsIgnoreCase("0"))
				query.append(" AND OL.SUB_BRANCH_ID = " + subBranchId);
			
			query.append(" ORDER BY ROLE_ID ");
			res = db.execQuery(query.toString());

			while (res.next()) {
				
				String roleId = res.getString("ROLE_ID");
				String reSubBranch = res.getString("SUB_BRANCH_ID");
				
				node = new TreeViewModel();
				node.setName(res.getString("ROLE_NAME"));
				node.setText(res.getString("ROLENAME_AR") + "-" + res.getString("ROLE_NAME"));
				node.setId(res.getString("ROLE_NAME"));
				node.setDkey(roleId);
				node.setChecked(res.getString("isChecked"));
				node.setSelectable(true);
				
				if(reSubBranch != null && !reSubBranch.equalsIgnoreCase("0") && roleId.equalsIgnoreCase(reSubBranch)){
					node.setParent(res.getString("CTS_ROLE"));
				}else{
					node.setParent(res.getString("PARENT_ROLE"));
				}
					
				String type = res.getString("TYPE");
				if ("ORGANIZATION".equals(type)) {
					node.setType("organization");
				} else {
					node.setType("group");
				}

				list.add(node);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return list;
	}
	
	public static List<TreeViewModel> initTreeViewNodes(String branchId, String subBranchId, String userKey,
			String adminType , String search) throws Exception {

		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;

		List<TreeViewModel> list = new ArrayList<TreeViewModel>();
		TreeViewModel node = null;

		try {
			
			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schemaDportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();

			StringBuilder query = new StringBuilder();
			query.append(" SELECT  RO.DKEY , r1.dkey as ROLE_ID, r1.branch_id, r1.sub_branch_id, r1.name as ROLE_NAME, ro.parent_role as PARENT_ROLE, r1.description_ar as ROLENAME_AR,r1.description as ROLENAME_EN , r1.CODE");
			query.append(" FROM cts_role_org RO "
					+ " join " + schemaDportal+ ".CSROLE r1 on RO.role_name = r1.name "
					+ "WHERE ");

			if (search != null && search != "") {
				
			
				query.append(" (r1.name LIKE '%" + search + "%' OR r1.description_ar LIKE N'%" + search + "%' OR r1.description LIKE '%" + search + "%' OR r1.code LIKE '%" + search + "%')" );
			
				if (AMANA_ADMIN.equalsIgnoreCase(adminType)) {
					if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
						query.append(" AND PARENT_ROLE = '1' AND BRANCH_ID = " + branchId);
					}
					else {
						query.append(" AND PARENT_ROLE = 'CTS_ROLE' AND BRANCH_ID = " + branchId);
					}
				} else if (BALADIA_ADMIN.equalsIgnoreCase(adminType)) {
					query.append(" AND BRANCH_ID = " + branchId + " AND SUB_BRANCH_ID = " + subBranchId
							+ " AND r1.dkey = " + subBranchId);
				} else if (PERMISSION_MANAGER.equalsIgnoreCase(adminType)) {
					query.append(" AND r1.dkey IN( SELECT UR.ROLEKEY FROM "+schemaDportal+".CSUSERROLES UR WHERE (UR.IS_PERMISSION_MANAGER = 'true' OR ur.IS_PERMISSION_MANAGER = '1') AND UR.USERKEY = " + userKey + ")");
				}
			
			}else{
				
				if (SUPER_ADMIN.equalsIgnoreCase(adminType)) {
				query.append(" PARENT_ROLE IS NULL UNION  SELECT 0 as DKEY , R2.DKEY , R2.BRANCH_ID , R2.SUB_BRANCH_ID , ");
				query.append(" R2.NAME , NULL AS PARENT_ROLE , R2.DESCRIPTION_AR, R2.DESCRIPTION, R2.CODE FROM "+schemaDportal+".CSROLE R2 WHERE R2.NAME = 'Admin' ");
				} else if (AMANA_ADMIN.equalsIgnoreCase(adminType)) {
					if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
						query.append(" PARENT_ROLE = '1' AND BRANCH_ID = " + branchId);
					}
					else {
						query.append(" PARENT_ROLE = 'CTS_ROLE' AND BRANCH_ID = " + branchId);						
					}
				} else if (BALADIA_ADMIN.equalsIgnoreCase(adminType)) {
					query.append(" BRANCH_ID = " + branchId + " AND SUB_BRANCH_ID = " + subBranchId
							+ " AND r1.dkey = " + subBranchId);
				} else if (PERMISSION_MANAGER.equalsIgnoreCase(adminType)) {
					query.append(" r1.dkey IN( SELECT UR.ROLEKEY FROM "+schemaDportal+".CSUSERROLES UR WHERE (UR.IS_PERMISSION_MANAGER = 'true' OR ur.IS_PERMISSION_MANAGER = '1') AND UR.USERKEY = " + userKey + ")");
					
				}
				
			
			
			}
			
			query.append(" ORDER BY dkey ");

			res = db.execQuery(query.toString());

			while (res.next()) {
				node = new TreeViewModel();
				node.setLazyLoad(true);
				node.setName(res.getString("ROLE_NAME"));
				node.setParent(res.getString("PARENT_ROLE") == null ? "#" : res.getString("PARENT_ROLE"));
				if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")){
					node.setText(res.getString("ROLENAME_AR") + "-" + res.getString("CODE"));
				}
				else{
					node.setText(res.getString("ROLENAME_EN") + "-" + res.getString("CODE"));
				}
				node.setSelectable(true);
				node.setId(res.getString("ROLE_ID"));
				node.setDkey(res.getString("DKEY"));

				list.add(node);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return list;
	}

	public static JSONArray getAllDeptsByBranchAndSubBranchId(String search, String branchId, String subBranchId, String adminType, String userkey)
			throws Exception {
		System.err.println("wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww");
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String schemaCTS = ctscService.getParam("CTSSCHEMANAME").getValue();
		String descriptionLang = "AR".equals(CurrentESSession.getAttributeString("language1", "AR")+"")?"description_ar":"description";
		JSONArray jArray = new JSONArray();
		JSONObject jObj = new JSONObject();

		DBUtil db = null;
		ResultSet res = null;
		
		String namesQuery = null;
		PreparedStatement namesSt = null;
		ResultSet namesRes = null;
		ArrayList<String> namesArray = new ArrayList<>();
		String names = null;

		try {
			db = new DBUtil();

			StringBuilder query = new StringBuilder();
			if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				namesQuery = "WITH RESULT (ROLE_NAME) AS (" + 
							 "SELECT ROLE_NAME FROM " + schemaCTS + ".CTS_ROLE_ORG WHERE ROLE_NAME = ? " +
							 "UNION ALL " +
							 "SELECT O.ROLE_NAME FROM " + schemaCTS + ".CTS_ROLE_ORG AS O JOIN RESULT ON RESULT.ROLE_NAME = O.PARENT_ROLE )" +
							 "SELECT * FROM RESULT ";
				
				namesSt = db.getConnection().prepareStatement(namesQuery.toString());
				namesSt.setString(1, CurrentESSession.getAttributeString("ctsDepartment", ""));
				namesRes = namesSt.executeQuery();
				
				while(namesRes.next()) {
					namesArray.add("'"+namesRes.getString("ROLE_NAME")+"'");
				}
				
				names = String.join(",", namesArray);
				
				
				query.append("select TOP 133 dkey , code,  name , "+ descriptionLang +" from csrole   where branch_id =" + branchId);
	
				if (subBranchId != null && !subBranchId.isEmpty() && !subBranchId.equalsIgnoreCase("0"))
					query.append(" AND SUB_BRANCH_ID = " + subBranchId);
	
				query.append(" AND (NAME LIKE '%" + search + "%'" + " OR DESCRIPTION LIKE '%" + search
						+ "%' OR DESCRIPTION_AR LIKE N'%" + search + "%' OR CODE LIKE N'%" + search + "%') ");
	
				if(PERMISSION_MANAGER.equalsIgnoreCase(adminType)){
					query.append(" AND NAME IN ( " + names + ") ");
				}else{
					query.append(" AND NAME IN ( SELECT DISTINCT O.ROLE_NAME FROM "+schemaCTS+".CTS_ROLE_ORG O ) ");
				}
			}
			else {
				query.append("select * from ( ");
				query.append("select dkey , code, name , "+ descriptionLang +" from csrole  where branch_id =" + branchId);
	
				if (subBranchId != null && !subBranchId.isEmpty() && !subBranchId.equalsIgnoreCase("0"))
					query.append(" AND SUB_BRANCH_ID = " + subBranchId);
	
				query.append(" AND (ROLE_NAME LIKE '%" + search + "%'" + " OR NAME LIKE '%" + search + "%'" + " OR DESCRIPTION LIKE '%" + search
						+ "%' OR DESCRIPTION_AR LIKE '%" + search + "%' OR CODE LIKE N'%" + search + "%') ");
	
				if(PERMISSION_MANAGER.equalsIgnoreCase(adminType)){
					query.append(" AND NAME IN ( SELECT DISTINCT O.ROLE_NAME FROM "+schemaCTS+".CTS_ROLE_ORG O ");
					query.append(" START WITH O.ROLE_NAME = '"+CurrentESSession.getAttributeString("ctsDepartment", "")+"' CONNECT BY PRIOR O.ROLE_NAME = O.PARENT_ROLE) ");
				}
					
				query.append(" ) where rownum < 30");
			}
			res = db.execQuery(query.toString());

			System.err.println("query: " + query);
			
			while (res.next()) {

				jObj = new org.json.JSONObject();
				jObj.put("id", res.getString("dkey"));
				jObj.put("code", res.getString("code"));
				jObj.put("name", res.getString("name"));
				jObj.put("description", res.getString(descriptionLang));

				jArray.put(jObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			res.close();
			db.close();
		}

		return jArray;
	}
	
	public static boolean editRole(JSONObject roleObj, JSONObject roleOrgObj) throws Exception {

		Hashtable ht = new Hashtable<>();
		ht.put("STYLESHEET", "default.css");
		ht.put("DCHARSET", "utf-8");

		Record rec = new Record("dPortal", "CSROLE");

		Iterator<String> keys = roleObj.keys();

		while (keys.hasNext()) {

			String key = keys.next();

			if ("DKEY".equalsIgnoreCase(key) && !"".equals(roleObj.get(key))) {
				ht.put("#ukvalue#", roleObj.get(key));
			} else {
				String value = String.valueOf(roleObj.get(key));
				ht.put(key, value);
			}
		}

		rec.addRecord(ht, new UpdateLinksAndFT());
		int res = rec.execute(new UpdateLinksAndFT());

		if (res > 0) {

			Hashtable ht2 = new Hashtable<>();

			Record rec2 = new Record("CTS", "CTS_ROLE_ORG");

			Iterator<String> keys2 = roleOrgObj.keys();

			while (keys2.hasNext()) {

				String key = keys2.next();

				if ("DKEY".equalsIgnoreCase(key) && !"".equals(roleOrgObj.get(key))) {
					if(!roleOrgObj.get(key).toString().equals("undefined"))
						ht2.put("#ukvalue#", roleOrgObj.get(key));
				} else {
					String value = String.valueOf(roleOrgObj.get(key));
					ht2.put(key, value);
				}
			}
			rec2.addRecord(ht2, new UpdateLinksAndFT());
			int result2 = rec2.execute(new UpdateLinksAndFT());

			return result2 > 0 ? true : false;
		}

		return false;
	}

	// MKAMAL grouping module ----------------------------------------
	public static boolean groupAction(JSONObject groupObj) throws Exception {

		Hashtable ht = new Hashtable<>();
		ht.put("GROUP_NAME", groupObj.get("group_name"));
		ht.put("GROUP_NAME_AR", groupObj.get("group_name_ar"));
		ht.put("GROUP_NAME_EN", groupObj.get("group_name_en"));
		ht.put("USER_CODE", CurrentESSession.getUserCode());
		
		if(groupObj.has("DKEY") && groupObj.get("DKEY") != null){
			ht.put("#ukvalue#", groupObj.getString("DKEY"));
		}
		Record rec = new Record("CTS", "CTS_GROUP");

		rec.addRecord(ht, new UpdateLinksAndFT());
		int res = rec.execute(new UpdateLinksAndFT());

		if (res > 0) {
			return true;
		}

		return false;
	}
	//=========================================

	public static String addNewRole(JSONObject roleObj, JSONObject roleOrgObj) throws Exception {

		boolean isDuplicated = false;
		// first check is role with same name in branch and subBranch
		
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String schemaDportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();

		StringBuilder query = new StringBuilder();
		query.append(" SELECT NAME FROM "+schemaDportal+".CSROLE WHERE NAME = '" + roleObj.getString("NAME") + "'");

		DBUtil db = null;
		ResultSet res = null;

		try {

			db = new DBUtil();
			res = db.execQuery(query.toString());

			if (res.next() && res != null) {
				isDuplicated = true;
				return "DUPLICATED";
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			res.close();
			db.close();
		}

		if (!isDuplicated) {

			Hashtable ht = new Hashtable<>();
			ht.put("STYLESHEET", "default.css");
			ht.put("DCHARSET", "utf-8");

			Record rec = new Record("dPortal", "CSROLE");

			Iterator<String> keys = roleObj.keys();

			while (keys.hasNext()) {

				String key = keys.next();

				if ("DKEY".equalsIgnoreCase(key) && !"".equals(roleObj.get(key))) {
					ht.put("#ukvalue#", roleObj.get(key));
				} else {
					String value = String.valueOf(roleObj.get(key));
					ht.put(key, value);
				}
			}
			rec.addRecord(ht, new UpdateLinksAndFT());
			int result = rec.execute(new UpdateLinksAndFT());

			if (result > 0) {

				
				
				Hashtable ht2 = new Hashtable<>();

				Record rec2 = new Record("CTS", "CTS_ROLE_ORG");

				Iterator<String> keys2 = roleOrgObj.keys();

				while (keys2.hasNext()) {

					String key = keys2.next();

					if ("DKEY".equalsIgnoreCase(key) && !"".equals(roleOrgObj.get(key))) {
						ht2.put("#ukvalue#", roleOrgObj.get(key));
					} else {
						String value = String.valueOf(roleOrgObj.get(key));
						ht2.put(key, value);
					}
				}
				rec2.addRecord(ht2, new UpdateLinksAndFT());
				int result2 = rec2.execute(new UpdateLinksAndFT());

				
				try {
					String ctsSchema = CurrentESSession.getAttributeString("ctsSchema", "");
					SqlTool.execute("dPortal", "insert into csroleapps(rolekey,appkey,perm) " 
											+ " select "+rec.getFirstKey()+", 766, 'yes' from csroleapps where ROLEKEY = 1693"); 
					SqlTool.execute("dPortal", "insert into csrolemenus(rolekey,menukey,perm) " 
							+ " select "+rec.getFirstKey()+", menukey, 'yes' from csrolemenus where rolekey = 1693 "); 
					SqlTool.execute("dPortal", "insert into csroletables(rolekey,tablekey,queryperm, insertperm,updateperm, deleteperm) " 
							+ " select  "+rec.getFirstKey()+", tablekey, 'yes', 'yes','yes','yes' from csroletables where rolekey = 1693 "); 
					SqlTool.execute("dPortal", "update csrole set code = dkey, role_number = dkey where code is null and dkey = " + rec.getFirstKey());

					SqlTool.execute("dPortal", "insert into "+ctsSchema+".CTS_SEND_RULES (SEND_ORG_ID,SEND_ORG_NAME,SEND_DEPART_ID,SEND_DEPART_NAME,REC_ORG_ID,"
							+ "REC_ORG_NAME,REC_DEPART_ID,REC_DEPART_NAME,FLAG_RECEIVE"
                            +")  select '1','Ever Team',r.dkey,r.name,'1','Ever Team',"+rec.getFirstKey()+",'"+roleObj.getString("NAME")+"',0 "
                            		+ " from csrole r join "+ctsSchema+".CTS_ROLE_ORG co on r.name=co.role_name and r.dkey>1308 " );
					
					SqlTool.execute("dPortal", "insert into "+ctsSchema+".CTS_SEND_RULES (SEND_ORG_ID,SEND_ORG_NAME,SEND_DEPART_ID,SEND_DEPART_NAME,REC_ORG_ID,"
							+ "REC_ORG_NAME,REC_DEPART_ID,REC_DEPART_NAME,FLAG_RECEIVE"
                            +")  select '1','Ever Team',"+rec.getFirstKey()+",'"+roleObj.getString("NAME")+"','1','Ever Team',r.dkey,r.name,0 "
                            		+ " from csrole r join "+ctsSchema+".CTS_ROLE_ORG co on r.name=co.role_name where r.dkey !="+rec.getFirstKey() +" and r.dkey>1308");
					
					SqlTool.execute("dPortal","insert into CSRIGHT_RPT (R_ACTORTYPE,R_ACTOR,R_SERVICENAME,R_DBNAME,R_TABLENAME,R_RECORDKEY,R_SUPPID,R_RULETYPE,R_RULENAME,R_VALUE)"
							  +" select R_ACTORTYPE,'"+roleObj.getString("NAME")+"',R_SERVICENAME,R_DBNAME,R_TABLENAME,R_RECORDKEY,R_SUPPID,R_RULETYPE,R_RULENAME,R_VALUE "
							   +" from CSRIGHT_RPT where R_ACTOR='1802'");
					
				
				
				}catch (Exception e) {
					// TODO: handle exception
				}
				
				
				
				return result2 > 0 ? "DONE" : "ERROR";
			}
		}

		return "ERROR";
	}

	

	public static JSONArray getAllUsersByBranchId(String search, String branchId, String adminType , String userKey) throws Exception {


		CTSCService ctscService = null;
		JSONArray jArray = new JSONArray();
		JSONObject jObj = new JSONObject();

		DBUtil db = null;
		ResultSet res = null;

		String namesQuery = null;
		PreparedStatement namesSt = null;
		ResultSet namesRes = null;
		ArrayList<String> namesArray = new ArrayList<>();
		String names = null;

		try {

			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
		
			StringBuilder query = new StringBuilder();
			// query.append(" SELECT DKEY , USERCODE , FIRSTNAME_AR ,
			// LASTNAME_AR FROM CSUSER WHERE BRANCH_ID = " + branchId);
			// query.append(" AND (USERCODE LIKE N'%" + search + "%'" + " OR
			// FIRSTNAME_AR LIKE N'%" + search+ "%' OR LASTNAME_AR LIKE N'%" +
			// search + "%') ");
			db = new DBUtil();

			if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				namesQuery = "WITH RESULT (DKEY, ROLE_NAME) AS (" + 
						 "SELECT R1.DKEY, O1.ROLE_NAME FROM " + schema + ".CTS_ROLE_ORG O1 JOIN CSROLE R1 ON R1.NAME = O1.ROLE_NAME WHERE O1.ROLE_NAME = ? " +
						 "UNION ALL " +
						 "SELECT R2.DKEY, O2.ROLE_NAME FROM " + schema + ".CTS_ROLE_ORG AS O2 JOIN CSROLE R2 ON R2.NAME = O2.ROLE_NAME JOIN RESULT ON RESULT.ROLE_NAME = O2.PARENT_ROLE )" +
						 "SELECT * FROM RESULT ";
			
				namesSt = db.getConnection().prepareStatement(namesQuery.toString());
				namesSt.setString(1, CurrentESSession.getAttributeString("ctsDepartment", ""));
				namesRes = namesSt.executeQuery();
				
				while(namesRes.next()) {
					namesArray.add(namesRes.getString("ROLE_NAME"));
				}
				
				names = String.join(",", namesArray);
				
				query.append(" SELECT DKEY , USERCODE , FIRSTNAME_AR as FIRSTNAME , LASTNAME_AR as LASTNAME  FROM CSUSER  WHERE ");
				query.append(" (LOWER(USERCODE) LIKE N'%" + search.toLowerCase() + "%'" + " OR FIRSTNAME_AR LIKE N'%" + search +"%' OR LASTNAME_AR LIKE N'%" + search + "%' ");
				query.append(" OR FIRSTNAME LIKE N'%" + search.toLowerCase() +"%' OR LASTNAME LIKE N'%" + search.toLowerCase() + "%' ");
				query.append(" OR replace (CONCAT(FIRSTNAME_AR, LASTNAME_AR), ' ', '') LIKE N'%"+search.replaceAll(" ", "") +"%' ");
				query.append(" OR replace (LOWER(CONCAT(FIRSTNAME, LASTNAME)), ' ', '') LIKE N'%"+search.replaceAll(" ", "").toLowerCase() +"%' )");
				
				if(PERMISSION_MANAGER.equalsIgnoreCase(adminType)){
					query.append(" AND DKEY IN ( SELECT DISTINCT UR2.USERKEY FROM CSUSERROLES UR2 WHERE UR2.ROLEKEY IN (  " + names + "))");
				}
			}
			else {
				query.append(" SELECT DKEY , USERCODE , FIRSTNAME , LASTNAME FROM CSUSER  WHERE ");
				query.append("  (LOWER(USERCODE) LIKE N'%" + search.toLowerCase() + "%'" + " OR FIRSTNAME_AR LIKE N'%" + search +"%' OR LASTNAME_AR LIKE N'%" + search + "%' ");
				query.append(" OR FIRSTNAME LIKE N'%" + search.toLowerCase() +"%' OR LASTNAME LIKE N'%" + search.toLowerCase() + "%' ");
				query.append("OR replace (FIRSTNAME_AR+LASTNAME_AR, ' ', '') LIKE N'%"+search.replaceAll(" ", "") +"%' ");
				query.append("OR replace (LOWER(FIRSTNAME+LASTNAME), ' ', '') LIKE N'%"+search.replaceAll(" ", "").toLowerCase() +"%' )");
				
				if(PERMISSION_MANAGER.equalsIgnoreCase(adminType)){
					query.append(" AND DKEY IN ( SELECT DISTINCT UR2.USERKEY FROM CSUSERROLES UR2 WHERE UR2.ROLEKEY IN (  ");
					query.append("  SELECT DISTINCT R.DKEY FROM "+schema+".CTS_ROLE_ORG O JOIN CSROLE R ");
					query.append(" ON R.NAME = O.ROLE_NAME START WITH O.ROLE_NAME = '"+CurrentESSession.getAttributeString("ctsDepartment", "")+"' CONNECT BY PRIOR O.ROLE_NAME = O.PARENT_ROLE)) ");
				}
			}
			if(!SUPER_ADMIN.equalsIgnoreCase(adminType)){
				query.append(" AND BRANCH_ID = " + branchId);
			}
			
			res = db.execQuery(query.toString());

			while (res.next()) {

				jObj = new org.json.JSONObject();
				jObj.put("id", res.getString("DKEY"));
				jObj.put("userCode", res.getString("USERCODE"));
				jObj.put("firstName", res.getString("FIRSTNAME"));
				jObj.put("lastName", res.getString("LASTNAME"));

				jArray.put(jObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			res.close();
			db.close();
		}

		return jArray;
	}

	// Take this if not exist   >>> i made changes here to get only users can update or give permisions admins / users with permision manager 
	public static JSONArray getAllPermisionMAnager(String search, String branchId, String adminType , String userKey) throws Exception {


		CTSCService ctscService = null;
		JSONArray jArray = new JSONArray();
		JSONObject jObj = new JSONObject();

		DBUtil db = null;
		ResultSet res = null;

		String namesQuery = null;
		PreparedStatement namesSt = null;
		ResultSet namesRes = null;
		ArrayList<String> namesArray = new ArrayList<>();
		String names = null;

		try {

			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
		
			StringBuilder query = new StringBuilder();
			// query.append(" SELECT DKEY , USERCODE , FIRSTNAME_AR ,
			// LASTNAME_AR FROM CSUSER WHERE BRANCH_ID = " + branchId);
			// query.append(" AND (USERCODE LIKE N'%" + search + "%'" + " OR
			// FIRSTNAME_AR LIKE N'%" + search+ "%' OR LASTNAME_AR LIKE N'%" +
			// search + "%') ");
			db = new DBUtil();

			if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				namesQuery = "WITH RESULT (DKEY, ROLE_NAME) AS (" + 
						 "SELECT R1.DKEY, O1.ROLE_NAME FROM " + schema + ".CTS_ROLE_ORG O1 JOIN CSROLE R1 ON R1.NAME = O1.ROLE_NAME WHERE O1.ROLE_NAME = ? " +
						 "UNION ALL " +
						 "SELECT R2.DKEY, O2.ROLE_NAME FROM " + schema + ".CTS_ROLE_ORG AS O2 JOIN CSROLE R2 ON R2.NAME = O2.ROLE_NAME JOIN RESULT ON RESULT.ROLE_NAME = O2.PARENT_ROLE )" +
						 "SELECT * FROM RESULT ";
			
				namesSt = db.getConnection().prepareStatement(namesQuery.toString());
				namesSt.setString(1, CurrentESSession.getAttributeString("ctsDepartment", ""));
				namesRes = namesSt.executeQuery();
				
				while(namesRes.next()) {
					namesArray.add(namesRes.getString("ROLE_NAME"));
				}
				
				names = String.join(",", namesArray);
			
				
				// query.append(" SELECT DKEY , USERCODE , FIRSTNAME_AR as FIRSTNAME , LASTNAME_AR as LASTNAME  FROM CSUSER  WHERE dkey in ( select distinct USERKEY from CSUSERROLES where IS_PERMISSION_MANAGER = 'true' OR ROLEKEY =9) AND");
				query.append(" SELECT DKEY , USERCODE , FIRSTNAME_AR as FIRSTNAME , LASTNAME_AR as LASTNAME  FROM CSUSER  WHERE ");
				query.append(" (LOWER(USERCODE) LIKE N'%" + search.toLowerCase() + "%'" + " OR FIRSTNAME_AR LIKE N'%" + search +"%' OR LASTNAME_AR LIKE N'%" + search + "%' ");
				query.append(" OR FIRSTNAME LIKE N'%" + search.toLowerCase() +"%' OR LASTNAME LIKE N'%" + search.toLowerCase() + "%' ");
				query.append(" OR replace (CONCAT(FIRSTNAME_AR, LASTNAME_AR), ' ', '') LIKE N'%"+search.replaceAll(" ", "") +"%' ");
				query.append(" OR replace (LOWER(CONCAT(FIRSTNAME, LASTNAME)), ' ', '') LIKE N'%"+search.replaceAll(" ", "").toLowerCase() +"%' )");

			}
			else {
				query.append(" SELECT DKEY , USERCODE , FIRSTNAME , LASTNAME FROM CSUSER  WHERE dkey in ( select distinct USERKEY from CSUSERROLES where IS_PERMISSION_MANAGER = 'true' OR ROLEKEY =9)");
				query.append(" AND (LOWER(USERCODE) LIKE N'%" + search.toLowerCase() + "%'" + " OR FIRSTNAME_AR LIKE N'%" + search +"%' OR LASTNAME_AR LIKE N'%" + search + "%' ");
				query.append(" OR FIRSTNAME LIKE N'%" + search.toLowerCase() +"%' OR LASTNAME LIKE N'%" + search.toLowerCase() + "%' ");
				query.append(" OR replace (FIRSTNAME_AR+LASTNAME_AR, ' ', '') LIKE N'%"+search.replaceAll(" ", "") +"%' ");
				query.append( "OR replace (LOWER(FIRSTNAME+LASTNAME), ' ', '') LIKE N'%"+search.replaceAll(" ", "").toLowerCase() +"%' )");
			}
			if(!SUPER_ADMIN.equalsIgnoreCase(adminType)){
				query.append(" AND BRANCH_ID = " + branchId);
			}
			
			System.out.println("query cmd_getusersbybranchid: " + query);
			
			res = db.execQuery(query.toString());

			while (res.next()) {

				jObj = new org.json.JSONObject();
				jObj.put("id", res.getString("DKEY"));
				jObj.put("userCode", res.getString("USERCODE"));
				jObj.put("firstName", res.getString("FIRSTNAME"));
				jObj.put("lastName", res.getString("LASTNAME"));

				jArray.put(jObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			res.close();
			db.close();
		}

		return jArray;
	}
	public static JSONArray getAllUsersByBranchIdWithoutRole(String search, String roleId, String branchId) throws Exception {

		JSONArray jArray = new JSONArray();
		JSONObject jObj = new JSONObject();

		DBUtil db = null;
		ResultSet res = null;
        if(roleId==null || roleId.isEmpty()){
	
	    roleId=CurrentESSession.getAttributeString("ctsDepartmentID", "");
        }
		try {
			
			StringBuilder query = new StringBuilder();
			if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				query.append(" SELECT TOP 30 DKEY , USERCODE , ISNULL(FIRSTNAME , ' ') FIRSTNAME , ISNULL(LASTNAME, ' ') LASTNAME FROM CSUSER  WHERE ");
				query.append(" (LOWER(USERCODE) LIKE N'%" + search.toLowerCase() + "%'" + " OR FIRSTNAME_AR LIKE N'%" + search +"%' OR LASTNAME_AR LIKE N'%" + search + "%' ");
				query.append(" OR FIRSTNAME LIKE N'%" + search.toLowerCase() +"%' OR LASTNAME LIKE N'%" + search.toLowerCase() + "%' ");
				query.append(" OR replace (CONCAT(FIRSTNAME_AR,LASTNAME_AR), ' ', '') LIKE N'%"+search.replaceAll(" ", "") +"%' ");
				query.append(" OR replace (LOWER(CONCAT(FIRSTNAME,LASTNAME)), ' ', '') LIKE N'%"+search.replaceAll(" ", "").toLowerCase() +"%' )");				
				// query.append(" AND usercode not in ('admin', 'guest', 'anonymous', 'da', 'dc', 'dr','et')");
				query.append(" AND DKEY NOT IN (SELECT USERKEY  FROM CSUSERROLES WHERE ROLEKEY  = " + roleId + ") ");
				
				String adminType = CurrentESSession.getAttributeString("adminType", "");
				if(!SUPER_ADMIN.equalsIgnoreCase(adminType)){
					query.append(" AND BRANCH_ID = " + branchId);
				}
			}
			else {
				query.append("select * from ( ");
				query.append(" SELECT DKEY , USERCODE , FIRSTNAME  , LASTNAME FROM CSUSER  WHERE ");
				query.append("  (LOWER(USERCODE) LIKE N'%" + search.toLowerCase() + "%'" + " OR FIRSTNAME_AR LIKE N'%" + search +"%' OR LASTNAME_AR LIKE N'%" + search + "%' ");
				query.append(" OR FIRSTNAME LIKE N'%" + search.toLowerCase() +"%' OR LASTNAME LIKE N'%" + search.toLowerCase() + "%' ");
				query.append("OR replace (FIRSTNAME_AR+LASTNAME_AR, ' ', '') LIKE N'%"+search.replaceAll(" ", "") +"%' ");
				query.append("OR replace (LOWER(FIRSTNAME+LASTNAME), ' ', '') LIKE N'%"+search.replaceAll(" ", "").toLowerCase() +"%' )");
				query.append(" AND DKEY NOT IN (SELECT USERKEY  FROM CSUSERROLES WHERE ROLEKEY  = " + roleId + ") ");
				
				String adminType = CurrentESSession.getAttributeString("adminType", "");
				if(!SUPER_ADMIN.equalsIgnoreCase(adminType)){
					query.append(" AND BRANCH_ID = " + branchId);
				}
				query.append(" ) where rownum < 30");				
			}
			db = new DBUtil();
			res = db.execQuery(query.toString());

			while (res.next()) {

				jObj = new org.json.JSONObject();
				jObj.put("id", res.getString("DKEY"));
				jObj.put("userCode", res.getString("USERCODE"));
				jObj.put("firstName", res.getString("FIRSTNAME"));
				jObj.put("lastName", res.getString("LASTNAME"));

				jArray.put(jObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			res.close();
			db.close();
		}

		return jArray;
	}
	
	public static JSONArray getAllUsersByRoleId(String roleId) throws Exception {

		JSONArray jArray = new JSONArray();
		JSONObject jObj = new JSONObject();

		DBUtil db = null;
		ResultSet res = null;

		 if(roleId==null || roleId.isEmpty()){
				
			    roleId=CurrentESSession.getAttributeString("ctsDepartmentID", "");
		        }
		
		try {

			StringBuilder query = new StringBuilder();
				if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
					 query.append("select TOP 30 U.DKEY , U.USERCODE , ISNULL(U.FIRSTNAME, ' ') FIRSTNAME , ISNULL(U.LASTNAME , ' ') LASTNAME FROM CSUSER U INNER JOIN CSUSERROLES UR ON (U.DKEY = UR.USERKEY)  WHERE ");
					query.append(" (UR.ACTIVE = 'true' OR UR.ACTIVE = '1') AND UR.ROLEKEY = " + roleId);
				}else {
					 query.append("select * from ( ");
					 query.append(" SELECT U.DKEY , U.USERCODE , NVL(U.FIRSTNAME, ' ') FIRSTNAME , NVL(U.LASTNAME , ' ') LASTNAME FROM CSUSER U INNER JOIN CSUSERROLES UR ON (U.DKEY = UR.USERKEY)  WHERE ");
						query.append(" (UR.ACTIVE = 'true' OR UR.ACTIVE = '1') AND UR.ROLEKEY = " + roleId);
						 query.append(" ) where rownum < 30");
				}
			db = new DBUtil("dPortal");
			res = db.execQuery(query.toString());

			while (res.next()) {

				jObj = new org.json.JSONObject();
				jObj.put("dkey", res.getString("DKEY"));
				jObj.put("userCode", res.getString("USERCODE"));
				jObj.put("firstName", res.getString("FIRSTNAME"));
				jObj.put("lastName", res.getString("LASTNAME"));

				jArray.put(jObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			res.close();
			db.close();
		}

		return jArray;
	}
	
	public static JSONArray getAllUsersByRoleIdAndSearch(String search,String roleId) throws Exception {

		JSONArray jArray = new JSONArray();
		JSONObject jObj = new JSONObject();

		DBUtil db = null;
		ResultSet res = null;

		 if(roleId==null || roleId.isEmpty()){
				
			    roleId=CurrentESSession.getAttributeString("ctsDepartmentID", "");
		        }
		
		try {

			StringBuilder query = new StringBuilder();
			
			
			if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				query.append(" SELECT TOP 30 U.DKEY , U.USERCODE , ISNULL(U.FIRSTNAME_ar, ' ') FIRSTNAME , ISNULL(U.LASTNAME_ar , ' ') LASTNAME FROM CSUSER U INNER JOIN CSUSERROLES UR ON (U.DKEY = UR.USERKEY)  WHERE ");
				query.append(" (UR.ACTIVE = 'true' OR UR.ACTIVE = '1') AND UR.ROLEKEY = " + roleId);
				query.append(" AND (upper(U.USERCODE) LIKE upper('%" + search + "%')" + " OR U.FIRSTNAME_AR LIKE N'%" + search +"%' OR U.LASTNAME_AR LIKE N'%" + search + "%' ");
				query.append(" OR U.FIRSTNAME LIKE N'%" + search.toLowerCase() +"%' OR U.LASTNAME LIKE N'%" + search.toLowerCase() + "%' ");
				query.append(" OR replace (CONCAT(U.FIRSTNAME_AR,U.LASTNAME_AR), ' ', '') LIKE N'%"+search.replaceAll(" ", "") +"%' ");
				query.append(" OR replace (LOWER(CONCAT(U.FIRSTNAME,U.LASTNAME)), ' ', '') LIKE N'%"+search.replaceAll(" ", "").toLowerCase() +"%' )");
			}
			else {
				query.append("select * from ( ");
				query.append(" SELECT U.DKEY , U.USERCODE , U.FIRSTNAME_ar , U.LASTNAME_ar FROM CSUSER U INNER JOIN CSUSERROLES UR ON (U.DKEY = UR.USERKEY)  WHERE ");
				query.append(" (UR.ACTIVE = 'true' OR UR.ACTIVE = '1') AND UR.ROLEKEY = " + roleId);
				query.append(" AND (upper(U.USERCODE) LIKE upper('%" + search + "%')" + " OR U.FIRSTNAME_AR LIKE N'%" + search +"%' OR U.LASTNAME_AR LIKE N'%" + search + "%' ");
				query.append(" OR U.FIRSTNAME LIKE N'%" + search.toLowerCase() +"%' OR U.LASTNAME LIKE N'%" + search.toLowerCase() + "%' ");
				query.append("OR replace (U.FIRSTNAME_AR+U.LASTNAME_AR, ' ', '') LIKE N'%"+search.replaceAll(" ", "") +"%' ");
				query.append("OR replace (LOWER(U.FIRSTNAME+U.LASTNAME), ' ', '') LIKE N'%"+search.replaceAll(" ", "").toLowerCase() +"%' )");
				query.append(" ) where rownum < 30");
			}
			db = new DBUtil("dPortal");
			res = db.execQuery(query.toString());

			while (res.next()) {

				jObj = new org.json.JSONObject();
				jObj.put("dkey", res.getString("DKEY"));
				jObj.put("userCode", res.getString("USERCODE"));
				jObj.put("firstName", res.getString("FIRSTNAME"));
				jObj.put("lastName", res.getString("LASTNAME"));

				jArray.put(jObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			res.close();
			db.close();
		}

		return jArray;
	}
	
	//LULU PERMISSION EDITS
	public static JSONArray getAllUsersByPerms(String permissionName) throws Exception{
		//Declare variables
		JSONArray jArray = new JSONArray();
		JSONObject jObj;
		
		DBUtil db = null;
		ResultSet res = null;
		
		//Fetch user role
		
		try {
			//Prepare the query
			StringBuilder query = new StringBuilder();
			
			query.append("SELECT USERKEY, USERCODE, ROLEKEY, ROLENAME, ROLEDESCRIPTION_AR, FIRSTNAME_AR, LASTNAME_AR");
			query.append(" FROM CSUSERPERMISSIONSVIEW");
			query.append(" WHERE " + permissionName + " = 'true'");
			
			db = new DBUtil("dPortal");
			res = db.execQuery(query.toString());

			while (res.next()) {

				jObj = new org.json.JSONObject();
				jObj.put("userKey", res.getString("USERKEY"));
				jObj.put("userCode", res.getString("USERCODE"));
				jObj.put("roleKey", res.getString("ROLEKEY"));
				jObj.put("roleName", res.getString("ROLENAME"));
				jObj.put("roleDescription", res.getString("ROLEDESCRIPTION_AR"));
				jObj.put("firstName", res.getString("FIRSTNAME_AR"));
				jObj.put("lastName", res.getString("LASTNAME_AR"));

				jArray.put(jObj);
			}
			
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		finally {
			res.close();
			db.close();
		}
		return jArray;
	}
	
	public static String deletePermissionUser(JSONObject formObj) throws Exception {

		String permissionName = formObj.getString("PERMISSION_NAME");
		String selectedUser = formObj.getString("DKEY");
		String roleID = formObj.getString("ROLEKEY"); 
		
		DBUtil dbUtil = null;
		PreparedStatement preparedStatement = null;
			try{
				
				dbUtil = new DBUtil();
	
				String sql = "UPDATE csuserroles SET " + permissionName + " = ? WHERE userkey = ?" + " AND rolekey = ?";
				
				preparedStatement = dbUtil.getConnection().prepareStatement(sql);
				preparedStatement.setString(1, "false");
				preparedStatement.setString(2, selectedUser);
				preparedStatement.setString(3, roleID);
				preparedStatement.executeUpdate();
				

			}catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			finally
			{
				
				DBUtil.close(dbUtil);
			}
			return "DONE";

	}
	//EDITS END 
	
	public static boolean assignTheRoleToTheSelecetdGroup(JSONObject sendRole , String addedGroups , String deletedGroups) throws Exception{
		DBUtil db = null;
		java.sql.Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		try{
			db = new DBUtil("dPortal");
			conn = db.getDBConnection();
			stmt = conn.createStatement();
			
			String[]addGroups   = addedGroups.split(",");
			String[]deleteGroups = deletedGroups.split(",");
			
			if(deleteGroups.length > 0 &&! (deletedGroups.isEmpty()) ){
				for (int x = 0 ; x < deleteGroups.length ; x++){
				String deleteQuery = "delete from ROLES_GROUPS_PIVOT where role_id="+sendRole.getString("dkey")+" AND Group_id = "+deleteGroups[x];
				System.out.println("deleteQuery"+deleteQuery);
				stmt.addBatch(deleteQuery);
				}
				
			}
			
			
			if(addGroups.length > 0 && !(addedGroups.isEmpty())){
				//check if the role exists or not
				for (int x = 0 ; x < addGroups.length ; x++){
					String checkQuery = "Select GROUP_ID from ROLES_GROUPS_PIVOT where GROUP_ID = "+addGroups[x]+" AND ROLE_ID ="+sendRole.getString("dkey");
					String result = SqlTool.selectOneString("dPortal" , checkQuery);
					if(result == null ){
						String query = "insert into ROLES_GROUPS_PIVOT (GROUP_ID , ROLE_ID) values ('"+addGroups[x]+"' , '"+sendRole.getString("dkey")+"')";
						System.out.println("Inertquery"+query);
						stmt.addBatch(query);
					}
					
				}
				
			}
			
				
				
				
				
			
			stmt.executeBatch();
			return true;
		}catch (Exception e) {
			e.printStackTrace();
			return false;
		} finally {
			DBUtil.closeStatement(stmt);
			conn.close();
			DBUtil.close(db);
			
		}
	}
	
	public static JSONObject mergeRolesToAvoidDuplicates(String addedGroups ,String deletedGroups ,JSONObject sendRole ,JSONArray addedRoles) throws Exception{
		DBUtil db = null;
		DBUtil db2 = null;
		DBUtil db3 = null;
		java.sql.Connection conn = null;
		java.sql.Connection conn2 = null;
		java.sql.Connection conn3 = null;
		Statement stmt = null;
		Statement stmt2 = null;
		Statement stmt3 = null;
		ResultSet rs = null;
		JSONArray finalArray = new JSONArray();
		JSONObject finalObject = new JSONObject();
		List<Integer> roleIds = new ArrayList<Integer>();		
		try{
			db = new DBUtil("dPortal");
			db2 = new DBUtil("CTS");
			db3 = new DBUtil("CTS");
			conn =   db.getDBConnection();
			conn2 = db2.getDBConnection();
			conn3 = db3.getDBConnection();
			stmt  = conn.createStatement();
			stmt2 = conn2.createStatement();
			stmt3 = conn3.createStatement();
			/*
			 * 1- select the addedGroupsRoles.
			 * 2-delete the role as a sender and receiver (avoid already exists )
			 */
			String[]addGroups   = addedGroups.split(",");
			String[]deleteGroups   = deletedGroups.split(",");
			if(   (addGroups.length > 0 &&! (addedGroups.isEmpty()))  || (deleteGroups.length > 0 &&! (deletedGroups.isEmpty())) ){
				StringBuilder sb = new StringBuilder(addedGroups+deletedGroups);
				String allGroups = addedGroups+deletedGroups;
				String addedGroupsIds = sb.deleteCharAt(allGroups.length() -1).toString();
				
				String query = "select distinct(ROLE_ID) , b.name FROM GROUPROLES a inner join csrole b on a.role_id = b.dkey " +
                               "WHERE GROUP_ID IN("+addedGroupsIds+")"; //get the role names join csrole
				System.out.println("select query" + query);
			    rs = db.execQuery(query);
			    while (rs.next()){
			    	roleIds.add(rs.getInt("ROLE_ID"));
			    }
			    
			    
			    //Now we have to get all the newAddedRoles only
			    if((addGroups.length > 0 &&! (addedGroups.isEmpty()))){
			     sb = new StringBuilder(addedGroups);
			     addedGroupsIds = sb.deleteCharAt(addedGroups.length() -1).toString();
			     query = "select distinct(ROLE_ID) , b.name FROM GROUPROLES a inner join csrole b on a.role_id = b.dkey " +
                        "WHERE GROUP_ID IN("+addedGroupsIds+")";
			     rs = db.execQuery(query);
				    while (rs.next()){
				    	if(sendRole.getInt("dkey") == rs.getInt("ROLE_ID")){
				    		continue;
				    	}
				    	JSONObject temp = new JSONObject();
						temp.put("dkey", rs.getString("ROLE_ID"));
						temp.put("name", rs.getString("name"));
						temp.put("type", "organization");
						finalArray.put(temp);
						String ReceivingOrgName = "'Ever Team'";
						
							String query2 = "INSERT INTO CTS_SEND_RULES (DKEY , SEND_ORG_ID , SEND_ORG_NAME , SEND_DEPART_ID , SEND_DEPART_NAME , REC_ORG_ID , REC_ORG_NAME ,"
									+ " REC_DEPART_ID , REC_DEPART_NAME  , FLAG_RECEIVE )values( CTS_SEND_RULES_SEQ.NEXTVAL , '1' , "
									+ ReceivingOrgName + " , " + rs.getString("ROLE_ID") + " , '" + rs.getString("name") + "' , " + " 1 , "
									+ ReceivingOrgName + " , '" + sendRole.getString("dkey") + "' , '" + sendRole.getString("name")
									+ "' , 0 )";
							System.out.println("Insert Group roles to role " + query2);
							stmt2.addBatch(query2);
						}
						
				    }
			    
			}
			
			if(roleIds.size() > 0){
				String sendRoleid = sendRole.getString("dkey");
				String rolesIdString = roleIds.toString().replace("]", "").replace("[", "");
				String delete1 = "delete from CTS_SEND_RULES where send_depart_id = "+sendRoleid+" and rec_depart_id in("+rolesIdString+")" ;
				System.out.println("Delete1" + delete1);
				String delete2 = "delete from CTS_SEND_RULES where send_depart_id in ("+rolesIdString+") and rec_depart_id ="+sendRoleid+"" ;
				System.out.println("Delete2" + delete2);
				stmt3.addBatch(delete1);
				stmt3.executeBatch();
				stmt3.addBatch(delete2);
				stmt3.executeBatch();
			}
			
			
			
			if((addGroups.length > 0 &&! (addedGroups.isEmpty()))){
				stmt2.executeBatch();
			for(int x  = 0 ; x < addedRoles.length() ; x++){
				JSONObject addedRole = addedRoles.getJSONObject(x);
				int dkey = addedRole.getInt("dkey");
				if(roleIds.contains(dkey) || dkey == sendRole.getInt("dkey")){
					continue;
				}else{
					JSONObject temp = new JSONObject();
					temp.put("dkey", addedRole.getString("dkey"));
					temp.put("name", addedRole.getString("name"));
					temp.put("type", "organization");
					finalArray.put(temp);
				}
			}
			}
			
			finalObject.put("data", finalArray);
			finalObject.put("status", "success");
		}catch(Exception e){
			e.printStackTrace();
			finalObject.put("status", "failed");
			finalObject.put("message", e.getStackTrace());
		}finally{
			DBUtil.closeStatement(stmt);
			DBUtil.closeStatement(stmt2);
			DBUtil.closeStatement(stmt3);
			DBUtil.closeRS(rs);
			conn.close();
			conn2.close();
			conn3.close();
			DBUtil.close(db);
			DBUtil.close(db2);
			DBUtil.close(db3);
			
		}
		
		return finalObject;
	}
	
	public static boolean saveSendingRoles(JSONObject obj) throws Exception {

		JSONObject sendRole = obj.getJSONObject("sendRole");
		JSONArray recRoles = obj.getJSONArray("recRoles");
		JSONArray recRoles2 = new JSONArray(); 
		if(obj.has("recRoles2")) {
			if(obj.get("recRoles2").toString().equals("null")) {
				recRoles2 = null;
			}else{
				recRoles2 = obj.getJSONArray("recRoles2");
			}
		}

		String sendRoleId = sendRole.getString("dkey");
		String sendRoleName = sendRole.getString("name");

		String query = "";

		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;
		java.sql.Connection conn = null;
		Statement stmt = null;
		Boolean containSendRole = false;
		try {

			OrganizationSendingRules orgSending = new OrganizationSendingRules();
			orgSending.deleteSendingRules(sendRoleId);
			if(recRoles2 == null) {
				recRoles2 = new JSONArray(); 
			} else {
				SqlTool.execute("CTS", "delete from CTS_SEND_RULES where REC_DEPART_ID = '"+sendRoleId+"'");
			}

			conn = db.getDBConnection();
			stmt = conn.createStatement();

			for (int i = 0; i < recRoles.length(); i++) {

				JSONObject role = recRoles.getJSONObject(i);
				String type = role.getString("type");
				String ReceivingOrgName = null;

				if ("organization".equals(type)) {
					ReceivingOrgName = "'Ever Team'";
				} else {
					ReceivingOrgName = "-1";
				}
				if(sendRoleId.equals(role.getString("dkey"))) {
					containSendRole = true;
				}

				query = "INSERT INTO CTS_SEND_RULES ( SEND_ORG_ID , SEND_ORG_NAME , SEND_DEPART_ID , SEND_DEPART_NAME , REC_ORG_ID , REC_ORG_NAME ,"
						+ " REC_DEPART_ID , REC_DEPART_NAME  , FLAG_RECEIVE )values(  '1' , "
						+ ReceivingOrgName + " , " + sendRoleId + " , '" + sendRoleName + "' , " + " 1 , "
						+ ReceivingOrgName + " , '" + role.getString("dkey") + "' , '" + role.getString("name")
						+ "' , 0 )";

				stmt.addBatch(query);
			}
			
			for (int i = 0; i < recRoles2.length(); i++) {
				JSONObject role = recRoles2.getJSONObject(i);
				if(!sendRoleId.equals(role.getString("dkey")) || !containSendRole) {
					String type = role.getString("type");
					String ReceivingOrgName = null;
					if ("organization".equals(type)) {
						ReceivingOrgName = "'Ever Team'";
					} else {
						ReceivingOrgName = "-1";
					}
					query = "INSERT INTO CTS_SEND_RULES (SEND_ORG_ID , SEND_ORG_NAME , SEND_DEPART_ID , SEND_DEPART_NAME , REC_ORG_ID , REC_ORG_NAME ,"
							+ " REC_DEPART_ID , REC_DEPART_NAME  , FLAG_RECEIVE )values(  '1' , "
							+ ReceivingOrgName + " , " + role.getString("dkey") + " , '" + role.getString("name") + "' , " + " 1 , "
							+ ReceivingOrgName + " , '" + sendRoleId + "' , '" + sendRoleName
							+ "' , 0 )";
					
					stmt.addBatch(query);
				}
			}

			stmt.executeBatch();
			//conn.commit();
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		} finally {
			DBUtil.closeStatement(stmt);
			
			DBUtil.closeRS(res);
			DBUtil.close(db);
			conn.close();

		}
	}
	
	public static boolean saveSendingRoles_old(JSONObject obj) throws Exception {

		JSONObject sendRole = obj.getJSONObject("sendRole");
		JSONArray deleted = obj.getJSONArray("deleted");
		JSONArray added = obj.getJSONArray("added");

		String sendRoleId = sendRole.getString("dkey");
		String sendRoleName = sendRole.getString("name");

		String query = "";

		DBUtil db = new DBUtil("CTS");
		java.sql.Connection conn = null;
		Statement stmt = null;

		try {

			conn = db.getDBConnection();
			stmt = conn.createStatement();
			
			//delete first
			if(deleted.length() > 0)
			{
				String deleteQuery = "DELETE FROM CTS_SEND_RULES WHERE SEND_DEPART_ID = '" + sendRoleId + "' AND REC_DEPART_ID IN " + deleted.toString().replace("]", ")").replace("[", "(").replaceAll("\"", "'");
				stmt.addBatch(deleteQuery);
			}
			
			for (int i = 0; i < added.length(); i++) {

				JSONObject role = added.getJSONObject(i);
				String type = role.getString("type");
				String ReceivingOrgName = null;

				if ("organization".equals(type)) {
					ReceivingOrgName = "'Ever Team'";
				} else {
					ReceivingOrgName = "-1";
				}

				if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
					query = "INSERT INTO CTS_SEND_RULES (SEND_ORG_ID , SEND_ORG_NAME , SEND_DEPART_ID , SEND_DEPART_NAME , REC_ORG_ID , REC_ORG_NAME ,"
							+ " REC_DEPART_ID , REC_DEPART_NAME  , FLAG_RECEIVE )values('1' , "
							+ ReceivingOrgName + " , " + sendRoleId + " , '" + sendRoleName + "' , " + " 1 , "
							+ ReceivingOrgName + " , '" + role.getString("dkey") + "' , '" + role.getString("name")
							+ "' , 0 )";
				}else {
					query = "INSERT INTO CTS_SEND_RULES (DKEY , SEND_ORG_ID , SEND_ORG_NAME , SEND_DEPART_ID , SEND_DEPART_NAME , REC_ORG_ID , REC_ORG_NAME ,"
							+ " REC_DEPART_ID , REC_DEPART_NAME  , FLAG_RECEIVE )values( CTS_SEND_RULES_SEQ.NEXTVAL , '1' , "
							+ ReceivingOrgName + " , " + sendRoleId + " , '" + sendRoleName + "' , " + " 1 , "
							+ ReceivingOrgName + " , '" + role.getString("dkey") + "' , '" + role.getString("name")
							+ "' , 0 )";
				}

				stmt.addBatch(query);
			}

			stmt.executeBatch();
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		} finally {
			DBUtil.closeStatement(stmt);
			DBUtil.close(db);
			conn.close();
			
		}
	}
	
	public static boolean saveUserSearchRoles(JSONObject formObj) throws Exception {

		String userKey = formObj.getString("userKey");
		String userCode = formObj.getString("userCode");

		JSONArray checkedRoles = formObj.getJSONArray("checkedRoles");
		JSONArray allRoles = formObj.getJSONArray("allRoles");
		
		UserSearch userSearch = new UserSearch();
		try {
			for (int i = 0; i < allRoles.length(); i++) {
				JSONObject role = allRoles.getJSONObject(i);
				userSearch.deleteusersearchstructure(role.getString("dkey"), userKey);
			}

			for (int i = 0; i < checkedRoles.length(); i++) {
				JSONObject role = checkedRoles.getJSONObject(i);
				userSearch.inserusersearchstructure(userCode, userKey, role.getString("name"), role.getString("dkey"));
			}

			return true;

		} catch (Exception e) {

			e.printStackTrace();
			return false;

		}
	}
	
	public static boolean savePermissions(JSONObject formObj) throws Exception {

		//JSONObject  info = createUserInfoForCyberSecurity(formObj);
		
		Hashtable ht = new Hashtable<>();

		Record rec = new Record("dPortal", "CSUSERROLES");

		Iterator<String> keys = formObj.keys();

		while (keys.hasNext()) {

			String key = keys.next();
			
			if ("DKEY".equalsIgnoreCase(key) && !"".equals(formObj.get(key))) 
			{
				ht.put("#ukvalue#", formObj.get(key));
			} else {
				String value = String.valueOf(formObj.get(key));
				if(!"CSRFId".equals(key))
				ht.put(key, value);
			}
		}

		rec.addRecord(ht, new UpdateLinksAndFT());
		int res = rec.execute(new UpdateLinksAndFT());

		/*
		if(res > 0 && info != null){
			info.put("NEW_PRIVACY", formObj.getInt("PRIVACY"));
			if (formObj.has("IS_MANAGER"))
				info.put("IS_MANAGER", formObj.getString("IS_MANAGER"));
			else
				info.put("IS_MANAGER", false);
			info.put("USER_NAME" , CurrentESSession.getAttribute("ctsUserFirstNameAr") + " " + CurrentESSession.getAttribute("ctsUserLastNameAr"));
			info.put("USER_CODE", CurrentESSession.getUserCode());
			
			try {
				//CTSMail.sendMailToCyberSecurityForUserPermission(info);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}*/
		if(res >0){
			
			if(formObj.has("DMS_ACCESS"))
			{
				if(formObj.getString("DMS_ACCESS") != null && formObj.getString("DMS_ACCESS").equalsIgnoreCase("true") || formObj.getString("DMS_ACCESS").equalsIgnoreCase("1"))
				{
					addinDMSUSERRole(formObj.getString("DKEY"));
				}else{
					
					removefromDMSUSERRole(formObj.getString("DKEY"));
				}
				
				
			}
			
		}
		return res > 0 ? true : false;
	}

	public static String deleteRoleUser(JSONObject formObj) throws Exception {

		String roleId = formObj.getString("ROLE_ID");
		String selectedUser = formObj.getString("USERDKEY");
		
		try {
		
			long lRoleId = Long.parseLong(roleId);
			RoleAPI rapi = new RoleAPI(lRoleId);
			long lUserId = Long.parseLong(selectedUser);
			UserAPI uapi = new UserAPI(lUserId);

			ObjectList<FolderTransfer> userTransfers = getFolderTransferList(uapi.getUser().getUserCode(),rapi.getRole().getRoleName());
			
			if (userTransfers.size() > 0) {
				return "PENDING";
			}
			
			uapi.removeRole(rapi);

		DBUtil dbUtil = null;
		PreparedStatement preparedStatement = null;
		CTSCService ctscService = null;
			try{
				ctscService = (CTSCService) clsStaticData.getService("ctsc");
				String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
				String schemacts = ctscService.getParam("CTSSCHEMANAME").getValue();
				dbUtil = new DBUtil();
				String sql = "Delete "+schemacts+".CTS_PREFERENCES where USER_NAME=? "
				 		+ " and DEFAULT_DEPARTMENT=(select name from "+schemaportal+".CSROLE where dkey=?)";
				preparedStatement = dbUtil.getConnection().prepareStatement(sql);
				preparedStatement.setString(1, uapi.getUser().getUserCode());
				preparedStatement.setString(2, lRoleId+"");
				 preparedStatement.executeUpdate();
				

			}catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			finally
			{
				
				DBUtil.close(dbUtil);
			}
			return "DONE";

		} catch (Exception e) {
			e.printStackTrace();
			return "ERROR";
		}
	}
	
	public static boolean updateEmployeeInfo(JSONObject formObj) throws Exception {

		Hashtable ht = new Hashtable<>();

		Record rec = new Record("dPortal", "CSUSER");

		Iterator<String> keys = formObj.keys();

		while (keys.hasNext()) {

			String key = keys.next();

			if ("DKEY".equalsIgnoreCase(key) && !"".equals(formObj.get(key))) {
				ht.put("#ukvalue#", formObj.get(key));
			} else {
				String value = String.valueOf(formObj.get(key));
				ht.put(key, value);
			}
		}

		rec.addRecord(ht, new UpdateLinksAndFT());
		int res = rec.execute(new UpdateLinksAndFT());

		return res > 0 ? true : false;
	}

	
	public static boolean transferCorrespondencesToAnotherEmp(JSONObject formObj) throws Exception {

		String selectedUserCode = formObj.getString("selectedUserCode");
		String takenUserCode = formObj.getString("takenUserCode");
		String takenUserKey = formObj.getString("takenUserKey");
		String folderIds = formObj.getString("folderIds").replace("[", "").replace("]", "").replaceAll("\"", "");

		try {

			SqlTool.execute("CTS",
					"UPDATE CTS_TRANSFER " + "SET TRANSFER_TO = '" + takenUserCode + "' , TRANSFER_TO_ID = "
							+ takenUserKey + " WHERE TRANSFER_TO = '" + selectedUserCode + "' AND FOLDER_ID IN ("
							+ folderIds + ") AND TRANSFER_STATUS IN ('Inbox')");

			SqlTool.execute("CTS",
					"UPDATE CTS_TRANSFER " + "SET ACCEPTED_BY = '" + takenUserCode + "' , ACCEPTED_BY_ID = "
							+ takenUserKey + " WHERE ACCEPTED_BY IS NULL AND TRANSFER_TO = '" + selectedUserCode
							+ "' AND FOLDER_ID IN (" + folderIds + ") AND TRANSFER_STATUS IN ('Inbox')");

			SqlTool.execute("CTS",
					"UPDATE CTS_TRANSFER_HISTORY " + "SET TRANSFER_TO = '" + takenUserCode + "'"
							+ " WHERE TRANSFER_TO = '" + selectedUserCode + "' AND FOLDER_ID IN ("
							+ folderIds + ") AND TRANSFER_STATUS IN ('Inbox')");

			SqlTool.execute("CTS",
					"UPDATE CTS_FOLDER_LOCK SET USER_CODE = '" + takenUserCode
							+ "'  WHERE TRANSFER_ID IN (SELECT DKEY FROM CTS_TRANSFER WHERE FOLDER_ID IN ("
							+ folderIds + ") AND TRANSFER_STATUS = 'Inbox') ");

			return true;

		} catch (Exception e) {

			e.printStackTrace();
			return false;
		}
	}
	
	public static String deleteRole(String roleId) throws Exception {

		DBUtil db = null;
		try {
			db = new DBUtil("CTS");

			RoleAPI rapi = new RoleAPI(Integer.parseInt(roleId));

			FolderTransfer folderTransfer = new FolderTransfer();

			Long rId = rapi.getRole().getRoleID();
			
			int haschildDepts = SqlTool.selectOneInteger("CTS", "select count(1) from CTS_ROLE_ORG where PARENT_ROLE = '"+rapi.getRole().getRoleName()+"' ");
			if(haschildDepts>0){
				return "HAVE_CHILDS";
			}else{
			ObjectList<FolderTransfer> structureTransfers = getFolderTransferListByRoleName( rapi.getRole().getRoleName());
			JSONArray emps = getAllUsersByRoleId(roleId);

			if (structureTransfers.size() > 0) {
			
				return "PEDNING";
			
			}else if(emps.length() > 0){
			
				return "ACTIVE_EMPS";
		
			} else {
				
				String sql = "DELETE FROM CTS_ROLE_ORG WHERE ROLE_NAME = '" + rapi.getRole().getRoleName() + "'";				
				db.executeUpdate(sql);
				
				sql = "DELETE FROM  CTS_SEND_RULES where REC_DEPART_ID = '" + rId + "' or SEND_DEPART_ID = '" + rId
						+ "' ";
				db.executeUpdate(sql);

				return "DONE";
			}
		}
		} finally {
			DBUtil.close(db);
		}
	}
	
	public static boolean addUserOnRole(String userKey, String roleKey) throws Exception {

		DBUtil db = null;
		CTSCService ctscService = null;

		try {

			db = new DBUtil();
			
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			
			RoleAPI rapi = new RoleAPI(Long.parseLong(roleKey));
			long l_user = Long.parseLong(userKey);
			
			UserAPI uapi = new UserAPI(l_user);
			uapi.assignRole(rapi);

			// add default privilages when adding new user on CS User Roles table
			String sql = "UPDATE " + schemaportal + ".CSUSERROLES SET ACTIVE = 'true'  , PRIVACY = 1 , STRUC_SENDER='true', "
					+ " VIEW_ATTACHMENT = 'true', IS_MANAGER = 'true', IS_CAN_SEE_SENTALL = 'true', GENERAL_SEARCH_PERMISSION = 'true', "
					+ " WORKFLOW_REJECT = 'true', IS_PRINT_PERMISSION = 'true', IS_CAN_SEE_CLOSEALL = 'true', MANAGECORRESPONDENCE = 'true', "
					+ " WORKFLOW_BOX = 'true', WORKFLOW_ACCEPT = 'true', CREATE_INCOMING = 'true', DMS_ACCESS = 'true', WORKFLOW_END = 'true', "
					+ " WORKFLOW_RETURN = 'true' WHERE USERKEY = "+ userKey + "AND ROLEKEY =" + roleKey;
			
			db.executeUpdate(sql);
			db.commit();
			return true;
		
		} catch (Exception e) {
		
			e.printStackTrace();
			return false;
		
		} finally {
		
			DBUtil.close(db);
		}
	}

	public static String createNewEmp(JSONObject formObj) throws Exception{
			
		String userCode = formObj.getString("UserCodeInput");
		String firstName = formObj.getString("FirstNameArInput");
		String lastName = formObj.getString("LastNameArInput");
		String firstNameEn = formObj.getString("FirstNameEnInput");
		String lastNameEn = formObj.getString("LastNameEnInput");		
		String phoneNum = formObj.getString("PhoneInput");
		String email = formObj.getString("EmailInput");
		String branchId = formObj.getString("BranchInput");
		String active = formObj.getString("ActiveInput");
		String searchAll = "false";
		String accessAll = "false";
		String language = formObj.getString("LanguageInput");
		String password = "cf720b593f28027257849e1c18822433939eefaf6094767f707c6f4e85883f32f240f12c3f17845327e8b2bf710bffcb";
		DBUtil db = null;
		ResultSet res = null;
		
		try {
			
			db = new DBUtil("dPortal");
			
			String checkQuery = "SELECT 1 FROM CSUSER WHERE LOWER(USERCODE) = '" + userCode.toLowerCase() +"' OR LOWER(EMAIL) = '" + email.toLowerCase() + "'" ;
			
			res = db.execQuery(checkQuery);
			
			if(res != null && res.next()){
				
				return "DUPLICATION";
			
			}else{
							
				StringBuilder query = new StringBuilder();
				query.append(" INSERT INTO CSUSER (USERCODE , FIRSTNAME , FIRSTNAME_AR , LASTNAME , LASTNAME_AR , MOBILE , EMAIL , BRANCH_ID , IS_ACTIVE , SEARCH_ALL , ACCESS_ALL, LANGUAGE, FIRSTMENU, STYLESHEET, DCHARSET, USRSTATUS, HOMEPAGE, ONE_INBOX, SHOWHIJRI, PASSWORD, PASSTRANS) ");
				query.append(" VALUES( '" + userCode + "' , N'" + firstNameEn + "' , N'" + firstName + "' , N'" + lastNameEn + "', N'" + lastName + "'" );
				query.append(" , N'" + phoneNum + "' , N'" + email + "' , " +  branchId + " , " + (active.equalsIgnoreCase("true") ? 1 : 0) + ", '" + searchAll + "' , '" + accessAll + "', '" + language + "', 'CTS', 'default.css', 'utf-8', 'VALID', 'home', '1', 'both', '" + password + "', 'S2B.UTF-8;SHA.256;AES.0;B2S.Hex')");
				
				db.executeUpdate(query.toString());
				
				return "DONE";
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		return "ERROR";
	}
	
	private static ObjectList<FolderTransfer> getFolderTransferList(String sUserCode,String rolename) throws Exception {
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		return fct.list("SELECT * FROM " + FolderTransfer.Table.TableName + " WHERE  "+FolderTransfer.Table.TRANSFER_TO+" = '"+sUserCode+"'  and  "+FolderTransfer.Table.TRANSFER_TO_DEPT+" = '"+rolename+"'  and  "+FolderTransfer.Table.TRANSFER_STATUS+" = 'Inbox' ");
	}

	private static ObjectList<FolderTransfer> getFolderTransferListByRoleName(String roleName) throws Exception {
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		return fct.list("SELECT * FROM " + FolderTransfer.Table.TableName + " WHERE  "+FolderTransfer.Table.TRANSFER_TO_DEPT+" = '"+roleName+"' AND   " +FolderTransfer.Table.TRANSFER_STATUS+" = 'Inbox' ");
	}
	private static JSONObject createUserInfoForCyberSecurity(JSONObject formObj) throws Exception {

		JSONObject jsonObject = null;
		
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String schemaDportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();

		if (formObj.getInt("DKEY") > 0 && (formObj.getInt("PRIVACY") > 1
				|| (formObj.has("IS_MANAGER") && (formObj.getString("IS_MANAGER") == "true") || formObj.getString("IS_MANAGER") == "1"))) {

			boolean addOr = false;

			StringBuilder query = new StringBuilder();
			query.append(
					" SELECT U.FIRSTNAME_AR , U.LASTNAME_AR, R.NAME , R.DESCRIPTION_AR ,  UR.PRIVACY , UR.IS_MANAGER  FROM "+schemaDportal+".CSUSERROLES UR ");
			query.append(" INNER JOIN "+schemaDportal+".CSUSER U ON (UR.USERKEY = U.DKEY) ");
			query.append(" INNER JOIN "+schemaDportal+".CSROLE R ON (UR.ROLEKEY = R.DKEY) ");
			query.append(" WHERE UR.DKEY = " + formObj.getInt("DKEY") + " AND ( ");

			if (formObj.getInt("PRIVACY") > 1) {
				query.append(" UR.PRIVACY <  " + formObj.getInt("PRIVACY"));
				addOr = true;
			}

			if (formObj.has("IS_MANAGER") && (formObj.getString("IS_MANAGER") == "true" || formObj.getString("IS_MANAGER") == "1")) {

				if (addOr)
					query.append(" OR ");

				query.append(" (UR.IS_MANAGER  IS NULL OR UR.IS_MANAGER  = 'false' OR UR.IS_MANAGER = '0' ) ");
			}

			query.append(" ) ");

			DBUtil db = null;
			ResultSet rs = null;

			try {

				db = new DBUtil("dPortal");
				rs = db.execQuery(query.toString());

				if (rs != null && rs.next()) {

					jsonObject = new JSONObject();
					jsonObject.put("FIRSTNAME", rs.getString(1));
					jsonObject.put("LASTNAME", rs.getString(2));
					jsonObject.put("ROLE_NAME", rs.getString(3));
					jsonObject.put("ROLE_DESC", rs.getString(4));
					jsonObject.put("OLD_PRIVACY", rs.getString(5));
				}

			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(db);
			}
		}

		return jsonObject;
	}
	
	public static List<TreeViewModel> getEmpStructureOrganizationRootNode(String id, String userId) throws Exception {

		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;

		List<TreeViewModel> list = new ArrayList<TreeViewModel>();
		TreeViewModel node = null;
		PreparedStatement pst = null;
		try {
			
			StringBuilder query = new StringBuilder();
			if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				query.append(" SELECT  RO.DKEY , RO.ROLE_ID, RO.ROLE_NAME , RO.ROLE_ID , RO.PARENT_ROLE , RO.PARENT_ROLE_ID , RO.ROLENAME_AR , ISNULL(RO3.NODES , 0)NODES, ");
				query.append(" ISNULL((select 1 from  cts_user_search us where us.ROLE_NAME = RO.ROLE_NAME and us.user_id = ? ) , 0) isChecked ");
				query.append(" FROM CTS_ROLE_ORG_LAN RO  LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 ");
				query.append(" ON(RO3.ROLE_NAME = RO.ROLE_NAME) WHERE RO.ROLE_NAME = ? ORDER BY RO.ROLE_ID");
			}
			else {
				query.append(" SELECT  RO.DKEY , RO.ROLE_ID, RO.ROLE_NAME , RO.ROLE_ID , RO.PARENT_ROLE , RO.PARENT_ROLE_ID , RO.ROLENAME_AR , NVL(RO3.NODES , 0)NODES, ");
				query.append(" nvl((select 1 from  cts_user_search us where us.ROLE_NAME = RO.ROLE_NAME and us.user_id = ? ) , 0) isChecked ");
				query.append(" FROM CTS_ROLE_ORG_LAN RO  LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 ");
				query.append(" ON(RO3.ROLE_NAME = RO.ROLE_NAME) WHERE RO.ROLE_NAME = ? ORDER BY RO.ROLE_ID");
			}
			
			pst = db.getConnection().prepareStatement(query.toString());
			pst.setString(1, userId);
			pst.setString(2, id);
			
			res = pst.executeQuery();

			while (res.next()) {
				node = new TreeViewModel();
				node.setLazyLoad(true);
				node.setName(res.getString("ROLE_NAME"));
				node.setParent(res.getString("PARENT_ROLE") == null ? "#" : res.getString("PARENT_ROLE"));
				node.setText(res.getString("ROLENAME_AR") + "-" + res.getString("ROLE_NAME"));
				node.setSelectable(true);
				node.setId(res.getString("ROLE_ID"));
				node.setDkey(res.getString("DKEY"));
				node.setChecked(res.getString("isChecked"));

				list.add(node);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closePrepareStatement(pst);
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return list;
	}
	
	public static List<TreeViewModel> getEmpStructureOrganizationTreeNodes(String id, String userId) throws Exception {
		
		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;

		List<TreeViewModel> list = new ArrayList<TreeViewModel>();
		TreeViewModel node = null;

		try {
			
			StringBuilder query = new StringBuilder();
			if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				query.append(" SELECT  RO.DKEY , RO.ROLE_ID, RO.ROLE_NAME , RO.ROLE_ID , RO.PARENT_ROLE , RO.PARENT_ROLE_ID , RO.ROLENAME_AR , ISNULL(RO3.NODES , 0)NODES, ");
				query.append(" ISNULL((select 1 from  cts_user_search us where us.ROLE_NAME = RO.ROLE_NAME and us.user_id = " + userId + ") , 0) isChecked ");
				query.append(" FROM CTS_ROLE_ORG_LAN RO  LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 ");
				query.append(" ON(RO3.ROLE_NAME = RO.ROLE_NAME) WHERE ");
				
				if (id.equals("#") || id.isEmpty())
					query.append(" RO.PARENT_ROLE IS NULL ");
				else
					query.append(" RO.PARENT_ROLE = '" + id + "' ");
	
				query.append(" ORDER BY RO.ROLE_ID ");
			}
			else {
				query.append(" SELECT  RO.DKEY , RO.ROLE_ID, RO.ROLE_NAME , RO.ROLE_ID , RO.PARENT_ROLE , RO.PARENT_ROLE_ID , RO.ROLENAME_AR , NVL(RO3.NODES , 0)NODES, ");
				query.append(" nvl((select 1 from  cts_user_search us where us.ROLE_NAME = RO.ROLE_NAME and us.user_id = " + userId + ") , 0) isChecked ");
				query.append(" FROM CTS_ROLE_ORG_LAN RO  LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 ");
				query.append(" ON(RO3.ROLE_NAME = RO.ROLE_NAME) WHERE ");
				
				if (id.equals("#") || id.isEmpty())
					query.append(" RO.PARENT_ROLE IS NULL ");
				else
					query.append(" RO.PARENT_ROLE = '" + id + "' ");
	
				query.append(" ORDER BY RO.ROLE_ID ");
			}

			res = db.execQuery(query.toString());

			while (res.next()) {
				node = new TreeViewModel();
				node.setLazyLoad(res.getLong("NODES") == 0 ? false : true);
				node.setName(res.getString("ROLE_NAME"));
				node.setParent(res.getString("PARENT_ROLE") == null ? "#" : res.getString("PARENT_ROLE"));
				node.setText(res.getString("ROLENAME_AR") + "-" + res.getString("ROLE_NAME"));
				node.setSelectable(true);
				node.setId(res.getString("ROLE_ID"));
				node.setDkey(res.getString("DKEY"));
				node.setChecked(res.getString("isChecked"));

				list.add(node);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return list;
	}
	
	public static JSONArray getUsersByNationalId(String search)
			throws Exception {
		JSONArray jArray = new JSONArray();
		JSONObject jObj = new JSONObject();

		DBUtil db = null;
		ResultSet res = null;
		try {

			String portalSchema = CurrentESSession.getAttributeString("portalSchema", "");
			String ctsSchema = CurrentESSession.getAttributeString("ctsSchema", "");
			
			StringBuilder query = new StringBuilder();
			query.append(" SELECT distinct U.usercode , U.FIRSTNAME_AR + ' ' + U.LASTNAME_AR AS NAME ");
			query.append(" FROM "+portalSchema+".CSUSER U INNER JOIN "+portalSchema+".CSUSERROLES UR ON(U.DKEY = UR.USERKEY) ");
			query.append(" WHERE U.usercode LIKE N'%"+search+"%' AND UR.ROLEKEY IN ( ");
			query.append(" SELECT R.DKEY FROM "+ctsSchema+".CTS_ROLE_ORG O JOIN "+portalSchema+".CSROLE R ON R.NAME = O.ROLE_NAME ");
			query.append(" START WITH O.ROLE_NAME = (SELECT R.NAME FROM "+ctsSchema+".CTS_ROLE_ORG RO JOIN "+portalSchema+".CSROLE R  ON RO.ROLE_NAME = R.NAME ");
			query.append(" WHERE R.TYPE = 5 CONNECT BY PRIOR RO.PARENT_ROLE = RO.ROLE_NAME ");
			query.append(" START WITH RO.ROLE_NAME = '"+CurrentESSession.getAttributeString("ctsDepartment", "")+"') CONNECT BY PRIOR O.ROLE_NAME = O.PARENT_ROLE) ");
				
			db = new DBUtil("dPortal");
			res = db.execQuery(query.toString());

			while (res.next()) {

				jObj = new org.json.JSONObject();
				jObj.put("id", res.getString("USERCODE"));
				jObj.put("name", res.getString("NAME") + " - " +  res.getString("USERCODE"));

				jArray.put(jObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return jArray;
	}
	
	
	public static boolean isUserManagerOnRole(String userCode , String roleName) throws Exception {
		
		DBUtil db = new DBUtil("dPortal");
		ResultSet res = null;

		boolean result = false;

		try {
			
			StringBuilder query = new StringBuilder();
			query.append(" SELECT UR.IS_PERMISSION_MANAGER AS IS_PERMISSION_MANAGER ");
			query.append(" FROM CSUSERROLES UR WHERE UR.USERKEY = (SELECT U.DKEY FROM CSUSER U WHERE U.USERCODE = '"+userCode+"') ");
			query.append(" AND UR.ROLEKEY = (SELECT R.DKEY FROM CSROLE R WHERE R.NAME = '"+roleName+"') ");
			
			res = db.execQuery(query.toString());
			
			while (res != null && res.next()) {				
				if("true".equalsIgnoreCase(res.getString("IS_PERMISSION_MANAGER")))
					result = true;
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return result;
	}
	
	public static JSONArray getUsersByRoleName(String roleName ,String search)
			throws Exception {
		JSONArray jArray = new JSONArray();
		JSONObject jObj = new JSONObject();

		DBUtil db = null;
		ResultSet res = null;
		try {

			StringBuilder query = new StringBuilder();
			query.append(" SELECT distinct U.DKEY, U.USERCODE ,U.FIRSTNAME_AR + ' ' + U.LASTNAME_AR  AS NAME ");
			query.append("  , UR.STRUC_RECEIVER FROM CSUSER U INNER JOIN CSUSERROLES UR ON (U.DKEY = UR.USERKEY)  WHERE  ");	
			query.append(" (UR.ACTIVE = 'true' OR UR.ACTIVE = '1') AND UR.ROLEKEY = (SELECT R.DKEY FROM CSROLE R WHERE R.NAME = '"+roleName+"') ");
			query.append(" AND (USERCODE LIKE N'%"+search+"%' OR FIRSTNAME_AR LIKE N'%"+search+"%' OR LASTNAME_AR LIKE N'%"+search+"%') ");
			db = new DBUtil("dPortal");
			res = db.execQuery(query.toString());

			while (res.next()) {

				jObj = new org.json.JSONObject();
				//jObj.put("id", res.getString("DKEY") +"," + res.getString("STRUC_RECEIVER"));
				jObj.put("id", res.getString("DKEY") );
				jObj.put("name", res.getString("NAME") + " - " +  res.getString("USERCODE"));
				

				jArray.put(jObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return jArray;
	}
	
	public static JSONArray getUsersRolesByUserId(String userDkey)
			throws Exception {
		JSONArray jArray = new JSONArray();
		JSONObject jObj = new JSONObject();

		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String schemaCTS = ctscService.getParam("CTSSCHEMANAME").getValue();

		DBUtil db = null;
		ResultSet res = null;
		PreparedStatement pst = null;
		try {

			StringBuilder query = new StringBuilder();
			query.append(" SELECT R.CODE , R.DESCRIPTION_AR FROM CSROLE R JOIN CSUSERROLES UR ");
			query.append(" ON (R.DKEY = UR.ROLEKEY) JOIN "+schemaCTS+".CTS_ROLE_ORG ORG ON (ORG.ROLE_NAME = R.NAME) ");
			query.append(" WHERE UR.USERKEY = ? ");
			db = new DBUtil("dPortal");
			pst = db.getConnection().prepareStatement(query.toString());
			pst.setString(1, userDkey);
			res = pst.executeQuery();

			while (res.next()) {

				jObj = new org.json.JSONObject();
				jObj.put("name", res.getString("DESCRIPTION_AR") + " _ " + res.getString("CODE"));

				jArray.put(jObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closePrepareStatement(pst);
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return jArray;
	}
	
	public static String addinDMSUSERRole(String userolerkey) throws Exception{
		
		DBUtil db = null;
		ResultSet res = null;
		
		try {
			
			db = new DBUtil("dPortal");
			
			String checkQuery = "SELECT 1 FROM CSUSERROLES WHERE userkey = (select userkey from csuserroles where dkey=" + userolerkey +") and ROLEKEY= (select dkey from csrole where name='DMS User')" ;
			
			res = db.execQuery(checkQuery);
			
			if(res != null && res.next()){
				return "DONE";
			
			}else{
							
				StringBuilder query = new StringBuilder();
				query.append(" INSERT INTO CSUSERROLES (USERKEY , ROLEKEY , PERM , ACTIVE , SECRECY ) ");
				query.append(" VALUES( (select userkey from csuserroles where dkey=" + userolerkey +")  , (select dkey from csrole where name='DMS User') , 'yes' ,'true','1')" );
				
				db.executeUpdate(query.toString());
				
				return "DONE";
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		return "ERROR";
	}
	
public static String removefromDMSUSERRole(String userolerkey) throws Exception{
		
		DBUtil db = null;
		ResultSet res = null;
		
		try {
			
			db = new DBUtil("dPortal");
			
			String checkQuery = "SELECT 1 FROM CSUSERROLES WHERE userkey = (select userkey from csuserroles where dkey=" + userolerkey +") and (DMS_ACCESS='true' or DMS_ACCESS='1') " ;
			
			res = db.execQuery(checkQuery);
			
			if(res != null && res.next()){
				return "DONE";
			
			}else{
							
				StringBuilder query = new StringBuilder();
				query.append(" delete CSUSERROLES where userkey = (select userkey from csuserroles where dkey=" + userolerkey +") and rolekey=(select dkey from csrole where name='DMS User') ");
				
				db.executeUpdate(query.toString());
				
				return "DONE";
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		return "ERROR";
	}

public static boolean grantAccessToRole(String userId, String roleName) {
	try {
		RoleAPI rapi = new RoleAPI(roleName);
		long roleId = rapi.getRole().getRoleID();
		long l_user = Long.parseLong(userId);
		int hasRole = SqlTool.selectOneInteger("dPortal", "select count(1) from csuserroles where userkey = '"+l_user+"' and rolekey = '"+roleId+"'");
		if(hasRole == 0) {
			UserAPI uapi = new UserAPI(l_user);
			uapi.assignRole(rapi);
		}
	} catch (Exception e) {
		e.printStackTrace();
	}
	return true;
}

public static boolean removeAccessToRole(String userId, String roleName) {
	try {
		RoleAPI rapi = new RoleAPI(roleName);
		long roleId = rapi.getRole().getRoleID();
		long l_user = Long.parseLong(userId);
		
		int hasDmsAcces = SqlTool.selectOneInteger("dPortal", "select count(1) from csuserroles where userkey = '"+l_user+"' and rolekey <> '"+roleId+"' and DMS_ACCESS in ('1','true','TRUE')");
		if(hasDmsAcces == 0) {
			int hasRole = SqlTool.selectOneInteger("dPortal", "select count(1) from csuserroles where userkey = '"+l_user+"' and rolekey = '"+roleId+"'");
			if(hasRole > 0) {
				UserAPI uapi = new UserAPI(l_user);
				uapi.removeRole(rapi);
			}
		}
		
	} catch (Exception e) {
		e.printStackTrace();
	}
	return true;
}
}
