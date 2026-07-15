package ects.cls.bo.home.impl;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Optional;

import javax.imageio.ImageIO;

import org.apache.commons.lang.StringUtils;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

import com.sun.jndi.toolkit.chars.BASE64Decoder;

import ects.cls.bo.home.HomeBO;
import ects.cls.dao.home.HomeDAO;
import ects.cls.followup.FollowUpRules;
import ects.cls.notifications.CTSNotificationsCenter;
//import ects.cls.notifications.CTSNotificationsCenter;
import ects.pdfjs.annotations.SignatureDBStore;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.cls.ctsc.objects.Preference;
import es.cls.ctsc.objects.UserDelegation;
import es.cls.ctsc.objects.model.CTSAction;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;

public class HomeBOImpl extends BaseDispatcher implements HomeBO
{
	
	protected String folderId; 
	protected String transferId;
	protected String token;
	protected String comments;
	
	
	public JSONArray getMenuItemsList(String token , boolean isNew) 
	{
		return new CTSAction().getMenuItemsList(token , isNew)  ;
	}
	
	public JSONArray cmd_getuserdelegation(String token)throws Exception
	{
		ResultSet rs = null;
		DBUtil db  = null;
		String sqlQuery = "SELECT * FROM CTS_USER_DELEGATION_VIEW WHERE delegate_id = '"+token+"' and ((sysdate between start_date and end_Date) or (sysdate >= start_date and end_date is null)) and is_deleted != 1";
		JSONArray arr  = new JSONArray();
		try
		{
			db = new DBUtil("CTS");
			rs = db.execQuery(sqlQuery);
			ResultSetMetaData rsMetaData = rs.getMetaData();
			 int numberOfColumns = rsMetaData.getColumnCount();
			while(rs.next())
			{
				JSONObject obj = new JSONObject();
				 for (int k = 1; k <=numberOfColumns ; k++)
			        {
			          String fieldName = rsMetaData.getColumnName(k);
			          obj.put(fieldName, rs.getString(fieldName));
			        }
				 arr.put(obj);
			}
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return arr;
	}
	
	public void cmd_getuseraudit() throws Exception {
		JSONArray array = new JSONArray();
		String data = getParamS("data", "");
		DBUtil dbUtil = null;
		ResultSet rs = null;
		String sql = "";
		try {
			JSONObject root = new JSONObject(data);
			StringBuffer sb = new StringBuffer();
		/*	sb.append(
					"SELECT a.USERROLEDKEY as dkey, a.comments,a.action_date as action_date  , cu.firstname +' ' +cu.lastname as giverName , cu2.firstname +' '+ cu2.lastname as receiverName ,cu2.dkey as receiver_dkey, a.PRIVACY_REASON  , a.PRIVACY,"
					+ "CMA.action_ar "
					+ "FROM CTS_AUDIT_COMMENTS_NEW a"
					+ " left join CTS_MONITOR_AUDIT CMA ON CMA.ACTION_EN=a.ACTION "
					+ "left join TAKAMOL_PORTAL..csuserroles csur on a.userroledkey = csur.dkey "
					+ "left JOIN TAKAMOL_PORTAL..CSUSER cu on a.token = cu.dkey "
					+ "left JOIN TAKAMOL_PORTAL..CSUSER cu2 on csur.userkey = cu2.dkey "
					+ "WHERE CONVERT(DATETIME,ACTION_DATE,103) >= CONVERT(DATETIME,'" + root.getString("fromDate") + "', 103)" 
					+" AND CONVERT(DATETIME,ACTION_DATE,103) <= CONVERT(DATETIME,'"+root.getString("toDate") + "',  103)"
					+ " AND TOKEN = '" + root.getString("userId") + "' ");
			String roleName = root.getString("roleName");
			if (roleName != null && !"0".equals(roleName)){
				sb.append(" AND DEPARTMENT = '" + root.getString("roleName") + "' ");
			}
			sb.append(" ORDER by a.dkey DESC");*/
			sb.append(
				    "SELECT a.USERROLEDKEY as dkey, a.comments, a.action_date as action_date, "
				  + "cu.FIRSTNAME_AR + ' ' + cu.LASTNAME_AR as giverName, "
				  + "COALESCE(cu2.firstname_ar + ' ' + cu2.lastname_ar, cu22.firstname_ar + ' ' + cu22.lastname_ar) as receiverName, "
				  + "COALESCE(cu2.dkey, cu22.dkey) as receiver_dkey, "
				  + "RO.DESCRIPTION_AR AS RECEIVE_DEPT, "
				  + "a.PRIVACY, CMA.action_ar "
				  + "FROM CTS_AUDIT_COMMENTS_NEW a "

				  + "LEFT JOIN CTS_MONITOR_AUDIT CMA ON CMA.ACTION_EN = a.ACTION "

				  // if action = SAVEPERMISSIONS → join on csuserroles
				  + "LEFT JOIN TAKAMOL_PORTAL..csuserroles csur "
				  + "ON a.action = 'SAVEPERMISSIONS' AND a.userroledkey = csur.dkey "

				  // if action = SAVEPERMISSIONS →  userkey
				  + "LEFT JOIN TAKAMOL_PORTAL..CSUSER cu2 "
				  + "ON a.action = 'SAVEPERMISSIONS' AND csur.userkey = cu2.dkey "

				  // if action != SAVEPERMISSIONS → join 
				  + "LEFT JOIN TAKAMOL_PORTAL..CSUSER cu22 "
				  + "ON a.action <> 'SAVEPERMISSIONS' AND a.userroledkey = cu22.dkey "

				  // giver
				  + "LEFT JOIN TAKAMOL_PORTAL..CSUSER cu "
				  + "ON a.token = cu.dkey "

				  // CSROLE join 
				  + "LEFT JOIN TAKAMOL_PORTAL..CSROLE RO ON ("
				      + " (a.action = 'SAVEPERMISSIONS' AND RO.DKEY = csur.rolekey) "
				      + " OR (a.action <> 'SAVEPERMISSIONS' AND RO.DKEY = a.RECEIVE_DEPT)"
				  + ") "

				  + "WHERE CONVERT(DATETIME, ACTION_DATE, 103) >= CONVERT(DATETIME, '" 
				  + root.getString("fromDate") + "', 103) "
				  + "AND CONVERT(DATETIME, ACTION_DATE, 103) <= CONVERT(DATETIME, '"
				  + root.getString("toDate") + "', 103) "
				  + "AND TOKEN = '" + root.getString("userId") + "' "
				);

				String roleName = root.getString("roleName");
				if (roleName != null && !"0".equals(roleName)) {
				    sb.append(" AND DEPARTMENT = '" + roleName + "' ");
				}

				sb.append(" ORDER BY a.dkey DESC");

				

			

			sql = sb.toString();
			dbUtil = new DBUtil("CTS");
			rs = dbUtil.execQuery(sql);
 
			while (rs.next()) {
				JSONObject object = new JSONObject();
				object.put("dkey", rs.getString("dkey"));
				object.put("action_date", rs.getString("action_date"));
				
				
				String comments = rs.getString("comments") != null && !rs.getString("comments").isEmpty() ? rs.getString("comments") : "---";
				StringBuilder translatedComments = new StringBuilder();

				
				    if(comments.contains("Parameters=")) {
				        // الحالة JSON
				        int start = comments.indexOf("{", comments.indexOf("Parameters="));
				        String jsonPart = comments.substring(start);

				        JSONObject jsonObject = new JSONObject(jsonPart);
				        

				        Iterator<String> keys = jsonObject.keys(); // بدل keySet()
				        while(keys.hasNext()) {
				            String key = keys.next();
				            String translatedKey = clsStaticData.transKeyWord(key, CurrentESSession.getPreferedUserLanguage()); // الترجمة
				            String value = jsonObject.getString(key);
				            translatedComments.append(translatedKey).append(" = ").append(value).append(", ");
				        }

				    } 
				    else {
				        // الحالة نص عادي: DMS_ACCESS = 1 , IS_PRINT_PERMISSION = 0 , ...
				        String[] items = comments.split(",");
				        for(String item : items) {
				            String[] kv = item.split("=");
				            if(kv.length == 2) {
				                String key = kv[0].trim();
				                String value = kv[1].trim();
				                String translatedKey = clsStaticData.transKeyWord(key, "AR"); // الترجمة
				                translatedComments.append(translatedKey).append(" = ").append(value).append(", ");
				            }
				        }
				    }
				

				// إزالة آخر فاصلة و فراغ
				if(translatedComments.length() > 0) {
				    translatedComments.setLength(translatedComments.length() - 2);
				}

				String finalString = translatedComments.toString();

				
				
				object.put("comments", finalString);
				object.put("giver_name", rs.getString("giverName"));
				object.put("action_ar", rs.getString("action_ar"));
				object.put("receiver_dkey", rs.getString("receiver_dkey")!= null?rs.getString("receiver_dkey"):"---");
				object.put("receiver_name", rs.getString("receiverName") != null?rs.getString("receiverName"):"---");
				object.put("RECEIVE_DEPT", rs.getString("RECEIVE_DEPT") != null ? rs.getString("RECEIVE_DEPT") : "---");
				object.put("privacy", rs.getString("privacy"));
				array.put(object);
			}
			processJsonA(array);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
	}	
	
	public JSONArray cmd_getuserrejecteddelegation(String token) throws Exception {
		ResultSet rs = null;
		DBUtil db  = null;
		String sqlQuery = "SELECT * FROM CTS_USER_DELEGATION_VIEW WHERE user_id = '" + token + "' and is_accepted = 0";
		JSONArray arr  = new JSONArray();
		try
		{
			db = new DBUtil("CTS");
			rs = db.execQuery(sqlQuery);
			ResultSetMetaData rsMetaData = rs.getMetaData();
			 int numberOfColumns = rsMetaData.getColumnCount();
			while(rs.next())
			{
				JSONObject obj = new JSONObject();
				 for (int k = 1; k <=numberOfColumns ; k++)
			        {
			          String fieldName = rsMetaData.getColumnName(k);
			          obj.put(fieldName, rs.getString(fieldName));
			        }
				 arr.put(obj);
			}
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return arr;
	}
	
	public void cmd_getctsdepartmentsfordropdownmenu() throws Exception {
		token = getParamS("userKey", "");
		String filter = getParamS("filter", "");
		processJsonO(new org.json.JSONObject().put("userDepartment", HomeDAO.getAllRolesByUserId(token, filter)));
	}
	
	public void cmd_getctsdepartments() throws Exception 
	{
		UserAPI userAPI = new UserAPI(CurrentESSession.getUserCode());
		token = String.valueOf(userAPI.getUser().getUserID());
		String filter = getParamS("filter", "");
		processJsonO(new org.json.JSONObject().put("userDepartment", HomeDAO.getAllRolesByUserId(token,filter)));
	}
	
	
	public void cmd_saveuserdepartment() throws Exception {
		String data = getParamS("data", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		jsonRet.put("UserInfo", CTSUtilities.saveDepartment(data));
		comments = "Data: " + data.toString();
		processJsonO(jsonRet);
	}
	
	
	public void cmd_setdelegation() throws Exception {
		String data = getParamS("data", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject(data);
		String userId = (String)jsonRet.get("USER_ID");
		
//		SqlTool.execute("dPortal", "update CSUSER set DELEGATE_FOR = '"+userId.toLowerCase()+"' , DELEGATE_MODE = 1 where usercode ='"+CurrentESSession.getUserCode()+"'");
		String delegateFor = CurrentESSession.getUserCode();
		UserAPI api = new UserAPI((String)jsonRet.get("USER_ID"));
        CurrentESSession.loadUserInfo((String)jsonRet.get("USER_ID"));
		CurrentESSession.setAttribute("ctsDelegationMode", "true");
		CurrentESSession.setAttribute("delegate_for",delegateFor);
		CurrentESSession.setAttribute("delegated_by",api.getUser().getUserID());
		CurrentESSession.setAttribute("delegation_privacy", jsonRet.get("REQUIRED_PRIVACY"));
		CurrentESSession.setAttribute("delegation_all_enabled", jsonRet.get("ALL_ENABLED"));
		CurrentESSession.setAttribute("delegation_inbox_enabled", jsonRet.get("INBOX_ENABLED"));
		CurrentESSession.setAttribute("delegation_sent_enabled", jsonRet.get("SENT_ENABLED"));
		CurrentESSession.setAttribute("delegation_draft_enabled", jsonRet.get("DRAFT_ENABLED"));
		CurrentESSession.setAttribute("delegation_can_sign", jsonRet.get("CANSIGN"));
		
		
		// accept delegation 
		if(!jsonRet.has("IS_ACCEPTED"))
			SqlTool.execute("CTS", "update cts_user_delegation set is_accepted = 1 where dkey = " + jsonRet.get("DKEY"));
		
		processJsonO(new JSONObject());
	}
	
	
	public void cmd_canceldelegation() throws Exception {
		String data = getParamS("data", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject(data);
//		SqlTool.execute("dPortal", "update CSUSER set DELEGATE_MODE = 0 , DELEGATE_FOR = '' where usercode = '"+CurrentESSession.getAttributeString("delegate_for", "")+"'");
		UserAPI api = new UserAPI((String)jsonRet.get("user"));
		CurrentESSession.loadUserInfo(CurrentESSession.getAttributeString("delegate_for", ""));
		CurrentESSession.setAttribute("ctsDelegationMode", "false");
		CurrentESSession.setAttribute("userkey", api.getUser().getUserID());
		CurrentESSession.setAttribute("delegated_by","");
		CurrentESSession.setAttribute("delegation_privacy", "");
		CurrentESSession.setAttribute("delegated_for","");
		CurrentESSession.setAttribute("delegation_all_enabled", "");
		CurrentESSession.setAttribute("delegation_inbox_enabled", "");
		CurrentESSession.setAttribute("delegation_sent_enabled", "");
		CurrentESSession.setAttribute("delegation_draft_enabled", "");
		CurrentESSession.setAttribute("delegation_can_sign", "");
		processJsonO(new JSONObject());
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
	
	public void cmd_getallsystemupdates() throws Exception {
		DBUtil dbUtil = null;
		ResultSet rs = null;
		JSONArray resultArray = new JSONArray();
		try{
			String userId = CurrentESSession.getAttributeString("ctsUserId", "");
			dbUtil = new DBUtil("CTS");
			String sql = "select * from cts_system_updates where dkey not in ( " +
						 "select system_update_id from cts_system_updates_users " + 
  						 "where user_id = " + userId +
						 ") and CONVERT(DATETIME,UPDATE_DATE,103) >= DATEADD(day,-3, GETDATE()) order by dkey asc";
			rs = dbUtil.execQuery(sql);
			
			while (rs.next()){
		        JSONObject object = new JSONObject();
		        object.put("DKEY", rs.getInt("DKEY"));
		        object.put("UPDATE_NAME", rs.getString("UPDATE_NAME"));
		        object.put("UPDATE_DETAILS", rs.getString("UPDATE_DETAILS"));
		        object.put("UPDATE_DATE", rs.getString("UPDATE_DATE"));
		        resultArray.put(object);
		    }
		    
			org.json.JSONObject jsonRet = new org.json.JSONObject();
			jsonRet.put("SystemUpdates", resultArray);
			jsonRet.put("Title", String.format(clsStaticData.transKeyWord("UpdatesAdded", 
					CurrentESSession.getPreferedUserLanguage()), String.valueOf(resultArray.length())));
			processJsonO(jsonRet);
		}
		catch(Exception ex) {
			ex.printStackTrace();
		}
		finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
	}
	
	public void cmd_dismissnotification() throws Exception {
		String data = getParamS("data", "");
		org.json.JSONObject jsonData = new org.json.JSONObject(data);
		String id = jsonData.getString("id");
		//SqlTool.execute("CTS", "update CTS_SYSTEM_UPDATES set READ_BY_USERS = READ_BY_USERS || '," + CurrentESSession.getAttributeString("ctsUserId", "") + "' where dkey = " + id);
		Hashtable ht=new Hashtable<>();
		Record rec = new Record("CTS", "CTS_SYSTEM_UPDATES_USERS");
		ht.put("SYSTEM_UPDATE_ID", id);
		ht.put("USER_ID", CurrentESSession.getAttributeString("ctsUserId", ""));
		rec.addRecord(ht, new UpdateLinksAndFT());
		rec.execute(new UpdateLinksAndFT());
	}
	
	public void cmd_readnotification() throws Exception {
		
		SqlTool.execute("CTS", "delete CTS_SYSTEM_UPDATES_USERS_READ where user_id=" + CurrentESSession.getAttributeString("ctsUserId", "") );
		Hashtable ht=new Hashtable<>();
		Record rec = new Record("CTS", "CTS_SYSTEM_UPDATES_USERS_READ");
		ht.put("USER_ID", CurrentESSession.getAttributeString("ctsUserId", ""));
		rec.addRecord(ht, new UpdateLinksAndFT());
		rec.execute(new UpdateLinksAndFT());
	}
	

	public void cmd_checksystemupdates() throws Exception {
		DBUtil dbUtil = null;
		ResultSet rs = null;
		String result = null;
		
		try {
			String userId = CurrentESSession.getAttributeString("ctsUserId", "");
			dbUtil = new DBUtil("CTS");
			String sql = "select count(dkey) as COUNT from cts_system_updates where "
					+" 0=(select count(*) from cts_system_updates_users_read where user_id=" + userId +") "
					+ " and dkey not in ( " +
					 	 "select system_update_id from CTS_SYSTEM_UPDATES_USERS " + 
						 "where user_id = " + userId +
						 ") and CONVERT(DATETIME,UPDATE_DATE,103) >= DATEADD(day,-3, GETDATE())";
			rs = dbUtil.execQuery(sql);
			if(rs.next()){
				result = rs.getString("COUNT");
		    }
			processString(result);
		}
		catch(Exception ex) {
			ex.printStackTrace();
		}
		finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
	}
	
	public void cmd_changeuserdetails() throws Exception {
		String userId = getParamS("token", "");
		String field = getParamS("field", "");
		String value = getParamS("value", "");
		
		try{
			SqlTool.execute("dPortal", "update csuser set " + field + " = '" + value + "' where dkey = " + userId);
			
			org.json.JSONObject jsonRet = new org.json.JSONObject();
			jsonRet.put("result", "success");
			processJsonO(jsonRet);
		}
		catch(Exception ex) {
			ex.printStackTrace();
		}
	}
	
	public void cmd_getuserdetails() throws Exception {
		String userId = getParamS("token", "");
		
		DBUtil dbUtil = null;
		ResultSet rs = null;
		PreparedStatement pst = null;
		JSONObject result = new JSONObject();
		try{
			dbUtil = new DBUtil("dPortal");
			String sql = "select LANGUAGE, SRV_EMAIL, SRV_SMS from CSUSER where dkey = ? ";
			pst = dbUtil.getConnection().prepareStatement(sql);
			pst.setString(1, userId);
			rs = pst.executeQuery();
			
			if (rs.next()){
				result.put("LANGUAGE", rs.getString("LANGUAGE").toLowerCase());
				result.put("SRV_EMAIL", rs.getString("SRV_EMAIL"));
				result.put("SRV_SMS", rs.getString("SRV_SMS"));
		    }
			
			org.json.JSONObject jsonRet = new org.json.JSONObject();
			jsonRet.put("details", result);
			processJsonO(jsonRet);
		}
		catch(Exception ex) {
			ex.printStackTrace();
		}
		finally {
			DBUtil.closePrepareStatement(pst);
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
	}
	
	
	public void cmd_saveuserinfo() throws Exception {
		DBUtil db = null;
		PreparedStatement preparedStatement = null;
		try {
			db = new DBUtil("dPortal");
			String data = getParamS("data", "");
			JSONObject jsonObject = new JSONObject(data);
			org.json.JSONObject jsonRet = new org.json.JSONObject();
//
			String userToken = jsonObject.getString("token");

			String phoneNbr = jsonObject.getString("phoneNbr");
			String faxNbr = jsonObject.getString("faxNbr");
			String mobileNbr = jsonObject.getString("mobileNbr");
			String eMail = jsonObject.getString("eMail");

			String firstName = jsonObject.getString("firstName");
			String lastName = jsonObject.getString("lastName");
			String firstNameAr = jsonObject.getString("firstNameAr");
			String lastNameAr = jsonObject.getString("lastNameAr");
//			
			String sqlTimestampInsertStatement = "update csuser set PHONENBR = ?,FAXNBR =?,MOBILE = ?,EMAIL = ?,FIRSTNAME = ?"
					+ " ,LASTNAME = ?,FIRSTNAME_AR = ?,LASTNAME_AR = ? where usercode = ?" ;    
			preparedStatement  = db.getConnection().prepareStatement(sqlTimestampInsertStatement);       
			preparedStatement.setString(1, phoneNbr);       
			preparedStatement.setString(2,faxNbr); 
			preparedStatement.setString(3, mobileNbr); 
			preparedStatement.setString(4, eMail);       //CurrentESSession.getAttributeString("userkey", "")
			preparedStatement.setString(5, firstName);
			preparedStatement.setString(6, lastName);
			preparedStatement.setString(7, firstNameAr);
			preparedStatement.setString(8, lastNameAr);
			preparedStatement.setString(9, CurrentESSession.getUserCode());
			// (4) execute the sql timestamp insert statement, then shut everything down      
			preparedStatement.executeUpdate();
			
			
			/*
			 * SqlTool.execute("dPortal", "update csuser set PHONENBR = '" + phoneNbr +
			 * "',FAXNBR = '" + faxNbr + "'" + ",MOBILE = '" + mobileNbr + "'" +
			 * ",EMAIL = '" + eMail + "'" + ",FIRSTNAME = '" + firstName + "'" +
			 * ",LASTNAME = '" + lastName + "'" + ",FIRSTNAME_AR = '" + firstNameAr + "'" +
			 * ",LASTNAME_AR = '" + lastNameAr + "'" + " where dkey = " + userToken);
			 */
			if(1==1)
			{
				jsonRet.put("result", "success");
				processJsonO(jsonRet);
			}
			
			CurrentCTSPreferences.process();
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		finally  
		{  
			DBUtil.closePrepareStatement(preparedStatement);  
			DBUtil.close(db);   
		}
	}
	
	public void cmd_getstructurecontacts() throws Exception {
		String currUserId = CurrentCTSPreferences.getCtsUserId();
		String filter = getParamS("search", "");
		org.json.JSONArray jsonRet = new org.json.JSONArray();
		String department = CurrentESSession.getAttributeString("ctsDepartmentID", "");
		ResultSet rs = null;
		DBUtil    db = null;
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		JSONObject generalDepartment = CurrentCTSPreferences.getGeneralDeptOfCurrentDept();
		/*
		String sqlQuery = "select cs.dkey dkey , cs.usercode usercode, cs.FIRSTNAME_AR || ' ' || CS.LASTNAME_AR NAME, r.description_ar as role_desc  "
				+ "			from csuser cs join csuserroles cr on cr.userkey = cs.dkey "
				+ "			join csrole r on r.dkey = cr.rolekey "
						+ "and rolekey in ("
							+ "select r.dkey from "+ctsSchema+".cts_role_org ro "
							+ "join csrole r on ro.role_name = r.name "
							+ "connect by prior ro.role_name = ro.parent_role "
							+ "start with ro.role_name = '" + generalDepartment.getString("code") + "'"
						+ ")";
		sqlQuery += " and (cs.usercode like '%"+filter+"%' or cs.FIRSTNAME_AR LIKe '%"+filter+"%') and userkey <> "+currUserId+"";*/
		String sqlQuery = "";
		if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
			sqlQuery = "select cs.dkey dkey , cs.usercode usercode, CONCAT(cs.FIRSTNAME_AR, ' ', CS.LASTNAME_AR) NAME, r.description_ar as role_desc  "
					+ "			from csuser cs join csuserroles cr on cr.userkey = cs.dkey "
					+ "			join csrole r on r.dkey = cr.rolekey "
					+ "and cr.rolekey in ("+department+")";
			sqlQuery += " and (cs.usercode like N'%"+filter+"%' or cs.FIRSTNAME_AR LIKE N'%"+filter+"%' or cs.LASTNAME_AR LIKE N'%"+filter+"%'"
					+ " or cs.FIRSTNAME LIKE N'%"+filter+"%' or cs.LASTNAME LIKE N'%"+filter+"%' "
					+ " OR r.description_ar like N'%"+filter+"%' OR r.description like N'%"+filter+"%' ) and userkey <> "+currUserId+"";
		}else{
			sqlQuery = "select cs.dkey dkey , cs.usercode usercode, cs.FIRSTNAME_AR || ' ' || CS.LASTNAME_AR NAME, r.description_ar as role_desc  "
					+ "			from csuser cs join csuserroles cr on cr.userkey = cs.dkey "
					+ "			join csrole r on r.dkey = cr.rolekey "
					+ "and cr.rolekey in ("+department+")";
			sqlQuery += " and (cs.usercode like '%"+filter+"%' or cs.FIRSTNAME_AR LIKE '%"+filter+"%' or cs.LASTNAME_AR LIKE '%"+filter+"%'"
					+ " or cs.FIRSTNAME LIKE '%"+filter+"%' or cs.LASTNAME LIKE '%"+filter+"%' "
					+ " OR r.description_ar like '%"+filter+"%' OR r.description like '%"+filter+"%' ) and userkey <> "+currUserId+"";
		}

		try
		{
			
			 if( (filter.toUpperCase().contains("FROM") && filter.toUpperCase().contains("SELECT")) || (filter.toUpperCase().contains("WHERE")&& filter.toUpperCase().contains("AND"))
	 					||	 (filter.toUpperCase().contains("WHERE") && filter.toUpperCase().contains("=")) || (filter.toUpperCase().contains("AND") && filter.toUpperCase().contains("=")) 
	 					|| filter.toUpperCase().contains("UPDATE") || filter.toUpperCase().contains("DELETE"))
	 				 {
	 					 
	 						throw new Exception();
	 					
	 				 }
			
			db = new DBUtil();
			rs = db.execQuery(sqlQuery);
			while(rs.next())
			{
				JSONObject obj = new JSONObject();
				obj.put("Id", rs.getString("dkey"));
				obj.put("FullNameAr", rs.getString("ROLE_DESC") + " - " + rs.getString("NAME"));
				obj.put("IsContact", "true");
				obj.put("forgrouping", "");
				obj.put("parentId", "");
				jsonRet.put(obj);
			}
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		processJsonA(jsonRet);
	}
	public void cmd_getallcontacts() throws Exception {
		String currUserId = CurrentCTSPreferences.getCtsUserId();
		String filter = getParamS("search", "");
		org.json.JSONArray jsonRet = new org.json.JSONArray();
		String department = CurrentESSession.getAttributeString("ctsDepartmentID", "");
		ResultSet rs = null;
		DBUtil    db = null;
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		JSONObject generalDepartment = CurrentCTSPreferences.getGeneralDeptOfCurrentDept();	
		String separator = "";
		String strDepts = "";
		//System.out.println("HomeBOImpl - cmd_getallcontacts() - department : "+department);
		//System.out.println("HomeBOImpl - cmd_getallcontacts() - ctsSchema : "+ctsSchema);
		//System.out.println("HomeBOImpl - cmd_getallcontacts() - generalDepartment : "+generalDepartment);
		
		if ((!(department.isEmpty()) && (department != null)) && (!(ctsSchema.isEmpty()) && (ctsSchema != null))) {

			String strTopParent = department;//getTopParent(department, ctsSchema);
//        if(department.equals("1309") || department.equals("1308"))
//	     strTopParent=department;
			if (!(strTopParent.isEmpty()) && (strTopParent != null)) {
				String strDeptQry = "WITH AllDepartment (ROLE_ID, PARENT_ROLE_ID) AS ( "
						+ "SELECT ROLE_ID, PARENT_ROLE_ID FROM  " + ctsSchema
						+ ".CTS_ROLE_ORG_LAN WHERE ROLE_ID IN (" + strTopParent + ") and PARENT_ROLE_ID=1309 " + "UNION ALL "
						+ "SELECT T.ROLE_ID, T.PARENT_ROLE_ID FROM " + ctsSchema
						+ ".CTS_ROLE_ORG_LAN AS T JOIN AllDepartment ON AllDepartment.ROLE_ID = T.PARENT_ROLE_ID ) "
						+ "SELECT DISTINCT ROLE_ID FROM AllDepartment ORDER BY ROLE_ID";
				///System.out.println("\nHomeBOImpl - cmd_getallcontacts() - strDeptQry : " + strDeptQry);

				db = new DBUtil();
				rs = db.execQuery(strDeptQry);
				while (rs.next()) {
					strDepts = strDepts + separator + rs.getString("ROLE_ID");
					separator = ",";
				}
				//System.out.println("\nHomeBOImpl - cmd_getallcontacts() - strDepts : " + strDepts);
			}
		}
		
		/*
		String sqlQuery = "select cs.dkey dkey , cs.usercode usercode, cs.FIRSTNAME_AR || ' ' || CS.LASTNAME_AR NAME, r.description_ar as role_desc  "
				+ "			from csuser cs join csuserroles cr on cr.userkey = cs.dkey "
				+ "			join csrole r on r.dkey = cr.rolekey "
						+ "and rolekey in ("
							+ "select r.dkey from "+ctsSchema+".cts_role_org ro "
							+ "join csrole r on ro.role_name = r.name "
							+ "connect by prior ro.role_name = ro.parent_role "
							+ "start with ro.role_name = '" + generalDepartment.getString("code") + "'"
						+ ")";
		sqlQuery += " and (cs.usercode like '%"+filter+"%' or cs.FIRSTNAME_AR LIKe '%"+filter+"%') and userkey <> "+currUserId+"";*/
		String sqlQuery = "";
		if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
			sqlQuery = "select cs.dkey dkey , cs.usercode usercode, CONCAT(cs.FIRSTNAME_AR, ' ', CS.LASTNAME_AR) NAME, r.description_ar as role_desc  "
					+ "			from csuser cs join csuserroles cr on cr.userkey = cs.dkey "
					+ "			join csrole r on r.dkey = cr.rolekey join "+ctsSchema+".CTS_ROLE_ORG cro on r.name=cro.role_name";
				//	+ "  and cr.rolekey in ("+strDepts+")";
			sqlQuery += " and (cs.usercode like N'%"+filter+"%' or cs.FIRSTNAME_AR LIKE N'%"+filter+"%' or cs.LASTNAME_AR LIKE N'%"+filter+"%'"
					+ " or cs.FIRSTNAME LIKE N'%"+filter+"%' or cs.LASTNAME LIKE N'%"+filter+"%' "
					+ " OR r.description_ar like N'%"+filter+"%' OR r.description like N'%"+filter+"%' ) and userkey <> "+currUserId+"";
		}else{
			sqlQuery = "select cs.dkey dkey , cs.usercode usercode, cs.FIRSTNAME_AR || ' ' || CS.LASTNAME_AR NAME, r.description_ar as role_desc  "
					+ "			from csuser cs join csuserroles cr on cr.userkey = cs.dkey "
					+ "			join csrole r on r.dkey = cr.rolekey ";
				//	+ "and cr.rolekey in ("+department+")";
			sqlQuery += " and (cs.usercode like '%"+filter+"%' or cs.FIRSTNAME_AR LIKE '%"+filter+"%' or cs.LASTNAME_AR LIKE '%"+filter+"%'"
					+ " or cs.FIRSTNAME LIKE '%"+filter+"%' or cs.LASTNAME LIKE '%"+filter+"%' "
					+ " OR r.description_ar like '%"+filter+"%' OR r.description like '%"+filter+"%' ) and userkey <> "+currUserId+"";
		}

		try
		{
			
			 if( (filter.toUpperCase().contains("FROM") && filter.toUpperCase().contains("SELECT")) || (filter.toUpperCase().contains("WHERE")&& filter.toUpperCase().contains("AND"))
	 					||	 (filter.toUpperCase().contains("WHERE") && filter.toUpperCase().contains("=")) || (filter.toUpperCase().contains("AND") && filter.toUpperCase().contains("=")) 
	 					|| filter.toUpperCase().contains("UPDATE") || filter.toUpperCase().contains("DELETE"))
	 				 {
	 					 
	 						throw new Exception();
	 					
	 				 }
			
			db = new DBUtil();
			rs = db.execQuery(sqlQuery);
			while(rs.next())
			{
				JSONObject obj = new JSONObject();
				obj.put("Id", rs.getString("dkey"));
				obj.put("FullNameAr", rs.getString("ROLE_DESC") + " - " + rs.getString("NAME"));
				obj.put("IsContact", "true");
				obj.put("forgrouping", "");
				obj.put("parentId", "");
				jsonRet.put(obj);
			}
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		processJsonA(jsonRet);
	}
	public void cmd_calldelegation() throws Exception {
		String token = getParamS("token", "");
		String toContactGctId = getParamS("toContactGctId", "");
		String fromContactGctId = getParamS("fromContactGctId", "");
		String fromDate = getParamS("fromDate", "");
		String toDate = getParamS("toDate", "");
		String canSign = getParamS("canSign", "");
		String allEnabled = getParamS("allEnabled", "");
		String draftEnabled = getParamS("draftEnabled", "");
		String inboxEnabled = getParamS("inboxEnabled", "");
		String sentEnabled = getParamS("sentEnabled", "");
		String followUpEnabled = getParamS("followUpEnabled", "");
		String personalEnabled = getParamS("personalEnabled", "");
		String copyEnabled = getParamS("copyEnabled", "");
		String closedEnabled = getParamS("closedEnabled", "");
		String requiredPrivacy = getParamS("requiredPrivacy", "");
		String delegationReason = getParamS("delegationReason", "");

		String tokenCode = new UserAPI(Long.valueOf(token).longValue()).getUser().getUserCode();
		
		Preference pre = new Preference();
		String toDepartmentIds = pre.getDefaultDepartment(tokenCode);
		
		CustomUserDelegation userDelegation = new CustomUserDelegation();
		processJsonO(userDelegation.saveDelegation(fromContactGctId, toContactGctId, fromDate, toDate, canSign, allEnabled, 
				draftEnabled, inboxEnabled, sentEnabled, followUpEnabled, personalEnabled, copyEnabled,
				closedEnabled, requiredPrivacy, toDepartmentIds, false ,delegationReason));
		
		org.json.JSONObject delegationDataObj = new org.json.JSONObject();
		String delegationFromDate = fromDate;
		String delegationToDate = toDate;

		delegationDataObj.put("DelegateFrom", CurrentCTSPreferences.getCtsUserId());
		delegationDataObj.put("DelegateFromUserCode", CurrentCTSPreferences.getCtsUser());
		delegationDataObj.put("FromDate", delegationFromDate);
		delegationDataObj.put("ToDate", delegationToDate);
		delegationDataObj.put("DelegateTo", toContactGctId);
	}
	
	public void cmd_editdelegation() throws Exception {
		String token = getParamS("token", "");
		String delegationId = getParamS("delegationId", "");
		String toContactGctId = getParamS("toContactGctId", "");
		String fromContactGctId = getParamS("fromContactGctId", "");
		String fromDate = getParamS("fromDate", "");
		String toDate = getParamS("toDate", "");
		String canSign = getParamS("canSign", "");
		String allEnabled = getParamS("allEnabled", "");
		String draftEnabled = getParamS("draftEnabled", "");
		String inboxEnabled = getParamS("inboxEnabled", "");
		String sentEnabled = getParamS("sentEnabled", "");
		String followUpEnabled = getParamS("followUpEnabled", "");
		String requiredPrivacy = getParamS("requiredPrivacy", "");
		String personalEnabled = getParamS("personalEnabled", "");
		String copyEnabled = getParamS("copyEnabled", "");
		String closedEnabled = getParamS("closedEnabled", "");
		String delegationReason = getParamS("delegationReason", "");
		String tokenCode = new UserAPI(Long.valueOf(token).longValue()).getUser().getUserCode();

		Preference pre = new Preference();
		String toDepartmentIds = pre.getDefaultDepartment(tokenCode);
		
		CustomUserDelegation userDelegation = new CustomUserDelegation(delegationId);
		processJsonO(userDelegation.saveDelegation(fromContactGctId, toContactGctId, fromDate, toDate, canSign, allEnabled, 
				draftEnabled, inboxEnabled, sentEnabled, followUpEnabled, personalEnabled, copyEnabled,
				closedEnabled, requiredPrivacy, toDepartmentIds, true , delegationReason));
	}
	
	public void cmd_stopdelegation() throws Exception {
		String delegationId = getParamS("delegationId", "");
		String delegateTo = getParamS("delegateTo", "");
		new UserDelegation(delegationId).delete();
		processJsonO(new org.json.JSONObject());
		//callAuditTrail("", "", delegateTo, "", "SEND", "stopdelegate");
	}

	public void cmd_rejectdelegation() throws Exception {
		String delegationId = getParamS("delegationId", "");
		SqlTool.execute("CTS", "update cts_user_delegation set is_accepted = 0, is_deleted = 1 where dkey = " + delegationId);
		processJsonO(new org.json.JSONObject());
	}
	
	public void cmd_savemanagefolder() throws Exception {
		try{
				String data = getParamS("data", "");
				Hashtable ht=new Hashtable<>();
				Record rec = new Record("CTS", "CTS_MANAGEFOLDER");
				
				JSONObject jsonObject = new JSONObject(data);
				org.json.JSONObject jsonRet = new org.json.JSONObject();
				
				String userToken = jsonObject.getString("token");
				
				
				String  name=jsonObject.getString("name");
				String currentDept= jsonObject.getString("currentDept");
				String selectedDeptType = jsonObject.getString("selectedDeptType");
				String selectedData=jsonObject.getString("selectedData").replace("\"", "'");
				
				
				JSONArray jsonArray = new JSONArray(selectedData); 
				
				
				
				String DeptsId="";
				for(int i=0;i<jsonArray.length();i++){
					
					org.json.JSONObject	jObj=(JSONObject) jsonArray.get(i);
					
					if(i==0){
						
						DeptsId=(String) jObj.get("id");
					}else{
						
						DeptsId=DeptsId+" , "+(String) jObj.get("id");
					}
				}
				
			
					
				String mfId= jsonObject.getString("mfId");
				
				if(!mfId.equals("0")){
					ht.put("#ukvalue#", mfId);
				}
				
				ht.put("USER_DKEY", userToken);
				ht.put("DEPTS_ID", DeptsId);
				ht.put("SELECT_DEPT_TYPE", selectedDeptType);
				ht.put("MANAGEFOLDER_NAME", name);
				ht.put("USER_CURRENTDEPT", currentDept);
				
				
				rec.addRecord(ht, new UpdateLinksAndFT());
				rec.execute(new UpdateLinksAndFT());
				
				org.json.JSONObject mfObj = new org.json.JSONObject();
				
				mfObj.put("DKEY", rec.getFirstKey());
				mfObj.put("USER_DKEY", userToken);
				mfObj.put("DEPTS_ID", DeptsId);
				mfObj.put("MANAGEFOLDER_NAME", name);
				mfObj.put("USER_CURRENTDEPT", name);
				mfObj.put("SELECT_DEPT_TYPE", selectedDeptType);
				
				org.json.JSONArray deptArray= getSelectDepartmentsArrayforManagFolder(selectedDeptType,DeptsId);
						
				
				mfObj.put("SELECT_DATA", deptArray);
				jsonRet.put("result", mfObj);
				processJsonO(jsonRet);
				
			}
			catch(Exception ex) {
				ex.printStackTrace();
			}
			
			
		}
	
	
	public void cmd_deletemanagefolder() throws Exception {
		try{
				String data = getParamS("data", "");
				
				
				JSONObject jsonObject = new JSONObject(data);
				org.json.JSONObject jsonRet = new org.json.JSONObject();
				
			
				
				String mfId= jsonObject.getString("mfId");
				
				if(!mfId.equals("0")){
					
					DBUtil db = null;
					ResultSet res = null;
					try{

						db = new DBUtil("CTS");
						res = db.execQuery("Delete CTS_MANAGEFOLDER where DKEY="+ mfId );


					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					finally
					{
						DBUtil.closeRS(res);
						DBUtil.close(db);
					}
				}
				jsonRet.put("result", mfId);
				processJsonO(jsonRet);
				
			}
			catch(Exception ex) {
				ex.printStackTrace();
			}
		}
	
	
	public void cmd_getmanagefolderdetails() throws Exception {
		String userId = getParamS("token", "");
		String currentDept = getParamS("currentDept", "");
		DBUtil dbUtil = null;
		ResultSet rs = null;
		
		org.json.JSONArray mfArray = new org.json.JSONArray();
		org.json.JSONObject mfObj = new org.json.JSONObject();
		
		try{
			dbUtil = new DBUtil("CTS");
			String sql = "select * from CTS_MANAGEFOLDER where USER_DKEY = " + userId +" and USER_CURRENTDEPT = '"+currentDept+"'";
			rs = dbUtil.execQuery(sql);
			ResultSetMetaData rsMetaData = rs.getMetaData();
		
			while(rs.next()){
				mfObj = new org.json.JSONObject();
				mfObj.put("DKEY", rs.getString("DKEY"));
				mfObj.put("USER_DKEY", rs.getString("USER_DKEY"));
				
				String DEPTS_ID=rs.getString("DEPTS_ID");
				
				mfObj.put("SELECT_DEPT_TYPE", rs.getString("SELECT_DEPT_TYPE"));
				
				mfObj.put("MANAGEFOLDER_NAME", rs.getString("MANAGEFOLDER_NAME"));
				mfObj.put("USER_CURRENTDEPT", rs.getString("USER_CURRENTDEPT"));
				
				org.json.JSONArray deptArray= getSelectDepartmentsArrayforManagFolder(rs.getString("SELECT_DEPT_TYPE"),DEPTS_ID);
				
				mfObj.put("SELECT_DATA", deptArray);
				mfArray.put(mfObj);
		    }
			org.json.JSONObject jsonRet = new org.json.JSONObject();
			jsonRet.put("details", mfArray);
			processJsonO(jsonRet);
		}
		catch(Exception ex) {
			ex.printStackTrace();
		}
		finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
	}

	public org.json.JSONArray getSelectDepartmentsArrayforManagFolder(String selectedDeptType,String DeptsId) throws Exception {
		

		org.json.JSONArray deptArray = new org.json.JSONArray();
		org.json.JSONObject deptObj = new org.json.JSONObject();
		DBUtil dbUtil = null;
		ResultSet rs = null;
		String sql="";
		try{
			
			
			if(selectedDeptType.equals("external")){
				dbUtil = new DBUtil("CTS");
		        sql = "select DKEY, ORG_NAME_AR as Dept_Name from CTS_EXT_ORGANIZATION where DKEY in(" + DeptsId+")";
			}else{
				
				dbUtil = new DBUtil("dPortal");
				 sql = "select DKEY, DESCRIPTION_AR as Dept_Name from csrole where DKEY in(" + DeptsId+")";
				
			}
			
			rs = dbUtil.execQuery(sql);
			ResultSetMetaData rsMetaData = rs.getMetaData();
		
			while(rs.next()){
				deptObj = new org.json.JSONObject();
				deptObj.put("DKEY", rs.getString("DKEY"));
				deptObj.put("Dept_Name", rs.getString("Dept_Name"));
				deptArray.put(deptObj);
		    }
		}
		catch(Exception ex) {
			ex.printStackTrace();
		}
		finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		return deptArray;
		
	}
	
	
	public void cmd_getmanagefoldersforcurrentuseranddept() throws Exception {
		String userId = getParamS("token", "");
		String currentDept = getParamS("currentDept", "");
		DBUtil dbUtil = null;
		ResultSet rs = null;
		
		org.json.JSONArray mfArray = new org.json.JSONArray();
		org.json.JSONObject mfObj = new org.json.JSONObject();
		
		try{
			dbUtil = new DBUtil("CTS");
			String sql = "select * from CTS_MANAGEFOLDER where USER_DKEY = " + userId +" and USER_CURRENTDEPT = "+currentDept;
			rs = dbUtil.execQuery(sql);
			ResultSetMetaData rsMetaData = rs.getMetaData();
		
			while(rs.next()){
				mfObj = new org.json.JSONObject();
				mfObj.put("DKEY", rs.getString("DKEY"));
				mfObj.put("USER_DKEY", rs.getString("USER_DKEY"));
				
				
				mfObj.put("SELECT_DEPT_TYPE", rs.getString("SELECT_DEPT_TYPE"));
				
				mfObj.put("MANAGEFOLDER_NAME", rs.getString("MANAGEFOLDER_NAME"));
				mfObj.put("USER_CURRENTDEPT", rs.getString("USER_CURRENTDEPT"));
				
				mfObj.put("DEPTS_ID", rs.getString("DEPTS_ID"));
				
				mfArray.put(mfObj);
		    }
			org.json.JSONObject jsonRet = new org.json.JSONObject();
			jsonRet.put("details", mfArray);
			processJsonO(jsonRet);
		}
		catch(Exception ex) {
			ex.printStackTrace();
		}
		finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
	}
	
	public void cmd_getmainmenulist() throws Exception {
		JSONArray jArr = getMenuItemsList(CurrentESSession.getAttributeString("ctsUser", "") , true);
		processJsonA(jArr);
	}
	// reports menu >>
	public void cmd_getallreports() throws Exception {
		JSONArray jRet = new JSONArray();
		jRet = new CTSAction().getMenuItemsListForReports(token);
		processJsonA(jRet);
	}
	// reports menu <<
	
	public void cmd_getmenuidbyname() throws Exception {
		String data = getParamS("data", "");
		JSONObject jsonData = new JSONObject(data);
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		String menuName = jsonData.get("name").toString();
		String menuId = SqlTool.selectOneString("dPortal", "select dkey from csmenu where name = '" + menuName + "'");
		jsonRet.put("MenuId", menuId);
		processJsonO(jsonRet);
	}
	
	public void cmd_savesignaturedata() throws Exception {
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		try{
				String data = getParamS("data", "");
				JSONObject jsonObject = new JSONObject(data);
				
				String signatureName = jsonObject.getString("signatureName");
				String  signaturePin=jsonObject.getString("signaturePin");
				String signatureData= jsonObject.getString("signatureData");
			   String signatureType=jsonObject.getString("signatureType");
				
			   SignatureDBStore store = new SignatureDBStore();
				BufferedImage image = null;
				byte[] imageByte;
				BASE64Decoder decoder = new BASE64Decoder();
				imageByte =decoder.decodeBuffer(signatureData.split(",")[1]);
				ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
				image = ImageIO.read(bis);
				bis.close();
				// write the image to a file
				TmpFile tmpfile = TmpFile.createNew("image.png", "image.png", true);
				ImageIO.write(image, "png", tmpfile.getFileObject());
				File signatureImage = tmpfile.getFileObject();
				
				String certificateText = "";
				String certificatePwd = "";
				String userCode = CurrentESSession.getUserCode();
				File keyStoreFile = null;
				boolean showTitle = false;
				String signatureCount ="0";
//				if (CurrentESSession.getAttributeString("delegate_for", null) != null) {
//					userCode = CurrentESSession.getAttributeString("delegate_for", null);
//				}
				if(signatureType.equals("signature"))
				 signatureCount = SqlTool.selectOneString("dPortal", "select count(*) count from cssign where usercode ='"+userCode+"' and sign_type='signature'");
				if (signatureCount!=null &&  Integer.parseInt(signatureCount)>0) {
					jsonRet.put("d", "exception");
				} else {
						certificatePwd = "123456";
						 String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
						certificateText = url+"tempcert/99148d34d8afad3e0b182a1aa0d57b5086d941c04feab1d817a7513855ce2476.pfx";//signatureDBObj.getKeyStoreURI().getFileObject().getPath();
						keyStoreFile = new File(certificateText);
						store.addSignature(userCode, certificatePwd, "", showTitle, signaturePin,
								signatureImage, keyStoreFile, signatureName, signatureImage.getAbsolutePath(),signatureType);
						jsonRet.put("d", "");
					
			   
			   jsonRet.put("d", "done");
				
				}
			}
			catch(Exception ex) {
				ex.printStackTrace();
			}
		processJsonO(jsonRet);
		}
	
	
	public void cmd_savefollowuprules() throws Exception {
		String token = getParamS("token", "");
		String rulesId = getParamS("rulesId", "");
		String transferFromDept = getParamS("transferFromDept", "");
		String transferToDept = getParamS("transferToDept", "");
		String destinationDept = getParamS("destinationDept", "");
		String priority = getParamS("priority", "");
		String privacy = getParamS("privacy", "");
		String type = getParamS("type", "");
		String externalOrg = getParamS("externalOrg", "");

		try {
			FollowUpRules rules = null;
			if(rulesId.equals("")) {
				rules = new FollowUpRules();
			}else {
				rules = new FollowUpRules(rulesId);
			}
			rules.SaveFollowUpRules(transferFromDept, transferToDept, destinationDept, priority, privacy, type, externalOrg);

			JSONObject jAuditParam = new JSONObject();
			jAuditParam.put("RuleId", rulesId);
			jAuditParam.put("TransferFromDept", transferFromDept);
			jAuditParam.put("TransferToDept", transferToDept);
			jAuditParam.put("DestinationDept", destinationDept);
			jAuditParam.put("Priority", priority);
			jAuditParam.put("Privacy", privacy);
			jAuditParam.put("Type", type);
			jAuditParam.put("ExternalOrg", externalOrg);
//	    	ServicesUtil.callAuditTrail("", "", CurrentESSession.getUserCode(), jAuditParam.toString(), "HomeActions", "SaveFollowupRules");
			
		}catch(Exception e) {
			e.printStackTrace();
		}
		processJsonO(new JSONObject());
	}
	
	public void cmd_getfollowuprules() throws Exception {
		FollowUpRules rules = null;
		JSONArray jRet = new JSONArray();
		try {
			rules = new FollowUpRules();
			jRet = rules.GetFollowUpRules();
			
//	    	ServicesUtil.callAuditTrail("", "", CurrentESSession.getUserCode(), "", "HomeActions", "GetFollowupRules");
		}catch(Exception e) {
			e.printStackTrace();
		}
		processJsonA(jRet);
	}
	
	public void cmd_deletefollowuprules() throws Exception {
		FollowUpRules rules = null;
		JSONArray jRet = new JSONArray();
		String rulesId = getParamS("rulesId", "");
		try {
			rules = new FollowUpRules();
			JSONObject rule = rules.GetFollowUpRuleById(rulesId);
			rules.deleteFollowUpRules(rulesId);
			
//	    	ServicesUtil.callAuditTrail("", "", CurrentESSession.getUserCode(), rule.toString(), "HomeActions", "DeleteFollowupRules");
			
		}catch(Exception e) {
			e.printStackTrace();
		}
		processJsonA(jRet);
	}	
	
	public void cmd_clearnotifications() throws Exception {
		
			
			String transferId = getParamS("transferId", "");
			String count="0";
			JSONObject obj=new JSONObject();
				if(!transferId.isEmpty()){
					
					DBUtil db=null;
					try{
						db = new DBUtil("CTS");
						CTSNotificationsCenter.deleteNotificationofTransfer(transferId,db);
					 count=CTSNotificationsCenter.countNotifications("",db);
					}  catch (Exception e) {
						e.printStackTrace();
					}
					finally
					{
						DBUtil.close(db);
					}
					
					}
				obj.put("count", count);
				processJsonO(obj);	
				
		}
	
	public String getTopParent(String strDept, String strCTSSchema) throws Exception {
		String strTopParent = "";
		if ( (!(strDept.isEmpty()) && (strDept != null)) && (!(strCTSSchema.isEmpty()) && (strCTSSchema != null))) {
			DBUtil dbUtil = null;
			ResultSet rs = null;
			String tmpSep = "";
			String tpPrntSql = "WITH TopParent(ROLE_ID, PARENT_ROLE_ID)  AS ( " + 
					" SELECT ROLE_ID, PARENT_ROLE_ID FROM "+strCTSSchema+".CTS_ROLE_ORG_LAN WHERE ROLE_ID = " +strDept+
					" UNION ALL " +
					" SELECT t.ROLE_ID, t.PARENT_ROLE_ID FROM TopParent JOIN "+strCTSSchema+".CTS_ROLE_ORG_LAN t ON t.ROLE_ID =  TopParent.PARENT_ROLE_ID ) " +
					" SELECT ROLE_ID FROM TopParent WHERE PARENT_ROLE_ID ='1309' ";
			// System.out.println("\nHomeBOImpl - getTopParent - tpPrntSql : "+tpPrntSql);
			try {
				dbUtil = new DBUtil("CTS");
				rs = dbUtil.execQuery(tpPrntSql);
				
				while (rs.next()) {
					strTopParent = strTopParent + tmpSep + rs.getString("ROLE_ID");
					tmpSep = ",";
				}
				return strTopParent;
				
			} catch (Exception ex) {
				ex.printStackTrace();
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(dbUtil);
			}
		}

		return strTopParent;

	}
	
	public void cmd_saveusersurvey() throws Exception {
		String SurveyUser = getParamS("userId", "");
		String SurveyANS1 = getParamS("SurveyANS1", "");
		String Survey_ANS2 = getParamS("Survey_ANS2", "");
		String Survey_ANS3 = getParamS("Survey_ANS3", "");
		String chkSurvey2 = getParamS("chkSurvey2", "");
		String chkSurvey3 = getParamS("chkSurvey3", "");
//	    System.out.println("SaveUserSurvey I : " + SurveyUser + "/" + SurveyANS1 + "/" + Survey_ANS2 + "/" + Survey_ANS3);
//		System.out.println("SaveUserSurvey II : " + chkSurvey2 + "/" + chkSurvey3);
		
		if (chkSurvey2.equalsIgnoreCase("Survey2No")) { 			
			Survey_ANS2 = chkSurvey2;
		}
		
		if (chkSurvey3.equalsIgnoreCase("Survey3No")) { 			
			Survey_ANS3 = chkSurvey3;
		}
		
		if ( (Survey_ANS2 == null || (Survey_ANS2.equalsIgnoreCase("")))  && chkSurvey2.equalsIgnoreCase("Survey2Yes")) { 
			Survey_ANS2 = chkSurvey2; 			
		}
		
		if ( (Survey_ANS3 == null || (Survey_ANS3.equalsIgnoreCase("")))  && chkSurvey3.equalsIgnoreCase("Survey3Yes")) { 
			Survey_ANS3 = chkSurvey3;		
		}

		if ((SurveyUser != null && (!SurveyUser.equalsIgnoreCase("")))) { 			
			DBUtil db = null;
			PreparedStatement pst = null;
			String surveyINS = "INSERT INTO CTS_USER_SURVEY ( USER_ID, SURVEY_ANS_01, SURVEY_ANS_02, SURVEY_ANS_03 ) "
					+ " VALUES (" + SurveyUser + ",  N'" + SurveyANS1 + "',  N'" + Survey_ANS2 + "',  N'" 
					+ Survey_ANS3 + "' )"; 
			try {
				db = new DBUtil("CTS");
				pst = db.getConnection().prepareStatement(surveyINS);
				int srvyRes = pst.executeUpdate();
				if (srvyRes == 1)
					System.out.println("User Survey Saved Successfully !");
				else
					System.out.println("User Survey NOT Saved!");

			} catch (Exception exp) {
				System.out.println("HomeBOImpl - SaveUserSurvey Exception : " + exp.getMessage());
				exp.printStackTrace();
			} finally {
				DBUtil.closePrepareStatement(pst);
				DBUtil.close(db);
			}
		}
	}
	
	public boolean checkUserSurveyExist() throws Exception {
		ResultSet rs = null;
		DBUtil dbUtil = null;
		PreparedStatement ps = null;
		StringBuffer sb = new StringBuffer();
		try {
			dbUtil = new DBUtil("CTS");
			sb.append("SELECT * FROM  CTS_USER_SURVEY WHERE USER_ID="+CurrentCTSPreferences.getCtsUserId());
			ps = dbUtil.getConnection().prepareStatement(sb.toString());
			ps.executeQuery();
			rs = ps.executeQuery();
				if(rs.next()){
//					System.out.println("HomeBOImpl - checkUserSurveyExist - TRUE ");
					return true;
				}
		} catch (Exception exp) {
			System.out.println("HomeBOImpl - checkUserSurveyExist - Exception : " + exp.getMessage());
			exp.printStackTrace();
			throw new Exception();
		} finally {
			DBUtil.closePrepareStatement(ps);
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		return false;
	}

}
