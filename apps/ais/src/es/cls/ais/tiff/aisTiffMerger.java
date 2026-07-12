package es.cls.ais.tiff;

import java.awt.Color;
import java.awt.Rectangle;
import java.awt.image.RenderedImage;
import java.awt.image.renderable.ParameterBlock;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.Iterator;
import java.util.Vector;

import javax.media.jai.Histogram;
import javax.media.jai.JAI;

import org.apache.log4j.Priority;

import com.sun.media.jai.codec.TIFFEncodeParam;

import es.cls.ais.AisParams;
import es.cls.ais.AisService;
import es.cls.ais.aisJai;
import es.cls.ais.aisRight;
import es.cls.ais.maskRgn;
import es.cls.ais.maskRgnList;
import es.cls.core.clsStaticData;
import es.cls.core.service.ServiceImpl;
import es.cls.core.service.ServiceManager;
import es.cls.doc.ESDocAPI;
import es.cls.ras.Annotation;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.GETDOCS;

/**
 * <br/>$Revision: 1.1 $
 * <br/>$Date: 2017/06/21 08:07:45 $
 */
public class aisTiffMerger implements IPageMerger {


    protected final static String        ICC_RGB_FileName         = "sRGB_Color_Space_Profile.icm";

    public static final int              JPEG_FILE                = 0x01;

    public static final int              PNG_FILE                 = 0x02;

    public static final int              TIFF_FILE                = 0x03;

    public static final int              BMP_FILE                 = 0x04;

    public static final int              GIF_FILE                 = 0x05;

    public static final int              PDF_FILE                 = 0x06;

    public static final int              SVG_FILE                 = 0x07;

    public static final int              OFFICE_FILE              = 0x08;

    public static final int              HTML_FILE                = 0x09;

    public static final int              JP2_FILE                 = 0x0A;

    public static final int              JBIG2_FILE               = 0x0B;

    private int                          _tiffEncoder;

    public static int                    COMPRESSION_GROUP4       = TIFFEncodeParam.COMPRESSION_GROUP4;

    public static int                    COMPRESSION_PACKBITS     = TIFFEncodeParam.COMPRESSION_PACKBITS;

    public static int                    COMPRESSION_GROUP3_1D     = TIFFEncodeParam.COMPRESSION_GROUP3_1D;

    public static int                    COMPRESSION_GROUP3_2D     = TIFFEncodeParam.COMPRESSION_GROUP3_2D;

    private         aisJai _ais;

    imageIterator                        iter;

    // for mask
    private String                       _usercode;

    private boolean                      _modeMask;

    private aisRight                     _right;

    private AisService                   _service;

    // for debug only
    private long                         _timeTrack;
    
    private String                       _forcedExtension;

    public aisTiffMerger() {
        _timeTrack = System.currentTimeMillis();
        _usercode = null;
        _modeMask = false;
        iter = new imageIterator(this);
        _ais = new aisJai();
        // _service =
        // (AisService)clsStaticData._serviceManager.getService(ServiceManager.serviceList.strAis);
        // _right = (aisRight) _service.getRightManager();
        setDefaultTIFFEncoder(COMPRESSION_PACKBITS);

    }

    /* (non-Javadoc)
     * @see es.cls.ais.tiff.IPageMerger#addUri(java.lang.String)
     */
    @Override
    public void addUri(String URI) {
        iter.addUri(URI);
    }

    /* (non-Javadoc)
     * @see es.cls.ais.tiff.IPageMerger#merge(java.io.OutputStream)
     */
    @Override
    public int merge(OutputStream out) throws Exception {
        int retour = -1;
        log("merge start at " + (System.currentTimeMillis() - _timeTrack) + " ms");
        RenderedImage first = iter.next();

        TIFFEncodeParam param = new TIFFEncodeParam();

        // pb.addSource(src[0]);
        // list.remove(0);
        param.setCompression(getDefaultTIFFEncoder());
        param.setExtraImages(iter);
        param.setTileSize(5000, 5000);
        // pb.add(outName).add("tiff").add(param);
        clsStaticData.tra.info("store file");
        try {
            JAI.create("encode", first, out, "tiff", param);
        }
        catch (Exception e) {
            clsStaticData.tra.info(e.getMessage());
        }
        finally {
            out.close();
        }

        log("merge end at " + (System.currentTimeMillis() - _timeTrack) + " ms");

        return retour;
    }

    private void log(String msg) {
        if (clsStaticData.log4jDebugLevel <= Priority.DEBUG_INT) {
            clsStaticData.tra.debug("+=> " + msg);
        }
    }

    public void setDefaultTIFFEncoder(int tiffEncoder) {
        _tiffEncoder = tiffEncoder;
    }

    public int getDefaultTIFFEncoder() {
        return _tiffEncoder;
    }

    
    public boolean getModeMask() {
        return _modeMask;
    }

    public boolean hasMask(String uri, int page) {
        boolean retour = false;
        if (getModeMask()) {
            retour = _right.hasMaskRegion(_usercode, uri, String.valueOf(page));
        }
        return retour;
    }

    //
    public void setMaskModeUser(String user) {
        _modeMask = true;
        _usercode = user;
        _service = (AisService) clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS);
        _right = (aisRight) _service.getRightManager();
    }

    public String getUser() {
        return _usercode;
    }

    public RenderedImage MaskRegion( String location, int page, RenderedImage picture) {

        RenderedImage  retour = null;

        Vector<maskRgn> v = _right.getMaskRegion(_usercode, location, new Integer(page).toString());

        if ((v != null) && (v.size()) > 0) {
            // / éléments trouvés ---
            // / effectuer le traitement pour les masques.
            maskRgnList list = new maskRgnList(location);

            for (int i = 0; i < v.size(); i++) {
                int left = -1;
                int top = -1;
                int width = -1;
                int height = -1;
                maskRgn mask = v.get(i);
                Rectangle r = mask.getMaskRgn();

                left = r.x;
                top = r.y;
                width = r.width;
                height = r.height;

                r = new Rectangle(left, top, width, height);
                mask.setMaskRgn(r);
                // maskRgn mask = new maskRgn("", maskRgn.TYPE_MASK, -1, -1, r, "", "",
                // "",new Color(255,255,255),null, 1, 0);
                list.addRgn(mask);
            }
            _ais.setPicture(picture);
            if (_ais.addMaskListToPicture(list, getBackgroundColorMask(((ServiceImpl) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS))).getParamValue(AisParams.CSPARAM_AIS_BACKCOLORMASK,"00,00,00"))) == -1) {
                clsStaticData.tra.error("Can't mask picture : " + location);
                retour = _ais.getPicture();
            }
        }

        return retour;
    }

    
    public Color getBackgroundColorMask(String color){
        int pos = -1;
        int red  = 0;
        int green = 0;
        int blue = 0;
        if ( (pos = color.indexOf(",")) > 0){
            red = new Integer(color.substring(0,pos)).intValue();
            color = color.substring(pos+1,color.length());
            if ( (pos = color.indexOf(",")) > 0){
                green = new Integer(color.substring(0,pos)).intValue();
                color = color.substring(pos+1,color.length());
                blue = new Integer(color).intValue();
            }
        }
        return new Color(red,green,blue);
    }
    
    
    
    
    private class imageIterator implements Iterator<RenderedImage> {
        private Vector<String>          uriList;

        private Iterator<String>        uris;

        private Iterator<RenderedImage> images;
        
        private aisTiffMerger merger;

        public imageIterator(aisTiffMerger merger) {
            uriList = new Vector<String>();
            this.merger = merger;
            images = null;
            uris = null;
        }

        public void addUri(String URI) {
            uriList.add(URI);

        }

        public boolean hasNext() {
            boolean ret = false;

            if (uris == null) {
                uris = uriList.iterator();
                images = null;
            }
            if (uris != null) {
                if (images == null) {
                    try {
                        if (uris.hasNext()) {
                            images = getImagesIterator(uris.next());
                        }
                    }
                    catch (Exception e) {
                        es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                    }
                }
                if (images != null) {
                    ret = images.hasNext();
                    if (!ret) {
                        if (images instanceof MultipageFile) {
                            ((MultipageFile) images).close();
                        }
                        images = null;
                        ret = hasNext();
                    }
                }
            }
            return ret;
        }

        public RenderedImage next() {
            RenderedImage ret = null;
            if (hasNext()) {
                ret = images.next();
                if (ret != null) {
                    if (((getDefaultTIFFEncoder() == COMPRESSION_GROUP4) ||
                         (getDefaultTIFFEncoder() == COMPRESSION_GROUP3_1D) ||
                         (getDefaultTIFFEncoder() == COMPRESSION_GROUP3_2D))   
                            && (ret.getColorModel().getPixelSize() != 1)) {
                        ret = convertBiLevel(ret);
                    }
                }
            }
            return ret;
        }

        // public RenderedImage getFirst() throws Exception {
        // RenderedImage ret = null;
        // if (uriList.size() > 0) {
        //                
        // Iterator<RenderedImage> itt = getImagesIterator(uriList.get(0));
        // ret = itt.next();
        // }
        // return ret;
        // }
        //
        public void remove() {
        }

        private RenderedImage convertBiLevel(RenderedImage src) {

            RenderedImage rendOp = null;
            if (src != null) {
                double[][] matrix = { { 0.114D, 0.587D, 0.299D, 0.0D } };
                if (src.getSampleModel().getNumBands() == 3) {
                    ParameterBlock pb = new ParameterBlock();
                    pb.addSource(src);
                    pb.add(matrix);
                    rendOp = JAI.create("bandcombine", pb, null);
                }
                else {
                    rendOp = src;
                }
                Histogram histogram = (Histogram) JAI.create("histogram", src).getProperty("histogram");

                // Get a threshold equal to the median.
                double[] threshold = histogram.getPTileThreshold(0.5);

                // Binarize the image.
                rendOp = JAI.create("binarize", rendOp, new Double(threshold[0]));

            }
            return rendOp;
        }

        private Iterator<RenderedImage> getImagesIterator(String uri) throws Exception {
            Iterator<RenderedImage> ret = null;
            String filePath = "";
            String fileLabel = "";
            ESURI esuri = null;

            if (uri != null) {

                try {
                    esuri = URISolver.resolve(uri);
                    log("processFile URISolved at " + (System.currentTimeMillis() - _timeTrack) + " ms");
                    filePath = esuri.obtainFile();
                    fileLabel = filePath;
                    log("processFile fileObtained at " + (System.currentTimeMillis() - _timeTrack) + " ms");
                    if (esuri instanceof GETDOCS) {
                        ESDocAPI dr = new ESDocAPI(uri);
                        fileLabel = dr.getDescription();
                        if ((fileLabel == null) || (fileLabel.length() == 0)) {
                            fileLabel = dr.getDocName();
                        }
                    }
                }
                catch (Exception e) {
                    clsStaticData.tra.debug(e.toString());
                }

                int type = typeOfFile(filePath);

                switch (type) {
                case JPEG_FILE:
                case PNG_FILE:
                case GIF_FILE:
                case BMP_FILE:
                case JBIG2_FILE:
                case JP2_FILE:
                    ret = processRasterFile(esuri, filePath);
                    break;
                case TIFF_FILE:
                    ret = processTiffFile(esuri, filePath);
                    break;
                case PDF_FILE:
                    ret = processPdfFile(esuri, filePath);
                    break;
                // case SVG_FILE : if ( _svgConfig !=null) {
                // aisSvg svg = new aisSvg(_svgConfig);
                // _svgConfig.setURI(filePath);
                // _svgConfig.setFormat(MimeUtil.APPLICATION_PDF);
                // FileInputStream in = new FileInputStream(filePath);
                // ByteArrayOutputStream result = new ByteArrayOutputStream();
                // svg.decodeAndTransformSVG(in,result);
                // in.close();
                // reader = new processPdfFile(result.toByteArray());
                // }
                // else {
                // clsStaticData.tra.info("You must define svg configuration to transform file");
                // }
                // break;
                case OFFICE_FILE:
                case HTML_FILE:
                    ret = processOfficeFile(esuri, filePath);
                    break;

                default:
                    clsStaticData.tra.info("Can't process file [" + filePath + "]");
                    break;
                }

            }

            return ret;
        }

        @SuppressWarnings("unused")
        private Iterator<RenderedImage> processRasterFile( ESURI esuri, String filePath)
                                                                                       throws Exception {
            aisJai ais = new aisJai();
            Vector<RenderedImage> ret = new Vector<RenderedImage>();
            try {
                ais.loadPicture(filePath, 1);
                ret.add(ais.getPicture());
            }
            catch (Exception e) {
                clsStaticData.tra.info("unable to read : " + filePath);
            }
            
            return ret.iterator();
        }

        private Iterator<RenderedImage> processTiffFile(ESURI esuri, String filePath)
                                                                                     throws Exception {
            return tiffFile.getInstance(esuri, filePath, merger);
        }

        private Iterator<RenderedImage> processPdfFile(ESURI esuri, String filePath)
                                                                                    throws Exception {
            return pdfFile.getInstance(esuri, filePath, merger);
        }

        private Iterator<RenderedImage> processOfficeFile(ESURI esuri, String filePath)
                                                                                       throws Exception {
            return officeFile.getInstance(esuri, filePath, merger);
        }

        private int typeOfFile(String uri) {
            int retour = -1;
            String tmp_uri = uri.toLowerCase();
            if(_forcedExtension!=null && !_forcedExtension.isEmpty()){
                tmp_uri += "." + _forcedExtension.toLowerCase();
            }      
            if ((tmp_uri.lastIndexOf(".jpg") != -1) || (tmp_uri.lastIndexOf(".jpeg") != -1)) {
                retour = JPEG_FILE;
            }
            else if (( tmp_uri.lastIndexOf(".jb2")!=-1) || ( tmp_uri.lastIndexOf(".jbig2")!=-1)){
                retour = JBIG2_FILE;
            }
            else if ( tmp_uri.lastIndexOf(".jp2")!=-1){
                retour = JP2_FILE;
            }
            else if ((tmp_uri.lastIndexOf(".tif") != -1) || (tmp_uri.lastIndexOf(".tiff") != -1)) {
                retour = TIFF_FILE;
            }
            else if ((tmp_uri.lastIndexOf(".png") != -1) || (tmp_uri.lastIndexOf(".png") != -1)) {
                retour = PNG_FILE;
            }
            else if (tmp_uri.lastIndexOf(".gif") != -1) {
                retour = GIF_FILE;
            }
            else if (tmp_uri.lastIndexOf(".bmp") != -1) {
                retour = BMP_FILE;
            }
            else if (tmp_uri.lastIndexOf(".pdf") != -1) {
                retour = PDF_FILE;
            }
            else if (tmp_uri.lastIndexOf(".svg") != -1) {
                retour = SVG_FILE;
            }
            else if ((tmp_uri.lastIndexOf(".doc") != -1) || (tmp_uri.lastIndexOf(".xls") != -1) || (tmp_uri.lastIndexOf(".ppt") != -1) || (tmp_uri.lastIndexOf(".txt") != -1) || (tmp_uri.lastIndexOf(".odt") != -1) || (tmp_uri.lastIndexOf(".sxw") != -1) || (tmp_uri.lastIndexOf(".rtf") != -1)) {
                retour = OFFICE_FILE;
            }
            else if ((tmp_uri.lastIndexOf(".htm") != -1) || (tmp_uri.lastIndexOf(".html") != -1)) {
                retour = HTML_FILE;
            }

            return retour;
        }

    }

    public static void main(String[] args) throws Exception {
        IPageMerger merge = new aisTiffMerger();

        merge.addUri("d:/IMAGES/MDI_plaquette_A4.pdf");
        merge.addUri("d:/IMAGES/bleu.jpg");
        merge.addUri("d:/IMAGES/rouge.jpg");
        merge.addUri("d:/IMAGES/doewa600.tiff");
        merge.addUri("d:/IMAGES/FEM.doc");
        // merge.addUri("d:/IMAGES/bleu.jpg");

        File tmp = File.createTempFile("eeeee", ".tiff");
        FileOutputStream out = null;
        try {
            out = new FileOutputStream(tmp);
            merge.merge(out);
            out.flush();
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            out.close();
        }
    }

    @Override
    public void merge(String URI, OutputStream out, Annotation[] annotations) throws Exception {
        //
        
    }

    @Override
    public void sendResult(OutputStream out) throws Exception {
        //
        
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
    public void setStamp(String msg) {
        //
        
    }

    @Override
    public void setCredit(String msg) {
        //
        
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
    public void mergeStream(
                            byte[] inputStream,
                            OutputStream out,
                            Annotation[] annotations,
                            String fileLabel) throws Exception {
        //
        
    }
    
    @Override
    public void forceExtension(String forcedExtension) {
        _forcedExtension = forcedExtension;
        
    }    
}
