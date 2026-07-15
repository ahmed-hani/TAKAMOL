package es.cls.adminc;

import java.io.BufferedReader;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.simple.parser.JSONParser;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import es.cls.constants.CtsStaticData;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.MultiValue;
import es.cls.core.tools.SqlTool;
import es.cls.coreext.definitions.DBObject;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.CTSConnectorActions;
import es.cls.ctsc.objects.CTSGroupDetails;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.RoleOrg;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.TransferHistory;
import es.cls.ctsc.objects.lock.LockManager;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.ctsc.organization.UserSearch;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.services.CTSCService;
import es.cls.tree.JsTreeModel;


/**
 * Used to add all admin related functions here related to CTSC module. 
 * @author Farhan
 *
 */
public class PSDAdminConnectorActions extends CTSConnectorActions {

	public PSDAdminConnectorActions() {
		super();
	}

	public boolean executeTask(clsParams params) {
		boolean bret = false;
		this.params = params;
		String sCmd = getParamS("C", null);
		try {
			if (sCmd == null || sCmd.length() == 0) {
				processError("no command was passed to dispatcher. add a C parameter");
			} else {
				if (CurrentESSession.isGuestUser()) {
					throw new ESException("AuthenticationFailed", null);
				}
			}
			clsStaticData.tra.debug(">> MOMRAAdminExecute Executing " + "cmd_" + sCmd.toLowerCase());
//			Method mMeth = getClass().getDeclaredMethod("cmd_" + sCmd.toLowerCase());
			Method mMeth = getClass().getMethod("cmd_" + sCmd.toLowerCase(), (Class[]) null);
			mMeth.invoke(this, (Object[]) null);
			bret = true;

		} catch (NoSuchMethodException nsme) {
			// unknown command
			processError("The '" + sCmd + "' action is not defined yet");

		} catch (SecurityException se) {
			// command unaccessible (should not happen since we have all rights
			// on this class)
			processError("The '" + sCmd + "' action is not available");

		} catch (IllegalAccessException iae) {
			// illegal access to command (should not happen)
			processError("The '" + sCmd + "' action is unaccessible");

		} catch (IllegalArgumentException iae) {
			// my mistake in that case
			processError("The developper made a mistake in his coding");

		} catch (InvocationTargetException ite) {
			// command generated an exception
			Throwable e = ite.getTargetException();
			String sEMessage = "";

			e.printStackTrace();

			sEMessage = e.getMessage();
			if (sEMessage == null || sEMessage.length() == 0) {
				sEMessage = clsStaticData.transKeyWord("UnkownError", CurrentESSession.getPreferedUserLanguage());
			}

			processError(sEMessage);
		} catch (Exception e) {
			processError(e.getMessage());
		}
		if (getResponseType() == ResponseType.none) {
			clsStaticData.tra.warn(
					"Command " + sCmd + " in Service " + getClass().getName() + " did not return anything to client");
		}
		return bret;
	}

	/**
	 * Populate list of groups via Groups Management link in Administration menu
	 * 
	 * @throws Exception
	 */
	public void cmd_getgrouptreenode() throws Exception {
		DBUtil db = null;
		org.json.JSONArray jArray = null;
		ResultSet res = null;
		try {
			db = new DBUtil("CTS");
			jArray = new org.json.JSONArray();
			org.json.JSONObject jObj = new org.json.JSONObject();
			String sql = "SELECT * FROM CTS_GROUP ORDER BY DKEY";
			res = db.execQuery(sql);
			jObj.put("id", "0");
			jObj.put("parent", "#");
			jObj.put("text", "Groups");
			jObj.put("icon", "apps/ctsc/images/Resources/folderTree.png");

			jArray.put(jObj);

			String language = (String) CurrentESSession.getAttribute("language");
			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("id", res.getString("DKEY"));
				jObj.put("parent", "0");
				if (language.equals("EN")) {
					jObj.put("text", res.getString("GROUP_NAME"));
				} else {
					jObj.put("text", res.getString("GROUP_NAME_" + language));
				}
				jObj.put("icon", "apps/ctsc/images/Resources/folderTree.png");
				jArray.put(jObj);
			}
		} finally {
			db.close();
			DBUtil.closeRS(res);
		}
		processJsonA(jArray);
	}

	/**
	 * Used to add structure/user via Groups Management link in Administration menu
	 * 
	 * @throws Exception
	 */
	public void cmd_saveentitiestogroup() throws Exception {
		org.json.JSONObject ret = new org.json.JSONObject();
		String groupId = getParamS("groupId", "");
		String entityType = getParamS("entityType", "");
		String selectedEntities = getParamS("selectedEntities", "");
		try {
			String[] entities = selectedEntities.split(",");
			for (int i = 0; i < entities.length; i++) {
				new CTSGroupDetails().saveGroupDetails(groupId, entityType, entities[i]);
			}
			ret.put("STATUS", "OK");
		} catch (Exception e) {
			e.printStackTrace();
			ret.put("STATUS", "ERROR");
			ret.put("MESSAGE", e.getMessage());
		}
		processJsonO(ret);
	}

	/**
	 * Used to lock/unlock specific transfer in Lock Management under Administration
	 * menu
	 * 
	 * @throws Exception
	 */
	public void cmd_lockunlocktransfer() throws Exception {
		try {
			String token = getParamS("token", "");
			String transferId = getParamS("transferId", "");
			String lockTransfer = getParamS("lockTransfer", "");
			String lockedBy = getParamS("lockedBy", "");
			String delegatedUserGctId = getParamS("delegatedUserGctId", "");
			String documentId = getParamS("documentId", "");

			Transfer transfer = new Transfer(transferId);
			LockManager.get().lockCorrespondence(transfer, delegatedUserGctId, lockedBy);

			callAuditTrail(documentId, transferId, "", "", "true".equals(lockTransfer) ? "LOCK" : "UNLOCK",
					"true".equals(lockTransfer) ? "locktransfer" : "unlocktransfer");
			processString("true");
		} catch (Exception e) {
			processString(e.getMessage());
		}
	}

	/**
	 * Used to delete specific records from DB under Administration menu. i.e.
	 * 
	 * 1. Bookmarks 
	 * 2. Attachment Tags 
	 * 3. Reported Problems 
	 * 4. Template Management
	 * 5. External Organization Management 
	 * 6. Group's users under Groups Management
	 * 7. Notification Services
	 * 
	 * @throws Exception
	 */
	public void cmd_admindeleterecord() throws Exception {
		String token = getParamS("token", "");
		MultiValue<Object> Ids = this.params.getParamMultiValue("Ids[]");
		String dbName = getParamS("dbName", "");
		String tableName = getParamS("tableName", "");
		for (Object id : Ids) {
			DBObject db = new DBObject(dbName, tableName, String.valueOf(id), false);
			db.delete();
		}
		processJsonO(new org.json.JSONObject());
	}
	

	/**
	 * To restore selected correspondence from Archived Correspondences screen
	 * 
	 * @throws Exception
	 */
	public void cmd_restorecorrespondences() throws Exception {
		String token = getParamS("token", "");
		MultiValue<Object> Ids = this.params.getParamMultiValue("Ids[]");
		for (Object id : Ids) {
			TransferHistory transferHistory = new TransferHistory(String.valueOf(id));
			String transferId = transferHistory.getStringAttribute("TRANSFER_ID", "");
			String folderId = transferHistory.getStringAttribute("FOLDER_ID", "");
			Transfer transfer = new Transfer(transferId);
			String sql = "select TRANSFER_STATUS FROM CTS_TRANSFER_HISTORY WHERE TRANSFER_STATUS!='Closed' and TRANSFER_ID="
					+ transferId + " and " + "FOLDER_ID" + "=" + folderId + " order by " + "DKEY" + " desc";
			String prevStatus = SqlTool.selectFirstColumnToString("CTS", sql, "");
			transfer.setAttribute("TRANSFER_STATUS", prevStatus);
			transfer.save();
			transferHistory.setAttribute("TRANSFER_STATUS", prevStatus);
			transferHistory.save();
		}
		processJsonO(new org.json.JSONObject());
	}

	/**
	 * Used to load list of organizations in Organization Management under Administration
	 * @throws Exception
	 */
	public void cmd_getorgagnizationtreenode() throws Exception {

		String id = getParamS("id", "");
		String isFilltered = getParamS("isFilltered", "");
		Gson gson = new GsonBuilder().serializeNulls().create();

		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;

		List<JsTreeModel> list = new ArrayList<JsTreeModel>();
		JsTreeModel node = null;

		try {
			String sql = "SELECT RO.ROLE_NAME , RO.ROLE_ID , RO.PARENT_ROLE , RO.PARENT_ROLE_ID , RO.ROLENAME_AR  ,  NVL(RO3.NODES , 0)NODES "
					+ " FROM CTS_ROLE_ORG_LAN RO  LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 "
					+ " ON(RO3.ROLE_NAME = RO.ROLE_NAME) WHERE ";

			if (id.equals("#") || id.isEmpty())
				sql += " RO.PARENT_ROLE IS NULL ";
			else
				sql += " RO.PARENT_ROLE = '" + id + "'";

			sql += " ORDER BY RO.ROLE_ID ";

			res = db.execQuery(sql);
			String language = CurrentESSession.getPreferedUserLanguage();
			while (res.next()) {
				node = new JsTreeModel();
				node.setChildren(res.getLong("NODES") == 0 ? false : true);
				node.setId(res.getString("ROLE_NAME"));
				node.setParent(res.getString("PARENT_ROLE") == null ? "#" : res.getString("PARENT_ROLE"));
				node.setText(res.getString("ROLENAME_AR") + "-" + res.getString("ROLE_NAME"));
				node.setDkey(res.getString("ROLE_ID"));
				node.setIcon("apps/ctsc/images/Resources/organisation.png");
				node.setStructureId(res.getString("ROLE_ID"));

				list.add(node);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			res.close();
			db.close();
		}

		String result = gson.toJson(list);
		processJson(result);
	}

	public void cmd_getorgagnizationtreenodebysearch() throws Exception {

		long index = 0;
		String id = getParamS("id", "");
		Gson gson = new GsonBuilder().serializeNulls().create();

		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;

		List<JsTreeModel> list = new ArrayList<JsTreeModel>();
		JsTreeModel node = null;

		try {

			String sql = " SELECT RO.ROLE_NAME , RO.ROLE_ID , RO.ROLENAME_AR  "
					+ " FROM CTS_ROLE_ORG_LAN RO where RO.ROLE_NAME LIKE '%" + id + "%' OR RO.ROLENAME_AR LIKE '%" + id
					+ "%'";

			res = db.execQuery(sql);
			String language = CurrentESSession.getPreferedUserLanguage();
			while (res.next()) {
				node = new JsTreeModel();
				node.setChildren(false);
				node.setId(res.getString("ROLE_NAME"));
				node.setParent("search");
				node.setText(res.getString("ROLENAME_AR") + "-" + res.getString("ROLE_NAME"));
				node.setDkey(res.getString("ROLE_ID"));
				node.setIcon("apps/ctsc/images/Resources/organisation.png");
				node.setStructureId(res.getString("ROLE_ID"));
				index++;

				list.add(node);
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		String result = gson.toJson(list);
		processJson(result);
	}

	

	public void cmd_getorganizationtreebymanager() throws Exception {
		DBUtil db = new DBUtil("CTS");
		String token = CurrentCTSPreferences.getCtsUser();
		JSONArray jArray = new JSONArray();
		JSONObject jObj = new JSONObject();
		JSONObject jObj1 = new JSONObject();
		ResultSet res = null;
		try {
			String sql = "SELECT * FROM CTS_ROLE_ORG_LAN where manager_name like'%" + token + "%'";
			res = db.execQuery(sql);
			String language = CurrentESSession.getPreferedUserLanguage();

			while (res.next()) {

				String manager_name = res.getString("manager_name");

				jObj = new org.json.JSONObject();
				jObj1 = new org.json.JSONObject();
				jObj1.put("class", "miled");
				jObj1.put("selected", "true");
				jObj.put("id", res.getString("ROLE_NAME"));
				jObj.put("parent", res.getString("PARENT_ROLE") == null ? "#" : res.getString("PARENT_ROLE"));
				jObj.put("text", res.getString("ROLENAME_" + language));
				jObj.put("icon", "apps/ctsc/images/Resources/organisation.png");
				jObj.put("dkey", res.getString("ROLE_ID"));
				jObj.put("structureId", res.getString("DKEY"));
				jObj.put("li_attr", jObj1);
				jObj.put("manager_name", manager_name);

				jArray.put(jObj);

			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		processJsonA(jArray);

	}

	

	/**
	 * Used to display list of organizations in expanded mode [Search Assign
	 * Structure] for (re)assignment
	 * 
	 * @throws Exception
	 */
	public void cmd_getsearchrulestreenode() throws Exception {
		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;
		org.json.JSONArray jArray = new org.json.JSONArray();
		org.json.JSONObject jObj = new org.json.JSONObject();
		org.json.JSONObject jObj1 = new org.json.JSONObject();
		String userId = getParamS("userId", "");
		try {
			StringBuffer sb = new StringBuffer();
			sb.append(
					"SELECT ROLE_NAME , PARENT_ROLE , ROLENAME_EN , ROLENAME_AR, ROLE_ID  , (select 1 from  cts_user_search us where us.role_id = ol.role_id and us.user_id = "
							+ userId + ") isChecked , 'ORGANIZATION'TYPE FROM CTS_ROLE_ORG_LAN OL");

			res = db.execQuery(sb.toString());
			String language = CurrentESSession.getPreferedUserLanguage();
			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj1 = new org.json.JSONObject();
				jObj1.put("selected", "true");
				jObj.put("id", res.getString("ROLE_NAME"));
				jObj.put("parent", res.getString("PARENT_ROLE") == null ? "#" : res.getString("PARENT_ROLE"));
				jObj.put("text", res.getString("ROLENAME_" + language));
				jObj.put("icon", "apps/ctsc/images/Resources/organisation.png");
				jObj.put("type", "organization");
				jObj.put("dkey", res.getString("ROLE_ID"));
				String isChecked = res.getString("isChecked");
				if ("1".equals(isChecked)) {
					jObj.put("state", jObj1);
				}
				jArray.put(jObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		processJsonA(jArray);
	}

	/**
	 * Used to add/remove current user in one/more selected organizations within
	 * Search Assign Structure in Organization Management under Administration
	 * 
	 * @throws Exception
	 */
	public void cmd_saveusersearchstructure() throws Exception {
		String usereRoleObj = getParamS("userRole", "");
		String RoleID = null;
		String RoleName = null;
		String userName = null;
		String userId = null;
		JSONParser jsonParser = new JSONParser();
		org.json.JSONObject ret = new org.json.JSONObject();
		UserSearch userSearch = new UserSearch();
		try {
			org.json.simple.JSONArray jar = (org.json.simple.JSONArray) jsonParser.parse(usereRoleObj.toString());
			for (int i = 0; i < jar.size(); i++) {
				org.json.simple.JSONObject jsonObj = (org.json.simple.JSONObject) jar.get(i);
				RoleName = (String) jsonObj.get("roleName");
				RoleID = (String) jsonObj.get("roleId");
				userName = (String) jsonObj.get("userName");
				userId = (String) jsonObj.get("userId");
				if (i == 0) {
					userSearch.deleteusersearch(userId);
				}
				userSearch.inserusersearchstructure(userName, userId, RoleName, RoleID);
			}
			ret.put("success", "true");
		} catch (Exception e) {
			e.printStackTrace();
			ret.put("success", "false");
			ret.put("ERROR", e.getMessage());
		}
		processJsonO(ret);
	}

	

	/**
	 * Used to add specific role in selected organizations in Organization Management
	 * @throws Exception
	 */
	public void cmd_savetreestructure() throws Exception {
		org.json.JSONObject ret = new org.json.JSONObject();
		DBUtil db = new DBUtil("CTS");
		String parentRole = getParamS("parentRole", "");
		String entityType = getParamS("entityType", "");
		String selectedEntities = getParamS("selectedstructure", "");
		try {
			String[] entities = selectedEntities.split(",");
			String sql = "";
			for (int i = 0; i < entities.length; i++) {
				RoleOrg role = new RoleOrg();
				role.setAttribute("ROLE_NAME", entities[i]);
				role.setAttribute("PARENT_ROLE", parentRole);
				role.setAttribute("IS_DISABLE", "false");
				role.setAttribute("ORG_NAME", "Ever Team");
				role.setAttribute("IS_LEAF", "");
				role.save();
			}
			ret.put("STATUS", "OK");
		} catch (Exception e) {
			e.printStackTrace();
			ret.put("STATUS", "ERROR");
			ret.put("MESSAGE", e.getMessage());
		} finally {
			db.close();
		}
		processJsonO(ret);
	}

	/**
	 * Used to remove specific organization structure in Organization Management
	 * under Administration
	 * 
	 * @throws Exception
	 */
	public void cmd_deletestructure() throws Exception {
		String structureId = getParamS("structureId", "");
		String roleID = getParamS("roleID", "");
		DBUtil db = null;
		try {
			db = new DBUtil("CTS");

			long lRoleId = Long.parseLong(structureId);
			RoleAPI rapi = new RoleAPI(Integer.parseInt(roleID));

			FolderTransfer folderTransfer = new FolderTransfer();

			ObjectList<FolderTransfer> structureTransfers = folderTransfer
					.getFolderTransferListByStructure(rapi.getRole().getRoleName());
			if (structureTransfers.size() > 0) {
				org.json.JSONArray jArray = new org.json.JSONArray();
				org.json.JSONObject jObject = new org.json.JSONObject();
				jObject.put("ERROR", "Please complete the pending correspondences before deleting this structure !!");
				jArray.put(jObject);
				processJsonA(jArray);
			} else {
				org.json.JSONArray jArray = new org.json.JSONArray();
				String sql = "DELETE FROM CTS_ROLE_ORG WHERE DKEY = ('" + structureId + "')";
				db.executeUpdate(sql);
				processJsonA(jArray);
			}
		} finally {
			db.close();
		}
	}

	public void cmd_getsingleorgagnizationtreenode() throws Exception {
		String id = getParamS("id", "");
		String isFilltered = getParamS("isFilltered", "");
		String branchId = CurrentESSession.getAttributeString("branch_id", "");
		Gson gson = new GsonBuilder().serializeNulls().create();

		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;

		List<JsTreeModel> list = new ArrayList<JsTreeModel>();
		JsTreeModel node = null;

		try {
			String sql = "SELECT RO.ROLE_NAME , RO.ROLE_ID , RO.PARENT_ROLE , RO.PARENT_ROLE_ID , RO.ROLENAME_AR  ,  NVL(RO3.NODES , 0)NODES "
					+ " FROM CTS_ROLE_ORG_LAN RO  LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 "
					+ " ON(RO3.ROLE_NAME = RO.ROLE_NAME) WHERE ";

			if (id.equals("#") || id.isEmpty())
				sql += " RO.PARENT_ROLE IS NULL ";
			else
				sql += " RO.PARENT_ROLE = '" + id + "' and RO.BRANCH_ID = '" + branchId + "'";

			sql += " ORDER BY RO.ROLE_ID ";

			res = db.execQuery(sql);
			String language = CurrentESSession.getPreferedUserLanguage();
			while (res.next()) {
				node = new JsTreeModel();
				node.setChildren(res.getLong("NODES") == 0 ? false : true);
				node.setId(res.getString("ROLE_NAME"));
				node.setParent(res.getString("PARENT_ROLE") == null ? "#" : res.getString("PARENT_ROLE"));
				node.setText(res.getString("ROLENAME_AR") + "-" + res.getString("ROLE_NAME"));
				node.setDkey(res.getString("ROLE_ID"));
				node.setIcon("apps/ctsc/images/Resources/organisation.png");
				node.setStructureId(res.getString("ROLE_ID"));

				list.add(node);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {

			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		String result = gson.toJson(list);
		processJson(result);
	}

	
	public void cmd_modifyparent() {
		StringBuffer jb = new StringBuffer();
		String line = null;
		JSONObject values = new JSONObject();
		JSONArray arr = new JSONArray();
		try
		{
			
		BufferedReader reader = params.getReqObj().getReader();
		while ((line = reader.readLine()) != null) {
			jb.append(line);
		}
		
		
		JSONObject obj = new JSONObject(jb.toString());
		Hashtable ht = new Hashtable();
		JSONObject formObj =obj.getJSONObject("form");
		Iterator<String> keys = formObj.keys();
		Record rec = new Record("CTS", "CTS_ROLE_ORG");
		StringBuffer sb = new StringBuffer();
		while (keys.hasNext()) {
			String key = keys.next();
			if ("DKEY".equalsIgnoreCase(key)) 
			{
				ht.put("#ukvalue#", formObj.get("DKEY"));
			}
			else if("ROLE_ID".equalsIgnoreCase(key))
			{
				
				RoleAPI role = new RoleAPI(Long.valueOf(formObj.get("ROLE_ID").toString()) );
				ht.put("PARENT_ROLE",role.getRole().getRoleName() );
			}
			else
			{
				
				ht.put(key, formObj.get(key));
			}
		}
		rec.addRecord(ht, new UpdateLinksAndFT());
		rec.execute(new UpdateLinksAndFT());
		processString("true");
		}
		catch(Exception e)
		{
			try {
				processString("false");
			} catch (IOException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		}
		
	}
	
	public void cmd_getallagencyes() throws Exception
	{
		String filter  = getParamS("search", "");
		JSONArray jar  = new JSONArray();
		DBUtil dbUtil = null;
		ResultSet rs = null;
		CTSCService ctscService = null;

		try
		{
			
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
				
			dbUtil = new DBUtil();
				String sql  = "select distinct r.name, r.description from "+schemaportal+".Csrole r join "+schemaportal+".Csrole r2 on"
						+ " r.name = r2.agency_code where r.agency_code = r.name and r.dkey <> r2.dkey  and ( r.description   like '%"+filter+"%'   or  r.name  like '%"+filter+"%')";
				
			rs = dbUtil.execQuery(sql);
			while(rs.next())
			{
				JSONObject obj = new JSONObject();
				String id  = rs.getString("name");
				String name = rs.getString("description");
				obj.put("id", id);
				obj.put("name", name);
					jar.put(obj);
			}
		}
		finally
		{
			DBUtil.close(dbUtil);
			DBUtil.closeRS(rs);
		}
		 processJsonA(jar);
	}
	
	public void cmd_getalldepartmentsinagencyes() throws Exception
	{
		String filter  = getParamS("search", "");
		String  DepartmentID =getParamS("ctsDepartmentID", "") ;   				

		JSONArray jar  = new JSONArray();
		DBUtil dbUtil3 = null;
		ResultSet rs = null;
		CTSCService ctscService = null;

		try
		{
			
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
				
				dbUtil3 = new DBUtil();
        	String sql  = "select distinct r.name, r.description  from "+schema+".CTS_ROLE_ORG o join "+schemaportal+".Csrole r on r.name = o.role_name      start with o.role_name = '"+DepartmentID+"' connect by prior o.role_name = o.parent_role and r.AGENCY_CODE is  not  null ";

			rs = dbUtil3.execQuery(sql);
			while(rs.next())
			{
				JSONObject obj = new JSONObject();
				String id  = rs.getString("name");
				String name = rs.getString("description");
				obj.put("id", id);
				obj.put("name", name);
					jar.put(obj);
			}
		}
		finally
		{
			DBUtil.close(dbUtil3);
			DBUtil.closeRS(rs);
		}
		 processJsonA(jar);
	}
	public void cmd_allpriority() throws Exception
	{
		String search  = getParamS("search", "");
		JSONArray jar  = new JSONArray();
		DBUtil db = null;
		ResultSet rs = null;
		try
		{
			db = new DBUtil("CTS");
			String sql  = "select * from Cts_Transfer_Priority WHERE PRIORITY_NAME_AR LIKE '%"+search+"%' OR DKEY LIKE '%"+search+"%'";
			rs = db.execQuery(sql);
			while(rs.next())
			{
				JSONObject obj = new JSONObject();
				String id  = rs.getString("DKEY");
				String name = rs.getString("PRIORITY_NAME_AR");
				obj.put("id", id);
				obj.put("name", name);
 				jar.put(obj);
			}
		}
		finally
		{
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
		 processJsonA(jar);
	}
	
	public void cmd_externalorganizations() throws Exception
	{
		String search  = getParamS("search", "");
		JSONArray jar  = new JSONArray();
		DBUtil db = null;
		ResultSet rs = null;
		try
		{
			db = new DBUtil("CTS");
			String sql  = "select * from CTS_EXT_ORGANIZATION WHERE ORG_NAME LIKE '%"+search+"%' OR DKEY LIKE '%"+search+"%'";
			rs = db.execQuery(sql);
			while(rs.next())
			{
				JSONObject obj = new JSONObject();
				String id  = rs.getString("DKEY");
				String name = rs.getString("ORG_NAME");
				obj.put("id", id);
				obj.put("name", name);
				obj.put("isExternal", 1);
				jar.put(obj);
			}
		}
		finally
		{
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
		 processJsonA(jar);
	}
	
	public void cmd_reloadmenus() throws Exception
	{
		CtsStaticData.getInstance().reloadMenus();
	}
	
	public void cmd_addressbookinternalstructureswithagencies() throws Exception {
		processJsonA(CTSTransferEntity.getAllOrganizationsWithAgencies(getParamS("search", "")));
	}
	
	public void cmd_addressbookinternalstructureswithuser() throws Exception {
		processJsonA(CTSTransferEntity.getAllOrganizationsWithUser(getParamS("search", ""),getParamS("ctsDepartmentID", "")));
	}
	
	public void cmd_addressbookinternalstructureswithagenciesreports() throws Exception {
		processJsonA(CTSTransferEntity.getAllOrganizationsWithAgenciesReports(getParamS("search", "")));
	}
	
	public void cmd_addressbookallinternalstructuresandcontacts() throws Exception {
		String showContacts = getParamS("showContacts", "");
		processJsonA(CTSTransferEntity.getAllOrganizationsAndContactsBySendingRules(getParamS("search", ""),showContacts));
	}
	
	public void cmd_getuserinfobyid() throws Exception {
		String userId = getParamS("userId", "");
		String deptId = getParamS("deptId", "");
		String branchId = CurrentESSession.getAttributeString("branch_id", "");
		String userCode = getParamS("userCode", "");
		String roleId = getParamS("roleId", "");
		DBUtil db = new DBUtil("dPortal");
		org.json.JSONArray jArray = new org.json.JSONArray();
		org.json.JSONObject jObj = new org.json.JSONObject();
		ResultSet res = null;
		String sql = "";
		try {
			sql = "select * from csuser where usercode like '"+userCode+"' and dkey in 	(select cu.userkey from csuserroles cu , csrole cr where cr.dkey = cu.rolekey and cr.branch_id = '"+branchId+"')";
			res = db.execQuery(sql);
			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("UserCode", res.getString("USERCODE"));
				jObj.put("FirstName", res.getString("FIRSTNAME"));
				jObj.put("LastName", res.getString("LASTNAME"));
				jObj.put("FirstNameAr", res.getString("FIRSTNAME_AR"));
				jObj.put("LastNameAr", res.getString("LASTNAME_AR"));
				jObj.put("Email", res.getString("EMAIL"));
				jObj.put("Phone", res.getString("MOBILE"));
				jObj.put("Fax", res.getString("FAXNBR"));
				jObj.put("Fax", res.getString("FAXNBR"));
				jObj.put("IsManager", res.getString("IS_MANAGER"));
				jObj.put("CntId", res.getString("DKEY"));
				jObj.put("ProfessionId", res.getString("POSITION"));
				jObj.put("InboxType", res.getString("ONE_INBOX"));
				jObj.put("Language", res.getString("LANGUAGE"));
				
				
				if ((res.getString("SEARCH_ALL") == null)
						|| (res.getString("SEARCH_ALL").equalsIgnoreCase("false"))) {
					jObj.put("SEARCH_ALL", false);
				} else {
					jObj.put("SEARCH_ALL", true);
				}
				if ((res.getString("ACCESS_ALL") == null)
						|| (res.getString("ACCESS_ALL").equalsIgnoreCase("false"))) {
					jObj.put("ACCESS_ALL", false);
				} else {
					jObj.put("ACCESS_ALL", true);
				}
				
				if ((res.getString("SHOWHIJRI") == null) || (res.getString("SHOWHIJRI").equalsIgnoreCase("false"))) {
					jObj.put("ShowHijriCalendar", false);
				} else {
					jObj.put("ShowHijriCalendar", true);
				}
				if ((res.getString("SHOWHIJRI") == null) || (res.getString("SHOWHIJRI").equalsIgnoreCase("false"))) {
					jObj.put("ShowGregorianCalendar", true);
				} else {
					jObj.put("ShowGregorianCalendar", false);
				}
				jArray.put(jObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		processJsonA(jArray);
	}
	
	
	public void cmd_updateuserinfo() throws Exception {
		try
		{
			String user = getParamS("user", "");
			org.json.JSONObject jsonObject = new org.json.JSONObject(user);
			org.json.JSONArray jsonArray = jsonObject.getJSONArray("user");
			org.json.JSONObject userObject = jsonArray.getJSONObject(0);
			String userId = (String) userObject.get("CntId");
			Record rec = new Record("dPortal", "CSUSER");
			Hashtable<String,Object> ht  = new Hashtable<String,Object>();
			ht.put("#ukvalue#", userId);
			String FirstName = (String) userObject.get("FirstName");
			String LastName = (String) userObject.get("LastName");
			String FirstNameAr = (String) userObject.get("FirstNameAr");
			String LastNameAr = (String) userObject.get("LastNameAr");
			String Email = (String) userObject.get("Email");
			String Phone = (String) userObject.get("Phone");
			String ACCESS_ALL = String.valueOf(userObject.get("ACCESS_ALL"));
			String SEARCH_ALL = String.valueOf(userObject.get("SEARCH_ALL"));
			ht.put("FIRSTNAME", FirstName);
			ht.put("LASTNAME", LastName);
			ht.put("FIRSTNAME_AR", FirstNameAr);
			ht.put("LASTNAME_AR", LastNameAr);
			ht.put("EMAIL", Email);
			ht.put("ACCESS_ALL", ACCESS_ALL);
			ht.put("SEARCH_ALL",SEARCH_ALL);
			ht.put("PHONENBR", Phone);
			
			rec.addRecord(ht, new UpdateLinksAndFT());
			rec.execute(new UpdateLinksAndFT());
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		
		org.json.JSONArray jArray = new org.json.JSONArray();
		processJsonA(jArray);

	}
	
	public void cmd_savepermissions()throws Exception
	{
	   StringBuffer jb = new StringBuffer();
	   String line = null;
	   JSONObject values = new JSONObject();  
	   JSONArray arr = new JSONArray();
	   BufferedReader reader = params.getReqObj().getReader();
	    while ((line = reader.readLine()) != null)
	    {
	    	jb.append(line);
	    }
       JSONObject obj = new JSONObject(jb.toString());
	   Hashtable ht = new Hashtable();
	   JSONObject formObj = obj.getJSONObject("form");
			Iterator<String> keys = formObj.keys();
			Record rec = new Record("dPortal", "CSUSERROLES");
			StringBuffer sb = new StringBuffer();
			while (keys.hasNext()) {
				String key = keys.next();
				if ("folderId".equalsIgnoreCase(key)) 
				{
					if(!"0".equals(formObj.get(key)))
					{
						ht.put("#ukvalue#", formObj.get(key));
					}
				} 
				else {
					if (!formObj.isNull(key)) {
							ht.put(key, formObj.get(key));
					}

				}
			}
			rec.addRecord(ht, new UpdateLinksAndFT());
			rec.execute(new UpdateLinksAndFT());
	   
		callAuditTrail((String)ht.get("folderId"), "", (String)ht.get("REFERENCE_NUMBER"), "", "SEND", "registerdocument");
		arr.put(values);
		processJsonA(arr);
	}

	

}
