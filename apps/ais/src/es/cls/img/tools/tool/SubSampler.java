package es.cls.img.tools.tool;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

import es.cls.img.tools.file.FileSourceInfo;
import es.cls.img.tools.file.FileTool.KeyedFileOutputStream;

public class SubSampler extends Tool<SubSampler> implements ITool<SubSampler> {

    public enum mod {
        log10,
        half
    }

    public SubSampler() throws Exception {
        super();
    }

    public SubSampler(File... originalImage) throws Exception {
        super(originalImage);
    }

    public SubSampler process(mod mode) throws Exception {
        return process(mode, new myDestination());
    }

    public SubSampler process(Destination d) throws Exception {
        return process(mod.log10, d);
    }

    public SubSampler process(mod mode, Destination d) throws Exception {

        for (File f : sources) {
            try {
                System.err.println(new SimpleDateFormat("HH:mm:ss.SSS").format(new Date()) + " + " + f.getCanonicalPath());
            }
            catch (IOException e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            BufferedImage bi = readFile(f, 0);
            System.err.println(new SimpleDateFormat("HH:mm:ss.SSS").format(new Date()) + "   read");

            switch (mode) {
            case half:
                downScaleHalf(f, bi, d);
                break;

            default:
                downScaleLog(f, bi, d);
                break;
            }
        }

        return this;
    }

    private boolean fitInSquare(int square, int w, int h) {
        return ((w < square) && (h < square));
    }

    private BufferedImage downScaleLog(File source, BufferedImage bi, Destination d)
                                                                                    throws Exception {

        int w = bi.getWidth();
        int h = bi.getHeight();
        int ma = (w > h) ? w : h;

        // ensure first sub sample is more than half of original.
        int lo = (int) Math.floor(Math.log10(ma / 2));

        boolean cont = true;

        while ((lo >= 1) && cont) {
            int dim = (int) Math.pow(10, lo);

            while (!fitInSquare(dim * 2, w, h)) {
                bi = Toolbox.toHalfSize(bi);
                w = bi.getWidth();
                h = bi.getHeight();
            }

            int targetWidth = (w > h) ? dim : (dim * w / h);
            int targetHeight = (w > h) ? (dim * h / w) : dim;

            BufferedImage dest = Toolbox.getScaledInstance(bi, targetWidth, targetHeight);
            FileSourceInfo fdest = d.getDestination(1, new Rectangle(
                    dest.getWidth(),
                    dest.getHeight()), source);
            if (fdest != null) {
                String ext = fdest.getSuffix();
                OutputStream fout = fdest.getOut();
                writeFile(source, dest, ext, fout);
                if ((fout instanceof KeyedFileOutputStream) && (d instanceof KeyedDestination)) {
                    KeyedFileOutputStream kfout = (KeyedFileOutputStream) fout;
                    KeyedDestination kd = (KeyedDestination) d;
                    kd.setReadKey(kfout.getReadKey());
                }
                fout.flush();
                fout.close();
            }
            lo--;
            cont = d.wantNext();
        }

        return bi;

    }

    private BufferedImage downScaleHalf(File source, BufferedImage bi, Destination d)
                                                                                     throws Exception {

        int w = bi.getWidth();
        int h = bi.getHeight();
        int ma = (w > h) ? w : h;
        boolean cont = true;

        while ((ma > 10) && cont) {
            bi = Toolbox.toHalfSize(bi);
            FileSourceInfo fdest = d.getDestination(1, new Rectangle(bi.getWidth(), bi.getHeight()), source);
            if (fdest != null) {
                String ext = fdest.getSuffix();
                OutputStream fout = fdest.getOut();
                writeFile(source, bi, ext, fout);
                if ((fout instanceof KeyedFileOutputStream) && (d instanceof KeyedDestination)) {
                    KeyedFileOutputStream kfout = (KeyedFileOutputStream) fout;
                    KeyedDestination kd = (KeyedDestination) d;
                    kd.setReadKey(kfout.getReadKey());
                }
                fout.flush();
                fout.close();
            }

            w = bi.getWidth();
            h = bi.getHeight();
            ma = (w > h) ? w : h;
            cont = d.wantNext();
        }

        return bi;

    }

    private class myDestination extends Destination {

        private boolean cont;

        public myDestination() {
            cont = true;
        }

        @Override
        public FileSourceInfo getDestination(int page, Rectangle thumbSize, File original) {
            File dstDir = new File(original.getParentFile(), "result");
            dstDir.mkdirs();
            int ma = (thumbSize.width > thumbSize.height) ? thumbSize.width : thumbSize.height;
            String name = original.getName() + "_" + ma + "." + defFormat;
            FileOutputStream fout = null;
            cont = (ma > 50);
            try {
                fout = new FileOutputStream(new File(dstDir, name));
                System.err.println(new SimpleDateFormat("HH:mm:ss.SSS").format(new Date()) + " - " + name);
            }
            catch (IOException e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }

            return new FileSourceInfo(name, fout);
        }

        @Override
        public boolean wantNext() {
            return cont;
        }
    }
}
