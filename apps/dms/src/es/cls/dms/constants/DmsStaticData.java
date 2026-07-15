package es.cls.dms.constants;

import java.text.SimpleDateFormat;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;

import org.jdom.output.XMLOutputter;
import org.json.XML;

import es.cls.core.clsStaticData;
import es.cls.core.db.TableDesc;
import es.cls.core.db.details.DetailsManager;
import es.cls.core.db.details.DetailsManager.Detail;
import es.cls.core.db.details.DetailsManager.Field;
import es.cls.core.db.details.DetailsManager.Fields;
import es.cls.core.db.details.DetailsManager.Link;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.AppAPI;
import es.cls.core.sysobjects.MenuAPI;
import es.cls.core.sysobjects.MenuAPI.MenuFields;
import es.cls.core.sysobjects.TableAPI;
import es.cls.dms.baseclass.DmsContentTypeManager;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.dbo.mappings.DmsMenu;
import es.cls.dms.service.DMSService;

public class DmsStaticData
{
     private static ConcurrentHashMap<String, TableDesc>              DmsTablesMap;
     
     private static ConcurrentHashMap<String, DmsMenu>                DmsMenusMapNAME;
     private static ConcurrentHashMap<String, DmsMenu>                DmsGridMenusMapNAME;
     private static ConcurrentHashMap<String, DmsMenu>                DmsToolBarMenusMapNAME;
     private static ConcurrentHashMap<String, DmsMenu>                DmsTreeMenusMapNAME;
     private static ConcurrentHashMap<String, DmsMenu>                DmsContexntMenusMapName;
     private static ConcurrentHashMap<String, DmsMenu>                DmsSMenusMapNAME;
     private static ConcurrentHashMap<String, DmsMenu>                DmsSiteMenusMapNAME; 
     // add menu for attachments tree in workspace
     private static ConcurrentHashMap<String, DmsMenu>                DmsWorkspaceAttachmentMenusMapNAME;   
     // add menu for attachments toolbar in workspace
     private static ConcurrentHashMap<String, DmsMenu>                DmsWorkspaceAttachmentToolbarMenusMapNAME;   
     // add menu for properties toolbar in workspace
     private static ConcurrentHashMap<String, DmsMenu>                DmsWorkspacePropertiesToolbarMenusMapNAME;   
     
     private static ConcurrentHashMap<String, DmsMenu>                DmsMenusMapID;
     private static ConcurrentHashMap<String, DmsMenu>                DmsGridMenusMapID;
     private static ConcurrentHashMap<String, DmsMenu>                DmsToolBarMenusMapID;
     private static ConcurrentHashMap<String, DmsMenu>                DmsContexntMenusMapID;
     private static ConcurrentHashMap<String, DmsMenu>                DmsTreeMenusMapID;
     private static ConcurrentHashMap<String, DmsMenu>                DmsSMenusMapID;
     private static ConcurrentHashMap<String, DmsMenu>                DmsSiteMenusMapID;
     // add menu for attachments tree in workspace
     private static ConcurrentHashMap<String, DmsMenu>                DmsWorkspaceAttachmentMenusMapID;
     // add menu for attachments toolbar in workspace
     private static ConcurrentHashMap<String, DmsMenu>                DmsWorkspaceAttachmentToolbarMenusMapID;
     // add menu for properties toolbar in workspace
     private static ConcurrentHashMap<String, DmsMenu>                DmsWorkspacePropertiesToolbarMenusMapID;
     
     private static ConcurrentHashMap<String, DmsContentTypeObject> DmsContentTypeProfileCodeMap;
     
     private static DmsStaticData                                     instance = null;
     
     public class DMS_MENU_CONSTANTS
     {
          
          public static final String DMS_MAIN_PARENT_GRID    = "DMS_GRID";
          public static final String DMS_MAIN_PARENT_TOOLBAR = "DMS_TOOLBAR";
          public static final String DMS_MAIN_PARENT_TREE    = "DMS_TREE";
          public static final String DMS_MAIN_PARENT_CONTEXT = "DMS_CONTEXT";
          public static final String DMS_MAIN_PARENT_DMS_S_MENU = "DMS_S-MENU";
          public static final String DMS_MAIN_PARENT_DMS_SITE_MENU = "DMS_SITE-MENU";
          // add menu for attachments tree in workspace
          public static final String DMS_MAIN_PARENT_DMS_WORKSPACE_ATTACHMENT = "DMS_WORKSPACE_ATTACHMENT";
          // add menu for attachments toolbar in workspace
          public static final String DMS_MAIN_PARENT_DMS_WORKSPACE_ATTACHMENT_TOOLBAR = "DMS_WORKSPACE_ATTACHMENT_TOOLBAR";
          // add menu for properties toolbar in workspace
          public static final String DMS_MAIN_PARENT_DMS_WORKSPACE_PROPERTIES_TOOLBAR = "DMS_WORKSPACE_PROPERTIES_TOOLBAR";
     }
     
     public static DmsStaticData getInstance() throws Exception
     {
          if (instance == null)
          {
               instance = new DmsStaticData();
          }
          return instance;
     }
     
     private DmsStaticData() throws Exception
     {
          DmsTablesMap = new ConcurrentHashMap<>();
          DmsMenusMapNAME = new ConcurrentHashMap<>();
          DmsGridMenusMapNAME = new ConcurrentHashMap<>();
          DmsToolBarMenusMapNAME = new ConcurrentHashMap<>();
          DmsTreeMenusMapNAME = new ConcurrentHashMap<>();
          DmsContexntMenusMapName = new ConcurrentHashMap<>();
          DmsSMenusMapNAME = new ConcurrentHashMap<>();
          DmsSiteMenusMapNAME = new ConcurrentHashMap<>();
          // add menu for attachments tree in workspace
          DmsWorkspaceAttachmentMenusMapNAME = new ConcurrentHashMap<>();
          // add menu for attachments toolbar in workspace
          DmsWorkspaceAttachmentToolbarMenusMapNAME = new ConcurrentHashMap<>();
          // add menu for properties toolbar in workspace
          DmsWorkspacePropertiesToolbarMenusMapNAME = new ConcurrentHashMap<>();
          
          DmsMenusMapID = new ConcurrentHashMap<>();
          DmsGridMenusMapID = new ConcurrentHashMap<>();
          DmsToolBarMenusMapID = new ConcurrentHashMap<>();
          DmsContexntMenusMapID = new ConcurrentHashMap<>();
          DmsTreeMenusMapID = new ConcurrentHashMap<>();
          DmsContentTypeProfileCodeMap = new ConcurrentHashMap<>();
          DmsSMenusMapID = new ConcurrentHashMap<>();
          DmsSiteMenusMapID = new ConcurrentHashMap<>();
          // add menu for attachments tree in workspace
          DmsWorkspaceAttachmentMenusMapID = new ConcurrentHashMap<>();
          // add menu for attachments toolbar in workspace
          DmsWorkspaceAttachmentToolbarMenusMapID = new ConcurrentHashMap<>();
          // add menu for properties toolbar in workspace
          DmsWorkspacePropertiesToolbarMenusMapID = new ConcurrentHashMap<>();
          
          initDmsTables();
          initDmsMenus();
          initDmsContentTypes();
     }
     
     public ConcurrentHashMap<String, TableDesc> getDmsTablesMap()
     {
          return DmsTablesMap;
     }
     
     public ConcurrentHashMap<String, DmsMenu> getDmsMenusMapNAME()
     {
          return DmsMenusMapNAME;
     }
     
     public void setDmsMenusMapNAME(ConcurrentHashMap<String, DmsMenu> dmsMenusMapNAME)
     {
          DmsMenusMapNAME = dmsMenusMapNAME;
     }
     
     public ConcurrentHashMap<String, DmsMenu> getDmsGridMenusMapNAME()
     {
          return DmsGridMenusMapNAME;
     }
     
     public void setDmsGridMenusMapNAME(ConcurrentHashMap<String, DmsMenu> dmsGridMenusMapNAME)
     {
          DmsGridMenusMapNAME = dmsGridMenusMapNAME;
     }
     
     public ConcurrentHashMap<String, DmsMenu> getDmsToolBarMenusMapNAME()
     {
          return DmsToolBarMenusMapNAME;
     }
     
     public void setDmsToolBarMenusMapNAME(ConcurrentHashMap<String, DmsMenu> dmsToolBarMenusMapNAME)
     {
          DmsToolBarMenusMapNAME = dmsToolBarMenusMapNAME;
     }
     
     public ConcurrentHashMap<String, DmsMenu> getDmsTreeMenusMapNAME()
     {
          return DmsTreeMenusMapNAME;
     }
     
     public void setDmsTreeMenusMapNAME(ConcurrentHashMap<String, DmsMenu> dmsTreeMenusMapNAME)
     {
          DmsTreeMenusMapNAME = dmsTreeMenusMapNAME;
     }
     
     public ConcurrentHashMap<String, DmsMenu> getDmsMenusMapID()
     {
          return DmsMenusMapID;
     }
     
     public void setDmsMenusMapID(ConcurrentHashMap<String, DmsMenu> dmsMenusMapID)
     {
          DmsMenusMapID = dmsMenusMapID;
     }
     
     public ConcurrentHashMap<String, DmsMenu> getDmsGridMenusMapID()
     {
          return DmsGridMenusMapID;
     }
     
     public void setDmsGridMenusMapID(ConcurrentHashMap<String, DmsMenu> dmsGridMenusMapID)
     {
          DmsGridMenusMapID = dmsGridMenusMapID;
     }
     
     public ConcurrentHashMap<String, DmsMenu> getDmsToolBarMenusMapID()
     {
          return DmsToolBarMenusMapID;
     }
     
     public void setDmsToolBarMenusMapID(ConcurrentHashMap<String, DmsMenu> dmsToolBarMenusMapID)
     {
          DmsToolBarMenusMapID = dmsToolBarMenusMapID;
     }
     
     public ConcurrentHashMap<String, DmsMenu> getDmsTreeMenusMapID()
     {
          return DmsTreeMenusMapID;
     }
     
     public void setDmsTreeMenusMapID(ConcurrentHashMap<String, DmsMenu> dmsTreeMenusMapID)
     {
          DmsTreeMenusMapID = dmsTreeMenusMapID;
     }
     
     public ConcurrentHashMap<String, DmsMenu> getDmsContexntMenusMapName()
     {
          return DmsContexntMenusMapName;
     }
     
     public void setDmsContexntMenusMapName(ConcurrentHashMap<String, DmsMenu> dmsContexntMenusMapName)
     {
          DmsContexntMenusMapName = dmsContexntMenusMapName;
     }
     
     
     public ConcurrentHashMap<String, DmsMenu> getDmsSMenusMapNAME()
     {
          return DmsSMenusMapNAME;
     }

     public void setDmsSMenusMapNAME(ConcurrentHashMap<String, DmsMenu> dmsSMenusMapNAME)
     {
          DmsSMenusMapNAME = dmsSMenusMapNAME;
     }

     public static ConcurrentHashMap<String, DmsMenu> getDmsSMenusMapID()
     {
          return DmsSMenusMapID;
     }

     public static void setDmsSMenusMapID(ConcurrentHashMap<String, DmsMenu> dmsSMenusMapID)
     {
          DmsSMenusMapID = dmsSMenusMapID;
     }

     public  ConcurrentHashMap<String, DmsMenu> getDmsSiteMenusMapNAME()
     {
          return DmsSiteMenusMapNAME;
     }

     public  void setDmsSiteMenusMapNAME(ConcurrentHashMap<String, DmsMenu> dmsSiteMenusMapNAME)
     {
          DmsSiteMenusMapNAME = dmsSiteMenusMapNAME;
     }

     public static ConcurrentHashMap<String, DmsMenu> getDmsSiteMenusMapID()
     {
          return DmsSiteMenusMapID;
     }

     public static void setDmsSiteMenusMapID(ConcurrentHashMap<String, DmsMenu> dmsSiteMenusMapID)
     {
          DmsSiteMenusMapID = dmsSiteMenusMapID;
     }

     public ConcurrentHashMap<String, DmsMenu> getDmsContexntMenusMapID()
     {
          return DmsContexntMenusMapID;
     }
     
     public void setDmsContexntMenusMapID(ConcurrentHashMap<String, DmsMenu> dmsContexntMenusMapID)
     {
          DmsContexntMenusMapID = dmsContexntMenusMapID;
     }
     
     public ConcurrentHashMap<String, DmsContentTypeObject> getDmsContentTypeProfileCodeMap()
     {
          return DmsContentTypeProfileCodeMap;
     }
     
     // add menu for attachments tree in workspace
     public ConcurrentHashMap<String, DmsMenu> getDmsWorkspaceAttachmentMenusMapNAME(){
          return DmsWorkspaceAttachmentMenusMapNAME;
     }
     public void setDmsWorkspaceAttachmentMenusMapNAME(ConcurrentHashMap<String, DmsMenu> dmsWorkspaceAttachmentMenusMapNAME){
    	 DmsWorkspaceAttachmentMenusMapNAME = dmsWorkspaceAttachmentMenusMapNAME;
     }
     
     public ConcurrentHashMap<String, DmsMenu> getDmsWorkspaceAttachmentMenusMapID(){
          return DmsWorkspaceAttachmentMenusMapID;
     }
     public void setDmsWorkspaceAttachmentMenusMapID(ConcurrentHashMap<String, DmsMenu> dmsWorkspaceAttachmentMenusMapID){
    	 DmsWorkspaceAttachmentMenusMapID = dmsWorkspaceAttachmentMenusMapID;
     }
     
     // add menu for attachments toolbar in workspace
     public ConcurrentHashMap<String, DmsMenu> getDmsWorkspaceAttachmentToolbarMenusMapNAME(){
          return DmsWorkspaceAttachmentToolbarMenusMapNAME;
     }
     public void setDmsWorkspaceAttachmentToolbarMenusMapNAME(ConcurrentHashMap<String, DmsMenu> dmsWorkspaceAttachmentToolbarMenusMapNAME){
    	 DmsWorkspaceAttachmentToolbarMenusMapNAME = dmsWorkspaceAttachmentToolbarMenusMapNAME;
     }
     
     public ConcurrentHashMap<String, DmsMenu> getDmsWorkspaceAttachmentToolbarMenusMapID(){
          return DmsWorkspaceAttachmentToolbarMenusMapID;
     }
     public void setDmsWorkspaceAttachmentToolbarMenusMapID(ConcurrentHashMap<String, DmsMenu> dmsWorkspaceAttachmentToolbarMenusMapID){
    	 DmsWorkspaceAttachmentToolbarMenusMapID = dmsWorkspaceAttachmentToolbarMenusMapID;
     }
     
     // add menu for properties toolbar in workspace
     public ConcurrentHashMap<String, DmsMenu> getDmsWorkspacePropertiesToolbarMenusMapNAME(){
          return DmsWorkspacePropertiesToolbarMenusMapNAME;
     }
     public void setDmsWorkspacePropertiesToolbarMenusMapNAME(ConcurrentHashMap<String, DmsMenu> dmsWorkspacePropertiesToolbarMenusMapNAME){
    	 DmsWorkspacePropertiesToolbarMenusMapNAME = dmsWorkspacePropertiesToolbarMenusMapNAME;
     }
     
     public ConcurrentHashMap<String, DmsMenu> getDmsWorkspacePropertiesToolbarMenusMapID(){
          return DmsWorkspacePropertiesToolbarMenusMapID;
     }
     public void setDmsWorkspacePropertiesToolbarMenusMapID(ConcurrentHashMap<String, DmsMenu> dmsWorkspacePropertiesToolbarMenusMapID){
    	 DmsWorkspacePropertiesToolbarMenusMapID = dmsWorkspacePropertiesToolbarMenusMapID;
     }
     
     private void initDmsContentTypes() throws Exception
     {
          
          DmsContentTypeManager CTM = null;
          
          CTM = new DmsContentTypeManager();
          
          for (DmsContentTypeObject contentObject : CTM.getAllAvailableContentTypes())
          {
               DmsContentTypeProfileCodeMap.put(contentObject.getHdsprofile() , contentObject);
               DmsContentTypeProfileCodeMap.put(contentObject.getID() , contentObject);
          }
          
     }
     
     private void initDmsTables() throws Exception
     {
          
          AppAPI dmsApplication = new AppAPI(DMSService.DMS_APPLICATION_NAME);
          
          Vector<TableAPI> tables = dmsApplication.getTables(DMSService.DBName);
          if (DmsTablesMap != null)
          {
               System.out.println("Intializing DMS Tables Map .... ");
               for (TableAPI table : tables)
               {
                    try
                    {
                         System.out.println(table.getTable().getTableName() + "  ::  Loaded");
                         DmsTablesMap.put(table.getTable().getTableName() , new TableDesc(String.valueOf(table.getTable().getTableID())));
                         DmsTablesMap.put(String.valueOf(table.getTable().getTableID()) ,
                                   new TableDesc(String.valueOf(table.getTable().getTableID())));
                         
                    }
                    catch (Exception e)
                    {
                         clsStaticData.tra.warn(e.getMessage());
                    }
               }
          }
          
     }
     
     private void initDmsMenus() throws Exception
     {
          AppAPI dmsApplication = new AppAPI(DMSService.DMS_APPLICATION_NAME);
          
          // Vector<MenuAPI> allMenus = dmsApplication.getMenus();
          Vector<MenuAPI> allMenus = dmsApplication.getMenus(MenuFields.S_CST_MENURANK , true , "");
          
          System.out.println("Intializing DMS Menus Map .... ");
          for (MenuAPI menu : allMenus)
          {
        	  if((menu.getMenu().getMenuID()+"").equals("40126")){
        		  System.out.println("");
        	  }
        	  try {
               System.out.println(menu.getMenu().getMenuName() + "  ::  Loaded");
               DmsMenu dmsMenu = new DmsMenu(menu);
               if (menu.getMenu().getMenuName() != null && menu.getMenu().getMenuName().contains("ES-DMS-"))
               {
                    System.out.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-");
                    System.out.println(XML.toJSONObject(new XMLOutputter().outputString(menu.getJDOM())).getJSONObject("Menu"));
                    System.out.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-");
               }
               
               if (!DmsMenusMapID.containsKey(String.valueOf(menu.getMenu().getMenuID())))
               {
                    DmsMenusMapID.put(String.valueOf(menu.getMenu().getMenuID()) , dmsMenu);
                    DmsMenusMapNAME.put(menu.getMenu().getMenuName() , dmsMenu);
               }
               if (menu != null)
                    if (menu.getMenu() != null)
                         if (menu.getMenu().getMenuTarget() != null)
                              
                              if (menu.getMenu().getMenuTarget().contains(DMS_MENU_CONSTANTS.DMS_MAIN_PARENT_CONTEXT))
                              {
                                   if (!DmsContexntMenusMapID.containsKey(String.valueOf(menu.getMenu().getMenuID())))
                                   {
                                        DmsContexntMenusMapID.put(String.valueOf(menu.getMenu().getMenuID()) ,
                                                  DmsMenusMapNAME.get(menu.getMenu().getMenuName()));
                                        DmsContexntMenusMapName.put(menu.getMenu().getMenuName() , DmsMenusMapNAME.get(menu.getMenu().getMenuName()));
                                   }
                              }
               if (menu.getMenu().getMenuParentMenu() != null)
               {
                    
                    //System.out.println("Parent:" + menu.getMenu().getMenuParentMenu());
                    if (!DmsMenusMapNAME.containsKey(menu.getMenu().getMenuParentMenu()))
                    {
                         MenuAPI parentMenu = null;
                         try
                         {                              
                              parentMenu = new MenuAPI(menu.getMenu().getMenuParentMenu());
                              
                              if (!DmsMenusMapID.containsKey(String.valueOf(parentMenu.getMenu().getMenuID())))
                              {
                                   DmsMenu parentDmsMenu = new DmsMenu(parentMenu);
                                   DmsMenusMapID.put(String.valueOf(parentMenu.getMenu().getMenuID()) , parentDmsMenu);
                                   DmsMenusMapNAME.put(parentMenu.getMenu().getMenuName() , parentDmsMenu);
                                   
                              }
                              
                         }
                         catch (Exception e)
                         {
                              e.printStackTrace();
                              continue;
                              
                         }
                         
                    }
                    /*
                     * else { dmsMenu.setMenu(DmsMenusMapNAME.get(menu.getMenu().getMenuParentMenu()).getMenu()); }
                     */
                    List<String> childrenMenus = DmsMenusMapNAME.get(menu.getMenu().getMenuParentMenu()).getChildren();
                    
                    if (!childrenMenus.contains(String.valueOf(menu.getMenu().getMenuID())))
                    {
                         childrenMenus.add(String.valueOf(menu.getMenu().getMenuID()));
                    }
                    
               }
               else
               {
                    /*
                     * if (menu != null) if (menu.getMenu() != null) if (menu.getMenu().getMenuTarget() != null)
                     * 
                     * if (menu.getMenu().getMenuTarget().contains(DMS_MENU_CONSTANTS.DMS_MAIN_PARENT_CONTEXT)) { if (!DmsContexntMenusMapID.containsKey(String.valueOf(menu.getMenu().getMenuID()))) { DmsGridMenusMapID.put(String.valueOf(menu.getMenu().getMenuID()) , DmsMenusMapNAME.get(menu.getMenu().getMenuName())); DmsContexntMenusMapName.put(menu.getMenu().getMenuName() , DmsMenusMapNAME.get(menu.getMenu().getMenuName())); } }
                     */
                    if (DMS_MENU_CONSTANTS.DMS_MAIN_PARENT_GRID.equals(menu.getMenu().getMenuTarget()))
                    {
                         if (!DmsGridMenusMapID.containsKey(String.valueOf(menu.getMenu().getMenuID())))
                         {
                              DmsGridMenusMapID.put(String.valueOf(menu.getMenu().getMenuID()) , DmsMenusMapNAME.get(menu.getMenu().getMenuName()));
                              DmsGridMenusMapNAME.put(menu.getMenu().getMenuName() , DmsMenusMapNAME.get(menu.getMenu().getMenuName()));
                         }
                    }
                    if (DMS_MENU_CONSTANTS.DMS_MAIN_PARENT_TOOLBAR.equals(menu.getMenu().getMenuTarget()))
                    {
                         if (!DmsToolBarMenusMapID.containsKey(String.valueOf(menu.getMenu().getMenuID())))
                         {
                              DmsToolBarMenusMapID.put(String.valueOf(menu.getMenu().getMenuID()) ,
                                        DmsMenusMapNAME.get(menu.getMenu().getMenuName()));
                              DmsToolBarMenusMapNAME.put(menu.getMenu().getMenuName() , DmsMenusMapNAME.get(menu.getMenu().getMenuName()));
                         }
                    }
                    if (DMS_MENU_CONSTANTS.DMS_MAIN_PARENT_TREE.equals(menu.getMenu().getMenuTarget()))
                    {
                         
                         if (!DmsTreeMenusMapID.containsKey(String.valueOf(menu.getMenu().getMenuID())))
                         {
                              DmsTreeMenusMapID.put(String.valueOf(menu.getMenu().getMenuID()) , DmsMenusMapNAME.get(menu.getMenu().getMenuName()));
                              DmsTreeMenusMapNAME.put(menu.getMenu().getMenuName() , DmsMenusMapNAME.get(menu.getMenu().getMenuName()));
                         }
                    }
                    if (DMS_MENU_CONSTANTS.DMS_MAIN_PARENT_DMS_S_MENU.equals(menu.getMenu().getMenuTarget()))
                    {
                         
                         if (!DmsSMenusMapID.containsKey(String.valueOf(menu.getMenu().getMenuID())))
                         {
                              DmsSMenusMapID.put(String.valueOf(menu.getMenu().getMenuID()) , DmsMenusMapNAME.get(menu.getMenu().getMenuName()));
                              DmsSMenusMapNAME.put(menu.getMenu().getMenuName() , DmsMenusMapNAME.get(menu.getMenu().getMenuName()));
                         }
                    }
                    if (DMS_MENU_CONSTANTS.DMS_MAIN_PARENT_DMS_SITE_MENU.equals(menu.getMenu().getMenuTarget()))
                    {
                         
                         if (!DmsSiteMenusMapID.containsKey(String.valueOf(menu.getMenu().getMenuID())))
                         {
                              DmsSiteMenusMapID.put(String.valueOf(menu.getMenu().getMenuID()) , DmsMenusMapNAME.get(menu.getMenu().getMenuName()));
                              DmsSiteMenusMapNAME.put(menu.getMenu().getMenuName() , DmsMenusMapNAME.get(menu.getMenu().getMenuName()));
                         }
                    }
                    // add menu for attachments tree in workspace
                    if (DMS_MENU_CONSTANTS.DMS_MAIN_PARENT_DMS_WORKSPACE_ATTACHMENT.equals(menu.getMenu().getMenuTarget())){
                         if (!DmsWorkspaceAttachmentMenusMapID.containsKey(String.valueOf(menu.getMenu().getMenuID()))){
                        	  DmsWorkspaceAttachmentMenusMapID.put(String.valueOf(menu.getMenu().getMenuID()) , DmsMenusMapNAME.get(menu.getMenu().getMenuName()));
                              DmsWorkspaceAttachmentMenusMapNAME.put(menu.getMenu().getMenuName() , DmsMenusMapNAME.get(menu.getMenu().getMenuName()));
                         }
                    }
                    // add menu for attachments toolbar in workspace
                    if (DMS_MENU_CONSTANTS.DMS_MAIN_PARENT_DMS_WORKSPACE_ATTACHMENT_TOOLBAR.equals(menu.getMenu().getMenuTarget())){
                         if (!DmsWorkspaceAttachmentToolbarMenusMapID.containsKey(String.valueOf(menu.getMenu().getMenuID()))){
                        	  DmsWorkspaceAttachmentToolbarMenusMapID.put(String.valueOf(menu.getMenu().getMenuID()) , DmsMenusMapNAME.get(menu.getMenu().getMenuName()));
                              DmsWorkspaceAttachmentToolbarMenusMapNAME.put(menu.getMenu().getMenuName() , DmsMenusMapNAME.get(menu.getMenu().getMenuName()));
                         }
                    }
                    // add menu for properties toolbar in workspace
                    if (DMS_MENU_CONSTANTS.DMS_MAIN_PARENT_DMS_WORKSPACE_PROPERTIES_TOOLBAR.equals(menu.getMenu().getMenuTarget())){
                         if (!DmsWorkspacePropertiesToolbarMenusMapID.containsKey(String.valueOf(menu.getMenu().getMenuID()))){
                        	  DmsWorkspacePropertiesToolbarMenusMapID.put(String.valueOf(menu.getMenu().getMenuID()) , DmsMenusMapNAME.get(menu.getMenu().getMenuName()));
                              DmsWorkspacePropertiesToolbarMenusMapNAME.put(menu.getMenu().getMenuName() , DmsMenusMapNAME.get(menu.getMenu().getMenuName()));
                         }
                    }
               }
     		  
	     	  }catch (Exception e) {
				}
          }
          
     }
     
     public void reloadTables() throws Exception
     {
          DmsTablesMap.clear();
          initDmsTables();
     }
     
     public void reloadMenus() throws Exception
     {
          DmsMenusMapID.clear();
          
          DmsMenusMapNAME.clear();
          DmsGridMenusMapNAME.clear();
          DmsToolBarMenusMapNAME.clear();
          DmsTreeMenusMapNAME.clear();
          DmsContexntMenusMapName.clear();
          DmsSMenusMapNAME.clear();
          DmsSiteMenusMapNAME.clear();
          // add menu for attachments tree in workspace
          DmsWorkspaceAttachmentMenusMapNAME.clear();
          // add menu for attachments toolbar in workspace
          DmsWorkspaceAttachmentToolbarMenusMapNAME.clear();
          // add menu for properties toolbar in workspace
          DmsWorkspacePropertiesToolbarMenusMapNAME.clear();
          
          DmsMenusMapID.clear();
          DmsGridMenusMapID.clear();
          DmsToolBarMenusMapID.clear();
          DmsContexntMenusMapID.clear();
          DmsTreeMenusMapID.clear();
          DmsSMenusMapID.clear();
          DmsSiteMenusMapID.clear();
          // add menu for attachments tree in workspace
          DmsWorkspaceAttachmentMenusMapID.clear();
          // add menu for attachments toolbar in workspace
          DmsWorkspaceAttachmentToolbarMenusMapID.clear();
          // add menu for properties toolbar in workspace
          DmsWorkspacePropertiesToolbarMenusMapID.clear();
          
          initDmsMenus();
          
          
     }
     
     public void reloadContentTyps() throws Exception
     {
          DmsContentTypeProfileCodeMap.clear();
          initDmsContentTypes();
     }
     
    
     
     public static String getLinks(String sField, String sValue, TableDesc tdesc)
     {
          String sReturn , sControl;
          sReturn = sValue;
          
          sControl = tdesc.getFieldProp(sField , "control");
          if (sControl.startsWith("link") || sControl.startsWith("thes") || sControl.startsWith("tm") || sControl.startsWith("typoAtt"))
          {
               try
               {
                    sReturn = clsStaticData.getInstance().getKeyValues(tdesc , sField , sReturn , CurrentESSession.getPreferedUserLanguage());
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error(e.getMessage() , e);
               }
          }
          if (sControl.startsWith("list"))
          {
               try
               {
                    sReturn = clsStaticData.getCodedListValues(tdesc , sField , sReturn);
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error(e.getMessage() , e);
               }
          }
          if (sControl.startsWith("details"))
          {
               try
               {
                    sReturn = "";
                    DetailsManager dm = new DetailsManager(tdesc);
                    List<Detail> fieldsDetail = dm.getDetails(sField , sValue , "query");
                    for (Detail detail : fieldsDetail)
                    {
                         Iterator<Link> it = detail.getLinks().iterator();
                         if (sReturn.length() > 0)
                         {
                              sReturn += " ";
                         }
                         String visibleValue = "";
                         while (it.hasNext())
                         {
                              Link link = it.next();
                              Fields fields = link.getRecords().getFields();
                              Iterator<Field> fieldIt = fields.iterator();
                              while (fieldIt.hasNext())
                              {
                                   Field f = fieldIt.next();
                                   if (visibleValue.length() > 0)
                                   {
                                        visibleValue += "/";
                                   }
                                   visibleValue += f.getVisibleValue();
                              }
                         }
                         sReturn += visibleValue;
                    }
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error(e.getMessage() , e);
               }
          }
          
          boolean bFormat = true;
          
          SimpleDateFormat dfIDF = clsStaticData.dfIDF;
          SimpleDateFormat dfVDF = clsStaticData.dfVDF;
          
          if (tdesc != null)
          {
               String strIDF = tdesc.getControlItem(sField , "InternalFormat" , "");
               String strVDF = tdesc.getControlItem(sField , "VisibleFormat" , "");
               if (!strIDF.equals(""))
               {
                    dfIDF = new SimpleDateFormat(strIDF);
                    bFormat = true;
               }
               if (!strVDF.equals(""))
               {
                    dfVDF = new SimpleDateFormat(strVDF);
                    bFormat = true;
               }
          }
          
          if (tdesc != null && (!clsStaticData.getInstance().sameDateFormat() || bFormat))
          {
               String strFName = sField.toUpperCase();
               if (!sReturn.equals("") && tdesc.isDate(strFName))
               {
                    
                    java.util.Date date = null;
                    try
                    {
                         if (dfVDF != null)
                              date = dfIDF.parse(sReturn);
                         
                    }
                    catch (Exception e)
                    {
                         clsStaticData.tra.error(e.getMessage() , e);
                    }
                    if (date != null)
                    {
                         sReturn = dfVDF.format(date);
                    }
               }
          }
          
          return sReturn;
     }
     
}
