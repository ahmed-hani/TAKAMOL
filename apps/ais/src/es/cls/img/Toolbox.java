package es.cls.img;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Transparency;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Iterator;

import javax.imageio.ImageIO;

import es.cls.img.tools.reader.IReader;
import es.cls.img.tools.reader.ReaderList;

public class Toolbox {

    ReaderList readerList;

    public Toolbox() throws Exception {
        readerList = new ReaderList();
    }

    public void write(BufferedImage bi, String ext, OutputStream output) throws IOException {
        if (ImageIO.getImageWritersBySuffix(ext).hasNext()) {
            ImageIO.write(bi, ext, output);
        }
    }

    public String getSuffix(File f) {
        return getSuffix(f.getName());
    }

    public String getSuffix(String name) {
        return name.substring(name.lastIndexOf(".") + 1).toLowerCase();
    }

    public BufferedImage toHalfSize(BufferedImage img) {
        return toHalfSize(img, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    }

    public BufferedImage toHalfSize(BufferedImage img, Object hint) {
        int type = (img.getTransparency() == Transparency.OPAQUE) ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB;
        BufferedImage ret = img;
        int w, h;
        w = img.getWidth();
        h = img.getHeight();

        w /= 2;
        h /= 2;

        BufferedImage tmp = new BufferedImage(w, h, type);
        Graphics2D g2 = tmp.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, hint);
        g2.drawImage(ret, 0, 0, w, h, null);
        g2.dispose();

        ret = tmp;

        return ret;
    }

    public BufferedImage getScaledInstance(BufferedImage img, int targetWidth, int targetHeight) {
        return getScaledInstance(img, targetWidth, targetHeight, true, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    }

    public BufferedImage getScaledInstance(BufferedImage img, int targetWidth, int targetHeight, boolean higherQuality, Object hint) {
        int type = (img.getTransparency() == Transparency.OPAQUE) ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB;
        BufferedImage ret = img;
        int w, h;
        if (higherQuality) {
            // Use multi-step technique: start with original size, then
            // scale down in multiple passes with drawImage()
            // until the target size is reached
            w = img.getWidth();
            h = img.getHeight();
        }
        else {
            // Use one-step technique: scale directly from original
            // size to target size with a single drawImage() call
            w = targetWidth;
            h = targetHeight;
        }

        do {
            if (higherQuality && (w > (2 * targetWidth) && (h > (2 * targetHeight)))) {
                w /= 2;
                h /= 2;
            }
            else {
                w = targetWidth;
                h = targetHeight;

            }

            // copy ARGB to RGB to avoid bad transparency effect
            BufferedImage tmp = new BufferedImage(w, h, type);
            Graphics2D g2 = tmp.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, hint);
            g2.drawImage(ret, 0, 0, w, h, null);
            g2.dispose();

            ret = tmp;
        }
        while (w != targetWidth || h != targetHeight);

        return ret;
    }

    private void supported() {
        System.out.print("can read : ");

        for (String format : getReaderFileSuffixes()) {
            System.out.print(" " + format);
        }
        System.out.println(" ");
        System.out.print("can write : ");

        for (String format : getReaderFileSuffixes()) {
            System.out.print(" " + format);
        }
        System.out.println(" ");

    }

    public void main(String[] args) throws Exception {
        new Toolbox().supported();
        ImageIO.scanForPlugins();
        new Toolbox().supported();

    }

    public String[] getReaderFileSuffixes() {
        return readerList.getReaderFileSuffixes();
    }

    public boolean canRead(File input) {
        return readerList.canRead(input);
    }

    public BufferedImage read(File input, int page) throws Exception {
        return input.exists() ? readerList.read(input, page) : null;
    }

    public BufferedImage read(InputStream input, String ext, int page) throws Exception {
        return readerList.read(input, ext, page);
    }

    public Iterator<IReader> getReaderBySuffix(String ext) {
        return readerList.getReaderBySuffix(ext);
    }

}
