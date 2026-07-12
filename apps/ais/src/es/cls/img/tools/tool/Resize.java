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

public class Resize extends Tool<Resize> implements ITool<Resize> {

    public Resize() throws Exception {
        super();
    }

    public Resize(File... originalImage) throws Exception {
        super(originalImage);
    }

    public Resize process(int maxSize) throws Exception {
        return process(maxSize, new myDestination());
    }

    public Resize process(Destination d) throws Exception {
        return process(64, d);
    }

    public Resize process(int maxSize, Destination d) throws Exception {

        for (File f : sources) {
            try {
                System.err.println(new SimpleDateFormat("HH:mm:ss.SSS").format(new Date()) + " + " + f.getCanonicalPath());
            }
            catch (IOException e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            BufferedImage bi = readFile(f, 1);
            System.err.println(new SimpleDateFormat("HH:mm:ss.SSS").format(new Date()) + "   read");

            int dim = maxSize;
            int w = bi.getWidth();
            int h = bi.getHeight();

            int targetWidth = (w > h) ? dim : (dim * w / h);
            int targetHeight = (w > h) ? (dim * h / w) : dim;
            BufferedImage dest = Toolbox.getScaledInstance(bi, targetWidth, targetHeight);
            FileSourceInfo fdest = d.getDestination(1, new Rectangle(
                    dest.getWidth(),
                    dest.getHeight()), f);
            if (fdest != null) {
                String ext = fdest.getSuffix();
                if (ext.length() == 0) {
                    ext = "jpg";
                }
                OutputStream fout = fdest.getOut();
                writeFile(f, dest, ext, fout);
                if ((fout instanceof KeyedFileOutputStream) && (d instanceof KeyedDestination)) {
                    KeyedFileOutputStream kfout = (KeyedFileOutputStream) fout;
                    KeyedDestination kd = (KeyedDestination) d;
                    kd.setReadKey(kfout.getReadKey());
                }
                fout.flush();
                fout.close();
            }
        }

        return this;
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
            try {
                fout = new FileOutputStream(new File(dstDir, name));
                cont = (ma > 50);
                System.err.println(new SimpleDateFormat("HH:mm:ss.SSS").format(new Date()) + " - " + name);
            }
            catch (Exception e) {
                
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }

            return new FileSourceInfo(name, fout);
        }

        @Override
        public boolean wantNext() {
            //
            return cont;
        }
    }
}
