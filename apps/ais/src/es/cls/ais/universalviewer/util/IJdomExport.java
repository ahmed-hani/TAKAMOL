package es.cls.ais.universalviewer.util;

import org.jdom.CDATA;
import org.jdom.Element;

public abstract class IJdomExport {
    public abstract Element toJdom(boolean withAnnotation);

    /**
     * build an element field
     * 
     * @param root
     * @param tagname
     * @param value
     */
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
}
