package es.cls.ais.universalviewer.annotation.impl;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import javax.imageio.ImageIO;

import org.json.JSONObject;

import es.cls.ais.universalviewer.annotation.GenericAnnotation;
import es.cls.ais.universalviewer.annotation.IAnnotation;

public class RectangleAnnotation extends GenericAnnotation implements IAnnotation {

    public byte[] render() throws Exception {
        BufferedImage bufferedImg = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = (Graphics2D) bufferedImg.getGraphics();

        graphics.setPaintMode();
        graphics.setColor(new Color(Integer.parseInt(getBgColor(), 16)));
        
        graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER , getOpacity()));

        graphics.fillRect(0, 0, getWidth(), getHeight());
        graphics.dispose();
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write( bufferedImg, "png", baos );
        baos.flush();
        
        byte[] imageInByte = baos.toByteArray();
        baos.close();
        
        return imageInByte;
    }

    @Override
    protected void loadAnnotationData(JSONObject json) {
        
    }
    
}
