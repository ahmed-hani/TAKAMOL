/*
 * Created on 12 avr. 2005
 * 
 * TODO To change the template for this generated file go to Window - Preferences - Java - Code
 * Style - Code Templates
 */
package es.cls.doc;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Hashtable;
import java.util.Vector;

import es.cls.core.clsStaticData;
import es.cls.core.tag.Tag;
import es.cls.core.tag.TagAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.HashMapES;
import es.cls.uri.driver.GETDOCS;

/**
 * 
 * TODO To change the template for this generated type comment go to Window - Preferences -
 * Java - Code Style - Code Templates
 */
public class RevisionDataSet {

    public static final String        STATUS_NOTREADY  = "";

    public static final String        STATUS_READY     = "ready";

    public static final String        STATUS_LOCKED    = "locked";

    public static final String        STATUS_FINAL     = "final";

    public static final String        DF_VISIBLE       = "yyyyMMddHHmmssSSS";

    private RevisionDataSetManager    manager          = null;

    private String                    id               = null;

    private String                    insertDate       = null;

    private ESDocRecord               record           = null;

    private FileInfo                  fileInfo         = null;

    private String                    status           = null;

    private ESDocVersion              version          = null;

    private String                    firstRevisionId  = null;

    private boolean                   isLatestRevision = false;

    private String                    lockId           = null;

    private int                       rank             = 0;

    private Vector<Tag>               categories       = null;

    private Hashtable<String, String> metadata;

    // private manager

    public RevisionDataSet(
                           RevisionDataSetManager manager,
                           String id,
                           String insertDate,
                           ESDocRecord record,
                           FileInfo fileInfo,
                           String status,
                           ESDocVersion version,
                           String firstRevisionId,
                           boolean isLatestRevision,
                           String lockId,
                           Hashtable<String, String> metadata,
                           boolean hasCategories) {
        this.manager = manager;
        this.id = id;
        this.insertDate = insertDate;
        this.record = record;
        this.fileInfo = fileInfo;
        this.status = status;
        this.version = version;
        this.firstRevisionId = firstRevisionId;
        this.isLatestRevision = isLatestRevision;
        this.lockId = lockId;
        this.metadata = metadata;

        if (hasCategories) {
            this.categories = null; // try to initialize only if needed
        }
        else {
            this.categories = new Vector<Tag>();
        }
    }

    public RevisionDataSet(RevisionDataSet rds) {
        id = null;
        insertDate = rds.getVisibleInsertDate();
        record = null;
        fileInfo = new FileInfo();
        status = rds.getStatus();
        version = new ESDocVersion();
        // TODO gerer l'historique pour la duplication
        firstRevisionId = null;
        isLatestRevision = true;
        lockId = null;
        metadata = rds.getMetadata();
        manager = rds.getManager();
        categories = rds.getCategories();
    }

    public RevisionDataSet(RevisionDataSet rds, String revisionType) {
        id = null;
        setInsertDate(new Date());
        record = rds.getRecord();
        fileInfo = new FileInfo();
        status = rds.getStatus();
        version = rds.getVersion().getNext(revisionType);

        firstRevisionId = rds.getFirstRevisionId();
        if (firstRevisionId == null)
            firstRevisionId = rds.getId();
        isLatestRevision = true;
        lockId = null;
        manager = rds.getManager();
        categories = rds.getCategories();
    }

    protected RevisionDataSet() {
        fileInfo = new FileInfo();
        version = new ESDocVersion();
        isLatestRevision = true;
    }

    protected RevisionDataSet(RevisionDataSetManager manager, String id, boolean islatest) {
        this.manager = manager;
        this.id = id;
        isLatestRevision = islatest;
    }

    private void copy(RevisionDataSet rds) {
        id = rds.getId();
        insertDate = rds.getVisibleInsertDate();
        record = rds.getRecord();
        fileInfo = rds.getFileInfo();
        status = rds.getStatus();
        version = rds.getVersion();
        firstRevisionId = rds.getFirstRevisionId();
        isLatestRevision = rds.isLatestRevision();
        lockId = rds.getLockId();
        metadata = rds.getMetadata();
        manager = rds.getManager();
        categories = rds.getCategories();
        rank = rds.getRank();// pour ne pas perdre le rank si on change la description
    }

    protected RevisionDataSetManager getManager() {
        return manager;
    }

    public String getId() {
        return id;
    }

    protected Date getInsertDate() throws ParseException {
        SimpleDateFormat df = new SimpleDateFormat(DF_VISIBLE);
        return df.parse(insertDate);
    }

    /**
     * @return the _categories
     */
    protected Vector<Tag> getCategories() {
        if (categories == null) {
            GETDOCS getdocsuri = null;
            try {
                getdocsuri = new GETDOCS(manager.getDocMap(), this.id);
                categories = getdocsuri.getTagManager().getTags();
            }
            catch (Exception e) {
                clsStaticData.tra.error("cannot get categories for document " + getdocsuri == null ? "" : getdocsuri.toString(),
                                        e);
                categories = new Vector<Tag>();
            }
        }
        return categories;
    }

    /**
     * @return the _categories
     */
    protected Vector<Tag> getReadCategories() {
        return getCategories();
    }

    /**
     * @param categories
     *            the _categories to set
     */
    protected void setCategories(Vector<Tag> categories) {
        this.categories = categories;
    }

    protected String getVisibleInsertDate() {
        return insertDate;
    }

    protected String getInsertUser() {
        return getMetadata(ESDoc.METADATA_CREUSER);
    }

    protected String getDescription() {
        return getMetadata(ESDoc.METADATA_DESCRIPTION);
    }

    protected ESDocRecord getRecord() {
        return record;
    }

    protected FileInfo getFileInfo() {
        return fileInfo;
    }

    protected String getStatus() {
        return status;
    }

    protected ESDocVersion getVersion() {
        return version;
    }

    protected String getFirstRevisionId() {
        return firstRevisionId;
    }

    protected boolean isLatestRevision() {
        return isLatestRevision;
    }

    protected String getLockId() {
        return lockId;
    }

    protected Hashtable<String, String> getMetadata() {
        return metadata;
    }

    protected String getMetadata(String key) {
        String metaValue = null;
        if (metadata != null && key != null) {
            metaValue = metadata.get(key);

        }
        return metaValue;
    }

    protected int getRank() {
        return rank;
    }

    protected boolean hasCategories() {
        return !getCategories().isEmpty();
    }

    private void setId(String id) {
        this.id = id;
    }

    protected void setRecord(ESDocRecord record) {
        this.record = record;
    }

    protected void setLastestRevision(boolean isLastestRevision) {
        this.isLatestRevision = isLastestRevision;
    }

    protected void setFileInfo(
                               String docPath,
                               String docName,
                               String fileSize,
                               byte[] signature,
                               String encryption) {
        if (fileInfo == null) {
            fileInfo = new FileInfo();
        }
        fileInfo.setFileInfo(docPath, docName, fileSize, signature, encryption);
    }

    protected void setSignature(byte[] signature) {
        fileInfo.setSignature(signature);
    }

    protected void setMetadata(HashMapES<String, String> metadata) {
        if (metadata != null) {
            if (this.metadata == null) {
                this.metadata = new Hashtable<String, String>();
            }
            this.metadata.putAll(metadata);
        }
    }

    protected void setInsertDate(Date date) {
        SimpleDateFormat df = new SimpleDateFormat(DF_VISIBLE);
        String creationDate = df.format(date);
        insertDate = creationDate;
    }

    protected void setLockId(String lockId) {
        this.lockId = lockId;
    }

    protected void setStatus(String status) {
        this.status = status;
    }

    protected void setManager(RevisionDataSetManager manager) throws ESException {
        if (this.manager != null) {
            throw new ESException("ManagerIsAlreadySet", null);
        }
        this.manager = manager;
    }

    protected void setRank(int rank) {
        this.rank = rank;
    }

    protected void setCategory(String category) throws Exception {
        getCategories().add(new TagAPI().getTag(category));
    }

    protected void load() throws Exception {
        RevisionDataSetManager rdsm = getManager();
        RevisionDataSet rds = rdsm.getDataSet(id, isLatestRevision);
        copy(rds);
    }

    protected void update() throws Exception {
        RevisionDataSetManager rdsm = getManager();
        rdsm.updateDataSet(id, this);
       // doTagJob(true);
    }

    protected void insert() throws Exception {
        RevisionDataSetManager rdsm = getManager();
        String insertedKey = rdsm.insertDataSet(insertDate,
                                                record,
                                                fileInfo,
                                                version,
                                                firstRevisionId,
                                                isLatestRevision,
                                                metadata);
        setId(insertedKey);
        //doTagJob(false); MBA
        setStatus(STATUS_READY);
    }

    protected void delete() throws Exception {
        RevisionDataSetManager rdsm = getManager();
        doUntagJob();
        rdsm.deleteDataSet(id, record);
    }

    protected void doTagJob(boolean isUpdate) {
        if (id != null) {

            GETDOCS getdocsuri = null;
            try {
                getdocsuri = new GETDOCS(manager.getDocMap(), id);
                if (hasCategories()) {
                    getdocsuri.getTagManager().tag(getCategories(), isUpdate);
                }
                else {
                    getdocsuri.getTagManager().untagAll();
                }
            }
            catch (Exception e) {
                clsStaticData.tra.error("cannot get categories for document " + getdocsuri == null ? "" : getdocsuri.toString(),
                                        e);
            }
        }
    }

    protected void doUntagJob() {
        if (hasCategories() && id != null) {
            GETDOCS getdocsuri = null;
            try {
                getdocsuri = new GETDOCS(manager.getDocMap(), id);
                getdocsuri.getTagManager().untagAll();
            }
            catch (Exception e) {
                clsStaticData.tra.error("cannot get categories for document " + getdocsuri == null ? "" : getdocsuri.toString(),
                                        e);
            }
        }
    }

    protected void updateRecord() throws Exception {
        RevisionDataSetManager rdsm = getManager();
        rdsm.updateRecord(id, record, metadata);
    }

    protected void updateLock() throws Exception {
        RevisionDataSetManager rdsm = getManager();
        rdsm.updateLock(id, lockId, status);

    }
}
