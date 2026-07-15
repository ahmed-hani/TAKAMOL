package es.cls.dbo.mapping;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;

import org.apache.chemistry.opencmis.commons.impl.json.JSONArray;
import org.jdom.output.XMLOutputter;
import org.json.JSONObject;
import org.json.XML;

import es.cls.constants.CtsStaticData;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.MenuAPI;
import es.cls.core.sysobjects.MenuAPI.MenuFields;

public class CtsMenu
{
     protected clsParams params;
     private MenuAPI      menu;
     private List<String> children;
     
     public CtsMenu(MenuAPI menu, List<String> children)
     {
          this.menu = menu;
          this.children = children;
     }
     
     public CtsMenu(MenuAPI menu)
     {
          this.menu = menu;
          this.children = new ArrayList<String>();
     }
     
     public MenuAPI getMenu()
     {
          return menu;
     }
     
     public void setMenu(MenuAPI menu)
     {
          this.menu = menu;
     }
     
     public List<String> getChildren()
     {
          return children;
     }
     
     public void setChildren(List<String> children)
     {
          this.children = children;
     }
     
     public JSONObject toJSON() throws Exception
     {
          String lang=CurrentESSession.getPreferedUserLanguage();
          JSONObject CtsMenuJSON = XML.toJSONObject(new XMLOutputter().outputString(menu.getJDOM())).getJSONObject("Menu");
          
          CtsMenuJSON.put(MenuFields.S_CST_MENUCAPTION , clsStaticData.transKeyWord(CtsMenuJSON.get(MenuFields.S_CST_MENUTITLE).toString() , lang) );
          
          
          JSONArray childrenMenus = new JSONArray();
          LinkedHashMap<String, CtsMenu> allMenus = CtsStaticData.getInstance().getCtsMenusMapID();
          
          for (String child : children)
          {
               childrenMenus.add(allMenus.get(child).toJSON());
          }
          CtsMenuJSON.put("CHILDREN" , childrenMenus);
          
          return CtsMenuJSON;
     }
     
     public JSONObject toJSON(Set<String> allowed,String NodeType) throws Exception
     {
          String lang=CurrentESSession.getPreferedUserLanguage();
          JSONObject CtsMenuJSON = XML.toJSONObject(new XMLOutputter().outputString(menu.getJDOM())).getJSONObject("Menu");
          
          CtsMenuJSON.put(MenuFields.S_CST_MENUCAPTION , clsStaticData.transKeyWord(CtsMenuJSON.get(MenuFields.S_CST_MENUTITLE).toString() , lang) );
          
          JSONArray childrenMenus = new JSONArray();
          LinkedHashMap<String, CtsMenu> allMenus = CtsStaticData.getInstance().getCtsMenusMapID();
          
          for (String child : children)
               if(null != child)
                   if(allMenus.get(child).getMenu().getMenu().getMenuInactive()==null)
                       if(allowed.contains(child))
                            childrenMenus.add(allMenus.get(child).toJSON(allowed,NodeType));
          
          CtsMenuJSON.put("CHILDREN" , childrenMenus);
          
          return CtsMenuJSON;
     }
     
     public JSONObject toJSON(Set<String> allowed,String NodeType, String menuType) throws Exception
     {
          String lang=CurrentESSession.getPreferedUserLanguage();
          JSONObject CtsMenuJSON = XML.toJSONObject(new XMLOutputter().outputString(menu.getJDOM())).getJSONObject("Menu");
          
          CtsMenuJSON.put(MenuFields.S_CST_MENUCAPTION , clsStaticData.transKeyWord(CtsMenuJSON.get(MenuFields.S_CST_MENUTITLE).toString() , lang) );
          
          JSONArray childrenMenus = new JSONArray();
          LinkedHashMap<String, CtsMenu> allMenus = null;
          
          if(menuType.equals(CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_TREE))
        	  allMenus = CtsStaticData.getInstance().getCtsTreeMenusMapID();
          if(menuType.equals(CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_GRID))
        	  allMenus = CtsStaticData.getInstance().getCtsGridMenusMapID();
          if(menuType.equals(CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_CONTEXT))
        	  allMenus = CtsStaticData.getInstance().getCtsContexntMenusMapID();
          if(menuType.equals(CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_WORKSPACE))
        	  allMenus = CtsStaticData.getInstance().getCtsWorkspaceMenusMapID();
          
          for (String child : children)
               if(null != child)
                   if(allMenus.get(child).getMenu().getMenu().getMenuInactive()==null)
                       if(allowed.contains(child))
                            childrenMenus.add(allMenus.get(child).toJSON(allowed,NodeType));

          CtsMenuJSON.put("CHILDREN" , childrenMenus);
          
          return CtsMenuJSON;
     }
     public HashMap<String, String> getConfig()
     {
	     HashMap<String, String> configMap = new HashMap<>();
	     String actionConfig = menu.getMenu().getMenuAction();
	     String[] configList = null;
	
	     if(actionConfig!=null) {
	    	 configList = actionConfig.split(";");
	    	 for (int i = 0; i < configList.length; i++) {
	    		 if(configList[i].contains("=")){
		    		 configMap.put((configList[i].split("="))[0], (configList[i].split("=",2))[1]);
	    		 }
	    	 }
	     }
	
	     return configMap;
     }
}
