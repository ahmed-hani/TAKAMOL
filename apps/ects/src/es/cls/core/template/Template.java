/*
 */
package es.cls.core.template;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.Arrays;
import java.util.Date;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringEscapeUtils;
import org.apache.commons.lang.StringUtils;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.JDOMException;
import org.jdom.input.SAXBuilder;

import es.cls.archives.ArchivesService;
import es.cls.core.CoreService;
import es.cls.core.ESClass;
import es.cls.core.HashtableParams;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.fs.FileUtil;
import es.cls.core.fs.PathUtil;
import es.cls.core.net.Route;
import es.cls.core.security.right.Actor;
import es.cls.core.security.right.GenericRightManager;
import es.cls.core.security.right.RightItem;
import es.cls.core.security.right.RightManager;
import es.cls.core.service.Service;
import es.cls.core.service.ServiceImpl;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.tools.ESException;
import es.cls.core.tools.ESRightException;
import es.cls.core.tools.HashtableES;
import es.cls.core.tools.MimeUtil;
import es.cls.core.tools.MiscTool;
import es.cls.core.tools.TimedHashtable;
import es.cls.core.tools.TimedHashtable.ValidationCallBack;
import es.cls.core.tools.xml.XMLUtil;
import freemarker.template.Configuration;
import freemarker.template.SimpleHash;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;
import freemarker.template.TemplateModel;

/**
 * <br/>
 * $Revision: 1.92.2.2 $ <br/>
 * $Date: 2016/07/01 13:14:36 $
 */
public class Template extends ESClass {

    public static boolean ISREFERERVERIFY = false;
    public static boolean isCSRFVerify    = false;

    public static final class ConstantesTemplate {
        public static final String INCBEG      = "${inc#";
        public static final String INCEND      = "#}";
        public static final String TESTBEG     = "test=";
        public static final String TESTTRUEBEG = "testTrue=";
        public static final String TESTEND     = "#";
    }

    private String                             strNewLine      = "\n";
    private HttpServletRequest                 request;
    private HttpServletResponse                response;
    private String                             strTemplateText = "";
    private String                             strTemplateName = "";
    private String                             strFormType     = "XML";
    private String                             strContentType;


    private static String                      userCssName     = null;
    private static HashtableES<String, String> HTMAP           = null;
    private static TimedHashtable              HTCACHE         = new TimedHashtable( 10000, new TemplateValidation());

    
    /**
     * Constructor with Http objects
     *
     * @param request
     *            The http request object
     * @param response
     *            The http response object
     */
    public Template(HttpServletRequest request, HttpServletResponse response) {
        super();
        strContentType = clsParams.CONTENT_TYPE_HTML + CurrentESSession.getEncoding();
        this.request = request;
        this.response = response;
        htParams = new HashtableParams();
        loadMap();
    }

    /**
     * Constructor with the params Hashtable
     *
     * @param params
     *            The parameter Hastable object
     */
    public Template(HashtableParams params) {
        super();
        strContentType = clsParams.CONTENT_TYPE_HTML + CurrentESSession.getEncoding();
        this.htParams = params;
        loadMap();
    }

    /**
     * Constructor with Http and params objects
     *
     * @param params
     *            The parameter Hastable object
     * @param request
     *            The http request object
     * @param response
     *            The http response object
     */
    public Template(HashtableParams params, HttpServletRequest request, HttpServletResponse response) {
        super();
        strContentType = clsParams.CONTENT_TYPE_HTML + CurrentESSession.getEncoding();
        this.htParams = params;
        this.request = request;
        this.response = response;
        loadMap();
    }
    
    public static class TemplateEngine {
        public static int FREEMARKER = 0;

        public static int VELOCITY   = 1;
    }

    /**
     * Constructor
     */
    public Template() {
        super();
        strContentType = clsParams.CONTENT_TYPE_HTML + CurrentESSession.getEncoding();
        htParams = new HashtableParams();
        loadMap();
    }

    public Template(String strTemplateName) throws Exception {
        super();
        strContentType = clsParams.CONTENT_TYPE_HTML + CurrentESSession.getEncoding();
        htParams = new HashtableParams();
        loadMap();
        load(strTemplateName);
    }

    public String getTemplateName() {
        return strTemplateName;
    }



    public static boolean isRefererVerify() {
        return ISREFERERVERIFY;
    }

    public static void setRefererVerify(boolean isRefererVerify) {
        Template.ISREFERERVERIFY = isRefererVerify;
    }

    public static boolean isCSRFVerify() {
        return isCSRFVerify;
    }

    public static void setCSRFVerify(boolean isCSRFVerify) {
        Template.isCSRFVerify = isCSRFVerify;
    }

    public HttpServletRequest getRequest() {
        return this.request;
    }

    public HttpServletResponse getResponse() {
        return this.response;
    }

    /**
     * Load the objects from the file system and the corresponding table
     *
     * @param bClear
     *            If true, forces this class to reload the objects
     * @throws Exception
     */
    public static void loadMap(boolean bClear) throws Exception {
        if (bClear) {
            if (clsStaticData._SecurityParams.mayReloadTemplateMap()) {
                HTMAP.clear();
            }
            loadMap();
        }
    }

    public static void clearCache() {
        HTCACHE.clear();
    }

    /**
     * Load the objects from the file system and the corresponding table
     *
     *
     */
    public static void loadMap() {
        // If no security involved
        if (clsStaticData._SecurityParams.mayReloadTemplateMap()) {
            // The reload servlet clears the HashMap, so reload it only if its size is zero.
            // If size is not zero, it is a memory cache, do not need to be reloaded.
            if (HTMAP != null && HTMAP.size() > 0)
                return;
        }
        // If security prevent the reload
        else {
            // Just load it the first time, when the reference is null
            if (HTMAP != null)
                return;
        }

        clsStaticData.tra.debug(clsStaticData.getContextPath() + "/conf/TemplateMap.xml");
        File file = new File(clsStaticData.getContextPath() + "/conf/TemplateMap.xml");
        if (!file.exists()) {
            HTMAP = new HashtableES<String, String>();
            return;
        }

        // create static objects
        HTMAP = new HashtableES<String, String>();

        // read the objects from the file system
        try {
            SAXBuilder bld = new SAXBuilder();
            Document doc = bld.build(file);
            List<Element> lst = doc.getRootElement().getChildren("template");
            for (int i = 0; i < lst.size(); i++) {
                Element elt = lst.get(i);
                String strStd = elt.getChildTextTrim("standard");
                String strNew = elt.getChildTextTrim("new");
                if (strStd != null && strNew != null) {
                    HTMAP.put(strStd, strNew);
                }
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }
    }

    /**
     * Load a template and process it using some private methods
     *
     * @param strTemplate
     *            The template name
     *            return The template text
     * @throws Exception
     */
    public void load(String strTemplate) throws Exception {
        load(strTemplate, false);
    }

    public void load(String strTemplate, boolean onlyWebAppTemplates) throws Exception {

        if (strNewLine.equals("")) {
            if (System.getProperty("os.name").startsWith("Windows"))
                strNewLine = "\r\n";
        }
        // replace the standard template name by the specific one

        String strFileTmpl = HTMAP.get(strTemplate);
        if (strFileTmpl != null) {
            clsStaticData.tra.info(strTemplate + " --> " + strFileTmpl);
        }
        else {
            strFileTmpl = strTemplate;
        }

        if (strFileTmpl.indexOf(".") == -1) {
            strFileTmpl = strFileTmpl + ".htm";
        }
        strTemplateName = strFileTmpl;
        File file = getFile(strFileTmpl, onlyWebAppTemplates);
        load(file);
    }

    public void load(File file) throws Exception {
        FileUtil fTemplate = new FileUtil(file);
        String strContent = "";
        boolean useCache;
        if (clsStaticData._serviceManager == null) {
            useCache = clsStaticData.getParamString("TemplateCache").equals("yes");
        }
        else {
            useCache = ((ServiceImpl) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_CORE))).getParamValue("TemplateCache",
                                                                                                                                    "").equals("yes");
        }
        if (useCache) {
            ContentDate cd = (ContentDate) HTCACHE.get(fTemplate.getAbsolutePath());
            if (cd != null) {
                strContent = cd.getContent();
                clsStaticData.tra.debug("Use cache for template : " + strTemplateName);
            }
        }
        prepSessionHT();
        if (strContent == null || strContent.length() == 0) {
            String strTE = clsStaticData.getCoreParamString("TemplateEncoding", "ISO-8859-1");
            if (request != null) {
                String strTE2 = request.getParameter("TemplateEncoding");
                if (strTE2 != null && !strTE2.equals(""))
                    strTE = strTE2;
            }
            fTemplate.setEncoding(strTE);
            strContent = fTemplate.getContent();

            // strContent = "<!-- " + peelOffName(strTemplate) + " -->" + CR +
            // strContent;
            // le tout début d'un fluxemel doit être "<?xml ..." sinon sax plante =>
            // le nom du template est ajouté à la fin...
            String strIncName = clsStaticData.getCoreParamString("TMPL_IncludeName", "no");
            String strIncQryString = getRequestParam("javax.servlet.include.query_string", "");
            if (strIncQryString.equals("") && strIncName.equals("yes")) {
                strContent = strContent + strNewLine + "    <!-- " + peelOffName(strTemplateName) + " -->";
            }
            // use the language direction to change the html tag "dir" attribute
            // prepSessionHT();
            String strLang = getSessionValue("language", "FR");
            if (clsStaticData.getParamString(strLang + "-DIR", "").equalsIgnoreCase("rtl")) {
                String strLowCont = strContent.toLowerCase();
                int p1 = strLowCont.indexOf("<html");
                if (p1 > -1) {
                    strContent = strContent.substring(0, p1 + 5) + " dir=\"rtl\" " + strContent.substring(p1 + 5);
                }
            }
            if (useCache) {
                HTCACHE.put(fTemplate.getAbsolutePath(), new ContentDate(strContent, new Date()));
            }
        }
        // Verify if the parameter core-contexturl is valid
//        if (CoreService.getInstance().checkCoreContextUrl()) {
//            clsStaticData.tra.debug("'core-contexturl' parameter is valid");
//        }
//        else {
//            clsStaticData.tra.error("'core-contexturl' parameter is not valid");
//        }
        // Set absolute path in link href
        // Execute before static data replacement
        if (isRefererVerify() || isCSRFVerify()) {
            if (CoreService.getInstance().isUrlcoreExist()) {
                Pattern pcss = Pattern.compile("(?i)(<link\\s.*href=\")(.*)(\".*/?>)");
                Matcher mcss = pcss.matcher(strContent);
                StringBuffer sb = new StringBuffer();
                while (mcss.find()) {
                    String href = mcss.group(2);
                    if (!href.startsWith("${sd.core-contexturl}") && !href.startsWith("${sd.ContextName}")) {
                        mcss.appendReplacement(sb, "$1\\${sd.core-contexturl}/$2$3");
                    }
                }
                mcss.appendTail(sb);
                strContent = sb.toString();
            }
            else {
                clsStaticData.tra.warn("PRSSI can be exploited, 'core-contexturl' parameter contains URL which does not exist");
            }
        }
        String strAllParams = getRequestParam("AllParams", "yes");
        if (strAllParams.equalsIgnoreCase("yes")) {
            strContent = fillESVariables(strContent);
            /*if (request == null) {
                strContent = getTransContent(htParams, strContent);
            }
            else {
                strContent = getTransContent(request, response, strContent);
            }*/
        }
        strTemplateText = strContent;

        // check content and form types
        Boolean bCheck = false;
        boolean isXSL = false;
        if (strTemplateText.indexOf("<xsl:stylesheet") != -1) {
            isXSL = true;
            if (strTemplateText.indexOf("http://www.w3.org/1999/XSL/Format") != -1) {
                strFormType = "XSLFO";
            }
            else {
                strFormType = "XSL";
                strContentType = clsParams.CONTENT_TYPE_HTML + CurrentESSession.getEncoding();
            }
            if (strTemplateText.contains("includesecurity")) {
                bCheck = true;
            }
        }
        else {
            strFormType = "FM";
            strContentType = clsParams.CONTENT_TYPE_HTML + CurrentESSession.getEncoding();
            int iPos = strTemplateName.toUpperCase().indexOf(".RTF");
            int lnTemplate = strTemplateName.length();
            if ((0 <= iPos) && (4 + iPos == lnTemplate)) {
                strContentType = MimeUtil.APPLICATION_MSWORD; // RTF
            }
            if (strTemplateName.toUpperCase().endsWith(".TXT")) {
                strContentType = MimeUtil.TEXT_PLAIN + "; charset=" + CurrentESSession.getEncoding();
            }
        }
        if (isRefererVerify() || isCSRFVerify()) {
            if (!strTemplateText.contains("donotincludesecurity") || bCheck) {

                String csrfid = CurrentESSession.getCSRFId();

                String sCoreContextUrl = "";
                if (this.strTemplateName.startsWith("apps/esci/")) {
                    sCoreContextUrl = clsStaticData.getESContext()+"/";
                }
                if (strTemplateText.toUpperCase().contains("</HEAD>")) {
                    strTemplateText = strTemplateText.replaceFirst("(?i)(</head)",
                                                                   "<script src=\""+sCoreContextUrl+"ShowPage?Template=scripts/security.js" + (isXSL ? "&#38;" : "&") + "CSRFId=" + csrfid + "\"></script>$1");
                }
                else {
                    strTemplateText = strTemplateText.replaceFirst("(?i)(</html)",
                                                                   "<script src=\""+sCoreContextUrl+"ShowPage?Template=scripts/security.js" + (isXSL ? "&#38;" : "&") + "CSRFId=" + csrfid + "\"></script>$1");
                }

                Pattern p1 = Pattern.compile("(?i)(href\\s*=\\s*[\"'])(.*?\\?)");
                Matcher m1 = p1.matcher(strTemplateText);
                strTemplateText = m1.replaceAll("$1$2CSRFId=" + csrfid + (isXSL ? "&#38;" : "&"));

                Pattern p2 = Pattern.compile("(?i)(src\\s*=\\s*[\"'])(.*?\\?)");
                Matcher m2 = p2.matcher(strTemplateText);
                strTemplateText = m2.replaceAll("$1$2CSRFId=" + csrfid + (isXSL ? "&#38;" : "&"));

                Pattern p3 = Pattern.compile("(?i)(</FORM>)");
                Matcher m3 = p3.matcher(strTemplateText);
                strTemplateText = m3.replaceAll("<input type=\"hidden\" name=\"CSRFId\" value=\"" + csrfid + "\"/>$1");

                //MBA
                Pattern p4 = Pattern.compile("(?i)(src\\s*=\\s*[\"'])(?!.*?\\?)(.+?\\.js\\b)");
                Matcher m4 = p4.matcher(strTemplateText);
               // strTemplateText = m4.replaceAll("$1$2?CSRFId=" + csrfid);

                Pattern p5 = Pattern.compile("(?i)(data\\s*=\\s*[\"'])(.*?\\?)");
                Matcher m5 = p5.matcher(strTemplateText);
                strTemplateText = m5.replaceAll("$1$2CSRFId=" + csrfid + (isXSL ? "&#38;" : "&"));

                Pattern pgwt = Pattern.compile("^(\\/)?apps\\/\\w+\\/(t|T)emplates\\/gwt\\/index\\.html$");
                Matcher mgwt = pgwt.matcher(this.strTemplateName);
                if (mgwt.find()) {
                    strTemplateText = strTemplateText.replaceAll("../../../../gwt", "gwt");
                }

            }
        }
    }

    /**
     *
     * @param strFileTmpl
     * @return
     *
     *         Si on n'arrive pas à trouver le chemin sous Templates on suppose que
     *         l'utilisateur a spécifié son chemin en absolu à partir de la
     *         racine EverSuite<br/>
     *         Ceci est particulièrement utilisé avec un serveur WebSphere qui
     *         n'autorise pas la résolution des fichiers en relatif, ce qui
     *         exclut de citer des chemins comme
     *         GetRecords?Templates=../scripts/TTFunctions.js
     *         que l'on remplacera par
     *         GetRecords?Templates=/scripts/TTFunction.js
     */
    public File getFile(String strFileTmpl, boolean onlyWebAppTemplates) throws Exception {
        String strAbsoluteFileName = null;
        File fTemplate;
        String ftpls = clsStaticData.getParamString("ForbiddenFoldersForTemplates",
                                                    "WEB-INF,docs,META-INF");
        String[] tpls = ftpls.split(",");
        List<String> forbidden = Arrays.asList(tpls);

        try {
            if (strFileTmpl.startsWith(clsStaticData.getContextPath())) {
                strAbsoluteFileName = strFileTmpl;
            }
            else if (strFileTmpl.startsWith("../") && request != null && clsParams.getRequestedServletPath(request).startsWith("/apps")) {
                strAbsoluteFileName = PathUtil.getAbsolutePath(clsParams.getRequestedServletPath(request),
                                                               strFileTmpl);
            }
            else {
                strAbsoluteFileName = clsStaticData.getServerPath(clsStaticData.getContextPath() + "/Templates/" + strFileTmpl);
            }

            String csrfid = "";
            if (request != null) {
                csrfid = CurrentESSession.getCSRFId(request.getSession());
            }

            if (strAbsoluteFileName.endsWith("?CSRFId=" + csrfid)) {
                strAbsoluteFileName = strAbsoluteFileName.substring(0,
                                                                    strAbsoluteFileName.indexOf("?CSRFId="));
            }
        }
        catch (Exception e) {
            strAbsoluteFileName = null;
        }

        if (strAbsoluteFileName == null || !new File(strAbsoluteFileName).exists()) {
            try {
                StringBuffer strRoot;

                strRoot = new StringBuffer(clsStaticData.getContextPath());
                if (!strFileTmpl.startsWith("/")) {
                    strRoot.append("/");
                }
                strRoot.append(strFileTmpl);
                strAbsoluteFileName = clsStaticData.getServerPath(strRoot.toString());
            }
            catch (Exception e) {
                strAbsoluteFileName = strFileTmpl;
                clsStaticData.tra.warn(strFileTmpl);
            }
        }

        fTemplate = new File(strAbsoluteFileName);
        if (onlyWebAppTemplates) {
            try {
                String basePath = clsStaticData.getServerPath("");
                String canonicPath = fTemplate.getCanonicalPath();

                if (!canonicPath.startsWith(basePath)) {
                    throw new SecurityException(
                            MiscTool.replaceESBasicVariables("cannotLoadTemplateFromOutsideOfWebapp"));
                }
                else {
                    String cleaned = canonicPath.substring(basePath.length());
                    cleaned = cleaned.replaceAll("\\\\", "/");
                    int pos = cleaned.indexOf("/", 1);
                    if (pos < 0) {
                        throw new SecurityException(
                                MiscTool.replaceESBasicVariables("cannotLoadTemplate"));
                    }
                    cleaned = cleaned.substring(1, pos);
                    if (forbidden.contains(cleaned)) {
                        throw new SecurityException(
                                MiscTool.replaceESBasicVariables("cannotLoadTemplate"));
                    }
                }
            }
            catch (IOException e) {
            }
        }
        return fTemplate;
    }

    public String fillESVariables(String content) throws Exception {
        return fillESVariablesEscapeHTMLJS(content, true);
    }

    public String fillESVariablesEscapeHTMLJS(String content, boolean escapeHTMLJS) throws Exception {
        String lang = CurrentESSession.getPreferedUserLanguage();
        StringBuffer text = new StringBuffer(content);
        int[] arr = new int[10];
        int nbr = 0;

        int start = 0;
        while (true) {
            int p = indexOf(text, "${", start);
            if (p == -1)
                break;
            int cb = indexOf(text, "}", p);
            if (cb == -1)
                break;

            // si ${..} imbriqué, il faut le traiter avant. Donc il faut sauvegarder
            // la position courante pour pouvoir revenir là-dessus
            int mid = indexOf(text, "${", p + 1);
            if (mid > -1 && mid < cb) {
                arr[nbr] = p;
                start = p + 1;
                nbr++;
                continue;
            }

            // remplacer la variable par sa valeur
            String value = getVariableValue(text, p, cb, lang, escapeHTMLJS);
            if (value != null && !value.startsWith("${")) {
                text.replace(p, cb + 1, value);
            }
            else {
                if (nbr > 0)
                    text.replace(p, cb + 1, "");
            }

            // si position sauvegardée, revenir en arrière pour la traiter
            if (nbr > 0) {
                start = arr[nbr - 1];
                nbr--;
            }
            else {
                start = p + 1;
            }
        }

        return text.toString();
    }

    public String fillJasperVariables(String content) throws Exception {
        String lang = CurrentESSession.getPreferedUserLanguage();
        StringBuffer text = new StringBuffer(content);
        int[] arr = new int[10];
        int nbr = 0;

        int start = 0;
        while (true) {
            int p = indexOf(text, "$P{", start);
            if (p == -1)
                break;
            int cb = indexOf(text, "}", p);
            if (cb == -1)
                break;

            // si ${..} imbriqué, il faut le traiter avant. Donc il faut sauvegarder
            // la position courante pour pouvoir revenir là-dessus
            int mid = indexOf(text, "$P{", p + 1);
            if (mid > -1 && mid < cb) {
                arr[nbr] = p;
                start = p + 1;
                nbr++;
                continue;
            }

            // remplacer la variable par sa valeur
            String value = getVariableValue(text, p, cb, lang, true);
            if (value != null && !value.startsWith("$P{")) {
                text.replace(p, cb + 1, value);
            }
            else {
                if (nbr > 0)
                    text.replace(p, cb + 1, "");
            }

            // si position sauvegardée, revenir en arrière pour la traiter
            if (nbr > 0) {
                start = arr[nbr - 1];
                nbr--;
            }
            else {
                start = p + 1;
            }
        }

        return text.toString();
    }

    private String getVariableValue(
                                    StringBuffer text,
                                    int pIdx,
                                    int cbIdx,
                                    String lang,
                                    boolean escapeHTMLJS) throws Exception {
        String ret = null;
        String var = text.substring(pIdx, cbIdx + 1);
        if (var.startsWith("${addon(")) {
            String sTemplateText = "";
            String sAddonParams = var.substring(8, var.length() - 2);
            sAddonParams = fillESVariables(sAddonParams);
            String[] arrayAddonParams = sAddonParams.split(",");
            if (arrayAddonParams != null && arrayAddonParams.length > 1) {
                String sMode = arrayAddonParams[0].trim();
                for (int i = 1; i < arrayAddonParams.length; i++) {
                    Service objService = clsStaticData._serviceManager.getService(arrayAddonParams[i].trim());
                    if (objService != null) {
                        Template templateAddon = objService.getAddonTemplate(sMode,
                                                                             this,
                                                                             this.htParams,
                                                                             this.request,
                                                                             this.response);
                        if (templateAddon != null) {
                            sTemplateText += templateAddon.getText();
                        }
                    }
                }
            }
            return sTemplateText;
        }
        // traitement des "includes"
        if (var.startsWith("${inc#")) {
            String cmd = var.substring(6, var.length() - 2);
            return getIncludeString(cmd, request, response);
        }

        // traitement des sql internes
        if (var.startsWith("${[")) {
            return analyzeAndExecQuery(var);
        }

        // replace
        // ${hasModuleRight(rulename,service,dbname,actortype,actorvalue)} with
        // yes/no value
        if (var.startsWith("${hasModuleRight(")) {
            int pos = var.indexOf(")}");
            if (pos > 0) {
                return resolveModuleRight(var.substring("${hasModuleRight(".length(), pos));
            }
        }

        // replace
        // ${hasRight(rulename,service,dbname,actortype,actorvalue,dbname_rec,
        // suppid, ruletype,tablename_rec,record_rec)) with yes/no value
        if (var.startsWith("${hasRight(")) {
            int pos = var.indexOf(")}");
            if (pos > 0) {
                return (resolveRight(var.substring("${hasRight(".length(), pos)));
            }
        }

        if (var.startsWith("${decode(")) {
            int pos = var.indexOf(")}");
            if (pos > 0) {
                ret = resolveDecode(request, var.substring("${decode(".length(), pos));
            }
        }

        if (var.startsWith("${URLEncode(")) {
            int pos = var.indexOf(")}");
            if (pos > 0) {
                return (resolveEncode(var.substring("${URLEncode(".length(), pos),escapeHTMLJS));
            }
        }
        if (var.startsWith("${trArgs(")) {
            int pos = var.indexOf(")}");
            if (pos > 0) {
                return (resolveTranslationWithargs(var.substring("${trArgs(".length(), pos), lang));
            }
        }
        if (var.startsWith("$P{")) {
            int pos = var.indexOf("}");
            if (pos > 0) {
                return (resolveJasperVariables(var.substring("$P{".length(), pos)));
            }
        }
        
        if(var.startsWith("${hasBasicPaging(")) {
            int pos = var.indexOf(")}");
            if (pos > 0) {
                return (resolveRecordsPaging(var.substring("${hasBasicPaging(".length(), pos)));
            }
        }

        int p = var.indexOf(".");

        // traitement des variables qui ne contiennent pas de "." (normalement,
        // les paramètres de requête)
        if (p == -1 || ret != null) {
            if (ret == null) {
                String name = var.substring(2, var.length() - 1);
                if (request == null) {
                    ret = getRequestParam(name, var);
                }
                else {
                    ret = request.getParameter(name);
                }
                if (ret == null) {
                    ret = htParams.getString(name);
                }
                if (ret == null) {
                    ret = var;
                }
            }

            if (escapeHTMLJS) {
                int idxParamB = text.indexOf("<params>");
                int idxParamE = text.indexOf("</params>");
                if (pIdx > idxParamB && pIdx < idxParamE) {
                    // do not escape the value in params block
                    // it is secure because the params block is displayed only for admin
                }
                else {
                    if (pIdx > 0 && text.substring(pIdx - 1, pIdx).equals("\"") && text.substring(cbIdx + 1,
                                                                                                  cbIdx + 2).equals("\"")) {
                        if (ret.contains("\"")) {
                            ret = ret.replaceAll("\"", "");
                        }
                        if (ret.contains("%22")) {
                            ret = ret.replaceAll("%22", "");
                        }
                    }
                    else if (pIdx > 0 && text.substring(pIdx - 1, pIdx).equals("'") && text.substring(cbIdx + 1,
                                                                                                      cbIdx + 2).equals("'")) {
                        if (ret.contains("'")) {
                            ret = ret.replaceAll("'", "");
                        }
                        if (ret.contains("%27")) {
                            ret = ret.replaceAll("%27", "");
                        }
                    }
                    else {
                        ret = StringEscapeUtils.escapeHtml(ret);
                    }
                }
            }
        }
        else {
            // traitement des variables de type : clsStaticData., gv., html.,
            // tr., se. et fct.
            String type = var.substring(2, p);
            String name = var.substring(p + 1, var.length() - 1);
            if (type.equals("forward")) {
                ret = forward(name);
            }
            else if (type.equals("fct")) {
                ret = getMenuOrFunctionHTML(name);
            }
            else if (type.equals("ca")) {
                ret = resolveCookieAttribute(name);
            }
            else if (type.equals("sys")) {
                // Replace ${sys.SecurityLearningMode} variable
                if (name.equals("SecurityLearningMode")) {
                    ret = String.valueOf(clsStaticData.isLearningAllowed());
                }
                else if (name.endsWith("-gwt")) {
                    String sSserviceName = name.substring(0, name.length() - "-gwt".length());
                    Service service = clsStaticData._serviceManager.getService(sSserviceName);
                    ret = String.valueOf(service.gwtExist());
                }
                else {
                    ret = var;
                }
            }
            else {
                if (var != null && var.length() > 0) {
                    String sTmp = var.substring(1);
                    if (sTmp.indexOf("${") != -1) {
                        var = "$" + fillESVariables(sTmp);
                    }
                }
                ret = MiscTool.getBasicVariableValue(var, lang, true);
                if ((type.equals("tr") || type.equals("trArgs")) && pIdx > 0) {
                    if (text.substring(pIdx - 1, pIdx).equals("\"") && text.substring(cbIdx + 1,
                                                                                      cbIdx + 2).equals("\"")) {
                        if (ret.contains("\"")) {
                            ret = ret.replace("\"", " ");
                            clsStaticData.tra.warn("tr : A keyword contains \" : " + var);
                        }
                    }
                    if (text.substring(pIdx - 1, pIdx).equals("'") && text.substring(cbIdx + 1,
                                                                                     cbIdx + 2).equals("'")) {
                        if (ret.contains("'")) {
                            ret = ret.replace("'", " ");
                            clsStaticData.tra.warn("tr : A keyword contains ' : " + var);
                        }
                    }
                }
            }
            if (ret == null) {
                ret = "";
            }
        }
        return ret;
    }

    /**
     * This method is used to decode a params container like param1=value1;param2=value2;...<br/>
     * Call Sample : ${decode("param1=value1;param2=value2", "param2", "defaultvalue2")}
     * 
     * @param Params
     *            String which must be treated
     * @return The string result (after the search and replace operation)
     * @throws Exception
     */
    private String resolveDecode(HttpServletRequest rq, String parameters) {
        String ret = "";
        String params = null;
        String param = null;
        String defaultValue = null;
        try {
            StringTokenizer stk = new StringTokenizer(parameters, ",");
            if (stk.hasMoreTokens()) {
                String paramsName = stk.nextToken();
                params = rq.getParameter(paramsName);
                // params = getDecompressedValue(parameterValue);
            }
            if (stk.hasMoreTokens()) {
                param = stk.nextToken();
                param = param.trim();
            }
            if (stk.hasMoreTokens()) {
                String defaultName = stk.nextToken().trim();
                defaultValue = rq.getParameter(defaultName);
            }
            if (defaultValue != null && defaultValue.trim().length() > 0) {
                ret = defaultValue;
            }
            else if (params != null) {
                String sepParameter = ";";

                HashtableES<String, String> ht = new HashtableES<String, String>();

                params = params.trim();
                if (params.startsWith("[")) {
                    int idxSeparators = params.indexOf(sepParameter);
                    if (idxSeparators > 0) {
                        String separators = params.substring(0, idxSeparators);
                        separators = separators.trim();
                        if (separators.length() > 2) {
                            sepParameter = separators.substring(1, 2);
                        }
                    }
                    params = params.substring(idxSeparators + 1);
                }

                String[] aParams = params.split(sepParameter);
                for (int i = 0; i < aParams.length; i++) {
                    int idx = aParams[i].indexOf("=");
                    if (idx > 0) {
                        String aParamsName = aParams[i].substring(0, idx);
                        String aParamsValue = aParams[i].substring(idx + 1);

                        ht.put(aParamsName, aParamsValue);
                    }
                }
                String lRet = ht.get(param);
                if (lRet != null && lRet.length() > 0) {
                    ret = lRet;
                }

            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }
        return ret;
    }

    /**
     * This method is used to resolve translation containing args
     * 
     * @param parameters
     *            Containing msgCode to translate and args
     * @param lang
     *            Language to be translated to
     * @return The string result of the translation
     */
    private String resolveTranslationWithargs(String parameters, String lang) {
        String ret = "Error: Undefined Message";
        String strMsgCode = null, arg = null;
        Vector<Object> vargs = new Vector<Object>();
        try {

            StringTokenizer stk = new StringTokenizer(parameters, ",");

            if (stk.hasMoreTokens()) {
                strMsgCode = stk.nextToken();

            }
            while (stk.hasMoreTokens()) {
                arg = stk.nextToken();
                vargs.add(arg);
            }
            Object[] msgArgs = vargs.toArray(new Object[vargs.size()]);
            ret = clsStaticData.getDico().translate(strMsgCode, lang, msgArgs);
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }

        return ret;
    }

    private String resolveCookieAttribute(String cookieName) {
        String ret = "";
        try {
            if (request != null) {
                Cookie[] cookies = request.getCookies();
                for (Cookie cookie : cookies) {
                    if (cookie.getName().equalsIgnoreCase(cookieName)) {
                        ret = cookie.getValue();
                        break;
                    }
                }
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }

        return ret;
    }

    private String resolveEncode(String parameters, boolean escapeHTMLJS) {
        String codedData = "";
        if (!parameters.trim().startsWith("${")) {
            try {
                if (escapeHTMLJS) {
                    // frmSearchAndRecords with ContextParams=R.List.Where=FIELD='Libération' will send to frmSearchAndRecords_tlb something like ContextParams=R.List.Where=FIELD='Lib&acute;ration' due to escapeHtml
                    // the url will be send to the server and the result of the split of the ContextParams will be :
                    // R.List.Where=FIELD='Lib&acute
                    // AND
                    // ration
                    // because security split the ContextParams on ; character
                    // call unescapeHtml before calling URLEncoder.encode will solve the problem and won't be a security problem 
                    parameters = StringEscapeUtils.unescapeHtml(parameters);
                }
                codedData = URLEncoder.encode(parameters, CurrentESSession.getEncoding());
            }
            catch (UnsupportedEncodingException e) {
                clsStaticData.tra.error("", e);
            }
        }
        return codedData;
    }
    
    
    private String resolveRecordsPaging(String strParams) {
        String paging="yes";
        
        String[] paramsArray = strParams.split(",",-1);
        String dbName = paramsArray[0];
        String tableName = paramsArray[1];
        
        try {
            
            // firstly, we need to check if url does not contains count parameter
            paging = resolveDecode(request,"ContextParams, R.LIST.Count, 'yes'");
            
            if(paging.equals("") || paging==null) {
                
                // count parameter is not known, so we check if tablehas paging option enabled
                TableDesc tdesc = new TableDesc(dbName,tableName);
                paging = tdesc.getRecordsPaging();
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }

        return paging;
    }

    private String resolveJasperVariables(String parameter) {
        String ret = "";
        if (!parameter.trim().startsWith("$P{")) {
            ret = htParams.getString(parameter);
            if (ret == null) {
                ret = parameter;
            }

        }
        return ret;
    }

    private String analyzeAndExecQuery(String strParams) {
        StringBuffer sbf = new StringBuffer(2000);
        int p1 = 0;
        int p2 = strParams.indexOf("}", p1);

        int p3 = strParams.indexOf("]", p1);
        if (p3 > p1) {
            String strDBandTB = strParams.substring(p1 + 3, p3);
            String strDBName = strDBandTB;
            String strTableName = null;

            String[] tab = MiscTool.stringToTabString(strDBandTB, ".");
            if ((tab == null) || (tab.length != 2) || (tab[0].length() == 0) || (tab[1].length() == 0)) {
                throw new RuntimeException(
                        "syntax expected : ${[dbname.tablename]sqlQuery}, found  : " + strParams);
            }
            else {
                strDBName = tab[0];
                strTableName = tab[1];
            }
            String strSql = strParams.substring(p3 + 1, p2);
            boolean allReps = strSql.startsWith("+") | strSql.startsWith("*");
            boolean isQuoted = strSql.startsWith("*");
            if (allReps) {
                strSql = strSql.substring(1);
            }
            DBUtil dbData = null;
            ResultSet rs = null;
            try {
                dbData = new DBUtil(strDBName);
                ESATools.hasRightOnTable(strDBName,
                                         strTableName,
                                         CurrentESSession.get().getUserCode(),
                                         ESATools.Perm.queryPerm(),
                                         new ESRightException("NoRightOnTable", new String[] {
                                                 ESATools.Perm.queryPerm().toString(), strDBName,
                                                 strTableName }));

                dbData.checkQuery(strSql, strTableName);
                rs = dbData.execQuery(strSql);
                ResultSetMetaData rsmd = rs.getMetaData();
                int nbr = rsmd.getColumnCount();

                if (rs != null && rs.next()) {
                    do {

                        for (int i = 1; i <= nbr; i++) {
                            if (i > 1) {
                                sbf.append(" ");
                            }
                            sbf.append(dbData.getFieldValue(rs, rsmd, i, null));
                        }

                        if (!rs.isLast() && allReps) {
                            if (isQuoted) {
                                sbf.append("','");
                            }
                            else {
                                sbf.append(",");
                            }
                        }
                    }
                    while (rs.next() && allReps);

                    if (isQuoted) {
                        sbf.append("'");
                        sbf.insert(0, "'");
                    }

                }
            }
            catch (ESException e) {
                throw new RuntimeException(
                        "syntax expected : ${[dbname.tablename]sqlQuery}, found  : " + strParams);
            }
            catch (Exception e) {
            }
            finally {
                DBUtil.closeRS(rs);
                DBUtil.close(dbData);
            }
        }
        return sbf.toString();
    }

    /**
     * Parse the "inc" tags in a template (${inc#.....#}
     * 
     * @param strParams
     *            The command to launch
     * @param sbCmd
     *            Append URL command
     * @param sbParams
     *            Append setAttribute QueryString parameters
     * @return true (parse is ok and send is possible) / false (parse is not ok, do not execute
     *         send)
     * @throws Exception
     */
    public boolean parseIncludeString(String strParams, StringBuffer sbCmd, StringBuffer sbParams)
                                                                                                  throws Exception {
        boolean bReturn = true;
        // cas particulier les include conditionnels :
        if (strParams.startsWith(ConstantesTemplate.TESTBEG)) {
            int pos = strParams.indexOf(ConstantesTemplate.TESTEND);
            if (pos > 0) {
                String result = fillESVariables(strParams.substring(0, pos));
                if (result.equals(ConstantesTemplate.TESTBEG)) {
                    // no value : test is false ==> no include
                    bReturn = false;
                }
                else {
                    // test is true ==> must do include
                    strParams = strParams.substring(pos + 1);
                }
            }
        }
        else if (strParams.startsWith(ConstantesTemplate.TESTTRUEBEG)) {
            int pos = strParams.indexOf(ConstantesTemplate.TESTEND);
            if (pos > 0) {
                String result = fillESVariables(strParams.substring(0, pos));
                strParams = strParams.substring(pos + 1);
                int posSplit = strParams.indexOf(ConstantesTemplate.TESTEND);
                if (result.equalsIgnoreCase(ConstantesTemplate.TESTTRUEBEG + "yes") || result.equalsIgnoreCase(ConstantesTemplate.TESTTRUEBEG + "true") || result.equalsIgnoreCase(ConstantesTemplate.TESTTRUEBEG + "1")) {
                    // test is true ==> must do include on first part
                    strParams = strParams.substring(0, posSplit);
                }
                else {
                    // no value : test is false ==> must do include on second part
                    strParams = strParams.substring(posSplit + 1);
                }
            }
        }
        if (bReturn) {
            int pos3 = strParams.indexOf("?");
            if (pos3 != -1) { // pos3 == -1 throw Exception
                String strCmd = strParams.substring(0, pos3);
                strParams = strParams.substring(pos3 + 1);

                // Remplacer tout les ";" par "&"
                // Cas particulier : lorsque ";" est le séparateur des multi valeur.
                // ATTENTION : Les paramètres value= et separ= doivent se suivre immédiatement
                // l'include
                // Exemple : "...;value=dPortal;<noparse>${record.NAME}</noparse>;separ=;;..."
                if (strParams.indexOf("separ=;;") > 0) {
                    String strTmp = new String(strParams);
                    int posSepar = strTmp.indexOf("separ=;;");
                    strTmp = strTmp.substring(0, posSepar) + "separ=¤;" + strTmp.substring(posSepar + 8);
                    String str2 = new String(); // ensemble des valeurs multiples
                    str2 = strTmp.substring(strTmp.indexOf("value=") + 6,
                                            strTmp.indexOf(";separ=¤;"));
                    str2 = str2.replace(';', '¤');
                    strTmp = strTmp.substring(0, strTmp.indexOf("value=") + 6) + str2 + strTmp.substring(strTmp.indexOf(";separ=¤;"));
                    strParams = strTmp.toString();
                }

                strParams = strParams.replace(';', '&');
                if (strParams.indexOf("separ=¤&") > 0) {
                    strParams = strParams.replace('¤', ';');
                }
                strCmd = strCmd + "?" + strParams + "&End=End";

                sbCmd.append(strCmd);
                sbParams.append(strParams);
            }
            else {
                sbCmd.append(strParams);
                // bReturn = false;
            }
        }
        return bReturn;
    }

    /**
     * Send include URL Command and setAttribute
     * 
     * @param sCmd
     *            URL Command
     * @param sParams
     *            Attributes to set (QueryString)
     * @param req
     *            The request object
     * @param resp
     *            The response object
     * @return result of URL Command
     * @throws Exception
     */
    public String dispatchIncludeString(
                                        String sCmd,
                                        String sParams,
                                        HttpServletRequest req,
                                        HttpServletResponse resp) throws Exception {
        String sReturn = "";
        req.setAttribute("QueryString", sParams);
        // méthode 1 requestDispatcher
        StringWriter swl = new StringWriter();
        PrintWriter out = new PrintWriter(swl);
        req.setAttribute("out", out);
        RequestDispatcher rd = req.getRequestDispatcher(sCmd);
        rd.include(req, resp);
        sReturn = swl.toString();
        req.removeAttribute("out");

        // -------------------------------
        // -------------------------------
        // méthode 2 inputstream
        /*
         * clsIncludes incParam = new clsIncludes(strCmd);
         * synchronized(incParam) { incParam.run(); } strReplace =
         * incParam.GetResult();
         */
        // -------------------------------

        return sReturn;
    }

    /**
     * Process the "inc" tags in a template (${inc#.....#}
     * 
     * @param strParams
     *            The command to launch
     * @param req
     *            The request object
     * @param resp
     *            The response object
     * @return The new template text
     */
    public String getIncludeString(
                                   String strParams,
                                   HttpServletRequest req,
                                   HttpServletResponse resp) {
        String sReturn = "";
        try {
            StringBuffer sbCmd, sbParams;
            sbCmd = new StringBuffer();
            sbParams = new StringBuffer();
            if (parseIncludeString(strParams, sbCmd, sbParams)) {
                sReturn = dispatchIncludeString(sbCmd.toString(), sbParams.toString(), req, resp);
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }
        return sReturn;
    }

    /**
     * Process the "inc" tags in a template (${inc#.....#}
     * 
     * @param sContent
     *            The template content
     * @param req
     *            The request object
     * @param resp
     *            The response object
     * @return The new template text
     */
    public String execIncludes(String sContent, HttpServletRequest req, HttpServletResponse resp)
                                                                                                 throws Exception {
        String strContent = sContent;
        String strParams = "";
        String strReplace = "";
        // Search Include tags
        int pos1 = strContent.indexOf(ConstantesTemplate.INCBEG);
        int pos2 = strContent.indexOf(ConstantesTemplate.INCEND);
        pos2 = pos2 + 2;
        if (pos1 != -1) {
            if (pos2 != -1 && pos2 > pos1) {
                strParams = strContent.substring(pos1, pos2);
                strParams = strParams.substring(ConstantesTemplate.INCBEG.length());
                strParams = strParams.substring(0,
                                                strParams.length() - ConstantesTemplate.INCEND.length());

                StringBuffer sbCmd, sbParams;
                sbCmd = new StringBuffer();
                sbParams = new StringBuffer();
                if (parseIncludeString(strParams, sbCmd, sbParams)) {
                    strReplace = dispatchIncludeString(sbCmd.toString(),
                                                       sbParams.toString(),
                                                       req,
                                                       resp);

                    // remplacer strInc par strReplace
                    String strTmp = "";
                    if (strContent.length() > pos2) {
                        strTmp = strContent.substring(pos2);
                    }
                    else {
                        strTmp = "";
                    }
                    // strTmp = strContent.substring(pos2 + 2 );
                    strContent = strContent.substring(0, pos1);
                    strContent += strReplace;
                    strContent += strTmp;
                }
            }
        }
        return strContent;
    }

    public int indexOf(StringBuffer sbf, String str, int fromIndex) {
        return indexOf(sbf, 0, sbf.length(), str.toCharArray(), 0, str.length(), fromIndex);
    }

    /**
     * Code shared by String and StringBuffer to do searches. The
     * source is the character array being searched, and the target
     * is the string being searched for.
     *
     * @param source
     *            The characters being searched.
     * @param sourceOffset
     *            Offset of the source string.
     * @param sourceCount
     *            Count of the source string.
     * @param target
     *            The characters being searched for.
     * @param targetOffset
     *            Offset of the target string.
     * @param targetCount
     *            Count of the target string.
     * @param fromIndex
     *            The index to begin searching from.
     */
    private int indexOf(
                        StringBuffer sbf,
                        int sourceOffset,
                        int sourceCount,
                        char[] target,
                        int targetOffset,
                        int targetCount,
                        int fromIndex) {
        if (fromIndex >= sourceCount) {
            return (targetCount == 0 ? sourceCount : -1);
        }
        if (fromIndex < 0) {
            fromIndex = 0;
        }
        if (targetCount == 0) {
            return fromIndex;
        }

        char first = target[targetOffset];
        int i = sourceOffset + fromIndex;
        int max = sourceOffset + (sourceCount - targetCount);

        startSearchForFirstChar: while (true) {
            /* Look for first character. */
            while (i <= max && sbf.charAt(i) != first) {
                i++;
            }
            if (i > max) {
                return -1;
            }

            /* Found first character, now look at the rest of v2 */
            int j = i + 1;
            int end = j + targetCount - 1;
            int k = targetOffset + 1;
            while (j < end) {
                if (sbf.charAt(j++) != target[k++]) {
                    i++;
                    /* Look for str's first char again. */
                    continue startSearchForFirstChar;
                }
            }
            return i - sourceOffset; /* Found whole string. */
        }
    }

    /**
     * Process the template using the request, session, ... parameters
     *
     * @param resp
     *            The http request object
     *
     * @param content
     *            The template text
     * @return The new template text (after processing)
     * @throws Exception
     */
    public String getTransContent(HttpServletRequest req, HttpServletResponse resp, String content)
                                                                                                   throws Exception {
        this.request = req;
        this.response = resp;
        return fillESVariables(content);
    }

    /**
     * Process the template using the bus Hashtable object containg all request, session, ...
     * parameters
     *
     * @param params
     *            The params Hashtable
     * @param content
     *            The template text
     * @return The new template text (after processiong)
     * @throws Exception
     */
    public String getTransContent(HashtableParams params, String content) throws Exception {
        return getTransContent(params, content, true);
    }

    public String getTransContent(HashtableParams params, String content, boolean escapeHTMLJS)
                                                                                                throws Exception {
        String strContent;

        if (params == null) {
            strContent = content;
        }
        else {
            this.htParams = params;
            strContent = fillESVariablesEscapeHTMLJS(content, escapeHTMLJS);
        }
        return strContent;
    }

    /**
     * Process the template using the request, session, ... parameters
     *
     * @param request
     *            The http request object
     * @param response
     *            The http response object
     * @param Content
     *            The template text
     * @return The new template text (after processing)
     * @throws Exception
     */

    /*
    public String getTransContent(HttpServletRequest req, HttpServletResponse resp, String Content) throws Exception {
        String strContent = Content;
        // replace variables with request parameters / attribiutes
        strContent = fillParams(strContent, req);
        // replace ${sd.xxx} and ${html.xxx} variables with static data
        strContent = fillParams(strContent);
        // replace ={se.xxx} variables with session variales
        HttpSession session = req.getSession();
        if (session != null) {
            strContent = fillParams_session(strContent);
        }
        // replace ${tr.xxx} variables with dico values (translation)
        String strLang = (String) CurrentESSession.getAttribute("language");
        if (strLang == null || strLang.equals("")) {
            strLang = clsStaticData.strDefaultLang;
        }
        if (strLang == null || strLang.equals("")) {
            strLang = "FR";
        }
        // String strLang = getSessionValue("language", "FR");
        strContent = translate(strContent, strLang);
        // replace ={forward.xxx} info with CSROUTE redirection info
        strContent = forward(strContent);
        // execute internal sql commands
        strContent = execInnerSQL(strContent);
        // replace
        // ${hasModuleRight(rulename,service,dbname,actortype,actorvalue)} with
        // yes/no value
        strContent = fillModuleRights(strContent);
        // replace
        // ${hasRight(rulename,service,dbname,actortype,actorvalue,dbname_rec,
        // suppid, ruletype,tablename_rec,record_rec)) with yes/no value
        strContent = fillRights(strContent);

        strContent = fillDecode(req, strContent);

        strContent = fillURLEncode(strContent);
        //  HCL 16/05/2002
        // execute all internal includes
        while (strContent.indexOf("${inc#") != -1) {
            strContent = execIncludes(strContent, req, resp);
        }
        return strContent;
    }
    */
    /**
     * Process the template using the bus Hashtable object containg all request,
     * session, ... parameters
     *
     * @param htParams
     *            The params Hashtable
     * @param Content
     *            The template text
     * @return The new template text (after processiong)
     * @throws Exception
     */

    /*
    public String getTransContent(Hashtable params, String Content) throws Exception {
        String strContent;

        if (params == null) {
            strContent = "";
        }
        else {
            strContent = Content;
            // replace variables with request parameters / attributes
            Hashtable ht = (Hashtable) params.get("RequestHT");
            if (ht == null)
                ht = params;
            strContent = fillParams(strContent, ht, "");
            // replace ${sd.xxx} and ${html.xxx} variables with static data
            strContent = fillParams(strContent);
            // replace ={se.xxx} variables with session variales
            ht = (Hashtable) params.get("SessionHT");
            strContent = fillParams(strContent, ht, "se.");
            // replace ${tr.xxx} variables with dico values (translation)
            String strLang = "FR";
            if (ht != null && ht.containsKey("language")) {
                strLang = ht.get("language").toString();
            }
            strContent = translate(strContent, strLang);
            // replace ={forward.xxx} info with CSROUTE redirection info
            strContent = forward(strContent);
        }

        return strContent;
    }
    */
    /**
     * Prepare the session variable in the bus object
     */
    private void prepSessionHT() {
        if (request == null || htParams.containsKey("SessionHT"))
            return;

        try {
            CurrentESSession.setAttribute("time", String.valueOf(System.currentTimeMillis()));
            ESSession ess = CurrentESSession.get();

            // prepare the session attributes
            HashtableES<String, Object> htSession = new HashtableES<String, Object>();
            Enumeration<String> enumObj = ess.getAttributeNames();
            while (enumObj.hasMoreElements()) {
                String strAName = enumObj.nextElement().toString();
                Object obj = ess.getAttribute(strAName);
                if (obj != null && obj.getClass().getName().equals("java.lang.String")) {
                    htSession.put(strAName, obj.toString());
                }
            }
            // put htTransFields, SessionHT and htUrlParams elements in all vector Hashtables
            htParams.put("SessionHT", htSession);
        }
        catch (ESException e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }
    }

    /**
     * Replace ${sd.xxx}, ${gv.xxx} and ${html.xxx} variables with static data
     *
     * @param params
     *            String which must be treated
     * @return The string result (after the search and replace operation)
     */
    public String fillParams(String params) {
        String strParams = params;
        // Replace ${sd.xxx} variables with static data
        boolean found = true;
        int intStart = 0;
        while (found) {
            int p1 = strParams.indexOf("${sd.", intStart);
            int p2 = strParams.indexOf("}", p1);
            if ((p1 > -1) && (p2 > p1)) {
                String strArg = strParams.substring(p1 + 5, p2);
                if (clsStaticData.getParamString(strArg, null) != null) {
                    String strValue = clsStaticData.getParamString(strArg);
                    strParams = strParams.substring(0, p1) + strValue + strParams.substring(p2 + 1);
                }
                else {
                    strParams = strParams.substring(0, p1) + strParams.substring(p2 + 1);
                }
                intStart = p1 + 2;
            }
            else {
                found = false;
            }
        }
        // Replace ${html.xxx} variables with static data
        found = true;
        intStart = 0;
        while (found) {
            int p1 = strParams.indexOf("${html.", intStart);
            int p2 = strParams.indexOf("}", p1);
            if ((p1 > -1) && (p2 > p1)) {
                String strArg = strParams.substring(p1 + 7, p2);
                String strValue = clsStaticData.getHtmlElement(strArg);
                if (!strValue.equals("")) {
                    strParams = strParams.substring(0, p1) + strValue + strParams.substring(p2 + 1);
                }
                intStart = p1 + 2;
            }
            else {
                found = false;
            }
        }
        // Replace ${gv.xxx} variables with static data
        found = true;
        Hashtable<String, String> hsGlobal = clsStaticData.getGlobal();
        intStart = 0;
        while (found) {
            int p1 = strParams.indexOf("${gv.", intStart);
            int p2 = strParams.indexOf("}", p1);
            if ((p1 > -1) && (p2 > p1)) {
                String strArg = strParams.substring(p1 + 5, p2);
                if (hsGlobal.get(strArg) != null) {
                    String strValue = hsGlobal.get(strArg).toString();
                    strParams = strParams.substring(0, p1) + strValue + strParams.substring(p2 + 1);
                }
                intStart = p1 + 2;
            }
            else {
                found = false;
            }
        }

        // Replace ${db.xxx} variables with static data, Example : FIELDS will become DFIELDS for
        // Mysql
        found = true;
        intStart = 0;
        while (found) {
            int p1 = strParams.indexOf("${db.", intStart);
            int p2 = strParams.indexOf("}", p1);
            if ((p1 > -1) && (p2 > p1)) {
                String strValue;
                String strArg;

                strArg = strParams.substring(p1 + 5, p2);
                strValue = clsStaticData.getNewName(strArg);
                strParams = strParams.substring(0, p1) + strValue + strParams.substring(p2 + 1);
                intStart = p1 + 2;
            }
            else {
                found = false;
            }
        }

        return strParams;
    }

    /**
     * Replace variables with request parameters / attributes
     *
     * @param strParams
     *            String which must be treated
     * @param req
     *            Current request
     * @return The string result (after the search and replace operation)
     */
    public String fillParams(String strParams, HttpServletRequest req) {
        String strContent = strParams;
        Enumeration<String> enParams = req.getParameterNames();
        while (enParams.hasMoreElements()) {
            String strParam = enParams.nextElement().toString();
            String strPValue = req.getParameter(strParam);
            strContent = stru.replace(strContent, "${" + strParam + "}", escape(strPValue));
        }

        // replace variables with request attributes
        if (req.getAttribute("QueryString") != null) {
            String strQS = req.getAttribute("QueryString").toString();
            req.removeAttribute("QueryString");
            StringTokenizer stk = new StringTokenizer(strQS, "&");
            while (stk.hasMoreTokens()) {
                String strToken = stk.nextToken();
                int p = strToken.indexOf("=");
                if (p != -1 && strToken.length() > (p + 1)) {
                    String strParam = strToken.substring(0, p);
                    String strPValue = strToken.substring(p + 1);
                    strContent = stru.replace(strContent, "${" + strParam + "}", strPValue);
                } // if =
            } // while
        }
        return strContent;
    }

    /**
     * Replace = ${se.xxx} variables with session variales and ${fct.xxx} with
     * functions from the CSMENU table
     *
     * @param params
     *            String which must be treated
     *            param session
     *            Current session
     * @return The string result (after the search and replace operation)
     */
    public String fillParamsSession(String params) throws Exception {
        String strParams = params;
        boolean found = true;
        int intStart = 0;
        ESSession ess = CurrentESSession.get();
        Object obj;

        setUserCssName();
        while (found) {
            int p1 = strParams.indexOf("${se.", intStart);
            int p2 = strParams.indexOf("}", p1);
            if ((p1 > -1) && (p2 > p1)) {
                String strArg = strParams.substring(p1 + 5, p2);
                String strDef = "";
                int posDef = strArg.indexOf(";");
                if (posDef > 0) {
                    strDef = strArg.substring(posDef + 1);
                    strArg = strArg.substring(0, posDef);
                }
                if (!strArg.equals("password")) {
                    obj = ess.getAttribute(strArg);
                    if (obj != null) {
                        String strValue = obj.toString();
                        if (strArg.equalsIgnoreCase("stylesheet") && !Template.userCssName.equalsIgnoreCase("") && Template.userCssName.equalsIgnoreCase(strValue)) {
                            strValue = clsStaticData.getAdminUserCode() + ".css";
                        }
                        strParams = strParams.substring(0, p1) + escape(strValue) + strParams.substring(p2 + 1);
                    }
                    else {
                        strParams = strParams.substring(0, p1) + escape(strDef) + strParams.substring(p2 + 1);
                    }
                }
                intStart = p1 + 2;
            }
            else {
                found = false;
            }
        }

        // replace the ${fct.xxx} ...
        prepSessionHT();
        found = true;
        intStart = 0;
        while (found) {
            int p1 = strParams.indexOf("${fct.", intStart);
            int p2 = strParams.indexOf("}", p1);
            if ((p1 > -1) && (p2 > p1)) {
                String strArg = strParams.substring(p1 + 6, p2);
                String strValue = getMenuOrFunctionHTML(strArg);
                strParams = strParams.substring(0, p1) + strValue + strParams.substring(p2 + 1);
                intStart = p1 + 2;
            }
            else {
                found = false;
            }
        }

        return strParams;
    }

    /**
     * Replace ${forward.xxx} info with CSROUTE redirection info
     *
     * @param strParams
     *            String which must be treated
     * @return The string result (after the search and replace operation)
     */
    /*public String forward(String Params) {
        String strParams = Params;

        String userkey = (String) CurrentESSession.getAttribute("userkey");
        if (userkey != null && userkey.length() > 0) {

            final String START_MARKER = "${forward.";
            final String END_MARKER = "}";
            Route route = null;
            int intStart = 0;
            String strArg;
            String strValue;
            String strDefault;
            boolean found = true;
            while (found) {

                int p1 = strParams.indexOf(START_MARKER, intStart);
                int p2 = strParams.indexOf(END_MARKER, p1);
                if ((p1 > -1) && (p2 > p1)) {

                    // Only allocate memory if the string is found
                    if (route == null) {
                        route = new Route(userkey);
                    }

                    // Get the Servlet name
                    strArg = strParams.substring(p1 + START_MARKER.length(), p2);
                    // The default value is to execute the servlet in the local
                    // webapp context
                    strDefault = strArg;
                    // Get eventualy a new route
                    try {
                        strValue = route.getForward(strArg, strDefault);
                    }
                    catch (Exception e) {
                        clsStaticData.tra.error(e.getMessage(),e);
                        strValue = strDefault;
                    }
                    // Replace always the ${sequence}
                    strParams = strParams.substring(0, p1) + strValue + strParams.substring(p2 + 1);

                    intStart = p1 + 2;
                }
                else {
                    found = false;
                }
            }
        }
        return strParams;
    }

    */
    /**
     * Replace ${forward.xxx} info with CSROUTE redirection info
     *
     * @param params
     *            String which must be treated
     * @return The string result (after the search and replace operation)
     */
    public String forward(String params) {
        String value = "";
        String userkey = (String) CurrentESSession.getAttribute("userkey");
        if (userkey != null && userkey.length() > 0) {
            Route route = new Route(userkey);
            String defaultValue = params;
            // Get eventualy a new route
            try {
                value = route.getForward(params, defaultValue);
            }
            catch (Exception e) {
                clsStaticData.tra.error(e.getMessage(), e);
                value = defaultValue;
            }
        }
        return value;
    }

    /**
     * @param params
     *            String which must be treated
     *            param session
     *            Current session
     * @return The string result (after the search and replace operation)
     * @throws Exception
     */
    public String fillModuleRights(String params) throws Exception {

        StringBuffer ret = new StringBuffer();

        int last = 0;
        int pos = params.indexOf("${hasModuleRight(");
        while (pos > 0) {
            int pos2 = params.indexOf(")}", pos);
            if (pos2 > 0) {
                ret.append(params.substring(last, pos));
                String parameters = params.substring(pos + "${hasModuleRight(".length(), pos2);

                ret.append(resolveModuleRight(parameters));

                last = pos2 + 2;
                pos = params.indexOf("${hasModuleRight(", pos2);
            }
            else {
                ret.append(params.substring(last));
            }
        }
        ret.append(params.substring(last));

        return ret.toString();

    }

    /**
     * @param params
     *            String which must be treated
     *            param session
     *            Current session
     * @return The string result (after the search and replace operation)
     * @throws Exception
     */
    public String fillRights(String params) throws Exception {
        StringBuffer ret = new StringBuffer();

        int last = 0;
        int pos = params.indexOf("${hasRight(");
        while (pos > 0) {
            int pos2 = params.indexOf(")}", pos);
            if (pos2 > 0) {
                ret.append(params.substring(last, pos));
                String parameters = params.substring(pos + "${hasRight(".length(), pos2);

                ret.append(resolveRight(parameters));

                last = pos2 + 2;
                pos = params.indexOf("${hasRight(", pos2);
            }
            else {
                ret.append(params.substring(last));
            }
        }
        ret.append(params.substring(last));

        return ret.toString();

    }

    public String fillURLEncode(String params, String sEncoding) throws Exception {
        StringBuffer ret = new StringBuffer();

        int last = 0;
        int pos = params.indexOf("${URLEncode(");
        while (pos > 0) {
            int pos2 = params.indexOf(")}", pos);
            if (pos2 > 0) {
                ret.append(params.substring(last, pos));
                String parameters = params.substring(pos + "${URLEncode(".length(), pos2);
                String codedData = "";
                if (!parameters.trim().startsWith("${")) {
                    codedData = URLEncoder.encode(parameters, sEncoding);
                }
                ret.append(codedData);

                last = pos2 + 2;
                pos = params.indexOf("${URLEncode(", pos2);
            }
            else {
                ret.append(params.substring(last));
            }
        }
        ret.append(params.substring(last));

        return ret.toString();
    }

    private String resolveRight(String parameters) {
        String ret = "no";
        String ruleName = null;
        String service = null;
        try {

            StringTokenizer stk = new StringTokenizer(parameters, ",");

            if (stk.hasMoreTokens()) {
                ruleName = stk.nextToken();
            }
            if (stk.hasMoreTokens()) {
                service = stk.nextToken();
            }

            ret = resolveGenericRight(ruleName, service, stk);
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }

        return ret;
    }

    private String resolveGenericRight(String ruleName, String serviceName, StringTokenizer stk) {
        String ret = "no";
        String actortype = null;
        String actorvalue = null;
        String dbnameRec = null;
        String tablenameRec = null;
        Long recordRec = null;
        String suppid = null;
        Boolean ruletype = null;

        if (stk.hasMoreTokens()) {
            // 'role' ou 'user'
            actortype = stk.nextToken();
        }
        if (stk.hasMoreTokens()) {
            // value
            actorvalue = stk.nextToken();
        }
        if (stk.hasMoreTokens()) {
            // dbname of record
            dbnameRec = stk.nextToken();
        }
        if (stk.hasMoreTokens()) {
            // tablename of record
            tablenameRec = stk.nextToken();
        }
        if (stk.hasMoreTokens()) {
            // Unique key of record
            try {
                recordRec = new Long(stk.nextToken());
            }
            catch (NumberFormatException n) {
                recordRec = null;
            }
        }
        if (stk.hasMoreTokens()) {
            // suppid
            suppid = stk.nextToken();
        }
        if (stk.hasMoreTokens()) {
            // rule type
            ruletype = new Boolean(stk.nextToken());
        }

        if ((ruleName != null) && (serviceName != null) && (actortype != null) && (actorvalue != null)) {

            Service service = clsStaticData._serviceManager.getService(serviceName);
            RightManager rightManager = service.getRightManager();
            Actor acteur = new Actor(actortype, actorvalue);
            RightItem droit = new RightItem(
                    serviceName,
                    dbnameRec,
                    tablenameRec,
                    recordRec,
                    suppid,
                    ruletype,
                    ruleName);
            try {
                if (rightManager.isActorRightTrue(acteur, droit)) {
                    ret = "yes";
                }
            }
            catch (Exception e) {
                String msg = "resolveModuleRight, exception : ";
                msg += "ruleName : " + ruleName;
                msg += ", service : " + service;
                msg += ", actortype : " + actortype;
                msg += ", actorvalue : " + actorvalue;
                msg += ", dbname_rec : " + dbnameRec;
                msg += ", tablename_rec : " + tablenameRec;
                msg += ", record_rec : " + recordRec;
                msg += ", suppid : " + suppid;
                msg += ", ruletype : " + ruletype;
                clsStaticData.tra.debug(msg);
                clsStaticData.tra.debug(e.getMessage());
            }
        }
        else {
            String msg = "resolveModuleRight, bad parameters : ";
            msg += "ruleName : " + ruleName;
            msg += ", service : " + serviceName;
            msg += ", actortype : " + actortype;
            msg += ", actorvalue : " + actorvalue;
            msg += ", dbname_rec : " + dbnameRec;
            msg += ", tablename_rec : " + tablenameRec;
            msg += ", record_rec : " + recordRec;
            msg += ", suppid : " + suppid;
            msg += ", ruletype : " + ruletype;
            clsStaticData.tra.info(msg);
        }
        return ret;
    }

    private String resolveModuleRight(String parameters) {
        String ret = "no";
        String ruleName = null;
        String service = null;
        String dbname = null;
        String actortype = null;
        String actorvalue = null;
        StringTokenizer stk = new StringTokenizer(parameters, ",");

        if (stk.hasMoreTokens()) {
            ruleName = stk.nextToken();
        }
        if (stk.hasMoreTokens()) {
            service = stk.nextToken();
        }
        if (stk.hasMoreTokens()) {
            // dbname
            dbname = stk.nextToken();
        }
        if (stk.hasMoreTokens()) {
            // 'role' ou 'user'
            actortype = stk.nextToken();
        }
        if (stk.hasMoreTokens()) {
            // value
            actorvalue = stk.nextToken();
        }

        ret = readRight(ruleName, service, dbname, actortype, actorvalue);
        return ret;
    }

    /**
     * Resolver right service
     * 
     * @param ruleName
     *            Rule Name
     * @param service
     *            Service Name
     * @param dbname
     *            Database Name
     * @param actortype
     *            Actor type (role|user)
     * @param actorvalue
     *            Actor name
     * @return yes / no
     */
    public static final boolean hasRight(
                                         String ruleName,
                                         String service,
                                         String dbname,
                                         String actortype,
                                         String actorvalue) {
        String result = readRight(ruleName, service, dbname, actortype, actorvalue);
        return "yes".equals(result);
    }

    /**
     * Resolver right service
     * 
     * @param ruleName
     *            Rule Name
     * @param service
     *            Service Name
     * @param dbname
     *            Database Name
     * @param actortype
     *            Actor type (role|user)
     * @param actorvalue
     *            Actor name
     * @return yes / no
     */
    private static String readRight(
                                    String ruleName,
                                    String service,
                                    String dbname,
                                    String actortype,
                                    String actorvalue) {
        String ret = null;
        if (clsStaticData._serviceManager.getService(service).getStatus().isStarted()) {
            GenericRightManager rightManager = null;
            if ((ruleName != null) && (service != null) && (dbname != null) && (actortype != null) && (actorvalue != null)) {
                if (service.trim().equalsIgnoreCase("ARCHIVES")) {
                    ArchivesService arcserv = (ArchivesService) clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_ARCHIVES);
                    if (ruleName.toUpperCase().startsWith("DESCRIPTIONARCHIVES.DEFAUT.")) {
                        if (arcserv.getParamValue("UseDescriptionRightWithNature", "").equalsIgnoreCase("yes")) {
                            String nature = CurrentESSession.getAttributeString("ARCH_ENV_USER_SAISIE_NATURE",
                                                                                "DEFAUT");
                            ruleName = ruleName.replaceFirst("DESCRIPTIONARCHIVES.DEFAUT.",
                                                             "DESCRIPTIONARCHIVES." + nature + ".");
                        }
                    }

                    if ((actortype.compareToIgnoreCase("user") == 0) && (clsStaticData.isAdmin(actorvalue))) {
                        ret = "no";
                        if (arcserv.isRightDefined(ruleName)) {
                            ret = "yes";
                        }
                    }
                }

                if (ret == null) {
                    rightManager = new GenericRightManager(dbname, service, false);
                    Actor acteur = new Actor(actortype, actorvalue);
                    RightItem droit = new RightItem(service, ruleName);

                    try {
                        if (rightManager.isActorRightTrue(acteur, droit)) {
                            ret = "yes";
                        }
                        else {
                            ret = "no";
                        }
                    }
                    catch (Exception e) {
                        String msg = "resolveModuleRight, exception : ";
                        msg += "ruleName : " + ruleName;
                        msg += ", service : " + service;
                        msg += ", dbname : " + dbname;
                        msg += ", actortype : " + actortype;
                        msg += ", actorvalue : " + actorvalue;
                        clsStaticData.tra.info(msg);
                        clsStaticData.tra.info(e.getMessage());
                    }
                }
            }
            else {
                String msg = "resolveModuleRight, bad parameters : ";
                msg += "ruleName : " + ruleName;
                msg += ", service : " + service;
                msg += ", dbname : " + dbname;
                msg += ", actortype : " + actortype;
                msg += ", actorvalue : " + actorvalue;
                clsStaticData.tra.info(msg);
            }
        }
        else {
            ret = "no";
        }
        return ret;
    }

    /**
     * Replace = ${pp.xxx} variables with Hashtable values according to the
     * prefix "pp"
     *
     * @param strContent
     *            The template text
     * @param ht
     *            The parameters Hashtable
     * @param strPrefix
     *            The prefix string
     * @return The new template text (after processing)
     */
    /*
    private String fillParams(String strContent, Hashtable ht, String strPrefix) {
        String strParams = strContent;
        if (ht == null)
            return strParams;
        boolean found = true;
        int intStart = 0;
        int intLen = 2 + strPrefix.length();
        while (found) {
            int p1 = strParams.indexOf("${" + strPrefix, intStart);
            int p2 = strParams.indexOf("}", p1);
            if ((p1 > -1) && (p2 > p1)) {
                String strArg = strParams.substring(p1 + intLen, p2);
                if (ht.containsKey(strArg)) {
                    String strValue = ht.get(strArg).toString();
                    strParams = strParams.substring(0, p1) + escape(strValue) + strParams.substring(p2 + 1);
                }
                intStart = p1 + 2;
            }
            else {
                found = false;
            }
        }
        return strParams;
    }
    */
    /**
     * Replace the " character by &quot; entity and return the resulting string
     *
     * @param value
     *            The string to process
     * @return The resulting string
     */
    private String escape(String value) {
        String ret = value;
        if (((ServiceImpl) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_CORE))).getParamValue("EscapeQuotes",
                                                                                                                         "yes").equalsIgnoreCase("yes")) {
            ret = stru.replace(value, "\"", "&quot;");
        }
        ret = StringUtils.replace(ret, "\\", "\\\\");
        return ret;
    }

    /**
     * Translation : replace ${tr.xxx} variables with dico values
     *
     * @param params
     *            String which must be treated
     * @param lang
     *            Lang translation
     * @return The string result (after the search and replace operation)
     */
    public String translate(String params, String lang) {
        String strParams = params;
        String strLang = lang;
        boolean found = true;
        int intStart = 0;
        if (strLang.equals("")) {
            strLang = "FR";
        }
        while (found) {
            int p1 = strParams.indexOf("${tr.", intStart);
            int p2 = strParams.indexOf("}", p1);
            if ((p1 > -1) && (p2 > p1)) {
                // String strArg = strParams.substring(p1 + 5, p2) + "-" +
                // strLang;
                String strArg = strParams.substring(p1 + 5, p2);
                String strValue = "";
                strValue = clsStaticData.getDico().translate(strArg, strLang);
                /*
                 * if (hsDico.get(strArg) != null) { strValue =
                 * hsDico.get(strArg).toString(); } else { strValue =
                 * strParams.substring(p1 + 5, p2); }
                 */
                strParams = strParams.substring(0, p1) + strValue + strParams.substring(p2 + 1);
                intStart = p1 + 2;
            }
            else {
                found = false;
            }
        }
        return strParams;
    }

    /**
     * Execute internal sql commands
     *
     * @param params
     *            String which must be treated
     * @return The string result (after the search and replace operation)
     */
    public String execInnerSQL(String params) {
        String strParams = params;
        boolean found = true;
        int intStart = 0;
        String strRep = "";
        while (found) {
            int p1 = strParams.indexOf("${[", intStart);
            int p2 = strParams.indexOf("}", p1);
            if ((p1 > -1) && (p2 > p1)) {
                int p3 = strParams.indexOf("]", p1);
                if (p3 > p1) {
                    String strDBName = strParams.substring(p1 + 3, p3);
                    String strSql = strParams.substring(p3 + 1, p2);
                    DBUtil dbData = null;
                    ResultSet rs = null;
                    try {
                        dbData = new DBUtil(strDBName);
                        rs = dbData.execQuery(strSql);
                        if (rs != null && rs.next()) {
                            ResultSetMetaData rsmd = rs.getMetaData();
                            int nbr = rsmd.getColumnCount();
                            for (int i = 1; i <= nbr; i++) {
                                if (i > 1) {
                                    strRep += " ";
                                }
                                strRep += dbData.getFieldValue(rs, rsmd, i, null);
                            }
                        }
                    }
                    catch (Exception e) {
                        strRep = "";
                    }
                    finally {
                        DBUtil.closeRS(rs);
                        DBUtil.close(dbData);
                    }
                    strParams = strParams.substring(0, p1) + strRep + strParams.substring(p2 + 1);
                    intStart = p1 + 2;
                    strRep = "";
                }
            }
            else {
                found = false;
            }
        }
        return strParams;
    }

    /**
     * Get a WebComp value according to the user privileges
     *
     * @param strName
     *            The WebComp name
     * @return The WebComp text
     */
    private String getMenuOrFunctionHTML(String strName) throws Exception {
        String strRet = "";
        String strSql = "";
        String strApplic = getSessionValue("AppName", "");
        String strUserCode = getSessionValue("usercode", clsStaticData.getGuestUserCode());
        String strUserKey = getSessionValue("userkey", "0");
        String strUserLang = getSessionValue("language", "FR");
        List<DBUtil.Field> vFields = new Vector<DBUtil.Field>();
        if (!strApplic.equals("")) {
            String[] applic= strApplic.split(",");
            String strTmp = " (";
            for (int i = 0; i < applic.length; i++) {
                if (i > 0) {
                    strTmp += " or ";
                }
                vFields.add(new DBUtil.Field(strTmp, applic[i]));
                strApplic = "APPLIC = ? ";
            }
            strTmp = " ) and ";
        }
        if (clsStaticData.isAdmin(strUserCode)) {
            vFields.add(new DBUtil.Field("NAME", strName));
            strSql = "Select * From CSMENU Where " + strApplic + " NAME = ? Order By Rank";
        }
        else {
            Long userKey = Long.parseLong(strUserKey);
            vFields.add(new DBUtil.Field("UserKey", userKey, java.sql.Types.NUMERIC));
            strSql = "Select * From CSMENU Where " + strApplic + " dKey in " + "(Select MenuKey From CSROLEMENUS Where RoleKey in " + "(Select RoleKey From CSUSERROLES Where UserKey = ? )) ";
            if (sd.getTableKey("CSUSERMENUS").compareTo("") != 0) {
                // Suppresion des menus d'un utilisateur marque a perm='no' dans
                // CSUSERMENUS
                vFields.add(new DBUtil.Field("userkey", userKey, java.sql.Types.NUMERIC));
                strSql += "and dkey not in " + "(select MenuKey from CSUSERMENUS where userkey = ? and perm = 'no') ";
            }
            vFields.add(new DBUtil.Field("NAME", strName));
            strSql += "and NAME = ?";
        }
        DBUtil dbSys = null;
        ResultSet rs = null;
        try {
            dbSys = new DBUtil();
            rs = dbSys.execQueryPrepareStatement("CSMENU", strSql, vFields);
            String strHtml = clsStaticData.getHtmlElement("FctStand");
            if (rs != null && rs.next()) {
                ResultSetMetaData rsmd = rs.getMetaData();
                for (int i = 1; i <= rsmd.getColumnCount(); i++) {
                    String strFName = rsmd.getColumnName(i).toUpperCase();
                    String strValue = dbSys.getFieldValue(rs, strFName);
                    if (strFName.equalsIgnoreCase("CAPTION") || strFName.equalsIgnoreCase("TITLE")) {
                        strValue = clsStaticData.transKeyWord(strValue, strUserLang);
                    }
                    strHtml = stru.replace(strHtml, "${" + strFName.toUpperCase() + "}", strValue);
                }
                strRet = strHtml;
            }
        }
        catch (Exception e) {
            throw e;
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(dbSys);
        }

        /*
         * Hashtable ht = new Menu().getObjFields(strName); if
         * (!ht.containsKey("EXMODE") || ht.get("EXMODE").toString().equals("")) {
         * Policy policy = new Policy(htParams); policy.setUri("esmenu://" +
         * strName); policy.setActorType("user");
         * policy.setActorName(strUserCode); policy.setService("core-menu"); if
         * (!policy.canAccess("query")) return strRet; } String strHtml =
         * sd.getHtmlElement("FctStand"); if (ht != null) { Enumeration enum =
         * ht.keys(); while (enum.hasMoreElements()) { String strFName =
         * enum.nextElement().toString(); String strValue = (String)
         * ht.get(strFName); if (strFName.equalsIgnoreCase("CAPTION") ||
         * strFName.equalsIgnoreCase("TITLE")) { strValue =
         * sd.transKeyWord(strValue, strUserLang); } strHtml =
         * stru.replace(strHtml, "${" + strFName.toUpperCase() + "}", strValue); } }
         * strRet = strHtml;
         */
        return strRet;
    }

    /**
     * Calcule le nom (du template) à partir du chemin d'accès.
     *
     * @param pSPath
     *            Chemin d'accès (partiel) du template, ex : "dir/temp.htm"
     * @return Le nom du template, ex : "temp"
     */
    private String peelOffName(String pSPath) {
        String sRet = null;
        int pos1, pos2, lnPath;
        lnPath = pSPath.length();
        if ((pos1 = pSPath.lastIndexOf('/')) < 0)
            if ((pos1 = pSPath.lastIndexOf('\\')) < 0)
                pos1 = (-1);
        if ((pos2 = pSPath.lastIndexOf('.')) < 0)
            pos2 = lnPath;
        if (1 + pos1 < pos2)
            sRet = pSPath.substring(1 + pos1, pos2);
        else
            sRet = pSPath;
        return sRet;
    }

    /**
     * @return The current template text
     */
    public String getText() {
        return strTemplateText;
    }

    /**
     * Set the template text for processing
     *
     * @param text
     *            The template text
     */
    public void setText(String text) {
        strTemplateText = text;
    }

    /**
     * Process a template by FreeMarker using a SimpleHash root object
     *
     * @param shRoot
     *            A FreeMarker SimpleHash object
     * @param text
     *            The template text
     * @return The resulting string after processing
     * @throws IOException
     * @throws TemplateException
     */
    public String processByFM(SimpleHash shRoot, String text) throws IOException, TemplateException {
        strTemplateText = removeParamsBlock(strTemplateText, "params");
        strTemplateText = removeParamsBlock(strTemplateText, "DataFlow");
        StringWriter sw = new StringWriter();
        PrintWriter pwOut = new PrintWriter(sw);
        StringReader strmTmpl = new StringReader(text);
        Configuration conf = buildConfiguration();

        freemarker.template.Template template = new freemarker.template.Template(
                strTemplateName,
                strmTmpl,
                conf);
        template.process(shRoot, pwOut);
        return sw.toString();
    }

    /**
     * Process a template by FreeMarker using a SimpleHash root object
     *
     * @param shRoot
     *            A FreeMarker SimpleHash object
     *            param text
     *            The template text
     *            return The resulting string after processing
     * @throws IOException
     * @throws TemplateException
     */
    public void processByFM(SimpleHash shRoot, PrintWriter out)
                                                               throws IOException,
                                                               TemplateException {
        /*
        //
        // Exemple freemarker 2.3.10
        //
        // en rajoutant la classe qui suit
         *
         *
         *
         * package es.cls.core.template;
         *
         * import java.io.IOException;
         *
         * import es.cls.core.clsStaticData;
         * import freemarker.core.Environment;
         * import freemarker.template.TemplateException;
         * import freemarker.template.TemplateExceptionHandler;
         *
         * public class ESTemplateException implements TemplateExceptionHandler {
         * public void handleTemplateException(TemplateException te, Environment env, java.io.Writer out) throws TemplateException {
         *    try {
         *       //out.write("[ERROR: " + te.getMessage() + "]");
         *       out.write("");
         *    } catch (IOException e) {
         *    throw new TemplateException("Failed to print error message. Cause: " + e, env);
         *    }
         *    clsStaticData.tra.warn (te.getMessage());
         *
         * }
         *}
         *
        // les <foreach dans les template doivent aussi etre remplace par <#foreach
        Configuration cfg;

        //cfg = Configuration.getDefaultConfiguration();
        cfg = new Configuration ();
        cfg.setTemplateExceptionHandler(new ESTemplateException ());
        //cfg.setDirectoryForTemplateLoading(new File("D:\\Prog\\dev_eclipse\\workspace\\es_dev\\Templates"));
        cfg.setStrictSyntaxMode(false);
        cfg.setDefaultConfiguration(cfg);

        strTemplateText = removeParamsBlock(strTemplateText, "params");
        strTemplateText = removeParamsBlock(strTemplateText, "DataFlow");
        StringReader strmTmpl = new StringReader(strTemplateText);
        freemarker.template.Template template = new freemarker.template.Template("Template", strmTmpl, cfg);
        template.process(shRoot, out);
        */
        //
        // Exemple freemarker 2.3.10
        //
        // les <foreach dans les template doivent aussi etre remplace par <#foreach
        strTemplateText = removeParamsBlock(strTemplateText, "params");
        strTemplateText = removeParamsBlock(strTemplateText, "DataFlow");
        StringReader strmTmpl = new StringReader(strTemplateText);
        Configuration conf = buildConfiguration();

        freemarker.template.Template template = new freemarker.template.Template(
                strTemplateName,
                strmTmpl,
                conf);
        template.process(shRoot, out);
    }

    private Configuration buildConfiguration() {
        Configuration conf = new Configuration();
        conf.setClassicCompatible(true);
        conf.setStrictSyntaxMode(false);
        if (!clsStaticData._SecurityParams.displayErrorMessage()) {
            conf.setTemplateExceptionHandler(TemplateExceptionHandler.IGNORE_HANDLER);
        }
        return conf;
    }

    /**
     * Transform an XML string to a FreeMarker object
     *
     * @param strXml
     *            The XML string
     * @param strRS
     *            The name to give to the resultset
     * @param shRoot
     *            The root SimpleHash object (to which the new set will be
     *            added)
     * @throws JDOMException
     */
    public void xmlToFreeMarker(String strXml, String strRS, SimpleHash shRoot)
                                                                               throws JDOMException,
                                                                               IOException {
        SAXBuilder builder;
        org.jdom.Document documentJDOM;
        builder = new SAXBuilder();

        strXml = strXml.replace('\u0000', " ".charAt(0));
        documentJDOM = builder.build(new StringReader(strXml));
        @SuppressWarnings("deprecation")
        // SuppressWarningsFreeMarker
        TemplateModel model = new freemarker.ext.jdom.NodeListModel(documentJDOM);
        shRoot.put(strRS, model);
    }

    public void xmlToFreeMarker(Element element, String strRS, SimpleHash shRoot) {
        @SuppressWarnings("deprecation")
        // SuppressWarningsFreeMarker
        TemplateModel model = new freemarker.ext.jdom.NodeListModel(element);
        shRoot.put(strRS, model);
    }

    public void xmlToFreeMarker(Document jdom, String strRS, SimpleHash shRoot) {
        @SuppressWarnings("deprecation")
        // SuppressWarningsFreeMarker
        TemplateModel model = new freemarker.ext.jdom.NodeListModel(jdom);
        shRoot.put(strRS, model);
    }

    /**
     * Process the XML with a template in order to produce an output file
     *
     * @throws Exception
     */
    public void process() throws Exception {
        clsStaticData.tra.info("processing : " + strTemplateName);
        HashtableParams ht = htParams;
        FileUtil fu = new FileUtil();
        fu.setParams(ht);
        String strFPath = fu.getPathUtil(false);
        OutputStreamWriter osw = new OutputStreamWriter(
                new FileOutputStream(strFPath),
                clsStaticData.getDefaultEncoding());
        SimpleHash shRoot = (SimpleHash) getParamObj("FMRoot");
        if (shRoot == null)
            shRoot = new SimpleHash();

        if (ht.containsKey("XmlString")) {
            if (strFormType.equalsIgnoreCase("XSL") || strFormType.equalsIgnoreCase("XML") || strFormType.equals("XSLFO") || getParamString("xml",
                                                                                                                                            "no").equalsIgnoreCase("yes")) {
                String strXml = ht.getString("XmlString");
                String strHtm = strTemplateText;
                if (strFormType.equalsIgnoreCase("XML")) {
                    fu.saveToFile();
                }
                else if (strFormType.equalsIgnoreCase("XSL")) {
                    new XMLUtil().transform(strXml, strHtm, osw);
                    osw.close();
                }
                else if (strFormType.equalsIgnoreCase("XSLFO")) {
                    renderFO(strXml, strHtm, new FileOutputStream(strFPath));
                }
                else if (strFormType.equalsIgnoreCase("FM")) {
                    xmlToFreeMarker(strXml, "results", shRoot);
                }
            }
        }
        if (strFormType.equalsIgnoreCase("FM")) {
            for (Object strKey : htParams.keySet()) {
                Object obj = htParams.get(strKey.toString());
                if (obj instanceof String) {
                    String strValue = (String) obj;
                    if (strValue.length() <= 100)
                        shRoot.put(strKey.toString(), strValue);
                }
            }
            String str = processByFM(shRoot, strTemplateText);
            setParamValue("FileContent", str);
            setParamValue("VarName", "FileContent");
            fu.saveToFile();
        }
    }

    /**
     * Process a XML stream to display it in PDF format
     *
     * @param strXml
     *            The XML stream to transform in PDF
     * @param out
     *            The OutputStream object
     */
    public void renderFO(String strXml, String strHtm, OutputStream out) throws Exception {
        /*
         * try { String strRenderType = getParamString("RenderType", "pdf");
         * Driver driver = new Driver(); if (response == null) { if
         * (strRenderType.equalsIgnoreCase("pdf")) {
         * driver.setRenderer(Driver.RENDER_PDF); } else if
         * (strRenderType.equalsIgnoreCase("svg")) {
         * driver.setRenderer(Driver.RENDER_SVG); } else if
         * (strRenderType.equalsIgnoreCase("xml")) {
         * driver.setRenderer(Driver.RENDER_XML); } else if
         * (strRenderType.equalsIgnoreCase("txt")) {
         * driver.setRenderer(Driver.RENDER_TXT); } else if
         * (strRenderType.equalsIgnoreCase("ps")) {
         * driver.setRenderer(Driver.RENDER_PS); } else if
         * (strRenderType.equalsIgnoreCase("mif")) {
         * driver.setRenderer(Driver.RENDER_MIF); } } else { if
         * (strRenderType.equalsIgnoreCase("pdf")) {
         * response.setContentType(MimeUtil.APPLICATION_PDF);
         * driver.setRenderer(Driver.RENDER_PDF); } else if
         * (strRenderType.equalsIgnoreCase("svg")) {
         * response.setContentType(MimeUtil.APPLICATION_SVG);
         * driver.setRenderer(Driver.RENDER_SVG); } else if
         * (strRenderType.equalsIgnoreCase("xml")) {
         * response.setContentType(MimeUtil.APPLICATION_XML);
         * driver.setRenderer(Driver.RENDER_XML); } else if
         * (strRenderType.equalsIgnoreCase("txt")) {
         * response.setContentType(MimeUtil.TEXT_PLAIN);
         * driver.setRenderer(Driver.RENDER_TXT); } else if
         * (strRenderType.equalsIgnoreCase("ps")) {
         * response.setContentType(MimeUtil.APPLICATION_POSTSCRIPT);
         * driver.setRenderer(Driver.RENDER_PS); } else if
         * (strRenderType.equalsIgnoreCase("mif")) {
         * response.setContentType("application/x-mif");
         * driver.setRenderer(Driver.RENDER_MIF); } } FileUtil f = new
         * FileUtil(clsStaticData.getContextPath());
         * Configuration.put("baseDir", f.toURL().toExternalForm()); // Ceci
         * marche mieux pour inclure de nouvelles polices File userConfigFile =
         * new File(clsStaticData.getServerPath("conf/FOP/config.xml")); if
         * (userConfigFile.exists()) { Options options = new
         * Options(userConfigFile); if (options == null) {
         * clsStaticData.tra.warn("Options object is null for FOP
         * configuration"); } } /// fin de la modif ///
         * driver.setInputSource(input); driver.setOutputStream(out);
         * driver.run(); } catch (Exception e) { es.cls.core.clsStaticData.tra.error(e.getMessage(),e); }
         */
        String mimeType;
        mimeType = MimeUtil.APPLICATION_PDF;
        String strRenderType = getParamString("RenderType", "pdf");

        XMLUtil xmlutil = new XMLUtil();
        mimeType = xmlutil.getMimeContentFromExtension(strRenderType, response);

        xmlutil.renderFO(strXml, strHtm, out, mimeType);

    }

    /**
     * Enlève le bloc "params" du contenu d'un template, uniquement si usercode=admin
     * 
     * @param html
     *            Le contenu d'un template (flux html).
     * @return Le flux html sans le bloc "params".
     */
    public String removeParamsBlock(String html, String tagName) {
        String sRet;
        int iPos1, iPos2;
        boolean bDoIt = false;
        sRet = html;
        if (null != html) {
            bDoIt = !CurrentESSession.getUserCode().equals(clsStaticData.getAdminUserCode());
            if (bDoIt) {
                iPos1 = html.indexOf("<" + tagName + ">");
                iPos2 = html.indexOf("</" + tagName + ">");
                if (0 <= iPos1 && 0 <= iPos2 && iPos1 < iPos2) {
                    sRet = html.substring(0, iPos1) + html.substring(iPos2 + 9, html.length());
                }
            }
        }
        return sRet;
    }

    /**
     * @return The content type string
     */
    public String getContentType() {
        return strContentType;
    }

    /**
     * @return The form type string
     */
    public String getFormType() {
        return strFormType;
    }

    private void setUserCssName() {
        if (Template.userCssName == null) {
            String tagValue = "";
            String strFile = "";
    
            String sUserPath = clsStaticData.getContextPath() + "/css/" + clsStaticData.getAdminUserCode() + ".css";
            try {
                strFile = new FileUtil(sUserPath).getContent();
            }
            catch (Exception e) {
    
            }
            if (!strFile.equalsIgnoreCase("")) {
                int pos1 = strFile.indexOf("StyleChoisi");
                if (pos1 != -1) {
                    pos1 += "StyleChoisi".length() + 1;
                    int pos2 = strFile.substring(pos1).indexOf(";");
                    tagValue = strFile.substring(pos1, pos1 + pos2);
                }
            }
            Template.userCssName = tagValue;
        }
    }

    private class ContentDate {
        private String content;

        private Date   date;

        public ContentDate(String content, Date date) {
            this.content = content;
            this.date = date;
        }

        public String getContent() {
            return content;
        }

        public Date getDate() {
            return date;
        }

    }

    private static class TemplateValidation implements ValidationCallBack {
        public boolean isValid(String key, Object value) {
            boolean isValid = false;
            ContentDate cd = (ContentDate) value;
            long dateInserted = cd.getDate().getTime();
            File file = new File(key);
            long dateModified = file.lastModified();
            if (dateModified < dateInserted) {
                isValid = true;
            }
            return isValid;
        }
    }

}