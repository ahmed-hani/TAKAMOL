package es.cls.ais.universalviewer.annotation.impl;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import javax.imageio.ImageIO;

import org.json.JSONObject;

import es.cls.ais.universalviewer.annotation.GenericAnnotation;
import es.cls.ais.universalviewer.annotation.IAnnotation;

public class TextAnnotation extends GenericAnnotation implements IAnnotation {

    protected String text;
    
    protected String font;
    
    protected int fontSize;
    
    protected String fontColor;
    
    public byte[] render() throws Exception {
    	int width = 0,height = 0;
    	width = getWidth();
    	height = getHeight();
    	if(width == 0)
    	{
    		width = 109;
    	}
    	if(height == 0)
    	{
    		height = 65;
    	}
        BufferedImage bufferedImg = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = (Graphics2D) bufferedImg.getGraphics();
        graphics.setComposite(AlphaComposite.Clear);
        graphics.setPaintMode();
        graphics.setColor(new Color(Integer.parseInt(getHexaColor(getBgColor()), 16)));
        graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER , getOpacity()));
        graphics.fillRect(0, 0, getWidth(), getHeight());
        graphics.setFont(new Font(getFont(), Font.PLAIN, getFontSize()));
        graphics.setColor(new Color(Integer.parseInt(getHexaColor(getFontColor()), 16)));
        String t=getText();
        int x=3;
        int y=0;
        for (String line : t.split("\n")) {
            graphics.drawString(line, x, y += graphics.getFontMetrics().getHeight());
        }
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
            this.text = jsonData.has("text")?jsonData.getString("text"):"AaBbCc...";
            htAnnotData.put("text", getText());
            this.font = jsonData.has("font")?jsonData.getString("font"):"Serif";
            htAnnotData.put("font", getFont());
            this.fontSize = jsonData.has("fontSize")?jsonData.getInt("fontSize"):16;
            htAnnotData.put("fontSize", getFontSize());
            this.fontColor = jsonData.has("fontColor")?jsonData.getString("fontColor"):"000000";
            htAnnotData.put("fontColor", getFontColor());
        }
    }

    protected String getText() {
        return text;
    }

    protected String getFont() {
        return font;
    }

    protected int getFontSize() {
        return fontSize;
    }

    protected String getFontColor() {
        return fontColor;
    }
    
    protected String getHexaColor(String color)
    {
    	String newColor = "000000";
    	switch(color)
    	{
    	case "85" : newColor = "FFFFF0";break;
    	case "35" : newColor = "000000";break;
    	}
    	
    	return newColor;
    }
}
