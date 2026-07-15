package es.cls.core.db;
import java.io.InputStream;
import java.security.PublicKey;
import java.security.cert.Certificate;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import org.jdom.Element;

import es.cls.bam.bamTools42013;
import es.cls.core.CoreService;
import es.cls.core.clsMessage;
import es.cls.core.clsStaticData;
import es.cls.core.db.RecordSigner.VerifyState.Error.Type;
import es.cls.core.db.RecordSigner.VerifyState.Status;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.Base64String;
import es.cls.core.tools.ESInteractiveException;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocRecord;
import es.cls.doc.ESDocRevision;
import es.cls.pki.PKI;
import es.cls.pki.PKIException;
import es.cls.pki.PKISignWebAppCore;
import es.cls.pki.SignInfo;
import es.cls.pki.SignInfoStore;
import es.cls.pki.Signer;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.cls.uri.driver.GETDOCS;
import es.cls.uri.driver.SIG;

/**
* <br/>$Revision: 1.42 $
* <br/>$Date: 2016/01/07 08:44:17 $
*/

public class RecordSigner {

    /**
     * Exception class
     *
     */
    public class RecordUnicityException extends ESInteractiveException {

        public RecordUnicityException(int intErrCode, String strMsgCode, Object[] msgArgs) {
            super(intErrCode, strMsgCode, msgArgs);
        }

        public RecordUnicityException(String strMsgCode, Object[] msgArgs) {
            super(strMsgCode, msgArgs);
        }
    }

    /**
     * Structure for signature informations and signed uris
     *
     */
    public static class SignInfoUris {
    	protected static final String SIGNATURE_GLOBAL = "SIGNATURE_GLOBAL";
    	protected static final String SIGNATURE_RECORD = "SIGNATURE_RECORD";
    	protected static final String SIGNATURE_DOCUMENT = "SIGNATURE";
    	
        SignInfo signinfo;

        String[] uris;

        public SignInfoUris(SignInfo signinfo, String[] uris) {
            super();
            this.signinfo = signinfo;
            this.uris = uris;
        }

        public SignInfo getSigninfo() {
            return signinfo;
        }

        public String[] getUris() {
            return uris;
        }

        public Element toJDOM(String name) throws PKIException {
            Element eltRoot = new Element(name);

            Element eltSignInfo = signinfo.toJDOM();
            eltRoot.addContent(eltSignInfo);

            Element eltUris = new Element("Uris");
            eltRoot.addContent(eltUris);
            for (int i = 0; i < uris.length; i++) {
                Element eltUri = new Element("Uri");
                eltUri.setText(uris[i]);
                eltUris.addContent(eltUri);
            }

            return eltRoot;
        }

    }

    private static final String MODE_INSERT = "INSERT";
    private static final String MODE_UPDATE = "UPDATE";
    private static final String MODE_ALL    = "ALL";

    private Record.StructRcd    recrd;
    private static Signer       webappSigner;
    private DBUtil              dbData;

    /**
     * build a RecordSigner with a Record.structRcd instance
     *
     * @param record the record associated
     * @param dbdata database instance
     */
    public RecordSigner(Record.StructRcd record, DBUtil dbdata) {
        recrd = record;
        webappSigner = null;
        dbData     = dbdata;
    }

    /**
     * build a RecordSigner with a database name, table name , code
     *
     * @param dbname
     *            the record data base name
     * @param tableName
     *            the record data table name
     * @param code
     *            the record key
     */
    public RecordSigner(String dbname, String tableName, String code) {
        recrd = new Record.StructRcd(dbname, tableName, code);
        webappSigner = null;
        dbData     = null;
    }

    /**
     * build a RecordSigner with a document record
     *
     * @param record
     *            the record associated
     */
    public RecordSigner(ESDocRecord record) {
        recrd = new Record.StructRcd( record.getDBName(), record.getTableName(), record.getRecordKey());
        webappSigner = null;
        dbData     = null;
    }

    /**
     * Check record unicity content.</br> Verify if one record has the same values in unicity
     * columns defined in description table.
     *
     * @throws Exception
     */
    public void checkUnicity() throws Exception {
        if (checkUnicityContent()) {
            Vector<DBUtil.Field> fields = getFields();

            // Verify if signature exists
            Vector<String> uriList = new Vector<String>();
            uriList = searchRecordFromFields(fields);

            if (uriList.size() > 0) {
                throw new RecordUnicityException("RecordContentAlreadyexists", new String[] { uriList.toString(), toString() });
            }
        }
    }

    /**
     * Verify record signature.<br/> If global signature mode is active, verify record, documents
     * and global signature
     *
     * @return true if there is no errors verify signature, false otherwise
     * @throws Exception
     */
    public boolean isVerified() throws Exception {
        VerifyState verify = getVerifiedState();
        return !verify.hasErrors();
    }

    /**
     * Return the record signature status. if global signature mode is active, add informations
     * errors {@link Type} if global is not verified
     *
     *
     * @return the verify status {@link RecordSigner.VerifyState.Status}
     *
     */
    public VerifyState getVerifiedState() {
        VerifyState verify = new VerifyState(Status.VERIFIED_NO_SIGNATURE);




        try {
            SignInfoStore sigstore = getSignInfoStore();
            if (sigstore != null) {

                if (isSignatureGlobal()) {

                    SignInfo signinfoGlobal = getGlobalSigninfo(sigstore);
                    // Verify global signature
                    if (signinfoGlobal != null) {
                        verify.setStatus(Status.VERIFIED_TRUE);

                        String uriGlobal = sigstore.toURI(signinfoGlobal);
                        Vector<String> uris = getSignedURIs(sigstore, signinfoGlobal);
                        try {
                            verifySignature(uris, signinfoGlobal);
                        }
                        catch (Exception e) {
                            clsStaticData.tra.error( e.getMessage(), e );
                            verify.addError(Type.SIGNATURE_GLOBAL, uriGlobal, uris);
                        }

                        Vector<String> signedURIs = new Vector<String>();
                        // Search all attached documents and get their signinfo store path
                        Vector<String> currentSignedURIs = getCurrentSignedURIs();

                        // Verify record and documents signature
                        for (int i = 0; i < uris.size(); i++) {
                            String sigURI = uris.get(i);
                            SIG sig = (SIG) URISolver.resolve(sigURI);
                            SignInfo signInfo = sigstore.retreiveSignature(Integer.parseInt(sig.getElement()));

                            Vector<String> urisRD = getSignedURIs(sigstore, signInfo);
                            String uriRD = urisRD.get(0);
                            signedURIs.add(uriRD);
                            try {
                                verifySignature(urisRD, signInfo);
                            }
                            catch (PKIException e) {
                                clsStaticData.tra.error( e.getMessage(), e );
                                if (i == 0) {
                                    verify.addError(Type.SIGNATURE_RECORD, sigURI, urisRD);
                                }
                                else {
                                    verify.addError(Type.SIGNATURE_DOCUMENT, sigURI, urisRD);
                                }
                            }

                            if (i > 0) {
                                if (!currentSignedURIs.contains(uriRD)) {
                                    verify.addError(Type.DOCUMENT_DELETED, sigURI, urisRD);
                                }
                            }
                        }

                        for (int i = 0; i < currentSignedURIs.size(); i++) {
                            String sigURI = currentSignedURIs.get(i);
                            if (!signedURIs.contains(sigURI)) {
                                verify.addError(Type.DOCUMENT_ADDED, sigURI, null);
                            }
                        }

                    }
                }
                // Verify only record signature
                else {
                    SignInfo signinfoRecord = getRecordSigninfo(sigstore);
                    if (signinfoRecord != null) {
                        String uriRecord = sigstore.toURI(signinfoRecord);
                        Vector<String> uris = getSignedURIs(sigstore, signinfoRecord);
                        if (signinfoRecord != null) {
                            try {
                                verifySignature(uris, signinfoRecord);
                                verify.setStatus(Status.VERIFIED_TRUE);
                            }
                            catch (PKIException e) {
                                verify.addError(Type.SIGNATURE_RECORD, uriRecord, uris);
                            }

                        }
                    }
                }
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
            verify.setStatus(Status.VERIFIED_FALSE);
        }
        return verify;
    }

    /**
     * Verify the document signature, and verify if it is in global signature. if global signature
     * mode is inactive, ere is no search for document signature.
     *
     * @param revision
     *            the document to verify with it's signature
     * @return verify status : {@link Status}
     *
     * @throws Exception
     */
    public VerifyState getDocumentVerifiedState(ESDocRevision revision) throws Exception {
        VerifyState verify = new VerifyState(Status.VERIFIED_NO_SIGNATURE);

        SignInfoStore sigstore = getSignInfoStore();
        if (sigstore != null) {
            if (isSignatureGlobal()) {
                SignInfo signinfoGlobal = getGlobalSigninfo(sigstore);
                if (signinfoGlobal != null) {
                    verify.setStatus(Status.VERIFIED_FALSE);
                    SignInfo signinfoDoc = getDocumentSigninfo(sigstore, revision);
                    if (signinfoDoc != null) {
                        try {
                            verifySignature(sigstore, signinfoDoc);

                            // verify if document signature is one signed uris of global signature
                            SignInfo[] signinfos = sigstore.retreiveSignInfo(sigstore.toURI(signinfoDoc), null, null, getWebappSigner());
                            for (int i = 0; i < signinfos.length; i++) {
                                if (signinfos[i].getSignatureKey() == signinfoGlobal.getSignatureKey()) {
                                    verify.setStatus(Status.VERIFIED_TRUE);
                                    break;
                                }
                            }
                        }
                        catch (Exception e) {
                            verify.setStatus(Status.VERIFIED_FALSE);
                        }
                    }
                }
            }
        }
        return verify;
    }

    /**
     * Sign and store the record signature.</br> If global signature mode is active, delete old
     * record signature and put the new one in global signature.
     *
     * @throws Exception
     */
    public void signAndStore() throws Exception {
        signAndStore(false);
    }

    /**
     * Sign record and store signature.<br/> If global signature mode is active, sign all documents
     * and generate a global signature with record signature and documents signature.
     *
     * @param signDocuments
     *            if you want to resign all documents.<br/> Not used if global signature is inactive
     * @throws Exception
     */
    public void signAndStore(boolean signDocuments) throws Exception {
        SignInfoStore sigstore = getSignInfoStore();
        if (sigstore != null) {
            if (isSignatureGlobal()) {
                // build and store record and documents signatures
                Vector<String> sigURIs = getSignedURIs(sigstore, signDocuments);

                // Store global signature
                storeGlobalSignature(sigstore, sigURIs);
            }
            else {
                signRecord(sigstore);
            }

        }
    }

    /**
     * Build a signature with a record
     *
     * @return a byte array created by ESDB driver
     * @throws Exception
     */
    public byte[] signRecord() throws Exception {
        Vector<DBUtil.Field> fields = getFields();

        String content = ESDB.buildContent(getMasterTableDesc(), fields);
        InputStream instream = ESDB.getStream(content);

        // Sign a document
        byte[] signature = PKISignWebAppCore.sign(instream);

        return signature;
    }

    /**
     * Delete Record signature.</br> If global signature mode is active, delete global
     * signature.</br>
     *
     * @throws Exception
     */
    public void deleteRecordSignatures() throws Exception {
        SignInfoStore sigstore = getSignInfoStore();

        if (sigstore != null) {
            if (isSignatureGlobal()) {
                SignInfo signinfoGlobal = getGlobalSigninfo(sigstore);
                if (signinfoGlobal != null) {
                    if (true) {
                        String[] signedURIs = sigstore.getSignedURIs(signinfoGlobal);

                        for (String uri : signedURIs) {

                            SignInfo[] signinfoFound = sigstore.retreiveSignInfo(uri, null, null, getWebappSigner());
                            if (signinfoFound.length == 1) {
                                SIG sig = (SIG) URISolver.resolve(uri);
                                sigstore.deleteSignature(Integer.parseInt(sig.getElement()));
                            }


                        }
                    }
                    sigstore.deleteSignature(signinfoGlobal.getSignatureKey());
                }
            }
            sigstore.deleteSignatures(getURI());
        }
    }

    /**
     * If global signature mode is active, replace old content signature with new document signature
     * and rebuild a global signature. </br>
     *
     * @param newrevision
     *            document to add in global signature
     * @param oldSignInfoStorePath
     *            content to remove in global signature
     * @throws Exception
     */
    public void updateDocSignature(ESDocRevision newrevision, String oldSignInfoStorePath) throws Exception {
        SignInfoStore sigstore = getSignInfoStore();
        if (sigstore != null) {
            if (isSignatureGlobal()) {
                // Search record signature
                SignInfo signinfoDoc = retrieveSignInfo(sigstore, oldSignInfoStorePath);

                if (signinfoDoc != null) {
                    SignInfo[] signinfosGlobal = sigstore.retreiveSignInfo(sigstore.toURI(signinfoDoc), null, null, getWebappSigner());
                    for (int i = 0; i < signinfosGlobal.length; i++) {
                        // retrieve recor
                        String signedURI = sigstore.getSignedURIs(signinfosGlobal[i])[0];
                        SIG sig = (SIG) URISolver.resolve(signedURI);
                        SignInfo signinfo = sigstore.retreiveSignature(Integer.parseInt(sig.getElement()));
    
                        String esdbURI = sigstore.getSignedURIs(signinfo)[0];
                        RecordSigner rs = new RecordSigner(new ESDocRecord(esdbURI));
                        Vector<String> sigURIs = rs.getSignedURIs(sigstore, newrevision, oldSignInfoStorePath);
    
                        rs.storeGlobalSignature(sigstore, sigURIs);
                    }
                }
                else {
                    RecordSigner rs = new RecordSigner(newrevision.getRecord());
                    rs.signAndStore(true);
                    
                }
            }
        }

    }

    /**
     * If global signature mode is active, replace old document signature with new document
     * signature and rebuild a global signature. </br>
     *
     *
     * @param newrevision
     *            document to add in global signature
     * @param oldrevision
     *            document to remove in global signature
     * @throws Exception
     */
    public void updateDocSignature(ESDocRevision newrevision, ESDocRevision oldrevision) throws Exception {
        SignInfoStore sigstore = getSignInfoStore();
        if (sigstore != null) {
            if (isSignatureGlobal()) {


                    // build and store record signature
                    Vector<String> sigURIs = getSignedURIs(sigstore, newrevision, oldrevision);

                    // Store global signature
                    storeGlobalSignature(sigstore, sigURIs);



            }
        }
    }

    /**
     * If global signature mode is active, search record and document signature and rebuild a global
     * signature. </br>
     *
     * @throws Exception
     */
    public void updateGlobalSignatureAfterMove() throws Exception {
        SignInfoStore sigstore = getSignInfoStore();
        if (sigstore != null) {
            if (isSignatureGlobal()) {

                // build and store record signature
                Vector<String> sigURIs = retrieveSignedURIs(sigstore);

                // Store global signature
                storeGlobalSignature(sigstore, sigURIs);
            }
        }

    }

    /**
     * If global signature mode is active, remove old document signature and rebuild a global
     * signature. </br>
     *
     * @param oldrevsion
     * @throws Exception
     */
    public void deleteDocSignature(ESDocRevision oldrevsion) throws Exception {
        SignInfoStore sigstore = getSignInfoStore();
        if (sigstore != null) {
            if (isSignatureGlobal()) {
                // build and store record signature
                Vector<String> sigURIs = getSignedURIs(sigstore, null, oldrevsion);

                // Store global signature
                storeGlobalSignature(sigstore, sigURIs);
            }
        }
    }

    /**
     * Search global signature on current store record for current webapp certificate.
     *
     * @return the global signature, null otherwise
     * @throws Exception
     */
    public SignInfoUris getSignInfoGlobal() throws Exception {
        SignInfoUris signinfoUrisGlobal = null;

        SignInfoStore sigstore = getSignInfoStore();
        if (sigstore != null) {
            SignInfo signinfoGlobal = getGlobalSigninfo(sigstore);
            if (signinfoGlobal != null) {
                String[] uris = sigstore.getSignedURIs(signinfoGlobal);
                signinfoUrisGlobal = new SignInfoUris(signinfoGlobal, uris);
            }
        }
        return signinfoUrisGlobal;
    }

	/**
     * Search record signature on current store record for current webapp certificate.
     *
     *
     * @return the record signature, null otherwise
     * @throws Exception
     */
    public SignInfoUris getSignInfoRecord() throws Exception {
        SignInfoUris signinfoUrisRecord = null;

        SignInfoStore sigstore = getSignInfoStore();
        if (sigstore != null) {
            // Search record signature
            SignInfo signinfoRecord = getRecordSigninfo(sigstore);
            if (signinfoRecord != null) {
                String[] uris = sigstore.getSignedURIs(signinfoRecord);
                signinfoUrisRecord = new SignInfoUris(signinfoRecord, uris);
            }
        }
        return signinfoUrisRecord;
    }

    /**
     * Search document signature on current store record for current webapp certificate.
     *
     * @param revision
     *            the document
     * @return the document signature, null otherwise
     * @throws Exception
     */
    public SignInfoUris getSignInfoDocument(ESDocRevision revision) throws Exception {
        SignInfoUris signinfoUrisDoc = null;

        SignInfoStore sigstore = getSignInfoStore();
        if (sigstore != null) {
            SignInfo signinfoDoc = getDocumentSigninfo(sigstore, revision);
            if (signinfoDoc != null) {
                String[] uris = sigstore.getSignedURIs(signinfoDoc);
                signinfoUrisDoc = new SignInfoUris(signinfoDoc, uris);
            }
        }
        return signinfoUrisDoc;
    }
    
    /**
     * Search document signature.</br>
     * First search with global signature.</br>
     * If no signature founded, search simple document signatures.
	 * @param docrev 
     * 
     * @param rs        a record signer    
     * @param docrev    a document revision      
     * @return          the document signatures if exists, null otherwise.
     * @throws Exception
     */
    private SignInfoUris[] retrieveSignInfoDocument(ESDocRevision docrev) throws Exception{
        SignInfoUris[] signinfosUris = null;
        
        SignInfoUris signinfoUris = getSignInfoDocument(docrev);
        if (signinfoUris != null) {
            signinfosUris = new SignInfoUris[] {signinfoUris};
        }
        else {
            signinfosUris = docrev.retrieveSignInfoURIsDocument();
        }
        return signinfosUris;
    }
    
    /**
     * Jdom of global sign info
     * @return Element
     * @throws Exception
     */
    public Element signInfoGlobalToJdom() throws Exception {
    	SignInfoUris signInfo = getSignInfoGlobal();
		return signInfoToJdom(SignInfoUris.SIGNATURE_GLOBAL, signInfo);
    }
    /**
     * Jdom of record sign info
     * @return Element
     * @throws Exception
     */
    public Element signInfoRecordToJdom() throws Exception {
    	SignInfoUris signInfo = getSignInfoRecord();
		return signInfoToJdom(SignInfoUris.SIGNATURE_RECORD, signInfo);
    }
    /**
     * Jdom of document revision sign info
     * @param revision
     * @returnElement
     * @throws Exception
     */
    public List<Element> signInfoDocumentToJdom(ESDocRevision revision) throws Exception {
    	List<Element> ret = null;
    	SignInfoUris[] signInfos = retrieveSignInfoDocument(revision);
    	if (signInfos.length>0) {
    		ret = new ArrayList<>();
	    	for (SignInfoUris signInfo:signInfos) {
	    		ret.add(signInfoToJdom(SignInfoUris.SIGNATURE_DOCUMENT, signInfo));
	    	}
    	}
		return ret;
    }
    private Element signInfoToJdom(String name, SignInfoUris signInfo) throws PKIException {
		Element ret = null;
		if (signInfo!=null) {
			ret = signInfo.toJDOM(name);
		}
		return ret;
	}

    private boolean isSignatureGlobal() {
        return CoreService.getInstance().getParamBoolValue("GlobalSignature", false);
    }

    private Vector<String> getSignedURIs(SignInfoStore sigstore, SignInfo signinfo) throws Exception {
        Vector<String> uris = new Vector<String>();

        String[] signedURIs = sigstore.getSignedURIs(signinfo);
        for (int i = 0; i < signedURIs.length; i++) {
            uris.add(signedURIs[i]);
        }
        return uris;
    }

    private static SignInfo retrieveSignInfo(SignInfoStore sigstore, String uri) throws Exception {
        SignInfo signinfo = null;

        SignInfo[] signinfoFound = sigstore.retreiveSignInfo(uri, null, null, getWebappSigner());
        int signinfoFoundNb = signinfoFound.length;
        if (signinfoFoundNb >= 1) {
            signinfo = signinfoFound[0];
            if (signinfoFoundNb > 1) {
                clsStaticData.tra.warn("Retrieve (" + signinfoFoundNb + ")" + "for uri : '" + uri + "'");
            }
        }
        return signinfo;
    }

    private static Signer getWebappSigner() throws Exception {
        if (webappSigner == null) {
            webappSigner = new Signer(PKI.STORE_WEBAPP, PKISignWebAppCore.ALIAS_WEBAPP);
        }
        return webappSigner;
    }

    private Vector<String> searchRecordFromFields(Vector<DBUtil.Field> fields) throws Exception {
        Vector<String> uriList = new Vector<String>();

        DBUtil db = null;
        ResultSet rs = null;

        TableDesc tdesc = getTableDesc();

        if (fields.size() > 0) {
            
            List<DBUtil.Field> unicityFields = getUnicityFields(tdesc, fields);
            if (unicityFields.size()==0 && !tdesc.getDBTable().equals(tdesc.getTableName())) {
                TableDesc tdescDBTable = new TableDesc(tdesc.getDBName(), tdesc.getDBTable());
                unicityFields = getUnicityFields(tdescDBTable, fields);
            }

            String stmt = getStatement(tdesc, unicityFields);

            if (stmt != null) {
                try {
                    if (this.dbData != null) {
                        db = this.dbData;
                    }
                    else {
                      db = new DBUtil(tdesc.getDBName());
                    }

                    DBUtil.Field field = new DBUtil.Field(tdesc.getUKField(), null);
                    Vector<DBUtil.Field> fieldsRS = new Vector<DBUtil.Field>();
                    fieldsRS.add(field);
                    
                    //filter added to allow unicity insert records based on the filter if same table is used for different nodes
                    es.cls.core.sysobjects.Filter esFilter = new es.cls.core.sysobjects.Filter();
                    String query = esFilter.getFilter(CurrentESSession.getUserCode(), es.cls.core.sysobjects.Filter.STR_FILTER_TYPE_SQL, tdesc.getDBName(), tdesc.getTableName());
                    if(query != null && query.trim().length()>0){
                    	rs = db.execQueryPrepareStatement(tdesc.getTableName(), stmt +" and "+query, unicityFields);
                    }else{
                    	rs = db.execQueryPrepareStatement(tdesc.getTableName(), stmt, unicityFields);
                    }

                    ResultSetMetaData rsmd = rs.getMetaData();

                    String msg = "";
                    int i = 0;
                    for (i = 0; rs.next(); i++) {
                        String uri = ESDB.toURI(tdesc.getDBName(),
                                                tdesc.getDBTable(),
                                                rs.getString(1));
                        uriList.add(uri);

                        // build message
                        msg += uri + " [";
                        for (int j = 2; j < rsmd.getColumnCount(); j++) {
                            if (j > 2) {
                                msg += ", ";
                            }
                            String colName = rsmd.getColumnName(j);
                            String colValue = rs.getString(j);

                            msg += colName + ":" + colValue;
                        }
                        msg += "]\n";
                    }
                    if (i > 1) {
                        msg = "Found " + i + " duplicates\n" + msg;
                    }
                    else if (i > 0) {
                        msg = "Found one duplicate\n" + msg;
                    }

                    if (msg.length() > 0) {
                        clsStaticData.tra.info(msg);
                    }

                }
                finally {
                    DBUtil.closeRS(rs);
                    if (this.dbData == null) {
                        DBUtil.close(db);
                    }
                }
            }
        }

        return uriList;
    }

    private Vector<DBUtil.Field> getUnicityFields(TableDesc tdesc, Vector<DBUtil.Field> fields) {

        Vector<DBUtil.Field> unicityFields = new Vector<DBUtil.Field>();

        for (int i = 0; i < fields.size(); i++) {
            DBUtil.Field field = fields.get(i);

            if (tdesc.isUnicityField(field.getName())) {
                unicityFields.add(field);
            }
        }
        return unicityFields;
    }

    private String getStatement(TableDesc tdesc, List<DBUtil.Field> fields) {
        String stmt = null;
        if (fields.size() > 0) {

            String filter = "";
            String fieldList = tdesc.getUKField();
            for (int i = 0; i < fields.size(); i++) {
                if (filter.length() > 0) {
                    filter += " and ";

                }
                DBUtil.Field field = fields.get(i);

                Object value = field.getValue();
                if ((value == null) || (value instanceof String && ((String) value).length() == 0)) {
                    filter += field.getName() + " IS NULL ";
                    fields.remove(i--);
                }
                else {
                    filter += field.getName() + "=?";
                }
                fieldList += "," + field.getName();
            }

            String code = getRecordCode();
            if (code != null) {
                filter += " and " + tdesc.getUKField() + "!=?";
                fields.add(new DBUtil.Field(tdesc.getUKField(), code));
            }
            stmt = "select " + fieldList + " from " + tdesc.getDBTable() + " where " + filter;
        }
        return stmt;
    }

    private Vector<ESDocRevision> getLastRevisions() throws Exception {
        Vector<ESDocRevision> lastRevisions = new Vector<ESDocRevision>();

        String code = getRecordCode();
        if (code != null) {
            ESDoc[] docs = ESDoc.fromRecord(recrd.getESDocRecord());
            for (int i = 0; i < docs.length; i++) {
                lastRevisions.add(docs[i].getLatestRevision());
            }
        }
        return lastRevisions;
    }

    private Vector<String> getCurrentSignedURIs() throws Exception {
        Vector<String> sigURIs = new Vector<String>();

        Vector<ESDocRevision> lastRevisions = getLastRevisions();
        for (int i = 0; i < lastRevisions.size(); i++) {
            ESDocRevision revision = lastRevisions.get(i);
            sigURIs.add(getSignInfoStorePath(revision));
        }
        return sigURIs;
    }

    private Vector<String> getSignedURIs(
                                         SignInfoStore sigstore,
                                         ESDocRevision newrevision,
                                         String oldStorepath) throws Exception {

        Vector<String> sigURIs = new Vector<String>();

        // get all signatures URI from global signature
        SignInfo signinfoGlobal = getGlobalSigninfo(sigstore);

        // make a document update on a record without signature
        if (signinfoGlobal == null) {
            if (newrevision != null) {
                sigURIs = getSignedURIs(sigstore, null, true);
            }
        }
        else {
            // Delete, replace or add revision
            if (oldStorepath != null) {
                oldStorepath = getSignInfoStorePath(oldStorepath);

                String[] signedURIs = sigstore.getSignedURIs(signinfoGlobal);

                int occ = 0;
                SignInfo signinfoToDelete = null;
                for (int i = 0; i < signedURIs.length; i++) {
                    String signedURI = null;
                    SIG sig = (SIG) URISolver.resolve(signedURIs[i]);
                    SignInfo signinfo = sigstore.retreiveSignature(Integer.parseInt(sig.getElement()));

                    if (sigstore.getSignedURIs(signinfo)[0].equals(oldStorepath)) {
                        // to take care of case when the same document is attach to the current
                        // record
                        // we need to replace only only one uri
                        if (occ == 0) {
                            signinfoToDelete = signinfo;
                            if (newrevision != null) {
                                signedURI = storeSignature(sigstore, newrevision);
                            }
                        }
                        else {
                            signedURI = signedURIs[i];
                        }
                        occ++;

                    }
                    else {
                        signedURI = signedURIs[i];
                    }

                    if (signedURI != null) {
                        sigURIs.add(signedURI);
                    }
                }
                if (signinfoToDelete != null) {
                    SignInfo[] signinfos = sigstore.retreiveSignInfo(sigstore.toURI(signinfoToDelete), null, null, getWebappSigner());
                    // the signature is only sign by the current global
                    if (signinfos.length == 1) {
                        // the current global contains it only one time, so delete it
                        if (occ == 1) {
                            sigstore.deleteSignature(signinfoToDelete.getSignatureKey());
                        }
                    }
                }

            }
            // Attachment
            else {
                sigURIs.addAll(getSignedURIs(sigstore, signinfoGlobal));
                sigURIs.add(storeSignature(sigstore, newrevision));
            }
        }
        return sigURIs;
    }

    private Vector<String> getSignedURIs(
                                         SignInfoStore sigstore,
                                         ESDocRevision newrevision,
                                         ESDocRevision oldrevision) throws Exception {
        String oldSignInfoStorePath = null;
        if (oldrevision != null) {
            oldSignInfoStorePath = oldrevision.getSignInfoStorePath();
        }
        return getSignedURIs(sigstore, newrevision, oldSignInfoStorePath);
    }

    private String getSignInfoStorePath(ESDocRevision revision) throws Exception {
        String path = revision.getSignInfoStorePath();

        return getSignInfoStorePath(path);
    }

    private String getSignInfoStorePath(String path) throws Exception {
        ESURI uri = URISolver.resolve(path);
        if (uri instanceof GETDOCS) {
            ESDocRevision rev = new ESDocRevision(uri.toString());
            path = rev.getSignInfoStorePath();
        }
        return path;
    }

    private Vector<String> getSignedURIs(
                                         SignInfoStore sigstore,
                                         SignInfo signinfoGlobal,
                                         boolean signDocuments) throws Exception {
        Vector<String> sigURIs = new Vector<String>();

        if (signDocuments || signinfoGlobal == null) {
            // rebuild all signatures and delete old ones
            sigURIs.addAll(signDocuments(sigstore));
        }
        else {
            // get all signatures URI from global signature
            String[] signedURIs = sigstore.getSignedURIs(signinfoGlobal);
            for (int i = 1; i < signedURIs.length; i++) {
                sigURIs.add(signedURIs[i]);
            }
        }
        // sign record and remove its old signature
        // be careful, resign record delete also the old global signature
        String sigURIRecord = signRecord(sigstore);
        sigURIs.add(0, sigURIRecord);

        return sigURIs;
    }

    private Vector<String> getSignedURIs(SignInfoStore sigstore, boolean signDocuments)
                                                                                       throws Exception {
        SignInfo signinfoGlobal = getGlobalSigninfo(sigstore);
        return getSignedURIs(sigstore, signinfoGlobal, signDocuments);
    }

    private String signRecord(SignInfoStore sigstore) throws Exception {
        byte[] signature = signRecord();

        String uri = getURI();
        SignInfo signinfo = getSignInfo(uri, signature);


        return storeSignature(sigstore, uri, signinfo, true);
    }

    private String storeSignature(SignInfoStore sigstore, ESDocRevision docrev) throws Exception {
        boolean delete = true;
        if (docrev.hasShared() || docrev.isReference()) {
            delete = false;
        }

        long lBegin = System.currentTimeMillis();

        String uri = docrev.getSignInfoStorePath();
        byte[] signature =  PKISignWebAppCore.sign(uri);

        SignInfo signinfo = getSignInfo(uri, signature);



        String sigUri =  storeSignature(sigstore, uri, signinfo, delete);
        long lEnd = System.currentTimeMillis();
        Base64String b64sig = new Base64String( signature ) ;

        bamTools42013.log42013Application_DocSign(docrev.getURIGETDOCS(), signinfo.getSigner().getAlias(), signinfo.getAlgorythm(), b64sig.toString(), (lEnd - lBegin));

        return sigUri;
    }

    private SignInfo getSignInfo(String uri, byte[] signature)
            throws Exception, PKIException {
        Certificate[] chain = PKISignWebAppCore.getCertificationChain();
        SignInfo signinfo = new SignInfo(
                PKISignWebAppCore.ALIAS_WEBAPP,
                uri,
                signature,
                chain,
                null,
                new Date());
        return signinfo;
    }

    private String storeSignature(
                                  SignInfoStore sigstore,
                                  String uri,
                                  SignInfo signinfo,
                                  boolean delete) throws Exception {



        // remove old signatures
        if (delete) {
            sigstore.deleteSignatures(uri);
        }
        return sigstore.store(uri, signinfo);


    }

    private void storeGlobalSignature(SignInfoStore sigstore, Vector<String> uris) throws Exception {

         // build global signature
            byte[] signature = signRecordGlobal(sigstore, uris);

            // Store global signature
            storeGlobalSignature(sigstore, uris, signature);

   }





    private void storeGlobalSignature(SignInfoStore sigstore, Vector<String> uris, byte[] signature)
                                                                                                    throws Exception {
        if (uris.size() > 0) {
            Certificate[] chain = PKISignWebAppCore.getCertificationChain();
            SignInfo signinfo = new SignInfo(
                    PKISignWebAppCore.ALIAS_WEBAPP,
                    uris,
                    signature,
                    chain,
                    null,
                    new Date());

            sigstore.store(uris, signinfo);
        }
    }

    private  byte[] signRecordGlobal(SignInfoStore sigstore, Vector<String> uris) throws Exception {
        byte[] signature = null;
        // Delete global signature
        if (uris.size() > 0) {
            SignInfo signinfoRecord = getRecordSigninfo(sigstore);

            sigstore.deleteSignatures(sigstore.toURI(signinfoRecord));

            Object sig = PKISignWebAppCore.signBegin();
            for (int i = 0; i < uris.size(); i++) {
                String uri = uris.get(i);

                PKISignWebAppCore.signAdd(sig, uri);
            }
            signature = PKISignWebAppCore.signEnd(sig);

        }
        return signature;
    }

    private SignInfo getGlobalSigninfo(SignInfoStore sigstore) throws Exception {
        SignInfo signinfoGlobal = null;

        // Search record signature
        SignInfo signinfoRecord = getRecordSigninfo(sigstore);



        if (signinfoRecord != null) {
            // Search global signature
            String sigURIRecord = sigstore.toURI(signinfoRecord);
            signinfoGlobal = retrieveSignInfo(sigstore, sigURIRecord);
        }
        return signinfoGlobal;
    }

    private SignInfo getRecordSigninfo(SignInfoStore sigstore) throws Exception {
        SignInfo signinfoRecord = null;


        signinfoRecord = retrieveSignInfo(sigstore, getURI());

        return signinfoRecord;
    }

    private SignInfo getDocumentSigninfo(SignInfoStore sigstore, ESDocRevision revision)
                                                                                         throws Exception {
        SignInfo signInfoDoc = null;

        // Search doc signature
        signInfoDoc = retrieveSignInfo(sigstore, getSignInfoStorePath(revision));

        return signInfoDoc;
    }

    private Vector<String> signDocuments(SignInfoStore sigstore) throws Exception {
        Vector<String> sigURIs = new Vector<String>();

        Vector<ESDocRevision> lastestRevisions = getLastRevisions();
        for (int i = 0; i < lastestRevisions.size(); i++) {
            ESDocRevision revision = lastestRevisions.get(i);

            String sigURI = storeSignature(sigstore, revision);
            sigURIs.add(sigURI);
        }
        return sigURIs;
    }

    private Vector<DBUtil.Field> getFields() throws Exception {
        Vector<DBUtil.Field> vFields = new Vector<DBUtil.Field>();
        DBUtil.Field[] fieldList = null;

        String code = getRecordCode();
        TableDesc tdesc = getTableDesc();

        DBUtil db = null;
        boolean removemilliseconds = false;
        try {
            if (this.dbData != null) {
                db = this.dbData;
            }
            else {
              db = new DBUtil(tdesc.getDBName());
            }
            // update record
            if (code != null) {
                fieldList = db.getFieldList(tdesc.getDBName(), tdesc.getTableName(), code);
            }
            // insert record
            else {
                fieldList = db.getFieldList(tdesc.getDBName(), tdesc.getTableName());
            }
            //informix and sqlserver can't save milliseconds
            if (db.getJDBCDriverInfo().isInformix() || db.getJDBCDriverInfo().isMySql()) {
                removemilliseconds = true;
            }

        }
        finally {
            if (this.dbData == null) {
                DBUtil.close(db);
            }
        }

        HashMap<String, DBUtil.Field> fields = new HashMap<String, DBUtil.Field>();
        for (int i = 0; i < fieldList.length; i++) {
            fields.put(fieldList[i].getName().toUpperCase(), fieldList[i]);
        }

        // add all modified values
        Hashtable<String, Object> htModified = recrd.getHtRcd();
        if (htModified != null) {
            Enumeration<String> fieldNames = htModified.keys();
            while (fieldNames.hasMoreElements()) {
                String fieldname = fieldNames.nextElement();

                DBUtil.Field field = fields.get(fieldname.toUpperCase());
                if (field != null) {
                    Object fieldValue = htModified.get(fieldname);

                    if (fieldValue instanceof java.util.Date && removemilliseconds) {
                        java.util.Date d = (java.util.Date) fieldValue;
                        if (d != null) {
                            Calendar c = Calendar.getInstance();
                            c.setTime(d);
                            c.set(Calendar.MILLISECOND, 0);
                            fieldValue = c.getTime();
                        }
                    }
                    if (fieldValue instanceof String) {
                        field.setValue(getTableDesc(), fieldValue);
                    }
                    else {
                        field.setValue(fieldValue);
                    }
                }
            }
        }

        Iterator<DBUtil.Field> itFields = fields.values().iterator();
        while (itFields.hasNext()) {
            vFields.add(itFields.next());
        }

        return vFields;
    }

    private SignInfoStore getSignInfoStore() throws Exception {
        SignInfoStore sigstore = null;
        TableDesc masterTdesc = getMasterTableDesc();

        String sigdataModulePrefix = masterTdesc.getSigdataModulePrefix();
        if (sigdataModulePrefix != null && sigdataModulePrefix.length() > 0) {
            
            String signdb, signprefix, datadb, dataprefix;
            
            if (sigdataModulePrefix.startsWith( "(" ) && sigdataModulePrefix.endsWith( ")" )) {
                // Grouped way to allow all tables of SignInfoStore in the same database
                sigdataModulePrefix = sigdataModulePrefix.substring( 1, sigdataModulePrefix.length() - 1 );
                signdb = masterTdesc.getDBName();
                signprefix = sigdataModulePrefix;
                datadb = masterTdesc.getDBName();
                dataprefix = sigdataModulePrefix;
            }
            else {
                // Original way to allow a signers table common to all several signatures databases
                signdb = clsStaticData.dPortalDBName;
                signprefix = "REC";
                datadb = masterTdesc.getDBName();
                dataprefix = sigdataModulePrefix;
            }                    
            
            sigstore = SignInfoStore.getInstance( signdb, signprefix, datadb, dataprefix );
        }
        return sigstore;
    }

    private TableDesc getTableDesc() throws Exception {
        TableDesc tdesc = new TableDesc(recrd.getDBName(), recrd.getTBName());

        String cvTableName = tdesc.getCompViewTableName();
        if (cvTableName != null && cvTableName.length() > 0) {
            tdesc = new TableDesc(tdesc.getDBName(), cvTableName);
        }
        return tdesc;
    }

    private TableDesc getMasterTableDesc() throws Exception {
        TableDesc tdesc = getTableDesc();
        return new TableDesc(tdesc.getDBName(), tdesc.getDBTable());
    }

    private String getURI() throws Exception {
        TableDesc tdesc = getMasterTableDesc();
        return ESDB.toURI(recrd.getDBName(), tdesc.getDBTable(), recrd.getUKValue());
    }

    private boolean checkUnicityContent() {
        boolean check = false;

        String checkUnicityContentMode = clsStaticData.getParamString("CheckUnicityContentOn", "");
        if (checkUnicityContentMode.equalsIgnoreCase(MODE_ALL)) {
            check = true;
        }
        else {
            check = checkUnicityContentMode.equals(getRecordMode());
        }

        return check;
    }

    private String getRecordMode() {
        String code = getRecordCode();
        return code != null ? MODE_UPDATE : MODE_INSERT;
    }

    private String getRecordCode() {
        String code = recrd.getUKValue();
        Hashtable<String, Object> htModified = recrd.getHtRcd();
        if (code == null) {
            if (htModified != null) {
                code = (String) htModified.get("#ukvalue#");
            }
        }
        return code;
    }

    private void verifySignature(Vector<String> uris, SignInfo signinfo) throws Exception {
        PublicKey signerPublickey = signinfo.validateCertificate();
        signinfo.verifySignature(uris, signerPublickey);
    }

    private void verifySignature(SignInfoStore sigstore, SignInfo signinfo) throws Exception {
        Vector<String> uris = getSignedURIs(sigstore, signinfo);
        verifySignature(uris, signinfo);
    }

    private Vector<String> retrieveSignedURIs(SignInfoStore sigstore) throws Exception {
        Vector<String> sigURIs = new Vector<String>();

        Vector<ESDocRevision> lastestRevisions = getLastRevisions();
        for (int i = 0; i < lastestRevisions.size(); i++) {
            ESDocRevision revision = lastestRevisions.get(i);

            SignInfo signinfDoc = getDocumentSigninfo(sigstore, revision);
            if (signinfDoc != null) {
                int key = sigstore.retreiveSignature(signinfDoc);
                sigURIs.add(sigstore.toURI(key));
            }
        }
        return sigURIs;
    }

    /**
     * This class represents the record signature verification result. It has a status and can have
     * errors
     *
     */
    public static class VerifyState {

        private int           status;

        private Vector<Error> errors;

        /**
         * This class list all signature verification status.
         */
        public static class Status {
            /** there is no signature to verify */
            public static final int       VERIFIED_NO_SIGNATURE = 0;

            /** the record signature verification is false */
            public static final int       VERIFIED_FALSE        = 1;

            /** the record signature verification is correct */
            public static final int       VERIFIED_TRUE         = 2;

            private static final String[] STATUS_CODES          = { "NO_SIGNATURE",
                                                                        "VERIFIED_FALSE",
                                                                        "VERIFIED_TRUE" };
        }

        /**
         * Contructor with a status {@link Status}
         *
         * @param status
         */
        private VerifyState(int status) {
            super();
            this.status = status;
            this.errors = new Vector<Error>();
        }

        /**
         * @return verify status {@link Status}
         */
        public int getStatus() {
            return this.status;
        }

        /**
         * @return verify status code
         */
        public String getStatusCode() {
            return Status.STATUS_CODES[this.status];
        }

        /**
         * @return all verify errors
         */
        public Error[] getErrors() {
            return errors.toArray(new Error[errors.size()]);
        }

        private void addError(int type, String uri, Vector<String> uris) {
            status = Status.VERIFIED_FALSE;
            errors.add(new Error(type, uri, uris));

        }

        private boolean hasErrors() {
            return !errors.isEmpty();
        }

        private void setStatus(int status) {
            this.status = status;
        }

        /**
         * This class represents a verify error it has a type and a message
         */
        public static class Error {

            int            type;

            String         siguri;

            Vector<String> signeduris;

            /**
             * This class list all verification error type.
             */
            public static class Type {
                /** The global signature is not verified */
                public static final int       SIGNATURE_GLOBAL   = 0;

                /** The record signature is not verified */
                public static final int       SIGNATURE_RECORD   = 1;

                /** The document signature is not verified */
                public static final int       SIGNATURE_DOCUMENT = 2;

                /** A document was added after signature */
                public static final int       DOCUMENT_ADDED     = 3;

                /** A document was removed after signature */
                public static final int       DOCUMENT_DELETED   = 4;

                private static final String[] TYPE_CODES         = { "SIGNATURE_GLOBAL",
                                                                         "SIGNATURE_RECORD",
                                                                         "SIGNATURE_DOCUMENT",
                                                                         "DOCUMENT_ADDED",
                                                                         "DOCUMENT_DELETED" };

                private static final String[] TYPE_MESSAGES      = {
                                                                         "SignatureGlobalIsNotVerified",
                                                                         "SignatureRecordIsNotVerified",
                                                                         "SignatureDocumentIsNotVerified",
                                                                         "DocumentAddedAfterSignature",
                                                                         "DocumentDeletedAfterSignature" };
            }

            private Error(int type, String siguri, Vector<String> signeduris) {
                this.type = type;
                this.siguri = siguri;
                this.signeduris = signeduris;
            }

            /**
             * @return error type {@link Type}
             */
            public int getType() {
                return this.type;
            }

            /**
             * @return error type code
             */
            public String getTypeCode() {
                return Type.TYPE_CODES[this.type];
            }

            /**
             * @return a error message for users
             */
            public String getLocalizeMessage() {
                return clsMessage.buildMessageString(Type.TYPE_MESSAGES[this.type], getMsgArgs());
            }

            /**
             * @return the signature uri which is not verified
             */
            public String getSigURI() {
                return this.siguri;
            }

            /**
             * @return an array of signature uri which are contained by the signature uri which is
             *         not verified
             */
            public Vector<String> getSignedURIs() {
                return this.signeduris;
            }

            private String[] getMsgArgs() {
                Vector<String> msgargs = new Vector<String>();
                msgargs.add(getSigURI());

                if (this.signeduris != null) {
                    msgargs.add(this.signeduris.toString());
                }
                return msgargs.toArray(new String[msgargs.size()]);
            }
        }
    }
}
