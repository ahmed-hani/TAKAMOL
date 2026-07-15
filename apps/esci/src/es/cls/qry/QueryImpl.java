/*
 * Created on 4 mars 2014
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.cls.qry;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;
import java.util.Vector;

import javax.xml.bind.annotation.XmlRootElement;

import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.ModifyFcts;

@XmlRootElement(name="query")
public class QueryImpl implements Query {
    
    private int id;
    private String userCode;
    private String dbName;
    private String tableName;
    private String queryName;
    private String type;
    private String content;
    private String indexName;
    private String filters;

    private final String TABLE_NAME = "CSQUERIES";

    public QueryImpl() {
    }

    public QueryImpl(int id) {
        this.id = id;
    }

    /**
     * @param userCode
     * @param dbName
     * @param tableName
     * @param queryName
     * @param type
     * @param content
     */
    public QueryImpl(String userCode, String dbName, String tableName, String queryName, String type, String content, String indexName , String filters) {
        super();
        this.userCode = userCode;
        this.dbName = dbName;
        this.tableName = tableName;
        this.queryName = queryName;
        this.type = type;
        this.content = content;
        this.indexName = indexName;
        this.filters = filters;
    }


    /* (non-Javadoc)
     * @see es.cls.qry.Query#getId()
     */
    @Override
    public int getId() {
        return id;
    }


    /* (non-Javadoc)
     * @see es.cls.qry.Query#setId(int)
     */
    @Override
    public void setId(int id) {
        this.id = id;
    }


    /* (non-Javadoc)
     * @see es.cls.qry.Query#getUserCode()
     */
    @Override
    public String getUserCode() {
        return userCode;
    }


    /* (non-Javadoc)
     * @see es.cls.qry.Query#setUserCode(java.lang.String)
     */
    @Override
    public void setUserCode(String userCode) {
        this.userCode = userCode;
    }


    /* (non-Javadoc)
     * @see es.cls.qry.Query#getDbName()
     */
    @Override
    public String getDbName() {
        return dbName;
    }


    /* (non-Javadoc)
     * @see es.cls.qry.Query#setDbName(java.lang.String)
     */
    @Override
    public void setDbName(String dbName) {
        this.dbName = dbName;
    }


    /* (non-Javadoc)
     * @see es.cls.qry.Query#getTableName()
     */
    @Override
    public String getTableName() {
        return tableName;
    }


    /* (non-Javadoc)
     * @see es.cls.qry.Query#setTableName(java.lang.String)
     */
    @Override
    public void setTableName(String tableName) {
        this.tableName = tableName;
    }


    /* (non-Javadoc)
     * @see es.cls.qry.Query#getQueryName()
     */
    @Override
    public String getQueryName() {
        return queryName;
    }


    /* (non-Javadoc)
     * @see es.cls.qry.Query#setQueryName(java.lang.String)
     */
    @Override
    public void setQueryName(String queryName) {
        this.queryName = queryName;
    }


    /* (non-Javadoc)
     * @see es.cls.qry.Query#getType()
     */
    @Override
    public String getType() {
        return type;
    }


    /* (non-Javadoc)
     * @see es.cls.qry.Query#setType(java.lang.String)
     */
    @Override
    public void setType(String type) {
        this.type = type;
    }


    /* (non-Javadoc)
     * @see es.cls.qry.Query#getContent()
     */
    @Override
    public String getContent() {
        return content;
    }


    /* (non-Javadoc)
     * @see es.cls.qry.Query#setContent(java.lang.String)
     */
    @Override
    public void setContent(String content) {
        this.content = content;
    }
    
    

    public String getIndexName() {
		return indexName;
	}

	public void setIndexName(String indexName) {
		this.indexName = indexName;
	}

	public String getFilters() {
		return filters;
	}

	public void setFilters(String filters) {
		this.filters = filters;
	}

	/* (non-Javadoc)
     * @see es.cls.qry.Query#read()
     */
    @Override
    public void read() throws Exception {
        DBUtil db = null;
        ResultSet rs = null;
        try {
            db = new DBUtil();
            String sql = "Select * From CSQUERIES Where DKEY = ?";
            List<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
            vFieldsWhere.add(new DBUtil.Field("DKEY", id, java.sql.Types.NUMERIC));
            rs = db.execQueryPrepareStatement("CSQUERIES", sql, vFieldsWhere);
            if (rs != null && rs.next()) {
                readFromRS(db, rs);
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(db);
        }
    }
    
    /* (non-Javadoc)
     * @see es.cls.qry.Query#readFromRS(es.cls.core.db.DBUtil, java.sql.ResultSet)
     */
    @Override
    public void readFromRS(DBUtil db, ResultSet rs) throws SQLException, Exception {
        id = rs.getInt("DKEY");
        userCode = db.getFieldValue(rs, "USERCODE");
        dbName = db.getFieldValue(rs, "DBNAME");
        tableName = db.getFieldValue(rs, "TABLENAME");
        queryName = db.getFieldValue(rs, "QUERYNAME");
        type = db.getFieldValue(rs, "SEARCHTYPE");
        content = db.getFieldValue(rs, "CONTENT");
        indexName = db.getFieldValue(rs, "INDEXNAME");
        filters = db.getFieldValue(rs, "FILTERS");
    }
    
    /* (non-Javadoc)
     * @see es.cls.qry.Query#save()
     */
    @Override
    public int save() throws Exception {
        if (queryName == null || queryName.length() == 0 || type == null || type.length() == 0) {
            throw new Exception("A mandatory field is absent");
        }
            
        if (dbName == null) {
            dbName = "";
        }
        if (tableName == null) {
            tableName = "";
        }
        
        int newKey = 0;
        int nb = 0;
        DBUtil db = null;
        ResultSet rs = null;
        try {
            db = new DBUtil();
            Hashtable<String, Object> ht = new Hashtable<>();
            if (id != 0) {
                ht.put("#ukvalue#", String.valueOf(id));
            }
            ht.put(TABLE_NAME + ".USERCODE", userCode);
            ht.put(TABLE_NAME + ".DBNAME", dbName);
            ht.put(TABLE_NAME + ".TABLENAME", tableName);
            ht.put(TABLE_NAME + ".QUERYNAME", queryName);
            ht.put(TABLE_NAME + ".SEARCHTYPE", type);
            ht.put(TABLE_NAME + ".CONTENT", content);
            ht.put(TABLE_NAME + ".INDEXNAME", indexName );
            ht.put(TABLE_NAME + ".FILTERS", filters );
            nb = db.updateRecord(new HashtableParams(), ht, TABLE_NAME);
            
            if (id == 0) {
                String sql = "Select DKEY From CSQUERIES Where USERCODE = ? and QUERYNAME = ?";
                List<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
                vFieldsWhere.add(new DBUtil.Field("USERCODE", userCode));
                vFieldsWhere.add(new DBUtil.Field("QUERYNAME", queryName));
                rs = db.execQueryPrepareStatement("CSQUERIES", sql, vFieldsWhere);
                if (rs != null && rs.next()) {
                    newKey = rs.getInt("DKEY");
                }
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
            throw(e);
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(db);
        }
        return  id == 0 ? newKey : nb;
    }
    
    /* (non-Javadoc)
     * @see es.cls.qry.Query#delete()
     */
    @Override
    public void delete() {
        ArrayList<ArrayList<String>> list = new ArrayList<>(); 
        ModifyFcts mod = new  ModifyFcts(list);
        try {
            mod.deleteRecords(clsStaticData.dPortalDBName, "CSQUERIES", String.valueOf(id));
            mod.commitDBUtilPool();
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
            try {
                mod.rollBackDBUtilPool();
            }
            catch (Exception e2) {
                es.cls.core.clsStaticData.tra.error(e2.getMessage(),e2);
            }
        }
        finally {
            try {
                mod.close();
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public String getQueryText() {
        return "Please use specific implementation (DB, SIS or ESCA)";
    }
    
}
