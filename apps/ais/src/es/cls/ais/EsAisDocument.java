/*
 * Created on 13 nov. 2004
 *
 * To change the template for this generated file go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
package es.cls.ais;

public class EsAisDocument {
    private int          returnMode;

    private String       appletString;

    private AISInterface picture;

    public EsAisDocument(int returnMode, String appletString, AISInterface picture) {
        this.returnMode = returnMode;
        this.appletString = appletString;
        this.picture = picture;
    }

    public void setReturnMode(int returnMode) {
        this.returnMode = returnMode;
    }

    public int getReturnMode() {
        return returnMode;
    }

    public void setAppletBuffer(String appletString) {
        this.appletString = appletString;
    }

    public String getAppletBuffer() {
        return appletString;
    }

    public AISInterface getPicture() {
        return picture;
    }

    public void setPicture(AISInterface picture) {
        this.picture = picture;
    }

    public static void main(String[] args) {
    }
}
