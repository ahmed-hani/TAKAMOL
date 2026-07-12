package es.ipadCts.multipletransfer;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class MultiTransfersReqVO 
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
    private TransferNode[] Transfers ;
	
	@XmlElement
    private Boolean userId ;
	
	@XmlElement
	private String departmentId;
	@XmlElement
	private String password;
	
	@XmlElement
	private String priorityId;
	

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

	public TransferNode[] getTransfers() {
		return Transfers;
	}

	public void setTransfers(TransferNode[] transfers) {
		Transfers = transfers;
	}

	public Boolean getUserId() {
		return userId;
	}

	public void setUserId(Boolean userId) {
		this.userId = userId;
	}
	
	public String getDepartmentId() {
		return departmentId;
	}

	public void setDepartmentId(String departmentId) {
		this.departmentId = departmentId;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getPriorityId() {
		return priorityId;
	}

	public void setPriorityId(String priorityId) {
		this.priorityId = priorityId;
	}
	

}
