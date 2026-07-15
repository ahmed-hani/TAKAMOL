package es.esci.trends;

import java.util.Map;

public class TrendsCommon {

    protected String getParam(Map<String, String[]> params, String name) {
        String ret = null;
        String[] value = params.get(name);
        if (value != null && value.length > 0) {
            ret = value[0];
        }
        return ret;
    }

    protected String getParam(Map<String, String[]> params, String name, String defaultValue) {
        String ret = null;
        String[] value = params.get(name);
        if (value != null && value.length > 0) {
            ret = value[0];
        }
        if (ret == null) {
            ret = defaultValue;
        }
        return ret;
    }

}
