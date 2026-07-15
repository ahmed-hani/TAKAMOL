/*
 * Created on 5 mars 2014
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.cls.qry;

import java.io.File;
import java.io.IOException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import org.apache.commons.io.FileUtils;
import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.SolrRequest.METHOD;
import org.apache.solr.client.solrj.request.schema.SchemaRequest;
import org.apache.solr.client.solrj.response.schema.SchemaResponse;
import org.json.JSONException;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.esci.tools.SolrClientFactory;

public class QueryManagerImpl implements QueryManager {

    public QueryManagerImpl() {
    }

    /* (non-Javadoc)
     * @see es.cls.qry.QueryManager#add(java.lang.String, java.lang.String, java.lang.String, java.lang.String, java.lang.String, java.lang.String)
     */
    @Override
    public int add(String userCode, String dbName, String tableName, String queryName, String type, String content, String indexName , String filters) throws Exception {
        return update(0, userCode, dbName, tableName, queryName, type, content, indexName, filters);
    }
    
    /* (non-Javadoc)
     * @see es.cls.qry.QueryManager#update(int, java.lang.String, java.lang.String, java.lang.String, java.lang.String, java.lang.String, java.lang.String)
     */
    @Override
    public int update(int id, String userCode, String dbName, String tableName, String queryName, String type, String content, String indexName , String filters) throws Exception {
        Query query = new QueryImpl(userCode, dbName, tableName, queryName, type, content,indexName,filters);
        query.setId(id);
        return query.save();
    }
    
    /* (non-Javadoc)
     * @see es.cls.qry.QueryManager#get(int)
     */
    @Override
    public Query get(int id) throws Exception {
        Query query = new QueryImpl(id);
        query.read();
        return query;
    }
    
    /* (non-Javadoc)
     * @see es.cls.qry.QueryManager#list(java.lang.String, java.lang.String, java.lang.String, java.lang.String)
     */
    @Override
    public List<QueryImpl> list(String userCode, String dbName, String tableName, String type) {
        StringBuffer sbf = new StringBuffer(128);
        Vector<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
        if (userCode == null || userCode.equals("_me_")) {
            userCode = CurrentESSession.getUserCode();
        }
        addCriteria(sbf, vFieldsWhere, "USERCODE",  userCode);
        addCriteria(sbf, vFieldsWhere, "DBNAME",  dbName);
        addCriteria(sbf, vFieldsWhere, "TABLENAME",  tableName);
        addCriteria(sbf, vFieldsWhere, "SEARCHTYPE",  type);
        return list(sbf, vFieldsWhere);
    }

    @Override
    public List<QueryImpl> list(String userCode, String indexName, String type) {
        StringBuffer sbf = new StringBuffer(128);
        Vector<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
        if (userCode == null || userCode.equals("_me_")) {
            userCode = CurrentESSession.getUserCode();
        }
        addCriteria(sbf, vFieldsWhere, "USERCODE",  userCode);
        addCriteria(sbf, vFieldsWhere, "INDEXNAME",  indexName);
        addCriteria(sbf, vFieldsWhere, "SEARCHTYPE",  type);
        return list(sbf, vFieldsWhere);
    }
    
    private List<QueryImpl> list(StringBuffer sbf, List<DBUtil.Field> vFieldsWhere) {
        List<QueryImpl> list = new ArrayList<>();
        DBUtil db = null;
        ResultSet rs = null;
        try {
            db = new DBUtil();
            String sql = "Select * From CSQUERIES";
            if (sbf.length() > 0) {
                sql += " Where " + sbf.toString();
            }
           
            rs = db.execQueryPrepareStatement("CSQUERIES", sql, vFieldsWhere);
            while (rs != null && rs.next()) {
                QueryImpl query = new QueryImpl();
                query.readFromRS(db, rs);
                list.add(query);
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(db);
        }
        return list;
    }
    
    private void addCriteria(StringBuffer sbf, Vector<DBUtil.Field> vFieldsWhere, String fieldName, String value) {
        if (value != null && value.length() > 0) {
            addCriteria(sbf, fieldName + " = ? "); 
            vFieldsWhere.add(new DBUtil.Field(fieldName, value));
        }
    }
    
    private void addCriteria(StringBuffer sbf, String crit) {
        if (sbf.length() > 0) {
            sbf.append(" and ");
        }
        sbf.append(crit);
    }
    
    /* (non-Javadoc)
     * @see es.cls.qry.QueryManager#delete(int)
     */
    @Override
    public void delete(int id) {
        Query query = new QueryImpl(id);
        query.delete();
    }
    
    /* (non-Javadoc)
     * @see es.cls.qry.QueryManager#getFieldList(java.lang.String)
     */
    @Override
    public List<QueryField> getFieldList(String coreName) {
        List<QueryField> list = new ArrayList<>();
        SolrClient client = SolrClientFactory.getClient();
        
        
        try {
            String lang = CurrentESSession.getAttributeString("language", "FR");
            JSONObject fields = null;
            
            String solrHome = clsStaticData.getParamString("esci.solr.home");
            String filePath = solrHome.startsWith("/") || solrHome.indexOf(":") > -1 ? solrHome : clsStaticData.getContextPath() + "/" + solrHome;
            filePath += "/" + coreName + "/conf/" + coreName + ".js";
            File jsFile = new File(filePath);
            if (jsFile.exists()) {
                String jsText = FileUtils.readFileToString(jsFile);
                int p = jsText.indexOf("es = {");
                if (p > -1) {
                    jsText = jsText.substring(p);
                }
                JSONObject json = null;
                try {
                    json = new JSONObject("{" + jsText + "}");
                    if (json != null && json.has("es")) {
                        JSONObject es = json.getJSONObject("es");
                        if (es.has("fields")) {
                            fields = es.getJSONObject("fields");
                        }
                    }
                }
                catch (JSONException e) {
                    e.printStackTrace();
                }
                
                SchemaRequest request = new SchemaRequest();
                request.setMethod(METHOD.GET);
                SchemaResponse response = request.process(client, coreName);
                List<Map<String, Object>> fieldList = response.getSchemaRepresentation().getFields();
                for (Map<String, Object> map : fieldList) {
                    String name = (String) map.get("name");
                    String label = name;
                    if (fields.has(name)) {
                        JSONObject f = fields.getJSONObject(name);
                        if (f.has("label")) {
                            label = f.getString("label");
                        }
                    }
                    label = clsStaticData.getDico().translate(label, lang);
                    QueryField qf = new QueryField(name, label, (String) map.get("type"));
                    list.add(qf);
                }
            }
            
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        } finally {
            closeClient(client);
        }

        return list;
    }

    @Override
    public String getQueryText(int id) throws Exception {
        Query query = new QueryImpl(id);
        query.read();
        return query.getQueryText();
    }

    private void closeClient(SolrClient client) {
        try {
            client.close();
        }
        catch (IOException e) {
            clsStaticData.tra.error(e);
        }
    }

}
