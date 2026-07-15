package es.rest;

import java.util.List;

 

public class DocumentDetails{
	private boolean scucess;
	private String  Message;
	List<Document> Documents;
	
	

public boolean isScucess() {
		return scucess;
	}
	public void setScucess(boolean scucess) {
		this.scucess = scucess;
	}
	public String getMessage() {
		return Message;
	}
	public void setMessage(String message) {
		Message = message;
	}
	public List<Document> getDocuments() {
		return Documents;
	}
	public void setDocuments(List<Document> documents) {
		Documents = documents;
	}
   public class Document {
	public Document() {
 		// TODO Auto-generated constructor stub
	}



	
	private String folder_Id;
	private String type;
	private String type_ar;
	private String subject;
	private String reference_Number;
	private String note;
	private String creation_Date;
	private String creation_Date_Hijri;
	private String privacy;
	private String priority;
	private String attachment_Description;
	private String national_Id;
	private String phone_Number;
	private String eXTERNAL_REFERENCE;
	private String eXTERNAL_REF_DATE;
	private String eXTERNAL_REF_DATE_HIJRI;
	private String source;
	private String agency;
	private String branchname;
	private String target;
	
	private String transfer_from_dept_AR;
	private String transfer_To_dept_AR;
	private String transfer_from_AR;
	private String transfer_To__AR;
	private String registered_By;
	private String attachmentsCount;
	
	List<Transfer> Transfers;
 
	
	
	
	public String getFolder_Id() {
		return folder_Id;
	}



	public void setFolder_Id(String folder_Id) {
		this.folder_Id = folder_Id;
	}



	public String getType() {
		return type;
	}



	public void setType(String type) {
		this.type = type;
	}



	public String getSubject() {
		return subject;
	}



	public void setSubject(String subject) {
		this.subject = subject;
	}


 


	public String getReference_Number() {
		return reference_Number;
	}



	public void setReference_Number(String reference_Number) {
		this.reference_Number = reference_Number;
	}



	public String getNote() {
		return note;
	}



	public void setNote(String note) {
		this.note = note;
	}



	public String getCreation_Date() {
		return creation_Date;
	}



	public void setCreation_Date(String creation_Date) {
		this.creation_Date = creation_Date;
	}



	public String getCreation_Date_Hijri() {
		return creation_Date_Hijri;
	}



	public void setCreation_Date_Hijri(String creation_Date_Hijri) {
		this.creation_Date_Hijri = creation_Date_Hijri;
	}



	public String getPrivacy() {
		return privacy;
	}



	public void setPrivacy(String privacy) {
		this.privacy = privacy;
	}



	public String getPriority() {
		return priority;
	}



	public void setPriority(String priority) {
		this.priority = priority;
	}



	public String getAttachment_Description() {
		return attachment_Description;
	}



	public void setAttachment_Description(String attachment_Description) {
		this.attachment_Description = attachment_Description;
	}



	public String getNational_Id() {
		return national_Id;
	}



	public void setNational_Id(String national_Id) {
		this.national_Id = national_Id;
	}



	public String getPhone_Number() {
		return phone_Number;
	}



	public void setPhone_Number(String phone_Number) {
		this.phone_Number = phone_Number;
	}



	public String geteXTERNAL_REFERENCE() {
		return eXTERNAL_REFERENCE;
	}



	public void seteXTERNAL_REFERENCE(String eXTERNAL_REFERENCE) {
		this.eXTERNAL_REFERENCE = eXTERNAL_REFERENCE;
	}



	public String geteXTERNAL_REF_DATE() {
		return eXTERNAL_REF_DATE;
	}



	public void seteXTERNAL_REF_DATE(String eXTERNAL_REF_DATE) {
		this.eXTERNAL_REF_DATE = eXTERNAL_REF_DATE;
	}



	public String geteXTERNAL_REF_DATE_HIJRI() {
		return eXTERNAL_REF_DATE_HIJRI;
	}



	public void seteXTERNAL_REF_DATE_HIJRI(String eXTERNAL_REF_DATE_HIJRI) {
		this.eXTERNAL_REF_DATE_HIJRI = eXTERNAL_REF_DATE_HIJRI;
	}



	public String getType_ar() {
		return type_ar;
	}



	public void setType_ar(String type_ar) {
		this.type_ar = type_ar;
	}



	 


	public String getSource() {
		return source;
	}



	public void setSource(String source) {
		this.source = source;
	}



	public String getAgency() {
		return agency;
	}



	public void setAgency(String agency) {
		this.agency = agency;
	}



	public String getBranchname() {
		return branchname;
	}



	public void setBranchname(String branchname) {
		this.branchname = branchname;
	}



	public String getTarget() {
		return target;
	}



	public void setTarget(String target) {
		this.target = target;
	}



	 



	public String getTransfer_from_dept_AR() {
		return transfer_from_dept_AR;
	}



	public void setTransfer_from_dept_AR(String transfer_from_dept_AR) {
		this.transfer_from_dept_AR = transfer_from_dept_AR;
	}



	public String getTransfer_To_dept_AR() {
		return transfer_To_dept_AR;
	}



	public void setTransfer_To_dept_AR(String transfer_To_dept_AR) {
		this.transfer_To_dept_AR = transfer_To_dept_AR;
	}



	public String getTransfer_from_AR() {
		return transfer_from_AR;
	}



	public void setTransfer_from_AR(String transfer_from_AR) {
		this.transfer_from_AR = transfer_from_AR;
	}



	public String getTransfer_To__AR() {
		return transfer_To__AR;
	}



	public void setTransfer_To__AR(String transfer_To__AR) {
		this.transfer_To__AR = transfer_To__AR;
	}



	public String getRegistered_By() {
		return registered_By;
	}



	public void setRegistered_By(String registered_By) {
		this.registered_By = registered_By;
	}



	public List<Transfer> getTransfers() {
		return Transfers;
	}



	public void setTransfers(List<Transfer> transfers) {
		Transfers = transfers;
	}



	public String getAttachmentsCount() {
		return attachmentsCount;
	}



	public void setAttachmentsCount(String attachmentsCount) {
		this.attachmentsCount = attachmentsCount;
	}



	
}
class Transfer {
	private String transfer_Id;
	private String TRANSFER_TYPE;		
	private String TRANSFER_FROM_DEPT;
	private String TRANSFER_TO_DEPT;
	private String TRANSFER_SUBJECT;
	private String TRANSFER_STATUS;
	private String ACCEPTED;
	private String PARENT_TRANSFER;
	private String TRANSFER_FROM;
	private String TRANSFER_TO;
	private String TRANSFER_DATE;
	private String TRANSFER_HIJRI_DATE;
	private String EXTERNAL_REFERENCE;
	
	public String getTransfer_Id() {
		return transfer_Id;
	}
	public void setTransfer_Id(String transfer_Id) {
		this.transfer_Id = transfer_Id;
	}
	public String getTRANSFER_TYPE() {
		return TRANSFER_TYPE;
	}
	public void setTRANSFER_TYPE(String tRANSFER_TYPE) {
		TRANSFER_TYPE = tRANSFER_TYPE;
	}
	public String getTRANSFER_FROM_DEPT() {
		return TRANSFER_FROM_DEPT;
	}
	public void setTRANSFER_FROM_DEPT(String tRANSFER_FROM_DEPT) {
		TRANSFER_FROM_DEPT = tRANSFER_FROM_DEPT;
	}
	public String getTRANSFER_TO_DEPT() {
		return TRANSFER_TO_DEPT;
	}
	public void setTRANSFER_TO_DEPT(String tRANSFER_TO_DEPT) {
		TRANSFER_TO_DEPT = tRANSFER_TO_DEPT;
	}
	public String getTRANSFER_SUBJECT() {
		return TRANSFER_SUBJECT;
	}
	public void setTRANSFER_SUBJECT(String tRANSFER_SUBJECT) {
		TRANSFER_SUBJECT = tRANSFER_SUBJECT;
	}
	public String getTRANSFER_STATUS() {
		return TRANSFER_STATUS;
	}
	public void setTRANSFER_STATUS(String tRANSFER_STATUS) {
		TRANSFER_STATUS = tRANSFER_STATUS;
	}
	public String getACCEPTED() {
		return ACCEPTED;
	}
	public void setACCEPTED(String aCCEPTED) {
		ACCEPTED = aCCEPTED;
	}
	public String getPARENT_TRANSFER() {
		return PARENT_TRANSFER;
	}
	public void setPARENT_TRANSFER(String pARENT_TRANSFER) {
		PARENT_TRANSFER = pARENT_TRANSFER;
	}
	public String getTRANSFER_FROM() {
		return TRANSFER_FROM;
	}
	public void setTRANSFER_FROM(String tRANSFER_FROM) {
		TRANSFER_FROM = tRANSFER_FROM;
	}
	public String getTRANSFER_TO() {
		return TRANSFER_TO;
	}
	public void setTRANSFER_TO(String tRANSFER_TO) {
		TRANSFER_TO = tRANSFER_TO;
	}
	public String getTRANSFER_DATE() {
		return TRANSFER_DATE;
	}
	public void setTRANSFER_DATE(String tRANSFER_DATE) {
		TRANSFER_DATE = tRANSFER_DATE;
	}
	public String getTRANSFER_HIJRI_DATE() {
		return TRANSFER_HIJRI_DATE;
	}
	public void setTRANSFER_HIJRI_DATE(String tRANSFER_HIJRI_DATE) {
		TRANSFER_HIJRI_DATE = tRANSFER_HIJRI_DATE;
	}
	public String getEXTERNAL_REFERENCE() {
		return EXTERNAL_REFERENCE;
	}
	public void setEXTERNAL_REFERENCE(String eXTERNAL_REFERENCE) {
		EXTERNAL_REFERENCE = eXTERNAL_REFERENCE;
	}

}

 


}

