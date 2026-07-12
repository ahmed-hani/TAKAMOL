package es.cls.ais.universalviewer.annotation.impl;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import javax.imageio.ImageIO;

import org.apache.xmlgraphics.image.loader.util.Penalty;
import org.json.JSONObject;

import com.aspose.cells.Oval;
import com.aspose.pdf.drawing.Ellipse;

import es.cls.ais.universalviewer.annotation.GenericAnnotation;
import es.cls.ais.universalviewer.annotation.IAnnotation;

public class EllipseAnnotation extends GenericAnnotation implements IAnnotation {

    public byte[] render() throws Exception {
        BufferedImage bufferedImg = new BufferedImage(getWidth(),getHeight(),BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = (Graphics2D) bufferedImg.getGraphics();
        graphics.setPaintMode();
        graphics.setColor(new Color(Integer.parseInt(getBgColor(), 16)));
        graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER , getOpacity()));
//        graphics.fillOval(0, 0, getWidth(), getHeight());
        Ellipse2D ellipse = new Ellipse2D.Double(0, 0, getWidth(), getHeight());
        graphics.fill(ellipse);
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
