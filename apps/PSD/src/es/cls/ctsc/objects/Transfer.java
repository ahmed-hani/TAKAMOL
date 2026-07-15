package es.cls.ctsc.objects;

import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import com.google.common.base.Strings;
import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang.StringUtils;
import org.jdom.CDATA;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.control.ControlFactory;
import es.cls.core.control.impl.ControlID;
import es.cls.core.db.DBUtil;
import es.cls.core.db.ModifyFcts;
import es.cls.core.db.TableDesc;
import es.cls.core.db.transaction.RecordSet.DBPool;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.coreext.definitions.ObjectList;
import es.cls.coreext.definitions.ObjectsFactory;
import es.cls.ctsc.bam.Audit;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.notificationservice.CTSNotificationService;
import es.cls.ctsc.objects.config.Configuration;
import es.cls.ctsc.objects.model.CTSMailTask;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.objects.transfer.Recepient;
import es.cls.ctsc.objects.transfer.TransferData;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.ctsc.utilities.PSDUtils;
import es.cls.fld.Folder;
import es.cls.fld.Item;
import es.cls.services.CTSCService;
import es.cts.CTSService;

public class Transfer
  extends ACTSDBObject
{
  private static final String dPortalDBName = "dPortal";
  private static final String ctsDBName = "CTS";
  
  public Transfer()
    throws Exception
  {
    super("CTS_TRANSFER");
  }
  
  public Transfer(String id)
    throws Exception
  {
    super("CTS_TRANSFER", id);
  }
  
  public List<Transfer> getChildren()
    throws Exception
  {
    CTSObjectsFactory<Transfer> fct = new CTSObjectsFactory(Transfer.class, "CTS_TRANSFER");
    return fct.list("select * from CTS_TRANSFER where PARENT_TRANSFER=" + getID() + " order by " + "DKEY");
  }
  
  public void changeStatusTablet(String status, String transNote)
    throws Exception
  {
    if (!status.equalsIgnoreCase(getStatus()))
    {
      long lBegin = System.currentTimeMillis();
      ArrayList<ArrayList<String>> arrerr = new ArrayList();
      ModifyFcts modify = new ModifyFcts(arrerr);
      try
      {
        setAttribute("TRANSFER_STATUS", status);
        setAttribute("TRANSFER_NOTE", transNote);
        
        save(modify);
        TransferHistory th = new TransferHistory();
        th.setAttribute("FOLDER_ID", getFolderID());
        th.setAttribute("TRANSFER_ID", getID());
        th.setAttribute("TRANSFER_PRIORITY", getAttribute("TRANSFER_PRIORITY"));
        th.setAttribute("TRANSFER_STATUS", status);
        th.setAttribute("TRANSFER_TYPE", getAttribute("TRANSFER_TYPE"));
        th.setAttribute("TRANSFER_FROM_DEPT", CurrentCTSPreferences.getUserDepartement());
        th.setAttribute("TRANSFER_DATE", new Date());
        

        th.save(modify);
        

        modify.commitDBUtilPool();
        long lEnd = System.currentTimeMillis();
        modify.doJobOnCommit(Long.valueOf(lEnd - lBegin));
      }
      catch (Exception e)
      {
        modify.rollBackDBUtilPool();
        throw e;
      }
      finally
      {
        modify.closeDBUtilPool();
      }
    }
  }
  
  public String getParentID()
  {
    return getStringAttribute("PARENT_TRANSFER", "-1");
  }
  
  public String getStatus()
  {
    return getStringAttribute("TRANSFER_STATUS", "");
  }
  
  public String getToDepartement()
  {
    return getStringAttribute("TRANSFER_TO_DEPT", "");
  }
  
  public String getToUser()
  {
    return getStringAttribute("TRANSFER_TO", "");
  }
  
  public String getFolderID()
  {
    return getStringAttribute("FOLDER_ID", "");
  }
  
  public Folder getFolder()
  {
    return new Folder(getFolderID());
  }
  
  public String getType()
  {
    return getStringAttribute("TRANSFER_TYPE", "");
  }
  
  public String getTransferDate()
  {
    return getStringAttribute("TRANSFER_DATE", "-");
  }
  
  public String getTransferTime()
  {
    return getStringAttribute("TRANSFER_TIME", "");
  }
  
  public void changeStatus(String status, String transNote, String token)
    throws Exception
  {
    if (!status.equalsIgnoreCase(getStatus()))
    {
      long lBegin = System.currentTimeMillis();
      ArrayList<ArrayList<String>> arrerr = new ArrayList();
      ModifyFcts modify = new ModifyFcts(arrerr);
      try
      {
        setAttribute("TRANSFER_STATUS", status);
        

        setAttribute("CLOSE_REASON", transNote);
        setAttribute("CLOSEDBY_ID", token);
		if(!CurrentCTSPreferences.getCtsUserId().equals(token) || CurrentCTSPreferences.isDelegationMode()) {
			setAttribute(Table.DELEGATE_FOR, CurrentESSession.getUserCode());
		}
		Date date = new Date();
		setAttribute("CLOSED_DATE", date);
        

        save(modify);
        
        TransferHistory th = new TransferHistory();
        th.setAttribute("FOLDER_ID", getFolderID());
        th.setAttribute("TRANSFER_ID", getID());
        th.setAttribute("TRANSFER_PRIORITY", getAttribute("TRANSFER_PRIORITY"));
        th.setAttribute("TRANSFER_STATUS", status);
        th.setAttribute("TRANSFER_TYPE", getAttribute("TRANSFER_TYPE"));
        
        th.setAttribute("TRANSFER_FROM_DEPT", getAttribute("TRANSFER_FROM_DEPT"));
        
        th.setAttribute("TRANSFER_PARENT", getAttribute("PARENT_TRANSFER"));
        
        th.setAttribute("TRANSFER_DATE", new Date());
		if(!CurrentCTSPreferences.getCtsUserId().equals(token) || CurrentCTSPreferences.isDelegationMode()){
          th.setAttribute("DELEGATE_FOR", CurrentCTSPreferences.getCtsUser());
          th.setAttribute("TRANSFER_FROM", CurrentCTSPreferences.getCtsUser());
          th.setAttribute("TRANSFER_TO", CurrentCTSPreferences.getCtsUser());
        }
        else
        {
          th.setAttribute("TRANSFER_FROM", CurrentESSession.getUserCode());
          th.setAttribute("TRANSFER_TO", CurrentESSession.getUserCode());
        }
        th.save(modify);
        

        modify.commitDBUtilPool();
        long lEnd = System.currentTimeMillis();
        modify.doJobOnCommit(Long.valueOf(lEnd - lBegin));
      }
      catch (Exception e)
      {
        modify.rollBackDBUtilPool();
        throw e;
      }
      finally
      {
        modify.closeDBUtilPool();
      }
    }
  }
  
  public static Transfer findfromfolderReferenceforCurrentUser(String reference)
    throws Exception
  {
    Transfer ret = null;
    List<FolderTransfer> list = new FolderTransfer().getCorreRecord(reference);
    if (list.size() > 0) {
      ret = new Transfer(((FolderTransfer)list.get(0)).getStringAttribute("TRANSFER_ID", ""));
    }
    return ret;
  }
  
  public boolean canOpen()
  {
    return (CurrentCTSPreferences.getCtsUser().equalsIgnoreCase(getToUser())) || (CurrentCTSPreferences.getUserDepartement().equalsIgnoreCase(getToDepartement())) || (CurrentCTSPreferences.getCtsUser().equalsIgnoreCase(getStringAttribute("TRANSFER_FROM", ""))) || (CurrentCTSPreferences.getCtsUser().equalsIgnoreCase(getStringAttribute("DELEGATE_FOR", "")));
  }
  
  public boolean canOpenHTML()
  {
    return (CurrentCTSPreferences.getCtsUser().equalsIgnoreCase(getToUser())) || 
      (CurrentCTSPreferences.getUserDepartement().equalsIgnoreCase(getToDepartement())) || 
      (CurrentCTSPreferences.getCtsUser().equalsIgnoreCase(getStringAttribute("TRANSFER_FROM", ""))) || 
      (CurrentCTSPreferences.getCtsUser().equalsIgnoreCase(getStringAttribute("DELEGATE_FOR", ""))) || 
      (CurrentCTSPreferences.getUserDepartments().contains(CurrentCTSPreferences.getUserDepartement()));
  }
  
  public boolean canEdit()
  {
    boolean canedit = getType().equals("TO");
    if (canedit) {
      canedit = !getStatus().equalsIgnoreCase("closed");
    }
    if (canedit)
    {
      String touser = getToUser();
      if ((touser != null) && (touser.length() > 0)) {
        canedit = touser.equalsIgnoreCase(CurrentCTSPreferences.getCtsUser());
      }
    }
    return canedit;
  }
  
  public String getParentTransfer(String transferId)
    throws Exception
  {
    String parentTransfer = null;
    DBUtil db = null;
    ResultSet rs = null;
    CTSCService service = (CTSCService)clsStaticData.getService("ctsc");
    String dbname = service.getDBName();
    try
    {
      CTSObjectsFactory<Transfer> fct = new CTSObjectsFactory(Transfer.class, "CTS_TRANSFER");
      db = new DBUtil(dbname);
      String sql = "SELECT PARENT_TRANSFER FROM CTS_TRANSFER WHERE DKEY = " + transferId;
      rs = db.execQuery(sql);
      List<Transfer> transfer = fct.list(sql);
      Transfer tran = (Transfer)transfer.get(0);
      parentTransfer = tran.getStringAttribute("PARENT_TRANSFER", "");
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      DBUtil.closeRS(rs);
      DBUtil.close(db);
    }
    return parentTransfer;
  }
  
  public void updateStatus(String parentTransfer, String transferStatus)
  {
    try
    {
      Transfer t = new Transfer(parentTransfer);
      t.setAttribute("TRANSFER_STATUS", transferStatus);
      t.save();
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public void updateOpenedBy(String transferId, String userCode, String delegatedUserGctId)
  {
    try
    {
      Transfer t = new Transfer(transferId);
      CTSObjectsFactory<FolderOpen> fct = new CTSObjectsFactory(FolderOpen.class, "CTS_FOLDER_OPEN");
      String sql = "select * from CTS_FOLDER_OPEN where FOLDER_ID = '" + t.getFolderID() + "' and " + "TRANSFER_ID" + " = '" + t.getID() + "'";
      FolderOpen fOpen = (FolderOpen)fct.GetObject(sql, true);
      if (!fOpen.exists())
      {
        fOpen.setAttribute("USER_CODE", userCode);
        fOpen.setAttribute("FOLDER_ID", t.getFolderID());
        fOpen.setAttribute("TRANSFER_ID", t.getID());
        DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        Calendar cal = Calendar.getInstance();
        fOpen.setAttribute("OPENED_BY_DATE", dateFormat.format(cal.getTime()));
        if (!delegatedUserGctId.equalsIgnoreCase("0")) {
          fOpen.setAttribute("DELEGATE_BY", delegatedUserGctId);
        }
        fOpen.save();
      }
      else
      {
        fOpen.setAttribute("USER_CODE", userCode);
        DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        Calendar cal = Calendar.getInstance();
        fOpen.setAttribute("OPENED_BY_DATE", dateFormat.format(cal.getTime()));
        if (!delegatedUserGctId.equalsIgnoreCase("0")) {
          fOpen.setAttribute("DELEGATE_BY", delegatedUserGctId);
        } else {
          fOpen.setAttribute("DELEGATE_BY", "0");
        }
        fOpen.save();
      }
      t.changeReadStatus("0");
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public List<Transfer> getTransferChildren(String parentTransfer) throws Exception {
	  CTSObjectsFactory<Transfer> fct = new CTSObjectsFactory(Transfer.class, "CTS_TRANSFER");
	    String sql = "SELECT * FROM CTS_TRANSFER WHERE PARENT_TRANSFER = " + parentTransfer;
	    List<Transfer> transfer = fct.list(sql);
	    return transfer;
  }
  
  public List<Transfer> getTransferChild(String parentTransfer)
    throws Exception
  {
    CTSObjectsFactory<Transfer> fct = new CTSObjectsFactory(Transfer.class, "CTS_TRANSFER");
    String sql = "SELECT PARENT_TRANSFER FROM CTS_TRANSFER WHERE PARENT_TRANSFER = " + parentTransfer;
    List<Transfer> transfer = fct.list(sql);
    return transfer;
  }
  
  public void delete(ModifyFcts modify)
    throws Exception
  {
    super.delete(modify);
    DBUtil db = modify.getFromDBUtilPool(getDBName());
    String sqlTransferHistory = "DELETE FROM CTS_TRANSFER_HISTORY   WHERE TRANSFER_ID = " + getID();
    db.execModify(sqlTransferHistory);
  }
  
  public Boolean checkControleRecall(String parentTransfer)
  {
    DBUtil db = null;
    ResultSet rs = null;
    CTSCService service = (CTSCService)clsStaticData.getService("ctsc");
    String dbname = service.getDBName();
    Boolean size = null;
    try
    {
      db = new DBUtil(dbname);
      String sql = "SELECT TRANSFER_STATUS FROM CTS_TRANSFER WHERE PARENT_TRANSFER = " + parentTransfer + " AND " + "TRANSFER_STATUS" + " NOT IN ('Inbox', 'Withdrawn')";
      rs = db.execQuery(sql);
      size = Boolean.valueOf(rs.next());
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      DBUtil.close(db);
      DBUtil.closeRS(rs);
    }
    return size;
  }
  
  public static JSONArray getMyTaskInfo(String transferId)
    throws Exception
  {
    JSONArray arr = new JSONArray();
    Transfer transfer = new Transfer(transferId);
    
    JSONObject objTRANSFER_PURPOSE = new JSONObject();
    String id = transfer.getStringAttribute("TRANSFER_PURPOSE", "");
    TransferPurpose transferpurpose = new TransferPurpose(id);
    String strTRANSFER_PURPOSE = transferpurpose.getPurposeName();
    objTRANSFER_PURPOSE.put(clsStaticData.transKeyWord("TRANSFER_PURPOSE", CurrentESSession.getPreferedUserLanguage()), strTRANSFER_PURPOSE);
    
    arr.put(objectName(transfer, "TRANSFER_FROM"))
      .put(objectName(transfer, "TRANSFER_TO"))
      .put(objectName(transfer, "TRANSFER_TO_DEPT"))
      .put(objectName(transfer, "TRANSFER_DATE"))
      .put(objectName(transfer, "TRANSFER_NOTE"))
      .put(objectName(transfer, "TRANSFER_SUBJECT"))
      .put(objTRANSFER_PURPOSE)
      .put(objectName(transfer, "DUEDATE"));
    return arr;
  }
  
  public static JSONObject objectName(Transfer transfer, String field)
    throws JSONException
  {
    JSONObject object = new JSONObject();
    String str = transfer.getStringAttribute(field, "");
    object.put(clsStaticData.transKeyWord(field, CurrentESSession.getPreferedUserLanguage()), str);
    return object;
  }
  
  public String getDepartmentTransfer(String transferId)
  {
    String departTransfer = null;
    DBUtil db = null;
    ResultSet rs = null;
    CTSCService service = (CTSCService)clsStaticData.getService("ctsc");
    String dbname = service.getDBName();
    try
    {
      CTSObjectsFactory<Transfer> fct = new CTSObjectsFactory(Transfer.class, "CTS_TRANSFER");
      db = new DBUtil(dbname);
      String sql = "SELECT TRANSFER_FROM_DEPT FROM CTS_TRANSFER WHERE DKEY = " + transferId;
      rs = db.execQuery(sql);
      List<Transfer> transfer = fct.list(sql);
      Transfer tran = (Transfer)transfer.get(0);
      departTransfer = tran.getStringAttribute("TRANSFER_FROM_DEPT", "");
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      DBUtil.closeRS(rs);
      DBUtil.close(db);
    }
    return departTransfer;
  }
  
  public void audit(String transStatus, Transfer transfer)
    throws Exception
  {
    switch (transStatus)
    {
    case "View": 
      auditAction(transfer, "VIEWCORRESPONDENCE");
      break;
    case "Print": 
      auditAction(transfer, "PRINT");
      break;
    case "Export": 
      auditAction(transfer, "EXPORT");
      break;
    }
  }
  
  public void auditAction(Transfer transfer, String action)
    throws Exception
  {
    Audit audit = new Audit(transfer, action);
    audit.insert();
  }
  
  public int numbOfParents(String foldId)
  {
    DBUtil db = null;
    ResultSet rs = null;
    CTSCService service = (CTSCService)clsStaticData.getService("ctsc");
    String dbname = service.getDBName();
    int result = 0;
    try
    {
      db = new DBUtil(dbname);
      String sql = "SELECT COUNT(1) cnt FROM CTS_TRANSFER where FOLDER_ID = " + foldId;
      rs = db.execQuery(sql);
      while (rs.next()) {
        result = rs.getInt("cnt");
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      DBUtil.closeRS(rs);
      DBUtil.close(db);
    }
    return result;
  }
  
  public void generateReferenceNumber(ModifyFcts modify)
    throws Exception
  {
    Folder f = getFolder();
    String reference = f.getStringAttribute("REFERENCE_NUMBER");
    String tag = f.getStringAttribute("TYPE");
    if (((reference == null) || (reference.trim().length() == 0)) && (tag != null))
    {
      Configuration conf = CTSConfig.getConfigurationForAuser(new HashtableParams(), CurrentESSession.getUserCode());
      String folderview = conf.getNode(tag).getAttributes().getString("folderView");
      if ((folderview == null) || (folderview.length() == 0)) {
        folderview = "CSFOLDER";
      }
      folderview = folderview.replace("${se.language1}", CurrentESSession.getPreferedUserLanguage());
      TableDesc tdesc = new TableDesc(getDBName(), folderview);
      String strIdValue = getGeneratedReferenceNumber(f);
      f.setAttribute("REFERENCE_NUMBER", strIdValue);
      DBUtil db = modify.getFromDBUtilPool(getDBName());
      Vector<DBUtil.Field> vFields = new Vector();
      vFields.add(new DBUtil.Field("REFERENCE_NUMBER", strIdValue));
      Vector<DBUtil.Field> wherefields = new Vector();
      wherefields.add(new DBUtil.Field("DKEY", f.getId()));
      db.execUpdatePrepareStatement(tdesc.getDBTable(), vFields, wherefields);
      modify.commitDBUtilPool();
    }
  }
  
  public void generateReferenceNumber(DBPool pool)
    throws Exception
  {
    Folder f = getFolder();
    String reference = f.getStringAttribute("REFERENCE_NUMBER");
    String tag = f.getStringAttribute("TYPE");
    if (((reference == null) || (reference.trim().length() == 0)) && (tag != null))
    {
      Configuration conf = CTSConfig.getConfigurationForAuser(new HashtableParams(), CurrentESSession.getUserCode());
      String folderview = conf.getNode(tag).getAttributes().getString("folderView");
      if ((folderview == null) || (folderview.length() == 0)) {
        folderview = "CSFOLDER";
      }
      TableDesc tdesc = new TableDesc(getDBName(), folderview);
      String strIdValue = getGeneratedReferenceNumber(f);
      f.setAttribute("REFERENCE_NUMBER", strIdValue);
      DBUtil db = pool.getConnection(getDBName());
      Vector<DBUtil.Field> vFields = new Vector();
      vFields.add(new DBUtil.Field("REFERENCE_NUMBER", strIdValue));
      Vector<DBUtil.Field> wherefields = new Vector();
      wherefields.add(new DBUtil.Field("DKEY", f.getId()));
      db.execUpdatePrepareStatement(tdesc.getDBTable(), vFields, wherefields);
      pool.commit();
    }
  }
  
  public String getGeneratedReferenceNumber(Folder f)
    throws Exception
  {
    String strIdValue = "";
    String tag = f.getStringAttribute("TYPE");
    Configuration conf = CTSConfig.getConfigurationForAuser(new HashtableParams(), CurrentESSession.getUserCode());
    

    String folderview = conf.getNode(tag).getAttributes().getString("sequanceTableViewName");
    
    folderview = folderview.replace("${se.language1}", CurrentESSession.getPreferedUserLanguage());
    if ((folderview == null) || (folderview.length() == 0)) {
      folderview = "CSFOLDER";
    }
    TableDesc tdesc = new TableDesc(getDBName(), folderview);
    ControlFactory ctrlFact = new ControlFactory(tdesc, "REFERENCE_NUMBER");
    
    ControlID ctrlId = ctrlFact.getControlID();
    if (ctrlId != null)
    {
      Hashtable<String, Object> htdata = new Hashtable();
      htdata.putAll(f.getAttributes());
      Item master = f.getMasterItem();
      if (master != null) {
        htdata.putAll(f.getMasterItem().getAttributes());
      }
      String counterFormat = tdesc.getControlItem("REFERENCE_NUMBER", "counterFormat", "");
      if (counterFormat.endsWith(";")) {
        counterFormat = counterFormat.substring(0, counterFormat.length() - 1);
      }
      String refNumberFormat = tdesc.getControlItem("REFERENCE_NUMBER", "refNumberFormat", "");
      if (refNumberFormat.endsWith(";")) {
        refNumberFormat = refNumberFormat.substring(0, refNumberFormat.length() - 1);
      }
      strIdValue = ctrlId.fillControlIdReference(counterFormat, refNumberFormat, htdata);
      
      strIdValue = strIdValue.replace("\\u202B", "?");
      strIdValue = strIdValue.replace("\\u202C", "?");
      strIdValue = returnReferenceNumber(strIdValue);
    }
    return strIdValue;
  }
  
  public String getGeneratedDecisionReferenceNumber(Folder f)
    throws Exception
  {
    String strIdValue = "";
    String tag = f.getStringAttribute("TYPE");
    Configuration conf = CTSConfig.getConfigurationForAuser(new HashtableParams(), CurrentESSession.getUserCode());
    

    String folderview = conf.getNode(tag).getAttributes().getString("sequanceTableViewName");
    
    folderview = folderview.replace("${se.language1}", CurrentESSession.getPreferedUserLanguage());
    if ((folderview == null) || (folderview.length() == 0)) {
      folderview = "CSFOLDER";
    }
    TableDesc tdesc = new TableDesc(getDBName(), folderview);
    ControlFactory ctrlFact = new ControlFactory(tdesc, "DECISION_REFERENCE_NUMBER");
    
    ControlID ctrlId = ctrlFact.getControlID();
    if (ctrlId != null)
    {
      Hashtable<String, Object> htdata = new Hashtable();
      htdata.putAll(f.getAttributes());
      Item master = f.getMasterItem();
      if (master != null) {
        htdata.putAll(f.getMasterItem().getAttributes());
      }
      String counterFormat = tdesc.getControlItem("DECISION_REFERENCE_NUMBER", "counterFormat", "");
      if (counterFormat.endsWith(";")) {
        counterFormat = counterFormat.substring(0, counterFormat.length() - 1);
      }
      String refNumberFormat = tdesc.getControlItem("DECISION_REFERENCE_NUMBER", "refNumberFormat", "");
      if (refNumberFormat.endsWith(";")) {
        refNumberFormat = refNumberFormat.substring(0, refNumberFormat.length() - 1);
      }
      strIdValue = ctrlId.fillControlIdReference(counterFormat, refNumberFormat, htdata);
      
      strIdValue = strIdValue.replace("\\u202B", "?");
      strIdValue = strIdValue.replace("\\u202C", "?");
      strIdValue = returnReferenceNumber(strIdValue);
    }
    return strIdValue;
  }
  
  public String generateCtrElement(String year)
    throws Exception
  {
    String folderview = "CSFOLDER_OUT";
    TableDesc tdesc = new TableDesc(getDBName(), folderview);
    ControlFactory ctrlFact = new ControlFactory(tdesc, "REFERENCE_NUMBER");
    ControlID ctrlId = ctrlFact.getControlID();
    String ctrElement = "";
    DBUtil dbSys = null;
    try
    {
      dbSys = new DBUtil();
      dbSys.setAutoCommit(false);
      ctrElement = ctrlId.getCtrElement(year, dbSys);
      dbSys.commit();
    }
    catch (Exception e)
    {
      if (dbSys != null) {
        dbSys.rollback();
      }
      throw e;
    }
    finally
    {
      DBUtil.close(dbSys);
    }
    return ctrElement;
  }
  
  public Element getTransferViewJdom()
    throws Exception
  {
    Folder f = getFolder();
    Object reference = f.getAttribute("REFERENCE_NUMBER");
    
    Element root = new Element("TRANSFER");
    addElement(root, "REFERENCE", reference);
    addElement(root, "SENDING_ENTITY", getSendingEntity());
    addElement(root, "RECEIVING_ENTITY", getReceivingEntity());
    addElement(root, "DOCUMENT_NUMBER", f.getId());
    addElement(root, "REGISTRED_BY", getStringAttribute("TRANSFER_BY", ""));
    addElement(root, "DATE", getStringAttribute("TRANSFER_DATE", ""));
    addElement(root, "SUBJECT", getStringAttribute("TRANSFER_SUBJECT", ""));
    return root;
  }
  
  public String getReceivingEntity()
    throws ESException
  {
    String ret = "";
    String dept = "";
    if (getToDepartement().length() > 0) {
      dept = clsStaticData.transKeyWord(getToDepartement(), CurrentESSession.getPreferedUserLanguage());
    }
    String user = "";
    if (getToUser().length() > 0)
    {
      UserAPI uapi = new UserAPI(getToUser());
      user = uapi.getUser().getUserFirstName();
    }
    ret = dept;
    if (ret.length() > 0)
    {
      if (user.length() > 0) {
        ret = ret + "/" + user;
      }
    }
    else {
      ret = user;
    }
    return ret;
  }
  
  public String getSendingEntity()
    throws ESException
  {
    String ret = "";
    String dept = "";
    if (getFromDepartement().length() > 0) {
      dept = clsStaticData.transKeyWord(getFromDepartement(), CurrentESSession.getPreferedUserLanguage());
    }
    String user = "";
    if (getFromUser().length() > 0)
    {
      UserAPI uapi = new UserAPI(getFromUser());
      user = uapi.getUser().getUserFirstName();
    }
    ret = dept;
    if (ret.length() > 0)
    {
      if (user.length() > 0) {
        ret = ret + "/" + user;
      }
    }
    else {
      ret = user;
    }
    return ret;
  }
  
  private String getFromUser()
  {
    return getStringAttribute("TRANSFER_FROM", "");
  }
  
  private String getFromDepartement()
  {
    return getStringAttribute("TRANSFER_FROM_DEPT", "");
  }
  
  private void addElement(Element root, String name, Object value)
  {
    if ((root != null) && 
      (name != null))
    {
      Element elt = new Element(name);
      if (value != null) {
        elt.addContent(new CDATA(value.toString()));
      }
      root.addContent(elt);
    }
  }
  
  public List<Transfer> getChildrenOfParentTransfer(String parentTransfer)
    throws Exception
  {
    CTSObjectsFactory<Transfer> fct = new CTSObjectsFactory(Transfer.class, "CTS_TRANSFER");
    return fct.list("select * from CTS_TRANSFER where PARENT_TRANSFER=" + parentTransfer + " order by " + "DKEY");
  }
  
  public JSONArray replyToUsers(String transferId, String type, String note, String delegateUser, String delegateDept)
  {
    JSONArray result = new JSONArray();
    ArrayList<Recepient> rec = new ArrayList();
    Transfer transfer = null;
    try
    {
      transfer = new Transfer(transferId);
      Audit audit = new Audit(transfer, "SEND");
      audit.insert();
      if (type.equalsIgnoreCase("all"))
      {
        String parentId = transfer.getParentID();
        List<Transfer> allTrans = transfer.getChildrenOfParentTransfer(parentId);
        for (int i = 0; i < allTrans.size(); i++)
        {
          Transfer trans = (Transfer)allTrans.get(i);
          String toDep = trans.getToDepartement();
          String toUser = trans.getToUser();
          if (!toDep.isEmpty())
          {
            Recepient toRec = new Recepient(Recepient.ActorType.ROLE, toDep, Recepient.TransferType.TO);
            rec.add(toRec);
          }
          if ((!toUser.isEmpty()) && (!toUser.equalsIgnoreCase(CurrentCTSPreferences.getCtsUser())))
          {
            Recepient toRec = new Recepient(Recepient.ActorType.USER, toUser, Recepient.TransferType.TO);
            rec.add(toRec);
          }
        }
      }
      String to = transfer.getStringAttribute("TRANSFER_FROM", "");
      Recepient toRec = new Recepient(Recepient.ActorType.USER, to, Recepient.TransferType.TO);
      rec.add(toRec);
      
      String purpose = transfer.getStringAttribute("TRANSFER_PURPOSE", "");
      String subject = transfer.getStringAttribute("TRANSFER_SUBJECT", "");
      
      String user = StringUtils.isNotBlank(delegateUser) ? delegateUser : CurrentCTSPreferences.getCtsUser();
      String department = StringUtils.isNotBlank(delegateDept) ? delegateDept : CurrentCTSPreferences.getUserDepartement();
      
      TransferData transferData = new TransferData(transfer, rec, purpose, subject, note);
      transferData.createTransfers(user, department);
      result.put("SUCCESS");
    }
    catch (Exception e)
    {
      result.put(e.getMessage());
      e.printStackTrace();
    }
    return result;
  }
  
  public void replyToUser(String transferId, String note, String delegateUser, String delegateDept)
  {
    ArrayList<Recepient> rec = new ArrayList();
    Transfer transfer = null;
    try
    {
      transfer = new Transfer(transferId);
      



      String to = transfer.getStringAttribute("TRANSFER_FROM", "");
      Recepient toRec = new Recepient(Recepient.ActorType.USER, to, Recepient.TransferType.TO);
      rec.add(toRec);
      
      String purpose = transfer.getStringAttribute("TRANSFER_PURPOSE", "");
      String subject = transfer.getStringAttribute("TRANSFER_SUBJECT", "");
      
      String user = StringUtils.isNotBlank(delegateUser) ? delegateUser : CurrentCTSPreferences.getCtsUser();
      String department = StringUtils.isNotBlank(delegateDept) ? delegateDept : CurrentCTSPreferences.getUserDepartement();
      
      TransferData transferData = new TransferData(transfer, rec, purpose, subject, note);
      transferData.createTransfers(user, department);
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public void replyToAll(String transferId, String instruction, String delegateUser, String delegateDept)
  {
    ArrayList<Recepient> rec = new ArrayList();
    Transfer transfer = null;
    try
    {
      transfer = new Transfer(transferId);
      



      String parentId = transfer.getParentID();
      Transfer parentTransfer = new Transfer(parentId);
      List<Transfer> allTrans = transfer.getChildrenOfParentTransfer(parentId);
      for (int i = 0; i < allTrans.size(); i++)
      {
        Transfer trans = (Transfer)allTrans.get(i);
        String toDep = trans.getToDepartement();
        if ((!parentTransfer.getStringAttribute("TRANSFER_TO", "").equalsIgnoreCase("")) || 
        
          (!toDep.equals(parentTransfer.getStringAttribute("TRANSFER_TO_DEPT", ""))))
        {
          String toUser = trans.getToUser();
          if ((!toDep.isEmpty()) && (!transferId.equalsIgnoreCase(trans.getID())))
          {
            Recepient toRec = new Recepient(Recepient.ActorType.ROLE, toDep, Recepient.TransferType.TO);
            rec.add(toRec);
          }
          if ((!toUser.isEmpty()) && (!transferId.equalsIgnoreCase(trans.getID())))
          {
            Recepient toRec = new Recepient(Recepient.ActorType.USER, toUser, Recepient.TransferType.TO);
            rec.add(toRec);
          }
        }
      }
      if (parentTransfer.getStringAttribute("TRANSFER_TO", "").equalsIgnoreCase(""))
      {
        String to = parentTransfer.getStringAttribute("TRANSFER_TO_DEPT", "");
        Recepient toRec = new Recepient(Recepient.ActorType.ROLE, to, Recepient.TransferType.TO);
        rec.add(toRec);
      }
      else
      {
        String to = parentTransfer.getStringAttribute("TRANSFER_TO", "");
        Recepient toRec = new Recepient(Recepient.ActorType.USER, to, Recepient.TransferType.TO);
        rec.add(toRec);
      }
      String purpose = transfer.getStringAttribute("TRANSFER_PURPOSE", "");
      String subject = transfer.getStringAttribute("TRANSFER_SUBJECT", "");
      
      String user = StringUtils.isNotBlank(delegateUser) ? delegateUser : CurrentCTSPreferences.getCtsUser();
      String department = StringUtils.isNotBlank(delegateDept) ? delegateDept : CurrentCTSPreferences.getUserDepartement();
      TransferData transferData = new TransferData(transfer, rec, purpose, subject, instruction);
      transferData.createTransfers(user, department);
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public void replyToStructure(String transferId, String instruction, String delegateUser, String delegateDept)
  {
    ArrayList<Recepient> rec = new ArrayList();
    Transfer transfer = null;
    try
    {
      transfer = new Transfer(transferId);
      Audit audit = new Audit(transfer, "SEND");
      audit.insert();
      
      String toDep = transfer.getStringAttribute("TRANSFER_FROM_DEPT", "");
      Recepient toRec = new Recepient(Recepient.ActorType.ROLE, toDep, Recepient.TransferType.TO);
      rec.add(toRec);
      
      String purpose = transfer.getStringAttribute("TRANSFER_PURPOSE", "");
      String subject = transfer.getStringAttribute("TRANSFER_SUBJECT", "");
      
      String user = StringUtils.isNotBlank(delegateUser) ? delegateUser : CurrentCTSPreferences.getCtsUser();
      String department = StringUtils.isNotBlank(delegateDept) ? delegateDept : CurrentCTSPreferences.getUserDepartement();
      TransferData transferData = new TransferData(transfer, rec, purpose, subject, instruction);
      transferData.createTransfers(user, department);
      
      updateFollowup(transfer.getFolderID(),transferId,department);
      
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public JSONArray getUsers(String transferId, String type)
  {
    JSONArray result = new JSONArray();
    Transfer trans = null;
    try
    {
      trans = new Transfer(transferId);
      String user = CurrentCTSPreferences.getCtsUser();
      if (type.equalsIgnoreCase("all"))
      {
        String parentId = trans.getParentID();
        List<Transfer> allTrans = trans.getChildrenOfParentTransfer(parentId);
        for (int i = 0; i < allTrans.size(); i++)
        {
          Transfer transfers = (Transfer)allTrans.get(i);
          String toDep = transfers.getToDepartement();
          String toUser = transfers.getToUser();
          if (!toDep.isEmpty()) {
            result.put(toDep);
          }
          if ((!toUser.isEmpty()) && (!toUser.equalsIgnoreCase(user)))
          {
            UserAPI userName = new UserAPI(toUser);
            String fullName = userName.getUser().getUserFirstMenu();
            result.put(fullName);
          }
        }
      }
      String to = trans.getStringAttribute("TRANSFER_FROM", "");
      if (!to.isEmpty())
      {
        UserAPI userName = new UserAPI(to);
        String fullName = userName.getUser().getUserFirstName();
        result.put(fullName);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return result;
  }
  
  public String returnReferenceNumber(String ctrlValue)
  {
    String strCtrlValue = ctrlValue;
    int strCtrlIndex = ctrlValue.indexOf("}");
    if (strCtrlIndex > -1)
    {
      strCtrlValue = "";
      String strCtrlSep = ctrlValue.substring(strCtrlIndex + 1, strCtrlIndex + 2);
      String[] strCtrl = ctrlValue.split(strCtrlSep);
      for (int i = 0; i < strCtrl.length; i++) {
        if (strCtrl[i].indexOf("${") == -1) {
          strCtrlValue = strCtrlValue + strCtrl[i] + strCtrlSep;
        }
      }
      if (strCtrlValue.endsWith(strCtrlSep)) {
        strCtrlValue = strCtrlValue.substring(0, strCtrlValue.length() - 1);
      }
    }
    return strCtrlValue;
  }
  
  public void changeReadStatus(String status)
    throws Exception
  {
    setAttribute("IS_NEW", status);
    save();
  }
  
  public static String createMultiTransfers(String data)
  {
    String retVal = "";
    JSONObject jsonTrans = null;
    Recepient.ActorType actorType = null;
    ArrayList<Recepient> recepient = new ArrayList<Recepient>();
    String recName = "";
    String outMessage = "";
    try
    {
      JSONObject jsonData = new JSONObject(data);
      JSONArray jsonTransfers = jsonData.getJSONArray("transfers");
      
      String token = jsonData.get("token").toString();
      String delegateUser = jsonData.get("delegateUserGctId").toString();
      String delegateDept = "";
     //   delegateDept = jsonData.get("delegateStructureGctId").toString();
      String documentId = jsonData.get("document").toString();
      String transferId = jsonData.get("parentTransfer").toString();
      String delegate = jsonData.has("delegateFor") ? jsonData.get("delegateFor").toString() : "";
      String department = "";
      String[] transferIds;
      String[] documentIds;
      String user; 
      String advSearchPriv = jsonData.has("AdvSearchPriv")?jsonData.getString("AdvSearchPriv"):"";
      if(advSearchPriv != null & advSearchPriv.equals("2")) 
      {
      //here to change From_Dept and To_Dept because it's being transfer from AdvancedSearchPrivilge feature
    	  
      Transfer parent  = new Transfer(transferId);
      department = parent.getStringAttribute("TRANSFER_TO_DEPT", department);
      transferIds = transferId.split(",");
      documentIds = documentId.split(",");
      //make it static as admin
      user = StringUtils.isNotBlank(delegateUser) ? delegateUser : "admin"; 
      //here change the dept to be from
      department = StringUtils.isNotBlank(delegateDept) ? delegateDept : department; 
      }
      else{
    	   transferIds = transferId.split(",");
           documentIds = documentId.split(",");
           user = StringUtils.isNotBlank(delegateUser) ? delegateUser : CurrentCTSPreferences.getCtsUser();
          department = StringUtils.isNotBlank(delegateDept) ? delegateDept : CurrentCTSPreferences.getUserDepartement(); 

      }
      String recID = "0000000 ";
      String depIds = "000000 ";
//      String privacy = "1";
//      if(jsonTransfers.getJSONObject(0).has("correspPrivacyLevel"))
//    	  privacy = jsonTransfers.getJSONObject(0).getString("correspPrivacyLevel");

      JSONArray correspondenceDataArray = new JSONArray();
      JSONArray sessionIdArr = new JSONArray();
      ConcurrentHashMap<String, Vector<String>> activeUserIds = CTSNotificationService.getActiveUserIds();
      for (int i = 0; i < jsonTransfers.length(); i++)
      {
        jsonTrans = (JSONObject)jsonTransfers.get(i);
        String cced = jsonTrans.get("CCed").toString();
        String physicPaper = "";
        
        if(jsonTrans.has("PhysicPaper"))
        	physicPaper = jsonTrans.get("PhysicPaper").toString();
        
        Recepient.TransferType transfType = cced.equalsIgnoreCase("false") ? Recepient.TransferType.TO : Recepient.TransferType.CC;
        String publicNote = jsonTrans.get("PublicComment").toString();
        String subject = jsonTrans.get("Comments").toString();
        String duedate = jsonTrans.get("TransferDueDate").toString();
//        String genericId = jsonTrans.get("genericId").toString();//RecipientGctId
        String RecipientGctId = jsonTrans.get("RecipientGctId").toString();//RecipientIsContact
       // String RecipientIsContact = jsonTrans.get("RecipientIsContact").toString();
        String transfer_to_id = "";
        String transfer_to_dept_id=jsonTrans.get("RecipientGctId").toString();
        String origanaldoc = "";
        if(jsonTrans.has("OriginalTransfer")){        	
        	origanaldoc = jsonTrans.get("OriginalTransfer").toString();
        }else{
        	origanaldoc = "0";
        }
        
//        if(genericId.contains("_"))
//        {
//        	transfer_to_dept_id =genericId.split("_")[0];
//        	transfer_to_id=RecipientGctId;
//        	genericId = genericId.split("_")[0];
//        	RoleAPI role = new RoleAPI(Long.parseLong(genericId));
//        	genericId = role.getRole().getRoleName();
//        	
//        }
        
        String DirectResponsibleId  = "";
        if(jsonTrans.has("DirectResponsibleId"))
        {
        	DirectResponsibleId = jsonTrans.get("DirectResponsibleId").toString();
        }
        
        String PhysicalRecipientId = "";
        if(jsonTrans.has("PhysicalRecipientId"))
        {
        	PhysicalRecipientId = jsonTrans.get("PhysicalRecipientId").toString();
        }
        
        String DeliveryTypeId = "";
        if(jsonTrans.has("DeliveryTypeId"))
        {
        	DeliveryTypeId = jsonTrans.get("DeliveryTypeId").toString();
        }
        String AttachmentNb = "";
        if(jsonTrans.has("AttachmentNb"))
        {
        	AttachmentNb = jsonTrans.get("AttachmentNb").toString();
        }
        String FileNb = "";
        if(jsonTrans.has("FileNb"))
        {
        	FileNb = jsonTrans.get("FileNb").toString();
        }
       // String AttachmentNb = jsonTrans.get("AttachmentNb").toString();
      //  String FileNb = jsonTrans.get("FileNb").toString();
        
        String purpose = jsonTrans.get("Purpose").toString();
        String priority = jsonTrans.get("Priority").toString();
        String recId = jsonTrans.get("RecipientGctId").toString();
        String recIsContact = jsonTrans.has("RecipientIsContact") ? jsonTrans.get("RecipientIsContact").toString() : "";
        String recIsGroup = jsonTrans.has("RecipientIsGroup") ? jsonTrans.get("RecipientIsGroup").toString() : "";
        String recIsExternal = jsonTrans.has("isExternal") ? jsonTrans.get("isExternal").toString() : "false";
        if (!recIsExternal.equalsIgnoreCase("true"))
        {
          if (recIsGroup.equalsIgnoreCase("true"))
          {
            int entityType = 1;
            while (entityType < 2)
            {
              CTSGroupDetails ctsGroupDetails = new CTSGroupDetails();
              String entityId = ctsGroupDetails.getEntities(recId, String.valueOf(entityType));
              String[] entityIds = entityId.split(",");
              actorType = String.valueOf(entityType).equalsIgnoreCase("2") ? Recepient.ActorType.USER : Recepient.ActorType.ROLE;
              recepient = new ArrayList();
              for (int j = 0; j < entityIds.length; j++)
              {
                boolean addRec = true;
                boolean isContact = String.valueOf(entityType).equalsIgnoreCase("2");
                if (isContact) {
                  addRec = !new UserAPI(Long.valueOf(entityIds[j]).longValue()).getUser().getUserCode().equalsIgnoreCase(CurrentESSession.getUserCode());
                }
                if (addRec)
                {
                  recName = String.valueOf(entityType).equalsIgnoreCase("2") ? new UserAPI(Long.valueOf(entityIds[j]).longValue()).getUser().getUserCode() : new RoleAPI(Long.valueOf(entityIds[j]).longValue()).getRole().getRoleName();
                  Recepient rec = new Recepient(actorType, recName, transfType);
                  recepient.add(rec);
                }
              }
              for (int j = 0; j < transferIds.length; j++)
              {
                TransferData transferData = new TransferData(new Transfer(transferIds[j]), recepient, purpose, priority, subject, "", CTSUtilities.convertDateFormatTime(duedate), documentIds[j]
                		,DirectResponsibleId,DeliveryTypeId,PhysicalRecipientId,AttachmentNb,FileNb,physicPaper,origanaldoc);
                transferData.setDelegateFor(delegate);
                Transfer t = (Transfer)transferData.createTransfers(user, department).get(0);
                prepareCorrespondenceDataArray(t.getID(), documentIds[j], CurrentCTSPreferences.getCtsUserId(), correspondenceDataArray);
                
                updateFollowup(documentIds[j],transferIds[j],recName);
              }
              entityType++;
//              prepareSessionIdList(actorType, recId, activeUserIds, sessionIdArr, correspondenceDataArray);
            }
          }
          else
          {
            actorType = recIsContact.equalsIgnoreCase("true") ? Recepient.ActorType.USER : Recepient.ActorType.ROLE;
            recName = recIsContact.equalsIgnoreCase("true") ? new UserAPI(Long.valueOf(recId).longValue()).getUser().getUserCode() : new RoleAPI(Long.valueOf(recId).longValue()).getRole().getRoleName();
            Recepient rec = new Recepient(actorType, recName, transfType);
            recepient = new ArrayList();
            recepient.add(rec);
            for (int j = 0; j < transferIds.length; j++)
            {
            	Transfer transfer = new Transfer(transferIds[j]);
              TransferData transferData = new TransferData(transfer, recepient, purpose, priority, subject, "", CTSUtilities.convertDateFormatTime(duedate), documentIds[j]
            		  ,DirectResponsibleId,DeliveryTypeId,PhysicalRecipientId,AttachmentNb,FileNb,physicPaper,origanaldoc);
              transferData.setDelegateFor(delegate);
              Transfer t = (Transfer)transferData.createTransfers(user, department).get(0);
              prepareCorrespondenceDataArray(t.getID(), documentIds[j], CurrentCTSPreferences.getCtsUserId(), correspondenceDataArray);
              
              updateFollowup(documentIds[j],transferIds[j],recName);
            }
//            prepareSessionIdList(actorType, recId, activeUserIds, sessionIdArr, correspondenceDataArray);
            if ((recIsContact != null) && (recIsContact.equalsIgnoreCase("true"))) {
              recID = recID + "," + recId;
            } else {
              depIds = depIds + " , " + recId;
            }
            
            // Send CC for followup department
            if(transfType == Recepient.TransferType.TO)
            {
            	sendCCForFollowup(transferIds, department, user, recName,priority);
            	sendCCForExperts(transferIds, department, user, recName,false);
            }
          }
        }
        else
        {
          actorType = recIsContact.equalsIgnoreCase("true") ? Recepient.ActorType.USER : Recepient.ActorType.ROLE;
          if (CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("EN")) {
            recName = recIsContact.equalsIgnoreCase("true") ? new CTSExternalUser(recId).getFullNameEn() : new CTSExternalOrganization(recId).getStringAttribute("ORG_NAME", "");
          } else {
            recName = recIsContact.equalsIgnoreCase("true") ? new CTSExternalUser(recId).getFullNameAr() : new CTSExternalOrganization(recId).getStringAttribute("ORG_NAME_AR", "");
          }
          Recepient rec = new Recepient(actorType, recId, transfType);
          rec.setIsExternal("1");
          recepient = new ArrayList();
          recepient.add(rec);
          for (int j = 0; j < transferIds.length; j++)
          {
            TransferData transferData = new TransferData(new Transfer(transferIds[j]), recepient, priority, purpose, subject, "", CTSUtilities.convertDateFormatTime(duedate), documentIds[j]
            		,DirectResponsibleId,DeliveryTypeId,PhysicalRecipientId,AttachmentNb,FileNb,physicPaper,origanaldoc);
            transferData.setDelegateFor(delegate);
            Transfer t = (Transfer)transferData.createTransfers(user, department).get(0);
            prepareCorrespondenceDataArray(t.getID(), documentIds[j], CurrentCTSPreferences.getCtsUserId(), correspondenceDataArray);
            
            updateFollowup(documentIds[j],transferIds[j],recName);
          }
//          prepareSessionIdList(actorType, recId, activeUserIds, sessionIdArr, correspondenceDataArray);
        }
      }
      
      /*db = new DBUtil("dPortal");
      String strSql = " Select distinct COALESCE(privacy,'1') as privacy,(select FIRSTNAME from csuser r where r.dkey = s.userkey)  as firstname From CSUSERROLES s where s.userkey in(" + 
        recID + ") or s.rolekey in (" + depIds + ")";
      rs = db.execQuery(strSql);
      while (rs.next())
      {
        int privacyUserRole = Integer.parseInt(rs.getString("PRIVACY"));
        if (privacyUserRole < Integer.parseInt(privacy))
        {
          String firstName = rs.getString("FIRSTNAME");
          if (!outMessage.contains(firstName)) {
            outMessage = outMessage + rs.getString("FIRSTNAME") + ",";
          }
        }
      }*/
      retVal = outMessage;
//      CTSNotificationService.pushNotificationData(null, sessionIdArr, correspondenceDataArray);
    }
    catch (Exception e)
    {
      e.printStackTrace();
      retVal = e.getMessage();
    }
    finally
    {
      //db.close();
    }
    return retVal;
  }
  
  private static void updateFollowup(String folderId, String transferId, String recName) 
  {
		if(PSDUtils.isDepartmentBelongToMinistryOffice(recName)) 
		{
			SqlTool.execute("CTS", "update CTS_TRANSFER css set IS_FOLLOWUP_CLOSED = '1',followup_end_date = sysdate "
								  +"where folder_id = "+folderId+" and TRANSFER_FOLLOWUP = '1' "
								  +"and exists (select 1 from cts_transfer cs where TRANSFER_FOLLOWUP = '1' and cs.folder_id = css.folder_id )");
			
		}
  }
  
   public static String createMultiTransfersSearch(String data,String fromWhere)
  {
    String retVal = "";
    JSONObject jsonTrans = null;
    Recepient.ActorType actorType = null;
    ArrayList<Recepient> recepient = new ArrayList<Recepient>();
    String recName = "";
    String outMessage = "";
    try
    {
      JSONObject jsonData = new JSONObject(data);
      JSONArray jsonTransfers = jsonData.getJSONArray("transfers");
      
      String token = jsonData.get("token").toString();
      String delegateUser = jsonData.get("delegateUserGctId").toString();
      String delegateDept = "";
      //   delegateDept = jsonData.get("delegateStructureGctId").toString();
       String documentId = jsonData.get("document").toString();
      String transferId = jsonData.get("parentTransfer").toString();
      String delegate = jsonData.has("delegateFor") ? jsonData.get("delegateFor").toString() : "";
      
      String[] transferIds = transferId.split(",");
      String[] documentIds = documentId.split(",");
      String user = StringUtils.isNotBlank(delegateUser) ? delegateUser : CurrentCTSPreferences.getCtsUser();
      String department = StringUtils.isNotBlank(delegateDept) ? delegateDept : CurrentCTSPreferences.getUserDepartement();
      
      Transfer tr = new Transfer(transferId);
      department = tr.getStringAttribute("TRANSFER_TO_DEPT", "");
      String recID = "0000000 ";
      String depIds = "000000 ";
      String privacy = jsonTransfers.getJSONObject(0).getString("correspPrivacyLevel");

      JSONArray correspondenceDataArray = new JSONArray();
      JSONArray sessionIdArr = new JSONArray();
      ConcurrentHashMap<String, Vector<String>> activeUserIds = CTSNotificationService.getActiveUserIds();
      for (int i = 0; i < jsonTransfers.length(); i++)
      {
        jsonTrans = (JSONObject)jsonTransfers.get(i);
        String cced = jsonTrans.get("CCed").toString();
        String physicPaper = jsonTrans.get("PhysicPaper").toString();
        String originaldocs = jsonTrans.get("OriginalTransfer").toString();
        Recepient.TransferType transfType = null;
        if("SearchCC".equals(fromWhere))
        {
        	transfType = Recepient.TransferType.CC;
        }
        else
        {
        	transfType = cced.equalsIgnoreCase("false") ? Recepient.TransferType.TO : Recepient.TransferType.CC;
        	
        }
        String publicNote = jsonTrans.get("PublicComment").toString();
        String subject = jsonTrans.get("Comments").toString();
        String duedate = jsonTrans.get("TransferDueDate").toString();
        
        String DirectResponsibleId  = "";
        if(jsonTrans.has("DirectResponsibleId"))
        {
        	DirectResponsibleId = jsonTrans.get("DirectResponsibleId").toString();
        }
        
        String PhysicalRecipientId = "";
        if(jsonTrans.has("PhysicalRecipientId"))
        {
        	PhysicalRecipientId = jsonTrans.get("PhysicalRecipientId").toString();
        }
        
        String DeliveryTypeId = "";
        if(jsonTrans.has("DeliveryTypeId"))
        {
        	DeliveryTypeId = jsonTrans.get("DeliveryTypeId").toString();
        }
        
        String AttachmentNb = jsonTrans.get("AttachmentNb").toString();
        String FileNb = jsonTrans.get("FileNb").toString();
        String genericId = "";
        if(jsonTrans.has("genericId"))
        {
        	genericId  = jsonTrans.get("genericId").toString();
        }
        
        if(genericId.contains("_"))
        {
        	genericId = genericId.split("_")[0];
        	RoleAPI role = new RoleAPI(Long.parseLong(genericId));
        	genericId = role.getRole().getRoleName();
        }
        
        String purpose = jsonTrans.get("Purpose").toString();
        String priority = jsonTrans.get("Priority").toString();
        String recId = jsonTrans.get("RecipientGctId").toString();
        String recIsContact = jsonTrans.has("RecipientIsContact") ? jsonTrans.get("RecipientIsContact").toString() : "";
        String recIsGroup = jsonTrans.has("RecipientIsGroup") ? jsonTrans.get("RecipientIsGroup").toString() : "";
        String recIsExternal = jsonTrans.has("isExternal") ? jsonTrans.get("isExternal").toString() : "false";
        if (!recIsExternal.equalsIgnoreCase("true"))
        {
          if (recIsGroup.equalsIgnoreCase("true"))
          {
            int entityType = 1;
            while (entityType < 3)
            {
              CTSGroupDetails ctsGroupDetails = new CTSGroupDetails();
              String entityId = ctsGroupDetails.getEntities(recId, String.valueOf(entityType));
              String[] entityIds = entityId.split(",");
              actorType = String.valueOf(entityType).equalsIgnoreCase("2") ? Recepient.ActorType.USER : Recepient.ActorType.ROLE;
              recepient = new ArrayList();
              for (int j = 0; j < entityIds.length; j++)
              {
                boolean addRec = true;
                boolean isContact = String.valueOf(entityType).equalsIgnoreCase("2");
                if (isContact) {
                  addRec = !new UserAPI(Long.valueOf(entityIds[j]).longValue()).getUser().getUserCode().equalsIgnoreCase(CurrentESSession.getUserCode());
                }
                if (addRec)
                {
                  recName = String.valueOf(entityType).equalsIgnoreCase("2") ? new UserAPI(Long.valueOf(entityIds[j]).longValue()).getUser().getUserCode() : new RoleAPI(Long.valueOf(entityIds[j]).longValue()).getRole().getRoleName();
                  Recepient rec = new Recepient(actorType, recName, transfType);
                  recepient.add(rec);
                }
              }
              for (int j = 0; j < transferIds.length; j++)
              {
                TransferData transferData = new TransferData(new Transfer(transferIds[j]), recepient, purpose, priority, subject, "", CTSUtilities.convertDateFormatTime(duedate), documentIds[j]
                		,DirectResponsibleId,DeliveryTypeId,PhysicalRecipientId,AttachmentNb,FileNb,physicPaper,genericId,originaldocs);
                transferData.setDelegateFor(delegate);
                Transfer t = (Transfer)transferData.createTransfers(user, department).get(0);
                prepareCorrespondenceDataArray(t.getID(), documentIds[j], CurrentCTSPreferences.getCtsUserId(), correspondenceDataArray);
              }
              entityType++;
              prepareSessionIdList(actorType, recId, activeUserIds, sessionIdArr, correspondenceDataArray);
            }
          }
          else
          {
            actorType = recIsContact.equalsIgnoreCase("true") ? Recepient.ActorType.USER : Recepient.ActorType.ROLE;
            recName = recIsContact.equalsIgnoreCase("true") ? new UserAPI(Long.valueOf(recId).longValue()).getUser().getUserCode() : new RoleAPI(Long.valueOf(recId).longValue()).getRole().getRoleName();
            Recepient rec = new Recepient(actorType, recName, transfType);
            recepient = new ArrayList();
            recepient.add(rec);
            for (int j = 0; j < transferIds.length; j++)
            {
            	Transfer transfer = new Transfer(transferIds[j]);
              TransferData transferData = new TransferData(transfer, recepient, purpose, priority, subject, "", CTSUtilities.convertDateFormatTime(duedate), documentIds[j]
            		  ,DirectResponsibleId,DeliveryTypeId,PhysicalRecipientId,AttachmentNb,FileNb,physicPaper,genericId,originaldocs);
              transferData.setDelegateFor(delegate);
              Transfer t = (Transfer)transferData.createTransfers(user, department).get(0);
              prepareCorrespondenceDataArray(t.getID(), documentIds[j], CurrentCTSPreferences.getCtsUserId(), correspondenceDataArray);
            }
            prepareSessionIdList(actorType, recId, activeUserIds, sessionIdArr, correspondenceDataArray);
            if ((recIsContact != null) && (recIsContact.equalsIgnoreCase("true"))) {
              recID = recID + "," + recId;
            } else {
              depIds = depIds + " , " + recId;
            }
            
            // Send CC for followup department
            if(transfType == Recepient.TransferType.TO)
            {
            	sendCCForFollowup(transferIds, department, user, recName ,priority);
            }
          }
        }
        else
        {
          actorType = recIsContact.equalsIgnoreCase("true") ? Recepient.ActorType.USER : Recepient.ActorType.ROLE;
          if (CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("EN")) {
            recName = recIsContact.equalsIgnoreCase("true") ? new CTSExternalUser(recId).getFullNameEn() : new CTSExternalOrganization(recId).getStringAttribute("ORG_NAME", "");
          } else {
            recName = recIsContact.equalsIgnoreCase("true") ? new CTSExternalUser(recId).getFullNameAr() : new CTSExternalOrganization(recId).getStringAttribute("ORG_NAME_AR", "");
          }
          Recepient rec = new Recepient(actorType, recId, transfType);
          rec.setIsExternal("1");
          recepient = new ArrayList();
          recepient.add(rec);
          for (int j = 0; j < transferIds.length; j++)
          {
            TransferData transferData = new TransferData(new Transfer(transferIds[j]), recepient, priority, purpose, subject, "", CTSUtilities.convertDateFormatTime(duedate), documentIds[j]
            		,DirectResponsibleId,DeliveryTypeId,PhysicalRecipientId,AttachmentNb,FileNb,physicPaper,genericId,originaldocs);
            transferData.setDelegateFor(delegate);
            Transfer t = (Transfer)transferData.createTransfers(user, department).get(0);
            prepareCorrespondenceDataArray(t.getID(), documentIds[j], CurrentCTSPreferences.getCtsUserId(), correspondenceDataArray);
          }
          prepareSessionIdList(actorType, recId, activeUserIds, sessionIdArr, correspondenceDataArray);
        }
      }
      
     /* db = new DBUtil("dPortal");
      String strSql = " Select distinct COALESCE(privacy,'1') as privacy,(select FIRSTNAME from csuser r where r.dkey = s.userkey)  as firstname From CSUSERROLES s where s.userkey in(" + 
        recID + ") or s.rolekey in (" + depIds + ")";
      rs = db.execQuery(strSql);
      while (rs.next())
      {
        int privacyUserRole = Integer.parseInt(rs.getString("PRIVACY"));
        if (privacyUserRole < Integer.parseInt(privacy))
        {
          String firstName = rs.getString("FIRSTNAME");
          if (!outMessage.contains(firstName)) {
            outMessage = outMessage + rs.getString("FIRSTNAME") + ",";
          }
        }
      }*/
      retVal = outMessage;
      CTSNotificationService.pushNotificationData(null, sessionIdArr, correspondenceDataArray);
    }
    catch (Exception e)
    {
      e.printStackTrace();
      retVal = e.getMessage();
    }
    finally
    {
    	/*if(db != null)
    	{
    		db.close();
    	}*/
    }
    return retVal;
  }

/**
   * This method sends a CC transfer for followup department in the following cases:
   *  1- The document priority is high.
   *  2- The transfer is issued from Ministry office or any department belonging to ministry office.
   *  3- There is no CC transfer which is already sent to Followup Department.
   * @param transfer
   * @param department
   */
   public static void sendCCForFollowup(String[] transferIds, String department, String user, String recipient ,String transferPriority) {
		  
		  try
		  {
				for (String transferId : transferIds) {
					Transfer transfer = new Transfer(transferId);
					Folder folder = transfer.getFolder();
					String folderId = (String) folder.getAttribute("DKEY");
					boolean isDocumentImportant = PSDUtils.isDocumentImportant(folderId);

					if (isDocumentImportant|| (int) Integer.valueOf(transferPriority) > 1) {

						//JSONObject document = CTSBaseDocument.getDocumentById(folderId);
						//String type = (String) document.get("Category");
						//JSONArray recipientArr = (JSONArray) document.get("Recipient");
						//JSONObject recipientObj = (JSONObject) recipientArr.get(0);
						//JSONObject senderObj = (JSONObject) document.get("Sender");
						//String source = (String) senderObj.get("GctId");
						//String target = (String) recipientObj.get("GctId");

						// In case of outgoing, check if document is originally
						// exported from any of department belonging to ministry
						// office, otherwise do the check on the transfer_from
						// department
						/*if (type.equalsIgnoreCase("Outgoing")) {
							department = source;
						}*/
						boolean senderBelongToMinistryOffice = PSDUtils.isDepartmentBelongToMinistryOffice(department);
						boolean recipientBelongToMinistryOffice = PSDUtils.isDepartmentBelongToMinistryOffice(recipient);
						// If document is from any department belonging to ministry office or belong to maktab serre and transfer is to any department outside ministry office and secret office.
						if ((senderBelongToMinistryOffice || department.equals("8")) && !recipientBelongToMinistryOffice && !recipient.equals("8")) {
							boolean isFollowupCCExist = isFollowupCCExist(folderId);
							if (!isFollowupCCExist) {
								String transferFromDept = department;
								/*if (type.equalsIgnoreCase("Internal") || type.equalsIgnoreCase("Outgoing")) {
									RoleAPI roleAPI = new RoleAPI(Long.valueOf(source));
									transferFromDept = roleAPI.getRole().getRoleName();
								} else {
									RoleAPI roleAPI = new RoleAPI(Long.valueOf(target));
									transferFromDept = roleAPI.getRole().getRoleName();
								}*/

								String followupDep = PSDUtils.getFollowupDepName();
								// Purpose here should be "للمتابعة"
								String priority = (String) folder.getAttribute("PRIORITY");
								ArrayList<Recepient> recipientLst = new ArrayList<Recepient>();
								recipientLst
										.add(new Recepient(Recepient.ActorType.ROLE, followupDep, Recepient.TransferType.CC));
								TransferData transferData = new TransferData(transfer, recipientLst, "3", priority, "", "", "",
										folderId);
								Transfer t = (Transfer) transferData.createTransfers(user, transferFromDept).get(0);

								t.setAttribute("TRANSFER_FOLLOWUP", "1");
								t.save();
							}
						}
					}
				}
		  }
		  catch(Exception ex)
		  {
			  ex.printStackTrace();
		  }
	  }
  
public static void sendCCForExperts(String[] transferIds, String department, String user, String recipient,boolean checked) {	  
	  try
	  {
			for (String transferId : transferIds) {
				Transfer transfer = new Transfer(transferId);
				Folder folder = transfer.getFolder();
				String folderId = (String) folder.getAttribute("DKEY");
				 if(!checked){
					 checked =PSDUtils.isExpertsDocumentSource(folderId);
				 }
 
				 if (checked) {
						boolean isExpertsCCExist = isExpertsCCExist(folderId);
						if (!isExpertsCCExist) {
							String transferFromDept = department;
						 
							String expertsDepName = PSDUtils.getExpertsDepName();
 							String priority = (String) folder.getAttribute("PRIORITY");
 							String referenceNumber = (String) folder.getAttribute("REFERENCE_NUMBER");
 							String subject = (String) folder.getAttribute("LABEL");
							ArrayList<Recepient> recipientLst = new ArrayList<Recepient>();
							recipientLst
									.add(new Recepient(Recepient.ActorType.ROLE, expertsDepName, Recepient.TransferType.CC));
							TransferData transferData = new TransferData(transfer, recipientLst, "3", priority, "", "", "",
									folderId);
							Transfer t = (Transfer) transferData.createTransfers(user, transferFromDept).get(0);

 							t.save();
 							
 							JSONObject data = new JSONObject();
 							data.put("REFERENCE_NUMBER", referenceNumber);
 							data.put("SUBJECT", subject);
 							 
 							
 							CTSMailTask mailTask = new CTSMailTask(data.toString(), "ExprtReply");
 							CTSService.mailExecutor.submit(mailTask);
						}
					}
				 
			}
	  }
	  catch(Exception ex)
	  {
		  ex.printStackTrace();
	  }
  }

  /**
   * This method checks if there already exists a CC transfer sent to Follow-up department.
   * @param folderId
   * @return
   */
private static boolean isFollowupCCExist(String folderId) {

	DBUtil dbUtil = null;
	ResultSet rs = null;
	boolean result = false;
	try
	{
		CTSCService service = (CTSCService)clsStaticData.getService("ctsc");
	    String dbname = service.getDBName();
		dbUtil = new DBUtil(dbname);
		String followupDepName = PSDUtils.getFollowupDepName();
		String sql = "select * from cts_transfer where transfer_to_dept = '" + followupDepName + "' and transfer_type = 'CC' and folder_id = " + folderId;
		rs = dbUtil.execQuery(sql);
		result = rs.next();
	}
	catch(Exception ex)
	{
		ex.printStackTrace();
	}
	finally
	{
		DBUtil.closeRS(rs);
		DBUtil.close(dbUtil);
	}
	return result;
}
private static boolean isExpertsCCExist(String folderId) {

	DBUtil dbUtil = null;
	ResultSet rs = null;
	boolean result = false;
	try
	{
		CTSCService service = (CTSCService)clsStaticData.getService("ctsc");
	    String dbname = service.getDBName();
		dbUtil = new DBUtil(dbname);
		String expertsDepName = PSDUtils.getExpertsDepName();
		String sql = "select * from cts_transfer where transfer_to_dept = '" + expertsDepName + "' and transfer_type = 'CC' and folder_id = " + folderId;
		rs = dbUtil.execQuery(sql);
		result = rs.next();
	}
	catch(Exception ex)
	{
		ex.printStackTrace();
	}
	finally
	{
		DBUtil.closeRS(rs);
		DBUtil.close(dbUtil);
	}
	return result;
}

public static void prepareSessionIdList(Recepient.ActorType actorType, String recipientId, ConcurrentHashMap<String, Vector<String>> activeUserIds, JSONArray sessionIdArr, JSONArray correspondenceDataArray)
    throws Exception
  {
    ObjectList<CSUserRoleView> userList = null;
    ObjectsFactory<CSUserRoleView> userRoleViewList = null;
    String transferFromUserCode = "";
    if (actorType.equals(Recepient.ActorType.ROLE))
    {
      userRoleViewList = new ObjectsFactory(CSUserRoleView.class, "dPortal", "CSUSERROLEVIEW");
      
      userList = userRoleViewList.listWhere("ROLEKEY ='" + recipientId + "'");
      for (int l = 0; l < userList.size(); l++)
      {
        String userId = ((CSUserRoleView)userList.get(l)).getStringAttribute("USERDKEY", "");
        if (activeUserIds.get(userId) == null)
        {
          for (int k = 0; k < correspondenceDataArray.length(); k++)
          {
            JSONObject correspondenceObj = correspondenceDataArray.getJSONObject(k);
            












            CTSPendingNotifications ctsPendingNotifications = new CTSPendingNotifications(
              correspondenceObj.getString("FolderId"), 
              correspondenceObj.getString("TransferId"), 
              correspondenceObj.getString("Category"), 
              correspondenceObj.getString("ReferenceNumber"), 
              correspondenceObj.getString("Subject"), 
              correspondenceObj.getString("TranferFrom"), 
              userId, "Correspondence", "", "", 
              correspondenceObj.getString("Date"), 
              correspondenceObj.getString("RoleKey"));
            

            ctsPendingNotifications.update();
          }
        }
        else
        {
          Vector<String> sessionIdsVector = (Vector)activeUserIds.get(userId);
          Iterator it = sessionIdsVector.iterator();
          while (it.hasNext())
          {
            String sessionId = (String)it.next();
            sessionIdArr.put(sessionId);
          }
          for (int k = 0; k < correspondenceDataArray.length(); k++)
          {
            JSONObject correspondenceObj = correspondenceDataArray.getJSONObject(k);
            












            CTSPendingNotifications ctsPendingNotifications = new CTSPendingNotifications(
              correspondenceObj.getString("FolderId"), 
              correspondenceObj.getString("TransferId"), 
              correspondenceObj.getString("Category"), 
              correspondenceObj.getString("ReferenceNumber"), 
              correspondenceObj.getString("Subject"), 
              correspondenceObj.getString("TranferFrom"), 
              userId, "Correspondence", "", "", 
              correspondenceObj.getString("Date"), 
              correspondenceObj.getString("RoleKey"));
            

            ctsPendingNotifications.update();
          }
        }
      }
    }
    else if (activeUserIds.get(recipientId) == null)
    {
      for (int k = 0; k < correspondenceDataArray.length(); k++)
      {
        JSONObject correspondenceObj = correspondenceDataArray.getJSONObject(k);
        












        CTSPendingNotifications ctsPendingNotifications = new CTSPendingNotifications(
          correspondenceObj.getString("FolderId"), 
          correspondenceObj.getString("TransferId"), 
          correspondenceObj.getString("Category"), 
          correspondenceObj.getString("ReferenceNumber"), 
          correspondenceObj.getString("Subject"), 
          correspondenceObj.getString("TranferFrom"), 
          recipientId, "Correspondence", "", "", 
          correspondenceObj.getString("Date"), 
          correspondenceObj.getString("RoleKey"));
        

        ctsPendingNotifications.update();
      }
    }
    else
    {
      Vector<String> sessionIdsVector = (Vector)activeUserIds.get(recipientId);
      Iterator it = sessionIdsVector.iterator();
      while (it.hasNext())
      {
        String sessionId = (String)it.next();
        sessionIdArr.put(sessionId);
      }
      for (int k = 0; k < correspondenceDataArray.length(); k++)
      {
        JSONObject correspondenceObj = correspondenceDataArray.getJSONObject(k);
        












        CTSPendingNotifications ctsPendingNotifications = new CTSPendingNotifications(
          correspondenceObj.getString("FolderId"), 
          correspondenceObj.getString("TransferId"), 
          correspondenceObj.getString("Category"), 
          correspondenceObj.getString("ReferenceNumber"), 
          correspondenceObj.getString("Subject"), 
          correspondenceObj.getString("TranferFrom"), 
          recipientId, "Correspondence", "", "", 
          correspondenceObj.getString("Date"), 
          correspondenceObj.getString("RoleKey"));
        
        ctsPendingNotifications.update();
      }
    }
  }
  
  public static void prepareCorrespondenceDataArray(String transferId, String documentId, String tranferFrom, JSONArray correspondenceDataArray)
    throws Exception
  {
    Folder csFolder = new Folder(documentId);
    String referenceNumber = csFolder.getStringAttribute("REFERENCE_NUMBER");
    String label = csFolder.getStringAttribute("LABEL");
    String category = csFolder.getStringAttribute("TYPE");
    
    Date date = new Date();
    SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm a");
    String notificationDate = dateFormat.format(date);
    UserAPI user = new UserAPI(Long.valueOf(tranferFrom).longValue());
    
    String roleKey = CurrentCTSPreferences.getUserDepartement();
    
    JSONObject correspondenceDataObject = new JSONObject();
    
    correspondenceDataObject.put("FolderId", documentId);
    correspondenceDataObject.put("TransferId", transferId);
    correspondenceDataObject.put("ReferenceNumber", referenceNumber);
    correspondenceDataObject.put("Subject", label);
    correspondenceDataObject.put("Category", category);
    correspondenceDataObject.put("TranferFrom", tranferFrom);
    correspondenceDataObject.put("Date", notificationDate);
    correspondenceDataObject.put("RoleKey", roleKey);
    String DepName = "";
    DBUtil db = null;
    ResultSet rs = null;
    try
    {
      db = new DBUtil("dPortal");
      String strSQL = "SELECT * FROM CSROLE WHERE Name = '" + roleKey + "'";
      rs = db.execQuery(strSQL);
      while (rs.next())
      {
        String aa = CurrentESSession.getPreferedUserLanguage();
        if (CurrentESSession.getPreferedUserLanguage().equals("EN")) {
          DepName = rs.getString("DESCRIPTION");
        } else {
          DepName = rs.getString("DESCRIPTION_" + CurrentESSession.getPreferedUserLanguage());
        }
      }
    }
    finally
    {
      DBUtil.close(db);
      DBUtil.closeRS(rs);
    }
    correspondenceDataObject.put("FullNameEn", user.getUser().getUserFirstName() + " " + user.getUser().getUserLastName() + " (" + DepName + ")");
    
    correspondenceDataArray.put(correspondenceDataObject);
  }
  
  public static String sendToReceivingEntities(String transferId, String note, String documentId, String delegateUser, String delegateDept)
  {
    String retVal = "";
    Recepient.TransferType transfTypeTO = Recepient.TransferType.TO;
    Recepient.TransferType transfTypeCC = Recepient.TransferType.CC;
    Recepient.ActorType actorType = Recepient.ActorType.ROLE;
    Recepient.ActorType actorTypeUser = Recepient.ActorType.USER;
    ArrayList<Recepient> recepient = new ArrayList();
    String recName = "";
    FolderTransfer folderTransfer = null;
    Correspondence corresp = null;
    try
    {
      folderTransfer = new FolderTransfer().getFolderTransferFromTrans(transferId);
      corresp = new Correspondence(documentId);
      
      String recEntitiesCC = corresp.getAttribute("CARBON_COPY") != null ? corresp.getAttribute("CARBON_COPY").toString() : "";
      
      String[] recCCIds = recEntitiesCC.split(",");
      if (!recEntitiesCC.equalsIgnoreCase("")) {
        for (String recCCId : recCCIds)
        {
          CTSCarbonCopy ctsCC = new CTSCarbonCopy(recCCId);
          String ccID = ctsCC.getAttribute("CC_ID").toString();
          if (CTSCarbonCopy.isContact(recCCId))
          {
            recName = new UserAPI(Long.valueOf(ccID).longValue()).getUser().getUserCode();
            Recepient recCC = new Recepient(actorTypeUser, recName, transfTypeCC);
            recepient.add(recCC);
          }
          else
          {
            recName = new RoleAPI(Long.valueOf(ccID).longValue()).getRole().getRoleName();
            Recepient recCC = new Recepient(actorType, recName, transfTypeCC);
            recepient.add(recCC);
          }
        }
      }
      TransferData transferData = new TransferData(new Transfer(transferId), recepient, "", note, "");
      
      String user = StringUtils.isNotBlank(delegateUser) ? delegateUser : CurrentCTSPreferences.getCtsUser();
      String department = StringUtils.isNotBlank(delegateDept) ? delegateDept : CurrentCTSPreferences.getUserDepartement();
      transferData.createTransfers(user, department);
    }
    catch (Exception e)
    {
      e.printStackTrace();
      retVal = e.getMessage();
    }
    return retVal;
  }
  
  public static Transfer getFirstTransfer(String transferId)
    throws Exception
  {
    Transfer trans = new Transfer(transferId);
    String docId = trans.getFolderID();
    
    CTSObjectsFactory<Transfer> fct = new CTSObjectsFactory(Transfer.class, "CTS_TRANSFER");
    return (Transfer)fct.list("select * from CTS_TRANSFER where FOLDER_ID = '" + docId + "' order by dkey asc").get(0);
  }
  
  public static String getLowerPrivacyUsersNames(String data)
  {
    String retVal = "";
    JSONObject jsonTrans = null;
    

    ArrayList<Recepient> recepient = new ArrayList();
    String recName = "";
    String outMessage = "";
    DBUtil db = null;
    ResultSet rs = null;
    try
    {
      JSONObject jsonData = new JSONObject(data);
      JSONArray jsonTransfers = jsonData.getJSONArray("transfers");
      
      String recID = "0000000 ";
      String depIds = "000000 ";
      
      String privacy = jsonTransfers.getJSONObject(0).getString("correspPrivacyLevel");
      for (int i = 0; i < jsonTransfers.length(); i++)
      {
        jsonTrans = (JSONObject)jsonTransfers.get(i);
        String recId = jsonTrans.get("RecipientGctId").toString();
        
        if(recId.contains("_")){
        	String[] recIdArray=recId.split("_");
        	recId=recIdArray[1];
        }
        
        String recIsContact = jsonTrans.has("RecipientIsContact") ? jsonTrans.get("RecipientIsContact").toString() : "";
        String recIsGroup = jsonTrans.has("RecipientIsGroup") ? jsonTrans.get("RecipientIsGroup").toString() : "";
        String recIsExternal = jsonTrans.has("isExternal") ? jsonTrans.get("isExternal").toString() : "false";
        if ((!recIsExternal.equalsIgnoreCase("true")) && 
          (!recIsGroup.equalsIgnoreCase("true"))) {
          if ((recIsContact != null) && (recIsContact.equalsIgnoreCase("true"))) {
            recID = recID + "," + recId;
          } else {
            depIds = depIds + " , " + recId;
          }
        }
      }
      db = new DBUtil("dPortal");
      
      String strSql = " Select distinct COALESCE(privacy,'1') as privacy,(select FIRSTNAME from csuser r where r.dkey = s.userkey) as firstname From CSUSERROLES s where s.userkey in(" + 
        recID + ") or s.rolekey in (" + depIds + ")";
      rs = db.execQuery(strSql);
      while (rs.next())
      {
        int privacyUserRole = Integer.parseInt(rs.getString("PRIVACY"));
        if (privacyUserRole < Integer.parseInt(privacy))
        {
          String firstName = rs.getString("FIRSTNAME");
          if (!outMessage.contains(firstName)) {
            outMessage = outMessage + "," + rs.getString("FIRSTNAME");
          }
        }
      }
      retVal = outMessage;
    }
    catch (Exception e)
    {
      e.printStackTrace();
      retVal = e.getMessage();
    }
    finally
    {
      DBUtil.close(db);
    }
    return retVal;
  }
  
	public void changeStatusTablet(String status, String transNote,String usercode,String userId) throws Exception
	{

	if (!status.equalsIgnoreCase(getStatus())) {

		//DBPool pool = null;
		long lBegin = System.currentTimeMillis();
      ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
      ModifyFcts modify = new ModifyFcts(arrerr);

		try {
			DBUtil dbIpad = new DBUtil();
			//pool = new DBPool();
			setAttribute(Table.TRANSFER_STATUS, status);
			setAttribute(Table.TRANSFER_SUBJECT, transNote);
			setAttribute(Table.IS_NEW, "0");
//			/userId
			if(Strings.isNullOrEmpty(userId))
				setAttribute(Table.CLOSEDBY_ID, SqlTool.selectOneString("dPortal", "select dkey from "+dbIpad.getDBShema()+".csuser where upper(USERCODE) like upper('"+usercode+"')"));
			else
				setAttribute(Table.CLOSEDBY_ID, userId);
			//saves(pool);
			save(modify);
			TransferHistory th = new TransferHistory();
			th.setAttribute(TransferHistory.Table.FOLD_ID, getFolderID());
			th.setAttribute(TransferHistory.Table.TRANSFER_ID, getID());
			th.setAttribute(TransferHistory.Table.TRANSFER_PRIORITY, getAttribute(Transfer.Table.TRANSFER_PRIORITY));
			th.setAttribute(TransferHistory.Table.TRANSFER_STATUS, status);
			th.setAttribute(TransferHistory.Table.TRANSFER_TYPE, getAttribute(Transfer.Table.TRANSFER_TYPE));
			th.setAttribute(TransferHistory.Table.TRANSFER_FROM, getAttribute(Transfer.Table.TRANSFER_FROM));
			th.setAttribute(TransferHistory.Table.TRANSFER_FROM_DEPT, CurrentCTSPreferences.getUserDepartement());
			th.setAttribute(TransferHistory.Table.TRANSFER_DATE, new Date());
			
			//th.save(pool);
			th.save(modify);

			//pool.commit();
			modify.commitDBUtilPool();
          long lEnd = System.currentTimeMillis();
          modify.doJobOnCommit(lEnd - lBegin);
          DBUtil.close(dbIpad);
		} catch (Exception e) {
			//DBPool.rollback(pool);
			modify.rollBackDBUtilPool();
			throw e;
		} finally {
			//DBPool.close(pool);
			modify.closeDBUtilPool();
		}
	}
	}
	
  
  public static final class Table
  {
    public static final String TableName = "CTS_TRANSFER";
    public static final String DKEY = "DKEY";
    public static final String FOLD_ID = "FOLDER_ID";
    public static final String TRANSFER_FROM = "TRANSFER_FROM";
    public static final String TRANSFER_TO = "TRANSFER_TO";
    public static final String TRANSFER_DATE = "TRANSFER_DATE";
    public static final String TRANSFER_TIME = "TRANSFER_TIME";
    public static final String TRANSFER_NOTE = "TRANSFER_NOTE";
    public static final String TRANSFER_PRIORITY = "TRANSFER_PRIORITY";
    public static final String TRANSFER_TYPE = "TRANSFER_TYPE";
    public static final String TRANSFER_BY = "TRANSFER_BY";
    public static final String DELEGATE_FOR = "DELEGATE_FOR";
    public static final String TRANSFER_FROM_DEPT = "TRANSFER_FROM_DEPT";
    public static final String TRANSFER_FROM_DEPT_ID = "TRANSFER_FROM_DEPT_ID";
    public static final String TRANSFER_TO_DEPT = "TRANSFER_TO_DEPT";
    public static final String TRANSFER_SUBJECT = "TRANSFER_SUBJECT";
    public static final String DUEDATE = "DUEDATE";
    public static final String TRANSFER_STATUS = "TRANSFER_STATUS";
    public static final String PARENT_TRANSFER = "PARENT_TRANSFER";
    public static final String TRANSFER_PURPOSE = "TRANSFER_PURPOSE";
    public static final String DUEDATE_HIJRI = "DUEDATE_HIJRI";
    public static final String TRANSFER_HIJRI_DATE = "TRANSFER_HIJRI_DATE";
    public static final String IS_NEW = "IS_NEW";
    public static final String CLOSEDBY_ID = "CLOSEDBY_ID";
    public static final String OPENED_BY = "OPENED_BY";
    public static final String OPENED_BY_DATE = "OPENED_BY_DATE";
    public static final String DELIVERY_TYPE = "DELIVERY_TYPE";
    public static final String PHYSICAL_RECIPIENT = "PHYSICAL_RECIPIENT";
    public static final String DIRECT_RESPONSIBLE = "DIRECT_RESPONSIBLE";
    public static final String FILE_NUM = "FILE_NUM";
    public static final String ATTACHMENT_NUM = "ATTACHMENT_NUM";
    public static final String IS_ELECTRONIC = "IS_ELECTRONIC";
  }
}
