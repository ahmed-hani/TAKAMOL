package es.cls.mmsc.objects.model;

import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.TreeMap;
import java.util.Vector;

import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.AppAPI;
import es.cls.core.sysobjects.MenuAPI;
import es.cls.core.sysobjects.MenuAPI.candidateMenu;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.ctsc.objects.CTSObject;
import es.cls.ctsc.objects.CTSViewOperations;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.dms.service.DMSService;
import es.cls.services.MMSCService;
import es.cts.CTSService;

public class MMSAction{

	private String Function;
	private String FunctionType;
	private String Id;
	private String Image;
	private String Name;
	private String Parameters;
	private String ParentId;
	private String Text;
	
	public MMSAction(){}
	public MMSAction(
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
	
	public JSONArray getMenuItemsList(String token, Element tree) { 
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
			//jsonArray =  getCTSMenus(token,jsonArray);
			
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
	
	private JSONArray getFirstMenus(Element tree)
	{
		DBUtil dbUtil = null;
	    ResultSet rs = null;
	    JSONArray  jsonRet    = null;
	    JSONObject jsonObject = null;
		String title = "";
		String menuOneLevel = clsStaticData.getServiceParamValue(MMSCService.SERVICE_NAME_MMSC, "CreateCorrespondenceMenuOneLevel", "false");
		try
		{
			jsonRet = new JSONArray();
//			title = clsStaticData.transKeyWord("NewCorrespondence", CurrentESSession.getPreferedUserLanguage());
//			jsonObject = MMSUtilities.getJsonObjectData(new MMSAction("","URL","2222","","new_correspondence","","0",title));
//			jsonRet.put(jsonObject);
			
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
//					jsonObject   = MMSUtilities.getJsonObjectData(new CTSAction("","URL",id,icon,name,"asd","2222",label));
//					jsonRet.put(jsonObject);
					if(menuOneLevel.equalsIgnoreCase("false")){
						jsonObject   = MMSUtilities.getJsonObjectData(new MMSAction("","URL",id,icon,name,"asd","0",label));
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
							jsonObject   = MMSUtilities.getJsonObjectData(new MMSAction(function, "Javascript", id, child.getAttributeValue("icon"), child.getAttributeValue("name"), "", "0", nameTranslated+" "+text));
							jsonRet.put(jsonObject);
						}
						if(child.getAttributeValue("_file").equals("1")){
							id   = child.getAttributeValue("id")+"770";
							text = "By File";
							nameTranslated = clsStaticData.transKeyWord("New "+child.getAttributeValue("name")+" Correspondence", CurrentESSession.getPreferedUserLanguage());
							String action = "'ShowPage?Template=apps/ctsc/templates/Templates/Capture.html&CSRFId="+CurrentESSession.getCSRFId()+"&UseFM=yes&documentCategory="+child.getAttributeValue("name")+"'";
							function = "window.OpenNewWindow('New "+child.getAttributeValue("name")+" Correspondence',resources_New"+child.getAttributeValue("name")+"Correspondence,"+action+",1300,580,true)";
							jsonObject   = MMSUtilities.getJsonObjectData(new MMSAction(function, "Javascript", id, child.getAttributeValue("icon"), child.getAttributeValue("name"), "", "0", nameTranslated+" "+text));
							jsonRet.put(jsonObject);
						}
						if(child.getAttributeValue("_template").equals("1")){
							id   = child.getAttributeValue("id")+"777";
							text = "By Template";
							nameTranslated = clsStaticData.transKeyWord("New "+child.getAttributeValue("name")+" Correspondence", CurrentESSession.getPreferedUserLanguage());
							String action="'ShowPage?Template=apps/ctsc/templates/Templates/TemplatesForm.html&CSRFId="+CurrentESSession.getCSRFId()+"&UseFM=yes&documentCategory="+child.getAttributeValue("name")+"'";
							function = "window.OpenNewWindow('New "+child.getAttributeValue("name")+" Correspondence',resources_New"+child.getAttributeValue("name")+"Correspondence,"+action+",1300,580,true)";
							jsonObject   = MMSUtilities.getJsonObjectData(new MMSAction(function, "Javascript", id, child.getAttributeValue("icon"), child.getAttributeValue("name"), "", "0", nameTranslated+" "+text));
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
			menuObject = MMSUtilities.getJsonObjectData(new MMSAction(function, "Javascript", id, node.getAttributeValue("icon"), node.getAttributeValue("name"), params, node.getAttributeValue("id"), text));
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
	    	jsonMenu 	= MMSUtilities.getJsonObjectData(new MMSAction((null == action)?null:(action+"&CSRFId="+CurrentESSession.getCSRFId()), "URL", dkey, icon, name, "", parentId, title));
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
	    	jsonMenu 	= MMSUtilities.getJsonObjectData(new MMSAction(action+"&CSRFId="+CurrentESSession.getCSRFId(), "URL", dkey, icon, name, "", parentId, title));
	    	jsonArray.put(jsonMenu);
	    	
	    }catch (Exception e)
	    {
	    	e.printStackTrace();
	    }
    	return jsonArray;
	}
	
	public JSONArray getViewActions(String token, String viewName,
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
				jsonAction 	= MMSUtilities.getJsonObjectData(new MMSAction(action));
		    	jsonArray.put(jsonAction);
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

	public MMSAction(CTSViewOperations action) throws Exception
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
	
}
