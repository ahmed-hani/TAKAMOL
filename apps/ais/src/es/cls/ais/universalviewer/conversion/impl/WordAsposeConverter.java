package es.cls.ais.universalviewer.conversion.impl;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.Vector;

import org.json.JSONObject;

import com.aspose.words.Document;
import com.aspose.words.ImageSaveOptions;
import com.aspose.words.PageSet;
import com.aspose.words.SaveFormat;

import es.cls.ais.universalviewer.annotation.IAnnotation;
import es.cls.ais.universalviewer.conversion.IFileConverter;
import es.cls.ais.universalviewer.conversion.IFileConverterImpl;
import es.cls.ais.universalviewer.cache.Page;

public class WordAsposeConverter extends IFileConverterImpl implements IFileConverter {
    private File   filepath    = null;

    private Document wordDocument = null;
    
    public void loadFile(File file) throws Exception{
        filepath = file;
        wordDocument = new Document(file.getPath());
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
    public int getNumberofPages() throws Exception {
        return wordDocument.getPageCount();
    }
    
    private byte[] getImageBytes(int pageIndex) throws Exception {
        byte[] array = null;
        ByteArrayOutputStream imageStream = null;
        try {
            imageStream = new ByteArrayOutputStream();
            ImageSaveOptions options = new ImageSaveOptions(SaveFormat.JPEG);
            pageIndex = pageIndex-1;
        //  options.setPageIndex(pageIndex);
            PageSet pageset=new PageSet(pageIndex);
            options.setPageSet(pageset);
            options.setResolution(200);
            wordDocument.save(imageStream, options);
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
        if (wordDocument != null) {
            wordDocument = null;
        }
    }

    public Page createPageCache(int index, Vector<IAnnotation> vForcedAnnots) throws Exception {
        byte[] array = getImageBytes(index);
        return buildimages(filepath, array, index, vForcedAnnots);
    }

    public Page rotate(int pageIndex, int rotation, Vector<IAnnotation> vForcedAnnots) throws Exception {
        return null;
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
		return null;
	}
}
