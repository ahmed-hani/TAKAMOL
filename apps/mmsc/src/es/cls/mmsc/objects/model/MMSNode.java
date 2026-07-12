package es.cls.mmsc.objects.model;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.sysobjects.UserAPI.candidateUser;
import es.cls.ctsc.objects.UserDelegation;
import es.cls.ctsc.objects.model.CTSGridRecord;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.data.core.CoreDao;
import es.cls.services.MMSCService;

import java.io.ByteArrayInputStream;
import java.sql.ResultSet;
import java.util.HashMap;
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
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

public class MMSNode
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
  
  public MMSNode() {}
  
  public MMSNode(String additionalQueryString, String additionalQueryStringAr, String count, String icon, String nodeId, String nodeText, String nodeTextAr, String parentIcon, String parentName, String view, String filter, String addon, String name, String Contextparams, String folderView, String orderBy)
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
  
  private JSONObject setNodeObject(MMSNode node)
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
    
    MMSCService service = null;
    String dbname = null;
    try
    {
      where = filter;
      service = (MMSCService)clsStaticData.getService("ctsc");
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
  
  private String getNodeCount(String token, String parentNameF, String nodeNameF, String nodeId)
  {
    String count = "0";
    DBUtil db = null;
    ResultSet res = null;
    String where = "";
    
    MMSCService service = null;
    String dbname = null;
    try
    {
      where = CTSGridRecord.getFilter(token, parentNameF, nodeNameF, nodeId);
      service = (MMSCService)clsStaticData.getService("ctsc");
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
  
  private String getFollowUpNodeCount(String token, String nodeId)
  {
    String count = "0";
    DBUtil db = null;
    ResultSet res = null;
    String where = "";
    String usercode = "";
    MMSCService service = null;
    String dbname = null;
    try
    {
      usercode = new UserAPI(Long.valueOf(token).longValue()).getUser().getUserCode();
      where = CTSGridRecord.getFollowUpFilter(token, nodeId);
      service = (MMSCService)clsStaticData.getService("ctsc");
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
      DBUtil.closeRS(res);
      DBUtil.close(db);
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
    // hide draft - decision
    String hasCreationRight = "";
    
    String inboxType = CurrentESSession.getAttributeString("one_inbox", "0");
    // hide draft - decision >>
    String readDecision = CurrentESSession.getAttributeString("READ_CASE_DECISION","0");
    HashMap<String, Integer> nodeCreationRight= new HashMap<String, Integer>();
    // hide draft - decision <<
    try
    {
      jsonRet = new JSONArray();
      List<Element> children = tree.getChildren();
      for (int i = 0; i < children.size(); i++)
      {
        List<Element> gChildren = ((Element)children.get(i)).getChildren();
        // hide draft - decision >>
        nodeNameF = children.get(i).getAttributeValue("name");
        hasCreationRight = children.get(i).getAttributeValue("_hasCreationRight");
        if(hasCreationRight.equals("1") || hasCreationRight.equalsIgnoreCase("true")){
        	nodeCreationRight.put(nodeNameF, 1);
        }else{
        	nodeCreationRight.put(nodeNameF, 0);
        }
        if(nodeNameF.equalsIgnoreCase("decision") && (readDecision.equalsIgnoreCase("false") || readDecision.equalsIgnoreCase("0"))){
        	continue;
        }
        // hide draft - decision <<
        for (int j = 0; j < gChildren.size(); j++)
        {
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
	          // 14-11-2018 Count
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
	          jsonObject = setNodeObject(new MMSNode("", "", count, icon, nodeId, nodeText, nodeTextAr, parentIcon, parentName, view, filter, addon, nodeNameF, contextparam, folderView, orderBy));
	          if ((inboxType.equalsIgnoreCase("1")) && (parentNameF.equalsIgnoreCase("all") || parentNameF.equalsIgnoreCase("Decision") || parentNameF.equalsIgnoreCase("Circular") || parentNameF.equalsIgnoreCase("Regulation") || parentNameF.equalsIgnoreCase("Internal_Draft"))) {
	            jsonRet.put(jsonObject);
	          } else if ((inboxType.equalsIgnoreCase("0")) && (!parentNameF.equalsIgnoreCase("all"))) {
	            jsonRet.put(jsonObject);
	          } else if (parentNameF.equalsIgnoreCase("follow up")) {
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
      List<UserDelegation> userDelegationList = UserDelegation.getDelegation(token,delegatedDepartment);

      //SAU21032018
      //delegatedDepartment = CurrentCTSPreferences.getUserDepartement();
      if (userDelegationList.size() > 0)
      {
        UserDelegation userDelegation = (UserDelegation)userDelegationList.get(0);
        //SAU21032018 >
        String delegatorCode = userDelegation.getAttribute("USER_ID").toString();
		String delegatorId = CoreDao.getUserByUserCode(delegatorCode).getDkey().toString();
//		delegatedDepartment = CurrentCTSPreferences.getDefaultDepartmentByUser(delegatorId);
		delegatedDepartment = userDelegation.getAttribute("DELEGATED_DEPARTMENTS").toString();
		//SAU21032018 <
        boolean canSign = Boolean.valueOf(userDelegation.getCanSign()).booleanValue();
        boolean draftEnabled = Boolean.valueOf(userDelegation.getDraftEnabled()).booleanValue();
        boolean inboxEnabled = Boolean.valueOf(userDelegation.getInboxEnabled()).booleanValue();
        boolean followupEnabled = Boolean.valueOf(userDelegation.getFollowupEnabled()).booleanValue();
        boolean closedEnabled = Boolean.valueOf(userDelegation.getClosedEnabled()).booleanValue();
        boolean sentEnabled = Boolean.valueOf(userDelegation.getSentEnabled()).booleanValue();
        
        String requiredPrivacy = userDelegation.getRequiredPrivacy();
        jsonRet = new JSONArray();
        List<Element> children = tree.getChildren();
        String correspType = "";
        for (int i = 0; i < children.size(); i++)
        {
          correspType = ((Element)children.get(i)).getAttributeValue("name")+"";
          if(!"Decision".equals(correspType) && !"Circular".equals(correspType) && !"Regulation".equals(correspType))
          {
	          List<Element> gChildren = ((Element)children.get(i)).getChildren();
	          for (int j = 0; j < gChildren.size(); j++)
	          {
	            gChild = (Element)gChildren.get(j);
	            nodeNameF = gChild.getAttributeValue("name");
	            if (((nodeNameF.equalsIgnoreCase("created")) && (draftEnabled)) || 
	              ((nodeNameF.equalsIgnoreCase("inbox")) && (inboxEnabled)) || (
	              (nodeNameF.equalsIgnoreCase("sent")) && (sentEnabled)) || (
	    	              (nodeNameF.equalsIgnoreCase("closed")) && (closedEnabled)))
	            {
	              parentNameF = gChild.getParentElement().getAttributeValue("name");
	              view = gChild.getAttributeValue("view");
	              
	
	              filter = CTSGridRecord.getFilterDelegation(token, parentNameF, nodeNameF, delegatedDepartment, requiredPrivacy);
	              folderView = gChild.getAttributeValue("folderView");
	              // 14-11-2018 Count
	              if(gChild.getAttributeValue("count").equalsIgnoreCase("true")){
	            	  count = getNodeCountDelegation(token, parentNameF, nodeNameF, delegatedDepartment);  
	              }else{
	            	  count = "null";
	              }
	              icon = gChild.getAttributeValue("icon");
	              nodeId = gChild.getAttributeValue("nodeId");
	              nodeText = gChild.getAttributeValue("label");
	              nodeTextAr = gChild.getAttributeValue("label");
	              addon = gChild.getAttributeValue("addOn");
	              orderBy = gChild.getAttributeValue("orderBy");
	              contextparam = gChild.getAttributeValue("ContextParams");
	              parentIcon = gChild.getParentElement().getAttributeValue("icon");
	              parentName = gChild.getParentElement().getAttributeValue("label");
	              jsonObject = setNodeObject(new MMSNode("", "", count, icon, nodeId, nodeText, nodeTextAr, parentIcon, parentName, view, filter, addon, nodeNameF, contextparam, folderView, orderBy));
	              if ((inboxType.equalsIgnoreCase("1")) && (parentNameF.equalsIgnoreCase("all"))) {
	                jsonRet.put(jsonObject);
	              } else if ((inboxType.equalsIgnoreCase("0")) && (!parentNameF.equalsIgnoreCase("all"))) {
	                jsonRet.put(jsonObject);
	              }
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
    MMSCService service = null;
    String dbname = null;
    
    String requiredPrivacy = "";
    try
    {
      List<UserDelegation> userDelegationList = UserDelegation.getDelegation(token,delegatedDepartment);
      if (userDelegationList.size() > 0)
      {
        UserDelegation userDelegation = (UserDelegation)userDelegationList.get(0);
        requiredPrivacy = userDelegation.getRequiredPrivacy();
      }
      where = CTSGridRecord.getFilterDelegation(token, parentNameF, nodeNameF, delegatedDepartment, requiredPrivacy);
      
      service = (MMSCService)clsStaticData.getService("ctsc");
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
      count = getFollowUpNodeCount(token, nodeId);
      nodeText = clsStaticData.transKeyWord("InProcess", CurrentESSession.getPreferedUserLanguage());
      nodeTextAr = clsStaticData.transKeyWord("InProcess", CurrentESSession.getPreferedUserLanguage());
      parentIcon = "apps/ctsc/images/Resources/Flag.png";
      parentName = parentNameF;
      

      filter = "FU_STATUSID = '" + nodeId + "' and USERID= '" + token + "'and FU_ENDDATE > (SYSDATE)";
      jsonObject = setNodeObject(new MMSNode("FollowUpInbox", "FollowUpInbox", count, icon, nodeId, nodeText, nodeTextAr, parentIcon, parentName, view, filter, addon, "", "", view, orderBy));
      
      jsonRet.put(jsonObject);
      
      nodeNameF = "Delayed";
      


      icon = "apps/ctsc/images/Resources/FlagDelayed.svg";
      nodeId = "57";
      count = getFollowUpNodeCount(token, nodeId);
      nodeText = clsStaticData.transKeyWord("Delayed", CurrentESSession.getPreferedUserLanguage());
      nodeTextAr = clsStaticData.transKeyWord("Delayed", CurrentESSession.getPreferedUserLanguage());
      parentIcon = "apps/ctsc/images/Resources/Flag.png";
      parentName = parentNameF;
      isDelayed = "true";
      

      filter = "FU_STATUSID = '" + nodeId + "' and USERID= '" + token + "'and FU_ENDDATE < (SYSDATE)";
      jsonObject = setNodeObject(new MMSNode("FollowUpInbox", "FollowUpInbox", count, icon, nodeId, nodeText, nodeTextAr, parentIcon, parentName, view, filter, addon, "", "", view, orderBy));
      
      jsonObject.put("isDelayed", isDelayed);
      jsonRet.put(jsonObject);
      
      nodeNameF = "Completed";
      


      icon = "apps/ctsc/images/Resources/FlagCompleted.svg";
      nodeId = "58";
      count = getFollowUpNodeCount(token, nodeId);
      nodeText = clsStaticData.transKeyWord("Completed", CurrentESSession.getPreferedUserLanguage());
      nodeTextAr = clsStaticData.transKeyWord("Completed", CurrentESSession.getPreferedUserLanguage());
      parentIcon = "apps/ctsc/images/Resources/Flag.png";
      parentName = parentNameF;
      

      filter = "FU_STATUSID = '" + nodeId + "' and USERID= '" + token + "'";
      jsonObject = setNodeObject(new MMSNode("FollowUpInbox", "FollowUpInbox", count, icon, nodeId, nodeText, nodeTextAr, parentIcon, parentName, view, filter, addon, "", "", view, orderBy));
      
      jsonRet.put(jsonObject);
      
      nodeNameF = "Postponed";
      


      icon = "apps/ctsc/images/Resources/FlagPostponed.svg";
      nodeId = "59";
      count = getFollowUpNodeCount(token, nodeId);
      nodeText = clsStaticData.transKeyWord("Postponed", CurrentESSession.getPreferedUserLanguage());
      nodeTextAr = clsStaticData.transKeyWord("Postponed", CurrentESSession.getPreferedUserLanguage());
      parentIcon = "apps/ctsc/images/Resources/Flag.png";
      parentName = parentNameF;
      

      filter = "FU_STATUSID = '" + nodeId + "' and USERID= '" + token + "'";
      jsonObject = setNodeObject(new MMSNode("FollowUpInbox", "FollowUpInbox", count, icon, nodeId, nodeText, nodeTextAr, parentIcon, parentName, view, filter, addon, "", "", view, orderBy));
      
      jsonRet.put(jsonObject);
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public JSONArray getHiddenValues(String nodeId, Element tree)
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
      
      String inboxTree = clsStaticData.getServiceParamValue("mmsc", "MMSEXTREE", "");
      DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
      DocumentBuilder builder = factory.newDocumentBuilder();
      Document doc = builder.parse(new InputSource(new ByteArrayInputStream(inboxTree.getBytes("utf-8"))));
      XPath xpath = XPathFactory.newInstance().newXPath();
      XPathExpression expr = xpath.compile("//NODE[@nodeId=\"" + nodeId + "\"]");
      Object exprResult = expr.evaluate(doc, XPathConstants.NODESET);
      NodeList nodeList = (NodeList)exprResult;
      Node treeNode = nodeList.item(0);
      
      viewKey = treeNode.getAttributes().getNamedItem("viewKey").getNodeValue();
      statusName = treeNode.getAttributes().getNamedItem("name").getNodeValue();
      categoryName = treeNode.getParentNode().getAttributes().getNamedItem("name").getNodeValue();
      jsonNode.put("ViewKey", viewKey);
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
}
