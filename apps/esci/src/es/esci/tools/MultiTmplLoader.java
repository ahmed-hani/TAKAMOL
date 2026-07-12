/*
 * Created on 15 oct. 2012
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.esci.tools;

import java.io.File;
import java.util.HashMap;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

import org.apache.commons.io.FileUtils;

import es.cls.core.clsStaticData;
import es.cls.core.template.Template;
import es.cls.dynapi.annot.Description;
import es.cls.dynapi.annot.Module;
import es.cls.dynapi.annot.ModuleObject;

@Module(name = "esca", title = "Content Analytics")
@ModuleObject(name = "escaTools", desc = "ES-CA Tools", module = "esca")
@Path("/tmpl")
public class MultiTmplLoader {

    private String indexName;
    
    public MultiTmplLoader() {
    }
    
    public MultiTmplLoader(String indexName) {
        this.indexName = indexName;
    }
    
    @GET
    @Path("all")
    @Produces(MediaType.TEXT_PLAIN)
    @Description("Get all jquery template files")
    public String loadAll() {
        return loadAllTemplates();
    }
    

    private String loadAllTemplates() {
        StringBuffer sbf = new StringBuffer(2048);
        HashMap<String, File> map = new HashMap<String, File>();
        Template template = new Template();
        
        String relDirPath = "apps/esci/ui/tmpl"; 
        File localDir = new File(clsStaticData.getContextPath() + "/" + relDirPath);
        prepFileMap(localDir, map);
        File wsDir = ResourceManager.getFile(relDirPath);
        prepFileMap(wsDir, map);
        if (indexName != null && indexName.length() > 0) {
            if (!indexName.startsWith("/")) {
                indexName = "/" + indexName;
            }
            File specDir = ResourceManager.getFile("apps/esci/ui/tmpl" + indexName);
            prepFileMap(specDir, map);
            specDir = ResourceManager.getFile(relDirPath + indexName);
            prepFileMap(specDir, map);
        }
        
        for (File file : map.values()) {
            try {
                String html = FileUtils.readFileToString(file);
                html = template.fillESVariables(html);
                String name = file.getName();
                String[] parts = name.split("\\.");
                sbf.append("<script id=\"" + parts[0] + "\" type=\"text/x-jquery-tmpl\">\n");
                sbf.append(html);
                sbf.append("</script>\n\n");
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        return sbf.toString();
    }

    
    private void prepFileMap(File dir, HashMap<String, File> map) {
        if (dir.exists()) {
            File[] files = dir.listFiles();
            for (File file : files) {
                String name = file.getName();
                if (file.isFile()) {
                    map.put(name, file);
                }
            }
        }
    }

}
