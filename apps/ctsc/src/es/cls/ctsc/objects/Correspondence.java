package es.cls.ctsc.objects;

import java.io.File;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang.StringUtils;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.barcode.BarcodeAPI;
import es.cls.core.db.CheckFields;
import es.cls.core.db.DBUtil;
import es.cls.core.db.ModifyFcts;
import es.cls.core.db.TableDesc;
import es.cls.core.db.transaction.RecordSet;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.MultiValue;
import es.cls.core.tools.SqlTool;
import es.cls.core.tools.xml.clsJDOM;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.bam.Audit;
import es.cls.ctsc.bookmark.BookmarkFiller;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.objects.transfer.TransferData;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.fld.FldMigration.CSFOLDER;
import es.cls.fld.Folder;
import es.cls.fld.Item;
import es.cls.fld.Transaction;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.cls.uri.driver.GETDOCS;
import es.pdfjs.objects.ViewerAnnots;

public class Correspondence
  extends Folder
{
  public Correspondence(HashMap<String, Object> attributes)
    throws Exception
  {
    super(attributes);
  }
  
  public Correspondence(String id)
  {
    super(id);
  }
  
  private static String getGctIds(JSONArray jsonArray)
    throws JSONException
  {
    String gctId = "";
    String gctIds = "";
    for (int i = 0; i < jsonArray.length(); i++)
    {
      gctId = new JSONObject(jsonArray.get(i).toString()).getString("GctId");
      gctIds = gctIds + "," + gctId;
    }
    return gctIds;
  }
  
  public static String saveCorrespondenceHTML(String data, String action)
  {
    Hashtable<String, Object> itemAttributes = new Hashtable();
    Transaction transaction = null;
    String documentId = "";
    String type = "";
    String sender = "";
    try
    {
      JSONObject jsonData = new JSONObject(data);
      JSONObject jsonDoc = jsonData.getJSONObject("document");
      String registerByStructure = jsonData.getString("registerByStructure");
      documentId = jsonDoc.getString("DocumentId");
      





























      RoleAPI roleSender = null;
      String roleName = "";
      String senderRoleId = sender;
      if (senderRoleId != "")
      {
        long lSender = Long.parseLong(senderRoleId);
        if (CTSUtilities.isExternalOrg("sender", type))
        {
          roleName = 
            new CTSExternalOrganization(senderRoleId).getStringAttribute(
            "ORG_NAME", "");
        }
        else if (CTSUtilities.isInternalOrg("sender", type))
        {
          roleSender = new RoleAPI(lSender);
          roleName = roleSender.getRole().getRoleName();
        }
        itemAttributes.put("SOURCE_NAME", 
          jsonDoc.has("Sender") ? roleName : "");
      }
      RoleAPI roleReceiver = null;
      String AllReceiversName = "";
      String roleReceiverName = "";
      JSONArray jsonArray = jsonDoc.has("Recipient") ? jsonDoc.getJSONArray("Recipient") : new JSONArray();
      for (int i = 0; i < jsonArray.length(); i++)
      {
        String gctId = new JSONObject(jsonArray.get(i).toString()).getString("GctId");
        long lReceiver = Long.parseLong(gctId);
        if (CTSUtilities.isExternalOrg("receiver", type))
        {
          roleReceiverName = new CTSExternalOrganization(gctId).getStringAttribute("ORG_NAME", "");
          AllReceiversName = AllReceiversName + "," + roleReceiverName;
        }
        else if (CTSUtilities.isInternalOrg("receiver", type))
        {
          roleReceiver = new RoleAPI(lReceiver);
          roleReceiverName = roleReceiver.getRole().getRoleName();
          AllReceiversName = AllReceiversName + "," + roleReceiverName;
        }
      }
      itemAttributes.put("TARGET_NAME", jsonDoc.has("Recipient") ? AllReceiversName : "");
      
      FolderTransfer foldTrans = new FolderTransfer().getFolderTransferFromDoc(documentId);
      String refNumber = foldTrans.getStringAttribute("REFERENCE_NUMBER", "");
      if ((action.equalsIgnoreCase("register")) && (refNumber.equalsIgnoreCase("")))
      {
        Folder folder = new Folder(documentId);
        String refNum = new Transfer().getGeneratedReferenceNumber(folder);
        itemAttributes.put("REFERENCE_NUMBER", refNum);
        CTSUtilities.auditTrail(null, new Transfer(foldTrans.getStringAttribute("TRANSFER_ID", "")), "REGISTER");
        

        Element eltRoot = null;
        String barcodeParam = clsStaticData.getServiceParamValue("ctsc", "CTSBARCODE", "");
        if ((barcodeParam != null) && (barcodeParam.length() > 0))
        {
          eltRoot = (Element)new clsJDOM(barcodeParam).getRootElement().detach();
          String bcodeType = eltRoot.getChildText("TYPE");
          int bcodeWidth = Integer.parseInt(eltRoot.getChildText("WIDTH"));
          int bcodeHeight = Integer.parseInt(eltRoot.getChildText("HEIGHT"));
          boolean showLblTxt = Boolean.parseBoolean(eltRoot.getChildText("SHOWLABELTEXT"));
          

          TmpFile tmp = TmpFile.createNew("barcode", ".png", false);
          BarcodeAPI barApi = new BarcodeAPI();
          barApi.encodeBarcode(tmp.getFileObject(), bcodeType, refNum, "png", bcodeWidth, bcodeHeight, showLblTxt);
          
          ESDocParams esParams = new ESDocParams(tmp.getFileObject().getPath());
          esParams.setDocName("BC_" + refNum.replace('/', '-') + ".png");
          BarCode BC = new BarCode();
          BC.addBarcode(documentId, esParams, "");
        }
      }
      transaction = new Transaction();
      RecordSet.Record rec = new RecordSet.Record("CTS", 
        "CSFOLDER", null, null, documentId, itemAttributes);
      rec.save(transaction);
      transaction.commit();
    }
    catch (Exception e)
    {
      e.printStackTrace();
      Transaction.rollback(transaction);
    }
    finally
    {
      Transaction.close(transaction);
    }
    return documentId;
  }
  
  
  public String createDraftFromWebService( String usercode, String department,ESURI uriDest, HashMap<String, Object> itemAttributes, ESDocParams[] lstuploadedfiles, String templateURI, String bookmarks,String linkReferenceNumber,boolean acceptOriginal,HashMap<String, String> attDocTypes)
		    throws Exception
		  {
		    Transaction transaction = null;
		    String dbname = uriDest.getPart(3);
		    String itemTable = uriDest.getPart(4);
		    ESDB itemURI;
		    try
		    {
		      String currentDepartment = department;
		      long currentDepId = new RoleAPI(currentDepartment).getRole().getRoleID();
		      itemAttributes.put("CREATED_BY_ORG", String.valueOf(currentDepId));
		      
		      transaction = new Transaction();
		      insert(transaction);
		      itemURI = insertItem(transaction, dbname, itemTable, 
		        itemAttributes);
		      Item item = new Item(itemURI);
		      item.setAttributes(itemAttributes);
		      addItem(item);
		      transaction.commit();
		    }
		    catch (Exception e)
		    {
		      Transaction.rollback(transaction);
		      throw e;
		    }
		    finally
		    {
		      Transaction.close(transaction);
		    }
		    for (ESDocParams esdocparam : lstuploadedfiles) {
		      Attachment obj = new Attachment();
		      obj.setAttribute("FOLDER_ID", getId());
		      obj.setAttribute("ATTACH_NAME", esdocparam.getDocName());
		      obj.setAttribute("ATTACH_TYPE", "C");
		      if (attDocTypes != null && StringUtils.isNotBlank(attDocTypes.get(esdocparam.getSourceuri()))) {
			      obj.setAttribute("SERVICE_TYPE", attDocTypes.get(esdocparam.getSourceuri()));		      
		      }
		      obj.setAttribute("ATTACH_OWNER", 
		        CurrentESSession.getUserCode());
		      obj.setAttribute("TAG","1S");
		      obj.save();
		      obj.attach(esdocparam);
		      try
		      {
		        File f = new File(esdocparam.getSourceuri());
		        f.delete();
		      }
		      catch (Exception e)
		      {
		        clsStaticData.tra.warn(e);
		      }
		    }
		    if ((templateURI != null) && (templateURI.length() > 0))
		    {
		      ESURI esuri = URISolver.resolve(templateURI);
		      if ((esuri instanceof GETDOCS))
		      {
		        ESDocAPI doc = new ESDocAPI(templateURI);
		        File file = doc.getFile();
		        ESDocParams docparams = new ESDocParams();
		        if (!"".equals(bookmarks))
		        {
		          JSONObject jBookmarks = new JSONObject(bookmarks);
		          HashtableParams allparams = new HashtableParams();
		          String[] bookmarkNames = JSONObject.getNames(jBookmarks);
		          for (int i = 0; i < jBookmarks.length(); i++) {
		            allparams.add(bookmarkNames[i], 
		              jBookmarks.get(bookmarkNames[i]));
		          }
		          BookmarkFiller bf = new BookmarkFiller(file);
		          File result = bf.fillBookmarks(allparams);
		          docparams = new ESDocParams(result);
		        }
		        else
		        {
		          docparams = new ESDocParams(file);
		        }
		        docparams.setDocName(doc.getDocName());
		        
		        Attachment obj = new Attachment();
		        obj.setAttribute("FOLDER_ID", getId());
		        obj.setAttribute("TEMPLATE_URI", templateURI);
		        obj.setAttribute("ATTACH_TYPE", "C");
		        obj.setAttribute("ATTACH_OWNER",usercode);
		        obj.save();
		        obj.attach(docparams);
		      }
		    }
		    TransferData tdata = new TransferData(this, "", "", "");
		    Transfer t = (Transfer)tdata.createTransfersWebService(usercode, department).get(0);
		    tdata = new TransferData(t,this, "", "", "");
		    Transfer tt = (Transfer)tdata.createTransfersInbox(usercode, department,t.getID(),acceptOriginal).get(0);
			 Correspondence.saveRegistrationData(getId(), "","",  linkReferenceNumber);

//		    Audit audit = new Audit(t, "CREATECORRESPONDENCE");
//		    audit.insert();
		    return t.getID();
		  }
 
  public String createDraft(ESURI uriDest, HashMap<String, Object> itemAttributes, ESDocParams[] lstuploadedfiles, String templateURI, String bookmarks)
    throws Exception
  {
    Transaction transaction = null;
    String dbname = uriDest.getPart(3);
    String itemTable = uriDest.getPart(4);
    ESDB itemURI;
    try
    {
      String currentDepartment = CurrentCTSPreferences.getUserDepartement();
      long currentDepId = new RoleAPI(currentDepartment).getRole().getRoleID();
      itemAttributes.put("CREATED_BY_ORG", String.valueOf(currentDepId));
      
      transaction = new Transaction();
      insert(transaction);
      itemAttributes.put("FOLDER_ID", getId());
      itemURI = insertItem(transaction, dbname, itemTable, 
        itemAttributes);
      Item item = new Item(itemURI);
      item.setAttributes(itemAttributes);
      addItem(item);
      transaction.commit();
    }
    catch (Exception e)
    {
      Transaction.rollback(transaction);
      throw e;
    }
    finally
    {
      Transaction.close(transaction);
    }
    for (ESDocParams esdocparam : lstuploadedfiles) {
      Attachment obj = new Attachment();
      obj.setAttribute("FOLDER_ID", getId());
      obj.setAttribute("ATTACH_TYPE", "C");
      obj.setAttribute("ATTACH_OWNER", 
        CurrentESSession.getUserCode());
      obj.save();
      obj.attach(esdocparam);
      try
      {
        File f = new File(esdocparam.getSourceuri());
        f.delete();
      }
      catch (Exception e)
      {
        clsStaticData.tra.warn(e);
      }
    }
    if ((templateURI != null) && (templateURI.length() > 0))
    {
      ESURI esuri = URISolver.resolve(templateURI);
      if ((esuri instanceof GETDOCS))
      {
        ESDocAPI doc = new ESDocAPI(templateURI);
        File file = doc.getFile();
        ESDocParams docparams = new ESDocParams();
        if (!"".equals(bookmarks))
        {
          JSONObject jBookmarks = new JSONObject(bookmarks);
          HashtableParams allparams = new HashtableParams();
          String[] bookmarkNames = JSONObject.getNames(jBookmarks);
          for (int i = 0; i < jBookmarks.length(); i++) {
            allparams.add(bookmarkNames[i], 
              jBookmarks.get(bookmarkNames[i]));
          }
          BookmarkFiller bf = new BookmarkFiller(file);
          File result = bf.fillBookmarks(allparams);
          docparams = new ESDocParams(result);
        }
        else
        {
          docparams = new ESDocParams(file);
        }
        docparams.setDocName(doc.getDocName());
        
        Attachment obj = new Attachment();
        obj.setAttribute("FOLDER_ID", getId());
        obj.setAttribute("TEMPLATE_URI", templateURI);
        obj.setAttribute("ATTACH_TYPE", "C");
        obj.setAttribute("ATTACH_OWNER", 
          CurrentESSession.getUserCode());
        obj.save();
        obj.attach(docparams);
      }
    }
    TransferData tdata = new TransferData(this, "", "", "");
    Transfer t = (Transfer)tdata.createTransfers(CurrentCTSPreferences.getCtsUser(), CurrentCTSPreferences.getUserDepartement()).get(0);
    Audit audit = new Audit(t, "CREATECORRESPONDENCE");
    audit.insert();
    return t.getID();
  }
  
  public void insert(Transaction transaction)
    throws Exception
  {
    String _dbname = getStore().getDefaultFolderTable().getPart(
      3);
    String _tablename = getStore().getDefaultFolderTable().getPart(
      4);
    Hashtable<String, Object> htRecordModified = new Hashtable();
    
    ArrayList<ArrayList<String>> errorMessages = new ArrayList();
    CheckFields chkFields = new CheckFields(_dbname, _tablename);
    TableDesc tdesc = new TableDesc(_dbname, _tablename);
    HashMap<String, Object> hmOrig = getAttributes();
    Hashtable<String, Object> htOrig = new Hashtable();
    Set<String> set = hmOrig.keySet();
    Iterator<String> it = set.iterator();
    for (int i = 0; i < set.size(); i++)
    {
      String cle = (String)it.next();
      String sFieldName = cle;
      hmOrig.get(cle);
      if (!tdesc.getUKField().equalsIgnoreCase(cle))
      {
        if (clsStaticData.dPortalUpperCase()) {
          sFieldName = sFieldName.toUpperCase();
        }
        if (tdesc.getFields().get(sFieldName) != null) {
          htOrig.put(_tablename + "." + cle, hmOrig.get(cle));
        }
      }
    }
    chkFields.execute(htOrig, htRecordModified, true);
    
    RecordSet.Record rec = new RecordSet.Record(_dbname, _tablename, null, 
      null, null, htRecordModified);
    rec.save(transaction);
    setId(rec.getKey());
    setURI(rec.getURI());
  }
  
  public ESDB insertItem(Transaction transaction, String dbname, String tablename, HashMap<String, Object> itemAttributes)
    throws Exception
  {
    Hashtable<String, Object> htRecordModified = new Hashtable();
    
    CheckFields chkFields = new CheckFields(dbname, tablename);
    TableDesc tdesc = new TableDesc(dbname, tablename);
    HashMap<String, Object> hmOrig = itemAttributes;
    Hashtable<String, Object> htOrig = new Hashtable();
    Set<String> set = hmOrig.keySet();
    Iterator<String> it = set.iterator();
    for (int i = 0; i < set.size(); i++)
    {
      String cle = (String)it.next();
      String sFieldName = cle;
      if (!tdesc.getUKField().equalsIgnoreCase(cle))
      {
        if (clsStaticData.dPortalUpperCase()) {
          sFieldName = sFieldName.toUpperCase();
        }
        if (tdesc.getFields().get(sFieldName) != null) {
          htOrig.put(tablename + "." + cle, hmOrig.get(cle));
        }
      }
    }
    chkFields.execute(htOrig, htRecordModified, true);
    
    RecordSet.Record rec = new RecordSet.Record(dbname, tablename, null, 
      null, null, htRecordModified);
    rec.save(transaction);
    return rec.getURI();
  }
  
  public void delete(boolean deleteItems)
    throws Exception
  {
    ArrayList<ArrayList<String>> arr = new ArrayList();
    ModifyFcts modify = new ModifyFcts(arr);
    try
    {
      String dbname = getURI().getPart(3);
      DBUtil db = modify.getFromDBUtilPool(dbname);
      
      CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(
        Attachment.class, "CTS_ATTACHMENT");
      String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + 
        getId() + 
        "'";
      ObjectList<Attachment> att = fct.list(sql);
      for (Attachment a : att) {
        a.delete(modify);
      }
      db.execModify("delete from CTS_FOLDER_LOCK where FOLDER_ID = '" + 
        getId() + 
        "'");
      
      db.execModify("delete from CTS_FOLDER_OPEN where FOLDER_ID = '" + 
        getId() + "'");
      
//      db.execModify("delete from " + Audit.Table.TableName + " where " + 
//        Audit.Table.FOLDER_ID + " = '" + getId() + "'");
      db.execModify("delete from CTS_TRANSFER_HISTORY where FOLDER_ID = '" + 
      
        getId() + "'");
      db.execModify("delete from CTS_TRANSFER where FOLDER_ID = '" + 
        getId() + "'");
      


      modify.commitDBUtilPool();
      super.delete(deleteItems);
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
  
  public String saveCorrespondenceData()
  {
    String sql = "Update CSFOLDER Set ";
    try
    {
      Folder folder = new Folder(getId());
      String type = (String)folder.getAttribute("TYPE");
      String createdBy = (String)folder.getAttribute("CREATED_BY");
      String source = (String)folder.getAttribute("SOURCE");
      String target = (String)folder.getAttribute("TARGET");
      String sender = (String)folder.getAttribute("SENDER");
      String receiver = (String)folder.getAttribute("RECEIVER");
      String userReceiver = "";
      String userSender = "";
      String rapiSourceName = "";
      String rapiTargetName = "";
      String userCreatedById = "";
      if ((receiver != null) && (!receiver.isEmpty()) && 
        (!type.equalsIgnoreCase("outgoing")))
      {
        userReceiver = new UserAPI(Long.valueOf(receiver).longValue()).getUser().getUserFirstName();
        
        sql = sql + "RECEIVER_NAME = '" + userReceiver + "' ,";
      }
      else if ((receiver != null) && (!receiver.isEmpty()))
      {
        sql = 
        
          sql + "RECEIVER_NAME = (Select Concat(Concat(Firstname_En, ' '),Lastname_En) As Fullname From Cts_Ext_User  Where Dkey = " + receiver + ") ,";
      }
      if ((sender != null) && (!sender.isEmpty()) && 
        (!type.equalsIgnoreCase("incoming")))
      {
        userSender = new UserAPI(Long.valueOf(sender).longValue()).getUser().getUserFirstName();
        
        sql = sql + "SENDER_NAME = '" + userSender + "' ,";
      }
      else if ((sender != null) && (!sender.isEmpty()))
      {
        sql = 
        
          sql + "SENDER_NAME = (Select Concat(Concat(Firstname_En, ' '),Lastname_En) As Fullname From Cts_Ext_User  Where Dkey = " + sender + ") ,";
      }
      if ((source != null) && (!source.isEmpty()) && 
        (!type.equalsIgnoreCase("incoming")))
      {
        String[] sourceIds = source.split(",");
        for (int i = 0; i < sourceIds.length; i++)
        {
          rapiSourceName = rapiSourceName + String.valueOf(new RoleAPI(
            Long.valueOf(sourceIds[i]).longValue()).getRole().getRoleName());
          if ((i > 0) && (i < sourceIds.length - 1)) {
            rapiSourceName = rapiSourceName + ",";
          }
        }
        sql = sql + "SOURCE_NAME = '" + rapiSourceName + "' ,";
      }
      else if ((source != null) && (!source.isEmpty()))
      {
        sql = 
        
          sql + "SOURCE_NAME = (Select Org_Name From Cts_Ext_Organization Where Dkey = " + source + ") ,";
      }
      if ((target != null) && (!target.isEmpty()) && 
        (!type.equalsIgnoreCase("outgoing")))
      {
        String[] targetIds = target.split(",");
        for (int i = 0; i < targetIds.length; i++)
        {
          rapiTargetName = rapiTargetName + String.valueOf(new RoleAPI(
            Long.valueOf(targetIds[i]).longValue()).getRole().getRoleName());
          if ((i > 0) && (i < targetIds.length - 1)) {
            rapiTargetName = rapiTargetName + ",";
          }
        }
        sql = sql + "TARGET_NAME = '" + rapiTargetName + "' ,";
      }
      else if ((target != null) && (!target.isEmpty()))
      {
        sql = 
        
          sql + "TARGET_NAME = (Select Org_Name From Cts_Ext_Organization Where Dkey = " + target + ") ,";
      }
      if ((createdBy != null) && (!createdBy.isEmpty()))
      {
        userCreatedById = String.valueOf(new UserAPI(createdBy)
          .getUser().getUserID());
        sql = sql + "CREATED_BY_ID = '" + userCreatedById + 
          "' ,";
      }
      sql = 
        sql.substring(0, sql.length() - 1) + " where " + "DKEY" + " = " + getId();
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return sql;
  }
  
  public static String deleteMultipleCorrespondences(MultiValue<Object> documentIds)
  {
    String ret = "False";
    try
    {
      for (Object docId : documentIds)
      {
        new Correspondence(String.valueOf(docId)).delete(true);
        ret = "True";
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return ret;
  }
  
  public static String NewCorrespondenceByTemplate(String token, String documentCategory, String transferID, String delegatedUserGctId)
    throws Exception
  {
    Transaction trans = new Transaction();
    String folderId = "";
    String source = "";
    String target = "";
    String sender = "";
    String receiver = "";
    String carbonCopy = "";
    String subject = "";
    String serviceType = "";
    String dueDate = "";
    int serviceId = 0;
    int senderId = 0;
    int receiverId = 0;
    try
    {
      Transfer t = new Transfer(transferID);
      
      folderId = t.getFolderID();
      
      Folder f = t.getFolder();
      if (f.getAttribute("SOURCE") != null) {
        source = f.getAttribute("SOURCE").toString();
      }
      if (f.getAttribute("TARGET") != null) {
        target = f.getAttribute("TARGET").toString();
      }
      if (f.getAttribute("SENDER") != null)
      {
        sender = f.getAttribute("SENDER").toString();
        senderId = Integer.parseInt(sender);
      }
      if (f.getAttribute("RECEIVER") != null)
      {
        receiver = f.getAttribute("RECEIVER").toString();
        receiverId = Integer.parseInt(receiver);
      }
      if (t.getAttribute("TRANSFER_SUBJECT") != null) {
        subject = t.getAttribute("TRANSFER_SUBJECT").toString();
      }
      if (f.getAttribute("CARBON_COPY") != null) {
        carbonCopy = f.getAttribute("CARBON_COPY").toString();
      }
      if (f.getAttribute("FOLDER_DUEDATE") != null) {
        dueDate = f.getAttribute("FOLDER_DUEDATE").toString();
      }
      if (f.getAttribute("SERVICE_TYPE") != null)
      {
        serviceType = f.getAttribute("SERVICE_TYPE").toString();
        serviceId = Integer.parseInt(serviceType);
      }
      Folder newfold = null;
      try
      {
        HashMap<String, Object> attributes = f.getAttributes();
        attributes.remove("DKEY");
        
        newfold = new Folder(attributes);
        newfold.setAttribute("TYPE", documentCategory);
        if (documentCategory.equalsIgnoreCase("Outgoing"))
        {
          newfold.setAttribute("SOURCE", target);
          newfold.setAttribute("TARGET", source);
          newfold.setAttribute("SENDER", receiverId == 0 ? "" : Integer.valueOf(receiverId));
          newfold.setAttribute("RECEIVER", senderId == 0 ? "" : Integer.valueOf(senderId));
        }
        else
        {
          newfold.setAttribute("SOURCE", target);
          newfold.setAttribute("TARGET", "");
          newfold.setAttribute("SENDER", receiverId == 0 ? "" : Integer.valueOf(receiverId));
        }
        newfold.setAttribute("CARBON_COPY", carbonCopy);
        newfold.setAttribute("SUBJECT", subject);
        newfold.setAttribute("FOLDER_DUEDATE", dueDate);
        newfold.setAttribute("REFERENCE_NUMBER", "");
        
        newfold.setAttribute("SERVICE_TYPE", serviceId == 0 ? "" : Integer.valueOf(serviceId));
        if ((!delegatedUserGctId.equals("0")) && (!delegatedUserGctId.equals("0"))) {
          newfold.setAttribute("DELEGATE_FOR", delegatedUserGctId);
        }
        newfold.insert(trans);
        

        Item[] itemArr = t.getFolder().getItems();
        for (int i = 0; i < itemArr.length; i++)
        {
          Item item = itemArr[i];
          newfold.addItem(trans, item);
        }
        trans.commit();
      }
      catch (Exception e)
      {
        Transaction.rollback(trans);
        throw e;
      }
      finally
      {
        Transaction.close(trans);
      }
      FolderLink link = new FolderLink();
      link.saveLinkedFolder(f.getId(), newfold.getId());
      FolderLink fl = new FolderLink();
      List<FolderLink> flList = fl.getLinkedFolder(f.getId());
      for (int j = 0; j < flList.size(); j++)
      {
        FolderLink newLf = new FolderLink();
        newLf.setAttribute("FOLDER_ID", newfold.getId());
        newLf.setAttribute("LINKED_FOLDER_ID", ((FolderLink)flList.get(j))
          .getAttribute("LINKED_FOLDER_ID"));
        if ((!delegatedUserGctId.equals("0")) && (!delegatedUserGctId.equals("0"))) {
          newLf.setAttribute("DELEGATE_FOR", delegatedUserGctId);
        }
        newLf.save();
      }
      TransferData tdata = new TransferData(newfold, "", 
        newfold.getStringAttribute("LABEL"), "");
      


      String newTransferId = "";
      if ((!delegatedUserGctId.equals("0")) && (!delegatedUserGctId.equals("")))
      {
        ObjectList<Transfer> transfers = tdata.createTransfers(delegatedUserGctId, CurrentCTSPreferences.getUserDepartement());
        newTransferId = ((Transfer)transfers.get(0)).getID();
      }
      else
      {
        ObjectList<Transfer> transfers = tdata.createTransfers(CurrentCTSPreferences.getCtsUser(), CurrentCTSPreferences.getUserDepartement());
        newTransferId = ((Transfer)transfers.get(0)).getID();
      }
      
      Attachment att = new Attachment();
		List<Attachment> attRec = att.getAttachementByFoldIdOnly(f.getId());//att.getAttachementByFoldId(f.getId(),transferID);

		if (attRec.size() > 0) {

			Hashtable<String, Object> allparams = new Hashtable<String, Object>();
			String ffiD = newfold.getId();
			String cuID = CurrentESSession.getAttributeString("userkey", "");
			allparams.put("CTS_ATTACHMENT_TAG" + "." + "TAG_NAME", "Old Attachments");
			allparams.put("CTS_ATTACHMENT_TAG" + "." + "PARENT_DKEY", "2S");
			allparams.put("CTS_ATTACHMENT_TAG" + "." + "FOLDER_ID", ffiD);
			allparams.put("CTS_ATTACHMENT_TAG" + "." + "ADDED_BY", cuID);

			es.cls.core.db.Record record = new es.cls.core.db.Record("CTS", "CTS_ATTACHMENT_TAG");
			record.addRecord(allparams, new es.cls.core.db.UpdateLinksAndFT());

			record.execute(new es.cls.core.db.UpdateLinksAndFT());

			String tagID = record.getFirstKey();

			for (int i = 0; i < attRec.size(); i++) {
				Attachment a = new Attachment();

				a.setAttribute(Attachment.Table.FOLDERID, newfold.getId());
				if (attRec.get(i).getAttribute(Attachment.Table.TRANSFERID) == "") {
					a.setAttribute(Attachment.Table.TRANSFERID, "");
				} else {
					a.setAttribute(Attachment.Table.TRANSFERID, newTransferId);
				}

				a.setAttribute(Attachment.Table.TAG, tagID);
				a.setAttribute(Attachment.Table.ATTACH_NAME,
						attRec.get(i).getAttribute(Attachment.Table.ATTACH_NAME));

				a.setAttribute(Attachment.Table.ATTACH_TYPE, "A");

				a.save();

				ESDocAPI[] docApi = attRec.get(i).getAttachedFiles();
				String sourceuri = docApi[0].getLatestRevision().getDocURI().toString();
				ESDocParams edp = new ESDocParams(sourceuri);
				a.attach(edp);

				DBUtil db = null;
				String sql = "";
				ResultSet res = null;

				db = new DBUtil("dPortal");
				String olddocId = "";
				String newdocId = "";

				try {
					res = db.execQuery("select dkey from csdocs where recordkey = '"
							+ attRec.get(i).getAttribute(Attachment.Table.DKEY)
							+ "' and tablename = 'CTS_ATTACHMENT' and current_version = 'true'");
					String lastestDkey = "";
					while (res.next()) {
						olddocId = res.getString("dkey");
					}

				} catch (SQLException e) {
					e.printStackTrace();
				} finally {
					DBUtil.closeRS(res);
					DBUtil.close(db);
				}

				try {
					db = new DBUtil("dPortal");
					res = db.execQuery("select dkey from csdocs where recordkey = '" + a.getID()
							+ "' and tablename = 'CTS_ATTACHMENT' and current_version = 'true'");
					String lastestDkey = "";
					while (res.next()) {
						newdocId = res.getString("dkey");
					}

				} catch (SQLException e) {
					e.printStackTrace();
				} finally {
					DBUtil.closeRS(res);
					DBUtil.close(db);
				}

				if (newdocId != "") {
					try {
						db = new DBUtil("dPortal");

						sql = "select * from csviewer_annots where DOCURI like '%" + olddocId + "'";

						res = db.execQuery(sql);

						es.cls.core.db.Record annotRecord = new es.cls.core.db.Record("dPortal", "CSVIEWER_ANNOTS");
						int iii = 0;
						while (res != null && res.next()) {
							iii++;
							Hashtable<String, Object> annotParams = new Hashtable<String, Object>();
							//
							String docuri = res.getString("docuri");

							String[] parts = docuri.split("dPortal/");

							docuri = parts[0] + "dPortal/" + newdocId;
							annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.DOCURI, docuri);
							annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE,
									res.getString("page"));
							annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.TYPE,
									res.getString("type"));
							annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSX,
									res.getString("posx"));
							annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSY,
									res.getString("posy"));
							annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.WIDTH,
									res.getString("width"));
							annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.HEIGHT,
									res.getString("height"));

							annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATEDBY,
									res.getString("createdby"));
							annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATION_TIME,
									res.getString("creation_time"));
							annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.ANNOTATION_DATA,
									res.getString("annotation_data"));

							if (res.getString("bgcolor") != null) {
								allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.BGCOLOR,
										res.getString("bgcolor"));
							}

							annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.OPACITY,
									res.getString("opacity"));

							annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_HEIGHT,
									res.getString("page_height"));
							annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_WIDTH,
									res.getString("page_width"));
							// annotParams.put(ViewerAnnots.Table.TableName
							// + "." + ViewerAnnots.Table.PERMISSIONS,
							// res.getString("permissions"));

							annotRecord.addRecord(annotParams, new es.cls.core.db.UpdateLinksAndFT());

						}

						if (iii > 0)
							annotRecord.execute(new es.cls.core.db.UpdateLinksAndFT());

					} catch (SQLException e) {
						e.printStackTrace();
					} finally {
						DBUtil.closeRS(res);
						DBUtil.close(db);
					}

				}

			}
		}
      return newfold.getId();
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return "Error";
  }
  
  public static String NewCorrespondenceByTemplate(String token, String documentCategory, String transferID, String delegatedUserGctId, String fromWhere)
    throws Exception
  {
    Transaction trans = new Transaction();
    String folderId = "";
    String source = "";
    String target = "";
    String sender = "";
    String receiver = "";
    String carbonCopy = "";
    String subject = "";
    String serviceType = "";
    String dueDate = "";
    int serviceId = 0;
    int senderId = 0;
    int receiverId = 0;
    try
    {
      Transfer t = new Transfer(transferID);
      
      folderId = t.getFolderID();
      
      Folder f = t.getFolder();
      if (f.getAttribute("SOURCE") != null) {
        source = f.getAttribute("SOURCE").toString();
      }
      if (f.getAttribute("TARGET") != null) {
        target = f.getAttribute("TARGET").toString();
      }
      if (f.getAttribute("SENDER") != null)
      {
        sender = f.getAttribute("SENDER").toString();
        senderId = Integer.parseInt(sender);
      }
      if (f.getAttribute("RECEIVER") != null)
      {
        receiver = f.getAttribute("RECEIVER").toString();
        receiverId = Integer.parseInt(receiver);
      }
      if (t.getAttribute("TRANSFER_SUBJECT") != null) {
        subject = t.getAttribute("TRANSFER_SUBJECT").toString();
      }
      if (f.getAttribute("CARBON_COPY") != null) {
        carbonCopy = f.getAttribute("CARBON_COPY").toString();
      }
      if (f.getAttribute("FOLDER_DUEDATE") != null) {
        dueDate = f.getAttribute("FOLDER_DUEDATE").toString();
      }
      if (f.getAttribute("SERVICE_TYPE") != null)
      {
        serviceType = f.getAttribute("SERVICE_TYPE").toString();
        serviceId = Integer.parseInt(serviceType);
      }
      Folder newfold = null;
      try
      {
        HashMap<String, Object> attributes = f.getAttributes();
        attributes.remove("DKEY");
        
        newfold = new Folder(attributes);
        newfold.setAttribute("TYPE", documentCategory);
        if (documentCategory.equalsIgnoreCase("Outgoing"))
        {
          newfold.setAttribute("SOURCE", target);
          newfold.setAttribute("TARGET", "");
          newfold.setAttribute("SENDER", receiverId == 0 ? "" : Integer.valueOf(receiverId));
          newfold.setAttribute("RECEIVER", senderId == 0 ? "" : Integer.valueOf(senderId));
        }
        else
        {
          newfold.setAttribute("SOURCE", target);
          newfold.setAttribute("TARGET", "");
          newfold.setAttribute("SENDER", receiverId == 0 ? "" : Integer.valueOf(receiverId));
        }
        newfold.setAttribute("CARBON_COPY", carbonCopy);
        newfold.setAttribute("SUBJECT", subject);
        newfold.setAttribute("FOLDER_DUEDATE", dueDate);
        newfold.setAttribute("REFERENCE_NUMBER", "");
        
        newfold.setAttribute("SERVICE_TYPE", serviceId == 0 ? "" : Integer.valueOf(serviceId));
        if ((!delegatedUserGctId.equals("0")) && (!delegatedUserGctId.equals("0"))) {
          newfold.setAttribute("DELEGATE_FOR", delegatedUserGctId);
        }
        newfold.insert(trans);
        

        Item[] itemArr = t.getFolder().getItems();
        for (int i = 0; i < itemArr.length; i++)
        {
          Item item = itemArr[i];
          newfold.addItem(trans, item);
        }
        trans.commit();
      }
      catch (Exception e)
      {
        Transaction.rollback(trans);
        throw e;
      }
      finally
      {
        Transaction.close(trans);
      }
      FolderLink link = new FolderLink();
      link.saveLinkedFolder(f.getId(), newfold.getId());
      FolderLink fl = new FolderLink();
      List<FolderLink> flList = fl.getLinkedFolder(f.getId());
      for (int j = 0; j < flList.size(); j++)
      {
        FolderLink newLf = new FolderLink();
        newLf.setAttribute("FOLDER_ID", newfold.getId());
        newLf.setAttribute("LINKED_FOLDER_ID", ((FolderLink)flList.get(j))
          .getAttribute("LINKED_FOLDER_ID"));
        if ((!delegatedUserGctId.equals("0")) && (!delegatedUserGctId.equals("0"))) {
          newLf.setAttribute("DELEGATE_FOR", delegatedUserGctId);
        }
        newLf.save();
      }
      TransferData tdata = new TransferData(newfold, "", 
        newfold.getStringAttribute("LABEL"), "");
      


      String newTransferId = "";
      if ((!delegatedUserGctId.equals("0")) && (!delegatedUserGctId.equals("")))
      {
        ObjectList<Transfer> transfers = tdata.createTransfers(delegatedUserGctId, CurrentCTSPreferences.getUserDepartement());
        newTransferId = ((Transfer)transfers.get(0)).getID();
      }
      else
      {
        ObjectList<Transfer> transfers = tdata.createTransfers(CurrentCTSPreferences.getCtsUser(), CurrentCTSPreferences.getUserDepartement());
        newTransferId = ((Transfer)transfers.get(0)).getID();
      }
      return newfold.getId();
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return "Error";
  }
  
  public static String getReferenceByDocId(String docId)
    throws Exception
  {
    String reference = "";
    Correspondence corr = new Correspondence(docId);
    
    if(corr != null && corr.getAttribute("REFERENCE_NUMBER") != null)
    {
    	reference = corr.getAttribute("REFERENCE_NUMBER").toString();
    }

    return reference;
  }
  
  public static void setRegisteredDateAndBy(String docId)
    throws Exception
  {
    Hashtable<String, Object> fields = new Hashtable();
    DateFormat dateFormatNeeded = new SimpleDateFormat("dd/MM/yyyy");
    String date = dateFormatNeeded.format(new Date());
    
    fields.put("REGISTERED_DATE", date);
    fields.put("REGISTERED_BY", CurrentESSession.getUserCode());
    
    CTSCService ctscService = (CTSCService)clsStaticData.getService("ctsc");
    RecordSet.Record record = new RecordSet.Record(ctscService.getDBName(), "CSFOLDER", null, null, docId, fields);
    record.save();
  }
  
  public static List<Transfer> getInboxTransfers(String documentId)
    throws Exception
  {
    CTSObjectsFactory<Transfer> fct = new CTSObjectsFactory(Transfer.class, "CTS_TRANSFER");
    return fct.list("select * from CTS_TRANSFER where FOLDER_ID = '" + documentId + "' and " + "TRANSFER_STATUS" + " = 'Inbox'");
  }
  
  public static boolean completeMainCorrespondence(String documentId)
    throws Exception
  {
    boolean result = false;
    /*List<Transfer> list = getInboxTransfers(documentId);
    if (list.isEmpty())
    {*/
      result = true;
      Hashtable<String, Object> fields = new Hashtable();
      fields.put("STATUS", "Closed");
      
      CTSCService ctscService = (CTSCService)clsStaticData.getService("ctsc");
      RecordSet.Record record = new RecordSet.Record(ctscService.getDBName(), "CSFOLDER", null, null, documentId, fields);
      record.save();
    /*}*/
    return result;
  }
  public static boolean completeMainCorrespondence(String documentId,String sendingSms)
		    throws Exception
		  {
		    boolean result = false;
		    /*List<Transfer> list = getInboxTransfers(documentId);
		    if (list.isEmpty())
		    {*/
		      result = true;
		      Hashtable<String, Object> fields = new Hashtable();
		      fields.put("STATUS", "Closed");
		      
		      CTSCService ctscService = (CTSCService)clsStaticData.getService("ctsc");
		      RecordSet.Record record = new RecordSet.Record(ctscService.getDBName(), "CSFOLDER", null, null, documentId, fields);
		      record.save();
		    /*}*/
		    return result;
		  }
  
  public static void reactivateCorrespondence(String token, String reactivateGridList)
    throws Exception
  {
    boolean result = false;
    
    Audit auditTransfer = null;
    Audit auditFolder = null;
    
    String documentId = "";String transferId = "";
    
    JSONObject jsnobject = new JSONObject(reactivateGridList);
    
    JSONArray jsonArray = jsnobject.getJSONArray("reactivateGridList");
    
    JSONObject explrObject = null;
    for (int i = 0; i < jsonArray.length(); i++)
    {
      explrObject = jsonArray.getJSONObject(i);
      documentId = (String)explrObject.get("documentId");
      transferId = (String)explrObject.get("transferId");
      

      Transfer transfer = new Transfer(transferId);
      transfer.changeStatus("Inbox", "", token);
      SqlTool.execute("CTS", "update cts_transfer set CLOSEDBY_ID = '',CLOSED_DATE='' where DKEY = "+ transferId);
      auditTransfer = CTSUtilities.auditTrail(null, transfer, "COMPLETETRANSFER");
      /*List<Transfer> list = getInboxTransfers(documentId);
      if (list.isEmpty())
      {*/
        result = true;
        Hashtable<String, Object> fields = new Hashtable();
        fields.put("STATUS", "Created");
        
        CTSCService ctscService = (CTSCService)clsStaticData.getService("ctsc");
        RecordSet.Record record = new RecordSet.Record(ctscService.getDBName(), "CSFOLDER", null, null, documentId, fields);
        record.save();
      /*}
      if (result)
      {
        auditFolder = CTSUtilities.auditTrail(null, transfer, "COMPLETE");
        CTSMail.sendMailForComplete(transferId);
      }*/
    }
  }
  
  public static void saveRegistrationData(String folderId, String referenceNumber,String ISCEDA,String linkReferenceNumber)
    throws Exception
  {
    Hashtable<String, Object> fields = new Hashtable();
    DateFormat dateFormatNeeded = new SimpleDateFormat("dd/MM/yyyy");
    String date = dateFormatNeeded.format(new Date());
  
    referenceNumber = Correspondence.getReferenceByDocId(folderId);
    if (StringUtils.isEmpty(referenceNumber)) {
    	
    	
    	if( linkReferenceNumber  !=  null   &&  !linkReferenceNumber.isEmpty()){
    		String linkTypeFolderId =  GetFodlerID(linkReferenceNumber);
		    
			if(linkTypeFolderId==  null ||  linkTypeFolderId .trim().equalsIgnoreCase("")){

				
				referenceNumber = new Transfer().getGeneratedReferenceNumber(new Folder(folderId));
			
			}else{
				referenceNumber=linkReferenceNumber;
				org.json.simple.JSONObject obj=  Correspondence.getlinkedRefrenceNumberId(linkTypeFolderId);
				
				String DKEYCSFOLDER_LINKED_PARENT=(String) obj.get("DKEYCSFOLDER_LINKED_PARENT");
			
				referenceNumber=(String) obj.get("REFERENCE_NUMBER");
			    
			    
				if(!DKEYCSFOLDER_LINKED_PARENT.isEmpty())
					fields.put("CSFOLDER_LINKED_PARENT", Integer.parseInt(DKEYCSFOLDER_LINKED_PARENT)); 
				    saveLinkedFolder(linkTypeFolderId,folderId);
			}
		    
		
		}else{
			
			referenceNumber = new Transfer().getGeneratedReferenceNumber(new Folder(folderId));
		}
    	
     }
    fields.put("REFERENCE_NUMBER", referenceNumber);
    fields.put("REGISTERED_DATE", date);
    fields.put("REGISTERED_BY", CurrentESSession.getUserCode());
    fields.put("ISCEDA", ISCEDA);
    
    CTSCService ctscService = (CTSCService)clsStaticData.getService("ctsc");

    /*Element eltRoot = null;
    String barcodeParam = clsStaticData.getServiceParamValue("ctsc", "CTSBARCODE", "");
    if ((barcodeParam != null) && (barcodeParam.length() > 0))
    {
      eltRoot = (Element)new clsJDOM(barcodeParam).getRootElement().detach();
      String bcodeType = eltRoot.getChildText("TYPE");
      int bcodeWidth = Integer.parseInt(eltRoot.getChildText("WIDTH"));
      int bcodeHeight = Integer.parseInt(eltRoot.getChildText("HEIGHT"));
      boolean showLblTxt = Boolean.parseBoolean(eltRoot.getChildText("SHOWLABELTEXT"));
      TmpFile tmp = TmpFile.createNew("barcode", ".png", false);
      BarcodeAPI barApi = new BarcodeAPI();
      barApi.encodeBarcode(tmp.getFileObject(), bcodeType, referenceNumber, "png", bcodeWidth, bcodeHeight, showLblTxt);
      ESDocParams esParams = new ESDocParams(new File(tmp.getFileObject().getPath()));
      esParams.setDocName("BC_" + referenceNumber.replace('/', '-') + ".png");
      
      BarCode BC = new BarCode();
      BC.addBarcode(folderId, esParams, "");
    }*/
    RecordSet.Record record = new RecordSet.Record(ctscService.getDBName(), "CSFOLDER", null, null, folderId, fields);
    record.save();
  }
  
  
  public static void saveRegistrationData(String folderId, String referenceNumber,String ISCEDA)
		    throws Exception
		  {
		    Hashtable<String, Object> fields = new Hashtable();
		    DateFormat dateFormatNeeded = new SimpleDateFormat("dd/MM/yyyy");
		    String date = dateFormatNeeded.format(new Date());
		  
		    referenceNumber = Correspondence.getReferenceByDocId(folderId);
		    if (StringUtils.isEmpty(referenceNumber)) {
		    	
		    	
					
					referenceNumber = new Transfer().getGeneratedReferenceNumber(new Folder(folderId));
				
		    	
		     }
		    fields.put("REFERENCE_NUMBER", referenceNumber);
		    fields.put("REGISTERED_DATE", date);
		    fields.put("REGISTERED_BY", CurrentESSession.getUserCode());
		    fields.put("ISCEDA", ISCEDA);
		    
		    CTSCService ctscService = (CTSCService)clsStaticData.getService("ctsc");

		    /*Element eltRoot = null;
		    String barcodeParam = clsStaticData.getServiceParamValue("ctsc", "CTSBARCODE", "");
		    if ((barcodeParam != null) && (barcodeParam.length() > 0))
		    {
		      eltRoot = (Element)new clsJDOM(barcodeParam).getRootElement().detach();
		      String bcodeType = eltRoot.getChildText("TYPE");
		      int bcodeWidth = Integer.parseInt(eltRoot.getChildText("WIDTH"));
		      int bcodeHeight = Integer.parseInt(eltRoot.getChildText("HEIGHT"));
		      boolean showLblTxt = Boolean.parseBoolean(eltRoot.getChildText("SHOWLABELTEXT"));
		      TmpFile tmp = TmpFile.createNew("barcode", ".png", false);
		      BarcodeAPI barApi = new BarcodeAPI();
		      barApi.encodeBarcode(tmp.getFileObject(), bcodeType, referenceNumber, "png", bcodeWidth, bcodeHeight, showLblTxt);
		      ESDocParams esParams = new ESDocParams(new File(tmp.getFileObject().getPath()));
		      esParams.setDocName("BC_" + referenceNumber.replace('/', '-') + ".png");
		      
		      BarCode BC = new BarCode();
		      BC.addBarcode(folderId, esParams, "");
		    }*/
		    RecordSet.Record record = new RecordSet.Record(ctscService.getDBName(), "CSFOLDER", null, null, folderId, fields);
		    record.save();
		  }
  
  public static final class CSFOLDER_CTSC
  {
    public static final String TableName = "CSFOLDER";
    public static final String DKEY = "DKEY";
    public static final String DATECRE = "DATECRE";
    public static final String DATEMOD = "DATEMOD";
    public static final String USERCRE = "USERCRE";
    public static final String USERMOD = "USERMODE";
    public static final String LABEL = "LABEL";
    public static final String REF_NUMBER = "REFERENCE_NUMBER";
    public static final String TYPE = "TYPE";
    public static final String STATUS = "STATUS";
    public static final String SOURCE = "SOURCE";
    public static final String INCOMING = "INCOMING";
    public static final String EXTID = "EXTID";
    public static final String TARGET = "TARGET";
    public static final String SENDER = "SENDER";
    public static final String RECEIVER = "RECEIVER";
    public static final String PRIORITY = "PRIORITY";
    public static final String PRIVACY = "PRIVACY";
    public static final String SERVICE_TYPE = "SERVICE_TYPE";
    public static final String NOTE = "NOTE";
    public static final String DELEGATE_FOR = "DELEGATE_FOR";
    public static final String RECEIVE_DATE = "RECEIVE_DATE";
    public static final String RECEIVE_DATE_HIJ = "RECEIVE_DATE_HIJRI";
    public static final String RECEIVEDATE = "RECEIVEDATE";
    public static final String MODIFICATION_DATE = "MODIFICATION_DATE";
    public static final String MODIFICATION_DATE_HIJRI = "MODIFICATION_DATE_HIJRI";
    public static final String CREATION_DATE = "CREATION_DATE";
    public static final String CREATION_DATE_HIJRI = "CREATION_DATE_HIJRI";
    public static final String RECEIVEDATEHIGRI = "RECEIVEDATEHIGRI";
    public static final String MODIFIED_BY = "MODIFIED_BY";
    public static final String FOLDER_DUEDATE = "FOLDER_DUEDATE";
    public static final String REFERENCE_DATE = "EXTERNAL_REF_DATE";
    public static final String ATTACHMENT_DESCRIPTION = "ATTACHMENT_DESCRIPTION";
    public static final String REFERENCE_HIJRIDATE = "EXTERNAL_REF_DATE_HIJRI";
    public static final String CREATIONDATEHIGRI = "CREATIONDATEHIGRI";
    public static final String FOLDER_HIJRIDUEDATE = "FOLDER_HIJRIDUEDATE";
    public static final String FILLING_PLAN = "FILLING_PLAN";
    public static final String SOURCE_NAME = "SOURCE_NAME";
    public static final String TARGET_NAME = "TARGET_NAME";
    public static final String RECEIVER_NAME = "RECEIVER_NAME";
    public static final String SENDER_NAME = "SENDER_NAME";
    public static final String CREATED_BY = "CREATED_BY";
    public static final String CREATED_BY_ID = "CREATED_BY_ID";
    public static final String CARBON_COPY = "CARBON_COPY";
    public static final String EXTERNAL_REFERENCE = "EXTERNAL_REFERENCE";
    public static final String CLASSIFICATION = "CLASSIFICATION";
    public static final String BODY = "BODY";
    public static final String COMMENTS = "COMMENTS";
    public static final String TAGS = "TAGS";
    public static final String REGISTERED_BY = "REGISTERED_BY";
    public static final String REGISTERED_DATE = "REGISTERED_DATE";
    public static final String FOLDER_DATE = "FOLDER_DATE";
    public static final String CREATIONDATE = "CREATIONDATE";
    public static final String PARENT_TYPE = "PARENT_TYPE";
    public static final String ISCEDA = "ISCEDA";
    public static final String PERIOD = "PERIOD";
    public static final String IS_REPLY_REQUIRED = "IS_REPLY_REQUIRED";
    public static final String MAIN_SUBJECT = "MAIN_SUBJECT";
    public static final String SUB_SUBJECT = "SUB_SUBJECT";
  }
  
  
  public static void saveRegistrationDataCustom(String folderId, String linkTypeFolderId,String ISCEDA)
		    throws Exception
		  {
		    Hashtable<String, Object> fields = new Hashtable();
		    DateFormat dateFormatNeeded = new SimpleDateFormat("dd/MM/yyyy");
		    String date = dateFormatNeeded.format(new Date());
		   
		    
			org.json.simple.JSONObject obj=  getlinkedRefrenceNumberId(linkTypeFolderId);
			
			String DKEYCSFOLDER_LINKED_PARENT=(String) obj.get("DKEYCSFOLDER_LINKED_PARENT");
		
			String	reference_number=(String) obj.get("REFERENCE_NUMBER");
		    
		    
			if(StringUtils.isNotEmpty(DKEYCSFOLDER_LINKED_PARENT))
			{
				fields.put("CSFOLDER_LINKED_PARENT", Integer.parseInt(DKEYCSFOLDER_LINKED_PARENT));
			}
			fields.put("REFERENCE_NUMBER", reference_number);
		    fields.put("REGISTERED_DATE", date);
		    fields.put("REGISTERED_BY", CurrentESSession.getUserCode());
		    fields.put("ISCEDA", ISCEDA);
		    CTSCService ctscService = (CTSCService)clsStaticData.getService("ctsc");
		    

		    RecordSet.Record record = new RecordSet.Record(ctscService.getDBName(), "CSFOLDER", null, null, folderId, fields);
		    record.save();
		  }
  

	public static synchronized org.json.simple.JSONObject getlinkedRefrenceNumberId(String folderId) throws SQLException{
		String CSFOLDER_LINKED_PARENT="";
		String REFERENCE_NUMBER="";
		String TYPE="";
		String reference_number="";
		int year  = 0;
		org.json.simple.JSONObject obj=new org.json.simple.JSONObject();
		Long DKEYCSFOLDER_LINKED_PARENT = null;
		
		
		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;
		
		try {
			String sql = "SELECT * FROM CSFOLDER  where dkey='"+folderId+"' ";
			res = db.execQuery(sql);
			
			
			
			while (res.next()) {
				
				CSFOLDER_LINKED_PARENT=res.getString("CSFOLDER_LINKED_PARENT");
				REFERENCE_NUMBER=res.getString("REFERENCE_NUMBER");
				TYPE=res.getString("TYPE");
				year = res.getInt("YEAR");
			}
			
			res.close();
			if(year < 1441)
			{
				obj.put("DKEYCSFOLDER_LINKED_PARENT", "");
				obj.put("REFERENCE_NUMBER",  new Transfer().getGeneratedReferenceNumber(new Folder(folderId)));
			}
			else if(CSFOLDER_LINKED_PARENT==null || CSFOLDER_LINKED_PARENT.length() == 0){
				String sqll="insert into  CSFOLDER_LINKED_PARENTS VALUES( CSFOLDER_LINKED_PARENTS_SEQ.NEXTVAL,"+folderId+",1,'"+REFERENCE_NUMBER+"','"+TYPE+"')";
			
				//	SqlTool.execute("CTS", "insert into  CSFOLDER_LINKED_PARENTS select (select nvl(max(dkey),0) from CSFOLDER_LINKED_PARENTS) + 1,"+folderId+",1,'"+REFERENCE_NUMBER+"','"+TYPE+"'   from dual");
		
				
			
				PreparedStatement ps = null;
				ResultSet rs = null;
				DBUtil dbUtil = null;
				try {
					CTSCService ctscService = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
					dbUtil = new DBUtil(ctscService.getDBName());
				
					 ps = dbUtil.getConnection().prepareStatement(sqll,
					        new String[] { "DKEY" });

				

					
					if (ps.executeUpdate() > 0) {

					    ResultSet generatedKeys = ps.getGeneratedKeys();

					    if (null != generatedKeys && generatedKeys.next()) {

					    	DKEYCSFOLDER_LINKED_PARENT = generatedKeys.getLong(1);
					    	 System.out.println(DKEYCSFOLDER_LINKED_PARENT);
					    }
					
					
					
					}
					
				
				} catch (SQLException e) {
					e.printStackTrace();
				} finally {
					DBUtil.closePrepareStatement(ps);
					DBUtil.closeRS(rs);
					DBUtil.close(dbUtil);
				}
				String sqll2="update CSFOLDER set CSFOLDER_LINKED_PARENT ="+DKEYCSFOLDER_LINKED_PARENT+" where dkey = '"+folderId+"'";
				SqlTool.execute("CTS", sqll2);
				reference_number = REFERENCE_NUMBER+"/1";
				obj.put("DKEYCSFOLDER_LINKED_PARENT", DKEYCSFOLDER_LINKED_PARENT+"");
				obj.put("REFERENCE_NUMBER", reference_number);
				
			
			}else{
				
			sql = "SELECT * FROM CSFOLDER_LINKED_PARENTS  where dkey='"+CSFOLDER_LINKED_PARENT+"' ";
				res = db.execQuery(sql);
				
				String FOLDER_ID="";
				String CC_ID="";
				String REFERENCE_NUMBERnn="";
				
				
				while (res.next()) {
					
					FOLDER_ID=res.getString("FOLDER_ID");
					CC_ID=res.getString("CC_ID");
					REFERENCE_NUMBERnn=res.getString("REFERENCE_NUMBER");

				}
				
				int cpt=1;
				
				if(CC_ID == null || CC_ID.length() == 0)
				{
					cpt = Integer.parseInt("1");
				}
				else
				{
					cpt = Integer.parseInt(CC_ID)+1;
				}
				
				String sqll="update CSFOLDER_LINKED_PARENTS set CC_ID ="+cpt+" where dkey = '"+CSFOLDER_LINKED_PARENT+"'";
				SqlTool.execute("CTS", sqll);
				
				
				reference_number = REFERENCE_NUMBERnn+"/"+cpt;
				
				
				obj.put("DKEYCSFOLDER_LINKED_PARENT", CSFOLDER_LINKED_PARENT);
				obj.put("REFERENCE_NUMBER", reference_number);
			}
			
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		return obj;
	}


	public static String NewCorrespondenceByTemplateCustomized(String token, String documentCategory, String transferID,String delegatedUserGctId,String fromWhere) throws Exception
	{

		Transaction trans = new Transaction();
		String folderId = "";
		String source = "";
		String reference_number = "";
		String target = "";
		String sender = "";
		String receiver = "";
		String carbonCopy = "";
		String subject = "";
		String serviceType = "";
		String dueDate = "";
		int serviceId = 0;
		int senderId = 0;
		int receiverId = 0;
		
		String DKEYCSFOLDER_LINKED_PARENT="";
		try {
			Transfer t = new Transfer(transferID);
			
			folderId = t.getFolderID();

			Folder f = t.getFolder();

			if (f.getAttribute("SOURCE") != null) {
				source = f.getAttribute("SOURCE").toString();
			}
			if (f.getAttribute("REFERENCE_NUMBER") != null) {
			
				org.json.simple.JSONObject obj=  getlinkedRefrenceNumberId(folderId);
				
				 DKEYCSFOLDER_LINKED_PARENT=(String) obj.get("DKEYCSFOLDER_LINKED_PARENT");
			
				reference_number=(String) obj.get("REFERENCE_NUMBER");
		
			}
			if (f.getAttribute("TARGET") != null) {
				target = f.getAttribute("TARGET").toString();
			}
			
			if (f.getAttribute("SENDER") != null) {
				sender = f.getAttribute("SENDER").toString();
				senderId = Integer.parseInt(sender);
			}

			if (f.getAttribute("RECEIVER") != null) {
				receiver = f.getAttribute("RECEIVER").toString();
				receiverId = Integer.parseInt(receiver);
			}

			if (t.getAttribute(Transfer.Table.TRANSFER_SUBJECT) != null) {
				subject = t.getAttribute(Transfer.Table.TRANSFER_SUBJECT).toString();
			}
			
			if (f.getAttribute("CARBON_COPY") != null) {
				carbonCopy = f.getAttribute("CARBON_COPY").toString();
			}
			
			if (f.getAttribute("FOLDER_DUEDATE") != null) {
				dueDate = f.getAttribute("FOLDER_DUEDATE").toString();
			}
			if (f.getAttribute("SERVICE_TYPE") != null) {
				serviceType = f.getAttribute("SERVICE_TYPE").toString();
				serviceId = Integer.parseInt(serviceType);
			}
			

			/*
			 * Create a new folder according to the folder id got from transfer
			 * sent
			 */
			Folder newfold = null;
			try {
				HashMap<String, Object> attributes = f.getAttributes();
				attributes.remove("DKEY");
				attributes.remove("REFERENCE_NUMBER");
				
				newfold = new Folder(attributes);
				if(StringUtils.isNotEmpty(DKEYCSFOLDER_LINKED_PARENT))
				{
					newfold.setAttribute("CSFOLDER_LINKED_PARENT", Integer.parseInt(DKEYCSFOLDER_LINKED_PARENT));
				}
				
				newfold.setAttribute("TYPE", documentCategory);
				
				if(documentCategory.equalsIgnoreCase("Outgoing"))
				{
					if("Incoming".equals(f.getStringAttribute("TYPE")))
					{

						long roleId = new RoleAPI(t.getStringAttribute("TRANSFER_TO_DEPT", "")).getRole().getRoleID();
						newfold.setAttribute("SOURCE", roleId);
						newfold.setAttribute("TARGET", source);	
					}
					else
					{
						long roleId = new RoleAPI(t.getStringAttribute("TRANSFER_TO_DEPT", "")).getRole().getRoleID();
						newfold.setAttribute("SOURCE", roleId);
						newfold.setAttribute("TARGET", "");
					}
					newfold.setAttribute("SENDER", (receiverId==0?"":receiverId));
					newfold.setAttribute("RECEIVER", (senderId==0?"":senderId));
				}
				else {
					newfold.setAttribute("SOURCE", target);
					newfold.setAttribute("TARGET", "");
					newfold.setAttribute("SENDER", (receiverId==0?"":receiverId));
//					newfold.setAttribute("RECEIVER", null);
				}
				newfold.setAttribute("CARBON_COPY", carbonCopy);
				newfold.setAttribute("SUBJECT", subject);
				newfold.setAttribute("FOLDER_DUEDATE", dueDate);
				newfold.setAttribute("REFERENCE_NUMBER", reference_number);
//				newfold.setAttribute("REFERENCE_NUMBER", reference_number);
//				newfold.setAttribute("REFERENCE_NUMBER", reference_number);
				Calendar cal = Calendar.getInstance();
		        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		        String gregorianDate = dateFormat.format(cal.getTime());
		        String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
		        newfold.setAttribute("CREATION_DATE", new Date());
		        newfold.setAttribute("CREATION_DATE_HIJRI", hijriDate);
		        
		        newfold.setAttribute("DOCUMENT_CATEGORY_ID","" );
		        newfold.setAttribute("TEMPLATE_VIEW", "");
			        
				
				newfold.setAttribute("SERVICE_TYPE", (serviceId==0?"":serviceId));
				// mfd - issue m257
				//if(delegatedUserGctId!="0" && delegatedUserGctId!="")
				if(!delegatedUserGctId.equals("0") && !delegatedUserGctId.equals("0"))
					newfold.setAttribute(CSFOLDER_CTSC.DELEGATE_FOR, delegatedUserGctId);
				
				newfold.insert(trans);

				/* Adding items to the created folder */
				Item[] itemArr = t.getFolder().getItems();
				for (int i = 0; i < itemArr.length; i++) {
					Item item = itemArr[i];
					newfold.addItem(trans, item);
				}
				trans.commit();
			} catch (Exception e) {

				Transaction.rollback(trans);
				throw e;
			} finally {
				Transaction.close(trans);
			}

//			t.changeStatus("Closed", "");

			// Linked Mail 
			FolderLink link = new FolderLink();
			link.saveLinkedFolder(f.getId(), newfold.getId());
			FolderLink fl = new FolderLink();
			List<FolderLink> flList = fl.getLinkedFolder(f.getId());
			for (int j = 0; j < flList.size(); j++) {
				FolderLink newLf = new FolderLink();
				newLf.setAttribute(FolderLink.Table.FOLDERID, newfold.getId());
				newLf.setAttribute(FolderLink.Table.LINKEDFOLDER, flList.get(j)
						.getAttribute(FolderLink.Table.LINKEDFOLDER));
				// mfd - issue m257
				//if(delegatedUserGctId!="0" && delegatedUserGctId!="")
				if(!delegatedUserGctId.equals("0") && !delegatedUserGctId.equals("0"))
					newLf.setAttribute(FolderLink.Table.DELEGATE_FOR, delegatedUserGctId);
				
				newLf.save();
			}

			/* Create transfer for the created folder */
			TransferData tdata = new TransferData(newfold, "",
					newfold.getStringAttribute(CSFOLDER.LABEL), "");
			// mfd - issue m257 ->
			//ObjectList<Transfer> transfers = tdata.createTransfers(CurrentCTSPreferences.getCtsUser(), CurrentCTSPreferences.getUserDepartement());
			//String newTransferId = transfers.get(0).getID();
			String newTransferId = "";
			if(!delegatedUserGctId.equals("0") && !delegatedUserGctId.equals("")){
				ObjectList<Transfer> transfers = tdata.createTransfers(delegatedUserGctId, CurrentCTSPreferences.getUserDepartement());
				newTransferId = transfers.get(0).getID();
			}else{
				ObjectList<Transfer> transfers = tdata.createTransfers(CurrentCTSPreferences.getCtsUser(), CurrentCTSPreferences.getUserDepartement());
				newTransferId = transfers.get(0).getID();
			}
			// mfd - issue m257 <-

//			// Attachments
			Attachment att = new Attachment();
			List<Attachment> attRec = att.getAttachementByFoldIdOnly(f.getId());//att.getAttachementByFoldId(f.getId(),transferID);

			if (attRec.size() > 0) {

				Hashtable<String, Object> allparams = new Hashtable<String, Object>();
				String ffiD = newfold.getId();
				String cuID = CurrentESSession.getAttributeString("userkey", "");
				allparams.put("CTS_ATTACHMENT_TAG" + "." + "TAG_NAME", "Old Attachments");
				allparams.put("CTS_ATTACHMENT_TAG" + "." + "PARENT_DKEY", "2S");
				allparams.put("CTS_ATTACHMENT_TAG" + "." + "FOLDER_ID", ffiD);
				allparams.put("CTS_ATTACHMENT_TAG" + "." + "ADDED_BY", cuID);

				es.cls.core.db.Record record = new es.cls.core.db.Record("CTS", "CTS_ATTACHMENT_TAG");
				record.addRecord(allparams, new es.cls.core.db.UpdateLinksAndFT());

				record.execute(new es.cls.core.db.UpdateLinksAndFT());

				String tagID = record.getFirstKey();

				for (int i = 0; i < attRec.size(); i++) {
					Attachment a = new Attachment();

					a.setAttribute(Attachment.Table.FOLDERID, newfold.getId());
					if (attRec.get(i).getAttribute(Attachment.Table.TRANSFERID) == "") {
						a.setAttribute(Attachment.Table.TRANSFERID, "");
					} else {
						a.setAttribute(Attachment.Table.TRANSFERID, newTransferId);
					}

					a.setAttribute(Attachment.Table.TAG, tagID);
					a.setAttribute(Attachment.Table.ATTACH_NAME,
							attRec.get(i).getAttribute(Attachment.Table.ATTACH_NAME));

					a.setAttribute(Attachment.Table.ATTACH_TYPE, "A");

					a.save();

					ESDocAPI[] docApi = attRec.get(i).getAttachedFiles();
					String sourceuri = docApi[0].getLatestRevision().getDocURI().toString();
					ESDocParams edp = new ESDocParams(sourceuri);
					if(edp != null){
						a.attach(edp);
					}

					DBUtil db = null;
					String sql = "";
					ResultSet res = null;

					db = new DBUtil("dPortal");
					String olddocId = "";
					String newdocId = "";

					try {
						res = db.execQuery("select dkey from csdocs where recordkey = '"
								+ attRec.get(i).getAttribute(Attachment.Table.DKEY)
								+ "' and tablename = 'CTS_ATTACHMENT' and current_version = 'true'");
						String lastestDkey = "";
						while (res.next()) {
							olddocId = res.getString("dkey");
						}

					} catch (SQLException e) {
						e.printStackTrace();
					} finally {
						DBUtil.closeRS(res);
						DBUtil.close(db);
					}

					try {
						db = new DBUtil("dPortal");
						res = db.execQuery("select dkey from csdocs where recordkey = '" + a.getID()
								+ "' and tablename = 'CTS_ATTACHMENT' and current_version = 'true'");
						String lastestDkey = "";
						while (res.next()) {
							newdocId = res.getString("dkey");
						}

					} catch (SQLException e) {
						e.printStackTrace();
					} finally {
						DBUtil.closeRS(res);
						DBUtil.close(db);
					}

					if (newdocId != "") {
						try {
							db = new DBUtil("dPortal");

							sql = "select * from csviewer_annots where DOCURI like '%" + olddocId + "'";

							res = db.execQuery(sql);

							es.cls.core.db.Record annotRecord = new es.cls.core.db.Record("dPortal", "CSVIEWER_ANNOTS");
							int iii = 0;
							while (res != null && res.next()) {
								iii++;
								Hashtable<String, Object> annotParams = new Hashtable<String, Object>();
								//
								String docuri = res.getString("docuri");

								String[] parts = docuri.split("dPortal/");

								docuri = parts[0] + "dPortal/" + newdocId;
								annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.DOCURI, docuri);
								annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE,
										res.getString("page"));
								annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.TYPE,
										res.getString("type"));
								annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSX,
										res.getString("posx"));
								annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSY,
										res.getString("posy"));
								annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.WIDTH,
										res.getString("width"));
								annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.HEIGHT,
										res.getString("height"));

								annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATEDBY,
										res.getString("createdby"));
								annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATION_TIME,
										res.getString("creation_time"));
								annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.ANNOTATION_DATA,
										res.getString("annotation_data"));

								if (res.getString("bgcolor") != null) {
									allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.BGCOLOR,
											res.getString("bgcolor"));
								}

								annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.OPACITY,
										res.getString("opacity"));

								annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_HEIGHT,
										res.getString("page_height"));
								annotParams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_WIDTH,
										res.getString("page_width"));
								// annotParams.put(ViewerAnnots.Table.TableName
								// + "." + ViewerAnnots.Table.PERMISSIONS,
								// res.getString("permissions"));

								annotRecord.addRecord(annotParams, new es.cls.core.db.UpdateLinksAndFT());

							}

							if (iii > 0)
								annotRecord.execute(new es.cls.core.db.UpdateLinksAndFT());

						} catch (SQLException e) {
							e.printStackTrace();
						} finally {
							DBUtil.closeRS(res);
							DBUtil.close(db);
						}

					}

				}
			}
			
			
			
			
			
		//	 Notes
			/*JSONArray jArr = new JSONArray();
			jArr = new CTSNotes().getNotes(folderId);
			
			for (int i = 0; i < jArr.length(); i++) {
				Annotation annot = new Annotation();
				JSONObject jsonOb = jArr.getJSONObject(i);
				annot.setAnnUser(jsonOb.getString("UserId"));
				annot.setAnnText(jsonOb.getString("Text"));
				
				if(jsonOb.getString("Private").equalsIgnoreCase("false"))
					annot.setAnnType(Annotation.ANN_TYPE_PUBLIC);		
				else
					annot.setAnnType(Annotation.ANN_TYPE_PRIVATE);
				
				CTSCService ctscService = (CTSCService) clsStaticData.getService(serviceList.STR_CTSC);
				ESDB esdb = new ESDB(ctscService.getDBName(), CSFOLDER.TableName, newfold.getId());
				annot.setAnnUri(esdb.toString());
				
				annot.add();
			}*/

			// Audit audit = new Audit(t,
			// BamActionsCTSEXT.CTSEXTActions.CREATEOUTGOING);
			// audit.insert();

			return newfold.getId();

		} catch (Exception e) {
			e.printStackTrace();

			return "Error";
		}
	}
	
	 public static  String GetFodlerID(String  referenceNumber )
	{

		DBUtil db = null;
		String FodlerID = "";
		ResultSet res = null;

		try {
			db = new DBUtil("CTS");
			 
				res = db.execQuery("SELECT DKEY  ,REFERENCE_NUMBER   from CSFOLDER_AUTOCOMPLETE WHERE REFERENCE_NUMBER = '" + referenceNumber
						+ "' and TYPE = 'Outgoing' ");
			 	if(res != null){
			 		while (res.next()) {
						FodlerID = res.getString("dkey");
					}
			 	}
			

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		return FodlerID;
	}  
	  public static void saveLinkedFolder(String linkTypeFolderId, String folderId)
			    throws Exception
			  {
			    try
			    {
			          FolderLink l = new FolderLink();
			          l.setAttribute("FOLDER_ID", folderId);
			          l.setAttribute("LINKED_FOLDER_ID", linkTypeFolderId);
			          l.setAttribute("ISLINKED", 1);
			          l.save();
			    }
			    catch (Exception e)
			    {
			      e.printStackTrace();
			    }
			  }
	  
	  public String createInternalDraftFromWebService( String usercode, String department1,String department2,ESURI uriDest, HashMap<String, Object> itemAttributes, ESDocParams[] lstuploadedfiles, String templateURI, String bookmarks,String linkReferenceNumber)
			    throws Exception
			  {
			    Transaction transaction = null;
			    String dbname = uriDest.getPart(3);
			    String itemTable = uriDest.getPart(4);
			    ESDB itemURI;
			    try
			    {
			      String currentDepartment = department1;
			      long currentDepId = new RoleAPI(currentDepartment).getRole().getRoleID();
			      itemAttributes.put("CREATED_BY_ORG", String.valueOf(currentDepId));
			      
			      transaction = new Transaction();
			      insert(transaction);
			      itemURI = insertItem(transaction, dbname, itemTable, 
			        itemAttributes);
			      Item item = new Item(itemURI);
			      item.setAttributes(itemAttributes);
			      addItem(item);
			      transaction.commit();
			    }
			    catch (Exception e)
			    {
			      Transaction.rollback(transaction);
			      throw e;
			    }
			    finally
			    {
			      Transaction.close(transaction);
			    }
			    for (ESDocParams esdocparam : lstuploadedfiles) {
			      Attachment obj = new Attachment();
			      obj.setAttribute("FOLDER_ID", getId());
			      obj.setAttribute("ATTACH_NAME", esdocparam.getDocName());
			      obj.setAttribute("ATTACH_TYPE", "C");
			      obj.setAttribute("ATTACH_OWNER", 
			        CurrentESSession.getUserCode());
			      obj.setAttribute("TAG","1S");
			      obj.save();
			      obj.attach(esdocparam);
			      try
			      {
			        File f = new File(esdocparam.getSourceuri());
			        f.delete();
			      }
			      catch (Exception e)
			      {
			        clsStaticData.tra.warn(e);
			      }
			    }
			    if ((templateURI != null) && (templateURI.length() > 0))
			    {
			      ESURI esuri = URISolver.resolve(templateURI);
			      if ((esuri instanceof GETDOCS))
			      {
			        ESDocAPI doc = new ESDocAPI(templateURI);
			        File file = doc.getFile();
			        ESDocParams docparams = new ESDocParams();
			        if (!"".equals(bookmarks))
			        {
			          JSONObject jBookmarks = new JSONObject(bookmarks);
			          HashtableParams allparams = new HashtableParams();
			          String[] bookmarkNames = JSONObject.getNames(jBookmarks);
			          for (int i = 0; i < jBookmarks.length(); i++) {
			            allparams.add(bookmarkNames[i], 
			              jBookmarks.get(bookmarkNames[i]));
			          }
			          BookmarkFiller bf = new BookmarkFiller(file);
			          File result = bf.fillBookmarks(allparams);
			          docparams = new ESDocParams(result);
			        }
			        else
			        {
			          docparams = new ESDocParams(file);
			        }
			        docparams.setDocName(doc.getDocName());
			        
			        Attachment obj = new Attachment();
			        obj.setAttribute("FOLDER_ID", getId());
			        obj.setAttribute("TEMPLATE_URI", templateURI);
			        obj.setAttribute("ATTACH_TYPE", "C");
			        obj.setAttribute("ATTACH_OWNER",usercode);
			        obj.save();
			        obj.attach(docparams);
			      }
			    }
			    TransferData tdata = new TransferData(this, "", "", "");
			    Transfer t = (Transfer)tdata.createTransfersWebService2(usercode, department1,department2).get(0);
			    Transfer tt = (Transfer)tdata.createTransfersInbox(usercode,  department1 ,department2,t.getID()).get(0);
				 Correspondence.saveRegistrationData(getId(), "","",  linkReferenceNumber);

//			    Audit audit = new Audit(t, "CREATECORRESPONDENCE");
//			    audit.insert();
			    return t.getID();
			  }
	 
	  
	  
	 
	  
}



