package es.cls.ctsvip.objects.model;

import java.io.StringReader;
import java.sql.ResultSet;
import java.util.Calendar;
import java.util.List;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.input.SAXBuilder;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.XML;

import es.cls.core.HashtableParams;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.CTSGetRecords;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.FolderLock;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.FollowUp;
import es.cls.ctsc.objects.FollowUpUsersView;
import es.cls.ctsc.objects.RoleOrg;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.TransferPurpose;
import es.cls.ctsc.objects.lock.LockManager;
import es.cls.ctsc.objects.model.CTSBaseDocument;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.objects.model.CTSValues;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.ctsc.service.CTSCService;
import es.cls.data.core.CoreDao;
import es.cls.ras.Annotation;
import es.cls.ras.URIAnnotations;

public class CTSGridRecord
{
  String ActionDate;
  String ClosureDate;
  String IsLocked;
  String IsRead;
  String IsTransferClosed;
  String ParentTransferDate;
  String ParentTransferId;
  String ReadDate;
  String TransferDate;
  String TransferTime;
  String TransferDescription;
  String TransferDueDate;
  String TransferId;
  String TransferReceivedByUser;
  String TransferStatusId;
  String TransferredToContact;
  String TransferType;
  
  public CTSGridRecord() {}
  
  public CTSGridRecord(FolderTransfer folderTransfer)
  {
    String transferTo = "";
    try
    {
      String transferId = folderTransfer.getAttribute("TRANSFER_ID").toString();
      Transfer transfer = new Transfer(transferId);
      ObjectList<FolderLock> locks1 = LockManager.get().getTransferLocks(new Transfer(transferId), false);
      this.ActionDate = null;
      this.ClosureDate = null;
      this.IsLocked = (locks1.size() > 0 ? "true" : "false");
      this.IsRead = (folderTransfer.getAttribute("IS_NEW").toString().equalsIgnoreCase("0") ? "true" : "false");
      this.IsTransferClosed = (folderTransfer.getAttribute("TRANSFER_STATUS").toString().equalsIgnoreCase("Closed") ? "true" : "false");
      this.ParentTransferDate = null;
      this.ParentTransferId = transfer.getParentID().toString();
      this.ReadDate = null;
      this.TransferDate = CTSUtilities.convertDateFormat(folderTransfer.getAttribute("TRANSFER_DATE").toString());
      
      this.TransferTime = folderTransfer.getStringAttribute("TRANSFER_TIME", "");
      this.TransferDescription = folderTransfer.getAttribute("TRANSFER_SUBJECT").toString();
      this.TransferDueDate = CTSUtilities.convertDateFormat(folderTransfer.getAttribute("DUEDATE").toString());
      this.TransferId = transferId;
      this.TransferStatusId = folderTransfer.getAttribute("TRANSFER_STATUS").toString();
      transferTo = folderTransfer.getAttribute("TRANSFER_TO").toString();
      transferTo = (transferTo.isEmpty()) || (transferTo == null) ? "false" : "true";
      this.TransferredToContact = transferTo;
      this.TransferType = folderTransfer.getAttribute("TRANSFER_TYPE").toString();
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public CTSGridRecord(FolderTransfer folderTransfer, String statusId)
  {
    String transferTo = "";
    try
    {
      String transferId = folderTransfer.getAttribute("TRANSFER_ID").toString();
      Transfer transfer = new Transfer(transferId);
      ObjectList<FolderLock> locks1 = LockManager.get().getTransferLocks(new Transfer(transferId), false);
      this.ActionDate = null;
      this.ClosureDate = null;
      this.IsLocked = (locks1.size() > 0 ? "true" : "false");
      this.IsRead = (folderTransfer.getAttribute("IS_NEW").toString().equalsIgnoreCase("0") ? "true" : "false");
      this.IsTransferClosed = (folderTransfer.getAttribute("TRANSFER_STATUS").toString().equalsIgnoreCase("Closed") ? "true" : "false");
      this.ParentTransferDate = null;
      this.ParentTransferId = transfer.getParentID().toString();
      this.ReadDate = null;
      this.TransferDate = CTSUtilities.convertDateFormat(folderTransfer.getAttribute("TRANSFER_DATE").toString());
      this.TransferDescription = folderTransfer.getAttribute("TRANSFER_SUBJECT").toString();
      this.TransferDueDate = CTSUtilities.convertDateFormat(folderTransfer.getAttribute("DUEDATE").toString());
      this.TransferId = transferId;
      this.TransferStatusId = (statusId.equalsIgnoreCase("Sent") ? statusId : folderTransfer.getAttribute("TRANSFER_STATUS").toString());
      transferTo = folderTransfer.getAttribute("TRANSFER_TO").toString();
      transferTo = (transferTo.isEmpty()) || (transferTo == null) ? "false" : "true";
      this.TransferredToContact = transferTo;
      this.TransferType = folderTransfer.getAttribute("TRANSFER_TYPE").toString();
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public CTSGridRecord(String transferId)
  {
    String transferTo = "";
    try
    {
      Transfer transfer = new Transfer(transferId);
      
      FolderTransfer folderTransfer = new FolderTransfer().getFolderTransferFromTrans(transferId);
      ObjectList<FolderLock> locks1 = LockManager.get().getTransferLocks(new Transfer(transferId), false);
      this.ActionDate = null;
      this.ClosureDate = null;
      this.IsLocked = (locks1.size() > 0 ? "true" : "false");
      this.IsRead = (folderTransfer.getAttribute("IS_NEW").toString().equalsIgnoreCase("0") ? "true" : "false");
      this.IsTransferClosed = (folderTransfer.getAttribute("TRANSFER_STATUS").toString().equalsIgnoreCase("Closed") ? "true" : "false");
      this.ParentTransferDate = null;
      this.ParentTransferId = transfer.getParentID().toString();
      this.ReadDate = null;
      this.TransferDate = CTSUtilities.convertDateFormat(folderTransfer.getAttribute("TRANSFER_DATE").toString());
      this.TransferDescription = folderTransfer.getAttribute("TRANSFER_SUBJECT").toString();
      this.TransferDueDate = CTSUtilities.convertDateFormat(folderTransfer.getAttribute("DUEDATE").toString());
      this.TransferId = transferId;
      this.TransferStatusId = folderTransfer.getAttribute("TRANSFER_STATUS").toString();
      transferTo = folderTransfer.getAttribute("TRANSFER_TO").toString();
      transferTo = (transferTo.isEmpty()) || (transferTo == null) ? "false" : "true";
      this.TransferredToContact = transferTo;
      this.TransferType = folderTransfer.getAttribute("TRANSFER_TYPE").toString();
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public JSONObject getChildGridRecord(FolderTransfer folderTransfer, JSONObject jsonObject)
    throws Exception
  {
    String purposeId = "";
    String transferFrom = "";
    String transferToDep = "";
    String transferFromDep = "";
    String transferRecipientAR = "";
    String transferRecipientEN = "";
    String transferTo = "";
    String delegateName = "";
    String transferId = "";
    String LockedByUserCode = "";
    JSONObject objPurpose = null;
    JSONObject objTransferRec = null;
    JSONObject jsonObjectBase = null;
    JSONObject objTransferTo = null;
    String delegateFor = "";
    try
    {
      delegateFor = folderTransfer.getStringAttribute("DELEGATE_FOR", "");
      if ((!delegateFor.equalsIgnoreCase("")) && (!delegateFor.equalsIgnoreCase("undefined"))) {
        delegateName = delegateFor;
      }
      purposeId = folderTransfer.getStringAttribute("TRANSFER_PURPOSE", "");
      transferFrom = folderTransfer.getStringAttribute("TRANSFER_FROM", "");
      transferTo = folderTransfer.getStringAttribute("TRANSFER_TO", "");
      transferId = folderTransfer.getStringAttribute("TRANSFER_ID", "");
      ObjectList<FolderLock> locks = LockManager.get().getTransferLocks(new Transfer(transferId), false);
      LockedByUserCode = locks.size() > 0 ? ((FolderLock)locks.get(0)).getStringAttribute("USER_CODE", "") : "";
      
      transferToDep = folderTransfer.getStringAttribute("TRANSFER_TO_DEPT", "");
      transferFromDep = folderTransfer.getStringAttribute("TRANSFER_FROM_DEPT", "");
      transferRecipientAR = folderTransfer.getStringAttribute("TRANSFER_RECIPIENT_AR", "");
      transferRecipientEN = folderTransfer.getStringAttribute("TRANSFER_RECIPIENT_EN", "");
      
      jsonObjectBase = CTSUtilities.getJsonObjectData(new CTSBaseDocument(folderTransfer));
      jsonObject.put("BaseDocument", CTSBaseDocument.getChildBaseDocument(folderTransfer, jsonObjectBase));
      try
      {
        objTransferRec = (transferToDep != null) && (!transferToDep.isEmpty()) ? CTSUtilities.getJsonObjectData(new CTSTransferEntity(transferToDep, "role")) : 
          CTSUtilities.getJsonObjectData(new CTSTransferEntity());
      }
      catch (Exception e)
      {
        objTransferRec = (transferToDep != null) && (!transferToDep.isEmpty()) ? CTSUtilities.getJsonObjectData(new CTSTransferEntity(transferToDep, "externalOrg")) : 
          CTSUtilities.getJsonObjectData(new CTSTransferEntity());
      }
      jsonObject.put("TransferReceivedByStructure", objTransferRec);
      jsonObject.put("TransferSentByStructure", CTSUtilities.getJsonObjectData(new CTSTransferEntity(transferFromDep, "role")));
      try
      {
        if (!LockedByUserCode.isEmpty()) {
          objTransferTo = !LockedByUserCode.isEmpty() ? CTSUtilities.getJsonObjectData(new CTSTransferEntity(LockedByUserCode, "user")) : 
            CTSUtilities.getJsonObjectData(new CTSTransferEntity());
        } else {
          objTransferTo = !transferTo.isEmpty() ? CTSUtilities.getJsonObjectData(new CTSTransferEntity(transferTo, "user")) : 
            CTSUtilities.getJsonObjectData(new CTSTransferEntity());
        }
      }
      catch (Exception e)
      {
        objTransferTo = !transferTo.isEmpty() ? CTSUtilities.getJsonObjectData(new CTSTransferEntity(transferTo, "externalUser")) : 
          CTSUtilities.getJsonObjectData(new CTSTransferEntity());
      }
      jsonObject.put("TransferReceivedByUser", objTransferTo);
      jsonObject.put("TransferRecipientAR", transferRecipientAR);
      jsonObject.put("TransferRecipientEN", transferRecipientEN);
      objPurpose = (purposeId != null) && (!purposeId.isEmpty()) ? CTSUtilities.getJsonObjectData(new CTSValues(new TransferPurpose(purposeId))) : 
        CTSUtilities.getJsonObjectData(new CTSValues());
      jsonObject.put("Purpose", objPurpose);
      jsonObject.put("TransferNote", folderTransfer.getStringAttribute("TRANSFER_NOTE", ""));
      jsonObject.put("TransferDescription", folderTransfer.getStringAttribute("TRANSFER_SUBJECT", ""));
      if ((!delegateFor.equalsIgnoreCase("")) && (!delegateFor.equalsIgnoreCase("undefined")))
      {
        jsonObject.put("TransferSentByUser", CTSUtilities.getJsonObjectData(new CTSTransferEntity(delegateName, "user")));
        jsonObject.put("TransferDelegateFrom", CTSUtilities.getJsonObjectData(new CTSTransferEntity(transferFrom, "user")));
      }
      else
      {
        jsonObject.put("TransferSentByUser", CTSUtilities.getJsonObjectData(new CTSTransferEntity(transferFrom, "user")));
      }
    }
    catch (JSONException e)
    {
      e.printStackTrace();
    }
    return jsonObject;
  }
  
  public JSONObject getChildGridRecord(String transferId, JSONObject jsonObject)
    throws Exception
  {
    String purposeId = "";
    String transferFrom = "";
    String transferToDep = "";
    String transferFromDep = "";
    String transferTo = "";
    
    String LockedByUserCode = "";
    JSONObject objPurpose = null;
    JSONObject objTransferRec = null;
    JSONObject jsonObjectBase = null;
    JSONObject objTransferTo = null;
    FolderTransfer folderTransfer = new FolderTransfer().getFolderTransferFromTrans(transferId);
    try
    {
      purposeId = folderTransfer.getStringAttribute("TRANSFER_PURPOSE", "");
      transferFrom = folderTransfer.getStringAttribute("TRANSFER_FROM", "");
      transferTo = folderTransfer.getStringAttribute("TRANSFER_TO", "");
      ObjectList<FolderLock> locks = LockManager.get().getTransferLocks(new Transfer(transferId), false);
      LockedByUserCode = locks.size() > 0 ? ((FolderLock)locks.get(0)).getStringAttribute("USER_CODE", "") : "";
      
      transferToDep = folderTransfer.getStringAttribute("TRANSFER_TO_DEPT", "");
      transferFromDep = folderTransfer.getStringAttribute("TRANSFER_FROM_DEPT", "");
      
      jsonObjectBase = CTSUtilities.getJsonObjectData(new CTSBaseDocument(folderTransfer));
      jsonObject.put("BaseDocument", CTSBaseDocument.getChildBaseDocument(folderTransfer, jsonObjectBase));
      objTransferRec = (transferToDep != null) && (!transferToDep.isEmpty()) ? CTSUtilities.getJsonObjectData(new CTSTransferEntity(transferToDep, "role")) : 
        CTSUtilities.getJsonObjectData(new CTSTransferEntity());
      jsonObject.put("TransferReceivedByStructure", objTransferRec);
      jsonObject.put("TransferSentByStructure", CTSUtilities.getJsonObjectData(new CTSTransferEntity(transferFromDep, "role")));
      objTransferTo = !LockedByUserCode.isEmpty() ? CTSUtilities.getJsonObjectData(new CTSTransferEntity(LockedByUserCode, "user")) : 
        CTSUtilities.getJsonObjectData(new CTSTransferEntity());
      jsonObject.put("TransferReceivedByUser", objTransferTo);
      jsonObject.put("TransferSentByUser", CTSUtilities.getJsonObjectData(new CTSTransferEntity(transferFrom, "user")));
      objPurpose = (purposeId != null) && (!purposeId.isEmpty()) ? CTSUtilities.getJsonObjectData(new CTSValues(new TransferPurpose(purposeId))) : 
        CTSUtilities.getJsonObjectData(new CTSValues());
      jsonObject.put("Purpose", objPurpose);
    }
    catch (JSONException e)
    {
      e.printStackTrace();
    }
    return jsonObject;
  }
  
  protected List<Element> getXMLElements(String strXML, String rootElt)
    throws Exception
  {
    SAXBuilder builder = new SAXBuilder();
    Document doc = builder.build(new StringReader(strXML));
    Element rootElement = doc.getRootElement();
    List<Element> fld = rootElement.getChildren(rootElt);
    return fld;
  }
  
  public JSONArray getInboxNode(String token, String nodeId, String recordNumber, String pageSize)
  {
    HashtableParams ht = null;
    CTSCService service = null;
    JSONArray jsonRet = null;
    String id = "";
    String parentName = "";
    String nodeName = "";
    String filter = "";
    try
    {
      jsonRet = new JSONArray();
      ht = new HashtableParams();
      

      token = CoreDao.getUserByDkey(Long.valueOf(token)).getUsercode();
      
      service = (CTSCService)clsStaticData.getService("cts");
      List<Element> eltTree = getXMLElements(ESATools.jdomToXmlString(service.getTreeStructure(ht, token), true), "NODE");
      for (int i = 0; i < eltTree.size(); i++)
      {
        List<Element> children = ((Element)eltTree.get(i)).getChildren();
        for (int j = 0; j < children.size(); j++)
        {
          id = ((Element)children.get(j)).getAttribute("nodeId").getValue();
          if (id.equals(nodeId))
          {
            Element childG = (Element)children.get(j);
            parentName = childG.getParentElement().getAttribute("name").getValue();
            nodeName = childG.getAttribute("name").getValue();
            
            filter = getFilter(token, parentName, nodeName, nodeId);
            jsonRet = getInboxNodeRecords(new FolderTransfer().getInboxNodeRecords(filter));
          }
        }
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return jsonRet;
  }
  
  public JSONArray getInboxTasks(String token, String purposeId, String recordNumber, String pageSize, String status)
  {
    HashtableParams ht = null;
    CTSCService service = null;
    JSONArray jsonRet = null;
    String id = "";
    String parentName = "";
    String nodeName = "";
    String filter = "";
    try
    {
      jsonRet = new JSONArray();
      ht = new HashtableParams();
      

      token = CoreDao.getUserByDkey(Long.valueOf(token)).getUsercode();
      
      service = (CTSCService)clsStaticData.getService("cts");
      List<Element> eltTree = getXMLElements(ESATools.jdomToXmlString(service.getTreeStructure(ht, token), true), "NODE");
      for (int i = 0; i < eltTree.size(); i++)
      {
        List<Element> children = ((Element)eltTree.get(i)).getChildren();
        for (int j = 0; j < children.size(); j++)
        {
          nodeName = ((Element)children.get(j)).getAttribute("name").getValue();
          if (nodeName.equalsIgnoreCase(status))
          {
            Element childG = (Element)children.get(j);
            parentName = childG.getParentElement().getAttribute("name").getValue();
            filter = getFilterByPurpose(token, purposeId, nodeName);
            jsonRet = getInboxNodeRecords(new FolderTransfer().getInboxNodeRecords(filter));
          }
        }
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return jsonRet;
  }
  
  public JSONObject getInboxTasksWithPaging(String token, String purposeId, String recordNumber, String pageSize, String From, String To, String status, String type)
  {
	  return getInboxTasksWithPaging(token, purposeId, recordNumber, pageSize,From, To, status, type, null);
  }
  
  public JSONObject getInboxTasksWithPaging(String token, String purposeId, String recordNumber, String pageSize, String From, String To, String status, String type, String additionalFilter)
  {
    HashtableParams ht = null;
    CTSCService service = null;
    JSONArray jsonRet = null;
    String id = "";
    String parentName = "";
    String nodeName = "";
    String filter = " ";
    
    Integer fromInt = Integer.parseInt(From)+1;

    JSONObject Jobj = new JSONObject();
    try
    {
      jsonRet = new JSONArray();
      ht = new HashtableParams();
      try
      {
        token = CoreDao.getUserByDkey(Long.valueOf(token)).getUsercode();
      }
      catch (NumberFormatException localNumberFormatException) {}
      service = new CTSCService();
      List<Element> eltTree = getXMLElements(ESATools.jdomToXmlString(service.getTreeStructure(ht, token), true), "NODE");
      if (status.equalsIgnoreCase("Closed"))
      {
        if (purposeId.equalsIgnoreCase("0")) {
          purposeId = "null";
        }
        filter = getFilterByPurpose(CurrentESSession.getUserCode(), purposeId, "Closed");
        filter = filter + " and type like ('%" + type + "%') ";
        if(additionalFilter != null)
        {
        	filter += additionalFilter;
        }
        String count = new FolderTransfer().getInboxNodeRecordsCount(filter);
        jsonRet = getInboxNodeRecords(new FolderTransfer().getInboxNodeRecordsWithPaging(filter, From, To));
        Jobj.put("data", jsonRet);
        Jobj.put("recordsFiltered", count);
        Jobj.put("recordsTotal", count);
        return Jobj;
      }
      for (int i = 0; i < eltTree.size(); i++)
      {
        List<Element> children = ((Element)eltTree.get(i)).getChildren();
        for (int j = 0; j < children.size(); j++)
        {
          nodeName = ((Element)children.get(j)).getAttribute("name").getValue();
          if (nodeName.equalsIgnoreCase(status))
          {
            Element childG = (Element)children.get(j);
            parentName = childG.getParentElement().getAttribute("name").getValue();
            


            childG = (Element)children.get(j);
            if (parentName.equals(type))
            {
              filter = childG.getAttributeValue("filter");
              if(additionalFilter != null)
              {
              		filter += additionalFilter;
              }
              String count = new FolderTransfer().getInboxNodeRecordsCount(filter);
              jsonRet = getInboxNodeRecords(new FolderTransfer().getInboxNodeRecordsWithPaging(filter, fromInt+"", To));
              Jobj.put("data", jsonRet);
              Jobj.put("recordsFiltered", count);
              Jobj.put("recordsTotal", count);
              return Jobj;
            }
          }
        }
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return Jobj;
  }
  
//  public String getCountWithPurpose(String purposeId, String status, String type)
//  {
//    HashtableParams ht = null;
//    CTSCService service = null;
//    String parentName = "";
//    String nodeName = "";
//    String filter = "";
//    try
//    {
//      ht = new HashtableParams();
//      service = new CTSCService();
//      List<Element> eltTree = getXMLElements(ESATools.jdomToXmlString(service.getTreeStructure(ht, CurrentESSession.getUserCode()), true), "NODE");
//      for (int i = 0; i < eltTree.size(); i++)
//      {
//        List<Element> children = ((Element)eltTree.get(i)).getChildren();
//        for (int j = 0; j < children.size(); j++)
//        {
//          nodeName = ((Element)children.get(j)).getAttribute("name").getValue();
//          if (nodeName.equalsIgnoreCase(status))
//          {
//            Element childG = (Element)children.get(j);
//            parentName = childG.getParentElement().getAttribute("name").getValue();
//            if (parentName.equals(type))
//            {
//              filter = childG.getAttributeValue("filter");
//              return new FolderTransfer().getInboxNodeRecordsCount(filter);
//            }
//          }
//        }
//      }
//    }
//    catch (Exception e)
//    {
//      e.printStackTrace();
//    }
//    return "0";
//  }
  public String getCountWithPurpose(String purposeId,String status, String type,String filterParam)
	{
		HashtableParams ht    = null;
		CTSCService service   = null;
		String parentName	  = "";	
		String nodeName	 	  = "";	
		String filter	 	  = "";	
		List<Element> eltTree;
		List<Element> children;
		Element childG;
		String token;
		try {
			ht	= new HashtableParams();
			service = new CTSCService();//service = (CTSCService) clsStaticData.getService(serviceList.STR_CTSC);
			eltTree = getXMLElements(ESATools.jdomToXmlString(service.getTreeStructure(ht, CurrentESSession.getUserCode()), true),"NODE");
			for (int i = 0; i < eltTree.size(); i++)
			{
				children = eltTree.get(i).getChildren();
				for (int j = 0; j < children.size(); j++)
				{
					nodeName = children.get(j).getAttribute("name").getValue();
					if(nodeName.equalsIgnoreCase(status))
					{	
						childG = children.get(j);
						parentName = childG.getParentElement().getAttribute("name").getValue();
						filter  = getFilterByPurpose(CurrentESSession.getUserCode(),purposeId,nodeName);
						if(type.equals("All")){
							filter += " and type in ('Internal','Outgoing','Incoming','All') ";
						}
//						else if(type.equals("MyDocuments")){
//							filter += " and transfer_to is not null  ";
//						}
						if(filterParam != null)
						{
							if(!filterParam.equals("")) filter += filterParam;
						}
						String count = new FolderTransfer().getInboxNodeRecordsCount(filter);
						return count;
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		
		return "0";
	}
  private JSONArray getInboxNodeRecords(List<FolderTransfer> objFolderTransfer)
  {
    JSONObject objGridRecord = null;
    JSONArray objRet = null;
    try
    {
      objRet = new JSONArray();
      for (int i = 0; i < objFolderTransfer.size(); i++)
      {
        FolderTransfer folderTrans = (FolderTransfer)objFolderTransfer.get(i);
        objGridRecord = CTSUtilities.getJsonObjectData(new CTSGridRecord(folderTrans));
        objRet.put(getChildGridRecord(folderTrans, objGridRecord));
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return objRet;
  }
  
  public JSONObject getTransferById(String transferId)
  {
    JSONObject objRet = null;
    try
    {
      FolderTransfer folderTrans = new FolderTransfer().getFolderTransferFromTrans(transferId);
      objRet = CTSUtilities.getJsonObjectData(new CTSGridRecord(folderTrans));
      getChildGridRecord(folderTrans, objRet);
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return objRet;
  }
  
  public JSONObject getExtraCorrespondenceData(String folderId)
  {
    JSONObject jsonRes = new JSONObject();
    
    ResultSet rs = null;
    DBUtil db = null;
    CTSCService ctscService = null;
    try
    {
      String fileSize = "0";
      String fileExt = "---";
      String res = null;
      ctscService = (CTSCService)clsStaticData.getService("cts");
      
      db = new DBUtil(ctscService.getDBName());
      String sqlQuery = "SELECT count(*) cnt FROM CTS_ATTACHMENT WHERE FOLDER_ID = '" + folderId + "'";
      rs = db.execQuery(sqlQuery);
      while (rs.next()) {
        res = rs.getString("cnt");
      }
      db.close();
      rs.close();
      Attachment Att = new Attachment().getOriginalMailAttByFolderId(folderId);
      if (Att.exists())
      {
        db = new DBUtil(clsStaticData.dPortalDBName);
        sqlQuery = "SELECT DOCNAME, FILESIZE FROM CSDOCS WHERE DKEY = '" + Att.getAttachedFiles()[0].getId() + "'";
        rs = db.execQuery(sqlQuery);
        while (rs.next())
        {
          fileSize = rs.getString("FILESIZE");
          fileExt = FilenameUtils.getExtension(rs.getString("DOCNAME"));
        }
        
      }
      Annotation[] annotations = URIAnnotations.getListFromRecord(ctscService.getDBName(), "CSFOLDER", folderId);
      jsonRes.put("numberOfAttachments", res);
      jsonRes.put("numberOfNotes", annotations.length);
      jsonRes.put("fileSize", fileSize);
      jsonRes.put("fileExt", fileExt);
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
    return jsonRes;
  }
  
  public static String getFilter(String userId, String parentName, String nodeName)
    throws ESException
  {
    String token = "";
    try
    {
      token = CoreDao.getUserByDkey(Long.valueOf(userId)).getUsercode();
    }
    catch (Exception e)
    {
      token = userId;
    }
    String filter = "";
    String dbType = CurrentESSession.getAttributeString("cts_db_type", "Oracle");
    if ((!parentName.equalsIgnoreCase("all")) && (!parentName.equalsIgnoreCase("Follow Up"))) {
      filter = filter + "TYPE = '" + parentName + "' and ";
    }
    try
    {
    	switch(nodeName)
		{
		case "Created":
			filter +=FolderTransfer.Table.TRANSFER_STATUS+" = '"+nodeName+"'"
					+ " and "+FolderTransfer.Table.TRANSFER_FROM_DEPT+" = '"+CurrentCTSPreferences.getUserDepartement()+"' "
					+ " and "+FolderTransfer.Table.TRANSFER_FROM+" = '"+token+"'";
			break;
		case "Inbox":
			filter +=FolderTransfer.Table.TRANSFER_STATUS+" = '"+nodeName+"'"
					+ " and COALESCE(privacy,'0') <= '"+CurrentCTSPreferences.getMaxUserPrivacy(token)+"') "
					+ " or ("+CurrentCTSPreferences.getUserDefaultDepartmentPrivacy(token,null)+")) ";
			break;
		case "Sent":
			filter += FolderTransfer.Table.TRANSFER_FROM_DEPT+" in ('"+CurrentCTSPreferences.getUserDepartement()+"')"
				      + " and ("+FolderTransfer.Table.TRANSFER_TO+" not in ('"+token+"')"
				      + " or "+FolderTransfer.Table.TRANSFER_TO+" is null) "
				      + " and "+FolderTransfer.Table.TRANSFER_STATUS+" not in ('Deactivated')";
				    break;
		case "Closed":
			filter +=FolderTransfer.Table.TRANSFER_STATUS+" = '"+nodeName+"'"
					+"and "+FolderTransfer.Table.CLOSEDBY_ID+"= '"+userId+"'"
					+ " and ("+CurrentCTSPreferences.getUserDepartmentPrivacy(token,null)+")";
			break;
		//JMS -- Adding Follow Up menus
		case "In Process":
			if(dbType.equalsIgnoreCase("sqlserver"))
			{
				filter +=FollowUp.Table.FU_STATUSID+" = '"+token+"'"
						+"and "+FollowUp.Table.FU_CREATORID+"= '"+userId+"'"
						+"and "+FollowUp.Table.FU_ENDDATE+" >(GETDATE())";
			}
			else
			{
				filter +=FollowUp.Table.FU_STATUSID+" = '"+token+"'"
						+"and "+FollowUp.Table.FU_CREATORID+"= '"+userId+"'"
						+"and "+FollowUp.Table.FU_ENDDATE+" >(SYSDATE)";
			}
			
			break;
		//JMS -- Adding Follow Up menus
		case "Delayed":
			if(dbType.equalsIgnoreCase("sqlserver"))
			{
				filter +=FollowUp.Table.FU_STATUSID+" = '"+56+"'"
						+"and "+FollowUp.Table.FU_CREATORID+"= '"+userId+"'"
						+"and "+FollowUp.Table.FU_ENDDATE+" < (GETDATE())";
			}
			else
			{
				filter +=FollowUp.Table.FU_STATUSID+" = '"+56+"'"
						+"and "+FollowUp.Table.FU_CREATORID+"= '"+userId+"'"
						+"and "+FollowUp.Table.FU_ENDDATE+" < (SYSDATE)";
			}
			
			break;
		//JMS -- Adding Follow Up menus
		case "Completed":
			filter +=FollowUp.Table.FU_STATUSID+" = '"+token+"'"
					+"and "+FollowUp.Table.FU_CREATORID+"= '"+userId+"'";
			break;
		//JMS -- Adding Follow Up menus
		case "Postponed":
			filter +=FollowUp.Table.FU_STATUSID+" = '"+token+"'"
					+"and "+FollowUp.Table.FU_CREATORID+"= '"+userId+"'";
			break;
		}
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return filter;
  }
  
  public static String getFilter(String userId, String parentName, String nodeName, String nodeId)
    throws ESException
  {
    String token = "";
    CTSCService ctscService = null;
    try
    {
      token = CoreDao.getUserByDkey(Long.valueOf(userId)).getUsercode();
    }
    catch (Exception e)
    {
      token = userId;
    }
    String filter = "";
    String dbType = CurrentESSession.getAttributeString("cts_db_type", "Oracle");
    if ((!parentName.equalsIgnoreCase("all")) && (!parentName.equalsIgnoreCase("Follow Up"))) {
      filter = filter + "TYPE = '" + parentName + "' and ";
    }
    try
    {
    	
    	ctscService = (CTSCService) clsStaticData.getService("ctsc");
    	String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

    	switch(nodeName)
		{
		case "Created":
			filter +=FolderTransfer.Table.TRANSFER_STATUS+" = '"+nodeName+"'"
					+ " and "+FolderTransfer.Table.TRANSFER_FROM_DEPT+" = '"+CurrentCTSPreferences.getUserDepartement()+"' "
					+ " and "+FolderTransfer.Table.TRANSFER_FROM+" = '"+token+"'";
			break;
		case "Inbox":
			filter +=FolderTransfer.Table.TRANSFER_STATUS+" = '"+nodeName+"'"
					+ " and (("+FolderTransfer.Table.TRANSFER_TO+" = '"+token+"' "
					+ " and COALESCE(privacy,'0') <= '"+CurrentCTSPreferences.getMaxUserPrivacy(token)+"') "
					+ " or ("+CurrentCTSPreferences.getUserDefaultDepartmentPrivacy(token,null)+")) ";
			break;
		case "Sent":
		{
			/*if(parentName.equalsIgnoreCase("Incoming") || parentName.equalsIgnoreCase("Outgoing"))
			{*/
				filter +=/*FolderTransfer.Table.TRANSFER_FROM+" = '"+token+"'"
						+ " and "+*/FolderTransfer.Table.TRANSFER_FROM_DEPT+" in ('"+CurrentCTSPreferences.getUserDepartement()+"')"
						+ " and ("+FolderTransfer.Table.TRANSFER_TO+" is null or " + FolderTransfer.Table.TRANSFER_TO +" <> '"+token+"')"
						//+ " and "+FolderTransfer.Table.TRANSFER_FROM+" = '" + token + "' "
						+ " and COALESCE(privacy,'0') <= '"+CurrentCTSPreferences.getMaxUserPrivacy(token)+"'"
						//+ " and "+FolderTransfer.Table.TRANSFER_STATUS+" not in ('Deactivated','Created') and duedate is not null";
				+ " and "+FolderTransfer.Table.TRANSFER_STATUS+" not in ('Deactivated','Created')";
			/*}*/
			/*else
			{
				filter +=FolderTransfer.Table.TRANSFER_FROM+" = '"+token+"'"
						+ " and "+FolderTransfer.Table.TRANSFER_FROM_DEPT+" in ('"+CurrentCTSPreferences.getUserDepartement()+"')"
						+ " and ("+FolderTransfer.Table.TRANSFER_TO+" not in ('"+token+"')"
						+ " or "+FolderTransfer.Table.TRANSFER_TO+" is null) "
						+ " and "+FolderTransfer.Table.TRANSFER_STATUS+" not in ('Deactivated')";
			}*/
			break;
		}
		case "Closed":
			filter +="((( " + FolderTransfer.Table.TRANSFER_STATUS+" = '"+nodeName+"'"
					+"and "+FolderTransfer.Table.CLOSEDBY_ID+" in (select userkey from "+schema+".csuserroles ur join "+schema+".csrole r on ur.rolekey = r.dkey where r.name in ('"+CurrentCTSPreferences.getUserDepartement()+"')))"
					+ " OR (" + FolderTransfer.Table.TRANSFER_STATUS+" = 'Dismissed' and (TRANSFER_TO_DEPT IN ('"+CurrentCTSPreferences.getUserDepartement()+"') OR TRANSFER_TO = '"+token+"' )))"
			+ " and COALESCE(privacy,'0') <= '"+CurrentCTSPreferences.getMaxUserPrivacy(token)+"')";
			break;
		//JMS -- Adding Follow Up menus
		case "In Process":
			
//			java.sql.Date d= new java.sql.Date(dateFormat.parse(Calendar.getInstance().toString()).getTime());
			
		/*	SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
			Calendar cal = Calendar.getInstance();
			String source = dateFormat.format(cal.getTime()).toString();
			java.sql.Date d= new java.sql.Date(dateFormat.parse(source).getTime());*/
			
			if(dbType.equalsIgnoreCase("sqlserver"))
			{
				filter +=FollowUpUsersView.Table.FU_STATUSID+" = '"+nodeId+"'"
						+"and "+FollowUpUsersView.Table.USERID+"= '"+userId+"'"
						+"and FU_ENDDATE > (GETDATE())";
			}
			else
			{
				filter +=FollowUpUsersView.Table.FU_STATUSID+" = '"+nodeId+"'"
						+"and "+FollowUpUsersView.Table.USERID+"= '"+userId+"'"
						+"and FU_ENDDATE > (SYSDATE)";
			}
			break;
		//JMS -- Adding Follow Up menus
		case "Delayed":
			if(dbType.equalsIgnoreCase("sqlserver"))
			{
				filter +=FollowUpUsersView.Table.FU_STATUSID+" = '"+56+"'"
						+"and "+FollowUpUsersView.Table.USERID+"= '"+userId+"'"
						+"and "+FollowUpUsersView.Table.FU_ENDDATE+" < (GETDATE())";
			}
			else
			{
				filter +=FollowUpUsersView.Table.FU_STATUSID+" = '"+56+"'"
						+"and "+FollowUpUsersView.Table.USERID+"= '"+userId+"'"
						+"and "+FollowUpUsersView.Table.FU_ENDDATE+" < (SYSDATE)";
			}
			
			break;
		//JMS -- Adding Follow Up menus
		case "Completed":
			filter +=FollowUpUsersView.Table.FU_STATUSID+" = '"+nodeId+"'"
					+"and "+FollowUpUsersView.Table.USERID+"= '"+userId+"'";
			break;
		//JMS -- Adding Follow Up menus
		case "Postponed":
			filter +=FollowUpUsersView.Table.FU_STATUSID+" = '"+nodeId+"'"
					+"and "+FollowUpUsersView.Table.USERID+"= '"+userId+"'";
			break;
		}
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return filter;
  }
  
  public static String getFilterByPurpose(String token, String purposeId, String nodeName)
  {
    String filter = " ";
    if (!purposeId.equalsIgnoreCase("null")) {
      filter = filter + "TRANSFER_PURPOSE = '" + purposeId + "' and transfer_to = '"+token+"' and";
    }
    try
    {
    	switch(nodeName)
		{
		case "Created":
			filter += " "+FolderTransfer.Table.TRANSFER_STATUS+" = '"+nodeName+"'"
					+ " and "+FolderTransfer.Table.TRANSFER_FROM_DEPT+" = '"+CurrentESSession.getAttributeString("ctsDepartment", "")+"' "
					+ " and "+FolderTransfer.Table.TRANSFER_FROM+" = '"+token+"'";
			break;
		case "Inbox":
			filter += " "+FolderTransfer.Table.TRANSFER_STATUS+" = '"+nodeName+"'"
					+ " and (("+FolderTransfer.Table.TRANSFER_TO+" = '"+token+"' "
					+ " and COALESCE(privacy,'0') <= '"+CurrentCTSPreferences.getMaxUserPrivacy(token)+"') "
					+ " or (TRANSFER_TO_DEPT in('" + CurrentESSession.getAttributeString("ctsDepartment", "")+ "') and COALESCE(privacy,'0') <= " + CurrentCTSPreferences.getMaxUserPrivacy(token)+")) ";
			break;
		case "Sent":
			filter += " "+FolderTransfer.Table.TRANSFER_STATUS+"  not in ('Deactivated','Created')"
					+ " and "+FolderTransfer.Table.TRANSFER_FROM_DEPT+" in ("+CurrentESSession.getAttributeString("ctsDepartment", "")+")"
					+ " and ("+FolderTransfer.Table.TRANSFER_TO+" not in ('"+token+"')"
					+ " or "+FolderTransfer.Table.TRANSFER_TO+" is null) ";
			break;
		case "Closed":
			filter += " "+FolderTransfer.Table.TRANSFER_STATUS+" = '"+nodeName+"'"
					+ " and CLOSEDBY_ID= '"+CurrentCTSPreferences.getCtsUserId()+"' ";
//					+ " and COALESCE(privacy,'0') <= '"+CurrentCTSPreferences.getMaxUserPrivacy(token)+"') "
//					+ " or ("+CurrentCTSPreferences.getUserDepartmentPrivacy(token,null)+")) ";
			break;
		}
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return filter;
  }
  
  public static String getFollowUpFilter(String token, String nodeId)
  {
    String filter = "FU_CREATORID = " + token + " ";
    try
    {
    	switch(nodeId)
		{
		case "56"://TODO sysdate needs to be checked 
			//filter += " AND " + FollowUp.Table.FU_STATUSID + " = " + nodeId + " AND " + FollowUp.Table.FU_ENDDATE + " > SYSDATE ";
			filter += " AND " + FollowUp.Table.FU_STATUSID + " = " + nodeId;
			break;
		case "57"://TODO sysdate needs to be checked 
			nodeId = "56";
			//filter += " AND " + FollowUp.Table.FU_STATUSID + " = " + nodeId + " AND " + FollowUp.Table.FU_ENDDATE + " < SYSDATE ";
			filter += " AND " + FollowUp.Table.FU_STATUSID + " = " + nodeId;
			break;
		case "58":
			filter += " AND " + FollowUp.Table.FU_STATUSID + " = " + nodeId;
			break;
		case "59":
			filter += " AND " + FollowUp.Table.FU_STATUSID + " = " + nodeId;
			break;
		}
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return filter;
  }
  
  public static String getFilterForSearch(String token)
  {
    String filter = " ";
    String user = null;
    try
    {
      user = CoreDao.getUserByDkey(Long.valueOf(token)).getUsercode();
      

      filter = filter + "(  (((TRANSFER_TO = '" + 
        user + "' " + 
        " and COALESCE(privacy,'0') <= '" + CurrentCTSPreferences.getMaxUserPrivacy(user) + "') " + 
        " or (" + CurrentCTSPreferences.getUserDefaultDepartmentPrivacy(user, null) + ")) )" + 
        " OR " + 
        " (" + "TRANSFER_FROM" + " = '" + user + "'" + 
        " and " + "TRANSFER_FROM_DEPT" + " in (" + CurrentCTSPreferences.getUserDepartmentsByUser(token) + ")" + 
        " and (" + "TRANSFER_TO" + " not in ('" + user + "')" + 
        " or " + "TRANSFER_TO" + " is null) ))" + 
        " And " + "TRANSFER_STATUS" + " not in ('Created','Deactivated') ";
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return filter;
  }
  
  public static String getFilterForReportByStructure(String token, String category, String fromDate, String toDate, String user2, String dept)
  {
    String filter = " ";
    String user = null;
    String Categ = "";
    String fromDateString = "";
    String toDateString = "";
    if (!category.equalsIgnoreCase("0")) {
      Categ = category;
    }
    if (!fromDate.equalsIgnoreCase(""))
    {
      if (fromDate.charAt(1) == '/') {
        fromDate = "0" + fromDate;
      }
      if (fromDate.charAt(4) == '/') {
        fromDate = fromDate.substring(0, 3) + "0" + fromDate.substring(3);
      }
      fromDateString = fromDate;
    }
    if (!toDate.equalsIgnoreCase(""))
    {
      if (toDate.charAt(1) == '/') {
        toDate = "0" + toDate;
      }
      if (toDate.charAt(4) == '/') {
        toDate = toDate.substring(0, 3) + "0" + toDate.substring(3);
      }
      toDateString = toDate;
    }
    try
    {
      if ((!user2.equalsIgnoreCase("0")) && (!user2.equalsIgnoreCase(""))) {
        user = user2;
      } else {
        user = CoreDao.getUserByDkey(Long.valueOf(token)).getUsercode();
      }
      filter = 
      






        filter + "SELECT TAB.type, sum(cnt) AS cnt FROM ((select count(1) cnt, type from CTS_FOLDER_TRANSFER where  (( TRANSFER_TO = '" + user + "' " + " and COALESCE(privacy,'0') <= '" + CurrentCTSPreferences.getMaxUserPrivacy(user) + "') " + " or (" + CurrentCTSPreferences.getUserDepartmentPrivacy(user, null) + ")) and type not in ('Follow Up')";
      if (!Categ.equalsIgnoreCase("")) {
        filter = filter + " and  type = '" + Categ + "' ";
      }
      if (!fromDateString.equalsIgnoreCase("")) {
        filter = filter + " and  convert(Datetime,CREATION_DATE,103)  BETWEEN convert(Datetime,'" + fromDateString + "',103)  AND convert(Datetime,'" + toDateString + "' ,103)  ";
      }
      filter = 
      









        filter + " group by type)  union all  (select count(1) cnt, type  from CTS_FOLDER_TRANSFER where ((TRANSFER_FROM = '" + user + "'" + " and COALESCE(privacy,'0') <= '" + CurrentCTSPreferences.getMaxUserPrivacy(user) + "') " + " or (" + CurrentCTSPreferences.getUserDepartmentPrivacy(user, null) + "))" + " and ( " + "TRANSFER_TO" + " not in ('" + user + "') or " + "TRANSFER_TO" + " is null) and type not in ('Follow Up') ";
      if (!Categ.equalsIgnoreCase("")) {
        filter = filter + " and  type = '" + Categ + "' ";
      }
      if (!fromDateString.equalsIgnoreCase("")) {
        filter = filter + " and  convert(Datetime,CREATION_DATE,103)  BETWEEN convert(Datetime,'" + fromDateString + "',103)  AND convert(Datetime,'" + toDateString + "' ,103)  ";
      }
      filter = 
      






        filter + " group by type)  union all  (select count(1) cnt, type  from CTS_FOLDER_TRANSFER where TRANSFER_STATUS = 'Created'  and (TRANSFER_FROM = '" + user + "'" + " and COALESCE(privacy,'0') <= '" + CurrentCTSPreferences.getMaxUserPrivacy(user) + "') and type not in ('Follow Up') ";
      if (!Categ.equalsIgnoreCase("")) {
        filter = filter + " and  type = '" + Categ + "' ";
      }
      if (!fromDateString.equalsIgnoreCase("")) {
        filter = filter + " and  convert(Datetime,CREATION_DATE,103)  BETWEEN convert(Datetime,'" + fromDateString + "',103)  AND convert(Datetime,'" + toDateString + "' ,103)  ";
      }
      filter = filter + " group by type) ) TAB group by TAB.type";
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return filter;
  }
  
  public static String getFilterForReportByStatus(String token, String Category, String fromDate, String toDate)
  {
    String filter = " ";
    String user = null;
    String Categ = "";
    String fromDateString = "";
    String toDateString = "";
    if (!Category.equalsIgnoreCase("0")) {
      Categ = Category;
    }
    if (!fromDate.equalsIgnoreCase(""))
    {
      if (fromDate.charAt(1) == '/') {
        fromDate = "0" + fromDate;
      }
      if (fromDate.charAt(4) == '/') {
        fromDate = fromDate.substring(0, 3) + "0" + fromDate.substring(3);
      }
      fromDateString = fromDate;
    }
    if (!toDate.equalsIgnoreCase(""))
    {
      if (toDate.charAt(1) == '/') {
        toDate = "0" + toDate;
      }
      if (toDate.charAt(4) == '/') {
        toDate = toDate.substring(0, 3) + "0" + toDate.substring(3);
      }
      toDateString = toDate;
    }
    try
    {
      user = CoreDao.getUserByDkey(Long.valueOf(token)).getUsercode();
      

      filter = filter + "select count(1) cnt, transfer_status from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + 
      
        user + "'" + 
        " or " + "TRANSFER_TO_DEPT" + " in (" + CurrentCTSPreferences.getUserDepartments() + ") ) " + 
        
        " and TYPE like ('%" + Categ + "%') ";
      if (!fromDateString.equalsIgnoreCase("")) {
        filter = filter + " and TO_DATE(CREATION_DATE,'DD/MM/YYYY') BETWEEN TO_DATE('" + fromDateString + "','DD/MM/YYYY') AND TO_DATE('" + toDateString + "','DD/MM/YYYY') ";
      }
      filter = filter + " group by transfer_status ";
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return filter;
  }
  
  public static String getFilterForReportByCorrNotRead(String token, String dbType, String department, String user)
  {
    String filter = " ";
    String currentUser = "";
    String currentDep = "";
    if (!department.equalsIgnoreCase("0")) {
      currentDep = department;
    }
    if (!user.equalsIgnoreCase("0")) {
      currentUser = user;
    }
    try
    {
      if (dbType.equalsIgnoreCase("SqlServer")) {
        filter = generateFilterForReportByCorrNotReadSql(filter, currentDep, currentUser);
      } else {
        filter = generateFilterForReportByCorrNotReadOracle(filter, currentDep, currentUser);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return filter;
  }
  
  private static String generateFilterForReportByCorrNotReadOracle(String filter, String currentDep, String currentUser)
  {
    filter = 
    



      filter + "select (select count(1) cnt from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + currentUser + "'" + " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " in ('" + currentDep + "') )) " + "  and IS_NEW =1 " + "  and TRANSFER_STATUS in ('Inbox') ";
    
    filter = filter + "  AND UPPER(TYPE) IN UPPER('Incoming') ";
    
    filter = filter + "  AND TRANSFER_TYPE LIKE 'TO' ";
    
    filter = filter + " ) cnt,'Incoming' TYPE from dual union  ";
    
    filter = filter + "select (select count(1) cnt from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + 
    
      currentUser + "'" + 
      " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " in ('" + currentDep + "') )) " + 
      
      "  and TRANSFER_STATUS in ('Inbox') " + 
      "  and IS_NEW =1 ";
    
    filter = filter + "  AND UPPER(TYPE) IN UPPER('Outgoing') ";
    
    filter = filter + "  AND TRANSFER_TYPE LIKE 'TO' ";
    
    filter = filter + " ) cnt,'Outgoing' TYPE from dual union  ";
    

    filter = filter + "select (select count(1) cnt from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + 
    
      currentUser + "'" + 
      " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " in ('" + currentDep + "') )) " + 
      "  and IS_NEW =1 " + 
      " and TRANSFER_STATUS in ('Inbox') ";
    filter = filter + "  AND UPPER(TYPE) IN UPPER('Internal') ";
    
    filter = filter + "  AND TRANSFER_TYPE LIKE 'TO' ";
    
    filter = filter + " ) cnt,'Internal' TYPE from dual ";
    return filter;
  }
  
  private static String generateFilterForReportByCorrNotReadSql(String filter, String currentDep, String currentUser)
  {
    filter = 
    



      filter + "select (select count(1) cnt from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + currentUser + "'" + " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " in ('" + currentDep + "') )) " + "  and IS_NEW =1 " + "  and TRANSFER_STATUS in ('Inbox') ";
    
    filter = filter + " and upper(TYPE) like upper('Incoming') ";
    
    filter = filter + "  AND TRANSFER_TYPE LIKE 'TO' ";
    
    filter = filter + " ) cnt,'Incoming' TYPE union  ";
    
    filter = filter + "select (select count(1) cnt from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + 
    
      currentUser + "'" + 
      " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " in ('" + currentDep + "') )) " + 
      "  and IS_NEW =1 " + 
      "  and TRANSFER_STATUS in ('Inbox') ";
    
    filter = filter + " and upper(TYPE) like upper('Outgoing') ";
    
    filter = filter + "  AND TRANSFER_TYPE LIKE 'TO' ";
    
    filter = filter + " ) cnt,'Outgoing' TYPE union  ";
    

    filter = filter + "select (select count(1) cnt from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + 
    
      currentUser + "'" + 
      " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " in ('" + currentDep + "') )) " + 
      "  and IS_NEW =1 " + 
      "  and TRANSFER_STATUS in ('Inbox') ";
    
    filter = filter + "  and upper(TYPE) like upper('Internal') ";
    
    filter = filter + "  AND TRANSFER_TYPE LIKE 'TO' ";
    
    filter = filter + " ) cnt,'Internal' TYPE ";
    return filter;
  }
  
  public static String getFilterForReportByCorrStatusBAM(String token, String Category, String fromDate, String toDate, String dbType, String department, String user)
  {
    String filter = " ";
    String currentUser = "";
    String Categ = "";
    String currentDep = "";
    String fromDateString = "";
    String toDateString = "";
    RoleAPI currentUserRole = null;
    if (!Category.equalsIgnoreCase("0")) {
      Categ = Category;
    }
    if (!fromDate.equalsIgnoreCase(""))
    {
      if (fromDate.charAt(1) == '/') {
        fromDate = "0" + fromDate;
      }
      if (fromDate.charAt(4) == '/') {
        fromDate = fromDate.substring(0, 3) + "0" + fromDate.substring(3);
      }
      fromDateString = fromDate;
    }
    if (!toDate.equalsIgnoreCase(""))
    {
      if (toDate.charAt(1) == '/') {
        toDate = "0" + toDate;
      }
      if (toDate.charAt(4) == '/') {
        toDate = toDate.substring(0, 3) + "0" + toDate.substring(3);
      }
      toDateString = toDate;
    }
    try
    {
      if ((!user.equalsIgnoreCase("0")) && (!user.equalsIgnoreCase(""))) {
        currentUser = user;
      } else {
        currentUser = CoreDao.getUserByDkey(Long.valueOf(token)).getUsercode();
      }
      if ((!department.equalsIgnoreCase("0")) && (!department.equalsIgnoreCase("")))
      {
        currentDep = department;
      }
      else
      {
        currentUserRole = new RoleAPI(new UserAPI(currentUser).getUser().getUserRole());
        currentDep = currentUserRole.getRole().getRoleName();
      }
      if (dbType.equalsIgnoreCase("SqlServer")) {
        filter = generateFilterForReportByCorrBAMSql(filter, Categ, 
          fromDateString, toDateString, currentDep, currentUser);
      } else {
        filter = generateFilterForReportByCorrBAMOracle(filter, Categ, 
          fromDateString, toDateString, currentDep, currentUser);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return filter;
  }
  
  public static String getFilterForReportByCorrStatus(String token, String Category, String fromDate, String toDate, String transferStatus, String dbType, String department, String user)
  {
    String filter = " ";
    String currentUser = "";
    String Categ = "";
    String currentDep = "";
    String fromDateString = "";
    String toDateString = "";
    if (!Category.equalsIgnoreCase("0")) {
      Categ = Category;
    }
    if (!department.equalsIgnoreCase("0")) {
      currentDep = department;
    }
    if (!user.equalsIgnoreCase("0")) {
      currentUser = user;
    }
    if (!fromDate.equalsIgnoreCase(""))
    {
      if (fromDate.charAt(1) == '/') {
        fromDate = "0" + fromDate;
      }
      if (fromDate.charAt(4) == '/') {
        fromDate = fromDate.substring(0, 3) + "0" + fromDate.substring(3);
      }
      fromDateString = fromDate;
    }
    if (!toDate.equalsIgnoreCase(""))
    {
      if (toDate.charAt(1) == '/') {
        toDate = "0" + toDate;
      }
      if (toDate.charAt(4) == '/') {
        toDate = toDate.substring(0, 3) + "0" + toDate.substring(3);
      }
      toDateString = toDate;
    }
    try
    {
      if (dbType.equalsIgnoreCase("SqlServer")) {
        filter = generateFilterForReportByCorrSql(transferStatus, filter, Categ, 
          fromDateString, toDateString, currentDep, currentUser);
      } else {
        filter = generateFilterForReportByCorrOracle(transferStatus, filter, Categ, 
          fromDateString, toDateString, currentDep, currentUser);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return filter;
  }
  
  private static String generateFilterForReportByCorrOracle(String transferStatus, String filter, String Categ, String fromDateString, String toDateString, String currentDep, String currentUser)
  {
    String transferStatusTemp = transferStatus;
    if (transferStatus.equalsIgnoreCase("Sent")) {
      transferStatusTemp = "Closed";
    }
    String closedByFilter = "";
    if (transferStatus.equalsIgnoreCase("Closed")) {
      closedByFilter = closedByFilter + " and closedby_id = '" + currentUser + "'";
    } else if (transferStatus.equalsIgnoreCase("Sent")) {
      closedByFilter = closedByFilter + " and closedby_id is null";
    }
    filter = 
    



      filter + "select (select count(1) cnt from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + currentUser + "'" + " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " in ('" + currentDep + "') )) " + "  and TRANSFER_STATUS in ('" + transferStatusTemp + "') ";
    if (!fromDateString.equalsIgnoreCase("")) {
      filter = filter + " and TO_DATE(CREATION_DATE,'DD/MM/YYYY') BETWEEN TO_DATE('" + fromDateString + "','DD/MM/YYYY') AND TO_DATE('" + toDateString + "','DD/MM/YYYY') ";
    }
    filter = filter + "  AND UPPER(TYPE) IN UPPER('Incoming') ";
    
    filter = filter + " AND TRANSFER_TYPE LIKE 'TO' ";
    if (!StringUtils.isEmpty(closedByFilter)) {
      filter = filter + closedByFilter;
    }
    filter = filter + " ) cnt,'Incoming' TYPE from dual union  ";
    
    filter = filter + "select (select count(1) cnt from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + 
    
      currentUser + "'" + 
      " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " in ('" + currentDep + "') )) " + 
      
      "  and TRANSFER_STATUS in ('" + transferStatusTemp + "') ";
    if (!fromDateString.equalsIgnoreCase("")) {
      filter = filter + " and TO_DATE(CREATION_DATE,'DD/MM/YYYY') BETWEEN TO_DATE('" + fromDateString + "','DD/MM/YYYY') AND TO_DATE('" + toDateString + "','DD/MM/YYYY') ";
    }
    filter = filter + "  AND UPPER(TYPE) IN UPPER('Outgoing') ";
    
    filter = filter + " AND TRANSFER_TYPE LIKE 'TO' ";
    if (!StringUtils.isEmpty(closedByFilter)) {
      filter = filter + closedByFilter;
    }
    filter = filter + " ) cnt,'Outgoing' TYPE from dual union  ";
    

    filter = filter + "select (select count(1) cnt from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + 
    
      currentUser + "'" + 
      " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " in ('" + currentDep + "') )) " + 
      
      " and TRANSFER_STATUS in ('" + transferStatusTemp + "') ";
    if (!fromDateString.equalsIgnoreCase("")) {
      filter = filter + " and TO_DATE(CREATION_DATE,'DD/MM/YYYY') BETWEEN TO_DATE('" + fromDateString + "','DD/MM/YYYY') AND TO_DATE('" + toDateString + "','DD/MM/YYYY') ";
    }
    filter = filter + "  AND UPPER(TYPE) IN UPPER('Internal') ";
    
    filter = filter + " AND TRANSFER_TYPE LIKE 'TO' ";
    if (!StringUtils.isEmpty(closedByFilter)) {
      filter = filter + closedByFilter;
    }
    filter = filter + " ) cnt,'Internal' TYPE from dual ";
    return filter;
  }
  
  private static String generateFilterForReportByCorrSql(String transferStatus, String filter, String Categ, String fromDateString, String toDateString, String currentDep, String currentUser)
  {
    String transferStatusTemp = transferStatus;
    if (transferStatus.equalsIgnoreCase("Sent")) {
      transferStatusTemp = "Closed";
    }
    String closedByFilter = "";
    if (transferStatus.equalsIgnoreCase("Closed")) {
      closedByFilter = closedByFilter + " and closedby_id = '" + currentUser + "'";
    } else if (transferStatus.equalsIgnoreCase("Sent")) {
      closedByFilter = closedByFilter + " and closedby_id is null";
    }
    filter = 
    



      filter + "select (select count(1) cnt from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + currentUser + "'" + " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " in ('" + currentDep + "') )) " + "  and TRANSFER_STATUS in ('" + transferStatusTemp + "') ";
    if (!fromDateString.equalsIgnoreCase("")) {
      filter = filter + " and TO_DATE(CREATION_DATE,'DD/MM/YYYY') BETWEEN TO_DATE('" + fromDateString + "','DD/MM/YYYY') AND TO_DATE('" + toDateString + "','DD/MM/YYYY') ";
    }
    filter = filter + " and upper(TYPE) like upper('%Incoming%') ";
    
    filter = filter + " AND TRANSFER_TYPE LIKE 'TO' ";
    if (!StringUtils.isEmpty(closedByFilter)) {
      filter = filter + closedByFilter;
    }
    filter = filter + " ) cnt,'Incoming' TYPE union  ";
    
    filter = filter + "select (select count(1) cnt from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + 
    
      currentUser + "'" + 
      " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " in ('" + currentDep + "') )) " + 
      
      "  and TRANSFER_STATUS in ('" + transferStatusTemp + "') ";
    if (!fromDateString.equalsIgnoreCase("")) {
      filter = filter + " and TO_DATE(CREATION_DATE,'DD/MM/YYYY') BETWEEN TO_DATE('" + fromDateString + "','DD/MM/YYYY') AND TO_DATE('" + toDateString + "','DD/MM/YYYY') ";
    }
    filter = filter + " and upper(TYPE) like upper('%Outgoing%') ";
    
    filter = filter + " AND TRANSFER_TYPE LIKE 'TO' ";
    if (!StringUtils.isEmpty(closedByFilter)) {
      filter = filter + closedByFilter;
    }
    filter = filter + " ) cnt,'Outgoing' TYPE union  ";
    

    filter = filter + "select (select count(1) cnt from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + 
    
      currentUser + "'" + 
      " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " in ('" + currentDep + "') )) " + 
      
      "  and TRANSFER_STATUS in ('" + transferStatusTemp + "') ";
    if (!fromDateString.equalsIgnoreCase("")) {
      filter = filter + " and TO_DATE(CREATION_DATE,'DD/MM/YYYY') BETWEEN TO_DATE('" + fromDateString + "','DD/MM/YYYY') AND TO_DATE('" + toDateString + "','DD/MM/YYYY') ";
    }
    filter = filter + "  and upper(TYPE) like upper('%Internal%') ";
    
    filter = filter + " AND TRANSFER_TYPE LIKE 'TO' ";
    if (!StringUtils.isEmpty(closedByFilter)) {
      filter = filter + closedByFilter;
    }
    filter = filter + " ) cnt,'Internal' TYPE ";
    return filter;
  }
  
  public static String getFilterForReportByMonthSQL(String token, String Department, String User, String Year, String category, String fromDate, String toDate)
    throws Exception
  {
    String filter = " ";
    String currentUser = null;
    String Depart = "";
    String Categ = "";
    String Yearr = "";
    RoleAPI currentUserRole = null;
    String fromDateString = "";
    String toDateString = "";
    if (!category.equalsIgnoreCase("0")) {
      Categ = category;
    }
    if (!fromDate.equalsIgnoreCase(""))
    {
      if (fromDate.charAt(1) == '/') {
        fromDate = "0" + fromDate;
      }
      if (fromDate.charAt(4) == '/') {
        fromDate = fromDate.substring(0, 3) + "0" + fromDate.substring(3);
      }
      fromDateString = fromDate;
    }
    if (!toDate.equalsIgnoreCase(""))
    {
      if (toDate.charAt(1) == '/') {
        toDate = "0" + toDate;
      }
      if (toDate.charAt(4) == '/') {
        toDate = toDate.substring(0, 3) + "0" + toDate.substring(3);
      }
      toDateString = toDate;
    }
    Yearr = Year;
    try
    {
      if ((!User.equalsIgnoreCase("0")) && (!User.equalsIgnoreCase(""))) {
        currentUser = User;
      } else {
        currentUser = "%%";
      }
      if ((!Department.equalsIgnoreCase("0")) && (!Department.equalsIgnoreCase(""))) {
        Depart = Department;
      } else {
        Depart = "%%";
      }
      String userOrgAsRecipientFilter = "";
      if ((currentUser.equals("%%")) && (Depart.equals("%%"))) {
        userOrgAsRecipientFilter = "1=1";
      } else if (currentUser.equals("%%")) {
        userOrgAsRecipientFilter = " r.name = '" + Depart + "'";
      } else {
        userOrgAsRecipientFilter = " f.created_by = '" + currentUser + "'";
      }
      filter = 
      

        filter + "select count(f.dkey) cnt, CASE FORMAT(convert(Datetime,f.creation_date,103), 'MM') WHEN 01 THEN 'January'  WHEN 02 THEN 'February' WHEN 03 THEN 'March'  WHEN 04 THEN 'April'  WHEN 05 THEN 'May' WHEN 06 THEN 'June' WHEN 07 THEN 'July' WHEN 08 THEN 'August' WHEN 09 THEN 'September' WHEN 10 THEN 'October' WHEN 11 THEN 'November' WHEN 12 THEN 'December' END as month   from CSFOLDER f join es510.dbo.csrole r on f.created_by_org = r.dkey where " + userOrgAsRecipientFilter + " and f.reference_number is not null and FORMAT(convert(Datetime,f.creation_date,103), 'yyyy') like '%" + Yearr + "%'";
      if (!Categ.equalsIgnoreCase("")) {
        filter = filter + " and  type = '" + Categ + "' ";
      }
      if (!fromDateString.equalsIgnoreCase("")) {
        filter = filter + " and  convert(Datetime,f.CREATION_DATE,103)  BETWEEN convert(Datetime,'" + fromDateString + "',103)  AND convert(Datetime,'" + toDateString + "' ,103)  ";
      }
      filter = filter + " group by CASE FORMAT(convert(Datetime,f.creation_date,103), 'MM') WHEN 01 THEN 'January'  WHEN 02 THEN 'February' WHEN 03 THEN 'March'  WHEN 04 THEN 'April'  WHEN 05 THEN 'May' WHEN 06 THEN 'June' WHEN 07 THEN 'July' WHEN 08 THEN 'August' WHEN 09 THEN 'September' WHEN 10 THEN 'October' WHEN 11 THEN 'November' WHEN 12 THEN 'December' END ";
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return filter;
  }
  
  public static String getFilterForReportByMonth(String token,String Department,String User,String Year, String category, String fromDate, String toDate) throws Exception {
		String filter = " ";
		String currentUser = null;
		String Depart = "";
		String Userr = "";
		String Yearr = "";
		String Categ = "";
		if(!category.equalsIgnoreCase("0"))
		{
			Categ=category;
		}
		
		if(!Year.equalsIgnoreCase(""))
		{
			Yearr=Year;
		}
		else
		{
			Yearr= Calendar.getInstance().get(Calendar.YEAR)+"";// now.getYear()+"";
		}
		
		try
		{
			
			if(!token.equalsIgnoreCase("0") && !token.equalsIgnoreCase(""))
			{
				currentUser = new UserAPI(Long.valueOf(token)).getUser().getUserCode();
			}
			else
			{
				currentUser = CurrentESSession.getAttribute("usercode")+"";
			}
			Userr = currentUser;
			if(!Department.equalsIgnoreCase("0") && !Department.equalsIgnoreCase(""))
			{
				Depart=Department;
			}
			else
			{
				Depart = CurrentESSession.getAttribute("ctsUserDefaultDepartment")+"";
			}
//			long currentUserlong = new UserAPI(Long.valueOf(token)).getUser().getUserID();
//			String s = String.valueOf(currentUserlong);
//			String uRole = CurrentCTSPreferences.getUserDepartmentsByUser(s);
			
			filter += "select sum(cnt) cnt, month "
			+" from "
	   		+" ( "
	        +" select count(1) cnt, decode(to_char(" + FolderTransfer.Table.TRANSFER_DATE + ",'mm'),1,'January',2,'February',3,'March',4,'April',5,'May',6,'June',7,'July',8,'August',9,'September',10,'October',11,'November',12,'December') as month "
	        + " from " + FolderTransfer.Table.TableName
	        + " where " //+ FolderTransfer.Table.TRANSFER_STATUS + " = 'Inbox'"
	        + " (( " + FolderTransfer.Table.TRANSFER_TO +" = '" + Userr + "' "
  		+ " and COALESCE(privacy,'0') <= '"+CurrentCTSPreferences.getMaxUserPrivacy(currentUser)+"' ) " 
	        + " or  (" + FolderTransfer.Table.TRANSFER_TO_DEPT + " like '%" + Depart + "%'  ))"
//	        + " and COALESCE(privacy,'0') <= '"+CurrentCTSPreferences.getMaxDepratmentPrivacy(currentUser)+"' )"
	        + " and to_char(" + FolderTransfer.Table.TRANSFER_DATE+ ",'yyyy') like '%" + Yearr + "%'";
	        if(!Categ.equalsIgnoreCase(""))
			{
				filter+=" and  type = '"+Categ+"' ";
			}
	        filter+= " group by decode(to_char(" +FolderTransfer.Table.TRANSFER_DATE+",'mm'),1,'January',2,'February',3,'March',4,'April',5,'May',6,'June',7,'July',8,'August',9,'September',10,'October',11,'November',12,'December')"
	        + " union all "
	                      
	        + " select count(1) cnt, decode(to_char("+ FolderTransfer.Table.TRANSFER_DATE+",'mm'),1,'January',2,'February',3,'March',4,'April',5,'May',6,'June',7,'July',8,'August',9,'September',10,'October',11,'November',12,'December') as month "
	        + " from " + FolderTransfer.Table.TableName
	        + " where " + FolderTransfer.Table.TRANSFER_FROM +" = '"+ Userr + "' and " + FolderTransfer.Table.TRANSFER_FROM_DEPT +" like '%" + Depart + "%' and (" + FolderTransfer.Table.TRANSFER_TO + " <> '" + Userr + "' or " + FolderTransfer.Table.TRANSFER_TO +" is null) "
	        + " and to_char(" + FolderTransfer.Table.TRANSFER_DATE + ",'yyyy') like '%"+ Yearr + "%'";
	        if(!Categ.equalsIgnoreCase(""))
			{
				filter+=" and  type = '"+Categ+"' ";
			}
	        filter+= " group by decode(to_char(" + FolderTransfer.Table.TRANSFER_DATE + ",'mm'),1,'January',2,'February',3,'March',4,'April',5,'May',6,'June',7,'July',8,'August',9,'September',10,'October',11,'November',12,'December')"
	                      
	        + " union all "
	                      
	        + " select count(1) cnt, decode(to_char(" +FolderTransfer.Table.TRANSFER_DATE+",'mm'),1,'January',2,'February',3,'March',4,'April',5,'May',6,'June',7,'July',8,'August',9,'September',10,'October',11,'November',12,'December') as month"
	        + " from " +FolderTransfer.Table.TableName
	        + " where " + FolderTransfer.Table.TRANSFER_STATUS +" = 'Created'" 
	        + " and " + FolderTransfer.Table.TRANSFER_FROM_DEPT +" like '%" + Depart + "%' and " + FolderTransfer.Table.TRANSFER_FROM +" = '" + Userr + "'"
	        + " and to_char(" + FolderTransfer.Table.TRANSFER_DATE + ",'yyyy') like '%" + Yearr + "%'";
	        if(!Categ.equalsIgnoreCase(""))
			{
				filter+=" and  type = '"+Categ+"' ";
			}
	        filter+= " group by decode(to_char(" + FolderTransfer.Table.TRANSFER_DATE + ",'mm'),1,'January',2,'February',3,'March',4,'April',5,'May',6,'June',7,'July',8,'August',9,'September',10,'October',11,'November',12,'December')"
	                      
	        
	  + " ) "
	+" group by month ";
					
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		return filter;
	} 
  
  public static String getFilterForReportByOverdueDocuments(String token, String Department, String User, String category, String fromDate, String toDate)
    throws Exception
  {
    String filter = " ";
    String currentUser = null;
    String Depart = "";
    String dbType = CurrentESSession.getAttributeString("cts_db_type", "Oracle");
    RoleAPI currentUserRole = null;
    String Categ = "";
    String fromDateString = "";
    String toDateString = "";
    if (!category.equalsIgnoreCase("0")) {
      Categ = category;
    }
    if (!fromDate.equalsIgnoreCase(""))
    {
      if (fromDate.charAt(1) == '/') {
        fromDate = "0" + fromDate;
      }
      if (fromDate.charAt(4) == '/') {
        fromDate = fromDate.substring(0, 3) + "0" + fromDate.substring(3);
      }
      fromDateString = fromDate;
    }
    if (!toDate.equalsIgnoreCase(""))
    {
      if (toDate.charAt(1) == '/') {
        toDate = "0" + toDate;
      }
      if (toDate.charAt(4) == '/') {
        toDate = toDate.substring(0, 3) + "0" + toDate.substring(3);
      }
      toDateString = toDate;
    }
    try
    {
      if ((!User.equalsIgnoreCase("0")) && (!User.equalsIgnoreCase(""))) {
        currentUser = User;
      } else {
        currentUser = CoreDao.getUserByDkey(Long.valueOf(token)).getUsercode();
      }
      if ((!Department.equalsIgnoreCase("0")) && (!Department.equalsIgnoreCase("")))
      {
        Depart = Department;
      }
      else
      {
        currentUserRole = new RoleAPI(new UserAPI(currentUser).getUser().getUserRole());
        Depart = currentUserRole.getRole().getRoleName();
      }
      if (dbType.equalsIgnoreCase("SqlServer")) {
        filter = generateOverdueDocSqlQuery(filter, currentUser, Depart, Categ, fromDateString, toDateString);
      } else {
        filter = generateOverdueDocOracle(filter, currentUser, Depart);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return filter;
  }
  
  private static String generateOverdueDocOracle(String filter, String currentUser, String currentDep)
    throws Exception
  {
    filter = 
    



































      filter + "select nvl(sum(cnt),0) cnt, 'DueTomorrow' as state from  (  select count(1) cnt, transfer_status  from CTS_FOLDER_TRANSFER where TRANSFER_STATUS = 'Inbox'  and (( TRANSFER_TO like '" + currentUser + "' " + " and COALESCE(privacy,'0') <= '" + CurrentCTSPreferences.getMaxUserPrivacy(currentUser) + "' ) " + " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " like '" + currentDep + "'  ))" + " and " + "FOLDER_DUEDATE" + " = sysdate+1 " + " AND TRANSFER_TYPE LIKE 'TO' " + " group by transfer_status " + " ) " + " union " + " select nvl(sum(cnt),0) cnt, 'overdue' as state from " + " ( " + " select count(1) cnt, transfer_status " + " from " + "CTS_FOLDER_TRANSFER" + " where " + "TRANSFER_STATUS" + " = 'Inbox'" + " and (( " + "TRANSFER_TO" + " like '" + currentUser + "' " + " and COALESCE(privacy,'0') <= '" + CurrentCTSPreferences.getMaxUserPrivacy(currentUser) + "' ) " + " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " like '" + currentDep + "'  ))" + " and " + "FOLDER_DUEDATE" + " < sysdate " + " AND TRANSFER_TYPE LIKE 'TO' " + " group by transfer_status " + " ) " + " union " + " select nvl(sum(cnt),0) cnt, 'dueToday' as state from " + " ( " + " select count(1) cnt, transfer_status " + " from " + "CTS_FOLDER_TRANSFER" + " where " + "TRANSFER_STATUS" + " = 'Inbox'" + " and (( " + "TRANSFER_TO" + " like '" + currentUser + "' " + " and COALESCE(privacy,'0') <= '" + CurrentCTSPreferences.getMaxUserPrivacy(currentUser) + "' ) " + " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " like '" + currentDep + "'  ))" + " and " + "FOLDER_DUEDATE" + " = sysdate " + " AND TRANSFER_TYPE LIKE 'TO' " + " group by transfer_status " + " ) ";
    return filter;
  }
  
  private static String generateOverdueDocSqlQuery(String filter, String currentUser, String currentDep, String categ, String fromDateString, String toDateString)
    throws Exception
  {
    filter = 
    






      filter + "select ISNULL(sum(cnt),0) cnt, 'DueTomorrow' as state from  (  select count(1) cnt, transfer_status  from CTS_FOLDER_TRANSFER where TRANSFER_STATUS = 'Inbox'  and (( TRANSFER_TO = '" + currentUser + "' " + " and COALESCE(privacy,'0') <= '" + CurrentCTSPreferences.getMaxUserPrivacy(currentUser) + "' ) " + " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " like '" + currentDep + "'  ))" + " and convert(Datetime," + "FOLDER_DUEDATE" + " ,103)= DATEADD(day, 1, GETDATE()) ";
    if (!categ.equalsIgnoreCase("")) {
      filter = filter + " and  type = '" + categ + "' ";
    }
    if (!fromDateString.equalsIgnoreCase("")) {
      filter = filter + " and  convert(Datetime,CREATION_DATE,103)  BETWEEN convert(Datetime,'" + fromDateString + "',103)  AND convert(Datetime,'" + toDateString + "' ,103)  ";
    }
    filter = 
    










      filter + " AND TRANSFER_TYPE LIKE 'TO'  group by transfer_status  ) dueTomorrow union  select ISNULL(sum(cnt),0) cnt, 'overdue' as state from  (  select count(1) cnt, transfer_status  from CTS_FOLDER_TRANSFER where TRANSFER_STATUS = 'Inbox' and (( TRANSFER_TO = '" + currentUser + "' " + " and COALESCE(privacy,'0') <= '" + CurrentCTSPreferences.getMaxUserPrivacy(currentUser) + "' ) " + " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " like '" + currentDep + "'  ))" + " and convert(Datetime," + "FOLDER_DUEDATE" + " ,103) < DATEADD(d,DATEDIFF(d,0,getdate()),0) ";
    if (!categ.equalsIgnoreCase("")) {
      filter = filter + " and  type = '" + categ + "' ";
    }
    if (!fromDateString.equalsIgnoreCase("")) {
      filter = filter + " and  convert(Datetime,CREATION_DATE,103)  BETWEEN convert(Datetime,'" + fromDateString + "',103)  AND convert(Datetime,'" + toDateString + "' ,103)  ";
    }
    filter = 
    










      filter + " AND TRANSFER_TYPE LIKE 'TO'  group by transfer_status  ) overdue union  select ISNULL(sum(cnt),0) cnt, 'dueToday' as state from  (  select count(1) cnt, transfer_status  from CTS_FOLDER_TRANSFER where TRANSFER_STATUS = 'Inbox' and (( TRANSFER_TO = '" + currentUser + "' " + " and COALESCE(privacy,'0') <= '" + CurrentCTSPreferences.getMaxUserPrivacy(currentUser) + "' ) " + " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " like '" + currentDep + "'  ))" + " and convert(Datetime," + "FOLDER_DUEDATE" + " ,103) = DATEADD(d,DATEDIFF(d,0,getdate()),0) ";
    if (!categ.equalsIgnoreCase("")) {
      filter = filter + " and  type = '" + categ + "' ";
    }
    if (!fromDateString.equalsIgnoreCase("")) {
      filter = filter + " and  convert(Datetime,CREATION_DATE,103)  BETWEEN convert(Datetime,'" + fromDateString + "',103)  AND convert(Datetime,'" + toDateString + "' ,103)  ";
    }
    filter = filter + " AND TRANSFER_TYPE LIKE 'TO'  group by transfer_status  ) dueToday";
    

    return filter;
  }
  
  public static String getFilterForReportByOverdueTransfers(String token, String type, String dbType, String Department, String User, String category, String fromDate, String toDate)
    throws Exception
  {
    String filter = " ";
    String currentUser = null;
    String currentDep = null;
    String Categ = "";
    String fromDateString = "";
    String toDateString = "";
    if (!category.equalsIgnoreCase("0")) {
      Categ = category;
    }
    if (!fromDate.equalsIgnoreCase(""))
    {
      if (fromDate.charAt(1) == '/') {
        fromDate = "0" + fromDate;
      }
      if (fromDate.charAt(4) == '/') {
        fromDate = fromDate.substring(0, 3) + "0" + fromDate.substring(3);
      }
      fromDateString = fromDate;
    }
    if (!toDate.equalsIgnoreCase(""))
    {
      if (toDate.charAt(1) == '/') {
        toDate = "0" + toDate;
      }
      if (toDate.charAt(4) == '/') {
        toDate = toDate.substring(0, 3) + "0" + toDate.substring(3);
      }
      toDateString = toDate;
    }
    RoleAPI currentUserRole = null;
    try
    {
      if ((!User.equalsIgnoreCase("0")) && (!User.equalsIgnoreCase(""))) {
        currentUser = User;
      } else {
        currentUser = CoreDao.getUserByDkey(Long.valueOf(token)).getUsercode();
      }
      if ((!Department.equalsIgnoreCase("0")) && (!Department.equalsIgnoreCase("")))
      {
        currentDep = Department;
      }
      else
      {
        currentUserRole = new RoleAPI(new UserAPI(currentUser).getUser().getUserRole());
        currentDep = currentUserRole.getRole().getRoleName();
      }
      if (dbType.equalsIgnoreCase("SqlServer")) {
        filter = generateOverdueTransfersSqlQuery(type, filter, currentUser, currentDep, Categ, fromDateString, toDateString);
      } else {
        filter = generateOverdueTransfersOracle(type, filter, currentUser, currentDep);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return filter;
  }
  
  private static String generateOverdueTransfersOracle(String type, String filter, String currentUser, String currentDep)
    throws Exception
  {
    filter = 
    












































































































      filter + "select nvl(sum(cnt),0) cnt, 'DueTomorrow' as state from  (  select count(1) cnt, transfer_status  from CTS_FOLDER_TRANSFER where TRANSFER_STATUS = 'Inbox'  and (( TRANSFER_TO like '" + currentUser + "' " + " and COALESCE(privacy,'0') <= '" + CurrentCTSPreferences.getMaxUserPrivacy(currentUser) + "' ) " + " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " like '" + currentDep + "'  ))" + " and " + "DUEDATE" + " = sysdate+1 " + " and upper(TYPE) like upper('" + type + "') " + " AND TRANSFER_TYPE LIKE 'TO' " + " group by transfer_status " + " ) " + " union " + " select nvl(sum(cnt),0) cnt, 'overdue' as state from " + " ( " + " select count(1) cnt, transfer_status " + " from " + "CTS_FOLDER_TRANSFER" + " where " + "TRANSFER_STATUS" + " = 'Inbox'" + " and (( " + "TRANSFER_TO" + " like '" + currentUser + "' " + " and COALESCE(privacy,'0') <= '" + CurrentCTSPreferences.getMaxUserPrivacy(currentUser) + "' ) " + " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " like '" + currentDep + "'  ))" + " and " + "DUEDATE" + " < sysdate " + " and upper(TYPE) like upper('" + type + "') " + " AND TRANSFER_TYPE LIKE 'TO' " + " group by transfer_status " + " ) " + " union " + " select nvl(sum(cnt),0) cnt, 'dueToday' as state from " + " ( " + " select count(1) cnt, transfer_status " + " from " + "CTS_FOLDER_TRANSFER" + " where " + "TRANSFER_STATUS" + " = 'Inbox'" + " and (( " + "TRANSFER_TO" + " like '" + currentUser + "' " + " and COALESCE(privacy,'0') <= '" + CurrentCTSPreferences.getMaxUserPrivacy(currentUser) + "' ) " + " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " like '" + currentDep + "'  ))" + " and " + "DUEDATE" + " = sysdate " + " and upper(TYPE) like upper('" + type + "') " + " AND TRANSFER_TYPE LIKE 'TO' " + " group by transfer_status " + " ) ";
    return filter;
  }
  
  private static String generateOverdueTransfersSqlQuery(String type, String filter, String currentUser, String currentDep, String categ, String fromDateString, String toDateString)
    throws Exception
  {
    filter = 
    






      filter + "select ISNULL(sum(cnt),0) cnt, 'DueTomorrow' as state from  (  select count(1) cnt, transfer_status  from CTS_FOLDER_TRANSFER where TRANSFER_STATUS = 'Inbox'  and (( TRANSFER_TO = '" + currentUser + "' " + " and COALESCE(privacy,'0') <= '" + CurrentCTSPreferences.getMaxUserPrivacy(currentUser) + "' ) " + " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " like '" + currentDep + "'  ))" + " and " + "DUEDATE" + " = DATEADD(day, 1, GETDATE()) ";
    if (!categ.equalsIgnoreCase("")) {
      filter = filter + " and  type = '" + categ + "' ";
    }
    if (!fromDateString.equalsIgnoreCase("")) {
      filter = filter + " and  convert(Datetime,CREATION_DATE,103)  BETWEEN convert(Datetime,'" + fromDateString + "',103)  AND convert(Datetime,'" + toDateString + "' ,103)  ";
    }
    if (!type.equals("")) {
      filter = filter + " and upper(TYPE) like upper('" + type + "') ";
    }
    filter = 
    


































      filter + " AND TRANSFER_TYPE LIKE 'TO'  group by transfer_status  ) dueTomorrow union  select ISNULL(sum(cnt),0) cnt, 'overdue' as state from  (  select count(1) cnt, transfer_status  from CTS_FOLDER_TRANSFER where TRANSFER_STATUS = 'Inbox' and (( TRANSFER_TO = '" + currentUser + "' " + " and COALESCE(privacy,'0') <= '" + CurrentCTSPreferences.getMaxUserPrivacy(currentUser) + "' ) " + " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " like '" + currentDep + "'  ))" + " and " + "DUEDATE" + " < DATEADD(d,DATEDIFF(d,0,getdate()),0) ";
    if (!categ.equalsIgnoreCase("")) {
      filter = filter + " and  type = '" + categ + "' ";
    }
    if (!fromDateString.equalsIgnoreCase("")) {
      filter = filter + " and  convert(Datetime,CREATION_DATE,103)  BETWEEN convert(Datetime,'" + fromDateString + "',103)  AND convert(Datetime,'" + toDateString + "' ,103)  ";
    }
    if (!type.equals("")) {
      filter = filter + " and upper(TYPE) like upper('" + type + "') ";
    }
    filter = 
    


































      filter + " AND TRANSFER_TYPE LIKE 'TO'  group by transfer_status  ) overdue union  select ISNULL(sum(cnt),0) cnt, 'dueToday' as state from  (  select count(1) cnt, transfer_status  from CTS_FOLDER_TRANSFER where TRANSFER_STATUS = 'Inbox' and (( TRANSFER_TO = '" + currentUser + "' " + " and COALESCE(privacy,'0') <= '" + CurrentCTSPreferences.getMaxUserPrivacy(currentUser) + "' ) " + " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " like '" + currentDep + "'  ))" + " and " + "DUEDATE" + " = DATEADD(d,DATEDIFF(d,0,getdate()),0) ";
    if (!categ.equalsIgnoreCase("")) {
      filter = filter + " and  type = '" + categ + "' ";
    }
    if (!fromDateString.equalsIgnoreCase("")) {
      filter = filter + " and  convert(Datetime,CREATION_DATE,103)  BETWEEN convert(Datetime,'" + fromDateString + "',103)  AND convert(Datetime,'" + toDateString + "' ,103)  ";
    }
    if (!type.equals("")) {
      filter = filter + " and upper(TYPE) like upper('" + type + "') ";
    }
    filter = filter + " AND TRANSFER_TYPE LIKE 'TO'  group by transfer_status  ) dueToday";
    























    return filter;
  }
  
  public JSONArray getLinkedMailSearchWihtPagingResult(String token, String documentId, String filter, String recordNumber, String pageSize)
  {
    JSONArray jsonRet = null;
    try
    {
      jsonRet = getLinkedMailSearchWihtPagingResultRecords(new FolderTransfer().getLinkedMails(documentId, filter, token));
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return jsonRet;
  }
  
  private JSONArray getLinkedMailSearchWihtPagingResultRecords(List<FolderTransfer> list)
  {
    JSONObject objGridRecord = null;
    JSONArray objRet = null;
    try
    {
      objRet = new JSONArray();
      for (int i = 0; i < list.size(); i++)
      {
        FolderTransfer folderTrans = (FolderTransfer)list.get(i);
        objGridRecord = CTSUtilities.getJsonObjectData(new CTSGridRecord(folderTrans));
        objRet.put(getChildGridRecord(folderTrans, objGridRecord));
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return objRet;
  }
  
  private JSONArray getSearchRecords(String transferId)
  {
    JSONObject objGridRecord = null;
    JSONArray objRet = null;
    try
    {
      objRet = new JSONArray();
      


      objGridRecord = CTSUtilities.getJsonObjectData(new CTSGridRecord(transferId));
      objRet.put(getChildGridRecord(transferId, objGridRecord));
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return objRet;
  }
  
  private JSONObject getSearchRecordsObjects(String transferId)
  {
    JSONObject objGridRecord = null;
    JSONArray jsonA = null;
    JSONObject objRet = null;
    try
    {
      jsonA = new JSONArray();
      objRet = new JSONObject();
      objGridRecord = CTSUtilities.getJsonObjectData(new CTSGridRecord(transferId));
      jsonA.put(getChildGridRecord(transferId, objGridRecord));
      objRet = jsonA.getJSONObject(0);
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return objRet;
  }
  
  public JSONArray getRecords(String token, String filter, clsParams params)
  {
    JSONArray jsonRet = null;
    JSONArray jsonArr = null;
    String whereQuery = null;
    
    whereQuery = getFilterForSearch(token);
    
    whereQuery = whereQuery + "AND (LOWER(REFERENCE_NUMBER) LIKE LOWER('%" + filter + "%') " + 
      " OR " + "LOWER(" + "LABEL" + ")" + " LIKE LOWER('%" + filter + "%')) ";
    try
    {
      String resOb = CTSGetRecords.getTableXMLData("CTS_FOLDER_TRANSFER", whereQuery, params);
      System.out.print(resOb);
      JSONObject jo = XML.toJSONObject(resOb.trim());
      jo = jo.getJSONObject("CTS_FOLDER_TRANSFER");
      jsonRet = new JSONArray();
      jsonArr = new JSONArray();
      try
      {
        JSONObject joRecord = jo.getJSONObject("record");
        JSONObject joRec1 = joRecord.getJSONObject("TRANSFER_ID");
        String trId = joRec1.getString("content");
        jsonRet = getSearchRecords(trId);
      }
      catch (Exception ex)
      {
        jsonRet = jo.getJSONArray("record");
      }
      for (int i=0; i < jsonRet.length(); i++)
      {
        JSONObject objects = jsonRet.getJSONObject(i);
        JSONObject joRec1 = objects.getJSONObject("TRANSFER_ID");
        String trId = joRec1.getString("content");
        jsonArr.put(getSearchRecordsObjects(trId));
      }
      return jsonArr;
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return jsonRet;
  }
  
  public JSONArray getAdvancedRecords(String filter, clsParams params, String token)
  {
	JSONArray jsonRet = null;
    JSONArray jsonArr = null;
    StringBuilder str = new StringBuilder(filter);
    str.insert(0, "(");
    str.append(")");
    
    String WhereSta = getFilterForSearch(token);
    str.append(" AND ");
    
    str.append(WhereSta);
    
    String whereQuery = str.toString();
    try
    {
      String resOb = CTSGetRecords.getTableXMLData("CTS_FOLDER_TRANSFER", whereQuery, params);
      System.out.print(resOb);
      JSONObject jo = XML.toJSONObject(resOb.trim());
      jo = jo.getJSONObject("CTS_FOLDER_TRANSFER");
      jsonRet = new JSONArray();
      jsonArr = new JSONArray();
      try
      {
        JSONObject joRecord = jo.getJSONObject("record");
        JSONObject joRec1 = joRecord.getJSONObject("TRANSFER_ID");
        String trId = joRec1.getString("content");
        jsonRet = getSearchRecords(trId);
      }
      catch (Exception ex)
      {
        jsonRet = jo.getJSONArray("record");
        for (int i = 0; i < jsonRet.length(); i++)
        {
          JSONObject objects = jsonRet.getJSONObject(i);
          JSONObject joRec1 = objects.getJSONObject("TRANSFER_ID");
          String trId = joRec1.getString("content");
          jsonArr.put(getSearchRecordsObjects(trId));
        }
        return jsonArr;
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return jsonRet;
  }
  
  public JSONArray getCorrespByStruct(String token, String category, String fromDate, String toDate, String user, String dept)
    throws Exception
  {
    String Query = null;
    JSONArray jArr = null;
    JSONObject jOb = null;
    DBUtil dbUtil = null;
    CTSCService ctscService = null;
    ResultSet rs = null;
    try
    {
      jArr = new JSONArray();
      ctscService = (CTSCService)clsStaticData.getService("cts");
      dbUtil = new DBUtil(ctscService.getDBName());
      
      Query = getFilterForReportByStructure(token, category, fromDate, toDate, user, dept);
      rs = dbUtil.execQuery(Query);
      while (rs.next())
      {
        jOb = new JSONObject();
        String count = rs.getString("CNT");
        String type = rs.getString("TYPE");
        type = clsStaticData.transKeyWord(type, CurrentESSession.getPreferedUserLanguage());
        jOb.put("value", count);
        jOb.put("label", type);
        jArr.put(jOb);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      dbUtil.close();
      rs.close();
    }
    return jArr;
  }
  
  public JSONArray getCorrespByStatus(String token, String category, String fromDate, String toDate)
    throws Exception
  {
    String Query = null;
    JSONArray jArr = null;
    JSONObject jOb = null;
    DBUtil dbUtil = null;
    CTSCService ctscService = null;
    ResultSet rs = null;
    try
    {
      jArr = new JSONArray();
      ctscService = (CTSCService)clsStaticData.getService("cts");
      dbUtil = new DBUtil(ctscService.getDBName());
      
      Query = getFilterForReportByStatus(token, category, fromDate, toDate);
      rs = dbUtil.execQuery(Query);
      while (rs.next())
      {
        jOb = new JSONObject();
        String count = rs.getString("CNT");
        if (count != null)
        {
          String status = rs.getString("transfer_status");
          status = clsStaticData.transKeyWord(status, CurrentESSession.getPreferedUserLanguage());
          jOb.put("value", count);
          jOb.put("label", status);
          jArr.put(jOb);
        }
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      dbUtil.close();
      rs.close();
    }
    return jArr;
  }
  
  public JSONArray getCorrespNotRead(String token, String department, String user)
    throws Exception
  {
    String Query = null;
    JSONArray jArr = null;
    JSONObject jOb = null;
    DBUtil dbUtil = null;
    CTSCService ctscService = null;
    ResultSet rs = null;
    try
    {
      jArr = new JSONArray();
      ctscService = (CTSCService)clsStaticData.getService("cts");
      dbUtil = new DBUtil(ctscService.getDBName());
      
      Query = getFilterForReportByCorrNotRead(token, dbUtil.getJDBCDriverInfo().getDBType().getType(), department, user);
      rs = dbUtil.execQuery(Query);
      while (rs.next())
      {
        jOb = new JSONObject();
        String count = rs.getString("CNT");
        if (count != null)
        {
          String status = rs.getString("TYPE");
          
          jOb.put("value", count);
          jOb.put("label", status);
          jArr.put(jOb);
        }
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      dbUtil.close();
      rs.close();
    }
    return jArr;
  }
  
  public JSONArray getCorrespPercentageBAM(String token, String category, String fromDate, String toDate, String department, String user)
    throws Exception
  {
    String Query = null;
    JSONArray jArr = null;
    JSONObject jOb = null;
    DBUtil dbUtil = null;
    CTSCService ctscService = null;
    ResultSet rs = null;
    RoleAPI currentUserRole = null;
    try
    {
      jArr = new JSONArray();
      ctscService = (CTSCService)clsStaticData.getService("cts");
      dbUtil = new DBUtil(ctscService.getDBName());
      Query = getFilterForReportByCorrStatusBAM(token, category, fromDate, toDate, dbUtil.getJDBCDriverInfo().getDBType().getType(), department, user);
      rs = dbUtil.execQuery(Query);
      while (rs.next())
      {
        jOb = new JSONObject();
        String count = rs.getString("CNT");
        if (count != null)
        {
          String status = rs.getString("TYPE");
          status = clsStaticData.transKeyWord(status, CurrentESSession.getPreferedUserLanguage());
          jOb.put("value", count);
          jOb.put("label", status);
          jArr.put(jOb);
        }
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      dbUtil.close();
      rs.close();
    }
    return jArr;
  }
  
  public JSONArray getCorrespPercentage(String token, String category, String fromDate, String toDate, String department, String user)
    throws Exception
  {
    String Query = null;
    JSONArray jArr = null;
    JSONObject jOb = null;
    DBUtil dbUtil = null;
    CTSCService ctscService = null;
    ResultSet rs = null;
    try
    {
      jArr = new JSONArray();
      ctscService = (CTSCService)clsStaticData.getService("cts");
      dbUtil = new DBUtil(ctscService.getDBName());
      
      Query = getFilterForReportByCorrStatus(token, category, fromDate, toDate, "Closed", dbUtil.getJDBCDriverInfo().getDBType().getType(), department, user);
      rs = dbUtil.execQuery(Query);
      while (rs.next())
      {
        jOb = new JSONObject();
        String count = rs.getString("CNT");
        if (count != null)
        {
          String status = rs.getString("TYPE");
          
          jOb.put("value", count);
          jOb.put("label", status);
          jOb.put("transferStatus", "Closed");
          jArr.put(jOb);
        }
      }
      rs.close();
      Query = getFilterForReportByCorrStatus(token, category, fromDate, toDate, "Inbox", dbUtil.getJDBCDriverInfo().getDBType().getType(), department, user);
      rs = dbUtil.execQuery(Query);
      while (rs.next())
      {
        jOb = new JSONObject();
        String count = rs.getString("CNT");
        if (count != null)
        {
          String status = rs.getString("TYPE");
          
          jOb.put("value", count);
          jOb.put("label", status);
          jOb.put("transferStatus", "Inbox");
          jArr.put(jOb);
        }
      }
      Query = getFilterForReportByCorrStatus(token, category, fromDate, toDate, "Created", dbUtil.getJDBCDriverInfo().getDBType().getType(), department, user);
      rs = dbUtil.execQuery(Query);
      while (rs.next())
      {
        jOb = new JSONObject();
        String count = rs.getString("CNT");
        if (count != null)
        {
          String status = rs.getString("TYPE");
          
          jOb.put("value", count);
          jOb.put("label", status);
          jOb.put("transferStatus", "Created");
          jArr.put(jOb);
        }
      }
      Query = getFilterForReportByCorrStatus(token, category, fromDate, toDate, "Sent", dbUtil.getJDBCDriverInfo().getDBType().getType(), department, user);
      rs = dbUtil.execQuery(Query);
      while (rs.next())
      {
        jOb = new JSONObject();
        String count = rs.getString("CNT");
        if (count != null)
        {
          String status = rs.getString("TYPE");
          
          jOb.put("value", count);
          jOb.put("label", status);
          jOb.put("transferStatus", "Sent");
          jArr.put(jOb);
        }
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      dbUtil.close();
      rs.close();
    }
    return jArr;
  }
  
  public JSONArray getCorrespByMonth(String token, String Department, String User, String Year, String category, String fromDate, String toDate)
    throws Exception
  {
    String Query = null;
    JSONArray jArr = null;
    JSONObject jOb = null;
    DBUtil dbUtil = null;
    ResultSet rs = null;
    try
    {
      jArr = new JSONArray();
      dbUtil = new DBUtil("CTS");
      Query = getFilterForReportByMonth(token, Department, User, Year, category, fromDate, toDate);
      rs = dbUtil.execQuery(Query);
      while (rs.next())
      {
        jOb = new JSONObject();
        String count = rs.getString("CNT");
        String status = rs.getString("MONTH");
        status = clsStaticData.transKeyWord(status, CurrentESSession.getPreferedUserLanguage());
        jOb.put("value", count);
        jOb.put("label", status);
        jArr.put(jOb);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      dbUtil.close();
      rs.close();
    }
    return jArr;
  }
  
  public JSONArray getCorrespByOverdueDocuments(String token, String Department, String User, String category, String fromDate, String toDate)
    throws Exception
  {
    String Query = null;
    JSONArray jArr = null;
    JSONObject jOb = null;
    DBUtil dbUtil = null;
    CTSCService ctscService = null;
    ResultSet rs = null;
    try
    {
      jArr = new JSONArray();
      ctscService = (CTSCService)clsStaticData.getService("cts");
      dbUtil = new DBUtil(ctscService.getDBName());
      
      Query = getFilterForReportByOverdueDocuments(token, Department, User, category, fromDate, toDate);
      rs = dbUtil.execQuery(Query);
      while (rs.next())
      {
        jOb = new JSONObject();
        String count = rs.getString("CNT");
        String status = rs.getString("STATE");
        status = clsStaticData.transKeyWord(status, CurrentESSession.getPreferedUserLanguage());
        jOb.put("value", count);
        jOb.put("label", status);
        jArr.put(jOb);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      dbUtil.close();
      rs.close();
    }
    return jArr;
  }
  
  public JSONArray getCorrespByOverdueTransfers(String token, String type, String Department, String User, String category, String fromDate, String toDate)
    throws Exception
  {
    String Query = null;
    JSONArray jArr = null;
    JSONObject jOb = null;
    DBUtil dbUtil = null;
    CTSCService ctscService = null;
    ResultSet rs = null;
    try
    {
      jArr = new JSONArray();
      ctscService = (CTSCService)clsStaticData.getService("cts");
      dbUtil = new DBUtil(ctscService.getDBName());
      
      Query = getFilterForReportByOverdueTransfers(token, type, dbUtil.getJDBCDriverInfo().getDBType().getType(), Department, User, category, fromDate, toDate);
      
      rs = dbUtil.execQuery(Query);
      while (rs.next())
      {
        jOb = new JSONObject();
        String count = rs.getString("CNT");
        String status = rs.getString("STATE");
        status = clsStaticData.transKeyWord(status, CurrentESSession.getPreferedUserLanguage());
        jOb.put("value", count);
        jOb.put("label", status);
        jArr.put(jOb);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      dbUtil.close();
      rs.close();
    }
    return jArr;
  }
  
  public static String getFilterDelegation(String userId, String parentName, String nodeName, String delegatedDepartment)
  {
    String token = "";
    try
    {
      token = CoreDao.getUserByDkey(Long.valueOf(token)).getUsercode();
    }
    catch (Exception e)
    {
      token = userId;
    }
    String filter = "";
    if (!parentName.equalsIgnoreCase("all")) {
      filter = filter + "TYPE = '" + parentName + "' and ";
    }
    try
    {
    	switch(nodeName)
		{
		case "Created":
			filter +=FolderTransfer.Table.TRANSFER_STATUS+" = '"+nodeName+"'"
					+ " and "+FolderTransfer.Table.TRANSFER_FROM_DEPT+" = '"+delegatedDepartment+"' "
					+ " and "+FolderTransfer.Table.TRANSFER_FROM+" = '"+token+"'";
			break;
		case "Inbox":
			filter +=FolderTransfer.Table.TRANSFER_STATUS+" = '"+nodeName+"'"
					+ " and (("+FolderTransfer.Table.TRANSFER_TO+" = '"+token+"' "
					+ " and COALESCE(privacy,'0') <= '"+CurrentCTSPreferences.getMaxUserPrivacyDelegation(token,delegatedDepartment)+"') "
					+ " or ("+CurrentCTSPreferences.getUserDefaultDepartmentPrivacy(token,delegatedDepartment)+")) ";
			break;
		case "Sent":
			filter +=FolderTransfer.Table.TRANSFER_FROM+" = '"+token+"'"
					+ " and "+FolderTransfer.Table.TRANSFER_FROM_DEPT+" in ('"+delegatedDepartment+"')"
					+ " and ("+FolderTransfer.Table.TRANSFER_TO+" not in ('"+token+"')"
					+ " or "+FolderTransfer.Table.TRANSFER_TO+" is null) "
					+ " and "+FolderTransfer.Table.TRANSFER_STATUS+" not in ('Deactivated')";
			break;
		case "Closed":
			filter +=FolderTransfer.Table.TRANSFER_STATUS+" = '"+nodeName+"'"
					+"and "+FolderTransfer.Table.CLOSEDBY_ID+"= '"+userId+"'"
					+ " and ("+CurrentCTSPreferences.getUserDepartmentPrivacy(token,delegatedDepartment)+")";
			break;
		}
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return filter;
  }
  
  private static String generateFilterForReportByCorrBAMSql(String filter, String Categ, String fromDateString, String toDateString, String currentDep, String currentUser)
  {
    filter = 
    

      filter + "select (select count(1) cnt from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + currentUser + "'" + " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " in ('" + currentDep + "') )) ";
    if (!Categ.equalsIgnoreCase("")) {
      filter = filter + " and  type = '" + Categ + "' ";
    }
    if (!fromDateString.equalsIgnoreCase("")) {
      filter = filter + " and  convert(Datetime,CREATION_DATE,103)  BETWEEN convert(Datetime,'" + fromDateString + "',103)  AND convert(Datetime,'" + toDateString + "' ,103)  ";
    }
    filter = filter + "  AND UPPER(transfer_status) = UPPER('Created') ";
    
    filter = filter + " AND TRANSFER_TYPE LIKE 'TO' ";
    
    filter = filter + " ) cnt,'Created' TYPE  union  ";
    
    filter = filter + "select (select count(1) cnt from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + 
    
      currentUser + "'" + 
      " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " in ('" + currentDep + "') )) ";
    if (!Categ.equalsIgnoreCase("")) {
      filter = filter + " and  type = '" + Categ + "' ";
    }
    if (!fromDateString.equalsIgnoreCase("")) {
      filter = filter + " and  convert(Datetime,CREATION_DATE,103)  BETWEEN convert(Datetime,'" + fromDateString + "',103)  AND convert(Datetime,'" + toDateString + "' ,103)  ";
    }
    filter = filter + "  AND UPPER(transfer_status) = UPPER('Inbox') ";
    
    filter = filter + " AND TRANSFER_TYPE LIKE 'TO' ";
    
    filter = filter + " ) cnt,'Inbox' TYPE  union  ";
    

    filter = filter + "select (select count(1) cnt from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + 
    
      currentUser + "'" + 
      " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " in ('" + currentDep + "') )) ";
    if (!Categ.equalsIgnoreCase("")) {
      filter = filter + " and  type = '" + Categ + "' ";
    }
    if (!fromDateString.equalsIgnoreCase("")) {
      filter = filter + " and  convert(Datetime,CREATION_DATE,103)  BETWEEN convert(Datetime,'" + fromDateString + "',103)  AND convert(Datetime,'" + toDateString + "' ,103)  ";
    }
    filter = filter + "  AND UPPER(transfer_status) = UPPER('Closed') ";
    
    filter = filter + " AND TRANSFER_TYPE LIKE 'TO' ";
    
    filter = filter + " ) cnt,'Closed' TYPE  ";
    return filter;
  }
  
  private static String generateFilterForReportByCorrBAMOracle(String filter, String Categ, String fromDateString, String toDateString, String currentDep, String currentUser)
  {
    filter = 
    

      filter + "select (select count(1) cnt from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + currentUser + "'" + " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " in ('" + currentDep + "') )) ";
    if (!Categ.equalsIgnoreCase("")) {
      filter = filter + " and  type = '" + Categ + "' ";
    }
    if (!fromDateString.equalsIgnoreCase("")) {
      filter = filter + " and TO_DATE(CREATION_DATE,'DD/MM/YYYY') BETWEEN TO_DATE('" + fromDateString + "','DD/MM/YYYY') AND TO_DATE('" + toDateString + "','DD/MM/YYYY') ";
    }
    filter = filter + "  AND UPPER(transfer_status) IN UPPER('Created') ";
    
    filter = filter + " AND TRANSFER_TYPE LIKE 'TO' ";
    
    filter = filter + " ) cnt,'Incoming' TYPE from dual union  ";
    
    filter = filter + "select (select count(1) cnt from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + 
    
      currentUser + "'" + 
      " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " in ('" + currentDep + "') )) ";
    if (!Categ.equalsIgnoreCase("")) {
      filter = filter + " and  type = '" + Categ + "' ";
    }
    if (!fromDateString.equalsIgnoreCase("")) {
      filter = filter + " and TO_DATE(CREATION_DATE,'DD/MM/YYYY') BETWEEN TO_DATE('" + fromDateString + "','DD/MM/YYYY') AND TO_DATE('" + toDateString + "','DD/MM/YYYY') ";
    }
    filter = filter + "  AND UPPER(transfer_status) IN UPPER('Inbox') ";
    
    filter = filter + " AND TRANSFER_TYPE LIKE 'TO' ";
    
    filter = filter + " ) cnt,'Outgoing' TYPE from dual union  ";
    

    filter = filter + "select (select count(1) cnt from CTS_FOLDER_TRANSFER where ( TRANSFER_TO = '" + 
    
      currentUser + "'" + 
      " or (" + "TRANSFER_TO" + " is null and " + "TRANSFER_TO_DEPT" + " in ('" + currentDep + "') )) ";
    if (!Categ.equalsIgnoreCase("")) {
      filter = filter + " and  type = '" + Categ + "' ";
    }
    if (!fromDateString.equalsIgnoreCase("")) {
      filter = filter + " and TO_DATE(CREATION_DATE,'DD/MM/YYYY') BETWEEN TO_DATE('" + fromDateString + "','DD/MM/YYYY') AND TO_DATE('" + toDateString + "','DD/MM/YYYY') ";
    }
    filter = filter + "  AND UPPER(transfer_status) IN UPPER('Closed') ";
    
    filter = filter + " AND TRANSFER_TYPE LIKE 'TO' ";
    
    filter = filter + " ) cnt,'Internal' TYPE from dual ";
    return filter;
  }
}
