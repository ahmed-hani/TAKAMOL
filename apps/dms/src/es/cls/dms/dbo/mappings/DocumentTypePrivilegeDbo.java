package es.cls.dms.dbo.mappings;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.XML;

import es.cls.DMSGetData;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.TableAPI;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.exception.DMSException;
import es.cls.dms.service.DMSService;

public class DocumentTypePrivilegeDbo {
	@SuppressWarnings({ "resource", "deprecation" })
	public static JSONArray getDocTypeByOrganizationId(String orgId) throws Exception {
		DMSService dmsService = null;
		DBUtil dbUtil = null;
		ResultSet rs = null;
		JSONArray jsonRet = null;
		JSONObject jObj = null;
		String sqlQuery = "";
		try {
			dmsService = (DMSService) clsStaticData.getService("dms");
			dbUtil = new DBUtil(dmsService.getDMSDBName());
			jsonRet = new JSONArray();
			sqlQuery = "select dnp.*,HDSNODE.NAME as DOCTYPE_NAME "
					+ "from V_DMS_NODE_PERMISSIONS dnp "
					+ "inner join HDSNODE "
					+ "on HDSNODE.DKEY = dnp.HNR_NODEID "
					+ "where dnp.ACTOR_ID = " + orgId;
			rs = dbUtil.execQuery(sqlQuery);
			while (rs.next()) {
				jObj = new JSONObject();
				jObj.put("docTypeId", rs.getInt("HNR_NODEID"));
				jObj.put("docTypeName", rs.getString("DOCTYPE_NAME"));
				jsonRet.put(jObj);
			}
		}catch(Exception e){
			System.out.println(e);
		}finally {
			DBUtil.close(dbUtil);
			DBUtil.closeRS(rs);
		}
		return jsonRet;
	}
	public static String insertDocPrivilege(String fromOrg,String toOrg,String catId) throws Exception {
		DMSService dmsService = null;
		Hashtable<String, Object> docTypPrivHash = new Hashtable<String, Object>();
		
		try {
			dmsService = (DMSService) clsStaticData.getService("dms");
			
			Record docTypPrivRecord = new Record(dmsService.getDMSDBName() ,"DOCUMENT_TYPES_PRIVILEGES");
			docTypPrivHash.put("ORGANIZATION_ID", fromOrg);
			docTypPrivHash.put("DOCTYPE_ID", catId);
			docTypPrivHash.put("PRIVILEGED_ORGANIZATION_ID", toOrg);
			
			docTypPrivRecord.addRecord(docTypPrivHash, new UpdateLinksAndFT());
			docTypPrivRecord.execute(new UpdateLinksAndFT());
			
			return "success";
		}catch(Exception e){
			clsStaticData.tra.error(e.getMessage());
		}
		return "fail";
	}
	public static String deleteDocPrivilegeById(String privilegeId) throws Exception {
		DMSService dmsService = null;
		DBUtil dbUtil = null;
		ResultSet rs = null;
		JSONArray jsonRet = null;
		JSONObject jObj = null;
		String sqlQuery = "";
		try {
			dmsService = (DMSService) clsStaticData.getService("dms");
			dbUtil = new DBUtil(dmsService.getDMSDBName());
			jsonRet = new JSONArray();
			sqlQuery = "delete from DOCUMENT_TYPES_PRIVILEGES where PRIVLIGES_ID IN("+privilegeId+")";
			rs = dbUtil.execQuery(sqlQuery);
			return "1";
		}catch(Exception e){
			System.out.println(e);
		}finally {
			DBUtil.close(dbUtil);
			DBUtil.closeRS(rs);
		}
		return "0";
	}
	
	public static Map<String, String> getPvgRoleLstByTblName() throws DMSException {
		// TODO Auto-generated method stub
		Map<String, String> roleLstTableMap = new HashMap<String, String>();
		String defaultDptId = CurrentESSession.getAttributeString("dmsUserDefaultDepartmentId", "1");

		/*
		 * if(defaultDptId != null && defaultDptId.isEmpty()) {
		 * 
		 * }
		 */

		DMSService dmsService = null;
		DBUtil dbUtil = null;
		ResultSet rs = null;
		String ret = "";
		String sqlQuery = "";
		String tableId = StringUtils.EMPTY;
		String roleList = StringUtils.EMPTY;
		try {
			dmsService = (DMSService) clsStaticData.getService("dms");
			dbUtil = new DBUtil(dmsService.getDMSDBName());
			boolean isSqlServer = dbUtil.getJDBCDriverInfo().isSqlServer();
			
			if(isSqlServer){
				sqlQuery = " SELECT TOP 1000000 WITH TIES CT.TABLE_ID, NULL AS ROLELIST"
						  + " FROM dbo.DOCUMENT_TYPES_PRIVILEGES  AS DTP, dbo.DMS_CTTYPE2  AS CT, dbo.DMSNODE_CTTYPE2  AS NCT"
						  + " WHERE DTP.DOCTYPE_ID = NCT.NODE_ID AND "
						  + " NCT.CONTENTTYPE_ID = CT.DKEY AND "
						  + " DTP.PRIVILEGED_ORGANIZATION_ID = "+ defaultDptId
						  + " GROUP BY CT.TABLE_ID"
						  + " ORDER BY CT.TABLE_ID";
			}
			else{
				sqlQuery = "select ct.TABLE_ID,listagg(dtp.ORGANIZATION_ID,',') within group (order by dtp.ORGANIZATION_ID) as ROLELIST  "
						+ " from DOCUMENT_TYPES_PRIVILEGES dtp, DMS_CTTYPE2 ct, DMSNODE_CTTYPE2 nct "
						+ " where dtp.doctype_id = nct.node_id "
						+ " and nct.contenttype_id = ct.dkey "
						+ " and dtp.PRIVILEGED_ORGANIZATION_ID = "+ defaultDptId
						+ " GROUP BY ct.TABLE_ID "
						+ " ORDER BY ct.TABLE_ID  ";
			}
			
			rs = dbUtil.execQuery(sqlQuery);
			while (rs.next()) {
				tableId = rs.getString(2);
				roleList = rs.getString(1);
				if(roleLstTableMap == null )
				{
					roleLstTableMap = new HashMap<String, String>();
				}
				if(roleLstTableMap != null && !roleLstTableMap.containsKey(DmsStaticData.getInstance().getDmsTablesMap().get( tableId).getTableName()))
				{
					roleLstTableMap.put(DmsStaticData.getInstance().getDmsTablesMap().get( tableId).getTableName(), roleList);
				}
				
			}
		} catch (Exception e) {
			clsStaticData.tra.fatal(e.getMessage());
			throw new DMSException(e.getMessage());
		} finally {
			if (null != rs)
				DBUtil.closeRS(rs);
			if (dbUtil != null)
				DBUtil.close(dbUtil);

		}

		return roleLstTableMap;
	}
	
	public static String getPvgRoleLstByDocTypeId(String docTypeId) throws DMSException {
		// TODO Auto-generated method stub
		Map<String, String> roleLstTableMap = new HashMap<String, String>();
		String defaultDptId = CurrentESSession.getAttributeString("dmsUserDefaultDepartmentId", "0");

		DMSService dmsService = null;
		DBUtil dbUtil = null;
		ResultSet rs = null;
		String ret = "";
		String sqlQuery = "";
		String tableId = StringUtils.EMPTY;
		String roleList = StringUtils.EMPTY;
		String roleListString = StringUtils.EMPTY;
		try {
			dmsService = (DMSService) clsStaticData.getService("dms");
			dbUtil = new DBUtil(dmsService.getDMSDBName());
			boolean isSqlServer = dbUtil.getJDBCDriverInfo().isSqlServer();

			if(isSqlServer){
				sqlQuery = " SELECT TOP 1000000 WITH TIES CT.TABLE_ID, NULL AS ROLELIST"
						  + " FROM dbo.DOCUMENT_TYPES_PRIVILEGES  AS DTP, dbo.DMS_CTTYPE2  AS CT, dbo.DMSNODE_CTTYPE2  AS NCT"
						  + " WHERE DTP.DOCTYPE_ID = NCT.NODE_ID AND "
						  + " NCT.CONTENTTYPE_ID = CT.DKEY AND "
						  + " DTP.PRIVILEGED_ORGANIZATION_ID = "+ defaultDptId
						  + " AND DTP.DOCTYPE_ID = "+docTypeId
						  + " GROUP BY CT.TABLE_ID"
						  + " ORDER BY CT.TABLE_ID";
			}
			else{
				sqlQuery = "select ct.TABLE_ID,listagg(dtp.ORGANIZATION_ID,',') within group (order by dtp.ORGANIZATION_ID) as ROLELIST  "
						+ " from DOCUMENT_TYPES_PRIVILEGES dtp, DMS_CTTYPE2 ct, DMSNODE_CTTYPE2 nct "
						+ " where dtp.doctype_id = nct.node_id "
						+ " and nct.contenttype_id = ct.dkey "
						+ " and dtp.PRIVILEGED_ORGANIZATION_ID = "+ defaultDptId
						+ " and dtp.DOCTYPE_ID = "+ docTypeId
						+ " GROUP BY ct.TABLE_ID "
						+ " ORDER BY ct.TABLE_ID  ";
			}
			
			rs = dbUtil.execQuery(sqlQuery);
			if(rs.next()) {
				while (rs.next()) {
					tableId = rs.getString(1);
					roleList = rs.getString(2);
					if(roleLstTableMap == null ){
						roleLstTableMap = new HashMap<String, String>();
					}
					if(roleLstTableMap != null && !roleLstTableMap.containsKey(DmsStaticData.getInstance().getDmsTablesMap().get( tableId).getTableName())){
						roleListString += "'" + roleList + "',";
						roleLstTableMap.put(DmsStaticData.getInstance().getDmsTablesMap().get( tableId).getTableName(), roleList);
					}
				}
				if (roleListString != null && roleListString.length() > 0) {
					roleListString = roleListString.substring(0, roleListString.length() - 1);
			    }else{
					roleListString = "''";
			    }
			}else {
				roleListString = "''";
			}
		} catch (Exception e) {
			clsStaticData.tra.fatal(e.getMessage());
			throw new DMSException(e.getMessage());
		} finally {
			if (null != rs)
				DBUtil.closeRS(rs);
			if (dbUtil != null)
				DBUtil.close(dbUtil);
		}
		return roleListString;
	}

	public static JSONObject getGrid(String tableName, String filterConditions, clsParams params) throws Exception
    {
//         String tableName = "V_DOCUMENT_TYPES_PRIVILEGES";
         int totalNumberOfRecords = 0;
         int nbRecords = 0;
         
         JSONObject finalRet = new JSONObject();
         JSONObject retObject = new JSONObject();
         
         TableAPI tbApi = new TableAPI(DMSService.DBName , tableName);
         JSONObject tableHeads = DMSGetData.geNodeContentTypeMinHeaders(tbApi.getTable().getTableID());
         JSONArray headers = tableHeads.getJSONArray("ColumnsHeader");
         
         int column = Integer.valueOf(params.getParam("order[0][column]"));
         String orderBycolumnName = params.getParam("columns[" + column + "][data]");
         String dir = params.getParam("order[0][dir]");
         
         TreeMap<String, String[]> extraParams = null;
         if (column >= 2)
         {
              
              extraParams = new TreeMap<String, String[]>();
              
              extraParams.put("OrderBy" , new String[] {
                        orderBycolumnName });
              extraParams.put("SortType" , new String[] {
                        dir });
              
         }
         //filterConditions += " USERCODE ='"+CurrentESSession.getUserCode()+"'";
         String resJson = DMSGetData.getTableXMLData(tableName , filterConditions , params , extraParams , false , null);
         
         JSONObject xmlJson = XML.toJSONObject(resJson.trim());
         
         String currtotalNumberOfRecords = xmlJson.getJSONObject(tableName).get("RecordCount").toString();
         totalNumberOfRecords = Integer.valueOf(totalNumberOfRecords) + Integer.valueOf(currtotalNumberOfRecords);
         
         nbRecords = Integer.valueOf(xmlJson.getJSONObject(tableName).get("NumberOfRecords").toString());
         
         JSONArray records = new JSONArray();
         if (nbRecords != 0)
         {
              if (nbRecords > 1)
                   records = xmlJson.getJSONObject(tableName).getJSONArray("record");
              else
              {
                   
                   records.put(xmlJson.getJSONObject(tableName).getJSONObject("record"));
              }
         }
         
         if (nbRecords > 0)
         {
              for (int recordNb = 0; recordNb < records.length(); recordNb++)
              {
                   
                   JSONObject header = null;
                   String value = "";
                   boolean hidden;
                   
                   retObject = new JSONObject();
                   for (int i = 0; i < headers.length(); i++)
                   {
                        header = headers.getJSONObject(i);
                        value = header.getString("Value");
                        hidden = Boolean.valueOf(header.getString("Hidden"));
                        if (header.has("is") && !hidden)
                        {
                             if (records.getJSONObject(recordNb).getJSONObject(value).has("content"))
                             {
                                  
                                  retObject.put(value , records.getJSONObject(recordNb).getJSONObject(value).getString("content"));
                             }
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

}
