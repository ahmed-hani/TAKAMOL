/*
 * Created on 23 févr. 2005
 *
 * To change the template for this generated file go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
package es.cls.ais.ocr;

import com.asprise.util.ocr.OCR;

import es.cls.ais.AISInterface;
import es.cls.ais.AisParams;
import es.cls.ais.EsAis;
import es.cls.ais.EsAisDocument;
import es.cls.core.clsStaticData;

public class aisOCR implements IAisOcr {
	
	public final static java.lang.String aisOCR_csRevision = "$Revision: 1.1 $";
	public final static java.lang.String aisOCR_csDate     = "$Date: 2017/06/21 08:12:10 $";

	private AisParams 		_aisParams;
	private EsAis			_ais;
	private AISInterface	_picture;
	private boolean			_trace;
	
	public aisOCR(AisParams aisParams){
		_aisParams = aisParams;
		if (_aisParams == null){
			_aisParams = new AisParams();
		}
		_ais = new EsAis(_aisParams,null);
		_picture=null;
		_trace = false;
	}
	
	public void setTrace(boolean traceMode){
		_trace = traceMode;
	}
	
	public boolean getTrace(){
		return _trace;
	}
	
	public String aisDoOCRtoPdf(String filePath){
		clsStaticData.tra.info("this method is not implemented");
		return null;
	}
	public String aisDoOCR(String filePath){
		OCR jocr = new OCR();
		StringBuffer ocrText =new StringBuffer(10000);
		_aisParams = _ais.getAisParams();
		_aisParams.setLocation(filePath);
		_aisParams.setPage(1);
		_aisParams.setMaxAutoGray(0);
		_aisParams.setSecurity(false);
		_aisParams.setModeTrace("EZIDA");
		
		EsAisDocument document = _ais.viewAisDocument();
		
		if ( (_picture=document.getPicture())!=null){
			
			ocrText.append(jocr.recognizeCharacters(_picture.getAsBufferedImage()));
		    
			int maxpage = _picture.getMaxPage();
			if ( maxpage > 1) {
				for (int i=2; i < maxpage;i++){
				_aisParams.setPage(i);
				document = _ais.viewAisDocument();
				if ( (_picture=document.getPicture())!=null){
					ocrText.append(jocr.recognizeCharacters(_picture.getAsBufferedImage()));
					}
				}
			}
		}
		return ocrText.toString();

	}
	
	public static void main(String[] args) {
		AisParams aisParams;
		aisParams = new AisParams();
		aisParams.setSecurity(false);
		aisOCR ocr = new aisOCR(aisParams);
		System.out.println(ocr.aisDoOCR("d:\\tmp\\demoBW.tif"));
	}
}
