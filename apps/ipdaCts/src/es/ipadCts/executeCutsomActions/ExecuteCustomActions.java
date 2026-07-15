package es.ipadCts.executeCutsomActions;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
//{"Token":"b.alfaez","userId":1709,"actionType":"Complete","note":"hihi","delegateGctId":"0","isTransferredToContact":"false","voiceNote":"","correspondenceId":"1047530","language":"ar","transferId":"9180899"}
@XmlRootElement()
public class ExecuteCustomActions 
{
	@XmlElement
	private String Token;
	
	@XmlElement
	private String CategoryId;
	
	@XmlElement
	private String userId;
	
	@XmlElement
	private String actionType;
	
	@XmlElement
	private String note;
	
	@XmlElement
	private String delegateGctId;
	
	@XmlElement
	private String isTransferredToContact;
	
	@XmlElement
	private String voiceNote;
	
	@XmlElement
	private String correspondenceId;
	
	@XmlElement
	private String language;
	
	@XmlElement
	private String transferId;

	public String getToken() {
		return Token;
	}

	public void setToken(String token) {
		Token = token;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getActionType() {
		return actionType;
	}

	public void setActionType(String actionType) {
		this.actionType = actionType;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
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

	public String getVoiceNote() {
		return voiceNote;
	}

	public void setVoiceNote(String voiceNote) {
		this.voiceNote = voiceNote;
	}

	public String getCorrespondenceId() {
		return correspondenceId;
	}

	public void setCorrespondenceId(String correspondenceId) {
		this.correspondenceId = correspondenceId;
	}

	public String getLanguage() {
		return language;
	}

	public void setLanguage(String language) {
		this.language = language;
	}

	public String getTransferId() {
		return transferId;
	}

	public void setTransferId(String transferId) {
		this.transferId = transferId;
	}

	public String getCategoryId() {
		return CategoryId;
	}

	public void setCategoryId(String categoryId) {
		CategoryId = categoryId;
	}

}
