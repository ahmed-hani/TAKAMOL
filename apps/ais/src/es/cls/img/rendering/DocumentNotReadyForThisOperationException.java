package es.cls.img.rendering;

public class DocumentNotReadyForThisOperationException extends Exception {
    private static final long serialVersionUID = -1l;

    public DocumentNotReadyForThisOperationException(String ref) {
        super(ref);
    }
}