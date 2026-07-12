package es.cls.dms.baseclass;

import java.util.List;

import hdsext.hdsNodeRightExt;
import hdsext.hdsObjectRightExt;
import hdsext.map.DmsHdsActorRight;

import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.SqlTool; 
import es.cls.dms.dbo.HdsDataListDbObject;
import es.cls.dms.dbo.PermissionLevelsDBObject;

import es.cls.dms.dbo.mappings.DmsHdsActorRights;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;

import es.cls.hds.hdsObjectRight;
import es.cls.hds.hdsTools;
import es.cls.hds.hdsNodeRight.infoRightsNode;

import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;  

public class DmsHdsRightManager
{
     String dBName = DMSService.DBName;
     
     public DmsHdsRightManager(String dBName)
     {
          this.dBName = dBName;
     }
     
     /**
     * Inherit Object Right from parent 
     * @param objectOnRight
     * @param ParentNode
     * @param profileCode
     * @return
     * @throws DMSException
     */
    public boolean setObjectRightByInheretance(String objectOnRight, String ParentNode, String profileCode) throws DMSException
     {
          DBUtil dbUtil = null;
          hdsNodeRightExt hdsNodeRight = null;
          
          try
          {
               dbUtil = new DBUtil(dBName);
               
               hdsNodeRight = new hdsNodeRightExt(dbUtil , null);
               DmsHdsActorRights nodeRights = hdsNodeRight.getRightsExt(ParentNode , false);
               
               List<DmsHdsActorRight> rightsList = nodeRights.getActorRightsList();
               hdsObjectRight right;
               for (DmsHdsActorRight dmsActorRight : rightsList)
               {
                    right = new hdsObjectRight(dBName);
                    right.setRights(dBName , profileCode , objectOnRight , dmsActorRight.getActorType() , dmsActorRight.getActorName() ,
                              dmsActorRight.getRights().get(hdsTools.NodeRightLabel.R_READ).equalsIgnoreCase("yes") ,
                              dmsActorRight.getRights().get(hdsTools.NodeRightLabel.R_WRITE).equalsIgnoreCase("yes") ,
                              dmsActorRight.getRights().get(hdsTools.NodeRightLabel.R_MOVE).equalsIgnoreCase("yes") ,
                              dmsActorRight.getRights().get(hdsTools.NodeRightLabel.R_COPY).equalsIgnoreCase("yes") ,
                              dmsActorRight.getRights().get(hdsTools.NodeRightLabel.R_DEL).equalsIgnoreCase("yes") ,
                              dmsActorRight.getRights().get(hdsTools.NodeRightLabel.R_RIGHTS).equalsIgnoreCase("yes")); // TODO
                                                                                                                        // modifyFcts
               }
               /*
                * hdsObjectRight right = new hdsObjectRight(DBName); rightDone = right.setFullRights(DBName ,String.valueOf(profile.profile().getProfileId()), String.valueOf(tableObject.getID()) , hdsTools.ActorRight.lActorUser , CurrentESSession.getUserCode());
                */
               
               return true;
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.PERMISSON_ERROR , e);
          }
          finally
          {
               if (hdsNodeRight != null)
                    hdsNodeRight.close();
               DBUtil.close(dbUtil);
          }
          
     }
     
     /**
     * add Permission for a specific user on a specific object  
     * @param itemId
     * @param actorType
     * @param actorName
     * @param permissionLevel
     * @return
     * @throws Exception
     */
    public boolean inviteUserToObject(String itemId, long actorType, String actorName, String permissionLevel) throws Exception
     {
          DBUtil dbUtil = null;
          
          HdsDataListDbObject hdsObject;
          hdsObjectRight hdsObjtRight;
          try
          {
               
               dbUtil = new DBUtil(dBName);
               hdsObject = new HdsDataListDbObject(itemId);
               
               boolean[] rightsforActor = PermissionLevelsDBObject.getPermissionObjRightsById(permissionLevel);
               
               hdsObjtRight = new hdsObjectRight(dBName);
               
               hdsObject = new HdsDataListDbObject(itemId);
               
               boolean[] objRights = hdsObjtRight.getRights(dBName , hdsObject.getObjTablename() , hdsObject.getObjDkey() ,
                         CurrentESSession.getUserCode());
               if (objRights[hdsObjectRight.infoRightsObject._cstNumRights])
               {
                    return hdsObjtRight.setRights(dBName , hdsObject.getObjTablename() , hdsObject.getObjDkey() , actorType , actorName ,
                              rightsforActor[hdsObjectRight.infoRightsObject._cstNumRead] ,
                              rightsforActor[hdsObjectRight.infoRightsObject._cstNumWrite] ,
                              rightsforActor[hdsObjectRight.infoRightsObject._cstNumMove] ,
                              rightsforActor[hdsObjectRight.infoRightsObject._cstNumCopy] ,
                              rightsforActor[hdsObjectRight.infoRightsObject._cstNumDelete] ,
                              rightsforActor[hdsObjectRight.infoRightsObject._cstNumRights]);
                    
               }
               else
               {
                    throw new DMSException(DMS_ERROR.NO_RIGHT , "NO SPECIFIC RIGHT");
               }
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.PERMISSON_ERROR , e);
          }
          finally
          {
               DBUtil.close(dbUtil);
          }
          
     }
    
    public boolean inviteUserToObject(String itemId, long actorType, String actorName, String permissionLevel, String nodeId) throws Exception{
         DBUtil dbUtil = null;
         HdsDataListDbObject hdsObject;
         hdsObjectRight hdsObjtRight;
         hdsObjectRightExt hdsObjtRightExt;
         try{
              dbUtil = new DBUtil(dBName);
              hdsObject = new HdsDataListDbObject(itemId);
//              boolean[] rightsforActor = PermissionLevelsDBObject.getPermissionNodeRightsById(permissionLevel);
              boolean[] rightsforActor = PermissionLevelsDBObject.getPermissionNodeRightsById(permissionLevel);
              hdsObjtRight = new hdsObjectRight(dBName);
              hdsObjtRightExt = new hdsObjectRightExt(dBName);
              hdsObject = new HdsDataListDbObject(itemId);
//              boolean[] objRights = hdsObjtRight.getRights(dBName , hdsObject.getObjTablename() , hdsObject.getObjDkey() , CurrentESSession.getUserCode());
              boolean[] objRights = hdsObjtRightExt.getRights(dBName , hdsObject.getObjTablename() , hdsObject.getObjDkey() , CurrentESSession.getUserCode());
              if (objRights[hdsObjectRight.infoRightsObject._cstNumRights]){
	           	   DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");
	           	   LocalDateTime now = LocalDateTime.now();
	           	   String dateCreate = dtf.format(now);
	           	   String userCreate = CurrentESSession.getUserCode();
//                   return hdsObjtRightExt.setRights(dBName , hdsObject.getObjTablename() , hdsObject.getObjDkey() , actorType , actorName ,
//                             rightsforActor[hdsObjectRight.infoRightsObject._cstNumRead] ,
//                             rightsforActor[hdsObjectRight.infoRightsObject._cstNumWrite] ,
//                             rightsforActor[hdsObjectRight.infoRightsObject._cstNumMove] ,
//                             rightsforActor[hdsObjectRight.infoRightsObject._cstNumCopy] ,
//                             rightsforActor[hdsObjectRight.infoRightsObject._cstNumDelete] ,
//                             rightsforActor[hdsObjectRight.infoRightsObject._cstNumRights],
//                             nodeId, userCreate, dateCreate);
	           	if(actorType == 0 ){
        	    	UserAPI uApi = new UserAPI(Long.parseLong(actorName));
        	    	actorName = uApi.getUser().getUserCode();
        	    }
	           	else{
	           		RoleAPI rApi = new RoleAPI(Long.parseLong(actorName));
	           		actorName = rApi.getRole().getRoleName();
	           	}
	           	   
	           	   return hdsObjtRightExt.setRights(dBName , hdsObject.getObjTablename() , hdsObject.getObjDkey() , actorType , actorName ,
                        rightsforActor[infoRightsNode._cstNumRead],
                        rightsforActor[infoRightsNode._cstNumWrite] ,
                        rightsforActor[infoRightsNode._cstNumMove] ,
                        rightsforActor[infoRightsNode._cstNumCopy] ,
                        rightsforActor[infoRightsNode._cstNumDelete] ,
                        rightsforActor[infoRightsNode._cstNumRights],
                        rightsforActor[infoRightsNode._cstNumLinkNode],
                        rightsforActor[infoRightsNode._cstNumLinkObject],
                        rightsforActor[infoRightsNode._cstNum9],
                        rightsforActor[infoRightsNode._cstNum10],
                        nodeId, userCreate, dateCreate);

              }else{
                   throw new DMSException(DMS_ERROR.NO_RIGHT , "NO SPECIFIC RIGHT");
              }
         }catch (Exception e){
              throw new DMSException(DMS_ERROR.PERMISSON_ERROR , e);
         }finally{
              DBUtil.close(dbUtil);
         }
    }
     /**
     * get Object permission Level 
     * @param objectId
     * @return
     * @throws DMSException
     */
    public int getObjectPermissionLevel(String objectId) throws DMSException
     {
          
          HdsDataListDbObject hdsObject;
          try
          {
               hdsObject = new HdsDataListDbObject(objectId);
               
               hdsObjectRight hdsObjtRight = new hdsObjectRight(dBName);
               
               boolean[] objRights = hdsObjtRight.getRights(dBName , hdsObject.getObjTablename() , hdsObject.getObjDkey() ,
                         CurrentESSession.getUserCode());
               
               return PermissionLevelsDBObject.detectPermissionLevel(objRights);
               
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.PERMISSON_ERROR , e);
          }
          finally
          {
               
          }
          
     }
     
     /**
     * get Node Permission Level 
     * @param nodeId
     * @return
     * @throws DMSException
     */
    public int getNodePermissionLevel(String nodeId) throws DMSException
     {
          
          DBUtil dbUtil = null;
          
          try
          {
               
               dbUtil = new DBUtil(dBName);
               
               hdsNodeRightExt hdsNodetRights = new hdsNodeRightExt(dbUtil , null);
               
               boolean[] nodeRights = hdsNodetRights.getArrayRights(nodeId , false);
               
               return PermissionLevelsDBObject.detectPermissionLevel(nodeRights);
               
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.PERMISSON_ERROR , e);
          }
          finally
          {
               DBUtil.close(dbUtil);
          }
          
     }
     
     /**
     * Check if given node has given right 
     * @param objectId
     * @param requestedObjectRight
     * @return
     * @throws DMSException
     */
    public boolean checkObjectRight(String objectId, int requestedObjectRight) throws DMSException
     {
          
          HdsDataListDbObject hdsObject;
          try
          {
               hdsObject = new HdsDataListDbObject(objectId);
               
               hdsObjectRight hdsObjtRight = new hdsObjectRight(dBName);
               
               boolean[] objRights = hdsObjtRight.getRights(dBName , hdsObject.getObjTablename() , hdsObject.getObjDkey() ,
                         CurrentESSession.getUserCode());
               
               return objRights[requestedObjectRight];
               
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.PERMISSON_ERROR , e);
          }
          finally
          {
               
          }
          
     }
     
     /**
     * Check if given node has given right 
     * @param nodeId
     * @param requestedNodeRight
     * @return
     * @throws DMSException
     */
    public boolean checkNodeRight(String nodeId, int requestedNodeRight) throws DMSException
     {
          
          DBUtil dbUtil = null;
          
          try
          {
               
               dbUtil = new DBUtil(dBName);
               
               hdsNodeRightExt hdsNodetRights = new hdsNodeRightExt(dbUtil , null);
               
               boolean[] nodeRights = hdsNodetRights.getArrayRights(nodeId , false);
               
               return nodeRights[requestedNodeRight];
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.PERMISSON_ERROR , e);
          }
          finally
          {
               DBUtil.close(dbUtil);
          }
     }
     
     /**
     * Get rights of object 
     * @param hdsObjectDkey
     * @return
     * @throws DMSException
     */
    public boolean[] getBooleanObjectRights(String hdsObjectDkey) throws DMSException
     {
          
          HdsDataListDbObject hdsObject;
          try
          {
               hdsObject = new HdsDataListDbObject(hdsObjectDkey);
               
               hdsObjectRight hdsObjtRight = new hdsObjectRight(dBName);
               
               boolean[] objRights = hdsObjtRight.getRights(dBName , hdsObject.getObjTablename() , hdsObject.getObjDkey() ,
                         CurrentESSession.getUserCode());
               
               return objRights;
               
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.PERMISSON_ERROR , e);
          }
          finally
          {
               
          }
          
     }
     
     /**
     * Get rights for node 
     * @param hdsNode
     * @return
     * @throws DMSException
     */
    public boolean[] getBooleanNodeRights(String hdsNode) throws DMSException
     {
          hdsNodeRightExt hdsNodetRight = null;
          DBUtil dbUtil = null;
          try
          {
               dbUtil = new DBUtil(DMSService.DBName);
               hdsNodetRight = new hdsNodeRightExt(dbUtil , null);
               
               return hdsNodetRight.getArrayRights(hdsNode , false);
               
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.PERMISSON_ERROR , e);
          }
          finally
          {
               if (hdsNodetRight != null)
                    hdsNodetRight.close();
               DBUtil.close(dbUtil);
          }
          
     }
}
