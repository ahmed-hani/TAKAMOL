package es.cls.ais.universalviewer.annotation.impl;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import javax.imageio.ImageIO;

import org.apache.commons.lang.StringEscapeUtils;
import org.json.JSONObject;

import es.cls.ais.universalviewer.annotation.GenericAnnotation;
import es.cls.ais.universalviewer.annotation.IAnnotation;
import es.cls.core.tools.Base64String;

public class HandDrawAnnotation extends GenericAnnotation implements IAnnotation {
    
    protected String image;

    public byte[] render() throws Exception {
        image = StringEscapeUtils.unescapeJavaScript(image).replace(" ", "+");
        Base64String base64 = new Base64String(image);
        byte[] imageByte = base64.decode();
        ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
        BufferedImage img = ImageIO.read(bis);
        BufferedImage bufferedImg = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = (Graphics2D) bufferedImg.getGraphics();
        graphics.drawImage(img, 0, 0, getWidth(), getHeight(), null);
        graphics.dispose();
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write( bufferedImg, "png", baos );
        baos.flush();
        
        byte[] imageInByte = baos.toByteArray();
        baos.close();
        bis.close();
        
        return imageInByte;
    }

    @Override
    protected void loadAnnotationData(JSONObject json) throws Exception {
        if (json.has("ANNOTATION_DATA")) {
            JSONObject jsonData = jsonObj.getJSONObject("ANNOTATION_DATA");
            if (jsonData.has("image")) {
                this.image = jsonData.getString("image");
                htAnnotData.put("image", getImage());
            }
        }
    }

    protected String getImage() {
        return image;
    }
    
}
