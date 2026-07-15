package es.gwt.shared.ais;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import es.gwt.shared.ais.Annotation.Type;

public class Document  implements Serializable {
    
    private String uri;
    private String label;
    
    private Page bookMarkedPage;
    private Page currentPage;
    private ArrayList<Page> pages;
    
    
    public Document() {
        super();
    }
    
    public Document(String uri) {
       pages = new ArrayList<Page>();
       this.uri = uri;
    }
    

   

    

    public String getUri() {
        return uri;
    }




    public void setUri(String uri) {
        this.uri = uri;
    }


    


    public Page getBookMarkedPage() {
        Page bp = bookMarkedPage;
        if (bp == null) {
            bp = getFirstPage();
        }
        return bp;
    }

    public void setBookMarkedPage(Page bookMarkedPage) {
        this.bookMarkedPage = bookMarkedPage;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public List<Page> getPages() {
        return pages;
    }

    
    
    public void addPage(Page page) {
        page.setIndex(pages.size());
        page.setDocument(this);
        this.pages.add(page);
        
    }
   

    public List<Annotation> getAnnotations(int pageNumber) {
        return getPage(pageNumber).getAnnotations();
    }

   



    public Page getFirstPage() {
        return getPageAndInitCurrent(0);
    }

    
    public Page getLastPage() {
        Page p = getPageAndInitCurrent(pages.size()-1);
        return p;
    }




    public Page getPreviousPage() {
        Page cp = getCurrentPage();
        int previousIndex = cp.getIndex();
        previousIndex--;
        return getPageAndInitCurrent(previousIndex);
    }
    
    public Page getNextPage() {
        Page cp = getCurrentPage();
        int nextIndex = cp.getIndex();
        nextIndex++;
        return getPageAndInitCurrent(nextIndex);
    }



    public Page getCurrentPage() {
        return currentPage;
    }

    
      

    public Page getPage(int index) {
        Page page = _getPage(index);
        
        return page;
    }
    
    
    private Page getPageAndInitCurrent(int index) {
        Page page = getPage(index);
        if (page!= null) {
            currentPage = page;
        }
        return page;
    }
    
    
    public Page _getPage(int index) {
        Page page = null;
        if (index>=0 && index<pages.size()) {
            page = pages.get(index);
        }
        return page;
    }




    public int getCount() {
        return pages.size();
    }




    public List<Annotation> getAnnotations() {
        List<Annotation> annots = new ArrayList<Annotation>();
        for (Page page : getPages()) {
            annots.addAll(page.getAnnotations());
        }
        return annots;
    }

    
    public Annotation getAnnotation(String id) {
        Annotation annot = null;
        for (Page page : getPages()) {
            annot = page.getAnnotation(id);
            if (annot!=null) {
                break;
            }
        }
        return annot;
    }



    public void addAllAnnotations(List<Annotation> annots, String usercode) {
        for (Page page : getPages()) {
            page.getAnnotations().clear();
        }
        
        for (Annotation annot : annots) {
            Page p = getPage(annot.getPageIndex());
            if (p!= null) {
                if (annot.getType() == Type.BOOKMARK) { 
                    if (annot.getUsercode().equals(usercode)) {
                        bookMarkedPage = p;
                    }
                }
                p.addAnnotation(annot);
            }
            
        }
    }

    public boolean replaceAnnotation(Annotation annot) {
        boolean find = false;
        for (Page page : getPages()) {
            find = page.replaceAnnotation(annot);
            if (find) {
                break;
            }
        }
        return find;
    }

    public void setCurrentPage(Page page) {
        if (page == null) {
            this.currentPage = null;
        }
        else {
            this.currentPage =  getPage(page.getIndex());
        }
        
    }




    

    
   



    




   




    



   

}
