package es.cls.ais.universalviewer.conversion.impl;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.file.Files;
import java.util.Date;
import java.util.Iterator;
import java.util.Vector;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.json.JSONObject;

import es.cls.ais.universalviewer.annotation.IAnnotation;
import es.cls.ais.universalviewer.conversion.IFileConverter;
import es.cls.ais.universalviewer.conversion.IFileConverterImpl;
import es.cls.ais.universalviewer.cache.Page;

public class TiffConverter extends IFileConverterImpl implements IFileConverter {
    private File             filepath = null;

    private ImageReader      ir       = null;

    private ImageInputStream iis      = null;

    public void loadFile(File file) throws Exception {
        filepath = file;
        iis = ImageIO.createImageInputStream(file);
        // read the source TIFF image
        Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);
        // create ImageReader object to parse the Image
        ir = readers.next();
        // specify the input source
        ir.setInput(iis);
    }

    public boolean isEditable() {
        return false;
    }

    public boolean isReviewable() {
        return true;
    }

    public int getNumberofPages() throws Exception {
        // get the count of frames in TIFF image
        return ir.getNumImages(true);
    }

    private byte[] getImageBytes(int pageIndex) throws Exception {
        byte[] array = null;
        ByteArrayOutputStream imageStream = null;
        try {
            imageStream = new ByteArrayOutputStream();
            ImageIO.write(ir.read(pageIndex - 1), "jpg", imageStream);
            array = imageStream.toByteArray();
        }
        finally {
            if (imageStream != null) {
                imageStream.flush();
                imageStream.close();
            }
        }
        return array;
    }

    public Page createPageCache(int index, Vector<IAnnotation> vForcedAnnots) throws Exception {
        byte[] array = getImageBytes(index);
        return buildimages(filepath, array, index, vForcedAnnots);
    }

    public Page rotate(int pageIndex, int rotation, Vector<IAnnotation> vForcedAnnots)
                                                                                      throws Exception {
        return null;
    }

    public void dispose() throws Exception {
        if (iis != null) {
            iis.flush();
            iis.close();
        }
        if (ir != null) {
            ir.dispose();
        }
    }

	@Override
	public boolean reorder(int oldIndex, int newIndex) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean delete(int index) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public Page insertpage(int index, byte[] arrBytes) {
		es.cls.ais.universalviewer.cache.Page result 	= null;
		long name 				= new Date().getTime();
		try
		{
			if(null == arrBytes)
			{
				int width 			= 2480,
					height 			= 3508 ;
				File file 			= File.createTempFile(index+"_1"+new Date().getTime(), ".png");
				BufferedImage bi 	= new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
				Graphics2D g 		= bi.createGraphics();
				g.setColor(Color.WHITE);
				g.fillRect(0, 0, bi.getWidth(), bi.getHeight());
				g.dispose();
				ImageIO.write(bi, "TIFF", file);
				arrBytes 			= Files.readAllBytes(file.toPath());
			}
			result =  buildimages(filepath, String.valueOf(name),arrBytes, index, new Vector<IAnnotation>());
		}
		catch (Exception e) 
		{
			e.printStackTrace();
		}
    	return result;
	}
	@Override
	public void save() throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public Page insertPhisicalPageAtIndex(int index, byte[] object ) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public byte[] getImageInBytes(int pageIndex) throws Exception 
	{
		// TODO Auto-generated method stub
		byte[] array = getImageBytes(pageIndex);
		return array;
	}
}
