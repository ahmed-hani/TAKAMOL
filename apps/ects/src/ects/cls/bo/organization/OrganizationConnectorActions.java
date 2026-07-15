package ects.cls.bo.organization;

import java.io.BufferedReader;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.text.SimpleDateFormat;
import java.text.DateFormat;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

import com.google.common.base.Strings;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import ects.cls.util.TreeViewModel;
import ects.srv.util.Utility;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.cls.ctsc.objects.CTSGroupDetails;
import es.cls.ctsc.objects.model.CTSBranch;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.ctsc.objects.model.CTSValues;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.license.LicenseService;
import es.cls.license.LicenseService.Module;
import es.cls.services.CTSCService;

public class OrganizationConnectorActions extends BaseDispatcher {

	public void cmd_getorgagnizationtreenodes() throws Exception {

		String id = getParamS("id", "");
		List<TreeViewModel> list = OrganizationBO.getOrganizationNodesTreeById(id);
		Gson gson = new GsonBuilder().serializeNulls().create();
		String result = gson.toJson(list);
		processJson(result);
	}

	public void cmd_getsendingroles() throws Exception {

		String deptId = getParamS("deptId", "");
		String branchId = CurrentESSession.getAttributeString("branch_id", "");
		String subBranchId = CurrentESSession.getAttributeString("sub_branch_id", "");

		List<TreeViewModel> list = OrganizationBO.getSendingRoles(branchId, subBranchId, deptId);
		Gson gson = new GsonBuilder().serializeNulls().create();
		String result = gson.toJson(list);

		processJson(result);
	}

	public void cmd_getreceivingroles() throws Exception {
		String deptId = getParamS("deptId", "");
		String branchId = CurrentESSession.getAttributeString("branch_id", "");
		String subBranchId = CurrentESSession.getAttributeString("sub_branch_id", "");
		List<TreeViewModel> list = OrganizationBO.getReceivingRoles(branchId, subBranchId, deptId);
		Gson gson = new GsonBuilder().serializeNulls().create();
		String result = gson.toJson(list);
		processJson(result);
	}

	public void cmd_getuserearchroles() throws Exception {

		String userId = getParamS("userKey", "");
		String branchId = CurrentESSession.getAttributeString("branch_id", "");
		String subBranchId = CurrentESSession.getAttributeString("sub_branch_id", "");
		List<TreeViewModel> list = OrganizationBO.getUserSearchRoles(branchId, subBranchId, userId);
		Gson gson = new GsonBuilder().serializeNulls().create();
		String result = gson.toJson(list);
		processJson(result);
	}

	public void cmd_inittreenodes() throws Exception {

		String adminType = getParamS("adminType", "");
		String branchId = CurrentESSession.getAttributeString("branch_id", "");
		String subBranchId = CurrentESSession.getAttributeString("sub_branch_id", "");
		String userkey = CurrentESSession.getAttributeString("userkey", "");

		List<TreeViewModel> list = OrganizationBO.initTreeViewNodes(branchId, subBranchId, userkey, adminType, null);
		Gson gson = new GsonBuilder().serializeNulls().create();
		String result = gson.toJson(list);
		processJson(result);
	}

	public void cmd_getorgagnizationtreenodebysearch() throws Exception {

		String adminType = getParamS("adminType", "");
		String search = getParamS("search", "");
		String branchId = CurrentESSession.getAttributeString("branch_id", "");
		String subBranchId = CurrentESSession.getAttributeString("sub_branch_id", "");
		String userkey = CurrentESSession.getAttributeString("userkey", "");

		List<TreeViewModel> list = OrganizationBO.initTreeViewNodes(branchId, subBranchId, userkey, adminType, search);
		Gson gson = new GsonBuilder().serializeNulls().create();
		String result = gson.toJson(list);
		processJson(result);
	}

	public void cmd_getdeptsbybranchandsubbranchid() throws Exception {

		String search = getParamS("search", "");
		String adminType = CurrentESSession.getAttributeString("adminType", "");
		String branchId = CurrentESSession.getAttributeString("branch_id", "");
		String subBranchId = CurrentESSession.getAttributeString("sub_branch_id", "");
		String userkey = CurrentESSession.getAttributeString("userkey", "");
		org.json.JSONArray jArray = OrganizationBO.getAllDeptsByBranchAndSubBranchId(search, branchId, subBranchId,
				adminType, userkey);
		processJsonA(jArray);
	}

	// Take this if not exist
	public void cmd_getusersbybranchid() throws Exception {

		String search = getParamS("search", "");
		String adminType = CurrentESSession.getAttributeString("adminType", "");
		String branchId = CurrentESSession.getAttributeString("branch_id", "");
		String userkey = CurrentESSession.getAttributeString("userkey", "");
		org.json.JSONArray jArray = OrganizationBO.getAllPermisionMAnager(search, branchId, adminType, userkey);
		processJsonA(jArray);
	}

	public void cmd_getusersbybranchidwithoutrole() throws Exception {

		String search = getParamS("search", "");
		String roleId = getParamS("roleId", "");
		String branchId = CurrentESSession.getAttributeString("branch_id", "");
		org.json.JSONArray jArray = OrganizationBO.getAllUsersByBranchIdWithoutRole(search, roleId, branchId);
		processJsonA(jArray);
	}

	public void cmd_getusersbyroleid() throws Exception {

		String roleId = getParamS("roleId", "");
		String search = getParamS("search", "");

		org.json.JSONArray jArray = OrganizationBO.getAllUsersByRoleIdAndSearch(search, roleId);
		processJsonA(jArray);
	}

	// LULU PERMISSION EDITS START
	public void cmd_getusersbyperms() throws Exception {

		String permissionName = getParamS("permissionName", "");

		org.json.JSONArray jArray = OrganizationBO.getAllUsersByPerms(permissionName);
		processJsonA(jArray);
	}

	public void cmd_deletepermissionuser() throws Exception {

		JSONObject formObj = extractJsonObject();
		JSONObject obj = new JSONObject();

		if (formObj != null) {
			obj.put("res", OrganizationBO.deletePermissionUser(formObj));
		} else {
			obj.put("res", "ERROR");
		}

		processJsonO(obj);
	}

	public void cmd_editrole() throws Exception {

		JSONObject formObj = extractJsonObject();

		if (formObj != null) {

			JSONObject roleObj = new JSONObject();
			roleObj.put("DKEY", formObj.getString("ROLE_ID"));
			roleObj.put("DESCRIPTION", formObj.getString("ROLENAME_EN"));
			roleObj.put("DESCRIPTION_AR", formObj.getString("ROLENAME_AR"));
		;
		if (formObj.has("TYPE"))
			 roleObj.put("TYPE", formObj.getString("TYPE"));
//			roleObj.put("CODE", formObj.getString("CODE"));
//			roleObj.put("ROLE_NUMBER", formObj.getString("CODE"));
//			roleObj.put("ROLE_NAME", formObj.getString("CODE"));
			String roleName = SqlTool.selectOneString("dPortal",
					"select name from csrole where dkey = " + Integer.parseInt(formObj.getString("ROLE_ID")));

			JSONObject roleOrgObj = new JSONObject();
			roleOrgObj.put("DKEY", formObj.getString("DKEY"));
			roleOrgObj.put("PARENT_ROLE", SqlTool.selectOneString("dPortal",
					"select name from csrole where dkey = " + Integer.parseInt(formObj.getString("PARENT_ROLE"))));
			roleOrgObj.put("ROLE_NAME", roleName);

			processString(String.valueOf(OrganizationBO.editRole(roleObj, roleOrgObj)));

		} else {

			processString("false");
		}

	}

	public void cmd_addnewrole() throws Exception {

		// String branchId = CurrentESSession.getAttributeString("branch_id", "");
		String subBranchId = CurrentESSession.getAttributeString("sub_branch_id", "");

		JSONObject obj = new JSONObject();

		JSONObject formObj = extractJsonObject();

		if (formObj != null) {

			JSONObject roleObj = new JSONObject();
			String roleName = "";
			String parentRole = formObj.getString("PARENT_ROLE");
			int rolekey = SqlTool.selectOneInteger("dPortal",
					"select top 1 dkey from CSROLE where APPNAME='CTS' order by dkey desc");

			roleName = rolekey + 1 + "";
			int tcount = SqlTool.selectOneInteger("CTS",
					"select count(*)  from CTS_ROLE_ORG where parent_role='" + parentRole + "'");
			String parentCode = SqlTool.selectOneString("dPortal",
					"select code from CSROLE where name='" + parentRole + "'");
			tcount = tcount + 1;
			String code = parentCode + "/" + tcount;
			if (parentCode.equals("58")) {
				code = "" + tcount;
			} else if (parentRole.equals("1308")) {

				code = roleName;
			}

			/*
			 * if(formObj.getString("RoleBranchInput").equals("1")) {
			 * if(formObj.has("ROLE_NAME") && !formObj.getString("ROLE_NAME").isEmpty()) {
			 * roleName = formObj.getString("ROLE_NAME"); }else { Timestamp timestamp = new
			 * Timestamp(System.currentTimeMillis()); roleName = timestamp.getTime()+""; }
			 * }else { roleName = formObj.getString("RoleBranchInput") + "/" +
			 * formObj.getString("ROLE_NAME"); }
			 */

			roleObj.put("NAME", roleName);
			roleObj.put("DESCRIPTION", formObj.getString("ROLENAME_EN"));
			roleObj.put("DESCRIPTION_AR", formObj.getString("ROLENAME_AR"));
			roleObj.put("CODE", code);
			roleObj.put("ROLE_NUMBER", code);
			roleObj.put("ROLE_NAME", code);
			roleObj.put("APPNAME", "CTS");
			roleObj.put("TYPE", "1");
			roleObj.put("BRANCH_ID", formObj.getString("RoleBranchInput"));
			roleObj.put("SUB_BRANCH_ID", subBranchId);
			roleObj.put("FIRSTMENU", "CTSC");

			JSONObject roleOrgObj = new JSONObject();
			roleOrgObj.put("ROLE_NAME", roleName);
			roleOrgObj.put("PARENT_ROLE", formObj.getString("PARENT_ROLE"));
			roleOrgObj.put("ORG_NAME", "Ever Team");
			roleOrgObj.put("IS_DISABLE", "false");

			obj.put("res", OrganizationBO.addNewRole(roleObj, roleOrgObj));

		} else {

			obj.put("res", "ERROR");
		}

		processJsonO(obj);

	}

	public void cmd_savesendingrolesOld() throws Exception {

		JSONObject formObj = extractJsonObject();

		if (formObj != null) {

			processString(String.valueOf(OrganizationBO.saveSendingRoles(formObj)));

		} else {

			processString("false");
		}
	}

	public void cmd_savesendingroles() throws Exception {

		StringBuffer jb = new StringBuffer();
		String line = null;
		BufferedReader reader = params.getReqObj().getReader();

		while ((line = reader.readLine()) != null) {
			jb.append(line);
		}

		JSONObject formObj = new JSONObject(jb.toString());

		boolean result = OrganizationBO.saveSendingRoles(formObj);

		processString(String.valueOf(result));
	}

	public void cmd_saveusersearchroles() throws Exception {

		JSONObject formObj = extractJsonObject();

		if (formObj != null) {

			processString(String.valueOf(OrganizationBO.saveUserSearchRoles(formObj)));

		} else {
			processString("false");
		}
	}

	public void cmd_savepermissions() throws Exception {

		JSONObject formObj = extractJsonObject();

		if (formObj != null) {

			if (formObj.has("STRUC_SENDER")) {
				if (formObj.getString("STRUC_SENDER") != null) {
					formObj.put("STRUC_SENDER", formObj.getString("STRUC_SENDER").equalsIgnoreCase("true")
							|| formObj.getString("STRUC_SENDER").equalsIgnoreCase("1"));
				} else {
					formObj.put("STRUC_SENDER", false);
				}
			} else {
				formObj.put("STRUC_SENDER", false);
			}

			if (formObj.has("STRUC_RECEIVER")) {
				if (formObj.getString("STRUC_RECEIVER") != null) {
					formObj.put("STRUC_RECEIVER", formObj.getString("STRUC_RECEIVER").equalsIgnoreCase("true")
							|| formObj.getString("STRUC_RECEIVER").equalsIgnoreCase("1"));
				} else {
					formObj.put("STRUC_RECEIVER", false);
				}
			} else {
				formObj.put("STRUC_RECEIVER", false);
			}

			JSONObject oldValues = null;
			DBUtil db = null;
			ResultSet res = null;
			StringBuilder changes = new StringBuilder();
			try {

				db = new DBUtil("dPortal");
				String oldQuery = "SELECT * FROM CSUSERROLES WHERE DKEY = " + formObj.getString("DKEY");
				res = db.execQuery(oldQuery);

				oldValues = new JSONObject();
				if (res.next()) {
					String[] cols = { "PRIVACY", "POSITION", "STRUC_RECEIVER", "STRUC_SENDER", "ACTIVE",
							"CREATE_OUTGOING", "IS_SEND_OUTGOING", "IS_PRINT_PERMISSION", "IS_CAN_SEE_SENTALL",
							"IS_CAN_SEE_CLOSEALL", "IS_PERMISSION_MANAGER", "MANAGECORRESPONDENCE",
							"GENERAL_SEARCH_PERMISSION", "WORKFLOW_BOX", "WORKFLOW_END", "WORKFLOW_REJECT",
							"WORKFLOW_ACCEPT", "WORKFLOW_RETURN", "CAN_SEE_DIGITAL_SIGN", "REPORT_VIEW_PERMISSION",
							"IS_MANAGER", "CREATE_INCOMING", "VIEW_ATTACHMENT", "WITHOUT_PRINT_WATERMARK",
							"DMS_ACCESS" };

					for (String col : cols) {
						oldValues.put(col, res.getString(col));
					}
					params.setParam("oldParam", oldValues.toString());
				}
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				DBUtil.closeRS(res);
				DBUtil.close(db);
			}

			processString(String.valueOf(OrganizationBO.savePermissions(formObj)));

			if (formObj.has("DMS_ACCESS")) {
				String userId = SqlTool.selectOneString("dPortal",
						"select USERKEY from CSUSERROLES where dkey = " + formObj.getString("DKEY"));
				if (formObj.getString("DMS_ACCESS").equalsIgnoreCase("1")
						|| formObj.getString("DMS_ACCESS").equalsIgnoreCase("true"))
					OrganizationBO.grantAccessToRole(userId, "DMS User");
				else
					OrganizationBO.removeAccessToRole(userId, "DMS User");
			}

		} else {

			processString("false");
		}
	}

	public void cmd_resetpassword() throws Exception {

		boolean result = true;
		JSONObject formObj = extractJsonObject();

		if (formObj != null) {
			String userId = formObj.getString("user");
			SqlTool.execute("dPortal",
					"update csuser set password = 'cf720b593f28027257849e1c18822433939eefaf6094767f707c6f4e85883f32f240f12c3f17845327e8b2bf710bffcb', homepage='confPassword' where dkey = "
							+ userId);
			processString(String.valueOf(result));

		} else {

			processString(String.valueOf(result));
		}
	}

	public void cmd_deleteroleuser() throws Exception {

		JSONObject formObj = extractJsonObject();
		JSONObject obj = new JSONObject();

		if (formObj != null) {

			obj.put("res", OrganizationBO.deleteRoleUser(formObj));

		} else {
			obj.put("res", "ERROR");
		}

		processJsonO(obj);
	}

//	public void cmd_updateempinfo() throws Exception {
//		JSONObject formObj = extractJsonObject();
//		if (formObj != null) 
//		{
//			processString(String.valueOf(OrganizationBO.updateEmployeeInfo(formObj)));
//		} else {
//			processString("false");
//		}
//	}

	public void cmd_updateempinfo() throws Exception {

		StringBuffer jb = new StringBuffer();
		String line = null;
		BufferedReader reader = params.getReqObj().getReader();

		while ((line = reader.readLine()) != null) {
			jb.append(line);
		}

		JSONObject formObj = new JSONObject(jb.toString());

		boolean res = OrganizationBO.updateEmployeeInfo(formObj);

		if (formObj.has("DMS_ACCESS")) {
			if (formObj.getString("DMS_ACCESS").equalsIgnoreCase("1")
					|| formObj.getString("DMS_ACCESS").equalsIgnoreCase("true"))
				OrganizationBO.grantAccessToRole(formObj.getString("DKEY"), "DMS User");
			else
				OrganizationBO.removeAccessToRole(formObj.getString("DKEY"), "DMS User");
		}
//		ServicesUtil.callAuditTrail("", "", CurrentESSession.getUserCode(), jb.toString(), "OrganizationActions", "UpdateEmpInfo"); 
		processString(String.valueOf(res));
	}

	public void cmd_transactionassignmentto() throws Exception {

		JSONObject formObj = extractJsonObject();

		if (formObj != null) {

			processString(String.valueOf(OrganizationBO.transferCorrespondencesToAnotherEmp(formObj)));
		} else {

			processString("false");
		}
	}

	public void cmd_deleterole() throws Exception {

		String roleId = getParamS("roleId", "");

		String res = OrganizationBO.deleteRole(roleId);
		JSONObject obj = new JSONObject();
		obj.put("res", res);

		processJsonO(obj);
	}

	public void cmd_addnewuseronrolebyid() throws Exception {

		String roleKey = getParamS("roleKey", "");
		String userKey = getParamS("userkey", "");

		boolean res = OrganizationBO.addUserOnRole(userKey, roleKey);

		processString(String.valueOf(res));
	}

	public void cmd_getbrancheslist() throws Exception {
		JSONArray branchesList = new CTSBranch().getBranchList();
		processJsonA(branchesList);
	}

	public void cmd_privacylist() throws Exception {
		processJsonA(CTSValues.getAllPrivacies());
	}

	public void cmd_createnewemp() throws Exception {

		JSONObject formObj = extractJsonObject();
		JSONObject obj = new JSONObject();

		if (formObj != null) {

			obj.put("res", OrganizationBO.createNewEmp(formObj));

		} else {

			obj.put("res", "ERROR");
		}

		processJsonO(obj);
	}

	@Override
	protected Element buildDefaultRootElement() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected String getFMRoot() {
		// TODO Auto-generated method stub
		return null;
	}

	// MKAMAL - Grouping module
	// =================================================================
	public void cmd_getgrouptreenode() throws Exception {
		DBUtil db = null;
		org.json.JSONArray jArray = null;
		ResultSet res = null;
		try {
			db = new DBUtil("CTS");
			jArray = new org.json.JSONArray();
			org.json.JSONObject jObj = new org.json.JSONObject();
			String sUserCode = CurrentESSession.getUserCode();
			String sql = "SELECT * FROM CTS_GROUP WHERE USER_CODE ='" + sUserCode + "' ORDER BY DKEY";
			res = db.execQuery(sql);

			String language = (String) CurrentESSession.getAttribute("language1");
			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("id", res.getString("DKEY"));
				jObj.put("name", res.getString("GROUP_NAME"));
				jObj.put("name_ar", res.getString("GROUP_NAME_AR"));
				jObj.put("name_en", res.getString("GROUP_NAME_EN") != null ? res.getString("GROUP_NAME_EN") : "");
				if (language.equals("EN")) {
					jObj.put("text", res.getString("GROUP_NAME_EN"));
				} else {
					jObj.put("text", res.getString("GROUP_NAME_" + language));
				}
				jArray.put(jObj);
			}
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(res);
		}
		processJsonA(jArray);
	}

	public void cmd_addgroup() throws Exception {

		JSONObject formObj = new JSONObject();
		formObj.put("group_name", params.getRequestParam("group_name", ""));
		formObj.put("group_name_ar", params.getRequestParam("group_name_ar", ""));
		formObj.put("group_name_en", params.getRequestParam("group_name_en", ""));

		if (formObj != null) {

			processString(String.valueOf(OrganizationBO.groupAction(formObj)));

		} else {

			processString("false");
		}
	}

	public void cmd_editgroup() throws Exception {

		JSONObject formObj = extractJsonObject();

		if (formObj != null) {

			processString(String.valueOf(OrganizationBO.groupAction(formObj)));
		} else {

			processString("false");
		}
	}

	public void cmd_deletegroup() throws Exception {
		String groupId = getParamS("groupId", "");
		PreparedStatement pupd1 = null;
		PreparedStatement pupd2 = null;
		DBUtil db = null;
		try {
			db = new DBUtil("CTS");
			org.json.JSONArray jArray = new org.json.JSONArray();
			String sql = "DELETE FROM CTS_GROUP_DETAILS WHERE GROUP_ID = (?)";
			pupd1 = db.getConnection().prepareStatement(sql);
			pupd1.setString(1, groupId);
			pupd1.execute();
			sql = "DELETE FROM CTS_GROUP WHERE DKEY = (?)";
			pupd2 = db.getConnection().prepareStatement(sql);
			pupd2.setString(1, groupId);
			pupd2.execute();
			processJsonA(jArray);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closePrepareStatement(pupd1);
			DBUtil.closePrepareStatement(pupd2);
			DBUtil.close(db);
		}
	}

	public void cmd_saveassigntogroup() throws Exception {

		JSONObject formObj = extractJsonObject();
		JSONObject ret = new JSONObject();

		if (formObj != null) {

			String groupId = formObj.getString("groupId");
			String entityType = formObj.getString("entityType");
			JSONArray selectedEntities = formObj.getJSONArray("selectedEntities");
			try {

				for (int i = 0; i < selectedEntities.length(); i++) {
					new CTSGroupDetails().saveGroupDetails(groupId, entityType, selectedEntities.getString(i));
				}
				ret.put("STATUS", "OK");
			} catch (Exception e) {
				e.printStackTrace();
				ret.put("STATUS", "ERROR");
				ret.put("MESSAGE", e.getMessage());
			}
		} else {

			ret.put("STATUS", "ERROR");
		}
		processJsonO(ret);
	}
	// END - Grouping module
	// =================================================================

	// MKAMAL - Transfer Module
	// =================================================================
	public void cmd_getstructuresforjstreenolazyload() throws Exception {

		JSONObject deptRules = new JSONObject();

		// Get all the sending rules of the current user.
		JSONArray sendingRules = CTSTransferEntity.getAllOrganizationsAndContactsBySendingRules("", "", "", false);

		JSONObject userParentNodes = new JSONObject();
		for (int i = 0; i < sendingRules.length(); i++) {
			JSONObject rule = (JSONObject) sendingRules.get(i);
			String isContact = rule.getString("IsContact");
			String parentId = rule.getString("ParentId");

			if (isContact.equalsIgnoreCase("false")) {
				// Add the department to the departments map.
				deptRules.put(rule.getString("GctId"), rule);
			} else {
				// Populate users under their corresponding department.
				JSONArray userParentNodeElements = userParentNodes.has(parentId)
						? userParentNodes.getJSONArray(parentId)
						: new JSONArray();

				JSONObject obj = new JSONObject();
				obj.put("id", rule.getString("GctId"));
				obj.put("dkey", parentId + "_" + rule.getString("GctId"));
				obj.put("parent", parentId == null ? "#" : parentId);
				obj.put("text", rule.getString("FullNameAr"));
				obj.put("icon", "fa fa-user");
				obj.put("nodes", new JSONArray());
				obj.put("isContact", true);
				obj.put("forGrouping", false);
				userParentNodeElements.put(obj);

				userParentNodes.put(parentId, userParentNodeElements);
			}
		}

		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

		JSONArray nodes = new JSONArray();
		DBUtil dbUtil = null;
		ResultSet rs = null;
		try {
			dbUtil = new DBUtil("CTS");

			// Retrieve all the organization structure
			String sql = "select r.dkey as sender_id, r2.dkey as parent_id, r.description_ar as role_text "
					+ " from cts_role_org ro" + " join " + schema + ".csrole r on ro.role_name = r.name "
					+ " left join " + schema + ".csrole r2 on ro.parent_role = r2.name" + " ORDER BY r.dkey";
			rs = dbUtil.execQuery(sql);

			JSONArray tmpDeptNodes = new JSONArray();
			JSONObject parentNodes = new JSONObject();
			while (rs.next()) {
				JSONObject obj = new JSONObject();

				String deptId = rs.getString("SENDER_ID");
				String parentId = rs.getString("PARENT_ID");

				obj.put("id", deptId);
				obj.put("dkey", deptId);
				obj.put("parent", parentId == null ? "#" : parentId);
				obj.put("text", rs.getString("ROLE_TEXT"));
				obj.put("icon", "fa fa-desktop");
				obj.put("isContact", false);
				obj.put("forGrouping", false);

				// If user has no permission to send to this department, then make it disabled.
				if (!deptRules.has(deptId)) {
					JSONObject state = new JSONObject();
					state.put("disabled", true);

					obj.put("checkable", false);
					obj.put("hideCheckbox", true);
					obj.put("class", "text-muted");
				}

				if (parentId != null) {
					JSONArray parentNodeElements = parentNodes.has(parentId) ? parentNodes.getJSONArray(parentId)
							: new JSONArray();
					parentNodeElements.put(obj);

					parentNodes.put(parentId, parentNodeElements);
				}

				tmpDeptNodes.put(obj);
			}

			// Assign the children nodes of each node
			for (int i = 0; i < tmpDeptNodes.length(); i++) {
				JSONObject tmpNode = tmpDeptNodes.getJSONObject(i);

				JSONArray childrenDeptNodes = parentNodes.has(tmpNode.getString("id"))
						? parentNodes.getJSONArray(tmpNode.getString("id"))
						: new JSONArray();
				JSONArray childrenUserNodes = userParentNodes.has(tmpNode.getString("id"))
						? userParentNodes.getJSONArray(tmpNode.getString("id"))
						: new JSONArray();

				for (int j = 0; j < childrenUserNodes.length(); j++) {
					childrenDeptNodes.put(childrenUserNodes.get(j));
				}

				tmpNode.put("nodes", childrenDeptNodes);
			}

			nodes.put(tmpDeptNodes.get(0));
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}

		processJsonA(nodes);
	}
	// END - Transfer Module ===========================================

	/**
	 * Get the internal structure belonging to the current department starting from
	 * the general department.
	 * 
	 * @throws Exception
	 */
	public void cmd_getinternalstructuresforjstree() throws Exception {

		JSONArray nodes = new JSONArray();
		DBUtil dbUtil = null;
		ResultSet rs = null;
		CTSCService ctscService = null;
		try {
			dbUtil = new DBUtil("CTS");

			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();

			String destDeptType = "5";
			String query = "SELECT  RO.DKEY ROLEORGID, RO.ROLE_NAME ROLE_NAME, r.DESCRIPTION_AR FULL_NAME_AR, r.DKEY as REC_DEPART_ID, RO.PARENT_ROLE PARENT_ROLE"
					+ "  FROM " + schema + ".CTS_ROLE_ORG ro" + " join " + schemaportal
					+ ".csrole r on r.name = ro.role_name "
					// + " WHERE RO.ROLE_NAME LIKE '%" + filter + "%' OR R.DESCRIPTION_AR LIKE '%" +
					// filter + "%'"
					+ " CONNECT BY PRIOR ro.ROLE_NAME = ro.PARENT_ROLE START WITH ro.ROLE_NAME = "
					+ " (select r.name from " + schema + ".cts_role_org ro" + " join " + schemaportal
					+ ".csrole r on ro.role_name = r.name" + " where r.TYPE = " + destDeptType
					+ " CONNECT BY PRIOR ro.PARENT_ROLE= ro.ROLE_NAME START WITH ro.ROLE_NAME = '"
					+ CurrentESSession.getAttributeString(CurrentCTSPreferences.P_DEFAULTDEPARTMENT, "") + "')"
					+ " ORDER BY length(RO.ROLE_NAME) ";

			rs = dbUtil.execQuery(query);

			JSONArray tmpDeptNodes = new JSONArray();
			JSONObject parentNodes = new JSONObject();
			while (rs.next()) {

				JSONObject obj = new JSONObject();

				obj.put("id", rs.getString("ROLE_NAME"));
				obj.put("dkey", rs.getString("REC_DEPART_ID"));
				obj.put("parent", rs.getString("PARENT_ROLE") == null ? "#" : rs.getString("PARENT_ROLE"));
				obj.put("text", rs.getString("FULL_NAME_AR") + " - " + rs.getString("ROLE_NAME"));
				obj.put("icon", "fa fa-desktop");
				obj.put("isContact", false);
				obj.put("forGrouping", false);

				String parentId = rs.getString("PARENT_ROLE");
				if (parentId != null) {
					JSONArray parentNodeElements = parentNodes.has(parentId) ? parentNodes.getJSONArray(parentId)
							: new JSONArray();
					parentNodeElements.put(obj);

					parentNodes.put(parentId, parentNodeElements);
				}

				tmpDeptNodes.put(obj);
			}

			// Assign the children nodes of each node
			for (int i = 0; i < tmpDeptNodes.length(); i++) {
				JSONObject tmpNode = tmpDeptNodes.getJSONObject(i);
				JSONArray childrenDeptNodes = parentNodes.has(tmpNode.getString("id"))
						? parentNodes.getJSONArray(tmpNode.getString("id"))
						: new JSONArray();
				tmpNode.put("nodes", childrenDeptNodes);
			}

			nodes.put(tmpDeptNodes.get(0));
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}

		processJsonA(nodes);
	}

	@SuppressWarnings("deprecation")
	public void cmd_getstructuresforjstree() throws Exception {

		List<TreeViewModel> list = new ArrayList();

		// ===================================================
		String id = getParamS("id", "");
		String privacy = getParamS("privacy", "");
		CTSCService ctscService = null;
		DBUtil dbUtil = null;
		DBUtil dbUtil3 = null;
		ResultSet rs = null;
		ResultSet rs3 = null;
		JSONArray jsonRet = null;
		String department = "";
		String isSender = "";
		String sqlQuery = "";
		String sqlQueryFilter = "";
		String parentRoleId = "";
		String roleId = "";
		String fullNameAr = "";
		String receivingDep = "";
		String isSendAllEmp = "";

		try {
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			department = CurrentCTSPreferences.getUserDepartement();
			dbUtil = new DBUtil();
			jsonRet = new JSONArray();
			org.json.JSONObject object = null;
			org.json.JSONObject object2 = null;
			String deptName = "";
			String deptId = "";
			boolean isEnabled = false;

			isSender = CurrentESSession.getAttributeString("cts_user_is_sender", "false");
			isSendAllEmp = (String) CurrentESSession.getAttribute("cts_send_all_emp");

			if ("true".equals(isSender)) {
				if (CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
					sqlQuery = "SELECT  RO.DKEY ROLEORGID, RO.ROLE_NAME ROLE_NAME, CSR.DESCRIPTION_AR FULL_NAME_AR , RO.PARENT_ROLE PARENT_ROLE , "
							+ " CSR2.DKEY PARENT_ROLE_ID ,  ISNULL(SR.REC_DEPART_ID , CSR.DKEY) REC_DEPART_ID , ISNULL(SR.REC_DEPART_NAME , CSR.NAME) REC_DEPART_NAME , CASE WHEN REC_DEPART_NAME IS NOT NULL THEN  'false' ELSE  'true' END DISABLE "
							+ " ,ISNULL(RO3.NODES , 0) NODES ,CSR.CODE FROM " + ctsSchema
							+ ".CTS_ROLE_ORG RO INNER JOIN " + schema + ".CSROLE CSR ON (RO.ROLE_NAME = CSR.NAME) "
							+ "LEFT JOIN " + schema + ".CSROLE CSR2 ON(RO.PARENT_ROLE = CSR2.NAME) " + "LEFT JOIN "
							+ ctsSchema
							+ ".CTS_SEND_RULES SR ON(SR.REC_DEPART_NAME = CSR.NAME AND SR.SEND_DEPART_NAME = '"
							+ department + "')" + " LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM  "
							+ ctsSchema
							+ ".CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 ON(RO3.ROLE_NAME = RO.ROLE_NAME) ";
				} else {
					sqlQuery = "SELECT  RO.DKEY ROLEORGID, RO.ROLE_NAME ROLE_NAME, CSR.DESCRIPTION_AR FULL_NAME_AR , RO.PARENT_ROLE PARENT_ROLE , "
							+ " CSR2.DKEY PARENT_ROLE_ID ,  NVL(SR.REC_DEPART_ID , CSR.DKEY) REC_DEPART_ID , NVL(SR.REC_DEPART_NAME , CSR.NAME) REC_DEPART_NAME , NVL2(SR.REC_DEPART_NAME, 'false' , 'true') DISABLE "
							+ " ,NVL(RO3.NODES , 0)NODES  FROM " + ctsSchema + ".CTS_ROLE_ORG RO INNER JOIN " + schema
							+ ".CSROLE CSR ON (RO.ROLE_NAME = CSR.NAME) " + "LEFT JOIN " + schema
							+ ".CSROLE CSR2 ON(RO.PARENT_ROLE = CSR2.NAME) " + "LEFT JOIN " + ctsSchema
							+ ".CTS_SEND_RULES SR ON(SR.REC_DEPART_NAME = CSR.NAME AND SR.SEND_DEPART_NAME = '"
							+ department + "')" + " LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM  "
							+ ctsSchema
							+ ".CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 ON(RO3.ROLE_NAME = RO.ROLE_NAME) ";
				}
				if (id != null) {
					if (id.equals("#") || id.isEmpty())
						sqlQuery += " WHERE RO.PARENT_ROLE IS NULL ";
					else
						sqlQuery += " WHERE RO.PARENT_ROLE = '" + id + "'";
				}

				sqlQuery += " ORDER BY REC_DEPART_ID ";

			} else {
				if (Strings.isNullOrEmpty(id)) {
					sqlQuery = "SELECT  RO.DKEY ROLEORGID, RO.ROLE_NAME ROLE_NAME, CSR.DESCRIPTION_AR FULL_NAME_AR , RO.PARENT_ROLE PARENT_ROLE , "
							+ " CSR2.DKEY PARENT_ROLE_ID ,  ISNULL(SR.REC_DEPART_ID , CSR.DKEY) REC_DEPART_ID , ISNULL(SR.REC_DEPART_NAME , CSR.NAME) REC_DEPART_NAME , CASE WHEN REC_DEPART_NAME IS NOT NULL THEN  'false' ELSE  'true' END DISABLE "
							+ " ,ISNULL(RO3.NODES , 0) NODES ,CSR.CODE " + " FROM " + ctsSchema + ".CTS_ROLE_ORG RO "
							+ " INNER JOIN " + schema + ".CSROLE CSR ON (RO.ROLE_NAME = CSR.NAME) " + " LEFT JOIN "
							+ schema + ".CSROLE CSR2 ON(RO.PARENT_ROLE = CSR2.NAME) " + " LEFT JOIN " + ctsSchema
							+ ".CTS_SEND_RULES SR ON(SR.REC_DEPART_NAME = CSR.NAME AND SR.SEND_DEPART_NAME = '"
							+ department + "')" + " LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM  "
							+ ctsSchema
							+ ".CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 ON(RO3.ROLE_NAME = RO.ROLE_NAME) "
							+ " where RO.ROLE_NAME = '" + department + "'";
				}

			}

			rs = dbUtil.execQuery(sqlQuery + sqlQueryFilter);

			while (rs.next()) {

				TreeViewModel node = new TreeViewModel();

				node.setIsContact("false");
				node.setForGrouping("false");
				node.setType("Role");
				node.setStructureReceiver("false");
				node.setStructureSender("false");
				node.setParent(rs.getString("PARENT_ROLE") == null ? "#" : rs.getString("PARENT_ROLE"));

				if (rs.getString("DISABLE").equalsIgnoreCase("true")) {
					node.setDisabledCheck(true);
				} else {
					node.setDisabledCheck(false);
				}

				// Main object
				node.setId(rs.getString("ROLE_NAME"));
				node.setDkey(rs.getString("REC_DEPART_ID"));
				node.setText(rs.getString("FULL_NAME_AR") + " - " + rs.getString("CODE"));
				node.setName(rs.getString("FULL_NAME_AR") + "-" + rs.getString("CODE"));
				//

				node.setIcon("fa fa-desktop");
				node.setChecked(null);
				node.setSelectable(false);
				node.setLazyLoad(rs.getLong("NODES") == 0 ? false : true);

				// if(rs.getString("DISABLE").equalsIgnoreCase("false") || id.equals("#") ||
				// id.isEmpty())
				list.add(node);
			}

			if (isSendAllEmp != null && "true".equals(isSendAllEmp)) {

				if ((!isEnabled && department.equalsIgnoreCase(id)) || jsonRet.length() == 0) {
					isEnabled = true;
					deptName = id;
					if (department.equalsIgnoreCase(id)) {
						deptId = CurrentESSession.getAttributeString("ctsDepartmentID", "");
					} else {
						deptId = " (SELECT DKEY FROM " + schema + ".CSROLE WHERE NAME = '" + deptName + "') ";
					}
				}

				if (isEnabled) {

					dbUtil3 = new DBUtil(ctscService.getDBName());

					String sqlUserRole = " SELECT u.dkey USERKEY, u.USERCODE USERCODE,   u.FIRSTNAME_AR+' '+ u.LASTNAME_AR FULL_NAME_AR,   ur.STRUC_RECEIVER STRUC_RECEIVER,   ur.STRUC_SENDER STRUC_SENDER,   ur.PRIVACY PRIVACY,   ur.ROLEKEY ROLEKEY  , cr.NAME "
							+ " FROM " + schema + ".CSUSERROLES ur, " + schema + ".CSUSER u , " + schema
							+ ".CSROLE  cr WHERE ur.USERKEY = u.dkey and ur.active = 'true' "
							+ " and ur.rolekey = cr.DKEY and ur.rolekey in (select REC_DEPART_ID from (select subtbl.*, csr.DESCRIPTION_AR FULL_NAME_AR, csrP.dkey PARENT_ROLE_ID   "
							+ " from (SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,  SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE "
							+ " FROM " + ctsSchema + ".CTS_SEND_RULES SR INNER JOIN " + ctsSchema
							+ ".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME WHERE SEND_DEPART_NAME IN ('"
							+ deptName + "') "
							+ " AND FLAG_RECEIVE = 0 AND SEND_ORG_ID <> -1 UNION SELECT  SR.DKEY AS ROLEORGID, SR.REC_DEPART_NAME, "
							+ " SR.REC_ORG_ID, SR.REC_DEPART_ID, SR.REC_DEPART_NAME AS PARENT_ROLE FROM " + ctsSchema
							+ ".CTS_SEND_RULES SR WHERE SEND_DEPART_NAME IN ('" + deptName + "')  "
							+ " AND FLAG_RECEIVE = 0 AND SR.REC_ORG_NAME ='-1' AND SEND_ORG_ID <> -1 UNION SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,   "
							+ " SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE FROM " + ctsSchema
							+ ".CTS_SEND_RULES SR INNER JOIN " + ctsSchema
							+ ".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME " + " WHERE RO.ROLE_NAME IN ('"
							+ deptName + "')  AND SEND_ORG_ID <> -1 ) subtbl left join " + schema
							+ ".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , " + schema + ".CSROLE csr  "
							+ "  where csr.DKEY = subtbl.REC_DEPART_ID))  and ur.rolekey = " + deptId
							+ " ORDER BY u.dkey DESC";

					rs3 = dbUtil3.execQuery(sqlUserRole);

					while (rs3.next()) {
						if (rs3.getString("USERCODE") != "admin" && rs3.getString("USERCODE") != "guest") {

							String parentId = rs3.getString("ROLEKEY");
							String uId = rs3.getString("USERKEY");
							Long userPrivacy = rs3.getLong("PRIVACY");

							if (userPrivacy >= Long.parseLong(privacy)) {

								TreeViewModel node = new TreeViewModel();

								node.setIsContact("true");
								node.setForGrouping("false");
								node.setName(rs3.getString("FULL_NAME_AR") + " - " + deptName);
								node.setStructureReceiver(rs3.getString("STRUC_RECEIVER"));
								node.setStructureSender(rs3.getString("STRUC_SENDER"));
								node.setType("User");

								if (!parentId.isEmpty()) {
									id = parentId + "_" + uId;
									node.setId(id);
									node.setDkey(id);

								}

								node.setParent(deptName);
								node.setText(rs3.getString("FULL_NAME_AR") + " - " + deptName);
								node.setIcon("fa fa-user");

								list.add(node);
							}
						}
					}

					isEnabled = false;
					deptId = "";
					deptName = "";
				}
			} else {
				boolean dd = false;
				if (department.equalsIgnoreCase(id) && true == dd) {

					dbUtil3 = new DBUtil(ctscService.getDBName());

					String sqlUserRole = " SELECT u.dkey USERKEY, u.USERCODE USERCODE,   u.FIRSTNAME_AR +' '+ u.LASTNAME_AR FULL_NAME_AR,   ur.STRUC_RECEIVER STRUC_RECEIVER,   ur.STRUC_SENDER STRUC_SENDER,   ur.PRIVACY PRIVACY,   ur.ROLEKEY ROLEKEY "
							+ " FROM " + schema + ".CSUSERROLES ur, " + schema
							+ ".CSUSER u WHERE ur.USERKEY = u.dkey and ur.active = 'true' "
							+ " and ur.rolekey in (select ffr.REC_DEPART_ID from (select subtbl.*, csr.DESCRIPTION_AR FULL_NAME_AR, csrP.dkey PARENT_ROLE_ID   "
							+ " from (SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,  SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE "
							+ " FROM " + ctsSchema + ".CTS_SEND_RULES SR INNER JOIN " + ctsSchema
							+ ".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME WHERE SEND_DEPART_NAME IN ('"
							+ department + "') "
							+ " AND FLAG_RECEIVE = 0 AND SEND_ORG_ID <> -1 UNION SELECT  SR.DKEY AS ROLEORGID, SR.REC_DEPART_NAME, "
							+ " SR.REC_ORG_ID, SR.REC_DEPART_ID, SR.REC_DEPART_NAME AS PARENT_ROLE FROM " + ctsSchema
							+ ".CTS_SEND_RULES SR WHERE SEND_DEPART_NAME IN ('" + department + "')  "
							+ " AND FLAG_RECEIVE = 0 AND SR.REC_ORG_NAME ='-1' AND SEND_ORG_ID <> -1 UNION SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,   "
							+ " SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE FROM " + ctsSchema
							+ ".CTS_SEND_RULES SR INNER JOIN " + ctsSchema
							+ ".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME " + " WHERE RO.ROLE_NAME IN ('"
							+ department + "')  AND SEND_ORG_ID <> -1 ) subtbl left join " + schema
							+ ".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , " + schema + ".CSROLE csr  "
							+ "  where csr.DKEY = subtbl.REC_DEPART_ID) ffr)  and ur.rolekey = "
							+ CurrentESSession.getAttributeString("ctsDepartmentID", "") + " ORDER BY u.dkey DESC ";

					rs3 = dbUtil3.execQuery(sqlUserRole);

					while (rs3.next()) {
						if (rs3.getString("USERCODE") != "admin" && rs3.getString("USERCODE") != "guest") {

							String parentId = rs3.getString("ROLEKEY");
							String uId = rs3.getString("USERKEY");
							Long userPrivacy = rs3.getLong("PRIVACY");

							TreeViewModel node = new TreeViewModel();

							node.setIsContact("true");
							node.setForGrouping("false");
							node.setStructureReceiver(rs3.getString("STRUC_RECEIVER"));
							node.setStructureSender(rs3.getString("STRUC_SENDER"));
//							object2.put("Code", rs3.getString("USERCODE"));
							node.setName(rs3.getString("FULL_NAME_AR") + " - "
									+ CurrentESSession.getAttributeString("ctsDepartment_ar", ""));
							node.setStructureReceiver(rs3.getString("STRUC_RECEIVER"));
							node.setStructureSender(rs3.getString("STRUC_SENDER"));
							node.setType("User");

							if (!parentId.isEmpty()) {
								id = parentId + "_" + uId;
								node.setId(id);
								node.setDkey(id);
							}
							node.setParent(deptName);
							node.setText(rs3.getString("FULL_NAME_AR") + " - "
									+ CurrentESSession.getAttributeString("ctsDepartment_ar", ""));
							node.setIcon("fa fa-user");

							list.add(node);
						}
					}
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(dbUtil);
			DBUtil.close(dbUtil3);
			DBUtil.closeRS(rs);
			DBUtil.closeRS(rs3);
		}

		Gson gson = new GsonBuilder().serializeNulls().create();
		String result = gson.toJson(list);
		processJson(result);
	}

	public void cmd_saveuserfavorite() throws Exception {

		String usercode = CurrentCTSPreferences.getCtsUser();
		String data = getParamS("data", "");

		StringBuilder favoriteNames = new StringBuilder();
		Record rec = new Record("CTS", "CTS_USER_FAVORITE");
		JSONArray jsonData = new JSONArray(data);
		for (int i = 0; i < jsonData.length(); i++) {
			JSONObject obj = jsonData.getJSONObject(i);
			String type = obj.getString("type");
			String id = obj.getString("id");

			Hashtable<String, Object> meta = new Hashtable<String, Object>();
			meta.put("USER_CODE", usercode);
			meta.put("FAVORITE_TYPE", type);
			meta.put("FAVORITE_NAME", id);

			if (favoriteNames.length() > 0) {
				favoriteNames.append(",");
			}
			favoriteNames.append("'" + id + "'");

			rec.addRecord(meta, new UpdateLinksAndFT());
		}

		// Delete duplicate records.
		SqlTool.execute("CTS", "Delete from CTS_USER_FAVORITE where favorite_name in (" + favoriteNames
				+ ") and user_code = '" + usercode + "'");

		rec.execute(new UpdateLinksAndFT());
	}

	public void cmd_removefavorite() throws Exception {

		String data = getParamS("data", "");
		String usercode = CurrentESSession.getAttributeString("ctsUser", "");
		StringBuilder dkeys = new StringBuilder();
		JSONArray jsonData = new JSONArray(data);
		for (int i = 0; i < jsonData.length(); i++) {
			JSONObject obj = jsonData.getJSONObject(i);
			String dkey = obj.getString("dkey");

			if (dkeys.length() > 0) {
				dkeys.append(",");
			}
			dkeys.append(dkey);
		}

		SqlTool.execute("CTS",
				"delete from CTS_USER_FAVORITE where dkey in (" + dkeys + ") and user_code = '" + usercode + "'");
	}

	public void cmd_getuserfavorites() throws Exception {

		DBUtil db = null;
		org.json.JSONArray jArray = null;
		ResultSet res = null;
		try {
			String usercode = CurrentCTSPreferences.getCtsUser();
			db = new DBUtil("CTS");
			jArray = new org.json.JSONArray();

			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

			org.json.JSONObject jObj = new org.json.JSONObject();
			String sql = null;
			String deptId = CurrentESSession.getAttributeString("ctsDepartmentID", "");

			if (CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				sql = "SELECT uf.dkey, CONCAT(u.firstname_ar, u.lastname_ar) as user_desc_ar, CONCAT(u.firstname, u.lastname) as user_desc_en , r.description_ar as role_desc_ar, r.description as role_desc_en, uf.favorite_name "
						+ " FROM cts_user_favorite uf " + " left join " + schema
						+ ".csuser u on uf.favorite_type = 'user' and u.dkey = SUBSTRING(uf.favorite_name,CHARINDEX('_', uf.favorite_name)+1, LEN(uf.favorite_name)) "
						+ "  join " + schema + ".csrole r on uf.favorite_type = 'dept' and r.dkey = uf.favorite_name "
						+ " and r.dkey in (select REC_DEPART_ID from CTS_SEND_RULES where SEND_DEPART_ID=" + deptId
						+ ")" + " where user_code = '" + usercode + "' ORDER BY uf.DKEY";
			} else {
				sql = "SELECT uf.dkey, u.firstname_ar + u.lastname_ar as user_desc_ar,u.firstname + u.lastname as user_desc_en , r.description_ar as role_desc_ar, r.description as role_desc_en, uf.favorite_name "
						+ " FROM cts_user_favorite uf " + " left join " + schema
						+ ".csuser u on uf.favorite_type = 'user' and to_char(u.dkey) = substr(uf.favorite_name,REGEXP_INSTR(uf.favorite_name, '[_]+', 1, 1 ) - LENGTH(uf.favorite_name)) "
						+ " left join " + schema
						+ ".csrole r on uf.favorite_type = 'dept' and to_char(r.dkey) = uf.favorite_name"
						+ " where user_code = '" + usercode + "' ORDER BY uf.DKEY";
			}
			res = db.execQuery(sql);

			String language = (String) CurrentESSession.getAttribute("language1");
			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("dkey", res.getString("FAVORITE_NAME"));
				jObj.put("id", res.getString("DKEY"));

				if (res.getString("USER_DESC_AR") != null && !res.getString("USER_DESC_AR").isEmpty()) {
					jObj.put("text", language.equalsIgnoreCase("ar") ? res.getString("USER_DESC_AR")
							: res.getString("USER_DESC_EN"));
					jObj.put("isContact", true);
				} else {
					jObj.put("text", language.equalsIgnoreCase("ar") ? res.getString("ROLE_DESC_AR")
							: res.getString("ROLE_DESC_EN"));
					jObj.put("isContact", false);
				}
				jObj.put("forGrouping", false);

				jArray.put(jObj);
			}
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		processJsonA(jArray);
	}

	public void cmd_getusergroups() throws Exception {

		DBUtil db = null;
		org.json.JSONArray jArray = null;
		ResultSet res = null;
		try {
			String usercode = CurrentCTSPreferences.getCtsUser();
			db = new DBUtil("CTS");
			jArray = new org.json.JSONArray();

			org.json.JSONObject jObj = new org.json.JSONObject();
			String sql = "SELECT dkey, group_name_en, group_name_ar from cts_group where user_code = '" + usercode + "'";
			res = db.execQuery(sql);

			String language = (String) CurrentESSession.getAttribute("language1");
			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("dkey", res.getString("DKEY"));
				jObj.put("id", res.getString("DKEY"));
				jObj.put("text", language.equalsIgnoreCase("ar") ? res.getString("GROUP_NAME_AR") : res.getString("GROUP_NAME_EN"));
				jObj.put("forGrouping", true);
				jObj.put("isContact", false);

				jArray.put(jObj);
			}
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		processJsonA(jArray);
	}

	public void cmd_getuserdepartments() throws Exception {

		String filter = getParamS("filter", "");
		String userId = getParamS("userId", "");
		DBUtil dbUtil = null;
		ResultSet rs = null;
		CTSCService ctscService = null;
		JSONObject obj = new JSONObject();
		PreparedStatement preparedStatement = null;
		try {

			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();

			dbUtil = new DBUtil();
			String sql = "select r.name from " + schemaportal + ".csuserroles  us join " + schemaportal
					+ ".Csrole   r  on r.DKEY = us.ROLEKEY where  us.USERKEY   =  ? and Us.Privacy >=  ?";
			preparedStatement = dbUtil.getConnection().prepareStatement(sql);
			preparedStatement.setString(1, userId);
			preparedStatement.setString(2, filter);
			rs = preparedStatement.executeQuery();
			// rs = dbUtil.execQuery(sql);
			String roleNames = "";
			int i = 0;
			while (rs.next()) {
				obj = new JSONObject();
				String id = rs.getString("name");

				if (i == 0) {
					roleNames = roleNames + "'" + id + "'";
				} else {
					roleNames = roleNames + ",'" + id + "'";
				}

				i++;
			}
			obj.put("name", roleNames);
			System.err.println("*999* departments: " + sql + " " + roleNames);
		} finally {
			DBUtil.close(dbUtil);
			DBUtil.closeRS(rs);
			DBUtil.closePrepareStatement(preparedStatement);
		}
		processJsonO(obj);

	}

	public void cmd_getempstructureorganizationrootnode() throws Exception {

		String userId = getParamS("userKey", "");
		String id = getParamS("id", "");
		String adminType = CurrentESSession.getAttributeString("adminType", "");

		if (adminType.equalsIgnoreCase(OrganizationBO.SUPER_ADMIN))
			id = "CTS_ROLE";

		List<TreeViewModel> list = OrganizationBO.getEmpStructureOrganizationRootNode(id, userId);
		Gson gson = new GsonBuilder().serializeNulls().create();
		String result = gson.toJson(list);
		processJson(result);
	}

	public void cmd_getempstructureorganizationtreenodes() throws Exception {

		String userId = getParamS("userKey", "");
		String id = getParamS("id", "");
		List<TreeViewModel> list = OrganizationBO.getEmpStructureOrganizationTreeNodes(id, userId);
		Gson gson = new GsonBuilder().serializeNulls().create();
		String result = gson.toJson(list);
		processJson(result);
	}

	public void cmd_getuserbynationalid() throws Exception {

		String search = getParamS("search", "");
		org.json.JSONArray jArray = OrganizationBO.getUsersByNationalId(search);
		processJsonA(jArray);
	}

	public void cmd_isusermanageronrole() throws Exception {

		String selectedRoleName = getParamS("selectedRoleName", "");
		String usercode = CurrentCTSPreferences.getCtsUser();
		JSONObject obj = new JSONObject();
		obj.put("result", OrganizationBO.isUserManagerOnRole(usercode, selectedRoleName));
		processJsonO(obj);

	}

	public void cmd_getuserbyrolename() throws Exception {

		String search = getParamS("search", "");
		String roleName = getParamS("roleName", "");
		org.json.JSONArray jArray = OrganizationBO.getUsersByRoleName(roleName, search);
		processJsonA(jArray);
	}

	public void cmd_getuserroles() throws Exception {

		String userDkey = getParamS("userDkey", "");
		org.json.JSONArray jArray = OrganizationBO.getUsersRolesByUserId(userDkey);
		processJsonA(jArray);
	}

	private JSONObject extractJsonObject() {

		try {
			params.getReqObj().getParameter("group_name");
			StringBuffer jb = new StringBuffer();

			params.getReqObj().getReader().lines().forEach(l -> {
				jb.append(l);
			});

			params.setParam("Parameters", jb.toString());

			JSONObject result = new JSONObject(jb.toString());
			if (result.has("CSRFId"))
				result.remove("CSRFId");
			return result;

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;

	}

	public void cmd_getdepartmentnameandbranchname() throws Exception {

		String toDept = getParamS("toDept", "");

		DBUtil dbUtil = null;
		ResultSet rs = null;
		CTSCService ctscService = null;
		JSONObject obj = new JSONObject();
		String departmentName = "";
		String branchName = "";

		try {

			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			String CTSSCHEMANAME = ctscService.getParam("CTSSCHEMANAME").getValue();
			dbUtil = new DBUtil();
			String sql = "select cr.DESCRIPTION_AR,clb.BRANCH_NAME from " + schemaportal + ".CSROLE cr "
					+ " left join  " + CTSSCHEMANAME + ".CTS_LOOKUP_BRANCH clb on cr.BRANCH_ID=clb.BRANCH_ID"
					+ " where cr.name='" + toDept + "'";

			rs = dbUtil.execQuery(sql);
			String roleNames = "";

			while (rs.next()) {

				departmentName = rs.getString("DESCRIPTION_AR");
				branchName = rs.getString("BRANCH_NAME");

			}

		} finally {
			DBUtil.close(dbUtil);
			DBUtil.closeRS(rs);
		}

		obj.put("departmentName", departmentName);
		obj.put("branchName", branchName);
		processJsonO(obj);

	}

	public void cmd_fetchuserdetails() throws Exception {
		String usercode = getParamS("usercode", "");
		JSONObject obj = new JSONObject();
		DBUtil dbUtil = null;
		ResultSet rs = null;
		String displayname = "";
		String mail = "";
		String mailNickName = "";
		String mobile = "";
		String name = "";

		try {
			/*
			 * Service service = new Service(); HeaderHandlerResolver handlerResolver = new
			 * HeaderHandlerResolver(); service.setHandlerResolver(handlerResolver);
			 * IService port = service.getBasicHttpBindingIService(); UserInfo
			 * userInfo=port.getUserInfoByUserNameForMOE(usercode);
			 * 
			 * /*String displayname=userInfo.getDisplayName().getValue(); String
			 * mail=userInfo.getMail().getValue(); String
			 * mailNickName=userInfo.getMailNickname().getValue(); String
			 * mobile=userInfo.getMobile().getValue(); String
			 * name=userInfo.getName().getValue();
			 */

			dbUtil = new DBUtil();
			String sql = "select * from csuser where USERCODE='" + usercode + "'";
			rs = dbUtil.execQuery(sql);
			while (rs.next()) {
				displayname = rs.getString("USERCODE");
				mail = rs.getString("EMAIL");
				mobile = rs.getString("MOBILE");
				mailNickName = rs.getString("PREFIX");
				// name = rs.getString("");
				// if((displayname!=null && !displayname.isEmpty()) || (name!=null &&
				// !name.isEmpty())){
				if ((displayname != null && !displayname.isEmpty())) {
					String FirstNameEn = "";
					String LastNameEn = "";
					String FirstNameAR = "";
					String LastNameAR = "";
					FirstNameEn = rs.getString("FIRSTNAME");
					LastNameEn = rs.getString("LASTNAME");
					FirstNameAR = rs.getString("FIRSTNAME_AR");
					LastNameAR = rs.getString("LASTNAME_AR");
					/*
					 * if(displayname!=null && !displayname.isEmpty()){ FirstNameEn =
					 * displayname.substring(0, displayname.indexOf(' ')); LastNameEn =
					 * displayname.substring(displayname.indexOf(' ') + 1); }
					 */

					/*
					 * if(name!=null && !name.isEmpty()){
					 * 
					 * FirstNameAR = name.substring(0, name.indexOf(' ')); LastNameAR =
					 * name.substring(name.indexOf(' ') + 1); }
					 */
					obj.put("FirstNameEn", FirstNameEn);
					obj.put("LastNameEn", LastNameEn);
					obj.put("FirstNameAR", FirstNameAR);
					obj.put("LastNameAR", LastNameAR);
					obj.put("mail", mail);
					obj.put("mailNickName", mailNickName);
					obj.put("mobile", mobile);
					obj.put("done", "true");
				} else {
					obj.put("done", "false");
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			obj.put("done", "error");
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}

		processJsonO(obj);
	}

	public void cmd_getdeptpermissionmangers() throws Exception {

		String roleId = getParamS("roleId", "");

		DBUtil db = null;
		org.json.JSONArray jArray = null;
		ResultSet res = null;
		try {
			db = new DBUtil("CTS");
			jArray = new org.json.JSONArray();
			org.json.JSONObject jObj = new org.json.JSONObject();
			String sUserCode = CurrentESSession.getUserCode();
			String portalSchema = CurrentESSession.getAttributeString("portalSchema", "");

			String sql = "select cu.FIRSTNAME,cu.LASTNAME,cu.FIRSTNAME_AR,cu.LASTNAME_AR,cu.USERCODE,cu.DKEY,cu.EMAIL,cu.MOBILE from "
					+ portalSchema + ".CSUSERROLES cur join " + portalSchema + ".CSUSER cu on cur.USERKEY=cu.DKEY "
					+ " where  cur.ROLEKEY=" + roleId + " and cur.IS_PERMISSION_MANAGER='true'";
			res = db.execQuery(sql);

			String language = (String) CurrentESSession.getAttribute("language1");
			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("id", res.getString("DKEY"));
				jObj.put("userCode", res.getString("USERCODE"));
				jObj.put("EMAIL", res.getString("EMAIL"));
				jObj.put("MOBILE", res.getString("MOBILE"));
				if (language.equals("EN")) {
					jObj.put("name", res.getString("FIRSTNAME") + " " + res.getString("LASTNAME"));
				} else {
					jObj.put("name", res.getString("FIRSTNAME_AR") + " " + res.getString("LASTNAME_AR"));
				}
				jArray.put(jObj);
			}
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(res);
		}
		processJsonA(jArray);
	}

	public void cmd_getnbctsactiveusers() throws Exception {
		String canUseCTS = "true";
		JSONObject obj = new JSONObject();
		List<Module> modules = LicenseService.getInstance().getOtherLicenses();
		Module ctsModule = null;
		for (Module module : modules) {
			if (module.getName().equalsIgnoreCase("CTS")) {
				ctsModule = module;
				break;
			}
		}
		System.out.println("ctsModule === " + ctsModule);
		if (ctsModule == null) {
			canUseCTS = "moduleLic";
		} else {
			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schemaCTS = ctscService.getParam("CTSSCHEMANAME").getValue();
			String ctsSchema = clsStaticData.getServiceParamValue("CTSC", "CTSSCHEMANAME", "");
			int nbUsers = ctsModule.getNbUsers();
			int activeNbUsers = SqlTool.selectOneInteger("dPortal", "select count(distinct u.dkey) "
					+ " from csuser u join csuserroles ur on ur.userkey = u.dkey "
					+ " join csrole r on ur.rolekey = r.dkey "
					+ " where ur.active = 'true' and u.usercode not in ('admin', 'guest', 'anonymous', 'da', 'dc', 'dr','et') "
					+ " and r.name in (select ROLE_NAME from " + ctsSchema + ".CTS_ROLE_ORG)");
			System.out.println("activeNbUsers === " + activeNbUsers + " / nbUsers === " + nbUsers);
			if (activeNbUsers > nbUsers) {
				canUseCTS = "usersLic-" + nbUsers;
			}
		}
		obj.put("value", canUseCTS);
		processJsonO(obj);
	}

	public void cmd_sendtestsmsincoming() throws Exception {

		Utility ut = new Utility();
		String smsText = clsStaticData.transKeyWord("SMSINCOMING", "AR");
		smsText = smsText.replaceAll("<reference_number>", "3383-32-3232");

		JSONObject obj = new JSONObject();
		ut.sendSMS(smsText, "581416341");
		obj.put("Done", "true");
		processJsonO(obj);
	}

	public void cmd_sendtestsmsoutgoing() throws Exception {

		Utility ut = new Utility();
		String smsText = clsStaticData.transKeyWord("SMSOutgoingText", "AR");
		smsText = smsText.replaceAll("<reference_number>", "44-58-1443");
		smsText = smsText.replaceAll("<outgoing_number>", "43434");
		smsText = smsText.replaceAll("<transfer_to_dept>",
				clsStaticData.transKeyWord("DecisionApprovByGmAndSendToHr", "AR"));

		JSONObject obj = new JSONObject();
		ut.sendSMS(smsText, "581416341");
		obj.put("Done", "true");
		processJsonO(obj);
	}

// Take this if not exist
	public void SavePermessionsInTheNewCommentsTable(String Comments, String userDkey, String privacy,
			String RECEIVE_DEPT, String action) {
		DBUtil db = null;
		org.json.JSONArray jArray = null;
		ArrayList<String> departments = new ArrayList<String>();
		ResultSet res = null;
		int dkey = 0;
		int result = 0;
		String insertQuery = "";

		try {

			db = new DBUtil("CTS");
			DateFormat dateFormatNeeded = new SimpleDateFormat("dd/MM/yyyy");
			String date = dateFormatNeeded.format(new Date());
			insertQuery = "insert into CTS_AUDIT_COMMENTS_NEW (comments , userroledkey , token , action_date , privacy , RECEIVE_DEPT,DEPARTMENT,action,privacy_reason) "
					+ "values ('" + Comments + "' , '" + userDkey + "', '"
					+ CurrentESSession.getAttributeString("ctsUserId", "") + "', '" + date + "', '" + privacy + "', '"
					+ RECEIVE_DEPT + "', '" + CurrentESSession.getAttributeString("ctsDepartment", "") + "','" + action
					+ "',' ')";
			System.out.println(insertQuery);
			db.executeUpdate(insertQuery);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

	}

	public static String getPermissionChangeComment(String comments, JSONObject oldValues) {
		DBUtil db = null;
		ResultSet res = null;
		StringBuilder changes = new StringBuilder();

		try {
			// 1) Extract JSON from Parameters string
			int start = comments.indexOf("{", comments.indexOf("Parameters="));
			String jsonPart = comments.substring(start);
			JSONObject newValues = new JSONObject(jsonPart);

			// 3) Compare old vs new values
			Iterator<String> keys = newValues.keys();
			while (keys.hasNext()) {
				String key = keys.next();
				String newVal = newValues.getString(key);
				String oldVal = oldValues.optString(key, "");
				
				// Privacy special case
				if (key.equals("PRIVACY") && !oldVal.equals(newVal)) {
					changes.append("PRIVACY = ").append(newVal).append(" , ");
					continue;
				}
				if (key.equals("POSITION") && !oldVal.equals(newVal)) {
					changes.append("POSITION = ").append(newVal).append(" , ");
					continue;
				}

				boolean newBool = newVal.equalsIgnoreCase("true");
				boolean oldBool = oldVal.equalsIgnoreCase("true");
				
				if (oldBool && !newBool) {
					changes.append(key).append(" = 0 , ");
				}

				if (!oldBool && newBool) {
					changes.append(key).append(" = 1 , ");
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		// Remove trailing comma and space
		System.out.print(changes);
		return changes.toString().replaceAll(", $", "");
	}
	
	public void cmd_getallsubrolesbyparentrolename() throws Exception {
		String DepartmentID = getParamS("ctsDepartmentID", "");

		JSONArray jar = new JSONArray();
		DBUtil dbUtil3 = null;
		ResultSet rs = null;
		CTSCService ctscService = null;

		try {

			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String DportalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

			dbUtil3 = new DBUtil();

			
			String sql =
				    ";WITH RoleHierarchy AS ( " +
				    "   SELECT o.role_name, o.parent_role " +
				    "   FROM " + ctsSchema + ".CTS_ROLE_ORG o " +
				    "   WHERE o.role_name = '" + DepartmentID + "' " +

				    "   UNION ALL " +

				    "   SELECT o.role_name, o.parent_role " +
				    "   FROM " + ctsSchema + ".CTS_ROLE_ORG o " +
				    "   INNER JOIN RoleHierarchy rh ON o.parent_role = rh.role_name " +
				    ") " +
				    "SELECT r.DKEY AS DKEY " +
				    "FROM RoleHierarchy rh " +
				    "JOIN " + DportalSchema + ".CSROLE r ON r.name = rh.role_name";

			
			rs = dbUtil3.execQuery(sql);
			while (rs.next()) {
				JSONObject obj = new JSONObject();
				String id = rs.getString("DKEY");
				obj.put("id", id);
				jar.put(obj);
			}
		} finally {
			DBUtil.close(dbUtil3);
			DBUtil.closeRS(rs);
		}
		processJsonA(jar);
	}

}
