package es.cls.dms.baseclass;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;

import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.dbo.NodePropertiesDBObject;
import es.cls.dms.dbo.mappings.DmsMenu;
import es.cls.doc.ESDocParams;

public class DmsMenuManager
{
     
     public DmsMenuManager()
     {
     }
     
     public Vector<DmsMenu> getGridMenus(String nodeType, String Specific) throws Exception
     {
          ConcurrentHashMap<String, DmsMenu> menus = DmsStaticData.getInstance().getDmsGridMenusMapNAME();
          
          Comparator<ConcurrentHashMap.Entry<String, DmsMenu>> comp = new Comparator<ConcurrentHashMap.Entry<String, DmsMenu>>()
          {
               public int compare(ConcurrentHashMap.Entry<String, DmsMenu> o1, ConcurrentHashMap.Entry<String, DmsMenu> o2)
               {
                    int v1 = (int) o1.getValue().getMenu().getMenu().getMenuRank();
                    int v2 = (int) o2.getValue().getMenu().getMenu().getMenuRank();
                    return v1 - v2;
               }
          };
          LinkedList<ConcurrentHashMap.Entry<String, DmsMenu>> menusList = new LinkedList<ConcurrentHashMap.Entry<String, DmsMenu>>(menus.entrySet());
          java.util.Collections.sort(menusList , comp);
          Vector<DmsMenu> GridMenusMap = new Vector<DmsMenu>();
          int j = 0;
          String menuName="";
          for (int i = 0; i < menusList.size(); i++)
          {
               ConcurrentHashMap.Entry<String, DmsMenu> dmsMenu = menusList.get(i);
               // gazar for not display table prop to users just dms admin.
               menuName=dmsMenu.getValue().getMenu().getMenu().getMenuName();
               if("ES-DMS-G-TableProp".equals(menuName) && "false".equals(CurrentESSession.getAttributeString("isAdmin","false")) )
            	   continue;
               if (!"true".equals(dmsMenu.getValue().getMenu().getMenu().getMenuInactive()))
               {
                    if (Specific != null)
                    {
                         if (Specific.equals(dmsMenu.getValue().getMenu().getMenu().getMenuInactive()))
                         {
                              GridMenusMap.add(j , dmsMenu.getValue());
                              j++;
                              
                         }
                    }
                    else
                    {
                         
                         if (nodeType == null)
                         {
                              
                              GridMenusMap.add(j , dmsMenu.getValue());
                              j++;
                         }
                         else if (("1".equals(nodeType) && "Multiple".equals(dmsMenu.getValue().getMenu().getMenu().getMenuInactive()))
                                   || ("0".equals(nodeType) && "Single".equals(dmsMenu.getValue().getMenu().getMenu().getMenuInactive()))
                                   || dmsMenu.getValue().getMenu().getMenu().getMenuInactive() == null)
                         {
                              
                              GridMenusMap.add(j , dmsMenu.getValue());
                              j++;
                         }
                    }
               }
               
          }
          return GridMenusMap;
          
     }
     public Vector<DmsMenu> getSiteMenus() throws Exception
     {
          ConcurrentHashMap<String, DmsMenu> menus = DmsStaticData.getInstance().getDmsSiteMenusMapNAME();
          Comparator<ConcurrentHashMap.Entry<String, DmsMenu>> comp = new Comparator<ConcurrentHashMap.Entry<String, DmsMenu>>()
          {
               public int compare(ConcurrentHashMap.Entry<String, DmsMenu> o1, ConcurrentHashMap.Entry<String, DmsMenu> o2)
               {
                    Long v1 = o1.getValue().getMenu().getMenu().getMenuRank();
                    Long v2 = o2.getValue().getMenu().getMenu().getMenuRank();
                    return v1.compareTo(v2);
                    
               }
          };
          LinkedList<ConcurrentHashMap.Entry<String, DmsMenu>> menusList = new LinkedList<ConcurrentHashMap.Entry<String, DmsMenu>>(menus.entrySet());
          java.util.Collections.sort(menusList , comp);
          Vector<DmsMenu> siteMenusMap = new Vector<DmsMenu>();
          int j = 0;
          for (int i = 0; i < menusList.size(); i++)
          {
               ConcurrentHashMap.Entry<String, DmsMenu> dmsMenu = menusList.get(i);
               if (!"true".equals(dmsMenu.getValue().getMenu().getMenu().getMenuInactive()))
               {
                    if (dmsMenu.getValue().getMenu().getMenu().getMenuInactive() == null)
                    {
                         siteMenusMap.add(j , dmsMenu.getValue());
                         j++;
                    }
               }
               
          }
          
        
          return siteMenusMap;
     }
     
     public Vector<DmsMenu> getMainMenus() throws Exception
     {
          ConcurrentHashMap<String, DmsMenu> menus = DmsStaticData.getInstance().getDmsSMenusMapNAME();
          Comparator<ConcurrentHashMap.Entry<String, DmsMenu>> comp = new Comparator<ConcurrentHashMap.Entry<String, DmsMenu>>()
          {
               public int compare(ConcurrentHashMap.Entry<String, DmsMenu> o1, ConcurrentHashMap.Entry<String, DmsMenu> o2)
               {
                    Long v1 = o1.getValue().getMenu().getMenu().getMenuRank();
                    Long v2 = o2.getValue().getMenu().getMenu().getMenuRank();
                    return v1.compareTo(v2);
                    
               }
          };
          LinkedList<ConcurrentHashMap.Entry<String, DmsMenu>> menusList = new LinkedList<ConcurrentHashMap.Entry<String, DmsMenu>>(menus.entrySet());
          java.util.Collections.sort(menusList , comp);
          Vector<DmsMenu> mainMenusMap = new Vector<DmsMenu>();
          int j = 0;
          for (int i = 0; i < menusList.size(); i++)
          {
               ConcurrentHashMap.Entry<String, DmsMenu> dmsMenu = menusList.get(i);
               if (!"true".equals(dmsMenu.getValue().getMenu().getMenu().getMenuInactive()))
               {
                    if (dmsMenu.getValue().getMenu().getMenu().getMenuInactive() == null)
                    {
                         mainMenusMap.add(j , dmsMenu.getValue());
                         j++;
                    }
               }
               
          }
          
        
          return mainMenusMap;
     }
     
     public Vector<DmsMenu> getContextMenus(String nodeType) throws Exception
     {
          ConcurrentHashMap<String, DmsMenu> menus = DmsStaticData.getInstance().getDmsContexntMenusMapName();
          Comparator<ConcurrentHashMap.Entry<String, DmsMenu>> comp = new Comparator<ConcurrentHashMap.Entry<String, DmsMenu>>()
          {
               public int compare(ConcurrentHashMap.Entry<String, DmsMenu> o1, ConcurrentHashMap.Entry<String, DmsMenu> o2)
               {
                    Long v1 = o1.getValue().getMenu().getMenu().getMenuRank();
                    Long v2 = o2.getValue().getMenu().getMenu().getMenuRank();
                    return v1.compareTo(v2);
                    
               }
          };
          LinkedList<ConcurrentHashMap.Entry<String, DmsMenu>> menusList = new LinkedList<ConcurrentHashMap.Entry<String, DmsMenu>>(menus.entrySet());
          java.util.Collections.sort(menusList , comp);
          Vector<DmsMenu> ContextMenusMap = new Vector<DmsMenu>();
          int j = 0;
          for (int i = 0; i < menusList.size(); i++)
          {
               ConcurrentHashMap.Entry<String, DmsMenu> dmsMenu = menusList.get(i);
               if (!"true".equals(dmsMenu.getValue().getMenu().getMenu().getMenuInactive()))
               {
                    if (nodeType == null)
                    {
                         
                         ContextMenusMap.add(j , dmsMenu.getValue());
                         j++;
                    }
                    else if (("1".equals(nodeType) && "Multiple".equals(dmsMenu.getValue().getMenu().getMenu().getMenuInactive()))
                              || ("0".equals(nodeType) && "Single".equals(dmsMenu.getValue().getMenu().getMenu().getMenuInactive()))
                              || dmsMenu.getValue().getMenu().getMenu().getMenuInactive() == null)
                    {
                         // TreeMenusMap.add(dmsMenu.getValue().getMenu().getMenu().getMenuRank(),dmsMenu.getValue());
                         ContextMenusMap.add(j , dmsMenu.getValue());
                         j++;
                    }
               }
               
          }
          
          /*
           * ConcurrentHashMap<String, DmsMenu> Menus = DmsStaticData.getInstance().getDmsContexntMenusMapName(); Vector<DmsMenu> ContextMenusMap = new Vector<DmsMenu>(); for (Entry<String, DmsMenu> dmsMenu : Menus.entrySet()) { if (!"true".equals(dmsMenu.getValue().getMenu().getMenu().getMenuInactive())) ContextMenusMap.add(dmsMenu.getValue());
           * 
           * }
           */
          return ContextMenusMap;
     }
     
     public Vector<DmsMenu> getTreeMenus(String nodeType, String typeNodeCFR) throws Exception
     {
          ConcurrentHashMap<String, DmsMenu> menus = DmsStaticData.getInstance().getDmsTreeMenusMapNAME();
          
          Comparator<ConcurrentHashMap.Entry<String, DmsMenu>> comp = new Comparator<ConcurrentHashMap.Entry<String, DmsMenu>>()
          {
               public int compare(ConcurrentHashMap.Entry<String, DmsMenu> o1, ConcurrentHashMap.Entry<String, DmsMenu> o2)
               {
                    int v1 = (int) o1.getValue().getMenu().getMenu().getMenuRank();
                    int v2 = (int) o2.getValue().getMenu().getMenu().getMenuRank();
                    return v1 - v2;
               }
          };
          LinkedList<ConcurrentHashMap.Entry<String, DmsMenu>> menusList = new LinkedList<ConcurrentHashMap.Entry<String, DmsMenu>>(menus.entrySet());
          java.util.Collections.sort(menusList , comp);
          Vector<DmsMenu> TreeMenusMap = new Vector<DmsMenu>();
          int j = 0;
          for (int i = 0; i < menusList.size(); i++)
          {
               ConcurrentHashMap.Entry<String, DmsMenu> dmsMenu = menusList.get(i);
               if (!"true".equals(dmsMenu.getValue().getMenu().getMenu().getMenuInactive()))
               {
                    if ((typeNodeCFR.equals(NodePropertiesDBObject.NODE_TYPE.CABINET)
                              && NodePropertiesDBObject.NODE_TYPE.CABINET.equals(dmsMenu.getValue().getMenu().getMenu().getMenuAction()))
                              || (typeNodeCFR.equals(NodePropertiesDBObject.NODE_TYPE.FOLDER)
                                        && NodePropertiesDBObject.NODE_TYPE.FOLDER.equals(dmsMenu.getValue().getMenu().getMenu().getMenuAction()))
                              || dmsMenu.getValue().getMenu().getMenu().getMenuAction() == null)
                    {
                         
                         if (nodeType == null)
                         {
                              
                              TreeMenusMap.add(j , dmsMenu.getValue());
                              j++;
                         }
                         else if (("1".equals(nodeType) && "Multiple".equals(dmsMenu.getValue().getMenu().getMenu().getMenuInactive()))
                                   || ("0".equals(nodeType) && "Single".equals(dmsMenu.getValue().getMenu().getMenu().getMenuInactive()))
                                   || dmsMenu.getValue().getMenu().getMenu().getMenuInactive() == null)
                         {
                              
                              // TreeMenusMap.add(dmsMenu.getValue().getMenu().getMenu().getMenuRank(),dmsMenu.getValue());
                              TreeMenusMap.add(j , dmsMenu.getValue());
                              j++;
                         }
                    }
               }
               
          }
          
          return TreeMenusMap;
     }
     

     // add menu for attachments tree in workspace
     public Vector<DmsMenu> getWorkspaceAttachmentMenus() throws Exception{
          ConcurrentHashMap<String, DmsMenu> menus = DmsStaticData.getInstance().getDmsWorkspaceAttachmentMenusMapNAME();
          Comparator<ConcurrentHashMap.Entry<String, DmsMenu>> comp = new Comparator<ConcurrentHashMap.Entry<String, DmsMenu>>(){
               public int compare(ConcurrentHashMap.Entry<String, DmsMenu> o1, ConcurrentHashMap.Entry<String, DmsMenu> o2){
                    Long v1 = o1.getValue().getMenu().getMenu().getMenuRank();
                    Long v2 = o2.getValue().getMenu().getMenu().getMenuRank();
                    return v1.compareTo(v2);
               }
          };
          LinkedList<ConcurrentHashMap.Entry<String, DmsMenu>> menusList = new LinkedList<ConcurrentHashMap.Entry<String, DmsMenu>>(menus.entrySet());
          java.util.Collections.sort(menusList , comp);
          Vector<DmsMenu> workspaceAttachmntMenusMap = new Vector<DmsMenu>();
          int j = 0;
          for (int i = 0; i < menusList.size(); i++){
               ConcurrentHashMap.Entry<String, DmsMenu> dmsMenu = menusList.get(i);
               if (!"true".equals(dmsMenu.getValue().getMenu().getMenu().getMenuInactive())){
                    if (dmsMenu.getValue().getMenu().getMenu().getMenuInactive() == null){
                    	workspaceAttachmntMenusMap.add(j , dmsMenu.getValue());
                         j++;
                    }
               }
          }
          return workspaceAttachmntMenusMap;
     }
     
     // add menu for attachments toolbar in workspace
     public Vector<DmsMenu> getWorkspaceAttachmentToolbarMenus() throws Exception{
          ConcurrentHashMap<String, DmsMenu> menus = DmsStaticData.getInstance().getDmsWorkspaceAttachmentToolbarMenusMapNAME();
          Comparator<ConcurrentHashMap.Entry<String, DmsMenu>> comp = new Comparator<ConcurrentHashMap.Entry<String, DmsMenu>>(){
               public int compare(ConcurrentHashMap.Entry<String, DmsMenu> o1, ConcurrentHashMap.Entry<String, DmsMenu> o2){
                    Long v1 = o1.getValue().getMenu().getMenu().getMenuRank();
                    Long v2 = o2.getValue().getMenu().getMenu().getMenuRank();
                    return v1.compareTo(v2);
               }
          };
          LinkedList<ConcurrentHashMap.Entry<String, DmsMenu>> menusList = new LinkedList<ConcurrentHashMap.Entry<String, DmsMenu>>(menus.entrySet());
          java.util.Collections.sort(menusList , comp);
          Vector<DmsMenu> workspaceAttachmntToolbarMenusMap = new Vector<DmsMenu>();
          int j = 0;
          for (int i = 0; i < menusList.size(); i++){
               ConcurrentHashMap.Entry<String, DmsMenu> dmsMenu = menusList.get(i);
               if (!"true".equals(dmsMenu.getValue().getMenu().getMenu().getMenuInactive())){
                    if (dmsMenu.getValue().getMenu().getMenu().getMenuInactive() == null){
                    	workspaceAttachmntToolbarMenusMap.add(j , dmsMenu.getValue());
                         j++;
                    }
               }
          }
          return workspaceAttachmntToolbarMenusMap;
     }

     // add menu for properties toolbar in workspace
     public Vector<DmsMenu> getWorkspacePropertiesToolbarMenus() throws Exception{
          ConcurrentHashMap<String, DmsMenu> menus = DmsStaticData.getInstance().getDmsWorkspacePropertiesToolbarMenusMapNAME();
          Comparator<ConcurrentHashMap.Entry<String, DmsMenu>> comp = new Comparator<ConcurrentHashMap.Entry<String, DmsMenu>>(){
               public int compare(ConcurrentHashMap.Entry<String, DmsMenu> o1, ConcurrentHashMap.Entry<String, DmsMenu> o2){
                    Long v1 = o1.getValue().getMenu().getMenu().getMenuRank();
                    Long v2 = o2.getValue().getMenu().getMenu().getMenuRank();
                    return v1.compareTo(v2);
               }
          };
          LinkedList<ConcurrentHashMap.Entry<String, DmsMenu>> menusList = new LinkedList<ConcurrentHashMap.Entry<String, DmsMenu>>(menus.entrySet());
          java.util.Collections.sort(menusList , comp);
          Vector<DmsMenu> workspacePropertiesToolbarMenusMap = new Vector<DmsMenu>();
          int j = 0;
          for (int i = 0; i < menusList.size(); i++){
               ConcurrentHashMap.Entry<String, DmsMenu> dmsMenu = menusList.get(i);
               if (!"true".equals(dmsMenu.getValue().getMenu().getMenu().getMenuInactive())){
                    if (dmsMenu.getValue().getMenu().getMenu().getMenuInactive() == null){
                    	workspacePropertiesToolbarMenusMap.add(j , dmsMenu.getValue());
                         j++;
                    }
               }
          }
          return workspacePropertiesToolbarMenusMap;
     }
     
     /*
      * public Vector<DmsMenu> getToolBarMenus() throws Exception { ConcurrentHashMap<String, DmsMenu> menus = DmsStaticData.getInstance().getDmsToolBarMenusMapNAME();
      * 
      * // ConcurrentHashMap<String, DmsMenu> Menus = DmsStaticData.getInstance().getDmsToolBarMenusMapNAME(); Comparator<ConcurrentHashMap.Entry<String, DmsMenu>> comp = new Comparator<ConcurrentHashMap.Entry<String, DmsMenu>>() { public int compare(ConcurrentHashMap.Entry<String, DmsMenu> o1, ConcurrentHashMap.Entry<String, DmsMenu> o2) { int v1 = (int) o1.getValue().getMenu().getMenu().getMenuRank(); int v2 = (int) o2.getValue().getMenu().getMenu().getMenuRank(); return v2 - v1; } };
      * 
      * LinkedList<ConcurrentHashMap.Entry<String, DmsMenu>> menusList = new LinkedList<ConcurrentHashMap.Entry<String, DmsMenu>>(menus.entrySet()); java.util.Collections.sort(menusList , comp); Vector<DmsMenu> ToolBarMenusMap = new Vector<DmsMenu>(); int j = 0; for (int i = 0; i < menusList.size(); i++) { ConcurrentHashMap.Entry<String, DmsMenu> dmsMenu = menusList.get(i); if (!"true".equals(dmsMenu.getValue().getMenu().getMenu().getMenuInactive())) { //
      * TreeMenusMap.add(dmsMenu.getValue().getMenu().getMenu().getMenuRank(),dmsMenu.getValue()); ToolBarMenusMap.add(j , dmsMenu.getValue()); j++; }
      * 
      * } return ToolBarMenusMap; }
      */
     
     public JSONArray getSubMenu(List<String> childMenus, Set<String> allowedMenus, NodePropertiesDBObject nodeProject)
     {
          DmsMenu childDmsMenu = null;
          JSONArray childrenContext = new JSONArray();
          JSONObject childrensingleContextMenu = new JSONObject();
          try
          {
               for (String childMenu : childMenus)
               {
                    childDmsMenu = DmsStaticData.getInstance().getDmsContexntMenusMapID().get(childMenu);
                    childrensingleContextMenu = new JSONObject();
                    
                    if (!allowedMenus.contains(String.valueOf(childDmsMenu.getMenu().getMenu().getMenuID())))
                         continue;
                    if (childDmsMenu.getMenu().getMenu().getMenuParentMenu() == null)
                         continue;
                    if ("True".equalsIgnoreCase(childDmsMenu.getMenu().getMenu().getMenuInactive()))
                         
                         continue;
                    
                    if ("0".equals(nodeProject.getISADOCUMENT()) && "Multiple".equals(childDmsMenu.getMenu().getMenu().getMenuInactive()))
                         
                         continue;
                    
                    if ("1".equals(nodeProject.getISADOCUMENT()) && "Single".equals(childDmsMenu.getMenu().getMenu().getMenuInactive()))
                         continue;
                    if (("VERSIONING").equals(childDmsMenu.getMenu().getMenu().getMenuAction()))
                    {
                         String versioning = "";
                         if (nodeProject.getNODETYPE().equals(NodePropertiesDBObject.NODE_TYPE.CABINET))
                              versioning = nodeProject.getVERSIONING();
                         else
                         {
                              NodePropertiesDBObject parentCabProperties = new NodePropertiesDBObject(nodeProject.getPARENT_CAB_PROP());
                              versioning = parentCabProperties.getVERSIONING();
                         }
                         
                         if (versioning.equals(ESDocParams.REVISION_TYPE_REPLACE))
                         {
                              continue;
                         }
                    }
                    if (childDmsMenu.getMenu().getMenu().getMenuJsBloc() != null)
                    {
                         childrensingleContextMenu.put("Order" , childDmsMenu.getMenu().getMenu().getMenuRank());
                         if (childDmsMenu.getMenu().getMenu().getMenuJsBloc().contains("();"))
                              childrensingleContextMenu.put("cmd" , childDmsMenu.getMenu().getMenu().getMenuJsBloc().replace("();" , ""));
                         else
                              childrensingleContextMenu.put("cmd" , childDmsMenu.getMenu().getMenu().getMenuJsBloc());
                    }
                    // singleContextMenu.put("title" , dmsMenu.getMenu().getMenu().getMenuTitle());
                    
                    childrensingleContextMenu.put("title" , clsStaticData.transKeyWord(childDmsMenu.getMenu().getMenu().getMenuTitle() ,
                              CurrentESSession.getPreferedUserLanguage()));
                    
                    // singleContextMenu.put("title" , dmsMenu.getMenu().getMenu().getMenuName());
                    childrensingleContextMenu.put("uiIcon" , childDmsMenu.getMenu().getMenu().getMenuIcon());
                    childrensingleContextMenu.put("Target" , childDmsMenu.getMenu().getMenu().getMenuTarget());
                    if (childDmsMenu.getChildren().size() > 0)
                         childrensingleContextMenu.put("children" , getSubMenu(childDmsMenu.getChildren() , allowedMenus , nodeProject));
                    childrenContext.put(childrensingleContextMenu);
                    
               }
               return childrenContext;
          }
          catch (Exception e)
          {
               // TODO: handle exception
          }
          return null;
     }
     
}
