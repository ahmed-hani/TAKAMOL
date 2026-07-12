package es.cls.ais.universalviewer.annotation.impl;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;

import javax.imageio.ImageIO;

import org.json.JSONObject;

import es.cls.ais.universalviewer.annotation.GenericAnnotation;
import es.cls.ais.universalviewer.annotation.IAnnotation;
import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;

public class ImageAnnotation extends GenericAnnotation implements IAnnotation {
    
    protected String imgName;

    public byte[] render() throws Exception {
        String imgPath = "apps/ais/img/StampImages/" + imgName + ".png";
        if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("AR")) {
            imgPath = "apps/ais/img/StampImages/" + imgName + "_AR.png";
        }
        
        BufferedImage img = ImageIO.read(new File(clsStaticData.getContextPath() + "/" + imgPath));
        BufferedImage bufferedImg = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = (Graphics2D) bufferedImg.getGraphics();
        graphics.drawImage(img, 0, 0, getWidth(), getHeight(), null);
        graphics.dispose();
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write( bufferedImg, "png", baos );
        baos.flush();
        
        byte[] imageInByte = baos.toByteArray();
        baos.close();
        
        return imageInByte;
    }

    @Override
    protected void loadAnnotationData(JSONObject json) throws Exception {
        if (json.has("ANNOTATION_DATA")) {
            JSONObject jsonData = jsonObj.getJSONObject("ANNOTATION_DATA");
            if (jsonData.has("image")) {
                this.imgName = jsonData.getString("image");
                htAnnotData.put("image", getImgName());
            }
        }
    }

    protected String getImgName() {
        return imgName;
    }
    
}
