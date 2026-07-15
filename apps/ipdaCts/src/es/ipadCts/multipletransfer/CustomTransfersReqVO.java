package es.ipadCts.multipletransfer;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class CustomTransfersReqVO 
{
	@XmlElement
    private String CorrespondenceId ;
	
	@XmlElement
    private String delegateGctId ;
	@XmlElement
	private String isTransferredToContact ;
	@XmlElement
    private String language ;
	@XmlElement
    private String Token ;
	@XmlElement
    private String TransferId ;
	
	@XmlElement
    private int userId ;
	
	@XmlElement
	private String destinationToIds ;
	
	@XmlElement
	private String destinationCCIds ;
	
	@XmlElement
	private boolean toAll ;
	
	@XmlElement
	private String departmentId;
	
	@XmlElement
	private String priorityId;
	
	@XmlElement
	private String password;
	
	
	public String getDestinationToIds() {
		return destinationToIds;
	}

	public void setDestinationToIds(String destinationToIds) {
		this.destinationToIds = destinationToIds;
	}

	public String getDestinationCCIds() {
		return destinationCCIds;
	}

	public void setDestinationCCIds(String destinationCCIds) {
		this.destinationCCIds = destinationCCIds;
	}

	public boolean getToAll() {
		return toAll;
	}

	public void setToAll(boolean toAll) {
		this.toAll = toAll;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public String getPurposeId() {
		return purposeId;
	}

	public void setPurposeId(String purposeId) {
		this.purposeId = purposeId;
	}

	@XmlElement
	private String note ;
	
	@XmlElement
	private String purposeId ;

	public String getCorrespondenceId() {
		return CorrespondenceId;
	}

	public void setCorrespondenceId(String correspondenceId) {
		CorrespondenceId = correspondenceId;
	}

	public String getDelegateGctId() {
		return delegateGctId;
	}

	public void setDelegateGctId(String delegateGctId) {
		this.delegateGctId = delegateGctId;
	}

	public String getIsTransferredToContact() {
		return isTransferredToContact;
	}

	public void setIsTransferredToContact(String isTransferredToContact) {
		this.isTransferredToContact = isTransferredToContact;
	}

	public String getLanguage() {
		return language;
	}

	public void setLanguage(String language) {
		this.language = language;
	}

	public String getToken() {
		return Token;
	}

	public void setToken(String token) {
		Token = token;
	}

	public String getTransferId() {
		return TransferId;
	}

	public void setTransferId(String transferId) {
		TransferId = transferId;
	}

	public int getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}
	
	public String getDepartmentId() {
		return departmentId;
	}

	public void setDepartmentId(String departmentId) {
		this.departmentId = departmentId;
	}

	public String getPriorityId() {
		return priorityId;
	}

	public void setPriorityId(String priorityId) {
		this.priorityId = priorityId;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}
	
	
	
}
