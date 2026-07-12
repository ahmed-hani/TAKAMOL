
package es.cls.ais.pdf;

import java.io.File;
import java.io.OutputStream;

import com.aspose.pdf.Document;

import es.cls.aspose.AsposeLicence;
import es.cls.core.clsStaticData;
import es.cls.core.tools.MiscTool;
import es.cls.doc.transform.itemSet;

/**
 * <br/>$Revision: 1.1 $
 * <br/>$Date: 2017/06/21 08:12:50 $
 */

public class aisPDFSplitter {



	private File  		_pdfFile;
	private boolean     _excludedPageMode;

	public aisPDFSplitter( File fileToSplit){
		_pdfFile = fileToSplit;
		_excludedPageMode = false;
	}

	/**
	 * return the page in range ( pageStart - pageEnd) of document
	 * notes : pageStart starts with '1', pageEnd is not included
	 * @param pageStart
	 * @param pageEnd  (not included)
	 * @param out
	 */
	public void split(int pageStart, int pageEnd, OutputStream out) throws Exception {
		extract( new itemSet( pageStart + "-" + (pageEnd-1)), out);
	}


	public void setExcludedPageMode(boolean mode) {
	    _excludedPageMode = mode;
	}

    /**
     * return the page in range ( pageStart - pageEnd) of document
     * @param set set of pages i.e. new itemSet("1,3,6-9")
     * @param out
     */
    public void extract(itemSet set, OutputStream out) throws Exception {
        AsposeLicence.loadPdfLicense();

        Document pdfOriginal = null;
        try {
            pdfOriginal = new Document(_pdfFile.getCanonicalPath());
            // we retrieve the total number of pages
            int numPages = pdfOriginal.getPages().size();

            int pageStart = set.getFirst();
            int pageEnd = set.getLast();

            pageStart = MiscTool.setInRange(pageStart, 1, numPages);
            pageEnd = MiscTool.setInRange(pageEnd, pageStart + 1, numPages);

            if (_excludedPageMode) {
                pageStart = 1;
                pageEnd = numPages;
            }

            // step 1: creation of a document-object
            Document document = new Document();
            // step 2: we add content
            for (int i = pageStart; i <= pageEnd; i++) {
                /**
                 * get pages listed in itemSet, except if excludedPageMode is active
                 * in this case get page not listed in itemSet
                 */
                if (set.contains(i) ^ _excludedPageMode) {
                    document.getPages().add(pdfOriginal.getPages().get_Item(i));
                    clsStaticData.tra.debug("Processed page " + i);
                }
            }
            // save the newly generated PDF file
            document.save(out);
            System.out.println("Split process completed successfully!");
        }
        finally {
            if (pdfOriginal != null) {
                pdfOriginal.freeMemory();
                pdfOriginal.dispose();
                pdfOriginal.close();
            }
        }
    }
	
	

}
