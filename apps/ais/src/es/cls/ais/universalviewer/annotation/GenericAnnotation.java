package es.cls.ais.universalviewer.annotation;

import java.util.Comparator;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Map;
import java.util.Vector;

import org.jdom.CDATA;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.security.right.Actor.ActorType;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;

public abstract class GenericAnnotation implements IAnnotation {
    protected JSONObject                jsonObj;

    protected int                       annotId;

    protected String 					annotClientId;
    
    protected int                       posX;

    protected int                       posY;

    protected int                       width;

    protected int                       height;

    protected int                       zIndex;

    protected ESURI                     docUri;

    protected int                       pageIndex;

    protected String                    annotationType;

    protected String                    createdBy;

    protected String                    creationTime;
    
    protected String                    modifTime;

    protected String                    bgColor;

    protected float                     opacity;

    protected Vector<AnnotRights>       vAnnotRights = new Vector<AnnotRights>();

    protected Hashtable<String, Object> htAnnotData  = new Hashtable<String, Object>();
    
    protected JSONObject extraparams = null;

    public void load(JSONObject json) throws Exception {
    	this.extraparams = json.has("extraParams")?json.getJSONObject("extraParams"):null;
    	
        this.jsonObj = json;

        this.annotId = json.has("annotId") ? json.getInt("annotId") : -1;

        if(json.has("annotClientId")){
        	this.annotClientId = json.getString("annotClientId");
        }
        
        this.posX = json.getInt("posX");

        this.posY = json.getInt("posY");

        this.width = json.getInt("width");

        this.height = json.getInt("height");

        this.zIndex = json.getInt("zIndex");

        this.docUri = URISolver.resolve(json.getString("docUri"));

        this.pageIndex = json.getInt("pageIndex");

        this.annotationType = json.getString("annotationType");
        this.createdBy = json.getString("createdBy");
        
        
        this.creationTime = json.getString("creationTime");
        
        if(json.has("modifTime"))
        {
        	this.modifTime = json.getString("modifTime");	
        }
        else
        {
        	this.modifTime  = this.creationTime;
        }
        

        this.bgColor = json.has("bgColor") ? json.getString("bgColor") : "000000";

        this.opacity = (float) (json.has("opacity") ? json.getDouble("opacity") > 1 ? 1.0 : json.getDouble("opacity") < 0 ? 0 : json.getDouble("opacity") : 1.0);

        initRights();
        
        loadAnnotationData(json);

    }

    private void initRights() throws Exception {
        this.vAnnotRights = new Vector<AnnotRights>();
        if (jsonObj.has("RIGHTS")) {
            JSONArray arrayJsonRight = jsonObj.getJSONArray("RIGHTS");
            JSONObject jsonRight = null;
            AnnotRights annotRight = null;
            for (int i = 0; i < arrayJsonRight.length(); i++) {
                jsonRight = new JSONObject(arrayJsonRight.getString(i)).getJSONObject("RIGHT");
                annotRight = new AnnotRights(
                        jsonRight.getString("TYPE"),
                        jsonRight.getString("NAME"),
                        jsonRight.getBoolean("VIEW"),
                        jsonRight.getBoolean("FORCED"),
                        jsonRight.getBoolean("EXCLUSIVE"));
                vAnnotRights.add(annotRight);
            }
        }
    }

    protected abstract void loadAnnotationData(JSONObject json) throws Exception;

    public Element toJdom() {
        Element eltAnnotation = new Element("ANNOTATION");
        addFieldElement(eltAnnotation, "annotId", getAnnotId());
        addFieldElement(eltAnnotation, "annotClientId", getAnnotClientId());
        addFieldElement(eltAnnotation, "posX", getPosX());
        addFieldElement(eltAnnotation, "posY", getPosY());
        addFieldElement(eltAnnotation, "width", getWidth());
        addFieldElement(eltAnnotation, "height", getHeight());
        addFieldElement(eltAnnotation, "zIndex", getzIndex());
        addFieldElement(eltAnnotation, "bgColor", getBgColor());
        addFieldElement(eltAnnotation, "opacity", getOpacity());
        addFieldElement(eltAnnotation, "docUri", getDocUri());
        addFieldElement(eltAnnotation, "pageIndex", getPageIndex());
        addFieldElement(eltAnnotation, "annotationType", getAnnotationType());
        addFieldElement(eltAnnotation, "Type", getAnnotationType());
        addFieldElement(eltAnnotation, "type", getAnnotationType());
        addFieldElement(eltAnnotation, "annotationName", getAnnotationType());
        addFieldElement(eltAnnotation, "annotationBase", getAnnotationType());
        addFieldElement(eltAnnotation, "createdBy", getCreatedBy());
        addFieldElement(eltAnnotation, "creationTime", getCreationTime());
        addFieldElement(eltAnnotation, "modifTime", getModifTime());
        if (vAnnotRights.size() > 0) {
            Element eltRights = new Element("RIGHTS");
            for (AnnotRights rights : vAnnotRights) {
                eltRights.addContent(rights.toJdom());
            }
            eltAnnotation.addContent(eltRights);
        }

        if (!htAnnotData.isEmpty()) {
            Element eltAnnotData = new Element("ANNOTATION_DATA");
            for (Enumeration<String> e = htAnnotData.keys(); e.hasMoreElements();) {
                String name = e.nextElement();
                addFieldElement(eltAnnotData, name, htAnnotData.get(name));
            }
            eltAnnotation.addContent(eltAnnotData);
        }

        return eltAnnotation;
    }

    protected void addFieldElement(Element root, String tagname, Object value) {
        Element elt = new Element(tagname);
        try {
            if (value == null) {
                value = "";
            }
            elt.addContent(new CDATA(value.toString()));
        }
        catch (Exception e) {
            elt.addContent(new CDATA("unparsable body"));
            e.printStackTrace();
        }
        root.addContent(elt);
    }

    public JSONObject getJsonObj() {
        return jsonObj;
    }
    public JSONObject getExtraParams() {
        return extraparams;
    }
    
    public void setAnnotId(int annotId){
    	this.annotId = annotId;
    }

    public int getAnnotId() {
        return annotId;
    }
    
    public String getAnnotClientId() {
    	return annotClientId;
    }

    public int getPosX() {
        return posX;
    }

    public int getPosY() {
        return posY;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getzIndex() {
        return zIndex;
    }

    public ESURI getDocUri() {
        return docUri;
    }

    public int getPageIndex() {
        return pageIndex;
    }

    public void setPageIndex(int idx) {
    	this.pageIndex = idx;
    }

    public String getAnnotationType() {
        return annotationType;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public String getCreationTime() {
        return creationTime;
    }
    
    public String getModifTime() {
        return modifTime;
    }    

    public String getBgColor() {
        return bgColor;
    }

    public float getOpacity() {
        return opacity;
    }

    public Vector<AnnotRights> getvAnnotRights() {
        return vAnnotRights;
    }

    public Hashtable<String, Object> getAnnotData() {
        return htAnnotData;
    }

    public static class AnnotComparator implements Comparator<IAnnotation> {

        public int compare(IAnnotation annot1, IAnnotation annot2) {
            return Integer.valueOf(annot1.getzIndex()).compareTo(Integer.valueOf(annot2.getzIndex()));
        }

    }

    /**
     * @param userCode
     * @return true if has right on annotation
     * @throws Exception
     */
    public AnnotRights getUserRight(String userCode) throws Exception {
        AnnotRights userRights = null;
        if (!this.createdBy.equalsIgnoreCase(userCode)) {
            for (AnnotRights right : vAnnotRights) {
                String actorName = right.getActorName();
                if (ActorType.STR_USER.equalsIgnoreCase(right.getActorType())) {
                    if (actorName.equalsIgnoreCase(userCode)) {
                        userRights = right;
                    }
                }
                else {
                    RoleAPI role = new RoleAPI(actorName);
                    Vector<UserAPI> vUsers = role.getUsers();
                    for (UserAPI userAPI : vUsers) {
                        if (userAPI.getUser().getUserCode().equalsIgnoreCase(userCode)) {
                            userRights = right;
                        }
                    }
                }
                if(userRights != null) {
                    if(userRights.isViewable()) {
                        break;
                    }
                }
            }
        }
        else {
            //userRights = new AnnotRights(ActorType.strUser, userCode, true, false,false);
        	userRights = new AnnotRights(ActorType.STR_USER, userCode, true, false,false);
        }
        return userRights;
    }

    
    public class AnnotRights {

        String  actorType;

        String  actorName;

        boolean viewable;

        boolean forced;
        boolean exclusive;

        public AnnotRights(String actorType, String actorName, boolean view, boolean forced, boolean exclusive) {
            this.actorType = actorType;
            this.actorName = actorName;
            this.viewable = view;
            this.forced = forced;
            this.exclusive = exclusive;
        }

        public String getActorType() {
            return actorType;
        }

        public String getActorName() {
            return actorName;
        }

        public boolean isViewable() {
            return viewable;
        }

        public boolean isForced() {
            return forced;
        }
        
        public boolean isExclusive(){
        	return exclusive;
        }

        public Element toJdom() {
            Element eltRight = new Element("RIGHT");
            addFieldElement(eltRight, "TYPE", getActorType());
            addFieldElement(eltRight, "NAME", getActorName());
            addFieldElement(eltRight, "VIEW", isViewable());
            addFieldElement(eltRight, "FORCED", isForced());
            addFieldElement(eltRight, "EXCLUSIVE", isExclusive());
            return eltRight;
        }
    }

	public void setAnnotData(Hashtable<String, Object> annotData) {
		htAnnotData=annotData;
		
	}
}
