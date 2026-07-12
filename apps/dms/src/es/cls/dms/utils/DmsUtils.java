/**
 * 
 */
package es.cls.dms.utils;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang.StringUtils;

import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.TableDesc;
import es.cls.core.db.TableDesc.RealDesc.EsDbField;

import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.Filter;
import es.cls.dms.baseclass.DMSBaseClass;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.service.DMSService;
import es.cls.doc.RevisionDataSetManagerImpl.CSDOCS;

/**
 * @author ara
 * 
 */
public class DmsUtils
{
     Map<String, String>     allFieldsMap = new HashMap<String, String>();
     Map<String, EsDbField>  minFieldsMap = new HashMap<String, EsDbField>();
     Map<String, String>     orderByMap   = new HashMap<String, String>();
     public static final int CSDOCS_MODE  = 1;
     public static final int CONTENT_MODE = 0;
     
     public String buildRecentDataQuery(String mainTableName, List<String> contentTypeTblNameList, String tempSavedDeletedItemName,
               String orderByColumn, String dir, clsParams params) throws Exception
     {
          StringBuffer queryBuffer = new StringBuffer();
          StringBuffer contentTableBuffer = new StringBuffer();
          TableDesc mainTableDesc = null;
          TableDesc contentTypeTableDesc = null;
          List<EsDbField> minTableFields = null;
          List<String> tableFields = null;
          
          String mainTableQuery = StringUtils.EMPTY;
          String contentTableQuery = StringUtils.EMPTY;
          String contentTableNames = StringUtils.EMPTY;
          String fieldList = StringUtils.EMPTY;
          int fieldCounter = 0;
          int contentTypeCounter = 0;
          String dynamicQuery = StringUtils.EMPTY;
          String selectClause = StringUtils.EMPTY;
          Filter filter = new Filter();
          String sqlFilter = StringUtils.EMPTY;
          String suffix = StringUtils.EMPTY;
          String whereCondition = StringUtils.EMPTY;
          String excludeNodeFilter = StringUtils.EMPTY;
          
          orderByMap = new HashMap<String, String>();
          
          // DMSService.DBName
          
          // get all fields of mainTableName
          if (null == mainTableName || mainTableName.isEmpty())
          {
               // TODO
               return null;
          }
          else
          {
               
               mainTableDesc = new TableDesc(DMSService.DBName , mainTableName);
               minTableFields = mainTableDesc.getMinFields();
               tableFields = mainTableDesc.getAllFieldsCollection();
               sqlFilter = filter.getFilter(CurrentESSession.getUserCode() , es.cls.core.sysobjects.Filter.STR_FILTER_TYPE_SQL , DMSService.DBName ,
                         mainTableName);
               mainTableName = mainTableDesc.getDBTable();
               
               if (null != sqlFilter && !sqlFilter.isEmpty())
               {
                    whereCondition = DmsQueries.WHERE_EXPRESSION + sqlFilter + DmsQueries.AND_EXPRESSION + addCurrentVersionFilter(mainTableName);
               }
               
               else
               {
                    whereCondition = DmsQueries.WHERE_EXPRESSION + addCurrentVersionFilter(mainTableName);
               }
               
               for (EsDbField field : minTableFields)
               {
                    minFieldsMap.put(field.getName() , field);
               }
               if (null != tableFields && !tableFields.isEmpty())
               {
                    // construct fieldList
                    for (String field : tableFields)
                    {
                         fieldList += mainTableName + DmsQueries.DOT + field + DmsQueries.SPACE + field;
                         allFieldsMap.put(field , mainTableName + DmsQueries.DOT + field);
                         if (!orderByMap.containsKey(field))
                         {
                              orderByMap.put(field , mainTableName + DmsQueries.DOT + field + " {0} ");
                         }
                         else
                         {
                              orderByMap.put(field , orderByMap.get(field) + DmsQueries.COMMA + mainTableName + DmsQueries.DOT + field + " {0} ");
                         }
                         
                         if (fieldCounter < (tableFields.size() - 1))
                         {
                              fieldList += DmsQueries.COMMA;
                         }
                         fieldCounter++;
                    }
                    // construct mainTable query
                    fieldList += " , ROW_NUMBER() OVER (ORDER BY CSDOCS.DKEY DESC) RN";
                    if (null != whereCondition && !whereCondition.isEmpty())
                    {
                         mainTableQuery = MessageFormat.format(DmsQueries.TABLE_SELECT , fieldList , mainTableName , whereCondition , mainTableName);
                    }
                    else
                    {
                         mainTableQuery = MessageFormat.format(DmsQueries.TABLE_SELECT , fieldList , mainTableName , StringUtils.EMPTY ,
                                   mainTableName);
                    }
                    
                    whereCondition = StringUtils.EMPTY;
                    
                    // constuct contentTable query
                    if (null != contentTypeTblNameList && !contentTypeTblNameList.isEmpty())
                    {
                         // for each content table construct the query
                         for (String contentTypeTable : contentTypeTblNameList)
                         {
                              excludeNodeFilter = DmsQueries.OPENING_BRACKET;
                              fieldCounter = 0;
                              suffix = DmsQueries.SEPERATOR + "C" + contentTypeCounter;
                              
                              /*
                               * if (contentTypeTblNameList.size() > 1) {
                               * 
                               * 
                               * }
                               */
                              
                              contentTypeTableDesc = new TableDesc(DMSService.DBName , contentTypeTable);
                              minTableFields = contentTypeTableDesc.getMinFields();
                              tableFields = contentTypeTableDesc.getAllFieldsCollection();
                              sqlFilter = filter.getFilter(CurrentESSession.getUserCode() , es.cls.core.sysobjects.Filter.STR_FILTER_TYPE_SQL ,
                                        DMSService.DBName , contentTypeTable);
                              
                              if (null != sqlFilter && !sqlFilter.isEmpty())
                              {
                                   whereCondition += DmsQueries.WHERE_EXPRESSION + sqlFilter;
                              }
                              
                              contentTypeTable = contentTypeTableDesc.getDBTable();
                              for (EsDbField field : minTableFields)
                              {
                                   minFieldsMap.put(field.getName() + suffix , field);
                              }
                              
                              // construct fieldList
                              fieldList = StringUtils.EMPTY;
                              for (String field : tableFields)
                              {
                                   fieldList += contentTypeTable + DmsQueries.DOT + field + DmsQueries.SPACE + field + suffix;
                                   
                                   allFieldsMap.put(field + suffix , contentTypeTable + DmsQueries.DOT + field);
                                   
                                   if (!orderByMap.containsKey(field))
                                   {
                                        orderByMap.put(field , contentTypeTable + DmsQueries.DOT + field + suffix + " {0} ");
                                   }
                                   else
                                   {
                                        orderByMap.put(field , orderByMap.get(field) + DmsQueries.COMMA + contentTypeTable + DmsQueries.DOT + field
                                                  + suffix + " {0} ");
                                   }
                                   
                                   if (fieldCounter < (tableFields.size() - 1))
                                   {
                                        fieldList += DmsQueries.COMMA;
                                   }
                                   fieldCounter++;
                                   
                              }
                              // construct contentTable query
                              
                              if (null != whereCondition && !whereCondition.isEmpty())
                              {
                                   contentTableQuery = MessageFormat.format(DmsQueries.TABLE_SELECT , fieldList , contentTypeTable , whereCondition ,
                                             contentTypeTable);
                              }
                              else
                              {
                                   contentTableQuery = MessageFormat.format(DmsQueries.TABLE_SELECT , fieldList , contentTypeTable ,
                                             StringUtils.EMPTY , contentTypeTable);
                              }
                              whereCondition = StringUtils.EMPTY;
                              contentTableBuffer.append(contentTableQuery);
                              
                              contentTableBuffer.append(constructOnExpression(mainTableName , contentTypeTable , CSDOCS.RECORDKEY , CSDOCS.DKEY
                                        + suffix , CSDOCS.TABLE_NAME));
                              // CONSTRUCT ON EXPRESSION
                              excludeNodeFilter += constructExcludeNodeList(tempSavedDeletedItemName , contentTypeTable , suffix);
                              if (contentTypeCounter < (contentTypeTblNameList.size() - 1))
                              {
                                   contentTableNames = appendContentTypeTableName(contentTableNames , contentTypeTable , false);
                                   contentTableBuffer.append(DmsQueries.FULL_OUTER_JOIN);
                                   excludeNodeFilter += DmsQueries.OR_EXPRESSION;
                              }
                              
                              else
                              {
                                   contentTableNames = appendContentTypeTableName(contentTableNames , contentTypeTable , true);
                                   excludeNodeFilter += DmsQueries.CLOSING_BRACKET;
                              }
                              
                              contentTypeCounter++;
                              
                         }
                         
                    }
                    
                    // Construct first select clause
                    for (String field : getAllFieldsMap().keySet())
                    {
                         selectClause += field + DmsQueries.COMMA;
                    }
                    selectClause = selectClause.substring(0 , selectClause.lastIndexOf(DmsQueries.COMMA));
                    
                    queryBuffer.append(MessageFormat.format(DmsQueries.GENERAL_SELECT , selectClause));
                    queryBuffer.append(mainTableQuery);
                    if (null != contentTypeTblNameList && !contentTypeTblNameList.isEmpty())
                    {
                         queryBuffer.append(DmsQueries.LEFT_JOIN);
                    }
                    queryBuffer.append(contentTableBuffer);
                    // construct where clause
                    
                    queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
                    queryBuffer.append(" CSDOCS.RN <= 20");
                    if (null != contentTableNames && !contentTableNames.isEmpty())
                    {
                         queryBuffer.append(DmsQueries.AND_EXPRESSION);
                         queryBuffer.append(constructInTableName(mainTableName , contentTableNames));
                         queryBuffer.append(DmsQueries.AND_EXPRESSION);
                         queryBuffer.append(constructExcludeList(mainTableName , tempSavedDeletedItemName , contentTableNames));
                         queryBuffer.append(DmsQueries.AND_EXPRESSION);
                         queryBuffer.append(excludeNodeFilter);
                    }
                    
                    whereCondition = handleTableSearch(params);
                    if (null != whereCondition && !whereCondition.isEmpty())
                    {
                         queryBuffer.append(whereCondition);
                    }
                    
                    if (null != orderByColumn && !orderByColumn.isEmpty() && null != dir && !dir.isEmpty() && orderByMap.containsKey(orderByColumn))
                    {
                         queryBuffer.append(DmsQueries.ORDER_EXPRESSION);
                         queryBuffer.append(MessageFormat.format(orderByMap.get(orderByColumn) , dir));
                         queryBuffer.append(DmsQueries.COMMA);
                         queryBuffer.append(" CSDOCS.DKEY DESC");
                    }
                    
                    else
                    {
                         queryBuffer.append(DmsQueries.ORDER_EXPRESSION + " CSDOCS.DKEY DESC");
                    }
                    
                    dynamicQuery = queryBuffer.toString();
                    
               }
               else
               {
                    // TODO throw exception
               }
          }
          
          return dynamicQuery;
     }
     
     public String buildDynamicDataTblQuery(long nodeId, String mainTableName, List<String> contentTypeTblNameList, String tempSavedDeletedItemName,
               String whereExpression, int searchMode, String orderByColumn, String dir, boolean isSubIncluded, clsParams params) throws Exception
     {
          StringBuffer queryBuffer = new StringBuffer();
          StringBuffer contentTableBuffer = new StringBuffer();
          TableDesc mainTableDesc = null;
          TableDesc contentTypeTableDesc = null;
          List<EsDbField> minTableFields = null;
          List<String> tableFields = null;
          
          orderByMap = new HashMap<String, String>();
          
          String mainTableQuery = StringUtils.EMPTY;
          String contentTableQuery = StringUtils.EMPTY;
          String contentTableNames = StringUtils.EMPTY;
          String fieldList = StringUtils.EMPTY;
          int fieldCounter = 0;
          int contentTypeCounter = 0;
          String nodeIdFilter = StringUtils.EMPTY;
          String excludeNodeFilter = StringUtils.EMPTY;
          String dynamicQuery = StringUtils.EMPTY;
          String selectClause = StringUtils.EMPTY;
          Filter filter = new Filter();
          String sqlFilter = StringUtils.EMPTY;
          String suffix = StringUtils.EMPTY;
          String whereCondition = StringUtils.EMPTY;
          
          // DMSService.DBName
          
          // get all fields of mainTableName
          if (null == mainTableName || mainTableName.isEmpty())
          {
               // TODO
               return null;
          }
          else
          {
               
               mainTableDesc = new TableDesc(DMSService.DBName , mainTableName);
               minTableFields = mainTableDesc.getMinFields();
               tableFields = mainTableDesc.getAllFieldsCollection();
               sqlFilter = filter.getFilter(CurrentESSession.getUserCode() , es.cls.core.sysobjects.Filter.STR_FILTER_TYPE_SQL , DMSService.DBName ,
                         mainTableName);
               mainTableName = mainTableDesc.getDBTable();
               
               // TODO
               if (null != whereExpression && !whereExpression.isEmpty() && searchMode == CSDOCS_MODE)
               {
                    // tests if starts with and
                    
                    if (whereExpression.endsWith("AND "))
                         whereCondition = whereExpression.substring(0 , whereExpression.lastIndexOf("AND"));
                    
                    else
                         whereCondition = whereExpression;
                    
                    if (!whereCondition.trim().startsWith("AND "))
                    {
                         whereCondition = DmsQueries.AND_EXPRESSION + whereCondition;
                    }
                    
               }
               
               if (null != sqlFilter && !sqlFilter.isEmpty())
               {
                    whereCondition = DmsQueries.WHERE_EXPRESSION + sqlFilter + whereCondition + DmsQueries.AND_EXPRESSION + DmsQueries.AND_EXPRESSION
                              + addCurrentVersionFilter(mainTableName);
               }
               
               else
               {
                    whereCondition = DmsQueries.WHERE_EXPRESSION + " 1=1 " + whereCondition + DmsQueries.AND_EXPRESSION
                              + addCurrentVersionFilter(mainTableName);
               }
               
               for (EsDbField field : minTableFields)
               {
                    minFieldsMap.put(field.getName() , field);
               }
               if (null != tableFields && !tableFields.isEmpty())
               {
                    // construct fieldList
                    for (String field : tableFields)
                    {
                         fieldList += mainTableName + DmsQueries.DOT + field + DmsQueries.SPACE + field;
                         allFieldsMap.put(field , mainTableName + DmsQueries.DOT + field);
                         
                         if (!orderByMap.containsKey(field))
                         {
                              orderByMap.put(field , mainTableName + DmsQueries.DOT + field + " {0} ");
                         }
                         else
                         {
                              orderByMap.put(field , orderByMap.get(field) + DmsQueries.COMMA + mainTableName + DmsQueries.DOT + field + " {0} ");
                         }
                         
                         if (fieldCounter < (tableFields.size() - 1))
                         {
                              fieldList += DmsQueries.COMMA;
                         }
                         fieldCounter++;
                    }
                    
                    // construct mainTable query
                    if (null != whereCondition && !whereCondition.isEmpty())
                    {
                         mainTableQuery = MessageFormat.format(DmsQueries.TABLE_SELECT , fieldList , mainTableName , whereCondition , mainTableName);
                    }
                    else
                    {
                         mainTableQuery = MessageFormat.format(DmsQueries.TABLE_SELECT , fieldList , mainTableName , StringUtils.EMPTY ,
                                   mainTableName);
                    }
                    whereCondition = StringUtils.EMPTY;
                    
                    // constuct contentTable query
                    if (null != contentTypeTblNameList && !contentTypeTblNameList.isEmpty())
                    {
                         // for each content table construct the query
                         nodeIdFilter = DmsQueries.OPENING_BRACKET;
                         excludeNodeFilter = DmsQueries.OPENING_BRACKET;
                         for (String contentTypeTable : contentTypeTblNameList)
                         {
                              
                              fieldCounter = 0;
                              suffix = DmsQueries.SEPERATOR + "C" + contentTypeCounter;
                              
                              /*
                               * if (contentTypeTblNameList.size() > 1) {
                               * 
                               * 
                               * }
                               */
                              
                              contentTypeTableDesc = new TableDesc(DMSService.DBName , contentTypeTable);
                              minTableFields = contentTypeTableDesc.getMinFields();
                              tableFields = contentTypeTableDesc.getAllFieldsCollection();
                              sqlFilter = filter.getFilter(CurrentESSession.getUserCode() , es.cls.core.sysobjects.Filter.STR_FILTER_TYPE_SQL ,
                                        DMSService.DBName , contentTypeTable);
                              if (null != whereExpression && !whereExpression.isEmpty() && searchMode == CONTENT_MODE)
                              {
                                   
                                   if (whereExpression.endsWith("AND "))
                                        whereCondition = whereExpression.substring(0 , whereExpression.lastIndexOf("AND"));
                                   
                                   else
                                   {
                                        whereCondition = whereExpression;
                                   }
                                   
                                   // tests if starts with and
                                   if (!whereExpression.trim().startsWith("AND "))
                                   {
                                        whereCondition = DmsQueries.AND_EXPRESSION + whereCondition;
                                   }
                              }
                              
                              if (null != sqlFilter && !sqlFilter.isEmpty())
                              {
                                   whereCondition = DmsQueries.WHERE_EXPRESSION + sqlFilter + whereCondition;
                              }
                              
                              else
                              {
                                   whereCondition = DmsQueries.WHERE_EXPRESSION + " 1=1 " + whereCondition;
                              }
                              contentTypeTable = contentTypeTableDesc.getDBTable();
                              for (EsDbField field : minTableFields)
                              {
                                   minFieldsMap.put(field.getName() + suffix , field);
                              }
                              
                              // construct fieldList
                              fieldList = StringUtils.EMPTY;
                              for (String field : tableFields)
                              {
                                   fieldList += contentTypeTable + DmsQueries.DOT + field + DmsQueries.SPACE + field + suffix;
                                   
                                   allFieldsMap.put(field + suffix , contentTypeTable + DmsQueries.DOT + field);
                                   
                                   if (!orderByMap.containsKey(field))
                                   {
                                        orderByMap.put(field , contentTypeTable + DmsQueries.DOT + field + suffix + " {0} ");
                                   }
                                   else
                                   {
                                        orderByMap.put(field , orderByMap.get(field) + DmsQueries.COMMA + contentTypeTable + DmsQueries.DOT + field
                                                  + suffix + " {0} ");
                                   }
                                   
                                   if (fieldCounter < (tableFields.size() - 1))
                                   {
                                        fieldList += DmsQueries.COMMA;
                                   }
                                   fieldCounter++;
                                   
                              }
                              // construct contentTable query
                              
                              if (null != whereCondition && !whereCondition.isEmpty())
                              {
                                   contentTableQuery = MessageFormat.format(DmsQueries.TABLE_SELECT , fieldList , contentTypeTable , whereCondition ,
                                             contentTypeTable);
                              }
                              else
                              {
                                   contentTableQuery = MessageFormat.format(DmsQueries.TABLE_SELECT , fieldList , contentTypeTable ,
                                             StringUtils.EMPTY , contentTypeTable);
                              }
                              whereCondition = StringUtils.EMPTY;
                              contentTableBuffer.append(contentTableQuery);
                              
                              contentTableBuffer.append(constructOnExpression(mainTableName , contentTypeTable , CSDOCS.RECORDKEY , CSDOCS.DKEY
                                        + suffix , CSDOCS.TABLE_NAME));
                              // CONSTRUCT ON EXPRESSION
                              excludeNodeFilter += constructExcludeNodeList(tempSavedDeletedItemName , contentTypeTable , suffix);
                              if (contentTypeCounter < (contentTypeTblNameList.size() - 1))
                              {
                                   contentTableNames = appendContentTypeTableName(contentTableNames , contentTypeTable , false);
                                   contentTableBuffer.append(DmsQueries.FULL_OUTER_JOIN);
                                   
                                   excludeNodeFilter += DmsQueries.OR_EXPRESSION;
                                   
                                   if (isSubIncluded)
                                   {
                                        nodeIdFilter += appendNodeIdSubFilter(nodeId , contentTypeTable , suffix);
                                        nodeIdFilter += DmsQueries.OR_EXPRESSION;
                                   }
                                   else
                                   {
                                        nodeIdFilter += appendNodeIdFilter(nodeId , contentTypeTable , suffix);
                                        nodeIdFilter += DmsQueries.OR_EXPRESSION;
                                   }
                                   
                              }
                              
                              else
                              {
                                   contentTableNames = appendContentTypeTableName(contentTableNames , contentTypeTable , true);
                                   
                                   excludeNodeFilter += DmsQueries.CLOSING_BRACKET;
                                   if (!isSubIncluded)
                                   {
                                        nodeIdFilter += appendNodeIdFilter(nodeId , contentTypeTable , suffix);
                                   }
                                   else
                                   {
                                        nodeIdFilter += appendNodeIdSubFilter(nodeId , contentTypeTable , suffix);
                                   }
                                   nodeIdFilter += DmsQueries.CLOSING_BRACKET;
                                   
                              }
                              
                              contentTypeCounter++;
                              
                         }
                         
                    }
                    
                    // Construct first select clause
                    for (String field : getAllFieldsMap().keySet())
                    {
                         selectClause += field + DmsQueries.COMMA;
                    }
                    selectClause = selectClause.substring(0 , selectClause.lastIndexOf(DmsQueries.COMMA));
                    
                    queryBuffer.append(MessageFormat.format(DmsQueries.GENERAL_SELECT , selectClause));
                    queryBuffer.append(mainTableQuery);
                    if (null != contentTypeTblNameList && !contentTypeTblNameList.isEmpty() && searchMode != CONTENT_MODE)
                    {
                         queryBuffer.append(DmsQueries.LEFT_JOIN);
                    }
                    if (null != contentTypeTblNameList && !contentTypeTblNameList.isEmpty() && searchMode == CONTENT_MODE)
                    {
                         queryBuffer.append(" JOIN ");
                    }
                    
                    queryBuffer.append(contentTableBuffer);
                    // construct where clause
                    
                    queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
                    if (null != contentTableNames && !contentTableNames.isEmpty())
                    {
                         queryBuffer.append(constructInTableName(mainTableName , contentTableNames));
                         queryBuffer.append(DmsQueries.AND_EXPRESSION);
                         queryBuffer.append(constructExcludeList(mainTableName , tempSavedDeletedItemName , contentTableNames));
                         queryBuffer.append(DmsQueries.AND_EXPRESSION);
                         queryBuffer.append(excludeNodeFilter);
                    }
                    
                    queryBuffer.append(DmsQueries.AND_EXPRESSION);
                    queryBuffer.append(nodeIdFilter);
                    
                    whereCondition = handleTableSearch(params);
                    if (null != whereCondition && !whereCondition.isEmpty())
                    {
                         queryBuffer.append(whereCondition);
                    }
                    
                    if (null != orderByColumn && !orderByColumn.isEmpty() && null != dir && !dir.isEmpty() && orderByMap.containsKey(orderByColumn))
                    {
                         queryBuffer.append(DmsQueries.ORDER_EXPRESSION);
                         queryBuffer.append(MessageFormat.format(orderByMap.get(orderByColumn) , dir));
                    }
                    
                    dynamicQuery = queryBuffer.toString();
                    
               }
               else
               {
                    // TODO throw exception
               }
          }
          
          return dynamicQuery;
     }
     
     public static String getFormattedVersion(String maj, String min, String mdf)
     {
          String version = StringUtils.EMPTY;
          
          maj = (null == maj || maj.isEmpty()) ? "0" : maj;
          min = (null == maj || maj.isEmpty()) ? "0" : min;
          mdf = (null == maj || maj.isEmpty()) ? "0" : mdf;
          
          version = maj + "." + min + "." + mdf;
          
          return version;
     }
     
     private String constructOnExpression(String mainTableName, String contentTableName, String mainFieldName, String contentFieldName,
               String mainFieldName2)
     {
          String onExpression = StringUtils.EMPTY;
          onExpression += DmsQueries.ON_EXPRESSION + MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , mainTableName , mainFieldName)
                    + DmsQueries.EQUAL_EXPRESSION + MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , contentTableName , contentFieldName)
                    + DmsQueries.AND_EXPRESSION + MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , mainTableName , mainFieldName2)
                    + DmsQueries.EQUAL_EXPRESSION + DmsQueries.SIMPLE_QUOTE + contentTableName + DmsQueries.SIMPLE_QUOTE;
          
          return onExpression;
     }
     
     private String appendContentTypeTableName(String contentTypeTableNames, String contentTableName, boolean isLastTable)
     {
          contentTypeTableNames += DmsQueries.SIMPLE_QUOTE + contentTableName + DmsQueries.SIMPLE_QUOTE;
          if (!isLastTable)
          {
               contentTypeTableNames += DmsQueries.COMMA;
          }
          
          return contentTypeTableNames;
          
     }
     
     private String addCurrentVersionFilter(String mainTableName)
     {
          String currentVersionFilter = StringUtils.EMPTY;
          
          currentVersionFilter += MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , mainTableName , CSDOCS.CURRENT_VERSION)
                    + DmsQueries.EQUAL_EXPRESSION + DmsQueries.TRUE;
          
          return currentVersionFilter;
     }
     
     private String constructInTableName(String mainTableName, String contentTypeTableNames)
     {
          String constructInTableName = StringUtils.EMPTY;
          constructInTableName += MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , mainTableName , CSDOCS.TABLE_NAME);
          constructInTableName += DmsQueries.IN_EXPRESSION + DmsQueries.OPENING_BRACKET;
          constructInTableName += contentTypeTableNames;
          constructInTableName += DmsQueries.CLOSING_BRACKET;
          
          return constructInTableName;
     }
     
     private String constructExcludeList(String mainTableName, String tempSavedDeletedItem, String contentTypeTableNames)
     {
          String excludeExpression = StringUtils.EMPTY;
          
          excludeExpression += MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , mainTableName , CSDOCS.RECORDKEY);
          excludeExpression += DmsQueries.NOT_EXPRESSION;
          excludeExpression += DmsQueries.IN_EXPRESSION + DmsQueries.OPENING_BRACKET;
          excludeExpression += DmsQueries.SELECT_EXPRESSION + CSDOCS.RECORDKEY;
          excludeExpression += DmsQueries.FROM_EXPRESSION + tempSavedDeletedItem;
          excludeExpression += DmsQueries.WHERE_EXPRESSION;
          excludeExpression += MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , tempSavedDeletedItem , CSDOCS.TABLE_NAME);
          excludeExpression += DmsQueries.IN_EXPRESSION + DmsQueries.OPENING_BRACKET;
          excludeExpression += contentTypeTableNames;
          excludeExpression += DmsQueries.CLOSING_BRACKET;
          excludeExpression += DmsQueries.CLOSING_BRACKET;
          
          return excludeExpression;
     }
     
     private String constructExcludeNodeList(String tempSavedDeletedItem, String contentTypeTableName, String suffix)
     {
    	 DMSBaseClass dmsBaseClass = new DMSBaseClass();
          String schema = StringUtils.EMPTY;
          String excludeExpression = StringUtils.EMPTY;
          schema = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , DMSService.DBName + DmsQueries.DOT + "schemaName" , "");
          // .getConnection().getMetaData().getS
          excludeExpression += DmsQueries.NOT_EXPRESSION;
          excludeExpression += DmsQueries.EXISTS_EXPRESSION + DmsQueries.OPENING_BRACKET;
          excludeExpression += DmsQueries.SELECT_EXPRESSION + "1";
          excludeExpression += DmsQueries.FROM_EXPRESSION + tempSavedDeletedItem;
          excludeExpression += DmsQueries.WHERE_EXPRESSION;
          excludeExpression += MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , tempSavedDeletedItem , CSDOCS.TABLE_NAME);
          excludeExpression += DmsQueries.EQUAL_EXPRESSION;
          excludeExpression += "'" + DmsQueries.HDSNODE + "'";
          excludeExpression += DmsQueries.AND_EXPRESSION;
          excludeExpression += MessageFormat.format("{0}getFolderHeirarchyAsList({1},{2})" , (null != schema || !schema.isEmpty()) ? schema
                    + DmsQueries.DOT : StringUtils.EMPTY , contentTypeTableName + "." + "NODEID" + suffix , dmsBaseClass.hdsDefaultRootId);
          excludeExpression += " LIKE ";
          excludeExpression += MessageFormat.format("CONCAT(CONCAT(''%'',{0}),''%'')" , CSDOCS.RECORDKEY);
          excludeExpression += DmsQueries.CLOSING_BRACKET;
          
          return excludeExpression;
     }
     
     private String appendNodeIdSubFilter(long nodeId, String contentTypeTableName, String suffix)
     {
          String schema = StringUtils.EMPTY;
          schema = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , DMSService.DBName + DmsQueries.DOT + "schemaName" , "");
          
          String nodeIdFilter = StringUtils.EMPTY;
          nodeIdFilter += MessageFormat.format("{0}getNodeChildren({1})" , (null != schema || !schema.isEmpty()) ? schema + DmsQueries.DOT
                    : StringUtils.EMPTY , new Long(nodeId).toString());
          nodeIdFilter += " LIKE ";
          nodeIdFilter += MessageFormat.format("CONCAT(CONCAT(''%'',{0}),''%'')" ,
                    MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , contentTypeTableName , DmsQueries.NODE_ID + suffix));
          
          return nodeIdFilter;
     }
     
     private String appendNodeIdFilter(long nodeId, String contentTypeTableName, String suffix)
     {
          String nodeIdFilter = StringUtils.EMPTY;
          
          nodeIdFilter += MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , contentTypeTableName , DmsQueries.NODE_ID + suffix);
          nodeIdFilter += DmsQueries.EQUAL_EXPRESSION;
          nodeIdFilter += nodeId;
          
          return nodeIdFilter;
     }
     
     private String handleTableSearch(clsParams _params)
     {
          HttpServletRequest request = _params.getReqObj();
          String whereConditions = StringUtils.EMPTY;
          // Handling search for datatable
          if (request.getParameter("search[value]") != null && request.getParameter("search[value]").length() > 0)
          {
               
               String searchValue = request.getParameter("search[value]").toString();
               
               whereConditions += DmsQueries.AND_EXPRESSION + DmsQueries.OPENING_BRACKET;
               
               for (String field : getMinFieldsMap().keySet())
               {
                    whereConditions += "LOWER(" + field + ") LIKE '%" + searchValue.toLowerCase() + "%' OR ";
               }
               whereConditions += DmsQueries.CLOSING_BRACKET;
               
               StringBuilder sb = new StringBuilder(whereConditions);
               whereConditions = sb.replace(sb.lastIndexOf("OR") , sb.lastIndexOf("OR") + 2 , "").toString();
          }
          
          return whereConditions;
     }
     
     public static String toCommaSeprated(List<String> matches)
     {
          StringBuffer sb = new StringBuffer();
          sb.append("'");
          for (String match : matches)
          {
               sb.append(match);
               sb.append("','");
               
          }
          sb.append("'");
          sb.replace(sb.length() - 3 , sb.length() , "");
          return sb.toString();
     }
     
     public Map<String, String> getAllFieldsMap()
     {
          return allFieldsMap;
     }
     
     public void setAllFieldsMap(Map<String, String> allFieldsMap)
     {
          this.allFieldsMap = allFieldsMap;
     }
     
     public Map<String, EsDbField> getMinFieldsMap()
     {
          return minFieldsMap;
     }
     
     public void setMinFieldsMap(Map<String, EsDbField> minFieldsMap)
     {
          this.minFieldsMap = minFieldsMap;
     }
}
