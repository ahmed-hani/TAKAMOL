/*
 * Created on 13 nov. 2004
 *
 * To change the template for this generated file go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
package es.cls.ais;

import java.awt.Point;
import java.awt.Rectangle;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import org.jdom.Attribute;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.JDOMException;
import org.jdom.input.SAXBuilder;

import es.cls.ais.pdf.aisPdfReader;
import es.cls.ais.pdf.a1b.aisPDFAValidator;
import es.cls.ais.svg.aisSvg;
import es.cls.ais.svg.aisSvgConfig;
import es.cls.api.OSSAPI;
import es.cls.core.clsStaticData;
import es.cls.core.db.DbUri;
import es.cls.core.security.right.Actor;
import es.cls.core.security.right.RightItem;
import es.cls.core.service.ServiceImpl;
import es.cls.core.service.ServiceManager;
import es.cls.core.sysobjects.User;
import es.cls.core.template.Template;
import es.cls.core.tools.MimeUtil;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocRevision;
import es.cls.solution.cold.splTable;
import es.cls.solution.photo.clsIPTC;
import es.cls.solution.spl.splDocMap;
import es.cls.uri.ESURI;
import es.cls.uri.ESURIException;
import es.cls.uri.URISolver;
import es.cls.uri.driver.OSS;

/**
 * <br/>
 * $Revision: 1.1 $
 * <br/>
 * $Date: 2017/06/21 08:12:06 $
 */
public class EsAis {

    private static final String TAG_VIEWDOC                = "ViewDoc :";

    private static final String TAG_NOP                   = "_nop_";

    private static final String TAG_ROLENAME              = "RoleName";

    private static final String TAG_VALUE                 = "Value";

    public static final int     FATAL_ERROR                = -1;

    public static final int     SEND_PICTURE_TO_STREAM     = 0;

    public static final int     SEND_PICTURE_WITH_APPLET   = 1;

    public static final int     SEND_ERROR                 = 2;

    public static final int     SEND_TO_SAVE               = 3;

    public static final int     BUFFER_PDF                 = 4;

    public static final int     SEND_PICTURE_TO_FILE       = 5;

    public static final String  ROOT_XML_REFERENCE_LIST    = "AisReferenceList";

    public static final String  ROOT_XML_ADD_MASK_FROM_REF = "AisAddMaskFromRef";

    public static final String  ROOT_XML_GET_RIGHT_LIST    = "AisRightElement";

    private String              imageProcessor             = null;

    private String              infoMessage;

    private boolean             exclusiveMode;

    private boolean             security;

    private aisRight            right;

    private String              extension;

    private AisService          service;

    private String              contextPath;

    private String              esPath;

    private String              realURI;

    private String              location;

    private String              mimeType;

    private AisCache            cachePicture;

    private AisParams           aisParams;

    // protected Hashtable _PictureInCache = null;

    public EsAis(AisParams aisParams, AisCache cachePicture) {
        this.aisParams = aisParams;
        infoMessage = null;
        mimeType = null;
        location = null;
        security = true;
        exclusiveMode = false;
        extension = "";
        this.cachePicture = cachePicture;
        esPath = null;
        setSecurity(this.aisParams.getSecurity());
        setExclusiveMode(this.aisParams.getSecurityExclusiveMode());
        setImageProcessor(this.aisParams.getImageProcessor());
        if (this.aisParams.getSecurity()) {
            service = (AisService) clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS);
            right = (aisRight) service.getRightManager();
        }
        else {
            service = null;
            right = null;
        }
    }

    private boolean haveCache() {
        return cachePicture != null && aisParams.getCache();
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setESPath(String esPath) {
        this.esPath = esPath;
    }

    public String getESPath() {
        return esPath;
    }

    public AisCache getAisCache() {
        return cachePicture;
    }

    public void setAisCache(AisCache cache) {
        this.cachePicture = cache;
    }

    public AisService getAisService() {
        return service;
    }

    public aisRight getAisRightManager() {
        return right;
    }

    public void setContextPath(String contextPath) {
        this.contextPath = contextPath;
    }

    public String getContextPath() {
        return contextPath;
    }

    public void setRealURI(String realURI) {
        this.realURI = realURI;
    }

    public String getRealURI() {
        return realURI;
    }

    public void setInfoMessage(String infoMessage) {
        this.infoMessage = infoMessage;
    }

    public String getInfoMessage() {
        return infoMessage;
    }

    public boolean getSecurity() {
        return security;
    }

    public void setSecurity(boolean security) {
        this.security = security;
    }

    public boolean getExclusiveMode() {
        return exclusiveMode;
    }

    public void setExclusiveMode(boolean exclusiveMode) {
        this.exclusiveMode = exclusiveMode;
    }

    public String getImageProcessor() {
        return imageProcessor;
    }

    public void setImageProcessor(String imageProcessor) {
        if (imageProcessor == null) {
            imageProcessor = "jai";
        }
        this.imageProcessor = imageProcessor;
    }

    private AISInterface getAisInstance() {

        return new aisJai();
    }

    private int maskRegion(
                           String userCode,
                           String location,
                           int page,
                           String visuModeExt,
                           int scale,
                           float maxsize,
                           AISInterface picture) {

        long start = System.currentTimeMillis();

        int retour = 0;

        if (security) {
            Vector<maskRgn> v = right.getMaskRegion(userCode,
                                                    location,
                                                    new Integer(page).toString());

            if ((v != null) && (v.size()) > 0) {
                // / éléments trouvés ---
                // / effectuer le traitement pour les masques.
                maskRgnList list = new maskRgnList(getRealURI());
                if (!visuModeExt.equalsIgnoreCase("true")) {
                    for (int i = 0; i < v.size(); i++) {
                        int left = -1;
                        int top = -1;
                        int width = -1;
                        int height = -1;
                        maskRgn mask = v.get(i);
                        Rectangle r = mask.getMaskRgn();

                        if (scale != 100) {
                            left = (r.x * scale) / 100;
                            top = (r.y * scale) / 100;
                            width = (r.width * scale) / 100;
                            height = (r.height * scale) / 100;
                        }
                        else if (maxsize != 0) {
                            left = (int) (r.x * maxsize) / 100;
                            top = (int) (r.y * maxsize) / 100;
                            width = (int) (r.width * maxsize) / 100;
                            height = (int) (r.height * maxsize) / 100;
                        }
                        else {
                            left = r.x;
                            top = r.y;
                            width = r.width;
                            height = r.height;
                        }
                        r = new Rectangle(left, top, width, height);
                        mask.setMaskRgn(r);
                        // maskRgn mask = new maskRgn("", maskRgn.TYPE_MASK, -1, -1, r, "", "",
                        // "",new Color(255,255,255),null, 1, 0);
                        list.addRgn(mask);
                    }
                    if (picture.addMaskListToPicture(list,
                                                     aisParams.getBackgroundColorMask()) == -1) {
                        setInfoMessage("Can't mask picture : " + location);
                        retour = -1;
                    }
                }
            }
        }

        long end = System.currentTimeMillis();
        aisParams.aisTraceDebug("Execute time : [MaskRegion]" + (end - start));
        return retour;
    }

    public boolean isUrl(String url) {
        boolean retour = false;

        long start = System.currentTimeMillis();
        try {
            ESURI uri = URISolver.resolve(url, null);
            String resulturl = uri.obtainFile();
            location = resulturl;
            url = resulturl;
            retour = true;
        }
        catch (Exception e) {
            aisParams.aisTraceDebug(e.getMessage());
        }
        long end = System.currentTimeMillis();
        aisParams.aisTraceDebug("Execute time : [IsUrl]" + (end - start));
        return retour;
    }

    private int parseParamToInt(String param) {
        try {
            int value = Integer.parseInt(param);
            return value;

        }
        catch (NumberFormatException e) {
            return 0;
        }
    }

    private String getAisUrl(String format, int reduce) {
        return getAisUrl(format, reduce, false);
    }

    private String getAisUrl(String format, int reduce, boolean forMaximView) {
        //
        // reduce doit etre exprimé en %
        // Il permet de fixer la taille de la vignette pour les applets
        // de zoom et de Span. Ce paramètre est appliqué sur la valeur
        // de scale ou de maxsize d'origine
        //
        String url = null;
        url = "AisManager?Action=" + aisParams.getAction();
        url = url + "&" + AisParams.PARAM_LOCATION + "=" + aisParams.getLocation();
        if (forMaximView) {
            url = url + "&" + AisParams.PARAM_PAGE + "=99999";
        }
        else {
            url = url + "&" + AisParams.PARAM_PAGE + "=" + aisParams.getPage();
        }
        url = url + "&" + AisParams.PARAM_ROTATE + "=" + aisParams.getRotate();
        url = url + "&" + AisParams.PARAM_TRANSFORM + "=" + aisParams.getTransform();
        url = url + "&" + AisParams.PARAM_BRIGHTNESS + "=" + aisParams.getBrightness();

        //
        // Pour activer le bon decodeur image
        // Tiffy recherche ds l'url d'appel une extension de fichier
        // Pour contourner ce problème, il faut ajouter a l'Url
        // un paramètre supplémentaire permettant à tiffy de detecter la nature
        // du document
        // Le paramètre est construit de la maniere suivante :
        // le format réclamé par exemple image/png ds le parametre PARAM_FORMAT
        // On remplace le '/' par '.'
        // On ajoute en fin d'url le paramètre FileFormat
        //
        //
        String fileFormat = null;
        if (format.equalsIgnoreCase("")) {
            fileFormat = new String(aisParams.getFormat());
        }
        else {
            fileFormat = format;
        }
        String visuMode = new String(aisParams.getVisuMode());
        if (visuMode.compareTo(AisParams.ZOOM_MODE) != 0) {
            url = url + "&" + AisParams.PARAM_CROPRGN + "=" + aisParams.getCropRgn();
        }
        if ((visuMode.compareTo(AisParams.SPAN_MODE) == 0) || ((visuMode.compareTo(AisParams.ZOOM_MODE) == 0) && (reduce != 0))) {
            fileFormat = MimeUtil.IMAGE_JPEG; // Dans ce mode de visu les autres
            // formats ne sont pas supportés
            url = url + "&" + AisParams.PARAM_FORMAT + "=" + fileFormat;

        }
        if ((visuMode.compareTo(AisParams.MASK_MODE) == 0) || ((visuMode.compareTo(AisParams.ZOOM_MODE) == 0) && (reduce != 0))) {
            if (format.equalsIgnoreCase("")) {
                fileFormat = MimeUtil.IMAGE_JPEG; // Dans ce mode de visu les autres
                // formats ne sont pas supportés
            }

        }
        url = url + "&" + AisParams.PARAM_FORMAT + "=" + fileFormat;
        fileFormat = fileFormat.replace('/', '.');

        if (visuMode.compareTo(AisParams.ZOOM_MODE) != 0) {
            int value;
            if ((value = aisParams.getMaxSize()) != 0) {
                if (reduce > 0) {
                    value = (value * reduce) / 100;
                }
                url = url + "&" + AisParams.PARAM_MAXSIZE + "=" + value;
            }
            else {
                value = aisParams.getScale();
                if (reduce > 0) {
                    value = (value * reduce) / 100;
                }
                url = url + "&" + AisParams.PARAM_SCALE + "=" + value;
            }
        }
        else {
            int value = aisParams.getScale();
            if (reduce > 0) {
                value = (value * reduce) / 100;
            }
            url = url + "&" + AisParams.PARAM_SCALE + "=" + value;
        }

        url = url + "&VisuMode=Direct&FileExt=" + fileFormat;

        return url;
    }

    public String sendPictureWithMaxim(String paramMaxim) {
        return sendPictureWithMaxim(paramMaxim, false);
    }

    public String sendPictureWithMaxim(String paramMaxim, boolean allowMultiPage) {
        StringBuffer htmlResult = new StringBuffer(1000);
        htmlResult.append("<HTML>");
        htmlResult.append("<HEAD>");
        htmlResult.append("<TITLE>AisManager</TITLE>");
        htmlResult.append("</HEAD>");
        htmlResult.append("<script language=\"Javascript\">");
        htmlResult.append(paramMaxim);
        htmlResult.append("function load(){");
        htmlResult.append("loadParameters();");
        htmlResult.append("DMaxImg1.ViewLoadHTTPAnnotation=false;");
        htmlResult.append("DMaxImg1.viewAddDocFree(\"" + aisParams.getContextES() + "/" + getAisUrl(aisParams.getFormat(),
                                                                                                    0,
                                                                                                    allowMultiPage) + "&ESSessionId=" + aisParams.getSessionID() + "&Format=" + aisParams.getFormat() + "&maxim=true" + "\",0," + aisParams.getScaleWithMode() + ");");
        htmlResult.append("}");
        htmlResult.append("</script>");
        htmlResult.append("<BODY onload=load()>");
        htmlResult.append("<OBJECT id=DMaxImg1 style=\"WIDTH: 100%; HEIGHT: 100%\" ");
        htmlResult.append("classid=clsid:81569193-E947-11D0-A124-0040052173C4>");
        htmlResult.append("<PARAM NAME=\"_Version\" VALUE=\"65536\">");
        htmlResult.append("<PARAM NAME=\"_ExtentX\" VALUE=\"17119\">");
        htmlResult.append("<PARAM NAME=\"_ExtentY\" VALUE=\"11007\">");
        htmlResult.append("<PARAM NAME=\"_StockProps\" VALUE=\"96\">");
        htmlResult.append("<PARAM NAME=\"BorderStyle\" VALUE=\"0\">");
        htmlResult.append("<PARAM NAME=\"Enabled\" VALUE=\"1\">");
        htmlResult.append("</OBJECT>");
        htmlResult.append("</HTML>");
        return (htmlResult.toString());
    }

    public String sendPictureWithApplet(int appletType, AISInterface picture) {
        String szBorderColor;
        String szScrollBoxColor;
        String szSizeFrame;
        szBorderColor = "FF0000";
        szScrollBoxColor = "FF0000";
        szSizeFrame = "600";

        String htmlResult = "";

        szBorderColor = aisParams.getszBorderColor();
        szScrollBoxColor = aisParams.getszScrollBoxColor();
        szSizeFrame = aisParams.getszSizeFrame();

        int width = 0;
        int height = 0;
        if ((appletType == 0) || (appletType == 2)) {
            width = (picture.getWidth() / 2) + 10;
            height = (picture.getHeight() / 2) + 10;
        }

        switch (appletType) {
        case 0:
            htmlResult = "<html>\n";
            htmlResult = htmlResult + "<head><title>AisManager</title></head>\n";
            htmlResult = htmlResult + "<body>\n";
            htmlResult = htmlResult + "<applet ARCHIVE=\"scrollmap.jar\" codebase=\"" + contextPath + "/applets\" CODE=\"es.applet.scrollbox.scrolling_imagemap.class\" WIDTH=\"" + width + "\" HEIGHT=\"" + height + "\">\n";
            htmlResult = htmlResult + "<param name=\"scrollBoxColor\" value=\"005231\">\n";
            htmlResult = htmlResult + "<param name=\"borderColor\" value=\"005231\">\n";
            htmlResult = htmlResult + "<param name=\"imagemap_file_name\" value=\"" + contextPath + "/" + getAisUrl("",
                                                                                                                    0) + "\">\n";
            htmlResult = htmlResult + "<param name=\"index_file_name\" value=\"" + contextPath + "/" + getAisUrl("",
                                                                                                                 25) + "\">\n";
            htmlResult = htmlResult + "<param name=\"scale\" value=\"2\">\n";
            htmlResult = htmlResult + "<param name=\"imagemap_data\" value=\"1,1,2,2,empty.html\">\n";
            htmlResult = htmlResult + "</applet>\n";
            htmlResult = htmlResult + "</body></html>\n";
            break;
        case 1:
            htmlResult = "<html>\n";
            htmlResult = htmlResult + "<head><title>AisManager</title></head>\n";
            htmlResult = htmlResult + "<body>\n";
            htmlResult = htmlResult + "<applet ARCHIVE=\"Tiffy.jar\" codebase=\"" + contextPath + "/applets\" CODE=\"TiffyApplet.class\" WIDTH=\"100%\" HEIGHT=\"90%\">\n";
            htmlResult = htmlResult + "<param name=\"cabbase\" value=\"Tiffy.cab\"/>\n";
            htmlResult = htmlResult + "<param name=\"FileName\" value=\"" + contextPath + "/" + getAisUrl("",
                                                                                                          0) + "\"/>\n";
            htmlResult = htmlResult + "<param name=\"options\" value=\"/fh\"/>\n";
            htmlResult = htmlResult + "</applet>\n";
            htmlResult = htmlResult + "</body></html>\n";
            break;
        case 2:
            htmlResult = "<html>\n";
            htmlResult = htmlResult + "<head><title>AisManager</title></head>\n";
            htmlResult = htmlResult + "<body>\n";
            int origwidth = picture.getWidth();
            int origheight = picture.getHeight();

            int reduce = (int) (((float) 300 / (float) origwidth) * 100);
            picture.scalePicture(reduce);
            int appletHeight = picture.getHeight() + 60;
            htmlResult = htmlResult + "<applet  ARCHIVE=\"zoomimage.jar\" codebase=\"" + contextPath + "/applets\" CODE=\"es.applet.zoomimage.ZoomImage.class\" WIDTH=\"" + picture.getWidth() + "\" HEIGHT=\"" + appletHeight + "\">\n";
            htmlResult = htmlResult + "<param name=\"borderColor\" value=\"" + szBorderColor + "\">\n";
            htmlResult = htmlResult + "<param name=\"scrollBoxColor\" value=\"" + szScrollBoxColor + "\">\n";
            htmlResult = htmlResult + "<param name=\"index_file_name\" value=\"" + contextPath + "/" + getAisUrl("",
                                                                                                                 reduce) + "\"/>\n";
            htmlResult = htmlResult + "<param name=\"ZoomLevel\" value=1>\n";
            htmlResult = htmlResult + "<param name=\"FileName\" value=3>\n";
            htmlResult = htmlResult + "<param name=\"target\" value=\"AisManagerCrop\"/>\n";
            htmlResult = htmlResult + "<param name=\"PictureWidth\" value=" + origwidth + ">\n";
            htmlResult = htmlResult + "<param name=\"PictureHeight\" value=" + origheight + ">\n";
            htmlResult = htmlResult + "<param name=\"SlideWidth\" value=" + picture.getWidth() + ">\n";
            htmlResult = htmlResult + "<param name=\"ZoomWidth\" value=" + szSizeFrame + ">\n";
            htmlResult = htmlResult + "<param name=\"Url\" value=\"" + contextPath + "/" + getAisUrl("",
                                                                                                     0) + "\">\n";
            htmlResult = htmlResult + "</applet>\n";
            htmlResult = htmlResult + "<iframe name=\"AisManagerCrop\" style=\"position: absolute; top: 0%; left: " + picture.getWidth() + "\" width=\"75%\" height=\"100%\" src=\"" + "\">\n";
            htmlResult = htmlResult + "</iframe>\n";
            htmlResult = htmlResult + "</body></html>\n";
            break;
        case 3:
            htmlResult = "<APPLET ARCHIVE=\"aisviewer.jar,jai_core.jar,jai_codec.jar,mlibwrapper_jai.jar,jai_imageio-1.1.jar,JTwain.jar\"\n";
            htmlResult = htmlResult + "codebase=\"" + contextPath + "/applets\" code=\"es.applet.aisviewer.ImageViewer.class\" WIDTH=\"100%\" HEIGHT=\"100%\">\n";
            htmlResult = htmlResult + "<param name=\"FileName\" value=\"" + contextPath + "/" + getAisUrl("image/" + picture.getFormat(),
                                                                                                          0) + "&" + AisParams.PARAM_VISUMODE_EXT + "=true&" + "\"/>\n";
            try {
                if (verifyRight(AisParams.INTERNAL_DEFINEMASK)) {

                    htmlResult = htmlResult + "<param name=\"EnableUpload\" value=\"1\">\n";

                }
                else {
                    htmlResult = htmlResult + "<param name=\"EnableUpload\" value=\"0\">\n";
                }
            }
            catch (Exception e) {
                aisParams.aisTraceInfo(e.getMessage());
                htmlResult = htmlResult + "<param name=\"EnableUpload\" value=\"0\">\n";
            }

            htmlResult = htmlResult + "<param name=\"DefaultZoom\" value=\"" + aisParams.getAisViewerAppletDefaultZoom() + "\">\n";
            htmlResult = htmlResult + "<param name=\"MaxPage\" value=\"" + picture.getMaxPage() + "\">\n";
            List<String> l = null;
            try {
                User user = new User(aisParams.getUserCode());
                l = user.getRoles();
            }
            catch (Exception e) {
                aisParams.aisTraceInfo(e.getMessage());
            }
            String strRoleLst = "";
            if (l != null) {
                for (int i = 0; i < l.size(); i++) {
                    strRoleLst = strRoleLst + l.get(i) + ",";
                }
            }
            htmlResult = htmlResult + "<param name=\"RoleList\" value=\"" + strRoleLst + "\">\n";
            htmlResult = htmlResult + "<param name=\"RealName\" value=\"" + getRealURI() + "\">\n";
            htmlResult = htmlResult + "</APPLET>\n";
            break;

        }

        return htmlResult;
    }

    private int verifyCopyright(AISInterface picture, int startWidth, int startHeight) {
        long start = System.currentTimeMillis();
        String copyRight = "";
        String copyrightString = "";
        String copyrightFont = "";
        int copyrightFontSize;
        String copyrightLimit = "";
        boolean bcopyrightLimit = false;
        copyRight = aisParams.getCopyrightStatus();
        copyrightString = aisParams.getCopyright();
        copyrightFont = aisParams.getCopyrightFont();
        copyrightFontSize = aisParams.getCopyrightFontSize();
        copyrightLimit = aisParams.getCopyrightLimit();

        int scale = aisParams.getScale();

        int maxsize = aisParams.getMaxSize();

        if (copyRight.compareTo("yes") == 0) {
            int fontSize = new Integer(copyrightFontSize).intValue();
            int limit = 0;
            if (copyrightLimit.endsWith("%")) {
                int pos = copyrightLimit.indexOf("%");
                if (pos != 0)
                    copyrightLimit = copyrightLimit.substring(0, pos);

                limit = new Integer(copyrightLimit).intValue();
                if ((scale != 0) && (limit > scale))
                    bcopyrightLimit = true;
                else {
                    if (scale == 0) {
                        int tmpsize = 0;
                        if (picture.getHeight() > startWidth)
                            tmpsize = startHeight;
                        else
                            tmpsize = startWidth;
                        int percent = (((maxsize / tmpsize)) * 100);
                        if (percent < limit)
                            bcopyrightLimit = true;
                    }
                }
            }
            else if (copyrightLimit.endsWith("px")) {
                int pos = copyrightLimit.indexOf("px");
                if (pos != 0)
                    copyrightLimit = copyrightLimit.substring(0, pos);

                limit = new Integer(copyrightLimit).intValue();
                if ((limit > maxsize) && (maxsize != 0))
                    bcopyrightLimit = true;
                else {
                    int tmpsize = 0;
                    if (picture.getHeight() > startWidth)
                        tmpsize = startHeight;
                    else
                        tmpsize = startWidth;
                    int percent = (((scale * tmpsize)) / 100);
                    if (percent < limit)
                        bcopyrightLimit = true;
                }
            }

            String copyrightURI = aisParams.getCopyrightURI();
            if ((copyrightURI.compareTo("") != 0) && (copyrightURI.startsWith("esdb://"))) {
                DbUri db = new DbUri();
                String strFieldToFind = aisParams.getCopyrightField();
                try {
                    String xmlUri = db.getContent(copyrightURI);
                    org.jdom.input.SAXBuilder builder;
                    org.jdom.Document doc;

                    builder = new org.jdom.input.SAXBuilder();
                    StringReader reader = new StringReader(xmlUri);
                    doc = builder.build(reader);
                    try {
                        List<?> list = doc.getRootElement().getChildren("record");
                        for (int i = 0; i < list.size(); i++) {
                            Element elt = (Element) list.get(i);

                            Element e = elt.getChild(strFieldToFind);
                            if (e != null) {
                                String tmpCopyright = e.getText();
                                if (tmpCopyright.compareTo("") != 0) {
                                    copyrightString = tmpCopyright;
                                    break;
                                }
                            }

                        }

                    }
                    catch (Exception e) {
                        es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
                    }

                    if (bcopyrightLimit == false)
                        picture.writeCopyright(copyrightString, copyrightFont, fontSize);
                }
                catch (Exception e) {
                    if (bcopyrightLimit == false)
                        picture.writeCopyright(copyrightString, copyrightFont, fontSize);
                }

            }
            else if (bcopyrightLimit == false)
                picture.writeCopyright(copyrightString, copyrightFont, fontSize);
        }
        long end = System.currentTimeMillis();
        aisParams.aisTraceDebug("Execute time : [VerifyCopyRight]" + (end - start));
        return 0;

    }

    private EsAisDocument errorESAis() {
        infoMessage = "Can't load file" + aisParams.getLocation();
        EsAisDocument document = new EsAisDocument(EsAis.SEND_ERROR, "", null);
        return document;

    }

    private String getExtensionFromURI() {
        String tmpLocation;

        if (extension.length() == 0) {
            if (location != null) {
                tmpLocation = location.toLowerCase();
            }
            else {
                try {
                    tmpLocation = URISolver.resolve(aisParams.getLocation()).obtainFile().toLowerCase();
                }
                catch (ESURIException e) {
                    es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
                    tmpLocation = "";
                }
            }

            int i;
            i = tmpLocation.lastIndexOf('.');
            if (i != -1) {
                extension = tmpLocation.substring(i);
            }
        }
        return extension;
    }

    private boolean isRaster() {
        boolean raster = false;

        String ext = getExtensionFromURI();
        raster = isRasterManage(ext, aisParams);

        aisParams.aisTraceDebug(new Boolean(raster).toString());
        return raster;
    }

    /**
     * @return true if raster manage
     */
    public static boolean isRasterManage(String ext, AisParams aisParams) {
        boolean raster;

        if (ext.equalsIgnoreCase(".pdf") && (aisParams.getScale() == 100) && (aisParams.getMaxSize() != 0)) {
            raster = true;
        }
        else if (ext.equalsIgnoreCase(".ai") && (aisParams.getScale() == 100) && (aisParams.getMaxSize() != 0)) {
            raster = true;
        }
        else {
            raster = isRaster(ext);
        }
        return raster;
    }

    public static boolean isRaster(String ext) {
        boolean raster = false;
        ext = ext.toLowerCase();
        if (ext.endsWith("tif") || ext.endsWith("tiff")) {
            raster = true;
        }
        else if (ext.endsWith("jb2") || ext.endsWith("jbg") || ext.endsWith("jp2") || ext.endsWith("jpg") || ext.endsWith("jpeg")) {
            raster = true;
        }
        else if (ext.endsWith("png")) {
            raster = true;
        }
        else if (ext.endsWith("gif")) {
            raster = true;
        }
        else if (ext.endsWith("svg")) {
            raster = true;
        }
        else if (ext.endsWith("bmp")) {
            raster = true;
        }
        return raster;
    }

    public EsAisDocument viewAisDocument() {

        long start = System.currentTimeMillis();

        String tmpLocation = aisParams.getLocation();
        int tmpPage = aisParams.getPage();
        String modevisu = aisParams.getVisuMode();
        try {
            if (!verifyRight(AisParams.INTERNAL_URI)) {
                infoMessage = "Acces denied for URI" + aisParams.getLocation();
                EsAisDocument document = new EsAisDocument(EsAis.FATAL_ERROR, "", null);
                return document;
            }
        }
        catch (Exception e) {
            aisParams.aisTraceInfo(e.getMessage());

        }
        String key = tmpLocation + "-" + tmpPage + "-" + aisParams.getFusion();

        AISInterface picture = null;
        AISInterface pictureFromCache;
        AISInterface processor;
        if (haveCache())
            cachePicture.purgeMemorycache(key);

        setRealURI(aisParams.getLocation() + "-" + aisParams.getPage());

        // /
        // / Récupération des paramètres de compression et de résolution
        // /
        int density = aisParams.getDensity();
        double jpegQuality = aisParams.getJPEGQuality();

        if (haveCache())
            pictureFromCache = cachePicture.getPictureFromCache(key);
        else
            pictureFromCache = null;

        processor = getAisInstance();
        processor.setAisICCProfilePath(esPath + aisParams.getDefaultICCProfilePath());
        processor.setAisICCProfile(aisParams.getDefaultICCProfileRGB(), AisParams.TYPE_ICC_RGB);
        processor.setAisICCProfile(aisParams.getDefaultICCProfileCMYK(), AisParams.TYPE_ICC_CMYK);
        processor.setXDensity(density);
        processor.setYDensity(density);
        processor.setJPEGQuality((float) jpegQuality);
        processor.setPDFthumbnailParam(aisParams.getPDFthumbnailParam());

        int ipage = aisParams.getPage();

        initConfigSVG(processor);
        if (pictureFromCache == null) {
            // Image à charger

            try {
                isUrl(aisParams.getLocation());
                if (!isRaster()) {
                    // le document ne peux pas etre transfrmé en Raster
                    return errorESAis();
                }
                if (processor.loadPicture(location, ipage) == -1) {
                    return errorESAis();

                }

                // Placer l'image avant transformation ds le cache sauf ds le
                // cas du pdf et du svg
                if (haveCache() && (location.indexOf(".pdf") == -1) && (location.indexOf(".ai") == -1)) {
                    cachePicture.storePictureInMemory(key, processor);
                    clsStaticData.tra.debug(cachePicture.toString());
                }
                else {

                }

                picture = processor;
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
                // from loading multitif file
                if (e instanceof EOFException){
                    this.setInfoMessage("Can't to load picture : the file must be corrupt or its compression format is not supported");
                }
                EsAisDocument document = new EsAisDocument(EsAis.FATAL_ERROR, "", null);
                long end = System.currentTimeMillis();
                aisParams.aisTraceDebug(TAG_VIEWDOC + (end - start));
                return document;
            }
        }
        else {
            picture = pictureFromCache;
            picture.setSvgConfig(processor.getSvgConfig());
            // vérifier si c'est une image SVG
            // rejouer la transformation
            picture.setMimeTypeSVGConversion(aisParams.getFormat());
            picture.initFromSVG();
        }
        if (picture.getMimeTypeSVGConversion().equalsIgnoreCase(MimeUtil.APPLICATION_PDF)) {
            EsAisDocument document = new EsAisDocument(EsAis.BUFFER_PDF, "", picture);
            long end = System.currentTimeMillis();
            aisParams.aisTraceDebug("Get SVG/PDF  :" + (end - start));
            return document;
        }
        int startWidth = 0;
        int startHeight = 0;
        startWidth = picture.getWidth();
        startHeight = picture.getHeight();

        String transforType = aisParams.getTransform();

        if (transforType.compareToIgnoreCase("Gray") == 0) {
            picture.transform(es.cls.ais.AISInterface.GRAY_LEVEL);
        }
        else if (transforType.compareToIgnoreCase("CMYK") == 0) {
            picture.transform(es.cls.ais.AISInterface.CMYK);
        }
        else if (transforType.compareToIgnoreCase("RGB") == 0) {
            picture.transform(es.cls.ais.AISInterface.RGB);
        }

        int maxsize = aisParams.getMaxSize();
        int maxsizeX = aisParams.getMaxSizeX();
        int maxsizeY = aisParams.getMaxSizeY();
        int scale = aisParams.getScale();

        if (scale != 100) {

            if (picture.getPixelSize() == 1) {
                //
                // Appliquer algo de lissage suivant valeur du paramètre
                // CSPARAM_AIS_LISSAGE
                //
                int lissage = (int) aisParams.getMaxAutoGray();

                if (scale <= lissage) {
                    picture.setMaxAutoGray(lissage);
                }
            }
            picture.scalePicture(scale);
        }

        float seuil = 0;
        if ((maxsize != 0) && (scale == 100)) {
            if (picture.getPixelSize() == 1) {
                int lissage = (int) aisParams.getMaxAutoGray();

                if (picture.getHeight() > picture.getWidth()) {
                    seuil = (float) (((float) maxsize / (float) picture.getHeight()) * 100.0);
                }
                else {
                    seuil = (float) (((float) maxsize / (float) picture.getWidth()) * 100.0);

                }
                if ((int) seuil <= lissage) {
                    picture.setMaxAutoGray(lissage);

                }
            }
            picture.resizePicture(maxsize);
        }

        if ((maxsizeX != 0) || (maxsizeY != 0)) {
            picture.scaleXY(maxsizeX, maxsizeY);
        }

        if (maskRegion(aisParams.getUserCode(),
                       aisParams.getLocation(),
                       aisParams.getPage(),
                       aisParams.getVisuModeExt(),
                       scale,
                       seuil,
                       picture) == -1) {
            EsAisDocument document = new EsAisDocument(EsAis.FATAL_ERROR, "", null);
            long end = System.currentTimeMillis();
            aisParams.aisTraceDebug(TAG_VIEWDOC + (end - start));
            return document;
        }

        int angle;
        angle = aisParams.getRotate();

        if (angle != 0) {
            switch (angle) {
            case 90:
                picture.transform(es.cls.ais.AISInterface.ROTATE_90);
                break;
            case 180:
                picture.transform(es.cls.ais.AISInterface.ROTATE_180);
                break;
            case 270:
                picture.transform(es.cls.ais.AISInterface.ROTATE_270);
                break;
            default:
                if (modevisu.compareTo("AppletZoom") != 0)
                    picture.freeRotate(angle);
                break;
            }
        }

        String strCropRgn = aisParams.getCropRgn();
        if ((strCropRgn.compareToIgnoreCase("0,0,0,0") != 0) && (strCropRgn.compareToIgnoreCase("") != 0)) {
            // Exploitation de la zone de crop
            int left = -1;
            int top = -1;
            int width = -1;
            int height = -1;

            int index = strCropRgn.indexOf(',');
            if (index > 0) {
                String tmpStr = strCropRgn.substring(0, index);
                top = parseParamToInt(tmpStr);
                strCropRgn = strCropRgn.substring(index + 1, strCropRgn.length());

                if (index > 0) {
                    index = strCropRgn.indexOf(',');
                    tmpStr = strCropRgn.substring(0, index);
                    left = parseParamToInt(tmpStr);
                    strCropRgn = strCropRgn.substring(index + 1, strCropRgn.length());
                }

                index = strCropRgn.indexOf(',');
                if (index >= 0) {
                    tmpStr = strCropRgn.substring(0, index);
                    strCropRgn = strCropRgn.substring(index + 1, strCropRgn.length());
                    width = parseParamToInt(tmpStr);
                    height = parseParamToInt(strCropRgn);
                }

            }

            // / Si un facteur de réduction a été appliqué
            // / appliquer ce facteur au coordonnées remontées au Crop

            if (scale != 0) {
                top = (top * scale) / 100;
                left = (left * scale / 100);
                width = (width * scale) / 100;
                height = (height * scale) / 100;
            }
            else if (maxsize != 0) {
                int reduce;
                if (picture.getHeight() > picture.getWidth())
                    reduce = (int) ((maxsize / picture.getHeight()) * (float) 100);
                else
                    reduce = (int) ((maxsize / picture.getWidth()) * (float) 100);
                top = (top * reduce) / 100;
                left = (left * reduce) / 100;
                width = (width * reduce) / 100;
                height = (height * reduce) / 100;
            }

            if (picture.cropPicture(top, left, width, height) == -1) {
                infoMessage = "Can't crop picture : " + aisParams.getLocation();
                EsAisDocument document = new EsAisDocument(EsAis.FATAL_ERROR, "", null);
                long end = System.currentTimeMillis();
                aisParams.aisTraceDebug(TAG_VIEWDOC + (end - start));
                return document;
            }
            // }

        }

        if (transforType.compareToIgnoreCase("FlipVertical") == 0) {
            picture.transform(es.cls.ais.AISInterface.FLIP_VERTICAL);
        }
        else if (transforType.compareToIgnoreCase("FlipHorizontal") == 0) {
            picture.transform(es.cls.ais.AISInterface.FLIP_HORIZONTAL);
        }
        else if (transforType.compareToIgnoreCase("Invert") == 0) {
            picture.transform(es.cls.ais.AISInterface.INVERT);
        }

        int brightNess = aisParams.getBrightness();
        if (brightNess != 0)
            picture.brightness(brightNess);

        if (verifyCopyright(picture, startWidth, startHeight) != 0) {
            aisParams.aisTraceInfo("Can't apply copyright method - please check AisCopyright parameter in CSPARAMS table");

        }

        String mode = aisParams.getVisuMode();
        if (mode == null || mode.length() == 0) {

            infoMessage = "No view mode allowed for user" + aisParams.getUserCode() + " (document: " + aisParams.getLocation() + ")";
        }
        else {
            String format = aisParams.getFormat();
            String returnName = picture.getURILocation();
            returnName = returnName.substring(returnName.lastIndexOf('/') + 1);
            returnName = returnName.substring(0,
                                              returnName.indexOf('.') + 1) + format.substring(format.lastIndexOf('/') + 1);

            if (mode.compareTo(AisParams.SAVE_MODE) == 0) {
                EsAisDocument document = new EsAisDocument(EsAis.SEND_TO_SAVE, "", picture);
                long end = System.currentTimeMillis();
                aisParams.aisTraceDebug(TAG_VIEWDOC + (end - start));
                return document;
            }
            else if (mode.compareTo(AisParams.SAVEAS_MODE) == 0) {
                EsAisDocument document = new EsAisDocument(EsAis.SEND_PICTURE_TO_FILE, "", picture);
                long end = System.currentTimeMillis();
                aisParams.aisTraceDebug(TAG_VIEWDOC + (end - start));
                return document;
            }
            else if (mode.compareTo(AisParams.DIRECT_MODE) == 0) {
                EsAisDocument document = new EsAisDocument(
                        EsAis.SEND_PICTURE_TO_STREAM,
                        "",
                        picture);
                long end = System.currentTimeMillis();
                aisParams.aisTraceDebug(TAG_VIEWDOC + (end - start));
                return document;
            }
            else if (mode.compareTo(AisParams.SPAN_MODE) == 0) {
                String returnBuf = sendPictureWithApplet(0, picture);
                EsAisDocument document = new EsAisDocument(
                        EsAis.SEND_PICTURE_WITH_APPLET,
                        returnBuf,
                        null);
                long end = System.currentTimeMillis();
                aisParams.aisTraceDebug(TAG_VIEWDOC + (end - start));
                return document;
            }
            else if (mode.compareTo(AisParams.TIFFY_MODE) == 0) {
                String returnBuf = sendPictureWithApplet(1, picture);
                EsAisDocument document = new EsAisDocument(
                        EsAis.SEND_PICTURE_WITH_APPLET,
                        returnBuf,
                        null);
                long end = System.currentTimeMillis();
                aisParams.aisTraceDebug(TAG_VIEWDOC + (end - start));
                return document;
            }
            else if (mode.compareTo(AisParams.ZOOM_MODE) == 0) {
                String returnBuf = sendPictureWithApplet(2, picture);
                EsAisDocument document = new EsAisDocument(
                        EsAis.SEND_PICTURE_WITH_APPLET,
                        returnBuf,
                        null);
                long end = System.currentTimeMillis();
                aisParams.aisTraceDebug(TAG_VIEWDOC + (end - start));
                return document;
            }
            else if (mode.compareTo(AisParams.MAXIM_MODE) == 0) {
                String mfle = ((ServiceImpl) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS))).getParamValue(AisParams.CSPARAM_MAXIMG_MULTIPAGE,
                                                                                                                                           "false");
                boolean allowMultiPage = false;
                if ((mfle != null) && (mfle.equalsIgnoreCase("yes"))) {
                    allowMultiPage = true;
                }
                String returnBuf = sendPictureWithMaxim(aisParams.getMaximParam(), allowMultiPage);
                EsAisDocument document = new EsAisDocument(
                        EsAis.SEND_PICTURE_WITH_APPLET,
                        returnBuf,
                        null);
                long end = System.currentTimeMillis();
                aisParams.aisTraceDebug(TAG_VIEWDOC + (end - start));
                return document;
            }
            else if (mode.compareTo(AisParams.MASK_MODE) == 0) {
                String returnBuf = sendPictureWithApplet(3, picture);
                EsAisDocument document = new EsAisDocument(
                        EsAis.SEND_PICTURE_WITH_APPLET,
                        returnBuf,
                        null);
                long end = System.currentTimeMillis();
                aisParams.aisTraceDebug(TAG_VIEWDOC + (end - start));
                return document;
            }

            infoMessage = "Can't send picture : " + aisParams.getLocation();
            infoMessage = infoMessage + " with mode : " + mode;
        }

        EsAisDocument document = new EsAisDocument(EsAis.FATAL_ERROR, "", null);
        long end = System.currentTimeMillis();
        aisParams.aisTraceDebug(TAG_VIEWDOC + (end - start));
        return document;
    }

    public int changeRight(int typeRight) {
        int retour = -1;
        boolean modifyRight = false;

        if (service == null) {
            if (aisParams.getSecurity()) {
                service = (AisService) clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS);
            }
            else {
                retour = -1;
            }
        }
        if (service != null) {
            String rightName = null;
            boolean rightValue = false;
            String rightRole = null;
            String supInfo = null;

            rightName = aisParams.getRightName();
            rightValue = aisParams.getRightValue();
            rightRole = aisParams.getRightRole();
            supInfo = aisParams.getDocURI();
            if (service.isRightDefined(rightName)) {
                if (clsStaticData.isAdmin(aisParams.getUserCode())) {
                    modifyRight = true;
                }
                else {

                    try {
                        User user = new User(aisParams.getUserCode());
                        List<String> l = user.getRoles(false);
                        RightItem r = new RightItem(
                                service.getServiceName(),
                                TAG_NOP,
                                TAG_NOP,
                                new Long(-1),
                                "",
                                new Boolean(true),
                                AisParams.GLOBALRIGHT_RIGHT);
                        for (int i = 0; i < l.size(); i++) {
                            Actor a = new Actor(Actor.ActorType.STR_ROLE, l.get(i));
                            if ((modifyRight = right.isActorRightTrue(a, r)) == true)
                                break;
                        }
                    }
                    catch (Exception e) {
                        aisParams.aisTraceInfo(e.getMessage());
                        infoMessage = "You don't have the right  to execute this command";
                    }
                }
                if (modifyRight) {
                    Actor actor = new Actor(Actor.ActorType.STR_ROLE, rightRole);
                    RightItem rightItem = new RightItem(
                            service.getServiceName(),
                            TAG_NOP,
                            TAG_NOP,
                            new Long(-1),
                            supInfo + "-1",
                            new Boolean(true),
                            rightName);
                    try {
                        switch (typeRight) {
                        case AisParams.UPDATE_RIGHT:
                            if (right.updateActorRight(actor, rightItem, rightValue)) {
                                retour = 0;
                                infoMessage = "Update Right [" + rightName + "] for role [" + rightRole + "] to [" + rightValue + "] OK...";
                            }
                            else {
                                infoMessage = "Can't update Right [" + rightName + "] for role [" + rightRole + "] to [" + rightValue + "]";
                            }
                            break;
                        case AisParams.DELETE_RIGHT:
                            if (right.deleteActorRight(actor, rightItem)) {
                                retour = 0;
                                infoMessage = "Delete Right [" + rightName + "] for role [" + rightRole + "] to [" + rightValue + "] OK...";
                            }
                            else {
                                infoMessage = "Can't delete Right [" + rightName + "] for role [" + rightRole + "] to [" + rightValue + "]";
                            }
                            break;
                        }
                    }
                    catch (Exception e) {
                        aisParams.aisTraceInfo(e.getMessage());
                        infoMessage = "Can't update Right [" + rightName + "] for role [" + rightRole + "] to " + rightValue;
                    }

                }
                else {
                    infoMessage = "You don't have the right to execute this command";

                }
            }
            else {
                infoMessage = "Can't Modify Right [" + rightName + "] for role [" + rightRole + "] to " + rightValue;

            }

        }

        return retour;
    }

    public Element addMaskFromRef() {
        Element elt = null;
        Element root = null;
        root = new Element(ROOT_XML_ADD_MASK_FROM_REF);
        String uri = aisParams.getLocation();
        String refURI = aisParams.getRefURI();
        if (right.setMaskFromReference(uri, refURI, true) == true) {
            infoMessage = "Adding mask Region from [" + refURI + "] to [" + uri + "] OK ....";
        }
        else {
            infoMessage = "Couldn't add mask Region from [" + refURI + "] to [" + uri + "] ";
        }
        elt = new Element("InfoMessage");
        elt.addContent(infoMessage);
        root.addContent(elt);
        return (root);
    }

    public Element setListRightForURI(String strXml) {
        Element root = null;
        org.jdom.input.SAXBuilder builder;
        org.jdom.Document doc;

        String uri;
        String strRight;
        String strRole;
        String rightValue;
        aisRightItem aisItem;
        Vector<aisRightItem> vList;

        try {
            builder = new org.jdom.input.SAXBuilder();
            StringReader reader = new StringReader(strXml);
            doc = builder.build(reader);
            Element eltRoot = doc.getRootElement();
            Element elt = eltRoot.getChild("AisRightElement");
            elt = eltRoot.getChild("URI");
            Attribute value = (Attribute) elt.getAttributes().get(0);
            uri = value.getValue();

            // Existing role, after the next treatment, the role to delete (no
            // more existing)
            Vector<String> vExistingRoleName;

            try {
                RightItem rightItem;
                rightItem = new RightItem(
                        service.getServiceName(),
                        RightItem.STR_DEFAULT_VALUE,
                        RightItem.STR_DEFAULT_VALUE,
                        RightItem.L_DEFAULT_VALUE,
                        uri,
                        null,
                        RightItem.STR_DEFAULT_VALUE);
                vExistingRoleName = right.getRoleList(rightItem);
            }
            catch (Exception e) {
                vExistingRoleName = new Vector<String>();
                es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
            }

            List<?> listElt = elt.getChildren();
            vList = new Vector<aisRightItem>();
            for (int i = 0; i < listElt.size(); i++) {
                elt = (Element) listElt.get(i);
                if (elt.getName().compareTo(aisRight.READRIGHT) == 0) {
                    strRight = elt.getName();
                    List<?> listEltRead = elt.getChildren();
                    for (int j = 0; j < listEltRead.size(); j++) {
                        elt = (Element) listEltRead.get(j);
                        if (elt.getName().compareTo(TAG_ROLENAME) == 0) {
                            strRole = elt.getTextTrim();
                            if (vExistingRoleName.contains(strRole)) {
                                vExistingRoleName.remove(strRole);
                            }

                            value = (Attribute) elt.getAttributes().get(0);
                            rightValue = value.getValue();
                            aisItem = new aisRightItem(
                                    null,
                                    strRole,
                                    strRight,
                                    new Boolean(rightValue).booleanValue());
                            vList.add(aisItem);
                        }
                    }
                }
                else if (elt.getName().compareTo(aisRight.WRITERIGHT) == 0) {
                    strRight = elt.getName();
                    List<?> listEltRead = elt.getChildren();
                    for (int j = 0; j < listEltRead.size(); j++) {
                        elt = (Element) listEltRead.get(j);
                        if (elt.getName().compareTo(TAG_ROLENAME) == 0) {
                            strRole = elt.getTextTrim();
                            if (vExistingRoleName.contains(strRole)) {
                                vExistingRoleName.remove(strRole);
                            }
                            value = (Attribute) elt.getAttributes().get(0);
                            rightValue = value.getValue();
                            aisItem = new aisRightItem(
                                    null,
                                    strRole,
                                    strRight,
                                    new Boolean(rightValue).booleanValue());
                            vList.add(aisItem);
                        }
                    }
                }
                else if (elt.getName().compareTo(aisRight._DELETERIGHT) == 0) {
                    strRight = elt.getName();
                    List<?> listEltRead = elt.getChildren();
                    for (int j = 0; j < listEltRead.size(); j++) {
                        elt = (Element) listEltRead.get(j);
                        if (elt.getName().compareTo(TAG_ROLENAME) == 0) {
                            strRole = elt.getTextTrim();
                            if (vExistingRoleName.contains(strRole)) {
                                vExistingRoleName.remove(strRole);
                            }
                            value = (Attribute) elt.getAttributes().get(0);
                            rightValue = value.getValue();
                            aisItem = new aisRightItem(
                                    null,
                                    strRole,
                                    strRight,
                                    new Boolean(rightValue).booleanValue());
                            vList.add(aisItem);
                        }
                    }
                }
                else {
                    continue;
                }

            }

            aisParams.aisTraceDebug("Role to delete : " + vExistingRoleName);
            Iterator<String> itRoleToDelete;

            itRoleToDelete = vExistingRoleName.iterator();
            while (itRoleToDelete.hasNext()) {
                String strRoleToDelete;
                Actor actorRoleToDelete;
                RightItem rightItem;

                strRoleToDelete = itRoleToDelete.next();
                actorRoleToDelete = new Actor(Actor.ActorType.STR_ROLE, strRoleToDelete);
                rightItem = new RightItem(
                        service.getServiceName(),
                        RightItem.STR_DEFAULT_VALUE,
                        RightItem.STR_DEFAULT_VALUE,
                        RightItem.L_DEFAULT_VALUE,
                        uri,
                        null,
                        RightItem.STR_DEFAULT_VALUE);

                try {
                    right.deleteActorRight(actorRoleToDelete, rightItem);
                }
                catch (Exception e) {
                    es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
                }
            }

            if (right.setAllRightFromList(uri, vList) == 0) {
                aisParams.setLocation(uri.substring(0, uri.lastIndexOf("-")));
                root = getListRightFromURI();

            }
        }
        catch (JDOMException e) {
            aisParams.aisTraceInfo(e.getMessage());
        }
        catch (IOException e) {
            aisParams.aisTraceInfo(e.getMessage());
        }
        return (root);
    }

    public Element getListRightFromURI() {
        Element elt = null;
        Element read = null;
        Element write = null;
        Element delete = null;
        Element eltitem = null;
        Element root = null;
        Vector<aisRightItem> list = null;
        root = new Element(ROOT_XML_GET_RIGHT_LIST);
        String uri = aisParams.getLocation();
        int page = aisParams.getPage();
        try {
            list = right.getAllRightForURI(uri + "-" + page, false);
            elt = new org.jdom.Element("URI");
            elt.setAttribute(TAG_VALUE, uri + "-" + page);
            //root.addContent(elt);
            read = new org.jdom.Element(aisRight.READRIGHT);
            write = new org.jdom.Element(aisRight.WRITERIGHT);
            delete = new org.jdom.Element(aisRight._DELETERIGHT);

            for (int i = 0; i < list.size(); i++) {
                aisRightItem aisItem = list.get(i);
                if (aisItem.getRightName().compareToIgnoreCase(aisRight.READRIGHT) == 0) {
                    eltitem = new org.jdom.Element(TAG_ROLENAME);
                    eltitem.addContent(aisItem.getRole());
                    eltitem.setAttribute(TAG_VALUE, aisItem.getValue());
                    read.addContent(eltitem);
                }
                else if (aisItem.getRightName().compareToIgnoreCase(aisRight.WRITERIGHT) == 0) {
                    eltitem = new org.jdom.Element(TAG_ROLENAME);
                    eltitem.addContent(aisItem.getRole());
                    eltitem.setAttribute(TAG_VALUE, aisItem.getValue());
                    write.addContent(eltitem);
                }
                if (aisItem.getRightName().compareToIgnoreCase(aisRight._DELETERIGHT) == 0) {
                    eltitem = new org.jdom.Element(TAG_ROLENAME);
                    eltitem.addContent(aisItem.getRole());
                    eltitem.setAttribute(TAG_VALUE, aisItem.getValue());
                    delete.addContent(eltitem);
                }
            }
            elt.addContent(read);
            elt.addContent(write);
            elt.addContent(delete);
            root.addContent(elt);
        }
        catch (Exception e) {
            aisParams.aisTraceInfo(e.getMessage());
        }
        return (root);
    }

    private void initConfigSVG(AISInterface processor) {
        aisSvgConfig conf = new aisSvgConfig();
        conf.setCFGFontFilePath(aisParams.getFOPCFGFontPath());
        conf.setDPI(72);
        conf.setFormat(aisParams.getFormat());
        conf.setURI(aisParams.getLocation());

        if ((aisParams.getFormat().equalsIgnoreCase(MimeUtil.APPLICATION_PDF) == false) && (aisParams.getMaxSize() <= 200) && (aisParams.getMaxSize() > 0)) {
            conf.setRatioForRaster(5);
        }
        else
            conf.setRatioForRaster(1);
        processor.setSvgConfig(conf);
        processor.setMimeTypeSVGConversion(aisParams.getFormat());
    }

    private boolean isSVGURI(String url) {
        boolean retour = false;
        try {
            // ESURI uri = URISolver.resolve( url, null );
            // String filename = uri.obtainHttpFile();
            // if ( filename.indexOf(".svg")!=-1){
            if (url.indexOf(splDocMap._sCSTDocMapName) != -1 && splTable.isSVGMode()) {
                retour = true;
            }
        }
        catch (Exception e) {
            aisParams.aisTraceInfo(e.getMessage());
        }
        return retour;
    }

    public Element documentInfoXML() throws Exception {
        return documentInfoXML(false, null);
    }

    public Element documentInfoXML(boolean fullInfo, ESDocAPI docAPI) throws Exception {
        org.jdom.Element elt = new org.jdom.Element("AisPictureInfo");
        boolean bOssDirectUrl = false;

        if (docAPI != null && !Template.isCSRFVerify() && !Template.isRefererVerify() && this.service.getParamValue("AisOSSDirect",
                                                                                                                    String.valueOf(false)).equals(String.valueOf(true))) {
            es.cls.uri.ESURI pathURI = URISolver.resolve(docAPI.getLatestRevision().getDocPath());
            if (pathURI instanceof OSS) {
                String sCacheToUse = OSSAPI.getMainParam("CacheToUse");
                if (sCacheToUse != null && sCacheToUse.equals("Local")) {
                    bOssDirectUrl = true;
                    String sUrl = pathURI.obtainHttpFile();
                    org.jdom.Element eltdirecturl = new org.jdom.Element("directurl");
                    eltdirecturl.addContent(sUrl);
                    elt.addContent(eltdirecturl);

                    org.jdom.Element width = new org.jdom.Element("width");
                    width.addContent((new Integer(0)).toString());
                    elt.addContent(width);

                    org.jdom.Element raster = new org.jdom.Element("raster");
                    raster.addContent((new Boolean(false)).toString());
                    elt.addContent(raster);

                    org.jdom.Element height = new org.jdom.Element("height");
                    height.addContent((new Integer(0)).toString());
                    elt.addContent(height);
                    org.jdom.Element maxpage = new org.jdom.Element("maxPage");
                    maxpage.addContent((new Integer(0)).toString());
                    elt.addContent(maxpage);
                    org.jdom.Element xmllocation = new org.jdom.Element("location");
                    xmllocation.addContent((new String(aisParams.getLocation())));
                    elt.addContent(xmllocation);
                    org.jdom.Element colormodel = new org.jdom.Element("colormodel");
                    elt.addContent(colormodel);
                    org.jdom.Element originalformat = new org.jdom.Element("originalformat");
                    elt.addContent(originalformat);
                    org.jdom.Element extension = new org.jdom.Element("extension");
                    elt.addContent(extension);

                    org.jdom.Element ampimi = new org.jdom.Element("AllowMultiPageInMaxImg");
                    ampimi.addContent(((ServiceImpl) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS))).getParamValue(AisParams.CSPARAM_MAXIMG_MULTIPAGE));
                    elt.addContent(ampimi);
                }
            }
        }
        if (!bOssDirectUrl) {
            String tmplocation = aisParams.getLocation();
            int tmpPage = aisParams.getPage();
            String key = tmplocation + "-" + tmpPage + "-" + aisParams.getMergeType();
            AISInterface pictureFromCache;
            AISInterface picture;
            AISInterface processor;

            int width = 0;
            int height = 0;
            int maxPage = 0;

            String colorModel = "";
            String originalFormat = "";

            if (haveCache()) {
                cachePicture.purgeMemorycache(key);
                pictureFromCache = cachePicture.getPictureFromCache(key);
            }
            else {
                pictureFromCache = null;
            }
            if (pictureFromCache == null) {
                // Image à charger

                processor = getAisInstance();

                Integer ipage = new Integer(aisParams.getPage());
                initConfigSVG(processor);
                try {
                    if (isSVGURI(aisParams.getLocation()) == false) {
                        if (processor.loadPicture(aisParams.getLocation(),
                                                  ipage.intValue()) == -1) {
                            aisParams.aisTraceError("Can't load picture " + aisParams.getLocation());
                        }
                        else {
                            if (haveCache() && (isRaster()))
                                cachePicture.storePictureInMemory(key, processor);

                            // Placer l'image avant transformation ds le cache
                            picture = processor;
                            // / construire le resultat en XML

                            width = picture.getWidth();
                            height = picture.getHeight();
                            maxPage = picture.getMaxPage();

                            colorModel = picture.getColorSpace();
                            originalFormat = picture.getFormat();

                        }
                    }
                    else {
                        ESURI uri = URISolver.resolve(aisParams.getLocation(), null);
                        InputStream insvg = uri.getStream();
                        aisSvg docSVG = new aisSvg(processor.getSvgConfig());
                        Point pt = docSVG.getSize(insvg);
                        width = pt.x;
                        height = pt.y;
                        insvg.close();
                    }
                }
                catch (Exception e) {
                    aisParams.aisTraceInfo(e.getMessage());
                    es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
                    throw e;
                }
            }
            else {
                aisParams.aisTraceInfo("Get Picture from cache" + key);
                pictureFromCache.setMimeTypeSVGConversion(aisParams.getFormat());
                picture = (AISInterface) pictureFromCache.clone();

                // / construire le resultat en XML
                width = picture.getWidth();
                height = picture.getHeight();
                maxPage = picture.getMaxPage();

                colorModel = picture.getColorSpace();
                originalFormat = picture.getFormat();

            }

            org.jdom.Element wdth = new org.jdom.Element("width");
            wdth.addContent((new Integer(width)).toString());
            elt.addContent(wdth);

            org.jdom.Element raster = new org.jdom.Element("raster");
            raster.addContent((new Boolean(isRaster())).toString());
            elt.addContent(raster);

            org.jdom.Element heiight = new org.jdom.Element("height");
            heiight.addContent((new Integer(height)).toString());
            elt.addContent(heiight);
            org.jdom.Element maxpage = new org.jdom.Element("maxPage");
            maxpage.addContent((new Integer(maxPage)).toString());
            elt.addContent(maxpage);
            org.jdom.Element xmllocation = new org.jdom.Element("location");
            xmllocation.addContent((new String(aisParams.getLocation())));
            elt.addContent(xmllocation);
            org.jdom.Element colormodel = new org.jdom.Element("colormodel");
            colormodel.addContent(colorModel);
            elt.addContent(colormodel);
            org.jdom.Element originalformat = new org.jdom.Element("originalformat");
            originalformat.addContent(originalFormat);
            elt.addContent(originalformat);
            org.jdom.Element extension = new org.jdom.Element("extension");
            String ext = getExtensionFromURI();
            String ext2 = ext;
            if (ext2.indexOf('.') >= 0) {
                ext2 = ext2.substring(ext2.indexOf('.') + 1);
            }
            extension.setAttribute("authorized",
                                   Boolean.toString(ESDocRevision.AuthorizedExtensions.isAuthorized(ext2,
                                                                                                    true)));
            extension.addContent(ext);
            elt.addContent(extension);

            org.jdom.Element ampimi = new org.jdom.Element("AllowMultiPageInMaxImg");
            ampimi.addContent(((ServiceImpl) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS))).getParamValue(AisParams.CSPARAM_MAXIMG_MULTIPAGE));
            elt.addContent(ampimi);

            if (fullInfo) {
                if (ext.toUpperCase().endsWith("PDF")) {
                    try {
                        ESURI uri = URISolver.resolve(aisParams.getLocation());
                        String tmpLocation = uri.obtainFile();

                        org.jdom.Element pinf = new org.jdom.Element("PDFInfos");

                        aisPDFAValidator val = new aisPDFAValidator();
                        boolean pdfa1b = val.checkPDFA1b(tmpLocation);
                        org.jdom.Element ipdfa = new org.jdom.Element("PDFA1b");
                        ipdfa.setText(pdfa1b ? "yes" : "no");
                        pinf.addContent(ipdfa);
                        if (!pdfa1b) {
                            List<String> mess = val.getMessages();
                            if (mess != null) {
                                org.jdom.Element msgs = new org.jdom.Element("messages");
                                for (String me : mess) {
                                    org.jdom.Element msg = new org.jdom.Element("message");
                                    msg.setText(me);
                                    msgs.addContent(msg);
                                }
                                pinf.addContent(msgs);
                            }
                        }

                        aisPdfReader read = new aisPdfReader(tmpLocation);
                        org.jdom.Element npa = new org.jdom.Element("nbpages");
                        String npag = Integer.toString(read.getNumPage());
                        read.closePdfFile();
                        npa.setText(npag);
                        pinf.addContent(npa);

                        org.jdom.Element ever = new org.jdom.Element("version");
                        ever.setText(uri.getVersion());
                        pinf.addContent(ever);

                        elt.addContent(pinf);
                    }
                    catch (ESURIException e) {
                        clsStaticData.tra.error("", e);
                    }
                }
            }
        }
        return elt;
    }

    public Element documentGetMeta() throws Exception {
        Element ret = null;

        try {
            String tmplocation = URISolver.resolve(aisParams.getLocation()).obtainFile();
            clsIPTC xmp = new clsIPTC();
            xmp.getIPTCFields(tmplocation, null);
            String xml = xmp.getXMPMetaString();
            if (xml != null && xml.length() > 0) {
                SAXBuilder builder = new SAXBuilder();
                Document doc = builder.build(new StringReader(xml));
                ret = doc.detachRootElement();
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
            ret = new Element("error").setText(e.getMessage());
        }
        return ret;
    }

    public org.jdom.Element getRightSupInfoKeyList() {
        Vector<String> vt = null;
        org.jdom.Element elt = null;
        try {
            vt = right.getReferenceListURI(aisParams.getUserCode());
            elt = getRightSupInfoKeyListXML(vt);
        }
        catch (Exception e) {
            aisParams.aisTraceInfo(e.getMessage());
        }
        return elt;
    }

    private org.jdom.Element getRightSupInfoKeyListXML(Vector<String> vt) {
        org.jdom.Element root = new org.jdom.Element(ROOT_XML_REFERENCE_LIST);
        org.jdom.Element documents = new org.jdom.Element("Documents");
        if (vt != null) {
            for (int i = 0; i < vt.size(); i++) {
                org.jdom.Element document = new org.jdom.Element("Document");
                document.addContent(new String(vt.get(i)));
                documents.addContent(document);
            }

        }
        root.addContent(documents);
        return root;
    }

    private boolean getRightValue(String rightName) throws Exception {
        RightItem rightItem;
        Actor actor;
        boolean retour = false;
        String strSupInfo;
        if (rightName.startsWith("GLOBALRIGHT.")) {
            strSupInfo = TAG_NOP;
        }
        else {
            strSupInfo = aisParams.getLocation() + "-" + aisParams.getPage();
        }
        rightItem = new RightItem(
                service.getServiceName(),
                TAG_NOP,
                TAG_NOP,
                new Long(-1),
                strSupInfo,
                new Boolean(true),
                rightName,
                new Boolean(true));
        actor = new Actor(Actor.ActorType.STR_USER, aisParams.getUserCode());
        if (right.existActorRight(actor, rightItem) != -1) {
            retour = true;
        }
        else {
            rightItem = new RightItem(
                    service.getServiceName(),
                    TAG_NOP,
                    TAG_NOP,
                    new Long(-1),
                    strSupInfo,
                    new Boolean(true),
                    rightName,
                    new Boolean(false));
            if (right.existActorRight(actor, rightItem) != -1) {
                retour = false;
            }
            else {
                if (!right.isExclusiveMode()) {
                    if ((rightName.startsWith("DOCUMENT.") || (rightName.startsWith("GLOBALRIGHT.URI")))) {
                        retour = true;
                    }
                    else
                        retour = false;
                }
            }
        }

        return retour;
    }

    private String getURITypeRight() {
        String retourstr = "";
        String location = aisParams.getLocation();
        location = location.toLowerCase();
        if (location.startsWith("oss://")) {
            retourstr = AisParams.GLOBALRIGHT_URI_OSS;
        }
        else if (location.startsWith("http://")) {
            retourstr = AisParams.GLOBALRIGHT_URI_HTTP;
        }
        else if (location.startsWith("spl://")) {
            retourstr = AisParams.GLOBALRIGHT_URI_SPL;
        }
        if (location.startsWith("getdocs://")) {
            retourstr = AisParams.GLOBALRIGHT_URI_GETDOCS;
        }
        else {
            retourstr = AisParams.GLOBALRIGHT_URI_FILE;
        }
        return retourstr;
    }

    public boolean verifyRight(int cmd) throws Exception {
        boolean retour = false;
        if (aisParams.getSecurity() == true) {
            if (!clsStaticData.isAdmin(aisParams.getUserCode())) {
                switch (cmd) {
                case AisParams.SET_RIGHT_LIST:
                case AisParams.DELETE_RIGHT:
                case AisParams.UPDATE_RIGHT:
                    retour = getRightValue(AisParams.GLOBALRIGHT_RIGHT);
                    break;
                case AisParams.VIEW_DOC:
                    retour = getRightValue(AisParams.DOCUMENT_READ);
                    break;
                case AisParams.INTERNAL_DEFINEMASK:
                case AisParams.ADD_MASK_FROM_REF:
                    retour = getRightValue(AisParams.GLOBALRIGHT_HIDEZONE);
                    break;
                case AisParams.INTERNAL_URI:
                    retour = getRightValue(getURITypeRight());
                    break;
                default:
                    break;
                }
            }
            else {
                retour = true;
            }
        }
        else {
            retour = true;
        }
        return retour;
    }

    public AisParams getAisParams() {
        return aisParams;
    }

    public static void main(String[] args) {
    }

    /**
     * @param extension
     *            the _extension to set
     */
    public void forceExtension(String extension) {
        this.extension = extension;
    }
}
