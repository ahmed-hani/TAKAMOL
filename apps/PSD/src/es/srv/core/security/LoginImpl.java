package es.srv.core.security;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.SocketException;
import java.util.concurrent.BlockingQueue;

import javax.security.auth.Subject;
import javax.security.auth.callback.Callback;
import javax.security.auth.callback.NameCallback;
import javax.security.auth.callback.PasswordCallback;
import javax.security.auth.callback.UnsupportedCallbackException;
import javax.security.auth.login.FailedLoginException;
import javax.security.auth.login.LoginException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.jdom.Document;
import org.jdom.Element;
import org.jdom.output.XMLOutputter;

import ects.srv.audit.Audit;
import es.cls.bam.bamTools;
import es.cls.core.CoreService;
import es.cls.core.Maintenance;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.container.MessageContainer;
import es.cls.core.security.UserInfo;
import es.cls.core.security.login.FailedLoginCheker;
import es.cls.core.security.login.IdentityRouter;
import es.cls.core.security.login.LoginGlobals;
import es.cls.core.security.login.PrincipalUserCode;
import es.cls.core.security.login.callback.CallbackHandlerFactory;
import es.cls.core.security.login.callback.CallbackHandlerImpl;
import es.cls.core.security.login.replace.LoginContext;
import es.cls.core.security.password.PassTransforms;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.Menu;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.template.Template;
import es.cls.core.tools.ESException;
import es.cls.core.tools.HashMapES;
import es.cls.core.tools.StringUtil;
import es.cls.core.tools.xml.clsJDOM;
import es.cls.core.url.Url;
import es.cls.license.LicenseSameUserException;
import es.srv.core.ESServlet;
import freemarker.template.SimpleHash;










abstract class LoginImpl
  extends ESServlet
{
  private static final String TAG_ERRORMESSAGE = "ErrorMessage";
  private static final int RESULTMODE_HTML = 1;
  private static final int RESULTMODE_XML = 2;
  
  LoginImpl() {}
  
  abstract IdentityRouter callback_getIdentityRouter(HttpServletRequest paramHttpServletRequest, clsParams paramClsParams);
  
  public void init()
    throws ServletException
  {
    super.init();
  }
  






  public final void doPost(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException
  {
	  System.out.println("---------------------------------------------------------------------------------------");
    long lBegin = System.currentTimeMillis();
    boolean isAuthenticated = false;
    boolean doInvalidate = true;
    



    if (request.getSession(false) != null) {
      request.getSession().invalidate();
    }
    

    String eversuiteUser = "";
    
    IdentityRouter router = null;
    clsParams params = null;
    try {
      params = new clsParams(request, response, getServletContext());
      params.initParams();
      

      CurrentESSession.clearSessionVariables();
      

      int resultmode = params.getRequestParam("XMLResult", "false").equalsIgnoreCase("true") ? 2 : 1;
      


      router = callback_getIdentityRouter(request, params);
      if (router.getIdentitySource() == 0) {
        throw new FailedLoginException("Cannot find a route to retreive user identity");
      }
      
      CallbackHandlerImpl cbh = null;
      


      try
      {
        HashMapES<String, Object> args = new HashMapES();
        args.put("usercode", router.getUserCodeToAuthenticate());
        args.put("password", router.getPasswordToAuthenticate());
        args.put("authcode", router.getAuthCodeToAuthenticate());
        args.put("HTTPRequest", request);
        args.put("HTTPResponse", response);
        args.put("HTTPApplMessage", "EverSuite - Login");
        cbh = CallbackHandlerFactory.getInstance(router.getLoginConfigApplication(), args);
        

        LoginContext logincontext = new LoginContext(router.getLoginConfigApplication(), cbh);
        




        logincontext.login();
        

        String nextphase = logincontext.getStateAndRemove("es.cls.core.security.login.NextPhaseURL");
        boolean nexturl = false;
        String strRedirect; if (nextphase != null) {
          nexturl = true;
          



          isAuthenticated = true;
          

          HttpSession newsession = request.getSession(true);
          

          String uniqueid = LoginGlobals.addObject("LoginInProgress");
          newsession.setAttribute("es.cls.core.security.login.UniqueId", uniqueid);
          

          saveCookies(response, router, cbh);
          

           strRedirect = nextphase;
          

          doInvalidate = false;


        }
        else
        {

          Subject subject = logincontext.getSubject();
          
          Object[] ucps = subject.getPrincipals(PrincipalUserCode.class).toArray();
          PrincipalUserCode userPrincipal = (PrincipalUserCode)ucps[0];
          eversuiteUser = userPrincipal.getName();
          /// System.out.println("\n\n user SSSSSS");
          


          CoreService.checkSameUserRestraints(eversuiteUser, CurrentESSession.get(), router.isLoginEnforced());
          

          if ((!clsStaticData.isAdmin(eversuiteUser)) && (!clsStaticData.getGuestUserCode().equalsIgnoreCase(eversuiteUser))) {
            //CoreService.getInstance().checkLicenseRestraints();
          }
          

          //CoreService.checkMaintenance(eversuiteUser, CurrentESSession.getRunMode(), router.isMaintenanceEnforced());
          

          HttpSession newsession = request.getSession(true);
          

          CurrentESSession.setAttribute("SessionId", newsession.getId());
          
          CurrentESSession.addSubjectAttributesToSession(subject);
          
          CurrentESSession.loadUserInfo(eversuiteUser);
          
          new UserInfo().setUserInfo(request, response);
          
          isAuthenticated = true;
          


          saveCookies(response, router, cbh);
          

          strRedirect = getRedirect(params);
          

          long lEnd = System.currentTimeMillis();
          if (eversuiteUser.length() > 0) {
            //bamTools.logActionUser("USERCNX", router.getIdentitySourceString(), router.getUserCodeToAuthenticate(), eversuiteUser, null, String.valueOf(lEnd - lBegin), "1");
          }
          



          doInvalidate = false;
        }
        


        if (resultmode == 2) {
          writeXMLInfo(params);


        }
        else if (!strRedirect.equalsIgnoreCase("none")) {
          strRedirect = response.encodeRedirectURL(strRedirect);
//          strRedirect = "https://aamali-stg.moe.gov.sa/MOE/CTSC";
//          System.out.println("Mileddddd");
          String referrer = request.getHeader("Referer");
//          response.setHeader("Referer", "https://aamaliapp-stg.moe.gov.sa/MOE/CTSC");
          if ((referrer != null) && (request.isSecure())) {
        	  response.setHeader("Referer", referrer);
          }
          //m3amer -- add login audit
			String ip = request.getRemoteAddr();
			String machineName = request.getRemoteHost();
			BlockingQueue<Audit> queue = (BlockingQueue<Audit>) request.getServletContext().getAttribute("auditQueue");
			queue.put(Audit.getAudit(null, null, "LOGIN", CurrentESSession.getAttributeString("usercode", ""), CurrentESSession.getAttributeString("userkey", ""), CurrentESSession.getAttributeString("role", "") , "SessionId : " + CurrentESSession.getAttributeString("SessionId", "") , ip , machineName));
			
          doRedirect(params,strRedirect , false, (Template.isCSRFVerify()) || (Template.isRefererVerify()) || (nexturl));
        }
        
      }
      finally
      {
        if ((!isAuthenticated) || (doInvalidate)) {
          deleteUserCookies(response);
          if (!isAuthenticated) {
            clsStaticData.tra.debug("*** login failed for user='" + (router == null ? "-error-" : router.getUserCodeToAuthenticate()) + "'");
            if (cbh != null) {
              cbh.authenticationFailed();
            }
          }
        }
      }
    } catch (SocketException e) {
      HttpSession s;
      clsStaticData.tra.debug(e);
    }
    catch (FailedLoginException e) {
        //response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
      // showError(params,"AuthenticationFailed");
        String userToAuthenticate = (router == null) ? null : router.getUserCodeToAuthenticate();
        if (userToAuthenticate != null && userToAuthenticate.length() > 0) {
            long lEnd = System.currentTimeMillis();

            //build a login checker
            FailedLoginCheker loginchecker = new FailedLoginCheker();
            //add logs
            loginchecker.addLoginFailed( bamTools.CONTEXT_LOGIN, (router==null)?"":router.getIdentitySourceString(), userToAuthenticate, lEnd - lBegin );
        }
        es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
    	try {
        Template tmpl = new Template( "default.htm" );
        PrintWriter out = params.getPrintWriter();
        SimpleHash sh = new SimpleHash();
        sh.put( "NotAuth", "1" );
        sh.put( "UserCode", eversuiteUser );
        sh.put( "ErrorMessage", "The user name or password is wrong" );
        tmpl.processByFM( sh, out );
        /*params.getMessage().showMessage("The user name or password is wrong", 1, true);*/
        String errTxt = clsStaticData.transKeyWord("wrongCredentials", "AR");
        out.append("<div id='errorMSG' class='err text-center'><div class='errdiv'><h3 style='color: red;'>"+errTxt+"</h3></div></div>");
    	 }
        catch (Exception e1) {
            es.cls.core.clsStaticData.tra.error(e1.getMessage(),e1);
        }

    }
    catch (LicenseSameUserException e) {
      try {
        HttpSession s;
        Template tmpl = new Template("default.htm");
        PrintWriter out = params.getPrintWriter();
        SimpleHash sh = new SimpleHash();
        sh.put("ForceLogin", "true");
        sh.put("UserCode", eversuiteUser);
        sh.put("ErrorMessage", e.getMessage());
        tmpl.processByFM(sh, out);
      }
      catch (Exception e1) {
        clsStaticData.tra.error(e1.getMessage(), e1);
      }
    } catch (Maintenance.MaintenanceException e) {
      try {
        HttpSession s;
        if (e.getMsgCode().equals("MaintenanceForce")) {
          Template tmpl = new Template("default.htm");
          PrintWriter out = params.getPrintWriter();
          SimpleHash sh = new SimpleHash();
          sh.put("ForceMaintenance", "true");
          sh.put("UserCode", eversuiteUser);
          sh.put("ErrorMessage", e.getMessage());
          tmpl.processByFM(sh, out);
        }
        else {
          clsStaticData.tra.error(e.getMessage(), e);
          response.setIntHeader("Retry-After", 3600);
          response.sendError(503);
        }
      }
      catch (Exception e1) {
        clsStaticData.tra.error(e1.getMessage(), e1);
      }
    }
    catch (RuntimeException r) {
      HttpSession s;
      Throwable e = r.getCause();
      if (!(e instanceof LicenseSameUserException)) {
        if ((e instanceof ESException)) {
          params.getMessage().showMessage(((ESException)e).getMsgCode(), ((ESException)e).getMsgArgs(), true);
        }
        else if ((e instanceof Exception)) {
          params.getMessage().showMessage((Exception)e, true);
        }
      }
    } catch (ESException e) {
      HttpSession s;
      params.getMessage().showMessage(e.getMsgCode(), e.getMsgArgs(), true);
    } catch (LoginException e) {
      HttpSession s;
      clsStaticData.tra.error(e.getMessage(), e);
      String sMsg = e.getMessage();
      if (sMsg == null) {
        sMsg = e.getStackTrace()[0].toString();
      }
      showError(params, sMsg);
    } catch (Exception e) {
      HttpSession s;
      params.getMessage().showMessage(e, true);
    } finally {
      HttpSession s;
      clsParams.close(params);
      if ((!isAuthenticated) || (doInvalidate))
      {
         s = request.getSession(false);
        if (s != null) {
          s.invalidate();
        }
      }
    }
  }
  
  private void saveCookies(HttpServletResponse response, IdentityRouter router, CallbackHandlerImpl cbh) throws IOException, UnsupportedCallbackException, Exception
  {
    if (router.mustSaveCookies())
    {
      String authUser = router.getUserCodeToAuthenticate();
      String authPwd = router.getPasswordToAuthenticate();
      if ((authUser == null) || (authUser.length() == 0))
      {


        NameCallback cbName = new NameCallback("UserName");
        PasswordCallback cbPswd = new PasswordCallback("Password", false);
        Callback[] callbacks = { cbName, cbPswd };
        cbh.handle(callbacks);
        
        authUser = cbName.getName();
        authPwd = new String(cbPswd.getPassword());
      }
      setUserCookies(response, authUser, authPwd);
    }
  }
  
  private String getRedirect(clsParams params) throws ESException {
    String strRedirect = params.getRequestParam("redirect", "");
    
    if (strRedirect.length() == 0) {
      String beforeLoginUrl = CurrentESSession.getAttributeString("before-login-url", "");
      if (beforeLoginUrl.length() > 0) {
        strRedirect = beforeLoginUrl;
        CurrentESSession.removeAttribute("before-login-url");
      }
      else
      {
        Menu menu = new Menu();
        String strMenu = CurrentESSession.getAttribute("firstmenu").toString();
        if ((strMenu == null) || (strMenu.length() == 0))
        {
          strMenu = "default";
        }
        String strAction = menu.getFieldValue(strMenu, "ACTION");
        if (strAction.equals("")) 
        {
          Object[] msgArgs = { strMenu };
          throw new ESException("EmptyActionField", msgArgs);
        }
        if (!strAction.toLowerCase().startsWith("url:")) {
          Object[] msgArgs = { strMenu };
          throw new ESException("ActionMustBeURL", msgArgs);
        }
        String sUserCode = CurrentESSession.getUserCode();
        UserAPI userAPI = new UserAPI(sUserCode);
        String homePage = userAPI.getUser().getUserHomePage();
        
        if ((homePage == null) || (homePage.length() == 0) || (homePage.equals("confPassword"))) {
          Url url = new Url("confPassword");
          url.setParameter("redirect", strAction.substring(4).replace('&', ';'));
          strRedirect = url.toString();
        }
        else
        {
          strRedirect = strAction.substring(4);
        }
        if (strAction.length() > 4) {
          CurrentESSession.setAttribute("firstmenuurl", strAction.substring(4));
        }
        else {
          CurrentESSession.setAttribute("firstmenuurl", "");
        }
        
        Template tmpl = new Template();
        


        strRedirect = tmpl.fillParams(strRedirect);
        try
        {
          strRedirect = tmpl.fillParamsSession(strRedirect);
        }
        catch (Exception e) {
          clsStaticData.tra.error(e.getMessage(), e);
        }
      }
    }
    else {
      int idxContextParams = strRedirect.indexOf("ContextParams");
      if (idxContextParams > 0)
      {
        String before = strRedirect.substring(0, idxContextParams);
        before = before.replace(';', '&');
        strRedirect = before + strRedirect.substring(idxContextParams);
      }
      else {
        strRedirect = strRedirect.replace(';', '&');
      }
    }
    
    return strRedirect;
  }
  
  private void showError(clsParams params, String msg) { String template = params.getRequestParam("Template", "");
    try {
      if (template.length() == 0) {
        params.getMessage().showMessage(msg, 1, true);
      }
      else {
        params.setTemplate(template);
        
        String strError = "";
        Template tmpl = new Template(template);
        PrintWriter out = params.getPrintWriter();
        SimpleHash sh = new SimpleHash();
        String strUlng = CurrentESSession.getPreferedUserLanguage();
        MessageContainer.Message m = clsStaticData._serviceManager.getMessage(msg, strUlng);
        if (m != null) {
          strError = m.getText();
        } else {
          strError = msg;
        }
        sh.put("ErrorMessage", strError);
        tmpl.processByFM(sh, out);
      }
    }
    catch (Exception e) {
      params.getMessage().showMessage(msg, 1, true);
      params.getMessage().showMessage(e, true);
      clsStaticData.tra.error(e.getMessage(), e);
    }
  }
  
  private void writeXMLInfo(clsParams params) throws Exception
  {
    Element eltRoot = new Element("LoginResult");
    Document doc = new Document(eltRoot);
    

    Element eltSessioninfo = clsJDOM.addContent(eltRoot, "SessionInfo");
    
    String csrfid = params.getSessionValue("CSRFId", "");
    

    String encrypted = (String)new PassTransforms("S2B.UTF-8;AES.0;B2S.Hex").applyTo(new StringUtil().reverse(csrfid));
    params.getRespObj().setHeader("LoginCounter", encrypted);
    
    clsJDOM.addContent(eltSessioninfo, "Counter", "true");
    

    String dcharset = CurrentESSession.getEncoding();
    XMLOutputter outputter = clsJDOM.getXMLOutPutter("   ", true, dcharset);
    String xml = outputter.outputString(doc);
    params.getPrintWriter().println(xml);
  }
}