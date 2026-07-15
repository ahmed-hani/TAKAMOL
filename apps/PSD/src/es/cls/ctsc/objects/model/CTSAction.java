package es.cls.ctsc.objects.model;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;

import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

import ects.cls.bo.organization.OrganizationBO;
import ects.cls.solr.SolrFacet;
import es.cls.constants.CtsStaticData;
import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.search.sql.ESASQL;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.AppAPI;
import es.cls.core.sysobjects.Filter;
import es.cls.core.sysobjects.MenuAPI;
import es.cls.core.sysobjects.MenuAPI.candidateMenu;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.objects.CTSObject;
import es.cls.ctsc.objects.CTSViewOperations;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.dbo.mapping.CtsMenu;
import es.cls.services.CTSCService;


public class CTSAction{

	private String Function;
	private String FunctionType;
	private String Id;
	private String Image;
	private String Name;
	private String Parameters;
	private String ParentId;
	private String Text;
	private String Addon;
	private String MenuMode;
	private String MultiSelect;
	private String Count;
	
	public CTSAction(){}
	public CTSAction(
			String function, 
			String functionType, 
			String id,
			String image,
			String name,
			String parameters,
			String parentId,
			String text	)
	{
		this.Function = function;
		this.FunctionType = functionType;
		this.Id = id;
		this.Image = image;
		this.Name = name;
		this.Parameters = parameters;
		this.ParentId = parentId;
		this.Text = clsStaticData.transKeyWord(text, CurrentESSession.getPreferedUserLanguage());
	}
	public String getFunction() {
		return Function;
	}
	public void setFunction(String function) {
		Function = function;
	}
	public String getFunctionType() {
		return FunctionType;
	}
	public void setFunctionType(String functionType) {
		FunctionType = functionType;
	}
	public String getId() {
		return Id;
	}
	public void setId(String id) {
		Id = id;
	}
	public String getImage() {
		return Image;
	}
	public void setImage(String image) {
		Image = image;
	}
	public String getName() {
		return Name;
	}
	public void setName(String name) {
		Name = name;
	}
	public String getParameters() {
		return Parameters;
	}
	public void setParameters(String parameters) {
		Parameters = parameters;
	}
	public String getParentId() {
		return ParentId;
	}
	public void setParentId(String parentId) {
		ParentId = parentId;
	}
	public String getText() {
		return Text;
	}
	public void setText(String text) {
		Text = text;
	}
	
	public JSONArray getMenuItemsListOld(String token, Element tree) { 
	    JSONArray  jsonArray  = null;
	    String CurrentUser = null;
	    try
		{
	    	CurrentUser = CurrentCTSPreferences.getCtsUser();
	    	if(!CurrentUser.startsWith("admin")){
	    		jsonArray =  getFirstMenus(tree);
			}else{
				jsonArray = new JSONArray();
			}
			jsonArray =  getCTSMenus(token,jsonArray);
			
			if(CurrentUser.startsWith("admin"))
			{
				jsonArray =  getAdministrationMenu(token,jsonArray);
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		} 
		return jsonArray;
	}
public JSONArray getMenuItemsList(String token , boolean isNew){
    JSONArray jsonArray = null;
    JSONObject jsonAction = null;
    LinkedHashMap<String, CtsMenu> contextMenus = null;
    CtsMenu menu = null;
    try{
    	jsonArray = new JSONArray();
    	contextMenus = CtsStaticData.getInstance().getFilteredMenus(CurrentCTSPreferences.getCtsUserMenus(), isNew ? CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_CONTEXT_NEW :  CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_CONTEXT);
    	String GENERAL_SEARCH_PERMISSION = CurrentESSession.getAttributeString(CurrentCTSPreferences.GENERAL_SEARCH_PERMISSION, "");
    	String CTS_WORKFLOW_BOX = CurrentESSession.getAttributeString(CurrentCTSPreferences.P_CTS_WORKFLOW_BOX, "");
    	for(String i: contextMenus.keySet()){
    		menu = contextMenus.get(i);
    		jsonAction 	= CTSUtilities.getJsonObjectData(new CTSAction(menu.getMenu()));
    		// System.out.println("jsonAction = " + jsonAction);
//    		jsonAction 	= CTSUtilities.getJsonObjectData(new CTSAction(menu.getMenu(),CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_CONTEXT));
    		
			String adminType = CurrentESSession.getAttributeString(CurrentCTSPreferences.ADMIN_TYPE, "");
			if ((jsonAction.getString("Name").equalsIgnoreCase("ManageBranchEmployees_NEW")
					|| jsonAction.getString("Name").equalsIgnoreCase("CTS_Ext_Organization_NEW")
					|| jsonAction.getString("Name").equalsIgnoreCase("ESCTS_TemplateManagement")
					|| jsonAction.getString("Name").equalsIgnoreCase("ESCTS_WorkflowManagement")
					|| jsonAction.getString("Name").equalsIgnoreCase("ManageSystemUpdates")
					|| jsonAction.getString("Name").equalsIgnoreCase("ADMINLOGS"))
					// jsonAction.getString("Name").equalsIgnoreCase("AllCorrespondencesWorkflow_NEW")
					// -- tab workflow
					&& adminType.equalsIgnoreCase("USER"))
				continue;
			if ((jsonAction.getString("Name").equalsIgnoreCase("ManageSystemUpdates"))
					&& !adminType.equalsIgnoreCase("SUPER_ADMIN"))
				continue;
			if ((jsonAction.getString("Name").equalsIgnoreCase("ESCTS_WorkflowManagement"))
					&& !adminType.equalsIgnoreCase("SUPER_ADMIN"))
				continue;
			
			if ((jsonAction.getString("Name").equalsIgnoreCase("CTS_Ext_Organization_NEW"))
					&& !adminType.equalsIgnoreCase("SUPER_ADMIN"))
				continue;
			if (CurrentCTSPreferences.isDelegationMode()
					&& (jsonAction.getString("Name").equalsIgnoreCase("ManageBranchEmployees_NEW")
							|| jsonAction.getString("Name").equalsIgnoreCase("CTS_Ext_Organization_NEW")
							|| jsonAction.getString("Name").equalsIgnoreCase("ESCTS_TemplateManagement")
							|| jsonAction.getString("Name").equalsIgnoreCase("ESCTS_WorkflowManagement")
							|| jsonAction.getString("Name").equalsIgnoreCase("ManageSystemUpdates")
							|| jsonAction.getString("Name").equalsIgnoreCase("ESCTS_Delegations")
							|| jsonAction.getString("Name").equalsIgnoreCase("ManageFolder")											
							|| jsonAction.getString("Name").equalsIgnoreCase("ADMINLOGS"))) {
				continue;
			}
    		if ( jsonAction.getString("Name").equalsIgnoreCase("GeneralSearch") && !( GENERAL_SEARCH_PERMISSION.equalsIgnoreCase("true")))
				continue;
    		
    		if ( jsonAction.getString("Name").equalsIgnoreCase("AllCorrespondencesWorkflow_NEW") && !( CTS_WORKFLOW_BOX.equalsIgnoreCase("true")))
				continue;
    		
    		
    		if(jsonAction.getString("Name").equalsIgnoreCase("NewExternalCorrespondence_Parent")&&!CurrentESSession.getAttribute("cts_user_create_outgoing").equals("true")
    				&&!CurrentESSession.getAttribute("cts_user_create_incoming").equals("true")) {
    			continue;
    		}
    		
    		if(CurrentCTSPreferences.isDelegationMode() && !CurrentESSession.getAttribute("delegation_all_enabled").equals("true")) {
    			String menuMode = jsonAction.getString("MenuMode");
    			String menuName = jsonAction.getString("Name");
    			if(!menuMode.equals("null")) {
	    			if(menuMode.equalsIgnoreCase("Inbox")) {
	    				if(!CurrentESSession.getAttribute("delegation_inbox_enabled").equals("true")) {
	    					continue;
	    				}
	    				else {
	    					if(menuName.equals("AllCorrespondencesInboxPrivate_NEW") && !CurrentESSession.getAttribute("delegation_privacy").toString().contains("2") && !CurrentESSession.getAttribute("delegation_privacy").toString().contains("3")) {
	    						continue;
	    					}
	    				}
	    			}
	    			else if(menuMode.equalsIgnoreCase("Sent")) {
	    				if(!CurrentESSession.getAttribute("delegation_sent_enabled").equals("true")) {
	    					continue;
	    				}
	    			}
	    			else if(menuMode.equalsIgnoreCase("Created")) {
	    				if(!CurrentESSession.getAttribute("delegation_draft_enabled").equals("true")) {
	    					continue;
	    				}
	    			}
	    			else {
	    				continue;
	    			}
    			}
    		}
  		  	jsonArray.put(jsonAction);
    	}
    }catch (Exception e){
    	e.printStackTrace();
    }
    return jsonArray;
}

public JSONArray getMenuItemsList(String token ){
    JSONArray jsonArray = null;
    JSONObject jsonAction = null;
    LinkedHashMap<String, CtsMenu> contextMenus = null;
    CtsMenu menu = null;
    try{
    	jsonArray = new JSONArray();
    	contextMenus = CtsStaticData.getInstance().getFilteredMenus(CurrentCTSPreferences.getCtsUserMenus(),  CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_CONTEXT);
    	for(String i: contextMenus.keySet()){
    		menu = contextMenus.get(i);
    		jsonAction 	= CTSUtilities.getJsonObjectData(new CTSAction(menu.getMenu()));
//    		jsonAction 	= CTSUtilities.getJsonObjectData(new CTSAction(menu.getMenu(),CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_CONTEXT));
    		
    		if(CurrentCTSPreferences.isDelegationMode()) {
				String menuMode = jsonAction.getString("MenuMode");
				String menuName = jsonAction.getString("Name");
    			if(!menuMode.equals("null")) {
	    			if(menuMode.equalsIgnoreCase("Inbox")) {
	    				if(!CurrentESSession.getAttribute("delegation_inbox_enabled").equals("true")) {
	    					if(menuName.equals("AllCorrespondencesInboxPrivate_NEW") && CurrentESSession.getAttribute("delegation_privacy").equals("1")) {
	    						continue;
	    					}
	    				}
	    			}
	    			else if(menuMode.equalsIgnoreCase("Sent")) {
	    				if(!CurrentESSession.getAttribute("delegation_sent_enabled").equals("true")) {
	    					continue;
	    				}
	    			}
	    			else if(menuMode.equalsIgnoreCase("Created")) {
	    				if(!CurrentESSession.getAttribute("delegation_draft_enabled").equals("true")) {
	    					continue;
	    				}
	    			}
	    			else {
	    				continue;
	    			}
    			}
    		}
  		  	jsonArray.put(jsonAction);
    	}
    }catch (Exception e){
    	e.printStackTrace();
    }
    return jsonArray;
}

	private JSONArray getFirstMenus(Element tree)
	{
		DBUtil dbUtil = null;
	    ResultSet rs = null;
	    JSONArray  jsonRet    = null;
	    JSONObject jsonObject = null;
		String title = "";
		String menuOneLevel = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "CreateCorrespondenceMenuOneLevel", "false");
		try
		{
			jsonRet = new JSONArray();
			title = clsStaticData.transKeyWord("NewCorrespondence", CurrentESSession.getPreferedUserLanguage());
			jsonObject = CTSUtilities.getJsonObjectData(new CTSAction("","URL","2222","","new_correspondence","","0",title));
			jsonRet.put(jsonObject);
			
			List<Element> children = tree.getChildren();
			for(int i=0;i<tree.getChildren().size();i++)
			{
				Element child= children.get(i);
				//JMS -> hiding Followup menu from New correspondences
				if((child.getAttributeValue("_hasCreationRight").equalsIgnoreCase("1") || child.getAttributeValue("_hasCreationRight").equalsIgnoreCase("true")) && !("Follow Up".equalsIgnoreCase(child.getAttributeValue("name"))) )
				{
					String label = child.getAttributeValue("createLabel");
					String name  = child.getAttributeValue("name");
					String icon  = child.getAttributeValue("icon");
					String id  	 = child.getAttributeValue("id");
					String text = "";
					String nameTranslated = "";
					String function = "";
//					jsonObject   = CTSUtilities.getJsonObjectData(new CTSAction("","URL",id,icon,name,"asd","2222",label));
//					jsonRet.put(jsonObject);
					if(menuOneLevel.equalsIgnoreCase("false")){
						jsonObject   = CTSUtilities.getJsonObjectData(new CTSAction("","URL",id,icon,name,"asd","2222",label));
						jsonRet.put(jsonObject);
						if(child.getAttributeValue("_template").equals("1"))addSubMenu(jsonRet,"template",child);
						if(child.getAttributeValue("_file").equals("1"))addSubMenu(jsonRet,"file",child);
						if(child.getAttributeValue("_withoutfile").equals("1"))addSubMenu(jsonRet,"withoutfile",child);		
					}else{
						if(child.getAttributeValue("_withoutfile").equals("1")){
							id   = child.getAttributeValue("id")+"700";
//							text = "Without File";
							text = "";
							nameTranslated = child.getAttributeValue("createLabel");
							function = "window.CreateDocumentWihtoutFile('DocumentMainPageFrame','"+ nameTranslated+"' ,'"+child.getAttributeValue("name")+"','Created');";
							jsonObject   = CTSUtilities.getJsonObjectData(new CTSAction(function, "Javascript", id, child.getAttributeValue("icon"), child.getAttributeValue("name"), "", "2222", nameTranslated+" "+text));
							jsonRet.put(jsonObject);
						}
						if(child.getAttributeValue("_file").equals("1")){
							id   = child.getAttributeValue("id")+"770";
							text = "By File";
							nameTranslated = clsStaticData.transKeyWord("New "+child.getAttributeValue("name")+" Correspondence", CurrentESSession.getPreferedUserLanguage());
							String action = "'ShowPage?Template=apps/ctsc/templates/Templates/Capture.html&CSRFId="+CurrentESSession.getCSRFId()+"&UseFM=yes&documentCategory="+child.getAttributeValue("name")+"'";
							function = "window.OpenNewWindow('New "+child.getAttributeValue("name")+" Correspondence',resources_New"+child.getAttributeValue("name")+"Correspondence,"+action+",1300,580,true)";
							jsonObject   = CTSUtilities.getJsonObjectData(new CTSAction(function, "Javascript", id, child.getAttributeValue("icon"), child.getAttributeValue("name"), "", "2222", nameTranslated+" "+text));
							jsonRet.put(jsonObject);
						}
						if(child.getAttributeValue("_template").equals("1")){
							id   = child.getAttributeValue("id")+"777";
							text = clsStaticData.transKeyWord("By Template", CurrentESSession.getPreferedUserLanguage());;
							nameTranslated = clsStaticData.transKeyWord("New "+child.getAttributeValue("name")+" Correspondence", CurrentESSession.getPreferedUserLanguage());
							String action="'ShowPage?Template=apps/ctsc/templates/Templates/TemplatesForm.html&CSRFId="+CurrentESSession.getCSRFId()+"&UseFM=yes&documentCategory="+child.getAttributeValue("name")+"'";
							function = "window.OpenNewWindow('New "+child.getAttributeValue("name")+" Correspondence',resources_New"+child.getAttributeValue("name")+"Correspondence,"+action+",1300,580,true)";
							jsonObject   = CTSUtilities.getJsonObjectData(new CTSAction(function, "Javascript", id, child.getAttributeValue("icon"), child.getAttributeValue("name"), "", "2222", nameTranslated+" "+text));
							jsonRet.put(jsonObject);
						}
					}
					
				}
			}
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		return jsonRet;
	}
	
	private JSONArray getCTSMenus(String token, JSONArray jsonArray) {
		UserAPI user = null;
		try
		{
			user = new UserAPI(Long.valueOf(token));
			AppAPI objApp = new AppAPI("CTS");
//			userMenus = user.getMenus();
			
	       LinkedHashMap<String, MenuAPI> hshRolesMenus = new LinkedHashMap<String, MenuAPI>();
	        Vector<RoleAPI> vectRoles = user.getRoles();
	        for (int i = 0; i < vectRoles.size(); i++) {
	            RoleAPI objRole = vectRoles.get(i);
	            Vector<MenuAPI> vectMenus = objRole.getMenus(objApp, MenuAPI.MenuFields.S_CST_MENURANK, true, null);
	            for (int j = 0; j < vectMenus.size(); j++) {
	                MenuAPI objMenu = vectMenus.get(j);
	                if (!hshRolesMenus.containsKey(String.valueOf(objMenu.getMenu().getMenuName()))) {
	                    hshRolesMenus.put(String.valueOf(objMenu.getMenu().getMenuName()), objMenu);
	                }
	            }
	        }
	        for(MenuAPI menu : hshRolesMenus.values())
	        {
	        	if(menu.getMenu().getMenuParentMenu() != null && menu.getMenu().getMenuApplic() != null && menu.getMenu().getMenuApplic().equalsIgnoreCase("CTS"))
					if( menu.getMenu().getMenuName().startsWith("ESCTS"))
					{ 
						jsonArray = createCTSMenu(menu.getMenu(),jsonArray); 
					}
	        }
			/*for(int i=0;i<hshRolesMenus.size();i++)
			{
				candidateMenu menu = hshRolesMenus.get(i).getMenu();
				if(menu.getMenuParentMenu() != null && menu.getMenuApplic() != null && menu.getMenuApplic().equalsIgnoreCase("CTS"))
					if( menu.getMenuName().startsWith("ESCTS"))
					{ 
						jsonArray = createCTSMenu(menu,jsonArray); 
					}
			} */
		}catch (Exception e)
		{
			e.printStackTrace();
		}
		return jsonArray;
	}
	

	private JSONArray addSubMenu(JSONArray jsonRet, String type, Element node) {
 
		JSONObject menuObject = null;
		try
		{
			String action   = "";
			String params   = "";
			String function = "";
			String text     = "";
			String id		= "";
			String nameTranslated 	= "";
			if(type.equalsIgnoreCase("withoutfile"))
			{
				id   = node.getAttributeValue("id")+"700";
				text = "Without File";
				nameTranslated = clsStaticData.transKeyWord("New "+node.getAttributeValue("name")+" Correspondence", CurrentESSession.getPreferedUserLanguage());
				function = "window.CreateDocumentWihtoutFile('DocumentMainPageFrame','"+ nameTranslated+"' ,'"+node.getAttributeValue("name")+"','Created');";
			}
			else
			{
				id   = type.equalsIgnoreCase("template")?node.getAttributeValue("id")+"770":node.getAttributeValue("id")+"777";
				text = type.equalsIgnoreCase("template")?"By Template":"By File";
				if(text=="By File")
					action="'ShowPage?Template=apps/ctsc/templates/Templates/Capture.html&CSRFId="+CurrentESSession.getCSRFId()+"&UseFM=yes&documentCategory="+node.getAttributeValue("name")+"'";
				else if(text=="By Template")
					action="'ShowPage?Template=apps/ctsc/templates/Templates/TemplatesForm.html&CSRFId="+CurrentESSession.getCSRFId()+"&UseFM=yes&documentCategory="+node.getAttributeValue("name")+"'";
				function = "window.OpenNewWindow('New "+node.getAttributeValue("name")+" Correspondence',resources_New"+node.getAttributeValue("name")+"Correspondence,"+action+",1300,580,true)";
//				function = "window.OpenNewWindow('New "+node.getAttributeValue("name")+" Correspondence','"+node.getAttributeValue("label")+"',"+action+",1300,580,true)";
			
				}
			menuObject = CTSUtilities.getJsonObjectData(new CTSAction(function, "Javascript", id, node.getAttributeValue("icon"), node.getAttributeValue("name"), params, node.getAttributeValue("id"), text));
			jsonRet.put(menuObject);
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		return jsonRet;
	}
	
	private JSONArray getAdministrationMenu(String token, JSONArray jsonArray) {
		UserAPI user = null;
		Vector<MenuAPI> userMenus = null;
		
		try
		{
			user = new UserAPI(Long.valueOf(token));
			userMenus = user.getMenus();
			
			for(int i=0;i<userMenus.size();i++)
			{
				candidateMenu menu = userMenus.get(i).getMenu();
				if(menu.getMenuParentMenu() != null && menu.getMenuApplic() != null && menu.getMenuApplic().equalsIgnoreCase("CTS"))
					if( menu.getMenuName().equalsIgnoreCase("CTS_Administration"))
					{ 
						jsonArray = createMenu(menu,jsonArray); 
					}else
						if(menu.getMenuParentMenu().equalsIgnoreCase("CTS_Administration"))
						{
							jsonArray = createMenu(menu,jsonArray); 
						}
			} 
		}catch (Exception e)
		{
			e.printStackTrace();
		}
		return jsonArray;
	}
	

	private JSONArray createMenu(candidateMenu menu, JSONArray  jsonArray) {

	    JSONObject jsonMenu  = null;
	    String name = "";
	    String title = "";
	    String action = "";
	    String dkey = "";
	    String icon = "";
	    String parentId = "";
	    MenuAPI menuParent = null;
	    try
	    {
	    	name 	=  menu.getMenuName(); 
	    	title 	=  menu.getMenuTitle(); 
	    	action 	=  menu.getMenuAction();
	    	dkey    =  String.valueOf(menu.getMenuID()); 
	    	icon 	=  menu.getMenuIcon(); 
	    	menuParent 	= new MenuAPI(menu.getMenuParentMenu());
	    	parentId 	=  menu.getMenuParentMenu().equalsIgnoreCase("CTS_TLB")? "0": String.valueOf(menuParent.getMenu().getMenuID());
	    	jsonMenu 	= CTSUtilities.getJsonObjectData(new CTSAction((null == action)?null:(action+"&CSRFId="+CurrentESSession.getCSRFId()), "URL", dkey, icon, name, "", parentId, title));
	    	jsonArray.put(jsonMenu);
	    	
	    }catch (Exception e)
	    {
	    	e.printStackTrace();
	    }
    	return jsonArray;
	}
	
	private JSONArray createCTSMenu(candidateMenu menu, JSONArray  jsonArray) {

	    JSONObject jsonMenu  = null;
	    String name = "";
	    String title = "";
	    String action = "";
	    String dkey = "";
	    String icon = "";
	    String parentId = "";
	    try
	    {
	    	name 	=  clsStaticData.transKeyWord(menu.getMenuName(), CurrentESSession.getPreferedUserLanguage()); 
	    	title 	=  clsStaticData.transKeyWord(menu.getMenuTitle(), CurrentESSession.getPreferedUserLanguage()); 
	    	action 	=  menu.getMenuAction();  
	    	dkey    =  String.valueOf(menu.getMenuID()); 
	    	icon 	=  menu.getMenuIcon(); 
	    	try
	    	{
	    		parentId=  String.valueOf(new MenuAPI(menu.getMenuParentMenu()).getMenu().getMenuID());
	    	}catch (Exception e)
	    	{
	    		parentId = menu.getMenuParentMenu();
	    	}
	    	jsonMenu 	= CTSUtilities.getJsonObjectData(new CTSAction(action+"&CSRFId="+CurrentESSession.getCSRFId(), "URL", dkey, icon, name, "", parentId, title));
	    	jsonArray.put(jsonMenu);
	    	
	    }catch (Exception e)
	    {
	    	e.printStackTrace();
	    }
    	return jsonArray;
	}
	
	public JSONArray getViewActionsOld(String token, String viewName,
			String categoryId, String statusId) {
		JSONArray jsonArray = null;
		JSONObject jsonAction = null;
		String viewId = "";
		
		try
		{
			jsonArray = new JSONArray();
			viewId = CTSObject.getObjectKeyFromName(viewName);
			List<CTSViewOperations> actions = new CTSViewOperations().getListActions(categoryId, statusId,viewId);		
			for(int i=0;i<actions.size();i++)
			{
				CTSViewOperations action = actions.get(i); 
				jsonAction 	= CTSUtilities.getJsonObjectData(new CTSAction(action));
		    	jsonArray.put(jsonAction);
			}
		    	
	    }catch (Exception e)
		    {
		    	e.printStackTrace();
		    }
	    	return jsonArray;
	}
	public JSONArray getViewActions(String token, String menuType, String nodeId, String statusId) {
		JSONArray jsonArray = null;
		JSONObject jsonAction = null;
		LinkedHashMap<String, CtsMenu> linkMenus = null;
		CtsMenu menu = null;
		List<String> menuViewNames = new ArrayList<String>();
		String nodeTable = "";
		try
		{
			jsonArray = new JSONArray();
			switch (menuType) {
				case CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_GRID:
					linkMenus = CtsStaticData.getInstance().getFilteredMenus(CurrentCTSPreferences.getCtsUserMenus(), CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_GRID);
					break;
	
				case CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_WORKSPACE:
					linkMenus = CtsStaticData.getInstance().getFilteredMenus(CurrentCTSPreferences.getCtsUserMenus(), CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_WORKSPACE);
					break;
					
				default:
					linkMenus = CtsStaticData.getInstance().getFilteredMenus(CurrentCTSPreferences.getCtsUserMenus(), CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_WORKSPACE);
					break;
			}
			for(String i: linkMenus.keySet()){
		    	  menu = linkMenus.get(i);
		    	  if(menu.getMenu().getMenu().getMenuExMode() != null)
		    		  menuViewNames = Arrays.asList(menu.getMenu().getMenu().getMenuExMode().split("\\s*,\\s*"));
		    	  if(menuViewNames.contains(nodeId)) {
		    		  if(menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_FUNCTION_NAME).equals(menuType)) {
		    			  
		    		  }
		    		  jsonAction 	= CTSUtilities.getJsonObjectData(new CTSAction(menu.getMenu()));
		    		  jsonArray.put(jsonAction);
		    	  }
			}
	    }catch (Exception e)
		    {
		    	e.printStackTrace();
		    }
	    	return jsonArray;
	}
	public JSONArray getViewActions(String token, String menuType, String nodeId, String statusId, String pageName) {
		JSONArray jsonArray = null;
		JSONObject jsonAction = null;
		LinkedHashMap<String, CtsMenu> linkMenus = null;
		CtsMenu menu = null;
		List<String> menuViewNames = new ArrayList<String>();
		String nodeTable = "";
		try{
			jsonArray = new JSONArray();
			switch (menuType) {
				case CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_GRID:
					linkMenus = CtsStaticData.getInstance().getFilteredMenus(CurrentCTSPreferences.getCtsUserMenus(), CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_GRID);
					break;
	
				case CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_WORKSPACE:
					linkMenus = CtsStaticData.getInstance().getFilteredMenus(CurrentCTSPreferences.getCtsUserMenus(), CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_WORKSPACE);
					break;
			}
			if(linkMenus != null && linkMenus.size() > 0)
			{
				for(String i: linkMenus.keySet()){
			    	  menu = linkMenus.get(i);
			    	  menuViewNames = new ArrayList<String>();
			    	  if(menu.getMenu().getMenu().getMenuExMode() != null)
			    		  menuViewNames = Arrays.asList(menu.getMenu().getMenu().getMenuExMode().split("\\s*,\\s*"));
			    	  
			    	  if(menuViewNames.contains(nodeId)) {
			    		  if(menu.getConfig().isEmpty()) {
				    		  jsonAction 	= CTSUtilities.getJsonObjectData(new CTSAction(menu.getMenu()));
				    		  jsonArray.put(jsonAction);
			    		  }else {
				    		  if(menu.getConfig().containsKey(CtsStaticData.CTS_MENU_CONFIG.MENU_PAGE_NAME)) {
				    			  if(menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_PAGE_NAME).equals(pageName)) {
						    		  jsonAction 	= CTSUtilities.getJsonObjectData(new CTSAction(menu.getMenu()));
						    		  jsonArray.put(jsonAction);
					    		  }
				    		  }else {
					    		  jsonAction 	= CTSUtilities.getJsonObjectData(new CTSAction(menu.getMenu()));
					    		  jsonArray.put(jsonAction);
				    		  }
			    		  }
			    	  }
				}
			}
		    	
	    }catch (Exception e)
		    {
		    	e.printStackTrace();
		    }
	    	return jsonArray;
	}
	
	//daf
	public JSONArray getReportsList(String token) {
		DBUtil dbUtil = null;
	    JSONArray  jsonArray  = null;
	    try
		{
			jsonArray =  getCTSReports(token,new JSONArray());
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			DBUtil.close(dbUtil);
		}
		return jsonArray;
	}
	
	
	//daf
	public JSONArray getCTSReports(String token,JSONArray jsonArray ) throws Exception {
		UserAPI user = null;
		Vector<MenuAPI> userMenus = null;

		try {
			user = new UserAPI(Long.valueOf(token));
			AppAPI objApp = new AppAPI("CTS");
			// userMenus = user.getMenus();

			TreeMap<String, MenuAPI> hshRolesMenus = new TreeMap<String, MenuAPI>();
			Vector<RoleAPI> vectRoles = user.getRoles();
			for (int i = 0; i < vectRoles.size(); i++) {
				RoleAPI objRole = vectRoles.get(i);
				Vector<MenuAPI> vectMenus = objRole.getMenus(objApp, MenuAPI.MenuFields.S_CST_MENURANK, true, null);
				for (int j = 0; j < vectMenus.size(); j++) {
					MenuAPI objMenu = vectMenus.get(j);
					if (!hshRolesMenus.containsKey(String.valueOf(objMenu.getMenu().getMenuName()))) {
						hshRolesMenus.put(String.valueOf(objMenu.getMenu().getMenuName()), objMenu);
					}
				}
			}
			for (MenuAPI menu : hshRolesMenus.values()) {
				if (menu.getMenu().getMenuParentMenu() != null && menu.getMenu().getMenuApplic() != null && menu.getMenu().getMenuApplic().equalsIgnoreCase("CTS"))
					if (menu.getMenu().getMenuName().startsWith("ESCTS")) {
						if(menu.getMenu().getMenuParentMenu().equalsIgnoreCase("ESCTS-ReportsEnglish"))
							jsonArray = createCTSMenu(menu.getMenu(), jsonArray);
					}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return jsonArray;
	}

	public CTSAction(CTSViewOperations action) throws Exception
	{
		this.Function = action.getStringAttribute(CTSViewOperations.Table.FCTACTION, "");
		this.FunctionType = action.getStringAttribute(CTSViewOperations.Table.FCTTYPE, "");
		this.Id = action.getStringAttribute(CTSViewOperations.Table.ACTION_ID, "");
		this.Image =action.getStringAttribute(CTSViewOperations.Table.ICON, "");
		this.Name = action.getStringAttribute(CTSViewOperations.Table.NAME, "");
		this.Parameters = action.getStringAttribute(CTSViewOperations.Table.ACTPARAMETERS, "");
		this.ParentId = action.getStringAttribute(CTSViewOperations.Table.PARENTMENU, "");
		this.Text = action.getStringAttribute(CTSViewOperations.Table.TITLE, "");
		this.Text =  clsStaticData.transKeyWord(Text, CurrentESSession.getPreferedUserLanguage());
		
	}
	public CTSAction(MenuAPI menu) throws Exception
	{
		CtsMenu ctsMenu = new CtsMenu(menu);
		if(ctsMenu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_FUNCTION_TYPE)!=null) {
			this.FunctionType = ctsMenu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_FUNCTION_TYPE);
		}else {
			this.FunctionType = "Javascript";
		}
		if(ctsMenu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_FUNCTION_NAME)!=null) {
			this.Function = ctsMenu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_FUNCTION_NAME);
			this.MultiSelect = ctsMenu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_MULTI_SELECT);
		}else {
			this.Function = menu.getMenu().getMenuAction();
		}
		if(this.FunctionType.equals("URL")) {
			this.Function += "&NodeId=" + menu.getMenu().getMenuID();
			this.Function += "&CSRFId=" + CurrentESSession.getCSRFId();
			if(ctsMenu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_ADDON)!=null) {
				this.Function += "&JSADDON=" + ctsMenu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_ADDON);
			}
		}
		this.Id = Long.toString(menu.getMenu().getMenuID());
		this.Image = menu.getMenu().getMenuIcon();
		this.Name = menu.getMenu().getMenuName();
		this.Parameters = "";
		if(CtsStaticData.getCtsMenusMapNAME().get(menu.getMenu().getMenuParentMenu())!=null)
			this.ParentId = Long.toString(CtsStaticData.getCtsMenusMapNAME().get(menu.getMenu().getMenuParentMenu()).getMenu().getMenu().getMenuID());
		else
			this.ParentId = "0";
		this.Text = clsStaticData.transKeyWord(menu.getMenu().getMenuTitle(), CurrentESSession.getPreferedUserLanguage());
		
		if(this.Function != null && this.Function.contains("nodeId=")) {
			
			Map<String, String> attributes = populateMenuActionAttributesFromUrl(this.Function);
			String nodeId = attributes.get("nodeId");
//			this.MenuMode = CtsStaticData.getInstance().getCtsTreeMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_MODE);
			this.MenuMode = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_MODE);
		}
		
		this.Count = "";
		if(ctsMenu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_COUNT)!=null
				&& ctsMenu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_COUNT).equalsIgnoreCase("true")) {
			String dbName = ctsMenu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_DBNAME);
    		String tableName = ctsMenu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_TABLE_NAME);
    		if(tableName.contains("$")) {
	    		tableName = tableName.replace("${se.language1}", CurrentESSession.getPreferedUserLanguage());
    		}
    		SolrFacet solrFacet = null;
    		try {
        		TableDesc tdesc = new TableDesc(dbName, tableName);
        		if(SolrFacet.isSolrReady.get()){
        			 solrFacet = new SolrFacet();
        			 Filter filter = new Filter();
        		     filter.setParams(new HashtableParams());
        		        String userCode = CurrentESSession.getUserCode();
        		        
        		        String filterText = filter.getFilter(userCode,"FT",dbName, tableName+"_FT");
        		        		if(filterText.isEmpty() || filterText==null){
        		        			this.Count ="";
        		        		}else{
        		        			long numFound=solrFacet.getQueryCount(filterText);
            		        		
        		        			this.Count = numFound+"";
        		        		}
        		        		
        		}else{
        			String filter = ESASQL.getFilteredSQLQuery(null,
    	  	    			tdesc.getDBName(),
    	  	                tdesc.getTableName(),
    	  	                String.format("select count(1) from %s ", tdesc.getDBTable(), tdesc.getDBTable()),
    	  	                null,
    	  	                null);
      		  	this.Count = SqlTool.selectOneString("CTS", filter);
        		}
      		  	
    		}catch(Exception e) {
    			this.Count = "";
    		}
    		finally
    		{
    			if(solrFacet!=null)
    			solrFacet.closeSolrClient();
    		}
		}
	}
	
	private Map<String, String> populateMenuActionAttributesFromUrl(String url)
	{
		Map<String, String> result = new HashMap<String, String>();
		
		String[] splitUrl = url.split("\\?");
		String afterQuestionMark = splitUrl[1];
		
		String attributes;
		if(afterQuestionMark.contains(";"))
		{
			attributes = afterQuestionMark.split(";")[0];
		}
		else
		{
			attributes = afterQuestionMark;
		}
		
		String[] attributesArr = attributes.split("&");
		for(String attribute : attributesArr)
		{
			String[] keyvalue = attribute.split("=");
			result.put(keyvalue[0], keyvalue[1]);
		}
		
		return result;
	}
	// reports menu >>
	public JSONArray getMenuItemsListForReports(String token){
	    JSONArray jsonArray = null;
	    JSONObject jsonAction = null;
	    LinkedHashMap<String, CtsMenu> contextMenus = null;
	    CtsMenu menu = null;
	    try{
	    	jsonArray = new JSONArray();
	    	
	    	Set<String> menus = new HashSet<String>();
	    	List<String> roleMenus = CurrentCTSPreferences.getCtsUserMenus();
	    	menus.addAll(roleMenus);
	    	
	    	List<String> extraMenus = new ArrayList<String>();
	    	String adminType = CurrentESSession.getAttributeString(CurrentCTSPreferences.ADMIN_TYPE, "");
	    	String roleName = "";
	    	switch(adminType)
	    	{
	    		case OrganizationBO.SUPER_ADMIN: 
	    		{
	    			roleName = "SUPER_ADMIN_REPORTS";
	    			break;
	    		}
	    		case OrganizationBO.AMANA_ADMIN: 
	    		{
	    			roleName = "AMANA_ADMIN_REPORTS";
	    			break;
	    		}
	    		case OrganizationBO.PERMISSION_MANAGER: 
	    		{
	    			roleName = "PERMISSION_MANAGER_REPORTS";
	    			break;
	    		}
	    		default:
	    		{
	    			String isManager = CurrentESSession.getAttributeString(CurrentCTSPreferences.P_CTS_IS_MANAGER, "");
	    			if(isManager.equalsIgnoreCase("true") || isManager.equalsIgnoreCase("1"))
	    			{
	    				roleName = "DEPT_MANAGER_REPORTS";
	    			}
	    			break;
	    		}
	    	}
	    	
	    	if(!org.apache.commons.lang.StringUtils.isEmpty(roleName))
	    	{
	    		// Retrieve extra menus based on report name
	    		DBUtil dbUtil = null;
	    		ResultSet rs = null;
	    		try
	    		{
	    			dbUtil = new DBUtil();
	    			String sql = "select rm.menukey from csrolemenus rm join csrole r on rm.rolekey = r.dkey where r.name = '" + roleName + "'";
	    			rs = dbUtil.execQuery(sql);
	    			while(rs.next())
	    			{
	    				extraMenus.add(rs.getString("menukey"));
	    			}
	    		}
	    		catch(Exception ex)
	    		{
	    			ex.printStackTrace();
	    		}
	    		finally
	    		{
	    			DBUtil.closeRS(rs);
	    			DBUtil.close(dbUtil);
	    		}
	    	}
	    	menus.addAll(extraMenus);
	    	
	    	contextMenus = CtsStaticData.getInstance().getFilteredMenus(new ArrayList<String>(menus), CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_CONTEXT_NEW);
	    	for(String i: contextMenus.keySet()){
	    		menu = contextMenus.get(i);
	    		if(menu.getMenu().getMenu().getMenuParentMenu().equals("Reports_NEW")) {
	    			jsonAction 	= CTSUtilities.getJsonObjectData(new CTSAction(menu.getMenu()));
	    			jsonArray.put(jsonAction);
	    		}
	    	}
	    }catch (Exception e){
	    	e.printStackTrace();
	    }
	    return jsonArray;
	}
	// reports menu <<
}
