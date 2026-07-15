package es.gwt.shared.ais;

import java.io.Serializable;
import java.util.HashMap;

import com.google.gwt.regexp.shared.MatchResult;
import com.google.gwt.regexp.shared.RegExp;

public class Stamp implements Serializable {

    public static enum Properties {
        DATA, TEMPLATE, TEMPLATE_DATA, TYPE, ID;
    }
    HashMap<String, String> properties;
    double height;
    double width;
    
    
    public Stamp() {}
    
    public Stamp(HashMap<String, String> props, double height, double width) {
        this.properties = props;
        this.height = height;
        this.width = width;
    }
    public String getId() {
        return properties.get(Properties.ID.name());
    }
    public String getData() {
        return properties.get(Properties.DATA.name());
    }
    public void setData(String data) {
        properties.put(Properties.DATA.name(), data);
    }
    public String getTemplateData() {
        return properties.get(Properties.TEMPLATE_DATA.name());
    }
    
    public String getHtml() {
        // "<div style='background-image:url(data:type;base64,$data); background-size:100% 100%; background-repeat:no-repeat; background-attachment:inherit' ></div>"
        String res = null;
        if (getTemplateData()!=null) {
            res = getTemplateData();
            RegExp regex=RegExp.compile("\\$\\{\\w*\\}*","gm");
            int fromIndex=0;
            int length=getTemplateData().length();
            MatchResult result;
            while (fromIndex < length) {
                result=regex.exec(getTemplateData());
                if (result == null) {
                    break;
                }
                String match=result.getGroup(0);
                String property = match.substring(2, match.length()-1).toUpperCase();
                String value = properties.get(Properties.valueOf(property).name());
                if (value!=null && !value.isEmpty()) {
                    res = res.replace(match, value);
                }

            }
        }
        return res;
    }
    public String getType() {
        return properties.get(Properties.TYPE.name());
    }
    public String getProperty(String propertyName) {
        return properties.get(propertyName);
    }
    

    public double getHeight() {
        return height;
    }
    
    public double getWidth() {
        return width;
    }

    public HashMap<String, String> getProperties() {
        return properties;
    }
    
    public HashMap<String, String> getPropertiesNoData() {
        HashMap<String, String> propsNoData = new HashMap<String, String>();
        propsNoData.putAll(properties);
        propsNoData.remove(Properties.DATA.name());
        propsNoData.remove(Properties.TEMPLATE_DATA.name());
        return propsNoData;
    }
    
}
