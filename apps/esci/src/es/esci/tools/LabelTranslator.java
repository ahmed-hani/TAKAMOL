/*
 * Created on 25 avr. 2013
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.esci.tools;

import java.io.File;
import java.io.IOException;
import java.util.Iterator;

import org.apache.commons.io.FileUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.Dico;

public class LabelTranslator {

    private String solrHome = clsStaticData.getParamString("esci.solr.home");

    public LabelTranslator() {
    }

    public JSONObject translate(String coreName) {
        JSONObject trans = new JSONObject();
        Dico dico = new Dico();
        String lang = CurrentESSession.getPreferedUserLanguage();
        String filePath = solrHome + "/" + coreName + "/conf/" + coreName + ".js";
        File file = new File(filePath);
        if (file.exists()) {
            try {
                String jsText = FileUtils.readFileToString(file);
                int p = jsText.indexOf("es = {\n");
                if (p > -1) {
                    jsText = jsText.substring(p);
                }
                JSONObject json = new JSONObject("{" + jsText + "}");
                if (json != null && json.has("es")) {
                    JSONObject es = json.getJSONObject("es");
                    prepare(es, dico, lang, trans);
                }
                
            }
            catch (IOException | JSONException e) {
                e.printStackTrace();
            }
        }
        return trans;
    }
    
    public String translateContent(String content) {
        String ret = "";
        try {
            Dico dico = new Dico();
            String lang = CurrentESSession.getPreferedUserLanguage();
            JSONObject json = new JSONObject("{" + content + "}");
            if (json != null && json.has("es")) {
                JSONObject es = json.getJSONObject("es");
                prepare(es, dico, lang, new JSONObject());
                ret = "es = " + es.toString();
            }
        }
        catch (JSONException e) {
            clsStaticData.tra.error(e);
        }
        return ret;
    }
    
    private void prepare(Object source, Dico dico, String lang, JSONObject jsDico) throws JSONException {
        if (source instanceof JSONObject) {
            JSONObject obj = (JSONObject) source;
            Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                String key = it.next();
                Object item = obj.get(key);
                if (item instanceof JSONObject || item instanceof JSONArray) {
                    prepare(item, dico, lang, jsDico);
                } else if (item instanceof String && (key.equals("label") || key.equals("title"))) {
                    String label = (String) item;
                    String text = dico.translate(label, lang);
                    if (!text.equals(label)) {
                        obj.put(key, text);
                        jsDico.put(label, text);
                    }
                }
            }
        } else if (source instanceof JSONArray) {
            JSONArray array = (JSONArray) source;
            for (int i = 0; i < array.length(); i++) {
                Object item = array.get(i);
                if (item instanceof JSONObject || item instanceof JSONArray) {
                    prepare(item, dico, lang, jsDico);
                }
            }
        }
    }
}
