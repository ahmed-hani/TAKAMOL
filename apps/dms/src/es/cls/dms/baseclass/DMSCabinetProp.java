package es.cls.dms.baseclass;

import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.jdom.Element;
import org.json.JSONObject;

import com.google.common.base.Strings;
 
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.dbo.NodePropertiesDBObject;
import es.cls.dms.service.DMSService;
import es.cls.doc.ESDocParams;
import es.cls.hds.HDSService;
import es.cls.hds.HdsTrVw;
import es.cls.hds.hdsNode;

public class DMSCabinetProp extends DMSBaseClass
{
     
     public boolean setNodeProperties(String nodeId, String versioning, String contentTypes, String requireCheckout, String DefaultView,
               String allowMultiContentType, String nodeType ,String parentFolderId,String iscontent, String relatedColumn) throws Exception
     {
          
          int recordId = checkNodePropsExist(nodeId);
          
          DBObject dbO;
          if (recordId > -1)
               dbO = new DBObject(DMSService.DBName , DMSNodePropertiesTable , String.valueOf(recordId) , false,null);
          else
               dbO = new DBObject(DMSService.DBName , DMSNodePropertiesTable , null , false,null);
          
          dbO.setAttribute("NODEID" , nodeId);
          
          if (versioning != null)
          {
               switch (versioning)
               {
                    case "NoVersionning":
                         dbO.setAttribute("VERSIONING" , ESDocParams.REVISION_TYPE_REPLACE);
                         break;
                    
                    case "CreateMajorVersions":
                         dbO.setAttribute("VERSIONING" , ESDocParams.REVISION_TYPE_MAJ);
                         break;
                    
                    case "CreateMajorMinor":
                         dbO.setAttribute("VERSIONING" , ESDocParams.REVISION_TYPE_MIN);
                         break;
               }
          }
          
          if (contentTypes != null)
               dbO.setAttribute("CONTENTTYPES" , contentTypes);
          if (requireCheckout != null)
               dbO.setAttribute("REQUIRECHECKOUT" , requireCheckout);
          if (allowMultiContentType != null)
               dbO.setAttribute("ISADOCUMENT" , allowMultiContentType);
          if (DefaultView != null)
               dbO.setAttribute("DEFAULTVIEW" , DefaultView);
          else
               dbO.setAttribute("DEFAULTVIEW" , "1");
          
          if (!Strings.isNullOrEmpty(relatedColumn))
               dbO.setAttribute("RELATED_COLUMN" , relatedColumn);
          
          ArrayList<Field> vFieldsWhereNodeId = null;
          NodePropertiesDBObject nodeProperties = null;
          
          if (parentFolderId != null && !parentFolderId.isEmpty())
          {
               vFieldsWhereNodeId = new ArrayList<>();
               vFieldsWhereNodeId.add(new Field(NodePropertiesDBObject.TABLE.NODEID , parentFolderId , Types.VARCHAR));
               nodeProperties = new ObjectsFactory<NodePropertiesDBObject>(NodePropertiesDBObject.class , DMSService.DBName ,
                         NodePropertiesDBObject.TABLE.TABLE_NAME).GetObject(vFieldsWhereNodeId,null);
               if(nodeProperties.getNODETYPE().equals(NodePropertiesDBObject.NODE_TYPE.CABINET))        
                    dbO.setAttribute(NodePropertiesDBObject.TABLE.PARENT_CAB_PROP , nodeProperties.getID());
               else
                    dbO.setAttribute(NodePropertiesDBObject.TABLE.PARENT_CAB_PROP , nodeProperties.getPARENT_CAB_PROP());
          }
          
          dbO.setAttribute("NODETYPE" , nodeType);
          dbO.setAttribute("ISCONTENT" , iscontent);
          dbO.save();
          
          if (Integer.valueOf(dbO.getID()) > 0)
          {
               return true;
          }
          else
          {
               return false;
          }
     }
     
     public JSONObject getNodeProperties(String nodeId, boolean useCabinetId) throws Exception
     {
          
          JSONObject retVal = new JSONObject();
          ResultSet rs = null;
          List<Field> fieldList = new ArrayList<Field>();
          List<Field> whereFieldList = new ArrayList<Field>();
          DBUtil dbUtil = null;
          try
          {
        	  //TODO check related column
               dbUtil = new DBUtil(DMSService.DBName);
               if (useCabinetId)
                    nodeId = getCabinetId(nodeId);
               whereFieldList.add(new Field("NODEID" , nodeId));
               fieldList.add(new Field("NODETYPE"));
               fieldList.add(new Field("VERSIONING"));
               fieldList.add(new Field("CONTENTTYPES"));
               fieldList.add(new Field("ISADOCUMENT"));
               fieldList.add(new Field("REQUIRECHECKOUT"));
               fieldList.add(new Field("DEFAULTVIEW"));
               fieldList.add(new Field("ISCONTENT"));
//               fieldList.add(new Field("RELATED_COLUMN"));
               // "SELECT
               // NODETYPE,VERSIONING,CONTENTTYPES,REQUIRECHECKOUT,ISADOCUMENT,DEFAULTVIEW
               // FROM "+DMSNodePropertiesTable+" WHERE NODEID = "+nodeId;
               rs = dbUtil.execQueryPrepareStatement(DMSNodePropertiesTable , fieldList , whereFieldList);
               while (rs.next())
               {
                    retVal.put("VERSIONING" , rs.getString("VERSIONING"));
                    retVal.put("CONTENTTYPES" , rs.getString("CONTENTTYPES"));
                    retVal.put("REQUIRECHECKOUT" , rs.getString("REQUIRECHECKOUT"));
                    retVal.put("ISADOCUMENT" , rs.getString("ISADOCUMENT"));
                    retVal.put("DEFAULTVIEW" , rs.getString("DEFAULTVIEW"));
                    retVal.put("NODETYPE" , rs.getString("NODETYPE"));
                    retVal.put("ISCONTENT" , rs.getString("ISCONTENT"));
//                    if(!Strings.isNullOrEmpty(rs.getString("RELATED_COLUMN"))) {
//                    	retVal.put("RELATED_COLUMN" , rs.getString("RELATED_COLUMN"));
//                    }else {
                    	retVal.put("RELATED_COLUMN" , "");
//                    }
               }
          }
          catch (Exception ex)
          {
               clsStaticData.tra.error("error in getNodeProperties: " + ex.getMessage() , ex);
          }
          finally
          {
               DBUtil.closeRS(rs);
               if (null != dbUtil)
               {
                    DBUtil.close(dbUtil);
               }
          }
          
          return retVal;
     }
     
     public String getCabinetId(String nodeId) throws Exception
     {
          String retVal = nodeId;
          hdsNode node = null;
          HdsTrVw hds = null;
          try
          {
              openConnection(DMSService.DBName);
              DBUtil dbUtil = modify.getFromDBUtilPool(DMSService.DBName);
              dbUtil.setAutoCommit(false);
               node = new hdsNode(Long.valueOf(nodeId) , dbUtil , dbUtil , CurrentESSession.getUserCode());
               
               String[] path = node.getPathFromRoot(false).split("/");
               
               HDSService hdsService = (HDSService) clsStaticData.getService(serviceList.STR_HDS);
               
               hds = new HdsTrVw(CurrentESSession.getUserCode() , hdsService.getHdsDBName());
               String parentId = ((Element) hds.getNodeByInfos(null , null , path[path.length - 1] , null , null , null , null).getChildren().get(0))
                         .getAttributeValue("DKEY");
               
               if (hdsDefaultRootId == Long.valueOf(parentId))
               {
                    retVal = nodeId;
               }
               else
               {
                    retVal = getCabinetId(parentId);
               }
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error("error in getNodeProperties: " + e.getMessage() , e);
          }
          finally
          {
               if (null != node)
               {
                    node.close();
               }
               if (null != hds)
               {
                    hds.close();
               }
               closeConnection();
          }
          return retVal;
     }
     
     private int checkNodePropsExist(String nodeId) throws Exception
     {

          int retVal = -1;
          List<Field> fieldList = new ArrayList<Field>();
          List<Field> whereFieldList = new ArrayList<Field>();
          
          ResultSet rs = null;
          try
          {
              openConnection(DMSService.DBName);
              DBUtil dbUtil = modify.getFromDBUtilPool(DMSService.DBName);
              dbUtil.setAutoCommit(false);
               fieldList.add(new Field("DKEY"));
               whereFieldList.add(new Field("NODEID" , nodeId));
               // "SELECT DKEY FROM "+DMSNodePropertiesTable+" WHERE NODEID =
               // "+nodeId;
               rs = dbUtil.execQueryPrepareStatement(DMSNodePropertiesTable , fieldList , whereFieldList);
               while (rs.next())
               {
                    retVal = rs.getInt("DKEY");
               }
          }
          catch (Exception ex)
          {
               clsStaticData.tra.error("error in getNodeProperties: " + ex.getMessage() , ex);
          }
          finally
          {
               DBUtil.closeRS(rs);
               closeConnection();
          }
          
          return retVal;
     }
     
     public String getVersioning(String nodeId) throws Exception
     {
          String retVal = StringUtils.EMPTY;
          
          switch (getNodeProperties(nodeId , true).getString("VERSIONING"))
          {
               case "NoVersionning":
                    retVal = "no";
                    break;
               case "CreateMajorVersions":
                    retVal = "MAJ";
                    break;
               case "CreateMajorMinor":
                    retVal = "MIN";
                    break;
               default:
                    retVal = "no";
                    break;
          }
          
          return retVal;
     }
}
