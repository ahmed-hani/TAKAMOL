package es.cls.dms.dbo.mappings;

import java.sql.ResultSet;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;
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
import es.cls.core.tools.SqlTool;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.service.DMSService;

public class AttachmentTypeDbo  implements DmsQueries{
	
	public static String insertUpdateAttachmentType(String attachmentTypeId,String typeEN,String typeAR, String description) throws Exception {
		DMSService dmsService = null;
		Hashtable<String, Object> attType = new Hashtable<String, Object>();
		try 
		{
			dmsService = (DMSService) clsStaticData.getService("dms");
			
			Record attRec = new Record(dmsService.getDMSDBName() ,"DMS_ATTACHMENT_TYPE");
			if(!attachmentTypeId.equals("new"))
				attType.put("#ukvalue#", attachmentTypeId);
			attType.put("TYPE_EN", typeEN);
			attType.put("TYPE_AR", typeAR);
			attType.put("DESCRIPTION", description);
			
			attRec.addRecord(attType, new UpdateLinksAndFT());
			attRec.execute(new UpdateLinksAndFT());
			return "success";
		}catch(Exception e){
			clsStaticData.tra.error(e.getMessage());
		}
		return "fail";
	}
	
	public static String deleteAttachmentType(String attachmentTypeId) throws Exception {
		DMSService dmsService = null;
		try 
		{
			dmsService = (DMSService) clsStaticData.getService("dms");
			SqlTool.execute(dmsService.getDMSDBName(), "delete from DMS_ATTACHMENT_TYPE_NODE where ATT_TYPE_ID = " + attachmentTypeId);
			SqlTool.execute(dmsService.getDMSDBName(), "delete from DMS_ATTACHMENT_TYPE where DKEY = " + attachmentTypeId);
			return "success";
		}
		catch(Exception e){
			clsStaticData.tra.error(e.getMessage());
		}
		return "fail";
	}
	
	public static String deleteDocPrivilegeById(String privilegeId) throws Exception {
		DMSService dmsService = null;
		DBUtil dbUtil = null;
		ResultSet rs = null;
		JSONArray jsonRet = null;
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
	
	 public JSONObject getNodeProfilePermissionList(String attachmentType) throws Exception
     {
         JSONObject dataItem = null;
         JSONObject aaDataObject = null;
		  DMSService dmsService = null;
		  DBUtil dbUtil = null;
          ResultSet rs = null;
          int nbRecords = 0;
          
          try
          {
        	  dmsService = (DMSService) clsStaticData.getService("dms");
        	  dbUtil = new DBUtil(dmsService.getDMSDBName());
              String sqlQuery = "select (case when tn.dkey is not null then 1 else 0 end) as CHECKI, v.node_id DKEY, v.node_name , v.hdsprofile  "
                   		+ " from V_DMS_NODE_PROFILE v left join dms_attachment_type_node tn on v.node_id = tn.node_id and tn.att_type_id = " + attachmentType;
  			  rs = dbUtil.execQuery(sqlQuery);
  			  aaDataObject = new JSONObject();
              while (rs.next())
              {
            	  dataItem = new JSONObject();
            	  dataItem.put("CHECKI", rs.getString("CHECKI"));
            	  dataItem.put("DKEY", rs.getString("DKEY"));
            	  dataItem.put("NODE_NAME", rs.getString("NODE_NAME"));
            	  dataItem.put("HDSPROFILE", rs.getString("HDSPROFILE"));
            	  nbRecords++;
            	  aaDataObject.append("aaData" , dataItem);
              }
              if (nbRecords == 0)
              {
                   aaDataObject.put("aaData" , new JSONObject());
              }
              aaDataObject.put("iTotalRecords" , nbRecords);
              aaDataObject.put("iTotalDisplayRecords" , nbRecords);
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
          }
          finally
          {
        	  if (null != rs)
  				DBUtil.closeRS(rs);
  			  if (dbUtil != null)
  				DBUtil.close(dbUtil);
          }
          return aaDataObject;
     }

	public static JSONObject getGrid(String tableName, String filterConditions, clsParams params) throws Exception
    {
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
              extraParams.put("OrderBy" , new String[] {orderBycolumnName});
              extraParams.put("SortType" , new String[] {dir });
              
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

	public static JSONObject getRecord(String attachmentTypeId) {
		DMSService dmsService = null;
		Map<String, String> res = new HashMap<String, String>();
		JSONObject jsonRet 	= new JSONObject();
		
		try {
			dmsService = (DMSService) clsStaticData.getService("dms");
			SqlTool.selectOneRecordToMap(dmsService.getDMSDBName() ,"select * from DMS_ATTACHMENT_TYPE where dkey ="+attachmentTypeId, res);
			jsonRet.put("TYPE_AR", res.get("TYPE_AR"));
			jsonRet.put("TYPE_EN", res.get("TYPE_EN"));
			jsonRet.put("DESCRIPTION", res.get("DESCRIPTION"));
			
		}catch(Exception e){
			clsStaticData.tra.error(e.getMessage());
		}
		return jsonRet;
	}

	public boolean savePermission(String attachmentType, String deleteTypes, String insertTypes) {
		DBUtil dbUtil = null;
        JSONArray insertArray = null;
        JSONArray deleteArray = null;
        StringBuffer deleteQuery = null;
        StringBuffer insertQuery = null;
        
        try
        {
        	deleteArray = new JSONArray(deleteTypes);
        	insertArray = new JSONArray(insertTypes);
        	dbUtil = new DBUtil(DMSService.DBName);
            deleteQuery = new StringBuffer("DELETE FROM DMS_ATTACHMENT_TYPE_NODE WHERE ATT_TYPE_ID = " + attachmentType 
            		 + " AND NODE_ID IN (");
             
            for (int i = 0; i < deleteArray.length(); i++)
            {
            	deleteQuery.append(deleteArray.getString(i));
                deleteQuery.append(",");
            }
            deleteQuery.replace(deleteQuery.length() - 1 , deleteQuery.length() , " )");
             
            insertQuery = new StringBuffer("INSERT INTO DMS_ATTACHMENT_TYPE_NODE (ATT_TYPE_ID, NODE_ID)");
            insertQuery.append(MessageFormat.format(GENERAL_SELECT , "'" + attachmentType + "', NODE_ID"));
            insertQuery.append("V_DMS_NODE_PROFILE WHERE NODE_ID IN (");
             
            for (int i = 0; i < insertArray.length(); i++)
            {
	            insertQuery.append(insertArray.getString(i));
	            insertQuery.append(",");
            }
            insertQuery.replace(insertQuery.length() - 1 , insertQuery.length() , " )");
             
            if (insertArray.length() > 0)
            	dbUtil.execInsert(insertQuery.toString());
            if (deleteArray.length() > 0)
                dbUtil.executeUpdate(deleteQuery.toString());
            return true;
        }
        catch (Exception e)
        {
             clsStaticData.tra.error(e.getMessage());
             return false;
        }
        finally
        {
             dbUtil.close();
        }
	}
}