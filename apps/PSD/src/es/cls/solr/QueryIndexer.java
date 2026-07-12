package es.cls.solr;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.service.ServiceImpl;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.sis.FTFactory;
import es.cls.sis.FTIndex;
import es.cls.sis.FTPhysIndex;
import es.cls.sis.SisService;
import es.nlp.NlpService;
import es.nlp.entityExtraction.Entity;
import es.nlp.entityExtraction.EntityExtractionFactory;
import es.nlp.langDetect.LangDetectorFactory;

public class QueryIndexer
{
     
     private static final String   ALL_QUERIES_PARAM_KEY       = "CustomQueries";
     private static final String   QUERY_INDEX_NAME_KEY        = "IndexName";
     private static final String   QUERY_NAME_KEY              = "MainQuery";
     private static final String   QUERY_DB_NAME_KEY           = "DbName";
     private static final String   QUERY_TABLE_NAME_KEY        = "TableName";
     private static final String   QUERY_UNIQUE_FIELD_NAME_KEY = "UniqueKeyField";
     private static final String   EXTRACT_ENTITIES_KEY        = "ExtractEntities";
     private static final String   Table_key                   = "TableKey";
     private static final String   Key                   	   = "Key"; 
     
     protected NlpService          nlpServ;
     protected LangDetectorFactory ldf;
     
     public QueryIndexer()
     {
          nlpServ = (NlpService) clsStaticData._serviceManager.getService(serviceList.STR_NLP);
          ldf = nlpServ.getLangDetectFact();
     }
     
     public void indexAllQueries() throws Exception
     {
          FTIndex ftIndex = null;
          JSONObject jsonObj = null;
          String queryIndexName = "";
          String queryValue = "";
          String queryDbNameValue = "";
          String queryTableNameValue = "";
          String queryUniqueKeyFieldNameValue = "";
          String extractEntities = "";
          String key = "";
          String value = "";
          String lang = "";
          String tableKey = "";
          String keyq = "";
          ResultSet queryResultSet = null;
          
          DBUtil dbUitl = null;
          
          try
          {
               
               FTFactory factory = ((SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS)).getFTFactory();
               
               ServiceImpl dmsService = (ServiceImpl) clsStaticData._serviceManager.getService(serviceList.STR_ESCI);
               
               String allQueriesParamValue = dmsService.getParamValue(ALL_QUERIES_PARAM_KEY);
               
               JSONArray allQueriesJsonArray = new JSONArray(allQueriesParamValue);
               
               for (int qIndex = 0; qIndex < allQueriesJsonArray.length(); qIndex++)
               {
                    
                    jsonObj = allQueriesJsonArray.getJSONObject(qIndex);
                    queryIndexName = jsonObj.getString(QUERY_INDEX_NAME_KEY);
                    queryValue = jsonObj.getString(QUERY_NAME_KEY);
                    queryDbNameValue = jsonObj.getString(QUERY_DB_NAME_KEY);
                    queryTableNameValue = jsonObj.getString(QUERY_TABLE_NAME_KEY);
                    queryUniqueKeyFieldNameValue = jsonObj.getString(QUERY_UNIQUE_FIELD_NAME_KEY);
                    extractEntities = jsonObj.getString(EXTRACT_ENTITIES_KEY);
                    tableKey = jsonObj.getString(Table_key);
                    keyq = jsonObj.getString(Key);
                    ftIndex = factory.getIndex(queryIndexName);
                    dbUitl = new DBUtil(queryDbNameValue);
                    queryValue = prepareQuery(queryValue,dbUitl,tableKey,keyq);
                    queryResultSet = dbUitl.execQuery(queryValue);
                    Connection conn = dbUitl.getConnection();
                	Statement stmt = conn.createStatement();
                    Document solrDoc = null;
                    while (queryResultSet.next())
                    {
                         solrDoc = new Document();
                         for (int i = 1; i <= queryResultSet.getMetaData().getColumnCount(); i++)
                         {
                              
                              key = queryResultSet.getMetaData().getColumnName(i);
                              if (key.isEmpty())
                                   continue;
                              value = queryResultSet.getString(key);
                              if(value == null)
                                   value = "";
                              if (!key.equalsIgnoreCase(queryUniqueKeyFieldNameValue))
                              {
                                   solrDoc.add(new TextField(key , value , Field.Store.YES));
                              }
//                              if (ldf != null)
//                              {
//                                   lang = ldf.detect(value.length() > 10000 ? value.substring(0 , 10000) : value);
//                                   solrDoc.add(new StringField("cs_lang" , lang , Field.Store.YES));
//                                   solrDoc.add(new TextField(key + "_" + lang , value , Field.Store.NO));
//                                   
//                                   if (extractEntities.equalsIgnoreCase("true") || extractEntities.equalsIgnoreCase("yes"))
//                                   {
//                                        EntityExtractionFactory tf = nlpServ.getExtractFact();
//                                        List<Entity> ents = tf.extract(lang , value);
//                                        if (!ents.isEmpty())
//                                        {
//                                             for (Iterator<Entity> iterator = ents.iterator(); iterator.hasNext();)
//                                             {
//                                                  Entity entity = iterator.next();
//                                                  entity.add2IndexDoc(solrDoc);
//                                             }
//                                        }
//                                   }
//                              }
                         }
                         
                         solrDoc.add(new TextField(FTPhysIndex.CS_TYPE , FTPhysIndex.DocType.fs.toString() , Field.Store.YES));
                         solrDoc.add(new TextField(FTPhysIndex.CS_UID ,
                                   queryDbNameValue + "-" + queryTableNameValue + "-" + queryResultSet.getString(queryUniqueKeyFieldNameValue) ,
                                   Field.Store.YES));
                         
                         ftIndex.createWriter(new Date()).addDocument(solrDoc);
                         stmt.addBatch("UPDATE CSSOLR SET INDEXED = 1 WHERE DKEY = "+ queryResultSet.getString(queryUniqueKeyFieldNameValue)+" AND TABLENAME =  '"+tableKey+"'");
                         
                    }
       			          stmt.executeBatch();
                    
                    if (ftIndex != null)
                         ftIndex.closeWriter();
                    
                    DBUtil.closeRS(queryResultSet);
                    DBUtil.close(dbUitl);
               }
          }
          catch (Exception e)
          {
               throw e;
          }
          finally
          {
               
               if (ftIndex != null)
                    ftIndex.closeWriter();
               DBUtil.closeRS(queryResultSet);
               DBUtil.close(dbUitl);
          }
          
     }
     
     public String prepareQuery(String sql , DBUtil db,String tableName,String key) throws Exception
     {
    	 sql += " AND TABLENAME = '"+tableName +"'";
    	 ResultSet rs = db.execQuery(sql);
    	 StringBuffer sb = new StringBuffer();
    	 int  i = 0;
    	 while(rs.next())
    	 {
    		 if(i == 0)
    		 {
    			 sb.append(rs.getString("DKEY"));
    		 }
    		 else
    		 {
    			 sb.append(",").append(rs.getString("DKEY"));
    		 }
    		 i++;
    	 }
    	 sql = "SELECT * FROM CTS_FOLDER_TRANSFER_SOLR WHERE "+key+" in ( "+sb.toString()+")";
    	 
    	 return sql;
     }
}
