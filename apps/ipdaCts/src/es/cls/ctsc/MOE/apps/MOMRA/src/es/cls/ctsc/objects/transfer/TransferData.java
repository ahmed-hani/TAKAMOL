package es.cls.ctsc.MOE.apps.MOMRA.src.es.cls.ctsc.objects.transfer;

import java.io.File;
import java.net.URLDecoder;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;
import java.util.List;
import java.util.Vector;

import org.apache.commons.lang.StringUtils;
import org.jdom.Element;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.ModifyFcts;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESSimpleDateFormat;
import es.cls.coreext.definitions.DBObject;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.objects.AttachementHide;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.CTSGroupDetails;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.TransferHistory;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.doc.ESDocParams;
import es.cls.fld.Folder;

public class TransferData {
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
	private String directResponsibleId;
	private String deliveryTypeId;
	private String physicalRecipientId;
	private String attachmentNb;
	private String fileNb;
	private String delegateFor;
	private String isPhysicalPaper;
	private String originaldocs;
	private String toDept; // transfer_to_dept_id
	private String transfer_to_dept_id;
	private String transfer_to_id;
	private Hashtable<DBObject, ESDocParams> htAttachements = null;
	private int isPrivate;
	private int sendOriginal;



	public TransferData(Folder folder, String purpose, String subject, String notes) {
		this.arrRecepient = new ArrayList();
		this.arrRecepient.add(
				new Recepient(Recepient.ActorType.USER, CurrentESSession.getUserCode(), Recepient.TransferType.TO));
		this.arratt = new ArrayList();
		this.arrHideAtt = new ArrayList();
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

	public TransferData(Transfer parentTransfer, Folder folder, String purpose, String subject, String notes) {
		this.arrRecepient = new ArrayList();
		this.arrRecepient.add(
				new Recepient(Recepient.ActorType.USER, CurrentESSession.getUserCode(), Recepient.TransferType.TO));
		this.arratt = new ArrayList();
		this.arrHideAtt = new ArrayList();
		this.purpose = purpose;
		this.duedate = null;
		this.hijriduedate = null;
		this.priority = "1";
		this.subject = subject;
		this.notes = notes;
		this.parentTransfer = parentTransfer;
		this.folderID = folder.getId();
		this.delegateFor = "";
	}

	public TransferData(Transfer parentTransfer, String xml) throws Exception {
		this(parentTransfer, ESATools.xmlStringToJDOM(xml, true));
	}

	public void setDelegateFor(String delegate) {
		this.delegateFor = delegate;
	}

	public TransferData(String toDepartement, Transfer parentTransfer) throws Exception {
		this.arrRecepient = new ArrayList();
		this.arrRecepient.add(new Recepient(Recepient.ActorType.ROLE, toDepartement, Recepient.TransferType.TO));
		this.arratt = new ArrayList();
		this.arrHideAtt = new ArrayList();
		this.priority = "1";
		this.parentTransfer = parentTransfer;
		this.folderID = parentTransfer.getFolderID();
		this.delegateFor = "";
	}

	public TransferData(Transfer parentTransfer, ArrayList<Recepient> arrRecepient, String purpose, String subject,
			String notes) throws Exception {
		String folderId = parentTransfer.getFolderID();
		Correspondence corr = new Correspondence(folderId);
		String CorrDueDate = corr.getAttribute("FOLDER_DUEDATE").toString();
		String parentSendOriginal = parentTransfer.getStringAttribute("SEND_ORIGINAL", "");
		this.arrRecepient = arrRecepient;
		this.arratt = new ArrayList();
		this.arrHideAtt = new ArrayList();
		this.purpose = purpose;
		this.duedate = CTSUtilities.converStringDate(CorrDueDate);
		this.priority = "1";
		this.originaldocs = "0";

		this.subject = notes;
		this.notes = "";

		this.parentTransfer = parentTransfer;
		this.folderID = parentTransfer.getFolderID();
		this.delegateFor = "";
		this.sendOriginal = Integer.valueOf(parentSendOriginal);
	}

//	public TransferData(Transfer parentTransfer, ArrayList<Recepient> arrRecepient, String purpose, String priority,
//			String subject, String notes, String duedate, String documentId) throws Exception {
//		this.arrRecepient = arrRecepient;
//		this.arratt = new ArrayList();
//		this.arrHideAtt = new ArrayList();
//		this.purpose = purpose;
//
//		this.duedate = CTSUtilities.converStringDate(duedate);
//		this.hijriduedate = MOMRAManager.convertDateToHijri(duedate);
//		this.priority = priority;
//		this.subject = subject;
//		this.notes = notes;
//		this.parentTransfer = parentTransfer;
//		this.folderID = documentId;
//		this.delegateFor = "";
//	}

	public TransferData(Transfer parentTransfer, ArrayList<Recepient> arrRecepient, String purpose, String priority,
			String subject, String notes, String duedate, String documentId, String DirectResponsibleId,
			String DeliveryTypeId, String PhysicalRecipientId, String AttachmentNb, String FileNb,
			String isPhysicalPaper, String origanaldocs) throws Exception {
		this.arrRecepient = arrRecepient;
		this.arratt = new ArrayList();
		this.arrHideAtt = new ArrayList();
		this.purpose = purpose;

		this.duedate = CTSUtilities.converStringDate(duedate);
		this.hijriduedate = CTSUtilities.convertDateToHijri(duedate);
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
		this.isPhysicalPaper = isPhysicalPaper;
		this.toDept = toDept;
		this.originaldocs = origanaldocs;
	}

	public TransferData(Transfer parentTransfer, ArrayList<Recepient> arrRecepient, String purpose, String priority,
			String subject, String notes, String duedate, String documentId, String DirectResponsibleId,
			String DeliveryTypeId, String PhysicalRecipientId, String AttachmentNb, String FileNb,
			String isPhysicalPaper, String origanaldocs, int isPrivate) throws Exception {
		this.arrRecepient = arrRecepient;
		this.arratt = new ArrayList();
		this.arrHideAtt = new ArrayList();
		this.purpose = purpose;

		this.duedate = CTSUtilities.converStringDate(duedate);
		this.hijriduedate = CTSUtilities.convertDateToHijri(duedate);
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
		this.isPhysicalPaper = isPhysicalPaper;
		this.toDept = toDept;
		this.originaldocs = origanaldocs;
		this.isPrivate = isPrivate;
		
	}

//	public TransferData(Transfer parentTransfer, ArrayList<Recepient> arrRecepient, String purpose, String priority,
//			String subject, String notes, String duedate, String documentId, String DirectResponsibleId,
//			String DeliveryTypeId, String PhysicalRecipientId, String AttachmentNb, String FileNb,
//			String isPhysicalPaper, String transfer_to_dept_id, String originaldocs) throws Exception {
//		this.arrRecepient = arrRecepient;
//		this.arratt = new ArrayList();
//		this.arrHideAtt = new ArrayList();
//		this.purpose = purpose;
//
//		this.duedate = CTSUtilities.converStringDate(duedate);
//		this.hijriduedate = MOMRAManager.convertDateToHijri(duedate);
//		this.priority = priority;
//		this.subject = subject;
//		this.notes = notes;
//		this.parentTransfer = parentTransfer;
//		this.folderID = documentId;
//		this.delegateFor = "";
//
//		this.directResponsibleId = DirectResponsibleId;
//		this.deliveryTypeId = DeliveryTypeId;
//		this.physicalRecipientId = PhysicalRecipientId;
//		this.attachmentNb = AttachmentNb;
//		this.fileNb = FileNb;
//		this.isPhysicalPaper = isPhysicalPaper;
//		this.transfer_to_dept_id = transfer_to_dept_id;
//		this.originaldocs = originaldocs;
//	}

//	public TransferData(Transfer parentTransfer, ArrayList<Recepient> arrRecepient, String purpose, String priority,
//			String subject, String notes, String duedate, String documentId, String DirectResponsibleId,
//			String DeliveryTypeId, String PhysicalRecipientId, String AttachmentNb, String FileNb,
//			String isPhysicalPaper, String transfer_to_dept_id, String originaldocs, int isPrivate) throws Exception {
//		this.arrRecepient = arrRecepient;
//		this.arratt = new ArrayList();
//		this.arrHideAtt = new ArrayList();
//		this.purpose = purpose;
//
//		this.duedate = CTSUtilities.converStringDate(duedate);
//		this.hijriduedate = MOMRAManager.convertDateToHijri(duedate);
//		this.priority = priority;
//		this.subject = subject;
//		this.notes = notes;
//		this.parentTransfer = parentTransfer;
//		this.folderID = documentId;
//		this.delegateFor = "";
//
//		this.directResponsibleId = DirectResponsibleId;
//		this.deliveryTypeId = DeliveryTypeId;
//		this.physicalRecipientId = PhysicalRecipientId;
//		this.attachmentNb = AttachmentNb;
//		this.fileNb = FileNb;
//		this.isPhysicalPaper = isPhysicalPaper;
//		this.transfer_to_dept_id = transfer_to_dept_id;
//		this.originaldocs = originaldocs;
//		this.isPrivate = isPrivate;
//	}

	public TransferData(Transfer parentTransfer, Element xml) throws Exception {
		if ((xml == null) || (xml.getChildren().size() == 0)) {
			throw new Exception("Invalid xml data");
		}
		this.parentTransfer = parentTransfer;
		this.folderID = parentTransfer.getFolderID();

		this.arrRecepient = new ArrayList();
		Element eltTo = xml.getChild("TO");
		List<Element> lstTo = eltTo.getChildren();

		Element recepient = null;
		CTSGroupDetails groupeDetails;
		for (Element e : lstTo) {
			String Groupe = String.valueOf(e.getName().equals("GROUP"));
			if (Groupe.equals("true")) {
				String groupeId = e.getAttribute("DKEY").getValue();
				groupeDetails = new CTSGroupDetails();
				ObjectList<CTSGroupDetails> groupDetailsList = groupeDetails.getGroupDetails(groupeId);
				for (int i = 0; i < groupDetailsList.size(); i++) {
					Object entityType = ((CTSGroupDetails) groupDetailsList.get(i)).getAttribute("ENTITY_TYPE");
					String entityId = (String) ((CTSGroupDetails) groupDetailsList.get(i)).getAttribute("ENTITY_ID");
					if (entityType.equals("1")) {
						String recepientName = "ROLE";
						recepient = new Element(recepientName);
						RoleAPI rapi = new RoleAPI(Long.parseLong(entityId));
						recepient.setAttribute("DKEY", entityId);
						recepient.setText(rapi.getRole().getRoleName());
					} else {
						String recepientName = "USER";
						recepient = new Element(recepientName);
						UserAPI uapi = new UserAPI(Long.parseLong(entityId));
						recepient.setAttribute("DKEY", entityId);
						recepient.setText(uapi.getUser().getUserCode());
					}
					this.arrRecepient.add(new Recepient(recepient, Recepient.TransferType.TO));
				}
			} else {
				this.arrRecepient.add(new Recepient(e, Recepient.TransferType.TO));
			}
		}
		Element eltCc = xml.getChild("CC");
		// Object lstCc = eltCc.getChildren();
		List<Element> lstCc = eltCc.getChildren();
		// CTSGroupDetails groupeDetails;
		int i;
		for (Element e : lstCc) {
			String Groupe = String.valueOf(e.getName().equals("GROUPE"));
			if (Groupe.equals("true")) {
				String groupeId = e.getAttribute("DKEY").getValue();
				groupeDetails = new CTSGroupDetails();
				ObjectList<CTSGroupDetails> groupDetailsList = groupeDetails.getGroupDetails(groupeId);
				for (i = 0; i < groupDetailsList.size(); i++) {
					Object entityType = ((CTSGroupDetails) groupDetailsList.get(i)).getAttribute("ENTITY_TYPE");
					String entityId = (String) ((CTSGroupDetails) groupDetailsList.get(i)).getAttribute("ENTITY_ID");
					if (entityType.equals("1")) {
						String recepientName = "ROLE";
						recepient = new Element(recepientName);
						RoleAPI rapi = new RoleAPI(Long.parseLong(entityId));
						recepient.setAttribute("DKEY", entityId);
						recepient.setText(rapi.getRole().getRoleName());
					} else {
						String recepientName = "USER";
						recepient = new Element(recepientName);
						UserAPI uapi = new UserAPI(Long.parseLong(entityId));
						recepient.setAttribute("DKEY", entityId);
						recepient.setText(uapi.getUser().getUserCode());
					}
					this.arrRecepient.add(new Recepient(recepient, Recepient.TransferType.CC));
				}
			} else {
				this.arrRecepient.add(new Recepient(e, Recepient.TransferType.CC));
			}
		}
		this.arratt = new ArrayList();
		Element eltAtt = xml.getChild("ATTS");
		List<Element> lstAtt = eltAtt.getChildren();
		for (Element e : lstAtt) {
			this.arratt.add(clsStaticData.getContextPath() + "/" + e.getTextTrim());
		}
		this.arrHideAtt = new ArrayList();
		Element eltHideAtt = xml.getChild("HIDEATTS");
		List<Element> lstHideAtt = eltHideAtt.getChildren();
		for (Element he : lstHideAtt) {
			this.arrHideAtt.add(he.getTextTrim());
		}
		this.purpose = xml.getChildTextTrim("PURPOSE");
		if ((this.purpose == null) || (this.purpose.length() == 0)) {
			throw new Exception("purpose is empty");
		}
		this.priority = xml.getChildTextTrim("PRIORITY");
		if ((this.priority == null) || (this.priority.length() == 0)) {
			throw new Exception("priority is empty");
		}
		this.subject = xml.getChildTextTrim("SUBJECT");
		if ((this.subject == null) || (this.subject.length() == 0)) {
			// throw new Exception("Subject is empty");
		}
		this.notes = xml.getChildTextTrim("NOTES");

		String strduedate = xml.getChildTextTrim("DUEDATE");
		if ((strduedate != null) && (strduedate.length() > 0)) {
			String strTime = xml.getChildTextTrim("DUETIME");
			ESSimpleDateFormat sdf = new ESSimpleDateFormat("yyyyMMdd");
			if ((strTime != null) && (strTime.length() > 0)) {
				strduedate = strduedate + strTime;
				sdf = new ESSimpleDateFormat("yyyyMMddHHmm");
			}
			this.duedate = sdf.parse(strduedate);
		} else {
			this.duedate = null;
		}
		this.hijriduedate = xml.getChildTextTrim("HIJRIDUEDATE");
		if ((this.hijriduedate == null) || (this.hijriduedate.length() == 0)) {
			throw new Exception("Hijri due date is empty");
		}
	}

	public ObjectList<Transfer> createTransfersInbox(String user, String dept, String dept2, String parentTransfer,
			boolean acceptOriginal) throws Exception {
		user = URLDecoder.decode(user, "UTF-8");
		dept = URLDecoder.decode(dept, "UTF-8");
		long lBegin = System.currentTimeMillis();
		ArrayList<ArrayList<String>> arrerr = new ArrayList();
		ModifyFcts modify = new ModifyFcts(arrerr);
		Date sysdate = new Date();
		ObjectList<Transfer> ret = new ObjectList();
		String createdTransferId = null;
		this.htAttachements = new Hashtable();
		Transfer transfer = null;
		try {
			for (Recepient a : this.arrRecepient) {
				String toUser = "";
				String toDepartment = "";
				String transferType = "";
				if (parentTransfer != null) {
					FolderTransfer folderTransfer = new FolderTransfer().getFolderTransferFromTrans(parentTransfer);
					transferType = folderTransfer.getStringAttribute("TYPE", "");
				}

				toDepartment = "258";
				String isExternal = "0";

				transfer = dispatchTransferInbox(modify, toUser, dept2, "TO", "Inbox", user, dept, parentTransfer,
						isExternal, acceptOriginal);
				createdTransferId = transfer.getID();
				ret.add(transfer);
				if (parentTransfer != null) {
					// this.parentTransfer.generateReferenceNumber(modify);
					this.parentTransfer.setAttribute("TRANSFER_STATUS", "Closed");
					this.parentTransfer.save(modify);

					TransferHistory th = new TransferHistory();
					th.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
					th.setAttribute("TRANSFER_ID", this.parentTransfer.getAttribute("DKEY"));
					th.setAttribute("TRANSFER_PRIORITY", this.parentTransfer.getAttribute("TRANSFER_PRIORITY"));
					th.setAttribute("TRANSFER_STATUS", this.parentTransfer.getAttribute("TRANSFER_STATUS"));
					th.setAttribute("TRANSFER_TYPE", this.parentTransfer.getAttribute("TRANSFER_TYPE"));
					th.setAttribute("TRANSFER_FROM_DEPT", this.parentTransfer.getAttribute("TRANSFER_FROM_DEPT"));
					th.setAttribute("TRANSFER_TO", this.parentTransfer.getAttribute("TRANSFER_TO"));
					th.setAttribute("TRANSFER_TO_DEPT", this.parentTransfer.getAttribute("TRANSFER_TO_DEPT"));
					th.setAttribute("TRANSFER_BY", user);
					th.setAttribute("TRANSFER_DATE", sysdate);
					th.setAttribute("TRANSFER_FROM", user);
					if (!CurrentESSession.getUserCode().equals(user)) {
						th.setAttribute("DELEGATE_FOR", CurrentESSession.getUserCode());
					}
					th.save(modify);
				}
				if (!this.arrHideAtt.isEmpty()) {
					for (String hideAtt : this.arrHideAtt) {
						AttachementHide ah = new AttachementHide();
						ah.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
						ah.setAttribute("TRANSFER_ID", createdTransferId);
						ah.setAttribute("ATTACHEMENT_ID", hideAtt);
						ah.setAttribute("CREATION_DATE", sysdate);
						ah.setAttribute("CREATED_BY", CurrentESSession.getUserCode());
						ah.save(modify);
					}
				}

				ArrayList<ArrayList<String>> errorMessages = modify.getErrorMessages();
				if (errorMessages.size() == 0) {
					transfer.save();
					modify.commitDBUtilPool();
					doAttachementJob();
					long lEnd = System.currentTimeMillis();
					modify.doJobOnCommit(Long.valueOf(lEnd - lBegin));

				} else {
					throw new Exception("An error ocurred while transfering the document");
				}
			}
		} catch (Exception e) {
			modify.rollBackDBUtilPool();
			throw e;
		} finally {
			modify.closeDBUtilPool();
		}
		return ret;
	}

	public ObjectList<Transfer> createTransfersInbox(String user, String dept, String parentTransfer,
			boolean acceptOriginal) throws Exception {
		user = URLDecoder.decode(user, "UTF-8");
		dept = URLDecoder.decode(dept, "UTF-8");
		long lBegin = System.currentTimeMillis();
		ArrayList<ArrayList<String>> arrerr = new ArrayList();
		ModifyFcts modify = new ModifyFcts(arrerr);
		Date sysdate = new Date();
		ObjectList<Transfer> ret = new ObjectList();
		String createdTransferId = null;
		this.htAttachements = new Hashtable();
		Transfer transfer = null;
		try {
			for (Recepient a : this.arrRecepient) {
				String toUser = "";
				String toDepartment = "";
				String transferType = "";
				if (parentTransfer != null) {
					FolderTransfer folderTransfer = new FolderTransfer().getFolderTransferFromTrans(parentTransfer);
					transferType = folderTransfer.getStringAttribute("TYPE", "");
				}

				toDepartment = dept;
				String isExternal = "0";

				transfer = dispatchTransferInbox(modify, toUser, toDepartment, "TO", "Inbox", user, dept,
						parentTransfer, isExternal, acceptOriginal);
				createdTransferId = transfer.getID();
				ret.add(transfer);
				if (parentTransfer != null) {
					// this.parentTransfer.generateReferenceNumber(modify);
					this.parentTransfer.setAttribute("TRANSFER_STATUS", "Closed");
					this.parentTransfer.setAttribute("FUNCTION_NAME",
							createdTransferId + "transferdata _ createTransfersInbox" + this.parentTransfer.getID());
					this.parentTransfer.save(modify);

					TransferHistory th = new TransferHistory();
					th.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
					th.setAttribute("TRANSFER_ID", this.parentTransfer.getAttribute("DKEY"));
					th.setAttribute("TRANSFER_PRIORITY", this.parentTransfer.getAttribute("TRANSFER_PRIORITY"));
					th.setAttribute("TRANSFER_STATUS", this.parentTransfer.getAttribute("TRANSFER_STATUS"));
					th.setAttribute("TRANSFER_TYPE", this.parentTransfer.getAttribute("TRANSFER_TYPE"));
					th.setAttribute("TRANSFER_FROM_DEPT", this.parentTransfer.getAttribute("TRANSFER_FROM_DEPT"));
					th.setAttribute("TRANSFER_TO", this.parentTransfer.getAttribute("TRANSFER_TO"));
					th.setAttribute("TRANSFER_TO_DEPT", this.parentTransfer.getAttribute("TRANSFER_TO_DEPT"));
					th.setAttribute("TRANSFER_BY", CurrentESSession.getUserCode());
					th.setAttribute("TRANSFER_DATE", sysdate);
					th.setAttribute("TRANSFER_FROM", CurrentESSession.getUserCode());
					th.setAttribute("ACCEPT_ORIGINAL", 0);
					if (!CurrentESSession.getUserCode().equals(user)) {
						th.setAttribute("DELEGATE_FOR", user);
					}
					th.save(modify);
				}
				if (!this.arrHideAtt.isEmpty()) {
					for (String hideAtt : this.arrHideAtt) {
						AttachementHide ah = new AttachementHide();
						ah.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
						ah.setAttribute("TRANSFER_ID", createdTransferId);
						ah.setAttribute("ATTACHEMENT_ID", hideAtt);
						ah.setAttribute("CREATION_DATE", sysdate);
						ah.setAttribute("CREATED_BY", CurrentESSession.getUserCode());
						ah.save(modify);
					}
				}

				ArrayList<ArrayList<String>> errorMessages = modify.getErrorMessages();
				if (errorMessages.size() == 0) {
					transfer.save();
					modify.commitDBUtilPool();
					doAttachementJob();
					long lEnd = System.currentTimeMillis();
					modify.doJobOnCommit(Long.valueOf(lEnd - lBegin));

				} else {
					throw new Exception("An error ocurred while transfering the document");
				}
			}
		} catch (Exception e) {
			modify.rollBackDBUtilPool();
			throw e;
		} finally {
			modify.closeDBUtilPool();
		}
		return ret;
	}

	// by mahmoud abdelsattar
	public ObjectList<Transfer> createTransfers(String user, String dept, int sendOriginal, int nonArchived)
			throws Exception {
		if (!validateUserDepartment(dept, user)) {
			throw new Exception("Current User Not In Department");
		}

		user = URLDecoder.decode(user, "UTF-8");
		dept = URLDecoder.decode(dept, "UTF-8");
		long lBegin = System.currentTimeMillis();
		ArrayList<ArrayList<String>> arrerr = new ArrayList();
		ModifyFcts modify = new ModifyFcts(arrerr);
		Date sysdate = new Date();
		ObjectList<Transfer> ret = new ObjectList();
		String createdTransferId = null;
		this.htAttachements = new Hashtable();
		Transfer transfer = null;
		try {
			for (Recepient a : this.arrRecepient) {
				String toUser = "";
				String toDepartment = "";
				String transferType = "";
				int v_sendOriginal = 0;
				if (this.parentTransfer != null) {
					FolderTransfer folderTransfer = new FolderTransfer()
							.getFolderTransferFromTrans(this.parentTransfer.getID());
					transferType = folderTransfer.getStringAttribute("TYPE", "");
				}
				switch (a.getType()) {
				case ROLE:
					toDepartment = a.getCode();
					break;
				case USER:
					toUser = a.getCode();
					toDepartment = dept;

					if (!validateUserDepartment(toDepartment, toUser)) {
						throw new Exception("Not Valid User Department");
					}
					break;
				}
				switch (a.getTransferType()){
				case TO :
					v_sendOriginal = sendOriginal;
					this.sendOriginal = sendOriginal;
					break;
				case CC :
					this.sendOriginal = 0;
					break;
				}
				

				String isExternal = a.getIsExternal() == "1" ? "1" : "0";
				//nonarchived attachments
				//edited by mahmoud
				transfer = dispatchTransfer(modify, toUser, toDepartment, a.getTransferType(),
						this.parentTransfer != null ? "Inbox" : "Created", user, dept,
						this.parentTransfer != null ? this.parentTransfer.getID() : "", isExternal, v_sendOriginal);
				createdTransferId = transfer.getID();
				ret.add(transfer);

				ArrayList<ArrayList<String>> errorMessages = modify.getErrorMessages();
				if (modify.getVectorRcdProfiles().size() == 2 && !StringUtils.isEmpty(createdTransferId)) {
					if (this.parentTransfer != null) {
//						this.parentTransfer.setAttribute("SEND_ORIGINAL", nonArchived > 0 ? 1 : 0);
						this.parentTransfer.setAttribute("SEND_ORIGINAL", sendOriginal);
						this.parentTransfer.generateReferenceNumber(modify);
						this.parentTransfer.setAttribute("TRANSFER_STATUS", "Closed");
						this.parentTransfer.setAttribute("FUNCTION_NAME",
								createdTransferId + "transferdata _ createTransfers" + this.parentTransfer.getID());
						this.parentTransfer.save(modify);

						TransferHistory th = new TransferHistory();
						th.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
						th.setAttribute("TRANSFER_ID", this.parentTransfer.getAttribute("DKEY"));
						th.setAttribute("TRANSFER_PRIORITY", this.parentTransfer.getAttribute("TRANSFER_PRIORITY"));
						th.setAttribute("TRANSFER_STATUS", this.parentTransfer.getAttribute("TRANSFER_STATUS"));
						th.setAttribute("TRANSFER_TYPE", this.parentTransfer.getAttribute("TRANSFER_TYPE"));
						th.setAttribute("TRANSFER_FROM_DEPT", this.parentTransfer.getAttribute("TRANSFER_FROM_DEPT"));
						th.setAttribute("TRANSFER_TO", this.parentTransfer.getAttribute("TRANSFER_TO"));
						th.setAttribute("TRANSFER_TO_DEPT", this.parentTransfer.getAttribute("TRANSFER_TO_DEPT"));
						th.setAttribute("TRANSFER_BY", user);
						th.setAttribute("TRANSFER_DATE", sysdate);
						th.setAttribute("TRANSFER_FROM", user);
						if (!CurrentESSession.getUserCode().equals(user)) {
							th.setAttribute("DELEGATE_FOR", CurrentESSession.getUserCode());
						}
						th.save(modify);
					}
					if (!this.arrHideAtt.isEmpty()) {
						for (String hideAtt : this.arrHideAtt) {
							AttachementHide ah = new AttachementHide();
							ah.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
							ah.setAttribute("TRANSFER_ID", createdTransferId);
							ah.setAttribute("ATTACHEMENT_ID", hideAtt);
							ah.setAttribute("CREATION_DATE", sysdate);
							ah.setAttribute("CREATED_BY", user);
							ah.save(modify);
						}
					}
					if (errorMessages.size() == 0) {
						transfer.save();
						modify.commitDBUtilPool();
						doAttachementJob();
						long lEnd = System.currentTimeMillis();
						modify.doJobOnCommit(Long.valueOf(lEnd - lBegin));

					} else {
						throw new Exception("An error ocurred while transfering the document");
					}
				} else {
					throw new Exception("An error ocurred while transfering the document");
				}

			}
		} catch (Exception e) {
			modify.rollBackDBUtilPool();
			throw e;
		} finally {
			modify.closeDBUtilPool();
		}
		return ret;

	}
// modifed by mahmoud
	// for IPAD
	public ObjectList<Transfer> createTransfers(String user, String dept) throws Exception {

		if (!validateUserDepartment(dept, user)) {
			throw new Exception("Current User Not In Department");
		}

		user = URLDecoder.decode(user, "UTF-8");
		dept = URLDecoder.decode(dept, "UTF-8");
		long lBegin = System.currentTimeMillis();
		ArrayList<ArrayList<String>> arrerr = new ArrayList();
		ModifyFcts modify = new ModifyFcts(arrerr);
		Date sysdate = new Date();
		ObjectList<Transfer> ret = new ObjectList();
		String createdTransferId = null;
		this.htAttachements = new Hashtable();
		Transfer transfer = null;
		try {
			for (Recepient a : this.arrRecepient) {
				String toUser = "";
				String toDepartment = "";
				String transferType = "";
				int nonArchived = 0;
				int sendOriginal = 0;
				if (this.parentTransfer != null) {
					FolderTransfer folderTransfer = new FolderTransfer()
							.getFolderTransferFromTrans(this.parentTransfer.getID());
					transferType = folderTransfer.getStringAttribute("TYPE", "");
				}
				switch (a.getType()) {
				case ROLE:
					toDepartment = a.getCode();
					break;
				case USER:
					toUser = a.getCode();
					toDepartment = dept;

					if (!validateUserDepartment(toDepartment, toUser)) {
						throw new Exception("Not Valid User Department");
					}

					break;
				}

				String isExternal = a.getIsExternal() == "1" ? "1" : "0";

				transfer = dispatchTransfer(modify, toUser, toDepartment, a.getTransferType(),
						this.parentTransfer != null ? "Inbox" : "Created", user, dept,
						this.parentTransfer != null ? this.parentTransfer.getID() : "", isExternal,this.sendOriginal);
				createdTransferId = transfer.getID();
				ret.add(transfer);

				ArrayList<ArrayList<String>> errorMessages = modify.getErrorMessages();
				if (modify.getVectorRcdProfiles().size() == 2 && !StringUtils.isEmpty(createdTransferId)) {
					if (this.parentTransfer != null) {
						this.parentTransfer.generateReferenceNumber(modify);
						this.parentTransfer.setAttribute("TRANSFER_STATUS", "Closed");
						this.parentTransfer.setAttribute("FUNCTION_NAME",
								createdTransferId + "transferdata _ createTransfers" + this.parentTransfer.getID());
						this.parentTransfer.save(modify);

						TransferHistory th = new TransferHistory();
						th.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
						th.setAttribute("TRANSFER_ID", this.parentTransfer.getAttribute("DKEY"));
						th.setAttribute("TRANSFER_PRIORITY", this.parentTransfer.getAttribute("TRANSFER_PRIORITY"));
						th.setAttribute("TRANSFER_STATUS", this.parentTransfer.getAttribute("TRANSFER_STATUS"));
						th.setAttribute("TRANSFER_TYPE", this.parentTransfer.getAttribute("TRANSFER_TYPE"));
						th.setAttribute("TRANSFER_FROM_DEPT", this.parentTransfer.getAttribute("TRANSFER_FROM_DEPT"));
						th.setAttribute("TRANSFER_TO", this.parentTransfer.getAttribute("TRANSFER_TO"));
						th.setAttribute("TRANSFER_TO_DEPT", this.parentTransfer.getAttribute("TRANSFER_TO_DEPT"));
						th.setAttribute("TRANSFER_BY", user);
						th.setAttribute("TRANSFER_DATE", sysdate);
						th.setAttribute("TRANSFER_FROM", user);
						if (!CurrentESSession.getUserCode().equals(user)) {
							th.setAttribute("DELEGATE_FOR", CurrentESSession.getUserCode());
						}
						th.save(modify);
					}
					if (!this.arrHideAtt.isEmpty()) {
						for (String hideAtt : this.arrHideAtt) {
							AttachementHide ah = new AttachementHide();
							ah.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
							ah.setAttribute("TRANSFER_ID", createdTransferId);
							ah.setAttribute("ATTACHEMENT_ID", hideAtt);
							ah.setAttribute("CREATION_DATE", sysdate);
							ah.setAttribute("CREATED_BY", user);
							ah.save(modify);
						}
					}
					if (errorMessages.size() == 0) {
						transfer.save();
						modify.commitDBUtilPool();
						doAttachementJob();
						long lEnd = System.currentTimeMillis();
						modify.doJobOnCommit(Long.valueOf(lEnd - lBegin));

					} else {
						throw new Exception("An error ocurred while transfering the document");
					}
				} else {
					throw new Exception("An error ocurred while transfering the document");
				}

			}
		} catch (Exception e) {
			modify.rollBackDBUtilPool();
			throw e;
		} finally {
			modify.closeDBUtilPool();
		}
		return ret;
	}
	//created by mahmoud
	public ObjectList<Transfer> createTransfersReplyIPAD(String user, String dept) throws Exception {

		if (!validateUserDepartment(dept, user)) {
			throw new Exception("Current User Not In Department");
		}

		user = URLDecoder.decode(user, "UTF-8");
		dept = URLDecoder.decode(dept, "UTF-8");
		long lBegin = System.currentTimeMillis();
		ArrayList<ArrayList<String>> arrerr = new ArrayList();
		ModifyFcts modify = new ModifyFcts(arrerr);
		Date sysdate = new Date();
		ObjectList<Transfer> ret = new ObjectList();
		String createdTransferId = null;
		this.htAttachements = new Hashtable();
		Transfer transfer = null;
		try {
			for (Recepient a : this.arrRecepient) {
				String toUser = "";
				String toDepartment = "";
				String transferType = "";
				int nonArchived = 0;
				int sendOriginal = 0;
				if (this.parentTransfer != null) {
					FolderTransfer folderTransfer = new FolderTransfer()
							.getFolderTransferFromTrans(this.parentTransfer.getID());
					transferType = folderTransfer.getStringAttribute("TYPE", "");
				}
				switch (a.getType()) {
				case ROLE:
					toDepartment = a.getDept();
					toUser = a.getCode();
					break;
				case USER:
					toUser = a.getCode();
					toDepartment = dept;

					if (!validateUserDepartment(toDepartment, toUser)) {
						throw new Exception("Not Valid User Department");
					}

					break;
				}

				String isExternal = a.getIsExternal() == "1" ? "1" : "0";

				transfer = dispatchTransfer(modify, toUser, toDepartment, a.getTransferType(),
						this.parentTransfer != null ? "Inbox" : "Created", user, dept,
						this.parentTransfer != null ? this.parentTransfer.getID() : "", isExternal,this.sendOriginal);
				createdTransferId = transfer.getID();
				ret.add(transfer);

				ArrayList<ArrayList<String>> errorMessages = modify.getErrorMessages();
				if (modify.getVectorRcdProfiles().size() == 2 && !StringUtils.isEmpty(createdTransferId)) {
					if (this.parentTransfer != null) {
						this.parentTransfer.generateReferenceNumber(modify);
						this.parentTransfer.setAttribute("TRANSFER_STATUS", "Closed");
						this.parentTransfer.setAttribute("FUNCTION_NAME",
								createdTransferId + "transferdata _ createTransfers" + this.parentTransfer.getID());
						this.parentTransfer.save(modify);

						TransferHistory th = new TransferHistory();
						th.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
						th.setAttribute("TRANSFER_ID", this.parentTransfer.getAttribute("DKEY"));
						th.setAttribute("TRANSFER_PRIORITY", this.parentTransfer.getAttribute("TRANSFER_PRIORITY"));
						th.setAttribute("TRANSFER_STATUS", this.parentTransfer.getAttribute("TRANSFER_STATUS"));
						th.setAttribute("TRANSFER_TYPE", this.parentTransfer.getAttribute("TRANSFER_TYPE"));
						th.setAttribute("TRANSFER_FROM_DEPT", this.parentTransfer.getAttribute("TRANSFER_FROM_DEPT"));
						th.setAttribute("TRANSFER_TO", this.parentTransfer.getAttribute("TRANSFER_TO"));
						th.setAttribute("TRANSFER_TO_DEPT", this.parentTransfer.getAttribute("TRANSFER_TO_DEPT"));
						th.setAttribute("TRANSFER_BY", user);
						th.setAttribute("TRANSFER_DATE", sysdate);
						th.setAttribute("TRANSFER_FROM", user);
						if (!CurrentESSession.getUserCode().equals(user)) {
							th.setAttribute("DELEGATE_FOR", CurrentESSession.getUserCode());
						}
						th.save(modify);
					}
					if (!this.arrHideAtt.isEmpty()) {
						for (String hideAtt : this.arrHideAtt) {
							AttachementHide ah = new AttachementHide();
							ah.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
							ah.setAttribute("TRANSFER_ID", createdTransferId);
							ah.setAttribute("ATTACHEMENT_ID", hideAtt);
							ah.setAttribute("CREATION_DATE", sysdate);
							ah.setAttribute("CREATED_BY", user);
							ah.save(modify);
						}
					}
					if (errorMessages.size() == 0) {
						transfer.save();
						modify.commitDBUtilPool();
						doAttachementJob();
						long lEnd = System.currentTimeMillis();
						modify.doJobOnCommit(Long.valueOf(lEnd - lBegin));

					} else {
						throw new Exception("An error ocurred while transfering the document");
					}
				} else {
					throw new Exception("An error ocurred while transfering the document");
				}

			}
		} catch (Exception e) {
			modify.rollBackDBUtilPool();
			throw e;
		} finally {
			modify.closeDBUtilPool();
		}
		return ret;
	}

	public ObjectList<Transfer> createTransfersTOfollowup(String user, String dept) throws Exception {

		if (!validateUserDepartment(dept, user)) {
			throw new Exception("Current User Not In Department");
		}

		user = URLDecoder.decode(user, "UTF-8");
		dept = URLDecoder.decode(dept, "UTF-8");
		long lBegin = System.currentTimeMillis();
		ArrayList<ArrayList<String>> arrerr = new ArrayList();
		ModifyFcts modify = new ModifyFcts(arrerr);
		Date sysdate = new Date();
		ObjectList<Transfer> ret = new ObjectList();
		String createdTransferId = null;
		this.htAttachements = new Hashtable();
		Transfer transfer = null;
		try {
			for (Recepient a : this.arrRecepient) {
				String toUser = "";
				String toDepartment = "";
				String transferType = "";
				if (this.parentTransfer != null) {
					FolderTransfer folderTransfer = new FolderTransfer()
							.getFolderTransferFromTrans(this.parentTransfer.getID());
					transferType = folderTransfer.getStringAttribute("TYPE", "");
				}
				switch (a.getType()) {
				case ROLE:
					toDepartment = a.getCode();
					break;
				case USER:
					toUser = a.getCode();
					toDepartment = dept;

					if (!validateUserDepartment(toDepartment, toUser)) {
						throw new Exception("Not Valid User Department");
					}

					break;
				}

				String isExternal = a.getIsExternal() == "1" ? "1" : "0";

				transfer = dispatchTransfer(modify, toUser, toDepartment, a.getTransferType(),
						this.parentTransfer != null ? "Inbox" : "Created", user, dept,
						this.parentTransfer != null ? this.parentTransfer.getID() : "", isExternal);
				createdTransferId = transfer.getID();
				ret.add(transfer);

				ArrayList<ArrayList<String>> errorMessages = modify.getErrorMessages();
				if (modify.getVectorRcdProfiles().size() == 2 && !StringUtils.isEmpty(createdTransferId)) {
					if (this.parentTransfer != null) {

						TransferHistory th = new TransferHistory();
						th.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
						th.setAttribute("TRANSFER_ID", this.parentTransfer.getAttribute("DKEY"));
						th.setAttribute("TRANSFER_PRIORITY", this.parentTransfer.getAttribute("TRANSFER_PRIORITY"));
						th.setAttribute("TRANSFER_STATUS", this.parentTransfer.getAttribute("TRANSFER_STATUS"));
						th.setAttribute("TRANSFER_TYPE", this.parentTransfer.getAttribute("TRANSFER_TYPE"));
						th.setAttribute("TRANSFER_FROM_DEPT", this.parentTransfer.getAttribute("TRANSFER_FROM_DEPT"));
						th.setAttribute("TRANSFER_TO", this.parentTransfer.getAttribute("TRANSFER_TO"));
						th.setAttribute("TRANSFER_TO_DEPT", this.parentTransfer.getAttribute("TRANSFER_TO_DEPT"));
						th.setAttribute("TRANSFER_BY", user);
						th.setAttribute("TRANSFER_DATE", sysdate);
						th.setAttribute("TRANSFER_FROM", user);
						if (!CurrentESSession.getUserCode().equals(user)) {
							th.setAttribute("DELEGATE_FOR", CurrentESSession.getUserCode());
						}
						th.save(modify);
					}
					if (!this.arrHideAtt.isEmpty()) {
						for (String hideAtt : this.arrHideAtt) {
							AttachementHide ah = new AttachementHide();
							ah.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
							ah.setAttribute("TRANSFER_ID", createdTransferId);
							ah.setAttribute("ATTACHEMENT_ID", hideAtt);
							ah.setAttribute("CREATION_DATE", sysdate);
							ah.setAttribute("CREATED_BY", user);
							ah.save(modify);
						}
					}
					if (errorMessages.size() == 0) {
						transfer.save();
						modify.commitDBUtilPool();
						doAttachementJob();
						long lEnd = System.currentTimeMillis();
						modify.doJobOnCommit(Long.valueOf(lEnd - lBegin));

					} else {
						throw new Exception("An error ocurred while transfering the document");
					}
				} else {
					throw new Exception("An error ocurred while transfering the document");
				}

			}
		} catch (Exception e) {
			modify.rollBackDBUtilPool();
			throw e;
		} finally {
			modify.closeDBUtilPool();
		}
		return ret;
	}

	private boolean validateUserDepartment(String dep, String userCode) throws Exception {

		boolean valid = false;

		try {

			UserAPI u = new UserAPI(userCode);
			Vector<RoleAPI> userRoles = u.getRoles();

			for (RoleAPI roleAPI : userRoles) {
				if (roleAPI.getRole().getRoleName().equals(dep)) {
					valid = true;
				}

			}

		} catch (Exception e) {
			valid = false;
			throw e;
		}

		return valid;
	}

	public ObjectList<Transfer> createTransfersWebService(String user, String dept) throws Exception {
		user = URLDecoder.decode(user, "UTF-8");
		dept = URLDecoder.decode(dept, "UTF-8");
		long lBegin = System.currentTimeMillis();
		ArrayList<ArrayList<String>> arrerr = new ArrayList();
		ModifyFcts modify = new ModifyFcts(arrerr);
		Date sysdate = new Date();
		ObjectList<Transfer> ret = new ObjectList();
		String createdTransferId = null;
		this.htAttachements = new Hashtable();
		Transfer transfer = null;
		try {
			for (Recepient a : this.arrRecepient) {
				String toUser = "";
				String toDepartment = "";
				String transferType = "";
				if (this.parentTransfer != null) {
					FolderTransfer folderTransfer = new FolderTransfer()
							.getFolderTransferFromTrans(this.parentTransfer.getID());
					transferType = folderTransfer.getStringAttribute("TYPE", "");
				}
				switch (a.getType()) {
				case ROLE:
					toDepartment = a.getCode();
					break;
				case USER:
					toUser = a.getCode();
					toDepartment = CurrentESSession.getAttributeString("ctsDepartment", "");
					break;
				}

				String isExternal = a.getIsExternal() == "1" ? "1" : "0";
				if (toDepartment == null || toDepartment.trim().equalsIgnoreCase("")) {
					toDepartment = dept;
				}

				transfer = dispatchTransferForWS(modify, toUser, toDepartment, a.getTransferType(),
						this.parentTransfer != null ? "Inbox" : "Created", user, dept,
						this.parentTransfer != null ? this.parentTransfer.getID() : "", isExternal);
				createdTransferId = transfer.getID();
				ret.add(transfer);
				if (this.parentTransfer != null) {
					// this.parentTransfer.generateReferenceNumber(modify);
					this.parentTransfer.setAttribute("TRANSFER_STATUS", "Closed");
					this.parentTransfer.setAttribute("FUNCTION_NAME", createdTransferId
							+ "transferdata _ createTransfersWebService" + this.parentTransfer.getID());
					this.parentTransfer.save(modify);

					TransferHistory th = new TransferHistory();
					th.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
					th.setAttribute("TRANSFER_ID", this.parentTransfer.getAttribute("DKEY"));
					th.setAttribute("TRANSFER_PRIORITY", this.parentTransfer.getAttribute("TRANSFER_PRIORITY"));
					th.setAttribute("TRANSFER_STATUS", this.parentTransfer.getAttribute("TRANSFER_STATUS"));
					th.setAttribute("TRANSFER_TYPE", this.parentTransfer.getAttribute("TRANSFER_TYPE"));
					th.setAttribute("TRANSFER_FROM_DEPT", this.parentTransfer.getAttribute("TRANSFER_FROM_DEPT"));
					th.setAttribute("TRANSFER_TO", this.parentTransfer.getAttribute("TRANSFER_TO"));
					th.setAttribute("TRANSFER_TO_DEPT", this.parentTransfer.getAttribute("TRANSFER_TO_DEPT"));
					th.setAttribute("TRANSFER_BY", CurrentESSession.getUserCode());
					th.setAttribute("TRANSFER_DATE", sysdate);
					th.setAttribute("TRANSFER_FROM", CurrentESSession.getUserCode());
					th.setAttribute("ACCEPT_ORIGINAL", 0);
					if (!CurrentESSession.getUserCode().equals(user)) {
						th.setAttribute("DELEGATE_FOR", user);
					}
					th.save(modify);
				}
				if (!this.arrHideAtt.isEmpty()) {
					for (String hideAtt : this.arrHideAtt) {
						AttachementHide ah = new AttachementHide();
						ah.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
						ah.setAttribute("TRANSFER_ID", createdTransferId);
						ah.setAttribute("ATTACHEMENT_ID", hideAtt);
						ah.setAttribute("CREATION_DATE", sysdate);
						ah.setAttribute("CREATED_BY", CurrentESSession.getUserCode());
						ah.save(modify);
					}
				}

				ArrayList<ArrayList<String>> errorMessages = modify.getErrorMessages();
				if (errorMessages.size() == 0) {
					transfer.save();
					modify.commitDBUtilPool();
					doAttachementJob();
					long lEnd = System.currentTimeMillis();
					modify.doJobOnCommit(Long.valueOf(lEnd - lBegin));

				} else {
					throw new Exception("An error ocurred while transfering the document");
				}
			}
		} catch (Exception e) {
			modify.rollBackDBUtilPool();
			throw e;
		} finally {
			modify.closeDBUtilPool();
		}
		return ret;
	}

	private void doAttachementJob() throws Exception {
		if ((this.htAttachements != null) && (this.htAttachements.size() > 0)) {
			for (DBObject obj : this.htAttachements.keySet()) {
				ESDocParams docParam = (ESDocParams) this.htAttachements.get(obj);
				obj.attach(docParam);
			}
		}
	}
	
	
	//non archived attachments
	
	//edited by mahmoud
	private Transfer dispatchTransfer(ModifyFcts modify, String toUser, String toDepartment,
			Recepient.TransferType type, String inboxName, String user, String dept, String parentTransferID,
			String isExternal,int sendOriginal) throws Exception {
		String userKey = "";
		RoleAPI fromDept = new RoleAPI(dept);
		Date sysdate = new Date();
		Transfer t = new Transfer();
		t.setAttribute("FOLDER_ID", this.folderID);
		t.setAttribute("SEND_ORIGINAL", sendOriginal);
		t.setAttribute("TRANSFER_FROM", user);
		t.setAttribute("TRANSFER_TO", toUser);
		t.setAttribute("PARENT_TRANSFER", parentTransferID);
		DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
		Calendar cal = Calendar.getInstance();
		t.setAttribute("TRANSFER_DATE", sysdate);
		t.setAttribute("TRANSFER_TIME", dateFormat.format(cal.getTime()));
//		t.setAttribute("TRANSFER_HIJRI_DATE", MOMRAManager.getHijriDate(sysdate, "dd-mm-yyyy"));
		t.setAttribute("TRANSFER_NOTE", this.notes);
		t.setAttribute("TRANSFER_PRIORITY", this.priority);
		t.setAttribute("TRANSFER_TYPE", type);
		t.setAttribute("TRANSFER_BY", user);
		t.setAttribute("ISEXTERNAL", isExternal);
		t.setAttribute("IS_ELECTRONIC", this.isPhysicalPaper);//
//		t.setAttribute("ACCEPT_ORIGINAL", this.originaldocs == null ? 0 : this.originaldocs);
		t.setAttribute("ACCEPT_ORIGINAL", sendOriginal == 1 ? 1 : 0);
		if (!isExternal.equalsIgnoreCase("1") && !toDepartment.trim().equalsIgnoreCase("")) {
			RoleAPI toDept = new RoleAPI(toDepartment);
			t.setAttribute("TRANSFER_TO_DEPT_ID", Long.toString(toDept.getRole().getRoleID()));
			t.setAttribute("TRANSFER_TO_BRANCH_ID", Long.toString(toDept.getRole().getsRoleBranchID()));
			t.setAttribute("TRANSFER_STATUS", inboxName);
			t.setAttribute("FUNCTION_NAME", "transferdata _ dispatchTransfer");
		} else {
			t.setAttribute("TRANSFER_TO_DEPT_ID", toDepartment);
			t.setAttribute("TRANSFER_TO_BRANCH_ID", 0);
			t.setAttribute("TRANSFER_STATUS", "Closed");
			t.setAttribute("FUNCTION_NAME", "transferdata _ dispatchTransfer");
			Correspondence.completeMainCorrespondence(folderID);
		}
		if (!CurrentESSession.getUserCode().equals(user)) {
			t.setAttribute("DELEGATE_FOR", CurrentESSession.getUserCode());
		}
		if (toUser.length() != 0) {
			UserAPI user2 = new UserAPI(toUser);
			userKey = String.valueOf(user2.getUser().getUserID());
			t.setAttribute("TRANSFER_TO_ID", userKey);
		}
		t.setAttribute("IS_NEW", "1");
		t.setAttribute("TRANSFER_FROM_DEPT", dept);
		t.setAttribute("TRANSFER_FROM_DEPT_ID", Long.toString(fromDept.getRole().getRoleID()));
		t.setAttribute("TRANSFER_FROM_BRANCH_ID", Long.toString(fromDept.getRole().getsRoleBranchID()));
		t.setAttribute("TRANSFER_TO_DEPT", toDepartment);
		t.setAttribute("TRANSFER_FROM_ID", CurrentESSession.getAttributeString("userkey", ""));
		t.setAttribute("TRANSFER_SUBJECT", this.subject);
		if (this.duedate != null) {
			t.setAttribute("DUEDATE", this.duedate);
		}
		if (this.hijriduedate != null) {
			this.hijriduedate = this.hijriduedate.replace("/", "-");
			t.setAttribute("DUEDATE_HIJRI", this.hijriduedate);
		}

		t.setAttribute("TRANSFER_PURPOSE", this.purpose);

		if (this.deliveryTypeId != null && !this.deliveryTypeId.isEmpty()) {
			t.setAttribute("DELIVERY_TYPE", Integer.parseInt(this.deliveryTypeId));
		}
		if (this.physicalRecipientId != null && !this.physicalRecipientId.isEmpty()) {
			t.setAttribute("PHYSICAL_RECIPIENT", Integer.parseInt(this.physicalRecipientId));
		}
		if (this.directResponsibleId != null && !this.directResponsibleId.isEmpty()) {
			t.setAttribute("DIRECT_RESPONSIBLE", Integer.parseInt(this.directResponsibleId));
		}

		t.setAttribute("FILE_NUM", this.fileNb);
		t.setAttribute("ATTACHMENT_NUM", this.attachmentNb);
		t.setAttribute("ISPRIVATE", this.isPrivate);
		t.save(modify);

		TransferHistory th = new TransferHistory();
		th.setAttribute("FOLDER_ID", t.getAttribute("FOLDER_ID"));
		th.setAttribute("TRANSFER_ID", t.getID());
		th.setAttribute("TRANSFER_PRIORITY", this.priority);
		th.setAttribute("TRANSFER_STATUS", inboxName);
		th.setAttribute("TRANSFER_TYPE", type);
		th.setAttribute("TRANSFER_FROM_DEPT", dept);
		th.setAttribute("TRANSFER_TO", toUser);
		th.setAttribute("TRANSFER_TO_DEPT", toDepartment);
		th.setAttribute("TRANSFER_BY", user);
		th.setAttribute("TRANSFER_PARENT", parentTransferID);
		th.setAttribute("TRANSFER_DATE", sysdate);
		th.setAttribute("TRANSFER_FROM", user);
		th.setAttribute("IS_ELECTRONIC", isPhysicalPaper);
		// th.setAttribute("TRANSFER_TO_DEPT_ID", Long.toString(new
		// RoleAPI(toDepartment).getRole().getRoleID()));
		th.setAttribute("TRANSFER_TO_ID", this.transfer_to_id);

		if (!CurrentESSession.getUserCode().equals(user)) {
			th.setAttribute("DELEGATE_FOR", CurrentESSession.getUserCode());
		}
		th.save(modify);

		for (String att : this.arratt) {
			Attachment obj = new Attachment();
			obj.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());

			obj.setAttribute("TRANSFER_ID", t.getID());
			obj.setAttribute("ATTACH_TYPE", "A");
			obj.setAttribute("ATTACH_OWNER", user);
			obj.save(modify);
			ESDocParams docparams = new ESDocParams(new File(att));
			this.htAttachements.put(obj, docparams);
		}
		return t;
	}
	
	

	private Transfer dispatchTransfer(ModifyFcts modify, String toUser, String toDepartment,
			Recepient.TransferType type, String inboxName, String user, String dept, String parentTransferID,
			String isExternal) throws Exception {
		String userKey = "";
		RoleAPI fromDept = new RoleAPI(dept);
		Date sysdate = new Date();
		Transfer t = new Transfer();
		t.setAttribute("FOLDER_ID", this.folderID);
		t.setAttribute("TRANSFER_FROM", user);
		t.setAttribute("TRANSFER_TO", toUser);
		t.setAttribute("PARENT_TRANSFER", parentTransferID);
		DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
		Calendar cal = Calendar.getInstance();
		t.setAttribute("TRANSFER_DATE", sysdate);
		t.setAttribute("TRANSFER_TIME", dateFormat.format(cal.getTime()));
//		t.setAttribute("TRANSFER_HIJRI_DATE", MOMRAManager.getHijriDate(sysdate, "dd-mm-yyyy"));
		t.setAttribute("TRANSFER_NOTE", this.notes);
		t.setAttribute("TRANSFER_PRIORITY", this.priority);
		t.setAttribute("TRANSFER_TYPE", type);
		t.setAttribute("TRANSFER_BY", user);
		t.setAttribute("ISEXTERNAL", isExternal);
		t.setAttribute("IS_ELECTRONIC", this.isPhysicalPaper);//
		t.setAttribute("ACCEPT_ORIGINAL", this.originaldocs == null ? 0 : this.originaldocs);

		if (!isExternal.equalsIgnoreCase("1") && !toDepartment.trim().equalsIgnoreCase("")) {
			RoleAPI toDept = new RoleAPI(toDepartment);
			t.setAttribute("TRANSFER_TO_DEPT_ID", Long.toString(toDept.getRole().getRoleID()));
			t.setAttribute("TRANSFER_TO_BRANCH_ID", Long.toString(toDept.getRole().getsRoleBranchID()));
			t.setAttribute("TRANSFER_STATUS", inboxName);
			t.setAttribute("FUNCTION_NAME", "transferdata _ dispatchTransfer");
		} else {
			t.setAttribute("TRANSFER_TO_DEPT_ID", toDepartment);
			t.setAttribute("TRANSFER_TO_BRANCH_ID", 0);
			t.setAttribute("TRANSFER_STATUS", "Closed");
			t.setAttribute("FUNCTION_NAME", "transferdata _ dispatchTransfer");
			Correspondence.completeMainCorrespondence(folderID);
		}
		if (!CurrentESSession.getUserCode().equals(user)) {
			t.setAttribute("DELEGATE_FOR", CurrentESSession.getUserCode());
		}
		if (toUser.length() != 0) {
			UserAPI user2 = new UserAPI(toUser);
			userKey = String.valueOf(user2.getUser().getUserID());
			t.setAttribute("TRANSFER_TO_ID", userKey);
		}
		t.setAttribute("IS_NEW", "1");
		t.setAttribute("TRANSFER_FROM_DEPT", dept);
		t.setAttribute("TRANSFER_FROM_DEPT_ID", Long.toString(fromDept.getRole().getRoleID()));
		t.setAttribute("TRANSFER_FROM_BRANCH_ID", Long.toString(fromDept.getRole().getsRoleBranchID()));
		t.setAttribute("TRANSFER_TO_DEPT", toDepartment);
		t.setAttribute("TRANSFER_FROM_ID", CurrentESSession.getAttributeString("userkey", ""));
		t.setAttribute("TRANSFER_SUBJECT", this.subject);
		if (this.duedate != null) {
			t.setAttribute("DUEDATE", this.duedate);
		}
		if (this.hijriduedate != null) {
			this.hijriduedate = this.hijriduedate.replace("/", "-");
			t.setAttribute("DUEDATE_HIJRI", this.hijriduedate);
		}

		t.setAttribute("TRANSFER_PURPOSE", this.purpose);

		if (this.deliveryTypeId != null && !this.deliveryTypeId.isEmpty()) {
			t.setAttribute("DELIVERY_TYPE", Integer.parseInt(this.deliveryTypeId));
		}
		if (this.physicalRecipientId != null && !this.physicalRecipientId.isEmpty()) {
			t.setAttribute("PHYSICAL_RECIPIENT", Integer.parseInt(this.physicalRecipientId));
		}
		if (this.directResponsibleId != null && !this.directResponsibleId.isEmpty()) {
			t.setAttribute("DIRECT_RESPONSIBLE", Integer.parseInt(this.directResponsibleId));
		}

		t.setAttribute("FILE_NUM", this.fileNb);
		t.setAttribute("ATTACHMENT_NUM", this.attachmentNb);
		t.setAttribute("ISPRIVATE", this.isPrivate);
		t.save(modify);

		TransferHistory th = new TransferHistory();
		th.setAttribute("FOLDER_ID", t.getAttribute("FOLDER_ID"));
		th.setAttribute("TRANSFER_ID", t.getID());
		th.setAttribute("TRANSFER_PRIORITY", this.priority);
		th.setAttribute("TRANSFER_STATUS", inboxName);
		th.setAttribute("TRANSFER_TYPE", type);
		th.setAttribute("TRANSFER_FROM_DEPT", dept);
		th.setAttribute("TRANSFER_TO", toUser);
		th.setAttribute("TRANSFER_TO_DEPT", toDepartment);
		th.setAttribute("TRANSFER_BY", user);
		th.setAttribute("TRANSFER_PARENT", parentTransferID);
		th.setAttribute("TRANSFER_DATE", sysdate);
		th.setAttribute("TRANSFER_FROM", user);
		th.setAttribute("IS_ELECTRONIC", isPhysicalPaper);
		// th.setAttribute("TRANSFER_TO_DEPT_ID", Long.toString(new
		// RoleAPI(toDepartment).getRole().getRoleID()));
		th.setAttribute("TRANSFER_TO_ID", this.transfer_to_id);

		if (!CurrentESSession.getUserCode().equals(user)) {
			th.setAttribute("DELEGATE_FOR", CurrentESSession.getUserCode());
		}
		th.save(modify);

		for (String att : this.arratt) {
			Attachment obj = new Attachment();
			obj.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());

			obj.setAttribute("TRANSFER_ID", t.getID());
			obj.setAttribute("ATTACH_TYPE", "A");
			obj.setAttribute("ATTACH_OWNER", user);
			obj.save(modify);
			ESDocParams docparams = new ESDocParams(new File(att));
			this.htAttachements.put(obj, docparams);
		}
		return t;
	}

	private Transfer dispatchTransferForWS(ModifyFcts modify, String toUser, String toDepartment,
			Recepient.TransferType type, String inboxName, String user, String dept, String parentTransferID,
			String isExternal) throws Exception {
		String userKey = "";
		RoleAPI fromDept = new RoleAPI(dept);
		Date sysdate = new Date();
		Transfer t = new Transfer();
		t.setAttribute("FOLDER_ID", this.folderID);
		t.setAttribute("TRANSFER_FROM", CurrentESSession.getUserCode());
		t.setAttribute("TRANSFER_TO", toUser);
		t.setAttribute("PARENT_TRANSFER", parentTransferID);
		DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
		Calendar cal = Calendar.getInstance();
		t.setAttribute("TRANSFER_DATE", sysdate);
		t.setAttribute("TRANSFER_TIME", dateFormat.format(cal.getTime()));
//		t.setAttribute("TRANSFER_HIJRI_DATE", MOMRAManager.getHijriDate(sysdate, "dd-mm-yyyy"));
		t.setAttribute("TRANSFER_NOTE", this.notes);
		t.setAttribute("TRANSFER_PRIORITY", this.priority);
		t.setAttribute("TRANSFER_TYPE", type);
		t.setAttribute("TRANSFER_BY", CurrentESSession.getUserCode());
		t.setAttribute("ISEXTERNAL", isExternal);
		t.setAttribute("IS_ELECTRONIC", this.isPhysicalPaper);//
		t.setAttribute("ACCEPT_ORIGINAL", this.originaldocs == null ? 0 : this.originaldocs);

		if (!isExternal.equalsIgnoreCase("1") && !toDepartment.trim().equalsIgnoreCase("")) {
			RoleAPI toDept = new RoleAPI(toDepartment);
			t.setAttribute("TRANSFER_TO_DEPT_ID", Long.toString(toDept.getRole().getRoleID()));
			t.setAttribute("TRANSFER_TO_BRANCH_ID", Long.toString(toDept.getRole().getsRoleBranchID()));
			t.setAttribute("TRANSFER_STATUS", inboxName);
			t.setAttribute("FUNCTION_NAME", "TransferData _ dispatchTransferForWS");
		} else {
			t.setAttribute("TRANSFER_TO_DEPT_ID", toDepartment);
			t.setAttribute("TRANSFER_TO_BRANCH_ID", 0);
			t.setAttribute("TRANSFER_STATUS", "Closed");
			t.setAttribute("FUNCTION_NAME", "TransferData _ dispatchTransferForWS");
			Correspondence.completeMainCorrespondence(folderID);
		}
		if (!CurrentESSession.getUserCode().equals(user)) {
			t.setAttribute("DELEGATE_FOR", user);
		}
		if (toUser.length() != 0) {
			UserAPI user2 = new UserAPI(toUser);
			userKey = String.valueOf(user2.getUser().getUserID());
			t.setAttribute("TRANSFER_TO_ID", userKey);
		}
		t.setAttribute("IS_NEW", "1");
		t.setAttribute("TRANSFER_FROM_DEPT", dept);
		t.setAttribute("TRANSFER_FROM_DEPT_ID", Long.toString(fromDept.getRole().getRoleID()));
		t.setAttribute("TRANSFER_FROM_BRANCH_ID", Long.toString(fromDept.getRole().getsRoleBranchID()));
		t.setAttribute("TRANSFER_TO_DEPT", toDepartment);
		t.setAttribute("TRANSFER_FROM_ID", CurrentESSession.getAttributeString("userkey", ""));
		t.setAttribute("TRANSFER_SUBJECT", this.subject);
		if (this.duedate != null) {
			t.setAttribute("DUEDATE", this.duedate);
		}
		if (this.hijriduedate != null) {
			this.hijriduedate = this.hijriduedate.replace("/", "-");
			t.setAttribute("DUEDATE_HIJRI", this.hijriduedate);
		}

		t.setAttribute("TRANSFER_PURPOSE", this.purpose);

		if (this.deliveryTypeId != null && !this.deliveryTypeId.isEmpty()) {
			t.setAttribute("DELIVERY_TYPE", Integer.parseInt(this.deliveryTypeId));
		}
		if (this.physicalRecipientId != null && !this.physicalRecipientId.isEmpty()) {
			t.setAttribute("PHYSICAL_RECIPIENT", Integer.parseInt(this.physicalRecipientId));
		}
		if (this.directResponsibleId != null && !this.directResponsibleId.isEmpty()) {
			t.setAttribute("DIRECT_RESPONSIBLE", Integer.parseInt(this.directResponsibleId));
		}

		t.setAttribute("FILE_NUM", this.fileNb);
		t.setAttribute("ATTACHMENT_NUM", this.attachmentNb);

		t.save(modify);

		TransferHistory th = new TransferHistory();
		th.setAttribute("FOLDER_ID", t.getAttribute("FOLDER_ID"));
		th.setAttribute("TRANSFER_ID", t.getID());
		th.setAttribute("TRANSFER_PRIORITY", this.priority);
		th.setAttribute("TRANSFER_STATUS", inboxName);
		th.setAttribute("TRANSFER_TYPE", type);
		th.setAttribute("TRANSFER_FROM_DEPT", dept);
		th.setAttribute("TRANSFER_TO", toUser);
		th.setAttribute("TRANSFER_TO_DEPT", toDepartment);
		th.setAttribute("TRANSFER_BY", CurrentESSession.getUserCode());
		th.setAttribute("TRANSFER_PARENT", parentTransferID);
		th.setAttribute("TRANSFER_DATE", sysdate);
		th.setAttribute("TRANSFER_FROM", CurrentESSession.getUserCode());
		th.setAttribute("IS_ELECTRONIC", isPhysicalPaper);
		// th.setAttribute("TRANSFER_TO_DEPT_ID", Long.toString(new
		// RoleAPI(toDepartment).getRole().getRoleID()));
		th.setAttribute("TRANSFER_TO_ID", this.transfer_to_id);

		if (!CurrentESSession.getUserCode().equals(user)) {
			th.setAttribute("DELEGATE_FOR", user);
		}
		th.save(modify);

		for (String att : this.arratt) {
			Attachment obj = new Attachment();
			obj.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());

			obj.setAttribute("TRANSFER_ID", t.getID());
			obj.setAttribute("ATTACH_TYPE", "A");
			obj.setAttribute("ATTACH_OWNER", CurrentESSession.getUserCode());
			obj.save(modify);
			ESDocParams docparams = new ESDocParams(new File(att));
			this.htAttachements.put(obj, docparams);
		}
		return t;
	}

	private Transfer dispatchTransferInbox(ModifyFcts modify, String toUser, String toDepartment, String type,
			String inboxName, String user, String dept, String parentTransferID, String isExternal,
			boolean acceptOriginal) throws Exception {
		String userKey = "";

		RoleAPI fromDept = new RoleAPI(dept);
		Date sysdate = new Date();
		Transfer t = new Transfer();
		t.setAttribute("FOLDER_ID", this.folderID);
		t.setAttribute("TRANSFER_FROM", CurrentESSession.getUserCode());
		t.setAttribute("TRANSFER_TO", toUser);
		t.setAttribute("PARENT_TRANSFER", parentTransferID);
		DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
		Calendar cal = Calendar.getInstance();
		t.setAttribute("TRANSFER_DATE", sysdate);
		t.setAttribute("TRANSFER_TIME", dateFormat.format(cal.getTime()));
//		t.setAttribute("TRANSFER_HIJRI_DATE", MOMRAManager.getHijriDate(sysdate, "dd-mm-yyyy"));
		t.setAttribute("TRANSFER_NOTE", this.notes);
		t.setAttribute("TRANSFER_PRIORITY", this.priority);
		t.setAttribute("TRANSFER_TYPE", type);
		t.setAttribute("TRANSFER_BY", CurrentESSession.getUserCode());
		t.setAttribute("ISEXTERNAL", isExternal);
		t.setAttribute("IS_ELECTRONIC", this.isPhysicalPaper);//
		// t.setAttribute("ACCEPT_ORIGINAL", this.originaldocs);
		t.setAttribute("ACCEPT_ORIGINAL", this.originaldocs == null ? 0 : this.originaldocs);
		if (!isExternal.equalsIgnoreCase("1") && !toDepartment.trim().equalsIgnoreCase("")) {
			RoleAPI toDept = new RoleAPI(toDepartment);
			t.setAttribute("TRANSFER_TO_DEPT_ID", Long.toString(toDept.getRole().getRoleID()));
			t.setAttribute("TRANSFER_TO_BRANCH_ID", Long.toString(toDept.getRole().getsRoleBranchID()));
		} else {
			t.setAttribute("TRANSFER_TO_DEPT_ID", toDepartment);
			t.setAttribute("TRANSFER_TO_BRANCH_ID", 0);
		}
		if (!CurrentESSession.getUserCode().equals(user)) {
			t.setAttribute("DELEGATE_FOR", user);
		}
		if (toUser.length() != 0) {
			UserAPI user2 = new UserAPI(toUser);
			userKey = String.valueOf(user2.getUser().getUserID());
			t.setAttribute("TRANSFER_TO_ID", userKey);
		}
		if (!CurrentESSession.getUserCode().equals(user)) {
			t.setAttribute("DELEGATE_FOR", user);
		}
		t.setAttribute("IS_NEW", "1");
		t.setAttribute("TRANSFER_FROM_DEPT", dept);
		t.setAttribute("TRANSFER_FROM_DEPT_ID", Long.toString(fromDept.getRole().getRoleID()));
		t.setAttribute("TRANSFER_FROM_BRANCH_ID", Long.toString(fromDept.getRole().getsRoleBranchID()));
		t.setAttribute("TRANSFER_TO_DEPT", toDepartment);
		t.setAttribute("TRANSFER_FROM_ID", CurrentESSession.getAttributeString("userkey", ""));
		t.setAttribute("TRANSFER_SUBJECT", this.subject);
		if (this.duedate != null) {
			t.setAttribute("DUEDATE", this.duedate);
		}
		if (this.hijriduedate != null) {
			this.hijriduedate = this.hijriduedate.replace("/", "-");
			t.setAttribute("DUEDATE_HIJRI", this.hijriduedate);
		}
		t.setAttribute("TRANSFER_STATUS", inboxName);
		t.setAttribute("FUNCTION_NAME", "TransferData _ dispatchTransferInbox");
		t.setAttribute("TRANSFER_PURPOSE", this.purpose);

		if (this.deliveryTypeId != null && !this.deliveryTypeId.isEmpty()) {
			t.setAttribute("DELIVERY_TYPE", Integer.parseInt(this.deliveryTypeId));
		}
		if (this.physicalRecipientId != null && !this.physicalRecipientId.isEmpty()) {
			t.setAttribute("PHYSICAL_RECIPIENT", Integer.parseInt(this.physicalRecipientId));
		}
		if (this.directResponsibleId != null && !this.directResponsibleId.isEmpty()) {
			t.setAttribute("DIRECT_RESPONSIBLE", Integer.parseInt(this.directResponsibleId));
		}

		t.setAttribute("FILE_NUM", this.fileNb);
		t.setAttribute("ATTACHMENT_NUM", this.attachmentNb);
		t.setAttribute("ACCEPT_ORIGINAL", acceptOriginal ? 1 : 0);
		t.setAttribute("ISPRIVATE", this.isPrivate);

		t.save(modify);

		TransferHistory th = new TransferHistory();
		th.setAttribute("FOLDER_ID", t.getAttribute("FOLDER_ID"));
		th.setAttribute("TRANSFER_ID", t.getID());
		th.setAttribute("TRANSFER_PRIORITY", this.priority);
		th.setAttribute("TRANSFER_STATUS", inboxName);
		th.setAttribute("TRANSFER_TYPE", type);
		th.setAttribute("TRANSFER_FROM_DEPT", dept);
		th.setAttribute("TRANSFER_TO", toUser);
		th.setAttribute("TRANSFER_TO_DEPT", toDepartment);
		th.setAttribute("TRANSFER_BY", CurrentESSession.getUserCode());
		th.setAttribute("TRANSFER_PARENT", parentTransferID);
		th.setAttribute("TRANSFER_DATE", sysdate);
		th.setAttribute("TRANSFER_FROM", CurrentESSession.getUserCode());
		if (!CurrentESSession.getUserCode().equals(user)) {
			th.setAttribute("DELEGATE_FOR", user);
		}
		th.save(modify);

		for (String att : this.arratt) {
			Attachment obj = new Attachment();
			obj.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());

			obj.setAttribute("TRANSFER_ID", t.getID());
			obj.setAttribute("ATTACH_TYPE", "A");
			obj.setAttribute("ATTACH_OWNER", CurrentESSession.getUserCode());
			obj.save(modify);
			ESDocParams docparams = new ESDocParams(new File(att));
			this.htAttachements.put(obj, docparams);
		}
		return t;
	}

	public ObjectList<Transfer> createTransfersTablet(String user, String dept, String userDept) throws Exception {
		long lBegin = System.currentTimeMillis();
		ArrayList<ArrayList<String>> arrerr = new ArrayList();
		ModifyFcts modify = new ModifyFcts(arrerr);
		Date sysdate = new Date();
		ObjectList<Transfer> ret = new ObjectList();
		String createdTransferId = null;
		this.htAttachements = new Hashtable();
		try {
			for (Recepient a : this.arrRecepient) {
				String toUser = "";
				String toDepartment = "";
				switch (a.getType()) {
				case ROLE:
					toDepartment = a.getCode();
					break;
				case USER:
					toUser = a.getCode();
					toDepartment = userDept;
					break;
				}
				Transfer transfer = dispatchTransfer(modify, toUser, toDepartment, a.getTransferType(),
						this.parentTransfer != null ? "Inbox" : "Created", user, dept,
						this.parentTransfer != null ? this.parentTransfer.getID() : "", "0");
				createdTransferId = transfer.getID();
				ret.add(transfer);
			}
			if (this.parentTransfer != null) {
				this.parentTransfer.generateReferenceNumber(modify);
				this.parentTransfer.setAttribute("TRANSFER_STATUS", "Closed");
				this.parentTransfer.setAttribute("FUNCTION_NAME",
						createdTransferId + "TransferData _ createTransfersTablet" + this.parentTransfer.getID());
				this.parentTransfer.setAttribute("TRANSFER_TO", user);
				this.parentTransfer.save(modify);

				TransferHistory th = new TransferHistory();
				th.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
				th.setAttribute("TRANSFER_ID", this.parentTransfer.getAttribute("DKEY"));
				th.setAttribute("TRANSFER_PRIORITY", this.parentTransfer.getAttribute("TRANSFER_PRIORITY"));
				th.setAttribute("TRANSFER_STATUS", this.parentTransfer.getAttribute("TRANSFER_STATUS"));
				th.setAttribute("TRANSFER_TYPE", this.parentTransfer.getAttribute("TRANSFER_TYPE"));
				th.setAttribute("TRANSFER_FROM_DEPT", this.parentTransfer.getAttribute("TRANSFER_FROM_DEPT"));
				th.setAttribute("TRANSFER_TO", this.parentTransfer.getAttribute("TRANSFER_TO"));
				th.setAttribute("TRANSFER_TO_DEPT", this.parentTransfer.getAttribute("TRANSFER_TO_DEPT"));
				th.setAttribute("TRANSFER_BY", user);
				th.setAttribute("TRANSFER_DATE", sysdate);
				th.setAttribute("TRANSFER_FROM", user);
				th.save(modify);
			}
			if (!this.arrHideAtt.isEmpty()) {
				for (String hideAtt : this.arrHideAtt) {
					AttachementHide ah = new AttachementHide();
					ah.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
					ah.setAttribute("TRANSFER_ID", createdTransferId);
					ah.setAttribute("ATTACHEMENT_ID", hideAtt);
					ah.setAttribute("CREATION_DATE", sysdate);
					ah.setAttribute("CREATED_BY", user);
					ah.save(modify);
				}
			}
			modify.commitDBUtilPool();
			doAttachementJob();
			long lEnd = System.currentTimeMillis();
			modify.doJobOnCommit(Long.valueOf(lEnd - lBegin));
		} catch (Exception e) {
			modify.rollBackDBUtilPool();
			throw e;
		} finally {
			modify.closeDBUtilPool();
		}
		return ret;
	}
	
// added by mahmoud
	public ObjectList<Transfer> createRedirectTransfersTablet(String user, String dept, String userDept) throws Exception {
		long lBegin = System.currentTimeMillis();
		ArrayList<ArrayList<String>> arrerr = new ArrayList();
		ModifyFcts modify = new ModifyFcts(arrerr);
		Date sysdate = new Date();
		ObjectList<Transfer> ret = new ObjectList();
		String createdTransferId = null;
		this.htAttachements = new Hashtable();
		try {
			for (Recepient a : this.arrRecepient) {
				String toUser = "";
				String toDepartment = "";
				switch (a.getType()) {
				case ROLE:
					toDepartment = a.getCode();
					break;
				case USER:
					toUser = a.getCode();
					toDepartment = userDept;
					break;
				}
				Transfer transfer = dispatchTransfer(modify, toUser, toDepartment, a.getTransferType(),
						this.parentTransfer != null ? "Inbox" : "Created", user, dept,
						this.parentTransfer != null ? this.parentTransfer.getID() : "", "0");
				createdTransferId = transfer.getID();
				ret.add(transfer);
			}
			if (this.parentTransfer != null) {
				this.parentTransfer.generateReferenceNumber(modify);
				this.parentTransfer.setAttribute("TRANSFER_STATUS", "Retransfer");
				this.parentTransfer.setAttribute("FUNCTION_NAME",
						createdTransferId + "TransferData _ createRedirectTransfersTablet" + this.parentTransfer.getID());
				this.parentTransfer.setAttribute("TRANSFER_TO", user);
				this.parentTransfer.save(modify);

				TransferHistory th = new TransferHistory();
				th.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
				th.setAttribute("TRANSFER_ID", this.parentTransfer.getAttribute("DKEY"));
				th.setAttribute("TRANSFER_PRIORITY", this.parentTransfer.getAttribute("TRANSFER_PRIORITY"));
				th.setAttribute("TRANSFER_STATUS", this.parentTransfer.getAttribute("TRANSFER_STATUS"));
				th.setAttribute("TRANSFER_TYPE", this.parentTransfer.getAttribute("TRANSFER_TYPE"));
				th.setAttribute("TRANSFER_FROM_DEPT", this.parentTransfer.getAttribute("TRANSFER_FROM_DEPT"));
				th.setAttribute("TRANSFER_TO", this.parentTransfer.getAttribute("TRANSFER_TO"));
				th.setAttribute("TRANSFER_TO_DEPT", this.parentTransfer.getAttribute("TRANSFER_TO_DEPT"));
				th.setAttribute("TRANSFER_BY", user);
				th.setAttribute("TRANSFER_DATE", sysdate);
				th.setAttribute("TRANSFER_FROM", user);
				th.save(modify);
			}
			if (!this.arrHideAtt.isEmpty()) {
				for (String hideAtt : this.arrHideAtt) {
					AttachementHide ah = new AttachementHide();
					ah.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
					ah.setAttribute("TRANSFER_ID", createdTransferId);
					ah.setAttribute("ATTACHEMENT_ID", hideAtt);
					ah.setAttribute("CREATION_DATE", sysdate);
					ah.setAttribute("CREATED_BY", user);
					ah.save(modify);
				}
			}
			modify.commitDBUtilPool();
			doAttachementJob();
			long lEnd = System.currentTimeMillis();
			modify.doJobOnCommit(Long.valueOf(lEnd - lBegin));
		} catch (Exception e) {
			modify.rollBackDBUtilPool();
			throw e;
		} finally {
			modify.closeDBUtilPool();
		}
		return ret;
	}

	public ObjectList<Transfer> createTransfersTablet(String user, String dept, String userDept, boolean isTaamim)
			throws Exception {
		long lBegin = System.currentTimeMillis();
		ArrayList<ArrayList<String>> arrerr = new ArrayList();
		ModifyFcts modify = new ModifyFcts(arrerr);
		Date sysdate = new Date();
		ObjectList<Transfer> ret = new ObjectList();
		String createdTransferId = null;
		this.htAttachements = new Hashtable();
		try {
			for (Recepient a : this.arrRecepient) {
				String toUser = "";
				String toDepartment = "";
				switch (a.getType()) {
				case ROLE:
					toDepartment = a.getCode();
					break;
				case USER:
					toUser = a.getCode();
					toDepartment = userDept;
					break;
				}
				Transfer transfer = dispatchTransfer(modify, toUser, toDepartment, a.getTransferType(),
						this.parentTransfer != null ? "Inbox" : "Created", user, dept,
						this.parentTransfer != null ? this.parentTransfer.getID() : "", "0");
				createdTransferId = transfer.getID();
				ret.add(transfer);
			}
			if (this.parentTransfer != null && !isTaamim) {
				this.parentTransfer.generateReferenceNumber(modify);
				this.parentTransfer.setAttribute("TRANSFER_STATUS", "Closed");
				this.parentTransfer.setAttribute("FUNCTION_NAME",
						createdTransferId + "TransferData _ createTransfersTablet" + this.parentTransfer.getID());
				this.parentTransfer.setAttribute("TRANSFER_TO", user);
				this.parentTransfer.save(modify);

				TransferHistory th = new TransferHistory();
				th.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
				th.setAttribute("TRANSFER_ID", this.parentTransfer.getAttribute("DKEY"));
				th.setAttribute("TRANSFER_PRIORITY", this.parentTransfer.getAttribute("TRANSFER_PRIORITY"));
				th.setAttribute("TRANSFER_STATUS", this.parentTransfer.getAttribute("TRANSFER_STATUS"));
				th.setAttribute("TRANSFER_TYPE", this.parentTransfer.getAttribute("TRANSFER_TYPE"));
				th.setAttribute("TRANSFER_FROM_DEPT", this.parentTransfer.getAttribute("TRANSFER_FROM_DEPT"));
				th.setAttribute("TRANSFER_TO", this.parentTransfer.getAttribute("TRANSFER_TO"));
				th.setAttribute("TRANSFER_TO_DEPT", this.parentTransfer.getAttribute("TRANSFER_TO_DEPT"));
				th.setAttribute("TRANSFER_BY", user);
				th.setAttribute("TRANSFER_DATE", sysdate);
				th.setAttribute("TRANSFER_FROM", user);
				th.save(modify);
			}
			if (!this.arrHideAtt.isEmpty()) {
				for (String hideAtt : this.arrHideAtt) {
					AttachementHide ah = new AttachementHide();
					ah.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
					ah.setAttribute("TRANSFER_ID", createdTransferId);
					ah.setAttribute("ATTACHEMENT_ID", hideAtt);
					ah.setAttribute("CREATION_DATE", sysdate);
					ah.setAttribute("CREATED_BY", user);
					ah.save(modify);
				}
			}
			modify.commitDBUtilPool();
			doAttachementJob();
			long lEnd = System.currentTimeMillis();
			modify.doJobOnCommit(Long.valueOf(lEnd - lBegin));
		} catch (Exception e) {
			modify.rollBackDBUtilPool();
			throw e;
		} finally {
			modify.closeDBUtilPool();
		}
		return ret;
	}

	public ObjectList<Transfer> createTransfersWebService2(String user, String dept, String dept2) throws Exception {
		user = URLDecoder.decode(user, "UTF-8");
		dept = URLDecoder.decode(dept, "UTF-8");
		long lBegin = System.currentTimeMillis();
		ArrayList<ArrayList<String>> arrerr = new ArrayList();
		ModifyFcts modify = new ModifyFcts(arrerr);
		Date sysdate = new Date();
		ObjectList<Transfer> ret = new ObjectList();
		String createdTransferId = null;
		this.htAttachements = new Hashtable();
		Transfer transfer = null;
		try {
			for (Recepient a : this.arrRecepient) {
				String toUser = "";
				String toDepartment = "";
				String transferType = "";
				if (this.parentTransfer != null) {
					FolderTransfer folderTransfer = new FolderTransfer()
							.getFolderTransferFromTrans(this.parentTransfer.getID());
					transferType = folderTransfer.getStringAttribute("TYPE", "");
				}
				switch (a.getType()) {
				case ROLE:
					toDepartment = a.getCode();
					break;
				case USER:
					toUser = a.getCode();
					toDepartment = CurrentESSession.getAttributeString("ctsDepartment", "");
					break;
				}

				String isExternal = a.getIsExternal() == "1" ? "1" : "0";
				if (toDepartment == null || toDepartment.trim().equalsIgnoreCase("")) {
					toDepartment = dept;
				}
				transfer = dispatchTransferForWS(modify, toUser, toDepartment, a.getTransferType(),
						this.parentTransfer != null ? "Inbox" : "Created", user, dept,
						this.parentTransfer != null ? this.parentTransfer.getID() : "", isExternal);
				createdTransferId = transfer.getID();
				ret.add(transfer);
				if (this.parentTransfer != null) {
					this.parentTransfer.generateReferenceNumber(modify);
					this.parentTransfer.setAttribute("TRANSFER_STATUS", "Closed");
					this.parentTransfer.setAttribute("FUNCTION_NAME", createdTransferId
							+ "TransferData _ createTransfersWebService2" + this.parentTransfer.getID());
					this.parentTransfer.save(modify);

					TransferHistory th = new TransferHistory();
					th.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
					th.setAttribute("TRANSFER_ID", this.parentTransfer.getAttribute("DKEY"));
					th.setAttribute("TRANSFER_PRIORITY", this.parentTransfer.getAttribute("TRANSFER_PRIORITY"));
					th.setAttribute("TRANSFER_STATUS", this.parentTransfer.getAttribute("TRANSFER_STATUS"));
					th.setAttribute("TRANSFER_TYPE", this.parentTransfer.getAttribute("TRANSFER_TYPE"));
					th.setAttribute("TRANSFER_FROM_DEPT", this.parentTransfer.getAttribute("TRANSFER_FROM_DEPT"));
					th.setAttribute("TRANSFER_TO", this.parentTransfer.getAttribute("TRANSFER_TO"));
					th.setAttribute("TRANSFER_TO_DEPT", this.parentTransfer.getAttribute("TRANSFER_TO_DEPT"));
					th.setAttribute("TRANSFER_BY", CurrentESSession.getUserCode());
					th.setAttribute("TRANSFER_DATE", sysdate);
					th.setAttribute("TRANSFER_FROM", CurrentESSession.getUserCode());
					if (!CurrentESSession.getUserCode().equals(user)) {
						th.setAttribute("DELEGATE_FOR", user);
					}
					th.save(modify);
				}
				if (!this.arrHideAtt.isEmpty()) {
					for (String hideAtt : this.arrHideAtt) {
						AttachementHide ah = new AttachementHide();
						ah.setAttribute("FOLDER_ID", this.parentTransfer.getFolderID());
						ah.setAttribute("TRANSFER_ID", createdTransferId);
						ah.setAttribute("ATTACHEMENT_ID", hideAtt);
						ah.setAttribute("CREATION_DATE", sysdate);
						ah.setAttribute("CREATED_BY", CurrentESSession.getUserCode());
						ah.save(modify);
					}
				}

				ArrayList<ArrayList<String>> errorMessages = modify.getErrorMessages();
				if (errorMessages.size() == 0) {
					transfer.save();
					modify.commitDBUtilPool();
					doAttachementJob();
					long lEnd = System.currentTimeMillis();
					modify.doJobOnCommit(Long.valueOf(lEnd - lBegin));

				} else {
					throw new Exception("An error ocurred while transfering the document");
				}
			}
		} catch (Exception e) {
			modify.rollBackDBUtilPool();
			throw e;
		} finally {
			modify.closeDBUtilPool();
		}
		return ret;
	}

	public void setRecepient(Recepient recepient) {
		this.arrRecepient = new ArrayList();
		this.arrRecepient.add(recepient);

	}
}
