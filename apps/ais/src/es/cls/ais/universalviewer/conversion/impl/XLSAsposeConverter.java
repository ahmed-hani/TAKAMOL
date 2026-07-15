package es.cls.ais.universalviewer.conversion.impl;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.Vector;

import com.aspose.cells.ImageFormat;
import com.aspose.cells.ImageOrPrintOptions;
import com.aspose.cells.SheetRender;
import com.aspose.cells.Workbook;
import com.aspose.cells.Worksheet;
import com.aspose.cells.WorksheetCollection;

import es.cls.ais.universalviewer.annotation.IAnnotation;
import es.cls.ais.universalviewer.cache.Page;
import es.cls.ais.universalviewer.conversion.IFileConverter;
import es.cls.ais.universalviewer.conversion.IFileConverterImpl;

public class XLSAsposeConverter extends IFileConverterImpl implements IFileConverter {

    private WorksheetCollection sheets   = null;

    private File                filepath = null;

    public void loadFile(File file) throws Exception {
        filepath = file;
        Workbook book = new Workbook(file.getPath());
        sheets = book.getWorksheets();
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
            imageStream = new ByteArrayOutputStream();
            // Define ImageOrPrintOptions
            ImageOrPrintOptions imgOptions = new ImageOrPrintOptions();
            // Set the image's format
            imgOptions.setImageFormat(ImageFormat.getPng());
            // One page per sheet is enabled
            imgOptions.setOnePagePerSheet(true);
            // Get the worksheet
            Worksheet sheet = sheets.get(pageIndex - 1);
            // Render the sheet with respect to specified image/print options
            SheetRender sr = new SheetRender(sheet, imgOptions);
            // Render the image for the sheet
            sr.toImage(0, imageStream);
            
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
        return sheets.getCount();
    }

    public Page createPageCache(int index, Vector<IAnnotation> vForcedAnnots) throws Exception {
        byte[] array = getImageBytes(index);
        return buildimages(filepath, array, index, vForcedAnnots);

    }

    public Page rotate(int pageIndex, int rotation, Vector<IAnnotation> vForcedAnnots) throws Exception {
        return null;
    }

    public void dispose() throws Exception {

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
