package es.cls.ais.tiff;

import java.awt.image.RenderedImage;
import java.util.Iterator;

import es.cls.uri.ESURI;

public abstract class MultipageFile implements Iterator<RenderedImage> {
    int    pageCount;

    int    pageCur;

    String uri;

    ESURI origUri;
    
    aisTiffMerger merger;

    protected MultipageFile() {
        pageCur = 0;
        merger = null;
    }
    @SuppressWarnings("unused")
    public static MultipageFile getInstance( ESURI esuri, String uri, aisTiffMerger merger) {
        return null;
    }
    
    public void setMerger(aisTiffMerger merger) {
        this.merger = merger;
    }

    public void setOrigUri(ESURI uri) {
        origUri = uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
        pageCount = getPageCount();
        pageCur = 0;
    }

    public boolean hasNext() {
        //
        return (pageCur < pageCount);
    }

    public RenderedImage next() {
        //
        RenderedImage ret = getPage(pageCur);

        // here appli masks
        if (merger != null) {
            if (merger.hasMask(uri, pageCur)) {
                ret = merger.MaskRegion(origUri.toString(), pageCur, ret);
            }
        }

        pageCur++;
        return ret;
    }


    public abstract int getPageCount();

    protected void setPageCount(int pageCount) {
        this.pageCount = pageCount;
    }

    public abstract RenderedImage getPage(int pageNumber);

    public void remove() {
        //

    }

    public abstract void close();

}
