package es.cls.ais.pdf;

import java.awt.color.ICC_Profile;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import org.apache.commons.io.FilenameUtils;
import org.apache.log4j.Priority;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.ExceptionConverter;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BadPdfFormatException;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfAnnotation;
import com.lowagie.text.pdf.PdfArray;
import com.lowagie.text.pdf.PdfBorderArray;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfDictionary;
import com.lowagie.text.pdf.PdfICCBased;
import com.lowagie.text.pdf.PdfImportedPage;
import com.lowagie.text.pdf.PdfIndirectReference;
import com.lowagie.text.pdf.PdfName;
import com.lowagie.text.pdf.PdfObject;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfSmartCopy;
import com.lowagie.text.pdf.PdfStamper;
import com.lowagie.text.pdf.PdfString;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.RandomAccessFileOrArray;
import com.lowagie.text.pdf.SimpleBookmark;
import com.lowagie.text.pdf.codec.JBIG2Image;
import com.lowagie.text.pdf.codec.PngImage;
import com.lowagie.text.pdf.codec.TiffImage;

import es.cls.ais.AisParams;
import es.cls.ais.AisService;
import es.cls.ais.EsAis;
import es.cls.ais.EsAisDocument;
import es.cls.ais.aisJai;
import es.cls.ais.aisRight;
import es.cls.ais.svg.aisSvg;
import es.cls.ais.svg.aisSvgConfig;
import es.cls.ais.tiff.IPageMerger;
import es.cls.core.clsStaticData;
import es.cls.core.service.ServiceImpl;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESException;
import es.cls.core.tools.MimeUtil;
import es.cls.core.tools.MiscTool;
import es.cls.dcs.Converter;
import es.cls.dcs.PDFTextCredit;
import es.cls.dcs.PDFTextStamp;
import es.cls.dcs.dcsConvertResult;
import es.cls.dcs.dcsParams;
import es.cls.dcs.dcsService;
import es.cls.dcs.iPDFStamp;
import es.cls.doc.ESDocAPI;
import es.cls.pool.TmpFile;
import es.cls.ras.Annotation;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.GETDOCS;

/**
 * <br/>$Revision: 1.1 $
 * <br/>$Date: 2017/06/21 08:12:52 $
 */
public class aisPDFMerger implements IPageMerger {


    protected final static String ICC_RGB_FileName =  "sRGB_Color_Space_Profile.icm";

	public static final int JPEG_FILE	= 0x01;
	public static final int PNG_FILE	= 0x02;
	public static final int TIFF_FILE	= 0x03;
	public static final int BMP_FILE	= 0x04;
	public static final int GIF_FILE	= 0x05;
	public static final int PDF_FILE	= 0x06;
	public static final int SVG_FILE	= 0x07;
    public static final int OFFICE_FILE    = 0x08;
    public static final int HTML_FILE    = 0x09;
    public static final int JP2_FILE   = 0x0A;
    public static final int JBIG2_FILE   = 0x0B;



	private Document 				_document;
    private PdfWriter 				_writer;
    private ArrayList<HashMap<String, Object>>               _master;
    private int                     _pageOffset;

    private Stamp               _stamp;


    private Vector<String>            _uriList;
	private Rectangle 				_pageSize;
    private aisSvgConfig			_svgConfig;
	private boolean					_modeMask;
	private String					_usercode;
	private aisRight				_right;
	private AisService				_service;
    private float[]                 _Margin;
	private boolean					_preventPrint;
    private boolean                 _setMergeBookmark;
    private int                     _MergeBookmarkCount;
	// for debug only
	private long                    _timeTrack;
    boolean                         _pdfA_pdfX;
    OutputStream                    _smartOut;
    File                            _smartFile;

    Vector<TmpFile>                 _toClean;
    
    private String                  _forcedExtension;

    public aisPDFMerger() {
        this(false, false);
    }

    /**
     * merge various images format to one PDF
     * @param pdfA_pdfX create a PDF/A-1b compliant
     * @param smartPDF reduce size of PDF by creating indirect références to identicals object
     * i.e. an image used on ALL pages will be writed to PDF only once and indirection will
     * be done for all other images instances.
     */
    public aisPDFMerger(boolean pdfA_pdfX, boolean smartPDF) {
        if ( clsStaticData.log4jDebugLevel <= Priority.DEBUG_INT) {
        	clsStaticData.tra.debug("aisPDFMerger : instantiation");
        	_timeTrack = System.currentTimeMillis();
        }
        else {
        	_timeTrack = 0;
        }

        _pdfA_pdfX = pdfA_pdfX;
        _smartFile = null;
        _smartOut = null;
        if (smartPDF) {
            try {
                _smartFile = File.createTempFile("smart", ".pdf");
                _smartOut = new FileOutputStream(_smartFile);
            }
            catch (IOException e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
        }
		init();
	}

	private void init(){
        log ("init start at " + (System.currentTimeMillis() - _timeTrack) + " ms");
		_document = null;
		_writer = null;
        _master = new ArrayList<HashMap<String, Object>>();
		_pageOffset = 0;

        _uriList = new Vector<String>();
        _toClean = new Vector<TmpFile>();
		_pageSize = PageSize.A4; //new Rectangle(0,0,600,800);
		_svgConfig = null;
		_modeMask=true;
		_usercode=CurrentESSession.getUserCode();
		_service = (AisService)clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS);
		_right = (aisRight) _service.getRightManager();
		String mvals = _service.getParamValue("aisPDFMergerMargins");
        _Margin= null;
		if (mvals != null) {
		    int[] ivals = MiscTool.stringToTabInt(mvals, ",");
            if ((ivals != null) && (ivals.length >= 4)) {
                _Margin = new float[4];
                _Margin[0] = ivals[0];
                _Margin[1] = ivals[1];
                _Margin[2] = ivals[2];
                _Margin[3] = ivals[3];
            }
		}
		_preventPrint=false;
        _stamp = null;
        _setMergeBookmark=false;
        _MergeBookmarkCount = 0;
        log ("init done at " + (System.currentTimeMillis() - _timeTrack) + " ms");
	}

    public void setPreventPrint(boolean mode){
        _preventPrint=mode;
    }

	public boolean getPreventPrint(){
		return _preventPrint;
	}

    public void setAddMergeBookmark(boolean mode){
        _setMergeBookmark=mode;
    }

    public boolean getAddMergeBookmark(){
        return _setMergeBookmark;
    }



	public void setUser(String user) {
		_usercode = user;
	}

	public String getUser() {
		return _usercode;
	}

	public void setModeMask(boolean mode){
		_modeMask=mode;
	}

	public boolean getModeMask(){
		return _modeMask;
	}

	public void addUri(String URI){
		_uriList.add(URI);

	}

	private boolean hasMask(String uri,int page) {
		boolean retour = false;
		retour = _right.hasMaskRegion(_usercode,uri,String.valueOf(page));
		return retour ;
	}


	private Image addMask(String uri,int page){
		Image result = null;
		AisParams aisparams = new AisParams();
		aisparams.setLocation(uri);
		aisparams.setPage(page);
		aisparams.setUserCode(getUser());
		aisparams.setSecurityDataBase(((ServiceImpl) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS))).getParamValue(AisParams.CSPARAM_AIS_SECURITY_DB,clsStaticData.dPortalDBName));
		aisparams.setSecurity(new Boolean(((ServiceImpl) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS))).getParamValue(AisParams.CSPARAM_AIS_SECURITY,"true")).booleanValue());
		aisparams.setSecurityExclusiveMode(new Boolean(((ServiceImpl) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS))).getParamValue(AisParams.CSPARAM_AIS_SECURITY_EXCLUSIF,"true")).booleanValue());

		EsAis ais = new EsAis(aisparams,null);

		EsAisDocument retour = ais.viewAisDocument();
		aisJai aisimg  = (aisJai)retour.getPicture();
		try {
			// use a tempfile to flush file data to compressed format
			// to avoid generating PDF with uncompressed files
            String format = aisimg.getFormat();
            if ("gif".equalsIgnoreCase(format)) {
                format = "jpeg";
            }
            TmpFile f = TmpFile.createNew("addMask", format, true);
            aisimg.writePictureToFile(f.getFileObject().getCanonicalPath(), format);

			result=Image.getInstance( f.getFileObject().getCanonicalPath());
			// free ressource
			TmpFile.dispose(f);
			_toClean.add(f);
		}
		catch(Exception e) {
			clsStaticData.tra.info(e.getMessage());
		}
		return result;
	}

//    public void mergeStream(byte[] inputStream, OutputStream out, String fileLabel) throws Exception{
//        mergePdfStream( inputStream, out, null, fileLabel);
//	}
    public void merge(String URI, OutputStream out) throws Exception{
        merge( URI, out, null);
    }
	public int merge(OutputStream out) throws Exception {
		return merge( out, null);
    }

    public void mergeStream(byte[] inputStream, OutputStream out, Annotation[] annotations, String fileLabel) throws Exception{
        PdfReader reader = null;
        try {
            reader = new PdfReader(inputStream);
            copyToWriter(out, reader, annotations, fileLabel);
        }
        catch (Exception e){
			clsStaticData.tra.info(e.getMessage());
        }
        finally {
            reader.close();
        }
    }


    public void merge(String URI, OutputStream out, Annotation[] annotations) throws Exception{
		processFile(URI, out, annotations);
    }

    private void clean() {
        for (int i = 0; i < _toClean.size(); i++) {
            TmpFile f = _toClean.get(i);
            f.delete();
        }
        _toClean.clear();
    }


	public void setSvgConf(aisSvgConfig conf){
		_svgConfig = conf;
	}

	public aisSvgConfig get(){
		return _svgConfig;
	}

	public void setPageSize(Rectangle r) {
		_pageSize = r;
	}

	public Rectangle getPageSize(){
		return _pageSize;
	}


    public Vector<String> getURIList(){
		return _uriList;
	}

	private int typeOfFile(String uri){
		int retour = -1;
		String tmp_uri = uri.toLowerCase();
		if(_forcedExtension!=null && !_forcedExtension.isEmpty()){
            tmp_uri += "." + _forcedExtension.toLowerCase();
        }
		if ( (tmp_uri.lastIndexOf(".jpg")!=-1) || (tmp_uri.lastIndexOf(".jpeg")!=-1)){
			retour = JPEG_FILE;
		}
        else if (( tmp_uri.lastIndexOf(".jb2")!=-1) || ( tmp_uri.lastIndexOf(".jbig2")!=-1)){
            retour = JBIG2_FILE;
        }
        else if ( tmp_uri.lastIndexOf(".jp2")!=-1){
            retour = JP2_FILE;
        }
        else if ( (tmp_uri.lastIndexOf(".tif")!=-1) || (tmp_uri.lastIndexOf(".tiff")!=-1)){
            retour = TIFF_FILE;
        }
		else if ( (tmp_uri.lastIndexOf(".png")!=-1) || (tmp_uri.lastIndexOf(".png")!=-1)){
		    retour = PNG_FILE;
		}
		else if ( tmp_uri.lastIndexOf(".gif")!=-1 ){
		    retour = GIF_FILE;
		}
		else if ( tmp_uri.lastIndexOf(".bmp")!=-1 ){
		    retour = BMP_FILE;
		}
		else if ( tmp_uri.lastIndexOf(".pdf")!=-1 ){
			retour = PDF_FILE;
        }
		else if ( tmp_uri.lastIndexOf(".svg")!=-1 ){
			retour = SVG_FILE;
		}
        else if ( (tmp_uri.lastIndexOf(".doc")!=-1)
                || (tmp_uri.lastIndexOf(".xls")!=-1)
                || (tmp_uri.lastIndexOf(".ppt")!=-1)
                || (tmp_uri.lastIndexOf(".txt")!=-1)
                || (tmp_uri.lastIndexOf(".odt")!=-1)
                || (tmp_uri.lastIndexOf(".sxw")!=-1)
                || (tmp_uri.lastIndexOf(".rtf")!=-1) ){
             retour = OFFICE_FILE;
         }
        else if ( (tmp_uri.lastIndexOf(".htm")!=-1)
                || (tmp_uri.lastIndexOf(".html")!=-1) ){
             retour = HTML_FILE;
         }

		return retour;
	}

    private PdfReader processTiffFile(String uri, String filePath) throws Exception {
        RandomAccessFileOrArray ra = null;
        int page = 0;

        log("processTiffFile start at " + (System.currentTimeMillis() - _timeTrack) + " ms");
        TmpFile tmpf = null;
        FileOutputStream out = null;
        Document innerDocument = null;
        try {
            tmpf = TmpFile.createNew("pdfMergTiff", ".pdf", true);
            out = new FileOutputStream(tmpf.getPathName());
    
            try {
                ra = new RandomAccessFileOrArray(filePath);
                page = TiffImage.getNumberOfPages(ra);
            }
            catch (Exception e) {
                clsStaticData.tra.info("Exception in " + uri + " " + e.getMessage());
            }
    
            for (int c = 0; c < page; ++c) {
                try {
                    Image img;
                    if (getModeMask() && hasMask(uri, c + 1)) {
                        img = this.addMask(uri, c + 1);
                    }
                    else {
                        img = TiffImage.getTiffImage(ra, c + 1);
                    }
                    log("processTiffFile page(" + (c + 1) + "/" + page + ") extracted at " + (System.currentTimeMillis() - _timeTrack) + " ms");
    
                    if (img != null) {
                        innerDocument = addImage(innerDocument, img, out);
                    }
                    log("processTiffFile page(" + (c + 1) + "/" + page + ") added at " + (System.currentTimeMillis() - _timeTrack) + " ms");
                }
                catch (Exception e) {
                    clsStaticData.tra.info("Exception " + uri + " page " + (c + 1) + " " + e.getMessage());
                }
            }
            out.flush();
        }
        finally {
            if (ra != null) {
                try {
                    ra.close();
                }
                catch (Exception e) {
                }
            }
            if (innerDocument != null) {
                innerDocument.close();
            }
            if (out != null) {
                out.close();
            }
            if (tmpf != null) {
                _toClean.add(tmpf);
            }
        }

        log("processTiffFile end at " + (System.currentTimeMillis() - _timeTrack) + " ms");
        return new PdfReader(tmpf.getPathName());
    }


    private PdfReader processPdfFile(String filePath) throws Exception {
        PdfReader reader = null;
        FileOutputStream out = null;
        PdfStamper st = null;
        TmpFile tmpf = null;
        try {
            tmpf = TmpFile.createNew("pdfMergPdf", ".pdf", true);
            out = new FileOutputStream(tmpf.getPathName());
            reader = new PdfReader(filePath);
            st = new PdfStamper(reader, out);
            st.setFormFlattening(true);
            st.close();
            out.flush();
        }
        catch (Exception e) {
            if (st != null) {
                st.close();
            }
        }
        finally {
            if (out != null) {
                out.close();
            }
            if (reader != null) {
                reader.close();
            }
            if (tmpf != null) {
                _toClean.add(tmpf);
            }
        }

        return new PdfReader(tmpf.getPathName());
    }

    private PdfReader processRasterFile(String uri, String filePath, int type) throws Exception {
        Image img = null;
        log("processRasterFile start at " + (System.currentTimeMillis() - _timeTrack) + " ms");
        
        TmpFile tmpf = null;
        FileOutputStream out = null;
        Document innerDocument = null;
        try {
            tmpf = TmpFile.createNew("pdfMergImg", ".pdf", true);
            out = new FileOutputStream(tmpf.getPathName());
            switch (type) {
            case JP2_FILE:
                if (getModeMask() && hasMask(uri, 1)) {
                    img = this.addMask(uri, 1);
                }
                else {
                    img = Image.getInstance(filePath);
                }
                break;
            case PNG_FILE:
                if (getModeMask() && hasMask(uri, 1)) {
                    img = this.addMask(uri, 1);
                }
                else {
                    img = PngImage.getImage(filePath);
                }
                break;
            case JBIG2_FILE:
                if (getModeMask() && hasMask(uri, 1)) {
                    img = this.addMask(uri, 1);
                }
                else {
                    img = JBIG2Image.getJbig2Image(new RandomAccessFileOrArray(filePath), 1);
                }
                break;
            case GIF_FILE:
            case BMP_FILE:
            case JPEG_FILE:
            default:
                if (getModeMask() && hasMask(uri, 1)) {
                    img = this.addMask(uri, 1);
                }
                else {
                    img = Image.getInstance(filePath);
                }
                break;
            }

            if (img != null) {
                innerDocument = addImage(innerDocument, img, out);
                out.flush();
            }
        }
        catch (Exception e) {
            clsStaticData.tra.info("Exception " + uri + " " + e.getMessage());
        }
        finally {
            if (innerDocument != null) {
                innerDocument.close();
            }
            if (out != null) {
                try {
                    out.close();
                }
                catch (Exception e) {
                }
            }
            if (tmpf != null) {
                _toClean.add(tmpf);
            }
        }

        log("processRasterFile end at " + (System.currentTimeMillis() - _timeTrack) + " ms");
        return new PdfReader(tmpf.getPathName());
    }


    private Document addImage( Document innerDocument, Image img, OutputStream out) throws DocumentException{

    	if (innerDocument == null) {
        	innerDocument = new Document(_pageSize);
            if (_Margin != null) {
            	innerDocument.setMargins( _Margin[0], _Margin[1], _Margin[2], _Margin[3]);
            }
    		PdfWriter.getInstance(innerDocument, out);
    	}

       	innerDocument.setPageSize( _pageSize);
        //Rotation of current page document if necesary
        float pageWidth = innerDocument.getPageSize().getWidth()-(innerDocument.leftMargin()+innerDocument.rightMargin()+1);

        if (   (img.getWidth() > img.getHeight() && img.getWidth()>pageWidth && innerDocument.getPageSize().getWidth() < innerDocument.getPageSize().getHeight() )
            || (img.getWidth() < img.getHeight() && innerDocument.getPageSize().getWidth() > innerDocument.getPageSize().getHeight()) ) {
        	innerDocument.setPageSize(new Rectangle( _pageSize.getHeight(), _pageSize.getWidth()));
            pageWidth = innerDocument.getPageSize().getWidth()-(innerDocument.leftMargin()+innerDocument.rightMargin()+1);
        }

        float pageHeight = innerDocument.getPageSize().getHeight()-(innerDocument.topMargin()+ innerDocument.bottomMargin()+1);


            // Open the document after set page size else the first page is vertical
            if (! innerDocument.isOpen()) {
                innerDocument.open();
            }
          // Insert a new page if the document is already open
            else {
                innerDocument.newPage();
            }


        // Scale the image
        if (img.getWidth() > pageWidth  || img.getHeight() > pageHeight) {
            img.scaleToFit(pageWidth, pageHeight);
        }
        //center the image
        img.setAlignment(Element.ALIGN_MIDDLE);
        //img.setAbsolutePosition(0, 0);

        innerDocument.add(img);


        return innerDocument;
    }




    private PdfReader processOfficeFile(String filePath) {
        PdfReader reader = null;
        log ("processOfficeFile start at " + (System.currentTimeMillis() - _timeTrack) + " ms");

        try {
            dcsService service = (dcsService) clsStaticData._serviceManager
            .getService(ServiceManager.serviceList.STR_DCS);
            dcsParams dcsparams = new dcsParams();
            dcsparams.setConnectString(service.getParamValue(
                    dcsParams.CSPARAM_DCS_CONNECT_OPENOFFICE, ""));
            dcsparams.setProcessor(service.getParamValue(dcsParams.CSPARAM_DCS_PROCESSOR,"AOffice"));

            dcsparams.setConverter(dcsParams.CMD_OFFICE2PDF);
            dcsparams.setLocation(filePath);
            dcsparams.setOfficeType(FilenameUtils.getExtension(filePath));
            // Convertion processing
            dcsConvertResult result = Converter.proccesConvert(dcsparams);
            if (result.getStatus() == 0) {
                // srcURI changed to the convertion folder
                reader = new PdfReader(result.getFilePath());
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            if (reader != null) {
                reader.close();
                reader = null;
            }
        }
        log ("processOfficeFile end at " + (System.currentTimeMillis() - _timeTrack) + " ms");
        return reader;
    }


    public void setNoMargin (){
    	setMargins( 0, 0, 0, 0);
    }

    public void setMargins(float arg0, float arg1, float arg2, float arg3) {
    	_Margin= new float[4];
    	_Margin[0] = arg0;
    	_Margin[1] = arg1;
    	_Margin[2] = arg2;
    	_Margin[3] = arg3;
    }

    private int processFile( String uri, OutputStream out, Annotation[] annotations) throws Exception {
        int retour = 0;

        log ("processFile start at " + (System.currentTimeMillis() - _timeTrack) + " ms");
        PdfReader reader = null;
        try {
            String filePath = "";
            String fileLabel = "";
            ESURI esuri = URISolver.resolve(uri);
            if (esuri instanceof GETDOCS) {
                ESDocAPI dr = new ESDocAPI(uri);
                fileLabel = dr.getDescription();
                if ((fileLabel == null) || (fileLabel.length() == 0)) {
                    fileLabel = dr.getDocName();
                }
            }
            log ("processFile URISolved at " + (System.currentTimeMillis() - _timeTrack) + " ms");
            filePath = esuri.obtainFile();
            fileLabel = filePath;
            log ("processFile fileObtained at " + (System.currentTimeMillis() - _timeTrack) + " ms");

            
            int type = typeOfFile(filePath);
            switch (type){
                case TIFF_FILE :reader = processTiffFile(uri,filePath);
                                break;
                                //flatten pdf acro form
                case PDF_FILE : reader = new PdfReader(filePath);
                                if (reader.isEncrypted()){
                                    reader.close();
                                    throw new ESException("PDFProtected",new String[] {new File(filePath).getName()});
                                }
                                reader.close();
                                reader = processPdfFile(filePath);
                                break;
                case SVG_FILE : if (_svgConfig !=null) {
                                    aisSvg svg = new aisSvg(_svgConfig);
                                    _svgConfig.setURI(filePath);
                                    _svgConfig.setFormat(MimeUtil.APPLICATION_PDF);
                                    FileInputStream in = new FileInputStream(filePath);
                                    ByteArrayOutputStream result = new ByteArrayOutputStream();
                                    svg.decodeAndTransformSVG(in,result);
                                    in.close();
                                    reader = new PdfReader(result.toByteArray());
                                }
                                else {
                                    clsStaticData.tra.info("You must define svg configuration to transform file");
                                }
                                break;
                case OFFICE_FILE :
                case HTML_FILE   : reader = processOfficeFile(filePath);
                                break;
    
                case JPEG_FILE:
                case JP2_FILE:
                case PNG_FILE :
                case GIF_FILE :
                case BMP_FILE : 
                case JBIG2_FILE: reader = processRasterFile(uri,filePath,type);
                                break;
                default : //clsStaticData.tra.info("Can't process file ["+filePath+"]");
                                break;
            }
            
    
            if (reader != null) {
                copyToWriter(out, reader, annotations, fileLabel);
            }
        }
        finally {
            if (reader != null) {
                reader.close();
            }
        }

        log ("processFile done at " + (System.currentTimeMillis() - _timeTrack) + " ms");

        return retour;
    }

    private OutputStream getSmartOut(OutputStream out) {
        OutputStream ret = out;
        if (_smartOut != null) {
            ret = _smartOut;
        }
        return ret;
    }

    private OutputStream flushSmartOut(OutputStream out) {
        try {
            if (_smartOut != null) {
                _smartOut.flush();
                _smartOut.close();

                PdfReader reader = new PdfReader(_smartFile.getCanonicalPath());
                Document document = new Document();
                PdfSmartCopy copy = new PdfSmartCopy(document, out);
                if (_preventPrint) {
                    copy.setEncryption( null, null, /*PdfWriter.AllowPrinting|PdfWriter.AllowCopy|*/PdfWriter.ALLOW_SCREENREADERS, PdfWriter.STANDARD_ENCRYPTION_40);
                }

                document.open();
                List<HashMap<String, Object>> bookmarks = SimpleBookmark.getBookmark(reader);
                for (int i = 0; i < reader.getNumberOfPages(); i++) {
                    copy.addPage(copy.getImportedPage(reader, i+1));
                    log ("SmartCopy, flushing page (" + (i+1) + "/"+reader.getNumberOfPages()+ ") " + (System.currentTimeMillis() - _timeTrack) + " ms");
                }
                copy.freeReader(reader);
                reader.close();
                // Add the bookmarks
                copy.setOutlines(bookmarks);
                document.close();
            }

            out.flush();
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            if (out != null) {
                try {
                    out.close();
                }
                catch (IOException e) {
                }
            }
            _smartOut = null;
            if (_smartFile != null) {
                _smartFile.delete();
            }
        }

        return out;
    }

    private void copyToWriter(OutputStream out, PdfReader reader, Annotation[] annotations, String fileLabel)
    throws DocumentException, IOException, BadPdfFormatException {
        log ("copyToWriter start at " + (System.currentTimeMillis() - _timeTrack) + " ms");
        //redirect to Termp file for Smart ouptup iff needed
        out = getSmartOut(out);

        PdfDictionary outi = null;
        PdfICCBased ib     = null;

		if (reader != null) {
			reader.consolidateNamedDestinations();
			// we retrieve the total number of pages
			int n = reader.getNumberOfPages();
			List<HashMap<String, Object>> bookmarks = SimpleBookmark.getBookmark(reader);

			if (bookmarks != null) {
			    // original bookmark copy and page Shift
			    if (_pageOffset != 0) {
			        SimpleBookmark.shiftPageNumbers(bookmarks, _pageOffset,
			                                        null);
			    }
			}

			if (_setMergeBookmark) {
			    // we add specifics bookmarks for beginning page of each added file.
			    HashMap<String, Object> map = new HashMap<String, Object>();
			    if (fileLabel!=null) {
			        map.put("Title", fileLabel);
			    }
			    else {
			        map.put("Title", "@" + (_MergeBookmarkCount + 1));
			        _MergeBookmarkCount ++;
			    }
			    map.put("Action", "GoTo");
			    map.put("Page", "" + (_pageOffset + 1));
			    if (bookmarks != null) {
			        map.put("Kids", bookmarks);
			    }
			    _master.add(map);
			}
			else {
			    // original bookmark copy and page Shift
			    if (bookmarks != null) {
			        _master.addAll(bookmarks);
			    }
			}



			_pageOffset += n;

			if (_writer == null) {
			    // step 1: creation of a document-object
		         _document = new Document();
				// step 2: we create a writer that listens to the document
                _writer = PdfWriter.getInstance(_document, out);

                if (_stamp != null) {
                    _stamp.setTotalPage( n);
                    _writer.setPageEvent(_stamp);
                }

                if(_setMergeBookmark) {
		         _writer.setViewerPreferences(PdfWriter.PageLayoutSinglePage
                            | PdfWriter.PageModeUseOutlines);
                }
                else {
		            _writer.setViewerPreferences(PdfWriter.PageLayoutSinglePage
		         	        | PdfWriter.PageModeUseNone);
                }
		        _writer.setViewerPreferences(PdfWriter.DisplayDocTitle);
                if (_pdfA_pdfX) {
                    _writer.setPdfVersion(PdfWriter.PDF_VERSION_1_4);
                    _writer.setPDFXConformance(PdfWriter.PDFA1B);
                    outi = new PdfDictionary(PdfName.OUTPUTINTENT);
                    outi.put(PdfName.OUTPUTCONDITIONIDENTIFIER, new PdfString("sRGB IEC61966-2.1"));
                    outi.put(PdfName.INFO, new PdfString("sRGB IEC61966-2.1"));
                    outi.put(PdfName.S, PdfName.GTS_PDFA1);

                    String ICCFile = clsStaticData.getContextPath() + "/apps/ais/conf/ICCProfile/";
                    
                    ICCFile +=  ICC_RGB_FileName;
                    ICC_Profile icc = ICC_Profile.getInstance(new FileInputStream(ICCFile));
                    ib = new PdfICCBased(icc);
                    ib.remove(PdfName.ALTERNATE);
                }

		        if ( _preventPrint && (_smartFile == null)) {
		            //si smart file, l'encryption est faite lors du passage suivant
					_writer.setEncryption( null, null, /*PdfWriter.AllowPrinting|PdfWriter.AllowCopy|*/PdfWriter.ALLOW_SCREENREADERS, PdfWriter.STANDARD_ENCRYPTION_40);
		        }
				// step 3: we open the document
				_document.open();


                if (_pdfA_pdfX && (outi != null)) {
                    outi.put(PdfName.DESTOUTPUTPROFILE, _writer.addToBody(ib).getIndirectReference());
                    _writer.getExtraCatalog().put(PdfName.OUTPUTINTENTS, new PdfArray(outi));
                    _writer.createXmpMetadata();
                }

			}



		    // adding the content
		    PdfContentByte cb = _writer.getDirectContent();

			// step 4: we add content
			PdfImportedPage page;
			for (int i = 0; i < n;) {
				++i;
				page = _writer.getImportedPage(reader, i);

				// get PageSize to ensure landscape/portrait is kept
				// also look at rotation tag then we HAD TO use getPageSizeWithRotation
				// instead of getPageSize
				Rectangle gle = reader.getPageSizeWithRotation(i);
				int rotation = reader.getPageRotation(i);

				_document.setPageSize( gle);
				_document.newPage();

                float[] matf = new float[6];
                if (rotation == 90) {
                    matf[0] = 0;
                    matf[1] = -1f;
                    matf[2] = 1f;
                    matf[3] = 0;
                    matf[4] = 0;
                    matf[5] = gle.getHeight();
                    // use transformation matrix to rotate imported page according 'rotation' value
                    // cb.addTemplate(page, 0, -1f, 1f, 0, 0, gle.getHeight());
                }
                else if (rotation == 270) {
                    matf[0] = 0;
                    matf[1] = 1f;
                    matf[2] = -1f;
                    matf[3] = 0;
                    matf[4] = gle.getWidth();
                    matf[5] = 0;
                    // use transformation matrix to rotate imported page according 'rotation' value
                    // cb.addTemplate(page, 0, 1f, -1f, 0, gle.getWidth(), 0);
                }
                else {
                    matf[0] = 1f;
                    matf[1] = 0;
                    matf[2] = 0;
                    matf[3] = 1f;
                    matf[4] = 0;
                    matf[5] = 0;
                    // cb.addTemplate(page, 1f, 0, 0, 1f, 0, 0);
                }
                cb.addTemplate(page, matf[0], matf[1], matf[2], matf[3], matf[4], matf[5]);

                //copy text annotation on destination
                PdfDictionary pageannot = reader.getPageN(i);
                PdfArray annots = null;
                annots = pageannot.getAsArray(PdfName.ANNOTS);

                if (annots != null) {
                    if (annots.isArray()) {
                        for( int p = 0; p < annots.size(); p++) {
                            PdfIndirectReference ir = annots.getAsIndirectObject(p);
                            // ir type = 10
                            PdfDictionary pdfAnnot = (PdfDictionary)PdfReader.getPdfObject(ir);

                            // pdfAnnot type = 6
                            PdfObject name = null;
                            PdfObject subtype = null;
                            if(pdfAnnot!=null){
                                name = pdfAnnot.get(PdfName.NAME);
                                subtype = pdfAnnot.get(PdfName.SUBTYPE);
                            }
                            boolean copy_it = false;
                            if ((name != null) && (subtype != null)) {
                                if ("/Comment".equals(name.toString())) {
                                    if ("/Text".equals(subtype.toString())) {
                                        copy_it = true;
                                    }
                                }
                            }
                            if (copy_it) {
                                String content = "";
                                float[] pos = {0, 0, 0, 0};
                                String title = "";
                                PdfString ocontent = (PdfString)pdfAnnot.get(PdfName.CONTENTS);
                                if (ocontent != null) {
                                    content = ocontent.toString();
                                }
                                PdfString otitle = (PdfString)pdfAnnot.get(PdfName.TITLE);
                                if (otitle != null) {
                                    title = otitle.toString();
                                }
                                PdfArray orect = (PdfArray)pdfAnnot.get(PdfName.RECT);
                                if (orect.isArray() && (orect.size() == 4)) {
                                    pos[0] = orect.getAsNumber(0).floatValue();
                                    pos[1] = orect.getAsNumber(1).floatValue();
                                    pos[2] = orect.getAsNumber(2).floatValue();
                                    pos[3] = orect.getAsNumber(3).floatValue();
                                }

                                Rectangle rect = new Rectangle(pos[0], pos[1], pos[2], pos[3]);
                                PdfAnnotation pdfan = PdfAnnotation.createText(_writer, rect, title, content, false, "Comment");
                                _writer.addAnnotation(pdfan);
                            } else {
                                if (PdfName.LINK != subtype && pdfAnnot!=null) {
                                    PdfArray orect = (PdfArray)pdfAnnot.get(PdfName.RECT);
                                    float[] pos = {0, 0, 0, 0};
                                    if (orect.isArray() && (orect.size() == 4)) {
                                        pos[0] = orect.getAsNumber(0).floatValue();
                                        pos[1] = orect.getAsNumber(1).floatValue();
                                        pos[2] = orect.getAsNumber(2).floatValue();
                                        pos[3] = orect.getAsNumber(3).floatValue();
                                    }
                                    
                                    PdfAnnotation annotation = new PdfAnnotation(_writer, new Rectangle(pos[0], pos[1], pos[2], pos[3]));
                                    annotation.put(PdfName.SUBTYPE, subtype);
                                    if (pdfAnnot.get(PdfName.CONTENTS) != null) {
                                        annotation.put(PdfName.CONTENTS, pdfAnnot.get(PdfName.CONTENTS));
                                    }
                                    if (pdfAnnot.get(PdfName.BORDER) != null) {
                                        annotation.put(PdfName.BORDER, pdfAnnot.get(PdfName.BORDER));
                                    } else {
                                        if (subtype.equals(PdfName.SQUARE)) {
                                            annotation.put(PdfName.BORDER, new PdfBorderArray(0, 0, 1));
                                        } else {
                                            annotation.put(PdfName.BORDER, new PdfBorderArray(0, 0, 0));
                                        }
                                    }
                                    if (pdfAnnot.get(PdfName.TITLE) != null) {
                                        annotation.put(PdfName.TITLE, pdfAnnot.get(PdfName.TITLE));
                                    }
                                    if (pdfAnnot.get(PdfName.NAME) != null) {
                                        annotation.put(PdfName.NAME, pdfAnnot.get(PdfName.NAME));
                                    }
                                    if (pdfAnnot.get(PdfName.DS) != null) {
                                        annotation.put(PdfName.DS, pdfAnnot.get(PdfName.DS));
                                    }
                                    if (pdfAnnot.get(PdfName.AS) != null) {
                                        annotation.put(PdfName.AS, pdfAnnot.get(PdfName.AS));
                                    }
                                    if (pdfAnnot.get(PdfName.TYPE) != null) {
                                        annotation.put(PdfName.TYPE, pdfAnnot.get(PdfName.TYPE));
                                    }
                                    if (pdfAnnot.get(PdfName.T) != null) {
                                        annotation.put(PdfName.T, pdfAnnot.get(PdfName.T));
                                    }
                                    if (pdfAnnot.get(PdfName.C) != null) {
                                        annotation.put(PdfName.C, pdfAnnot.get(PdfName.C));
                                    }
                                    if (pdfAnnot.get(PdfName.QUADPOINTS) != null) {
                                        annotation.put(PdfName.QUADPOINTS, pdfAnnot.get(PdfName.QUADPOINTS));
                                    }
                                    if (pdfAnnot.get(PdfName.RC) != null) {
                                        annotation.put(PdfName.RC, pdfAnnot.get(PdfName.RC));
                                    }
                                    if (pdfAnnot.get(PdfName.DA) != null) {
                                        annotation.put(PdfName.DA, pdfAnnot.get(PdfName.DA));
                                    }
                                    if (pdfAnnot.get(PdfName.M) != null) {
                                        annotation.put(PdfName.M, pdfAnnot.get(PdfName.M));
                                    }
                                    if (pdfAnnot.get(PdfName.CREATIONDATE) != null) {
                                        annotation.put(PdfName.CREATIONDATE, pdfAnnot.get(PdfName.CREATIONDATE));
                                    }
                                    if (pdfAnnot.get(PdfName.NM) != null) {
                                        annotation.put(PdfName.NM, pdfAnnot.get(PdfName.NM));
                                    }
                                    if (pdfAnnot.get(PdfName.F) != null) {
                                        annotation.put(PdfName.F, pdfAnnot.get(PdfName.F));
                                    }
                                    if (pdfAnnot.get(PdfName.I) != null) {
                                        annotation.put(PdfName.I, pdfAnnot.get(PdfName.I));
                                    }
                                    _writer.addAnnotation(annotation);
                                    
                                }
                            }
                        }
                    }
                }

                // adding an annotation to the first page
		        if ( i == 1) {
		        	float annot_size = 25f;
		        	float annot_padd = 10f;
		        	if ((annotations != null) && (annotations.length > 0)) {
		        		float height = page.getHeight();
		        		float step  = (height * 0.9f) / annotations.length ;
		        		float start = annot_padd + annot_size  ;
		        		for (int j = 0; j < annotations.length; j++) {
		        			float ordonne = start + (j * step);
		 		            Rectangle rect = new Rectangle(annot_padd, ordonne, annot_padd+annot_size, annot_padd+annot_size+ordonne);
		 		            String text   = annotations[j].getAnnText();
		 		            String datecree = annotations[j].getAnnDateCre();
		 		            String type = annotations[j].getAnnType();
		 		            String user = annotations[j].getAnnUser();
		 		            String title = datecree + " - " + user;
		 		            if (type != null) {
			 		            if (type.startsWith("role:")) {
				 		            title += " [" + type.substring(5) + "]";
			 		            }
			 		            else if (type.equalsIgnoreCase("private")) {
				 		            title += " * privé *";
			 		            }
		 		            }

				            PdfAnnotation pdfan = PdfAnnotation.createText(_writer, rect, title, text, false, "Comment");
				            _writer.addAnnotation(pdfan);
						}
		        	}
		        }
			}

	        log ("copyToWriter done at " + (System.currentTimeMillis() - _timeTrack) + " ms");
		}
	}

    public void sendResult(OutputStream out) throws Exception {
        try {
            if ( _document != null) {
                //addAllBookmarks
                if ( ! _master.isEmpty()) {
                    _writer.setOutlines( _master );
                }
                _document.close();
            }
        }
        finally {
            flushSmartOut(out);
            clean();
        }
    }




	public int merge(OutputStream out, Annotation[] annotations) throws Exception {
		int retour = -1;
        log ("merge start at " + (System.currentTimeMillis() - _timeTrack) + " ms");

        for (int i=0; i < _uriList.size(); i++) {
            retour = processFile( _uriList.get(i), out, annotations);
        }
        sendResult(out);

        log ("merge end at " + (System.currentTimeMillis() - _timeTrack) + " ms");
		return retour;
    }



//
//	public static void main(String[] args) throws Exception {
//	    convertPDFA merg = new convertPDFA();
//	    FileOutputStream fout = new FileOutputStream("c:/file3.pdf");
//	    merg.merge("c:/file1.jp2", fout );
//	    fout.flush();
//	    fout.close();
//	}

	private void log(String msg) {
        if ( clsStaticData.log4jDebugLevel <= Priority.DEBUG_INT) {
        	clsStaticData.tra.debug("+=> " + msg);
        }
	}

    public void setStamp(String msg) {
        if (_stamp == null) {
            _stamp = new Stamp();
        }
        PDFTextStamp tstamp = new PDFTextStamp(msg);
        //auto-adaptive fontSize : works for text having length from 1 to 50
        //on A4 documents
        float fontSize = tstamp.getFontSize();
        int length = msg.length();
        float factor = (100f/(30f+(length*2)));
        tstamp.setFontSize(fontSize*factor);
        tstamp.setFillOpacity( 0.5f);

        _stamp.addItem( tstamp);
    }

    public void setCredit(String msg) {
        if (_stamp == null) {
            _stamp = new Stamp();
        }
        PDFTextCredit tstamp = new PDFTextCredit(msg);

        _stamp.addItem( tstamp);
    }

    public void setStamp(iPDFStamp stamp) {
        _stamp = new Stamp();
        _stamp.addItem( stamp);
    }

    public class Stamp extends PdfPageEventHelper {

        /** The Image used as watermark. */
        //        protected Image _image = null;
        //        protected String   _text  = null;
        protected BaseFont _bf            = null;
        protected Vector<iPDFStamp>   _vt = new Vector<iPDFStamp>();
        private int totalPage;

        /**
         * @see com.lowagie.text.pdf.PdfPageEvent#onOpenDocument(com.lowagie.text.pdf.PdfWriter,
         *      com.lowagie.text.Document)
         */
        public void onOpenDocument(PdfWriter writer, Document document) {
            try {
                _bf = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.EMBEDDED);
            }
            catch (DocumentException e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            catch (IOException e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
        }

        public void setTotalPage( int n) {
            totalPage = n;
        }

        public void addItem(iPDFStamp st) {
            try {
                _vt.add(st);

            } catch (Exception e) {
                throw new ExceptionConverter(e);
            }
        }


        /**
         * @see com.lowagie.text.pdf.PdfPageEvent#onStartPage(com.lowagie.text.pdf.PdfWriter,
         *      com.lowagie.text.Document)
         */
        public void onStartPage(PdfWriter writer, Document document) {
        }

        /**
         * @see com.lowagie.text.pdf.PdfPageEvent#onEndPage(com.lowagie.text.pdf.PdfWriter,
         *      com.lowagie.text.Document)
         */
        public void onEndPage(PdfWriter writer, Document document) {

            if (_vt != null) {
                Iterator<iPDFStamp> it = _vt.iterator();
                int current = writer.getCurrentPageNumber();
                while (it.hasNext()) {
                    iPDFStamp st = it.next();

                    try {
                        st.onEndPage( writer, document, current, totalPage) ;
                    } catch (DocumentException e) {
                        es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                    } catch (IOException e) {
                        es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                    }
                }
            }
        }

        /**
         * @see com.lowagie.text.pdf.PdfPageEvent#onCloseDocument(com.lowagie.text.pdf.PdfWriter,
         *      com.lowagie.text.Document)
         */
        public void onCloseDocument(PdfWriter writer, Document document) {
        }

    }
    public static void main(String[] args) {
//      aisPDFMerger merger = new aisPDFMerger();
      aisPDFMerger merger = new aisPDFMerger(false,true);


    for (int i = 0; i < 100; i++) {
        merger.addUri("D:\\temp\\IMAGES\\paysages.pdf");
    }
//    File f = new File("D:\\temp\\IMAGES\\paysages_Concat_pdfMergerOld.pdf");
    File f = new File("D:\\temp\\IMAGES\\paysages_Concat_pdfMergerTrue.pdf");
    try{
        FileOutputStream out = new FileOutputStream(f);
        merger.merge(out, null);
        out.close();

        /*  Watermark(Image image, float offsetX, float offsetY)

      Watermark w = new Watermark();
      document.add(w);*/
    }
    catch(Exception e  ){
        es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
    }
  }
    
    @Override
    public void forceExtension(String forcedExtension) {
        _forcedExtension = forcedExtension;
        
    }

//      public static void main(String[] args) {
//          {
//          PdfReader reader;
//          Document document = new Document();
//          try {
////              PdfCopy copy = new PdfCopy(document, new
////                                                   FileOutputStream("D:\\temp\\IMAGES\\paysages_Concat.pdf"));
//              PdfSmartCopy copy = new PdfSmartCopy(document, new
//                                                   FileOutputStream("D:\\temp\\IMAGES\\paysages_Concat_smart.pdf"));
//              document.open();
//              for (int u = 0; u < 50; u++) {
//                  reader = new PdfReader("D:\\temp\\IMAGES\\paysages.pdf");
//                  for (int i = 0; i < reader.getNumberOfPages(); i++) {
//                      copy.addPage(copy.getImportedPage(reader, i+1));
//                  }
//              }
//          } catch (DocumentException de) {
//              System.err.println(de.getMessage());
//          } catch (IOException ioe) {
//              System.err.println(ioe.getMessage());
//          }
//          document.close();
//      }
//    }

}

