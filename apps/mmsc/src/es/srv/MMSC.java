package es.srv;

import java.io.IOException;
import java.util.HashMap;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.json.JSONObject;

import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.cls.ctsc.exception.CTSException;
import es.cls.ctsc.objects.Preference;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.mms.MMSService;
import es.cls.mmsc.MMSConnectorActions;
import es.cls.services.CTSCService;
import es.cls.services.MMSCService;
import es.srv.core.ESServlet;
import freemarker.template.SimpleHash;

public class MMSC extends ESServlet {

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
		
		
		try {
			RoleAPI r = new RoleAPI("MMSRole");
			UserAPI usap = new UserAPI(request.getSession().getAttribute("usercode")+"");
      	  	if(usap.hasRole(r)){
				params = new clsParams(request, response, getServletContext());
				if (params.checkTemplate() && params.initParams() && params.checkParams()) {

					String defaultDepartmentId = CurrentESSession.getAttributeString("ctsDepartmentID", "");
					if(!defaultDepartmentId.equalsIgnoreCase(String.valueOf(r.getRole().getRoleID()))) {
//						String defaultDepartment = r.getRole().getRoleName();
//						String currentUser = CurrentCTSPreferences.getCtsUser();
//						new Preference().saveDefaultDepartment(currentUser, defaultDepartment);
						CurrentCTSPreferences.appName = "mmsc";
						CurrentCTSPreferences.process();
					}

					String sCmd = params.getRequestParam("C", "");
					if (sCmd == null || sCmd.length() == 0) {
	
						CurrentCTSPreferences.process();
						//String template = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "CTSFIRSTSCREEN", "apps/ctsc/templates/Home.html");
						//params.setTemplate(template);
						params.setTemplate("apps/mmsc/templates/Home.html");
						SimpleHash shRoot = params.getFMRoot();
						SimpleHash shReq = new SimpleHash();
						
						for (Object strName : params.getParameterNames()) {
							String strValue = params.getRequestParam(strName.toString(), "");
							shReq.put(strName.toString(), strValue);
						}
						HashMap<String, String> departments = (HashMap<String, String>) CurrentESSession.getAttribute("cts_user_departments");
						if(departments.containsKey("MMSGroupAdmin")) {
							shReq.put("CreateGroup", "1");
						}else {
							shReq.put("CreateGroup", "0");
						}
						shRoot.put("request", shReq);
						fmProcess(params);
	
					} else {
	
						CurrentCTSPreferences.validate();
						
	
						
						// Allow each client to define its own connector class.
	//					String connectorActionClass = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "CTSCONNECTORCLASS", "es.cls.ctsc.CTSConnectorActions");
	//					Class<BaseDispatcher> c = (Class<BaseDispatcher>)Class.forName(connectorActionClass);
	//					BaseDispatcher dispatcher = c.newInstance();
	//					dispatcher.executeTask(params);
	
	//					MMSConnectorActions connActions = new MMSConnectorActions();
	//					connActions.executeTask(params);
						
	
						
						String connectorActionClass = clsStaticData.getServiceParamValue(MMSCService.SERVICE_NAME_MMSC, "MMSCONNECTORCLASS", "es.cls.ctsc.CTSConnectorActions");
						Class<BaseDispatcher> c = (Class<BaseDispatcher>)Class.forName(connectorActionClass);
						BaseDispatcher dispatcher = c.newInstance();
						dispatcher.executeTask(params);
					}
	
				}
      	  	}else{
      	  		params = new clsParams(request, response, getServletContext());
				params.setTemplate("apps/mmsc/templates/NotActive.html");
				fmProcess(params);
//      		  String url = request.getRequestURL()+"";
//      		  response.sendRedirect(url.replace("MMSC", "CTSC"));
      	  }

		} catch (CTSException cte) {
			if (cte.getMsgCode().equals(CTSException.ERR_DISCONNECTED)) {
				response.sendRedirect("apps/ctsc/templates/Login_Form.html");
			} else {
				if (cte.getMsgCode() == CTSException.ERR_ACCESSDENIED && clsStaticData.isAdmin(CurrentESSession.getUserCode())) {
					response.sendRedirect("apps/ctsc/templates/Login_Form.html");
				} else {
					response.sendRedirect("ShowPage?Template=login");
				}
			}
		} catch (ESException es) {
		     response.sendRedirect("ShowPage?Template=login"); 
		} catch (Exception e) {
			e.printStackTrace();
//			params.getMessage().showMessage(e.toString(), null, clsMessage.ErrMessage, clsMessage.ForceMessage);
		} finally {
			if (params != null) {
				params.close();
			}
		}
	}
	/*
	protected boolean login(HttpServletRequest request, HttpServletResponse response)
	{
		String sUserCode	 = request.getParameter("userCode");
		String sPassWord 	 = request.getParameter("password");
		String enc 			 = request.getParameter("encryption");
		
		boolean bSSOMode = false;

		boolean bIsConnected = false;

		if ((sUserCode == null || sUserCode.length() == 0))
		{
			sUserCode = getUserFromCookie(request);
			sPassWord = getPasswdFromCookie(request);
		}
		if (sUserCode != null && sUserCode.length() > 0)
		{
			try
			{
				String sSessionUSerCode = CurrentESSession.getUserCode();
				if (sSessionUSerCode.equalsIgnoreCase(sUserCode))
				{
					ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND, request.getSession());
					CurrentESSession.set(ess);
					// Add user and user's role information
					CurrentESSession.loadUserInfo(sUserCode);
					bIsConnected = true;
				}
			} 
			catch (Exception e)
			{
				clsStaticData.tra.debug("session expired, new connexion (" + e.getMessage() + ")");
			}
			if (!bIsConnected)
			{
				try
				{
					long lBegin = System.currentTimeMillis();

					ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND, request.getSession());
					CurrentESSession.set(ess);

					CallbackHandlerImpl cbh = null;
					String login_identifier = "";
					login_identifier = "EverSuite_Servlet_Login_Param";
					LoginConfiguration config = (LoginConfiguration) Configuration.getConfiguration();
					if (bSSOMode)
					{
						login_identifier = "EverSuite_Servlet_Login_SSO";
					} else
					{
						RSAEncryptUtil rsaEnc = RSAEncryptUtil.get();
						if ("true".equalsIgnoreCase(enc) && rsaEnc != null)
						{
							// for unkonwn reason, the + charater is replaced by
							// a space once readed
							// in java
							sPassWord = rsaEnc.decrypt(sPassWord.replace(" ", "+"));
						}
						if (!config.doesAppConfigurationExist(login_identifier))
						{
							// For compatibility, if the new <application> does
							// not exist into the
							// xml configuration, use the old <application>
							login_identifier = "EverSuite_Servlet_Login";
						}

					}
					clsStaticData.tra.debug("=== login - via user_name");
					HashMap<String, Object> args = new HashMap<String, Object>();
					args.put(AttrName.USERCODE, sUserCode);
					args.put(AttrName.PASSWORD, sPassWord);
					args.put(AttrName.HTTPREQUEST, request);
					args.put(AttrName.HTTPRESPONSE, response);
					args.put(AttrName.HTTPAPPLMESSAGE, "EverSuite - Login");

					cbh = CallbackHandlerFactory.getInstance(login_identifier, args);

					// Load and initialize LoginModules
					LoginContext logincontext = new LoginContext(login_identifier, cbh);

					// Call the login() and commit() methods of all LoginModules
					// A FailedLoginException tells that authentication failed,
					// so an application could let the user retry a few times.
					// An other LoginException means an error occured somewhere.
					logincontext.login();

					// Get Subject
					Subject subject = logincontext.getSubject();

					// Do not allow more than max same users, will present a
					// template then deconnect
					// the older one
					CoreService.checkSameUserRestraints(sUserCode, CurrentESSession.get(), true);
					// Check core service restraints like maximum interactive
					// sessions, max date,
					// right es version...
					// But let the admin user pass through. A guest user means
					// "no user connection",
					// so let processing go on
					if (!clsStaticData.isAdmin(sUserCode))
					{
						CoreService.getInstance().checkLicenseRestraints();
					}

					// Check Maintenance mode
					CoreService.checkMaintenance(sUserCode, CurrentESSession.getRunMode(), false);

					// Add user session variable for the session id
					// CurrentESSession.setAttribute( AttrName.SESSIONID, );
					// Add user session variables from Subject's session
					// attributes
					CurrentESSession.addSubjectAttributesToSession(subject);
					// Add user and user's role information
					CurrentESSession.loadUserInfo(sUserCode);
					// Add user session variables from Sec_UserInfo parameter
					// new UserInfo().setUserInfo( request, response );
					setUserCookies(response, sUserCode, sPassWord);
					bIsConnected = true;

					long lEnd = System.currentTimeMillis();
					bamTools.logActionUser(bamActionsUser._cstUserCnx, bamTools.CONTEXT_LOGIN, login_identifier, sUserCode, null, String.valueOf(lEnd - lBegin), "1");
				} 
				catch (Exception e)
				{
					e.printStackTrace();
					bIsConnected = false;
				}
			}
		}
		return bIsConnected;
	}
*/
}
