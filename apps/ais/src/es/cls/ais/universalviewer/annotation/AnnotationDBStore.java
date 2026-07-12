package es.cls.ais.universalviewer.annotation;

import java.sql.Clob;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.List;
import java.util.Vector;

import org.jdom.CDATA;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.XML;

import es.cls.ais.universalviewer.annotation.GenericAnnotation.AnnotRights;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.db.ModifyFcts;
import es.cls.core.session.CurrentESSession;
import es.cls.orm.hib.Converter;
import es.cls.uri.ESURI;
import es.cls.ais.universalviewer.cache.FileInfo;
import es.cls.ais.universalviewer.cache.Page;
import es.cls.ais.universalviewer.cache.ViewerFile;

public class AnnotationDBStore {
    private Hashtable<Integer, Vector<IAnnotation>> annotations;

    private Hashtable<Integer, Vector<IAnnotation>> forcedAnnotations;

    private Hashtable<Integer, Vector<IAnnotation>> otherAnnotations;

    public AnnotationDBStore(){
    	
    }
    
    public AnnotationDBStore(ESURI docuri) throws Exception {
        DBUtil db = null;
        ResultSet rs = null;
        try {
            db = new DBUtil(clsStaticData.dPortalDBName);
            String sqlQuery = "SELECT * FROM CSVIEWER_ANNOTS WHERE DOCURI='" + docuri.toString() + "'";
            rs = db.execQuery(sqlQuery);
            initFromRS(rs);
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(db);
        }
    }
    
    @SuppressWarnings("unchecked")
    private void initFromRS(ResultSet rs) throws Exception {
        JSONObject jsonObj = null;
        Vector<IAnnotation> vAnnotations = null;
        Vector<IAnnotation> vForcedAnnotations = null;
        Vector<IAnnotation> vOtherAnnotations = null;
        AnnotRights userRights = null;
        annotations = new Hashtable<Integer, Vector<IAnnotation>>();
        forcedAnnotations = new Hashtable<Integer, Vector<IAnnotation>>();
        otherAnnotations = new Hashtable<Integer, Vector<IAnnotation>>();
        while (rs.next()) {
        	if("ocr".equals(rs.getString("TYPE")))continue;
            jsonObj = new JSONObject();
            jsonObj.put("annotId", rs.getInt("DKEY"));
            jsonObj.put("docUri", rs.getString("DOCURI"));
            jsonObj.put("pageIndex", rs.getInt("PAGE"));
            jsonObj.put("annotationType", rs.getString("TYPE"));
            jsonObj.put("posX", rs.getInt("POSX"));
            jsonObj.put("posY", rs.getInt("POSY"));
            jsonObj.put("width", rs.getInt("WIDTH"));
            jsonObj.put("height", rs.getInt("HEIGHT"));
            jsonObj.put("zIndex", rs.getInt("ZINDEX"));
            jsonObj.put("bgColor", rs.getString("BGCOLOR"));
            jsonObj.put("opacity", rs.getDouble("OPACITY"));
            jsonObj.put("createdBy", rs.getString("CREATEDBY"));
            jsonObj.put("creationTime", rs.getString("CREATION_TIME"));
            jsonObj.put("modifTime", rs.getString("UPDATE_TIME"));
            Clob annotationClob=rs.getClob("ANNOTATION_DATA");
            String ann=Converter.clobToString(annotationClob);
            if (ann!= null) {
                JSONObject jsonData = XML.toJSONObject(ann).getJSONObject("ANNOTATION_DATA");
                if(jsonData.length() > 0) {
                    jsonObj.put("ANNOTATION_DATA", jsonData);
                }
            }
            Clob permissionClob=rs.getClob("PERMISSIONS");
            String perm=Converter.clobToString(permissionClob);
            if (perm != null) {
                //List<Element> lstRights = ESATools.XmlStringToJDOM(perm, true).getChildren("RIGHT");
            	List<Element> lstRights = ESATools.xmlStringToJDOM(perm, true).getChildren("RIGHT");
                JSONArray arrRights = new JSONArray();
                for (Element eltRight : lstRights) {
                    arrRights.put(XML.toJSONObject(ESATools.jdomToXmlString(eltRight, true)));
                }
                if(arrRights.length() > 0) {
                    jsonObj.put("RIGHTS", arrRights);
                }
            }
            IAnnotation annot = ViewerFile.getAnnotClass(rs.getString("TYPE"));
            annot.load(jsonObj);
            userRights = annot.getUserRight(CurrentESSession.getUserCode());
            
            if (userRights != null) {
                if (userRights.isViewable()) {
                    if (!annotations.containsKey(annot.getPageIndex())) {
                        vAnnotations = new Vector<IAnnotation>();
                        annotations.put(annot.getPageIndex(), vAnnotations);
                    }
                    else {
                        vAnnotations = annotations.get(annot.getPageIndex());
                    }
                    vAnnotations.add(annot);
                }
                else { // is forced
                    if (!forcedAnnotations.containsKey(annot.getPageIndex())) {
                        vForcedAnnotations = new Vector<IAnnotation>();
                        forcedAnnotations.put(annot.getPageIndex(), vForcedAnnotations);
                    }
                    else {
                        vForcedAnnotations = forcedAnnotations.get(annot.getPageIndex());
                    }
                    vForcedAnnotations.add(annot);
                }
            } else {
                if (!otherAnnotations.containsKey(annot.getPageIndex())) {
                    vOtherAnnotations = new Vector<IAnnotation>();
                    otherAnnotations.put(annot.getPageIndex(), vOtherAnnotations);
                }
                else {
                    vOtherAnnotations = otherAnnotations.get(annot.getPageIndex());
                }
                vOtherAnnotations.add(annot);
            }
        }
    }

    public Vector<IAnnotation> getAnnotationsByPage(int page) throws Exception {
        Vector<IAnnotation> vAnnots;
        vAnnots = annotations.get(page);
        if(vAnnots == null) {
            vAnnots = new Vector<IAnnotation>();
        }
        return vAnnots;
    }
    
    public Vector<IAnnotation> getForcedAnnotationsByPage(int page) throws Exception {
        Vector<IAnnotation> vAnnots;
        vAnnots = forcedAnnotations.get(page);
        if(vAnnots == null) {
            vAnnots = new Vector<IAnnotation>();
        }
        return vAnnots;
    }

    public void saveAnnotationsToDB(FileInfo info, String newUri) throws Exception {
        ModifyFcts modify = null;
        Hashtable<String, Object> htFields = null;
        Vector<IAnnotation> vXmlAnnots = null;
        Vector<IAnnotation> vForcedDbAnnots = null;
        Vector<IAnnotation> vOtherDbAnnots = null;
        try {
           ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
            modify = new ModifyFcts(arrerr);
            Vector<Hashtable<String, Object>> records = new Vector<Hashtable<String, Object>>();
            Hashtable<Integer, Page> htPages = info.getPages();

            for (Enumeration<Integer> e = htPages.keys(); e.hasMoreElements();) {
                Integer pageIndex = e.nextElement();
                Page page = info.getPage(pageIndex);
                
                // add all user annotations for the new version
                vXmlAnnots = page.getvAnnotations();
                for (IAnnotation annot : vXmlAnnots) {
                    if(!annot.getAnnotationType().equalsIgnoreCase("signature")) {
                        htFields = setAnnotFields(annot, newUri);
                        records.add(htFields);
                    }
                }
                
                // Add the forced annotations related to this user for the new version
                vForcedDbAnnots = forcedAnnotations.get(page.getIndex());
                if(vForcedDbAnnots != null) {
                    for (IAnnotation forcedAnnotDb : vForcedDbAnnots) {
                        htFields = setAnnotFields(forcedAnnotDb, newUri);
                        records.add(htFields);
                    }
                }
                
                // Add the annotations related to other users for the new version
                vOtherDbAnnots = otherAnnotations.get(page.getIndex());
                if(vOtherDbAnnots != null) {
                    for (IAnnotation otherAnnotDb : vOtherDbAnnots) {
                        htFields = setAnnotFields(otherAnnotDb, newUri);
                        records.add(htFields);
                    }
                }
            }

            modify.modifyOneTable(null, null, clsStaticData.dPortalDBName, "CSVIEWER_ANNOTS", true, null, records);
            modify.commitDBUtilPool();
        }
        catch (Exception e) {
            modify.rollBackDBUtilPool();
            e.printStackTrace();
            //throw e;
        }
        finally {
            modify.closeDBUtilPool();
        }
    }

    private Hashtable<String, Object> setAnnotFields(IAnnotation annot, String newDocUri) {
        Hashtable<String, Object> htFields = new Hashtable<String, Object>();
        htFields.put("CSVIEWER_ANNOTS.DOCURI", newDocUri);
        htFields.put("CSVIEWER_ANNOTS.PAGE", annot.getPageIndex());
        htFields.put("CSVIEWER_ANNOTS.TYPE", annot.getAnnotationType());
        htFields.put("CSVIEWER_ANNOTS.POSX", annot.getPosX());
        htFields.put("CSVIEWER_ANNOTS.POSY", annot.getPosY());
        htFields.put("CSVIEWER_ANNOTS.WIDTH", annot.getWidth());
        htFields.put("CSVIEWER_ANNOTS.HEIGHT", annot.getHeight());
        htFields.put("CSVIEWER_ANNOTS.ZINDEX", annot.getzIndex());
        htFields.put("CSVIEWER_ANNOTS.BGCOLOR", annot.getBgColor());
        htFields.put("CSVIEWER_ANNOTS.OPACITY", annot.getOpacity());
        htFields.put("CSVIEWER_ANNOTS.CREATEDBY", annot.getCreatedBy());
        htFields.put("CSVIEWER_ANNOTS.CREATION_TIME", annot.getCreationTime());
        htFields.put("CSVIEWER_ANNOTS.UPDATE_TIME", annot.getModifTime());
        Hashtable<String, Object> htAnnotData = annot.getAnnotData();
        
        Element eltAnnotData = new Element("ANNOTATION_DATA");
        for (Enumeration<String> e = htAnnotData.keys(); e.hasMoreElements();) {
            String name = e.nextElement();
            addFieldElement(eltAnnotData, name, htAnnotData.get(name));
        }
        htFields.put("CSVIEWER_ANNOTS.ANNOTATION_DATA", ESATools.jdomToXmlString(eltAnnotData, true));
        
        Vector<AnnotRights> vAnnotRights = annot.getvAnnotRights();
        Element eltRights = new Element("RIGHTS");
        for (AnnotRights rights : vAnnotRights) {
            eltRights.addContent(rights.toJdom());
        }
        htFields.put("CSVIEWER_ANNOTS.PERMISSIONS", ESATools.jdomToXmlString(eltRights, true));
        return htFields;
    }
    
    private void addFieldElement(Element root, String tagname, Object value) {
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
    

    public boolean hasAnnotations(String docuri) throws Exception {
        DBUtil db = null;
        ResultSet rs = null;
        try {
            db = new DBUtil(clsStaticData.dPortalDBName);
            String sqlQuery = "SELECT * FROM CSVIEWER_ANNOTS WHERE DOCURI='" + docuri + "'";
            rs = db.execQuery(sqlQuery);
            if(rs.next()){
            	return true;
            }
            return false;
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(db);
        }
    }
}
