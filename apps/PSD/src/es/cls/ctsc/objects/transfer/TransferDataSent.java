package es.cls.ctsc.objects.transfer;

import java.io.File;
import java.net.URLDecoder;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;
import java.util.List;

import org.jdom.Element;

//import es.cls.control.impl.ControlDateHijri;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.control.impl.ControlDateHijri;
import es.cls.core.db.ModifyFcts;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESSimpleDateFormat;
import es.cls.coreext.definitions.DBObject;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.AttachementHide;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.CTSGroupDetails;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.TransferHistory;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.objects.transfer.Recepient.ActorType;
import es.cls.ctsc.objects.transfer.Recepient.TransferType;
import es.cls.doc.ESDocParams;
import es.cls.fld.Folder;

public class TransferDataSent {

	private ArrayList<Recepient> arrRecepient;

	private ArrayList<String> arratt;
	private ArrayList<String> arrHideAtt;
	private String purpose;
	private Date duedate;
	private String hijriduedate;
	private String priority;
	private String subject;
	private String notes;
	private Transfer parentTransfer;
	private String folderID;
	private String delegateFor;
	private Hashtable<DBObject, ESDocParams> htAttachements=null;
	private String directResponsibleId;
	  private String deliveryTypeId;
	  private String physicalRecipientId;
	  private String attachmentNb;
	  private String fileNb;
	  private String physicPaper;
	  private String originaldocs ;

	public TransferDataSent(Folder folder, String purpose, String subject, String notes) {
		this.arrRecepient = new ArrayList<Recepient>();
		arrRecepient.add(new Recepient(ActorType.USER, CurrentESSession.getUserCode(), TransferType.TO));
		this.arratt = new ArrayList<String>();
		this.arrHideAtt = new ArrayList<String>();
		this.purpose = purpose;
		this.duedate = null;
		this.hijriduedate = null;
		this.priority = "1";
		this.subject = subject;
		this.notes = notes;
		this.parentTransfer = null;
		this.folderID = folder.getId();
		this.delegateFor = "";
	}

	public TransferDataSent(Transfer parentTransfer, String xml) throws Exception {
		this(parentTransfer, ESATools.xmlStringToJDOM(xml, true));
	}
	
	public void setDelegateFor(String delegate){
		this.delegateFor = delegate;
	}
	public TransferDataSent(String toDepartement,Transfer parentTransfer) throws Exception
	{
		this.arrRecepient = new ArrayList<Recepient>();
        this.arrRecepient.add(new Recepient(ActorType.ROLE, toDepartement, TransferType.TO));
    	this.arratt = new ArrayList<String>();
		this.arrHideAtt = new ArrayList<String>();
        this.priority = "1";
        this.parentTransfer = parentTransfer;
        this.folderID = parentTransfer.getFolderID();
        this.delegateFor = "";
    }
	
	public TransferDataSent(Transfer parentTransfer, ArrayList<Recepient> arrRecepient, String purpose, String subject, String notes) throws Exception {
		String folderId = parentTransfer.getFolderID();
		Correspondence corr = new Correspondence(folderId);
		String CorrDueDate = corr.getAttribute("FOLDER_DUEDATE").toString();
		this.arrRecepient = arrRecepient;
		this.arratt = new ArrayList<String>();
		this.arrHideAtt = new ArrayList<String>();
		this.purpose = purpose;
		this.duedate = CTSUtilities.converStringDate(CorrDueDate); 
		this.priority = "1";
		this.subject = subject;
		this.notes = notes;
		this.parentTransfer = parentTransfer;
		this.folderID = parentTransfer.getFolderID();
		this.delegateFor = "";
	}
	
	public TransferDataSent(Transfer parentTransfer, ArrayList<Recepient> arrRecepient, String purpose, String priority, String subject, String notes, String duedate,String documentId, Integer privateInt,String DirectResponsibleId,String DeliveryTypeId,String PhysicalRecipientId,String AttachmentNb,String FileNb,String physicPaper ,String originaldocs) throws Exception {
		this.arrRecepient = arrRecepient;
		this.arratt = new ArrayList<String>();
		this.arrHideAtt = new ArrayList<String>();
		this.purpose = purpose;
//		ESSimpleDateFormat sdf = new ESSimpleDateFormat("dd/mm/yyyy");
//		this.duedate = sdf.parse(duedate); 
		this.duedate = CTSUtilities.converStringDate(duedate); 
		this.hijriduedate = PSDManager.convertDateToHijri(duedate); 
		this.priority = priority;
		this.subject = subject;
		this.notes = notes;
		this.parentTransfer = parentTransfer;
		this.folderID = documentId;
		this.delegateFor = "";
		this.directResponsibleId = DirectResponsibleId;
		  this.deliveryTypeId = DeliveryTypeId;
		  this.physicalRecipientId = PhysicalRecipientId;
		  this.attachmentNb = AttachmentNb;
		  this.fileNb = FileNb;
		  this.physicPaper = physicPaper;
		  this.originaldocs = originaldocs;
	}
	

	public TransferDataSent(Transfer parentTransfer, Element xml) throws Exception {
		if (xml == null || xml.getChildren().size() == 0) {
			throw new Exception("Invalid xml data");
		}
		this.parentTransfer = parentTransfer;
		this.folderID = parentTransfer.getFolderID();

		arrRecepient = new ArrayList<Recepient>();
		Element eltTo = xml.getChild("TO");
		List<Element> lstTo = eltTo.getChildren();
		String groupeId;
		Object entityType;
		String recepientName;
		String entityId;
		Element recepient = null;
		for (Element e : lstTo) 
		{
			String Groupe = String.valueOf(e.getName().equals("GROUP"));
			if(Groupe.equals("true"))
			{
				groupeId = e.getAttribute("DKEY").getValue();
				CTSGroupDetails groupeDetails = new CTSGroupDetails();
				ObjectList<CTSGroupDetails> groupDetailsList = groupeDetails.getGroupDetails(groupeId);
				for(int i=0;i<groupDetailsList.size();i++)
				{
					entityType = groupDetailsList.get(i).getAttribute("ENTITY_TYPE");
					entityId  = (String) groupDetailsList.get(i).getAttribute("ENTITY_ID");
					if(entityType.equals("1"))
					{
						recepientName = "ROLE";
						recepient = new Element(recepientName);
						RoleAPI rapi = new RoleAPI(Long.parseLong(entityId));
						recepient.setAttribute("DKEY",entityId);
						recepient.setText(rapi.getRole().getRoleName());
					}
					else
					{
						recepientName = "USER";
						recepient = new Element(recepientName);
						UserAPI uapi = new UserAPI(Long.parseLong(entityId));
						recepient.setAttribute("DKEY",entityId);
						recepient.setText(uapi.getUser().getUserCode());
					}
					arrRecepient.add(new Recepient(recepient, TransferType.TO));
				}
				
			}
			else
			{
				arrRecepient.add(new Recepient(e, TransferType.TO));	
			}
		}
		
		Element eltCc = xml.getChild("CC");
		List<Element> lstCc = eltCc.getChildren();
		for (Element e : lstCc) 
		{
			String Groupe = String.valueOf(e.getName().equals("GROUPE"));
			if(Groupe.equals("true"))
			{
				groupeId = e.getAttribute("DKEY").getValue();
				CTSGroupDetails groupeDetails = new CTSGroupDetails();
				ObjectList<CTSGroupDetails> groupDetailsList = groupeDetails.getGroupDetails(groupeId);
				for(int i=0;i<groupDetailsList.size();i++)
				{
					entityType = groupDetailsList.get(i).getAttribute("ENTITY_TYPE");
					entityId  = (String) groupDetailsList.get(i).getAttribute("ENTITY_ID");
					if(entityType.equals("1"))
					{
						recepientName = "ROLE";
						recepient = new Element(recepientName);
						RoleAPI rapi = new RoleAPI(Long.parseLong(entityId));
						recepient.setAttribute("DKEY",entityId);
						recepient.setText(rapi.getRole().getRoleName());
					}
					else
					{
						recepientName = "USER";
						recepient = new Element(recepientName);
						UserAPI uapi = new UserAPI(Long.parseLong(entityId));
						recepient.setAttribute("DKEY",entityId);
						recepient.setText(uapi.getUser().getUserCode());
					}
					arrRecepient.add(new Recepient(recepient, TransferType.CC));
				}
			
		  }
		 else
		  {
			arrRecepient.add(new Recepient(e, TransferType.CC));
		  }
		}
		arratt = new ArrayList<String>();
		Element eltAtt = xml.getChild("ATTS");
		List<Element> lstAtt = eltAtt.getChildren();
		for (Element e : lstAtt) {
			arratt.add(clsStaticData.getContextPath() + "/" + e.getTextTrim());
		}
		
		
		arrHideAtt = new ArrayList<String>();
		Element eltHideAtt = xml.getChild("HIDEATTS");
		List<Element> lstHideAtt = eltHideAtt.getChildren();
		for (Element he : lstHideAtt) {
			arrHideAtt.add(he.getTextTrim());
		}

		purpose = xml.getChildTextTrim("PURPOSE");
		if (purpose == null || purpose.length() == 0) {
			throw new Exception("purpose is empty");
		}
		priority = xml.getChildTextTrim("PRIORITY");
		if (priority == null || priority.length() == 0) {
			throw new Exception("priority is empty");
		}
		subject = xml.getChildTextTrim("SUBJECT");
		/*if (subject == null || subject.length() == 0) {
			throw new Exception("Subject is empty");
		}*/
		notes = xml.getChildTextTrim("NOTES");

		String strduedate = xml.getChildTextTrim("DUEDATE");
		if (strduedate != null && strduedate.length() > 0) {
			String strTime = xml.getChildTextTrim("DUETIME");
			ESSimpleDateFormat sdf = new ESSimpleDateFormat("yyyyMMdd");
			if (strTime != null && strTime.length() > 0) {
				strduedate += strTime;
				sdf = new ESSimpleDateFormat("yyyyMMddHHmm");
			}
			duedate = sdf.parse(strduedate);

		} else {
			Correspondence corr = new Correspondence(this.folderID);
			String CorrDueDate = corr.getAttribute("FOLDER_DUEDATE").toString();
			duedate = CTSUtilities.converStringDate(CorrDueDate); 
		}
		
		hijriduedate = xml.getChildTextTrim("HIJRIDUEDATE");
		if (hijriduedate == null || hijriduedate.length() == 0) {
			throw new Exception("Hijri due date is empty");
		}

	}

	/*public ObjectList<Transfer> createTransfers() throws Exception
	{
		return createTransfers(CurrentCTSPreferences.getCtsUser(), CurrentCTSPreferences.getUserDepartement());
	}*/

	public ObjectList<Transfer> createTransfers(String user, String dept, String transferAsCopy,String physicPaper) throws Exception {
		//DBPool pool = null;
		
		user = URLDecoder.decode(user, "UTF-8");
		dept = URLDecoder.decode(dept, "UTF-8");
		long lBegin = System.currentTimeMillis();
        ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
        ModifyFcts modify = new ModifyFcts(arrerr);
		Date sysdate = new Date();
		ObjectList<Transfer> ret = new ObjectList<Transfer>();
		String createdTransferId = null;
		htAttachements= new Hashtable<DBObject, ESDocParams>();
		
		Transfer transfer = null;
		try {
			//pool = new DBPool();
			for (Recepient a : arrRecepient) {
				String toUser = "";
				String toDepartment = "";
				String transferType="";
				//if(a.getTransferType().equals(TransferType.CC)){}
				if(parentTransfer != null){
					FolderTransfer folderTransfer = new FolderTransfer().getFolderTransferFromTrans(parentTransfer.getID());
					 transferType= folderTransfer.getStringAttribute(FolderTransfer.Table.TYPE, "");
					}
//				if(transferType.equalsIgnoreCase("outgoing"))
//				{
				switch (a.getType()) {
				case ROLE:
					toDepartment = a.getCode();
					break;
				case USER:
					toUser = a.getCode();
					toDepartment = CurrentESSession.getAttributeString("ctsDepartment", "");
					break;
				default:
					break;
				}
				
				String isExternal  = a.getIsExternal() == "1"?"1":"0";
				transfer = dispatchTransfer(/*pool*/modify, toUser, toDepartment, a.getTransferType(), parentTransfer != null ? "Inbox" : "Created", user, dept,parentTransfer != null ?parentTransfer.getID():"", false,isExternal,physicPaper);
				createdTransferId = transfer.getID();
				ret.add(transfer);
//			}
			if (parentTransfer != null) {
				parentTransfer.generateReferenceNumber(modify);
				if (transferAsCopy.equalsIgnoreCase("yes")) {
					parentTransfer.setAttribute(Transfer.Table.TRANSFER_STATUS, "Closed");
				}
				//				parentTransfer.setAttribute(Transfer.Table.TRANSFER_TO, user);
				parentTransfer.save(modify);
				
				TransferHistory th = new TransferHistory();
				th.setAttribute(TransferHistory.Table.FOLD_ID, parentTransfer.getFolderID());
				th.setAttribute(TransferHistory.Table.TRANSFER_ID, parentTransfer.getAttribute(Transfer.Table.DKEY));
				th.setAttribute(TransferHistory.Table.TRANSFER_PRIORITY, parentTransfer.getAttribute(Transfer.Table.TRANSFER_PRIORITY));
				th.setAttribute(TransferHistory.Table.TRANSFER_STATUS, parentTransfer.getAttribute(Transfer.Table.TRANSFER_STATUS));
				th.setAttribute(TransferHistory.Table.TRANSFER_TYPE, parentTransfer.getAttribute(Transfer.Table.TRANSFER_TYPE));
				th.setAttribute(TransferHistory.Table.TRANSFER_FROM_DEPT, parentTransfer.getAttribute(Transfer.Table.TRANSFER_FROM_DEPT));
				th.setAttribute(TransferHistory.Table.TRANSFER_TO, parentTransfer.getAttribute(Transfer.Table.TRANSFER_TO));
				th.setAttribute(TransferHistory.Table.TRANSFER_TO_DEPT, parentTransfer.getAttribute(Transfer.Table.TRANSFER_TO_DEPT));
				th.setAttribute(TransferHistory.Table.TRANSFER_BY, user);
				th.setAttribute(TransferHistory.Table.TRANSFER_DATE, sysdate);
				th.setAttribute(TransferHistory.Table.TRANSFER_FROM, user);
				if (!CurrentESSession.getUserCode().equals(user)) {
					th.setAttribute(TransferHistory.Table.DELEGATE_FOR, CurrentESSession.getUserCode());
				}
				th.save(modify);
				
//				// do the attachment on the current transfer
//				for (String att : arratt) {
//					Attachment obj = new Attachment();
//					obj.setAttribute(Attachment.Table.FOLDERID, parentTransfer.getFolderID());
//					//obj.setAttribute(Attachment.Table.TRANSFERID, parentTransfer.getID());
//					obj.setAttribute(Attachment.Table.TRANSFERID, createdTransferId);
//					obj.setAttribute(Attachment.Table.ATTACH_TYPE, "A");
//					obj.save();
//					ESDocParams docparams = new ESDocParams(new File(att));
//					obj.attach(docparams);
//
//				}
			}
			
			if(!arrHideAtt.isEmpty())
			{
				for (String hideAtt : arrHideAtt) {
					AttachementHide ah = new AttachementHide();
					ah.setAttribute(AttachementHide.Table.FOLDER_ID, parentTransfer.getFolderID());
					ah.setAttribute(AttachementHide.Table.TRANSFER_ID, createdTransferId);
					ah.setAttribute(AttachementHide.Table.ATTACHEMENT_ID, hideAtt);
					ah.setAttribute(AttachementHide.Table.CREATION_DATE, sysdate);
					ah.setAttribute(AttachementHide.Table.CREATED_BY, user);
					ah.save(modify);
				}
			}
			
			ArrayList<ArrayList<String>> errorMessages = modify.getErrorMessages();
	        if(errorMessages.size() == 0)
	        {
	        	//pool.commit();
				modify.commitDBUtilPool();
				/*String delegate = delegateFor;
				transfer.setAttribute(Transfer.Table.DELEGATE_FOR, delegate);*/
				transfer.save();
				doAttachementJob();
	            long lEnd = System.currentTimeMillis();
	            modify.doJobOnCommit(lEnd - lBegin);
	        }
	        else
	        {
	        	throw new Exception("An error ocurred while transfering the document");
	        }
			
		}} catch (Exception e) {
			//DBPool.rollback(pool);
			modify.rollBackDBUtilPool();
			throw e;
		} finally {
			//DBPool.close(pool);
			modify.closeDBUtilPool();
		}
		return ret;
	}

	private void doAttachementJob() throws Exception {
		if (htAttachements != null && htAttachements.size() > 0) {
			for (DBObject obj : htAttachements.keySet()) {
				ESDocParams docParam = htAttachements.get(obj);
				obj.attach(docParam);
			}
		}

	}

	

	private Transfer dispatchTransfer(/*DBPool pool*/ModifyFcts modify, String toUser, String toDepartment, TransferType type, String inboxName, String user, String dept,String parentTransferID, boolean isTablet,String isExternal ,String physicalPaper) throws Exception {
		Date 	 sysdate 		   = new Date();
		Transfer t 				   = new Transfer();
		
		RoleAPI fromDept = new RoleAPI(dept);
		String userKey="";
		t.setAttribute(Transfer.Table.FOLD_ID, folderID);
		t.setAttribute(Transfer.Table.TRANSFER_FROM, user/*CurrentESSession.getUserCode()*/);
		t.setAttribute(Transfer.Table.TRANSFER_TO, toUser);
		t.setAttribute(Transfer.Table.PARENT_TRANSFER, parentTransferID);
		DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
		Calendar cal = Calendar.getInstance();
		
		t.setAttribute(Transfer.Table.TRANSFER_DATE, sysdate);
		t.setAttribute(Transfer.Table.TRANSFER_TIME, dateFormat.format(cal.getTime()));
		t.setAttribute(Transfer.Table.TRANSFER_HIJRI_DATE, PSDManager.getHijriDate(sysdate, "dd-mm-yyyy"));
		t.setAttribute(Transfer.Table.TRANSFER_NOTE, notes);
		t.setAttribute(Transfer.Table.TRANSFER_PRIORITY, priority);
		t.setAttribute(Transfer.Table.TRANSFER_TYPE, type);
		t.setAttribute(Transfer.Table.TRANSFER_BY, user);
		t.setAttribute(Transfer.Table.IS_ELECTRONIC, physicalPaper);
		if (!CurrentESSession.getUserCode().equals(user) && !isTablet) {
			t.setAttribute(Transfer.Table.DELEGATE_FOR, CurrentESSession.getUserCode());
		}
		t.setAttribute("ISEXTERNAL", isExternal);
		t.setAttribute(Transfer.Table.IS_NEW, "1");
		 if(!isExternal.equalsIgnoreCase("1") && !toDepartment.trim().equalsIgnoreCase("")) {
			 RoleAPI toDept = new RoleAPI(toDepartment);
			    t.setAttribute("TRANSFER_TO_DEPT_ID", Long.toString(toDept.getRole().getRoleID()));
			    t.setAttribute("TRANSFER_TO_BRANCH_ID", Long.toString(toDept.getRole().getsRoleBranchID()));
			    t.setAttribute(Transfer.Table.TRANSFER_STATUS, inboxName);
			    }else {
			    	t.setAttribute("TRANSFER_TO_DEPT_ID", toDepartment);
			    	t.setAttribute("TRANSFER_TO_BRANCH_ID",0);
			    	t.setAttribute(Transfer.Table.TRANSFER_STATUS, "Closed");
//			        Correspondence.completeMainCorrespondence(folderID);
			    }
		 t.setAttribute("TRANSFER_FROM_ID", CurrentESSession.getAttributeString("userkey", ""));
		   if( toUser.length()!=0) {
		    	 UserAPI user2= new UserAPI(toUser);
				  userKey=String.valueOf(user2.getUser().getUserID());
				  t.setAttribute("TRANSFER_TO_ID", userKey);
			  }
		/*//MBA
		 t.setAttribute("TRANSFER_FROM_ID", CurrentESSession.getAttributeString("ctsUserId", ""));
		    if( !"".equals(toUser))
		    {
		    	 t.setAttribute("TRANSFER_TO_ID", new UserAPI(toUser).getUser().getUserID());
		    }
		    t.setAttribute("TRANSFER_FROM_DEPT_ID", Long.toString(new RoleAPI(dept).getRole().getRoleID()));
		    if(toDepartment !=null && toDepartment != "")
		    {
		    	t.setAttribute("TRANSFER_TO_DEPT_ID", Long.toString(new RoleAPI(toDepartment).getRole().getRoleID()));
		    }
		    */
		    
		    
		    
		
		t.setAttribute(Transfer.Table.TRANSFER_FROM_DEPT, dept);
		t.setAttribute(Transfer.Table.TRANSFER_FROM_DEPT_ID,Long.toString(fromDept.getRole().getRoleID()));
		t.setAttribute("TRANSFER_FROM_BRANCH_ID", Long.toString(fromDept.getRole().getsRoleBranchID()));
		t.setAttribute(Transfer.Table.TRANSFER_TO_DEPT, toDepartment);
		t.setAttribute(Transfer.Table.TRANSFER_SUBJECT, subject);
		if (duedate != null) {
			t.setAttribute(Transfer.Table.DUEDATE, duedate);
		}
		if (hijriduedate != null) {
			hijriduedate = hijriduedate.replace("/", "-");
			t.setAttribute(Transfer.Table.DUEDATE_HIJRI, hijriduedate);
		}
		
		t.setAttribute(Transfer.Table.TRANSFER_PURPOSE, purpose);
		
		if(this.deliveryTypeId != null && !this.deliveryTypeId.isEmpty())
	    {
	    	t.setAttribute("DELIVERY_TYPE", Integer.parseInt(this.deliveryTypeId));
	    }
	    if(this.physicalRecipientId != null && !this.physicalRecipientId.isEmpty())
	    {
	    	t.setAttribute("PHYSICAL_RECIPIENT", Integer.parseInt(this.physicalRecipientId));
	    }
	    if(this.directResponsibleId != null && !this.directResponsibleId.isEmpty())
	    {
	    	t.setAttribute("DIRECT_RESPONSIBLE", Integer.parseInt(this.directResponsibleId));
	    }
	    
	    t.setAttribute("FILE_NUM", this.fileNb);
	    t.setAttribute("ATTACHMENT_NUM", this.attachmentNb);
		//t.save(pool);
		t.save(modify);
		
		// save history
		TransferHistory th = new TransferHistory();
		th.setAttribute(TransferHistory.Table.FOLD_ID, t.getAttribute(Transfer.Table.FOLD_ID));
		th.setAttribute(TransferHistory.Table.TRANSFER_ID, t.getID());
		th.setAttribute(TransferHistory.Table.TRANSFER_PRIORITY, priority);
		th.setAttribute(TransferHistory.Table.TRANSFER_STATUS, inboxName);
		th.setAttribute(TransferHistory.Table.TRANSFER_TYPE, type);
		th.setAttribute(TransferHistory.Table.TRANSFER_FROM_DEPT, dept);
		th.setAttribute(TransferHistory.Table.TRANSFER_TO, toUser);
		th.setAttribute(TransferHistory.Table.TRANSFER_TO_DEPT, toDepartment);
		th.setAttribute(TransferHistory.Table.TRANSFER_BY, user);
		th.setAttribute(TransferHistory.Table.TRANSFER_PARENT, parentTransferID);
		th.setAttribute(TransferHistory.Table.TRANSFER_DATE, sysdate);
		th.setAttribute(TransferHistory.Table.TRANSFER_FROM, user);
		if (!CurrentESSession.getUserCode().equals(user)) {
			th.setAttribute(TransferHistory.Table.DELEGATE_FOR, CurrentESSession.getUserCode());
		}
		//th.save(pool);
		th.save(modify);
		
		// do the attachment on the current transfer
		for (String att : arratt) {
			Attachment obj = new Attachment();
			obj.setAttribute(Attachment.Table.FOLDERID, parentTransfer.getFolderID());
			//obj.setAttribute(Attachment.Table.TRANSFERID, parentTransfer.getID());
			obj.setAttribute(Attachment.Table.TRANSFERID, t.getID());
			obj.setAttribute(Attachment.Table.ATTACH_TYPE, "A");
			obj.setAttribute(Attachment.Table.ATTACH_OWNER, user);
			obj.save(modify);
			ESDocParams docparams = new ESDocParams(new File(att));
			htAttachements.put(obj, docparams);
			

		}
		
		return t;
	}

	public ObjectList<Transfer> createTransfersTablet(String user, String dept) throws Exception {
		//DBPool pool = null;
		long lBegin = System.currentTimeMillis();
        ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
        ModifyFcts modify = new ModifyFcts(arrerr);
		Date sysdate = new Date();
		ObjectList<Transfer> ret = new ObjectList<Transfer>();
		String createdTransferId = null;
		htAttachements= new Hashtable<DBObject, ESDocParams>();
		try {
			//pool = new DBPool();
			for (Recepient a : arrRecepient) {
				String toUser = "";
				String toDepartment = "";
				switch (a.getType()) {
				case ROLE:
					toDepartment = a.getCode();
					break;
				case USER:
					toUser = a.getCode();
					break;
				default:
					break;
				}
				String isExternal  = a.getIsExternal() == "1"?"1":"0";
				Transfer transfer = dispatchTransfer(/*pool*/modify, toUser, toDepartment, a.getTransferType(), parentTransfer != null ? "Inbox" : "Created", user, dept,parentTransfer != null ?parentTransfer.getID():"", true,isExternal , null);
				createdTransferId = transfer.getID();
				ret.add(transfer);
			}
			if (parentTransfer != null) {
				parentTransfer.generateReferenceNumber(modify);
//				parentTransfer.setAttribute(Transfer.Table.TRANSFER_STATUS, "Closed");
				/*parentTransfer.setAttribute(Transfer.Table.TRANSFER_TO, user);*/
				parentTransfer.save(modify);
				
				TransferHistory th = new TransferHistory();
				th.setAttribute(TransferHistory.Table.FOLD_ID, parentTransfer.getFolderID());
				th.setAttribute(TransferHistory.Table.TRANSFER_ID, parentTransfer.getAttribute(Transfer.Table.DKEY));
				th.setAttribute(TransferHistory.Table.TRANSFER_PRIORITY, parentTransfer.getAttribute(Transfer.Table.TRANSFER_PRIORITY));
				th.setAttribute(TransferHistory.Table.TRANSFER_STATUS, parentTransfer.getAttribute(Transfer.Table.TRANSFER_STATUS));
				th.setAttribute(TransferHistory.Table.TRANSFER_TYPE, parentTransfer.getAttribute(Transfer.Table.TRANSFER_TYPE));
				th.setAttribute(TransferHistory.Table.TRANSFER_FROM_DEPT, parentTransfer.getAttribute(Transfer.Table.TRANSFER_FROM_DEPT));
				th.setAttribute(TransferHistory.Table.TRANSFER_TO, parentTransfer.getAttribute(Transfer.Table.TRANSFER_TO));
				th.setAttribute(TransferHistory.Table.TRANSFER_TO_DEPT, parentTransfer.getAttribute(Transfer.Table.TRANSFER_TO_DEPT));
				th.setAttribute(TransferHistory.Table.TRANSFER_BY,user);
				th.setAttribute(TransferHistory.Table.TRANSFER_DATE, sysdate);
				th.setAttribute(TransferHistory.Table.TRANSFER_FROM, user);
				th.save(modify);
			}
			
			if(!arrHideAtt.isEmpty())
			{
				for (String hideAtt : arrHideAtt) {
					AttachementHide ah = new AttachementHide();
					ah.setAttribute(AttachementHide.Table.FOLDER_ID, parentTransfer.getFolderID());
					ah.setAttribute(AttachementHide.Table.TRANSFER_ID, createdTransferId);
					ah.setAttribute(AttachementHide.Table.ATTACHEMENT_ID, hideAtt);
					ah.setAttribute(AttachementHide.Table.CREATION_DATE, sysdate);
					ah.setAttribute(AttachementHide.Table.CREATED_BY, user);
					ah.save(modify);
				}
			}
			//pool.commit();
			modify.commitDBUtilPool();
			doAttachementJob();
            long lEnd = System.currentTimeMillis();
            modify.doJobOnCommit(lEnd - lBegin);
		} catch (Exception e) {
			//DBPool.rollback(pool);
			modify.rollBackDBUtilPool();
			throw e;
		} finally {
			//DBPool.close(pool);
			modify.closeDBUtilPool();
		}
		return ret;
	}
}
