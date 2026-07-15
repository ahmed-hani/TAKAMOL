package es.cls.ctsc.objects;

import java.sql.ResultSet;
import java.util.List;
import java.util.Vector;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.UserDelegation;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.objects.model.CTSValues;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.data.core.CoreDao;
import es.cls.services.CTSCService;

public class UserDelegation extends ACTSDBObject{

	public static final class Table {
		public static final String TableName   		= "CTS_USER_DELEGATION";
		public static final String DKEY        		= "DKEY";
		public static final String USERID      		= "USER_ID";
		public static final String DELEGATEID  		= "DELEGATE_ID";
		public static final String STARTDATE   		= "START_DATE";
		public static final String ENDDATE     		= "END_DATE";
		public static final String ENDHIGRIDATE  	= "END_HIGRI_DATE";
		public static final String STARTHIGRIDATE 	= "START_HIGRI_DATE";
		public static final String ISDELETED   		= "IS_DELETED";
		public static final String DELETEDATE 	 	= "DELETE_DATE";
		public static final String CANSIGN 	 		= "CANSIGN";
		public static final String DRAFT_ENABLED  	= "DRAFT_ENABLED";
		public static final String MYINBOX = "MYINBOX";
		public static final String INBOX_ENABLED 	= "INBOX_ENABLED";
		public static final String SENT_ENABLED 	= "SENT_ENABLED";
		public static final String CLOSED_ENABLED 	= "CLOSED_ENABLED";
		public static final String REQUIRED_PRIVACY = "REQUIRED_PRIVACY";
		public static final String DELEGATED_DEPARTMENTS = "DELEGATED_DEPARTMENTS";
		public static final String EMAIL_ENABLED    = "EMAIL_ENABLED";
		public static final String MYINBOX_ENABLED    = "MYINBOX";
		public static final String FOLLOWUP_ENABLED    = "FOLLOWUP_ENABLED";
		
		//mfd - m677 
		public static final String CAN_SEARCH = "CAN_SEARCH";
		public static final String CC_ENABLED 	= "CC_ENABLED";
		public static String getCcEnabled() {
			return CC_ENABLED;
		}
	}
	
	public UserDelegation() throws Exception {
		super(Table.TableName);
	}
	public UserDelegation(String dKey) throws Exception {
		super(Table.TableName,dKey);
	}

	//aaa - issue m215 ->
	public String getRequiredPrivacy(){
		return getStringAttribute(UserDelegation.Table.REQUIRED_PRIVACY,"");
	}
	//aaa - issue m215 <-
	public String getCanSign()
	{
		return getStringAttribute(UserDelegation.Table.CANSIGN,"");
	}
	
	public String getDraftEnabled()
	{
		return getStringAttribute(UserDelegation.Table.DRAFT_ENABLED,"");
	}
	public String getMyinboxEnabled() {
		return getStringAttribute(UserDelegation.Table.MYINBOX_ENABLED,"");
	}
	
	public String getFollowupEnabled()
	{
		return getStringAttribute(UserDelegation.Table.FOLLOWUP_ENABLED,"");
	}
	public String getInboxEnabled()
	{
		return getStringAttribute(UserDelegation.Table.INBOX_ENABLED,"");
	}
	public String getSentEnabled()
	{
		return getStringAttribute(UserDelegation.Table.SENT_ENABLED,"");
	}
	public String getClosedEnabled()
	{
		return getStringAttribute(UserDelegation.Table.CLOSED_ENABLED,"");
	}
	
	public String getDelegatedDepartments()
	{
		return getStringAttribute(UserDelegation.Table.DELEGATED_DEPARTMENTS,"");
	}
	
	public List<UserDelegation> getUserDelegated(String user) throws Exception {

		CTSObjectsFactory<UserDelegation> fct = new CTSObjectsFactory<>(UserDelegation.class, UserDelegation.Table.TableName);
		String sql = "select * from " +  UserDelegation.Table.TableName + " where " +  UserDelegation.Table.USERID + " = '" + user + "'";
		List<UserDelegation> userDelegated = fct.list(sql);
		return userDelegated;

	}
	
	public List<UserDelegation> getAdminDelegations() throws Exception {
		
		CTSObjectsFactory<UserDelegation> fct = new CTSObjectsFactory<>(UserDelegation.class, UserDelegation.Table.TableName);
		String sql = "select * from " +  UserDelegation.Table.TableName;
		List<UserDelegation> userDelegated = fct.list(sql);
		return userDelegated;
		
	}

	
	public String checkOverlappingDelegation(String user,String StartA,String EndA) throws Exception {
		//(StartA <= EndB)  and  (EndA >= StartB)
		CTSObjectsFactory<UserDelegation> fct = new CTSObjectsFactory<>(UserDelegation.class, UserDelegation.Table.TableName);
		
		// mfd - issue m211 ->
		Preference pre = new Preference();
        String toDepartment = pre.getDefaultDepartment(user);
        // mfd - issue m211 <-
        
		String sql = "";
		if(CurrentESSession.getAttribute("cts_db_type").toString().equalsIgnoreCase("sqlserver"))
		{
			sql = "select * from " +  UserDelegation.Table.TableName + " where " +  UserDelegation.Table.USERID + " = '" + user + "'";
			sql+=" and CONVERT(DATETIME," +  UserDelegation.Table.STARTDATE + ",103) <= CONVERT(DATETIME,'" +  EndA + "',103) and CONVERT(DATETIME," +  UserDelegation.Table.ENDDATE + ",103) >=CONVERT(DATETIME,'" +  StartA + "',103)";
			// mfd - issue m211 ->
			//sql+=" and "+UserDelegation.Table.DELEGATED_DEPARTMENTS+" like '" +toDepartment+"'";
			// mfd - issue m211 <-
		}
		else
		{
			sql = "select * from " +  UserDelegation.Table.TableName + " where " +  UserDelegation.Table.USERID + " = '" + user + "'";
			sql+=" and TO_DATE("+UserDelegation.Table.STARTDATE+", 'dd/mm/yy')<=TO_DATE('"+EndA+"', 'dd/mm/yyyy') and TO_DATE("+UserDelegation.Table.ENDDATE+", 'dd/mm/yy')>=TO_DATE('"+StartA+"', 'dd/mm/yyyy')";
			// mfd - issue m211 ->
			//sql+=" and "+UserDelegation.Table.DELEGATED_DEPARTMENTS+" like '" +toDepartment+"'";
			// mfd - issue m211 <-
		}
		
		List<UserDelegation> userDelegated = fct.list(sql);
		return String.valueOf(userDelegated.size());
	}
	
	public String checkOverlappingDelegationEdit(String user,String dKey,String StartA,String EndA) throws Exception {
		//(StartA <= EndB)  and  (EndA >= StartB)
		CTSObjectsFactory<UserDelegation> fct = new CTSObjectsFactory<>(UserDelegation.class, UserDelegation.Table.TableName);
		
		// mfd - issue m211 ->
		Preference pre = new Preference();
        String toDepartment = pre.getDefaultDepartment(user);
        // mfd - issue m211 <-
		
		String sql = "";
		if(CurrentESSession.getAttribute("cts_db_type").toString().equalsIgnoreCase("sqlserver"))
		{
			sql = "select * from " +  UserDelegation.Table.TableName + " where " +  UserDelegation.Table.USERID + " = '" + user + "'";
			sql+=" and "+UserDelegation.Table.DKEY+"<>'"+dKey+"'";
			sql+=" and CONVERT(DATETIME," +  UserDelegation.Table.STARTDATE + ",103)<=CONVERT(DATETIME,'" +  EndA + "',103) and CONVERT(DATETIME," +  UserDelegation.Table.ENDDATE + ",103)>=CONVERT(DATETIME,'" +  StartA + "',103)";
			// mfd - issue m211 ->
			sql+=" and "+UserDelegation.Table.DELEGATED_DEPARTMENTS+" like '" +toDepartment+"'";
			// mfd - issue m211 <-
		}
		else
		{
			sql = "select * from " +  UserDelegation.Table.TableName + " where " +  UserDelegation.Table.USERID + " = '" + user + "'";
			sql+=" and "+UserDelegation.Table.DKEY+"<>'"+dKey+"'";
			sql+=" and TO_DATE("+UserDelegation.Table.STARTDATE+", 'dd/mm/yy')<=TO_DATE('"+EndA+"', 'dd/mm/yyyy') and TO_DATE("+UserDelegation.Table.ENDDATE+", 'dd/mm/yy')>=TO_DATE('"+StartA+"', 'dd/mm/yyyy')";
			// mfd - issue m211 ->
			sql+=" and "+UserDelegation.Table.DELEGATED_DEPARTMENTS+" like '" +toDepartment+"'";
			// mfd - issue m211 <-
		}
		
		List<UserDelegation> userDelegated = fct.list(sql);
		
		return String.valueOf(userDelegated.size());

	}
	public List<UserDelegation> getDelegations(String user) throws Exception {

		DBUtil db = null;
		CTSCService service = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
		String dbname = service.getDBName();
		try
		{
			// this is to get the type of the database used and set the query accordingly;
			db = new DBUtil(dbname);
			CTSObjectsFactory<UserDelegation> fct = new CTSObjectsFactory<>(UserDelegation.class, UserDelegation.Table.TableName);
			String sql ="";
			if(db.getJDBCDriverInfo().isSqlServer())
			{
				sql = 	"select * from " + UserDelegation.Table.TableName + " where " + UserDelegation.Table.DELEGATEID + " = '" + user + "' and CONVERT(DATETIME,GETDATE(),103) between CONVERT(DATETIME, " + UserDelegation.Table.STARTDATE + ",103) and CONVERT(DATETIME, " + UserDelegation.Table.ENDDATE + ",103)";
			}
			else
			{
				 sql = "select * from " + UserDelegation.Table.TableName + " where " + UserDelegation.Table.DELEGATEID + " = '" + user + "' and TRUNC(sysdate) between "+ UserDelegation.Table.STARTDATE+" and " + UserDelegation.Table.ENDDATE;
			}
			return fct.list(sql);
		}
		finally
		{
			db.close();
		}
	}
	
	public static String getDelegationForUser(String user) throws Exception {

		DBUtil db = null;
		CTSCService service = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
		String dbname = service.getDBName();
		String userCode = "";
		// mfd - issue m252 ->
		String tokenCode = new UserAPI(Long.valueOf(user)).getUser().getUserCode();
		Preference pre = new Preference();
        String DepartmentIds = pre.getDefaultDepartment(tokenCode);
		// mfd - issue m252 <-
        
		try
		{
			db = new DBUtil(dbname);
			userCode =  new UserAPI(Long.valueOf(user)).getUser().getUserCode();
			
			CTSObjectsFactory<UserDelegation> fct = new CTSObjectsFactory<>(UserDelegation.class, UserDelegation.Table.TableName);
			String sql ="";
			if(db.getJDBCDriverInfo().isSqlServer())
			{
				 sql = 	"select * from " + UserDelegation.Table.TableName + " where " + UserDelegation.Table.DELEGATEID + " = '" + userCode + "' and CONVERT(DATETIME,GETDATE(),103) between CONVERT(DATETIME, " + UserDelegation.Table.STARTDATE + ",103) and CONVERT(DATETIME, " + UserDelegation.Table.ENDDATE + ",103)";
				 // mfd - issue m252 ->
				 //sql += " and DELEGATED_DEPARTMENTS ='"+DepartmentIds+"'";
				 // mfd - issue m252 <-
			}
			else
			{	
				// mfd - issue m245 
				//sql = "select * from " + UserDelegation.Table.TableName + " where " + UserDelegation.Table.DELEGATEID + " = '" + userCode + "' and sysdate between "+ UserDelegation.Table.STARTDATE+" and " + UserDelegation.Table.ENDDATE;
				sql = "select * from " + UserDelegation.Table.TableName + " where " + UserDelegation.Table.DELEGATEID + " = '" + userCode + "' and TRUNC(sysdate) between "+ UserDelegation.Table.STARTDATE+" and " + UserDelegation.Table.ENDDATE;
				
				// mfd - issue m252 ->
				//sql += " and DELEGATED_DEPARTMENTS ='"+DepartmentIds+"'";
				// mfd - issue m252 <-
			}
			// mfd - issue m259 ->
			//return fct.list(sql).size()>0?fct.list(sql).get(0).getStringAttribute(UserDelegation.Table.USERID, ""):"0";
			String delegatedUser = "";
	        if(fct.list(sql).size()>0){
	            for(int i=0;i<fct.list(sql).size();i++){
	                if(i==0){
	                    delegatedUser = delegatedUser + fct.list(sql).get(i).getStringAttribute(UserDelegation.Table.USERID, "");
	                    delegatedUser += "//"+fct.list(sql).get(i).getStringAttribute(UserDelegation.Table.DELEGATED_DEPARTMENTS, "");
						// CTS revamping menus
	                    delegatedUser += "//"+fct.list(sql).get(i).getStringAttribute(UserDelegation.Table.DKEY, "");
	                }else{
	                    delegatedUser = delegatedUser + "," + fct.list(sql).get(i).getStringAttribute(UserDelegation.Table.USERID, "");
	                    delegatedUser += "//"+fct.list(sql).get(i).getStringAttribute(UserDelegation.Table.DELEGATED_DEPARTMENTS, "");
						// CTS revamping menus
	                    delegatedUser += "//"+fct.list(sql).get(i).getStringAttribute(UserDelegation.Table.DKEY, "");
	                }
	            }
	        }else{
	            delegatedUser = "0";
	        }
	        return delegatedUser;
			// mfd - issue m259 <-
		}
		finally
		{
			db.close();
		}
	}
	
	public static List<UserDelegation> getDelegation(String user) throws Exception {

		DBUtil db = null;
		CTSCService service = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
		String dbname = service.getDBName();
		String userCode = "";
		String sql ="";
		try
		{
			userCode =  new UserAPI(Long.valueOf(user)).getUser().getUserCode();
			db = new DBUtil(dbname);
			CTSObjectsFactory<UserDelegation> fct = new CTSObjectsFactory<>(UserDelegation.class, UserDelegation.Table.TableName);
			if(db.getJDBCDriverInfo().isSqlServer())
			{
				sql = 	"select * from " + UserDelegation.Table.TableName + " where " + UserDelegation.Table.USERID + " = '" + CurrentESSession.getUserCode() + "' "
						+ " and " + UserDelegation.Table.DELEGATEID + " = '" + userCode
						+ "' and CONVERT(DATETIME,GETDATE(),103) between CONVERT(DATETIME, " + UserDelegation.Table.STARTDATE + ",103) and CONVERT(DATETIME, " + UserDelegation.Table.ENDDATE + ",103)";
			}
			else
			{
				// mfd - m632
				//sql = "select * from " + UserDelegation.Table.TableName + " where " + UserDelegation.Table.USERID + " = '" + userCode + "' and sysdate between "+ UserDelegation.Table.STARTDATE+" and " + UserDelegation.Table.ENDDATE;
				sql = "select * from " + UserDelegation.Table.TableName + " where " + UserDelegation.Table.USERID + " = '" + CurrentESSession.getUserCode() + "'" 
						+ " and " + UserDelegation.Table.DELEGATEID + " = '" +userCode
						+ "' and ((sysdate between "+ UserDelegation.Table.STARTDATE+" and " + UserDelegation.Table.ENDDATE+ ") or sysdate like "+UserDelegation.Table.STARTDATE+" or sysdate like "+UserDelegation.Table.ENDDATE+" )" ;
			}
			return fct.list(sql);
		}
		finally
		{
			db.close();
		}
	}
	public static List<UserDelegation> getDelegation(String user,String delegatedDepartment) throws Exception {
		DBUtil db = null;
		CTSCService service = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
		String dbname = service.getDBName();
		String userCode = "";
		String sql ="";
		try{
			userCode =  new UserAPI(Long.valueOf(user)).getUser().getUserCode();
			db = new DBUtil(dbname);
			CTSObjectsFactory<UserDelegation> fct = new CTSObjectsFactory<>(UserDelegation.class, UserDelegation.Table.TableName);
			if(db.getJDBCDriverInfo().isSqlServer()){
				sql = 	"select * from " + UserDelegation.Table.TableName + " where " + UserDelegation.Table.USERID + " = '" + userCode + "' and CONVERT(DATETIME,GETDATE(),103) between CONVERT(DATETIME, " + UserDelegation.Table.STARTDATE + ",103) and CONVERT(DATETIME, " + UserDelegation.Table.ENDDATE + ",103)";
			}else{
				sql = "select * from " + UserDelegation.Table.TableName
					+ " where " + UserDelegation.Table.USERID + " = '" + userCode + "' "
					+ " and " + UserDelegation.Table.DELEGATED_DEPARTMENTS + " = '"+delegatedDepartment+"' "
					+ " and " + UserDelegation.Table.DELEGATEID + " = '"+CurrentESSession.getUserCode()+"' "
					+ " and ((sysdate between "+ UserDelegation.Table.STARTDATE+" and " + UserDelegation.Table.ENDDATE+ ") "
					+ " or sysdate like "+UserDelegation.Table.STARTDATE
					+ " or sysdate like "+UserDelegation.Table.ENDDATE+" )" ;
			}
			return fct.list(sql);
		}finally{
			db.close();
		}
	}
	public void deleteDelegatedUsers (String user) throws Exception {

		DBUtil db = null;
		ResultSet rs = null;
		CTSCService service = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
		String dbname = service.getDBName();
		Vector<Field> fields = new Vector<Field>();
		
		try {
			db = new DBUtil(dbname);
			String sql = "delete from " + Table.TableName + " where " + Table.USERID + " = '"+user+"'";
			/*int result = db.execDeletePrepareStatement(Table.TableName, new Vector<Field>() ,Table.USERID + " = '"+user+"'");*/
			db.execQuery(sql);

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
	}


	public JSONObject toJson() throws JSONException, ESException {
		JSONObject obj= new JSONObject();
		String fromuser= getStringAttribute(Table.USERID, "");
		obj.put("FROMCODE",fromuser);
		UserAPI uapi= new UserAPI(fromuser);
		obj.put("FROMFULLNAME",CTSUtilities.getUserFullName(CurrentESSession.getPreferedUserLanguage(), uapi.getUser()));
		String touser= getStringAttribute(Table.DELEGATEID, "");
		obj.put("TOCODE",touser);
		UserAPI uapito= new UserAPI(touser);
		obj.put("TOFULLNAME",CTSUtilities.getUserFullName(CurrentESSession.getPreferedUserLanguage(), uapito.getUser()));
		
		return obj;
	}
	
	public JSONObject saveDelegation(String fromDate, String toDate,
			String toContactGctId,boolean isEdit) {
		
		JSONObject jsonRet  = new JSONObject();
		String retVal       = "0";
		boolean  retValEdit = false;
		String StartA		=	CTSUtilities.convertDateFormatTime(fromDate);
		String EndA			=	CTSUtilities.convertDateFormatTime(toDate);
		String delegationResult = "";
		try 
		{
			setAttribute(UserDelegation.Table.USERID , CurrentCTSPreferences.getCtsUser().toString());
		    setAttribute(UserDelegation.Table.DELEGATEID, new UserAPI(Long.parseLong(toContactGctId)).getUser().getUserCode().toString());
			setAttribute(UserDelegation.Table.STARTDATE,StartA);
			setAttribute(UserDelegation.Table.STARTHIGRIDATE, CTSUtilities.convertDateToHijri(StartA));
			setAttribute(UserDelegation.Table.ENDDATE, EndA);
			setAttribute(UserDelegation.Table.ENDHIGRIDATE,  CTSUtilities.convertDateToHijri(EndA));
			if(!isEdit)
				delegationResult = checkOverlappingDelegation(CurrentCTSPreferences.getCtsUser(),StartA,EndA);
			else
				delegationResult = checkOverlappingDelegationEdit(CurrentCTSPreferences.getCtsUser(),getID(),StartA,EndA);
			
			if(delegationResult.equalsIgnoreCase("0"))
			{
				retVal = "1";
				retValEdit = true;
				save();
			} 
			if(isEdit)
			{
				jsonRet.put("EditDelegationResult",retValEdit);
			}else
			{
				jsonRet.put("CallDelegationResult", retVal);
			}
		} 
		catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRet;
	}
	
	/**
	 * 
	 * @param toContactGctId
	 * @param fromDate
	 * @param toDate
	 * @param canSign
	 * @param draftEnabled
	 * @param inboxEnabled
	 * @param sentEnabled
	 * @param cc_Enabled
	 * @param requiredPrivacy
	 * @param toDepartmentIds
	 * @param isEdit
	 * @param myInbox
	 * @return
	 */
	public JSONObject saveDelegation(String toContactGctId, String fromDate, String toDate,
			String canSign, String draftEnabled, String inboxEnabled,
			String sentEnabled,  String requiredPrivacy,String toDepartmentIds,	
			boolean isEdit,String cc_Enabled,String myInbox) {
		
		JSONObject jsonRet  = new JSONObject();
		String retVal       = "0";
		boolean  retValEdit = false;
		String StartA		=	CTSUtilities.convertDateFormatTime(fromDate);
		String EndA			=	CTSUtilities.convertDateFormatTime(toDate);
		String delegationResult = "";
		try 
		{
			setAttribute(UserDelegation.Table.USERID , CurrentCTSPreferences.getCtsUser().toString());
		    setAttribute(UserDelegation.Table.DELEGATEID, new UserAPI(Long.parseLong(toContactGctId)).getUser().getUserCode().toString());
			setAttribute(UserDelegation.Table.CANSIGN, canSign);
			setAttribute(UserDelegation.Table.DRAFT_ENABLED, draftEnabled);
			setAttribute(UserDelegation.Table.INBOX_ENABLED, inboxEnabled);
			setAttribute(UserDelegation.Table.SENT_ENABLED, sentEnabled);
//			setAttribute(UserDelegation.Table.FOLLOWUP_ENABLED, followUpEnabled);
			
			setAttribute(UserDelegation.Table.REQUIRED_PRIVACY, requiredPrivacy);
			setAttribute(UserDelegation.Table.DELEGATED_DEPARTMENTS, toDepartmentIds);
			setAttribute(UserDelegation.Table.STARTDATE,StartA);
			setAttribute(UserDelegation.Table.STARTHIGRIDATE, CTSUtilities.convertDateToHijri(StartA));
			setAttribute(UserDelegation.Table.ENDDATE, EndA);
			setAttribute(UserDelegation.Table.ENDHIGRIDATE,  CTSUtilities.convertDateToHijri(EndA));
			setAttribute(UserDelegation.Table.CC_ENABLED,cc_Enabled );
			setAttribute(UserDelegation.Table.MYINBOX,myInbox );
			if(!isEdit)
			{
				delegationResult = checkOverlappingDelegation(CurrentCTSPreferences.getCtsUser(),StartA,EndA);
			}
			else
			{
				delegationResult = checkOverlappingDelegationEdit(CurrentCTSPreferences.getCtsUser(),getID(),StartA,EndA);
			}
			
			if(delegationResult.equalsIgnoreCase("0"))
			{
				retVal = "1";
				retValEdit = true;
				save();
			} 
			if(isEdit)
			{
				jsonRet.put("EditDelegationResult",retValEdit);
			}else
			{
				jsonRet.put("CallDelegationResult", retVal);
			}
		} 
		catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRet;
	}
	public JSONObject saveDelegations(String toContactGctId, String fromDate, String toDate,
			String canSign, String draftEnabled, String inboxEnabled,
			String sentEnabled, String requiredPrivacy,	String toDepartmentIds,
			boolean isEdit,String emailEnabled, String CC_Enabled, String myInboxEnabled) {
		
		JSONObject jsonRet  = new JSONObject();
		String retVal       = "0";
		boolean  retValEdit = false;
		String StartA		=	CTSUtilities.convertDateFormatTime(fromDate);
		String EndA			=	CTSUtilities.convertDateFormatTime(toDate);
		String delegationResult = "";
		try 
		{
			setAttribute(UserDelegation.Table.USERID , CurrentCTSPreferences.getCtsUser().toString());
			setAttribute(UserDelegation.Table.DELEGATEID, new UserAPI(Long.parseLong(toContactGctId)).getUser().getUserCode().toString());
			setAttribute(UserDelegation.Table.CANSIGN, canSign);
			setAttribute(UserDelegation.Table.DRAFT_ENABLED, draftEnabled);
			setAttribute(UserDelegation.Table.INBOX_ENABLED, inboxEnabled);
			setAttribute(UserDelegation.Table.SENT_ENABLED, sentEnabled);
//			setAttribute(UserDelegation.Table.CLOSED_ENABLED, closedEnabled);
			setAttribute(UserDelegation.Table.MYINBOX, myInboxEnabled);
			setAttribute(UserDelegation.Table.CC_ENABLED, CC_Enabled);
			setAttribute(UserDelegation.Table.REQUIRED_PRIVACY, requiredPrivacy);
			setAttribute(UserDelegation.Table.DELEGATED_DEPARTMENTS, toDepartmentIds);
			setAttribute(UserDelegation.Table.STARTDATE,StartA);
			setAttribute(UserDelegation.Table.STARTHIGRIDATE, CTSUtilities.convertDateToHijri(StartA));
			setAttribute(UserDelegation.Table.ENDDATE, EndA);
			setAttribute(UserDelegation.Table.ENDHIGRIDATE,  CTSUtilities.convertDateToHijri(EndA));
//			setAttribute(UserDelegation.Table.EMAIL_ENABLED,  emailEnabled);
			
			if(!isEdit)
			{
				delegationResult = checkOverlappingDelegation(CurrentCTSPreferences.getCtsUser(),StartA,EndA);
			}
			else
			{
				delegationResult = checkOverlappingDelegationEdit(CurrentCTSPreferences.getCtsUser(),getID(),StartA,EndA);
			}
			
			if(delegationResult.equalsIgnoreCase("0"))
			{
				retVal = "1";
				retValEdit = true;
				save();
			} 
			if(isEdit)
			{
				jsonRet.put("EditDelegationResult",retValEdit);
			}else
			{
				jsonRet.put("CallDelegationResult", retVal);
			}
		} 
		catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRet;
	}
	// mfd - m677 >
	public static String getDelegationUserForAdvanceSearch(String user,String canSearch) throws Exception {
        DBUtil db = null;
        CTSCService service = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
        String dbname = service.getDBName();
        String userCode = "";
        String tokenCode = new CoreDao().getUserByDkey(Long.parseLong(user)).getUsercode();
        Preference pre = new Preference();
        String DepartmentIds = pre.getDefaultDepartment(tokenCode);
        try{
            db = new DBUtil(dbname);
            userCode = new UserAPI(Long.valueOf(user)).getUser().getUserCode();
            CTSObjectsFactory<UserDelegation> fct = new CTSObjectsFactory<>(UserDelegation.class, UserDelegation.Table.TableName);
            String sql ="";
            if(db.getJDBCDriverInfo().isSqlServer()){
                 sql = "select * from " + UserDelegation.Table.TableName + " where " + UserDelegation.Table.DELEGATEID + " = '" + userCode + "' and CONVERT(DATETIME,GETDATE(),103) between CONVERT(DATETIME, " + UserDelegation.Table.STARTDATE + ",103) and CONVERT(DATETIME, " + UserDelegation.Table.ENDDATE + ",103)";
                 sql += " and DELEGATED_DEPARTMENTS ='"+DepartmentIds+"' and CAN_SEARCH = '"+canSearch+"'";
            }
            else{	
                sql = "select * from " + UserDelegation.Table.TableName + " where " + UserDelegation.Table.DELEGATEID + " = '" + userCode + "' and TRUNC(sysdate) between "+ UserDelegation.Table.STARTDATE+" and " + UserDelegation.Table.ENDDATE;
                sql += " and DELEGATED_DEPARTMENTS ='"+DepartmentIds+"' and CAN_SEARCH = '"+canSearch+"'";
            }
            String delegatedUser = "";
            if(fct.list(sql).size()>0){
                for(int i=0;i<fct.list(sql).size();i++){
                    if(i==0){
                        delegatedUser = delegatedUser + fct.list(sql).get(i).getStringAttribute(UserDelegation.Table.USERID, "");
                    }else{
                        delegatedUser = delegatedUser + "," + fct.list(sql).get(i).getStringAttribute(UserDelegation.Table.USERID, "");
                    }
                }
            }else{
                delegatedUser = "0";
            }
            return delegatedUser;
        }
        finally{
            db.close();
        }
    }
	public JSONObject saveDelegation(String toContactGctId, String fromDate, String toDate,
        String canSign, String draftEnabled, String inboxEnabled,
        String sentEnabled, String CC_Enabled, String requiredPrivacy,
        String toDepartmentIds,	boolean isEdit,String myInbox) {
        JSONObject jsonRet = new JSONObject();
        String retVal = "0";
        boolean retValEdit = false;
        String StartA	=	CTSUtilities.convertDateFormatTime(fromDate);
        String EndA	=	CTSUtilities.convertDateFormatTime(toDate);
        String delegationResult = "";
        try {
            setAttribute(UserDelegation.Table.USERID , CurrentCTSPreferences.getCtsUser().toString());
            setAttribute(UserDelegation.Table.DELEGATEID, new UserAPI(Long.parseLong(toContactGctId)).getUser().getUserCode().toString());
            setAttribute(UserDelegation.Table.CANSIGN, canSign);
            setAttribute(UserDelegation.Table.DRAFT_ENABLED, draftEnabled);
            setAttribute(UserDelegation.Table.INBOX_ENABLED, inboxEnabled);
            setAttribute(UserDelegation.Table.SENT_ENABLED, sentEnabled);
//            setAttribute(UserDelegation.Table.FOLLOWUP_ENABLED, followUpEnabled);
            setAttribute(UserDelegation.Table.CC_ENABLED, CC_Enabled);
			setAttribute(UserDelegation.Table.MYINBOX, myInbox);
            setAttribute(UserDelegation.Table.REQUIRED_PRIVACY, requiredPrivacy);
            setAttribute(UserDelegation.Table.DELEGATED_DEPARTMENTS, toDepartmentIds);
            setAttribute(UserDelegation.Table.STARTDATE,StartA);
            setAttribute(UserDelegation.Table.STARTHIGRIDATE, CTSUtilities.convertDateToHijri(StartA));
            setAttribute(UserDelegation.Table.ENDDATE, EndA);
            setAttribute(UserDelegation.Table.ENDHIGRIDATE, CTSUtilities.convertDateToHijri(EndA));
//            setAttribute(UserDelegation.Table.CAN_SEARCH, canSearch);

            if(!isEdit){
                delegationResult = checkOverlappingDelegation(CurrentCTSPreferences.getCtsUser(),StartA,EndA);
            }else{
                delegationResult = checkOverlappingDelegationEdit(CurrentCTSPreferences.getCtsUser(),getID(),StartA,EndA);
            }                
            if(delegationResult.equalsIgnoreCase("0")){
                retVal = "1";
                retValEdit = true;
                save();
            } 
            if(isEdit){
                jsonRet.put("EditDelegationResult",retValEdit);
            }else{
                jsonRet.put("CallDelegationResult", retVal);
            }
        }catch (Exception e) {
            e.printStackTrace();
        }
        return jsonRet;
    }
	// mfd - m677 <
	// CTS revamping menus >>
	public List<UserDelegation> getDelegationById(String delegationId) throws Exception {
		DBUtil db = null;
		CTSCService service = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
		String dbname = service.getDBName();
		try{
			db = new DBUtil(dbname);
			CTSObjectsFactory<UserDelegation> fct = new CTSObjectsFactory<>(UserDelegation.class, UserDelegation.Table.TableName);
			String sql ="";
			if(db.getJDBCDriverInfo().isSqlServer()){
				sql = 	"select * from " + UserDelegation.Table.TableName + " where " + UserDelegation.Table.DKEY + " = '" + delegationId + "' and CONVERT(DATETIME,GETDATE(),103) between CONVERT(DATETIME, " + UserDelegation.Table.STARTDATE + ",103) and CONVERT(DATETIME, " + UserDelegation.Table.ENDDATE + ",103)";
			}else{
				 sql = "select * from " + UserDelegation.Table.TableName + " where " + UserDelegation.Table.DKEY + " = '" + delegationId + "' and sysdate between "+ UserDelegation.Table.STARTDATE+" and " + UserDelegation.Table.ENDDATE;
			}
			return fct.list(sql);
		}finally{
			db.close();
		}
	}
	// CTS revamping menus <<
}
