/*
 * Created on 4 juil. 2011
 * 
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.esci.admin;

import java.io.IOException;
import java.io.StringReader;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Vector;

import org.jdom.Document;
import org.jdom.Element;
import org.jdom.JDOMException;
import org.jdom.input.SAXBuilder;
import org.jdom.xpath.XPath;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import es.cls.core.ClsReturn;
import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.tools.ESException;
import es.cls.core.tools.xml.clsJDOM;
import es.cls.sis.FTDir;
import es.cls.sis.FTFactory;
import es.cls.sis.FTPar;
import es.cls.sis.FsDirPath;
import es.cls.sis.IncIndexManager;
import es.cls.sis.SisIndexDB;
import es.cls.sis.SisService;
import es.cls.sis.index.FSIndexer;
import es.cls.sis.index.FSIndexerFactory;
import es.cls.web.crawl.WebCrawler;
import es.cls.web.crawl.WebCrawlerAPI;
import es.esci.indexer.SPIndexer;

/**
 * <br/>$Revision: 1.19.2.2 $
 * <br/>$Date: 2016/06/10 17:30:24 $
 */

public class DataSource {
    private String                   indexName;

    private HashMap<String, List<?>> resp     = new HashMap<String, List<?>>();

    private static boolean           indexing = false;

    public DataSource() {
    }

    public HashMap<String, List<?>> getAllSources(String coreName) {
        SisService sisServ = (SisService) clsStaticData.getService(serviceList.STR_SIS);
        FTFactory ft = sisServ.getFTFactory();
        FTPar ftPar = ft.getFTPar();
        indexName = ftPar.getIndexNameByPath("core:" + coreName);
        prepIndexerCodes();
        prepFileSystemIndexerCodes();
        prepDBSources();
        prepFileSystemSources();
        prepSharePointSources();
        prepWebSources();
        return resp;
    }

    public void setAllSources(String coreName, String json) throws ParseException {
        SisService sisServ = (SisService) clsStaticData.getService(serviceList.STR_SIS);
        FTFactory ft = sisServ.getFTFactory();
        FTPar ftPar = ft.getFTPar();
        indexName = ftPar.getIndexNameByPath("core:" + coreName);
        JSONParser parser = new JSONParser();
        Map<String, ?> data = (Map<String, ?>) parser.parse(json);
        List<Map<String, String>> dbSources = (List<Map<String, String>>) data.get("dbSources");
        saveDBSources(dbSources);
        List<Map<String, String>> fsSources = (List<Map<String, String>>) data.get("fsSources");
        saveFileSystemSources(fsSources);
        /*
        List<Map<String, String>> spSources = (List<Map<String, String>>) data.get("spSources");
        saveSharePointSources(spSources);
        List<Map<String, String>> webSources = (List<Map<String, String>>) data.get("webSources");
        saveWebSources(webSources);
        */
    }
    
    public void setDBSources(String coreName, List<Map<String, String>> dbSources) {
        SisService sisServ = (SisService) clsStaticData.getService(serviceList.STR_SIS);
        FTFactory ft = sisServ.getFTFactory();
        FTPar ftPar = ft.getFTPar();
        indexName = ftPar.getIndexNameByPath("core:" + coreName);
        saveDBSources(dbSources);
    }

    public void removeCoreSources(String coreName) {
        SisService sisServ = (SisService) clsStaticData.getService(serviceList.STR_SIS);
        FTFactory ft = sisServ.getFTFactory();
        FTPar ftPar = ft.getFTPar();
        indexName = ftPar.getIndexNameByPath("core:" + coreName);
        removeAllSources(indexName);
    }

    public void removeAllSources(String indName) {
        this.indexName = indName;
        DBUtil db = null;
        try {
            db = new DBUtil();
            removeDBSources(db);
            removeFileSystemSources(db);
            SAXBuilder builder = new SAXBuilder();
            String path = clsStaticData.getContextPath() + "/apps/esci/conf/connector/sp.xml";
            Document doc = builder.build(path);
            removeSharePointSources(doc);
            removeWebSources(db);
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.close(db);
        }
    }

    public Vector<ClsReturn> index(String coreName, String source) throws Exception {
        Vector<ClsReturn> ret = new Vector<ClsReturn>();
        SisService sisServ = (SisService) clsStaticData.getService(serviceList.STR_SIS);
        FTFactory ft = sisServ.getFTFactory();
        FTPar ftPar = ft.getFTPar();
        indexName = ftPar.getIndexNameByPath("core:" + coreName);
        if (source.equals("db")) {
            ret = indexDBSources();
        }
        else if (source.equals("fs")) {
            ret = indexFileSystemSources();
        }
        else if (source.equals("sp")) {
            ret = indexSharePointSources();
        }
        else if (source.equals("web")) {
            ret = indexWebSources();
        }
        return ret;
    }

    private void prepIndexerCodes() {
        String tableIndexersParam = clsStaticData.getParamString("Table_Indexers");
        Properties props = new Properties();
        try {
            props.load(new StringReader(tableIndexersParam));
            resp.put("indexerCodes", new ArrayList<Object>(props.keySet()));
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void prepFileSystemIndexerCodes() {
        String tableIndexersParam = clsStaticData.getParamString("Filesystem_Indexers");
        Properties props = new Properties();
        try {
            props.load(new StringReader(tableIndexersParam));
            resp.put("fsIndexerCodes", new ArrayList<Object>(props.keySet()));
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void prepDBSources() {
        List<HashMap<String, String>> all = new ArrayList<HashMap<String, String>>();
        List<HashMap<String, String>> related = new ArrayList<HashMap<String, String>>();
        List<DBUtil.Field> lst = null;
        DBUtil db = null;
        ResultSet rs = null;
        try {
            db = new DBUtil();
            String sql = "Select DBNAME, TABLENAME, DESCRIPTION, FULLTEXTINDEX, SUPINFO From CSTABLES Order By DBNAME, TABLENAME";
            rs = db.execQueryPrepareStatement("CSTABLES", sql, lst);
            while (rs != null && rs.next()) {
                HashMap<String, String> map = new HashMap<String, String>();
                map.put("db", db.getFieldValue(rs, "DBNAME"));
                map.put("tbl", db.getFieldValue(rs, "TABLENAME"));
                map.put("desc", db.getFieldValue(rs, "DESCRIPTION"));
                String supInfo = db.getFieldValue(rs, "SUPINFO");
                if (supInfo.length() > 0 && supInfo.startsWith("<")) {
                    Document doc = new clsJDOM(supInfo).getDocument();
                    Element root = doc.getRootElement();
                    Element indexer = root.getChild("indexer");
                    if (indexer != null) {
                        String indCode = indexer.getChildTextTrim("name");
                        String incDoc = indexer.getChildTextTrim("incdoc");
                        String annots = indexer.getChildTextTrim("indexannots");
                        String entities = indexer.getChildTextTrim("extractEntities");
                        map.put("indCode", indCode);
                        map.put("incDoc", incDoc != null && incDoc.equals("yes") ? "true" : "false");
                        map.put("annots", annots != null && annots.equals("yes") ? "true" : "false");
                        map.put("entities",
                                entities != null && entities.equals("yes") ? "true" : "false");
                    }
                }

                if (db.getFieldValue(rs, "FULLTEXTINDEX").equals(indexName)) {
                    related.add(map);
                }
                all.add(map);
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(db);
        }

        resp.put("relatedDBSources", related);
        resp.put("allDBSources", all);
    }

    private void removeDBSources(DBUtil db) throws SQLException, ESException, Exception {
        String sql = "Update CSTABLES Set FULLTEXTINDEX = null, INTERNALINC = 'no' Where FULLTEXTINDEX = '" + indexName + "'";
        db.executeUpdate(sql);
    }

    private void saveDBSources(List<Map<String, String>> list) {
        DBUtil db = null;
        try {
            db = new DBUtil();
            removeDBSources(db);

            if (list.size() > 0) {
                for (int i = 0; i < list.size(); i++) {
                    Map<String, String> map = list.get(i);
                    String dbName = map.get("db");
                    String tbl = map.get("tbl");
                    String sql = "Update CSTABLES Set FULLTEXTINDEX = '" + indexName + "', INTERNALINC = 'yes'";

                    String indCode = map.get("indCode");
                    String incDoc = map.get("incDoc");
                    String annots = map.get("annots");
                    String entities = map.get("entities");
                    if (indCode != null && incDoc != null && annots != null && entities != null) {
                        String supInfo = "<metadata><indexer><name>" + indCode + "</name>" + "<incdoc>" + (incDoc.equals("true") ? "yes" : "no") + "</incdoc>" + "<indexannots>" + (annots.equals("true") ? "yes" : "no") + "</indexannots>" + "<extractEntities>" + (entities.equals("true") ? "yes" : "no") + "</extractEntities></indexer></metadata>";
                        sql += ", SUPINFO = '" + supInfo + "'";
                    }
                    sql += " Where DBNAME = '" + dbName + "' and TABLENAME = '" + tbl + "'";
                    db.executeUpdate(sql);
                    clsStaticData._serviceManager.removeTable(dbName, tbl);
                    new TableDesc(dbName, tbl).clearDesc();
                }
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.close(db);
        }
    }

    public Vector<ClsReturn> indexDBSources() throws Exception {
        if (indexing) {
            throw new Exception("The system is busy by indexing other resources");
        }
        indexing = true;
        Vector<ClsReturn> ret = new Vector<ClsReturn>();
        prepDBSources();
        SisIndexDB indexDB = new SisIndexDB();
        List<HashMap<String, String>> related = (List<HashMap<String, String>>) resp.get("relatedDBSources");
        for (Map<String, String> map : related) {
            String dbName = map.get("db");
            String tableName = map.get("tbl");
            Vector<ClsReturn> vector = indexDB.startIndexation(dbName, tableName);
            ret.addAll(vector);
        }
        indexing = false;
        return ret;
    }

    private void prepFileSystemSources() {
        List<HashMap<String, String>> list = new ArrayList<HashMap<String, String>>();
        DBUtil db = null;
        ResultSet rs = null;
        try {
            db = new DBUtil();
            String sql = "Select * From CSFTDIR Where FTINDEXNAME = ?";
            List<DBUtil.Field> lFieldsWhere = new ArrayList<DBUtil.Field>();
            lFieldsWhere.add(new DBUtil.Field("FTINDEXNAME", indexName));
            rs = db.execQueryPrepareStatement("CSFTDIR", sql, lFieldsWhere);
            while (rs != null && rs.next()) {
                HashMap<String, String> map = new HashMap<String, String>();
                map.put("path", db.getFieldValue(rs, "FTPATH"));
                map.put("desc", db.getFieldValue(rs, "FTDESC"));
                map.put("ext", db.getFieldValue(rs, "FTEXT"));
                map.put("alias", db.getFieldValue(rs, "FSINDEXERALIAS"));
                map.put("delay", db.getFieldValue(rs, "INCINDEXDELAY"));
                map.put("entities", db.getFieldValue(rs, "EXTRACTNAMEDENTITIES"));
                map.put("params", db.getFieldValue(rs, "PARAMS"));
                list.add(map);
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(db);
        }
        resp.put("fsSources", list);
    }

    private void removeFileSystemSources(DBUtil db) throws SQLException, ESException, Exception {
        String sql = "Delete From CSFTDIR Where FTINDEXNAME = '" + indexName + "'";
        db.executeUpdate(sql);
    }

    private void saveFileSystemSources(List<Map<String, String>> list) {
        DBUtil db = null;
        try {
            db = new DBUtil();
            removeFileSystemSources(db);

            if (list.size() > 0) {
                Hashtable<String, Object> fields = new Hashtable<String, Object>();
                HashtableParams params = new HashtableParams();

                for (Map<String, String> map : list) {
                    fields.clear();
                    fields.put("CSFTDIR.FTPATH", map.get("path"));
                    fields.put("CSFTDIR.FTDESC", map.get("desc"));
                    fields.put("CSFTDIR.FTEXT", map.get("ext"));
                    fields.put("CSFTDIR.FSINDEXERALIAS", map.get("alias"));
                    fields.put("CSFTDIR.INCINDEXDELAY", map.get("delay"));
                    fields.put("CSFTDIR.EXTRACTNAMEDENTITIES", map.get("entities"));
                    fields.put("CSFTDIR.PARAMS", map.get("params"));
                    fields.put("CSFTDIR.FTINDEXNAME", indexName);
                    db.updateRecord(params, fields, "CSFTDIR");
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            DBUtil.close(db);
        }
        try {
            SisService sisServ = (SisService) clsStaticData.getService(serviceList.STR_SIS);
            FTFactory ft = sisServ.getFTFactory();
            FTDir ftDir = ft.getFTDir();
            ftDir.load(true);
        }
        catch (Exception e) {
            e.printStackTrace();
        }

    }

    public Vector<ClsReturn> indexFileSystemSources() throws Exception {
        Vector<ClsReturn> ret = new Vector<ClsReturn>();

        if (indexing) {
            throw new Exception("The system is busy by indexing other resources");
        }

        SisService serv = (SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS);
        IncIndexManager incIndexMgr = serv.getIncIndexManager();
        if (incIndexMgr.isaManagedIndex(indexName)) {
            boolean wasSuspended = incIndexMgr.getSisIncIndexInfo(indexName).isSuspended();
            if (!wasSuspended) 
                incIndexMgr.suspend(indexName);
            indexing = true;

            List<FsDirPath> l = ((SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS)).getFTFactory().getIndex(indexName).getFsDirPath();
            for (FsDirPath fsDirPath : l) {
                String alias = fsDirPath.getFsIndexerAlias();
                FSIndexer indexer = FSIndexerFactory.getFSIndexer(alias);
                ret.addAll(indexer.index(indexName, fsDirPath.getPath()));
            }

            indexing = false;
            if (!wasSuspended)
                incIndexMgr.unSuspend(indexName);
        }
        else {
            throw new Exception(
                    "Can't index! This index is not managed here -- there might be a conflict with another JVM's indexation process");
        }

        return ret;
    }

    private void prepSharePointSources() {
        List<HashMap<String, String>> list = new ArrayList<HashMap<String, String>>();
        SAXBuilder builder = new SAXBuilder();
        try {
            String path = clsStaticData.getContextPath() + "/apps/esci/conf/connector/sp.xml";
            Document doc = builder.build(path);
            List<Element> sites = doc.getRootElement().getChild("sites").getChildren();
            for (Element site : sites) {
                String uri = site.getChildTextTrim("uri");
                List<Element> libraries = site.getChild("libraries").getChildren();
                for (Element library : libraries) {
                    if (library.getChildTextTrim("indexName").equals(indexName)) {
                        HashMap<String, String> map = new HashMap<String, String>();
                        map.put("site", uri);
                        map.put("realm", site.getChildTextTrim("realm"));
                        map.put("library", library.getChildTextTrim("name"));
                        map.put("user", library.getChild("userAuth").getChildTextTrim("userCode"));
                        map.put("pw", library.getChild("userAuth").getChildTextTrim("passWord"));
                        list.add(map);
                    }
                }
            }
        }
        catch (JDOMException e) {
            e.printStackTrace();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        resp.put("spSources", list);
    }

    private void removeSharePointSources(Document doc) throws JDOMException {
        XPath xpath = XPath.newInstance("//library[indexName='" + indexName + "']");
        List<Element> libs = xpath.selectNodes(doc);
        for (Element lib : libs) {
            Element parent = lib.getParentElement();
            parent.removeContent(lib);
            if (parent.getChildren().size() == 0) {
                Element gp = parent.getParentElement().getParentElement();
                gp.removeContent(parent.getParentElement());
            }
        }
    }

    /*
    private void saveSharePointSources(List<Map<String, String>> list) {
        SAXBuilder builder = new SAXBuilder();
        try {
            String path = clsStaticData.getContextPath() + "/apps/esci/conf/connector/sp.xml";
            Document doc = builder.build(path);
            removeSharePointSources(doc);

            for (Map<String, String> map : list) {
                String site = map.get("site");
                XPath xpath = XPath.newInstance("//site[uri='" + site + "']");
                Element siteElt = (Element) xpath.selectSingleNode(doc);
                if (siteElt == null) {
                    siteElt = new Element("site");
                    siteElt.addContent(new Element("uri").setText(site));
                    siteElt.addContent(new Element("realm").setText(map.get("realm")));
                    doc.getRootElement().getChild("sites").addContent(siteElt);
                }
                Element libsElt = siteElt.getChild("libraries");
                if (libsElt == null) {
                    libsElt = new Element("libraries");
                    siteElt.addContent(libsElt);
                }
                Element lib = new Element("library");
                lib.addContent(new Element("name").setText(map.get("library")));
                lib.addContent(new Element("indexName").setText(indexName));
                Element userAuth = new Element("userAuth");
                userAuth.addContent(new Element("userCode").setText(map.get("user")));
                userAuth.addContent(new Element("passWord").setText(map.get("pw")));
                lib.addContent(userAuth);
                Element adminAuth = new Element("adminAuth");
                adminAuth.addContent(new Element("userCode").setText(map.get("user")));
                adminAuth.addContent(new Element("passWord").setText(map.get("pw")));
                lib.addContent(adminAuth);
                libsElt.addContent(lib);
            }

            FileOutputStream fos = new FileOutputStream(path);
            XMLOutputter xo = new XMLOutputter();
            xo.getFormat().setIndent("  ");
            xo.getFormat().setLineSeparator("\n");
            xo.output(doc, fos);
        }
        catch (JDOMException e) {
            e.printStackTrace();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
    */

    public Vector<ClsReturn> indexSharePointSources() throws Exception {
        if (indexing) {
            throw new Exception("The system is busy by indexing other resources");
        }
        indexing = true;
        SPIndexer indexer = new SPIndexer();
        Vector<ClsReturn> ret = indexer.index(indexName);
        indexing = false;
        return ret;
    }

    private void prepWebSources() {
        List<HashMap<String, String>> list = new ArrayList<HashMap<String, String>>();
        DBUtil db = null;
        ResultSet rs = null;
        try {
            db = new DBUtil();
            String sql = "Select W_NAME, W_URLSTART, W_DESTINATION, W_OPTIONS From CSWEBCRAWL Where W_INDEX_NAME = ?";
            List<DBUtil.Field> lFieldsWhere = new ArrayList<DBUtil.Field>();
            lFieldsWhere.add(new DBUtil.Field("W_INDEX_NAME", indexName));
            rs = db.execQueryPrepareStatement("CSWEBCRAWL", sql, lFieldsWhere);
            while (rs != null && rs.next()) {
                HashMap<String, String> map = new HashMap<String, String>();
                map.put("site", db.getFieldValue(rs, "W_URLSTART"));
                map.put("title", db.getFieldValue(rs, "W_NAME"));
                map.put("dest", db.getFieldValue(rs, "W_DESTINATION"));
                Properties props = new Properties();
                props.load(new StringReader(db.getFieldValue(rs, "W_OPTIONS")));
                map.put("topn", props.getProperty("topn", "20"));
                map.put("depth", props.getProperty("depth", "10"));
                map.put("threads", props.getProperty("threads", "5"));
                list.add(map);
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(db);
        }
        resp.put("webSources", list);
    }

    private void removeWebSources(DBUtil db) throws SQLException, ESException, Exception {
        String sql = "Delete From CSWEBCRAWL Where W_INDEX_NAME = '" + indexName + "'";
        db.executeUpdate(sql);
    }

    /*
    private void saveWebSources(List<Map<String, String>> list) {
        String path = clsStaticData.getContextPath() + "/apps/esci/conf/model/crawlingFilter.txt";
        String filter = "";
        try {
            filter = FileUtils.readFileToString(new File(path));
        }
        catch (IOException e) {
            e.printStackTrace();
        }

        DBUtil db = null;
        try {
            db = new DBUtil();
            removeWebSources(db);

            Hashtable<String, Object> fields = new Hashtable<String, Object>();
            HashtableParams params = new HashtableParams();

            for (Map<String, String> map : list) {
                fields.clear();
                String site = map.get("site");
                fields.put("CSWEBCRAWL.W_URLSTART", site);
                fields.put("CSWEBCRAWL.W_NAME", map.get("title"));
                fields.put("CSWEBCRAWL.W_DESTINATION", map.get("dest"));
                fields.put("CSWEBCRAWL.W_INDEX_NAME", indexName);

                String urlFilter = StringUtils.replace(filter, "${site}", site);
                fields.put("CSWEBCRAWL.W_URLFILTER", urlFilter);

                StringBuffer sbf = new StringBuffer(64);
                sbf.append("topn=" + map.get("topn") + "\n");
                sbf.append("depth=" + map.get("depth") + "\n");
                sbf.append("threads=" + map.get("threads"));
                fields.put("CSWEBCRAWL.W_OPTIONS", sbf.toString());

                db.updateRecord(params, fields, "CSWEBCRAWL");
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            DBUtil.close(db);
        }
    }
    */

    public Vector<ClsReturn> crawlAndIndexWebSources(String coreName) throws Exception {
        SisService sisServ = (SisService) clsStaticData.getService(serviceList.STR_SIS);
        FTFactory ft = sisServ.getFTFactory();
        FTPar ftPar = ft.getFTPar();
        indexName = ftPar.getIndexNameByPath("core:" + coreName);
        Vector<ClsReturn> vector = new Vector<ClsReturn>();
        vector.addAll(crawlWebSources(coreName));
        vector.addAll(indexWebSources());
        return vector;
    }

    public Vector<ClsReturn> crawlWebSources(String coreName) throws Exception {
        SisService sisServ = (SisService) clsStaticData.getService(serviceList.STR_SIS);
        FTFactory ft = sisServ.getFTFactory();
        FTPar ftPar = ft.getFTPar();
        indexName = ftPar.getIndexNameByPath("core:" + coreName);
        Vector<ClsReturn> vector = new Vector<ClsReturn>();
        String dbName = clsStaticData.getParamString("esci_database", clsStaticData.dPortalDBName);
        WebCrawlerAPI wca = new WebCrawlerAPI(dbName);
        prepWebSources();
        List<HashMap<String, String>> webSources = (List<HashMap<String, String>>) resp.get("webSources");
        for (HashMap<String, String> webSource : webSources) {
            String name = webSource.get("title");
            WebCrawler wc = wca.getCrawlerFromDB(name, 0);
            wca.startCrawl(wc);
            vector.add(new ClsReturn(ClsReturn.INFO_MESSAGE, name + " : crawled"));
        }
        return vector;
    }

    public Vector<ClsReturn> indexWebSources() throws Exception {
        if (indexing) {
            throw new Exception("The system is busy by indexing other resources");
        }
        indexing = true;
        Vector<ClsReturn> vector = new Vector<ClsReturn>();
        String dbName = clsStaticData.getParamString("esci_database", clsStaticData.dPortalDBName);
        WebCrawlerAPI wca = new WebCrawlerAPI(dbName);
        prepWebSources();
        try {
            List<HashMap<String, String>> webSources = (List<HashMap<String, String>>) resp.get("webSources");
            for (HashMap<String, String> webSource : webSources) {
                String name = webSource.get("title");
                WebCrawler wc = wca.getCrawlerFromDB(name, 0);
                wca.indexResult(wc, WebCrawlerAPI.FT_INDEX_UPDATE);
                vector.add(new ClsReturn(ClsReturn.INFO_MESSAGE, name + " : indexed"));
            }
        }
        catch (Exception e) {
            throw e;
        }
        finally {
            indexing = false;
        }
        return vector;
    }

}
