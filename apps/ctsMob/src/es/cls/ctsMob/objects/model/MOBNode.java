package es.cls.ctsMob.objects.model;

import java.sql.ResultSet;
import java.util.List;

import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.objects.UserDelegation;
import es.cls.ctsc.objects.model.CTSGridRecord;
import es.cls.ctsc.objects.model.CTSNode;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.data.core.CoreDao;
import es.cls.services.CTSCService;

public class MOBNode {
	
	public JSONArray getUserNodes(String token, Element tree, String delegatedDepartment)
	  {
	    JSONArray jsonRet = null;
	    JSONObject jsonObject = null;
	    Element gChild = null;
	    String count = "";
	    String icon = "";
	    String view = "";
	    String nodeId = "";
	    String nodeText = "";
	    String nodeTextAr = "";
	    String parentIcon = "";
	    String parentName = "";
	    String parentNameF = "";
	    String filter = "";
	    String nodeNameF = "";
	    String addon = "";
	    String contextparam = "";
	    String folderView = "";
	    String orderBy = "";
	    
	    try
	    {
	        jsonRet = new JSONArray();
	        List<Element> children = tree.getChildren();
	        String correspType = "";
	        String cts_user_is_receiver = CurrentESSession.getAttributeString("cts_user_is_receiver", "false");

	        for (int i = 0; i < children.size(); i++)
	        {
	          List<Element> gChildren = ((Element)children.get(i)).getChildren();
	          for (int j = 0; j < gChildren.size(); j++)
	          {
		            gChild = (Element)gChildren.get(j);
		            nodeNameF = gChild.getAttributeValue("name");
	                parentNameF = gChild.getParentElement().getAttributeValue("name");
		              
	                if(gChild.getAttributeValue("mobile") != null && gChild.getAttributeValue("mobile").equalsIgnoreCase("true")){
	                	view = gChild.getAttributeValue("view");
	                	filter = gChild.getAttributeValue("filter");
	                	nodeId = gChild.getAttributeValue("nodeId");
	                	folderView = gChild.getAttributeValue("folderView");
                        if(gChild.getAttributeValue("count").equalsIgnoreCase("true")){
//                            count = getNodeCount(token, parentNameF, nodeNameF, delegatedDepartment);
                            count = getNodeCount(token, parentNameF, nodeNameF, nodeId, filter);
                        }else{
                      	  count = "noCount";  
                        }
	                	icon = gChild.getAttributeValue("icon");
	                	nodeText = gChild.getAttributeValue("label");
	                	nodeTextAr = gChild.getAttributeValue("label");
	                	addon = gChild.getAttributeValue("addOn");
	                	orderBy = gChild.getAttributeValue("orderBy");
	                	contextparam = gChild.getAttributeValue("ContextParams");
	                	parentIcon = gChild.getParentElement().getAttributeValue("icon");
	                	parentName = gChild.getParentElement().getAttributeValue("label");
	                	if(!cts_user_is_receiver.equals("true") && "41".equals(nodeId))
	                	{
	                		
	                	}
	                	else
	                	{
	                		jsonObject = setNodeObject(new CTSNode("", "", count, icon, nodeId, nodeText, nodeTextAr, parentIcon, parentName, view, filter, addon, nodeNameF, contextparam, folderView, orderBy));
	                	}
	                	jsonRet.put(jsonObject);
	                }
	            }
	        }
	    }
	    catch (Exception e)
	    {
	      e.printStackTrace();
	    }
	    return jsonRet;
	  }
	
	  private String getNodeCount(String token, String parentNameF, String nodeNameF, String delegatedDepartment)
	  {
	    String count = "0";
	    DBUtil db = null;
	    ResultSet res = null;
	    String where = "";
	    CTSCService service = null;
	    String dbname = null;
	    String requiredPrivacy = "";
	    try
	    {
    	  requiredPrivacy = CurrentCTSPreferences.getUserPrivacy(CurrentESSession.getUserCode());
	      where = CTSGridRecord.getFilterDelegation(token, parentNameF, nodeNameF, delegatedDepartment, requiredPrivacy);
	      
	      service = (CTSCService)clsStaticData.getService("ctsc");
	      dbname = service.getDBName();
	      db = new DBUtil(dbname);
	      
	      String sql = " select count(1) totalCount from CTS_FOLDER_TRANSFER";
	      if (where.length() > 0) {
	        sql = sql + " Where " + where;
	      }
	      res = db.execQuery(sql);
	      while (res.next()) {
	        count = res.getString("totalCount");
	      }
	    }
	    catch (Exception e)
	    {
	      e.printStackTrace();
	    }
	    finally
	    {
	      DBUtil.closeRS(res);
	      DBUtil.close(db);
	    }
	    return count;
	  }

	  private JSONObject setNodeObject(CTSNode node)
	  {
	    JSONObject jsonO = null;
	    try
	    {
	      Gson gson = new GsonBuilder().create();
	      String json = gson.toJson(node);
	      jsonO = new JSONObject(json);
	    }
	    catch (Exception e)
	    {
	      e.printStackTrace();
	    }
	    return jsonO;
	  }
	  
	  private String getNodeCount(String token, String parentNameF, String nodeNameF, String nodeId, String filter)
	  {
	    String count = "0";
	    DBUtil db = null;
	    ResultSet res = null;
	    String where = "";
	    
	    CTSCService service = null;
	    String dbname = null;
	    try
	    {
	      where = filter;
	      service = (CTSCService)clsStaticData.getService("ctsc");
	      dbname = service.getDBName();
	      db = new DBUtil(dbname);
	      
	      String sql = "";
	      if (("56".equals(nodeId)) || ("57".equals(nodeId)) || ("58".equals(nodeId)) || ("59".equals(nodeId))) {
	        sql = " select count(1) totalCount from FOLLOWUP_USERS_VIEW";
	      } else {
	        sql = " select count(1) totalCount from CTS_FOLDER_TRANSFER";
	      }
	      if (where.length() > 0) {
	        sql = sql + " Where " + where;
	      }
	      res = db.execQuery(sql);
	      while (res.next()) {
	        count = res.getString("totalCount");
	      }
	    }
	    catch (Exception e)
	    {
	      e.printStackTrace();
	    }
	    finally
	    {
	    	DBUtil.closeRS(res);
	      DBUtil.close(db);
	    }
	    return count;
	  }
}
