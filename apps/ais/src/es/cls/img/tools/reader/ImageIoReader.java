package es.cls.img.tools.reader;

import es.cls.core.clsStaticData;
import es.cls.img.tools.file.FileTool;

import java.awt.image.BufferedImage;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;

import java.awt.Graphics;

/**
 * <br/>$Revision: 1.1 $
 * <br/>$Date: 2017/06/21 08:07:51 $
 */
public class ImageIoReader implements IReader {

    ImageReader reader;

    public ImageIoReader() {
        reader = null;
    }

    @Override
    public String[] getReaderFileSuffixes() {
        return ImageIO.getReaderFileSuffixes();
    }

    @Override
    public boolean canRead(File input) throws IOException {
        List<String> exts = Arrays.asList(getReaderFileSuffixes());
        String ext = FileTool.getSuffix(input.getName());
        return exts.contains(ext.toLowerCase()) || exts.contains(ext.toUpperCase());
    }

    @Override
    public BufferedImage read(File input, int page) throws Exception {
        loadReader(input, FileTool.getSuffix(input));
        return read(page);
    }

    @Override
    public BufferedImage read(InputStream input_stream, String ext, int page) throws Exception {
        loadReader(input_stream, ext);
        return read(page);
    }

    @Override
    public BufferedImage read(int page) throws Exception {
        if (reader != null) {
            BufferedImage ret = reader.read(page - 1);
            
            String format = reader.getFormatName();
            if (format.equalsIgnoreCase("png")) {
                // pngs (either RGB or ARGB) are 'flattenned' to white (RGB)
                BufferedImage tmp = new BufferedImage(ret.getWidth(), ret.getHeight(), BufferedImage.TYPE_INT_RGB);
                Graphics g =  tmp.getGraphics();
                g.drawImage(ret, 0, 0, ret.getWidth(), ret.getHeight(), null);
                g.dispose();
                ret = tmp;
            }
            return ret;

        }
        else {
            throw new Exception("file not read");
        }
    }

    @Override
    public int getPageCount(File input) throws Exception {
        loadReader(input, FileTool.getSuffix(input));
        return getPageCount();
    }

    @Override
    public int getPageCount() throws Exception {
        if (reader != null) {
            return reader.getNumImages(true);
        }
        return 0;
    }
    @Override
    public void close() {
        if (reader != null) {
            Object input = reader.getInput();
            if (input instanceof Closeable) {
                try {
                    ((Closeable) input).close();
                }
                catch (IOException e) {
                    clsStaticData.tra.error(e.getMessage(), e);
                }
            }
            reader.dispose();
        }
    }

    @Override
    public BufferedImage readPageThumbnail(File input, int page) throws Exception {
        loadReader(input, FileTool.getSuffix(input));
        return read(page);
    }
    
    @Override
    public BufferedImage readPageThumbnail(int page) throws Exception {
        return read(page);
    }

    private void loadReader(Object input, String extension) throws IOException {
        reader = ImageIO.getImageReadersBySuffix(extension).next();
        reader.setInput(ImageIO.createImageInputStream(input));
    }
}
