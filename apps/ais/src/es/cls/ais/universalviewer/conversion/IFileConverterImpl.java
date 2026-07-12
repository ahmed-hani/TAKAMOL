package es.cls.ais.universalviewer.conversion;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.Map;
import java.util.Vector;

import javax.imageio.ImageIO;

import org.json.JSONObject;

import es.cls.ais.universalviewer.annotation.IAnnotation;
import es.cls.core.clsStaticData;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.ais.universalviewer.cache.Page;
import es.cls.ais.universalviewer.cache.ViewerFile;

public abstract class IFileConverterImpl implements IFileConverter {

	public Map<String, Object> doOcr(JSONObject jsonObj, int index) throws Exception
	{
		Map<String, Object> res = null;
		return res;
	}
    public Page buildimages(File filepath, String pageName, byte[] array, int index, Vector<IAnnotation> vForcedAnnots) throws Exception {
        BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(array));
        if(originalImage == null) {
            originalImage = new BufferedImage(300, 300, BufferedImage.TYPE_INT_ARGB);
        }
        BufferedImage annotImage;
        if(vForcedAnnots.size() > 0) {
            Graphics2D graphics = (Graphics2D) originalImage.getGraphics();
            for (IAnnotation fAnnot : vForcedAnnots) {
                annotImage = ImageIO.read(new ByteArrayInputStream(fAnnot.render()));
                graphics.drawImage(annotImage, fAnnot.getPosX(), fAnnot.getPosY(), fAnnot.getWidth(), fAnnot.getHeight(), null);
            }
            graphics.dispose();
        }
        
        if(pageName == null || pageName.length() == 0) {
            pageName = String.valueOf(index);
        }
        
        String imageName = pageName + "_1";
        File mainImageFolder = new File(filepath.getParent() + "/" + ViewerFile.MainImageFolder);
        File[] lstImages = mainImageFolder.listFiles();
        for (File file : lstImages) {
            String fileName = file.getName();
            if(fileName.startsWith(pageName + "_")) {
                file.delete();
                new File(filepath.getParent() + "/" + ViewerFile.ThumbnailsImageFolder + "/" + fileName).delete();
                int imgCtr = Integer.valueOf(fileName.substring(fileName.indexOf("_")+1, fileName.lastIndexOf("."))) + 1;
                imageName = pageName + "_" + imgCtr;
                break;
            }
        }
        
        File bigImage = new File(
                filepath.getParent() + "/" + ViewerFile.MainImageFolder + "/" + imageName + ViewerFile.ImageType);
        ImageIO.write(originalImage, "png", bigImage);

        int imageWidth = originalImage.getWidth();
        int imageHeight = originalImage.getHeight();

        int height = 0;
        int width = 100;

        height = imageHeight * width / imageWidth;

        BufferedImage resizedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        Graphics2D g = resizedImage.createGraphics();
        g.drawImage(originalImage, 0, 0, width, height, null);
        g.dispose();

        File thumbImage = new File(
                filepath.getParent() + "/" + ViewerFile.ThumbnailsImageFolder + "/" + imageName + ViewerFile.ImageType);
        ImageIO.write(resizedImage, "png", thumbImage);
       // String mainFolder = clsStaticData.getServiceParamValue(serviceList.strAis,"universalViewerCache", "temp") + "/" + filepath.getParentFile().getName() + "/" + ViewerFile.MainImageFolder + "/";
        String mainFolder = clsStaticData.getServiceParamValue(serviceList.STR_AIS,"universalViewerCache", "temp") + "/" + filepath.getParentFile().getName() + "/" + ViewerFile.MainImageFolder + "/";
        //String thumbFolder = clsStaticData.getServiceParamValue(serviceList.strAis,"universalViewerCache", "temp") + "/" + filepath.getParentFile().getName() + "/" + ViewerFile.ThumbnailsImageFolder + "/";
        String thumbFolder = clsStaticData.getServiceParamValue(serviceList.STR_AIS,"universalViewerCache", "temp") + "/" + filepath.getParentFile().getName() + "/" + ViewerFile.ThumbnailsImageFolder + "/";
//        
        return new Page(index, originalImage.getWidth(), originalImage.getHeight(), vForcedAnnots.size() > 0?false:true, mainFolder + bigImage.getName(), thumbFolder + thumbImage.getName());
    }
    
    public Page buildimages(File filepath, byte[] array, int index, Vector<IAnnotation> vForcedAnnots) throws Exception {
        return buildimages(filepath, null, array, index, vForcedAnnots);
    }
    public boolean isShowThumbnails(){return false;}
}
