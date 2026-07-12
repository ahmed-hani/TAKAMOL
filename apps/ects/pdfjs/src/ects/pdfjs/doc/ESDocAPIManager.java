package ects.pdfjs.doc;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tag.TAGException;
import es.cls.core.tag.TagAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.MiscTool;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocRecordAPI;
import es.cls.pool.TmpFile;
import es.cls.uri.driver.ESDB;

public class ESDocAPIManager {

    private String dbName;

    private String tableName;
    
    List<String> userCategories;

    public ESDocAPIManager(String dbName, String tableName) {
        this.dbName = dbName;
        this.tableName = tableName;
    }

    public File zipAllDocumentsAttached(List<String> keys) throws Exception {
        File file = null;
        if (dbName != null && tableName != null) {
            TmpFile zipEntry = TmpFile.createNew("allDocs", "zip", true);
            ESDB recordUri = null;
            Map<String, File> recordFiles = new HashMap<String, File>();
            for (String key : keys) {
                recordUri = new ESDB(dbName, tableName, key);
                try {
                    recordUri.isValid();
                    recordFiles.clear();
                    List<ESDocAPI> docs = list(new ESDocRecordAPI(recordUri), ESDocAPI.RIGHT_VIEW, null);
                    for (ESDocAPI doc : docs) {
                        recordFiles.put(doc.getDocName(), doc.getFile());
                    }
                    MiscTool.zipAddFilesToExisting(zipEntry.getFileObject(), recordFiles);
                }
                catch (Exception e) {
                    clsStaticData.tra.error("", e);
                }
            }
            file = zipEntry.getFileObject();
            TmpFile.dispose(zipEntry);
        }
        else {
            throw new ESException("DBAndTableNamesCannotBeNull", null);
        }
        return file;
    }

    public File zipAllDocumentsAttached(String keys) throws Exception {
        File file = null;
        if (keys != null && !"".equals(keys)) {
            StringTokenizer token = new StringTokenizer(keys, ",");
            if (token.countTokens() > 0) {
                List<String> keysList = new ArrayList<String>();
                while (token.hasMoreTokens()) {
                    keysList.add(token.nextToken());
                }
                file = zipAllDocumentsAttached(keysList);
            }
        }
        return file;
    }
    
    
    
    public List<ESDocAPI> list(
            ESDocRecordAPI record,
            String rightCode,
            String categoryFilter) throws Exception {
        Vector<ESDocAPI> esdocs = new Vector<ESDocAPI>();

        categoryFilter = checkAndFillCategoryFilter(categoryFilter);

        if (clsStaticData.isAdmin(CurrentESSession.getUserCode()) || (categoryFilter != null)) {
            ESDoc[] docs = ESDoc.fromRecord(record, categoryFilter);
            String usercode = CurrentESSession.getUserCode();

            for (ESDoc doc : docs) {
                ESDocAPI esdoc = new ESDocAPI(doc);
                ESDocRevisionRights latestRevison = esdoc.getLatestRevisionRights();
                if (latestRevison.getRight(rightCode, usercode)) {
                    if (esdoc.getLatestRevision().isAuthorized(false)) {
                        esdocs.add(esdoc);
                    }
                }

            }
        }

        return (esdocs);
    }
    
    
    /**
     * Get attached documents count.
     * Check documents categories, right and extentions
     * 
     * @param record    record source
     * @param categoryFilter logical category filter
     * @return  return documents count
     * @throws Exception
     */
    public int getDocsCount(ESDocRecordAPI record, String categoryFilter) throws Exception {
        int docsCount = 0;
        if (record.exists()) {
            docsCount =  list(record, ESDocAPI.RIGHT_VIEW, categoryFilter).size();
        }
        return docsCount;
    }
    
    

    protected String checkAndFillCategoryFilter(String categoryFilter) throws TAGException  {
        boolean isAdmin = clsStaticData.isAdmin(CurrentESSession.getUserCode());
        String ret = null;

        String[] sCats = null;
        if (categoryFilter != null) {
            sCats = MiscTool.stringToTabString(categoryFilter.trim(), ",");
        }

        List<String> userCategories = getCurrentUserTags();

        if (!isAdmin && (sCats == null || sCats.length == 0)) {
            ret = MiscTool.vectorToString(userCategories);
        }
        else if (sCats != null && sCats.length > 0) {
            Vector<String> filterCategories = new Vector<String>();
            for (String catCODE : sCats) {
                if (userCategories != null && userCategories.contains(catCODE)) {
                    filterCategories.add(catCODE);
                }
            }
            ret = MiscTool.vectorToString(filterCategories);
        }

        return ret;
    }
    
    
    
    
    private List<String> getCurrentUserTags() throws TAGException {
        if (userCategories == null) {
            userCategories = new TagAPI().getCurrentUserTagsAsIds();
        }
        return userCategories; 
    }
    

}
