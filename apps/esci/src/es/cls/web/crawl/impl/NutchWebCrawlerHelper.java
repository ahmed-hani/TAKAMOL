package es.cls.web.crawl.impl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import es.cls.core.clsStaticData;
import es.cls.core.tools.MiscTool;

public class NutchWebCrawlerHelper {

    public static List<String> getRegExpUrlFilter() {
        List<String> ret = new ArrayList<String>();
        try {
            MiscTool.getFileContent(clsStaticData.getContextPath() + "/apps/esci/conf/nutch/eversuite/regex-urlfilter-es.txt", ret);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        return ret;
    }

    public static List<String> getPrefixUrlFilter() {
        List<String> ret = new ArrayList<String>();
        
        try {
            MiscTool.getFileContent(clsStaticData.getContextPath() + "/apps/esci/conf/nutch/eversuite/prefix-urlfilter-es.txt", ret);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        return ret;
    }

}
