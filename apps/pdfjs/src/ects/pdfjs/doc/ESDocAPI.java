/*
 * Created on 28 oct. 2004
 *
 */
package ects.pdfjs.doc;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;

import org.jdom.Element;

import es.cls.bam.bamTools;
import es.cls.bam.actions.BamActionsSecurity;
import es.cls.core.clsStaticData;
import es.cls.core.db.TableDesc;
import es.cls.core.ocr.IOcr.OcrLang;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tag.TAGException;
import es.cls.core.tag.Tag;
import es.cls.core.tools.ESException;
import es.cls.core.tools.ESRightException;
import es.cls.doc.DocMapCSDOCS;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecordAPI;
import es.cls.doc.ESDocRevision;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.GETDOCS;

/**
 * <br/>
 * $Revision: 1.41.2.1 $
 * <br/>
 * $Date: 2016/04/12 12:00:35 $
 */


public class ESDocAPI{

    public static final String RIGHT_VIEW        = ESDocRevisionRights.RIGHT_VIEW;

    public static final String RIGHT_UPDATE      = ESDocRevisionRights.RIGHT_UPDATE;

    public static final String RIGHT_DELETE      = ESDocRevisionRights.RIGHT_DELETE;

    private ESDocRecordAPI     record;

    private ESDoc              doc;
    
    
    private  ESDocRevisionRights rights;
    
    private Boolean  hasRecordAccess;
    
    private TableDesc tableDesc = null;

    public static final String LOCAL_URI_FOR_DOC = "ESDoc";
    
    public static final String           METADATA_DESCRIPTION    = "DESCRIPTION";

    public static final String           METADATA_CREUSER        = "CREUSER";

    public static final String           METADATA_DOCNAME        = "DOCNAME";

    public static final int              FILENAMETYPE_FILESYSTEM = 1;

    public static final int              FILENAMETYPE_URL        = 2;

    public static final int              FILENAMETYPE_GETDOCS    = 3;

    public static final int              FILENAMETYPE_AIS        = 4;
    
    public static final boolean          enableAccess            = false;

    /**
     * Search a document with its dbname and its id.
     *
     * @param docsDBName
     *            The document dbName
     * @param id
     *            The document id
     */
    public ESDocAPI(String docsDBName, String id) throws Exception {
        doc = new ESDoc(new DocMapCSDOCS(docsDBName), id);
        checkAccess();
    }

    public ESDocAPI(String sourceuri) throws Exception {
        doc = new ESDoc(sourceuri);
        checkAccess();
    }
    
    public ESDocAPI(String sourceuri, TableDesc tableDesc) throws Exception{
        doc = new ESDoc(sourceuri);
        if(tableDesc != null){
            this.tableDesc = tableDesc;
        }
        checkAccess();
    }

    public ESDocAPI(GETDOCS uri) throws Exception {
        doc = new ESDoc(uri);
        checkAccess();
    }

    protected ESDocAPI(ESDocRevision latestRevison) throws Exception {
        doc = new ESDoc(latestRevison);
    }

    public ESDocAPI() {
        doc = new ESDoc();
    }

    public ESDocAPI(DocMapCSDOCS docmap, String id) throws Exception {
        doc = new ESDoc(docmap, id);
        checkRecordAccess();
    }

    protected ESDocAPI(ESDoc doc) throws Exception {
        this(doc.getLatestRevision());
    }

    
    /**
     * @deprecated
     * {@link ESDocAPIManager#list(ESDocRecordAPI, String, String)}
     */
    public static Vector<ESDocAPI> fromRecordsToVector(
                                                       String dbName,
                                                       String tableName,
                                                       String keys,
                                                       String rightCode) throws Exception {
        return fromRecordsToVector(dbName, tableName, keys, rightCode, null);
    }

    /**
     * @deprecated
     * {@link ESDocAPIManager#list(ESDocRecordAPI, String, String)}
     */
    public static Vector<ESDocAPI> fromRecordsToVector(
                                                       String dbName,
                                                       String tableName,
                                                       String keys,
                                                       String rightCode,
                                                       String categoryFilter) throws Exception {
        Vector<ESDocAPI> esdocs = new Vector<ESDocAPI>();

        TableDesc tdesc = new TableDesc(dbName, tableName);
        if (tdesc.isNumeric(tdesc.getUKField())) {
            StringTokenizer stk = new StringTokenizer(keys, ",");
            while (stk.hasMoreTokens()) {
                String key = stk.nextToken().trim();
                esdocs.addAll(fromRecordToVector(dbName,
                                                 tableName,
                                                 key,
                                                 rightCode,
                                                 categoryFilter));
            }
        }
        return esdocs;
    }

    
    
    /**
     * @deprecated
     * {@link ESDocAPIManager#list(ESDocRecordAPI, String, String)}
     */
    public static ESDocAPI[] fromRecord(
                                        ESDocRecordAPI record,
                                        String rightCode,
                                        String categoryFilter) throws Exception {

        Vector<ESDocAPI> esdocs = fromRecordToVector(record, rightCode, categoryFilter);
        return esdocs.toArray(new ESDocAPI[0]);
    }

    /**
     * @deprecated
     * {@link ESDocAPIManager#list(ESDocRecordAPI, String, String)}
     */
    public static ESDocAPI[] fromRecord(
                                        String dbName,
                                        String tableName,
                                        String recordKey,
                                        String rightCode) throws Exception {
        return fromRecord(dbName, tableName, recordKey, rightCode, null);
    }

    
    /**
     * @deprecated
     * {@link ESDocAPIManager#list(ESDocRecordAPI, String, String)}
     */
    public static ESDocAPI[] fromRecord(
                                        String dbName,
                                        String tableName,
                                        String recordKey,
                                        String rightCode,
                                        String categoryFilter) throws Exception {
        Vector<ESDocAPI> esdocs = fromRecordToVector(dbName,
                                                     tableName,
                                                     recordKey,
                                                     rightCode,
                                                     categoryFilter);
        return esdocs.toArray(new ESDocAPI[0]);
    }

    /**
     * @deprecated
     * {@link ESDocAPIManager#list(ESDocRecordAPI, String, String)}
     */
    public static Vector<ESDocAPI> fromRecordToVector(
                                                      String dbName,
                                                      String tableName,
                                                      String recordKey,
                                                      String rightCode) throws Exception {
        return fromRecordToVector(dbName, tableName, recordKey, rightCode, null);
    }

    /**
     * @deprecated
     * {@link ESDocAPIManager#list(ESDocRecordAPI, String, String)}
     */
    public static Vector<ESDocAPI> fromRecordToVector(
                                                      String dbName,
                                                      String tableName,
                                                      String recordKey,
                                                      String rightCode,
                                                      String categoryFilter) throws Exception {
        Vector<ESDocAPI> esdocs = new Vector<ESDocAPI>();
        TableDesc tdesc = new TableDesc(dbName, tableName);
        if (tdesc.isNumeric(tdesc.getUKField())) {
            ESDocRecordAPI record = new ESDocRecordAPI(dbName, tableName, recordKey);
            esdocs = fromRecordToVector(record, rightCode, categoryFilter);
        }
        return esdocs;
    }

    /**
     * @deprecated
     * {@link ESDocAPIManager#list(ESDocRecordAPI, String, String)}
     */
    public static Vector<ESDocAPI> fromRecordToVector(ESDocRecordAPI record, String rightCode)
                                                                                               throws Exception {
        return fromRecordToVector(record, rightCode, null);
    }

    public List<ESDocRevision> getRevisions() throws Exception {
        checkRecordAccess();
        return doc.getRevisions();
    }

    
    /**
     * @deprecated
     * {@link ESDocAPIManager#list(ESDocRecordAPI, String, String)}
     */
    public static Vector<ESDocAPI> fromRecordToVector(
                                                      ESDocRecordAPI record,
                                                      String rightCode,
                                                      String categoryFilter) throws Exception {
        
        ESDocAPIManager manager = new ESDocAPIManager(record.getDBName(), record.getTableName());
        return new Vector<ESDocAPI>(manager.list(record, rightCode, categoryFilter));
    }

    
    /**
     * @deprecated
     * {@link ESDocAPIManager#checkAndFillCategoryFilter(String)}
     */
    public static String checkAndFillCategoryFilter(String categoryFilter) throws TAGException {
        ESDocAPIManager manager = new ESDocAPIManager(null, null);
      
        return manager.checkAndFillCategoryFilter(categoryFilter);
    }

    
    /**
     * @deprecated
     * {@link ESDocAPIManager#getDocsCount(ESDocRecordAPI, String)}
     */
    public static int getDocsCount(
                                   String dbName,
                                   String tableName,
                                   String recordKey,
                                   String categoryFilter) throws Exception {
        ESDocRecordAPI record = new ESDocRecordAPI(dbName, tableName, recordKey);
        ESDocAPIManager manager = new ESDocAPIManager(record.getDBName(), record.getTableName());
        
        return  manager.getDocsCount(record, categoryFilter);
    }

    
    
    /**
     * @deprecated
     * {@link ESDocAPIManager#list(ESDocRecordAPI, String, String)}
     */
    public static String getFirstDocURI(
                                        String dbName,
                                        String tableName,
                                        String recordKey,
                                        String categoryFilter) throws Exception {

        ESDocRecordAPI record = new ESDocRecordAPI(dbName, tableName, recordKey);
        Vector<ESDocAPI> docs = ESDocAPI.fromRecordToVector(record, RIGHT_VIEW, categoryFilter);

        String uri = "";
        if (docs.size() > 0) {
            uri = docs.get(0).getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS);
        }
        return uri;
    }

    public Element toXML(boolean allRevisions) throws Exception {
        return toXML(allRevisions, false);
    }

    public Element toXML(boolean allRevisions, boolean incAllTags) throws Exception {
        Element eltRoot = new Element("Document");
        ESDocRevisionRights[] revisions = null;
        if (allRevisions)
            revisions = getRevisionsRightsList();
        else {
            revisions = new ESDocRevisionRights[1];
            revisions[0] = getLatestRevisionRights();
        }
        Element eltRevisions = new Element("Revisions");
        eltRoot.addContent(eltRevisions);
        String usercode = getUsercode();
        int position = 0; // Position of each doc into the list of attached documents
        for (int i = 0; i < revisions.length; i++) {
            ESDocRevisionRights revision = revisions[i];
            if (revision.getRight(ESDocRevisionRights.RIGHT_VIEW, usercode)) {
                Element eltRevision = revision.toXML(usercode, incAllTags);
                eltRevisions.addContent(eltRevision);

                Element eltPosition = new Element("Position");
                eltPosition.addContent(String.valueOf(position));
                eltRevision.addContent(eltPosition);
            }
            position++; // Display position does not depend on the display right
        }
        return eltRoot;
    }

    /**
     * Change document description
     * 
     * @param sNewDescription
     *            Description content
     * @throws Exception
     */
    public void setDescription(String sNewDescription) throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_UPDATE);
        doc.setDescription(/*getLockId(), */sNewDescription);
    }

    public void addRevision(ESDocParams docParams) throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_UPDATE);
        doc.addRevision(getLockId(), docParams);
    }

    public void replaceRevision(ESDocParams docParams) throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_UPDATE);
        doc.replaceRevision(getLockId(), docParams);
    }

    public void attach(ESDocRecordAPI record, ESDocParams docParams) throws Exception {
        doc.attach(record, docParams);
    }

    public ESDocAPI duplicate(ESDocRecordAPI record, ESDocParams docParams) throws Exception {
        ESDocRevision latestRevision = getLatestRevision();
        ESDocRevision duplicatedRevision = latestRevision.duplicate(record, docParams);
        return new ESDocAPI(duplicatedRevision);
    }

    
    /**
     * Check record accessibility
     * 
     * @throws ESRightException if use has no right on documents or categories
     * @throws Exception if there is processing error 
     */
    private void checkRecordAccess() throws ESRightException, Exception {
        //it's in cache, so we can call it to use in error message
        ESDocRecordAPI r = getRecord();
        if (hasRecordAccess == null) {
            hasRecordAccess = r.exists();
        }
        if (!hasRecordAccess) {
            ESRightException ese = new ESRightException(
                    "DocumentRecordNotAccessible",
                    new String[] {r.toString()});
            bamTools.logActionSecurity(BamActionsSecurity.SEC_DOCRECORDACCESS,
                                       this.getLatestRevision().getId(),
                                       r.toString(),
                                       ese.getMessage());
            throw ese;
        }
    }
    
    
    /**
     * Check record accessibility and document annotations accessibility 
     * This method must be used only in public constructor.
     * For protected constructor, category filter is apply on list docAPI 
     * 
     * @throws ESRightException if use has no right on documents or categories
     * @throws Exception if there is processing error 
     */
    
    private void checkAccess() throws ESRightException, Exception  {
    	if(!enableAccess)
    	{
    		return;
    	}
        checkRecordAccess();
        
        boolean isAdmin = clsStaticData.isAdmin(CurrentESSession.getUserCode());
        if (!isAdmin) {
            //it's not necessary to use cache, this method is only called in constructor.
            //Only one time 
            
            Vector<Tag> docCategories = doc.getCategories();
            UserAPI uapi = new UserAPI(CurrentESSession.getUserCode());
            Vector<Tag> userCategories = uapi.getCategories();
            
            
            
            boolean hascatAccess = true;
            if (docCategories != null && docCategories.size()>0) {
                hascatAccess = false;
                for (Tag tag : docCategories) {
                    if (userCategories.contains(tag)) {
                        hascatAccess = true;
                        break;
                    }
                }
            }
           
            if (!hascatAccess) {
                List<String> tags = new ArrayList<>();
                for (Tag tag : docCategories) {
                    tags.add(tag.getLabel());
                }
                
                
                ESRightException ese = new ESRightException(
                        "DocumentTagsNotAccessible", new String[] {docCategories.toString()});
                throw ese;
            }
        }
    }
    

    public void addSignature() throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_VIEW);
        doc.addSignature();
    }

    /**
     * Set the document latest version as final revision
     *
     * @throws Exception
     */
    public void setAsFinalVersion() throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_UPDATE);
        doc.setAsFinalVersion(getLockId());
    }

    /**
     * Get the document file. In fact, get the latest revision file
     *
     * @return A File object pointing to the document file
     * @throws Exception
     */
    public File getFile() throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_VIEW);
        return doc.getFile();
    }

    public String getFileName(int resulttype) throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_VIEW);
        return doc.getFileName(resulttype);
    }

    public String getURI() throws Exception {
        return getFileName(ESDoc.FILENAMETYPE_GETDOCS);
    }

    public String getFileName() throws Exception {
        return getFileName(ESDoc.FILENAMETYPE_FILESYSTEM);
    }

    public String getURL() throws Exception {
        return getFileName(ESDoc.FILENAMETYPE_URL);
    }

    public String getDocName() throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_VIEW);
        return doc.getDocName();
    }

    public String getDescription() throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_VIEW);
        return doc.getDescription();
    }

    public String getId() throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_VIEW);
        return doc.getLatestRevision().getId();
    }

    public ESDocRecordAPI getRecord() throws Exception {
        if (record == null) {
            if(this.tableDesc == null){
                record = new ESDocRecordAPI(getLatestRevision().getRecord());
            }else{
                String dbTableFromRecord = getLatestRevision().getRecord().getDBTable();
                String dbTableFromTableDesc = this.tableDesc.getDBTable();
                if(dbTableFromTableDesc.equals(dbTableFromRecord)){
                    record = new ESDocRecordAPI(getLatestRevision().getRecord().getDBName(), tableDesc.getTableName(),getLatestRevision().getRecord().getRecordKey());
                }else{
                    Object[] msgArgs = {dbTableFromRecord,dbTableFromTableDesc};
                    throw new ESException("ErrorDBTableName", msgArgs);
                }
            }
        }
        return record;
        // checkRight(ESDocRevisionRights.RIGHT_VIEW, getUsercode());
    }

    /**
     * @return The category of the latest revision
     * @throws Exception
     */
    public Vector<Tag> getCategories() throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_VIEW);
        return doc.getCategories();
    }

    /**
     * Locks an existing document
     *
     * @throws Exception
     */
    public void lock() throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_UPDATE);
        doc.lock(getLockId());
    }

    /**
     * UnLocks an existing document. There is no rights verification
     *
     * @throws Exception
     */
    public void unlock() throws Exception {
        doc.unlock(getLockId());
    }

    /**
     * Delete a document. Delete a document means delete all document revisions
     *
     * @param force
     *            true, if you want to physically delete this document even if
     *            there's a problem during file deleting
     * @throws Exception
     */
    public void delete(boolean force) throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_DELETE);
        doc.delete(force);
    }

    /**
     * Change the ESRecord to relink the document.
     * 
     * @param esRecord
     * @throws Exception
     */
    public void changeRecord(ESDocRecordAPI esRecord) throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_UPDATE);
        doc.changeRecord(esRecord);
    }

    /**
     * Change the ESRecord to relink the document, then change the display
     * position of the document to 'newindex'.
     * 
     * @param esRecord
     * @param newindex
     *            New position in the display list (0 to n-1)
     * @throws Exception
     */
    public void changeRecord(ESDocRecordAPI esRecord, int newindex) throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_UPDATE);
        doc.changeRecord(esRecord);
        doc.moveTo(newindex);
    }

    /**
     * Change the doc path for the same (moved) document
     * 
     * @param docpath
     * @throws Exception
     */
    public void changeDocPath(String docpath) throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_UPDATE);
        doc.changeDocPath(docpath);
    }

    /**
     * Change the category of the latest revision of the document
     * 
     * @param category
     * @throws Exception
     */
    public void changeCategory(Vector<Tag> category) throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_UPDATE);
        doc.changeCategory(category);
    }

    /**
     * Change the display position of the document, to a specified
     * position<br/>
     * index 0 is the start (top) of the list<br/>
     * index -1 is the end (bottom) of the list
     * 
     * @param index
     *            New position, from 0 to N-1
     * @throws Exception
     */
    public void moveTo(int index) throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_UPDATE);
        doc.moveTo(index);
    }

    /**
     * Change the display position of the document to current minus 1
     * 
     * @throws Exception
     */
    public void moveUp() throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_UPDATE);
        doc.moveUp();
    }

    /**
     * Change the display position of the document to current plus 1
     * 
     * @throws Exception
     */
    public void moveDown() throws Exception {
        checkRight(ESDocRevisionRights.RIGHT_UPDATE);
        doc.moveDown();
    }

    /**
     * Test if a user has the specified right.<br/>
     * If the right to test is the VIEW one and fails, true is returned
     * if the user has the UPDATE right.
     * 
     * @param rightcode
     *            The right to test
     * @return true is the usercode has the rightcode
     */
    public boolean getRight(String rightcode) throws Exception {
        ESDocRevisionRights latestRevision = getLatestRevisionRights();
        return latestRevision.getRight(rightcode, getUsercode());
    }

    /**
     * Search a document with its dbname and its id.
     *
     * @param doc
     */

    // getRevisions is called before and check rights
    public ESDocRevision getLatestRevision() {
        return doc.getLatestRevision();
    }

    protected ESDocRevisionRights getLatestRevisionRights() {
        ESDocRevisionRights docRevisionRights = null;
        ESDocRevision latestRevison = doc.getLatestRevision();
        docRevisionRights = ESDocRevisionRights.fromRevision(latestRevison);
        return docRevisionRights;
    }

    private ESDocRevisionRights[] getRevisionsRightsList() throws Exception {
        ESDocRevisionRights[] docRevisionsRights = null;
        ESDocRevision[] revisions = doc.getRevisionsList();
        docRevisionsRights = ESDocRevisionRights.fromRevisions(revisions);
        return docRevisionsRights;
    }

    private static String getUsercode() {
        return CurrentESSession.getUserCode();
    }

    private String getLockId() {
        return getUsercode();
    }

    
    
    /**
     * Check record accessibility and check right.
     *  
     * @param rightCode the right to check
     * 
     * @throws ESRightException if use has no right on documents or categories
     * @throws Exception if there is processing error 
     */
    private void checkRight(String rightCode) throws ESRightException, Exception {
    	
    	if(!enableAccess)
    	{
    		return;
    	}
        // check record access
        checkRecordAccess();

        if (rights== null) {
            rights = getLatestRevisionRights();
        }
        if (!rights.getRight(rightCode, CurrentESSession.getUserCode())) {
            //String mess = MiscTool.replaceESBasicVariables("${tr.RightDeniedForThisDocument}");
            ESRightException ese = new ESRightException("DocumentRightDenied", new String[]{rightCode});
            bamTools.logActionSecurity(BamActionsSecurity.SEC_DOCRIGHT,
                                       this.getLatestRevision().getId(),
                                       rightCode,
                                       ese.getMessage());
            throw ese;
        }
        
        
    }

    public static void main(String[] args) {
        try {
            clsStaticData sd = clsStaticData.getInstance("D:/src/es/modules/es_dev/params.xml",
                                                         false);
            sd.loadParamsXML();
            sd.loadParams();
            sd.loadCoreParams();
            sd.loadAll();

            ESSession ess = CurrentESSession.createAndLoadUser(ESSession.RUNAS_BATCH,
                                                               ESSession.RUNMODE_BACKGROUND,
                                                               null,
                                                               clsStaticData.getAdminUserCode());
            CurrentESSession.set(ess);

            ESDocRecordAPI record1 = new ESDocRecordAPI(
                    clsStaticData.dPortalDBName,
                    "ESDMS_DEMO",
                    "33");
            ESDocRecordAPI record2 = new ESDocRecordAPI(
                    clsStaticData.dPortalDBName,
                    "ESDMS_DEMO",
                    "34");
            ESDocAPI doc = new ESDocAPI();

            // Attach a document
            ESDocParams params = new ESDocParams(clsStaticData.getContextPath() + "/params.xml");
            doc.attach(record1, params);

            // Change the linked record
            doc.changeRecord(record2);

            // Copy the file to an other location
            String sourceuri = doc.getFileName(ESDoc.FILENAMETYPE_GETDOCS);
            ESURI destUri = URISolver.resolve("cecurity:///61/10/186/");
            ESURI copiedUri = destUri.putURI(sourceuri);

            // Change the stored doc path
            doc.changeDocPath(copiedUri.toString());

            clsStaticData.tra.info("----------");
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }
        finally {
            CurrentESSession.dispose();
        }
    }

    public void ocrAndAttach(OcrLang lang) throws Exception {
        doc.ocrAndAttach(lang);
    }

    public ESDoc getDoc() {
        return doc;
    }

}
