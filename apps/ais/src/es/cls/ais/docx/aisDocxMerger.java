package es.cls.ais.docx;

import java.awt.Color;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Iterator;
import java.util.Vector;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.media.jai.PlanarImage;

import org.apache.log4j.Priority;

import com.aspose.words.BreakType;
import com.aspose.words.ConvertUtil;
import com.aspose.words.Document;
import com.aspose.words.DocumentBuilder;
import com.aspose.words.HeaderFooter;
import com.aspose.words.HeaderFooterType;
import com.aspose.words.HorizontalAlignment;
import com.aspose.words.ImageSize;
import com.aspose.words.ImportFormatMode;
import com.aspose.words.Node;
import com.aspose.words.PageSetup;
import com.aspose.words.Paragraph;
import com.aspose.words.RelativeHorizontalPosition;
import com.aspose.words.RelativeVerticalPosition;
import com.aspose.words.SaveFormat;
import com.aspose.words.Section;
import com.aspose.words.SectionStart;
import com.aspose.words.Shape;
import com.aspose.words.ShapeType;
import com.aspose.words.VerticalAlignment;
import com.aspose.words.WrapType;

import es.cls.ais.AisParams;
import es.cls.ais.AisService;
import es.cls.ais.EsAis;
import es.cls.ais.EsAisDocument;
import es.cls.ais.aisJai;
import es.cls.ais.aisRight;
import es.cls.ais.pdf.aisPdfReader;
import es.cls.ais.tiff.IPageMerger;
import es.cls.aspose.AsposeLicence;
import es.cls.core.clsStaticData;
import es.cls.core.service.ServiceImpl;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.MiscTool;
import es.cls.doc.ESDocAPI;
import es.cls.ras.Annotation;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.GETDOCS;

/**
 * <br/>
 * $Revision: 1.1 $
 * <br/>
 * $Date: 2017/06/21 08:13:51 $
 */
public class aisDocxMerger implements IPageMerger {
    static {
        if (!clsStaticData.getJUnitSafe().booleanValue()) {
            StringWriter sw;
            sw = new StringWriter();
            new Throwable().printStackTrace(new PrintWriter(sw));
            clsStaticData.tra.debug("On passe dans la méthode static");
            clsStaticData.tra.debug(sw.toString());
        }
        ImageIO.scanForPlugins();
    }

    private DocumentBuilder writer;

    private String          stamp;

    private String          credit;

    private Vector<String>  uriList;

    private Rectangle       pageSize;

    private boolean         modeMask;

    private String          usercode;

    private aisRight        right;

    private AisService      service;

    private float[]         margin;

    // for debug only
    private long            timeTrack;

    private String          forcedExtension;

    boolean                 pdfAPdfX;

    Vector<File>            toClean;

    public aisDocxMerger() throws Exception {
        this(false);
    }

    /**
     * merge various images format to one PDF
     * 
     * @param pdfApdfX
     *            create a PDF/A-1b compliant
     * @throws Exception
     */
    public aisDocxMerger(boolean pdfApdfX) throws Exception {
        AsposeLicence.loadWordLicense();
        if (clsStaticData.log4jDebugLevel <= Priority.DEBUG_INT) {
            clsStaticData.tra.debug("aisDocxMerger : instantiation");
            timeTrack = System.currentTimeMillis();
        }
        else {
            timeTrack = 0;
        }

        pdfAPdfX = pdfApdfX;
        init();
    }

    private void init() {
        log("init start at " + (System.currentTimeMillis() - timeTrack) + " ms");
        writer = null;

        uriList = new Vector<String>();
        toClean = new Vector<File>();
        pageSize = new Rectangle(0, 0, 210, 297);
        modeMask = true;
        usercode = CurrentESSession.getUserCode();
        service = (AisService) clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS);
        right = (aisRight) service.getRightManager();
        String mvals = service.getParamValue("aisDocxMergerMargins");
        margin = null;
        if (mvals != null) {
            int[] ivals = MiscTool.stringToTabInt(mvals, ",");
            if ((ivals != null) && (ivals.length >= 4)) {
                margin = new float[4];
                margin[0] = ivals[0];
                margin[1] = ivals[1];
                margin[2] = ivals[2];
                margin[3] = ivals[3];
            }
        }
        stamp = null;
        credit = null;
        log("init done at " + (System.currentTimeMillis() - timeTrack) + " ms");
    }

    public void setUser(String user) {
        usercode = user;
    }

    public String getUser() {
        return usercode;
    }

    public void setModeMask(boolean mode) {
        modeMask = mode;
    }

    public boolean getModeMask() {
        return modeMask;
    }

    public void addUri(String uri) {
        uriList.add(uri);

    }

    private boolean hasMask(String uri, int page) {
        boolean retour = false;
        retour = right.hasMaskRegion(usercode, uri, String.valueOf(page));
        return retour;
    }

    private BufferedImage addMask(String uri, int page) {
        AisParams aisparams = new AisParams();
        aisparams.setLocation(uri);
        aisparams.setPage(page);
        aisparams.setUserCode(getUser());
        aisparams.setSecurityDataBase(((ServiceImpl) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS))).getParamValue(AisParams.CSPARAM_AIS_SECURITY_DB,
                                                                                                                                                   clsStaticData.dPortalDBName));
        aisparams.setSecurity(new Boolean(
                ((ServiceImpl) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS))).getParamValue(AisParams.CSPARAM_AIS_SECURITY,
                                                                                                                             "true")).booleanValue());
        aisparams.setSecurityExclusiveMode(new Boolean(
                ((ServiceImpl) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS))).getParamValue(AisParams.CSPARAM_AIS_SECURITY_EXCLUSIF,
                                                                                                                             "true")).booleanValue());

        EsAis ais = new EsAis(aisparams, null);

        EsAisDocument retour = ais.viewAisDocument();
        aisJai aisimg = (aisJai) retour.getPicture();

        return aisimg.getAsBufferedImage();
    }

    public void merge(String uri, OutputStream out) throws Exception {
        merge(uri, out, null);
    }

    public int merge(OutputStream out) throws Exception {
        return merge(out, null);
    }

    @Override
    public void mergeStream(
                            byte[] inputStream,
                            OutputStream out,
                            Annotation[] annotations,
                            String fileLabel) throws Exception {
        File f = null;
        FileOutputStream fout = null;
        try {
            f = File.createTempFile("aisDocxMerger", ".rtf");
            fout = new FileOutputStream(f);
            fout.write(inputStream);
            processURI(f.getCanonicalPath(), out, annotations);
            // this._toClean.add(f);
        }
        catch (Exception e) {
            clsStaticData.tra.info(e.getMessage());
        }
        finally {
            if (fout != null) {
                try {
                    fout.flush();
                    fout.close();
                }
                catch (Exception e) {
                }
            }
            if (f != null) {
                f.delete();
            }
        }
    }

    public void merge(String uri, OutputStream out, Annotation[] annotations) throws Exception {
        processURI(uri, out, annotations);
    }

    private void clean() {
        for (int i = 0; i < toClean.size(); i++) {
            File f = toClean.get(i);
            f.delete();
        }
        toClean.clear();
    }

    public void setPageSize(Rectangle r) {
        pageSize = r;
    }

    public Rectangle getPageSize() {
        return pageSize;
    }

    public Vector<String> getURIList() {
        return uriList;
    }

    private boolean isTiff(String uri) {
        String tmpUri = uri.toLowerCase();
        if (forcedExtension != null && !forcedExtension.isEmpty()) {
            tmpUri += "." + forcedExtension.toLowerCase();
        }
        return (tmpUri.endsWith(".tif") || tmpUri.endsWith(".tiff"));
    }

    private void processTiffFile(DocumentBuilder doc, String uri, String filePath)
                                                                                   throws Exception {
        int page = 0;

        log("processTiffFile start at " + (System.currentTimeMillis() - timeTrack) + " ms");

        aisJai jai = new aisJai();
        BufferedImage img = null;
        try {
            jai.setPictureLocation(filePath);
            jai.loadFromFile(filePath, 1);
            page = jai.getMaxPage();

            if (page > 0) {
                for (int c = 0; c < page; c++) {
                    try {
                        if (getModeMask() && hasMask(uri, c + 1)) {
                            img = addMask(uri, c + 1);
                        }
                        else {
                            img = getTiffPage(jai, c + 1);

                        }
                        log("processTiffFile page(" + (c + 1) + "/" + page + ") extracted at " + (System.currentTimeMillis() - timeTrack) + " ms");

                        if (img != null) {
                            if (c > 0) {
                                doc.insertBreak(BreakType.PAGE_BREAK);
                                doc.insertParagraph();
                            }
                            addImage(doc, img);
                        }
                        log("processTiffFile page(" + (c + 1) + "/" + page + ") added at " + (System.currentTimeMillis() - timeTrack) + " ms");

                    }
                    catch (Exception e) {
                        clsStaticData.tra.info("Exception " + uri + " page " + (c + 1) + " " + e.getMessage());
                    }
                }
            }

        }
        catch (Exception e) {
            clsStaticData.tra.info("Exception in " + uri + " " + e.getMessage());
        }
        finally {
            if (jai != null) {
                jai.close();
            }
        }

        log("processTiffFile end at " + (System.currentTimeMillis() - timeTrack) + " ms");
    }

    private void processPDFFile(DocumentBuilder doc, String uri, String filePath) throws Exception {
        log("processPDFFile start at " + (System.currentTimeMillis() - timeTrack) + " ms");

        aisPdfReader pdf = null;
        try {
            pdf = new aisPdfReader(filePath);
            int page = pdf.getNumPage();

            for (int c = 0; c < page; c++) {
                PlanarImage b = pdf.getPdfPage(c + 1, 1F);
                BufferedImage img = b.getAsBufferedImage();
                log("processPDFFile page(" + (c + 1) + "/" + page + ") extracted at " + (System.currentTimeMillis() - timeTrack) + " ms");
                if (img != null) {
                    if (c > 0) {
                        doc.insertBreak(BreakType.PAGE_BREAK);
                    }
                    addImage(doc, img);
                }
                log("processPDFFile page(" + (c + 1) + "/" + page + ") added at " + (System.currentTimeMillis() - timeTrack) + " ms");
            }
        }
        catch (Exception e) {
            clsStaticData.tra.info("Exception in " + uri + " " + e.getMessage());
        }
        finally {
            if (pdf != null) {
                pdf.closePdfFile();
            }
        }

        log("processPDFFile end at " + (System.currentTimeMillis() - timeTrack) + " ms");
    }

    private BufferedImage getTiffPage(aisJai jai, int page) throws Exception {
        jai.loadPicture(page);
        return jai.getAsBufferedImage();

    }

    private void processRasterFile(DocumentBuilder doc, String uri, String filePath)
                                                                                     throws Exception {
        log("processRasterFile start at " + (System.currentTimeMillis() - timeTrack) + " ms");
        aisJai jai = new aisJai();
        BufferedImage image = null;

        try {
            if (getModeMask() && hasMask(uri, 1)) {
                image = addMask(uri, 1);
            }
            else {
                jai.loadFromFile(filePath, 1);
                image = jai.getAsBufferedImage();
            }

            if (image != null) {
                addImage(doc, image);
            }

        }
        catch (Exception e) {
            clsStaticData.tra.info("Exception in " + uri + " " + e.getMessage());
        }
        finally {
            if (jai != null) {
                jai.close();
            }
        }

        log("processRasterFile end at " + (System.currentTimeMillis() - timeTrack) + " ms");
    }

    private void addImage(DocumentBuilder doc, BufferedImage image) throws Exception {
        Shape wordImage = new Shape(doc.getDocument(), ShapeType.IMAGE);

        wordImage.getImageData().setImage(image);

        // setting image width and height

        PageSetup ps = doc.getPageSetup();
        ImageSize is = wordImage.getImageData().getImageSize();
        float ratioImage = (float) is.getWidthPixels() / is.getHeightPixels();

        // Rotation of current page document if necesary
        float pageWidth = (float) ConvertUtil.pointToPixel(ps.getPageWidth() - (ps.getLeftMargin() + ps.getRightMargin()));
        float pageHeight = (float) ConvertUtil.pointToPixel(ps.getPageHeight() - (ps.getTopMargin() + ps.getBottomMargin()));
        float ratioPage = pageWidth / pageHeight;

        if (((ratioImage > 1) && is.getWidthPixels() > pageWidth && (ratioPage < 1)) || (ratioImage < 1) && (ratioPage > 1)) {
            double pw = ps.getPageWidth();
            double ph = ps.getPageHeight();
            ps.setPageWidth(ph);
            ps.setPageHeight(pw);

            pageWidth = (float) ConvertUtil.pointToPixel(ps.getPageWidth() - (ps.getLeftMargin() + ps.getRightMargin()) - 1);
            pageHeight = (float) ConvertUtil.pointToPixel(ps.getPageHeight() - (ps.getTopMargin() + ps.getBottomMargin()) - 1);
            ratioPage = pageWidth / pageHeight;
        }

        if (ratioImage >= ratioPage) {
            wordImage.setWidth(ConvertUtil.pixelToPoint(pageWidth));
            wordImage.setHeight(ConvertUtil.pixelToPoint(pageWidth / ratioImage));

        }
        else {
            wordImage.setHeight(ConvertUtil.pixelToPoint(pageHeight));
            wordImage.setWidth(ConvertUtil.pixelToPoint(pageHeight * ratioImage));
        }

        // // Image will be directed from the bottom-left to the top-right
        // corner.
        //
        // watermark.setRotation( -40);

        // Image will be placed center of page

        wordImage.setRelativeHorizontalPosition(RelativeHorizontalPosition.PAGE);

        wordImage.setRelativeVerticalPosition(RelativeVerticalPosition.PAGE);

        wordImage.setWrapType(WrapType.NONE);

        wordImage.setVerticalAlignment(VerticalAlignment.CENTER);

        wordImage.setHorizontalAlignment(HorizontalAlignment.CENTER);

        wordImage.setBehindText(true);

        doc.insertNode(wordImage);
    }

    public void setNoMargin() {
        setMargins(0, 0, 0, 0);
    }

    public void setMargins(float arg0, float arg1, float arg2, float arg3) {
        margin = new float[4];
        margin[0] = arg0;
        margin[1] = arg1;
        margin[2] = arg2;
        margin[3] = arg3;
    }

    @SuppressWarnings("unused")
    private int processURI(String uri, OutputStream out, Annotation[] annotations)
                                                                                   throws Exception {
        log("processURI start at " + (System.currentTimeMillis() - timeTrack) + " ms");

        String filePath;
        filePath = "";

        String fileLabel = "";
        ESURI esuri = URISolver.resolve(uri);
        if (esuri instanceof GETDOCS) {
            ESDocAPI dr = new ESDocAPI(uri);
            fileLabel = dr.getDescription();
            if ((fileLabel == null) || (fileLabel.length() == 0)) {
                fileLabel = dr.getDocName();
            }
        }
        log("processFile URISolved at " + (System.currentTimeMillis() - timeTrack) + " ms");
        filePath = esuri.obtainFile();
        fileLabel = filePath;
        log("processFile fileObtained at " + (System.currentTimeMillis() - timeTrack) + " ms");

        boolean isTiff = isTiff(filePath);

        Document toadd;
        String fileSuffix = filePath.toLowerCase().substring(filePath.lastIndexOf('.') + 1);
        boolean isPDF = fileSuffix.equals("pdf");
        Iterator<ImageReader> it = ImageIO.getImageReadersBySuffix(fileSuffix);
        boolean doit = it.hasNext();
        if (doit || isPDF) {
            toadd = new Document();
            DocumentBuilder b = new DocumentBuilder(toadd);
            PageSetup ps = b.getPageSetup();
            if (margin != null) {
                ps.setLeftMargin(margin[0]);
                ps.setRightMargin(margin[1]);
                ps.setTopMargin(margin[2]);
                ps.setBottomMargin(margin[3]);
            }
            if (pageSize != null) {
                ps.setPageWidth(ConvertUtil.millimeterToPoint(pageSize.width));
                ps.setPageHeight(ConvertUtil.millimeterToPoint(pageSize.height));
            }
            if (isTiff) {
                processTiffFile(b, uri, filePath);
            }
            else if (isPDF) {
                processPDFFile(b, uri, filePath);
            }
            else {
                processRasterFile(b, uri, filePath);
            }

            // FileInputStream fin = new FileInputStream(uri);
            // Shape s = b.insertImage(fin);
            // s.setWidth(b.getPageSetup().getPageWidth());
            // fin.close();
        }
        else {
            toadd = new Document(filePath);
        }

        if (writer == null) {
            writer = new DocumentBuilder(toadd);
            PageSetup ps = writer.getPageSetup();
            if (margin != null) {
                ps.setLeftMargin(margin[0]);
                ps.setRightMargin(margin[1]);
                ps.setTopMargin(margin[2]);
                ps.setBottomMargin(margin[3]);
            }
            if (pageSize != null) {
                ps.setPageWidth(ConvertUtil.millimeterToPoint(pageSize.width));
                ps.setPageHeight(ConvertUtil.millimeterToPoint(pageSize.height));
            }
        }
        else {
            appendDocument(writer.getDocument(), toadd);
        }

        log("processURI done at " + (System.currentTimeMillis() - timeTrack) + " ms");

        return 0;
    }

    private void appendDocument(Document dstDoc, Document srcDoc) throws Exception

    {

        for (Section srcSection : srcDoc.getSections())

        {

            Node dstNode = dstDoc.importNode(srcSection,
                                             true,
                                             ImportFormatMode.USE_DESTINATION_STYLES);
            if (dstNode instanceof Section) {
                Section dstSection = (Section) dstNode;

                dstSection.getPageSetup().clearFormatting();
                dstSection.getPageSetup().setPageHeight(srcSection.getPageSetup().getPageHeight());
                dstSection.getPageSetup().setPageWidth(srcSection.getPageSetup().getPageWidth());

                dstSection.getPageSetup().setSectionStart(SectionStart.NEW_PAGE);

                dstDoc.appendChild(dstSection);

                // dstDoc.getLastSection().appendContent(dstSection);

            }

        }

    }

    private static void insertWatermarkIntoHeader(
                                                  Paragraph watermarkPara,
                                                  Section sect,
                                                  int headerType) throws Exception

    {

        HeaderFooter header = sect.getHeadersFooters().getByHeaderFooterType(headerType);

        if (header == null)

        {

            // There is no header of the specified type in the current section,
            // create it.

            header = new HeaderFooter(sect.getDocument(), headerType);

            sect.getHeadersFooters().add(header);

        }

        // Insert a clone of the watermark into the header.
        header.appendChild(watermarkPara.deepClone(true));

    }

    private void insertWatermarkText(Document doc, String watermarkText) throws Exception {

        Shape watermark = new Shape(doc, ShapeType.TEXT_PLAIN_TEXT);

        // Set up the text of the watermark.
        watermark.getTextPath().setText(watermarkText);
        watermark.getTextPath().setFontFamily("Arial");

        float fontSize = (float) watermark.getFont().getSize();
        int length = watermarkText.length();
        float factor = (100f / (30f + (length * 2)));

        watermark.getTextPath().setSize(fontSize * factor);
        watermark.setWidth(450);
        watermark.setHeight(100);

        // Text will be directed from the bottom-left to the top-right corner.
        // watermark.setRotation(-90);

        // Remove the following two lines if you need a solid black text.
        // watermark.getFill().setColor(Color.BLACK); //GRAY); // Try LightGray
        // to get more Word-style watermark
        // watermark.setStrokeColor(Color.BLACK); // GRAY); // Try LightGray to
        // get more Word-style watermark
        watermark.getFill().setColor(new Color(0x7F7F7F7F, true));
        watermark.setStrokeColor(new Color(0x7F7F7F7F, true));

        // Place the watermark in the page center.
        watermark.setRelativeHorizontalPosition(RelativeHorizontalPosition.PAGE);
        watermark.setRelativeVerticalPosition(RelativeVerticalPosition.PAGE);
        watermark.setWrapType(WrapType.NONE);
        watermark.setRotation(-40);
        watermark.setVerticalAlignment(VerticalAlignment.CENTER);
        watermark.setHorizontalAlignment(HorizontalAlignment.CENTER);

        watermark.setZOrder(Integer.MAX_VALUE);

        // Create a new paragraph and append the watermark to this paragraph.
        Paragraph watermarkPara = new Paragraph(doc);
        watermarkPara.appendChild(watermark);

        // Insert the watermark into all headers of each document section.
        for (Section sect : doc.getSections()) {
            // There could be up to three different headers in each section,
            // since we want
            // the watermark to appear on all pages, insert into all headers.
            insertWatermarkIntoHeader(watermarkPara, sect, HeaderFooterType.HEADER_PRIMARY);
            insertWatermarkIntoHeader(watermarkPara, sect, HeaderFooterType.HEADER_FIRST);
            insertWatermarkIntoHeader(watermarkPara, sect, HeaderFooterType.HEADER_EVEN);
        }
    }

    private void doStampAndCredits(DocumentBuilder b) throws Exception {
        if (stamp != null) {
            insertWatermarkText(b.getDocument(), stamp);
        }
    }

    public void sendResult(OutputStream out) throws Exception {
        try {
            if (!uriList.isEmpty()) {
                // merge remaining uri ( coming from streams...
                for (int i = 0; i < uriList.size(); i++) {
                    processURI(uriList.get(i), out, null);
                }
                uriList.clear();
            }
            doStampAndCredits(writer);
            writer.getDocument().save(out, SaveFormat.DOCX);

            clean();
        }
        finally {

        }
    }

    public int merge(OutputStream out, Annotation[] annotations) throws Exception {
        int retour = -1;
        log("merge start at " + (System.currentTimeMillis() - timeTrack) + " ms");

        for (int i = 0; i < uriList.size(); i++) {
            retour = processURI(uriList.get(i), out, annotations);
        }
        uriList.clear();

        sendResult(out);

        log("merge end at " + (System.currentTimeMillis() - timeTrack) + " ms");
        return retour;
    }

    private void log(String msg) {
        if (clsStaticData.log4jDebugLevel <= Priority.DEBUG_INT) {
            clsStaticData.tra.debug("+=> " + msg);
        }
    }

    public void setStamp(String msg) {
        if (stamp == null) {
            stamp = msg;
        }
    }

    public void setCredit(String msg) {
        if (credit == null) {
            credit = msg;
        }
    }

    public static void main(String[] args) throws Exception {
        // aisDocxMerger merger = new aisDocxMerger();
        aisDocxMerger merger = new aisDocxMerger(false);
        File rep = new File("D:/temp/IMAGES/toDocx");
        String resultName = "concat.docx";

        File[] ll = rep.listFiles();
        for (File f : ll) {
            if (f.isFile() && !resultName.equalsIgnoreCase(f.getName())) {
                merger.addUri(f.getCanonicalPath());
            }
        }

        File f = new File(rep, resultName);
        try {
            FileOutputStream out = new FileOutputStream(f);
            merger.merge(out, null);
            out.flush();
            out.close();

        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
        }
    }

    @Override
    public void setAddMergeBookmark(boolean mode) {
        //

    }

    @Override
    public boolean getAddMergeBookmark() {
        //
        return false;
    }

    @Override
    public void setPreventPrint(boolean mode) {
        //

    }

    @Override
    public boolean getPreventPrint() {
        //
        return false;
    }

    @Override
    public void forceExtension(String forcedextension) {
        forcedExtension = forcedextension;

    }

}
