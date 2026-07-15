package es.cls.img.tools.reader;

import java.awt.image.BufferedImage;

import es.cls.img.rendered.RenderedPage;

public interface PreProcessImage {
    BufferedImage process(int pageNumber, BufferedImage source) throws Exception;

    void updateRenderedPage(int pageNumber, RenderedPage page);

}
