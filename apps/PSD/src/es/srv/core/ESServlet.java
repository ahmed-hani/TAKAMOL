package es.srv.core;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;

import org.apache.commons.lang.StringEscapeUtils;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.Velocity;
import org.jdom.CDATA;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.JDOMException;
import org.jdom.input.SAXBuilder;
import org.jdom.output.XMLOutputter;

import es.cls.ais.AisParams;
import es.cls.core.HashtableParams;
import es.cls.core.clsMessage;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.admin.Emergency;
import es.cls.core.fs.FileUtil;
import es.cls.core.security.Encoding;
import es.cls.core.session.CurrentESSession;
import es.cls.core.template.ListCode;
import es.cls.core.template.Pagination;
import es.cls.core.template.Template;
import es.cls.core.tools.ESBadParameterException;
import es.cls.core.tools.ESException;
import es.cls.core.tools.ESInteractiveException;
import es.cls.core.tools.MimeUtil;
import es.cls.core.tools.StringUtil;
import es.cls.core.tools.xml.XMLUtil;
import es.cls.core.tools.xml.clsJDOM;
import freemarker.template.SimpleHash;
import freemarker.template.TemplateModel;
import ects.srv.util.Utility;
/**
 * <br/>
 * $Revision: 1.48.2.3 $
 * <br/>
 * $Date: 2016/05/31 13:22:50 $
 */

public class ESServlet extends HttpServlet {
    private static final String STR_USE_DEPRECATED_API = "use of deprecated api !";

    private static final String STR_PARAMS             = "params";

    private static final String STR_CSRFId             = "CSRFId";

    public static final int    MAX_BUF_SIZE           = 4096;

    /* (non-Javadoc)
     * @see javax.servlet.http.HttpServlet#service(javax.servlet.http.HttpServletRequest, javax.servlet.http.HttpServletResponse)
     */
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
                                                                                     throws ServletException,
                                                                                     IOException {

        if (Emergency.isOn()) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
        else {
            HttpServletResponseCSRF responseCSRF = new HttpServletResponseCSRF(response);
            // Appel de get(), post(), etc.
            super.service(request, responseCSRF);
        }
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
    	Utility.clearCookies(request,response);
    }

    /**
     * Process the HTTP Post request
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
    public void doPost(HttpServletRequest request, HttpServletResponse response)
                                                                                 throws ServletException,
                                                                                 IOException {
    
    }

    private clsMessage getMsg(clsParams params) {
        clsMessage localMsg;
        if (params == null) {
            localMsg = new clsMessage(); // Only to assume ascending compatibility with partners
        }
        else {
            localMsg = params.getMessage();
        }
        return localMsg;
    }

    /**
     * This function shows the error or alert message
     *
     * @param strMsgText
     *            The message code
     * @param intMsgType
     *            The message type, it may be <b>ErrMessage</b> or <b>
     *            InfoMessage</b>
     */
    protected void showMessage(clsParams params, String strMsgText, int intMsgType) {
        getMsg(params).showMessage(strMsgText, intMsgType);
    }

    /**
     * @deprecated use showMessage(clsParams params, String strMsgText, int intMsgType) instead
     */
    protected void showMessage(String strMsgText, int intMsgType) {
        clsStaticData.tra.debug(STR_USE_DEPRECATED_API);
        showMessage(null, strMsgText, intMsgType);
    }

    /**
     * This function shows the error or alert message It uses the <b>Exception
     * </b> object to extract the message
     *
     * @param exObj
     *            The exception object
     */
    protected void showMessage(clsParams params, Exception exObj) {
        getMsg(params).showMessage(exObj);
    }

    /**
     *
     * @deprecated use showMessage(clsParams params, Exception exObj) instead
     */
    protected void showMessage(Exception exObj) {
        clsStaticData.tra.debug(STR_USE_DEPRECATED_API);
        showMessage(null, exObj);
    }

    /**
     * This function shows the error or alert message It uses the form whose
     * name is in the <b>ErrMessage</b> param
     *
     * @param strMsgCode
     *            The message code
     * @param msgArgs
     *            An array of message arguments
     */
    protected void showMessage(clsParams params, String strMsgCode, Object[] msgArgs) {
        getMsg(params).showMessage(strMsgCode, msgArgs, clsMessage.ERR_MESSAGE);
    }

    /**
     * @deprecated use showMessage(clsParams params, String strMsgCode, Object[] MsgArgs) instead
     */
    protected void showMessage(String strMsgCode, Object[] msgArgs) {
        clsStaticData.tra.debug(STR_USE_DEPRECATED_API);
        showMessage(null, strMsgCode, msgArgs);
    }

    /**
     * This function shows the error or alert message It uses the form whose
     * name is in the third parameter(strMsgType)
     *
     * @param strMsgCode
     *            The message code
     * @param msgArgs
     *            An array of message arguments (may be <b>null</b> ) if
     *            no need to arguments)
     * @param intMsgType
     *            Description of the Parameter
     */
    protected void showMessage(
                               clsParams params,
                               String strMsgCode,
                               Object[] msgArgs,
                               int intMsgType) {
        getMsg(params).showMessage(strMsgCode, msgArgs, intMsgType);
    }

    /**
     * @deprecated use showMessage(clsParams params, String strMsgCode, Object[] MsgArgs, int
     *             intMsgType) instead
     */
    protected void showMessage(String strMsgCode, Object[] msgArgs, int intMsgType) {
        clsStaticData.tra.debug(STR_USE_DEPRECATED_API);
        showMessage(null, strMsgCode, msgArgs, intMsgType);
    }

    /**
     * We use this function to get the value of a given session variable. It
     * returns <b>an empty string</b> if the attribute is not found in the
     * session object. It works only if the stored object is a string.
     *
     * @param strAttribute
     *            Attribute name
     *            param session Description of the Parameter
     * @return A String of the attribute's value or an empty string
     *         for unknown attributes
     */
    protected String getSessionValue(String strAttribute) {
        if (CurrentESSession.getAttribute(strAttribute) == null) {
            return "";
        }
        else {
            return CurrentESSession.getAttribute(strAttribute).toString();
        }
    }

    /**
     * We use this function to get the value of a given session variable. It
     * returns <b>the default string</b> if the attribute is not found in the
     * session object. It works only if the stored object is a string.
     *
     * @param strAttribute
     *            Attribute name
     * @param strDefault
     *            The default value which is used if the attribute is
     *            not found
     *            param session Description of the Parameter
     * @return A String of the attribute's value or an empty string
     *         for unknown attributes
     */
    protected String getSessionValue(String strAttribute, String strDefault) {
        String strValue = getSessionValue(strAttribute);
        if (strValue.equals("")) {
            return strDefault;
        }
        else {
            return strValue;
        }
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
     *            The default value if the requiered param is not found
     * @return The value of the parameter
     */
    protected String getAParam(HashtableParams hash, String strParam, String strDefault) {
        return hash.getString(strParam, strDefault);
    }

    /**
     * Get Enumaration item from a parameter container and a parameter name.
     * 
     * @param hash
     *            a parameter container
     * @param paramName
     *            parameter name
     * @param paramDefault
     *            parameter default. If parameter value is null or empty
     * @param enumClass
     *            an enumeration class
     * @return an enumeration item
     * @throws ESBadParameterException
     *             if parameter value has no correspondance in enumeration
     */

    public <T extends Enum<T>> T getEnumParam(
                                              HashtableParams hash,
                                              String paramName,
                                              T paramDefault,
                                              Class<T> enumClass) throws ESBadParameterException {
        String paramValue = getAParam(hash, paramName, null);
        return clsParams.getEnumParam(paramName, enumClass, paramValue, paramDefault);
    }

    /**
     * Get Boolean value from a parameter container and a parameter name
     * 
     * @param hash
     *            a parameter container
     * @param paramName
     *            parameter name
     * @param defaultValue
     *            default value. If parameter value is null or empty
     * @return a boolean value
     * @throws ESBadParameterException
     *             if parameter value is different to (yes/no/true/false)
     */

    public boolean getBooleanParam(HashtableParams hash, String paramName, boolean defaultValue)
                                                                                                 throws ESBadParameterException {
        String paramValue = getAParam(hash, paramName, "");
        return clsParams.getBooleanParam(paramName, paramValue, defaultValue);

    }

    /**
     * Description of the Method
     *
     * @param request
     *            Description of the Parameter
     * @param strParam
     *            Description of the Parameter
     * @param strDefault
     *            Description of the Parameter
     * @return Description of the Return Value
     */
    protected String getRequestParam(
                                     HttpServletRequest request,
                                     String strParam,
                                     String strDefault) {
        String strRet = request.getParameter(strParam);
        if (strRet == null) {
            strRet = strDefault;
        }
        return strRet;
    }

    /**
     * @param name
     *            Le nom du cookie
     * @return La valeur du cookie
     */
    public static String getCookie(HttpServletRequest request, String name) {
        String strValue = "";
        Cookie[] cookies = request.getCookies();
        if (cookies != null && cookies.length > 0) {
            for (int i = 0; i < cookies.length; i++) {
                String strName = cookies[i].getName();
                if (strName.equalsIgnoreCase(name)) {
                    try {
                        strValue = URLDecoder.decode(cookies[i].getValue(),
                                                     clsStaticData.getDefaultEncoding());
                    }
                    catch (UnsupportedEncodingException e) {
                        clsStaticData.tra.error(e.getMessage(), e);
                    }
                    break;
                }
            }
        }
        if (strValue.equals("null")) {
            strValue = "";
        }
        return strValue;
    }

    protected void setUserCookies(HttpServletResponse response, String usercode, String password)
                                                                                                  throws Exception {
        String paramMaxage = clsStaticData.getParamString("LoginCookieMaxAge", "36000");
        int maxage = Integer.parseInt(paramMaxage);

        if (password == null) {
            password = "";
        }
        try {
            password = Encoding.encodeData(password, "UTF-8");
        }
        catch (Exception e) {
            clsStaticData.tra.error("EXCEPTION : failed to encode (UTF-8) : " + password);
            clsStaticData.tra.error(e.getMessage(),e);
            throw e;
        }
        if (maxage != 0) {
            setCookie(response, "usercode", usercode, maxage);
            setCookie(response, "passwd", password, maxage);
        }
    }

    protected void deleteUserCookies(HttpServletResponse response) throws Exception {
        String paramMaxage = clsStaticData.getParamString("LoginCookieMaxAge", "36000");
        int maxage = Integer.parseInt(paramMaxage);
        if (maxage != 0) {
            setCookie(response, "usercode", "", 0);
            setCookie(response, "passwd", "", 0);
        }
    }

    protected void setCookie(HttpServletResponse response, String name, String value, int maxage)
                                                                                                  throws Exception {
        // If a null value, delete the cookie
        if (value == null) {
            value = "";
            maxage = 0;
        }
        Cookie cookie = new Cookie(
                name,
                URLEncoder.encode(value, clsStaticData.getDefaultEncoding()));
        cookie.setMaxAge(maxage);
        response.addCookie(cookie);
    }

    /**
     * Recuperere le chemin d'excution physique (docBase)
     * 
     * @return path
     */
    public String getESPath() {
        return getESPath("");
    }

    /**
     * Recupere le chemin physique complet d'un fichier a partir de son chemin relatif au docBase
     * 
     * @param path
     * @return path
     */
    public String getESPath(String path) {
        return getServletContext().getRealPath("/" + path);
    }

    /**
     * Recupere le chemin physique complet d'un fichier
     * en supposant qu'il s'agit d'un chemin relatif
     * sinon
     * renvoi le chaine en entree
     * 
     * @param path
     * @return new path
     */
    public String getServerPath(String path) {
        String newPath;

        newPath = getESPath(path);
        if (!new FileUtil(newPath).exists()) {
            newPath = path;
        }

        return newPath;
    }

    /**
     * Renvoi le context d'execution de l'application
     * 
     * @param request
     * @return path
     */
    public String getContextPath(HttpServletRequest request) {
        return request.getContextPath();
    }

    /**
     * this function returns the user code from the dPortal cookie it is used
     * to allow a new connection without need to sign on again in the same day
     *
     * @param request
     *            Description of the Parameter
     * @return The user code
     */
    public static String getUserFromCookie(HttpServletRequest request) {
        return getCookie(request, "usercode");
    }

    public static String getPasswdFromCookie(HttpServletRequest request) {
        String str = getCookie(request, "passwd");

        str = Encoding.decodeData(str, "UTF-8");
        return str;
    }

    /**
     * This function wraps an xml object to a FreeMarker object
     *
     * @param strXml
     *            The XML string
     * @param strRS
     *            Description of the Parameter
     * @param shRoot
     *            Description of the Parameter
     */
    protected void xmlToFreeMarker(String strXml, String strRS, SimpleHash shRoot)
                                                                                   throws JDOMException,
                                                                                   IOException {
        // try {
        SAXBuilder builder;
        org.jdom.Document documentJDOM;
        builder = new SAXBuilder();

        // StringBufferInputStream buf = new StringBufferInputStream(strXml);
        // InputStreamReader reader = new InputStreamReader(buf, "UTF-8");
        // documentJDOM = builder.build(reader);
        strXml = strXml.replace('\u0000', " ".charAt(0));
        documentJDOM = builder.build(new StringReader(strXml));
        jDOMToFreeMarker(documentJDOM, strRS, shRoot);
        /*    } catch (Exception e) {
              showMessage(e);
            }*/
    }

    /**
     * This function wraps a JDOM object to a FreeMarker object
     *
     * @param documentJDOM
     *            The JDOM document
     * @param strRS
     *            The base SimpleHash name
     * @param shRoot
     *            The base SimpleHash
     */
    protected void jDOMToFreeMarker(
                                    org.jdom.Document documentJDOM,
                                    String strRS,
                                    SimpleHash shRoot) {
        @SuppressWarnings("deprecation") // SuppressWarningsFreeMarker
        TemplateModel model = new freemarker.ext.jdom.NodeListModel(documentJDOM);
        shRoot.put(strRS, model);
    }

    /**
     * sample : jDOM_toTemplateEngine_toString (doc, "servicemanager", strTemplateName, out,
     * Template.TemplateEngine.FreeMarker);
     * All the document issue from this method will have the root node call : fmroot for FreeMarker
     *
     * @param documentJDOM
     *            A Valid DOM object, containing the data
     *            param strRS Then name of the root template
     * @param strTemplateName
     *            Then name of the EverSuite template
     * @param out
     *            Where to write the instancieted HTML
     * @param engineType
     *            The type of the engine, many time freemarker : Template.TemplateEngine.FreeMarker
     * @throws Exception
     */
    protected void jDOM_toTemplateEngine_toString(
                                                  org.jdom.Document documentJDOM,
                                                  String strTemplateName,
                                                  PrintWriter out,
                                                  int engineType) throws Exception {

        SimpleHash shRoot;
        Template template;

        if (engineType > 1) {
            clsStaticData.tra.debug("engineType : " + engineType);
        }

        shRoot = new SimpleHash();
        jDOMToFreeMarker(documentJDOM, "fmroot", shRoot);
        shRoot.put("paginate", new Pagination());
        shRoot.put("select", new ListCode());
        template = new Template(strTemplateName);
        template.processByFM(shRoot, out);
    }

    protected void jDOM_toFreeMarker_toString(
                                              org.jdom.Document documentJDOM,
                                              String strTemplateName,
                                              PrintWriter out) throws Exception {
        jDOM_toTemplateEngine_toString(documentJDOM,
                                       strTemplateName,
                                       out,
                                       Template.TemplateEngine.FREEMARKER);
    }

    public String getRenderType(clsParams params) {
        XMLUtil xmlutil = new XMLUtil();
        return xmlutil.getMimeContentFromExtension(params.getParam("RenderType"),
                                                   params.getRespObj());

    }

    /**
     * Process a XML stream to display it in PDF format
     *
     * @param strXML
     *            The XML string to transform in PDF
     * @param strHtm
     *            The current clsParams object
     * @param params
     *            The data commming from servlet
     * @throws Exception
     */
    public void renderFO(String strXML, String strHtm, clsParams params) throws Exception {
        XMLUtil xmlutil = new XMLUtil();
        int npp;
        float zf;
        npp = 1;
        zf = 1.0f;

        String npps = params.getParam("NumberOfPagesPerSheet");
        String zos = params.getParam("ZoomFactor");

        if (zos != null) {
            try {
                zf = Float.parseFloat(zos.trim());
            }
            catch (NumberFormatException nfe) {
                zf = 1.0f;
            }
        }
        if (npps != null) {
            try {
                npp = Integer.parseInt(npps.trim());
            }
            catch (NumberFormatException nfe) {
                npp = 1;
            }
            if (npp >= 16) {
                npp = 16;
            }
            else if (npp >= 9) {
                npp = 9;
            }
            else if (npp >= 8) {
                npp = 8;
            }
            else if (npp >= 4) {
                npp = 4;
            }
            else if (npp >= 2) {
                npp = 2;
            }
            else {
                npp = 1;
            }
        }

        if ((npp > 1) || (zf != 1f)) {
            xmlutil.renderFOAndResize(strXML,
                                      strHtm,
                                      npp,
                                      zf,
                                      params.getOutputStream(),
                                      getRenderType(params));
        }
        else {
            xmlutil.renderFO(strXML, strHtm, params.getOutputStream(), getRenderType(params));
        }

    }

    /**
     * Description of the Method
     *
     * @param params
     *            Description of the Parameter
     */
    protected void fmProcess(clsParams params) {
        try {
            Template tmpl = new Template();
            tmpl.setText(params.getTmplText());
            PrintWriter out = params.getPrintWriter();
            tmpl.processByFM(params.getFMRoot(), out);
        }
        catch (Exception e) {
            getMsg(params).showMessage(e);
        }
    }

    /**
     * Description of the Method
     *
     * @param params The current clsParams object
     * @param documentJDOM The JDOM document to integrate
     * @param rs The name of the FreeMarker Root
     */
    protected boolean processXML(clsParams params, org.jdom.Document documentJDOM, String rs) {
        return processXML(params, documentJDOM, rs, CurrentESSession.getEncoding());
    }
    /**
     * Description of the Method
     *
     * @param params The current clsParams object
     * @param documentJDOM The JDOM document to integrate
     * @param rs The name of the FreeMarker Root
     */
    protected boolean processXMLRespEncoding(clsParams params, org.jdom.Document documentJDOM, String rs) {
        return processXML(params, documentJDOM, rs, null);
    }
    /**
     * Description of the Method
     *
     * @param params The current clsParams object
     * @param documentJDOM The JDOM document to integrate
     * @param rs The name of the FreeMarker Root
     * @param encoding better encoding is null to use response encoding
     */
    private boolean processXML(clsParams params, org.jdom.Document documentJDOM, String rs, String encoding) {
        boolean bRet = false;
        try {
            String strFormType = params.getFormType();

            if (params.getFormType().equalsIgnoreCase("FM")) {
                SimpleHash shRoot = params.getFMRoot();
                jDOMToFreeMarker(documentJDOM, rs, shRoot);
                fmProcess(params);
            }
            else {
                if (encoding == null || encoding.isEmpty()) {
                    encoding = params.getRespObj().getCharacterEncoding();
                }
                XMLOutputter outputter = clsJDOM.getXMLOutPutter("   ", true, encoding);
                String xml = outputter.outputString(documentJDOM);
                String template = new Template().removeParamsBlock(params.getTmplText(), STR_PARAMS);
                if (strFormType.equalsIgnoreCase("XML")) {
                    params.getPrintWriter().println(xml);
                }
                else if (strFormType.equalsIgnoreCase("XSL")) {
                    new XMLUtil().transform(xml, template, params.getPrintWriter());
                }
                else if (strFormType.equalsIgnoreCase("XSLFO")) {
                    renderFO(xml, template, params);
                }
            }
            bRet = true;
        }
        catch (Exception e) {
            getMsg(params).showMessage(e);
        }
        return bRet;
    }

    /**
     * Description of the Method
     *
     * @param params
     *            The current clsParams object
     * @param xml
     *            The XML document to parse
     * @param rs
     *            The name of the FreeMarker Root
     */
    protected boolean processXML(clsParams params, String xml, String rs) {
        boolean bRet = false;
        try {
            String strFormType = params.getFormType();
            String strTmplName = params.getTmplName();
            if (strTmplName.toLowerCase().endsWith(".vm")) {
                VelocityContext context = new VelocityContext();
                String template = new Template().removeParamsBlock(params.getTmplText(), STR_PARAMS);
                SAXBuilder builder = new SAXBuilder();
                Document doc = builder.build(new StringReader(xml));
                // SimpleHash shRoot = params.getFMRoot();
                // TemplateModel model = new freemarker.ext.jdom.NodeListModel(doc);
                // shRoot.put(rs, model);
                context.put("root", doc.getRootElement());
                // context.put("root", model);
                Velocity.init();
                Velocity.evaluate(context, params.getPrintWriter(), "velocity", template);
            }
            else if (params.getFormType().equalsIgnoreCase("FM")) {
                SimpleHash shRoot = params.getFMRoot();
                xmlToFreeMarker(xml, rs, shRoot);
                fmProcess(params);
            }
            else {
                String template = new Template().removeParamsBlock(params.getTmplText(), STR_PARAMS);
                if (strFormType.equalsIgnoreCase("XML")) {
                    PrintWriter out = params.getPrintWriter();
                    if (xml.indexOf('<') != -1 && xml.indexOf('>') != -1) {
                        out.println(xml);
                    }
                    else {
                        out.print(xml); // Case of the date.dfl result: must not be ended with newline
                    }
                }
                else if (strFormType.equalsIgnoreCase("XSL")) {
                    PrintWriter out = params.getPrintWriter();
                    new XMLUtil().transform(xml, template, out);
                }
                else if (strFormType.equalsIgnoreCase("XSLFO")) {
                    renderFO(xml, template, params);
                }
            }
            bRet = true;
        }
        catch (Exception e) {
            getMsg(params).showMessage(e);
        }
        return bRet;
    }

    public void ShowException(clsParams params, Exception exception) {
        ShowException(params, "", exception);
    }

    /**
     * @param params
     * @param defaultTemplate
     * @param exception
     * @deprecated
     */
    public void ShowESException(clsParams params, String defaultTemplate, ESException exception) {
        ShowException(params, defaultTemplate, exception);
    }

    public void ShowException(clsParams params, String defaultTemplate, Exception exception) {
        try {
            Document errorDocument = new Document();
            Element rootElement = new Element("error");

            String message = null;
            if ( exception instanceof ESInteractiveException) {
                ESException esException = (ESException) exception;
                Element codeElt = new Element("code");
                codeElt.addContent(StringEscapeUtils.escapeHtml(esException.getMsgCode()));
                rootElement.addContent(codeElt);

                message = clsMessage.buildMessageString(((ESException) exception).getMsgCode(), esException.getMsgArgs());
            }
            else {
                if ( exception instanceof ESException) {
                    message = ((ESException)exception).getSafeMessage();
                }
                else {
                    message = exception.getMessage();
                }
                if (message == null) {
                    StackTraceElement[] arrayStack = exception.getStackTrace();
                    if (arrayStack != null && arrayStack.length > 0) {
                        message = arrayStack[0].toString();
                    }
                    else {
                        message = "Unexpected Exception";
                    }
                }
                if (! (exception instanceof ESException)) {
                    message = StringEscapeUtils.escapeHtml(message);
                }
                message = new clsMessage().securityCheckMessage(null, message);
            }
            clsStaticData.tra.error((message.startsWith("***")) ? message : "*** " + message, exception);

            if (exception instanceof ESInteractiveException) {
                rootElement.setAttribute("interactive", "true");
            }
            Element messageElt = new Element("message");
            messageElt.addContent(new CDATA(message));
            rootElement.addContent(messageElt);

            Element detailsElt = new Element("details");
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            exception.printStackTrace(pw);
            String details = sw.toString();

            if (clsStaticData._SecurityParams.displayErrorMessage()) {
                detailsElt.addContent(new CDATA(details));
            }
            rootElement.addContent(detailsElt);

            errorDocument.setRootElement(rootElement);

            String tplError = params.getRequestParam("TemplateError", defaultTemplate);
            params.setTemplate(tplError);
            processXML(params, errorDocument, "error");

        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }
    }

    /**
     * Description of the Method
     *
     * @param params
     *            Description of the Parameter
     */
    protected void doRedirect(clsParams params) {
        String strRedirect = "";
        strRedirect = params.getRequestParam("redirect", "");
        if (strRedirect.equals("") || strRedirect.equalsIgnoreCase("UseSession")) {
            strRedirect = params.getSessionValue("ComingFrom", "");
        }
        if (strRedirect.equals("") || strRedirect.equalsIgnoreCase("LastURL")) {
            strRedirect = params.getSessionValue("LastURL", "");
        }
        if (!strRedirect.equals("")) {
            strRedirect = replaceSemiColumnInRedirect(strRedirect);
        }
        doRedirect(params, strRedirect, false, false);
    }

    private Map<String, String> getQueryMap(String query) {
        String[] params = query.split("&");
        Map<String, String> map = new HashMap<String, String>();
        for (String param : params) {
            String name = param.split("=")[0];
            String value = param.split("=")[1];
            map.put(name, value);
        }
        return map;
    }

    protected void doRedirect(
                              clsParams params,
                              String strRedirect,
                              boolean bEncodeRedirectURL,
                              boolean bForward) {
        try {
            boolean bFile = false;
            if (bForward) {
                String sFilePath = clsStaticData.getResource(strRedirect);
                if (new File(sFilePath).exists()) {
                    bFile = true;
                    Pattern pgwt = Pattern.compile("^(\\/)?apps\\/\\w+\\/(t|T)emplates\\/gwt\\/index\\.html$");
                    Matcher mgwt = pgwt.matcher(strRedirect);
                    if (mgwt.find()) {
                        bFile = false;
                        strRedirect = "ShowPage?Template=" + strRedirect;
                    }
                }
            }

            if (!bFile && bForward) {
                boolean bAddCSRFId = true;
                String query = null;
                int idx = strRedirect.indexOf("?");
                if (idx > 0) {
                    query = strRedirect.substring(idx + 1);
                }
                if (query != null) {
                    Map<String, String> map = getQueryMap(query);
                    Set<String> keys = map.keySet();
                    for (String key : keys) {
                        if (key.equals(STR_CSRFId)) {
                            bAddCSRFId = false;
                        }
                        params.getReqObj().setAttribute(key, map.get(key));
                    }
                }
                params.getReqObj().removeAttribute("redirect");
                if (bAddCSRFId) {
                    params.getReqObj().setAttribute(STR_CSRFId, CurrentESSession.getCSRFId());
                }
                RequestDispatcher rd = params.getReqObj().getRequestDispatcher(strRedirect);
                rd.forward(params.getReqObj(), params.getRespObj());
            }
            else {
                HttpServletResponse response = params.getRespObj();
                if (bEncodeRedirectURL) {
                    strRedirect = response.encodeRedirectURL(strRedirect);
                }
                response.sendRedirect(strRedirect);
            }
        }
        catch (Exception e) {
            showMessage(params, e);
        }
    }

    /**
     * @param strRedirect
     * @return redirect string after replacing semi column
     */
    protected String replaceSemiColumnInRedirect(String strRedirect) {
        StringUtil stru = new StringUtil();
        int endIndex = strRedirect.indexOf("ContextParams");
        // bug#63642 only the ';' before ContextParams are replaced
        if (endIndex > -1) {
            strRedirect = stru.replace(strRedirect.substring(0, endIndex),
                                       ";",
                                       "&").concat(strRedirect.substring(endIndex));
        }
        else {
            strRedirect = stru.replace(strRedirect, ";", "&");
        }
        return strRedirect;
    }

    /**
     * Send file on the outputstream avalaible in clsParams.
     * 
     * @param file
     * @param params
     * @throws Exception
     */
    protected void sendFile(File file, clsParams params) throws Exception {
        sendFile(file, params, false);
    }

    protected void sendFile(File file, clsParams params, boolean asAttachment) throws Exception {
        long lFileSize = 0;
        InputStream in = new FileInputStream(file);// uri.getStream();
        String returnName = params.getRequestParam(AisParams.PARAM_DISPDOC_NAME, file.toString());
        // set a customised file name , and if not found get the default name

        byte[] b = new byte[MAX_BUF_SIZE];
        int byteRead = 0;
        String mimeStr = MimeUtil.getMimeFromFileName(returnName.toLowerCase());
        if (mimeStr == null) {
            mimeStr = MimeUtil.APPLICATION_OCTET_STREAM;
        }
        clsStaticData.tra.debug("Send directly to stream - file type  " + mimeStr + " FileUri : " + returnName);
        HttpServletResponse response = params.getRespObj();
        ServletOutputStream out = response.getOutputStream();

        returnName = returnName.substring(returnName.lastIndexOf(File.separator) + 1);
        String headerStr = "inline" + ";filename=" + returnName;
        if (asAttachment) {
            headerStr = "attachment" + ";filename=" + returnName;
        }
        response.setContentType(mimeStr);
        response.setHeader("Content-Disposition", headerStr);
        while ((byteRead = in.read(b, 0, MAX_BUF_SIZE)) != -1) {
            lFileSize += byteRead;
            out.write(b, 0, byteRead);
        }
        clsStaticData.tra.debug("lFileSize : " + String.valueOf(lFileSize));
        in.close();
        out.close();

    }

    public class HttpServletResponseCSRF extends HttpServletResponseWrapper {
        public HttpServletResponseCSRF(HttpServletResponse response) {
            super(response);
        }

        @Override
        public void sendRedirect(String arg0) throws IOException {
            if (Template.isCSRFVerify()) {
                if (arg0.contains("${CSRFId}")) {
                    arg0 = arg0.replace("${CSRFId}",
                                        CurrentESSession.getAttributeString(STR_CSRFId, ""));
                }
                else {
                    Pattern p2 = Pattern.compile("(.*\\?)");
                    Matcher m2 = p2.matcher(arg0);
                    if (!arg0.equalsIgnoreCase("start")) {
                        if (m2.find()) {
                            arg0 = m2.replaceAll("$1" + "CSRFId=" + CurrentESSession.getAttributeString(STR_CSRFId,
                                                                                                        "") + "&");
                        }
                        else {
                            arg0 += "?CSRFId=" + CurrentESSession.getAttributeString(STR_CSRFId,
                                                                                     "");
                        }
                    }
                }
            }

            super.sendRedirect(arg0);

        }
    }

    public static String getUploadedFilePath(clsParams params, String exceptionMessage)
                                                                                        throws Exception {
        String sReturn = "";
        Enumeration<String> enumObj = params.getUploadedFileNames();
        if (enumObj.hasMoreElements()) {
            sReturn = enumObj.nextElement();
        }
        if ((sReturn.length() == 0) && (exceptionMessage != null)) {
            throw new ESException(exceptionMessage, null);
        }
        return sReturn;

    }

}
