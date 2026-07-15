package es.cls.img.tools.reader;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import javax.imageio.ImageIO;

import com.aspose.cells.ImageFormat;
import com.aspose.cells.ImageOrPrintOptions;
import com.aspose.cells.License;
import com.aspose.cells.PageSetup;
import com.aspose.cells.SheetRender;
import com.aspose.cells.Workbook;
import com.aspose.cells.Worksheet;

import es.cls.ais.AisService;
import es.cls.aspose.AsposeLicence;
import es.cls.core.clsStaticData;
import es.cls.core.service.ServiceManager;
import es.cls.img.tools.file.FileTool;

public class CellsReader implements IReader {

    private Workbook       book;
    private static License lic = null;
    private int            dpi = 100;

    public CellsReader() throws Exception {
        book = null;
        if (lic == null) {
            lic = AsposeLicence.loadCellsLicense();
        }
        dpi = ((AisService) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS))).getRenderingEngineResolution();
    }

    @Override
    public String[] getReaderFileSuffixes() {

        return "xls,xlsx".split(",");
    }

    @Override
    public boolean canRead(File input) throws IOException {
        return Arrays.asList(getReaderFileSuffixes()).contains(FileTool.getSuffix(input));
    }

    @Override
    public BufferedImage read(File input, int page) throws Exception {
        // Instantiate a new workbook with path to an Excel file
        book = new Workbook(input.getCanonicalPath());
        return read(page);
    }

    @Override
    public BufferedImage read(InputStream input_stream, String ext, int page) throws Exception {
        // Instantiate a new workbook with path to an Excel file
        book = new Workbook(input_stream);
        return read(page);
    }

    @Override
    public BufferedImage read(int page) throws Exception {
        if (book != null) {

            // Create an object for ImageOptions
            ImageOrPrintOptions imgOptions = new ImageOrPrintOptions();
            // Set the image type
            imgOptions.setImageFormat(ImageFormat.getJpeg());
            imgOptions.setHorizontalResolution(this.dpi);
            imgOptions.setVerticalResolution(this.dpi);
            imgOptions.setQuality(dpi);
            imgOptions.setCellAutoFit(true);
            //imgOptions.setAllColumnsInOnePagePerSheet(true);
            imgOptions.setOnlyArea(true);
            imgOptions.setOnePagePerSheet(true);

            // Get the first worksheet.
            Worksheet sheet = book.getWorksheets().get(page - 1);

            PageSetup pageSetup = sheet.getPageSetup();
            pageSetup.setPrintQuality(this.dpi);
            // Setting the number of pages to which the length of the worksheet will be spanned
            pageSetup.setFitToPagesTall(1);

            // Setting the number of pages to which the width of the worksheet will be spanned
            pageSetup.setFitToPagesWide(1);

            // Create a SheetRender object for the target sheet
            SheetRender sr = new SheetRender(sheet, imgOptions);
            // Generate an image for the worksheet
            File ftmp = File.createTempFile("cell", ".png");
            BufferedImage tmp = null;
            sr.toImage(0, ftmp.getCanonicalPath());

            if (ftmp.length() > 0) {
                BufferedImage ret = ImageIO.read(ftmp);
                ftmp.delete();
                tmp = new BufferedImage( ret.getWidth(), ret.getHeight(), BufferedImage.TYPE_INT_RGB);
                Graphics2D g2 = tmp.createGraphics();
                g2.drawImage(ret, 0, 0, ret.getWidth(), ret.getHeight(), null);
                g2.dispose();
            }
            return tmp;
        }
        else {
            throw new Exception("file not read");
        }
    }

    @Override
    public int getPageCount(File input) throws Exception {
        // Instantiate a new workbook with path to an Excel file
        book = new Workbook(input.getCanonicalPath());
        return getPageCount();
    }

    @Override
    public int getPageCount() throws Exception {
        if (book != null) {
            return book.getWorksheets().getCount();
        }
        return 0;
    }
    @Override
    public void close() {
        if (book != null) {
        }
    }

    @Override
    public BufferedImage readPageThumbnail(File input, int page) throws Exception {
     // Instantiate a new workbook with path to an Excel file
        book = new Workbook(input.getCanonicalPath());
        return readPageThumbnail(page);
    }

    @Override
    public BufferedImage readPageThumbnail(int page) throws Exception {
        if (book != null) {

            // Create an object for ImageOptions
            ImageOrPrintOptions imgOptions = new ImageOrPrintOptions();
            // Set the image type
            imgOptions.setImageFormat(ImageFormat.getJpeg());
            imgOptions.setHorizontalResolution(92);
            imgOptions.setVerticalResolution(92);
            // imgOptions.setOnePagePerSheet(true);

            // Get the first worksheet.
            Worksheet sheet = book.getWorksheets().get(page - 1);

            PageSetup pageSetup = sheet.getPageSetup();
            pageSetup.setPrintQuality(92);
            // Setting the number of pages to which the length of the worksheet will be spanned
            pageSetup.setFitToPagesTall(1);

            // Setting the number of pages to which the width of the worksheet will be spanned
            pageSetup.setFitToPagesWide(1);

            // Create a SheetRender object for the target sheet
            SheetRender sr = new SheetRender(sheet, imgOptions);
            // Generate an image for the worksheet
            Path ftmp = Files.createTempFile("pagethumab", ".png");
            sr.toImage(0, ftmp.toString());

            BufferedImage ret = ImageIO.read(ftmp.toFile());
            Files.delete(ftmp);
            BufferedImage tmp = new BufferedImage( ret.getWidth(), ret.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = tmp.createGraphics();
            g2.drawImage(ret, 0, 0, ret.getWidth(), ret.getHeight(), null);
            g2.dispose();

            return tmp;
        }
        else {
            throw new Exception("file not read");
        }
    }


}
