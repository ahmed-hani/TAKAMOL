package es.cls.web.crawl;

import java.io.File;
import java.util.List;
import java.util.Map;

public interface WebCrawler {

    /**
     * webcrawler 's Id
     * @return webcrawler ID
     */
    public String getId();

    /**
     * webcrawler 's Id
     * @return webcrawler ID
     */
    public String getName();


    /**
     * setup startings URL, i.e. url where starts to crawl
     * @param seeds
     */
    public void setStartUrls(List<String> seeds);

    /**
     * add one Url where start to crawl
     * @param url
     * @return true if url is added to list
     */
    public boolean addStartUrl(String url);

    /**
     * list of defined Start URLs
     * @return URL start list
     */
    public List<String> getStartUrls();

    /**
     * Base directory to store crawled datas
     * @param destination
     */
    public void setDestination(File destination);

    /**
     * give directory containing crawled datas 
     * @return destination directory
     */
    public File getDestination();

    /**
     * do crawl from start(s) URL
     * @return true when crawl succed
     * @throws Exception
     */
    public boolean startCrawl() throws Exception;

    /**
     * quick start crawling with one start URL and one destination
     * @param url_start starting URL; see addStartUrl
     * @param resultPath destination folder; see setDestination()
     * @return true when crawl succed
     * @throws Exception
     */
    public boolean startCrawl(String url_start, File resultPath) throws Exception;

    /**
     * quick start crawling with start URL list and one destination
     * @param url_start_list starting URL; see addStartUrl
     * @param resultPath destination folder; see setDestination()
     * @return true when crawl succed
     * @throws Exception
     */
    public boolean startCrawl(List<String> url_start_list, File resultPath) throws Exception;

    /**
     * option setter
     * @param configurationMap
     */
    public void setOptions(Map<String, String> configurationMap);

    /**
     * option setter
     * @param key
     * @param value
     * @return the previous value associated with key, or null if there was no mapping for key. (A null return can also indicate that the map previously associated null with key, if the implementation supports null values.) 
     */
    public String setOption(String key, String value);

    /**
     * option getter
     * @param key
     * @return the  value associated with key, or null if there was no mapping for key.
     */
    public String getOption(String key);

    /**
     * list of regular expression used webcrawler to filter on URL to follow
     * each regexp has to be prefixed by '-' or '+' :
     * '-' : matching URL will be rejected
     * '+' : matching URL will be crawled.
     * 
     * Nota : if URL doesn't match any regexp on the list it will be rejected.
     * 
     * @param regexplist
     */
    public void setRegExpUrlFilter(List<String> regexplist);

    /**
     * return the regular expression list for URL filter.
     * 
     * @return rexexp list
     */
    public List<String> getRegExpUrlFilter();

    /**
     * the crawled pages list 
     * @return map of crawledUrls, (key is url)
     * @throws Exception
     */
    public Map<String, CrawledURL> getCrawledUrls() throws Exception;
    
    /**
     * clear local data
     * @return true on succes
     */
    public boolean clearDatas() throws Exception;

}
