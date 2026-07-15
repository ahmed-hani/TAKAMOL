/*
 * Created on 30 janv. 2012
 */
package es.esci.indexer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Date;
import java.io.StringReader;
import java.util.List;
import java.util.Properties;
import java.util.Vector;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.apache.commons.io.FileUtils;
import org.apache.solr.common.SolrInputDocument;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import es.cls.bam.bamTools;
import es.cls.core.ClsReturn;
import es.cls.core.clsStaticData;
import es.cls.core.service.ServiceManager;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.tools.ESException;
import es.cls.sis.BamActionsSIS;
import es.cls.sis.FTFactory;
import es.cls.sis.FTIndex;
import es.cls.sis.FTPhysIndex;
import es.cls.sis.FsDirPath;
import es.cls.sis.SisService;
import es.cls.sis.index.FSIndexer;

public class DataDrivenIndexer implements FSIndexer {

    final private String PARAM_FILE_NAME         = "esca-params.properties";

    final private String DEFAULT_ROOT            = "_root_";

    final private String DEFAULT_OUT_DIR         = "_none_";

    final private String DEFAULT_ID_ELT          = "id";

    final private String PROP_DOC_ELT            = "docElement";

    final private String PROP_OUT_DIR            = "outputDirectory";

    final private String PROP_ID_ELT             = "idElement";

    final private String CMD_DELETE              = "escacmd_delete";

    private String       path;

    private String       indexName;

    private File         dir;

    private File         errDir;

    private String       docElt                  = DEFAULT_ROOT;

    private String       outDir                  = DEFAULT_OUT_DIR;

    private String       idElt                   = DEFAULT_ID_ELT;

    private boolean      isStopIndexingRequested = false;

    private FTIndex      ftIndex;

    private int          errCount                = 0;
    private int          delCount                = 0;

    public DataDrivenIndexer() {
    }

    /**
     * @return the path
     */
    public String getPath() {
        return path;
    }

    /**
     * @param path
     *            the path to set
     */
    public void setPath(String path) {
        this.path = path;
    }

    /**
     * @return the indexName
     */
    public String getIndexName() {
        return indexName;
    }

    /**
     * @param indexName
     *            the indexName to set
     */
    public void setIndexName(String indexName) {
        this.indexName = indexName;
    }

    /**
     * Stop indexing (this method may be called by the schedule manager task
     */
    public void stopIndexing() {
        isStopIndexingRequested = true;
    }

    private void init() {
        dir = new File(path);
        if (dir.exists()) {
            try {
                String errPath = path + "/error";
                errDir = new File(errPath);
                if (!errDir.exists()) {
                    errDir.mkdir();
                }

                FTFactory factory = ((SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS)).getFTFactory();
                ftIndex = factory.getIndex(indexName);

                FsDirPath fsDirPath = ftIndex.getFsDirPath(path);
                if (fsDirPath != null) {
                    String dirParams = ftIndex.getFsDirPath(path).getParams();
                    Properties props = new Properties();
                    if (dirParams.trim().length() > 0) {
                        props.load(new StringReader(dirParams));
                    }
                    else {
                        File params = new File(path + "/" + PARAM_FILE_NAME);
                        if (params.exists()) {
                            props.load(new FileInputStream(params));
                        }
                    }

                    if (props.containsKey(PROP_DOC_ELT)) {
                        docElt = props.getProperty(PROP_DOC_ELT);
                    }
                    if (props.containsKey(PROP_OUT_DIR)) {
                        outDir = props.getProperty(PROP_OUT_DIR);
                    }
                    if (props.containsKey(PROP_ID_ELT)) {
                        idElt = props.getProperty(PROP_ID_ELT);
                    }
                }
            }
            catch (Exception e) {
                clsStaticData.tra.error(e.getMessage(), e);
            }
        }
    }

    public Vector<ClsReturn> indexDirectory() {
        Vector<ClsReturn> vct = new Vector<ClsReturn>();
        if (dir.exists()) {
            File[] files = dir.listFiles();
            for (File file : files) {
                if (isStopIndexingRequested)
                    break;
                if (!file.isDirectory() && !file.getName().equals(PARAM_FILE_NAME)) {
                    long startTime = System.currentTimeMillis();
                    boolean isOK = indexFile(file);
                    long endTime = System.currentTimeMillis();
                    if (isOK) {
                        logBamAction(BamActionsSIS.INDEX_FILE, file, "Index", endTime - startTime);
                        if (outDir.equals(DEFAULT_OUT_DIR)) {
                            file.delete();
                        }
                        else {
                            File dest = new File(outDir);
                            File destFile = new File(outDir, file.getName());
                            try {
                                if (destFile.exists()) {
                                    FileUtils.forceDelete(destFile);
                                }
                                FileUtils.moveFileToDirectory(file, dest, true);
                            }
                            catch (IOException e) {
                                String msg = "Unable to move the file [" + file.getAbsolutePath() + "] to the directory [" + dest.getAbsolutePath() + "]";
                                logBamAction(BamActionsSIS.ERR_MOVE_FILE, file, "MoveFileAfterIndexing", 0);
                                vct.add(new ClsReturn(ClsReturn.ERR_MESSAGE, msg));
                                clsStaticData.tra.error(msg);
                                clsStaticData.tra.error(e.getMessage(), e);
                            }
                        }
                    }
                    else {
                        try {
                            logBamAction(BamActionsSIS.ERR_INDEX_FILE, file, "IndexFile", 0);
                            FileUtils.moveFileToDirectory(file, errDir, true);
                        }
                        catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
            try {
                // if (ctr > 0)
                ftIndex.closeWriter();

            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
        else {
            clsStaticData.tra.error("Directory not found : " + dir.getAbsolutePath());
        }
        return vct;
    }

    private boolean indexFile(File file) {
        boolean isOK = true;
        errCount = 0;
        delCount = 0;
        try {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            SAXParser parser = factory.newSAXParser();
            final File finalFile = file;

            DefaultHandler handler = new DefaultHandler() {

                SolrInputDocument doc;
                String            name               = null;
                String            value              = null;
                StringBuffer      sbf                = null;

                public void startDocument() {
                    doc = new SolrInputDocument();
                }

                public void endDocument() {
                }

                public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
                    if (qName.equals(docElt)) {
                        doc = new SolrInputDocument();
                    }
                    name = qName;
                    value = null;
                    sbf = new StringBuffer(32);
                }

                public void endElement(String uri, String localName, String qName) throws SAXException {
                    if (name != null && sbf.length() > 0) {
                        value = sbf.toString();

                        // delete command
                        if (name.equals(CMD_DELETE)) {
                            try {
                                delCount++;
                                long startTime = System.currentTimeMillis();
                                ftIndex.createWriter(false).deleteByQuery(value);
                                long endTime = System.currentTimeMillis();
                                logBamAction(BamActionsSIS.CMD_DELETE, finalFile, "DeleteByQuery", endTime - startTime);
                            }
                            catch (Exception e) {
                                clsStaticData.tra.error("Unable to delete documents by query : " + value);
                                clsStaticData.tra.error(e.getMessage(), e);
                            }
                        }
                        else {
                            // add a field
                            doc.addField(name, value);

                            // add id if applicable
                            if (name.equals(idElt) && !idElt.equals(FTPhysIndex.CS_UID)) {
                                doc.addField(FTPhysIndex.CS_UID, value);
                            }

                            // re-init variables
                            name = null;
                            value = null;
                            sbf = new StringBuffer(32);
                        }
                    }
                    if (qName.equals(docElt) && delCount == 0) {
                        if (!doc.containsKey(FTPhysIndex.CS_TYPE)) {
                            doc.addField(FTPhysIndex.CS_TYPE, FTPhysIndex.DocType.fs.toString());
                        }
                        try {
                            ftIndex.createWriter(new Date(finalFile.lastModified())).addDocument(doc);
                        }
                        catch (ESException e) {
                            errCount++;
                            logBamAction(BamActionsSIS.ERR_INDEX_FILE, finalFile, "IndexDocument", 0);
                            e.printStackTrace();
                        }
                    }
                }

                public void characters(char ch[], int start, int length) throws SAXException {
                    sbf.append(ch, start, length);
                }

            };

            parser.parse(file, handler);
        }
        catch (Exception e) {
            logBamAction(BamActionsSIS.ERR_INDEX_FILE, file, "IndexFile", 0);
            isOK = false;
            e.printStackTrace();
        }
        if (errCount > 0) {
            isOK = false;
        }

        return isOK;

    }

    private void logBamAction(String action, File file, String srvInfos, long time) {
        String inPath = file.getAbsolutePath().replace('\\', '/');
        String service = ServiceManager.serviceList.STR_SIS;
        bamTools.logActionSrv(action, service, "DataDrivenIndexer", inPath, outDir, srvInfos, null, null, time, "1", null);
    }

    @Override
    public Vector<ClsReturn> index(String indName) throws Exception {
        Vector<ClsReturn> vcls = new Vector<ClsReturn>();
        List<FsDirPath> l = ((SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS)).getFTFactory().getIndex(indName).getFsDirPath();
        for (FsDirPath fsDirPath : l) {
            vcls.addAll(index(indName, fsDirPath.getPath()));
        }
        return vcls;
    }

    @Override
    public Vector<ClsReturn> index(String indName, String dirPath) throws Exception {
        this.path = dirPath;
        this.indexName = indName;
        init();
        return indexDirectory();
    }

    @Override
    public Vector<ClsReturn> unIndex(String indName) throws Exception {
        return null;
    }

    @Override
    public Vector<ClsReturn> unIndex(String indName, String dirPath) throws Exception {
        return null;
    }

}
