package es.cls.img.tools.tool.transform;

import java.awt.image.BufferedImage;
import java.io.File;

public interface ITransform {

    public BufferedImage transform(File f, int page, BufferedImage bi);

}
