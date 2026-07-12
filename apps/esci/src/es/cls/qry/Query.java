/*
 * Created on 10 mars 2014
 * 
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.cls.qry;

import java.sql.ResultSet;
import java.sql.SQLException;

import es.cls.core.db.DBUtil;

public interface Query {

    /**
     * @return the id
     */
    public int getId();

    /**
     * @param id the id to set
     */
    public void setId(int id);

    /**
     * @return the userCode
     */
    public String getUserCode();

    /**
     * @param userCode the userCode to set
     */
    public void setUserCode(String userCode);

    /**
     * @return the dbName
     */
    public String getDbName();

    /**
     * @param dbName the dbName to set
     */
    public void setDbName(String dbName);

    /**
     * @return the tableName
     */
    public String getTableName();

    /**
     * @param tableName the tableName to set
     */
    public void setTableName(String tableName);

    /**
     * @return the queryName
     */
    public String getQueryName();

    /**
     * @param queryName the queryName to set
     */
    public void setQueryName(String queryName);

    /**
     * @return the type
     */
    public String getType();

    /**
     * @param type the type to set
     */
    public void setType(String type);

    /**
     * @return the content
     */
    public String getContent();

    /**
     * @return the index name
     */
    public String getIndexName();
    
    /**
     * Set the index name
     * @param indexName
     */
    public void setIndexName(String indexName);

    /**
     * @return the filters
     */
	public String getFilters();

	/**
	 * Set the filters 
	 * @param filters
	 */
	public void setFilters(String filters);

    /**
     * @param content the content to set
     */
    public void setContent(String content);

    /**
     * Read current record
     * @throws Exception
     */
    public void read() throws Exception;

    /**
     * Read using a result set
     * 
     * @param db    DBUtil object
     * @param rs    RsultSet
     * @throws SQLException
     * @throws Exception
     */
    public void readFromRS(DBUtil db, ResultSet rs) throws SQLException, Exception;

    /**
     * Save the record
     * @throws Exception
     */
    public int save() throws Exception;

    /**
     * Delete the current record
     */
    public void delete();
    
    /**
     * @return  the query text
     */
    public String getQueryText();

}