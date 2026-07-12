package es.cls;

import java.sql.Types;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Vector;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.XML;

import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.MiscTool;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.dbo.HdsNodeRightDBObject;
import es.cls.dms.service.DMSService;
import es.cls.hds.hdsNodeRight;
import es.cls.hds.hdsTools;

public class DmsPermissionHelper implements DmsQueries
{
     public final static String PERMISSION_LEVEL_TABLE = "DMSHDS_PERMLVL";
     public final static String V_PERM_MENUS           = "V_PERM_MENUS";
     
     public class TABLE_PERMISSION_MENUS
     {
          public final static String TABLE            = "PERMISSION_MENUS";
          public final static String DKEY             = "DKEY";
          public final static String PERMISSION_LEVEL = "PERMISSION_LEVEL";
          public final static String MENU             = "MENU";
     }
     
     public class TABLE_V_PERM_MENUS
     {
          
          public final static String TABLENAME        = "V_PERM_MENUS";
          public final static String DKEY             = "DKEY";
          public final static String CHECKI           = "CHECKI";
          public final static String TITLE            = "TITLE";
          public final static String NAME             = "NAME";
          public final static String PERMISSION_LEVEL = "PERMISSION_LEVEL";
          
     }
     
     public class TABLE_PERMISSION_LEVEL
     {
          public final static String DKEY                = "DKEY";
          public final static String PERM_NAME           = "PERM_NAME";
          public final static String PERM_DESCRIPTION    = "PERM_DESCRIPTION";
          public final static String READ_RIGHT          = "READ_RIGHT";
          public final static String MOVE_RIGHT          = "MOVE_RIGHT";
          public final static String COPY_RIGHT          = "COPY_RIGHT";
          public final static String LINK_FOLDER_RIGHT   = "LINK_FOLDER_RIGHT";
          public final static String LINK_OBJECT_RIGHT   = "LINK_OBJECT_RIGHT";
          public final static String DELETE_RIGHT        = "DELETE_RIGHT";
          public final static String MANAGE_ACCESS_RIGHT = "MNGACCESS_RIGHT";
          public final static String WRITE_RIGHT         = "WRITE_RIGHT";
          public final static String HNR_RIGHT8          = "HNR_RIGHT8";
          public final static String HNR_RIGHT9          = "HNR_RIGHT9";
     }
     
     public final static String EDIT_ICON = "EDIT_ICON";
     
     public JSONObject getPermissionLevels(clsParams params)
     {
          
          String totalNumberOfRecords = StringUtils.EMPTY;
          JSONObject dataItem = null;
          JSONObject aaDataObject = null;
          JSONObject aRecord = null;
          JSONArray records = new JSONArray();
          String fieldsString = StringUtils.EMPTY;
          Vector<String> fields = null;
          
          try
          {
               
               TableDesc tdesc = new TableDesc(DMSService.DBName , PERMISSION_LEVEL_TABLE);
               fieldsString = tdesc.getAllFields();
               fields = MiscTool.stringToVector(fieldsString , ", ");
               
               // get Pemission XML (GetRecords)
               String xmlData = DMSGetData.getTableXMLData(PERMISSION_LEVEL_TABLE , "" , params , null , false , null);
               
               JSONObject xmlJson = XML.toJSONObject(xmlData.trim());
               
               totalNumberOfRecords = xmlJson.getJSONObject(PERMISSION_LEVEL_TABLE).get("RecordCount").toString();
               
               int nbRecords = Integer.valueOf(xmlJson.getJSONObject(PERMISSION_LEVEL_TABLE).get("NumberOfRecords").toString());
               
               if (nbRecords > 1)
               {
                    records = xmlJson.getJSONObject(PERMISSION_LEVEL_TABLE).getJSONArray("record");
               }
               else if (nbRecords == 1)
               {
                    records.put(xmlJson.getJSONObject(PERMISSION_LEVEL_TABLE).getJSONObject("record"));
               }
               aaDataObject = new JSONObject();
               
               if (nbRecords > 0)
               {
                    for (int j = 0; j < records.length(); j++)
                    {
                         aRecord = records.getJSONObject(j);
                         dataItem = new JSONObject();
                         for (String field : fields)
                         {
                              if (aRecord.has(field))
                                   dataItem.put(field , aRecord.getJSONObject(field).getString("content"));
                         }
                         
                         if (aRecord.has(TABLE_PERMISSION_LEVEL.DKEY))
                              dataItem.put(EDIT_ICON , aRecord.getJSONObject(TABLE_PERMISSION_LEVEL.DKEY).getString("content"));
                         
                         aaDataObject.append("aaData" , dataItem);
                    }
               }
               
               if (nbRecords == 0)
               {
                    
                    aaDataObject.put("aaData" , new JSONObject());
                    
               }
               aaDataObject.put("iTotalRecords" , nbRecords);
               aaDataObject.put("iTotalDisplayRecords" , totalNumberOfRecords);
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage());
          }
          finally
          {
               
          }
          
          return aaDataObject;
          
     }
     
     public JSONObject getPermissionMenues(clsParams params, String permissionId)
     {
          String totalNumberOfRecords = StringUtils.EMPTY;
          JSONObject dataItem = null;
          JSONObject aaDataObject = null;
          JSONObject aRecord = null;
          JSONArray records = new JSONArray();
          String fieldsString = StringUtils.EMPTY;
          String lang = CurrentESSession.getPreferedUserLanguage();
          Vector<String> fields = null;
          
          try
          {
               
               TableDesc tdesc = new TableDesc(DMSService.DBName , V_PERM_MENUS);
               fieldsString = tdesc.getAllFields();
               fields = MiscTool.stringToVector(fieldsString , ", ");
               
               // get Pemission XML (GetRecords)
               String xmlData = DMSGetData.getTableXMLData(V_PERM_MENUS , TABLE_V_PERM_MENUS.PERMISSION_LEVEL + EQUAL_EXPRESSION + permissionId ,
                         params , null , false , null);
               
               JSONObject xmlJson = XML.toJSONObject(xmlData.trim());
               
               totalNumberOfRecords = xmlJson.getJSONObject(V_PERM_MENUS).get("RecordCount").toString();
               
               int nbRecords = Integer.valueOf(xmlJson.getJSONObject(V_PERM_MENUS).get("NumberOfRecords").toString());
               
               if (nbRecords > 1)
               {
                    records = xmlJson.getJSONObject(V_PERM_MENUS).getJSONArray("record");
               }
               else if (nbRecords == 1)
               {
                    records.put(xmlJson.getJSONObject(V_PERM_MENUS).getJSONObject("record"));
               }
               aaDataObject = new JSONObject();
               
               if (nbRecords > 0)
               {
                    for (int j = 0; j < records.length(); j++)
                    {
                         aRecord = records.getJSONObject(j);
                         dataItem = new JSONObject();
                         for (String field : fields)
                         {
                              if (aRecord.has(field))
                                   if (aRecord.getJSONObject(field).has("content"))
                                        dataItem.put(field , clsStaticData.transKeyWord(aRecord.getJSONObject(field).getString("content") , lang));
                         }
                         
                         aaDataObject.append("aaData" , dataItem);
                    }
               }
               
               if (nbRecords == 0)
               {
                    
                    aaDataObject.put("aaData" , new JSONObject());
                    
               }
               aaDataObject.put("iTotalRecords" , nbRecords);
               aaDataObject.put("iTotalDisplayRecords" , totalNumberOfRecords);
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage());
          }
          finally
          {
               
          }
          
          return aaDataObject;
     }
     
     public boolean savePermission(String permissionId, String deleteMenus, String insertMenus)
     {
          
          DBUtil dbUtil = null;
          JSONArray insertArray = null;
          JSONArray deleteArray = null;
          StringBuffer deleteQuery = null;
          StringBuffer insertQuery = null;
          
          try
          {
               deleteQuery = new StringBuffer(DELETE_EXPRESSION + FROM_EXPRESSION);
               
               deleteArray = new JSONArray(deleteMenus);
               insertArray = new JSONArray(insertMenus);
               
               deleteQuery.append(TABLE_PERMISSION_MENUS.TABLE);
               
               deleteQuery.append(WHERE_EXPRESSION);
               deleteQuery.append(TABLE_PERMISSION_MENUS.PERMISSION_LEVEL);
               deleteQuery.append(EQUAL_EXPRESSION);
               deleteQuery.append(permissionId);
               deleteQuery.append(AND_EXPRESSION);
               deleteQuery.append(TABLE_PERMISSION_MENUS.MENU);
               deleteQuery.append(IN_EXPRESSION);
               
               dbUtil = new DBUtil(DMSService.DBName);
               
               deleteQuery.append("( ");
               for (int i = 0; i < deleteArray.length(); i++)
               {
                    deleteQuery.append(deleteArray.getString(i));
                    deleteQuery.append(",");
               }
               
               deleteQuery.replace(deleteQuery.length() - 1 , deleteQuery.length() , " )");
               
               insertQuery = new StringBuffer(INSERT_INTO_EXPRESSON + TABLE_PERMISSION_MENUS.TABLE);
               
               insertQuery.append("(");
               insertQuery.append(TABLE_PERMISSION_MENUS.PERMISSION_LEVEL + "," + TABLE_PERMISSION_MENUS.MENU);
               insertQuery.append(")");
               
               insertQuery.append(MessageFormat.format(GENERAL_SELECT , "'" + permissionId + "'," + TABLE_V_PERM_MENUS.DKEY));
               insertQuery.append(V_PERM_MENUS);
               insertQuery.append(WHERE_EXPRESSION);
               insertQuery.append(TABLE_V_PERM_MENUS.DKEY);
               insertQuery.append(IN_EXPRESSION);
               insertQuery.append("( ");
               
               for (int i = 0; i < insertArray.length(); i++)
               {
                    
                    insertQuery.append(insertArray.getString(i));
                    insertQuery.append(",");
               }
               insertQuery.replace(insertQuery.length() - 1 , insertQuery.length() , " )");
               
               if (insertArray.length() > 0)
                    dbUtil.execInsert(insertQuery.toString());
               if (deleteArray.length() > 0)
                    dbUtil.executeUpdate(deleteQuery.toString());
               return true;
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage());
               return false;
          }
          finally
          {
               dbUtil.close();
          }
          
     }
     
     public void copyNodeRights(String fromNode, String toNode) throws Exception
     {
          DBUtil dbHds = null;
          hdsNodeRight hdsNodeRights = null;
          try
          {
               
               dbHds = new DBUtil(DMSService.DBName);
               hdsNodeRights = new hdsNodeRight(dbHds , null);
               
               ArrayList<Field> hdsNodeRightsWhere = new ArrayList<>();
               ObjectsFactory<HdsNodeRightDBObject> hdsNodeRightsObjectsFact = new ObjectsFactory<HdsNodeRightDBObject>(HdsNodeRightDBObject.class ,
                         DMSService.DBName , hdsTools.T_HDSNODERIGHT.TableName);
               
               hdsNodeRightsWhere.add(new Field(hdsTools.T_HDSNODERIGHT.NODEID , fromNode , Types.VARCHAR));
               
               ObjectList<HdsNodeRightDBObject> nodeRightObjects = hdsNodeRightsObjectsFact.list(null , hdsNodeRightsWhere,null);
               
               for (HdsNodeRightDBObject nodeRight : nodeRightObjects)
               
               {
;                    String sActor = "";
                    if (Long.valueOf((String) nodeRight.getAttribute(hdsTools.T_HDSNODERIGHT.ACTORTYPE)) == hdsTools.ActorRight.lActorUser)
                    {
                         sActor = hdsTools.getUserName(Long.valueOf(nodeRight.getAttribute(hdsTools.T_HDSNODERIGHT.ACTORID).toString()));
                    }
                    else if (Long.valueOf((String) nodeRight.getAttribute(hdsTools.T_HDSNODERIGHT.ACTORTYPE)) == hdsTools.ActorRight.lActorRole)
                    {
                         sActor = hdsTools.getRoleName(Long.valueOf(nodeRight.getAttribute(hdsTools.T_HDSNODERIGHT.ACTORID).toString()));
                    }
                    
                    hdsNodeRights.setRights(Long.valueOf(toNode) , 
                              Long.valueOf((String)nodeRight.getAttribute(hdsTools.T_HDSNODERIGHT.ACTORTYPE) )
                              ,sActor, 
                              ((String)nodeRight.getAttribute(hdsTools.T_HDSNODERIGHT._0_READ)).equals("1") ,
                              ((String)nodeRight.getAttribute(hdsTools.T_HDSNODERIGHT._1_WRITE)).equals("1") , 
                              ((String)nodeRight.getAttribute(hdsTools.T_HDSNODERIGHT._2_LKNODE)).equals("1") ,
                              ((String)nodeRight.getAttribute(hdsTools.T_HDSNODERIGHT._3_LKOBJ)) .equals("1"),
                              ((String)nodeRight.getAttribute(hdsTools.T_HDSNODERIGHT._4_MOVE)).equals("1") ,
                              ((String) nodeRight.getAttribute(hdsTools.T_HDSNODERIGHT._5_COPY)).equals("1") , 
                              ((String)nodeRight.getAttribute(hdsTools.T_HDSNODERIGHT._6_DEL)).equals("1") , 
                              ((String)nodeRight.getAttribute(hdsTools.T_HDSNODERIGHT._7_MNGRIGHTS)).equals("1"));
               }
               
          }
          catch (Exception e)
          {
               throw e;
          }
          finally
          {
               if (hdsNodeRights != null)
                    hdsNodeRights.close();
               DBUtil.close(dbHds);
          }
          
     }
     
}
