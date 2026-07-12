
package es.cls.ais.pdf;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;

import es.cls.ais.maxpdf.MaxPDF;
import es.cls.ais.maxpdf._DMaxPDF;
import es.cls.core.clsStaticData;
import ezjcom.JComException;
import ezjcom.JComMTA;

public class aisPDFCom {


	private MaxPDF 		_maxpdf;
	private _DMaxPDF 	_mpdf;

	public aisPDFCom(){
		super();
		try {
			JComMTA.initMTA();
			_maxpdf = new MaxPDF(false);
			_mpdf  = _maxpdf.get_DMaxPDF();
		}
		catch(JComException e){
			clsStaticData.tra.info(e.getMessage());
		}
	}
	
	public void setFileName(String FileName) {
		try {
			_mpdf.setFileName(FileName);
		}
		catch (JComException e){
			clsStaticData.tra.info(e.getMessage());
			clsStaticData.tra.debug(e.toString());
		}
	}
	
	public String getFileName() {
		 String file=null;
		 try {
			 file = _mpdf.getFileName();
		 }
		 catch (JComException e){
			clsStaticData.tra.info(e.getMessage());
			clsStaticData.tra.debug(e.toString());
		 }
		 return file;
	}
	
	public String getXMLHighlight(int page,String words){
		String retour = null;
		
		File tmpFile = null;
		try {
			tmpFile = File.createTempFile("Highlight",".xml");
			if ( _mpdf.CreateHighlightFile(page,words,0,0,tmpFile.getAbsolutePath())==1){
			    
				BufferedReader in = null;
                StringBuffer strbuf = new StringBuffer(1024);
				
				try {
				    FileInputStream f = new FileInputStream(tmpFile);
				    in = new BufferedReader(new InputStreamReader(f));
				    
                    String lineread = null;
                    while ((lineread = in.readLine()) != null) {
                        strbuf.append(lineread);
                        strbuf.append("\n");
                    }
                }
                catch (Exception e) {
                    es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                }
				finally {
                    if (in != null) {
                        in.close();
                    }
				}
				retour = strbuf.toString();
			}			
		}
		catch(Exception e){
			clsStaticData.tra.info(e.getMessage());
			clsStaticData.tra.debug(e.toString());
		}
		finally {
		    if (tmpFile != null) {
		        tmpFile.delete();
		    }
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
			_mpdf.__release();
		}
		catch (Exception e){
			clsStaticData.tra.info(e.getMessage());
		}
	}

}
