package es.cls.ais.tiff;

import java.awt.image.RenderedImage;

import es.cls.ais.pdf.aisPdfReader;
import es.cls.uri.ESURI;

public class pdfFile extends MultipageFile {

    aisPdfReader pdf;  
    
    public pdfFile () {
        super();
    }

    public static MultipageFile getInstance(ESURI esuri, String luri, aisTiffMerger merger) {
        pdfFile f = new pdfFile();
        f.setOrigUri(esuri);
        f.setMerger(merger);
        f.setUri(luri);
        return f;
    }

    @Override
    public void setUri(String uri) {
        pdf = new aisPdfReader(uri);  
        super.setUri(uri);
    }

    @Override
    public RenderedImage getPage(int pageNumber) {
        return pdf.getPdfPage(pageNumber+1, 1f);
    }

    @Override
    public int getPageCount() {
        return pdf.getNumPage();
    }
    
    public void close() {
        pdf.closePdfFile();
    }

}
