package es.cls.doc;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.security.PublicKey;
import java.security.cert.Certificate;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Vector;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.apache.commons.io.FilenameUtils;
import org.jdom.Element;

import sun.security.x509.X500Name;
import es.cls.ais.AisCache;
import es.cls.ais.AisParams;
import es.cls.ais.AisService;
import es.cls.ais.EsAis;
import es.cls.ais.RenderingEngineHelper;
import es.cls.ais.pdf.aisPDFToolbox;
import es.cls.ais.tools.tifftools;
import es.cls.bam.bamTools;
import es.cls.bam.bamTools42013;
import es.cls.bam.actions.BamActionsSecurity;
import es.cls.core.CoreService;
import es.cls.core.clsMessage;
import es.cls.core.clsStaticData;
import es.cls.core.db.RecordSigner;
import es.cls.core.db.RecordSigner.SignInfoUris;
import es.cls.core.db.RecordSigner.VerifyState;
import es.cls.core.db.RecordSigner.VerifyState.Status;
import es.cls.core.db.trigger.TriggerDocumentDispatcher;
import es.cls.core.fs.VFile;
import es.cls.core.security.password.PassTransforms;
import es.cls.core.service.ServiceManager;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.sysobjects.UserAPI.UserDoesNotExistException;
import es.cls.core.tag.Tag;
import es.cls.core.tools.Base64String;
import es.cls.core.tools.ESException;
import es.cls.core.tools.HashMapES;
import es.cls.core.tools.RecordString;
import es.cls.core.tools.lock.AtomicExecution;
import es.cls.core.tools.xml.clsJDOM;
import es.cls.dcs.Converter;
import es.cls.dcs.dcsConvertResult;
import es.cls.dcs.dcsParams;
import es.cls.dcs.dcsService;
import es.cls.doc.check.imp.OriginalSigMapping;
import es.cls.doc.clipboard.ESDocClipBoard;
import es.cls.doc.docref.IDocRef;
import es.cls.img.rendering.tools.DocCache;
import es.cls.pki.PKI;
import es.cls.pki.PKICipherKeyStore;
import es.cls.pki.PKIException;
import es.cls.pki.PKISignUserAPI;
import es.cls.pki.PKISignUserPrivateAPI;
import es.cls.pki.PKISignWebAppCore;
import es.cls.pki.SignInfo;
import es.cls.pki.SignInfoStore;
import es.cls.pki.Signer;
import es.cls.pool.TmpFile;
import es.cls.prf.prfProfileAPI;
import es.cls.services.IHMService;
import es.cls.uri.Cleaner;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.cls.uri.driver.ESPRF;
import es.cls.uri.driver.FILE;
import es.cls.uri.driver.GETDOCS;
import es.cls.uri.driver.LOCAL;
import es.gwt.server.ais.annot.APIAnnot;
import es.gwt.shared.ais.Annotation;
import es.gwt.shared.ais.Document;

/**
 * An API for EverSuite document's revisions
 *
 * <br/>$Revision: 1.145.2.3 $
 * <br/>$Date: 2016/06/30 10:34:12 $
 */
// TODO : TASK#Change methods throws Exception with more explicit exception
public class ESDocRevision {
    
    private static final String GLOBAL_SIGNATURE      = "GLOBAL_SIGNATURE";
    public static final int     VERIFIED_NO_SIGNATURE = 0;
    public static final int     VERIFIED_FALSE        = 1;
    public static final int     VERIFIED_TRUE         = 2;

    private RevisionDataSet rds;
    private boolean         exists;
    private boolean         modified;
    private boolean         loaded;
    private Messages        messages;
    private prfProfileAPI   profileAPI;
    private boolean 	    skip;

    
    public ESDocRevision(String sourceuri) throws Exception {
        this(sourceuri, false);
    }

    public ESDocRevision(String sourceuri, boolean islatest) throws Exception {
        this((GETDOCS) URISolver.resolve(sourceuri), islatest);
    }

    public ESDocRevision(GETDOCS srcURI, boolean islatest) throws Exception {
        DocMap docMap = DocMapFactory.getDocMap(srcURI.getPartDocMap());
        init(docMap, srcURI.getPartElement(), islatest);
    }

    /**
     * @deprecated
     * @param docsDBName
     * @param id
     */
    @Deprecated
    public ESDocRevision(String docsDBName, String id) {
        this(new DocMapCSDOCS(docsDBName), id);
    }

    public ESDocRevision(DocMap docMap, String id) {
        this(docMap, id, false);
    }

    protected ESDocRevision(DocMap docMap, String id, boolean islatest) {
        init(docMap, id, islatest);
    }

    protected ESDocRevision(ESDocRevision revision, String revisionType) throws Exception {
        rds = new RevisionDataSet(revision.getRevisionDataSet(), revisionType);
        init(false, false, false);
    }

    /**
     * To create a new Document revision
     */
    protected ESDocRevision() {
        // Champs à mettre à jour avant et après l'attachement;
        rds = new RevisionDataSet();
        init(false, false, false);
    }

    private ESDocRevision(ESDocRevision revision) throws Exception {
        rds = new RevisionDataSet(revision.getRevisionDataSet());
        init(false, false, false);
    }

    private ESDocRevision(RevisionDataSet rds) throws Exception {
        this.rds = rds;
        init(true, false, true);
    }

    private void init(DocMap docMap, String id, boolean islatest) {
        RevisionDataSetManager manager = RevisionDataSetManagerFactory.getManager(docMap);
        this.rds = new RevisionDataSet(manager, id, islatest);
        init(true, false, false);
    }

    private void init(boolean exists, boolean modified, boolean loaded) {
        this.exists = exists;
        this.modified = modified;
        this.loaded = loaded;
        this.messages = new Messages();
        this.profileAPI = null;
    }

    /**
     * Find all documents attached to a record, filtered by category. For each document only its
     * last
     * revision (the current version) is stored into the returned Vector.
     *
     * @param esRecord
     *            Represent the record owning the documents
     * @param categoryFilter
     *            Category filter for documents
     * @return A Vector of containing the latest revisions of each document
     * @throws Exception
     */
    protected static Vector<ESDocRevision> latestfromRecord(ESDocRecord esRecord, String categoryFilter) throws Exception {
        Vector<ESDocRevision> docRevisions = new Vector<ESDocRevision>();
        RevisionDataSetManager rdsm = RevisionDataSetManagerFactory.getManager(esRecord);
        Vector<RevisionDataSet> rds = rdsm.getLastestRevisions(esRecord, categoryFilter);
        for (int i = 0; i < rds.size(); i++) {
            ESDocRevision docRevision = new ESDocRevision(rds.get(i));
            docRevisions.add(docRevision);
        }
        return docRevisions;
    }

    /**
     * Count all documents attached to this record, filtered by category.
     *
     * @param esRecord
     *            Represent the record owning the documents
     * @param categoryFilter
     *            Category filter for documents
     * @return A Vector of containing the latest revisions of each document
     * @throws Exception
     */
    protected static int getDocsCount(ESDocRecord esRecord, String categoryFilter) throws Exception {
        RevisionDataSetManager rdsm = RevisionDataSetManagerFactory.getManager(esRecord);
        return rdsm.getDocsCount(esRecord, categoryFilter);
    }

    /**
     * Find all revisions of the document represented by its last revision. <br/>
     * Each revision of the
     * document is stored into the returned Vector. The last one passed as argument is not included
     * in the vector.
     *
     * @param latestRevision
     *            The revisions which represents the document
     * @return A Vector containing all revisions
     * @throws Exception
     */
    protected static Vector<ESDocRevision> fromLatest(ESDocRevision latestRevision) throws Exception {
        Vector<ESDocRevision> allRevisions = new Vector<ESDocRevision>();
        
        RevisionDataSetManager rdsm = RevisionDataSetManagerFactory.getManager(latestRevision.getRecord());
        if (!latestRevision.isFirst()) {
            String firstversion = latestRevision.getFirstRevisionID();
            if (firstversion == null)
                firstversion = "";
            Vector<RevisionDataSet> rds = rdsm.fromLatest(firstversion);
            for (int i = 0; i < rds.size(); i++) {
                ESDocRevision docRevision = new ESDocRevision(rds.get(i));
                allRevisions.add(docRevision);
            }
        }
        return allRevisions;
    }

    /**
     * Search all shared revisions. This research is made into all declared data base.
     *
     * @param revision
     *            The revisions which represents the principal document
     * @return A Vector containing all shared revisions
     * @throws Exception
     */
    protected static Vector<ESDocRevision> getSharedRevisions(ESDocRevision revision) throws Exception {
        Vector<ESDocRevision> sharedrevisions = new Vector<ESDocRevision>();

        Vector<RevisionDataSet> revisionsdataSet = RevisionDataSetManagerImpl.getSharedRevisionsDataSet(revision.getFileName(ESDoc.FILENAMETYPE_GETDOCS));
        for (int i = 0; i < revisionsdataSet.size(); i++) {
            RevisionDataSet rds = revisionsdataSet.get(i);
            sharedrevisions.add(new ESDocRevision(rds));
        }

        return sharedrevisions;
    }

    /**
     * Search all shared revisions.
     *
     * This research is made into all declared data base.
     * 
     * @return A Vector containing all shared revisions
     * @throws Exception
     */
    public Vector<ESDocRevision> getSharedRevisions() throws Exception {
        return getSharedRevisions(this);
    }

    /**
     * Search all virtual revisions. This research is made into all declared data base.
     *
     * @param revision
     *            The revisions which represents the principal document
     * @return A Vector containing all virtual revisions
     * @throws Exception
     */
    protected static Vector<ESDocRevision> getVirtualRevisions(ESDocRevision revision) throws Exception {
        Vector<ESDocRevision> virtualRevisions = new Vector<ESDocRevision>();

        Vector<RevisionDataSet> revisionsDataSet = RevisionDataSetManagerImpl.getVirtualRevisionsDataSet(revision.getFileName(ESDoc.FILENAMETYPE_GETDOCS));
        for (int i = 0; i < revisionsDataSet.size(); i++) {
            RevisionDataSet rds = revisionsDataSet.get(i);
            virtualRevisions.add(new ESDocRevision(rds));
        }

        return virtualRevisions;
    }

    private RevisionDataSet getRevisionDataSet() {
        return rds;
    }

    /**
     * Attach the file represented by this DocRevision to a database/table/record. This DocRevision
     * was created by the constructor: ESDocRevision(String uri)
     *
     * @param record
     *            The record to link the file to
     * @throws Exception
     */
    protected void attach(ESDocRecord record, ESDocParams docParams) throws Exception {
        long lBegin = System.currentTimeMillis();
        ESURI uriBAM = null;
        String docref = null;
        ESPRF prfURI = null;
        ESSession session = null;
        try {
            // init trace and triggers objects
            if (docParams.getProfile() != null) {
                prfURI = docParams.getProfile().toURI();
            }
            docref = docParams.getDocumentReference();
            if (docref == null) {
                docref = "";
            }
            else {
                clsStaticData.tra.debug(docref);
            }
            try {
                session = CurrentESSession.get();
            }
            catch (ESException e) {
                session = null;
            }

            if (!isLatest())
                throw new ESException("Can't append revision to a non latest revision", null);
            if (getRecord() != null)
                throw new ESException("This revision is already attached!", null);

            // Attach the record to this, and to _rds.
            // This call must be done before new TriggerDocumentDispatcher() which
            // use _rds.getRecord()
            setRecord(record);
            
            if("CTS_ATTACHMENT".equals(record.getDBTable()))
            skip = true;
            
            if(!skip)
            {
            	TriggerDocumentDispatcher triggerDocument = new TriggerDocumentDispatcher(record.getDBName(),
                        record.getDBTable(),
                        record.getRecordKey(),
                        this);
                triggerDocument.setInsert();
                triggerDocument.setSync(true);
                triggerDocument.setBefore(true);
                triggerDocument.setDocParams(docParams);
                triggerDocument.run();
            }
            

            ESURI resultURI = commonAttachAddRevision(this, false, docParams);
            setDate();

            // It's the only one case where there is no manager, so create one from record
            RevisionDataSetManager manager = RevisionDataSetManagerFactory.getManager(record);
            rds.setManager(manager);

            String uri = record.getUri();
            try {

                // Physical insert into the database
            	//MBA
                insert();

                // An ESURI GETDOCS is virtual, do not set the encryption information to a virtual
                // URI
                uriBAM = getURIGETDOCS();
                long lEnd = System.currentTimeMillis();
                if(!skip)
                {
                	bamTools42013.log42013Application_DocPut(uriBAM,
                            prfURI,
                            record.getUri(),
                            docref,
                            docParams.getRevisionType(),
                            (lEnd - lBegin),
                            messages.toString());

					RecordSigner recordsigner = new RecordSigner(record);
					recordsigner.updateDocSignature(this, (ESDocRevision) null);
                }
                

            }
            catch (Exception t) {
                throw t;
            }

            // gestion des masques AIS
            if (getId() != null) {
                mngDocRef(record, docParams);
            }

            // sign after input; we need doc revision id to insert log in NFZ42013 events
            signRevision(docParams, resultURI);

        }
        catch (Exception e) {
            uriBAM = URISolver.resolve(docParams.getSourceuri());
            if (messages.isEmpty() || !messages.hasError()) {
                messages.addError(e.getMessage(), new String[] {});
            }
            clsStaticData.tra.error( e.getMessage(), e );
            throw e;
        }
        finally {
            if (messages.hasError()) {
                long lEnd = System.currentTimeMillis();
                bamTools42013.log42013Application_DocPutError(uriBAM,
                                                              prfURI,
                                                              record.getUri(),
                                                              docref,
                                                              docParams.getRevisionType(),
                                                              (lEnd - lBegin),
                                                              messages.toString());
            }
            else {
            	if(!skip)
            	{
            		TriggerDocumentDispatcher triggerDocument = new TriggerDocumentDispatcher(
                            record.getDBName(),
                            record.getDBTable(),
                            record.getRecordKey(),
                            this);
                    triggerDocument.setInsert();
                    triggerDocument.setBefore(false);
                    triggerDocument.setSync(true);
                    triggerDocument.setDocParams(docParams);
                    triggerDocument.run();
                    triggerDocument.setSync(false);
                    triggerDocument.setDocParams(null);
                    triggerDocument.start();
            	}
                
            }
        }
    }

    /**
     * Mettre à jour les masques AIS en fonction du service
     *
     * @param record
     *            Enregistrement auquel est associé le fichier
     * @param docParams
     *            Paramètres passés (dans cette méthode, seul "ServiceName" est utilisé)
     */
    protected void mngDocRef(ESDocRecord record, ESDocParams docParams) {
        if (!docParams.getServiceName().equals("")) {
            Class<IDocRef> clsDocRef;
            String sClassName;
            IDocRef objDocRef;
            Vector<String> vectAisUriRef;

            clsDocRef = null;
            objDocRef = null;
            sClassName = "es.cls.doc.docref." + docParams.getServiceName().toLowerCase() + "Ref";

            // Create an instance of this driver
            try {
                clsDocRef = (Class<IDocRef>) Class.forName(sClassName);
            }
            catch (ClassNotFoundException e) {
                clsStaticData.tra.error( e.getMessage(), e );
            }
            try {
                objDocRef = clsDocRef.newInstance();
                String sDocMap;
                sDocMap = getFileName(ESDoc.FILENAMETYPE_GETDOCS);
                objDocRef.initParams(sDocMap, record);
                vectAisUriRef = objDocRef.getUriRefList();
                objDocRef.setMasks(vectAisUriRef);
            }
            catch (Exception e) {
                clsStaticData.tra.error( e.getMessage(), e );
            }
        }
    }

    public ESDocRevision duplicate(ESDocRecord record, ESDocParams docParams) throws Exception {
        boolean localstore = false;
        String docpathToStore = null;

        ESDocRevision drDup = new ESDocRevision(this);
        // Attach this to the record
        drDup.setRecord(record);

        ESURI srcURI = getDocURI();
        String docname = getDocName();

        String desturi = drDup.getDestURIFromProfile(record, docParams);
        if (desturi.length() == 0) {
            desturi = getdestURI(record,
                                 docParams.getShuntGroup(),
                                 docParams.getShuntURI(),
                                 srcURI.toString(),
                                 docParams.getDestpath());
        }

        // If no dest path, try to use the local: ESURI
        if (desturi.length() == 0) {
            boolean uselocale = CoreService.getInstance().getParamBoolValue("DocUseLocalURI", false);
            if (uselocale) {
                // Build a "local:///ESDoc/" uri
                desturi = LOCAL.toDestURI(ESDocAPI.LOCAL_URI_FOR_DOC);
            }
        }

        // If no dest path, use the local storage by building a local path
        if (desturi.length() == 0) {
            DocLocalFileStore dlfs = new DocLocalFileStore(
                    record,
                    docname,
                    drDup.getVersion().toString());
            docpathToStore = dlfs.getDocStorePath();
            desturi = dlfs.getAbsoluteDocPath();
            localstore = true;
            // Only the directory path will be remembered in CSDOCS, as "docpath_to_store";
        }
        else {
            // If a URI is provided, if there is no scheme, enforce file:///
            // If it is a directory path, putURI() will append the src filename "docname"
            // to the dest path uri.
            if (URISolver.getScheme(desturi).length() == 0)
                desturi = es.cls.uri.driver.FILE.toURI(desturi);
            // The complete absolute URI will be remembered in CSDOCS, as resultURI.toString();
        }

        // Pass dynamic information about the record,
        // if one wants to use it to create sub directories or other.
        HashMapES<String, String> driverinfo = new HashMapES<String, String>();
        driverinfo.put(ESURI.DRVINF_RECORDSTRING,
                       new RecordString(
                               record.getDBName(),
                               record.getMainDBTable(),
                               record.getMainRecordKey()).toString());
        // Build ESURI for the destination folder. Let the driver decide if it is a node or
        // an element (folder or file)
        // Also some uri drivers may use the RecordString to modify their path
        ESURI destURI = URISolver.resolve(desturi, driverinfo);
        desturi = destURI.toString();

        // Eventually encrypt the srcURI. If encrypted, the attribute ATTR_ENCRYPT_INFO has a value
        // not empty
        StringBuffer encryption = new StringBuffer();
        ESURI tmpUri = encrypt(srcURI, encryption);
        // Store the file to the dest path
        ESURI resultURI = destURI.putURI(tmpUri);
        resultURI.setAttribute(ESURI.ATTR_ENCRYPT_INFO, encryption.toString());

        // The path to remember depends on the store way:
        // if it is a relative local path, store it instead of the returned result path.
        if (localstore == false) {
            docpathToStore = resultURI.toString();
        }

        drDup.setFileInfo(docpathToStore,
                          docname,
                          resultURI.getAttribute(ESURI.ATTR_FILESIZE, "0"),
                          null,
                          resultURI.getAttribute(ESURI.ATTR_ENCRYPT_INFO, null));

        // ------- Necessite l'instance initialisée

        // Physical insert into the database

        String uri = record.getUri();
        try (AtomicExecution mono = AtomicExecution.monoJVM(GLOBAL_SIGNATURE, uri, "");
                AtomicExecution multi = AtomicExecution.multiJVM(GLOBAL_SIGNATURE, uri, "")) {

            // Physical insert into the database
            drDup.insert();

            RecordSigner recordsigner = new RecordSigner(record);
            recordsigner.updateDocSignature(drDup, (ESDocRevision) null);
        }
        catch (Exception t) {
            throw t;
        }

        if (docParams.getSignAction()) {
            drDup.addWebAppSignature();
        }

        // gestion des masques AIS
        if (drDup.getId() != null) {
            drDup.mngDocRef(drDup.getRecord(), docParams);
        }

        return drDup;
    }

    /**
     * Change document description
     *
     * @param sNewDescription
     *            Description content
     * @throws Exception
     */
    protected void setDescription(/*String lockId, */String sNewDescription) throws Exception {
        checkDoc();
        // verifyRevisionStatusBeforeUpdate(lockId);
        Hashtable<String, String> metadata = rds.getMetadata();
        metadata.put(ESDoc.METADATA_DESCRIPTION, sNewDescription);
        modified = true;
        updateRevision();
    }

    /**
     * Create a new revision for this existing document
     *
     * @return Revision
     * @throws Exception
     */
    protected ESDocRevision addRevision(String lockId, ESDocParams docParams) throws Exception {
        ESDocRevision newRevision = null;

        long lBegin = System.currentTimeMillis();
        ESURI uriBAM = null;
        ESPRF prfURI = null;
        ESSession session = null;
        ESDocRecord record = null;
        ESURI newURI = null;
        try {
            // init trace and triggers objects
            if (docParams.getProfile() != null) {
                prfURI = docParams.getProfile().toURI();
            }
            try {
                session = CurrentESSession.get();
            }
            catch (ESException e) {
                session = null;
            }
            String messageBAM = null;
            String transform = docParams.getTransform();
            if (transform != null && transform.length() > 0) {
                messageBAM += transform;
            }
            String convert = docParams.getConversionType();
            if (convert != null && convert.length() > 0) {
                messageBAM += "-" + convert;
            }

            record = this.getRecord();
            TriggerDocumentDispatcher triggerDocument = new TriggerDocumentDispatcher(
                    record.getDBName(),
                    record.getDBTable(),
                    record.getRecordKey(),
                    this);
            triggerDocument.setUpdate();
            triggerDocument.setSync(true);
            triggerDocument.setBefore(true);
            triggerDocument.setDocParams(docParams);
            triggerDocument.run();

            verifyRevisionStatusBeforeUpdate(lockId);

            String revisionType = getAutoRevisionType(docParams);

            if (revisionType.equals(ESDocParams.REVISION_TYPE_REPLACE)) {
                replaceRevision(lockId, docParams);
                newRevision = this;
            }
            else if (revisionType.equals(ESDocParams.REVISION_TYPE_MOVE)) {
                transferRevision(lockId, docParams);
                newRevision = this;
            }
            else {
                newRevision = new ESDocRevision(this, revisionType);

                ESURI resultURI = commonAttachAddRevision(newRevision, false, docParams);

                // Physical insert into the database
                newRevision.insert();
                // gestion des masques AIS
                if (newRevision.getId() != null) {
                    newRevision.mngDocRef(newRevision.getRecord(), docParams);
                    newURI = URISolver.resolve(GETDOCS.toURI(rds.getManager().getDocMap(), newRevision.getId()));
                }

                // the old revision is not latest!
                setLatest(false);
                // unlock the previous revision
                prvUnlock();

                String uri = record.getUri();
                try (AtomicExecution mono = AtomicExecution.monoJVM(GLOBAL_SIGNATURE, uri, "");
                        AtomicExecution multi = AtomicExecution.multiJVM(GLOBAL_SIGNATURE, uri, "")) {
                    // physical update
                    updateRevision();

                    // An ESURI GETDOCS is virtual, do not set the encryption information to a
                    // virtual URI
                    uriBAM = URISolver.resolve(GETDOCS.toURI(rds.getManager().getDocMap(), getId()));
                    long lEnd = System.currentTimeMillis();
                    bamTools42013.log42013Application_DocModify(uriBAM,
                                                                (newURI != null) ? newURI.toString() : null,
                                                                prfURI,
                                                                docParams.getRevisionType(),
                                                                (lEnd - lBegin),
                                                                messageBAM);

                    RecordSigner recordsigner = new RecordSigner(record);
                    recordsigner.updateDocSignature(newRevision, this);
                }
                catch (Exception t) {
                    throw t;
                }

                newRevision.signRevision(docParams, resultURI);
            }
        }
        catch (Exception e) {
            uriBAM = URISolver.resolve(docParams.getSourceuri());
            if (messages.isEmpty() || !messages.hasError()) {
                messages.addError(e.getMessage(), new String[] {});
            }
            throw e;
        }
        finally {
            if (messages.hasError()) {
                long lEnd = System.currentTimeMillis();
                bamTools42013.log42013Application_DocModifyError(uriBAM,
                                                                 this.getFileName(ESDoc.FILENAMETYPE_GETDOCS),
                                                                 prfURI,
                                                                 docParams.getRevisionType(),
                                                                 (lEnd - lBegin),
                                                                 messages.toString());
            }
            else {
                TriggerDocumentDispatcher triggerDocumentafter = new TriggerDocumentDispatcher(
                        this.getRecord().getDBName(),
                        this.getRecord().getDBTable(),
                        this.getRecord().getRecordKey(),
                        newRevision);
                triggerDocumentafter.setUpdate();
                triggerDocumentafter.setBefore(false);
                triggerDocumentafter.setSync(true);
                triggerDocumentafter.setDocParams(docParams);
                triggerDocumentafter.run();
                triggerDocumentafter.setSync(false);
                triggerDocumentafter.setDocParams(null);
                triggerDocumentafter.start();
            }
        }
        
        return newRevision;
    }

    private String getAutoRevisionType(ESDocParams docParams) {
        String revisionType = docParams.getRevisionType();
        if (revisionType.equals(ESDocParams.REVISION_TYPE_AUTO)) {
            try {
                DocRevisionTypeSetter drts = DocRevisionTypeSetterFactory.newInstance(
                                                      getRecord().getTableDesc(), 
                                                      new File(docParams.getSourceuri())
                                                      );
                revisionType = drts.getRevisionType();
            }
            catch (Exception e) {
                clsStaticData.tra.error(e.getMessage(), e);
            }
        }
        if (revisionType == null || (!revisionType.equals(ESDocParams.REVISION_TYPE_MIN) && !revisionType.equals(ESDocParams.REVISION_TYPE_MDF) && !revisionType.equals(ESDocParams.REVISION_TYPE_MAJ) && !revisionType.equals(ESDocParams.REVISION_TYPE_MOVE) && !revisionType.equals(ESDocParams.REVISION_TYPE_REPLACE))) {
            revisionType = ESDocParams.REVISION_TYPE_MIN;
        }
        return revisionType;
    }

    /**
     * Replace a revision by this existing document checking NFZ42013.
     * 
     * @throws Exception
     */
    protected void replaceRevision(String lockId, ESDocParams docParams) throws Exception {
        if (CoreService.getInstance().isNFZ42013()) {
            throw new ESException( CoreService.getInstance().getMessage("CannotReplaceDocNFZ42013").getText(), null);
        }
        if (getAnnotsCount() > 0) {
            throw new ESException( CoreService.getInstance().getMessage("CannotReplaceAnnotatedContent").getText(), null);
        }
        else {
            // Must delete the old file after replace is done

            // The path of the doc to delete after replaced
            ESURI docuri = getDocURI();

            // Examine if the old doc may be deleted after replaced
            Vector<ESDocRevision> sharedrevisions = getSharedRevisions(this);
            if (sharedrevisions != null && !sharedrevisions.isEmpty()) {
                // Other docpaths have GETDOCS: uris pointing to this one, so do not replace their
                // content too
                throw new ESException( "ThisDocCannotBeReplacedBecauseOtherDocsPointToIt", new String[] { getFileName(ESDoc.FILENAMETYPE_GETDOCS) });
            }
            else {
                Vector<ESDocRevision> virtualsRevision = getVirtualRevisions(this);
                if (virtualsRevision != null && !virtualsRevision.isEmpty()) {
                    // Other docpaths have TRANS: uris containing GETDOCS: uris pointing to this
                    // one, so do not replace their content too
                    throw new ESException( "ThisDocCannotBeReplacedBecauseOtherDocsPointToIt", new String[] { getFileName(ESDoc.FILENAMETYPE_GETDOCS) });
                }
            }
            // The document may be replaced

            // Replace it with new uri
            overwriteRevision(lockId, docParams);

            // Delete old uri content
            if (docuri instanceof GETDOCS) {
                // This is a shared mapping, so examine if this is the last share
                // so that the original mapping might be deleted
                deleteOriginalIfLastShared((GETDOCS) docuri);
            }
            else {
                // Delete the stored file
                docuri.delete();
                clsStaticData.tra.debug("ESDocRevision.replaceRevision() deleted old uri " + docuri.toString());
            }
        }
    }

    /**
     * Replace a revision by this existing document (moving storage).
     * 
     * @throws Exception
     */
    protected void transferRevision(String lockId, ESDocParams docParams) throws Exception {
        verifyRevisionStatusBeforeUpdate(lockId);
        String sipath = getSignInfoStorePath();
        // Update database
        ESURI resultURI = commonAttachAddRevision(this, true, docParams);
        clsStaticData.tra.debug("transferRevision : " + resultURI.toString());
        // unlock the previous revision
        prvUnlock();

        ESDocRecord record = getRecord();
        String uri = record.getUri();
        try (AtomicExecution mono = AtomicExecution.monoJVM(GLOBAL_SIGNATURE, uri, "");
                AtomicExecution multi = AtomicExecution.multiJVM(GLOBAL_SIGNATURE, uri, "")) {

            // Physical insert into the database
            updateRevision();

            signRevision(docParams, resultURI);

            RecordSigner recordsigner = new RecordSigner(record);
            recordsigner.updateDocSignature(this, sipath);
        }
        catch (Exception t) {
            throw t;
        }
        purgeCache();
    }

    /**
     * Replace a revision by this existing document.
     * 
     * @throws Exception
     */
    protected void overwriteRevision(String lockId, ESDocParams docParams) throws Exception {
        verifyRevisionStatusBeforeUpdate(lockId);
        String sipath = getSignInfoStorePath();
        // Update database
        ESURI resultURI = commonAttachAddRevision(this, true, docParams);

        // unlock the previous revision
        prvUnlock();

        ESDocRecord record = getRecord();
        String uri = record.getUri();
        try (AtomicExecution mono = AtomicExecution.monoJVM(GLOBAL_SIGNATURE, uri, "");
                AtomicExecution multi = AtomicExecution.multiJVM(GLOBAL_SIGNATURE, uri, "")) {

            // Physical insert into the database
            updateRevision();

            signRevision(docParams, resultURI);

            RecordSigner recordsigner = new RecordSigner(record);
            recordsigner.updateDocSignature(this, sipath);
        }
        catch (Exception t) {
            throw t;
        }
        purgeCache();
    }

    private void purgeCache() throws Exception {
        // Update AIS cache
        DocMap dm = getDocMap();
        AisService service = (AisService) clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS);
        AisCache cache = service.getAisCache();
        cache.purgeAllCache(GETDOCS.toURI(dm, getId()));

        Vector<ESDocRevision> revisions = getSharedRevisions(this);
        revisions.addAll(getVirtualRevisions(this));

        for (int i = 0; i < revisions.size(); i++) {
            ESDocRevision revision = revisions.get(i);
            revision.purgeCache();
        }
    }

    protected DocMap getDocMap() throws Exception {
        return DocMapFactory.getDocMap(getRecord());
    }

    private static ESURI convert(ESDocParams docParams, ESURI srcURI) throws Exception {
        ESURI convertURI = null;
        String conversionType = docParams.getConversionType();
        if (conversionType != null && conversionType.length() > 0) {
            // Conversion initialistaion
            dcsService service = (dcsService) clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_DCS);
            dcsParams dcsparams = new dcsParams();
            dcsparams.setConnectString(service.getParamValue(dcsParams.CSPARAM_DCS_CONNECT_OPENOFFICE, ""));
            dcsparams.setConverter(conversionType);

            dcsparams.setOfficeType(FilenameUtils.getExtension(srcURI.getFileObject().getPath()));

            dcsparams.setLocation(srcURI.getFileObject().getPath());

            dcsparams.setGhostScriptPath(service.getParamValue(dcsParams.CSPARAM_DCS_GHOSTSCRIPT_PATH, ""));
            dcsparams.setGhostScriptCmd(service.getParamValue(dcsParams.CSPARAM_DCS_GHOSTSCRIPT_CMD, ""));
            dcsparams.setGhostScriptCmdLinearize(service.getParamValue(dcsParams.CSPARAM_DCS_GHOSTSCRIPT_CMDLINEARIZE, ""));

            // Convertion processing
            dcsConvertResult result = Converter.proccesConvert(dcsparams);
            if (result.getStatus() == 0) {
                // srcURI changed to the convertion folder
                convertURI = URISolver.resolve(result.getFilePath());
            }
            else {
                throw new Exception("Conversion failed");
            }
        }
        return convertURI;
    }

    private static ESURI transform(ESDocParams docParams, ESURI srcURI) throws Exception {
        ESURI transformURI = null;

        String transform = docParams.getTransform();
        if (transform != null && transform.length() > 0) {
            String localfile = srcURI.obtainFile();
            String fname = srcURI.getFileObject().getName().toUpperCase();
            File resultfile = null;
            try {
                if (fname.endsWith(".PDF")) {
                    resultfile = aisPDFToolbox.transform(new File(localfile), transform);
                }
                else if (fname.endsWith(".TIF") || fname.endsWith(".TIFF")) {
                    resultfile = tifftools.transform(new File(localfile), transform);
                }
                else {
                    clsStaticData.tra.info("Unsupported Transformation (" + transform + " for URI : " + srcURI);
                }
            }
            catch (Exception e) {
                if (resultfile != null) {
                    resultfile.delete();
                }
                throw new Exception( "ErrorDuringFileTransformation " + srcURI + "  " + transform, e);
            }

            transformURI = URISolver.resolve(resultfile.getCanonicalPath());
        }
        return transformURI;
    }

    private static ESURI commonAttachAddRevision(ESDocRevision docrev,
                                                 boolean replacemode,
                                                 ESDocParams docParams) throws Exception {
        boolean localstore = false;
        String docpathToStore = null;

        // Add necessary metadata
        String user = docParams.getMetadata().getString( ESDoc.METADATA_CREUSER );
        if (user == null || user.length() == 0) {
            docParams.getMetadata().put( ESDoc.METADATA_CREUSER, CurrentESSession.getUserCode() );
        }
        
        String docpathname = docParams.getSourceuri();
        // Build ESURI for the source file
        
        //MBA to be checked
        ESURI srcURI = URISolver.resolve(docpathname);
        if (!(srcURI.getFileObject().length() > 0)) {
            throw new ESException("EmptyFile", new String[] { srcURI.getFileObject().getPath() });
        }
        // Get initial docname before srcURI change
        String initialDocName = srcURI.getAttribute(ESURI.ATTR_DOCNAME, "");

        // If signed with applet the signature was computed client side. Verifying allows to validate the
        //  certificate and to verify that the content did not change.
        SignInfo sentSigninfo = docParams.getSignInfo();
        if (sentSigninfo != null) {
            PublicKey publickey = sentSigninfo.validateCertificate();
            sentSigninfo.verifySignature(docpathname, publickey);
        }

        ESDocRecord docrec = docrev.getRecord();
        if (docrec == null)
            throw new ESException("There is no record attached to the ESDocRevision", null);
        // Conversion
        ESURI convertURI = convert(docParams, srcURI);
        if (convertURI != null) {
            initialDocName = getConversionDocName(initialDocName, convertURI);
            srcURI = convertURI;
        }

        ESURI transformURI = transform(docParams, srcURI);
        if (transformURI != null) {
            srcURI = transformURI;
        }

        String docname = getCustomDocName(initialDocName, docParams);
        // Check authorized extensions
        checkAuthorizedExtensions(docrev, docname);

        // Force a destination path ?
        // Normaly the desturi would be empty or a destination uri (directory type).
        // But it can be also a file type uri.
        String desturi = docParams.getDestURI();
        if (desturi == null || desturi.length() == 0) {
            // If no dest provided, then get destination path from Profile
            desturi = docrev.getDestURIFromProfile(docrev.getRecord(), docParams);
            if (desturi.length() == 0) {
                // Get an automatic destination path via CSDOCSHUNT
                // A DocPath remembered which is not prefixed with a URI scheme "xxx:"  will be read
                //  from the local storage, eventually into DocJAIPrefix.
                // So if getdestURI() returns a no empty path, it must be prefixed with a URI scheme.
                desturi = getdestURI(docrev.getRecord(),
                                     docParams.getShuntGroup(),
                                     docParams.getShuntURI(),
                                     docParams.getSourceuri(),
                                     docParams.getDestpath());
            }
        }

        // Avoid duplicates, returns an already stored uri having the same content
        ESURI sharedURI = getSharedURI(docParams, srcURI, desturi);
        if (sharedURI != null) {
            srcURI = sharedURI;
        }

        // How must be attached the uri: either store the content, either just add the uri
        boolean doStoreContent = true;
        if (srcURI.toString().equals( desturi.toString() )) {
            // Either the passed source and dest are the same, either a doubloon was found and is already stored. 
            // So add just the uri without copying the content, to not overwrite it by itself.
            doStoreContent = false;
        }
        else if (srcURI.attachContentOrURI() == false) {
            // Add just the uri, because the content cannot be copied
            doStoreContent = false;
        }
        
        ESURI resultURI;
        if (doStoreContent) {

            // If no dest path, try to use the "local:" ESURI
            if (desturi.length() == 0) {
                boolean useLocale = CoreService.getInstance().getParamBoolValue("DocUseLocalURI", false);
                if (useLocale) {
                    // Build a "local:///ESDoc/" uri
                    desturi = LOCAL.toDestURI(ESDocAPI.LOCAL_URI_FOR_DOC);
                }
            }

            // If no path, use the local storage by building a local path
            if (desturi.length() == 0) {
                DocLocalFileStore dlfs = new DocLocalFileStore(
                                                        docrec,
                                                        docname,
                                                        docrev.getVersion().toString());
                docpathToStore = dlfs.getDocStorePath();
                desturi = dlfs.getAbsoluteDocPath();
                localstore = true;
                // Only the directory path will be remembered in CSDOCS, as "docpath_to_store";
            }
            else {
                // If a URI is provided, if there is no scheme, enforce file:///
                // If it is a directory path, putURI() will append the src filename "docname"
                // to the dest path uri.
                if (URISolver.getScheme(desturi).length() == 0)
                    desturi = es.cls.uri.driver.FILE.toURI(desturi);
                // The complete absolute URI will be remembered in CSDOCS, as resultURI.toString();
            }

            // Pass dynamic information about the record,
            // if one wants to use it to create sub directories or other.
            HashMapES<String, String> driverinfo = new HashMapES<String, String>();
            driverinfo.put(ESURI.DRVINF_RECORDSTRING, new RecordString(
                                                               docrec.getDBName(),
                                                               docrec.getMainDBTable(),
                                                               docrec.getMainRecordKey()).toString());
            // Build ESURI for the destination folder. Let the driver decide if it is a node or
            // an element (folder or file)
            // Also some uri drivers may use the RecordString to modify their path
            ESURI destURI = URISolver.resolve(desturi, driverinfo);
            desturi = destURI.toString();

            // Copy the source metadata for the ESURI driver, like docname, etc.
            HashMapES<String, String> srcMd = docParams.getMetadata();
            HashMapES<String, String> destmd = new HashMapES<String, String>();
            
            String val;
            if ((val = srcMd.getString(ESDoc.METADATA_DESCRIPTION)) != null && val.length() > 0) {
                destmd.put(ESURI.MD_COMMENT, val);
            }
            if ((val = srcMd.getString(ESDoc.METADATA_DOCNAME)) != null && val.length() > 0) {
                destmd.put(ESURI.MD_DOCNAME, val);
            }
            if ((val = srcMd.getString(ESDoc.METADATA_CREUSER)) != null && val.length() > 0) {
                destmd.put(ESURI.MD_ACTORINFO, "EsDocRevision usercode=" + val + ", " + ESDB.toURI(docrev.getRecord()));
            }

            // Eventually encrypt the srcURI. If encrypted, the attribute ATTR_ENCRYPT_INFO has
            // a value not empty
            StringBuffer encryption = new StringBuffer();
            ESURI tmpUri = encrypt(srcURI, encryption);
            // Store the file to the dest path
            resultURI = destURI.putURI(tmpUri, destmd);
            resultURI.setAttribute(ESURI.ATTR_ENCRYPT_INFO, encryption.toString());

            // If parameter, verify that the input and stored are the same
            String paramverify = clsStaticData.getCoreParamString(clsStaticData.SDPARAM_CORE_VERIFYDOCAFTERPUT, "false");
            verifyStoredContentWithDigest(paramverify, srcURI, resultURI);

            // The path to remember depends on the store way:
            // if it is a relative local path, store it instead of the returned result path.
            if (localstore == false) {
                docpathToStore = resultURI.toString();
            }
        }
        else {
            // There is no resultURI (no write process)
            resultURI = srcURI;
            if (srcURI instanceof GETDOCS) {
                // Keep only a single indirection, to make the shared uri handling to work properly
                String docpath = srcURI.toString();
                do {
                    String getdocs = docpath;
                    ESDoc doc = new ESDoc( getdocs );
                    docpath = doc.getLatestRevision().getDocPath();
                    if (! docpath.toLowerCase().startsWith( "getdocs:" )) {
                        resultURI = URISolver.resolve( getdocs );
                        break;
                    }
                } while (true);
            }
            docpathToStore = resultURI.toString();
}

        // Update the revision with the URI resulting from the storage operation
        // Keep the original docname, since the resultURI can be a number, coded, etc..
        if (replacemode) {
            // clear URI Cache
            URISolver.clearUriCache();
            // Delete previous signatures for the document because content has changed and verify would fail
            docrev.deleteSignatures(true);
            // Replace the old file with the new one
            docrev.replaceFileInfo(docpathToStore,
                                   docname,
                                   resultURI.getAttribute(ESURI.ATTR_FILESIZE, "0"),
                                   null,
                                   resultURI.getAttribute(ESURI.ATTR_ENCRYPT_INFO, null));
        }
        else {
            docrev.setFileInfo(docpathToStore,
                               docname,
                               resultURI.getAttribute(ESURI.ATTR_FILESIZE, "0"),
                               null,
                               resultURI.getAttribute(ESURI.ATTR_ENCRYPT_INFO, null));
        }

        docrev.setMetaData(docParams.getMetadata());
        docrev.setCategories(docParams.getCategories());

        return resultURI;
    }

    private void signRevision(ESDocParams docParams, ESURI srcURI) throws Exception {

        //--- Store a signature computed with client side applet (old way)
        
        // SignInfo is verified in commonAttach
        SignInfo sentSigninfo = docParams.getSignInfo();
        // Record the signature received
        if (sentSigninfo != null) {
            addSentSignature(sentSigninfo);
        }

        //--- User's signature is computed on the server with the user's private key previously stored in ES-PKI keystore "UserPrivate" (new way)
        
        String signid = docParams.getSignId();
        if (signid != null) {
            addUserPrivateSignature( signid );
        }
        
        //--- Signature by WebApp, to ensure that the document content will not be changed
        
        // This signature is effective only if the source URI content is saved
        if (srcURI.canWrite() && (docParams.getSignAction() || !docParams.isDuplicationAction())) {
            addWebAppSignature();
        }
    }

    /**
     * Encrypt the URI file.<br/>
     * Do not set the ESURI.ATTR_ENCRYPT_INFO attribute to be able to store the file encrypted.<br/>
     * If attribute is set, the contents of the ESURI would be decrypted before to be stored.<br/>
     * 
     * @param uri
     *            The ESURI to encrypt
     * @param encryptionResult
     *            Result: encryption info
     * @return The esuri with the encrypted file
     * @throws Exception
     */
    private static ESURI encrypt(ESURI uri, StringBuffer encryptionResult) throws Exception {
        ESURI ret = null;

        IHMService service = (IHMService) clsStaticData.getService(serviceList.STR_IHM);
        String encryptinfo = service.getEncryptionDeposit();
        if (encryptinfo != null && encryptinfo.length() > 0 && uri.canWrite()) {

            PKICipherKeyStore cks = new PKICipherKeyStore(encryptinfo);

            TmpFile tmp = null;
            InputStream in = null;
            OutputStream out = null;

            try {
                // Get input stream
                in = uri.getStream();

                // Get output stream
                String originefilename = uri.getAttribute(ESURI.ATTR_DOCNAME, "");
                String filename = originefilename;
                int idx = originefilename.lastIndexOf(".");
                String ext = ".tmp";
                if (idx > 0) {
                    ext = originefilename.substring(idx);
                    filename = originefilename.substring(0, idx);
                }
                tmp = TmpFile.createNew(filename, ext, true);
                out = new FileOutputStream(tmp.getFileObject());

                // Encrypt
                cks.encrypt(in, out);
                encryptionResult.append(encryptinfo);

                ret = URISolver.resolve(tmp.getFileObject().getPath());
                ret.setAttribute(ESURI.ATTR_DOCNAME, originefilename);
                // Do NOT set the encryption attribute, because it will be decrypted before stored
                // ret.setAttribute( ESURI.ATTR_ENCRYPT_INFO, encryptinfo );

                TmpFile.dispose(tmp);
            }
            catch (Exception e) {
                if (tmp != null) {
                    tmp.delete();
                }
                clsStaticData.tra.error( e.getMessage(), e );
                throw e;
            }
            finally {
                Cleaner.close( out );
                Cleaner.close( in );
            }
        }
        else {
            ret = uri;
        }

        return ret;
    }

    /**
     * Check if the uploaded document already exist in EverSuite and return it's GETDOCS if Found.
     *
     * @param docParams
     *            ESDocParams
     * @param srcURI
     *            srcURI
     * @return ESURI GETDOCS if Exist in CSDOCS, else return null
     */
    private static ESURI getSharedURI(ESDocParams docParams, ESURI srcURI, String desturi) {
        ESURI result = null;

        if (!docParams.isDuplicationAction()) {
            try {
                byte[] signature = PKISignWebAppCore.sign(srcURI);
                SignInfoStore sigstore = SignInfoStore.getInstance();
                int[] keys = sigstore.retreiveSignature(signature);
                // retrieve all uri from this signature

                String destScheme = "";
                if (docParams.isVerifyScheme()) {
                    destScheme = URISolver.getScheme(desturi);
                }

                for (int i = 0; i < keys.length; i++) {

                    SignInfo signInfo = sigstore.retreiveSignature(keys[i]);
                    String[] uris = sigstore.getSignedURIs(signInfo);
                    for (int j = 0; j < uris.length; j++) {

                        String uri = uris[j]; // soit relatif, soit oss:, soit.....
                        boolean found = true;
                        String scheme = URISolver.getScheme(uri);

                        if (docParams.isVerifyScheme()) {
                            if (!destScheme.equals(scheme)) {
                                found = false;
                            }
                        }

                        if (found) {
                            Vector<RevisionDataSet> rdslist = null;

                            if (scheme.length() == 0) {
                                rdslist = RevisionDataSetManagerImpl.getRevisionsDatasetFromFullPath(uri);
                            }
                            else {
                                rdslist = RevisionDataSetManagerImpl.getRevisionsDatasetFromDocPath(uri);
                            }

                            if (rdslist != null && rdslist.size() > 0) {
                                RevisionDataSet rds = rdslist.get(0);

                                result = URISolver.resolve(GETDOCS.toURI(rds.getManager().getDocMap(), rds.getId()));
                                result.setAttribute(ESURI.ATTR_FILESIZE, Long.toString(rds.getFileInfo().getFileSize()));
                                // An ESURI GETDOCS is virtual, do not set the encryption information to a virtual URI
                            }
                        }
                    }
                }
            }
            catch (Exception e) {
                clsStaticData.tra.error( e.getMessage(), e );
            }
        }

        return result;
    }

    /**
     * Get Dest URI from Object Profile.
     *
     * @param record
     *            ESDOCRecord instance
     * @param docParams
     *            ESDocParams to get information and to update
     * @return Dest URI from Object Profile
     */
    private String getDestURIFromProfile(ESDocRecord record, ESDocParams docParams) {
        String sReturn = "";

        if(!skip)
        {
        	 // Use Profile Storage
            prfProfileAPI profileApi = getProfile(record, docParams);
            if (profileApi != null) {
                sReturn = profileApi.profile().getDocStoreURI();
            }
        }
       

        return sReturn;
    }

    /**
     * Deduce the profile of a document from params or record information.
     * 
     * @return Profile API instance
     */
    public prfProfileAPI getProfile() {
        prfProfileAPI result = null;

        try {
            result = getProfile(getRecord(), null);
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
        }

        return result;
    }

    /**
     * Deduce the profile of a document from params or record information.
     * 
     * @param record
     *            ESDOCRecord instance
     * @param docparams
     *            ESDocParams to get information and to update
     * @return Profile API instance
     */
    public prfProfileAPI getProfile(ESDocRecord record, ESDocParams docparams) {
        prfProfileAPI result;

        result = profileAPI;
        if (result == null) {

            if (docparams != null) {
                result = docparams.getProfile();
            }

            if (result == null && record != null) {

                result = record.getProfile();
                if (result == null) {
                    try {
                        result = prfProfileAPI.getInstanceFromObject( null, record.getTableDesc(), record.getRecordKey() );
                    }
                    catch (Exception e) {
                        clsStaticData.tra.error( e.getMessage(), e );
                    }
                }

                if (result != null && docparams != null) {
                    docparams.setProfile(result); // for future used
                }
            }

            if (result != null) {
                profileAPI = result; // Cache to avoid overhead
            }
        }

        return result;
    }

    public String getSignInfoStorePath() throws Exception {
        String docpath = getDocPath();

        ESURI esuri = URISolver.resolve(docpath);
        if (esuri instanceof FILE) {
            DocLocalFileStore dlfs = new DocLocalFileStore(
                    getRevisionDataSet().getFileInfo().getDocPath(),
                    getDocName(),
                    getVersion().toString(),
                    null,
                    null);
            docpath = dlfs.getRelativeStoreLocalPath();
        }

        return docpath;
    }

    protected void addSentSignature(SignInfo sentSigninfo) throws Exception {
        long lBegin = System.currentTimeMillis();
        String siPath = getSignInfoStorePath();

        sentSigninfo.setURI(siPath);

        // Quand "LOCALSTORE.java" sera finie : docURI.addSignature( null, signinfo_tostore );

        // Get the system store
        SignInfoStore sigstore = SignInfoStore.getInstance();
        // Store the SignInfo into the database, associated with the document URI
        sigstore.store(siPath, sentSigninfo);

        long lEnd = System.currentTimeMillis();

        byte[] signature = sentSigninfo.getSignature();
        Base64String b64sig = new Base64String(signature);

        bamTools42013.log42013Application_DocSign( getURIGETDOCS(), sentSigninfo.getSigner().getAlias(), sentSigninfo.getAlgorythm(), b64sig.toString(), (lEnd - lBegin) );
    }

    protected void addUserSignature() throws Exception {
        long lBegin = System.currentTimeMillis();
        ESURI docURI = getDocURI();
        String sipath = getSignInfoStorePath();

        byte[] signature = null;
        // Sign a document
        signature = PKISignUserAPI.sign( docURI );
        // Create a SignInfo to hold information needed to revalidate later
        SignInfo signinfoTostore = new SignInfo( CurrentESSession.getUserCode(), sipath, signature, PKI.STORE_USERS, null, new Date() );

        // Get the system store
        SignInfoStore sigstore = SignInfoStore.getInstance();
        // Store the SignInfo into the database, associated with the document URI
        sigstore.store( sipath, signinfoTostore );
        long lEnd = System.currentTimeMillis();

        Base64String b64sig = new Base64String( signature );
        bamTools42013.log42013Application_DocSign( getURIGETDOCS(), signinfoTostore.getSigner().getAlias(), signinfoTostore.getAlgorythm(), b64sig.toString(), (lEnd - lBegin) );
    }

    protected void addUserPrivateSignature( String signid ) throws Exception {
        long lBegin = System.currentTimeMillis();
        ESURI docURI = getDocURI();
        String sipath = getSignInfoStorePath();

        byte[] signature = null;
        // Sign a document
        String password = (String) (new PassTransforms( "S2B.Hex;AES.0;B2S.Base64" )).applyTo( signid );
        signature = PKISignUserPrivateAPI.sign( docURI, password.toCharArray() );
        // Create a SignInfo to hold information needed to revalidate later
        SignInfo signinfoTostore = new SignInfo( CurrentESSession.getUserCode(), sipath, signature, PKI.STORE_USERPRIVATE, null, new Date() );

        // Get the system store
        SignInfoStore sigstore = SignInfoStore.getInstance();
        // Store the SignInfo into the database, associated with the document URI
        sigstore.store( sipath, signinfoTostore );
        long lEnd = System.currentTimeMillis();

        Base64String b64sig = new Base64String( signature );
        bamTools42013.log42013Application_DocSign( getURIGETDOCS(), signinfoTostore.getSigner().getAlias(), signinfoTostore.getAlgorythm(), b64sig.toString(), (lEnd - lBegin) );
    }

    private void addWebAppSignature() throws Exception {
        long lBegin = System.currentTimeMillis();

        String sipath = getSignInfoStorePath();

        // Sign a document
        byte[] signature = buildWebAppSignature();

        // Get the Certificate of the webapp
        Certificate[] chain = PKISignWebAppCore.getCertificationChain();
        // Create a SignInfo to hold information needed to revalidate later
        SignInfo signinfoTostore = new SignInfo( PKISignWebAppCore.ALIAS_WEBAPP, sipath, signature, chain, null, new Date() );

        // Get the system store
        SignInfoStore sigstore = SignInfoStore.getInstance();
        // Store the SignInfo into the database, associated with the document URI
        sigstore.store(sipath, signinfoTostore);
        long lEnd = System.currentTimeMillis();

        Base64String b64sig = new Base64String(signature);
        bamTools42013.log42013Application_DocSign( getURIGETDOCS(), signinfoTostore.getSigner().getAlias(), signinfoTostore.getAlgorythm(), b64sig.toString(), (lEnd - lBegin) );
    }

    private void deleteSignatures(boolean replacemode) throws Exception {
        deleteSignatures(hasShared(), replacemode);
    }

    private void deleteSignatures(boolean hasShared, boolean replacemode) throws Exception {
        if (!hasShared && !isReference()) {
            // Get the system store
            SignInfoStore sigstore = SignInfoStore.getInstance();
            // Delete all signature which signed this uri either directly or indirectly
            sigstore.deleteSignatures(getSignInfoStorePath());

            // delete all signature which signed this uri from CSPKIMAPPING
            OriginalSigMapping.deleteMappingFromUri(GETDOCS.toURI(getDocMap(), getId()));
        }
        if (!replacemode) {
            ESDocRecord record = getRecord();
            String uri = record.getUri();
            try (AtomicExecution mono = AtomicExecution.monoJVM(GLOBAL_SIGNATURE, uri, "");
                    AtomicExecution multi = AtomicExecution.multiJVM(GLOBAL_SIGNATURE, uri, "")) {

                RecordSigner recordsigner = new RecordSigner(getRecord());
                recordsigner.deleteDocSignature(this);
            }
            catch (Exception t) {
                throw t;
            }
        }
    }

    private static String getConversionDocName(String initialDocName, ESURI srcURI) {
        String docname = initialDocName;
        String srcURIFileName = srcURI.getAttribute(ESURI.ATTR_DOCNAME, "");
        int idx = docname.lastIndexOf(".");
        String initialDocNameWithoutExt = initialDocName.substring(0, idx);

        idx = srcURIFileName.lastIndexOf(".");
        String srcURIExt = srcURIFileName.substring(idx);

        docname = initialDocNameWithoutExt + srcURIExt;

        return docname;
    }

    private static String getCustomDocName(String initialDocName, ESDocParams docparams) {
        String docname = docparams.getDocName();
        if (docname == null || docname.length() == 0) {
            docname = initialDocName;
        }
        return docname;
    }

    /**
     * Get a destination path either - set by the administrator into the table CSDOCSHUNT - passed
     * as argument for default path. If both are provided, CSDOCSHUNT gets priority. The match for
     * the third column of CSDOCSHUNT is made with the file name extension.
     *
     * @param attachRec
     *            Record to which the doc will be attached
     * @param shuntGroup
     *            A String to match the first column of CSDOCSHUNT
     * @param shuntURI
     *            A String to match the second column of CSDOCSHUNT
     * @param srcURI
     *            A String to get the file extension and match the third column of CSDOCSHUNT
     * @param defaultdestpath
     *            The default path to use if no match is found
     * @return The dest path to store the file, or empty string is nothing is defined
     */
    private static String getdestURI(
                                     ESDocRecord attachRec,
                                     String shuntGroup,
                                     String shuntURI,
                                     String srcURI,
                                     String defaultdestpath) {
        String uri = "";

        // Get the filter value for file extension
        String extname = "";
        int pos = srcURI.lastIndexOf(".");
        if (pos != -1)
            extname = srcURI.substring(pos);

        // Search for the closest macth into CSDOCSHUNT
        try {
            DocShunt ds = new DocShunt();
            uri = ds.getShuntURI(attachRec, shuntGroup, shuntURI, extname).trim();
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }
        // If no match, take the default
        if (uri.length() == 0 && defaultdestpath != null)
            uri = defaultdestpath;

        return uri;
    }

    /**
     * Use digests to compare two file contents.
     *
     * @param paramverify
     *            Possible values : false, true/yes(SHA-1), SHA-1, SHA-256, SHA-384, SHA-512
     * @param source
     * @param stored
     * @throws Exception
     */
    private static void verifyStoredContentWithDigest(String paramverify, ESURI source, ESURI stored) throws Exception {

        String algo;
        switch (paramverify.toUpperCase()) {
        case "TRUE":
        case "YES":
            algo = "SHA-1";
            break;
        case "SHA-1":
        case "SHA-256":
        case "SHA-384":
        case "SHA-512":
            algo = paramverify;
            break;
        case "":
        case "FALSE":
            algo = null;
            break;
        default:
            String lang = CurrentESSession.getPreferedUserLanguage();
            String text = clsStaticData.getDico().translate("error_BadValueForParam", lang);
            String errmsg = String.format("%s : %s='%s'", text, clsStaticData.SDPARAM_CORE_VERIFYDOCAFTERPUT, paramverify);
            throw new ESException(errmsg, new Object[] {});
        }

        if (algo != null) {
            // obtainFile() returns either a http string or a local file string, all good for VFile
            byte[] srcDigest = new VFile(source.obtainFile()).getDigest(algo);
            String getUri = stored.obtainFile();
            byte[] stoDigest = new VFile(getUri).getDigest(algo, source.length());

            // Compare the two digests
            for (int i = 0; i < stoDigest.length; i++) {

                if (srcDigest[i] != stoDigest[i]) {
                    bamTools42013.log42013Application_DocVerifyError(stored, source.toString(), getUri);
                    throw new ESException( "StoredContentDifferentFromSource", new Object[] { stored.toString(), source.toString() });
                }
            }
        }
    }

    /**
     * @param resultURI
     * @param docName
     * @param filesize
     * @param signature
     * @throws Exception
     */
    private void setFileInfo(
                             String resultURI,
                             String docName,
                             String filesize,
                             byte[] signature,
                             String encryption) throws Exception {
        if (getDocName() != null && getDocPath() != null)
            throw new ESException("This revision already has a file!", null);
        rds.setFileInfo(resultURI, docName, filesize, signature, encryption);
    }

    /**
     * @param resultURI
     * @param docName
     * @param filesize
     * @param signature
     * @throws Exception
     */
    private void replaceFileInfo(
                                 String resultURI,
                                 String docName,
                                 String filesize,
                                 byte[] signature,
                                 String encryption) throws Exception {
        rds.setFileInfo(resultURI, docName, filesize, signature, encryption);
        modified = true;
    }

    private void setCategories(Vector<Tag> categories) throws Exception {
        rds.setCategories(categories);
        modified = true;
    }

    /**
     * String docpath.
     *
     * @throws Exception
     */
    private void replaceDocPath(String docpath) throws Exception {
        FileInfo fileInfo = rds.getFileInfo();
        if (fileInfo != null) {
            fileInfo.setDocPath(docpath);
            modified = true;
        }
    }

    /**
     * @param esRecord
     * @throws Exception
     */
    private void setRecord(ESDocRecord esRecord) throws Exception {
        if (getRecord() != null)
            throw new ESException("This revision is already attached!", null);
        rds.setRecord(esRecord);
    }

    /**
     * @param esRecord
     * @throws Exception
     */
    private void replaceRecord(ESDocRecord esRecord) throws Exception {
        rds.setRecord(esRecord);
        modified = true;
    }

    /**
     * @throws Exception
     */
    private void insert() throws Exception {
        if (getId() != null)
            throw new ESException("This revision is already inserted!", null);
        ESDocRecord record = getRecord();
        if (record == null)
            throw new ESException("This revision is not attached !", null);
        rds.insert();
        exists = true;
        loaded = true;
    }

    /**
     * @throws Exception
     */
    private void updateLock() throws Exception {

        if (modified) {
            String id = getId();
            if (id == null)
                throw new ESException("This revision has no id!", null);
            ESDocRecord record = getRecord();
            if (record == null)
                throw new ESException("This revision is not attached!", null);
            rds.updateLock();
            modified = false;
            loaded = true;
        }
    }

    /**
     * @throws Exception
     */
    private void updateRevision() throws Exception {

        if (modified) {
            String id = getId();
            if (id == null)
                throw new ESException("This revision has no id!", null);
            ESDocRecord record = getRecord();
            if (record == null)
                throw new ESException("This revision is not attached!", null);
            if (!isReady()) {
                if (!(isLocked() && getLockUser().equals(CurrentESSession.getUserCode()))) {
                    throw new ESException("This revision is " + getStatus() + "!", null);
                }
            }
            rds.update();
            modified = false;
        }
    }

    /**
     * @throws Exception
     */
    private void updateRecord() throws Exception {

        if (modified) {
            String id = getId();
            if (id == null)
                throw new ESException("This revision has no id!", null);
            ESDocRecord record = getRecord();
            if (record == null)
                throw new ESException("This revision is not attached!", null);
            if (!isReady())
                throw new ESException("This revision is " + getStatus() + "!", null);
            rds.updateRecord();
            modified = false;
        }
    }

    /**
     * @return true if this is the latest revision
     * @throws Exception
     */
    public boolean isLatest() throws Exception {
        checkDoc();
        return rds.isLatestRevision();
    }

    /**
     * @return true if this is the first revision
     * @throws Exception
     */
    public boolean isFirst() throws Exception {
        boolean isFirst = true;
        if (!exists)
            throw new ESException( "This revision does not exist!, unable to determine if it is first", null);
        String firstRevisionID = getFirstRevisionID();
        if (firstRevisionID != null)
            if (!firstRevisionID.trim().equals(""))
                isFirst = false;
        return isFirst;
    }

    /**
     * Set this revision as the latest one.
     */
    private void setLatest(boolean islatest) {
        rds.setLastestRevision(islatest);
        // _isLastestRevision=false;
        modified = true;
    }

    /**
     * @return Id of the first revision
     */
    protected String getFirstRevisionID() throws Exception {
        checkDoc();
        // return _firstRevisionID;
        return rds.getFirstRevisionId();
    }

    private void load() throws Exception {
        rds.load();
        loaded = true;
    }

    /**
     *
     */
    private void checkDoc() throws Exception {
        if (!loaded && exists) {
            load();
        }
    }

    /**
     * @return DocRevision Id
     * @throws Exception
     */
    public String getId() throws Exception {
        if (rds.getId() == null) {
            checkDoc();
        }
        return rds.getId();
    }

    /**
     * @return
     * @throws Exception
     */
    /*
    private void setID(String id) throws ESException {
        if (id == null || id.length() == 0)
            throw new ESException("Invalid revision Id", null);
        _id=id;
    }*/

    /**
     * @return ESDocRecord
     * @throws Exception
     */
    public ESDocRecord getRecord() throws Exception {
        checkDoc();
        return rds.getRecord();
    }

    public void changeRecord(ESDocRecord esRecord) throws Exception {
        checkDoc();

        String uri = this.getRecord().getUri();
        try (AtomicExecution mono = AtomicExecution.monoJVM(GLOBAL_SIGNATURE, uri, "");
                AtomicExecution multi = AtomicExecution.multiJVM(GLOBAL_SIGNATURE, uri, "")) {

            ESDocRecord oldRecord = this.getRecord();
            replaceRecord(esRecord);

            RecordSigner recordSigner = new RecordSigner(oldRecord);
            recordSigner.updateGlobalSignatureAfterMove();
        }
        catch (Exception t) {
            throw t;
        }

        uri = esRecord.getUri();
        try (AtomicExecution mono = AtomicExecution.monoJVM(GLOBAL_SIGNATURE, uri, "");
                AtomicExecution multi = AtomicExecution.multiJVM(GLOBAL_SIGNATURE, uri, "")) {

            updateRecord();

            RecordSigner recordSigner = new RecordSigner(esRecord);
            recordSigner.updateGlobalSignatureAfterMove();
        }
        catch (Exception t) {
            throw t;
        }
    }

    /**
     * @return The category of the stored document
     * @throws Exception
     */
    public Vector<Tag> getCategories() throws Exception {
        checkDoc();
        return rds.getReadCategories();
    }

    public void changeCategories(Vector<Tag> categories) throws Exception {
        checkDoc();
        setCategories(categories);
        updateRevision();
    }

    /**
     * @return The path to the stored document
     * @throws Exception
     */
    public String getDocPath() throws Exception {
        String path = "";

        checkDoc();

        FileInfo fileInfo = rds.getFileInfo();
        if (fileInfo != null) {

            path = fileInfo.getDocPath();
            path = DocLocalFileStore.getSafeStorePath(path);
        }

        return path;
    }

    public void changeDocPath(String docpath) throws Exception {
        checkDoc();

        String siPath = getSignInfoStorePath();

        replaceDocPath(docpath);

        ESDocRecord record = getRecord();
        String uri = record.getUri();
        try (AtomicExecution mono = AtomicExecution.monoJVM(GLOBAL_SIGNATURE, uri, "");
                AtomicExecution multi = AtomicExecution.multiJVM(GLOBAL_SIGNATURE, uri, "")) {

            updateRevision();

            RecordSigner recordsigner = new RecordSigner(record);
            recordsigner.updateDocSignature(this, siPath);
        }
        catch (Exception t) {
            throw t;
        }

        purgeCache();
    }

    /**
     * @return Name of document stored in the document container
     * @throws Exception
     */
    public String getDocName() throws Exception {
        checkDoc();
        return rds.getFileInfo().getDocName();
    }

    /**
     * @param toUpperCase
     *            If you or not upper case extension
     * @return The document name extension
     *
     * @see #getDocName()
     * @throws Exception
     */
    public String getDocExtension(boolean toUpperCase) throws Exception {
        return getDocExtension(getDocName(), toUpperCase);
    }

    public ImageInfos getImageInfos() throws Exception {
        ImageInfos infos = new ImageInfos();

        File file = getFile();
        FileInputStream fis = new FileInputStream(file);
        java.util.Iterator<ImageReader> it = null;
        ImageInputStream iis = ImageIO.createImageInputStream(fis);

        String filename = file.getName();
        if (filename.lastIndexOf('.') >= 0) {
            String ext = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
            it = ImageIO.getImageReadersBySuffix(ext);
        }
        if (it == null) {
            it = ImageIO.getImageReaders(iis);
        }

        if (it.hasNext()) {
            ImageReader r = it.next();
            r.setInput(iis, false);
            r.getMinIndex();
            infos.setWidth(r.getWidth(0));
            infos.setHeight(r.getHeight(0));
        }
        return infos;
    }

    public static class ImageInfos {
        int width;

        int height;

        public int getWidth() {
            return width;
        }

        public void setWidth(int width) {
            this.width = width;
        }

        public int getHeight() {
            return height;
        }

        public void setHeight(int height) {
            this.height = height;
        }

    }

    private static String getDocExtension(String pathName, boolean toUpperCase) {
        String extension = "";

        int iExt = pathName.lastIndexOf(".");
        if (iExt != -1)
            extension = (pathName.substring(iExt + 1));
        if (toUpperCase)
            extension = extension.toUpperCase();
        return extension;
    }

    /**
     * @return Encryption information used to encrypt the contents
     * @throws Exception
     */
    public String getEncryption() throws Exception {
        checkDoc();
        return rds.getFileInfo().getEncryption();
    }

    /**
     * Determine if this document is authorized with it's extensions.<br/>
     * All authorized extensions
     * are listed in FileFormatList core parameter.<br/>
     * This parameter is combined with
     * CheckFormatList which can take 3 values :<br/>
     * <ul>
     * <li>NO (you don't want to check extension, all is authorized, there is no verification)</li>
     * <li>SIGNAL (you just wan't to signal no authorized document)</li>
     * <li>BLOCK (you just wan't to block no authorized document)</li>
     * </ul>
     *
     * @param full
     *            <ul>
     *            <li>true: the method return false if document is not authorized and
     *            CheckFormatList = SIGNAL<br/>
     *            </li>
     *            <li>false: the method return true if document
     *            is not authorized and CheckFormatList = SIGNAL<br/>
     *            </li>
     *            </ul>
     *
     * @return true/false if document authorized or not
     * @throws Exception
     */
    public boolean isAuthorized(boolean full) throws Exception {
        String extension = getDocExtension(false);
        return AuthorizedExtensions.isAuthorized(extension, full);
    }

    private static void checkAuthorizedExtensions(ESDocRevision docrev, String docName) throws ESException {
        String extension = getDocExtension(docName, false);
        boolean authorization = AuthorizedExtensions.isAuthorized(extension, true);
        if (!authorization) {
            if (!AuthorizedExtensions.isAuthorized(extension, false)) {
                docrev.addError("ExtensionNotAllowed", new String[] { docName, extension });
                ESException ese = new ESException( "ExtensionNotAllowed", new String[] { docName, extension });
                bamTools.logActionSecurity(BamActionsSecurity.SEC_FILEFORMAT, "commonAttachAddRevision", docName, ese.getMessage());
                throw ese;
            }
            else {
                docrev.addWarning("ExtensionNotAllowed", new String[] { docName, extension });
                clsStaticData.tra.warn(clsMessage.buildMessageString("ExtensionNotAllowed", new String[] { docName, extension }));
            }
        }
    }

    private void addError(String msgcode, String[] args) {
        messages.addError(msgcode, args);
    }

    private void addWarning(String msgcode, String[] args) {
        messages.addWarning(msgcode, args);
    }

    public String getDocBaseName() throws Exception {
        String docname = getDocName();
        String basename = docname;
        int pos = docname.lastIndexOf(".");
        if (pos != -1)
            basename = docname.substring(0, pos);
        return basename;
    }

    public String getDescription() throws Exception {
        checkDoc();
        return rds.getDescription();
    }

    /**
     * @return Size of the file
     * @throws Exception
     */
    public long getFileSize() throws Exception {
        return rds.getFileInfo().getFileSize();
    }

    public byte[] getSignature() throws Exception {
        byte[] signature = null;
        checkDoc();
        FileInfo fileInfo = rds.getFileInfo();
        if (fileInfo != null) {
            signature = fileInfo.getSignature();
        }
        return signature;
    }

    private byte[] buildWebAppSignature() throws Exception {
        ESURI docURI = getDocURI();
        return PKISignWebAppCore.sign(docURI);
    }

    /**
     * @return
     * @throws Exception
     */
    /*
    private Hashtable getMetaData() throws Exception {
        return _rds.getMetadata();
    }*/

    /**
     * @param metaKey
     *            Add a metadata
     * @return A metadata value
     * @throws Exception
     */
    public String getMetaData(String metaKey) throws Exception {
        checkDoc();
        return rds.getMetadata(metaKey);
        // _MetaData.get(metaKey);
    }

    public int getRank() throws Exception {
        checkDoc();
        return rds.getRank();
    }

    private void setMetaData(HashMapES<String, String> metadata) {
        rds.setMetadata(metadata);
        // _MetaData.putAll(metadata);
    }

    /**
     * @return ESDocVersion of this revision
     * @throws Exception
     */
    public ESDocVersion getVersion() throws Exception {
        checkDoc();
        return rds.getVersion();
    }

    /**
     * @return Get creation date of this revision
     * @throws Exception
     */
    public String getVisibleCreDate() throws Exception {
        checkDoc();
        Date date = rds.getInsertDate();
        return clsStaticData.dfVDF.format(date);
    }

    /**
     * @return Get creation hour of this revision
     * @throws Exception
     */
    public String getITFCreHour() throws Exception {
        checkDoc();
        Date date = rds.getInsertDate();
        return clsStaticData.dfITF.format(date);
    }

    /**
     * @return The id used to lock this revision
     * @throws Exception
     */
    public String getLockId() throws Exception {
        checkDoc();
        return rds.getLockId();
    }

    public String getLockUser() throws Exception {
        return getLockId();
    }

    public boolean exists() throws Exception {
        checkDoc();
        return (exists && loaded);
    }

    protected void lock(String lockID) throws Exception {
        if (isFinal()) {
            throw new Exception("Can't lock a revision marked as final");
        }
        if (!clsStaticData.isAdmin(CurrentESSession.getUserCode())) {
            if (isLocked() && !getLockUser().equals(CurrentESSession.getUserCode())) {
                throw new ESException("DocumentIsLockedBy", new String[] { getLockUser() });
            }
        }

        prvLock(lockID);
        updateLock();
    }

    private void prvLock(String lockID) throws Exception {
        setLockId(lockID);
        setStatus(RevisionDataSet.STATUS_LOCKED);
    }

    protected void unlock(String lockId) throws Exception {
        if (isFinal())
            throw new Exception("Can't unlock a revision marked as final");

        if (lockId.equals(getLockId()) || clsStaticData.isAdmin(CurrentESSession.getUserCode())) {
            prvUnlock();
            updateLock();
        }
    }

    private void prvUnlock() throws Exception {
        setLockId("");
        setStatus(RevisionDataSet.STATUS_READY);
    }

    /**
     * Check if document is Shared or Virtual.
     *
     * @return true if not
     * @throws Exception
     */
    public boolean mayDelete() throws Exception {
        boolean hasSharedOrVirtual = false;
        Vector<ESDocRevision> sharedrevisions = getSharedRevisions(this);
        if (sharedrevisions != null) {
            hasSharedOrVirtual = !sharedrevisions.isEmpty();
        }
        if (!hasSharedOrVirtual) {
            Vector<ESDocRevision> virtualsRevision = getVirtualRevisions(this);
            if (virtualsRevision != null) {
                hasSharedOrVirtual = !virtualsRevision.isEmpty();
            }
        }
        return !hasSharedOrVirtual;
    }

    public void delete(boolean force) throws Exception {
        delete(force, null);
    }

    public void delete(boolean force, Long key) throws Exception {
        long lBegin = System.currentTimeMillis();

        ESSession session = null;
        try {
            session = CurrentESSession.get();
        }
        catch (ESException e) {
            session = null;
        }
        TriggerDocumentDispatcher triggerDocument = new TriggerDocumentDispatcher(
                this.getRecord().getDBName(),
                this.getRecord().getDBTable(),
                this.getRecord().getRecordKey(),
                this);
        triggerDocument.setDelete();
        triggerDocument.setSync(true);
        triggerDocument.setBefore(true);
        triggerDocument.run();

        ESDocRevision newlatestRevision = null;
        if (isLatest()) {
            Vector<ESDocRevision> allRevisions = fromLatest(this);
            if (allRevisions.size() > 0) {
                newlatestRevision = allRevisions.get(0);
            }
        }

        boolean hasSharedOrVirtual = false;
        // Shared are records with DocPath pointing to this getdocs uris
        Vector<ESDocRevision> sharedrevisions = getSharedRevisions(this);
        if (sharedrevisions != null) {
            hasSharedOrVirtual = !sharedrevisions.isEmpty();
        }
        if (!hasSharedOrVirtual) {
            // Virtuals are records with DocPath uri containing this uri, like trans:...!<thisuri> 
            Vector<ESDocRevision> virtualsRevision = getVirtualRevisions(this);
            if (virtualsRevision != null) {
                hasSharedOrVirtual = !virtualsRevision.isEmpty();
            }
        }

        // Do delete or not

        boolean deleted;

        if (hasSharedOrVirtual) {
            // ------------------------
            // Some records with docpath=getdocs://... exist pointing to this one,
            // do not really delete it, but mark it as "not a mapping record" with
            // key of attached record to -1

            ESDocRecord rec = rds.getRecord();
            ESDocRecord newrec = new ESDocRecord(rec.getDBName(), rec.getTableName(), "-1", false); // false: do not check
            rds.setRecord(newrec);
            rds.updateRecord();
            // The mapping record is left as a ghost to really delete the document later.
            // But the document is considered as deleted from its attached record.
            deleted = true;
        }
        else {
            // ------------------------
            // No record with docpath=getdocs://.../this exists, so delete it really

            // Delete the attached file if not a shared uri
            ESURI docuri = getDocURI();
            if (docuri instanceof GETDOCS) {
                // If the docpath is a "getdocs:" uri, do not delete
                // the original file by following the indirection

                // Delete this mapping
                clsStaticData.tra.debug("ESDocRevision.deleteMapping(" + String.valueOf(force) + ") / " + docuri.toString() + " / " + this.rds.getMetadata().toString());
                rds.delete();
                // This is a shared mapping, so examine if this is the last share
                // so that the original mapping might be deleted
                deleted = deleteOriginalIfLastShared((GETDOCS) docuri);
            }
            else {
                // Delete the stored file
                deleted = docuri.delete();
                clsStaticData.tra.debug("ESDocRevision.deleteFile(" + String.valueOf(force) + ") == " + String.valueOf(deleted) + " / " + docuri.toString() + " / " + this.rds.getMetadata().toString());
                // Delete the mapping if the file is really deleted or if this is enforced
                if (deleted || force) {
                    rds.delete();
                }
            }

            // If uri was deleted, must delete document from the AIS viewer cache
            if (deleted == true) {
                String thisGetdocsUri = getFileName(ESDoc.FILENAMETYPE_GETDOCS);
                String ref = RenderingEngineHelper.getCleanKey(thisGetdocsUri);
                DocCache.deleteDocumentFromCache(ref);
            }

            exists = false;
            loaded = false;
        }

        if (deleted == true) {
            // Delete doc signature
            deleteSignatures(hasSharedOrVirtual, false);
            // delete Clipboards
            ESDocClipBoard.deleteClipBoardsForURI(getFileName(ESDoc.FILENAMETYPE_GETDOCS));
        }

        // Set previous revision the latest
        if (newlatestRevision != null) {
            newlatestRevision.setLatest(true);
            newlatestRevision.updateRevision();
        }

        ESURI getdocsUri = getURIGETDOCS();
        ESPRF prfURI = null;
        long lEnd = System.currentTimeMillis();

        TriggerDocumentDispatcher triggerDocumentafter = new TriggerDocumentDispatcher(
                this.getRecord().getDBName(),
                this.getRecord().getDBTable(),
                this.getRecord().getRecordKey(),
                this);
        triggerDocumentafter.setDelete();
        triggerDocumentafter.setBefore(false);
        triggerDocumentafter.setSync(true);
        triggerDocumentafter.run();
        triggerDocumentafter.setSync(false);
        triggerDocumentafter.start();

        String linkEventKey = (key != null) ? String.valueOf(key) : "";
        bamTools42013.log42013Application_DocRemove( getdocsUri, prfURI, this.getRecord().getUri(), this.getDocName(), this.rds.getMetadata().toString(), (lEnd - lBegin), linkEventKey );
    }
    
    /**
     * This is called from an external application.<br/>
     * Same as delete() but do nothing which could delele something using "dPortal", because
     *  the external application dPortal is not the same.<br/>
     * If called after pushing the good DBConnectionManager it should be ok for the internal
     *  calls using dPortal like doITJob(), but external application cannot use delete()
     *  directly because of the triggers : they must be called only from the good application.
     * Do not execute triggers.<br/>
     * 
     * @throws Exception
     */
    protected void externalDelete() throws Exception {
        long lBegin = System.currentTimeMillis();
        
        boolean hasSharedOrVirtual = false;
        // Shared are records with DocPath pointing to this getdocs uris
        Vector<ESDocRevision> sharedrevisions = getSharedRevisions(this);
        if (sharedrevisions != null) {
            hasSharedOrVirtual = !sharedrevisions.isEmpty();
        }
        if (!hasSharedOrVirtual) {
            // Virtuals are records with DocPath uri containing this uri, like trans:...!<thisuri> 
            Vector<ESDocRevision> virtualsRevision = getVirtualRevisions(this);
            if (virtualsRevision != null) {
                hasSharedOrVirtual = !virtualsRevision.isEmpty();
            }
        }

        // Do delete or not

        boolean deleted;

        if (hasSharedOrVirtual) {
            // ------------------------
            // Some records with docpath=getdocs://... exist pointing to this one,
            // do not really delete it, but mark it as "not a mapping record" with
            // key of attached record to -1

            ESDocRecord rec = rds.getRecord();
            ESDocRecord newrec = new ESDocRecord(rec.getDBName(), rec.getTableName(), "-1", false); // false: do not check
            rds.setRecord(newrec);
            rds.updateRecord();
            // The mapping record is left as a ghost to really delete the document later.
            // But the document is considered as deleted from its attached record.
            deleted = true;
        }
        else {
            // ------------------------
            // No record with docpath=getdocs://.../this exists, so delete it really

            // Delete the attached file if not a shared uri
            ESURI docuri = getDocURI();
            if (docuri instanceof GETDOCS) {
                // If the docpath is a "getdocs:" uri, do not delete
                // the original file by following the indirection

                // Delete this mapping
                clsStaticData.tra.debug("ESDocRevision external delete virtual mapping " + docuri.toString() + " / " + this.rds.getMetadata().toString());
                rds.delete();
                // This is a shared mapping, so examine if this is the last share
                // so that the original mapping might be deleted
                deleted = deleteOriginalIfLastShared((GETDOCS) docuri);
            }
            else {
                // Delete the stored file
                deleted = docuri.delete();
                clsStaticData.tra.debug("ESDocRevision external delete file == " + String.valueOf(deleted) + " / " + docuri.toString() + " / " + this.rds.getMetadata().toString());
                // Delete the mapping even if the file is not really deleted (enforce delete)
                rds.delete();
            }

            // Assume this is running under the context of the ThreadLocal other DBConnectionManager
            if (deleted == true) {
                // Delete doc signature
                deleteSignatures(hasSharedOrVirtual, false);
                // delete Clipboards
                ESDocClipBoard.deleteClipBoardsForURI(getFileName(ESDoc.FILENAMETYPE_GETDOCS));
            }

            exists = false;
            loaded = false;
        }

        ESURI getdocsUri = getURIGETDOCS();
        long lEnd = System.currentTimeMillis();
        bamTools42013.log42013Application_DocRemove( getdocsUri, null, this.getRecord().getUri(), this.getDocName(), this.rds.getMetadata().toString(), (lEnd - lBegin), "" );
    }
    
    /**
     * This is called from an external application.<br/>
     * Deletes the mapping between a revision and a record.<br/>
     * Should be called only by ESDoc.externalDeleteMapping() to cleanup older revisions of the
     *  document, so let it as protected.<br/>
     * This method can be considered as a hack because it is intended to be called from an other 
     *  application using its own different system database.<br/>
     * If called after pushing the good DBConnectionManager it should be ok for the internal
     *  calls using dPortal like doITJob(), but external application cannot directly call the 
     *  triggers : they must be called only from the good application.<br/>
     * <br/>
     * This method is intended to be used only in the case where the document belongs from now to
     *  an other application B, and must disappear from the application A without being deleted.<br/>
     * Do not delete anything in a memory or file cache which could result to delete something
     *  into the external calling application.<br/>
     * Do not execute triggers.<br/>
     * Do not set previous to latest. The caller ESDoc.externalDeleteMapping() is responsible for
     *  deleting older versions.<br/> 
     * <br/>
     * If an other way for an other goal, for example if a file always belongs to the application
     *  A and must be hidden from A, use a category (tag) to hide it, not this method.
     * 
     * @return true if the mapping has been removed, false if a shared/virtual points to it 
     *  and prevents to remove it
     * @throws Exception
     */
    protected boolean externalDeleteMapping() throws Exception {
        boolean removed;
        
        long lBegin = System.currentTimeMillis();
        
        boolean hasSharedOrVirtual = false;
        // Shared are records with DocPath pointing to this getdocs uris
        Vector<ESDocRevision> sharedrevisions = getSharedRevisions(this);
        if (sharedrevisions != null) {
            hasSharedOrVirtual = !sharedrevisions.isEmpty();
        }
        if (! hasSharedOrVirtual) {
            // Virtuals are records with DocPath uri containing this uri, like trans:...!<thisuri> 
            Vector<ESDocRevision> virtualsRevision = getVirtualRevisions(this);
            if (virtualsRevision != null) {
                hasSharedOrVirtual = !virtualsRevision.isEmpty();
            }
        }

        if (! hasSharedOrVirtual) {
            // No record with docpath=getdocs://.../this exists
            // Delete the mapping
            rds.delete();

            // Assume this is running under the context of the ThreadLocal other DBConnectionManager
            // Delete doc signature
            deleteSignatures( hasSharedOrVirtual, false );
            // delete Clipboards
            ESDocClipBoard.deleteClipBoardsForURI(getFileName(ESDoc.FILENAMETYPE_GETDOCS));

            removed = true;
        }
        else {
            removed = false;
        }

        ESURI getdocsUri = getURIGETDOCS();
        long lEnd = System.currentTimeMillis();
        bamTools42013.log42013Application_DocRemove( getdocsUri, null, this.getRecord().getUri(), this.getDocName(), this.rds.getMetadata().toString(), (lEnd - lBegin), "" );
        
        return removed;
    }
    
    /**
     * This is called from an external application.<br/>
     * Insert a mapping for this just-created revision using a fake record.
     * This is intended for a document which has virtuals pointing to it, to avoid
     *  to be deleted in the future when the last virtual will be deleted.
     * @throws Exception
     */
    protected void externalInsertReference() throws Exception {
        
        // This constructor let id+record+fileinfo empty
        ESDocRevision reference = new ESDocRevision( this );
        
        // Attach to same record
        reference.replaceRecord( getRecord() );
        
        // Set as virtual by pointing to GETDOCS 
        FileInfo fi = rds.getFileInfo();
        reference.replaceFileInfo( getFileName( ESDoc.FILENAMETYPE_GETDOCS ), fi.getDocName(), ""+fi.getFileSize(), fi.getSignature(), fi.getEncryption() );
        
        // Id is null, so insert is possible
        reference.insert();
    }
    
    
    

    private boolean deleteOriginalIfLastShared(GETDOCS originaluri) throws Exception {
        boolean deleted = false;

        String originalId = originaluri.getPartElement();
        RevisionDataSetManager manager = null;

        // Either the original mapping still exists (RECORDKEY != -1)
        // Either it just persists as a ghost link to the real document

        boolean originalIsghost = false;
        try {
            // Test if original exists
            DocMap docmap = DocMapFactory.getDocMap(originaluri.getPartDocMap());
            manager = RevisionDataSetManagerFactory.getManager(docmap);
            RevisionDataSet rds = manager.getDataSet(originalId, false);
            originalIsghost = rds.getRecord().getRecordKey().equals("-1");
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
        }

        if (originalIsghost) {
            // If RECORDKEY == -1, it is a ghost link --> perhaps it must be deleted
            try {
                // Are they other shared or virtual uri exists pointing to it?
                Vector<RevisionDataSet> rdsList = RevisionDataSetManagerImpl.getSharedRevisionsDataSet(originaluri.toString());
                Vector<RevisionDataSet> vtlList = RevisionDataSetManagerImpl.getVirtualRevisionsDataSet(originaluri.toString());

                if ((rdsList.size() == 0) && (vtlList.size() == 0)) {
                    // No other shared uri: this revision was the last mapping pointing to the ghost link
                    // Delete the file
                    deleted = originaluri.delete();
                    // Delete the ghost link, but do not modify index (already done)
                    ((RevisionDataSetManagerImpl) manager).deleteDataSet(originalId, false,null);
                }
            }
            catch (Exception e1) {
                es.cls.core.clsStaticData.tra.error(e1.getMessage(),e1);
                throw e1;
            }
        }

        return deleted;
    }

    protected void setAsFinalVersion(String lockId, boolean sign) throws Exception {
        verifyRevisionStatusBeforeUpdate(lockId);
        setStatus(RevisionDataSet.STATUS_FINAL);
        // signature
        if (sign) {
            addWebAppSignature();
        }
        updateLock();
    }

    private void verifyRevisionStatusBeforeUpdate(String lockId) throws Exception {
        if (isFinal())
            throw new ESException("Can't modify a revision marked as final", null);
        if (!isLatest())
            throw new ESException("Can't append revision to a non latest revision", null);
        if (!isLocked())
            throw new ESException("This revision must be locked and its status is : " + getStatus(), null);
        if (!getLockId().equals(lockId))
            throw new ESException("This revision is not locked with your lockId : " + lockId, null);
    }

    private void setDate() {
        Date currentDate = new Date();
        rds.setInsertDate(currentDate);

        // _date = formattedDate;
    }

    public Date getCreationDate() throws Exception {
        checkDoc();
        return rds.getInsertDate();
    }

    /**
     * @param lockId
     *            Set the id to lock this revision
     * @throws Exception
     */
    private void setLockId(String lockId) throws Exception {
        rds.setLockId(lockId);
        // _lockId=lockId;
        modified = true;
    }

    protected void setRank(int rank) throws Exception {
        rds.setRank(rank);
        modified = true;
    }

    /**
     * @return true if the revision is locked
     * @throws Exception
     */
    public boolean isLocked() throws Exception {
        boolean locked = false;
        String status = getStatus();
        if (status.equalsIgnoreCase(RevisionDataSet.STATUS_LOCKED))
            locked = true;
        return locked;
    }

    /**
     * @return true if the revision is final
     *
     * @throws Exception
     */
    public boolean isFinal() throws Exception {
        boolean finalRevision = false;
        String status = getStatus();
        if (status.equalsIgnoreCase(RevisionDataSet.STATUS_FINAL))
            finalRevision = true;
        return finalRevision;
    }

    /**
     * @return true if the revision is final
     * @throws Exception
     */
    public boolean isReady() throws Exception {
        boolean ready = false;
        String status = getStatus();
        if (status.equalsIgnoreCase(RevisionDataSet.STATUS_READY))
            ready = true;
        return ready;
    }

    /**
     * @return true if the revision signature is verified or there is no signature
     */
    public boolean isOriginal() {
        int verified = isVerified();
        return isVerifiedOriginal(verified);
    }

    private boolean isVerifiedOriginal(int verified) {
        boolean bret = false;

        if (verified == VERIFIED_TRUE || verified == VERIFIED_NO_SIGNATURE) {
            bret = true;
        }
        return bret;
    }

    /**
     * Get the signature verify result. <br/>
     * VERIFIED_NO_SIGNATURE<br/>
     * VERIFIED_TRUE<br/>
     * VERIFIED_FALSE<br/>
     *
     * @return The verified status
     */
    public int isVerified() {

        int verifiedState = VERIFIED_NO_SIGNATURE;
        try {
            checkDoc();

            // Verify global signature
            RecordSigner recordsigner = new RecordSigner(this.getRecord());
            VerifyState verify = recordsigner.getDocumentVerifiedState(this);
            int status = verify.getStatus();
            if (status == Status.VERIFIED_FALSE) {
                verifiedState = VERIFIED_FALSE;
            }
            else if (status == Status.VERIFIED_TRUE) {
                verifiedState = VERIFIED_TRUE;
            }

            else {
                byte[] signature = getSignature();
                if (signature != null && signature.length > 0) {
                    // If signature != null, old system, use it with the webapp certificate
                    boolean isOriginal = PKISignWebAppCore.signVerify(signature, getDocURI());
                    verifiedState = isOriginal ? VERIFIED_TRUE : VERIFIED_FALSE;
                }
                else {
                    // Must search into the SignInfoStore if a signature exists for
                    // this URI
                    String signInfoStorePath = getSignInfoStorePath();
                    SignInfo[] signinfoFound = retrieveSignInfo(signInfoStorePath);
                    if (signinfoFound.length > 0) {
                        try {
                            for (int i = 0; i < signinfoFound.length; i++) {
                                PublicKey signerPublickey = signinfoFound[i].validateCertificate();
                                signinfoFound[i].verifySignature(signInfoStorePath,
                                                                 signerPublickey);
                            }
                            verifiedState = VERIFIED_TRUE;
                        }
                        catch (PKIException e) {
                            verifiedState = VERIFIED_FALSE;
                        }
                    }
                    else {
                        verifiedState = VERIFIED_NO_SIGNATURE;
                    }
                }
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error("", e);
        }
        return verifiedState;
    }

    /**
     * Get all document signatures and its corresponding signed uri.
     *
     * @return An array of signatures if the document is signed, an empty otherwise
     * @throws Exception
     */
    public SignInfoUris[] retrieveSignInfoURIsDocument() throws Exception {
        Vector<SignInfoUris> signInfosUris = new Vector<SignInfoUris>();

        String signInfoStorePath = getSignInfoStorePath();
        SignInfo[] signinfoFound = retrieveSignInfo(signInfoStorePath);

        // Get the system store
        SignInfoStore sigstore = SignInfoStore.getInstance();

        for (int i = 0; i < signinfoFound.length; i++) {
            SignInfo signinfo = signinfoFound[i];
            String[] signedURIs = sigstore.getSignedURIs(signinfo);

            SignInfoUris signInfoUris = new RecordSigner.SignInfoUris(signinfo, signedURIs);
            signInfosUris.add(signInfoUris);
        }
        return signInfosUris.toArray(new SignInfoUris[signInfosUris.size()]);
    }

    /**
     * Retrieve all document signers.
     *
     * @param sigstore
     *            The search sigstore
     * @param docuri
     *            The signed uri to search
     * @return A signer array if the the uri was signed, a empty array otherwise
     * @throws Exception
     */
    private Signer[] getWebAppSigners(SignInfoStore sigstore, String docuri) throws Exception {
        Vector<Signer> webAppSigners = new Vector<Signer>();
        Signer[] signers = sigstore.retreiveSigners(docuri);
        Signer signer;
        for (int s = 0; s < signers.length; s++) {
            // All webapps signatures are verified, if one fails,
            // false is returned
            signer = signers[s];
            X500Name x500name = new X500Name(signer.getDN());
            if (x500name.getCommonName().equalsIgnoreCase(PKISignWebAppCore.getCommonName())) {
                webAppSigners.add(signer);
            }
        }
        return webAppSigners.toArray(new Signer[webAppSigners.size()]);
    }

    /**
     * @return Status
     * @throws Exception
     */
    public String getStatus() throws Exception {
        checkDoc();
        return rds.getStatus();
    }

    /**
     * @throws Exception
     */
    private void setStatus(String status) throws Exception {
        rds.setStatus(status);
        // _status=status;
        modified = true;
    }

    /**
     * @return User
     * @throws Exception
     */
    public String getUser() throws Exception {
        checkDoc();
        return rds.getInsertUser();
    }

    /**
     * @return UserAPI
     * @throws Exception
     */
    public UserAPI getUserApi() throws Exception {
        checkDoc();
        String userCode = rds.getInsertUser();
        return new UserAPI(userCode);
    }

    /**
     * @return A File object pointing to the document file
     * @throws Exception
     */
    public File getFile() throws Exception {
        long lBegin = System.currentTimeMillis();
        File file = null;
        String fileName = getFileName(ESDoc.FILENAMETYPE_FILESYSTEM);
        if (fileName != null)
            file = new File(fileName);
        long lEnd = System.currentTimeMillis();
        ESPRF prfURI = null;
        ESURI uriGetDoc = URISolver.resolve(GETDOCS.toURI(rds.getManager().getDocMap(), getId()));

        bamTools42013.log42013Application_DocGet(uriGetDoc, prfURI, getFileSize(), (lEnd - lBegin));
        return file;
    }

    /**
     * @param resultType
     * @return Filename
     * @throws Exception
     */
    public String getFileName(int resultType) throws Exception {
        return getFileName(resultType, null, null);
    }

    /**
     * @param resultType
     * @param fType
     * @param size
     * @return Filename
     * @throws Exception
     */
    public String getFileName(int resultType, String fType, String size) throws Exception {
        String filename = null;
        ESURI esuri;
        String uri;
        String params;

        switch (resultType) {

        case ESDoc.FILENAMETYPE_FILESYSTEM:
            esuri = getDocURI(fType, size);
            filename = esuri.obtainLocalFile();
            break;

        case ESDoc.FILENAMETYPE_URL:
            esuri = getDocURI(fType, size);
            filename = esuri.obtainHttpFile();
            break;

        case ESDoc.FILENAMETYPE_GETDOCS:
            uri = GETDOCS.toURI(rds.getManager().getDocMap(), getId());
            filename = uri;
            break;

        case ESDoc.FILENAMETYPE_AIS:
            uri = GETDOCS.toURI(rds.getManager().getDocMap(), getId());
            params = "Action=" + AisParams.CMD_VIEWDOC + "&" + AisParams.PARAM_PAGE + "=1" + "&" + AisParams.PARAM_FORMAT + "=image/jpeg" + "&" + AisParams.PARAM_LOCATION + "=" + uri;
            params = URLEncoder.encode(params, clsStaticData.getDefaultEncoding());
            filename = clsStaticData.getESContext() + "/AisManager?" + params;

            break;

        default:
            throw new Exception(
                    "*** File name type '" + String.valueOf(resultType) + "' unknown for getFileName()");
        }

        return filename;
    }

    /**
     * Get an object ESURI representing an absolute URI path to the document file.
     *
     * @return ESURI object
     * @throws Exception
     */
    public ESURI getDocURI() throws Exception {
        return getDocURI(null, null);
    }

    /**
     * Get an object ESURI representing an absolute URI path to the document file.
     *
     * @param forceDoctype
     *            Override the DocName extension
     * @param forceSize
     *            "full", "medium" or "small". Forces extension to ".png"
     * @return ESURI object
     * @throws Exception
     */
    public ESURI getDocURI(String forceDoctype, String forceSize) throws Exception {
        ESURI esuri = null;

        String docpath = getDocPath();
        String docname = getDocName();

        if (docpath.equals("") || docname.equals("")) {
            throw new ESException(
                    "*** The DocPath or DocName is empty : path=" + docpath + ", name=" + docname,
                    null);
        }

        // A DocPath remembered which is not prefixed with a URI scheme (xxxxx:)
        // will be read from the local storage, eventually into DocJAIPrefix
        if (URISolver.getScheme(docpath).length() == 0) {
            DocLocalFileStore dlfs = new DocLocalFileStore(
                    getRevisionDataSet().getFileInfo().getDocPath(),
                    docname,
                    getVersion().toString(),
                    forceDoctype,
                    forceSize);
            docpath = dlfs.getAbsoluteDocPath();
        }

        // Try to find a driver to handle the URI
        esuri = URISolver.resolve(docpath, null);
        esuri.setAttribute(ESURI.ATTR_DOCNAME, docname);
        String encryptinfo = rds.getFileInfo().getEncryption();
        if (encryptinfo != null && encryptinfo.length() > 0 && esuri.canWrite()) {
            esuri.setAttribute(ESURI.ATTR_ENCRYPT_INFO, encryptinfo);
        }

        return esuri;
    }

    /**
     * @return true if the revision is virtual: if docpath contains getdocs
     * @throws Exception
     */
    public boolean isVirtual() throws Exception {
        String docPath = getDocPath();
        return docPath.matches(".*" + GETDOCS.SCHEME_PART + ".*");
    }

    /**
     * @return true if the revision is a reference: if docpath starts with getdocs
     * @throws Exception
     */
    public boolean isReference() throws Exception {
        String docPath = getDocPath();
        return docPath.matches(GETDOCS.SCHEME_PART + ".*");
    }

    /**
     * Search reference revision.
     * 
     * @return Reference revision if docpath is GETDOCS type, null otherwise
     *
     * @throws Exception
     */
    public ESDocRevision getReference() throws Exception {
        ESDocRevision reference = null;
        if (isReference()) {
            reference = new ESDocRevision(getDocPath());
        }
        return reference;
    }

    /**
     * @return true if the revision has shared
     * @throws Exception
     */
    public boolean hasShared() throws Exception {
        boolean hasShared = false;
        Vector<ESDocRevision> sharedrevisions = getSharedRevisions(this);
        if (sharedrevisions != null) {
            hasShared = !sharedrevisions.isEmpty();
        }
        return hasShared;
    }

    public Element toXML() throws Exception {
        return toXML(false);
    }

    public Element toXML(boolean incAllTags) throws Exception {
        Element eltRevision = new Element("Revision");
        eltRevision.setAttribute("isLatest", String.valueOf(isLatest()));
        eltRevision.setAttribute("isFirst", String.valueOf(isFirst()));

        int isverifiedCode = isVerified();
        eltRevision.setAttribute("isOriginal", String.valueOf(isVerifiedOriginal(isverifiedCode)));
        eltRevision.setAttribute("isVerified", String.valueOf(isverifiedCode));

        eltRevision.setAttribute("isVirtual", String.valueOf(isVirtual()));
        eltRevision.setAttribute("isReference", String.valueOf(isReference()));

        eltRevision.setAttribute("isAuthorized", String.valueOf(isAuthorized(true)));

        eltRevision.setAttribute("isRaster",
                                 Boolean.toString(EsAis.isRaster(getDocExtension(true))));

        eltRevision.setAttribute("annotCount", Integer.toString(getAnnotsCount()));

        /*Element eltDBName = new Element("DBName");
        eltDBName.addContent(getDocsDBName());
        eltRevision.addContent(eltDBName);*/
        ESDocRecord record = getRecord();

        eltRevision.addContent(record.toXml());

        Element eltDocMap = new Element("DocMap");
        eltDocMap.addContent(rds.getManager().getDocMap().toString());
        eltRevision.addContent(eltDocMap);

        Element eltId = new Element("ID");
        eltId.addContent(getId());
        eltRevision.addContent(eltId);

        Element eltURI = new Element("URI");
        
        
        eltURI.addContent(getURIGETDOCS().toEncodedURI());
        eltRevision.addContent(eltURI);

        Element eltFile = new Element("File");
        eltRevision.addContent(eltFile);

        Element eltFileName = new Element("Name");
        eltFileName.addContent(getDocName());
        eltFile.addContent(eltFileName);

        Element eltDescription = new Element("Description");
        eltDescription.addContent(getMetaData(ESDoc.METADATA_DESCRIPTION));
        eltFile.addContent(eltDescription);

        Element eltFileExtension = new Element("Extension");
        eltFileExtension.addContent(getDocExtension(true));
        eltFile.addContent(eltFileExtension);

        Element eltFileSize = new Element("Size");
        eltFileSize.addContent(String.valueOf(getFileSize()));
        eltFile.addContent(eltFileSize);

        Element eltVersion = new Element("Version");
        eltVersion.addContent(getVersion().toString());
        eltRevision.addContent(eltVersion);

        String creusercode = getUser();
        Element eltCreUser = new Element("CreUser");
        eltCreUser.addContent(creusercode);
        eltRevision.addContent(eltCreUser);

        try {
            UserAPI userApi = getUserApi();
            Element eltCreUserFirstName = new Element("CreUserFirstName");
            eltCreUserFirstName.addContent(userApi.getUser().getUserFirstName());
            eltRevision.addContent(eltCreUserFirstName);

            Element eltCreUserLastName = new Element("CreUserLastName");
            eltCreUserLastName.addContent(userApi.getUser().getUserLastName());
            eltRevision.addContent(eltCreUserLastName);
        }
        catch (UserDoesNotExistException e) {
            clsStaticData.tra.warn(e.getMessage(),e);
            Element eltCreUserFirstName = new Element("CreUserFirstName");
            eltCreUserFirstName.addContent(creusercode);
            eltRevision.addContent(eltCreUserFirstName);

            Element eltCreUserLastName = new Element("CreUserLastName");
            eltCreUserLastName.addContent(creusercode);
            eltRevision.addContent(eltCreUserLastName);
        }

        Element eltCreDate = new Element("CreDate");
        eltCreDate.addContent(getVisibleCreDate());
        eltRevision.addContent(eltCreDate);

        Element eltCreHour = new Element("CreHour");
        eltCreHour.addContent(getITFCreHour());
        eltRevision.addContent(eltCreHour);

        Element eltStatus = new Element("Status");
        eltStatus.addContent(getStatus());
        eltRevision.addContent(eltStatus);

        Element eltLockUser = new Element("LockUser");
        eltLockUser.addContent(getLockUser());
        eltRevision.addContent(eltLockUser);
        eltRevision.addContent(getCategoryJdom(incAllTags));

        return eltRevision;
    }

    private int getAnnotsCount() throws Exception {
        APIAnnot aa = new APIAnnot();
        List<Annotation> annots = aa.list(new Document(getURIGETDOCS().toString()));
        return annots.size();
    }

    private Element getCategoryJdom(boolean incAllTags) throws Exception {

        Vector<Tag> vTags = getCategories();
        Element eltRoot = new Element("TAGS");
        Element eltTagged = new Element("TAGGED");
        eltRoot.addContent(eltTagged);
        Element eltCat = null;
        Tag tag = null;
        Vector<Tag> usertags;
        UserAPI uapi = new UserAPI(CurrentESSession.getUserCode());
        usertags = uapi.getCategories();
        if (vTags != null) {
            for (int j = 0; j < vTags.size(); j++) {
                tag = vTags.get(j);
                eltCat = tag.toJDOM();
                eltCat.setAttribute("HASRIGHT", String.valueOf(usertags.contains(tag)));
                eltTagged.addContent(eltCat);
            }
            if (incAllTags) {
                Element eltunTagged = new Element("UNTAGGED");
                eltRoot.addContent(eltunTagged);
                for (int i = 0; i < usertags.size(); i++) {
                    tag = usertags.get(i);
                    if (!vTags.contains(tag)) {
                        eltCat = tag.toJDOM();
                        eltCat.setAttribute("HASRIGHT", "true");
                        eltunTagged.addContent(eltCat);
                    }
                }
            }
        }
        return eltRoot;
    }

    public void moveTo(int index) throws Exception {

        Vector<ESDocRevision> revisions = getSortedRevisions();
        int fromIndex = getThisIndex(revisions);

        moveTo(revisions, fromIndex, index);
    }

    public void moveUp() throws Exception {

        Vector<ESDocRevision> revisions = getSortedRevisions();
        int fromIndex = getThisIndex(revisions);

        moveTo(revisions, fromIndex, fromIndex - 1);
    }

    public void moveDown() throws Exception {

        Vector<ESDocRevision> revisions = getSortedRevisions();
        int fromIndex = getThisIndex(revisions);

        moveTo(revisions, fromIndex, fromIndex + 1);
    }

    private SignInfo[] retrieveSignInfo(String signInfoStorePath) throws Exception {
        Vector<SignInfo> signinfos = new Vector<SignInfo>();

        // Get the system store
        SignInfoStore sigstore = SignInfoStore.getInstance();

        // <<<<<< Search the database for the URI
        Signer[] webappSigners = getWebAppSigners(sigstore, signInfoStorePath);
        for (int s = 0; s < webappSigners.length; s++) {
            // Validate the certificate and signature read from
            // the database, loop if more than one found
            SignInfo[] signinfoFound = sigstore.retreiveSignInfo(signInfoStorePath, null, null, webappSigners[s]);
            for (int i = 0; i < signinfoFound.length; i++) {
                signinfos.add(signinfoFound[i]);
            }
        }
        return signinfos.toArray(new SignInfo[signinfos.size()]);
    }

    private Vector<ESDocRevision> getSortedRevisions() throws Exception {

        ESDocRecord record = getRecord();

        Vector<ESDocRevision> revisions = latestfromRecord(record, null);
        Comparator<ESDocRevision> comparator = RevisionComparatorFactory.getRevisionComparator(record);
        Collections.sort(revisions, comparator);

        return revisions;
    }

    private int getThisIndex(Vector<ESDocRevision> revisions) throws Exception {
        int index = 0;

        boolean setRank = false;
        for (int i = 0; i < revisions.size(); i++) {
            ESDocRevision revision = revisions.get(i);
            if (i == 0 && revision.getRank() == 0) {
                // ther is never sort of this revision collection
                setRank = true;
            }
            if (setRank) {
                // set the rank af all revision of this record
                revision.setRank(i + 1);
                revision.updateRevision();
            }
            if (this.getId().equals(revision.getId())) {
                // the revision to move is founded
                index = i;
            }
        }

        return index;
    }

    private void moveTo(Vector<ESDocRevision> revisions, int fromIndex, int toIndex) throws Exception {
        if (toIndex >= revisions.size() || toIndex < 0) {
            toIndex = revisions.size() - 1;
        }

        if (fromIndex != toIndex) {

            ESDocRecord record = getRecord();
            String uri = record.getUri();
            try (AtomicExecution mono = AtomicExecution.monoJVM(GLOBAL_SIGNATURE, uri, "");
                    AtomicExecution multi = AtomicExecution.multiJVM(GLOBAL_SIGNATURE, uri, "")) {

                ESDocRevision revisiontoMove = revisions.get(fromIndex);
                revisiontoMove.setRank(revisions.get(toIndex).getRank());
                revisiontoMove.updateRevision();

                if (toIndex > fromIndex) {
                    ESDocRevision revision;

                    for (int i = fromIndex + 1; i <= toIndex; i++) {
                        revision = revisions.get(i);

                        revision.setRank(revision.getRank() - 1);
                        revision.updateRevision();
                    }
                }
                else {
                    ESDocRevision revision;
                    for (int i = toIndex; i < fromIndex; i++) {
                        revision = revisions.get(i);

                        revision.setRank(revision.getRank() + 1);
                        revision.updateRevision();
                    }
                }

                RecordSigner recordSigner = new RecordSigner(record);
                recordSigner.updateGlobalSignatureAfterMove();
            }
            catch (Exception t) {
                throw t;
            }
        }
    }

    private static class Messages {
        Vector<Message> messags;

        public Messages() {
            super();
            messags = new Vector<Message>();
        }

        public String toString() {
            String message = "";
            if (messags.size() > 0) {
                message = messags.toString();
            }
            return message;
        }

        public void addWarning(String msgcode, String[] args) {
            // A null pointer exception has a message null
            if (msgcode == null) {
                msgcode = "";
            }
            Message message = new Message(Type.WARNING, msgcode, args);
            messags.add(message);
        }

        public void addError(String msgcode, String[] args) {
            // A null pointer exception has a message null
            if (msgcode == null) {
                msgcode = "";
            }
            Message message = new Message(Type.ERROR, msgcode, args);
            messags.add(message);
        }

        public static class Type {
            public static final int       ERROR   = 0;

            public static final int       WARNING = 1;

            private static final String[] CODES   = { "ERROR", "WARNING" };
        }

        public boolean isEmpty() {
            return messags.isEmpty();
        }

        public boolean hasError() {
            boolean bReturn = false;
            for (int i = 0; i < messags.size(); i++) {
                if (messags.get(i).type == Type.ERROR) {
                    bReturn = true;
                    break;
                }
            }
            return bReturn;
        }

        public static class Message {
            int      type;
            String   msgcode;
            String[] args;

            public Message(int type, String msgcode, String[] args) {
                super();
                this.type = type;
                this.msgcode = msgcode;
                this.args = args;
            }

            public String toString() {
                return Type.CODES[type] + " : " + clsMessage.buildMessageString(msgcode, args, clsStaticData.strDefaultLang);
            }
        }
    }

    public static class AuthorizedExtensions {
        private long                        timeToUpdate;
        private String                      xmlExtensions;
        private HashMap<String, String>     extensions;

        private static AuthorizedExtensions uniqueInstance = null;

        private AuthorizedExtensions() {
            extensions = new HashMap<String, String>();
        }

        private static synchronized AuthorizedExtensions getInstance() {
            if (uniqueInstance == null) {
                uniqueInstance = new AuthorizedExtensions();
            }
            return uniqueInstance;
        }

        public static boolean isAuthorized(String extension, boolean full) {
            return AuthorizedExtensions.getInstance().pIsAuthorized(extension, full);
        }

        private synchronized boolean pIsAuthorized(String extension, boolean full) {
            boolean bRet = true;

            String checkFileFormat = CoreService.getInstance().getParamValue("CheckFileFormat",
                                                                             "no");
            if (!checkFileFormat.equalsIgnoreCase("no")) {
                bRet = false;
                if (extension != null) {
                    long currentTime = System.currentTimeMillis();
                    if (currentTime > timeToUpdate) {

                        timeToUpdate = currentTime + 15 * 1000;
                        String fileFormatList = CoreService.getInstance().getParamValue(CoreService.PARAM_FILE_FORMAT_LIST);
                        if (!fileFormatList.equals(xmlExtensions)) {
                            xmlExtensions = fileFormatList;
                            parseXML();
                        }
                    }
                    bRet = extensions.containsKey(extension.toUpperCase());

                    if (!bRet && !full && checkFileFormat.equalsIgnoreCase("signal")) {
                        bRet = true;
                    }
                }
            }
            return bRet;
        }

        private void parseXML() {
            extensions.clear();

            clsJDOM jdom = new clsJDOM(xmlExtensions);
            Element root = jdom.getRootElement();

            List<Element> eltsExtension = root.getChildren("extension");
            for (int i = 0; i < eltsExtension.size(); i++) {
                String ext = eltsExtension.get(i).getTextTrim();
                extensions.put(ext.toUpperCase(), "");
            }
        }
    }

    /**
     * Get the list of revisions from the document path or uri.
     * 
     * @param uri
     *            The path or the uri of the document
     * @return Vector<ESDocRevision>
     * @throws Exception
     */
    public static Vector<ESDocRevision> getRevisionsDatasetFromURIs(String uri) throws Exception {
        Vector<RevisionDataSet> rdslist = null;
        Vector<ESDocRevision> vectDocRev = new Vector<ESDocRevision>();
        String scheme = URISolver.getScheme(uri);
        // if theire is a schema, get the revisions from the docpath, otherwise get the revision
        // from the full path
        if (scheme.length() == 0) {
            rdslist = RevisionDataSetManagerImpl.getRevisionsDatasetFromFullPath(uri);
        }
        else {
            rdslist = RevisionDataSetManagerImpl.getRevisionsDatasetFromDocPath(uri);
        }
        for (int i = 0; i < rdslist.size(); i++) {
            vectDocRev.add(new ESDocRevision(rdslist.get(i)));
        }
        return vectDocRev;
    }

    /**
     * Build an uri GETDOCS from the current revision.<br/>
     * Exemple: getdocs:///DocMapCSDOCS.dPortal/7
     *
     * @return An URI GETDOCS
     * @throws Exception
     */
    public GETDOCS getURIGETDOCS() throws Exception {
        return (GETDOCS) URISolver.resolve(getFileName(ESDoc.FILENAMETYPE_GETDOCS));
    }
}
