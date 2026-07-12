package es.cls.hds;

import es.cls.bam.bamTools;
import es.cls.control.ControlGeneric;
import es.cls.core.HashtableParams;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.LockManager;
import es.cls.core.db.Record.StructRcd;
import es.cls.core.db.TableDesc;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.db.lockrec.DBLock;
import es.cls.core.db.lockrec.DBLock.RecordLock;
import es.cls.core.db.trigger.TriggerDispatcher;
import es.cls.core.fs.FileUtil;
import es.cls.core.search.sql.ESASQL;
import es.cls.core.search.sql.ESASQL.field;
import es.cls.core.search.sql.ESASQL.record;
import es.cls.core.search.sql.ESASQL.result;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESException;
import es.cls.core.tools.MiscTool;
import es.cls.core.tools.SqlTool;
import es.cls.core.tools.xml.clsJDOM;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.hds.prf.prfProfileHDSAPI;
import es.cls.prf.PRFService;
import es.cls.prf.prfFactory;
import es.cls.prf.prfProfileAPI;
import es.cls.prf.prfProfileAPI.candidateProfile;
import es.cls.prf.prfProfileServiceAPI.candidateProfileService;
import es.cls.prf.prfTools;
import es.cls.sis.IncIndexManager.Operation;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.cls.uri.driver.ESPRF;
import es.cls.uri.driver.HDS;
import es.face.hds.ESAFolders;
import es.face.hds.ESAFolders.node;
import esnet.cls.sync.log.HDSEventLogger;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Stack;
import java.util.StringTokenizer;
import java.util.Vector;
import org.apache.log4j.Category;
import org.apache.mahout.math.Arrays;
import org.jdom.CDATA;
import org.jdom.Element;

public class HdsTrVw
{
     private static final String           SELECT              = "SELECT ";
     private static final String           WHERE               = " WHERE ";
     private static final String           FROM                = " FROM ";
     private static final String           LABELATTRIBUTE      = "Label";
     private static final String           LABEL_ATTRIBUTE     = "Label_";
     private static final String           NODEIDATTRIBUTE     = "NodeId";
     private static final String           LINKIDATTRIBUTE     = "LinkId";
     private static final String           LABELCODE_ATTRIBUTE = "LabelCode_";
     private static final String           ASC                 = " ASC";
     private static final String           DESC                = " DESC";
     private Map<String, prfProfileHDSAPI> hshPrfs;
     private String                        sHdsDBName;
     private String                        sUserCode;
     private boolean                       nodeFiler;
     private long                          rootID;
     private String                        sSqlWhereRight;
     private String                        sSqlObjWhereRight;
     private LockManager                   lckmng;
     private hdsParams                     hdsParamsObj;
     private boolean                       bPublishMode;
     private boolean                       bNodeLstMode;
     private boolean                       bGetObjectMode;
     private String                        sNodeSortArg;
     private boolean                       bNodeSortAsc;
     private String                        sObjSortArg;
     private boolean                       bObjSortAsc;
     private int                           iDupliqAttrNode;
     private boolean                       bRightToAdd;
     private String                        sObjectLstFilter;
     private String                        sObjectLstLblFilter;
     private boolean                       bRightUnion;
     private boolean                       bDefaultRight;
     private String                        sFieldsList;
     private clsParams                     objParams;
     
     protected class StructSeek
     {
          private long    lReadChildren;
          private long    lDispChildren;
          private long    lCount;
          private boolean bLast;
          
          public StructSeek()
          {
          }
          
          public long getlReadChildren()
          {
               return this.lReadChildren;
          }
          
          public void setlReadChildren(long lReadChildren)
          {
               this.lReadChildren = lReadChildren;
          }
          
          public long getlDispChildren()
          {
               return this.lDispChildren;
          }
          
          public void setlDispChildren(long lDispChildren)
          {
               this.lDispChildren = lDispChildren;
          }
          
          public long getlCount()
          {
               return this.lCount;
          }
          
          public void setlCount(long lCount)
          {
               this.lCount = lCount;
          }
          
          public boolean isbLast()
          {
               return this.bLast;
          }
          
          public void setbLast(boolean bLast)
          {
               this.bLast = bLast;
          }
     }
     
     public class Tree
     {
          private List<Tree>                 vectNodesChildren;
          private List<HdsTrVw.StructObject> vectObjectsChildren;
          private hdsNode.structNode         node;
          protected long                     firstIndice;
          protected long                     count;
          protected long                     totalChildren;
          protected long                     next;
          protected long                     realCount;
          protected boolean                  end;
          
          public Tree(hdsNode.structNode nodeArg)
          {
               this.vectNodesChildren = null;
               this.vectObjectsChildren = null;
               this.node = nodeArg;
          }
          
          public hdsNode.structNode getNode()
          {
               return this.node;
          }
          
          public List<Tree> getNodesChildren()
          {
               return this.vectNodesChildren;
          }
          
          private void addNodeChild(Tree nodetree)
          {
               if (this.vectNodesChildren == null)
               {
                    this.vectNodesChildren = new Vector();
               }
               this.vectNodesChildren.add(nodetree);
          }
          
          public List<HdsTrVw.StructObject> getObjectsChildren()
          {
               return this.vectObjectsChildren;
          }
          
          private void addObjectChild(HdsTrVw.StructObject childObj)
          {
               if (this.vectObjectsChildren == null)
               {
                    this.vectObjectsChildren = new Vector();
               }
               this.vectObjectsChildren.add(childObj);
          }
          
          public int hasNodeChild()
          {
               int iReturn = -1;
               if (this.vectNodesChildren != null)
               {
                    iReturn = this.vectNodesChildren.size();
               }
               return iReturn;
          }
          
          public int hasObjectChild()
          {
               int iReturn = -1;
               if (this.vectObjectsChildren != null)
               {
                    iReturn = this.vectObjectsChildren.size();
               }
               return iReturn;
          }
          
          public void setInfoPage(long lFirstIndice, long lCount, long lTotalChildren, long lNext, long lRealCount, boolean bEnd)
          {
               this.firstIndice = lFirstIndice;
               this.count = lCount;
               this.totalChildren = lTotalChildren;
               this.next = lNext;
               this.realCount = lRealCount;
               this.end = bEnd;
          }
     }
     
     public class StructObject
     {
          private String name;
          private String id;
          private String dateCreat;
          private String dateModif;
          private String dbName;
          private String tableName;
          private String rcdKey;
          
          private StructObject(String sId, String sName, String sDateCreate, String sDateModif)
          {
               this.name = sName;
               this.id = sId;
               this.dateCreat = sDateCreate;
               this.dateModif = sDateModif;
               this.dbName = null;
               this.tableName = null;
               this.rcdKey = null;
          }
          
          private void setURI(String sDBName, String sTableName, String sRcdKey)
          {
               this.dbName = sDBName;
               this.tableName = sTableName;
               this.rcdKey = sRcdKey;
          }
          
          public String getName()
          {
               return this.name;
          }
          
          public String getId()
          {
               return this.id;
          }
          
          public String getDateCreat()
          {
               return this.dateCreat;
          }
          
          public String getDateModif()
          {
               return this.dateModif;
          }
          
          public String getDBName()
          {
               return this.dbName;
          }
          
          public String getTableName()
          {
               return this.tableName;
          }
          
          public String getRcdKey()
          {
               return this.rcdKey;
          }
          
          private boolean isValidIdAndName()
          {
               return (this.id != null) && (this.name != null);
          }
          
          private boolean isValidDbNameAndTblName()
          {
               return (this.dbName != null) && (this.tableName != null);
          }
          
          private boolean isValid()
          {
               return (isValidIdAndName()) && (isValidDbNameAndTblName()) && (this.rcdKey != null);
          }
          
          protected ESURI getURI()
          {
               ESURI uriReturn = null;
               if (isValid())
               {
                    try
                    {
                         uriReturn = URISolver.resolve(ESDB.toURI(this.dbName , this.tableName , this.rcdKey));
                         uriReturn.isValid();
                    }
                    catch (Exception e)
                    {
                         clsStaticData.tra.error(e.getMessage() , e);
                         uriReturn = null;
                    }
               }
               return uriReturn;
          }
     }
     
     public HdsTrVw(String sUserCodeArg, String sHdsDBName)
     {
          init(sUserCodeArg , sHdsDBName);
     }
     
     protected void init(String sUserCodeArg, String sHdsDBName)
     {
          this.hshPrfs = new HashMap();
          this.rootID = -1L;
          this.sSqlWhereRight = "";
          this.sSqlObjWhereRight = "";
          this.sHdsDBName = sHdsDBName;
          
          this.sUserCode = sUserCodeArg;
          
          this.lckmng = LockManager.getInstance();
          this.hdsParamsObj = new hdsParams(this.sHdsDBName);
          
          this.sObjectLstFilter = null;
          this.sObjectLstLblFilter = null;
          this.bRightToAdd = true;
          this.bPublishMode = false;
          this.bNodeLstMode = true;
          this.bGetObjectMode = true;
          this.sNodeSortArg = "HDSNODE.DKEY";
          this.bNodeSortAsc = false;
          this.sObjSortArg = "HDSDATALST.NUMORDER";
          this.bObjSortAsc = true;
          this.iDupliqAttrNode = -1;
          this.nodeFiler = hdsTools.getHDSService().getParamBoolValue("hdsNodeFilter" , false);
          this.bRightUnion = this.hdsParamsObj.getIncRight();
          this.bDefaultRight = this.hdsParamsObj.getDefaultRight(this.sUserCode);
     }
     
     public String getHdsDBName()
     {
          return this.sHdsDBName;
     }
     
     public boolean getDefaultRight()
     {
          return this.bDefaultRight;
     }
     
     public boolean getObjMode()
     {
          return this.bGetObjectMode;
     }
     
     public boolean getNodeLstMode()
     {
          return this.bNodeLstMode;
     }
     
     public boolean getNodeSortAsc()
     {
          return this.bNodeSortAsc;
     }
     
     public boolean getPublishMode()
     {
          return this.bPublishMode;
     }
     
     public boolean getRightUnion()
     {
          return this.bRightUnion;
     }
     
     public hdsParams getHdsParamsObj()
     {
          return this.hdsParamsObj;
     }
     
     public String getNodeSortArg()
     {
          return this.sNodeSortArg;
     }
     
     public String getUserCode()
     {
          return this.sUserCode;
     }
     
     private prfProfileHDSAPI getHDSProfile(String sPrfUri) throws SQLException, ESException, Exception
     {
          prfProfileHDSAPI prfHDSReturn = null;
          if ((sPrfUri != null) && (!"".equals(sPrfUri)))
          {
               ESPRF prfUri = new ESPRF(sPrfUri);
               prfHDSReturn = getHDSProfile(prfUri);
          }
          return prfHDSReturn;
     }
     
     private prfProfileHDSAPI getHDSProfile(ESPRF prfUri) throws SQLException, ESException, Exception
     {
          String sPrfHshKeyCode = "CODE" + prfUri.getPart(4);
          prfProfileHDSAPI prfHDSReturn = (prfProfileHDSAPI) this.hshPrfs.get(sPrfHshKeyCode);
          if (prfHDSReturn == null)
          {
               prfHDSReturn = (prfProfileHDSAPI) prfFactory.getProfileServiceAPIInstance(prfUri.getPart(3) ,
                         hdsTools.getHDSService().getServiceName() , prfUri.getPart(4));
               String sPrfHshKeyId = String.valueOf("ID" + prfHDSReturn.profileService().getId());
               this.hshPrfs.put(sPrfHshKeyCode , prfHDSReturn);
               this.hshPrfs.put(sPrfHshKeyId , prfHDSReturn);
          }
          return prfHDSReturn;
     }
     
     private prfProfileHDSAPI getHDSProfile(long lProfileId) throws Exception
     {
          String sPrfHshKeyId = String.valueOf("ID" + lProfileId);
          prfProfileHDSAPI prfHDSReturn = (prfProfileHDSAPI) this.hshPrfs.get(sPrfHshKeyId);
          if (prfHDSReturn == null)
          {
               prfHDSReturn = (prfProfileHDSAPI) prfFactory.getProfileServiceAPIInstance(prfTools.getPRFService().getPrfDBName() , lProfileId ,
                         hdsTools.getHDSService().getServiceName());
               String sPrfHshKeyCode = "CODE" + prfHDSReturn.profileService().getPrfServProfileCode();
               this.hshPrfs.put(sPrfHshKeyCode , prfHDSReturn);
               this.hshPrfs.put(sPrfHshKeyId , prfHDSReturn);
          }
          return prfHDSReturn;
     }
     
     public void close()
     {
          if ((this.hshPrfs != null) && (!this.hshPrfs.isEmpty()))
          {
               this.hshPrfs.clear();
          }
     }
     
     protected void finalize() throws Throwable
     {
          try
          {
               close();
          }
          finally
          {
               super.finalize();
          }
     }
     
     public void setFieldList(String sFieldList)
     {
          this.sFieldsList = sFieldList;
     }
     
     public void setParams(clsParams params)
     {
          this.objParams = params;
     }
     
     public void setObjLstFilter(String sObjLstFilter)
     {
          this.sObjectLstFilter = sObjLstFilter;
          if (this.sObjectLstFilter != null)
          {
               this.sObjectLstFilter = this.sObjectLstFilter.trim();
          }
     }
     
     public void setObjLstLblFilter(String sObjLstLblFilter)
     {
          this.sObjectLstLblFilter = sObjLstLblFilter;
          if (this.sObjectLstLblFilter != null)
          {
               this.sObjectLstLblFilter = this.sObjectLstLblFilter.trim();
          }
     }
     
     public void setPublishMode(boolean bPublishModeArg)
     {
          this.bPublishMode = bPublishModeArg;
     }
     
     public void setNodeLstMode(boolean bNodeLstModeArg)
     {
          this.bNodeLstMode = bNodeLstModeArg;
     }
     
     public void setObjMode(boolean bGetObjMode)
     {
          this.bGetObjectMode = bGetObjMode;
     }
     
     public void setRightAddMode(boolean bRightAdd)
     {
          this.bRightToAdd = bRightAdd;
     }
     
     public boolean getRightAddMode()
     {
          return this.bRightToAdd;
     }
     
     public void setDupliqAttrMode(int iDupliqMode)
     {
          this.iDupliqAttrNode = iDupliqMode;
     }
     
     public void setArgSortNode(String sArgName, boolean bAsc)
     {
          if ((sArgName != null) && (!"".equals(sArgName)))
          {
               this.sNodeSortArg = sArgName;
          }
          else
          {
               this.sNodeSortArg = "HDSNODE.NAME";
          }
          this.bNodeSortAsc = bAsc;
     }
     
     public void setArgSortObject(String sArgName, boolean bAsc)
     {
          if ((sArgName != null) && (!"".equals(sArgName)))
          {
               this.sObjSortArg = sArgName;
          }
          else
          {
               this.sObjSortArg = "HDSDATALST.NUMORDER";
          }
          this.bObjSortAsc = bAsc;
     }
     
     private boolean eltReturnOK(Element elt)
     {
          boolean bReturn = false;
          if ("OK".equals(elt.getText()))
          {
               bReturn = true;
          }
          return bReturn;
     }
     
     protected void addSpecificNodeInfos(hdsNode.nodeSystAttr nodeattr, Element eltNode)
     {
          if ((nodeattr != null) && (eltNode != null))
          {}
     }
     
     protected void addSpecificElementInfos(String sLinkId, Element eltObj)
     {
          if ((sLinkId != null) && (eltObj != null))
          {}
     }
     
     protected boolean nodeFilter(hdsNode.nodeSystAttr sysattr)
     {
          boolean bReturn = false;
          DBUtil dbHds = null;
          ResultSet rs = null;
          try
          {
               String datauri = sysattr.DataURI();
               if ((this.nodeFiler) && (sysattr != null) && (datauri.length() > 0) && (!"-1".equals(datauri)))
               {
                    ESURI uri = URISolver.resolve(sysattr.DataURI());
                    if ((uri instanceof ESDB))
                    {
                         ESDB nodeuri = (ESDB) uri;
                         String sDBName = nodeuri.getPart(3);
                         String sTableName = nodeuri.getPart(4);
                         String sRecordKey = nodeuri.getPart(5);
                         dbHds = new DBUtil(this.sHdsDBName);
                         TableDesc tdesc = new TableDesc(sDBName , sTableName);
                         
                         StringBuffer buf = new StringBuffer();
                         buf.append("SELECT ").append(tdesc.getUKField()).append(" FROM ").append(tdesc.getTableName()).append(" WHERE ")
                                   .append(tdesc.getUKField()).append(" = ?");
                         if (hdsTools.getFilteredQuery(sDBName , sTableName , buf , this.sObjectLstFilter , this.objParams))
                         {
                              List<DBUtil.Field> vFieldsWhere = new ArrayList();
                              if (tdesc.isNumeric(tdesc.getUKField()))
                              {
                                   vFieldsWhere.add(new DBUtil.Field(tdesc.getUKField() , sRecordKey , 2));
                              }
                              else
                              {
                                   vFieldsWhere.add(new DBUtil.Field(tdesc.getUKField() , sRecordKey));
                              }
                              rs = dbHds.execQueryPrepareStatement(tdesc.getTableName() , buf.toString() , vFieldsWhere);
                              if ((rs != null) && (rs.next()))
                              {
                                   bReturn = true;
                              }
                         }
                         else
                         {
                              bReturn = true;
                         }
                    }
                    else if (sysattr != null)
                    {
                         bReturn = true;
                    }
               }
               else
               {
                    bReturn = true;
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.close(dbHds);
               DBUtil.closeRS(rs);
          }
          return bReturn;
     }
     
     public long getRootId()
     {
          if (this.rootID == -1L)
          {
               this.rootID = hdsTools.getRootId(this.sHdsDBName);
          }
          return this.rootID;
     }
     
     private String caseTag(String strTagToModify, int caseTagName)
     {
          String strReturn;
          switch (caseTagName) {
               case 1:
                    strReturn = strTagToModify.toLowerCase();
                    break;
               case 2:
                    strReturn = strTagToModify.toUpperCase();
                    break;
               default:
                    strReturn = strTagToModify;
          }
          return strReturn;
     }
     
     protected String getClauseRight()
     {
          List<DBUtil.Field> vFieldsWhere = new ArrayList();
          return getClauseRight(vFieldsWhere);
     }
     
     protected String getClauseRight(List<DBUtil.Field> vFieldsWhere)
     {
          if (("".equals(this.sSqlWhereRight)) || (vFieldsWhere.isEmpty()))
          {
               this.sSqlWhereRight = hdsTools.getNodeClauseRight(this.sUserCode , vFieldsWhere);
          }
          return this.sSqlWhereRight;
     }
     
     /**
      * @deprecated
      */
     protected String getClauseRight(Vector<DBUtil.Field> vFieldsWhere)
     {
          if (("".equals(this.sSqlWhereRight)) || (vFieldsWhere.isEmpty()))
          {
               this.sSqlWhereRight = hdsTools.getNodeClauseRight(this.sUserCode , vFieldsWhere);
          }
        
          return this.sSqlWhereRight;
     }
     
     protected String getObjClauseRight()
     {
          if ("".equals(this.sSqlObjWhereRight))
          {
               this.sSqlObjWhereRight = hdsTools.getObjectClauseRight(this.sUserCode);
          }
          return this.sSqlObjWhereRight;
     }
     
     protected String getObjClauseRight(List<DBUtil.Field> vFieldsWhere)
     {
          if (("".equals(this.sSqlObjWhereRight)) || (vFieldsWhere.isEmpty()))
          {
               this.sSqlObjWhereRight = hdsTools.getObjectClauseRight(this.sUserCode , vFieldsWhere);
          }
          return this.sSqlObjWhereRight;
     }
     
     /**
      * @deprecated
      */
     protected String getObjClauseRight(Vector<DBUtil.Field> vFieldsWhere)
     {
          if (("".equals(this.sSqlObjWhereRight)) || (vFieldsWhere.isEmpty()))
          {
               this.sSqlObjWhereRight = hdsTools.getObjectClauseRight(this.sUserCode , vFieldsWhere);
          }
          return this.sSqlObjWhereRight;
     }
     
     private String translate(String sString)
     {
          String sReturn = sString;
          if (this.hdsParamsObj.getTranslate())
          {
               sReturn = ESATools.translate(sString);
          }
          return sReturn;
     }
     
     protected Element addDOMElementNode(hdsNode.nodeSystAttr nodeattr, boolean bIsNodeLst, int iCaseTagName)
     {
          String strTagNameTmp = caseTag("Node" , iCaseTagName);
          Element eltReturn = new Element(strTagNameTmp);
          eltReturn.setAttribute("Name" , strTagNameTmp + String.valueOf(nodeattr.NodeID()));
          
          /*sh name of the categories en or arabic was the else part*/
          String sTrLabel = "";
          if(CurrentESSession.getPreferedUserLanguage() != null && "AR".equalsIgnoreCase(CurrentESSession.getPreferedUserLanguage())){
        	  sTrLabel = SqlTool.selectOneString("DMS", "select NAME_AR from HDSNODE where dkey = " + nodeattr.NodeID());
        	  if("null".equals(sTrLabel) || "".equals(sTrLabel))
        		  sTrLabel = translate(nodeattr.Name());
          }
          else
          {
        	  sTrLabel = translate(nodeattr.Name());
        	  if ((nodeattr.NodeID() == getRootId()) && (!this.hdsParamsObj.getTranslate()))
        	  {
        		  sTrLabel = ESATools.translate(nodeattr.Name());
        	  }
          }
          
          eltReturn.setAttribute("Label" , sTrLabel);
          String sTmp = "\\\\\"";
          sTrLabel = sTrLabel.replaceAll("\"" , sTmp);
          sTrLabel = sTrLabel.replaceAll("\n" , " ");
          sTrLabel = sTrLabel.replaceAll("\r" , " ");
          eltReturn.setAttribute("Label_" , sTrLabel);
          eltReturn.setAttribute("LabelCode" , nodeattr.Name().replaceAll("\"" , sTmp));
          if (!this.bPublishMode)
          {
               eltReturn.setAttribute("Id" , String.valueOf(nodeattr.NodeID()));
               eltReturn.setAttribute("NodeId" , String.valueOf(nodeattr.NodeID()));
               eltReturn.setAttribute("DfltAssoc" , String.valueOf(nodeattr.DfltAssocType()));
               eltReturn.setAttribute("NodeType" , String.valueOf(nodeattr.NodeType()));
               eltReturn.setAttribute("Skeleton" , nodeattr.Skeleton());
               eltReturn.setAttribute("DataURI" , nodeattr.DataURI());
               if (!"".equals(nodeattr.Template()))
               {
                    eltReturn.setAttribute("Template" , nodeattr.Template());
               }
               eltReturn.setAttribute("IsNodeLst" , bIsNodeLst ? "yes" : "no");
          }
          else
          {
               eltReturn.setAttribute("DKey" , String.valueOf(nodeattr.NodeID()));
          }
          addSpecificNodeInfos(nodeattr , eltReturn);
          return eltReturn;
     }
     
     private Element updDOMElementObject(String sLinkIdArg, String sNameLinkArg, long lNumorder, hdsObject hdsObj)
     {
          Element eltReturn = hdsObj.getObject(hdsTools.getHDSService().getParamBoolValue("hdsFullObjAttr" , false));
          String sTmp = "Object_" + hdsObj.getObjectDBName() + "_" + hdsObj.getObjectTableName() + "_" + hdsObj.getObjectID();
          
          eltReturn.setAttribute("Name" , sTmp);
          if (!this.bPublishMode)
          {
               eltReturn.setAttribute("ObjectURI" , String.valueOf(hdsObj.getObjectURI()));
               eltReturn.setAttribute("LinkId" , String.valueOf(sLinkIdArg));
               if (lNumorder != -1L)
               {
                    eltReturn.setAttribute("NumOrder" , String.valueOf(lNumorder));
               }
          }
          else
          {
               eltReturn.setAttribute("DBName" , String.valueOf(hdsObj.getObjectDBName()));
               eltReturn.setAttribute("TableName" , String.valueOf(hdsObj.getObjectTableName()));
               eltReturn.setAttribute("DKey" , String.valueOf(hdsObj.getObjectID()));
               eltReturn.setText(String.valueOf(hdsObj.getObjectID()));
          }
          if (sNameLinkArg != null)
          {
               String sEltLabel = translate(sNameLinkArg);
               sEltLabel = sEltLabel.replaceAll("\n" , " ");
               sEltLabel = sEltLabel.replaceAll("\r" , " ");
               
               String sTrLabel = translate(sEltLabel);
               eltReturn.setAttribute("Label" , sTrLabel);
               sTmp = "\\\\\"";
               sTrLabel = sTrLabel.replaceAll("\"" , sTmp);
               eltReturn.setAttribute("Label_" , sTrLabel);
               
               String sTrLabelCode = sEltLabel;
               eltReturn.setAttribute("LabelCode" , sTrLabelCode);
               sTrLabelCode = sTrLabelCode.replaceAll("\"" , sTmp);
               eltReturn.setAttribute("LabelCode_" , sTrLabelCode);
          }
          else
          {
               eltReturn.setAttribute("Label" , "");
               eltReturn.setAttribute("Label_" , "");
               eltReturn.setAttribute("LabelCode" , "");
               eltReturn.setAttribute("LabelCode_" , "");
          }
          addSpecificElementInfos(sLinkIdArg , eltReturn);
          return eltReturn;
     }
     
     public void nodeRights2XML(Element elt, hdsNode.nodeRights nodeRights)
     {
          elt.setAttribute("R_READ" , nodeRights.read());
          elt.setAttribute("R_WRITE" , nodeRights.write());
          elt.setAttribute("R_MOVE" , nodeRights.move());
          elt.setAttribute("R_COPY" , nodeRights.copy());
          elt.setAttribute("R_DEL" , nodeRights.delete());
          elt.setAttribute("R_LINK" , nodeRights.lkNode());
          elt.setAttribute("R_LINKOBJ" , nodeRights.lkObject());
          elt.setAttribute("R_RIGHTS" , nodeRights.mngRights());
     }
     
     private String getNodeSort()
     {
          String sFields;
          if ((this.sNodeSortArg != null) && (!"".equals(this.sNodeSortArg)))
          {
               sFields = this.sNodeSortArg;
          }
          else
          {
               sFields = "HDSNODE.NAME";
          }
          String sSort;
          if (this.bNodeSortAsc)
          {
               sSort = " ASC";
          }
          else
          {
               sSort = " DESC";
          }
          String sReturn = sFields + sSort;
          return sReturn;
     }
     
     private String getObjectSort()
     {
          String sFields;
          if ((this.sObjSortArg != null) && (!"".equals(this.sObjSortArg)))
          {
               sFields = this.sObjSortArg;
          }
          else
          {
               sFields = "HDSDATALST.NUMORDER";
          }
          String sSort;
          if (this.bObjSortAsc)
          {
               sSort = " ASC";
          }
          else
          {
               sSort = " DESC";
          }
          String sReturn = sFields + sSort;
          return sReturn;
     }
     
     public long getRootFather(long lNodeIdArg)
     {
          long lReturn = -1L;
          
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               lReturn = getRootFatherRec(dbSys , dbHds , lNodeIdArg);
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return lReturn;
     }
     
     private long getRootFatherRec(DBUtil dbSys, DBUtil dbHds, long lNodeIdArg)
     {
          hdsNode node = null;
          long lReturn = -1L;
          try
          {
               node = new hdsNode(lNodeIdArg , dbSys , dbHds , this.sUserCode , getClauseRight());
               if ((!node._bIsLoad) || (!node.Rights().Read()) || (!nodeFilter(node.SystAttr())))
               {
                    return lReturn;
               }
               if (node.SystAttr().FatherID() != getRootId())
               {
                    long lRoot = getRootFatherRec(dbSys , dbHds , node.SystAttr().FatherID());
                    if (lRoot != -1L)
                    {
                         lReturn = lRoot;
                    }
                    else
                    {
                         lReturn = lNodeIdArg;
                    }
               }
               else
               {
                    lReturn = getRootId();
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               hdsNode.closeNodeCnx(node);
          }
          return lReturn;
     }
     
     public long getPaterNodeType(Stack<String> stackPath, long lNodeIdArg, long lNodeType)
     {
          long lReturn = -1L;
          
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               long pater = lNodeIdArg;
               if (lNodeType != -1L)
               {
                    stackPath.push(String.valueOf(lNodeIdArg));
                    pater = getPaterNodeType(dbSys , dbHds , stackPath , lNodeIdArg , lNodeType);
                    if (pater == -1L)
                    {
                         stackPath.removeAllElements();
                    }
                    else
                    {
                         lReturn = pater;
                    }
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return lReturn;
     }
     
     protected long getPaterNodeType(DBUtil dbSys, DBUtil dbHds, Stack<String> stackPath, long lNodeIdArg, long lNodeType)
     {
          hdsNode node = null;
          long lReturn = -1L;
          try
          {
               node = new hdsNode(lNodeIdArg , dbSys , dbHds , this.sUserCode , getClauseRight());
               if ((node._bIsLoad) && (node.Rights().Read()) && (nodeFilter(node.SystAttr())))
               {
                    stackPath.push(String.valueOf(node.SystAttr().NodeID()));
                    if ((node.SystAttr().NodeType() == lNodeType) || ((lNodeType == -10L) && (node.SystAttr().NodeType() > -1L)))
                    {
                         lReturn = node.SystAttr().NodeID();
                    }
                    else if (node.SystAttr().FatherID() != getRootId())
                    {
                         lReturn = getPaterNodeType(dbSys , dbHds , stackPath , node.SystAttr().FatherID() , lNodeType);
                         if (lReturn == -1L)
                         {
                              lReturn = node.SystAttr().NodeID();
                         }
                    }
                    else
                    {
                         stackPath.push(String.valueOf(getRootId()));
                         lReturn = getRootId();
                    }
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               hdsNode.closeNodeCnx(node);
          }
          return lReturn;
     }
     
     private long nodeHasChild(Element eltParent, long lParentId, List<DBUtil.Field> lFieldsWhere)
     {
          long lChildId = -1L;
          
          lChildId = nodeHasChild(lParentId , false , lFieldsWhere);
          if (lChildId == -1L)
          {
               lChildId = nodeHasChild(lParentId , true , lFieldsWhere);
          }
          if ((lChildId == -1L) && (this.bGetObjectMode))
          {
               Element eltLstChildren = getObjectLst(null , lParentId , 0L , 1L , null , 0);
               Element eltChild = eltLstChildren.getChild("Object");
               if (eltChild != null)
               {
                    String sIdChild;
                    if (!this.bPublishMode)
                    {
                         sIdChild = eltChild.getAttributeValue("LinkId");
                    }
                    else
                    {
                         sIdChild = eltChild.getAttributeValue("DKey");
                    }
                    if ((sIdChild != null) && (!sIdChild.equals("")))
                    {
                         lChildId = Long.parseLong(sIdChild);
                    }
               }
          }
          if (lChildId != -1L)
          {
               eltParent.setAttribute("IdChild" , String.valueOf(lChildId));
          }
          return lChildId;
     }
     
     /**
      * @deprecated
      */
     private long nodeHasChild(Element eltParent, long lParentId, Vector<DBUtil.Field> vFieldsWhere)
     {
          long lChildId = -1L;
          
          lChildId = nodeHasChild(lParentId , false , vFieldsWhere);
          if (lChildId == -1L)
          {
               lChildId = nodeHasChild(lParentId , true , vFieldsWhere);
          }
          if ((lChildId == -1L) && (this.bGetObjectMode))
          {
               Element eltLstChildren = getObjectLst(null , lParentId , 0L , 1L , null , 0);
               Element eltChild = eltLstChildren.getChild("Object");
               if (eltChild != null)
               {
                    String sIdChild;
                    if (!this.bPublishMode)
                    {
                         sIdChild = eltChild.getAttributeValue("LinkId");
                    }
                    else
                    {
                         sIdChild = eltChild.getAttributeValue("DKey");
                    }
                    if ((sIdChild != null) && (!sIdChild.equals("")))
                    {
                         lChildId = Long.parseLong(sIdChild);
                    }
               }
          }
          if (lChildId != -1L)
          {
               eltParent.setAttribute("IdChild" , String.valueOf(lChildId));
          }
          return lChildId;
     }
     
     private long nodeHasChild(long lParentId, boolean bShared, List<DBUtil.Field> lFieldsWhere)
     {
          long lReturn = -1L;
          
          ResultSet rs = null;
          DBUtil dbHds = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               List<DBUtil.Field> lNewFieldsWhere = new ArrayList();
               String sSql = hdsTools.getSQLQryNodesChildren(this.hdsParamsObj , lParentId , bShared , this.bDefaultRight , this.bNodeSortAsc ,
                         this.sNodeSortArg , getClauseRight(lFieldsWhere) , lNewFieldsWhere);
               
               lNewFieldsWhere.addAll(lFieldsWhere);
               clsStaticData.tra.debug("nodeHasChild query : " + sSql);
               rs = dbHds.execQueryPrepareStatement("HDSNODE" , sSql , lNewFieldsWhere);
               if (rs == null)
               {
                    return lReturn;
               }
               int iBegRights = hdsTools.getSQLQryNodesChildrenRightsIndice(this.hdsParamsObj);
               while ((rs.next()) && (lReturn == -1L))
               {
                    long lCountDkey = rs.getLong(1);
                    if ((lCountDkey > 0L) || (lCountDkey == -1L))
                    {
                         long lNodeID = rs.getLong("DKEY");
                         boolean bRead = hdsNode.nodeRights.ReadValue(rs.getLong(iBegRights) , this.bRightUnion , lCountDkey ,
                                   hdsTools.isHdsAdmin(this.sUserCode , this.hdsParamsObj) , lNodeID == getRootId());
                         if (bRead)
                         {
                              lReturn = lNodeID;
                         }
                    }
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.closeRS(rs);
               DBUtil.close(dbHds);
          }
          return lReturn;
     }
     
     /**
      * @deprecated
      */
     private long nodeHasChild(long lParentId, boolean bShared, Vector<DBUtil.Field> vFieldsWhere)
     {
          long lReturn = -1L;
          long lLastNODEDKEY = -1L;
          
          ResultSet rs = null;
          DBUtil dbHds = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               Vector<DBUtil.Field> vNewFieldsWhere = new Vector();
               String sSql = hdsTools.getSQLQryNodesChildren(this.hdsParamsObj , lParentId , bShared , this.bDefaultRight , this.bNodeSortAsc ,
                         this.sNodeSortArg , getClauseRight(vFieldsWhere) , vNewFieldsWhere);
               
               vNewFieldsWhere.addAll(vFieldsWhere);
               clsStaticData.tra.debug("nodeHasChild query : " + sSql);
               rs = dbHds.execQueryPrepareStatement("HDSNODE" , sSql , vNewFieldsWhere);
               if (rs != null)
               {
                    int iBegRights = hdsTools.getSQLQryNodesChildrenRightsIndice(this.hdsParamsObj);
                    while ((rs.next()) && (lReturn == -1L))
                    {
                         long lCountDkey = rs.getLong(1);
                         if ((lCountDkey > 0L) || (lCountDkey == -1L))
                         {
                              long lNodeID = rs.getLong("DKEY");
                              if (lLastNODEDKEY != lNodeID)
                              {
                                   lLastNODEDKEY = lNodeID;
                                   boolean bRead = hdsNode.nodeRights.ReadValue(rs.getLong(iBegRights) , this.bRightUnion , lCountDkey ,
                                             hdsTools.isHdsAdmin(this.sUserCode , this.hdsParamsObj) , lNodeID == getRootId());
                                   if (bRead)
                                   {
                                        lReturn = lNodeID;
                                   }
                              }
                         }
                    }
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.closeRS(rs);
               DBUtil.close(dbHds);
          }
          return lReturn;
     }
     
     protected StructSeek getNodesChildRec(DBUtil dbHds, Element eltParent, Tree nodetree, long lParentId, int iDeepLevelArg, int iCaseTagName,
               long lFirst, long lCount)
     {
          return getNodesChildRec(dbHds , eltParent , nodetree , lParentId , iDeepLevelArg , iCaseTagName , lFirst , lCount , new Vector());
     }
     
     protected StructSeek getNodesChildRec(DBUtil dbHds, Element eltParent, Tree nodetree, long lParentId, int iDeepLevelArg, int iCaseTagName,
             long lFirst, long lCount, Vector<DBUtil.Field> vFieldsWhere) {
    	 return getNodesChildRec(dbHds , eltParent , nodetree , lParentId , iDeepLevelArg , iCaseTagName , lFirst , lCount , new Vector(), new Vector());
     }
     
     protected StructSeek getNodesChildRec(DBUtil dbHds, Element eltParent, Tree nodetree, long lParentId, int iDeepLevelArg, int iCaseTagName,
               long lFirst, long lCount, Vector<DBUtil.Field> vFieldsWhere, Vector<DBUtil.Field> vSearchWhere)
     {
          long lBegin = System.currentTimeMillis();
          
          StructSeek seekReturn = new StructSeek();
          seekReturn.lReadChildren = 0L;
          seekReturn.lDispChildren = 0L;
          seekReturn.lCount = 0L;
          seekReturn.bLast = true;
          boolean bNext = true;
          long lLastNODEDKEY = -1L;
          
          int iDeepLevel = iDeepLevelArg;
          boolean bDeepOk = false;
          if (iDeepLevel == -1)
          {
               bDeepOk = true;
          }
          else if (iDeepLevel > 0)
          {
               iDeepLevel -= 1;
               bDeepOk = true;
          }
          else
          {
               bDeepOk = false;
          }
          if (bDeepOk)
          {
               ResultSet rs = null;
               try
               {
                    if ((lCount == -1L) || (lCount > 0L))
                    {
                         Vector<DBUtil.Field> vNewFieldsWhere = new Vector();
                         String sSql = hdsTools.getSQLQryNodesChildren(this.hdsParamsObj , lParentId , false , this.bDefaultRight ,
                                   this.bNodeSortAsc , this.sNodeSortArg , getClauseRight(vFieldsWhere) , vNewFieldsWhere, vSearchWhere);
                         
                         vNewFieldsWhere.addAll(vFieldsWhere);
                         clsStaticData.tra.debug("getNodesChildRec query : " + sSql);
                         rs = dbHds.execQueryPrepareStatement("HDSNODE" , sSql , vNewFieldsWhere , 1004 , 1007);
                         if (rs != null)
                         {
                              if (rs.last())
                              {
                                   seekReturn.lCount = rs.getRow();
                              }
                              if (lFirst > 0L)
                              {
                                   rs.absolute((int) lFirst - 1);
                                   bNext = rs.next();
                                   if (bNext)
                                   {
                                        lLastNODEDKEY = rs.getLong("DKEY");
                                   }
                              }
                              else
                              {
                                   rs.beforeFirst();
                              }
                              int iBegRights = hdsTools.getSQLQryNodesChildrenRightsIndice(this.hdsParamsObj);
                              boolean cond = ((bNext = rs.next())) && ((seekReturn.lDispChildren < lCount) || (lCount == -1L));
                              while (cond)
                              {
                                   long lCountDkey = rs.getLong(1);
                                   if ((lCountDkey > 0L) || (lCountDkey == -1L))
                                   {
                                        long lNodeID = rs.getLong("DKEY");
                                        seekReturn.lReadChildren++;
                                        if (lLastNODEDKEY != lNodeID)
                                        {
                                             lLastNODEDKEY = lNodeID;
                                             String sTemplate = rs.getString("TEMPLATE");
                                             if (this.bPublishMode)
                                             {
                                                  if (sTemplate == null)
                                                  {
                                                       sTemplate = "";
                                                  }
                                                  else
                                                  {
                                                       sTemplate = "Publish/Extract_" + sTemplate;
                                                  }
                                             }
                                             else
                                             {
                                                  sTemplate = null;
                                             }
                                             hdsNode.nodeSystAttr sysattr = new hdsNode.nodeSystAttr();
                                             sysattr.setAttr(lNodeID , lParentId , rs.getString("NAME") , rs.getLong("DFLTASSOCTYPE") ,
                                                       rs.getLong("NODE_TYPE") , rs.getString("DATA_URI") , rs.getString("SKELETON") , sTemplate);
                                             
                                             hdsNode.nodeRights rights = new hdsNode.nodeRights();
                                             rights.setRights(rs.getLong(iBegRights) , rs.getLong(iBegRights + 1) , rs.getLong(iBegRights + 2) ,
                                                       rs.getLong(iBegRights + 3) , rs.getLong(iBegRights + 4) , rs.getLong(iBegRights + 5) ,
                                                       rs.getLong(iBegRights + 6) , rs.getLong(iBegRights + 7) , this.bRightUnion , lCountDkey ,
                                                       hdsTools.isHdsAdmin(this.sUserCode , this.hdsParamsObj) ,
                                                       clsStaticData.isReadOnlyAccessMode(this.sUserCode) , false);
                                             if ((rights.Read()) && (nodeFilter(sysattr)))
                                             {
                                                  seekReturn.lDispChildren++;
                                                  Element eltChild = null;
                                                  if (eltParent != null)
                                                  {
                                                       eltChild = addDOMElementNode(sysattr , false , iCaseTagName);
                                                       nodeRights2XML(eltChild , rights);
                                                       if (iDeepLevel == 0)
                                                       {
                                                            nodeHasChild(eltChild , sysattr.NodeID() , vFieldsWhere);
                                                       }
                                                       eltParent.addContent(eltChild);
                                                  }
                                                  Tree childNodeTree = null;
                                                  if (nodetree != null)
                                                  {
                                                       hdsNode.structNode curnode = new hdsNode.structNode(sysattr , rights);
                                                       childNodeTree = new Tree(curnode);
                                                       
                                                       nodetree.addNodeChild(childNodeTree);
                                                  }
                                                  if ((iDeepLevel == -1) || (iDeepLevel > 0))
                                                  {
                                                       getNodesChildRec(dbHds , eltChild , childNodeTree , sysattr.NodeID() , iDeepLevel ,
                                                                 iCaseTagName , 0L , -1L , vFieldsWhere);
                                                       if (this.bGetObjectMode)
                                                       {
                                                            if (eltParent != null)
                                                            {
                                                                 Element eltObj = getObjs(sysattr.NodeID() , null);
                                                                 if (eltObj != null)
                                                                 {
                                                                      eltChild.addContent(eltObj);
                                                                 }
                                                            }
                                                            if (nodetree != null)
                                                            {
                                                                 getObjs(nodetree);
                                                            }
                                                       }
                                                  }
                                             }
                                        }
                                   }
                                   cond = ((bNext = rs.next())) && ((seekReturn.lDispChildren < lCount) || (lCount == -1L));
                              }
                              if ((!bNext) || (rs.isAfterLast()))
                              {
                                   seekReturn.bLast = true;
                              }
                              else
                              {
                                   seekReturn.bLast = false;
                              }
                         }
                    }
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error(e.getMessage() , e);
               }
               finally
               {
                    DBUtil.closeRS(rs);
               }
          }
          long lEnd = System.currentTimeMillis();
          bamTools.logActionSrv("NODESLST" , "hds" , "" , String.valueOf(lParentId) , String.valueOf(seekReturn.lDispChildren) , "" , null , null ,
                    lEnd - lBegin , "1" , null);
          
          return seekReturn;
     }
     
     protected StructSeek getSharedNodesChildren(Element eltParent, long lParentId, long lFirst, long lCount)
     {
          return getSharedNodesChildren(eltParent , lParentId , lFirst , lCount , new Vector());
     }
     
     protected StructSeek getSharedNodesChildren(Element eltParent, long lParentId, long lFirst, long lCount, Vector<DBUtil.Field> vFieldsWhere)
     {
          long lBegin = System.currentTimeMillis();
          
          StructSeek seekReturn = new StructSeek();
          seekReturn.lReadChildren = 0L;
          seekReturn.lDispChildren = 0L;
          seekReturn.lCount = 0L;
          seekReturn.bLast = true;
          long lLastNODEDKEY = -1L;
          boolean bNext = true;
          
          ResultSet rs = null;
          DBUtil dbHds = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               if (lCount == 0L)
               {
                    String sSql = "SELECT COUNT(DKEY) FROM HDSNODELST WHERE FATHER_ID = ?";
                    
                    vFieldsWhere.add(new DBUtil.Field("FATHER_ID" , Long.valueOf(lParentId) , 2));
                    rs = dbHds.execQueryPrepareStatement("HDSNODELST" , sSql , vFieldsWhere , 1004 , 1007);
                    if ((rs != null) && (rs.next()) && (rs.getLong(1) > 0L))
                    {
                         seekReturn.bLast = false;
                    }
                    DBUtil.closeRS(rs);
               }
               rs = null;
               Vector<DBUtil.Field> vNewFieldsWhere = new Vector();
               if ((lCount == -1L) || (lCount > 0L))
               {
                    String sSql = hdsTools.getSQLQryNodesChildren(this.hdsParamsObj , lParentId , true , this.bDefaultRight , this.bNodeSortAsc ,
                              this.sNodeSortArg , getClauseRight(vFieldsWhere) , vNewFieldsWhere);
                    
                    vNewFieldsWhere.addAll(vFieldsWhere);
                    clsStaticData.tra.debug("getSharedNodesChild query : " + sSql);
                    rs = dbHds.execQueryPrepareStatement("HDSNODE" , sSql , vNewFieldsWhere , 1004 , 1007);
                    if (rs != null)
                    {
                         if (rs.last())
                         {
                              seekReturn.lCount = rs.getRow();
                         }
                         if (lFirst > 0L)
                         {
                              rs.absolute((int) lFirst - 1);
                              bNext = rs.next();
                              if (bNext)
                              {
                                   lLastNODEDKEY = rs.getLong("DKEY");
                              }
                         }
                         else
                         {
                              rs.beforeFirst();
                         }
                         int iBegRights = hdsTools.getSQLQryNodesChildrenRightsIndice(this.hdsParamsObj);
                         while (((bNext = rs.next())) && ((seekReturn.lDispChildren < lCount) || (lCount == -1L)))
                         {
                              long lCountDkey = rs.getLong(1);
                              if ((lCountDkey > 0L) || (lCountDkey == -1L))
                              {
                                   long lNodeID = rs.getLong("DKEY");
                                   seekReturn.lReadChildren++;
                                   if (lLastNODEDKEY != lNodeID)
                                   {
                                        lLastNODEDKEY = lNodeID;
                                        
                                        hdsNode.nodeSystAttr sysattr = new hdsNode.nodeSystAttr();
                                        sysattr.setAttr(lNodeID , lParentId , rs.getString("NAME") , rs.getLong("DFLTASSOCTYPE") ,
                                                  rs.getLong("NODE_TYPE") , rs.getString("DATA_URI") , rs.getString("SKELETON") , "");
                                        
                                        hdsNode.nodeRights rights = new hdsNode.nodeRights();
                                        rights.setRights(rs.getLong(iBegRights) , rs.getLong(iBegRights + 1) , rs.getLong(iBegRights + 2) ,
                                                  rs.getLong(iBegRights + 3) , rs.getLong(iBegRights + 4) , rs.getLong(iBegRights + 5) ,
                                                  rs.getLong(iBegRights + 6) , rs.getLong(iBegRights + 7) , this.bRightUnion , lCountDkey ,
                                                  hdsTools.isHdsAdmin(this.sUserCode , this.hdsParamsObj) ,
                                                  clsStaticData.isReadOnlyAccessMode(this.sUserCode) , false);
                                        if ((rights.Read()) && (nodeFilter(sysattr)))
                                        {
                                             seekReturn.lReadChildren++;
                                             Element eltChild = addDOMElementNode(sysattr , true , 0);
                                             nodeRights2XML(eltChild , rights);
                                             
                                             nodeHasChild(eltChild , sysattr.NodeID() , vFieldsWhere);
                                             
                                             eltParent.addContent(eltChild);
                                        }
                                   }
                              }
                         }
                         if ((!bNext) || (rs.isAfterLast()))
                         {
                              seekReturn.bLast = true;
                         }
                         else
                         {
                              seekReturn.bLast = false;
                         }
                    }
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.closeRS(rs);
               DBUtil.close(dbHds);
          }
          long lEnd = System.currentTimeMillis();
          bamTools.logActionSrv("SHARENODESLST" , "hds" , "" , String.valueOf(lParentId) , String.valueOf(seekReturn.lDispChildren) , "" , null ,
                    null , lEnd - lBegin , "1" , null);
          
          return seekReturn;
     }
     
     public Element getOneLevelNode(long lNodeIdArg, Vector<DBUtil.Field> vFieldsWhere)
     {
          return getLevelsNode(lNodeIdArg , 1 , 0 , vFieldsWhere);
     }
     
     public Element getOneLevelNode(long lNodeIdArg)
     {
          return getLevelsNode(lNodeIdArg , 1 , 0);
     }
     
     public Element getLevelNodePage(long lNodeIdArg, long lFirstArg, long lCountArg, boolean bNode, boolean bObjs, int iModePg)
     {
          return (Element) getLevelsNode(true , lNodeIdArg , 1 , 0 , lFirstArg , lCountArg , bNode , bObjs , iModePg);
     }
     
     public Tree getLvlNodePage(long lNodeIdArg, long lFirstArg, long lCountArg, boolean bNode, boolean bObjs, int iModePg)
     {
          return (Tree) getLevelsNode(false , lNodeIdArg , 1 , 0 , lFirstArg , lCountArg , bNode , bObjs , iModePg);
     }
     
     public Element getLevelsNode(long lNodeIdArg, int iDeepLevelArg, int iCaseArg, Vector<DBUtil.Field> vFieldsWhere)
     {
          return (Element) getLevelsNode(true , lNodeIdArg , iDeepLevelArg , iCaseArg , 0L , -1L , true , this.bGetObjectMode , 0 , new Vector(), vFieldsWhere);
     }
     
     public Element getLevelsNode(long lNodeIdArg, int iDeepLevelArg, int iCaseArg)
     {
          return (Element) getLevelsNode(true , lNodeIdArg , iDeepLevelArg , iCaseArg , 0L , -1L , true , this.bGetObjectMode , 0);
     }
     
     public Element getLevelNodePage(long lNodeIdArg, long lFirstArg, long lCountArg, boolean bNode, boolean bObjs, int iModePg, 
    		 Vector<DBUtil.Field> vFieldsWhere, Vector<DBUtil.Field> vSearchWhere)
     {
          return (Element) getLevelsNode(true , lNodeIdArg , 1 , 0 , lFirstArg , lCountArg , bNode , bObjs , iModePg, vFieldsWhere, vSearchWhere);
     }
     
     
     private Object getLevelsNode(boolean bDOMMode, long lNodeIdArg, int iDeepLevelArg, int iCaseArg, long lFirstArg, long lCountArg, boolean bNode,
               boolean bObjs, int iModePg, Vector<DBUtil.Field> vFieldsWhere, Vector<DBUtil.Field> vSearchWhere)
     {
          hdsNode node = null;
          
          long lBegin = System.currentTimeMillis();
          
          Element eltReturn = null;
          Tree treeReturn = null;
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               node = new hdsNode(lNodeIdArg , dbSys , dbHds , this.sUserCode , getClauseRight(vFieldsWhere));
               if ((node._bIsLoad) && (node.Rights().Read()) && (nodeFilter(node.SystAttr())))
               {
                    StructSeek seekRetTotal = new StructSeek();
                    if (bDOMMode)
                    {
                         eltReturn = addDOMElementNode(node.SystAttr() , false , 0);
                         nodeRights2XML(eltReturn , node.Rights());
                    }
                    else
                    {
                         treeReturn = new Tree(node.get());
                    }
                    long lFirst = lFirstArg;
                    long lCount = lCountArg;
                    seekRetTotal.lCount = 0L;
                    seekRetTotal.lDispChildren = 0L;
                    seekRetTotal.lReadChildren = 0L;
                    seekRetTotal.bLast = true;
                    if (bNode)
                    {
                         StructSeek seekRet1 = getNodesChildRec(dbHds , eltReturn , treeReturn , node.SystAttr().NodeID() , iDeepLevelArg , iCaseArg ,
                                   lFirst , lCount , vFieldsWhere, vSearchWhere);
                         
                         lFirst -= seekRet1.lCount;
                         if (lCount != -1L)
                         {
                              lCount -= seekRet1.lDispChildren;
                         }
                         if (lFirst < 0L)
                         {
                              lFirst = 0L;
                         }
                         seekRetTotal.lCount += seekRet1.lCount;
                         seekRetTotal.lDispChildren += seekRet1.lDispChildren;
                         seekRetTotal.lReadChildren += seekRet1.lReadChildren;
                         if (!seekRet1.bLast)
                         {
                              seekRetTotal.bLast = false;
                         }
                         if ((this.bNodeLstMode) && (bDOMMode))
                         {
                              StructSeek seekRet2 = getSharedNodesChildren(eltReturn , node.SystAttr().NodeID() , lFirst , lCount , vFieldsWhere);
                              
                              lFirst -= seekRet2.lCount;
                              if (lCount != -1L)
                              {
                                   lCount -= seekRet2.lDispChildren;
                              }
                              if (lFirst < 0L)
                              {
                                   lFirst = 0L;
                              }
                              seekRetTotal.lCount += seekRet2.lCount;
                              seekRetTotal.lDispChildren += seekRet2.lDispChildren;
                              seekRetTotal.lReadChildren += seekRet2.lReadChildren;
                              if (!seekRet2.bLast)
                              {
                                   seekRetTotal.bLast = false;
                              }
                         }
                    }
                    if ((this.bGetObjectMode) && (bObjs))
                    {
                         StructSeek seekRet3 = new StructSeek();
                         Element eltRootObj = getObjectLst(treeReturn , lNodeIdArg , lFirst , lCount , seekRet3 , iModePg);
                         if (bDOMMode)
                         {
                              eltReturn.addContent(eltRootObj);
                         }
                         lFirst -= seekRet3.lCount;
                         if (lCount != -1L)
                         {
                              lCount -= seekRet3.lDispChildren;
                         }
                         if (lFirst < 0L)
                         {
                              lFirst = 0L;
                         }
                         seekRetTotal.lCount += seekRet3.lCount;
                         seekRetTotal.lDispChildren += seekRet3.lDispChildren;
                         seekRetTotal.lReadChildren += seekRet3.lReadChildren;
                         if (!seekRet3.bLast)
                         {
                              seekRetTotal.bLast = false;
                         }
                    }
                    if (bDOMMode)
                    {
                         eltReturn.setAttribute("FirstArg" , String.valueOf(lFirstArg));
                         eltReturn.setAttribute("CountArg" , String.valueOf(lCountArg));
                         
                         eltReturn.setAttribute("TotalChildren" , String.valueOf(seekRetTotal.lCount));
                         eltReturn.setAttribute("Next" , String.valueOf(seekRetTotal.lReadChildren + lFirstArg));
                         eltReturn.setAttribute("Count" , String.valueOf(seekRetTotal.lDispChildren));
                         if (seekRetTotal.bLast)
                         {
                              eltReturn.setAttribute("End" , "yes");
                         }
                         else
                         {
                              eltReturn.setAttribute("End" , "no");
                         }
                    }
                    else
                    {
                         treeReturn.setInfoPage(lFirstArg , lCountArg , seekRetTotal.lCount , seekRetTotal.lReadChildren + lFirstArg ,
                                   seekRetTotal.lDispChildren , seekRetTotal.bLast);
                    }
               }
               else if (bDOMMode)
               {
                    eltReturn = hdsTools.eltReturn(-3 , null);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
               if (bDOMMode)
               {
                    eltReturn = hdsTools.eltReturn(-1 , null);
               }
          }
          finally
          {
               hdsNode.closeNodeCnx(node);
               DBUtil.close(dbHds);
               DBUtil.close(dbSys);
          }
          Object objReturn;
          if (bDOMMode)
          {
               objReturn = eltReturn;
          }
          else
          {
               objReturn = treeReturn;
          }
          long lEnd = System.currentTimeMillis();
          bamTools.logActionSrv("GETTREENODE" , "hds" , "" , String.valueOf(lNodeIdArg) , "" , "" , null , null , lEnd - lBegin , "1" , null);
          return objReturn;
     }
     
     private Object getLevelsNode(boolean bDOMMode, long lNodeIdArg, int iDeepLevelArg, int iCaseArg, long lFirstArg, long lCountArg, boolean bNode,
               boolean bObjs, int iModePg)
     {
          return getLevelsNode(bDOMMode , lNodeIdArg , iDeepLevelArg , iCaseArg , lFirstArg , lCountArg , bNode , bObjs , iModePg , new Vector(), new Vector());
     }
     
     public Element getNodesFromLinkedObject(String sObjectURIArg, String sPrfURIArg, long lNodeTypeArg, boolean bForceType)
     {
          Vector<String> vectObjURIs = new Vector();
          Vector<String> vectPrfURIs = new Vector();
          long lBegin = System.currentTimeMillis();
          try
          {
               StringTokenizer stkObjURIs = new StringTokenizer(sObjectURIArg , ",");
               while (stkObjURIs.hasMoreTokens())
               {
                    String sObjUri = stkObjURIs.nextToken();
                    vectObjURIs.add(sObjUri);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
               if (vectObjURIs.size() == 0)
               {
                    vectObjURIs.add(sObjectURIArg);
               }
          }
          try
          {
               StringTokenizer stkPrfURIs = new StringTokenizer(sPrfURIArg , ",");
               while (stkPrfURIs.hasMoreTokens())
               {
                    String sPrfUri = stkPrfURIs.nextToken();
                    vectPrfURIs.add(sPrfUri);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
               if (vectPrfURIs.size() == 0)
               {
                    vectPrfURIs.add(sPrfURIArg);
               }
          }
          Element eltReturn = getNodesFromLinkedObject(vectObjURIs , vectPrfURIs , lNodeTypeArg , bForceType);
          
          long lEnd = System.currentTimeMillis();
          bamTools.logActionSrv("DEPLOYEDNODE" , "hds" , "" , sObjectURIArg , "" , "FROMOBJ" , null , null , lEnd - lBegin , "1" , null);
          return eltReturn;
     }
     
     protected Element getNodesFromLinkedObject(Vector<String> vectObjURIs, Vector<String> vectPrfURIs, long lNodeTypeArg, boolean bForceType)
     {
          Element eltReturn = hdsTools.eltReturn(-1 , null);
          Element eltChild = null;
          long lprevNodeID = -1L;
          long lNodeID = getRootId();
          ResultSet rs = null;
          
          hdsNode node = null;
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               node = new hdsNode(lNodeID , dbSys , dbHds , this.sUserCode , getClauseRight());
               if ((node._bIsLoad) && (node.Rights().Read()) && (nodeFilter(node.SystAttr())))
               {
                    eltReturn = addDOMElementNode(node.SystAttr() , false , 0);
                    nodeRights2XML(eltReturn , node.Rights());
                    List<DBUtil.Field> lFields = new ArrayList();
                    String sSQL = "SELECT NODE_ID FROM HDSDATALST WHERE ";
                    
                    int iMaxSize = vectObjURIs.size() > vectPrfURIs.size() ? vectPrfURIs.size() : vectObjURIs.size();
                    for (int i = 0; i < iMaxSize; i++)
                    {
                         try
                         {
                              ESDB uriElt = (ESDB) URISolver.resolve((String) vectObjURIs.get(i));
                              ESPRF uriPrf = new ESPRF((String) vectPrfURIs.get(i));
                              String sPart1 = uriPrf.getPart(3);
                              String sPart2 = uriPrf.getPart(4);
                              if (i > 0)
                              {
                                   sSQL = sSQL + " OR ";
                              }
                              sSQL = sSQL + "(OBJ_DBNAME = ? AND OBJ_TABLENAME = ? AND OBJ_DKEY = ?)";
                              
                              lFields.add(new DBUtil.Field("OBJ_DBNAME" , sPart1));
                              lFields.add(new DBUtil.Field("OBJ_TABLENAME" , sPart2));
                              lFields.add(new DBUtil.Field("OBJ_DKEY" , Long.valueOf(uriElt.getPart(5)) , 2));
                         }
                         catch (Exception e)
                         {
                              clsStaticData.tra.error(e.getMessage() , e);
                         }
                    }
                    sSQL = sSQL + " ORDER BY NODE_ID ASC";
                    
                    clsStaticData.tra.debug("getNodesFromLinkedObject query : " + sSQL);
                    rs = dbHds.execQueryPrepareStatement("HDSDATALST" , sSQL , lFields);
                    if (rs != null)
                    {
                         while (rs.next())
                         {
                              Stack<String> stackPath = new Stack();
                              lNodeID = rs.getLong("NODE_ID");
                              if (lNodeTypeArg != -1L)
                              {
                                   stackPath.push(String.valueOf(lNodeID));
                                   long pater = getPaterNodeType(dbSys , dbHds , stackPath , lNodeID , lNodeTypeArg);
                                   if (pater != -1L)
                                   {
                                        lNodeID = pater;
                                   }
                                   else
                                   {
                                        stackPath.removeAllElements();
                                   }
                              }
                              if (stackPath.empty())
                              {
                                   eltChild = getOneLevelNode(lNodeID);
                              }
                              else if ((bForceType) && (lNodeID == getRootId()) && ((lNodeTypeArg > -1L) || (lNodeTypeArg == -10L)))
                              {
                                   eltChild = null;
                              }
                              else if (lprevNodeID == lNodeID)
                              {
                                   eltReturn.removeContent(eltChild);
                                   eltChild = getDeployedNodes(dbSys , dbHds , stackPath , eltChild);
                              }
                              else
                              {
                                   eltChild = getDeployedNodes(dbSys , dbHds , stackPath , null);
                              }
                              if (eltChild != null)
                              {
                                   lprevNodeID = lNodeID;
                                   eltReturn.addContent(eltChild);
                              }
                         }
                    }
               }
               else
               {
                    clsStaticData.tra.info("You can't access to node : " + String.valueOf(lNodeID));
                    eltReturn = hdsTools.eltReturn(-3 , null);
               }
          }
          catch (Exception e)
          {
               lNodeID = -1L;
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               hdsNode.closeNodeCnx(node);
               DBUtil.closeRS(rs);
               DBUtil.close(dbHds);
               DBUtil.close(dbSys);
          }
          return eltReturn;
     }
     
     public Element getDeployedNodes(long lNodeIdArg)
     {
          long lBegin = System.currentTimeMillis();
          long lNodeType = -9L;
          Element eltReturn = hdsTools.eltReturn(-1 , null);
          
          hdsNode node = null;
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               node = new hdsNode(getRootId() , dbSys , dbHds , this.sUserCode , getClauseRight());
               if ((node._bIsLoad) && (node.Rights().Read()) && (nodeFilter(node.SystAttr())))
               {
                    eltReturn = addDOMElementNode(node.SystAttr() , false , 0);
                    nodeRights2XML(eltReturn , node.Rights());
                    Stack<String> stackPath = new Stack();
                    long pater = lNodeIdArg;
                    if (lNodeType != -1L)
                    {
                         stackPath.push(String.valueOf(lNodeIdArg));
                         pater = getPaterNodeType(dbSys , dbHds , stackPath , lNodeIdArg , lNodeType);
                         if (pater == -1L)
                         {
                              stackPath.removeAllElements();
                         }
                    }
                    if (stackPath.empty())
                    {
                         eltReturn = getOneLevelNode(lNodeIdArg);
                    }
                    else
                    {
                         eltReturn = getDeployedNodes(dbSys , dbHds , stackPath , null);
                    }
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               hdsNode.closeNodeCnx(node);
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          long lEnd = System.currentTimeMillis();
          bamTools.logActionSrv("DEPLOYEDNODE" , "hds" , "" , String.valueOf(lNodeIdArg) , "" , "FROMNODE" , null , null , lEnd - lBegin , "1" ,
                    null);
          return eltReturn;
     }
     
     protected Element getDeployedNodes(DBUtil dbSys, DBUtil dbHds, Stack<String> stackPathArg, Element eltToDeployArg)
     {
          hdsNode node = null;
          Element eltReturn = null;
          
          String sMsg = "";
          long lParentId = Long.parseLong(((String) stackPathArg.pop()).toString());
          try
          {
               node = new hdsNode(lParentId , dbSys , dbHds , this.sUserCode , getClauseRight());
               if ((node._bIsLoad) && (node.Rights().Read()) && (nodeFilter(node.SystAttr())))
               {
                    long lNextStackNodeID = -1L;
                    if (!stackPathArg.empty())
                    {
                         lNextStackNodeID = Long.parseLong(((String) stackPathArg.peek()).toString());
                    }
                    if (eltToDeployArg == null)
                    {
                         eltReturn = addDOMElementNode(node.SystAttr() , false , 0);
                         nodeRights2XML(eltReturn , node.Rights());
                    }
                    else
                    {
                         eltReturn = eltToDeployArg;
                    }
                    Element eltLst = new Element("LstNode");
                    
                    StructSeek sekkInfos = getNodesChildRec(dbHds , eltLst , null , lParentId , 1 , 0 , 0L , -1L);
                    if (sekkInfos.lDispChildren > 0L)
                    {
                         List<Element> lstNodes = eltLst.getChildren("Node");
                         for (int iLstNodes = 0; iLstNodes < lstNodes.size(); iLstNodes++)
                         {
                              Element eltChildFor = (Element) lstNodes.get(iLstNodes);
                              long lNextNodeID = Long.parseLong(eltChildFor.getAttributeValue("NodeId"));
                              
                              Element eltNew = null;
                              Element eltNextChildToOpen = null;
                              if (lNextStackNodeID == lNextNodeID)
                              {
                                   if (eltToDeployArg != null)
                                   {
                                        List<Element> lstNodestoDeploy = eltToDeployArg.getChildren("Node");
                                        for (int iLstNodestoDeploy = 0; iLstNodestoDeploy < lstNodestoDeploy.size(); iLstNodestoDeploy++)
                                        {
                                             Element eltChildForToDeploy = (Element) lstNodestoDeploy.get(iLstNodestoDeploy);
                                             if (eltChildForToDeploy.getAttributeValue("NodeId").equals(String.valueOf(lNextNodeID)))
                                             {
                                                  eltNextChildToOpen = eltChildForToDeploy;
                                                  eltNextChildToOpen.removeAttribute("IdChild");
                                                  break;
                                             }
                                        }
                                   }
                                   eltNew = getDeployedNodes(dbSys , dbHds , stackPathArg , eltNextChildToOpen);
                              }
                              if (eltNew == null)
                              {
                                   if (eltToDeployArg != null)
                                   {
                                        eltNextChildToOpen = null;
                                        List<Element> lstNodestoDeploy = eltToDeployArg.getChildren("Node");
                                        for (int iLstNodestoDeploy = 0; iLstNodestoDeploy < lstNodestoDeploy.size(); iLstNodestoDeploy++)
                                        {
                                             Element elmtChild = (Element) lstNodestoDeploy.get(iLstNodestoDeploy);
                                             if (elmtChild.getAttributeValue("NodeId").equals(String.valueOf(lNextNodeID)))
                                             {
                                                  eltNextChildToOpen = elmtChild;
                                                  break;
                                             }
                                        }
                                   }
                                   if (eltNextChildToOpen == null)
                                   {
                                        eltNew = (Element) eltChildFor.clone();
                                   }
                              }
                              if ((eltNextChildToOpen == null) && (eltNew != null))
                              {
                                   eltReturn.addContent(eltNew);
                              }
                         }
                    }
                    if (this.bNodeLstMode)
                    {
                         getSharedNodesChildren(eltReturn , lParentId , 0L , -1L);
                    }
                    if ((eltReturn.getChild("Objects") == null) && (this.bGetObjectMode))
                    {
                         Element eltObj = getObjectLst(null , lParentId , 0L , hdsTools.getHDSService().getParamIntValue("hdsTreeCountPg" , -1) ,
                                   null , 0);
                         if (eltObj != null)
                         {
                              eltReturn.addContent(eltObj);
                         }
                    }
               }
               else
               {
                    sMsg = "You don't have right to display this node : " + String.valueOf(lParentId);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
               sMsg = "Error getNodes";
          }
          finally
          {
               hdsNode.closeNodeCnx(node);
               if (sMsg.compareTo("") != 0)
               {
                    clsStaticData.tra.debug(sMsg);
                    eltReturn = null;
               }
          }
          return eltReturn;
     }
     
     public Element getNodeByInfos(String sDKEYVal, String sFATHER_IDVal, String sNAMEVal, String sDFLTASSOCTYPEVal, String sNODE_TYPEVal,
               String sSKELETONVal, String sDATA_URIVal)
     {
          Element eltReturn = new Element("NODES");
          boolean bInfos = false;
          int iNbNodes = 0;
          List<DBUtil.Field> lFieldsWhere = new ArrayList();
          DBUtil dbHds = null;
          ResultSet rs = null;
          String sSQL = "";
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               if(dbHds.getJDBCDriverInfo().isSqlServer()){
            	   sSQL = "SELECT S.DKEY, S.NAME , F.DKEY, F.NAME, S.DFLTASSOCTYPE, S.NODE_TYPE,S.NAME_AR, "
            			   + "COALESCE(S.RETENTIONID, 1) FROM HDSNODE S, HDSNODE F WHERE S.FATHER_ID = F.DKEY";
               }
               else{
            	   sSQL = "SELECT S.DKEY, S.NAME , F.DKEY, F.NAME, S.DFLTASSOCTYPE, S.NODE_TYPE,S.NAME_AR, "
            			   + "NVL(S.RETENTIONID,1) FROM HDSNODE S, HDSNODE F WHERE S.FATHER_ID = F.DKEY";
               }
               
               if ((sDKEYVal != null) && (!sDKEYVal.equals("")))
               {
                    sSQL = sSQL + " AND S.DKEY = ? ";
                    
                    lFieldsWhere.add(new DBUtil.Field("DKEY" , sDKEYVal , 2));
                    bInfos = true;
               }
               if ((sFATHER_IDVal != null) && (!sFATHER_IDVal.equals("")))
               {
                    sSQL = sSQL + " AND S.FATHER_ID = ? ";
                    
                    lFieldsWhere.add(new DBUtil.Field("FATHER_ID" , sFATHER_IDVal , 2));
                    bInfos = true;
               }
               if ((sNAMEVal != null) && (!sNAMEVal.equals("")))
               {
                    sSQL = sSQL + " AND S.NAME LIKE ? ";
                    
                    lFieldsWhere.add(new DBUtil.Field("NAME" , sNAMEVal));
                    bInfos = true;
               }
               if ((sDFLTASSOCTYPEVal != null) && (!sDFLTASSOCTYPEVal.equals("")))
               {
                    sSQL = sSQL + " AND S.DFLTASSOCTYPE = ? ";
                    
                    lFieldsWhere.add(new DBUtil.Field("DFLTASSOCTYPE" , sDFLTASSOCTYPEVal , 2));
                    bInfos = true;
               }
               if ((sNODE_TYPEVal != null) && (!sNODE_TYPEVal.equals("")))
               {
                    sSQL = sSQL + " AND S.NODE_TYPE = ? ";
                    
                    lFieldsWhere.add(new DBUtil.Field("NODE_TYPE" , sNODE_TYPEVal , 2));
                    bInfos = true;
               }
               if ((sSKELETONVal != null) && (!sSKELETONVal.equals("")))
               {
                    sSQL = sSQL + " AND S.SKELETON = ? ";
                    
                    lFieldsWhere.add(new DBUtil.Field("SKELETON" , sSKELETONVal));
                    bInfos = true;
               }
               if ((sDATA_URIVal != null) && (!sDATA_URIVal.equals("")))
               {
                    sSQL = sSQL + " AND S.DATA_URI = ? ";
                    
                    lFieldsWhere.add(new DBUtil.Field("DATA_URI" , sDATA_URIVal));
                    bInfos = true;
               }
               sSQL = sSQL + " ORDER BY S.DKEY, S.NAME ASC";
               
               rs = null;
               if (bInfos)
               {
                    clsStaticData.tra.debug("getNodeByInfos query : " + sSQL);
                    rs = dbHds.execQueryPrepareStatement("HDSNODE" , sSQL , lFieldsWhere);
                    if (rs != null)
                    {
                         while (rs.next())
                         {
                              Element eltNode = new Element("NODE");
                              eltNode.setAttribute("DKEY" , rs.getString(1));
                              eltNode.setAttribute("NAME" , rs.getString(2));
                              eltNode.setAttribute("FATHER_DKEY" , rs.getString(3));
                              eltNode.setAttribute("FATHER_NAME" , rs.getString(4));
                              eltNode.setAttribute("DFLTASSOCTYPE" , rs.getString(5));
                              eltNode.setAttribute("NODE_TYPE" , rs.getString(6));
                              eltNode.setAttribute("NAME_AR" , rs.getString(7));
                              eltNode.setAttribute("RETENTIONID" , rs.getString(8));
                              eltReturn.addContent(eltNode);
                              iNbNodes++;
                         }
                    }
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.closeRS(rs);
               DBUtil.close(dbHds);
          }
          eltReturn.setAttribute("NB" , String.valueOf(iNbNodes));
          return eltReturn;
     }
     
     private String getFatherLstQry(long lNodeID, List<DBUtil.Field> lFieldsWhere)
     {
          String sReturn = "";
          if (this.bDefaultRight)
          {
               String sDfltRight = ", 1";
               sReturn = sReturn + "SELECT -1 AS DKEYCOUNT, HDSNODE.FATHER_ID" + sDfltRight + ", " + "HDSNODELST" + "." + "NUMORDER" + " FROM "
                         + "HDSNODE" + ", " + "HDSNODELST" + " WHERE " + "HDSNODELST" + "." + "NODE_ID" + " = ?" + " AND " + "HDSNODELST" + "."
                         + "FATHER_ID" + " = " + "HDSNODE" + "." + "DKEY" + " UNION ";
               
               lFieldsWhere.add(new DBUtil.Field("HDSNODELST.NODE_ID" , Long.valueOf(lNodeID) , 2));
          }
          sReturn = "SELECT COUNT(HDSNODE.FATHER_ID) AS DKEYCOUNT, HDSNODE.FATHER_ID, SUM(HDSNODERIGHT.HNR_RIGHT0), HDSNODELST.NUMORDER FROM HDSNODE, HDSNODELST, HDSNODERIGHT WHERE HDSNODELST.NODE_ID = ? AND HDSNODELST.FATHER_ID = HDSNODE.DKEY AND ((HDSNODERIGHT.HNR_NODEID = HDSNODE.DKEY)";
          
          lFieldsWhere.add(new DBUtil.Field("HDSNODELST.NODE_ID" , Long.valueOf(lNodeID) , 2));
          if (this.hdsParamsObj.getRightNodeRef())
          {
               sReturn = sReturn + " OR (HDSNODERIGHT.HNR_NODEID = HDSNODE.NODEREFID)";
          }
          sReturn = sReturn + ")";
          sReturn = sReturn + getClauseRight();
          sReturn = sReturn + " GROUP BY HDSNODE.FATHER_ID, HDSNODELST.NUMORDER";
          if (this.bDefaultRight)
          {
               sReturn = sReturn + " ORDER BY 1 DESC";
          }
          return sReturn;
     }
     
     private boolean getFatherLst(Element eltOrigin, long lNodeID)
     {
          long lLastNODEDKEY = -1L;
          boolean bReturn = false;
          ResultSet rsGetFathers = null;
          DBUtil dbHds = null;
          try
          {
               List<DBUtil.Field> lFieldsWhere = new ArrayList();
               dbHds = new DBUtil(this.sHdsDBName);
               String sSqlGetFathers = getFatherLstQry(lNodeID , lFieldsWhere);
               clsStaticData.tra.debug("getFatherLst query : " + sSqlGetFathers);
               rsGetFathers = dbHds.execQueryPrepareStatement("HDSNODE" , sSqlGetFathers , lFieldsWhere);
               if (rsGetFathers != null)
               {
                    while (rsGetFathers.next())
                    {
                         long lCountDkey = rsGetFathers.getLong(1);
                         if ((lCountDkey > 0L) || (lCountDkey == -1L))
                         {
                              long lFatherId = rsGetFathers.getLong("FATHER_ID");
                              if (lLastNODEDKEY != lFatherId)
                              {
                                   lLastNODEDKEY = lFatherId;
                                   boolean bRead = hdsNode.nodeRights.ReadValue(rsGetFathers.getLong(3) , this.bRightUnion , lCountDkey ,
                                             hdsTools.isHdsAdmin(this.sUserCode , this.hdsParamsObj) , lNodeID == getRootId());
                                   if (bRead)
                                   {
                                        bReturn = true;
                                        Element eltLink = new Element("LINK");
                                        eltLink.setAttribute("ID" , String.valueOf(lFatherId));
                                        eltOrigin.addContent(eltLink);
                                   }
                              }
                         }
                    }
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.closeRS(rsGetFathers);
               DBUtil.close(dbHds);
          }
          return bReturn;
     }
     
     private String getSqlQryNodes(String sSelect, String sFrom, String sWhere, List<DBUtil.Field> lFieldsWhere)
     {
          String sReturn = "";
          if (this.bDefaultRight)
          {
               if (sSelect != null)
               {}
               String sDfltRight = ", 1, 1, 1, 1, 1, 1, 1, 1";
               sReturn = sReturn
                         + "SELECT -1 AS DKEYCOUNT, HDSNODE.DKEY, HDSNODE.FATHER_ID, HDSNODE.NAME, HDSNODE.DFLTASSOCTYPE, HDSNODE.NODE_TYPE, HDSNODE.DATA_URI, HDSNODE.SKELETON, HDSNODE.TEMPLATE";
               if (this.hdsParamsObj.getRightNodeRef())
               {
                    sReturn = sReturn + ", HDSNODE.NODEREFID";
               }
               sReturn = sReturn + sDfltRight;
               
               sReturn = sReturn + " FROM " + sFrom;
               sReturn = sReturn + " WHERE " + sWhere;
               sReturn = sReturn + " UNION ";
          }
          else if (hdsTools.isHdsAdmin(this.sUserCode , this.hdsParamsObj))
          {
               if (sSelect != null)
               {}
               String sDfltRight = ", 1, 0, 0, 0, 0, 0, 1, 1";
               sReturn = sReturn
                         + "SELECT -1 AS DKEYCOUNT, HDSNODE.DKEY, HDSNODE.FATHER_ID, HDSNODE.NAME, HDSNODE.DFLTASSOCTYPE, HDSNODE.NODE_TYPE, HDSNODE.DATA_URI, HDSNODE.SKELETON, HDSNODE.TEMPLATE";
               if (this.hdsParamsObj.getRightNodeRef())
               {
                    sReturn = sReturn + ", HDSNODE.NODEREFID";
               }
               sReturn = sReturn + sDfltRight;
               
               sReturn = sReturn + " FROM " + sFrom;
               sReturn = sReturn + " WHERE " + sWhere;
               sReturn = sReturn + " UNION ";
          }
          sReturn = sReturn
                    + "SELECT COUNT(HDSNODE.DKEY) AS DKEYCOUNT, HDSNODE.DKEY, HDSNODE.FATHER_ID, HDSNODE.NAME, HDSNODE.DFLTASSOCTYPE, HDSNODE.NODE_TYPE, HDSNODE.DATA_URI, HDSNODE.SKELETON, HDSNODE.TEMPLATE";
          if (this.hdsParamsObj.getRightNodeRef())
          {
               sReturn = sReturn + ", HDSNODE.NODEREFID";
          }
          sReturn = sReturn
                    + ", SUM(HDSNODERIGHT.HNR_RIGHT0), SUM(HDSNODERIGHT.HNR_RIGHT1), SUM(HDSNODERIGHT.HNR_RIGHT2), SUM(HDSNODERIGHT.HNR_RIGHT3), SUM(HDSNODERIGHT.HNR_RIGHT4), SUM(HDSNODERIGHT.HNR_RIGHT5), SUM(HDSNODERIGHT.HNR_RIGHT6), SUM(HDSNODERIGHT.HNR_RIGHT7) FROM "
                    + sFrom;
          if (sFrom.toUpperCase().indexOf("HDSNODERIGHT") == -1)
          {
               sReturn = sReturn + ", HDSNODERIGHT";
          }
          sReturn = sReturn + " WHERE ((HDSNODERIGHT.HNR_NODEID = HDSNODE.DKEY)";
          if (this.hdsParamsObj.getRightNodeRef())
          {
               sReturn = sReturn + " OR (HDSNODERIGHT.HNR_NODEID = HDSNODE.NODEREFID)";
          }
          sReturn = sReturn + ")";
          sReturn = sReturn + getClauseRight(lFieldsWhere) + " AND (" + sWhere + ")";
          
          sReturn = sReturn
                    + " GROUP BY HDSNODE.DKEY, HDSNODE.FATHER_ID, HDSNODE.NAME, HDSNODE.DFLTASSOCTYPE, HDSNODE.NODE_TYPE, HDSNODE.DATA_URI, HDSNODE.SKELETON, HDSNODE.TEMPLATE";
          if (this.hdsParamsObj.getRightNodeRef())
          {
               sReturn = sReturn + ", HDSNODE.NODEREFID";
          }
          if (this.bDefaultRight)
          {
               sReturn = sReturn + " ORDER BY 2 ASC, 1 DESC";
          }
          return sReturn;
     }
     
     private boolean getQryNodes(Element eltRootQry, String sSelect, String sFrom, String sWhere)
     {
          boolean bReturn = false;
          long lLastNODEDKEY = -1L;
          List<DBUtil.Field> lFieldsWhere = new ArrayList();
          String sQry = getSqlQryNodes(sSelect , sFrom , sWhere , lFieldsWhere);
          clsStaticData.tra.debug("getQryNodes query : " + sQry);
          ResultSet rs = null;
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               rs = dbHds.execQueryPrepareStatement(null , sQry , lFieldsWhere);
               if (rs != null)
               {
                    int iBegRights = 10;
                    if (this.hdsParamsObj.getRightNodeRef())
                    {
                         iBegRights = 11;
                    }
                    while (rs.next())
                    {
                         bReturn = true;
                         long lCountDkey = rs.getLong(1);
                         if ((lCountDkey > 0L) || (lCountDkey == -1L))
                         {
                              long lNodeID = rs.getLong("DKEY");
                              if (lLastNODEDKEY != lNodeID)
                              {
                                   lLastNODEDKEY = lNodeID;
                                   
                                   hdsNode.nodeSystAttr sysattr = new hdsNode.nodeSystAttr();
                                   sysattr.setAttr(lNodeID , rs.getLong("FATHER_ID") , rs.getString("NAME") , rs.getLong("DFLTASSOCTYPE") ,
                                             rs.getLong("NODE_TYPE") , rs.getString("DATA_URI") , rs.getString("SKELETON") , "");
                                   
                                   hdsNode.nodeRights rights = new hdsNode.nodeRights();
                                   rights.setRights(rs.getLong(iBegRights) , rs.getLong(iBegRights + 1) , rs.getLong(iBegRights + 2) ,
                                             rs.getLong(iBegRights + 3) , rs.getLong(iBegRights + 4) , rs.getLong(iBegRights + 5) ,
                                             rs.getLong(iBegRights + 6) , rs.getLong(iBegRights + 7) , this.bRightUnion , lCountDkey ,
                                             hdsTools.isHdsAdmin(this.sUserCode , this.hdsParamsObj) ,
                                             clsStaticData.isReadOnlyAccessMode(this.sUserCode) , false);
                                   if ((rights.Read()) && (nodeFilter(sysattr)))
                                   {
                                        Element eltChild = addDOMElementNode(sysattr , false , 0);
                                        nodeRights2XML(eltChild , rights);
                                        
                                        nodeHasChild(eltChild , sysattr.NodeID() , lFieldsWhere);
                                        
                                        Element eltOrigin = new Element("ORIGIN");
                                        
                                        hdsNode nodeFather = new hdsNode(sysattr.FatherID() , dbSys , dbHds , this.sUserCode , getClauseRight());
                                        if ((nodeFather._bIsLoad) && (nodeFather.Rights().Read()) && (nodeFilter(nodeFather.SystAttr())))
                                        {
                                             Element eltFather = new Element("FATHER");
                                             eltFather.setAttribute("ID" , String.valueOf(sysattr.FatherID()));
                                             eltOrigin.addContent(eltFather);
                                        }
                                        hdsNode.closeNodeCnx(nodeFather);
                                        
                                        getFatherLst(eltOrigin , sysattr.NodeID());
                                        
                                        eltChild.addContent(eltOrigin);
                                        eltRootQry.addContent(eltChild);
                                   }
                              }
                         }
                    }
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.closeRS(rs);
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return bReturn;
     }
     
     public Element getQryNodes(String sQueryArg)
     {
          hdsNode nodeRoot = null;
          String sWhere;
          String sFrom;
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          Element eltReturn;
          try
          {
               if ((sQueryArg != null) && (sQueryArg.length() > 0))
               {
                    clsParams.checkQuery(this.sHdsDBName , "HDSNODE" , "query" , sQueryArg);
               }
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               nodeRoot = new hdsNode(getRootId() , dbSys , dbHds , this.sUserCode , getClauseRight());
               eltReturn = addDOMElementNode(nodeRoot.SystAttr() , false , 0);
               nodeRights2XML(eltReturn , nodeRoot.Rights());
               dbHds.checkQuery(sQueryArg);
               
               String sQry = sQueryArg.toUpperCase();
               int idxSelect = sQry.indexOf("SELECT");
               int idxFrom = sQry.indexOf("FROM");
               int idxWhere = sQry.indexOf("WHERE");
               if ((idxSelect != -1) && (idxFrom != -1))
               {
                    String sSelect = sQueryArg.substring(idxSelect + 6 , idxFrom);
                   
                    if (idxWhere != -1)
                    {
                         sFrom = sQueryArg.substring(idxFrom + 4 , idxWhere);
                         sWhere = sQueryArg.substring(idxWhere + 5);
                    }
                    else
                    {
                         sFrom = sQueryArg.substring(idxFrom + 4);
                         sWhere = "";
                    }
                    getQryNodes(eltReturn , sSelect , sFrom , sWhere);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
               eltReturn = hdsTools.eltReturn(-1 , null);
          }
          finally
          {
               hdsNode.closeNodeCnx(nodeRoot);
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return eltReturn;
     }
     
     public long getNodeIdFromPath(long lParentIdArg, String sFolderPathArg, String sSepArg, boolean bCreateArg)
     {
          return getNodeIdFromPath(lParentIdArg , sFolderPathArg , sSepArg , bCreateArg , false , null);
     }
     
     public long getNodeIdFromPath(long lParentIdArg, String sFolderPathArg, String sSepArg, boolean bCreateArg, Hashtable<String, String> htRecXml)
     {
          return getNodeIdFromPath(lParentIdArg , sFolderPathArg , sSepArg , bCreateArg , false , htRecXml);
     }
     
     public long getNodeIdRefFromPath(long lParentIdArg, String sFolderPathArg, String sSepArg, boolean bCreateArg)
     {
          return getNodeIdFromPath(lParentIdArg , sFolderPathArg , sSepArg , bCreateArg , true , null);
     }
     
     public long getNodeIdRefFromPath(long lParentIdArg, String sFolderPathArg, String sSepArg, boolean bCreateArg,
               Hashtable<String, String> htRecXml)
     {
          return getNodeIdFromPath(lParentIdArg , sFolderPathArg , sSepArg , bCreateArg , true , htRecXml);
     }
     
     public long getNodeIdFromPath(long lParentIdArg, String sFolderPathArg, String sSepArg, boolean bCreateArg, boolean bRefNode,
               Hashtable<String, String> htRecXml)
     {
          DBLock.RecordLock lock = null;
          
          long lReturn = -1L;
          String sSep;
          if ((sSepArg != null) && (!sSepArg.equals("")))
          {
               sSep = sSepArg;
          }
          else
          {
               sSep = "/\\";
          }
          long lParentId;
          if (lParentIdArg == -1L)
          {
               lParentId = getRootId();
          }
          else
          {
               lParentId = lParentIdArg;
          }
          hdsNodeRight objHdsNodeRight = null;
          
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          ResultSet rs = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               objHdsNodeRight = new hdsNodeRight(dbHds , this.hdsParamsObj);
               
               boolean bFirst = true;
               UpdateLinksAndFT ftObj = new UpdateLinksAndFT();
               StringTokenizer stkFolderPath = new StringTokenizer(sFolderPathArg , sSep);
               while ((stkFolderPath.hasMoreTokens()) && (lParentId != -1L))
               {
                    String sNodeName = stkFolderPath.nextToken();
                    if ((sNodeName != null) && (!sNodeName.equals("")))
                    {
                         String sNodeRef = null;
                         
                         int idx1 = sNodeName.indexOf("$[");
                         if (idx1 > -1)
                         {
                              int idx2 = sNodeName.indexOf(']' , idx1);
                              if (idx2 > -1)
                              {
                                   sNodeRef = sNodeName.substring(idx1 + 2 , idx2);
                                   sNodeName = sNodeName.substring(0 , idx1) + sNodeName.substring(idx2 + 1);
                              }
                         }
                         if (bCreateArg)
                         {
                              lock = DBLock.getInstance(clsStaticData.dPortalDBName).lockRecord(String.valueOf(lParentId) , sNodeName , "");
                         }
                         String sSQL = "SELECT DKEY FROM HDSNODE WHERE FATHER_ID = ?  AND NAME = ?";
                         clsStaticData.tra.debug("getNodeIdFromPath query : " + sSQL);
                         List<DBUtil.Field> lFieldsWhere = new ArrayList();
                         lFieldsWhere.add(new DBUtil.Field("FATHER_ID" , Long.valueOf(lParentId) , 2));
                         
                         lFieldsWhere.add(new DBUtil.Field("NAME" , sNodeName));
                         rs = dbHds.execQueryPrepareStatement("HDSNODE" , sSQL , lFieldsWhere);
                         if ((rs != null) && (rs.next()))
                         {
                              if (bCreateArg)
                              {
                                   DBLock.unlockRecord(lock);
                                   lock = null;
                              }
                              lParentId = rs.getLong("DKEY");
                              if (bFirst)
                              {
                                   bFirst = false;
                                   lReturn = lParentId;
                              }
                              DBUtil.closeRS(rs);
                              rs = null;
                              
                              String sRecXml = null;
                              if (htRecXml != null)
                              {
                                   Vector<DBUtil.Field> vFields = new Vector();
                                   sRecXml = (String) htRecXml.get(sNodeName);
                                   vFields.add(new DBUtil.Field("VALUECODE" , sRecXml));
                                   
                                   lFieldsWhere = new ArrayList();
                                   lFieldsWhere.add(new DBUtil.Field("DKEY" , Long.valueOf(lParentId)));
                                   
                                   dbHds.execUpdatePrepareStatement("HDSNODE" , vFields , lFieldsWhere);
                              }
                         }
                         else if (bCreateArg)
                         {
                              if (sNodeRef != null)
                              {
                                   long lNodeIdRef = -1L;
                                   try
                                   {
                                        lNodeIdRef = Long.parseLong(sNodeRef);
                                   }
                                   catch (Exception e)
                                   {
                                        lNodeIdRef = getNodeIdFromPath(getRootId() , sNodeRef , sSepArg , false);
                                   }
                                   if (lNodeIdRef != -1L)
                                   {
                                        StringBuffer sbMsg = new StringBuffer();
                                        String sRecXml = null;
                                        if (htRecXml != null)
                                        {
                                             sRecXml = (String) htRecXml.get(sNodeName);
                                        }
                                        lParentId = addNode(lParentId , sNodeName , hdsNodeRight.getFullRight() , lNodeIdRef , -1L , -1L , true ,
                                                  true , sbMsg , sRecXml,sNodeName);
                                        DBLock.unlockRecord(lock);
                                        lock = null;
                                   }
                                   else
                                   {
                                        clsStaticData.tra.error("nodeRef not found : " + sNodeRef);
                                   }
                              }
                              else
                              {
                                   hdsNode nodeCur = new hdsNode(lParentId , dbSys , dbHds , null , getClauseRight());
                                   
                                   nodeCur.Rights().LkNode(true);
                                   String sRecXml = null;
                                   if (htRecXml != null)
                                   {
                                        sRecXml = (String) htRecXml.get(sNodeName);
                                   }
                                   lParentId = nodeCur.addChildNodeLck(sNodeName , -1L , -1L , null , hdsNode.skeletonValues.getSkelVal(bRefNode) ,
                                             "-1" , ftObj , sRecXml,sNodeName);
                                   DBLock.unlockRecord(lock);
                                   lock = null;
                                   if ((nodeCur.SystAttr().NodeID() != getRootId()) && (this.bRightToAdd))
                                   {
                                        objHdsNodeRight.dupliqRights(lParentId , nodeCur.SystAttr().NodeID() , false , hdsNodeRight.getFullRight());
                                   }
                                   hdsNode.closeNodeCnx(nodeCur);
                              }
                              if (bFirst)
                              {
                                   bFirst = false;
                                   lReturn = lParentId;
                              }
                         }
                         else
                         {
                              lParentId = -1L;
                         }
                    }
               }
               if (bCreateArg)
               {
                    ftObj.doTIJob(dbSys);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
               lParentId = -1L;
          }
          finally
          {
               DBLock.unlockRecord(lock);
               if (objHdsNodeRight != null)
               {
                    objHdsNodeRight.close();
               }
               DBUtil.closeRS(rs);
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          if (!bRefNode)
          {
               lReturn = lParentId;
          }
          return lReturn;
     }
     
     public void canAccess(long lParentIdArg, String sFolderPathArg, String sSepArg, boolean bElement) throws ESException
     {
          long lId = verifyPath(lParentIdArg , sFolderPathArg , sSepArg , bElement);
          if (lId <= 0L)
          {
               if (lId == -1L)
               {
                    throw new ESException("UnexpectedError" , new String[] {
                              sFolderPathArg });
               }
               if (lId == -3L)
               {
                    throw new ESException("NoAccessRight" , new String[] {
                              sFolderPathArg });
               }
               if (lId == -6L)
               {
                    throw new ESException("DoesNotExist" , new String[] {
                              sFolderPathArg });
               }
          }
     }
     
     public long verifyPath(long lParentIdArg, String sFolderPathArg, String sSepArg, boolean bElement)
     {
          long lReturn = -1L;
          String sSep;
          if ((sSepArg != null) && (!sSepArg.equals("")))
          {
               sSep = sSepArg;
          }
          else
          {
               sSep = "/\\";
          }
          long lParentId;
          if (lParentIdArg == -1L)
          {
               lParentId = getRootId();
          }
          else
          {
               lParentId = lParentIdArg;
          }
          hdsNodeRight objHdsNodeRight = null;
          
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          ResultSet rs = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               objHdsNodeRight = new hdsNodeRight(dbHds , this.hdsParamsObj);
               StringTokenizer stkFolderPath = new StringTokenizer(sFolderPathArg , sSep);
               while ((stkFolderPath.hasMoreTokens()) && (lParentId != -1L))
               {
                    String sNodeName = stkFolderPath.nextToken();
                    if ((!stkFolderPath.hasMoreTokens()) && (bElement))
                    {
                         String sEltName = sNodeName;
                         if ((sEltName != null) && (sEltName.length() > 0))
                         {
                              String sSQL = "SELECT DKEY, OBJ_DBNAME, OBJ_TABLENAME, OBJ_DKEY FROM HDSDATALST WHERE NODE_ID = ? AND NAME = ?";
                              
                              clsStaticData.tra.debug("verifyPath query : " + sSQL);
                              List<DBUtil.Field> lFieldsWhere = new ArrayList();
                              lFieldsWhere.add(new DBUtil.Field("NODE_ID" , Long.valueOf(lParentId) , 2));
                              lFieldsWhere.add(new DBUtil.Field("NAME" , sEltName));
                              rs = dbHds.execQueryPrepareStatement("HDSDATALST" , sSQL , lFieldsWhere);
                              if ((rs != null) && (rs.next()))
                              {
                                  /* hdsObjectRight objHdsObjectRight = new hdsObjectRight(this.sHdsDBName);
                                   boolean[] bTabRights = objHdsObjectRight.getRights(rs.getString("OBJ_DBNAME") , rs.getString("OBJ_TABLENAME") ,
                                             rs.getString("OBJ_DKEY") , this.sUserCode , getObjClauseRight());
                                   if (bTabRights[0] )
                                   {
                                        lReturn = -3L;
                                        break;
                                   }*/
                                   lReturn = lParentId;
                              }
                              else
                              {
                                   lReturn = -6L;
                                   break;
                              }
                              boolean[] bTabRights;
                              DBUtil.closeRS(rs);
                         }
                    }
                    else if ((sNodeName != null) && (sNodeName.length() > 0))
                    {
                         String sSQL = "SELECT DKEY FROM HDSNODE WHERE FATHER_ID = ? AND NAME = ?";
                         
                         clsStaticData.tra.debug("verifyPath query : " + sSQL);
                         List<DBUtil.Field> lFieldsWhere = new ArrayList();
                         lFieldsWhere.add(new DBUtil.Field("FATHER_ID" , Long.valueOf(lParentId) , 2));
                         lFieldsWhere.add(new DBUtil.Field("NAME" , sNodeName));
                         rs = dbHds.execQueryPrepareStatement("HDSNODE" , sSQL , lFieldsWhere);
                         if ((rs != null) && (rs.next()))
                         {
                              lParentId = rs.getLong("DKEY");
                              boolean[] bTabRights = objHdsNodeRight.getRights(lParentId , this.sUserCode);
                              if (bTabRights[0])
                              {
                                   lReturn = -3L;
                                   break;
                              }
                              lReturn = lParentId;
                         }
                         else
                         {
                              lReturn = -6L;
                              break;
                         }
                         boolean[] bTabRights;
                         DBUtil.closeRS(rs);
                    }
               }
          }
          catch (Exception e)
          {
               lReturn = -1L;
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               if (objHdsNodeRight != null)
               {
                    objHdsNodeRight.close();
               }
               DBUtil.closeRS(rs);
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return lReturn;
     }
     
     public long duplicPath(long lParentIdArg, long lParentIdRefArg, String sFolderPathArg, String sSepArg)
     {
          DBLock.RecordLock lock = null;
          
          ResultSet rs = null;
          long lReturn = -1L;
          if (lParentIdArg != lParentIdRefArg)
          {
               String sSep;
               if ((sSepArg != null) && (!sSepArg.equals("")))
               {
                    sSep = sSepArg;
               }
               else
               {
                    sSep = "/\\";
               }
               long lParentId;
               if (lParentIdArg == -1L)
               {
                    lParentId = getRootId();
               }
               else
               {
                    lParentId = lParentIdArg;
               }
               if ((lParentIdRefArg != -1L) && (lParentIdRefArg != getRootId()))
               {
                    long lParentIdRef = lParentIdRefArg;
                    
                    hdsNodeRight objHdsNodeRight = null;
                    DBUtil dbHds = null;
                    DBUtil dbSys = null;
                    try
                    {
                         dbHds = new DBUtil(this.sHdsDBName);
                         dbSys = new DBUtil(clsStaticData.dPortalDBName);
                         objHdsNodeRight = new hdsNodeRight(dbHds , this.hdsParamsObj);
                         
                         UpdateLinksAndFT ftObj = new UpdateLinksAndFT();
                         StringTokenizer stkFolderPath = new StringTokenizer(sFolderPathArg , sSep);
                         while ((stkFolderPath.hasMoreTokens()) && (lParentId != -1L) && (lParentIdRef != -1L))
                         {
                              String sNodeName = stkFolderPath.nextToken();
                              if ((sNodeName != null) && (!sNodeName.equals("")))
                              {
                                   lock = DBLock.getInstance(clsStaticData.dPortalDBName).lockRecord(String.valueOf(lParentId) , sNodeName , "");
                                   String sSQL = "SELECT DKEY, SKELETON, NODE_TYPE, DFLTASSOCTYPE FROM HDSNODE WHERE (FATHER_ID = ? OR FATHER_ID = ?) AND NAME = ? ORDER BY DKEY ASC";
                                   
                                   clsStaticData.tra.debug("duplicPath query : " + sSQL);
                                   List<DBUtil.Field> lFieldsWhere = new ArrayList();
                                   lFieldsWhere.add(new DBUtil.Field("FATHER_ID" , Long.valueOf(lParentIdRef) , 2));
                                   lFieldsWhere.add(new DBUtil.Field("FATHER_ID" , Long.valueOf(lParentId) , 2));
                                   lFieldsWhere.add(new DBUtil.Field("NAME" , sNodeName));
                                   rs = dbHds.execQueryPrepareStatement("HDSNODE" , sSQL , lFieldsWhere);
                                   if (rs != null)
                                   {
                                        long lDfltAssoc = -1L;
                                        long lNodeType = -1L;
                                        lParentIdRef = -1L;
                                        long lNodeId = -1L;
                                        if (rs.next())
                                        {
                                             if (hdsNode.skeletonValues.isRef(rs.getString("SKELETON")))
                                             {
                                                  lDfltAssoc = rs.getLong("DFLTASSOCTYPE");
                                                  lNodeType = rs.getLong("NODE_TYPE");
                                                  lParentIdRef = rs.getLong("DKEY");
                                             }
                                             else
                                             {
                                                  lNodeId = rs.getLong("DKEY");
                                                  lReturn = lNodeId;
                                             }
                                        }
                                        if (rs.next())
                                        {
                                             if (hdsNode.skeletonValues.isRef(rs.getString("SKELETON")))
                                             {
                                                  lDfltAssoc = rs.getLong("DFLTASSOCTYPE");
                                                  lNodeType = rs.getLong("NODE_TYPE");
                                                  lParentIdRef = rs.getLong("DKEY");
                                             }
                                             else
                                             {
                                                  lNodeId = rs.getLong("DKEY");
                                                  lReturn = lNodeId;
                                             }
                                        }
                                        if ((lParentIdRef != -1L) && (lNodeId == -1L))
                                        {
                                             hdsNode nodeCur = new hdsNode(lParentId , dbSys , dbHds , null , getClauseRight());
                                             
                                             nodeCur.Rights().LkNode(true);
                                             
                                             lParentId = nodeCur.addChildNode(sNodeName , lDfltAssoc , lNodeType , null ,
                                                       hdsNode.skeletonValues.getDuplicFromRef(lParentIdRef) , "-1" , String.valueOf(lParentIdRef) ,
                                                       ftObj , null,sNodeName);
                                             
                                             DBLock.unlockRecord(lock);
                                             lock = null;
                                             lReturn = lParentId;
                                             if ((nodeCur.SystAttr().NodeID() != getRootId()) && (this.bRightToAdd))
                                             {
                                                  objHdsNodeRight.dupliqRights(lParentId , nodeCur.SystAttr().NodeID() , false ,
                                                            hdsNodeRight.getFullRight());
                                             }
                                             hdsNode.closeNodeCnx(nodeCur);
                                        }
                                        else if (lNodeId != -1L)
                                        {
                                             lParentId = lNodeId;
                                        }
                                        else
                                        {
                                             lParentId = -1L;
                                        }
                                   }
                                   DBLock.unlockRecord(lock);
                                   lock = null;
                                   DBUtil.closeRS(rs);
                                   rs = null;
                              }
                         }
                         ftObj.doTIJob(dbSys);
                    }
                    catch (Exception e)
                    {
                         clsStaticData.tra.error(e.getMessage() , e);
                         lParentId = -1L;
                    }
                    finally
                    {
                         DBLock.unlockRecord(lock);
                         lock = null;
                         if (objHdsNodeRight != null)
                         {
                              objHdsNodeRight.close();
                         }
                         DBUtil.closeRS(rs);
                         DBUtil.close(dbSys);
                         DBUtil.close(dbHds);
                    }
               }
          }
          return lReturn;
     }
     
     public long getNodeIdFromTruncPath(long lParentIdArg, String sFolderPathArg, String sSepArg)
     {
          long lReturn = -1L;
          String sSep;
          if ((sSepArg != null) && (!sSepArg.equals("")))
          {
               sSep = sSepArg;
          }
          else
          {
               sSep = "/\\";
          }
          long lParentId;
          if (lParentIdArg == -1L)
          {
               lParentId = getRootId();
          }
          else
          {
               lParentId = lParentIdArg;
          }
          DBUtil dbHds = null;
          ResultSet rs = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               StringTokenizer stkFolderPath = new StringTokenizer(sFolderPathArg , sSep);
               while ((stkFolderPath.hasMoreTokens()) && (lParentId != -1L))
               {
                    String sNodeName = stkFolderPath.nextToken();
                    if ((sNodeName != null) && (!sNodeName.equals("")))
                    {
                         String sSQL = "SELECT DKEY FROM HDSNODE WHERE FATHER_ID = ? AND NAME LIKE ?";
                         
                         clsStaticData.tra.debug("getNodeIdFromTruncPath query : " + sSQL);
                         List<DBUtil.Field> lFieldsWhere = new ArrayList();
                         lFieldsWhere.add(new DBUtil.Field("FATHER_ID" , Long.valueOf(lParentId) , 2));
                         lFieldsWhere.add(new DBUtil.Field("NAME" , sNodeName + "%'"));
                         rs = dbHds.execQueryPrepareStatement("HDSNODE" , sSQL , lFieldsWhere);
                         if ((rs != null) && (rs.next()))
                         {
                              lParentId = rs.getLong("DKEY");
                         }
                         else
                         {
                              lParentId = -1L;
                         }
                    }
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
               lParentId = -1L;
          }
          finally
          {
               DBUtil.closeRS(rs);
               DBUtil.close(dbHds);
          }
          lReturn = lParentId;
          return lReturn;
     }
     
     private boolean isFatherList(String sNodeID, String sFatherID)
     {
          DBUtil dbHds = null;
          boolean bReturn = false;
          ResultSet rs = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               String sSQL = "SELECT DKEY FROM HDSNODELST WHERE NODE_ID = ? AND FATHER_ID = ?";
               
               clsStaticData.tra.debug("verifyNodesPath query : " + sSQL);
               List<DBUtil.Field> lFieldsWhere = new ArrayList();
               lFieldsWhere.add(new DBUtil.Field("NODE_ID" , sNodeID , 2));
               lFieldsWhere.add(new DBUtil.Field("FATHER_ID" , sFatherID , 2));
               rs = dbHds.execQueryPrepareStatement("HDSNODELST" , sSQL , lFieldsWhere);
               if ((rs != null) && (rs.next()))
               {
                    bReturn = true;
               }
          }
          catch (Exception e)
          {}
          finally
          {
               DBUtil.closeRS(rs);
               DBUtil.close(dbHds);
          }
          return bReturn;
     }
     
     public Element verifyNodesPath(String sTreePathToVerify)
     {
          boolean bValidPath = true;
          Element eltReturn = new Element("verifyNodesPath");
          String sSubPathToVerify = sTreePathToVerify;
          String sFatherID = "";
          String sNodeID = "";
          String sNodeIndice = "";
          hdsNode nodeCur = null;
          while (!sSubPathToVerify.equals(""))
          {
               sFatherID = sNodeID;
               int iNodeIDX = sSubPathToVerify.indexOf('/');
               if (iNodeIDX != -1)
               {
                    int iIndiceIDX = sSubPathToVerify.indexOf('|');
                    sNodeID = sSubPathToVerify.substring(0 , iIndiceIDX);
                    sNodeIndice = sSubPathToVerify.substring(iIndiceIDX + 1 , iNodeIDX);
                    if (iNodeIDX < sSubPathToVerify.length())
                    {
                         sSubPathToVerify = sSubPathToVerify.substring(iNodeIDX + 1);
                    }
                    else
                    {
                         sSubPathToVerify = "";
                    }
               }
               else
               {
                    int iIndiceIDX = sSubPathToVerify.indexOf('|');
                    sNodeID = sSubPathToVerify.substring(0 , iIndiceIDX);
                    sNodeIndice = sSubPathToVerify.substring(iIndiceIDX + 1);
                    sSubPathToVerify = "";
               }
               try
               {
                    nodeCur = null;
                    nodeCur = new hdsNode(new Long(sNodeID).longValue() , this.sHdsDBName , this.sUserCode , getClauseRight());
                    if ((nodeCur != null) && (nodeCur._bIsLoad))
                    {
                         if ((nodeCur.Rights().Read()) && (nodeFilter(nodeCur.SystAttr())))
                         {
                              boolean bIsCorrectFather = false;
                              if ((!sFatherID.equals("")) && (nodeCur.SystAttr().FatherID() != new Long(sFatherID).longValue()))
                              {
                                   if (this.bNodeLstMode)
                                   {
                                        bIsCorrectFather = isFatherList(sNodeID , sFatherID);
                                   }
                              }
                              else
                              {
                                   bIsCorrectFather = true;
                              }
                              if (!bIsCorrectFather)
                              {
                                   eltReturn.setAttribute("NodeId" , sNodeID);
                                   eltReturn.setAttribute("nodeIndice" , sNodeIndice);
                                   eltReturn.setText("Moved");
                                   sSubPathToVerify = "";
                                   bValidPath = false;
                              }
                         }
                         else
                         {
                              eltReturn.setAttribute("NodeId" , sNodeID);
                              eltReturn.setAttribute("nodeIndice" , sNodeIndice);
                              eltReturn.setText("Inaccessible");
                              sSubPathToVerify = "";
                              bValidPath = false;
                         }
                    }
                    else
                    {
                         eltReturn.setAttribute("NodeId" , sNodeID);
                         eltReturn.setAttribute("nodeIndice" , sNodeIndice);
                         eltReturn.setText("Deleted");
                         sSubPathToVerify = "";
                         bValidPath = false;
                    }
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error(e.getMessage() , e);
                    
                    eltReturn.setAttribute("NodeId" , sNodeID);
                    eltReturn.setAttribute("nodeIndice" , sNodeIndice);
                    eltReturn.setText("ErrorDBConnection");
                    sSubPathToVerify = "";
                    bValidPath = false;
               }
               finally
               {
                    hdsNode.closeNodeCnx(nodeCur);
               }
          }
          if (bValidPath)
          {
               eltReturn.setAttribute("NodeId" , sNodeID);
               eltReturn.setAttribute("nodeIndice" , sNodeIndice);
               eltReturn.setText("Readable");
          }
          return eltReturn;
     }
     
     private boolean isChildren(long lParentNodeId, long lChildrenNodeId)
     {
          boolean bReturn = false;
          ResultSet rs = null;
          long lNodeIdBcl = lChildrenNodeId;
          
          String sQry = "SELECT FATHER_ID FROM HDSNODE WHERE DKEY = ?";
          
          DBUtil dbHds = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               while ((lNodeIdBcl != getRootId()) && (!bReturn))
               {
                    List<DBUtil.Field> lFieldsWhere = new ArrayList();
                    lFieldsWhere.add(new DBUtil.Field("DKEY" , Long.valueOf(lNodeIdBcl) , 2));
                    rs = dbHds.execQueryPrepareStatement("HDSNODE" , sQry , lFieldsWhere);
                    if ((rs != null) && (rs.next()))
                    {
                         lNodeIdBcl = rs.getLong(1);
                         if (lNodeIdBcl == lParentNodeId)
                         {
                              bReturn = true;
                         }
                    }
                    DBUtil.closeRS(rs);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.closeRS(rs);
               DBUtil.close(dbHds);
          }
          return bReturn;
     }
     
     public long getIDFromNodeDfltAssoc(Vector<String> vectNode, long lNodeID, long lDfltAssocType)
     {
          long lReturn = -1L;
          
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               
               lReturn = getIDFromNodeDfltAssoc(dbSys , dbHds , vectNode , lNodeID , lDfltAssocType , false);
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return lReturn;
     }
     
     private long getIDFromNodeDfltAssoc(DBUtil dbSys, DBUtil dbHds, Vector<String> vectNode, long lNodeID, long lDfltAssocType, boolean bBatch)
     {
          hdsNode node = null;
          
          long lReturn = -1L;
          node = null;
          Vector<String> vectChild = null;
          try
          {
               node = new hdsNode(lNodeID , dbSys , dbHds , bBatch ? null : this.sUserCode , getClauseRight());
               boolean bIsInGroup;
               if (node.SystAttr().DfltAssocType() != -1L)
               {
                    try
                    {
                         prfProfileHDSAPI objHDSProfileOfNode = getHDSProfile(node.SystAttr().DfltAssocType());
                         prfProfileHDSAPI objHDSProfileToFind = getHDSProfile(lDfltAssocType);
                         bIsInGroup = objHDSProfileOfNode.isInGroup(objHDSProfileToFind);
                    }
                    catch (Exception e)
                    {
                         clsStaticData.tra.error(e.getMessage() , e);
                         bIsInGroup = false;
                    }
               }
               else
               {
                    bIsInGroup = false;
               }
               if ((node.SystAttr().DfltAssocType() == lDfltAssocType) || (bIsInGroup))
               {
                    lReturn = lNodeID;
                    if ((vectNode != null) && (!vectNode.contains(String.valueOf(lNodeID))))
                    {
                         vectNode.add(String.valueOf(lNodeID));
                    }
               }
               vectChild = getChildren(node.SystAttr().NodeID());
               for (int i = 0; i < vectChild.size(); i++)
               {
                    long nodeIDBcl = Long.parseLong((String) vectChild.get(i));
                    lReturn = getIDFromNodeDfltAssoc(dbSys , dbHds , vectNode , nodeIDBcl , lDfltAssocType , bBatch);
                    if ((vectNode == null) && (lReturn != -1L))
                    {
                         break;
                    }
               }
          }
          catch (ESException ese)
          {
               clsStaticData.tra.error(ese.getMessage() , ese);
          }
          finally
          {
               hdsNode.closeNodeCnx(node);
          }
          return lReturn;
     }
     
     public Vector<String> getSubPathsFromDfltType(long lNodeIdParent, long lDfltAssoc, String sSepPath)
     {
          Vector<String> vectReturn = new Vector();
          
          DBUtil dbHds = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               getSubPathsFromDfltType(dbHds , lNodeIdParent , lDfltAssoc , -1L , vectReturn , "" , sSepPath);
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.close(dbHds);
          }
          return vectReturn;
     }
     
     private void getSubPathsFromDfltType(DBUtil dbHds, long lNodeIdParent, long lDfltAssoc, long lNodeType, Vector<String> vectSubPaths,
               String sPrefixSubPath, String sSepPath)
     {
          if ((lDfltAssoc != -1L) || (lNodeType != -1L))
          {
               String sSQL = null;
               ResultSet rs = null;
               Vector<Long> vectChildrenId = new Vector();
               Vector<String> vectChildrenName = new Vector();
               Vector<Long> vectChildrenDfltAssoc = new Vector();
               Vector<Long> vectChildrenNodeType = new Vector();
               try
               {
                    sSQL = "SELECT DKEY, NAME, DFLTASSOCTYPE, NODE_TYPE FROM HDSNODE WHERE FATHER_ID = ? ORDER BY DKEY";
                    
                    clsStaticData.tra.debug("getSubPathsFromDfltType query : " + sSQL);
                    List<DBUtil.Field> lFieldsWhere = new ArrayList();
                    lFieldsWhere.add(new DBUtil.Field("FATHER_ID" , Long.valueOf(lNodeIdParent) , 2));
                    rs = dbHds.execQueryPrepareStatement("HDSNODE" , sSQL , lFieldsWhere);
                    if (rs != null)
                    {
                         while (rs.next())
                         {
                              vectChildrenId.add(new Long(rs.getLong("DKEY")));
                              vectChildrenName.add(rs.getString("NAME"));
                              vectChildrenDfltAssoc.add(new Long(rs.getLong("DFLTASSOCTYPE")));
                              vectChildrenNodeType.add(new Long(rs.getLong("NODE_TYPE")));
                         }
                    }
               }
               catch (SQLException sqle)
               {
                    clsStaticData.tra.error(sqle.getMessage() , sqle);
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error(e.getMessage() , e);
               }
               finally
               {
                    DBUtil.closeRS(rs);
               }
               int iSize = vectChildrenId.size();
               for (int i = 0; i < iSize; i++)
               {
                    long lNodeIdTmp = ((Long) vectChildrenId.get(i)).longValue();
                    long lDfltAssocTmp = ((Long) vectChildrenDfltAssoc.get(i)).longValue();
                    long lNodeTypeTmp = ((Long) vectChildrenNodeType.get(i)).longValue();
                    String sNameTmp = (String) vectChildrenName.get(i);
                    String sSubPatTmp;
                    if (sPrefixSubPath.length() > 0)
                    {
                         sSubPatTmp = sPrefixSubPath + sSepPath + sNameTmp;
                    }
                    else
                    {
                         sSubPatTmp = sNameTmp;
                    }
                    boolean bIsInGroup = false;
                    if ((lDfltAssoc != -1L) && (lDfltAssocTmp != -1L) && (lDfltAssoc != lDfltAssocTmp))
                    {
                         try
                         {
                              prfProfileHDSAPI objHDSProfileOfNode = getHDSProfile(lDfltAssocTmp);
                              prfProfileHDSAPI objHDSProfileToFind = getHDSProfile(lDfltAssoc);
                              bIsInGroup = objHDSProfileOfNode.isInGroup(objHDSProfileToFind);
                         }
                         catch (Exception e)
                         {
                              clsStaticData.tra.error(e.getMessage() , e);
                              bIsInGroup = false;
                         }
                    }
                    if (((lDfltAssoc != -1L) && ((lDfltAssoc == lDfltAssocTmp) || (bIsInGroup)))
                              || ((lNodeType != -1L) && (lNodeType == lNodeTypeTmp)))
                    {
                         vectSubPaths.add(sSubPatTmp);
                    }
                    getSubPathsFromDfltType(dbHds , lNodeIdTmp , lDfltAssoc , lNodeType , vectSubPaths , sSubPatTmp , sSepPath);
               }
          }
     }
     
     public Vector<String> getChildren(long lParentId)
     {
          DBUtil dbHds = null;
          Vector<String> vectReturn = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               vectReturn = getChildren(dbHds , lParentId);
          }
          catch (SQLException sqle)
          {
               clsStaticData.tra.error(sqle.getMessage() , sqle);
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.close(dbHds);
          }
          return vectReturn;
     }
     
     private Vector<String> getChildren(DBUtil dbHds, long lParentId)
     {
          String sSQL = null;
          ResultSet rs = null;
          Vector<String> vectReturn = null;
          try
          {
               vectReturn = new Vector();
               sSQL = "SELECT DKEY, " + this.sNodeSortArg + " FROM " + "HDSNODE" + " WHERE FATHER_ID= ?" + " ORDER BY " + getNodeSort();
               
               clsStaticData.tra.debug("getChildren query : " + sSQL);
               List<DBUtil.Field> lFieldsWhere = new ArrayList();
               lFieldsWhere.add(new DBUtil.Field("FATHER_ID" , Long.valueOf(lParentId) , 2));
               rs = dbHds.execQueryPrepareStatement("HDSNODE" , sSQL , lFieldsWhere);
               if (rs != null)
               {
                    while (rs.next())
                    {
                         vectReturn.add(rs.getString(1));
                    }
               }
          }
          catch (SQLException sqle)
          {
               clsStaticData.tra.error(sqle.getMessage() , sqle);
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.closeRS(rs);
          }
          return vectReturn;
     }
     
     private void commit(DBUtil db, boolean bCommit)
     {
          try
          {
               if (bCommit)
               {
                    db.commit();
               }
               else
               {
                    db.rollback();
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
     }
     
     private boolean setAutoCommit(DBUtil db, boolean bAutoCommit)
     {
          boolean bReturn = true;
          try
          {
               bReturn = db.getAutoCommit();
               db.setAutoCommit(bAutoCommit);
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          return bReturn;
     }
     
     public Element addNode(long lParentIdArg, String sNodeNameArg, boolean[] bRightsArg, long lNodeIdOrigArg, long lDftlAssocArg, long lNodeTypeArg, String sNodeNameAr)
     {
          StringBuffer sbMsg = new StringBuffer();
          long lNodeId = addNode(lParentIdArg , sNodeNameArg , bRightsArg , lNodeIdOrigArg , lDftlAssocArg , lNodeTypeArg , true , false , sbMsg,sNodeNameAr);
          Element eltReturn;
          if (lNodeId >= 0L)
          {
               eltReturn = getOneLevelNode(lNodeId);
          }
          else
          {
               eltReturn = hdsTools.eltReturn((int) lNodeId , sbMsg.toString());
          }
          return eltReturn;
     }
     
     public long addNode(long lParentIdArg, String sNodeNameArg, boolean[] bRightsArg, long lNodeIdOrigArg, long lDftlAssocArg, long lNodeTypeArg,
               boolean bFull, boolean bBatch, StringBuffer sbMsg,String sNodeNameAr)
     {
          return addNode(lParentIdArg , sNodeNameArg , bRightsArg , lNodeIdOrigArg , lDftlAssocArg , lNodeTypeArg , bFull , bBatch , sbMsg , null,sNodeNameAr);
     }
     
     public long addNode(long lParentIdArg, String sNodeNameArg, boolean[] bRightsArg, long lNodeIdOrigArg, long lDftlAssocArg, long lNodeTypeArg,
               boolean bFull, boolean bBatch, StringBuffer sbMsg, String sRecXml,String sNodeNameAr)
     {
          hdsNode nodeCur = null;
          String sMsg = "";
          long lBegin = System.currentTimeMillis();
          hdsNodeRight objHdsNodeRight = null;
          Vector<HDS> vAddedNodes = new Vector();
          
          long lReturn = -1L;
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               objHdsNodeRight = new hdsNodeRight(dbHds , this.hdsParamsObj);
               nodeCur = new hdsNode(lParentIdArg , dbSys , dbHds , bBatch ? null : this.sUserCode , getClauseRight());
               if ((nodeCur._bIsLoad) && ((nodeCur.Rights().LkNode()) || (bBatch)))
               {
                    boolean bBool = this.lckmng.lock(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lParentIdArg));
                    if (bBool)
                    {
                         if (lNodeIdOrigArg > 0L)
                         {
                              if ((lNodeIdOrigArg != lParentIdArg) && (!isChildren(lNodeIdOrigArg , lParentIdArg)))
                              {
                                   hdsNode nodeModel = new hdsNode(lNodeIdOrigArg , dbSys , dbHds , bBatch ? null : this.sUserCode ,
                                             getClauseRight());
                                   if (nodeModel._bIsLoad)
                                   {
                                        boolean bAutoCommit = setAutoCommit(dbHds , false);
                                        
                                        UpdateLinksAndFT ftObj = new UpdateLinksAndFT();
                                        lReturn = duplicateNode(dbSys , dbHds , nodeCur , sNodeNameArg , nodeModel , nodeModel.SystAttr().isRef() ,
                                                  bRightsArg , bFull , ftObj , vAddedNodes , sRecXml);
                                        if (lReturn != -1L)
                                        {
                                             commit(dbHds , true);
                                             ftObj.doTIJob(dbSys);
                                             long lEnd = System.currentTimeMillis();
                                             bamTools.logActionSrv("DUPLICNODE" , "hds" , "" , sNodeNameArg , String.valueOf(lNodeIdOrigArg) , "" ,
                                                       null , null , lEnd - lBegin , "1" , null);
                                        }
                                        else
                                        {
                                             commit(dbHds , false);
                                        }
                                        setAutoCommit(dbHds , bAutoCommit);
                                   }
                                   else
                                   {
                                        sMsg = "You can't acess to model node.";
                                        lReturn = -1L;
                                   }
                                   hdsNode.closeNodeCnx(nodeModel);
                              }
                              else
                              {
                                   sMsg = "You can't link a node to itself.";
                                   lReturn = -1L;
                              }
                         }
                         else
                         {
                              lReturn = nodeCur.addChildNodeLck(sNodeNameArg , lDftlAssocArg , lNodeTypeArg , null ,
                                        hdsNode.skeletonValues.getNormalNode() , "-1" , null , sRecXml,sNodeNameAr);
                              if ((this.bRightToAdd) && (nodeCur.SystAttr().NodeID() != getRootId()))
                              {
                                   objHdsNodeRight.dupliqRights(lReturn , nodeCur.SystAttr().NodeID() , false , bRightsArg);
                              }
                         }
                         this.lckmng.free(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lParentIdArg));
                         for (HDS fldURI : vAddedNodes)
                         {
                              HDSEventLogger.getInstance().logAddFolder(fldURI);
                         }
                    }
                    else
                    {
                         clsStaticData.tra.info("Node is Locked.");
                         lReturn = -2L;
                    }
               }
               else
               {
                    sMsg = "You don't hase right to link node to node : " + String.valueOf(lParentIdArg);
                    lReturn = -3L;
               }
               objHdsNodeRight.close();
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
               sMsg = "Error addNode";
          }
          finally
          {
               hdsNode.closeNodeCnx(nodeCur);
               if (objHdsNodeRight != null)
               {
                    objHdsNodeRight.close();
               }
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
               sbMsg.append(sMsg);
               if (sMsg.compareTo("") != 0)
               {
                    clsStaticData.tra.debug(sMsg);
               }
          }
          return lReturn;
     }
     
     private long duplicateNode(DBUtil dbSys, DBUtil dbHds, hdsNode nodeParentArg, String sNodeNameArg, hdsNode nodeArg, boolean bDupliqNodeRef,
               boolean[] bRightsMaskArg, boolean bFull, UpdateLinksAndFT ftObj, Vector<HDS> hdsuri, String sRecXml)
     {
          long lReturn = -1L;
          
          hdsNodeRight objHdsNodeRight = null;
          try
          {
               objHdsNodeRight = new hdsNodeRight(dbHds , this.hdsParamsObj);
               if (nodeParentArg.SystAttr().NodeID() != nodeArg.SystAttr().NodeID())
               {
                    String skelModeVal = hdsNode.skeletonValues.getDefaultNode();
                    if (!bDupliqNodeRef)
                    {
                         skelModeVal = hdsNode.skeletonValues.getDuplicFromNormal(nodeArg.SystAttr().NodeID());
                    }
                    else
                    {
                         skelModeVal = hdsNode.skeletonValues.getDuplicFromRef(nodeArg.SystAttr().NodeID());
                    }
                    if ((nodeArg.Rights().Copy()) || (bDupliqNodeRef))
                    {
                         String sCurDataUri = null;
                         if ((nodeArg.SystAttr().DataURI() != null) && (!nodeArg.SystAttr().DataURI().equals("")))
                         {
                              try
                              {
                                   ESURI uriData = URISolver.resolve(nodeArg.SystAttr().DataURI());
                                   uriData.isValid();
                                   if (this.iDupliqAttrNode == 1)
                                   {
                                        hdsObject objHds = new hdsObject(this.sHdsDBName , (ESDB) uriData , null , null , getObjClauseRight());
                                        hdsObject objHdsDup = objHds.dupplicateObj(true , false);
                                        sCurDataUri = objHdsDup.getObjectURI();
                                   }
                                   if (this.iDupliqAttrNode == 0)
                                   {
                                        sCurDataUri = nodeArg.SystAttr().DataURI();
                                   }
                              }
                              catch (Exception e)
                              {
                                   clsStaticData.tra.info("Unvalid attributes URI : " + nodeArg.SystAttr().DataURI());
                              }
                         }
                         String sNodeNameVal;
                         if ((sNodeNameArg != null) && (!sNodeNameArg.equals("")))
                         {
                              sNodeNameVal = sNodeNameArg;
                         }
                         else
                         {
                              sNodeNameVal = nodeArg.SystAttr().Name();
                         }
                         lReturn = nodeParentArg.getChilId(sNodeNameVal , nodeArg.SystAttr().DfltAssocType() , nodeArg.SystAttr().NodeType() ,
                                   sCurDataUri , skelModeVal , nodeArg.SystAttr().Template());
                         if (lReturn == -1L)
                         {
                              lReturn = nodeParentArg.addChildNode(sNodeNameVal , nodeArg.SystAttr().DfltAssocType() , nodeArg.SystAttr().NodeType() ,
                                        sCurDataUri , skelModeVal , nodeArg.SystAttr().Template() , String.valueOf(nodeArg.SystAttr().NodeID()) ,
                                        ftObj , sRecXml,sNodeNameVal);
                              
                              HDS fldURI = (HDS) URISolver.resolve(HDS.toURI(dbHds.getDBName() , true , lReturn));
                              if (!hdsuri.contains(fldURI))
                              {
                                   hdsuri.add(fldURI);
                              }
                         }
                         if (lReturn != -1L)
                         {
                              if ((!this.hdsParamsObj.getRightNodeRef()) || (!bDupliqNodeRef))
                              {
                                   objHdsNodeRight.dupliqRights(lReturn , nodeArg.SystAttr().NodeID() , true , bRightsMaskArg);
                              }
                              if ((this.bRightToAdd) && (nodeArg.SystAttr().NodeID() != getRootId()))
                              {
                                   objHdsNodeRight.dupliqRights(lReturn , nodeParentArg.SystAttr().NodeID() , false , bRightsMaskArg);
                              }
                              if (this.hdsParamsObj.getDupliqElts())
                              {
                                   dupliqElts(dbHds , lReturn , nodeArg.SystAttr().NodeID());
                              }
                              else
                              {
                                   dupliqEltRef(lReturn , nodeArg.SystAttr().NodeID());
                              }
                              if (bFull)
                              {
                                   Vector<String> vectChildren = getChildren(dbHds , nodeArg.SystAttr().NodeID());
                                   
                                   hdsNode nodeChildNew = new hdsNode(lReturn , dbSys , dbHds , bDupliqNodeRef ? null : this.sUserCode ,
                                             getClauseRight());
                                   for (int iChildren = 0; iChildren < vectChildren.size(); iChildren++)
                                   {
                                        hdsNode nodeChildModel = new hdsNode(Long.parseLong((String) vectChildren.get(iChildren)) , dbSys , dbHds ,
                                                  bDupliqNodeRef ? null : this.sUserCode , getClauseRight());
                                        
                                        HDS fldURI = (HDS) URISolver.resolve(HDS.toURI(dbHds.getDBName() , true , lReturn));
                                        if (!hdsuri.contains(fldURI))
                                        {
                                             hdsuri.add(fldURI);
                                        }
                                        long lChildId = duplicateNode(dbSys , dbHds , nodeChildNew , null , nodeChildModel , bDupliqNodeRef ,
                                                  bRightsMaskArg , bFull , ftObj , hdsuri , sRecXml);
                                        if (lChildId == -1L)
                                        {
                                             lReturn = -1L;
                                             break;
                                        }
                                        hdsNode.closeNodeCnx(nodeChildModel);
                                   }
                                   hdsNode.closeNodeCnx(nodeChildNew);
                              }
                         }
                    }
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.debug("Error duplicateNode");
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               if (objHdsNodeRight != null)
               {
                    objHdsNodeRight.close();
               }
          }
          return lReturn;
     }
     
     private long parseDir(DBUtil dbSys, DBUtil dbHds, hdsNode nodeParentArg, FileUtil currDirArg, long lSkeletonModeArg, UpdateLinksAndFT ftObj)
     {
          long lReturn = -1L;
          
          lReturn = nodeParentArg.addChildNode(currDirArg.getName() , -1L , -1L , null , String.valueOf(lSkeletonModeArg) , null , ftObj,currDirArg.getName());
          if (lReturn != -1L)
          {
               hdsNode nodeChild = null;
               try
               {
                    nodeChild = new hdsNode(lReturn , dbSys , dbHds , this.sUserCode , getClauseRight());
                    if (nodeChild._bIsLoad)
                    {
                         FileUtil[] files = currDirArg.listFiles();
                         for (int i = 0; (files != null) && (i < files.length); i++)
                         {
                              if (files[i].isDirectory())
                              {
                                   parseDir(dbSys , dbHds , nodeChild , files[i] , lSkeletonModeArg , ftObj);
                              }
                         }
                    }
                    else
                    {
                         lReturn = -1L;
                    }
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error(e.getMessage() , e);
               }
               finally
               {
                    hdsNode.closeNodeCnx(nodeChild);
               }
          }
          else
          {
               lReturn = -1L;
          }
          return lReturn;
     }
     
     public Element addNodeFromDir(long lParentIdArg, String sDirArg, long lSkeletonModeArg)
     {
          Element eltReturn = hdsTools.eltReturn(-1 , null);
          long lNodeId = -1L;
          
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          hdsNode nodeParent = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               nodeParent = new hdsNode(lParentIdArg , dbSys , dbHds , this.sUserCode , getClauseRight());
               if (nodeParent._bIsLoad)
               {
                    if (nodeParent.Rights().LkNode())
                    {
                         boolean bBool = this.lckmng.lock(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lParentIdArg));
                         if (bBool)
                         {
                              boolean bAutoCommit = setAutoCommit(dbHds , false);
                              
                              FileUtil currDir = new FileUtil(sDirArg);
                              
                              UpdateLinksAndFT ftObj = new UpdateLinksAndFT();
                              lNodeId = parseDir(dbSys , dbHds , nodeParent , currDir , lSkeletonModeArg , ftObj);
                              this.lckmng.free(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lParentIdArg));
                              if (lNodeId != -1L)
                              {
                                   commit(dbHds , true);
                                   ftObj.doTIJob(dbSys);
                                   eltReturn = getOneLevelNode(lNodeId);
                              }
                              else
                              {
                                   commit(dbHds , false);
                              }
                              setAutoCommit(dbHds , bAutoCommit);
                         }
                    }
                    else
                    {
                         clsStaticData.tra.debug("You don't have right to add node.");
                         eltReturn = hdsTools.eltReturn(-3 , null);
                    }
               }
               else
               {
                    clsStaticData.tra.debug("Node doesn't exist.");
                    eltReturn = hdsTools.eltReturn(-1 , null);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               hdsNode.closeNodeCnx(nodeParent);
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return eltReturn;
     }
     
     public Element modifyNode(long lNodeIdArg, String sNameArg, long lDfltAssocType, long lNodeType)
     {
          hdsNode node = null;
          
          Element eltReturn = hdsTools.eltReturn(-1 , null);
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               Vector<DBUtil.Field> vFieldsWhere = new Vector();
               node = new hdsNode(lNodeIdArg , dbSys , dbHds , this.sUserCode , getClauseRight(vFieldsWhere));
               if ((node._bIsLoad) && (node.Rights().Write()))
               {
                    int iUpd = node.updateNode(sNameArg , String.valueOf(lDfltAssocType) , String.valueOf(lNodeType) , null , null , null);
                    if (iUpd == 0)
                    {
                         eltReturn = getOneLevelNode(lNodeIdArg , vFieldsWhere);
                    }
                    else
                    {
                         eltReturn = hdsTools.eltReturn(iUpd , null);
                    }
               }
               else
               {
                    clsStaticData.tra.debug("You don't have right to modify this node.");
                    eltReturn = hdsTools.eltReturn(-3 , null);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               hdsNode.closeNodeCnx(node);
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return eltReturn;
     }
     
     public Element updAttrNode(long lNodeIdArg, String sObjectURIArg)
     {
          hdsNode node = null;
          
          Element eltReturn = hdsTools.eltReturn(-1 , null);
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               node = new hdsNode(lNodeIdArg , dbSys , dbHds , this.sUserCode , getClauseRight());
               if ((node._bIsLoad) && (node.Rights().Write()))
               {
                    int iUpd = node.updateNode(null , null , null , sObjectURIArg , null , null);
                    if (iUpd == 0)
                    {
                         eltReturn = getOneLevelNode(lNodeIdArg);
                    }
                    else
                    {
                         eltReturn = hdsTools.eltReturn(iUpd , null);
                    }
               }
               else
               {
                    clsStaticData.tra.debug("You don't have right to modify this node.");
                    eltReturn = hdsTools.eltReturn(-3 , null);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               hdsNode.closeNodeCnx(node);
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return eltReturn;
     }
     
     public Element renameNode(long lNodeIdArg, String sNameArg)
     {
          hdsNode node = null;
          
          Element eltReturn = hdsTools.eltReturn(-1 , null);
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               node = new hdsNode(lNodeIdArg , dbSys , dbHds , this.sUserCode , getClauseRight());
               if ((node._bIsLoad) && (node.Rights().Write()))
               {
                    int iUpd = node.updateNode(sNameArg , null , null , null , null , null);
                    if (iUpd == 0)
                    {
                         eltReturn = getOneLevelNode(lNodeIdArg);
                    }
                    else
                    {
                         eltReturn = hdsTools.eltReturn(iUpd , null);
                    }
               }
               else
               {
                    clsStaticData.tra.debug("You don't have right to modify this node.");
                    eltReturn = hdsTools.eltReturn(-3 , null);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               hdsNode.closeNodeCnx(node);
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return eltReturn;
     }
     
     public Element updateNodeNameAr(long lNodeIdArg, String sNameArg)
     {
    	 hdsNode node = null;
    	 
    	 Element eltReturn = hdsTools.eltReturn(-1 , null);
    	 DBUtil dbHds = null;
    	 DBUtil dbSys = null;
    	 try
    	 {
    		 dbHds = new DBUtil(this.sHdsDBName);
    		 dbSys = new DBUtil(clsStaticData.dPortalDBName);
    		 node = new hdsNode(lNodeIdArg , dbSys , dbHds , this.sUserCode , getClauseRight());
    		 if ((node._bIsLoad) && (node.Rights().Write()))
    		 {
    			 int iUpd = node.updateNodeNameAr(sNameArg);
    			 if (iUpd == 0)
    			 {
    				 eltReturn = getOneLevelNode(lNodeIdArg);
    			 }
    			 else
    			 {
    				 eltReturn = hdsTools.eltReturn(iUpd , null);
    			 }
    		 }
    		 else
    		 {
    			 clsStaticData.tra.debug("You don't have right to modify this node.");
    			 eltReturn = hdsTools.eltReturn(-3 , null);
    		 }
    	 }
    	 catch (Exception e)
    	 {
    		 clsStaticData.tra.error(e.getMessage() , e);
    	 }
    	 finally
    	 {
    		 hdsNode.closeNodeCnx(node);
    		 DBUtil.close(dbSys);
    		 DBUtil.close(dbHds);
    	 }
    	 return eltReturn;
     }
     
     public Element setSkeletonNode(long lNodeIdArg, long lSkeletonValArg)
     {
          long lRet = setSkelNode(lNodeIdArg , lSkeletonValArg);
          Element eltReturn;
          if (lRet >= 0L)
          {
               eltReturn = getOneLevelNode(lNodeIdArg);
          }
          else
          {
               eltReturn = hdsTools.eltReturn((int) lRet , null);
          }
          return eltReturn;
     }
     
     public long setSkelNode(long lNodeIdArg, long lSkeletonValArg)
     {
          hdsNode node = null;
          
          long lReturn = -1L;
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               node = new hdsNode(lNodeIdArg , dbSys , dbHds , this.sUserCode , getClauseRight());
               if ((node._bIsLoad) && (node.Rights().Write()))
               {
                    lReturn = node.setSkelNode(lSkeletonValArg);
                    if (lReturn == 0L)
                    {
                         lReturn = Long.parseLong(node.SystAttr().Skeleton());
                    }
               }
               else
               {
                    clsStaticData.tra.debug("You don't have right to modify this node.");
                    lReturn = -3L;
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               hdsNode.closeNodeCnx(node);
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return lReturn;
     }
     
     public boolean setFulRightsNode(long lNodeId, String sActor, long lActorType)
     {
          boolean bReturn = false;
          
          hdsNodeRight objHdsNodeRight = null;
          
          DBUtil dbHds = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               objHdsNodeRight = new hdsNodeRight(dbHds , this.hdsParamsObj);
               bReturn = objHdsNodeRight.setFullRights(lNodeId , lActorType , sActor);
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               if (objHdsNodeRight != null)
               {
                    objHdsNodeRight.close();
               }
               DBUtil.close(dbHds);
          }
          return bReturn;
     }
     
     public Element moveNode(long lNodeIdArg, long lParentIdArg)
     {
          Element eltReturn = hdsTools.eltReturn(-1 , null);
          int lRes = moveFolder(lNodeIdArg , lParentIdArg);
          if (lRes == 0)
          {
               eltReturn = getOneLevelNode(lNodeIdArg);
          }
          else
          {
               eltReturn = hdsTools.eltReturn(lRes , null);
          }
          return eltReturn;
     }
     
     public int moveFolder(long lNodeIdArg, long lParentIdArg)
     {
          long lBegin = System.currentTimeMillis();
          
          int iReturn = -1;
          
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          hdsNode nodeNewParent = null;
          hdsNode nodeOldParent = null;
          hdsNode nodeChild = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               nodeChild = new hdsNode(lNodeIdArg , dbSys , dbHds , this.sUserCode , getClauseRight());
               if ((nodeChild._bIsLoad) && (nodeChild.Rights().Move()))
               {
                    nodeOldParent = new hdsNode(nodeChild.SystAttr().FatherID() , dbSys , dbHds , this.sUserCode , getClauseRight());
                    nodeNewParent = new hdsNode(lParentIdArg , dbSys , dbHds , this.sUserCode , getClauseRight());
                    if ((nodeOldParent._bIsLoad) && (nodeOldParent.Rights().LkNode()))
                    {
                         if ((nodeNewParent._bIsLoad) && (nodeNewParent.Rights().LkNode()))
                         {
                              boolean bLckNew = this.lckmng.lock(this.sUserCode , this.sHdsDBName , "HDSNODE" ,
                                        String.valueOf(nodeNewParent.SystAttr().NodeID()));
                              
                              boolean bLckOld = this.lckmng.lock(this.sUserCode , this.sHdsDBName , "HDSNODE" ,
                                        String.valueOf(nodeOldParent.SystAttr().NodeID()));
                              if ((bLckNew) && (bLckOld))
                              {
                                   boolean bAutoCommit = setAutoCommit(dbHds , false);
                                   
                                   String sSql = "UPDATE HDSNODE SET FATHER_ID = " + String.valueOf(lParentIdArg) + " WHERE " + "DKEY" + " = "
                                             + String.valueOf(lNodeIdArg);
                                   
                                   clsStaticData.tra.debug("moveNode query : " + sSql);
                                   if (dbHds.execModify(sSql) > 0)
                                   {
                                        commit(dbHds , true);
                                        iReturn = 0;
                                        long lEnd = System.currentTimeMillis();
                                        bamTools.logActionSrv("MOVENODE" , "hds" , "" , String.valueOf(lNodeIdArg) , String.valueOf(lParentIdArg) ,
                                                  "" , null , null , lEnd - lBegin , "1" , null);
                                   }
                                   else
                                   {
                                        commit(dbHds , false);
                                   }
                                   setAutoCommit(dbHds , bAutoCommit);
                              }
                              else
                              {
                                   if (!bLckNew)
                                   {
                                        clsStaticData.tra.debug("New parent node is locked.");
                                   }
                                   if (!bLckOld)
                                   {
                                        clsStaticData.tra.debug("Old parent node is locked.");
                                   }
                                   iReturn = -2;
                              }
                              if (bLckNew)
                              {
                                   this.lckmng.free(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(nodeNewParent.SystAttr().NodeID()));
                              }
                              if (bLckOld)
                              {
                                   this.lckmng.free(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(nodeOldParent.SystAttr().NodeID()));
                              }
                         }
                         else
                         {
                              clsStaticData.tra.info(
                                        "You don't have right to attach node to this node : " + String.valueOf(nodeNewParent.SystAttr().NodeID()));
                              iReturn = -3;
                         }
                    }
                    else
                    {
                         clsStaticData.tra
                                   .info("You don't have right to detach node from this node : " + String.valueOf(nodeOldParent.SystAttr().NodeID()));
                         iReturn = -3;
                    }
               }
               else
               {
                    clsStaticData.tra.info("You don't have right to move this child" + String.valueOf(nodeChild.SystAttr().NodeID()));
                    iReturn = -3;
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               hdsNode.closeNodeCnx(nodeChild);
               hdsNode.closeNodeCnx(nodeOldParent);
               hdsNode.closeNodeCnx(nodeNewParent);
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return iReturn;
     }
     
     public Element shareNode(long lNodeIdArg, long lParentIdArg)
     {
          return mngShareNode(lNodeIdArg , lParentIdArg , true);
     }
     
     public Element unShareNode(long lNodeIdArg, long lParentIdArg)
     {
          return mngShareNode(lNodeIdArg , lParentIdArg , false);
     }
     
     private boolean doShareNode(DBUtil dbHds, long lNodeIdArg, long lParentIdArg)
     {
          boolean bReturn = false;
          ResultSet rs = null;
          try
          {
               String sSQL = "SELECT NUMORDER FROM HDSNODELST WHERE FATHER_ID = ? ORDER BY NUMORDER DESC";
               
               clsStaticData.tra.debug("doShareNode query : " + sSQL);
               List<DBUtil.Field> lFieldsWhere = new ArrayList();
               lFieldsWhere.add(new DBUtil.Field("FATHER_ID" , Long.valueOf(lParentIdArg) , 2));
               rs = dbHds.execQueryPrepareStatement("HDSNODELST" , sSQL , lFieldsWhere);
               int iMaxNumOrder;
               if ((rs != null) && (rs.next()))
               {
                    iMaxNumOrder = rs.getInt("NUMORDER");
               }
               else
               {
                    iMaxNumOrder = -1;
               }
               DBUtil.closeRS(rs);
               iMaxNumOrder += 1;
               sSQL = "INSERT INTO HDSNODELST (FATHER_ID, NODE_ID, NUMORDER) VALUES (" + String.valueOf(lParentIdArg) + ","
                         + String.valueOf(lNodeIdArg) + "," + String.valueOf(iMaxNumOrder) + ")";
               
               clsStaticData.tra.debug("doShareNode query : " + sSQL);
               bReturn = dbHds.execModify(sSQL) > 0;
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.closeRS(rs);
          }
          return bReturn;
     }
     
     private boolean doUnshareNode(DBUtil dbHds, long lNodeIdArg, long lParentIdArg)
     {
          boolean bReturn = false;
          try
          {
               String sSQL = "DELETE FROM HDSNODELST WHERE FATHER_ID = " + String.valueOf(lParentIdArg) + " AND " + "NODE_ID" + " = "
                         + String.valueOf(lNodeIdArg);
               
               clsStaticData.tra.debug("doUnshareNode query : " + sSQL);
               bReturn = dbHds.execModify(sSQL) > 0;
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          return bReturn;
     }
     
     private Element mngShareNode(long lNodeIdArg, long lParentIdArg, boolean bShare)
     {
          long lBegin = System.currentTimeMillis();
          
          Element eltReturn = hdsTools.eltReturn(-1 , null);
          
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          hdsNode nodeNewParent = null;
          hdsNode nodeChild = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               nodeChild = new hdsNode(lNodeIdArg , dbSys , dbHds , this.sUserCode , getClauseRight());
               if ((nodeChild._bIsLoad) && (nodeChild.Rights().Move()))
               {
                    nodeNewParent = new hdsNode(lParentIdArg , dbSys , dbHds , this.sUserCode , getClauseRight());
                    if ((nodeNewParent._bIsLoad) && (nodeNewParent.Rights().LkNode()))
                    {
                         boolean bLckNew = this.lckmng.lock(this.sUserCode , this.sHdsDBName , "HDSNODELST" ,
                                   String.valueOf(nodeNewParent.SystAttr().NodeID()));
                         if (bLckNew)
                         {
                              boolean bAutoCommit = setAutoCommit(dbHds , false);
                              boolean bExec = false;
                              if (bShare)
                              {
                                   bExec = doShareNode(dbHds , lNodeIdArg , lParentIdArg);
                              }
                              else
                              {
                                   bExec = doUnshareNode(dbHds , lNodeIdArg , lParentIdArg);
                              }
                              if (bExec)
                              {
                                   commit(dbHds , true);
                                   if (bShare)
                                   {
                                        eltReturn = getOneLevelNode(lNodeIdArg);
                                        eltReturn.setAttribute("IsNodeLst" , "yes");
                                        long lEnd = System.currentTimeMillis();
                                        bamTools.logActionSrv("SHARENODE" , "hds" , "" , String.valueOf(lNodeIdArg) , String.valueOf(lParentIdArg) ,
                                                  "" , null , null , lEnd - lBegin , "1" , null);
                                   }
                                   else
                                   {
                                        eltReturn = hdsTools.eltReturn(0 , null);
                                        long lEnd = System.currentTimeMillis();
                                        bamTools.logActionSrv("UNSHARENODE" , "hds" , "" , String.valueOf(lNodeIdArg) , String.valueOf(lParentIdArg) ,
                                                  "" , null , null , lEnd - lBegin , "1" , null);
                                   }
                              }
                              else
                              {
                                   commit(dbHds , false);
                                   eltReturn = hdsTools.eltReturn(-1 , null);
                              }
                              setAutoCommit(dbHds , bAutoCommit);
                         }
                         else
                         {
                              if (!bLckNew)
                              {
                                   clsStaticData.tra.debug("New parent node is locked.");
                              }
                              eltReturn = hdsTools.eltReturn(-2 , null);
                         }
                         if (bLckNew)
                         {
                              this.lckmng.free(this.sUserCode , this.sHdsDBName , "HDSNODELST" , String.valueOf(nodeNewParent.SystAttr().NodeID()));
                         }
                    }
                    else
                    {
                         clsStaticData.tra
                                   .info("You don't have right to attach node to this node : " + String.valueOf(nodeNewParent.SystAttr().NodeID()));
                         eltReturn = hdsTools.eltReturn(-3 , null);
                    }
               }
               else
               {
                    clsStaticData.tra.info("You don't have right to move this child" + String.valueOf(nodeChild.SystAttr().NodeID()));
                    eltReturn = hdsTools.eltReturn(-3 , null);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               hdsNode.closeNodeCnx(nodeNewParent);
               hdsNode.closeNodeCnx(nodeChild);
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return eltReturn;
     }
     
     private boolean prepareDeleteNode(DBUtil dbSys, DBUtil dbHds, long lNodeIdArg, Vector<String> vectNodeToDel)
     {
          hdsNode node = null;
          
          boolean bReturn = false;
          String sMsg = "";
          try
          {
               node = new hdsNode(lNodeIdArg , dbSys , dbHds , this.sUserCode , getClauseRight());
               if ((node._bIsLoad) && (node.Rights().Delete()))
               {
                    bReturn = true;
                    Vector<String> vectChildren = null;
                    vectNodeToDel.add(String.valueOf(lNodeIdArg));
                    vectChildren = getChildren(lNodeIdArg);
                    for (int i = 0; (i < vectChildren.size()) && (bReturn); i++)
                    {
                         long lNodeIDChild = Long.parseLong((String) vectChildren.get(i));
                         bReturn = prepareDeleteNode(dbSys , dbHds , lNodeIDChild , vectNodeToDel);
                         if (!bReturn)
                         {
                              break;
                         }
                    }
               }
               else
               {
                    sMsg = "You don't have right to delete the node : " + String.valueOf(lNodeIdArg);
                    clsStaticData.tra.info(sMsg);
                    bReturn = false;
               }
          }
          catch (Exception e)
          {
               hdsNode.closeNodeCnx(node);
               clsStaticData.tra.error(e.getMessage() , e);
          }
          return bReturn;
     }
     
     public Element deleteNode(long lNodeIdArg)
     {
          return hdsTools.eltReturn(deleteFolder(lNodeIdArg, null) , null);
     }
     
     public int deleteFolder(long lNodeIdArg, DMSModifyFcts modify)
     {
          int iReturn = -1;
          Vector<String> vectNodeToDel = new Vector(5);
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
        	  if(modify != null)
        	  {
                  dbHds = modify.getFromDBUtilPool(this.sHdsDBName);
                  dbSys = modify.getFromDBUtilPool(clsStaticData.dPortalDBName);
                  dbHds.setAutoCommit(false);
                  dbSys.setAutoCommit(false);
        	  }
        	  else
        	  {
                  dbHds = new DBUtil(this.sHdsDBName);
                  dbSys = new DBUtil(clsStaticData.dPortalDBName);        		  
        	  }

               
               HDS fldURI = (HDS) URISolver.resolve(HDS.toURI(this.sHdsDBName , true , lNodeIdArg));
               //HDSEventLogger.getInstance().logDeleteFolder(fldURI , dbHds);
               if (prepareDeleteNode(dbSys , dbHds , lNodeIdArg , vectNodeToDel))
               {    int iBclVect;
                    boolean bLock = true;
                    for (iBclVect = 0; (iBclVect < vectNodeToDel.size()) && (bLock); iBclVect++)
                    {
                         String sNodeID = (String) vectNodeToDel.get(iBclVect);
                         bLock = this.lckmng.lock(this.sUserCode , this.sHdsDBName , "HDSNODE" , sNodeID);
                    }
                    if (bLock)
                    {
                         boolean bOK = true;
                         PreparedStatement psmt = null;
                         PreparedStatement psmtLst = null;
                         PreparedStatement psmtRight = null;
                         PreparedStatement psmtObjLst = null;
                         boolean bAutoCommit = setAutoCommit(dbHds , false);
                         try
                         {
                              String sSQL = "DELETE FROM HDSNODE WHERE DKEY = ?";
                              
                              psmt = dbHds.getConnection().prepareStatement(sSQL);
                              String sSQLLst = "DELETE FROM HDSNODELST WHERE FATHER_ID = ? OR NODE_ID = ?";
                              
                              psmtLst = dbHds.getConnection().prepareStatement(sSQLLst);
                              String sSQLRight = "DELETE FROM HDSNODERIGHT WHERE HNR_NODEID = ?";
                              
                              psmtRight = dbHds.getConnection().prepareStatement(sSQLRight);
                              
                              String sSQLObjList = "DELETE FROM HDSDATALST WHERE NODE_ID = ?";
                              
                              psmtObjLst = dbHds.getConnection().prepareStatement(sSQLObjList);
                              if ((psmt != null) && (psmtLst != null) && (psmtRight != null))
                              {
                                   UpdateLinksAndFT ftObj = new UpdateLinksAndFT();
                                   for (int i = 0; (i < vectNodeToDel.size()) && (bOK); i++)
                                   {
                                        String sNodeID = (String) vectNodeToDel.get(i);
                                        
                                        clsStaticData.tra.debug("deleteNode query : " + sSQL + "[" + sNodeID + "]");
                                        psmt.setLong(1 , Long.parseLong(sNodeID));
                                        int iStmtExec = psmt.executeUpdate();
                                        if (iStmtExec > 0)
                                        {
                                             ftObj.addTIJob(this.sHdsDBName , "HDSNODE" , sNodeID , Operation.Deletion);
                                             bOK = true;
                                             
                                             clsStaticData.tra.debug("deleteNode query : " + sSQLLst + "[" + sNodeID + "," + sNodeID + "]");
                                             psmtLst.setLong(1 , Long.parseLong(sNodeID));
                                             psmtLst.setLong(2 , Long.parseLong(sNodeID));
                                             if (psmtLst.executeUpdate() > 0)
                                             {}
                                             psmtRight.setLong(1 , Long.parseLong(sNodeID));
                                             clsStaticData.tra.debug("deleteNode query : " + sSQLRight + "[" + sNodeID + "]");
                                             if (psmtRight.executeUpdate() > 0)
                                             {}
                                             psmtObjLst.setLong(1 , Long.parseLong(sNodeID));
                                             clsStaticData.tra.debug("deleteNode query : " + sSQLObjList + "[" + sNodeID + "]");
                                             if (psmtObjLst.executeUpdate() <= 0)
                                             {}
                                        }
                                   }
                                   ftObj.doTIJob(dbSys);
                              }
                         }
                         catch (Exception e)
                         {
                              clsStaticData.tra.error(e.getMessage() , e);
                         }
                         finally
                         {
                              DBUtil.closePrepareStatement(psmt);
                              DBUtil.closePrepareStatement(psmtLst);
                         }
                         if (bOK)
                         {
                              iReturn = 0;
                              if(modify == null)
                            	  commit(dbHds , true);
                         }
                         else
                         {
                              iReturn = -1;
                              if(modify == null)
                            	  commit(dbHds , false);
                         }
                         setAutoCommit(dbHds , bAutoCommit);
                    }
                    else
                    {
                         iReturn = -2;
                    }
                    for (int i = 0; i < iBclVect; i++)
                    {
                         String sNodeID = (String) vectNodeToDel.get(i);
                         this.lckmng.free(this.sUserCode , this.sHdsDBName , "HDSNODE" , sNodeID);
                    }
               }
               else
               {
                    iReturn = -3;
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
        	  if(modify == null)
        	  {
                  DBUtil.close(dbSys);
                  DBUtil.close(dbHds);        		  
        	  }

          }
          return iReturn;
     }
     
     protected void nodeRights2XML(Element eltRootRight, boolean[] bTabRights)
     {
          hdsNode.nodeRights rights = new hdsNode.nodeRights();
          rights.setRights(bTabRights[0] , bTabRights[1] , bTabRights[2] , bTabRights[3] , bTabRights[4] , bTabRights[5] , bTabRights[6] ,
                    bTabRights[7] , false , clsStaticData.isReadOnlyAccessMode(this.sUserCode) , false);
          
          nodeRights2XML(eltRootRight , rights);
     }
     
     public Element getXMLNodeRights(long lNodeIdArg)
     {
          Element eltReturn = new Element("RIGHTS");
          
          hdsNodeRight objHdsNodeRight = null;
          DBUtil dbHds = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               objHdsNodeRight = new hdsNodeRight(dbHds , this.hdsParamsObj);
               
               boolean[] bTabRights = objHdsNodeRight.getRightActor(lNodeIdArg , 0L , hdsTools.getUserDkey(this.sUserCode));
               
               nodeRights2XML(eltReturn , bTabRights);
               List<String> lRoleName = hdsTools.getListRoles(this.sUserCode , 1);
               for (int i = 0; i < lRoleName.size(); i++)
               {
                    bTabRights = objHdsNodeRight.getRightActor(lNodeIdArg , 0L , Long.parseLong((String) lRoleName.get(i)));
                    
                    nodeRights2XML(eltReturn , bTabRights);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               if (objHdsNodeRight != null)
               {
                    objHdsNodeRight.close();
               }
               DBUtil.close(dbHds);
          }
          return eltReturn;
     }
     
     public Element getXMLNodeRightsFromObj(String sEltURI, String sPrfURI)
     {
          Element eltReturn = new Element("RIGHTS");
          long lNodeID = -1L;
          String sSQL = "";
          DBUtil dbHds = null;
          ResultSet rs = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               ESDB uriElt = (ESDB) URISolver.resolve(sEltURI);
               uriElt.isValid();
               
               String sPart1 = uriElt.getPart(3);
               String sPart2 = uriElt.getPart(4);
               
               prfProfileHDSAPI prfHdsProfile = getHDSProfile(sPrfURI);
               sPart1 = prfHdsProfile.prfDBName();
               sPart2 = prfHdsProfile.profileService().getPrfServProfileCode();
               
               sSQL = "SELECT NODE_ID FROM HDSDATALST WHERE OBJ_DBNAME = ? AND OBJ_TABLENAME = ? AND OBJ_DKEY = ?";
               
               List<DBUtil.Field> lWhereFields = new ArrayList();
               lWhereFields.add(new DBUtil.Field("OBJ_DBNAME" , sPart1));
               lWhereFields.add(new DBUtil.Field("OBJ_TABLENAME" , sPart2));
               lWhereFields.add(new DBUtil.Field("OBJ_DKEY" , Long.valueOf(uriElt.getPart(5)) , 2));
               
               rs = dbHds.execQueryPrepareStatement("HDSDATALST" , sSQL , lWhereFields);
               clsStaticData.tra.debug("getXMLNodeRightsFromObj query : " + sSQL);
               if ((rs != null) && (rs.next()))
               {
                    lNodeID = rs.getLong("NODE_ID");
                    eltReturn = getXMLNodeRights(lNodeID);
               }
          }
          catch (Exception e)
          {
               lNodeID = -1L;
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.closeRS(rs);
               DBUtil.close(dbHds);
          }
          return eltReturn;
     }
     
     public Element isAssociated(String sEltURI, String sPrfURI)
     {
          Element eltReturn = new Element("NODES");
          String sSQL = "";
          DBUtil dbHds = null;
          ResultSet rs = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               ESDB uriElt = (ESDB) URISolver.resolve(sEltURI);
               uriElt.isValid();
               
               String sPart1 = uriElt.getPart(3);
               String sPart2 = uriElt.getPart(4);
               
               prfProfileHDSAPI prfHdsProfile = getHDSProfile(sPrfURI);
               sPart1 = prfHdsProfile.prfDBName();
               sPart2 = prfHdsProfile.profileService().getPrfServProfileCode();
               
               sSQL = "SELECT NODE_ID FROM HDSDATALST WHERE OBJ_DBNAME = ? AND OBJ_TABLENAME = ? AND OBJ_DKEY = ?";
               
               List<DBUtil.Field> lWhereFields = new ArrayList();
               lWhereFields.add(new DBUtil.Field("OBJ_DBNAME" , sPart1));
               lWhereFields.add(new DBUtil.Field("OBJ_TABLENAME" , sPart2));
               lWhereFields.add(new DBUtil.Field("OBJ_DKEY" , uriElt.getPart(5) , 2));
               
               rs = dbHds.execQueryPrepareStatement("HDSDATALST" , sSQL , lWhereFields);
               clsStaticData.tra.debug("isAssociated query : " + sSQL);
               if (rs != null)
               {
                    while (rs.next())
                    {
                         Element eltNode = new Element("NODE");
                         eltNode.setText(rs.getString("NODE_ID"));
                         eltReturn.addContent(eltNode);
                    }
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.closeRS(rs);
               DBUtil.close(dbHds);
          }
          return eltReturn;
     }
     
     public Element eraseRights(long lNodeIdArg, long lNodeIdModel)
     {
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          Element eltReturn = hdsTools.eltReturn(-1 , null);
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               eltReturn = eraseRightsRec(dbSys , dbHds , lNodeIdArg , lNodeIdModel);
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return eltReturn;
     }
     
     private Element eraseRightsRec(DBUtil dbSys, DBUtil dbHds, long lNodeIdArg, long lNodeIdModel)
     {
          Element eltReturn = hdsTools.eltReturn(-1 , null);
          hdsNode node = null;
          try
          {
               node = new hdsNode(lNodeIdArg , dbSys , dbHds , this.sUserCode , getClauseRight());
               if ((node != null) && (node._bIsLoad))
               {
                    if (node.SystAttr().NodeID() != getRootId())
                    {
                         if (node.Rights().MngRights())
                         {
                              boolean bOk = true;
                              if (lNodeIdArg != lNodeIdModel)
                              {
                                   hdsNodeRight objHdsNodeRight = null;
                                   objHdsNodeRight = new hdsNodeRight(dbHds , this.hdsParamsObj);
                                   objHdsNodeRight.delRight(lNodeIdArg);
                                   if ((lNodeIdModel != -1L) && (lNodeIdModel != getRootId()))
                                   {
                                        objHdsNodeRight.dupliqRights(lNodeIdArg , lNodeIdModel , true , hdsNodeRight.getFullRight());
                                   }
                                   objHdsNodeRight.close();
                              }
                              Vector<String> vectChildren = getChildren(lNodeIdArg);
                              for (int i = 0; (i < vectChildren.size()) && (bOk); i++)
                              {
                                   String sNodeChildId = (String) vectChildren.get(i);
                                   eltReturn = eraseRightsRec(dbSys , dbHds , Long.parseLong(sNodeChildId) , lNodeIdModel);
                                   bOk = eltReturnOK(eltReturn);
                              }
                              if (bOk)
                              {
                                   eltReturn = hdsTools.eltReturn(0 , null);
                              }
                         }
                         else
                         {
                              String sMsg = "NoRightToManageNodeRights";
                              clsStaticData.tra.debug(sMsg);
                              eltReturn = hdsTools.eltReturn(-3 , sMsg);
                         }
                    }
                    else
                    {
                         String sMsg = "EnableToManageRootNode";
                         clsStaticData.tra.debug(sMsg);
                         eltReturn = hdsTools.eltReturn(-4 , sMsg);
                    }
               }
               else
               {
                    String sMsg = "ErrorLoadingNode";
                    clsStaticData.tra.debug(sMsg);
                    eltReturn = hdsTools.eltReturn(-1 , sMsg);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               hdsNode.closeNodeCnx(node);
          }
          return eltReturn;
     }
     
     public Element applyRightsOnChild(long lNodeIdOrigArg, long lNodeIdArg, boolean bForce)
     {
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          Element eltReturn = hdsTools.eltReturn(-1 , null);
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               eltReturn = applyRightsOnChildRec(dbSys , dbHds , lNodeIdOrigArg , lNodeIdArg , bForce);
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return eltReturn;
     }
     
     private Element applyRightsOnChildRec(DBUtil dbSys, DBUtil dbHds, long lNodeIdOrigArg, long lNodeIdArg, boolean bForce)
     {
          Element eltReturn = hdsTools.eltReturn(0 , null);
          
          boolean bNodeLck = false;
          hdsNode node = null;
          try
          {
               if ((lNodeIdOrigArg != getRootId()) && (lNodeIdArg != getRootId()))
               {
                    node = new hdsNode(lNodeIdArg , dbSys , dbHds , this.sUserCode , getClauseRight());
                    if ((node != null) && (node._bIsLoad) && (node.Rights().MngRights()))
                    {
                         bNodeLck = this.lckmng.lock(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lNodeIdArg));
                         if (bNodeLck)
                         {
                              if (lNodeIdOrigArg != lNodeIdArg)
                              {
                                   hdsNodeRight objHdsNodeRight = null;
                                   objHdsNodeRight = new hdsNodeRight(dbHds , this.hdsParamsObj);
                                   if (!objHdsNodeRight.dupliqRights(lNodeIdArg , lNodeIdOrigArg , bForce , hdsNodeRight.getFullRight()))
                                   {
                                        eltReturn = hdsTools.eltReturn(-1 , null);
                                   }
                                   objHdsNodeRight.close();
                              }
                              Vector<String> vectChildren = getChildren(lNodeIdArg);
                              for (int i = 0; i < vectChildren.size(); i++)
                              {
                                   long lNodeIDChild = Long.parseLong((String) vectChildren.get(i));
                                   
                                   Element eltTmp = applyRightsOnChildRec(dbSys , dbHds , lNodeIdOrigArg , lNodeIDChild , bForce);
                                   if (!eltReturnOK(eltTmp))
                                   {
                                        eltReturn = eltTmp;
                                   }
                              }
                              this.lckmng.free(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lNodeIdArg));
                         }
                         else
                         {
                              String sMsg = "LockedNode";
                              clsStaticData.tra.debug(sMsg);
                              eltReturn = hdsTools.eltReturn(-2 , sMsg);
                         }
                    }
                    else
                    {
                         String sMsg = "NoRightToManageNodeRights";
                         clsStaticData.tra.debug(sMsg);
                         eltReturn = hdsTools.eltReturn(-3 , sMsg);
                    }
               }
               else
               {
                    String sMsg = "EnableToManageRootNode";
                    clsStaticData.tra.debug(sMsg);
                    eltReturn = hdsTools.eltReturn(-4 , sMsg);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.debug("Error applyRightsOnChild");
               clsStaticData.tra.error(e.getMessage() , e);
               if (bNodeLck)
               {
                    this.lckmng.free(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lNodeIdArg));
               }
          }
          finally
          {
               hdsNode.closeNodeCnx(node);
          }
          return eltReturn;
     }
     
     public String getEltRef(long lNodeIdArg)
     {
          String sReturn = null;
          Vector<Object> vectInfos = getEltRefInfos(lNodeIdArg);
          if (vectInfos != null)
          {
               sReturn = (String) vectInfos.get(0);
          }
          return sReturn;
     }
     
     public Vector<Object> getEltRefInfos(long lNodeIdArg)
     {
          Vector<Object> vectReturn = null;
          String sEltRefParam = this.hdsParamsObj.getEltRef();
          if (!sEltRefParam.equals(""))
          {
               DBUtil dbHds = null;
               ResultSet rs = null;
               try
               {
                    dbHds = new DBUtil(this.sHdsDBName);
                    
                    ESURI uriEltRef = URISolver.resolve(sEltRefParam);
                    uriEltRef.isValid();
                    String sPart1 = uriEltRef.getPart(3);
                    String sPart2 = uriEltRef.getPart(4);
                    
                    String sSql = "SELECT DKEY, OBJ_DBNAME, OBJ_TABLENAME, OBJ_DKEY, NAME, NUMORDER FROM HDSDATALST WHERE NODE_ID = ? AND OBJ_DBNAME = ? AND OBJ_TABLENAME = ?";
                    
                    clsStaticData.tra.debug("getEltRefInfos query : " + sSql);
                    List<DBUtil.Field> lFieldsWhere = new ArrayList();
                    lFieldsWhere.add(new DBUtil.Field("NODE_ID" , Long.valueOf(lNodeIdArg) , 2));
                    lFieldsWhere.add(new DBUtil.Field("OBJ_DBNAME" , sPart1));
                    lFieldsWhere.add(new DBUtil.Field("OBJ_TABLENAME" , sPart2));
                    rs = dbHds.execQueryPrepareStatement("HDSDATALST" , sSql , lFieldsWhere);
                    if ((rs != null) && (rs.next()))
                    {
                         vectReturn = new Vector(5);
                         prfProfileHDSAPI objHdsProfile = getHDSProfile(ESPRF.toURI(sPart1 , sPart2 , ""));
                         
                         vectReturn.add(0 , ESDB.toURI(objHdsProfile.getProfile().profile().getProfileDBName() ,
                                   objHdsProfile.getProfileServiceTBName() , rs.getString("OBJ_DKEY")));
                         
                         vectReturn.add(1 , rs.getString("NAME"));
                         vectReturn.add(2 , rs.getString("DKEY"));
                         vectReturn.add(3 , objHdsProfile);
                    }
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error(e.getMessage() , e);
               }
               finally
               {
                    DBUtil.closeRS(rs);
                    DBUtil.close(dbHds);
               }
          }
          return vectReturn;
     }
     
     private long addObjToNode(long lNodeIdArg, String sProfileDBName, String sProfileCode, String sObjectId, String sObjName, int iNumOrder)
     {
          long lBegin = System.currentTimeMillis();
          
          Date date = new Date();
          SimpleDateFormat df = new SimpleDateFormat("yyyyMMdd");
          String sDateModif = df.format(date);
          String sDateCreat = df.format(date);
          String sRetentionDate, sRetentionDateHij;
          DBUtil portalDB = null;
  		  String retentionColExist =  "";
          long lReturn = -1L;
          DBUtil dbHds = null;
          ResultSet rs = null;
          ResultSet rsMaxNumOrder = null;
          boolean bAutoCommit = false;
          String dPortalSchema = "";
          try
          {
        	   portalDB = new DBUtil();
               dbHds = new DBUtil(this.sHdsDBName);
               boolean isSqlServer = portalDB.getJDBCDriverInfo().isSqlServer();
               if(isSqlServer)
            	   dPortalSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "")+".";
               else
            	   dPortalSchema = portalDB.getDBShema();
               
               bAutoCommit = setAutoCommit(dbHds , false);
               int iMaxNumOrder;
               iNumOrder=0;
               if (iNumOrder == -1)
               {
                    iMaxNumOrder = 1;
                    
                    String sSQL = "SELECT MAX(NUMORDER) FROM HDSDATALST WHERE NODE_ID = ?";
                    
                    clsStaticData.tra.debug("addObjToNode query : " + sSQL);
                    List<DBUtil.Field> lFieldsWhere = new ArrayList();
                    lFieldsWhere.add(new DBUtil.Field("NODE_ID" , Long.valueOf(lNodeIdArg) , 2));
                    rsMaxNumOrder = dbHds.execQueryPrepareStatement("HDSDATALST" , sSQL , lFieldsWhere);
                    if (rsMaxNumOrder.next())
                    {
                         iMaxNumOrder = rsMaxNumOrder.getInt(1) + 1;
                    }
                    DBUtil.closeRS(rsMaxNumOrder);
                    rsMaxNumOrder = null;
               }
               else
               {
                    iMaxNumOrder = iNumOrder;
               }
               if (iNumOrder != -1)
               {
                    updNumOrder(dbHds , lNodeIdArg , iNumOrder , true);
               }
               
               /*RETENTION_DATE*/
               Vector<DBUtil.Field> vectFields = new Vector();
               String tableName = SqlTool.selectOneString("DMS", "select c.TABLENAME from DMSNODE_CTTYPE2 dc , DMS_CTTYPE2 ct, "+dPortalSchema+".CSTABLES c "
            		   + " where dc.CONTENTTYPE_ID = ct.dkey and ct.TABLE_ID = c.dkey and ct.HDSPROFILE = '"+sProfileCode+"' and dc.NODE_ID = "+lNodeIdArg);
               Map<String, String> res = new HashMap<String, String>();
               if(!"".equals(tableName))
               {
	       			if(portalDB.getJDBCDriverInfo().isSqlServer())
	    				retentionColExist = SqlTool.selectOneString("DMS" ,"SELECT COUNT(*) FROM information_schema.columns "
	    						+ "WHERE column_name = 'RETENTION_DATE' AND table_name = '"+tableName+"'");
	    			else
	    				retentionColExist = SqlTool.selectOneString("DMS" ,"SELECT COUNT(*) FROM SYS.user_tab_cols "
	    						+ "WHERE column_name = 'RETENTION_DATE' AND table_name = '"+tableName+"'");
       			
                   if("1".equals(retentionColExist)) {
	            	   SqlTool.selectOneRecordToMap("DMS" ,"select RETENTION_DATE, RETENTION_DATE_HIJRI from "+tableName+" where dkey ="+sObjectId, res);
	            	   sRetentionDate = /*df.format(*/res.get("RETENTION_DATE")/*)*/;
	            	   sRetentionDateHij = /*df.format(*/res.get("RETENTION_DATE_HIJRI")/*)*/;
	            	   if(!"".equals(sRetentionDate)) {
	            		   vectFields.add(new DBUtil.Field("RETENTION_DATE" , sRetentionDate));
	            		   vectFields.add(new DBUtil.Field("RETENTION_DATE_HIJRI" , sRetentionDateHij));
	            	   }
	                   else {
	                	    //columns exist but no value--> to get default values and add it on creation date
		         		    SqlTool.execute("DMS", "update " +tableName+ " set RETENTION_DATE ='"+sRetentionDate+"',"
		         		    		+"RETENTION_DATE_HIJRI = '"+ sRetentionDateHij +"' where dkey = " + sObjectId);
		           			String result = "0";
		    				result = SqlTool.selectOneString("DMS", "select (r.NB_DAYS/365) RES from HDSNODE h,RETENTION_PERIODS r "
		        						+ "where h.RETENTIONID = r.DKEY and h.dkey = " + lNodeIdArg);
		    				if("0".equals(result) || "".equals(result))
		    					result = "1";
		    				date.setYear(date.getYear()+Integer.parseInt(result));
		    				SimpleDateFormat df1 = new SimpleDateFormat("dd/MM/yyyy");
		    				sRetentionDate = df1.format(date);
		         		    vectFields.add(new DBUtil.Field("RETENTION_DATE" , sRetentionDate));
		         		    sRetentionDateHij = CTSUtilities.convertDateToHijri(sRetentionDate);
		         		    vectFields.add(new DBUtil.Field("RETENTION_DATE_HIJRI" , sRetentionDateHij));
	                   }
               	   }else {
	        		    //columns doesn't exist --> to get default values and add it on creation date
	           			String result = "0";
	    				result = SqlTool.selectOneString("DMS", "select (r.NB_DAYS/365) RES from HDSNODE h,RETENTION_PERIODS r "
	        						+ "where h.RETENTIONID = r.DKEY and h.dkey = " + lNodeIdArg);
	    				if("0".equals(result) || "".equals(result) || result == null)
	    					result = "1";
	    				date.setYear(date.getYear()+Integer.parseInt(result));
	    				SimpleDateFormat df1 = new SimpleDateFormat("dd/MM/yyyy");
	    				sRetentionDate = df1.format(date);
	         		    vectFields.add(new DBUtil.Field("RETENTION_DATE" , sRetentionDate));
	         		    sRetentionDateHij = CTSUtilities.convertDateToHijri(sRetentionDate);
	         		    vectFields.add(new DBUtil.Field("RETENTION_DATE_HIJRI" , sRetentionDateHij));
                   }
               }
               
               vectFields.add(new DBUtil.Field("NODE_ID" , String.valueOf(lNodeIdArg)));
               vectFields.add(new DBUtil.Field("OBJ_DBNAME" , sProfileDBName));
               vectFields.add(new DBUtil.Field("OBJ_TABLENAME" , sProfileCode));
               vectFields.add(new DBUtil.Field("OBJ_DKEY" , Long.valueOf(sObjectId) , 2));
               vectFields.add(new DBUtil.Field("NAME" , sObjName));
               vectFields.add(new DBUtil.Field("NUMORDER" , String.valueOf(iMaxNumOrder)));
               vectFields.add(new DBUtil.Field("USERCREAT" , this.sUserCode));
               vectFields.add(new DBUtil.Field("CREATED_BY_DEPT" ,CurrentESSession.getAttributeString("dmsUserDefaultDepartmentId", "1")));
               vectFields.add(new DBUtil.Field("DATECREAT" , sDateCreat));
               vectFields.add(new DBUtil.Field("DATEMODIF" , sDateModif));
              int id =  dbHds.execInsertPrepareStatement("HDSDATALST" , vectFields);
               
               
              
               List<DBUtil.Field> lFields2 = new ArrayList();
               lFields2.add(new DBUtil.Field("NODE_ID" , String.valueOf(lNodeIdArg)));
               lFields2.add(new DBUtil.Field("OBJ_DBNAME" , sProfileDBName));
               lFields2.add(new DBUtil.Field("OBJ_TABLENAME" , sProfileCode));
               lFields2.add(new DBUtil.Field("OBJ_DKEY" , Long.valueOf(sObjectId) , 2));
               lFields2.add(new DBUtil.Field("NAME" , sObjName));
               lFields2.add(new DBUtil.Field("USERCREAT" , this.sUserCode));
               lFields2.add(new DBUtil.Field("CREATED_BY_DEPT" ,CurrentESSession.getAttributeString("dmsUserDefaultDepartmentId", "1")));
               lFields2.add(new DBUtil.Field("DATECREAT" , sDateCreat));
               lFields2.add(new DBUtil.Field("NUMORDER" , String.valueOf(iMaxNumOrder)));
               
//               String sSQL = "SELECT DKEY FROM HDSDATALST WHERE NODE_ID = ? AND OBJ_DBNAME = ? AND OBJ_TABLENAME = ? AND OBJ_DKEY = ? AND NAME = ? AND USERCREAT = ? AND DATECREAT = ? AND NUMORDER = ? ORDER BY DKEY DESC";
               String sSQL = "SELECT DKEY FROM HDSDATALST WHERE NODE_ID = ? AND OBJ_DBNAME = ? AND OBJ_TABLENAME = ? AND OBJ_DKEY = ? AND NAME = ? AND USERCREAT = ? AND DATECREAT = ? AND NUMORDER = ? AND CREATED_BY_DEPT = ? ORDER BY DKEY DESC";
               
               clsStaticData.tra.debug("addObjToNode query : " + sSQL);
               rs = dbHds.execQueryPrepareStatement("HDSDATALST" , sSQL , lFields2);
               if ((rs != null) && (rs.next()))
               {
                    long lEnd = System.currentTimeMillis();
                    ESPRF prfURI = new ESPRF(ESPRF.toURI(sProfileDBName , sProfileCode , ""));
                    bamTools.logActionSrv("SHAREOBJ" , "hds" , "" , String.valueOf(lNodeIdArg) , sObjName , "" , null , prfURI , lEnd - lBegin , "1" ,
                              null);
                    lReturn = rs.getLong(1);
               }
               
               
             
               DBUtil.closeRS(rs);
               rs = null;
               commit(dbHds , true);
               
               callTriggersAfter(getHdsDBName(),hdsTools.T_HDSDATALST.TableName,String.valueOf(lReturn),true,new prfProfileAPI(sProfileCode),vectFields.toArray(new Field[vectFields.size()]));
               
          }
          catch (Exception e)
          {
               lReturn = -1L;
               commit(dbHds , false);
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               if (dbHds != null)
               {
                    bAutoCommit = setAutoCommit(dbHds , bAutoCommit);
               }
               DBUtil.closeRS(rsMaxNumOrder);
               DBUtil.closeRS(rs);
               DBUtil.close(dbHds);
               DBUtil.close(portalDB);
          }
          return lReturn;
     }
     
     public Element addObjectToNode(long lNodeIdArg, String sObjectURI, String sPrfURI, String sObjName, long lDfltAssocObj, boolean bBatch,
               boolean stringSeparator)
     {
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          Element eltReturn = hdsTools.eltReturn(-1 , null);
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               if (stringSeparator)
               {
                    String[] objectURI = sObjectURI.split(",");
                    String[] docName = sObjName.split(",");
                    for (int i = 0; i < objectURI.length; i++)
                    {
                         eltReturn = addObjectToNodeRec(dbSys , dbHds , lNodeIdArg , objectURI[i] , sPrfURI , docName[i].trim() , lDfltAssocObj ,
                                   bBatch);
                    }
               }
               else
               {
                    eltReturn = addObjectToNodeRec(dbSys , dbHds , lNodeIdArg , sObjectURI , sPrfURI , sObjName , lDfltAssocObj , bBatch);
               }
          }
          catch (Exception e)
          {
               e.printStackTrace();
          }
          finally
          {
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return eltReturn;
     }
     
     public Element addObjectToNodeRec(DBUtil dbSys, DBUtil dbHds, long lNodeIdArg, String sObjectURI, String sPrfURI, String sObjName,
               long lDfltAssocObj, boolean bBatch)
     {
          long lNodeIDToAssoc = -1L;
          boolean bOK = true;
          int iBclVectLck = 0;
          Vector<String> vectPath = new Vector();
          vectPath.clear();
          
          Element eltReturn = hdsTools.eltReturn(-1 , null);
          try
          {
               prfProfileHDSAPI objHdsPrf = null;
               ESURI uriObject = URISolver.resolve(sObjectURI);
               
               uriObject.isValid();
               
               String sPart1 = uriObject.getPart(3);
               String sPart2 = uriObject.getPart(4);
               String sPart3 = uriObject.getPart(5);
               objHdsPrf = getHDSProfile(sPrfURI);
               sPart1 = objHdsPrf.prfDBName();
               sPart2 = objHdsPrf.profileService().getPrfServProfileCode();
               sPart3 = uriObject.getPart(5);
               if (lDfltAssocObj != -1L)
               {
                    lNodeIDToAssoc = getIDFromNodeDfltAssoc(dbSys , dbHds , vectPath , lNodeIdArg , lDfltAssocObj , bBatch);
                    if (!vectPath.isEmpty())
                    {
                         if (!bBatch)
                         {
                              for (iBclVectLck = 0; (iBclVectLck < vectPath.size()) && (bOK); iBclVectLck++)
                              {
                                   bOK = this.lckmng.lock(this.sUserCode , this.sHdsDBName , "HDSNODE" , (String) vectPath.get(iBclVectLck));
                              }
                         }
                         long lNewObj = -1L;
                         long lLinkId = -1L;
                         for (int iBclVect = 0; (iBclVect < iBclVectLck) && (bOK); iBclVect++)
                         {
                              String sNodeIDStack = (String) vectPath.get(iBclVect);
                              lNodeIDToAssoc = Long.parseLong(sNodeIDStack);
                              clsStaticData.tra.debug("Node Id :  " + sNodeIDStack);
                              hdsNode nodeStack = null;
                              try
                              {
                                   nodeStack = new hdsNode(lNodeIDToAssoc , dbSys , dbHds , null , getClauseRight());
                                   if ((nodeStack != null) && (nodeStack._bIsLoad))
                                   {
                                        lNewObj = addObjToNode(lNodeIDToAssoc , sPart1 , sPart2 , sPart3 , sObjName , -1);
                                        if (lNewObj == -1L)
                                        {
                                             clsStaticData.tra.debug("Can't add the object to this node : " + sNodeIDStack);
                                        }
                                        else
                                        {
                                             lLinkId = lNewObj;
                                        }
                                   }
                                   else
                                   {
                                        clsStaticData.tra.debug("Error on load Node :  " + sNodeIDStack);
                                   }
                              }
                              catch (Exception e)
                              {
                                   clsStaticData.tra.error(e.getMessage() , e);
                              }
                              finally
                              {
                                   hdsNode.closeNodeCnx(nodeStack);
                              }
                         }
                         if (bOK)
                         {
                              if (lLinkId != -1L)
                              {
                                   eltReturn = getObjInfos(lLinkId , sObjName , sObjectURI , objHdsPrf , bBatch);
                              }
                              else
                              {
                                   String sMsg = "EnableToAddObject";
                                   clsStaticData.tra.debug(sMsg);
                                   eltReturn = hdsTools.eltReturn(-1 , sMsg);
                              }
                         }
                         if (!bBatch)
                         {
                              for (int iBclVect = 0; iBclVect < iBclVectLck; iBclVect++)
                              {
                                   this.lckmng.free(this.sUserCode , this.sHdsDBName , "HDSNODE" , (String) vectPath.get(iBclVect));
                              }
                         }
                    }
                    else
                    {
                         clsStaticData.tra.debug("No node have this default object type value.");
                         eltReturn = addObjectToNodeRec(dbSys , dbHds , lNodeIdArg , sObjectURI , sPrfURI , sObjName , -1L , bBatch);
                    }
               }
               else
               {
                    lNodeIDToAssoc = lNodeIdArg;
                    hdsNode nodeArg = null;
                    try
                    {
                         nodeArg = new hdsNode(lNodeIDToAssoc , dbSys , dbHds , bBatch ? null : this.sUserCode , getClauseRight());
                         if ((nodeArg != null) && (nodeArg._bIsLoad) && ((nodeArg.Rights().LkObject()) || (bBatch)))
                         {
                              if (!bBatch)
                              {
                                   bOK = this.lckmng.lock(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lNodeIDToAssoc));
                              }
                              if (bOK)
                              {
                                   long lNewObj = addObjToNode(lNodeIDToAssoc , sPart1 , sPart2 , sPart3 , sObjName , -1);
                                   if (lNewObj != -1L)
                                   {
                                        eltReturn = getObjInfos(lNewObj , sObjName , sObjectURI , objHdsPrf , bBatch);
                                   }
                                   else
                                   {
                                        String sMsg = "EnableToAddObject";
                                        clsStaticData.tra.debug(sMsg);
                                        eltReturn = hdsTools.eltReturn(-1 , sMsg);
                                   }
                                   if (!bBatch)
                                   {
                                        this.lckmng.free(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lNodeIDToAssoc));
                                   }
                              }
                              else
                              {
                                   String sMsg = "ErrorLockingNode";
                                   clsStaticData.tra.debug(sMsg);
                                   eltReturn = hdsTools.eltReturn(-2 , sMsg);
                              }
                         }
                         else if (lNodeIDToAssoc != -1L)
                         {
                              String sMsg = "NoRightToManageNode";
                              clsStaticData.tra.debug(sMsg);
                              eltReturn = hdsTools.eltReturn(-3 , sMsg);
                         }
                         else
                         {
                              String sMsg = "NodeError";
                              clsStaticData.tra.debug(sMsg);
                              eltReturn = hdsTools.eltReturn(-1 , sMsg);
                         }
                    }
                    catch (Exception e)
                    {
                         clsStaticData.tra.error(e.getMessage() , e);
                    }
                    finally
                    {
                         hdsNode.closeNodeCnx(nodeArg);
                    }
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
               String sMsg = "UnvalidObjectURI";
               clsStaticData.tra.debug(sMsg);
               eltReturn = hdsTools.eltReturn(-1 , sMsg);
          }
          return eltReturn;
     }
     
     private Element getObjInfos(long lLinkId, String sObjName, String sObjectURI, prfProfileHDSAPI objHdsPrf, boolean bBatch)
     {
          hdsObject hdsObj = null;
          Element eltReturn;
          if (bBatch)
          {
               eltReturn = hdsTools.eltReturn(0 , sObjName);
          }
          else
          {
               eltReturn = hdsTools.eltReturn(-1 , null);
               try
               {
                    hdsObj = new hdsObject(this.sHdsDBName , (ESDB) URISolver.resolve(sObjectURI) , null , objHdsPrf , getObjClauseRight());
                    hdsObj.setFieldList(this.sFieldsList);
                    eltReturn = updDOMElementObject(String.valueOf(lLinkId) , sObjName , -1L , hdsObj);
               }
               catch (Exception e)
               {
                    e =
                              
                              e;
                    clsStaticData.tra.error(e.getMessage() , e);
               }
               finally
               {}
          }
          return eltReturn;
     }
     
     public boolean addObjectToNode(long lNodeIdArg, String sObjectURI, String sPrfURI, String sObjName, boolean bBatch)
     {
          long lLinkId = -1L;
          boolean bReturn = false;
          lLinkId = addObjToNode(lNodeIdArg , sObjectURI , sPrfURI , sObjName , bBatch);
          if (lLinkId > -1L)
          {
               bReturn = true;
          }
          return bReturn;
     }
     
     public long addObjToNode(long lNodeIdArg, String sObjectURI, String sPrfURI, String sObjName, boolean bBatch)
     {
          long lReturn = -1L;
          
          hdsNode node = null;
          
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               ESURI uriObject = URISolver.resolve(sObjectURI);
               
               uriObject.isValid();
               
               String sPart1 = uriObject.getPart(3);
               String sPart2 = uriObject.getPart(4);
               String sPart3 = uriObject.getPart(5);
               
               prfProfileHDSAPI objHDsPrf = getHDSProfile(sPrfURI);
               sPart1 = objHDsPrf.prfDBName();
               sPart2 = objHDsPrf.profileService().getPrfServProfileCode();
               sPart3 = uriObject.getPart(5);
               try
               {
                    node = new hdsNode(lNodeIdArg , dbSys , dbHds , bBatch ? null : this.sUserCode , getClauseRight());
                    if ((node != null) && (node._bIsLoad) && ((node.Rights().LkObject()) || (bBatch)))
                    {
                         if ((bBatch) || (this.lckmng.lock(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lNodeIdArg))))
                         {
                              lReturn = addObjToNode(lNodeIdArg , sPart1 , sPart2 , sPart3 , sObjName , -1);
                              if (bBatch)
                              {
                                   this.lckmng.free(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lNodeIdArg));
                              }
                         }
                         else
                         {
                              clsStaticData.tra.debug("Locked");
                         }
                    }
                    else
                    {
                         clsStaticData.tra.debug("No Right");
                    }
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error(e.getMessage() , e);
               }
               finally
               {
                    hdsNode.closeNodeCnx(node);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return lReturn;
     }
     
     public Element renameObjLink(long lNodeIdArg, long lLinkID, String sObjName)
     {
          Element eltReturn = hdsTools.eltReturn(-1 , "ErrorOnModify");
          long lRes = renameObjectLink(lNodeIdArg , lLinkID , sObjName);
          if (lRes == 0L)
          {
               eltReturn = getOneLevelNode(lNodeIdArg);
          }
          else if (lRes == -2L)
          {
               eltReturn = hdsTools.eltReturn(-2 , "LockedNode");
          }
          else if (lRes == -3L)
          {
               eltReturn = hdsTools.eltReturn(-3 , "NoRightToManageLinkedObjects");
          }
          return eltReturn;
     }
     
     public long renameObjectLink(long lNodeIdArg, long lLinkID, String sObjName)
     {
          long lReturn = -1L;
          hdsNode node = null;
          
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               node = new hdsNode(lNodeIdArg , dbSys , dbHds , this.sUserCode , getClauseRight());
               if ((node != null) && (node._bIsLoad) && (node.Rights().LkObject()))
               {
                    boolean bOk = this.lckmng.lock(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lNodeIdArg));
                    if (bOk)
                    {
                         Date date = new Date();
                         SimpleDateFormat df = new SimpleDateFormat("yyyyMMdd");
                         String sDateModif = df.format(date);
                         
                         boolean bAutoCommit = setAutoCommit(dbHds , false);
                         try
                         {
                              String sSQL;
                              if (lNodeIdArg != -1L)
                              {
                                   sSQL = "NODE_ID = " + String.valueOf(lNodeIdArg) + " AND " + "DKEY" + " = " + String.valueOf(lLinkID);
                              }
                              else
                              {
                                   sSQL = "DKEY = " + String.valueOf(lLinkID);
                              }
                              Vector<DBUtil.Field> vectFields = new Vector();
                              vectFields.add(new DBUtil.Field("NAME" , sObjName));
                              vectFields.add(new DBUtil.Field("DATEMODIF" , sDateModif));
                              dbHds.execUpdatePrepareStatement("HDSDATALST" , vectFields , sSQL);
                              lReturn = 0L;
                              commit(dbHds , true);
                         }
                         catch (Exception e)
                         {
                              clsStaticData.tra.error(e.getMessage() , e);
                              commit(dbHds , false);
                              lReturn = -1L;
                         }
                         this.lckmng.free(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lNodeIdArg));
                         
                         setAutoCommit(dbHds , bAutoCommit);
                    }
                    else
                    {
                         lReturn = -2L;
                    }
               }
               else
               {
                    lReturn = -3L;
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               hdsNode.closeNodeCnx(node);
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return lReturn;
     }
     
     private long getObjectNumOrder(DBUtil dbHds, long lLinkID)
     {
          long lReturn = -1L;
          ResultSet rs = null;
          try
          {
               String sSQL = "SELECT NUMORDER FROM HDSDATALST WHERE DKEY = ?";
               
               clsStaticData.tra.debug("getObjectNumOrder query : " + sSQL);
               List<DBUtil.Field> lFieldsWhere = new ArrayList();
               lFieldsWhere.add(new DBUtil.Field("DKEY" , Long.valueOf(lLinkID) , 2));
               rs = dbHds.execQueryPrepareStatement("HDSDATALST" , sSQL , lFieldsWhere);
               if ((rs != null) && (rs.next()))
               {
                    lReturn = rs.getLong(1);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.closeRS(rs);
          }
          return lReturn;
     }
     
     private boolean updNumOrder(DBUtil dbHds, long lNodeIdArg, long lNumOrderStart, boolean bPlus)
     {
/*          boolean bReturn = false;
          try
          {
               String sOperation;
               if (bPlus)
               {
                    sOperation = "+";
               }
               else
               {
                    sOperation = "-";
               }
               String sOperator;
               if (lNumOrderStart == 1L)
               {
                    sOperator = ">";
               }
               else
               {
                    sOperator = ">";
               }
               String sSql = "UPDATE HDSDATALST SET NUMORDER = NUMORDER" + sOperation + "1 WHERE " + "NODE_ID" + " = " + String.valueOf(lNodeIdArg)
                         + " AND " + "NUMORDER" + sOperator + String.valueOf(lNumOrderStart);
               
               clsStaticData.tra.debug("updNumOrder query : " + sSql);
               if (dbHds.execModify(sSql) > 0)
               {
                    bReturn = true;
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          return bReturn;*/
    	 return true;
     }
     
     public Element detachObj(long lNodeIdArg, long lLinkID, String sObjectURI, String sPrfURI)
     {
          Element eltReturn = hdsTools.eltReturn(-1 , null);
          int iRes = detachObject(lNodeIdArg , lLinkID , sObjectURI , sPrfURI, null);
          if (iRes == 0)
          {
               eltReturn = getOneLevelNode(lNodeIdArg);
          }
          else if (iRes == -1)
          {
               eltReturn = hdsTools.eltReturn(-1 , null);
          }
          else if (iRes == -2)
          {
               String sMsg = "LockedNode";
               clsStaticData.tra.debug(sMsg);
               eltReturn = hdsTools.eltReturn(-2 , sMsg);
          }
          else if (iRes == -3)
          {
               String sMsg = "NoRightToManageLinkedObjects";
               clsStaticData.tra.debug(sMsg);
               eltReturn = hdsTools.eltReturn(-3 , sMsg);
          }
          return eltReturn;
     }
     
     public int detachObject(long lNodeIdArg, long lLinkID, String sObjectURI, String sPrfURI, DMSModifyFcts modify)
     {
          long lBegin = System.currentTimeMillis();
          int iReturn = -1;
          hdsNode node = null;
          
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
        	  if(modify == null)
        	  {
                  dbHds = new DBUtil(this.sHdsDBName);
                  dbSys = new DBUtil(clsStaticData.dPortalDBName);       
                  
        	  }
        	  else
        	  {
        		  dbHds = modify.getFromDBUtilPool(this.sHdsDBName);
                  dbSys = modify.getFromDBUtilPool(clsStaticData.dPortalDBName);
                  dbSys.setAutoCommit(false);
                  dbHds.setAutoCommit(false);
                  
        	  }

               node = new hdsNode(lNodeIdArg , dbSys , dbHds , this.sUserCode , getClauseRight());
               if ((sPrfURI != null) && (sPrfURI.length() > 0) && (sObjectURI != null) && (sObjectURI.length() > 0))
               {
                    ESDB obj = (ESDB) URISolver.resolve(sObjectURI);
                    ESPRF prf = (ESPRF) URISolver.resolve(sPrfURI.concat(obj.getPart(5)));
                    HDSEventLogger.getInstance().logDeleteObject(prf , dbHds);
               }
               if ((node != null) && (node._bIsLoad) && (node.Rights().LkObject()))
               {
                    boolean bLockOk = true;/*this.lckmng.lock(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lNodeIdArg));*/
                    if (bLockOk)
                    {
                         boolean bAutoCommit = setAutoCommit(dbHds , false);
                         
                         long resUpd = -1L;
                         try
                         {
                              long lCurrNumOrder = getObjectNumOrder(dbHds , lLinkID);
                              
                              String sSQL = "DELETE FROM HDSDATALST WHERE NODE_ID = " + String.valueOf(lNodeIdArg) + " AND " + "DKEY" + " = "
                                        + String.valueOf(lLinkID);
                              
                              clsStaticData.tra.debug("detachObj query : " + sSQL);
                              resUpd = dbHds.execModify(sSQL);
                              if (resUpd > 0L)
                              {
                                   updNumOrder(dbHds , lNodeIdArg , lCurrNumOrder , false);
                                   if ((sPrfURI != null) && (sPrfURI.length() > 0) && (sObjectURI != null) && (sObjectURI.length() > 0))
                                   {
                                        long lEnd = System.currentTimeMillis();
                                        ESPRF prfURI = new ESPRF(sPrfURI);
                                        ESURI objURI = URISolver.resolve(sObjectURI);
                                        bamTools.logActionSrv("UNSHAREOBJ" , "hds" , "" , String.valueOf(lNodeIdArg) , "" , "" , objURI , prfURI ,
                                                  lEnd - lBegin , "1" , null);
                                   }
                              }
                         }
                         catch (Exception e)
                         {
                              clsStaticData.tra.error(e.getMessage() , e);
                         }
                         if (resUpd != -1L)
                         {
                        	 if(modify == null)
                        	 {
                        		 commit(dbHds , true); 
                        	 }
                              
                              iReturn = 0;
                         }
                         else
                         {
                        	 if(modify == null)
                        	 {
                        		 commit(dbHds , false); 
                        	 }
                              
                              iReturn = -1;
                         }
                         bAutoCommit = setAutoCommit(dbHds , bAutoCommit);
                         //this.lckmng.free(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lNodeIdArg));
                    }
                    else
                    {
                         iReturn = -2;
                    }
               }
               else
               {
                    iReturn = -3;
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               hdsNode.closeNodeCnx(node);
               if(modify == null)
               {
                   DBUtil.close(dbSys);
                   DBUtil.close(dbHds);            	   
               }

          }
          return iReturn;
     }
     
     public Element getObjs(long lNodeIdArg, Element eltNodePublish)
     {
          Element eltReturn = hdsTools.eltReturn(-1 , null);
          
          hdsNode node = null;
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               node = new hdsNode(lNodeIdArg , dbSys , dbHds , this.sUserCode , getClauseRight());
               if ((node != null) && (node._bIsLoad) && (node.Rights().Read()) && (nodeFilter(node.SystAttr())))
               {
                    eltReturn = getObjectLst(null , lNodeIdArg , 0L , -1L , null , 0);
                    if (eltNodePublish != null)
                    {
                         List<Element> lstEltChildren = eltReturn.getChildren();
                         for (int i = 0; i < lstEltChildren.size(); i++)
                         {
                              Element eltChild = (Element) lstEltChildren.get(i);
                              eltNodePublish.addContent((Element) eltChild.clone());
                         }
                    }
               }
               else
               {
                    String sMsg = "NoReadRightNode";
                    clsStaticData.tra.debug(sMsg);
                    eltReturn = hdsTools.eltReturn(-3 , sMsg);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               hdsNode.closeNodeCnx(node);
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return eltReturn;
     }
     
     private void getObjs(Tree nodetree)
     {
          if ((nodetree.node._rights.Read()) && (nodeFilter(nodetree.node.getAttr())))
          {
               getObjectLst(nodetree , nodetree.node._sysattr.NodeID() , 0L , -1L , null , 0);
          }
          else
          {
               clsStaticData.tra.debug("You can't read this node.");
          }
     }
     
     public Element moveObj(long lNodeIdOrigArg, long lNodeIdDestArg, long lLinkId, long lPosition)
     {
          Element eltReturn = hdsTools.eltReturn(-1 , null);
          long lRes = moveObject(lNodeIdOrigArg , lNodeIdDestArg , lLinkId , lPosition);
          if (lRes == 0L)
          {
               DBUtil dbHds = null;
               ResultSet rs = null;
               List<DBUtil.Field> lFieldsWhere = null;
               try
               {
                    lFieldsWhere = new ArrayList();
                    dbHds = new DBUtil(this.sHdsDBName);
                    eltReturn = new Element("Objects");
                    String sSql = "SELECT DKEY, OBJ_DBNAME, OBJ_TABLENAME, OBJ_DKEY, NAME FROM HDSDATALST WHERE NODE_ID = ?";
                    
                    lFieldsWhere.add(new DBUtil.Field("NODE_ID" , Long.valueOf(lNodeIdDestArg) , 2));
                    if (lLinkId != -1L)
                    {
                         sSql = sSql + " AND DKEY = ?";
                         
                         lFieldsWhere.add(new DBUtil.Field("DKEY" , Long.valueOf(lLinkId) , 2));
                    }
                    rs = dbHds.execQueryPrepareStatement("HDSDATALST" , sSql , lFieldsWhere);
                    if (rs != null)
                    {
                         hdsObject hdsObjRef = null;
                         Vector<Object> vectRefInfos = getEltRefInfos(lNodeIdDestArg);
                         String sRefURI;
                         if (vectRefInfos != null)
                         {
                               sRefURI = (String) vectRefInfos.get(0);
                              hdsObjRef = new hdsObject(this.sHdsDBName , (ESDB) URISolver.resolve(sRefURI) , null ,
                                        (prfProfileHDSAPI) vectRefInfos.get(3) , getObjClauseRight());
                         }
                         else
                         {
                              sRefURI = null;
                         }
                         while (rs.next())
                         {
                              hdsObject hdsObj = null;
                              boolean bRightReadObj = false;
                              prfProfileHDSAPI objHdsProfile = getHDSProfile(
                                        ESPRF.toURI(rs.getString("OBJ_DBNAME") , rs.getString("OBJ_TABLENAME") , ""));
                              
                              String sObjectURI = ESDB.toURI(objHdsProfile.getProfile().profile().getProfileDBName() ,
                                        objHdsProfile.getProfileServiceTBName() , rs.getString("OBJ_DKEY"));
                              
                              hdsObj = new hdsObject(this.sHdsDBName , (ESDB) URISolver.resolve(sObjectURI) , hdsObjRef , objHdsProfile ,
                                        getObjClauseRight());
                              
                              hdsObj.setFieldList(this.sFieldsList);
                              bRightReadObj = hdsObj._bRead;
                              if (bRightReadObj)
                              {
                                   Element eltObj = updDOMElementObject(rs.getString("DKEY") , rs.getString("NAME") , lPosition , hdsObj);
                                   
                                   eltReturn.addContent(eltObj);
                              }
                         }
                    }
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error(e.getMessage() , e);
               }
               finally
               {
                    DBUtil.closeRS(rs);
                    DBUtil.close(dbHds);
               }
          }
          else if (lRes == -2L)
          {
               eltReturn = hdsTools.eltReturn(-2 , "LockedNode");
          }
          else if (lRes == -3L)
          {
               eltReturn = hdsTools.eltReturn(-3 , "NoRightToManageLinkedObjects");
          }
          return eltReturn;
     }
     
     public long moveObject(long lNodeIdOrigArg, long lNodeIdDestArg, long lLinkId, long lPosition)
     {
          long lReturn = -1L;
          if ((lPosition == -1L) && (lNodeIdOrigArg == lNodeIdDestArg))
          {
               lReturn = 0L;
          }
          else
          {
               hdsNode nodeOrig = null;
               hdsNode nodeDest = null;
               DBUtil dbHds = null;
               DBUtil dbSys = null;
               try
               {
                    dbHds = new DBUtil(this.sHdsDBName);
                    dbSys = new DBUtil(clsStaticData.dPortalDBName);
                    nodeOrig = new hdsNode(lNodeIdOrigArg , dbSys , dbHds , this.sUserCode , getClauseRight());
                    nodeDest = new hdsNode(lNodeIdDestArg , dbSys , dbHds , this.sUserCode , getClauseRight());
                    if ((nodeOrig != null) && (nodeOrig._bIsLoad) /*&& (nodeOrig.Rights().LkObject())*/)
                    {
                         if ((nodeDest != null) && (nodeDest._bIsLoad) /*&& (nodeDest.Rights().LkObject())*/)
                         {
                              boolean bNodeLck = true;/*this.lckmng.lock(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lNodeIdOrigArg));*/
                              boolean bNodeLckDst = true;/*this.lckmng.lock(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lNodeIdDestArg));*/
                              if ((bNodeLck) && (bNodeLckDst))
                              {
                                   boolean bAutoCommit = setAutoCommit(dbHds , false);
                                   try
                                   {
                                        if (lPosition != -1L)
                                        {
                                             updNumOrder(dbHds , lNodeIdDestArg , lPosition , true);
                                        }
                                        long lCurPos = -1L;
                                        lCurPos = getObjectNumOrder(dbHds , lLinkId);
                                        if (lCurPos != -1L)
                                        {
                                             updNumOrder(dbHds , lNodeIdOrigArg , lCurPos , false);
                                        }
                                        String sSql = "UPDATE HDSDATALST SET ";
                                        if (lNodeIdOrigArg != lNodeIdDestArg)
                                        {
                                             sSql = sSql + "NODE_ID = " + String.valueOf(lNodeIdDestArg);
                                        }
                                        if (lPosition != -1L)
                                        {
                                             if (lNodeIdOrigArg != lNodeIdDestArg)
                                             {
                                                  sSql = sSql + " AND ";
                                             }
                                             if (lPosition < lCurPos)
                                             {
                                                  sSql = sSql + "NUMORDER = " + String.valueOf(lPosition + 1L);
                                             }
                                             else
                                             {
                                                  sSql = sSql + "NUMORDER = " + String.valueOf(lPosition);
                                             }
                                        }
                                        sSql = sSql + " WHERE NODE_ID = " + String.valueOf(lNodeIdOrigArg);
                                        if (lLinkId != -1L)
                                        {
                                             sSql = sSql + " AND DKEY = " + String.valueOf(lLinkId);
                                        }
                                        clsStaticData.tra.debug("moveObj query : " + sSql);
                                        if (dbHds.execModify(sSql) > 0)
                                        {
                                             lReturn = 0L;
                                             commit(dbHds , true);
                                        }
                                        else
                                        {
                                             commit(dbHds , false);
                                        }
                                   }
                                   catch (Exception e)
                                   {
                                        clsStaticData.tra.error(e.getMessage() , e);
                                   }
                                   //this.lckmng.free(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lNodeIdOrigArg));
                                   
                                   //this.lckmng.free(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lNodeIdDestArg));
                                   
                                   setAutoCommit(dbHds , bAutoCommit);
                              }
                              else
                              {
/*                                   if (!bNodeLck)
                                   {
                                        this.lckmng.free(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lNodeIdDestArg));
                                   }
                                   if (!bNodeLckDst)
                                   {
                                        this.lckmng.free(this.sUserCode , this.sHdsDBName , "HDSNODE" , String.valueOf(lNodeIdOrigArg));
                                   }*/
                                   lReturn = -2L;
                              }
                         }
                         else
                         {
                              lReturn = -3L;
                         }
                    }
                    else
                    {
                         lReturn = -3L;
                    }
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error(e.getMessage() , e);
               }
               finally
               {
                    hdsNode.closeNodeCnx(nodeDest);
                    hdsNode.closeNodeCnx(nodeOrig);
                    DBUtil.close(dbSys);
                    DBUtil.close(dbHds);
               }
          }
          return lReturn;
     }
     
     private boolean dupliqElts(DBUtil dbHds, long lNodeId, long lNodeRef)
     {
          boolean bReturn = false;
          ResultSet rs = null;
          try
          {
               String sSql = "SELECT DKEY, OBJ_DBNAME, OBJ_TABLENAME, OBJ_DKEY, NAME, NUMORDER FROM HDSDATALST WHERE NODE_ID = ? ORDER BY NUMORDER ASC";
               
               clsStaticData.tra.debug("dupliqElts query : " + sSql);
               List<DBUtil.Field> lFieldsWhere = new ArrayList();
               lFieldsWhere.add(new DBUtil.Field("NODE_ID" , Long.valueOf(lNodeRef) , 2));
               rs = dbHds.execQueryPrepareStatement("HDSDATALST" , sSql , lFieldsWhere);
               if (rs != null)
               {
                    while (rs.next())
                    {
                         String sObjName = rs.getString("NAME");
                         try
                         {
                              prfProfileHDSAPI objHdsProfile = getHDSProfile(
                                        ESPRF.toURI(rs.getString("OBJ_DBNAME") , rs.getString("OBJ_TABLENAME") , ""));
                              
                              String sURI = ESDB.toURI(objHdsProfile.getProfile().profile().getProfileDBName() ,
                                        objHdsProfile.getProfileServiceTBName() , rs.getString("OBJ_DKEY"));
                              
                              hdsObject objHds = new hdsObject(this.sHdsDBName , (ESDB) URISolver.resolve(sURI) , null , objHdsProfile ,
                                        getObjClauseRight());
                              hdsObject objHdsDup = objHds.dupplicateObj(true , true);
                              String sNewURI = objHdsDup.getObjectURI();
                              String sPrfURI = objHdsProfile.toURI().toString();
                              if (sNewURI != null)
                              {
                                   bReturn = addObjectToNode(lNodeId , sNewURI , sPrfURI , sObjName , false);
                              }
                         }
                         catch (Exception e)
                         {
                              clsStaticData.tra.error(e.getMessage() , e);
                         }
                    }
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.closeRS(rs);
          }
          return bReturn;
     }
     
     private boolean dupliqEltRef(long lNewKey, long lNodeRef)
     {
          boolean bReturn = false;
          
          Vector<Object> vectInfos = getEltRefInfos(lNodeRef);
          if (vectInfos != null)
          {
               String sEltRefUri = (String) vectInfos.get(0);
               String sObjName = (String) vectInfos.get(1);
               try
               {
                    prfProfileHDSAPI objHdsProfile = (prfProfileHDSAPI) vectInfos.get(3);
                    
                    hdsObject objHds = new hdsObject(this.sHdsDBName , (ESDB) URISolver.resolve(sEltRefUri) , null , objHdsProfile ,
                              getObjClauseRight());
                    hdsObject objHdsDup = objHds.dupplicateObj(true , false);
                    String sEltDupl = objHdsDup.getObjectURI();
                    String sPrfUri = objHdsProfile.toURI().toString();
                    if (sEltDupl != null)
                    {
                         bReturn = addObjectToNode(lNewKey , sEltDupl , sPrfUri , sObjName , false);
                    }
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error(e.getMessage() , e);
               }
          }
          return bReturn;
     }
     
     public Element getNodeObjectLst(long lNodeId)
     {
          return getObjectLst(null , lNodeId , 0L , -1L , null , 0);
     }
     
     public Element getQryObjectLst(String sQuery)
     {
          Element eltObjLst = new Element("Objects");
          
          long lBegin = System.currentTimeMillis();
          
          ResultSet rsObjectLst = null;
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               clsStaticData.tra.debug("getObjectLst query : " + sQuery);
               rsObjectLst = dbHds.execQueryPrepareStatement("HDSDATALST" , sQuery , new ArrayList());
               if (rsObjectLst != null)
               {
                    while (rsObjectLst.next())
                    {
                         String sLinkName = rsObjectLst.getString("NAME");
                         String sLinkId = rsObjectLst.getString("DKEY");
                         prfProfileHDSAPI objHdsProfile = getHDSProfile(
                                   ESPRF.toURI(rsObjectLst.getString("OBJ_DBNAME") , rsObjectLst.getString("OBJ_TABLENAME") , ""));
                         
                         String sPart3 = rsObjectLst.getString("OBJ_DKEY");
                         String sDBName = objHdsProfile.getProfile().profile().getProfileDBName();
                         String sTableName = objHdsProfile.getProfileServiceTBName();
                         String sObjectURI = ESDB.toURI(sDBName , sTableName , sPart3);
                         if (hdsTools.verifFilteredRcd(dbHds , sDBName , sTableName , sPart3 , this.sObjectLstFilter , this.objParams))
                         {
                              hdsObject hdsObj = null;
                              boolean bRightReadObj = false;
                              hdsObj = new hdsObject(this.sHdsDBName , (ESDB) URISolver.resolve(sObjectURI) , null , objHdsProfile ,
                                        getObjClauseRight());
                              
                              hdsObj.setFieldList(this.sFieldsList);
                              bRightReadObj = hdsObj._bRead;
                              if (bRightReadObj)
                              {
                                   Element eltObj = updDOMElementObject(sLinkId , sLinkName , -1L , hdsObj);
                                   
                                   eltObjLst.addContent(eltObj);
                              }
                         }
                    }
                    long lEnd = System.currentTimeMillis();
                    bamTools.logActionSrv("OBJSLST" , "hds" , "" , sQuery , "" , "QUERYMODE" , null , null , lEnd - lBegin , "1" , null);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.closeRS(rsObjectLst);
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return eltObjLst;
     }
     
     private String getObjectNameDin(DBUtil dbHds, String sObjName, String sDBName, String sTableName, String sDkey)
     {
          String sObjNameTmp = sObjName;
          String sReturn = sObjName;
          String sSQL = "";
          int idxB;
          int idxE;
          while (((idxB = sObjNameTmp.indexOf("${")) != -1) && ((idxE = sObjNameTmp.indexOf("}" , idxB)) != -1))
          {
               if (sSQL.equals(""))
               {
                    sSQL = sObjNameTmp.substring(idxB + 2 , idxE).toUpperCase();
               }
               else
               {
                    sSQL = sSQL + ", ";
                    sSQL = sSQL + sObjNameTmp.substring(idxB + 2 , idxE).toUpperCase();
               }
               sObjNameTmp = sObjNameTmp.substring(idxE + 1);
          }
          if (!sSQL.equals(""))
          {
               String sUKName = "DKEY";
               
               ResultSet rs = null;
               try
               {
                    TableDesc objTabDesc = new TableDesc(sDBName , sTableName);
                    sUKName = objTabDesc.getUKField();
                    sSQL = "SELECT " + sSQL + " FROM " + objTabDesc.getDBTable() + " WHERE " + sUKName + " = ?";
                    
                    List<DBUtil.Field> lFieldsWhere = new ArrayList();
                    if (objTabDesc.isNumeric(sUKName))
                    {
                         lFieldsWhere.add(new DBUtil.Field(objTabDesc.getDBTable() , sDkey , 2));
                    }
                    else
                    {
                         lFieldsWhere.add(new DBUtil.Field(objTabDesc.getDBTable() , sDkey));
                    }
                    rs = dbHds.execQueryPrepareStatement(objTabDesc.getDBTable() , sSQL , lFieldsWhere);
                    if ((rs != null) && (rs.next()))
                    {
                         while (((idxB = sReturn.indexOf("${")) != -1) && ((idxE = sReturn.indexOf("}" , idxB)) != -1))
                         {
                              sReturn = sReturn.substring(0 , idxB) + rs.getString(sReturn.substring(idxB + 2 , idxE).toUpperCase())
                                        + sReturn.substring(idxE + 1);
                         }
                    }
               }
               catch (Exception e)
               {
                    sReturn = sObjName;
                    clsStaticData.tra.error(e.getMessage() , e);
               }
               finally
               {
                    DBUtil.closeRS(rs);
               }
          }
          return sReturn;
     }
     
     private String getObjectLstQry(long lNodeId, boolean bEltRefMode, Vector<DBUtil.Field> vFieldsWhere)
     {
          String sTruncNameQry = getTruncNameObjLstLbl(vFieldsWhere);
          String sReturn = "";
          if (bEltRefMode)
          {
               String sDfltRight = ", 1, 1, 1, 1, 1, 1";
               sReturn = "SELECT -1 AS DKEYCOUNT,DKEY, OBJ_DBNAME, OBJ_TABLENAME, OBJ_DKEY, NAME, DATECREAT, DATEMODIF, NUMORDER, USERCREAT"
                         + sDfltRight + " FROM " + "HDSDATALST" + " WHERE " + "NODE_ID" + " = ?" + sTruncNameQry + " ORDER BY " + getObjectSort();
               
               vFieldsWhere.add(new DBUtil.Field("NODE_ID" , Long.valueOf(lNodeId) , 2));
          }
          else
          {
               if (this.bDefaultRight)
               {
                    String sDfltRight = ", 1, 1, 1, 1, 1, 1";
                    sReturn = sReturn
                              + "SELECT -1 AS DKEYCOUNT, HDSDATALST.DKEY, HDSDATALST.OBJ_DBNAME, HDSDATALST.OBJ_TABLENAME, HDSDATALST.OBJ_DKEY, HDSDATALST.NAME, HDSDATALST.DATECREAT, HDSDATALST.DATEMODIF, HDSDATALST.NUMORDER, HDSDATALST.USERCREAT";
                    
                    sReturn = sReturn + sDfltRight;
                    sReturn = sReturn + " FROM HDSDATALST";
                    sReturn = sReturn + " WHERE ";
                    sReturn = sReturn + "HDSDATALST.NODE_ID = ?" + sTruncNameQry;
                    
                    sReturn = sReturn + " UNION ";
                    vFieldsWhere.add(new DBUtil.Field("HDSDATALST.NODE_ID" , Long.valueOf(lNodeId) , 2));
               }
               sReturn = sReturn
                         + "SELECT COUNT(HDSDATALST.DKEY) AS DKEYCOUNT, HDSDATALST.DKEY, HDSDATALST.OBJ_DBNAME, HDSDATALST.OBJ_TABLENAME, HDSDATALST.OBJ_DKEY, HDSDATALST.NAME, HDSDATALST.DATECREAT, HDSDATALST.DATEMODIF, HDSDATALST.NUMORDER, HDSDATALST.USERCREAT";
               
               sReturn = sReturn
                         + ", SUM(HDSOBJECTRIGHT.HOR_RIGHT0), SUM(HDSOBJECTRIGHT.HOR_RIGHT1), SUM(HDSOBJECTRIGHT.HOR_RIGHT2), SUM(HDSOBJECTRIGHT.HOR_RIGHT3), SUM(HDSOBJECTRIGHT.HOR_RIGHT4), SUM(HDSOBJECTRIGHT.HOR_RIGHT5)";
               
               sReturn = sReturn + " FROM HDSDATALST, HDSOBJECTRIGHT";
               
               sReturn = sReturn + " WHERE ";
               sReturn = sReturn + "HDSDATALST.NODE_ID = ?" + sTruncNameQry;
               
               sReturn = sReturn
                         + " AND (HDSDATALST.OBJ_DBNAME = HDSOBJECTRIGHT.HOR_OBJDBNAME AND HDSDATALST.OBJ_TABLENAME = HDSOBJECTRIGHT.HOR_OBJTABLENAME AND (HDSDATALST.OBJ_DKEY = HDSOBJECTRIGHT.HOR_OBJDKEY OR HDSOBJECTRIGHT.HOR_OBJDKEY = -1))";
               
               vFieldsWhere.add(new DBUtil.Field("HDSDATALST.NODE_ID" , Long.valueOf(lNodeId) , 2));
               
               Vector<DBUtil.Field> vfield = new Vector();
               sReturn = sReturn + getObjClauseRight(vfield);
               vFieldsWhere.addAll(vfield);
               sReturn = sReturn
                         + " GROUP BY HDSDATALST.DKEY, HDSDATALST.OBJ_DBNAME, HDSDATALST.OBJ_TABLENAME, HDSDATALST.OBJ_DKEY, HDSDATALST.NAME, HDSDATALST.DATECREAT, HDSDATALST.DATEMODIF, HDSDATALST.NUMORDER, HDSDATALST.USERCREAT";
               
               String sOrder = " DESC";
               String sSortNum = "6";
               if (this.bObjSortAsc)
               {
                    sOrder = " ASC";
               }
               if (this.sObjSortArg.equalsIgnoreCase("OBJ_TABLENAME"))
               {
                    sSortNum = "4";
               }
               else if (this.sObjSortArg.equalsIgnoreCase("OBJ_DKEY"))
               {
                    sSortNum = "5";
               }
               else if (this.sObjSortArg.equalsIgnoreCase("NAME"))
               {
                    sSortNum = "6";
               }
               else if (this.sObjSortArg.equalsIgnoreCase("DATECREAT"))
               {
                    sSortNum = "7";
               }
               else if (this.sObjSortArg.equalsIgnoreCase("DATEMODIF"))
               {
                    sSortNum = "8";
               }
               else if (this.sObjSortArg.equalsIgnoreCase("NUMORDER"))
               {
                    sSortNum = "9";
               }
               else if (this.sObjSortArg.equalsIgnoreCase("USERCREAT"))
               {
                    sSortNum = "10";
               }
               if ((sSortNum.equals("4")) || (sSortNum.equals("5")))
               {
                    sReturn = sReturn + " ORDER BY 4 ASC, 5 ASC, 1 DESC";
               }
               else
               {
                    sReturn = sReturn + " ORDER BY " + sSortNum + " " + sOrder;
                    sReturn = sReturn + ", 4 ASC, 5 ASC, 1 DESC";
               }
          }
          clsStaticData.tra.debug("getObjectLstQry query : " + sReturn);
          return sReturn;
     }
     
     private boolean[] getRights(ResultSet rs)
     {
          int iBegRights = 11;
          
          long lCountDkey = 0L;
          long lRead = 0L;
          long lWrite = 0L;
          long lMove = 0L;
          long lCopy = 0L;
          long lDelete = 0L;
          long lMngRights = 0L;
          try
          {
               lCountDkey = rs.getLong("DKEYCOUNT");
               lRead = rs.getLong(iBegRights);
               lWrite = rs.getLong(iBegRights + 1);
               lMove = rs.getLong(iBegRights + 2);
               lCopy = rs.getLong(iBegRights + 3);
               lDelete = rs.getLong(iBegRights + 4);
               lMngRights = rs.getLong(iBegRights + 5);
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          return getRights(lCountDkey , lRead , lWrite , lMove , lCopy , lDelete , lMngRights);
     }
     
     private boolean[] getRights(ESASQL.record objRecord)
     {
          int iBegRights = 10;
          
          long lRead = 0L;
          long lWrite = 0L;
          long lMove = 0L;
          long lCopy = 0L;
          long lDelete = 0L;
          long lMngRights = 0L;
          long lCountDkey = ESATools.parseLong(((ESASQL.field) objRecord.hshFields().get("DKEYCOUNT")).fieldSQLValue() , -1L);
          lRead = ESATools.parseLong(((ESASQL.field) objRecord.fields().get(iBegRights)).fieldSQLValue() , -1L);
          lWrite = ESATools.parseLong(((ESASQL.field) objRecord.fields().get(iBegRights + 1)).fieldSQLValue() , -1L);
          lMove = ESATools.parseLong(((ESASQL.field) objRecord.fields().get(iBegRights + 2)).fieldSQLValue() , -1L);
          lCopy = ESATools.parseLong(((ESASQL.field) objRecord.fields().get(iBegRights + 3)).fieldSQLValue() , -1L);
          lDelete = ESATools.parseLong(((ESASQL.field) objRecord.fields().get(iBegRights + 4)).fieldSQLValue() , -1L);
          lMngRights = ESATools.parseLong(((ESASQL.field) objRecord.fields().get(iBegRights + 5)).fieldSQLValue() , -1L);
          return getRights(lCountDkey , lRead , lWrite , lMove , lCopy , lDelete , lMngRights);
     }
     
     private boolean[] getRights(long lCountDkey, long lRead, long lWrite, long lMove, long lCopy, long lDelete, long lMngRights)
     {
          boolean[] bTabRights = new boolean[10];
          boolean bRead;
          boolean bWrite;
          boolean bMove;
          boolean bCopy;
          boolean bDelete;
          boolean bMngRights;
          if (this.bRightUnion)
          {
               bRead = lRead > 0L;
               bWrite = lWrite > 0L;
               bMove = lMove > 0L;
               bCopy = lCopy > 0L;
               bDelete = lDelete > 0L;
               bMngRights = lMngRights > 0L;
          }
          else
          {
               bRead = lRead == lCountDkey;
               bWrite = lWrite == lCountDkey;
               bMove = lMove == lCountDkey;
               bCopy = lCopy == lCountDkey;
               bDelete = lDelete == lCountDkey;
               bMngRights = lMngRights == lCountDkey;
          }
          if (hdsTools.isHdsAdmin(this.sUserCode , this.hdsParamsObj))
          {
               bRead = true;
               bDelete = true;
               bMngRights = true;
          }
          bTabRights[0] = bRead;
          bTabRights[1] = bWrite;
          bTabRights[2] = bMove;
          bTabRights[3] = bCopy;
          bTabRights[4] = bDelete;
          bTabRights[5] = bMngRights;
          bTabRights[6] = false;
          bTabRights[7] = false;
          bTabRights[8] = false;
          bTabRights[9] = false;
          return bTabRights;
     }
     
     protected Element getObjectLst(Tree nodetree, long lNodeId, long lFirst, long lCount, StructSeek seekInfoArg, int iModePg)
     {
          Element eltReturn;
          if (lCount == -1L)
          {
               eltReturn = getObjectLstByPrf(nodetree , lNodeId , seekInfoArg);
          }
          else
          {
               eltReturn = getObjectLstStd(nodetree , lNodeId , lFirst , lCount , seekInfoArg , iModePg);
          }
          return eltReturn;
     }
     
     private String getTruncNameObjLstLbl(List<DBUtil.Field> vFieldsWhere)
     {
          return hdsTools.getTruncNameObjLstLbl(this.sObjectLstLblFilter , vFieldsWhere);
     }
     
     private String truncate(String sValue, int nb)
     {
          String sReturn;
          if (sValue != null)
          {
               if (sValue.length() > nb)
               {
                    sReturn = sValue.substring(0 , nb) + "...";
               }
               else
               {
                    sReturn = sValue;
               }
          }
          else
          {
               sReturn = "";
          }
          return sReturn;
     }
     
     private Element getComboLabelObjLst(long lCount, long lNodeId, DBUtil dbHds)
     {
          Element eltReturn = null;
          ResultSet rs = null;
          Vector<DBUtil.Field> vFieldsWhere = new Vector();
          String sSql = "SELECT NAME";
          if (sSql.toUpperCase().indexOf(this.sObjSortArg.toUpperCase()) == -1)
          {
               sSql = sSql + ", " + this.sObjSortArg;
          }
          sSql = sSql + " FROM HDSDATALST WHERE NODE_ID = ?";
          
          sSql = sSql + getTruncNameObjLstLbl(vFieldsWhere);
          sSql = sSql + " ORDER BY " + getObjectSort();
          try
          {
               vFieldsWhere.add(new DBUtil.Field("NODE_ID" , Long.valueOf(lNodeId) , 2));
               rs = dbHds.execQueryPrepareStatement("HDSDATALST" , sSql , vFieldsWhere , 1004 , 1007);
               if ((rs != null) && (rs.last()))
               {
                    long nbRows = rs.getRow();
                    long curRowBeg = 1L;
                    long curRowEnd = curRowBeg + (lCount - 1L);
                    if (curRowEnd < nbRows)
                    {
                         eltReturn = new Element("select");
                         
                         rs.absolute((int) curRowBeg);
                         while (curRowBeg <= nbRows)
                         {
                              Element eltOption = new Element("option");
                              Element eltBegIdx = new Element("begidx");
                              Element eltBegLbl = new Element("beglbl");
                              Element eltEndIdx = new Element("endidx");
                              Element eltEndLbl = new Element("endlbl");
                              String sEndLbl;
                              String sBegLbl;
                              if (curRowEnd <= nbRows)
                              {
                                   rs.absolute((int) curRowBeg);
                                   sBegLbl = rs.getString("NAME");
                                   rs.absolute((int) curRowEnd);
                                   sEndLbl = rs.getString("NAME");
                              }
                              else
                              {
                                   rs.absolute((int) curRowBeg);
                                   sBegLbl = rs.getString("NAME");
                                   rs.last();
                                   sEndLbl = rs.getString("NAME");
                              }
                              eltBegIdx.addContent(new CDATA(String.valueOf(curRowBeg - 1L)));
                              eltBegLbl.addContent(new CDATA(truncate(sBegLbl , 10)));
                              eltEndIdx.addContent(new CDATA(String.valueOf(curRowEnd - 1L)));
                              eltEndLbl.addContent(new CDATA(truncate(sEndLbl , 10)));
                              
                              eltOption.addContent(eltBegIdx);
                              eltOption.addContent(eltBegLbl);
                              eltOption.addContent(eltEndIdx);
                              eltOption.addContent(eltEndLbl);
                              eltReturn.addContent(eltOption);
                              
                              curRowBeg = curRowEnd + 1L;
                              curRowEnd = curRowBeg + (lCount - 1L);
                         }
                    }
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.closeRS(rs);
          }
          return eltReturn;
     }
     
     private Element getObjectLstStd(Tree nodetree, long lNodeId, long lFirst, long lCount, StructSeek seekInfoArg, int iModePg)
     {
          long lBegin = System.currentTimeMillis();
          Element eltObjLst = new Element("Objects");
          
          Vector<DBUtil.Field> vFieldsWhere = new Vector();
          
          ResultSet rsObjectLst = null;
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               StructSeek seekTmp;
               if (seekInfoArg != null)
               {
                    seekTmp = seekInfoArg;
               }
               else
               {
                    seekTmp = new StructSeek();
               }
               seekTmp.lReadChildren = 0L;
               seekTmp.lDispChildren = 0L;
               seekTmp.lCount = 0L;
               seekTmp.bLast = true;
               
               String sSql = "SELECT COUNT(*)  FROM HDSDATALST WHERE NODE_ID = ?";
               
               vFieldsWhere.add(new DBUtil.Field("NODE_ID" , Long.valueOf(lNodeId) , 2));
               String sTruncNameQry = getTruncNameObjLstLbl(vFieldsWhere);
               sSql = sSql + sTruncNameQry;
               
               rsObjectLst = dbHds.execQueryPrepareStatement("HDSDATALST" , sSql , vFieldsWhere , 1004 , 1007);
               if ((rsObjectLst != null) && (rsObjectLst.next()))
               {
                    seekTmp.lCount = rsObjectLst.getLong(1);
               }
               DBUtil.closeRS(rsObjectLst);
               rsObjectLst = null;
               if ((lCount == -1L) || (lCount > 0L))
               {
                    Vector<Object> vectRefInfos = getEltRefInfos(lNodeId);
                    
                    boolean bEltRefMode = false;
                    boolean bRightReadEltRef = false;
                    hdsObject objHdsRef = null;
                    String sEltRefURI;
                    if (vectRefInfos != null)
                    {
                         bEltRefMode = true;
                         sEltRefURI = (String) vectRefInfos.get(0);
                         try
                         {
                              objHdsRef = new hdsObject(this.sHdsDBName , (ESDB) URISolver.resolve(sEltRefURI) , null ,
                                        (prfProfileHDSAPI) vectRefInfos.get(3) , getObjClauseRight());
                              
                              objHdsRef.setFieldList(this.sFieldsList);
                              bRightReadEltRef = objHdsRef._bRead;
                         }
                         catch (Exception e)
                         {
                              clsStaticData.tra.error(e.getMessage() , e);
                         }
                    }
                    else
                    {
                         sEltRefURI = null;
                    }
                    if (((bEltRefMode) && (bRightReadEltRef)) || (!bEltRefMode))
                    {
                         if ((seekTmp.lCount > 0L) && (seekTmp.lCount > lFirst))
                         {
                              Element eltSelect = getComboLabelObjLst(lCount , lNodeId , dbHds);
                              if (eltSelect != null)
                              {
                                   eltObjLst.addContent(eltSelect);
                              }
                              vFieldsWhere = new Vector();
                              sSql = getObjectLstQry(lNodeId , bEltRefMode , vFieldsWhere);
                              rsObjectLst = dbHds.execQueryPrepareStatement("HDSDATALST" , sSql , vFieldsWhere , 1004 , 1007);
                              if (rsObjectLst != null)
                              {
                                   if ((lCount <= 0L) ||
                                             
                                             (lFirst > 0L))
                                   {
                                        if (this.bDefaultRight)
                                        {
                                             long lLinkPreviousSeek = -1L;
                                             long lLinkIdSeek = -1L;
                                             int iDkeyCountSeek = -1;
                                             rsObjectLst.beforeFirst();
                                             int iCptSeek = 0;
                                             int iCptFull = 0;
                                             String sLabel = "";
                                             while ((rsObjectLst.next()) && (iCptSeek < lFirst))
                                             {
                                                  iCptFull++;
                                                  iDkeyCountSeek = rsObjectLst.getInt("DKEYCOUNT");
                                                  lLinkIdSeek = rsObjectLst.getLong("DKEY");
                                                  sLabel = rsObjectLst.getString("NAME");
                                                  if (lLinkIdSeek != lLinkPreviousSeek)
                                                  {
                                                       lLinkPreviousSeek = lLinkIdSeek;
                                                       iCptSeek++;
                                                  }
                                                  else if (iDkeyCountSeek != -1)
                                                  {
                                                       iCptSeek++;
                                                  }
                                             }
                                             clsStaticData.tra.debug("SQL : " + sSql + "\nLabel : " + sLabel + "(" + String.valueOf(lLinkIdSeek)
                                                       + ")\nSeek : " + String.valueOf(iCptSeek) + "/" + String.valueOf(iCptFull) + "/"
                                                       + String.valueOf(seekTmp.lCount));
                                        }
                                        else
                                        {
                                             rsObjectLst.absolute((int) lFirst);
                                        }
                                   }
                                   else
                                   {
                                        rsObjectLst.beforeFirst();
                                   }
                                   long lLinkPrevious = -1L;
                                   long lLinkId = -1L;
                                   boolean bDcLk = this.hdsParamsObj.getDynLk();
                                   while ((rsObjectLst.next()) && ((seekTmp.lDispChildren < lCount) || (lCount == -1L)))
                                   {
                                        lLinkId = rsObjectLst.getLong("DKEY");
                                        if (lLinkId != lLinkPrevious)
                                        {
                                             String sLinkName = rsObjectLst.getString("NAME");
                                             prfProfileHDSAPI objHdsProfile = getHDSProfile(ESPRF.toURI(rsObjectLst.getString("OBJ_DBNAME") ,
                                                       rsObjectLst.getString("OBJ_TABLENAME") , ""));
                                             
                                             String sPart3 = rsObjectLst.getString("OBJ_DKEY");
                                             String sDBName = objHdsProfile.getProfile().profile().getProfileDBName();
                                             String sTableName = objHdsProfile.getProfileServiceTBName();
                                             String sObjectURI = ESDB.toURI(sDBName , sTableName , sPart3);
                                             if (bDcLk)
                                             {
                                                  sLinkName = getObjectNameDin(dbHds , sLinkName , sDBName , sTableName , sPart3);
                                             }
                                             seekTmp.lReadChildren++;
                                             if (iModePg == 1)
                                             {
                                                  seekTmp.lReadChildren++;
                                             }
                                             if (hdsTools.verifFilteredRcd(dbHds , sDBName , sTableName , sPart3 , this.sObjectLstFilter ,
                                                       this.objParams))
                                             {
                                                  boolean bCmpEltRef = false;
                                                  hdsObject curHdsObj;
                                                  if ((sEltRefURI != null) && (sEltRefURI.equalsIgnoreCase(sObjectURI)))
                                                  {
                                                       curHdsObj = objHdsRef;
                                                       bCmpEltRef = true;
                                                  }
                                                  else
                                                  {
                                                       boolean[] bTabRights = getRights(rsObjectLst);
                                                       curHdsObj = new hdsObject(this.sHdsDBName , (ESDB) URISolver.resolve(sObjectURI) , objHdsRef ,
                                                                 objHdsProfile , bTabRights);
                                                       
                                                       curHdsObj.setFieldList(this.sFieldsList);
                                                  }
                                                  if (curHdsObj._bRead)
                                                  {
                                                       if (iModePg == 0)
                                                       {
                                                            seekTmp.lDispChildren++;
                                                       }
                                                       Element eltObj = null;
                                                       if (nodetree != null)
                                                       {
                                                            StructObject curObj = new StructObject(String.valueOf(lLinkId) , sLinkName ,
                                                                      rsObjectLst.getString("DATECREAT") , rsObjectLst.getString("DATEMODIF") );
                                                            
                                                            curObj.setURI(curHdsObj.getObjectDBName() , curHdsObj.getObjectTableName() ,
                                                                      String.valueOf(curHdsObj.getObjectID()));
                                                            nodetree.addObjectChild(curObj);
                                                       }
                                                       else
                                                       {
                                                            eltObj = updDOMElementObject(String.valueOf(lLinkId) , sLinkName ,
                                                                      rsObjectLst.getLong("NUMORDER") , curHdsObj);
                                                            if (bCmpEltRef)
                                                            {
                                                                 boolean bCurMngRights = curHdsObj._bMngRights;
                                                                 if ((bCurMngRights) || ((lCount == 1L) && (seekTmp.lCount != 1L)))
                                                                 {
                                                                      eltObj.setAttribute("EltRef" , "yes");
                                                                      eltObjLst.addContent(eltObj);
                                                                 }
                                                            }
                                                            else
                                                            {
                                                                 if ((!rsObjectLst.isLast()) && (seekTmp.lDispChildren == lCount))
                                                                 {
                                                                      eltObj.setAttribute("Next" , String.valueOf(seekTmp.lReadChildren + lFirst));
                                                                      eltObj.setAttribute("End" , "no");
                                                                 }
                                                                 eltObjLst.addContent(eltObj);
                                                            }
                                                       }
                                                  }
                                             }
                                             lLinkPrevious = lLinkId;
                                        }
                                   }
                                   seekTmp.bLast = rsObjectLst.isAfterLast();
                              }
                              DBUtil.closeRS(rsObjectLst);
                              rsObjectLst = null;
                         }
                    }
                    long lEnd = System.currentTimeMillis();
                    if (lCount > 1L)
                    {
                         bamTools.logActionSrv("OBJSLST" , "hds" , "" , String.valueOf(lNodeId) , String.valueOf(seekTmp.lDispChildren) ,
                                   "NODELSTMODE" , null , null , lEnd - lBegin , "1" , null);
                    }
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.closeRS(rsObjectLst);
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return eltObjLst;
     }
     
     private String getQryObjLstByPrf(long lNodeId, prfProfileHDSAPI objHdsPrf, String sShowFields, List<DBUtil.Field> lFields) throws Exception
     {
          String sReturn = "";
          String sReturnPart1 = "";
          String sReturnPart2 = "";
          TableDesc tdesc = new TableDesc(objHdsPrf.getProfile().profile().getProfileDBName() , objHdsPrf.getProfileServiceTBName());
          if (this.bDefaultRight)
          {
               String sDfltRight = ", 1, 1, 1, 1, 1, 1";
               sReturnPart1 = sReturnPart1
                         + "SELECT -1 AS DKEYCOUNT, HDSDATALST.DKEY AS LINKID, HDSDATALST.OBJ_DBNAME, HDSDATALST.OBJ_TABLENAME, HDSDATALST.OBJ_DKEY, HDSDATALST.NAME, HDSDATALST.DATECREAT, HDSDATALST.DATEMODIF, HDSDATALST.NUMORDER, HDSDATALST.USERCREAT";
               sReturnPart1 = sReturnPart1 + sDfltRight;
               sReturnPart1 = sReturnPart1 + ", " + sShowFields;
               sReturnPart1 = sReturnPart1 + " FROM HDSDATALST, " + tdesc.getDBTable();
               sReturnPart1 = sReturnPart1 + " WHERE ";
               sReturnPart1 = sReturnPart1 + "HDSDATALST.NODE_ID = ?";
               lFields.add(new DBUtil.Field("HDSDATALST.NODE_ID" , Long.valueOf(lNodeId) , 2));
               Vector<DBUtil.Field> vFields = new Vector();
               
               sReturnPart1 = sReturnPart1 + getTruncNameObjLstLbl(vFields) + " AND (" + "HDSDATALST" + "." + "OBJ_DBNAME" + " = ? AND "
                         + "HDSDATALST" + "." + "OBJ_TABLENAME" + " = ?  AND " + "HDSDATALST" + "." + "OBJ_DKEY" + " = " + tdesc.getDBTable() + "."
                         + tdesc.getUKField() + " )";
               lFields.addAll(vFields);
               lFields.add(new DBUtil.Field("HDSDATALST.OBJ_DBNAME" , objHdsPrf.prfDBName()));
               lFields.add(new DBUtil.Field("HDSDATALST.OBJ_TABLENAME" , objHdsPrf.profileService().getPrfServProfileCode()));
               
               StringBuffer buf = new StringBuffer(sReturnPart1);
               if (hdsTools.getFilteredQuery(tdesc.getDBName() , tdesc.getTableName() , buf , this.sObjectLstFilter , this.objParams))
               {
                    sReturnPart1 = buf.toString();
               }
               sReturnPart1 = sReturnPart1 + " UNION ";
          }
          sReturnPart2 = sReturnPart2
                    + "SELECT COUNT(HDSDATALST.DKEY) AS DKEYCOUNT, HDSDATALST.DKEY AS LINKID, HDSDATALST.OBJ_DBNAME, HDSDATALST.OBJ_TABLENAME, HDSDATALST.OBJ_DKEY, HDSDATALST.NAME, HDSDATALST.DATECREAT, HDSDATALST.DATEMODIF, HDSDATALST.NUMORDER, HDSDATALST.USERCREAT";
          sReturnPart2 = sReturnPart2
                    + ", SUM(HDSOBJECTRIGHT.HOR_RIGHT0), SUM(HDSOBJECTRIGHT.HOR_RIGHT1), SUM(HDSOBJECTRIGHT.HOR_RIGHT2), SUM(HDSOBJECTRIGHT.HOR_RIGHT3), SUM(HDSOBJECTRIGHT.HOR_RIGHT4), SUM(HDSOBJECTRIGHT.HOR_RIGHT5)";
          sReturnPart2 = sReturnPart2 + ", " + sShowFields;
          sReturnPart2 = sReturnPart2 + " FROM HDSDATALST, HDSOBJECTRIGHT, " + tdesc.getDBTable();
          sReturnPart2 = sReturnPart2 + " WHERE ";
          sReturnPart2 = sReturnPart2 + "HDSDATALST.NODE_ID = ?";
          lFields.add(new DBUtil.Field("HDSDATALST.NODE_ID" , Long.valueOf(lNodeId) , 2));
          Vector<DBUtil.Field> vFields = new Vector();
          sReturnPart2 = sReturnPart2 + getTruncNameObjLstLbl(vFields);
          lFields.addAll(vFields);
          sReturnPart2 = sReturnPart2
                    + " AND (HDSDATALST.OBJ_DBNAME = HDSOBJECTRIGHT.HOR_OBJDBNAME AND HDSDATALST.OBJ_TABLENAME = HDSOBJECTRIGHT.HOR_OBJTABLENAME AND (HDSDATALST.OBJ_DBNAME = ? AND HDSDATALST.OBJ_TABLENAME = ? AND HDSDATALST.OBJ_DKEY = "
                    + tdesc.getDBTable() + "." + tdesc.getUKField() + " )" + " AND (" + "HDSDATALST" + "." + "OBJ_DKEY" + " = " + "HDSOBJECTRIGHT"
                    + "." + "HOR_OBJDKEY" + " OR " + "HDSOBJECTRIGHT" + "." + "HOR_OBJDKEY" + " = -1))";
          lFields.add(new DBUtil.Field("HDSDATALST.OBJ_DBNAME" , objHdsPrf.prfDBName()));
          lFields.add(new DBUtil.Field("HDSDATALST.OBJ_TABLENAME" , objHdsPrf.profileService().getPrfServProfileCode()));
          vFields = new Vector();
          sReturnPart2 = sReturnPart2 + getObjClauseRight(vFields);
          lFields.addAll(vFields);
          sReturnPart2 = sReturnPart2
                    + " GROUP BY HDSDATALST.DKEY, HDSDATALST.OBJ_DBNAME, HDSDATALST.OBJ_TABLENAME, HDSDATALST.OBJ_DKEY, HDSDATALST.NAME, HDSDATALST.DATECREAT, HDSDATALST.DATEMODIF, HDSDATALST.NUMORDER, HDSDATALST.USERCREAT, "
                    + sShowFields;
          
          StringBuffer buf = new StringBuffer(sReturnPart2);
          if (hdsTools.getFilteredQuery(tdesc.getDBName() , tdesc.getTableName() , buf , this.sObjectLstFilter , this.objParams))
          {
               sReturnPart2 = buf.toString();
          }
          String sOrder = " DESC";
          String sSortNum = "6";
          if (this.bObjSortAsc)
          {
               sOrder = " ASC";
          }
          if (this.sObjSortArg.equalsIgnoreCase("OBJ_TABLENAME"))
          {
               sSortNum = "4";
          }
          else if (this.sObjSortArg.equalsIgnoreCase("OBJ_DKEY"))
          {
               sSortNum = "5";
          }
          else if (this.sObjSortArg.equalsIgnoreCase("NAME"))
          {
               sSortNum = "6";
          }
          else if (this.sObjSortArg.equalsIgnoreCase("DATECREAT"))
          {
               sSortNum = "7";
          }
          else if (this.sObjSortArg.equalsIgnoreCase("DATEMODIF"))
          {
               sSortNum = "8";
          }
          else if (this.sObjSortArg.equalsIgnoreCase("NUMORDER"))
          {
               sSortNum = "9";
          }
          else if (this.sObjSortArg.equalsIgnoreCase("USERCREAT"))
          {
               sSortNum = "10";
          }
          if ((sSortNum.equals("4")) || (sSortNum.equals("5")))
          {
               sReturnPart2 = sReturnPart2 + " ORDER BY 4 ASC, 5 ASC, 1 DESC";
          }
          else
          {
               sReturnPart2 = sReturnPart2 + " ORDER BY " + sSortNum + " " + sOrder;
               sReturnPart2 = sReturnPart2 + ", 4 ASC, 5 ASC, 1 DESC";
          }
          sReturn = sReturnPart1 + sReturnPart2;
          clsStaticData.tra.debug("getQryObjLstByPrf query : " + sReturn);
          return sReturn;
     }
     
     private Element getObjectLstByPrf(Tree nodetree, long lNodeId, StructSeek seekInfoArg)
     {
          long lBegin = System.currentTimeMillis();
          Element eltObjLst = new Element("Objects");
          StructSeek seekTmp;
          if (seekInfoArg != null)
          {
               seekTmp = seekInfoArg;
          }
          else
          {
               seekTmp = new StructSeek();
          }
          seekTmp.lReadChildren = 0L;
          seekTmp.lDispChildren = 0L;
          seekTmp.lCount = 0L;
          seekTmp.bLast = true;
          
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          ResultSet rsDistinctPrf = null;
          try
          {
               dbHds = new DBUtil(this.sHdsDBName);
               dbSys = new DBUtil(clsStaticData.dPortalDBName);
               
               List<DBUtil.Field> lFieldsWhere = new ArrayList();
               
               String sSql = "SELECT DISTINCT OBJ_DBNAME, OBJ_TABLENAME  FROM HDSDATALST WHERE NODE_ID = ?" + getTruncNameObjLstLbl(lFieldsWhere);
               lFieldsWhere.add(new DBUtil.Field("NODE_ID" , Long.valueOf(lNodeId) , 2));
               rsDistinctPrf = dbHds.execQueryPrepareStatement("HDSDATALST" , sSql , lFieldsWhere);
               if (rsDistinctPrf != null)
               {
                    while (rsDistinctPrf.next())
                    {
                         prfProfileHDSAPI objHdsProfile = getHDSProfile(
                                   ESPRF.toURI(rsDistinctPrf.getString("OBJ_DBNAME") , rsDistinctPrf.getString("OBJ_TABLENAME") , ""));
                         
                         TableDesc tdesc = new TableDesc(objHdsProfile.getProfile().profile().getProfileDBName() ,
                                   objHdsProfile.getProfileServiceTBName());
                         
                         String sShowFields = tdesc.getAllFields("show");
                         String[] arrayFields = sShowFields.split(",");
                         sShowFields = tdesc.getDBTable() + "." + sShowFields.replaceAll(", " ,
                                   new StringBuilder().append(", ").append(tdesc.getDBTable()).append(".").toString());
                         
                         List<DBUtil.Field> lFields = new ArrayList();
                         sSql = getQryObjLstByPrf(lNodeId , objHdsProfile , sShowFields , lFields);
                         ESASQL objQry = new ESASQL();
                         
                         ESASQL.result objRes = objQry.SQLQuery(null , objHdsProfile.getProfile().profile().getProfileDBName() ,
                                   objHdsProfile.getProfileServiceTBName() , sSql , sShowFields , lFields , 1 , -1);
                         
                         Vector<ESASQL.record> vectRecords = objRes.records();
                         
                         long lLinkId = -1L;
                         long lPrevLinkId = -1L;
                         for (int iRcds = 0; iRcds < vectRecords.size(); iRcds++)
                         {
                              ESASQL.record objRecord = (ESASQL.record) vectRecords.get(iRcds);
                              
                              String sLinkName = ((ESASQL.field) objRecord.hshFields().get("NAME")).fieldSQLValue();
                              String sLinkId = ((ESASQL.field) objRecord.hshFields().get("LinkId".toUpperCase())).fieldSQLValue();
                              String sDkey = ((ESASQL.field) objRecord.hshFields().get("OBJ_DKEY")).fieldSQLValue();
                              lLinkId = ESATools.parseLong(sLinkId , -1L);
                              if (lLinkId != lPrevLinkId)
                              {
                                   boolean[] bTabRights = getRights(objRecord);
                                   
                                   seekTmp.lReadChildren++;
                                   seekTmp.lCount++;
                                   if (bTabRights[0])
                                   {
                                        String sDBName = objHdsProfile.getProfile().profile().getProfileDBName();
                                        String sTableName = objHdsProfile.getProfileServiceTBName();
                                        Object objType = objHdsProfile;
                                        seekTmp.lDispChildren++;
                                        Element eltObj = null;
                                        if (nodetree != null)
                                        {
                                             StructObject curObj = new StructObject(sLinkId , sLinkName ,
                                                       ((ESASQL.field) objRecord.hshFields().get("DATECREAT")).fieldSQLValue() ,
                                                       ((ESASQL.field) objRecord.hshFields().get("DATEMODIF")).fieldSQLValue() );
                                             
                                             curObj.setURI(sDBName , sTableName , sDkey);
                                             nodetree.addObjectChild(curObj);
                                        }
                                        else
                                        {
                                             eltObj = updDOMElementObjectByPrf(sDBName , sTableName , sDkey , objRecord , objType , bTabRights ,
                                                       arrayFields);
                                             if (eltObj != null)
                                             {
                                                  eltObjLst.addContent(eltObj);
                                             }
                                        }
                                   }
                                   lPrevLinkId = lLinkId;
                              }
                         }
                    }
                    long lEnd = System.currentTimeMillis();
                    bamTools.logActionSrv("OBJSLST" , "hds" , "" , String.valueOf(lNodeId) , String.valueOf(seekTmp.lCount) , "NODELSTMODE" , null ,
                              null , lEnd - lBegin , "1" , null);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.closeRS(rsDistinctPrf);
               DBUtil.close(dbSys);
               DBUtil.close(dbHds);
          }
          return eltObjLst;
     }
     
     private Element updDOMElementObjectByPrf(String sDBName, String sTableName, String sDkey, ESASQL.record objRecord, Object objType,
               boolean[] bTabRights, String[] arrayFields)
     {
          Element eltReturn;
          try
          {
               String sLinkName = ((ESASQL.field) objRecord.hshFields().get("NAME")).fieldSQLValue();
               String sLinkId = ((ESASQL.field) objRecord.hshFields().get("LinkId".toUpperCase())).fieldSQLValue();
               String sObjectURI = ESDB.toURI(sDBName , sTableName , sDkey);
               
               eltReturn = new Element("Object");
               String sTmp = "Object_" + sDBName + "_" + sTableName + "_" + sDkey;
               
               eltReturn.setAttribute("Name" , sTmp);
               eltReturn.setAttribute("ObjectURI" , sObjectURI);
               eltReturn.setAttribute("LinkId" , String.valueOf(sLinkId));
               eltReturn.setAttribute("NumOrder" , String.valueOf(((ESASQL.field) objRecord.hshFields().get("NUMORDER")).fieldSQLValue()));
               eltReturn.setText(sDkey);
               
               eltReturn.setAttribute("ObjectURI" , sObjectURI);
               prfProfileHDSAPI objHdsProfile = (prfProfileHDSAPI) objType;
               String sPrfCode = objHdsProfile.profileService().getPrfServProfileCode();
               String sPrfLabel = objHdsProfile.getProfile().profile().getProfileLabel();
               String sPrfId = String.valueOf(objHdsProfile.profileService().getId());
               String sPrfURI = objHdsProfile.toURI().toString();
               eltReturn.setAttribute("PrfId" , sPrfId);
               
               Element eltRights = new Element("RIGHTS");
               eltRights.setAttribute("R_READ" , bTabRights[0]  ? "yes" : "no");
               eltRights.setAttribute("R_WRITE" , bTabRights[1]? "yes" : "no");
               eltRights.setAttribute("R_MOVE" , bTabRights[2]? "yes" : "no");
               eltRights.setAttribute("R_COPY" , bTabRights[3]  ? "yes" : "no");
               eltRights.setAttribute("R_DEL" , bTabRights[4]  ? "yes" : "no");
               eltRights.setAttribute("R_RIGHTS" , bTabRights[5]  ? "yes" : "no");
               eltReturn.addContent(eltRights);
               
               Element eltUriInfos = new Element("Uri");
               eltUriInfos.setAttribute("fullUri" , sObjectURI);
               eltUriInfos.setAttribute("DBName" , sDBName);
               eltUriInfos.setAttribute("TableName" , sTableName);
               eltUriInfos.setAttribute("RecordKey" , sDkey);
               try
               {
                    TableDesc tdesc = new TableDesc(sDBName , sTableName);
                    
                    Element eltAttr = getAttributesFromURI(objRecord , arrayFields);
                    eltAttr.setAttribute("ObjectTypeID" , sPrfId);
                    eltAttr.setAttribute("ObjectTypeName" , sPrfCode);
                    eltAttr.setAttribute("ObjectTypeLabel" , sPrfLabel);
                    eltAttr.setAttribute("ObjectDBName" , sDBName);
                    eltAttr.setAttribute("ObjectTableName" , sTableName);
                    eltAttr.setAttribute("ObjectDKeyName" , tdesc.getUKField());
                    eltAttr.setAttribute("ObjectDBTable" , tdesc.getDBTable());
                    eltAttr.setAttribute("DocsDBName" , tdesc.getDocsDBName());
                    eltAttr.setAttribute("ObjectID" , sDkey);
                    eltAttr.setAttribute("PrfUri" , sPrfURI);
                    eltAttr.addContent(eltUriInfos);
                    eltReturn.addContent(eltAttr);
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error(e.getMessage() , e);
               }
               if (sLinkName != null)
               {
                    String sTrLabel = translate(sLinkName);
                    eltReturn.setAttribute("Label" , sTrLabel);
                    sTmp = "\\\\\"";
                    sTrLabel = sTrLabel.replaceAll("\"" , sTmp);
                    eltReturn.setAttribute("Label_" , sTrLabel);
                    
                    String sTrLabelCode = sLinkName;
                    eltReturn.setAttribute("LabelCode" , sTrLabelCode);
                    sTrLabelCode = sTrLabelCode.replaceAll("\"" , sTmp);
                    eltReturn.setAttribute("LabelCode_" , sTrLabelCode);
               }
               else
               {
                    eltReturn.setAttribute("Label" , "");
                    eltReturn.setAttribute("Label_" , "");
                    eltReturn.setAttribute("LabelCode" , "");
                    eltReturn.setAttribute("LabelCode_" , "");
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
               eltReturn = null;
          }
          return eltReturn;
     }
     
     private Element getAttributesFromURI(ESASQL.record objRecord, String[] arrayFields) throws Exception
     {
          Element eltReturn = new Element("Attributes");
          if (hdsTools.getHDSService().getParamBoolValue("hdsFullObjAttr" , false))
          {
               if (arrayFields.length != 0)
               {
                    for (int i = 0; i < arrayFields.length; i++)
                    {
                         ESASQL.field objField = (ESASQL.field) objRecord.hshFields().get(arrayFields[i].trim());
                         if (objField != null)
                         {
                              Element eltField = new Element("Attribute");
                              eltField.setAttribute("Name" , clsStaticData.getOldName(objField.fieldName()));
                              
                              eltField.setAttribute("Label" , objField.fieldLabel());
                              eltField.setAttribute("Value" , objField.fieldValue());
                              eltReturn.addContent(eltField);
                         }
                    }
               }
               else
               {
                    Vector<ESASQL.field> vectFields = objRecord.fields();
                    for (int iFlds = 0; iFlds < vectFields.size(); iFlds++)
                    {
                         ESASQL.field objField = (ESASQL.field) vectFields.get(iFlds);
                         Element eltField = new Element("Attribute");
                         eltField.setAttribute("Name" , clsStaticData.getOldName(objField.fieldName()));
                         
                         eltField.setAttribute("Label" , objField.fieldLabel());
                         eltField.setAttribute("Value" , objField.fieldValue());
                         eltReturn.addContent(eltField);
                    }
               }
          }
          return eltReturn;
     }
     
     public HashtableParams getFieldsValues(Long sNodeID, ESPRF prfURI, TableDesc tdesc) throws Exception
     {
          DBUtil hdsdb = null;
          DBUtil sysdb = null;
          hdsNode node = null;
          HashtableParams hsParam = new HashtableParams();
          try
          {
               String prfCode = prfURI.getPart(4);
               hdsdb = new DBUtil(hdsTools.getHDSService().getHdsDBName());
               sysdb = new DBUtil();
               node = new hdsNode(sNodeID.longValue() , sysdb , hdsdb , CurrentESSession.getUserCode());
               
               String path = node.getIDPathFromRoot();
               if (path.equalsIgnoreCase(""))
               {
                    path = path + node.SystAttr().NodeID();
               }
               else
               {
                    path = path + "/" + node.SystAttr().NodeID();
               }
               String[] aFolders = path.split("/");
               
               Hashtable<String, Vector<DBUtil.Field>> htPrfFields = hdsTools.getHDSService().getPrfFields();
               
               Set<String> set = htPrfFields.keySet();
               Iterator<String> it = set.iterator();
               for (int i = 0; i < set.size(); i++)
               {
                    String key = (String) it.next();
                    if (key.equalsIgnoreCase(prfCode))
                    {
                         Vector<DBUtil.Field> vFields = (Vector) htPrfFields.get(key);
                         for (DBUtil.Field field : vFields)
                         {
                              String fieldName = field.getName();
                              Vector<String> vValuesPositions = (Vector) field.getValue();
                              String expression = "";
                              String sep;
                              if (tdesc.isMulti(fieldName))
                              {
                                   sep = tdesc.getSeparator(fieldName);
                                   for (String position : vValuesPositions)
                                   {
                                        if (expression.length() > 0)
                                        {
                                             expression = expression.concat(sep);
                                        }
                                        expression = expression.concat(position);
                                   }
                              }
                              else
                              {
                                   expression = (String) vValuesPositions.firstElement();
                              }
                              expression = processPositions(expression , aFolders , fieldName , tdesc);
                              hsParam.put(fieldName , expression);
                         }
                    }
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.close(hdsdb);
               DBUtil.close(sysdb);
               hdsNode.closeNodeCnx(node);
          }
          return hsParam;
     }
     
     private String processPositions(String expression, String[] foldersPath, String fieldName, TableDesc tdesc) throws Exception
     {
          int idxCurrent = 0;
          int idxB;
          int idxE;
          while (((idxB = expression.indexOf("${" , idxCurrent)) != -1) && ((idxE = expression.indexOf("}" , idxB)) != -1))
          {
               String sPosition = expression.substring(idxB + 2 , idxE);
               if (MiscTool.isInteger(sPosition))
               {
                    int position = Integer.valueOf(sPosition).intValue();
                    if (foldersPath.length >= position)
                    {
                         expression = processGetValue(expression , foldersPath , fieldName , tdesc , Integer.valueOf(position) , Integer.valueOf(0));
                    }
                    else
                    {
                         expression = "";
                         clsStaticData.tra.error("Position does not exists, wrong configuration");
                    }
               }
               else if (sPosition.matches("[0-9][-][0-9]"))
               {
                    int dashIndex = sPosition.indexOf("-");
                    
                    String sfolderPosition = sPosition.substring(0 , dashIndex);
                    String uriSelection = sPosition.substring(dashIndex + 1 , 3);
                    if ((MiscTool.isInteger(sfolderPosition)) && (MiscTool.isInteger(uriSelection)))
                    {
                         int position = Integer.valueOf(sfolderPosition).intValue();
                         Integer uriPosition = Integer.valueOf(uriSelection);
                         expression = processGetValue(expression , foldersPath , fieldName , tdesc , Integer.valueOf(position) , uriPosition);
                    }
               }
               if ((tdesc.isMulti(fieldName)) && (expression.equalsIgnoreCase(tdesc.getSeparator(fieldName))))
               {
                    expression = "";
               }
          }
          return expression;
     }
     
     private String processGetValue(String expression, String[] foldersPath, String fieldName, TableDesc tdesc, Integer position, Integer uriPosition)
               throws Exception
     {
          DBUtil hdsdb = null;
          DBUtil sysdb = null;
          ResultSet rs = null;
          String value = "";
          try
          {
               if ((position.intValue() <= 0) && (position.intValue() > foldersPath.length))
               {
                    throw new Exception("Error in configuration: position " + position + " not valid.");
               }
               String folderID = foldersPath[(position.intValue() - 1)];
               hdsdb = new DBUtil(hdsTools.getHDSService().getHdsDBName());
               sysdb = new DBUtil();
               hdsNode folder = new hdsNode(Long.valueOf(folderID).longValue() , sysdb , hdsdb , CurrentESSession.getUserCode());
               
               ESAFolders fls = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
               ESAFolders.node n = fls.getNode(folder.SystAttr().NodeID() , -1L , 1L);
               String folderLabel = n.getLabel();
               
               String sControl = tdesc.getFieldProp(fieldName , "control");
               if (sControl.startsWith("link"))
               {
                    ControlGeneric linkControl = tdesc.getControlEquals(fieldName , new String[] {
                              "link" });
                    String linkDB = linkControl.getParameter("DBName");
                    String linkTable = linkControl.getParameter("TableName");
                    
                    String sRecXml = folder.SystAttr().ValueCode();
                    if (sRecXml != null)
                    {
                         Vector<ESDB> vURI = processRecordsXml(sRecXml);
                         if (uriPosition != null)
                         {
                              if ((uriPosition.intValue() >= 0) && (uriPosition.intValue() < vURI.size()))
                              {
                                   ESDB uri = (ESDB) vURI.get(uriPosition.intValue());
                                   String sValueDBName = uri.getPart(3);
                                   String sValueTableName = uri.getPart(4);
                                   if ((linkDB.equalsIgnoreCase(sValueDBName)) && (linkTable.equalsIgnoreCase(sValueTableName)))
                                   {
                                        value = uri.getPart(5);
                                   }
                                   else
                                   {
                                        for (int i = 0; i < vURI.size(); i++)
                                        {
                                             ESDB currentURI = (ESDB) vURI.get(i);
                                             String sDBName = currentURI.getPart(3);
                                             String sTableName = currentURI.getPart(4);
                                             if ((linkDB.equalsIgnoreCase(sDBName)) && (linkTable.equalsIgnoreCase(sTableName)))
                                             {
                                                  value = currentURI.getPart(5);
                                                  
                                                  break;
                                             }
                                        }
                                   }
                              }
                              else
                              {
                                   throw new Exception("Error in configuration: position " + uriPosition + " not valid.");
                              }
                         }
                    }
                    else if (linkControl != null)
                    {
                         String srcFields = linkControl.getParameter("SrcFields");
                         
                         String[] aFields = srcFields.split(",");
                         
                         TableDesc td = new TableDesc(linkDB , linkTable);
                         String ukField = td.getUKField();
                         
                         hdsdb = new DBUtil(hdsTools.getHDSService().getHdsDBName());
                         Vector<DBUtil.Field> vFields = new Vector();
                         Vector<DBUtil.Field> vFieldsWhere = new Vector();
                         for (int j = 0; j < aFields.length; j++)
                         {
                              vFields.add(new DBUtil.Field(aFields[j]));
                              vFieldsWhere.add(new DBUtil.Field(aFields[j] , folderLabel));
                         }
                         vFields.add(new DBUtil.Field(ukField));
                         
                         rs = hdsdb.execQueryPrepareStatement(linkTable , vFields , vFieldsWhere);
                         if ((rs != null) && (rs.next()))
                         {
                              value = hdsdb.getFieldValue(rs , ukField);
                         }
                    }
               }
               else
               {
                    value = folderLabel;
               }
               expression = expression.replace("${" + position + "}" , value);
          }
          catch (Exception e)
          {
               expression = expression.replace("${" + position + "}" , "");
               clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {
               DBUtil.closeRS(rs);
               DBUtil.close(sysdb);
               DBUtil.close(hdsdb);
          }
          return expression;
     }
     
     private Vector<ESDB> processRecordsXml(String sRecXml) throws Exception
     {
          Element eltRecords = null;
          Vector<ESDB> vUris = new Vector();
          clsJDOM cls = new clsJDOM(sRecXml);
          eltRecords = cls.getRootElement();
          Iterator<Element> itRecord = eltRecords.getChildren("Record").iterator();
          vUris = new Vector();
          if (itRecord != null)
          {
               while (itRecord.hasNext())
               {
                    Element eltRecord = (Element) itRecord.next();
                    String esdbUri = eltRecord.getText();
                    ESURI uri = URISolver.resolve(esdbUri);
                    if ((uri instanceof ESDB))
                    {
                         vUris.add((ESDB) uri);
                    }
                    else
                    {
                         throw new Exception("uri is not an instance of ESDB");
                    }
               }
          }
          else
          {
          throw new Exception("Record tag was not found");
          }
          return vUris;
     }
     
     
     
     
     private Hashtable<String, Object> callTriggersAfter(String DBName,String tableName, String uniqueKey , boolean bInsert , prfProfileAPI profile ,Object[] updateFields) {
          TriggerDispatcher triggerManagerAfter;

          if (bInsert) {
               triggerManagerAfter = new TriggerDispatcher(DBName,tableName,uniqueKey, profile);
               triggerManagerAfter.setInsert((Field[])updateFields);
          }
          else {
               triggerManagerAfter = new TriggerDispatcher(DBName,tableName,uniqueKey, profile);
              triggerManagerAfter.setUpdate((Field[])updateFields);
          }
          triggerManagerAfter.setSync(true);
          triggerManagerAfter.setBefore(false);
          triggerManagerAfter.run();
          DBUtil.Field[] flds = triggerManagerAfter.getFields();

          return MiscTool.dBUtilFieldArrayToHashtableObject( flds);
      }
     
     public Element getLevelNodePage(long lNodeIdArg, long lFirstArg, long lCountArg, boolean bNode, boolean bObjs, int iModePg, DMSModifyFcts modify)
     {
          return (Element) getLevelsNode(true , lNodeIdArg , 1 , 0 , lFirstArg , lCountArg , bNode , bObjs , iModePg, modify);
     }
     
     public Tree getLvlNodePage(long lNodeIdArg, long lFirstArg, long lCountArg, boolean bNode, boolean bObjs, int iModePg, DMSModifyFcts modify)
     {
          return (Tree) getLevelsNode(false , lNodeIdArg , 1 , 0 , lFirstArg , lCountArg , bNode , bObjs , iModePg, modify);
     }
     
     public Element getLevelsNode(long lNodeIdArg, int iDeepLevelArg, int iCaseArg, Vector<DBUtil.Field> vFieldsWhere, DMSModifyFcts modify)
     {
          return (Element) getLevelsNode(true , lNodeIdArg , iDeepLevelArg , iCaseArg , 0L , -1L , true , this.bGetObjectMode , 0 , vFieldsWhere, modify);
     }
     
     public Element getLevelsNode(long lNodeIdArg, int iDeepLevelArg, int iCaseArg, DMSModifyFcts modify)
     {
          return (Element) getLevelsNode(true , lNodeIdArg , iDeepLevelArg , iCaseArg , 0L , -1L , true , this.bGetObjectMode , 0, modify);
     }
     
     private Object getLevelsNode(boolean bDOMMode, long lNodeIdArg, int iDeepLevelArg, int iCaseArg, long lFirstArg, long lCountArg, boolean bNode,
               boolean bObjs, int iModePg, Vector<DBUtil.Field> vFieldsWhere , DMSModifyFcts modify)
     {
          hdsNode node = null;
          
          long lBegin = System.currentTimeMillis();
          
          Element eltReturn = null;
          Tree treeReturn = null;
          DBUtil dbHds = null;
          DBUtil dbSys = null;
          try
          {
        	  if(modify == null)
        	  {
                  dbHds = new DBUtil(this.sHdsDBName);
                  dbSys = new DBUtil(clsStaticData.dPortalDBName);        		  
        	  }
        	  else
        	  {
                  dbHds = modify.getFromDBUtilPool(this.sHdsDBName);
                  dbSys = modify.getFromDBUtilPool(clsStaticData.dPortalDBName);        		  
        	  }

               node = new hdsNode(lNodeIdArg , dbSys , dbHds , this.sUserCode , getClauseRight(vFieldsWhere));
               if ((node._bIsLoad) && (node.Rights().Read()) && (nodeFilter(node.SystAttr())))
               {
                    StructSeek seekRetTotal = new StructSeek();
                    if (bDOMMode)
                    {
                         eltReturn = addDOMElementNode(node.SystAttr() , false , 0);
                         nodeRights2XML(eltReturn , node.Rights());
                    }
                    else
                    {
                         treeReturn = new Tree(node.get());
                    }
                    long lFirst = lFirstArg;
                    long lCount = lCountArg;
                    seekRetTotal.lCount = 0L;
                    seekRetTotal.lDispChildren = 0L;
                    seekRetTotal.lReadChildren = 0L;
                    seekRetTotal.bLast = true;
                    if (bNode)
                    {
                         StructSeek seekRet1 = getNodesChildRec(dbHds , eltReturn , treeReturn , node.SystAttr().NodeID() , iDeepLevelArg , iCaseArg ,
                                   lFirst , lCount , vFieldsWhere);
                         
                         lFirst -= seekRet1.lCount;
                         if (lCount != -1L)
                         {
                              lCount -= seekRet1.lDispChildren;
                         }
                         if (lFirst < 0L)
                         {
                              lFirst = 0L;
                         }
                         seekRetTotal.lCount += seekRet1.lCount;
                         seekRetTotal.lDispChildren += seekRet1.lDispChildren;
                         seekRetTotal.lReadChildren += seekRet1.lReadChildren;
                         if (!seekRet1.bLast)
                         {
                              seekRetTotal.bLast = false;
                         }
                         if ((this.bNodeLstMode) && (bDOMMode))
                         {
                              StructSeek seekRet2 = getSharedNodesChildren(eltReturn , node.SystAttr().NodeID() , lFirst , lCount , vFieldsWhere);
                              
                              lFirst -= seekRet2.lCount;
                              if (lCount != -1L)
                              {
                                   lCount -= seekRet2.lDispChildren;
                              }
                              if (lFirst < 0L)
                              {
                                   lFirst = 0L;
                              }
                              seekRetTotal.lCount += seekRet2.lCount;
                              seekRetTotal.lDispChildren += seekRet2.lDispChildren;
                              seekRetTotal.lReadChildren += seekRet2.lReadChildren;
                              if (!seekRet2.bLast)
                              {
                                   seekRetTotal.bLast = false;
                              }
                         }
                    }
                    if ((this.bGetObjectMode) && (bObjs))
                    {
                         StructSeek seekRet3 = new StructSeek();
                         Element eltRootObj = getObjectLst(treeReturn , lNodeIdArg , lFirst , lCount , seekRet3 , iModePg);
                         if (bDOMMode)
                         {
                              eltReturn.addContent(eltRootObj);
                         }
                         lFirst -= seekRet3.lCount;
                         if (lCount != -1L)
                         {
                              lCount -= seekRet3.lDispChildren;
                         }
                         if (lFirst < 0L)
                         {
                              lFirst = 0L;
                         }
                         seekRetTotal.lCount += seekRet3.lCount;
                         seekRetTotal.lDispChildren += seekRet3.lDispChildren;
                         seekRetTotal.lReadChildren += seekRet3.lReadChildren;
                         if (!seekRet3.bLast)
                         {
                              seekRetTotal.bLast = false;
                         }
                    }
                    if (bDOMMode)
                    {
                         eltReturn.setAttribute("FirstArg" , String.valueOf(lFirstArg));
                         eltReturn.setAttribute("CountArg" , String.valueOf(lCountArg));
                         
                         eltReturn.setAttribute("TotalChildren" , String.valueOf(seekRetTotal.lCount));
                         eltReturn.setAttribute("Next" , String.valueOf(seekRetTotal.lReadChildren + lFirstArg));
                         eltReturn.setAttribute("Count" , String.valueOf(seekRetTotal.lDispChildren));
                         if (seekRetTotal.bLast)
                         {
                              eltReturn.setAttribute("End" , "yes");
                         }
                         else
                         {
                              eltReturn.setAttribute("End" , "no");
                         }
                    }
                    else
                    {
                         treeReturn.setInfoPage(lFirstArg , lCountArg , seekRetTotal.lCount , seekRetTotal.lReadChildren + lFirstArg ,
                                   seekRetTotal.lDispChildren , seekRetTotal.bLast);
                    }
               }
               else if (bDOMMode)
               {
                    eltReturn = hdsTools.eltReturn(-3 , null);
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage() , e);
               if (bDOMMode)
               {
                    eltReturn = hdsTools.eltReturn(-1 , null);
               }
          }
          finally
          {
               hdsNode.closeNodeCnx(node);
               if(modify == null)
               {
                   DBUtil.close(dbHds);
                   DBUtil.close(dbSys);            	   
               }

          }
          Object objReturn;
          if (bDOMMode)
          {
               objReturn = eltReturn;
          }
          else
          {
               objReturn = treeReturn;
          }
          long lEnd = System.currentTimeMillis();
          bamTools.logActionSrv("GETTREENODE" , "hds" , "" , String.valueOf(lNodeIdArg) , "" , "" , null , null , lEnd - lBegin , "1" , null);
          return objReturn;
     }
     
     private Object getLevelsNode(boolean bDOMMode, long lNodeIdArg, int iDeepLevelArg, int iCaseArg, long lFirstArg, long lCountArg, boolean bNode,
             boolean bObjs, int iModePg, DMSModifyFcts modify)
   {
        return getLevelsNode(bDOMMode , lNodeIdArg , iDeepLevelArg , iCaseArg , lFirstArg , lCountArg , bNode , bObjs , iModePg , new Vector(), modify);
   }
     
}



















