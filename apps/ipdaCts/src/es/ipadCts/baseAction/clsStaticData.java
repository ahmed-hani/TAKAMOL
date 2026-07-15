package es.ipadCts.baseAction;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.apache.log4j.Category;
import org.apache.log4j.Logger;
import org.jdom.Element;

import es.cls.archives.ArchivesService;
import es.cls.archives.descr.DescrTypology;
import es.cls.archives.stores.StoreTypoAttributes;
import es.cls.control.ControlGeneric;
import es.cls.core.CoreService;
import es.cls.core.HashtableParams;
import es.cls.core.Maintenance;
import es.cls.core.clsObjPool;
import es.cls.core.container.Container;
import es.cls.core.container.ParamContainer;
import es.cls.core.db.DBConnectionManager;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.fs.FileUtil;
import es.cls.core.list.ESList;
import es.cls.core.list.ESList.ItemValue;
import es.cls.core.log.sqlHandler;
import es.cls.core.net.Mailer;
import es.cls.core.net.clsMail;
import es.cls.core.schedule.SchedulerManager;
import es.cls.core.security.Admin;
import es.cls.core.security.check.SecurityParams;
import es.cls.core.service.Service;
import es.cls.core.service.ServiceImpl;
import es.cls.core.service.ServiceManager;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.Dico;
import es.cls.core.sysobjects.Param;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.sysobjects.WebComp;
import es.cls.core.tools.ESException;
import es.cls.core.tools.ESSimpleDateFormat;
import es.cls.core.tools.StringUtil;
import es.cls.core.tools.xml.XMLUtil;
import es.cls.core.tools.xml.clsJDOM;


/**
 *  <br/>$Revision: 1.106.2.2 $
 *  <br/>$Date: 2016/02/18 08:42:07 $
 */
public class clsStaticData {

    public final static java.lang.String SDPARAM_CORE_CONTEXTPATH       = "core-contextpath";
    public final static java.lang.String SDPARAM_CORE_CONTEXTURL        = "core-contexturl";
    public final static java.lang.String SDPARAM_CORE_DEFENCODING       = "Def_Encoding";
    public final static java.lang.String SDPARAM_CORE_DEFXMLHEADER      = "Def_XmlHeader";
    public final static java.lang.String SDPARAM_CORE_ES_WORKSPACE      = "es_workspace";
    public final static java.lang.String SDPARAM_CORE_ACCESSMODE        = "AccessMode";
    public final static java.lang.String SDPARAM_CORE_VERIFYDOCAFTERPUT = "VerifyDocAfterPut";
    public final static java.lang.String ACCESSMODE_READ                = "read";
    public final static java.lang.String ACCESSMODE_READWRITE           = "read-write";
    

    /** nom du parametre dans CSPARAMS qui designe la taille maximal des fichiers uploadable, ici : "UploadMaxSize" */
    private String                                                    strUploadMaxSizeParam;                                                     // Le
    /** taille maximal par defaut des fichiers uploadable, ici : new Integer(2*1024*1024); */
    private Integer                                                   iUploadDefaultSize;                                                        // La


    private static String                                             workspace                      = null;
    
    // attribute used to check if new es workspace has been set (from VM argument)
    private static boolean                                            workspaceApartFromWebApp       = false;
    private static final String                                       HSPARAM_CODE                   = "PARAMS";
    private static Hashtable<String, Date>                            _hsReloadingDate               = new Hashtable<String, Date>();
    private static String                                             strParamsPath                  = "";
    private static String                                             strContextPath                 = "";
    private static Hashtable<String, String>                          hsParams                       = null;
    private static Hashtable<String, ArrayList<String>>               hsControl                      = null;
    private static Hashtable<String, String>                          hsDBs                          = null;
    private static boolean                                            firstConnexionDone             = false;
    private static Hashtable<String, String>                          hsDBKeys                       = null;
    private static Hashtable<String, String>                          hsTForms                       = null;

    private static String                                             strIDF                         = "yyyyMMdd";
    private static String                                             strVDF                         = "dd/MM/yyyy";
    private static String                                             strITF                         = "";                                       // HCL
    private static Hashtable<String, String>                          hsOldNames                     = null;
    private static Hashtable<String, String>                          hsNewNames                     = null;
    private static Hashtable<String, Hashtable<String, String>>       hsOther                        = null;
    private static Hashtable<String,ESList>                           hsLists                        = null;

    // hsStat is used to store the status of some classes (indexing, forms loading, ...)
    private static Hashtable<String, String>                          hsStat                         = new Hashtable<String, String>();
    // + the number of running servlets
    private static ConcurrentHashMap<String, AtomicLong>              s_ServletsUseCount             = new ConcurrentHashMap<String, AtomicLong>();

    // hsGlobal is used to store all global variables set by "SetAppVar" servlet
    private static Hashtable<String, String>                          hsGlobal                       = new Hashtable<String, String>();
    // Web Components
    private static WebComp                                            wbc;
    private static Hashtable<String, Object>                          htSysObj                       = new Hashtable<String, Object>();
    private static Dico                                               dico;
    private static boolean                                            isDBUsed                       = false;
    protected StringUtil                                              mSu                           = new StringUtil();

    // public objects
    public static ESSimpleDateFormat                                    dfIDF;
    public static ESSimpleDateFormat                                    dfVDF;
    public static ESSimpleDateFormat                                    dfSQL;
    public static ESSimpleDateFormat                                    dfISO;
    public static ESSimpleDateFormat                                    dfITF;                                                                     // HCL
    public static ESSimpleDateFormat                                    dfCF;

    public static String                                              dPortalDBName                  = "dPortal";
    public static String                                              dPortalDriver                  = "";
    public static String                                              dPortalURL                     = "";
    public static String                                              startDB                        = null;
    public static String                                              dPortalUser                    = "";
    public static String                                              dPortalPWD                     = "";
    public static String                                              dPortalSchema                  = "";
    public static String                                              dPortalUCase                   = "";
    public static String                                              strDefaultLang                 = "EN";
    public static String                                              strSecurityDB;
    public static String                                              dPortalRootLog                 = "";
    public static boolean                                             FromJNDI                       = false;
    public static Category                                            tra                            = Logger.getLogger(clsStaticData.class);
    public static sqlHandler                                          context;
    public String                                                     mSCR                          = "\n";
    public static clsObjPool                                          objPool;
    public static ThreadGroup                                         threadGroup;
    public static ServiceManager                                      _serviceManager;
    public static SchedulerManager                                    _SchedulerManager              = new SchedulerManager();
    public static SecurityParams                                      _SecurityParams                = new SecurityParams();
    private static Boolean                                            bJUnitSafe;
    private static Mailer                                             _mailer;
    public static int                                                 log4jDebugLevel;
    private static final Object s_Sync_hsParams = new Object();


    public boolean isSystemDBRunning() {
        boolean running;
        running = false;
        if (hsDBKeys != null) {
            if (hsDBKeys.size() > 0) {
                running = true;
            }
        }
        return running;
    }

    public static Boolean getJUnitSafe() {
        return bJUnitSafe;
    }

    public static String getWorkspace() {
        return clsStaticData.workspace;
    }

    public static Mailer getMailer() {
        if (_mailer == null) {
            _mailer = new Mailer();
        }
        return _mailer;
    }

    public static void setMailer(Mailer mailer) {
        HashMap<String, String> hmParams = new HashMap<String, String>();
        hmParams.put("mailer", mailer.toString());
        clsStaticData._serviceManager.copyXmlParameterToDB(serviceList.STR_CORE, "mailer", hmParams);
        _mailer = mailer;
    }
    public static void createThreadGroup() {
        java.util.Date date;
        String dateLong;

        date = new java.util.Date();
        dateLong = new Long(date.getTime()).toString();
        clsStaticData.threadGroup = new ThreadGroup("eversuite_threadgroup " + dateLong);
        // setDaemon(false) so ThreadGroup don't die if there is no more Theread, so we can later
        // add Thread
        clsStaticData.threadGroup.setDaemon(false);
    }

    public static void setWorkspace(String workspace) {
        if (workspace == null || workspace.length() == 0) {
            clsStaticData.workspace = clsStaticData.getContextPath();
            setWorkspaceApartFromWebApp(false);
        }
        else {
            clsStaticData.workspace = workspace;
            setWorkspaceApartFromWebApp(true);
        }
        clsStaticData.tra.info("es workspace will be : " + clsStaticData.workspace);
    }
    
    public static boolean isWorkspaceApartFromWebApp() {
        return workspaceApartFromWebApp;
    }

    public static void setWorkspaceApartFromWebApp(boolean workspaceApartFromWebApp) {
        clsStaticData.workspaceApartFromWebApp = workspaceApartFromWebApp;
    }

    /**
     *
     * @return true is the connexion to dPortal have been initialized
     */
    public static boolean isFirstConnexionDone() {
        return clsStaticData.firstConnexionDone;
    }

    public static void setFirstConnexionNotDone() {
        clsStaticData.firstConnexionDone = false;
    }

    public static void setFirstConnexionDone() {
        clsStaticData.firstConnexionDone = true;
    }

    private static clsStaticData instance = null;

    /**
     * Constructor for the clsStaticData object
     */
    private clsStaticData() {
        init();
        // Read the system database params (Driver & URL)
        if (strParamsPath.equals("")) {
            return;
        }
        // loadAll();
    }

    public static clsStaticData getInstance() {
        if (instance == null) {
            instance = new clsStaticData();
        }
        return clsStaticData.instance;
    }

    private void init() {
        strUploadMaxSizeParam = "UploadMaxSize";
        iUploadDefaultSize = new Integer(2 * 1024 * 1024);

        // Create Hashtable if not exist, with synchronized test protection
        initParams();

        loadService();
        
        initWorkspaceParam();
    }

    private void init(String strPath, boolean load) {
        init();
        if (strPath != null && !strPath.equalsIgnoreCase("none")) {
            strParamsPath = strPath;
            // String strSep = System.getProperty("file.separator");
            strPath = strPath.replace('\\', '/');
            int p = strPath.lastIndexOf("/");
            if (p != -1) {
                strContextPath = strPath.substring(0, p);
                // strContextPath = strContextPath.replace('\\', '/');
            }
        }
        if (load) {
            try {
                loadAll();
            }
            catch (Exception e) {
                clsStaticData.tra.error( e.getMessage(), e );
            }
        }
    }

    public static String getResource(String path) {
        String resourcePath;

        resourcePath = workspace + '/' + path;
        if (!new File(resourcePath).exists()) {
            resourcePath = clsStaticData.getContextPath() + '/' + path;
            if (!new File(resourcePath).exists()) {
                resourcePath = path;
            }
        }

        return resourcePath;
    }

    public static String getResource(String path, String elseValue) {
        String resourcePath;

        resourcePath = getResource(path);
        if (resourcePath.compareTo(path) == 0) {
            resourcePath = elseValue;
        }
        return resourcePath;
    }

    private clsStaticData(String strPath, boolean load) {
        init(strPath, load);
    }

    public static clsStaticData getInstance(String strPath, boolean load) {
        if (instance == null) {
            instance = new clsStaticData(strPath, load);
        }
        instance.init(strPath, load);

        return clsStaticData.instance;
    }

    /**
     * Constructor for the clsStaticData object
     *
     * @param strPath
     *            Description of the Parameter
     */
    private clsStaticData(String strPath) {
        init(strPath, false);
    }

    public static clsStaticData getInstance(String strPath) {
        if (instance == null) {
            instance = new clsStaticData(strPath);
        }
        instance.init(strPath, false);
        return clsStaticData.instance;
    }

    /**
     * Return first non null value found from:<br>
     * first: Core service parameter "Def_Encoding"<br>
     * second: CSPARAMS parameter "Def_Encoding"<br>
     * third: Default "ISO-8859-1"<br>
     *
     * @return First encoding info found
     */
    public static String getDefaultEncoding() {
        String val;

        val = getCoreParamString(SDPARAM_CORE_DEFENCODING, null);
        if (val == null) {
            val = hsParams.get(SDPARAM_CORE_DEFENCODING);
        }

        return val;
    }

    /**
     * Return first non null value found from:<br>
     * first: Core service parameter "Def_XmlHeader"<br>
     * second: hsParams parameter "Def_XmlHeader"<br>
     *
     * @return First encoding info found
     */
    public static String getDefaultXmlHeader() {
        String val;

        val = getCoreParamString(SDPARAM_CORE_DEFXMLHEADER, null);
        if (val == null) {
            val = hsParams.get(SDPARAM_CORE_DEFXMLHEADER);
        }

        return val;
    }

    /**
     * Stocke dans les donnees statiques des info sur le noyau comme le chemin physique
     * d'intallation d'EverSuite
     */
    public void loadCoreParams() {

        // Create Hashtable if not exist, with synchronized test protection
        initParams();

        // Chemin physique d'installation d'EverSuite, par exemple :
        // /user/local/tomcat/webapps/eversuite
        hsParams.put(SDPARAM_CORE_CONTEXTPATH, getContextPath());
        // The pair containsKey() then put() should be atomic for hsParams
        synchronized (s_Sync_hsParams) {
            if (!hsParams.containsKey( SDPARAM_CORE_DEFENCODING )) {
                hsParams.put( SDPARAM_CORE_DEFENCODING, "ISO-8859-1" );
            }
        }
        // Build a default XML header from the default encoding
        String strDefEnc = hsParams.get(SDPARAM_CORE_DEFENCODING);
        String strDefHead = "<?xml version=\"1.0\" encoding=\"" + strDefEnc + "\"?>";
        hsParams.put(SDPARAM_CORE_DEFXMLHEADER, strDefHead);
    }

    /**
     * Load all params in params.xml file
     */
    public void loadParamsXML() {
        if ((dPortalDriver.equals("") || dPortalURL.equals("")) && !strParamsPath.equals("")) {
            org.jdom.input.SAXBuilder builder;
            org.jdom.Document documentJDOM;
            builder = new org.jdom.input.SAXBuilder();
            try {
                Element eltRoot;
                String strJUnitSafe;
                //
                // Les 2 lignes de trace sur sortie standard sont utile
                // quand on a un probleme d'excution JDOM
                // qui fait crasher la JVM.DLL sans aucun message
                // ce cas peut se produire avec CATALINA
                //
                System.out.println("Reading default database parameters");

                FileUtil fu;
                File f;

                String paramLocation;

                paramLocation = System.getProperty("params_xml_location");

                if (paramLocation != null && paramLocation.length() > 0) {
                    fu = new FileUtil(paramLocation);
                }
                else {
                    String resourceParamsPath;

                    resourceParamsPath = clsStaticData.getResource("params.xml", strParamsPath);
                    fu = new FileUtil(resourceParamsPath);
                }
                f = fu.getFile();

                documentJDOM = builder.build(f);
                System.out.println("Read ok !");
                eltRoot = documentJDOM.getRootElement();
                dPortalDBName = eltRoot.getChildText("DBName").trim();
                dPortalDriver = eltRoot.getChildText("Driver").trim();
                dPortalURL = eltRoot.getChildText("URL").trim();
                startDB = eltRoot.getChildTextTrim("startdb");
                dPortalUser = eltRoot.getChildText("UserCode").trim();
                dPortalPWD = eltRoot.getChildText("PassWord").trim();
                Element eltSchema = eltRoot.getChild("Schema");
                if (eltSchema != null)
                    dPortalSchema = eltSchema.getTextTrim();
                dPortalUCase = eltRoot.getChildText("UpperCase").trim();
                strDefaultLang = eltRoot.getChildText("DefaultLang").trim();

                Element eltJndi = eltRoot.getChild("FromJNDI");
                if (eltJndi != null) {
                    FromJNDI = Boolean.parseBoolean( eltJndi.getTextTrim() );
                }

                // SecurityDB is the name of the Databases where are store
                // CSUSER, CSUSERROLE, etc...
                // builder used by User.java
                strSecurityDB = eltRoot.getChildTextTrim("SecurityDB");
                if (strSecurityDB == null) {
                    strSecurityDB = dPortalDBName;
                }

                //
                // <JUnit_safe>false</JUnit_safe> indicate that the JUnit test
                // may be destructive, CREATE TABLE , INSERT, DELETE, ....
                //
                strJUnitSafe = eltRoot.getChildTextTrim("JUnit_safe");
                if (strJUnitSafe != null && strJUnitSafe.compareTo("false") == 0) {
                    bJUnitSafe = new Boolean(false);
                }
                else {
                    bJUnitSafe = new Boolean(true);
                }

                Element eltDF = eltRoot.getChild("DateFormat");
                strIDF = eltDF.getChildText("internal");
                strVDF = eltDF.getChildText("visible");
                dfIDF = new ESSimpleDateFormat(strIDF);
                dfVDF = new ESSimpleDateFormat(strVDF);
                dfSQL = new ESSimpleDateFormat(eltDF.getChildText("sql"));
                dfISO = new ESSimpleDateFormat("yyyyMMdd");
                dfCF = new ESSimpleDateFormat("yyyyMMddhhmmss");
                strITF = eltDF.getChildText("time"); // HCl
                dfITF = new ESSimpleDateFormat(strITF); // HCL
                hsOldNames = new Hashtable<String, String>();
                hsNewNames = new Hashtable<String, String>();
                Element eltFields = eltRoot.getChild("FieldNames");
                if (eltFields != null) {
                    Object[] objFields = eltFields.getChildren().toArray();
                    for (int i = 0; i < objFields.length; i++) {
                        Element eltField = (Element) objFields[i];
                        String strName = eltField.getName();
                        String strValue = eltField.getText();
                        hsOldNames.put(strName, strValue);
                        hsNewNames.put(strValue, strName);
                    }
                }
                isDBUsed = true;
            }
            catch (Exception e) {
                tra.info("File System Mode => No System DataBase");
                return;
            }
        }
    }

    /**
     * @return true if dPortal Upper Case
     */
    public static boolean dPortalUpperCase() {
        return clsStaticData.dPortalUCase.equalsIgnoreCase("yes");
    }
    /**
     * Cette méthode teste si l'utilisateur connecté est admin ou non Pour l'instant on vérifie
     * simplement le nom
     *
     * @return true / false
     */
    public static boolean isAdmin(String usercode) {
        boolean isAdmin = false;
        String strAdminUserCode;

        strAdminUserCode = getAdminUserCode();
        if (usercode != null && !usercode.equals(""))
            isAdmin = usercode.equalsIgnoreCase(strAdminUserCode);
        else
            isAdmin = dPortalUser.equalsIgnoreCase(strAdminUserCode);
        return isAdmin;
    }
    
    
    /**
     * Check if user is 'admin' user and if he is furthermore pass security rights
     * @see Admin#isAllowed()
     * 
     * @param userCode user to check authorizations
     * @return  true if it's 'super' admin, false otherwise
     */
    public static boolean isAdminAllowed(String userCode) {
        return isAdmin(userCode) && Admin.isAllowed();
    }

    public static boolean isLearningAllowed() {
        boolean bIsLearningAllowed = String.valueOf(true).equalsIgnoreCase(System.getProperty("IsLearningAllowed"));
        return CoreService.getInstance().getParamBoolValue("SecurityLearningMode", false) && (clsStaticData.isAdminAllowed(CurrentESSession.getUserCode()) || bIsLearningAllowed);
    }

    public static boolean isRoleAdmin(String usercode) {
        boolean isAdmin = isAdmin(usercode);
        if (!isAdmin) {
            try {
                UserAPI user = new UserAPI(usercode);
                RoleAPI adminRole = new RoleAPI(getAdminRole());
                isAdmin = user.hasRole(adminRole);
            }
            catch (ESException e) {
                clsStaticData.tra.error( e.getMessage(), e );
            }
        }
        return isAdmin;
    }

    public static final String getAdminRole() {
        return "Admin";
    }

    public static final String getAdminUserCode() {
        return "admin";
    }

    public static final String getGuestUserCode() {
        return "guest";
    }

    /**
     * General Load
     */
    public void loadAll() throws Exception {
        objPool = clsObjPool.getInstance();
        if (isDBUsed) {
            loadParamsXML();
        }
        loadParams();
        loadService();
        loadCoreParams(); // Chargement des donnees noyau
        if (isDBUsed) {
            setObjects();
            // loadTables();
            loadDBs();
            loadDico();
            loadTableForms();
            loadOtherTables();
            loadLists();
        }
        // new Message().load(true);
    }

    private void initParams() {
        // Do not synchronize if not needed
        if (hsParams == null) {
            // Create Hashtable if not exist, with synchronized test protection
            synchronized (s_Sync_hsParams) {
                if (hsParams == null) {
                    hsParams = new Hashtable<String, String>();
                }
            }
        }
    }

    private static void loadLists() {
        hsLists = new Hashtable<String, ESList>();
        String strSqllist = "select * from CSLISTS";
        String[] arrayDBList =  DBConnectionManager.getInstance().getDataSourcesName();
        for (int i = 0 ; i < arrayDBList.length ; i++) {
            if (ESList.existsInDB(arrayDBList[i])) {
                DBUtil db = null;
                ResultSet rs = null;
                try {
                    db = new DBUtil(arrayDBList[i]);
                    rs = db.execQueryPrepareStatement("CSLISTS", strSqllist, null, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
                    while (rs.next()) {
                        ESList list = new ESList(arrayDBList[i], rs);
                        hsLists.put(list.getUniqueName(), list);
                    }
                } catch (Exception e) {
                   clsStaticData.tra.error( e.getMessage(), e );
                }finally{
                    DBUtil.closeRS(rs);
                    DBUtil.close(db);
                }
            }
        }
    }


    private void loadService() {
        if (clsStaticData._serviceManager == null) {
            es.cls.core.service.ServiceManager serviceManager;

            serviceManager = new es.cls.core.service.ServiceManager();
            clsStaticData._serviceManager = serviceManager;
        }
    }
    
    private void initWorkspaceParam() {
        
        CoreService coreService = new CoreService();
        String workspaceParam = coreService.getParamValue(clsStaticData.SDPARAM_CORE_ES_WORKSPACE);
        setWorkspace(workspaceParam);
    }

    /**
     * Load all params PARAMS table Where 'ParamCode' like 'HTML' or 'PARAM' Fill two distinct Hash
     * Tables like : ParamSeq | Content
     */
    public void loadParams() {

        // Read the PARAM section in csParams table
        try {
            if (hsParams == null) {
                synchronized (s_Sync_hsParams) {

                    if (hsParams == null) {
                        hsParams = new Hashtable<String, String>();

                        Param param = new Param();
                        Enumeration<String> keys = param.keys();
                        while (keys.hasMoreElements()) {
                            
                            String strKey = keys.nextElement();
                            String strVal = param.getFieldValue( strKey, "CONTENT" );

                            ParamContainer.Param containrParam = _serviceManager.getParam( strKey, Container.Referer.I_XML );
                            if (containrParam != null && containrParam.hasPriority()) {
                                strVal = containrParam.getValue();
                            }

                            hsParams.put( strKey, strVal );
                        }
                        _mailer=null;
                        
                        // load paramaters on param.xml files
                        ParamContainer paramContainer;
                        for(String serviceName : _serviceManager.getServiceList()) {
                            
                            if(_serviceManager.isInstantiated(serviceName)) {
                                
                                paramContainer = new ParamContainer("apps/"+serviceName+"/conf/param.xml");
                                List<ParamContainer.Param> xmlParams = (List<ParamContainer.Param>) paramContainer.list();
                                
                                for (ParamContainer.Param xmlParam : xmlParams) {
                                    
                                    if(xmlParam.hasPriority()) {
                                        hsParams.put( xmlParam.getId(), xmlParam.getValue() );
                                    }
                                }
                                
                            }
                        }

                        hsControl = new Hashtable<String, ArrayList<String>>();
                        if (isDBUsed) {
                            DBUtil dbSys = null;
                            ResultSet rs = null;
                            try {
                                dbSys = new DBUtil();
                                String strSql = "Select * From CSPARAMS Where ParamCode in ('HTML', 'HTMLC', 'HTMLF', 'CONTROL', 'INDEX')";
                                rs = dbSys.execQueryPrepareStatement("CSPARAMS", strSql, (List<Field>)null);
                                if (rs == null) {
                                    return;
                                }
                                while (rs.next()) {
                                    String strCode = rs.getString( "ParamCode" );
                                    String strSeq = rs.getString( "ParamSeq" );
                                    String strContent = "";
                                    try {
                                        strContent = rs.getString( "Content" );
                                    }
                                    catch (Exception e) {
                                        strContent = "";
                                    }
                                    // Permet de ne pas declencher d'exception lors de
                                    // l'ajout dans la table de Hash
                                    // et donc de passer sur tout les parametres
                                    if (strContent == null) {
                                        strContent = "";
                                    }
                                    if (strCode.equalsIgnoreCase( "html" ) || strCode.equalsIgnoreCase( "htmlc" ) || strCode.equalsIgnoreCase( "htmlf" )) {
                                        // hsHtml.put(strSeq, strContent);
                                    }
                                    else if (strCode.equalsIgnoreCase( "control" )) {
                                        setControlTags( strSeq, strContent );
                                    }
                                    else if (strCode.equalsIgnoreCase( "INDEX" )) {
                                        /* String sLabel = null;
                                        try {
                                            sLabel = rs.getString("Description");
                                        }
                                        catch (Exception th) {
                                            sLabel = "";
                                        }
                                        addIndex(strSeq, sLabel, strContent); */
                                    }
                                    else {
                                        hsParams.put( strSeq, strContent );
                                    }
                                }
                            }
                            finally {
                                DBUtil.closeRS( rs );
                                DBUtil.close( dbSys );
                            }
                        }

                        hsParams.put( "dPortalURL", dPortalURL );
                        hsParams.put( "dPortalDBName", dPortalDBName );
                        hsParams.put( "SecurityDB", strSecurityDB );
                        if (getParamValue( "VO-CalendarBeginHour" ).equals( "" )) {
                            hsParams.put( "VO-CalendarBeginHour", "0" );
                        }
                    }

                    if (wbc == null) {
                        wbc = new WebComp();
                    }
                    else { // Do not load twice, new WebComp() above allready did load()
                        wbc.load();
                    }
                }
            }

            setReloadingDate(HSPARAM_CODE);
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
        }
    }

    /**
     * Set the Reloading Date of one objects group
     *
     * @param HastableCode
     *            A code representing a static objects group
     */
    private void setReloadingDate(String code) {
        _hsReloadingDate.put(code, new java.util.Date());
    }

    /*
     * Get the Reloading Date of one objects group @param HastableCode A code
     * representing a static objects group private static java.util.Date
     * getReloadingDate(String code) { return (java.util.Date)
     * _hsReloadingDate.get(code); }
     */

    /**
     * Get the Reloading Date of params objects
     *
     * @return Date object
     */
    public static java.util.Date getReloadingDateParams() {
        return _hsReloadingDate.get(HSPARAM_CODE);
    }

    /**
     * Load 'CSDATABASES' table Fill three distinct Hash Tables which contains : - DataBase Names -
     * DataBase Keys - Drivers
     */
    private void loadDBs() {
        // Read the PARAM section in csParams table
        DBUtil dbSys = null;
        ResultSet rs = null;
        String strSql = "";
        try {
            // Read declared databases
            if (hsDBs == null) {
                hsDBs = new Hashtable<String, String>();
                hsDBKeys = new Hashtable<String, String>();
                dbSys = new DBUtil();
                strSql = "Select * From CSDATABASES";
                rs = dbSys.execQueryPrepareStatement("CSDATABASES", strSql, null, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
                if (rs != null) {
                    ResultSetMetaData rsmd = rs.getMetaData();
                    // Do not modify hsParams if currently initializing
                    synchronized (s_Sync_hsParams) {
                        while (rs.next()) {
                            String strDBName = rs.getString("DBName");
                            String strKey = dbSys.getFieldValue(rs, rsmd, 1, null);
                            hsDBs.put(strKey, strDBName);
                            hsDBKeys.put(strDBName, strKey);
                            hsParams.put(strDBName + "-Key", strKey);
                        }
                    }
                }
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error("dbSys=" + dbSys + ", strSQL=" + strSql);
            clsStaticData.tra.error( e.getMessage(), e );
        }
        finally {
            DBUtil.closeRS( rs );
            DBUtil.close( dbSys );
        }
    }

    /**
     * Load 'csNewDico' table Fill a Hash Table like : KeyWord-Lang | Translating exemple : Last
     * name-FR | Nom
     */
    private void loadDico() throws Exception {
        if (dico == null)
            dico = new Dico();
        dico.load();
    }




    /**
     * Load the record of 'csParams' table where ParamCode='PARAM' and ParamSeq='LOAD' The content
     * of this record looks like : <?xml version="1.0"?> <params> <param> <DBName>dPortal</DBName>
     * <TableName>csAds</TableName> <KeyField>dKey</KeyField> <ValueField>adCode</ValueField>
     * <Where>adType = 'random'</Where> </param> <param> ..... </param> </params> Fill a Hash Table
     * like : TableName | HTable with HTable fills like : KeyField | ValueField
     */
    public void loadOtherTables() {
        try {
            if (hsOther == null) {
                String strParams = getParamValue("LOAD", "");
                if (!strParams.equals("")) {
                    hsOther = new Hashtable<String, Hashtable<String, String>>();
                    XMLUtil xmlu = new XMLUtil();
                    Vector<HashtableParams> vctParams = xmlu.getParamsVector(strParams, false);
                    for (int i = 0; i < vctParams.size(); i++) {
                        HashtableParams hash = vctParams.get(i);
                        String strDBName = hash.getString("DBName", clsStaticData.dPortalDBName);
                        String strTableName = hash.getString("TableName", "");
                        String strWhere = hash.getString("Where", "");
                        String strKeyField = hash.getString("KeyField", "");
                        String strValueField = hash.getString("ValueField", "");
                        if (strTableName.equals("") || strKeyField.equals("") || strValueField.equals("")) {
                            continue;
                        }
                        String strSql = "Select " + strKeyField + ", " + strValueField + " From " + strTableName;
                        if (!strWhere.equals("")) {
                            strSql += " Where " + strWhere;
                        }
                        System.out.println("Start loading " + strTableName);
                        int intCtr = 0;
                        ResultSet rs = null;
                        DBUtil dbData = null;
                        try {
                        dbData = new DBUtil(strDBName);
                        rs = dbData.execQuery(strSql);
                        if (rs != null) {
                            Hashtable<String, String> hsTable = new Hashtable<String, String>();
                            while (rs.next()) {
                                String strKey = dbData.getFieldValue(rs, strKeyField);
                                String strValue = dbData.getFieldValue(rs, strValueField);
                                hsTable.put(strKey, strValue);
                                intCtr++;
                            }
                            hsOther.put(strTableName, hsTable);
                        }
                        } finally {
                            DBUtil.closeRS(rs);
                            rs = null;
                            DBUtil.close(dbData);
                            dbData = null;
                        }
                        System.out.println("End loading " + strTableName + " - " + intCtr + " records");
                    }
                }
            }
        }
        catch (Exception e) {
            tra.error("loadOtherTables error", e);
        }
        finally {
        }
    }

    /**
     * Load 'csTableForms' table Fill a Hash Table like : DBName-TableName-FormType | FormName
     * exemple : Product-Item-insert | InsertItem
     */
    private void loadTableForms() {
        DBUtil dbSys = null;
        ResultSet rs = null;
        String strSql = "";

        // @TODO : ARU : Plantage ici lors du deploiement sous LINUX

        try {
            // Read dictionnary entries
            if (hsTForms == null) {
                hsTForms = new Hashtable<String, String>();
                dbSys = new DBUtil();
                strSql = "Select * From CSTABLEFORMS";
                rs = dbSys.execQueryPrepareStatement("CSTABLEFORMS", strSql, (ArrayList<DBUtil.Field>)null);
                if (rs == null) {
                    return;
                }
                while (rs.next()) {
                    String strDBName = rs.getString("DBName").toLowerCase();
                    String strTableName = rs.getString("TableName").toLowerCase();
                    String strFormName = rs.getString("FormName");
                    String strFormType = rs.getString("FormType");

                    if (strFormType != null) {
                        strFormType = strFormType.toLowerCase();
                    }
                    else {
                        strFormType = "";
                    }

                    int p = "/insert/update/show/query/".indexOf(strFormType);
                    if (p != -1) {
                        hsTForms.put(strDBName + "-" + strTableName + "-" + strFormType, strFormName);
                    }
                }
            }
        }
        catch (Exception e) {
            tra.debug("dbSys=" + dbSys + ", strSQL=" + strSql);
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(dbSys);
        }

    }

    /**
     * Get a hash table with a table name
     *
     * @param strTableName
     *            Table name
     * @return The Hash Table corresponding to the table name. Otherwise, Return an empty Hash table
     */
    public Hashtable<String, String> getHTOtherTables(String strTableName) {
        Hashtable<String, String> hsRet = null;
        if (hsOther != null)
            if (hsOther.containsKey(strTableName)) {
                hsRet = hsOther.get(strTableName);
            }
        return hsRet;
    }

    /**
     * Get a hash table with all parameters in memory
     *
     * @return The Hash Table corresponding to all parameters in memory
     */
    public static Hashtable<String, String> getHsParams() {
        Hashtable<String, String> result;

        // Wait for hsParams to be fully initialized
        synchronized (s_Sync_hsParams) {
            result = hsParams;
        }

        return result;
    }

    /**
     * Get a series of values corresponding to the keys
     *
     * @param strTableName
     *            Table name
     * @param strKeys
     *            One or many keys separated by the third param
     * @param strSep
     *            Separator
     * @return The values found in the hashtable separated by strSep
     */
    public String getHTValues(String strTableName, String strKeys, String strSep) {
        Hashtable<String, String> ht = getHTOtherTables(strTableName);
        String strVals = "";
        if (ht != null) {
            StringTokenizer stk = new StringTokenizer(strKeys, strSep);
            while (stk.hasMoreTokens()) {
                String strToken = stk.nextToken();
                if (ht.containsKey(strToken)) {
                    if (!strVals.equals("")) {
                        strVals += strSep;
                    }
                    strVals += ht.get(strToken).toString();
                }
            }
        }
        return strVals;
    }

    /**
     * Get the content of a PARAM.HTML 'csParam' recording
     *
     * @param strElement
     *            key represented by the 'ParamSeq' field recording
     * @return A string containing the value of 'Content' field recording Otherwise an empty string
     *         is return
     */
    public static String getHtmlElement(String strElement) {
        return wbc.getComp(strElement);
    }

    /**
     * Get the tags list of a PARAM.CONTROL 'csParam' recording
     *
     * @param strControlName
     *            key represented by the 'ParamSeq' field recording
     * @return A List containing authorized tags Otherwise null
     */
    public List<String> getControlTags(String strControlName) {
        ArrayList<String> alstTags = hsControl.get(strControlName);
        return alstTags;
    }

    /**
     * Set the content of a PARAM.CONTROL 'csParam' recording
     *
     * @param strElement
     *            key represented by the 'ParamSeq' field recording
     * @param strContent
     *            Content of a record PARAM.CONTROL
     * @return true if all is OK Otherwise false
     */
    private boolean setControlTags(String strSeq, String strContent) {
        boolean bRet = false;
        ArrayList<String> alstTags = new ArrayList<String>();
        if (!strContent.equals("")) {
            StringTokenizer stk = new StringTokenizer(strContent, ",");
            while (stk.hasMoreElements()) {
                String strOneTag = stk.nextElement().toString().trim();
                alstTags.add(strOneTag);
            }
            hsControl.put(strSeq, alstTags);
        }
        bRet = true;
        return bRet;
    }

    /**
     * Get the content of a parameter of the "core" service
     *
     * @param paramname
     *            Name of the parameter
     * @param defaultvalue
     *            Value tu return if the parameter does not exist
     * @return Parameter string value or default value
     */
    static public String getCoreParamString(String paramname, String defaultvalue) {
        return ((ServiceImpl) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_CORE))).getParamValue(paramname,
                                                                                                                            defaultvalue);
    }

    /**
     * Get the content of a 'csParams' recording
     *
     * @param strParam
     *            key represented by the 'Paramcode' field recording
     * @return A string containing the vlue of 'Content' field recording Otherwise an empty string
     *         is return
     */
    public String getParamValue(String strParam) {
        return getParamString(strParam, "");
    }

    static public String getParamString(String strParam) {
        return getParamString(strParam, "");
    }

    /**
     * Get the content of a 'csParams' recording
     *
     * @param strParam
     *            key represented by the 'Paramcode' field recording
     *            user Preference will be returned if exists
     * @param strDefault
     *            String to return if the key is not found
     * @return A string containing the value of 'Content' field recording Otherwise strDefault is
     *         return
     */
    public String getParamValue(String strParam, String strDefault) {
        return getParamString(strParam, strDefault);
    }

    /**
     * Get the content of a 'csParams' recording
     *
     * @param servicename
     *            Service Name
     *            key represented by the 'Paramcode' field recording
     * @param paramname
     *            key represented by the 'Paramcode' field recording
     * @param defaultvalue
     *            String to return if the key is not found
     * @return A string containing the value of 'Content' field recording Otherwise defaultvalue is
     *         return
     */
    static public String getServiceParamValue(
                                              String servicename,
                                              String paramname,
                                              String defaultvalue) {
        return ((ServiceImpl) (clsStaticData._serviceManager.getService(servicename))).getParamValue(paramname,
                                                                                                     defaultvalue);
    }

    static public String getParamString(String strParam, String strDefault) {
        String strValue;

        strValue = CurrentESSession.getUserPreference(strParam, null);
        if (strValue == null ) {
            if (hsParams != null) {
                strValue = hsParams.get(strParam);
            }

            if (strValue == null) {
                String strServiceParamValue;

                try {
                    strServiceParamValue = _serviceManager.getParamValue(strParam);
                }
                catch (Exception e) {
                    strServiceParamValue = null;
                }
                if (strServiceParamValue != null && !strServiceParamValue.equals("")) {
                    strValue = strServiceParamValue;
                }
                else {
                    strValue = strDefault;
                }
            }
        }

        return strValue;
    }

    /**
     * @return Renvoi la taille maximal que peut uploader un utilisateur
     * @throws NumberFormatException
     */
    public int getUploadMaxSize() {
        String strUpLoadMaxSize;
        Integer intUpLoadMaxSize;

        strUpLoadMaxSize = getParamValue(strUploadMaxSizeParam, iUploadDefaultSize.toString());
        strUpLoadMaxSize.trim();
        try {
            intUpLoadMaxSize = new Integer(strUpLoadMaxSize);
        }
        catch (NumberFormatException e) {
            intUpLoadMaxSize = iUploadDefaultSize;
            clsStaticData.tra.error("Invalid value for " + strUploadMaxSizeParam + " : " + strUpLoadMaxSize);
            // throw e;
        }
        return intUpLoadMaxSize.intValue();
    }

    /**
     * Get the content of a PARAM.HTML 'csParam' recording
     *
     * @param strElement
     *            key represented by the 'ParamSeq' field recording. It can look like 'xxxx:yyyy',
     *            then key becomes 'xxxx'
     * @return A string containing the value of 'Content' field recording Otherwise an empty string
     *         is return
     */
    public String getControl(String strElement) {
        int p = strElement.indexOf(":");
        String strCnt = "";
        if (p == -1) {
            strCnt = strElement;
        }
        else {
            strCnt = strElement.substring(0, p);
        }
        return getHtmlElement(strCnt);
    }

    /**
     * Set Date format
     */
    private void setObjects() {
        String strDF = getParamValue("InternalDateFormat");
        if (!strDF.equals("")) {
            dfIDF = null;
            dfIDF = new ESSimpleDateFormat(strDF);
        }
        strDF = getParamValue("VisibleDateFormat");
        if (!strDF.equals("")) {
            dfVDF = null;
            dfVDF = new ESSimpleDateFormat(strDF);
        }
    }

    /**
     * General Clear
     */
    public void clear() {
        // attention on ne doit pas ici reinitiliase la varialbe workspace cf PrepApp.java
        hsParams = null;
        hsDBs = null;
        hsDBKeys = null;
        hsTForms = null;
        hsOther = null;
    }

    public void reloadParams() {
        // Make clients of hsParams to wait for the reload to complete
        synchronized (s_Sync_hsParams) {
            // hsHtml = null;
            hsParams = null;
            loadParams();
        }
    }

    public static void reloadCodedList() {
        clearCacheList();
        loadLists();
    }


    public static  void clearCacheList() {
        hsLists = null;
    }



    public void reloadTables() {
        TableDesc.clearAllDesc();
    }

    public void reloadDBs() {
        hsDBs = null;
        hsDBKeys = null;
        loadDBs();
    }

    public void reloadDico() throws Exception {
        // hsDico = null;
        dico.load(true);
    }

    public void reloadTForms() {
        hsTForms = null;
        loadTableForms();
    }



    public void reloadOtherTables() {
        hsOther = null;
        loadOtherTables();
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
                strValue = dico.translate(strArg, strLang);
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
     * Get a word translation keyword and Lang
     *
     * @param strKeyWord
     *            Word to translate
     * @param lang
     *            Translation Lang ("FR" by default)
     * @return The translation of Word Otherwise Word
     */
    public static String transKeyWord(String strKeyWord, String lang) {
        String strValue = dico.translate(strKeyWord, lang);
        return strValue;
    }

    /**
     * Translate a Keyword using the language parameter. Use the default string if the translation
     * is not found
     *
     * @param strKeyWord
     *            Word to translate
     * @param strLang
     *            Translation Lang ("FR" by default)
     * @param strDefault
     *            Default string to use if the translation is not found
     * @return The translation of Word Otherwise Word
     */
    public static String transKeyWord(String strKeyWord, String strLang, String strDefault) {
        String strValue = transKeyWord(strKeyWord, strLang);
        if (strValue.equals(strKeyWord) && !strDefault.equals("")) {
            strValue = strDefault;
        }
        return strValue;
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
                        rs = null;
                        DBUtil.close(dbData);
                        dbData = null;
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
     * Get the table key with the table name The table name can be of two forms : If the concerned
     * data base is the data base systeme, strTableName must be the REAL table name ex : CSUSER else
     * strTableName must be composed whith DB name and tablename ex : eversuitework-NOTICES
     *
     * @param strTableName
     *            The table name
     * @return The table key
     */
    public String getTableKey(String strTableName) {
        TableDesc tdesc;
        String sRet;

        try {
            String[] dBNameTableName;
            String dBName;
            String tableName;

            dBNameTableName = strTableName.split("-");

            if (dBNameTableName.length > 1) {
                dBName = dBNameTableName[0];
                tableName = dBNameTableName[1];
            }
            else {
                dBName = clsStaticData.dPortalDBName;
                tableName = strTableName;

            }
            tdesc = new TableDesc(dBName, tableName);
            sRet = tdesc.getTableKey();
        }
        catch (Exception e) {
            sRet = "";
            clsStaticData.tra.error( e.getMessage(), e );
        }

        return sRet;
        /*
        String sRet = "";
        if (hsTables.get(strTableName) != null)
            sRet = hsTables.get(strTableName).toString();
        return sRet;
        */
    }

    /**
     * Get the table key with the data base name and table name
     *
     * @param strDBName
     *            The data base name
     * @param strTableName
     *            The table name
     * @return The table key
     */
    public String getTableKey(String strDBName, String strTableName) {
        String strRet = "";

        try {
            TableDesc tdesc = new TableDesc(strDBName, strTableName);
            strRet = tdesc.getTableKey();
        }
        catch (Exception e) {
            strRet = "";
            clsStaticData.tra.error( e.getMessage(), e );
        }

        return strRet;
    }

    /**
     * Get the table name with a table key. To use carefuly because a table is defined with the
     * couple tableName/DBName
     *
     * @param strTableKey
     *            The table key
     * @return If the table is found, the table name Else an empty string
     */
    public String getTableName(String strTableKey) {
        String tableName = "";
        String[] aRet = getDBTableName(strTableKey);
        if (aRet != null)
            tableName = aRet[1];
        return tableName;
    }

    /**
     * Get the data base name and the table name with a table key
     *
     * @param strTableKey The table key
     * @return If the table is found, a string array containing the data base name and the table name Else return null.
     * @deprecated
     */
    public String[] getDBTableName(String strTableKey) {
        DBUtil dbu = null;
        ResultSet rs = null;
        String[] aRet = null;

        try {
            dbu = new DBUtil();
            Vector<DBUtil.Field> vFields = new Vector<DBUtil.Field>();
            vFields.add(new DBUtil.Field("DKEY", strTableKey, java.sql.Types.NUMERIC));
            rs = dbu.execQueryPrepareStatement("CSTABLES", "select DBNAME,TABLENAME from CSTABLES where DKEY= ? ", vFields);
            rs.next();

            aRet = new String[2];
            aRet[0] = rs.getString("DBNAME");
            aRet[1] = rs.getString("TABLENAME");
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(dbu);
        }
        return aRet;
    }

    /**
     * @param strDBKey
     * @return 
     */
    public String getDBName(String strDBKey) {
        if (hsDBs.get(strDBKey) == null) {
            return "";
        }
        else {
            return hsDBs.get(strDBKey).toString();
        }
    }

    /**
     * @param strDBName
     * @return 
     */
    public int getDBKey(String strDBName) {
        if (hsDBKeys.get(strDBName) == null) {
            return 0;
        }
        else {
            return new Integer(hsDBKeys.get(strDBName).toString()).intValue();
        }
    }

    /* ------------------------------------------------------------- */
    public boolean sameDateFormat() {
        return dfIDF.equals(dfVDF);
    }

    public static String getNewName(String strOldName) {
        String strNewName = strOldName;
        if (hsOldNames.get(strOldName) != null) {
            strNewName = hsOldNames.get(strOldName);
        }
        return strNewName;
    }

    public static String getOldName(String strNewName) {
        String strOldName = strNewName;
        if (hsNewNames.get(strNewName) != null) {
            strOldName = hsNewNames.get(strNewName);
        }
        return strOldName;
    }

    public void sendErrorToAdmin(Exception exObj) {
        exObj.printStackTrace();
        StringWriter sw = new StringWriter();
        PrintWriter out = new PrintWriter(sw);
        exObj.printStackTrace(out);
        String mailer = getCoreParamString("mailer", "");
        if (!mailer.equals("")) {
            try {
                clsMail objClsMail = new clsMail(serviceList.STR_CORE);
                objClsMail.setSubject("dPortal exception");
                objClsMail.setText(sw.toString());
                objClsMail.sendMail();
            }
            catch (Exception e) {
                tra.error(e.getMessage(),e);
            }
        }
    }

    /**
     * Get items list stored in <code>hsLists</code>
     *
     *
     * @param tdesc     current table description
     * @param strFName  current fied name
     * @param strValue  field value
     * @return  a items collection corresponding to list. Return a
     */
    private static List<ItemValue> getListItems(TableDesc tdesc, String strFName, String strValue) {
        List<ItemValue> items = null;
        if (strValue.length() > 0) {
            String strControl = tdesc.getFieldProp(strFName, "control");
            if (strControl.startsWith("list")) {
                String listname = tdesc.getControlItem(strFName, "ListName");
                String dbname = tdesc.getControlItem(strFName, "DBName");
                if ((listname != null) && (dbname != null)) {

                    ESList list = getList(dbname,listname);
                    if (list != null && list.isCoded()) {
                        List<String> values  = tdesc.getValues(strFName, strValue);

                        items = list.get(values);
                    }
                }

            }
        }

        return items;
    }

    /**
     * Get the label corresponding to a value in a coded list
     *
     *
     * @param tdesc     current table description
     * @param strFName  current fied name
     * @param strValue  field value
     * @return  a label corresponding to list real value
     * @throws Exception
     */
    public static String getCodedListValues(TableDesc tdesc, String strFName, String strValue) throws Exception {
        String strNewVal = "";
        List<ItemValue> items = getListItems(tdesc, strFName,  strValue);
        if (items != null) {
            for (ItemValue item : items) {
                if (strNewVal.length()>0) {
                    strNewVal += tdesc.getSeparator(strFName);
                }
                strNewVal += item.getLabel();
            }
        }
        else {
            strNewVal = strValue;
        }
        return strNewVal;
    }


    /**
     * Get the HTML corresponding  to a real value. Use by link and list controls.
     *
     *
     * @param tdesc     current table description
     * @param strFName  current fied name
     * @param strValue  field value
     * defaultHTML the default value if no correspondance founded.
     * @return  a HTML element.
     */
    public static String getHtmlLabel(TableDesc tdesc, String strFName, String strValue, String defaultHTML)  {
        String htmLabel = "";
        List<ItemValue> items = getListItems(tdesc, strFName,  strValue);
        if (items != null) {
            for (ItemValue item : items) {
                if (htmLabel.length()>0) {
                    htmLabel += tdesc.getSeparator(strFName);
                }
                htmLabel += item.getHtml();
            }
        }
        else {
            htmLabel = defaultHTML;
        }

        return htmLabel;
    }





    /**
     * return the object ESlist representing the listname
     * @param listName must be dbname.listname
     * @return ESList representing the listname
     */
    private static ESList getList(String listName) {
        if (hsLists == null) {
            loadLists();
        }
        return hsLists.get(listName);
    }


    public static ESList getList(String dbname, String listName) {
       return getList(ESList.getUniqueName(dbname,listName));
    }



    public String getKeyValues(TableDesc tdesc, String strFName, String strValue, String strLang) throws Exception {
        return getKeyValues(tdesc, strFName, strValue, strLang, null,false,false);
    }
    public String getKeyValues(TableDesc tdesc, String strFName, String strValue, String strLang, HashMap<String,String>hshCache)  throws Exception {
    	return getKeyValues(tdesc, strFName, strValue, strLang, hshCache, false,false);
    }
    public String getKeyValues(TableDesc tdesc, String strFName, String strValue, String strLang, HashMap<String,String>hshCache,boolean includeIndexFields,boolean bTransField)  throws Exception {
    	return getKeyValues(tdesc, strFName, strValue, strLang, hshCache, includeIndexFields, bTransField, null);
    }
    
    
    public String getKeyValues(TableDesc tdesc, String strFName, String strValue, String strLang, HashMap<String,String>hshCache,boolean includeIndexFields,boolean bTransField,Map<String, String>  realUKValue)  throws Exception {
        String strNewVal = strValue;
        boolean bsrcincludedinft=false;
        if (strValue.length() > 0) {
            if (hshCache != null && hshCache.containsKey(tdesc.getDBName()+tdesc.getTableName()+strFName+strValue+strLang)) {
                strNewVal = hshCache.get(tdesc.getDBName()+tdesc.getTableName()+strFName+strValue+strLang);
            }
            else {
            	ControlGeneric control = tdesc.getControlEquals(strFName, "typoAtt" );
            	String strSepar = "/";
            	String strSep = tdesc.getSeparator(strFName);
                if (strSep.equals("")) {
                    strSep = strSepar;
                }

                if (control != null) {
                    String alias = control.getParameter("Alias");
                    
                    // prevent conflicts between Typology and TypoAttr tables
                    if(!DescrTypology.isInternal(alias)) {
                        
                        TableDesc td = new TableDesc(ArchivesService.getInstance().getDBDataName(), StoreTypoAttributes.TABLENAME);
                        strNewVal = processLinkLabel(td, td.getUKField(), strValue, strSep,StoreTypoAttributes.FIELDS.VALUE.toString(), null,
                                                     false,
                                                     false,realUKValue,false,CurrentESSession.getPreferedUserLanguage());
                    }
                }

                control = tdesc.getControlStartWith(strFName, "link", "thes", "tm", "cats");
                if (control != null) {
                    boolean varInControl = (control.getControlValue().indexOf("${") > -1);


                    String strRetFld = control.getParameter("ReturnField");
                    String strTbl = control.getParameter("TableName");
                    String strDbl = control.getParameter("DBName");
                    List<String> srcFieldList = control.getParameterList("SrcFields");
                    String strSrcFields = control.getParameter("SrcFields");
                    String strIndexFields = tdesc.getControlItem(strFName, "IndexFields");

                    if (srcFieldList != null && srcFieldList.size()>0 && !strRetFld.equals(srcFieldList.get(0))) {
                        if (varInControl) {
                            strLang = strLang.substring(0, 2);
                            strRetFld = mSu.replace(strRetFld, "${se.language}", strLang);
                            strTbl = mSu.replace(strTbl, "${se.language}", strLang);
                            strDbl = mSu.replace(strDbl, "${se.language}", strLang);
                            strSrcFields = mSu.replace(strSrcFields, "${se.language}", strLang);
                        }

                        TableDesc td = new TableDesc(strDbl, strTbl);
                        //preliminary work on bug#62309
                        //disable test on following line
                        //to allow link on fild that isn't UKField
                        if (td.getUKField().equalsIgnoreCase(strRetFld)) {
                            strNewVal = processLinkLabel(td, strRetFld, strValue, strSep,
                                    strSrcFields, strIndexFields,
                                    includeIndexFields,
                                    bsrcincludedinft, realUKValue,!varInControl && bTransField,strLang);
                        }
                        if (!varInControl && bTransField) {
                            strNewVal = dico.translate(strNewVal, strLang);
                        }
                    }
                }


                if (hshCache != null) {
                     hshCache.put(tdesc.getDBName()+tdesc.getTableName()+strFName+strValue+strLang,strNewVal);
                }
            }
        }
        return strNewVal;
    }

    private String processLinkLabel(TableDesc td, String strRetFld, String strValue, String strSep, String strSrcFields, String strIndexFields,  boolean includeIndexFields,
            boolean bsrcincludedinft,Map<String, String> realUKValue,boolean bTransField, String strLang)
        {

        String strNewVal= strValue;
        String strDbl = td.getDBName();
        String strTbl = td.getTableName();
        String strDBTable = td.getDBTable();


        if (getHTOtherTables(strTbl) != null) {
            strNewVal = getHTValues(strTbl, strValue, strSep);
        }
        else if (!strSrcFields.trim().equals("")) {
            List<DBUtil.Field> fields = getFields(strValue,
                                                    strSep,
                                                    strRetFld);
            if (fields.size() > 0) {
            	int offset = 1;
                String filter = getFilter(strRetFld, fields);

                String strSql = "Select " + strRetFld +","+ td.getUKField() +" AS INTRNALREF ,";
                if (td.getUKField().equalsIgnoreCase(strRetFld)) {
                	strSql = "Select " + strRetFld +",";
                	offset = 0;
                }
                if(includeIndexFields && strIndexFields!=null && strIndexFields.length() > 0){

                      if(strIndexFields.toLowerCase().contains(strSrcFields.toLowerCase())){
                          strSql+= strIndexFields;
                          bsrcincludedinft=true;
                      }else{
                          strSql+=strSrcFields + "," + strIndexFields;
                          bsrcincludedinft=false;
                      }

                }else{
                    strSql += strSrcFields;
                }
                strSql+=" From " + strDBTable + " Where " + filter;
                DBUtil dbLink = null;
                ResultSet rsLink = null;
                try {
                    dbLink = new DBUtil(strDbl);
                    rsLink = dbLink.execQueryPrepareStatement(strDBTable, strSql, fields);
                    String strVals = "";
                    HashtableParams ht = new HashtableParams();
                    while (rsLink != null && rsLink.next()) {
                        String key = rsLink.getString(1);
                        if(includeIndexFields && strIndexFields.length() > 0){

                             String[] arrft=strIndexFields.split(",");
                            for(String ft:arrft ){
                                String value = rsLink.getString(ft);

                                if (value == null) {
                                    value = "";
                                }
                                ht.add(key, value);
                            }
                            if(!bsrcincludedinft){
                                 String value = rsLink.getString(strSrcFields);

                                 if (value == null) {
                                     value = "";
                                 }
                                 ht.add(key, value);
                            }
                        }else{
                             String value = rsLink.getString(2+offset);

                             if (value == null) {
                                 value = "";
                             }
                             ht.put(key, value);
                        }

                    }
                    DBUtil.closeRS(rsLink);
                    rsLink = null;
                    StringTokenizer stk = new StringTokenizer(strValue, strSep);
                    while (stk.hasMoreTokens()) {
                        String token = stk.nextToken();
                        if (ht.containsKey(token)) {
                            if (!strVals.equals("")) {
                                strVals += strSep;
                            }
                            String curval = ht.getMultiValue(token).toString(strSep); 
                            if (bTransField) {
                                curval = dico.translate(curval, strLang);
                            }
                            strVals += curval;
                            if (realUKValue != null) {
                                realUKValue.put( token,curval);
                            }
                        }
                    }
                    if (!strVals.equals("")) {
                        strNewVal = strVals;
                    }
                }
                catch (Exception e) {
                    tra.error("getKeyValues error", e);
                }
                finally {
                    DBUtil.closeRS(rsLink);
                    rsLink = null;
                    DBUtil.close(dbLink);
                    dbLink = null;
                }
            }
            else {
                strNewVal = strValue;
            }
        }
        return strNewVal;
    }


    private Vector<DBUtil.Field> getFields(String strValue, String separator, String ukfield) {
        Vector<DBUtil.Field> fields = new Vector<DBUtil.Field>();
        if (strValue != null) {
            StringTokenizer stk = new StringTokenizer(strValue, separator);
            while (stk.hasMoreTokens()) {
                String sTok = stk.nextToken().trim();
                if (0 < sTok.length()) {
                    fields.add(new DBUtil.Field(ukfield, sTok));
                }
            }

        }
        return fields;
    }

    private String getFilter(String ukfield, List<?> fields) {
        String filter = "";

        if (fields.size() == 1) {
            filter = ukfield + " = ?";
        }
        else {
            filter = ukfield + " in(";
            for (int i = 0; i < fields.size(); i++) {
                filter += i > 0 ? ",?" : "?";
            }
            filter += ")";
        }
        return filter;
    }


    //------------------------ Operations status

    public Hashtable<String, String> getStatObj() {
        return hsStat;
    }

    public void putStat(String strKey, String strValue) {
        hsStat.put(strKey, strValue);
    }

    public String getStat(String strKey) {
        String strRet = "";
        if (hsStat.containsKey(strKey)) {
            strRet = hsStat.get(strKey);
        }
        return strRet;
    }

    public int getIntStat(String strKey) {
        int intRet = 0;
        try {
            if (hsStat.containsKey(strKey)) {
                String strRet = hsStat.get(strKey).toString();
                intRet = (new Integer(strRet)).intValue();
            }
        }
        catch (Exception e) {
            intRet = 0;
        }
        return intRet;
    }
    //----------- Operations status


    //------------------------ Servlets use counter

    static public long incAndGetServletUseCount( String hashKey ) {

        AtomicLong counter = s_ServletsUseCount.get( hashKey );
        if (counter == null) {
            counter = createServletCounter( hashKey );
        }

        return counter.incrementAndGet();
    }

    static public long decAndGetServletUseCount( String hashKey ) {
        long result = 0;

        if (hashKey != null && hashKey.length() > 0) {
            AtomicLong counter = s_ServletsUseCount.get( hashKey );
            if (counter == null) {
                try {
                    throw new Exception( "*** Cannot decrement a non existing servlet counter: " + hashKey );
                }
                catch (Exception e) {
                    clsStaticData.tra.error( e.getMessage(), e );
                }
            }
            result = counter.decrementAndGet();
        }
        
        return result;
    }

    static private AtomicLong createServletCounter( String hashKey ) {
        AtomicLong counter;

        // synchronized is used only if a counter does not exist
        synchronized (clsStaticData.class) {
            // Test again inside synchronized block is the only way to be safe
            counter = s_ServletsUseCount.get( hashKey );
            if (counter == null) {
                counter = new AtomicLong( 0 );
                s_ServletsUseCount.put( hashKey, counter );
            }
        }

        return counter;
    }

    static public Element getServletsUseCountJDOM() {

        List<Process> procosses = getServletsUseCount();

        org.jdom.Element eltRoot = new Element("RuningProcess");

        for (Process process : procosses) {
            org.jdom.Element eltCounter = clsJDOM.addContent(eltRoot, "Process");
            clsJDOM.addContent(eltCounter, "Name", process.getName());
            clsJDOM.addContent(eltCounter, "Value", process.getValue());
        }
        return eltRoot;
    }
    
    
    /**
     * 
     * @return the number of active servlets
     */
    static public List<Process> getServletsUseCount() {
        List<Process> listprocess = new ArrayList<clsStaticData.Process>();
        clsStaticData.Process process = null;
        Enumeration<String> counters = s_ServletsUseCount.keys();
        while (counters.hasMoreElements()) {
            String key = counters.nextElement();
            AtomicLong counter = s_ServletsUseCount.get( key );
            process = new Process(key, String.valueOf(counter.get()));
            listprocess.add(process);
        }
        return listprocess;
    }
    
    
    /**
     * Inner class to  represent The Process Object
     *
     */
    public static class Process{
        private String name;
        private String value;
        
        public Process() {}

        public Process(String name, String value) {
            super();
            this.name = name;
            this.value = value;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
        
    }
    
    //----------- Servlets use counter



    public static Hashtable<String, String> getGlobal() {
        return hsGlobal;
    }

    public String getAppVar(String strName) {
        String strRet = "";
        if (hsGlobal.containsKey(strName)) {
            strRet = hsGlobal.get(strName);
        }
        return strRet;
    }

    public void setAppVar(String strName, String strValue) {
        hsGlobal.put(strName, strValue);
    }

    /**
     * We use this function to get the value of a given session variable. It returns <b>the default
     * string</b> if the attribute is not found in the session object. It works only if the stored
     * object is a string.
     *
     * param session A Http Session object
     *
     * @param strAttribute
     *            Attribute name
     * @param strDefault
     *            The default value which is used if the attribute is not found
     * @return A String of the attribute's value or an empty string for unknown attributes
     */
    public String getSessionValue(String strAttribute, String strDefault) {
        if (CurrentESSession.getAttribute(strAttribute) == null) {
            return strDefault;
        }
        else {
            return CurrentESSession.getAttribute(strAttribute).toString();
        }
    }

    /**
     * Ajoute un nouvel élément à l'ensemble des descriptions d'index. Chaque clé dans m_htIndex est
     * une string : "DBName:TableName:FieldName", la valeur appartenant à cette clé est un hashtable
     * contenant une seule clé : le nom de l'index et la valeur : le libellé de l'index. Exemple :
     * paramètrage dans csParams {ParamSeq, Description, Content} : {"IX01", "Premier Index",
     * "Loris:UNIMARC:zz200,zz300"} et {"IX02", "Deuxième Index", "Loris:UNIMARC:zz400ind1,zz300"}.
     * La structure de m_htIndex sera : "Loris:UNIMARC:zz200" "IX01", "Premier Index"
     * "Loris:UNIMARC:zz300" {"IX01", "Premier Index"} et {"IX02", "Deuxième Index"}
     * "Loris:UNIMARC:zz400ind1" {"IX02", "Deuxième Index"}
     */
    /*
     * private void addIndex(String p_sIxName, String p_sIxLabel, String
     * p_sIxDesc) { if (p_sIxName == null || p_sIxDesc == null) return;
     * StringTokenizer stk = null; stk = new StringTokenizer(p_sIxDesc, ":"); if
     * (3 == stk.countTokens()) { String sDB = null, sTab = null, sFlds = null;
     * sDB = stk.nextToken().trim(); sTab = stk.nextToken().trim(); sFlds =
     * stk.nextToken().trim(); stk = new StringTokenizer(sFlds, ","); if (0 <
     * stk.countTokens()) { String sId = null; while (stk.hasMoreTokens()) { sId =
     * sDB + ":" + sTab + ":" + stk.nextToken().trim(); Hashtable ht = null; if
     * (null == m_htIndex) { m_htIndex = new Hashtable(); ht = new Hashtable();
     * ht.put(p_sIxName, (null == p_sIxLabel) ? "" : p_sIxLabel);
     * m_htIndex.put(sId, ht); } else { ht = (Hashtable) (m_htIndex.get(sId));
     * if (null == ht) { ht = new Hashtable(); ht.put(p_sIxName, (null ==
     * p_sIxLabel) ? "" : p_sIxLabel); m_htIndex.put(sId, ht); } else {
     * ht.put(p_sIxName, (null == p_sIxLabel) ? "" : p_sIxLabel); } } // if
     * m_htIndex == null } // while stk } // if 0 < stk.count } // if 3 ==
     * stk.count }
     */
    /**
     * Contruit une liste de tous les index (spécifiés par les notices de type 'INDEX' de CSPARAMS)
     * concernant une table donnée.
     *
     * @param p_sDB
     *            Le nom de la base de données.
     * @param p_sTN
     *            Le nom de la table.
     * @param p_htIx
     *            Les index spécifiés sur cette table. Chaque clé dans la hashtable est le nom d'un
     *            index et la valeur y associée est le ibellé.
     */
    /*
    public void getAllIndexOfTable(String p_sDB, String p_sTN, Hashtable p_htIx) {
        if (p_sDB != null && p_sTN != null && p_htIx != null && m_htIndex != null) {
            String sTmp = p_sDB + ":" + p_sTN + ":";
            Enumeration enu = m_htIndex.keys();
            while (enu.hasMoreElements()) {
                String sId = (String) enu.nextElement();
                if (sId.startsWith(sTmp)) {
                    Hashtable ht = (Hashtable) m_htIndex.get(sId);
                    Enumeration enu2 = ht.keys();
                    while (enu2.hasMoreElements()) {
                        String sIxName = (String) enu2.nextElement();
                        if (!p_htIx.containsKey(sIxName)) {
                            String sIxLabel = (String) ht.get(sIxName);
                            p_htIx.put(sIxName, sIxLabel);
                        }
                    }
                }
            }
        }
    } */

    /**
     * Returns special table form
     *
     * @param strTableTmpl
     *            DBName + "-" + TableName + "-" + Mode string
     * @return String The template name that will replace one of the standard templates
     */
    public String getTableForm(String strTableTmpl) {
        String strRep = "";
        if (hsTForms.containsKey(strTableTmpl)) {
            strRep = hsTForms.get(strTableTmpl);
        }
        return strRep;
    }

    /**
     * Get the application context path
     *
     * @return The web application context path
     */
    public static String getContextPath() {
        return strContextPath;
    }

    /**
     * Set the application context path
     *
     * @param path
     *            The context path string
     */
    public void setContextPath(String path) {
        strContextPath = path;
    }

    /**
     * Like ESServlet.getServerPath(), but use strContextPath and FileUtil to build an absolute path
     * instead of context.getRealPath(). path can contain : ./, ../, a relative path to EverSuite,
     * an absolute path
     *
     * @param path
     *            absolute, ro relative to EverSuite
     * @return the absolute path string, or the original string
     * @throws IOException
     */
    static public String getServerPath(String path) throws IOException {
        // If something in prefix, try to obtain an absolute path
        // It can contain : ./, ../, a relative path, an absolute path
        FileUtil file = new FileUtil(path);
        // If not an absolute path, resolve it against EverSuite path
        if (!(file.isAbsolute() || path.startsWith("/") || path.startsWith("\\")) || !file.exists() || !file.isDirectory())
            file = new FileUtil(strContextPath, path);

        if (file.exists() /*&& file.isDirectory()*/)
            path = file.getCanonicalPath(); // getAbsolutePath, plus resolve ./
        // and ../

        return path;
    }

    static public Service getService(String serviceName) {
        return clsStaticData._serviceManager.getService(serviceName);
    }

    static public void removeServiceFromMemory(String serviceName) {
        clsStaticData._serviceManager.removeFromMemory(serviceName);
    }

    /**
     * Gives the absolute path to the DocJAIPrefix parameter. The resulting path is guaranteed to
     * not end with a "/" or "\". The path is tested to exist and to be a directory. If the
     * parameter DocJAIPrefix is empty or doesn't exists, it is the same as ./
     *
     * @return Absolute path to DocJAIPrefix, or "" if error
     */
    static public String getDocPrefixPath() {
        String path = "";

        if (hsParams != null) {
            String prefix = getCoreParamString("DocJAIPrefix", "");

            try {
                // If something in prefix, try to obtain an absolute path
                path = getServerPath(prefix);
                // Return without trailing / or \
                if (path.length() != 1 && (path.endsWith("/") || path.endsWith("\\")))
                    path = path.substring(0, path.length() - 1);
            }
            catch (Exception e) {
                clsStaticData.tra.error("*** Bad parameter value for DocJAIPrefix in CSPARAMS, ", e);
            }
        }

        return path;
    }

    /**
     * Gives the complete path to the DocRoot. Adds a "/" or "\" if missing. The resulting path is
     * guaranteed to not end with a "/" or "\". There is no filesystem access to verify anything
     * about validity.
     *
     * @return The concatenation of the parameters DocJAIPrefix + DocRoot
     */
    static public String getDocRootPath() {
        String path = "";

        if (hsParams != null) {
            String prefix = getDocPrefixPath();
            if (prefix.length() > 0) {
                String root = ((ServiceImpl) (_serviceManager.getService(ServiceManager.serviceList.STR_CORE))).getParamValue("DocRoot");
                if (root.length() > 0) {
                    if (!root.startsWith("/") && !root.startsWith("\\") && !prefix.equals("/"))
                        prefix += File.separator;

                    path = prefix + root;

                    if (path.endsWith("/") || path.endsWith("\\"))
                        path = path.substring(0, path.length() - 1);
                }
                else
                    clsStaticData.tra.error("*** DocRoot parameter missing in CSPARAMS");
            }
        }

        return path;
    }

    /**
     * Gives the complete URL to the DocRootPrefix. The resulting URL is guaranteed to not end with
     * a "/". There is no filesystem access to verify anything about validity.
     *
     * @return The url in the parameter DocRootPrefix
     */
    static public String getDocPrefixURL() {
        String url = "";

        if (hsParams != null) {
            String prefix = ((ServiceImpl) (_serviceManager.getService(ServiceManager.serviceList.STR_CORE))).getParamValue("DocRootPrefix");

            if (prefix != null && prefix.length() > 0) {
                if (!prefix.endsWith("/"))
                    url = prefix;
                else
                    url = prefix.substring(0, prefix.length() - 1);
            }
            else
                clsStaticData.tra.error("*** Bad parameter value for DocRootPrefix or DocRoot in CSPARAMS");
        }

        return url;
    }


    /**
     * Put an object in the static system objects Hashtable
     *
     * @param strKey
     *            The object key
     * @param obj
     *            The object to save
     */
    public static void setSysObj(String strKey, Object obj) {
        if (obj != null) {
            htSysObj.put(strKey, obj);
        }
        else {
            if (htSysObj.containsKey(strKey)) {
                htSysObj.remove(strKey);
            }
        }
    }

    /**
     * Get an object from the static system objects Hashtable
     *
     * @param strKey
     *            The object key
     * @return The object
     */
    public static Object getSysObj(String strKey) {
        return htSysObj.get(strKey);
    }

    /**
     * Get the WebComp object
     *
     * @return The WebComp Object
     */
    public WebComp getWebComp() {
        return wbc;
    }

    /**
     * Get the Dico object
     *
     * @return The Dico Object
     */
    public static Dico getDico() {
        if (dico == null)
            dico = new Dico();
        return dico;
    }

    public static boolean isDBUsed() {
        return isDBUsed;
    }

    /**
     * Insert a parameter, or update a parameter previously read from CSPARAMS The change can be
     * persistent and saved into CSPARAMS In case of insertion the parameter get the attribute :
     * PARAMCODE=PARAM
     *
     * @param strParam
     *            Name of the parameter to insert or update
     * @param strValue
     *            Value of the parameter
     * @param persitent
     *            true if the new value has to be persistent and saved into CSPARAMS
     */
    public static void setParamString(String strParam, String strValue, boolean persitent) {
        if (hsParams != null) {
            hsParams.put( strParam, strValue );
        }

        if (persitent == true) {
            es.cls.core.container.ParamContainer.Param param = null;

            try {
                param = _serviceManager.getParam(strParam);
            }
            catch (Exception e) {
            }

            if (param != null) {
                // The parameter is found, save it if necessary
                if (!strValue.equals(param.getValue())) {
                    param.setValue(strValue);
                    param.saveToDB();
                }
            }
            else {
                // The parameter is not found into a param.xml associated to a
                // service
                param = new es.cls.core.container.ParamContainer.Param(
                                es.cls.core.container.Container.Referer.I_DB,
                                strParam,
                                "all",
                                strParam,
                                strValue,
                                "false");
                param.saveToDB();
            }
        }
    }

    /**
     * @return The current webapp context http url as defined in the parameter core_contexturl
     */
    static public String getESContext() {
        return getCoreParamString(SDPARAM_CORE_CONTEXTURL, "");
    }

    /**
     * @return The current ES webapp name with common format host:port/context
     */
    static public String getESWebAppName() {
        String servername;

        try {
            servername = clsStaticData.getESContext();
            int pos = servername.indexOf( "://" );
            if (pos != -1) {
                servername = servername.substring( pos + 3 );
            }
    
            if (servername.endsWith( "/" )) {
                servername = servername.substring( 0, servername.length() - 1 );
            }
        }
        catch (Exception e) {
            servername = "";
        }

        return servername;
    }


    public static void setParamString(String strParam, String strValue) {
        setParamString(strParam, strValue, true);
    }

    public static boolean isReadOnlyAccessMode() {
        return isReadOnlyAccessMode(CurrentESSession.getUserCode());
    }

    public static boolean isReadOnlyAccessMode(String usercode) {
        boolean readOnlyMode = false;

        if (!isAdmin(usercode)) {
            String acessMode = getCoreParamString(SDPARAM_CORE_ACCESSMODE, ACCESSMODE_READWRITE);
            readOnlyMode = acessMode.equalsIgnoreCase(ACCESSMODE_READ);

            if (readOnlyMode) {
                try {
                    Maintenance maintenance = new Maintenance(usercode);
                    readOnlyMode = !maintenance.isActive();
                }
                catch (Exception e) {
                    clsStaticData.tra.error( e.getMessage(), e );
                }
            }
        }
        return readOnlyMode;
    }

    

}
