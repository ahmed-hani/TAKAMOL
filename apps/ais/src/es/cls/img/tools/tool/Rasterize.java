package es.cls.img.tools.tool;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;

import es.cls.img.tools.file.FileSourceInfo;
import es.cls.img.tools.file.FileTool;
import es.cls.img.tools.file.FileTool.KeyedFileOutputStream;
import es.cls.img.tools.reader.IReader;
import es.cls.img.tools.reader.PreProcessImage;

public class Rasterize extends Tool<Rasterize> {

    int maxSize;

    int pageCount;

    public Rasterize() throws Exception {
        super();
        pageCount = 0;
    }

    public Rasterize(File... originalImage) throws Exception {
        super(originalImage);
        pageCount = 0;
    }

    public int getMaxSize() {
        return maxSize;
    }

    public void setMaxSize(int maxSize) {
        this.maxSize = maxSize;
    }

    public int getPageCount() {
        return pageCount;
    }

    public Rasterize process(Destination d) throws Exception {
        return process(3000, d, null, 0, null);
    }

    public Rasterize process(Destination d, Runnable runnable, int firstPageIndexToGenerate)
                                                                                            throws Exception {
        return process(3000, d, runnable, firstPageIndexToGenerate, null);
    }

    public Rasterize process(Destination d, Runnable runnable, int firstPageIndexToGenerate, PreProcessImage processor)
                                                                                                                       throws Exception {
        return process(3000, d, runnable, firstPageIndexToGenerate, processor);
    }

    public abstract class MyRunnable implements Runnable {
        boolean done;

        public boolean isDone() {
            return done;
        }

        public MyRunnable(boolean done) {
            this.done = done;
        }
    }

    public Rasterize process(final int maxSize, final Destination d, final Runnable runnable, final int firstIndexPage, final PreProcessImage processor)
                                                                                                                                                        throws Exception {
        MyRunnable local = new MyRunnable(false) {

            @Override
            public void run() {
                for (File f : sources) {
                    IReader reader = null;
                    try {
                        System.err.println(new SimpleDateFormat("HH:mm:ss.SSS").format(new Date()) + " + " + f.getCanonicalPath());
                        int page = firstIndexPage + 1;
                        int endPage = -1;
                        boolean cont = true;
                        
                        Iterator<IReader> readers = Toolbox.getReaderBySuffix(FileTool.getSuffix(f));
                        if (readers != null && readers.hasNext()) {
                            reader = readers.next();
                        }
                        
                        if (reader != null) {
                            BufferedImage dest = reader.read(f, page);
                            pageCount += reader.getPageCount();

                            if (endPage < 0) {
                                endPage = reader.getPageCount() + firstIndexPage;
                            }
                            int realPageNumber = page;

                            while (cont) {
                                try {
                                    if (dest != null) {
                                        System.err.println(new SimpleDateFormat("HH:mm:ss.SSS").format(new Date()) + "   read " + realPageNumber);

                                        int dim = maxSize;
                                        int w = dest.getWidth();
                                        int h = dest.getHeight();

                                        if ((w > maxSize) || (h > maxSize)) {
                                            int targetWidth = (w > h) ? dim : (dim * w / h);
                                            int targetHeight = (w > h) ? (dim * h / w) : dim;
                                            dest = Toolbox.getScaledInstance(dest, targetWidth, targetHeight);
                                        }
                                        if (processor != null) {
                                            dest = processor.process(realPageNumber, dest);
                                        }

                                        try (FileSourceInfo fdest = d.getDestination(realPageNumber, new Rectangle(dest.getWidth(), dest.getHeight()), f);) {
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
                                                synchronized (this) {
                                                    this.notify();
                                                    done = true;
                                                }
                                            }
                                        }
                                        

                                        cont = d.wantNext() && (page < endPage);
                                    }
                                    else {
                                        cont = false;
                                    }
                                }
                                catch (Exception e) {
                                    cont = false;
                                }
                                page++;
                                if (cont) {
                                    realPageNumber = page;
                                    if (realPageNumber > reader.getPageCount()) {
                                        realPageNumber = realPageNumber - reader.getPageCount();

                                    }
                                    dest = reader.read(realPageNumber);
                                }
                            }
                        }
                    }
                    catch (Exception e) {
                        es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                    }
                    finally {
                        if (reader != null) {
                            reader.close();
                        }
                    }
                }
                
                
                if (pageCount>0) {
                    if (runnable != null) {
                        runnable.run();
                    }
                }
                
                //if there is no reader for all sources, consider work is done
                else {
                    synchronized (this) {
                        this.notify();
                        done = true;
                    }
                }
            }
        };
        Thread t = new Thread(local);
        if (runnable != null) {
            t.start();
            synchronized (local) {
                if (!local.isDone()) {
                    local.wait(50000);
                }
            }
        }
        else {
            t.run();
        }
        
        return this;

    }

}
