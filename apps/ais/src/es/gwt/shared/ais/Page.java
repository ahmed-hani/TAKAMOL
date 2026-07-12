package es.gwt.shared.ais;

import java.io.Serializable;

public class Page  implements Serializable{
    
    private boolean temporary;
    
    private int index;
    
    private String title;
    
    private String uri;
    
    private String thumbUri;
    
    private int width;
    
    private int height;
    
    private Document document;
    
    
    
    private Annotations annotations;
    

    public Page() {
        super();
        annotations =  new Annotations();
    }

    public Page(String uri, String thumbUri, int width, int height) {
        this();
        this.uri = uri;
        this.thumbUri = thumbUri;
        this.width = width;
        this.height = height;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    

    public boolean isTemporary() {
        return temporary;
    }
    
    

    public void setTemporary(boolean temporary) {
        this.temporary = temporary;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public String getThumbUri() {
        return thumbUri;
    }

    public void setThumbUri(String thumbUri) {
        this.thumbUri = thumbUri;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    
    
    
    public Document getDocument() {
        return document;
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    public Annotations getAnnotations() {
        return annotations;
    }

    public void setAnnotations(Annotations annotations) {
        this.annotations = annotations;
    }
    
    public Annotation getCurrentAnnotation() {
        return this.annotations.getCurrentAnnotation();
    }

    public void setCurrentAnnotation(Annotation currentAnnotation) {
        this.annotations.setCurrentAnnotation(currentAnnotation);
    }

    public void addAnnotation(Annotation annotation) {
        annotation.setPageIndex(this.getIndex());
        annotations.add(annotation);
    }

    public Annotation getAnnotation(String id) {
        return annotations.get(id);
        }

    public void removeAnnotation(Annotation annot) {
        annotations.removeAnnotation(annot);
        
    }
    
    public boolean replaceAnnotation(Annotation annot) {
        return annotations.replaceAnnotation(annot);
    }

        



    

    
}
