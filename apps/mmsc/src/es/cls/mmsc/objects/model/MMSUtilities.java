package es.cls.mmsc.objects.model;

import java.util.Calendar;
import java.util.Date;
import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;

import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.control.impl.ControlDateHijri;
import es.cls.core.db.DBUtil;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
//import es.cls.core.sysobjects.UserAPI;
import es.cls.ctsc.objects.UserAPI;
import es.cls.core.sysobjects.RoleAPI.candidateRole;
import es.cls.core.sysobjects.UserAPI.candidateUser;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.bam.Audit;
import es.cls.ctsc.bam.BamActionsCTSC;
import es.cls.ctsc.objects.Preference;
import es.cls.ctsc.objects.RoleOrg;
import es.cls.ctsc.objects.baseAction.BaseAction;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.fld.Folder;
import es.cls.services.CTSCService;
import es.cls.services.MMSCService;

public class MMSUtilities {

	public static final JSONObject getJsonObjectData(Object clazz)
	{
		JSONObject jsonO = null;
		try {
			Gson gson = new GsonBuilder().serializeNulls().create();
			String json = gson.toJson(clazz);
			jsonO = new JSONObject(json);
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		return jsonO;
		
	}
	
	public static final JSONObject getJsonObjectData(Object clazz, String objectName)
	{
		JSONObject jsonO = null;
		JSONObject jsonRet = null;
		try {
			jsonRet = new JSONObject();
			Gson gson = new GsonBuilder().serializeNulls().create();
			String json = gson.toJson(clazz);
			jsonO = new JSONObject(json);
			jsonRet.put(objectName, jsonO);
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		return jsonRet;
		
	}
	public static JSONArray convertToJSONArray(ResultSet resultSet)
            throws Exception {
        JSONArray jsonArray = new JSONArray();
        JSONObject obj = null;
        while (resultSet.next()) {
            obj = new JSONObject();
            int total_rows = resultSet.getMetaData().getColumnCount();
            for (int i = 0; i < total_rows; i++) {
                obj.put(resultSet.getMetaData().getColumnLabel(i + 1).toUpperCase(), resultSet.getObject(i + 1));
            }
            jsonArray.put(obj);
        }
        return jsonArray;
    }
	public static JSONObject convertToJSONObject(ResultSet resultSet)
            throws Exception {
		JSONObject jsonObject = new JSONObject();
        while (resultSet.next()) {
            int total_rows = resultSet.getMetaData().getColumnCount();
            for (int i = 0; i < total_rows; i++) {
                jsonObject.put(resultSet.getMetaData().getColumnLabel(i + 1)
                        .toLowerCase(), resultSet.getObject(i + 1));
            }
        }
        return jsonObject;
    }
	public static int convertTimeToMinutes(String time)
            throws Exception {
		int ret = 0;
		String AMPM = "AM";
		if(time.contains("AM")){
			AMPM = "AM";
			time = time.replace("AM", "");
		}else{
			AMPM = "PM";
			time = time.replace("PM", "");
		}
		int hours = Integer.parseInt(time.split(":")[0]);
		int minutes = Integer.parseInt(time.split(":")[1]);
		if(AMPM == "PM" && hours<12){
			hours = hours+12;
		}
		if(AMPM == "AM" && hours==12){
			hours = hours-12;
		}
		hours = hours * 60;
		ret = hours + minutes;
        return ret;
    }
	public static boolean checkConflictTimes(int firstMeetingBeginTime,int firstMeetingEndTime,int secondMeetingBeginTime,int secondMeetingEndTime){
		boolean result = false;
		if(firstMeetingBeginTime < secondMeetingBeginTime){
			if(firstMeetingEndTime < secondMeetingBeginTime){
				result = false;
			}else if(firstMeetingEndTime > secondMeetingBeginTime){
				result = true;
			}else{
				result = false;
			}
		}else if(firstMeetingBeginTime > secondMeetingBeginTime){
			if(firstMeetingBeginTime < secondMeetingEndTime){
				result = true;
			}else if(firstMeetingBeginTime > secondMeetingEndTime){
				result = false;
			}else{
				result = false;
			}
		}else{
			result = true;
		}
		return result;
    }
	
	/*public static final JSONArray getJsonListObjectData(List clazz)
	{
		JSONArray jsonRet = null;
		try
		{
			jsonRet = new JSONArray();
			
			JSONObject jsonO = null;
			Gson gson = new GsonBuilder().serializeNulls().create();
			for (int i=0;i<clazz.size();i++)
			{
				String json = gson.toJson(clazz.get(i));
				jsonO = new JSONObject(json);
				jsonRet.put(jsonO);
			}
			
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		return jsonRet;
		
	}*/
	
	 public static final String getUserFullName(String language, candidateUser user)  {
		 String name = "";
		 if (language.equalsIgnoreCase("ar")) {
			 String firstname = user.getSuppField("FIRSTNAME_AR");
			 if (firstname == null) {
				 firstname = "";
			 }
			 String lastname = user.getSuppField("LASTNAME_AR");
			 if (lastname == null) {
				 lastname = "";
			 }
			 name = firstname + " " + lastname;
			 JSONObject usrJSON;
			try {
				usrJSON = CurrentCTSPreferences.getUserBasicInfo(user.getUserCode());
				 name=usrJSON.getString("firstNameAr")+ " "+usrJSON.getString("lastNameAr");

			} catch (Exception e) {
				e.printStackTrace();
			}
			
		 } else 
		 {
			 name = user.getUserFirstName() + " " + user.getUserLastName();
		 }
		 
		 if (name.trim().length() == 0) {
			 name = user.getUserCode();
		 }
		 return name;
	 }
	 
	 public static final String getRoleFullName(String language, candidateRole role) {
		 String roleName = "";
		 if (language.equalsIgnoreCase("ar")) {
			 roleName = role.getSuppField("DESCRIPTION_AR");
		 } 
		 else 
		 {
			 roleName = role.getRoleName(); 
		 }
		 if (roleName == null || roleName.trim().length() == 0) {
			 roleName = role.getRoleName();
		 }
		 return roleName;
	 }
	 
	 public static final String convertDateFormat(String dateS) 
	 {
		 String dateRet = "";
		 DateFormat dateFormat = null;
		 DateFormat dateFormatNeeded = null;
		 Date date = null;
		 try
		 {
			 dateFormat 		=  new SimpleDateFormat("yyyyMMdd");
			 if(null != dateS)
				 if(dateS.contains("/") || dateS.contains("-"))
					 dateFormat 		=  new SimpleDateFormat("dd/MM/yyyy");
			 dateFormatNeeded 	=  new SimpleDateFormat("MM-dd-yyyy hh:mm:ss");
			 if(dateS != null && !dateS.isEmpty())
			 {
				 date 				= dateFormat.parse(dateS);
				 dateRet 			= dateFormatNeeded.format(date);
			 }
		 }
		 catch (ParseException e)
		 {
			 e.printStackTrace();
		 }
		 return dateRet;
	 }
	public static final Date converStringDate(String dateS)
	{
		 DateFormat dateFormat = null;
		 Date date = null;
		 try
		 {
			 dateFormat 		=  new SimpleDateFormat("dd/MM/yyyy");
			 if(dateS != null && !dateS.isEmpty())
			 {
				 date 				= dateFormat.parse(dateS);
			 }
		 }
		 catch (ParseException e)
		 {
			 e.printStackTrace();
		 }
		 return date;
	}
	 
	public static final String convertDateToHijri(String dateS)
	{
		Date date = converStringDate(dateS);
		String dateHijri = "";
		 if(dateS != null && !dateS.isEmpty())
		 {
			 dateHijri = ControlDateHijri.getHijriDate(date,"dd/MM/yyyy");
		 }
		return dateHijri;
	}
	
	
	public static final String convertDateFormatTime(String dateS) 
	 {
		 DateFormat dateFormat = null;
		 String date = null;
		 try
		 {
			 dateFormat = new SimpleDateFormat("dd/MM/yyyy"); 
			 String datee = dateS.substring(6, dateS.length()-2);
			 
			 if(dateS != null && !dateS.isEmpty())
			 {
				 date  = dateFormat.format(new Date(Long.valueOf(datee)));
			 }
		 }
		 catch (Exception e)
		 {
			 e.printStackTrace();
		 }
		 return date;
	 }
	 public static Element getVIPTreeStructure(String token)
		{
		 	CTSCService service = null;
			HashtableParams ht 	= null;
			UserAPI user 		= null;
			String usercode 	= null;
			Element tree 		= null;
			try
			{
				ht 	= new HashtableParams();
				service 	= (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
				user 		= new UserAPI(Long.valueOf(token));
				usercode 	= user.getUser().getUserCode();
				tree 		= service.getVipTreeStructure(ht, usercode);
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
			return tree;
		}	 
	 public static Element getTreeStructure(String token)
		{
		 	MMSCService service = null;
			HashtableParams ht 	= null;
			UserAPI user 		= null;
			String usercode 	= null;
			Element tree 		= null;
			try
			{
				ht 	= new HashtableParams();
				service 	= (MMSCService) clsStaticData.getService(MMSCService.SERVICE_NAME_MMSC);
				user 		= new UserAPI(Long.valueOf(token));
				usercode 	= user.getUser().getUserCode();
				tree 		= service.getTreeStructure(ht, usercode);
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
			return tree;
		}
	 public static boolean isExternalOrg(String from, String category)
		{
			boolean isExternal = false;
			if((from.equalsIgnoreCase("sender") && category.equalsIgnoreCase("incoming"))
					|| (from.equalsIgnoreCase("receiver") && category.equalsIgnoreCase("outgoing")))
			{
				isExternal = true;
			}
			return isExternal;
		}
	 
	 public static boolean isInternalOrg(String from, String category)
	 {
		 boolean isInternal = false;
		 if((from.equalsIgnoreCase("sender") && category.equalsIgnoreCase("outgoing"))
				 || (from.equalsIgnoreCase("receiver") && category.equalsIgnoreCase("incoming"))
						 || (from.equalsIgnoreCase("sender") && category.equalsIgnoreCase("internal"))
								 || (from.equalsIgnoreCase("receiver") && category.equalsIgnoreCase("internal")))
		 {
			 isInternal = true;
		 }
		 return isInternal;
	 }
		
	 public static String getCategory(String fromInternal, String toInternal)
		{
			String category = "Internal";
			if(fromInternal.equalsIgnoreCase("true") && toInternal.equalsIgnoreCase("false"))
			{
				category = "Outgoing";
			}else
				if(fromInternal.equalsIgnoreCase("false") && toInternal.equalsIgnoreCase("true"))
				{
					category = "Incoming";
				}
			return category;
		}
	 
	 //daf
    public static JSONObject saveInfo(String data) throws Exception {
		JSONObject jsonRet = null;
		JSONObject jsonOb = null;
		DBUtil dbUtil = null;
		String UpdateQuery = "";
		int NumberOfRecordsUpdated = 0 ;
		String token = "";
		String firstName 		= "";
		String lastName 		= "";
		String firstNameAr 		= "";
		String lastNameAr	 	= "";
		String phoneNbr 		= "";
		String faxNbr 			= "";
		String mobileNbr 		= "";
		String eMail 			= "";
		String oneInbox			= "";
		String language 		= "";
		String notificationEmail= "";
		String notificationSms 	= "";
		String calendarHijri 	= "";
		String defaultDepartment= "";
		String user = "";
		
		try
		{
			jsonRet = new JSONObject(data);
			jsonOb = new JSONObject();
			dbUtil = new DBUtil();
			
			token 			= jsonRet.get("token").toString();
			firstName 		= jsonRet.get("firstName").toString();
			lastName 		= jsonRet.get("lastName").toString();
			firstNameAr 		= jsonRet.get("firstNameAr").toString();
			lastNameAr	 	= jsonRet.get("lastNameAr").toString();
			phoneNbr 		= jsonRet.get("phoneNbr").toString();
			faxNbr 			= jsonRet.get("faxNbr").toString();
			mobileNbr 		= jsonRet.get("mobileNbr").toString();
			eMail 			= jsonRet.get("eMail").toString();
			oneInbox		= jsonRet.get("oneInbox").toString();
			language 		= jsonRet.get("language").toString();
			notificationEmail= jsonRet.get("notificationEmail").toString();
			notificationSms 	= jsonRet.get("notificationSms").toString();
			calendarHijri 	= jsonRet.get("calendarHijri").toString();
			defaultDepartment = jsonRet.get("defaultDepartment").toString();
			
			user = CurrentCTSPreferences.getCtsUser();
			//FIX ITTTTTTTTTTTTTTTTTTTT  ajd(82364)ajd(82364)
			if(CurrentESSession.getAttribute("cts_db_type").toString().equalsIgnoreCase("sqlserver"))
			{
				// N character is used here before arabic words in order to let sql server accept it and not convert it to ????
				UpdateQuery = "UPDATE " + UserAPI.UserFields.S_CST_TABLENAME + " SET " 
						+ UserAPI.UserFields.S_CST_USER_FIRSTNAME + " = '" + firstName + "' , "
						+ UserAPI.UserFields.S_CST_USER_LASTNAME + " = '" + lastName + "' , "
						+ UserAPI.UserFields.S_CST_USER_FIRSTNAME_AR + " = N'" + firstNameAr + "' , "
						+ UserAPI.UserFields.S_CST_USER_LASTNAME_AR + " = N'" + lastNameAr + "' , "
						+ UserAPI.UserFields.S_CST_USER_PHONENBR + " = '" + phoneNbr + "' , "
						+ UserAPI.UserFields.S_CST_USER_FAXNBR + " = '" + faxNbr + "' , "
						+ UserAPI.UserFields.S_CST_USER_MOBILE + " = '" + mobileNbr + "' , "
						+ UserAPI.UserFields.S_CST_USER_EMAIL + " = '" + eMail + "' , "
						+ UserAPI.UserFields.S_CST_USER_LANGUAGE + " = '" + language + "' , "
						+ UserAPI.UserFields.S_CST_USER_SHOWHIJRI + " = '" + calendarHijri + "' , "
						+ " SRV_EMAIL = '" + notificationEmail + "' , "
						+ " ONE_INBOX = '" + oneInbox + "' , "
						+ " SRV_SMS = '" + notificationSms + "'"
						+ " WHERE " + UserAPI.UserFields.S_CST_DKEY + " = '" + token + "'";
			}
			else
			{
				UpdateQuery = "UPDATE " + UserAPI.UserFields.S_CST_TABLENAME + " SET " 
						+ UserAPI.UserFields.S_CST_USER_FIRSTNAME + " = '" + firstName + "' , "
						+ UserAPI.UserFields.S_CST_USER_LASTNAME + " = '" + lastName + "' , "
						+ UserAPI.UserFields.S_CST_USER_FIRSTNAME_AR + " = '" + firstNameAr + "' , "
						+ UserAPI.UserFields.S_CST_USER_LASTNAME_AR + " = '" + lastNameAr + "' , "
						+ UserAPI.UserFields.S_CST_USER_PHONENBR + " = '" + phoneNbr + "' , "
						+ UserAPI.UserFields.S_CST_USER_FAXNBR + " = '" + faxNbr + "' , "
						+ UserAPI.UserFields.S_CST_USER_MOBILE + " = '" + mobileNbr + "' , "
						+ UserAPI.UserFields.S_CST_USER_EMAIL + " = '" + eMail + "' , "
						+ UserAPI.UserFields.S_CST_USER_LANGUAGE + " = '" + language + "' , "
						+ UserAPI.UserFields.S_CST_USER_SHOWHIJRI + " = '" + calendarHijri + "' , "
						+ " SRV_EMAIL = '" + notificationEmail + "' , "
						+ " ONE_INBOX = '" + oneInbox + "' , "
						+ " SRV_SMS = '" + notificationSms + "'"
						+ " WHERE " + UserAPI.UserFields.S_CST_DKEY + " = '" + token + "'";
			}
			
			//CurrentESSession.setAttribute("inboxType",inboxType);
			NumberOfRecordsUpdated = dbUtil.executeUpdate(UpdateQuery);
			
			new Preference().saveDefaultDepartment(user, defaultDepartment); 
			
			jsonOb.put("Records Updated", NumberOfRecordsUpdated);
			
		}
		catch (Exception e)
		{
			e.printStackTrace();
			jsonOb.put("Records Updated ", NumberOfRecordsUpdated);
		}
		finally
		{
			dbUtil.close();
		}
		
		return jsonOb;
	}
    public static JSONObject saveUserNameArAdminConsole(String data) throws Exception {
    	JSONObject jsonRet = null;
    	JSONObject jsonOb = null;
    	DBUtil dbUtil = null;
    	String UpdateQuery = "";
    	String userCode = "";
    	String firstNameAr 		= "";
    	String lastNameAr	 	= "";
    	try
    	{
    		jsonRet = new JSONObject(data);
    		jsonOb = new JSONObject();
    		dbUtil = new DBUtil();
    		
    		userCode 			= jsonRet.get("UserCode").toString();
    		firstNameAr 		= jsonRet.get("firstNameAr").toString();
    		lastNameAr	 	= jsonRet.get("lastNameAr").toString();
    		//FIX ITTTTTTTTTTTTTTTTTTTT  ajd(82364)ajd(82364)
    		if(CurrentESSession.getAttribute("cts_db_type").toString().equalsIgnoreCase("sqlserver"))
			{
    			// N character is used here before arabic words in order to let sql server accept it and not convert it to ????
    			UpdateQuery = "UPDATE " + UserAPI.UserFields.S_CST_TABLENAME + " SET " 
        			/*	+ UserAPI.UserFields.S_CST_USER_FIRSTNAME_AR + " = N'" + firstNameAr + "' , "
        				+ UserAPI.UserFields.S_CST_USER_LASTNAME_AR + " = N'" + lastNameAr + "'"*/
        				+ " WHERE " + UserAPI.UserFields.S_CST_USERCODE + " = '" + userCode+ "'";
			}
    		else
    		{
    			UpdateQuery = "UPDATE " + UserAPI.UserFields.S_CST_TABLENAME + " SET " /*
        				+ UserAPI.UserFields.S_CST_USER_FIRSTNAME_AR + " = '" + firstNameAr + "' , "
        				+ UserAPI.UserFields.S_CST_USER_LASTNAME_AR + " = '" + lastNameAr + "'"*/
        				+ " WHERE " + UserAPI.UserFields.S_CST_USERCODE + " = '" + userCode+ "'";
    		}
    		
    		//CurrentESSession.setAttribute("inboxType",inboxType);
    		dbUtil.executeUpdate(UpdateQuery);
    		
    	}
    	catch (Exception e)
    	{
    		e.printStackTrace();
    	}
    	finally
    	{
    		dbUtil.close();
    	}
    	
    	return jsonOb;
    }
    public static JSONObject saveRoleNameArAdminConsole(String data) throws Exception {
    	JSONObject jsonRet = null;
    	JSONObject jsonOb = null;
    	DBUtil dbUtil = null;
    	String UpdateQuery = "";
    	String roleName 		= "";
    	String roleDesc	 	= "";
    	try
    	{
    		jsonRet = new JSONObject(data);
    		jsonOb = new JSONObject();
    		dbUtil = new DBUtil();
    		   roleName=jsonRet.get("RoleName").toString();
    		   roleDesc=jsonRet.get("RoleDesc").toString();
    		if(roleDesc.equalsIgnoreCase(""))
    			roleDesc=roleName;
    		UpdateQuery = "UPDATE " + RoleAPI.RoleFields.S_CST_TABLENAME + " SET " 
    				+ " DESCRIPTION_AR = '" + roleDesc + "' "
    				+ " WHERE " + RoleAPI.RoleFields.S_CST_ROLENAME + " = '" + roleName+ "'";
    		//CurrentESSession.setAttribute("inboxType",inboxType);
    		dbUtil.executeUpdate(UpdateQuery);
    		
    	}
    	catch (Exception e)
    	{
    		e.printStackTrace();
    	}
    	finally
    	{
    		dbUtil.close();
    	}
    	
    	return jsonOb;
    }
    
    public static boolean checkServiceEmail(String userId) {
    	boolean result = false ;
    	DBUtil dbUtil = null;
    	ResultSet rs = null;
    	String Query = "";
    	
    	try{
    		dbUtil = new DBUtil();
    		Query = " SELECT * FROM CSUSER WHERE DKEY ='" + userId + "'";
    		rs = dbUtil.execQuery(Query);
    		while(rs.next()){
    			if(rs.getString("SRV_EMAIL").equalsIgnoreCase("true"))
    				result=true;
    		}
    	}
    	catch(Exception e){
    		e.printStackTrace();
    	}
    	finally{
    		dbUtil.close();
    		DBUtil.closeRS(rs);
    	}
    	return result;
    }
    
    //daf
    public static JSONObject saveDepartment(String data) throws Exception {
		JSONObject jsonRet = null;
		JSONObject jsonOb = null;
		String token = "";
		String defaultDepartment= "";
		String user = "";
		
		try
		{
			jsonRet = new JSONObject(data);
			jsonOb = new JSONObject();
			
			token 			= jsonRet.get("token").toString();
			defaultDepartment = jsonRet.get("defaultDepartment").toString();
			
			user = CurrentCTSPreferences.getCtsUser();
			
			new Preference().saveDefaultDepartment(user, defaultDepartment); 
			
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		return jsonOb;
	}
	 
    //daf
    public static String checkLoginCredentials(String username, String password) throws Exception{
    	String result="false";
    	String result2="false";
    	DBUtil dbUtil = null;
    	String query = "";
    	ResultSet rs = null;
    	ResultSet rs2 = null;
    	
    	try{
    		dbUtil = new DBUtil();
    		query = "SELECT * FROM " + UserAPI.UserFields.S_CST_TABLENAME + " WHERE " + UserAPI.UserFields.S_CST_USERCODE + " = '" + username;
    		rs = dbUtil.execQuery(query);
    		while(rs.next()){
    			result = "true";
    		}
    		
    		if(result.equalsIgnoreCase("true")){
    			query = "SELECT * FROM " + UserAPI.UserFields.S_CST_TABLENAME + " WHERE " + UserAPI.UserFields.S_CST_USERCODE + " = '" + username + " AND " + UserAPI.UserFields.S_CST_USERPWD + " = '" + new BaseAction().encrypt(password) + "'"; 
    			rs2 = dbUtil.execQuery(query);
    			while(rs2.next()){
    				result2 = "true";
    			}
    		}
    	}
    	catch(Exception e){
    		e.printStackTrace();
    	}
    	finally{
    		dbUtil.close();
    		DBUtil.closeRS(rs);
    		DBUtil.closeRS(rs2);
    	}
    	
    	return result2;
    }
	 
    public static Audit auditTrail(Folder folder, Transfer transfer, String action)
    {
    	Audit audit = null;
    	try
    	{
    		if(folder == null)
    		{
    			audit = new Audit(transfer, action);
    		}else
    		{
    			audit = new Audit(folder, action);
    		}
			audit.insert();
    	}
    	catch( Exception e)
    	{
    		e.printStackTrace();
    	}
    	return audit;
	} 
    
    public static Audit auditTrail(Audit audit)
    {
			try
			{
				audit.insert();
			} catch (Exception e) 
			{
				e.printStackTrace();
			}
    	return audit;
	} 
    
}
