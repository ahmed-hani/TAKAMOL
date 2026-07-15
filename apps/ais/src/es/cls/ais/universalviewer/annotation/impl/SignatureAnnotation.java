package es.cls.ais.universalviewer.annotation.impl;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import javax.imageio.ImageIO;

import org.json.JSONObject;

import es.cls.ais.universalviewer.annotation.GenericAnnotation;
import es.cls.ais.universalviewer.annotation.IAnnotation;
import es.cls.doc.ESDocAPI;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;

public class SignatureAnnotation extends GenericAnnotation implements IAnnotation {

	protected String image;
	
	protected String title;

	@Override
	public byte[] render() throws Exception {
	    ESURI esuri = URISolver.resolve(image);
        ESDocAPI docApi = new ESDocAPI(esuri.toString());
		BufferedImage img = ImageIO.read(docApi.getFile());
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
                this.image = jsonData.getString("image");
                htAnnotData.put("image", getImage());
            }
        }
	}
	
	protected String getImage() {
        return image;
    }
	
	protected String getTitle() {
        return title;
    }
	
}
