package es.cls.img.tools.reader;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;


//import com.aspose.slides.ISlide;
import com.aspose.slides.License;
import com.aspose.slides.Presentation;

import es.cls.ais.AisService;
import es.cls.aspose.AsposeLicence;
import es.cls.core.clsStaticData;
import es.cls.core.service.ServiceManager;
import es.cls.img.tools.file.FileTool;

public class SlidesReader implements IReader {

    private static License lic = null;
    Presentation         pres;
    private int            dpi = 100;

    public SlidesReader() throws Exception {
        if (lic == null) {
            lic = AsposeLicence.loadSlidesLicense();
        }
        pres = null;
        dpi = ((AisService) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS))).getRenderingEngineResolution();
    }

    @Override
    public String[] getReaderFileSuffixes() {

        return "ppt,pptx".split(",");
    }

    @Override
    public boolean canRead(File input) throws IOException {
        return Arrays.asList(getReaderFileSuffixes()).contains(FileTool.getSuffix(input));
    }

    @Override
    public BufferedImage read(File input, int page) throws Exception {
        pres = new Presentation(input.getCanonicalPath());
        return read(page);
    }

    @Override
    public BufferedImage read(InputStream input_stream, String ext, int page) throws Exception {
        // open document
        pres = new Presentation(input_stream);
        return read(page);
    }
/*
    @Override
    public BufferedImage read(int page) throws Exception {
        if (pres != null) {
            ISlide slide = (ISlide) pres.getSlides().get_Item(page - 1);
            float ratio = this.dpi / 92f; // force to 300dpi;
            return slide.getThumbnail(ratio, ratio);
        }
        else {
            throw new Exception("file not read");
        }
    }
    */

    @Override
    public int getPageCount(File input) throws Exception {
        pres = new Presentation(input.getCanonicalPath());
        return getPageCount();
    }

    @Override
    public int getPageCount() throws Exception {
        if (pres != null) {
            return pres.getSlides().size();
        }
        return 0;
    }

    @Override
    public void close() {
        if (pres != null) {
        	//jean
            //pres.dispose();
        }
    }

    @Override
    public BufferedImage readPageThumbnail(File input, int page) throws Exception {
        pres = new Presentation(input.getCanonicalPath());
        return readPageThumbnail(page);
    }

    /*
    @Override
    public BufferedImage readPageThumbnail(int page) throws Exception {
        if (pres != null) {
        	//jean
            ISlide slide = (ISlide) pres.getSlides().get_Item(page - 1);
            float ratio = 92f / 92f; // force to ratio 1;
            return slide.getThumbnail(ratio, ratio);
        }
        else {
            throw new Exception("file not read");
        }
    }
*/
	@Override
	public BufferedImage read(int page) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public BufferedImage readPageThumbnail(int page) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}
}
