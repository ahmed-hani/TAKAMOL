/*
 * Created on 4 mars 2014
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.esci.qry;


import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlRootElement;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import es.cls.qry.QueryImpl;

@XmlRootElement
public class EscaQuery extends QueryImpl {
    
    public EscaQuery(int id) {
        super(id);
    }

    public String getQueryText() {
        String queryText = null;
        String content = getContent();
        try {
            JSONArray json = new JSONArray(content);
            queryText = getQueryPart(json.get(0), content);
        }
        catch (JSONException e) {
            e.printStackTrace();
        }
        return queryText;
    }
    
    private String getQueryPart(Object obj, String oper) throws JSONException {
        if (obj instanceof JSONArray) {
            List<String> list = new ArrayList<>();
            JSONArray array = (JSONArray) obj;
            for (int i = 0; i < array.length(); i++) {
                Object item = array.get(i);
                String part = getQueryPart(item, oper);
                list.add(part);
            }
            
            String str = "(" + StringUtils.join(list.listIterator(), " " + oper + " ") + ")";
            return str;
        } else {
            JSONObject map = (JSONObject) obj;
            String objType = map.getString("type");
            if (objType.equals("oper")) {
                return getQueryPart(map.getJSONArray("subQuery"), map.getString("value"));
            } else {
                String objOper = map.getString("oper");
                String objInp1 = map.getString("inp1");
                String objInp2 = null;
                if (map.has("inp2")) {
                    objInp2 = map.getString("inp2");
                }
                
                if (objOper.equals("<")) {
                    objInp2 = objInp1;
                    objInp1 = "*";
                } else if (objOper.equals(">")) {
                    objInp2 = "*";
                } 
                
                if (map.has("date")) {
                    if (objInp2 == null) {
                        objInp2 = objInp1;
                    }
                    if (objInp1.length() == 10) {
                        objInp1 += "T00:00:00Z";
                    }
                    if (objInp2.length() == 10) {
                        objInp2 += "T24:00:00Z";
                    }
                }
                
                String crit = "";
                if (objInp2 != null) {
                    crit = "[" + objInp1 + " TO " + objInp2 + "]";
                } else {
                    crit = objInp1;
                }
                String str = map.getString("fieldName") + ":" + crit;
                return str;
            }
        }

    }
}
