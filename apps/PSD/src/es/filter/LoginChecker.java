package es.filter;

import java.io.IOException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRegistration;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.bam.bamTools;
import es.cls.bam.actions.BamActionsSecurity;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.security.AppletsSecurity;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.template.Template;
import es.cls.core.token.Token;
import es.cls.core.token.TokenFactory;
import es.cls.core.tools.ESException;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.services.IHMService;

/**
 * <br/>$Revision: 1.49.2.1 $
 * <br/>$Date: 2016/02/16 15:09:45 $
 */
public class LoginChecker implements Filter {

    private String             checkUser;
    private String             loginURL;
    private String             statusaccessdenied;
    private String             refererregex;
    private String             csrfid;
    private String             redirectregex;
    private String             headersregex;

    /*
     * (non-Javadoc)
     * 
     * @see javax.servlet.Filter#init(javax.servlet.FilterConfig)
     */
    public void init(FilterConfig config) throws ServletException {
        this.checkUser          = config.getInitParameter("checkUser");
        this.loginURL           = config.getInitParameter("loginURL");
        this.statusaccessdenied = config.getInitParameter("statusaccessdenied");
        this.refererregex       = config.getInitParameter("RefererRegex");
        this.csrfid             = config.getInitParameter("CSRFId");
        this.redirectregex      = config.getInitParameter("RedirectRegex");
        this.headersregex       = config.getInitParameter("HeadersRegex");
    }

    /*
     * 
     * 
     * @see javax.servlet.Filter#doFilter(javax.servlet.ServletRequest,
     *      javax.servlet.ServletResponse, javax.servlet.FilterChain)
     */
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain) throws IOException, ServletException {
        try {
            HttpServletRequest request = (HttpServletRequest) req;
            HttpServletResponse response = (HttpServletResponse) resp;

            // Verify that HTTP headers in requests contain only printable ASCII characters.
            if (this.headersregex != null && !this.headersregex.isEmpty()) {
                Enumeration<String> enumReqHeaders = request.getHeaderNames();
                while (enumReqHeaders.hasMoreElements()) {
                    String reqHeaderName = enumReqHeaders.nextElement();
                    String reqHeaderValue = request.getHeader(reqHeaderName);
                    if (!reqHeaderValue.matches(this.headersregex)) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN);
                        throw new ESException(reqHeaderName + " = " + reqHeaderValue+" ("+request.getServletPath()+request.getQueryString()+")", null);
                    }
                }
            }

            //Get headers from IHM parameter AddToHeaders
            HashMap<String, String> htParamHeaders = IHMService.getInstance().getResponseHeaders();
            Set<String> setKeys = htParamHeaders.keySet();
            for (Iterator<String> iterator = setKeys.iterator(); iterator.hasNext();) {
                String name = iterator.next();
                String value = htParamHeaders.get(name);
                response.setHeader(name, value);
            }
            String path = request.getServletPath();
            if (!path.endsWith(".js") && !path.endsWith(".css") && !path.endsWith(".gif") && !path.endsWith(".jpg") && !path.endsWith(".png")) {
                String sEncoding = request.getCharacterEncoding();
                if (sEncoding == null || sEncoding.length() == 0) {
                    sEncoding = clsStaticData.getDefaultEncoding();
                }
                response.setCharacterEncoding(sEncoding);
            }
            
            String docId = req.getParameter("DocumentId");
			
			boolean canAccess = true;
			String user = null;
            HttpSession session = request.getSession(false);
            if (session != null) {
                user = (String) session.getAttribute( CurrentESSession.USERCODEID );
            }
//			if(docId != null && !docId.equalsIgnoreCase("0") && user != null)
//			{
////				canAccess = checkUserPermissionOnDocument(docId, user);
//			}
			if(canAccess)
			{
				if ( this.checkUser != null && this.checkUser.equalsIgnoreCase("true")&& this.loginURL != null
	                    && !request.getServletPath().startsWith("/start")
	                    && !request.getServletPath().startsWith("/login")
	                    && !request.getServletPath().startsWith("/Templates")
//	                    && !(request.getServletPath().startsWith("/services")) 
	                    && !request.getServletPath().startsWith("/index.html")
	                    && !request.getServletPath().startsWith("/CTSIPADUtilities")
	                    && !request.getServletPath().startsWith("/rest")
	                    && !request.getServletPath().startsWith("/tmp")
//	                    && !request.getServletPath().startsWith("/DMSService")
//	                    && !request.getServletPath().startsWith("/YesserService")
	                    && !request.getServletPath().startsWith("/dms/grp")
	                    && !request.getServletPath().startsWith("/apps/ipdaCts")
//	                    && !request.getServletPath().startsWith("/DMSService")
	                    && !request.getServletPath().startsWith("/AnnotationsServlet")
	                    && !request.getServletPath().startsWith("/saml") 
//	                    && !request.getServletPath().startsWith("/AgencyInboundServices")
	                    && !request.getServletPath().startsWith("/favicon.ico")
	                    && !request.getServletPath().startsWith("/auth/redirect") 
	                    && !request.getServletPath().startsWith("/auth/sign_in")
	                    && !new AppletsSecurity().contains(request.getServletPath())) {

	                 
	                String sUserToken = null;
	                if (user == null) {
	                    try {
	                        String encodedToken = req.getParameter( "user_token" );
	                        if (encodedToken != null) {
	                            Token token = TokenFactory.fromString( encodedToken );
	                            sUserToken = token.getUsercode();
	                            if (sUserToken.equals(clsStaticData.getGuestUserCode())) {
	                                sUserToken = null;
	                            }
	                        }
	                    } catch (Exception e) {
	                        sUserToken = null;
	                        clsStaticData.tra.error(e.getMessage(), e);
	                    }
	                }

	                if (sUserToken == null) {
	                    if (session == null || user == null || user.equals(clsStaticData.getGuestUserCode())) {
	                        if (this.statusaccessdenied!=null && this.statusaccessdenied.equals("true")) {
	                            clsStaticData.tra.debug("ServletPath : " + request.getServletPath());
	                            clsStaticData.tra.debug("QueryString : " + request.getQueryString());
	                            clsStaticData.tra.debug("Referer     : " + String.valueOf(request.getHeader("Referer")));
	                            try {
	                                if (session != null) {
	                                    session.invalidate();
	                                }
	                            } catch (Exception e) {
	                                clsStaticData.tra.error(e.getMessage(), e);
	                            }
	                            response.sendError(HttpServletResponse.SC_FORBIDDEN);
	                        }
	                        else {
	                            if (session != null) {
	                                String servlet = request.getServletPath().substring(1);
	                                String queryString = request.getQueryString();
	                                String url = servlet;
	                                if (queryString != null && queryString.length() > 0) {
	                                    url += "?" + queryString;
	                                    session.setAttribute("before-login-url", url);
	                                }
	                            }
	                            response.sendRedirect(this.loginURL);
	                        }
	                    } else {
	                        if ((this.refererregex!=null && this.refererregex.length() > 0) || (this.csrfid!=null && this.csrfid.equals(String.valueOf(true)))) {
	                            boolean bResReferer = true;
	                            boolean bResCSRF = true;
	                            StringBuffer sb = new StringBuffer();
	                            sb.append("ServletPath : " + request.getServletPath() + " + ");
	                            sb.append("QueryString : " + request.getQueryString() + "\n");
	                            if (this.refererregex!=null && this.refererregex.length() > 0) {
	                                bResReferer = checkReferer(request, sb);
	                            }
	                            if (this.csrfid!=null && this.csrfid.equals(String.valueOf(true))) {
	                                bResCSRF = checkCSRFId(request, sb);
	                            }
	                            if (bResReferer && bResCSRF) {
	                                if (this.redirectregex!=null && this.redirectregex.length() > 0) {
	                                    Pattern pgwt = Pattern.compile(this.redirectregex,Pattern.CASE_INSENSITIVE);
	                                    Matcher mgwt = pgwt.matcher(request.getServletPath());
	                                    if (mgwt.find()) {
	                                        String sForward = request.getContextPath()+"/ShowPage?UseFM=yes&Template="+request.getServletPath();
	                                        if (request.getQueryString() != null && request.getQueryString().length() > 0) {
	                                            sForward+="&"+request.getQueryString();
	                                        }
	                                        response.sendRedirect(sForward);
//	                                        String sForward = "/ShowPage?UseFM=yes&Template="+request.getServletPath();
//	                                        RequestDispatcher rd = request.getRequestDispatcher(sForward);
//	                                        rd.forward(request, response);
	                                    }
	                                    else {
	                                        chain.doFilter(req, resp);
	                                    }
	                                }
	                                else {
	                                    chain.doFilter(req, resp);
	                                }
	                            }
	                            else {
	                                boolean tocheck = false;
	                                Pattern pgwt = Pattern.compile("\\.gif$|\\.png$|\\.css|\\.ico$",Pattern.CASE_INSENSITIVE);
	                                Matcher mgwt = pgwt.matcher(request.getServletPath());
	                                if (mgwt.find()) {
	                                    tocheck = false;
	                                }
	                                else {
	                                    //check if there is a servlet mapping
	                                    for (ServletRegistration sr : req.getServletContext().getServletRegistrations().values()) {
	                                        if (sr.getMappings().contains(request.getServletPath())) {
	                                            tocheck = true;
	                                            break;
	                                        }
	                                    }
	                                }
	                                if (!bResReferer || (!bResCSRF && tocheck)) {
	                                    if (tocheck) { // invalidate the session
	                                        clsStaticData.tra.debug(sb);
	                                        try {
	                                            if (session != null) {
	                                                if (!bResCSRF) {
	                                                    bamTools.logActionSecurity(BamActionsSecurity.SEC_CSRF, request.getServletPath(), request.getQueryString(), String.valueOf(HttpServletResponse.SC_FORBIDDEN));
	                                                }
	                                                if (!bResReferer) {
	                                                    bamTools.logActionSecurity(BamActionsSecurity.SEC_REFER, request.getServletPath(), request.getQueryString(), String.valueOf(HttpServletResponse.SC_FORBIDDEN));
	                                                }
	                                                session.invalidate();
	                                            }
	                                        } catch (Exception e) {
	                                            clsStaticData.tra.error(e.getMessage(), e);
	                                        }
	                                    }
	                                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
	                                }
	                                else {
	                                    chain.doFilter(req, resp);
	                                }
	                            }
	                        }
	                        else {
	                            chain.doFilter(req, resp);
	                        }
	                    }
	                } else {
	                    chain.doFilter(req, resp);
	                }
	            } else {
	                if (this.refererregex!=null && this.refererregex.length() > 0) {
	                    Template.setRefererVerify(true);
	                }
	                if (this.csrfid!=null && this.csrfid.equals(String.valueOf(true))) {
	                    Template.setCSRFVerify(true);
	                }
	                
	                chain.doFilter(req, resp);
	            }
			}
            
            for (Iterator<String> iterator = setKeys.iterator(); iterator.hasNext();) {
                String name = iterator.next();
                String value = htParamHeaders.get(name);
                response.setHeader(name, value);
            }
            // Verify that HTTP headers in responses contain only printable ASCII characters.
            if (this.headersregex != null && !this.headersregex.isEmpty()) {
                Collection<String> collRespHeaders = response.getHeaderNames();
                Iterator<String> itRespHeaders = collRespHeaders.iterator();
                while (itRespHeaders.hasNext()) {
                    String respHeaderName = itRespHeaders.next();
                    String respHeaderValue = response.getHeader(respHeaderName);
                    if (!respHeaderValue.matches(this.headersregex)) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN);
                        throw new ESException(respHeaderName + " = " + respHeaderValue+" ("+request.getServletPath()+request.getQueryString()+")", null);
                    }
                }
            }
        } catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }
    }

    private boolean checkReferer(HttpServletRequest request, StringBuffer sb) {
        boolean bReturn = false;
        Template.setRefererVerify(true);
        Object refererObj = request.getHeader("Referer");
        String refererValue = "";
        boolean refererok = false;
        if (refererObj != null) {
            refererValue=refererObj.toString();
            if (Pattern.compile( this.refererregex, Pattern.CASE_INSENSITIVE ).matcher( refererValue ).find()) {
                refererok=true;
            }
        }
        if (!refererok) {
            sb.append("Referer     : " + refererValue + "\n");
            String sCSRFIdParam = request.getParameter("CSRFReferer");
            String sCSRFIdAttr = CurrentESSession.getCSRFId( request.getSession(false) );
            if (sCSRFIdParam != null && sCSRFIdParam.equals(sCSRFIdAttr)) {
                bReturn = true;
            } else {
                bReturn = false;
            }
        }
        else {
            bReturn = true;
        }
        return bReturn;
        //return true;
    }
    private boolean checkCSRFId(HttpServletRequest request, StringBuffer sb) {
        boolean bReturn = false;
        if(1==1)
        	return true;
        Template.setCSRFVerify(true);
        String sCSRFIdAttr = CurrentESSession.getCSRFId( request.getSession(false) );

        String sCSRFIdParam = request.getHeader("X-CSRF-Token");
        if (sCSRFIdParam == null || sCSRFIdParam.length() == 0) {
            sCSRFIdParam = request.getParameter("CSRFId");
        }
        if (sCSRFIdParam != null) {
            String[] split = sCSRFIdParam.split(",");
            if (split != null && split.length > 0) {
                sCSRFIdParam  = split[0].trim();
            }
        }

        if (sCSRFIdParam != null && sCSRFIdParam.equals(sCSRFIdAttr)) {
            bReturn = true;
        }
        else {
            sb.append("CSRFId      : " + sCSRFIdParam + "\n");
            bReturn = false;
        }
        return bReturn;
        //return true;
    }
    /*
     * (non-Javadoc)
     * 
     * @see javax.servlet.Filter#destroy()
     */
    public void destroy() {
    }
    
   

}