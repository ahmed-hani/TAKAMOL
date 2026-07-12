package es.esci;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.deploy.ExportManager.ExportSolParams;
import es.cls.core.service.Service;
import es.cls.core.service.ServiceImpl;
import es.cls.core.service.ServiceManager;
import es.face.core.ESATableDesc;

public class ESCIService extends ServiceImpl implements Service {

    public static final String DIRECT_PARAM = "direct";
    private int sidSliceSize;
    public int getSidSliceSize() {
        return sidSliceSize;
    }

    public int getSidSliceDelay() {
        return sidSliceDelay;
    }

    private int sidSliceDelay;
    
    public static ESCIService getInstance() {
        return (ESCIService) clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_ESCI);
    }

    public ESCIService() {
        super(ServiceManager.serviceList.STR_ESCI);
    }

    @Override
    public void deploySpecifiq(String strDir) {
    	//TODO EFR : adapt the following to SolrCloud

        /*
        AdminRest ar = new AdminRest();
        
        try {
            // get json config
            Path config = Paths.get(strDir).resolve("service").resolve("config.json");
            byte[] bytes = Files.readAllBytes(config);
            String conf = new String(bytes, "UTF-8");
            JSONObject jso = new JSONObject(" " + conf);
            
            ESDeployConfig esdc = new ESDeployConfig(jso);
            
            // read core name from config
            String coreName = esdc.getCoreName();
            // create new index
            String json = ar.createNewIndex(coreName);
            
            // add demo data sources
            DataSource ds = new DataSource();
            ds.setDBSources(coreName, esdc.getDbsources());
            
            // get import fields from data sources
            FieldsImport fieldsImport = new FieldsImport(coreName);
            
            
            try {
                JSONObject jsonobject = new JSONObject(json);
                // get solr core
                ESSolrCore escore = new ESSolrCore(jsonobject);
                // get schema from solr core
                ESSolrIndexSchema schema = escore.getSchema();
                // update schema with import fields
                schema.addFields(fieldsImport.getFields());
                // initialize relative indexes
                escore.setRelIndexes(new ESRelatedIndex[0]);
                // set schema in core
                escore.setSchema(schema);
                
                // get es js object
                Path modelJSON = Paths.get(strDir).resolve("service").resolve(coreName + ".js");
                byte[] bytesJSON = Files.readAllBytes(modelJSON);
                String esJSONObject = new String(bytesJSON, "UTF-8");
                
                // get model js function
                String esFcts = getModelJSFunctions(coreName);
                
                ESSolrContainer container = new ESSolrContainer();
                container.update(coreName, escore, esJSONObject, esFcts);
                
            }
            catch (Exception e) {
                e.printStackTrace();
            }
            
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        */
    }
    
    /*
    private String getModelJSFunctions(String coreName) {
        String esFcts = "";
        try {
            Path modelJS = Paths.get(Params.cores.getSolrHome()).resolve(coreName + "/conf/" + coreName + ".js");
            byte[] bytesJS = Files.readAllBytes(modelJS);
            String JS = new String(bytesJS, "UTF-8");
            int startFct = JS.indexOf("esfct.");
            int endFct = JS.indexOf("es.params");
            String fct = JS.substring(startFct, endFct);
            
            esFcts = fct;
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        
        return esFcts;
    }
    */

    @Override
    public void exportSpecifiq(String strDir, ExportSolParams expSolParams) {

    }

    private boolean checkMediaField(ESATableDesc tdesc, String sFieldParam) {
        boolean bReturn = true;
        if (!tdesc.fieldExist(getParamValue(sFieldParam))) {
            bReturn = false;
            setError("MandatoryMediaField", sFieldParam);
        }
        return bReturn;

    }

    @Override
    public boolean check() {
        boolean bReturn = false;
        try {
            ESATableDesc tdesc = new ESATableDesc(
                    getParamValue("esci.media.DBName"),
                    getParamValue("esci.media.TableName"),
                    null);
            bReturn = checkMediaField(tdesc, "esci.media.FileNameField") 
                    && checkMediaField(tdesc, "esci.media.KeyField") 
                    && checkMediaField(tdesc, "esci.media.DataField") 
                    && checkMediaField(tdesc, "esci.media.LangField") 
                    && checkMediaField(tdesc, "esci.media.TranscondingIndicatorField") 
                    && checkMediaField(tdesc, "esci.media.XMLField") 
                    && checkMediaField(tdesc, "esci.media.TypeField");
            bReturn = true;
        }
        catch (Exception e) {
            setError("NoMediaTable", "");
            bReturn = false;
        }
        try {
            TableDesc tdesc = new TableDesc(getParamValue("esci_database"), "CSWEBCRAWL");
            tdesc.getTableKey();
            bReturn = true;
        }
        catch (Exception e) {
            setError("NoWebCrawlerTable", "");
            bReturn = false;
        }

        return bReturn;
    }

    @Override
    public boolean checkParams(CheckInfo checkinfo) {
        boolean bReturn = false;
        DBUtil dbEsci = null;
        try {
            dbEsci = new DBUtil(getParamValue("esci_database"));
            bReturn = true;
            String solrconfig = clsStaticData.getServerPath(getParamValue("esci.solr.home"));
            String solrhome = getSolrHome();
            File file1 = new File(solrconfig);
            File file2 = new File(solrhome);
            if (!file1.equals(file2)) {
                clsStaticData.tra.warn("getParamValue(esci.solr.home) : " + solrconfig + " / SolrResourceLoader.locateSolrHome() : " + solrhome);
            }
        }
        catch (Exception e) {
            checkinfo.setGlobalErrorMsg("", e.getMessage());
            bReturn = false;
        }
        finally {
            DBUtil.close(dbEsci);
        }

        return bReturn;
    }

    @Override
    public boolean isDeployed() {
        boolean bReturn = existSolrHome();
        if (!bReturn) {
            clsStaticData.tra.error("The directory related to the parameter [esci.solr.home] doesn't exist");
        }
        return existSolrHome();
    }

    public boolean existSolrHome() {
        boolean bReturn = false;
        File solrdir = new File(getSolrHome());
        if (solrdir.exists() && solrdir.isDirectory()) {
            bReturn = true;
        }
        else {
            bReturn = solrdir.mkdirs();
        }
        return bReturn;
    }

    /**
     * get Solr Home using SolrResourceLoader
     * Finds the solr home based on looking up the value in one of three places:
     * 1. JNDI: via java:comp/env/solr/home
     * 2. The system property solr.solr.home
     * 3. Look in the current working directory for a solr/ directory
     * 
     * @return A normalized solr home
     */
    public String getSolrHome() {
        setSolrHome();
        return System.getProperty("solr.solr.home");
    }

    private void setSolrHome() {
        String ctDir = clsStaticData.getContextPath();
        String home = clsStaticData.getParamString("esci.solr.home", "solr");
        if (!home.startsWith("/") && home.indexOf(":") == -1) {
            home = ctDir + "/" + home;
        }
        System.setProperty("solr.solr.home", home);
    }


    @Override
    public void setTableListProperties() {

    }

    @Override
    public boolean start() {

        sidSliceSize = getParamIntValue("esci.solrIndexing.sliceSize", 1000);
        sidSliceDelay = getParamIntValue("esci.solrIndexing.sliceDelay", 5) * 1000;
        
        return true;
    }

    @Override
    public boolean stop() {
//        Params.cores.shutdown();
        return true;
    }

    /**
    * return folder's list to be scanned by servlet loadForms.
    * each folder's path show be relative to webapp root, and
    * start with a '/'.
    *
    * @return list of folder to be scanned by LoadForms Servlet
    */
   public List<String> getLoadFormRoots() {
      return Arrays.asList("/apps/"+getServiceName()+"/templates","/apps/"+getServiceName()+"/ui/htm");

   }

}
