package es.cls.core.sysobjects;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.Vector;

import org.jdom.Element;

import es.cls.core.CoreService;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.db.rs.ESResultSet;
import es.cls.core.lang.ConcurrentHashMapCount;
import es.cls.core.tag.Tag;
import es.cls.core.tag.TagAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.srv.core.sysobjects.CoreMng;

public class RoleAPI
{
  public static final String ROLENAME_PUBLIC = "Public";
  public static final int ROLE_CACHE_SIZE = 500;
  private static String _sCstRole = "Role";
  private Vector<DBUtil.Field> vectFields;
  private static ConcurrentHashMapCount<String, candidateRole> s_FrequencyRole;
  private static ConcurrentHashMapCount<Long, String> s_FrequencyKeyToCode;
  private static Object s_SyncObject = new Object();
  private candidateRole theRole = null;
  
  public RoleAPI(long lRoleId)
    throws ESException
  {
    String roleName = (String)s_FrequencyKeyToCode.get(new Long(lRoleId));
    if (roleName == null) {
      synchronized (s_SyncObject)
      {
        roleName = (String)s_FrequencyKeyToCode.get(new Long(lRoleId));
        if (roleName == null)
        {
          this.theRole = new candidateRole();
          this.theRole.iFrom = -1;
          this.theRole.lRoleID = lRoleId;
          this.theRole.bIsValid = load();
          this.vectFields = new Vector();
          if (!this.theRole.bIsValid) {
            throw new ESException("InexistantRole", new String[] { String.valueOf(this.theRole.lRoleID) });
          }
          roleName = this.theRole.getRoleName();
          clsStaticData.tra.debug("Instanciating role : " + roleName + "(" + lRoleId + ")");
          s_FrequencyKeyToCode.put(new Long(lRoleId), roleName);
          s_FrequencyRole.put(roleName, this.theRole);
        }
      }
    }
    initFromRoleName(roleName);
  }
  
  public RoleAPI(String sRoleName)
    throws ESException
  {
    initFromRoleName(sRoleName);
  }
  
  private void initFromRoleName(String sRoleName)
    throws ESException
  {
    this.theRole = ((candidateRole)s_FrequencyRole.get(sRoleName));
    if (this.theRole == null) {
      synchronized (s_SyncObject)
      {
        this.theRole = ((candidateRole)s_FrequencyRole.get(sRoleName));
        if (this.theRole == null)
        {
          this.theRole = ((candidateRole)s_FrequencyRole.get(sRoleName));
          this.theRole = new candidateRole();
          this.theRole.iFrom = -1;
          this.theRole.sRoleName = sRoleName;
          this.theRole.bIsValid = load();
          this.vectFields = new Vector();
          if (!this.theRole.bIsValid) {
            throw new ESException("InexistantRole", new String[] { this.theRole.sRoleName });
          }
          clsStaticData.tra.debug("Instanciating role : " + sRoleName);
          s_FrequencyRole.put(sRoleName, this.theRole);
        }
      }
    }
  }
  
  public static final class RoleFields
  {
    public static final String S_CST_TABLENAME = "CSROLE";
    public static final String S_CST_DKEY = "DKEY";
    public static final String S_CST_ROLENAME = "NAME";
    public static final String S_CST_ROLEDESC = "DESCRIPTION";
    public static final String S_CST_ROLE_FIRSTMENU = "FIRSTMENU";
    public static final String S_CST_ROLE_STYLESHEET = "STYLESHEET";
    public static final String S_CST_ROLE_DCHARSET = "DCHARSET";
    public static final String S_CST_ROLE_APPNAME = "APPNAME";
    public static final String S_CST_FIELDS = "DKEY,APPNAME,DESCRIPTION,FIRSTMENU,STYLESHEET,DCHARSET,APPNAME";
  }
  
  public static final class RoleAppsFields
  {
    public static final String S_CST_TABLENAME = "CSROLEAPPS";
    public static final String S_CST_DKEY = "DKEY";
    public static final String S_CST_ROLEKEY = "ROLEKEY";
    public static final String S_CST_APPKEY = "APPKEY";
    public static final String S_CST_PERM = "PERM";
  }
  
  public static final class RoleTablesFields
  {
    public static final String S_CST_TABLENAME = "CSROLETABLES";
    public static final String S_CST_DKEY = "DKEY";
    public static final String S_CST_ROLEKEY = "ROLEKEY";
    public static final String S_CST_TABLEKEY = "TABLEKEY";
    public static final String S_CST_QUERYPERM = "QUERYPERM";
    public static final String S_CST_INSERTPERM = "INSERTPERM";
    public static final String S_CST_UPDATEPERM = "UPDATEPERM";
    public static final String S_CST_DELETEPERM = "DELETEPERM";
  }
  
  public static final class RoleMenusFields
  {
    public static final String S_CST_TABLENAME = "CSROLEMENUS";
    public static final String S_CST_DKEY = "DKEY";
    public static final String S_CST_ROLEKEY = "ROLEKEY";
    public static final String S_CST_MENUKEY = "MENUKEY";
    public static final String S_CST_PERM = "PERM";
  }
  
  public static final class RoleFormsFields
  {
    public static final String S_CST_TABLENAME = "CSROLEFORMS";
    public static final String S_CST_DKEY = "DKEY";
    public static final String S_CST_ROLEKEY = "ROLEKEY";
    public static final String S_CST_FORMKEY = "FORMKEY";
    public static final String S_CST_PERM = "PERM";
  }
  
  public static class TableRight
  {
    private TableAPI objTable;
    private Boolean bRightQuery;
    private Boolean bRightInsert;
    private Boolean bRightUpdate;
    private Boolean bRightDelete;
    
    public TableRight(TableAPI objtable, Boolean bquery, Boolean binsert, Boolean bupdate, Boolean bdelete)
    {
      this.objTable = objtable;
      this.bRightQuery = bquery;
      this.bRightInsert = binsert;
      this.bRightUpdate = bupdate;
      this.bRightDelete = bdelete;
    }
    
    public TableAPI getObjTable()
    {
      return this.objTable;
    }
    
    public Boolean getRightQuery()
    {
      return this.bRightQuery;
    }
    
    public Boolean getRightInsert()
    {
      return this.bRightInsert;
    }
    
    public Boolean getRightUpdate()
    {
      return this.bRightUpdate;
    }
    
    public Boolean getRightDelete()
    {
      return this.bRightDelete;
    }
  }
  
  public static class candidateRole
  {
    private Vector<UserAPI> userKeys = null;
    private Vector<Tag> roleCategories = null;
    private long lRoleID;
    private long sRoleBranchID;
   

	private String sRoleName;
    private String sRoleDescr;
    private String sRoleFirstMenu;
    private String sRoleStyleSheet;
    private String sRoleDCharset;
    private String sRoleAppName;
    private HashMap<String, String> hshSuppFields;
    private boolean bIsValid;
    protected int iFrom;
    private Vector<Long> ctsRoleMenus;
    
    public candidateRole()
    {
      this.lRoleID = -1L;
      this.sRoleName = null;
      this.hshSuppFields = new HashMap();
    }
    
    public long getRoleID()
    {
      return this.lRoleID;
    }
    
    public String getRoleName()
    {
      return this.sRoleName;
    }
    
    public long getsRoleBranchID() {
		return sRoleBranchID;
	}
    
    public String getRoleDescr()
    {
      return this.sRoleDescr;
    }
    
    public String getRoleFirstMenu()
    {
      return this.sRoleFirstMenu;
    }
    
    public String getRoleStyleSheet()
    {
      return this.sRoleStyleSheet;
    }
    
    public String getRoleDCharset()
    {
      return this.sRoleDCharset;
    }
    
    public String getRoleAppName()
    {
      return this.sRoleAppName;
    }
    
    public HashMap<String, String> getSuppFields()
    {
      return this.hshSuppFields;
    }
    
    public String getSuppField(String sSuppFieldName)
    {
      return (String)this.hshSuppFields.get(sSuppFieldName);
    }

	public Vector<Long> getCtsRoleMenus() {
		return ctsRoleMenus;
	}

	public void setCtsRoleMenus(Vector<Long> ctsRoleMenus) {
		this.ctsRoleMenus = ctsRoleMenus;
	}
  }
  
  static
  {
    int cachesize = CoreService.getInstance().getParamIntValue("RoleAPI_CacheSize", 500);
    s_FrequencyRole = new ConcurrentHashMapCount(cachesize);
    s_FrequencyKeyToCode = new ConcurrentHashMapCount(cachesize);
  }
  
  public void clearThisCache()
  {
    synchronized (s_SyncObject)
    {
      s_FrequencyRole.remove(this.theRole.sRoleName);
      s_FrequencyKeyToCode.remove(new Long(this.theRole.lRoleID));
    }
  }
  
  public static void clearAllCache()
  {
    synchronized (s_SyncObject)
    {
      s_FrequencyRole.clear();
      s_FrequencyKeyToCode.clear();
    }
  }
  
  private DBUtil initCnx()
    throws Exception
  {
    DBUtil dbReturn = null;
    dbReturn = new DBUtil(clsStaticData.strSecurityDB);
    return dbReturn;
  }
  
  private void closeCnx(DBUtil dbCnx)
  {
    DBUtil.close(dbCnx);
  }
  
  private boolean load()
  {
    boolean bReturn = execQry();
    if (!bReturn) {
      this.theRole.iFrom = 1;
    }
    return bReturn;
  }
  
  private boolean execQry()
  {
    boolean bReturn = false;
    List<DBUtil.Field> vFields = new ArrayList();
    String sRoleQry = "SELECT * FROM CSROLE WHERE ";
    if (this.theRole.lRoleID != -1L)
    {
      sRoleQry = sRoleQry + "DKEY = ?";
      vFields.add(new DBUtil.Field("DKEY", Long.valueOf(this.theRole.lRoleID), -5));
    }
    else
    {
      sRoleQry = sRoleQry + "NAME = ?";
      vFields.add(new DBUtil.Field("NAME", this.theRole.sRoleName, 12));
    }
    ResultSet rsRole = null;
    DBUtil dbCnx = null;
    try
    {
      dbCnx = initCnx();
      rsRole = dbCnx.execQueryPrepareStatement("CSROLE", sRoleQry, vFields);
      if ((rsRole != null) && 
        (rsRole.next()))
      {
        this.theRole.lRoleID = rsRole.getLong("DKEY");
        this.theRole.sRoleName = rsRole.getString("NAME");
        this.theRole.sRoleDescr = rsRole.getString("DESCRIPTION");//sRoleBranchID
        this.theRole.sRoleBranchID = rsRole.getLong("BRANCH_ID");
        this.theRole.sRoleFirstMenu = rsRole.getString("FIRSTMENU");
        this.theRole.sRoleStyleSheet = rsRole.getString("STYLESHEET");
        this.theRole.sRoleDCharset = rsRole.getString("DCHARSET");
        this.theRole.sRoleAppName = rsRole.getString("APPNAME");
        bReturn = true;
        this.theRole.iFrom = 0;
        loadSuppFields(rsRole);
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      DBUtil.closeRS(rsRole);
      closeCnx(dbCnx);
    }
    return bReturn;
  }
  
  private boolean isEsField(String sFieldName)
  {
    boolean bReturn = true;
    String sUFieldName = sFieldName.toUpperCase();
    String sURoleFields = "," + "DKEY,APPNAME,DESCRIPTION,FIRSTMENU,STYLESHEET,DCHARSET,APPNAME".toUpperCase() + ",";
    if (sURoleFields.indexOf(sUFieldName) == -1) {
      bReturn = false;
    }
    return bReturn;
  }
  
  private void loadSuppFields(ResultSet rs)
    throws Exception
  {
    ResultSetMetaData rsmd = rs.getMetaData();
    int iNbColumns = rsmd.getColumnCount();
    for (int i = 1; i <= iNbColumns; i++)
    {
      String sFieldName = rsmd.getColumnLabel(i);
      if ((sFieldName != null) && (sFieldName.length() > 0) && (!isEsField(sFieldName)))
      {
        String sFieldValue = rs.getString(sFieldName);
        if (sFieldValue != null) {
          this.theRole.hshSuppFields.put(sFieldName, sFieldValue);
        }
      }
    }
  }
  
  public boolean isValid()
  {
    return this.theRole.bIsValid;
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
  
  public candidateRole getRole()
  {
    return this.theRole;
  }
  
  private void addInfo(Element elt, String sInfo, String sValue)
  {
    Element eltInfo = new Element(sInfo);
    eltInfo.setText(sValue);
    elt.addContent(eltInfo);
  }
  
  public Element getJDOM()
  {
    Element eltReturn = new Element(_sCstRole);
    addInfo(eltReturn, "DKEY", String.valueOf(this.theRole.lRoleID));//sRoleBranchID
    addInfo(eltReturn, "NAME", this.theRole.sRoleName);
    addInfo(eltReturn, "DESCRIPTION", ESATools.translate(this.theRole.sRoleDescr));
    addInfo(eltReturn, "BRANCH_ID", String.valueOf(this.theRole.sRoleBranchID));
    addInfo(eltReturn, "FIRSTMENU", this.theRole.sRoleFirstMenu);
    addInfo(eltReturn, "STYLESHEET", this.theRole.sRoleStyleSheet);
    addInfo(eltReturn, "DCHARSET", this.theRole.sRoleDCharset);
    addInfo(eltReturn, "APPNAME", this.theRole.sRoleAppName);
    
    return eltReturn;
  }
  
  public boolean updateFieldRole(String sFieldName, String sFieldValue)
  {
    prepareUpdateRole(sFieldName, sFieldValue);
    return doUpdateRole();
  }
  
  public void prepareUpdateRole(String sFieldName, String sFieldValue)
  {
    if (!sFieldName.equals("DKEY"))
    {
      if (this.vectFields == null) {
        this.vectFields = new Vector();
      }
      this.vectFields.add(new DBUtil.Field(sFieldName, sFieldValue));
    }
  }
  
  public boolean doUpdateRole()
  {
    boolean bReturn = false;
    if ((this.vectFields != null) && (this.vectFields.size() > 0))
    {
      String newname = null;
      for (DBUtil.Field field : this.vectFields) {
        if (field.getName().equalsIgnoreCase("NAME"))
        {
          String name = field.getValue().toString();
          if ((name.length() > 0) && (!name.equalsIgnoreCase(this.theRole.getRoleName())))
          {
            newname = name;
            
            CoreService.clearMaxUsersPerRoleRestraint(this.theRole.getRoleName());
            break;
          }
        }
      }
      DBUtil dbCnx = null;
      try
      {
        dbCnx = initCnx();
        dbCnx.execUpdatePrepareStatement("CSROLE", this.vectFields, "DKEY = " + this.theRole.lRoleID);
        bReturn = true;
        
        execQry();
      }
      catch (Exception e)
      {
        clsStaticData.tra.error(e.getMessage(), e);
      }
      finally
      {
        closeCnx(dbCnx);
      }
      this.vectFields.clear();
      if (newname != null) {
        CoreService.checkMaxUsersPerRoleRestraint(newname);
      }
    }
    return bReturn;
  }
  
  private long existApplication(AppAPI objApp)
  {
    long lReturn = -1L;
    if (objApp.isValid())
    {
      List<DBUtil.Field> vFieldsRS = new ArrayList();
      vFieldsRS.add(new DBUtil.Field("DKEY"));
      List<DBUtil.Field> vFieldsWhere = new ArrayList();
      vFieldsWhere.add(new DBUtil.Field("APPKEY", Long.valueOf(objApp.getApp().getAppID()), -5));
      vFieldsWhere.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), -5));
      DBUtil dbCnx = null;
      ResultSet rs = null;
      try
      {
        dbCnx = initCnx();
        rs = dbCnx.execQueryPrepareStatement("CSROLEAPPS", vFieldsRS, vFieldsWhere);
        if ((rs != null) && 
          (rs.next())) {
          lReturn = rs.getLong("DKEY");
        }
      }
      catch (Exception e)
      {
        clsStaticData.tra.error(e.getMessage(), e);
      }
      finally
      {
        DBUtil.closeRS(rs);
        closeCnx(dbCnx);
      }
    }
    return lReturn;
  }
  
  public boolean assignApplication(AppAPI objApp)
  {
    Vector<AppAPI> vectApps = new Vector();
    vectApps.add(objApp);
    return assignApplications(vectApps) == 1;
  }
  
  public int assignApplications(Vector<AppAPI> vectApps)
  {
    int iReturn = 0;
    if ((vectApps != null) && (vectApps.size() > 0))
    {
      DBUtil dbCnx = null;
      try
      {
        dbCnx = initCnx();
        for (int i = 0; i < vectApps.size(); i++)
        {
          AppAPI objApp = (AppAPI)vectApps.get(i);
          if (objApp.isValid())
          {
            Vector<DBUtil.Field> vectFields = new Vector();
            vectFields.add(new DBUtil.Field("APPKEY", String.valueOf(objApp.getApp().getAppID())));
            
            vectFields.add(new DBUtil.Field("ROLEKEY", String.valueOf(this.theRole.lRoleID)));
            
            vectFields.add(new DBUtil.Field("PERM", "yes"));
            try
            {
              long lId = existApplication(objApp);
              if (lId == -1L) {
                dbCnx.execInsertPrepareStatement("CSROLEAPPS", vectFields);
              } else {
                dbCnx.execUpdatePrepareStatement("CSROLEAPPS", vectFields, "DKEY = " + String.valueOf(lId));
              }
              iReturn++;
            }
            catch (Exception e)
            {
              clsStaticData.tra.error(e.getMessage(), e);
            }
          }
        }
      }
      catch (Exception e)
      {
        clsStaticData.tra.error(e.getMessage(), e);
      }
      finally
      {
        closeCnx(dbCnx);
      }
    }
    return iReturn;
  }
  
  public int assignTable(TableAPI objTable, Boolean bRightQuery, Boolean bRightUpdate, Boolean bRightInsert, Boolean bRightDelete)
  {
    Vector<TableRight> vectTableRight = new Vector();
    if (objTable.isValid())
    {
      TableRight objTableRight = new TableRight(objTable, bRightQuery, bRightInsert, bRightUpdate, bRightDelete);
      vectTableRight.add(objTableRight);
    }
    return assignTables(vectTableRight);
  }
  
  private long existTable(TableAPI objTable)
  {
    long lReturn = -1L;
    if (objTable.isValid())
    {
      List<DBUtil.Field> vFieldsRS = new ArrayList();
      vFieldsRS.add(new DBUtil.Field("DKEY"));
      List<DBUtil.Field> vFieldsWhere = new ArrayList();
      vFieldsWhere.add(new DBUtil.Field("TABLEKEY", Long.valueOf(objTable.getTable().getTableID()), -5));
      vFieldsWhere.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), -5));
      DBUtil dbCnx = null;
      ResultSet rs = null;
      try
      {
        dbCnx = initCnx();
        rs = dbCnx.execQueryPrepareStatement("CSROLETABLES", vFieldsRS, vFieldsWhere);
        if ((rs != null) && 
          (rs.next())) {
          lReturn = rs.getLong("DKEY");
        }
      }
      catch (Exception e)
      {
        clsStaticData.tra.error(e.getMessage(), e);
      }
      finally
      {
        DBUtil.closeRS(rs);
        closeCnx(dbCnx);
      }
    }
    return lReturn;
  }
  
  public int assignTables(Vector<TableRight> vectTablesRights)
  {
    int iReturn = 0;
    if ((vectTablesRights != null) && (vectTablesRights.size() > 0))
    {
      DBUtil dbCnx = null;
      try
      {
        dbCnx = initCnx();
        for (int i = 0; i < vectTablesRights.size(); i++)
        {
          TableRight objRights = (TableRight)vectTablesRights.get(i);
          if (objRights.objTable.isValid())
          {
            Vector<DBUtil.Field> vectFields = new Vector();
            vectFields.add(new DBUtil.Field("TABLEKEY", String.valueOf(objRights.objTable.getTable().getTableID())));
            
            vectFields.add(new DBUtil.Field("ROLEKEY", String.valueOf(this.theRole.lRoleID)));
            if (objRights.bRightQuery != null) {
              vectFields.add(new DBUtil.Field("QUERYPERM", ToolsAPI.FieldsValues.getPerm(objRights.bRightQuery)));
            }
            if (objRights.bRightInsert != null) {
              vectFields.add(new DBUtil.Field("INSERTPERM", ToolsAPI.FieldsValues.getPerm(objRights.bRightInsert)));
            }
            if (objRights.bRightUpdate != null) {
              vectFields.add(new DBUtil.Field("UPDATEPERM", ToolsAPI.FieldsValues.getPerm(objRights.bRightUpdate)));
            }
            if (objRights.bRightDelete != null) {
              vectFields.add(new DBUtil.Field("DELETEPERM", ToolsAPI.FieldsValues.getPerm(objRights.bRightDelete)));
            }
            try
            {
              long lId = existTable(objRights.objTable);
              if (lId == -1L) {
                dbCnx.execInsertPrepareStatement("CSROLETABLES", vectFields);
              } else {
                dbCnx.execUpdatePrepareStatement("CSROLETABLES", vectFields, "DKEY = " + String.valueOf(lId));
              }
              iReturn++;
            }
            catch (Exception e2)
            {
              clsStaticData.tra.error(e2.getMessage(), e2);
            }
          }
        }
      }
      catch (Exception e)
      {
        clsStaticData.tra.error(e.getMessage(), e);
      }
      finally
      {
        closeCnx(dbCnx);
      }
    }
    return iReturn;
  }
  
  public int assignMenu(MenuAPI objMenu)
  {
    Vector<MenuAPI> vectMenu = new Vector();
    vectMenu.add(objMenu);
    return assignMenus(vectMenu);
  }
  
  private long existMenu(MenuAPI objMenu)
  {
    long lReturn = -1L;
    if (objMenu.isValid())
    {
      List<DBUtil.Field> vFieldsRS = new ArrayList();
      vFieldsRS.add(new DBUtil.Field("DKEY"));
      List<DBUtil.Field> vFieldsWhere = new ArrayList();
      vFieldsWhere.add(new DBUtil.Field("MENUKEY", Long.valueOf(objMenu.getMenu().getMenuID()), -5));
      vFieldsWhere.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), -5));
      DBUtil dbCnx = null;
      ResultSet rs = null;
      try
      {
        dbCnx = initCnx();
        rs = dbCnx.execQueryPrepareStatement("CSROLEMENUS", vFieldsRS, vFieldsWhere);
        if ((rs != null) && 
          (rs.next())) {
          lReturn = rs.getLong("DKEY");
        }
      }
      catch (Exception e)
      {
        clsStaticData.tra.error(e.getMessage(), e);
      }
      finally
      {
        DBUtil.closeRS(rs);
        closeCnx(dbCnx);
      }
    }
    return lReturn;
  }
  
  public int assignMenus(Vector<MenuAPI> vectMenus)
  {
    int iReturn = 0;
    if ((vectMenus != null) && (vectMenus.size() > 0))
    {
      DBUtil dbCnx = null;
      try
      {
        dbCnx = initCnx();
        for (int i = 0; i < vectMenus.size(); i++)
        {
          MenuAPI objMenu = (MenuAPI)vectMenus.get(i);
          if (objMenu.isValid())
          {
            Vector<DBUtil.Field> vectFields = new Vector();
            vectFields.add(new DBUtil.Field("ROLEKEY", String.valueOf(this.theRole.lRoleID)));
            
            vectFields.add(new DBUtil.Field("MENUKEY", String.valueOf(objMenu.getMenu().getMenuID())));
            
            vectFields.add(new DBUtil.Field("PERM", "yes"));
            try
            {
              long lId = existMenu(objMenu);
              if (lId == -1L) {
                dbCnx.execInsertPrepareStatement("CSROLEMENUS", vectFields);
              } else {
                dbCnx.execUpdatePrepareStatement("CSROLEMENUS", vectFields, "DKEY = " + String.valueOf(lId));
              }
              iReturn++;
            }
            catch (Exception e2)
            {
              clsStaticData.tra.error(e2.getMessage(), e2);
            }
          }
        }
      }
      catch (Exception e)
      {
        clsStaticData.tra.error(e.getMessage(), e);
      }
      finally
      {
        closeCnx(dbCnx);
      }
    }
    return iReturn;
  }
  
  public int assignForm(FormAPI objForm)
  {
    Vector<FormAPI> vectForm = new Vector();
    vectForm.add(objForm);
    return assignForms(vectForm);
  }
  
  private int assignForms(Vector<FormAPI> vectForms)
  {
    int iReturn = 0;
    if ((vectForms != null) && (vectForms.size() > 0))
    {
      DBUtil dbCnx = null;
      try
      {
        dbCnx = initCnx();
        for (FormAPI formAPI : vectForms)
        {
          FormAPI objForm = formAPI;
          if (objForm.isValid())
          {
            Vector<DBUtil.Field> vectFields = new Vector();
            vectFields.add(new DBUtil.Field("ROLEKEY", String.valueOf(this.theRole.lRoleID)));
            
            vectFields.add(new DBUtil.Field("FORMKEY", String.valueOf(objForm.getForm().getlFormID())));
            
            vectFields.add(new DBUtil.Field("PERM", "yes"));
            try
            {
              long lId = existForm(objForm);
              if (lId == -1L) {
                dbCnx.execInsertPrepareStatement("CSROLEFORMS", vectFields);
              } else {
                dbCnx.execUpdatePrepareStatement("CSROLEFORMS", vectFields, "DKEY = " + String.valueOf(lId));
              }
              iReturn++;
            }
            catch (Exception e2)
            {
              clsStaticData.tra.error(e2.getMessage(), e2);
            }
          }
        }
      }
      catch (Exception e)
      {
        clsStaticData.tra.error(e.getMessage(), e);
      }
      finally
      {
        closeCnx(dbCnx);
      }
    }
    return iReturn;
  }
  
  private long existForm(FormAPI objForm)
  {
    long lReturn = -1L;
    if (objForm.isValid())
    {
      List<DBUtil.Field> lFieldsRS = new ArrayList();
      lFieldsRS.add(new DBUtil.Field("DKEY"));
      List<DBUtil.Field> lFieldsWhere = new ArrayList();
      lFieldsWhere.add(new DBUtil.Field("FORMKEY", Long.valueOf(objForm.getForm().getlFormID()), -5));
      lFieldsWhere.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), -5));
      DBUtil dbCnx = null;
      ResultSet rs = null;
      try
      {
        dbCnx = initCnx();
        rs = dbCnx.execQueryPrepareStatement("CSROLEFORMS", lFieldsRS, lFieldsWhere);
        if ((rs != null) && 
          (rs.next())) {
          lReturn = rs.getLong("DKEY");
        }
      }
      catch (Exception e)
      {
        clsStaticData.tra.error(e.getMessage(), e);
      }
      finally
      {
        DBUtil.closeRS(rs);
        closeCnx(dbCnx);
      }
    }
    return lReturn;
  }
  
  public Vector<AppAPI> getApplications()
  {
    Vector<AppAPI> vectReturn = new Vector();
    
    List<DBUtil.Field> vFields = new ArrayList();
    vFields.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), -5));
    
    String sQryApps = "SELECT roleapp.APPKEY, roleT.NAME FROM CSROLEAPPS roleapp , CSROLE roleT WHERE roleapp.ROLEKEY = ? AND roleapp.ROLEKEY = roleT.DKEY";
    



    sQryApps = sQryApps + " ORDER BY 2 ASC";
    ResultSet rsApps = null;
    DBUtil dbCnx = null;
    try
    {
      dbCnx = initCnx();
      rsApps = dbCnx.execQueryPrepareStatement("CSROLEAPPS", sQryApps, vFields);
      if (rsApps != null) {
        while (rsApps.next())
        {
          AppAPI objApp = new AppAPI(rsApps.getLong("APPKEY"));
          if (objApp.isValid()) {
            vectReturn.add(objApp);
          }
        }
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      DBUtil.closeRS(rsApps);
      closeCnx(dbCnx);
    }
    return vectReturn;
  }
  
  public Vector<MenuAPI> getMenus()
  {
    return getMenus(null);
  }
  
  public Vector<Long> getMenusId(){
	  
	  return getMenusId(null, "NAME", true, null);
  }
  
  public Vector<MenuAPI> getMenus(AppAPI objApp)
  {
    return getMenus(objApp, "NAME", true, null);
  }
  
  public Vector<MenuAPI> getMenus(AppAPI objApp, String sFieldOrderBy, boolean bAsc, String sFilter)
  {
    Vector<MenuAPI> vectReturn = new Vector();
    List<DBUtil.Field> vFields = new ArrayList();
    if ((sFieldOrderBy == null) || (sFieldOrderBy.length() == 0)) {
      sFieldOrderBy = "NAME";
    }
    String sQryMenus = "SELECT DISTINCT menus.DKEY , menus." + sFieldOrderBy + " FROM CSMENU menus,  CSROLEMENUS rolemenus,  CSAPPMENUS appmenus " 
	+ "WHERE appmenus.PERM  = ?  AND  rolemenus.PERM  = ?  AND rolemenus. MENUKEY  =  appmenus.MENUKEY AND menus.DKEY  =  rolemenus.MENUKEY AND rolemenus.ROLEKEY = ? ";

    vFields.add(new DBUtil.Field("PERM", "yes", 12));
    vFields.add(new DBUtil.Field("PERM", "yes", 12));
    vFields.add(new DBUtil.Field("DKEY", Long.valueOf(this.theRole.lRoleID), -5));
    if ((objApp != null) && (objApp.isValid()))
    {
      sQryMenus = sQryMenus + " AND appmenus.APPKEY = ?";
      vFields.add(new DBUtil.Field("APPKEY", Long.valueOf(objApp.getApp().getAppID()), -5));
    }
    if ((sFilter != null) && (sFilter.length() > 0))
    {
      if (sFilter.indexOf("%") == -1) {
        sFilter = sFilter + "%";
      }
      sQryMenus = sQryMenus + " AND menus." + sFieldOrderBy + " " + "LIKE" + " ?";
      
      vFields.add(new DBUtil.Field(sFieldOrderBy, "LIKE", sFilter, 12));
    }
    sQryMenus = sQryMenus + " ORDER BY 2 " + (bAsc ? "ASC" : "DESC");
    
    ResultSet rsMenus = null;
    DBUtil dbCnx = null;
    try
    {
      dbCnx = initCnx();
      rsMenus = dbCnx.execQueryPrepareStatement("CSMENU", sQryMenus, vFields);
      if (rsMenus != null) {
        while (rsMenus.next())
        {
          MenuAPI objMenu = new MenuAPI(rsMenus.getLong("DKEY"));
          if (objMenu.isValid()) {
            vectReturn.add(objMenu);
          }
        }
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      DBUtil.closeRS(rsMenus);
      closeCnx(dbCnx);
    }
    return vectReturn;
  }
 
  public Vector<Long> getMenusId(AppAPI objApp, String sFieldOrderBy, boolean bAsc, String sFilter)
  {
	  Vector<Long> roleMenus = this.theRole.getCtsRoleMenus();
	  if(roleMenus == null)
	  {
		  Vector<Long> vectReturn = new Vector();
		    List<DBUtil.Field> vFields = new ArrayList();
		    if ((sFieldOrderBy == null) || (sFieldOrderBy.length() == 0)) {
		      sFieldOrderBy = "NAME";
		    }
    String sQryMenus = "SELECT DISTINCT menus.DKEY , menus." + sFieldOrderBy + " " + "FROM" + " " + "CSMENU" + " menus, " + "CSROLEMENUS" + " rolemenus, " + "CSAPPMENUS" + " appmenus" + " " + "WHERE" + " " + "appmenus." + "PERM" + " = ? " + "AND" + " " + "rolemenus." + "PERM" + " = ? " + "AND" + " " +  " " + "rolemenus." + "MENUKEY" + " = " + " appmenus." + "MENUKEY" + " " + "AND" + " " + "menus." + "DKEY" + " = " + " rolemenus." + "MENUKEY" + " " + "AND" + " " + "rolemenus." + "ROLEKEY"  + " = ? ";
		    
		    vFields.add(new DBUtil.Field("PERM", "yes", 12));
		    vFields.add(new DBUtil.Field("PERM", "yes", 12));
		    vFields.add(new DBUtil.Field("DKEY", Long.valueOf(this.theRole.lRoleID), -5));
		    if ((objApp != null) && (objApp.isValid()))
		    {
		      sQryMenus = sQryMenus + " AND appmenus.APPKEY = ?";
		      vFields.add(new DBUtil.Field("APPKEY", Long.valueOf(objApp.getApp().getAppID()), -5));
		    }
		    if ((sFilter != null) && (sFilter.length() > 0))
		    {
		      if (sFilter.indexOf("%") == -1) {
		        sFilter = sFilter + "%";
		      }
		      sQryMenus = sQryMenus + " AND menus." + sFieldOrderBy + " " + "LIKE" + " ?";
		      
		      vFields.add(new DBUtil.Field(sFieldOrderBy, "LIKE", sFilter, 12));
		    }
		    sQryMenus = sQryMenus + " ORDER BY 2 " + (bAsc ? "ASC" : "DESC");
		    
		    ResultSet rsMenus = null;
		    DBUtil dbCnx = null;
		    try
		    {
		      dbCnx = initCnx();
		      rsMenus = dbCnx.execQueryPrepareStatement("CSMENU", sQryMenus, vFields);
		      if (rsMenus != null) {
		        while (rsMenus.next())
		        {
		        	 vectReturn.add(rsMenus.getLong("DKEY"));
		        }
		      }
		    }
		    catch (Exception e)
		    {
		      clsStaticData.tra.error(e.getMessage(), e);
		    }
		    finally
		    {
		      DBUtil.closeRS(rsMenus);
		      closeCnx(dbCnx);
		    }
		    
		    roleMenus = vectReturn;
		    this.theRole.setCtsRoleMenus(vectReturn);
		    
		    synchronized (s_SyncObject)
		    {
		    	s_FrequencyRole.put(this.theRole.getRoleName(), this.theRole);
		    }
	  }
	  
	  return roleMenus;
  }
  
  public Vector<MenuAPI> getAppsMenus(String sFieldOrderBy, boolean bAsc, String sFilter)
  {
    Vector<MenuAPI> vectReturn = new Vector();
    List<DBUtil.Field> vFields = new ArrayList();
    if ((sFieldOrderBy == null) || (sFieldOrderBy.length() == 0)) {
      sFieldOrderBy = "NAME";
    }
    String sQryMenus = "SELECT DISTINCT menus.DKEY , menus." + sFieldOrderBy + " FROM " + "CSMENU" + " menus, " + "CSAPPMENUS" + " appmenus, " + "CSROLEAPPS" + " roleapps" + " WHERE " + "appmenus." + "PERM" + " = ? AND " + "roleapps." + "ROLEKEY" + " = ? AND " + "roleapps." + "APPKEY" + " = " + " appmenus." + "APPKEY" + " AND " + "menus." + "DKEY" + " = " + " appmenus." + "MENUKEY";
    





    vFields.add(new DBUtil.Field("PERM", "yes", 12));
    vFields.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), -5));
    if ((sFilter != null) && (sFilter.length() > 0))
    {
      if (sFilter.indexOf("%") == -1) {
        sFilter = sFilter + "%";
      }
      sQryMenus = sQryMenus + " AND menus." + sFieldOrderBy + " " + "LIKE" + " ?";
      
      vFields.add(new DBUtil.Field(sFieldOrderBy, "LIKE", sFilter, 12));
    }
    sQryMenus = sQryMenus + " ORDER BY 2 " + (bAsc ? "ASC" : "DESC");
    
    ResultSet rsMenus = null;
    DBUtil dbCnx = null;
    try
    {
      dbCnx = initCnx();
      rsMenus = dbCnx.execQueryPrepareStatement("CSMENU", sQryMenus, vFields);
      if (rsMenus != null) {
        while (rsMenus.next())
        {
          MenuAPI objMenu = new MenuAPI(rsMenus.getLong("DKEY"));
          if (objMenu.isValid()) {
            vectReturn.add(objMenu);
          }
        }
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      DBUtil.closeRS(rsMenus);
      closeCnx(dbCnx);
    }
    return vectReturn;
  }
  
  public List<FormAPI> getForms()
  {
    return getForms(null);
  }
  
  public List<FormAPI> getForms(AppAPI objApp)
  {
    return getForms(objApp, "FORMNAME", true, null);
  }
  
  public List<FormAPI> getForms(AppAPI objApp, String sFieldOrderBy, boolean bAsc, String sFilter)
  {
    List<FormAPI> listReturn = new Vector();
    List<DBUtil.Field> vFields = new ArrayList();
    if ((sFieldOrderBy == null) || (sFieldOrderBy.length() == 0)) {
      sFieldOrderBy = "FORMNAME";
    }
    String sQryForms = "SELECT DISTINCT forms.DKEY , forms." + sFieldOrderBy + " " + "FROM" + " " + "CSFORMS" + " forms, " + "CSROLEFORMS" + " roleforms, " + "CSAPPFORMS" + " appforms, " + "CSROLE" + " roleT" + " " + "WHERE" + " " + "appforms." + "PERM" + " = ? " + "AND" + " " + "roleforms." + "PERM" + " = ? " + "AND" + " " + "roleT." + "DKEY" + " = " + "roleforms." + "ROLEKEY" + " " + "AND" + " " + "roleforms." + "FORMKEY" + " = " + " appforms." + "FORMKEY" + " " + "AND" + " " + "forms." + "DKEY" + " = " + " roleforms." + "FORMKEY" + " " + "AND" + " " + "roleT." + "DKEY" + " = ? ";
    












    vFields.add(new DBUtil.Field("PERM", "yes", 12));
    vFields.add(new DBUtil.Field("PERM", "yes", 12));
    vFields.add(new DBUtil.Field("DKEY", Long.valueOf(this.theRole.lRoleID), -5));
    if ((objApp != null) && (objApp.isValid()))
    {
      sQryForms = sQryForms + " AND appforms.APPKEY = ?";
      vFields.add(new DBUtil.Field("APPKEY", Long.valueOf(objApp.getApp().getAppID()), -5));
    }
    if ((sFilter != null) && (sFilter.length() > 0))
    {
      if (sFilter.indexOf("%") == -1) {
        sFilter = sFilter + "%";
      }
      sQryForms = sQryForms + " AND forms." + sFieldOrderBy + " " + "LIKE" + " ?";
      
      vFields.add(new DBUtil.Field(sFieldOrderBy, "LIKE", sFilter, 12));
    }
    sQryForms = sQryForms + " ORDER BY 2 " + (bAsc ? "ASC" : "DESC");
    
    ResultSet rsForms = null;
    DBUtil dbCnx = null;
    try
    {
      dbCnx = initCnx();
      rsForms = dbCnx.execQueryPrepareStatement("CSMENU", sQryForms, vFields);
      if (rsForms != null) {
        while (rsForms.next())
        {
          FormAPI objForm = new FormAPI(rsForms.getLong("DKEY"));
          if (objForm.isValid()) {
            listReturn.add(objForm);
          }
        }
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      DBUtil.closeRS(rsForms);
      closeCnx(dbCnx);
    }
    return listReturn;
  }
  
  public TableRight getTableRights(TableAPI objTable)
  {
    TableRight objTableRights = null;
    if ((objTable != null) && (objTable.isValid()))
    {
      List<DBUtil.Field> vFields = new ArrayList();
      String sQryTables = "SELECT roleTables.TABLEKEY, roleTables.QUERYPERM, roleTables.INSERTPERM, roleTables.UPDATEPERM, roleTables.DELETEPERM, estables.DBNAME, estables.TABLENAME FROM CSROLETABLES roleTables, CSTABLES estables  WHERE roleTables.ROLEKEY = ? AND estables.DKEY = roleTables.TABLEKEY AND  roleTables.TABLEKEY = ?";
      







      vFields.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), -5));
      vFields.add(new DBUtil.Field("TABLEKEY", Long.valueOf(objTable.table().getTableID()), -5));
      
      sQryTables = sQryTables + " ORDER BY 6,7 ASC";
      ResultSet rsTables = null;
      DBUtil dbCnx = null;
      try
      {
        dbCnx = initCnx();
        rsTables = dbCnx.execQueryPrepareStatement("CSROLETABLES", sQryTables, vFields);
        if (rsTables != null) {
          if (rsTables.next())
          {
            boolean bQuery = ToolsAPI.FieldsValues.getPerm(rsTables.getString("QUERYPERM"));
            boolean bInsert = ToolsAPI.FieldsValues.getPerm(rsTables.getString("INSERTPERM"));
            boolean bUpdate = ToolsAPI.FieldsValues.getPerm(rsTables.getString("UPDATEPERM"));
            boolean bDelete = ToolsAPI.FieldsValues.getPerm(rsTables.getString("DELETEPERM"));
            objTableRights = getTableRights(objTable, bQuery, bInsert, bUpdate, bDelete);
          }
        }
      }
      catch (Exception e)
      {
        clsStaticData.tra.error(e.getMessage(), e);
      }
      finally
      {
        DBUtil.closeRS(rsTables);
        closeCnx(dbCnx);
      }
    }
    return objTableRights;
  }
  
  public Vector<TableRight> getTablesRights()
  {
    Vector<TableRight> vectReturn = new Vector();
    List<DBUtil.Field> vFields = new ArrayList();
    String sQryTables = "SELECT roleTables.TABLEKEY, roleTables.QUERYPERM, roleTables.INSERTPERM, roleTables.UPDATEPERM, roleTables.DELETEPERM, estables.DBNAME, estables.TABLENAME FROM CSROLETABLES roleTables, CSTABLES estables  WHERE roleTables.ROLEKEY = ? AND estables.DKEY = roleTables.TABLEKEY";
    





    vFields.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), -5));
    
    sQryTables = sQryTables + " ORDER BY 6,7 ASC";
    ResultSet rsTables = null;
    DBUtil dbCnx = null;
    try
    {
      dbCnx = initCnx();
      rsTables = dbCnx.execQueryPrepareStatement("CSROLETABLES", sQryTables, vFields);
      if (rsTables != null) {
        while (rsTables.next())
        {
          TableAPI objTable = new TableAPI(rsTables.getLong("TABLEKEY"));
          if (objTable.isValid())
          {
            boolean bQuery = ToolsAPI.FieldsValues.getPerm(rsTables.getString("QUERYPERM"));
            boolean bInsert = ToolsAPI.FieldsValues.getPerm(rsTables.getString("INSERTPERM"));
            boolean bUpdate = ToolsAPI.FieldsValues.getPerm(rsTables.getString("UPDATEPERM"));
            boolean bDelete = ToolsAPI.FieldsValues.getPerm(rsTables.getString("DELETEPERM"));
            TableRight objTableRights = getTableRights(objTable, bQuery, bInsert, bUpdate, bDelete);
            if (objTableRights != null) {
              vectReturn.add(objTableRights);
            }
          }
        }
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      DBUtil.closeRS(rsTables);
      closeCnx(dbCnx);
    }
    return vectReturn;
  }
  
  private TableRight getTableRights(TableAPI objTable, boolean bQuery, boolean bInsert, boolean bUpdate, boolean bDelete)
  {
    TableRight objTableRights = null;
    if (objTable.isValid()) {
      objTableRights = new TableRight(objTable, new Boolean(bQuery), new Boolean(bInsert), new Boolean(bUpdate), new Boolean(bDelete));
    }
    return objTableRights;
  }
  
  public Vector<TableAPI> getAppsTables()
  {
    Vector<TableAPI> vectReturn = new Vector();
    
    TreeMap<String, TableAPI> hshAppsTables = new TreeMap();
    Vector<AppAPI> vectApps = getApplications();
    for (int i = 0; i < vectApps.size(); i++)
    {
      AppAPI objApp = (AppAPI)vectApps.get(i);
      Vector<TableAPI> vectTables = objApp.getTables(null);
      for (int j = 0; j < vectTables.size(); j++)
      {
        TableAPI objTable = (TableAPI)vectTables.get(j);
        if (!hshAppsTables.containsKey(objTable.getTable().getDBName() + "." + objTable.getTable().getTableName())) {
          hshAppsTables.put(objTable.getTable().getDBName() + "." + objTable.getTable().getTableName(), objTable);
        }
      }
    }
    Iterator<String> iterator = hshAppsTables.keySet().iterator();
    while (iterator.hasNext())
    {
      String sKey = (String)iterator.next();
      vectReturn.add(hshAppsTables.get(sKey));
    }
    return vectReturn;
  }
  
  public Vector<TableRight> getTablesRights(AppAPI objApp, String sDBName)
  {
    Vector<TableRight> vectReturn;
    if ((objApp == null) || (!objApp.isValid()))
    {
      vectReturn = getTablesRights();
    }
    else
    {
      List<DBUtil.Field> vFields = new ArrayList();
      vectReturn = new Vector();
      String sQryTables = "SELECT roleTables.TABLEKEY, roleTables.QUERYPERM, roleTables.INSERTPERM, roleTables.UPDATEPERM, roleTables.DELETEPERM, estables.DBNAME, estables.TABLENAME FROM CSROLETABLES roleTables, CSAPPTABLES appTables, CSTABLES estables  WHERE ROLEKEY = ? AND appTables.TABLEKEY = roleTables.TABLEKEY AND estables.DKEY = appTables.TABLEKEY AND appTables.APPKEY = ? AND appTables.PERM =?";
      










      vFields.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), -5));
      vFields.add(new DBUtil.Field("APPKEY", Long.valueOf(objApp.getApp().getAppID()), -5));
      vFields.add(new DBUtil.Field("PERM", "yes", 12));
      if ((sDBName != null) && (!sDBName.equals("")))
      {
        sQryTables = sQryTables + " AND estables.DBNAME = ?";
        vFields.add(new DBUtil.Field("DBNAME", sDBName, 12));
      }
      sQryTables = sQryTables + " ORDER BY 6,7 ASC";
      ResultSet rsTables = null;
      DBUtil dbCnx = null;
      try
      {
        dbCnx = initCnx();
        rsTables = dbCnx.execQueryPrepareStatement("CSROLETABLES", sQryTables, vFields);
        if (rsTables != null) {
          while (rsTables.next())
          {
            TableAPI objTable = new TableAPI(rsTables.getLong("TABLEKEY"));
            if (objTable.isValid())
            {
              boolean bQuery = ToolsAPI.FieldsValues.getPerm(rsTables.getString("QUERYPERM"));
              boolean bInsert = ToolsAPI.FieldsValues.getPerm(rsTables.getString("INSERTPERM"));
              
              boolean bUpdate = ToolsAPI.FieldsValues.getPerm(rsTables.getString("UPDATEPERM"));
              
              boolean bDelete = ToolsAPI.FieldsValues.getPerm(rsTables.getString("DELETEPERM"));
              
              TableRight objtableRights = new TableRight(objTable, new Boolean(bQuery), new Boolean(bInsert), new Boolean(bUpdate), new Boolean(bDelete));
              
              vectReturn.add(objtableRights);
            }
          }
        }
      }
      catch (Exception e)
      {
        clsStaticData.tra.error(e.getMessage(), e);
      }
      finally
      {
        DBUtil.closeRS(rsTables);
        closeCnx(dbCnx);
      }
    }
    return vectReturn;
  }
  
  public int getMissingUsersCount(HashMap<String, String> usersFilter)
  {
    ResultSet rs = null;
    DBUtil dbData = null;
    int usersCount = 0;
    try
    {
      dbData = initCnx();
      
      StringBuilder query = new StringBuilder();
      List<DBUtil.Field> fields = new ArrayList();
      fields.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), 2));
      
      query.append("SELECT count(*) as rowcount FROM ( ");
      
      query.append(" SELECT csu.DKEY, csu.USERCODE, csu.LASTNAME, csu.FIRSTNAME");
      query.append(" FROM " + "CSUSER".toString() + " csu WHERE NOT EXISTS ( ");
      query.append(" SELECT csur.USERKEY FROM CSUSERROLES csur where csur.USERKEY = csu.DKEY");
      query.append(" AND csur.ROLEKEY = ? )");
      if (usersFilter != null) {
        for (Entry<String, String> entry : usersFilter.entrySet())
        {
          String fieldName = ((String)entry.getKey()).toLowerCase();
          String fieldValue = (String)entry.getValue();
          if (clsStaticData.dPortalUpperCase()) {
            fieldName = fieldName.toUpperCase();
          }
          query.append(" AND (" + fieldName + " LIKE ? OR " + fieldName + " LIKE ? OR " + fieldName + " LIKE ? )");
          fields.add(new DBUtil.Field(fieldName, "%" + fieldValue + "%", 12));
          fields.add(new DBUtil.Field(fieldName, "%" + fieldValue.toLowerCase() + "%", 12));
          fields.add(new DBUtil.Field(fieldName, "%" + fieldValue.toUpperCase() + "%", 12));
        }
      }
      query.append(" ) ");
      
      rs = dbData.execQueryPrepareStatement("CSUSER".toString(), query.toString(), fields, 1003, 1007);
      if ((rs != null) && (rs.next())) {
        usersCount = rs.getInt("rowcount");
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      DBUtil.closeRS(rs);
      closeCnx(dbData);
    }
    return usersCount;
  }
  
  public int getUsersCount(HashMap<String, String> usersFilter)
    throws SQLException
  {
    ResultSet rs = null;
    DBUtil dbData = null;
    int usersCount = 0;
    try
    {
      dbData = initCnx();
      
      StringBuilder query = new StringBuilder();
      List<DBUtil.Field> fields = new ArrayList();
      fields.add(new DBUtil.Field("nop", Long.valueOf(this.theRole.lRoleID), 2));
      
      query.append("SELECT COUNT(*) as rowcount FROM ( ");
      query.append("SELECT csu.DKEY, LASTNAME, FIRSTNAME, SERVICE");
      query.append(" FROM CSUSER csu join CSUSERROLES csur on csur.USERKEY = csu.DKEY");
      query.append(" WHERE ROLEKEY = ? ");
      if (usersFilter != null) {
        for (Entry<String, String> entry : usersFilter.entrySet())
        {
          String fieldName = ((String)entry.getKey()).toLowerCase();
          String fieldValue = (String)entry.getValue();
          if (clsStaticData.dPortalUpperCase()) {
            fieldName = fieldName.toUpperCase();
          }
          query.append(" AND (" + fieldName + " LIKE ? OR " + fieldName + " LIKE ? OR " + fieldName + " LIKE ? )");
          fields.add(new DBUtil.Field(fieldName, "%" + fieldValue + "%", 12));
          fields.add(new DBUtil.Field(fieldName, "%" + fieldValue.toLowerCase() + "%", 12));
          fields.add(new DBUtil.Field(fieldName, "%" + fieldValue.toUpperCase() + "%", 12));
        }
      }
      query.append(" )");
      rs = dbData.execQueryPrepareStatement("CSUSER".toString(), query.toString(), fields, 1003, 1007);
      if ((rs != null) && (rs.next())) {
        usersCount = rs.getInt("rowcount");
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      DBUtil.closeRS(rs);
      closeCnx(dbData);
    }
    return usersCount;
  }
  
  public Vector<UserAPI> getUsers()
  {
    if (this.theRole.userKeys == null)
    {
      Vector<UserAPI> vReturn = getUsers(null, null, null, -1, -1);
      this.theRole.userKeys = vReturn;
    }
    return this.theRole.userKeys;
  }
  
  protected void clearUsersCache()
  {
    this.theRole.userKeys = null;
  }
  
  public List<UserAPI> getMissingUsers(int limit, int page, HashMap<String, String> usersFilter)
  {
    List<UserAPI> otherUsers = new ArrayList();
    
    ResultSet rsUsers = null;
    DBUtil dbCnx = null;
    try
    {
      List<DBUtil.Field> fields = new ArrayList();
      fields.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), 2));
      
      StringBuilder query = new StringBuilder();
      query.append("SELECT csu.DKEY, csu.USERCODE, csu.LASTNAME, csu.FIRSTNAME, csu.SERVICE");
      query.append(" FROM " + "CSUSER".toString() + " csu WHERE NOT EXISTS ( ");
      query.append(" SELECT csur.USERKEY FROM CSUSERROLES csur where csur.USERKEY = csu.DKEY");
      query.append(" AND csur.ROLEKEY = ? )");
      if (usersFilter != null) {
        for (Entry<String, String> entry : usersFilter.entrySet())
        {
          String fieldName = ((String)entry.getKey()).toLowerCase();
          String fieldValue = (String)entry.getValue();
          if (clsStaticData.dPortalUpperCase()) {
            fieldName = fieldName.toUpperCase();
          }
          query.append(" AND (csu." + fieldName + " LIKE ? OR csu." + fieldName + " LIKE ? OR csu." + fieldName + " LIKE ? )");
          fields.add(new DBUtil.Field(fieldName, "%" + fieldValue + "%", 12));
          fields.add(new DBUtil.Field(fieldName, "%" + fieldValue.toLowerCase() + "%", 12));
          fields.add(new DBUtil.Field(fieldName, "%" + fieldValue.toUpperCase() + "%", 12));
        }
      }
      dbCnx = initCnx();
      if ((limit > 0) && (page > 0)) {
        rsUsers = new ESResultSet(query.toString(), fields, limit, page, dbCnx, ESResultSet.MODE.LAZY);
      } else {
        rsUsers = dbCnx.execQueryPrepareStatement("CSUSER".toString(), query.toString(), fields, 1003, 1007);
      }
      if (rsUsers != null) {
        while (rsUsers.next())
        {
          UserAPI objUsr = new UserAPI(rsUsers.getLong("DKEY"));
          otherUsers.add(objUsr);
        }
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      DBUtil.closeRS(rsUsers);
      closeCnx(dbCnx);
    }
    return otherUsers;
  }
  
  public Vector<UserAPI> getUsers(AppAPI objApp, String sFieldsFilterOrderBy, HashMap<String, String> usersFilter, int limit, int page)
  {
    Vector<UserAPI> vectReturn = new Vector();
    
    List<DBUtil.Field> vFields = new Vector();
    if ((sFieldsFilterOrderBy == null) || (sFieldsFilterOrderBy.length() == 0)) {
      sFieldsFilterOrderBy = "USERCODE";
    }
    String sQryUsers;
    if ((objApp != null) && (objApp.isValid()))
    {
      vFields.add(new DBUtil.Field("nop", Long.valueOf(this.theRole.lRoleID), 2));
      vFields.add(new DBUtil.Field("nop", Long.valueOf(objApp.getApp().getAppID()), 2));
      
      sQryUsers = "SELECT usr.DKEY, " + sFieldsFilterOrderBy + " FROM " + "CSUSER" + " usr, " + "CSUSERROLES" + " usrrole, " + "CSROLEAPPS" + " roleapp" + " WHERE " + "usr." + "DKEY" + " = " + "usrrole." + "USERKEY" + " AND " + "roleapp." + "ROLEKEY" + " = " + "usrrole." + "ROLEKEY" + " AND " + "usrrole." + "ROLEKEY" + "=? AND " + "roleapp." + "APPKEY" + "=?";
    }
    else
    {
      vFields.add(new DBUtil.Field("nop", Long.valueOf(this.theRole.lRoleID), 2));
      
      sQryUsers = "SELECT usr.DKEY," + sFieldsFilterOrderBy + " FROM " + "CSUSER" + " usr, " + "CSUSERROLES" + " usrrole " + " WHERE " + "usr." + "DKEY" + " = " + "usrrole." + "USERKEY" + " AND " + "usrrole." + "ROLEKEY" + "=?";
    }
    if (usersFilter != null) {
      for (Entry<String, String> entry : usersFilter.entrySet())
      {
        String fieldName = ((String)entry.getKey()).toLowerCase();
        String fieldValue = (String)entry.getValue();
        if (clsStaticData.dPortalUpperCase()) {
          fieldName = fieldName.toUpperCase();
        }
        sQryUsers = sQryUsers + " AND (" + fieldName + " LIKE ? OR " + fieldName + " LIKE ? OR " + fieldName + " LIKE ? )";
        vFields.add(new DBUtil.Field(fieldName, "%" + fieldValue + "%", 12));
        vFields.add(new DBUtil.Field(fieldName, "%" + fieldValue.toLowerCase() + "%", 12));
        vFields.add(new DBUtil.Field(fieldName, "%" + fieldValue.toUpperCase() + "%", 12));
      }
    }
    sQryUsers = sQryUsers + " ORDER BY " + sFieldsFilterOrderBy;
    
    ResultSet rsUsers = null;
    DBUtil dbCnx = null;
    try
    {
      dbCnx = initCnx();
      if ((limit > 0) && (page > 0)) {
        rsUsers = new ESResultSet(sQryUsers, vFields, limit, page, dbCnx, ESResultSet.MODE.LAZY);
      } else {
        rsUsers = dbCnx.execQueryPrepareStatement("CSUSER".toString(), sQryUsers, vFields, 1003, 1007);
      }
      if (rsUsers != null) {
        while (rsUsers.next())
        {
          UserAPI objUsr = new UserAPI(rsUsers.getLong("DKEY"));
          vectReturn.add(objUsr);
        }
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      DBUtil.closeRS(rsUsers);
      closeCnx(dbCnx);
    }
    return vectReturn;
  }
  
  public Vector<UserAPI> getUsersRole()
  {
    List<DBUtil.Field> vFieldsRS = new ArrayList();
    vFieldsRS.add(new DBUtil.Field("DKEY"));
    List<DBUtil.Field> vFieldsWhere = new ArrayList();
    vFieldsWhere.add(new DBUtil.Field("ROLE", Long.valueOf(getRole().getRoleID()), -5));
    Vector<UserAPI> vectReturn = new Vector();
    ResultSet rsUsers = null;
    DBUtil dbCnx = null;
    try
    {
      dbCnx = initCnx();
      rsUsers = dbCnx.execQueryPrepareStatement("CSUSER", vFieldsRS, vFieldsWhere);
      if (rsUsers != null) {
        while (rsUsers.next())
        {
          UserAPI objUsr = new UserAPI(rsUsers.getLong(1));
          vectReturn.add(objUsr);
        }
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      DBUtil.closeRS(rsUsers);
      closeCnx(dbCnx);
    }
    return vectReturn;
  }
  
  public boolean removeRoleUsers()
    throws ESException
  {
    DBUtil dbCnx = null;
    boolean bReturn = false;
    List<DBUtil.Field> whereFields = new ArrayList();
    whereFields.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), -5));
    try
    {
      dbCnx = initCnx();
      if (SqlTool.selectCount(dbCnx, "CSUSERROLES", whereFields) > 0) {
        dbCnx.execDeletePrepareStatement("CSUSERROLES", whereFields);
      }
      bReturn = true;
    }
    catch (Exception e)
    {
      throw new ESException(e.getMessage(), null);
    }
    finally
    {
      closeCnx(dbCnx);
    }
    clearUsersCache();
    return bReturn;
  }
  
  public boolean removeApplication(AppAPI objApp)
  {
    DBUtil dbCnx = null;
    
    boolean bReturn = false;
    List<DBUtil.Field> whereFields = new ArrayList();
    whereFields.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), -5));
    whereFields.add(new DBUtil.Field("APPKEY", Long.valueOf(objApp.getApp().getAppID()), -5));
    try
    {
      dbCnx = initCnx();
      dbCnx.execDeletePrepareStatement("CSROLEAPPS", whereFields);
      bReturn = true;
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      closeCnx(dbCnx);
    }
    return bReturn;
  }
  
  public boolean removeRoleApps()
    throws ESException
  {
    DBUtil dbCnx = null;
    
    boolean bReturn = false;
    List<DBUtil.Field> whereFields = new ArrayList();
    whereFields.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), -5));
    try
    {
      dbCnx = initCnx();
      if (SqlTool.selectCount(dbCnx, "CSROLEAPPS", whereFields) > 0) {
        dbCnx.execDeletePrepareStatement("CSROLEAPPS", whereFields);
      }
      bReturn = true;
    }
    catch (Exception e)
    {
      throw new ESException(e.getMessage(), null);
    }
    finally
    {
      closeCnx(dbCnx);
    }
    return bReturn;
  }
  
  public boolean removeMenu(MenuAPI objMenu)
  {
    DBUtil dbCnx = null;
    
    boolean bReturn = false;
    List<DBUtil.Field> whereFields = new ArrayList();
    whereFields.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), -5));
    whereFields.add(new DBUtil.Field("MENUKEY", Long.valueOf(objMenu.getMenu().getMenuID()), -5));
    try
    {
      dbCnx = initCnx();
      if (SqlTool.selectCount(dbCnx, "CSROLEMENUS", whereFields) > 0) {
        dbCnx.execDeletePrepareStatement("CSROLEMENUS", whereFields);
      }
      bReturn = true;
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      closeCnx(dbCnx);
    }
    return bReturn;
  }
  
  public boolean removeRoleMenus()
    throws ESException
  {
    DBUtil dbCnx = null;
    
    boolean bReturn = false;
    List<DBUtil.Field> whereFields = new ArrayList();
    whereFields.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), -5));
    try
    {
      dbCnx = initCnx();
      if (SqlTool.selectCount(dbCnx, "CSROLEMENUS", whereFields) > 0) {
        dbCnx.execDeletePrepareStatement("CSROLEMENUS", whereFields);
      }
      bReturn = true;
    }
    catch (Exception e)
    {
      throw new ESException(e.getMessage(), null);
    }
    finally
    {
      closeCnx(dbCnx);
    }
    return bReturn;
  }
  
  public boolean removeTable(TableAPI objTable)
  {
    DBUtil dbCnx = null;
    
    boolean bReturn = false;
    List<DBUtil.Field> whereFields = new ArrayList();
    whereFields.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), -5));
    whereFields.add(new DBUtil.Field("TABLEKEY", Long.valueOf(objTable.getTable().getTableID()), -5));
    try
    {
      dbCnx = initCnx();
      if (SqlTool.selectCount(dbCnx, "CSROLETABLES", whereFields) > 0) {
        dbCnx.execDeletePrepareStatement("CSROLETABLES", whereFields);
      }
      bReturn = true;
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      closeCnx(dbCnx);
    }
    return bReturn;
  }
  
  public boolean removeRoleTables()
    throws ESException
  {
    DBUtil dbCnx = null;
    
    boolean bReturn = false;
    List<DBUtil.Field> whereFields = new ArrayList();
    whereFields.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), -5));
    try
    {
      dbCnx = initCnx();
      if (SqlTool.selectCount(dbCnx, "CSROLETABLES", whereFields) > 0) {
        dbCnx.execDeletePrepareStatement("CSROLETABLES", whereFields);
      }
      bReturn = true;
    }
    catch (Exception e)
    {
      throw new ESException(e.getMessage(), null);
    }
    finally
    {
      closeCnx(dbCnx);
    }
    return bReturn;
  }
  
  public boolean removeRoleForms()
    throws ESException
  {
    DBUtil dbCnx = null;
    
    boolean bReturn = false;
    List<DBUtil.Field> whereFields = new ArrayList();
    whereFields.add(new DBUtil.Field("ROLEKEY", Long.valueOf(this.theRole.lRoleID), -5));
    try
    {
      dbCnx = initCnx();
      if (SqlTool.selectCount(dbCnx, "CSROLEFORMS", whereFields) > 0) {
        dbCnx.execDeletePrepareStatement("CSROLEFORMS", whereFields);
      }
      bReturn = true;
    }
    catch (Exception e)
    {
      throw new ESException(e.getMessage(), null);
    }
    finally
    {
      closeCnx(dbCnx);
    }
    return bReturn;
  }
  
  public boolean removeRoleFilters()
    throws ESException
  {
    DBUtil dbCnx = null;
    
    boolean bReturn = false;
    List<DBUtil.Field> whereFields = new ArrayList();
    whereFields.add(new DBUtil.Field("ROLENAME", this.theRole.getRoleName(), 12));
    try
    {
      dbCnx = initCnx();
      if (SqlTool.selectCount(dbCnx, "CSFILTER", whereFields) > 0) {
        dbCnx.execDeletePrepareStatement("CSFILTER", whereFields);
      }
      bReturn = true;
    }
    catch (Exception e)
    {
      throw new ESException(e.getMessage(), null);
    }
    finally
    {
      closeCnx(dbCnx);
    }
    return bReturn;
  }
  
  public boolean removeRolePerms()
    throws ESException
  {
    DBUtil dbCnx = null;
    
    boolean bReturn = false;
    try
    {
      dbCnx = initCnx();
      List<DBUtil.Field> whereFields = new ArrayList();
      whereFields.add(new DBUtil.Field("PE_ACTORTYPE", "role", 12));
      whereFields.add(new DBUtil.Field("PE_ACTOR", this.theRole.getRoleName(), 12));
      whereFields.add(new DBUtil.Field("PE_URI", "LIKE", "esdb://" + clsStaticData.strSecurityDB + "/" + "CSUSERBASKETS" + "/%", 12));
      if (SqlTool.selectCount(dbCnx, "CSPERM", whereFields) > 0) {
        dbCnx.execDeletePrepareStatement("CSPERM", whereFields);
      }
      whereFields.clear();
      whereFields.add(new DBUtil.Field("PE_ACTORTYPE", "role", 12));
      whereFields.add(new DBUtil.Field("PE_ACTOR", this.theRole.getRoleName(), 12));
      whereFields.add(new DBUtil.Field("PE_URI", "LIKE", "esdb://" + clsStaticData.strSecurityDB + "/" + "CSUSERPORTLETS" + "/%", 12));
      if (SqlTool.selectCount(dbCnx, "CSPERM", whereFields) > 0) {
        dbCnx.execDeletePrepareStatement("CSPERM", whereFields);
      }
      whereFields.clear();
      whereFields.add(new DBUtil.Field("PE_ACTORTYPE", "role", 12));
      whereFields.add(new DBUtil.Field("PE_ACTOR", this.theRole.getRoleName(), 12));
      whereFields.add(new DBUtil.Field("PE_URI", "LIKE", "esdb://" + clsStaticData.strSecurityDB + "/" + "CSROLE" + "/" + String.valueOf(this.theRole.getRoleID()), 12));
      if (SqlTool.selectCount(dbCnx, "CSPERM", whereFields) > 0) {
        dbCnx.execDeletePrepareStatement("CSPERM", whereFields);
      }
      bReturn = true;
    }
    catch (Exception e)
    {
      bReturn = false;
      throw new ESException(e.getMessage(), null);
    }
    finally
    {
      closeCnx(dbCnx);
    }
    return bReturn;
  }
  
  public boolean removeRolePortlets()
    throws ESException
  {
    DBUtil dbCnx = null;
    boolean bReturn = false;
    List<DBUtil.Field> whereFields = new ArrayList();
    whereFields.add(new DBUtil.Field("ROLECODE", this.theRole.getRoleName(), 12));
    try
    {
      dbCnx = initCnx();
      if (SqlTool.selectCount(dbCnx, "CSUSERPORTLETS", whereFields) > 0) {
        dbCnx.execDeletePrepareStatement("CSUSERPORTLETS", whereFields);
      }
      bReturn = true;
    }
    catch (Exception e)
    {
      throw new ESException(e.getMessage(), null);
    }
    finally
    {
      closeCnx(dbCnx);
    }
    return bReturn;
  }
  
  public boolean removeRoleBaskets()
    throws ESException
  {
    DBUtil dbCnx = null;
    boolean bReturn = false;
    List<DBUtil.Field> whereFields = new ArrayList();
    whereFields.add(new DBUtil.Field("ROLENAME", this.theRole.getRoleName(), 12));
    try
    {
      dbCnx = initCnx();
      if (SqlTool.selectCount(dbCnx, "CSUSERBASKETS", whereFields) > 0) {
        dbCnx.execDeletePrepareStatement("CSUSERBASKETS", whereFields);
      }
      bReturn = true;
    }
    catch (Exception e)
    {
      throw new ESException(e.getMessage(), null);
    }
    finally
    {
      closeCnx(dbCnx);
    }
    return bReturn;
  }
  
  public int removeBasket(String sBasketName)
  {
    DBUtil dbCnx = null;
    int iReturn = 0;
    List<DBUtil.Field> whereFields = new ArrayList();
    whereFields.add(new DBUtil.Field("ROLENAME", this.theRole.getRoleName(), 12));
    whereFields.add(new DBUtil.Field("BASKETNAME", sBasketName, 12));
    try
    {
      dbCnx = initCnx();
      if (SqlTool.selectCount(dbCnx, "CSUSERBASKETS", whereFields) > 0) {
        iReturn = dbCnx.execDeletePrepareStatement("CSUSERBASKETS", whereFields);
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      closeCnx(dbCnx);
    }
    return iReturn;
  }
  
  public int removeFilter(String sFilterName)
  {
    DBUtil dbCnx = null;
    int iReturn = 0;
    List<DBUtil.Field> whereFields = new ArrayList();
    whereFields.add(new DBUtil.Field("ROLENAME", this.theRole.getRoleName(), 12));
    whereFields.add(new DBUtil.Field("FILTERNAME", sFilterName, 12));
    try
    {
      dbCnx = initCnx();
      if (SqlTool.selectCount(dbCnx, "CSFILTER", whereFields) > 0) {
        iReturn = dbCnx.execDeletePrepareStatement("CSFILTER", whereFields);
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      closeCnx(dbCnx);
    }
    return iReturn;
  }
  
  public boolean assignBasket(String sBasketName, String sBasketType)
  {
    DBUtil dbCnx = null;
    boolean bReturn = false;
    Vector<DBUtil.Field> vectFields = new Vector();
    vectFields.add(new DBUtil.Field("ROLENAME", this.theRole.sRoleName));
    vectFields.add(new DBUtil.Field("BASKETNAME", sBasketName));
    vectFields.add(new DBUtil.Field("BASKETTYPE", sBasketType));
    try
    {
      dbCnx = initCnx();
      dbCnx.execInsertPrepareStatement("CSUSERBASKETS", vectFields);
      bReturn = true;
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      closeCnx(dbCnx);
    }
    return bReturn;
  }
  
  public boolean assignFilter(String sFilterName, String sFilterType, String sFilter, String sDBName, String sTableName)
  {
    DBUtil dbCnx = null;
    boolean bReturn = false;
    Vector<DBUtil.Field> vectFields = new Vector();
    
    vectFields.add(new DBUtil.Field("ROLENAME", this.theRole.sRoleName));
    vectFields.add(new DBUtil.Field("FILTERNAME", sFilterName));
    vectFields.add(new DBUtil.Field("FILTERTYPE", sFilterType));
    vectFields.add(new DBUtil.Field("FILTERTEXT", sFilter));
    vectFields.add(new DBUtil.Field("DBNAME", sDBName));
    vectFields.add(new DBUtil.Field("TABLENAME", sTableName));
    try
    {
      dbCnx = initCnx();
      dbCnx.execInsertPrepareStatement("CSFILTER", vectFields);
      bReturn = true;
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      closeCnx(dbCnx);
    }
    return bReturn;
  }
  
  public int hashCode()
  {
    return super.hashCode();
  }
  
  public boolean equals(Object obj)
  {
    RoleAPI role = (RoleAPI)obj;
    if (role == null) {
      return false;
    }
    return getRole().getRoleName().equals(role.getRole().getRoleName());
  }
  
  public Vector<Tag> getCategories()
  {
    if (this.theRole.roleCategories == null) {
      this.theRole.roleCategories = new TagAPI().getCategoriesByRole(this.theRole.getRoleID());
    }
    return this.theRole.roleCategories;
  }
  
  private void addTableRight(Element eltDom, String sLabelRight, Boolean bRightValue)
  {
    eltDom.setAttribute(sLabelRight, ToolsAPI.FieldsValues.getPerm(bRightValue.booleanValue()));
  }
  
  public Element toJDOMReport()
  {
    Element eltReturn = getJDOM();
    

    Vector<AppAPI> vectApps = getApplications();
    
    Element eltAppsRole = new Element(CoreMng.Params._sCstAppsCategory);
    for (int i = 0; i < vectApps.size(); i++)
    {
      AppAPI objAppRole = (AppAPI)vectApps.get(i);
      Element eltApp = objAppRole.getJDOM();
      

      Vector<MenuAPI> vectAppMenus = getMenus(objAppRole, null, true, null);
      
      Element eltMenusRole = new Element(CoreMng.Params._sCstMenusCategory);
      for (int j = 0; j < vectAppMenus.size(); j++)
      {
        MenuAPI objMenuRole = (MenuAPI)vectAppMenus.get(j);
        eltMenusRole.addContent(objMenuRole.getJDOM());
      }
      eltApp.addContent(eltMenusRole);
      
      Vector<TableRight> vectAppTables = getTablesRights(objAppRole, null);
      
      Element eltTables = new Element(CoreMng.Params._sCstTablesCategory);
      for (int j = 0; j < vectAppTables.size(); j++)
      {
        TableRight objTableRightRole = (TableRight)vectAppTables.get(j);
        
        Element eltTableRight = objTableRightRole.getObjTable().getJDOM();
        addTableRight(eltTableRight, "QUERYPERM", objTableRightRole.getRightQuery());
        
        addTableRight(eltTableRight, "UPDATEPERM", objTableRightRole.getRightUpdate());
        
        addTableRight(eltTableRight, "DELETEPERM", objTableRightRole.getRightDelete());
        
        addTableRight(eltTableRight, "INSERTPERM", objTableRightRole.getRightInsert());
        

        eltTables.addContent(eltTableRight);
      }
      eltApp.addContent(eltTables);
      

      Vector<UserAPI> vectAppUsers = getUsers(objAppRole, null, null, -1, -1);
      
      Element eltUsers = new Element(CoreMng.Params._sCstUsersCategory);
      for (int j = 0; j < vectAppUsers.size(); j++)
      {
        UserAPI objUserRole = (UserAPI)vectAppUsers.get(j);
        eltUsers.addContent(objUserRole.getJDOM());
      }
      eltApp.addContent(eltUsers);
      
      eltAppsRole.addContent(eltApp);
    }
    eltReturn.addContent(eltAppsRole);
    

    Vector<MenuAPI> vectMenus = getMenus();
    
    Element eltMenusRole = new Element(CoreMng.Params._sCstMenusCategory);
    for (int i = 0; i < vectMenus.size(); i++)
    {
      MenuAPI objMenuRole = (MenuAPI)vectMenus.get(i);
      eltMenusRole.addContent(objMenuRole.getJDOM());
    }
    eltReturn.addContent(eltMenusRole);
    

    Vector<TableRight> vecTables = getTablesRights();
    
    Element eltTables = new Element(CoreMng.Params._sCstTablesCategory);
    for (int i = 0; i < vecTables.size(); i++)
    {
      TableRight objTableRightRole = (TableRight)vecTables.get(i);
      
      Element eltTableRight = objTableRightRole.getObjTable().getJDOM();
      addTableRight(eltTableRight, "QUERYPERM", objTableRightRole.getRightQuery());
      addTableRight(eltTableRight, "UPDATEPERM", objTableRightRole.getRightUpdate());
      addTableRight(eltTableRight, "DELETEPERM", objTableRightRole.getRightDelete());
      addTableRight(eltTableRight, "INSERTPERM", objTableRightRole.getRightInsert());
      
      eltTables.addContent(eltTableRight);
    }
    eltReturn.addContent(eltTables);
    

    Vector<UserAPI> vectUsers = getUsers();
    
    Element eltUsers = new Element(CoreMng.Params._sCstUsersCategory);
    for (int i = 0; i < vectUsers.size(); i++)
    {
      UserAPI objUserRole = (UserAPI)vectUsers.get(i);
      eltUsers.addContent(objUserRole.getJDOM());
    }
    eltReturn.addContent(eltUsers);
    
    return eltReturn;
  }
  
  public void close() {}
}
