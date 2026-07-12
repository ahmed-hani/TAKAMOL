package es.cls.ais;

import java.awt.Color;

import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.TableDesc;
import es.cls.core.service.ServiceImpl;
import es.cls.core.service.ServiceManager;
import es.cls.core.tools.MimeUtil;
import es.cls.core.tools.xml.XMLUtil;

public class AisParams {
    /**
     * </br>
     * $Revision: 1.1 $
     * </br>
     * $Date: 2017/06/21 08:12:05 $
     */

    public static final String CSPARAM_AIS                                   = "AisImageProcessor";

    public static final String CSPARAM_AISOCR                                = "AisOCRProcessor";

    public static final String CSPARAM_AIS_MAXTIME                           = "AisMaxTime";

    public static final String CSPARAM_AIS_MAXWEIGHT                         = "AisCacheMaxWeight";

    public static final String CSPARAM_AIS_CACHE                             = "AisCacheEnable";

    public static final String CSPARAM_AIS_APPLET_SCROLL                     = "AisAppletScroll";

    public static final String CSPARAM_AIS_COPYRIGHT                         = "AisCopyright";

    public static final String CSPARAM_AIS_LISSAGE                           = "AisMaxAutoGray";

    public static final String CSPARAM_AIS_ICCPROFILEPATH                    = "AisDefaultICCProfilePath";

    public static final String CSPARAM_AIS_ICCPROFILE_CMYK                   = "AisDefaultICCProfileCMYK";

    public static final String CSPARAM_AIS_ICCPROFILE_RGB                    = "AisDefaultICCProfileRGB";

    public static final String CSPARAM_AIS_SECURITY                          = "AisSecurity";

    public static final String CSPARAM_AIS_SECURITY_DB                       = "AisSecurityDataBase";

    public static final String CSPARAM_AIS_SECURITY_EXCLUSIF                 = "AisSecurityExclusiveMode";

    public static final String CSPARAMS_AIS_BUFFER_SIZE                      = "AisBufferSize";

    public static final String CSPARAM_JPEG_QUALITY                          = "AisJPEGQuality";

    public static final String CSPARAM_DENSITY                               = "AisDensity";

    public static final String CSPARAM_AIS_BACKCOLORMASK                     = "AisBackgroundColorMask";

    public static final String CSPARAM_XML_FONT_PATH                         = "AisXMLFontPath";

    public static final String CSPARAM_TTF_FONT_PATH                         = "AisTTFFontPath";

    public static final String CSPARAM_FONT_FILE_PATH_CFG                    = "AisFontFilePathCfg";

    public static final String CSPARAM_AIS_HIGHLIGHT_PDF                     = "AisHighlightPDF";

    public static final String CSPARAM_AIS_MAXIM                             = "AisMaxim";

    public static final String CSPARAM_AIS_LASTMODIFIED                      = "AisLastModified";

    public static final String CSPARAM_AISVIEWER_DEFZOOM                     = "AisViewerAppletDefaultZoom";

    public static final String CSPARAM_MAXIMG_MULTIPAGE                      = "AllowMaxImgToDisplayMultiTiff";

    public static final String CSPARAM_PDFTHUMBNAILS                         = "PDFThumbnail";

    public static final String CSPARAM_LOADINGIMAGECACHETYPE                 = "LoadingImageCacheType";

    public static final String CSPARAM_RENDERINGENGINEROOT                   = "RenderingEngineRoot";

    public static final String CSPARAM_RENDERINGENGINERESOLUTION             = "RenderingEngineResolution";

    // ======================================================
    // Elemen XML pour la gestion des COPYRIGTHs
    public static final String XML_AIS_COPYRIGHT_FONT                        = "AisCopyrightFont";

    public static final String XML_AIS_COPYRIGHT_FONT_SIZE                   = "AisCopyrightFontSize";

    public static final String XML_AIS_COPYRIGHT_LIMIT                       = "AisCopyrightLimit";

    public static final String XML_AIS_COPYRIGHT_ENABLED                     = "AisCopyrightEnabled";

    public static final String XML_AIS_COPYRIGHT_STRING                      = "AisCopyrightString";

    public static final String PARAM_COPYRIGHT_URI                           = "CopyrightURI";

    public static final String PARAM_COPYRIGHT_FIELD                         = "CopyrightField";

    // ======================================================
    // Elemen XML pour la gestion de l'applet de zoom
    public static final String XML_AIS_APPLET_COLOR_SCROLL                   = "AisAppletColorScroll";

    public static final String XML_AIS_APPLET_COLOR_BORDER                   = "AisAppletColorBorder";

    public static final String XML_AIS_APPLET_SIZE                           = "AisAppletSize";

    // ==================================================================
    // Command used to call API
    // ==================================================================

    public static final String CMD_VIEWDOC                                   = "ViewDoc";

    public static final int    VIEW_DOC                                      = 1;

    public static final String CMD_GETINFO                                   = "GetInfo";

    public static final int    GET_INFO                                      = 2;

    public static final String CMD_PURGEMEMORYCACHE                          = "PurgeMemoryCache";

    public static final int    PURGE_MEMORY_CACHE                            = 3;

    public static final String CMD_GETALLMASKRGNLST                          = "GetAllMaskRgnList";

    public static final int    GET_ALL_MASK_RGN_LIST                         = 4;

    public static final String CMD_PUTALLMASKRGNLST                          = "PutAllMaskRgnList";

    public static final int    PUT_ALL_MASK_RGN_LIST                         = 5;

    public static final String CMD_UPDATE_RIGHT                              = "UpdateRight";

    public static final int    UPDATE_RIGHT                                  = 6;

    public static final String CMD_DELETE_RIGHT                              = "DeleteRight";

    public static final int    DELETE_RIGHT                                  = 7;

    public static final String CMD_GET_URI_REFLIST                           = "GetURIRefList";

    public static final int    GET_URI_REFLIST                               = 8;

    public static final String CMD_ADD_MASK_FROM_REF                         = "AddMaskFromRef";

    public static final int    ADD_MASK_FROM_REF                             = 9;

    public static final String CMD_GETLIST_RIGHT                             = "GetRightList";

    public static final int    GET_RIGHT_LIST                                = 10;

    public static final String CMD_SETLIST_RIGHT                             = "SetRightList";

    public static final int    SET_RIGHT_LIST                                = 11;

    public static final String CMD_PDFHIGLIGHT                               = "PDFHiglight";

    public static final int    PDFHIGLIGHT                                   = 12;

    public static final String CMD_GETMETA                                   = "GetMeta";

    public static final int    GETMETA                                       = 13;

    public static final String CMD_VIEWTHUMB                                 = "ViewThumbnail";

    public static final int    VIEW_THUMB                                    = 14;

    // =========================================================================
    public static final int    INTERNAL_DEFINEMASK                           = 0x00010000;

    public static final int    INTERNAL_URI                                  = 0x00020000;

    public static final int    TYPE_ICC_RGB                                  = 0;

    public static final int    TYPE_ICC_CMYK                                 = 1;
    // ==================================================================
    // Params used by API

    public static final String PARAM_VISUMODE                                = "VisuMode";

    public static final String PARAM_FORMAT                                  = "Format";

    public static final String PARAM_SCALE                                   = "Scale";

    public static final String PARAM_SCALEMAXIMGMODE                         = "ScaleMaxImgMode";

    public static final String PARAM_MAXSIZE                                 = "MaxSize";

    public static final String PARAM_ROTATE                                  = "Rotate";

    public static final String PARAM_TRANSFORM                               = "Transform";

    public static final String PARAM_BRIGHTNESS                              = "Brightness";

    public static final String PARAM_PAGE                                    = "Page";

    public static final String PARAM_LOCATION                                = "Location";

    public static final String PARAM_CROPRGN                                 = "CropRgn";

    public static final String PARAM_FUSION                                  = "Fusion";

    public static final String PARAM_ICC_PROFILE_PATH                        = "ICCProfilePath";

    public static final String PARAM_ICC_PROFILE_CMYK                        = "ICCProfileCMYK";

    public static final String PARAM_ICC_PROFILE_RGB                         = "ICCProfileRGB";

    public static final String PARAM_URI                                     = "RealURI";

    public static final String PARAM_VISUMODE_EXT                            = "DefineMaskApplet";

    public static final String PARAM_RIGHT_NAME                              = "RightName";

    public static final String PARAM_RIGHT_VALUE                             = "RightValue";

    public static final String PARAM_RIGHT_ROLE                              = "RightRole";

    public static final String PARAM_DOC_URI                                 = "DocURI";

    public static final String PARAM_REF_URI                                 = "RefURI";

    public static final String PARAM_RIGHT_LIST                              = "RightList";

    public static final String PARAM_SCALEX                                  = "ScaleX";

    public static final String PARAM_SCALEY                                  = "ScaleY";

    public static final String PARAM_WORDS                                   = "Words";

    public static final String PARAM_DOC_TYPE                                = "DocType";

    public static final String PARAM_DISPDOC_NAME                            = "dispfilename";

    // ===============================================
    // Params values used by API
    public static final String DIRECT_MODE                                   = "Direct";

    public static final String SPAN_MODE                                     = "AppletSpan";

    public static final String TIFFY_MODE                                    = "AppletViewer";

    public static final String ZOOM_MODE                                     = "AppletZoom";

    public static final String MASK_MODE                                     = "DefineMask";

    public static final String SAVE_MODE                                     = "Save";

    public static final String SAVEAS_MODE                                   = "SaveAs";

    public static final String MAXIM_MODE                                    = "Maxim";

    // ===============================================
    // Params values used by Fusion
    public static final String TIFF_1BIT                                     = "TIFF_1bit";

    public static final String TIFF_8BIT                                     = "TIFF_8bit";

    public static final String TIFF_24BIT                                    = "TIFF_24bit";

    public static final String PDF                                           = "PDF";

    // ===============================================
    // Params values used by GetInfo
    public static final String PARAM_FULL_INFOS                              = "FullInfo";

    // ====================================================
    // Paramètres de gestion des droits
    // ====================================================
    /*public static final String GLOBALRIGHT		= "GLOBALRIGHT.RIGHT";
    public static final String HIDEZONE			= "GLOBALRIGHT.HIDEZONE";
    public static final String ISREF			= "DOCUMENT.ISREF";
    public static final String READRIGHT		= "DOCUMENT.READ";
    */

    public static final String GLOBALRIGHT_URI_OSS                           = "GLOBALRIGHT.URI.OSS";

    public static final String GLOBALRIGHT_URI_HTTP                          = "GLOBALRIGHT.URI.HTTP";

    public static final String GLOBALRIGHT_URI_FILE                          = "GLOBALRIGHT.URI.FILE";

    public static final String GLOBALRIGHT_URI_SPL                           = "GLOBALRIGHT.URI.SPL";

    public static final String GLOBALRIGHT_URI_GETDOCS                       = "GLOBALRIGHT.URI.GETDOCS";

    public static final String GLOBALRIGHT_VISUALISATION_VISUMODE_DIRECT     = "GLOBALRIGHT.VISUALISATION.VISUMODE.DIRECT";

    public static final String GLOBALRIGHT_VISUALISATION_VISUMODE_APPLETZOOM = "GLOBALRIGHT.VISUALISATION.VISUMODE.APPLETZOOM";

    public static final String GLOBALRIGHT_VISUALISATION_VISUMODE_APPLETSPAN = "GLOBALRIGHT.VISUALISATION.VISUMODE.APPLETSPAN";

    public static final String GLOBALRIGHT_VISUALISATION_VISUMODE_AISVIEWER  = "GLOBALRIGHT.VISUALISATION.VISUMODE.AISVIEWER";

    public static final String GLOBALRIGHT_VISUALISATION_VISUMODE_MAXIM      = "GLOBALRIGHT.VISUALISATION.VISUMODE.MAXIMVIEWER";

    public static final String GLOBALRIGHT_VISUALISATION_VISUMODE_SAVE       = "GLOBALRIGHT.VISUALISATION.VISUMODE.SAVE";

    public static final String GLOBALRIGHT_VISUALISATION_ROTATION            = "GLOBALRIGHT.VISUALISATION.ROTATION";

    public static final String GLOBALRIGHT_VISUALISATION_SCALING             = "GLOBALRIGHT.VISUALISATION.SCALING";

    public static final String GLOBALRIGHT_VISUALISATION_SCALINGAUTO         = "GLOBALRIGHT.VISUALISATION.SCALINGAUTO";

    public static final String GLOBALRIGHT_VISUALISATION_MIRROR_HORIZONTAL   = "GLOBALRIGHT.VISUALISATION.MIRROR.HORIZONTAL";

    public static final String GLOBALRIGHT_VISUALISATION_MIRROR_VERTICAL     = "GLOBALRIGHT.VISUALISATION.MIRROR.VERTICAL";

    public static final String GLOBALRIGHT_VISUALISATION_FORMAT_JPEG         = "GLOBALRIGHT.VISUALISATION.FORMAT.JPEG";

    public static final String GLOBALRIGHT_VISUALISATION_FORMAT_TIFF         = "GLOBALRIGHT.VISUALISATION.FORMAT.TIFF";

    public static final String GLOBALRIGHT_VISUALISATION_FORMAT_PNG          = "GLOBALRIGHT.VISUALISATION.FORMAT.PNG";

    public static final String GLOBALRIGHT_RIGHT                             = "GLOBALRIGHT.RIGHT";

    public static final String GLOBALRIGHT_HIDEZONE                          = "GLOBALRIGHT.HIDEZONE";

    public static final String DOCUMENT_READ                                 = "DOCUMENT.READ";

    public static final String DOCUMENT_WRITE                                = "DOCUMENT.WRITE";

    public static final String DOCUMENT_DELETE                               = "DOCUMENT.DELETE";

    public static final String DOCUMENT_ISREF                                = "DOCUMENT.ISREF";

    public static final String TRACE_EVERSUITE                               = "EVERSUITE";

    public static final String MAXOCR_PROCESSOR                              = "MaxOcr";

    public static final String ASPRISE_PROCESSOR                             = "Asprise";
    
    /*-------Added--*/
    public static final String CSPARAM_DOCCLASSTYPES  = "DocClassTypes";
    public static final String CSPARAM_ANNOTCLASSTYPES  = "AnnotClassTypes";
    
    
    /*
     * Added
     * */

	private String             aisVisuMode;

    private String             aisVisuModeExt;

    private String             aisFormat;

    private int                aisScale;

    private int                aisMaxSize;

    private int                aisMaxSizeX;

    private int                aisMaxSizeY;

    private int                aisRotate;

    private String             aisTransform;

    private int                aisBrightness;

    private int                aisPage;

    private String             aisLocation;

    private String             aisCropRgn;

    private String             aisFusion;

    private int                aisScaleMaxImgMode;

    private String             user;

    private String             action;

    private String             imageProcessor;

    private long               maxTimeInCache;

    private long               maxWeightInCache;

    private boolean            aisCacheEnable;

    private String             aisAppletScroll;

    private String             aisCopyright;

    private String             copyRight;

    private String             copyrightString;

    private String             copyrightFont;

    private String             copyrightURI;

    private int                copyrightFontSize;

    private String             copyrightLimit;

    private String             copyrightField;

    private long               aisMaxAutoGray;

    private String             aisDefaultICCProfilePath;

    private String             aisDefaultICCProfileCMYK;

    private String             aisDefaultICCProfileRGB;

    private boolean            aisSecurity;

    private String             aisSecurityDataBase;

    private boolean            aisSecurityExclusiveMode;

    private long               aisBufferSize;

    private double             aisJPEGQuality;

    private int                aisDensity;

    private String             szBorderColor;

    private String             szScrollBoxColor;

    private String             szSizeFrame;

    private String             aisRightName;

    private String             aisRightRole;

    private boolean            aisRightValue;

    private String             aisDocURI;

    private String             aisRefURI;

    private String             aisMergeType;

    private Color              aisBackgroungMask;

    private String             aisRightList;

    private String             aisTraceMode;

    private String             aisXMLEmbendedFontPath;

    private String             aisTTFFontPath;

    private String             aisFOPCFGFontPath;

    private String             aisWords;

    private String             aisHighlightPDF;

    private String             aisMaximParam;

    private String             aisSessionID;

    private String             aisContextES;

    private String             aisDocType;

    private String             aisCropColor;

    private String             aisViewerAppletDefaultZoom;

    private boolean            fullInfo;

    private boolean            pdfthumbnail;

    private String             imageLoadingCacheType;

    private TableDesc             aisTableDesc;

    public AisParams() {
        user = clsStaticData.getGuestUserCode();
        imageProcessor = "jai";
        maxTimeInCache = 60;
        aisCacheEnable = ((ServiceImpl) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS))).getParamValue("AisCacheEnable",
                                                                                                                                      "true").equals("true");
        aisAppletScroll = "";
        aisMaxAutoGray = 0;
        aisDefaultICCProfilePath = "app/conf/ICCProfiles";
        aisDefaultICCProfileCMYK = "EuroscaleCoated.icc";
        aisDefaultICCProfileRGB = "AdobeRGB1998.icc";
        aisSecurity = false;
        aisSecurityDataBase = clsStaticData.dPortalDBName;
        aisSecurityExclusiveMode = false;
        aisBufferSize = 2048;
        aisJPEGQuality = 0.75;
        aisDensity = 300;
        copyRight = "no";
        copyrightString = "";
        copyrightFont = "Arial";
        copyrightFontSize = 10;
        copyrightLimit = "30%";
        aisVisuMode = "Direct";
        aisFormat = MimeUtil.IMAGE_JPEG;
        aisScale = 100;
        aisMaxSize = 0;
        aisMaxSizeX = 0;
        aisMaxSizeY = 0;
        aisRotate = 0;
        aisTransform = "";
        aisBrightness = 0;
        aisPage = 1;
        aisLocation = "";
        aisCropRgn = "";
        aisFusion = "";
        szBorderColor = "FF0000";
        szScrollBoxColor = "FF0000";
        szSizeFrame = "600";
        action = "";
        copyrightURI = "";
        copyrightField = "";
        aisVisuModeExt = "";
        aisRightName = "";
        aisRightRole = "";
        aisRightValue = false;
        aisDocURI = "";
        aisRefURI = "";
        aisMergeType = "PDF";
        try {
            aisBackgroungMask = new Color(0, 0, 0);
        }
        catch (Exception e) {
            clsStaticData.tra.error("It may miss libXp package");
            es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
            aisBackgroungMask = null;
        }
        aisTraceMode = TRACE_EVERSUITE;
        aisXMLEmbendedFontPath = "";
        aisTTFFontPath = "";
        aisFOPCFGFontPath = "";
        aisWords = "";
        aisMaximParam = "";
        aisSessionID = "";
        aisContextES = "";
        aisDocType = "";
        aisCropColor = "255,255,255";
        aisViewerAppletDefaultZoom = "fit";
        fullInfo = false;
        aisCopyright = null;
        pdfthumbnail = false;
        imageLoadingCacheType = "";
        aisTableDesc = null;
    }

    public String getImageLoadingCacheType() {
        return imageLoadingCacheType;
    }

    public void setImageLoadingCacheType(String cacheType) {
        this.imageLoadingCacheType = cacheType;
    }

    public boolean getPDFthumbnailParam() {
        return pdfthumbnail;
    }

    public void setPDFthumbnailParam(boolean pdfThumbnails) {
        this.pdfthumbnail = pdfThumbnails;
    }

    public String getAisViewerAppletDefaultZoom() {
        return aisViewerAppletDefaultZoom;
    }

    public void setAisViewerAppletDefaultZoom(String zoom) {
        this.aisViewerAppletDefaultZoom = zoom;
    }

    public String getCropColor() {
        return aisCropColor;
    }

    public void setCropColor(String cropColor) {
        this.aisCropColor = cropColor;
    }

    public void setContextES(String context) {
        this.aisContextES = context;
    }

    public String getContextES() {
        return aisContextES;
    }

    public void setDocType(String context) {
        this.aisDocType = context;
    }

    public String getDocType() {
        return aisDocType;
    }

    public String getSessionID() {
        return aisSessionID;
    }

    public void setSessionID(String sessionID) {
        this.aisSessionID = sessionID;
    }

    public String getMaximParam() {
        return aisMaximParam;
    }

    public void setMaximParam(String paramMaxim) {
        this.aisMaximParam = paramMaxim;
    }

    public void setHighlightPDF(String mode) {
        this.aisHighlightPDF = mode;
    }

    public String getHighlightPDF() {
        return aisHighlightPDF;
    }

    public void setWords(String words) {
        this.aisWords = words;
    }

    public String getWords() {
        return aisWords;
    }

    public void setXMLEmbendedFontPath(String xmlEmbendedFontPath) {
        this.aisXMLEmbendedFontPath = xmlEmbendedFontPath;
    }

    public void setTTFFontPath(String ttfFontPath) {
        this.aisTTFFontPath = ttfFontPath;
    }

    public void setFOPCFGFontPath(String fOPCFGFontPath) {
        this.aisFOPCFGFontPath = fOPCFGFontPath;
    }

    public void setModeTrace(String aisTraceMode) {
        this.aisTraceMode = aisTraceMode;
    }

    public String getModeTrace() {
        return aisTraceMode;
    }

    public void aisTraceDebug(String trace) {
        if (getModeTrace().compareToIgnoreCase(TRACE_EVERSUITE) == 0) {
            clsStaticData.tra.debug(trace);
        }
        else {
            System.out.println(trace);
        }
    }

    public void aisTraceError(String trace) {
        if (getModeTrace().compareToIgnoreCase(TRACE_EVERSUITE) == 0) {
            clsStaticData.tra.error(trace);
        }
        else {
            System.err.println(trace);
        }
    }

    public void aisTraceInfo(String trace) {
        if (getModeTrace().compareToIgnoreCase(TRACE_EVERSUITE) == 0) {
            clsStaticData.tra.info(trace);
        }
        else {
            System.out.println(trace);
        }
    }

    public void setRightListXml(String strXml) {
        this.aisRightList = strXml;
    }

    public String getRightListXml() {
        return (aisRightList);
    }

    public void setBackgroundColorMask(String color) {
        int pos = -1;
        int red = 0;
        int green = 0;
        int blue = 0;
        if ((pos = color.indexOf(",")) > 0) {
            red = new Integer(color.substring(0, pos)).intValue();
            color = color.substring(pos + 1, color.length());
            if ((pos = color.indexOf(",")) > 0) {
                green = new Integer(color.substring(0, pos)).intValue();
                color = color.substring(pos + 1, color.length());
                blue = new Integer(color).intValue();
            }
        }
        aisBackgroungMask = new Color(red, green, blue);
    }

    public Color getBackgroundColorMask() {
        return aisBackgroungMask;
    }

    public void setRightName(String aisRightName) {
        this.aisRightName = aisRightName;
    }

    public String getRightName() {
        return aisRightName;
    }

    public void setMergeType(String aisMergeType) {
        this.aisMergeType = aisMergeType;
    }

    public String getMergeType() {
        return aisMergeType;
    }

    public void setRefURI(String aisRefURI) {
        this.aisRefURI = aisRefURI;
    }

    public String getRefURI() {
        return aisRefURI;
    }

    public void setRightRole(String aisRightRole) {
        this.aisRightRole = aisRightRole;
    }

    public String getRightRole() {
        return aisRightRole;
    }

    public void setRightValue(boolean value) {
        this.aisRightValue = value;
    }

    public boolean getRightValue() {
        return aisRightValue;
    }

    public void setDocURI(String aisDocURI) {
        this.aisDocURI = aisDocURI;
    }

    public String getDocURI() {
        return aisDocURI;
    }

    public void setCopyrightURI(String copyrightURI) {
        this.copyrightURI = copyrightURI;
    }

    public String getCopyrightURI() {
        return copyrightURI;
    }

    public void setCopyrightField(String copyrightField) {
        this.copyrightField = copyrightField;
    }

    public String getCopyrightField() {
        return copyrightField;
    }

    public void setUserCode(String user) {
        this.user = user;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getAction() {
        return action;
    }

    public void setImageProcessor(String processor) {
        this.imageProcessor = processor;
    }

    public void setMaxTime(long maxTime) {
        this.maxTimeInCache = maxTime;
    }

    public void setCacheMaxWeight(long maxWeight) {
        this.maxWeightInCache = maxWeight;
    }

    public long getCacheMaxWeight() {
        return maxWeightInCache;
    }

    public void setCache(boolean aisCacheEnable) {
        this.aisCacheEnable = aisCacheEnable;
    }

    public void setAppletScroll(String aisAppletScroll) {
        this.aisAppletScroll = aisAppletScroll;
        if (aisAppletScroll.length() > 0) {
            XMLUtil domApplet = new XMLUtil();
            try {
                HashtableParams appletHashTable = domApplet.getXmlParams(this.aisAppletScroll);
                szBorderColor = appletHashTable.getString(XML_AIS_APPLET_COLOR_BORDER);
                szScrollBoxColor = appletHashTable.getString(XML_AIS_APPLET_COLOR_SCROLL);
                szSizeFrame = appletHashTable.getString(XML_AIS_APPLET_SIZE);
            }
            catch (Exception e) {
                aisTraceDebug(e.getMessage());
            }
        }
    }

    public String getszBorderColor() {
        return szBorderColor;
    }

    public String getszScrollBoxColor() {
        return szScrollBoxColor;
    }

    public void setszSizeFrame(String szSizeFrame) {
        this.szSizeFrame = szSizeFrame;
    }

    public void gsetAisszBorderColor(String szBorderColor) {
        this.szBorderColor = szBorderColor;
    }

    public void getsszScrollBoxColor(String szScrollBoxColor) {
        this.szScrollBoxColor = szScrollBoxColor;
    }

    public String getszSizeFrame() {
        return szSizeFrame;
    }

    public void setCopyrightXML(String aisCopyright) {
        this.aisCopyright = aisCopyright;
        if (aisCopyright != null && aisCopyright.length() > 0) {
            XMLUtil copyright = new XMLUtil();
            try {
                HashtableParams hashTableCopyright = copyright.getXmlParams(aisCopyright);
                copyRight = hashTableCopyright.getString(XML_AIS_COPYRIGHT_ENABLED);
                copyrightString = hashTableCopyright.getString(XML_AIS_COPYRIGHT_STRING);
                copyrightFont = hashTableCopyright.getString(XML_AIS_COPYRIGHT_FONT);
                copyrightFontSize = new Integer(
                        hashTableCopyright.getString(XML_AIS_COPYRIGHT_FONT_SIZE)).intValue();
                copyrightLimit = hashTableCopyright.getString(XML_AIS_COPYRIGHT_LIMIT);
            }
            catch (Exception e) {
                aisTraceInfo(e.getMessage());
                return;
            }
        }

    }

    public void setMaxAutoGray(long aisMaxAutoGray) {
        if (aisMaxAutoGray < 0)
            this.aisMaxAutoGray = 0;
        else if (aisMaxAutoGray > 100)
            this.aisMaxAutoGray = 40;
        else
            this.aisMaxAutoGray = aisMaxAutoGray;
    }

    public void setDefaultICCProfilePath(String aisDefaultICCProfilePath) {
        this.aisDefaultICCProfilePath = aisDefaultICCProfilePath;
    }

    public void setDefaultICCProfileCMYK(String aisDefaultICCProfileCMYK) {
        this.aisDefaultICCProfileCMYK = aisDefaultICCProfileCMYK;
    }

    public void setDefaultICCProfileRGB(String aisDefaultICCProfileRGB) {
        this.aisDefaultICCProfileRGB = aisDefaultICCProfileRGB;
    }

    public void setSecurity(boolean aisSecurity) {
        this.aisSecurity = aisSecurity;
    }

    public void setSecurityExclusiveMode(boolean aisSecurityExclusiveMode) {
        this.aisSecurityExclusiveMode = aisSecurityExclusiveMode;
    }

    public void setSecurityDataBase(String aisSecurityDataBase) {
        this.aisSecurityDataBase = aisSecurityDataBase;
    }

    public void setBufferSize(long aisBufferSize) {
        this.aisBufferSize = aisBufferSize;
    }

    public void setJPEGQuality(double aisJPEGQuality) {
        this.aisJPEGQuality = aisJPEGQuality;
    }

    public void setDensity(int aisDensity) {
        this.aisDensity = aisDensity;
    }

    public void setVisuMode(String aisVisuMode) {
        this.aisVisuMode = aisVisuMode;
    }

    public void setVisuModeExt(String aisVisuModeExt) {
        this.aisVisuModeExt = aisVisuModeExt;
    }

    public void setFormat(String aisFormat) {
        this.aisFormat = aisFormat;
    }

    public void setTransform(String aisTransform) {
        this.aisTransform = aisTransform;
    }

    public void setLocation(String aisLocation) {
        this.aisLocation = aisLocation;
    }

    public void setCropRgn(String aisCropRgn) {
        this.aisCropRgn = aisCropRgn;
    }

    public void setFusion(String aisFusion) {
        this.aisFusion = aisFusion;
    }

    public void setScale(int aisScale) {
        if (aisScale > 0) {
            this.aisScale = aisScale;
        }
        else
            this.aisScale = 100;
    }

    public void setScaleMaxImgMode(int aisScaleMaxImgMode) {
        this.aisScaleMaxImgMode = aisScaleMaxImgMode;
    }

    public void setMaxSize(int maxSize) {
        if (maxSize > 0) {
            this.aisMaxSize = maxSize;
        }
        else
            this.aisMaxSize = 0;
    }

    public void setMaxSizeX(int maxSize) {
        if (maxSize > 0) {
            this.aisMaxSizeX = maxSize;
        }
        else
            this.aisMaxSizeX = 0;
    }

    public void setMaxSizeY(int maxSize) {
        if (maxSize > 0) {
            this.aisMaxSizeY = maxSize;
        }
        else
            this.aisMaxSizeY = 0;
    }

    public void setRotate(int angle) {
        if ((angle >= 0) && (angle <= 360)) {
            this.aisRotate = angle;
        }
        else
            this.aisRotate = 0;
    }

    public void setPage(int page) {
        if (page > 0) {
            this.aisPage = page;
        }
        else
            this.aisPage = 1;
    }

    public void setBrightness(int value) {
        if ((value >= -100) && (value <= 100)) {
            this.aisBrightness = value;
        }
        else
            this.aisBrightness = 0;
    }

    public void setFullInfo(boolean full) {
        this.fullInfo = full;
    }

    public boolean getFullInfo() {
        return fullInfo;
    }

    public String getUserCode() {
        return user;
    }

    public String getImageProcessor() {
        return (imageProcessor);
    }

    public long getMaxTime() {
        return maxTimeInCache;
    }

    public boolean getCache() {
        return aisCacheEnable;
    }

    public String getAppletScroll() {
        return aisAppletScroll;
    }

    public String getCopyright() {
        return (copyrightString);
    }

    public String getCopyrightXML() {
        return (aisCopyright);
    }

    public String getCopyrightFont() {
        return (copyrightFont);
    }

    public int getCopyrightFontSize() {
        return (copyrightFontSize);
    }

    public String getCopyrightLimit() {
        return (copyrightLimit);
    }

    public String getCopyrightStringValue() {
        return (copyrightString);
    }

    public String getCopyrightStatus() {
        return (copyRight);
    }

    public long getMaxAutoGray() {
        return aisMaxAutoGray;
    }

    public String getDefaultICCProfilePath() {
        return aisDefaultICCProfilePath;
    }

    public String getDefaultICCProfileCMYK() {
        return aisDefaultICCProfileCMYK;
    }

    public String getDefaultICCProfileRGB() {
        return aisDefaultICCProfileRGB;
    }

    public boolean getSecurity() {
        return aisSecurity;
    }

    public boolean getSecurityExclusiveMode() {
        return aisSecurityExclusiveMode;
    }

    public String getSecurityDataBase() {
        return aisSecurityDataBase;
    }

    public long getBufferSize() {
        return aisBufferSize;
    }

    public double getJPEGQuality() {
        return aisJPEGQuality;
    }

    public int getDensity() {
        return (aisDensity);
    }

    public String getVisuMode() {
        return aisVisuMode;
    }

    public String getVisuModeExt() {
        return aisVisuModeExt;
    }

    public String getFormat() {
        return aisFormat;
    }

    public String getTransform() {
        return aisTransform;
    }

    public String getLocation() {
        return aisLocation;
    }

    public String getCropRgn() {
        return aisCropRgn;
    }

    public String getFusion() {
        return aisFusion;
    }

    public int getScale() {
        return aisScale;
    }

    public int getScaleWithMode() {
        return aisScaleMaxImgMode;
    }

    public int getMaxSize() {
        return aisMaxSize;
    }

    public int getMaxSizeX() {
        return aisMaxSizeX;
    }

    public int getMaxSizeY() {
        return aisMaxSizeY;
    }

    public int getRotate() {
        return aisRotate;
    }

    public int getPage() {
        return aisPage;
    }

    public int getBrightness() {
        return aisBrightness;
    }

    public String getXMLEmbendedFontPath() {
        return aisXMLEmbendedFontPath;
    }

    public String getTTFFontPath() {
        return aisTTFFontPath;
    }

    public String getFOPCFGFontPath() {
        return (aisFOPCFGFontPath);
    }

    public TableDesc getAisTableDesc() {
        return aisTableDesc;
    }

    public void setAisTableDesc(TableDesc aisTableDesc) {
        this.aisTableDesc = aisTableDesc;
    }
    
    public static String getCsparamDocclasstypes() {
		return CSPARAM_DOCCLASSTYPES;
	}

	public static String getCsparamAnnotclasstypes() {
		return CSPARAM_ANNOTCLASSTYPES;
	}
}
