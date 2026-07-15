package es.cls.uri;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import org.jdom.Document;

import es.cls.bam.bamTools;
import es.cls.bam.actions.bamActionsESURI;
import es.cls.core.clsStaticData;
import es.cls.core.admin.Emergency;
import es.cls.core.fs.VFile;
import es.cls.core.provider.Providers;
import es.cls.core.provider.types.StorageRepository;
import es.cls.core.system.MutualExclude;
import es.cls.core.tag.TAGException;
import es.cls.core.tag.manager.ItagManager;
import es.cls.core.tools.Boolean3States;
import es.cls.core.tools.Base64String;
import es.cls.core.tools.HashMapES;
import es.cls.core.tools.xml.clsJDOM;
import es.cls.pki.PKICipherKeyStore;
import es.cls.pki.SignInfo;
import es.cls.pki.SignInfoStore;
import es.cls.pki.Signer;
import es.cls.pool.TmpFile;


/**
 * EverSuite URISolver: Base class for URI drivers<br/>
 *<br/>
 * http://www.gbiv.com/protocols/uri/rfc/rfc2396.html<br/>
 * http://www.ietf.org/rfc/rfc1808.txt<br/>
 *<br/>
 * ESURIDriver are often "net" URI starting with &lt;scheme&gt;://<br/>
 * The normal way is to consider a net URI having the format:<br/>
 *       <XMP><scheme>:<net-location>/<path-part></XMP><br/>
 *  with <XMP><net-location> = //<user>:<password>@<host>:<port></XMP><br/>
 *<br/>
 * If no net-location given as in <XMP><scheme>:///</XMP> the default is "localhost",
 *  allowing<br/>
 *      file:///C:\boot.ini<br/>
 *  to be equal to<br/>
 *      file://localhost/C:\boot.ini<br/>
 *<br/>
 * A set of methods are used as callbacks to allow ES-BIS traces and common operations like verify:<br/>
 *     getFileObject        <br/>
 *     getContent           <br/>
 *     getStream            <br/>
 *     putURI               <br/>
 *     putContent           <br/>
 *     putStream            <br/>
 *     replaceWithURI       <br/>
 *     replaceWithContent   <br/>
 *     replaceWithStream    <br/>
 *     delete               <br/>
 *     makeDirs             <br/>
 *     setAttributes        <br/>
 *     setAttribute         <br/>
 *     addSignature         <br/>
 *     deleteTempFile       <br/>
 * <br/>
 * These methods should be implemented only by the base class ESURIDriver.<br/>
 * All drivers should implement the method names prepended with "callback_"
 *  to allow ES-BIS traces to be recorded by the base class method.
 *
 *  <br/>$Revision: 1.70.2.1 $
 *  <br/>$Date: 2016/05/26 13:23:01 $
 */
public abstract class ESURIDriver implements ESURI {

    private static final String S_RUNTIME_EXCEPTION_MSG = "ESURI not initialized or not validated: ";
    private static final String S_PUT_URI_MSG = "putURI";
    private static final String S_REPLACE_WITH_URI_MSG = "replaceWithURI";
    private static final String S_VALIDATE_MSG = "Validate";

    private long putCacheTime;
    private StorageRepository repository;
    private String uRI;
    private boolean isNode;
    private HashMapES<String, String> driverInfo;
    private HashMapES<String, String> fileInfo;

    private TmpFile tmpFile;

    private Vector<String> uRIParts;
    private String schemePart;
    private int uRIMaxParts;
    private int elementIndex;
    private String delimiters;
    private long offset;
    private long length;
    private boolean initialized;
    private boolean validated;
    private boolean encryptVerifyDone;
    private Base64String.EncType base64EncType;

    private volatile AtomicLong lastTimeUse;
    private volatile AtomicLong useMethodCount;
    private volatile AtomicBoolean isFinalizing;
    private volatile AtomicBoolean isClosing;
    private volatile MutualExclude lockClose;


    //------ Constructor without arguments used by the factory URISolver.resolve

    protected ESURIDriver() {
        init();
    }

    //------ Constructors with arguments used when created directly with "new"
    //       Should not be used, because esuri instances created with "new" cannot
    //       be retrieved from the URI cache, which can result to always creating
    //       a new URI and tmp file for the same content.
    //       Instead use URISolver.resolve() when possible.

    public ESURIDriver( String sourceuri ) throws ESURIException {
        init();
        URISolver.commonInit( this, sourceuri, false, false, null );
    }

    public ESURIDriver( String sourceuri, HashMapES<String, String> driverinfo ) throws ESURIException {
        init();
        URISolver.commonInit( this, sourceuri, false, false, driverinfo );
    }

    public ESURIDriver( String sourceuri, boolean isnode ) throws ESURIException {
        init();
        URISolver.commonInit( this, sourceuri, true, isnode, null );
    }

    public ESURIDriver( String sourceuri, boolean isnode, HashMapES<String, String> driverinfo ) throws ESURIException {
        init();
        URISolver.commonInit( this, sourceuri, true, isnode, driverinfo );
    }

    public ESURIDriver( ESURI esuri, String subpath, boolean isnode ) throws ESURIException {
        this( esuri, subpath, isnode, null );
    }

    public ESURIDriver( ESURI esuri, String subpath, boolean isnode, HashMapES<String, String> driverinfo ) throws ESURIException {
        this( esuri.toString(), subpath, isnode, driverinfo );
    }

    public ESURIDriver( String uri, String subpath, boolean isnode, HashMapES<String, String> driverinfo ) throws ESURIException {
        init();
        URISolver.mergeURIPaths( uri, subpath, isnode );
        URISolver.commonInit( this, uri, true, isnode, driverinfo );
    }

    public static String toFragment( long offset, long length ) {
        return "#" + offset + "-" + length;
    }

    public static String addFragment( String uri, long offset, long length ) {
        return uri + toFragment( offset, length );
    }

    public static Date getDateFromString( String date ) throws ParseException {
        return new SimpleDateFormat( ESURI.DATE_FORMAT ).parse( date );
    }

    public static String getStringFromDate( Date date ) {
        return new SimpleDateFormat( ESURI.DATE_FORMAT ).format( date );
    }

    public static long getMillisFromDate( Date date ) {
        Calendar cal = Calendar.getInstance();
        cal.setTime( date );
        return cal.getTimeInMillis();
    }

    private void init() {
        putCacheTime = 0;
        repository = null;
        uRI = null;
        driverInfo = null;
        fileInfo = null;

        tmpFile = null;

        isNode = false;
        uRIParts = new Vector<String>( 5 );
        schemePart = null; // Must be set by subclass via driver SetURI()
        elementIndex = -1; // Must be set by subclass via driver SetURI()
        uRIMaxParts = -1; // Must be set by subclass via driver SetURI()
        delimiters = null; // Must be set by subclass via driver SetURI()
        offset = 0;
        length = -1;
        initialized = false;
        validated = false;
        encryptVerifyDone = false;
        base64EncType = Base64String.EncType.BASIC;

        lastTimeUse = new AtomicLong( System.currentTimeMillis() );
        useMethodCount = new AtomicLong( 0 );
        isFinalizing = new AtomicBoolean( false );
        isClosing = new AtomicBoolean( false );
        lockClose = new MutualExclude();
    }


    protected long getPutCacheTime() {
        return putCacheTime;
    }

    protected void setPutCacheTime( long time ) {
        putCacheTime = time;
    }

    protected Vector<String> getURIParts() {
        return uRIParts;
    }

    protected String getURI() {
        return uRI;
    }

    protected String getJavaId() {
        return Integer.toHexString( System.identityHashCode( this ) );
    }

    //------ Cleanup called when instance is no more used

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#close()
     */
    public final void close() {
        boolean locked = false;

        try {
            // Tell to other threads in other methods that close() is called and entered
            isClosing.set( true );

            if (getUseMethodCount() == 0 || isFinalizing.get() == true) {
                // wait to have plain access to the instance
                //... clsStaticData.tra.warn( String.format( ">>>>>>>>>> Entering close() - before lock - '%s %s' - %s", getScheme(), getJavaId(), toString() ) );
                lockClose.acquire( this, 30*1000 );
                locked = true;
                //... clsStaticData.tra.warn( String.format( ">>>>>>>>>> Entering close() - locked ! - '%s %s' - %s", getScheme(), getJavaId(), toString() ) );

                // Wait other threads in other methods to leave these methods and decrement the count
                long count = getUseMethodCount();
                if (count > 0) {
                    //... clsStaticData.tra.warn( String.format( ">>>>>>>>>> Warning - close() is called for '%s %s' but %d methods are currenlty in use - %s", getScheme(), getJavaId(), count, toString() ) );
                    for (int i = 0; getUseMethodCount() != 0 && i < 300; i++) {
                        try {
                            Thread.sleep( 100 );
                        }
                        catch (InterruptedException e) {
                            break;
                        }
                    }
                }
                // Will not wait more, but can be dangerous
                if (getUseMethodCount() != 0) {
                    clsStaticData.tra.error( String.format( ">>>>>>>>>> Error - close() is called for '%s %s' but %d methods are currenlty in use, timeout reached, executing - %s", getScheme(), getJavaId(), count, toString() ) );
                }

                // Call the instance closing code while protected with lock
                callbackClose();
            }
        }
        finally {
            if (locked) {
                lockClose.release();
                //... clsStaticData.tra.warn( String.format( ">>>>>>>>>> Leaving close() - lock released - '%s %s' - %s", getScheme(), getJavaId(), toString() ) );
            }
            isClosing.set( false );
        }
    }

    // Method to be implemented by derived classes
    protected void callbackClose() {
    }

    //------ Cleanup called by garbage collector, not garanted to be called

    @Override
    protected void finalize() throws Throwable {
        try {
            isFinalizing.set( true );
            // Just remove the URI from the cache, without closing anything fom inside callbacks
            URISolver.removeUriFromCache0( this );
            // Cleanup instance safely closing
            close();
            callback_deleteTempFile();
        }
        finally {
            super.finalize();
        }
    }

    //------

    public long getLastTimeUse() {
        return lastTimeUse.get();
    }

    public long getUseMethodCount() {
        return useMethodCount.get();
    }

    protected long incUseMethodCount() {
        return useMethodCount.incrementAndGet();
    }

    protected long decUseMethodCount() {
        return useMethodCount.decrementAndGet();
    }

    protected long startUsingMethod( Boolean3States lockAcquired ) {

        //... clsStaticData.tra.debug( String.format( ".................................................................. startUsingMethod - '%s %s' - %s", getScheme(), getJavaId(), toString() ) );
        // Indicate that a method is currently in use
        useMethodCount.incrementAndGet();

        // Test if finalizing
        if (isClosing.get() == true) {
            //... clsStaticData.tra.warn( String.format( "...................... startUsingMethod : close() detected, before lock - '%s %s' - %s", getScheme(), getJavaId(), toString() ) );
            // Make close() to think all is finished
            useMethodCount.decrementAndGet();
            // Wait for close() to end
            lockClose.acquire( this );
            //... clsStaticData.tra.warn( String.format( "...................... startUsingMethod : close() detected, locked ! - '%s %s' - %s", getScheme(), getJavaId(), toString() ) );
            // Increment again
            useMethodCount.incrementAndGet();
            // Set flag to unlock later
            lockAcquired.setTrue();
        }

        // Remember the last time this instance was used
        long time = System.currentTimeMillis();
        lastTimeUse.getAndSet( time );

        return time;
    }

    protected long endUsingMethod( Boolean3States lockAcquired ) {

        // Remember the last time this instance was used
        long time = System.currentTimeMillis();
        lastTimeUse.getAndSet( time );

        // Indicate that a method is no more in use
        useMethodCount.decrementAndGet();

        if (lockAcquired.isSet() && lockAcquired.isTrue()) {
            try {
                // if lock acquired, then close was done before, but resources
                // were reallocated, so must close and cleanup again
                close();
                callback_deleteTempFile();
            }
            finally {
                // Release lock
                lockClose.release();
                //... clsStaticData.tra.warn( String.format( ". . . . . . . . . . .  endUsingMethod : lock released - '%s %s' - %s", getScheme(), getJavaId(), toString() ) );
            }
        }
        //... clsStaticData.tra.debug( String.format( ". . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . .  endUsingMethod - '%s %s' - %s", getScheme(), getJavaId(), toString() ) );

        return time;
    }

    //-------------------------------------- Common operations

    /**
     * Add a "/" if there are only 2 after the ":" separator, in order to mean "localhost".<br/>
     * This method is intended to be called by the derived class, only if it wants to
     * make the &lt;authority&gt; part of the URI as being "localhost", as EverSuite URIs do.
     * @param uri The string containing the URI
     * @return the well formated URI
     */
    protected String makeLocal( String uri ) {
        int count = 0;
        int pos = uri.indexOf( '/' );

        // Get the "/" count
        if (pos != -1) {
            do { count++; }
            while (pos + count < uri.length() && uri.charAt( pos + count ) == '/');
        }
        // If only 2 add one more
        if (count == 2) {
            String sBadUri = uri;
            uri = uri.substring( 0, pos ) + '/' + uri.substring( pos );
            clsStaticData.tra.error( "BAD URI. Only two delimiters. (" + sBadUri + ")" );
        }

        return uri;
    }

    /**
     * Set the URI for this instance.<br/>
     * This method is intended to be called by the derived class, which defines the last parameters.
     * @param uri           Entire URI beginning with scheme:"
     * @param isnodeGiven   Tells is the "isnode" param contains a valid info
     * @param isnode        true/false or undefined if (isnode_given == false)
     * @param driverinfo    (optional) Driver specific info
     * @param scheme        First part of the total URI
     * @param maxparts      Max parts of the URI, not including the scheme
     * @param elementindex  Index of the element part in _URIParts
     * @param delimiters    Delimiters to split the path into parts
     */

    protected void setURI( String uri, boolean isnodeGiven, boolean isnode, HashMapES<String, String> driverinfo, String scheme, int maxparts, int elementindex, String delimiters ) {

        if (isnodeGiven == false)
            isnode = (uri.endsWith( "\\" ) || uri.endsWith( "/" ));

        if (uri.length() > scheme.length())
            uRI = uri.substring( scheme.length() + 1 ); // +1 to skip ":"
        else
            uRI = uri;

        uRIParts.clear();
        isNode = isnode;
        driverInfo = driverinfo;
        schemePart = scheme;
        uRIMaxParts = maxparts;
        elementIndex = elementindex;
        this.delimiters = delimiters;

        // Search for fragment format: 'offset-length'
        String fragment = null;
        if (driverinfo != null) {
            fragment = driverinfo.get( URISolver.URI_FRAGMENT );
            if (fragment != null) {
                long offset, length;

                int pos = fragment.indexOf( '-' );
                if (pos == -1) {
                    offset = Long.valueOf( fragment );
                    length = -1;
                }
                else if (pos == 0) {
                    offset = 0;
                    length = Long.valueOf( fragment.substring( 1 ) );
                }
                else {
                    offset = Long.valueOf( fragment.substring( 0, pos ) );
                    length = Long.valueOf( fragment.substring( pos + 1 ) );
                }

                setRange( offset, length );
            }
        }

        // Parse the URI to store each part into the vector.
        // StringTokenizer skips delimiters, and do not return empty parts.
        // Use true to have delimiters as tokens, to allow to find each empty part.
        StringTokenizer st = new StringTokenizer( uRI, this.delimiters, true );
        String token;
        boolean lastIsDelim = true; // To generate an empty part if first is a delim
        while (st.hasMoreTokens()) {

            token = st.nextToken();
            // If the token is a delimiter, see if an empty part must be generated
            if (token.length() == 1 && this.delimiters.indexOf( token ) >= 0) {

                // If last was a delim, insert an empty part
                if (lastIsDelim == true)
                    uRIParts.add( "" );
                // Tell that the last is a delim
                lastIsDelim = true;
            }
            // Else it is a real token
            else {
                uRIParts.add( token );
                lastIsDelim = false;
            }
        }

        // Now fully initialized
        initialized = true;
    }

    protected void setNodeState( boolean isnode ) {
        isNode = isnode;
    }

    /**
     * This method is called only by URISolver when it is time to let the driver to set its repository reference.
     * @throws ESURIException
     */
    protected void setRepository() throws ESURIException {
        // Obtain the storage repository needed by this esuri
        repository = Providers.getStorageRepository( schemePart );
        if (repository == null) {
            // Force ESURI to depend on a repository : ESURIs are not functionning if
            //  their service stopped or did not started due to license restraints and
            //  then did not registered its repositories
            ESURIException.logThrow( ESURIException.SEVERITY_ERROR, "Init", ESURIException.ERR_NOREPOSITORY, new Object[] { schemePart }, null );
        }
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getRepository()
     */
    public StorageRepository getRepository() throws ESURIException {
        if (repository == null) {
            setRepository();
        }
        return repository;
    }

    protected void validateRepository() throws ESURIException {
    	//MBA
//        if (getRepository().getState() != StorageRepository.SRSTATE_ACTIVE) {
//            ESURIException.logThrow( ESURIException.SEVERITY_ERROR, "ValidateRepository", ESURIException.ERR_REPOSITORYNOTACTIVE, new Object[] { getRepository().getName() }, null );
//        }
    }

    private void validateWriteRequest() throws ESURIException {
//        if (Emergency.isOn()) {
//            ESURIException.logThrow( ESURIException.SEVERITY_ERROR, "validateWriteRequest", ESURIException.ERR_ABENDWRITE_EMERGENCY, new Object[] {}, null );
//        }
//        if (getRepository().canWrite() == false) {
//            ESURIException.logThrow( ESURIException.SEVERITY_ERROR, "validateWriteRequest", ESURIException.ERR_ABENDWRITE_READONLY, new Object[] {}, null );
//        }
    }

    //------ Name parsing

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#toString()
     */
    public String toString() {
        return toString( uRIParts.size() );
    }

    protected String toString( int partscount ) {
        StringBuffer uri = new StringBuffer( schemePart + ":" );
        int i;
        String token;

        // Add the eventually "//" for a URI starting with a net location
        for (i = 0; i < partscount && i < 3; i++) {

            token = uRIParts.get( i );
            // If a token comes before the authority part, start is not a net location
            if (token.length() > 0 && i < 2)
                break;
            // Build the start of URI
            uri.append( token ); // the authority part if i == 2
            uri.append( "/" ); // URI delimiter
        }

        // Add the other parts
        for (; i < partscount; i++) {

            token = uRIParts.get( i );
            uri.append( token ); // A private part
            uri.append( "/" ); // URI delimiter
        }

        // Remove the last delimiter if not a node
        if (isElement()) {
            uri.setLength( uri.length() - 1 );
        }

        // Add the fragment if any
        if (offset != 0 && length != -1) {
            uri.append( '#' );
            if (offset != 0)
                uri.append( offset );
            if (length != -1)
                uri.append( '-' ).append( length );
        }

        return uri.toString();
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getElement()
     */
    public String getElement() {
        String element = null;

        if (isElement())
            element = uRIParts.lastElement();

        return element;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getNode()
     */
    @Override
    public String getNode() {
        return (isElement()) ? toString( uRIParts.size() - 1 ) : toString();
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getScheme()
     */
    public String getScheme() {
        return schemePart;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#isFileSystemLike()
     */
    public boolean isFileSystemLike() {
        return false;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#acceptRange()
     */
    public boolean acceptRange() {
        return false;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#acceptFragment()
     */
    public boolean acceptFragment() {
        return true;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#setRange(long, long)
     */
    public void setRange( long offset, long length ) {

        if (!acceptRange()) {
            throw new RuntimeException( "This ESURI does not accept range" );
        }

        if (this.offset != offset || this.length != length) {
            // The tempfile certainly contains the bad part of the content, so make URI to asked it again
            deleteTempFile();

            this.offset = offset;
            this.length = length;
        }
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getRangeOffset()
     */
    public long getRangeOffset() {
        return offset;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getRangeLength()
     */
    public long getRangeLength() {
        return length;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getPart()
     */
    public String getPart( int index ) {
        String part = "";

        if (!initialized) {
            throw new RuntimeException( "ESURI not initialized: " + uRI );
        }

        try {
            part = uRIParts.get( index );
        }
        catch (Exception e) {
        }

        return part;
    }

    public int getPartsCount() {

        return uRIParts.size();
    }

    public String getPath() {
        // If networt URI start path is 3
        int fromIndex = (uRI.startsWith( "//" )) ? 3 : 0;

        return getPath( fromIndex );
    }

    protected String getPath( int fromIndex ) {

        return getPath( fromIndex, uRIParts.size() );
    }

    /**
     * Merge path parts from from_index, not including before_index.<br/>
     * Parts are separated with a slash.<br/>
     * If before_index < from_index, returned path is empty.<br/>
     * If the path is a node (directory) path, a slash is appended.
     * @param fromIndex
     * @param beforeIndex
     * @return Parts merged separated with a slash
     */
    protected String getPath( int fromIndex, int beforeIndex ) {
        StringBuffer path = new StringBuffer();
        String token;

        // Add the parts
        for (int i = fromIndex; i < beforeIndex; i++) {

            token = uRIParts.get( i );
            path.append( token ); // A private part
            path.append( "/" ); // URI delimiter
        }

        // Remove the last delimiter if not a node
        int end = path.length();
        if (end > 0 && path.charAt( end - 1 ) == '/' && isElement() && beforeIndex == uRIParts.size())
            end--;

        return path.substring( 0, end );
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getOwnerUri()
     */
    public String getOwnerUri() {
        return "";
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#setBase64EncType(es.cls.core.tools.Base64String.EncType)
     */
    public void setBase64EncType( Base64String.EncType enctype ) {
        base64EncType = enctype;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getBase64EncType()
     */
    public Base64String.EncType getBase64EncType() {
        return base64EncType;
    }


    //------ Get Operation

    /**
     * Ask the file to the URI driver.<br/>
     * The original file is uncompressed and made accessible via HTTP or FILE,
     *  depending on the specific URI driver (OSS returns an url, GFIC a file),
     *  so to be sure of the result type call obtainHttpFile() or obtainLocalFile().<br/>
     * The obtained URI is usually a temporary file, so use getInfoTo...() to
     *  get the original file name, the associated comment, and all the specific
     *  info the driver can produce.<br/>
     * If the URI is not a file (as esdb:///) the content is stored into a local
     *  temporary file.
     * 
     * @return The URI to the obtained file
     * @throws ESURIException
     */
    public final String obtainFile() throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        String result = null;
        try {
            validateRepository();
            result = obtainPath( callbackObtainFile(), false );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        String length = "-1";
        if (! result.toLowerCase().startsWith( "http" )) {
            length = String.valueOf( new VFile( result ).length() );
        }
        bamTools.logActionESURI( bamActionsESURI.ESURI_OBTAINFILE, "obtainFile", this.toString(), result, null, String.valueOf( endtime - starttime ), length );
        return result;
    }
    protected abstract String callbackObtainFile() throws ESURIException;

    /**
     * Same as obtainFile(), but ensure that the file is accessible via HTTP.
     * 
     * @return The URI to the obtained file
     * @throws ESURIException
     */
    public final String obtainHttpFile() throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        String result = null;
        try {
            validateRepository();
            result = obtainPath( callbackObtainHttpFile(), true );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        String length = "-1";
        if (! result.toLowerCase().startsWith( "http" )) {
            length = String.valueOf( new VFile( result ).length() );
        }
        bamTools.logActionESURI( bamActionsESURI.ESURI_OBTAINHTTPFILE, "obtainHttpFile", this.toString(), result, null, String.valueOf( endtime - starttime ), length );
        return result;
    }
    protected abstract String callbackObtainHttpFile() throws ESURIException;

    /**
     * Same as obtainFile(), but ensure that the file is accessible via the local filesystem.
     * 
     * @return The URI to the obtained file
     * @throws ESURIException
     */
    public final String obtainLocalFile() throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        String result = null;
        try {
            validateRepository();
            result = obtainPath( callbackObtainLocalFile(), false );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        String length = "-1";
        if (! result.toLowerCase().startsWith( "http" )) {
            length = String.valueOf( new VFile( result ).length() );
        }
        bamTools.logActionESURI( bamActionsESURI.ESURI_OBTAINLOCALFILE, "obtainLocalFile", this.toString(), result, null, String.valueOf( endtime - starttime ), length );
        return result;
    }
    protected abstract String callbackObtainLocalFile() throws ESURIException;

    private String obtainPath( String path, boolean isurl ) throws ESURIException {

        if (!initialized || !validated) {
            throw new RuntimeException( S_RUNTIME_EXCEPTION_MSG + uRI );
        }

        // Eventually decrypt it
        TmpFile tmp = verifyDecrypt( path );
        if (tmp != null) {
            setTempFile( tmp );
            path = (isurl) ? tmp.getURL() : tmp.getPathName();
        }
        else {
            // Use a TmpFile if exists
            tmp = getTempFile();
            if (tmp != null) {
                path = (isurl) ? tmp.getURL() : tmp.getPathName();
            }
        }
        
        return path;
    }

    private TmpFile verifyDecrypt( String path ) throws ESURIException {
        TmpFile tmp = null;

        if (!encryptVerifyDone) {
            // Verify only once
            encryptVerifyDone = true;

            // Contents that cannot be written cannot be encrypted too, so use
            //  canWrite() to avoid decoding trans: or getdocs: URIs.
            String encryptinfo = getParamString( fileInfo, ESURI.ATTR_ENCRYPT_INFO, "" );
            if (encryptinfo.length() > 0 && canWrite()) {

                InputStream in = null;
                OutputStream out = null;
                try {
                    PKICipherKeyStore cks = new PKICipherKeyStore( encryptinfo );

                    // Resolve it through the virtual filesystem because of possible url
                    VFile vfile = new VFile( path );
                    // Get the stream
                    in = vfile.getInputStream();

                    // Get output stream
                    String filename = getAttribute( ESURI.ATTR_DOCNAME, "" );
                    int idx = filename.lastIndexOf( "." );
                    String ext = ".tmp";
                    if (idx > 0) {
                        ext = filename.substring( idx );
                        filename = filename.substring( 0, idx );
                    }
                    tmp = TmpFile.createNew( filename, ext, true );
                    out = new FileOutputStream( tmp.getFileObject() );

                    // Decrypt
                    cks.decrypt( in, out );
                }
                catch (Exception e) {
                    ESURIException.logThrow( ESURIException.SEVERITY_ERROR, "decrypt", ESURIException.ERR_COPYFILE, new Object[] { path, "TmpFile", e.getMessage() }, e );
                }
                finally {
                    Cleaner.close( out );
                    Cleaner.close( in );
                }
            }
        }

        return tmp;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getFileObject()
     */
    public File getFileObject() throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        File result = null;
        try {
            validateRepository();
            result = callbackGetFileObject();
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_GETFILEOBJECT, "getFileObject", this.toString(), result.getPath(), null, String.valueOf( endtime - starttime ), String.valueOf( result.length() ) );
        return result;
    }
    protected File callbackGetFileObject() throws ESURIException {
        return new File( obtainLocalFile() );
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getContent(java.lang.StringBuffer)
     */
    public long getContent( StringBuffer buffer ) throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        long result = -1;
        try {
            validateRepository();
            result = callback_getContent( buffer );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_GETCONTENT, "getContent", this.toString(), String.valueOf( result ), null, String.valueOf( endtime - starttime ), String.valueOf( result ) );
        return result;
    }
    protected long callback_getContent( StringBuffer buffer ) throws ESURIException {
        long length = 0;

        if (!initialized || !validated) {
            throw new RuntimeException( S_RUNTIME_EXCEPTION_MSG + uRI );
        }

        BufferedReader in = null;
        try {
            // Filter bytes to make chars
            in = new BufferedReader( new InputStreamReader( this.callbackGetStream() ) );

            // Transfer bytes from the source file to the Stringbuffer
            // TODO JMF - if somebody find a faster way to copy bytes to a StringBuffer, do it
            // please (and tell me)
            int ch;
            while ((ch = in.read()) != -1) {
                buffer.append( (char) ch );
            }
            length = buffer.length();
        }
        catch (Exception e) {
            System.out.println( elementIndex ); // to remove the warning "_ElementIndex is never read"
            ESURIException.logThrow( ESURIException.SEVERITY_ERROR, "GetContent", ESURIException.ERR_GETCONTENT, new Object[] { uRI, e.getMessage() }, null );
        }
        finally {
            if (in != null) {
                try {
                    in.close();
                }
                catch (IOException e) {
                }
            }
        }

        return length;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getContent()
     */
    public String getContent() throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        String result = null;
        try {
            validateRepository();
            result = callback_getContent();
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_GETCONTENT, "getContent", this.toString(), result, null, String.valueOf( endtime - starttime ), String.valueOf( result.length() ) );
        return result;
    }
    protected String callback_getContent() throws ESURIException {

        // Call its own other method
        StringBuffer buffer = new StringBuffer();
        callback_getContent( buffer );

        return buffer.toString();
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getStream()
     */
    public InputStream getStream() throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        InputStream result = null;
        try {
            validateRepository();
            result = callbackGetStream();
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_GETSTREAM, "getStream", this.toString(), null, null, String.valueOf( endtime - starttime ), String.valueOf( 1 ) );
        return result;
    }
    protected InputStream callbackGetStream() throws ESURIException {
        InputStream in = null;

        if (!initialized || !validated) {
            throw new RuntimeException( S_RUNTIME_EXCEPTION_MSG + uRI );
        }

        try {
            // Get a filename associated to a localfile or an url
            String filename;
            TmpFile tmp = getTempFile();
            if (tmp != null) {
                // If a local tmp file exists, do not let to obtain an URL which would be slower
                filename = tmp.getPathName();
            }
            else {
                // Let the driver give its prefered way
                filename = obtainFile();
            }

            // Resolve the filename through the VFile because of possible url
            VFile vfile = new VFile( filename );
            // Get the stream
            in = vfile.getInputStream();
        }
        catch (Exception e) {
            ESURIException.logThrow( ESURIException.SEVERITY_ERROR, "getStream", ESURIException.ERR_GETCONTENT, new Object[] { uRI, e.getMessage() }, null );
        }

        return in;
    }

    protected HashMapES<String, String> getDriverInfo() {
        return driverInfo;
    }

    
    //-------------------------------------- Put Operation

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#putURI(java.lang.String)
     */
    public ESURI putURI( ESURI sourceEsuri ) throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        ESURI result = null;
        try {
            validateRepository();
            validateWriteRequest();
            result = callbackPutURI( sourceEsuri, null );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_PUTURI, S_PUT_URI_MSG, sourceEsuri.toString(), result.toString(), null, String.valueOf( endtime - starttime ), String.valueOf( result.getAttribute( ATTR_FILESIZE, "0" ) ) );
        return result;
    }
    protected ESURI callbackPutURI( ESURI sourceEsuri ) throws ESURIException {
        return callbackPutURI( sourceEsuri, null );
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#putURI(java.lang.String)
     */
    public ESURI putURI( ESURI sourceEsuri, HashMapES<String, String> metadata ) throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        ESURI result = null;
        try {
            validateRepository();
            validateWriteRequest();
            result = callbackPutURI( sourceEsuri, metadata );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_PUTURI, S_PUT_URI_MSG, sourceEsuri.toString(), result.toString(), null, String.valueOf( endtime - starttime ), String.valueOf( result.getAttribute( ATTR_FILESIZE, "0" ) ) );
        return result;
    }
    @SuppressWarnings("unused")
    protected ESURI callbackPutURI( ESURI sourceEsuri, HashMapES<String, String> metadata ) throws ESURIException {
        // The classes that enable put operation must implement code into their own method, others call this one by default
        ESURIException.logThrow( ESURIException.SEVERITY_ERROR, schemePart, ESURIException.ERR_READONLYPROTO, new Object[] { schemePart }, null );
        return null;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#putURI(java.lang.String)
     */
    public ESURI putURI( String sourceUri ) throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        ESURI result = null;
        try {
            validateRepository();
            validateWriteRequest();
            result = callbackPutURI( sourceUri, null );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_PUTURI, S_PUT_URI_MSG, sourceUri, result.toString(), null, String.valueOf( endtime - starttime ), String.valueOf( result.getAttribute( ATTR_FILESIZE, "0" ) ) );
        return result;
    }
    protected ESURI callbackPutURI( String sourceUri ) throws ESURIException {
        return callbackPutURI( sourceUri, null );
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#putURI(java.lang.String, java.util.Hashtable)
     */
    public ESURI putURI( String sourceUri, HashMapES<String, String> metadata ) throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        ESURI result = null;
        try {
            validateRepository();
            validateWriteRequest();
            result = callbackPutURI( sourceUri, metadata );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_PUTURI, S_PUT_URI_MSG, sourceUri, result.toString(), null, String.valueOf( endtime - starttime ), String.valueOf( result.getAttribute( ATTR_FILESIZE, "0" ) ) );
        return result;
    }
    protected ESURI callbackPutURI( String sourceUri, HashMapES<String, String> metadata ) throws ESURIException {
        ESURI resultEsuri = null;

        try {
            // Allocate metadata
            if (metadata == null) {
                metadata = new HashMapES<String, String>();
            }
            // Some driver can store information about the action actor
            String actorinfo = getParamString( getDriverInfo(), ESURI.DRVINF_ACTORINFO, "ESURI driver for " + schemePart );
            actorinfo = getParamString( metadata, ESURI.DRVINF_ACTORINFO, actorinfo );

            // Try to find a driver to handle the URI
            ESURI uri = URISolver.resolve( sourceUri, metadata );
            resultEsuri = callbackPutURI( uri, metadata );
        }
        catch (ESURIException e) {
            throw e;
        }
        catch (Exception e) {
            ESURIException.logThrow( ESURIException.SEVERITY_ERROR, schemePart, ESURIException.ERR_MODULEINVOKERC, new Object[] { schemePart + ".PutURI", ": " + e.getMessage() }, null );
        }

        return resultEsuri;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#putContent(java.lang.String)
     */
    public ESURI putContent( String sourceStr ) throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        ESURI result = null;
        try {
            validateRepository();
            validateWriteRequest();
            result = callbackPutContent( sourceStr, null );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_PUTCONTENT, "putContent", sourceStr, result.toString(), null, String.valueOf( endtime - starttime ), String.valueOf( result.getAttribute( ATTR_FILESIZE, "0" ) ) );
        return result;
    }
    protected ESURI callbackPutContent( String sourceStr ) throws ESURIException {
        return callbackPutContent( sourceStr, null );
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#putContent(java.lang.String, java.util.Hashtable)
     */
    public ESURI putContent( String sourceStr, HashMapES<String, String> metadata ) throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        ESURI result = null;
        try {
            validateRepository();
            validateWriteRequest();
            result = callbackPutContent( sourceStr, metadata );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_PUTCONTENT, "putContent", sourceStr, result.toString(), null, String.valueOf( endtime - starttime ), String.valueOf( result.getAttribute( ATTR_FILESIZE, "0" ) ) );
        return result;
    }
    protected ESURI callbackPutContent( String sourceStr, HashMapES<String, String> metadata ) throws ESURIException {
        ESURI resultEsuri = null;
        TmpFile tmpfile = null;
        FileOutputStream outstream = null;

        try {
            // Get an output stream to a tmp file
            tmpfile = TmpFile.createNew( schemePart, ".txt", true );
            outstream = new FileOutputStream( tmpfile.getFileObject() );

            // Write the string into the tmp file
            outstream.write( sourceStr.getBytes( clsStaticData.getDefaultEncoding() ) );

            // Give the tmp file to the std PutURI()
            resultEsuri = callbackPutURI( tmpfile.getPathName(), metadata );
        }
        catch (ESURIException e) {
            throw e;
        }
        catch (Exception e) {
            ESURIException.logThrow( ESURIException.SEVERITY_ERROR, schemePart, ESURIException.ERR_MODULEINVOKERC, new Object[] { schemePart + ".PutContent", ": " + e.getMessage() }, null );
        }
        finally {
            Cleaner.close( outstream );
            Cleaner.delete( tmpfile );
        }

        return resultEsuri;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#putStream(java.io.InputStream)
     */
    public ESURI putStream( InputStream sourceStream ) throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        ESURI result = null;
        try {
            validateRepository();
            validateWriteRequest();
            result = callbackPutStream( sourceStream, null );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_PUTSTREAM, "putStream", this.toString(), result.toString(), null, String.valueOf( endtime - starttime ), String.valueOf( result.getAttribute( ATTR_FILESIZE, "0" ) ) );
        return result;
    }
    protected ESURI callbackPutStream( InputStream sourceStream ) throws ESURIException {
        return callbackPutStream( sourceStream, null );
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#putStream(java.io.InputStream, java.util.Hashtable)
     */
    public ESURI putStream( InputStream sourceStream, HashMapES<String, String> metadata ) throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        ESURI result = null;
        try {
            validateRepository();
            validateWriteRequest();
            result = callbackPutStream( sourceStream, metadata );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_PUTSTREAM, "putStream", this.toString(), result.toString(), null, String.valueOf( endtime - starttime ), String.valueOf( result.getAttribute( ATTR_FILESIZE, "0" ) ) );
        return result;
    }
    protected ESURI callbackPutStream( InputStream sourceStream, HashMapES<String, String> metadata ) throws ESURIException {
        ESURI resultEsuri = null;
        TmpFile tmpfile = null;
        FileOutputStream outstream = null;

        try {
            // Get an output stream to a tmp file
            String extension = getParamString( metadata, ESURI.MD_EXTENSIONNAME, ".stream" );
            tmpfile = TmpFile.createNew( schemePart, extension, true );
            outstream = new FileOutputStream( tmpfile.getFileObject() );

            // Write the stream into the tmp file
            final byte[] buffer = new byte[1024];
            int readcount;
            while (true) {
                readcount = sourceStream.read( buffer );
                if (readcount < 0)
                    break;
                outstream.write( buffer, 0, readcount );
            }

            // Give the tmp file to the std PutURI()
            resultEsuri = callbackPutURI( tmpfile.getPathName(), metadata );
        }
        catch (ESURIException e) {
            throw e;
        }
        catch (Exception e) {
            ESURIException.logThrow( ESURIException.SEVERITY_ERROR, schemePart, ESURIException.ERR_MODULEINVOKERC, new Object[] { schemePart + ".PutStream", ": " + e.getMessage() }, null );
        }
        finally {
            Cleaner.close( outstream );
            Cleaner.delete( tmpfile );
        }

        return resultEsuri;
    }

    
    //-------------------------------------- Replace Operation

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#replaceWithURI(es.cls.uri.ESURI)
     */
    public ESURI replaceWithURI( ESURI sourceEsuri ) throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        ESURI result = null;
        try {
            validateRepository();
            validateWriteRequest();
            result = callbackReplaceWithURI( sourceEsuri, null );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_REPLACEWITHURI, S_REPLACE_WITH_URI_MSG, sourceEsuri.toString(), result.toString(), null, String.valueOf( endtime - starttime ), String.valueOf( result.getAttribute( ATTR_FILESIZE, "0" ) ) );
        return result;
    }
    protected ESURI callbackReplaceWithURI( ESURI sourceEsuri ) throws ESURIException {
        return callbackReplaceWithURI( sourceEsuri, null );
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#replaceWithURI(es.cls.uri.ESURI, es.cls.core.tools.HashMapES)
     */
    public ESURI replaceWithURI( ESURI sourceEsuri, HashMapES<String, String> metadata ) throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        ESURI result = null;
        try {
            validateRepository();
            validateWriteRequest();
            result = callbackReplaceWithURI( sourceEsuri, metadata );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_REPLACEWITHURI, S_REPLACE_WITH_URI_MSG, sourceEsuri.toString(), result.toString(), null, String.valueOf( endtime - starttime ), String.valueOf( result.getAttribute( ATTR_FILESIZE, "0" ) ) );
        return result;
    }
    @SuppressWarnings("unused")
    protected ESURI callbackReplaceWithURI( ESURI sourceEsuri, HashMapES<String, String> metadata ) throws ESURIException {
        // The classes that enable replaceWith operation must implement code into their own method, others call this one by default
        ESURIException.logThrow( ESURIException.SEVERITY_ERROR, schemePart, ESURIException.ERR_READONLYPROTO, new Object[] { schemePart }, null );
        return null;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#replaceWithURI(java.lang.String)
     */
    public ESURI replaceWithURI( String sourceUri ) throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        ESURI result = null;
        try {
            validateRepository();
            validateWriteRequest();
            result = callbackReplaceWithURI( sourceUri, null );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_REPLACEWITHURI, S_REPLACE_WITH_URI_MSG, sourceUri, result.toString(), null, String.valueOf( endtime - starttime ), String.valueOf( result.getAttribute( ATTR_FILESIZE, "0" ) ) );
        return result;
    }
    protected ESURI callbackReplaceWithURI( String sourceUri ) throws ESURIException {
        return callbackReplaceWithURI( sourceUri, null );
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#replaceWithURI(java.lang.String, es.cls.core.tools.HashMapES)
     */
    public ESURI replaceWithURI( String sourceUri, HashMapES<String, String> metadata ) throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        ESURI result = null;
        try {
            validateRepository();
            validateWriteRequest();
            result = callbackReplaceWithURI( sourceUri, metadata );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_REPLACEWITHURI, S_REPLACE_WITH_URI_MSG, sourceUri, result.toString(), null, String.valueOf( endtime - starttime ), String.valueOf( result.getAttribute( ATTR_FILESIZE, "0" ) ) );
        return result;
    }
    protected ESURI callbackReplaceWithURI( String sourceUri, HashMapES<String, String> metadata ) throws ESURIException {
        ESURI resultEsuri = null;

        try {
            // Allocate metadata
            if (metadata == null) {
                metadata = new HashMapES<String, String>();
            }
            // Some driver can store information about the action actor
            String actorinfo = getParamString( getDriverInfo(), ESURI.DRVINF_ACTORINFO, "ESURI driver for " + schemePart );
            actorinfo = getParamString( metadata, ESURI.DRVINF_ACTORINFO, actorinfo );

            // Try to find a driver to handle the URI
            ESURI uri = URISolver.resolve( sourceUri, metadata );
            resultEsuri = callbackReplaceWithURI( uri, metadata );
        }
        catch (ESURIException e) {
            throw e;
        }
        catch (Exception e) {
            ESURIException.logThrow( ESURIException.SEVERITY_ERROR, schemePart, ESURIException.ERR_MODULEINVOKERC, new Object[] { schemePart + ".replaceWithURI", ": " + e.getMessage() }, null );
        }

        return resultEsuri;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#replaceWithContent(java.lang.String)
     */
    public ESURI replaceWithContent( String sourceStr ) throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        ESURI result = null;
        try {
            validateRepository();
            validateWriteRequest();
            result = callback_replaceWithContent( sourceStr, null );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_REPLACEWITHCONTENT, "replaceWithContent", sourceStr, result.toString(), null, String.valueOf( endtime - starttime ), String.valueOf( result.getAttribute( ATTR_FILESIZE, "0" ) ) );
        return result;
    }
    protected ESURI callback_replaceWithContent( String sourceStr ) throws ESURIException {
        return callback_replaceWithContent( sourceStr, null );
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#replaceWithContent(java.lang.String, es.cls.core.tools.HashMapES)
     */
    public ESURI replaceWithContent( String sourceStr, HashMapES<String, String> metadata ) throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        ESURI result = null;
        try {
            validateRepository();
            validateWriteRequest();
            result = callback_replaceWithContent( sourceStr, metadata );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_REPLACEWITHCONTENT, "replaceWithContent", sourceStr, result.toString(), null, String.valueOf( endtime - starttime ), String.valueOf( result.getAttribute( ATTR_FILESIZE, "0" ) ) );
        return result;
    }
    protected ESURI callback_replaceWithContent( String sourceStr, HashMapES<String, String> metadata ) throws ESURIException {
        ESURI resultEsuri = null;
        TmpFile tmpfile = null;
        FileOutputStream outstream = null;

        try {
            // Get an output stream to a tmp file
            tmpfile = TmpFile.createNew( schemePart, ".txt", true );
            outstream = new FileOutputStream( tmpfile.getFileObject() );

            // Write the string into the tmp file
            outstream.write( sourceStr.getBytes( clsStaticData.getDefaultEncoding() ) );

            // Give the tmp file to the std replaceWithURI()
            resultEsuri = callbackReplaceWithURI( tmpfile.getPathName(), metadata );
        }
        catch (ESURIException e) {
            throw e;
        }
        catch (Exception e) {
            ESURIException.logThrow( ESURIException.SEVERITY_ERROR, schemePart, ESURIException.ERR_MODULEINVOKERC, new Object[] { schemePart + ".replaceWithContent", ": " + e.getMessage() }, null );
        }
        finally {
            Cleaner.close( outstream );
            Cleaner.delete( tmpfile );
        }

        return resultEsuri;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#replaceWithStream(java.io.InputStream)
     */
    public ESURI replaceWithStream( InputStream sourceStream ) throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        ESURI result = null;
        try {
            validateRepository();
            validateWriteRequest();
            result = callback_replaceWithStream( sourceStream, null );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_REPLACEWITHSTREAM, "replaceWithStream", this.toString(), result.toString(), null, String.valueOf( endtime - starttime ), String.valueOf( result.getAttribute( ATTR_FILESIZE, "0" ) ) );
        return result;
    }
    protected ESURI callback_replaceWithStream( InputStream sourceStream ) throws ESURIException {
        return callback_replaceWithStream( sourceStream, null );
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#replaceWithStream(java.io.InputStream, es.cls.core.tools.HashMapES)
     */
    public ESURI replaceWithStream( InputStream sourceStream, HashMapES<String, String> metadata ) throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        ESURI result = null;
        try {
            validateRepository();
            validateWriteRequest();
            result = callback_replaceWithStream( sourceStream, metadata );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_REPLACEWITHSTREAM, "replaceWithStream", this.toString(), result.toString(), null, String.valueOf( endtime - starttime ), String.valueOf( result.getAttribute( ATTR_FILESIZE, "0" ) ) );
        return result;
    }
    protected ESURI callback_replaceWithStream( InputStream sourceStream, HashMapES<String, String> metadata ) throws ESURIException {
        ESURI resultEsuri = null;
        TmpFile tmpfile = null;
        FileOutputStream outstream = null;

        try {
            // Get an output stream to a tmp file
            String extension = getParamString( metadata, ESURI.MD_EXTENSIONNAME, ".stream" );
            tmpfile = TmpFile.createNew( schemePart, extension, true );
            outstream = new FileOutputStream( tmpfile.getFileObject() );

            // Write the stream into the tmp file
            final byte[] buffer = new byte[1024];
            int readcount;
            while (true) {
                readcount = sourceStream.read( buffer );
                if (readcount < 0)
                    break;
                outstream.write( buffer, 0, readcount );
            }

            // Give the tmp file to the std replaceWithURI()
            resultEsuri = callbackReplaceWithURI( tmpfile.getPathName(), metadata );
        }
        catch (ESURIException e) {
            throw e;
        }
        catch (Exception e) {
            ESURIException.logThrow( ESURIException.SEVERITY_ERROR, schemePart, ESURIException.ERR_MODULEINVOKERC, new Object[] { schemePart + ".replaceWithStream", ": " + e.getMessage() }, null );
        }
        finally {
            Cleaner.close( outstream );
            Cleaner.delete( tmpfile );
        }

        return resultEsuri;
    }

    //------ Delete Operation

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#delete()
     */
    public boolean delete() {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        boolean result = false;
        try {
            try {
                validateRepository();
            }
            catch (ESURIException e) {
                throw new RuntimeException( e.getMessage() );
            }
            result = callbackDelete();
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_DELETE, "delete", this.toString(), String.valueOf( result ), null, String.valueOf( endtime - starttime ), String.valueOf( 1 ) );
        return result;
    }
    protected boolean callbackDelete() {
        if (!initialized || !validated) {
            throw new RuntimeException( S_RUNTIME_EXCEPTION_MSG + uRI );
        }
        try {
            checkDelete();
            URISolver.removeUriFromCache( this );
            // the method callback_deleteTempFile() will be called by the above line 
            // callback_deleteTempFile();
            return true;
        }
        catch (Exception e) {
            throw new RuntimeException( e );
        }
    }

    //------ Directory operations

    @Override
    public void checkDelete() throws ESURIException {

        validateRepository();
        String retain = getAttribute( RETAIN_UNTIL, null );
        if (retain != null) {
            try {
                Date retainDate = getDateFromString( retain );
                if (retainDate.after( new Date() )) {
                    throw new ESURIException.RetentionException( "This URI [" + this.toString() + "] is retained until [" + retain + "], it cannot be deleted" );
                }
            }
            catch (ParseException e) {
                throw new ESURIException( e.getMessage() );
            }
        }

        // Check for eventual sub uris retention no-no
        String[] uris = getSubURIs();
        if (uris != null) {
            for (String uri : uris) {
                ESURI esuri = URISolver.resolve( uri );
                if (!esuri.toString().equals( this.toString() )) {
                    esuri.checkDelete();
                }
            }
        }
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#makeDirs()
     */
    public boolean makeDirs() throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        boolean result = false;
        try {
            validateRepository();
            validateWriteRequest();
            result = callbackMakeDirs();
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_MAKEDIRS, "makeDirs", this.toString(), String.valueOf( result ), null, String.valueOf( endtime - starttime ), String.valueOf( 1 ) );
        return result;
    }
    protected boolean callbackMakeDirs() throws ESURIException {
        ESURIException.logThrow( ESURIException.SEVERITY_ERROR, schemePart, "Error: makeDirs() method not implemented", null );
        return false;
    }

    //------ URI State

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#exists()
     */
    public boolean exists() {
        if (!initialized || !validated) {
            throw new RuntimeException( S_RUNTIME_EXCEPTION_MSG + uRI );
        }
        try {
            validateRepository();
        }
        catch (ESURIException e) {
            throw new RuntimeException( e.getMessage() );
        }

        return true;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#canRead()
     */
    public boolean canRead() {
        return true;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#canWrite()
     */
    public boolean canWrite() {
        return true;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#isValid()
     */
    public void isValid() throws ESURIException {

        if (uRI.length() == 0)
            ESURIException.logThrow( ESURIException.SEVERITY_ERROR, S_VALIDATE_MSG, ESURIException.ERR_EMPTYURI, null, null );

        if (uRIMaxParts != -1 && uRIParts.size() > uRIMaxParts)
            ESURIException.logThrow( ESURIException.SEVERITY_ERROR, S_VALIDATE_MSG, ESURIException.ERR_TOOMANYPARTS, new Object[] { uRI, new Integer( uRIMaxParts ) }, null );

        if (isElement() && (getElement().length() == 0))
            ESURIException.logThrow( ESURIException.SEVERITY_ERROR, S_VALIDATE_MSG, ESURIException.ERR_EMPTYELEMENT, new Object[] { uRI }, null );

        setValidated();
    }

    public void setValidated() {
        validated = true;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#isNode()
     */
    public boolean isNode() {
        return isNode;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#isElement()
     */
    public boolean isElement() {
        return !isNode;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#isResource()
     */
    public boolean isResource() {
        return false;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#attachContentOrURI()
     */
    public boolean attachContentOrURI() {
        // Attach content is the default
        return true;
    }

    
    
    //-------------------------------------- File Info

    public void setAttributes( HashMapES<String, String> attrs ) {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        try {
            try {
                validateRepository();
            }
            catch (ESURIException e) {
                throw new RuntimeException( e.getMessage() );
            }
            callbackSetAttributes( attrs );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_SETATTRIBUTES, "setAttributes", this.toString(), attrs.toString(), null, String.valueOf( endtime - starttime ), String.valueOf( attrs.size() ) );
    }
    protected void callbackSetAttributes( HashMapES<String, String> attrs ) {
        synchronized (this) {
            if (fileInfo == null) {
                fileInfo = new HashMapES<String, String>();
            }
            fileInfo.putAll( attrs );
        }
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#setAttribute()
     */
    public void setAttribute( String attrname, String value ) {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        try {
            try {
                validateRepository();
            }
            catch (ESURIException e) {
                throw new RuntimeException( e.getMessage() );
            }
            callbackSetAttribute( attrname, value );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_SETATTRIBUTE, "setAttribute", this.toString(), attrname + "=" + value, null, String.valueOf( endtime - starttime ), String.valueOf( 1 ) );
    }
    protected void callbackSetAttribute( String attrname, String value ) {
        synchronized (this) {
            if (fileInfo == null)
                fileInfo = new HashMapES<String, String>();
        }
        fileInfo.put( attrname, value );
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getAttribute()
     */
    public String getAttribute( String attrname, String defaultvalue ) {
        return getParamString( getInfoToHT(), attrname, defaultvalue );
    }

    public String getParamString( HashMapES<String, String> ht, String strparam, String strdefault ) {
        String result = strdefault;

        if (ht != null) {
            result = ht.getString( strparam, "" );
            if (result.length() == 0)
                result = strdefault;
        }

        return result;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getInfoToHT()
     */
    public HashMapES<String, String> getInfoToHT() {
        return getInfoToHT( true );
    }

    protected HashMapES<String, String> getInfoToHT( boolean obtainfile ) {
        // Do not synchronize obtainFile() because it can take time
        // Anyway if 2 threads thread try to obtain it at the same time, since obtainFile()
        //  uses setInfo() the resulting Hashtables are merged.
        if (fileInfo == null) {
            // Avoid recursive obtainFile()->getInfoToHT()->etc
            fileInfo = new HashMapES<String, String>();
            // Try to let the driver to fill the _FileInfo data
            if (obtainfile && initialized && validated) {
                try {
                    obtainFile();
                }
                catch (Exception e) {
                }
            }
        }
        return fileInfo;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getInfoToJDOM(java.lang.String)
     */
    public Document getInfoToJDOM( String rootname ) {
        return getInfoToHT().toJDOM( rootname );
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getInfoToXML(java.lang.String)
     */
    public String getInfoToXML( String rootname ) {
        String xmlstr = "";

        java.io.ByteArrayOutputStream xmlstream = new java.io.ByteArrayOutputStream();
        org.jdom.output.XMLOutputter outputter = clsJDOM.getXMLOutPutter( " ", true, "ISO-8859-1" );

        try {
            outputter.output( getInfoToJDOM( rootname ), xmlstream );
            xmlstr = xmlstream.toString();
        }
        catch (IOException e) {
            clsStaticData.tra.error( e.getMessage(), e );
        }

        return xmlstr;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getVersion()
     */
    public String getVersion() {
        return null;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getResourcesList()
     */
    public Vector<String> getResourcesList() {
        return null;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getSubURIs()
     */
    public String[] getSubURIs() throws ESURIException {
        return null;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#length()
     */
    public long length() {
        return getInfoToHT().getLong( ESURI.ATTR_FILESIZE, 0 );
    }

    
    //-------------------------------------- Signature attachment

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#addSignature(java.lang.String)
     */
    public void addSignature( SignInfoStore sistore, SignInfo signinfo ) throws ESURIException {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        try {
            callback_addSignature( sistore, signinfo );
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_ADDSIGNATURE, "addSignature", this.toString(), signinfo.toString(), null, String.valueOf( endtime - starttime ), String.valueOf( 1 ) );
    }
    protected void callback_addSignature( SignInfoStore sistore, SignInfo signinfo ) throws ESURIException {

        try {
            // Get the default store if no provided: database=dPortal, tableprefix=CSPKI
            if (sistore == null) {
                sistore = SignInfoStore.getInstance();
            }
            // Store the SignInfo into the database, associated with the document URI
            sistore.store( this.toString(), signinfo ); // true to replace
        }
        catch (Exception e) {
            ESURIException.logThrow( ESURIException.SEVERITY_ERROR, "addSignature", e.getMessage(), e );
        }
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getSigners()
     */
    public Signer[] getSigners( SignInfoStore sistore ) throws ESURIException {
        Signer[] signers = new Signer[0];

        try {
            // Get the default store: database=dPortal, tableprefix=CSPKI
            if (sistore == null) {
                sistore = SignInfoStore.getInstance();
            }
            // Select all signers for this document version
            signers = sistore.retreiveSigners( this );
        }
        catch (Exception e) {
            ESURIException.logThrow( ESURIException.SEVERITY_ERROR, "getSigners", e.getMessage(), e );
        }

        return signers;
    }

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getSignature(java.lang.String)
     */
    public SignInfo getSignature( SignInfoStore sistore, Signer signer ) throws ESURIException {
        SignInfo[] silist = null;

        try {
            // Get the default store: database=dPortal, tableprefix=CSPKI
            if (sistore == null) {
                sistore = SignInfoStore.getInstance();
            }
            // Select all signers for this document version
            silist = sistore.retreiveSignInfo( this.toString(), null, null, signer.getCertificate() );
        }
        catch (Exception e) {
            ESURIException.logThrow( ESURIException.SEVERITY_ERROR, "getSigners", e.getMessage(), e );
        }

        return (silist.length > 0) ? silist[0] : null;
    }

    //-------------------------------------- Temporary file

    /**
     * See if a temp file is attached to this ESURI.
     * @return The attached TmpFile
     */
    public TmpFile getTempFile() {

        if (!this.initialized || !this.validated) {
            throw new RuntimeException( S_RUNTIME_EXCEPTION_MSG + uRI );
        }
        if (this.tmpFile != null && !this.tmpFile.exists()) {
            this.tmpFile = null;
        }


        return this.tmpFile;
    }

    /**
     * Attach a file to this instance, which will be physicaly deleted
     *  when the instance will be finally destroyed.
     * @param tmpfile TmpFile to attach
     */
    public void setTempFile( TmpFile tmpfile ) {

        callback_deleteTempFile();
        tmpFile = tmpfile;

    }

    public void deleteTempFile() {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        try {
            callback_deleteTempFile();
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_DELETETEMPFILE, "deleteTempFile", this.toString(), null, null, String.valueOf( endtime - starttime ), String.valueOf( 1 ) );
    }
    protected void callback_deleteTempFile() {

        if (tmpFile != null) {
            try {
                TmpFile.dispose( tmpFile );
            }
            catch (Exception e) {
                clsStaticData.tra.error( e.getMessage(),e );
            }
            tmpFile = null;
        }
    }
    
    
    public void deleteTempFileImmediately() {
        Boolean3States lockAcquired = new Boolean3States();
        long endtime = 0, starttime = startUsingMethod( lockAcquired );

        try {
            callback_deleteTempFileImmediately();
        }
        finally {
            endtime = endUsingMethod( lockAcquired );
        }

        bamTools.logActionESURI( bamActionsESURI.ESURI_DELETETEMPFILE, "deleteTempFile", this.toString(), null, null, String.valueOf( endtime - starttime ), String.valueOf( 1 ) );
    }
    
    
    protected void callback_deleteTempFileImmediately() {

        if (tmpFile != null) {
            try {
                tmpFile.delete();
            }
            catch (Exception e) {
                clsStaticData.tra.error( e.getMessage(),e );
            }
            tmpFile = null;
        }
    }
    
    
    

    
    //-------------------------------------- Tags

    /* (non-Javadoc)
     * @see es.cls.uri.ESURI#getTagManager()
     */
    @Override
    public ItagManager getTagManager() throws TAGException, ESURIException {

        if (!initialized || !validated) {
            throw new RuntimeException( S_RUNTIME_EXCEPTION_MSG + uRI );
        }

        return getRepository().getTagManager( this );
    }
    
    
    public String toEncodedURI() throws Exception{
        return URISolver.encodeURI(toString());
    }    
    
}
