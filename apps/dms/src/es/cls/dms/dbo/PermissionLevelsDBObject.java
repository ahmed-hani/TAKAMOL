package es.cls.dms.dbo;

import java.sql.Types;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.core.tools.SqlTool;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.coreext.definitions.FilteredTableDesc;
import es.cls.dms.coreext.definitions.ViewList;
import es.cls.dms.coreext.definitions.ViewObject;
import es.cls.dms.coreext.definitions.ViewsFactory;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.hds.hdsNodeRight;
import es.cls.hds.hdsNodeRight.infoRightsNode;
import es.cls.hds.hdsObjectRight.infoRightsObject;
import es.cls.hds.hdsParams;

public class PermissionLevelsDBObject extends DMSObject
{
     public PermissionLevelsDBObject() throws Exception
     {
          super(TABLE.TABLENAME);
     }
     
     public PermissionLevelsDBObject(String Dkey) throws Exception
     {
          super(TABLE.TABLENAME , Dkey);
     }
     
     public static String defaultPermission = clsStaticData.getService(DMSService.DMS_SERVICE_NAME).getParamValue(ParameterNames.DEFAULT_DPERMISSION_ID);
     
     public class TABLE
     {
          public static final String TABLENAME           = "DMSHDS_PERMLVL";
          public static final String DKEY                = "DKEY";
          public static final String PERM_NAME           = "PERM_NAME";
          public static final String PERM_DESCRIPTION    = "PERM_DESCRIPTION";
          public static final String READ_RIGHT          = "READ_RIGHT";
          public static final String MOVE_RIGHT          = "MOVE_RIGHT";
          public static final String COPY_RIGHT          = "COPY_RIGHT";
          public static final String LINK_FOLDER_RIGHT   = "LINK_FOLDER_RIGHT";
          public static final String LINK_OBJECT_RIGHT   = "LINK_OBJECT_RIGHT";
          public static final String DELETE_RIGHT        = "DELETE_RIGHT";
          public static final String MANAGE_ACCESS_RIGHT = "MNGACCESS_RIGHT";
          public static final String WRITE_RIGHT         = "WRITE_RIGHT";
          public static final String HNR_RIGHT8          = "HNR_RIGHT8";
          public static final String HNR_RIGHT9          = "HNR_RIGHT9";
     }
     
     public static boolean[] getDefaultNodeDmsPermissionRights() throws Exception
     {
    	 defaultPermission = clsStaticData.getService(DMSService.DMS_SERVICE_NAME).getParamValue(ParameterNames.DEFAULT_DPERMISSION_ID);
          PermissionLevelsDBObject permLevels = new PermissionLevelsDBObject(defaultPermission);
          
          boolean deafultRights[] = new boolean[10];
          
          deafultRights[infoRightsNode._cstNumRead] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.READ_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumWrite] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.WRITE_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumLinkNode] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.LINK_FOLDER_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumLinkObject] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.LINK_OBJECT_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumMove] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.MOVE_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumCopy] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.COPY_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumDelete] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.DELETE_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumRights] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.MANAGE_ACCESS_RIGHT)) == 1);
          
          return deafultRights;
          
     }
     
     public static JSONObject getUserRoleNodeDmsPermissionRights(long nodeId, long deptId, long userId) throws Exception{
    	 JSONObject jRet = new JSONObject();
    	 boolean defaultRights[] = new boolean[10];
         hdsNodeRight objHdsNodeRight = null;
         DBUtil dbHds = null;
         long actorType = 1;
         try{
        	 dbHds = new DBUtil(DMSService.DBName);
             objHdsNodeRight = new hdsNodeRight(dbHds , new hdsParams(DMSService.DBName));
             if(objHdsNodeRight.existRight(nodeId, actorType, deptId) > 0) {
            	 defaultRights = new hdsNodeRight(dbHds, new hdsParams(DMSService.DBName)) .getRightActor(nodeId, actorType, deptId);
             }else {
            	 actorType = 0;
            	 if(objHdsNodeRight.existRight(nodeId, actorType, userId) > 0) {
            		 defaultRights = new hdsNodeRight(dbHds, new hdsParams(DMSService.DBName)) .getRightActor(nodeId, actorType, userId);
            	 }else {
                	 actorType = -1;
            	 }
             }
         }catch (Exception e){
              clsStaticData.tra.error(e.getMessage() , e);
         }finally{
              if (objHdsNodeRight != null){
                   objHdsNodeRight.close();
              }
              DBUtil.close(dbHds);
         }
         jRet.put("defaultRights", defaultRights);
         jRet.put("actorType", actorType);
         if(actorType == 0) {
             jRet.put("actorId", userId);
             jRet.put("actor", "USER_%%_"+userId);
         }else{
             jRet.put("actorId", deptId);
             jRet.put("actor", "ROLE_%%_"+deptId);
         }
         return jRet;
     }
     
     public static boolean[] getPermissionRightsNodeByName(String chosenPermissionLevelName) throws Exception
     {
          String permName = SqlTool.selectFirstColumnToString(DMSService.DBName , "SELECT " + TABLE.DKEY + " FROM " + TABLE.TABLENAME + " WHERE "
                    + TABLE.PERM_NAME + "='" + chosenPermissionLevelName + "'" , ",");
          
          PermissionLevelsDBObject permLevels = new PermissionLevelsDBObject(permName);
          
          boolean deafultRights[] = new boolean[10];
          
          deafultRights[infoRightsNode._cstNumRead] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.READ_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumWrite] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.WRITE_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumLinkNode] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.LINK_FOLDER_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumLinkObject] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.LINK_OBJECT_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumMove] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.MOVE_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumCopy] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.COPY_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumDelete] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.DELETE_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumRights] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.MANAGE_ACCESS_RIGHT)) == 1);
          
          return deafultRights;
     }
     
     public static boolean[] getPermissionNodeRightsById(String permissionLevel) throws Exception
     {
          PermissionLevelsDBObject permLevels = new PermissionLevelsDBObject(permissionLevel);
          
          boolean deafultRights[] = new boolean[10];
          
          deafultRights[infoRightsNode._cstNumRead] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.READ_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumWrite] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.WRITE_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumLinkNode] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.LINK_FOLDER_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumLinkObject] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.LINK_OBJECT_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumMove] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.MOVE_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumCopy] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.COPY_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumDelete] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.DELETE_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNumRights] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.MANAGE_ACCESS_RIGHT)) == 1);
          deafultRights[infoRightsNode._cstNum9] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.HNR_RIGHT8)) == 1);
          deafultRights[infoRightsNode._cstNum10] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.HNR_RIGHT9)) == 1);
          
          return deafultRights;
     }
     
     public static boolean[] getPermissionObjRightsById(String permissionLevel) throws Exception
     {
          PermissionLevelsDBObject permLevels = new PermissionLevelsDBObject(permissionLevel);
          
          boolean deafultRights[] = new boolean[10];
          
          deafultRights[infoRightsObject._cstNumRead] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.READ_RIGHT)) == 1);
          deafultRights[infoRightsObject._cstNumWrite] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.WRITE_RIGHT)) == 1);
          deafultRights[infoRightsObject._cstNumMove] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.MOVE_RIGHT)) == 1);
          deafultRights[infoRightsObject._cstNumCopy] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.COPY_RIGHT)) == 1);
          deafultRights[infoRightsObject._cstNumDelete] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.DELETE_RIGHT)) == 1);
          deafultRights[infoRightsObject._cstNumRights] = (Integer.valueOf((String) permLevels.getAttribute(TABLE.MANAGE_ACCESS_RIGHT)) == 1);
          
          return deafultRights;
     }
     
     
     public static int detectPermissionLevel(boolean[] arrayToDetect) throws DMSException
     {
          
          ViewsFactory<ViewObject> viewFactory = null;
          ArrayList<FilteredTableDesc> filteredList = null;
                    ArrayList<es.cls.core.db.DBUtil.Field> vFieldsWhere = null;
                    ConcurrentHashMap<String, TableDesc> dmsTablesMap  = null;
          try{

               dmsTablesMap = DmsStaticData.getInstance().getDmsTablesMap();
               filteredList = new ArrayList<FilteredTableDesc>();
                vFieldsWhere = new ArrayList<>();
               
               FilteredTableDesc dmsHdsPermLvls = new FilteredTableDesc( dmsTablesMap.get(TABLE.TABLENAME) , null);
               
               filteredList.add(dmsHdsPermLvls);
               
               vFieldsWhere.add(new Field(PermissionLevelsDBObject.TABLE.READ_RIGHT , boolToInt(arrayToDetect[infoRightsNode._cstNumRead]) , Types.VARCHAR));
               vFieldsWhere.add(new Field(PermissionLevelsDBObject.TABLE.MOVE_RIGHT , boolToInt(arrayToDetect[infoRightsNode._cstNumMove]) , Types.VARCHAR));
               vFieldsWhere.add(new Field(PermissionLevelsDBObject.TABLE.COPY_RIGHT , boolToInt(arrayToDetect[infoRightsNode._cstNumCopy]) , Types.VARCHAR));
               vFieldsWhere.add(new Field(PermissionLevelsDBObject.TABLE.LINK_FOLDER_RIGHT , boolToInt(arrayToDetect[infoRightsNode._cstNumLinkNode]) , Types.VARCHAR));
               vFieldsWhere.add(new Field(PermissionLevelsDBObject.TABLE.LINK_OBJECT_RIGHT , boolToInt(arrayToDetect[infoRightsNode._cstNumLinkObject]) , Types.VARCHAR));
               vFieldsWhere.add(new Field(PermissionLevelsDBObject.TABLE.DELETE_RIGHT , boolToInt(arrayToDetect[infoRightsNode._cstNumDelete]) , Types.VARCHAR));
               vFieldsWhere.add(new Field(PermissionLevelsDBObject.TABLE.MANAGE_ACCESS_RIGHT , boolToInt(arrayToDetect[infoRightsNode._cstNumRights]) , Types.VARCHAR));
               vFieldsWhere.add(new Field(PermissionLevelsDBObject.TABLE.WRITE_RIGHT , boolToInt(arrayToDetect[infoRightsNode._cstNumWrite]) , Types.VARCHAR));

               vFieldsWhere.add(new Field(PermissionLevelsDBObject.TABLE.HNR_RIGHT8 , boolToInt(arrayToDetect[infoRightsNode._cstNum9]) , Types.VARCHAR));
               vFieldsWhere.add(new Field(PermissionLevelsDBObject.TABLE.HNR_RIGHT9 , boolToInt(arrayToDetect[infoRightsNode._cstNum10]) , Types.VARCHAR));
          
               StringBuffer query = new StringBuffer(DmsQueries.SELECT_EXPRESSION);

               query.append(PermissionLevelsDBObject.TABLE.DKEY);
           
               query.append(DmsQueries.FROM_EXPRESSION);
               
               query.append(PermissionLevelsDBObject.TABLE.TABLENAME);

               query.append(DmsQueries.WHERE_EXPRESSION);
               
               query.append(PermissionLevelsDBObject.TABLE.READ_RIGHT);
               query.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               query.append(DmsQueries.AND_EXPRESSION);
               query.append(PermissionLevelsDBObject.TABLE.MOVE_RIGHT);
               query.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               query.append(DmsQueries.AND_EXPRESSION);
               query.append(PermissionLevelsDBObject.TABLE.COPY_RIGHT);
               query.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               query.append(DmsQueries.AND_EXPRESSION);
               query.append(PermissionLevelsDBObject.TABLE.LINK_FOLDER_RIGHT);
               query.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               query.append(DmsQueries.AND_EXPRESSION);
               query.append(PermissionLevelsDBObject.TABLE.LINK_OBJECT_RIGHT);
               query.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               query.append(DmsQueries.AND_EXPRESSION);
               query.append(PermissionLevelsDBObject.TABLE.DELETE_RIGHT); 
               query.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               query.append(DmsQueries.AND_EXPRESSION);
               query.append(PermissionLevelsDBObject.TABLE.MANAGE_ACCESS_RIGHT); 
               query.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               query.append(DmsQueries.AND_EXPRESSION);
               query.append(PermissionLevelsDBObject.TABLE.WRITE_RIGHT);
               query.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               query.append(DmsQueries.AND_EXPRESSION);
               query.append(PermissionLevelsDBObject.TABLE.HNR_RIGHT8);
               query.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               query.append(DmsQueries.AND_EXPRESSION);
               query.append(PermissionLevelsDBObject.TABLE.HNR_RIGHT9);
               query.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               

               
               viewFactory = new ViewsFactory<ViewObject>(ViewObject.class , DMSService.DBName);
               
               ViewList<ViewObject> permLevels = viewFactory.list(query.toString() , filteredList , vFieldsWhere, null);
               
               return Integer.valueOf((String)permLevels.get(0).getAttribute(PermissionLevelsDBObject.TABLE.DKEY));
               
               
               
          }catch(Exception e)
          {
               throw new DMSException(DMS_ERROR.PERMISSON_ERROR , e);
          }
     }
     
     private static int boolToInt(boolean bol)
     {
          if(bol)
               return 1;
          return 0;
          
     }
}
