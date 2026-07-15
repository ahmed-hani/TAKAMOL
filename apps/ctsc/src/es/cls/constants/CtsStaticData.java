package es.cls.constants;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import com.google.common.base.Strings;
import org.apache.commons.lang.ArrayUtils;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.AppAPI;
import es.cls.core.sysobjects.MenuAPI;
import es.cls.core.sysobjects.MenuAPI.MenuFields;
import es.cls.core.tools.SqlTool;
import es.cls.dbo.mapping.CtsMenu;
import es.cls.services.CTSCService;

public class CtsStaticData
{
     private static LinkedHashMap<String, CtsMenu>                CtsMenusMapNAME;
     private static LinkedHashMap<String, CtsMenu>                CtsTreeMenusMapNAME;
     private static LinkedHashMap<String, CtsMenu>                CtsContexntMenusMapName;
     private static LinkedHashMap<String, CtsMenu>                CtsContexntMenusNewMapName;
     private static LinkedHashMap<String, CtsMenu>                CtsGridMenusMapNAME;
     private static LinkedHashMap<String, CtsMenu>                CtsWorkspaceMenusMapNAME;
     private static LinkedHashMap<String, CtsMenu>                CtsDelegationTreeMenusMapNAME;
     private static LinkedHashMap<String, CtsMenu>                CtsOtherMenusMapNAME;
     
     private static LinkedHashMap<String, CtsMenu>                CtsMenusMapID;
     private static LinkedHashMap<String, CtsMenu>                CtsTreeMenusMapID;
     private static LinkedHashMap<String, CtsMenu>                CtsContexntMenusMapID;
     private static LinkedHashMap<String, CtsMenu>                CtsContexntMenusNewMapID;
     private static LinkedHashMap<String, CtsMenu>                CtsGridMenusMapID;
     private static LinkedHashMap<String, CtsMenu>                CtsWorkspaceMenusMapID;
     private static LinkedHashMap<String, CtsMenu>                CtsDelegationTreeMenusMapID;
     private static LinkedHashMap<String, CtsMenu>                CtsOtherMenusMapID;
     
     private static List<String> emailPriorityList;
     
     private static Map<String, List<LookupBean>>                ctsLookupMap;
     private static CtsStaticData                                     instance = null;
     
     public class CTS_MENU_CONSTANTS
     {
    	 public static final String CTS_MAIN_PARENT_TREE    			= "CTS_TREE";
    	 public static final String CTS_MAIN_PARENT_CONTEXT 			= "CTS_CONTEXT";
    	 public static final String CTS_MAIN_PARENT_CONTEXT_NEW 		= "CTS_CONTEXT_NEW";
    	 public static final String CTS_MAIN_PARENT_GRID    			= "CTS_GRID";
    	 public static final String CTS_MAIN_PARENT_WORKSPACE 			= "CTS_WORKSPACE";
    	 public static final String CTS_MAIN_PARENT_TREE_DELEGATION    	= "CTS_TREE_DELEGATION";
    	 public static final String CTS_MAIN_PARENT_OTHER_MENU    		= "CTS_OTHER_MENU";
     }
     
     public class CTS_MENU_CONFIG
     {
    	 public static final String MENU_COUNT    					= "count";
    	 public static final String MENU_TABLE_NAME 				= "tableName";
    	 public static final String MENU_ORDER_BY    				= "orderBy";
    	 public static final String MENU_FOLDER_VIEW 				= "folderView";
    	 public static final String MENU_DBNAME 					= "dbName";
    	 public static final String MENU_INBOX_TYPE 				= "inboxType";
    	 public static final String MENU_FUNCTION_NAME 				= "functionName";
    	 public static final String MENU_FUNCTION_TYPE 				= "functionType";
    	 public static final String MENU_PAGE_NAME 					= "pageName";
    	 public static final String MENU_DELEGATION_FIELD_NAME 		= "delegationFieldName";
    	 public static final String MENU_MOBILE 					= "mobile";
    	 public static final String MENU_MODE 						= "mode";
    	 public static final String MENU_RECEIVER_STRUCT 			= "receiverStruct";
    	 public static final String MENU_DETAILS_TABLE 				= "detailTable";
    	 public static final String MENU_STATUS 					= "status";
    	 public static final String MENU_CATEGORY 					= "category";
    	 public static final String MENU_ADDON 						= "addon";
    	 public static final String MENU_SEQUANCE_TABLE_VIEW_NAME	= "sequanceTableViewName";
    	 public static final String MENU_FILTER_BY_SESSION_NAME 	= "filterBySessionName";
    	 public static final String MENU_MULTI_SELECT 				= "multiselect";
     }
     
     public static CtsStaticData getInstance() throws Exception
     {
          if (instance == null)
          {
               instance = new CtsStaticData();
          }
          return instance;
     }
     
     private CtsStaticData() throws Exception
     {
          CtsMenusMapNAME 				= new LinkedHashMap<>();
          CtsGridMenusMapNAME 			= new LinkedHashMap<>();
          CtsWorkspaceMenusMapNAME 		= new LinkedHashMap<>();
          CtsTreeMenusMapNAME 			= new LinkedHashMap<>();
          CtsContexntMenusMapName 		= new LinkedHashMap<>();
          CtsContexntMenusNewMapName    = new LinkedHashMap<>();
          CtsDelegationTreeMenusMapNAME	= new LinkedHashMap<>();
          CtsOtherMenusMapNAME 			= new LinkedHashMap<>();
          
          CtsMenusMapID 				= new LinkedHashMap<>();
          CtsGridMenusMapID 			= new LinkedHashMap<>();
          CtsWorkspaceMenusMapID 		= new LinkedHashMap<>();
          CtsContexntMenusMapID			= new LinkedHashMap<>();
          CtsContexntMenusNewMapID		= new LinkedHashMap<>();
          CtsContexntMenusNewMapID      = new LinkedHashMap<>();
          CtsTreeMenusMapID 			= new LinkedHashMap<>();
          CtsDelegationTreeMenusMapID 	= new LinkedHashMap<>();
          CtsOtherMenusMapID 			= new LinkedHashMap<>();

          initCtsMenus();
          initPriority();
          initCtsLookups();
     }
     
 	public static List<String> getEmailPriorityList() {
		return emailPriorityList;
	}
 	
	public static void setEmailPriorityList(List<String> emailPriorityList) {
		CtsStaticData.emailPriorityList = emailPriorityList;
	}

	public static LinkedHashMap<String, CtsMenu> getCtsMenusMapNAME() {
		return CtsMenusMapNAME;
	}

	public static void setCtsMenusMapNAME(LinkedHashMap<String, CtsMenu> ctsMenusMapNAME) {
		CtsMenusMapNAME = ctsMenusMapNAME;
	}

	public static LinkedHashMap<String, CtsMenu> getCtsTreeMenusMapNAME() {
		return CtsTreeMenusMapNAME;
	}

	public static void setCtsTreeMenusMapNAME(LinkedHashMap<String, CtsMenu> ctsTreeMenusMapNAME) {
		CtsTreeMenusMapNAME = ctsTreeMenusMapNAME;
	}

	public static LinkedHashMap<String, CtsMenu> getCtsContexntMenusMapName() {
		return CtsContexntMenusMapName;
	}

	public static void setCtsContexntMenusMapName(LinkedHashMap<String, CtsMenu> ctsContexntMenusMapName) {
		CtsContexntMenusMapName = ctsContexntMenusMapName;
	}

	public static LinkedHashMap<String, CtsMenu> getCtsGridMenusMapNAME() {
		return CtsGridMenusMapNAME;
	}

	public static void setCtsGridMenusMapNAME(LinkedHashMap<String, CtsMenu> ctsGridMenusMapNAME) {
		CtsGridMenusMapNAME = ctsGridMenusMapNAME;
	}

	public static LinkedHashMap<String, CtsMenu> getCtsWorkspaceMenusMapNAME() {
		return CtsWorkspaceMenusMapNAME;
	}

	public static void setCtsWorkspaceMenusMapNAME(LinkedHashMap<String, CtsMenu> ctsWorkspaceMenusMapNAME) {
		CtsWorkspaceMenusMapNAME = ctsWorkspaceMenusMapNAME;
	}

	public static LinkedHashMap<String, CtsMenu> getCtsMenusMapID() {
		return CtsMenusMapID;
	}

	public static void setCtsMenusMapID(LinkedHashMap<String, CtsMenu> ctsMenusMapID) {
		CtsMenusMapID = ctsMenusMapID;
	}

	public static LinkedHashMap<String, CtsMenu> getCtsTreeMenusMapID() {
		return CtsTreeMenusMapID;
	}

	public static void setCtsTreeMenusMapID(LinkedHashMap<String, CtsMenu> ctsTreeMenusMapID) {
		CtsTreeMenusMapID = ctsTreeMenusMapID;
	}

	public static LinkedHashMap<String, CtsMenu> getCtsContexntMenusMapID() {
		return CtsContexntMenusMapID;
	}

	public static void setCtsContexntMenusMapID(LinkedHashMap<String, CtsMenu> ctsContexntMenusMapID) {
		CtsContexntMenusMapID = ctsContexntMenusMapID;
	}

	public static LinkedHashMap<String, CtsMenu> getCtsGridMenusMapID() {
		return CtsGridMenusMapID;
	}

	public static void setCtsGridMenusMapID(LinkedHashMap<String, CtsMenu> ctsGridMenusMapID) {
		CtsGridMenusMapID = ctsGridMenusMapID;
	}

	public static LinkedHashMap<String, CtsMenu> getCtsWorkspaceMenusMapID() {
		return CtsWorkspaceMenusMapID;
	}

	public static void setCtsWorkspaceMenusMapID(LinkedHashMap<String, CtsMenu> ctsWorkspaceMenusMapID) {
		CtsWorkspaceMenusMapID = ctsWorkspaceMenusMapID;
	}
	
	public static LinkedHashMap<String, CtsMenu> getCtsDelegationTreeMenusMapNAME() {
		return CtsDelegationTreeMenusMapNAME;
	}

	public static void setCtsDelegationTreeMenusMapNAME(LinkedHashMap<String, CtsMenu> ctsDelegationTreeMenusMapNAME) {
		CtsDelegationTreeMenusMapNAME = ctsDelegationTreeMenusMapNAME;
	}

	public static LinkedHashMap<String, CtsMenu> getCtsDelegationTreeMenusMapID() {
		return CtsDelegationTreeMenusMapID;
	}

	public static void setCtsDelegationTreeMenusMapID(LinkedHashMap<String, CtsMenu> ctsDelegationTreeMenusMapID) {
		CtsDelegationTreeMenusMapID = ctsDelegationTreeMenusMapID;
	}

	public static LinkedHashMap<String, CtsMenu> getCtsOtherMenusMapNAME() {
		return CtsOtherMenusMapNAME;
	}

	public static void setCtsOtherMenusMapNAME(LinkedHashMap<String, CtsMenu> ctsOtherMenusMapNAME) {
		CtsOtherMenusMapNAME = ctsOtherMenusMapNAME;
	}

	public static LinkedHashMap<String, CtsMenu> getCtsOtherMenusMapID() {
		return CtsOtherMenusMapID;
	}

	public static void setCtsOtherMenusMapID(LinkedHashMap<String, CtsMenu> ctsOtherMenusMapID) {
		CtsOtherMenusMapID = ctsOtherMenusMapID;
	}
	
	public static LinkedHashMap<String, CtsMenu> getCtsContexntMenusNewMapName() {
		return CtsContexntMenusNewMapName;
	}

	public static void setCtsContexntMenusNewMapName(LinkedHashMap<String, CtsMenu> ctsContexntMenusNewMapName) {
		CtsContexntMenusNewMapName = ctsContexntMenusNewMapName;
	}

	public static LinkedHashMap<String, CtsMenu> getCtsContexntMenusNewMapID() {
		return CtsContexntMenusNewMapID;
	}

	public static void setCtsContexntMenusNewMapID(LinkedHashMap<String, CtsMenu> ctsContexntMenusNewMapID) {
		CtsContexntMenusNewMapID = ctsContexntMenusNewMapID;
	}

	private void initCtsMenus() throws Exception
     {
          AppAPI CtsApplication = new AppAPI("CTS");
          Vector<MenuAPI> allMenus = CtsApplication.getMenus(MenuFields.S_CST_MENURANK , true , "");
          int[] treeMenuIdList = null;
          int[] gridMenuIdList = null;
          int[] workspaceMenuIdList = null;
          int[] contextMenuIdList = null;
          int[] contextMenuNewIdList = null;
          int[] delegationTreeMenuIdList = null;
          int[] otherMenuIdList = null;
          DBUtil dbUtil = null;
          try {
        	  dbUtil = new DBUtil();
        	  
        	  if(CurrentESSession.getAttributeString("cts_db_type", dbUtil.getJDBCDriverInfo().getDBType().getType()).equalsIgnoreCase("sqlserver")) {
        		  treeMenuIdList = SqlTool.selectFirstColumnToTabInt("dPortal", 
        				  "WITH TREE (DKEY, NAME, PARENTMENU) AS ( " +
        						  "SELECT DKEY, NAME, PARENTMENU FROM CSMENU WHERE PARENTMENU = '"+CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_TREE+"' " +
        						  "UNION ALL " +
        						  "SELECT M.DKEY, M.NAME, M.PARENTMENU FROM CSMENU AS M JOIN TREE ON TREE.NAME = M.PARENTMENU ) "+
        				  "SELECT * FROM TREE");
        		  
        		  gridMenuIdList = SqlTool.selectFirstColumnToTabInt("dPortal",
        				  "WITH TREE (DKEY, NAME, PARENTMENU) AS ( " +
        						  "SELECT DKEY, NAME, PARENTMENU FROM CSMENU WHERE PARENTMENU = '"+CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_GRID+"' " +
        						  "UNION ALL " +
        						  "SELECT M.DKEY, M.NAME, M.PARENTMENU FROM CSMENU AS M JOIN TREE ON TREE.NAME = M.PARENTMENU ) " +
        				  "SELECT * FROM TREE");
        		  
        		  workspaceMenuIdList = SqlTool.selectFirstColumnToTabInt("dPortal",
        				  "WITH TREE (DKEY, NAME, PARENTMENU) AS ( " +
        						  "SELECT DKEY, NAME, PARENTMENU FROM CSMENU WHERE PARENTMENU = '"+CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_WORKSPACE+"' " +
        						  "UNION ALL " +
        						  "SELECT M.DKEY, M.NAME, M.PARENTMENU FROM CSMENU AS M JOIN TREE ON TREE.NAME = M.PARENTMENU ) " +
        				  "SELECT * FROM TREE");
        		  
        		  contextMenuIdList = SqlTool.selectFirstColumnToTabInt("dPortal",
        				  "WITH TREE (DKEY, NAME, PARENTMENU) AS ( " +
        						  "SELECT DKEY, NAME, PARENTMENU FROM CSMENU WHERE PARENTMENU = '"+CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_CONTEXT+"' " +
        						  "UNION ALL " +
        						  "SELECT M.DKEY, M.NAME, M.PARENTMENU FROM CSMENU AS M JOIN TREE ON TREE.NAME = M.PARENTMENU ) " +
        				  "SELECT * FROM TREE");
        		  
        		  contextMenuNewIdList = SqlTool.selectFirstColumnToTabInt("dPortal",
        				  "WITH TREE (DKEY, NAME, PARENTMENU) AS ( " +
        						  "SELECT DKEY, NAME, PARENTMENU FROM CSMENU WHERE PARENTMENU = '"+CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_CONTEXT_NEW+"' " +
        						  "UNION ALL " +
        						  "SELECT M.DKEY, M.NAME, M.PARENTMENU FROM CSMENU AS M JOIN TREE ON TREE.NAME = M.PARENTMENU ) " +
        				  "SELECT * FROM TREE");
        		  
        		  delegationTreeMenuIdList = SqlTool.selectFirstColumnToTabInt("dPortal",
        				  "WITH TREE (DKEY, NAME, PARENTMENU) AS ( " +
        						  "SELECT DKEY, NAME, PARENTMENU FROM CSMENU WHERE PARENTMENU = '"+CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_TREE_DELEGATION+"' " +
        						  "UNION ALL " +
        						  "SELECT M.DKEY, M.NAME, M.PARENTMENU FROM CSMENU AS M JOIN TREE ON TREE.NAME = M.PARENTMENU ) " +
        				  "SELECT * FROM TREE");
        		  
        		  otherMenuIdList = SqlTool.selectFirstColumnToTabInt("dPortal",
        				  "WITH TREE (DKEY, NAME, PARENTMENU) AS ( " +
        						  "SELECT DKEY, NAME, PARENTMENU FROM CSMENU WHERE PARENTMENU = '"+CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_OTHER_MENU+"' " +
        						  "UNION ALL " +
        						  "SELECT M.DKEY, M.NAME, M.PARENTMENU FROM CSMENU AS M JOIN TREE ON TREE.NAME = M.PARENTMENU ) " +
        				  "SELECT * FROM TREE");
        	  }
        	  else {
        		  treeMenuIdList 		= SqlTool.selectFirstColumnToTabInt("dPortal", 
        				  "SELECT DKEY FROM CSMENU CONNECT BY PRIOR NAME= PARENTMENU START WITH PARENTMENU = '"+CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_TREE+"' ");
        		  gridMenuIdList 		= SqlTool.selectFirstColumnToTabInt("dPortal", 
        				  "SELECT DKEY FROM CSMENU CONNECT BY PRIOR NAME= PARENTMENU START WITH PARENTMENU = '"+CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_GRID+"' ");
        		  workspaceMenuIdList = SqlTool.selectFirstColumnToTabInt("dPortal", 
        				  "SELECT DKEY FROM CSMENU CONNECT BY PRIOR NAME= PARENTMENU START WITH PARENTMENU = '"+CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_WORKSPACE+"' ");
        		  contextMenuIdList 	= SqlTool.selectFirstColumnToTabInt("dPortal", 
        				  "SELECT DKEY FROM CSMENU CONNECT BY PRIOR NAME= PARENTMENU START WITH PARENTMENU = '"+CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_CONTEXT+"' ");
        		  contextMenuNewIdList 	= SqlTool.selectFirstColumnToTabInt("dPortal", 
        				  "SELECT DKEY FROM CSMENU CONNECT BY PRIOR NAME= PARENTMENU START WITH PARENTMENU = '"+CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_CONTEXT_NEW+"' ");
        		  delegationTreeMenuIdList 	= SqlTool.selectFirstColumnToTabInt("dPortal", 
        				  "SELECT DKEY FROM CSMENU CONNECT BY PRIOR NAME= PARENTMENU START WITH PARENTMENU = '"+CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_TREE_DELEGATION+"' ");
        		  otherMenuIdList 	= SqlTool.selectFirstColumnToTabInt("dPortal", 
        				  "SELECT DKEY FROM CSMENU CONNECT BY PRIOR NAME= PARENTMENU START WITH PARENTMENU = '"+CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_OTHER_MENU+"' ");
        	  }
          }
          catch(Exception ex) {
        	  ex.printStackTrace();
          }
          finally {
        	  DBUtil.close(dbUtil);        	  
          }
          /// System.out.println("Intializing CTS Menus Map .... ");
          for (MenuAPI menu : allMenus)
          {
        	   if (menu != null && menu.getMenu() != null) {
        	  
	               CtsMenu CtsMenu = new CtsMenu(menu);

	               if (!CtsMenusMapID.containsKey(String.valueOf(menu.getMenu().getMenuID())))
	               {
	                    CtsMenusMapID.put(String.valueOf(menu.getMenu().getMenuID()) , CtsMenu);
	                    CtsMenusMapNAME.put(menu.getMenu().getMenuName() , CtsMenu);
	               }
	               
                   if (ArrayUtils.contains(contextMenuIdList, (int)menu.getMenu().getMenuID()))
                   {
                       if (!CtsContexntMenusMapID.containsKey(String.valueOf(menu.getMenu().getMenuID())))
                       {
                            CtsContexntMenusMapID.put(String.valueOf(menu.getMenu().getMenuID()) , CtsMenu);
                            CtsContexntMenusMapName.put(menu.getMenu().getMenuName() , CtsMenu);
                       }
                   }
 
                   if (ArrayUtils.contains(contextMenuNewIdList, (int)menu.getMenu().getMenuID()))
                   {
                       if (!CtsContexntMenusNewMapID.containsKey(String.valueOf(menu.getMenu().getMenuID())))
                       {
                            CtsContexntMenusNewMapID.put(String.valueOf(menu.getMenu().getMenuID()) , CtsMenu);
                            CtsContexntMenusNewMapName.put(menu.getMenu().getMenuName() , CtsMenu);
                       }
                   }

                   if (ArrayUtils.contains(workspaceMenuIdList, (int)menu.getMenu().getMenuID()))
                   {
                	   if (!CtsWorkspaceMenusMapID.containsKey(String.valueOf(menu.getMenu().getMenuID())))
                	   {
                		   CtsWorkspaceMenusMapID.put(String.valueOf(menu.getMenu().getMenuID()) , CtsMenu);
                		   CtsWorkspaceMenusMapNAME.put(menu.getMenu().getMenuName() , CtsMenu);
                	   }
                   }
                   
                   if (ArrayUtils.contains(gridMenuIdList, (int)menu.getMenu().getMenuID()))
                   {
                	   if (!CtsGridMenusMapID.containsKey(String.valueOf(menu.getMenu().getMenuID())))
                	   {
                		   CtsGridMenusMapID.put(String.valueOf(menu.getMenu().getMenuID()) , CtsMenu);
                		   CtsGridMenusMapNAME.put(menu.getMenu().getMenuName() , CtsMenu);
                	   }
                   }
                   
                   if (ArrayUtils.contains(treeMenuIdList, (int)menu.getMenu().getMenuID()))
                   {
                	   if (!CtsTreeMenusMapID.containsKey(String.valueOf(menu.getMenu().getMenuID())))
                	   {
                		   CtsTreeMenusMapID.put(String.valueOf(menu.getMenu().getMenuID()) , CtsMenu);
                		   CtsTreeMenusMapNAME.put(menu.getMenu().getMenuName() , CtsMenu);
                	   }
                   }
                   
                   if (ArrayUtils.contains(delegationTreeMenuIdList, (int)menu.getMenu().getMenuID()))
                   {
                	   if (!CtsDelegationTreeMenusMapID.containsKey(String.valueOf(menu.getMenu().getMenuID())))
                	   {
                		   CtsDelegationTreeMenusMapID.put(String.valueOf(menu.getMenu().getMenuID()) , CtsMenu);
                		   CtsDelegationTreeMenusMapNAME.put(menu.getMenu().getMenuName() , CtsMenu);
                	   }
                   }
        	   
	        	   if (ArrayUtils.contains(otherMenuIdList, (int)menu.getMenu().getMenuID()))
	        	   {
	        		   if (!CtsOtherMenusMapID.containsKey(String.valueOf(menu.getMenu().getMenuID())))
	        		   {
	        			   CtsOtherMenusMapID.put(String.valueOf(menu.getMenu().getMenuID()) , CtsMenu);
	        			   CtsOtherMenusMapNAME.put(menu.getMenu().getMenuName() , CtsMenu);
	        		   }
	        	   }
                   
	          }
          }
     }
	
	public LinkedHashMap<String, CtsMenu> getFilteredMenus(List<String> allowed, String menuType) throws Exception
    {
         LinkedHashMap<String, CtsMenu> allMenus = null;
         LinkedHashMap<String, CtsMenu> filteredMenus = new LinkedHashMap<String, CtsMenu>();
         
         if(menuType.equals(CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_TREE))
       	  allMenus = CtsStaticData.getInstance().getCtsTreeMenusMapID();
         if(menuType.equals(CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_GRID))
       	  allMenus = CtsStaticData.getInstance().getCtsGridMenusMapID();
         if(menuType.equals(CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_CONTEXT))
       	  allMenus = CtsStaticData.getInstance().getCtsContexntMenusMapID();
         if(menuType.equals(CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_WORKSPACE))
       	  allMenus = CtsStaticData.getInstance().getCtsWorkspaceMenusMapID();
         if(menuType.equals(CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_TREE_DELEGATION))
          allMenus = CtsStaticData.getInstance().getCtsDelegationTreeMenusMapID();
         if(menuType.equals(CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_OTHER_MENU))
          allMenus = CtsStaticData.getInstance().getCtsOtherMenusMapID();
         if(menuType.equals(CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_CONTEXT_NEW))
          	  allMenus = CtsStaticData.getInstance().getCtsContexntMenusNewMapID();


         CtsMenu menu = null;
         String filterBySessionName = "";
         
         if(allowed != null) {
	         for(String i: allMenus.keySet()){
       	  		if(allowed.contains(i)){
       	  			menu = allMenus.get(i);
       	  			filterBySessionName = menu.getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_FILTER_BY_SESSION_NAME);
       	  			if(filterBySessionName==null || CurrentESSession.getAttributeString(filterBySessionName,"").equalsIgnoreCase("true")){
           	  			filteredMenus.put(i , allMenus.get(i));
       	  			}
       	  		}
	         }
    	 }
         
         return filteredMenus;
    }
	
	private void initCtsLookups() throws Exception
    {
		// service_type, privacy, priority, importance, secrecy, non archived attachments, attachment type, attachment folder, transfer purpose
		ctsLookupMap = new HashMap<String, List<LookupBean>>();
		DBUtil dbUtil = null;
		ResultSet rs = null;
		try
		{
			dbUtil = new DBUtil("CTS");
			
			// load document types
			String sql = "select service_id, name_ar, name_en from cts_document_service_type";
			rs = dbUtil.execQuery(sql);
			List<LookupBean> serviceTypes = new ArrayList<LookupBean>();
			while(rs.next())
			{
				LookupBean lookupBean = new LookupBean();
				lookupBean.setId(rs.getInt("service_id"));
				lookupBean.setDescriptionAr(rs.getString("name_ar"));
				lookupBean.setDescriptionEn(rs.getString("name_en"));
				
				serviceTypes.add(lookupBean);
			}
			ctsLookupMap.put("SERVICE_TYPE", serviceTypes);
			DBUtil.closeRS(rs);
			
			// load privacy
			sql = "select dkey, privacy_name_ar, privacy_name_en from cts_privacy";
			rs = dbUtil.execQuery(sql);
			List<LookupBean> privacyLst = new ArrayList<LookupBean>();
			while(rs.next())
			{
				LookupBean lookupBean = new LookupBean();
				lookupBean.setId(rs.getInt("dkey"));
				lookupBean.setDescriptionAr(rs.getString("privacy_name_ar"));
				lookupBean.setDescriptionEn(rs.getString("privacy_name_en"));
				
				privacyLst.add(lookupBean);
			}
			ctsLookupMap.put("PRIVACY", privacyLst);
			DBUtil.closeRS(rs);
			
			// load priority
			sql = "select dkey, priority_name_ar, priority_name_en, NUMBEROFDAYS from cts_transfer_priority";
			rs = dbUtil.execQuery(sql);
			List<LookupBean> priorityLst = new ArrayList<LookupBean>();
			while(rs.next())
			{
				LookupBean lookupBean = new LookupBean();
				lookupBean.setId(rs.getInt("dkey"));
				lookupBean.setDescriptionAr(rs.getString("priority_name_ar"));
				lookupBean.setDescriptionEn(rs.getString("priority_name_en"));
				
				Map<String, String> extraParams = new HashMap<String, String>();
				extraParams.put("NUMBEROFDAYS", rs.getString("NUMBEROFDAYS"));
				lookupBean.setExtraParams(extraParams);
				
				priorityLst.add(lookupBean);
			}
			ctsLookupMap.put("PRIORITY", priorityLst);
			DBUtil.closeRS(rs);
			
			// load importance
//			sql = "select dkey, name_ar, name_en from cts_importance";
//			rs = dbUtil.execQuery(sql);
//			List<LookupBean> importanceLst = new ArrayList<LookupBean>();
//			while(rs.next())
//			{
//				LookupBean lookupBean = new LookupBean();
//				lookupBean.setId(rs.getInt("dkey"));
//				lookupBean.setDescriptionAr(rs.getString("name_ar"));
//				lookupBean.setDescriptionEn(rs.getString("name_en"));
//				
//				importanceLst.add(lookupBean);
//			}
//			ctsLookupMap.put("IMPORTANCE", importanceLst);
//			DBUtil.closeRS(rs);
			
			// load secrecy
//			sql = "select dkey, name_ar, name_en from cts_secrecy";
//			rs = dbUtil.execQuery(sql);
//			List<LookupBean> secrecyLst = new ArrayList<LookupBean>();
//			while(rs.next())
//			{
//				LookupBean lookupBean = new LookupBean();
//				lookupBean.setId(rs.getInt("dkey"));
//				lookupBean.setDescriptionAr(rs.getString("name_ar"));
//				lookupBean.setDescriptionEn(rs.getString("name_en"));
//				
//				secrecyLst.add(lookupBean);
//			}
//			ctsLookupMap.put("SECRECY", secrecyLst);
//			DBUtil.closeRS(rs);
			
			// load non archived attachment types
			sql = "select dkey, otherattachmentnamear, otherattachmentname from cts_otherattachmentstypes";
			rs = dbUtil.execQuery(sql);
			List<LookupBean> nonArchLst = new ArrayList<LookupBean>();
			while(rs.next())
			{
				LookupBean lookupBean = new LookupBean();
				lookupBean.setId(rs.getInt("dkey"));
				lookupBean.setDescriptionAr(rs.getString("otherattachmentnamear"));
				lookupBean.setDescriptionEn(rs.getString("otherattachmentname"));
				
				nonArchLst.add(lookupBean);
			}
			ctsLookupMap.put("ATT_TYPE", nonArchLst);
			DBUtil.closeRS(rs);
			
			// load transfer purposes
			sql = "select dkey, purpose_name_ar, purpose_name_en from cts_transfer_purpose WHERE IS_DELETED IS NULL OR IS_DELETED = 'false'";
			rs = dbUtil.execQuery(sql);
			List<LookupBean> purposeLst = new ArrayList<LookupBean>();
			while(rs.next())
			{
				LookupBean lookupBean = new LookupBean();
				lookupBean.setId(rs.getInt("dkey"));
				lookupBean.setDescriptionAr(rs.getString("purpose_name_ar"));
				lookupBean.setDescriptionEn(rs.getString("purpose_name_en"));
				
				purposeLst.add(lookupBean);
			}
			ctsLookupMap.put("TRANSFER_PURPOSE", purposeLst);
			DBUtil.closeRS(rs);
			
			// load attachment structures
			sql = "select dkey, folder_name from CTS_ATTACHMENT_STRUCT";
			rs = dbUtil.execQuery(sql);
			List<LookupBean> attachmentStructLst = new ArrayList<LookupBean>();
			while(rs.next())
			{
				LookupBean lookupBean = new LookupBean();
				lookupBean.setId(rs.getInt("dkey"));
				lookupBean.setDescriptionAr(clsStaticData.transKeyWord(rs.getString("folder_name"),
						"AR"));
				lookupBean.setDescriptionEn(rs.getString("folder_name"));
				
				attachmentStructLst.add(lookupBean);
			}
			ctsLookupMap.put("ATTACHMENT_STRUCT", attachmentStructLst);
			DBUtil.closeRS(rs);
			
			// load attachment types
			sql = "select dkey, description_ar, description from LKP_ATTACHMENT_CATEGORY";
			rs = dbUtil.execQuery(sql);
			List<LookupBean> attachmentTypesLst = new ArrayList<LookupBean>();
			while(rs.next())
			{
				LookupBean lookupBean = new LookupBean();
				lookupBean.setId(rs.getInt("dkey"));
//				lookupBean.setDescriptionAr(clsStaticData.transKeyWord(rs.getString("description"),
//						CurrentESSession.getPreferedUserLanguage()));
				lookupBean.setDescriptionAr(rs.getString("description_ar"));
				lookupBean.setDescriptionEn(rs.getString("description"));
				
				attachmentTypesLst.add(lookupBean);
			}
			ctsLookupMap.put("ATTACHMENT_TYPES", attachmentTypesLst);
			DBUtil.closeRS(rs);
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
	
	public Map<String, List<LookupBean>> getCtsLookupMap()
	{
		return ctsLookupMap;
	}
     
     public void reloadMenus() throws Exception
     {
          CtsMenusMapNAME.clear();
          CtsGridMenusMapNAME.clear();
          CtsTreeMenusMapNAME.clear();
          CtsWorkspaceMenusMapNAME.clear();
          CtsContexntMenusMapName.clear();
          CtsContexntMenusNewMapName.clear();
          CtsDelegationTreeMenusMapNAME.clear();
          CtsOtherMenusMapNAME.clear();
          
          CtsMenusMapID.clear();
          CtsGridMenusMapID.clear();
          CtsWorkspaceMenusMapID.clear();
          CtsContexntMenusMapID.clear();
          CtsContexntMenusNewMapID.clear();
          CtsTreeMenusMapID.clear();
          CtsDelegationTreeMenusMapID.clear();
          CtsOtherMenusMapID.clear();
          
          initCtsMenus();
          initPriority();
     }
     
     public void reloadLookups() throws Exception
     {
    	 if(ctsLookupMap != null)
    	 {
    		 ctsLookupMap.clear();
    	 }
    	 initCtsLookups();
     }
     
     public void initPriority() {
 		DBUtil db = null;
 		ResultSet rs = null;
 		try {
 			db = new DBUtil("CTS");
 			String sql  = "select * from Cts_Transfer_Priority";
 			rs = db.execQuery(sql);
// 			smsPriorityList = new ArrayList<String>();
 			emailPriorityList = new ArrayList<String>();
// 			priorityClassColor = new HashMap<String, String>();
// 			priorityListAr = new HashMap<String, String>();
// 			priorityListEn = new HashMap<String, String>();
 			while(rs.next()){
// 				String priorityId = rs.getString("DKEY");
// 				String smsNotify  = rs.getString("SMS_NOTIFY");
// 				String emailNotify = rs.getString("EMAIL_NOTIFY");
// 				String classColor = rs.getString("CLASS_COLOR");
// 				if(!Strings.isNullOrEmpty(smsNotify) && !smsNotify.equals("null"))
// 					if(smsNotify.equalsIgnoreCase("true")) {
// 						smsPriorityList.add( rs.getString("DKEY"));
// 					}
 				
// 				if(!Strings.isNullOrEmpty(emailNotify) && !emailNotify.equals("null"))
// 					if(emailNotify.equalsIgnoreCase("true")) {
 						emailPriorityList.add( rs.getString("DKEY"));
// 					}
 				
 				
// 				if(!Strings.isNullOrEmpty(classColor) && !classColor.equals("null"))
// 					priorityClassColor.put(priorityId, classColor);
// 				else
// 					priorityClassColor.put(priorityId, "primary");
// 				priorityListAr.put(priorityId, rs.getString("PRIORITY_NAME_AR"));
// 				priorityListEn.put(priorityId, rs.getString("PRIORITY_NAME_EN"));
 			}
 		} catch (Exception e) {
 			e.printStackTrace();
 		}finally{
 			DBUtil.close(db);
 			DBUtil.closeRS(rs);
 		}
 	}
}
