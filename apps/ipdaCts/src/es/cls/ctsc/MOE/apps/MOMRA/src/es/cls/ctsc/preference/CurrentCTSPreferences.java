package es.cls.ctsc.MOE.apps.MOMRA.src.es.cls.ctsc.preference;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import org.json.JSONObject;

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
import es.cls.ctsc.objects.UserPrivacy;
import es.cls.ctsc.objects.UserSearch;
import es.cls.ctsc.utilities.MOMRAUtils;
import es.cls.data.core.CoreDao;
import es.cls.data.core.CsUserObject;
import es.cls.data.ctsc.CTSCDao;
import es.cls.data.ctsc.CtsPreferencesObject;
import es.cls.services.CTSCService;


	public class CurrentCTSPreferences{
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
  public static String P_CTSDEPARTMENTSIDS = "ctsDepartmentsIds";
  public static String P_CST_ROLE_AGENCY_CODE = "ctsAgencyCode";//aflaifel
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
  public static String P_CTS_IS_SENDER = "cts_user_is_sender";
  public static String P_CTS_CREATE_OUTGOING = "cts_user_create_outgoing";
  public static String P_CTS_CREATE_INCOMING = "cts_user_create_incoming";
  public static String P_CTS_SEND_ALL_EMP = "cts_send_all_emp";

  public static String P_CTS_IS_AMANA_ADMIN = "cts_amana_admin";
  public static String P_CTS_USER_ATTACHMENT_ORDER = "USER_ATTACHMENT_ORDER";
  
  public static String ADMIN_MENU_AMANAT = "adminMenuAmanat";
  public static String ADMIN_MENU_FASTREPLY = "FastReplychamber";


  public static String P_CTS_DELETE_TRANSFER_MEMO = "cts_delete_transfer_memo";
  /**
   * Hossam Mohammed
   */
  
  public static String P_CTS_ADD_SIGNETURE  = "ADD_SIGNETURE";
  public static String P_CTS_WITHOUT_PRINT_WATERMARK = "cts_without_print_watermark";

  
  public static String P_DB_TYPE = "cts_db_type";
  public static String P_CTS_IS_RECEIVER = "cts_user_is_receiver";
  public static String P_COORDINATOR = "iscoordinator";
  public static String P_BRANCH_ID = "branch_id";
  public static String P_SUB_BRANCH_ID = "sub_branch_id";
  public static String P_IS_MANAGER = "is_manager";
  public static String P_E_NOTIFICATION = "e_notification";
   public static String CTS_USER_MENUS   = "ctsUserMenus";
   public static String P_DAEM_BRANCH_NAME = "cts_daem_branch_name";

  
  //////   ahmed  add  this to  seprate control  
  
  public static String P_CTS_POSITION = "user_POSITION";
  public static String P_CTS_USER_IS_SECRETARY = "USER_IS_SECRETARY";
  public static String P_CTS_USER_IS_MANAGER = "USER_IS_MANAGER";
  public static String P_CTS_USER_SEARCH_ALL = "USER_SEARCH_ALL";
  public static String P_CTS_USER_ACCESS_ALL = "USER_ACCESS_ALL";
  public static String P_CTS_USER_SEARCH_ALL_PRIVATE = "user_SEARCH_ALL_PRIVATE";
  public static String P_CTS_USER_ACCESS_ALL_PRIVATE = "user_ACCESS_ALL_PRIVATE";
  public static String P_CTS_USER_ACCESS_ALL_BRANCHES = "user_ACCESS_ALL_BRANCHES";
  public static String P_CTS_USER_TASDED_ALL = "USER_TASDED_ALL";
  public static String P_CTS_USER_WITHDRAWAL = "USER_WITHDRAWAL";
  
  public static String P_CTS_DEPARTMENT_BELONG_TO_MINISTRY_OFFICE = "DEPARTMENT_BELONG_TO_MINISTER_OFFICE";
  public static String P_CTS_DEPARTMENT_BELONG_TO_PRIVATE_MINISTRY_OFFICE   = "DEPARTMENT_BELONG_TO_PRIVATE_MINISTRY_OFFICE";
  public static String P_CTS_DEPARTMENT_BELONG_TO_SECRET_OFFICE  = "DEPARTMENT_BELONG_TO_SECRET_OFFICE";
  
  public static String P_USERBRANCH = "ctsUserBranch";
  public static String P_AGENCY_RESPENSATIVE = "AGENCY_RESPENSATIVE";
 
  
  private  static  Preference preference;
  private static UserAPI userapi ;
 
  public static void process()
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
    
//    String showHijriDate = getUserShowHijri(ctsuser);
//    CurrentESSession.setAttribute(P_SHOWHIJRI, showHijriDate);
    getUserPrefrence(ctsuserID);
    if(!preference.getDefaultDepartment().isEmpty())
   {
	   long roleId = new RoleAPI(preference.getDefaultDepartment()).getRole().getRoleID();
	   String branchId = SqlTool.selectOneString("dPortal", "SELECT BRANCH_ID From CSROLE WHERE DKEY ="+roleId);
	   CurrentESSession.setAttribute(P_BRANCH_ID, branchId);
		String[] userInf =  SqlTool.selectOneRecordToStringArray("dPortal", "SELECT BRANCH_ID, SUB_BRANCH_ID From CSROLE WHERE DKEY ="+roleId, 2);
	   CurrentESSession.setAttribute(P_BRANCH_ID, userInf[0]);
	   CurrentESSession.setAttribute(P_SUB_BRANCH_ID, userInf[1]);
   }
    if(!preference.getDefaultDepartment().isEmpty())
    {
       long roleId = new RoleAPI(preference.getDefaultDepartment()).getRole().getRoleID();
 	   String userBranchId = SqlTool.selectOneString("dPortal", "SELECT BRANCH_ID From CSROLE WHERE DKEY ="+roleId);
 	   
 	   String daemBranchId = SqlTool.selectOneString("CTS", "SELECT branch_name FROM cts_daem_branch_lkp WHERE mapping_id = '"+userBranchId+"'");
 	   String branchName = SqlTool.selectOneString("CTS", "SELECT BRANCH_NAME FROM CTS_LOOKUP_BRANCH  where BRANCH_ID  = '"+userBranchId+"'");
 	   CurrentESSession.setAttribute("P_BRANCH_NAME", branchName);
 	   CurrentESSession.setAttribute(P_DAEM_BRANCH_NAME, daemBranchId);
 	   
    }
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
    String defaultDepartment = "";
    if(!preference.getDefaultDepartment().isEmpty())
    {
    	defaultDepartment = json.getString("defaultDepartment");
    	CurrentESSession.setAttribute(P_DEFAULTDEPARTMENT, defaultDepartment);
    }
    
    String srv_sms = json.getString("srv_sms");
    CurrentESSession.setAttribute(P_SRV_SMS, srv_sms);
    
    String srv_email = json.getString("srv_email");
    CurrentESSession.setAttribute(P_SRV_EMAIL, srv_email);
    
    String one_inbox = json.getString("one_inbox");
    CurrentESSession.setAttribute("one_inbox", one_inbox);
    
    String language = json.getString("language");
    CurrentESSession.setAttribute("language1", language);
    CurrentESSession.setAttribute(P_USERLANGUAGE, language);
    
    System.out.println("defaultDepartment \n\n "+defaultDepartment );
    String userDepartmentPrivacy = getUserDepartmentPrivacy(ctsuser, defaultDepartment);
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
      CurrentESSession.setAttribute(P_CTSUSERFULLNAME, uapi.getUser().getUserFirstName());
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
        
    CurrentESSession.setAttribute(P_CTS_DEPARTMENT_BELONG_TO_MINISTRY_OFFICE, MOMRAUtils.isDepartmentBelongToMinistryOffice(getUserDepartement())?"true":"false");
    CurrentESSession.setAttribute(P_CTS_DEPARTMENT_BELONG_TO_PRIVATE_MINISTRY_OFFICE,MOMRAUtils.isDepartmentBelongToPrivateMinistryOffice(getCtsUserId())?"true":"false");
    CurrentESSession.setAttribute(P_CTS_DEPARTMENT_BELONG_TO_SECRET_OFFICE, MOMRAUtils.isDepartmentBelongToSecretOffice(getCtsUserId())?"true":"false");

    
  
  }
  
  public static String getUserDepartement()
  {
    return CurrentESSession.getAttributeString(P_CTSDEPARTMENT, "");
  }
  
  public static String getUserDepartments()
  {
    return CurrentESSession.getAttributeString(P_CTSDEPARTMENTS, "");
  }
  public static String getUserDepartmentsIds()
  {
    return CurrentESSession.getAttributeString(P_CTSDEPARTMENTSIDS, "");
  }
  public static String getReceiverUserDepartments()
  {
    return CurrentESSession.getAttributeString(P_CTSRECEIVERDEPARTMENTS, "");
  }
  
  public static boolean isDelegationMode()
  {
     return  Boolean.valueOf(CurrentESSession.getAttributeString(P_CTSDELEGATIONMODE, "false"));
  }
  
  public static String getCtsUser()
  {
    return CurrentESSession.getAttributeString(P_CTSUSER, CurrentESSession.getUserCode());
  }
  
  public static String getCtsUserId()
  {
    UserAPI user = null;
    String userId = "";
    try
    {
    	String dd = CurrentESSession.getUserCode();
      user = new UserAPI(CurrentESSession.getUserCode());
      userId = CurrentESSession.getAttributeString(P_CTSUSERID, String.valueOf(user.getUser().getUserID()));
    }
    catch (ESException e)
    {
      e.printStackTrace();
    }
    return userId;
  }
  
  public static String getCtsUserId(String userID)
  {
     
    userID = CurrentESSession.getAttributeString(P_CTSUSERID, userID);
    return userID;
  }
  
  public static Preference getCTSUserPreference(String user)
    throws Exception
  {
    CTSObjectsFactory<Preference> fctp = new CTSObjectsFactory(Preference.class, "CTS_PREFERENCES");
    String sql = "select * from CTS_PREFERENCES where USER_NAME = '" + user + "'";
    return (Preference)fctp.GetObject(sql);
  }
  
  private static void processCTSUserDepartement(String user)
    throws Exception
  {
     String defaultDepart = preference.getDefaultDepartment();
    ObjectList<RoleOrg> departments = getUserDepartements(user);
    ObjectList<RoleOrg> receivingDepartments = getUserReceiverDepartements(user);
    
    CurrentESSession.setAttribute(P_CTSHASMULTIDEPARTEMENT, Boolean.valueOf(departments.size() > 1));
    if (departments.size() > 0)
    {
      String roleNames = "";
      String roleIds = "";
      String receivingRoleNames = "";
      for (int i = 0; i < departments.size(); i++)
      {
        RoleOrg role = (RoleOrg)departments.get(i);
        RoleAPI rapi = new RoleAPI(role.getRoleName());
        if (i == 0) {
          roleNames = roleNames + "'" + role.getRoleName() + "'";
          roleIds = roleIds + "" + rapi.getRole().getRoleID() + "";
        } else {
          roleNames = roleNames + ",'" + role.getRoleName() + "'";
          roleIds = roleIds + "," + rapi.getRole().getRoleID() + "";
        }
      }
      CurrentESSession.setAttribute(P_CTSDEPARTMENTS, roleNames);
      CurrentESSession.setAttribute(P_CTSDEPARTMENTSIDS, roleIds);
      String dept = ((RoleOrg)departments.get(0)).getRoleName();
      if (defaultDepart.length() > 0) {
        for (RoleOrg role : departments) {
          if (defaultDepart.trim().equals(role.getRoleName().trim()))
          {
            dept = role.getRoleName();
            break;
          }
        }
      }
      if (receivingDepartments.size() > 0) {
        for (int i = 0; i < receivingDepartments.size(); i++)
        {
          RoleOrg role = (RoleOrg)receivingDepartments.get(i);
          if (i == 0) {
            receivingRoleNames = receivingRoleNames + "'" + role.getRoleName() + "'";
          } else {
            receivingRoleNames = receivingRoleNames + ",'" + role.getRoleName() + "'";
          }
        }
      } else {
        receivingRoleNames = "''";
      }
      CurrentESSession.setAttribute(P_CTSRECEIVERDEPARTMENTS, receivingRoleNames);
      if ( (defaultDepart == null || defaultDepart.equalsIgnoreCase("") ) || !roleNames.contains(defaultDepart))
      {
			try {
			//  preference.setAttribute("USER_NAME", user);
			//  preference.setAttribute("DEFAULT_DEPARTMENT", dept);
			//  preference.save();
			  SqlTool.execute("CTS", "update CTS_PREFERENCES set DEFAULT_DEPARTMENT=" + "'" + dept + "'" + " where USER_NAME="
						+ "'" + user + "'");
			}
			catch(Exception ex){
				ex.printStackTrace();
				
			}
      }
      String userCode = new UserAPI(user).getUser().getUserCode();
      RoleAPI currentUserRole = new RoleAPI(new UserAPI(userCode).getUser().getUserRole());
      String roleKey = String.valueOf(currentUserRole.getRole().getRoleID());
      if (CurrentESSession.getAttributeString("language1", "en").equalsIgnoreCase("ar"))
      {
        String roleName = SqlTool.selectOneString("dPortal", "SELECT DESCRIPTION_AR FROM CSROLE WHERE NAME='" + dept + "'");
        CurrentESSession.setAttribute(P_CTSDEPARTMENT_AR, roleName);
      }
      CurrentESSession.setAttribute(P_CTSDEPARTMENT, dept);
      
      RoleAPI rapi = new RoleAPI(getUserDepartement());
      CurrentESSession.setAttribute(P_CTSDEPARTMENT_ID, Long.valueOf(rapi.getRole().getRoleID()));
      
      CurrentESSession.setAttribute(P_CTSDEPARTMENT_NUMBER, getRoleNumber(rapi.getRole().getRoleID()));
      
      CurrentESSession.setAttribute(P_CTSDEPARTMENT_LABEL, new RoleAPI(dept).getRole().getRoleDescr());
//      CurrentESSession.setAttribute(P_CST_ROLE_AGENCY_CODE, new RoleAPI(dept).getRole().getsAgencyCode());//aflaifel
    }
    else
    {
      throw new CTSException("ERR_ACCESSDENIED", new Object[] { user });
    }
  }
  
  private static void processCTSUserDepartementRoleAPI(String user)
    throws Exception
  {
     HashMap<String, String> departments = getUserDepartementsRoleAPI(user);
    
    CurrentESSession.setAttribute(P_CTS_DEPARTMENTS, departments);
    
    if(departments.containsValue(ADMIN_MENU_AMANAT))
    	 CurrentESSession.setAttribute(P_CTS_IS_AMANA_ADMIN,"true");
    
    if(departments.containsValue(ADMIN_MENU_FASTREPLY))
   	   CurrentESSession.setAttribute(ADMIN_MENU_FASTREPLY,"true");
  }
  
  public static void changeDepartment(String defaultDepartment)
    throws Exception
  {
    String user = getCtsUser();
    Preference p = getCTSUserPreference(user);
    if (defaultDepartment == null) {
      defaultDepartment = "";
    }
    if (!p.getDefaultDepartment().equals(defaultDepartment))
    {
      p.setAttribute("USER_NAME", user);
      p.setAttribute("DEFAULT_DEPARTMENT", defaultDepartment);
      p.save();
      CurrentESSession.setAttribute(P_CTSDEPARTMENT, defaultDepartment);
    }
  }
  
  public static void validate()
    throws Exception
  {
    String ctsDepartment = CurrentESSession.getAttributeString(P_CTSDEPARTMENT, "");
    String ctsDepartments = CurrentESSession.getAttributeString(P_CTSDEPARTMENTS, "");
    String ctsDepartmentsIds = CurrentESSession.getAttributeString(P_CTSDEPARTMENTSIDS, "");
    String ctsReceiverDepartments = CurrentESSession.getAttributeString(P_CTSRECEIVERDEPARTMENTS, "");
    String ctsDelegation = CurrentESSession.getAttributeString(P_CTSDELEGATIONMODE, "");
    if ((ctsDelegation.length() == 0) || (ctsDepartment.length() == 0) || (ctsDepartments.length() == 0) || (ctsReceiverDepartments.length() == 0)) {
      process();
    }
  }
  
  public static ObjectList<RoleOrg> getUserDepartements(String user)
    throws Exception
  {
    UserAPI uapi = new UserAPI(user);
    Vector<RoleAPI> vroles = uapi.getRoles();
    String rolesnames = "";
    if (vroles.size() > 0) {
      for (int i = 0; i < vroles.size(); i++) {
        if (i == 0) {
          rolesnames = "'" + ((RoleAPI)vroles.get(i)).getRole().getRoleName() + "'";
        } else {
          rolesnames = rolesnames + ",'" + ((RoleAPI)vroles.get(i)).getRole().getRoleName() + "'";
        }
      }
    } else {
      rolesnames = "''";
    }
    CTSObjectsFactory<RoleOrg> fct = new CTSObjectsFactory(RoleOrg.class, clsStaticData.getServiceParamValue("ctsc", "CTSEXTDBNAME", "CTS"), "CTS_ROLE_ORG");
    return fct.list("select distinct (ROLE_NAME) from CTS_ROLE_ORG where ROLE_NAME in (" + rolesnames + ") AND " + "IS_DISABLE" + " in ('false')");
  }
  
  public static HashMap<String, String> getUserDepartementsRoleAPI(String user)
    throws Exception
  {
    
    Vector<RoleAPI> vroles = userapi.getRoles();
    HashMap<String, String> rolesnames = new HashMap();
    String roleDesc = "";
    if (vroles.size() > 0) {
      for (int i = 0; i < vroles.size(); i++) {
        if (CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("EN"))
        {
          if (((RoleAPI)vroles.get(i)).getRole().getSuppField("DESCRIPTION") == null) {
            roleDesc = ((RoleAPI)vroles.get(i)).getRole().getRoleName();
          }
          rolesnames.put(((RoleAPI)vroles.get(i)).getRole().getRoleName(), roleDesc);
        }
        else
        {
          if (((RoleAPI)vroles.get(i)).getRole().getSuppField("DESCRIPTION_AR") == null) {
            roleDesc = ((RoleAPI)vroles.get(i)).getRole().getRoleName();
          }
          rolesnames.put(((RoleAPI)vroles.get(i)).getRole().getRoleName(), ((RoleAPI)vroles.get(i)).getRole().getSuppField("DESCRIPTION_AR"));
        }
      }
    }
    return rolesnames;
  }
  
  public static ObjectList<RoleOrg> getUserReceiverDepartements(String user)
    throws Exception
  {
    UserAPI uapi = new UserAPI(user);
    String userDkey = String.valueOf(uapi.getUser().getUserID());
    DBUtil db = null;
    ResultSet rs = null;
    String rolesnames = "";
    try
    {
      db = new DBUtil();
      String sql = "select * from csrole where DKEY in (select distinct rolekey from csuserroles where struc_receiver = 'true' and userkey =" + userDkey + ")";
      rs = db.execQuery(sql);
      while ((rs != null) && (rs.next())) {
        rolesnames = rolesnames + "'" + db.getFieldValue(rs, "NAME") + "',";
      }
      rolesnames = rolesnames + "' '";
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e);
    }
    finally
    {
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
  
  public static String getUserPrivacy(String user)
    throws Exception
  {
    String privacy = "";
    DBUtil dbUtil = null;
    ResultSet rs = null;
    try
    {
      long userId = new UserAPI(user).getUser().getUserID();
      long roleId = new RoleAPI(getCTSUserPreference(user).getDefaultDepartment()).getRole().getRoleID();
      dbUtil = new DBUtil();
      
      String strSQL = "SELECT PRIVACY From CSUSERROLES WHERE USERKEY = " + userId + " AND ROLEKEY = " + roleId;
      rs = dbUtil.execQuery(strSQL);
      while (rs.next()) {
        privacy = rs.getString("PRIVACY");
      }
      if ((privacy == null) || (privacy.isEmpty())) {
        privacy = "1";
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      rs.close();
      DBUtil.close(dbUtil);
    }
    return privacy;
  }
  
  public static String getUserDepartmentPrivacy(String user, String delegatedDepartment)
  {
	  String privacy = "1";
	  if(delegatedDepartment != null)
	  {
		  try
		  {
			  long userId = new UserAPI(user).getUser().getUserID();
			  long roleId = new RoleAPI(delegatedDepartment).getRole().getRoleID();
			  
			  privacy = SqlTool.selectOneString("dPortal", "select privacy from csuserroles where userkey = " + userId + " and rolekey = " + roleId);
		  }
		  catch(Exception e)
		  {
			  e.printStackTrace();
		  }
	  }
	  
	  return privacy;
   }
  public static String getMaxUserPrivacy(Long  userId)
		    throws Exception
		  {
		    String privacy = null;
		    long roleId = 0L;
		    String roleIds = "";
		    DBUtil dbUtil = null;
		    ResultSet rs = null;
		    
		    PreparedStatement ps = null;
		    try
		    {
 		      dbUtil = new DBUtil();
		      String rolenNamesSubQuery = "SELECT roleT.NAME FROM CSROLE roleT, CSUSERROLES usrrole  WHERE usrrole.USERKEY=? AND roleT.DKEY = usrrole.ROLEKEY AND usrrole.PERM='yes'";
		      CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		      String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
		      String queryReceivingDepartments = "select distinct (ROLE_NAME) FROM "+schema+".CTS_ROLE_ORG where ROLE_NAME in (" + 
		      
		        rolenNamesSubQuery + ") AND " + "IS_DISABLE" + " in ('false')";
		      
		      String rolesQuery = "SELECT DKEY FROM CSROLE WHERE NAME IN(" + queryReceivingDepartments + ")";
		      
		      String strSQL = "SELECT MAX(PRIVACY) as maxPrivacy From CSUSERROLES WHERE USERKEY = " + 
		        userId + " ";
		      
		      strSQL = strSQL + " AND ROLEKEY in (" + rolesQuery + ")";
		      
		      ps = dbUtil.getConnection().prepareStatement(strSQL);
		      ps.setLong(1, userId);
		      rs = ps.executeQuery();
		      if (rs.next()) {
		        privacy = rs.getString("maxPrivacy");
		      }
		      privacy = (privacy == null ? Character.valueOf('1') : privacy).toString();
		    }
		    catch (Exception e)
		    {
		      e.printStackTrace();
		    }
		    finally
		    {
		      DBUtil.closeRS(rs);
		      DBUtil.closePrepareStatement(ps);
		      DBUtil.close(dbUtil);
		    }
		    return privacy;
		  }
  
  public static String getMaxUserPrivacy(String user)
    throws Exception
  {
    String privacy = null;
    long roleId = 0L;
    String roleIds = "";
    DBUtil dbUtil = null;
    ResultSet rs = null;
    
    PreparedStatement ps = null;
    try
    {
      long userId = new UserAPI(user).getUser().getUserID();
      dbUtil = new DBUtil();
      String rolenNamesSubQuery = "SELECT roleT.NAME FROM CSROLE roleT, CSUSERROLES usrrole  WHERE usrrole.USERKEY=? AND roleT.DKEY = usrrole.ROLEKEY AND usrrole.PERM='yes'";
      CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
      String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
      String queryReceivingDepartments = "select distinct (ROLE_NAME) FROM "+schema+".CTS_ROLE_ORG where ROLE_NAME in (" + 
      
        rolenNamesSubQuery + ") AND " + "IS_DISABLE" + " in ('false')";
      
      String rolesQuery = "SELECT DKEY FROM CSROLE WHERE NAME IN(" + queryReceivingDepartments + ")";
      
      String strSQL = "SELECT MAX(PRIVACY) as maxPrivacy From CSUSERROLES WHERE USERKEY = " + 
        userId + " ";
      
      strSQL = strSQL + " AND ROLEKEY in (" + rolesQuery + ")";
      
      ps = dbUtil.getConnection().prepareStatement(strSQL);
      ps.setLong(1, userId);
      rs = ps.executeQuery();
      if (rs.next()) {
        privacy = rs.getString("maxPrivacy");
      }
      privacy = (privacy == null ? Character.valueOf('1') : privacy).toString();
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      DBUtil.closeRS(rs);
      DBUtil.closePrepareStatement(ps);
      DBUtil.close(dbUtil);
    }
    return privacy;
  }
  
  public static void getUserPrefrence(long userId)
    throws Exception
	{
	
		DBUtil dbUtil = null;
		ResultSet rs = null;
		try {
 			dbUtil = new DBUtil();
			String strSQL = "SELECT POSITION,ALLOW_USER_FAV,IS_SECRETARY, IS_MANAGER, SEARCH_ALL,SEARCH_ALL_PRIVATE,ACCESS_ALL,ACCESS_ALL_PRIVATE,ACCESS_ALL_BRANCHES,TASDED_ALL,WITHDRAWAL,SHOWHIJRI as showHijriDate,ATTACHMENT_ORDER,DELETE_TRANSFER_MEMO,BRANCH_ID ,AGENCY_RESPENSATIVE  From CSUSER WHERE DKEY = "
					+ userId;
			rs = dbUtil.execQuery(strSQL);
			if (rs.next()) {
				String showHijri = null;
				String position = null;
				String sec = null;
				String man = null;
				String access = null;
				String access_private  = null;
				String search  = null;
				String search_private  = null;
				String tasded  = null;
				String Withdrawal  = null;
				String accessAllBranches = null;
				String attachmentOrder = null;
				String deleteTransferMemo = null;
				String branchId = null;
				String agency_respensative = null;
				showHijri = rs.getString("showHijriDate");
				position = rs.getString("POSITION");
				sec = rs.getString("IS_SECRETARY");
				man = rs.getString("IS_MANAGER");
				access = rs.getString("ACCESS_ALL");
				access_private = rs.getString("ACCESS_ALL_PRIVATE");
				search = rs.getString("SEARCH_ALL");
 				search_private = rs.getString("SEARCH_ALL_PRIVATE");
				tasded = rs.getString("TASDED_ALL");
				Withdrawal = rs.getString("WITHDRAWAL");
				String csUserFav = rs.getString("ALLOW_USER_FAV");
 				accessAllBranches = rs.getString("ACCESS_ALL_BRANCHES");
				attachmentOrder = rs.getString("ATTACHMENT_ORDER");
				branchId = rs.getString("BRANCH_ID");
				agency_respensative = rs.getString("AGENCY_RESPENSATIVE");
				showHijri = (showHijri == null ? "false" : showHijri).toString();
				sec = (sec == null ? "false" : sec).toString();
				man = (man == null ? "false" : man).toString();
				access = (access == null ? "false" : access).toString();
				access_private = (access_private == null ? "false" : access_private).toString();
				search = (search == null ? "false" : search).toString();
				search_private = (search_private == null ? "false" : search_private).toString();
				tasded = (tasded == null ? "false" : tasded).toString();
				Withdrawal = (Withdrawal == null ? "false" : Withdrawal).toString();
				deleteTransferMemo = rs.getString("DELETE_TRANSFER_MEMO");
			    CurrentESSession.setAttribute(P_SHOWHIJRI, showHijri);
			    CurrentESSession.setAttribute(P_CTS_POSITION, position);
			    CurrentESSession.setAttribute(P_CTS_USER_IS_SECRETARY, sec);
			    CurrentESSession.setAttribute(P_CTS_USER_IS_MANAGER, man);
			    CurrentESSession.setAttribute(P_CTS_USER_ACCESS_ALL, access);
			    CurrentESSession.setAttribute(P_CTS_USER_ACCESS_ALL_PRIVATE, access_private);
			    CurrentESSession.setAttribute(P_CTS_USER_SEARCH_ALL, search);
			    CurrentESSession.setAttribute(P_CTS_USER_SEARCH_ALL_PRIVATE, search_private);
			    CurrentESSession.setAttribute( P_CTS_USER_ATTACHMENT_ORDER, attachmentOrder);
			    CurrentESSession.setAttribute(P_CTS_USER_TASDED_ALL, tasded);
			    CurrentESSession.setAttribute(P_CTS_USER_WITHDRAWAL, Withdrawal);
			    CurrentESSession.setAttribute(P_CTS_USER_ACCESS_ALL_BRANCHES, accessAllBranches);
			    CurrentESSession.setAttribute("csAllowUserFav", csUserFav);
                CurrentESSession.setAttribute(P_CTS_DELETE_TRANSFER_MEMO, deleteTransferMemo);
                CurrentESSession.setAttribute(P_USERBRANCH, branchId);
                CurrentESSession.setAttribute(P_AGENCY_RESPENSATIVE, agency_respensative);
			  /*  System.out.println(P_CTS_USER_ACCESS_ALL+":"+CurrentESSession.getAttributeString(P_CTS_USER_ACCESS_ALL, "")+" "
			    		+ " "+P_CTS_USER_ACCESS_ALL_PRIVATE+":"+CurrentESSession.getAttributeString(P_CTS_USER_ACCESS_ALL_PRIVATE, "")+ 
			    		" "+P_CTS_USER_SEARCH_ALL+":"+CurrentESSession.getAttributeString(P_CTS_USER_SEARCH_ALL, "")+
			    		" "+P_CTS_USER_SEARCH_ALL_PRIVATE+":"+CurrentESSession.getAttributeString(P_CTS_USER_SEARCH_ALL_PRIVATE, "")+
			    		" "+P_CTS_USER_ACCESS_ALL_BRANCHES+":"+CurrentESSession.getAttributeString(P_CTS_USER_ACCESS_ALL_BRANCHES, ""));*/
			}
		}

		catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		
	}
  
  public static JSONObject getUserBasicInfo(String user)
    throws Exception
  {
    JSONObject jsonOb = null;
    try
    {
      jsonOb = new JSONObject();
      CsUserObject u = CoreDao.getUserByUserCode(user);
      if (u != null)
      {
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
      if (preferencesList.isEmpty())
      {
        Preference preference = new Preference();
        preference.setAttribute("USER_NAME", u.getUsercode());
        String roleName = SqlTool.selectOneString("dPortal", "SELECT name FROM CSROLE WHERE dkey='" +  u.getRole() + "'");
        preference.setAttribute("DEFAULT_DEPARTMENT",  roleName);
        preference.save();
        
        preferencesList = CTSCDao.getCtsPreferncesByUserCode(u.getUsercode());
      }
      for (CtsPreferencesObject p : preferencesList) {
        jsonOb.put("defaultDepartment", p.getDefaultDepartment());
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return jsonOb;
  }
  
  public static String getRoleNumber(long roleID)
    throws SQLException
  {
    String depNumber = null;
    DBUtil dbUtil = null;
    ResultSet rs = null;
    try
    {
      dbUtil = new DBUtil();
      String strSQL = "SELECT ROLE_NUMBER as roleNum From CSROLE WHERE DKEY = " + roleID;
      rs = dbUtil.execQuery(strSQL);
      if (rs.next()) {
        depNumber = rs.getString("roleNum");
      }
      depNumber = (depNumber == null ? Long.valueOf(roleID) : depNumber).toString();
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
    	DBUtil.closeRS(rs);
      DBUtil.close(dbUtil);
    }
    return depNumber;
  }
  
  public static String getDefaultDepartmentByUser(String token)
    throws Exception
  {
    String user = new UserAPI(Long.valueOf(token).longValue()).getUser().getUserCode();
    Preference p = getCTSUserPreference(user);
    ObjectList<RoleOrg> departments = getUserDepartements(user);
    String defaultDepart = p.getDefaultDepartment(user);
    
    String dept = ((RoleOrg)departments.get(0)).getRoleName();
    if (defaultDepart.length() > 0) {
      for (RoleOrg role : departments) {
        if (defaultDepart.trim().equals(role.getRoleName().trim()))
        {
          dept = role.getRoleName();
          break;
        }
      }
    }
    return dept;
  }
  
  public static RoleOrg getUserDefaultReceiverDepartement(String user)
    throws Exception
  {
    UserAPI uapi = new UserAPI(user);
    String userDkey = String.valueOf(uapi.getUser().getUserID());
    DBUtil db = null;
    ResultSet rs = null;
    String rolesnames = "";
    try
    {
      db = new DBUtil();
      
      CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
      String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
      String sql = "select * from CSROLE where DKEY in ( select distinct CSUSERROLES.ROLEKEY from "+schema+".CTS_preferences INNER JOIN csrole on  "+schema+".CTS_preferences.DEFAULT_DEPARTMENT= CSROLE.Name INNER JOIN CSUSERROLES on CSUSERROLES.ROLEKEY = CSROLE.DKEY INNER JOIN CSUSER on CSUSER.DKEY = CSUSERROLES.USERKEY  where (CSUSERROLES.struc_receiver = 'true' or CSUSERROLES.IS_MANAGER = 'true' or CSUSERROLES.IS_SECRETARY = 'true') AND  "+schema+".CTS_preferences.USER_NAME = CSUSER.USERCODE AND CSUSER.DKEY = " + 
        userDkey + ")";
      rs = db.execQuery(sql);
      while (rs.next()) {
        rolesnames = rolesnames + "'" + rs.getString("NAME") + "'";
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e);
    }
    finally
    {
      DBUtil.closeRS(rs);
      DBUtil.close(db);
    }
    CTSObjectsFactory<RoleOrg> fct = new CTSObjectsFactory(RoleOrg.class, "CTS_ROLE_ORG");
    String sql = "select distinct (ROLE_NAME) from CTS_ROLE_ORG where IS_DISABLE in ('false')";
    if (rolesnames.length() > 0) {
      sql = sql + " AND ROLE_NAME in (" + rolesnames + ")";
    }
    return (RoleOrg)fct.list(sql).get(0);
  }
  
  public static String getUserDepartmentsByUser(String token)
    throws Exception
  {
    String user = new UserAPI(Long.valueOf(token).longValue()).getUser().getUserCode();
    Preference p = getCTSUserPreference(user);
    String roleNames = "";
    ObjectList<RoleOrg> departments = getUserDepartements(user);
    if (departments.size() > 0) {
      for (int i = 0; i < departments.size(); i++)
      {
        RoleOrg role = (RoleOrg)departments.get(i);
        if (i == 0) {
          roleNames = roleNames + "'" + role.getRoleName() + "'";
        } else {
          roleNames = roleNames + ",'" + role.getRoleName() + "'";
        }
      }
    }
    return roleNames;
  }
  //modified by mahmoud
  public static String getUserDefaultDepartmentPrivacy(String user, String delegatedDepartment)
    throws Exception
  {
    String depPrivacy = " 1=2 ";
    String privacy = "";
    String isManager = "";
    String isSecretary = "";
    String strucSender = "";
    String strucReceiver = "";
    String createOutgoing = "";
    String createIncoming = "";
    String eNotification = "";
    String sendAllEmp="";
    /**
     * Hossam Mohammed
     */
    String addSigenture="";
    String withoutPrintWatermark="";
    
    long roleId = 0L;
    DBUtil dbUtil = null;
    ResultSet rs = null;
    String defaultDepartment = "";
    try
    {
      long userId = new UserAPI(user).getUser().getUserID();
      dbUtil = new DBUtil();
      if ((delegatedDepartment != "undefined") && (delegatedDepartment!=null) && !(delegatedDepartment.isEmpty())) {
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
      if (rs.next())
      {
        privacy = rs.getString("PRIVACY");
        isManager = rs.getString("IS_MANAGER");
        eNotification = rs.getString("E_NOTIFICATIONS");
        isSecretary = rs.getString("IS_SECRETARY");
        strucSender = rs.getString("STRUC_SENDER");
        sendAllEmp = rs.getString("SEND_ALL_EMP");
        strucReceiver = rs.getString("STRUC_RECEIVER");
        createOutgoing = rs.getString("CREATE_OUTGOING");
        createIncoming = rs.getString("CREATE_INCOMING");
        withoutPrintWatermark = rs.getString("WITHOUT_PRINT_WATERMARK");
        CurrentESSession.setAttribute(P_CTS_IS_MANAGER, isManager);
        CurrentESSession.setAttribute(P_CTS_IS_SECRETARY, isSecretary);
        CurrentESSession.setAttribute(P_CTS_IS_SENDER, strucSender);
        CurrentESSession.setAttribute(P_CTS_IS_RECEIVER, strucReceiver);
        CurrentESSession.setAttribute(P_CTS_CREATE_OUTGOING, createOutgoing);
        CurrentESSession.setAttribute(P_CTS_CREATE_INCOMING, createIncoming);
        CurrentESSession.setAttribute(P_IS_MANAGER, isManager);
        CurrentESSession.setAttribute(P_E_NOTIFICATION, eNotification);
        CurrentESSession.setAttribute(P_CTS_SEND_ALL_EMP, sendAllEmp);
        CurrentESSession.setAttribute(P_CTSDEPARTMENT, defaultDepartment);
        
        
        /**
         * HOSSAM MOHAMMED
         */
        
//        CurrentESSession.setAttribute(P_CTS_ADD_SIGNETURE, addSigenture);
        CurrentESSession.setAttribute(P_CTS_WITHOUT_PRINT_WATERMARK, withoutPrintWatermark);
        
        for (int i = 16; i < numberOfColumns + 1; i++)
        {
          String fieldName = rsMetaData.getColumnName(i);
          CurrentESSession.setAttribute(fieldName, rs.getString(fieldName));
        }
      }
      privacy = ((privacy == null) || (privacy == "") ? Character.valueOf('1') : privacy).toString();
      if ((Boolean.valueOf(isManager).booleanValue()) || (Boolean.valueOf(isSecretary).booleanValue()) || (Boolean.valueOf(strucReceiver).booleanValue()))
      {
        depPrivacy = "TRANSFER_TO_DEPT in('" + defaultDepartment + "')";
        depPrivacy = depPrivacy + " and COALESCE(privacy,'0') <=" + privacy;
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
    	DBUtil.closeRS(rs);
      DBUtil.close(dbUtil);
    }
    return depPrivacy;
  }
  
  public static String getMaxUserPrivacyDelegation(String token, String delegatedDepartment)
    throws SQLException
  {
    String privacy = null;
    long roleId = 0L;
    String roleIds = "";
    DBUtil dbUtil = null;
    ResultSet rs = null;
    try
    {
      long userId = new UserAPI(token).getUser().getUserID();
      dbUtil = new DBUtil();
      ObjectList<RoleOrg> receivingDepartments = getUserDepartements(token);
      for (int i = 0; i < receivingDepartments.size(); i++)
      {
        roleId = new RoleAPI(((RoleOrg)receivingDepartments.get(i)).getRoleName()).getRole().getRoleID();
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
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
    	DBUtil.closeRS(rs);
      DBUtil.close(dbUtil);
    }
    return privacy;
  }

public static Preference getPreference() {
	return preference;
}

public static void setPreference(Preference preference) {
	CurrentCTSPreferences.preference = preference;
}

public static UserAPI getUserapi() {
	return userapi;
}

public static void setUserapi(UserAPI userapi) {
	CurrentCTSPreferences.userapi = userapi;
}

  private static void processCTSUserMenus(UserAPI user, String userDepartement) {
  	
  	try {
			Set<String> roleMenus = CtsMenuHelper.getUserRoleMenus(userDepartement, user);
			CurrentESSession.setAttribute(CTS_USER_MENUS, String.join(", ", roleMenus));
			
		} catch (ESException e) {
			e.printStackTrace();
		}
	}
  
public static List<String> getCtsUserMenus() {
	  
	  if(CurrentESSession.getAttributeString(CTS_USER_MENUS, "").equals(""))
	  {
		  return null;
	  }
	  else {
		  return Arrays.asList(CurrentESSession.getAttributeString(CTS_USER_MENUS, "").split("\\s*,\\s*"));
	  }
}
  
}
