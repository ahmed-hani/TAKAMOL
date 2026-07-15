package es.mail;

import java.io.File;
import java.io.FileReader;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;

import javax.mail.internet.MimeUtility;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.net.clsMail;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.ctsc.objects.CTSExternalOrganization;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.FolderPrivacy;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.TransferPriority;
import es.cls.ctsc.objects.TransferPurpose;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.uri.ESURI;
import freemarker.template.SimpleHash;
import freemarker.template.Template;
import freemarker.template.TemplateException;

public class CTSMail {
	private String from;
	private String to;
	private String cc;
	private String subject;
	private String body;
	private ArrayList<ESURI> attachments;

	public CTSMail(String from, String to, String cc, String subject, String body, ArrayList<ESURI> attachments) {
		this.from = from;
		this.to = to;
		this.cc = cc;
		this.subject = subject;
		this.body = body;
		this.attachments = attachments;
	}

	public String getTo() {
		return this.to;
	}

	public void setTo(String to) {
		this.to = to;
	}

	public String getCc() {
		return this.cc;
	}

	public void setCc(String cc) {
		this.cc = cc;
	}

	public String getSubject() {
		return this.subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getFrom() {
		return this.from;
	}

	public void setFrom(String from) {
		this.from = from;
	} 

	public String getBody() {
		return this.body;
	}

	public void setBody(String body) {
		this.body = body;
	}

	public ArrayList<ESURI> getAttachments() {
		return this.attachments;
	}

	public void setAttachments(ArrayList<ESURI> attachments) {
		this.attachments = attachments;
	}

	public void send() throws Exception {
		clsMail mailer = new clsMail("ctsc", this.from, this.to, this.subject);
		mailer.setCharset("UTF-8");
		if ((this.cc != null) && (this.cc.length() > 0)) {
			mailer.addCC(this.cc);
		}
		mailer.setSubject(MimeUtility.encodeText(this.subject, "utf-8", "B"));
		if (this.attachments != null) {
			for (ESURI att : this.attachments) {
				mailer.addFile(att.getFileObject().getPath(), att.getFileObject().getName(), "");
			}
		}
		mailer.setText(this.body);
		mailer.sendMail();
	}

	public static void sendMailForTransfer(String data) {
		try {
			JSONObject jsonOb = new JSONObject(data);
			JSONArray jsonTransfers = jsonOb.getJSONArray("transfers");
			SimpleHash shRoot = null;
			Template mailForTransfertpl = new Template("MailForTransfer",new FileReader(new File("apps/SAU/templates/notifications/mailForTransfer.html")));
			for (int i = 0; i < jsonTransfers.length(); i++) {
				String toEmail = "";
				String toContact = "";
				String refereneceNumber = "";
				String subjectCorr = "";
				String dateRegistered = "";
				String priorityText = "";
				String privacyText = "";
				String sendingOrg = "";
				String body = "";
				String[] docs = null;
				JSONObject jsonTrans = (JSONObject) jsonTransfers.get(i);

				String fromUser = "admin@everteam-mea.com";
				String purposeName = new TransferPurpose(jsonTrans.getString("Purpose")).getPurposeName();
				String TransferredBy = new UserAPI(Long.parseLong(jsonOb.get("token").toString())).getUser()
						.getUserFirstName();

				String recId = jsonTrans.get("RecipientGctId").toString();
				String isContact = jsonTrans.get("RecipientIsContact").toString();
				String isGroup = jsonTrans.get("RecipientIsGroup").toString();
				String isExternal = jsonTrans.has("isExternal") ? jsonTrans.get("isExternal").toString() : "false";
				String dueDate = jsonTrans.getString("TransferDueDate").toString();
				String date = CTSUtilities.convertDateFormatTime(dueDate);
				if ((!isGroup.equalsIgnoreCase("true")) && (!isExternal.equalsIgnoreCase("true"))) {
					if (isContact.equalsIgnoreCase("true")) {
						toContact = new UserAPI(Long.parseLong(recId)).getUser().getUserFirstName();
						toContact = "Dear <b>" + toContact + "</b>,";
						if (CTSUtilities.checkServiceEmail(recId)) {
							toEmail = new UserAPI(Long.parseLong(recId)).getUser().getUserEMail();
						}
					} else {
						List<String> list = CTSTransferEntity.getStructReceiversForStructure(recId);
						String roleName = new RoleAPI(Long.parseLong(recId)).getRole().getRoleName();
						List<Object> listTo = new ArrayList();
						for (String user : list) {
							if (CTSUtilities.checkServiceEmail(user)) {
								String email = new UserAPI(Long.parseLong(user)).getUser().getUserEMail();
								listTo.add(email);
							}
						}
						if (!listTo.isEmpty()) {
							toEmail = StringUtils.join(listTo, ";");
						}
						toContact = "Dear <b>" + roleName + "</b> Users,";
					}
				}
				String docId = jsonOb.get("document").toString();
				docs = docId.split(",");
				for (int j = 0; j < docs.length; j++) {
					Correspondence corr = new Correspondence(docs[j]);
					refereneceNumber = corr.getStringAttribute("REFERENCE_NUMBER");
					subjectCorr = corr.getStringAttribute("LABEL");
					dateRegistered = corr.getStringAttribute("REGISTERED_DATE");
					priorityText = TransferPriority.getPriorityNameById(corr.getStringAttribute("PRIORITY"));
					privacyText = FolderPrivacy.getPrivacyNameById(corr.getStringAttribute("PRIVACY"));
					sendingOrg = getSourceOrgName(corr.getStringAttribute("SOURCE"), corr.getStringAttribute("TYPE"), "AR");
					
					shRoot = new SimpleHash();
					shRoot.put("toContact", toContact);
					shRoot.put("date", date);
					shRoot.put("TransferredBy", TransferredBy);
					shRoot.put("purposeName", purposeName);
					shRoot.put("refereneceNumber", refereneceNumber);
					shRoot.put("sendingOrg", sendingOrg);
					shRoot.put("subjectCorr", subjectCorr);
					shRoot.put("dateRegistered", dateRegistered);
					shRoot.put("priorityText", priorityText);
					shRoot.put("privacyText", privacyText);
					
					
					Writer out = new StringWriter();
					try {
						mailForTransfertpl.process(shRoot, new PrintWriter(out));
					} catch (TemplateException e) {
						e.printStackTrace();
					}

					body = out.toString();
					
					String value = "CMS - Correspondence No. " + refereneceNumber + " � New Correspondence ";
					byte[] ptext = value.getBytes();
					String subjectMail = new String(ptext, "UTF-8");
					ArrayList<ESURI> att = new ArrayList();
					if (!toEmail.equalsIgnoreCase("")) {
						CTSMail ctsMail = new CTSMail(fromUser, toEmail, "", subjectMail, body, att);
						ctsMail.send();
					}
				}
			}
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	public static void sendMailForComplete(String transferId) {
		try {
			SimpleHash shRoot = null;
			Template mailForCompletetpl = new Template("MailForComplete",new FileReader(new File("apps/SAU/templates/notifications/mailForComplete.html")));
			
			String toEmail = "";
			String toContact = "";
			String refereneceNumber = "";
			String subjectCorr = "";
			String dateRegistered = "";
			String priorityText = "";
			String privacyText = "";
			String sendingOrg = "";
			String receivingOrg = "";
			String body = "";
			Transfer firstTransfer = Transfer.getFirstTransfer(transferId);

			String fromUser = "admin@everteam-mea.com";

			String recId = firstTransfer.getStringAttribute("TRANSFER_FROM", "");
			if (!recId.equalsIgnoreCase("")) {
				recId = String.valueOf(new UserAPI(recId).getUser().getUserID());
			}
			if (!recId.equalsIgnoreCase("")) {
				toContact = new UserAPI(Long.parseLong(recId)).getUser().getUserFirstName();
				toContact = "Dear <b>" + toContact + "</b>,";
				if (CTSUtilities.checkServiceEmail(recId)) {
					toEmail = new UserAPI(Long.parseLong(recId)).getUser().getUserEMail();
				}
			}
			String docId = firstTransfer.getFolderID();
			Correspondence corr = new Correspondence(docId);
			refereneceNumber = corr.getStringAttribute("REFERENCE_NUMBER");
			subjectCorr = corr.getStringAttribute("LABEL");
			dateRegistered = corr.getStringAttribute("REGISTERED_DATE");
			priorityText = TransferPriority.getPriorityNameById(corr.getStringAttribute("PRIORITY"));
			privacyText = FolderPrivacy.getPrivacyNameById(corr.getStringAttribute("PRIVACY"));
			sendingOrg = getSourceOrgName(corr.getStringAttribute("SOURCE"), corr.getStringAttribute("TYPE"), "AR");
			receivingOrg = corr.getStringAttribute("TARGET_NAME");
			
			shRoot = new SimpleHash();
			shRoot.put("toContact", toContact);
			shRoot.put("refereneceNumber", refereneceNumber);
			shRoot.put("sendingOrg", sendingOrg);
			shRoot.put("subjectCorr", subjectCorr);
			shRoot.put("dateRegistered", dateRegistered);
			shRoot.put("priorityText", priorityText);
			shRoot.put("privacyText", privacyText);
			shRoot.put("receivingOrg", receivingOrg);
			
			Writer out = new StringWriter();
			try {
				mailForCompletetpl.process(shRoot, new PrintWriter(out));
			} catch (TemplateException e) {
				e.printStackTrace();
			}

			body = out.toString();

			String value = "CMS - Correspondence No. " + refereneceNumber + " � Complete ";
			byte[] ptext = value.getBytes();
			String subjectMail = new String(ptext, "UTF-8");
			ArrayList<ESURI> att = new ArrayList();
			if (!toEmail.equalsIgnoreCase("")) {
				CTSMail ctsMail = new CTSMail(fromUser, toEmail, "", subjectMail, body, att);
				ctsMail.send();
			}
		} catch (Exception e) {
			System.out.println(e);
		}
	}

	public static void sendMailforOverdue(String transferId) {
		try {
			SimpleHash shRoot = null;
			Template mailforOverduetpl = new Template("MailforOverdue",new FileReader(new File("apps/SAU/templates/notifications/mailforOverdue.html")));
			
			String toEmail = "";
			String toContact = "";
			String refereneceNumber = "";
			String subjectCorr = "";
			String dateRegistered = "";
			String priorityText = "";
			String privacyText = "";
			String sendingOrg = "";
			String receivingOrg = "";
			String body = "";
			String dueDate = "";
			Transfer transfer = new Transfer(transferId);
			String fromUser = "admin@everteam-mea.com";

			String recId = transfer.getStringAttribute("TRANSFER_TO", "");
			if (!recId.equalsIgnoreCase("")) {
				recId = String.valueOf(new UserAPI(recId).getUser().getUserID());
			}
			String depId = transfer.getStringAttribute("TRANSFER_TO_DEPT", "");
			if (!depId.equalsIgnoreCase("")) {
				depId = String.valueOf(new RoleAPI(recId).getRole().getRoleID());
			}
			if (!recId.equalsIgnoreCase("")) {
				toContact = new UserAPI(Long.parseLong(recId)).getUser().getUserFirstName();
				toContact = "Dear <b>" + toContact + "</b>,";
				if (CTSUtilities.checkServiceEmail(recId)) {
					toEmail = new UserAPI(Long.parseLong(recId)).getUser().getUserEMail();
				}
			} else if (!depId.equalsIgnoreCase("")) {
				List<String> list = CTSTransferEntity.getStructReceiversForStructure(depId);
				String roleName = new RoleAPI(Long.parseLong(depId)).getRole().getRoleName();
				List<Object> listTo = new ArrayList();
				for (String user : list) {
					if (CTSUtilities.checkServiceEmail(user)) {
						String email = new UserAPI(Long.parseLong(user)).getUser().getUserEMail();
						listTo.add(email);
					}
				}
				if (!listTo.isEmpty()) {
					toEmail = StringUtils.join(listTo, ";");
				}
				toContact = "Dear <b>" + roleName + "</b> Users,";
			}
			String docId = transfer.getFolderID();
			Correspondence corr = new Correspondence(docId);
			refereneceNumber = corr.getStringAttribute("REFERENCE_NUMBER");
			subjectCorr = corr.getStringAttribute("LABEL");
			dateRegistered = corr.getStringAttribute("REGISTERED_DATE");
			priorityText = TransferPriority.getPriorityNameById(corr.getStringAttribute("PRIORITY"));
			privacyText = FolderPrivacy.getPrivacyNameById(corr.getStringAttribute("PRIVACY"));
			sendingOrg = getSourceOrgName(corr.getStringAttribute("SOURCE"), corr.getStringAttribute("TYPE"), "AR");
			receivingOrg = corr.getStringAttribute("TARGET_NAME");
			dueDate = transfer.getStringAttribute("DUEDATE", "");
			

			shRoot = new SimpleHash();
			shRoot.put("toContact", toContact);
			shRoot.put("refereneceNumber", refereneceNumber);
			shRoot.put("sendingOrg", sendingOrg);
			shRoot.put("subjectCorr", subjectCorr);
			shRoot.put("dateRegistered", dateRegistered);
			shRoot.put("priorityText", priorityText);
			shRoot.put("privacyText", privacyText);
			shRoot.put("receivingOrg", receivingOrg);
			shRoot.put("dueDate", dueDate);
			
			Writer out = new StringWriter();
			try {
				mailforOverduetpl.process(shRoot, new PrintWriter(out));
			} catch (TemplateException e) {
				e.printStackTrace();
			}

			body = out.toString();

			String value = "CMS - Correspondence No. " + refereneceNumber + " � Reminder ";
			byte[] ptext = value.getBytes();
			String subjectMail = new String(ptext, "UTF-8");
			ArrayList<ESURI> att = new ArrayList();
			if (!toEmail.equalsIgnoreCase("")) {
				CTSMail ctsMail = new CTSMail(fromUser, toEmail, "", subjectMail, body, att);
				ctsMail.send();
			}
		} catch (Exception e) {
			System.out.println(e);
		}
	}
	
	public static String getSourceOrgName(String orgId, String CorrespType, String language) {
		String orgName = "";
		try {
			if(CorrespType.equals("Incoming") && !orgId.equals("")) {
				CTSExternalOrganization extOrg = new CTSExternalOrganization(orgId);
				if(extOrg != null) {
					orgName = language.equals("AR")?(String)extOrg.getAttribute("ORG_NAME_AR"):(String)extOrg.getAttribute("ORG_NAME");
				}
			}else if (!orgId.equals("")) {
				RoleAPI role = new RoleAPI(orgId);
				if(role != null) {
					orgName = language.equals("AR")?(String)role.getRole().getSuppField("DESCRIPTION_AR"):(String)role.getRole().getSuppField("DESCRIPTION");
				}
			}
			
		}catch (Exception e) {
			e.printStackTrace();
		}
		return orgName;
	}
}
