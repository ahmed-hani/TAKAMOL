package es.cls.ais.ocr;
import java.io.File;

import es.cls.ais.maxocr.MaxOcrDestType;
import es.cls.ais.maxocr.MaxOcrEngine;
import es.cls.ais.maxocr.MaxOcrExpFmt;
import es.cls.ais.maxocr.MaxOcrLangue;
import es.cls.ais.maxocr.MaxOcrSourceType;
import es.cls.ais.maxocr.Maxdoocr;
import es.cls.ais.maxocr._DMaxdoocr;
import ezjcom.JComException;
import ezjcom.JComMTA;

public class aisOcrCom  implements IAisOcr{

	private Maxdoocr 	_maxocr;
	private _DMaxdoocr 	_ocr;
	private int 		_langue;
	private boolean		_trace;

	public aisOcrCom(){
		super();
		try {
			JComMTA.initMTA();
			_maxocr = new Maxdoocr(false);
			_ocr  = _maxocr.get_DMaxdoocr();
			_langue = MAX_LNG_FRENCHENGLISH;
			_trace = false;

		}
		catch(JComException e){
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
		}
	}

	public void setTrace(boolean traceMode){
		_trace = traceMode;
	}

	public boolean getTrace(){
		return _trace;
	}

	public void setLanguage(int language){
		_langue = language;
	}

	public String aisDoOCRtoPdf(String filePath){
		String resultName;
		resultName = null;

		try {

			File dest   =  File.createTempFile("documentOcr",".pdf");
			resultName = dest.getAbsolutePath();
			_ocr.setOcrEngine( MaxOcrEngine.MAX_ENGINE_FREADERPRO);
			_ocr.OcrInitEngine((short)2);
			_ocr.setOcrAllowCorrection(false);
			_ocr.setOcrAllowChecking(false);
            // Property for engine 1, no need for FREADERPRO: _ocr.setOcrCheckAfter(false);
            // Property for engine 1, no need for FREADERPRO: _ocr.setOcrCheckDuring((short)0);
			_ocr.setOcrInterface(false);
			_ocr.setOcrInteractive(false);
	        _ocr.setOcrRemoveImage(false);
			_ocr.setOcrSrcPageNumber((short)0);
	        _ocr.setOcrSrcFile(new String(filePath));
			_ocr.setOcrSrcType(MaxOcrSourceType.MAX_FROMFILE);
	        _ocr.setOcrDstType(MaxOcrDestType.MAX_TOFILE);
			_ocr.setOcrDstFile(resultName);
			_ocr.setOcrExpFmt(MaxOcrExpFmt.MAX_EXP_PDF);
			_ocr.setOcrPdfBadTextAsPicture(true);
			_ocr.setOcrShowErr(false);
	        _ocr.setOcrLangue( MaxOcrLangue.intToEnumeratedValue(_langue));
	        _ocr.setOcrAutoOrientText(true);
			_ocr.OcrDoOcr();
			_ocr.OcrReinitEngine();
            dest.deleteOnExit();
		}
		catch (Exception e){
			if ( _trace ) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			}
			resultName = null;
		}

		return resultName;
	}

	public String aisDoOCR(String filePath) {
		StringBuffer result;
		String retour;
		retour = null;
		result = new StringBuffer(10000) ;

		try {
			_ocr.setOcrEngine( MaxOcrEngine.MAX_ENGINE_FREADERPRO);
			_ocr.OcrInitEngine((short)2);
			_ocr.setOcrAllowCorrection(false);
			_ocr.setOcrAllowChecking(false);
			// Property for engine 1, no need for FREADERPRO: _ocr.setOcrCheckAfter(false);
			// Property for engine 1, no need for FREADERPRO: _ocr.setOcrCheckDuring((short)0);
			_ocr.setOcrInterface(false);
			_ocr.setOcrInteractive(false);
	        _ocr.setOcrRemoveImage(false);
			_ocr.setOcrSrcPageNumber((short)0);
	        _ocr.setOcrSrcFile(new String(filePath));
			_ocr.setOcrSrcType(MaxOcrSourceType.MAX_FROMFILE);
	        _ocr.setOcrDstType(MaxOcrDestType.MAX_TOSTRING);
			_ocr.setOcrShowErr(true);
	        _ocr.setOcrLangue( MaxOcrLangue.intToEnumeratedValue(_langue));
	        _ocr.setOcrAutoOrientText(true);
			result.append(_ocr.OcrDoOcr());
			retour = result.toString();
			_ocr.OcrReinitEngine();

		}
		catch (Exception e){
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			retour = null;
		}

		return retour;
	}

    @Override
    protected void finalize() throws Throwable {
        try {
            release();
        }
        finally {
            super.finalize();
        }
    }

	public void release(){
		try{
			_ocr.__release();
		}
		catch (Exception e){
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
		}
	}

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		aisOcrCom ocr = new aisOcrCom();
		for (int i =0; i < 100; i++){
		    System.out.println( ocr.aisDoOCR("d:\\tmp\\demoBW.tif") );
		}
		ocr.release();
		ocr=null;
		System.gc();
		//System.exit(-1);

	}

}
