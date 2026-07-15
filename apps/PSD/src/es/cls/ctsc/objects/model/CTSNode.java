package es.cls.ctsc.objects.model;

import java.io.ByteArrayInputStream;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathFactory;

import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import com.google.common.base.Strings;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import es.cls.constants.CtsStaticData;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.search.sql.ESASQL;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.template.Template;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.objects.UserDelegation;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.ctsc.utilities.PSDUtils;
import es.cls.dbo.mapping.CtsMenu;
import es.cls.services.CTSCService;

public class CTSNode
{
  private String AdditionalQueryString;
  private String AdditionalQueryStringAr;
  private String Count;
  private String Icon;
  private String NodeId;
  private String NodeText;
  private String NodeTextAr;
  private String ParentIcon;
  private String ParentName;
  private String View;
  private String Filter;
  private String Addon;
  private String Name;
  private String ContextParams;
  private String folderView;
  private String orderBy;
  
  public CTSNode() {}
  
  public CTSNode(String additionalQueryString, String additionalQueryStringAr, String count, String icon, String nodeId, String nodeText, String nodeTextAr, String parentIcon, String parentName, String view, String filter, String addon, String name, String Contextparams, String folderView, String orderBy)
  {
    this.AdditionalQueryString = additionalQueryString;
    this.AdditionalQueryStringAr = additionalQueryStringAr;
    this.Count = count;
    this.Icon = icon;
    this.NodeId = nodeId;
    this.NodeText = nodeText;
    this.NodeTextAr = nodeTextAr;
    this.ParentIcon = parentIcon;
    this.ParentName = parentName;
    this.View = view;
    this.Filter = filter;
    this.Addon = addon;
    this.Name = name;
    this.ContextParams = Contextparams;
    this.folderView = folderView;
    this.orderBy = orderBy;
  }
  
  public String getAddon()
  {
    return this.Addon;
  }
  
  public void setAddon(String addon)
  {
    this.Addon = addon;
  }
  
  public String getFilter()
  {
    return this.Filter;
  }
  
  public void setFilter(String filter)
  {
    this.Filter = filter;
  }
  
  public String getView()
  {
    return this.View;
  }
  
  public void setView(String view)
  {
    this.View = view;
  }
  
  public String getAdditionalQueryStringAr()
  {
    return this.AdditionalQueryStringAr;
  }
  
  public void setAdditionalQueryStringAr(String additionalQueryStringAr)
  {
    this.AdditionalQueryStringAr = additionalQueryStringAr;
  }
  
  public String getAdditionalQueryString()
  {
    return this.AdditionalQueryString;
  }
  
  public void setAdditionalQueryString(String additionalQueryString)
  {
    this.AdditionalQueryString = additionalQueryString;
  }
  
  public String getCount()
  {
    return this.Count;
  }
  
  public void setCount(String count)
  {
    this.Count = count;
  }
  
  public String getIcon()
  {
    return this.Icon;
  }
  
  public void setIcon(String icon)
  {
    this.Icon = icon;
  }
  
  public String getNodeId()
  {
    return this.NodeId;
  }
  
  public void setNodeId(String nodeId)
  {
    this.NodeId = nodeId;
  }
  
  public String getNodeText()
  {
    return this.NodeText;
  }
  
  public void setNodeText(String nodeText)
  {
    this.NodeText = nodeText;
  }
  
  public String getNodeTextAr()
  {
    return this.NodeTextAr;
  }
  
  public void setNodeTextAr(String nodeTextAr)
  {
    this.NodeTextAr = nodeTextAr;
  }
  
  public String getParentIcon()
  {
    return this.ParentIcon;
  }
  
  public void setParentIcon(String parentIcon)
  {
    this.ParentIcon = parentIcon;
  }
  
  public String getParentName()
  {
    return this.ParentName;
  }
  
  public void setParentName(String parentName)
  {
    this.ParentName = parentName;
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
      
      String sql = " select count(1) totalCount from CTS_FOLDER_TRANSFER";

      if(parentNameF.equalsIgnoreCase("meeting")) {
    	  sql = " select count(1) totalCount from CTS_MEETING_TRANSFER";
      }
      /*if (("56".equals(nodeId)) || ("57".equals(nodeId)) || ("58".equals(nodeId)) || ("59".equals(nodeId))) {
        sql = " select count(1) totalCount from FOLLOWUP_USERS_VIEW";
      } else {
        sql = " select count(1) totalCount from CTS_FOLDER_TRANSFER";
      }*/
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
      DBUtil.close(db);
      DBUtil.closeRS(res);
    }
    return count;
  }
  
  private String getNodeCount(String token, String parentNameF, String nodeNameF, String nodeId)
  {
    String count = "0";
    DBUtil db = null;
    ResultSet res = null;
    String where = "";
    
    CTSCService service = null;
    String dbname = null;
    try
    {
      where = CTSGridRecord.getFilter(token, parentNameF, nodeNameF, nodeId);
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
      DBUtil.close(db);
      DBUtil.closeRS(res);
    }
    return count;
  }
  
  private String getFollowUpNodeCount(String token, String nodeId)
  {
    String count = "0";
    DBUtil db = null;
    ResultSet res = null;
    String where = "";
    String usercode = "";
    CTSCService service = null;
    String dbname = null;
    try
    {
      usercode = new UserAPI(Long.valueOf(token).longValue()).getUser().getUserCode();
      where = CTSGridRecord.getFollowUpFilter(token, nodeId);
      service = (CTSCService)clsStaticData.getService("ctsc");
      dbname = service.getDBName();
      db = new DBUtil(dbname);
      
      String sql = " select count(1) totalCount from FOLLOWUPS";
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
      DBUtil.close(db);
      DBUtil.closeRS(res);
    }
    return count;
  }
  
  public JSONArray getUserNodes(String token, Element tree)
  {
    JSONArray jsonRet = null;
    JSONObject jsonObject = null;
    Element gChild = null;
    String addQueryString = "";
    String addQueryStringAr = "";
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
    
    String inboxType = CurrentESSession.getAttributeString("one_inbox", "0");
    String isCoordinator = CurrentESSession.getAttributeString("iscoordinator", "false");
    try
    {
      jsonRet = new JSONArray();
      List<Element> children = tree.getChildren();
      for (int i = 0; i < children.size(); i++)
      {
        List<Element> gChildren = ((Element)children.get(i)).getChildren();
        
        nodeNameF = children.get(i).getAttributeValue("name");
        
        if(nodeNameF.equalsIgnoreCase("CoordinatorMenu") && (isCoordinator.equalsIgnoreCase("false") || isCoordinator.equalsIgnoreCase("0")))
        {
        	continue;
        }
        
        for (int j = 0; j < gChildren.size(); j++)
        {
          gChild = (Element)gChildren.get(j);
          parentNameF = gChild.getParentElement().getAttributeValue("name");
          nodeNameF = gChild.getAttributeValue("name");
          view = gChild.getAttributeValue("view");
          nodeId = gChild.getAttributeValue("nodeId");
          
          String cts_user_is_receiver = CurrentESSession.getAttributeString("cts_user_is_receiver", "false");
          filter = gChild.getAttributeValue("filter");
          folderView = gChild.getAttributeValue("folderView");
          count = "";//getNodeCount(token, parentNameF, nodeNameF, nodeId, filter);
          icon = gChild.getAttributeValue("icon");
          nodeText = gChild.getAttributeValue("label");
          nodeTextAr = gChild.getAttributeValue("label");
          addon = gChild.getAttributeValue("addOn");
          orderBy = gChild.getAttributeValue("orderBy");
          contextparam = gChild.getAttributeValue("ContextParams");
          parentIcon = gChild.getParentElement().getAttributeValue("icon");
          parentName = gChild.getParentElement().getAttributeValue("label");
          jsonObject = setNodeObject(new CTSNode("", "", count, icon, nodeId, nodeText, nodeTextAr, parentIcon, parentName, view, filter, addon, nodeNameF, contextparam, folderView, orderBy));
          
          // Show followup only to Followup department
          if(parentNameF.equalsIgnoreCase("Follow Up"))
          {
        	  if(PSDUtils.getFollowupDepName().equalsIgnoreCase(CurrentCTSPreferences.getUserDepartement()))
        	  {
        		  jsonRet.put(jsonObject);
        	  }
          }else if(parentNameF.equalsIgnoreCase("financial")){
        	  if(PSDUtils.getfinancialpDepName().equalsIgnoreCase(CurrentCTSPreferences.getUserDepartement()))
        	  {
        		  jsonRet.put(jsonObject);
        	  }
          }
          else if(parentNameF.equalsIgnoreCase("CoordinatorMenu")){
        	  if(isCoordinator.equalsIgnoreCase("true"))
        	  {
        		  jsonRet.put(jsonObject);
        	  }  
          } else
          {
        	  if(cts_user_is_receiver.equals("true"))
        	  {
        		  
        		  if ((inboxType.equalsIgnoreCase("1")) && (parentNameF.equalsIgnoreCase("all") || parentNameF.equalsIgnoreCase("Decision") || parentNameF.equalsIgnoreCase("Circular") || parentNameF.equalsIgnoreCase("Regulation"))) {
        			  jsonRet.put(jsonObject);
        		  } else if ((inboxType.equalsIgnoreCase("0")) && (!parentNameF.equalsIgnoreCase("all")) && (!parentNameF.equalsIgnoreCase("MyDocuments"))) {
        			  jsonRet.put(jsonObject);
        		  } else if (parentNameF.equalsIgnoreCase("follow up")) {
        			  jsonRet.put(jsonObject);
        		  }
        	  }
        	  else
        	  {
        		  if(!nodeId.equals("41"))
        		  {
        			  if ((inboxType.equalsIgnoreCase("1")) && (parentNameF.equalsIgnoreCase("all") || parentNameF.equalsIgnoreCase("Decision") || parentNameF.equalsIgnoreCase("Circular") || parentNameF.equalsIgnoreCase("Regulation"))) {
            			  jsonRet.put(jsonObject);
            		  } else if ((inboxType.equalsIgnoreCase("0")) && (!parentNameF.equalsIgnoreCase("all")) && (!parentNameF.equalsIgnoreCase("MyDocuments"))) {
            			  jsonRet.put(jsonObject);
            		  } else if (parentNameF.equalsIgnoreCase("follow up")) {
            			  jsonRet.put(jsonObject);
            		  }
        			  
        		  }
        		  
        		  
        	  }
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
  
  public JSONArray getUserNodesDelegation(String token, Element tree, String delegatedDepartment)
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
    
    String inboxType = CurrentESSession.getAttributeString("one_inbox", "0");
    try
    {
      List<UserDelegation> userDelegationList = UserDelegation.getDelegation(token);
      
      delegatedDepartment = CurrentCTSPreferences.getUserDepartement();
      if (userDelegationList.size() > 0)
      {
        UserDelegation userDelegation = (UserDelegation)userDelegationList.get(0);
        boolean canSign = Boolean.valueOf(userDelegation.getCanSign()).booleanValue();
        boolean draftEnabled = Boolean.valueOf(userDelegation.getDraftEnabled()).booleanValue();
        boolean inboxEnabled = Boolean.valueOf(userDelegation.getInboxEnabled()).booleanValue();
        boolean followupEnabled = Boolean.valueOf(userDelegation.getFollowupEnabled()).booleanValue();
        boolean sentEnabled = Boolean.valueOf(userDelegation.getSentEnabled()).booleanValue();
        
        String requiredPrivacy = userDelegation.getRequiredPrivacy();
        jsonRet = new JSONArray();
        List<Element> children = tree.getChildren();
        for (int i = 0; i < children.size(); i++)
        {
          List<Element> gChildren = ((Element)children.get(i)).getChildren();
          for (int j = 0; j < gChildren.size(); j++)
          {
            gChild = (Element)gChildren.get(j);
            nodeNameF = gChild.getAttributeValue("name");
            if (((nodeNameF.equalsIgnoreCase("created")) && (draftEnabled)) || 
              ((nodeNameF.equalsIgnoreCase("inbox")) && (inboxEnabled)) || (
              (nodeNameF.equalsIgnoreCase("sent")) && (sentEnabled)))
            {
              parentNameF = gChild.getParentElement().getAttributeValue("name");
              view = gChild.getAttributeValue("view");
              

              filter = CTSGridRecord.getFilterDelegation(token, parentNameF, nodeNameF, delegatedDepartment, requiredPrivacy);
              folderView = gChild.getAttributeValue("folderView");
              count = "";//getNodeCountDelegation(token, parentNameF, nodeNameF, delegatedDepartment);
              icon = gChild.getAttributeValue("icon");
              nodeId = gChild.getAttributeValue("nodeId");
              nodeText = gChild.getAttributeValue("label");
              nodeTextAr = gChild.getAttributeValue("label");
              addon = gChild.getAttributeValue("addOn");
              orderBy = gChild.getAttributeValue("orderBy");
              contextparam = gChild.getAttributeValue("ContextParams");
              parentIcon = gChild.getParentElement().getAttributeValue("icon");
              parentName = gChild.getParentElement().getAttributeValue("label");
              jsonObject = setNodeObject(new CTSNode("", "", count, icon, nodeId, nodeText, nodeTextAr, parentIcon, parentName, view, filter, addon, nodeNameF, contextparam, folderView, orderBy));
              if ((inboxType.equalsIgnoreCase("1")) && (parentNameF.equalsIgnoreCase("all"))) {
                jsonRet.put(jsonObject);
              } else if ((inboxType.equalsIgnoreCase("0")) && (!parentNameF.equalsIgnoreCase("all"))) {
                jsonRet.put(jsonObject);
              }
            }
          }
        }
        if (followupEnabled) {
          addNodeFollowUp(jsonRet, token);
        }
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return jsonRet;
  }
  
  private String getNodeCountDelegation(String token, String parentNameF, String nodeNameF, String delegatedDepartment)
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
      List<UserDelegation> userDelegationList = UserDelegation.getDelegation(token);
      if (userDelegationList.size() > 0)
      {
        UserDelegation userDelegation = (UserDelegation)userDelegationList.get(0);
        requiredPrivacy = userDelegation.getRequiredPrivacy();
      }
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
      DBUtil.close(db);
      DBUtil.closeRS(res);
    }
    return count;
  }
  
  private void addNodeFollowUp(JSONArray jsonRet, String token)
  {
    JSONObject jsonObject = null;
    String count = "";
    String icon = "";
    String nodeId = "";
    String nodeText = "";
    String nodeTextAr = "";
    String parentIcon = "";
    String parentName = "";
    String parentNameF = "";
    String nodeNameF = "";
    String isDelayed = "";
    
    String filter = "";
    String view = "";
    String addon = "";
    String orderBy = "";
    try
    {
      view = "FOLLOWUP_USERS_VIEW";
      addon = "apps/ctsc/scripts/FollowUP_Addon.js";
      
      parentNameF = clsStaticData.transKeyWord("Follow Up", CurrentESSession.getPreferedUserLanguage());
      nodeNameF = "In Process";
      


      icon = "apps/ctsc/images/Resources/FlagInProcess.svg";
      nodeId = "56";
      count ="";//getFollowUpNodeCount(token, nodeId);
      nodeText = clsStaticData.transKeyWord("InProcess", CurrentESSession.getPreferedUserLanguage());
      nodeTextAr = clsStaticData.transKeyWord("InProcess", CurrentESSession.getPreferedUserLanguage());
      parentIcon = "apps/ctsc/images/Resources/Flag.png";
      parentName = parentNameF;
      

      filter = "FU_STATUSID = '" + nodeId + "' and USERID= '" + token + "'and FU_ENDDATE > (SYSDATE)";
      jsonObject = setNodeObject(new CTSNode("FollowUpInbox", "FollowUpInbox", count, icon, nodeId, nodeText, nodeTextAr, parentIcon, parentName, view, filter, addon, "", "", view, orderBy));
      
      jsonRet.put(jsonObject);
      
      nodeNameF = "Delayed";
      


      icon = "apps/ctsc/images/Resources/FlagDelayed.svg";
      nodeId = "57";
      count = "";//getFollowUpNodeCount(token, nodeId);
      nodeText = clsStaticData.transKeyWord("Delayed", CurrentESSession.getPreferedUserLanguage());
      nodeTextAr = clsStaticData.transKeyWord("Delayed", CurrentESSession.getPreferedUserLanguage());
      parentIcon = "apps/ctsc/images/Resources/Flag.png";
      parentName = parentNameF;
      isDelayed = "true";
      

      filter = "FU_STATUSID = '" + nodeId + "' and USERID= '" + token + "'and FU_ENDDATE < (SYSDATE)";
      jsonObject = setNodeObject(new CTSNode("FollowUpInbox", "FollowUpInbox", count, icon, nodeId, nodeText, nodeTextAr, parentIcon, parentName, view, filter, addon, "", "", view, orderBy));
      
      jsonObject.put("isDelayed", isDelayed);
      jsonRet.put(jsonObject);
      
      nodeNameF = "Completed";
      


      icon = "apps/ctsc/images/Resources/FlagCompleted.svg";
      nodeId = "58";
      count = "";// getFollowUpNodeCount(token, nodeId);
      nodeText = clsStaticData.transKeyWord("Completed", CurrentESSession.getPreferedUserLanguage());
      nodeTextAr = clsStaticData.transKeyWord("Completed", CurrentESSession.getPreferedUserLanguage());
      parentIcon = "apps/ctsc/images/Resources/Flag.png";
      parentName = parentNameF;
      

      filter = "FU_STATUSID = '" + nodeId + "' and USERID= '" + token + "'";
      jsonObject = setNodeObject(new CTSNode("FollowUpInbox", "FollowUpInbox", count, icon, nodeId, nodeText, nodeTextAr, parentIcon, parentName, view, filter, addon, "", "", view, orderBy));
      
      jsonRet.put(jsonObject);
      
      nodeNameF = "Postponed";
      


      icon = "apps/ctsc/images/Resources/FlagPostponed.svg";
      nodeId = "59";
      count = "";//getFollowUpNodeCount(token, nodeId);
      nodeText = clsStaticData.transKeyWord("Postponed", CurrentESSession.getPreferedUserLanguage());
      nodeTextAr = clsStaticData.transKeyWord("Postponed", CurrentESSession.getPreferedUserLanguage());
      parentIcon = "apps/ctsc/images/Resources/Flag.png";
      parentName = parentNameF;
      

      filter = "FU_STATUSID = '" + nodeId + "' and USERID= '" + token + "'";
      jsonObject = setNodeObject(new CTSNode("FollowUpInbox", "FollowUpInbox", count, icon, nodeId, nodeText, nodeTextAr, parentIcon, parentName, view, filter, addon, "", "", view, orderBy));
      
      jsonRet.put(jsonObject);
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public JSONArray getHiddenValues(String nodeId,String nodeName)
  {
    JSONArray jsonRet = null;
    JSONObject jsonNode = null;
    String viewKey = "";
    String statusName = "";
    String categoryName = "";
    try
    {
      jsonRet = new JSONArray();
      jsonNode = new JSONObject();
      if(!Strings.isNullOrEmpty(nodeId)) {
    	  if(CtsStaticData.getInstance().getCtsTreeMenusMapID().get(nodeId)!=null) {
    		  statusName = CtsStaticData.getInstance().getCtsTreeMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_STATUS);
    		  categoryName = CtsStaticData.getInstance().getCtsTreeMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_CATEGORY);
    	  }
   	  }
      jsonNode.put("StatusName", statusName);
      jsonNode.put("CategoryName", categoryName);
      
      jsonRet.put(jsonNode);
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return jsonRet;
  }
  private String getNodeCount(String tableName){
	  String count = "0";
	  TableDesc tdesc;
	  try {
		  tdesc = new TableDesc("CTS", tableName);
		  String sql = ESASQL.getFilteredSQLQuery(null,
	    			tdesc.getDBName(),
	                tdesc.getTableName(),
	                String.format("SELECT count(1) FROM %s ", tdesc.getDBTable(), tdesc.getDBTable()),
	                null,
	                null);
		  count = String.valueOf(SqlTool.selectOneInteger("CTS", sql));
		} catch (Exception e) {
			e.printStackTrace();
		}
    	return count;
  }
  private String getDelegationNodeCount(String tableName, String delegatedUserCode, String delegatedDepartment){
	  String count = "0";
	  TableDesc tdesc;
	  try {
		  tdesc = new TableDesc("CTS", tableName);
		  String sql = ESASQL.getFilteredSQLQuery(null,
	    			tdesc.getDBName(),
	                tdesc.getTableName(),
	                String.format("SELECT count(1) FROM %s ", tdesc.getDBTable(), tdesc.getDBTable()),
	                null,
	                null);
		  if(sql.contains("{dl.transferTo}")) {
			  sql = sql.replace("{dl.transferTo}", delegatedUserCode);
		  }
		  if(sql.contains("{dl.transferFrom}")) {
			  sql = sql.replace("{dl.transferFrom}", delegatedUserCode);
		  }
		  if(sql.contains("{dl.maxUserPrivacyDelegation}")) {
			  sql = sql.replace("{dl.maxUserPrivacyDelegation}", CurrentCTSPreferences.getMaxUserPrivacyDelegation(delegatedUserCode,delegatedDepartment));
		  }
		  if(sql.contains("{dl.userDefaultDepartmentPrivacy}")) {
			  sql = sql.replace("{dl.userDefaultDepartmentPrivacy}", CurrentCTSPreferences.getUserDefaultDepartmentPrivacy(delegatedUserCode,delegatedDepartment));
		  }
		  count = String.valueOf(SqlTool.selectOneInteger("CTS", sql));
		} catch (Exception e) {
			e.printStackTrace();
		}
    	return count;
  }
  public JSONArray getUserNodes(String token)//Menu
  {
    JSONArray jsonRet = null;
    String count = "";
    String icon = "";
    String view = "";
    String nodeId = "";
    String nodeText = "";
    String parentId = "";
    String parentName = "";
    String folderView = "";
    String nodeName = "";
    String clickable = "";
    String addon = "";
    String mode = "";
    JSONObject nodeObject = null;
    JSONObject nodeObjectState = null;
    CtsMenu menu = null;
    Boolean ctsDelegationMode = Boolean.valueOf(CurrentESSession.getAttributeString("ctsDelegationMode", "false"));
    String delegated_by =      CurrentESSession.getAttributeString("delegated_by", "false") ;
    String delegate_for =      CurrentESSession.getAttributeString("delegate_for", "false") ;
    Boolean cts_user_is_receiver = Boolean.valueOf(CurrentESSession.getAttributeString("cts_user_is_receiver", "false"));
   Boolean delegation_inbox_enabled = Boolean.valueOf(CurrentESSession.getAttributeString("delegation_inbox_enabled", "false"));
   Boolean delegation_sent_enabled = Boolean.valueOf(CurrentESSession.getAttributeString("delegation_sent_enabled", "false"));
   Boolean delegation_draft_enabled = Boolean.valueOf(CurrentESSession.getAttributeString("delegation_draft_enabled", "false"));
   String inboxType = "1" ;
    if(!ctsDelegationMode){
        inboxType = CurrentESSession.getAttributeString("one_inbox", "0");

    }
    if(inboxType.equals("0")) {
    	inboxType = "detailed";
    }else{
    	inboxType = "one";
    }
    LinkedHashMap<String, CtsMenu> treeMenus = null;
    try
    {
      jsonRet = new JSONArray();
      treeMenus = CtsStaticData.getInstance().getFilteredMenus(CurrentCTSPreferences.getCtsUserMenus(), CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_TREE);
	  Template tmp = new Template();
	  
      for(String i: treeMenus.keySet()){
    	  menu = treeMenus.get(i);
    	  String menuType = menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_INBOX_TYPE);
          nodeName = menu.getMenu().getMenu().getMenuName();
    	  Boolean receiveStruct = false;
     	
    	  receiveStruct = Boolean.valueOf(menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_RECEIVER_STRUCT));
    	  if(menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_RECEIVER_STRUCT)!=null) {
        	  receiveStruct = Boolean.valueOf(menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_RECEIVER_STRUCT));
    	  }
    	  if(!receiveStruct || (receiveStruct && cts_user_is_receiver)) {  		  
    		  if(menuType==null || menuType.equals(inboxType)){
                   if( !ctsDelegationMode  || (ctsDelegationMode &&((  nodeName.trim().equalsIgnoreCase("AllCorrespondences")) || (delegation_inbox_enabled && nodeName.trim().equalsIgnoreCase("AllCorrespondencesInbox")) || (delegation_sent_enabled && nodeName.trim().equalsIgnoreCase("AllCorrespondencesSent")) || (delegation_draft_enabled && nodeName.trim().equalsIgnoreCase("AllCorrespondencesDraft")) ) )){
	        	  view = menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_TABLE_NAME);
	        	  if(view != null) {
	            	  view = tmp.fillParamsSession(view);
	              }
	              nodeId = menu.getMenu().getMenu().getMenuID()+"";
	              icon = menu.getMenu().getMenu().getMenuIcon();
	              nodeName = menu.getMenu().getMenu().getMenuName();
	        	  nodeText = clsStaticData.transKeyWord(menu.getMenu().getMenu().getMenuTitle(), CurrentESSession.getPreferedUserLanguage());
//	              if(menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_COUNT) != null){
//		              if(menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_COUNT).equalsIgnoreCase("true")) {
//		                  count = getNodeCount(view);
//		                  nodeText += " ("+count+")";
//		              }else {
//		            	  count = "";
//		              }
//	              }
	              parentName = clsStaticData.transKeyWord(menu.getMenu().getMenu().getMenuParentMenu(), CurrentESSession.getPreferedUserLanguage());
	              if(menu.getMenu().getMenu().getMenuParentMenu().equals("CTS_TREE")) {
	            	  parentId = CurrentCTSPreferences.getCtsUserId();
	            	  clickable = "false";
	              }else {
	            	  parentId = CtsStaticData.getInstance().getCtsTreeMenusMapNAME().get(menu.getMenu().getMenu().getMenuParentMenu()).getMenu().getMenu().getMenuID()+"";
	            	  clickable = "true";
	              }
	              if(menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_ADDON)!=null) {
	            	  addon = menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_ADDON);
	              }
	              if(menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_MODE) != null){
	            	  mode = menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_MODE);
	              }
	              nodeObject = new JSONObject();
	              nodeObject.put("text", nodeText);
 	              nodeObject.put("parent", parentId);
	              nodeObject.put("parentName", parentName);
	              nodeObject.put("icon", icon);
	              nodeObject.put("clickable", clickable);
	              nodeObject.put("view", view);
	              nodeObject.put("name", nodeName);
	              nodeObject.put("addon", addon);
	              nodeObject.put("mode", mode);
	              if(ctsDelegationMode && clickable.trim().equalsIgnoreCase("true") ){
	         		  nodeObject.put("delegation", true);
	         			UserAPI api = new UserAPI(delegate_for);	         			;
	         		  String name=nodeId+"_"+delegate_for+"_"+delegate_for;
		              nodeObject.put("id", name);

	         	  }else{
		              nodeObject.put("id", nodeId);

	         	  }
	              nodeObjectState = new JSONObject();
	              nodeObjectState.put("opened", true);
	              
	              nodeObject.put("state", nodeObjectState);
	              
	              jsonRet.put(nodeObject);
    		  }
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
  
  public JSONArray getUserMobNodes(String token)//Menu
  {
    JSONArray jsonRet = null;
    String count = "";
    String icon = "";
    String view = "";
    String nodeId = "";
    String nodeText = "";
    String parentId = "";
    String parentName = "";
    String folderView = "";
    String nodeName = "";
    String clickable = "";
    String addon = "";
    String mode = "";
    JSONObject nodeObject = null;
    JSONObject nodeObjectState = null;
    CtsMenu menu = null;
    String inboxType = "one";
    LinkedHashMap<String, CtsMenu> treeMenus = null;
    try
    {
      jsonRet = new JSONArray();
      treeMenus = CtsStaticData.getInstance().getFilteredMenus(CurrentCTSPreferences.getCtsUserMenus(), CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_TREE);
	  Template tmp = new Template();
	  
      for(String i: treeMenus.keySet()){
    	  menu = treeMenus.get(i);
    	  String menuType = menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_INBOX_TYPE);
    	  String isMobile = menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_MOBILE);
    	  Boolean receiveStruct = false;
          Boolean cts_user_is_receiver = Boolean.valueOf(CurrentESSession.getAttributeString("cts_user_is_receiver", "false"));
    	  if(menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_RECEIVER_STRUCT)!=null) {
        	  receiveStruct = Boolean.valueOf(menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_RECEIVER_STRUCT));
    	  }
    	  if(!receiveStruct || (receiveStruct && cts_user_is_receiver)) {  		  
    		  if((menuType==null || menuType.equals(inboxType)) && isMobile != null && isMobile.equalsIgnoreCase("true")){
	        	  view = menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_TABLE_NAME);
	        	  if(view != null) {
	            	  view = tmp.fillParamsSession(view);
	              }
	              nodeId = menu.getMenu().getMenu().getMenuID()+"";
	              icon = menu.getMenu().getMenu().getMenuIcon();
	              nodeName = menu.getMenu().getMenu().getMenuName();
	        	  nodeText = clsStaticData.transKeyWord(menu.getMenu().getMenu().getMenuTitle(), CurrentESSession.getPreferedUserLanguage());
	              if(menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_COUNT) != null){
		              if(menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_COUNT).equalsIgnoreCase("true")) {
		                  count = getNodeCount(view);
		                 
		              }else {
		            	  count = "";
		              }
	              }
	              parentName = clsStaticData.transKeyWord(menu.getMenu().getMenu().getMenuParentMenu(), CurrentESSession.getPreferedUserLanguage());
	              if(menu.getMenu().getMenu().getMenuParentMenu().equals("CTS_TREE")) {
	            	  parentId = CurrentCTSPreferences.getCtsUserId();
	            	  clickable = "false";
	              }else {
	            	  parentId = CtsStaticData.getInstance().getCtsTreeMenusMapNAME().get(menu.getMenu().getMenu().getMenuParentMenu()).getMenu().getMenu().getMenuID()+"";
	            	  clickable = "true";
	              }
	              if(menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_ADDON)!=null) {
	            	  addon = menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_ADDON);
	              }
	              if(menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_MODE) != null){
	            	  mode = menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_MODE);
	              }
	              nodeObject = new JSONObject();
	              nodeObject.put("NodeTextAr", nodeText);
	              nodeObject.put("NodeId", nodeId);
	              nodeObject.put("Icon", icon);
	              nodeObject.put("clickable", clickable);
	              nodeObject.put("View", view);
	              nodeObject.put("Name", nodeName);
	              nodeObject.put("addon", addon);
	              nodeObject.put("mode", mode);
	              nodeObject.put("Count", count);
	              
	              
	              jsonRet.put(nodeObject);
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

  
  public JSONArray getUserNodesDelegation(String token,String delegatedDepartment,JSONArray jsonRet)
  {
	    JSONObject nodeObject = null;
	    String count = "";
	    String icon = "";
	    String view = "";
	    String nodeId = "";
	    String nodeText = "";
	    String nodeName = "";
	    String parentId = "";
	    String parentName = "";
	    String action = "";
	    String addon = "";
	    String clickable = "";
	    String delegationFieldName = "";
	    
	    CtsMenu menu = null;
	    LinkedHashMap<String, CtsMenu> treeMenus = null;

	    try
	    {
	      List<UserDelegation> userDelegationList = UserDelegation.getDelegation(token);
	      
	      if (userDelegationList.size() > 0){
	    	  UserDelegation userDelegation = (UserDelegation)userDelegationList.get(0);
	          boolean canSign = Boolean.valueOf(userDelegation.getCanSign()).booleanValue();
	          boolean followupEnabled = Boolean.valueOf(userDelegation.getFollowupEnabled()).booleanValue();
	          String delegatedUserCode = userDelegation.getStringAttribute(UserDelegation.Table.USERID,"");
	          delegatedDepartment = userDelegation.getDelegatedDepartments();
	          
	          String requiredPrivacy = userDelegation.getRequiredPrivacy();

	    	  Template tmp = new Template();
	    	  
	          treeMenus = CtsStaticData.getInstance().getFilteredMenus(CurrentCTSPreferences.getCtsUserMenus(), CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_TREE_DELEGATION);
		      for(String i: treeMenus.keySet()){
		    	  menu = treeMenus.get(i);
		    	  action = menu.getMenu().getMenu().getMenuAction();
		    	  delegationFieldName = menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_DELEGATION_FIELD_NAME);
		    	  if((delegationFieldName!=null && action!=null) || action==null) {
		    		  boolean nodeEnabled = true;
		    		  if(action!=null) {
		    			  nodeEnabled = Boolean.valueOf(userDelegation.getStringAttribute(delegationFieldName,"")).booleanValue();
		    		  }
		    		  if(nodeEnabled) {
			              nodeText = clsStaticData.transKeyWord(menu.getMenu().getMenu().getMenuTitle(), CurrentESSession.getPreferedUserLanguage());
			              nodeId = menu.getMenu().getMenu().getMenuID()+"_"+delegatedDepartment+"_"+token;
			        	  view = menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_TABLE_NAME);
			        	  if(view != null) {
			            	  view = tmp.fillParamsSession(view);
			              }
			              if(menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_COUNT)!=null) {
				              if(menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_COUNT).equalsIgnoreCase("true")) {
				                  count = getDelegationNodeCount(view, delegatedUserCode, delegatedDepartment);
				                  nodeText += " ("+count+")";
				              }else {
				            	  count = "";
				              }
			              }
			              icon = menu.getMenu().getMenu().getMenuIcon();
			              parentName = clsStaticData.transKeyWord(menu.getMenu().getMenu().getMenuParentMenu(), CurrentESSession.getPreferedUserLanguage());
			              if(menu.getMenu().getMenu().getMenuParentMenu().equals("CTS_TREE_DELEGATION")) {
			            	  parentId = delegatedDepartment+"_"+token;
			            	  clickable = "false";
			              }else {
			            	  parentId = CtsStaticData.getInstance().getCtsDelegationTreeMenusMapNAME().get(menu.getMenu().getMenu().getMenuParentMenu()).getMenu().getMenu().getMenuID()+"";
			            	  parentId += "_"+delegatedDepartment+"_"+token;
			            	  clickable = "true";
			              }
			              if(menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_ADDON)!=null) {
			            	  addon = menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_ADDON);
			              }
			              nodeObject = new JSONObject();
			              nodeObject.put("text", nodeText);
			              nodeObject.put("id", nodeId);
			              nodeObject.put("parent", parentId);
			              nodeObject.put("parentName", parentName);
			              nodeObject.put("icon", icon);
			              nodeObject.put("clickable", clickable);
			              nodeObject.put("view", view);
			              nodeObject.put("delegation", true);
			              nodeObject.put("name", nodeName);
			              nodeObject.put("addon", addon);
			              if(menu.getMenu().getMenu().getMenuName().equals("DelegationFollowUpCorrespondence")) {
			            	  if(followupEnabled) {	              
					              jsonRet.put(nodeObject);
			            	  }
			              }else {		              
				              jsonRet.put(nodeObject);
			              }
		    			  
		    		  }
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
  public JSONArray getUserNodesMMS(String token, Element tree){
	  JSONArray jsonRet = null;
	  JSONObject jsonObject = null;
	  Element gChild = null;
	  String addQueryString = "";
	  String addQueryStringAr = "";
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
	  String hasCreationRight = "";
    
	  String inboxType = CurrentESSession.getAttributeString("one_inbox", "0");
	  HashMap<String, Integer> nodeCreationRight= new HashMap<String, Integer>();
	  try{
		  jsonRet = new JSONArray();
		  List<Element> children = tree.getChildren();
		  for (int i = 0; i < children.size(); i++){
			  List<Element> gChildren = ((Element)children.get(i)).getChildren();
			  nodeNameF = children.get(i).getAttributeValue("name");
			  hasCreationRight = children.get(i).getAttributeValue("_hasCreationRight");
			  if(hasCreationRight.equals("1") || hasCreationRight.equalsIgnoreCase("true")){
				  nodeCreationRight.put(nodeNameF, 1);
			  }else{
				  nodeCreationRight.put(nodeNameF, 0);
			  }
			  for (int j = 0; j < gChildren.size(); j++){
				  gChild = (Element)gChildren.get(j);
				  parentNameF = gChild.getParentElement().getAttributeValue("name");
				  nodeNameF = gChild.getAttributeValue("name");
				  // hide draft - decision >>
				  if(nodeNameF.equalsIgnoreCase("created")){
		        	  if(inboxType.equals("0") && nodeCreationRight.get(parentNameF)==0){
		        		  continue;
		        	  }
		        	  if(inboxType.equals("1")){
		        		  if(nodeCreationRight.get("Incoming")!=null && nodeCreationRight.get("Outgoing")!=null){
		        			  if(nodeCreationRight.get("Incoming")==0 && nodeCreationRight.get("Outgoing")==0){
		        				  continue;
		        			  }
		        		  }
		        	  }
		          }
				  // hide draft - decision <<          
				  view = gChild.getAttributeValue("view");
				  nodeId = gChild.getAttributeValue("nodeId");
				  filter = gChild.getAttributeValue("filter");
				  folderView = gChild.getAttributeValue("folderView");
				  if(gChild.getAttributeValue("count").equalsIgnoreCase("true")){
					  count = getNodeCount(token, parentNameF, nodeNameF, nodeId, filter);
		          }else{
		        	  count = "null";  
		          }
		          icon = gChild.getAttributeValue("icon");
		          nodeText = gChild.getAttributeValue("label");
		          nodeTextAr = gChild.getAttributeValue("label");
		          addon = gChild.getAttributeValue("addOn");
		          orderBy = gChild.getAttributeValue("orderBy");
		          contextparam = gChild.getAttributeValue("ContextParams");
		          parentIcon = gChild.getParentElement().getAttributeValue("icon");
		          parentName = gChild.getParentElement().getAttributeValue("label");
		          jsonObject = setNodeObject(new CTSNode("", "", count, icon, nodeId, nodeText, nodeTextAr, parentIcon, parentName, view, filter, addon, nodeNameF, contextparam, folderView, orderBy));
		          jsonRet.put(jsonObject);
			  }
		  }
	  }catch (Exception e){
		  e.printStackTrace();
	  }
	  return jsonRet;
  	}
}
