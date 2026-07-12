/*
 * Created on 10 mars 2014
 */
package es.cls.qry;

import java.util.List;

public interface QueryManager {

    /**
     * Add a new query 
     * 
     * @param userCode  User code
     * @param dbName    Database name
     * @param tableName Table name
     * @param queryName Query name
     * @param type      Query type 
     * @param content   Content
     * @param indexName Index name
     * @param filters   Filters
     * @return          The new record key
     * @throws Exception
     */
    public int add(String userCode, String dbName, String tableName, String queryName, String type, String content, String indexName , String filters) throws Exception;

    /**
     * Update a query
     * 
     * @param id            Query ID
     * @param userCode      User code
     * @param dbName        Data base name
     * @param tableName     Table name
     * @param queryName     Query name
     * @param type          Query type
     * @param content       Content
     * @param indexName     Index name
     * @param filters       Filters
     * @return              The number of updated records
     * @throws Exception
     */
    public int update(int id, String userCode, String dbName, String tableName, String queryName, String type, String content, String indexName , String filters) throws Exception;

    /**
     * Read a query using the given ID
     * @param id    Query ID
     * @return      A Query object
     * @throws Exception
     */
    public Query get(int id) throws Exception;
    
    /**
     * Get query list using dbName & tableName criterias
     * 
     * @param userCode      The user code
     * @param dbName        The database logical name
     * @param tableName     The table name
     * @param type          The query type (example : "structured")
     * @return              A list of query items
     */
    public List<QueryImpl> list(String userCode, String dbName, String tableName, String type);

    /**
     * Get query list using the index name criteria
     * 
     * @param userCode      The user code
     * @param indexName     The index name
     * @param type          The query type (example : "structured")
     * @return              A list of query items
     */
    public List<QueryImpl> list(String userCode, String indexName, String type);

    /**
     * Delete a query item
     * 
     * @param id    The id of the item to delete 
     */
    public void delete(int id);

    /**
     * Get field list to use the the query builder
     * 
     * @param resourceName  The index name or the table name
     * @return              A list of query fields
     */
    public List<QueryField> getFieldList(String resourceName);
    
    /**
     * Get the query text from the save representation
     * 
     * @param id        The identifier of a query item
     * @return          The query text (sis, es-ca or sql format)
     * @throws Exception
     */
    public String getQueryText(int id) throws Exception;

}