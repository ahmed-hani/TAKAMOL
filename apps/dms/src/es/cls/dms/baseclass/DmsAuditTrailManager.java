/**
 * 
 */
package es.cls.dms.baseclass;

import java.text.MessageFormat;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.XML;

import es.cls.core.clsParams;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.search.sql.ESASQL;
import es.cls.core.session.CurrentESSession;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.datatable.DmsGetDataManager;
import es.cls.dms.dbo.mappings.DataTablesParam;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;

/**
 * @author ara
 *
 */
public class DmsAuditTrailManager {
	public JSONObject getAuditTrailReport(clsParams params, String tableName, String filter, Map<String, String> orderMap, String searchValue) throws DMSException
	{
        int totalNumberOfRecords = 0;
        int nbRecords = 0;
		
		JSONObject finalRet = new JSONObject();
        JSONObject retObject = new JSONObject();
        DmsGetDataManager dmsGetDataManager = null;
        DBUtil dbUtil = null;
        
        
        try
        {
        	dmsGetDataManager = new DmsGetDataManager();
        	TableDesc tbApi = DmsStaticData.getInstance().getDmsTablesMap().get(tableName);
            String start = DataTablesParam.getStart(params);
                        
            String length = DataTablesParam.getLength(params);
            String tableQuery = ESASQL.getFilteredSQLQuery(params, tbApi, CurrentESSession.getUserCode(), MessageFormat.format("SELECT * FROM {0}", tbApi.getDBTable()),null, null);
            if((filter != null && !filter.isEmpty()) || (searchValue != null && !searchValue.trim().isEmpty()))
            	tableQuery +=DmsQueries.WHERE_EXPRESSION+ filter + " "; 
            
            
            tableQuery+=DmsQueries.ORDER_EXPRESSION;
            
            Set<String> orderkeys = orderMap.keySet();
            boolean orderExists = false;
            for (String orderField : orderkeys)
            {
            	if(orderField.equalsIgnoreCase("CHECKBOX"))
            	{
            		continue;
            	}
            	else orderExists = true;
            	tableQuery+=orderField;
            	tableQuery+=DmsQueries.SPACE;
            	tableQuery+=(orderMap.get(orderField));
            	tableQuery+=DmsQueries.COMMA;
                 
            }
            if(orderExists)
            	tableQuery = tableQuery.substring(0, tableQuery.length() - 2 );
            else
            	tableQuery = tableQuery.replaceAll(DmsQueries.ORDER_EXPRESSION, StringUtils.EMPTY);
            String xmlJson = dmsGetDataManager.getQueryXMLData(DMSService.DBName , tbApi.getTableName() ,
            		tableQuery.toString() , params.getReqObj() , params.getRespObj() , start , length , "100" , null);

            JSONObject dataJson = XML.toJSONObject(xmlJson.trim());

            String currtotalNumberOfRecords = dataJson.getJSONObject(tbApi.getTableName()).get("RecordCount").toString();
            totalNumberOfRecords = Integer.valueOf(totalNumberOfRecords) + Integer.valueOf(currtotalNumberOfRecords);
            
            nbRecords = Integer.valueOf(dataJson.getJSONObject(tbApi.getTableName()).get("NumberOfRecords").toString());
            
            JSONArray records = new JSONArray();
            if (nbRecords != 0)
            {
                 if (nbRecords > 1)
                      records = dataJson.getJSONObject(tbApi.getTableName()).getJSONArray("record");
                 else
                 {
                      
                      records.put(dataJson.getJSONObject(tbApi.getTableName()).getJSONObject("record"));
                 }
            }
            if (nbRecords > 0)
            {
            	 for (int recordNb = 0; recordNb < records.length(); recordNb++)
                 {
                      retObject = new JSONObject();
                      for (String field : tbApi.getAllFieldsCollection())
                      {
                           if (records.getJSONObject(recordNb).has(field))
                        	   	if(field.equals(tbApi.getUKField()))
                        	   	{
                        	   		retObject.put("uniqueId" , records.getJSONObject(recordNb).getJSONObject(field).getString("content"));
                        	   	}
                                if (records.getJSONObject(recordNb).getJSONObject(field).has("content"))
                                {
                                     retObject.put(field , records.getJSONObject(recordNb).getJSONObject(field).getString("content"));
                                }
                                else
                                {
                                     retObject.put(field , "");
                                }
                      }
                      finalRet.append("aaData" , retObject);
                 }
            }
            
        	
            if (nbRecords == 0)
            {
                 finalRet.put("aaData" , new JSONObject());
                 finalRet.put("iTotalRecords" , nbRecords);
                 finalRet.put("iTotalDisplayRecords" , totalNumberOfRecords);
            }
            
            finalRet.put("iTotalRecords" , nbRecords);
            finalRet.put("iTotalDisplayRecords" , totalNumberOfRecords);
            
            return finalRet;

        }
        catch (Exception e)
        {
             throw new DMSException(DMS_ERROR.GET_LINKS_ERROR , e);
        }
        
        finally {
        	if(dbUtil != null)
        	{
        		dbUtil.close();        		
        	}
			
		}

	}
}
