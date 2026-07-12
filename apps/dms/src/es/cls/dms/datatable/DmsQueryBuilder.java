package es.cls.dms.datatable;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.antlr.grammar.v3.ANTLRParser.throwsSpec_return;
import org.apache.commons.lang.StringEscapeUtils;
import org.apache.commons.lang.StringUtils;

import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.db.TableDesc.RealDesc.EsDbField;
import es.cls.core.search.sql.ESASQL;
import es.cls.core.service.ServiceManager;
import es.cls.dms.baseclass.DmsContentTypeManager;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.HdsTrVwExt;
import es.cls.dms.dbo.DmsNodeContentTypeViewObject;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.doc.RevisionDataSetManagerImpl.CSDOCS;
import es.cls.hds.hdsTools;
import es.cls.prf.prfProfileAPI;

public class DmsQueryBuilder
{
     private String                                 hdsDataLstTable;
     private String                                 nodeId;
     private DmsNodeContentTypeViewObject 			selectedContentType;
     private String                                 searchAllValue;
     private Map<String, String>                    selectFields;
     private Map<String, String>                    tablesWhereClause;
     private Map<String, String>                    orderFields;
     private ArrayList<String> nodeObjects;
     
     public DmsQueryBuilder(String hdsDataLstTable)
     {
          this.hdsDataLstTable = hdsDataLstTable;
          
     }
     
     public DmsQueryBuilder(String hdsDataLstTable, String nodeId, String contentTypeId) throws Exception
     {
          HdsTrVwExt hdsTrVw  = null;
          try
          {
               this.hdsDataLstTable = hdsDataLstTable;
               this.nodeId = nodeId;
               this.selectFields = new HashMap<String, String>();
               
               DmsContentTypeManager cttTypeManager = new DmsContentTypeManager();
               
               if (null != contentTypeId && !contentTypeId.isEmpty())
               {
                    this.selectedContentType = cttTypeManager.getNodeContenTypeRecordSelected(nodeId , contentTypeId, DmsContentTypeManager.CONTENT_OBJECT_TYPE.DOCUMENT);
               }
               else
               {
            	   this.selectedContentType = cttTypeManager.getNodeContenTypeRecordSelected(nodeId , null, DmsContentTypeManager.CONTENT_OBJECT_TYPE.DOCUMENT);
               }

          }
          catch (DMSException e)
          {
               // TODO Auto-generated catch block
               e.printStackTrace();
          }
          finally
          {
        	  if (null != hdsTrVw)
               hdsTrVw.close();
          }
          
     }
     
     public String buildQuery(clsParams params) throws DMSException
     {
          
          StringBuffer queryBuffer = null;
          TableDesc cttTableDesc;
          try
          {
               queryBuffer = new StringBuffer();
               
               queryBuffer.append(DmsQueries.SELECT_EXPRESSION);
               
               cttTableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(hdsDataLstTable);
               
               for (EsDbField field : cttTableDesc.getMinFields())
               {
            	   
                    selectFields.put("HDT_" + field.getName() ,
                              MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , cttTableDesc.getDBTable() , field.getName()));
                    
                    queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , cttTableDesc.getDBTable() , field.getName()));
                    
					queryBuffer.append(DmsQueries.SPACE);

					queryBuffer.append("HDT_" + field.getName());
                    
                    queryBuffer.append(DmsQueries.COMMA);
               }
               
			cttTableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(selectedContentType.getTableId());

			for (EsDbField field : cttTableDesc.getMinFields()) {

				selectFields.put(field.getName(),
						MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, cttTableDesc.getDBTable(), field.getName()));

				queryBuffer.append(
						MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, cttTableDesc.getDBTable(), field.getName()));

				queryBuffer.append(DmsQueries.COMMA);
			}
			
			TableDesc csDocsTable = new TableDesc(cttTableDesc.getDocsDBName(), "CSDOCS");
			for (EsDbField field : csDocsTable.getMinFields()) {

				selectFields.put("DCS_" + field.getName(),
						MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, csDocsTable.getDBTable(), field.getName()));

				queryBuffer.append(
						MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, csDocsTable.getDBTable(), field.getName()));
				
				queryBuffer.append(DmsQueries.SPACE);

				queryBuffer.append("DCS_" + field.getName());

				queryBuffer.append(DmsQueries.COMMA);
			}			

               queryBuffer.replace(queryBuffer.length() - DmsQueries.COMMA.length() , queryBuffer.length() , "");
               
               queryBuffer.append(DmsQueries.FROM_EXPRESSION);
               queryBuffer.append(hdsDataLstTable);
               
			queryBuffer.append(DmsQueries.INNER_JOIN);
			String filteredSql = DmsQueries.OPENING_BRACKET
					+ ESASQL.getFilteredSQLQuery(params, cttTableDesc.getDBName(), cttTableDesc.getTableName(),
							String.format("SELECT * FROM %s ", cttTableDesc.getDBTable(), cttTableDesc.getDBTable()),
							new prfProfileAPI(cttTableDesc.getDBName(), selectedContentType.getHdsprofile()), "hds")
					+ DmsQueries.CLOSING_BRACKET + cttTableDesc.getDBTable();
			queryBuffer.append(filteredSql);

			queryBuffer.append(DmsQueries.ON_EXPRESSION);
			queryBuffer.append(DmsQueries.OPENING_BRACKET);
			queryBuffer.append(
					MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsDataLstTable, hdsTools.T_HDSDATALST.OBJ_DKEY));
			queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
			queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, cttTableDesc.getDBTable(),
					cttTableDesc.getUKField()));
			queryBuffer.append(DmsQueries.AND_EXPRESSION);

			queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsDataLstTable,
					hdsTools.T_HDSDATALST.OBJ_TABLENAME));
			queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
			queryBuffer.append(DmsQueries.SIMPLE_QUOTE);
			queryBuffer.append(selectedContentType.getHdsprofile());
			queryBuffer.append(DmsQueries.SIMPLE_QUOTE);

			queryBuffer.append(DmsQueries.CLOSING_BRACKET);
			String schemaName = StringUtils.EMPTY;
			DBUtil dbUtil = null;
			String schema = StringUtils.EMPTY;
			try
			{
				dbUtil = new DBUtil(cttTableDesc.getDocsDBName());
				if(dbUtil.getJDBCDriverInfo().isOracle())
				{
					schema = dbUtil.getDBShema();
				}
				else{
					schema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "")+".";
				}
			}
			catch(Exception ex)
			{
				throw ex;
			}
			finally {
				if(dbUtil != null)
				{
					dbUtil.close();
				}
			}
			queryBuffer.append(DmsQueries.INNER_JOIN);
			queryBuffer.append(" " + schema+"." +"CSDOCS" + " ");
			queryBuffer.append(DmsQueries.ON_EXPRESSION);
			queryBuffer.append(
					MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, CSDOCS.TABLENAME, CSDOCS.DBNAME));
			queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
			queryBuffer.append("'"+cttTableDesc.getDBName()+"'");
			queryBuffer.append(DmsQueries.AND_EXPRESSION);
			queryBuffer.append(
					MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, CSDOCS.TABLENAME, CSDOCS.TABLE_NAME));
			queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
			queryBuffer.append("'"+cttTableDesc.getDBTable()+"'");
			queryBuffer.append(DmsQueries.AND_EXPRESSION);
			queryBuffer.append(
					MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, CSDOCS.TABLENAME, CSDOCS.RECORDKEY));
			queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
			queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, cttTableDesc.getDBTable(), cttTableDesc.getUKField()));			
			queryBuffer.append(DmsQueries.AND_EXPRESSION);
			queryBuffer.append(
					MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, CSDOCS.TABLENAME, CSDOCS.CURRENT_VERSION));
			queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
			queryBuffer.append(" 'true' ");			
               queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
               
               queryBuffer.append(buildWhere());
               
               if (null != orderFields && !orderFields.isEmpty())
               {
                    queryBuffer.append(DmsQueries.ORDER_EXPRESSION);
                    
                    Set<String> orderkeys = orderFields.keySet();
                    for (String orderField : orderkeys)
                    {
                         
                         if (selectFields.containsKey(orderField))
                         {
                        	 queryBuffer.append(selectFields.get(orderField));
                              queryBuffer.append(DmsQueries.SPACE);
                              queryBuffer.append(orderFields.get(orderField));
                              queryBuffer.append(DmsQueries.COMMA);
                         }
                    }
                    return queryBuffer.replace(queryBuffer.length() - DmsQueries.COMMA.length() , queryBuffer.length() , "").toString();
                    
               }
               else
               {

                	   if(cttTableDesc.getIdentFieldsWithSortOrder() != null && !cttTableDesc.getIdentFieldsWithSortOrder().isEmpty())
                	   {
                    	   String s = cttTableDesc.getDBTable() + "." + cttTableDesc.getIdentFieldsWithSortOrder().replace(", ", ", "+ cttTableDesc.getDBTable() + ".");
                    	   return queryBuffer.toString() + DmsQueries.ORDER_EXPRESSION + s;                		   
                	   }
                	   else
                	   {
                		   return queryBuffer.toString();
                	   }
                    
               }
               
          }
          catch (Exception e)
          {
        	   clsStaticData.tra.fatal(e.getMessage(),e);
               throw new DMSException(DMS_ERROR.RECORD_QUERY_ERROR , e);
          }
          
     }
     
     private String buildWhere() throws Exception
     {
          StringBuffer whereQueryBuffer = new StringBuffer();
          
          whereQueryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , hdsDataLstTable , hdsTools.T_HDSDATALST.NODE_ID));
          
          whereQueryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
          
          whereQueryBuffer.append(DmsQueries.SIMPLE_QUOTE);
          whereQueryBuffer.append(nodeId);
          whereQueryBuffer.append(DmsQueries.SIMPLE_QUOTE);
          
          whereQueryBuffer.append(DmsQueries.AND_EXPRESSION);
          
          whereQueryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , hdsDataLstTable , hdsTools.T_HDSDATALST.OBJ_TABLENAME));
          
         whereQueryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
		whereQueryBuffer.append(DmsQueries.SIMPLE_QUOTE);
		whereQueryBuffer.append(selectedContentType.getHdsprofile());
		whereQueryBuffer.append(DmsQueries.SIMPLE_QUOTE);
          
          if (null != tablesWhereClause && !tablesWhereClause.isEmpty())
          {
               for (String tableName : tablesWhereClause.keySet())
               {
                    whereQueryBuffer.append(DmsQueries.AND_EXPRESSION);
                    whereQueryBuffer.append(DmsQueries.OPENING_BRACKET);
                    whereQueryBuffer.append(getTableWhereCondition(tableName));
                    whereQueryBuffer.append(DmsQueries.CLOSING_BRACKET);
               }
          }
          
/*          if (nodeObjects.size() != 0)
          {
               whereQueryBuffer.append(DmsQueries.AND_EXPRESSION);
               whereQueryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , hdsTools.T_HDSDATALST.TableName , hdsTools.T_HDSDATALST.DKEY));
               whereQueryBuffer.append(DmsQueries.IN_EXPRESSION);
               whereQueryBuffer.append(DmsQueries.OPENING_BRACKET);

              for (String hdsDataListDkey : nodeObjects)
              {

                   whereQueryBuffer.append(DmsQueries.SIMPLE_QUOTE);
                   whereQueryBuffer.append(hdsDataListDkey);
                   whereQueryBuffer.append(DmsQueries.SIMPLE_QUOTE);
                   whereQueryBuffer.append(DmsQueries.COMMA);
              }
              
              whereQueryBuffer.replace(whereQueryBuffer.toString().length() - DmsQueries.COMMA.length() , whereQueryBuffer.toString().length() , "");
              whereQueryBuffer.append(DmsQueries.CLOSING_BRACKET);
          }
          
          else
          {
               whereQueryBuffer.append(DmsQueries.AND_EXPRESSION);
               whereQueryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , hdsTools.T_HDSDATALST.TableName , hdsTools.T_HDSDATALST.DKEY));
               whereQueryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
               whereQueryBuffer.append("-1");
               
          }*/
          if (searchAllValue != null)
          {
               if (!searchAllValue.isEmpty())
               {
                    whereQueryBuffer.append(DmsQueries.AND_EXPRESSION);
                    whereQueryBuffer.append(DmsQueries.OPENING_BRACKET);
                    
                    for (String field : selectFields.keySet())
                    {
                         whereQueryBuffer.append(selectFields.get(field));
                         
                         whereQueryBuffer.append(DmsQueries.LIKE);
                         whereQueryBuffer.append("'%" + StringEscapeUtils.escapeSql(searchAllValue.trim()) + "%'");
                         
                         whereQueryBuffer.append(DmsQueries.OR_EXPRESSION);
                         
                    }
                    whereQueryBuffer.replace(whereQueryBuffer.length() - DmsQueries.OR_EXPRESSION.length() + 1 , whereQueryBuffer.length() , "")
                              .toString();
                    
                    whereQueryBuffer.append(DmsQueries.CLOSING_BRACKET);
                    
               }
               
          }
          
          return whereQueryBuffer.toString();
     }
     
     public String getSearchAllValue()
     {
          return searchAllValue;
     }
     
     public void setSearchAllValue(String searchAllValue)
     {
          this.searchAllValue = searchAllValue;
     }
     
     public Map<String, String> getSelectFields()
     {
          return this.selectFields;
     }
     
     private String getTableWhereCondition(String tableName) throws DMSException
     {
          try
          {
               
               if (!tablesWhereClause.containsKey(tableName))
                    return " 1 = 1 ";
               return tablesWhereClause.get(tableName);
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.QUERY_BUILD_ERROR , e);
          }
     }
     
     public void setTablesWhereClause(Map<String, String> tablesWhereClause)
     {
          this.tablesWhereClause = tablesWhereClause;
     }
     
     public void setOrderFields(Map<String, String> orderFields)
     {
          this.orderFields = orderFields;
     }
     
}
