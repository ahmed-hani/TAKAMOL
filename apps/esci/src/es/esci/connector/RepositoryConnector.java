package es.esci.connector;

import java.util.Date;
import java.util.List;

/**
 *
 * This interface contains public methods needed for reading documents and metadata 
 * in a given repository
 */
public interface RepositoryConnector {
    /**
     * The siteURI is the unique identifier of a SharePoint or another repository server.<br/>
     * This field is mandatory 
     */
    String siteURI = null;
    
    /**
     * When applied, the library is a subset of the documents of a repository.<br/>
     * This field is optional 
     */
    List<String> libraries = null;
    
    /**
     * Set the Site URI
     * @param site
     */
    public void setSite(String site);
    
    /**
     * Set the user code and password which will be used to get library list
     * 
     * @param userCode  The user code 
     * @param passWord  The password
     */
    public void setAdminAuth(String userCode, String passWord);
    
    /**
     * Set the user code and password which will be used to list a library content
     * 
     * @param userCode  The user code 
     * @param passWord  The password
     */
    public void setUserAuth(String userCode, String passWord);
    
    /**
     * Add the Library name to the current list of connected libraries
     * @param library
     */
    public void addLibrary(String library);
    
    /**
     * Set the Library list
     * @param libraries
     */
    public void setLibraries(List<String> libraries);
    
    /**
     * Get the library list from the server
     */
    public List<String> getLibraryList();
    
    /**
     * Get a specified number of documents between two dates
     * 
     * @param library   The library title
     * @param fromDate  The first document modification date (default = first available date)
     * @param toDate    The last document modification date (default = current date/time)
     * @param nbr       The number of documents to get from the server
     * @param start     The starting index of documents to get from the server
     * @return          An Iterator on a list of "RepositoryDocument" objects
     */
    public List<RepositoryDocument> getDocuments(String library, Date fromDate, Date toDate, int nbr, int start);
    
    /**
     * Get a repository document with its metadata
     * 
     * @param id    The document id
     * @return      The document with its metadata
     */
    public RepositoryDocument getDocument(String id);
    
    /**
     * Get the log containing operation on repository documents (additions, updates, deletions) between two dates
     * @param fromDate  The first date (default = first available date)
     * @param toDate    The last date (default = current date/time)
     * @return          A list of "LogItem" objects
     */
    public List<LogItem> getLog(Date fromDate, Date toDate);
    
    /**
     * Add a specific parameter 
     * @param key       The parameter key
     * @param value     The parameter value
     */
    public void addParam(String key, String value); 
}

