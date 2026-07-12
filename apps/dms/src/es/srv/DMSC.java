package es.srv;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;
import es.cls.ctsc.objects.Preference;
import es.cls.data.core.CoreDao;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.MenuAPI;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.dms.coreext.definitions.DMSBaseDispatcher;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.license.LicenseService;
import es.cls.license.LicenseService.Module;
import es.srv.core.ESServlet;
import freemarker.template.SimpleHash;

public class DMSC extends ESServlet
{
	/**
    * Variables et Mentions obligatoires pour la gestion des versions EverSuite
    */
	public final static java.lang.String SAIF_csRevision = "$Revision: 1.4 $";
    public final static java.lang.String SAIF_csDate     = "$Date: 2017/12/21 12:41:09 $";
     
    @SuppressWarnings("unchecked")
	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException
    {
    	clsParams params = null;
        TreeMap<String, MenuAPI> hshRolesMenus = new TreeMap<String, MenuAPI>();
        JSONArray applicationmenus = null;
        String template = "";
        try
        {
        	params = new clsParams(request , response , getServletContext());
    		if(request.getContentLength() >clsStaticData.getInstance().getUploadMaxSize())
    		{
    			response.setContentType("application/json");
    			response.setCharacterEncoding("UTF-8");
    			response.setStatus(200);
    			JSONObject returnJson = new JSONObject();
    			returnJson.put("uploadStatus","1");
    			returnJson.put("uploadMessage","");
    			//returnJson.put("uploadMessage",clsStaticData.transKeyWord(DMS_ERROR.FILE_SIZE_LIMIT_EXCEEDED.getMessage() , CurrentESSession.getPreferedUserLanguage()));
    			PrintWriter out = response.getWriter();
    			out.write(returnJson.toString());
    			out.flush();
    			out.close();
    			return;
    		}
        		
            String dmsRole = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "defaultDMSRole", "DMS User");
      		RoleAPI r = new RoleAPI(dmsRole);
      		UserAPI usap = new UserAPI(request.getSession().getAttribute("usercode")+"");
	        if(usap.hasRole(r) || "admin".equals(request.getSession().getAttribute("usercode")+""))
	        {
	        	if (params.checkTemplate() && params.initParams() && params.checkParams())
		        {
	        		params.getParameterNames();
		            String sCmd = params.getRequestParam("s_cmd" , "");
		            params.setParam("C" , sCmd);
	
		            if (sCmd == null || sCmd.length() == 0)
		            {
		            	String canUseDmsLicense= checkLicenseRestraints();
		            	if("true".equals(canUseDmsLicense))
		            	{
		            		CurrentCTSPreferences.appName = "ctsc";
							CurrentCTSPreferences.process();
							
			            	UserAPI ua = new UserAPI(CurrentESSession.getUserCode());
							Vector<MenuAPI> vectMenus = ua.getMenus();
							String dmsAppClicked = params.getRequestParam("dmsapp", "false");
							JSONObject menuApp = null;
							applicationmenus = new JSONArray();  
							String strLang = getSessionValue("language", "EN");
									
							if("admin".equals(CurrentESSession.getUserCode())){
								template = "apps/dms/templates/Main.html";
							}
							else
							{
								for (int j = 0; j < vectMenus.size(); j++) 
								{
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
	    									
								JSONObject jRet = checkUserActiveStatus();
								Boolean isActive = jRet.getBoolean("IsActive");
	//    							Boolean SwitchToDMS = jRet.getBoolean("SwitchToDMS");
								if(isActive) {
									CurrentCTSPreferences.appName = "ctsc";
									if(jRet.getBoolean("NeedRefresh")) {
										CurrentCTSPreferences.process();
									}
									
									if(hshRolesMenus.size()>1 && !"true".equals(dmsAppClicked)) {
										// template = "apps/ects/templates/Home/Landing.html";
										template = "apps/dms/templates/Main.html";
									}
									else if(hshRolesMenus.size()>1 && "true".equals(dmsAppClicked)) {
										template = "apps/dms/templates/Main.html";
									}
									else {
										if(hshRolesMenus.get(hshRolesMenus.firstKey()).getMenu().getMenuName().contains("CTS"))
											template = "apps/ects/templates/Home/Home.html";
										else if (hshRolesMenus.get(hshRolesMenus.firstKey()).getMenu().getMenuName().contains("DMS")) {
											template = "apps/dms/templates/Main.html";
										}
										
									}
								}
								else{
									template = "apps/dms/templates/Main.html";
								}
							}
	
							params.setTemplate(template);
	//		                params.setTemplate("apps/dms/templates/Main.html");
			                         
							SimpleHash shRoot = params.getFMRoot();
	                        SimpleHash shReq = new SimpleHash();
	                         
	                        for (Object strName : params.getParameterNames())
	                        {
	                        	String strValue = params.getRequestParam(strName.toString() , "");
	                            shReq.put(strName.toString() , strValue);
	                        }
	                         
	                        shReq.put("allmenusland", applicationmenus);
	                        shRoot.put("request" , shReq);                         
	                        fmProcess(params);
			            }
			        	else//license issue
			        	{
			        		response.sendRedirect("ShowPage?Template=apps/dms/templates/NotActive.html&message=" + canUseDmsLicense);
			        	}
	                }
	            	else
		            {
	            		if (sCmd.equals("FillDashboarData")) {
	            			//System.out.println("DMSC - FillDashboarData ");
			            }
	            		//s.ge
		     			String connectorActionClass = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "DMSCONNECTORCLASS", "es.cls.dms.baseclass.DMSConnectorActions");
		     			Class<DMSBaseDispatcher> c = (Class<DMSBaseDispatcher>)Class.forName(connectorActionClass);
		     			DMSBaseDispatcher dispatcher = c.newInstance();
		     			dispatcher.executeTask(params);
		            }
		        }
		        else
		        {
		        	throw new DMSException(DMS_ERROR.CANT_UPLOAD);
	        	}
	    	}
	        else
	        {
	        	params.setTemplate("apps/dms/templates/NotActive.html");
	        	fmProcess(params);
	        }
        }
        catch (DMSException cte)
        {
        	response.setStatus(600+cte.getStatus());
            response.getWriter().print(cte.getMessage());
            response.getWriter().flush();
        }
        catch (ESException es)
        {
//        	response.sendRedirect("ShowPage?Template=apps/ctsext/templates/main/error.htm&UseFM=yes&ERRORCODE=" + es.getMsgCode());
        	es.printStackTrace();
            response.setStatus(599);
            response.getWriter().print("DMSC ERROR");
            response.getWriter().flush();
        }
        catch (Exception e)
        {
        	e.printStackTrace();
            response.setStatus(599); // TODO FIX
            response.getWriter().print(e.toString());
            response.getWriter().flush();
        }
        finally
        {
        	if (params != null)
            {
        		params.close();
            }
        }
    }
     
    public static Map<String, String> parse(JSONObject json, Map<String, String> out) throws JSONException
    {
    	Iterator<String> keys = json.keys();
        while (keys.hasNext())
        {
        	String key = keys.next();
            String val = null;
            try
            {
            	JSONObject value = json.getJSONObject(key);
                parse(value , out);
            }
            catch (Exception e)
            {
            	val = json.getString(key);
            }
               
            if (val != null)
            {
            	if (!out.containsKey(key))
            		out.put(key , val);
            	else
            		out.put(key , out.get(key) + " " + val);
            }
        }
        return out;
    }
     
    public static String parse(JSONObject json, String out) throws JSONException
    {
    	Iterator<String> keys = json.keys();
        while (keys.hasNext())
        {
        	String key = keys.next();
            String val = null;
            try
            {
            	JSONObject value = json.getJSONObject(key);
                parse(value , out);
            }
            catch (Exception e)
            {
            	val = json.getString(key);
            }
               
            if (val != null)
            {
            	out += " " + val;
            }
        }
        return out;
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
 			if(rs.next())
 			{
 				jsonRet.put("IsActive", true);
 				jsonRet.put("NeedRefresh", false);
 				jsonRet.put("SwitchToDMS", false);
 			}
 			else
 			{
 				strSQL = "select * "
 						+ "from csrole "
 						+ "where dkey in (select rolekey "
 										+ "from csuserroles "
 										+ "where userkey = '"+userId+"' and rolekey not in ('"+dmsRoleId+"') "
 										+ "and active in ('true','1'))"
						+ " order by dkey desc ";
 				rs = db.execQuery(strSQL);
 				if(rs.next())
 				{
 					defaultDepartment = rs.getString("NAME");
 					new Preference().saveDefaultDepartment(user, defaultDepartment);
 					jsonRet.put("IsActive", true);
 					jsonRet.put("NeedRefresh", true);
 					jsonRet.put("SwitchToDMS", false);
 				}
 				else
 				{
 					strSQL = "select * "
 							+ "from csrole "
 							+ "where dkey in (select rolekey "
 											+ "from csuserroles "
 											+ "where userkey = '"+userId+"' and rolekey  in ('"+dmsRoleId+"'))";
 					rs = db.execQuery(strSQL);
 					if(rs.next())
 					{
 						defaultDepartment = rs.getString("NAME");
 						jsonRet.put("IsActive", false);
 						jsonRet.put("NeedRefresh", false);
 						jsonRet.put("SwitchToDMS", true);
 					}
 					else
 					{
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
		String canUseDMS = "true";
 		List<Module> modules = LicenseService.getInstance().getOtherLicenses();
 		Module dmsModule = null;
 		for (Module module : modules) {
 			if (module.getName().equalsIgnoreCase("DMS")) {
 				dmsModule = module;
 				break;
 			}
 		}

 		if (dmsModule == null) {
 			canUseDMS = "moduleLic";
 		} else {
 			String endDateStr = dmsModule.getEndDate();
 			DateFormat format = new SimpleDateFormat("yyyy-MM-dd");
 			try {
 				Date endDate = format.parse(endDateStr);
 				if (endDate.compareTo(new Date()) < 0) {
 					canUseDMS = "dateLic-"+endDateStr;
 				}
 			} catch (Exception ex) {
 				canUseDMS = "exception";
 			}

 			int nbUsers = dmsModule.getNbUsers();
 			int activeNbUsers = SqlTool.selectOneInteger("dPortal",  "select count(distinct u.dkey) "
 					+ " from csuser u join csuserroles ur on ur.userkey = u.dkey "
 					+ " join csrole r on ur.rolekey = r.dkey "
 					+ " where ur.active = 'true' and u.usercode not in ('admin', 'guest', 'anonymous', 'da', 'dc', 'dr','et') and r.name = 'DMS User'");
 			if (activeNbUsers > nbUsers) {
 				canUseDMS = "usersLic-"+nbUsers;
 			}
 		}
 		return canUseDMS;
 	}
}