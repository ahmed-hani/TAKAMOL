
package es.ipadCts.login;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.GET;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

import es.cls.constants.CtsStaticData;
import es.cls.constants.LookupBean;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.MenuAPI;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.Preference;
import es.cls.ctsc.objects.TransferPriority;
import es.cls.ctsc.objects.TransferPurpose;
import es.cls.ctsc.objects.model.CTSValues;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.services.CTSCService;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.login.loginResultBO.LoginResultBO;
import es.ipadCts.transfer.TransferVO;
public class LoginResult extends BaseAction
{
	//changed by mahmoud abdelsattar for new IPAD
	@SuppressWarnings("unused")
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Object loginResult(String sUserCode, Boolean includeIcons, String language, String sPassWord, HttpServletRequest request, HttpServletResponse response) throws Exception
	{
		LoginVO 	  	  loginVO   	 	= new LoginVO();
		LoginResultBO 	  loginResultBO  	= new LoginResultBO();
		ArrayList		  listCustom     	= new ArrayList();
		CorrespondenceVO  correspVO 	    = new CorrespondenceVO();
		TransferVO 	      transferVO	    = new TransferVO();
		String 			  logoIconEncode 	= null;
		String 			  lastName 			= null;
		String 			  firstName			= null;
		DBUtil			  dbUtil			= null;
		ResultSet 		  rs 				= null;
		String 			  sql 				= null;
		String        	  currentDep		= null;
		String		  	  role				= null;
		String 				logoOffEncode = null;
		String 				logoOnEncode = null;
		String departmentId="";
		try
		{
//			if(includeIcons)
//			{
//				BufferedImage logoIcon  = ImageIO.read(new File(request.getSession().getServletContext().getRealPath("apps/ctsext/images/ipad/logo.png")));
//				logoIconEncode   	    = loginResultBO.encodeToString(logoIcon, "png");
//				BufferedImage logoOffline  = ImageIO.read(new File(request.getSession().getServletContext().getRealPath("apps/ctsext/images/ipad/offline_mode_toolbar_icon.png")));
//				logoOffEncode = loginResultBO.encodeToString(logoOffline, "png");
//				BufferedImage logoOnline  = ImageIO.read(new File(request.getSession().getServletContext().getRealPath("apps/ctsext/images/ipad/online_mode_toolbar_icon.png")));
//				logoOnEncode   	    = loginResultBO.encodeToString(logoOnline, "png");
//				
//				
//				loginResultBO.fillCustomAction(listCustom,language,request);
//			}
//			sUserCode 				= decrypt(sUserCode);
			CurrentCTSPreferences.process();
			UserAPI uapi     		= new UserAPI(sUserCode);
			
			CtsStaticData.getInstance();
			
			
//			CurrentCTSPreferences.getUserDefaultDepartmentPrivacy(sUserCode, "");
			List<HashMap<String, String>> departmentsList = new ArrayList<HashMap<String, String>>();
			HashMap<String, String> departmentHashTable = null;
			String agencyCode = "";
			long longUserId  		= uapi.getUser().getUserID();
			int  userId 			= (int) longUserId;
			long roleId = new RoleAPI(getCurrentDepartment(sUserCode)).getRole().getRoleID();
			dbUtil = new DBUtil();
			String firstNamelang ="firstName_en";
			String lastNamelang = "lastname_en";
			String description = "DESCRIPTION_EN";
			if(language.toUpperCase().equals("AR"))
			{
				firstNamelang ="firstName_ar";
				lastNamelang = "lastname_ar";
				description = "DESCRIPTION_AR";
			}
		
			sql = "select firstName_ar as firstName_ar,role,lastname_ar as lastname_ar,firstname as firstName_en,lastname as lastname_en from csuser where usercode = '"+sUserCode+"'";
			rs = dbUtil.execQuery(sql);
			
			while(rs.next())
			{
				lastName = rs.getString(lastNamelang);
				firstName = rs.getString(firstNamelang);
				role	 = rs.getString("role");
			}
			
			sql = " select dkey,DESCRIPTION_AR,DESCRIPTION as DESCRIPTION_EN , agency_code from csrole where name = '"+getCurrentDepartment(sUserCode)+"'";
			rs = dbUtil.execQuery(sql);
			while(rs.next())
			{
				agencyCode = rs.getString("agency_code");
				if(language.toUpperCase().equals("AR"))
				currentDep = rs.getString(description);
				else
				currentDep = getCurrentDepartment(sUserCode);
				
				departmentId = rs.getString("dkey");

			}
			sql = " select cr.DESCRIPTION_AR as DESCRIPTION_AR ,cr.DESCRIPTION as DESCRIPTION_EN, cr.dkey as dkey from CSUSERROLES cu , csrole cr , csuser cs where cr.dkey>600 and cr.DKEY = cu.ROLEKEY and cs.dkey = cu.USERKEY and cr.DESCRIPTION_AR is not null and cs.usercode like '"+sUserCode+"'";
			rs = dbUtil.execQuery(sql);
			while(rs.next())
			{
				
				departmentHashTable = new HashMap<String, String>();
				departmentHashTable.put("id", rs.getString("dkey"));
				departmentHashTable.put("value", rs.getString(description));
				departmentsList.add(departmentHashTable);
			}
			//UserGctId=14382
			//VisualTrackingURL=http://javavm:8088/CTSWEB/Templates/TransferVisualTracking.aspx
			String printWithWatermark = SqlTool.selectOneString("dPortal", "select IS_PRINT_PERMISSION from csuserroles where userkey = " + userId + " and rolekey = " + roleId);
			if(printWithWatermark==null || printWithWatermark.equals("0") || printWithWatermark.isEmpty())
				printWithWatermark="false";
			loginVO.setCanPrint(Boolean.valueOf(printWithWatermark));
			loginVO.setFirstName(firstName);
			loginVO.setLastName(lastName);
			loginVO.setStatus(1);
			loginVO.setErrorMessage(null);
			loginVO.setCustomActions(listCustom);
//			loginVO.setLogo(logoIconEncode);
//			--loginVO.setServiceType("");
//			loginVO.setLogoOffline(logoOffEncode);
//			loginVO.setLogoOnline(logoOnEncode);
			loginVO.setToken(sUserCode);
//			loginVO.setUserDetails(null);
			loginVO.setUserId(userId);
			if(sUserCode.equalsIgnoreCase("m.alhogail")) {
				currentDep="";
			}
			
			loginVO.setDepartmentName(currentDep);
			
			//Miled
			loginVO.setVoiceNoteMaximumDuration("2");
			loginVO.setVisualTrackingURL("");
			loginVO.setUserGctId(String.valueOf(userId));
			loginVO.setStructureId("");
			loginVO.setInboxesType("CategoryId");
			loginVO.setInboxesOrder("9,1,5,7,10,11");
			
			

			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String ip = ctscService.getParam("HostName").getValue();
			String UserToken=ctscService.getParam("UserToken").getValue();
			loginVO.setBAMUrl(ip+"CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=SubCounts&paramNames=ageny_code&paramValues="+departmentId+"&user_token="+UserToken);
			loginVO.setPdfUrl("");
			loginVO.setTrackingReport("");
			
			//String ipp= "https://aamali-stg.moe.gov.sa/MOE/";
		//	loginVO.setPdfUrl(ipp+"ShowPageDF?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes");
		//	loginVO.setTrackingReport(ipp+"CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&showDeptDesc=true&code=visualtracking_report&paramNames=currentHijriDate,folderIds&paramValues=1444-01-23~~");
			
			loginVO.setDepartmentsList(departmentsList);
			
//			loginVO.setPincode(sPassWord);
			loginVO.setServiceType("JavaService");
			//TreeStructure
			@SuppressWarnings("rawtypes")
			List<HashMap> listTreeStructure  = loginResultBO.treeStructure(sUserCode, includeIcons,language,request);
			correspVO.setInboxItems(listTreeStructure);
			loginVO.setInbox(correspVO);
			
			loginResultBO.getSignature(loginVO,sUserCode);
			
			     //added by ribal
				List<HashMap<String, String>> lisTransPriorities = new ArrayList<HashMap<String, String>>();				
				List<TransferPriority> transPrioritiesList = TransferPriority.getAllPriorities();
				HashMap<String, String> prioritiesHashTable = null;
				for (TransferPriority transPrioritiesLst : transPrioritiesList) {
					prioritiesHashTable = new HashMap<String, String>();
					prioritiesHashTable.put("Id", transPrioritiesLst.getID());
					prioritiesHashTable.put("Value_ar", transPrioritiesLst.getStringAttribute(TransferPriority.Table.PRIORITY_NAME_AR, transPrioritiesLst.getStringAttribute(TransferPriority.Table.PRIORITY_NAME_AR, "")));
					prioritiesHashTable.put("Value", transPrioritiesLst.getStringAttribute(TransferPriority.Table.PRIORITY_NAME_EN, transPrioritiesLst.getStringAttribute(TransferPurpose.Table.PURPOSE_NAME, "")));
					lisTransPriorities.add(prioritiesHashTable);
		        }
			
			//added by ribal
			transferVO.setPriorities(lisTransPriorities);
//			System.out.println(CTSTransferEntity.getAllOrganizationsAndContactsBySendingRules());
			
			//Sections
			List listSections       = loginResultBO.sections(language);
			transferVO.setSections(listSections);
			
			//Departements
			List<HashMap<String, Object>>   listDep       = new ArrayList();
			
			//Contacts
			List<HashMap<String, Object>> listUsers 	= new ArrayList();
			
			loginResultBO.fillOrganizationsAndContacts(listDep,listUsers,language,currentDep,sUserCode,userId);
			//Departements
//			List<HashMap<String, Object>>   listDep       = loginResultBO.recipients(sUserCode);
			
			//Contacts
//			List<HashMap<String, Object>> listUsers 	= loginResultBO.contactsRecipients(sUserCode);

			
			List<HashMap<String, Object>> lisTransferRecepient = new ArrayList<HashMap<String, Object>>();
			HashMap<String, Object> recepiantHashTable = new HashMap<String, Object>();
			recepiantHashTable.put("Id", "1");
			recepiantHashTable.put("Value_ar", "Organizations");
			recepiantHashTable.put("Value", "Organizations");
			recepiantHashTable.put("Destination", listDep);
			lisTransferRecepient.add(recepiantHashTable);
			
			HashMap<String, Object> recepiantContactsHashTable = new HashMap<String, Object>();
			recepiantContactsHashTable.put("Id", "0");
			recepiantContactsHashTable.put("Value_ar", "Contacts");
			recepiantContactsHashTable.put("Value", "Contacts");
			recepiantContactsHashTable.put("Destination", listUsers);
			lisTransferRecepient.add(recepiantContactsHashTable);
			
            transferVO.setRecipients(lisTransferRecepient);
            
            List<HashMap<String, Object>> lisTransferGroups = loginResultBO.getTransferGroups();
        	List<HashMap<String, Object>> lisTransferGroupRoles = loginResultBO.getTransferGroupRoles();
        	 
        	transferVO.setGroups(lisTransferGroups);
        	  transferVO.setGroupRoles(lisTransferGroupRoles);
            
            
            loginVO.setSearchRecipients(listDep);
			loginVO.setTransferData(transferVO);
			
			List<HashMap<String, String>> lisTransferPurpose = new ArrayList<HashMap<String, String>>();
			List<HashMap<String, Object>>   favoriteDeps       = new ArrayList();
			DBUtil dbUtilCTS = null;
			ResultSet rsCTS = null;
			try
			{
				dbUtilCTS = new DBUtil("CTS");
				String favSql = "select GCTID,fullname, fullnamear from CTS_USER_ROLE_FAVORITE_VIEW where user_code = '" + sUserCode + "'";
				rsCTS = dbUtilCTS.execQuery(favSql);
				
				String depId = "";
				String depName = "";
				String depNameAr = "";
				
				while(rsCTS.next())
				{
					depId = rsCTS.getString("GCTID");
					depName = rsCTS.getString("fullname");
					depNameAr = rsCTS.getString("fullnamear");
					
					HashMap<String, Object> recipients    = new HashMap<String, Object>();
		            recipients.put("Id",  depId);
		            recipients.put("Value",depName);
		            recipients.put("Value_ar",depNameAr);
		            favoriteDeps.add(recipients);
				}
				
				
				HashMap<String, String> purposeHashTable = null;
				Map<String, List<LookupBean>> ctsLookupMap = CtsStaticData.getInstance().getCtsLookupMap();
				if (ctsLookupMap != null && ctsLookupMap.get("TRANSFER_PURPOSE") != null) 
				{
					List<LookupBean> cachedLst = ctsLookupMap.get("TRANSFER_PURPOSE");
					for (LookupBean lookupBean : cachedLst) {
							purposeHashTable = new HashMap<String, String>();
				            purposeHashTable.put("Id", String.valueOf(lookupBean.getId()));
				            purposeHashTable.put("Value_ar", lookupBean.getDescriptionAr());
				            purposeHashTable.put("Value",lookupBean.getDescriptionEn());
				            purposeHashTable.put("isDefault", ("2").equals(String.valueOf(lookupBean.getId())) ? "true" : "false");
				            String id = String.valueOf(lookupBean.getId());
				            if("mbayssari".equalsIgnoreCase(CurrentESSession.getUserCode()) || "hsheikh".equalsIgnoreCase(CurrentESSession.getUserCode()))
				            {
				            	if("58".equals(id)||"57".equals(id) || "56".equals(id) || "55".equals(id) ||"54".equals(id)
				            			|| "53".equals(id) || "52".equals(id) || "51".equals(id) || "50".equals(id)
				            			|| "40".equals(id) || "48".equals(id) || "37".equals(id))
				            	{
				            		lisTransferPurpose.add(purposeHashTable);
				            	}
				            }
				            else
				            {
				            	 lisTransferPurpose.add(purposeHashTable);
				            }
				           
					}
				}
				else
				{
					sql = "select dkey, purpose_name_ar, purpose_name_en from cts_transfer_purpose WHERE IS_DELETED IS NULL OR IS_DELETED = 'false'";
					 if("mbayssari".equalsIgnoreCase(CurrentESSession.getUserCode()) || "hsheikh".equalsIgnoreCase(CurrentESSession.getUserCode()))
					 {
						 sql = "select dkey, purpose_name_ar, purpose_name_en from cts_transfer_purpose WHERE (IS_DELETED IS NULL OR IS_DELETED = 'false') and dkey in (58,57,56,55,54,53,52,51,50,40,48,37)";
					 }
					rsCTS = dbUtilCTS.execQuery(sql);
					while(rsCTS.next())
					{
						    purposeHashTable = new HashMap<String, String>();
				            purposeHashTable.put("Id", rsCTS.getString("dkey"));
				            purposeHashTable.put("Value_ar", rsCTS.getString("purpose_name_ar"));
				            purposeHashTable.put("Value",rsCTS.getString("purpose_name_en"));
				            purposeHashTable.put("isDefault", rsCTS.getString("dkey").equals("2") ? "true" : "false");
				            lisTransferPurpose.add(purposeHashTable);
					}
				}
				transferVO.setPurposes(lisTransferPurpose);
				dbUtilCTS.execInsert("insert into ipad_logs (USERKEY, log_date, comments, action) values ('"+userId+"', SYSDATETIME(), '', 'LOGIN')");
			}
			finally
			{
				DBUtil.closeRS(rsCTS);
				DBUtil.close(dbUtilCTS);
			}
			
			transferVO.setCustomizedTransferDepartment(favoriteDeps);
			
			
			
			// Build advanced search
			List advSearchControls  = new ArrayList();
			Map controlHash   = new HashMap();
			controlHash.put("Id", "Purpose");
			controlHash.put("label", "Purpose");
			controlHash.put("type", 1);
			advSearchControls.add(controlHash);
			
			
			controlHash = new HashMap();
			controlHash.put("Id", "SentByContactGctId");
			controlHash.put("label", "Transfer From");
			controlHash.put("type", 1);
			advSearchControls.add(controlHash);
			
			
			controlHash = new HashMap();
			controlHash.put("Id", "ReceivedByContactGctId");
			controlHash.put("label", "Transfer To");
			controlHash.put("type", 1);
			advSearchControls.add(controlHash);
			
			
			/*controlHash = new HashMap();
			controlHash.put("Id", "RegisterDateFrom");
			controlHash.put("label", "From Transfer Date");
			controlHash.put("type", 2);
			advSearchControls.add(controlHash);
			
			
			controlHash = new HashMap();
			controlHash.put("Id", "RegisterDateTo");
			controlHash.put("label", "To Transfer Date");
			controlHash.put("type", 2);
			advSearchControls.add(controlHash);*/
			
			
			controlHash = new HashMap();
			controlHash.put("Id", "Subject_C");
			controlHash.put("label", "Subject");
			controlHash.put("type", 0);
			advSearchControls.add(controlHash);
			
			loginVO.setAdvancedSearchString(gson.toJson(advSearchControls));

			AdvancedSearchInboxType advancedSearchPurpose = new AdvancedSearchInboxType();
			//advancedSearchInboxType.setInboxItems(listTreeStructure); remove by ribal and added lisTransferPurpose
			advancedSearchPurpose.setPurposes(lisTransferPurpose);
			loginVO.setAdvancedSearchInboxType(advancedSearchPurpose);
			
			loginVO.setAllDynamicImages(loadIcons());
//			loginVO.setSections(listSections);
			
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		if(rs!=null)
		rs.close();
		if(dbUtil!=null)
		dbUtil.close();		
		
		return loginVO;

	}
	
	//changed by mahmoud abdelsattar for new IPAD
	@SuppressWarnings("unused")
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	//new modify
	public LoginVO switchDepartment(String sUserCode, Boolean includeIcons, String language, String departmentId, HttpServletRequest request, HttpServletResponse response) throws Exception
	{
		LoginVO 	  	  loginVO   	 	= new LoginVO();
		LoginResultBO 	  loginResultBO  	= new LoginResultBO();
		ArrayList		  listCustom     	= new ArrayList();
		CorrespondenceVO  correspVO 	    = new CorrespondenceVO();
		TransferVO 	      transferVO	    = new TransferVO();
		String 			  logoIconEncode 	= null;
		String 			  lastName 			= null;
		String 			  firstName			= null;
		DBUtil			  dbUtil			= null;
		ResultSet 		  rs 				= null;
		String 			  sql 				= null;
		String        	  currentDep		= null;
		String        	  name		        = null;
		String		  	  role				= null;
		String 				logoOffEncode = null;
		String 				logoOnEncode = null;
		PreparedStatement prests = null;
		
		try
		{
//			if(includeIcons)
//			{
//				BufferedImage logoIcon  = ImageIO.read(new File(request.getSession().getServletContext().getRealPath("apps/ctsext/images/ipad/logo.png")));
//				logoIconEncode   	    = loginResultBO.encodeToString(logoIcon, "png");
//				BufferedImage logoOffline  = ImageIO.read(new File(request.getSession().getServletContext().getRealPath("apps/ctsext/images/ipad/offline_mode_toolbar_icon.png")));
//				logoOffEncode = loginResultBO.encodeToString(logoOffline, "png");
//				BufferedImage logoOnline  = ImageIO.read(new File(request.getSession().getServletContext().getRealPath("apps/ctsext/images/ipad/online_mode_toolbar_icon.png")));
//				logoOnEncode   	    = loginResultBO.encodeToString(logoOnline, "png");
//				
//				
//				loginResultBO.fillCustomAction(listCustom,language,request);
//			}
			
			UserAPI uapi     		= new UserAPI(sUserCode);
			List<HashMap<String, String>> departmentsList = new ArrayList<HashMap<String, String>>();
			HashMap<String, String> departmentHashTable = null;
			String agencyCode = "";

			dbUtil = new DBUtil();
			String firstNamelang ="firstName_en";
			String lastNamelang = "lastname_en";
			String description = "DESCRIPTION_EN";
			if(language.toUpperCase().equals("AR"))
			{
				firstNamelang ="firstName_ar";
				lastNamelang = "lastname_ar";
				description = "DESCRIPTION_AR";
			}
		
			sql = "select firstName_ar as firstName_ar,role,lastname_ar as lastname_ar,firstname as firstName_en,lastname as lastname_en from csuser where usercode = '"+sUserCode+"'";
			rs = dbUtil.execQuery(sql);
			
			while(rs.next())
			{
				lastName = rs.getString(lastNamelang);
				firstName = rs.getString(firstNamelang);
				role	 = rs.getString("role");
			}
			
			sql = " select DESCRIPTION_AR,DESCRIPTION as DESCRIPTION_EN , agency_code,name from csrole r  where r.dkey>600 and r.dkey = '"+departmentId+"'";
			rs = dbUtil.execQuery(sql);
			while(rs.next())
			{
				if(language.toUpperCase().equals("AR"))
					currentDep = rs.getString(description);
				else
					currentDep = getCurrentDepartment(sUserCode);
				agencyCode = rs.getString("agency_code");
				name=rs.getString("name");
			}
			sql = " select cr.DESCRIPTION_AR as DESCRIPTION_AR ,cr.DESCRIPTION as DESCRIPTION_EN, cr.dkey as dkey from CSUSERROLES cu , csrole cr , csuser cs where cr.dkey>600 and cr.DKEY = cu.ROLEKEY and cs.dkey = cu.USERKEY and cs.usercode like '"+sUserCode+"'";
			System.err.println("getdepartments ipad sql3: " + sql);
			
			rs = dbUtil.execQuery(sql);
			while(rs.next())
			{
				
				departmentHashTable = new HashMap<String, String>();
				departmentHashTable.put("id", rs.getString("dkey"));
				departmentHashTable.put("value", rs.getString(description));
				departmentsList.add(departmentHashTable);
			}
			CTSObjectsFactory<Preference> fct = new CTSObjectsFactory<>(Preference.class, Preference.Table.TableName);
			String sql2 = "select * from " + Preference.Table.TableName +" where "+Preference.Table.USER_NAME+" like '"+sUserCode+"'";
			System.err.println("getdepartments ipad sql2: " + sql2);
//			System.err.println("getdepartments ipad sql2: " + sql2);
			Preference preference = fct.list(sql2).get(0);
			System.err.println("getdepartments ipad sql2_1: " + sql2);
			preference.setAttribute(Preference.Table.DEFAULT_DEPARTMENT, name); 
			preference.save();
			System.err.println("departmentId: " + departmentId);
			System.err.println("P_CTSDEPARTMENT: " + name);

			System.err.println("CurrentESSession: " + CurrentESSession.getId());
			CurrentESSession.setAttribute("P_CTSDEPARTMENT",name);
			//UserGctId=14382
			//VisualTrackingURL=http://javavm:8088/CTSWEB/Templates/TransferVisualTracking.aspx
			long longUserId  		= uapi.getUser().getUserID();
			int  userId 			= (int) longUserId;
			long roleId = new RoleAPI(getCurrentDepartment(sUserCode)).getRole().getRoleID();
			loginVO.setFirstName(firstName);
			loginVO.setLastName(lastName);
			loginVO.setStatus(1);
			loginVO.setErrorMessage(null);
			loginVO.setCustomActions(listCustom);
//			loginVO.setLogo(logoIconEncode);
//			--loginVO.setServiceType("");
//			loginVO.setLogoOffline(logoOffEncode);
//			loginVO.setLogoOnline(logoOnEncode);
			loginVO.setToken(sUserCode);
//			loginVO.setUserDetails(null);
			loginVO.setUserId(userId);
			if(sUserCode.equalsIgnoreCase("m.alhogail")) {
				currentDep="";
			}
			loginVO.setDepartmentName(currentDep);
			
			//Miled
			loginVO.setVoiceNoteMaximumDuration("2");
			loginVO.setVisualTrackingURL("");
			loginVO.setUserGctId(String.valueOf(userId));
			loginVO.setStructureId("");
			loginVO.setInboxesType("CategoryId");
			loginVO.setInboxesOrder("1,5,7,9,10,11");
			//loginVO.setBAMUrl("https://cts.momra.gov.sa/CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=SubCounts&paramNames=ageny_code&paramValues="+agencyCode+"&user_token=435c72b586aec2078d719dfea5a9c5a374ac25c5c9cc696aa9acdb4447b3472fdd56fc7b2d5b694336d45b4404e0d858");
			//loginVO.setBAMUrl("http://localhost:9999/MOE/CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&showDeptDesc=true&code=visualtracking_report&paramNames=currentHijriDate,folderIds&paramValues=1444-01-20~~100006097");
			
			
			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String ip = ctscService.getParam("HostName").getValue();
			String UserToken=ctscService.getParam("UserToken").getValue();
			loginVO.setBAMUrl(ip+"CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&code=SubCounts&paramNames=ageny_code&paramValues="+departmentId+"&user_token="+UserToken);
			loginVO.setPdfUrl("");
			loginVO.setTrackingReport("");
			//String ipp= "https://aamali-stg.moe.gov.sa/MOE/";
			//loginVO.setPdfUrl(ipp+"ShowPageDF?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes");
			//loginVO.setTrackingReport(ipp+"CTSC?C=showreport&UseFM=yes&output=PDF&SignatureInfo=false&UserInfo=false&ImagePath=false&showDeptDesc=true&code=visualtracking_report&paramNames=currentHijriDate,folderIds&paramValues=1444-01-23~~16835110");
			loginVO.setDepartmentsList(departmentsList);
			String printWithWatermark = SqlTool.selectOneString("dPortal", "select IS_PRINT_PERMISSION from csuserroles where userkey = " + userId + " and rolekey = " + roleId);
			if(printWithWatermark==null || printWithWatermark.equals("0") || printWithWatermark.isEmpty())
				printWithWatermark="false";
			loginVO.setCanPrint(Boolean.valueOf(printWithWatermark));
//			loginVO.setPincode(sPassWord);
			loginVO.setServiceType("JavaService");
			//TreeStructure
			@SuppressWarnings("rawtypes")
			List<HashMap> listTreeStructure  = loginResultBO.treeStructure(sUserCode, includeIcons,language,request);
			correspVO.setInboxItems(listTreeStructure);
			loginVO.setInbox(correspVO);
			
			loginResultBO.getSignature(loginVO,sUserCode);
			
			     //added by ribal
				List<HashMap<String, String>> lisTransPriorities = new ArrayList<HashMap<String, String>>();				
				List<TransferPriority> transPrioritiesList = TransferPriority.getAllPriorities();
				HashMap<String, String> prioritiesHashTable = null;
				for (TransferPriority transPrioritiesLst : transPrioritiesList) {
					prioritiesHashTable = new HashMap<String, String>();
					prioritiesHashTable.put("Id", transPrioritiesLst.getID());
					prioritiesHashTable.put("Value_ar", transPrioritiesLst.getStringAttribute(TransferPriority.Table.PRIORITY_NAME_AR, transPrioritiesLst.getStringAttribute(TransferPriority.Table.PRIORITY_NAME_AR, "")));
					prioritiesHashTable.put("Value", transPrioritiesLst.getStringAttribute(TransferPriority.Table.PRIORITY_NAME_EN, transPrioritiesLst.getStringAttribute(TransferPurpose.Table.PURPOSE_NAME, "")));
					lisTransPriorities.add(prioritiesHashTable);
		        }
			
			
			
/*			HashMap<String, String> purposeHashTable = new HashMap<String, String>();
			purposeHashTable.put("Id", "0");
			purposeHashTable.put("Value", clsStaticData.getDico().translate("forInternal", "AR"));
			
			lisTransferPurpose.add(purposeHashTable);
			
			HashMap<String, String> purposeHashTable1 = new HashMap<String, String>();
			purposeHashTable1.put("Id", "1");
			purposeHashTable1.put("Value", clsStaticData.getDico().translate("forOutgoing", "AR"));
			lisTransferPurpose.add(purposeHashTable1);
			*/
			
			//added by ribal
			transferVO.setPriorities(lisTransPriorities);
//			System.out.println(CTSTransferEntity.getAllOrganizationsAndContactsBySendingRules());
			
			//Sections
			List listSections       = loginResultBO.sections(language);
			transferVO.setSections(listSections);
			
			//Departements
			List<HashMap<String, Object>>   listDep       = new ArrayList();
			
			//Contacts
			List<HashMap<String, Object>> listUsers 	= new ArrayList();
			List<HashMap<String, String>> lisTransferPurpose = new ArrayList<HashMap<String, String>>();
			loginResultBO.fillOrganizationsAndContacts(listDep,listUsers,language,currentDep,sUserCode,userId);
			//Departements
//			List<HashMap<String, Object>>   listDep       = loginResultBO.recipients(sUserCode);
			
			//Contacts
//			List<HashMap<String, Object>> listUsers 	= loginResultBO.contactsRecipients(sUserCode);

			
			List<HashMap<String, Object>> lisTransferRecepient = new ArrayList<HashMap<String, Object>>();
			HashMap<String, Object> recepiantHashTable = new HashMap<String, Object>();
			recepiantHashTable.put("Id", "1");
			recepiantHashTable.put("Value_ar", "Organizations");
			recepiantHashTable.put("Value", "Organizations");
			recepiantHashTable.put("Destination", listDep);
			lisTransferRecepient.add(recepiantHashTable);
			
			HashMap<String, Object> recepiantContactsHashTable = new HashMap<String, Object>();
			recepiantContactsHashTable.put("Id", "0");
			recepiantContactsHashTable.put("Value_ar", "Contacts");
			recepiantContactsHashTable.put("Value", "Contacts");
			recepiantContactsHashTable.put("Destination", listUsers);
			lisTransferRecepient.add(recepiantContactsHashTable);
			
            transferVO.setRecipients(lisTransferRecepient);
            loginVO.setSearchRecipients(listDep);
			
			
			List<HashMap<String, Object>>   favoriteDeps       = new ArrayList();
			DBUtil dbUtilCTS = null;
			ResultSet rsCTS = null;
			try
			{
				dbUtilCTS = new DBUtil("CTS");
				String favSql = "select GCTID,fullname, fullnamear from CTS_USER_ROLE_FAVORITE_VIEW where user_code = '" + sUserCode + "'";
				rsCTS = dbUtilCTS.execQuery(favSql);
				
				String depId = "";
				String depName = "";
				String depNameAr = "";
				
				while(rsCTS.next())
				{
					depId = rsCTS.getString("GCTID");
					depName = rsCTS.getString("fullname");
					depNameAr = rsCTS.getString("fullnamear");
					
					HashMap<String, Object> recipients    = new HashMap<String, Object>();
		            recipients.put("Id",  depId);
		            recipients.put("Value",depName);
		            recipients.put("Value_ar",depNameAr);
		            favoriteDeps.add(recipients);
				}
				
				HashMap<String, String> purposeHashTable = null;
				Map<String, List<LookupBean>> ctsLookupMap = CtsStaticData.getInstance().getCtsLookupMap();
				if (ctsLookupMap != null && ctsLookupMap.get("TRANSFER_PURPOSE") != null) 
				{
					List<LookupBean> cachedLst = ctsLookupMap.get("TRANSFER_PURPOSE");
					for (LookupBean lookupBean : cachedLst) {
							purposeHashTable = new HashMap<String, String>();
				            purposeHashTable.put("Id", String.valueOf(lookupBean.getId()));
				            purposeHashTable.put("Value_ar", lookupBean.getDescriptionAr());
				            purposeHashTable.put("Value",lookupBean.getDescriptionEn());
				            purposeHashTable.put("isDefault", ("2").equals(String.valueOf(lookupBean.getId())) ? "true" : "false");
				            String id = String.valueOf(lookupBean.getId());
				            if("mbayssari".equalsIgnoreCase(CurrentESSession.getUserCode()) || "hsheikh".equalsIgnoreCase(CurrentESSession.getUserCode()))
				            {
				            	if("58".equals(id)||"57".equals(id) || "56".equals(id) || "55".equals(id) ||"54".equals(id)
				            			|| "53".equals(id) || "52".equals(id) || "51".equals(id) || "50".equals(id)
				            			|| "40".equals(id) || "48".equals(id) || "37".equals(id))
				            	{
				            		lisTransferPurpose.add(purposeHashTable);
				            	}
				            }
				            else
				            {
				            	 lisTransferPurpose.add(purposeHashTable);
				            }
					}
				}
				else
				{
					sql = "select dkey, purpose_name_ar, purpose_name_en from cts_transfer_purpose WHERE IS_DELETED IS NULL OR IS_DELETED = 'false'";
					 if("mbayssari".equalsIgnoreCase(CurrentESSession.getUserCode()) || "hsheikh".equalsIgnoreCase(CurrentESSession.getUserCode()))
					 {
						 sql = "select dkey, purpose_name_ar, purpose_name_en from cts_transfer_purpose WHERE (IS_DELETED IS NULL OR IS_DELETED = 'false') and dkey in (58,57,56,55,54,53,52,51,50,40,48,37)";
					 }
					rsCTS = dbUtilCTS.execQuery(sql);
					while(rsCTS.next())
					{
						    purposeHashTable = new HashMap<String, String>();
				            purposeHashTable.put("Id", rsCTS.getString("dkey"));
				            purposeHashTable.put("Value_ar", rsCTS.getString("purpose_name_ar"));
				            purposeHashTable.put("Value",rsCTS.getString("purpose_name_en"));
				            purposeHashTable.put("isDefault", rsCTS.getString("dkey").equals("2") ? "true" : "false");
				            lisTransferPurpose.add(purposeHashTable);
					}
					
				}
				
				transferVO.setPurposes(lisTransferPurpose);
				
			}
			finally
			{
				DBUtil.closeRS(rsCTS);
				DBUtil.close(dbUtilCTS);
			}
			
			transferVO.setCustomizedTransferDepartment(favoriteDeps);
			
            List<HashMap<String, Object>> lisTransferGroups = loginResultBO.getTransferGroups();
        	List<HashMap<String, Object>> lisTransferGroupRoles = loginResultBO.getTransferGroupRoles();
        	 
        	transferVO.setGroups(lisTransferGroups);
        	  transferVO.setGroupRoles(lisTransferGroupRoles);
            
			loginVO.setTransferData(transferVO);
			
			
			// Build advanced search
			List advSearchControls  = new ArrayList();
			Map controlHash   = new HashMap();
			controlHash.put("Id", "Purpose");
			controlHash.put("label", "Purpose");
			controlHash.put("type", 1);
			advSearchControls.add(controlHash);
			
			
			controlHash = new HashMap();
			controlHash.put("Id", "SentByContactGctId");
			controlHash.put("label", "Transfer From");
			controlHash.put("type", 1);
			advSearchControls.add(controlHash);
			
			
			controlHash = new HashMap();
			controlHash.put("Id", "ReceivedByContactGctId");
			controlHash.put("label", "Transfer To");
			controlHash.put("type", 1);
			advSearchControls.add(controlHash);
			
			
			/*controlHash = new HashMap();
			controlHash.put("Id", "RegisterDateFrom");
			controlHash.put("label", "From Transfer Date");
			controlHash.put("type", 2);
			advSearchControls.add(controlHash);
			
			
			controlHash = new HashMap();
			controlHash.put("Id", "RegisterDateTo");
			controlHash.put("label", "To Transfer Date");
			controlHash.put("type", 2);
			advSearchControls.add(controlHash);*/
			
			
			controlHash = new HashMap();
			controlHash.put("Id", "Subject_C");
			controlHash.put("label", "Subject");
			controlHash.put("type", 0);
			advSearchControls.add(controlHash);
			
			loginVO.setAdvancedSearchString(gson.toJson(advSearchControls));

			AdvancedSearchInboxType advancedSearchPurpose = new AdvancedSearchInboxType();
			//advancedSearchInboxType.setInboxItems(listTreeStructure); remove by ribal and added lisTransferPurpose
			advancedSearchPurpose.setPurposes(lisTransferPurpose);
			loginVO.setAdvancedSearchInboxType(advancedSearchPurpose);
			loginVO.setAllDynamicImages(loadIcons());
			
//			loginVO.setSections(listSections);
			Object obj = gson.toJson(loginVO);
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		if(rs!=null)
		rs.close();
		if(dbUtil!=null)
		dbUtil.close();		
		return loginVO;

	}
	
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Object loginFailed() throws Exception
	{
		LoginVO loginVO    			   	= new LoginVO();
		try
		{
			loginVO.setStatus(0);
			loginVO.setErrorMessage("Wrong UserName And Password");
		} 
			catch (Exception e)
		{
			e.printStackTrace();
		}
		return loginVO;
	}

	public Object getInboxesCount(String sUserCode, String language, HttpServletRequest request) 
	{
		LoginVO 	  	  loginVO   	 	= new LoginVO();
		LoginResultBO 	  loginResultBO  	= new LoginResultBO();
		CorrespondenceVO  correspVO 	    = new CorrespondenceVO();
		try
		{
			@SuppressWarnings("rawtypes")
			List<HashMap> listTreeStructure  = loginResultBO.treeStructure(sUserCode, false,language,request);
			correspVO.setInboxItems(listTreeStructure);
			loginVO.setInbox(correspVO);
			loginVO.setStatus(1);
		}
		catch (Exception e)
		{
			loginVO.setInbox(correspVO);
			loginVO.setStatus(0);
			e.printStackTrace();
		}
		return gson.toJson(loginVO);
	}
	
	//changed by mahmoud abdelsattar for new IPAD
	public HashMap<String, ArrayList<HashMap<String, String>>> loadIcons() {
		HashMap<String, ArrayList<HashMap<String, String>>> iconsMap = new HashMap<String, ArrayList<HashMap<String,String>>>();
		try {
			ArrayList<HashMap<String, String>> inboxesList = new ArrayList<HashMap<String, String>>();
			
			LoginResultBO.getoolbarItemsIcons();
			ArrayList<HashMap<String, String>> quickActionsList = new ArrayList<HashMap<String, String>>();
			quickActionsList = LoginResultBO.quickActionsIcon;
			inboxesList = LoginResultBO.inboxesIcon;
			ArrayList<HashMap<String, String>> actionsList = new ArrayList<HashMap<String, String>>();
			actionsList = LoginResultBO.actionsIcon;
			iconsMap.put("Inboxes", inboxesList);
			iconsMap.put("QuickActions", quickActionsList);
			iconsMap.put("SideBarActions", actionsList);
		}catch (Exception e) {
		}
	
		return iconsMap;
	}
	
	
	
}
