package es.cls.ais.universalviewer.annotation;

import java.util.Hashtable;
import java.util.Vector;

import org.jdom.Element;
import org.json.JSONObject;

import es.cls.ais.universalviewer.annotation.GenericAnnotation.AnnotRights;
import es.cls.uri.ESURI;

public interface IAnnotation {

    public void load(JSONObject json) throws Exception;

    public byte[] render() throws Exception;

    public JSONObject getJsonObj();

    public int getAnnotId();

    public String getAnnotClientId();

    public int getPosX();

    public int getPosY();

    public int getWidth();

    public int getHeight();

    public int getzIndex();

    public ESURI getDocUri();

    public int getPageIndex();

    public String getAnnotationType();

    public String getCreatedBy();
    
    public String getCreationTime();
    
    public String getModifTime();
    
    public String getBgColor();
    
    public float getOpacity();

    public Vector<AnnotRights> getvAnnotRights();

    public Hashtable<String, Object> getAnnotData();

    public AnnotRights getUserRight(String userCode) throws Exception;

    public Element toJdom();

    public void setPageIndex(int index);
}
