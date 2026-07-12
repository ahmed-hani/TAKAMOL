/**
 * 
 */
package es.cls.dms.baseclass;

import java.sql.ResultSet;
import java.util.TreeMap;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.XML;

import es.cls.DMSGetData;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.TableAPI;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.dbo.DMSObject;
import es.cls.dms.dbo.Route;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.doc.ESDocAPI;

/**
 * @author ara
 *
 */
public class DMSRouteManager {
    public boolean closeRoute(String routeId, String comment, clsParams params, String userCode) throws Exception
    {
         boolean success = false;
         try
         {
              DBObject dbO = new DBObject(DMSService.DBName , Route.Table.TableName , routeId , false,null);
              if (!("CLOSED".equals(dbO.getAttribute(Route.Table.STATUS).toString())))
              {
                   dbO.setAttribute(Route.Table.ROUTE_COMMENTS , dbO.getStringAttribute("ROUTE_COMMENTS" , "") + "<br/>Reply<br/>� " + comment);// �
/*
                   DateFormat format = new SimpleDateFormat("yyyy-MM-dd");
                   String date = format.format(new Date());
                   
                   
                   java.sql.Date sqlDate = java.sql.Date.valueOf(date);*/
                   dbO.setAttribute(Route.Table.CLOSE_DATE , CurrentESSession.getAttribute("CreationTimestamp"));

                   dbO.setAttribute(Route.Table.STATUS , "CLOSED");
                   dbO.save();
                   success = true;
              }
         }
         catch (Exception e)
         {
              new DMSException(DMS_ERROR.ERRORROUTE , e);
         }
         
         return success;
    }
    
    public boolean replyRoute(String routeId, String purposeId, String purposeText, String comment, clsParams params, String userCode)
            throws Exception
  {
       boolean success = false;
       try
       {
            
            DBObject dbO = new DBObject(DMSService.DBName , Route.Table.TableName , routeId , false, null);
            if (!("CLOSED".equals(dbO.getAttribute(Route.Table.STATUS).toString())))
            {
                 dbO.setAttribute(Route.Table.STATUS , "REPLIED_ON");
                 dbO.save();
                 
                 DBObject dbO_reply = new DBObject(DMSService.DBName , Route.Table.TableName , null , false ,null);
                 
                 dbO_reply.setAttribute(Route.Table.DOC_ID , dbO.getStringAttribute(Route.Table.DOC_ID , ""));
                 
                 dbO_reply.setAttribute(Route.Table.EXPIERY_DATE , dbO.getStringAttribute(Route.Table.EXPIERY_DATE , ""));
                 dbO_reply.setAttribute(Route.Table.ROUTE_FROM , dbO.getStringAttribute(Route.Table.ROUTE_TO , ""));
                 dbO_reply.setAttribute(Route.Table.ROUTE_TO , dbO.getStringAttribute(Route.Table.ROUTE_FROM , ""));
                 
                 dbO_reply.setAttribute(Route.Table.STATUS , "REPLY");
                 dbO_reply.setAttribute(Route.Table.PURPOSE , dbO.getStringAttribute(Route.Table.PURPOSE , ""));
                 dbO_reply.setAttribute(Route.Table.PURPOSE_NAME , purposeText);
                 dbO_reply.setAttribute(Route.Table.ROUTE_COMMENTS ,
                           dbO.getStringAttribute(Route.Table.ROUTE_COMMENTS , "") + "<br/>Reply<br/>&#8226; " + comment);// �
                 // test<br/>Reply<br/>�
                 // asd<br/>Reply<br/>�
                 // asd
                 dbO_reply.setAttribute(Route.Table.ROUTE_PARENT_ID , dbO.getStringAttribute("DKEY" , ""));
                 dbO_reply.setAttribute(Route.Table.ROUTE_TRACK , ((dbO.getStringAttribute(Route.Table.ROUTE_PARENT_ID , "").equals("0"))
                           ? dbO.getStringAttribute(Route.Table.DKEY , "") : dbO.getStringAttribute(Route.Table.ROUTE_TRACK , "")));
                 dbO_reply.save();
                 success = true;
            }
            
       }
       catch (Exception e)
       {
    	   e.printStackTrace();
            new DMSException(DMS_ERROR.ERRORROUTE , e);
       }
       return success;
  }
  
  public JSONArray getRouteData(String routeId, clsParams _params, String _userCode) throws Exception
  {
       JSONArray retVal = new JSONArray();
       String userCode = _userCode;
       ResultSet rs = null;
       DBUtil dbUtil = null;
       DBUtil dbUtilPortal = null;
       
       try
       {
    	    dbUtilPortal = new DBUtil();
     	   String dPortalSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "");

            String dbName = DMSService.DBName;
            String language = CurrentESSession.getAttributeString("language1", "");
            if (dbUtil == null)
            {
            	dbUtil = new DBUtil(dbName);
            }
            
            String sqlQuery =
            	    " SELECT V_DMSROUTE.NODE_ID, V_DMSROUTE.CODE, V_DMSROUTE.PERMISSION, " +
            	    " V_DMSROUTE.DKEY, V_DMSROUTE.DOC_ID, V_DMSROUTE.TABLE_NAME " +

            	    " ,(select UV.USERNAME" + language +
            	    "   from " + dPortalSchema + "..CSUSERVIEW UV " +
            	    "   where V_DMSROUTE.ROUTE_FROM COLLATE Arabic_100_CI_AS " +
            	    "         = UV.USERCODE COLLATE Arabic_100_CI_AS) ROUTE_FROM " +

            	    " ,(select UV.USERNAME" + language +
            	    "   from " + dPortalSchema + "..CSUSERVIEW UV " +
            	    "   where V_DMSROUTE.ROUTE_TO COLLATE Arabic_100_CI_AS " +
            	    "         = UV.USERCODE COLLATE Arabic_100_CI_AS) ROUTE_TO " +

            	    " ,(select name_" + language +
            	    "   from " + dbUtil.getDBShema() + ".DMS_ROUTE_PURPOSE " +
            	    "   where dkey = V_DMSROUTE.PURPOSE ) PURPOSE_NAME " +

            	    " ,V_DMSROUTE.EXPIERY_DATE, V_DMSROUTE.DOC_URI, V_DMSROUTE.ROUTE_TRACK " +
            	    " ,V_DMSROUTE.ROUTE_COMMENTS, V_DMSROUTE.ROUTE_PARENT_ID, " +
            	    "  V_DMSROUTE.PURPOSE, V_DMSROUTE.STATUS " +
            	    " ,V_DMSROUTE.DESCRIPTION, V_DMSROUTE.TABLENAME, V_DMSROUTE.CNTNTID, " +
            	    "  V_DMSROUTE.USERCREAT, V_DMSROUTE.DATECREAT, V_DMSROUTE.DATEMODIF " +
            	    " FROM V_DMSROUTE where DKEY = " + routeId;

            
            rs = dbUtil.execQueryPrepareStatement("DMSROUTE" , sqlQuery , null , ResultSet.TYPE_SCROLL_INSENSITIVE , ResultSet.CONCUR_READ_ONLY);
            while (rs.next())
            {
                 JSONObject jo = new JSONObject();
                 jo.put("RouteId" , rs.getString("DKEY"));
                 // jo.put("RouteDocumentId" , rs.getString("TABLE_NAME") + "%%" + rs.getString("DOC_ID"));
                 // jo.put("RouteDocumentName" , new ESDoc(rs.getString("DOC_URI")).getDocName());
                 jo.put("RouteTo" , rs.getString("ROUTE_TO"));
                 jo.put("RouteToName" , rs.getString("ROUTE_TO"));
                 jo.put("PurposeId" , rs.getString("PURPOSE"));
                 jo.put("StatusId" , rs.getString("STATUS"));
                 jo.put("ExpieryDate" , rs.getString("EXPIERY_DATE"));
                 jo.put("Comment" , rs.getString("ROUTE_COMMENTS").replace("<br/>Reply<br/>", "<br/>" + clsStaticData.transKeyWord("Reply", language)+"<br/>"));
                 jo.put("RouteParentId" , rs.getString("ROUTE_PARENT_ID"));
                 // jo.put("", rs.getString("DOC_URI"));
                 jo.put("RouteFrom" , rs.getString("ROUTE_FROM"));
                 jo.put("RouteFromName" , rs.getString("ROUTE_FROM"));
                 jo.put("Creator" , _userCode);
                 jo.put("PurposeDisplayName" , rs.getString("PURPOSE_NAME"));
                 jo.put("StatusDisplayName" , "");
                 jo.put("RouteUniqueId" , rs.getString("DKEY"));
                 jo.put("RouteTrack" , ((rs.getString("ROUTE_TRACK").equalsIgnoreCase("0")) ? rs.getString("DKEY") : rs.getString("ROUTE_TRACK")));
                 jo.put("RoutingUserName" , "");
//               jo.put("CloseDate" , rs.getString("CLOSE_DATE"));
//               jo.put("SendDate" , rs.getString("CREATE_DATE"));
                 
                 retVal.put(jo);
                 
            }
       }
       finally
       {
            rs.close();
            DBUtil.closeRS(rs);
            DBUtil.close(dbUtil);
            DBUtil.close(dbUtilPortal);
       }
       return retVal;
  }
  
  public JSONObject getDynamicRoutes(String routeBox, String routeChoice, String _userCode, clsParams _params) throws Exception
  {
       String dbRName = "DMSROUTE";
       
       TableAPI tbApi = new TableAPI(DMSService.DBName , dbRName);
       JSONArray headers = new JSONArray();
       JSONObject tableHeads = DMSGetData.geNodeContentTypeMinHeaders(tbApi.getTable().getTableID());
       String profileCode = StringUtils.EMPTY;
       String Where = "STATUS!='REPLIED_ON'";
       int totalNumberOfRecords = 0;
       String iconActions , tableName , hdsDataLSTDkey;
       if (routeBox.equalsIgnoreCase("outbox"))
       {
            Where += " AND ROUTE_FROM='" + _userCode + "'";
            iconActions = "VisualTracking";
       }
       else
       {
            Where += " AND ROUTE_TO='" + _userCode + "' AND STATUS!='CLOSED'";
            iconActions = "RouteActions";
       }
       if (!routeChoice.equalsIgnoreCase("all"))
       {
            switch (routeChoice.toLowerCase()) {
                 case "new":
                      break;
                 case "replies":
                      break;
                 case "overdue":
                      break;
                 case "sent":
                      break;
                 case "closed":
                      break;
                 default:
                      break;
            }
            Where += " AND STATUS='" + routeChoice.toUpperCase() + "'";
       }
       JSONObject aaDataObject = new JSONObject();
       
       int column = Integer.valueOf(_params.getParam("order[0][column]"));
       String orderBycolumnName = _params.getParam("columns[" + column + "][data]");
       String dir = _params.getParam("order[0][dir]");
       
       TreeMap<String, String[]> extraParams = null;
       if (column >= 2)
       {
            
            extraParams = new TreeMap<String, String[]>();
            
            extraParams.put("OrderBy" , new String[] {
                      orderBycolumnName });
            extraParams.put("SortType" , new String[] {
                      dir });
            
       }
       
       String resJson = DMSGetData.getTableXMLData(dbRName , Where , _params , extraParams , false , null);
       JSONObject xmlJson = XML.toJSONObject(resJson.trim());
       String currtotalNumberOfRecords = xmlJson.getJSONObject(dbRName).get("RecordCount").toString();
       totalNumberOfRecords = Integer.valueOf(totalNumberOfRecords) + Integer.valueOf(currtotalNumberOfRecords);
       JSONArray records = new JSONArray();
       int nbRecords = Integer.valueOf(xmlJson.getJSONObject(dbRName).get("NumberOfRecords").toString());
       JSONObject aRecord = new JSONObject();
       if (nbRecords > 1)
            records = xmlJson.getJSONObject(dbRName).getJSONArray("record");
       else
       {
            if (nbRecords == 1)
                 records.put(xmlJson.getJSONObject(dbRName).getJSONObject("record"));
       }
       
       if (nbRecords > 0)
       {
            JSONObject header = null;
            String value = "";
            JSONObject recordData = null;
            JSONObject jo;
            for (int j = 0; j < records.length(); j++)
            {
                 jo = new JSONObject();
                 jo.put("RecordId" , "");
                 headers = tableHeads.getJSONArray("ColumnsHeader");
                 aRecord = records.getJSONObject(j);
                 for (int i = 0; i < headers.length(); i++)
                 {
                      header = headers.getJSONObject(i);
                      
                      value = header.getString("Value");
                      if (header.has("is"))
                      {
                           if (aRecord.has(value))
                                recordData = aRecord.getJSONObject(value);
                           
                           if (recordData.has("content"))
                                jo.put(value , aRecord.getJSONObject(value).getString("content"));
                           else
                                jo.put(value , "");
                      }
                 }
                 
                 jo.put("RouteId" , aRecord.getJSONObject("DKEY").getString("content"));
                 // jo.put("RouteDocumentId" , aRecord.getJSONObject("TABLE_NAME").getString("content") + "%%" + aRecord.getJSONObject("DOC_ID").getString("content"));
                 // jo.put("RouteDocumentName", new ESDoc(aRecord.getJSONObject("DOC_URI").getString("content")).getDocName());
                 hdsDataLSTDkey = aRecord.getJSONObject(Route.Table.DOC_ID).getString("content");
                 
                 
                 DMSObject object = new DMSDocumentManager().getObjectFromHds(hdsDataLSTDkey,profileCode);
                 ESDocAPI[] esDocs = object.getAttachedFiles();
                 
                 if (esDocs.length >= 1)
                 {
                      jo.put("RouteDocumentName" , esDocs[0].getLatestRevision().getURIGETDOCS());// THIS IS THE DOCUMENT URI
                      
                 }
                 
                 jo.put("RouteTo" , aRecord.getJSONObject("ROUTE_TO").getString("content"));
                 jo.put("RouteToName" , aRecord.getJSONObject("ROUTE_TO").getString("content"));
                 // jo.put("PurposeId" , aRecord.getJSONObject("PURPOSE").getString("content"));
                 jo.put("StatusId" , aRecord.getJSONObject("STATUS").getString("content"));
                 jo.put("ExpieryDate" , aRecord.getJSONObject("EXPIERY_DATE").getString("content"));
                 // jo.put("Comment" , aRecord.getJSONObject("ROUTE_COMMENTS").getString("content"));
                 jo.put("RouteParentId" , aRecord.getJSONObject("ROUTE_PARENT_ID").getString("content"));
                 // jo.put("", aRecord.getJSONObject("DOC_URI"));
                 jo.put("RouteFrom" , aRecord.getJSONObject("ROUTE_FROM").getString("content"));
                 jo.put("RouteFromName" , aRecord.getJSONObject("ROUTE_FROM").getString("content"));
                 jo.put("Creator" , _userCode);
                 // jo.put("PurposeDisplayName" , aRecord.getJSONObject("PURPOSE_NAME").getString("content"));
                 jo.put("StatusDisplayName" , "");
                 jo.put("RouteUniqueId" , aRecord.getJSONObject("DKEY").getString("content"));
                 jo.put("RouteTrack" , ((aRecord.getJSONObject("ROUTE_TRACK").getString("content").equalsIgnoreCase("0"))
                           ? aRecord.getJSONObject("DKEY").getString("content") : aRecord.getJSONObject("ROUTE_TRACK").getString("content")));
                 jo.put("RoutingUserName" , "");
                 jo.put("CloseDate" , "");
                 jo.put("SendDate" , "");
                 jo.put("icons" , iconActions);
                 jo.put("RoutingUserName" , "");
                 jo.put("CloseDate" , "");
                 jo.put("SendDate" , "");
                 
                 aaDataObject.append("aaData" , jo);
            }
       }
       
       if (nbRecords == 0)
       {
            aaDataObject.put("aaData" , new JSONObject());
            
       }
       aaDataObject.put("iTotalRecords" , nbRecords);
       aaDataObject.put("iTotalDisplayRecords" , totalNumberOfRecords);
       
       return aaDataObject;
  }
    
}
