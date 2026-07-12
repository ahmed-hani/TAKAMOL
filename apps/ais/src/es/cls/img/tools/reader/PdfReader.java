package es.cls.img.tools.reader;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;

import javax.imageio.ImageIO;

import com.aspose.pdf.License;
import com.aspose.pdf.devices.JpegDevice;
import com.aspose.pdf.devices.Resolution;

import es.cls.ais.AisService;
import es.cls.aspose.AsposeLicence;
import es.cls.core.clsStaticData;
import es.cls.core.service.ServiceManager;
import es.cls.img.tools.file.FileTool;

public class PdfReader implements IReader {
    private static License  lic = null;
    com.aspose.pdf.Document pdfDocument;
    private int             dpi = 100;

    public PdfReader() throws Exception {
        if (lic == null) {
            lic = AsposeLicence.loadPdfLicense();
        }
        dpi = ((AisService) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS))).getRenderingEngineResolution();
        pdfDocument = null;
    }

    @Override
    public String[] getReaderFileSuffixes() {
        return "pdf,pdfa".split(",");
    }

    @Override
    public boolean canRead(File input) throws Exception {
        return Arrays.asList(getReaderFileSuffixes()).contains(FileTool.getSuffix(input));
    }

    @Override
    public BufferedImage read(File input, int page) throws Exception {
        // open document
        pdfDocument = new com.aspose.pdf.Document(input.getCanonicalPath());
        return read(page);
    }

    @Override
    public BufferedImage read(InputStream input_stream, String ext, int page) throws Exception {
        // open document
        pdfDocument = new com.aspose.pdf.Document(input_stream);
        return read(page);
    }

    @Override
    public BufferedImage read(int page) throws Exception {
        if (pdfDocument != null) {
            File ftmp = null;
            OutputStream imageStream = null;
            BufferedImage nouvelleImage = null;
            try {
                // create stream object to save the output image
                ftmp = File.createTempFile("pdf", ".jpg");
                imageStream = new FileOutputStream(ftmp);
    
                // create JPEG device with specified attributes
                // Quality [0-100], 100 is Maximum
                // create Resolution object
                Resolution resolution = new Resolution(this.dpi);
                // create JpegDevice object where second argument indicates the quality of resultant
                // image
                JpegDevice jpegDevice = new JpegDevice(resolution, 90);
    
                // convert a particular page and save the image to stream
                jpegDevice.process(pdfDocument.getPages().get_Item(page), imageStream);
    
                // close the stream
                imageStream.close();
                imageStream = null;
    
                nouvelleImage = ImageIO.read(ftmp);
            }
            finally {
                if (imageStream != null) {
                    imageStream.close();
                }
                if (ftmp != null) {
                    ftmp.delete();
                }
            }
            return nouvelleImage;
        }
        else {
            throw new Exception("file not read");
        }

    }

    @Override
    public int getPageCount(File input) throws Exception {
        pdfDocument = new com.aspose.pdf.Document(input.getCanonicalPath());
        return getPageCount();
    }

    @Override
    public int getPageCount() throws Exception {
        if (pdfDocument != null) {
            return pdfDocument.getPages().size();
        }
        return 0;
    }
    @Override
    public void close() {
        if (pdfDocument != null) {
            pdfDocument.freeMemory();
            pdfDocument.dispose();
            pdfDocument.close();
        }
    }

    @Override
    public BufferedImage readPageThumbnail(File input, int page) throws Exception {
        // open document
        pdfDocument = new com.aspose.pdf.Document(input.getCanonicalPath());
        return readPageThumbnail(page);
    }

    @Override
    public BufferedImage readPageThumbnail(int page) throws Exception {
        if (pdfDocument != null) {
            Path ftmp = null;
            OutputStream imageStream = null;
            BufferedImage nouvelleImage = null;
            try {
                // create stream object to save the output image
                ftmp = Files.createTempFile("pagethumab", ".jpg");
                imageStream = Files.newOutputStream(ftmp, StandardOpenOption.TRUNCATE_EXISTING);
    
                // create JPEG device with specified attributes
                // Quality [0-100], 100 is Maximum
                // create Resolution object
                Resolution resolution = new Resolution(92);
                // create JpegDevice object where second argument indicates the quality of resultant
                // image
                JpegDevice jpegDevice = new JpegDevice(resolution, 50);
    
                // convert a particular page and save the image to stream
                jpegDevice.process(pdfDocument.getPages().get_Item(page), imageStream);
    
                // close the stream
                imageStream.close();
                imageStream = null;
    
                nouvelleImage = ImageIO.read(ftmp.toFile());
            }
            finally {
                if (imageStream != null) {
                    imageStream.close();
                }
                Files.delete(ftmp);
            }
            return nouvelleImage;
        }
        else {
            throw new Exception("file not read");
        }
    }

}
