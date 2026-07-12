package es.srv.core.app;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.security.Principal;
import java.security.cert.X509Certificate;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.jdom.Element;

import es.cls.core.CoreService;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.deploy.DeployManager;
import es.cls.core.security.UserInfo;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.template.Template;
import es.cls.core.tools.ESException;
import es.cls.core.tools.ESRightException;
import es.cls.license.LicenseSameUserException;
import es.srv.core.ESServlet;
import freemarker.template.SimpleHash;

/**
 * <br/>
 * $Revision: 1.19 $
 * <br/>
 * $Date: 2016/01/11 09:01:49 $
 */
public class start_preprod extends ESServlet {

    /**
     * Initialize global variables
     *
     * @exception ServletException
     *                An Exception object
     */
    
    /**
     * Constructor for the start object
     */
    public start_preprod() {
        try {
            jbInit();
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
    }

    public void init() throws ServletException {
        super.init();
    }

    /**
     * Process the HTTP Get request
     *
     * @param request
     *            The http request object
     * @param response
     *            The http response object
     * @exception ServletException
     *                An Exception object
     * @exception IOException
     *                An Exception object
     */
    public void doGet(HttpServletRequest request, HttpServletResponse response)
                                                                                throws ServletException,
                                                                                IOException {
        doPost(request, response);
    }

    /**
     * First servlet to open EverSuite session, if aleready log and cookie exist will redirect of
     * the user default template if not will show login page
     *
     * @param request
     *            The http request object
     *            <br/>
     *            No parameter
     * @param response
     *            The http response object
     * @exception ServletException
     *                An Exception object
     * @exception IOException
     *                An Exception object
     */
    public void doPost(HttpServletRequest request, HttpServletResponse response)
                                                                                 throws ServletException,
                                                                                 IOException {
        clsParams params = null;
        try {
            params = new clsParams(request, response, getServletContext());
            CurrentESSession.setAttribute("stylesheet", "default.css");

            if (params.checkTemplate() && params.initParams()) {

                boolean isDeployement = false;
                File file = new File(clsStaticData.getServerPath("deploy.xml"));
                if (file.exists()) {
                    DeployManager dm = new DeployManager(file, false);
                    if (!dm.isdeployed()) {
                        try {
                            CoreService.getInstance().checkUserRight(null,
                                                                     CoreService.Rights.Deploy.IMPORT);

                            File tplFile = dm.getDeployTemplate();
                            Template template = new Template(request, response);
                            template.load(tplFile);

                            params.setTemplate(template);

                            Element configuration = dm.getConfiguration();
                            template.xmlToFreeMarker(configuration,
                                                     configuration.getName(),
                                                     params.getFMRoot());
                            template.processByFM(params.getFMRoot(), params.getPrintWriter());
                            isDeployement = true;
                        }
                        catch (ESRightException e) {
                            clsStaticData.tra.error(e.getMessage(),e);
                        }
                    }
                }

                if (!isDeployement) {

                    // Test if user was anthenticated using a "Single Sign-On" way.
                    // If yes, just save a cookie and proceed as if the user was previously
                    // connected.
                    // Else proceed as usual
                    Principal ssoUserPr = request.getUserPrincipal();
                    
                    ///System.out.println("ssoUserPr\n\n -- "+ssoUserPr);
                    if (ssoUserPr != null) {
                        clsStaticData.tra.debug("=== start case 1: sso_user='" + ssoUserPr.getName() + "'");
                        setUserCookies(response, ssoUserPr.getName(), "");
                        response.sendRedirect("login");
                    }
                    else {
                        X509Certificate [] certs= (X509Certificate[]) request.getAttribute("javax.servlet.request.X509Certificate");
                        if ((certs != null) && (certs.length > 0)) {
                            clsStaticData.tra.debug("=== start case 4: cert_user='" + certs[0].getSubjectDN().getName() + "'");
                            doRedirect(params,
                                       "login",
                                       false,
                                       Template.isCSRFVerify() || Template.isRefererVerify());
                        }
                        else {
                            String cookieUser = getUserFromCookie(request);
                            request.getSession(true);
                            System.out.println("cookieUser: " + cookieUser);
                            if (request.getAttribute("usercode") != null)
                              cookieUser = (String)request.getAttribute("usercode"); 
                            System.out.println("request.getAttribute(\"usercode\"): " + request.getAttribute("usercode"));
                            String url = request.getRequestURL().toString();
                            System.out.println(cookieUser.length());
                            if (cookieUser.length() > 0) {
                                clsStaticData.tra.debug("=== start case 2: cookie_user='" + cookieUser + "'");
                                HttpSession newsession = request.getSession(true);
                                CurrentESSession.setAttribute("SessionId", newsession.getId());
                                CurrentESSession.loadUserInfo(cookieUser);
                                (new UserInfo()).setUserInfo(request, response);
                                response.sendRedirect("https://dms.takamoldemo.net/CTSC");

//                                response.sendRedirect("login");
                                try {
                                    deleteUserCookies(response);
                                    request.setAttribute("usercode", "");
                                }
                                catch (Exception e) {
                                    es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                                }
                            }
                            else {
                                clsStaticData.tra.debug("=== start case 3: ask usercode with default.htm");

                                // Delete all session variables
                                CurrentESSession.clearSessionVariables();
                                UserAPI userGuest = new UserAPI(clsStaticData.getGuestUserCode());
                                CurrentESSession.get().setAttribute("stylesheet",
                                                                    userGuest.getUser().getUserStyleSheet());
                                CurrentESSession.get().setAttribute("language",
                                                                    userGuest.getUser().getUserLanguage());
                                CurrentESSession.get().setAttribute("language1",
                                                                    userGuest.getUser().getUserLanguage());
                                RequestDispatcher dispatcher = request.getServletContext().getRequestDispatcher("/auth/sign_in");
                                dispatcher.forward((ServletRequest)request, (ServletResponse)response);

                                
//                                response.sendRedirect("https://sts.moe.gov.sa/adfs/ls/?wa=wsignout1.0");
                                
                                
                                Template tmpl = new Template(request, response);
                                tmpl.load("default");
                                params.setTemplate(tmpl);

                                // String str = tmpl.getText();
                                // String str = sd.getTemplate("default", request,
                                // getServletContext(), response);
                                PrintWriter out = params.getPrintWriter();
                                // out.println(str);
                                SimpleHash sh = new SimpleHash();
                                String errorMsg = params.getRequestParam("ErrorMessage", "");
                                if (errorMsg.length() > 0) {
                                    sh.put("ErrorMessage", errorMsg);
                                }
                                tmpl.processByFM(sh, out);
                            }
                        }
                    }
                }
            }
        }
        catch (RuntimeException r) {
            Throwable e = r.getCause();
            if (!(e instanceof LicenseSameUserException)) {
                if (e instanceof ESException) {
                    showMessage(params,
                                ((ESException) e).getMsgCode(),
                                ((ESException) e).getMsgArgs());
                }
                else if (e instanceof Exception) {
                    showMessage(params, (Exception) e);
                }
            }
        }
        catch (Exception e) {
            showMessage(params, e);
        }
        finally {
            clsParams.close(params);
        }
    }


    /**
     * Description of the Method
     *
     * @exception Exception
     *                Description of the Exception
     */
    private void jbInit() throws Exception {
    }
}
