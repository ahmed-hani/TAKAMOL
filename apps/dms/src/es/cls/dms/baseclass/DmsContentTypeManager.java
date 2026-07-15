package es.cls.dms.baseclass;

import java.sql.Types;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;

import org.apache.commons.lang.StringEscapeUtils;
import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.XML;

import com.sun.star.lang.IllegalArgumentException;

import es.cls.DMSGetData;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.core.db.TableDesc.RealDesc.EsDbField;
import es.cls.core.security.right.Actor;
import es.cls.core.security.right.RightItem;
import es.cls.core.security.right.RightManager;
import es.cls.core.service.ServiceImpl;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.MiscTool;
import es.cls.core.tools.SqlTool;
import es.cls.dms.baseclass.DmsDocumentManagerExt.LOCK_STATUS;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.dms.coreext.definitions.FilteredTableDesc;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.coreext.definitions.ViewList;
import es.cls.dms.coreext.definitions.ViewsFactory;
import es.cls.dms.dbo.AuditTrailDbObject;
import es.cls.dms.dbo.DMSObject;
import es.cls.dms.dbo.DefaultFolderCTDbObject;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.dbo.DmsFolderContentTypeViewObject;
import es.cls.dms.dbo.DmsMetaSearchDbObject;
import es.cls.dms.dbo.DmsNodeContentTypeDbObject;
import es.cls.dms.dbo.DmsNodeContentTypeViewObject;
import es.cls.dms.dbo.HdsDataListDbObject;
import es.cls.dms.dbo.NodePropertiesDBObject;
import es.cls.dms.dbo.mappings.DataTablesParam;
import es.cls.dms.dbo.utilities.DMSAuditTrailEnum;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocRevision;
import es.cls.doc.ESDocVersion;
import es.cls.hds.hdsTools;
import es.cls.hds.prf.prfMngProfileHDS;
import es.cls.hds.prf.prfProfileHDSAPI;
import es.cls.prf.prfFactory;
import es.cls.prf.prfMngProfile;
import es.cls.prf.prfMngProfileService;
import es.cls.prf.prfProfileAPI;
import es.cls.prf.prfProfileServiceAPI;
import es.cls.prf.prfTools;

/**
 * 
 * @author mka
 *
 */
public class DmsContentTypeManager
{
     public class CONTENT_OBJECT_TYPE
     {
          public final static String DOCUMENT = "D";
          public final static String FOLDER   = "F";
          public final static String RECORD   = "R";
     }
     
     private static final String DBName = DMSService.DBName;
     private static final ServiceImpl dmsService = (ServiceImpl) clsStaticData._serviceManager.getService(DMSService.DMS_SERVICE_NAME);
     
     
     /**
     * Get All Available Content Types 
     * @return
     * @throws DMSException
     */
    public List<DmsContentTypeObject> getAllAvailableContentTypes() throws DMSException
     {
          
          try
          {
               
               return new ObjectsFactory<DmsContentTypeObject>(DmsContentTypeObject.class , DBName , DmsContentTypeObject.TABLE.TABLE_NAME)
                         .listAll(null);
               
          }
          catch (Exception e)
          {
               
               e.printStackTrace();
               throw new DMSException(DMS_ERROR.CONTENTTYPE_GET , e);
          }
     }
     
     /**
     * Get All Document Content Types 
     * @return
     * @throws DMSException
     */
    public List<DmsContentTypeObject> getAllDocumentContentTypes() throws DMSException
     {
          
          try
          {
              List<Field> vFieldsWhereNodeId = new ArrayList<>();
              vFieldsWhereNodeId.add(new Field(DmsContentTypeObject.TABLE.TYPE , CONTENT_OBJECT_TYPE.DOCUMENT , Types.VARCHAR));
              
              return new ObjectsFactory<DmsContentTypeObject>(DmsContentTypeObject.class , DBName , DmsContentTypeObject.TABLE.TABLE_NAME)
                         .listByStatment("SELECT * FROM DMS_CTTYPE2 WHERE TYPE = ?", vFieldsWhereNodeId ,null);
               
          }
          catch (Exception e)
          {
               
               e.printStackTrace();
               throw new DMSException(DMS_ERROR.CONTENTTYPE_GET , e);
          }
     }
     
     public DmsNodeContentTypeViewObject getNodeContenTypeRecordSelected(String nodeId, String contentTypeTableId, String type) throws DMSException
     {
          
          try
          {
               
               FilteredTableDesc ctTypeFDesc = new FilteredTableDesc(new TableDesc(DBName , DmsContentTypeObject.TABLE.TABLE_NAME) , null);
               List<FilteredTableDesc> fields = null;
               
               List<Field> vFieldsWhereNodeId = new ArrayList<>();
               vFieldsWhereNodeId.add(new Field(DmsNodeContentTypeDbObject.TABLE.NODEID , nodeId , Types.INTEGER));
               vFieldsWhereNodeId.add(new Field(DmsContentTypeObject.TABLE.TYPE , type , Types.VARCHAR));
               
               if(null != contentTypeTableId && !contentTypeTableId.isEmpty())
               {
                   vFieldsWhereNodeId.add(new Field(DmsNodeContentTypeDbObject.TABLE.CONTENTTYPE_ID , contentTypeTableId , Types.INTEGER));   
               }

               
               fields = new ArrayList<FilteredTableDesc>();
               fields.add(ctTypeFDesc);
               
               StringBuffer queryBuffer = new StringBuffer();
               
               queryBuffer.append(DmsQueries.SELECT_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.DKEY));
               queryBuffer.append(DmsQueries.SPACE);
               queryBuffer.append(DmsNodeContentTypeViewObject.TABLE.DKEYCT);
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.NAME));
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.TABLE_ID));
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.HDSProfile));
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.CREATEDBY));
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.DESCRIPTION));
               queryBuffer.append(DmsQueries.SPACE);
               queryBuffer.append(DmsNodeContentTypeViewObject.TABLE.DESCRIPTIONCT);
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(DmsQueries.SPACE);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.VISIBLE));
               
               queryBuffer.append(DmsQueries.SPACE);
               
               queryBuffer.append(DmsQueries.COMMA);
               
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.DKEY));
               queryBuffer.append(DmsQueries.SPACE);
               queryBuffer.append(DmsNodeContentTypeViewObject.TABLE.DKEYNODE);
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.NODEID));
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.CONTENTTYPE_ID));
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.CT_ORDER));
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.DESCRITION));
               queryBuffer.append(DmsQueries.SPACE);
               queryBuffer.append(DmsNodeContentTypeViewObject.TABLE.DESCRITIONNODE);
               
               queryBuffer.append(DmsQueries.FROM_EXPRESSION);
               queryBuffer.append(DmsContentTypeObject.TABLE.TABLE_NAME);
               queryBuffer.append(DmsQueries.INNER_JOIN);
               queryBuffer.append(DmsNodeContentTypeDbObject.TABLE.TABLE_NAME);
               queryBuffer.append(DmsQueries.ON_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.DKEY));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.CONTENTTYPE_ID));
               queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.NODEID));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
                  
               //AND DMS_CTTYPE2.TYPE='R' Adding
               
               queryBuffer.append(DmsQueries.AND_EXPRESSION);
               
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.TYPE));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               if(null != contentTypeTableId && !contentTypeTableId.isEmpty())
               {
                   queryBuffer.append(DmsQueries.AND_EXPRESSION);
                   queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                           DmsNodeContentTypeDbObject.TABLE.CONTENTTYPE_ID));
                   queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);   
               }

               
               /*
                * String query = "SELECT DMSNODE_CTTYPE2.DKEY ,DMSNODE_CTTYPE2.NODE_ID ,DMSNODE_CTTYPE2.CONTENTTYPE_ID ,DMSNODE_CTTYPE2.CT_ORDER ,DMSNODE_CTTYPE2.DESCRITION " + " ,DMS_CTTYPE2.DKEY  ,DMS_CTTYPE2.NAME ,DMS_CTTYPE2.DESCRIPTION ,DMS_CTTYPE2.TABLE_ID ,DMS_CTTYPE2.HDSProfile  ,DMS_CTTYPE2.CERATEDBY" + " FROM DMSNODE_CTTYPE2 inner join DMS_CTTYPE2 on DMSNODE_CTTYPE2.CONTENTTYPE_ID=DMS_CTTYPE2.DKEY" + "WHERE DMSNODE_CTTYPE2.NODE_ID = ?";// ;// TODO
                */
               FilteredTableDesc DMSNODELIST = new FilteredTableDesc(new TableDesc(DBName , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME) , null);
               FilteredTableDesc DMSContentType = new FilteredTableDesc(new TableDesc(DBName , DmsContentTypeObject.TABLE.TABLE_NAME) , null);
               List<FilteredTableDesc> filteredList = null;
               filteredList = new ArrayList<FilteredTableDesc>();
               filteredList.add(DMSNODELIST);
               filteredList.add(DMSContentType);
               
               ViewsFactory<DmsNodeContentTypeViewObject> viewFactory = new ViewsFactory<DmsNodeContentTypeViewObject>(
                         DmsNodeContentTypeViewObject.class , DBName);
               ViewList<DmsNodeContentTypeViewObject> allNode = viewFactory.list(queryBuffer.toString() , filteredList , vFieldsWhereNodeId, null);
               
               if(allNode.size() > 1)
               {
            	   throw new IllegalArgumentException("Node cannot be linked to more than one content type");
               }
               else
               {
            	   return allNode.get(0);  
               }
               
               
               
          }
          catch (Exception e)
          {
               e.printStackTrace();
               throw new DMSException(DMS_ERROR.GetNodeContenTypeSelected , e);
          }
          
     }
      
     
     
     
     public ViewList<DmsNodeContentTypeViewObject> getNodeContenTypeSelected(String nodeId) throws DMSException
     {
          
          try
          {
               
               FilteredTableDesc hdsDataList = new FilteredTableDesc(new TableDesc(DBName , DmsContentTypeObject.TABLE.TABLE_NAME) , null);
               List<FilteredTableDesc> fields = null;
               
               List<Field> vFieldsWhereNodeId = new ArrayList<>();
               vFieldsWhereNodeId.add(new Field(DmsNodeContentTypeDbObject.TABLE.NODEID , nodeId , Types.INTEGER));
               vFieldsWhereNodeId.add(new Field(DmsNodeContentTypeDbObject.TABLE.CT_ORDER , 1 , Types.INTEGER));
               
               
               fields = new ArrayList<FilteredTableDesc>();
               fields.add(hdsDataList);
               
               StringBuffer queryBuffer = new StringBuffer();
               
               queryBuffer.append(DmsQueries.SELECT_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.DKEY));
               queryBuffer.append(DmsQueries.SPACE);
               queryBuffer.append(DmsNodeContentTypeViewObject.TABLE.DKEYCT);
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.NAME));
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.TABLE_ID));
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.HDSProfile));
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.CREATEDBY));
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.DESCRIPTION));
               queryBuffer.append(DmsQueries.SPACE);
               queryBuffer.append(DmsNodeContentTypeViewObject.TABLE.DESCRIPTIONCT);
               
               
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(DmsQueries.SPACE);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
            		   DmsNodeContentTypeViewObject.TABLE.TYPE));
               queryBuffer.append(DmsQueries.SPACE);
               queryBuffer.append(DmsContentTypeObject.TABLE.TYPE);                            
               
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(DmsQueries.SPACE);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.VISIBLE));
               
               queryBuffer.append(DmsQueries.SPACE);
               
               queryBuffer.append(DmsQueries.COMMA);
               
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.DKEY));
               queryBuffer.append(DmsQueries.SPACE);
               queryBuffer.append(DmsNodeContentTypeViewObject.TABLE.DKEYNODE);
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.NODEID));
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.CONTENTTYPE_ID));
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.CT_ORDER));
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.DESCRITION));
               queryBuffer.append(DmsQueries.SPACE);
               queryBuffer.append(DmsNodeContentTypeViewObject.TABLE.DESCRITIONNODE);
               
               queryBuffer.append(DmsQueries.FROM_EXPRESSION);
               queryBuffer.append(DmsContentTypeObject.TABLE.TABLE_NAME);
               queryBuffer.append(DmsQueries.INNER_JOIN);
               queryBuffer.append(DmsNodeContentTypeDbObject.TABLE.TABLE_NAME);
               queryBuffer.append(DmsQueries.ON_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.DKEY));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.CONTENTTYPE_ID));
               queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.NODEID));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);           
               queryBuffer.append(DmsQueries.AND_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                       DmsNodeContentTypeDbObject.TABLE.CT_ORDER));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
                              
               /*
                * String query = "SELECT DMSNODE_CTTYPE2.DKEY ,DMSNODE_CTTYPE2.NODE_ID ,DMSNODE_CTTYPE2.CONTENTTYPE_ID ,DMSNODE_CTTYPE2.CT_ORDER ,DMSNODE_CTTYPE2.DESCRITION " + " ,DMS_CTTYPE2.DKEY  ,DMS_CTTYPE2.NAME ,DMS_CTTYPE2.DESCRIPTION ,DMS_CTTYPE2.TABLE_ID ,DMS_CTTYPE2.HDSProfile  ,DMS_CTTYPE2.CERATEDBY" + " FROM DMSNODE_CTTYPE2 inner join DMS_CTTYPE2 on DMSNODE_CTTYPE2.CONTENTTYPE_ID=DMS_CTTYPE2.DKEY" + "WHERE DMSNODE_CTTYPE2.NODE_ID = ?";// ;// TODO
                */
               FilteredTableDesc DMSNODELIST = new FilteredTableDesc(new TableDesc(DBName , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME) , null);
               FilteredTableDesc DMSContentType = new FilteredTableDesc(new TableDesc(DBName , DmsContentTypeObject.TABLE.TABLE_NAME) , null);
               List<FilteredTableDesc> filteredList = null;
               filteredList = new ArrayList<FilteredTableDesc>();
               filteredList.add(DMSNODELIST);
               filteredList.add(DMSContentType);
               
               ViewsFactory<DmsNodeContentTypeViewObject> viewFactory = new ViewsFactory<DmsNodeContentTypeViewObject>(
                         DmsNodeContentTypeViewObject.class , DBName);
               ViewList<DmsNodeContentTypeViewObject> allNode = viewFactory.list(queryBuffer.toString() , filteredList , vFieldsWhereNodeId, null);
               
               return allNode;
               
          }
          catch (Exception e)
          {
               e.printStackTrace();
               throw new DMSException(DMS_ERROR.GetNodeContenTypeSelected , e);
          }
          
     }
     
     public ObjectList<DmsNodeContentTypeDbObject> getListNodeContectType(String nodeId) throws DMSException
     {
          ObjectList<DmsNodeContentTypeDbObject> nodeContentTypeList = null;
          try
          {
               
               List<Field> vFieldsWhereNodeId = new ArrayList<>();
               vFieldsWhereNodeId.add(new Field(DmsNodeContentTypeDbObject.TABLE.NODEID , nodeId , Types.INTEGER));
               
               FilteredTableDesc hdsDataList = new FilteredTableDesc(new TableDesc(DBName , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME) , null);
               List<FilteredTableDesc> fields = null;
               
               fields = new ArrayList<FilteredTableDesc>();
               fields.add(hdsDataList);
               
               StringBuffer queryBuffer = new StringBuffer();
               
               queryBuffer.append(DmsQueries.SELECT_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME , DmsQueries.STAR));
               
               queryBuffer.append(DmsQueries.FROM_EXPRESSION);
               queryBuffer.append(DmsNodeContentTypeDbObject.TABLE.TABLE_NAME);
               queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.NODEID));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               
               // String query = "SELECT * " + "FROM DMSNODE_CTTYPE2 " + "WHERE DMSNODE_CTTYPE2.NODE_ID = ?";// TODO
               
               nodeContentTypeList = new ObjectsFactory<DmsNodeContentTypeDbObject>(DmsNodeContentTypeDbObject.class , DBName ,
                         DmsNodeContentTypeDbObject.TABLE.TABLE_NAME).listByStatment(queryBuffer.toString() , vFieldsWhereNodeId, null);
               
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.GetNodeContenTypeSelected , e);
          }
          return nodeContentTypeList;
          
     }
     
     public ObjectList<DmsContentTypeObject> getNotUsedContentTypesOfFolder(String nodeId) throws DMSException
     {
          /*
           * SELECT * FROM DMS_CTTYPE2 WHERE DMS_CTTYPE2.DKEY not IN ( SELECT DMS_CTTYPE2.DKEY
           * 
           * FROM DMS_CTTYPE2 INNER JOIN DMSNODE_CTTYPE2 ON DMS_CTTYPE2.DKEY = DMSNODE_CTTYPE2.CONTENTTYPE_ID
           * 
           * WHERE DMSNODE_CTTYPE2.NODE_ID = 245)
           */
          
          ObjectList<DmsContentTypeObject> nodeContentTypeList = null;
          NodePropertiesDBObject nodeProperties = null;
          try
          {
               ArrayList<Field> vFieldsWherePropNodeId = new ArrayList<>();
               vFieldsWherePropNodeId.add(new Field(NodePropertiesDBObject.TABLE.NODEID , nodeId , Types.VARCHAR));
               nodeProperties = new ObjectsFactory<NodePropertiesDBObject>(NodePropertiesDBObject.class , DBName ,
                         NodePropertiesDBObject.TABLE.TABLE_NAME).GetObject(vFieldsWherePropNodeId,null);
               
               List<Field> vFieldsWhereNodeId = new ArrayList<>();
               vFieldsWhereNodeId.add(new Field(DmsNodeContentTypeDbObject.TABLE.NODEID , nodeId , Types.INTEGER));
               
               StringBuffer queryBuffer = new StringBuffer();
               
               queryBuffer.append(DmsQueries.SELECT_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME , DmsQueries.STAR));
               queryBuffer.append(DmsQueries.FROM_EXPRESSION);
               queryBuffer.append(DmsContentTypeObject.TABLE.TABLE_NAME);
               
               queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.DKEY));
               
               queryBuffer.append(DmsQueries.NOT_EXPRESSION);
               queryBuffer.append(DmsQueries.IN_EXPRESSION);
               queryBuffer.append(DmsQueries.OPENING_BRACKET);
               
               queryBuffer.append(DmsQueries.SELECT_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.DKEY));
               // queryBuffer.append("TEMPLATECNTID ");
               
               queryBuffer.append(DmsQueries.FROM_EXPRESSION);
               queryBuffer.append(DmsNodeContentTypeDbObject.TABLE.TABLE_NAME);
               
               queryBuffer.append(DmsQueries.INNER_JOIN);
               queryBuffer.append(DmsContentTypeObject.TABLE.TABLE_NAME);
               queryBuffer.append(DmsQueries.ON_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.DKEY));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.CONTENTTYPE_ID));
               
               queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.NODEID));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               queryBuffer.append(DmsQueries.CLOSING_BRACKET);
               
               queryBuffer.append(DmsQueries.AND_EXPRESSION);
               
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.TYPE));
               
               queryBuffer.append(DmsQueries.IN_EXPRESSION);
               
               queryBuffer.append(DmsQueries.OPENING_BRACKET);
               if (nodeProperties.getISADOCUMENT().equals("1"))
               {
                    
                    queryBuffer.append(DmsQueries.SIMPLE_QUOTE);
                    queryBuffer.append(CONTENT_OBJECT_TYPE.DOCUMENT);
                    queryBuffer.append(DmsQueries.SIMPLE_QUOTE);
                    queryBuffer.append(DmsQueries.COMMA);
                    queryBuffer.append(DmsQueries.SIMPLE_QUOTE);
                    queryBuffer.append(CONTENT_OBJECT_TYPE.FOLDER);
                    queryBuffer.append(DmsQueries.SIMPLE_QUOTE);
               }
               else
               {
                    queryBuffer.append(DmsQueries.SIMPLE_QUOTE);
                    queryBuffer.append(CONTENT_OBJECT_TYPE.RECORD);
                    queryBuffer.append(DmsQueries.SIMPLE_QUOTE);
                    queryBuffer.append(DmsQueries.COMMA);
                    queryBuffer.append(DmsQueries.SIMPLE_QUOTE);
                    queryBuffer.append(CONTENT_OBJECT_TYPE.FOLDER);
                    queryBuffer.append(DmsQueries.SIMPLE_QUOTE);
               }
               
               queryBuffer.append(DmsQueries.CLOSING_BRACKET);
               
               nodeContentTypeList = new ObjectsFactory<DmsContentTypeObject>(DmsContentTypeObject.class , DBName ,
                         DmsContentTypeObject.TABLE.TABLE_NAME).listByStatment(queryBuffer.toString() , vFieldsWhereNodeId,null);
               return nodeContentTypeList;
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.GetNodeContenTypeSelected , e);
          }
          
     }
     
     public ViewList<DmsNodeContentTypeViewObject> getContentTypesArrayOfFolder(String nodeId) throws DMSException
     {
          /*
           * SELECT DMS_CTTYPE2.CT_NAME AS NAME, DMS_CTTYPE2.TABLE_ID AS CSTABLEID, DMS_CTTYPE2.DKEY TEMPLATECNTID FROM DMSNODE_CTTYPE2 INNER JOIN DMS_CTTYPE2 ON DMSNODE_CTTYPE2.CONTENTTYPE_ID = DMS_CTTYPE2.DKEY WHERE DMSNODE_CTTYPE2.NODE_ID = ? ORDER BY DMSNODE_CTTYPE2.CT_ORDER
           */
     try
          {
               FilteredTableDesc hdsDataList = new FilteredTableDesc(new TableDesc(DBName , DmsContentTypeObject.TABLE.TABLE_NAME) , null);
               List<FilteredTableDesc> fields = null;
               
               List<Field> vFieldsWhereNodeId = new ArrayList<>();
               vFieldsWhereNodeId.add(new Field(DmsNodeContentTypeDbObject.TABLE.NODEID , nodeId , Types.INTEGER));
               
               fields = new ArrayList<FilteredTableDesc>();
               fields.add(hdsDataList);
               
               StringBuffer queryBuffer = new StringBuffer();
               
               queryBuffer.append(DmsQueries.SELECT_EXPRESSION);
               /*
                * queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME , DmsContentTypeObject.TABLE.NAME)); // queryBuffer.append("NAME "); queryBuffer.append(DmsQueries.COMMA); queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME , DmsContentTypeObject.TABLE.TABLE_ID)); // queryBuffer.append("CSTABLEID "); queryBuffer.append(DmsQueries.COMMA);
                * queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME , DmsContentTypeObject.TABLE.DKEY)); // queryBuffer.append("TEMPLATECNTID ");
                */
               queryBuffer.append(DmsQueries.STAR);
               queryBuffer.append(DmsQueries.FROM_EXPRESSION);
               queryBuffer.append(DmsNodeContentTypeDbObject.TABLE.TABLE_NAME);
               
               queryBuffer.append(DmsQueries.INNER_JOIN);
               queryBuffer.append(DmsContentTypeObject.TABLE.TABLE_NAME);
               queryBuffer.append(DmsQueries.ON_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                         DmsContentTypeObject.TABLE.DKEY));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.CONTENTTYPE_ID));
               
               queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                         DmsNodeContentTypeDbObject.TABLE.NODEID));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               
               /*
                * String query = "SELECT DMSNODE_CTTYPE2.DKEY ,DMSNODE_CTTYPE2.NODE_ID ,DMSNODE_CTTYPE2.CONTENTTYPE_ID ,DMSNODE_CTTYPE2.CT_ORDER ,DMSNODE_CTTYPE2.DESCRITION " + " ,DMS_CTTYPE2.DKEY  ,DMS_CTTYPE2.NAME ,DMS_CTTYPE2.DESCRIPTION ,DMS_CTTYPE2.TABLE_ID ,DMS_CTTYPE2.HDSProfile  ,DMS_CTTYPE2.CERATEDBY" + " FROM DMSNODE_CTTYPE2 inner join DMS_CTTYPE2 on DMSNODE_CTTYPE2.CONTENTTYPE_ID=DMS_CTTYPE2.DKEY" + "WHERE DMSNODE_CTTYPE2.NODE_ID = ?";// ;// TODO
                */
               FilteredTableDesc DMSNODELIST = new FilteredTableDesc(new TableDesc(DBName , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME) , null);
               FilteredTableDesc DMSContentType = new FilteredTableDesc(new TableDesc(DBName , DmsContentTypeObject.TABLE.TABLE_NAME) , null);
               List<FilteredTableDesc> filteredList = null;
               filteredList = new ArrayList<FilteredTableDesc>();
               filteredList.add(DMSNODELIST);
               filteredList.add(DMSContentType);
               
               ViewsFactory<DmsNodeContentTypeViewObject> viewFactory = new ViewsFactory<DmsNodeContentTypeViewObject>(
                         DmsNodeContentTypeViewObject.class , DBName);
               ViewList<DmsNodeContentTypeViewObject> allNode = viewFactory.list(queryBuffer.toString() , filteredList , vFieldsWhereNodeId, null);
               
               return allNode;
               
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.GetNodeContenTypeSelected , e);
          }
          
     }
     
     /**
     * Delete all Content types from Node 
     * @param nodeId
     * @throws DMSException
     */
    public void deleteNodeContenType(String nodeId) throws DMSException
     {
          ObjectList<DmsNodeContentTypeDbObject> nodeContentTypeList = null;
          try
          {
               nodeContentTypeList = getListNodeContectType(nodeId);
               
               ObjectsFactory<DmsNodeContentTypeDbObject> objectFNodeCType = new ObjectsFactory<DmsNodeContentTypeDbObject>(
                         DmsNodeContentTypeDbObject.class , DBName , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME);
               objectFNodeCType.deleteBatch(nodeContentTypeList);
               
          }
          catch (Exception e)
          {
               e.printStackTrace();
               throw new DMSException(DMS_ERROR.GetNodeContenTypeSelected , e);
          }
          
     }
     
	public void contentTypeEdit(String dataListKey, String newContentDkey, String newContentTypeId) throws Exception {

		ArrayList<ArrayList<String>> arrerr = null;
		DMSModifyFcts modify = null;

		try {

			long lBegin = System.currentTimeMillis();
			arrerr = new ArrayList<ArrayList<String>>();
			modify = new DMSModifyFcts(arrerr);

			DBObject hdsDataListObject = new DBObject(DMSService.DBName, hdsTools.T_HDSDATALST.TableName, dataListKey,
					false,null);

			DmsContentTypeObject newContentTypeDBObject = new DmsContentTypeObject(newContentTypeId);

			prfProfileHDSAPI newHdsPrf = new prfProfileHDSAPI(serviceList.STR_HDS,
					newContentTypeDBObject.getHdsprofile());

			hdsDataListObject.setAttribute(hdsTools.T_HDSDATALST.OBJ_TABLENAME,
					newHdsPrf.getProfile().profile().getProfileCode());

			hdsDataListObject.save(modify);
			//modify.commitDBUtilPool();

			DmsDocumentManagerExt dmMngr = new DmsDocumentManagerExt();
			LOCK_STATUS hdsLock = dmMngr.hdsLockedStatus(dataListKey);

			DMSObject newContentDBObject = new DMSObject(DmsStaticData.getInstance().getDmsTablesMap()
					.get(newContentTypeDBObject.getTableId()).getTableName(), newContentDkey);
			if (hdsLock == LOCK_STATUS.BYUSER)// LockedByUser
			{

				ArrayList<DBUtil.Field> fieldList = new ArrayList<DBUtil.Field>();
				fieldList.add(new Field(DmsMetaSearchDbObject.TABLE.HDSLST_DKEY, dataListKey));
				DmsMetaSearchDbObject metaSearch = new ObjectsFactory<DmsMetaSearchDbObject>(
						DmsMetaSearchDbObject.class, DmsMetaSearchDbObject.getDMSDBName(),
						DmsMetaSearchDbObject.TABLE.DB_TABLE_NAME).GetObject(fieldList,null);
				if (!(null != metaSearch && null != metaSearch.getDKEY() && !metaSearch.getDKEY().isEmpty())) {
					metaSearch = new DmsMetaSearchDbObject();
				}
				metaSearch.setHDSLST_DKEY(dataListKey);
				metaSearch.setCHKIN_METADATA(newContentDBObject.getJson().toString());
				metaSearch.setSEARCH_METADATA(newContentDBObject.getFullSearchString());
				metaSearch.save(modify);

				//modify.commitDBUtilPool();
				//long lEnd = System.currentTimeMillis();
				//modify.doJobOnCommit(lEnd - lBegin);
			} else {
				// TODO FROM TABLES MAP
				DmsDocumentManagerExt docMgr = new DmsDocumentManagerExt();
				docMgr.checkOutRecord(dataListKey, DMSService.DBName, newHdsPrf.getProfile(), newContentDBObject, modify);
				docMgr.checkInRecord(dataListKey, DMSService.DBName, newHdsPrf.getProfile(), "Major/Minor", "", modify);


			}
			modify.commitDBUtilPool();
			long lEnd = System.currentTimeMillis();
			modify.doJobOnCommit(lEnd - lBegin);


		} catch (Exception e) {
			if (modify != null)
				modify.rollBackDBUtilPool();
			throw new DMSException(DMS_ERROR.ERROR, e);
		} finally {
			modify.close();
		}
		// contentTypeAttachment.setAttribute(Table , value);

		// update hdsdatalist ... from hdsPrfCode to newHdsPrfCode
		// delete hdsPrf record from PRF[name]
		// delete connector Content Type Recod and deleteRecord

		// iNSERT INTO PRF[newHdsPrf]

		// add new contentType Record
		// add ContentType Data to connector table
	}
	
	public List<ESDocRevision> getDocRevisionList (String documentId, String typeVersion, DMSModifyFcts modify) throws Exception
	{
		List<ESDocRevision> docRevisionList = new ArrayList<ESDocRevision>();
		
		HdsDataListDbObject hdsObj = HdsDataListDbObject.getObject(documentId, modify);
		String objectProfile = StringUtils.EMPTY;
		String tableProfile = StringUtils.EMPTY;
		String objId = StringUtils.EMPTY;
		TableDesc prfTableDesc = null;
		DMSObject documentObject = null;
		ESDocAPI[] docAPIList = null;
		ESDocAPI docAPI = null;
		ESDocVersion docVersion = null; 
		String versionMaj= StringUtils.EMPTY;
		String versionMin= StringUtils.EMPTY;
				
		if(hdsObj!= null && hdsObj.exists())
		{
			objectProfile = hdsObj.getObjTablename();
			tableProfile = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(objectProfile).getTableId();
			prfTableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(tableProfile);
			objId = hdsObj.getObjDkey();
			documentObject = new DMSObject(prfTableDesc.getTableName(), objId);
			docAPIList = documentObject.getAttachedFiles(modify);
			if(docAPIList.length > 1)
			{
				//TODO
			}
			else
			{
				docAPI = docAPIList[0];
				
				for(ESDocRevision revision : docAPI.getRevisions())
				{
					docVersion = revision.getVersion();
					versionMaj = docVersion.getVersionMAJ();
					versionMin = docVersion.getVersionMIN();
					
					if ("MAJ".equals(typeVersion) && !versionMaj.equals("0") && versionMin.equals("0"))
					{
						docRevisionList.add(revision);
					}
					else if ("MIN".equals(typeVersion) && !versionMin.equals("0"))
					{
						docRevisionList.add(revision); 
					}
					else
					{
						docRevisionList.add(revision);
					}
				}
			}
			
		}
		 
		
		return docRevisionList;
	}
     
     /**
     * Get default Folder content type of node 
     * @param nodeId
     * @return
     * @throws DMSException
     */
    public DefaultFolderCTDbObject getContentTypesFolder(String nodeId) throws DMSException
     {
          /*
           * select DMS_CTTYPE_ATTACH.DKEY,DMS_CTTYPE_ATTACH.ATTACHMENT_TABLEID from DMS_CTTYPE_ATTACH where DMS_CTTYPE_ATTACH.HDS_DATALST_KEY=260
           */
          
          ObjectList<DefaultFolderCTDbObject> ContentTypeFolder = null;
          try
          {
               
               List<Field> vFieldsWhereDocumentId = new ArrayList<>();
               vFieldsWhereDocumentId.add(new Field(DefaultFolderCTDbObject.HDS_CT_TABLE.NODE_ID , nodeId , Types.NVARCHAR));
               
               StringBuffer queryBuffer = new StringBuffer();
               
               queryBuffer.append(DmsQueries.SELECT_EXPRESSION);
               queryBuffer.append(
                         MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DefaultFolderCTDbObject.HDS_CT_TABLE.TABLE_NAME , DmsQueries.STAR));
               
               queryBuffer.append(DmsQueries.FROM_EXPRESSION);
               queryBuffer.append(DefaultFolderCTDbObject.HDS_CT_TABLE.TABLE_NAME);
               
               queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DefaultFolderCTDbObject.HDS_CT_TABLE.TABLE_NAME ,
                         DefaultFolderCTDbObject.HDS_CT_TABLE.NODE_ID));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               
               ContentTypeFolder = new ObjectsFactory<DefaultFolderCTDbObject>(DefaultFolderCTDbObject.class , DBName ,
                         DefaultFolderCTDbObject.HDS_CT_TABLE.TABLE_NAME).listByStatment(queryBuffer.toString() , vFieldsWhereDocumentId,null);
               
               DefaultFolderCTDbObject contentType = new DefaultFolderCTDbObject();
               
               contentType.setAttribute(DefaultFolderCTDbObject.HDS_CT_TABLE.DKEY ,
                         ContentTypeFolder.get(0).getAttribute(DefaultFolderCTDbObject.HDS_CT_TABLE.DKEY));
               contentType.setAttribute(DefaultFolderCTDbObject.HDS_CT_TABLE.NODE_ID ,
                         ContentTypeFolder.get(0).getAttribute(DefaultFolderCTDbObject.HDS_CT_TABLE.NODE_ID));
               contentType.setAttribute(DefaultFolderCTDbObject.HDS_CT_TABLE.RECORD_KEY ,
                         ContentTypeFolder.get(0).getAttribute(DefaultFolderCTDbObject.HDS_CT_TABLE.RECORD_KEY));
               contentType.setAttribute(DefaultFolderCTDbObject.HDS_CT_TABLE.CONTENT_TYPE ,
                         ContentTypeFolder.get(0).getAttribute(DefaultFolderCTDbObject.HDS_CT_TABLE.CONTENT_TYPE));
               
               return contentType;
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.GetNodeContenTypeSelected , e);
          }
          
     }
     
     public String getContentTypeOrderQueryOfNode(long folderId, Map<String, String> orderMap)
     {
          StringBuffer queryBuffer = new StringBuffer();
          
          queryBuffer.append(DmsQueries.SELECT_EXPRESSION);
          queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME , DmsQueries.STAR));
          
          queryBuffer.append(DmsQueries.FROM_EXPRESSION);
          queryBuffer.append(DmsNodeContentTypeDbObject.TABLE.TABLE_NAME);
          queryBuffer.append(DmsQueries.JOIN);
          queryBuffer.append(DmsContentTypeObject.TABLE.TABLE_NAME);
          queryBuffer.append(DmsQueries.ON_EXPRESSION);
          queryBuffer.append(MessageFormat.format(DmsQueries.EQUAL_CRITERIA , 
        		  MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, DmsNodeContentTypeDbObject.TABLE.TABLE_NAME, DmsNodeContentTypeDbObject.TABLE.CONTENTTYPE_ID ) ,
        		  MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, DmsContentTypeObject.TABLE.TABLE_NAME, DmsContentTypeObject.TABLE.DKEY )));
          queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
          queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
        		  DmsContentTypeObject.TABLE.TYPE));
          queryBuffer.append(DmsQueries.NOT_EQUAL_EXPRESSION);
          queryBuffer.append("'"+CONTENT_OBJECT_TYPE.FOLDER+"'");
          queryBuffer.append(DmsQueries.SPACE);
          queryBuffer.append(DmsQueries.AND_EXPRESSION);
          
          queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsNodeContentTypeDbObject.TABLE.TABLE_NAME ,
                    DmsNodeContentTypeDbObject.TABLE.NODEID));
          queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
          
          queryBuffer.replace(queryBuffer.length() - 1 , queryBuffer.length() , String.valueOf(folderId));
          
          queryBuffer.append(DmsQueries.ORDER_EXPRESSION);
          
          Set<String> orderkeys = orderMap.keySet();
          for (String orderField : orderkeys)
          {
               queryBuffer.append(orderField);
               queryBuffer.append(DmsQueries.SPACE);
               queryBuffer.append(orderMap.get(orderField));
               queryBuffer.append(DmsQueries.COMMA);
               
          }
          
          queryBuffer.replace(queryBuffer.length() - 2 , queryBuffer.length() , "");
          
          return queryBuffer.toString();
          
     }
     
     public DmsFolderContentTypeViewObject getFolderContentTypeOfNode(String nodeId) throws DMSException
     {
          /* select * from DMSFOLDER_CTTYPE ,DMS_CTTYPE2 where DMSFOLDER_CTTYPE.CONTENT_TYPE=DMS_CTTYPE2.DKEY AND DMSFOLDER_CTTYPE.NODE_ID=? */
          
          try
          {
               
               List<Field> vFieldsWhereNodeId = new ArrayList<>();
               vFieldsWhereNodeId.add(new Field(DefaultFolderCTDbObject.HDS_CT_TABLE.NODE_ID , nodeId , Types.INTEGER));
               
               StringBuffer queryBuffer = new StringBuffer();
               
               queryBuffer.append(DmsQueries.SELECT_EXPRESSION);
               queryBuffer.append(DmsQueries.STAR);
               
               queryBuffer.append(DmsQueries.FROM_EXPRESSION);
               queryBuffer.append(DmsContentTypeObject.TABLE.TABLE_NAME);
               queryBuffer.append(DmsQueries.COMMA);
               queryBuffer.append(DefaultFolderCTDbObject.HDS_CT_TABLE.TABLE_NAME);
               
               queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
               
               /*
                * queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA ,DefaultFolderCTDbObject.HDS_CT_TABLE.TABLE_NAME , DefaultFolderCTDbObject.HDS_CT_TABLE.CONTENT_TYPE));
                */
               
               queryBuffer.append(MessageFormat.format(DmsQueries.EQUAL_CRITERIA ,
                         MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DefaultFolderCTDbObject.HDS_CT_TABLE.TABLE_NAME ,
                                   DefaultFolderCTDbObject.HDS_CT_TABLE.CONTENT_TYPE) ,
                         MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DmsContentTypeObject.TABLE.TABLE_NAME ,
                                   DmsContentTypeObject.TABLE.DKEY)));
               
               queryBuffer.append(DmsQueries.AND_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , DefaultFolderCTDbObject.HDS_CT_TABLE.TABLE_NAME ,
                         DefaultFolderCTDbObject.HDS_CT_TABLE.NODE_ID));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               
               FilteredTableDesc DMS_CTTYP2 = new FilteredTableDesc(new TableDesc(DBName , DmsContentTypeObject.TABLE.TABLE_NAME) , null);
               FilteredTableDesc DMSFOLDER_CTTYPE = new FilteredTableDesc(new TableDesc(DBName , DefaultFolderCTDbObject.HDS_CT_TABLE.TABLE_NAME) ,
                         null);
               List<FilteredTableDesc> filteredList = null;
               filteredList = new ArrayList<FilteredTableDesc>();
               filteredList.add(DMS_CTTYP2);
               filteredList.add(DMSFOLDER_CTTYPE);
               
               ViewsFactory<DmsFolderContentTypeViewObject> viewFactory = new ViewsFactory<DmsFolderContentTypeViewObject>(
                         DmsFolderContentTypeViewObject.class , DBName);
               ViewList<DmsFolderContentTypeViewObject> contentTypeList = viewFactory.list(queryBuffer.toString() , filteredList ,
                         vFieldsWhereNodeId, null);
               
               if (contentTypeList.size() >= 1)
                    
                    return contentTypeList.get(0);
               else
                    throw new DMSException(DMS_ERROR.GetContenTypeOfNode_Error);
               
          }
          catch (Exception e)
          {
               e.printStackTrace();
               throw new DMSException(DMS_ERROR.GetContenTypeOfNode_Error , e);
          }
          
     }
     
     /**
     * Add/Edit a new content Type 
     * @param contentTypeId
     * @param cttypeName
     * @param cttypeLabel
     * @param tableId
     * @param profileCode
     * @param type
     * @throws DMSException
     */
    public void createContentType(String contentTypeId, String cttypeName, String cttypeLabel, String tableId, String profileCode, String type, String mandatoryAttachment)
               throws DMSException
     {
          DmsContentTypeObject ctt = null;
          prfMngProfile prfMng = null;
          prfMngProfileHDS prfMngHDS = null;
          prfProfileAPI prf = null;
          try
          {
               
               prfMng = new prfMngProfile();
               prfMngHDS = new prfMngProfileHDS("hds");
               
               
               if (StringUtils.isEmpty(profileCode))
               {
                    if(CONTENT_OBJECT_TYPE.RECORD.equals(type))
                    {
                         prf = prfMng.createProfile(cttypeName , cttypeLabel , DMSService.DBName , DmsStaticData.getInstance().getDmsTablesMap().get(tableId).getTableName());
                    }
                    else
                    {
                         prf = prfMng.createProfile(cttypeName , cttypeLabel , DMSService.DBName , DmsStaticData.getInstance().getDmsTablesMap().get(tableId).getTableName());
                    }
                    prfMngHDS.createProfileService(prf.profile().getProfileCode() , prf.profile().getProfileDBTable());
               }
               else
               {
                    prf = new prfProfileAPI(profileCode);
               }
               
               if (contentTypeId.equals("new") || StringUtils.isEmpty(contentTypeId))
                    ctt = new DmsContentTypeObject();
               else
                    ctt = new DmsContentTypeObject(contentTypeId);
               
               ctt.setHDSProfile(prf.profile().getProfileCode());
               ctt.setTABLE_ID(DmsStaticData.getInstance().getDmsTablesMap().get(tableId).getTableKey());
               ctt.setNAME(cttypeName);
               ctt.setDESCRIPTION(cttypeLabel);
               ctt.setMandatoryAttachment(mandatoryAttachment);
               
               if (CONTENT_OBJECT_TYPE.FOLDER.equals(type))
                    ctt.setType(CONTENT_OBJECT_TYPE.FOLDER);
               else if (CONTENT_OBJECT_TYPE.DOCUMENT.equals(type))
                    ctt.setType(CONTENT_OBJECT_TYPE.DOCUMENT);
               else if (CONTENT_OBJECT_TYPE.RECORD.equals(type))
                    ctt.setType(CONTENT_OBJECT_TYPE.RECORD);
               else
                    throw new DMSException(DMS_ERROR.CONTENTTYPE_CREATE , DMSException.CreateErrorMessage("CouldNotCreateCtt"));
               ctt.save();
               AuditTrailDbObject.saveContentTypeTrail(DMSAuditTrailEnum.savemodifycontenttype.toString(), null, ctt.getID(), null);
               
          }
          catch (DMSException dmsException)
          {
               throw dmsException;
          }
          catch (Exception e)
          {
        	  e.printStackTrace();
               throw new DMSException(DMS_ERROR.ERROR , e);
          }
          finally
          {}
     }
     
    /**
     * Get Content Types Datatable
     * @param params
     * @return
     * @throws DMSException
     */
    public JSONObject getContentTypesGrid(clsParams params) throws DMSException
     {
          
          int totalNumberOfRecords = 0;
          int nbRecords = 0;
          JSONObject finalRet = new JSONObject();
          JSONObject retObject = new JSONObject();
          DBUtil dbUtil;
          try
          {
               TableDesc tbApi = new TableDesc(DMSService.DBName , DmsContentTypeObject.TABLE.TABLE_NAME);
               
               int column = Integer.valueOf(params.getParam("order[0][column]"));
               String orderBycolumnName = params.getParam("columns[" + column + "][data]");
               String dir = params.getParam("order[0][dir]");
               
               TreeMap<String, String[]> extraParams = null;
               if (column >= 2)
               {
                    
                    extraParams = new TreeMap<String, String[]>();
                    
                    extraParams.put("OrderBy" , new String[] {
                              orderBycolumnName });
                    extraParams.put("SortType" , new String[] {
                              dir });
                    extraParams.put("FieldList" , new String[] {
                              dir });
                    
               }

   			String searchValue = DataTablesParam.getSearchValue(params);
   			String filter = StringUtils.EMPTY;
   			

   		   if(searchValue != null && !searchValue.trim().isEmpty())
               {
                
   			   filter+=(DmsQueries.OPENING_BRACKET);

                dbUtil = new DBUtil(DMSService.DBName);
                for(EsDbField field : tbApi.getMinFields())
                {
                 filter+=(field.getName());
                       
                 filter+=(DmsQueries.LIKE);
                 if(dbUtil.getJDBCDriverInfo().isSqlServer())
                 {
               	  filter+=("N'%" + StringEscapeUtils.escapeSql(searchValue.trim()) + "%'"); 
                 }
                 else
                 {
               	  filter+=("'%" + StringEscapeUtils.escapeSql(searchValue.trim()) + "%'"); 
                 }
                 
                 filter+=(DmsQueries.OR_EXPRESSION);
                }
                
                filter = filter.substring(0, filter.length() - DmsQueries.OR_EXPRESSION.length() );
                filter+=(DmsQueries.CLOSING_BRACKET);
               }               
               
               String resJson = DMSGetData.getTableXMLData(DmsContentTypeObject.TABLE.TABLE_NAME , filter , params , extraParams , false , null);
               
               JSONObject xmlJson = XML.toJSONObject(resJson.trim());
               System.out.println(xmlJson.toString());
               String currtotalNumberOfRecords = xmlJson.getJSONObject(DmsContentTypeObject.TABLE.TABLE_NAME).get("RecordCount").toString();
               totalNumberOfRecords = Integer.valueOf(totalNumberOfRecords) + Integer.valueOf(currtotalNumberOfRecords);
               
               nbRecords = Integer.valueOf(xmlJson.getJSONObject(DmsContentTypeObject.TABLE.TABLE_NAME).get("NumberOfRecords").toString());
               
               JSONArray records = new JSONArray();
               if (nbRecords != 0)
               {
                    if (nbRecords > 1)
                         records = xmlJson.getJSONObject(DmsContentTypeObject.TABLE.TABLE_NAME).getJSONArray("record");
                    else
                    {
                         
                         records.put(xmlJson.getJSONObject(DmsContentTypeObject.TABLE.TABLE_NAME).getJSONObject("record"));
                    }
               }
               
               if (nbRecords > 0)
               {
                    for (int recordNb = 0; recordNb < records.length(); recordNb++)
                    {
                         retObject = new JSONObject();
                         for (String field : tbApi.getAllFieldsCollection())
                         {
                              if (records.getJSONObject(recordNb).has(field))
                                   if (records.getJSONObject(recordNb).getJSONObject(field).has("content"))
                                   {
                                        
                                        retObject.put(field , records.getJSONObject(recordNb).getJSONObject(field).getString("content"));
                                        
                                   }
                                   else
                                   {
                                        
                                        retObject.put(field , "");
                                        
                                   }
                         }

                         if (retObject.get(DmsContentTypeObject.TABLE.DKEY)
                                   .equals(dmsService.getParamValue(ParameterNames.NODE_DEFAULT_CONTENT_TYPE , "1"))
                                   && retObject.get(DmsContentTypeObject.TABLE.HDSProfile).equals(
                                 		  dmsService.getParamValue(ParameterNames.DEFAULT_PROFILE , "1")))
                         {
                                   retObject.put("isDefaultDocument" , true);
                         }
                         
                         if (retObject.get(DmsContentTypeObject.TABLE.DKEY).equals(
                        		 dmsService.getParamValue(ParameterNames.NODE_DEFAULT_FOLDER_CONTENT_TYPE , "1")))
                         {
                              retObject.put("isDefaultFolder" , true);
                         }
                         /*********
                          * By KVA                         
                          *********/
                         if (retObject.get(DmsContentTypeObject.TABLE.DKEY)
                                 .equals(dmsService.getParamValue("nodeDefault_Record_ContentTypeId" , "1")) 
                                 && retObject.get(DmsContentTypeObject.TABLE.HDSProfile).equals(
                                 		dmsService.getParamValue("DmsDefaultRecordContentTypeProfile" , "1")))
                         {
                                 retObject.put("isDefaultRecord" , true);
                       }
                         finalRet.append("aaData" , retObject);
                    }
                    
               }
               
               if (nbRecords == 0)
               {
                    finalRet.put("aaData" , new JSONObject());
                    finalRet.put("iTotalRecords" , nbRecords);
                    finalRet.put("iTotalDisplayRecords" , totalNumberOfRecords);
               }
               
               finalRet.put("iTotalRecords" , nbRecords);
               finalRet.put("iTotalDisplayRecords" , totalNumberOfRecords);
               
               return finalRet;
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.CONTENTTYPE_GET , e);
          }
          finally
          {}
     }
     
     /**
     * delete  content type (check if it's not the default)
     * @param contentTypeId
     * @return
     * @throws Exception
     */
    public boolean deleteContentType(String contentTypeId) throws Exception
     {
          
          DmsContentTypeObject contentTypeObj = new DmsContentTypeObject(contentTypeId);
          Vector<String> usedNodeVector = new Vector<String>(); 
          
          String hdsProfile = contentTypeObj.getHdsprofile();
          
          if (contentTypeObj.getType().equals(CONTENT_OBJECT_TYPE.DOCUMENT))
          {
               if (contentTypeObj.getHdsprofile()
                         .equals(dmsService.getParamValue(ParameterNames.DEFAULT_PROFILE , "1"))
                         && contentTypeId.equals(dmsService.getParamValue(ParameterNames.NODE_DEFAULT_CONTENT_TYPE , "1")))
               {
                    
                    return false;
               }
               else if(!isCttypeUsed(contentTypeObj.getID(), usedNodeVector) && deletePRFHDSProfile(hdsProfile) && deletePRFProfile(hdsProfile))
               {
/*            	   String hdsProfile = contentTypeObj.getHdsprofile();
            	   prfProfileAPI prfProfile = new prfProfileAPI(hdsProfile);
            	   prfProfileHDSAPI prfProfileHds = new prfProfileHDSAPI(serviceList.STR_HDS, hdsProfile);
            	   prfProfile.*/
                    contentTypeObj.delete();
                    return true;
               }
               else
               {
            	   return false;
               }
               
          }
          else if (contentTypeObj.getType().equals(CONTENT_OBJECT_TYPE.RECORD))
          {
              if (contentTypeObj.getHdsprofile()
                        .equals(dmsService.getParamValue("DmsDefaultRecordContentTypeProfile" , "1"))
                        && contentTypeId.equals(dmsService.getParamValue("nodeDefault_Record_ContentTypeId" , "1")))
              {
                   
                   return false;
              }
              else if(!isCttypeUsed(contentTypeObj.getID(), usedNodeVector) && deletePRFHDSProfile(hdsProfile) && deletePRFProfile(hdsProfile))
              {
                   contentTypeObj.delete();
                   return true;
              }
              else
              {
           	   return false;
              }
              
         }
          else if (contentTypeObj.getType().equals(CONTENT_OBJECT_TYPE.FOLDER))
          {
               if (contentTypeId.equals(dmsService.getParamValue("nodeDefault_folder_ContentTypeid" , "1")))
               {
            	   return false;
               }
               else if(!isCttypeUsed(contentTypeObj.getID(), usedNodeVector) && deletePRFHDSProfile(hdsProfile) && deletePRFProfile(hdsProfile))
               {
                    contentTypeObj.delete();
                    return true;
               }
               else
               {
            	   return false;
               }
               
          }
          else
          {
               throw new DMSException(DMS_ERROR.SET_CONTENTTYPE_DEFAULT , DMSException.CreateErrorMessage("Error In Set Default"));
          }
          
     }
    
    private boolean isCttypeUsed(String cttypeId, Vector<String> nodeList) throws DMSException
    {
    	
    	String query = "SELECT T2.NAME FROM DMSNODE_CTTYPE2 T1, HDSNODE T2 WHERE T1.NODE_ID = T2.DKEY AND T1.CONTENTTYPE_ID = "+cttypeId;
    	Vector<String> v = SqlTool.selectFirstColumnToVector("DMS", query);
    	if(v!= null)
    		nodeList.addAll(v);
    	
    	if(!nodeList.isEmpty())
    	{
    		throw new DMSException(MessageFormat.format("The content type is used by the following nodes {0}", MiscTool.collectionToString(nodeList, ",")));
    	}
    	else
    	{
    		return false;	
    	}
    	    	
    }
    
    
    private boolean deletePRFHDSProfile(String hdsProfileCode) throws DMSException
    {

        try {
        	RightManager rightManager = prfTools.getPRFService().getRightManager();
        	Actor acteur = new Actor("user", CurrentESSession.getUserCode());
            RightItem droit = new RightItem(prfTools.getPRFService().getServiceName(),
                                            RightItem.STR_DEFAULT_VALUE,
                                            RightItem.STR_DEFAULT_VALUE,
                                            RightItem.L_DEFAULT_VALUE,
                                            RightItem.STR_DEFAULT_VALUE,
                                            new Boolean(true),
                                            "PROFILES.MANAGE");        	
			if (rightManager.isActorRightTrue(acteur, droit)) {
				long lBegin = System.currentTimeMillis();
				prfProfileServiceAPI objProfileService;
				objProfileService = prfFactory.getProfileServiceAPIInstance("DMS",serviceList.STR_HDS,hdsProfileCode);
				prfMngProfileService objMngProfileService;
				objMngProfileService = prfFactory.getMngProfileServiceInstance("DMS",serviceList.STR_HDS);
				boolean bRes = objMngProfileService.deleteProfileService(objProfileService,false);
				return bRes;
			}
			else
			{
				return false;	
			}
		} catch (Exception e) {
			throw new DMSException("The content type is in use");
		}
    	
    }
    
    private boolean deletePRFProfile(String hdsProfileCode) throws DMSException
    {

        try {
            RightManager rightManager = prfTools.getPRFService().getRightManager();
            Actor acteur = new Actor("user", CurrentESSession.getUserCode());
            RightItem droit = new RightItem(prfTools.getPRFService().getServiceName(),
                                            RightItem.STR_DEFAULT_VALUE,
                                            RightItem.STR_DEFAULT_VALUE,
                                            RightItem.L_DEFAULT_VALUE,
                                            RightItem.STR_DEFAULT_VALUE,
                                            new Boolean(true),
                                            "PROFILES.MANAGE");
            if (rightManager.isActorRightTrue(acteur, droit)) {
                long lBegin = System.currentTimeMillis();
                prfProfileAPI objProfile;
                objProfile = new prfProfileAPI("DMS", hdsProfileCode);
                prfMngProfile objProfileMng;
                objProfileMng = new prfMngProfile("DMS");
                boolean bRes = objProfileMng.deleteProfile(objProfile,false);
                return bRes;
            } else {
            	return false;
            }
        } catch (Exception e) {
        	throw new DMSException("The content type is in use");
        }
    	
    }    
     
     /**
     * Set Default Content Type 
     * @param contentTypeId
     * @throws Exception
     */
    public void setDefaultContentType(String contentTypeId) throws Exception
     {
          
          DmsContentTypeObject contentTypeObj = new DmsContentTypeObject(contentTypeId);
          
          if (contentTypeObj.getType().equals(CONTENT_OBJECT_TYPE.DOCUMENT))
          {
               if (!contentTypeObj.getHdsprofile()
                         .equals(dmsService.getParamValue(ParameterNames.DEFAULT_PROFILE , "1"))
                         && !contentTypeId.equals(dmsService.getParamValue(ParameterNames.NODE_DEFAULT_CONTENT_TYPE , "1")))
               {
                    
                    ((DMSService) clsStaticData.getService(DMSService.DMS_SERVICE_NAME)).setParamValue(ParameterNames.DEFAULT_PROFILE ,
                              contentTypeObj.getHdsprofile());
                    ((DMSService) clsStaticData.getService(DMSService.DMS_SERVICE_NAME)).setParamValue(ParameterNames.NODE_DEFAULT_CONTENT_TYPE , contentTypeId);
                    
               }
               
          }
          else if (contentTypeObj.getType().equals(CONTENT_OBJECT_TYPE.FOLDER))
          {
               if (!contentTypeId.equals(dmsService.getParamValue(ParameterNames.NODE_DEFAULT_FOLDER_CONTENT_TYPE , "1")))
               {
                    ((DMSService) clsStaticData.getService(DMSService.DMS_SERVICE_NAME)).setParamValue(ParameterNames.NODE_DEFAULT_FOLDER_CONTENT_TYPE ,
                              contentTypeId);
               }
          }
          /************
           * By KVA 
           ************/
          else if (contentTypeObj.getType().equals(CONTENT_OBJECT_TYPE.RECORD))
          {
        	  if (!contentTypeObj.getHdsprofile()
                      .equals(dmsService.getParamValue("DmsDefaultRecordContentTypeProfile" , "1"))
                      && !contentTypeId.equals(dmsService.getParamValue("nodeDefault_Record_ContentTypeId" , "1")))
            {
                 
                 ((DMSService) clsStaticData.getService(DMSService.DMS_SERVICE_NAME)).setParamValue("DmsDefaultRecordContentTypeProfile" ,
                           contentTypeObj.getHdsprofile());
                 ((DMSService) clsStaticData.getService(DMSService.DMS_SERVICE_NAME)).setParamValue("nodeDefault_Record_ContentTypeId" , contentTypeId);
                 
            }
          }
          else
          {
               throw new DMSException(DMS_ERROR.SET_CONTENTTYPE_DEFAULT , DMSException.CreateErrorMessage("Error In Set Default"));
          }
          
     }

     /**
     * Get ContentType of profile
     * @param profileCode
     * @return
     * @throws Exception
     */
    public DmsContentTypeObject getContentTypeByProfile(String profileCode) throws Exception
     {
          ArrayList<Field> vFieldsWherePropNodeId = new ArrayList<>();
          vFieldsWherePropNodeId.add(new Field(DmsContentTypeObject.TABLE.HDSProfile , profileCode , Types.VARCHAR));
          DmsContentTypeObject dmsObj = new ObjectsFactory<DmsContentTypeObject>(DmsContentTypeObject.class , DBName ,
                    DmsContentTypeObject.TABLE.TABLE_NAME).GetObject(vFieldsWherePropNodeId,null);
          
          return dmsObj;
          
          
     }

     /**
     * get All record content types 
     * @return
     * @throws Exception
     */
	public ObjectList<DmsContentTypeObject> getAllRecordContentTypes() throws Exception
     {
          ArrayList<Field> vFieldsWherePropNodeId = new ArrayList<>();
          vFieldsWherePropNodeId.add(new Field(DmsContentTypeObject.TABLE.TYPE , DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD , Types.VARCHAR));
          ObjectList<DmsContentTypeObject> dmsObj = new ObjectsFactory<DmsContentTypeObject>(DmsContentTypeObject.class , DBName ,
                    DmsContentTypeObject.TABLE.TABLE_NAME).list(null , vFieldsWherePropNodeId,null);
          
          return dmsObj;
     }
     
}
