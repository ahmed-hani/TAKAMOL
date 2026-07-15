package es.cls.img.rendering;

public class PageNotFoundException extends DocumentNotFoundException {
    private static final long serialVersionUID = -5265609157875323261L;

    public PageNotFoundException(String ref, String page) {
        super(ref + ", " + page);
    }
}