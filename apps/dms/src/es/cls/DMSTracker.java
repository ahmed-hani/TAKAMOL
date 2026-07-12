package es.cls;

import java.sql.ResultSet;
import java.util.Date;
import org.json.JSONArray;
import org.json.JSONObject;
import com.ibm.icu.util.Calendar;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.dms.baseclass.DMSBaseClass;
import es.cls.dms.dbo.Route;
import es.cls.dms.service.DMSService;

public class DMSTracker extends DMSBaseClass
{
     
     public DMSTracker()
     {
     }
     
     public JSONObject getJsonData(String routeId)
     {
    	  JSONObject ret = null;
          try
          {
        	  String firstDkey = SqlTool.selectOneString(DMSService.DBName , "SELECT DKEY FROM DMSROUTE WHERE ROUTE_PARENT_ID = 0 and DOC_ID = '" + routeId + "'");
              ret = toJson(firstDkey);
          }
          catch (Exception e) {
        	  e.printStackTrace();
			// TODO: handle exception
		  }
          return ret;
     }
     
     public String getIcon(Route r)
     {
          /**
           * icon-Root icon-Overdue icon-NotReceived icon-Closed icon-Received icon-Hold
           */
          String iconCls = "";
          if (r.getStringAttribute("ROUTE_PARENT_ID" , "").equals("0"))
          {
               iconCls = "icon-Root";
          }
          else
          {
               String status = r.getStringAttribute("STATUS" , "").toLowerCase();
               Date dueDate = null;
               try
               {
                    String duedate = r.getStringAttribute("EXPIERY_DATE" , "");
                    dueDate = clsStaticData.dfVDF.parse(duedate);
               }
               catch (Exception e)
               {
                    
               }
               
               boolean overdue = dueDate != null && dueDate.getTime() < Calendar.getInstance().getTimeInMillis();
               
               switch (status) {
                    case "closed":
                         iconCls = "icon-closed";
                         break;
                    case "replied_on":
                         iconCls = "icon-closed";
                         break;
                    case "reply":
                         iconCls = "icon-root";
                         break;
                    case "hold":
                         iconCls = "icon-hold";
                         break;
                    case "inbox":
                         iconCls = overdue ? "icon-overdue" : "icon-notreceived";
                         
                         break;
                    case "new":
                         iconCls = overdue ? "icon-overdue" : "icon-received";
                         break;
               }
          }
          return iconCls;
     }
     
     public String getNodeColor(Route r)
     {
          String color = "";
          if (r.getStringAttribute("ROUTE_PARENT_ID" , "").equals("0"))
          {
               color = "colorRoot";
          }
          else
          {
               
               color = "colorBlue";
          }
          return color;
     }
     
     /*
      * this.isRoot = attributes[0]; this.from = attributes[1]; this.to = attributes[2]; this.purpose = attributes[3]; this.sendDate = attributes[4]; this.closeDate = attributes[5]; this.status = attributes[5]; this.expiryDate = attributes[6]; this.color = attributes[7]; this.status = attributes[8];
      */
     public JSONObject toJson(Route r, String routeTrack) throws Exception
     {
          JSONObject ret = new JSONObject();
          // String icon = getIcon(r);
          // String color = getNodeColor(r);
          
          ret.put("id" , r.getStringAttribute(Route.Table.DKEY , ""));
          
          String name = "";
          String from = "";
          String to = "";
//          UserAPI uapi = new UserAPI(r.getStringAttribute(Route.Table.ROUTE_FROM , ""));
//          from = uapi.getUser().getUserFirstName() + " " + uapi.getUser().getUserLastName();
//          uapi = new UserAPI(r.getStringAttribute(Route.Table.ROUTE_TO , ""));
//          to = uapi.getUser().getUserFirstName() + " " + uapi.getUser().getUserLastName() + "/" + uapi.getUser().getUserCode();
          from = r.getStringAttribute(Route.Table.ROUTE_FROM , "");
          to = r.getStringAttribute(Route.Table.ROUTE_TO , "");
          // "True~Mohammad ABBOUD~Mariana Haddad\\mha~For
          // Approval~18/08/2016~Closed~8/31/2016 12:00:00
          // AM~colorToUser~icon-closed"
          name = ((r.getStringAttribute(Route.Table.ROUTE_PARENT_ID , "").equals("0")) ? "True" : "False") + "~" + from + "~" + to + "~"
                    + r.getStringAttribute(Route.Table.PURPOSE_NAME , "") + "~~~" + r.getStringAttribute(Route.Table.EXPIERY_DATE , "") + "~"
                    + "colorToUser" + "~icon-" + r.getStringAttribute(Route.Table.STATUS , "").toLowerCase();
          ret.put("name" , name);
          JSONArray arr = new JSONArray();
          
          String nextRID = SqlTool.selectOneString(DMSService.DBName , "SELECT DKEY FROM DMSROUTE WHERE ROUTE_PARENT_ID="
                    + r.getStringAttribute(Route.Table.DKEY , "") + " and ROUTE_TRACK='" + routeTrack + "'");
          if (nextRID != null)
          {
               Route nextR = new Route(nextRID);
               arr.put(toJson(nextR , routeTrack));
          }
          ret.put("data" , new JSONArray());
          ret.put("children" , arr);
          return ret;
     }
     
     public JSONObject toJson(String routeId) throws Exception
     {
    	 JSONObject ret = new JSONObject();
    	 DBUtil dbUtil = null;
    	 DBUtil dbUtilPortal = null;
    	 String firstTrackingRouteID = null;
    	 JSONArray arr = new JSONArray();
    	 try
         {
              dbUtil = new DBUtil(DMSService.DBName);
              dbUtilPortal = new DBUtil();
              String language = CurrentESSession.getAttributeString("language1", "");
              String name = "";
              String from = "";
              String to = "";
              String dPortalSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "");              
              String sqlQuery = " SELECT V_DMSROUTE.NODE_ID, V_DMSROUTE.CODE, V_DMSROUTE.PERMISSION, V_DMSROUTE.DKEY, V_DMSROUTE.DOC_ID, V_DMSROUTE.TABLE_NAME " 
     				 + " ,(select UV.USERNAME"+language+" from "+dPortalSchema+"..CSUSERVIEW UV where V_DMSROUTE.ROUTE_FROM COLLATE Latin1_General_CI_AS = UV.USERCODE COLLATE Latin1_General_CI_AS) ROUTE_FROM "
     				 + " ,(select UV.USERNAME"+language+" from "+dPortalSchema+"..CSUSERVIEW UV where V_DMSROUTE.ROUTE_TO COLLATE Latin1_General_CI_AS = UV.USERCODE COLLATE Latin1_General_CI_AS) ROUTE_TO "
     				 + " ,(select name_"+language+" from "+dbUtil.getDBShema()+".DMS_ROUTE_PURPOSE where dkey = V_DMSROUTE.PURPOSE ) PURPOSE_NAME "
     				 + " ,V_DMSROUTE.EXPIERY_DATE, V_DMSROUTE.DOC_URI ,V_DMSROUTE.ROUTE_TRACK "
     				 + " ,V_DMSROUTE.ROUTE_COMMENTS ,V_DMSROUTE.ROUTE_PARENT_ID ,V_DMSROUTE.PURPOSE,V_DMSROUTE.STATUS "
     				 + " ,V_DMSROUTE.DESCRIPTION ,V_DMSROUTE.TABLENAME ,V_DMSROUTE.CNTNTID ,V_DMSROUTE.USERCREAT,V_DMSROUTE.DATECREAT ,V_DMSROUTE.DATEMODIF  "
     				 + " FROM V_DMSROUTE where DKEY= " + routeId;
              
              ResultSet rs = dbUtil.execQueryPrepareStatement("DMSROUTE", sqlQuery, null, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
              while (rs.next())
              {
                   if (rs.getString(Route.Table.ROUTE_PARENT_ID).equals("0"))
                        firstTrackingRouteID = rs.getString(Route.Table.DKEY);
                   else
                        firstTrackingRouteID = rs.getString(Route.Table.ROUTE_TRACK);

                   
                   ret.put("id" , rs.getString(Route.Table.DKEY));
                   
                   name = "";
                   from = "";
                   to = "";
                   
                   from = rs.getString(Route.Table.ROUTE_FROM);
                   to = rs.getString(Route.Table.ROUTE_TO);
                   name = ((rs.getString(Route.Table.ROUTE_PARENT_ID).equals("0")) ? "True" : "False") + "~" + from + "~" + to + "~"
                             + rs.getString(Route.Table.PURPOSE_NAME) + "~~~" + rs.getString(Route.Table.EXPIERY_DATE) + "~"
                             + "colorToUser" + "~icon-" + rs.getString(Route.Table.STATUS).toLowerCase();
                   
                   ret.put("name" , name);
                   arr = new JSONArray(); 
                   
                   String nextRID = SqlTool.selectOneString(DMSService.DBName , "SELECT DKEY FROM DMSROUTE WHERE ROUTE_PARENT_ID="
                           + rs.getString(Route.Table.DKEY) + " and ROUTE_TRACK='" + firstTrackingRouteID + "'");
                 if (nextRID != null)
                 {
                      arr.put(toJson(nextRID));
                 }
                 ret.put("data" , new JSONArray());
                 ret.put("children" , arr);
              }
         }
         catch (Exception e) {
       	  e.printStackTrace();
			// TODO: handle exception
		  }
         finally
         {
              DBUtil.close(dbUtil);
         }
    	 
    	 return ret; 
     }
}
