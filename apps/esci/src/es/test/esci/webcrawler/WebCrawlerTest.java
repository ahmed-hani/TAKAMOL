package es.test.esci.webcrawler;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import org.apache.log4j.Level;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import junit.framework.TestCase;
import es.cls.core.tools.MiscTool;
import es.cls.web.crawl.CrawledURL;
import es.cls.web.crawl.WebCrawler;
import es.cls.web.crawl.impl.NutchWebCrawler;

public class WebCrawlerTest extends TestCase {
    private HashMap<String, Level> hshLevels = new HashMap<String, Level>();
    private String[] PDFLog4JLogger = {"java.net","org.apache.hadoop","org.apache.nutch"};

    public void testCrawlApache() throws Exception{
        File dest = File.createTempFile("crawl", ".tmp");
        dest.delete();
        dest.mkdirs();

        WebCrawler n = new NutchWebCrawler("Apache");
        n.getRegExpUrlFilter().add("+^http://([a-z0-9]*\\.)*apache.org/");

        disableJavaNetLog4j(); 
        n.startCrawl("http://www.apache.org/index.html", dest);
        enableJavaNetLog4j(); 

        Map<String, CrawledURL> pages = n.getCrawledUrls();

        assertTrue(pages.size() > 1);

        MiscTool.deleteDir(dest);
//        for(CrawledURL page : pages) {
//            System.out.println(page.getUrl());
//        }
//        System.out.println("PAGES count : " + pages.size());
    }

    private void disableJavaNetLog4j() {
        hshLevels.clear();

        for (int i = 0; i < PDFLog4JLogger.length; i++) {
            Logger logger;

            logger = LogManager.getLogger(PDFLog4JLogger[i]);
            hshLevels.put(logger.getName(),logger.getLevel());
            logger.setLevel(Level.FATAL);
        }
    }

    private void enableJavaNetLog4j() {
        for (int i = 0; i < PDFLog4JLogger.length; i++) {
            Logger logger;

            logger = LogManager.getLogger(PDFLog4JLogger[i]);
            Level lvl = hshLevels.get(logger.getName());
            if (lvl == null) {
                lvl = Level.INFO;
            }
            logger.setLevel(Level.INFO);
        }
        hshLevels.clear();
    }

    public void testCrawlEverTeam() throws Exception{
        File dest = File.createTempFile("crawl", ".tmp");
        dest.delete();
        dest.mkdirs();

        WebCrawler m = new NutchWebCrawler();
        HashMap<String, String> configurationMap = new HashMap<String, String>();
        configurationMap.put(NutchWebCrawler.NAME_PARAM, "Ever");
        configurationMap.put(NutchWebCrawler.THREADS_PARAM, "10");
        configurationMap.put(NutchWebCrawler.TOPN_PARAM, "5");
        configurationMap.put(NutchWebCrawler.DEPTH_PARAM, "8");
        m.setOptions(configurationMap);
        m.getRegExpUrlFilter().add("+^http://([a-z0-9]*\\.)*everteam.com/");
        m.addStartUrl("http://www.everteam.com/");
        m.setDestination(dest);

        disableJavaNetLog4j(); 
        m.startCrawl();
        enableJavaNetLog4j(); 

        WebCrawler l = new NutchWebCrawler();
        l.setDestination(dest);
        Map<String, CrawledURL> pages = l.getCrawledUrls();

        assertTrue(pages.size() > 1);
        MiscTool.deleteDir(dest);
    }
}
