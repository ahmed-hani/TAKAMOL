/*
 * Created on 22 sept. 2004
 *
 * To change the template for this generated file go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
package es.cls.ais;

import java.util.ArrayList;

/**
 * To change the template for this generated type comment go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 * 
 * $Revision: 1.1 $
 * <br/>
 * $Date: 2017/06/21 08:12:03 $
 */
public class maskRgnList implements java.io.Serializable {

    /**
     * Comment for <code>serialVersionUID</code>
     */
    private static final long  serialVersionUID = 3258688810412815414L;

    private ArrayList<maskRgn> lst;

    private String             imageUri;

    private int[]              orientation;

    public maskRgnList(String uri) {
        lst = new ArrayList<maskRgn>();
        imageUri = uri;
        orientation = null;
    }

    public String getURI() {
        return imageUri;
    }

    public String getURIDoc() {
        int pos = -1;
        String retour;
        retour = imageUri;
        if ((pos = imageUri.lastIndexOf('-')) != -1) {
            retour = imageUri.substring(0, pos);
        }
        return retour;
    }

    public void addRgn(maskRgn mask) {
        maskRgn m = new maskRgn(
                mask.getName(),
                mask.getTypeZone(),
                mask.getDBkey(),
                mask.getDBMaskKey(),
                mask.getMaskRgn(),
                mask.getRole(),
                mask.getUser(),
                mask.getURI(),
                mask.getColorRgn(),
                mask.getFont(),
                mask.getLineWidth(),
                mask.getOrientation());
        lst.add(m);
    }

    public void addRgn(maskRgn mask, String name) {

        for (int i = 0; i < lst.size(); i++) {
            maskRgn m = lst.get(i);
            if (m.getName().equalsIgnoreCase(name)) {
                lst.set(i, mask);
                return;
            }
        }
        addRgn(mask);
    }

    public ArrayList<maskRgn> getVector() {
        return lst;
    }

    public maskRgn getMaskFromName(String name) {
        for (int i = 0; i < lst.size(); i++) {
            maskRgn m = lst.get(i);
            if (m.getName().equalsIgnoreCase(name)) {
                return (m);
            }
        }
        return null;
    }

    public void remove(maskRgn mask) {
        int size;
        size = lst.size();
        for (int i = 0; i < size; i++) {
            maskRgn m = lst.get(i);
            if (m.getName().equalsIgnoreCase(mask.getName())) {
                if (m.getDBkey() == -1) {
                    lst.remove(m);
                }
                else {
                    m.setDBkey(-2);
                }
                return;
            }
        }

    }

    public void setOrientation(int orientatio, int page) {
        if (orientation == null) {
            orientation = new int[page];
        }
        else if (orientation.length < page) {
            int[] np = new int[page];
            System.arraycopy(orientation, 0, np, 0, orientation.length);
            orientation = np;
        }
        this.orientation[page - 1] = orientatio;
    }

    public int getOrientation(int page) {
        int ret = 0;
        if ((orientation != null) && (orientation.length >= page)) {
            ret = orientation[page - 1];
        }
        return ret;
    }

    public boolean hasRotation() {
        boolean ret = false;
        if (orientation != null) {
            for (int i = 0; (i < orientation.length) && (!ret); i++) {
                int rot = orientation[i];
                ret = (rot != 0);
            }
        }
        return ret;
    }
}
