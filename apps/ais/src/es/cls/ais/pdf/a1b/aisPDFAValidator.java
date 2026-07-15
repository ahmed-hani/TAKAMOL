package es.cls.ais.pdf.a1b;

import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;

import edu.harvard.hul.ois.jhove.Message;
import edu.harvard.hul.ois.jhove.RepInfo;
import edu.harvard.hul.ois.jhove.module.PdfModule;
import edu.harvard.hul.ois.jhove.module.pdf.AProfile;
import es.cls.core.clsStaticData;

public class aisPDFAValidator {

    List<String> messages;

	public aisPDFAValidator() {
		super();
		messages = null;
    }

    public List<String> getMessages() {
        return messages;
    }

    public boolean checkPDFA1b(String filePath) {
		boolean ret = false;
		messages = new ArrayList<String>();

		try {
			PdfModule pdfModule = new PdfModule();

			RandomAccessFile raf = new RandomAccessFile(filePath, "r");


			RepInfo ri = new RepInfo("file:///");
			pdfModule.parse(raf, ri);
			AProfile prof = new AProfile(pdfModule);

			ret = prof.satisfiesThisProfile();

			boolean mbc = pdfModule.mayBePDFACompliant ();
			if (!ret && mbc) {
                messages.add("Could be PDF/A compliant but has structural errors : ");
			}

			List<Message> lm = ri.getMessage();
			if (lm != null) {
			    for(Message m :lm) {
			        String mmm = m.getMessage();
			        if ( m.getSubMessage() != null) {
			            mmm += " (" +m.getSubMessage()+ ")";
			        }
			        messages.add(mmm);
			    }
			}

		} catch (Exception e) {
			clsStaticData.tra.error("", e);
		}
		return ret;
	}


	/***************************************************************************
	 * MAIN ENTRY POINT.
	 **************************************************************************/

	public static void main(String[] args) throws Exception {
		String fp = "d:/result.pdf";

		aisPDFAValidator val = new aisPDFAValidator();

		boolean compliant = val.checkPDFA1b(fp);
		System.out.println( fp + " PDFACompliant b ? " + compliant);

		fp = "D:/DEV/workspace/PDFA_validation/desDocuments20mo.pdf";
		compliant = val.checkPDFA1b(fp);
		System.out.println( fp + " PDFACompliant b ? " + compliant);

		fp = "D:/DEV/workspace/PDFA_validation/desDocuments40mo.pdf";
		compliant = val.checkPDFA1b(fp);
		System.out.println( fp + " PDFACompliant b ? " + compliant);

		fp = "D:/result40.pdf";
		compliant = val.checkPDFA1b(fp);
		System.out.println( fp + " PDFACompliant b ? " + compliant);

	}
}
