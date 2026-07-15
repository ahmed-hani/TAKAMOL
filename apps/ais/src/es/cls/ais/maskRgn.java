/*
 * Created on 22 sept. 2004
 *
 * To change the template for this generated file go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
package es.cls.ais;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * To change the template for this generated type comment go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 * <br/>
 * $Revision: 1.1 $
 * <br/>
 * $Date: 2017/06/21 08:12:04 $
 */
public class maskRgn implements java.io.Serializable {

    /**
     * Comment for <code>serialVersionUID</code>
     */
    private static final long  serialVersionUID   = 3258133552712528948L;

    public static final int    TYPE_MASK          = 0;

    public static final int    TYPE_OCR           = 1;

    public static final int    TYPE_CROP          = 2;

    public static final int    TYPE_TEXT          = 3;

    public static final int    TYPE_LINE          = 4;

    public static final int    TYPE_HIGHLIGHTMASK = 5;

    public static final String LABEL_SEP          = " (";

    public static final int    ORIENT_NE_TO_SW    = 0;

    public static final int    ORIENT_NW_TO_SE    = 1;

    private int                dkey;

    private int                maskKey;

    private Rectangle          mask;

    private String             strRole;

    private String             strUser;

    private String             strName;

    private String             strURI;

    private int                typeZone;

    private Color              color;

    private Font               font;

    private int                lineWidth;

    private int                orientation;

    public maskRgn(
                   String name,
                   int typeZone,
                   int dkey,
                   int maskKey,
                   Rectangle r,
                   String role,
                   String user,
                   String uri,
                   Color color,
                   Font font,
                   int lineWidth,
                   int orientation) {
        this.dkey = dkey;
        this.typeZone = typeZone;
        this.maskKey = maskKey;
        this.mask = new Rectangle(r.x, r.y, r.width, r.height);

        if (this.typeZone == maskRgn.TYPE_HIGHLIGHTMASK) {
            this.strName = maskRgn.colorToName(color) + name;
        }
        else {
            this.strName = new String(name);
        }
        this.strRole = new String(role);
        this.strUser = new String(user);
        this.strURI = new String(uri);
        this.color = color;
        this.font = font;
        this.lineWidth = lineWidth;
        this.orientation = orientation;
    }

    public int getLineWidth() {
        return lineWidth;
    }

    public void setStroke(int lineWidth) {
        this.lineWidth = lineWidth;
    }

    public Font getFont() {
        return font;
    }

    public void setFont(Font f) {
        this.font = f;
    }

    public Color getColorRgn() {
        return color;
    }

    public void setColorRgn(Color c) {
        this.color = c;
    }

    public int getTypeZone() {
        return typeZone;
    }

    public String getRole() {
        return strRole;
    }

    public String getURI() {
        return strURI;
    }

    public String getURIDoc() {
        int pos = -1;
        String retour;
        retour = strURI;
        if ((pos = strURI.lastIndexOf('-')) != -1) {
            retour = strURI.substring(0, pos);
        }
        return retour;
    }

    public String getName() {
        String ret = strName;

        if (typeZone == maskRgn.TYPE_HIGHLIGHTMASK) {
            ret = strName.substring(9);
        }
        return ret;
    }

    public String getText() {
        String ret = strName;

        if (typeZone == maskRgn.TYPE_HIGHLIGHTMASK) {
            ret = strName.substring(9);
        }
        if (typeZone == maskRgn.TYPE_TEXT) {
            int pos = strName.lastIndexOf(LABEL_SEP);
            if (pos >= 0) {
                ret = strName.substring(0, pos);
            }
        }
        return ret;
    }

    public String getFullName() {
        return strName;
    }

    public String getUser() {
        return strUser;
    }

    public Rectangle getMaskRgn() {
        Rectangle r = new Rectangle(mask.x, mask.y, mask.width, mask.height);
        return r;
    }

    public int getX() {
        return mask.x;
    }

    public int getY() {
        return mask.y;
    }

    public int getWidth() {
        return mask.width;
    }

    public int getHeight() {
        return mask.height;
    }

    public int getDBkey() {
        return dkey;
    }

    public int getDBMaskKey() {
        return maskKey;
    }

    public void setRole(String role) {
        this.strRole = role;
        // System.out.println("setting Role to : " + _strRole);
    }

    public void setUser(String user) {
        this.strUser = user;
    }

    public void setMaskRgn(Rectangle mask) {
        this.mask = new Rectangle(mask.x, mask.y, mask.width, mask.height);

    }

    public void setOrientation(int orirn) {
        this.orientation = orirn;
    }

    public int getOrientation() {
        return orientation;
    }

    public void setName(String name) {
        this.strName = name;

    }

    public void setDBkey(int dkey) {
        this.dkey = dkey;
    }

    public void setDBMaskKey(int dkey) {
        this.maskKey = dkey;
    }

    public void setURI(String strURI) {
        this.strURI = strURI;
    }

    public void setTypeZone(int typeZone) {
        this.typeZone = typeZone;
    }

    public synchronized void paint(Graphics2D g2D, float scale) {

        Rectangle r = getMaskRgn();
        if (getTypeZone() == maskRgn.TYPE_TEXT) {
            this.drawString(g2D, scale, getName(), getMaskRgn(), getFont());
        }
        else if (getTypeZone() == maskRgn.TYPE_CROP) {
            g2D.setColor(getColorRgn());
            g2D.fillRect(r.x, r.y, r.width, r.height);
        }
        else if (getTypeZone() == maskRgn.TYPE_LINE) {
            g2D.setColor(getColorRgn());
            g2D.setStroke(new BasicStroke(lineWidth));
            if (orientation == ORIENT_NW_TO_SE) {
                g2D.drawLine(r.x, r.y, r.x + r.width, r.y + r.height);
            }
            else {
                g2D.drawLine(r.x, r.y + r.height, r.x + r.width, r.y);
            }
            g2D.setStroke(new BasicStroke());
        }
        else if (getTypeZone() == maskRgn.TYPE_HIGHLIGHTMASK) {
            // mask
            g2D.setColor(getColorRgn());
            g2D.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
            g2D.fillRect(r.x, r.y, r.width, r.height);
            g2D.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC));
        }
        else {
            // mask
            g2D.setColor(new Color(192, 192, 192));
            g2D.fillRect(r.x, r.y, r.width, r.height);
            g2D.setColor(new Color(255, 255, 255));
            g2D.drawString(getName() + "-" + getRole(), getMaskRgn().x + 10, getMaskRgn().y + 14);

        }
    }

    private void drawString(Graphics2D g2D, float scale, String textZone, Rectangle r, Font f) {
        g2D.setColor(new Color(0, 0, 0));
        int fontSize = f.getSize();
        fontSize = (int) (f.getSize() / scale);

        Font freal = new Font(f.getFontName(), f.getStyle(), fontSize);
        g2D.setFont(freal);
        g2D.setXORMode(new Color(255, 255, 255));
        g2D.drawString(textZone, r.x, r.y);
        g2D.setPaintMode();

    }

    public static Color nameToColor(String name) {
        try {
            return new Color(Integer.valueOf(name.substring(2, 8), 16).intValue());
        }
        catch (Exception e) {
            return new Color(255, 255, 255);
        }
    }

    public static String colorToName(Color color) {
        String name = "";
        try {
            name += Integer.toHexString(color.getRGB()) + " ";
        }
        catch (Exception e) {
            System.out.println(name);
        }
        return name;
    }
}
