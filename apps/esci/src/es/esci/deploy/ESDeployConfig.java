package es.esci.deploy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

public class ESDeployConfig {
    String coreName;
    List<Map<String, String>> dbsources;
    
    
    public ESDeployConfig(JSONObject config) {
        loadJSONConfig(config);
    }
    
    
    private void loadJSONConfig(JSONObject config) {
        try {
            if (config != null) {
                coreName = config.getString("name");
                if (coreName != null && !coreName.isEmpty()) {
                    JSONArray sources = config.getJSONArray("sources");
                    if (sources!=null && sources.length()>0) {
                        dbsources = new ArrayList<>();
                        Map<String, String> mpSource;
                        for (int i=0;i<sources.length();i++) {
                            mpSource = new HashMap<>();
                            JSONObject source = sources.getJSONObject(i);
                            JSONArray names = source.names();
                            for (int j=0;j<names.length();j++) {
                                String name = names.getString(j);
                                String value = source.getString(name);
                                mpSource.put(name, value);
                            }
                            dbsources.add(mpSource);
                        }
                    }
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }


    public String getCoreName() {
        return coreName;
    }
    public void setCoreName(String coreName) {
        this.coreName = coreName;
    }
    public List<Map<String, String>> getDbsources() {
        return dbsources;
    }
    public void setDbsources(List<Map<String, String>> dbsources) {
        this.dbsources = dbsources;
    }
    
    
    
}
