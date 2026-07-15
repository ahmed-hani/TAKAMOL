package es.cls.ais;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.template.Template;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.GETDOCS;

public class RenderingEngineHelper {
    
    public static final String RENDERED_DOC = "RenderedDoc";
    public static final String PAGE         = "Page";
    public static final String PAGETHUMB    = "PageThumb";
    
    private static final String TAG_CSRFID ="&CSRFId=";
    private static String SERVLET = "GetPart";
    
    
    
    
    
    private RenderingEngineHelper() {
        super();
        // TODO Auto-generated constructor stub
    }

    /**
     * build rendering engine Unique Key from getdocs URI
     * 
     * @param uri
     * @return key
     */
    public static String getCleanKey(String uri) {
        String ret = uri;
        try {
            ESURI esuri = URISolver.resolve(uri);
            if (esuri instanceof GETDOCS) {
                ret = getCleanKey((GETDOCS) esuri);
            }
        }
        catch (Exception e2) {
            es.cls.core.clsStaticData.tra.error(e2.getMessage(),e2);
        }

        return ret;
    }

    public static String getCleanKey(GETDOCS getdocs) {
        return getdocs.getPartDocMap() + "." + getdocs.getPartElement();
    }

    public static String getThumbnailUrl(String documentRef, boolean temporaryUrl, boolean bAddContext) {
        documentRef = getCleanKey(documentRef);
        String ret = SERVLET+"?"+RENDERED_DOC+"=" + documentRef;
        // add CSRFId
        if (Template.isCSRFVerify()) {
            ret += TAG_CSRFID + CurrentESSession.getCSRFId();
        }
        if (temporaryUrl) {
            ret += "&t=" + System.currentTimeMillis();
        }
        if (bAddContext) {
            ret = clsStaticData.getESContext() + "/"+ ret;
        }
        return ret;
    }
    
    public static String getThumbnailUrl(String documentRef, int pageNumber, boolean temporaryUrl, boolean bAddContext) {
        documentRef = getCleanKey(documentRef);
        String ret = SERVLET+"?"+RENDERED_DOC+"=" + documentRef + "&"+PAGETHUMB+"=" + pageNumber;
        // add CSRFId
        if (Template.isCSRFVerify()) {
            ret += TAG_CSRFID + CurrentESSession.getCSRFId();
        }
        if (temporaryUrl) {
            ret += "&t=" + System.currentTimeMillis();
        }
        if (bAddContext) {
            ret = clsStaticData.getESContext() + "/"+ ret;
        }
        return ret;
    }

    public static String getPageUrl(String documentRef, int pageNumber, boolean temporaryUrl) {
        return getPageUrl(documentRef, pageNumber, temporaryUrl, true);
    }

    public static String getPageUrl(String documentRef, int pageNumber, boolean temporaryUrl, boolean bAddContext) {
        documentRef = getCleanKey(documentRef);
        String ret = SERVLET+"?"+RENDERED_DOC+"=" + documentRef + "&"+PAGE+"=" + pageNumber;
        // add CSRFId
        if (Template.isCSRFVerify()) {
            ret += TAG_CSRFID + CurrentESSession.getCSRFId();
        }
        if (temporaryUrl) {
            ret += "&t=" + System.currentTimeMillis();
        }
        if (bAddContext) {
            ret = clsStaticData.getESContext() + "/"+ ret;
        }
        return ret;
    }
    
    

}
