package es.rest;

import java.util.List;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.codehaus.jackson.annotate.JsonProperty;

import es.ipadCts.annotations.AnnotationsReqVO.Notes;

@XmlRootElement
public class IncomingCorrespondence {

	@XmlElement
	private String Token;
	@XmlElement
	private String UserName;
	public String getUserName() {
		return UserName;
	}



	public void setUserName(String userName) {
		UserName = userName;
	}



	@XmlElement
	private String ActionByUser;
	@XmlElement
	private String Subject;
	@XmlElement
	private String Body;
	@XmlElement
	private int ReceivingEntity;
	@XmlElement
	private int SendingEntity;
	@XmlElement
	private int ServiceType;
	@XmlElement
	private String External_Reference_Number;
	@XmlElement
	private String External_reference_date_greg;
	@XmlElement
	private String External_reference_date_hijri;
	@XmlElement
	private int Privacy;
	@XmlElement
	private int Priority;
	@XmlElement
	private int Classification;
	@XmlElement
	private String NumberOfAttachment;
	@XmlElement
	private String Note;
	@XmlElement
	private int CorrespondenceType;
	@XmlElement
	private String identityNumber;
	@XmlElement
	private String phoneNumber;
	@XmlElement
	private int MainSubject;
	@XmlElement
	private int SubSubject;
	@XmlElement
	private List<Attachment> attachments;
	@XmlElement
	private List<Person> persons;
	@XmlElement
	private String ReferenceNumber;
	@XmlElement
	private String LinkedReferenceNumber;
	@XmlElement
	private String VersionNumber;
	@XmlElement
	private String folderID;
	@XmlElement
	private String AcceptOriginal;
	@XmlElement
 	private String isDraft;
	@XmlElement
 	private String CCInternal;
	@XmlElement
 	private String CCExternal;
	@XmlElement
	private int Index;
	@XmlElement(required = true)
	private String OrgName;
	@XmlElement
	private String Year;
	@XmlElement
	private String empNo ;
	@XmlElement
	int Size;
	
	public static class Attachment { 
		
		@XmlElement
		private String FileName;
		@XmlElement
		private String content;
		@XmlElement
		private String docTypeId;
		
		@XmlElement
		private String isInMainMail;
		
		@XmlElement
		private String momraAttachmentId;
		
		public String getFileName() {
			return FileName;
		}
		public void setFileName(String fileName) {
			FileName = fileName;
		}
		public String getContent() {
			return content;
		}
		public void setContent(String content) {
			this.content = content;
		}
		public String getDocTypeId() {
			return docTypeId;
		}
		public void setDocTypeId(String docTypeId) {
			this.docTypeId = docTypeId;
		}
		public String getIsInMainMail() {
			return isInMainMail;
		}
		public void setIsInMainMail(String isInMainMail) {
			this.isInMainMail = isInMainMail;
		}
		public String getMomraAttachmentId() {
			return momraAttachmentId;
		}
		public void setMomraAttachmentId(String momraAttachmentId) {
			this.momraAttachmentId = momraAttachmentId;
		}
		}
	
	public static class Person
	{
		@XmlElement
		private String citizenId;
		@XmlElement
		private String citizenName;
		@XmlElement
		private String citizenNumber;
		@XmlElement
		public String getCitizenId() {
			return citizenId;
		}

		public void setCitizenId(String citizenId) {
			this.citizenId = citizenId;
		}

		public String getCitizenName() {
			return citizenName;
		}

		public void setCitizenName(String citizenName) {
			this.citizenName = citizenName;
		}

		public String getCitizenNumber() {
			return citizenNumber;
		}

		public void setCitizenNumber(String citizenNumber) {
			this.citizenNumber = citizenNumber;
		}
		
		
		
	}



	public String getToken() {
		return Token;
	}



	public void setToken(String token) {
		Token = token;
	}



	public String getSubject() {
		return Subject;
	}



	public void setSubject(String subject) {
		Subject = subject;
	}



	public String getBody() {
		return Body;
	}



	public void setBody(String body) {
		Body = body;
	}



	public int getReceivingEntity() {
		return ReceivingEntity;
	}



	public void setReceivingEntity(int receivingEntity) {
		ReceivingEntity = receivingEntity;
	}



	public int getIndex() {
		return Index;
	}



	public void setIndex(int index) {
		Index = index;
	}



	public String getOrgName() {
		return OrgName;
	}



	public void setOrgName(String orgName) {
		OrgName = orgName;
	}



	public String getYear() {
		return Year;
	}



	public void setYear(String year) {
		Year = year;
	}



	public String getEmpNo() {
		return empNo;
	}



	public void setEmpNo(String empNo) {
		this.empNo = empNo;
	}



	public int getSize() {
		return Size;
	}



	public void setSize(int size) {
		Size = size;
	}



	public int getSendingEntity() {
		return SendingEntity;
	}



	public void setSendingEntity(int sendingEntity) {
		SendingEntity = sendingEntity;
	}



	public int getServiceType() {
		return ServiceType;
	}



	public void setServiceType(int serviceType) {
		ServiceType = serviceType;
	}



	public String getExternal_Reference_Number() {
		return External_Reference_Number;
	}



	public void setExternal_Reference_Number(String external_Reference_Number) {
		External_Reference_Number = external_Reference_Number;
	}



	public String getExternal_reference_date_greg() {
		return External_reference_date_greg;
	}



	public void setExternal_reference_date_greg(String external_reference_date_greg) {
		External_reference_date_greg = external_reference_date_greg;
	}



	public String getExternal_reference_date_hijri() {
		return External_reference_date_hijri;
	}



	public void setExternal_reference_date_hijri(String external_reference_date_hijri) {
		External_reference_date_hijri = external_reference_date_hijri;
	}



	public int getPrivacy() {
		return Privacy;
	}



	public void setPrivacy(int privacy) {
		Privacy = privacy;
	}



	public int getPriority() {
		return Priority;
	}



	public void setPriority(int priority) {
		Priority = priority;
	}



	public int getClassification() {
		return Classification;
	}



	public void setClassification(int classification) {
		Classification = classification;
	}



	public String getNumberOfAttachment() {
		return NumberOfAttachment;
	}



	public void setNumberOfAttachment(String numberOfAttachment) {
		NumberOfAttachment = numberOfAttachment;
	}



	public String getNote() {
		return Note;
	}



	public void setNote(String note) {
		Note = note;
	}



	public int getCorrespondenceType() {
		return CorrespondenceType;
	}



	public void setCorrespondenceType(int correspondenceType) {
		CorrespondenceType = correspondenceType;
	}



	public String getIdentityNumber() {
		return identityNumber;
	}



	public void setIdentityNumber(String identityNumber) {
		this.identityNumber = identityNumber;
	}



	public String getPhoneNumber() {
		return phoneNumber;
	}



	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}



	public int getMainSubject() {
		return MainSubject;
	}



	public void setMainSubject(int mainSubject) {
		MainSubject = mainSubject;
	}



	public int getSubSubject() {
		return SubSubject;
	}



	public void setSubSubject(int subSubject) {
		SubSubject = subSubject;
	}



	public List<Attachment> getAttachments() {
		return attachments;
	}



	public void setAttachments(List<Attachment> attachments) {
		this.attachments = attachments;
	}



	public String getReferenceNumber() {
		return ReferenceNumber;
	}



	public void setReferenceNumber(String referenceNumber) {
		ReferenceNumber = referenceNumber;
	}

 
 
	public String getLinkedReferenceNumber() {
		return LinkedReferenceNumber;
	}



	public void setLinkedReferenceNumber(String linkedReferenceNumber) {
		LinkedReferenceNumber = linkedReferenceNumber;
	}
	
	public String getVersionNumber() {
		return VersionNumber;
	}



	public void setVersionNumber(String versionNumber) {
		VersionNumber = versionNumber;
	}



	public String getFolderID() {
		return folderID;
	}



	public void setFolderID(String folderID) {
		this.folderID = folderID;
	}



	public String getAcceptOriginal() {
		return AcceptOriginal;
	}



	public void setAcceptOriginal(String acceptOriginal) {
		AcceptOriginal = acceptOriginal;
	}



	public String getActionByUser() {
		return ActionByUser;
	}



	public void setActionByUser(String actionByUser) {
		ActionByUser = actionByUser;
	}



	public String getIsDraft() {
		return isDraft;
	}



	public void setIsDraft(String isDraft) {
		this.isDraft = isDraft;
	}



	public String getCCInternal() {
		return CCInternal;
	}



	public void setCCInternal(String cCInternal) {
		CCInternal = cCInternal;
	}



	public String getCCExternal() {
		return CCExternal;
	}



	public void setCCExternal(String cCExternal) {
		CCExternal = cCExternal;
	}



	public List<Person> getPersons() {
		return persons;
	}



	public void setPersons(List<Person> persons) {
		this.persons = persons;
	}
	
	
	
	


 
	
 
 }
