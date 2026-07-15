package es.cls.core;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Priority;
import org.apache.tools.ant.filters.StringInputStream;
import org.xml.sax.InputSource;
import es.cls.bam.bamTools;
import es.cls.bam.actions.BamActionsSecurity;
import es.cls.core.Maintenance.MaintenanceException;
import es.cls.core.db.DBConnectionManager;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.Filter;
import es.cls.core.db.TableDesc;
import es.cls.core.fs.FileUtil;
import es.cls.core.io.BufferedReaderExt;
import es.cls.core.security.Policy;
import es.cls.core.security.check.Check;
import es.cls.core.security.login.IdentityRouter;
import es.cls.core.security.login.IdentityRouterImpl;
import es.cls.core.security.login.LoginGlobals;
import es.cls.core.security.right.Actor;
import es.cls.core.security.right.RelationalRightManager;
import es.cls.core.security.right.RightItem;
import es.cls.core.security.right.RightManager;
import es.cls.core.service.Service;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.template.LoadForm;
import es.cls.core.template.Template;
import es.cls.core.tools.ESBadParameterException;
import es.cls.core.tools.ESException;
import es.cls.core.tools.ESRightException;
import es.cls.core.tools.ESThreadLocal;
import es.cls.core.tools.HashtableES;
import es.cls.core.tools.MimeUtil;
import es.cls.core.tools.MiscTool;
import es.cls.core.tools.MultiValue;
import es.cls.core.tools.xml.XMLUtil;
import es.cls.doc.ESDocRevision.AuthorizedExtensions;
import es.cls.license.LicenseException;
import es.cls.pool.TmpFile;
import es.cls.services.IHMService;
import es.cls.uri.URISolver;
import freemarker.template.SimpleHash;
import freemarker.template.TemplateModel;
import http.utils.multipartrequest.MultipartRequest;
import http.utils.multipartrequest.ServletMultipartRequest;


/**
 * Cette classe sert à regrouper des variables,
 * des objets et des méthodes qui sont communs à toutes les servlets. Elle doit
 * être appelée au début de la méthode doGet ou doPost, et c'est elle qui fait
 * la lecture des paramètres et les vérifications nécessaires<br/> 
 *
 *  <br/>$Revision: 1.155.2.3 $
 *  <br/>$Date: 2016/04/01 15:39:38 $
 */
public class clsParams {

    public final static String           CONTENT_TYPE_HTML = MimeUtil.TEXT_HTML + "; charset=";
    private static final String UTF8BOM = "\ufeff";

    private Exception                    clsParamsException = null;
    private String                       strContentType;
    private String                       strContentDisposition;
    private String                       strCharSet        = "";
    private PrintWriter                  out;
    private OutputStream                 mOs              = null;
    private String                       strHtm            = "";
    private boolean                      blnInternal       = false;
    private boolean                      bclosed;
    // private boolean blnStop = true;
    // private boolean blnInitOnly = false;
    // private boolean blnInitSession = true;
    private ESSession                    createdESSession = null;
    private String                       strUserLang       = "FR";
    private HttpServletRequest           request;
    private HttpServletResponse          response;
    private String                       strTemplate;
    private String                       strFormType;
    private boolean                      blnUseTemplate;
    private SimpleHash                   shRoot;
    // private ServletContext ctxt;
    private static clsStaticData         sd;
    private es.cls.core.clsMessage       msg;
    private Vector<HashtableParams> vctParams         = new Vector<HashtableParams>();
    private Vector<String>               vctUploadedFiles  = new Vector<String>();
    // private boolean blnInitParamsVector;
    private XMLUtil                      xmlu              = new XMLUtil();
    private Hashtable<String, String>    htTransFields     = new Hashtable<String, String>();
    private HashtableParams              htUrlParams       = null;
    private String                       mSDoEmptyCommand = "yes";
    private String                       strReqType        = "";
    private String                       strStream         = "";
    private String                       strPName          = "";
    private MultipartRequest             uploadParser      = null;
    private long                         mLogBegin       = 0;                             // new
    // Date().getTime();
    private StringBuffer                 strLogParams      = new StringBuffer("");
    private static Hashtable<String, Class<? extends TemplateModel>>             models;

    public String                        mSMode           = null;
    private Throwable                    throwable;

    private String                       etag              = null;
    private ContextParams                contextParams     = null;

    /** Read-only Vector for attributes which must be protected against changes
     *  from URL parameters, as the user attributes */
    private static Vector<String> s_ProtectedAttributes = null;
    static {
        s_ProtectedAttributes = new Vector<String>();
        s_ProtectedAttributes.add( "USERCODE" );
        s_ProtectedAttributes.add( "USERROLES" );
        s_ProtectedAttributes.add( "PASSWORD" );
        s_ProtectedAttributes.add( "SESSIONID" );
        s_ProtectedAttributes.add( "FIRSTMENU" );
        s_ProtectedAttributes.add( "APPNAME" );
    }

    private void init() {
        strContentDisposition="";
        bclosed = false;
        if (clsStaticData.log4jDebugLevel <= Priority.DEBUG_INT) {
           throwable = new Throwable();
        }
        else {
            throwable = null;
        }
        ESThreadLocal.open();
    }

    private void initMultipart() throws IOException {
        // If request is multi part, must initiate the upload processing
        if (request != null) {
            String contype = request.getHeader("content-type");
            if (contype != null && contype.startsWith("multipart/form-data;") == true) {
                loadMultipartFormData();
            }
        }
    }

    public clsParams() {
        init();

    }

    public clsParams(HttpServletRequest request, HttpServletResponse response, ServletContext ctxt) {
        // WARNING: do not call the method request.getParameter() before calling
        //  request.setCharacterEncoding (below)
        // If request.getParameter() is called before, then
        //  request.setCharacterEncoding
        //  has no effect, and characters will be read using the bad charset

        init();
        mLogBegin = System.currentTimeMillis();

        // Execute this first, before reading session attributes
        ESSession ess = null;
        try {
            String userAgent = request.getHeader( "User-Agent" );
            int runmode;
            if (userAgent != null && userAgent.toLowerCase().startsWith( "mozilla" )) {
                runmode = ESSession.RUNMODE_INTERACTIVE;
            }
            else {
                runmode = ESSession.RUNMODE_BACKGROUND;
                // Some cases may require a connection through a java (or other) agent, to be
                //  used by an interactive human user.
                // Such an application has the possibility to force the "RunMode" of the
                //  ESSession to be taken into account as "interactive" (human being connection).
                // Example: the LifeRay portal
                String sRunMode = request.getHeader( "RunMode" );
                if (sRunMode != null && sRunMode.length() > 0){
                    try {
                       int iRunMode = Integer.parseInt(sRunMode);
                       if (iRunMode > ESSession.RUNMODE_UNDEFINED && iRunMode <= ESSession.RUNMODE_BACKGROUND ) {
                           runmode = iRunMode;
                       }
                    }
                    catch (Exception e) {
                        clsStaticData.tra.debug(e.getMessage());
                    }
                }
            }
            ess = CurrentESSession.create( ESSession.RUNAS_SERVLET, runmode, request.getSession() );
            CurrentESSession.set( ess );
            createdESSession = ess;


        }
        catch (LicenseException e) {
            try {
                response.sendRedirect("login");
            } catch (IOException e1) {
                es.cls.core.clsStaticData.tra.error(e1.getMessage(),e1);
            }
            close();
            throw new RuntimeException( e );
        }
        catch (MaintenanceException e) {
            try {
                response.sendRedirect("login");
            } catch (IOException e1) {
                es.cls.core.clsStaticData.tra.error(e1.getMessage(),e1);
            }
            close();
            throw new RuntimeException( e );
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }

        // Obtain a charset from request headers, or the current user's defaut
        strCharSet = readCharsetFromRequest( request );
        // If no charset into the request, take the user defined charset if any.
        // If no user defined charset, take the parameter value.
        // If no default parameter, take the default static value.
        if (strCharSet == null || strCharSet.length() == 0) {
            strCharSet = CurrentESSession.getEncoding();
        }
        
        // Fix the request encoding to decode the request parameters, before reading it
        String reqWith = request.getHeader("X-Requested-With");
        if (reqWith == null || !reqWith.equalsIgnoreCase("XMLHttpRequest")) {
            if (strCharSet != null && strCharSet.length() > 0) {
                try {
                    // WARNING: this method must be called before any request.getParameter().
                    // If called after: it has no effect, and characters will be read using a bad charset
                    request.setCharacterEncoding( strCharSet );
                }
                catch (UnsupportedEncodingException e) {
                    clsStaticData.tra.warn("*** Charset error: " + e.getMessage(), e);
                }
                // Set the encoding to use for output to the client
                strContentType = CONTENT_TYPE_HTML + strCharSet;
                response.setContentType( strContentType );
            }
            else {
                clsStaticData.tra.warn( "*** Charset error: no charset found into request/user/default" );
            }
        }

        if (sd == null) {
            String strPath = ctxt.getRealPath("/params.xml");
            sd = clsStaticData.getInstance(strPath);
        }
        // set buffer size if used in the csParams table
        String strBufSize = clsStaticData.getCoreParamString("OutputBufferSize", "");
        if (!strBufSize.equals("")) {
            Integer intBufSize = new Integer(strBufSize);
            response.setBufferSize(intBufSize.intValue());
        }


        strReqType = request.getHeader("RequestType");
        if (strReqType != null && strReqType.equalsIgnoreCase("XmlHttpStream")) {
            try {
                int intLen = request.getContentLength();
                if (intLen > 0) {
                    BufferedReaderExt bufferedReaderExt;

                    bufferedReaderExt = new BufferedReaderExt(request.getReader());
                    strStream = bufferedReaderExt.getContentString();
                    if (getRequestedServletPath(request).toLowerCase().endsWith(".dfl")) {
                        request.setAttribute("csStream", strStream);
                    }
                    bufferedReaderExt.close();
                }
            }
            catch (Exception e) {
                clsStaticData.tra.error("clsParams error", e);
            }
        }


        // A token must always initialize a new session
        String userToken = request.getParameter("user_token");
        if (userToken != null && userToken.length() > 0) {
            HttpSession httpsession = request.getSession();
            if (! httpsession.isNew()) {
                // Get rid of current session, and let the next call to "request.getSession()"
                //  to create a new HttpSession
                httpsession.invalidate();
                // Create a new empty session
                httpsession = request.getSession();
                ess.setClientObject( httpsession );
                // Now the "usercode" session attribute does not exist, so a login
                //  is enforced below, which will use the usercode hidden into the token
            }
        }

        // Re-login if the session was closed
        boolean allowlogin = true;
        String uniqueid = getSessionValue( "es.cls.core.security.login.UniqueId", null );
        if (uniqueid != null) {
            String verify = (String) LoginGlobals.getObjectAndRemove( uniqueid );
            if (verify != null && verify.equals( "LoginInProgress" )) {
                allowlogin = false;
            }
        }
        String strUserCode = getSessionValue( CurrentESSession.USERCODEID, "" );
        String strUrl = getRequestedServletPath( request );
        try {
            // Start the auto-login only if this is a new session, and if not already processing a login.
            // If second pass (inside the rd.include() below), strUrl contains the original
            //  servlet name, not "login".
            if (allowlogin == true && strUserCode.equals("") && !strUrl.equalsIgnoreCase("/start") && !strUrl.toUpperCase().startsWith("/LOGIN")) {

                IdentityRouter router = IdentityRouterImpl.getInstance( request, this );
                if (router != null) {
                    if (!router.isIncludedRequestDispatcher()) {

                        // New login via guest or token/sso/kerberos/certificate/cookie user
                        //  will result to different session variables
                        RequestDispatcher rd = router.getLoginRequestDispatcher();
                        rd.include( request, response );

                        // A new charset can be specified for the new user.
                        // But since request.getParameter() has been called by IdentityRouter,
                        //  it is impossible to call request.setCharacterEncoding() now,
                        //  so it is impossible to decode the request with a different charset
                        // To be sure to have the same charset for input and output, the new charset
                        //  will not be used during this request.
                        ESSession newEss = CurrentESSession.get();
                        clsStaticData.tra.debug( "rd.include - old session: " + ess.toString().substring(20) + ", id=" + CurrentESSession.getEncryptedId(ess) );
                        clsStaticData.tra.debug( "rd.include - new session: " + newEss.toString().substring(20) + ", id=" + CurrentESSession.getEncryptedId(newEss) );
                        ess = newEss;
                    }
                }
                else {
                    throw new ESException( "*** IdentityRouter must not be null, please verify the LoginConfig core parameter", new Object[] {} );
                }
            }


            }
        catch (Exception e) {
            clsStaticData.tra.error("clsParams error", e);
        }

        // initialize private variables
        this.request = request;
        this.response = response;
        ess.setAttribute("RemoteAddr",request.getRemoteAddr());
        ess.setAttribute("RemoteHost",request.getRemoteHost());

        try {
            initMultipart();
        }
        catch (Exception e) {
            clsParamsException = e;
            clsStaticData.tra.error("clsParams error", e);
        }

        if (strUrl.startsWith("/")) {
            strUrl = strUrl.substring(1);
        }
        if (request.getQueryString() != null) {
            strUrl += "?" + request.getQueryString();
        }
        String strLastURL = getSessionValue("ComingFrom", "");
        String strLast1 = getSessionValue("LastURL", "");
        ess.setAttribute("Last-1", strLast1);
        ess.setAttribute("LastURL", strLastURL);
        ess.setAttribute("ComingFrom", strUrl);
        // set current date session variable
        String strCurDate = clsStaticData.dfVDF.format(new java.util.Date());
        ess.setAttribute("date", strCurDate);
        blnUseTemplate = true;
        strUserLang = CurrentESSession.getPreferedUserLanguage();
        strUserLang = getRequestParam("Lang", strUserLang);
        // this.ctxt = ctxt;
        msg = new es.cls.core.clsMessage();

        try {
            if (!strUrl.startsWith("GetImage")) {
                //
                if (request.getAttribute("out") != null)
                    out = (PrintWriter) request.getAttribute("out");
                OutputStream os = (OutputStream) request.getAttribute("os");
                if (os != null) {
                    out = new PrintWriter(os);
                    request.setAttribute("out", out);
                    mOs = os;
                }
            }

            clsStaticData.incAndGetServletUseCount( buildServletCounterId() );

            if (msg != null) {
                msg.setRespObj(response);
            }
            else {
                // @TODO : ARU a debugger sous UNIX, car cela arrive de maniere
                // aleatoire
                clsStaticData.tra.error("msg is null !");
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error("clsParams error", e);
        }
    }

    private String readCharsetFromRequest( HttpServletRequest request ) {
        String result = null;

        // A charset can be contained in the content-type header with either Ajax or other client
        String header = request.getHeader( "content-type" );
        if (header != null && header.length() > 0) {
            // Test for a header value like: "'application/x-www-form-urlencoded; charset=UTF-8"
            int last, pos = header.toLowerCase().indexOf( "charset=" );
            if (pos != -1) {
                last = ((last = header.indexOf( ';', pos )) == -1) ? header.length() : last;
                result = header.substring( pos + "charset=".length(), last );
            }
        }
        
        if (result == null) {
            // See if a special header has been set by client
            header = request.getHeader( "charset" );
            if (header != null && header.length() > 0) {
                result = header;
            }
            else {
                // Look for Ajax request because default is enforced
                header = request.getHeader( "X-Requested-With" );
                if (header != null && header.equalsIgnoreCase( "XMLHttpRequest" )) {
                    // With Ajax XMLHttpRequest the encoding is not the one of the client or navigator
                    // The default is always UTF-8 (W3C) unless specified in the content-type header
                    result = "UTF-8";
                }
                else {
                    // Not Ajax, sent by client or navigator with respect of the server encoding
                    
                    // Old code perhaps not useful: the Content-Encoding is normaly only in response 
                    //  and can contain 'gzip'
                    header = request.getHeader( "Content-Encoding" );
                    if (header != null && header.length() > 0) {
                        result = header;
                    }
                }
            }
        }

        return result;
    }
    
    public Exception getConstructException() {
        return clsParamsException;
    }

    /*
     */
    public boolean checkTemplate() {
        boolean blnDone = false;

        try {
            if (shRoot == null) {
                shRoot = new SimpleHash();
                initFreeMarkersModels();
            }
            if (request.getAttribute("Template") != null) {
                strTemplate = request.getAttribute("Template").toString();
                request.removeAttribute("Template");
            }
            else if (strTemplate == null || strTemplate.length() == 0) {
                strTemplate = getRequestParam("Template", "");
            }
            // Replace template with TableForms one if specified
            int p = "/genInsert/genUpdate/gRecord/gIdents".indexOf(strTemplate);
            if (p != -1) {
                String str = "";
                String strLocDBName = getRequestParam("DBName", clsStaticData.dPortalDBName);
                String strLocTName = getRequestParam("TableName", "");
                if (!strLocTName.equals("")) {
                    str = strLocDBName.toLowerCase() + "-" + strLocTName.toLowerCase() + "-";
                    if (strTemplate.equals("genInsert"))
                        str += "insert";
                    if (strTemplate.equals("genUpdate"))
                        str += "update";
                    if (strTemplate.equals("gRecord"))
                        str += "show";
                    if (strTemplate.equals("gIdents"))
                        str += "query";
                    String strRep = sd.getTableForm(str);
                    if (!strRep.equals(""))
                        strTemplate = strRep;
                }
            }
            if (!strTemplate.equals(""))
                if (strTemplate.indexOf(".") == -1)
                    strTemplate = strTemplate + ".htm";
            try {
//            	if(!CurrentESSession.getUserCode().equals("admin")) {
//            		if(!validateTemplateRules(strTemplate) && !strTemplate.equals("")) {
//            			strTemplate = "Templates/error.html";
//            		}
//            	}
                setTemplate(strTemplate);
                String strTmp = getRequestParam("ContentType", "");
                if (!strTmp.equals("")) {
                    strContentType = strTmp;
                }
                else {
                    if (strTemplate != null && strTemplate.toLowerCase().endsWith(".js")) {
                    	strContentType = "text/javascript";
                    }
                }
                blnDone = true;
            }
            catch (Exception e) {
                clsStaticData.tra.error("Template loading error : " + strTemplate, e);
                String message = e.getMessage();
                msg.showMessage(message, 1);
            }

        }
        catch (Exception e) {
            msg.showMessage(e);
        }
        finally {
        }
        return blnDone;
    }

    public void setTemplate(String sTpl) throws Exception {
        // Do the following if we need to use a template
        if (blnUseTemplate && !sTpl.equals("")) {
            this.strTemplate = sTpl;
            // Test Template permissions
            if (clsStaticData._SecurityParams.useCheckTemplates() && !canUseTemplate(sTpl)) {
                Object[] msgArgs = {sTpl};
                clsStaticData.tra.error("CantUseTemplate : " + sTpl);
                String sMessage = clsMessage.buildMessageString("YouDoNotHaveRightsToAccessTemplate", msgArgs);
                bamTools.logActionSecurity(BamActionsSecurity.SEC_CHECKTEMPLATE, request.getServletPath(), request.getQueryString(), sMessage);
                throw new Exception(sMessage);
            }
            // Get Template content and retrieve his form type (xsl, FreeMarker,
            // ...)
            Template tmpl = new Template(request, response);
            tmpl.load(sTpl, true);
            strHtm = tmpl.getText();
            setTemplate(tmpl);
        }
        else {
            strFormType = "XML";
            strContentType = MimeUtil.APPLICATION_XML;
        }
    }




    public void setTemplate(Template tmpl) throws Exception {
        String message = null;

        strHtm = tmpl.getText();

        if (strHtm.equals("") && !tmpl.getTemplateName().toLowerCase().endsWith(".txt")) {
            Object[] args = new String[]{strTemplate};
            message = msg.getMessageParam("UnknownTemplate", args);
            throw new Exception(message);
        }

        strFormType = tmpl.getFormType();
        strContentType = tmpl.getContentType();

    }


    public static String unUrlDecode(String data) {
        StringBuffer buf = new StringBuffer(256);
        for (int i = 0; i < data.length(); i++) {
            char c = data.charAt(i);
            switch (c) {
                case '+' :
                    buf.append(' ');
                    break;
                case '%' :
                    try {
                        buf.append((char) Integer.parseInt(data.substring(i + 1, i + 3), 16));
                        i += 2;
                    }
                    catch (NumberFormatException e) {
                        String throwmsg = "Decode error ";
                        // no need to add sm just for that
                        // sm.getString("serverRequest.urlDecode.nfe", data);
                        throw new IllegalArgumentException(throwmsg);
                    }
                    catch (StringIndexOutOfBoundsException e) {
                        String rest = data.substring(i);
                        buf.append(rest);
                        if (rest.length() == 2)
                            i++;
                    }
                    break;
                default :
                    buf.append(c);
                    break;
            }
        }
        return buf.toString();
    }

    /**
     * This function returns the string value of a given parameter from the
     * Hashtable parameter block
     *
     * @param hash
     *            The param block Hashtable object
     * @param strParam
     *            The parameter string
     * @param strDefault
     *            The default value if the required param is not found
     * @return The value of the parameter
     */
    public String getAParam(HashtableParams hash, String strParam, String strDefault) {

        return hash.getString(strParam, strDefault);
    }

    /**
     * Ajoute une valeur à la hashtable des paramètres.
     *
     * @param pSName
     *            Le nom du paramètre.
     * @param pSValue
     *            La valeur du paramètre.
     */
    public void setRequestParam(String pSName, String pSValue) {
        if (pSName != null && pSValue != null) {
            if (htUrlParams == null)
                htUrlParams = new HashtableParams();
            htUrlParams.put( pSName, pSValue);
            if (mSMode == null)
                mSMode = "special";
        }
    }
    public String getRequestParam(String strParam, String strDefault) {
        if (mSMode != null && htUrlParams != null && strParam != null)
            if (mSMode.equals("special")) {
                String sRet = htUrlParams.getString( strParam);
                if (sRet == null)
                    sRet = strDefault;
                return sRet;
            }
        // EFR : 22-10-2002
        // Lecture du paramètre à partir du 1er Hashtable car sa valeur est déjà
        // préparée
        // Problème tomcat4 qui renvoie une valeur "null" s'il y a le caractère
        // "=" dans la valeur
        String strRet = "";
        if (htUrlParams != null) {
            strRet = getAParam(htUrlParams, strParam, strDefault);
        }
        // If it is a multi part request, parameters can be found in uploadParser
        else if (uploadParser != null) {
                    strRet = uploadParser.getURLParameter(strParam);
        }
        else {
            // If not a multi part request, parameters can be read directly
            strRet = (request == null) ? null : request.getParameter(strParam);
        }

        if (strRet == null || strRet.length() == 0) {
            strRet = strDefault;
        }
        else if (strRet.equals("${" + strParam + "}")) {
            strRet = strDefault;
        }
        return strRet;
    }

    
    
    
    /**
     * Get Enumaration item from parameter name.
     * 
     * @param paramName     parameter name
     * @param paramDefault  parameter default. If parameter value is null or empty 
     * @param enumClass     enumeration class
     * @return              an enumeration item
     * @throws ESBadParameterException  if parameter value has no correspondance in enumeration
     */
    public  <T extends Enum<T>> T getEnumRequestParam(String paramName, T paramDefault , Class<T> enumClass) throws ESBadParameterException  {
        String paramValue = getRequestParam(paramName, "");
        return getEnumParam(paramName, enumClass, paramValue, paramDefault);
    }
    
    
    /**
     * Get Enumaration items from parameter name.
     * 
     * @param paramName     parameter name
     * @param enumClass     enumeration class
     * @return              an enumeration list
     * @throws ESBadParameterException  if one parameter value has no correspondance in enumeration
     */
    public <T extends Enum<T>> List<T> getEnumRequestParams(String paramName,
            Class<T> enumClass) throws ESBadParameterException {
        
        List<T> result = new ArrayList<>(); 
        String[] values = getReqObj().getParameterValues(paramName);
        if (values!= null) {
            for (String value : values) {
                T item = getEnumParam(paramName, enumClass, value, null);
                if (item != null) {
                    result.add(item);
                }
            }
        }
        return result;
        
        
    }

    
    
    /**
     * Get enumeration item from String parameter value
     * 
     * @param paramName     parameter name
     * @param enumClass     enumeration class
     * @param paramValue    parameter String value
     * @param paramDefault  parameter default. If parameter value is null or empty 
     * @return              an enumeration item
     * @throws ESBadParameterException  if parameter value has no correspondance in enumeration
     */
    public static <T extends Enum<T>> T getEnumParam(String paramName,
            Class<T> enumClass, String paramValue,  T paramDefault)
            throws ESBadParameterException {
        T object = paramDefault;
        if (paramValue != null && paramValue.length()>0) {
            paramValue =  paramValue.toUpperCase();
            try {
                object = Enum.valueOf(enumClass, paramValue);
            }
            catch (Exception e) {
                throw new ESBadParameterException("BadEnumRequestParameter", paramName, paramValue);
            }
        }
        return object;
        
    }
    

    /**
     * Get Boolean value from parameter value
     * 
     * @param paramName     parameter name
     * @param defaultValue  default value
     * @return              a boolean value, false if parameter value is null or empty
     * @throws  ESBadParameterException if parameter value is different to (yes/no/true/false)
     */
    public boolean getBooleanRequestParam(String paramName, boolean defaultValue) throws ESBadParameterException {
        String paramValue = getRequestParam(paramName, "");
        return getBooleanParam(paramName, paramValue, defaultValue);
    }
    public boolean getBooleanRequestParam(String paramName) throws ESBadParameterException {
        return getBooleanRequestParam(paramName, false);
    }
    
    
    /**
     * Enumeration to check boolean parameter
     *
     */
    public enum BooleanParam {
        YES,
        NO,
        TRUE,
        FALSE
    }
    
    
    /**
     * Get Boolean value from parameter value
     * 
     * @param paramName         parameter name
     * @param paramValue        parameter String value
     * @param defaultValue      parameter default. If parameter value is null or empty 
     * @return                  a boolean value,
     * @throws ESBadParameterException  if parameter value is different to (yes/no/true/false)
     */
    public static boolean getBooleanParam(String paramName, String paramValue,
            boolean defaultValue) throws ESBadParameterException {
        boolean value = defaultValue;

        BooleanParam bp = clsParams.getEnumParam(paramName, BooleanParam.class,
                paramValue, null);
        if (bp != null) {
            switch (bp) {
                case TRUE:
                case YES:
                    value = true;
                    break;
                case FALSE:
                case NO:
                    value = false;
                    break;
            }
        }
        return value;        
    }
    /**
     * Obtain a date parameter
     * 
     * @param strParam
     * @param dDefault
     * @return date value from request
     * @throws ESBadParameterException 
     */
    public Date getDateRequestParam(String strParam, Date dDefault, DateFormat df) throws ESBadParameterException {
        String paramValue = getRequestParam(strParam, "");
        try {
            Date result = dDefault;
            if (paramValue.length()>0) {
                result = df.parse(paramValue); 
            }
            return result;
        }
        catch (ParseException e) {
            throw new ESBadParameterException("BadDateRequestParameter", strParam, paramValue);
        }
    }
    /**
     * Obtain a int parameter
     * 
     * @param strParam
     * @param iDefault
     * @return integer value from request
     * @throws ESBadParameterException 
     */
    public int getIntegerRequestParam(String strParam,int iDefault) throws ESBadParameterException {
        String paramValue = getRequestParam(strParam, String.valueOf(iDefault));
        try {
            return Integer.valueOf(paramValue);
        }
        catch (NumberFormatException e) {
            throw new ESBadParameterException("BadIntegerRequestParameter", strParam, paramValue);
        }
    }
    
    
    /**
     * Obtain a decoded uri parameter
     * 
     * @param strParam  parameter name
     * @param mandatory if parameter is mandatory
     * @return a string representing an uri
     * @throws ESException if parameter is empty and mandatory  
     */
    public  String getURIParam(String paramName, boolean mandatory) throws ESException {
        String paramValue = getRequestParam(paramName, "");
        if (mandatory && (paramValue == null || paramValue.length() <= 0)) {
            throw new ESException("MandatoryParameter", new String[] { paramName });
        }
        return URISolver.decodeURI(paramValue);
    }
    
    /**
     * Obtain a  decoded uris array parameter
     * 
     * @param strParam  parameter name
     * @param mandatory if parameter is mandatory
     * @return a string representing an uri
     * @throws ESException if parameter is empty and mandatory  
     */
    public  String[] getURIsParam(String paramName, boolean mandatory) throws ESException {
        String paramValue = getRequestParam(paramName, "");
        if (mandatory && (paramValue == null || paramValue.length() <= 0)) {
            throw new ESException("MandatoryParameter", new String[] { paramName });
        }
        String[] docuris = paramValue.split(",");
        return buildDecodeUris(docuris);
    }

    
    
    
    /**
     * Obtain a  decoded uris array from multiple parameter
     * 
     * @param strParam  parameter name
     * @return a string representing an uri
     */
    public  String[] getURIParameterValues(String paramName) {
        String[] docsURI = getReqObj().getParameterValues(paramName);
        return buildDecodeUris(docsURI);
    }
    
    
    
    private String[] buildDecodeUris(String[] docuris) {
        List<String> decodeduris = new ArrayList<>();
        if (docuris != null) {
            for (String docuri : docuris) {
                decodeduris.add(URISolver.decodeURI(docuri));
            }
        }
        return decodeduris.toArray(new String[decodeduris.size()]);
    }
    
    
    
    
    /**
     * Obtain a Long parameter
     * 
     * @param strParam
     * @param lDefault
     * @return long value from request
     * @throws ESBadParameterException 
     */
    public Long getLongRequestParam(String strParam, Long lDefault) throws ESBadParameterException {
        String paramValue = getRequestParam(strParam, "");
        try {
            Long result = lDefault;
            if (paramValue.length()>0) {
                result = Long.valueOf(paramValue); 
            }
            return result;
        }
        catch (NumberFormatException e) {
            throw new ESBadParameterException("BadLongRequestParameter", strParam, paramValue);
        }
    }
    /**
     * Enumeration for regexp to check string parameters
     *
     */
    public enum StringRegExp{
        SIMPLE_WORD("^\\w*$"),
        WORDS("^(\\w| |-|_)*$"),
        LABEL("^[a-zA-Z_0-9\\t ,àâäèéêëïôöùûüç°+\\-!?$:\\.]*$"),
        COMPLEX_TEXT("^[a-zA-Z_0-9\\t\r\n ,àâäèéêëïôöùûüç°+\\-!?$:\\.]*$"),
        URI("^(esprf|hds|getdocs|local|oss|trans)://(/|\\w|\\.)*|,)*$"),
        REDIRECT("^(\\/|\\w|\\?|=|\\.)*$"),
        TEMPLATE("^(\\/|\\w|\\?|=|\\.)*$"),
        EMAIL("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,4}$"),
        NUMERIC_KEYS("^(\\d|,|-| |\\t|/)*$|^('\\d'|,|'-\\d'| |\\t|/)*$|^null$"),
        ALPHA_KEYS("^(\\w|,| |\\t|/)*$"),
        XML(".*"),
        SERVICE_NAME("^(\\w|-)*$"),
        DBNAME("^\\w*$"),
        TABLENAME("^\\w*$");
        
        String regexp;
        StringRegExp(String regexp) {
            this.regexp = regexp;
        }
        public String getRegexp() {
            return regexp;
        }
    }
    /**
     * Obtain a Long parameter
     * 
     * @param strParam
     * @param lDefault
     * @return long value from request
     * @throws ESBadParameterException 
     */
    public String getStringRequestParam(String strParam, String sDefault, StringRegExp regExp) throws ESBadParameterException {
        String paramValue = getRequestParam(strParam, sDefault);
        // check regexp exception
        checkStringParam(strParam, paramValue, regExp);
        return paramValue;
    }

    public void checkStringParam(String paramName, String paramValue, StringRegExp regExp)
                                                                                           throws ESBadParameterException {
        Pattern p = Pattern.compile(regExp.getRegexp(), Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(paramValue);
        if (!m.matches()) {
            throw new ESBadParameterException("BadStringRequestParameter", paramName, paramValue);
        }
        // then we check some constraints
        boolean error = false;
        switch(regExp) {
            case XML:
                try {
                    Check.xml(new InputSource(new StringInputStream(paramValue)));
                }
                catch (Exception e) {
                    clsStaticData.tra.error(e.getMessage(), e);
                    error=true;
                }
                break;
            case DBNAME:
                error = !DBConnectionManager.checkConnection(paramValue);
                break;
            case TABLENAME:
                DBUtil dbutil = null;
                try {
                    dbutil = new DBUtil();
                    error = ! ( dbutil.existDBTable(paramValue) );
                }
                catch (Exception e) {
                    clsStaticData.tra.error(e.getMessage(), e);
                    error = true;
                }
                finally {
                    DBUtil.close( dbutil );
                }
                break;
            default:
                break;
            
        }
        if (error) {
            throw new ESBadParameterException("BadStringRequestParameter", paramName, paramValue);
        }
    }
    /**
     * We use this function to get the value of a given session variable. It
     * returns <b>an empty string </b> if the attribute is not found in the
     * session object. It works only if the stored object is a string.
     *
     * @param strAttribute
     *            Attribute name
     * @return A String of the attribute's value or an empty string for unknown
     *         attributes
     */
    public String getSessionValue(String strAttribute) {
        Object attr = CurrentESSession.getAttribute( strAttribute );
        if (attr == null) {
            return "";
        }
        else {
            return attr.toString();
        }
    }
    /**
     * We use this function to get the value of a given session variable. It
     * returns <b>the default string </b> if the attribute is not found in the
     * session object. It works only if the stored object is a string.
     *
     * @param strAttribute
     *            Attribute name
     * @param strDefault
     *            The default value which is used if the attribute is not found
     * @return A String of the attribute's value or an empty string for unknown
     *         attributes
     */
    public String getSessionValue(String strAttribute, String strDefault) {
        String strValue = getSessionValue(strAttribute);
        if (strValue.equals("")) {
            return strDefault;
        }
        else {
            return strValue;
        }
    }
    /**
     * We use this function to set the value of a given session variable.
     *
     * @param strAttribute
     *            Attribute name
     * @param strValue
     *            The value to set the attribute
     */
    public void setSessionValue(String strAttribute, String strValue) {
        CurrentESSession.setAttribute(strAttribute, strValue);
    }

    /**
     * This functions examines the permission to use a given template
     * @param sTpl template path
     * @return Description of the Return Value
     * @exception Exception
     *                Description of the Exception
     */
    public boolean canUseTemplate(String sTpl) throws Exception {
        boolean bret = false;
        
        DBUtil dbSys = null;
        ResultSet rs = null;
        PreparedStatement pstmt = null;
        try {
            String strUserCode = CurrentESSession.getUserCode();
            if (clsStaticData.isLearningAllowed()) {
                LoadForm loadform = new LoadForm();
                loadform.loadOneForm(sTpl);
                return true;
            }
            else if (clsStaticData.isAdminAllowed(strUserCode)) {
                return true;
            }
            String strUserKey = getSessionValue("userkey");
            if (strUserKey == null || strUserKey.length() == 0) {
	            UserAPI usr = new UserAPI(strUserCode);
	            strUserKey = String.valueOf(usr.getUser().getUserID());
            }
            long lKey = 0;

            dbSys = new DBUtil();

            String csformName = LoadForm.normalizeToCSFormName( sTpl );
            String strSql = "Select dKey From CSFORMS Where FormName = ?";
            List<Field> vFields = new Vector<Field>();
            vFields.add(new Field("FormName", csformName));
            rs = dbSys.execQueryPrepareStatement("CSFORMS", strSql, vFields);
            if (rs == null || !rs.next()) {
                Object[] msgArgs = {csformName};
                msg.showMessage("UnknownTemplate", msgArgs);
                return false;
            }
            lKey = rs.getLong(1);
            DBUtil.closeRS(rs);
            rs = null;
            strSql = "Select DKEY From CSROLEFORMS Where RoleKey in (Select RoleKey From CSUSERROLES Where UserKey = ?) and FormKey = ? and PERM ='yes'";
            vFields.clear();
            vFields.add(new Field("UserKey", Long.parseLong(strUserKey), java.sql.Types.NUMERIC));
            vFields.add(new Field("FormKey", lKey, java.sql.Types.NUMERIC));
            rs = dbSys.execQueryPrepareStatement("CSROLEFORMS", strSql, vFields);
            if (rs != null && rs.next()) {
                bret = true;
            } 
            return bret;
        }
        finally {
            DBUtil.closePrepareStatement(pstmt);
            pstmt = null;
            DBUtil.closeRS(rs);
            rs = null;
            DBUtil.close(dbSys);
        }
    }

    /* (non-Javadoc)
     * @see es.cls.core.clsParams#getUploadPath(StringBuffer)
     */
    public String getUploadPath() {
        StringBuffer resultPath;
        resultPath = new StringBuffer(128);
        getUploadPath(resultPath);
        return resultPath.toString();
    }


    // ***************************************************** Start Upload part
    /**
     * Build the path to store uploaded files, different for each session id.
     *
     * @param resultpath
     *            If true : the complete path to ulpoad storage
     * @return true if the "tmp" directory is valid
     */
    public boolean getUploadPath(StringBuffer resultpath) {
//        boolean ret = false;
//
//        try {
//            String repName = CurrentESSession.getEncryptedId();
//            
//         // create a temp file
//            Path tempFile = Files.createTempFile("old-file", ".tmp");
//            Path newPath = tempFile.getParent().resolve( repName);
//                    
//            if ( ! newPath.toFile().exists()) {
//                Files.createDirectory(newPath );
//            }
//            resultpath.append( newPath.toString());
//
//            //delete temp file
//            tempFile.toFile().delete();
//            ret = true;
//        }
//        catch (IOException e) {
//            clsStaticData.tra.error("getUploadPath error", e);
//        }
//          
//        return ret;
    	
    	 boolean dirExist;
         String targetPath;

         try {
             // Set empty
             resultpath.setLength(0);
             targetPath = TmpFile.getTempDirPath();
             dirExist = new File(targetPath).exists();
             if (dirExist) {
                 resultpath.append(targetPath);
                 // Each session has its own subdirectory into the root
                 // uploadpath
                 // Add session subdir name to path
                 resultpath.append("/" + request.getSession().getId());
             }
             else {
                 clsStaticData.tra.error("Dir not found : " + targetPath);
             }
         }
         catch (Exception e) {
             dirExist = false;
             clsStaticData.tra.error(e.getMessage(), e);
         }

         // Return the total path. It is up to the caller to test for the
         // existense
         // of the session sub directory and to create it if needed.
         return dirExist;
    }
    
    
    /**
     * Process upload and parameters collect
     */
    private void loadMultipartFormData() throws IOException {
        if (uploadParser == null) {
            StringBuffer uploadpath = new StringBuffer(128);
            // Path to store files contained in the multi part request
            if (!getUploadPath(uploadpath)) {
                clsStaticData.tra.error("DirNotFound : " + uploadpath);
                return;
            }
            // Create a sub directory with the sessionid unique name
            FileUtil uploaddir = new FileUtil(uploadpath.toString());
            if (!uploaddir.isDirectory()) {
                if (!uploaddir.mkdir()) {
                    // sd.tra.error( "DirNotFound : " + uploadpath );
                    return;
                }
                else { // Tell to delete when virtual machine terminates
                    uploaddir.deleteOnExit();
                }
            }
            // Upload files by reading the stream : --now--
            // La taille du fichier uploade ne peut depasser
            // Integer.MAX_VALUE ce qui est aussi la limitation de
            // l'objet ServletMultipartRequest
            boolean chunked = false;
            if(request.getHeader("DMS-Transfer-Encoding") != null){
            	chunked = "chunked".equals(request.getHeader("DMS-Transfer-Encoding"));
            }
            else{
            	chunked = "chunked".equals(request.getHeader("Transfer-Encoding"));
            }
            uploadParser = new ServletMultipartRequest(request, uploadpath.toString(), sd.getUploadMaxSize(), strCharSet, chunked);
        }
    }
    /**
     * Read the parameters from a multi part request and store them into the
     * standard params storage. In case of multi-value parameter, all values are
     * stored into a Vector, into the Hashtable
     */
    private void readMultipartFormData() throws Exception {
        try {
            if (uploadParser != null) {
                String value;
                // Read the request parameters and store them into the standard params.
                for (String name: uploadParser.getParameterNames()) {
                    // Fix for multiple parameter values.
                    Enumeration<String> values = uploadParser.getURLParameters(name);
                    while (values.hasMoreElements()) {
                        value = values.nextElement();
                        htUrlParams.put( name, value);
                    }
                }
                // Read the request files information and store them into a separate place
                // to be read by Enumerator function getUploadedFileNames()
                for (String name: uploadParser.getFileParameterNames()) {
                    value = uploadParser.getBaseFilename(name);
                    String extension = FilenameUtils.getExtension(value);
                    boolean isAuthorized = AuthorizedExtensions.isAuthorized(extension, true);
                    if (value != null) {
                        File file = new File(getUploadPath(),value);
                        if (file.exists()) {
                            if (isAuthorized) {
                                vctUploadedFiles.add(file.getCanonicalPath());
                            }
                            else {
                                if (file.isFile()) {
                                    file.delete();
                                    clsStaticData.tra.error(file.getPath());
                                    ESException ese = new ESException("ExtensionNotAllowed", new String[] { value, extension });
                                    bamTools.logActionSecurity(BamActionsSecurity.SEC_FILEFORMAT, request.getServletPath(), value, ese.getMessage());
                                    throw ese;
                                }
                            }
                        }
                    }
                }
            }
        }
        catch (Exception e) {
            //clsStaticData.tra.error("readMultipartFormData error", e);
            throw e;
        }
    }
    
    /**
     * Returns the list of uploaded files. To build the complete path to the
     * files, one have to call getUploadPath() first, and then append "/"
     * followed by a basefilename from the the Enumeration. To build the
     * complete URL to the files, one have to call getUploadURL() first, and
     * then append "/" followed by a basefilename from the the Enumeration.
     * Files are uploaded by readMultipartFormData(), called during initParams()
     *
     * @return Enumeration The basefilenames of the uploaded files
     */
    public Enumeration<String> getUploadedFileNames() {
        return vctUploadedFiles.elements();
    }
    // ***************************************************** End Upload part


    /**
     * Description of the Method
     *
     * @return Description of the Return Value
     */
    public boolean initParams() {
        boolean blnDone = false;
        try {
            strPName = request.getHeader("StreamPName");
            if (strPName == null)
                strPName = "";

            // get posted params in "xmlparams" fields
            String[] strXmlParams = request.getParameterValues("xmlparams");
            if (strXmlParams != null && strXmlParams.length > 0) {
                for (int i = 0; i < strXmlParams.length; i++) {
                    if (xmlu == null) {
                        xmlu = new XMLUtil();
                    }
                    String strTmp = getUniCode(strXmlParams[i].replace("¤".charAt(0), "=".charAt(0)));
                    HashtableParams hash = xmlu.getXmlParams(strTmp);
                    vctParams.add(hash);
                }
            }

            // get posted params in "xmlrpc" fields
            String[] strRpcParams = request.getParameterValues("xmlrpc");
            if (strRpcParams != null && strRpcParams.length > 0) {
                for (int i = 0; i < strRpcParams.length; i++) {
                    if (xmlu == null) {
                        xmlu = new XMLUtil();
                    }
                    String strTmp = getUniCode(strRpcParams[i].replace("¤".charAt(0), "=".charAt(0)));
                    HashtableParams hash = xmlu.getParams(strTmp);
                    if (hash.containsKey("methodName")) {
                        vctParams.add(hash);
                    }
                    else {
                        clsStaticData.tra.error("configuration error : xmlrpc without methodname " + StringUtils.join(strRpcParams,","));
                    }
                }
            }

            // get params from the xmlhttp stream
            if (!strStream.equals("") && !strStream.equals("undefined") && (strPName.equals("") || strPName.equals("undefined") || strPName.equals("xmlrpc"))) {
                String xmlHttpSplitChar;

                xmlHttpSplitChar = clsStaticData._serviceManager.getParamValue("XmlHttpSplitChar");
                if (xmlu == null) {
                    xmlu = new XMLUtil();
                }
                if (xmlHttpSplitChar == null) {
                    HashtableParams hash = xmlu.getParams(strStream);
                    if (hash.containsKey("methodName")) {
                        checkServletParams(hash);
                        vctParams.add(hash);
                    }
                    else {
                        clsStaticData.tra.error("configuration error : xmlrpc without methodname " + hash.toString());
                    }
                }
                else {
                    StringTokenizer stk = new StringTokenizer(strStream, xmlHttpSplitChar);
                    while (stk.hasMoreTokens()) {
                        String strToken = stk.nextToken();

                        // String strTmp = getUniCode(strToken);
                        String strTmp = strToken;
                        HashtableParams hash = xmlu.getParams(strTmp);
                        if (hash.containsKey("methodName")) {
                            checkServletParams(hash);
                            vctParams.add(hash);
                        }
                        else {
                            clsStaticData.tra.error("configuration error : xmlrpc without methodname " + hash.toString());
                        }
                    } // while
                }

            }

            // prepare the hash params from the request parameters
            prepareRequestParameters();

            // Read parameters from a multi part request, upload files, and
            // store them
            // into standard EverSuite storage place
            String contype = request.getHeader("content-type");
            if (contype != null && contype.startsWith("multipart/form-data;") == true) {
                readMultipartFormData();
            }

            // prepare the request params in the shRoot FreeMarker object
            if (shRoot != null) {
                for ( Object strName : htUrlParams.keySet()) {
                    String strValue = htUrlParams.getString( strName.toString());
                    // Freemarker type Number sur les paramètres dont le nom
                    // commence par "int_"
                    if (strName.toString().indexOf("int_", 0) != -1) {
                        shRoot.put(strName.toString(), new Integer(strValue));
                    }
                    else {
                        shRoot.put(strName.toString(), strValue);
                    }
                    // -----
                }
            }

            // check for params paragraph in the template
            int p1 = strHtm.indexOf("<params>");
            int p2 = strHtm.indexOf("</params>", p1);
            if ((p1 > -1) && (p2 > p1 + 10)) {
                String strParams = "<?xml version=\"1.0\"?>\n" + strHtm.substring(p1, p2 + 9);

                // process params with freemarker
                if (!getRequestParam("ProcParams", "").equalsIgnoreCase("no")) {
                    // strParams = stru.replace(strParams, "${FieldList}",
                    // "<noparse>${FieldList}</noparse>");
                    strParams = new Template().processByFM(shRoot, strParams);
                    strHtm = strHtm.substring(0, p1) + strParams + strHtm.substring(p2 + "</params>".length());
                }
                // parse params xml string
                Vector<HashtableParams> vct = xmlu.getParamsVector(strParams, true);
                for (int i = 0; i < vct.size(); i++) {
                    vctParams.add(vct.elementAt(i));
                }
            } // if params ...
            /*
             * if (addUrlParams()) vctParams.add(htUrlParams);
             */
            // Make a param object from the URL (in the request attributes)
            String strServletPath = getRequestedServletPath(request);
            String strTargetServlet = "all";
            if (request.getAttribute("TargetServlet") != null) {
                strTargetServlet = request.getAttribute("TargetServlet").toString();
            }
            if ((strTargetServlet.equals(strServletPath) || strTargetServlet.equals("all")) && request.getAttribute("javax.servlet.include.query_string") != null) {
                String strQS = request.getAttribute("javax.servlet.include.query_string").toString();
                request.removeAttribute("QueryString");
                if (!strTargetServlet.equals("all")) {
                    request.removeAttribute("TargetServlet");
                }
                StringTokenizer stk = new StringTokenizer(strQS, "&");
                HashtableParams hash = new HashtableParams();
                while (stk.hasMoreTokens()) {
                    String strToken = stk.nextToken();
                    int p = strToken.indexOf("=");
                    if (p != -1 && strToken.length() > (p + 1)) {
                        String strName = strToken.substring(0, p);
                        String strValue = strToken.substring(p + 1);
                        if (strName.equals("End") && strValue.equals("End"))
                            break;
                        // Freemarker type Number sur les paramètres dont le nom
                        // commence par "int_"
                        if (strName.indexOf("int_", 0) != -1) {
                            hash.put( strName, new Integer(strValue));
                        }
                        else {
                            hash.put( strName, strValue);
                        }
                        // -----
                    } // if =
                } // while
                htUrlParams = hash;
            } // if QueryString

            if (addUrlParams())
                vctParams.add(htUrlParams);

            // if the ContentType param exist, do the following
            String strCT = "";
            String strCS = "";
            String strCD = "";
            for (int i = 0; i < vctParams.size(); i++) {
                HashtableParams ht = vctParams.get(i);
                if (ht.containsKey("ContentType")) {
                    strCT = ht.getString( "ContentType","");
                }
                if (ht.containsKey("CharSet")) {
                    strCS = ht.getString( "CharSet","");
                }
                if (ht.containsKey("ContentDisposition")) {
                    strCD = ht.getString("ContentDisposition", "");
                }
            }
            if (strCT.equals("") && !strCS.equals("")) {
                strCT = strContentType;
            }
            if (!strCT.equals("")) {
                strContentType = strCT;
                strCharSet = strCS;
                strContentDisposition=strCD;
            }

            for (int i = 0; i < vctParams.size(); i++) {
                HashtableParams ht = vctParams.get(i);
                if (ht.containsKey("DoEmptyCommand"))
                    mSDoEmptyCommand = ht.getString( "DoEmptyCommand");
            }

            beginLog();
            blnDone = true;

            // prepare the session attributes
            HashtableES<String, Object> htSession = new HashtableES<String, Object>();
            Enumeration<String> enumObj = CurrentESSession.getAttributeNames();
            if (enumObj != null) {
                while (enumObj.hasMoreElements()) {
                    String strAName = enumObj.nextElement().toString();
                    Object obj = CurrentESSession.getAttribute(strAName);
                    if (obj != null && obj.getClass().getName().equals("java.lang.String")) {
                        htSession.put(strAName, obj.toString());
                    }
                }
            }

            // put htTransFields, SessionHT and htUrlParams elements in all
            // vector Hashtables
            for (int i = 0; i < vctParams.size(); i++) {
                HashtableParams ht = vctParams.get(i);
                ht.put("TransFieldsHT", htTransFields);
                if (ht != htUrlParams) { // vctParams.size() > 1 &&
                    for ( String strKey : htUrlParams.keySet()) {
                        if (strKey.equals("DBName") || strKey.equals("TableName") || strKey.equals("command") || strKey.equals("Keys") || strKey.equals("Code"))
                            continue;
                        Object obj = htUrlParams.get(strKey);
                        if (!ht.containsKey(strKey)) {
                            ht.put(strKey, obj);
                        }
                    }
                    ht.put("RequestHT", htUrlParams);
                }
                ht.put("SessionHT", htSession);
                ht.put("NbrOfParams", new Integer(vctParams.size()));


            }

            checkServletParams(htUrlParams);
        }
        catch (Exception e) {
            clsParamsException = e;
            msg.showMessage(e);
            blnDone = false;
        }
        finally {
        }
        return blnDone;
    }

    public void checkServletParams(HashtableParams ht) throws Exception {
        if (clsStaticData._SecurityParams.useCheckServlets()) {
            String servletname = getRequestedServletPath(request).substring(1);
            Check.servlet( servletname,  ht);
        }
    }




    public String getDoEmptyCommand() {
        return mSDoEmptyCommand;
    }
    public String getCharSet() {
        return strCharSet;
    }

    /**
     * @deprecated The body is empty
     */
    @Deprecated
    public void setResponseContentType() {
    }

    /**
     * Check if one of the params blocks use the same TableName or ViewName URL
     * parameters
     *
     * @return <b>false </b> if TableName or ViewName URL parameters are used in
     *         one of the params or there are null or empty <b>false </b>
     *         otherwise
     */
    private boolean addUrlParams() {
        boolean bRet = true;
        String tableName = htUrlParams.getString( "TableName");
        String viewName = htUrlParams.getString( "ViewName");
        if (vctParams.size() > 0) {
            if ((tableName == null || tableName.equals("")) && (viewName == null || viewName.equals(""))) {
                bRet = false;
            }
            else {
                for (int i = 0; i < vctParams.size() && bRet; i++) {
                    HashtableParams hash = vctParams.elementAt(i);
                    String oneParamTableName = hash.getString("TableName");
                    String oneParamViewName = hash.getString("ViewName");
                    if (oneParamTableName != null && oneParamTableName.equalsIgnoreCase(tableName) || oneParamViewName != null && oneParamViewName.equalsIgnoreCase(viewName))
                        bRet = false;
                }
            }
        }
        return bRet;
    }
    /**
     * Récupère un paramètre quelle que soit la manière dont la servlet l'a
     * récupéré. Attention, pour fonctionner, il doit exister un paramètre
     * TableName sinon le HashTable des paramètres de la QUERY_STRING n'est
     * jamais ajouté. Si la valeur du paramètre est un Vector, le String du
     * premier élément est retourné.
     *
     * @param name
     *            Le nom du paramètre à récupérer
     * @return La valeur du paramètre, "" s'il n'existe pas
     */
    public String getParam(String name) {
        String strresult = null;

        for (int i = 0; i < vctParams.size() && strresult == null; i++) {
            HashtableParams hsParam = vctParams.elementAt(i);
            strresult = hsParam.getString(name);
        }

        return (strresult == null) ? "" : strresult;
    }
    /**
     * Récupère un paramètre quelle que soit la manière dont la servlet l'a
     * récupéré. Attention, pour fonctionner, il doit exister un paramètre
     * TableName sinon le HashTable des paramètres de la QUERY_STRING n'est
     * jamais ajouté
     *
     * @param name
     *            Le nom du paramètre à récupérer
     * @return La valeur du paramètre, null s'il n'existe pas
     */
    public Object getParamObject(String name) {
        Object value;
        value = null;
        for (int i = 0; i < vctParams.size() && value == null; i++) {
            HashtableParams hsParam = vctParams.elementAt(i);
            value = hsParam.getValueOrMultiValue(name);
        }
        return value;
    }

    /**
     * Récupère toutes les valeurs d'un paramètre quelle que soit la manière dont la servlet l'a
     * récupéré. Attention, pour fonctionner, il doit exister un paramètre
     * TableName sinon le HashTable des paramètres de la QUERY_STRING n'est
     * jamais ajouté
     *
     * @param name
     *            Le nom du paramètre à récupérer
     * @return La valeur du paramètre, null s'il n'existe pas
     */
    public MultiValue<Object> getParamMultiValue(String name) {
        MultiValue<Object> value;
        value = null;
        for (int i = 0; i < vctParams.size() && (value == null || value.isEmpty()); i++) {
            HashtableParams hsParam = vctParams.elementAt(i);
            value = hsParam.getMultiValue(name);
        }
        return value;
    }



    /**
     * Check command parameter and check table rights
     *
     * @return return true if user has rights, false otherwise
     */
    public boolean checkParams() {
        boolean blnDone = false;
        try {
            checkCommand(htUrlParams);


            for (int i = 0; i < vctParams.size(); i++) {
                if (clsStaticData._SecurityParams.useCheckTables()) {
                    chckTable(vctParams.get(i));
                }
            }



            blnDone = true;
        }

        catch (Exception e) {
            String sShowMessageError = getAParam(htUrlParams, "ShowMessageError", String.valueOf(true));
            if (sShowMessageError.equals(String.valueOf(true))) {
                msg.showMessage(e);
            }
            clsStaticData.tra.error("ErrorCheckParams", e);
        }

        return blnDone;
    }






    /**
     * Update a parameter value on vctParams
     *
     * @param strParamName :
     *            The name of the parameter to be updated
     * @param strParamValue :
     *            The value of the parameter to be updated
     */
    public void setParam(String strParamName, String strParamValue) {
        for (int i = 0; i < vctParams.size(); i++) {
            HashtableParams hash = vctParams.elementAt(i);

            hash.put( strParamName, strParamValue);
        }
    }



    /**
     * Check command parameter id parameters CheckTableQuery=true
     * verify also Command and R.LIST.command in ContextParams parameter
     *
     * @param htParams URL parameters.
     * @throws Exception ESException if command is not allowed
     *                   Exception if error occured
     */
    public  void  checkCommand(HashtableParams htParams)  throws Exception  {
        boolean bCheckTableQuery = CoreService.getInstance().getParamBoolValue("CheckTableQuery", false);
        if (htParams!=null && bCheckTableQuery) {
            if (getRequestedServletPath(request).equals("/GetRecords")) {
                checkQuery(htParams, "command", "Command", new CheckValidHandler() {
                    @Override
                    public boolean check(TableDesc tdesc, String paramValue) {
                        return true;
                    }
                });
                checkQuery(htParams, "Where", null, new CheckValidHandler() {
                    @Override
                    public boolean check(TableDesc tdesc, String paramValue) {
                        Filter filterSQL =  new Filter(tdesc);
                        boolean breturn = true;
                        try {
                            filterSQL.init(paramValue,false);
                            breturn = !filterSQL.isProtected();
                        }
                        catch(Exception e) {
                            clsStaticData.tra.error(e.getMessage(), e);
                            breturn = true;
                        }
                        return breturn;
                    }
                });
            }
        }
    }

    private void checkQuery(HashtableParams htParams, String paramName,  String alternativeName, CheckValidHandler handler) throws Exception {
        
        String strcommand = htParams.getString(paramName, "");
        if (strcommand.length() ==  0 && alternativeName != null) {
            strcommand = htParams.getString(alternativeName, "");
        }
        if (strcommand.length() ==  0) {
            String context = htParams.getString("ContextParams", "");
            ContextParams ct = new ContextParams(context);
            strcommand = ct.getParamValue("R.LIST." + paramName);
        }


        if (strcommand!= null && strcommand.length() > 0) {
            String strDBName = htParams.getString("DBName", clsStaticData.dPortalDBName);
            String strTableName = htParams.getString("TableName", "");
            if (strTableName.length()>0) {
                TableDesc tdesc = new TableDesc(strDBName, strTableName);
                if (handler.check(tdesc, strcommand)) {
                    String strMode = htParams.getString("Mode", "query");
                    clsParams.checkQuery(strDBName, strTableName, strMode,strcommand);
                }
            }
        }
    }
    
    private interface CheckValidHandler {
        boolean check(TableDesc tdesc, String paramValue);
    }
    
    public static void checkQuery(String strDBName, String strTableName, String strMode, String strcommand) throws Exception {
        boolean bCheckTableQuery = CoreService.getInstance().getParamBoolValue("CheckTableQuery", false);
        if (bCheckTableQuery) {
            
            long key;
            TableDesc tdesc = null;
            try {
                tdesc = new TableDesc(strDBName, strTableName);
                key = clsParams.checkTableQueries(tdesc,strcommand);
            }
            catch (ESException e) {
                key = clsParams.checkTableQueries( strDBName, strTableName, strcommand );
            }
            
            boolean bLearningMode = clsStaticData.isLearningAllowed();
            if (key <0) {
                if (bLearningMode) {
                    if (tdesc != null) {
                        clsParams.learningMode(tdesc,strcommand);
                    }
                    else {
                        clsParams.learningMode( strDBName, strTableName, strcommand );
                    }
                }
                else if (!clsStaticData.isAdminAllowed(CurrentESSession.getUserCode())) {
                    Object[] msgArgs = {strTableName, strDBName, strMode, strcommand};
                    // do not translate
                    ESRightException rex2 = new ESRightException( "SecurityCheckBlockQuery", null );
                    //
                    ESRightException rex = new ESRightException( "ErrorCheckTableQuery", msgArgs );

                    if (clsStaticData._SecurityParams.displayErrorMessage()) {
                        rex2 = rex;
                    }
                    else {
                        es.cls.core.clsStaticData.tra.error(rex.getMessage(),rex);
                    }
                    bamTools.logActionSecurity(BamActionsSecurity.SEC_CHECKTABLEQUERY, tdesc.getDBName()+"."+tdesc.getTableName(), strcommand, rex.getMessage());
                    throw rex2;
                }
            }
            else if (bLearningMode) {
                clsParams.updateQueryContext(key);
            }
        }
    }

    /**
     * update a  record in CSCHECKTABLEQUERY if current learning context is not empty
     *
     * @param key record key to update
     * @throws Exception if exception occurs during record updating
     */
    private static void updateQueryContext( long key) throws Exception {
        String lc = CoreService.getInstance().getLearningContext();
        //if context empty, no update this field
        if (lc != null && lc.length()>0) {
            DBUtil dbSys = null;
            try {
                dbSys = new DBUtil(clsStaticData.dPortalDBName);
                Vector<DBUtil.Field> wherefields = new Vector<DBUtil.Field>();
                wherefields.add(new DBUtil.Field("DKEY", key, java.sql.Types.BIGINT));
                
                Vector<DBUtil.Field> fields = new Vector<DBUtil.Field>();
                fields.add(new DBUtil.Field("CONTEXT", lc));
                long lRet = dbSys.execUpdatePrepareStatement("CSCHECKTABLEQUERY", fields, wherefields);
                clsStaticData.tra.debug("learningMode : " + lRet);
            } finally {
                DBUtil.close(dbSys);
            }
        }
    }

    /**
     * Insert a new record in CSCHECKTABLEQUERY
     *
     * @param tdesc Tabledec object representing table
     * @param command  query to add
     * @throws Exception if exception occurs during record insertion
     */
    private static void learningMode(TableDesc tdesc, String command) throws Exception {
        learningMode( tdesc.getDBName(), tdesc.getTableName(), command );
    }
    /**
     * Insert a new record in CSCHECKTABLEQUERY
     *
     * @param dbname Name of database declaration
     * @param tablename Name of table declaration or physical name if no declaration
     * @param command  query to add
     * @throws Exception if exception occurs during record insertion
     */
    private static void learningMode( String dbname, String tablename, String command ) throws Exception {
        DBUtil dbSys = null;
        try {
            dbSys = new DBUtil(clsStaticData.dPortalDBName);
            Vector<DBUtil.Field> fields = new Vector<DBUtil.Field>();
            fields.add( new DBUtil.Field( "DBNAME", dbname ) );
            fields.add( new DBUtil.Field( "TABLENAME", tablename ) );
            fields.add(new DBUtil.Field("SQLQUERY", command.replace("*", "\\*")));
            String lc = CoreService.getInstance().getLearningContext();
            if (lc != null) {
                fields.add(new DBUtil.Field("CONTEXT", lc));
            }
            long lRet = dbSys.execInsertPrepareStatementCounterES("CSCHECKTABLEQUERY", fields);
            clsStaticData.tra.debug("learningMode : " + lRet);
        }
        finally {
            DBUtil.close(dbSys);
        }
    }




    /**
     * Verify if a query matches in CSCHECKTABLEQUERY for couple DBName/TableName
     *
     * @param tdesc Tabledec object representing table
     * @param command query to test
     * @return record key if query matches with commmand for this table; -1 otherwise
     */
    private static long checkTableQueries(TableDesc tdesc, String command) {
        return checkTableQueries( tdesc.getDBName(), tdesc.getTableName(), command );
    }
    
    /**
     * Verify if a query matches in CSCHECKTABLEQUERY for couple DBName/TableName
     *
     * @param dbname Name of database declaration
     * @param tablename Name of table declaration or physical name if no declaration
     * @param command query to test
     * @return record key if query matches with commmand for this table; -1 otherwise
     */
    private static long checkTableQueries( String dbname, String tablename, String command ) {
        long key = -1;
        DBUtil dbSys = null;
        ResultSet rs = null;
        try {
            dbSys = new DBUtil(clsStaticData.dPortalDBName);
            Vector<DBUtil.Field> fieldsRS = new Vector<DBUtil.Field>();
            fieldsRS.add(new DBUtil.Field("SQLQUERY"));
            fieldsRS.add(new DBUtil.Field("DKEY"));
            Vector<DBUtil.Field> fieldsWhere = new Vector<DBUtil.Field>();
            fieldsWhere.add( new DBUtil.Field( "DBNAME", dbname ) );
            fieldsWhere.add( new DBUtil.Field( "TABLENAME", tablename ) );
            rs = dbSys.execQueryPrepareStatement("CSCHECKTABLEQUERY", fieldsRS, fieldsWhere);
            if (rs != null) {
                Pattern p = null;
                while (rs.next() && key<0) {
                    String sSQLQuery = rs.getString("SQLQUERY");
clsStaticData.tra.debug("Pattern.compile("+sSQLQuery+").matcher("+command+").matches()");
                    p = Pattern.compile(sSQLQuery);
                    if (p.matcher(command).matches()) {
                        key = rs.getLong("DKEY");
                    }
clsStaticData.tra.debug("CSCHECKTABLEQUERY.DKEY = " + key);
                }
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(), e);
            key = -1;
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(dbSys);
        }
//        return key;
        return 0;
    }



    /**
     * Check table rights if it's not an derived class of GetRecords.
     * If it's GetRecords, check is running only if Sec_CheckOnRead = true
     *
     *
     * @param htParams Hash table representing params block in template
     * @throws Exception
     */
    private void chckTable(HashtableParams htParams) throws Exception {
        boolean hasAccess = blnInternal;
        if (!hasAccess) {
            if (!clsStaticData._SecurityParams.useCheckOnRead() && getRequestedServletPath(request).equals("/GetRecords")) {
                hasAccess = true;
            }
        }
        if (!hasAccess) {
             checkTable(htParams);

        }
    }




    /**
     * Check table rights for Mode contained in htParams
     *
     * @param htParams  hash table. Can represents URL parameters or params block in template
     * @throws Exception ESException if the user has no right on table defined by
     * DBName and TableName contained in htParams
     */
    public static void  checkTable(HashtableParams htParams) throws Exception{
        if (clsStaticData._SecurityParams.useCheckTables()) {
            String strDBName = htParams.getString("DBName", clsStaticData.dPortalDBName);
            String strRS = htParams.getString("rs", "");
            String strTableName = htParams.getString("TableName", "");
            String strViewName = htParams.getString("ViewName", "");
            if (strTableName.equals(""))
                strTableName = strViewName;
            if (strTableName.equals(""))
                strTableName = strRS;
            String strMode = htParams.getString("Mode", "query");

            if (strTableName.length()>0) {
                if (strDBName.length() == 0) {
                    strDBName = clsStaticData.dPortalDBName;
                }
                boolean hasAccess = canAccess(htParams, strDBName, strTableName, strMode);
                if (!hasAccess) {
                    Object[] MsgArgs = {strTableName, strDBName, strMode};
                    ESException ese = new ESException("YouDoNotHaveRightsToAccessTable", MsgArgs);
                    bamTools.logActionSecurity(BamActionsSecurity.SEC_CHECKTABLE, strDBName+"."+strTableName, strMode, ese.getMessage());
                    throw ese;
                }
            }
        }
    }


    /**
     * This function return <b>true </b> if the user has the permission to
     * access a given Table in one of these modes: query, insert, update,
     * search
     * @param htParams
     * @param strDBName The database URL
     * @param strTableName The table name
     * @param strPerm The permission type (from the Mode parameter) it may be on of the following: query, insert, update, search
     * @return A boolean <b>true </b> if the user has the permission, otherwise <b>false </b>
     */
    public static boolean   canAccess(HashtableParams htParams, String strDBName, String strTableName, String strPerm) throws Exception{
        boolean blnRet = false;

        if (clsStaticData.isAdminAllowed(CurrentESSession.getUserCode())) {
            blnRet = true;
            return true;
        }
        if (strPerm.equalsIgnoreCase("show") || strPerm.equalsIgnoreCase("search")) {
            strPerm = "query";
        }
//        String strAllowed = ",CSLINKS,CSTABLEFORMS,CSCOUNT,CSDEFQUERY,CSDOCS,CSFILTER" + ",CSHELP,CSLISTS,CSQUERIES,CSTABLES,CSVERSIONS,CSXMLELT,XMLCONTENT,";
//        if (strPerm.equals("query") && strDBName.equals(clsStaticData.dPortalDBName) && strAllowed.indexOf("," + strTableName.toUpperCase() + ",") != -1) {
//            blnRet = true;
//            return true;
//        }

        String serviceName;
        serviceName = htParams.getString("service");
        Service      service;
        RightItem    right ;
        RightManager rightManager;
        if (serviceName != null && serviceName.length() > 0) {

            String       rightName;

            String       recordKey;
            Long         key;
            String       suppId;

            rightName    = htParams.getString("right");
            if (rightName == null || rightName.length() == 0) {
                rightName = strPerm;
            }
            recordKey = htParams.getString("Code");
            if (recordKey == null || recordKey.length() == 0) {
                key = new Long(0);
            }
            else {
                key = new Long (recordKey);
            }
            suppId       = htParams.getString("right");
            right        = new RightItem (serviceName, strDBName, strTableName, key, suppId, new Boolean(false), rightName);
            service      = clsStaticData._serviceManager.getService(serviceName);

        }
        else {
            String mode =  RelationalRightManager.DataObjectRight.STR_PREFIX + "_" + strPerm.toUpperCase() + "PERM";
            if (!mode.equals(RelationalRightManager.DataObjectRight.STR_RIGHT_SEARCH)
                    && !mode.equals(RelationalRightManager.DataObjectRight.STR_RIGHT_UPDATE)
                    && !mode.equals(RelationalRightManager.DataObjectRight.STR_RIGHT_INSERT)
                    && !mode.equals(RelationalRightManager.DataObjectRight.STR_RIGHT_DELETE)) {
                mode = RelationalRightManager.DataObjectRight.STR_RIGHT_SEARCH;
            }
            service      = CoreService.getInstance();
            right        = new RightItem (service.getServiceName(), strDBName, strTableName, null, null, new Boolean(false), mode);
        }


        Actor actor = new Actor (Actor.ActorType.STR_USER, CurrentESSession.getUserCode());
        rightManager = service.getRightManager();
        blnRet       = rightManager.isActorRightTrue(actor, right);



        if (clsStaticData._SecurityParams.useSecGlobalSystem()) {
            // new security system
            String strURI = "esdb://" + strDBName + "/" + strTableName;
            Policy policy = new Policy(htParams);
            policy.setUri(strURI);
            policy.setActorType("user");
            policy.setActorName(CurrentESSession.getUserCode());
            policy.setService("core-record");
            blnRet = policy.canAccess(strPerm);
        }
        else {
            // old security system
            if (clsStaticData.isReadOnlyAccessMode()) {
                blnRet = false;
            }
        }
        return blnRet;
    }

    /**
     * Must be call before initParam ()
     *
     * @param strContentType
     *            par exemple : clsParams.CONTENT_TYPE (text/html)
     */
    public void setContentType(String strContentType) {
        setRequestParam("ContentType", strContentType);
    }

    /**
     * Must be call before initParam ()
     */
    public void setHTMLContentType() {
        setContentType( clsParams.CONTENT_TYPE_HTML + CurrentESSession.getEncoding() );
    }

    /*
     */
    public PrintWriter getPrintWriter() throws Exception {
        if (strContentType.indexOf("charset=") < 0)
            if (!strCharSet.equals("")) {
                strContentType += "; charset=" + strCharSet;
            }
        response.setContentType(strContentType);

        //Get headers from IHM parameter AddToHeaders
        HashMap<String, String> htParamHeaders = IHMService.getInstance().getResponseHeaders();
        Set<String> setKeys = htParamHeaders.keySet();
        for (Iterator<String> iterator = setKeys.iterator(); iterator.hasNext();) {
            String name = iterator.next();
            String value = htParamHeaders.get(name);
            response.setHeader(name, value);
        }

        if (strContentDisposition != null && strContentDisposition.length() > 0) {
            response.setHeader("Content-Disposition", strContentDisposition);
        }
        if (out == null) {
            out = response.getWriter();
        }
        // in case the encoding is utf-8, and we are returning a text file(CSV for example), write the BOM in
        // order to be compatible with Excel
        if (strContentType.toUpperCase().trim().equals("TEXT/CSV; CHARSET=UTF-8")) {

            out.write(UTF8BOM);
        }
        return out;
    }
    /*
     */
    public OutputStream getOutputStream() throws Exception {
        if ((out != null) && (out instanceof EsPrintWriter) && ((EsPrintWriter)out).getOutputStream() != null) {
            return ((EsPrintWriter)out).getOutputStream();
        }
        if (mOs == null)
            mOs = response.getOutputStream();
        return mOs;
    }
    /*
     */
    public void setOutputStream(OutputStream os) throws Exception {
        out = new PrintWriter(os);
        mOs = os;
    }
    public void closeInclude() throws IOException {
        PrintWriter pw = (PrintWriter) request.getAttribute("out");
        OutputStream os = (OutputStream) request.getAttribute("os");
        if (pw != null) {
            pw.flush();
            pw.close();
            request.removeAttribute("out");
        }
        if (os != null) {
            os.flush();
            os.close();
            request.removeAttribute("os");
        }
    }
    /*
     */
    public String getTmplText() {
        return strHtm;
    }
    /*
     */
    public String getTmplName() {
        return strTemplate;
    }
    /*
     */
    public void setTmplText(String strTmplText) {
        strHtm = strTmplText;
    }
    /*
     */
    public String getFormType() {
        return strFormType;
    }
    /*
     */
    public SimpleHash getFMRoot() {
        return shRoot;
    }
    /*
     */
    public Vector<HashtableParams> getVector() {
        return vctParams;
    }
    /*
     */
    public HttpServletRequest getReqObj() {
        return request;
    }
    /*
     */
    public HttpServletResponse getRespObj() {
        return response;
    }

    public void log() {
//        if (clsStaticData.getParamString("StatFromLog", "false") == "true") {
//            java.util.Date date = new java.util.Date();
//            SimpleDateFormat dfISO = new SimpleDateFormat("yyyyMMdd");
//            String strLogName = dfISO.format(date);
//            String strSDLogName;
//
//            strSDLogName = sd.getParamValue("Log_CurrentDate");
//
//            if (strLogName.compareTo(strSDLogName) != 0) {
//                clsStaticData.setParamString("Log_CurrentDate", strLogName, false);
//                // Préparation du répertoire
//                String strCPath = clsStaticData.getContextPath().replace("\\".charAt(0), "/".charAt(0));
//                String strLogPath = sd.getParamValue("Log_Path", strCPath + "/logs");
//                File file = new File(strLogPath);
//                if (!file.exists()) {
//                    file.mkdirs();
//                }
//                clsStaticData.dPortalRootLog = strLogPath + "/";
//                strLogPath += "/" + strLogName + ".log";
//
//                // Mise à jour de l'objet RollingFileAppender
//                RollingFileAppender rfa = new RollingFileAppender();
//                // rfa = (RollingFileAppender)clsStaticData.tra.getAppender("R");
//                Enumeration<Logger> cc = LogManager.getCurrentLoggers();
//                try {
//                    while (cc.hasMoreElements()) {
//                        Logger obj = cc.nextElement();
//                        Enumeration<Object> ap = obj.getAllAppenders();
//                        while (ap.hasMoreElements()) {
//                            Object obj2 = ap.nextElement();
//                            rfa = null;
//                            if (obj2.getClass() == org.apache.log4j.RollingFileAppender.class) {
//                                rfa = (RollingFileAppender) obj2;
//                                if (!(rfa == null)) {
//                                    // String strActualPath = "";
//                                    // strActualPath = rfa.getFile();
//                                    boolean blAppend = rfa.getAppend();
//                                    boolean blBuIO = rfa.getBufferedIO();
//                                    int intBufSize = rfa.getBufferSize();
//                                    // strLogPath = strActualPath.substring(0,
//                                    // strActualPath.lastIndexOf(strSep));
//                                    // strLogPath +=
//                                    // strActualPath.substring(strActualPath.lastIndexOf("."));
//                                    // if
//                                    // (!strActualPath.equalsIgnoreCase(strLogPath))
//                                    // {
//                                    rfa.setFile(strLogPath, blAppend, blBuIO, intBufSize);
//                                    clsStaticData.tra.debug("clsParams - Log [log path : " + rfa.getFile().toString() + "]");
//                                    // }
//                                }
//                            }
//                        }
//                    }
//                }
//                catch (IOException e) {
//                    clsStaticData.tra.error(e.getMessage(), e);
//                    clsStaticData.tra.error ("Can't open the log file" + strLogPath);
//                }
//            }
//        }

        // log

        if (mLogBegin > 0) {
            strLogParams.append("<esprt>").append(System.currentTimeMillis() - mLogBegin).append("</esprt>");
        }
        else {
            strLogParams.append("<esprt>0</esprt>");
        }
        strLogParams.append("</esmsg>");
        clsStaticData.tra.debug(strLogParams.toString());
        clsStaticData.context.set("dbname"   , "");
        clsStaticData.context.set("tablename", "");
        clsStaticData.context.set("template" , "");

    }

    public void setInternal(boolean blnInternal) {
        this.blnInternal = blnInternal;
    }
    public Hashtable<String, String> getTransFields() {
        return htTransFields;
    }
    public String getUserLang() {
        return strUserLang;
    }
    public void setUserLang(String strLang) {
        strUserLang = strLang;
    }

    private String getUniCode(String strValue) {
        String strRet = strValue;
        String strCSet = CurrentESSession.getEncoding();
        if (strCSet.equals("")) {
            if (request.getHeader("charset") != null && request.getHeader("charset").equalsIgnoreCase("UTF-8")) {
                strCSet = request.getHeader("charset");
            }
        }
        return strRet;
    }

    private void prepareRequestParameters() {
        HashtableParams hash = new HashtableParams();
        try {
            ESSession ess = CurrentESSession.get();

            // Ecriture du stream dans l'objet Hashtable de la requête
            String strAttStream = (String) request.getAttribute("csStream");
            if (strStream.equals("") && strAttStream != null) {
                strStream = strAttStream;
            }
            if (!strPName.equals("") && !strPName.equals("xmlrpc") && !strStream.equals("")) {
                hash.put( strPName, strStream);
            }

            Enumeration<String> enumObj = request.getParameterNames();
            while (enumObj.hasMoreElements()) {

                String strName = enumObj.nextElement().toString();
                String[] allValues = request.getParameterValues(strName);

                // possibility of multiples parameters with same name...
                for (int valindex = 0; valindex < allValues.length; valindex++) {
                    hash.add( strName, allValues[valindex]);
                }
                if (mayBeCopiedToSession( strName )) {
                    ess.setAttribute(strName, allValues[0]);
                }
            } // while
        }
        catch (Exception e) {
            msg.showMessage(e);
        }
        finally {
            htUrlParams = hash;
        }
    }

    public clsMessage getMessage () {
        if (this.msg == null) {
            this.msg = new clsMessage ();
        }
        return this.msg;
    }

    /**
     * Returns true if an attribute may be copied to session, in the case of a URL parameter.
     * It may be copied if it is not into the list of protected attributes.
     * @param attrname Attribute name to test
     * @return true if the session attribute may be changed from outside by URL parameter
     */
    static private boolean mayBeCopiedToSession( String attrname ) {
        // Setting the usercode must be made only from CurrentESSession.setUserCode()
        boolean isforbidden = s_ProtectedAttributes.contains(attrname);
        if (isforbidden) {
            clsStaticData.tra.warn( "*** Someone tried to copy the URL parameter " + attrname + " into the session, but it is forbidden !" );
            new Throwable().printStackTrace();
        }
        return isforbidden;
    }


    public Set<String> getParameterNames() {
        return htUrlParams.keySet();
    }

    /*
     */
    public void close() {
        close(false);
    }
    public static void close(clsParams params) {
        if (params != null) {
            params.close();
            params = null;
        }
    }
    private void close(boolean fromFinalize) {
        if (! bclosed) {
            msg = null;

            if (request != null) {
                clsStaticData.decAndGetServletUseCount( buildServletCounterId() );
                log();
            }

            if (!fromFinalize) {
                // If not called from finalize() this is executed by the right thread
                CurrentESSession.dispose();
            }
            else {
                // Since finalize() is not called from the same thread, the session
                //  must be cleaned up with a special way.
                CurrentESSession.dispose( createdESSession );
            }
            ESThreadLocal.close();

            bclosed = true;
        }
    }




    private String buildServletCounterId() {
        return "Servlet - " + getRequestedServletPath(request);
    }
    @Override
    protected void finalize() throws Throwable {
        try {
        if (!bclosed) {
            clsStaticData.tra.warn("A clsParams.close() was missing in a servlet : calling close from finalize() : ");
            if (throwable != null) {
               es.cls.core.clsStaticData.tra.error(throwable);
            }
            close(true);
        }
    }
        finally {
            super.finalize();
        }
    }

    public void beginLog() {
        // m_Log_Begin = new Date().getTime();


        strLogParams = new StringBuffer("<esmsg>");

        String strServPath = getRequestedServletPath(request).toString();
        if (strServPath.equalsIgnoreCase("/exec")) {
            String strDataFlow = getSessionValue("DataFlow", "-");
            strLogParams.append("<escmd>").append(strDataFlow).append("</escmd>");
            strLogParams.append("<esoper>").append(strServPath).append("</esoper>");
        }
        else {
            strLogParams.append("<escmd>").append(strServPath).append("</escmd>");
            strLogParams.append("<esoper>").append(strServPath).append("</esoper>");
        }
        strLogParams.append("<usercode>").append(CurrentESSession.getUserCode()).append("</usercode>");
        for (int i = 0; i < vctParams.size(); i++) {
            // strParams += "<usercode>" + getSessionValue(CurrentESSession.USERCODEID, clsStaticData.getGuestUserCode())
            // + "</usercode>" + "<param>";
            strLogParams.append("<param>");
            HashtableParams hsParam = vctParams.get(i);

            // need to sort parameter, to ensure validity of ETag
            Vector<String> vkeys = new Vector<String>();
            for (Object strName : hsParam.keySet()) {
            	vkeys.add(strName.toString());
            }
            Collections.sort( vkeys);

            for (int j = 0; j < vkeys.size(); j++) {
                String strName = vkeys.get(j);
                String strValue = hsParam.getString(strName);
                if (strName.equals("command")) {
                    strValue = strValue.replace("\n".charAt(0), " ".charAt(0));
                    strValue = strValue.replace("\r".charAt(0), " ".charAt(0));
                }

                if (strName.toLowerCase().indexOf("password") != -1
                        || strName.equalsIgnoreCase("Verification")) {
                    strValue = "*****";
                }

                // Etag needs full Key list to distinguist differents requests
                strLogParams.append("  <").append(strName).append(">").append(strValue).append("</").append(strName).append(">");

                if (strName.equalsIgnoreCase("DBName")) {
                    clsStaticData.context.set("dbname", strValue);
                }
                if (strName.equalsIgnoreCase("TableName")) {
                    clsStaticData.context.set("tablename", strValue);
                }
                if (strName.equalsIgnoreCase("Template")) {
                    clsStaticData.context.set("template", strValue);
                }
            } // for...
            strLogParams.append("</param>");
            if (strTemplate == null) {
                strTemplate = "";
            }
        } // for vctParams ...
        // strLogParams += "</esmsg>";

    }

    private void initFreeMarkersModels() {
        try {
            if (models == null) {
                models = new Hashtable<String, Class<? extends TemplateModel>>();
                String str = clsStaticData.getCoreParamString("FreeMarkerModels","");
                Properties prop = new Properties();
                prop.load(new ByteArrayInputStream(str.getBytes()));
                Enumeration<Object> enumObj = prop.keys();
                while (enumObj.hasMoreElements()) {
                    String key = enumObj.nextElement().toString();
                    String value = prop.getProperty(key);
                    try {
                        Class<?> cls = Class.forName(value);
                        if (cls.newInstance() instanceof TemplateModel) {
                            models.put(key, (Class<? extends TemplateModel>) cls);
                        }
                    }
                    catch (ClassNotFoundException e) {
                        clsStaticData.tra.warn("Class '" + value + "'referenced in 'FreeMarkerModels' parameter doesn't exist", e);
                    }
                }
            }
            Iterator<String> iter = models.keySet().iterator();
            while (iter.hasNext()) {
                String key = iter.next();
                Class<? extends TemplateModel> cls = models.get(key);
                shRoot.put(key, cls.newInstance());
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }

    }

    public String getEtag() {

    	if (etag == null) {
    		etag = toEtag();
    	}
    	return etag.toString();
    }

    /**
     * this Method aim is to build an unique Etag (Entity tag) depending on request parameters
     * retrieve SessionId, ServletPath + queryString then compute a digest with the string
     * @return Unique Entity Tag
     */
    private String toEtag() {
    	String queryString = request.getQueryString();
    	String query = request.getSession().getAttribute("usercode") + getRequestedServletPath(request)  + "?";
    	if ((queryString == null) || ((queryString != null) && (queryString.length()==0))) {
    		queryString = strLogParams.toString();
    	}
    	query += queryString;

    	return MiscTool.computeDigest( query);
    }



    /**
     * Get the servlet path of the current request. The value returned by this method may differ
     * from {@link HttpServletRequest#getServletPath()}. If the given request is an include, then
     * the servlet path of the included resource is returned.
     *
     * @param request an HttpServletRequest object
     * @return a servlet or an empty string
     */
    public static String getRequestedServletPath(HttpServletRequest request) {
        String path = (String) request.getAttribute("javax.servlet.include.servlet_path");
        if (path == null) {
            path = request.getServletPath();
        }
        return path == null ? "" : path;
    }

    /**
     * This function returns a String value of a given parameter from the context params
     * @param strParam
     * @param strDefault
     * @return String
     */
	public String getContextParams(String strParam, String strDefault) {
		String strRet = null;
		if (contextParams==null){
			String ctxtParams = getRequestParam(ContextParams.URL_PARAM, "");
			contextParams = new ContextParams(ctxtParams);
		}
		strRet = contextParams.getParamValue(strParam);
		return strRet!=null?strRet:strDefault;
	}

    public Boolean validateTemplateRules(String template) {
    	if(template.indexOf("..") > -1
    			|| template.indexOf("%00") > -1) {
    		return false;
    	}
    	if(!template.startsWith("apps") && !template.startsWith("/apps")) {
			return false;
    	}
    	if(template.indexOf(".") > -1) {
    		String ext = template.substring(template.indexOf("."), template.length());
    		if(!ext.equalsIgnoreCase(".js") && !ext.equalsIgnoreCase(".htm") && !ext.equalsIgnoreCase(".html")) {
    			return false;
    		}
    	}
    	if(!(template.indexOf("templates") > -1) && !(template.indexOf("Templates") > -1) 
    			&& !(template.indexOf("scripts") > -1) && !(template.indexOf("Scripts") > -1)
    			&& !(template.indexOf("web") > -1) && !(template.indexOf("Web") > -1)
    			&& !(template.indexOf("ScanForm") > -1) && !(template.indexOf("visualtracking") > -1)) {
    		return false;
    	}
    	return true;
    }
}