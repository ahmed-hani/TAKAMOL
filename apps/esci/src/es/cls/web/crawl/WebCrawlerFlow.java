package es.cls.web.crawl;

import java.io.File;
import java.util.Map;

import org.jdom.Document;
import org.jdom.Element;

import es.cls.core.ESClass;
import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.container.TableContainer;

public class WebCrawlerFlow extends ESClass {

    String DBDataName;
    WebCrawlerAPI wca;
    
    public WebCrawlerFlow() {
        init();
    }

    public WebCrawlerFlow(HashtableParams htParams ) {
        super(htParams);
        init();
    }

    /**
     * set default Database using priorities :
     * - DBName parameter or ( if missing )
     * - esci_database global parameter
     * - then default to dPortal.
     */
    protected void init() {
        DBDataName = clsStaticData.getParamString("esci_database", clsStaticData.dPortalDBName);
        String dbName = getParamString("DBName");
        if (dbName.length() > 0) {
            DBDataName = dbName;
        }
        wca = new WebCrawlerAPI(DBDataName);
    }

    
    /**
     * utility to check existence of configuration table for crawlers.
     * ( see inint() for DBName).
     */
    public void isDeploied() throws Exception {
        setParamValue("StringResp", "no");
        try {
            if (wca.isDeploied()) {
                setParamValue("StringResp", "yes");
            }
        }
        catch (Exception e) {
        }
    }

    /**
     * helper to create one configuration
     * @throws Exception
     */
    public void createSample() throws Exception {
        setParamValue("StringResp", "no");
        try {
            int key = wca.createSample();
            setParamValue("StringResp", "done, key = " + key);
        }
        catch (Exception e) {
            setParamValue("StringResp", e.getMessage());
        }
    }

    /**
     * create configuration table  for webcrawler
     */
    public void deploy() throws Exception {
        String ret = declareTableWithSQLTable();
        setParamValue("StringResp", ret);
    }



    /**
     * list of crawled urls in XML format.
     * can return différence between last crawl operation and the previous one.
     * uses param Name or Key to gey configuration from db
     * uses param Mode : 'added' lists newest found url<br/>'removed' lists urls missing in last crawl<br/>'modified' list urls with content modifed.
     * @throws Exception
     */
    public void getCrawledUrls() throws Exception {
        String name = getParamString("Name");
        int key = getParamInt("Key", 0);
        String Mode = getParamString("Mode", WebCrawlerAPI.URL_ALL);
        
        WebCrawler l = wca.getCrawlerFromDB(name, key);
        
        if (l == null) {
            setParamValue("StringResp", "configuration '" + name + "' ("+key+") not found");
        }
        else {
            Document doc = new Document(new Element("list"));
            Map<String, CrawledURL> pages = wca.getCrawledUrls(l, Mode);
            for(CrawledURL page : pages.values()) {
                doc.getRootElement().addContent(new Element("url").setText(page.getUrl()));
            }
            setParamValue("XmlDocument", doc);
        }

    }



    public void getUrlContent() throws Exception {
        String name = getParamString("Name");
        String url = getParamString("URL");
        int key = getParamInt("Key", 0);
        
        WebCrawler l = wca.getCrawlerFromDB(name, key);
        
        if (l == null) {
            setParamValue("StringResp", "configuration '" + name + "' ("+key+") not found");
        }
        else {
            StringBuffer sb = wca.getUrlContent(l, url);
            setParamValue("StringResp", sb.toString());
        }
    }




    public void indexResult() throws Exception {
        String name = getParamString("Name");
        String mode = getParamString("Mode", WebCrawlerAPI.FT_INDEX_UPDATE);
        int key = getParamInt("Key", 0);
        
        WebCrawler l = wca.getCrawlerFromDB(name, key);
        
        if (l == null) {
            setParamValue("StringResp", "configuration '" + name + "' ("+key+") not found");
        }
        else {
            wca.indexResult(l, mode);
        }
    }

    
    public void clearDatas() throws Exception {
        String name = getParamString("Name");
        int key = getParamInt("Key", 0);
        
        WebCrawler l = wca.getCrawlerFromDB(name, key);
        
        if (l == null) {
            setParamValue("StringResp", "configuration '" + name + "' ("+key+") not found");
        }
        else {
            wca.clearDatas(l);
        }
    }

    

    public void startCrawl() throws Exception {
        String name = getParamString("Name");
        int key = getParamInt("Key", 0);
        
        WebCrawler wc = null;
        wc = wca.getCrawlerFromDB(name, key);
        
        if (wc == null) {
            setParamValue("StringResp", "configuration '" + name + "' ("+key+") not found");
        }
        else {
            
            wca.startCrawl(wc);
        }
        
    }


    private String declareTableWithSQLTable( ) {
        StringBuffer sbret = new StringBuffer();
        String filename = clsStaticData.getContextPath()+"/apps/esci/conf/tables.xml";
        String filenameDTD = clsStaticData.getContextPath()+"/apps/esci/conf/tables.dtd";


        String fileContent;
        try {
            fileContent = es.cls.core.tools.MiscTool.getFileContent(filename);
            fileContent = fileContent.replaceAll( "esci_database", DBDataName);

            File fileUpToDate = File.createTempFile("tables", ".xml");
            es.cls.core.tools.MiscTool.setFileContent(fileUpToDate.getCanonicalPath(), fileContent, false);

            //dont forget to copy DTD file under same location
            fileContent = es.cls.core.tools.MiscTool.getFileContent(filenameDTD);
            es.cls.core.tools.MiscTool.setFileContent(fileUpToDate.getParent()+"/tables.dtd", fileContent, false);
            
            TableContainer t = new TableContainer(fileUpToDate);
            t.deploy(true);
            fileUpToDate.delete();
        } catch (Exception e) {
            clsStaticData.tra.debug(  e);
            sbret.append(e.getMessage());
            sbret.append("\r\n");
        }

        return sbret.toString();
    }
}
