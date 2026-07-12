package es.cls.ais.universalviewer.conversion.impl;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Vector;

import javax.imageio.ImageIO;

import com.aspose.slides.Presentation;
import com.aspose.slides.SaveFormat;
import com.aspose.slides.Slide;
import com.aspose.slides.SlideCollection;

import es.cls.ais.universalviewer.annotation.IAnnotation;
import es.cls.ais.universalviewer.cache.Page;
import es.cls.ais.universalviewer.conversion.IFileConverter;
import es.cls.ais.universalviewer.conversion.IFileConverterImpl;

public class PPTXAsposeConverter extends IFileConverterImpl implements IFileConverter {
    private Presentation    pres     = null;

    private File              filepath = null;

    private SlideCollection sldx     = null;

    public void loadFile(File file) throws Exception {
        filepath = file;
        // Instantiate a PresentationEx class that represents the PPTX file
        pres = new Presentation(file.getPath());
        sldx = (SlideCollection) pres.getSlides();
    }

    public boolean isEditable() {
        return false;
    }

    public boolean isReviewable() {
        return true;
    }
    @Override
    public boolean isShowThumbnails() {
    	// TODO Auto-generated method stub
    	return true;
    }
    private byte[] getImageBytes(int pageIndex) throws Exception {
        byte[] array = null;
        ByteArrayOutputStream imageStream = null;
        try {
            // Access page pageIndex of the slide
            Slide sld = (Slide)sldx.get_Item(pageIndex - 1);
            // Create a full scale image
            BufferedImage image = sld.getThumbnail(1f, 1f);
            imageStream = new ByteArrayOutputStream();
            ImageIO.write(image, "jpg", imageStream);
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

    public int getNumberofPages() throws Exception {
        return sldx.size();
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
        if (pres != null) {
            //pres.dispose();
        }
    }

	@Override
	public boolean reorder(int oldIndex, int newIndex) {
		try 
    	{
    		/*if(oldIndex<newIndex)newIndex ++;
    		else */if (newIndex==oldIndex)return false;
    	
    		Slide slide = (Slide) sldx.get_Item(oldIndex-1);
    		sldx.reorder(newIndex-1, slide);
    		FileOutputStream fos = new FileOutputStream(filepath);
    		pres.save(fos, SaveFormat.Pptx);
    		fos.close();
		} 
    	catch (Exception e) 
    	{
    		e.printStackTrace();
    		return false;
		}
    	return true;
	}

	@Override
	public boolean delete(int index) {
		sldx.removeAt(index);
		return true;
	}

	@Override
	public Page insertpage(int index, byte[] arrBytes) {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public void save() throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public Page insertPhisicalPageAtIndex(int index, byte[] object) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public byte[] getImageInBytes(int pageIndex) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}
}
