package es.cls.web.crawl;


/**
 * Access to crawled page informations and content
 *
 */
public interface CrawledURL {

    /**
     * Give unique id for this crawler.
     * @return Id of crawled page
     */
    public String getId();

    /**
     * Retrieve origin URL of crawled page.
     * @return URL of crawled page
     */
    public String getUrl();

    /**
     * Retrieve content of crawled page.
     * @param sb
     * @return sb
     * @throws Exception
     */
    public StringBuffer getContent(StringBuffer sb) throws Exception;
    
    
    /**
     * Date of crawl.
     * @return date
     */
    public long getDateCrawled();
    
    /**
     * Page title.
     * @return date
     */
    public String getTitle();
    
    
}
