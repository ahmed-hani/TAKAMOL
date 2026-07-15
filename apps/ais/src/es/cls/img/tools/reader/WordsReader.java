package es.cls.img.tools.reader;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

import es.cls.ais.AisService;
import es.cls.aspose.AsposeLicence;
import es.cls.core.clsStaticData;
import es.cls.core.service.ServiceManager;
import es.cls.img.tools.file.FileTool;

import com.aspose.words.Document;
import com.aspose.words.License;
import com.aspose.words.PageInfo;

public class WordsReader implements IReader {

    private static License lic = null;
    Document               doc;
    private int            dpi = 100;

    public WordsReader() throws Exception {
        if (lic == null) {
            lic = AsposeLicence.loadWordLicense();
        }
        doc = null;
        dpi = ((AisService) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS))).getRenderingEngineResolution();
    }

    @Override
    public String[] getReaderFileSuffixes() {
        return "doc,docx,rtf,htm,html,txt".split(",");
    }

    @Override
    public boolean canRead(File input) throws IOException {
        return Arrays.asList(getReaderFileSuffixes()).contains(FileTool.getSuffix(input));
    }

    @Override
    public BufferedImage read(File input, int page) throws Exception {
        doc = new Document(input.getCanonicalPath());
        return read(page);
    }

    @Override
    public BufferedImage read(InputStream input_stream, String ext, int page) throws Exception {
        // open document
        doc = new Document(input_stream);
        return read(page);
    }

    @Override
    public BufferedImage read(int page) throws Exception {
        if (doc != null) {
            return renderToScale(doc, page, 5f, dpi);
        }
        else {
            throw new Exception("file not read");
        }
    }

    @Override
    public int getPageCount(File input) throws Exception {
        doc = new Document(input.getCanonicalPath());
        return doc.getPageCount();
    }

    @Override
    public int getPageCount() throws Exception {
        if (doc != null) {
            return doc.getPageCount();
        }
        return 0;
    }

    protected BufferedImage renderToScale(Document doc, int page, float scale, float dpi) {
        try {
            if (page > doc.getPageCount()) {
                return null;
            }

            PageInfo pageInfo = doc.getPageInfo(page - 1);
            // float scale = rscale*300f/92f;
            Dimension pageSize = pageInfo.getSizeInPixels(scale, dpi);
            // scale rapportée a 300dpi
            // Dimension pageSize = pageInfo.getSizeInPixels(scale/(300f/92f), 300.0f);//scale
            // rapportée a 300dpi
            // Dimension pageSize = pageInfo.getSizeInPixels(scale, 92f);

            BufferedImage img = new BufferedImage( (int) pageSize.getWidth(), (int) pageSize.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D gr = img.createGraphics();
            // Fill the page background.
            gr.setPaint(java.awt.Color.WHITE);

            gr.fillRect(0, 0, (int) pageSize.getWidth(), (int) pageSize.getHeight());
            // gr.setPaint(java.awt.Color.BLACK);
            //
            // gr.drawLine(0, 0, (int)pageSize.getWidth(), (int)pageSize.getHeight());
            // gr.drawLine(0, (int)pageSize.getHeight(), (int)pageSize.getWidth(), 0);

            // You can apply various settings to the Graphics object.
            gr.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Render the page using the zoom.
            doc.renderToScale(page - 1, gr, 0, 0, scale);
            // This is the calculated scale factor to fit 297mm into 3".
            // float returnedScale = doc.renderToSize(0, gr, 0, 0, (int)img.getWidth(),
            // (int)img.getHeight());
            // System.out.println(MessageFormat.format("The image was rendered at {0}% zoom.",
            // returnedScale*100));

            return img;
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        return null;
    }

    @Override
    public void close() {
        if (doc != null) {
        }
    }

    @Override
    public BufferedImage readPageThumbnail(File input, int page) throws Exception {
        doc = new Document(input.getCanonicalPath());
        return readPageThumbnail(page);
    }

    @Override
    public BufferedImage readPageThumbnail(int page) throws Exception {
        if (doc != null) {
            return renderToScale(doc, page, 1f, 92.0f);
        }
        else {
            throw new Exception("file not read");
        }
    }
}
