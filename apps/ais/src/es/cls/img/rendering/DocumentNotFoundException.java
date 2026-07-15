package es.cls.img.rendering;

public class DocumentNotFoundException extends Exception {
    private static final long serialVersionUID = 3038328436376771951L;

    public DocumentNotFoundException(String ref) {
        super(ref);
    }
}