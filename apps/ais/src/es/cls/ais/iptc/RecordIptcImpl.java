package es.cls.ais.iptc;

import java.io.File;
import java.util.Hashtable;
import java.util.List;

import org.jdom.Element;

import es.cls.core.clsStaticData;
import es.cls.doc.RecordSetter;
import es.cls.doc.RecordSetterImpl;

/**
 * </br>
 * $Revision: 1.1 $
 * </br>
 * $Date: 2017/06/21 08:14:05 $
 */
public class RecordIptcImpl extends RecordSetterImpl implements RecordSetter {

    @SuppressWarnings("unchecked")
    public void update(Hashtable<String, Object> fields) throws Exception {
        File f = getFile();
        aisIPTC iptc = new aisIPTC(f.getAbsolutePath());
        if (iptc.extractIPTC(aisIPTC.EXIF | aisIPTC.IPTC) == 0) {
            java.util.HashMap<String, String> map = iptc.getIPTCMap();
            map.put(PROP_FILEPATH, f.getPath());
            map.put(PROP_FILENAME, f.getName());

            Element elt = (Element) getParameter("mapping");
            List<Element> lst = elt.getChildren();
            for (int i = 0; i < lst.size(); i++) {
                Element field = lst.get(i);
                String col = field.getAttributeValue("name");
                String iptcmap = field.getTextTrim();
                // clsStaticData.tra.info("col " + col +" iptc "+iptcmap );
                if (map.containsKey(iptcmap)) {
                    fields.put(col, map.get(iptcmap));
                }
            }
        }
        else {
            clsStaticData.tra.info("Can't read [" + f.getAbsolutePath() + "]");
        }

    }

    public static void main(String[] args) {

    }

}
