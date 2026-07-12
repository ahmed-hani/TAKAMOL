package es.cls.img.rendered;

public class RenderedDocument {

    public String         ref;

    public String         label;

    public RenderedPage[] pages;

    public boolean        underConstruction;

    public int            pageCount;

    // public Vector<Annotation> annotations;

    public RenderedDocument() {
        pages = new RenderedPage[0];
        underConstruction = false;
        // annotations = new Vector<>();
    }

    public String getRef() {
        return ref;
    }

    public void setRef(String ref) {
        this.ref = ref;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public RenderedPage[] getPages() {
        return pages;
    }

    public void setPages(RenderedPage[] pages) {
        this.pages = pages;
    }

    public RenderedPage getPage(int pageNumber) {
        try {
            return pages[pageNumber - 1];
        }
        catch (IndexOutOfBoundsException e) {
        }
        return null;
    }

    public void setPage(int pageNumber, RenderedPage page) {
        pages[pageNumber - 1] = page;
    }

    public boolean isUnderConstruction() {
        return underConstruction;
    }

    public void setUnderConstruction(boolean underConstruction) {
        this.underConstruction = underConstruction;
    }

    public int getPageCount() {
        return pageCount;
    }

    public void setPageCount(int pageCount) {
        this.pageCount = pageCount;
        if (pages.length < pageCount) {
            pages = new RenderedPage[pageCount];
        }

    }

    // public Vector<Annotation> getAnnotations() {
    // return annotations;
    // }
    //
    // public Vector<Annotation> getAnnotations(int pageNumber) {
    // Vector<Annotation> vt = new Vector<>();
    // for(Annotation ann : annotations) {
    // if (ann.getPageNumber() == pageNumber) {
    // vt.add(ann);
    // }
    // }
    // return vt;
    // }
    //
    // public void setAnnotations(Vector<Annotation> annotations) {
    // this.annotations = annotations;
    // }
    //

}
