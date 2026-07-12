package es.cls.img.tools.tool.transform;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;

public class RenderCopyright implements ITransform {

    private String message;

    private String fontName;

    private int    size;

    public RenderCopyright(String message, String fontName, int fontSize) {
        this.message = message;
        this.fontName = fontName;
        size = fontSize;
    }

    public BufferedImage writeCopyright(BufferedImage buffer) {
        Graphics graphics = buffer.getGraphics();
        graphics.setFont(new Font(fontName, Font.BOLD, size));
        graphics.setColor(Color.darkGray);

        int decal_with = buffer.getWidth() / 4;
        int decal_heigth = buffer.getHeight() / 4;
        int posx = 15;
        int posy = 15;
        int tmpdecal = 0;
        boolean switchColor = true;
        while (posy < buffer.getHeight()) {
            if (switchColor) {
                graphics.setColor(Color.darkGray);
                switchColor = false;
            }
            else {
                graphics.setColor(Color.lightGray);
                switchColor = true;
            }

            graphics.drawString(message, posx, posy + (tmpdecal * 100));
            posx += decal_with;
            tmpdecal++;
            if (posx > buffer.getWidth()) {
                posx = 15;
                posy += decal_heigth;
                tmpdecal = 0;

            }

        }

        return buffer;

    }

    @Override
    public BufferedImage transform(File f, int page, BufferedImage bi) {
        return writeCopyright(bi);
    }
}
