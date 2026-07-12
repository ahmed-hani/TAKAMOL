package es.cls.img.rendering;

public class UnsupportedFormatException extends Exception {
    private static final long serialVersionUID = 2203662944791657992L;

    public UnsupportedFormatException(String ref) {
        super(ref);
    }
}