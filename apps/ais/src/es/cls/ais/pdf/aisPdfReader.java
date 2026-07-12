package es.cls.ais.pdf;

import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;

import javax.imageio.ImageIO;
import javax.media.jai.PlanarImage;

import com.aspose.pdf.Document;
import com.aspose.pdf.devices.JpegDevice;
import com.aspose.pdf.License;
import com.aspose.pdf.devices.Resolution;

import es.cls.aspose.AsposeLicence;
import es.cls.core.clsStaticData;
import es.cls.pool.TmpFile;
import es.cls.uri.Cleaner;

public class aisPdfReader implements IaisPdfReader  {

    private static License lic = null;
    //	PDFDocument  _decode_pdf;

    String _fileName;
    boolean toDelete;
    FileOutputStream _fos;
    Document document;

    public aisPdfReader(String fileName)  {
        document = null;
        _fileName = fileName;
        _fos = null;
        toDelete = false;
        try {
            if ( _fileName.startsWith("http://")) {
                _fileName = createTmpFileFromURL(fileName);
                toDelete = true;
            }
            if (_fileName != null) {
                document = new Document(_fileName);
            }
            if (lic == null) {
                lic = AsposeLicence.loadPdfLicense();
            }
        }
        catch(Exception e) {
            clsStaticData.tra.debug(e);
            clsStaticData.tra.info(e.getMessage());
        }
    }

    private String createTmpFileFromURL(String fileName){
        String tmpFileName = "";
        
        TmpFile tmpfile = null;
        InputStream in = null;
        FileOutputStream fos = null;
        try {
            URL url = new URL(fileName);
            in = url.openStream();

            // Get an output stream to a tmp file
            tmpfile = TmpFile.createNew( "adobetmp", ".pdf", true );
            fos = new FileOutputStream( tmpfile.getFileObject() );

            byte[] b = new byte[1024];
            while( in.read(b,0,1024)>0 ) {
                fos.write(b);
            }
            tmpFileName = tmpfile.getPathName();
        }
        catch (Exception e){
            Cleaner.delete( tmpfile );
            tmpfile = null;
            tmpFileName = null;
            clsStaticData.tra.info(e.getMessage());
        }
        finally {
            Cleaner.close( fos );
            Cleaner.close( in );
            Cleaner.deleteLater( tmpfile );
        }

        _fileName = tmpFileName;
        return tmpFileName;
    }



    public String getPdfFileName() {
        return (_fileName);
    }


    public void closePdfFile(){
        if (document != null) {
            document.freeMemory();
            document.dispose();
            document.close();
            document = null;
        }
        if (toDelete) {
            Cleaner.delete( new File(_fileName) );
        }
        _fileName = null;
    }


    public void setPdfFileName(String fileName) {
        _fileName = fileName;
    }

    public int getNumPage(){
        int retour = -1;
        try{
            if (document != null) {
                retour = document.getPages().size();
            }
        }
        catch(Exception e){
            clsStaticData.tra.info(e.getMessage());
        }
        finally {
        }

        return retour;
    }





    public PlanarImage getPdfThumbnail(int page,int nScale) {
        return getPdfThumbnail( page,(float) nScale);
    }
    public PlanarImage getPdfPage(int page,int nScale) {
        return getPdfPage( page,(float) nScale);
    }





    public PlanarImage getPdfThumbnail(int page,float nScale) {
        File ftmp = null;
        OutputStream imageStream = null;
        try {
            // open document
            // create stream object to save the output image
            ftmp = File.createTempFile("aaa", ".jpg");
            imageStream = new FileOutputStream(ftmp);

            // create JPEG device with specified attributes
            // Quality [0-100], 100 is Maximum
            // create Resolution object
            Resolution resolution = new Resolution(96);
            // create JpegDevice object where second argument indicates the quality of resultant image
            JpegDevice jpegDevice = new JpegDevice(resolution, 48);

            // convert a particular page and save the image to stream
            jpegDevice.process(document.getPages().get_Item(page), imageStream);

            // close the stream
            Cleaner.close( imageStream );
            imageStream = null;

            BufferedImage image = ImageIO.read(ftmp);
            /** Création d'une nouvelle image */
            BufferedImage nouvelleImage = scale(image, nScale);

            return PlanarImage.wrapRenderedImage(nouvelleImage);
        }
        catch (IOException e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            Cleaner.close( imageStream );
            Cleaner.delete( ftmp );
        }

        return null;
        
    }
    public PlanarImage getPdfPage(int page,float nScale) {
        File ftmp = null;
        OutputStream imageStream = null;
        try {
            // open document
            // create stream object to save the output image
            ftmp = File.createTempFile("aaa", ".jpg");
            imageStream = new FileOutputStream(ftmp);

            // create JPEG device with specified attributes
            // Quality [0-100], 100 is Maximum
            // create Resolution object
            Resolution resolution = new Resolution(300);
            // create JpegDevice object where second argument indicates the quality of resultant image
            JpegDevice jpegDevice = new JpegDevice(resolution, 90);

            // convert a particular page and save the image to stream
            jpegDevice.process(document.getPages().get_Item(page), imageStream);

            // close the stream
            Cleaner.close( imageStream );
            imageStream = null;

            BufferedImage image = ImageIO.read(ftmp);
            /** Création d'une nouvelle image */
            BufferedImage nouvelleImage = scale(image, nScale);

            return PlanarImage.wrapRenderedImage(nouvelleImage);
        }
        catch (IOException e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            Cleaner.close( imageStream );
            Cleaner.delete( ftmp );
        }

        return null;
        
    }

    public static BufferedImage scale(BufferedImage bi, double scaleValue) {
        BufferedImage ret = bi;
        if (scaleValue != 1) {
            AffineTransform tx = new AffineTransform();
            tx.scale(scaleValue, scaleValue);
            AffineTransformOp op = new AffineTransformOp(tx,
                    AffineTransformOp.TYPE_BILINEAR);
            BufferedImage biNew = new BufferedImage( (int) (bi.getWidth() * scaleValue),
                    (int) (bi.getHeight() * scaleValue),
                    bi.getType());
            ret = op.filter(bi, biNew);
            
        }
        return ret;
    }            

    @Override
    protected void finalize() throws Throwable {
        try {
            clsStaticData.tra.debug("Closing file"  + _fileName);
            closePdfFile();
        }
        finally {
            super.finalize();
        }
    }


    public static void main(String args[]) {

        if (args.length > 0) {
            try{
                String name = "D:/DEV/workspace/es_head/Doc/license/licence_FR.pdf";
                aisPdfReader a = new aisPdfReader( name);
                PlanarImage picture = a.getPdfPage(2,0.2F);
                ImageIO.write( picture, "png", new File("d:/tmp/test.png"));

                //		    	aisJai jai = new aisJai(picture);
                //		    	jai.writePictureToFile("d:/tmp/test.jpg",MimeUtil.IMAGE_JPEG);
                a.closePdfFile();
                Runtime.getRuntime().exec("iexplore d:/tmp/test.png");
            }
            catch(Exception e){
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
        }
    }
}
