package es.esci.trends;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.math3.stat.StatUtils;
import org.apache.commons.math3.stat.regression.SimpleRegression;
import org.apache.solr.common.util.NamedList;
import org.json.JSONException;
import org.json.JSONObject;

import com.google.gson.Gson;

import es.cls.core.clsStaticData;

public class Trends extends TrendsCommon {
    private int minPeriods = 0;
    private String[] fields;
    private String dateField;
    
    public Trends() {
        
    }
    
    public Map<String, String[]> prepParams(Map<String, String[]> params) {
        Map<String, String[]> retMap = new HashMap<>();
        for (Entry<String, String[]> param : params.entrySet()) {
            retMap.put(param.getKey(), param.getValue());
        }

        dateField = getParam(params, "trends.df");
        String fl = getParam(params, "trends.fl");
        if (fl != null && fl.length() >= 0 && dateField != null && dateField.length() > 0) {
            TrendsPeriod period = new TrendsPeriod(params);
            minPeriods = (period.getNbr() * 30 / 100) + 1;  
            
            fields = fl.split(",");
            JSONObject facet = new JSONObject();
            for (String field : fields) {
                JSONObject fieldObj = new JSONObject();
                try {
                    facet.putOpt(field, fieldObj);
                    fieldObj.put("type", "terms");
                    fieldObj.put("field", field);
                    fieldObj.put("limit", 100);
                    JSONObject dateFacet = new JSONObject();
                    fieldObj.put("facet", dateFacet);
                    JSONObject dfObj = new JSONObject();
                    dateFacet.put(dateField, dfObj);
                    dfObj.put("type", "range");
                    dfObj.put("field", dateField);
                    dfObj.put("start", period.getStart());
                    dfObj.put("end", period.getEnd());
                    dfObj.put("gap", "+1" + period.getGap());
                    dfObj.put("limit", -1);
                    retMap.put("json.facet", new String[] {facet.toString()});
                }
                catch (JSONException e) {
                    clsStaticData.tra.error(e);
                }
            }
        }
        return retMap;
    }
    
    Comparator<Object> comp = new Comparator<Object>() {
        @Override
        public int compare(Object o1, Object o2) {
            double d1 =  (double) ((Map<String, Object>) o1).get("rslope");
            double d2 =  (double) ((Map<String, Object>) o2).get("rslope");
            return Double.compare(d2, d1);
        }
    };
    
    Comparator<Object> comp2 = new Comparator<Object>() {
        @Override
        public int compare(Object o1, Object o2) {
            double r1 =  (double) ((Map<String, Object>) o1).get("count");
            double r2 =  (double) ((Map<String, Object>) o2).get("count");
            return Double.compare(r2, r1);
        }
    };
    
    public String process(NamedList<Object> rsp) {
        String ret;
        String str = (String) rsp.get("response");
        Gson gson = new Gson();
        Map<String, Object> obj = gson.fromJson(str, Map.class);
        
        Map<String, Object> facetsObj = (Map<String, Object>) obj.get("facets");
        for (String field : fields) {
            Map<String, Object> fieldObj = (Map<String, Object>) facetsObj.get(field);
            List<?> termList = (List<?>) fieldObj.get("buckets");
            for (int i = termList.size() - 1; i >= 0; i--) {
                Map<String, Object> elt = (Map<String, Object>) termList.get(i);
                Map<String, Object> dfObj = (Map<String, Object>) elt.get(dateField);
                List<?> list = (List<?>) dfObj.get("buckets");
                
                SimpleRegression sr = new SimpleRegression();
                int ctr = 0;
                double[] vals = new double[list.size()];
                for (int j = 0; j < list.size(); j++) {
                    Map<String, Object>  valMap = (Map<String, Object> ) list.get(j); 
                    double count = (double) valMap.get("count");
                    vals[j] = count;
                    if (count > 0) {
                        ctr++;
                    }
                    sr.addData(j + 1, count);
                }
                double rslope = sr.getR();
                double a = sr.getSlope();
                double b = sr.getIntercept();
                if (ctr <= minPeriods) {
                    termList.remove(i);
                } else {
                    elt.put("orig", Double.isNaN(sr.getIntercept()) ? 0 : sr.getIntercept());
                    elt.put("rslope", Double.isNaN(rslope) ? 0 : rslope);
                    elt.put("a", Double.isNaN(a) ? 0 : a);
                    elt.put("b", Double.isNaN(b) ? 0 : b);
                    if (vals.length >= 4) {
                        double m1 = StatUtils.mean(vals, vals.length - 4, 3);
                        double m2 = StatUtils.mean(vals, vals.length - 3, 3);
                        double y = a * (vals.length - 1) + b;
                        String info = null;
                        if (m1 < y && m2 < y) {
                            info = "ad";
                        } else if (m1 > y && m2 > y) {
                            info = "au";
                        } else if (m1 < y && m2 > y) {
                            info = "cu";
                        } else if (m1 > y && m2 < y) {
                            info = "cd";
                        }
                        if (info != null) {
                            elt.put("info", info);
                        }
                    }
                }
            }
            
            Collections.sort(termList, comp);
            for (int i = 0; i < termList.size(); i++) {
                Map<String, Object>  map = (Map<String, Object> ) termList.get(i);
                map.put("cr", i + 1);
            }
            Collections.sort(termList, comp2);
            for (int i = 0; i < termList.size(); i++) {
                Map<String, Object>  map = (Map<String, Object> ) termList.get(i);
                map.put("ir", i + 1);
            }

        }
        
        gson = new Gson();
        ret = gson.toJson(obj);
        return ret;
    }
    

}
