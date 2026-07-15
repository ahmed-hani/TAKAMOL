package es.cls.dms.datatable;

import java.sql.SQLException;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.apache.commons.lang.StringEscapeUtils;
import com.google.common.base.Strings;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.db.TableDesc.RealDesc.EsDbField;
import es.cls.core.search.sql.ESASQL;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.dms.baseclass.DmsContentTypeManager;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.HdsTrVwExt;
import es.cls.dms.coreext.definitions.ViewList;
import es.cls.dms.dbo.CheckAllCategoriesDbObject;
import es.cls.dms.dbo.DmsNodeContentTypeViewObject;
import es.cls.dms.dbo.mappings.DocumentTypePrivilegeDbo;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.hds.hdsTools;
import es.cls.prf.prfProfileAPI;
import hdsext.hdsNodeRightExt;

public class DmsRecordQueryBuilder
{
     private String                                 hdsDataLstTable;
     private String                                 nodeId;
     private DmsNodeContentTypeViewObject 			selectedContentType;
     private String                                 searchAllValue;
     private Map<String, String>                    selectFields;
     private Map<String, String>                    searchFields;
     private Map<String, String>                    tablesWhereClause;
     private Map<String, String>                    orderFields;
     private ArrayList<String> nodeObjects;
     private String applyCsFilter;
     
     public DmsRecordQueryBuilder(String hdsDataLstTable,String applyCsFilter)
     {
          this.hdsDataLstTable = hdsDataLstTable;
          this.applyCsFilter = applyCsFilter;
     }
     
     public DmsRecordQueryBuilder(String hdsDataLstTable, String nodeId, String contentTypeId,String applyCsFilter) throws Exception
     {
          HdsTrVwExt hdsTrVw  = null;
          try
          {
        	  this.applyCsFilter = applyCsFilter;
               this.hdsDataLstTable = hdsDataLstTable;
               this.nodeId = nodeId;
               this.selectFields = new HashMap<String, String>();
               this.searchFields = new HashMap<String, String>();
               
               DmsContentTypeManager cttTypeManager = new DmsContentTypeManager();
               
               if (null != contentTypeId && !contentTypeId.isEmpty())
               {
                    this.selectedContentType = cttTypeManager.getNodeContenTypeRecordSelected(nodeId , contentTypeId, DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD);
               }
               else
               {
            	   this.selectedContentType = cttTypeManager.getNodeContenTypeRecordSelected(nodeId , null, DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD);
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
          StringBuffer queryBufferRecordPermission = null;
          TableDesc cttTableDesc;
          String ret = "";
          DBUtil dbUtil = null;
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
			
			  for (String field : cttTableDesc.getSearchFields())
              {
				  searchFields.put(field , MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , cttTableDesc.getDBTable() , field));
              }

               queryBuffer.replace(queryBuffer.length() - DmsQueries.COMMA.length() , queryBuffer.length() , "");

               queryBuffer.append(", 0 as CUSTOM_PERMISSION ");
               queryBuffer.append(", 0 as RECORD_PERMISSION_DKEY ");
               queryBuffer.append(DmsQueries.FROM_EXPRESSION);
               queryBuffer.append(hdsDataLstTable);
               
			queryBuffer.append(DmsQueries.INNER_JOIN);
			String filteredSql = DmsQueries.OPENING_BRACKET
					+ ESASQL.getFilteredSQLQuery(params, cttTableDesc.getDBName(), cttTableDesc.getDBTable(),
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
			queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
			
			dbUtil = new DBUtil(DMSService.DBName);
			hdsNodeRightExt nodeRight = new hdsNodeRightExt(dbUtil, null);
			if(!nodeRight.getArrayRights(String.valueOf(nodeId), false)[9]) {
				queryBufferRecordPermission = new StringBuffer();
				queryBufferRecordPermission = buildCustomQuery(queryBuffer, nodeId);
			}
               
               queryBuffer.append(buildWhere(params));
               if(queryBufferRecordPermission != null) {
                   queryBuffer.append(queryBufferRecordPermission);
               }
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
//                		   String s = cttTableDesc.getDBTable() + "." + cttTableDesc.getIdentFieldsWithSortOrder().replace(", ", ", "+ cttTableDesc.getDBTable() + ".");
            		   String s = "";
                       if(queryBufferRecordPermission != null) {
            			   s = cttTableDesc.getIdentFieldsWithSortOrder().replace(", ", ", "+ cttTableDesc.getDBTable() + ".");
                       }else {
                    	   s = cttTableDesc.getDBTable() + "." + cttTableDesc.getIdentFieldsWithSortOrder().replace(", ", ", "+ cttTableDesc.getDBTable() + ".");
                       }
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
          finally{
        	  dbUtil.close();
          }
          
     }
     
     private String buildWhere(clsParams params) throws Exception
     {
    	 String dbSchema = "";
    	 String linkDBName = "";
    	 DBUtil dbUtil = new DBUtil(DMSService.DBName);
 		 hdsNodeRightExt nodeRight = new hdsNodeRightExt(dbUtil, null);
    	 String contentTTableName = DmsStaticData.getInstance().getDmsTablesMap().get(selectedContentType.getTableId()).getTableName();
    	 TableDesc cntTableDesc = new TableDesc("DMS" , contentTTableName);
    	 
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
          
//	   	 String docTypeId = "";
//         CheckAllCategoriesDbObject checkAllCategories = new CheckAllCategoriesDbObject(); 
//         DmsContentTypeManager contentTypeManager = new DmsContentTypeManager(); 
//         ViewList<DmsNodeContentTypeViewObject> contentTypesArrayList = contentTypeManager.getContentTypesArrayOfFolder(new Long(nodeId).toString());
//         
//         for(DmsNodeContentTypeViewObject object : contentTypesArrayList)
//         {
//      	   if( DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD.equals(object.getType()))
//      	   {
//      		   docTypeId = object.getTableId();
//      	   }
//         }
//    	 checkAllCategories = CheckAllCategoriesDbObject.getCheckAllCategory(docTypeId, CurrentESSession.getAttribute("dmsUserDefaultDepartmentId")+"", "1");
//    	 boolean checkAll = false;
//    	 if(checkAllCategories != null && checkAllCategories.exists() && "1".equals(checkAllCategories.getCheckAll()))
//    	 {
//    		 checkAll = true;
//    	 }
//    	 if(!checkAll)
		 
    	 if(!nodeRight.getArrayRights(String.valueOf(nodeId), false)[9])
    	 {
    		 whereQueryBuffer.append(DmsQueries.AND_EXPRESSION);
    		 whereQueryBuffer.append(DmsQueries.OPENING_BRACKET);
    		 whereQueryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsDataLstTable, hdsTools.T_HDSDATALST.CREATED_BY_DEPT));
    		 whereQueryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
    		 whereQueryBuffer.append(DmsQueries.SIMPLE_QUOTE);
    		 whereQueryBuffer.append(CurrentESSession.getAttribute("dmsUserDefaultDepartmentId"));
    		 whereQueryBuffer.append(DmsQueries.SIMPLE_QUOTE);
    		 whereQueryBuffer.append(DmsQueries.OR_EXPRESSION);
    		 whereQueryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsDataLstTable, hdsTools.T_HDSDATALST.CREATED_BY_DEPT));
    		 whereQueryBuffer.append(" IS NULL ");
    		 whereQueryBuffer.append(DmsQueries.OR_EXPRESSION);
    		 whereQueryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsDataLstTable, hdsTools.T_HDSDATALST.CREATED_BY_DEPT));
    		 whereQueryBuffer.append(DmsQueries.IN_EXPRESSION);
    		 whereQueryBuffer.append(DmsQueries.OPENING_BRACKET);
    		 whereQueryBuffer.append(new DocumentTypePrivilegeDbo().getPvgRoleLstByDocTypeId(String.valueOf(nodeId)));
    		 whereQueryBuffer.append(DmsQueries.CLOSING_BRACKET);
    		 whereQueryBuffer.append(DmsQueries.CLOSING_BRACKET);
    		 
			 if (!nodeRight.getArrayRights(String.valueOf(nodeId), false)[8]) {
					whereQueryBuffer.append(DmsQueries.AND_EXPRESSION);
					whereQueryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsDataLstTable, hdsTools.T_HDSDATALST.USERCREAT));
					whereQueryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
					whereQueryBuffer.append(DmsQueries.SIMPLE_QUOTE);
					whereQueryBuffer.append(CurrentESSession.getUserCode());
					whereQueryBuffer.append(DmsQueries.SIMPLE_QUOTE);
			 }
     	 }
		 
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
                    if(searchAllValue.trim().contains("KEY::")) {
                        whereQueryBuffer.append("HDSDATALST.DKEY = '"+StringEscapeUtils.escapeSql(searchAllValue.replace("KEY::", "").trim())+"'");
                    }else {
                    for (String field : searchFields.keySet())
                    {
                         whereQueryBuffer.append(searchFields.get(field));
                         
                         if(searchFields.get(field).indexOf(cntTableDesc.getDBTable())==1 && cntTableDesc.isLinked(field) && !cntTableDesc.isMulti(field)) {
                        	 DBUtil db = new DBUtil(cntTableDesc.getControl(field, "link").getParameter("DBName"));
                        	 linkDBName = cntTableDesc.getControl(field, "link").getParameter("DBName");
                        	 boolean isSqlServer = db.getJDBCDriverInfo().isSqlServer();
                        	 if(isSqlServer){
                        		 if(linkDBName != null && "DMS".equalsIgnoreCase(linkDBName)){
                        			 dbSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dmsSchema", "")+".";
                        		 }
                        		 else{
                        			 dbSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "")+".";
                        		 }
                        	 }
                        	 else{
                        		 dbSchema = db.getDBShema();
                        	 }
                        	 
//                        	 if(cntTableDesc.isMulti(field)){//multi link
//                        		 whereQueryBuffer.append(DmsQueries.LIKE + "'%' || ");
//                        	 }
//                        	 else{
                        		 whereQueryBuffer.append(DmsQueries.IN_EXPRESSION);
//                        	 }
//                        	 whereQueryBuffer.append("NVL((");
                        	 whereQueryBuffer.append("(");
                        	 whereQueryBuffer.append(DmsQueries.SELECT_EXPRESSION);
                    		 whereQueryBuffer.append(cntTableDesc.getControl(field, "link").getParameter("ReturnField"));
                    		 whereQueryBuffer.append(DmsQueries.FROM_EXPRESSION);
                    		 whereQueryBuffer.append(dbSchema  +"."+cntTableDesc.getControl(field, "link").getParameter("TableName"));
                    		 whereQueryBuffer.append(DmsQueries.WHERE_EXPRESSION);
                    		 whereQueryBuffer.append(cntTableDesc.getControl(field, "link").getParameter("SrcFields"));
                    		 whereQueryBuffer.append(DmsQueries.LIKE);
                    		 whereQueryBuffer.append("'%" + StringEscapeUtils.escapeSql(searchAllValue.trim()) + "%')");
//                        	 if(cntTableDesc.isMulti(field)){
//                        		 whereQueryBuffer.append(" || '%'");
//                        	 }
                    		 db.close();
                         }else {
	                         whereQueryBuffer.append(DmsQueries.LIKE);
	                         whereQueryBuffer.append("'%" + StringEscapeUtils.escapeSql(searchAllValue.trim()) + "%'");
                         }
                         whereQueryBuffer.append(DmsQueries.OR_EXPRESSION);
                    }
                    whereQueryBuffer.replace(whereQueryBuffer.length() - DmsQueries.OR_EXPRESSION.length() + 1 , whereQueryBuffer.length() , "")
                              .toString();
               }
                    
                    whereQueryBuffer.append(DmsQueries.CLOSING_BRACKET);
               }
          }
          if(params.getParam("HDSAuditFilter")!=null && !"".equals(params.getParam("HDSAuditFilter"))){
        	  whereQueryBuffer.append(DmsQueries.AND_EXPRESSION);
        	  if("Without".equals(params.getParam("HDSAuditFilter"))){
        		  whereQueryBuffer.append(" AUDIT_STATUS is null ");
        	  }
        	  else{
        		  whereQueryBuffer.append(" AUDIT_STATUS = '"+params.getParam("HDSAuditFilter")+"' ");
        	  }
          }
          
          if (applyCsFilter.equals("true")) {
				 whereQueryBuffer.append(DmsQueries.AND_EXPRESSION);
				whereQueryBuffer.append("HDSDATALST.RMS_DOCUMENT_ID IS NULL");
		  }
          
          nodeRight.close();
  		  dbUtil.close();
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
     
     public StringBuffer buildCustomQuery(StringBuffer queryBuffer, String nodeId) throws SQLException {
    	 StringBuffer query = new StringBuffer();
    	 DBUtil dbUtil = new DBUtil(DMSService.DBName);
    	 DBUtil dbPortalUtil = new DBUtil();
    	 hdsNodeRightExt nodeRight = new hdsNodeRightExt(dbUtil, null);
    	 String dPortalSchema = "";
		 try 
		 {
			 boolean isSqlServer = dbPortalUtil.getJDBCDriverInfo().isSqlServer();
			 if(isSqlServer)
			 	dPortalSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "")+".";
			 else
				dPortalSchema = dbPortalUtil.getDBShema();
			 
	    	 query.append(DmsQueries.UNION);
	    	 String queryBufferString = queryBuffer.toString();
	    	 queryBufferString = queryBufferString.replace(", 0 as CUSTOM_PERMISSION ", ", 1 as CUSTOM_PERMISSION ");
	    	 queryBufferString = queryBufferString.replace(", 0 as RECORD_PERMISSION_DKEY ", ", DOP.HOR_DKEY as RECORD_PERMISSION_DKEY ");
	    	 queryBufferString = queryBufferString.replace(" WHERE ", " ");
	    	 query.append(queryBufferString);
	    	 query.append(" INNER JOIN V_DMS_OBJECT_PERMISSIONS DOP ");
	    	 query.append(" ON DOP.HOR_OBJDKEY = HDSDATALST.OBJ_DKEY ");
	    	 query.append(DmsQueries.WHERE_EXPRESSION);
	    	 query.append(" DOP.HOR_NODEID = '"+ nodeId +"'");					
	    	 query.append(DmsQueries.AND_EXPRESSION);	
	    	 query.append(" HDSDATALST.NODE_ID = '"+ nodeId +"'");					
	    	 query.append(DmsQueries.AND_EXPRESSION); 
			 query.append(DmsQueries.OPENING_BRACKET);
			 query.append(DmsQueries.OPENING_BRACKET);
			 query.append(" DOP.ACTOR_NAME = '"+CurrentESSession.getUserCode()+"' and DOP.ACTOR_TYPE='USER'");
			 query.append(DmsQueries.CLOSING_BRACKET);
	    	 query.append(DmsQueries.OR_EXPRESSION);
			 query.append(DmsQueries.OPENING_BRACKET);
			 query.append(" DOP.ACTOR_NAME = ( SELECT NAME FROM "+dPortalSchema+".CSROLE WHERE DKEY = '"+ CurrentESSession.getAttributeString("dmsUserDefaultDepartmentId", "") +"') and DOP.ACTOR_TYPE='ROLE'");
			 query.append(DmsQueries.CLOSING_BRACKET);
			 query.append(DmsQueries.CLOSING_BRACKET);
	    	 query.append(DmsQueries.AND_EXPRESSION);
	    	 query.append(" DOP.DATEDELET IS NULL ");					
	    	 query.append(DmsQueries.AND_EXPRESSION);
	    	 query.append(" DOP.USERDELET IS NULL ");					
			 if (nodeRight.getArrayRights(String.valueOf(nodeId), false)[8]) {
				 	query.append(DmsQueries.AND_EXPRESSION);
				 	query.append(
							MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsDataLstTable, hdsTools.T_HDSDATALST.USERCREAT));
				 	query.append(DmsQueries.NOT_EQUAL_EXPRESSION);
				 	query.append(DmsQueries.SIMPLE_QUOTE);
				 	query.append(CurrentESSession.getUserCode());
				 	query.append(DmsQueries.SIMPLE_QUOTE);
			 }
			 
			 if (nodeRight.getArrayRights(String.valueOf(nodeId), false)[9]) {
				 query.append(DmsQueries.AND_EXPRESSION);
				 query.append(DmsQueries.OPENING_BRACKET);
				 query.append(
						 MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsDataLstTable, hdsTools.T_HDSDATALST.CREATED_BY_DEPT));
				 query.append(DmsQueries.NOT_EQUAL_EXPRESSION);
				 query.append(DmsQueries.SIMPLE_QUOTE);
				 query.append(CurrentESSession.getAttribute("dmsUserDefaultDepartmentId"));
				 query.append(DmsQueries.SIMPLE_QUOTE);
				 query.append(DmsQueries.OR_EXPRESSION);
				 query.append(
						 MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsDataLstTable, hdsTools.T_HDSDATALST.CREATED_BY_DEPT));
				 query.append(DmsQueries.NOT_EXPRESSION);
				 query.append(DmsQueries.IN_EXPRESSION);
				 query.append(DmsQueries.OPENING_BRACKET);
				 query.append(new DocumentTypePrivilegeDbo().getPvgRoleLstByDocTypeId(String.valueOf(nodeId)));
				 query.append(DmsQueries.CLOSING_BRACKET);
				 query.append(DmsQueries.CLOSING_BRACKET);
			}
		 }catch (DMSException e) {
			e.printStackTrace();
		 }
		 catch (Exception e) {
				e.printStackTrace();
		 }
		 finally {
			if(dbUtil != null)
			{
				nodeRight.close();
				dbUtil.close();
			}
			if(dbPortalUtil != null)
				dbPortalUtil.close();
		 }
    	 return query;
     }
}