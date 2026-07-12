/*
 * Created on 21 juil. 2011
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.esci.admin;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Properties;

import org.apache.commons.io.FileUtils;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.JDOMException;
import org.jdom.input.SAXBuilder;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import es.cls.core.clsStaticData;
import es.cls.core.template.Template;
import es.cls.core.tools.xml.clsJDOM;
import es.esci.tools.ResourceManager;
import freemarker.template.SimpleHash;
import freemarker.template.TemplateModel;

public class GlobalParams {
    private String fileInputDir;
    private String mediaServerPath;
    private String sttServerPath;
    private String sttLocalPath;
    private List<HashMap<String, String>> videoFormats;
    private List<HashMap<String, String>> audioFormats;
    final private String FFMPEG_ARGS_FILE = "ffmpeg-other-arguments.properties";
    
    public GlobalParams() {
        fileInputDir = clsStaticData.getParamString("esci.esciServerInputPath");
        mediaServerPath = clsStaticData.getParamString("esci.mediaServerPath");
        sttServerPath = clsStaticData.getParamString("esci.sttServerPath");
        sttLocalPath = clsStaticData.getParamString("esci.sttServerPathFromMediaServer");
        try {
            Document videoDoc = getMediaDoc("video-formats.xml");
            videoFormats = eltToList(videoDoc.getRootElement());
            Document audioDoc = getMediaDoc("audio-formats.xml");
            audioFormats = eltToList(audioDoc.getRootElement());
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private File getMediaFile(String fileName) {
        return ResourceManager.getFile("apps/esci/conf/media/" + fileName);
    }
    
    private Document getMediaDoc(String fileName) throws JDOMException, IOException {
        SAXBuilder builder = new SAXBuilder();
        Document doc = builder.build(getMediaFile(fileName));
        return doc;
    }
    
    private List<HashMap<String, String>> eltToList(Element root) {
        List<HashMap<String, String>> list = new ArrayList<HashMap<String,String>>();
        List<Element> formats = root.getChildren();
        for (Element format : formats) {
            HashMap<String, String> map = new HashMap<String, String>();
            for (Element elt : (List<Element>) format.getChildren()) {
                map.put(elt.getName(), elt.getTextTrim());
            }
            list.add(map);
        }
        return list;
    }
    
    public HashMap<String, Object> getParams() {
        HashMap<String, Object> map = new HashMap<String, Object>();
        for (Field field : getClass().getDeclaredFields()) {
            try {
                map.put(field.getName(), field.get(this));
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
        return map;
    }
    
    public String toJSONString() {
        return JSONObject.toJSONString(getParams());
    }
    
    public void setParams(String json) {
        try {
            JSONObject jso = (JSONObject) new JSONParser().parse(json);
            clsStaticData.setParamString("esci.esciServerInputPath", (String) jso.get("fileInputDir"), true);
            clsStaticData.setParamString("esci.mediaServerPath", (String) jso.get("mediaServerPath"), true);
            clsStaticData.setParamString("esci.sttServerPath", (String) jso.get("sttServerPath"), true);
            clsStaticData.setParamString("esci.sttServerPathFromMediaServer", (String) jso.get("sttLocalPath"), true);
            Boolean deployTransScript = (Boolean) jso.get("deployTransScript"); 
            Boolean deploySttScript = (Boolean) jso.get("deploySttScript"); 
            
            JSONArray formats = (JSONArray) jso.get("videoFormats");
            saveFormatsFile("video-formats.xml", formats);
            
            formats = (JSONArray) jso.get("audioFormats");
            saveFormatsFile("audio-formats.xml", formats);
            
            if (deployTransScript.booleanValue()) {
                deployTranscodingScript();
            }
            
            if (deploySttScript.booleanValue()) {
                deploySttScript();
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void saveFormatsFile(String fileName, JSONArray formats) throws Exception {
        Document doc = new Document();
        Element root = new Element("formats");
        doc.setRootElement(root);
        
        for (Object obj : formats.toArray()) {
            Element formatElt = new Element("format");
            root.addContent(formatElt);
            JSONObject format = (JSONObject) obj;
            addIfExistent(formatElt, format, "name");
            addIfExistent(formatElt, format, "outputSize");
            addIfExistent(formatElt, format, "videoBitRate");
            addIfExistent(formatElt, format, "audioBitRate");
        }
        
        File file = ResourceManager.getFile("apps/esci/conf/media/" + fileName, true);
        FileOutputStream fos = new FileOutputStream(file);
        clsJDOM.getXMLOutPutter("  ", true).output(doc, fos);
        fos.close();
    }
    
    private void addIfExistent(Element formatElt, JSONObject format, String key) {
        if (format.containsKey(key)) {
            formatElt.addContent(new Element(key).setText((String) format.get(key)));
         }
    }
    
    public void deployTranscodingScript() throws Exception {
        Properties args = new Properties();
        args.load(new FileInputStream(clsStaticData.getContextPath() + "/apps/esci/conf/media/" + FFMPEG_ARGS_FILE));
        Document doc = new Document();
        Element root = new Element("formats");
        doc.setRootElement(root);
        
        Element video = new Element("video");
        root.addContent(video);
        feedDoc(video, args, "video-formats.xml");

        Element audio = new Element("audio");
        root.addContent(audio);
        feedDoc(audio, args, "audio-formats.xml");
        
        Template template = new Template("apps/esci/conf/model/transcode.bash");
        SimpleHash hash = new SimpleHash();
        @SuppressWarnings("deprecation") //SuppressWarningsFreeMarker
        TemplateModel model = new freemarker.ext.jdom.NodeListModel(doc);
        hash.put("root", model);
        String script = template.processByFM(hash, template.getText());
        File file = new File (mediaServerPath + "/transcode.bash");
        FileUtils.writeStringToFile(file, script);
    }
    
    public void deploySttScript() throws IOException {
        File model = new File(clsStaticData.getContextPath() + "/apps/esci/conf/model/extract.bash");
        File script = new File(sttServerPath + "/extract.bash");
        FileUtils.copyFile(model, script);
    }
    
    private void feedDoc(Element elt, Properties args, String fileName) throws JDOMException, IOException {
        Document mediaDoc = getMediaDoc(fileName);
        Element mediaRoot = mediaDoc.getRootElement();
        for (Element format : (List<Element>) mediaRoot.getChildren()) {
            String name = format.getChildText("name");
            String arg = args.getProperty(name);
            format.addContent(new Element("arg").setText(arg));
            Element newElt = new Element("format");
            newElt.addContent(format.cloneContent());
            elt.addContent(newElt);
        }
    }
    
    /**
     * @return the fileInputDir
     */
    public String getFileInputDir() {
        return fileInputDir;
    }
    /**
     * @return the mediaServerPath
     */
    public String getMediaServerPath() {
        return mediaServerPath;
    }
    /**
     * @return the sttServerPath
     */
    public String getSttServerPath() {
        return sttServerPath;
    }
    /**
     * @return the sttLocalPath
     */
    public String getSttLocalPath() {
        return sttLocalPath;
    }
    /**
     * @return the videoFormats
     */
    public List<HashMap<String, String>> getVideoFormats() {
        return videoFormats;
    }
    /**
     * @return the audioFormats
     */
    public List<HashMap<String, String>> getAudioFormats() {
        return audioFormats;
    }
    
}
