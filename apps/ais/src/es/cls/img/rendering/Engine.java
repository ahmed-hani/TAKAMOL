package es.cls.img.rendering;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.Iterator;
import java.util.List;

import javax.imageio.ImageIO;

import com.google.gson.Gson;

import es.cls.core.clsStaticData;
import es.cls.core.tools.MiscTool;
import es.cls.img.Toolbox;
import es.cls.img.rendered.RenderedDocument;
import es.cls.img.rendered.RenderedPage;
import es.cls.img.rendering.tools.DocCache;
import es.cls.img.rendering.tools.DocCache.Flavor;
import es.cls.img.tools.file.FileSourceInfo;
import es.cls.img.tools.file.FileTool;
import es.cls.img.tools.file.FileTool.KeyedFileOutputStream;
import es.cls.img.tools.reader.IReader;
import es.cls.img.tools.reader.PreProcessImage;
import es.cls.img.tools.tool.Destination;
import es.cls.img.tools.tool.KeyedDestination;
import es.cls.img.tools.tool.Rasterize;
import es.cls.img.tools.tool.Tool;
import es.cls.img.tools.tool.transform.RenderThumbnail;
import es.cls.uri.Cleaner;

/**
 * <br/>$Revision: 1.1 $
 * <br/>$Date: 2017/06/21 08:09:23 $
 */
public class Engine {

    /**
     * default filesystem root for cache
     */
    public final static String DEFAULT_ROOT  = "/tmp/RenderingEngine";

    /**
     * protection : length of trailer
     */
    int                        hashLength;

    /**
     * Instance of cache handler
     */
    DocCache                   cache;

    
    private int MAX_IMAGE_SIZE = 3000;
    private int MAX_THUMB_SIZE = 150;
    
    // Flavor flavor;


    /**
     * simplest constructor
     */
    public Engine() throws IOException {
        this((File) null);
    }

    /**
     * @param root
     *            : filesystem root for cache
     */
    public Engine(String root) throws IOException {
        hashLength = 30;
        cache = DocCache.getInstance( root, DEFAULT_ROOT );
    }

    /**
     * @param root
     *            : filesystem root for cache
     */
    public Engine(File root) throws IOException {
        hashLength = 30;
        cache = DocCache.getInstance( root, DEFAULT_ROOT );
    }

    /**
     * create thumbnail for given file. thumbail will be retreived by ref (unique)
     * 
     * @param ref
     *            :
     * @param file
     * @throws Exception
     */
    public void addThumbnail(String ref, File file) throws Exception {
        if ((file != null) && file.exists() && file.isFile() && file.length() > 0) {
            // throw exception if format isn't supported
            if( ! thumbnailExists(ref)) {
                createThumbnail(ref, file);
            }
        }
    }

    public void addPageThumbnail(String ref, File file, int page) throws Exception {
        if ((file != null) && file.exists() && file.isFile() && file.length() > 0) {
            if (!pageThumbnailExists(ref, page)) {
             // throw exception if format isn't supported
                createPageThumbnail(ref, page, file);
            }
        }
    }
    
    public void addThumbnails(String ref, File file) throws Exception {
        if ((file != null) && file.exists() && file.isFile() && file.length() > 0) {
            createThumbnails(ref, file);
        }
    }
    
    /**
     * create document for given file. document could be retreived by ref (unique)
     * 
     * @param ref
     *            :
     * @param file
     * @return
     * @throws Exception
     */
    public RenderedDocument addDocument(String ref, File file) throws Exception {
        return _addDocument(ref, file, false, 0, null);
    }

    /**
     * create document for given file. document could be retreived by ref (unique)
     * 
     * @param ref
     * @param file
     * @param processor
     *            : allow to modify each image generated before it is store in cache
     * @return
     * @throws Exception
     */
    public RenderedDocument addDocument(String ref, File file, PreProcessImage processor)
                                                                                         throws Exception {
        return _addDocument(ref, file, false, 0, processor);
    }

    /**
     * works as addDocument, but is threaded. it return after first page creation.
     * 
     * @param ref
     * @param file
     * @param firstPageIndexToGenerate
     *            : page index where generation starts
     * @param processor
     * @return renderedDocument with flag 'underConstruction' set to true
     * @throws Exception
     */
    public RenderedDocument addDocumentAsync(String ref, File file, int firstPageIndexToGenerate, PreProcessImage processor)
                                                                                                                            throws Exception {
        return _addDocument(ref, file, true, firstPageIndexToGenerate, processor);
    }

    private class PreProcessImageWrapper implements PreProcessImage {
        PreProcessImage innerProcessor;
        String ref;
        
        public PreProcessImageWrapper(String ref, PreProcessImage innerProcessor) {
            this.innerProcessor = innerProcessor;
            this.ref = ref;
        }

        @Override
        public BufferedImage process(int pageNumber, BufferedImage source) throws Exception {
            BufferedImage bi = innerProcessor.process(pageNumber, source);
            createPageThumbnail(ref, pageNumber, MAX_THUMB_SIZE, bi);
            return bi;
        }

        @Override
        public void updateRenderedPage(int pageNumber, RenderedPage page) {
            innerProcessor.updateRenderedPage(pageNumber, page);
        }
        
    }
    
    private RenderedDocument _addDocument(String ref, File file, boolean async, int firstPageIndexToGenerate, PreProcessImage processor)
                                                                                                                                              throws Exception {
        RenderedDocument ret = null;
        final Gson gson = new Gson();

        try {
            if ((file != null) && file.exists() && file.isFile() && file.length() > 0) {
                // throw exception if format isn't supported
                // build preview pages
                File fpazth = cache.getCacheDocumentPath(ref, Flavor.Uviewer);
                fpazth.mkdirs();
                final String path = fpazth.getCanonicalPath();

                final RenderedDocument renderedDocument = new RenderedDocument();
                renderedDocument.setRef(ref);
                renderedDocument.setLabel(ref);
                renderedDocument.setUnderConstruction(true);
                final Rasterize rasterize = new Rasterize(file);
                rasterize.setMaxSize(MAX_IMAGE_SIZE);
                final String final_ref = ref;
                Runnable r = null;
                if (async) {
                    r = new Runnable() {
                        // si asynchrone, on n'oublie pas de mettre à jour le document à la fin du
                        // traitement
                        @Override
                        public void run() {
                            renderedDocument.setUnderConstruction(false);
                            String json = gson.toJson(renderedDocument);
                            try {
                                File document_info = cache.getCacheInfoFile(final_ref);
                                FileTool.setFileContent(document_info, json);
                            }
                            catch (IOException e) {
                                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                            }
                        }
                    };
                }
                
                //createPageThumbnail
                final PreProcessImageWrapper thumbnailProcessor = (processor != null) ? new PreProcessImageWrapper(ref, processor) : null;

                rasterize.process(new KeyedDestination() {

                    @Override
                    public boolean wantNext() {
                        return true;
                    }

                    @Override
                    public FileSourceInfo getDestination(int page, Rectangle thumbSize, File original) {
                        RenderedPage p = new RenderedPage();
                        p.setHeight((int) thumbSize.getHeight());
                        p.setWidth((int) thumbSize.getWidth());
                        p.setMimeType("image/jpeg");
                        p.setNumber(page);
                        p.setTitle("page : " + page);
                        if (renderedDocument.getPageCount() == 0) {
                            renderedDocument.setPageCount(rasterize.getPageCount());
                        }
                        if (thumbnailProcessor != null) {
                            thumbnailProcessor.updateRenderedPage(page, p);
                        }

                        renderedDocument.setUnderConstruction(true);
                        String json = gson.toJson(renderedDocument);
                        try {
                            File document_info = cache.getCacheInfoFile(final_ref);
                            FileTool.setFileContent(document_info, json);
                        }
                        catch (IOException e) {
                            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                        }

                        renderedDocument.setPage(page, p);
                        this.curKey = page;

                        KeyedFileOutputStream fout = null;
                        try {
                            fout = new FileTool().new KeyedFileOutputStream(new File(
                                    path + "/" + page), hashLength);
                        }
                        catch (FileNotFoundException e) {
                            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                        }
                        FileSourceInfo fsi = new FileSourceInfo("" + page, fout);

                        return fsi;
                    }

                    @Override
                    public void setReadKey(byte[] readKey) {
                        super.setReadKey(readKey);
                        RenderedPage p = renderedDocument.getPage(curKey);
                        if (p != null) {
                            p.setHash(shuffle(readKey));
                        }
                    }
                }, r, firstPageIndexToGenerate, thumbnailProcessor);

                ret = renderedDocument;

                String json = gson.toJson(ret);
                File document_info = cache.getCacheInfoFile(ref);
                FileTool.setFileContent(document_info, json);

            }
            else {
                throw new FileNotFoundException(file.getCanonicalPath());
            }
        }
        catch (Exception t) {
            deleteDocument(ref);
            throw t;
        }

        return ret;
    }

    /**
     * save RenderedDocument to cache
     * 
     * @param doc
     * @throws IOException
     */
    public void saveRenderedDocument(RenderedDocument doc) throws IOException {
        final Gson gson = new Gson();

        File fpazth = cache.getCacheDocumentPath(doc.getRef(), Flavor.Uviewer);
        fpazth.mkdirs();

        String json = gson.toJson(doc);
        File document_info = cache.getCacheInfoFile(doc.getRef());
        FileTool.setFileContent(document_info, json);
    }

    private byte[] shuffle(byte[] ent) {
        byte[] ret = ent;
        if ((ent != null) && ent.length > 3) {
            ret = new byte[ent.length];
            for (int i = 0; i < ent.length; i++) {
                if ((i == 0) || ((i % 2) == 0)) {
                    ret[i / 2] = ent[i];
                }
                else {
                    ret[ent.length - ((i + 1) / 2)] = ent[i];
                }
            }
        }
        return ret;
    }

    private byte[] sort(byte[] ent) {
        byte[] ret = ent;
        if ((ent != null) && ent.length > 3) {
            ret = new byte[ent.length];
            for (int i = 0; i < ent.length; i++) {
                if (i < ent.length / 2) {
                    ret[i * 2] = ent[i];
                }
                else {
                    ret[((ent.length - i) * 2) - 1] = ent[i];
                }
            }
        }
        return ret;
    }

    private void createThumbnail(String ref, File file) throws Exception {

        // build preview pages
        File fpazth = cache.getCacheDocumentPath(ref, Flavor.thumbnail);
        fpazth.mkdirs();

        File dest = new File(fpazth + "/thumb.png");
        FileOutputStream fout = new FileOutputStream(dest);
        try (final FileSourceInfo fsi = new FileSourceInfo(dest.getName(), fout)) {
            dest.getParentFile().mkdirs();
            Toolbox toolbox = new Toolbox();
            if (toolbox.canRead(file)) {
                Rasterize raster = new Rasterize(file);
                raster.addTransformOnSave(new RenderThumbnail(96, null, 48));
                raster.process(new Destination() {
                    boolean cont = true;
    
                    @Override
                    public boolean wantNext() {
                        return cont;
                    }
    
                    @Override
                    public FileSourceInfo getDestination(int page, Rectangle thumbSize, File original) {
                        cont = false;
                        return fsi;
                    }
                });
            }
            else {
                throw new UnsupportedFormatException(file.getCanonicalPath());
            }
        }
    }
    
    public void createThumbnails(String ref, File file) throws Exception {
        IReader reader = null;
        Toolbox t = new Toolbox();
        Iterator<IReader> readers = t.getReaderBySuffix(FileTool.getSuffix(file.getPath()));
        if (readers != null && readers.hasNext()) {
            reader = readers.next();
        }
        if (reader!=null) {
            try {
                int pageCount = reader.getPageCount(file);
                BufferedImage bi = null;
                for (int i=1; i<=pageCount; i++) {
                    if (!pageThumbnailExists(ref, i)) {
                        bi = reader.readPageThumbnail(i);
                        createPageThumbnail(ref, i, MAX_THUMB_SIZE, bi);
                    }
                }
            }
            finally {
                Cleaner.close( reader );
            }
        }
    }
    
    public void createPageThumbnail(String ref, int pageNumber, File file) throws Exception {
        IReader reader = null;
        Toolbox t = new Toolbox();
        Iterator<IReader> readers = t.getReaderBySuffix(FileTool.getSuffix(file.getPath()));
        if (readers != null && readers.hasNext()) {
            reader = readers.next();
        }
        if (reader!=null) {
            try {
                BufferedImage bi = reader.readPageThumbnail(file, pageNumber);
                createPageThumbnail(ref, pageNumber, MAX_THUMB_SIZE, bi);
            }
            finally {
                Cleaner.close( reader );
            }
        }
    }

    private void createPageThumbnail(String ref, int pageNumber, int maxSize, BufferedImage bi) throws Exception {

        // build preview pages
        File fpazth = cache.getCacheDocumentPath(ref, Flavor.thumbnail);
        fpazth.mkdirs();

        File dest = new File(fpazth + "/"+pageNumber+".png");
        try (FileOutputStream fout = new FileOutputStream(dest);) {
            dest.getParentFile().mkdirs();
            Toolbox toolbox = new Toolbox();
            
            int w = bi.getWidth();
            int h = bi.getHeight();
            if (maxSize < 1) {
                maxSize = (w > h) ? w : h;
            }
            int targetWidth = (w > h) ? maxSize : (maxSize * w / h);
            int targetHeight = (w > h) ? (maxSize * h / w) : maxSize;
            
            bi = toolbox.getScaledInstance(bi, targetWidth, targetHeight);
            toolbox.write(bi, "png", fout);
        }
    }

    /**
     * delete document's all flavors in cache
     * 
     * @param ref
     * @return
     * @throws Exception
     */
    public boolean deleteDocument(String ref) throws Exception {
        return cache.deleteCacheDocument(ref);
    }

    /**
     * return RenderedDocument information from cache
     * 
     * @param ref
     * @return
     * @throws DocumentNotFoundException
     */
    public RenderedDocument getDocument(String ref) throws DocumentNotFoundException {
        Gson gson = new Gson();

        String docString;
        try {
            docString = getDocumentJSON(ref);
        }
        catch (IOException e) {
            throw new DocumentNotFoundException(ref);
        }

        RenderedDocument ret = gson.fromJson(docString, RenderedDocument.class);
        return ret;
    }

    /**
     * return RenderedDocument information from cache (JSON format)
     * 
     * @param ref
     * @return
     * @throws IOException
     */
    public String getDocumentJSON(String ref) throws IOException {
        // Does "touch" to set its access time to now, to protect the document from deletion
        cache.setAccessTime(ref);

        File document_info = cache.getCacheInfoFile(ref);
        return FileTool.getFileContent(document_info);
    }

    /**
     * check if thumbnail is generated in cache for 'ref'
     * 
     * @param ref
     * @return
     * @throws Exception
     */
    public boolean thumbnailExists(String ref) throws Exception {
        File f = cache.getCacheDocumentPath(ref, Flavor.thumbnail);
        File fthumb = new File(f, "thumb.png");

        return fthumb.exists();
    }

    public boolean pageThumbnailExists(String ref, int page) throws Exception {
        File f = cache.getCacheDocumentPath(ref, Flavor.thumbnail);
        File fthumb = new File(f, page+".png");

        return fthumb.exists();
    }
    
    /**
     * write thumbnail image datas to output Stream
     * 
     * @param ref
     * @param out
     * @throws Exception
     */
    public void getThumbnail(String ref, int pageNumber, OutputStream out) throws Exception {
        File fthumb = getThumbnail(ref, pageNumber);
        Files.copy(fthumb.toPath(), out);
    }
    
    /**
     * get thumbnail file image datas to output Stream
     * 
     * @param ref
     * @param out
     * @throws Exception
     */
    public File getThumbnail(String ref, int pageNumber) throws Exception {

        // Does "touch" to set its access time to now, to protect the document from deletion
        cache.setAccessTime(ref);

        File f = cache.getCacheDocumentPath(ref, Flavor.thumbnail);
        File fthumb;
        if (pageNumber > 0) {
            fthumb = new File(f, Integer.toString(pageNumber)+".png");
        }
        else {
            fthumb = new File(f, "thumb.png");
        }

        if (!f.exists()) {
            throw new DocumentNotFoundException(ref);
        }
        if (!fthumb.exists()) {
            throw new ThumbnailNotFoundException(ref);
        }
        
        return fthumb;
    }

    /**
     * write page image datas to output Stream
     * 
     * @param ref
     * @param pageNumber
     * @param out
     * @throws Exception
     */
    public void getPage(String ref, int pageNumber, OutputStream out) throws Exception {
        RenderedDocument doc = getDocument(ref);
        RenderedPage page = null;

        // Does "touch" to set its access time to now, to protect the document from deletion
        cache.setAccessTime(ref);

        page = doc.getPage(pageNumber);
        if (page == null) {
            if (doc.isUnderConstruction()) {
                File fWorkInProgress = new File(
                        clsStaticData.getContextPath() + "/images/loadingbar.gif");
                InputStream is = new FileInputStream(fWorkInProgress);
                MiscTool.copyStream(is, out);
                out.flush();
                out.close();
                is.close();
                return;
            }
            else {
                throw new PageNotFoundException(ref, Integer.toString(pageNumber));
            }
        }

        getPage(doc, page, out);
    }

    /**
     * @param ref
     * @param pageNumber
     * @return page mime/Type
     * @throws Exception
     */
    public String getPageMimeType(String ref, int pageNumber) throws Exception {
        RenderedDocument doc = getDocument(ref);
        RenderedPage page = null;

        page = doc.getPage(pageNumber);
        if (page == null) {
            if (doc.isUnderConstruction()) {
                return "image/gif";
            }
            else {
                throw new PageNotFoundException(ref, Integer.toString(pageNumber));
            }
        }

        return page.getMimeType();
    }

    /**
     * write page image datas to output Stream
     * 
     * @param doc
     * @param page
     * @param out
     * @throws Exception
     */
    public void getPage(RenderedDocument doc, RenderedPage page, OutputStream out) throws Exception {

        // Does "touch" to set its access time to now, to protect the document from deletion
        cache.setAccessTime(doc.getRef());

        InputStream in = getPageInputStream(doc, page);
        FileTool.copyStream(in, out);
        in.close();
    }

    /**
     * wait 'timeout' milliseconds until page is generated
     * 
     * @param ref
     * @param pageNumber
     * @param timeout
     * @return
     * @throws IOException
     */
    public boolean waitForPageCreated(String ref, int pageNumber, long timeout) throws IOException {
        File fpazth = cache.getCacheDocumentPath(ref, Flavor.Uviewer);
        final Object path = fpazth.getCanonicalPath();
        File f = new File(path + "/" + pageNumber);

        long t1 = System.currentTimeMillis();
        while (((System.currentTimeMillis() - t1) < timeout) && !f.exists()) {
            try {
                synchronized (path) {
                    path.wait(500);
                }
            }
            catch (InterruptedException e) {
            }
        }

        return f.exists();
    }

    private InputStream getPageInputStream(RenderedDocument doc, RenderedPage page)
                                                                                   throws Exception {
        // Does "touch" to set its access time to now, to protect the document from deletion
        cache.setAccessTime(doc.getRef());

        File f = cache.getCacheDocumentPath(doc.getRef(), Flavor.Uviewer);
        File fpage = new File(f, Integer.toString(page.getNumber()));

        if (!f.exists()) {
            throw new DocumentNotFoundException(doc.getRef());
        }
        if (!fpage.exists()) {
            throw new PageNotFoundException(doc.getRef(), Integer.toString(page.getNumber()));
        }
        return FileTool.getProtectedFileInputStream(fpage, sort(page.getHash()));
    }

    /**
     * rotates page in cache and update RenderedDocument info file
     * 
     * @param ref
     * @param pageNumber
     * @param quadrants
     * @param out
     * @return transformation list
     * @throws Exception
     */
    public List<String> rotatePage(String ref, int pageNumber, int rotate, OutputStream out)
                                                                                      throws Exception {
        RenderedDocument doc = getDocument(ref);
        RenderedPage page = null;
        List<String>  pageTransform = null;

        if ((pageNumber >= 1) && (pageNumber <= doc.getPages().length)) {
            page = doc.getPage(pageNumber);

            BufferedImage buffImg = ImageIO.read(getPageInputStream(doc, page));
            pageTransform = page.getPageTransform();
            pageTransform = Tool.transformationConcatenateAndFactorize("rotation_"+rotate, pageTransform);

            BufferedImage retBuffImg = Tool.rotateImage(buffImg, rotate/90);

            File fpazth = cache.getCacheDocumentPath(ref, Flavor.Uviewer);
            fpazth.mkdirs();
            final String path = fpazth.getCanonicalPath();

            KeyedFileOutputStream fout = null;
            try {
                fout = new FileTool().new KeyedFileOutputStream(
                        new File(path + "/" + pageNumber),
                        hashLength);
                ImageIO.write(retBuffImg, "jpg", fout);
                page.setMimeType("image/jpeg");
                page.setWidth(retBuffImg.getWidth());
                page.setHeight(retBuffImg.getHeight());
                page.setHash(shuffle(fout.getReadKey()));
                page.setPageTransform(pageTransform);

                Gson gson = new Gson();
                String json = gson.toJson(doc);
                File document_info = cache.getCacheInfoFile(ref);
                FileTool.setFileContent(document_info, json);
                fout.flush();
                fout.close();
                //updateThumbnail
                createPageThumbnail(ref, pageNumber, MAX_THUMB_SIZE, retBuffImg);
            }
            catch (Exception e) {

            }
        }
        else {
            throw new PageNotFoundException(ref, Integer.toString(pageNumber));
        }

        if (out != null) {
            getPage(doc, page, out);
        }
        return pageTransform;
    }

    /**
     * flips page in cache and update RenderedDocument info file
     * 
     * @param ref
     * @param pageNumber
     * @param mode
     * @param out
     * @return
     * @throws Exception
     */
    public List<String> flipPage(String ref, int pageNumber, String flip, OutputStream out)
                                                                                           throws Exception {
        RenderedDocument doc = getDocument(ref);
        RenderedPage page = null;
        List<String> pageTransform = null;

        if ((pageNumber >= 1) && (pageNumber <= doc.getPages().length)) {
            page = doc.getPage(pageNumber);

            BufferedImage buffImg = ImageIO.read(getPageInputStream(doc, page));
            pageTransform = page.getPageTransform();
            pageTransform = Tool.transformationConcatenateAndFactorize(flip, pageTransform);

            BufferedImage retBuffImg = Tool.flipImage(buffImg, flip);

            File fpazth = cache.getCacheDocumentPath(ref, Flavor.Uviewer);
            fpazth.mkdirs();
            final String path = fpazth.getCanonicalPath();

            KeyedFileOutputStream fout = null;
            try {
                fout = new FileTool().new KeyedFileOutputStream(
                        new File(path + "/" + pageNumber),
                        hashLength);
                ImageIO.write(retBuffImg, "jpg", fout);
                page.setMimeType("image/jpeg");
                page.setWidth(retBuffImg.getWidth());
                page.setHeight(retBuffImg.getHeight());
                page.setHash(shuffle(fout.getReadKey()));
                page.setPageTransform(pageTransform);

                Gson gson = new Gson();
                String json = gson.toJson(doc);
                File document_info = cache.getCacheInfoFile(ref);
                FileTool.setFileContent(document_info, json);
                fout.flush();
                fout.close();
                //updateThumbnail
                createPageThumbnail(ref, pageNumber, MAX_THUMB_SIZE, retBuffImg);
            }
            catch (Exception e) {

            }
        }
        else {
            throw new PageNotFoundException(ref, Integer.toString(pageNumber));
        }

        if (out != null) {
            getPage(doc, page, out);
        }
        return pageTransform;
    }


    public static void main(String[] args) throws Exception {
        // Engine eng = new Engine();
        BufferedImage buffImg = ImageIO.read(new FileInputStream(new File(
                "C:/work/ressources/IMAGES/circumpolaire.jpg")));
        BufferedImage retBuffImg = Tool.flipImage(buffImg, "flip_vertical");
        FileOutputStream fout = new FileOutputStream(new File(
                "C:/work/ressources/IMAGES/circumpolaireFlipV.jpg"));
        ImageIO.write(retBuffImg, "jpg", fout);

        fout.flush();
        fout.close();

    }
}
