package es.cls.dms.initializer;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import org.apache.chemistry.opencmis.commons.impl.json.JSONObject;
import org.jdom.Element;
import org.jdom.output.XMLOutputter;

import es.cls.core.clsStaticData;

import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.AppAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.coreext.definitions.DBObject;

import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.coreext.definitions.HdsTrVwExt;
import es.cls.dms.dbo.ContentTypeAttachDbObject;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.service.DMSService;

import es.cls.hds.hdsNodeRight;
import es.cls.hds.prf.prfMngProfileHDS;
import es.cls.hds.prf.prfProfileHDSAPI;
import es.cls.prf.prfMngProfile;
import es.cls.prf.prfProfileAPI;

public class DmsInitializer
{
     
     public boolean isDataBaseCreated(String dbNameString)
     {
          DBUtil dbUtil = null;
          try
          {
               dbUtil = new DBUtil(dbNameString);
               return true;
          }
          catch (SQLException e)
          {
               e.printStackTrace();
               return false;
               
          }
          finally
          {
               DBUtil.close(dbUtil);
          }
          
     }
     
     public boolean isAplicationCreated(String appName)
     {
          
          try
          {
               AppAPI appApi = new AppAPI(appName);
               if (appApi.isValid())
                    return true;
               return true;
          }
          catch (ESException e)
          {
               e.printStackTrace();
               return false;
          }
          
     }
     
     public boolean isViewsCreated(String dbNameString)
     {
          
          DBUtil dbUtil = null;
          try
          {
               dbUtil = new DBUtil(dbNameString);
               
               if (dbUtil.existDBTable("V_DMS_NODE_PERMISSIONS") && dbUtil.existDBTable("V_DMS_RECYCLEBIN_VIEW")
                         && dbUtil.existDBTable("DMSAUDITTRAILVIEW") && dbUtil.existDBTable("V_PERM_MENUS") && dbUtil.existDBTable("CSUSERROLEVIEW"))
               {
                    
                    return true;
               }
               return true;
          }
          catch (SQLException e)
          {
               e.printStackTrace();
               return false;
               
          }
          finally
          {
               DBUtil.close(dbUtil);
          }
          
     }
     
     public boolean isTablesSynchronized()
     {
          
          int tablesCount = SqlTool.selectOneInteger(clsStaticData.dPortalDBName ,
                    "select COUNT(*) AS DMSTABLES from CSTABLES where CSTABLES.DBNAME='DMS'");
          
          if (tablesCount == 32)
               return true;
          return false;
          
     }
     
     public boolean isMenusSynchronized()
     {
          
          int tablesCount = SqlTool.selectOneInteger(clsStaticData.dPortalDBName ,
                    "select COUNT(*) AS DMSMenus from CSMENU where CSMENU.APPLIC='DMS'");
          
          if (tablesCount == 102)
               return true;
          return false;
          
     }
     
     public JSONObject DefaultData(String dbNameString)
     {
          JSONObject defaultDataReturn = null;
          Map<String, String> paramMap = null;
          try
          {
               defaultDataReturn = new JSONObject();
               
               boolean retVal = true;
               
               try
               {
                    
                    String dmsDefaultPRF = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , ParameterNames.DEFAULT_PROFILE , "");
                    prfProfileHDSAPI hdsPrf = new prfProfileHDSAPI("hds" , dmsDefaultPRF);
                    
                    defaultDataReturn.put("DefaPRF" , hdsPrf.getProfile().profile().getProfileCode());
                    
               }
               catch (Exception e)
               {
                    e.printStackTrace();
                    // defaultDataReturn.put("DefaPRF", e.getMessage());
                    defaultDataReturn.put("DefaPRF" , false);
                    retVal = false;
               }
               
               try
               {
                    String dmsDefaultCTT = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , ParameterNames.NODE_DEFAULT_CONTENT_TYPE , "");
                    DmsContentTypeObject ctObjec = new DmsContentTypeObject(dmsDefaultCTT);
                    
                    defaultDataReturn.put("DefaCTT" , ctObjec.getDkey() + " - " + ctObjec.getName());
                    
               }
               catch (Exception e)
               {
                    e.printStackTrace();
                    defaultDataReturn.put("DefaCTT" , false);
                    // defaultDataReturn.put("DefaCTT", e.getMessage());
                    retVal = false;
               }
               
               try
               {
                    
                    String hdNodeId = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , ParameterNames.DMS_ROOT_FOLDER , "");
                    paramMap = new HashMap<String, String>();
                    paramMap = SqlTool.selectOneRecordToMap(clsStaticData.dPortalDBName , "SELECT CONTENT FROM CSPARAMS WHERE PARAMSEQ = 'hdNodeId'" ,
                              paramMap);
                    if (hdNodeId.isEmpty())
                    {
                         
                         if (paramMap.isEmpty())
                         {
                              defaultDataReturn.put("hdNode" , false);
                              // defaultDataReturn.put("hdNode", "NO Default HDS
                              // NODE");
                              retVal = false;
                         }
                         else
                         {
                              defaultDataReturn.put("hdNode" , paramMap.get("CONTENT"));
                         }
                    }
                    else
                    {
                         defaultDataReturn.put("hdNode" , hdNodeId);
                    }
                    
               }
               catch (Exception e)
               {
                    e.printStackTrace();
                    // defaultDataReturn.put("hdNode", e.getMessage());
                    defaultDataReturn.put("hdNode" , false);
                    retVal = false;
               }
               
               try
               {
                    
                    String RecycleBinNodeID = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , "RecycleBinNode" , "");
                    paramMap = new HashMap<String, String>();
                    paramMap = SqlTool.selectOneRecordToMap(clsStaticData.dPortalDBName ,
                              "SELECT CONTENT FROM CSPARAMS WHERE PARAMSEQ = 'RecycleBinNode'" , paramMap);
                    if (RecycleBinNodeID.isEmpty())
                    {
                         
                         if (paramMap.isEmpty())
                         {
                              defaultDataReturn.put("RecycleBinNode" , false);
                              // defaultDataReturn.put("hdNode", "NO Default HDS
                              // NODE");
                              retVal = false;
                         }
                         else
                         {
                              defaultDataReturn.put("RecycleBinNode" , paramMap.get("CONTENT"));
                         }
                    }
                    else
                    {
                         defaultDataReturn.put("RecycleBinNode" , RecycleBinNodeID);
                    }
                    
               }
               catch (Exception e)
               {
                    e.printStackTrace();
                    defaultDataReturn.put("RecycleBinNode" , false);
                    // defaultDataReturn.put("RecycleBinNode", e.getMessage());
                    retVal = false;
               }
               
               defaultDataReturn.put("MainState" , retVal);
               return defaultDataReturn;
               
          }
          catch (Exception e)
          {
               e.printStackTrace();
               
               return defaultDataReturn;
          }
          finally
          {
               
          }
     }
     
     public void createElement(String Elment)
     {
          
          HdsTrVwExt hdsTrVw = null;
          try
          {
               hdsTrVw = new HdsTrVwExt(CurrentESSession.getUserCode() , DMSService.DBName);
               switch (Elment) {
                    case "prf":
                         
                         String dmsDefaultPRF = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , ParameterNames.DEFAULT_PROFILE , "");
                         
                         prfMngProfile prfMng = new prfMngProfile();
                         prfMngProfileHDS prfMngHDS = new prfMngProfileHDS("hds");
                         
                         prfProfileAPI prf = prfMng.createProfile(dmsDefaultPRF , dmsDefaultPRF , DMSService.DBName ,
                                   ContentTypeAttachDbObject.TABLE.TABLE_NAME);
                         prfMngHDS.createProfileService(prf.profile().getProfileCode() , prf.profile().getProfileDBTable());
                         
                         break;
                    case "ctt":
                         
                         String DeafultDMSTableName = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , "nodeDefaultContentTypeTABLE" ,
                                   "");
                         DmsContentTypeObject ctt = new DmsContentTypeObject();
                         prfProfileAPI DMSDFLTPRF = new prfProfileAPI(
                                   clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , ParameterNames.DEFAULT_PROFILE , ""));
                         ctt.setHDSProfile(DMSDFLTPRF.profile().getProfileCode());
                         ctt.setTABLE_ID(DmsStaticData.getInstance().getDmsTablesMap().get(DeafultDMSTableName).getTableKey());
                         ctt.setNAME("Deafult Content Type ");
                         ctt.save();
                         break;
                    
                    case "defNode":
                         
                         String hdNodeId = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , ParameterNames.DMS_ROOT_FOLDER , "");
                         Map<String, String> paramMap = new HashMap<String, String>();
                         paramMap = SqlTool.selectOneRecordToMap(clsStaticData.dPortalDBName , "SELECT * FROM CSPARAMS WHERE PARAMSEQ = 'hdNodeId'" ,
                                   paramMap);
                         DBObject paramObject = null;
                         if (hdNodeId.isEmpty())
                         {
                              if (paramMap.isEmpty())
                              {
                                   
                                   Element NewNode = hdsTrVw.addNode(1 , "DMS" , hdsNodeRight.getFullRight() , 0 , -1 , -1,"DMS");
                                   new XMLOutputter().output(NewNode , System.out);
                                   if (NewNode.getName().equals("Node"))
                                   {
                                        paramObject = new DBObject(clsStaticData.dPortalDBName , "CSPARAMS" , null , false);
                                        
                                        paramObject.setAttribute("USERCODE" , "all");
                                        paramObject.setAttribute("PARAMCODE" , "PARAM");
                                        paramObject.setAttribute("PARAMSEQ" , "hdNodeId");
                                        paramObject.setAttribute("CONTENT" , NewNode.getAttributeValue("Id"));
                                        
                                        paramObject.save();
                                   }
                                   else
                                   {
                                        
                                   }
                                   
                              }
                              else
                              {
                                   
                                   /*
                                    * paramObject = new DBObject(clsStaticData.dPortalDBName, "CSPARAMS", paramMap.get("DKEY"), false); paramObject.setAttribute("USERCODE", "all"); paramObject.setAttribute("PARAMCODE", "PARAM"); paramObject.setAttribute("PARAMSEQ", "RecycleBinNode"); paramObject.setAttribute("CONTENT", "");
                                    * 
                                    * paramObject.save();
                                    */
                                   
                              }
                              
                         }
                         else
                         {
                              
                         }
                         break;
                    
                    case "defRNode":
                         String RecycleBinNodeID = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , "RecycleBinNode" , "");
                         paramMap = new HashMap<String, String>();
                         DBObject paramRecycleObject = null;
                         paramMap = SqlTool.selectOneRecordToMap(clsStaticData.dPortalDBName ,
                                   "SELECT * FROM CSPARAMS WHERE PARAMSEQ = 'RecycleBinNode'" , paramMap);
                         if (RecycleBinNodeID.isEmpty())
                         {
                              if (paramMap.isEmpty())
                              {
                                   
                                   Element NewNode = hdsTrVw.addNode(1 , "DMS" , hdsNodeRight.getFullRight() , 0 , -1 , -1,"DMS");
                                   if (NewNode.getName().equals("Node"))
                                   {
                                        paramRecycleObject = new DBObject(clsStaticData.dPortalDBName , "CSPARAMS" , null , false);
                                        
                                        paramRecycleObject.setAttribute("USERCODE" , "all");
                                        paramRecycleObject.setAttribute("PARAMCODE" , "PARAM");
                                        paramRecycleObject.setAttribute("PARAMSEQ" , "RecycleBinNode");
                                        paramRecycleObject.setAttribute("CONTENT" , NewNode.getAttributeValue("Id"));
                                        
                                        paramRecycleObject.save();
                                   }
                                   else
                                   {
                                        
                                   }
                              }
                              else
                              {
                                   /*
                                    * paramRecycleObject = new DBObject(clsStaticData.dPortalDBName, "CSPARAMS", paramMap.get("DKEY"), false); paramRecycleObject.setAttribute("USERCODE", "all"); paramRecycleObject.setAttribute("PARAMCODE", "PARAM"); paramRecycleObject.setAttribute("PARAMSEQ", "RecycleBinNode"); paramRecycleObject.setAttribute("CONTENT", "");
                                    * 
                                    * paramRecycleObject.save();
                                    */
                                   
                              }
                              
                         }
                         else
                         {
                              
                         }
                         break;
                    
               }
          }
          catch (
          
          Exception e)
          {
               // TODO Auto-generated catch block
               e.printStackTrace();
          }
          finally
          {
               if (hdsTrVw != null)
                    hdsTrVw.close();
          }
          
     }
}
