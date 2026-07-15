package ects.cls.bo.permission;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Vector;

import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

import ects.cls.bo.home.HomeBO;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.UserDelegation;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.ctsc.utilities.PSDUtils;

public class PermissionConnectorActions extends BaseDispatcher {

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

	public void cmd_savepermission() throws Exception {
		String permissionName = getParamS("PERMISSION_NAME", "");
		String privacy = getParamS("PRIVACY", "");
		String secrecy = getParamS("SECRECY", "");
		String strucReceiver = getParamS("STRUC_RECEIVER", "");
		String strucSender = getParamS("STRUC_SENDER", "");
		String active = getParamS("ACTIVE", "");
		String isManager = getParamS("IS_MANAGER", "");
		String isPermissionsManager = getParamS("IS_PERMISSION_MANAGER", "");
		String createOutgoing = getParamS("CREATE_OUTGOING", "");
		String createIncoming = getParamS("CREATE_INCOMING", "");
		String createCircular = getParamS("CREATE_CIRCULAR", "");
		String viewAttachment = getParamS("VIEW_ATTACHMENT", "");
		String manageCorrespondence = getParamS("MANAGECORRESPONDENCE", "");
		String isPrintPermission = getParamS("IS_PRINT_PERMISSION", "");
		String withoutPrintWatermark = getParamS("WITHOUT_PRINT_WATERMARK", "");
		String isSendOutgoing = getParamS("IS_SEND_OUTGOING", "");
		try {
			Record rec = new Record("dPortal", "CSPERMISSIONS");
			Hashtable ht = new Hashtable<>();
			ht.put("PERMISSION_NAME", permissionName);
			ht.put("PRIVACY", privacy);
			ht.put("SECRECY", secrecy);
			ht.put("STRUC_RECEIVER", strucReceiver);
			ht.put("STRUC_SENDER", strucSender);
			ht.put("ACTIVE", active);
			ht.put("IS_MANAGER", isManager);
			ht.put("IS_PERMISSION_MANAGER", isPermissionsManager);
			ht.put("CREATE_OUTGOING", createOutgoing);
			ht.put("CREATE_INCOMING", createIncoming);
			ht.put("CREATE_CIRCULAR", createCircular);
			ht.put("VIEW_ATTACHMENT", viewAttachment);
			ht.put("MANAGECORRESPONDENCE", manageCorrespondence);
			ht.put("IS_PRINT_PERMISSION", isPrintPermission);
			ht.put("WITHOUT_PRINT_WATERMARK", withoutPrintWatermark);
			ht.put("IS_SEND_OUTGOING", isSendOutgoing);
			rec.addRecord(ht, new UpdateLinksAndFT());
			rec.execute(new UpdateLinksAndFT());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void cmd_deletepermission() throws Exception {
		String id = getParamS("id", "");
		try {
			SqlTool.execute("dPortal", "delete from cspermissions where dkey = " + id);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void cmd_getpermissionbyid() throws Exception {
		String id = getParamS("id", "");
		HashMap map = new HashMap();
		try {
			String query = "select * from cspermissions where dkey = " + id;
			SqlTool.selectOneRecordToMap("dPortal", query, map);
			JSONObject result = new JSONObject(map);
			processJsonO(new JSONObject().put("permission", result));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void cmd_editpermission() throws Exception {
		String id = getParamS("DKEY", "");
		String permissionName = getParamS("PERMISSION_NAME_edit", "");
		String privacy = getParamS("PRIVACY_edit", "");
		String secrecy = getParamS("SECRECY_edit", "");
		String strucReceiver = getParamS("STRUC_RECEIVER_edit", "");
		String strucSender = getParamS("STRUC_SENDER_edit", "");
		String active = getParamS("ACTIVE_edit", "");
		String isManager = getParamS("IS_MANAGER_edit", "");
		String isPermissionsManager = getParamS("IS_PERMISSION_MANAGER_edit", "");
		String createOutgoing = getParamS("CREATE_OUTGOING_edit", "");
		String createIncoming = getParamS("CREATE_INCOMING_edit", "");
		String createCircular = getParamS("CREATE_CIRCULAR_edit", "");
		String viewAttachment = getParamS("VIEW_ATTACHMENT_edit", "");
		String manageCorrespondence = getParamS("MANAGECORRESPONDENCE_edit", "");
		String isPrintPermission = getParamS("IS_PRINT_PERMISSION_edit", "");
		String withoutPrintWatermark = getParamS("WITHOUT_PRINT_WATERMARK_edit", "");
		String isSendOutgoing = getParamS("IS_SEND_OUTGOING_edit", "");
		String updateUsersPermissions = getParamS("updateUsersPermissions", "");
		
		DBUtil db = null;
		int rs = 0;
		Vector<Field> fieldsResult = null;
		Vector fieldsWhere = null;
		PreparedStatement preparedStatement = null;

		try {
			db = new DBUtil("dPortal");
			fieldsResult = new Vector();
			fieldsResult.add(new Field("PERMISSION_NAME", permissionName));
			fieldsResult.add(new Field("PRIVACY", privacy));
			fieldsResult.add(new Field("SECRECY", secrecy));
			fieldsResult.add(new Field("STRUC_RECEIVER", strucReceiver));
			fieldsResult.add(new Field("STRUC_SENDER", strucSender));
			fieldsResult.add(new Field("ACTIVE", active));
			fieldsResult.add(new Field("IS_MANAGER", isManager));
			fieldsResult.add(new Field("IS_PERMISSION_MANAGER", isPermissionsManager));
			fieldsResult.add(new Field("CREATE_OUTGOING", createOutgoing));
			fieldsResult.add(new Field("CREATE_INCOMING", createIncoming));
			fieldsResult.add(new Field("CREATE_CIRCULAR", createCircular));
			fieldsResult.add(new Field("VIEW_ATTACHMENT", viewAttachment));
			fieldsResult.add(new Field("MANAGECORRESPONDENCE", manageCorrespondence));
			fieldsResult.add(new Field("IS_PRINT_PERMISSION", isPrintPermission));
			fieldsResult.add(new Field("WITHOUT_PRINT_WATERMARK", withoutPrintWatermark));
			fieldsResult.add(new Field("IS_SEND_OUTGOING", isSendOutgoing));
			fieldsWhere = new Vector();
			fieldsWhere.add(new Field("DKEY", id));
			db.execUpdatePrepareStatement("CSPERMISSIONS", fieldsResult, fieldsWhere);
			
			if(updateUsersPermissions.equalsIgnoreCase("true")) {
				fieldsResult = new Vector();
				fieldsResult.add(new Field("PRIVACY", privacy));
				fieldsResult.add(new Field("SECRECY", secrecy));
				fieldsResult.add(new Field("STRUC_RECEIVER", strucReceiver));
				fieldsResult.add(new Field("STRUC_SENDER", strucSender));
				fieldsResult.add(new Field("ACTIVE", active));
				fieldsResult.add(new Field("IS_MANAGER", isManager));
				fieldsResult.add(new Field("IS_PERMISSION_MANAGER", isPermissionsManager));
				fieldsResult.add(new Field("CREATE_OUTGOING", createOutgoing));
				fieldsResult.add(new Field("CREATE_INCOMING", createIncoming));
				fieldsResult.add(new Field("CREATE_CIRCULAR", createCircular));
				fieldsResult.add(new Field("VIEW_ATTACHMENT", viewAttachment));
				fieldsResult.add(new Field("MANAGECORRESPONDENCE", manageCorrespondence));
				fieldsResult.add(new Field("IS_PRINT_PERMISSION", isPrintPermission));
				fieldsResult.add(new Field("WITHOUT_PRINT_WATERMARK", withoutPrintWatermark));
				fieldsResult.add(new Field("IS_SEND_OUTGOING", isSendOutgoing));
				fieldsWhere = new Vector();
				fieldsWhere.add(new Field("PERMISSION_ID", id));
				db.execUpdatePrepareStatement("CSUSERROLES", fieldsResult, fieldsWhere);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			DBUtil.close(db);
			DBUtil.closePrepareStatement(preparedStatement);
		}
	}
	
	public void cmd_permissionlist() throws Exception {
	
		String adminType = CurrentESSession.getAttributeString("adminType", "");
		JSONArray jsonRet = new JSONArray();
		
		DBUtil dbUtil = null;
		ResultSet rs = null;
		
		
		try {
			
			dbUtil = new DBUtil("dPortal");
			String sql = "SELECT DKEY, PERMISSION_NAME FROM CSPERMISSIONS WHERE USER_RIGHTS IS NULL OR USER_RIGHTS LIKE '%" + adminType + "%'";
			rs = dbUtil.execQuery(sql);
			while (rs.next()) {
				JSONObject obj = new JSONObject();
				obj.put("Value", rs.getString("DKEY"));
				obj.put("Text", rs.getString("PERMISSION_NAME"));
				jsonRet.put(obj);
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		
		processJsonA(jsonRet);
	}
}
