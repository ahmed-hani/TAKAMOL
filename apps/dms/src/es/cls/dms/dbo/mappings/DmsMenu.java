package es.cls.dms.dbo.mappings;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.chemistry.opencmis.commons.impl.json.JSONArray;
import org.jdom.output.XMLOutputter;
import org.json.JSONObject;
import org.json.XML;

import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.MenuAPI;
import es.cls.core.sysobjects.MenuAPI.MenuFields;
import es.cls.dms.constants.DmsStaticData;

public class DmsMenu
{
     protected clsParams params;
     private MenuAPI      menu;
     private List<String> children;
     
     public DmsMenu(MenuAPI menu, List<String> children)
     {
          this.menu = menu;
          this.children = children;
     }
     
     public DmsMenu(MenuAPI menu)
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
          JSONObject dmsMenuJSON = XML.toJSONObject(new XMLOutputter().outputString(menu.getJDOM())).getJSONObject("Menu");
          
          dmsMenuJSON.put(MenuFields.S_CST_MENUCAPTION , clsStaticData.transKeyWord(dmsMenuJSON.get(MenuFields.S_CST_MENUTITLE).toString() , lang) );
          
          
          JSONArray childrenMenus = new JSONArray();
          ConcurrentHashMap<String, DmsMenu> allMenus = DmsStaticData.getInstance().getDmsMenusMapID();
          
          for (String child : children)
          {
               childrenMenus.add(allMenus.get(child).toJSON());
          }
          dmsMenuJSON.put("CHILDREN" , childrenMenus);
          
          return dmsMenuJSON;
     }
     
     public JSONObject toJSON(Set<String> allowed,String NodeType) throws Exception
     {
          String lang=CurrentESSession.getPreferedUserLanguage();
          JSONObject dmsMenuJSON = XML.toJSONObject(new XMLOutputter().outputString(menu.getJDOM())).getJSONObject("Menu");
          
          dmsMenuJSON.put(MenuFields.S_CST_MENUCAPTION , clsStaticData.transKeyWord(dmsMenuJSON.get(MenuFields.S_CST_MENUTITLE).toString() , lang) );
          
          
          JSONArray childrenMenus = new JSONArray();
          ConcurrentHashMap<String, DmsMenu> allMenus = DmsStaticData.getInstance().getDmsMenusMapID();
          
          for (String child : children)
          {
               if(null != child)
               {
                   if(allMenus.get(child).getMenu().getMenu().getMenuInactive()==null)
                       if(allowed.contains(child))
                            childrenMenus.add(allMenus.get(child).toJSON(allowed,NodeType));
                  
                  if("1".equals(NodeType) && "Multiple".equals(allMenus.get(child).getMenu().getMenu().getMenuInactive()))
                       if(allowed.contains(child))
                            childrenMenus.add(allMenus.get(child).toJSON(allowed,NodeType));
                       
                  
                  if("0".equals(NodeType) && "Single".equals(allMenus.get(child).getMenu().getMenu().getMenuInactive()))
                       if(allowed.contains(child))
                            childrenMenus.add(allMenus.get(child).toJSON(allowed,NodeType));            	   
               }
          }
          dmsMenuJSON.put("CHILDREN" , childrenMenus);
          
          return dmsMenuJSON;
     }
     
}
