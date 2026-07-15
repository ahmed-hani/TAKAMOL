package ects.cls.bo.home.impl;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.Preference;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.services.CTSCService;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.List;
import java.util.Vector;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class UserDelegations extends ACTSDBObject {
  public static final class Table {
    public static final String TableName = "CTS_USER_DELEGATION";
    
    public static final String DKEY = "DKEY";
    
    public static final String USERID = "USER_ID";
    
    public static final String DELEGATEID = "DELEGATE_ID";
    
    public static final String STARTDATE = "START_DATE";
    
    public static final String ENDDATE = "END_DATE";
    
    public static final String ENDHIGRIDATE = "END_HIGRI_DATE";
    
    public static final String STARTHIGRIDATE = "START_HIGRI_DATE";
    
    public static final String ISDELETED = "IS_DELETED";
    
    public static final String DELETEDATE = "DELETE_DATE";
    
    public static final String CANSIGN = "CANSIGN";
    
    public static final String DRAFT_ENABLED = "DRAFT_ENABLED";
    
    public static final String FOLLOWUP_ENABLED = "FOLLOWUP_ENABLED";
    
    public static final String INBOX_ENABLED = "INBOX_ENABLED";
    
    public static final String SENT_ENABLED = "SENT_ENABLED";
    
    public static final String REQUIRED_PRIVACY = "REQUIRED_PRIVACY";
    
    public static final String DELEGATED_DEPARTMENTS = "DELEGATED_DEPARTMENTS";
  }
  
  public UserDelegations() throws Exception {
    super("CTS_USER_DELEGATION");
  }
  
  public UserDelegations(String dKey) throws Exception {
    super("CTS_USER_DELEGATION", dKey);
  }
  
  public String getRequiredPrivacy() {
    return getStringAttribute("REQUIRED_PRIVACY", "");
  }
  
  public String getCanSign() {
    return getStringAttribute("CANSIGN", "");
  }
  
  public String getDraftEnabled() {
    return getStringAttribute("DRAFT_ENABLED", "");
  }
  
  public String getFollowupEnabled() {
    return getStringAttribute("FOLLOWUP_ENABLED", "");
  }
  
  public String getInboxEnabled() {
    return getStringAttribute("INBOX_ENABLED", "");
  }
  
  public String getSentEnabled() {
    return getStringAttribute("SENT_ENABLED", "");
  }
  
  public String getDelegatedDepartments() {
    return getStringAttribute("DELEGATED_DEPARTMENTS", "");
  }
  
  public List<UserDelegations> getUserDelegated(String user) throws Exception {
    CTSObjectsFactory<UserDelegations> fct = new CTSObjectsFactory(UserDelegations.class, "CTS_USER_DELEGATION");
    String sql = "select * from CTS_USER_DELEGATION where USER_ID = '" + user + "'";
    return (List<UserDelegations>)fct.list(sql);
  }
  
  public String checkOverlappingDelegation(String user, String StartA, String EndA) throws Exception {
    CTSObjectsFactory<UserDelegations> fct = new CTSObjectsFactory(UserDelegations.class, "CTS_USER_DELEGATION");
    Preference pre = new Preference();
    String toDepartment = pre.getDefaultDepartment(user);
    String sql = "";
    if (CurrentESSession.getAttribute("cts_db_type").toString().equalsIgnoreCase("sqlserver")) {
      sql = "select * from CTS_USER_DELEGATION where USER_ID = '" + user + "'";
      sql = String.valueOf(sql) + " and CONVERT(DATETIME,START_DATE,103) <= CONVERT(DATETIME,'" + EndA + "',103) and CONVERT(DATETIME," + "END_DATE" + ",103) >=CONVERT(DATETIME,'" + StartA + "',103)";
      sql = String.valueOf(sql) + " and DELEGATED_DEPARTMENTS like '" + toDepartment + "'";
    } else {
      sql = "select * from CTS_USER_DELEGATION where USER_ID = '" + user + "'";
      sql = String.valueOf(sql) + " and TO_DATE(START_DATE, 'dd/mm/yy')<=TO_DATE('" + EndA + "', 'dd/mm/yyyy') and TO_DATE(" + "END_DATE" + ", 'dd/mm/yy')>=TO_DATE('" + StartA + "', 'dd/mm/yyyy')";
      sql = String.valueOf(sql) + " and DELEGATED_DEPARTMENTS like '" + toDepartment + "'";
    } 
    ObjectList objectList = fct.list(sql);
    return String.valueOf(objectList.size());
  }
  
  public String checkOverlappingDelegationEdit(String user, String dKey, String StartA, String EndA) throws Exception {
    CTSObjectsFactory<UserDelegations> fct = new CTSObjectsFactory(UserDelegations.class, "CTS_USER_DELEGATION");
    Preference pre = new Preference();
    String toDepartment = pre.getDefaultDepartment(user);
    String sql = "";
    if (CurrentESSession.getAttribute("cts_db_type").toString().equalsIgnoreCase("sqlserver")) {
      sql = "select * from CTS_USER_DELEGATION where USER_ID = '" + user + "'";
      sql = String.valueOf(sql) + " and DKEY<>'" + dKey + "'";
      sql = String.valueOf(sql) + " and CONVERT(DATETIME,START_DATE,103)<=CONVERT(DATETIME,'" + EndA + "',103) and CONVERT(DATETIME," + "END_DATE" + ",103)>=CONVERT(DATETIME,'" + StartA + "',103)";
      sql = String.valueOf(sql) + " and DELEGATED_DEPARTMENTS like '" + toDepartment + "'";
    } else {
      sql = "select * from CTS_USER_DELEGATION where USER_ID = '" + user + "'";
      sql = String.valueOf(sql) + " and DKEY<>'" + dKey + "'";
      sql = String.valueOf(sql) + " and TO_DATE(START_DATE, 'dd/mm/yy')<=TO_DATE('" + EndA + "', 'dd/mm/yyyy') and TO_DATE(" + "END_DATE" + ", 'dd/mm/yy')>=TO_DATE('" + StartA + "', 'dd/mm/yyyy')";
      sql = String.valueOf(sql) + " and DELEGATED_DEPARTMENTS like '" + toDepartment + "'";
    } 
    ObjectList objectList = fct.list(sql);
    return String.valueOf(objectList.size());
  }
  
  public List<UserDelegations> getDelegations(String user) throws Exception {
    DBUtil db = null;
    CTSCService service = (CTSCService)clsStaticData.getService("ctsc");
    String dbname = service.getDBName();
    try {
      db = new DBUtil(dbname);
      CTSObjectsFactory<UserDelegations> fct = new CTSObjectsFactory(UserDelegations.class, "CTS_USER_DELEGATION");
      String sql = "";
      if (db.getJDBCDriverInfo().isSqlServer()) {
        sql = "select * from CTS_USER_DELEGATION where DELEGATE_ID = '" + user + "' and CONVERT(DATETIME,GETDATE(),103) between CONVERT(DATETIME, " + "START_DATE" + ",103) and CONVERT(DATETIME, " + "END_DATE" + ",103)";
      } else {
        sql = "select * from CTS_USER_DELEGATION where DELEGATE_ID = '" + user + "' and sysdate between " + "START_DATE" + " and " + "END_DATE";
      } 
      return (List<UserDelegations>)fct.list(sql);
    } finally {
      db.close();
    } 
  }
  
  public static String getDelegationForUser(String user) throws Exception {
    DBUtil db = null;
    CTSCService service = (CTSCService)clsStaticData.getService("ctsc");
    String dbname = service.getDBName();
    String userCode = "";
    String tokenCode = (new UserAPI(Long.valueOf(user).longValue())).getUser().getUserCode();
    Preference pre = new Preference();
    String DepartmentIds = pre.getDefaultDepartment(tokenCode);
    try {
      db = new DBUtil(dbname);
      userCode = (new UserAPI(Long.valueOf(user).longValue())).getUser().getUserCode();
      CTSObjectsFactory<UserDelegations> fct = new CTSObjectsFactory(UserDelegations.class, "CTS_USER_DELEGATION");
      String sql = "";
      if (db.getJDBCDriverInfo().isSqlServer()) {
        sql = "select * from CTS_USER_DELEGATION where DELEGATE_ID = '" + userCode + "' and CONVERT(DATETIME,GETDATE(),103) between CONVERT(DATETIME, " + "START_DATE" + ",103) and CONVERT(DATETIME, " + "END_DATE" + ",103)";
        sql = String.valueOf(sql) + " and DELEGATED_DEPARTMENTS ='" + DepartmentIds + "'";
      } else {
        sql = "select * from CTS_USER_DELEGATION where DELEGATE_ID = '" + userCode + "' and TRUNC(sysdate) between " + "START_DATE" + " and " + "END_DATE";
        sql = String.valueOf(sql) + " and DELEGATED_DEPARTMENTS ='" + DepartmentIds + "'";
      } 
      String delegatedUser = "";
      if (fct.list(sql).size() > 0) {
        for (int i = 0; i < fct.list(sql).size(); i++) {
          if (i == 0) {
            delegatedUser = String.valueOf(delegatedUser) + ((UserDelegations)fct.list(sql).get(i)).getStringAttribute("USER_ID", "");
          } else {
            delegatedUser = String.valueOf(delegatedUser) + "," + ((UserDelegations)fct.list(sql).get(i)).getStringAttribute("USER_ID", "");
          } 
        } 
      } else {
        delegatedUser = "0";
      } 
      return delegatedUser;
    } finally {
      db.close();
    } 
  }
  
  public static List<UserDelegations> getDelegation(String user) throws Exception {
    DBUtil db = null;
    CTSCService service = (CTSCService)clsStaticData.getService("ctsc");
    String dbname = service.getDBName();
    String userCode = "";
    String sql = "";
    try {
      userCode = (new UserAPI(Long.valueOf(user).longValue())).getUser().getUserCode();
      db = new DBUtil(dbname);
      CTSObjectsFactory<UserDelegations> fct = new CTSObjectsFactory(UserDelegations.class, "CTS_USER_DELEGATION");
      if (db.getJDBCDriverInfo().isSqlServer()) {
        sql = "select * from CTS_USER_DELEGATION where USER_ID = '" + userCode + "' and CONVERT(DATETIME,GETDATE(),103) between CONVERT(DATETIME, " + "START_DATE" + ",103) and CONVERT(DATETIME, " + "END_DATE" + ",103)";
      } else {
        sql = "select * from CTS_USER_DELEGATION where USER_ID = '" + userCode + "' and sysdate between " + "START_DATE" + " and " + "END_DATE";
      } 
      return (List<UserDelegations>)fct.list(sql);
    } finally {
      db.close();
    } 
  }
  
  public void deleteDelegatedUsers(String user) throws Exception {
    DBUtil db = null;
    ResultSet rs = null;
    CTSCService service = (CTSCService)clsStaticData.getService("ctsc");
    String dbname = service.getDBName();
    Vector<DBUtil.Field> fields = new Vector<>();
    try {
      db = new DBUtil(dbname);
      String sql = "delete from CTS_USER_DELEGATION where USER_ID = '" + user + "'";
      db.execQuery(sql);
    } catch (Exception e) {
      e.printStackTrace();
    } finally {
      DBUtil.closeRS(rs);
      DBUtil.close(db);
    } 
  }
  
  public JSONObject toJson() throws JSONException, ESException {
    JSONObject obj = new JSONObject();
    String fromuser = getStringAttribute("USER_ID", "");
    obj.put("FROMCODE", fromuser);
    UserAPI uapi = new UserAPI(fromuser);
    obj.put("FROMFULLNAME", CTSUtilities.getUserFullName(CurrentESSession.getPreferedUserLanguage(), uapi.getUser()));
    String touser = getStringAttribute("DELEGATE_ID", "");
    obj.put("TOCODE", touser);
    UserAPI uapito = new UserAPI(touser);
    obj.put("TOFULLNAME", CTSUtilities.getUserFullName(CurrentESSession.getPreferedUserLanguage(), uapito.getUser()));
    return obj;
  }
  
  public JSONObject saveDelegation(String fromDate, String toDate, String toContactGctId, boolean isEdit) {
    JSONObject jsonRet = new JSONObject();
    String retVal = "0";
    boolean retValEdit = false;
    String StartA = CTSUtilities.convertDateFormatTime(fromDate);
    String EndA = CTSUtilities.convertDateFormatTime(toDate);
    String delegationResult = "";
    try {
      setAttribute("USER_ID", CurrentCTSPreferences.getCtsUser().toString());
      setAttribute("DELEGATE_ID", (new UserAPI(Long.parseLong(toContactGctId))).getUser().getUserCode().toString());
      setAttribute("START_DATE", StartA);
      setAttribute("START_HIGRI_DATE", this.getAttribute("START_HIGRI_DATE"));
      setAttribute("END_DATE", EndA);
      setAttribute("END_HIGRI_DATE", this.getAttribute("END_HIGRI_DATE"));
      if (!isEdit) {
        delegationResult = checkOverlappingDelegation(CurrentCTSPreferences.getCtsUser(), StartA, EndA);
      } else {
        delegationResult = checkOverlappingDelegationEdit(CurrentCTSPreferences.getCtsUser(), getID(), StartA, EndA);
      } 
      if (delegationResult.equalsIgnoreCase("0")) {
        retVal = "1";
        retValEdit = true;
        save();
      } 
      if (isEdit) {
        jsonRet.put("EditDelegationResult", retValEdit);
      } else {
        jsonRet.put("CallDelegationResult", retVal);
      } 
    } catch (Exception e) {
      e.printStackTrace();
    } 
    return jsonRet;
  }
  
  public JSONObject saveDelegation(String toContactGctId, String fromDate, String toDate, String canSign, String draftEnabled, String inboxEnabled, String sentEnabled, String followUpEnabled, String requiredPrivacy, String toDepartmentIds, boolean isEdit) {
    JSONObject jsonRet = new JSONObject();
    String retVal = "0";
    boolean retValEdit = false;
    String StartA = CTSUtilities.convertDateFormatTime(fromDate);
    String EndA = CTSUtilities.convertDateFormatTime(toDate);
    String delegationResult = "";
    try {
      setAttribute("USER_ID", CurrentCTSPreferences.getCtsUser().toString());
      setAttribute("DELEGATE_ID", (new UserAPI(Long.parseLong(toContactGctId))).getUser().getUserCode().toString());
      setAttribute("CANSIGN", canSign);
      setAttribute("DRAFT_ENABLED", draftEnabled);
      setAttribute("INBOX_ENABLED", inboxEnabled);
      setAttribute("SENT_ENABLED", sentEnabled);
      setAttribute("FOLLOWUP_ENABLED", followUpEnabled);
      setAttribute("REQUIRED_PRIVACY", requiredPrivacy);
      setAttribute("DELEGATED_DEPARTMENTS", toDepartmentIds);
      setAttribute("START_DATE", StartA);
      setAttribute("START_HIGRI_DATE", CTSUtilities.convertDateToHijri(StartA));
      setAttribute("END_DATE", EndA);
      setAttribute("END_HIGRI_DATE", CTSUtilities.convertDateToHijri(EndA));
      if (!isEdit) {
        delegationResult = checkOverlappingDelegation(CurrentCTSPreferences.getCtsUser(), StartA, EndA);
      } else {
        delegationResult = checkOverlappingDelegationEdit(CurrentCTSPreferences.getCtsUser(), getID(), StartA, EndA);
      } 
      if (delegationResult.equalsIgnoreCase("0")) {
        retVal = "1";
        retValEdit = true;
        save();
      } 
      if (isEdit) {
        jsonRet.put("EditDelegationResult", retValEdit);
      } else {
        jsonRet.put("CallDelegationResult", retVal);
      } 
    } catch (Exception e) {
      e.printStackTrace();
    } 
    return jsonRet;
  }
  
	public static JSONObject getBothUserDelegationAndRejected(String token)throws Exception
	{
		
		JSONObject result = new JSONObject();
		ResultSet rs = null;
		DBUtil db  = null;
		PreparedStatement ps = null;
		StringBuffer query = new StringBuffer();
		query.append(" SELECT * FROM CTS_USER_DELEGATION_VIEW WHERE (delegate_id = '"+token+"' ");
		//if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver"))
		query.append(" AND ((GETDATE() BETWEEN CONVERT(DATETIME, START_DATE, 103) AND CONVERT(DATETIME, END_DATE, 103)) OR (GETDATE() >= CONVERT(DATETIME, START_DATE, 103) AND END_DATE IS NULL))) ");
		// else
		//	query.append(" AND ((sysdate BETWEEN start_date AND end_Date) OR (sysdate >= start_date AND end_date   IS NULL))) ");
		query.append(" OR (user_id = '"+token+"' and is_accepted = 0) AND is_deleted != 1 ");
		
		JSONArray delegationArr  = new JSONArray();
		JSONArray rejectDelegationArr  = new JSONArray();
		try
		{
			db = new DBUtil("CTS");
			ps = db.getConnection().prepareStatement(query.toString());
			rs = ps.executeQuery();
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
				 
				 if(obj.has("IS_ACCEPTED") && obj.getString("IS_ACCEPTED") != null && "0".equalsIgnoreCase(obj.getString("IS_ACCEPTED"))){
					 rejectDelegationArr.put(obj);
				 }else{
					 delegationArr.put(obj);
				 }
			}
			
			result.put("delegations", delegationArr);
			result.put("rejectedDelegations", rejectDelegationArr);
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.closePrepareStatement(ps);
			DBUtil.close(db);
		}
		return result;
		
	}
}
