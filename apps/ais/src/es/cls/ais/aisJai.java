package es.cls.ais;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Transparency;
import java.awt.color.ColorSpace;
import java.awt.color.ICC_ColorSpace;
import java.awt.color.ICC_Profile;
import java.awt.image.BufferedImage;
import java.awt.image.ColorConvertOp;
import java.awt.image.ColorModel;
import java.awt.image.ComponentColorModel;
import java.awt.image.DataBuffer;
import java.awt.image.LookupOp;
import java.awt.image.LookupTable;
import java.awt.image.Raster;
import java.awt.image.RenderedImage;
import java.awt.image.SampleModel;
import java.awt.image.WritableRaster;
import java.awt.image.renderable.ParameterBlock;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.util.Date;
import java.util.Iterator;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageTypeSpecifier;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.plugins.jpeg.JPEGImageWriteParam;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;
import javax.media.jai.BorderExtender;
import javax.media.jai.EnumeratedParameter;
import javax.media.jai.Histogram;
import javax.media.jai.ImageLayout;
import javax.media.jai.Interpolation;
import javax.media.jai.JAI;
import javax.media.jai.LookupTableJAI;
import javax.media.jai.ParameterBlockJAI;
import javax.media.jai.PlanarImage;
import javax.media.jai.RenderedOp;
import javax.media.jai.TiledImage;
import javax.media.jai.operator.TransposeDescriptor;

import org.w3c.dom.Element;



import com.sun.media.jai.codec.FileCacheSeekableStream;
import com.sun.media.jai.codec.ImageCodec;
import com.sun.media.jai.codec.ImageDecoder;
import com.sun.media.jai.codec.ImageEncoder;
import com.sun.media.jai.codec.MemoryCacheSeekableStream;
import com.sun.media.jai.codec.PNGEncodeParam;
import com.sun.media.jai.codec.SeekableStream;
import com.sun.media.jai.codec.TIFFDecodeParam;
import com.sun.media.jai.codec.TIFFDirectory;
import com.sun.media.jai.codec.TIFFEncodeParam;
import com.sun.media.jai.codec.TIFFField;
import com.sun.media.jai.codecimpl.util.RasterFactory;

import es.cls.ais.pdf.aisPdfReader;
import es.cls.ais.svg.aisSvg;
import es.cls.ais.svg.aisSvgConfig;
import es.cls.core.clsStaticData;
import es.cls.core.tools.MimeUtil;
import es.cls.pool.TmpFile;
import es.cls.uri.Cleaner;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;

/**
 * <br/>
 * $Revision: 1.1 $
 * <br/>
 * $Date: 2017/06/21 08:12:05 $
 */
public class aisJai implements AISInterface, Cloneable {

    static {
        // ensure plusgins are loaded !!!
        ImageIO.scanForPlugins();
        ImageIO.setUseCache(true);
    }

    private static final String                    TAG_SCALE               = "scale";

    public static final int                        TIFF_TAG_XRESOLUTION    = 282;

    public static final int                        TIFF_TAG_YRESOLUTION    = 283;

    public static final int                        TIFF_TAG_ORIENTATION    = 274;

    public static final String                     EVER_SUITE              = "EverSuite";

    public static final String                     APPLET                  = "Applet";

    public static final int                        MODEL_CMYK              = 10;

    public static final int                        MODEL_RGB               = 20;

    private String                                 location;

    private String                                 decoderStr;

    private int                                    colorModel;

    private String                                 colorModelStr;

    private PlanarImage                            picture;

    private int                                    maxPage;

    private long                                   date;

    private String                                 iccProfilePath;

    private String                                 iccProfileCMYK;

    private String                                 iccProfileRGB;

    private int                                    xdensity;

    private int                                    ydensity;

    private float                                  jpegQuality;

    private String                                 mimeType;

    private boolean                                isValidOrientation;

    private int                                    orientation;

    private int                                    maxautogray;

    private String                                 traceMode               = null;

    private boolean                                pdfThumbnail;

    private ByteArrayInputStream                   bufferSVG2PDF;

    private ByteArrayInputStream                   bufferSVG;

    private aisSvgConfig                           svgConfig;

    private com.sun.media.jai.codec.SeekableStream stream                  = null;

    String                                         jaiSeekableStreamType   = "";

    public aisJai() {
        initJai();
    }

    public aisJai(PlanarImage img) {
        initJai();
        WritableRaster w = img.copyData();
        picture = img;
        picture.copyData(w);
    }

    private void initJai() {
        location = null;
        bufferSVG2PDF = null;
        bufferSVG = null;
        mimeType = MimeUtil.IMAGE_JPEG;
        picture = null;
        decoderStr = null;
        colorModelStr = null;
        maxPage = -1;
        iccProfilePath = null;
        iccProfileCMYK = null;
        iccProfileRGB = null;
        maxautogray = 0;
        xdensity = 300;
        ydensity = 300;
        jpegQuality = 0.75F;
        isValidOrientation = false;
        orientation = 0;
        traceMode = EVER_SUITE;
        svgConfig = null;
        colorModel = MODEL_RGB;
        pdfThumbnail = false;
        jaiSeekableStreamType = System.getProperty("JAISeekableStream", "memory");
    }

    public void setLoadingImageCacheType(String cachetype) {
        jaiSeekableStreamType = cachetype;
    }

    public String getLoadingImageCacheType() {
        return jaiSeekableStreamType;
    }

    public boolean getPDFthumbnailParam() {
        return pdfThumbnail;
    }

    public void setPDFthumbnailParam(boolean pdfThumbnails) {
        pdfThumbnail = pdfThumbnails;
    }

    public ByteArrayInputStream getByteArrayInputStreamSVG2PDF() {
        return bufferSVG2PDF;
    }

    public ByteArrayInputStream getByteArrayInputStreamSVG() {
        return bufferSVG;
    }

    public void setMimeTypeSVGConversion(String mimeStr) {
        mimeType = mimeStr;
    }

    public String getMimeTypeSVGConversion() {
        return mimeType;
    }

    public void setTraceMode(String trace) {
        traceMode = trace;
    }

    public String getOutputMimeFormat() {
        return getMimeTypeSVGConversion();
    }

    public void setOutputMimeFormat(String mimeStr) {
        setMimeTypeSVGConversion(mimeStr);
    }

    public String getTraceMode() {
        return traceMode;
    }

    private void aisTraceInfo(String trace) {
        if (getTraceMode().compareToIgnoreCase(aisJai.EVER_SUITE) == 0) {
            clsStaticData.tra.info(trace);
        }
        else {
            System.out.println(trace);
        }
    }

    private void aisTraceWarning(String trace) {
        if (getTraceMode().compareToIgnoreCase(aisJai.EVER_SUITE) == 0) {
            clsStaticData.tra.info(trace);
        }
        else {
            System.out.println(trace);
        }
    }

    private void aisTraceDebug(String trace) {
        if (getTraceMode().compareToIgnoreCase(aisJai.EVER_SUITE) == 0) {
            clsStaticData.tra.debug(trace);
        }
        else {
            System.out.println(trace);
        }
    }

    private void aisTraceError(String trace) {
        if (getTraceMode().compareToIgnoreCase(aisJai.EVER_SUITE) == 0) {
            clsStaticData.tra.error(trace);
        }
        else {
            System.err.println(trace);
        }
    }

    public int convertBiLevel() {
        int retour = -1;
        RenderedImage rendOp = null;
        if (picture != null) {
            double[][] matrix = { { 0.114D, 0.587D, 0.299D, 0.0D } };
            if (picture.getSampleModel().getNumBands() == 3) {
                ParameterBlock pb = new ParameterBlock();
                pb.addSource(picture);
                pb.add(matrix);
                rendOp = JAI.create("bandcombine", pb, null);
            }
            Histogram histogram = (Histogram) JAI.create("histogram",
                                                         picture).getProperty("histogram");

            // Get a threshold equal to the median.
            double[] threshold = histogram.getPTileThreshold(0.5);

            // Binarize the image.
            picture = JAI.create("binarize", rendOp, new Double(threshold[0]));
            retour = 0;
        }
        return retour;
    }

    public PlanarImage getPicture() {
        return picture;
    }

    private int writeJPEGImage(OutputStream out) {
        long start = System.currentTimeMillis();
        int retour = 0;
        ImageWriter wri = null;
        ImageOutputStream ios = null;
        try {
            // writer
            wri = ImageIO.getImageWritersBySuffix("jpeg").next();
            ios = ImageIO.createImageOutputStream(out);
            wri.setOutput(ios);
            // compression
            JPEGImageWriteParam param = (JPEGImageWriteParam) wri.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(jpegQuality);
            // metadata dpi
            IIOMetadata data = wri.getDefaultImageMetadata(new ImageTypeSpecifier(picture), param);
            try {
                Element tree = (Element) data.getAsTree("javax_imageio_jpeg_image_1.0");

                if (tree != null) {
                    Element jfif = (Element) tree.getElementsByTagName("app0JFIF").item(0);
                    jfif.setAttribute("Xdensity", Integer.toString(xdensity));
                    jfif.setAttribute("Ydensity", Integer.toString(ydensity));

                    //see : http://download.oracle.com/javase/6/docs/api/javax/imageio/metadata/doc-files/jpeg_metadata.html

                    //<!ATTLIST "app0JFIF" "resUnits" ("0" | "1" | "2") "0">
                    //The resolution units for Xdensisty and Ydensity (0 = no units, just aspect ratio; 1 = dots/inch; 2 = dots/cm)

                    jfif.setAttribute("resUnits", "1"); // density is dots per inch
                    data.setFromTree("javax_imageio_jpeg_image_1.0", tree);
                }
            }
            catch (Exception e) {
                aisTraceInfo(e.getMessage());
            }
            // write and clean up
            IIOImage imp = new IIOImage(picture, null, data);
            wri.write(data, imp, param);
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
            aisTraceInfo(e.getMessage());
            retour = -1;
        }
        finally {
            if (ios != null) {
                try {
                    ios.close();
                }
                catch (IOException e) {
                }
            }
            if (wri != null) {
                wri.dispose();
            }

        }
        long end = System.currentTimeMillis();
        jaiTimeExecute("WriteJPEGImage", start, end);
        return retour;

    }

    private void jaiTimeExecute(String methode, long start, long end) {
        aisTraceDebug("Execute time : [" + methode + "] [time:" + (end - start) + " ms]");
    }

    private BufferedImage readJPEGImage(SeekableStream fis) {

        long start = System.currentTimeMillis();
        int w, h;
        BufferedImage dstBi = null;
        try {
            // Find a suitable ImageReader
            Iterator<ImageReader> readers = ImageIO.getImageReadersByFormatName("JPEG");
            ImageReader reader = null;
            while (readers.hasNext()) {
                reader = readers.next();
                if (reader.canReadRaster()) {
                    break;
                }
            }

            // Stream the image file (the original CMYK image)
            reader.setInput(fis);

            if (fis.canSeekBackwards())
                fis.seek(0);

            // Read the image raster
            Raster raster = reader.readRaster(0, null);

            w = raster.getWidth();
            h = raster.getHeight();
            if (raster.getNumBands() == 4) {
                ICC_Profile profile;
                profile = ICC_Profile.getInstance(this.getAisICCProfilePath() + this.getAisICCProfile(AISInterface.TYPE_ICC_CMYK));
                ICC_ColorSpace icp = new ICC_ColorSpace(profile);
                ColorModel cmykModel = new ComponentColorModel(
                        icp,
                        new int[] { 8, 8, 8, 8 }, // 8 bits for each C, M, Y, K
                        false,
                        false, // No alpha
                        Transparency.OPAQUE,
                        DataBuffer.TYPE_BYTE);
                SampleModel sm = cmykModel.createCompatibleSampleModel(w, h);
                Point p = new Point(0, 0);

                dstBi = new BufferedImage(
                        cmykModel,
                        Raster.createWritableRaster(sm, raster.getDataBuffer(), p),
                        true,
                        null);

            }
        }

        catch (Exception e) {
            aisTraceDebug(e.getMessage());
            dstBi = null;
        }

        long end = System.currentTimeMillis();
        jaiTimeExecute("ReadJPEGImage", start, end);
        return dstBi;

    }

    public void setMaxAutoGray(int value) {
        maxautogray = value;
    }

    public int getMaxAutoGray() {
        return maxautogray;
    }

    public Object clone() {
        long start = System.currentTimeMillis();
        aisJai o = null;
        try {
            o = (aisJai) super.clone();
            if (!getMimeTypeSVGConversion().equalsIgnoreCase(MimeUtil.APPLICATION_PDF)) {
                WritableRaster w = picture.copyData();
                o.picture.copyData(w);
            }
            else { // System.out.println(getByteArrayInputStreamSVG2PDF().available());
                /*if (getByteArrayInputStreamSVG2PDF()!=null){
                    getByteArrayInputStreamSVG2PDF().reset();
                    byte b[] = new byte[getByteArrayInputStreamSVG2PDF().available()];
                    getByteArrayInputStreamSVG2PDF().read(b,0,b.length);
                    this.aisTraceInfo("-------------------Cloning PDF Buffer");
                    o.BufferSVG2PDF = new ByteArrayInputStream(b);
                }
                else {
                    this.aisTraceInfo("BufferSVG2PDF is null");
                }*/
            }
            if (getByteArrayInputStreamSVG() != null) {
                getByteArrayInputStreamSVG().reset();
                byte[] bsvg = new byte[getByteArrayInputStreamSVG().available()];
                getByteArrayInputStreamSVG().read(bsvg, 0, bsvg.length);
                o.bufferSVG = new ByteArrayInputStream(bsvg);
            }
        }
        catch (Exception e) {
            aisTraceInfo(e.getMessage());
            return null;
        }
        long end = System.currentTimeMillis();
        jaiTimeExecute("clone", start, end);
        return o;
    }

    public int initFromSVG() {
        int retour = -1;
        if (this.getByteArrayInputStreamSVG() != null) {
            if (getMimeTypeSVGConversion() == null) {
                setMimeTypeSVGConversion(MimeUtil.IMAGE_JPEG);
            }

            if (getMimeTypeSVGConversion().equalsIgnoreCase(MimeUtil.APPLICATION_PDF) && (bufferSVG2PDF != null)) {
                // retourner le buffer PDF en direct
                retour = 0;
            }
            else {
                getSvgConfig().setFormat(getMimeTypeSVGConversion());
                aisSvg docSVG = new aisSvg(getSvgConfig());

                ByteArrayOutputStream b = new ByteArrayOutputStream();
                this.getByteArrayInputStreamSVG().reset();
                /*if (!getMimeTypeSVGConversion().equalsIgnoreCase(MimeUtil.APPLICATION_PDF) ){
                    docSVG.setRatioForRaster(10);
                }*/
                docSVG.decodeAndTransformSVG(this.getByteArrayInputStreamSVG(), b);

                byte[] buffer = b.toByteArray();
                if (!getMimeTypeSVGConversion().equalsIgnoreCase(MimeUtil.APPLICATION_PDF)) {
                    try {
                        retour = loadFromInputStreamIIO(new ByteArrayInputStream(buffer),
                                                        1,
                                                        ".svg");
                    }
                    catch (Exception e) {
                        retour = -1;
                    }
                }
                else {
                    /// cas de la transformation PDF
                    bufferSVG2PDF = new ByteArrayInputStream(buffer);
                    retour = 0;
                }
            }
        }
        return retour;
    }

    public void setPictureLocation(String url) {
        location = url;
    }

    private void createCMYKColorModel() {
        try {
            ICC_Profile profile;
            profile = ICC_Profile.getInstance(this.getAisICCProfilePath() + this.getAisICCProfile(AISInterface.TYPE_ICC_CMYK));
            ICC_ColorSpace icp = new ICC_ColorSpace(profile);

            ColorModel cmykModel = new ComponentColorModel(
                    icp,
                    new int[] { 8, 8, 8, 8 }, // 8 bits for each C, M, Y, K
                    false,
                    true, // No alpha
                    Transparency.OPAQUE,
                    DataBuffer.TYPE_BYTE);
            Rectangle r = new Rectangle(0, 0, picture.getWidth(), picture.getHeight());
            BufferedImage im = picture.getAsBufferedImage(r, cmykModel);
            picture = PlanarImage.wrapRenderedImage(im);
        }
        catch (Exception e) {
            aisTraceInfo(e.getMessage());
        }
    }

    private void convertIndexedToRGBImage() {
        BufferedImage src = picture.getAsBufferedImage();

        BufferedImage dest;
        dest = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB); // CHANGE
                                                                                               // THIS
                                                                                               // TO
                                                                                               // TYPE
                                                                                               // YOU
                                                                                               // NEED

        ColorConvertOp xformOp = new ColorConvertOp(null);
        xformOp.filter(src, dest);
        ParameterBlock pb = new ParameterBlock();
        pb.add(dest);

        picture = JAI.create("AWTImage", pb);

    }

    /* (non-Javadoc)
     * @see es.cls.image.ais#loadPicture(java.lang.String, int)
     */

    public int loadFromFile(String fileName, int page) {
        int retour = -1;
        try {
            SeekableStream stream1 = seekableStreamWrapper(new FileInputStream(fileName), true);
            retour = loadFromInputStreamIIO(stream1, page, fileName);
        }
        catch (Exception e) {
            try {
                FileInputStream stream1 = new FileInputStream(fileName);
                retour = loadFromInputStream(stream1, page);
            }
            catch (IOException e2) {
                this.aisTraceInfo(e2.getMessage());
                retour = -1;
            }
        }
        return retour;
    }

    private SeekableStream seekableStreamWrapper(InputStream istream, boolean arg1) {
        SeekableStream ret;
        if (AISInterface.CACHE_TYPE_FILE.equalsIgnoreCase(jaiSeekableStreamType)) {
            try {
                ret = new FileCacheSeekableStream(istream);
            }
            catch (IOException e) {
                System.err.println(e.getMessage());
                ret = SeekableStream.wrapInputStream(istream, arg1);
            }
        }
        else if (AISInterface.CACHE_TYPE_MEMORY.equalsIgnoreCase(jaiSeekableStreamType)) {
            ret = new MemoryCacheSeekableStream(istream);
        }
        else {
            ret = SeekableStream.wrapInputStream(istream, arg1);
        }
        System.out.println("JAI uses cache : " + ret.getClass().getName());

        return ret;
    }

    private int loadFromInputStream(InputStream istream, int page) {
        ImageDecoder dec = null;
        colorModel = MODEL_RGB;
        RenderedImage im = null;
        aisTraceDebug("Ais -- Start loadFromInputStream");
        try {
            // Use the ImageCodec APIs
            aisTraceDebug("Ais --wrapInputStream");
            stream = seekableStreamWrapper(istream, true);
            aisTraceDebug("Ais --End wrapInputStream");
            String[] names = ImageCodec.getDecoderNames(stream);
            aisTraceDebug("Ais --create ImageDecoder");
            dec = ImageCodec.createImageDecoder(names[0], stream, null);
            aisTraceDebug("Ais --End create ImageDecoder " + dec.getClass().getName());
            decoderStr = names[0];
            if (decoderStr.compareToIgnoreCase("tiff") == 0) {
                aisTraceDebug("Ais --getNumPages");
                maxPage = dec.getNumPages();
                aisTraceDebug("Ais --End getNumPages");

                aisTraceDebug("Ais --decodeAsRenderedImage");
                im = dec.decodeAsRenderedImage(page - 1);
                aisTraceDebug("Ais --End decodeAsRenderedImage");

                aisTraceDebug("Ais --wrapRenderedImage");
                picture = PlanarImage.wrapRenderedImage(im);
                aisTraceDebug("Ais --End wrapRenderedImage");
                if (picture.getColorModel() == null) {
                    aisTraceDebug("Ais --CreateCMYKColorModel");
                    createCMYKColorModel();
                    aisTraceDebug("Ais --End CreateCMYKColorModel");
                    colorModel = MODEL_CMYK;
                }

                TIFFDirectory dir;
                aisTraceDebug("Ais -- get property tiff_directory");
                dir = (TIFFDirectory) im.getProperty("tiff_directory");
                aisTraceDebug("Ais -- End get property tiff_directory");
                if (dir != null) {
                    if (dir.isTagPresent(TIFF_TAG_ORIENTATION)) {
                        TIFFField f = dir.getField(TIFF_TAG_ORIENTATION);
                        orientation = f.getAsInt(0);
                        if (orientation == 0)
                            isValidOrientation = true;
                    }
                }

                try {
                    aisTraceDebug("Ais --getAsBufferedImage");
                    while (picture.getAsBufferedImage() == null) {
                        aisTraceInfo("Getting picture.....");
                    }
                    aisTraceDebug("Ais --End getAsBufferedImage");
                }
                catch (Exception t) {
                    picture = null;
                    aisTraceError(t.getMessage());
                }

                dec = null;
                im = null;
            }
            else if (decoderStr.compareToIgnoreCase("jpeg") == 0) {

                stream = seekableStreamWrapper(istream, false);
                im = dec.decodeAsRenderedImage(page - 1);
                maxPage = dec.getNumPages();
                Raster raster = im.getData();
                if (raster.getNumBands() == 4) {
                    picture = PlanarImage.wrapRenderedImage(im);

                    this.convertYCCKtoCMYK();
                    colorModel = MODEL_CMYK;
                }
                else {
                    picture = PlanarImage.wrapRenderedImage(im);
                }
            }
            else {
                if ((decoderStr.compareToIgnoreCase("gif") == 0) || (decoderStr.compareToIgnoreCase("bmp") == 0)) {
                    im = dec.decodeAsRenderedImage(0);
                    picture = PlanarImage.wrapRenderedImage(im);
                    convertIndexedToRGBImage();
                }
                else if ((maxPage = dec.getNumPages()) >= page) {
                    im = dec.decodeAsRenderedImage(page - 1);
                    picture = PlanarImage.wrapRenderedImage(im);
                    if (picture.getColorModel() == null) {
                        createCMYKColorModel();
                        colorModel = MODEL_CMYK;
                    }
                }
                else {
                    if (maxPage > 0) {
                        im = dec.decodeAsRenderedImage(0);
                        picture = PlanarImage.wrapRenderedImage(im);
                        if (picture.getColorModel() == null) {
                            createCMYKColorModel();
                            colorModel = MODEL_CMYK;

                        }
                    }
                    else {
                        picture = null;
                    }
                }
            }
        }
        catch (Exception e) {
            aisTraceDebug(e.getMessage());
            try {
                aisTraceDebug("trying to read imput as JPEG");
                picture = PlanarImage.wrapRenderedImage(this.readJPEGImage(stream));
                return 0;
            }
            catch (IllegalArgumentException il) {
                // not a JPEG file : pas obligatoirement une erreur.
                aisTraceDebug("not a JPEG");
            }
            catch (Exception aa) {
                aisTraceInfo(aa.getMessage());
            }
            return -1;
        }
        finally {
            try {
                istream.close();
            }
            catch (IOException e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
            }
        }

        if (picture == null) {
            return -1;
        }
        else {
            Date d = new Date();
            date = d.getTime();
            return 0;
        }
    }

    public String[] getSupportedExtensions() {
        return ImageIO.getReaderFileSuffixes();
    }

    private int loadFromInputStreamIIO(InputStream istream, int page, String filename)
                                                                                       throws Exception {
        int result = -1;
        ImageInputStream iis = null;
        boolean eofException = false;
        PlanarImage TmpTiffImage = null;
        try {
            String ext = filename;
            Iterator<ImageReader> it = null;
            iis = ImageIO.createImageInputStream(istream);
            if (filename.lastIndexOf('.') >= 0) {
                ext = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
                it = ImageIO.getImageReadersBySuffix(ext);
            }
            if (it == null) {
                it = ImageIO.getImageReaders(iis);
            }
            if (it.hasNext()) {
                ImageReader r = it.next();
                r.setInput(iis,false);
                r.getMinIndex();
                RenderedImage im = null;
                try {
                    im =  r.read(page - 1);
                }
                catch (EOFException e) {
                    //fail when open some multitiff files whose the compression format are : CCITT Group 3/4 (FAX)
                    // and try to decode them using ImageCodec
                    if(ext.equalsIgnoreCase("tif") || ext.equalsIgnoreCase("tiff")){
                        SeekableStream stream = new MemoryCacheSeekableStream(istream);
                        TIFFDecodeParam param = null;
                        ImageDecoder decoder = ImageCodec.createImageDecoder("tiff", stream, param);
                        TmpTiffImage = new TiledImage(decoder.decodeAsRenderedImage(page - 1), true);
                        eofException = true;
                    }
                }
                decoderStr = r.getFormatName();
                maxPage = r.getNumImages(false);
                if (maxPage == -1) {
                    maxPage = r.getNumImages(true);
                }
                if(eofException){
                    picture = TmpTiffImage;
                }else{
                    picture = PlanarImage.wrapRenderedImage(im);
                }
                if (maxPage == -1) {
                    maxPage = 1;
                }

                result = 0;
            }
            else {
                // no reader for this format
                aisTraceDebug("no reader for extension : " + ext);
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
            throw e;
        }
        finally {
            iis.close();
            Cleaner.close(istream);
        }

        return result;
    }

    public void setSvgConfig(aisSvgConfig conf) {
        svgConfig = conf;
    }

    public aisSvgConfig getSvgConfig() {
        return svgConfig;
    }

    private ByteArrayInputStream buildSvgBufferFromInputStream(InputStream in) {
        byte[] b = new byte[4096];
        int byteRead = 0;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            while ((byteRead = in.read(b, 0, 4096)) != -1) {
                output.write(b, 0, byteRead);
            }

            output.close();
        }
        catch (Exception e) {
            aisTraceInfo(e.getMessage());
        }
        return new ByteArrayInputStream(output.toByteArray());

    }

    public int loadPicture(String url, int numPage) throws Exception {

        long start = System.currentTimeMillis();
        setPictureLocation(url);

        int retour;

        retour = -1;

        ESURI uri = URISolver.resolve(url, null);
        // String filename = uri.obtainHttpFile();
        String filename = uri.obtainFile();
        if (filename.indexOf(".svg") != -1) {
            // cas d'un fichier SVG
            InputStream insvg = uri.getStream();
            bufferSVG = buildSvgBufferFromInputStream(insvg);

            ByteArrayOutputStream b = new ByteArrayOutputStream();
            aisSvg docSVG = new aisSvg(getSvgConfig());
            if (getMimeTypeSVGConversion() == null) {
                setMimeTypeSVGConversion(MimeUtil.IMAGE_JPEG);
            }
            /*if (!getMimeTypeSVGConversion().equalsIgnoreCase(MimeUtil.APPLICATION_PDF) ){
                docSVG.setRatioForRaster(10);
            }*/
            docSVG.decodeAndTransformSVG(bufferSVG, b);

            insvg.close();

            byte[] buffer = b.toByteArray();
            if (!getMimeTypeSVGConversion().equalsIgnoreCase(MimeUtil.APPLICATION_PDF)) {
                try {
                    retour = loadFromInputStreamIIO(new ByteArrayInputStream(buffer),
                                                    numPage,
                                                    filename);
                }
                catch (Exception e) {
                    retour = -1;
                }
            }
            else {
                /// cas de la transformation PDF
                bufferSVG2PDF = new ByteArrayInputStream(buffer);
                retour = 0;
            }

        }
        else if (filename.endsWith(".jp2") || filename.endsWith(".jb2") || filename.endsWith(".jbg")) {
            retour = loadFromInputStreamIIO(uri.getStream(), numPage, filename);
        }
        else {
            if (this.pdfThumbnail) {
                if ((filename.indexOf(".pdf") != -1) || (filename.indexOf(".ai") != -1)) {
                    boolean btmpfile = uri.obtainFile().startsWith(TmpFile.getTempDirPath());
                    aisPdfReader pdf = new aisPdfReader(
                            btmpfile ? uri.obtainFile() : uri.obtainHttpFile());
                    picture = pdf.getPdfThumbnail(numPage, 1);
                    pdf.closePdfFile();
                    if (btmpfile) {
                        File tmpFile = new File(uri.obtainFile());
                        if (!tmpFile.delete()) {
                            TmpFile.dispose(tmpFile);
                            clsStaticData.tra.debug(tmpFile.toString() + " deleteOnExit");
                        }
                    }
                    retour = 0;

                }
                else {

                    retour = loadFromInputStreamIIO(uri.getStream(), numPage, filename);
                }
            }
            else {
                retour = loadFromInputStreamIIO(uri.getStream(), numPage, filename);
            }

        }

        long end = System.currentTimeMillis();
        this.jaiTimeExecute("LoadPicture", start, end);

        return retour;
    }

    public int loadPictureForApplet(String url, int numPage) throws Exception {

        long start = System.currentTimeMillis();

        setPictureLocation(url);

        int retour;

        retour = -1;

        String strTmpUrl;
        strTmpUrl = url.toLowerCase();

        if (strTmpUrl.startsWith("http")) {
            try {
                location = url;
                URL objUrl = new URL(url);
                retour = loadFromInputStream(objUrl.openStream(), numPage);
                System.out.println("LoadFromInputStream " + retour);

            }
            catch (Exception e) {
                this.aisTraceInfo("Can't open stream on " + url);
                retour = -1;
            }
        }

        /*if (retour != -1)
            this.getAisColorSpace();
        */
        long end = System.currentTimeMillis();
        this.jaiTimeExecute("LoadPicture", start, end);

        return retour;
    }

    /* (non-Javadoc)
     * @see es.cls.image.ais#loadPicture(int)
     */
    public int loadPicture(int numPage) throws Exception {

        if (location != null)
            return (loadPicture(location, numPage));
        return -1;
    }

    public boolean writePictureToFile(String path, String format) {
        aisTraceDebug("#################### JAI write picture to File");
        long start = System.currentTimeMillis();

        if (picture == null)
            return false;

        if (isValidOrientation) {
            if (orientation == 1)
                transform(ROTATE_270);
        }

        if (format.startsWith("image/")) {
            format = format.substring(6);
        }

        ParameterBlock pb = new ParameterBlock();
        pb.add(path);
        pb.add(format);
        pb.addSource(picture);

        if (format.equalsIgnoreCase("tiff")) {
            TIFFEncodeParam param = new TIFFEncodeParam();
            TIFFField[] f = new TIFFField[2];
            f[0] = new TIFFField(
                    TIFF_TAG_XRESOLUTION,
                    TIFFField.TIFF_RATIONAL,
                    1,
                    new long[][] { { this.getXDensity(), 1 }, { 0, 0 } });
            f[1] = new TIFFField(
                    TIFF_TAG_YRESOLUTION,
                    TIFFField.TIFF_RATIONAL,
                    1,
                    new long[][] { { this.getYDensity(), 1 }, { 0, 0 } });
            param.setExtraFields(f);
            switch (picture.getColorModel().getPixelSize()) {
            case 1:
                param.setCompression(TIFFEncodeParam.COMPRESSION_GROUP4);
                param.setWriteTiled(false);
                param.setTileSize(picture.getWidth(), picture.getHeight());
                pb.add(param);
                break;
            case 32:
                param.setCompression(TIFFEncodeParam.COMPRESSION_NONE);
                param.setWriteTiled(false);
                param.setTileSize(picture.getWidth(), picture.getHeight());
                pb.add(param);
                break;
            default:
                param.setCompression(TIFFEncodeParam.COMPRESSION_NONE);
                param.setWriteTiled(false);
                param.setTileSize(picture.getWidth(), picture.getHeight());
                pb.add(param);
                break;
            }
        }
        else {
            if (format.equalsIgnoreCase("jpeg")) {
                File f = new File(path);
                FileOutputStream out = null;
                try {
                    out = new FileOutputStream(f);
                    this.writeJPEGImage(out);
                }
                catch (IOException e) {
                    // clsStaticData.tra.info("Can't create file :" + path);
                    return false;
                }
                finally {
                    Cleaner.close(out);
                }

                long end = System.currentTimeMillis();
                this.jaiTimeExecute("writePictureToFile", start, end);

                return true;
            }
            else if (format.equalsIgnoreCase("png")) {
                PNGEncodeParam pngparam = PNGEncodeParam.getDefaultEncodeParam(picture.getAsBufferedImage());
                if (picture.getColorModel().getPixelSize() == 1)
                    pngparam.setBitDepth(1);
                else
                    pngparam.setBitDepth(8);

                pngparam.unsetTransparency();
                pngparam.unsetChromaticity();
                pngparam.unsetBackground();
                pb.add(pngparam);
            }
        }

        RenderedOp op = JAI.create("filestore", pb);
        if (op == null) {
            this.aisTraceInfo("Can't create file");
        }
        long end = System.currentTimeMillis();
        this.jaiTimeExecute("writePictureToFile", start, end);

        return true;
    }

    public boolean writePictureToStream(java.io.OutputStream stream1, String format) {
        aisTraceDebug("#################### JAI write picture to Stream");

        long start = System.currentTimeMillis();
        boolean retour = false;

        if (picture == null)
            return true;

        if (isValidOrientation) {
            if (orientation == 1)
                transform(ROTATE_270);
        }
        if (format.startsWith("image/")) {
            format = format.substring(6);
        }

        if ((picture.getColorModel().getPixelSize() != 1) && (!format.equalsIgnoreCase("tiff")) && (!format.equalsIgnoreCase("png"))) {
            format = "jpeg";
        }
        if (decoderStr != null) {
            if (decoderStr.equalsIgnoreCase("png") && format.equalsIgnoreCase("jpeg")) {
                format = "png";
                aisTraceWarning("PNG conversion to JPEG unavaible : returning PNG format");
            }
        }

        ImageEncoder dec = null;
        if (format.equalsIgnoreCase("tiff")) {
            TIFFEncodeParam param = new TIFFEncodeParam();
            TIFFField[] f = new TIFFField[2];
            f[0] = new TIFFField(
                    TIFF_TAG_XRESOLUTION,
                    TIFFField.TIFF_RATIONAL,
                    1,
                    new long[][] { { this.getXDensity(), 1 }, { 0, 0 } });
            f[1] = new TIFFField(
                    TIFF_TAG_YRESOLUTION,
                    TIFFField.TIFF_RATIONAL,
                    1,
                    new long[][] { { this.getYDensity(), 1 }, { 0, 0 } });

            param.setExtraFields(f);
            switch (picture.getColorModel().getPixelSize()) {
            case 1:
                param.setCompression(TIFFEncodeParam.COMPRESSION_GROUP4);
                param.setWriteTiled(false);
                param.setTileSize(picture.getWidth(), picture.getHeight());
                break;
            case 32:
                param.setCompression(TIFFEncodeParam.COMPRESSION_NONE);
                param.setWriteTiled(false);
                param.setTileSize(picture.getWidth(), picture.getHeight());
                break;
            default:
                param.setCompression(TIFFEncodeParam.COMPRESSION_NONE);
                param.setWriteTiled(false);
                param.setTileSize(picture.getWidth(), picture.getHeight());
                break;
            }
            dec = ImageCodec.createImageEncoder(format, stream1, param);

            try {

                dec.encode(picture.getData(), picture.getColorModel());

            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
                retour = false;
            }
        }
        else if (format.equalsIgnoreCase("png")) {
            PNGEncodeParam pngparam = PNGEncodeParam.getDefaultEncodeParam(picture.getAsBufferedImage());
            if (picture.getColorModel().getPixelSize() == 1)
                pngparam.setBitDepth(1);
            else
                pngparam.setBitDepth(8);

            pngparam.unsetTransparency();
            pngparam.unsetChromaticity();
            pngparam.unsetBackground();

            dec = ImageCodec.createImageEncoder(format, stream1, null);
            dec.setParam(pngparam);
            try {

                dec.encode(picture.getData(), picture.getColorModel());

            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
                retour = false;
            }
        }

        else {

            if (this.writeJPEGImage(stream1) != 0) {
                retour = false;
            }

        }

        long end = System.currentTimeMillis();
        this.jaiTimeExecute("writePictureToStream", start, end);

        return retour;
    }

    /* (non-Javadoc)
     * @see es.cls.ais.AISInterface#freeRotate(int)
     */
    public int freeRotate(int angle) {
        return freeRotate(angle, null);
    }

    /**
     * @param angl
     * @param bgColor
     * @return 0 if picture rotated, -1 if not
     */
    public int freeRotate(int angl, Color bgColor) {

        int retour = -1;

        switch (angl) {
        case 90:
            retour = PlannarConfiguration(5);
            break;
        case 180:
            retour = PlannarConfiguration(6);
            break;
        case 270:
            retour = PlannarConfiguration(7);
            break;
        default:
            float angle = angl;
            Interpolation interp = null;
            ParameterBlock pb = new ParameterBlock();
            pb.addSource(picture);
            pb.add(0.0F);
            pb.add(0.0F);

            pb.add((float) (angle * (Math.PI / 180.0F)));

            interp = Interpolation.getInstance(Interpolation.INTERP_BILINEAR);

            pb.add(interp);
            if (bgColor != null) {
                double[] background = { bgColor.getRed(), bgColor.getGreen(), bgColor.getBlue() };
                pb.add(background);
            }

            picture = JAI.create("Rotate", pb, null);

            // to set the location of the rotate picture into center
            if (picture != null) {
                BufferedImage buffer = picture.getAsBufferedImage();
                picture = PlanarImage.wrapRenderedImage(buffer);
            }
            if (picture == null)
                retour = -1;
            else
                retour = 0;
            break;
        }
        return retour;
    }

    public int PlannarConfiguration(int type) {

        EnumeratedParameter[] transposeTypes = { null, TransposeDescriptor.FLIP_VERTICAL,
                                                 TransposeDescriptor.FLIP_HORIZONTAL,
                                                 TransposeDescriptor.FLIP_DIAGONAL,
                                                 TransposeDescriptor.FLIP_ANTIDIAGONAL,
                                                 TransposeDescriptor.ROTATE_90,
                                                 TransposeDescriptor.ROTATE_180,
                                                 TransposeDescriptor.ROTATE_270 };

        if (picture == null)
            return -1;
        if (type != 0) {
            ParameterBlock pb = new ParameterBlock();
            pb.addSource(picture);
            pb.add(transposeTypes[type]);

            picture = JAI.create("transpose", pb, null);
        }

        return 0;
    }

    private int jaiInvert() {

        if (picture == null)
            return -1;
        ParameterBlock pb = new ParameterBlock();
        pb.addSource(picture);
        picture = JAI.create("invert", pb, null);

        if (picture == null)
            return -1;

        return 0;

    }

    private final byte clamp(int v) {
        if (v > 255) {
            return (byte) 255;
        }
        else if (v < 0) {
            return (byte) 0;
        }
        else {
            return (byte) v;
        }
    }

    private int jaiBrightness(int value) {
        int retour;
        retour = -1;
        if (picture == null)
            retour = -1;
        else {
            if (value > 255)
                value = 0;
            else if (value < -255)
                value = 0;
            byte[][] lut;
            lut = new byte[3][256];
            for (int i = 0; i < 256; i++) {
                lut[0][i] = (byte) (i);
                lut[1][i] = (byte) (i);
                lut[2][i] = (byte) (i);
            }
            byte[][] newlut;
            newlut = new byte[3][256];
            for (int i = 0; i < 256; i++) {
                int red = lut[0][i] & 0xFF;
                int green = lut[1][i] & 0xFF;
                int blue = lut[2][i] & 0xFF;
                newlut[0][i] = clamp(red + value);
                newlut[1][i] = clamp(green + value);
                newlut[2][i] = clamp(blue + value);
            }

            LookupTableJAI lookup = new LookupTableJAI(newlut);
            ParameterBlock pb = new ParameterBlock();
            pb.addSource(picture);
            pb.add(lookup);
            picture = JAI.create("lookup", pb, null);

        }

        return retour;

    }

    public int brightness(int value) {
        return (jaiBrightness(value));
    }

    private int jaiRGB() {
        if (picture == null)
            return -1;
        if ((picture.getColorModel().getNumComponents() == 4) || (picture.getColorModel().getPixelSize() == 32)) {

            if (colorModel == MODEL_CMYK && (this.decoderStr.equalsIgnoreCase("jpeg")) && (mimeType.equalsIgnoreCase(MimeUtil.IMAGE_TIFF))) {
                this.jaiInvert();
                this.convertCMYK2SRGBA();
            }
            else if (colorModel == MODEL_CMYK && (this.decoderStr.equalsIgnoreCase("jpeg")) && (mimeType.equalsIgnoreCase(MimeUtil.IMAGE_JPEG))) {
                this.jaiInvert();
                this.convertCMYK2SRGBA();
            }
            else if (colorModel == MODEL_CMYK && (this.decoderStr.equalsIgnoreCase("jpeg")) && (mimeType.equalsIgnoreCase(MimeUtil.IMAGE_JPEG))) {
                this.jaiInvert();
                this.convertCMYK2SRGBA();
            }
            else {
                this.convertCMYK2SRGBA();
            }
            this.convertCMYK2SRGBA();
        }
        else {
            if ((picture.getColorModel().getNumComponents() != 3)) {
                ParameterBlock pb = new ParameterBlock();
                ColorModel cm = new ComponentColorModel(
                        ColorSpace.getInstance(ColorSpace.CS_sRGB),
                        new int[] { 24, 24, 24 },
                        false,
                        false,
                        Transparency.OPAQUE,
                        DataBuffer.TYPE_BYTE);

                pb.addSource(picture).add(cm);

                picture = JAI.create("ColorConvert", pb, null);
            }
        }

        this.getAisColorSpace();
        return 0;
    }

    private int convertCMYK2SRGBA() {
        int retour = -1;

        try {
            ICC_Profile profile;
            profile = ICC_Profile.getInstance(this.getAisICCProfilePath() + this.getAisICCProfile(AISInterface.TYPE_ICC_RGB));
            ICC_ColorSpace rgbIcp = new ICC_ColorSpace(profile);

            ColorModel rgbCm = RasterFactory.createComponentColorModel(picture.getSampleModel().getDataType(),
                                                                       rgbIcp,
                                                                       false,
                                                                       true, // no alpha
                                                                       Transparency.OPAQUE);

            int numBands = rgbCm.getNumComponents();

            // Set up the band offsets for the Sample Model.
            int[] bandOffsets = new int[numBands];
            for (int i = 0; i < numBands; i++) {
                bandOffsets[i] = numBands - 1 - i;
            }
            // Create pixel and scanline strides.
            int pixelStride = numBands;
            int scanlineStride = numBands * picture.getWidth();
            // Create the sample model.
            java.awt.image.SampleModel sm = new java.awt.image.PixelInterleavedSampleModel(
                    DataBuffer.TYPE_BYTE,
                    picture.getWidth(),
                    picture.getHeight(),
                    pixelStride,
                    scanlineStride,
                    bandOffsets);
            ImageLayout rgbIl = new ImageLayout();
            rgbIl.setTileWidth(picture.getWidth());
            rgbIl.setTileHeight(picture.getHeight());
            rgbIl.setColorModel(rgbCm);
            rgbIl.setSampleModel(sm);
            // Create RenderingHints for the ImageLayout.

            rgbIl.setSampleModel(rgbCm.createCompatibleSampleModel(picture.getWidth(),
                                                                   picture.getHeight()));
            RenderingHints rgbHints = new RenderingHints(JAI.KEY_IMAGE_LAYOUT, rgbIl);
            ParameterBlockJAI pb = new ParameterBlockJAI("colorconvert");
            pb.addSource(picture);
            pb.setParameter("colormodel", rgbCm);
            picture = JAI.create("colorconvert", pb, rgbHints);
            retour = 0;
        }
        catch (Exception e) {
            aisTraceInfo(e.getMessage());
            // return -1;
            retour = -1;
        }

        return retour;
    }

    private int jaiCMYK() {

        ColorModel rgbcm = picture.getColorModel();

        if ((rgbcm.getNumComponents() == 4) && (rgbcm.getPixelSize() == 32)) {
            if (colorModel == MODEL_CMYK && (this.decoderStr.equalsIgnoreCase("tiff")) && (mimeType.equalsIgnoreCase(MimeUtil.IMAGE_JPEG))) {
                this.jaiInvert();
            }
            else if (colorModel == MODEL_CMYK && (this.decoderStr.equalsIgnoreCase("jpeg")) && (mimeType.equalsIgnoreCase(MimeUtil.IMAGE_TIFF))) {
                this.jaiInvert();
            }
            else if (colorModel == MODEL_CMYK && (this.decoderStr.equalsIgnoreCase("jpeg")) && (mimeType.equalsIgnoreCase(MimeUtil.IMAGE_JPEG))) {
                // this.jaiInvert();
            }

            return 0;
        }

        ICC_Profile profile;
        try {
            profile = ICC_Profile.getInstance(this.getAisICCProfilePath() + this.getAisICCProfile(AISInterface.TYPE_ICC_CMYK));

        }
        catch (IOException e) {
            // clsStaticData.tra.debug(e.getMessage());
            aisTraceInfo("can't open ICCprofile  : " + this.getAisICCProfilePath() + this.getAisICCProfile(AISInterface.TYPE_ICC_CMYK));
            return -1;
        }
        ICC_ColorSpace icp = new ICC_ColorSpace(profile);
        // ColorConvert rgbImage to CMYK

        ColorConvertOp rgbToCmyk = new ColorConvertOp(rgbcm.getColorSpace(), icp, null);

        // Create a ColorModel for destination CMYK image
        ColorModel cmykModel = new ComponentColorModel(
                icp,
                new int[] { 8, 8, 8, 8 }, // 8 bits for each C, M, Y, K
                false,
                true, // No alpha FRBFRB
                Transparency.BITMASK,
                DataBuffer.TYPE_BYTE);
        WritableRaster cmykRaster = cmykModel.createCompatibleWritableRaster(picture.getWidth(),
                                                                             picture.getHeight());

        // Convert to CMYK now
        rgbToCmyk.filter(picture.getData(), cmykRaster);

        byte[] swap = new byte[256];
        if ((colorModel == MODEL_RGB) && (this.decoderStr.equalsIgnoreCase("jpeg")) && (mimeType.equalsIgnoreCase(MimeUtil.IMAGE_TIFF))) {
            for (int i = 0; i < swap.length; i++) {
                swap[i] = (byte) (i);
            }
        }
        else if ((colorModel == MODEL_RGB) && (this.decoderStr.equalsIgnoreCase("jpeg")) && (mimeType.equalsIgnoreCase(MimeUtil.IMAGE_JPEG))) {
            for (int i = 0; i < swap.length; i++) {
                swap[i] = (byte) (255 - i);
            }
        }
        else if ((colorModel == MODEL_RGB) && (this.decoderStr.equalsIgnoreCase("tiff")) && (mimeType.equalsIgnoreCase(MimeUtil.IMAGE_JPEG))) {
            for (int i = 0; i < swap.length; i++) {
                swap[i] = (byte) (255 - i);
            }
        }
        else if ((colorModel == MODEL_RGB) && (this.decoderStr.equalsIgnoreCase("tiff")) && (mimeType.equalsIgnoreCase(MimeUtil.IMAGE_TIFF))) {
            for (int i = 0; i < swap.length; i++) {
                swap[i] = (byte) (i);
            }
        }
        else {
            for (int i = 0; i < swap.length; i++) {
                swap[i] = (byte) (i);
            }
        }

        BufferedImage cmyKimg = picture.getAsBufferedImage(null, null);
        LookupTable lookup = new java.awt.image.ByteLookupTable(
                0,
                new byte[][] { swap, swap, swap, swap });
        LookupOp luop = new LookupOp(lookup, null);
        cmykRaster = luop.filter(cmykRaster, cmykRaster.createCompatibleWritableRaster());

        ParameterBlockJAI pb = new ParameterBlockJAI("format");
        pb.addSource(picture);

        ImageLayout layout = new ImageLayout();
        layout.setTileWidth(picture.getWidth());
        layout.setTileHeight(picture.getHeight());
        layout.setColorModel(cmykModel);
        SampleModel sm = cmykModel.createCompatibleSampleModel(picture.getWidth(),
                                                               picture.getHeight());
        layout.setSampleModel(sm);
        // Create RenderingHints for the ImageLayout.
        RenderingHints rh = new RenderingHints(JAI.KEY_IMAGE_LAYOUT, layout);

        pb.setParameter("datatype", sm.getDataType());

        picture = JAI.create("format", pb, rh);
        this.getAisColorSpace();

        cmyKimg = new BufferedImage(cmykModel, cmykRaster, true, null);

        picture = PlanarImage.wrapRenderedImage(cmyKimg);

        this.getAisColorSpace();

        if (picture != null)
            return 0;
        else
            return -1;

    }

    /*  private int  convertYCCKtoRGB()
        {
            int retour = -1;
                  double[][] matrix = {
                          { -1.0D,  0.0D,  0.0D, 1.0D, 0.0D },
                          {  0.0D, -1.0D,  0.0D, 1.0D, 0.0D },
                          {  0.0D,  0.0D, -1.0D, 1.0D, 0.0D },
                  };
    
                  // Step 1: 4-band nach 3-band
                  ParameterBlock pb = new ParameterBlock();
                  pb.addSource(picture);
                  pb.add(matrix);
                 // Perform the band combine operation.
                  picture = JAI.create("bandcombine", pb, null);
    
                  retour = 0;
                  return retour;
         } // confertYCCKtoRGB
    */

    private int convertYCCKtoCMYK() {
        double[][] matrix = { { -1.0D, -0.0D, 0.0D, 1.0D, -0.0D },
                              { -0.0D, -1.0D, 0.0D, 1.0D, -0.0D },
                              { -0.0D, -0.0D, -1.0D, 1.0D, -0.0D },
                              { -0.0D, -0.0D, -0.0D, 1.0D, -0.0D }, };

        ParameterBlock pb = new ParameterBlock();
        pb.addSource(picture);
        pb.add(matrix);
        // Perform the band combine operation.
        picture = JAI.create("bandcombine", pb, null);
        this.createCMYKColorModel();

        return 0;
    } // confertYCCKtoCMYK

    private int jaiGrayLevel() {
        int retour = 0;
        if (picture == null)
            return -1;

        long start = System.currentTimeMillis();

        BufferedImage imagedst = new BufferedImage(
                picture.getWidth(),
                picture.getHeight(),
                BufferedImage.TYPE_BYTE_GRAY);
        ColorSpace cs = ColorSpace.getInstance(ColorSpace.CS_GRAY);
        ColorConvertOp op = new ColorConvertOp(cs, null);
        imagedst = op.filter(picture.getAsBufferedImage(), imagedst);

        picture = PlanarImage.wrapRenderedImage(imagedst);

        long end = System.currentTimeMillis();

        jaiTimeExecute("jaiGrayLevel", start, end);
        if (picture == null)
            retour = -1;

        return retour;

    }

    /* (non-Javadoc)
     * @see es.cls.image.ais#transform(int)
     */
    public int transform(int mode) {

        int retour = -1;

        switch (mode) {
        case ROTATE_90:
            retour = PlannarConfiguration(5);
            break;
        case ROTATE_180:
            retour = PlannarConfiguration(6);
            break;
        case ROTATE_270:
            retour = PlannarConfiguration(7);
            break;
        case FLIP_HORIZONTAL:
            retour = PlannarConfiguration(1);
            break;
        case FLIP_VERTICAL:
            retour = PlannarConfiguration(2);
            break;
        case INVERT:
            retour = jaiInvert();
            break;
        case GRAY_LEVEL:
            retour = jaiGrayLevel();
            break;
        case CMYK:
            retour = jaiCMYK();
            break;
        case RGB:
            retour = jaiRGB();
            break;

        }
        return retour;

    }

    /* (non-Javadoc)
     * @see es.cls.image.ais#getWidth()
     */
    public int getWidth() {

        if (picture == null)
            return -1;
        return picture.getWidth();
    }

    /* (non-Javadoc)
     * @see es.cls.image.ais#getHeight()
     */

    public int getHeight() {

        if (picture == null)
            return -1;
        return picture.getHeight();
    }

    private int dividePicture(float percent) {
        if (picture == null)
            return -1;
        if (percent == 100)
            return 0;
        picture = divideAndGetPicture(percent, null);
        if (picture == null)
            return -1;
        return 0;
    }

    private PlanarImage divideAndGetPicture(float percent, PlanarImage parPic) {
        if (picture == null || percent == 100)
            return picture;
        ColorModel c = picture.getColorModel();

        float xscale = (percent / 100F);
        float yscale = (percent / 100F);
        Interpolation interp = null;

        ParameterBlock pb = new ParameterBlock();
        if (parPic == null) {
            pb.addSource(picture);
        }
        else {
            pb.addSource(parPic);
        }
        pb.add(xscale);
        pb.add(yscale);
        pb.add(0.0F);
        pb.add(0.0F);
        RenderingHints hints = null;
        if (c.getPixelSize() != 1) {
            interp = Interpolation.getInstance(Interpolation.INTERP_BILINEAR);
            hints = new RenderingHints(
                    JAI.KEY_BORDER_EXTENDER,
                    BorderExtender.createInstance(BorderExtender.BORDER_ZERO));
            hints.put(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            hints.put(RenderingHints.KEY_INTERPOLATION,
                      RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            hints.put(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        }
        pb.add(interp);
        PlanarImage pic = JAI.create(TAG_SCALE, pb, hints);
        return pic;
    }

    /* (non-Javadoc)
     * @see es.cls.image.ais#scalePicture(int)
     */

    public int scalePicture(float percent) {
        long start = System.currentTimeMillis();
        int retour = -1;
        int maxSize = 0;
        long end = 0;
        if (picture.getWidth() > picture.getHeight()) {
            maxSize = picture.getWidth();
        }
        else {
            maxSize = picture.getHeight();
        }

        maxSize = (int) ((maxSize * percent) / 100);

        if (maxSize * 2 < (Math.max(picture.getWidth(), picture.getHeight())) - 1) {
            int compt = 0;
            while ((Math.max(picture.getWidth(), picture.getHeight())) - 1 > maxSize * 2) {
                dividePicture(50);
                compt++;
                if (compt == 1)
                    if (picture.getColorModel().getPixelSize() == 1) {
                        if (getMaxAutoGray() >= percent)
                            this.jaiGrayLevel();
                    }
            }

            retour = adjustPictureInPixel(maxSize);

        }
        else {
            if (picture.getColorModel().getPixelSize() == 1) {
                if (getMaxAutoGray() >= percent)
                    this.jaiGrayLevel();
            }
            retour = dividePicture(percent);
        }
        end = System.currentTimeMillis();
        this.jaiTimeExecute("scalePicture", start, end);
        return retour;
    }

    private int adjustPictureInPixel(int maxWidth) {

        if (picture == null)
            return -1;

        ColorModel c = picture.getColorModel();

        int height = picture.getHeight();
        int width = picture.getWidth();
        float ratio = 0.0F;

        if (height > width) {
            ratio = ((float) maxWidth / (float) height);
        }
        else {
            ratio = ((float) maxWidth / (float) width);
        }

        if (ratio == 1F)
            return 0;

        float xscale = ratio;
        float yscale = ratio;
        Interpolation interp = null;

        ParameterBlock pb = new ParameterBlock();
        pb.addSource(picture);
        pb.add(xscale);
        pb.add(yscale);
        pb.add(0.0F);
        pb.add(0.0F);
        RenderingHints hints = null;
        if (c.getPixelSize() != 1) {
            interp = Interpolation.getInstance(Interpolation.INTERP_BILINEAR);

            hints = new RenderingHints(
                    JAI.KEY_BORDER_EXTENDER,
                    BorderExtender.createInstance(BorderExtender.BORDER_ZERO));
            hints.put(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            hints.put(RenderingHints.KEY_INTERPOLATION,
                      RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            hints.put(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        }
        pb.add(interp);

        picture = JAI.create(TAG_SCALE, pb, hints);

        return 0;

    }

    /* (non-Javadoc)
     * @see es.cls.image.ais#resizePicture(int)
     */
    public int resizePicture(int maxWidth) {

        long start = System.currentTimeMillis();
        long end = 0;
        if (picture == null)
            return -1;

        int height = picture.getHeight();
        int width = picture.getWidth();
        float ratio = 0.0F;
        int retour = 0;

        if (height > width) {
            ratio = ((float) maxWidth / (float) height);
            int compt = 0;
            while (picture.getHeight() > maxWidth * 2) {
                this.dividePicture(50);
                compt++;
                if (compt == 1)
                    if (picture.getColorModel().getPixelSize() == 1) {
                        if (getMaxAutoGray() >= (ratio * 100.0))
                            this.jaiGrayLevel();
                    }
            }
            retour = this.adjustPictureInPixel(maxWidth);
        }
        else {
            ratio = ((float) maxWidth / (float) width);
            int compt = 0;
            while (picture.getWidth() > maxWidth * 2) {
                this.dividePicture(50);
                compt++;
                if (compt == 1)
                    if (picture.getColorModel().getPixelSize() == 1) {
                        if (getMaxAutoGray() >= (ratio * 100.0))
                            this.jaiGrayLevel();
                    }
            }
            retour = this.adjustPictureInPixel(maxWidth);

        }
        end = System.currentTimeMillis();
        this.jaiTimeExecute("ResizePicture", start, end);
        return retour;

    }

    /*
     * (non-Javadoc)
     *
     * @see es.cls.ais.AISInterface#resize(int)
     */
    public AISInterface resize(int maxWidth) {
        int maxSize = 0;

        if (picture.getWidth() > picture.getHeight()) {
            maxSize = picture.getWidth();
        }
        else {
            maxSize = picture.getHeight();
        }
        PlanarImage pic = null;
        while (maxWidth * 2 < maxSize - 1) {
            pic = divideAndGetPicture(50, pic);
            maxSize = maxSize / 2;
        }

        pic = resizeAndGetPicture(maxWidth, pic);
        aisJai ais2 = new aisJai();
        ais2.setPicture(pic);
        return ais2;
    }

    /*
     * (non-Javadoc)
     *
     * @see es.cls.ais.AISInterface#setPicture()
     */
    public void setPicture(Object pic) {
        picture = (PlanarImage) pic;
    }

    private PlanarImage resizeAndGetPicture(int maxWidth, PlanarImage parPic) {
        ColorModel c = picture.getColorModel();

        int height = picture.getHeight();
        int width = picture.getWidth();
        if (parPic != null) {
            height = parPic.getHeight();
            width = parPic.getWidth();
        }
        float ratio = 0.0F;

        if (height > width) {
            ratio = ((float) maxWidth / (float) height);
        }
        else {
            ratio = ((float) maxWidth / (float) width);
        }

        if (ratio == 1F)
            return picture;

        float xscale = ratio;
        float yscale = ratio;
        Interpolation interp = null;

        ParameterBlock pb = new ParameterBlock();
        if (parPic == null) {
            pb.addSource(picture);
        }
        else {
            pb.addSource(parPic);
        }
        pb.add(xscale);
        pb.add(yscale);
        pb.add(0.0F);
        pb.add(0.0F);

        if (c.getPixelSize() != 1) {
            interp = Interpolation.getInstance(Interpolation.INTERP_NEAREST);
        }
        pb.add(interp);
        PlanarImage pic = JAI.create(TAG_SCALE, pb, null);
        return pic;
    }

    /* (non-Javadoc)
     * @see es.cls.image.ais#getPage(int)
     */
    public int getPage(int pageNumber) {
        try {
            loadPicture(pageNumber);
        }
        catch (Exception e) {
            aisTraceInfo(e.getMessage());
            return -1;
        }
        if (picture == null)
            return -1;
        return 0;
    }

    /* (non-Javadoc)
     * @see es.cls.image.ais#getMaxPage(java.lang.String)
     */
    public int getMaxPage() {
        if (picture == null)
            return (-1);

        return maxPage;

    }

    /* (non-Javadoc)
     * @see es.cls.image.ais#getColorModel(java.lang.String)
     */
    public int getPixelSize() {

        if (picture != null)
            return (picture.getColorModel().getPixelSize());
        else
            return -1;
    }

    /* (non-Javadoc)
     * @see es.cls.image.ais#getFormat(java.lang.String)
     */
    public String getFormat() {

        return decoderStr;
    }

    private void getAisColorSpace() {
        if (picture == null)
            colorModelStr = null;
        else {
            ColorModel colorModel = picture.getColorModel();
            if (colorModel != null) {
                switch (colorModel.getNumComponents()) {
                case 3:
                    colorModelStr = "RGB";
                    break;
                case 4:
                    colorModelStr = "CMYK";
                    break;
                case 1:
                    colorModelStr = "INDEXE";
                    break;
                default:
                    colorModelStr = "Unkown";
                    break;
                }

            }
            else {
                aisTraceInfo("Can't get color model for the current picture");
            }
        }
    }

    public String getColorSpace() {

        this.getAisColorSpace();

        return colorModelStr;
    }

    public long getDateLoad() {
        return date;
    }

    public int addMaskListToPicture(maskRgnList list, Color color) {
        int retour = -1;
        if (picture != null) {
            for (int i = 0; i < list.getVector().size(); i++) {
                maskRgn mask = list.getVector().get(i);
                Rectangle r = mask.getMaskRgn();

                if (mask.getTypeZone() == maskRgn.TYPE_HIGHLIGHTMASK) {
                    addHighLightToPicture(r.x, r.y, r.width, r.height, mask.getColorRgn());
                }
                else if (mask.getTypeZone() == maskRgn.TYPE_MASK) {
                    addMaskToPicture(r.x, r.y, r.width, r.height, color);
                }
            }
            retour = 0;
        }
        return retour;
    }

    public int addLineToPicture(int x1, int y1, int x2, int y2, Color color, int lineWidth) {

        int retour = -1;
        if (picture != null) {
            BufferedImage buffer = picture.getAsBufferedImage();
            Graphics graphics = buffer.getGraphics();
            graphics.setColor(color);

            graphics.setPaintMode();

            Graphics2D g2D = null;

            if (graphics instanceof Graphics2D) {
                g2D = (Graphics2D) graphics;
                g2D.setStroke(new BasicStroke(lineWidth));
            }
            graphics.drawLine(x1, y1, x2, y2);
            if (g2D != null) {
                g2D.setStroke(new BasicStroke());
            }

            picture = PlanarImage.wrapRenderedImage(buffer);
            retour = 0;
        }

        return retour;
    }

    public int addHighLightToPicture(int left, int top, int width, int height, Color color) {
        int retour = -1;
        if (picture != null) {
            // there is highlight ==> need to convert to gray level
            if (picture.getColorModel().getPixelSize() == 1) {
                transform(AISInterface.GRAY_LEVEL);
            }

            BufferedImage buffer = picture.getAsBufferedImage();
            Graphics graphics = buffer.getGraphics();
            graphics.setPaintMode();
            graphics.setColor(color);

            Graphics2D g2D = null;
            if (graphics instanceof Graphics2D) {
                g2D = (Graphics2D) graphics;
                // mask
                g2D.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
                g2D.fillRect(left, top, width, height);
            }
            else {
                graphics.fillRect(left, top, width, height);
            }
            picture = PlanarImage.wrapRenderedImage(buffer);
            retour = 0;
        }
        return retour;
    }

    public int addMaskToPicture(int left, int top, int width, int height, Color color) {
        int retour = -1;
        if (picture != null) {
            BufferedImage buffer = picture.getAsBufferedImage();
            Graphics graphics = buffer.getGraphics();
            graphics.setColor(color);

            graphics.setPaintMode();
            graphics.fillRect(left, top, width, height);
            graphics.drawRect(left, top, width, height);
            picture = PlanarImage.wrapRenderedImage(buffer);
            retour = 0;
        }

        return retour;
    }

    public int addTextToPicture(String text, Point p, Font font) {
        return addTextToPicture(text, p, font, null);
    }

    public int addTextToPicture(String text, Point p, Font font, Color color) {
        int retour = -1;
        if (picture != null) {

            BufferedImage buffer = picture.getAsBufferedImage();
            Graphics2D graphics = buffer.createGraphics();
            graphics.setFont(font);
            if (color != null) {
                graphics.setColor(color);
            }
            else {
                graphics.setColor(Color.BLACK);
                graphics.setXORMode(new Color(255, 255, 255));
            }
            graphics.drawString(text, p.x, p.y);
            graphics.setPaintMode();
            picture = PlanarImage.wrapRenderedImage(buffer);
            retour = 0;
        }

        return retour;
    }

    public int writeCopyright(String copyright, String fontName, int fontSize) {
        int retour = -1;
        if (picture != null) {
            BufferedImage buffer = picture.getAsBufferedImage();

            Graphics graphics = buffer.getGraphics();
            graphics.setFont(new Font(fontName, Font.BOLD, fontSize));
            graphics.setColor(Color.darkGray);

            int decalwith = picture.getWidth() / 4;
            int decalheigth = picture.getHeight() / 4;
            int posx = 15;
            int posy = 15;
            int tmpdecal = 0;
            boolean switchColor = true;
            while (posy < picture.getHeight()) {
                if (switchColor) {
                    graphics.setColor(Color.darkGray);
                    switchColor = false;
                }
                else {
                    graphics.setColor(Color.lightGray);
                    switchColor = true;
                }

                graphics.drawString(copyright, posx, posy + (tmpdecal * 100));
                posx += decalwith;
                tmpdecal++;
                if (posx > picture.getWidth()) {
                    posx = 15;
                    posy += decalheigth;
                    tmpdecal = 0;

                }

            }
            // OutputStream imageStream=null;
            String tmpFile = System.getProperty("java.io.tmpdir", "") + this.toString() + ".tmp";
            ParameterBlock pb = new ParameterBlock();
            pb.add(tmpFile);
            if (picture.getColorModel().getColorSpace().getType() == ColorSpace.TYPE_RGB) {
                pb.add("jpeg");
            }
            else {
                pb.add("png");
            }
            pb.addSource(buffer);

            picture = JAI.create("filestore", pb);
            File file = new File(tmpFile);
            if (file.exists() && file.isFile())
                file.delete();

        }
        return retour;
    }

    public int cropPicture(int top, int left, int width, int height) {
        if (picture == null)
            return -1;

        if (height > picture.getHeight())
            return -1;
        if (width > picture.getWidth())
            return -1;

        ParameterBlock params = new ParameterBlock();
        params.addSource(picture);
        params.add((float) top); // x origin
        params.add((float) left); // y origin
        params.add((float) (width)); // width
        params.add((float) (height)); // height
        picture = JAI.create("crop", params);
        if (picture == null)
            return -1;
        return 0;
    }

    public void setAisICCProfilePath(String path) {
        iccProfilePath = path;
    }

    public String getAisICCProfilePath() {
        return iccProfilePath;
    }

    public void setAisICCProfile(String aisICCProfile, int type) {

        switch (type) {
        case AISInterface.TYPE_ICC_RGB:
            iccProfileRGB = new String(aisICCProfile);
            break;
        case AISInterface.TYPE_ICC_CMYK:
            iccProfileCMYK = new String(aisICCProfile);
            break;
        }
    }

    public String getAisICCProfile(int type) {
        String strICC;
        strICC = null;
        switch (type) {
        case AISInterface.TYPE_ICC_RGB:
            strICC = new String(iccProfileRGB);
            break;
        case AISInterface.TYPE_ICC_CMYK:
            strICC = new String(iccProfileCMYK);
            break;
        }
        return strICC;
    }

    public boolean isAisICCProfileDefine(int type) {
        boolean retour = false;
        switch (type) {
        case AISInterface.TYPE_ICC_RGB:
            if ((iccProfileRGB.length() > 0) && (iccProfilePath.length() > 0))
                retour = true;
            break;
        case AISInterface.TYPE_ICC_CMYK:
            if ((iccProfileCMYK.length() > 0) && (iccProfilePath.length() > 0))
                retour = true;
            break;
        }
        return retour;

    }

    public String getURILocation() {
        return location;
    }

    public void setJPEGQuality(float quality) {
        jpegQuality = quality;
    }

    public void setXDensity(int density) {
        xdensity = density;

    }

    public void setYDensity(int density) {
        ydensity = density;

    }

    public float getJPEGQuality() {
        return jpegQuality;
    }

    public int getXDensity() {
        return xdensity;
    }

    public int getYDensity() {
        return ydensity;
    }

    public void dispose() {
        if (picture != null) {
            picture.dispose();
            picture = null;
        }
        close();
    }

    public BufferedImage getAsBufferedImage() {

        BufferedImage buffer = null;

        if (picture != null) {
            buffer = picture.getAsBufferedImage();
        }
        return buffer;
    }

    public int scaleXY(int newWidth, int newHeight) {

        long start = System.currentTimeMillis();
        long end = 0;
        int retour = -1;
        if (picture == null)
            return retour;

        int height = picture.getHeight();
        int width = picture.getWidth();
        float ratioX = 0.0F;
        float ratioY = 0.0F;

        if ((newWidth == 0) && (newHeight == 0)) {
            return 0;
        }
        if (newWidth == 0) {
            ratioY = ((float) newHeight / (float) height);
            ratioX = ratioY;
        }
        else if (newHeight == 0) {
            ratioX = ((float) newWidth / (float) width);
            ratioY = ratioX;
        }
        else {
            ratioX = ((float) newWidth / (float) width);
            ratioY = ((float) newHeight / (float) height);
        }

        if ((ratioX == 1F) && (ratioY == 1F))
            return 0;

        float xscale = ratioX;
        float yscale = ratioY;
        Interpolation interp = null;

        ParameterBlock pb = new ParameterBlock();
        pb.addSource(picture);
        pb.add(xscale);
        pb.add(yscale);
        pb.add(0.0F);
        pb.add(0.0F);
        RenderingHints hints = null;
        if (picture.getColorModel().getPixelSize() != 1) {
            interp = Interpolation.getInstance(Interpolation.INTERP_BILINEAR);
            hints = new RenderingHints(null);
            hints.put(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            hints.put(RenderingHints.KEY_INTERPOLATION,
                      RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            hints.put(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        }
        pb.add(interp);

        picture = JAI.create(TAG_SCALE, pb, hints);

        end = System.currentTimeMillis();
        this.jaiTimeExecute("scaleXY", start, end);
        return retour;
    }

    public void close() {
        // clsStaticData.tra.debug("closing file...");
        if (stream != null) {
            try {
                stream.close();
            }
            catch (IOException e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
            }
            stream = null;
        }
    }

    ////////////////////////////////////////////////////////////////////////
    public static void main(String[] args) throws Exception {
        String TAG_URI_JPEG_CMJN = "D:/tmp/cartier/JPEG_CMJN.jpg";
        String TAG_URL_DIR_CARTIER_380 = "D:/tmp/cartier/380/";
        String TAG_URI_JPEG_RVB = "D:/tmp/cartier/JPEG_RVB.jpg";
        String TAG_URI_TIFF_RVB = "D:/tmp/cartier/TIFF_RVB.tif";

        aisJai test = new aisJai();
        test.setAisICCProfilePath("D:/dev/workspace/es_370/apps/ais/conf/ICCProfile/");
        test.setAisICCProfile("ColorMatchRGB.icc", AISInterface.TYPE_ICC_RGB);
        test.setAisICCProfile("EuroscaleCoated.icc", AISInterface.TYPE_ICC_CMYK);

        test.setMimeTypeSVGConversion(MimeUtil.IMAGE_TIFF);
        test.loadFromFile(TAG_URI_JPEG_CMJN, 1);
        test.transform(AISInterface.CMYK);
        test.writePictureToFile(TAG_URL_DIR_CARTIER_380 + "JPEG_CMJN-TIFF_CMYK.tif", MimeUtil.IMAGE_TIFF);

        test.setMimeTypeSVGConversion(MimeUtil.IMAGE_JPEG);
        test.loadFromFile(TAG_URI_JPEG_CMJN, 1);
        test.transform(AISInterface.CMYK);
        test.writePictureToFile(TAG_URL_DIR_CARTIER_380 + "JPEG_CMJN-JPEG_CMYK.jpg", MimeUtil.IMAGE_JPEG);

        test.setMimeTypeSVGConversion(MimeUtil.IMAGE_JPEG);
        test.loadFromFile(TAG_URI_JPEG_RVB, 1);
        test.transform(AISInterface.CMYK);
        test.writePictureToFile(TAG_URL_DIR_CARTIER_380 + "JPEG_RVB-JPEG_CMYK.jpg", MimeUtil.IMAGE_JPEG);

        test.setMimeTypeSVGConversion(MimeUtil.IMAGE_TIFF);
        test.loadFromFile(TAG_URI_JPEG_RVB, 1);
        test.transform(AISInterface.CMYK);
        test.writePictureToFile(TAG_URL_DIR_CARTIER_380 + "JPEG_RVB-TIFF_CMYK.tif", MimeUtil.IMAGE_TIFF);

        test.setMimeTypeSVGConversion(MimeUtil.IMAGE_JPEG);
        test.loadFromFile(TAG_URI_TIFF_RVB, 1);
        test.transform(AISInterface.CMYK);
        test.writePictureToFile(TAG_URL_DIR_CARTIER_380 + "TIFF_RVB-JPEG_CMYK.jpg", MimeUtil.IMAGE_JPEG);

        test.setMimeTypeSVGConversion(MimeUtil.IMAGE_TIFF);
        test.loadFromFile(TAG_URI_TIFF_RVB, 1);
        test.transform(AISInterface.CMYK);
        test.writePictureToFile(TAG_URL_DIR_CARTIER_380 + "TIFF_RVB-TIFF_CMYK.tif", MimeUtil.IMAGE_TIFF);

        // ////////////////
        test.setMimeTypeSVGConversion(MimeUtil.IMAGE_TIFF);
        test.loadFromFile(TAG_URI_JPEG_CMJN, 1);
        test.transform(AISInterface.RGB);
        test.writePictureToFile(TAG_URL_DIR_CARTIER_380 + "JPEG_CMJN-TIFF_RGB.tif", MimeUtil.IMAGE_TIFF);

        test.setMimeTypeSVGConversion(MimeUtil.IMAGE_JPEG);
        test.loadFromFile(TAG_URI_JPEG_CMJN, 1);
        test.transform(AISInterface.RGB);
        test.writePictureToFile(TAG_URL_DIR_CARTIER_380 + "JPEG_CMJN-JPEG_RGB.jpg", MimeUtil.IMAGE_JPEG);

        test.setMimeTypeSVGConversion(MimeUtil.IMAGE_JPEG);
        test.loadFromFile(TAG_URI_JPEG_RVB, 1);
        test.transform(AISInterface.RGB);
        test.writePictureToFile(TAG_URL_DIR_CARTIER_380 + "JPEG_RVB-JPEG_RGB.jpg", MimeUtil.IMAGE_JPEG);

        test.setMimeTypeSVGConversion(MimeUtil.IMAGE_TIFF);
        test.loadFromFile(TAG_URI_JPEG_RVB, 1);
        test.transform(AISInterface.RGB);
        test.writePictureToFile(TAG_URL_DIR_CARTIER_380 + "JPEG_RVB-TIFF_RGB.tif", MimeUtil.IMAGE_TIFF);

        test.setMimeTypeSVGConversion(MimeUtil.IMAGE_JPEG);
        test.loadFromFile(TAG_URI_TIFF_RVB, 1);
        test.transform(AISInterface.RGB);
        test.writePictureToFile(TAG_URL_DIR_CARTIER_380 + "TIFF_RVB-JPEG_RGB.jpg", MimeUtil.IMAGE_JPEG);

        test.setMimeTypeSVGConversion(MimeUtil.IMAGE_TIFF);
        test.loadFromFile(TAG_URI_TIFF_RVB, 1);
        test.transform(AISInterface.RGB);
        test.writePictureToFile(TAG_URL_DIR_CARTIER_380 + "TIFF_RVB-TIFF_RGB.tif", MimeUtil.IMAGE_TIFF);

    }

    @Override
    protected void finalize() throws Throwable {
        try {
            if (picture != null) {
                aisTraceDebug("dispose called from finalizer");
                dispose();
            }
        }
        finally {
            super.finalize();
        }
    }

}
