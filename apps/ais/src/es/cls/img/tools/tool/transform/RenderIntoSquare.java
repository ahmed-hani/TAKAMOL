package es.cls.img.tools.tool.transform;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;

import es.cls.img.Toolbox;

public class RenderIntoSquare implements ITransform {

    public static final String NAME = "resize";

    private int                maxSize;

    public RenderIntoSquare() {
        this.maxSize = -1;
    }

    public RenderIntoSquare(int maxSize) {
        this.maxSize = maxSize;
    }

    @Override
    public BufferedImage transform(File f, int page, BufferedImage bi) {
        int w = bi.getWidth();
        int h = bi.getHeight();
        if (maxSize < 1) {
            maxSize = (w > h) ? w : h;
        }
        BufferedImage img = new BufferedImage(maxSize, maxSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();

        int targetWidth = (w > h) ? maxSize : (maxSize * w / h);
        int targetHeight = (w > h) ? (maxSize * h / w) : maxSize;

        int x = (w > h) ? 0 : ((maxSize - targetWidth) / 2);
        int y = (w > h) ? ((maxSize - targetHeight) / 2) : 0;

        try {
            BufferedImage tmp = new Toolbox().getScaledInstance(bi, targetWidth, targetHeight);
            g2d.drawImage(tmp, x, y, null);
        }
        catch (Exception e) {
            
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }

        return img;
    }

}
