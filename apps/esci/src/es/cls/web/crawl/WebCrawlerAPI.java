package es.cls.web.crawl;

import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.io.StringReader;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import org.apache.lucene.document.Document;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.apache.lucene.document.Field;

import de.l3s.boilerpipe.extractors.ArticleExtractor;
import es.cls.core.clsStaticData;
import es.cls.core.container.TableContainer;
import es.cls.core.db.DBUtil;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.tools.LittleValue;
import es.cls.core.tools.MiscTool;
import es.cls.core.tools.SqlTool;
import es.cls.core.tools.clsESDateTool;
import es.cls.sis.FTFactory;
import es.cls.sis.FTIndex;
import es.cls.sis.FTPhysIndex;
import es.cls.sis.SisService;
import es.cls.sis.index.ExtIndexWriter;
import es.cls.web.crawl.impl.NutchWebCrawler;
import es.cls.web.crawl.impl.NutchWebCrawlerAdress;
import es.cls.web.crawl.impl.NutchWebCrawlerHelper;
import es.nlp.NlpService;
import es.nlp.entityExtraction.Entity;
import es.nlp.entityExtraction.EntityExtractionFactory;
import es.nlp.langDetect.LangDetectorFactory;

public class WebCrawlerAPI {

    public static final String FT_INDEX_INDEXALL         = "all";

    public static final String FT_INDEX_UPDATE           = "update";

    public static final String FT_INDEX_RESET            = "reset";

    public static String       URL_ALL                   = "";

    public static String       URL_FETCHED_ON_LAST_CRAWL = "modified";

    public static String       URL_DELETED_ON_LAST_CRAWL = "removed";

    public static String       URL_ADDED_ON_LAST_CRAWL   = "added";

    private boolean            extractNamedEntities      = clsStaticData.getParamString("esci.web.extractNamedEntities", "yes").equals("yes");

    private static NlpService  nlpService;

    String                     DBDataName;

    public WebCrawlerAPI(String dbname) {
        DBDataName = dbname;
    }

    /**
     * set default Database using priorities :
     * - DBName parameter or ( if missing )
     * - esci_database global parameter
     * - then default to dPortal.
     */
    protected void init() {
        if (DBDataName == null) {
            DBDataName = clsStaticData.getParamString("esci_database", clsStaticData.dPortalDBName);
        }
        if (nlpService == null) {
            nlpService = (NlpService) clsStaticData._serviceManager.getService(serviceList.STR_NLP);
        }
    }

    /**
     * utility to check existence of configuration table for crawlers.
     * ( see inint() for DBName).
     * return true/false
     */
    public boolean isDeploied() throws Exception {
        boolean ret = false;
        DBUtil db = null;
        try {
            db = new DBUtil(DBDataName);
            if (db.doesTableExistWithCache("CSWEBCRAWL")) {
                ret = true;
            }
        }
        catch (Exception e) {
        }
        finally {
            DBUtil.close(db);
        }
        return ret;
    }

    public boolean clearDatas(WebCrawler wc) throws Exception {
        boolean ret = wc.clearDatas();

        if (ret) {
            ret = _clearDatas(wc);
        }

        return ret;
    }

    /**
     * helper to create one configuration
     * return key of configuration
     * 
     * @throws Exception
     */
    public int createSample() throws Exception {
        int key = 0;
        String ftindexname = "IntranetAndWeb";
        createFTPAR(ftindexname);
        Hashtable<String, Object> mod = new Hashtable<String, Object>();
        mod.put("CSWEBCRAWL.W_NAME", "apache");
        mod.put("CSWEBCRAWL.W_URLSTART", "http://www.apache.org");
        mod.put("CSWEBCRAWL.W_DESTINATION", "/tmp/apache/");
        mod.put("CSWEBCRAWL.W_INDEX_NAME", ftindexname);

        List<String> uf = NutchWebCrawlerHelper.getRegExpUrlFilter();
        // uf.add("+^http://([a-z0-9]*\\.)*ever-team.com/");
        String filter = MiscTool.tabStringToString(uf.toArray(new String[uf.size()]), "\n");
        filter = filter.replaceAll("MY_SITE", "apache.org");
        mod.put("CSWEBCRAWL.W_URLFILTER", filter);

        LinkedHashMap<String, String> opts = new LinkedHashMap<String, String>();
        opts.put(NutchWebCrawler.TOPN_PARAM, "10");
        opts.put(NutchWebCrawler.DEPTH_PARAM, "5");
        opts.put(NutchWebCrawler.THREADS_PARAM, "5");
        String options = MiscTool.mapToString(opts, "\n");
        mod.put("CSWEBCRAWL.W_OPTIONS", options);

        DBUtil db = null;
        try {
            db = new DBUtil(DBDataName);
            key = db.updateRecord(null, mod, "CSWEBCRAWL");
        }
        finally {
            DBUtil.close(db);
        }
        return key;
    }

    private int createFTPAR(String name) throws Exception {
        int key = 0;
        DBUtil db = null;
        try {

            String ret = SqlTool.selectOneString(clsStaticData.dPortalDBName,
                                                 "select FP_INDEX_NAME from CSFTPAR where FP_INDEX_NAME like '" + name + "'");
            if ((ret == null) || !ret.equals(name)) {
                SisService s = (SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS);
                File r = new File(s.getFTIndexDefaultDir());
                File f = new File(r.getParent() + "/" + name);
                f.mkdirs();

                Hashtable<String, Object> mod = new Hashtable<String, Object>();
                mod.put("CSFTPAR.FP_INDEX_NAME", name);

                mod.put("CSFTPAR.FP_INDEX_PATH", f.getCanonicalPath());
                mod.put("CSFTPAR.FP_ANALYZER", "es.cls.sis.analysis.ESmlAnalyzer");
                mod.put("CSFTPAR.FP_CREDATE", clsESDateTool.getNowISOFormat(false));
                mod.put("CSFTPAR.FP_USER", clsStaticData.getAdminUserCode());
                mod.put("CSFTPAR.FP_DATAFLOW", "Type=lem\nLang=FR\nNonSepChars=_-\nCase=lower");

                db = new DBUtil(clsStaticData.dPortalDBName);
                key = db.updateRecord(null, mod, "CSFTPAR");
            }
        }
        catch (Exception e) {
        }
        finally {
            DBUtil.close(db);
        }
        return key;
    }

    /**
     * create configuration table for webcrawler
     */
    public String deploy() throws Exception {
        String ret = declareTableWithSQLTable();
        return ret;
    }

    /**
     * return configured crawler
     * 
     * @return return configured crawler
     * @throws Exception
     */
    public WebCrawler getCrawlerFromDB(String name, int key) throws Exception {
        LinkedHashMap<String, String> ht = getCrawlConfFromDB(name, key);
        return _initCrawler(ht);
    }

    /**
     * return configured crawler
     * 
     * @return return configured crawler
     * @throws Exception
     */
    private NutchWebCrawler _initCrawler(LinkedHashMap<String, String> ht) throws Exception {
        NutchWebCrawler wc = new NutchWebCrawler(ht.get("W_NAME"));
        wc.setId(ht.get("W_KEY"));
        wc.setRegExpUrlFilter(Arrays.asList(ht.get("W_URLFILTER").split("[\r\n]")));
        wc.setStartUrls(Arrays.asList(ht.get("W_URLSTART").split("[\r\n]")));
        wc.setDestination(new File(ht.get("W_DESTINATION")));
        String[] opts = ht.get("W_OPTIONS").split("[\r\n]");
        for (String op : opts) {
            String[] splt = op.split("[:=]");
            String val = "";
            if (splt.length > 0) {
                String name = splt[0];
                if (splt.length > 1) {
                    val = op.substring(name.length() + 1);
                }
                wc.setOption(name, val);

            }
        }
        return wc;
    }

    /**
     * return all information for one configuration
     * 
     * @return alls datafields d�clared in config table
     * @throws Exception
     */
    private LinkedHashMap<String, String> getCrawlConfFromDB(String name, int key) throws Exception {
        LinkedHashMap<String, String> ht = new LinkedHashMap<String, String>();
        if ((name == null) || (name.length() == 0)) {
            SqlTool.selectOneRecordToMap(DBDataName, "select * from CSWEBCRAWL where W_KEY = " + key, ht);
        }
        else {
            SqlTool.selectOneRecordToMap(DBDataName, "select * from CSWEBCRAWL where W_NAME like '" + name + "'", ht);
        }
        return ht;
    }

    /**
     * list of crawled urls in XML format.
     * can return diff�rence between last crawl operation and the previous one.
     * 
     * @param mode
     *            : 'added' lists newest found url<br/>
     *            'removed' lists urls missing in last crawl<br/>
     *            'modified' list urls with content modifed.
     * @throws Exception
     */
    public Map<String, CrawledURL> getCrawledUrls(WebCrawler wc, String mode) throws Exception {
        Map<String, CrawledURL> urls = new LinkedHashMap<String, CrawledURL>();

        Map<String, CrawledURL> pages = readCrawled(wc);
        if (pages == null) {
            // serialized File not found, try from WebCrawler
            pages = wc.getCrawledUrls();
            if (pages != null) {
                // ok, then serialize it now !
                pages = storeCrawled(wc, pages);
            }
        }
        if (pages != null) {
            // here we have last crawled pages.
            if (mode.equals(URL_ALL)) {
                urls = pages;
            }
            else {
                // read urls indexes
                Map<String, CrawledURL> indexed = readIndexed(wc);
                if (mode.equals(URL_ADDED_ON_LAST_CRAWL)) {
                    if (indexed != null) {
                        for (CrawledURL p : indexed.values()) {
                            pages.remove(p.getUrl());
                        }
                    }
                    urls = pages;
                }
                else if (mode.equals(URL_DELETED_ON_LAST_CRAWL)) {
                    if (indexed != null) {
                        for (CrawledURL p : pages.values()) {
                            indexed.remove(p.getUrl());
                        }
                        urls = indexed;
                    }
                }
                else if (mode.equals(URL_FETCHED_ON_LAST_CRAWL)) {
                    if (indexed != null) {
                        for (CrawledURL p : pages.values()) {
                            CrawledURL i = indexed.get(p.getUrl());
                            if (i != null) {
                                if (p.getDateCrawled() > i.getDateCrawled()) {
                                    urls.put(p.getUrl(), p);
                                }
                            }
                        }
                    }
                }
            }

        }

        return urls;
    }

    public StringBuffer getUrlContent(WebCrawler l, String url) throws Exception {
        StringBuffer sb = new StringBuffer();
        Map<String, CrawledURL> pages = l.getCrawledUrls();
        CrawledURL page = pages.get(url);
        if (page != null) {
            page.getContent(sb);
        }
        return sb;
    }

    public void startCrawl(WebCrawler wc) throws Exception {
        DBUtil db = null;

        try {

            Hashtable<String, Object> mod = new Hashtable<String, Object>();
            mod.put("#ukvalue#", wc.getId());
            mod.put("CSWEBCRAWL.W_LAST_STARTED", new Date());
            mod.put("W_STATUS", " ");
            db = new DBUtil(DBDataName);
            db.updateRecord(null, mod, "CSWEBCRAWL");

            File dest = wc.getDestination();
            if (!dest.exists()) {
                dest.mkdirs();
            }
            // crawl
            wc.startCrawl();

            mod.clear();
            mod.put("#ukvalue#", wc.getId());
            mod.put("CSWEBCRAWL.W_LAST_ENDED", new Date());
            db.updateRecord(null, mod, "CSWEBCRAWL");

            storeCrawled(wc, wc.getCrawledUrls());

        }
        catch (Exception e) {
            Hashtable<String, String> mod = new Hashtable<String, String>();
            mod.put("W_STATUS", e.getMessage());
            SqlTool.updateRecords(DBDataName, "CSWEBCRAWL", mod, " W_KEY = '" + wc.getId() + "'");
            throw e;
        }
        finally {
            DBUtil.close(db);
        }

    }

    public boolean indexResult(WebCrawler wc, String mode) throws Exception {
        init();
        DBUtil db = null;
        ResultSet rs = null;
        FTIndex index = null;

        try {
            if ((mode == null) || (mode.length() == 0)) {
                mode = FT_INDEX_RESET;
            }
            String strSQL = "select W_LAST_INDEXED, W_LAST_ENDED, W_INDEX_NAME from CSWEBCRAWL where W_KEY = ?";
            List<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
            vFieldsWhere.add(new DBUtil.Field("W_KEY",  wc.getId(), java.sql.Types.NUMERIC));
            db = new DBUtil(DBDataName);
            rs = db.execQueryPrepareStatement("CSWEBCRAWL", strSQL, vFieldsWhere);
            String indexName = null;
            if ((rs != null) && rs.next()) {
                indexName = rs.getString(3);
            }
            if ((indexName != null) && (indexName.length() > 0)) {
                FTFactory factory = ((SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS)).getFTFactory();
                index = factory.getIndex(indexName);
            }
            else {
                throw new Exception("no index defined");
            }

            if (index != null) {
                ExtIndexWriter writer = initIndex(index, mode.equals(FT_INDEX_RESET));
                Map<String, CrawledURL> toindex = null;

                if (mode.equals(FT_INDEX_UPDATE)) {
                    ArrayList<String> keys = new ArrayList<String>();
                    Map<String, CrawledURL> l = getCrawledUrls(wc, WebCrawlerAPI.URL_DELETED_ON_LAST_CRAWL);
                    for (CrawledURL url : l.values()) {
                        keys.add("\"" + url.getUrl() + "\"");
                    }
                    toindex = getCrawledUrls(wc, WebCrawlerAPI.URL_FETCHED_ON_LAST_CRAWL);
                    for (CrawledURL url : toindex.values()) {
                        keys.add("\"" + url.getUrl() + "\"");
                        // keys.add(url.getUrl());
                    }
                    writer.deleteDocuments(FTPhysIndex.CS_UID, keys);

                    toindex.putAll(getCrawledUrls(wc, WebCrawlerAPI.URL_ADDED_ON_LAST_CRAWL));
                }
                else if (mode.equals(FT_INDEX_INDEXALL)) {
                    // then mode is 'all' ==>
                    writer.deleteDocuments("crawler", wc.getName());
                    toindex = wc.getCrawledUrls();
                }

                if (toindex != null) {
                    for (CrawledURL url : toindex.values()) {
                        StringBuffer sb = new StringBuffer();
                        url.getContent(sb);
                        if (sb.length() > 0) {
                            Document doc = new Document();
                            doc.add(new TextField(FTPhysIndex.CS_UID, url.getId(), Field.Store.YES));
                            doc.add(new TextField(FTPhysIndex.CS_TYPE, FTPhysIndex.DocType.url.toString(), Field.Store.YES));
                            StringReader sreader = new StringReader(sb.toString());
                            String text = ArticleExtractor.INSTANCE.getText(sreader);

                            // String html = sb.toString().replace('\n',
                            // ' ').replaceAll("<script.+>.*?<\\/script>", "");
                            doc.add(new StringField("page_html", text, Field.Store.YES));
                            doc.add(new StringField("DBName", DBDataName, Field.Store.YES));
                            doc.add(new StringField("crawler", wc.getName(), Field.Store.YES));
                            doc.add(new StringField("url", url.getUrl(), Field.Store.YES));
                            doc.add(new StringField("title", url.getTitle(), Field.Store.YES));
                            doc.add(new StringField(
                                    "cs_modified",
                                    new SimpleDateFormat(FTPhysIndex.ModDateFormatStr).format(new Date()),
                                    Field.Store.YES));

                            LangDetectorFactory ldf = nlpService.getLangDetectFact();

                            if (writer.getType() == FTIndex.IndexType.Lucene) {

                                doc.add(new TextField("cs_contents", sreader));

                                if (extractNamedEntities && ldf != null) {
                                    String lang = ldf.detect(text);
                                    EntityExtractionFactory tf = nlpService.getExtractFact();
                                    if (tf != null) {
                                        List<Entity> ents = tf.extract(lang, text);
                                        if (!ents.isEmpty()) {
                                            for (Iterator<Entity> iterator = ents.iterator(); iterator.hasNext();) {
                                                Entity entity = iterator.next();
                                                entity.add2IndexDoc(doc);
                                            }
                                        }
                                    }
                                }
                            }
                            else { // Solr
                                if (text.length() < 100) {
                                    doc.add(new StringField("cs_lang", "XX", Field.Store.YES));
                                    doc.add(new TextField("text", text, Field.Store.NO));
                                }
                                else {
                                    if (ldf != null) {
                                        String lang = ldf.detect(text);
                                        doc.add(new StringField("cs_lang", lang, Field.Store.YES));
                                        doc.add(new TextField("text_" + lang, text, Field.Store.NO));
                                        if (extractNamedEntities) {
                                            EntityExtractionFactory tf = nlpService.getExtractFact();
                                            if (tf != null) {
                                                List<Entity> ents = tf.extract(lang, text);
                                                if (!ents.isEmpty()) {
                                                    for (Iterator<Entity> iterator = ents.iterator(); iterator.hasNext();) {
                                                        Entity entity = iterator.next();
                                                        entity.add2IndexDoc(doc);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            writer.addDocument(doc);
                        }
                    }
                }

                writer.close();

                Hashtable<String, Object> mod = new Hashtable<String, Object>();
                mod.put("#ukvalue#", wc.getId());
                mod.put("CSWEBCRAWL.W_LAST_INDEXED", new Date());
                mod.put("W_STATUS", " ");
                db.updateRecord(null, mod, "CSWEBCRAWL");

                storeIndexed(wc, wc.getCrawledUrls());

            }
            else {
                throw new Exception("index not found : " + indexName);
            }
        }
        catch (Exception e) {
            Hashtable<String, String> mod = new Hashtable<String, String>();
            mod.put("W_STATUS", e.getMessage());
            SqlTool.updateRecords(DBDataName, "CSWEBCRAWL", mod, " W_KEY = '" + wc.getId() + "'");
            throw e;
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(db);
        }

        return true;
    }

    private ExtIndexWriter initIndex(FTIndex index, boolean reset) throws Exception {
        return index.createWriter(reset);
    }

    private String declareTableWithSQLTable() {
        StringBuffer sbret = new StringBuffer();
        String filename = clsStaticData.getContextPath() + "/apps/esci/conf/tables.xml";
        String filenameDTD = clsStaticData.getContextPath() + "/apps/esci/conf/tables.dtd";

        String fileContent;
        try {
            fileContent = es.cls.core.tools.MiscTool.getFileContent(filename);
            fileContent = fileContent.replaceAll("esci_database", DBDataName);

            File fileUpToDate = File.createTempFile("tables", ".xml");
            es.cls.core.tools.MiscTool.setFileContent(fileUpToDate.getCanonicalPath(), fileContent, false);

            // dont forget to copy DTD file under same location
            fileContent = es.cls.core.tools.MiscTool.getFileContent(filenameDTD);
            es.cls.core.tools.MiscTool.setFileContent(fileUpToDate.getParent() + "/tables.dtd", fileContent, false);

            TableContainer t = new TableContainer(fileUpToDate);
            t.deploy(true);
            fileUpToDate.delete();
        }
        catch (Exception e) {
            clsStaticData.tra.debug(e);
            sbret.append(e.getMessage());
            sbret.append("\r\n");
        }

        return sbret.toString();
    }

    /**
     * clean serialized results
     * 
     * @param wc
     *            webcrawler
     * @return true on succes
     * @throws Exception
     */
    private boolean _clearDatas(WebCrawler wc) throws Exception {
        boolean ret = true;

        indexResult(wc, FT_INDEX_RESET);

        File fser = new File(wc.getDestination().getCanonicalPath() + "/crawledUrls.ser");
        if (fser.exists()) {
            ret = fser.delete();
        }
        fser = new File(wc.getDestination().getCanonicalPath() + "/indexedUrls.ser");
        if (fser.exists()) {
            ret = fser.delete();
        }

        Hashtable<String, LittleValue> mod = new Hashtable<String, LittleValue>();
        mod.put("CSWEBCRAWL.W_LAST_STARTED", LittleValue.NULL());
        mod.put("CSWEBCRAWL.W_LAST_ENDED",   LittleValue.NULL());
        mod.put("CSWEBCRAWL.W_LAST_INDEXED", LittleValue.NULL());
        mod.put("W_STATUS", LittleValue.String(""));
        SqlTool.updateRecords(DBDataName, "CSWEBCRAWL", mod, " W_KEY = '" + wc.getId() + "'");

        return ret;
    }

    private Map<String, CrawledURL> storeCrawled(WebCrawler wc, Map<String, CrawledURL> l) {
        try {
            File fser = new File(wc.getDestination().getCanonicalPath() + "/crawledUrls.ser");
            java.io.FileOutputStream fos = new java.io.FileOutputStream(fser);
            java.io.ObjectOutputStream out = new java.io.ObjectOutputStream(fos);
            out.writeObject(l);
            out.close();
        }
        catch (Exception ex) {
            clsStaticData.tra.error(ex.getMessage(),ex);

        }
        return l;
    }

    private Map<String, CrawledURL> storeIndexed(WebCrawler wc, Map<String, CrawledURL> l) {
        try {
            File fser = new File(wc.getDestination().getCanonicalPath() + "/indexedUrls.ser");
            java.io.FileOutputStream fos = new java.io.FileOutputStream(fser);
            java.io.ObjectOutputStream out = new java.io.ObjectOutputStream(fos);
            out.writeObject(l);
            out.close();
        }
        catch (Exception ex) {
            clsStaticData.tra.error(ex.getMessage(),ex);

        }
        return l;
    }

    private Map<String, CrawledURL> readCrawled(WebCrawler wc) {
        Map<String, CrawledURL> ret = null;
        try {
            File fser = new File(wc.getDestination().getCanonicalPath() + "/crawledUrls.ser");
            if (fser.exists()) {
                FileInputStream fin = new FileInputStream(fser);
                ObjectInputStream in = new ObjectInputStream(fin);
                ret = (Map<String, CrawledURL>) in.readObject();
                for (CrawledURL a : ret.values()) {
                    ((NutchWebCrawlerAdress) a).setCrawler((NutchWebCrawler) wc);
                }
                in.close();
            }
        }
        catch (Exception ex) {
            ex.printStackTrace();
        }
        return ret;
    }

    private Map<String, CrawledURL> readIndexed(WebCrawler wc) {
        Map<String, CrawledURL> ret = null;
        try {
            File fser = new File(wc.getDestination().getCanonicalPath() + "/indexedUrls.ser");
            if (fser.exists()) {
                FileInputStream fin = new FileInputStream(fser);
                ObjectInputStream in = new ObjectInputStream(fin);
                ret = (Map<String, CrawledURL>) in.readObject();
                for (CrawledURL a : ret.values()) {
                    ((NutchWebCrawlerAdress) a).setCrawler((NutchWebCrawler) wc);
                }
                in.close();
            }
        }
        catch (Exception ex) {
            ex.printStackTrace();
        }
        return ret;
    }
}
