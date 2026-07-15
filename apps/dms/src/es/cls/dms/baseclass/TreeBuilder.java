package es.cls.dms.baseclass;

import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.session.CurrentESSession;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.dbo.ContentTypeAttachDbObject;
import es.cls.dms.dbo.ContentTypeDBObject;
import es.cls.dms.dbo.DmsAttachmentDBObject;
import es.cls.dms.dbo.DmsFolderContentTypeViewObject;
import es.cls.dms.dbo.DmsGridViewsDBObject;
import es.cls.dms.dbo.NodePropertiesDBObject;
import es.cls.dms.dbo.mappings.ContentType;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.hds.HdsTrVw;
import es.cls.hds.hdsTools;

public class TreeBuilder
{
     
     private static final String DBName = "DMS";
     
     public TreeBuilder()
     {
     }
     
     public String performTask(String nodeId, String strSkeleton) {
    	 return performTask(nodeId, strSkeleton, 0, "");
     }
     
     public String performTask(String nodeId, String strSkeleton, int start, String searchText)
     {
          JSONArray childrenArray = new JSONArray();
          HdsTrVw hdsTreeView;
          Element eltRoot;
          String sUserCode;
          eltRoot = null;
          hdsTreeView = null;
          DmsContentTypeManager dmsCtMngr;
          DMSBaseClass dmsBaseClass = new DMSBaseClass();
          try
          {
               sUserCode = CurrentESSession.getUserCode();
               String defaultView = DmsGridViewsDBObject.getDefaultView().getID();
               dmsCtMngr = new DmsContentTypeManager();
               hdsTreeView = new HdsTrVw(sUserCode , DBName);
               hdsTreeView.setObjMode(false);
               int iFirst = start;
               int iCount = 20;
               boolean bNode = true;
               boolean bObj = false;
               int iModePg = 0;
               
               if (!nodeId.equals("1")) {
            	   Vector<DBUtil.Field> vSearchWhere = new Vector<DBUtil.Field>();
            	   Vector<DBUtil.Field> vFieldWhere = new Vector<DBUtil.Field>();
            	   if(!searchText.equals("")) {
                	   vSearchWhere.add(new DBUtil.Field(hdsTools.T_HDSNODE.TableName + "." + hdsTools.T_HDSNODE.NAME, searchText, java.sql.Types.VARCHAR));
                	   vSearchWhere.add(new DBUtil.Field("HDSNODE.NAME_AR", searchText, java.sql.Types.VARCHAR));
                	   vFieldWhere.add(new DBUtil.Field(hdsTools.T_HDSNODE.TableName + "." + hdsTools.T_HDSNODE.NAME, searchText, java.sql.Types.VARCHAR));
                	   vFieldWhere.add(new DBUtil.Field("HDSNODE.NAME_AR", searchText, java.sql.Types.VARCHAR));
            	   }
                   eltRoot = hdsTreeView.getLevelNodePage(Integer.parseInt(nodeId) , iFirst , iCount , bNode , bObj , iModePg, vFieldWhere, vSearchWhere);
//                   eltRoot = hdsTreeView.getLevelsNode(Integer.parseInt(nodeId) , 1 , 1 , v);
               }
               else
               {
                    if (strSkeleton.equals("2"))
                         eltRoot = hdsTreeView.getOneLevelNode(dmsBaseClass.dmsPatternRootId);
                    else
                         eltRoot = hdsTreeView.getOneLevelNode(dmsBaseClass.hdsDefaultRootId);
               }
               
               
               
               
               if (eltRoot != null)
               {
                    // JSON
                    JSONObject state = new JSONObject();
                    JSONObject stateChild = new JSONObject();
                    JSONObject childrenObject = new JSONObject();
                    JSONObject childrenObjectP = new JSONObject();
                    childrenArray = new JSONArray();
                    JSONArray childrenArray1 = new JSONArray();
                    
                    state.put("opened" , true);
                    state.put("disabled" , false);
                    state.put("selected" , false);
                    
                    stateChild.put("opened" , false);
                    stateChild.put("disabled" , false);
                    stateChild.put("selected" , false);
                    
                    List<Element> nodes = eltRoot.getChildren();
                    List<Element> nodesDeleted = new ArrayList<Element>();
                    
                    if (!nodesDeleted.isEmpty())
                    {
                         nodes.removeAll(nodesDeleted);
                    }
                    
                    for (Element e : nodes)
                    {
                         if (!e.getName().equals("Node"))
                         {
                              break;
                         }
                         NodePropertiesDBObject nodeProperties = null;
                         if (!e.getAttributeValue("Id").isEmpty())
                         {
                              ArrayList<Field> vFieldsWhereNodeId = new ArrayList<>();
                              vFieldsWhereNodeId.add(new Field(NodePropertiesDBObject.TABLE.NODEID , e.getAttributeValue("Id") , Types.VARCHAR));
                              nodeProperties = new ObjectsFactory<NodePropertiesDBObject>(NodePropertiesDBObject.class , DBName ,
                                        NodePropertiesDBObject.TABLE.TABLE_NAME).GetObject(vFieldsWhereNodeId,null);
                              
                              System.out.println(nodeProperties.toString());
                              
//                              if (nodeProperties.getID() == null)
//                              {
//                                   new DMSCabinetProp().setNodeProperties(e.getAttributeValue("Id") , "NoVersionning" , "Yes" , "No" , null , "1" ,
//                                             "Folder" , nodeId);
//                              }
                              
                         }
                         
                         if (e.getAttributeValue("Skeleton").equals(strSkeleton))
                         {
                              childrenObjectP = new JSONObject();
                              childrenObjectP.put("id" , e.getAttributeValue("Id"));
                              childrenObjectP.put("text" , e.getAttributeValue("Label"));
                              childrenObjectP.put("fatherId" , e.getParentElement().getAttributeValue("Id"));
                              childrenObjectP.put("iscontent" , nodeProperties.getISCONTENT());
                              String nodeDefaultView = "";
                              DmsGridViewsDBObject viewObject;
                              if((viewObject =DmsGridViewsDBObject.getDefaultViewByNode(e.getAttributeValue("Id"), "admin")) == null)
                              {
                            	  nodeDefaultView = defaultView;
                              }
                              else
                              {
                            	  nodeDefaultView = viewObject.getID();
                              }
                              childrenObjectP.put("defaultView" , nodeDefaultView);   
                              
                              if ("0".equals(nodeProperties.getISCONTENT()))
                              {
                            	  childrenObjectP.put("icon" , "ClosedMainFolder");
                              }
                              
                              if ("1".equals(nodeProperties.getISADOCUMENT()))
                              {
                            	  childrenObjectP.put("type" , "D");
                                   if (e.getAttributeValue("Skeleton").equals("1") && nodeId.equals("1"))
                                   {
                                        childrenObjectP.put("icon" , "ClosedMainFolder");
                                   }
                                   else
                                   {
                                        childrenObjectP.put("icon" , "OpenedSubFolder");
                                   }
                              }
                              else
                              {
                            	  childrenObjectP.put("type" , "R");
                                   if (e.getAttributeValue("Skeleton").equals("1") && nodeId.equals("1"))
                                   {
                                        childrenObjectP.put("icon" , "ClosedMainRecordFolder");
                                   }
                                   else
                                   {
                                        childrenObjectP.put("icon" , "OpenedSubRecordFolder");
                                   }
                              }
                              
                              // get the tableName based on the nodeId
                              // JSONObject tableNameJO =
                              // DMSFolderObjects.getTableNameForNode(e.getAttributeValue("Id"));
                              /*
                               * DefaultFolderCTDbObject contentTypeObject = new DmsContentTypeManager().getContentTypesFolder( e.getAttributeValue("Id")); String contentTypeFolder = contentTypeObject.getAttribute(DefaultFolderCTDbObject.HDS_CT_TABLE.CONTENT_TYPE).toString(); String recordKey= contentTypeObject.getAttribute(DefaultFolderCTDbObject.HDS_CT_TABLE.RECORD_KEY).toString();
                               * 
                               * DmsContentTypeObject contentTypeFolderObject=new DmsContentTypeObject(contentTypeFolder);
                               */
                              
                              DmsFolderContentTypeViewObject folderContentTypeVO;
                              
                              try{

                                   folderContentTypeVO = dmsCtMngr.getFolderContentTypeOfNode(e.getAttributeValue("Id"));
                                   
                              }catch(DMSException dmse)
                              {
                                   if(dmse.getEnumError() == DMS_ERROR.GetContenTypeOfNode_Error)
                                        continue;
                                   else
                                        throw dmse;
                              }
                              
                              childrenObjectP.put("contentTypeFolderName" , folderContentTypeVO.getName());
                              childrenObjectP.put("contentTypeFolder" , folderContentTypeVO.getContentType());
                              childrenObjectP.put("recordKey" , folderContentTypeVO.getRecord_Key());
                              
                              childrenObjectP.put("folderType" , nodeProperties.getISADOCUMENT());
                              childrenObjectP.put("relatedColumn" , nodeProperties.getRelatedColumn());
 
                              childrenObjectP.put("tableName" , hdsTools.T_HDSDATALST.TableName);
                              childrenObjectP.put("tableParams" , hdsTools.T_HDSDATALST.TableName);                              
                              childrenObjectP.put("state" , stateChild);
                              childrenObjectP.put("children" , true);
                              childrenObjectP.put("data" , "");
                              childrenObjectP.put("menus" , "");
                              childrenObjectP.put("canberenamed" , true);
                              childrenObjectP.put("hasuniquepermission" , true);
                              childrenArray.put(childrenObjectP);
                         }
                    }
                    
                    if (nodeId.equals("1"))
                    {
                         childrenArray1 = childrenArray;
                         childrenArray = new JSONArray();
                         childrenObject = new JSONObject();
                         childrenObject.put("id" , 1);
                         if (strSkeleton.equals("1"))
                         {
                              childrenObject.put("icon" , "CabinetFolder");
                              childrenObject.put("text" , clsStaticData.transKeyWord("DMS" , CurrentESSession.getPreferedUserLanguage()));
                         }
                         else
                         {
                              childrenObject.put("icon" , "ClosedSubFolder");
                              childrenObject.put("text" , clsStaticData.transKeyWord("Patterns" , CurrentESSession.getPreferedUserLanguage()));
                         }
                         childrenObject.put("state" , state);
                         childrenObject.put("children" , childrenArray1);
                         childrenObject.put("canberenamed" , false);
                         childrenObject.put("hasuniquepermission" , false);
                         childrenArray.put(childrenObject);
                         
                    }
                    
                    if(!nodeId.equals("1")) {
                    	if(Integer.parseInt(eltRoot.getAttribute("Next").getValue()) < (Integer.parseInt(eltRoot.getAttribute("TotalChildren").getValue()) -1)) {
//                        	eltRoot.getAttribute("FirstArg");
//                            eltRoot.getAttribute("CountArg");
//                            eltRoot.getAttribute("TotalChildren");
//                            eltRoot.getAttribute("Next");
                    		JSONObject nodeData = new JSONObject();
                    		nodeData.put("Next", eltRoot.getAttribute("Next").getValue());
                    		nodeData.put("LoadMore", true);
                        	childrenObjectP = new JSONObject();
                            childrenObjectP.put("id" , nodeId + "_0");
                            childrenObjectP.put("text" , "...");
                            childrenObjectP.put("fatherId" , nodeId);
                            childrenObjectP.put("iscontent" , false);
                            childrenObjectP.put("state" , stateChild);
                            childrenObjectP.put("children" , false);
                            childrenObjectP.put("data" , nodeData);
                            childrenObjectP.put("menus" , "");
                            childrenArray.put(childrenObjectP);
                    	}
                    }
               }
               
          }
          catch (Exception e)
          {
               e.printStackTrace();
          }
          finally
          {
               if (hdsTreeView != null)
                    hdsTreeView.close();
          }
          return childrenArray.toString();
     }
     
     public JSONObject getPatternList(String UserCode, String folderId) throws Exception
     {
          HdsTrVw hdsTreeView = null;
          DMSBaseClass dmsBaseClass = new DMSBaseClass();
          NodePropertiesDBObject nodeParentProperties = null;
          NodePropertiesDBObject nodeChildProperties = null;
          try
          {
               
               nodeParentProperties = new DMSFolderObjects(DMSService.DBName).getNodeProperties(folderId);
               
               hdsTreeView = new HdsTrVw(UserCode , DBName);
               Element eltRoot = hdsTreeView.getOneLevelNode(dmsBaseClass.dmsPatternRootId);
               List<Element> nodes = eltRoot.getChildren();
               JSONObject childrenObjectP = new JSONObject();
               JSONArray childrenArray = new JSONArray();
               
               for (Element e : nodes)
               {
                    if (!e.getName().equals("Node"))
                    {
                         break;
                    }
                    if (e.getAttributeValue("Skeleton").equals("2"))
                    {
                         
                         childrenObjectP = new JSONObject();
                         childrenObjectP.put("PatternId" , e.getAttributeValue("Id"));
                         
                         nodeChildProperties = new DMSFolderObjects(DMSService.DBName).getNodeProperties(e.getAttributeValue("Id"));
                         
                         if (!nodeParentProperties.getISADOCUMENT().equals(nodeChildProperties.getISADOCUMENT()))
                              continue;
                         
                         if (e.getAttributeValue("DataURI").isEmpty())
                              childrenObjectP.put("Name" , e.getAttributeValue("Label"));
                         else
                              childrenObjectP.put("Name" , e.getAttributeValue("DataURI"));
                         
                         childrenArray.put(childrenObjectP);
                    }
               }
               return new JSONObject().put("d" , childrenArray);
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
          }
          finally
          {
               if (hdsTreeView != null)
                    hdsTreeView.close();
               
          }
          return new JSONObject().put("d" , "");
     }
     public JSONObject getAllPatternList(String UserCode) throws Exception
     {
          HdsTrVw hdsTreeView = null;
          DMSBaseClass dmsBaseClass = new DMSBaseClass();
          NodePropertiesDBObject nodeChildProperties = null;
          try{
               hdsTreeView = new HdsTrVw(UserCode , DBName);
               Element eltRoot = hdsTreeView.getOneLevelNode(dmsBaseClass.dmsPatternRootId);
               List<Element> nodes = eltRoot.getChildren();
               JSONObject childrenObjectP = new JSONObject();
               JSONArray childrenArray = new JSONArray();
               for (Element e : nodes){
                    if (!e.getName().equals("Node")){
                         break;
                    }
                    if (e.getAttributeValue("Skeleton").equals("2")){
                         childrenObjectP = new JSONObject();
                         childrenObjectP.put("PatternId" , e.getAttributeValue("Id"));
                         nodeChildProperties = new DMSFolderObjects(DMSService.DBName).getNodeProperties(e.getAttributeValue("Id"));
                         if (e.getAttributeValue("DataURI").isEmpty())
                              childrenObjectP.put("Name" , e.getAttributeValue("Label"));
                         else
                              childrenObjectP.put("Name" , e.getAttributeValue("DataURI"));
                         childrenArray.put(childrenObjectP);
                    }
               }
               return new JSONObject().put("d" , childrenArray);
          }catch (Exception e){
               clsStaticData.tra.error(e.getStackTrace().toString());
          }finally{
               if (hdsTreeView != null)
                    hdsTreeView.close();
          }
          return new JSONObject().put("d" , "");
     }
     
     public JSONObject getPatternInfo(long patternId, String userCode) throws Exception
     {
          JSONObject jo = new JSONObject();
          JSONObject joChild = new JSONObject();
          
          HdsTrVw hdsTreeView = new HdsTrVw(userCode , DBName);
          hdsTreeView.setObjMode(false);
          Element eltRoot = hdsTreeView.getOneLevelNode(patternId);
          
          joChild.put("KEY" , "Name");
          if (eltRoot.getAttributeValue("DataURI").isEmpty())
               joChild.put("Value" , eltRoot.getAttributeValue("Label"));
          else
               joChild.put("Value" , eltRoot.getAttributeValue("DataURI"));
          
          jo.append("d" , joChild);
          joChild = new JSONObject();
          joChild.put("KEY" , "Id");
          joChild.put("Value" , eltRoot.getAttributeValue("Id"));
          
          jo.append("d" , joChild);
          
          joChild = new JSONObject();
          joChild.put("KEY" , "contentTypeId");
          joChild.put("Value" , ContentTypeDBObject.getFolderContentTypeDataKey(eltRoot.getAttributeValue("Id")).getString("contentTypeId"));
          
          jo.append("d" , joChild);
          
          JSONArray contentTypes = new JSONArray();
          for (ContentType ct : ContentTypeDBObject.getAllContentTypes(ContentTypeDBObject.Folder))
          {
               contentTypes.put(ct.mapToJson());
               
          }
          
          jo.put("folderTypes" , contentTypes);
          return jo;
     }
}
