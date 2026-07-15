package es.cls.ais.tools.render;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

import javax.media.jai.PlanarImage;

import org.jdom.Element;

public class RenderCopyright implements IRenderTool {

    public static final String NAME = "copyright";
    private String message;
    private String fontName;
    private int size;



    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public IRenderTool init(Element conf) {
        message = "";
        fontName = "Arial";
        size = 20;
        Element el = conf.getChild("message");
        if (el != null) {
            message = el.getTextTrim();
        }

        el = conf.getChild("font");
        if (el != null) {
            Element elel = el.getChild("name");
            if (elel != null) {
                fontName = elel.getTextTrim();
            }
            elel = el.getChild("size");
            if (elel != null) {
                size = Integer.parseInt(elel.getTextTrim());
            }
        }
        return this;
    }

    @Override
    public PlanarImage render(PlanarImage src) {
        return writeCopyright(src);
    }

    @Override
    public String toString() {
        return NAME + " (" + message.substring(0, 100) + ")";
    }



    public PlanarImage writeCopyright(PlanarImage src)
    {

        BufferedImage buffer= src.getAsBufferedImage();

        Graphics graphics = buffer.getGraphics();
        graphics.setFont(new Font(fontName, Font.BOLD, size));
        graphics.setColor(Color.darkGray);

        int decal_with = src.getWidth()/4;
        int decal_heigth = src.getHeight()/4;
        int posx=15;
        int posy=15;
        int tmpdecal = 0;
        boolean switchColor=true;
        while ( posy <src.getHeight()){
            if ( switchColor){
                graphics.setColor(Color.darkGray);
                switchColor=false;
            }
            else
            {
                graphics.setColor(Color.lightGray);
                switchColor=true;
            }


            graphics.drawString(message, posx, posy+(tmpdecal*100));
            posx+=decal_with;
            tmpdecal++;
            if (posx > src.getWidth() ) 
            {   posx=15;
            posy+=decal_heigth;
            tmpdecal=0;

            }


        }   
        
        return PlanarImage.wrapRenderedImage(buffer);

    }

}
