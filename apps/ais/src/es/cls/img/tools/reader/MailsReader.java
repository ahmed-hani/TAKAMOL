package es.cls.img.tools.reader;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Arrays;

import com.aspose.email.License;
import com.aspose.email.MailMessage;
import com.aspose.email.MailMessageLoadOptions;
import com.aspose.email.MailMessageSaveType;
import com.aspose.email.MessageFormat;
import com.aspose.words.Document;
import com.aspose.words.LoadFormat;
import com.aspose.words.LoadOptions;

import es.cls.ais.AisService;
import es.cls.aspose.AsposeLicence;
import es.cls.core.clsStaticData;
import es.cls.core.service.ServiceManager;
import es.cls.img.tools.file.FileTool;

public class MailsReader implements IReader {
    private static License lic = null;
    MailMessage mail;
    Document doc;
    private int dpi = 100;

    public MailsReader() throws Exception {
        if (lic == null) {
            lic = AsposeLicence.loadEmailLicense();
        }
        mail = null;
        doc = null;
        dpi = ((AisService) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS))).getRenderingEngineResolution();
    }

    @Override
    public String[] getReaderFileSuffixes() {
        return "msg,eml,mht".split(",");
    }

    @Override
    public boolean canRead(File input) throws Exception {
        return Arrays.asList(getReaderFileSuffixes()).contains(FileTool.getSuffix(input));
    }

    @Override
    public BufferedImage read(File input, int page) throws Exception {
        FileInputStream fis = new FileInputStream(input);
        loadMailMessage(fis, FileTool.getSuffix(input));
        return read(page);
    }

    private void loadMailMessage(InputStream input, String ext) throws Exception {
        MessageFormat mf = MessageFormat.getEml();
        if ("msg".equals(ext)) {
            mf = MessageFormat.getMsg();
        }
        else if ("mht".equals(ext)) {
            mf = MessageFormat.getMht();
        }
        MailMessageLoadOptions options = new MailMessageLoadOptions();

        options.setMessageFormat(mf);
        mail = MailMessage.load(input, options);
        
        ByteArrayOutputStream emlStream = new ByteArrayOutputStream();
        try {
            //Save the Message to output stream in MHTML format
            mail.save(emlStream, MailMessageSaveType.getMHtmlFormat());
            //Load the stream in Word document
            LoadOptions lo = new LoadOptions();
            lo.setLoadFormat(LoadFormat.MHTML);
            doc = new Document(new ByteArrayInputStream(emlStream.toByteArray()), lo);
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            emlStream.flush();
            emlStream.close();
        }
    }

    @Override
    public BufferedImage read(InputStream input, String ext, int page) throws Exception {
        loadMailMessage(input, ext);
        return read(page);
    }

    @Override
    public BufferedImage read(int page) throws Exception {
        if (doc != null) {
            WordsReader wr = new WordsReader();
            return wr.renderToScale(doc, page, 5f, this.dpi);
        }
        else {
            throw new Exception("file not read");
        }
    }

    @Override
    public int getPageCount(File input) throws Exception {
        doc = new Document(input.getCanonicalPath());
        return getPageCount();
    }

    @Override
    public int getPageCount() throws Exception {
        if (doc != null) {
            return doc.getPageCount();
        }
        return 0;
    }
    @Override
    public void close() {
        if (doc != null) {
            doc = null;
        }
        if (mail != null) {
            mail.dispose();
        }
    }

    @Override
    public BufferedImage readPageThumbnail(File input, int page) throws Exception {
        FileInputStream fis = new FileInputStream(input);
        loadMailMessage(fis, FileTool.getSuffix(input));
        return readPageThumbnail(page);
    }

    @Override
    public BufferedImage readPageThumbnail(int page) throws Exception {
        if (doc != null) {
            WordsReader wr = new WordsReader();
            return wr.renderToScale(doc, page, 1f, 92.0f);
        }
        else {
            throw new Exception("file not read");
        }
    }
}
