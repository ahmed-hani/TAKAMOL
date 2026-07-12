package es.cls.ais.universalviewer.conversion.impl;

import java.awt.image.BufferedImage;
import java.awt.image.renderable.ParameterBlock;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.Vector;

import javax.imageio.ImageIO;
import javax.media.jai.JAI;
import javax.media.jai.PlanarImage;
import javax.media.jai.operator.TransposeDescriptor;

import es.cls.ais.universalviewer.annotation.IAnnotation;
import es.cls.ais.universalviewer.cache.Page;
import es.cls.ais.universalviewer.conversion.IFileConverter;
import es.cls.ais.universalviewer.conversion.IFileConverterImpl;

public class ImageConverter extends IFileConverterImpl implements IFileConverter {
    private File   filepath    = null;

    private BufferedImage originalImage = null;
    
    public void loadFile(File file) throws Exception{
        filepath = file;
        originalImage = ImageIO.read(file);
        
    }
    
    public boolean isEditable() {
        return true;
    }

    public boolean isReviewable() {
        return true;
    }
    
    public int getNumberofPages() throws Exception {
        return 1;
    }
    
    private byte[] getImageBytes(int pageIndex) throws Exception {
        byte[] array = null;
        ByteArrayOutputStream imageStream = null;
        try {
            imageStream = new ByteArrayOutputStream();
            ImageIO.write(originalImage, "jpg", imageStream );
            array = imageStream.toByteArray();
            
        } finally {
            if(imageStream != null)
            {
                imageStream.flush();
                imageStream.close();
            }
        }
        return array;
    }
    
    public void dispose() throws Exception {
        if (originalImage != null) {
            originalImage.flush();
        }
        
    }

    public Page createPageCache(int index, Vector<IAnnotation> vForcedAnnots) throws Exception {
        byte[] array = getImageBytes(index);
        return buildimages(filepath, array, index, vForcedAnnots);
    }
    
    public Page rotate(int pageIndex, int rotation, Vector<IAnnotation> vForcedAnnots) throws Exception {
        PlanarImage pImg =  PlanarImage.wrapRenderedImage(originalImage);
        
        ParameterBlock pb = new ParameterBlock();
        pb.addSource(pImg);
        switch ((rotation+360)%360) {
        case 90 :
            pb.add(TransposeDescriptor.ROTATE_90);
            break;
        case 180 :
            pb.add(TransposeDescriptor.ROTATE_180);
            break;
        case 270 :
            pb.add(TransposeDescriptor.ROTATE_270);
            break;
        }

        pImg = JAI.create("transpose", pb, null);
        originalImage.flush();
        originalImage = null;
        
        originalImage = pImg.getAsBufferedImage();
        pImg.dispose();
        
        File outputfile = new File(filepath.getAbsolutePath());
        String fileName = filepath.getName();
        int p = fileName.lastIndexOf(".");
        String ext;
        if (p != -1) {
            ext = (fileName.substring(p + 1)).toLowerCase();
        }
        else {
            ext = "jpg";
        }
        ImageIO.write(originalImage, ext, outputfile);
                
        return createPageCache(pageIndex, vForcedAnnots);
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
		// TODO Auto-generated method stub
		return null;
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
	public byte[] getImageInBytes(int pageIndex) throws Exception {
		// TODO Auto-generated method stub
				byte[] array = getImageBytes(pageIndex);
				return array;
	}
}
