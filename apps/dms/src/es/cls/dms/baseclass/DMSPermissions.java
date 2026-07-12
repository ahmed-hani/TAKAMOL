package es.cls.dms.baseclass;

import java.lang.reflect.Method;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import org.json.JSONArray;
import org.json.JSONObject;

import antlr.StringUtils;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.list.ESList;
import es.cls.core.service.ServiceManager;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.MenuAPI;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.RoleMng;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.MultiValue;
import es.cls.core.tools.SqlTool;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.coreext.definitions.ViewList;
import es.cls.dms.dbo.AuditTrailDbObject;
import es.cls.dms.dbo.CheckAllCategoriesDbObject;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.dbo.DmsNodeContentTypeViewObject;
import es.cls.dms.dbo.HdsDataListDbObject;
import es.cls.dms.dbo.PermissionLevelsDBObject;
import es.cls.dms.dbo.utilities.DMSAuditTrailEnum;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.hds.HDSService;
import es.cls.hds.hdsNode;
import es.cls.hds.hdsNodeRight;
import es.cls.hds.hdsNodeRight.infoRightsNode;
import es.cls.hds.hdsObjectRight;
import es.cls.hds.hdsObjectRight.infoRightsObject;
import es.cls.hds.hdsTools;
import hdsext.hdsNodeRightExt;
import hdsext.hdsObjectRightExt;

public class DMSPermissions extends DMSBaseClass
{
     
     public static final String AppName = "ES-DMS";
     
     /**
     * Set Folder Rights 
     * @param nodeId
     * @param perm
     */
    public static void setDepartmentRights(String nodeId, String perm)
     {
          DBUtil dbUtil = null;
          /* RoleAPI depRole = null; */
          RoleAPI roleDef = null;
          UserAPI userApi = null;
          hdsNodeRightExt noderight = null; 
          try
          {
               dbUtil = new DBUtil(DMSService.DBName);
               String userCode = CurrentESSession.getUserCode();
               userApi = new UserAPI(userCode);
               Vector<RoleAPI> roles = userApi.getRoles();
               String defaultDMSRoleName = clsStaticData.getParamString(ParameterNames.DEFAULT_DMS_ROLE);
               
               
               
               noderight = new hdsNodeRightExt(dbUtil , null);
               boolean[] rightsforActor;
               
               rightsforActor = PermissionLevelsDBObject.getDefaultNodeDmsPermissionRights();
               switch (perm) {
                    case "allDep":
                         //noderight.delRight(Long.valueOf(nodeId) , defaultDMSRoleName , 1);
                         noderight.delRight(Long.valueOf(nodeId));
                         for (RoleAPI depRole : roles)
                         {
                        	 if( !"Public".equals(depRole.getRole().getRoleName()) )
                        	 {
                                 noderight.setRights(Long.valueOf(nodeId) , 1 , depRole.getRole().getRoleName() ,
                                         rightsforActor[infoRightsNode._cstNumRead] , rightsforActor[infoRightsNode._cstNumWrite] ,
                                         rightsforActor[infoRightsNode._cstNumLinkNode] , rightsforActor[infoRightsNode._cstNumLinkObject] ,
                                         rightsforActor[infoRightsNode._cstNumMove] , rightsforActor[infoRightsNode._cstNumCopy] ,
                                         rightsforActor[infoRightsNode._cstNumDelete] , rightsforActor[infoRightsNode._cstNumRights]);                        		 
                        	 }
                              
                         }
                        noderight.setFullRights(Long.valueOf(nodeId) , 0 , "admin");
						noderight.setFullRights(Long.valueOf(nodeId) , 0 , userCode);
						break;
                    
                    case "onlyMe":
                    	noderight.delRight(Long.valueOf(nodeId));
/*                         for (RoleAPI depRole : roles)
                         {
                              noderight.delRight(Long.valueOf(nodeId) , depRole.getRole().getRoleName() , 1);
                         }
*/                      noderight.setFullRights(Long.valueOf(nodeId) , 0 , userCode);
						noderight.setFullRights(Long.valueOf(nodeId) , 0 , "admin");
                        break;
                    
                    case "public":
                    	noderight.delRight(Long.valueOf(nodeId));
                         noderight.setRights(Long.valueOf(nodeId) , 1 , defaultDMSRoleName , rightsforActor[infoRightsNode._cstNumRead] ,
                                 rightsforActor[infoRightsNode._cstNumWrite] , rightsforActor[infoRightsNode._cstNumLinkNode] ,
                                 rightsforActor[infoRightsNode._cstNumLinkObject] , rightsforActor[infoRightsNode._cstNumMove] ,
                                 rightsforActor[infoRightsNode._cstNumCopy] , rightsforActor[infoRightsNode._cstNumDelete] ,
                                 rightsforActor[infoRightsNode._cstNumRights]);
                         noderight.setFullRights(Long.valueOf(nodeId) , 0 , "admin");
                         noderight.setFullRights(Long.valueOf(nodeId) , 0 , userCode);
                         
                         break;
                    
               }
               
          }
          catch (ESException e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
          }
          catch (SQLException e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
          }
          finally
          {
        	  if(null != noderight)
        	  {
        		  noderight.close();  
        	  }
        	  
               DBUtil.close(dbUtil);
               if (userApi != null)
                    userApi.close();
               if (roleDef != null)
                    roleDef.close();
               
          }
          
     }

     public JSONObject editObjectPermission(String userChosen, String chosenPermissionLevel, String hdsItemId, clsParams _params) throws Exception
     {
          String[] actorInfo = userChosen.split("_%%_");

          boolean changed = false;
          
          HdsDataListDbObject hdsObject = null;
          hdsObjectRight objectRights = null;
          try
          {
               
               // Long ActorId;
               String ActorName;
               
               if (actorInfo[0].equalsIgnoreCase("ROLE") || actorInfo[0].equalsIgnoreCase(clsStaticData.transKeyWord("ROLE" ,CurrentESSession.getPreferedUserLanguage())) )
               {
                    // RoleAPI roleApi = new RoleAPI(actorInfo[1]);
                    // ActorId = roleApi.getRole().getRoleID();
                    ActorName = actorInfo[1];
               }
               else
               {
                    
                    // UserAPI userApi = new UserAPI(actorInfo[1]);
                    // ActorId = userApi.getUser().getUserID();
                    ActorName = actorInfo[1];
               }
               
               hdsObject = new HdsDataListDbObject(hdsItemId);
               objectRights = new hdsObjectRight(hdsObject.getDBName());
               boolean[] rightsforActor = PermissionLevelsDBObject.getPermissionObjRightsById(chosenPermissionLevel);
               
        	   if (actorInfo[0].equalsIgnoreCase("ROLE") || actorInfo[0].equalsIgnoreCase(clsStaticData.transKeyWord("ROLE" ,CurrentESSession.getPreferedUserLanguage())) )
               {
                    // changed = objectRights.delRight(hdsObject.getDBName(),hdsObject.getObjTablename(),hdsObject.getObjDkey());
                    changed = objectRights.setRights(hdsObject.getDBName() , hdsObject.getObjTablename() , hdsObject.getObjDkey() , 1 , ActorName ,
                              rightsforActor[infoRightsObject._cstNumRead] , rightsforActor[infoRightsObject._cstNumWrite] ,
                              rightsforActor[infoRightsObject._cstNumMove] , rightsforActor[infoRightsObject._cstNumCopy] ,
                              rightsforActor[infoRightsObject._cstNumDelete] , rightsforActor[infoRightsObject._cstNumRights]);
               }
               else
               {
                    // changed = objectRights.delRight(hdsObject.getDBName(),hdsObject.getObjTablename(),hdsObject.getObjDkey());
                    changed = objectRights.setRights(hdsObject.getDBName() , hdsObject.getObjTablename() , hdsObject.getObjDkey() , 0 , ActorName ,
                              rightsforActor[infoRightsObject._cstNumRead] , rightsforActor[infoRightsObject._cstNumWrite] ,
                              rightsforActor[infoRightsObject._cstNumMove] , rightsforActor[infoRightsObject._cstNumCopy] ,
                              rightsforActor[infoRightsObject._cstNumDelete] , rightsforActor[infoRightsObject._cstNumRights]);
               }
               if (changed)
                    return new JSONObject().put("d" , "1");
               else
                    throw new DMSException(DMS_ERROR.PERMISSON_ERROR , DMSException.CreateErrorMessage("Couldnt Save Permissions"));
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
               throw new DMSException(DMS_ERROR.PERMISSON_ERROR , e);
          }
          finally
          {
        	  
          }
     }
     
     public JSONObject loadEditPermission(String userChosen, long listId) throws Exception
     {
    	 String[] actorInfo = userChosen.split("_%%_");
         try
         {
        	 String docTypeId = "";
        	 String actorType = "";
        	 String actorName = "";
        	 String actorId = "";
             CheckAllCategoriesDbObject checkAllCategories = new CheckAllCategoriesDbObject(); 
             DmsContentTypeManager contentTypeManager = new DmsContentTypeManager(); 
             ViewList<DmsNodeContentTypeViewObject> contentTypesArrayList = contentTypeManager.getContentTypesArrayOfFolder(new Long(listId).toString());
             
             for(DmsNodeContentTypeViewObject object : contentTypesArrayList)
             {
          	   if( DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD.equals(object.getType()))
          	   {
          		   docTypeId = object.getTableId();
          	   }
             }
             
        	 if (actorInfo[0].equalsIgnoreCase("ROLE") || actorInfo[0].equalsIgnoreCase(clsStaticData.transKeyWord("ROLE" ,CurrentESSession.getPreferedUserLanguage())) )
             {
            	 actorName = actorInfo[1];
            	 actorId = new Long (new RoleAPI(actorName).getRole().getRoleID()).toString();
            	 actorType = "1";
            	 checkAllCategories = CheckAllCategoriesDbObject.getCheckAllCategory(docTypeId, actorId, actorType);
             }
             else if (actorInfo[0].equalsIgnoreCase("USER") || actorInfo[0].equalsIgnoreCase(clsStaticData.transKeyWord("USER" ,CurrentESSession.getPreferedUserLanguage())) )
             {
            	 actorName = actorInfo[1];
            	 actorId = new Long (new UserAPI(actorName).getUser().getUserID()).toString();
            	 actorType = "0";
            	 checkAllCategories = CheckAllCategoriesDbObject.getCheckAllCategory(docTypeId, actorId, actorType);
             }
             
        	 if(checkAllCategories != null && checkAllCategories.exists())
        	 {
        		 return new JSONObject().put("d" , checkAllCategories.getCheckAll()); 
        	 }
        	 else
        	 {
        		 return new JSONObject().put("d" , "0");
        	 }
        	 
         }
         catch (Exception e)
         {
              clsStaticData.tra.error(e.getStackTrace().toString());
              throw new DMSException(DMS_ERROR.PERMISSON_ERROR , e);
         }
     }
     
     public JSONObject editPermission(String userChosen, String chosenPermissionLevel, long listId, clsParams _params, boolean noFiltering) throws Exception
     {
          String[] actorInfo = userChosen.split("_%%_");
          DBUtil dbHds = null;
          boolean changed = false;
          hdsNodeRight noderight = null;
          try
          {
               
              String docTypeId = "";
              String actorId = "";
//              String checkAll = "";
//              CheckAllCategoriesDbObject checkAllCategories = new CheckAllCategoriesDbObject(); check all removed
              DmsContentTypeManager contentTypeManager = new DmsContentTypeManager(); 
              ViewList<DmsNodeContentTypeViewObject> contentTypesArrayList = contentTypeManager.getContentTypesArrayOfFolder(new Long(listId).toString());
              
              for(DmsNodeContentTypeViewObject object : contentTypesArrayList)
              {
           	   if( DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD.equals(object.getType()))
           	   {
           		   docTypeId = object.getTableId();
           	   }
              }
              
               String sHdsDBName = DMSFolderObjects.dPortabDBName;
               dbHds = new DBUtil(sHdsDBName);
               
               String ActorName;
               
               if (actorInfo[0].equalsIgnoreCase("ROLE") || actorInfo[0].equalsIgnoreCase(clsStaticData.transKeyWord("ROLE" ,CurrentESSession.getPreferedUserLanguage())) )
               {
                    ActorName = actorInfo[1];
               }
               else
               {
                    
                    // UserAPI userApi = new UserAPI(actorInfo[1]);
                    // ActorId = userApi.getUser().getUserID();
                    ActorName = actorInfo[1];
               }
               
               noderight = new hdsNodeRight(dbHds , null);
               boolean[] rightsforActor = PermissionLevelsDBObject.getPermissionNodeRightsById(chosenPermissionLevel);
               
               if (actorInfo[0].equalsIgnoreCase("ROLE") || actorInfo[0].equalsIgnoreCase(clsStaticData.transKeyWord("ROLE" ,CurrentESSession.getPreferedUserLanguage())) )
               {
            	    RoleAPI role = new RoleAPI(Integer.parseInt(ActorName));
            	    actorId = new Long (role.getRole().getRoleID()).toString();
                    changed = noderight.delRight(listId , role.getRole().getRoleName() , 1);
                    changed = noderight.setRights(listId , 1 , role.getRole().getRoleName() , rightsforActor[infoRightsNode._cstNumRead] ,
                              rightsforActor[infoRightsNode._cstNumWrite] , rightsforActor[infoRightsNode._cstNumLinkNode] ,
                              rightsforActor[infoRightsNode._cstNumLinkObject] , rightsforActor[infoRightsNode._cstNumMove] ,
                              rightsforActor[infoRightsNode._cstNumCopy] , rightsforActor[infoRightsNode._cstNumDelete] ,
                              rightsforActor[infoRightsNode._cstNumRights]);
                      SqlTool.execute(DMSService.DBName, String.format("update HDSNODERIGHT set HNR_RIGHT8 = '%s' ,HNR_RIGHT9 = '%s' where "
                      		+ "HNR_ACTORTYPE = 1 and HNR_ACTORID ='%s' and HNR_NODEID = '%s'", rightsforActor[infoRightsNode._cstNum9]?"1":"0",rightsforActor[infoRightsNode._cstNum10]?"1":"0"
                      				,role.getRole().getRoleID(),listId));
                      
                      //                    noderight.setRights(infoRightsNode._cstNum9, rightsforActor[infoRightsNode._cstNum9]+"");
//                    noderight.setRights(infoRightsNode._cstNum10, rightsforActor[infoRightsNode._cstNum10]+"");
//                    checkAll = noFiltering?"1":"0";
//                    CheckAllCategoriesDbObject deletedCheckAllCategories = CheckAllCategoriesDbObject.getCheckAllCategory(docTypeId, actorId, "1");
//                    if(deletedCheckAllCategories != null && deletedCheckAllCategories.exists())
//                    {
//                    	deletedCheckAllCategories.delete();
//                    }
                    
//                    checkAllCategories.setActorKey(actorId);
//                    checkAllCategories.setActorType("1");
//                    checkAllCategories.setDocTypeId(docTypeId);
//                    checkAllCategories.setCheckAll(checkAll);
//                    checkAllCategories.save();
    				if (changed)
    				{	
    					AuditTrailDbObject.savePermissionTrail(DMSAuditTrailEnum.saveeditpermission.toString(), String.valueOf(listId), "1", actorId , chosenPermissionLevel, null);
    				}	
               }
               else
               {
            	   	UserAPI userAPI = new UserAPI(Integer.parseInt(ActorName));
            	   	actorId = new Long (userAPI.getUser().getUserID()).toString();
            	   	ActorName = userAPI.getUser().getUserCode();
            	    changed = noderight.delRight(listId , ActorName , 0);
                    changed = noderight.setRights(listId , 0 , ActorName , rightsforActor[infoRightsNode._cstNumRead] ,
                              rightsforActor[infoRightsNode._cstNumWrite] , rightsforActor[infoRightsNode._cstNumLinkNode] ,
                              rightsforActor[infoRightsNode._cstNumLinkObject] , rightsforActor[infoRightsNode._cstNumMove] ,
                              rightsforActor[infoRightsNode._cstNumCopy] , rightsforActor[infoRightsNode._cstNumDelete] ,
                              rightsforActor[infoRightsNode._cstNumRights]);
                    SqlTool.execute(DMSService.DBName, String.format("update HDSNODERIGHT set HNR_RIGHT8 = '%s' ,HNR_RIGHT9 = '%s' where "
                    		+ "HNR_ACTORTYPE = 0 and HNR_ACTORID ='%s' and HNR_NODEID = '%s'", rightsforActor[infoRightsNode._cstNum9]?"1":"0",rightsforActor[infoRightsNode._cstNum10]?"1":"0"
                    				,actorId,listId));
//                    checkAll = noFiltering?"1":"0";
                    
//                    CheckAllCategoriesDbObject deletedCheckAllCategories = CheckAllCategoriesDbObject.getCheckAllCategory(docTypeId, actorId, "0");
//                    if(deletedCheckAllCategories != null && deletedCheckAllCategories.exists())
//                    {
//                    	deletedCheckAllCategories.delete();
//                    }
                    
//                    checkAllCategories.setActorKey(actorId);
//                    checkAllCategories.setActorType("0");
//                    checkAllCategories.setDocTypeId(docTypeId);
//                    checkAllCategories.setCheckAll(checkAll);
//                    checkAllCategories.save();  
    				if (changed)
    				{	
    					AuditTrailDbObject.savePermissionTrail(DMSAuditTrailEnum.saveeditpermission.toString(), String.valueOf(listId), "0", String.valueOf(new UserAPI(ActorName).getUser().getUserID()) , chosenPermissionLevel, null);
    				}                    
               }
               if (changed)
                    return new JSONObject().put("d" , "1");
               else
                    throw new DMSException(DMS_ERROR.PERMISSON_ERROR , DMSException.CreateErrorMessage("Couldnt Save Permissions"));
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
               throw new DMSException(DMS_ERROR.PERMISSON_ERROR , e);
          }
          finally
          {
        	  if(null != noderight)
        	  {
        		  noderight.close();
        	  }
               DBUtil.close(dbHds);
          }
          
     }
     
     public JSONObject inviteUser(String userChosen, String PermissionLevel, long listId, clsParams _params, boolean noFiltering) throws Exception
     {
    	 hdsNodeRight noderight = null;
          try
          {
               HDSService hdsService = (HDSService) clsStaticData.getService(serviceList.STR_HDS);
               openConnection(hdsService.getHdsDBName());
         	  DBUtil dbUtil = modify.getFromDBUtilPool(hdsService.getHdsDBName());
         	 dbUtil.setAutoCommit(false);

               String ActorName;
               String[] invitedInfo = userChosen.split("_%%_");
               String integrationCts = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "Permission_Integrated_CTS", "");
               
               if (invitedInfo[0].equalsIgnoreCase("ROLE") || invitedInfo[0].equalsIgnoreCase(clsStaticData.transKeyWord("ROLE" ,CurrentESSession.getPreferedUserLanguage())) )
               {
                    ActorName = invitedInfo[1];
               }
               else
               {
                    ActorName = invitedInfo[1];
               }
               
               noderight = new hdsNodeRight(dbUtil , null);
               boolean[] rightsforActor;
               
//               String docTypeId = "";
               String actorId = "";
//               String checkAll = "";

//               CheckAllCategoriesDbObject checkAllCategories = new CheckAllCategoriesDbObject(); 
//               DmsContentTypeManager contentTypeManager = new DmsContentTypeManager(); 
//               ViewList<DmsNodeContentTypeViewObject> contentTypesArrayList = contentTypeManager.getContentTypesArrayOfFolder(new Long(listId).toString());
               
//               for(DmsNodeContentTypeViewObject object : contentTypesArrayList)
//               {
//            	   if(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD.equals(object.getType() ))
//            	   {
//            		   docTypeId = object.getTableId();
//            	   }
//               }
               
               // if a default role is given to the folder, the user inherits its
               // permissions from this role rights
               /*
                * RoleAPI roleDef = new RoleAPI(PermissionRole); Long roleId = roleDef.getRole().getRoleID();
                */
               rightsforActor = PermissionLevelsDBObject.getPermissionNodeRightsById(PermissionLevel);
               String nodeRight8 = rightsforActor[infoRightsNode._cstNum9]?"1":"0";
               String nodeRight9 = rightsforActor[infoRightsNode._cstNum10]?"1":"0";
               if (invitedInfo[0].equalsIgnoreCase("user") || invitedInfo[0].equalsIgnoreCase(clsStaticData.transKeyWord("USER" ,CurrentESSession.getPreferedUserLanguage())) )
               {
            	   if(integrationCts.equalsIgnoreCase("true")) {
                       ActorName = new UserAPI(Integer.parseInt(ActorName)).getUser().getUserCode();
                   }
            	//   actorId = ActorName;
            	 //  ActorName = new UserAPI(new Long (actorId)).getUser().getUserCode();
            	   actorId = new UserAPI(ActorName).getUser().getUserID()+"";
                   noderight.setRights(listId , 0 , ActorName , rightsforActor[infoRightsNode._cstNumRead] ,
                             rightsforActor[infoRightsNode._cstNumWrite] , rightsforActor[infoRightsNode._cstNumLinkNode] ,
                             rightsforActor[infoRightsNode._cstNumLinkObject] , rightsforActor[infoRightsNode._cstNumMove] ,
                             rightsforActor[infoRightsNode._cstNumCopy] , rightsforActor[infoRightsNode._cstNumDelete] ,
                             rightsforActor[infoRightsNode._cstNumRights]);       
                   /*sh add for save 8 and 9*/
                   SqlTool.execute("DMS", "update HDSNODERIGHT set HNR_RIGHT8 = " + nodeRight8
                		+ ", HNR_RIGHT9 = " + nodeRight9
                   		+ "where HNR_NODEID = "+listId+" and HNR_ACTORID = " + actorId + " and HNR_ACTORTYPE = 0");
//                   checkAll = noFiltering?"1":"0";
//                   checkAllCategories.setActorKey(actorId);
//                   checkAllCategories.setActorType("0");
//                   checkAllCategories.setDocTypeId(docTypeId);
//                   checkAllCategories.setCheckAll(checkAll);
//                   checkAllCategories.save();
               }
               else
               {
            	   if(integrationCts.equalsIgnoreCase("true")) {
                       ActorName = new RoleAPI(Integer.parseInt(ActorName)).getRole().getRoleName();
                   }
//            	   actorId = ActorName;
//            	   ActorName = new RoleAPI(actorId).getRole().getRoleName();
            	    actorId = new RoleAPI(ActorName).getRole().getRoleID() + "";
                   noderight.setRights(listId , 1 , ActorName , rightsforActor[infoRightsNode._cstNumRead] ,
                           rightsforActor[infoRightsNode._cstNumWrite] , rightsforActor[infoRightsNode._cstNumLinkNode] ,
                           rightsforActor[infoRightsNode._cstNumLinkObject] , rightsforActor[infoRightsNode._cstNumMove] ,
                           rightsforActor[infoRightsNode._cstNumCopy] , rightsforActor[infoRightsNode._cstNumDelete] ,
                           rightsforActor[infoRightsNode._cstNumRights]);
                   /*sh add for save 8 and 9*/
                   SqlTool.execute("DMS", "update HDSNODERIGHT set HNR_RIGHT8 = " + nodeRight8
                		+ ", HNR_RIGHT9 = " + nodeRight9 
                   		+ "where HNR_NODEID = "+listId+" and HNR_ACTORID = " + actorId + " and HNR_ACTORTYPE = 1");
//                   checkAll = noFiltering?"1":"0";    
//                   checkAllCategories.setActorKey(actorId);
//                   checkAllCategories.setActorType("1");
//                   checkAllCategories.setDocTypeId(docTypeId);
//                   checkAllCategories.setCheckAll(checkAll);
//                   checkAllCategories.save();
               }
               
   			if (invitedInfo[0].equalsIgnoreCase("user") || invitedInfo[0].equalsIgnoreCase(clsStaticData.transKeyWord("USER" ,CurrentESSession.getPreferedUserLanguage())))
   			{
   				AuditTrailDbObject.savePermissionTrail(DMSAuditTrailEnum.inviteuser.toString(), String.valueOf(listId), "0", actorId, PermissionLevel, modify);
   			}
   			else
   			{
   				AuditTrailDbObject.savePermissionTrail(DMSAuditTrailEnum.inviteuser.toString(), String.valueOf(listId), "1", actorId, PermissionLevel, modify);
   			}               
          }
          catch (Exception ex)
          {
               ex.printStackTrace();
          }
          finally
          {
               _params.close();
               if(null != noderight)
               {
            	   noderight.close();
               }
               closeConnection();
          }
          return new JSONObject().put("d" , "1");
     }
     
     public JSONObject getRolePermissionList() throws Exception
     {
          JSONObject retVal = new JSONObject();
          JSONObject tmpRetVal = new JSONObject();
          JSONArray permLvLArray = new JSONArray();
          String csRolesTable = "CSROLE";
          String APPNAME = "DMS";
          String dPortalSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "")+".";
          ResultSet rsPermissionLevels = null;
          
          try
          {
        	  openConnection(DMSService.DBdPortalName);
        	  DBUtil dbUtil = modify.getFromDBUtilPool(DMSService.DBName);
        	  dbUtil.setAutoCommit(false);
        	  if(dbUtil.getJDBCDriverInfo().isSqlServer())
        		  dPortalSchema = dPortalSchema + ".";
        	  
              ESList list = new ESList("PermissionLevels");
              rsPermissionLevels = dbUtil.execQuery("SELECT NAME, DKEY, DESCRIPTION, PERMISSION_LEVEL FROM " 
        		  + dPortalSchema + "" + csRolesTable + " WHERE APPNAME='" + APPNAME + "' AND PERMISSION_TYPE ='" + 0 + "'");
              while (rsPermissionLevels.next())
              {
                   // listUsers.add(rs.getString("USERCODE"));
                   tmpRetVal.put("RoleId" , rsPermissionLevels.getString("DKEY"));
                   tmpRetVal.put("RoleName" , rsPermissionLevels.getString("NAME"));
                   tmpRetVal.put("RolePermLvlName" , list.get(rsPermissionLevels.getString("PERMISSION_LEVEL")).getLabel());
                   tmpRetVal.put("type" , "Role");
                   tmpRetVal.put("Order" , rsPermissionLevels.getString("DKEY"));
                   tmpRetVal.put("Description" , rsPermissionLevels.getString("DESCRIPTION"));
                   permLvLArray.put(tmpRetVal);
                   tmpRetVal = new JSONObject();
              }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
          }
          finally
          {
        	  DBUtil.closeRS(rsPermissionLevels);
              closeConnection();
          }
          
          retVal.put("d" , permLvLArray);
          return retVal;
     }
     
     public JSONObject getPermissionList() throws Exception
     {
          
          JSONObject retVal = new JSONObject();
          JSONObject tmpRetVal = new JSONObject();
          JSONArray usersArray = new JSONArray();
          JSONArray rolesArray = new JSONArray();
          JSONArray permLvLArray = new JSONArray();
          
          ResultSet rsUsers = null;
          ResultSet rsRoles = null;
          ResultSet rsPermissionLevels = null;
          String tableName = "CSUSER";
          String csRolesTable = "CSROLE";
          String APPNAME = "DMS";
          try
          {
               openConnection(DMSService.DBName);
               DBUtil dbUtil = modify.getFromDBUtilPool(DMSService.DBName);
               dbUtil.setAutoCommit(false);
               rsUsers = dbUtil.execQuery("SELECT USERCODE, DKEY, DESCRIPTION FROM " + tableName + " WHERE APPNAME='" + APPNAME + "'");
               while (rsUsers.next())
               {
                    // listUsers.add(rs.getString("USERCODE"));
                    tmpRetVal.put("UserId" , rsUsers.getString("DKEY"));
                    
                    tmpRetVal.put("UserName" , rsUsers.getString("USERCODE"));
                    tmpRetVal.put("Order" , rsUsers.getString("DKEY"));
                    tmpRetVal.put("type" , "User");
                    tmpRetVal.put("Description" , rsUsers.getString("DESCRIPTION"));
                    
                    usersArray.put(tmpRetVal);
                    tmpRetVal = new JSONObject();
               }
               
               String perm_type = "0";
               
               rsRoles = dbUtil.execQuery("SELECT NAME, DKEY, DESCRIPTION FROM " + csRolesTable + " WHERE APPNAME='" + APPNAME
                         + "' AND PERMISSION_TYPE <>'" + perm_type + "'");
               while (rsRoles.next())
               {
                    // listUsers.add(rs.getString("USERCODE"));
                    tmpRetVal.put("RoleId" , rsRoles.getString("DKEY"));
                    
                    tmpRetVal.put("RoleName" , rsRoles.getString("NAME"));
                    tmpRetVal.put("type" , "Role");
                    tmpRetVal.put("Order" , rsRoles.getString("DKEY"));
                    
                    tmpRetVal.put("Description" , rsRoles.getString("DESCRIPTION"));
                    
                    rolesArray.put(tmpRetVal);
                    tmpRetVal = new JSONObject();
               }
               
               ESList list = new ESList("PermissionLevels");
               rsPermissionLevels = dbUtil.execQuery("SELECT NAME, DKEY, DESCRIPTION, PERMISSION_LEVEL FROM " + csRolesTable + " WHERE APPNAME='"
                         + APPNAME + "' AND PERMISSION_TYPE ='" + perm_type + "'");
               while (rsPermissionLevels.next())
               {
                    // listUsers.add(rs.getString("USERCODE"));
                    tmpRetVal.put("RoleId" , rsPermissionLevels.getString("DKEY"));
                    
                    tmpRetVal.put("RoleName" , rsPermissionLevels.getString("NAME"));
                    tmpRetVal.put("RolePermLvlName" , list.get(rsPermissionLevels.getString("PERMISSION_LEVEL")).getLabel());
                    tmpRetVal.put("type" , "Role");
                    tmpRetVal.put("Order" , rsPermissionLevels.getString("DKEY"));
                    
                    tmpRetVal.put("Description" , rsPermissionLevels.getString("DESCRIPTION"));
                    
                    permLvLArray.put(tmpRetVal);
                    tmpRetVal = new JSONObject();
               }
               
          }
          catch (Exception ex)
          {
               ex.printStackTrace();
          }
          finally
          {
               DBUtil.closeRS(rsUsers);
               DBUtil.closeRS(rsRoles);
               DBUtil.closeRS(rsPermissionLevels);
               closeConnection();
          }
          retVal.put("userList" , usersArray);
          retVal.put("roleList" , rolesArray);
          retVal.put("permLvLList" , permLvLArray);
          return retVal;
     }
     
     /**
     * get menu permission List
     * @param roleId
     * @return
     * @throws Exception
     */
    public JSONObject getMenuPermissionList(long roleId) throws Exception
     {
          JSONObject retVal = new JSONObject();
          JSONObject tmpRetVal = new JSONObject();
          RoleMng roleMng = new RoleMng();
          List<RoleAPI> roleList = roleMng.getList();
          Vector<MenuAPI> menus = null;// ;= roleMngetMenus();
          HashMap hs = new HashMap();
          
          for (int i = 0; i < roleList.size(); i++)
          {
               menus = roleList.get(i).getMenus();
               
               for (MenuAPI menuAPI : menus)
               {
                    if (!hs.isEmpty())
                    {
                         JSONObject elementObject = (JSONObject) hs.get(menuAPI.getMenu().getMenuName());
                         if (elementObject != null)
                         {
                              String ItemIds = String.valueOf(elementObject.get("ItemIds"));
                              if (ItemIds.contains(","))
                              {
                                   List<String> itemtList = Arrays.asList(ItemIds.split(","));
                                   
                                   if (hs.containsKey(menuAPI.getMenu().getMenuName()))
                                   {
                                        
                                        if (!itemtList.contains(menuAPI.getMenu().getMenuID()))
                                        {
                                             ItemIds += "," + menuAPI.getMenu().getMenuID();
                                             elementObject.remove("ItemIds");
                                             elementObject.put("ItemIds" , ItemIds);
                                             hs.remove(menuAPI.getMenu().getMenuName());
                                             hs.put(menuAPI.getMenu().getMenuName() , elementObject);
                                        }
                                   }
                              }
                         }
                         else
                         {
                              JSONObject tmp = new JSONObject();
                              
                              // tmp.put("ItemName", menuAPI.getMenu().getMenuName());
                              if (menuAPI.getMenu().getMenuName().startsWith("DMS-") && menuAPI.getMenu().getMenuName().length() > 4)
                              {
                                   tmp.put("ItemName" , menuAPI.getMenu().getMenuName().substring(7));
                                   tmp.put("ItemIds" , String.valueOf(menuAPI.getMenu().getMenuID()));
                                   tmp.put("StrRoleDefinitons" , "1073741829,1073741828,1073741830,1073741827");
                                   tmp.put("StrRequiredPermissions" , menuAPI.getMenu().getMenuExMode());
                                   
                                   hs.put(menuAPI.getMenu().getMenuName() , tmp);
                              }
                         }
                    }
                    else
                    {
                         if (menuAPI.getMenu().getMenuName().startsWith("DMS-") && menuAPI.getMenu().getMenuName().length() > 4)
                         {
                              JSONObject tmp = new JSONObject();
                              // tmp.put("ItemName", menuAPI.getMenu().getMenuName());
                              tmp.put("ItemName" , menuAPI.getMenu().getMenuName().substring(7));
                              tmp.put("ItemIds" , String.valueOf(menuAPI.getMenu().getMenuID()));
                              tmp.put("StrRoleDefinitons" , "1073741829,1073741828,1073741830,1073741827");
                              tmp.put("StrRequiredPermissions" , menuAPI.getMenu().getMenuExMode());
                              
                              hs.put(menuAPI.getMenu().getMenuName() , tmp);
                         }
                    }
               }
          } // end for loop for roles
          
          for (Object key : hs.keySet())
          {
               tmpRetVal = (JSONObject) hs.get(key);
               retVal.append("d" , tmpRetVal);
               tmpRetVal = new JSONObject();
          }
          
          // to get for the specified role
          
          RoleAPI role = new RoleAPI(roleId);
          Vector<MenuAPI> menus1 = null;// ;= roleMngetMenus();
          HashMap hs1 = new HashMap();
          
          menus1 = role.getMenus();
          
          for (MenuAPI menuAPI : menus1)
          {
               if (!hs1.isEmpty())
               {
                    JSONObject elementObject = (JSONObject) hs1.get(menuAPI.getMenu().getMenuName());
                    if (elementObject != null)
                    {
                         String ItemIds = String.valueOf(elementObject.get("ItemIds"));
                         List<String> itemtList = Arrays.asList(ItemIds.split(","));
                         
                         if (hs1.containsKey(menuAPI.getMenu().getMenuName()))
                         {
                              // foundMenuItem = true;
                              // we check if the id is found in the itemIds list
                              if (!itemtList.contains(menuAPI.getMenu().getMenuID()))
                              {
                                   ItemIds += "," + menuAPI.getMenu().getMenuID();
                                   elementObject.remove("ItemIds");
                                   elementObject.put("ItemIds" , ItemIds);
                                   hs1.remove(menuAPI.getMenu().getMenuName());
                                   hs1.put(menuAPI.getMenu().getMenuName() , elementObject);
                              }
                         }
                    }
                    else
                    {
                         JSONObject tmp = new JSONObject();
                         tmp.put("ItemName" , menuAPI.getMenu().getMenuName());
                         tmp.put("ItemIds" , String.valueOf(menuAPI.getMenu().getMenuID()));
                         tmp.put("StrRoleDefinitons" , "1073741829,1073741828,1073741830,1073741827");
                         tmp.put("StrRequiredPermissions" , menuAPI.getMenu().getMenuExMode());
                         
                         hs1.put(menuAPI.getMenu().getMenuName() , tmp);
                    }
               }
               else
               {
                    JSONObject tmp = new JSONObject();
                    tmp.put("ItemName" , menuAPI.getMenu().getMenuName());
                    tmp.put("ItemIds" , String.valueOf(menuAPI.getMenu().getMenuID()));
                    tmp.put("StrRoleDefinitons" , "1073741829,1073741828,1073741830,1073741827");
                    tmp.put("StrRequiredPermissions" , menuAPI.getMenu().getMenuExMode());
                    
                    hs1.put(menuAPI.getMenu().getMenuName() , tmp);
               }
          } // end for loop for menus
          
          for (Object key : hs1.keySet())
          {
               tmpRetVal = (JSONObject) hs.get(key);
               retVal.append("r" , tmpRetVal);
               tmpRetVal = new JSONObject();
          }
          hs.clear();
          hs1.clear();
          return retVal;
     }
     
     /**
     * Save menu Permissions 
     * @param roleId
     * @param itm
     * @param itmToRmv
     * @return
     * @throws Exception
     */
    public JSONObject saveItemPermissions(String roleId, MultiValue<Object> itm, MultiValue<Object> itmToRmv) throws Exception
     {

          RoleAPI role = new RoleAPI(Long.valueOf(roleId));
          Vector<MenuAPI> menus = new Vector<MenuAPI>();
          ResultSet rs = null;
          String dbName = DMSService.DBName;
          try
          {
        	  openConnection(dbName);
        	  DBUtil dbUtil = modify.getFromDBUtilPool(DMSService.DBName);
        	  dbUtil.setAutoCommit(false);
              rs = dbUtil.execQueryPrepareStatement("CSMENU" , "SELECT * FROM CSMENU WHERE APPLIC='DMS'" , null ,
                        ResultSet.TYPE_SCROLL_INSENSITIVE , ResultSet.CONCUR_READ_ONLY);
              while (rs.next())
              {
                   MenuAPI api = new MenuAPI(Long.valueOf(rs.getString("DKEY")));
                   menus.addElement(api);
                   
              }
              
              role.removeRoleMenus();

              for (int i = 0; i < itm.size(); i++)
              {
                   MenuAPI api = new MenuAPI(Long.valueOf(itm.get(i).toString()));
                   role.assignMenu(api);
              }
          }
		finally {
	          DBUtil.closeRS(rs);
	          closeConnection();

		}          
        
          return new JSONObject().put("d" , "1");
     }


     
     /**
     * Delete user From object permission
     * @param usersLoginName
     * @param listId
     * @param hdsDatalstKey
     * @param itemObjId
     * @return
     * @throws SQLException
     * @throws Exception
     */
    public boolean deleteUserFromObjectPerm(MultiValue<Object> usersLoginName, long listId, String hdsDatalstKey, String itemObjId) throws SQLException, Exception{
          HdsDataListDbObject hdsObject = null;
//          hdsObjectRight nodeObjRight = null;
          hdsObjectRightExt nodeObjRightExt = null;
          String[] Pems ;
          try{
//               nodeObjRight = new hdsObjectRight(DMSService.DBName);
               nodeObjRightExt = new hdsObjectRightExt(DMSService.DBName);
               hdsObject = new HdsDataListDbObject(hdsDatalstKey);
           	   DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");
           	   LocalDateTime now = LocalDateTime.now();
           	   String dateDelete = dtf.format(now);
           	   String userDelete = CurrentESSession.getUserCode();
           	   String nodeId = String.valueOf(listId);
               for (int i = 0; i < usersLoginName.size(); i++){
            	   Method delMethod = nodeObjRightExt.getClass().getDeclaredMethod("delRight", String.class ,String.class,String.class,String.class,long.class,String.class,String.class,String.class);
            	   delMethod.setAccessible(true);
            	   Pems = String.valueOf(usersLoginName.get(i)).split("_%%_");
            	   if(Pems[0].equals("USER") || Pems[0].equalsIgnoreCase(clsStaticData.transKeyWord("USER" ,CurrentESSession.getPreferedUserLanguage()))){
//            		   delMethod.invoke(nodeObjRight,DMSService.DBName , hdsObject.getObjTablename() , itemObjId,Pems[1],hdsTools.ActorRight.lActorUser);
            		   delMethod.invoke(nodeObjRightExt,DMSService.DBName , hdsObject.getObjTablename() , itemObjId,Pems[1],hdsTools.ActorRight.lActorUser, dateDelete, userDelete, nodeId);
            	   }
            	   else{
//            		   delMethod.invoke(nodeObjRight,DMSService.DBName , hdsObject.getObjTablename() , itemObjId,Pems[1],hdsTools.ActorRight.lActorRole);
            		   delMethod.invoke(nodeObjRightExt,DMSService.DBName , hdsObject.getObjTablename() , itemObjId,Pems[1],hdsTools.ActorRight.lActorRole, dateDelete, userDelete, nodeId);
            	   }
            	   delMethod.setAccessible(false);
               }
               return true;
          }catch (Exception e){
               throw new DMSException(DMS_ERROR.PERMISSON_ERROR , e);
          }finally{}
     }
     
     /**
     * Delete user From folder permission 
     * @param usersLoginName
     * @param listId
     * @return
     * @throws SQLException
     * @throws Exception
     */
    public JSONObject deleteUserFromFolderPerm(MultiValue<Object> usersLoginName, long listId) throws SQLException, Exception
     {
    	 DBUtil _dbUtil = null;
    	 hdsNode node = null;
    	 hdsNodeRight nodeRight = null;
    	 String actorType = "";
    	 String actorName = "";
    	 String actorId = "";
    	 String docTypeId = "";
    	 try
    	 {
             node = new hdsNode(listId , "" , userCode , "");
             _dbUtil = new DBUtil(DMSFolderObjects.dPortabDBName);
             nodeRight = new hdsNodeRight(_dbUtil , null);
             
             
             CheckAllCategoriesDbObject checkAllCategories = new CheckAllCategoriesDbObject(); 
             DmsContentTypeManager contentTypeManager = new DmsContentTypeManager(); 
             ViewList<DmsNodeContentTypeViewObject> contentTypesArrayList = contentTypeManager.getContentTypesArrayOfFolder(new Long(listId).toString());
             
             for(DmsNodeContentTypeViewObject object : contentTypesArrayList)
             {
          	   if( DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD.equals(object.getType()))
          	   {
          		   docTypeId = object.getTableId();
          	   }
             }
             // want to delete user from node
             for (Object o : usersLoginName)
             {
   			if (o.toString().contains("ROLE") || o.toString().contains(clsStaticData.transKeyWord("ROLE" ,CurrentESSession.getPreferedUserLanguage()))) {
   				RoleAPI role = new RoleAPI(Integer.parseInt(o.toString().split("_%%_")[1]));
   				nodeRight.delRight(listId, role.getRole().getRoleName(), 1);
//   				actorName = role.getRole().getRoleName();//o.toString().split("_%%_")[1];
   				actorType = "1";
   				actorId = new Long (role.getRole().getRoleID()).toString();
   				checkAllCategories = CheckAllCategoriesDbObject.getCheckAllCategory(docTypeId, actorId, actorType);
   				if(checkAllCategories != null && checkAllCategories.exists())
   				{
   					checkAllCategories.delete();
   				}
				AuditTrailDbObject.savePermissionTrail(DMSAuditTrailEnum.deleteuserfromfolderpermission.toString(),
						String.valueOf(listId), "1",actorId , null, null);			
   			} else {
   				UserAPI userAPI = new UserAPI(Integer.parseInt(o.toString().split("_%%_")[1]));
   				nodeRight.delRight(listId, userAPI.getUser().getUserCode(), 0);
//   				actorName = userAPI.getUser().getUserCode();
   				actorType = "0";
   				actorId = new Long(userAPI.getUser().getUserID()).toString();
   				checkAllCategories  = CheckAllCategoriesDbObject.getCheckAllCategory(docTypeId, actorId, actorType);
   				if(checkAllCategories != null && checkAllCategories.exists())
   				{
   					checkAllCategories.delete();
   				}
				AuditTrailDbObject.savePermissionTrail(DMSAuditTrailEnum.deleteuserfromfolderpermission.toString(),
						String.valueOf(listId), "0", actorId, null, null);   				

   			// nodeRight.execute();
             }    		 
    	 }
    	 }
    	 finally {
             if(null != node)
             {
            	 node.close();	 
             }             
             if(null != nodeRight)
             {
            	 nodeRight.close();	 
             }
    		 if(null != _dbUtil )
    		 {
    			 DBUtil.close(_dbUtil);	 
    		 }
		}
          
          return new JSONObject().put("d" , "1");
     }
     
}
