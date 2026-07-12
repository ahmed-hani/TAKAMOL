package es.cls.ctsc.preference;

import static java.util.stream.Collectors.joining;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import org.json.JSONException;
import org.json.JSONObject;

import ects.cls.bo.organization.OrganizationBO;
import ects.srv.util.Utility;
import es.cls.CtsMenuHelper;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.exception.CTSException;
import es.cls.ctsc.objects.Preference;
import es.cls.ctsc.objects.RoleOrg;
import es.cls.data.core.CoreDao;
import es.cls.data.core.CsUserObject;
import es.cls.data.ctsc.CTSCDao;
import es.cls.data.ctsc.CtsPreferencesObject;
import es.cls.services.CTSCService; 

public class CurrentCTSPreferences
{
	public static String P_CTSUSER = "ctsUser";
	public static String P_CTSUSERID = "ctsUserId";
	public static String P_CTSUSERFULLNAME = "ctsUserFullName";
	public static String P_CTSHASMULTIDEPARTEMENT = "ctsHasMultiDepartment";
	public static String P_CTSACTIVEUSER = "ctsActiveUser";
	public static String P_CTSDEPARTMENT = "ctsDepartment";
	public static String P_CTSDEPARTMENT_AR = "ctsDepartment_ar";
	public static String P_CTSDEPARTMENT_ID = "ctsDepartmentID";
	public static String P_CTSDEPARTMENT_NUMBER = "ctsDepartmentNumber";
	public static String P_CTSDEPARTMENT_LABEL = "ctsDepartmentLabel";
	public static String P_CTSDEPARTMENTS = "ctsDepartments";
	public static String P_CTSRECEIVERDEPARTMENTS = "ctsReceiverDepartments";
	public static String P_CTSDELEGATIONMODE = "ctsDelegationMode";
	public static String P_CTSUSERCSS = "ctsUserCss";
	public static String P_USERPRIVACYLEVEL = "ctsUserPrivacyLevel";
	public static String P_USERPRIVACY = "ctsUserPrivacy";
	public static String P_MAXUSERPRIVACY = "ctsMaxUserPrivacy";
	public static String P_USERDEPARTMENTPRIVACY = "ctsUserDepartmentPrivacy";
	public static String P_USERSEARCHDEPART = "ctsUserSearchDepart";
	public static String P_SHOWHIJRI = "ctsShowHijri";
	public static String P_USERFIRSTNAME = "ctsUserFirstName";
	public static String P_USERFIRSTNAMEAR = "ctsUserFirstNameAr";
	public static String P_USERLASTNAME = "ctsUserLastName";
	public static String P_USERLASTNAMEAR = "ctsUserLastNameAr";
	public static String P_USERPHONENBR = "ctsUserPhoneNumber";
	public static String P_USERFAXNBR = "ctsUserFaxNumber";
	public static String P_USERMOBILE = "ctsUserMobile";
	public static String P_USEREMAIL = "ctsUserEMAIL";
	public static String P_DEFAULTDEPARTMENT = "ctsUserDefaultDepartment";
	public static String P_USERLANGUAGE = "ctsUserLanguage";
	public static String P_SRV_EMAIL = "ctsSrvEmail";
	public static String P_SRV_SMS = "ctsSrvSms";
	public static String P_CTS_DEPARTMENTS = "cts_user_departments";
	public static String P_CTS_IS_SECRETARY = "cts_user_is_secretary";
	public static String P_CTS_IS_MANAGER = "cts_user_is_manager";
	public static String P_CTS_IS_PERMISSION_MANAGER = "cts_user_is_permission_manager";
	public static String P_CTS_SECRECY = "cts_user_secrecy";
	public static String P_CTS_IS_SENDER = "cts_user_is_sender";
	public static String P_CTS_CREATE_OUTGOING = "cts_user_create_outgoing";
	public static String P_CTS_CREATE_INCOMING = "cts_user_create_incoming";
	public static String P_CTS_CREATE_CIRCULAR = "cts_user_create_circular";
	public static String P_CTS_CREATE_DECISION = "cts_user_create_decision";
	public static String P_CTS_SEND_ALL_EMP = "cts_send_all_emp";
	public static String P_IS_CAN_SEE_SENTALL = "cts_is_can_see_sentall";
	public static String P_IS_CAN_SEE_CLOSEALL = "cts_is_can_see_closeall";
	public static String P_CTS_IS_AMANA_ADMIN = "cts_amana_admin";
	public static String P_CTS_USER_ATTACHMENT_ORDER = "USER_ATTACHMENT_ORDER";
	public static String P_CTS_ADD_USER_ONLY_PERM = "cts_add_user_only_perm";
	public static String ADMIN_MENU_AMANAT = "adminMenuAmanat";
	public static String ADMIN_TYPE = "adminType";
	public static String P_CTS_WORKFLOW_BOX = "cts_workflow_box";
	public static String P_CTS_WORKFLOW_END = "cts_workflow_end";
	public static String P_CTS_WORKFLOW_REJECT = "cts_workflow_reject";
	public static String P_CTS_WORKFLOW_ACCEPT = "cts_workflow_accept";
	public static String P_CTS_WORKFLOW_RETURN = "cts_workflow_return";
	public static String P_CTS_CAN_SEE_DIGITAL_SIGN = "cts_can_see_digital_sign";
	public static String P_CTS_REPORT_VIEW_PERMISSION = "Report_view_permission";
	

	/**
	 * Hossam Mohammed
	 */
	public static String P_CTS_CAN_SEE_VERSIONS = "cts_can_see_versions";
	public static String P_CTS_ADD_SIGNETURE = "ADD_SIGNETURE";
	public static String P_CTS_WITHOUT_PRINT_WATERMARK = "cts_without_print_watermark";
	public static String P_DOWNLOAD_STC_SIGN= "DOWNLOAD_STC_SIGN";
	public static String P_CAN_UPDATE_PERSON= "CAN_UPDATE_PERSON";

	public static String P_CTS_IS_PRINT_PERMISSION = "cts_is_print_permission";
	public static String P_CTS_VIEW_ATTACHMENT = "cts_view_attachment";
	public static String P_MANAGECORRESPONDENCE = "cts_managecorrespondence";
	public static String P_CTS_DMS_ACCESS = "cts_dms_access";
	public static String P_CTS_IS_SENDOUTGOING_PERMISSION = "cts_is_sendOutgoing_permission";
	
	public static String P_DB_TYPE = "cts_db_type";
	public static String P_CTS_IS_RECEIVER = "cts_user_is_receiver";
	public static String P_COORDINATOR = "iscoordinator";
	public static String P_BRANCH_ID = "branch_id";
	public static String P_SUB_BRANCH_ID = "sub_branch_id";
	public static String P_IS_MANAGER = "is_manager";
	public static String P_E_NOTIFICATION = "e_notification";
	public static String CTS_USER_MENUS = "ctsUserMenus";
	public static String P_DAEM_BRANCH_NAME = "cts_daem_branch_name";

	////// ahmed add this to seprate control

	public static String P_CTS_POSITION = "user_POSITION";
	public static String P_CTS_USER_IS_SECRETARY = "USER_IS_SECRETARY";
	public static String P_CTS_USER_IS_MANAGER = "USER_IS_MANAGER";
	public static String P_CTS_USER_SEARCH_ALL = "USER_SEARCH_ALL";
	public static String P_CTS_USER_ACCESS_ALL = "USER_ACCESS_ALL";
	public static String P_CTS_USER_SEARCH_ALL_PRIVATE = "user_SEARCH_ALL_PRIVATE";
	public static String P_CTS_USER_ACCESS_ALL_PRIVATE = "user_ACCESS_ALL_PRIVATE";
	public static String P_CTS_USER_ACCESS_ALL_BRANCHES = "user_ACCESS_ALL_BRANCHES";
	public static String P_CTS_USER_TASDED_ALL = "USER_TASDED_ALL";
	public static String P_CTS_USER_TASDED_ALL_PRIVATE = "USER_TASDED_ALL_PRIVATE";
	public static String P_CTS_USER_WITHDRAWAL = "USER_WITHDRAWAL";
	public static String P_CTSDEPARTMENT_TYPE = "DEPARTMENT_TYPE";
	public static String SEARCH_ALL_BRANCH = "SEARCH_ALL_BRANCH";
	public static String SEARCH_ALL_ORG = "SEARCH_ALL_ORG";
	public static String SEARCH_ALL_GEN_DEPT = "SEARCH_ALL_GEN_DEPT";
	public static String USER_BRANCH_ID = "USER_BRANCH_ID";
	public static String GENERAL_SEARCH_PERMISSION = "GENERAL_SEARCH_PERMISSION";
	public static String LETTER_DEPARTMENT = "LETTER_DEPARTMENT";
	public static Preference preference;
	public static Map<String, String> draftRoutingTable = new HashMap<String, String>();
	public static CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
	public static String appName = "";
	public static String mmsRole = "MMSRole";
 
	public static void process() throws Exception {

		if (CurrentESSession.isGuestUser()) {
			throw new CTSException("ERR_DISCONNECTED");
		}
		

		long userId = Long.valueOf(CurrentESSession.getAttributeString("userkey", ""));
		if(isDelegationMode())
		{
			userId = Long.valueOf(CurrentESSession.getAttributeString("delegated_by", ""));
			CurrentESSession.setAttribute("delegate_for", CurrentESSession.getAttributeString("delegate_for", ""));
		}
		else
		{
			CurrentESSession.setAttribute("delegate_for", null);
		}
		
    	DBUtil db = null;
    	ResultSet res = null;

		try
		{
			
			String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();			
			String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			String delegationMode = "0";
			db = new DBUtil("dPortal");
			res = db.execQuery(" SELECT  * FROM CSUSER WHERE DKEY = " + userId);  
			Map map = getResultSetMetaData(res);
//	    	if("1".equals(map.get("DELEGATE_MODE")))
//	    	{
//	    		String delegateFor = (String) map.get("DELEGATE_FOR");
//	    		res = db.execQuery(" SELECT  * FROM csuser_delegation WHERE usercode  = '" + delegateFor.toLowerCase()+"'");  
//	    		CurrentESSession.loadUserInfo(delegateFor.toLowerCase());
//	    		HashMap mapDelegate = (HashMap) getResultSetMetaData(res);
//	    		setUserPreferences(mapDelegate);
//	    		CurrentESSession.setAttribute("ctsDelegationMode", "true");
//	    		CurrentESSession.setAttribute("delegate_for",map.get("USERCODE"));
//	    		CurrentESSession.setAttribute("delegated_by",mapDelegate.get("DKEY"));
//	    		CurrentESSession.setAttribute("delegation_privacy", mapDelegate.get("REQUIRED_PRIVACY"));
//	    		CurrentESSession.setAttribute("delegation_all_enabled", mapDelegate.get("ALL_ENABLED"));
//	    		CurrentESSession.setAttribute("delegation_inbox_enabled", mapDelegate.get("INBOX_ENABLED"));
//	    		CurrentESSession.setAttribute("delegation_sent_enabled", mapDelegate.get("SENT_ENABLED"));
//	    		CurrentESSession.setAttribute("delegation_draft_enabled", mapDelegate.get("DRAFT_ENABLED"));
//	    		CurrentESSession.setAttribute("delegation_can_sign", mapDelegate.get("CANSIGN"));
//	    	}
//	    	else
//	    	{
//	    		CurrentESSession.setAttribute("ctsDelegationMode", "");
	    		setUserPreferences(map);
//	    	}
		
		String usercode = CurrentESSession.getAttributeString(P_CTSUSER, "");
		String userKey = CurrentESSession.getAttributeString(P_CTSUSERID, "");
		
		DBUtil dbUtil = null;
		String dbType = null;
		try {
			dbUtil = new DBUtil();
			dbType = dbUtil.getJDBCDriverInfo().getDBType().getType();
			CurrentESSession.setAttribute(P_DB_TYPE, dbType.toLowerCase());
			if(dbType.equalsIgnoreCase("sqlserver")) {
				ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();			
				portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();	
			}
		} finally {
			if(dbUtil != null)
				DBUtil.close(dbUtil);
		}
		CurrentESSession.setAttribute("ctsSchema", ctsSchema);
		CurrentESSession.setAttribute("portalSchema", portalSchema);
		
		// select * from CTS.dbo.CTS_PREFERENCES
//		res = db.execQuery(" select * from "+ctsSchema+".CTS_PREFERENCES where USER_NAME = '" + usercode + "' ");

		res = db.execQuery(" select * from "+ctsSchema+".CTS_PREFERENCES "
				+ " where USER_NAME = '" + usercode + "' "
				+ " and default_department in (select name from "+portalSchema+".csrole "
				+ " where dkey in (select rolekey "
				+ " from "+portalSchema+".csuserroles "
				+ " where userkey = "+userId+" and active in ('true', '1')) and dkey >= 600)");
		
		preference = getDepartmentPreference(getResultSetMetaData(res));
		/*
		String deptName = "";
		if (!preference.getDefaultDepartment().isEmpty()) 
		{
			// User already has a default department
			deptName = preference.getDefaultDepartment();
		} 
	      StringBuilder  query = new StringBuilder();
          if(!deptName.isEmpty()){
              query.append(" select r.*, b.branch_name as BRANCH_NAME, bl.mapping_id as DAEM_BRANCH_ID from csrole r ");
              query.append(" join "+ctsSchema+".cts_lookup_branch b on r.branch_id = b.branch_id ");
              query.append(" left join "+ctsSchema+".cts_daem_branch_lkp bl on b.branch_id = bl.mapping_id  ");
              query.append(" where r.name = '" + deptName + "' ");                



              res = db.execQuery(query.toString());        
              setCurrentDeptPreferences(getResultSetMetaData(res) , deptName);
              deptName = CurrentESSession.getAttributeString("CurrentRole", "");
      
          }else{
        	  query.append("SELECT ");
        	  if(dbType.equalsIgnoreCase("sqlserver")) {
        		  query.append(" TOP 1 ");
        	  }
              query.append(" R.* , B.BRANCH_ID AS BRANCH_NAME , LP.MAPPING_ID AS DAEM_BRANCH_ID FROM CSUSERROLES UR  ");
              query.append(" INNER JOIN CSROLE R ON (R.DKEY = UR.ROLEKEY) INNER JOIN "+ctsSchema+".CTS_LOOKUP_BRANCH B ON (B.BRANCH_ID = R.BRANCH_ID) ");
              query.append(" LEFT JOIN "+ctsSchema+".CTS_DAEM_BRANCH_LKP LP ON (B.BRANCH_ID = LP.BRANCH_ID) ");
              query.append(" WHERE UR.USERKEY = "+userKey+" AND UR.ACTIVE = 'true' ");
        	  if(!dbType.equalsIgnoreCase("sqlserver")) {
        		  query.append(" AND ROWNUM = 1");
        	  }
              res = db.execQuery(query.toString());   
              
              setCurrentDeptPreferences(getResultSetMetaData(res) , deptName);
              deptName = CurrentESSession.getAttributeString("CurrentRole", "");



              // User doesn't have a default department, so we insert a new record
              // in CTS_PREFERENCES with the current department
              Preference newPreference = new Preference();
              newPreference.setAttribute("USER_NAME", usercode);
              newPreference.setAttribute("DEFAULT_DEPARTMENT", deptName);
              newPreference.save();
              
              preference = newPreference;
          }
		long roleId = Long.valueOf(CurrentESSession.getAttributeString(P_CTSDEPARTMENT_ID, ""));
		*/
		
		// fix preferences -->
		JSONObject defaultDepartment = new Utility().getDefaultDepartment(userKey);
		String deptName = defaultDepartment.getString("defaultDepartment");
		if(defaultDepartment.getBoolean("savePreferences")) {
			new Utility().saveDefaultDepartment(usercode, deptName);
		}
		
		StringBuffer query = new StringBuffer();
		query.append(" select r.*, b.branch_name as BRANCH_NAME, bl.mapping_id as DAEM_BRANCH_ID from csrole r ");
		query.append(" join "+ctsSchema+".cts_lookup_branch b on r.branch_id = b.branch_id ");
		query.append(" left join "+ctsSchema+".cts_daem_branch_lkp bl on b.branch_id = bl.mapping_id  ");
		query.append(" where r.name = '" + deptName + "' ");                
		res = db.execQuery(query.toString());        
		setCurrentDeptPreferences(getResultSetMetaData(res) , deptName);
		// fix preferences <--

		long roleId = Long.valueOf(CurrentESSession.getAttributeString(P_CTSDEPARTMENT_ID, ""));
		
		if(dbType.equalsIgnoreCase("sqlserver")) {
	    	res = db.execQuery(" select ISNULL(ur.privacy,1) as PRIVACYID, ur.* from csuserroles ur where userkey = " + userKey + " and rolekey = " + roleId);			
		}
		else {
	    	res = db.execQuery(" select NVL(ur.privacy,1) as PRIVACYID, ur.* from csuserroles ur where userkey = " + userKey + " and rolekey = " + roleId);			
		}
				setUserRolePreferences(getResultSetMetaData(res));
	
				String ctsUserSearchDepart ="";// UserSearch.getUserSearchDepartment(usercode);
		CurrentESSession.setAttribute(P_USERSEARCHDEPART, ctsUserSearchDepart);
		//CurrentESSession.setAttribute(P_DB_TYPE, "oracle");
		
				//processCTSUserDepartement
				StringBuilder query2 = new StringBuilder();
				query2.append(" select distinct (ROLE_NAME) ,ROLENAME_AR ,ROLENAME_EN , DKEY as CSUKFIELD from "+ctsSchema+".CTS_ROLE_ORG_LAN ");
				query2.append(" where ROLE_NAME in (SELECT CR.NAME FROM "+portalSchema+".CSUSERROLES CU , "+portalSchema+".CSROLE CR ");
				query2.append(" WHERE CU.ROLEKEY = CR.DKEY AND CU.USERKEY = "+userKey+") AND "+ "IS_DISABLE" + " in ('false') ");
	
				res = db.execQuery(query2.toString());
				List<JSONObject> userDeptMetadata = getResultSetMetaDataAsObj(res);

				UserAPI userAPI = new UserAPI(usercode);
				
				if(userDeptMetadata!= null && userDeptMetadata.size() > 0){
				
					String roleNames = userDeptMetadata.stream().map(ob -> {
						try {
							return "'" + ob.getString("ROLE_NAME") + "'";
						} catch (JSONException e) {
							return "";
						}
					}).collect(joining(","));
					
					final String deptN = deptName;
					String defaultDept = userDeptMetadata.stream().map(obj -> {
						try {
							return obj.getString("ROLE_NAME");
						} catch (JSONException e) {
							return "";
						}
					}).filter(s -> s.trim().equalsIgnoreCase(deptN)).findFirst().orElse("");
					
					CurrentESSession.setAttribute(P_CTSDEPARTMENTS, roleNames);
					CurrentESSession.setAttribute("userroles", roleNames);
					CurrentESSession.setAttribute(P_CTSRECEIVERDEPARTMENTS, "");
		
					
					if ((defaultDept == null || defaultDept.equalsIgnoreCase("")) || !roleNames.contains(defaultDept)){				
						db.executeUpdate("update "+ctsSchema+".CTS_PREFERENCES set DEFAULT_DEPARTMENT=" + "'" + defaultDept + "'"
								+ " where USER_NAME=" + "'" + userAPI.getUser().getUserCode() + "'");
						db.commit();
					}			
					
					CurrentESSession.setAttribute(P_CTSDEPARTMENT, defaultDept);
					
					HashMap<String, String> rolesnames = new HashMap();
					userDeptMetadata.stream().forEach(obj -> {
						if (CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("EN"))
							try {
								rolesnames.put(obj.getString("ROLE_NAME"), obj.getString("ROLENAME_EN"));
							} catch (JSONException e) {
							}
						else
							try {
								rolesnames.put(obj.getString("ROLE_NAME"), obj.getString("ROLENAME_AR"));
							} catch (JSONException e) {
							}
					});
					
					CurrentESSession.setAttribute(P_CTS_DEPARTMENTS, rolesnames);
					
					if (rolesnames.containsValue(ADMIN_MENU_AMANAT))
						CurrentESSession.setAttribute(P_CTS_IS_AMANA_ADMIN, "true");
					CurrentESSession.setAttribute(P_CTS_IS_AMANA_ADMIN, "true");
					

				processCTSUserMenus(userAPI, deptName);
				setAdminType();
			}else {
				deptName = mmsRole;
				RoleAPI roleAPI = new RoleAPI(deptName);
				roleId = roleAPI.getRole().getRoleID();
				CurrentESSession.setAttribute(P_DB_TYPE, "sqlserver");
				CurrentESSession.setAttribute(P_CTSDEPARTMENTS, deptName);
//				CurrentESSession.setAttribute(P_CTS_DEPARTMENTS, deptName);
				CurrentESSession.setAttribute("userroles", deptName);
				CurrentESSession.setAttribute(P_CTSRECEIVERDEPARTMENTS, "");
				CurrentESSession.setAttribute(P_CTSDEPARTMENT, deptName);
				CurrentESSession.setAttribute(P_CTSDEPARTMENT_ID, roleId+"");
				CurrentESSession.setAttribute("ctsDepartment_ar", "");
				Map<String, String> depts = new HashMap<String, String>();
				depts.put(roleId+"", "");
				CurrentESSession.setAttribute(P_CTS_DEPARTMENTS, depts);
				processCTSUserMenus(userAPI, deptName);
			}
//			}else{
//				throw new CTSException("ERR_ACCESSDENIED", new Object[] { usercode });
//			}
		}catch(Exception e){
			e.printStackTrace();
		}finally{
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
	}
	
	//MBA
	private static void processCTSUserDepartement(String userKey,String userCode, String defaultDepart) throws Exception {
		ObjectList<RoleOrg> departments = getUserDepartements(userKey,true);
//	MBA	ObjectList<RoleOrg> receivingDepartments = getUserReceiverDepartements(userAPI);

		CurrentESSession.setAttribute(P_CTSHASMULTIDEPARTEMENT, Boolean.valueOf(departments.size() > 1));
		if (departments.size() > 0) {
			String roleNames = "";
			String receivingRoleNames = "";
			for (int i = 0; i < departments.size(); i++) {
				RoleOrg role = (RoleOrg) departments.get(i);
				if (i == 0) {
					roleNames = roleNames + "'" + role.getRoleName() + "'";
				} else {
					roleNames = roleNames + ",'" + role.getRoleName() + "'";
				}
			}
			CurrentESSession.setAttribute(P_CTSDEPARTMENTS, roleNames);
			CurrentESSession.setAttribute("userroles", roleNames);

			String dept = ((RoleOrg) departments.get(0)).getRoleName();
			if (defaultDepart.length() > 0) {
				for (RoleOrg role : departments) {
					if (defaultDepart.trim().equals(role.getRoleName().trim())) {
						dept = role.getRoleName();
						break;
					}
				}
			}

			CurrentESSession.setAttribute(P_CTSRECEIVERDEPARTMENTS, "");
			if ((defaultDepart == null || defaultDepart.equalsIgnoreCase("")) || !roleNames.contains(defaultDepart)) {
				try {
					SqlTool.execute("CTS", "update CTS_PREFERENCES set DEFAULT_DEPARTMENT=" + "'" + dept + "'"
							+ " where USER_NAME=" + "'" + userCode + "'");
				} catch (Exception ex) {
					ex.printStackTrace();
				}
			}
			CurrentESSession.setAttribute(P_CTSDEPARTMENT, dept);

		} else {
			throw new CTSException("ERR_ACCESSDENIED", new Object[] { userCode });
		}
	}
  
	private static void setUserPreferences(Map<String, String> metadata) {
		
			CurrentESSession.setAttribute(P_CTSUSERID, metadata.get("DKEY"));
			CurrentESSession.setAttribute(P_CTSUSER, metadata.get("USERCODE"));
			CurrentESSession.setAttribute(P_CTSACTIVEUSER, metadata.get("USERCODE"));
			CurrentESSession.setAttribute(P_USERPRIVACYLEVEL, metadata.get("PRIVACY"));
			CurrentESSession.setAttribute(P_SHOWHIJRI, metadata.get("SHOWHIJRI"));
			CurrentESSession.setAttribute(P_CTS_POSITION, metadata.get("POSITION"));
			CurrentESSession.setAttribute(P_CTS_USER_IS_SECRETARY, metadata.get("IS_SECRETARY"));
			CurrentESSession.setAttribute(P_CTS_USER_IS_MANAGER, metadata.get("IS_MANAGER"));
			CurrentESSession.setAttribute(P_CTS_USER_ACCESS_ALL, metadata.get("ACCESS_ALL"));
			CurrentESSession.setAttribute(P_CTS_USER_ACCESS_ALL_PRIVATE, metadata.get("ACCESS_ALL_PRIVATE"));
			CurrentESSession.setAttribute(P_CTS_USER_SEARCH_ALL, metadata.get("SEARCH_ALL"));
			CurrentESSession.setAttribute(P_CTS_USER_SEARCH_ALL_PRIVATE, metadata.get("SEARCH_ALL_PRIVATE"));
			CurrentESSession.setAttribute(P_CTS_USER_TASDED_ALL, metadata.get("TASDED_ALL"));
			CurrentESSession.setAttribute(P_CTS_USER_TASDED_ALL_PRIVATE, metadata.get("TASDED_ALL_PRIVATE"));
			CurrentESSession.setAttribute(P_CTS_USER_WITHDRAWAL, metadata.get("WITHDRAWAL"));
			CurrentESSession.setAttribute(P_USERFIRSTNAME, metadata.get("FIRSTNAME"));
			CurrentESSession.setAttribute(P_USERLASTNAME, metadata.get("LASTNAME"));
			CurrentESSession.setAttribute(P_USERFIRSTNAMEAR, metadata.get("FIRSTNAME_AR"));
			CurrentESSession.setAttribute(P_USERLASTNAMEAR, metadata.get("LASTNAME_AR"));
			CurrentESSession.setAttribute(P_USERPHONENBR, metadata.get("PHONENBR"));
			CurrentESSession.setAttribute(P_USERFAXNBR, metadata.get("FAXNBR"));
			CurrentESSession.setAttribute(P_USERMOBILE, metadata.get("MOBILE"));
			CurrentESSession.setAttribute(P_USEREMAIL, metadata.get("EMAIL"));
			CurrentESSession.setAttribute(P_SRV_SMS, metadata.get("SRV_SMS"));
			CurrentESSession.setAttribute(P_SRV_EMAIL, metadata.get("SRV_EMAIL"));
			CurrentESSession.setAttribute("one_inbox", metadata.get("ONE_INBOX"));
			CurrentESSession.setAttribute(SEARCH_ALL_BRANCH, metadata.get("SEARCH_ALL_BRANCH"));
			CurrentESSession.setAttribute(SEARCH_ALL_ORG, metadata.get("SEARCH_ALL_ORG"));
			CurrentESSession.setAttribute(SEARCH_ALL_GEN_DEPT, metadata.get("SEARCH_ALL_GEN_DEPT"));
			CurrentESSession.setAttribute(USER_BRANCH_ID, metadata.get("BRANCH_ID"));
			
			String language = metadata.get("LANGUAGE");
			CurrentESSession.setAttribute("language1", language);
			CurrentESSession.setAttribute(P_USERLANGUAGE, language);
			
			if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("en")){
		    	CurrentESSession.setAttribute("ctsUserLanguageForm", " ");
				CurrentESSession.setAttribute("ctsUserLanguageForm", "");
			}
		    else{
		    	CurrentESSession.setAttribute("ctsUserLanguageForm", "_AR");
			}		

		String lastNameAr= metadata.get("LASTNAME_AR");
		if(lastNameAr ==null)
			lastNameAr=" ";
		if (language.equalsIgnoreCase("ar")) {
			CurrentESSession.setAttribute(P_CTSUSERFULLNAME, metadata.get("FIRSTNAME_AR") + " "
					+ lastNameAr);
		} else {
			CurrentESSession.setAttribute(P_CTSUSERFULLNAME,
					metadata.get("FIRSTNAME") + " " + metadata.get("LASTNAME"));
		}

			CurrentESSession.setAttribute(P_COORDINATOR, "false");
			CurrentESSession.setAttribute(P_CTSUSERCSS, "Blue");
	}
  
	private static void setCurrentDeptPreferences(Map<String, String> deptMetadata , String deptName) {
		
		
		String depNumber = (deptMetadata.get("ROLE_NUMBER") == null ? deptMetadata.get("DKEY") : deptMetadata.get("ROLE_NUMBER")).toString();
		
		// Start setting current department preferences
		CurrentESSession.setAttribute(P_CTSDEPARTMENT_ID, deptMetadata.get("DKEY"));
		CurrentESSession.setAttribute(P_CTSDEPARTMENT_LABEL, deptMetadata.get("DESCRIPTION"));
		CurrentESSession.setAttribute(P_CTSDEPARTMENT_NUMBER, depNumber);
		CurrentESSession.setAttribute("P_BRANCH_NAME", deptMetadata.get("BRANCH_NAME"));
		CurrentESSession.setAttribute(P_DAEM_BRANCH_NAME, deptMetadata.get("DAEM_BRANCH_ID"));
		CurrentESSession.setAttribute(P_DEFAULTDEPARTMENT, deptMetadata.get("NAME"));
		CurrentESSession.setAttribute("CurrentRole", deptMetadata.get("NAME"));
		CurrentESSession.setAttribute(P_BRANCH_ID, deptMetadata.get("BRANCH_ID"));
		CurrentESSession.setAttribute(P_SUB_BRANCH_ID, deptMetadata.get("SUB_BRANCH_ID"));
		CurrentESSession.setAttribute(P_CTSDEPARTMENT_AR, deptMetadata.get("DESCRIPTION_AR"));
		CurrentESSession.setAttribute(P_CTSDEPARTMENT_TYPE, deptMetadata.get("TYPE"));
	}
	
	private static void setUserRolePreferences(Map<String, String> userRolesMetadata)
	{
		
		if(isDelegationMode())
		{
			
			String privacy = CurrentESSession.getAttributeString("delegation_privacy", "1");
			String[] parts = privacy.split(",");
			 privacy = parts[parts.length - 1];
			CurrentESSession.setAttribute(P_USERDEPARTMENTPRIVACY, privacy);
		}
		else
		{
			CurrentESSession.setAttribute(P_USERDEPARTMENTPRIVACY, userRolesMetadata.get("PRIVACYID"));
		}
		
		String strucReceiver = userRolesMetadata.get("STRUC_RECEIVER");
		String strucSender = userRolesMetadata.get("STRUC_SENDER");
		
		String Report_view_permission = userRolesMetadata.get("REPORT_VIEW_PERMISSION");

		
		CurrentESSession.setAttribute(P_CTS_IS_MANAGER, userRolesMetadata.get("IS_MANAGER"));
		CurrentESSession.setAttribute(P_CTS_IS_PERMISSION_MANAGER, userRolesMetadata.get("IS_PERMISSION_MANAGER"));
		CurrentESSession.setAttribute(P_CTS_SECRECY, userRolesMetadata.get("SECRECY"));
		CurrentESSession.setAttribute(P_CTS_IS_SECRETARY, userRolesMetadata.get("IS_SECRETARY"));
		CurrentESSession.setAttribute(P_CTS_IS_SENDER, strucSender != null && (strucSender.equalsIgnoreCase("true") || strucSender.equalsIgnoreCase("1")) ? "true" : "false");
		CurrentESSession.setAttribute(P_CTS_IS_RECEIVER, strucReceiver != null && (strucReceiver.equalsIgnoreCase("true") || strucReceiver.equalsIgnoreCase("1")) ? "true" : "false");
		
		CurrentESSession.setAttribute(P_CTS_REPORT_VIEW_PERMISSION , Report_view_permission != null && (Report_view_permission.equalsIgnoreCase("true") || Report_view_permission.equalsIgnoreCase("1")) ? "true" : "false");

		CurrentESSession.setAttribute(P_CTS_CREATE_OUTGOING, userRolesMetadata.get("CREATE_OUTGOING"));
		CurrentESSession.setAttribute(P_CTS_CREATE_INCOMING, userRolesMetadata.get("CREATE_INCOMING"));
		CurrentESSession.setAttribute(P_CTS_CREATE_CIRCULAR, userRolesMetadata.get("CREATE_CIRCULAR"));
		CurrentESSession.setAttribute(P_CTS_CREATE_DECISION, userRolesMetadata.get("CREATE_DECISION"));
		CurrentESSession.setAttribute(P_IS_MANAGER, userRolesMetadata.get("IS_MANAGER"));
		CurrentESSession.setAttribute(P_E_NOTIFICATION, userRolesMetadata.get("E_NOTIFICATIONS"));
		CurrentESSession.setAttribute(P_CTS_SEND_ALL_EMP, userRolesMetadata.get("SEND_ALL_EMP"));
		CurrentESSession.setAttribute(P_CTS_WITHOUT_PRINT_WATERMARK, (userRolesMetadata.get("WITHOUT_PRINT_WATERMARK") != null)?userRolesMetadata.get("WITHOUT_PRINT_WATERMARK").trim():"false");
		CurrentESSession.setAttribute(P_DOWNLOAD_STC_SIGN, (userRolesMetadata.get("download_stcsign_doc") != null)?userRolesMetadata.get("download_stcsign_doc").trim():"false");
		CurrentESSession.setAttribute(P_CAN_UPDATE_PERSON, (userRolesMetadata.get("CAN_UPDATE_PERSON") != null)?userRolesMetadata.get("CAN_UPDATE_PERSON").trim():"false");
		CurrentESSession.setAttribute(P_CTS_IS_PRINT_PERMISSION, userRolesMetadata.get("IS_PRINT_PERMISSION"));
		CurrentESSession.setAttribute(P_CTS_VIEW_ATTACHMENT, userRolesMetadata.get("VIEW_ATTACHMENT"));
		CurrentESSession.setAttribute(P_MANAGECORRESPONDENCE , userRolesMetadata.get("MANAGECORRESPONDENCE"));
		CurrentESSession.setAttribute(P_CTS_DMS_ACCESS, userRolesMetadata.get("DMS_ACCESS"));
		CurrentESSession.setAttribute(P_CTS_CAN_SEE_VERSIONS, userRolesMetadata.get("CAN_SEE_VERSIONS"));
		CurrentESSession.setAttribute(P_CTS_SECRECY, userRolesMetadata.get("SECRECY"));
		CurrentESSession.setAttribute(P_CTS_IS_SENDOUTGOING_PERMISSION, userRolesMetadata.get("IS_SEND_OUTGOING"));
		CurrentESSession.setAttribute(P_IS_CAN_SEE_SENTALL, userRolesMetadata.get("IS_CAN_SEE_SENTALL"));
		CurrentESSession.setAttribute(P_IS_CAN_SEE_CLOSEALL, userRolesMetadata.get("IS_CAN_SEE_CLOSEALL"));
		CurrentESSession.setAttribute(P_CTS_ADD_USER_ONLY_PERM, userRolesMetadata.get("ADD_USER_ONLY_PERM"));
		CurrentESSession.setAttribute(GENERAL_SEARCH_PERMISSION, userRolesMetadata.get("GENERAL_SEARCH_PERMISSION"));
		CurrentESSession.setAttribute(P_CTS_WORKFLOW_BOX, userRolesMetadata.get("WORKFLOW_BOX"));
		CurrentESSession.setAttribute(P_CTS_WORKFLOW_END, userRolesMetadata.get("WORKFLOW_END"));
		CurrentESSession.setAttribute(P_CTS_WORKFLOW_REJECT, userRolesMetadata.get("Workflow_Reject"));
		CurrentESSession.setAttribute(P_CTS_WORKFLOW_ACCEPT, userRolesMetadata.get("WORKFLOW_ACCEPT"));
		CurrentESSession.setAttribute(P_CTS_WORKFLOW_RETURN, userRolesMetadata.get("WORKFLOW_RETURN"));
		CurrentESSession.setAttribute(P_CTS_CAN_SEE_DIGITAL_SIGN, userRolesMetadata.get("CAN_SEE_DIGITAL_SIGN"));
		
	}
/*  public static void process()
		  throws Exception
  {
	  if (CurrentESSession.isGuestUser()) {
		  throw new CTSException("ERR_DISCONNECTED");
	  }
	  String ctsuser = getCtsUser();
	  userapi = new UserAPI(ctsuser);
	  preference  = getCTSUserPreference(ctsuser) ;
	  long  ctsuserID = userapi.getUser().getUserID();
	  String  ctsuserIDStr = String.valueOf(userapi.getUser().getUserID());
	  
	  CurrentESSession.setAttribute(P_CTSACTIVEUSER, ctsuser);
	  
	  CurrentESSession.setAttribute(P_CTSUSERID, ctsuserIDStr);
	  
	  String userPrivacyLevel = UserPrivacy.getUserPrivacyLevel(ctsuser);
	  CurrentESSession.setAttribute(P_USERPRIVACYLEVEL, userPrivacyLevel);
	  
	  String maxUserPrivacy = getMaxUserPrivacy(ctsuserID);
	  CurrentESSession.setAttribute(P_MAXUSERPRIVACY, maxUserPrivacy);
	  
	  getUserPrefrence(ctsuserID);
	  String deptName = "";
	  String[] userInf = null;
	  if(!preference.getDefaultDepartment().isEmpty())
	  {
		  RoleAPI roleAPI = new RoleAPI(preference.getDefaultDepartment());
		  long roleId = roleAPI.getRole().getRoleID();
		  long branchId = roleAPI.getRole().getsRoleBranchID();
		  roleAPI.getRole().getRoleDescr();
		  userInf =  SqlTool.selectOneRecordToStringArray("dPortal", "SELECT SUB_BRANCH_ID, ROLE_NUMBER, DESCRIPTION_AR, NAME From CSROLE WHERE DKEY ="+roleId, 4);
		  CurrentESSession.setAttribute(P_BRANCH_ID, branchId);
		  CurrentESSession.setAttribute(P_SUB_BRANCH_ID, userInf[0]);
		  
		  
		  String depNumber = (userInf[1] == null ? roleId : userInf[1]).toString();
		  CurrentESSession.setAttribute(P_CTSDEPARTMENT_NUMBER, depNumber);
		  
		  String daemBranchId = SqlTool.selectOneString("CTS", "SELECT branch_name FROM cts_daem_branch_lkp WHERE mapping_id = '"+branchId+"'");
		  String branchName = SqlTool.selectOneString("CTS", "SELECT BRANCH_NAME FROM CTS_LOOKUP_BRANCH  where BRANCH_ID  = '"+branchId+"'");
		  CurrentESSession.setAttribute("P_BRANCH_NAME", branchName);
		  CurrentESSession.setAttribute(P_DAEM_BRANCH_NAME, daemBranchId);
		  
		  deptName = userInf[3];
	  }
	  CurrentESSession.setAttribute(P_DEFAULTDEPARTMENT, deptName);
	  
	  JSONObject json = new JSONObject();
	  json = getUserBasicInfo(ctsuser);
	  
	  String firstName = json.getString("firstName");
	  CurrentESSession.setAttribute(P_USERFIRSTNAME, firstName);
	  
	  String lastName = json.getString("lastName");
	  CurrentESSession.setAttribute(P_USERLASTNAME, lastName);
	  
	  String firstNameAr = json.getString("firstNameAr");
	  CurrentESSession.setAttribute(P_USERFIRSTNAMEAR, firstNameAr);
	  
	  String lastNameAr = json.getString("lastNameAr");
	  CurrentESSession.setAttribute(P_USERLASTNAMEAR, lastNameAr);
	  
	  String phonenbr = json.getString("phonenbr");
	  CurrentESSession.setAttribute(P_USERPHONENBR, phonenbr);
	  
	  String faxnbr = json.getString("faxnbr");
	  CurrentESSession.setAttribute(P_USERFAXNBR, faxnbr);
	  
	  String mobile = json.getString("mobile");
	  CurrentESSession.setAttribute(P_USERMOBILE, mobile);
	  
	  String email = json.getString("email");
	  CurrentESSession.setAttribute(P_USEREMAIL, email);
	  
	  String srv_sms = json.getString("srv_sms");
	  CurrentESSession.setAttribute(P_SRV_SMS, srv_sms);
	  
	  String srv_email = json.getString("srv_email");
	  CurrentESSession.setAttribute(P_SRV_EMAIL, srv_email);
	  
	  String one_inbox = json.getString("one_inbox");
	  CurrentESSession.setAttribute("one_inbox", one_inbox);
	  
	  String language = json.getString("language");
	  CurrentESSession.setAttribute("language1", language);
	  CurrentESSession.setAttribute(P_USERLANGUAGE, language);
	  
	  if (language.equalsIgnoreCase("ar"))
	  {
		  CurrentESSession.setAttribute(P_CTSDEPARTMENT_AR, userInf[2]);
	  }
	  
	  System.out.println("defaultDepartment \n\n "+deptName );
	  String userDepartmentPrivacy = getUserDepartmentPrivacy(ctsuser, deptName);
	  if ("".equals(userDepartmentPrivacy)) {
		  userDepartmentPrivacy = "1";
	  }
	  CurrentESSession.setAttribute(P_USERDEPARTMENTPRIVACY, userDepartmentPrivacy);
	  
	  String ctsUserSearchDepart = UserSearch.getUserSearchDepartment(ctsuser);
	  CurrentESSession.setAttribute(P_USERSEARCHDEPART, ctsUserSearchDepart);
	  if (language.equalsIgnoreCase("ar"))
	  {
		  CurrentESSession.setAttribute(P_CTSUSERFULLNAME, firstNameAr + " " + lastNameAr);
	  }
	  else
	  {
		  UserAPI uapi = new UserAPI(ctsuser);
		  CurrentESSession.setAttribute(P_CTSUSERFULLNAME, firstName + " " + lastName);
	  }
	  Integer countCoordinatorRole = SqlTool.selectOneInteger("dPortal", "select count(1) from csuserroles where userkey ="+userapi.getUser().getUserID()+
			  " and rolekey in (select dkey from csrole where name = 'COORDINATOR_ROLE') ");
	  
	  if(countCoordinatorRole > 0)
	  {
		  CurrentESSession.setAttribute(P_COORDINATOR, "true");
	  }
	  else
	  {
		  CurrentESSession.setAttribute(P_COORDINATOR, "false");
	  }
	  
	  boolean delegationMode = !ctsuser.equals(CurrentESSession.getUserCode());
	  CurrentESSession.setAttribute(P_CTSDELEGATIONMODE, Boolean.valueOf(delegationMode));
	  CurrentESSession.setAttribute(P_CTSUSERCSS, "Blue");
	  
	  DBUtil dbUtil = null;
	  try
	  {
		  dbUtil = new DBUtil();
		  String dbType = dbUtil.getJDBCDriverInfo().getDBType().getType();
		  CurrentESSession.setAttribute(P_DB_TYPE, dbType.toLowerCase());
	  }
	  finally
	  {
		  DBUtil.close(dbUtil);
	  }
	  processCTSUserDepartement(ctsuser);
	  processCTSUserDepartementRoleAPI(ctsuser);
	  processCTSUserMenus(userapi, getUserDepartement());
  }*/
	public static String getUserDepartement() {
		if(CurrentCTSPreferences.appName.equalsIgnoreCase("mmsc")) {
			return CurrentCTSPreferences.mmsRole;
		}else {
			return CurrentESSession.getAttributeString(P_CTSDEPARTMENT, "");
		}
	}

	public static String getUserDepartments() {
		return CurrentESSession.getAttributeString(P_CTSDEPARTMENTS, "");
	}

	public static String getReceiverUserDepartments() {
		return CurrentESSession.getAttributeString(P_CTSRECEIVERDEPARTMENTS, "");
	}

	public static boolean isDelegationMode() {
		
		if("true".equals(CurrentESSession.getAttributeString(P_CTSDELEGATIONMODE, "")))
		{
			return true;
		}
		else
		{
			return false;
		}
	}
  
	public static String getCtsUser() {
		return CurrentESSession.getAttributeString(P_CTSUSER, CurrentESSession.getUserCode());
	}

	public static String getCtsUserId() {
		UserAPI user = null;
		String userId = "";
		try {
			user = new UserAPI(CurrentESSession.getUserCode());
			userId = CurrentESSession.getAttributeString(P_CTSUSERID, String.valueOf(user.getUser().getUserID()));
		} catch (ESException e) {
			e.printStackTrace();
		}
		return userId;
	}
  
	public static String getCtsUserId(String userID) {
		userID = CurrentESSession.getAttributeString(P_CTSUSERID, userID);
		return userID;
	}

	public static Preference getDepartmentPreference(Map<String, String> metadata) throws Exception {
		Preference preference = new Preference();
		metadata.forEach((k,v) -> preference.setAttribute(k, v));
		return preference;
	}
  
	private static void processCTSUserDepartement(UserAPI userAPI, String defaultDepart) throws Exception {
		ObjectList<RoleOrg> departments = getUserDepartements(userAPI);
//	MBA	ObjectList<RoleOrg> receivingDepartments = getUserReceiverDepartements(userAPI);

		CurrentESSession.setAttribute(P_CTSHASMULTIDEPARTEMENT, Boolean.valueOf(departments.size() > 1));
		if (departments.size() > 0) {
			String roleNames = "";
			String receivingRoleNames = "";
			for (int i = 0; i < departments.size(); i++) {
				RoleOrg role = (RoleOrg) departments.get(i);
				if (i == 0) {
					roleNames = roleNames + "'" + role.getRoleName() + "'";
				} else {
					roleNames = roleNames + ",'" + role.getRoleName() + "'";
				}
			}
			CurrentESSession.setAttribute(P_CTSDEPARTMENTS, roleNames);
			CurrentESSession.setAttribute("userroles", roleNames);

			String dept = ((RoleOrg) departments.get(0)).getRoleName();
			if (defaultDepart.length() > 0) {
				for (RoleOrg role : departments) {
					if (defaultDepart.trim().equals(role.getRoleName().trim())) {
						dept = role.getRoleName();
						break;
					}
				}
			}
			//MBA
//			if (receivingDepartments.size() > 0) {
//				for (int i = 0; i < receivingDepartments.size(); i++) {
//					RoleOrg role = (RoleOrg) receivingDepartments.get(i);
//					if (i == 0) {
//						receivingRoleNames = receivingRoleNames + "'" + role.getRoleName() + "'";
//					} else {
//						receivingRoleNames = receivingRoleNames + ",'" + role.getRoleName() + "'";
//					}
//				}
//			} else {
//				receivingRoleNames = "''";
//			}
			CurrentESSession.setAttribute(P_CTSRECEIVERDEPARTMENTS, "");
			if ((defaultDepart == null || defaultDepart.equalsIgnoreCase("")) || !roleNames.contains(defaultDepart)) {
				try {
					SqlTool.execute("CTS", "update CTS_PREFERENCES set DEFAULT_DEPARTMENT=" + "'" + dept + "'"
							+ " where USER_NAME=" + "'" + userAPI.getUser().getUserCode() + "'");
				} catch (Exception ex) {
					ex.printStackTrace();
				}
			}
			CurrentESSession.setAttribute(P_CTSDEPARTMENT, dept);

		} else {
			throw new CTSException("ERR_ACCESSDENIED", new Object[] { userAPI.getUser().getUserCode() });
		}
	}
  
	private static void processCTSUserDepartementRoleAPI(UserAPI userAPI) throws Exception {
		HashMap<String, String> departments = getUserDepartementsRoleAPI(userAPI);
		
		CurrentESSession.setAttribute(P_CTS_DEPARTMENTS, departments);

		if (departments.containsValue(ADMIN_MENU_AMANAT))
			CurrentESSession.setAttribute(P_CTS_IS_AMANA_ADMIN, "true");
	}
  
	public static void validate() throws Exception {
		String ctsDepartment = CurrentESSession.getAttributeString(P_CTSDEPARTMENT, "");
		String ctsDepartments = CurrentESSession.getAttributeString(P_CTSDEPARTMENTS, "");
		String ctsReceiverDepartments = CurrentESSession.getAttributeString(P_CTSRECEIVERDEPARTMENTS, "");
		if ((ctsDepartment.length() == 0) || (ctsDepartments.length() == 0)
				//MBA|| (ctsReceiverDepartments.length() == 0)
				
				) {
			process();
		}
	}
  
	
	public static ObjectList<RoleOrg> getUserDepartements(String userkey,boolean min) throws Exception {
		
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		
		CTSObjectsFactory<RoleOrg> fct = new CTSObjectsFactory(RoleOrg.class,
				clsStaticData.getServiceParamValue("ctsc", "CTSEXTDBNAME", "CTS"), "CTS_ROLE_ORG");
		return fct.list("select distinct (ROLE_NAME) from CTS_ROLE_ORG where ROLE_NAME in (SELECT CR.NAME FROM "+portalSchema+".CSUSERROLES CU , "+portalSchema+".CSROLE CR WHERE CU.ROLEKEY = CR.DKEY AND CU.USERKEY = "+userkey+") AND "
				+ "IS_DISABLE" + " in ('false')");
	}
	
	
	public static ObjectList<RoleOrg> getUserDepartements(String usercode) throws Exception {
		UserAPI userAPI = new UserAPI(usercode);
		return getUserDepartements(userAPI);
	}
	
	public static ObjectList<RoleOrg> getUserDepartements(UserAPI uapi) throws Exception {
		Vector<RoleAPI> vroles = uapi.getRoles();
		String rolesnames = "";
		if (vroles.size() > 0) {
			for (int i = 0; i < vroles.size(); i++) {
				if (i == 0) {
					rolesnames = "'" + ((RoleAPI) vroles.get(i)).getRole().getRoleName() + "'";
				} else {
					rolesnames = rolesnames + ",'" + ((RoleAPI) vroles.get(i)).getRole().getRoleName() + "'";
				}
			}
		} else {
			rolesnames = "''";
		}
		CTSObjectsFactory<RoleOrg> fct = new CTSObjectsFactory(RoleOrg.class,
				clsStaticData.getServiceParamValue("ctsc", "CTSEXTDBNAME", "CTS"), "CTS_ROLE_ORG");
		return fct.list("select distinct (ROLE_NAME) from CTS_ROLE_ORG where ROLE_NAME in (" + rolesnames + ") AND "
				+ "IS_DISABLE" + " in ('false')");
	}
	
	public static HashMap<String, String> getUserDepartementsRoleAPI(String usercode) throws Exception {
		UserAPI userAPI = new UserAPI(usercode);
		return getUserDepartementsRoleAPI(userAPI);
	}
  
	public static HashMap<String, String> getUserDepartementsRoleAPI(UserAPI userAPI) throws Exception {

		Vector<RoleAPI> vroles = userAPI.getRoles();
		HashMap<String, String> rolesnames = new HashMap();
		String roleDesc = "";
		if (vroles.size() > 0) {
			for (int i = 0; i < vroles.size(); i++) {
				if (CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("EN")) {
					if (((RoleAPI) vroles.get(i)).getRole().getSuppField("DESCRIPTION") == null) {
						roleDesc = ((RoleAPI) vroles.get(i)).getRole().getRoleName();
					}
					rolesnames.put(((RoleAPI) vroles.get(i)).getRole().getRoleName(), roleDesc);
				} else {
					if (((RoleAPI) vroles.get(i)).getRole().getSuppField("DESCRIPTION_AR") == null) {
						roleDesc = ((RoleAPI) vroles.get(i)).getRole().getRoleName();
					}
					rolesnames.put(((RoleAPI) vroles.get(i)).getRole().getRoleName(),
							((RoleAPI) vroles.get(i)).getRole().getSuppField("DESCRIPTION_AR"));
				}
			}
		}
		return rolesnames;
	}
	
	public static ObjectList<RoleOrg> getUserReceiverDepartements(String usercode) throws Exception {
		UserAPI userAPI = new UserAPI(usercode);
		return getUserReceiverDepartements(userAPI);
	}
  
	public static ObjectList<RoleOrg> getUserReceiverDepartements(UserAPI uapi) throws Exception {
		String userDkey = String.valueOf(uapi.getUser().getUserID());
		DBUtil db = null;
		ResultSet rs = null;
		String rolesnames = "";
		try {
			db = new DBUtil();
			String sql = "select * from csrole where DKEY in (select distinct rolekey from csuserroles where struc_receiver = 'true' and userkey ="
					+ userDkey + ")";
			rs = db.execQuery(sql);
			while ((rs != null) && (rs.next())) {
				rolesnames = rolesnames + "'" + db.getFieldValue(rs, "NAME") + "',";
			}
			rolesnames = rolesnames + "' '";
		} catch (Exception e) {
			clsStaticData.tra.error(e);
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		CTSObjectsFactory<RoleOrg> fct = new CTSObjectsFactory(RoleOrg.class, "CTS_ROLE_ORG");
		String sql = "select distinct (ROLE_NAME) from CTS_ROLE_ORG where IS_DISABLE in ('false')";
		if (rolesnames.length() > 0) {
			sql = sql + " AND ROLE_NAME in (" + rolesnames + ")";
		}
		return fct.list(sql);
	}
  
	public static String getUserDepartmentPrivacy(String user, String delegatedDepartment) {
		String privacy = "1";
		if (delegatedDepartment != null) {
			try {
				long userId = new UserAPI(user).getUser().getUserID();
				long roleId = new RoleAPI(delegatedDepartment).getRole().getRoleID();

				privacy = SqlTool.selectOneString("dPortal",
						"select privacy from csuserroles where userkey = " + userId + " and rolekey = " + roleId);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		return privacy;
	}

	public static String getMaxUserPrivacy(String user) throws Exception {
		String privacy = null;
		long roleId = 0L;
		String roleIds = "";
		DBUtil dbUtil = null;
		ResultSet rs = null;

		PreparedStatement ps = null;
		try {
			long userId = new UserAPI(user).getUser().getUserID();
			dbUtil = new DBUtil();
			String rolenNamesSubQuery = "SELECT roleT.NAME FROM CSROLE roleT, CSUSERROLES usrrole  WHERE usrrole.USERKEY=? AND roleT.DKEY = usrrole.ROLEKEY AND usrrole.PERM='yes'";
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String queryReceivingDepartments = "select distinct (ROLE_NAME) FROM " + schema
					+ ".CTS_ROLE_ORG where ROLE_NAME in (" +

					rolenNamesSubQuery + ") AND " + "IS_DISABLE" + " in ('false')";

			String rolesQuery = "SELECT DKEY FROM CSROLE WHERE NAME IN(" + queryReceivingDepartments + ")";

			String strSQL = "SELECT MAX(PRIVACY) as maxPrivacy From CSUSERROLES WHERE USERKEY = " + userId + " ";

			strSQL = strSQL + " AND ROLEKEY in (" + rolesQuery + ")";

			ps = dbUtil.getConnection().prepareStatement(strSQL);
			ps.setLong(1, userId);
			rs = ps.executeQuery();
			if (rs.next()) {
				privacy = rs.getString("maxPrivacy");
			}
			privacy = (privacy == null ? Character.valueOf('1') : privacy).toString();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.closePrepareStatement(ps);
			DBUtil.close(dbUtil);
		}
		return privacy;
	}
  
	public static String getUserDepartmentPrivacy(String userCode) throws Exception {
		String sqlDefaultDepartment = "SELECT DEFAULT_DEPARTMENT FROM CTS_PREFERENCES WHERE USER_NAME = '" + userCode
				+ "'";
		String defaultDepartment = SqlTool.selectOneString("CTS", sqlDefaultDepartment);
		String sql = "SELECT MAX(PRIVACY) AS maxPrivacy From CSUSERROLES WHERE USERKEY = (SELECT DKEY FROM CSUSER WHERE USERCODE = '"
				+ userCode + "'  AND ROLEKEY =  " + defaultDepartment+")";
		// System.err.println("getUserDepartmentPrivacy: " + sql);
		String privacy = SqlTool.selectOneString("dPortal", sql);
		return privacy;
	}
	
	public static JSONObject getUserBasicInfo(String user) throws Exception {
		JSONObject jsonOb = null;
		try {
			jsonOb = new JSONObject();
			CsUserObject u = CoreDao.getUserByUserCode(user);
			if (u != null) {
				jsonOb.put("firstName", u.getFirstname());
				jsonOb.put("lastName", u.getLastname());
				jsonOb.put("firstNameAr", u.getFirstnameAr());
				jsonOb.put("lastNameAr", u.getLastnameAr());
				jsonOb.put("phonenbr", u.getPhonenbr());
				jsonOb.put("faxnbr", u.getFaxnbr());
				jsonOb.put("mobile", u.getMobile());
				jsonOb.put("email", u.getEmail());
				jsonOb.put("language", u.getLanguage());
				jsonOb.put("srv_email", u.getSrvEmail());
				jsonOb.put("srv_sms", u.getSrvSms());
				jsonOb.put("one_inbox", u.getOneInbox());
			}
			List<CtsPreferencesObject> preferencesList = CTSCDao.getCtsPreferncesByUserCode(u.getUsercode());
			if (preferencesList.isEmpty()) {
				Preference preference = new Preference();
				preference.setAttribute("USER_NAME", u.getUsercode());
				preference.setAttribute("DEFAULT_DEPARTMENT",
						CurrentESSession.getAttributeString(P_DEFAULTDEPARTMENT, ""));
				preference.save();

				preferencesList = CTSCDao.getCtsPreferncesByUserCode(u.getUsercode());
			}
			for (CtsPreferencesObject p : preferencesList) {
				jsonOb.put("defaultDepartment", p.getDefaultDepartment());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return jsonOb;
	}
  
	public static String getDefaultDepartmentByUser(String token) throws Exception {
		
		UserAPI userAPI = new UserAPI(Long.valueOf(token).longValue());
		String user = userAPI.getUser().getUserCode();
		Preference p = preference;
		ObjectList<RoleOrg> departments = getUserDepartements(userAPI);
		String defaultDepart = p.getDefaultDepartment(user);

		String dept = ((RoleOrg) departments.get(0)).getRoleName();
		if (defaultDepart.length() > 0) {
			for (RoleOrg role : departments) {
				if (defaultDepart.trim().equals(role.getRoleName().trim())) {
					dept = role.getRoleName();
					break;
				}
			}
		}
		return dept;
	}
  
	public static RoleOrg getUserDefaultReceiverDepartement(String user) throws Exception {
		UserAPI uapi = new UserAPI(user);
		String userDkey = String.valueOf(uapi.getUser().getUserID());
		DBUtil db = null;
		ResultSet rs = null;
		String rolesnames = "";
		try {
			db = new DBUtil();

			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String sql = "select * from CSROLE where DKEY in ( select distinct CSUSERROLES.ROLEKEY from " + schema
					+ ".CTS_preferences INNER JOIN csrole on  " + schema
					+ ".CTS_preferences.DEFAULT_DEPARTMENT= CSROLE.Name INNER JOIN CSUSERROLES on CSUSERROLES.ROLEKEY = CSROLE.DKEY INNER JOIN CSUSER on CSUSER.DKEY = CSUSERROLES.USERKEY  where (CSUSERROLES.struc_receiver = 'true' or CSUSERROLES.IS_MANAGER = 'true' or CSUSERROLES.IS_SECRETARY = 'true') AND  "
					+ schema + ".CTS_preferences.USER_NAME = CSUSER.USERCODE AND CSUSER.DKEY = " + userDkey + ")";
			rs = db.execQuery(sql);
			while (rs.next()) {
				rolesnames = rolesnames + "'" + rs.getString("NAME") + "'";
			}
		} catch (Exception e) {
			clsStaticData.tra.error(e);
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		CTSObjectsFactory<RoleOrg> fct = new CTSObjectsFactory(RoleOrg.class, "CTS_ROLE_ORG");
		String sql = "select distinct (ROLE_NAME) from CTS_ROLE_ORG where IS_DISABLE in ('false')";
		if (rolesnames.length() > 0) {
			sql = sql + " AND ROLE_NAME in (" + rolesnames + ")";
		}
		return (RoleOrg) fct.list(sql).get(0);
	}
  
	public static String getUserDepartmentsByUser(String token) throws Exception {
		
		UserAPI userAPI = new UserAPI(Long.valueOf(token).longValue());
		String roleNames = "";
		ObjectList<RoleOrg> departments = getUserDepartements(userAPI);
		if (departments.size() > 0) {
			for (int i = 0; i < departments.size(); i++) {
				RoleOrg role = (RoleOrg) departments.get(i);
				if (i == 0) {
					roleNames = roleNames + "'" + role.getRoleName() + "'";
				} else {
					roleNames = roleNames + ",'" + role.getRoleName() + "'";
				}
			}
		}
		return roleNames;
	}
  
	public static String getUserDefaultDepartmentPrivacy(String user, String delegatedDepartment) throws Exception {
		String depPrivacy = " 1=2 ";
		String privacy = "";
		String isManager = "";
		String isSecretary = "";
		String strucSender = "";
		String strucReceiver = "";
		
		String Report_view_permission = "";
		
		String createOutgoing = "";
		String createIncoming = "";
		String eNotification = "";
		String sendAllEmp = "";
		String isPermissionManager = "";
		String addUserOnlyPerm = "";
		String secrecy = "";
		String workflowBox = "";
		String workflowEnd = "";
		String WorkflowReject = "";
		String WorkflowAccept="";
		String WorkflowReturn="";
		String can_see_digital_sign="";
		/**
		 * Hossam Mohammed
		 */
		String addSigenture = "";
		String withoutPrintWatermark = "";

		long roleId = 0L;
		DBUtil dbUtil = null;
		ResultSet rs = null;
		String defaultDepartment = "";
		try {
			long userId = new UserAPI(user).getUser().getUserID();
			dbUtil = new DBUtil();
			if ((delegatedDepartment != "undefined") && (delegatedDepartment != null)) {
				defaultDepartment = delegatedDepartment;
			} else {
				defaultDepartment = getDefaultDepartmentByUser(String.valueOf(userId));
			}
			roleId = new RoleAPI(defaultDepartment).getRole().getRoleID();

			String strSQL = "SELECT * From CSUSERROLES WHERE USERKEY = " + userId;
			if (roleId != 0L) {
				strSQL = strSQL + " AND ROLEKEY = " + roleId;
			}
			rs = dbUtil.execQuery(strSQL);

			ResultSetMetaData rsMetaData = rs.getMetaData();
			int numberOfColumns = rsMetaData.getColumnCount();
			if (rs.next()) {
				privacy = rs.getString("PRIVACY");
				isManager = rs.getString("IS_MANAGER");
				eNotification = rs.getString("E_NOTIFICATIONS");
				isSecretary = rs.getString("IS_SECRETARY");
				strucSender = rs.getString("STRUC_SENDER") != null && (rs.getString("STRUC_SENDER").equalsIgnoreCase("true") || rs.getString("STRUC_SENDER").equalsIgnoreCase("1")) ? "true" : "false";
				strucReceiver = rs.getString("STRUC_RECEIVER") != null && (rs.getString("STRUC_RECEIVER").equalsIgnoreCase("true") || rs.getString("STRUC_RECEIVER").equalsIgnoreCase("1")) ? "true" : "false";
				
				Report_view_permission = rs.getString("REPORT_VIEW_PERMISSION") != null && (rs.getString("REPORT_VIEW_PERMISSION").equalsIgnoreCase("true") || rs.getString("REPORT_VIEW_PERMISSION").equalsIgnoreCase("1")) ? "true" : "false";

				
				createOutgoing = rs.getString("CREATE_OUTGOING");
				createIncoming = rs.getString("CREATE_INCOMING");
				sendAllEmp = rs.getString("SEND_ALL_EMP");
				isPermissionManager = rs.getString("IS_PERMISSION_MANAGER");
				addUserOnlyPerm = rs.getString("ADD_USER_ONLY_PERM");
				secrecy = rs.getString("SECRECY");
				workflowBox = rs.getString("WORKFLOW_BOX");
				workflowEnd = rs.getString("WORKFLOW_END");
				WorkflowReject = rs.getString("Workflow_Reject");
				WorkflowAccept = rs.getString("WORKFLOW_ACCEPT");
				WorkflowReturn = rs.getString("WORKFLOW_RETURN");
				can_see_digital_sign = rs.getString("CAN_SEE_DIGITAL_SIGN");
				CurrentESSession.setAttribute(P_CTS_IS_MANAGER, isManager);
				CurrentESSession.setAttribute(P_CTS_IS_SECRETARY, isSecretary);
				CurrentESSession.setAttribute(P_CTS_IS_SENDER, strucSender);
				CurrentESSession.setAttribute(P_CTS_IS_RECEIVER, strucReceiver);
				
				CurrentESSession.setAttribute(P_CTS_REPORT_VIEW_PERMISSION , Report_view_permission);
				
				CurrentESSession.setAttribute(P_CTS_CREATE_OUTGOING, createOutgoing);
				CurrentESSession.setAttribute(P_CTS_CREATE_INCOMING, createIncoming);
				CurrentESSession.setAttribute(P_IS_MANAGER, isManager);
				CurrentESSession.setAttribute(P_E_NOTIFICATION, eNotification);
				CurrentESSession.setAttribute(P_CTS_SEND_ALL_EMP, sendAllEmp);
				CurrentESSession.setAttribute(P_CTS_IS_PERMISSION_MANAGER, isPermissionManager);
				CurrentESSession.setAttribute(P_CTS_SECRECY, secrecy);
				CurrentESSession.setAttribute(P_CTS_ADD_USER_ONLY_PERM, addUserOnlyPerm);
				CurrentESSession.setAttribute(P_CTS_WORKFLOW_BOX, workflowBox);
				CurrentESSession.setAttribute(P_CTS_WORKFLOW_END, workflowEnd);
				CurrentESSession.setAttribute(P_CTS_WORKFLOW_REJECT, WorkflowReject);
				CurrentESSession.setAttribute(P_CTS_WORKFLOW_ACCEPT, WorkflowAccept);
				CurrentESSession.setAttribute(P_CTS_WORKFLOW_RETURN, WorkflowReturn);
				CurrentESSession.setAttribute(P_CTS_CAN_SEE_DIGITAL_SIGN, can_see_digital_sign);
				CurrentESSession.setAttribute(P_IS_CAN_SEE_SENTALL, rs.getString("IS_CAN_SEE_SENTALL"));
				CurrentESSession.setAttribute(P_IS_CAN_SEE_CLOSEALL, rs.getString("IS_CAN_SEE_CLOSEALL"));
				
				/**
				 * HOSSAM MOHAMMED
				 */

				// CurrentESSession.setAttribute(P_CTS_ADD_SIGNETURE,
				// addSigenture);
				// CurrentESSession.setAttribute(P_CTS_WITHOUT_PRINT_WATERMARK,
				// withoutPrintWatermark);

				for (int i = 16; i < numberOfColumns + 1; i++) {
					String fieldName = rsMetaData.getColumnName(i);
					CurrentESSession.setAttribute(fieldName, rs.getString(fieldName));
				}
			}
			privacy = ((privacy == null) || (privacy == "") ? Character.valueOf('1') : privacy).toString();
			if ((Boolean.valueOf(isManager).booleanValue()) || (Boolean.valueOf(isSecretary).booleanValue())
					|| (Boolean.valueOf(strucReceiver).booleanValue())) {
				depPrivacy = "TRANSFER_TO_DEPT in('" + defaultDepartment + "')";
				depPrivacy = depPrivacy + " and COALESCE(privacy,'0') <=" + privacy;
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		return depPrivacy;
	}
  
	public static String getMaxUserPrivacyDelegation(String token, String delegatedDepartment) throws SQLException {
		String privacy = null;
		long roleId = 0L;
		String roleIds = "";
		DBUtil dbUtil = null;
		ResultSet rs = null;
		try {
			UserAPI userAPI = new UserAPI(token);
			long userId = userAPI.getUser().getUserID();
			dbUtil = new DBUtil();
			ObjectList<RoleOrg> receivingDepartments = getUserDepartements(userAPI);
			for (int i = 0; i < receivingDepartments.size(); i++) {
				roleId = new RoleAPI(((RoleOrg) receivingDepartments.get(i)).getRoleName()).getRole().getRoleID();
				roleIds = roleIds + "'" + roleId + "'";
				if ((receivingDepartments.size() > 0) && (i < receivingDepartments.size() - 1)) {
					roleIds = roleIds + ",";
				}
			}
			String strSQL = "SELECT MAX(PRIVACY) as maxPrivacy From CSUSERROLES WHERE USERKEY = " + userId + " ";
			if ((!roleIds.isEmpty()) && (!roleIds.equals(""))) {
				strSQL = strSQL + " AND ROLEKEY in (" + roleIds + ")";
			}
			rs = dbUtil.execQuery(strSQL);
			if (rs.next()) {
				privacy = rs.getString("maxPrivacy");
			}
			privacy = (privacy == null ? Character.valueOf('1') : privacy).toString();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		return privacy;
	}

	private static void processCTSUserMenus(UserAPI userAPI, String userDepartement) {
		try {
			Set<String> roleMenus = CtsMenuHelper.getUserRoleMenus(userDepartement, userAPI);
			CurrentESSession.setAttribute(CTS_USER_MENUS, String.join(", ", roleMenus));
		} catch (ESException e) {
			e.printStackTrace();
		}
	}
  
	public static List<String> getCtsUserMenus() {

		if (CurrentESSession.getAttributeString(CTS_USER_MENUS, "").equals("")) {
			return null;
		} else {
			return Arrays.asList(CurrentESSession.getAttributeString(CTS_USER_MENUS, "").split("\\s*,\\s*"));
		}
	}
	
	public static String getUserPrivacy(String user) throws Exception {
		String privacy = "";
		DBUtil dbUtil = null;
		ResultSet rs = null;
		try {
			long userId = new UserAPI(user).getUser().getUserID();
			long roleId = new RoleAPI(preference.getDefaultDepartment()).getRole().getRoleID();
			dbUtil = new DBUtil();

			String strSQL = "SELECT nvl(PRIVACY,1) as privacy From CSUSERROLES WHERE USERKEY = " + userId + " AND ROLEKEY = " + roleId;
			rs = dbUtil.execQuery(strSQL);
			while (rs.next()) {
				privacy = rs.getString("PRIVACY");
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			rs.close();
			DBUtil.close(dbUtil);
		}
		return privacy;
	}
	 public static Preference getCTSUserPreference(String user)
			    throws Exception
			  {
			    CTSObjectsFactory<Preference> fctp = new CTSObjectsFactory(Preference.class, "CTS_PREFERENCES");
			    String sql = "select * from CTS_PREFERENCES where USER_NAME = '" + user + "'";
			    return (Preference)fctp.GetObject(sql);
			  }
	 
	 public static void setDraftRoutingDetails()
	 {
		 DBUtil dbUtil = null;
		 ResultSet rs = null;
		 try
		 {
			 dbUtil = new DBUtil("CTS");
			 String sql = "select ORG_TYPE, DESTINATION_ORG_TYPE from DRAFT_DOCUMENT_ROUTING";
			 rs = dbUtil.execQuery(sql);
			 while(rs.next())
			 {
				 String orgType = rs.getString("ORG_TYPE");
				 String destOrgType = rs.getString("DESTINATION_ORG_TYPE");
				 draftRoutingTable.put(orgType, destOrgType);
			 }
		 }
		 catch(Exception ex)
		 {
			 ex.printStackTrace();
		 }
		 finally
		 {
			 DBUtil.closeRS(rs);
			 DBUtil.close(dbUtil);
		 }
	 }
	 
	 private static void setAdminType() {

		 List<String> departments = new ArrayList<String>();
		 try
		 {
			 UserAPI uapi = new UserAPI(CurrentESSession.getUserCode());
			 for(RoleAPI role : uapi.getRoles())
			 {
				 departments.add(role.getRole().getRoleName());
			 }
		 }
		 catch(Exception ex)
		 {
			 ex.printStackTrace();
		 }
		 
		 boolean isAmanaAdmin = departments.contains("adminMenuAmanat");
		 boolean isAdmin = departments.contains("Admin");
		 String isPermissionManager = CurrentESSession.getAttributeString("cts_user_is_permission_manager", "");
		 String isaddUserOnlyPerm = CurrentESSession.getAttributeString("cts_add_user_only_perm", "");

		 String adminType = "USER";
		 if (isAdmin)
			adminType = OrganizationBO.SUPER_ADMIN;
		 else if (isAmanaAdmin)
			adminType = OrganizationBO.AMANA_ADMIN;
		 else if ("true".equalsIgnoreCase(isPermissionManager) || "1".equalsIgnoreCase(isPermissionManager))
			adminType = OrganizationBO.PERMISSION_MANAGER;
		 else if ("true".equalsIgnoreCase(isaddUserOnlyPerm) || "1".equalsIgnoreCase(isaddUserOnlyPerm))
				adminType = OrganizationBO.ADD_USER_ONLY_PERM;
		// String adminType = "USER";
		 CurrentESSession.setAttribute(ADMIN_TYPE, adminType);
	}
	 
	 public static JSONObject getGeneralDeptOfCurrentDept()
	 {
		 JSONObject result = new JSONObject();
		 String currentDept = CurrentESSession.getAttributeString(P_DEFAULTDEPARTMENT, "");
		 String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		 DBUtil dbUtil = null;
		 ResultSet rs = null;
		 try
		 {
			 dbUtil = new DBUtil("CTS");
			 String sql = null;
			 if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				 sql = "WITH RESULT (NAME, DESCRIPTION_AR, ROLE_NAME, PARENT_ROLE, TYPE) AS ( " +
					   "select r.name, r.description_ar, ro.role_name, ro.parent_role, r.type from cts_role_org ro join " + portalSchema + ".csrole r on ro.role_name = r.name where ro.role_name = '" + currentDept + "' " +
					   "UNION ALL " +
					   "select r2.name, r2.description_ar, ro2.role_name, ro2.parent_role, r2.type from cts_role_org ro2 join " + portalSchema + ".csrole r2 on ro2.role_name = r2.name " +
					   "JOIN RESULT ON RESULT.parent_role = r2.role_name " +
					   ") SELECT top 1 * FROM RESULT";	
			 }
			 else {
				 sql = "select * from (select r.name, r.description_ar from cts_role_org ro"
						 + " join "+portalSchema+".csrole r on ro.role_name = r.name "
						 + " where r.type = 5"
						 + " connect by prior ro.parent_role = ro.role_name "
						 + " start with ro.role_name = '" + currentDept + "') where rownum = 1";				 
			 }
			 rs = dbUtil.execQuery(sql);
			 
			 while(rs.next())
			 {
				 String name = rs.getString("name");
				 String description = rs.getString("description_ar");
				 
				 result.put("code", name);
				 result.put("description", description);
			 }
		 }
		 catch(Exception ex)
		 {
			 ex.printStackTrace();
		 }
		 finally
		 {
			 DBUtil.closeRS(rs);
			 DBUtil.close(dbUtil);
		 }
		 
		 return result;
	 }
	 
	private static Map<String, String> getResultSetMetaData(ResultSet res) throws Exception {

		Map<String, String> metadata = new HashMap<String, String>();

		if (res != null ) {

			ResultSetMetaData rsMetaData = res.getMetaData();
			int numberOfColumns = rsMetaData.getColumnCount();

			while (res.next()) {
				for (int k = 1; k <= numberOfColumns; k++) {
					String fieldName = rsMetaData.getColumnName(k);
					metadata.put(fieldName, res.getString(fieldName) != null ?res.getString(fieldName).trim() : "");
				}
			}
		}
		return metadata;
	}
	
	private static List<JSONObject> getResultSetMetaDataAsObj(ResultSet res) throws Exception {

		List<JSONObject> list = new ArrayList<>();

		if (res != null) {

			ResultSetMetaData rsMetaData = res.getMetaData();
			int numberOfColumns = rsMetaData.getColumnCount();

			while (res.next()) {
				JSONObject obj = new JSONObject();
				for (int k = 1; k <= numberOfColumns; k++) {
					String fieldName = rsMetaData.getColumnName(k);
					obj.put(fieldName, res.getString(fieldName));
				}
				list.add(obj);
			}
		}
		return list;
	}
}
