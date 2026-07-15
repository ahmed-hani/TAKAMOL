package es.cls;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.AppAPI;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;

public class CtsMenuHelper {
	
	public static Set<String> getRoleMenus(String roleName) throws ESException
    {
         HashSet<String> menuSet = new HashSet<String>();
         AppAPI a= new AppAPI("CTS");
         
         if(clsStaticData.isAdminAllowed(CurrentESSession.getUserCode()))
         {
             for (Long menuApi : a.getMenusId())
             {
                  menuSet.add(String.valueOf(menuApi));
             }
         }
         else
         {
        	 RoleAPI roleApi = new RoleAPI(roleName);
              for (Long menuApi : roleApi.getMenusId())
              {
                   menuSet.add(String.valueOf(menuApi));
              }
         }
         
         return menuSet;
    }
	
	public static Set<String> getUserRoleMenus(String roleName, UserAPI user) throws ESException
    {
         HashSet<String> menuSet = new HashSet<String>();
         Vector<Long> restrictedUserMenus;
         List<Long> restrictedUserMenusIds = new ArrayList<>();
         AppAPI a= new AppAPI("CTS");
         
         if(clsStaticData.isAdminAllowed(CurrentESSession.getUserCode()))
         {
             for (Long menuApi : a.getMenusId())
             {
                  menuSet.add(String.valueOf(menuApi));
             }
         }
         else
         {
        	  RoleAPI roleApi = new RoleAPI(roleName);
        	  RoleAPI roleApiAdmin = new RoleAPI("adminMenuAmanat");
        	  RoleAPI roleApiSuperAdmin = new RoleAPI("Admin");
        	  
        	  restrictedUserMenus = user.getRestrictMenusId();
        	  
        	  for (int i = 0; i < restrictedUserMenus.size(); i++) 
        		  restrictedUserMenusIds.add(restrictedUserMenus.get(i));
        	  
              for (Long menuApi : roleApi.getMenusId())
            	  if(!restrictedUserMenusIds.contains(menuApi))
            		  menuSet.add(String.valueOf(menuApi));
              
              if(user.getRoles().contains(roleApiAdmin)){
        		  for (Long menuApi : roleApiAdmin.getMenusId())
                	  if(!restrictedUserMenusIds.contains(menuApi))
                		  menuSet.add(String.valueOf(menuApi));
              
              }
                  
              if(user.getRoles().contains(roleApiSuperAdmin)){
        		  for (Long menuApi : roleApiSuperAdmin.getMenusId())
                	  if(!restrictedUserMenusIds.contains(menuApi))
                		  menuSet.add(String.valueOf(menuApi));
        	  }
         }
         
         return menuSet;
    }
}
