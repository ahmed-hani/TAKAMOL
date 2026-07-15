/**
 * 
 */
package es.cls.dms.baseclass;

import org.apache.commons.lang.StringUtils;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

import com.google.common.base.Strings;

import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.dms.dbo.ContentTypeDBObject;
import es.cls.dms.dbo.DefaultFolderCTDbObject;
import es.cls.dms.dbo.NodePropertiesDBObject;
import es.cls.dms.exception.DMSException;
import es.cls.dms.service.DMSService;
import es.cls.hds.HdsTrVw;
import es.cls.hds.hdsNode;
import es.cls.hds.hdsNodeRight;

/**
 * @author ara
 *
 */
public class DMSPatternManager extends DMSBaseClass {
	
    protected clsParams  params;
    static HdsTrVw       hdsTreeView;
    public static String dPortabDBName;
    String               defaultContentType;

    public DMSPatternManager(String dbName)
    {
         dPortabDBName = dbName;
         try
         {
              NODEDEFAULTCONTENTTYPETABLENAME = ManagerUtils.getTableNameFromContentTypeId(NODEDEFAULTCONTENTTYPEID , "");
         }
         catch (Exception e)
         {
              clsStaticData.tra.error("Error on DMSFolderObjects constructor: " + e.getMessage() , e);
         }
    }
    
    public JSONObject addPatternFolder(String folderName, String parendFolderId, String userCode, String isRecord) throws DMSException
    {
		/*
		 * if(Strings.isNullOrEmpty(parendFolderId)) { parendFolderId = "3"; }
		 */
         JSONObject retVal = null;
         NodePropertiesDBObject nodeProject = null;
         try
         {
              
              if (StringUtils.isEmpty(isRecord))
              {
                   nodeProject = new DMSFolderObjects(DMSService.DBName).getNodeProperties(parendFolderId);
                   
                   isRecord = nodeProject.getISADOCUMENT();
              }
              
              hdsTreeView = new HdsTrVw(userCode , dPortabDBName);
              if (hdsTreeView.getNodeByInfos(null , parendFolderId , folderName , null , null , null , null).getContent().size() == 0)
              {
                   Element e = hdsTreeView.addNode(Long.valueOf(parendFolderId) , folderName , hdsNodeRight.getFullRight() , 0 , -1 , -1,folderName);
                   e.setAttribute("SKELETON" , "2");
                   DefaultFolderCTDbObject.addDeafultFolderContentType(e.getAttributeValue("Id") , folderName);
                   hdsTreeView.setSkelNode(Long.valueOf(e.getAttributeValue("Id")) , 2);
                   if (e.getName().equals("Node"))
                   {
                	   
                        if (new DMSFolderObjects(DMSService.DBName).addNodeDefaultContentType(e.getAttributeValue("Id") , "yes" , null , isRecord))
                        {
                             /*
                              * if (createProfileRecordForNode(e.getAttributeValue("Id"))) {
                              */
                             new DMSCabinetProp().setNodeProperties(e.getAttributeValue("Id") , "NoVersionning" , "Yes" , "No" , null , isRecord ,
                                       "Folder" , parendFolderId,null, "");
                             retVal = new JSONObject().put("d" , "1");
                             /*
                              * } else { hdsTreeView.deleteFolder(Long.valueOf(e.getAttributeValue("Id"))); retVal = new JSONObject().put("d", "Exist"); }
                               */
                        }
                        else
                        {
                             hdsTreeView.deleteFolder(Long.valueOf(e.getAttributeValue("Id")),null);
                             retVal = new JSONObject().put("d" , "Exist");
                        }
                   }
                   else
                   {
                        hdsTreeView.deleteFolder(Long.valueOf(e.getAttributeValue("ID")),null);
                        retVal = new JSONObject().put("d" , "Exist");
                   }
              }
              else
              {
                   retVal = new JSONObject().put("d" , "A folder with the same name already exists");
              }
         }
         catch (Exception ex)
         {
              clsStaticData.tra.error("error in addPatternFolder of DMSFolderObjects: " + ex.getMessage() , ex);
              throw new DMSException(ex.getMessage());
         }
         finally
         {
              hdsTreeView.close();
         }
         
         return retVal;
    }
    
    public JSONObject executePattern(String folderId, String patternId, String name, String _userCode) throws Exception
    {
         userCode = _userCode;
         JSONObject jo = new JSONObject();
         HdsTrVw hdsTreeView = null;
         try
         {
              openConnection(dPortabDBName);
              hdsTreeView = new HdsTrVw(userCode , dPortabDBName);
              hdsTreeView.setObjMode(false);
              if (hdsTreeView.getNodeByInfos(null , folderId , name , null , null , null , null).getContent().size() == 0)
              {
                   Element eltFolderRoot = hdsTreeView.getOneLevelNode(Long.valueOf(patternId));
                   
                   boolean applyingpattern = new DMSFolderObjects(DMSService.DBName).addFolderPattern(folderId , name , eltFolderRoot , hdsTreeView);
                   
                   if (applyingpattern)
                   {
                        jo.put("d" , "");
                   }
                   else
                   {
                        jo.put("d" , "Could not add pattern");
                   }
              }
              else
              {
                   jo.put("d" , "A folder with the same name already exists");
              }
              
         }
         catch (Exception ex)
         {
              clsStaticData.tra.error("error in executePattern of DMSFolderObjects: " + ex.getMessage() , ex);
              throw new DMSException(ex.getMessage());
              
         }
         finally
         {
              closeConnection();
              hdsTreeView.close();
         }
         
         return jo;
    }
    public JSONObject executePattern(String folderId, String patternId, String _userCode) throws Exception
    {
        userCode = _userCode;
        JSONObject jo = new JSONObject();
        HdsTrVw hdsTreeView = null;
        try{
             openConnection(dPortabDBName);
             hdsTreeView = new HdsTrVw(userCode , dPortabDBName);
             hdsTreeView.setObjMode(false);
             Element eltFolderRoot = hdsTreeView.getOneLevelNode(Long.valueOf(patternId));
             boolean applyingpattern = new DMSFolderObjects(DMSService.DBName).addFolderPattern(folderId , "" , eltFolderRoot , hdsTreeView);
             if (applyingpattern){
            	 jo.put("d" , "");
             }else{
            	 jo.put("d" , "Could not add pattern");
             }
        }catch (Exception ex){
             clsStaticData.tra.error("error in executePattern of DMSFolderObjects: " + ex.getMessage() , ex);
             throw new DMSException(ex.getMessage());
        }finally{
             closeConnection();
             hdsTreeView.close();
        }
        return jo;
   }
    
    public JSONObject savePatternFolder(String folderId, String nameData, String requestedContentTypeId, String userCode) throws DMSException
    {
         hdsNode node = null;
         JSONObject retVal = new JSONObject();
         
         try
         {
              retVal.put("d" , "<error/> error");
              node = new hdsNode(Long.valueOf(folderId) , "" , userCode , "");
              ContentTypeDBObject.changeFolderContentType(Long.valueOf(folderId) , nameData , requestedContentTypeId);
              
              if (node.updateNode(null , null , null , nameData , null , null) == 0)
              {
                   retVal.put("d" , "success");
              }
         }
         catch (Exception ex)
         {
              clsStaticData.tra.error("error in savePatternFolder of DMSFolderObjects: " + ex.getMessage() , ex);
              throw new DMSException(ex.getMessage());
         }
         finally
         {
              if (null != node)
              {
                   node.close();
                   hdsNode.closeNodeCnx(node);
              }
         }
         
         return retVal;
    }
}
