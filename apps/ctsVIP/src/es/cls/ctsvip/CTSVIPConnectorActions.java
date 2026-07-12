package es.cls.ctsvip;

import java.io.IOException;
import java.util.List;

import org.jdom.Element;
import org.json.JSONException;
import org.json.JSONObject;

import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.Preference;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.TransferHistory;
import es.cls.ctsc.objects.lock.LockManager;
import es.cls.ctsc.objects.model.CTSAction;
import es.cls.ctsc.objects.model.CTSAttributes;
import es.cls.ctsc.objects.model.CTSBaseDocument;
import es.cls.ctsc.objects.model.CTSDocumentAttachment;
import es.cls.ctsc.objects.model.CTSNotes;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.objects.model.CTSValues;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.ctsvip.objects.model.CTSGridRecord;
import es.cls.data.core.CoreDao;
import es.cls.data.ctsc.CTSCDao;
import es.cls.doc.ESDocAPI;
import es.cls.fld.Folder;

public class CTSVIPConnectorActions
  extends BaseDispatcher
{
  private static final String dPortalDBName = "dPortal";
  private static final String ctsDBName = "CTS";
  
  public void cmd_advancesearchinterface()
    throws Exception
  {
    String token = getParamS("token", "");
    
    processJsonO(new CTSAttributes().getVIPAttributes(token));
  }
  
  public void cmd_addressbookallinternalstructuresandcontacts()
    throws Exception
  {
    processJsonA(CTSTransferEntity.getAllOrganizationsAndContacts());
  }
  
  public void cmd_getinboxtaskswithpurposeexcludingcategory()
    throws IOException, JSONException
  {
    String token = getParamS("token", "");
    String purposeId = getParamS("purposeId", "");
    String recordNumber = getParamS("recordNumber", "");
    String status = getParamS("status", "");
    String pageSize = getParamS("pageSize", "");
    processJsonO(new JSONObject().put("GetInboxTasksWithPurposeExcludingCategoryResult", new CTSGridRecord().getInboxTasks(token, purposeId, recordNumber, pageSize, status)));
  }
  
  public void cmd_completedocumentortask()
    throws Exception
  {
    String token = getParamS("token", "");
    String transferId = getParamS("transferId", "");
    String delegatedUserGctId = getParamS("delegatedUserGctId", "");
    String closureComments = getParamS("closureComments", "");
    Transfer transfer = new Transfer(transferId);
    transfer.changeStatus("Closed", closureComments, token);
    if (!delegatedUserGctId.equalsIgnoreCase("0")) {
      transfer.setAttribute("DELEGATE_FOR", delegatedUserGctId);
    }
  }
  
  public void cmd_getinboxtasks()
    throws IOException, JSONException
  {
    String token = getParamS("token", "");
    String recordNumber = getParamS("recordNumber", "");
    String pageSize = getParamS("pageSize", "");
    processJsonA(new CTSGridRecord().getInboxTasks(token, "null", recordNumber, pageSize, "Inbox"));
  }
  
  public void cmd_getinboxtaskswithpurpose()
    throws IOException, JSONException
  {
    String token = getParamS("token", "");
    String purposeId = getParamS("transferPurposeId", "");
    String recordNumber = getParamS("recordNumber", "");
    
    String pageSize = getParamS("pageSize", "");
    processJsonA(new CTSGridRecord().getInboxTasks(token, purposeId, recordNumber, pageSize, "Inbox"));
  }
  
  public void cmd_getsenttaskswithoutcategory()
    throws IOException, JSONException
  {
    String token = getParamS("token", "");
    
    String recordNumber = getParamS("recordNumber", "");
    
    String pageSize = getParamS("pageSize", "");
    processJsonA(new CTSGridRecord().getInboxTasks(token, "null", recordNumber, pageSize, "Sent"));
  }
  
  public void cmd_getsenttaskswithpurpose()
    throws IOException, JSONException
  {
    String token = getParamS("token", "");
    String purposeId = getParamS("transferPurposeId", "");
    String recordNumber = getParamS("recordNumber", "");
    
    String pageSize = getParamS("pageSize", "");
    processJsonA(new CTSGridRecord().getInboxTasks(token, purposeId, recordNumber, pageSize, "Sent"));
  }
  
  public void cmd_getinboxtaskscount()
    throws Exception
  {
    String type = getParamS("type", "");
    String filter = getParamS("filter", "");
    if(filter.equals("and transfer_to is not null")){
    	filter="and transfer_to is not null and TRANSFER_TO_DEPT in('" + CurrentESSession.getAttributeString("ctsDepartment", "")+ "')";
    }
    String count = new CTSGridRecord().getCountWithPurpose("null", "Inbox", type,filter);
    
    processString(count);
  }
  
  public void cmd_getinboxtaskscounter()
		    throws Exception
		  {
		    String type = getParamS("type", "");
		    String filter = getParamS("filter", "");
		    String purpose = getParamS("transferPurposeId", "");
		    String token = CurrentESSession.getUserCode();
		    if(filter.equals("user"))
		    {
		    	filter=" TRANSFER_STATUS = 'Inbox' AND  COALESCE(privacy,'0') <= " + CurrentCTSPreferences.getMaxUserPrivacy(token)+" AND TRANSFER_TO = '"+CurrentESSession.getUserCode()+"' AND  TRANSFER_TO_DEPT  = '" + CurrentESSession.getAttributeString("ctsDepartment", "")+ "'";
		    	if(purpose.length() > 0)
		    	{
		    		filter += "AND TRANSFER_PURPOSE = "+purpose;
		    	}
		    }
		    else
		    {
		    	filter = " TRANSFER_STATUS = 'Inbox' AND  COALESCE(privacy,'0') <= " + CurrentCTSPreferences.getMaxUserPrivacy(token)+" AND TRANSFER_TO IS NULL AND  TRANSFER_TO_DEPT  = '" + CurrentESSession.getAttributeString("ctsDepartment", "")+ "'";
		    }
		    String count = new FolderTransfer().getInboxNodeRecordsCount(filter);
		    
		    
		    processString(count);
		  }
  
  public void cmd_getinboxtaskscountwithpurpose()
    throws Exception
  {
	  String defaultDepartment = CurrentESSession.getAttribute("ctsDepartment").toString();
    String purposeId = getParamS("transferPurposeId", "");
    String filter=" and transfer_dept='"+defaultDepartment+"'";
    String count = new CTSGridRecord().getCountWithPurpose(purposeId, "Inbox", "","");
    processJsonO(new JSONObject().put("VipGetInboxTasksByPurposeIdCountResult", count));
  }
  
  public void cmd_handler()
    throws IOException, JSONException
  {
    String token = CurrentCTSPreferences.getCtsUserId();
    String recordNumber = "1";
    String purposeId = getParamS("purpose", "null");
    String pageSize = "15";
    String method = getParamS("methodName", "");
    String draw = getParamS("draw", "");
    String start = getParamS("start", "");
    String status = getParamS("Status", "");
    String filter = getParamS("search", "");
    String type = getParamS("type", "");
    
    String To = String.valueOf(Integer.parseInt(start) + Integer.parseInt(pageSize));
    JSONObject data = null;
    if (method.equalsIgnoreCase("getinboxtasks")) {
      data = new CTSGridRecord().getInboxTasksWithPaging(token, "null", recordNumber, pageSize, start, To, "Inbox", type, filter);
    } else if (method.equalsIgnoreCase("getinboxtaskswithpurpose")) {
      data = new CTSGridRecord().getInboxTasksWithPaging(token, purposeId, recordNumber, pageSize, start, To, "Inbox", type, filter);
    } else if (method.equalsIgnoreCase("getsenttaskswithoutcategory")) {
      data = new CTSGridRecord().getInboxTasksWithPaging(token, "null", recordNumber, pageSize, start, To, "Sent", type, filter);
    } else if (method.equalsIgnoreCase("getsenttaskswithpurpose")) {
      data = new CTSGridRecord().getInboxTasksWithPaging(token, purposeId, recordNumber, pageSize, start, To, "Sent", type, filter);
    } else if (method.equalsIgnoreCase("completedtasks")) {
      data = new CTSGridRecord().getInboxTasksWithPaging(token, purposeId, recordNumber, pageSize, start, To, "Closed", type, filter);
    }
    data.put("draw", draw);
    processJsonO(data);
  }
  
  public void cmd_gettransferbyid()
    throws Exception
  {
    String token = getParamS("token", "");
    String transferId = getParamS("transferId", "");
    processJsonO(new CTSGridRecord().getTransferById(transferId));
  }
  
  public void cmd_setlanguage()
    throws Exception
  {
    String lang = getParamS("Lang", "EN");
    CurrentESSession.setAttribute("language1", lang);
    CurrentESSession.setAttribute(CurrentCTSPreferences.P_USERLANGUAGE, lang);
    this.params.setUserLang(lang);
    CurrentCTSPreferences.process();
    
    processJsonO(new JSONObject());
  }
  
  public void cmd_getdocumentattachements()
    throws Exception
  {
    String token = getParamS("token", "");
    String documentId = getParamS("documentId", "");
    processJsonO(new JSONObject().put("GetDocumentAttachementsResult", CTSDocumentAttachment.getFolders(documentId)));
  }
  
  public void cmd_addnote()
    throws Exception
  {
    String token = getParamS("token", "");
    String documentId = getParamS("documentId", "");
    String transferId = getParamS("transferId", "");
    String note = getParamS("note", "");
    String isPrivate = getParamS("isPrivate", "");
    String delegatedUserGctId = getParamS("delegatedUserGctId", "");
    new CTSNotes().addNote(token, documentId, transferId, note, isPrivate, delegatedUserGctId);
  }
  
  public void cmd_getnotes()
    throws Exception
  {
    String token = getParamS("token", "");
    String documentId = getParamS("docId", "");
    String folderId = new Transfer(documentId).getFolderID();
    processJsonA(new CTSNotes().getNotes(folderId));
  }
  
  public void cmd_getnote()
    throws Exception
  {
    String token = getParamS("token", "");
    String noteId = getParamS("noteId", "");
    processJsonO(new CTSNotes().getNote(token, noteId));
  }
  
  public void cmd_editnote()
    throws Exception
  {
    String token = getParamS("token", "");
    String noteId = getParamS("noteId", "");
    String noteText = getParamS("noteText", "");
    String isPrivate = getParamS("isPrivate", "");
    new CTSNotes().editnote(token, noteId, noteText, isPrivate);
    processString("true");
  }
  
  public void cmd_deletenote()
    throws Exception
  {
    String noteId = getParamS("noteId", "");
    String token = getParamS("token", "");
    new CTSNotes().delete(noteId);
    processJsonO(new JSONObject());
  }
  
  public void cmd_getoriginalmail()
    throws IOException, JSONException, Exception
  {
    String documentId = getParamS("documentId", "");
    Attachment ATT = new Attachment().getOriginalMailAttByFolderId(documentId);
    ESDocAPI[] docApi = ATT.getAttachedFiles();
    String noExtfileName = docApi[0].getLatestRevision().getDocName().substring(0, docApi[0].getLatestRevision().getDocName().indexOf("."));
    String ExtfileName = docApi[0].getLatestRevision().getDocName().substring(docApi[0].getLatestRevision().getDocName().indexOf(".") + 1, docApi[0].getLatestRevision().getDocName().length());
    String sourceuri = docApi[0].getLatestRevision().getDocURI().toString();
    
    processJsonO(CTSDocumentAttachment.getOriginalMail(documentId));
  }
  
  public void cmd_getdocumentbyid()
    throws Exception
  {
    String data = getParamS("data", "");
    String documentId = getParamS("documentId", "");
    





    JSONObject Job = new JSONObject(new JSONObject().put("GetDocumentByIdResult", CTSBaseDocument.getDocumentById(documentId)));
    
    processJsonO(Job);
  }
  
  public void cmd_getctsreports()
    throws Exception
  {
    String token = getParamS("token", "");
    
    processJsonA(new CTSAction().getReportsList(token));
  }
  
  public void cmd_getpurposes()
    throws Exception
  {
    processJsonA(CTSValues.getAllPurposes());
  }
  
  public void cmd_advancedsearchglobal()
    throws Exception
  {
    String token = getParamS("token", "");
    String delegatedUserGctId = getParamS("delegatedUserGctId", "");
    String where = getParamS("where", "");
    String recordNumber = getParamS("recordNumber", "");
    String pageSize = getParamS("pageSize", "");
    if (delegatedUserGctId.equalsIgnoreCase("0")) {
      processJsonO(new JSONObject().put("AdvancedSearchGlobalResult", new JSONObject().put("data", CTSCDao.getCtsTransfersByWhereCondition(where, token))));
    } else {
      processJsonO(new JSONObject().put("AdvancedSearchGlobalResult", new JSONObject().put("data", CTSCDao.getCtsTransfersByWhereCondition(where, delegatedUserGctId))));
    }
  }
  
  public void cmd_validatemultitransferpossibility()
    throws IOException, JSONException
  {
    processJsonO(new JSONObject().put("ValidateMultiTransferPossibilityResult", ""));
  }
  
  public void cmd_multitransferswithstringdocumentids()
    throws Exception
  {
    String data = getParamS("data", "");
    JSONObject jsonRet = new JSONObject();
    
    jsonRet.put("MultiTransfersWithStringDocumentIdsResult", Transfer.createMultiTransfers(data));
    
    processJsonO(jsonRet);
  }
  
  public void cmd_multitransferswithmovingfillingplan()
    throws Exception
  {
    String data = getParamS("data", "");
    
    JSONObject jsonRet = new JSONObject();
    









    jsonRet.put("MultiTransfersWithMovingFillingPlanResult", Transfer.createMultiTransfers(data));
    processJsonO(jsonRet);
  }
  
  public void cmd_recalltransfer()
    throws Exception
  {
    TransferHistory transferHistory = new TransferHistory();
    Attachment attachment = new Attachment();
    Transfer transfer = new Transfer();
    String parentTransfer = null;
    String transferStatus = null;
    String folderId = null;
    String transferId = null;
    String token = null;
    try
    {
      token = getParamS("token", "");
      folderId = getParamS("documentId", "");
      transferId = getParamS("transferId", "");
      parentTransfer = transfer.getParentTransfer(transferId);
      boolean size = transfer.checkControleRecall(parentTransfer).booleanValue();
      if (!size)
      {
        transferStatus = transferHistory.getFirstParentTransferStatus(parentTransfer);
        List<Transfer> transf = transfer.getTransferChild(parentTransfer);
        if (transf.size() <= 1)
        {
          transfer.updateStatus(parentTransfer, transferStatus);
          transferHistory.deleteParentTranferHistory(parentTransfer);
          for (int i = 0; i < transf.size(); i++)
          {
            Transfer tr = (Transfer)transf.get(i);
            List<Attachment> attRec = attachment.getAttachementRecByTransfer(folderId, tr.getID());
            for (int j = 0; j < attRec.size(); j++)
            {
              Attachment a = new Attachment();
              a = (Attachment)attRec.get(j);
              a.deleteAttachedFiles();
              a.delete();
            }
            transferHistory.deleteParentTranferHistory(tr.getID());
            tr.delete();
          }
        }
        else
        {
          transfer = new Transfer(transferId);
          List<Attachment> attRec = attachment.getAttachementRecByTransfer(folderId, transfer.getID());
          for (int j = 0; j < attRec.size(); j++)
          {
            Attachment a = new Attachment();
            a = (Attachment)attRec.get(j);
            a.deleteAttachedFiles();
            a.delete();
          }
          transferHistory.deleteParentTranferHistory(transfer.getID());
          transfer.delete();
        }
        processString("true");
      }
      else
      {
        processString("false");
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public void cmd_prepareforsignature()
    throws Exception
  {
    String documentId = getParamS("documentId", "");
    String generateMultiple = getParamS("generateMultiple", "");
    Attachment originalMail = new Attachment().getOriginalMailAttByFolderId(documentId);
    originalMail.prepareToSignature(documentId, generateMultiple);
    CTSUtilities.auditTrail(new Folder(documentId), null, "PREPAREFORSIGN");
    processJsonO(new JSONObject());
  }
  
  public void cmd_lockunlocktransfer()
    throws Exception
  {
    try
    {
      String token = getParamS("token", "");
      String transferId = getParamS("transferId", "");
      String lockTransfer = getParamS("lockTransfer", "");
      String delegatedUserGctId = getParamS("delegatedUserGctId", "");
      
      Transfer transfer = new Transfer(transferId);
      LockManager.get().lockCorrespondence(transfer, delegatedUserGctId);
      processString("true");
    }
    catch (Exception e)
    {
      processString(e.getMessage());
    }
  }
  
  protected Element buildDefaultRootElement()
  {
    return new Element("CTSVIP");
  }
  
  protected String getFMRoot()
  {
    return "CTSDOM";
  }
  
  public void cmd_getctsdepartments()
    throws Exception
  {
    String token = CoreDao.getUserByUserCode(
      CurrentESSession.getUserCode()).getDkey().toString();
    Preference pre = new Preference();
    String defaultDepartment = pre.getDefaultDepartment(CurrentCTSPreferences.getCtsUser());
    JSONObject ret = new JSONObject();
    ret.put("defaultDepartment", defaultDepartment);
    ret.put("userDepartments", CTSTransferEntity.getAllRolesByUserId(token));
    processJsonO(ret);
  }
  
  public void cmd_saveuserdepartment()
    throws Exception
  {
    String selectedDepartment = getParamS("department", "");
    JSONObject data = new JSONObject();
    JSONObject jsonRet = new JSONObject();
    String defaultDepartment = CurrentESSession.getAttribute("ctsDepartment").toString();
    String currentUser = CurrentESSession.getAttribute("ctsUserId").toString();
    
    data.put("token", currentUser);
    data.put("defaultDepartment", selectedDepartment);
    
    jsonRet.put("UserInfo", CTSUtilities.saveDepartment(data.toString()));
    
    jsonRet.put("UserInfo", "");
    processJsonO(jsonRet);
  }
}
