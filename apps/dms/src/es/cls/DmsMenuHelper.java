package es.cls;

import java.sql.Types;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;

import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.AppAPI;
import es.cls.core.sysobjects.MenuAPI;
import es.cls.core.sysobjects.MenuAPI.candidateMenu;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.FilteredTableDesc;
import es.cls.dms.coreext.definitions.ViewList;
import es.cls.dms.coreext.definitions.ViewObject;
import es.cls.dms.coreext.definitions.ViewsFactory;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.dms.utils.DmsReportAction;

public class DmsMenuHelper
{

	
	public JSONArray getReportsList() {
	    JSONArray  jsonArray  = null;
	    try
		{
			jsonArray =  getDMSReports(new JSONArray());
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}

		return jsonArray;
	}
	
	
	//daf
	public JSONArray getDMSReports(JSONArray jsonArray) throws Exception {
		UserAPI user = null;
		Vector<MenuAPI> userMenus = null;

		try {
			
			user = new UserAPI(CurrentESSession.getUserCode());
			AppAPI objApp = new AppAPI("DMS");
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
				if (menu.getMenu().getMenuParentMenu() != null && menu.getMenu().getMenuApplic() != null && menu.getMenu().getMenuApplic().equalsIgnoreCase("DMS"))
						if(menu.getMenu().getMenuParentMenu().equalsIgnoreCase("ES-DMS-SITE-RPT_GEN"))
							jsonArray = createReportMenu(menu.getMenu(), jsonArray);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return jsonArray;
	}	
	
	private JSONArray createReportMenu(candidateMenu menu, JSONArray  jsonArray) {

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
	    	jsonMenu 	= DmsReportAction.getJsonObjectData(new DmsReportAction(action+"&CSRFId="+CurrentESSession.getCSRFId(), "URL", dkey, icon, name, "", parentId, title));
	    	jsonArray.put(jsonMenu);
	    	
	    }catch (Exception e)
	    {
	    	e.printStackTrace();
	    }
    	return jsonArray;
	}	
	
     public static Set<String> getMenuAllowedMenuList(int permissionLevel) throws DMSException
     {
          Set<String> allowedSet = null;
          try
          {
               allowedSet = new HashSet<String>();
               
               ViewsFactory<ViewObject> viewFactory = null;
               ArrayList<FilteredTableDesc> filteredList = null;
                         ArrayList<es.cls.core.db.DBUtil.Field> vFieldsWhere = null;
                         ConcurrentHashMap<String, TableDesc> dmsTablesMap  = null;
               try{

                    dmsTablesMap = DmsStaticData.getInstance().getDmsTablesMap();
                    filteredList = new ArrayList<FilteredTableDesc>();
                     vFieldsWhere = new ArrayList<>();
                    
                    FilteredTableDesc permMenus = new FilteredTableDesc( dmsTablesMap.get(DmsPermissionHelper.TABLE_V_PERM_MENUS.TABLENAME) , null);
                    filteredList.add(permMenus);
                    
                    vFieldsWhere.add(new Field(DmsPermissionHelper.TABLE_V_PERM_MENUS.PERMISSION_LEVEL , permissionLevel , Types.VARCHAR));
                    vFieldsWhere.add(new Field(DmsPermissionHelper.TABLE_V_PERM_MENUS.CHECKI , "1" , Types.VARCHAR));
                    StringBuffer query = new StringBuffer();

                    query.append(DmsQueries.SELECT_EXPRESSION);
                    query.append(DmsPermissionHelper.TABLE_V_PERM_MENUS.DKEY);
                    query.append(DmsQueries.FROM_EXPRESSION);
                    query.append(DmsPermissionHelper.TABLE_V_PERM_MENUS.TABLENAME);
                    query.append(DmsQueries.WHERE_EXPRESSION);
                    query.append(DmsPermissionHelper.TABLE_V_PERM_MENUS.PERMISSION_LEVEL);
                    query.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
                    query.append(DmsQueries.AND_EXPRESSION);
                    query.append(DmsPermissionHelper.TABLE_V_PERM_MENUS.CHECKI);
                    query.append(DmsQueries.EQUAL_EXPRESSION_VALUE);

                    
                    viewFactory = new ViewsFactory<ViewObject>(ViewObject.class , DMSService.DBName);
                    viewFactory.list(query.toString() , filteredList , vFieldsWhere, null);
                    ViewList<ViewObject> menuKeys = viewFactory.list(query.toString() , filteredList , vFieldsWhere,null);
                    
                    for(ViewObject viewObj : menuKeys )
                    {
                         allowedSet.add((String)viewObj.getAttribute(DmsPermissionHelper.TABLE_V_PERM_MENUS.DKEY));
                         
                    }
                    
                    return allowedSet;
                    
                    
               }catch(Exception e)
               {
                    throw new DMSException(DMS_ERROR.PERMISSON_ERROR , e);
               }
               
          }
          catch (Exception e)
          {
             throw   new DMSException(DMS_ERROR.MENU_PERMISSION , e);
          }
          finally {
               
          }
     }
     
     
     public static Set<String> getRoleMenus() throws ESException
     {
          HashSet<String> menuSet = new HashSet<String>();
//          UserAPI userAPI = new UserAPI(CurrentESSession.getUserCode());
//          AppAPI a= new AppAPI("DMS");
//          String dmsRole = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "defaultDMSRole", "DMS User");
//          RoleAPI dfltRole = new RoleAPI(dmsRole);
//          RoleAPI roleAPI = new RoleAPI(Long.parseLong(CurrentESSession.getAttribute("dmsUserDefaultDepartmentId").toString()));
          
          
          if(clsStaticData.isAdminAllowed(CurrentESSession.getUserCode()))
          {
//              for (MenuAPI menuApi : a.getMenus())
//              {
//                   menuSet.add(String.valueOf(menuApi.getMenu().getMenuID()));
//              }
          }
          else
          {
//              for (RoleAPI roles : userAPI.getRoles())
//              {
////                   for (MenuAPI menuApi : dfltRole.getMenus())
////                   {
////                        menuSet.add(String.valueOf(menuApi.getMenu().getMenuID()));
////                   }
////                   for (MenuAPI menuApi : roleAPI.getMenus())
////                   {
////                	   menuSet.add(String.valueOf(menuApi.getMenu().getMenuID()));
////                   }
//            	  
//        	  for (MenuAPI menuApi : roles.getMenus())
//                {
//             	   menuSet.add(String.valueOf(menuApi.getMenu().getMenuID()));
//                }
//              }      
              String[] menuIdList = SqlTool.selectFirstColumnToTabString("dPortal", "select rlm.menukey from csrole rl, csrolemenus rlm"
              		+ " where rl.dkey = rlm.rolekey and rl.name in ("+CurrentESSession.getAttribute("userroles")+",'DMS User')");
              for (int i = 0; i < menuIdList.length; i++) {
            	  menuSet.add(menuIdList[i]);
			  }
          }

          
          
          return menuSet;
     }
}
