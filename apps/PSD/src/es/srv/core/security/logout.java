package es.srv.core.security;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import es.cls.core.clsParams;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.session.ESSessionHttp;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.template.Template;
import es.cls.core.tools.ESException;
import es.cls.core.tools.StringUtil;
import es.srv.core.ESServlet;

/**
 * <br/>
 * $Revision: 1.7.2.1 $
 * <br/>
 * $Date: 2016/01/29 14:57:36 $
 */
public class logout extends ESServlet {

    private static final String PARAM_REDIRECT = "redirect";

    /**
     * Process the HTTP Post request
     *
     * invalidate current Http Session
     *
     * @param request
     *            The http request object
     *            <ul>
     *            <li>redirect : Simple redirect</li>
     *            </ul>
     * @param response
     *            The http response object
     *
     *            <br/>
     *            Show a template which a result message
     *
     * @exception ServletException
     *                An Exception object
     * @exception IOException
     *                An Exception object
     */
    public void doPost(HttpServletRequest request, HttpServletResponse response)
                                                                                 throws ServletException,
                                                                                 IOException {

        clsParams params = new clsParams(request, response, getServletContext());
        // msg.setRespObj(response);
        if (params.checkTemplate() && params.initParams() && params.checkParams()) {

            UserAPI user;
            try {
                user = new UserAPI(CurrentESSession.getUserCode());
                user.clearThisCache();
            }
            catch (ESException e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            try {
            	CurrentESSession.clearSessionVariables();
                ESSession ess = CurrentESSession.get();
                if (ess != null) {
                    if (ess instanceof ESSessionHttp) {
                        ((ESSessionHttp) ess).invalidate();
                    }
                }
                
                
            }
            catch (Exception e) {
                e.printStackTrace();
            }
            System.out.println("----Logout----");
            eraseCookies(request, response);
            
            String cookieUser = getUserFromCookie(request);
            if (cookieUser.length() > 0) {
                try {
                    deleteUserCookies(response);
                }
                catch (Exception e) {
                    es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                }
            }
            
            sendRedirect(params, request.getParameter(PARAM_REDIRECT));

         //  response.sendRedirect("https://sso.ub.edu.sa/cas/logout");
        }
        params.close();
    }

    private void eraseCookies(HttpServletRequest req, HttpServletResponse resp) {
        boolean bFind = true;
        Pattern pgwt = null;
        String exclude = getServletConfig().getInitParameter("CookieEraseRegexFind");
        String cookieeraseregex = getServletConfig().getInitParameter("CookieEraseRegexValue");
        if (cookieeraseregex != null && !cookieeraseregex.isEmpty() && exclude != null && !exclude.isEmpty()) {
            pgwt = Pattern.compile(cookieeraseregex,Pattern.CASE_INSENSITIVE);
            bFind = exclude.equalsIgnoreCase(String.valueOf(true));
        }
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (int i = 0; i < cookies.length; i++) {
                if (pgwt != null) {
                    Matcher mgwt = pgwt.matcher(cookies[i].getName());
                    if (mgwt.find()) {
                        if (bFind) {
                            cookies[i].setMaxAge(0);
                            resp.addCookie(cookies[i]);
                        }
                    }
                    else {
                        if (!bFind) {
                            cookies[i].setMaxAge(0);
                            resp.addCookie(cookies[i]);
                        }
                    }
                }
                else {
                    cookies[i].setMaxAge(0);
                    resp.addCookie(cookies[i]);
                }
            }
        }
    }

    /**
     * In a first time execute the 'strRedirectName' parameter. If it is not use,
     * send a Message with the 'strMessageCode' Code.
     *
     * @param params
     *            The current params
     * @param strRedirect
     *            The redirect url
     *
     * @return true if OK false in others cases
     */
    private boolean sendRedirect(clsParams params, String strRedirect) {
        boolean bRet = false;

        try {
            StringUtil stru = new StringUtil();

            strRedirect = stru.replace(strRedirect, ";", "&");

            doRedirect(params,
                       strRedirect,
                       true,
                       Template.isCSRFVerify() || Template.isRefererVerify());

            bRet = true;
        }
        catch (Exception e) {
            showMessage(params, e);
        }

        return bRet;
    }
}