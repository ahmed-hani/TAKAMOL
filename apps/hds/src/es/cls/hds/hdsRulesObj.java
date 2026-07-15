package es.cls.hds;

import es.cls.control.ControlGeneric;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.JDBCDriverInfo;
import es.cls.core.db.TableDesc;
import es.cls.core.db.lockrec.DBLock;
import es.cls.core.db.lockrec.DBLock.RecordLock;
import es.cls.core.search.sql.ESASQL;
import es.cls.core.session.CurrentESSession;
import es.cls.core.template.Template;
import es.cls.core.tools.ACInterpreter;
import es.cls.core.tools.Interpreter;
import es.cls.core.tools.interpreterTools.Cell;
import es.cls.core.tools.interpreterTools.Expression;
import es.cls.dms.baseclass.TreeBuilder;
import es.cls.dms.dbo.DmsSessionVariables; 
import es.cls.hds.prf.prfMngProfileHDS;
import es.cls.hds.prf.prfProfileHDSAPI;
import es.cls.prf.prfFactory;
import es.cls.prf.prfProfileAPI;
import es.cls.prf.prfProfileAPI.candidateProfile;
import es.cls.prf.prfProfileServiceAPI.candidateProfileService;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.cls.uri.driver.ESPRF;
import esnet.cls.sync.log.HDSEventLogger;
import java.sql.ResultSet;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;
import org.apache.log4j.Category;
import org.jdom.CDATA;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

public class hdsRulesObj
{
  private static final Object LOCK = new Object();
  public static final String _cstSubPath = "SubPath=";
  public static final String _cstEltName = "EltName=";
  private boolean bCloseCnx;
  protected DBUtil _dbHds;
  protected DBUtil _dbSys;
  protected HdsTrVw _treeview;
  protected Hashtable<String, ACInterpreter> _hshInterpreters;
  private hdsParams _hdsParamsObj;
  private String _sUserCode;
  private static final int _cstErr = -1;
  private static final int _cstErrOk = 0;
  private static final int _cstErrNull = 1;
  
  protected class structInterpret
    implements Enumeration<Expression[]>
  {
    private Expression[] TMPeltNAme;
    private Expression[] TMPsubPAth;
    private Expression[] _ExpValueCode;
    private Expression[] _ExpEltName;
    private Expression[] _ExpSubPath;
    private Expression[] _ExpNodePath;
    
    public boolean hasMoreElements()
    {
      boolean hasmore = true;
      if ((this._ExpNodePath != null) && (this._ExpSubPath != null) && (this._ExpEltName != null))
      {
        if (this.iPath > this._ExpNodePath.length - 1) {
          hasmore = false;
        }
      }
      else {
        hasmore = false;
      }
      return hasmore;
    }
    
    private Expression[] copyArray(Expression[] vect)
    {
      Expression[] retVect = new Expression[vect.length];
      for (int i = 0; i < retVect.length; i++) {
        retVect[i] = new Expression(vect[i]);
      }
      return retVect;
    }
    
    public Expression[] nextElement()
    {
      if ((this.iPath == 0) && (this.iSubPAth == 0) && (this.iElt == 0))
      {
        this.TMPsubPAth = copyArray(this._ExpSubPath);
        this.TMPeltNAme = copyArray(this._ExpEltName);
        mergeMultiValueFields(0, 0);
      }
      Expression exppath = this._ExpNodePath[this.iPath];
      Expression expsub = this.TMPsubPAth[this.iSubPAth];
      Expression expelt = this.TMPeltNAme[this.iElt];
      this.iElt += 1;
      if (this.iElt > this.TMPeltNAme.length - 1)
      {
        this.iElt = 0;
        this.iSubPAth += 1;
        this.TMPeltNAme = copyArray(this._ExpEltName);
        if (this.iSubPAth > this.TMPsubPAth.length - 1)
        {
          this.iPath += 1;
          this.iSubPAth = 0;
          this.TMPsubPAth = copyArray(this._ExpSubPath);
        }
        if (hasMoreElements()) {
          mergeMultiValueFields(this.iPath, this.iSubPAth);
        }
      }
      return new Expression[] { exppath, expsub, expelt };
    }
    
    private void mergeMultiValueFields(int Pathindice, int subPathIndice)
    {
      if ((this._ExpNodePath != null) && (this._ExpNodePath.length > 0) && (this._ExpSubPath != null) && (this._ExpSubPath.length > 0) && (this._ExpEltName != null) && (this._ExpEltName.length > 0))
      {
        Expression exppath = this._ExpNodePath[Pathindice];
        Expression expsub = this.TMPsubPAth[subPathIndice];
        Expression expelt = this.TMPeltNAme[0];
        if (subPathIndice == 0)
        {
          for (int i = 0; i < expsub.size(); i++)
          {
            Cell cell = expsub.getCell(i);
            if ((cell.isDBField()) && (cell.isMulti()))
            {
              Object obj = exppath.getColumnValue(cell.getFieldName());
              if (obj != null) {
                for (int j = 0; j < this.TMPsubPAth.length; j++)
                {
                  Expression exp = this.TMPsubPAth[j];
                  exp.getCell(i).setFieldValue(obj);
                  exp.doReEvaluation();
                }
              }
            }
          }
          for (int i = 0; i < this.TMPsubPAth.length; i++)
          {
            Expression exp = this.TMPsubPAth[i];
            for (int j = i + 1; j < this.TMPsubPAth.length; j++) {
              if (exp.equals(this.TMPsubPAth[j])) {
                this.TMPsubPAth = deleteExp(this.TMPsubPAth, j);
              }
            }
          }
        }
        for (int i = 0; i < expelt.size(); i++)
        {
          Cell cell = expelt.getCell(i);
          if ((cell.isDBField()) && (cell.isMulti()))
          {
            Object obj = exppath.getColumnValue(cell.getFieldName());
            if (obj == null) {
              obj = expsub.getColumnValue(cell.getFieldName());
            }
            if (obj != null) {
              for (int j = 0; j < this.TMPeltNAme.length; j++)
              {
                Expression exp = this.TMPeltNAme[j];
                exp.getCell(i).setFieldValue(obj);
                exp.doReEvaluation();
              }
            }
          }
        }
        for (int i = 0; i < this.TMPeltNAme.length; i++)
        {
          Expression exp = this.TMPeltNAme[i];
          for (int j = i + 1; j < this.TMPeltNAme.length; j++) {
            if (exp.equals(this.TMPeltNAme[j])) {
              this.TMPeltNAme = deleteExp(this.TMPeltNAme, j);
            }
          }
        }
      }
    }
    
    private Expression[] deleteExp(Expression[] exps, int indice)
    {
      Vector<Expression> vect = new Vector();
      for (int i = 0; i < exps.length; i++) {
        if (i != indice) {
          vect.add(exps[i]);
        }
      }
      return (Expression[])vect.toArray(new Expression[vect.size()]);
    }
    
    private int iElt = 0;
    private int iSubPAth = 0;
    private int iPath = 0;
    
    protected structInterpret() {}
    
    public Expression[] getExpNodePath()
    {
      return this._ExpNodePath;
    }
    
    public void setExpNodePath(Expression[] expNodePath)
    {
      this._ExpNodePath = expNodePath;
    }
    
    public Expression[] getExpSubPath()
    {
      return this._ExpSubPath;
    }
    
    public void setExpSubPath(Expression[] expSubPath)
    {
      this._ExpSubPath = expSubPath;
    }
    
    public Expression[] getExpEltName()
    {
      return this._ExpEltName;
    }
    
    public void setExpEltName(Expression[] expEltName)
    {
      this._ExpEltName = expEltName;
    }
    
    public Expression[] getExpValueCode()
    {
      return this._ExpValueCode;
    }
    
    public void setExpValueCode(Expression[] expValueCode)
    {
      this._ExpValueCode = expValueCode;
    }
  }
  
  public hdsRulesObj(String sHdsDBName)
  {
    this._sUserCode = CurrentESSession.getUserCode();
    this.bCloseCnx = true;
    this._dbHds = null;
    this._dbSys = null;
    try
    {
      this._dbHds = new DBUtil(sHdsDBName);
      this._dbSys = new DBUtil(clsStaticData.dPortalDBName);
    }
    catch (Exception e)
    {
      e.printStackTrace();
      close();
    }
    init();
  }
  
  private ACInterpreter getInterpreter(String sClass)
  {
    ACInterpreter interpretReturn = null;
    if ((sClass != null) && (!sClass.equals("")))
    {
      interpretReturn = (ACInterpreter)this._hshInterpreters.get(sClass);
      if (interpretReturn == null)
      {
        Class<?> newInterpreterClass = null;
        try
        {
          newInterpreterClass = Class.forName(sClass);
          try
          {
            interpretReturn = (ACInterpreter)newInterpreterClass.newInstance();
          }
          catch (InstantiationException e)
          {
            e.printStackTrace();
            interpretReturn = null;
          }
          catch (IllegalAccessException e)
          {
            e.printStackTrace();
            interpretReturn = null;
          }
        }
        catch (ClassNotFoundException e)
        {
          e.printStackTrace();
          interpretReturn = null;
        }
        if (interpretReturn != null) {
          this._hshInterpreters.put(sClass, interpretReturn);
        }
      }
    }
    return interpretReturn;
  }
  
  private void init()
  {
    this._hdsParamsObj = new hdsParams(this._dbHds.getDBName());
    this._hshInterpreters = new Hashtable();
    this._treeview = null;
  }
  
  private String verifyString(String sValue)
  {
    String sReturn = sValue;
    if ((sValue != null) && 
      (this._dbHds.getJDBCDriverInfo().isMySql()))
    {
      sReturn = "";
      try
      {
        StringTokenizer stk = new StringTokenizer(sValue, "\\", true);
        while (stk.hasMoreTokens())
        {
          String sNextToken = stk.nextToken();
          if (sNextToken.equals("\\")) {
            sReturn = sReturn + "\\\\";
          } else {
            sReturn = sReturn + sNextToken;
          }
        }
      }
      catch (Exception e)
      {
        e.printStackTrace();
        sReturn = sValue;
      }
    }
    return sReturn;
  }
  
  private HdsTrVw getTrVw()
  {
    if (this._treeview == null) {
      try
      {
        this._treeview = new HdsTrVw(this._sUserCode, this._dbHds.getDBName());
        this._treeview.setRightAddMode(false);
        this._treeview.setNodeLstMode(false);
        this._treeview.setObjMode(false);
      }
      catch (Exception e)
      {
        this._treeview = null;
        e.printStackTrace();
      }
    }
    return this._treeview;
  }
  
  public void close()
  {
    if (this.bCloseCnx)
    {
      DBUtil.close(this._dbSys);
      DBUtil.close(this._dbHds);
    }
    this._hshInterpreters.clear();
  }
  
  protected void finalize()
    throws Throwable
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
  
  private boolean setAutoCommit(boolean bAutoCommit)
  {
    boolean bReturn = true;
    try
    {
      bReturn = this._dbHds.getAutoCommit();
      this._dbHds.setAutoCommit(bAutoCommit);
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return bReturn;
  }
  
  private void commit(boolean bCommit)
  {
    try
    {
      if (bCommit) {
        this._dbHds.commit();
      } else {
        this._dbHds.rollback();
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  private Element eltReturn(int mode, String sMsgArg)
  {
    String sMsg = "";
    Element eltReturn = new Element("ERROR");
    switch (mode)
    {
    case 0: 
      eltReturn.setText("OK");
      break;
    case -1: 
      eltReturn.setText("ERROR");
      sMsg = "Une erreur est survenue lors du traitement.";
      break;
    case 1: 
      eltReturn.setText("NULL");
      sMsg = "Valeur de champ NULL.";
    }
    if ((sMsgArg != null) && (!sMsgArg.equals(""))) {
      eltReturn.setAttribute("Message", sMsgArg);
    } else {
      eltReturn.setAttribute("Message", sMsg);
    }
    return eltReturn;
  }
  
  public long getRuleID(String sRuleNameArg, String sSqlRuleArg, String sPathArg, String sSepPathArg, String sTruncPathArg, String sNodeNameArg, String sNodeSkelArg, String sNodeDestArg, String sDBNameArg, String sTableNameArg, String sDataTypeArg, String sModeArg, String sAisRefArg)
  {
    String sRuleName = hdsTools.decodeName(sRuleNameArg);
    String sSqlRule = hdsTools.decodeName(sSqlRuleArg);
    String sPath = hdsTools.decodeName(sPathArg);
    String sSepPath = sSepPathArg;
    String sTruncPath = sTruncPathArg;
    String sNodeName = hdsTools.decodeName(sNodeNameArg);
    String sNodeSkel = sNodeSkelArg;
    String sNodeDest = sNodeDestArg;
    String sDBName = sDBNameArg;
    String sTableName = sTableNameArg;
    String sDataType = sDataTypeArg;
    String sMode = sModeArg;
    String sAisRef = sAisRefArg;
    if (sSqlRule == null) {
      sSqlRule = "";
    }
    if (sRuleName == null) {
      sRuleName = "";
    }
    if (sPath == null) {
      sPath = "";
    }
    if (sSepPath == null) {
      sSepPath = "\\";
    }
    if (sNodeName == null) {
      sNodeName = "";
    }
    if (sNodeSkel == null) {
      sNodeSkel = "-1";
    }
    if (sNodeDest == null) {
      sNodeDest = "-1";
    }
    if (sTruncPath == null) {
      sTruncPath = "0";
    }
    if (sDBName == null) {
      sDBName = this._dbHds.getDBName();
    }
    if (sTableName == null) {
      sTableName = "";
    }
    if (sDataType == null) {
      sDataType = "-1";
    }
    if (sMode == null) {
      sMode = "";
    }
    if (sAisRef == null) {
      sAisRef = "";
    }
    return getRuleDkey(sRuleName, sSqlRule, sPath, sSepPath, sTruncPath, sNodeName, sNodeSkel, sNodeDest, sDBName, sTableName, sDataType, sMode, sAisRef);
  }
  
  private long getRuleDkey(String sRuleNameArg, String sSqlRuleArg, String sPathArg, String sSepPathArg, String sTruncPathArg, String sNodeNameArg, String sNodeSkelArg, String sNodeDestArg, String sDBNameArg, String sTableNameArg, String sDataTypeArg, String sMode, String sAisRef)
  {
    ResultSet rs = null;
    long lReturn = -1L;
    String sQry = "SELECT HRO_DKEY FROM HDSRULESOBJ WHERE HRO_NAME = ? AND HRO_SQLRULE = ? AND HRO_NODENAME = ? AND HRO_NODESKEL = ? AND HRO_NODEDEST = ? AND HRO_PATH = ? AND HRO_TRUNCPATH = ? AND HRO_SEPPATH = ? AND HRO_DBNAME = ? AND HRO_TABLENAME = ? AND HRO_MODE = ? AND HRO_REFDOC = ? AND HRO_DATATYPE = ? ORDER BY HRO_DKEY DESC";
    
    clsStaticData.tra.debug("getRuleDkey query : " + sQry);
    try
    {
      List<DBUtil.Field> vFieldsWhere = new Vector();
      vFieldsWhere.add(new DBUtil.Field("HRO_NAME", sRuleNameArg));
      vFieldsWhere.add(new DBUtil.Field("HRO_SQLRULE", sSqlRuleArg));
      vFieldsWhere.add(new DBUtil.Field("HRO_NODENAME", sNodeNameArg));
      vFieldsWhere.add(new DBUtil.Field("HRO_NODESKEL", sNodeSkelArg, 2));
      vFieldsWhere.add(new DBUtil.Field("HRO_NODEDEST", sNodeDestArg, 2));
      vFieldsWhere.add(new DBUtil.Field("HRO_PATH", sPathArg));
      vFieldsWhere.add(new DBUtil.Field("HRO_TRUNCPATH", sTruncPathArg, 2));
      vFieldsWhere.add(new DBUtil.Field("HRO_SEPPATH", sSepPathArg));
      vFieldsWhere.add(new DBUtil.Field("HRO_DBNAME", sDBNameArg));
      vFieldsWhere.add(new DBUtil.Field("HRO_TABLENAME", sTableNameArg));
      vFieldsWhere.add(new DBUtil.Field("HRO_MODE", sMode));
      vFieldsWhere.add(new DBUtil.Field("HRO_REFDOC", sAisRef));
      vFieldsWhere.add(new DBUtil.Field("HRO_DATATYPE", sDataTypeArg, 2));
      rs = this._dbHds.execQueryPrepareStatement("HDSRULESOBJ", sQry, vFieldsWhere);
      if ((rs != null) && 
        (rs.next())) {
        lReturn = rs.getLong(1);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      DBUtil.closeRS(rs);
    }
    return lReturn;
  }
  
  private long getRuleDkey(String sRuleNameArg, String sSqlRuleArg, String sPathArg, String sSepPathArg, String sTruncPathArg, String sNodeNameArg, String sNodeSkelArg, String sNodeDestArg, String sDBNameArg, String sTableNameArg, String sDataTypeArg, String sMode, String sAisRef, String sPatternArg)
  {
    ResultSet rs = null;
    long lReturn = -1L;
    String sQry = "SELECT HRO_DKEY FROM HDSRULESOBJ WHERE HRO_NAME = ? AND HRO_SQLRULE = ? AND HRO_NODENAME = ? AND HRO_NODESKEL = ? AND HRO_NODEDEST = ? AND HRO_PATH = ? AND HRO_TRUNCPATH = ? AND HRO_SEPPATH = ? AND HRO_DBNAME = ? AND HRO_TABLENAME = ? AND HRO_MODE = ? AND HRO_REFDOC = ? AND HRO_DATATYPE = ? AND HRO_PATTERN = ? ORDER BY HRO_DKEY DESC";
    
    clsStaticData.tra.debug("getRuleDkey query : " + sQry);
    try
    {
      List<DBUtil.Field> vFieldsWhere = new Vector();
      vFieldsWhere.add(new DBUtil.Field("HRO_NAME", sRuleNameArg));
      vFieldsWhere.add(new DBUtil.Field("HRO_SQLRULE", sSqlRuleArg));
      vFieldsWhere.add(new DBUtil.Field("HRO_NODENAME", sNodeNameArg));
      vFieldsWhere.add(new DBUtil.Field("HRO_NODESKEL", sNodeSkelArg, 2));
      vFieldsWhere.add(new DBUtil.Field("HRO_NODEDEST", sNodeDestArg, 2));
      vFieldsWhere.add(new DBUtil.Field("HRO_PATH", sPathArg));
      vFieldsWhere.add(new DBUtil.Field("HRO_TRUNCPATH", sTruncPathArg, 2));
      vFieldsWhere.add(new DBUtil.Field("HRO_SEPPATH", sSepPathArg));
      vFieldsWhere.add(new DBUtil.Field("HRO_DBNAME", sDBNameArg));
      vFieldsWhere.add(new DBUtil.Field("HRO_TABLENAME", sTableNameArg));
      vFieldsWhere.add(new DBUtil.Field("HRO_MODE", sMode));
      vFieldsWhere.add(new DBUtil.Field("HRO_REFDOC", sAisRef));
      vFieldsWhere.add(new DBUtil.Field("HRO_DATATYPE", sDataTypeArg, 2));
      vFieldsWhere.add(new DBUtil.Field("HRO_PATTERN", sPatternArg, 2));
      rs = this._dbHds.execQueryPrepareStatement("HDSRULESOBJ", sQry, vFieldsWhere);
      if ((rs != null) && 
        (rs.next())) {
        lReturn = rs.getLong(1);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      DBUtil.closeRS(rs);
    }
    return lReturn;
  }
  
  public Element addRule(String sRuleNameArg, String sSqlRuleArg, String sPathArg, String sSepPathArg, String sTruncPathArg, String sNodeNameArg, String sNodeSkelArg, String sNodeDestArg, String sDBNameArg, String sTableNameArg, String sDataTypeArg, String sModeArg, String sAisRefArg)
  {
    Element eltReturn = eltReturn(-1, null);
    boolean bAutoCommit = setAutoCommit(false);
    
    String sRuleName = hdsTools.decodeName(sRuleNameArg);
    String sSqlRule = hdsTools.decodeName(sSqlRuleArg);
    String sPath = hdsTools.decodeName(sPathArg);
    String sSepPath = sSepPathArg;
    String sTruncPath = sTruncPathArg;
    String sNodeName = hdsTools.decodeName(sNodeNameArg);
    String sNodeSkel = sNodeSkelArg;
    String sNodeDest = sNodeDestArg;
    String sDBName = sDBNameArg;
    String sTableName = sTableNameArg;
    String sDataType = sDataTypeArg;
    String sMode = sModeArg;
    String sAisRef = sAisRefArg;
    if (sSqlRule == null) {
      sSqlRule = "";
    }
    if (sRuleName == null) {
      sRuleName = "";
    }
    if (sPath == null) {
      sPath = "";
    }
    if (sSepPath == null) {
      sSepPath = "\\";
    }
    JDBCDriverInfo jdbcDriverInfo = new JDBCDriverInfo(this._dbHds.getDriverClassName());
    if ((jdbcDriverInfo.isPostgreSql()) && (sSepPath.equals("\\"))) {
      sSepPath = sSepPath + sSepPath;
    }
    if (sNodeName == null) {
      sNodeName = "";
    }
    if (sNodeSkel == null) {
      sNodeSkel = "-1";
    }
    if (sNodeDest == null) {
      sNodeDest = "-1";
    }
    if (sTruncPath == null) {
      sTruncPath = "0";
    }
    if (sDBName == null) {
      sDBName = this._dbHds.getDBName();
    }
    if (sTableName == null) {
      sTableName = "";
    }
    if (sDataType == null) {
      sDataType = "-1";
    }
    if (sMode == null) {
      sMode = "";
    }
    if (sAisRef == null) {
      sAisRef = "";
    }
    sNodeName = verifyString(sNodeName);
    sSepPath = verifyString(sSepPath);
    sPath = verifyString(sPath);
    String sQry = "INSERT INTO HDSRULESOBJ (HRO_NAME, HRO_SQLRULE, HRO_NODENAME, HRO_NODESKEL, HRO_NODEDEST, HRO_PATH, HRO_TRUNCPATH, HRO_SEPPATH, HRO_DBNAME, HRO_TABLENAME, HRO_DATATYPE, HRO_MODE, HRO_REFDOC) VALUES ('" + sRuleName + "', '" + sSqlRule + "', '" + sNodeName + "', " + sNodeSkel + ", " + sNodeDest + ", '" + sPath + "', " + sTruncPath + ", '" + sSepPath + "', '" + sDBName + "', '" + sTableName + "', " + sDataType + ", '" + sMode + "', '" + sAisRef + "'" + ")";
    
    clsStaticData.tra.debug("addRule query : " + sQry);
    try
    {
      long lRuleDkey = -1L;
      if (this._dbHds.execInsert(sQry) > 0)
      {
        commit(true);
        lRuleDkey = getRuleDkey(sRuleName, sSqlRule, sPath, sSepPath, sTruncPath, sNodeName, sNodeSkel, sNodeDest, sDBName, sTableName, sDataType, sMode, sAisRef);
        if (lRuleDkey != -1L)
        {
          if ((sRuleNameArg == null) || (sRuleNameArg.equals(""))) {
            modifRule(lRuleDkey, "RULE" + String.valueOf(lRuleDkey), null, null, null, null, null, null, null, null, null, null, null, null);
          }
          eltReturn = dispRule(lRuleDkey);
        }
      }
      else
      {
        commit(false);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    setAutoCommit(bAutoCommit);
    return eltReturn;
  }
  public Element addRule(String sRuleNameArg, String sSqlRuleArg, String sPathArg, String sSepPathArg, String sTruncPathArg, String sNodeNameArg, String sNodeSkelArg, String sNodeDestArg, String sDBNameArg, String sTableNameArg, String sDataTypeArg, String sModeArg, String sAisRefArg, String sPatternArg)
  {
    Element eltReturn = eltReturn(-1, null);
    boolean bAutoCommit = setAutoCommit(false);
    
    String sRuleName = hdsTools.decodeName(sRuleNameArg);
    String sSqlRule = hdsTools.decodeName(sSqlRuleArg);
    String sPath = hdsTools.decodeName(sPathArg);
    String sSepPath = sSepPathArg;
    String sTruncPath = sTruncPathArg;
    String sNodeName = hdsTools.decodeName(sNodeNameArg);
    String sNodeSkel = sNodeSkelArg;
    String sNodeDest = sNodeDestArg;
    String sDBName = sDBNameArg;
    String sTableName = sTableNameArg;
    String sDataType = sDataTypeArg;
    String sMode = sModeArg;
    String sAisRef = sAisRefArg;
    String sPattern = sPatternArg;
    if (sSqlRule == null) {
      sSqlRule = "";
    }
    if (sRuleName == null) {
      sRuleName = "";
    }
    if (sPath == null) {
      sPath = "";
    }
    if (sSepPath == null) {
      sSepPath = "\\";
    }
    JDBCDriverInfo jdbcDriverInfo = new JDBCDriverInfo(this._dbHds.getDriverClassName());
    if ((jdbcDriverInfo.isPostgreSql()) && (sSepPath.equals("\\"))) {
      sSepPath = sSepPath + sSepPath;
    }
    if (sNodeName == null) {
      sNodeName = "";
    }
    if (sNodeSkel == null) {
      sNodeSkel = "-1";
    }
    if (sNodeDest == null) {
      sNodeDest = "-1";
    }
    if (sTruncPath == null) {
      sTruncPath = "0";
    }
    if (sDBName == null) {
      sDBName = this._dbHds.getDBName();
    }
    if (sTableName == null) {
      sTableName = "";
    }
    if (sDataType == null) {
      sDataType = "-1";
    }
    if (sMode == null) {
      sMode = "";
    }
    if (sAisRef == null) {
      sAisRef = "";
    }
    if (sPattern == null) {
		sPattern = "0";
	}
    sNodeName = verifyString(sNodeName);
    sSepPath = verifyString(sSepPath);
    sPath = verifyString(sPath);
    String sQry = "INSERT INTO HDSRULESOBJ (HRO_NAME, HRO_SQLRULE, HRO_NODENAME, HRO_NODESKEL, HRO_NODEDEST, HRO_PATH, HRO_TRUNCPATH, HRO_SEPPATH, HRO_DBNAME, HRO_TABLENAME, HRO_DATATYPE, HRO_MODE, HRO_REFDOC, HRO_PATTERN) VALUES ('" + sRuleName + "', '" + sSqlRule + "', '" + sNodeName + "', " + sNodeSkel + ", " + sNodeDest + ", '" + sPath + "', " + sTruncPath + ", '" + sSepPath + "', '" + sDBName + "', '" + sTableName + "', " + sDataType + ", '" + sMode + "', '" + sAisRef + "'," + sPattern + ")";
    
    clsStaticData.tra.debug("addRule query : " + sQry);
    try
    {
      long lRuleDkey = -1L;
      if (this._dbHds.execInsert(sQry) > 0)
      {
        commit(true);
        lRuleDkey = getRuleDkey(sRuleName, sSqlRule, sPath, sSepPath, sTruncPath, sNodeName, sNodeSkel, sNodeDest, sDBName, sTableName, sDataType, sMode, sAisRef, sPattern);
        if (lRuleDkey != -1L)
        {
          if ((sRuleNameArg == null) || (sRuleNameArg.equals(""))) {
            modifRule(lRuleDkey, "RULE" + String.valueOf(lRuleDkey), null, null, null, null, null, null, null, null, null, null, null, null);
          }
          eltReturn = dispRule(lRuleDkey);
        }
      }
      else
      {
        commit(false);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    setAutoCommit(bAutoCommit);
    return eltReturn;
  }
  
  public Element modifRule(long lRuleDkeyArg, String sRuleNameArg, String sSqlRuleArg, String sPathArg, String sSepPathArg, String sTruncPathArg, String sNodeNameArg, String sNodeSkelArg, String sNodeDestArg, String sDBNameArg, String sTableNameArg, String sDataTypeArg, String sModeArg, String sAisRefArg)
  {
    Element eltReturn = eltReturn(-1, null);
    boolean bAutoCommit = setAutoCommit(false);
    boolean bQry = false;
    String sVirg = "";
    
    String sQry = "UPDATE HDSRULESOBJ SET ";
    if (sSqlRuleArg != null)
    {
      sQry = sQry + sVirg + "HRO_SQLRULE" + " = '" + hdsTools.decodeName(sSqlRuleArg) + "'";
      
      bQry = true;
      sVirg = ", ";
    }
    if (sRuleNameArg != null)
    {
      sQry = sQry + sVirg + "HRO_NAME" + " = '" + hdsTools.decodeName(sRuleNameArg) + "'";
      
      bQry = true;
      sVirg = ", ";
    }
    if (sPathArg != null)
    {
      sPathArg = verifyString(sPathArg);
      sQry = sQry + sVirg + "HRO_PATH" + " = '" + hdsTools.decodeName(sPathArg) + "'";
      
      bQry = true;
      sVirg = ", ";
    }
    if (sTruncPathArg != null)
    {
      sQry = sQry + sVirg + "HRO_TRUNCPATH" + " = " + sTruncPathArg;
      
      bQry = true;
      sVirg = ", ";
    }
    if (sSepPathArg != null)
    {
      sSepPathArg = verifyString(sSepPathArg);
      sQry = sQry + sVirg + "HRO_SEPPATH" + " = '" + sSepPathArg + "'";
      
      bQry = true;
      sVirg = ", ";
    }
    if (sNodeNameArg != null)
    {
      sNodeNameArg = verifyString(sNodeNameArg);
      sQry = sQry + sVirg + "HRO_NODENAME" + " = '" + hdsTools.decodeName(sNodeNameArg) + "'";
      
      bQry = true;
      sVirg = ", ";
    }
    if (sNodeSkelArg != null)
    {
      sQry = sQry + sVirg + "HRO_NODESKEL" + " = " + sNodeSkelArg;
      
      bQry = true;
      sVirg = ", ";
    }
    if (sNodeDestArg != null)
    {
      sQry = sQry + sVirg + "HRO_NODEDEST" + " = " + sNodeDestArg;
      
      bQry = true;
      sVirg = ", ";
    }
    if (sDBNameArg != null)
    {
      sQry = sQry + sVirg + "HRO_DBNAME" + " = '" + sDBNameArg + "'";
      
      bQry = true;
      sVirg = ", ";
    }
    if (sTableNameArg != null)
    {
      sQry = sQry + sVirg + "HRO_TABLENAME" + " = '" + sTableNameArg + "'";
      
      bQry = true;
      sVirg = ", ";
    }
    if (sDataTypeArg != null)
    {
      sQry = sQry + sVirg + "HRO_DATATYPE" + " = " + sDataTypeArg;
      
      bQry = true;
      sVirg = ", ";
    }
    if (sModeArg != null)
    {
      sQry = sQry + sVirg + "HRO_MODE" + " = '" + sModeArg + "'";
      
      bQry = true;
      sVirg = ", ";
    }
    if (sAisRefArg != null)
    {
      sQry = sQry + sVirg + "HRO_REFDOC" + " = '" + sAisRefArg + "'";
      
      bQry = true;
      sVirg = ", ";
    }
    if (bQry)
    {
      sQry = sQry + " WHERE HRO_DKEY = " + String.valueOf(lRuleDkeyArg);
      
      clsStaticData.tra.debug("modifRule query : " + sQry);
      try
      {
        if (this._dbHds.execModify(sQry) > 0)
        {
          commit(true);
          eltReturn = dispRule(lRuleDkeyArg);
        }
        else
        {
          commit(false);
        }
      }
      catch (Exception e)
      {
        e.printStackTrace();
      }
    }
    else
    {
      eltReturn = eltReturn(1, null);
    }
    setAutoCommit(bAutoCommit);
    return eltReturn;
  }
  public Element modifRule(long lRuleDkeyArg, String sRuleNameArg, String sSqlRuleArg, String sPathArg, String sSepPathArg, String sTruncPathArg, String sNodeNameArg, String sNodeSkelArg, String sNodeDestArg, String sDBNameArg, String sTableNameArg, String sDataTypeArg, String sModeArg, String sAisRefArg, String sPatternArg)
  {
    Element eltReturn = eltReturn(-1, null);
    boolean bAutoCommit = setAutoCommit(false);
    boolean bQry = false;
    String sVirg = "";
    
    String sQry = "UPDATE HDSRULESOBJ SET ";
    if (sSqlRuleArg != null)
    {
      sQry = sQry + sVirg + "HRO_SQLRULE" + " = '" + hdsTools.decodeName(sSqlRuleArg) + "'";
      
      bQry = true;
      sVirg = ", ";
    }
    if (sRuleNameArg != null)
    {
      sQry = sQry + sVirg + "HRO_NAME" + " = '" + hdsTools.decodeName(sRuleNameArg) + "'";
      
      bQry = true;
      sVirg = ", ";
    }
    if (sPathArg != null)
    {
      sPathArg = verifyString(sPathArg);
      sQry = sQry + sVirg + "HRO_PATH" + " = '" + hdsTools.decodeName(sPathArg) + "'";
      
      bQry = true;
      sVirg = ", ";
    }
    if (sTruncPathArg != null)
    {
      sQry = sQry + sVirg + "HRO_TRUNCPATH" + " = " + sTruncPathArg;
      
      bQry = true;
      sVirg = ", ";
    }
    if (sSepPathArg != null)
    {
      sSepPathArg = verifyString(sSepPathArg);
      sQry = sQry + sVirg + "HRO_SEPPATH" + " = '" + sSepPathArg + "'";
      
      bQry = true;
      sVirg = ", ";
    }
    if (sNodeNameArg != null)
    {
      sNodeNameArg = verifyString(sNodeNameArg);
      sQry = sQry + sVirg + "HRO_NODENAME" + " = '" + hdsTools.decodeName(sNodeNameArg) + "'";
      
      bQry = true;
      sVirg = ", ";
    }
    if (sNodeSkelArg != null)
    {
      sQry = sQry + sVirg + "HRO_NODESKEL" + " = " + sNodeSkelArg;
      
      bQry = true;
      sVirg = ", ";
    }
    if (sNodeDestArg != null)
    {
      sQry = sQry + sVirg + "HRO_NODEDEST" + " = " + sNodeDestArg;
      
      bQry = true;
      sVirg = ", ";
    }
    if (sDBNameArg != null)
    {
      sQry = sQry + sVirg + "HRO_DBNAME" + " = '" + sDBNameArg + "'";
      
      bQry = true;
      sVirg = ", ";
    }
    if (sTableNameArg != null)
    {
      sQry = sQry + sVirg + "HRO_TABLENAME" + " = '" + sTableNameArg + "'";
      
      bQry = true;
      sVirg = ", ";
    }
    if (sDataTypeArg != null)
    {
      sQry = sQry + sVirg + "HRO_DATATYPE" + " = " + sDataTypeArg;
      
      bQry = true;
      sVirg = ", ";
    }
    if (sModeArg != null)
    {
      sQry = sQry + sVirg + "HRO_MODE" + " = '" + sModeArg + "'";
      
      bQry = true;
      sVirg = ", ";
    }
    if (sAisRefArg != null)
    {
      sQry = sQry + sVirg + "HRO_REFDOC" + " = '" + sAisRefArg + "'";
      
      bQry = true;
      sVirg = ", ";
    }
    if (sAisRefArg != null)
    {
      sQry = sQry + sVirg + "HRO_PATTERN" + " = '" + sPatternArg + "'";
    
	  bQry = true;
	  sVirg = ", ";
    }
    if (bQry)
    {
      sQry = sQry + " WHERE HRO_DKEY = " + String.valueOf(lRuleDkeyArg);
      
      clsStaticData.tra.debug("modifRule query : " + sQry);
      try
      {
        if (this._dbHds.execModify(sQry) > 0)
        {
          commit(true);
          eltReturn = dispRule(lRuleDkeyArg);
        }
        else
        {
          commit(false);
        }
      }
      catch (Exception e)
      {
        e.printStackTrace();
      }
    }
    else
    {
      eltReturn = eltReturn(1, null);
    }
    setAutoCommit(bAutoCommit);
    return eltReturn;
  }
  
  public Element dispRule(long lRuleDkey)
  {
    Element eltReturn = eltReturn(-1, null);
    if (lRuleDkey != -1L) {
      eltReturn = getRule(lRuleDkey);
    } else {
      eltReturn = getBlankRule();
    }
    eltReturn.addContent(getProfiles());
    eltReturn.addContent(getPatternLst());
    return eltReturn;
  }
  
  public Element getProfiles()
  {
    Element eltReturn = getHDSProfilesLst();
    return eltReturn;
  }
  
  private Element getBlankRule()
  {
    Element eltReturn = new Element("hdsRulesObj");
    Element eltRule = new Element("Rule");
    
    Element eltAttrib = new Element("HRO_NAME");
    eltAttrib.addContent(new CDATA(""));
    eltRule.addContent(eltAttrib);
    eltAttrib = new Element("HRO_NAMECode");
    eltAttrib.addContent(new CDATA(""));
    eltRule.addContent(eltAttrib);
    eltAttrib = new Element("HRO_SQLRULE");
    eltAttrib.addContent(new CDATA(""));
    eltRule.addContent(eltAttrib);
    eltAttrib = new Element("HRO_NODENAME");
    eltAttrib.addContent(new CDATA(""));
    eltRule.addContent(eltAttrib);
    eltAttrib = new Element("HRO_NODESKEL");
    eltAttrib.addContent(new CDATA("-1"));
    eltRule.addContent(eltAttrib);
    eltAttrib = new Element("HRO_NODEDEST");
    eltAttrib.addContent(new CDATA("-1"));
    eltRule.addContent(eltAttrib);
    eltAttrib = new Element("HRO_PATH");
    eltAttrib.addContent(new CDATA(""));
    eltRule.addContent(eltAttrib);
    eltAttrib = new Element("HRO_TRUNCPATH");
    eltAttrib.addContent(new CDATA("0"));
    eltRule.addContent(eltAttrib);
    eltAttrib = new Element("HRO_SEPPATH");
    eltAttrib.addContent(new CDATA("\\"));
    eltRule.addContent(eltAttrib);
    eltAttrib = new Element("HRO_DBNAME");
    eltAttrib.addContent(new CDATA(this._dbHds.getDBName()));
    eltRule.addContent(eltAttrib);
    eltAttrib = new Element("HRO_TABLENAME");
    eltAttrib.addContent(new CDATA(""));
    eltRule.addContent(eltAttrib);
    eltAttrib = new Element("HRO_DATATYPE");
    eltAttrib.addContent(new CDATA("-1"));
    eltAttrib = new Element("HRO_MODE");
    eltAttrib.addContent(new CDATA(""));
    eltAttrib = new Element("HRO_REFDOC");
    eltAttrib.addContent(new CDATA(""));
    eltAttrib = new Element("HRO_PATTERN");
    eltAttrib.addContent(new CDATA("-1"));
    eltRule.addContent(eltAttrib);
    
    eltReturn.addContent(eltRule);
    
    return eltReturn;
  }
  
  private Element getHDSProfilesLst()
  {
    Element eltReturn = new Element("DataTypes");
    try
    {
      prfMngProfileHDS objMngProfileHDS = (prfMngProfileHDS)prfFactory.getMngProfileServiceInstance(hdsTools.getHDSService().getServiceName());
      Vector<prfProfileHDSAPI> vectPrfHDSDATA = objMngProfileHDS.getProfilesHDS(false);
      Vector<prfProfileHDSAPI> vectPrfHDSNODE = objMngProfileHDS.getProfilesHDS(true);
      if (vectPrfHDSDATA.size() > 0) {
        for (int i = 0; i < vectPrfHDSDATA.size(); i++)
        {
          prfProfileHDSAPI objHDSProfile = (prfProfileHDSAPI)vectPrfHDSDATA.get(i);
          Element eltDataType = new Element("DataType");
          
          Element eltAttr = new Element("DKEY");
          eltAttr.addContent(new CDATA(String.valueOf(objHDSProfile.profileService().getId())));
          eltDataType.addContent(eltAttr);
          
          eltAttr = new Element("NAME");
          eltAttr.addContent(new CDATA(objHDSProfile.profileService().getPrfServProfileCode()));
          eltDataType.addContent(eltAttr);
          
          eltAttr = new Element("LABEL");
          eltAttr.addContent(new CDATA(ESATools.translate(objHDSProfile.getProfile().profile().getProfileLabel())));
          eltDataType.addContent(eltAttr);
          
          eltAttr = new Element("ATTR_DBNAME");
          eltAttr.addContent(new CDATA(objHDSProfile.getProfile().profile().getProfileDBName()));
          eltDataType.addContent(eltAttr);
          
          eltAttr = new Element("ATTR_TABLENAME");
          
          String sTBName = objHDSProfile.getProfileServiceTBName();
          eltAttr.addContent(new CDATA(sTBName));
          eltDataType.addContent(eltAttr);
          
          eltAttr = new Element("CATEGORY");
          eltAttr.addContent(new CDATA(objHDSProfile.profileService().getPrfServType()));
          eltDataType.addContent(eltAttr);
          eltReturn.addContent(eltDataType);
        }
      }
      if (vectPrfHDSNODE.size() > 0) {
        for (int i = 0; i < vectPrfHDSNODE.size(); i++)
        {
          prfProfileHDSAPI objHDSProfile = (prfProfileHDSAPI)vectPrfHDSNODE.get(i);
          Element eltDataType = new Element("DataType");
          
          Element eltAttr = new Element("DKEY");
          eltAttr.addContent(new CDATA(String.valueOf(objHDSProfile.profileService().getId())));
          eltDataType.addContent(eltAttr);
          
          eltAttr = new Element("NAME");
          eltAttr.addContent(new CDATA(objHDSProfile.profileService().getPrfServProfileCode()));
          eltDataType.addContent(eltAttr);
          
          eltAttr = new Element("LABEL");
          eltAttr.addContent(new CDATA(ESATools.translate(objHDSProfile.getProfile().profile().getProfileLabel())));
          eltDataType.addContent(eltAttr);
          
          eltAttr = new Element("ATTR_DBNAME");
          eltAttr.addContent(new CDATA(objHDSProfile.getProfile().profile().getProfileDBName()));
          eltDataType.addContent(eltAttr);
          
          eltAttr = new Element("ATTR_TABLENAME");
          
          String sTBName = objHDSProfile.getProfileServiceTBName();
          eltAttr.addContent(new CDATA(sTBName));
          eltDataType.addContent(eltAttr);
          
          eltAttr = new Element("CATEGORY");
          eltAttr.addContent(new CDATA(objHDSProfile.profileService().getPrfServType()));
          eltDataType.addContent(eltAttr);
          eltReturn.addContent(eltDataType);
        }
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return eltReturn;
  }
  
  private Element getPatternLst()
  {
    Element eltReturn = new Element("Patterns");
    try
    {
		String usercode = CurrentESSession.getUserCode();
		JSONArray patternList = new TreeBuilder().getAllPatternList(usercode).getJSONArray("d");
		if(patternList.length() > 0) {
			for (int i = 0; i < patternList.length(); i++) {
				JSONObject pattern = patternList.getJSONObject(i);
				Element eltDataType = new Element("Pattern");
				
				Element eltAttr = new Element("DKEY");
		        eltAttr.addContent(new CDATA(String.valueOf(pattern.get("PatternId"))));
		        eltDataType.addContent(eltAttr);
		        
		        eltAttr = new Element("NAME");
		        eltAttr.addContent(new CDATA(String.valueOf(pattern.get("Name"))));
		        eltDataType.addContent(eltAttr);
	
		        eltReturn.addContent(eltDataType);
			}
		}
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return eltReturn;
  }
  
  public Element deleteRule(long lRuleDkey)
  {
    Element eltReturn = eltReturn(-1, null);
    
    boolean bAutoCommit = setAutoCommit(false);
    String sQry = "DELETE FROM HDSRULESOBJ WHERE HRO_DKEY = " + String.valueOf(lRuleDkey);
    
    clsStaticData.tra.debug("deleteRule query : " + sQry);
    try
    {
      if (this._dbHds.execModify(sQry) > 0)
      {
        eltReturn = eltReturn(0, null);
        commit(true);
      }
      else
      {
        commit(false);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
      eltReturn = eltReturn(-1, null);
    }
    finally
    {
      setAutoCommit(bAutoCommit);
    }
    return eltReturn;
  }
  
  public String getNodePath(long lNodeId)
  {
    String sReturn = "";
    if (lNodeId != -1L)
    {
      hdsNode node = null;
      try
      {
        node = new hdsNode(lNodeId, this._dbSys, this._dbHds, this._sUserCode, getTrVw().getClauseRight());
        sReturn = node.getPathFromRoot(this._hdsParamsObj.getTranslate());
        if (sReturn.length() > 0) {
          sReturn = sReturn + "/";
        }
        if (this._hdsParamsObj.getTranslate()) {
          sReturn = sReturn + ESATools.translate(node.SystAttr().Name());
        } else {
          sReturn = sReturn + node.SystAttr().Name();
        }
      }
      catch (Exception e)
      {
        e.printStackTrace();
      }
      finally
      {
        hdsNode.closeNodeCnx(node);
      }
    }
    return sReturn;
  }
  
  private Element getRule(long lRuleDkey)
  {
    Element eltReturn = eltReturn(-1, null);
    ResultSet rs = null;
    
    String sQry = "SELECT HRO_NAME, HRO_SQLRULE, HRO_NODENAME, HRO_NODESKEL, HRO_NODEDEST, HRO_PATH, HRO_TRUNCPATH, HRO_SEPPATH, HRO_DBNAME, HRO_TABLENAME, HRO_DATATYPE, HRO_MODE, HRO_REFDOC, HRO_PATTERN FROM HDSRULESOBJ WHERE HRO_DKEY = ?";
    
    clsStaticData.tra.debug("getRule query : " + sQry);
    try
    {
      List<DBUtil.Field> vFieldsWhere = new Vector();
      vFieldsWhere.add(new DBUtil.Field("HRO_DKEY", Long.valueOf(lRuleDkey), 2));
      rs = this._dbHds.execQueryPrepareStatement("HDSRULESOBJ", sQry, vFieldsWhere);
      if ((rs != null) && 
        (rs.next()))
      {
        eltReturn = new Element("hdsRulesObj");
        Element eltRule = new Element("Rule");
        
        String sName = rs.getString("HRO_NAME");
        Element eltAttrib = new Element("HRO_NAME");
        eltAttrib.addContent(new CDATA(ESATools.translate(sName)));
        eltRule.addContent(eltAttrib);
        eltAttrib = new Element("HRO_NAMECode");
        eltAttrib.addContent(new CDATA(sName));
        eltRule.addContent(eltAttrib);
        eltAttrib = new Element("HRO_SQLRULE");
        eltAttrib.addContent(new CDATA(rs.getString("HRO_SQLRULE")));
        eltRule.addContent(eltAttrib);
        String sNodeName = rs.getString("HRO_NODENAME");
        StringBuffer sbRes = new StringBuffer();
        StringBuffer sbInterpreterB = new StringBuffer();
        StringBuffer sbInterpreterM = new StringBuffer();
        StringBuffer sbInterpreterE = new StringBuffer();
        getTextInterpreter(sNodeName, sbInterpreterB, sbInterpreterM, sbInterpreterE, sbRes);
        eltAttrib = new Element("HRO_NODENAME");
        
        Element eltNodeName = new Element("NodeName");
        Element eltInterpreterB = new Element("InterpreterB");
        Element eltInterpreterM = new Element("InterpreterM");
        Element eltInterpreterE = new Element("InterpreterE");
        eltNodeName.addContent(new CDATA(sbRes.toString()));
        eltInterpreterB.addContent(new CDATA(sbInterpreterB.toString()));
        eltInterpreterM.addContent(new CDATA(sbInterpreterM.toString()));
        eltInterpreterE.addContent(new CDATA(sbInterpreterE.toString()));
        eltAttrib.addContent(eltNodeName);
        eltAttrib.addContent(eltInterpreterB);
        eltAttrib.addContent(eltInterpreterM);
        eltAttrib.addContent(eltInterpreterE);
        eltRule.addContent(eltAttrib);
        eltAttrib = new Element("HRO_NODESKEL");
        eltAttrib.addContent(new CDATA(rs.getString("HRO_NODESKEL")));
        eltRule.addContent(eltAttrib);
        
        eltAttrib = new Element("NODESKELPATH");
        eltAttrib.addContent(new CDATA(getNodePath(rs.getLong("HRO_NODESKEL"))));
        eltRule.addContent(eltAttrib);
        eltAttrib = new Element("HRO_NODEDEST");
        eltAttrib.addContent(new CDATA(rs.getString("HRO_NODEDEST")));
        eltRule.addContent(eltAttrib);
        
        eltAttrib = new Element("NODEDESTPATH");
        eltAttrib.addContent(new CDATA(getNodePath(rs.getLong("HRO_NODEDEST"))));
        eltRule.addContent(eltAttrib);
        
        String sPath = rs.getString("HRO_PATH");
        eltAttrib = new Element("HRO_PATH");
        StringBuffer sbSubPath = new StringBuffer();
        StringBuffer sbEltName = new StringBuffer();
        StringBuffer sbInterpreterSubPathB = new StringBuffer();
        StringBuffer sbInterpreterSubPathM = new StringBuffer();
        StringBuffer sbInterpreterSubPathE = new StringBuffer();
        StringBuffer sbInterpreterEltNameB = new StringBuffer();
        StringBuffer sbInterpreterEltNameM = new StringBuffer();
        StringBuffer sbInterpreterEltNameE = new StringBuffer();
        getSubPathEltNameInterpreter(sPath, sbSubPath, sbEltName, sbInterpreterSubPathB, sbInterpreterSubPathM, sbInterpreterSubPathE, sbInterpreterEltNameB, sbInterpreterEltNameM, sbInterpreterEltNameE);
        
        Element eltSubPath = new Element("SubPath");
        Element eltSubPathInterpreterB = new Element("SubPathInterpreterB");
        Element eltSubPathInterpreterM = new Element("SubPathInterpreterM");
        Element eltSubPathInterpreterE = new Element("SubPathInterpreterE");
        Element eltEltName = new Element("EltName");
        Element eltEltNameInterpreterB = new Element("EltNameInterpreterB");
        Element eltEltNameInterpreterM = new Element("EltNameInterpreterM");
        Element eltEltNameInterpreterE = new Element("EltNameInterpreterE");
        eltSubPath.addContent(new CDATA(sbSubPath.toString()));
        eltSubPathInterpreterB.addContent(new CDATA(sbInterpreterSubPathB.toString()));
        eltSubPathInterpreterM.addContent(new CDATA(sbInterpreterSubPathM.toString()));
        eltSubPathInterpreterE.addContent(new CDATA(sbInterpreterSubPathE.toString()));
        eltEltName.addContent(new CDATA(sbEltName.toString()));
        eltEltNameInterpreterB.addContent(new CDATA(sbInterpreterEltNameB.toString()));
        eltEltNameInterpreterM.addContent(new CDATA(sbInterpreterEltNameM.toString()));
        eltEltNameInterpreterE.addContent(new CDATA(sbInterpreterEltNameE.toString()));
        eltAttrib.addContent(eltSubPath);
        eltAttrib.addContent(eltSubPathInterpreterB);
        eltAttrib.addContent(eltSubPathInterpreterM);
        eltAttrib.addContent(eltSubPathInterpreterE);
        eltAttrib.addContent(eltEltName);
        eltAttrib.addContent(eltEltNameInterpreterB);
        eltAttrib.addContent(eltEltNameInterpreterM);
        eltAttrib.addContent(eltEltNameInterpreterE);
        eltRule.addContent(eltAttrib);
        eltAttrib = new Element("HRO_TRUNCPATH");
        eltAttrib.addContent(new CDATA(rs.getString("HRO_TRUNCPATH")));
        eltRule.addContent(eltAttrib);
        eltAttrib = new Element("HRO_SEPPATH");
        eltAttrib.addContent(new CDATA(rs.getString("HRO_SEPPATH")));
        eltRule.addContent(eltAttrib);
        eltAttrib = new Element("HRO_DBNAME");
        eltAttrib.addContent(new CDATA(rs.getString("HRO_DBNAME")));
        eltRule.addContent(eltAttrib);
        eltAttrib = new Element("HRO_TABLENAME");
        eltAttrib.addContent(new CDATA(rs.getString("HRO_TABLENAME")));
        eltRule.addContent(eltAttrib);
        eltAttrib = new Element("HRO_DATATYPE");
        eltAttrib.addContent(new CDATA(rs.getString("HRO_DATATYPE")));
        eltRule.addContent(eltAttrib);
        eltAttrib = new Element("HRO_MODE");
        eltAttrib.addContent(new CDATA(rs.getString("HRO_MODE")));
        eltRule.addContent(eltAttrib);
        eltAttrib = new Element("HRO_REFDOC");
        eltAttrib.addContent(new CDATA(rs.getString("HRO_REFDOC")));
        eltAttrib = new Element("HRO_PATTERN");
        eltAttrib.addContent(new CDATA(rs.getString("HRO_PATTERN")));
        eltRule.addContent(eltAttrib);
        
        eltReturn.addContent(eltRule);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      DBUtil.closeRS(rs);
    }
    return eltReturn;
  }
  
  public Element listRules(String sTableName, String sDataType)
  {
    Element eltReturn = eltReturn(-1, null);
    ResultSet rs = null;
    List<DBUtil.Field> vFieldsWhere = new Vector();
    String sQry = "SELECT HRO_DKEY, HRO_NAME, HRO_DBNAME, HRO_TABLENAME, HRO_MODE, HRO_DATATYPE FROM HDSRULESOBJ";
    if ((sTableName != null) || (sDataType != null))
    {
      sQry = sQry + " WHERE ";
      String sAND = "";
      if (sTableName != null)
      {
        sQry = sQry + "HRO_TABLENAME = ?";
        sAND = " AND ";
        vFieldsWhere.add(new DBUtil.Field("HRO_TABLENAME", sTableName));
      }
      if (sDataType != null)
      {
        sQry = sQry + sAND + "HRO_DATATYPE" + " = ?";
        vFieldsWhere.add(new DBUtil.Field("HRO_DATATYPE", sDataType, 2));
      }
    }
    sQry = sQry + " ORDER BY HRO_NAME ASC";
    try
    {
      rs = this._dbHds.execQueryPrepareStatement("HDSRULESOBJ", sQry, vFieldsWhere);
      eltReturn = new Element("hdsRulesObj");
      if (rs != null) {
        while (rs.next())
        {
          Element eltRule = new Element("Rule");
          
          Element eltAttrib = new Element("HRO_DKEY");
          eltAttrib.addContent(new CDATA(rs.getString("HRO_DKEY")));
          eltRule.addContent(eltAttrib);
          String sName = rs.getString("HRO_NAME");
          
          eltAttrib = new Element("HRO_NAME");
          eltAttrib.addContent(new CDATA(ESATools.translate(sName)));
          eltRule.addContent(eltAttrib);
          eltAttrib = new Element("HRO_NAMECode");
          eltAttrib.addContent(new CDATA(sName));
          eltRule.addContent(eltAttrib);
          
          eltReturn.addContent(eltRule);
        }
      }
      eltReturn.addContent(getProfiles());
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      DBUtil.closeRS(rs);
    }
    return eltReturn;
  }
  
  public Element putObject(String sDBNameArg, String sTableNameArg, String sObjectIdArg, long lDataTypeArg, String sModeArg, boolean bDetachObj)
  {
    return putObject(sDBNameArg, sTableNameArg, sObjectIdArg, lDataTypeArg, sModeArg, bDetachObj, null);
  }
  
  public Element putObject(String sDBNameArg, String sTableNameArg, String sObjectIdArg, String sHDSProfileIdArg, String sModeArg, boolean bDetachObj, String sLibelle)
  {
    prfProfileHDSAPI objHDSProfile = null;
    try
    {
      objHDSProfile = (prfProfileHDSAPI)prfFactory.getProfileServiceAPIInstance(hdsTools.getHDSService().getServiceName(), sHDSProfileIdArg);
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return putObject(sDBNameArg, sTableNameArg, sObjectIdArg, objHDSProfile, sModeArg, bDetachObj, sLibelle);
  }
  
  public Element putObject(String sDBNameArg, String sTableNameArg, String sObjectIdArg, long lHDSProfileIdArg, String sModeArg, boolean bDetachObj, String sLibelle)
  {
    prfProfileHDSAPI objHDSProfile = null;
    try
    {
      objHDSProfile = (prfProfileHDSAPI)prfFactory.getProfileServiceAPIInstance(lHDSProfileIdArg, hdsTools.getHDSService().getServiceName());
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return putObject(sDBNameArg, sTableNameArg, sObjectIdArg, objHDSProfile, sModeArg, bDetachObj, sLibelle);
  }
  
  public Element putObject(String sDBNameArg, String sTableNameArg, String sObjectIdArg, prfProfileHDSAPI objHDSProfileArg, String sModeArg, boolean bDetachObj, String sLibelle)
  {
    Element eltReturn = eltReturn(-1, null);
    long lProfileId = -1L;
    
    boolean bDoDetachObj = bDetachObj;
    lProfileId = objHDSProfileArg.profileService().getId();
    List<DBUtil.Field> vFieldsWhere = new Vector();
    if (((sTableNameArg != null) && (!sTableNameArg.equals(""))) || (lProfileId != -1L))
    {
      ResultSet rs = null;
      String sDBName;
      if ((sDBNameArg == null) || (sDBNameArg.equals(""))) {
        sDBName = this._dbHds.getDBName();
      } else {
        sDBName = sDBNameArg;
      }
      String sQry = "SELECT HRO_DKEY, HRO_SQLRULE, HRO_NODENAME, HRO_NODESKEL, HRO_NODEDEST, HRO_PATH, HRO_TRUNCPATH, HRO_SEPPATH, HRO_NAME FROM HDSRULESOBJ WHERE ((HRO_DBNAME = ?";
      
      vFieldsWhere.add(new DBUtil.Field("HRO_DBNAME", sDBName));
      if ((sTableNameArg != null) && (!sTableNameArg.equals("")))
      {
        sQry = sQry + " AND HRO_TABLENAME = ?";
        
        vFieldsWhere.add(new DBUtil.Field("HRO_TABLENAME", sTableNameArg));
      }
      if (lProfileId != -1L)
      {
        sQry = sQry + " AND HRO_DATATYPE = ?";
        
        vFieldsWhere.add(new DBUtil.Field("HRO_DATATYPE", Long.valueOf(lProfileId), 2));
      }
      sQry = sQry + ") OR (HRO_DBNAME = ? AND (HRO_TABLENAME = '' OR HRO_TABLENAME IS NULL) AND HRO_DATATYPE = -1))";
      
      vFieldsWhere.add(new DBUtil.Field("HRO_DBNAME", this._dbHds.getDBName()));
      if ((sModeArg != null) && (!sModeArg.equals("")))
      {
        if (sModeArg.equals("DocMask"))
        {
          sQry = sQry + " AND (HRO_MODE = 'DocMask')";
        }
        else
        {
          sQry = sQry + " AND (HRO_MODE = ? OR HRO_MODE = '' OR HRO_MODE IS NULL)";
          
          vFieldsWhere.add(new DBUtil.Field("HRO_MODE", sModeArg));
        }
      }
      else {
        sQry = sQry + " AND (HRO_MODE <> 'DocMask' OR HRO_MODE IS NULL)";
      }
      sQry = sQry + " ORDER BY HRO_NAME ASC";
      clsStaticData.tra.debug("putObject query : " + sQry);
      try
      {
        boolean bPut = false;
        boolean bHasRule = false;
        boolean bGo = true;
        
        rs = this._dbHds.execQueryPrepareStatement("HDSRULESOBJ", sQry, vFieldsWhere);
        if (rs != null)
        {
          while ((rs.next()) && (bGo))
          {
            Vector<structInterpret> vectStructInterpreter = new Vector();
            boolean bRule = verifyRule(rs.getString("HRO_SQLRULE"), rs.getString("HRO_NODENAME"), sDBName, sTableNameArg, sObjectIdArg, rs.getString("HRO_PATH"), vectStructInterpreter, sLibelle, rs.getString("HRO_SEPPATH"));
            if (bRule)
            {
              bHasRule = true;
              if (bDoDetachObj)
              {
                detachObj(objHDSProfileArg.prfDBName(), objHDSProfileArg.profileService().getPrfServProfileCode(), sObjectIdArg);
                
                bDoDetachObj = false;
              }
              int iVectStructInterSize = vectStructInterpreter.size();
              
              HashMap<String, String> hshAlreadyDone = new HashMap();
              for (int iStructInterSize = 0; iStructInterSize < iVectStructInterSize; iStructInterSize++)
              {
                structInterpret objStructInter = (structInterpret)vectStructInterpreter.get(iStructInterSize);
                while (objStructInter.hasMoreElements())
                {
                  Expression[] exps = objStructInter.nextElement();
                  String sKeyPath = exps[0].getValue() + "~" + exps[1].getValue() + "~" + exps[2].getValue();
                  if (!hshAlreadyDone.containsKey(sKeyPath))
                  {
                    String sNodePathVal = "";
                    String sNodeNameVal = "";
                    String sNodeFullPathName = exps[0].getValue();
                    if ((sNodeFullPathName != null) && (sNodeFullPathName.length() > 0))
                    {
                      int idx = sNodeFullPathName.lastIndexOf(rs.getString("HRO_SEPPATH"));
                      if (idx != -1)
                      {
                        sNodePathVal = sNodeFullPathName.substring(0, idx);
                        sNodeNameVal = sNodeFullPathName.substring(idx + 1);
                      }
                      else
                      {
                        sNodePathVal = "";
                        sNodeNameVal = sNodeFullPathName;
                      }
                      if (sNodeNameVal != null && !sNodeNameVal.equals(""))
                      {
                        String sNodeNameValueCode = null;
                        Hashtable<String, String> htFolderRec = null;
                        String[] aFolders;
                        if (objStructInter.getExpValueCode() != null)
                        {
                          Vector<Cell> vCells = objStructInter.getExpValueCode()[0].getCells();
                          aFolders = sNodePathVal.split("/");
                          for (Cell cell : vCells)
                          {
                            String folderName = cell.getFieldName();
                            String sValueCode = (String)cell.getFieldValue();
                            for (int i = 0; i < aFolders.length; i++)
                            {
                              htFolderRec = new Hashtable();
                              if (folderName.equalsIgnoreCase(aFolders[i])) {
                                htFolderRec.put(folderName, sValueCode);
                              }
                            }
                            if (folderName.equalsIgnoreCase(sNodeNameVal)) {
                              sNodeNameValueCode = sValueCode;
                            }
                          }
                        }
                        long lNodeIdDest = getNodeIdFromPath(rs.getLong("HRO_NODEDEST"), sNodePathVal, rs.getString("HRO_SEPPATH"), htFolderRec);
                        if (putObj(sNodeNameVal, exps[2].getValue(), ESDB.toURI(sDBName, sTableNameArg, sObjectIdArg), rs.getLong("HRO_NODESKEL"), lNodeIdDest, exps[1].getValue(), rs.getString("HRO_SEPPATH"), rs.getLong("HRO_TRUNCPATH") == 1L, objHDSProfileArg, sNodeNameValueCode, htFolderRec)) {
                          bPut = true;
                        }
                      }
                      else
                      {
                        clsStaticData.tra.info("Error HDS rule : Empty node name.");
                      }
                    }
                    hshAlreadyDone.put(sKeyPath, String.valueOf(true));
                  }
                }
              }
            }
            if ((bPut) && (hdsTools.hdsAPIParams.isOnlyOneRule())) {
              bGo = false;
            }
          }
          if (bPut) {
            eltReturn = eltReturn(0, null);
          } else if (!bHasRule) {
            eltReturn = eltReturn(0, null);
          }
        }
      }
      catch (Exception e)
      {
        e.printStackTrace();
      }
      finally
      {
        DBUtil.closeRS(rs);
      }
    }
    else
    {
      eltReturn = eltReturn(1, "NULL TableName or NULL DataType");
    }
    return eltReturn;
  }
  
  public String interpretString(String sString, ResultSet rs, TableDesc tdesc)
  {
    String sReturn = sString;
    Expression[] sRet = interpretStringMulti(sString, rs, tdesc);
    if (sRet.length > 0) {
      sReturn = sRet[0].getValue();
    }
    return sReturn;
  }
  
  private Expression[] interpretStringMulti(String sString, ResultSet rs, TableDesc tdesc)
  {
    Vector<Expression> vectReturn = new Vector();
    
    String sValue = sString;
    try
    {
      if ((sValue != null) && (sValue.length() > 0))
      {
        Template tmpl = new Template();
        
        sValue = tmpl.fillParams(sValue);
        try
        {
          sValue = tmpl.fillParamsSession(sValue);
        }
        catch (Exception e)
        {
          e.printStackTrace();
        }
        String sLang = CurrentESSession.getPreferedUserLanguage();
        sValue = tmpl.translate(sValue, sLang);
        if (sValue.startsWith("interpret:"))
        {
          Interpreter interpreter = new Interpreter();
          sValue = interpreter.interpret(sValue.substring("interpret:".length()), rs);
        }
        else if (sValue.startsWith("interpretLk:"))
        {
          Interpreter interpreter = new Interpreter();
          sValue = interpreter.interpret(sValue.substring("interpretLk:".length()), rs, tdesc);
        }
        else if (sValue.startsWith("class["))
        {
          int idx = sValue.indexOf("]");
          if (idx != -1)
          {
            ACInterpreter interpret = getInterpreter(sValue.substring("class[".length(), idx));
            if (interpret != null) {
              sValue = interpret.interpretCode(sValue.substring(idx + "]".length()), rs);
            }
          }
        }
        else if (sValue.startsWith("class{"))
        {
          int idx = sValue.indexOf("}");
          if (idx != -1)
          {
            ACInterpreter interpret = getInterpreter(sValue.substring("class{".length(), idx));
            if (interpret != null)
            {
              Expression[] vectMulti = interpret.interpretCodeMulti(sValue.substring(idx + "}".length()), rs, tdesc);
              for (int iVM = 0; iVM < vectMulti.length; iVM++) {
                vectReturn.add(vectMulti[iVM]);
              }
            }
          }
        }
        else if (sValue.startsWith("nointer:"))
        {
          sValue = sValue.substring("nointer:".length());
        }
        else if (!sValue.startsWith("java:"))
        {
          sValue = getNodeNameDin(rs, sValue);
        }
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    if (vectReturn.size() == 0)
    {
      Expression exp = new Expression();
      exp.setValue(sValue);
      vectReturn.add(exp);
    }
    return (Expression[])vectReturn.toArray(new Expression[vectReturn.size()]);
  }
  
  private String getSubPath(String sPath)
  {
    String sReturn = "";
    if ((sPath != null) && (sPath.length() > 0))
    {
      int idxPath = sPath.indexOf("SubPath=");
      int idxObjName = sPath.indexOf("EltName=");
      if (idxPath != -1)
      {
        if (idxObjName != -1)
        {
          if (idxObjName > idxPath) {
            sReturn = sPath.substring(idxPath + "SubPath=".length(), idxObjName);
          } else {
            sReturn = sPath.substring(idxPath + "SubPath=".length());
          }
        }
        else {
          sReturn = sPath.substring(idxPath + "SubPath=".length());
        }
      }
      else if (idxObjName == -1) {
        sReturn = sPath;
      }
    }
    return sReturn;
  }
  
  private String getEltName(String sPath)
  {
    String sReturn = "";
    if ((sPath != null) && (sPath.length() > 0))
    {
      int idxPath = sPath.indexOf("SubPath=");
      int idxObjName = sPath.indexOf("EltName=");
      if (idxObjName != -1) {
        if (idxPath != -1)
        {
          if (idxObjName > idxPath) {
            sReturn = sPath.substring(idxObjName + "EltName=".length());
          } else {
            sReturn = sPath.substring(idxObjName + "EltName=".length(), idxPath);
          }
        }
        else {
          sReturn = sPath.substring(idxObjName + "EltName=".length());
        }
      }
    }
    return sReturn;
  }
  
  private void getTextInterpreter(String sText, StringBuffer sbInterpreterB, StringBuffer sbInterpreterM, StringBuffer sbInterpreterE, StringBuffer sbText)
  {
    sbInterpreterB.setLength(0);
    sbInterpreterM.setLength(0);
    sbInterpreterE.setLength(0);
    if ((sText != null) && (!sText.equals(""))) {
      if (sText.startsWith("interpret:"))
      {
        sbInterpreterB.append("interpret:");
        sbText.append(sText.substring("interpret:".length()));
      }
      else if (sText.startsWith("interpretLk:"))
      {
        sbInterpreterB.append("interpretLk:");
        sbText.append(sText.substring("interpretLk:".length()));
      }
      else if (sText.startsWith("class["))
      {
        int idx = sText.indexOf("]");
        if (idx != -1)
        {
          sbInterpreterB.append("class[");
          sbInterpreterM.append(sText.substring("class[".length(), idx));
          sbInterpreterE.append("]");
          sbText.append(sText.substring(idx + "]".length()));
        }
      }
      else if (sText.startsWith("class{"))
      {
        int idx = sText.indexOf("}");
        if (idx != -1)
        {
          sbInterpreterB.append("class{");
          sbInterpreterM.append(sText.substring("class{".length(), idx));
          sbInterpreterE.append("}");
          sbText.append(sText.substring(idx + "}".length()));
        }
      }
      else if (sText.startsWith("nointer:"))
      {
        sbInterpreterB.append("nointer:");
        sbText.append(sText.substring("nointer:".length()));
      }
      else if (sText.startsWith("java:"))
      {
        sbInterpreterB.append("java:");
        sbText.append(sText.substring("java:".length()));
      }
      else
      {
        sbText.append(sText);
      }
    }
  }
  
  private void getSubPathEltNameInterpreter(String sPathValue, StringBuffer sbSubPath, StringBuffer sbEltName, StringBuffer sbInterpreterSubPathB, StringBuffer sbInterpreterSubPathM, StringBuffer sbInterpreterSubPathE, StringBuffer sbInterpreterEltNameB, StringBuffer sbInterpreterEltNameM, StringBuffer sbInterpreterEltNameE)
  {
    StringBuffer sbRes = new StringBuffer();
    StringBuffer sbInterpreterB = new StringBuffer();
    StringBuffer sbInterpreterM = new StringBuffer();
    StringBuffer sbInterpreterE = new StringBuffer();
    
    sbInterpreterSubPathB.setLength(0);
    sbInterpreterSubPathM.setLength(0);
    sbInterpreterSubPathE.setLength(0);
    sbInterpreterEltNameB.setLength(0);
    sbInterpreterEltNameM.setLength(0);
    sbInterpreterEltNameE.setLength(0);
    if ((sPathValue != null) && (!sPathValue.equals("")))
    {
      getTextInterpreter(sPathValue, sbInterpreterB, sbInterpreterM, sbInterpreterE, sbRes);
      String sSubPath = getSubPath(sbRes.toString());
      String sEltName = getEltName(sbRes.toString());
      getTextInterpreter(sSubPath, sbInterpreterSubPathB, sbInterpreterSubPathM, sbInterpreterSubPathE, sbSubPath);
      if (sbInterpreterSubPathB.length() == 0)
      {
        sbInterpreterSubPathB.append(sbInterpreterB);
        sbInterpreterSubPathM.append(sbInterpreterM);
        sbInterpreterSubPathE.append(sbInterpreterE);
      }
      getTextInterpreter(sEltName, sbInterpreterEltNameB, sbInterpreterEltNameM, sbInterpreterEltNameE, sbEltName);
      if (sbInterpreterEltNameB.length() == 0)
      {
        sbInterpreterEltNameB.append(sbInterpreterB);
        sbInterpreterEltNameM.append(sbInterpreterM);
        sbInterpreterEltNameE.append(sbInterpreterE);
      }
    }
  }
  
  private void interpretPathAndObjName(String sPathValue, String sDefaultObjName, String sLibelle, structInterpret objInter, ResultSet rs, TableDesc tdesc)
  {
    StringBuffer sbSubPath = new StringBuffer();
    StringBuffer sbEltName = new StringBuffer();
    
    StringBuffer sbInterpreterSubPathB = new StringBuffer();
    StringBuffer sbInterpreterSubPathM = new StringBuffer();
    StringBuffer sbInterpreterSubPathE = new StringBuffer();
    StringBuffer sbInterpreterEltNameB = new StringBuffer();
    StringBuffer sbInterpreterEltNameM = new StringBuffer();
    StringBuffer sbInterpreterEltNameE = new StringBuffer();
    getSubPathEltNameInterpreter(sPathValue, sbSubPath, sbEltName, sbInterpreterSubPathB, sbInterpreterSubPathM, sbInterpreterSubPathE, sbInterpreterEltNameB, sbInterpreterEltNameM, sbInterpreterEltNameE);
    if (sbSubPath.length() > 0)
    {
      String sText = sbInterpreterSubPathB.toString() + sbInterpreterSubPathM.toString() + sbInterpreterSubPathE.toString() + sbSubPath.toString();
      Expression[] sRes = interpretStringMulti(sText, rs, tdesc);
      if (sRes.length > 0)
      {
        objInter.setExpSubPath(sRes);
      }
      else
      {
        sRes = new Expression[1];
        sRes[0] = new Expression();
        sRes[0].setValue("");
        objInter.setExpSubPath(sRes);
      }
    }
    else
    {
      Expression[] sRes = new Expression[1];
      sRes[0] = new Expression();
      sRes[0].setValue("");
      objInter.setExpSubPath(sRes);
    }
    if ((sLibelle != null) && (sLibelle.length() > 0))
    {
      Expression[] sRes = new Expression[1];
      sRes[0] = new Expression();
      sRes[0].setValue(sLibelle);
      
      objInter.setExpEltName(sRes);
    }
    else if (sbEltName.length() > 0)
    {
      String sText = sbInterpreterEltNameB.toString() + sbInterpreterEltNameM.toString() + sbInterpreterEltNameE.toString() + sbEltName.toString();
      Expression[] sRes = interpretStringMulti(sText, rs, tdesc);
      if (sRes.length > 0)
      {
        objInter.setExpEltName(sRes);
      }
      else
      {
        sRes[0] = new Expression();
        sRes[0].setValue(sDefaultObjName);
        objInter.setExpEltName(sRes);
      }
    }
    else
    {
      Expression[] sRes = new Expression[1];
      sRes[0] = new Expression();
      sRes[0].setValue(sDefaultObjName);
      objInter.setExpEltName(sRes);
    }
  }
  
  private boolean detachObj(String sDBNameArg, String sTableNameArg, String sObjectIdArg)
  {
    boolean bReturn = false;
    try
    {
      Vector<DBUtil.Field> vwherefields = new Vector();
      vwherefields.add(new DBUtil.Field("OBJ_DBNAME", sDBNameArg));
      vwherefields.add(new DBUtil.Field("OBJ_TABLENAME", sTableNameArg));
      vwherefields.add(new DBUtil.Field("OBJ_DKEY", Long.valueOf(sObjectIdArg), 2));
      
      ESPRF prfURI = (ESPRF)URISolver.resolve(ESPRF.toURI(this._dbHds.getDBName(), sTableNameArg, sObjectIdArg));
      HDSEventLogger.getInstance().logDeleteObject(prfURI, this._dbHds);
      
      clsStaticData.tra.debug("detachObj query : DELETE FROM HDSDATALST WHERE OBJ_DBNAME = '" + sDBNameArg + "' AND " + "OBJ_TABLENAME" + " = '" + sTableNameArg + "' AND " + "OBJ_DKEY" + " = " + sObjectIdArg);
      if (this._dbHds.execDeletePrepareStatement("HDSDATALST", vwherefields) > 0) {
        bReturn = true;
      }
    }
    catch (Exception e)
    {
      bReturn = false;
      e.printStackTrace();
    }
    return bReturn;
  }
  
  private synchronized long getNodeIdFromPath(long lNodeDest, String sPath, String sSepPath)
  {
    return getNodeIdFromPath(lNodeDest, sPath, sSepPath, null);
  }
  
  private synchronized long getNodeIdFromPath(long lNodeDest, String sPath, String sSepPath, Hashtable<String, String> htRecXml)
  {
    long lReturn = -1L;
    boolean bRightAddMode = getTrVw().getRightAddMode();
    getTrVw().setRightAddMode(true);
    lReturn = getTrVw().getNodeIdFromPath(lNodeDest, sPath, sSepPath, true, htRecXml);
    getTrVw().setRightAddMode(bRightAddMode);
    if (lReturn == -1L) {
      lReturn = lNodeDest;
    }
    return lReturn;
  }
  
  private boolean verifyRule(String sSqlRule, String sNodeName, String sDBName, String sTableName, String sObjectDkey, String sPathVal, Vector<structInterpret> vectStructInterpreter, String sLibelle, String sSepPath)
  {
    boolean bReturn = false;
    ResultSet rs = null;
    String sUKFieldName = "DKEY";
    String sObjName = ESDB.toURI(sDBName, sTableName, sObjectDkey);
    try
    {
      TableDesc tdesc = new TableDesc(sDBName, sTableName);
      sUKFieldName = tdesc.getUKField();
      String sFieldsLst = tdesc.getAllFieldsOrderByMin();
      String sFirstFieldName = sFieldsLst;
      int idx = sFieldsLst.indexOf(",");
      if (idx != -1)
      {
        sFirstFieldName = sFieldsLst.substring(0, idx);
        sFirstFieldName.toUpperCase();
      }
      List<DBUtil.Field> vFieldsWhere = null;
      boolean bQueryMode;
      String sQry;
      if ((sSqlRule != null) && (sSqlRule.startsWith("[Query]")))
      {
        sQry = sSqlRule.substring(7).replaceAll("#ukvalue#", sObjectDkey);
        bQueryMode = true;
      }
      else
      {
        bQueryMode = false;
        sQry = "SELECT * FROM " + tdesc.getDBTable() + " WHERE (" + sUKFieldName + " = ?" + ")";
        
        vFieldsWhere = new Vector();
        if (tdesc.isNumeric(sUKFieldName)) {
          vFieldsWhere.add(new DBUtil.Field(sUKFieldName, sObjectDkey, 2));
        } else {
          vFieldsWhere.add(new DBUtil.Field(sUKFieldName, sObjectDkey));
        }
        if ((sSqlRule != null) && (!sSqlRule.equals(""))) {
          sQry = sQry + " AND (" + sSqlRule + ")";
        }
      }
      clsStaticData.tra.debug(" verifyRule query : " + sQry);
      
      rs = this._dbHds.execQueryPrepareStatement(tdesc.getDBTable(), sQry, vFieldsWhere);
      if (rs != null) {
        while (rs.next())
        {
          bReturn = true;
          structInterpret objInter = new structInterpret();
          if (bQueryMode) {
            sObjName = interpretString(rs.getString(1), rs, tdesc);
          } else {
            sObjName = interpretString(rs.getString(sFirstFieldName), rs, tdesc);
          }
          String sValueCode = null;
          String sRulePath = sNodeName;
          Expression[] expNodePath = interpretStringMulti(sNodeName, rs, tdesc);
          objInter.setExpNodePath(expNodePath);
          if (sSepPath == null) {
            sSepPath = "/";
          }
          Element eltRecords = new Element("Records");
          Hashtable<String, Vector<String>> htFolderUri = checkLink(tdesc, sRulePath, expNodePath[0].getValue(), sSepPath);
          
          Iterator<String> itFolderNames = htFolderUri.keySet().iterator();
          Expression[] expValueCode = new Expression[1];
          expValueCode[0] = new Expression();
          Vector<Cell> vCells = new Vector();
          while (itFolderNames.hasNext())
          {
            String folderName = (String)itFolderNames.next();
            String[] aFolder = folderName.split("\\.");
            Vector<String> vUri = new Vector();
            vUri = (Vector)htFolderUri.get(folderName);
            for (String sUri : vUri)
            {
              Element eltRecord = new Element("Record");
              eltRecord.setText(sUri);
              eltRecords.addContent(eltRecord);
            }
            sValueCode = ESATools.jdomToXmlString(eltRecords, true);
            Cell cell = new Cell(aFolder[2], sValueCode, false);
            vCells.add(cell);
          }
          expValueCode[0].setCells(vCells);
          objInter.setExpValueCode(expValueCode);
          
          interpretPathAndObjName(sPathVal, sObjName, sLibelle, objInter, rs, tdesc);
          vectStructInterpreter.add(objInter);
        }
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      DBUtil.closeRS(rs);
    }
    return bReturn;
  }
  
  private String getNodeNameDin(ResultSet rs, String sNodeNameArg)
  {
    String sReturn = sNodeNameArg;
    try
    {
      if ((sReturn != null) && (!sReturn.equals("")) && (rs != null))
      {
        int idxB;
        int idxE;
        while (((idxB = sReturn.indexOf("${")) != -1) && ((idxE = sReturn.indexOf("}", idxB)) != -1)) {
          sReturn = sReturn.substring(0, idxB) + rs.getString(sReturn.substring(idxB + 2, idxE).toUpperCase()) + sReturn.substring(idxE + 1);
        }
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return sReturn;
  }
  
  private boolean putObj(String sNodeName, String sObjName, String sObjectURI, long lNodeSkel, long lNodeDest, String sPath, String sSepPath, boolean bTruncPath, prfProfileHDSAPI objHDSProfileArg, String sRecXml, Hashtable<String, String> htRecXml)
  {
    boolean bReturn = false;
    String sCategory = "";
    sCategory = objHDSProfileArg.profileService().getPrfServType();
    long lProfileId = -1L;
    lProfileId = objHDSProfileArg.profileService().getId();
    long lNodeIdAssoc;
    long lNodeIdParent;
    boolean bNodeCreated;
    synchronized (LOCK)
    {
      lNodeIdAssoc = -1L;
      lNodeIdParent = -1L;
      bNodeCreated = false;
      DBLock.RecordLock lock = null;
      try
      {
        lock = DBLock.getInstance(clsStaticData.dPortalDBName).lockRecord(String.valueOf(lNodeDest), sNodeName, "");
        if (sCategory.equals("HDSNODE"))
        {
          lNodeIdParent = getNodeIdPrincipal(sObjectURI, lNodeDest);
          if (lNodeIdParent == -1L) {
            lNodeIdParent = getNodeId(sNodeName, lNodeDest);
          }
        }
        else
        {
          lNodeIdParent = getNodeId(sNodeName, lNodeDest);
        }
        getTrVw().setRightAddMode(lNodeSkel < 0L);
        if (lNodeIdParent == -1L)
        {
          bNodeCreated = true;
          StringBuffer sbMsg = new StringBuffer();
          boolean bFull;
          if ((this._hdsParamsObj.getModeRulesRefNode() == 0) || (this._hdsParamsObj.getModeRulesRefNode() == 3)) {
            bFull = true;
          } else {
            bFull = false;
          }
          lNodeIdParent = getTrVw().addNode(lNodeDest, sNodeName, hdsNodeRight.getFullRight(), lNodeSkel, -1L, -1L, bFull, true, sbMsg, sRecXml);
        }
        else
        {
          bNodeCreated = false;
        }
      }
      catch (Exception e)
      {
        e.printStackTrace();
      }
      finally
      {
        DBLock.unlockRecord(lock);
      }
    }
    if (lNodeIdParent > -1L) {
      if (sCategory.equals("HDSNODE"))
      {
        try
        {
          hdsNode objNode = new hdsNode(lNodeIdParent, this._dbSys, this._dbHds, null, null);
          if (objNode.SystAttr().NodeType() == lProfileId) {
            if (bNodeCreated)
            {
              if (objNode.updateNode(null, null, null, sObjectURI, null, null, sRecXml) == 0) {
                bReturn = true;
              }
            }
            else
            {
              if (objNode.SystAttr().FatherID() != lNodeDest) {
                getTrVw().moveFolder(objNode.SystAttr().NodeID(), lNodeDest);
              }
              if (objNode.updateNode(sNodeName, null, null, sObjectURI, null, null, sRecXml) == 0) {
                bReturn = true;
              }
            }
          }
          hdsNode.closeNodeCnx(objNode);
        }
        catch (Exception e)
        {
          e.printStackTrace();
          bReturn = false;
        }
      }
      else
      {
        String sPrfURI = null;
        if (objHDSProfileArg != null) {
          try
          {
            sPrfURI = objHDSProfileArg.toURI().toString();
          }
          catch (Exception e)
          {
            e.printStackTrace();
          }
        }
        Vector<String> vectSubPaths;
//        if ((sPath == null) || (sPath.length() == 0))
//        {
//          if (lNodeSkel != -1L) {
//            vectSubPaths = getTrVw().getSubPathsFromDfltType(lNodeSkel, lProfileId, sSepPath);
//          } else {
//            vectSubPaths = new Vector();
//          }
////        }
//        else
//        {
          vectSubPaths = new Vector();
          vectSubPaths.add(sPath);
//        }
        int iSizeSubPaths = vectSubPaths.size();
        if (iSizeSubPaths > 0)
        {
          for (int iSubPaths = 0; iSubPaths < iSizeSubPaths; iSubPaths++)
          {
            String sPathTmp = (String)vectSubPaths.get(iSubPaths);
            if (bTruncPath)
            {
              lNodeIdAssoc = getTrVw().getNodeIdFromTruncPath(lNodeIdParent, sPathTmp, sSepPath);
            }
            else if (this._hdsParamsObj.getModeRulesRefNode() > 0)
            {
              boolean bUpdNodeRef;
              if ((this._hdsParamsObj.getModeRulesRefNode() == 2) || (this._hdsParamsObj.getModeRulesRefNode() == 3)) {
                bUpdNodeRef = true;
              } else {
                bUpdNodeRef = false;
              }
              long lNodeRefTest = getTrVw().getNodeIdRefFromPath(lNodeSkel, sPathTmp, sSepPath, bUpdNodeRef, htRecXml);
              if (lNodeRefTest < 0L) {
                clsStaticData.tra.info("Enable to update reference node.");
              }
              lNodeIdAssoc = getTrVw().duplicPath(lNodeIdParent, lNodeSkel, sPathTmp, sSepPath);
              
              lNodeIdAssoc = getNodeIdFromPath(lNodeIdParent, sPathTmp, sSepPath);
            }
            else
            {
              getTrVw().setRightAddMode(true);
              lNodeIdAssoc = getNodeIdFromPath(lNodeIdParent, sPathTmp, sSepPath);
              getTrVw().setRightAddMode(lNodeSkel < 0L);
            }
            if (lNodeIdAssoc != -1L)
            {
              bReturn = true;
              getTrVw().addObjToNode(lNodeIdAssoc, sObjectURI, sPrfURI, sObjName, true);
            }
          }
        }
        else
        {
          bReturn = true;
          getTrVw().addObjectToNode(lNodeIdParent, sObjectURI, sPrfURI, sObjName, lNodeSkel != -1L ? lProfileId : -1L, true, true);
        }
      }
    }
    return bReturn;
  }
  
  private long getNodeIdPrincipal(String sDataURI, long lDestNodeId)
  {
    long lReturn = -1L;
    String sQry = "SELECT DKEY, FATHER_ID FROM HDSNODE WHERE DATA_URI = ?";
    
    sQry = sQry + " ORDER BY DKEY DESC";
    ResultSet rs = null;
    try
    {
      List<DBUtil.Field> vFieldsWhere = new Vector();
      vFieldsWhere.add(new DBUtil.Field("DATA_URI", sDataURI));
      rs = this._dbHds.execQueryPrepareStatement("HDSNODE", sQry, vFieldsWhere);
      if (rs != null) {
        while (rs.next()) {
          if (lReturn == -1L) {
            lReturn = rs.getLong("DKEY");
          } else if (lDestNodeId == rs.getLong("FATHER_ID")) {
            lReturn = rs.getLong("DKEY");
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
      DBUtil.closeRS(rs);
    }
    return lReturn;
  }
  
  private long getNodeId(String sNodeName, long lDestNodeId)
  {
    List<DBUtil.Field> vFieldsWhere = new Vector();
    long lReturn = -1L;
    String sQry = "SELECT DKEY, FATHER_ID FROM HDSNODE WHERE NAME = ?";
    
    vFieldsWhere.add(new DBUtil.Field("NAME", sNodeName));
    if (lDestNodeId != -1L)
    {
      sQry = sQry + " AND FATHER_ID = ?";
      
      vFieldsWhere.add(new DBUtil.Field("FATHER_ID", Long.valueOf(lDestNodeId)));
    }
    sQry = sQry + " ORDER BY DKEY DESC";
    ResultSet rs = null;
    try
    {
      rs = this._dbHds.execQueryPrepareStatement("HDSNODE", sQry, vFieldsWhere);
      if (rs != null) {
        while (rs.next()) {
          if (lReturn == -1L) {
            lReturn = rs.getLong("DKEY");
          } else if (lDestNodeId == rs.getLong("FATHER_ID")) {
            lReturn = rs.getLong("DKEY");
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
      DBUtil.closeRS(rs);
    }
    return lReturn;
  }
  
  public void getAisRefUri(Vector<String> vectAisRefUri, String sDBNameArg, String sTableNameArg, String sObjectIdArg)
  {
    if ((sTableNameArg != null) && (!sTableNameArg.equals("")))
    {
      ResultSet rs = null;
      String sDBName;
      if ((sDBNameArg == null) || (sDBNameArg.equals(""))) {
        sDBName = this._dbHds.getDBName();
      } else {
        sDBName = sDBNameArg;
      }
      String sQry = "SELECT HRO_DKEY, HRO_SQLRULE, HRO_DBNAME, HRO_TABLENAME, HRO_MODE, HRO_REFDOC FROM HDSRULESOBJ WHERE ((HRO_DBNAME = ? AND HRO_TABLENAME = ?) OR (HRO_DBNAME = ? AND (HRO_TABLENAME = '' OR HRO_TABLENAME IS NULL))) AND HRO_MODE = ?";
      
      clsStaticData.tra.debug("getAisRefUri query : " + sQry);
      try
      {
        List<DBUtil.Field> vFieldsWhere = new Vector();
        vFieldsWhere.add(new DBUtil.Field("HRO_DBNAME", sDBName));
        vFieldsWhere.add(new DBUtil.Field("HRO_TABLENAME", sTableNameArg));
        vFieldsWhere.add(new DBUtil.Field("HRO_DBNAME", this._dbHds.getDBName()));
        vFieldsWhere.add(new DBUtil.Field("HRO_MODE", "DocMask"));
        rs = this._dbHds.execQueryPrepareStatement("HDSRULESOBJ", sQry, vFieldsWhere);
        if (rs != null) {
          while (rs.next())
          {
            boolean bRule = verifyDocMaskRule(sDBName, sTableNameArg, sObjectIdArg, rs.getString("HRO_SQLRULE"));
            if (bRule) {
              vectAisRefUri.add(rs.getString("HRO_REFDOC"));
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
        DBUtil.closeRS(rs);
      }
    }
  }
  
  private boolean verifyDocMaskRule(String sDBName, String sTableName, String sObjectDkey, String sSqlRule)
  {
    boolean bReturn = false;
    ResultSet rs = null;
    try
    {
      TableDesc tdesc = new TableDesc(sDBName, sTableName);
      String sUKFieldName = tdesc.getUKField();
      String sQry = "SELECT " + sUKFieldName + " FROM " + tdesc.getDBTable() + " WHERE (" + sUKFieldName + " = ?" + ")";
      if ((sSqlRule != null) && (!sSqlRule.equals(""))) {
        sQry = sQry + " AND (" + sSqlRule + ")";
      }
      clsStaticData.tra.debug("verifyDocMaskRule query : " + sQry);
      List<DBUtil.Field> vFieldsWhere = new Vector();
      if (tdesc.isNumeric(sUKFieldName)) {
        vFieldsWhere.add(new DBUtil.Field(sUKFieldName, sObjectDkey, 2));
      } else {
        vFieldsWhere.add(new DBUtil.Field(sUKFieldName, sObjectDkey));
      }
      rs = this._dbHds.execQueryPrepareStatement(tdesc.getDBTable(), sQry, vFieldsWhere);
      if ((rs != null) && 
        (rs.next())) {
        bReturn = true;
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      DBUtil.closeRS(rs);
    }
    return bReturn;
  }
  
  public Element putObjects(String sDBNameArg, String sTableNameArg, String sQuery, String sDataTypeArg, String sModeArg, boolean bDetachObj)
  {
    Element eltReturn = eltReturn(-1, null);
    if ((sTableNameArg != null) && (!sTableNameArg.equals("")))
    {
      String sDBName;
      if ((sDBNameArg == null) || (sDBNameArg.equals(""))) {
        sDBName = this._dbHds.getDBName();
      } else {
        sDBName = sDBNameArg;
      }
      prfProfileHDSAPI objHDSProfile = null;
      if ((sDataTypeArg != null) && (!sDataTypeArg.equals(""))) {
        try
        {
          objHDSProfile = (prfProfileHDSAPI)prfFactory.getProfileServiceAPIInstance(hdsTools.getHDSService().getServiceName(), sDataTypeArg);
        }
        catch (Exception e)
        {
          e.printStackTrace();
        }
      }
      eltReturn = putObjects(sDBName, sTableNameArg, sQuery, objHDSProfile, sModeArg, bDetachObj);
    }
    return eltReturn;
  }
  
  public Element putObjects(String sDBNameArg, String sTableNameArg, String sQuery, long lDataTypeArg, String sModeArg, boolean bDetachObj)
  {
    Element eltReturn = eltReturn(-1, null);
    if ((sTableNameArg != null) && (!sTableNameArg.equals("")))
    {
      String sDBName;
      if ((sDBNameArg == null) || (sDBNameArg.equals(""))) {
        sDBName = this._dbHds.getDBName();
      } else {
        sDBName = sDBNameArg;
      }
      prfProfileHDSAPI objHDSProfile = null;
      if (lDataTypeArg != -1L) {
        try
        {
          objHDSProfile = (prfProfileHDSAPI)prfFactory.getProfileServiceAPIInstance(lDataTypeArg, hdsTools.getHDSService().getServiceName());
        }
        catch (Exception e)
        {
          e.printStackTrace();
        }
      }
      eltReturn = putObjects(sDBName, sTableNameArg, sQuery, objHDSProfile, sModeArg, bDetachObj);
    }
    return eltReturn;
  }
  
  public Element putObjects(String sDBNameArg, String sTableNameArg, String sQuery, prfProfileHDSAPI objHDSProfileArg, String sModeArg, boolean bDetachObj)
  {
    Element eltReturn = eltReturn(-1, null);
    if ((sTableNameArg != null) && (!sTableNameArg.equals("")))
    {
      String sDBName;
      if ((sDBNameArg == null) || (sDBNameArg.equals(""))) {
        sDBName = this._dbHds.getDBName();
      } else {
        sDBName = sDBNameArg;
      }
      prfProfileHDSAPI objHDSProfile = objHDSProfileArg;
      if (objHDSProfile == null) {
        objHDSProfile = prfProfileHDSAPI.getInstance(null, sDBName, sTableNameArg);
      }
      if ((sQuery != null) && (!sQuery.equals(""))) {
        try
        {
          TableDesc tdesc = new TableDesc(sDBName, sTableNameArg);
          
          String sQry = ESASQL.getFilteredSQLQuery(null, tdesc, sQuery, objHDSProfile.getProfile(), "HDSRules");
          boolean bCloseDb = false;
          DBUtil dbQry;
          if (sDBName.equals(this._dbHds.getDBName()))
          {
            dbQry = this._dbHds;
          }
          else
          {
            if (sDBName.equals(this._dbHds.getDBName()))
            {
              dbQry = this._dbSys;
            }
            else
            {
              bCloseDb = true;
              dbQry = new DBUtil(sDBName);
            }
          }
          ResultSet rsLst = dbQry.execQueryWithCheckTableQuery(tdesc.getDBTable(), sQry, 1004, 1007);
          if (rsLst != null)
          {
            eltReturn = eltReturn(0, "");
            while (rsLst.next())
            {
              String sObjId = rsLst.getString(1);
              Element eltObj = putObject(sDBName, sTableNameArg, sObjId, objHDSProfile, sModeArg, bDetachObj, null);
              
              eltObj.setAttribute("Id", sObjId);
              eltReturn.addContent(eltObj);
            }
            DBUtil.closeRS(rsLst);
          }
          if (bCloseDb) {
            DBUtil.close(dbQry);
          }
        }
        catch (Exception e)
        {
          e.printStackTrace();
          eltReturn = eltReturn(-1, e.getMessage());
        }
      }
    }
    return eltReturn;
  }
  
  private Hashtable<String, Vector<String>> checkLink(TableDesc tdesc, String sRulePath, String sInterpretedPath, String sSeparator)
    throws Exception
  {
    DBUtil db = null;
    ResultSet rs = null;
    int idxCurrent = 0;
    Vector<String> vUri = null;
    Hashtable<String, Vector<String>> htFieldUri = new Hashtable();
    if (sSeparator.equals("\\")) {
      sSeparator = "\\\\";
    }
    String[] aRuleSep = sRulePath.split(sSeparator);
    String[] aFolderSep = sInterpretedPath.split(sSeparator);
    if (aRuleSep.length == aFolderSep.length) {
      for (int i = 0; i < aRuleSep.length; i++)
      {
        idxCurrent = 0;
        String sFirstFolder = aRuleSep[i];
        int idxB;
        int idxE;
        while (((idxB = sFirstFolder.indexOf("${", idxCurrent)) != -1) && ((idxE = sFirstFolder.indexOf("}", idxB)) != -1))
        {
          String sFieldName = sFirstFolder.substring(idxB + 2, idxE);
          String sFieldValue = aFolderSep[i];
          
          ControlGeneric linkControl = tdesc.getControlEquals(sFieldName, new String[] { "link" });
          if (linkControl != null)
          {
            List<String> lstValues = tdesc.getValues(sFieldName, sFieldValue);
            for (String value : lstValues) {
              try
              {
                String linkDB = linkControl.getParameter("DBName");
                String linkTable = linkControl.getParameter("TableName");
                String srcFields = linkControl.getParameter("SrcFields");
                
                String[] aFields = srcFields.split(",");
                
                TableDesc td = new TableDesc(linkDB, linkTable);
                String ukField = td.getUKField();
                
                db = new DBUtil(hdsTools.getHDSService().getHdsDBName());
                Vector<DBUtil.Field> vFields = new Vector();
                Vector<DBUtil.Field> vFieldsWhere = new Vector();
                for (int j = 0; j < aFields.length; j++)
                {
                  vFields.add(new DBUtil.Field(aFields[j]));
                  vFieldsWhere.add(new DBUtil.Field(aFields[j], value));
                }
                vFields.add(new DBUtil.Field(ukField));
                
                rs = db.execQueryPrepareStatement(linkTable, vFields, vFieldsWhere);
                
                vUri = new Vector();
                while ((rs != null) && (rs.next()))
                {
                  String repKey = db.getFieldValue(rs, ukField);
                  String uri = ESDB.toURI(linkDB, linkTable, repKey);
                  vUri.add(uri);
                }
                String folderName = linkDB + "." + linkTable + "." + value;
                if (htFieldUri.containsKey(folderName))
                {
                  Vector<String> vUris = (Vector)htFieldUri.get(folderName);
                  vUris.addAll(vUri);
                  htFieldUri.put(folderName, vUris);
                }
                else if (vUri.size() > 0)
                {
                  htFieldUri.put(folderName, vUri);
                }
              }
              catch (Exception e)
              {
                clsStaticData.tra.error(e.getMessage(), e);
              }
              finally
              {
                DBUtil.closeRS(rs);
                DBUtil.close(db);
              }
            }
          }
          idxCurrent = idxE++;
        }
      }
    }
    return htFieldUri;
  }
  
  public static final class cstInterpret
  {
    public static final String _cstInterpret = "interpret:";
    public static final String _cstInterpretLk = "interpretLk:";
    public static final String _cstClassB = "class[";
    public static final String _cstClassE = "]";
    public static final String _cstClassMultiB = "class{";
    public static final String _cstClassMultiE = "}";
    public static final String _cstNointer = "nointer:";
    public static final String _cstJava = "java:";
  }
  
  public static final class modeRules
  {
    public static final String _cstModeInsert = "Insert";
    public static final String _cstModeUpdate = "Update";
    public static final String _cstModeDocMask = "DocMask";
  }
}
