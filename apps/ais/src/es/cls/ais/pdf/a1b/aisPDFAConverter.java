
package es.cls.ais.pdf.a1b;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

import es.cls.ais.pdf.aisPDFMerger;

public class aisPDFAConverter {
	public final static java.lang.String aisPDFAConverter_csRevision = "$Revision: 1.1 $";
	public final static java.lang.String aisPDFAConverter_csDate     = "$Date: 2017/06/21 08:12:17 $";

	private File  		_pdfFile;

	public aisPDFAConverter( File fileToConvert){
		_pdfFile = fileToConvert;
	}

	/**
	 * @param out converted document
	 */
	public void convertToPDFA1B(OutputStream out) throws Exception {
	    
      aisPDFMerger ais = new aisPDFMerger(true, false);
      ais.addUri(_pdfFile.getCanonicalPath());
      ais.merge(out);
      out.flush();
      out.close();
      
	}

	public static void main(String[] args) throws Exception {
		aisPDFAConverter conv = new aisPDFAConverter(new File("D:/DEV/workspace/PDFA_validation/desDocuments40mo.pdf"));
		FileOutputStream f = new FileOutputStream("d:/result40.pdf");
		conv.convertToPDFA1B(f);
	}
}
