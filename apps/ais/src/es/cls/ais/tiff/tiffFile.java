package es.cls.ais.tiff;

import java.awt.image.RenderedImage;

import es.cls.ais.aisJai;
import es.cls.uri.ESURI;

public class tiffFile extends MultipageFile {
    aisJai ais;

    protected tiffFile () {
        super();
        ais = new aisJai();
    }

    public static MultipageFile getInstance(ESURI esuri, String luri, aisTiffMerger merger) {
        tiffFile f = new tiffFile();
        f.setOrigUri(esuri);
        f.setMerger(merger);
        f.setUri(luri);
        return f;
    }

    public void setUri(String uri) {
        try {
            ais.setPictureLocation(uri);
            if ( ais.loadFromFile(uri,1) != -1) {
                setPageCount(ais.getMaxPage());
            }
            super.setUri(uri);
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
    }
    @Override
    public RenderedImage getPage(int pageNumber) {
        if (pageNumber < getPageCount() ) {
            try {
                ais.loadPicture(pageNumber+1);
                return ais.getPicture();
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
        }
        return null;
    }

    @Override
    public int getPageCount() {
        return super.pageCount;
    }
    public void close() {
        //;
    }

}
