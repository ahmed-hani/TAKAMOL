package es.cls.img.tools.tool.transform;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;

import es.cls.core.clsStaticData;
import es.cls.img.Toolbox;
import es.cls.img.tools.reader.ImageIoReader;

public class RenderThumbnail extends RenderIntoSquare {

    // File icon = null;
    int           thumbMaxSize;

    BufferedImage buffIcon = null;

    public RenderThumbnail(int maxSize, String ext) throws Exception {
        this(maxSize, ext, maxSize);
    }

    public RenderThumbnail(int maxSize, String ext, int thumbMaxSize) throws Exception {
        super(maxSize);
        this.thumbMaxSize = thumbMaxSize;
        if ((ext != null) && (ext.length() > 0)) {
            InputStream inp = getInputStreamOfIcon(ext);
            buffIcon = (inp != null) ? new ImageIoReader().read(inp, "png", 1) : null;
            if (inp != null) {
                inp.close();
            }
        }
    }

    private InputStream getInputStreamOfIcon(String extension) {
        // default icon will be loaded as resource (in the same path as the class) : apps/ais/src/es/cls/img/tools/tool/transform
        // will be copied in the ais JAR or in WEB-INF/classes/es/cls/img/tools/tool/transform
        InputStream ret = this.getClass().getResourceAsStream("./doctype_" + extension + ".png");
        try {
            // search for the icon in icons/icon48
            ret = new FileInputStream(clsStaticData.getResource("icons/icon48/doctype_" + extension.toUpperCase() + ".png"));
        }
        catch (FileNotFoundException e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        if (ret == null) {
            clsStaticData.tra.error("icon not found : " + extension);
        }
        return ret;
    }

    @Override
    public BufferedImage transform(File f, int page, BufferedImage bi) {
        BufferedImage ret = super.transform(f, page, bi);
        Graphics2D g2d = ret.createGraphics();
        int w = ret.getWidth();
        int h = ret.getHeight();
        //String label = FileTool.getSuffix(f);

        double sizeTypeW = Math.min(w, thumbMaxSize);
        double sizeTypeH = Math.min(h, thumbMaxSize);
        try {
            if (buffIcon != null) {
                Toolbox tool;
                tool = new Toolbox();
                if ((buffIcon.getWidth() > sizeTypeW) || (buffIcon.getHeight() > sizeTypeH)) {
                    double ratio = Math.min((sizeTypeW / buffIcon.getWidth()), (sizeTypeH / buffIcon.getHeight()));
                    sizeTypeW = (buffIcon.getWidth() * ratio);
                    sizeTypeH = (buffIcon.getHeight() * ratio);
                    buffIcon = tool.getScaledInstance(buffIcon, (int) sizeTypeW, (int) sizeTypeH);
                }
                sizeTypeW = buffIcon.getWidth();
                sizeTypeH = buffIcon.getHeight();
            }
        }
        catch (Exception e) {
            
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }

        if (buffIcon != null) {
            g2d.drawImage(buffIcon, w - (int) sizeTypeW, h - (int) sizeTypeH, null);
        }
//        else {
//            int nieme = 7;
//            Font ff = new Font("Segoe UI", Font.PLAIN, w / nieme);
//            g2d.setFont(ff);
//            // get metrics from the graphics
//            FontMetrics metrics = g2d.getFontMetrics(ff);
//            // get the height of a line of text in this
//            // font and render context
//            int hgt = metrics.getHeight();
//            // get the advance of my text in this font
//            // and render context
//            int adv = metrics.stringWidth(label);
//            // Rectangle2D realRect = metrics.getStringBounds(label, g2d.create());
//
//            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
//
//            int pos = w * 19 / 20;
//            g2d.setColor(new Color(153, 153, 154));
//            g2d.drawString(label, pos - adv, w - (hgt / nieme+1));
//
//        }
        return ret;

    }
}
