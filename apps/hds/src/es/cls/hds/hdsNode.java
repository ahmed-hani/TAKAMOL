package es.cls.hds;

import es.cls.bam.bamTools;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.db.LockManager;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESException;
import es.cls.dms.baseclass.DMSCabinetProp;
import es.cls.dms.baseclass.DMSFolderObjects;
import es.cls.dms.dbo.DefaultFolderCTDbObject;
import es.cls.dms.service.DMSService;
import es.cls.sis.IncIndexManager;
import es.cls.uri.driver.HDS;
import esnet.cls.sync.log.HDSEventLogger;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.Vector;




public class hdsNode
{
  public static final long EmptyNodeId = -9L;
  private boolean bCloseCnx;
  private DBUtil _dbHds;
  private DBUtil _dbSys;
  protected hdsNodeRight _hdsNodeRight;
  protected LockManager _lckmng;
  protected hdsParams _hdsParamsObj;
  private structNode _node;
  protected String _sUserCode;
  private boolean _bRightUnion;
  private boolean _bDefaultRight;
  public boolean _bIsLoad;
  private long _rootID;
  private String _sNodeClauseRight;
  
  public static final class skeletonValues
  {
    protected static final long _lCstDefault = 0L;
    protected static final long _lCstNormalNode = 1L;
    protected static final long _lCstReferenceNode = 2L;
    protected static final long _lCstAutonomousNode = 3L;
    protected static final long _lCstShiftValue = 100L;
    
    public static final String getDefaultNode() { return String.valueOf(0L); }


    
    public static final String getNormalNode() { return String.valueOf(1L); }


    
    public static final String getReferenceNode() { return String.valueOf(2L); }


    
    public static final String getAutonomousNode() { return String.valueOf(3L); }


    
    public static final String getSkelVal(boolean bNodeRef) { return String.valueOf(bNodeRef ? 2L : 1L); }


    
    public static final String getDuplicFromRef(long lNodeId) { return "[" + lNodeId + "]"; }


    
    public static final String getDuplicFromNormal(long lNodeId) { return "(" + lNodeId + ")"; }


    
    public static final boolean isRef(String sSkelVal) { return sSkelVal.equals(getReferenceNode()); }
  }































  
  public static class nodeSystAttr
  {
    private long _lNodeID = -1L;
    private long _lNodeRefID = -9L;
    private long _lFatherID = -1L;
    private String _sName = null;
    private long _lDfltAssocType = -1L;
    private long _lNodeType = -1L;
    private String _sDataURI = null;
    private String _sSkeleton = null;
    private String _sTemplate = null;
    private String _sValueCode = null;


    
    public long NodeID() { return this._lNodeID; }


    
    public long NodeRefID() { return this._lNodeRefID; }


    
    public long FatherID() { return this._lFatherID; }


    
    public String Name() { return this._sName; }


    
    public long DfltAssocType() { return this._lDfltAssocType; }


    
    public long NodeType() { return this._lNodeType; }


    
    public String DataURI() { return this._sDataURI; }


    
    public String Skeleton() { return this._sSkeleton; }


    
    public String Template() { return this._sTemplate; }

    
    public String ValueCode() { return this._sValueCode; }

    
    public boolean isRef() { return this._sSkeleton.equals(hdsNode.skeletonValues.getReferenceNode()); }

































    
    public void setAttr(long lNodeID, long lFatherID, String sName, long lDfltAssocType, long lNodeType, String sDataURI, String sSkeleton, String sTemplate, String sValueCode) { setAttr(lNodeID, -9L, lFatherID, sName, lDfltAssocType, lNodeType, sDataURI, sSkeleton, sTemplate, sValueCode); }






































    
    public void setAttr(long lNodeID, long lFatherID, String sName, long lDfltAssocType, long lNodeType, String sDataURI, String sSkeleton, String sTemplate) { setAttr(lNodeID, -9L, lFatherID, sName, lDfltAssocType, lNodeType, sDataURI, sSkeleton, sTemplate, null); }













































    
    public void setAttr(long lNodeID, long lNodeRefID, long lFatherID, String sName, long lDfltAssocType, long lNodeType, String sDataURI, String sSkeleton, String sTemplate, String sValueCode) {
      this._lNodeID = lNodeID;
      this._lNodeRefID = lNodeRefID;
      this._lFatherID = lFatherID;
      this._lDfltAssocType = lDfltAssocType;
      this._lNodeType = lNodeType;
      if (sName == null) {
        this._sName = "";
      } else {
        
        this._sName = sName;
      } 
      if (sDataURI == null) {
        this._sDataURI = "";
      } else {
        
        this._sDataURI = sDataURI;
      } 
      if (sSkeleton == null) {
        this._sSkeleton = "";
      } else {
        
        this._sSkeleton = sSkeleton;
      } 
      if (sTemplate == null) {
        this._sTemplate = "";
      } else {
        
        this._sTemplate = sTemplate;
      } 
      if (sValueCode == null) {
        sValueCode = "";
      } else {
        
        this._sValueCode = sValueCode;
      } 
    }
  }




  
  public static class nodeRights
  {
    private boolean _bRead = false;



    
    private boolean _bWrite = false;


    
    private boolean _bLkNode = false;


    
    private boolean _bLkObject = false;


    
    private boolean _bMove = false;


    
    private boolean _bCopy = false;


    
    private boolean _bDelete = false;


    
    private boolean _bMngRights = false;



    
    public boolean Read() { return this._bRead; }


    
    public boolean Write() { return this._bWrite; }


    
    public boolean LkNode() { return this._bLkNode; }


    
    public boolean LkObject() { return this._bLkObject; }


    
    public boolean Move() { return this._bMove; }


    
    public boolean Copy() { return this._bCopy; }


    
    public boolean Delete() { return this._bDelete; }


    
    public boolean MngRights() { return this._bMngRights; }


    
    public String read() { return this._bRead ? "yes" : "no"; }


    
    public String write() { return this._bWrite ? "yes" : "no"; }


    
    public String lkNode() { return this._bLkNode ? "yes" : "no"; }


    
    public String lkObject() { return this._bLkObject ? "yes" : "no"; }


    
    public String move() { return this._bMove ? "yes" : "no"; }


    
    public String copy() { return this._bCopy ? "yes" : "no"; }


    
    public String delete() { return this._bDelete ? "yes" : "no"; }


    
    public String mngRights() { return this._bMngRights ? "yes" : "no"; }


    
    public int readBit() { return this._bRead ? 1 : 0; }


    
    public int writeBit() { return this._bWrite ? 1 : 0; }


    
    public int lkNodeBit() { return this._bLkNode ? 1 : 0; }


    
    public int lkObjectBit() { return this._bLkObject ? 1 : 0; }


    
    public int moveBit() { return this._bMove ? 1 : 0; }


    
    public int copyBit() { return this._bCopy ? 1 : 0; }


    
    public int deleteBit() { return this._bDelete ? 1 : 0; }


    
    public int mngRightsBit() { return this._bMngRights ? 1 : 0; }


    
    public void LkNode(boolean b) { this._bLkNode = b; }






































    
    public void setRights(boolean bRead, boolean bWrite, boolean bLkNode, boolean bLkObject, boolean bMove, boolean bCopy, boolean bDelete, boolean bMngRights, boolean bIsAdmin, boolean bIsReadOnlyAccessMode, boolean bIsRootNode) {
      this._bRead = bRead;
      this._bWrite = bWrite;
      this._bLkNode = bLkNode;
      this._bLkObject = bLkObject;
      this._bMove = bMove;
      this._bCopy = bCopy;
      this._bDelete = bDelete;
      this._bMngRights = bMngRights;
      if (bIsAdmin) {
        this._bRead = true;
        this._bDelete = true;
        this._bMngRights = true;
      } 
      if (bIsRootNode) {
        this._bRead = true;
        this._bWrite = false;
        this._bLkObject = false;
        this._bMove = false;
        this._bCopy = false;
        this._bDelete = false;
      } 
      if (bIsReadOnlyAccessMode) {
        this._bWrite = false;
        this._bLkNode = false;
        this._bLkObject = false;
        this._bMove = false;
        this._bCopy = false;
        this._bDelete = false;
        this._bMngRights = false;
      } 
    }





















    
    public static boolean ReadValue(long lRead, boolean bRightUnion, long lCount, boolean bIsAdmin, boolean bIsRoot) {
      boolean bReturn;
	if (bRightUnion) {
        bReturn = (lRead > 0L);
      } else {
        
        bReturn = (lRead == lCount);
      } 
        bReturn = ReadValue(bReturn, bIsAdmin, bIsRoot);
      return bReturn;
    }












    
    public static boolean ReadValue(boolean bRead, boolean bIsAdmin, boolean bIsRoot) {
      boolean bReturn = bRead;
      if (bIsAdmin || bIsRoot) {
        bReturn = true;
      }
      return bReturn;
    }











































    
    public void setRights(long lRead, long lWrite, long lLkNode, long lLkObject, long lMove, long lCopy, long lDelete, long lMngRights, boolean bRightUnion, long lCountDkey, boolean bIsAdmin, boolean bIsReadOnlyAccessMode, boolean bIsRootNode) {
      boolean bMngRights, bDelete, bCopy, bMove, bLkObject, bLkNode, bWrite, bRead;
      if (bRightUnion) {
        bRead = (lRead > 0L);
        bWrite = (lWrite > 0L);
        bLkNode = (lLkNode > 0L);
        bLkObject = (lLkObject > 0L);
        bMove = (lMove > 0L);
        bCopy = (lCopy > 0L);
        bDelete = (lDelete > 0L);
        bMngRights = (lMngRights > 0L);
      } else {
        
        bRead = (lRead == lCountDkey);
        bWrite = (lWrite == lCountDkey);
        bLkNode = (lLkNode == lCountDkey);
        bLkObject = (lLkObject == lCountDkey);
        bMove = (lMove == lCountDkey);
        bCopy = (lCopy == lCountDkey);
        bDelete = (lDelete == lCountDkey);
        bMngRights = (lMngRights == lCountDkey);
      } 
      setRights(bRead, bWrite, bLkNode, bLkObject, bMove, bCopy, bDelete, bMngRights, bIsAdmin, bIsReadOnlyAccessMode, bIsRootNode);
    }
  }







  
  public static class structNode
  {
    protected hdsNode.nodeSystAttr _sysattr;





    
    protected hdsNode.nodeRights _rights;






    
    public structNode() {
      this._sysattr = new hdsNode.nodeSystAttr();
      this._rights = new hdsNode.nodeRights();
    }
    
    public structNode(hdsNode.nodeSystAttr sysattr, hdsNode.nodeRights rights) {
      this._sysattr = sysattr;
      this._rights = rights;
    }

    
    public hdsNode.nodeSystAttr getAttr() { return this._sysattr; }
  }















































  
  public hdsNode(long lNodeIdArg, DBUtil dbSys, DBUtil dbHds, String sUserCode) throws ESException {
    this._sNodeClauseRight = null;
    this.bCloseCnx = false;
    if (dbHds == null) {
      throw new ESException("ErrorConnexion", (Object[])new String[] { "HDS DBConnection" });
    }
    
    init(lNodeIdArg, dbSys, dbHds, sUserCode);
  }

















  
  public hdsNode(long lNodeIdArg, DBUtil dbSys, DBUtil dbHds, String sUserCode, String sRightWhere) throws ESException {
    this._sNodeClauseRight = sRightWhere;
    this.bCloseCnx = false;
    if (dbHds == null) {
      throw new ESException("ErrorConnexion", (Object[])new String[] { "HDS DBConnection" });
    }
    
    init(lNodeIdArg, dbSys, dbHds, sUserCode);
  }















  
  public hdsNode(long lNodeIdArg, String sDbHdsName, String sUserCode, String sRightWhere) throws ESException {
    this._sNodeClauseRight = sRightWhere;
    
    this.bCloseCnx = true;
    DBUtil dbHdsTmp = null;
    DBUtil dbSysTmp =null  ;
	try {
      dbHdsTmp = new DBUtil(sDbHdsName);
      dbSysTmp =   new DBUtil(clsStaticData.dPortalDBName);
    }
    catch (Exception e) {
      e.printStackTrace();
      throw new ESException("ErrorConnexion", (Object[])new String[] { sDbHdsName });
    } 
    
    init(lNodeIdArg, dbSysTmp, dbHdsTmp, sUserCode);
  }


  
  public DBUtil getHdsCnx() { return this._dbHds; }



  
  public DBUtil getSysCnx() { return this._dbSys; }








  
  private void rsClose(ResultSet rsArg) { DBUtil.closeRS(rsArg); }







  
  public structNode get() { return this._node; }







  
  public nodeSystAttr SystAttr() { return this._node._sysattr; }







  
  public nodeRights Rights() { return this._node._rights; }













  
  protected void init(long lNodeIdArg, DBUtil dbSysArg, DBUtil dbHdsArg, String sUserCode) {
    this._dbHds = dbHdsArg;
    this._dbSys = dbSysArg;
    
    this._sUserCode = sUserCode;
    
    this._bIsLoad = false;
    this._rootID = -1L;
    
    this._node = new structNode();
    
    this._lckmng = LockManager.getInstance();
    this._hdsParamsObj = new hdsParams(this._dbHds.getDBName());
    this._bRightUnion = this._hdsParamsObj.getIncRight();
    this._bDefaultRight = this._hdsParamsObj.getDefaultRight(this._sUserCode);
    this._hdsNodeRight = new hdsNodeRight(this._dbHds, this._hdsParamsObj);
    
    if (this._sUserCode != null) {
      initNode(lNodeIdArg, true);
    }
    else {      
      this._sUserCode = CurrentESSession.getUserCode();
      this._bDefaultRight = true;
      initNode(lNodeIdArg, false);
    } 
  }





  
  private long getRootId() {
    if (this._rootID == -1L) {
      this._rootID = hdsTools.getRootId(this._dbHds.getDBName());
    }
    return this._rootID;
  }

  
  private String getNodeClauseRight(List<DBUtil.Field> fieldsWhere) {
    this._sNodeClauseRight = hdsTools.getNodeClauseRight(this._sUserCode, fieldsWhere);
    
    return this._sNodeClauseRight;
  }












  
  protected void initNode(long lNodeIdArg, boolean bWithClauseRight) {
    ResultSet rs = null;
    
    long lBegin = System.currentTimeMillis();
    try {
      List<DBUtil.Field> fieldsWhere = new Vector<>();
      String nodeName = "NAME";
      if(CurrentESSession.getPreferedUserLanguage() != null && "AR".equalsIgnoreCase(CurrentESSession.getPreferedUserLanguage()))
    	  nodeName = "NAME_AR";
      
      String sSql = "SELECT COUNT(HDSNODE.DKEY), HDSNODE.FATHER_ID, HDSNODE."+nodeName+", HDSNODE.DFLTASSOCTYPE, HDSNODE.NODE_TYPE, HDSNODE.DATA_URI, HDSNODE.SKELETON, HDSNODE.TEMPLATE, HDSNODE.VALUECODE";
      if (this._hdsParamsObj.getRightNodeRef()) {
        sSql = sSql + ", HDSNODE.NODEREFID";
      }
      if (bWithClauseRight) {
        sSql = sSql + ", SUM(HDSNODERIGHT.HNR_RIGHT0), SUM(HDSNODERIGHT.HNR_RIGHT1), SUM(HDSNODERIGHT.HNR_RIGHT2), SUM(HDSNODERIGHT.HNR_RIGHT3), SUM(HDSNODERIGHT.HNR_RIGHT4), SUM(HDSNODERIGHT.HNR_RIGHT5), SUM(HDSNODERIGHT.HNR_RIGHT6), SUM(HDSNODERIGHT.HNR_RIGHT7), SUM(HDSNODERIGHT.HNR_RIGHT8), SUM(HDSNODERIGHT.HNR_RIGHT9)";
      }
      sSql = sSql + " FROM HDSNODE";
      if (bWithClauseRight) {
        sSql = sSql + ", HDSNODERIGHT";
      }
      
      sSql = sSql + " WHERE HDSNODE.DKEY=?";
      fieldsWhere.add(new DBUtil.Field("HDSNODE.DKEY", Long.valueOf(lNodeIdArg), 2));
      
      if (bWithClauseRight) {
        sSql = sSql + " AND ((HDSNODERIGHT.HNR_NODEID = HDSNODE.DKEY)";
        if (this._hdsParamsObj.getRightNodeRef()) {
          sSql = sSql + " OR (HDSNODERIGHT.HNR_NODEID = HDSNODE.NODEREFID)";
        }
        sSql = sSql + ")";
        sSql = sSql + getNodeClauseRight(fieldsWhere);
      } 
      sSql = sSql + " GROUP BY HDSNODE.DKEY, HDSNODE.FATHER_ID, HDSNODE."+nodeName+", HDSNODE.DFLTASSOCTYPE, HDSNODE.NODE_TYPE, HDSNODE.DATA_URI, HDSNODE.SKELETON, HDSNODE.TEMPLATE, HDSNODE.VALUECODE";
      if (this._hdsParamsObj.getRightNodeRef()) {
        sSql = sSql + ", HDSNODE.NODEREFID";
      }
      clsStaticData.tra.debug("initNode query : " + sSql);
      rs = this._dbHds.execQueryPrepareStatement("HDSNODE", sSql, fieldsWhere);
      if (rs != null && rs.next()) {


        
        int iBegRights = 10;
        if (this._hdsParamsObj.getRightNodeRef()) {
          iBegRights = 11;
        }
        long lCountDkey = rs.getLong(1);
        if (lCountDkey > 0L) {
          this._bIsLoad = true;
          long lNodeID = lNodeIdArg;
          long lFatherID = rs.getLong("FATHER_ID");
          String sName = rs.getString(nodeName);
          long lDfltAssocType = rs.getLong("DFLTASSOCTYPE");
          long lNodeType = rs.getLong("NODE_TYPE");
          String sDataURI = rs.getString("DATA_URI");
          String sSkeleton = rs.getString("SKELETON");
          String sTemplate = rs.getString("TEMPLATE");
          String sValueCode = rs.getString("VALUECODE");
          
          if (this._hdsParamsObj.getRightNodeRef()) {
            long lNodeRefID = rs.getLong("NODEREFID");
            this._node._sysattr.setAttr(lNodeID, lNodeRefID, lFatherID, sName, lDfltAssocType, lNodeType, sDataURI, sSkeleton, sTemplate, sValueCode);



          
          }
          else {




            
            this._node._sysattr.setAttr(lNodeID, lFatherID, sName, lDfltAssocType, lNodeType, sDataURI, sSkeleton, sTemplate, sValueCode);
          } 







          
          if (bWithClauseRight) {
            this._node._rights.setRights(rs.getLong(iBegRights), rs.getLong(iBegRights + 1), rs.getLong(iBegRights + 2), rs.getLong(iBegRights + 3), rs.getLong(iBegRights + 4), rs.getLong(iBegRights + 5), rs.getLong(iBegRights + 6), rs.getLong(iBegRights + 7), this._bRightUnion, lCountDkey, hdsTools.isHdsAdmin(this._sUserCode, this._hdsParamsObj), clsStaticData.isReadOnlyAccessMode(this._sUserCode), (this._node._sysattr._lNodeID == getRootId()));





          
          }
          else {





            
            this._node._rights.setRights(this._bDefaultRight, this._bDefaultRight, this._bDefaultRight, this._bDefaultRight, this._bDefaultRight, this._bDefaultRight, this._bDefaultRight, this._bDefaultRight, hdsTools.isHdsAdmin(this._sUserCode, this._hdsParamsObj), clsStaticData.isReadOnlyAccessMode(this._sUserCode), (this._node._sysattr._lNodeID == getRootId()));
          } 









          
          if (this._node._rights._bRead) {
            long lEnd = System.currentTimeMillis();
            bamTools.logActionSrv("GETNODE", "hds", "", String.valueOf(this._node._sysattr._lNodeID), this._node._sysattr._sName, "", null, null, lEnd - lBegin, "1", null);




          
          }





        
        }
        else if ((this._bDefaultRight || hdsTools.isHdsAdmin(this._sUserCode, this._hdsParamsObj) || lNodeIdArg == getRootId()) && bWithClauseRight) {
          initNode(lNodeIdArg, false);
        
        }
      
      }
      else if ((this._bDefaultRight || hdsTools.isHdsAdmin(this._sUserCode, this._hdsParamsObj) || lNodeIdArg == getRootId()) && bWithClauseRight) {
        initNode(lNodeIdArg, false);
      }
    
    }
    catch (Exception e) {
      e.printStackTrace();
    } finally {
      
      rsClose(rs);
    } 
  }




  
  public void close() {
    if (this.bCloseCnx) {
      DBUtil.close(this._dbHds);
      DBUtil.close(this._dbSys);
    } 
  }






  
  public static final void closeNodeCnx(hdsNode objNode) {
    if (objNode != null) {
      objNode.close();
    }
    objNode = null;
  }





  
  protected void finalize() throws Throwable {
    try {
      close();
    } finally {
      
      super.finalize();
    } 
  }








  
  private boolean setAutoCommit(boolean bAutoCommit) {
    boolean bReturn = true;
    try {
      bReturn = this._dbHds.getAutoCommit();
      this._dbHds.setAutoCommit(bAutoCommit);
    }
    catch (Exception e) {
      e.printStackTrace();
    } 
    return bReturn;
  }






  
  private void commit(boolean bCommit) {
    try {
      if (bCommit) {
        this._dbHds.commit();
      } else {
        
        this._dbHds.rollback();
      }
    
    } catch (Exception e) {
      e.printStackTrace();
    } 
  }












  
  public int setSkelNode(long lSkeletonArg) {
    long lBegin = System.currentTimeMillis();
    
    int iReturn = -1;
    if (SystAttr().Skeleton().equals(String.valueOf(lSkeletonArg))) {
      iReturn = 0;
    }
    else {
      
      boolean bBool = this._lckmng.lock(this._sUserCode, this._dbHds.getDBName(), "HDSNODE", String.valueOf(this._node._sysattr._lNodeID));


      
      if (bBool) {
        boolean bAutoCommit = setAutoCommit(true);
        if (this._node._rights._bWrite) {
          String sSqlUpd; if (lSkeletonArg == 3L && SystAttr().NodeRefID() != -9L) {
            long lNodeRefId = -1L * SystAttr().NodeRefID() - 100L;
            sSqlUpd = "UPDATE HDSNODE SET SKELETON = '" + String.valueOf(lSkeletonArg) + "'" + ", " + "NODEREFID" + " = " + String.valueOf(lNodeRefId) + " WHERE " + "DKEY" + " = " + String.valueOf(this._node._sysattr._lNodeID);
          }
          else if (SystAttr().Skeleton().equals(skeletonValues.getAutonomousNode()) && SystAttr().NodeRefID() != -9L) {
            long lNodeRefId = Math.abs(SystAttr().NodeRefID() + 100L);
            String sSkelVal = skeletonValues.getDuplicFromRef(lNodeRefId);
            sSqlUpd = "UPDATE HDSNODE SET SKELETON = '" + sSkelVal + "'" + ", " + "NODEREFID" + " = " + String.valueOf(lNodeRefId) + " WHERE " + "DKEY" + " = " + String.valueOf(this._node._sysattr._lNodeID);
          } else {
            
            sSqlUpd = "UPDATE HDSNODE SET SKELETON = '" + String.valueOf(lSkeletonArg) + "'" + " WHERE " + "DKEY" + " = " + String.valueOf(this._node._sysattr._lNodeID);
          } 
          clsStaticData.tra.debug("setSkelNode query : " + sSqlUpd);
          try {
            if (this._dbHds.execModify(sSqlUpd) > 0) {
              iReturn = 0;
              updFT();
              long lEnd = System.currentTimeMillis();
              bamTools.logActionSrv("SETSKELNODE", "hds", "", String.valueOf(this._node._sysattr._lNodeID), this._node._sysattr._sName, "", null, null, lEnd - lBegin, "1", null);




            
            }




          
          }
          catch (Exception e) {
            e.printStackTrace();
          } 
        } else {
          
          clsStaticData.tra.info("You don't have right to link node to node : " + String.valueOf(this._node._sysattr._lNodeID));
          iReturn = -3;
        } 
        
        this._lckmng.free(this._sUserCode, this._dbHds.getDBName(), "HDSNODE", String.valueOf(this._node._sysattr._lNodeID));


        
        setAutoCommit(bAutoCommit);
      } else {
        
        iReturn = -2;
        clsStaticData.tra.info("Node is Locked.");
      } 
    } 
    return iReturn;
  }
























  
  public int updateNode(String sNameArg, String sDfltAssocTypeArg, String sNodeTypeArg, String sDataURIArg, String sSkeletonArg, String sTemplateArg) { return updateNode(sNameArg, sDfltAssocTypeArg, sNodeTypeArg, sDataURIArg, sSkeletonArg, sTemplateArg, null); }




























  
  public int updateNode(String sNameArg, String sDfltAssocTypeArg, String sNodeTypeArg, String sDataURIArg, String sSkeletonArg, String sTemplateArg, String sRecXml) {
    long lBegin = System.currentTimeMillis();
    
    int iReturn = -1;
    
    boolean bBool = this._lckmng.lock(this._sUserCode, this._dbHds.getDBName(), "HDSNODE", String.valueOf(this._node._sysattr._lNodeID));


    
    if (bBool) {
      boolean bAutoCommit = setAutoCommit(true);
      if (this._node._rights._bWrite) {
        Vector<DBUtil.Field> vectFields = new Vector<>();
        if (sNameArg != null && !sNameArg.equals("")) {
          vectFields.add(new DBUtil.Field("NAME", sNameArg));
        }
        if (sDfltAssocTypeArg != null && !sDfltAssocTypeArg.equals("")) {
          vectFields.add(new DBUtil.Field("DFLTASSOCTYPE", sDfltAssocTypeArg));
        }

        
        if (sNodeTypeArg != null && !sNodeTypeArg.equals("")) {
          vectFields.add(new DBUtil.Field("NODE_TYPE", sNodeTypeArg));
        }
        if (sDataURIArg != null && !sDataURIArg.equals("")) {
          vectFields.add(new DBUtil.Field("DATA_URI", sDataURIArg));
        }
        if (sSkeletonArg != null && !sSkeletonArg.equals("")) {
          vectFields.add(new DBUtil.Field("SKELETON", sSkeletonArg));
        }
        if (sTemplateArg != null && !sTemplateArg.equals("")) {
          vectFields.add(new DBUtil.Field("TEMPLATE", sTemplateArg));
        }
        if (sRecXml != null && !sRecXml.equals("")) {
          vectFields.add(new DBUtil.Field("VALUECODE", sRecXml));
        }
        String sSqlUpd = "DKEY = " + String.valueOf(this._node._sysattr._lNodeID);
        try {
          this._dbHds.execUpdatePrepareStatement("HDSNODE", vectFields, sSqlUpd);

          
          iReturn = 0;
          updFT();
          HDS folderURI = new HDS(this._dbHds.getDBName(), true, this._node._sysattr._lNodeID);
          HDSEventLogger.getInstance().logModifyFolder(folderURI);
          long lEnd = System.currentTimeMillis();
          bamTools.logActionSrv("MODIFYNODE", "hds", "", String.valueOf(this._node._sysattr._lNodeID), this._node._sysattr._sName, "", null, null, lEnd - lBegin, "1", null);









        
        }
        catch (Exception e) {
          e.printStackTrace();
        } 
      } else {
        
        clsStaticData.tra.info("You don't have right to link node to node : " + String.valueOf(this._node._sysattr._lNodeID));
        iReturn = -3;
      } 
      
      this._lckmng.free(this._sUserCode, this._dbHds.getDBName(), "HDSNODE", String.valueOf(this._node._sysattr._lNodeID));


      
      setAutoCommit(bAutoCommit);
    } else {
      
      iReturn = -2;
      clsStaticData.tra.info("Node is Locked.");
    } 
    return iReturn;
  }

  public int updateNodeNameAr(String sNameArg) {
	    long lBegin = System.currentTimeMillis();
	    int iReturn = -1;
	    boolean bBool = this._lckmng.lock(this._sUserCode, this._dbHds.getDBName(), "HDSNODE", String.valueOf(this._node._sysattr._lNodeID));
	    
	    if (bBool) {
	      boolean bAutoCommit = setAutoCommit(true);
	      if (this._node._rights._bWrite) {
	        Vector<DBUtil.Field> vectFields = new Vector<>();
	        if (sNameArg != null && !sNameArg.equals("")) {
	          vectFields.add(new DBUtil.Field("NAME_AR", sNameArg));
	        }
	        String sSqlUpd = "DKEY = " + String.valueOf(this._node._sysattr._lNodeID);
	        try {
	          this._dbHds.execUpdatePrepareStatement("HDSNODE", vectFields, sSqlUpd);
	          
	          iReturn = 0;
	          updFT();
	          HDS folderURI = new HDS(this._dbHds.getDBName(), true, this._node._sysattr._lNodeID);
	          HDSEventLogger.getInstance().logModifyFolder(folderURI);
	          long lEnd = System.currentTimeMillis();
	          bamTools.logActionSrv("MODIFYNODE", "hds", "", String.valueOf(this._node._sysattr._lNodeID), this._node._sysattr._sName, "", null, null, lEnd - lBegin, "1", null);
	        }
	        catch (Exception e) {
	          e.printStackTrace();
	        } 
	      } else {
	        clsStaticData.tra.info("You don't have right to link node to node : " + String.valueOf(this._node._sysattr._lNodeID));
	        iReturn = -3;
	      } 
	      this._lckmng.free(this._sUserCode, this._dbHds.getDBName(), "HDSNODE", String.valueOf(this._node._sysattr._lNodeID));
	      setAutoCommit(bAutoCommit);
	    } else {
	      iReturn = -2;
	      clsStaticData.tra.info("Node is Locked.");
	    } 
	    return iReturn;
	  }
























  
  public long addChildNode(String sNameArg, long lDfltAssocTypeArg, long lNodeTypeArg, String sDataURIArg, String sSkeletonArg, String sTemplateArg,String sNodeNameAr) { return addChildNode(sNameArg, lDfltAssocTypeArg, lNodeTypeArg, sDataURIArg, sSkeletonArg, sTemplateArg, null,sNodeNameAr); }




































  
  public long addChildNode(String sNameArg, long lDfltAssocTypeArg, long lNodeTypeArg, String sDataURIArg, String sSkeletonArg, String sTemplateArg, UpdateLinksAndFT ftObj,String sNodeNameAr) { return addChildNode(sNameArg, lDfltAssocTypeArg, lNodeTypeArg, sDataURIArg, sSkeletonArg, sTemplateArg, null, ftObj, null,sNodeNameAr); }






































  
  public long addChildNode(String sNameArg, long lDfltAssocTypeArg, long lNodeTypeArg, String sDataURIArg, String sSkeletonArg, String sTemplateArg, UpdateLinksAndFT ftObj, String sRecXml,String sNodeNameAr) { return addChildNode(sNameArg, lDfltAssocTypeArg, lNodeTypeArg, sDataURIArg, sSkeletonArg, sTemplateArg, null, ftObj, sRecXml,sNodeNameAr); }











































  
  public long addChildNode(String sNameArg, long lDfltAssocTypeArg, long lNodeTypeArg, String sDataURIArg, String sSkeletonArg, String sTemplateArg, String sNodeRefId, UpdateLinksAndFT ftObj, String sRecXml,String sNodeNameAr) {
    long lBegin = System.currentTimeMillis();
    long lReturn = -1L;
    if (this._node._rights._bLkNode) {
      if (sNameArg != null && !sNameArg.equals("")) {
        Vector<DBUtil.Field> vectFields = new Vector<>();
        vectFields.add(new DBUtil.Field("FATHER_ID", String.valueOf(this._node._sysattr._lNodeID)));

        
        vectFields.add(new DBUtil.Field("NAME", sNameArg));
        vectFields.add(new DBUtil.Field("NAME_AR", sNodeNameAr));
        vectFields.add(new DBUtil.Field("DFLTASSOCTYPE", String.valueOf(lDfltAssocTypeArg)));

        
        vectFields.add(new DBUtil.Field("NODE_TYPE", String.valueOf(lNodeTypeArg)));

        
        if (sRecXml != null) {
          vectFields.add(new DBUtil.Field("VALUECODE", sRecXml));
        }

        
        if (sDataURIArg != null) {
          vectFields.add(new DBUtil.Field("DATA_URI", sDataURIArg));
        } else {
          
          vectFields.add(new DBUtil.Field("DATA_URI", ""));
        } 
        if (sSkeletonArg != null) {
          vectFields.add(new DBUtil.Field("SKELETON", sSkeletonArg));
        } else {
          
          vectFields.add(new DBUtil.Field("SKELETON", skeletonValues.getNormalNode()));
        } 

        
        if (sTemplateArg != null) {
          vectFields.add(new DBUtil.Field("TEMPLATE", sTemplateArg));
        } else {
          
          vectFields.add(new DBUtil.Field("TEMPLATE", ""));
        } 
        if (sNodeRefId != null && !sNodeRefId.equals("")) {
          vectFields.add(new DBUtil.Field("NODEREFID", sNodeRefId));
        } else {
          
          vectFields.add(new DBUtil.Field("NODEREFID", String.valueOf(-9L)));
        } 

        
        try {
          this._dbHds.execInsertPrepareStatement("HDSNODE", vectFields);

          
          
          lReturn = getChilId(sNameArg, lDfltAssocTypeArg, lNodeTypeArg, sDataURIArg, sSkeletonArg, sTemplateArg);




          
          if (lReturn != -1L) {
            if (ftObj != null) {
              ftObj.addTIJob(this._dbHds, this._dbHds.getDBName(), "HDSNODE", String.valueOf(lReturn), IncIndexManager.Operation.Insertion, null);

            
            }
            else {

              
              addChildFT(lReturn);
            } 
          }
          if (this._hdsParamsObj.getSetFullRight()) {
            this._hdsNodeRight.setFullRights(lReturn, 0L, this._sUserCode);
          }

          
          long lEnd = System.currentTimeMillis();
          
          bamTools.logActionSrv("CREATENODE", "hds", "", String.valueOf(this._node._sysattr._lNodeID), this._node._sysattr._sName, "", null, null, lEnd - lBegin, "1", null);

        }
        catch (Exception e) {
          e.printStackTrace();
        } 
      } else {
        
        lReturn = -1L;
        clsStaticData.tra.info("The child have no name.");
      } 
    } else {
      
      lReturn = -3L;
      clsStaticData.tra.info("You don't have right to link node to node : " + String.valueOf(this._node._sysattr._lNodeID));
    } 
    return lReturn;
  }


























  
  public long addChildNodeLck(String sNameArg, long lDfltAssocTypeArg, long lNodeTypeArg, String sDataURIArg, String sSkeletonArg, String sTemplateArg,String sNodeNameAr) throws Exception { return addChildNodeLck(sNameArg, lDfltAssocTypeArg, lNodeTypeArg, sDataURIArg, sSkeletonArg, sTemplateArg, null, null,sNodeNameAr); }







































  
  public long addChildNodeLck(String sNameArg, long lDfltAssocTypeArg, long lNodeTypeArg, String sDataURIArg, String sSkeletonArg, String sTemplateArg, UpdateLinksAndFT ftObj, String sRecXml,String sNodeNameAr) throws Exception {
    long lReturn = -1L;
    
    if (this._node._rights._bLkNode) {
      if (sNameArg != null && !sNameArg.equals("")) {
        boolean bBool = this._lckmng.lock(this._sUserCode, this._dbHds.getDBName(), "HDSNODE", String.valueOf(this._node._sysattr._lNodeID));


        
        if (bBool) {
          boolean bAutoCommit = setAutoCommit(false);
          lReturn = addChildNode(sNameArg, lDfltAssocTypeArg, lNodeTypeArg, sDataURIArg, sSkeletonArg, sTemplateArg, ftObj, sRecXml,sNodeNameAr);






          
          if (lReturn != -1L) {
            commit(true);
            HDS folderURI = new HDS(this._dbHds.getDBName(), true, lReturn);
            HDSEventLogger.getInstance().logAddFolder(folderURI);
          } else {
            
            commit(false);
          } 
          
          this._lckmng.free(this._sUserCode, this._dbHds.getDBName(), "HDSNODE", String.valueOf(this._node._sysattr._lNodeID));


          
          setAutoCommit(bAutoCommit);
        } else {
          
          lReturn = -2L;
          clsStaticData.tra.info("Node is Locked.");
        } 
      } else {
        
        lReturn = -1L;
        clsStaticData.tra.info("The child have no name.");
      } 
    } else {
      
      lReturn = -3L;
      clsStaticData.tra.info("You don't have right to link node to node : " + String.valueOf(this._node._sysattr._lNodeID));
    } 
    return lReturn;
  }



























  
  public long getChilId(String sNameArg, long lDfltAssocTypeArg, long lNodeTypeArg, String sDataURIArg, String sSkeletonArg, String sTemplateArg) {
    long lReturn = -1L;
    
    ResultSet rs = null;
    try {
      List<DBUtil.Field> vectFields = new Vector<>();
      vectFields.add(new DBUtil.Field("FATHER_ID", String.valueOf(this._node._sysattr._lNodeID)));

      
      vectFields.add(new DBUtil.Field("NAME", sNameArg));
      vectFields.add(new DBUtil.Field("DFLTASSOCTYPE", String.valueOf(lDfltAssocTypeArg)));

      
      vectFields.add(new DBUtil.Field("NODE_TYPE", String.valueOf(lNodeTypeArg)));

      
      String sSql = "SELECT HDSNODE.DKEY FROM HDSNODE WHERE HDSNODE.FATHER_ID = ? AND HDSNODE.NAME = ? AND HDSNODE.DFLTASSOCTYPE = ? AND HDSNODE.NODE_TYPE = ?";
      if (sDataURIArg != null && !sDataURIArg.equals("")) {
        sSql = sSql + " AND HDSNODE.DATA_URI = ?";
        vectFields.add(new DBUtil.Field("DATA_URI", sDataURIArg));
      } 
      if (sSkeletonArg != null && !sSkeletonArg.equals("")) {
        sSql = sSql + " AND HDSNODE.SKELETON = ?";
        vectFields.add(new DBUtil.Field("SKELETON", sSkeletonArg));
      } 
      if (sTemplateArg != null && !sTemplateArg.equals("")) {
        sSql = sSql + " AND HDSNODE.TEMPLATE = ?";
        vectFields.add(new DBUtil.Field("TEMPLATE", sTemplateArg));
      } 
      sSql = sSql + " ORDER BY HDSNODE.DKEY DESC";
      clsStaticData.tra.debug("getChilId query : " + sSql);
      rs = this._dbHds.execQueryPrepareStatement("HDSNODE", sSql, vectFields);
      if (rs != null && rs.next()) {
        lReturn = rs.getLong(1);
      }
    }
    catch (Exception e) {
      e.printStackTrace();
    } finally {
      
      DBUtil.closeRS(rs);
    } 
    return lReturn;
  }






  
  private void addChildFT(long lChildId) {
    try {
      UpdateLinksAndFT ftObj = new UpdateLinksAndFT();
      ftObj.addTIJob(this._dbHds, this._dbHds.getDBName(), "HDSNODE", String.valueOf(lChildId), IncIndexManager.Operation.Insertion, null);




      
      ftObj.doTIJob(this._dbSys);
    }
    catch (Exception e) {
      e.printStackTrace();
    } 
  }





  
  private void updFT() {
    try {
      UpdateLinksAndFT ftObj = new UpdateLinksAndFT();
      ftObj.addTIJob(this._dbHds, this._dbHds.getDBName(), "HDSNODE", String.valueOf(this._node._sysattr._lNodeID), IncIndexManager.Operation.Modification, null);




      
      ftObj.doTIJob(this._dbSys);
    }
    catch (Exception e) {
      e.printStackTrace();
    } 
  }







  
  public String getPathFromRoot(boolean bTranslate) {
    String sReturn = "";
    String sSep = "";
    long lfatherId = (SystAttr())._lFatherID;
    if (lfatherId != -1L) {
      ResultSet rs = null;
      String sSQL = "SELECT FATHER_ID, NAME FROM HDSNODE WHERE DKEY = ?";
      try {
        while (lfatherId != getRootId()) {
          List<DBUtil.Field> vFieldsWhere = new Vector<>();
          vFieldsWhere.add(new DBUtil.Field("DKEY", Long.valueOf(lfatherId), 2));
          rs = this._dbHds.execQueryPrepareStatement("HDSNODE", sSQL, vFieldsWhere);
          if (rs != null && rs.next()) {
            lfatherId = rs.getLong("FATHER_ID");
            if (bTranslate) {
              sReturn = ESATools.translate(rs.getString("NAME")) + sSep + sReturn;
            } else {
              
              sReturn = rs.getString("NAME") + sSep + sReturn;
            } 
            sSep = "/";
          } 
          DBUtil.closeRS(rs);
        }
      
      } catch (Exception e) {
        e.printStackTrace();
      } finally {
        
        DBUtil.closeRS(rs);
      } 
    } 
    return sReturn;
  }




























  
  private long delChildrenNodesRec(long lParentId, DBUtil dbHds, PreparedStatement psmtDel, PreparedStatement psmtLst, PreparedStatement psmtRight, PreparedStatement psmtObjLst) {
    Vector<Long> vectNodeIds = new Vector<>();
    String sSQL = null;
    ResultSet rs = null;
    long lReturn = 0L;
    
    try {
      sSQL = "SELECT DKEY FROM HDSNODE WHERE FATHER_ID = ?";
      List<DBUtil.Field> vFieldsWhere = new Vector<>();
      vFieldsWhere.add(new DBUtil.Field("FATHER_ID", Long.valueOf(lParentId), 2));
      rs = this._dbHds.execQueryPrepareStatement("HDSNODE", sSQL, vFieldsWhere);
      if (rs != null) {
        while (rs.next()) {
          vectNodeIds.add(new Long(rs.getLong(1)));
        }
      }
    }
    catch (Exception e) {
      lReturn = -1L;
      e.printStackTrace();
    } finally {
      
      DBUtil.closeRS(rs);
    } 


    
    for (int i = 0; i < vectNodeIds.size(); i++) {
      Long LNodeId = vectNodeIds.get(i);
      try {
        long lRes = delChildrenNodesRec(LNodeId.longValue(), dbHds, psmtDel, psmtLst, psmtRight, psmtObjLst);




        
        if (lRes != -1L) {
          
          psmtLst.setLong(1, LNodeId.longValue());
          psmtLst.setLong(2, LNodeId.longValue());
          psmtLst.execute();
          
          psmtRight.setLong(1, LNodeId.longValue());
          psmtRight.execute();
          
          psmtObjLst.setLong(1, LNodeId.longValue());
          psmtObjLst.execute();
          
          psmtDel.setLong(1, LNodeId.longValue());
          psmtDel.execute();
          lReturn = lReturn + lRes + 1L;
        } else {
          
          lReturn = -1L;
        }
      
      } catch (Exception e) {
        lReturn = -1L;
        e.printStackTrace();
      } 
    } 
    return lReturn;
  }










  
  public long delChildrenNodes(boolean bItself) {
    long lReturn = 0L;

    
    PreparedStatement psmtDel = null;
    PreparedStatement psmtLst = null;
    PreparedStatement psmtRight = null;
    PreparedStatement psmtObjLst = null;
    try {
      if (this._bIsLoad && Rights().Delete()) {
        String sSQLDel = "DELETE FROM HDSNODE WHERE DKEY  = ?";
        psmtDel = getHdsCnx().getConnection().prepareStatement(sSQLDel);
        String sSQLLst = "DELETE FROM HDSNODELST WHERE FATHER_ID = ? OR NODE_ID = ?";
        psmtLst = getHdsCnx().getConnection().prepareStatement(sSQLLst);
        String sSQLRight = "DELETE FROM HDSNODERIGHT WHERE HNR_NODEID = ?";
        psmtRight = getHdsCnx().getConnection().prepareStatement(sSQLRight);
        String sSQLObjList = "DELETE FROM HDSDATALST WHERE NODE_ID = ?";
        psmtObjLst = getHdsCnx().getConnection().prepareStatement(sSQLObjList);
        
        if (sSQLDel != null && psmtLst != null && psmtRight != null && psmtObjLst != null) {
          long lRes = delChildrenNodesRec(SystAttr().NodeID(), getHdsCnx(), psmtDel, psmtLst, psmtRight, psmtObjLst);




          
          if (lRes != -1L) {
            lReturn += lRes;
          }
          if (bItself)
          {
            psmtLst.setLong(1, SystAttr().NodeID());
            psmtLst.setLong(2, SystAttr().NodeID());
            psmtLst.execute();
            
            psmtRight.setLong(1, SystAttr().NodeID());
            psmtRight.execute();
            
            psmtObjLst.setLong(1, SystAttr().NodeID());
            psmtObjLst.execute();
            
            psmtDel.setLong(1, SystAttr().NodeID());
            psmtDel.execute();
            lReturn++;
          }
        
        } 
      } 
    } catch (Exception e) {
      e.printStackTrace();
      lReturn = -1L;
    } finally {
      
      DBUtil.closePrepareStatement(psmtDel);
      DBUtil.closePrepareStatement(psmtLst);
      DBUtil.closePrepareStatement(psmtRight);
      DBUtil.closePrepareStatement(psmtObjLst);
    } 
    return lReturn;
  }




  
  public String getIDPathFromRoot() {
    String sReturn = "";
    String sSep = "";
    long lfatherId = (SystAttr())._lFatherID;
    if (lfatherId != -1L) {
      ResultSet rs = null;
      String sSQL = "SELECT FATHER_ID, DKEY FROM HDSNODE WHERE DKEY = ?";
      try {
        while (lfatherId != getRootId()) {
          List<DBUtil.Field> vFieldsWhere = new Vector<>();
          vFieldsWhere.add(new DBUtil.Field("DKEY", Long.valueOf(lfatherId), 2));
          rs = this._dbHds.execQueryPrepareStatement("HDSNODE", sSQL, vFieldsWhere);
          if (rs != null && rs.next()) {
            lfatherId = rs.getLong("FATHER_ID");
            sReturn = rs.getString("DKEY") + sSep + sReturn;
            sSep = "/";
          } 
          DBUtil.closeRS(rs);
          rs = null;
        }
      
      } catch (Exception e) {
        e.printStackTrace();
      } finally {
        
        DBUtil.closeRS(rs);
        rs = null;
      } 
    } 
    return sReturn;
  }
}
