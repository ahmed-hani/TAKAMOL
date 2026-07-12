package es.srv.core.admin;

import java.io.IOException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.planetj.servlet.filter.compression.CompressingFilterStats;

import es.cls.core.CoreService;
import es.cls.core.ESVersion;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBConnectionManager;
import es.cls.core.db.DBUtil;
import es.cls.core.net.DCOMProvider;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.license.LicenseService;
import es.cls.msv.server.MSVThreadMonitor;
import es.cls.sis.IncIndexManager;
import es.srv.core.ESServlet;
import freemarker.template.SimpleHash;
import freemarker.template.SimpleSequence;
import freemarker.template.TemplateModel;

/**
 * This servlet is used to display some monitoring informations:
 * <ul>
 * <li>Full Text indexing</li>
 * <li>Number of connections</li>
 * <li>Number of number of threads for each servlet</li>
 * <li>List of all global variables</li>
 * </ul>
 * 
 *  <br/>$Revision: 1.24.2.1 $
 *  <br/>$Date: 2016/03/22 15:59:03 $
 */

public class Monitor extends ESServlet {

    private static final String TAG_VALUE = "value" ; 
    private static final Runtime         s_runtime  = Runtime.getRuntime();

    /**
     * Process the HTTP Post request
     * 
     * Will show the state of EverSuite, ConnectionPool,Incremental Indexing, Servelt usage, Memory,
     * ...
     * 
     *@param request
     *            The http request object
     *            <ul>
     *            <li>URL Sample: Monitor?Template=Admin/Monitor
     *            <li>with &showconnection=true will trace on the console the list of the current
     *            connection and their call stack</li>
     *            <li>with &RestartConnections=true all the connection pool will be reset
     *            </ul>
     *@param response
     *            The http response object
     *@exception ServletException
     *                An Exception object
     *@exception IOException
     *                An Exception object
     */
    public void doPost(HttpServletRequest request, HttpServletResponse response)
                                                                                throws ServletException,
                                                                                IOException {

        // Si showconnection == true, alors on demande le rafraichissement des connection
        // et on affiche la liste des connexions donnees
        // Attention on affiche aussi Throwable().printStackTrace pour localiser la demande de
        // connexion
        // ceci ressemble bcp a une exception
        //
        // This must be before any EverSuite treatement because if there is no more free connection,
        // we must not be block in Monitor before show the connection

        HttpSession session = request.getSession( false );
        if (session != null) {

            ServletContext ctx = session.getServletContext();
            // in a JSP, "ctx" is already available as the "application" variable
            CompressingFilterStats stats = (CompressingFilterStats) ctx.getAttribute(CompressingFilterStats.STATS_KEY);
    
            if (stats != null) { // Les stats on ete active dans web.xml
                clsStaticData.tra.debug("NumRequestsCompressed           : " + new Double( stats.getNumRequestsCompressed()));
                clsStaticData.tra.debug("NumResponsesCompressed          : " + new Double( stats.getNumResponsesCompressed()));
                clsStaticData.tra.debug("RequestAverageCompressionRatio  : " + new Double( stats.getRequestAverageCompressionRatio()));
                clsStaticData.tra.debug("RequestCompressedBytes          : " + new Double( stats.getRequestCompressedBytes()));
                clsStaticData.tra.debug("RequestInputByte                : " + new Double( stats.getRequestInputBytes()));
                clsStaticData.tra.debug("ResponseAverageCompressionRatio : " + new Double( stats.getResponseAverageCompressionRatio()));
                clsStaticData.tra.debug("ResponseCompressedBytes         : " + new Double( stats.getResponseCompressedBytes()));
                clsStaticData.tra.debug("ResponseInputBytes              : " + new Double( stats.getResponseInputBytes()));
                clsStaticData.tra.debug("TotalRequestsNotCompressed      : " + new Double( stats.getTotalRequestsNotCompressed()));
                clsStaticData.tra.debug("TotalResponsesNotCompressed     : " + new Double( stats.getTotalResponsesNotCompressed()));
            }
    
            SimpleSequence ssRunningCon;
            SimpleHash shRunningCon;
            String strShowConnection;
    
            ssRunningCon = new SimpleSequence();
            shRunningCon = new SimpleHash();
            strShowConnection = request.getParameter("showconnection");
            if (strShowConnection != null && strShowConnection.compareTo("true") == 0) {
                DBConnectionManager instDBCM;
                Vector<String> vRunningCon;
                Iterator<String> itRunningCon;
    
                instDBCM = DBConnectionManager.getInstance();
                instDBCM.showConnection();
                vRunningCon = instDBCM.getRunningConnection();
                itRunningCon = vRunningCon.iterator();
                while (itRunningCon.hasNext()) {
                    String callStack;
    
                    callStack = itRunningCon.next();
                    shRunningCon.put(TAG_VALUE, callStack);
                    ssRunningCon.add(shRunningCon);
                }
                System.gc(); // Pour invoquer le GC, et permettre d eventuellement supprimer les references sur DBUtil inutile
            }
    
            clsParams params = null;
            DBUtil dbSys = null;
            ResultSet rs = null;
            try {
                params = new clsParams(request, response, getServletContext());
                CoreService.getInstance().checkUserRight(null, CoreService.Rights.Management.MONITOR);
                if (params.checkTemplate()) {
                    DBConnectionManager instDBCM;
    
                    instDBCM = DBConnectionManager.getInstance();
                    if (clsStaticData.isAdmin(CurrentESSession.getUserCode())) {
                        // Look at "Free Connexions" command
                        String paramFreeConnections = params.getRequestParam("RestartConnections", String.valueOf(false));
                        if (paramFreeConnections.equalsIgnoreCase(String.valueOf(true))) {
                            instDBCM.restart();
                        }
                    }
    
                    SimpleHash shRoot = params.getFMRoot();
                    SimpleSequence ssFields = new SimpleSequence();
                    Hashtable<String, String> htFields = clsStaticData.getInstance().getStatObj();
    
                    // get the indexing fields
                    processField(htFields, ssFields, "IndexDB");
                    processField(htFields, ssFields, "IndexCtr");
                    processField(htFields, ssFields, "Number of Connections");
                    Hashtable<String, String> htDone = new Hashtable<String, String>();
                    htDone.put("IndexDB", "done");
                    htDone.put("IndexCtr", "done");
                    htDone.put("Number of Connections", "done");
    
                    // get the number of records in CSINDEXSRC
                    String strSql = "Select DBName, TableName, count(*) From " + IncIndexManager.INCINDEXOPTABLE + " Group By DBName, TableName";
                    dbSys = new DBUtil();
                    SimpleSequence ssLines = new SimpleSequence();
                    rs = dbSys.execQueryPrepareStatement(IncIndexManager.INCINDEXOPTABLE, strSql, new ArrayList<DBUtil.Field>());
                    while (rs != null && rs.next()) {
                        String strDBName = rs.getString(1);
                        String strTableName = rs.getString(2);
                        String strCount = rs.getString(3);
                        SimpleHash shLine = new SimpleHash();
                        shLine.put("DBName", strDBName);
                        shLine.put("TableName", strTableName);
                        shLine.put("Count", strCount);
                        ssLines.add(shLine);
                    }
//                    DBUtil.closeRS(rs);
//                    DBUtil.close(dbSys);
    
                    // get the free connections for the different pools
                    SimpleSequence ssCnx = new SimpleSequence();
                    Hashtable<String, String> htFree = instDBCM.getFreeCnxNbrs();
                    Hashtable<String, String> htUsed = instDBCM.getUsedCnxNbrs();
                    Enumeration<String> enFree = htFree.keys();
                    while (enFree.hasMoreElements()) {
                        String strDBName = enFree.nextElement();
                        String strValue = htFree.get(strDBName);
                        String strUsed = htUsed.get(strDBName);
                        SimpleHash shCnx = new SimpleHash();
                        shCnx.put("DBName", strDBName);
                        shCnx.put("Free", strValue);
                        shCnx.put("Used", strUsed);
                        ssCnx.add(shCnx);
                    }
    
                    // Get the servlet counters
                    // Renvoi le nombre d'appel en cours (running process)
                    org.jdom.Element elt = clsStaticData.getServletsUseCountJDOM();
                    List<org.jdom.Element> listCounters = elt.getChildren( "Process" );
                    for (int i=0; i < listCounters.size(); i++) {
                        // For each counter
                        org.jdom.Element eltCounter = listCounters.get(i);
                        
                        SimpleHash sh = new SimpleHash();
                        sh.put( "name", eltCounter.getChildTextTrim( "Name" ) );
                        sh.put( TAG_VALUE, eltCounter.getChildTextTrim( "Value" ) );
                        ssFields.add( sh );
                    }
    
                    // get the application (global) variables
                    SimpleSequence ssGlobal = new SimpleSequence();
                    Hashtable<String, String> htGlobal = clsStaticData.getGlobal();
                    Enumeration<String> enGlobal = htGlobal.keys();
                    while (enGlobal.hasMoreElements()) {
                        String strFName = enGlobal.nextElement();
                        if (!htDone.containsKey(strFName)) {
                            String strValue = htGlobal.get(strFName);
                            if (!strValue.equals("")) {
                                SimpleHash shField = new SimpleHash();
                                shField.put("var", strFName);
                                shField.put(TAG_VALUE, strValue);
                                ssGlobal.add(shField);
                            }
                        }
                    }
    
                    // get the versions from ES and dataBaseSystem
                    SimpleSequence ssVersions = new SimpleSequence();
                    ESVersion esVersion = new ESVersion();
                    SimpleHash shVersion;
                    // version du systeme d'exploitation
                    shVersion = new SimpleHash();
                    if (!clsStaticData._SecurityParams.useConfidentiality()) {
                        shVersion.put("name", ESVersion.OSNAME);
                        shVersion.put(TAG_VALUE, esVersion.getOsName());
                        ssVersions.add(shVersion);
                        shVersion = new SimpleHash();
                        shVersion.put("name", ESVersion.OSVERSION);
                        shVersion.put(TAG_VALUE, esVersion.getOsVersion());
                        ssVersions.add(shVersion);
                        shVersion = new SimpleHash();
                        shVersion.put("name", ESVersion.OSPATCHLEVEL);
                        shVersion.put(TAG_VALUE, esVersion.getOsPachLevel());
                        ssVersions.add(shVersion);
                        // version du SDK
                        shVersion = new SimpleHash();
                        shVersion.put("name", esVersion.getJavaRunTimeName());
                        shVersion.put(TAG_VALUE, esVersion.getJavaVersion());
                        ssVersions.add(shVersion);
                        // version de tomcat
                        shVersion = new SimpleHash();
                        shVersion.put("name", ESVersion.WEBSERVERVERSION);
                        shVersion.put(TAG_VALUE, esVersion.getServerInfos());
                        ssVersions.add(shVersion);
                        // version de la base systeme
                        shVersion = new SimpleHash();
                        shVersion.put("name", ESVersion.SYSTEMBASE);
                        shVersion.put(TAG_VALUE, esVersion.getDBSysVersion());
                        ssVersions.add(shVersion);
                    }
                    // version ES
                    shVersion = new SimpleHash();
                    shVersion.put("name", ESVersion.MANIFESTESTAG);
                    shVersion.put(TAG_VALUE, esVersion.getManifestESTag());
                    ssVersions.add(shVersion);
                    // version ES
                    shVersion = new SimpleHash();
                    shVersion.put("name", ESVersion.BINARYESVERSION);
                    shVersion.put(TAG_VALUE, esVersion.getBinaryESVersion());
                    ssVersions.add(shVersion);
                    if (!clsStaticData._SecurityParams.useConfidentiality()) {
                        // can be usefull for load balancing because JSESSIONID show tomcat route, something like : 0A2E33E6D1283F50061A9A982C9B9E8F.tomcat1
                        shVersion = new SimpleHash();
                        shVersion.put("name", "JSESSIONID");
                        shVersion.put(TAG_VALUE, CurrentESSession.get().getId());
                        ssVersions.add(shVersion);
                    }
    
                    // version des projets si ils existent
                    SimpleSequence ssProjects = new SimpleSequence();
                    SimpleHash shProject;
                    // version du systeme d'exploitation
                    Vector<String> vProjects = esVersion.getManifestProjectsName();
                    if (vProjects != null) {
                        for (int i = 0; i < vProjects.size(); i++) {
                            shProject = new SimpleHash();
                            String projectName = vProjects.get(i);
                            shProject.put("name", projectName);
                            shProject.put(TAG_VALUE, esVersion.getManifestProjectTag(projectName));
                            HashMap<String, String> hshProp = esVersion.getPropertiesProjectTag(projectName);
                            if (hshProp.size() > 0) {
                                SimpleSequence ssProperties = new SimpleSequence();
                                SimpleHash shProperty;
                                Iterator<Map.Entry<String, String>> it = hshProp.entrySet().iterator();
                                while (it.hasNext()) {
                                    Map.Entry<String, String> me = it.next();
                                    shProperty = new SimpleHash();
                                    shProperty.put("name", me.getKey());
                                    shProperty.put(TAG_VALUE, me.getValue());
                                    ssProperties.add(shProperty);
                                }
                                shProject.put("Properties", ssProperties);
                            }
                            ssProjects.add(shProject);
                        }
                    }
    
                    // get the memory counters
                    // Get the data
                    // runGC();
                    long memTotal = s_runtime.totalMemory();
                    long memFree = s_runtime.freeMemory();
                    // Store result
                    SimpleSequence ssMem = new SimpleSequence();
                    SimpleHash shField;
                    shField = new SimpleHash();
                    shField.put(TAG_VALUE, String.valueOf(memTotal));
                    ssMem.add(shField);
                    shField = new SimpleHash();
                    shField.put(TAG_VALUE, String.valueOf(memFree));
                    ssMem.add(shField);
                    shField = new SimpleHash();
                    shField.put(TAG_VALUE, String.valueOf(memTotal - memFree));
                    ssMem.add(shField);
    
                    // List ES-MSV threads
                    /*  <Threads>
                     *      <Server>
                     *          ...
                     *      </Server>
                     *      <Connections>
                     *          <Connection>
                     *              ...
                     *          </Connection>
                     *      <Connections/>
                     *  </Threads>
                     */
                    if (!clsStaticData._SecurityParams.useConfidentiality()) {
                        @SuppressWarnings("deprecation") //SuppressWarningsFreeMarker
                        TemplateModel modelMsvthread = new freemarker.ext.jdom.NodeListModel( MSVThreadMonitor.getJDOM());
                        shRoot.put("MSVThreads", modelMsvthread);
                    }
    
                    // List DCOM providers activity
                    /*  <Services>
                     *      <Service>
                     *          <Providers>
                     *              <Provider host="..." private="yes/no" reachable="yes/no" usecount="0">...error message...</Provider>
                     *              ...
                     *          </Providers>
                     *      </Service>
                     *  </Services>
                     */
                    if (!clsStaticData._SecurityParams.useConfidentiality()) {
                        @SuppressWarnings("deprecation") //SuppressWarningsFreeMarker
                        TemplateModel modelDcom = new freemarker.ext.jdom.NodeListModel( DCOMProvider.getActivityJDOM());
                        shRoot.put("DCOMServices", modelDcom);
                    }
    
                    // List ESSessions
                    /*  <ESSessions>
                     *      <Thread>
                     *          <Key></Key>
                     *          <SessionsCount></SessionsCount>
                     *          <ESSession>
                     *              <RunAs></RunAs>
                     *              <RunMode></RunMode>
                     *              <Type></Type>
                     *              <UserCode></UserCode>
                     *              <SessionId></SessionId>
                     *              <CreationDate></CreationDate>
                     *              <WebApp></WebApp>
                     *          </ESSession>
                     *      </Thread>
                     *  </ESSessions>
                     */
                    if (!clsStaticData._SecurityParams.useConfidentiality()) {
                        @SuppressWarnings("deprecation") //SuppressWarningsFreeMarker
                        TemplateModel modelEssession = new freemarker.ext.jdom.NodeListModel( CurrentESSession.getSessionsJDOM( ESSession.RUNMODE_UNDEFINED ));
                        shRoot.put("ESSessions", modelEssession);
                    }
    
                    // put the main objects
                    shRoot.put("LicenseOwner", LicenseService.getInstance().getLicenseOwner() );
                    shRoot.put("IndexSrc", ssLines);
                    shRoot.put("Connections", ssCnx);
                    shRoot.put("Fields", ssFields);
                    shRoot.put("AppVars", ssGlobal);
                    shRoot.put("MemStats", ssMem);
                    shRoot.put("Versions", ssVersions);
                    shRoot.put("Projects", ssProjects);
                    shRoot.put("RunningCons", ssRunningCon);
    
                    // if FreeMarker, process the template.
                    if (params.getFormType().equalsIgnoreCase("FM")) {
                        fmProcess(params);
                    }
                }
            }
            catch (Exception e) {
                // Look at "Free Connexions" command
                String paramFreeConnections = request.getParameter("RestartConnections");
                if (paramFreeConnections != null && paramFreeConnections.equalsIgnoreCase(String.valueOf(true))) {
                    DBConnectionManager instDBCM;
                    instDBCM = DBConnectionManager.getInstance();
                    instDBCM.restart();
                }
    
                showMessage(params, e);
            }
            finally {
                DBUtil.closeRS(rs);
                DBUtil.close(dbSys);
                clsParams.close(params);
            }
        }
    }

    /**
     * Process one field information in preparing corresponding FreeMarker objects.
     * 
     * @param htFields
     *            The Hashtable object containg the all the fields
     * @param ssFields
     *            The SimpleSequence object to use
     * @param strFName
     *            The field name
     */
    private void processField(
                              Hashtable<String, String> htFields,
                              SimpleSequence ssFields,
                              String strFName) {
        if (htFields.get(strFName) != null) {
            String strValue = htFields.get(strFName).toString();
            if (!strValue.equals("")) {
                SimpleHash shField = new SimpleHash();
                shField.put("name", strFName);
                shField.put(TAG_VALUE, strValue);
                ssFields.add(shField);
            }
        }
    }

    /*
      // This is a way of requesting garbage collection to be run:
      //  [how aggressive it is depends on the JVM to a large degree, but
      //  it is almost always better than a single Runtime.gc() call]
      private static void runGC() throws Exception {

          // For whatever reason it helps to call Runtime.gc()
          //  using several method calls:
          for (int r = 0; r < 4; ++r)
              _runGC();
      }

      private static void _runGC() throws Exception {

          long usedMem1 = usedMemory(), usedMem2 = Long.MAX_VALUE;

          for (int i=0; (usedMem1 < usedMem2) && (i < 1000); ++i) {

              s_runtime.runFinalization();
              s_runtime.gc();
              Thread.yield();

              usedMem2 = usedMem1;
              usedMem1 = usedMemory();
          }
      }

      private static long usedMemory() {

          return s_runtime.totalMemory() - s_runtime.freeMemory();
      }
    */
}