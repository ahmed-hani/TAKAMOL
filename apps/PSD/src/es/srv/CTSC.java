package es.srv;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.TreeMap;
import java.util.Vector;
import java.util.concurrent.BlockingQueue;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import ects.cls.bo.home.impl.HomeBOImpl;
import ects.cls.bo.home.impl.UserDelegations;
import ects.cls.notifications.CTSNotificationsCenter;
import ects.srv.audit.Audit;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.MenuAPI;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.cls.ctsc.exception.CTSException;
import es.cls.ctsc.objects.Preference;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.data.core.CoreDao;
import es.cls.license.LicenseService;
import es.cls.license.LicenseService.Module;
import es.cls.services.CTSCService;
import es.srv.core.ESServlet;
import freemarker.template.SimpleHash;

public class CTSC extends ESServlet {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * Variables et Mentions obligatoires pour la gestion des versions EverSuite
	 */
	public final static java.lang.String SAIF_csRevision = "$Revision: 1.1 $";

	public final static java.lang.String SAIF_csDate = "$Date: 2017/05/24 12:53:40 $";

	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		clsParams params = null;
		JSONArray arra = null;
		JSONArray applicationmenus = null;
        boolean isNew = false;
        TreeMap<String, MenuAPI> hshRolesMenus = new TreeMap<String, MenuAPI>();
		
		try 
		{
			params = new clsParams(request, response, getServletContext());
			if (params.checkTemplate() && params.initParams() && params.checkParams()) 
			{
				String sCmd = params.getRequestParam("C", "");
// 				for (Object strName : params.getParameterNames()) {
//					String strValue = params.getRequestParam(strName.toString(), "");
//					System.out.println(strName+"   :    "+strValue);
// 				}
				if (sCmd == null || sCmd.length() == 0) {
					String canUseCTSLicense= "true";//checkLicenseRestraints(); // "true";//
		        	if("true".equals(canUseCTSLicense))
		        	{
		        		CurrentCTSPreferences.appName = "ctsc";
						CurrentCTSPreferences.process();
						if(CurrentESSession.getAttributeString("cts_user_departments", "").isEmpty())
						{
							throw new Exception();
						}
//						CurrentCTSPreferences.getUserDefaultDepartmentPrivacy(CurrentESSession.getUserCode(), delegatedDepartment);
						//in case all rights exists, redirect to CTS
						String template = "";
						if("admin".equals(CurrentESSession.getUserCode()))
						{
							template = "apps/ctsc/templates/Home.html";
						}
						else
						{
//							int isMobile = -1;
//							if(request.getHeader("User-Agent") != null) {
//								if(request.getHeader("User-Agent").indexOf("Mobile") != -1 || request.getHeader("User-Agent").indexOf("iPad") != -1 || request.getHeader("User-Agent").indexOf("iPhone") != -1) {
//									isMobile = 1;
//								}
//							}
//		                    if(isMobile == -1)
//			                {
//		                    	template = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "CTSFIRSTSCREEN", "apps/ctsc/templates/Home.html");
//			                }
//			                else
//			                {
//			                	template = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "CTSFIRSTSCREENMOB", "apps/ctsMob/templates/homeMob.html");
//			                }
								
							UserAPI ua = new UserAPI(CurrentESSession.getUserCode());
							Vector<MenuAPI> vectMenus = ua.getMenus();
							String ctsAppClicked = params.getRequestParam("ctsapp", "false");
							JSONObject menuApp = null;
							applicationmenus = new JSONArray();  
							String strLang = getSessionValue("language1", "EN");
							
							for (int j = 0; j < vectMenus.size(); j++) {
								if(vectMenus.get(j).getMenu().getMenuParentMenu() !=null && vectMenus.get(j).getMenu().getMenuParentMenu().equals("top")
										&& ("CTS_Service".equals(vectMenus.get(j).getMenu().getMenuName()) || "DMS_CORE".equals(vectMenus.get(j).getMenu().getMenuName()) || "VIP_Service".equals(vectMenus.get(j).getMenu().getMenuName()))) 
								{
									menuApp = new JSONObject();
									menuApp.put("DKEY", vectMenus.get(j).getMenu().getMenuID());
									menuApp.put("NAME", vectMenus.get(j).getMenu().getMenuName());
									menuApp.put("CAPTION", vectMenus.get(j).getMenu().getMenuCaption());
									menuApp.put("TITLE", clsStaticData.getDico().translate(vectMenus.get(j).getMenu().getMenuTitle(), strLang));
									menuApp.put("APPLIC", vectMenus.get(j).getMenu().getMenuApplic());
									menuApp.put("ICON", vectMenus.get(j).getMenu().getMenuIcon());
									menuApp.put("ACTION", vectMenus.get(j).getMenu().getMenuAction());
									applicationmenus.put(menuApp);
									
									hshRolesMenus.put(String.valueOf(vectMenus.get(j).getMenu().getMenuName()), vectMenus.get(j));
								}
							}
								
							//check is active on department
							JSONObject jRet = checkUserActiveStatus();
							Boolean isActive = jRet.getBoolean("IsActive");
							Boolean SwitchToDMS = jRet.getBoolean("SwitchToDMS");
							if(isActive) {
								CurrentCTSPreferences.appName = "ctsc";
								if(jRet.getBoolean("NeedRefresh")) {
									CurrentCTSPreferences.process();
								}
								
								/*
								 * if(hshRolesMenus.size()>1 && !"true".equals(ctsAppClicked)) { template =
								 * "apps/ects/templates/Home/Landing.html"; } else if(hshRolesMenus.size()>1 &&
								 * "true".equals(ctsAppClicked)) { template =
								 * "apps/ects/templates/Home/Home.html"; } else {
								 * if(hshRolesMenus.get(hshRolesMenus.firstKey()).getMenu().getMenuName().
								 * contains("CTS")) template = "apps/ects/templates/Home/Home.html"; else if
								 * (hshRolesMenus.get(hshRolesMenus.firstKey()).getMenu().getMenuName().contains
								 * ("DMS")) { template = "apps/dms/templates/Main.html"; }
								 * 
								 * }
								 */
								template = "apps/ects/templates/Home/Home.html";
								isNew = true;
							}
							else {
								if(SwitchToDMS){
									template = "apps/dms/templates/Main.html";
								}else{
									params.setTemplate("apps/ects/templates/Home/NotActive.html");
									fmProcess(params);
								}
							}
						}
						
						HomeBOImpl bo = new HomeBOImpl();
						arra = bo.getMenuItemsList(CurrentESSession.getAttributeString("ctsUser", "") , isNew);
		/*				JSONArray delegationArray = bo.cmd_getuserdelegation(CurrentESSession.getAttributeString("ctsUser", ""));
						JSONArray rejectedDelegationArray = bo.cmd_getuserrejecteddelegation(CurrentESSession.getAttributeString("ctsUser", ""));
		*/					
						JSONObject delegationsObj = UserDelegations.getBothUserDelegationAndRejected(CurrentESSession.getAttributeString("ctsUser", ""));
						JSONArray notificationsArr = CTSNotificationsCenter.getUserNotifications(CurrentCTSPreferences.getCtsUserId());
						params.setTemplate(template);
						SimpleHash shRoot = params.getFMRoot();
						SimpleHash shReq = new SimpleHash();
						
						for (Object strName : params.getParameterNames()) {
							String strValue = params.getRequestParam(strName.toString(), "");
							shReq.put(strName.toString(), strValue);
						}
						JSONArray array = new JSONArray();
						shReq.put("delegate", CurrentESSession.getAttributeString("ctsDelegationMode", ""));
						shReq.put("delegationArray", delegationsObj.get("delegations"));//delegationsObj.get("delegations"));
						shReq.put("rejectedDelegationArray", delegationsObj.get("rejectedDelegations"));//delegationsObj.get("rejectedDelegations"));
						shReq.put("notificationsArr", notificationsArr);
						shReq.put("menu", arra);
						shReq.put("allmenusland", applicationmenus);
						//shReq.put("showSurvey", new HomeBOImpl().checkUserSurveyExist() ? "false" : "true");
						shRoot.put("request", shReq);
						fmProcess(params);
					}
		        	else//license issue
		        	{
		        		response.sendRedirect("ShowPage?Template=apps/ects/templates/Home/NotActive.html&message=" + canUseCTSLicense);
		        	}
	
				} 
				else 
				{
					CurrentCTSPreferences.validate();
					String docId = request.getParameter("DocumentId");
					if(docId== null || docId.trim().equalsIgnoreCase("")){
						docId = params.getRequestParam("documentId", "");
					}
			
					boolean canAccess = true;
					String user = CurrentESSession.getUserCode();
					if(docId != null && !docId.trim().equalsIgnoreCase("") && !docId.equalsIgnoreCase("0") && user != null)
					{
						canAccess = checkUserPermissionOnDocument(docId, user);
					}
					if(!canAccess)
						return;
						
					// Allow each client to define its own connector class.
					String connectorActionClass = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "CTSCONNECTORCLASS", "es.cls.ctsc.CTSConnectorActions");
					Class<BaseDispatcher> c = (Class<BaseDispatcher>)Class.forName(connectorActionClass);
					BaseDispatcher dispatcher = c.newInstance();
					dispatcher.executeTask(params);
	
					try
					{
						/* start >> for Audit **/
						String ip = request.getRemoteAddr();
						String machineName = request.getRemoteHost();

						String transferId = params.getParam("transferId");
						String userCode = (String) request.getSession().getAttribute("ctsActiveUser");
						String userKey = (String) request.getSession().getAttribute("ctsUserId");
						String department = (String) request.getSession().getAttribute("ctsDepartment");					

						BlockingQueue<Audit> queue = (BlockingQueue<Audit>) request.getServletContext().getAttribute("auditQueue");
						queue.put(Audit.getAudit(docId, transferId, sCmd, userCode, userKey, department , Audit.getComment(params) , ip , machineName));
							/* End audit **/
					}
					catch(Exception ex)
					{
						ex.printStackTrace();
					}
				}
			}
		} 
		catch (CTSException cte) 
		{
			cte.printStackTrace();
			if (cte.getMsgCode().equals(CTSException.ERR_DISCONNECTED)) {
				response.sendRedirect("apps/ctsc/templates/Login_Form.html");
			} else {
				if (cte.getMsgCode() == CTSException.ERR_ACCESSDENIED && clsStaticData.isAdmin(CurrentESSession.getUserCode())) {
					response.sendRedirect("apps/ctsc/templates/Login_Form.html");
				} else {
					response.sendRedirect("start?erCode=40001");
				}
			}
		} catch (ESException es) {
			es.printStackTrace();
		     response.sendRedirect("start?er=40002"); 
		} catch (Exception e) {
			e.printStackTrace();
			response.sendRedirect("Templates/error.html");
		} finally {
			if (params != null) {
				params.close();
			}
		}
	}
	
	private boolean checkUserPermissionOnDocument(String docIds, String token)
    {
//		if(1 == 1) return true;
    	boolean canAccess = false;
    	DBUtil dbUtil = null;
		ResultSet rs = null;
		try {
			dbUtil = new DBUtil("CTS");
			 int docId=0;
                if(docIds!=null && !docIds.isEmpty()){
                	docId=Integer.parseInt(docIds);
                  }
			String accessAll = (String) CurrentESSession.getAttribute("ACCESS_ALL");
			String userAccessAll = (String) CurrentESSession.getAttribute("USER_ACCESS_ALL");
			String accessAllBranches = (String) CurrentESSession.getAttribute("user_ACCESS_ALL_BRANCHES");
			String branchId = (String) CurrentESSession.getAttribute("branch_id"); 
			String strucReceiver = (String) CurrentESSession.getAttribute("cts_user_is_receiver");
			if (accessAll != null && (accessAll.equals("1")||accessAll.equals("true"))) {
				canAccess = true;
			} else {
//					UserAPI userAPI = new UserAPI(token);
				
				StringBuffer sb  = new StringBuffer();
					sb.append("select * From csfolder where dkey = " + docId);
					
				if (accessAllBranches == null || "false".equalsIgnoreCase(accessAllBranches)) {
					sb.append(" and ( ");

					if ("true".equals(userAccessAll)) {
						sb.append("  dkey in (select folder_id from cts_transfer where folder_id = " + docId
								+ " and (transfer_from_branch_id  = " + branchId + " or transfer_to_branch_id   = " + branchId + "))");
					} else {
						JSONArray deps = CTSTransferEntity.getAllRolesByUserCode(token);
						List<String> depsLst = new ArrayList<String>();
						for (int i = 0; i < deps.length(); i++) {
							JSONObject dep = (JSONObject) deps.get(i);
							String depName = dep.getString("RoleKey");
							depsLst.add("'" + depName + "'");
						}
						String depCommSep = StringUtils.join(depsLst, ',');
						sb.append(" dkey in (select folder_id from cts_transfer where folder_id = " + docId);
						
						if(strucReceiver.equals("true") || strucReceiver.equals("1")) {
							sb.append(" and (transfer_from_dept in (" + depCommSep + ")  OR "
									+ " transfer_to_dept in (" + depCommSep + ")))");
						}
						else {
							sb.append(" and ((transfer_from = '"+ CurrentCTSPreferences.getCtsUser() +"' and transfer_from_dept in (" + depCommSep + "))  OR "
									+ " (transfer_to = '"+CurrentCTSPreferences.getCtsUser()+"' and transfer_to_dept in (" + depCommSep + "))"
									+ "))");
						}
					}
					sb.append(" )");
				}
						
				rs = dbUtil.execQuery(sb.toString());
				canAccess = rs.next();
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		
		return canAccess;
    }
	
	private JSONObject checkUserActiveStatus() throws SQLException 
	{
		JSONObject jsonRet = new JSONObject();
		ResultSet rs = null;
		DBUtil db = null;
		try 
		{
			String user = CurrentCTSPreferences.getCtsUser();
			String userId = CoreDao.getUserByUserCode(user).getDkey().toString();
			String defaultDepartment = CurrentESSession.getAttributeString("ctsDepartmentID", "");
			RoleAPI dmsRole = new RoleAPI("DMS User");
			String dmsRoleId = String.valueOf(dmsRole.getRole().getRoleID());
			//172 dms user
			db = new DBUtil("dPortal");
			String strSQL = "select * from csuserroles where userkey = '"+userId+"' "
					+ "and rolekey = '"+defaultDepartment+"' and rolekey not in ('"+dmsRoleId+"') "
					+ "and active in ('true','1')";
			rs = db.execQuery(strSQL);
			if(rs.next()){
				jsonRet.put("IsActive", true);
				jsonRet.put("NeedRefresh", false);
				jsonRet.put("SwitchToDMS", false);
			}else{
				strSQL = "select * "
						+ "from csrole "
						+ "where dkey in (select rolekey "
										+ "from csuserroles "
										+ "where userkey = '"+userId+"' and rolekey not in ('"+dmsRoleId+"') "
										+ "and active in ('true','1'))";
				rs = db.execQuery(strSQL);
				if(rs.next()){
					defaultDepartment = rs.getString("NAME");
					new Preference().saveDefaultDepartment(user, defaultDepartment);
					jsonRet.put("IsActive", true);
					jsonRet.put("NeedRefresh", true);
					jsonRet.put("SwitchToDMS", false);
				}else{
//					jsonRet.put("IsActive", false);
//					jsonRet.put("NeedRefresh", false);
					strSQL = "select * "
							+ "from csrole "
							+ "where dkey in (select rolekey "
											+ "from csuserroles "
											+ "where userkey = '"+userId+"' and rolekey  in ('"+dmsRoleId+"'))";
					rs = db.execQuery(strSQL);
					if(rs.next()){
						defaultDepartment = rs.getString("NAME");
						jsonRet.put("IsActive", false);
						jsonRet.put("NeedRefresh", false);
						jsonRet.put("SwitchToDMS", true);
					}else{
						jsonRet.put("IsActive", false);
						jsonRet.put("NeedRefresh", false);
						jsonRet.put("SwitchToDMS", false);
					}
				}
			}
			rs.close();
			db.close();
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}	
		return jsonRet;
	}
	
	public String checkLicenseRestraints() throws ESException 
	{
		String canUseCTS = "true";
 		List<Module> modules = LicenseService.getInstance().getOtherLicenses();
 		Module ctsModule = null;
 		for (Module module : modules) {
 			if(module.getName().equalsIgnoreCase("CTS")){
 				ctsModule = module;
 				break;
 			}
 		}

 		if (ctsModule == null) {
 			canUseCTS = "moduleLic";
 		} 
 		else {
 			String endDateStr = ctsModule.getEndDate();
 			DateFormat format = new SimpleDateFormat("yyyy-MM-dd");
 			try {
 				Date endDate = format.parse(endDateStr);
 				if (endDate.compareTo(new Date()) < 0) {
 					canUseCTS = "dateLic-"+endDateStr;
 				}
 			} catch (Exception ex) {
 				canUseCTS = "exception";
 			}

 			String ctsSchema = clsStaticData.getServiceParamValue("CTSC", "CTSSCHEMANAME", "");
 			int nbUsers = ctsModule.getNbUsers();
  		   	int activeNbUsers = SqlTool.selectOneInteger("dPortal", "select count(distinct u.dkey) "
  					+ " from csuser u join csuserroles ur on ur.userkey = u.dkey "
  					+ " join csrole r on ur.rolekey = r.dkey "
  					+ " where ur.active = 'true' and u.usercode not in ('admin', 'guest', 'anonymous', 'da', 'dc', 'dr','et') "
  					+ " and r.name in (select ROLE_NAME from "+ctsSchema+".CTS_ROLE_ORG)");
  		   
 			if (activeNbUsers > nbUsers) {
 				canUseCTS = "usersLic-"+nbUsers;
 			}
 		}
 		return canUseCTS;
 	}
}