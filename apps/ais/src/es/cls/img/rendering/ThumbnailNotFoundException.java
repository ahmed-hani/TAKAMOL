package es.cls.img.rendering;

public class ThumbnailNotFoundException extends DocumentNotFoundException {
    private static final long serialVersionUID = -1544834786165347240L;

    public ThumbnailNotFoundException(String ref) {
        super(ref);
    }
}