package es.ipadCts.customtransfer;

import java.util.List;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.codehaus.jackson.annotate.JsonProperty;
@XmlRootElement()
public class CustomTransfers
{
	
	@JsonProperty("language")
    private String language ;
	
	@JsonProperty("userId")
    private String userId ;
	@JsonProperty("delegateGctId")
	private String delegateGctId ;
	@JsonProperty("Token")
    private String Token ;
	@JsonProperty("CorrespondenceId")
    private String CorrespondenceId ;
	@JsonProperty("TransferId")
    private String TransferId ;
	
	
	@JsonProperty("purposeId")
    private String purposeId ;
	@JsonProperty("dueDate")
    private String dueDate ;
	@JsonProperty("note")
	private String note ;
	@JsonProperty("transferDestType")
	private String transferDestType ;
	@JsonProperty("transferSubject")
	private String transferSubject ;
	@JsonProperty("destinationToIds ")
    private String destinationToIds  ;
	@JsonProperty("destinationCCIds ")
    private String destinationCCIds  ;
	@JsonProperty("priorityId")
    private String priorityId ;
	
	@JsonProperty("privacyId")
    private String privacyId ;
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	public String getPrivacyId() {
		return privacyId;
	}
	public void setPrivacyId(String privacyId) {
		this.privacyId = privacyId;
	}
	public String getPurposeId() {
		return purposeId;
	}
	public void setPurposeId(String purposeId) {
		this.purposeId = purposeId;
	}
	public String getDueDate() {
		return dueDate;
	}
	public void setDueDate(String dueDate) {
		this.dueDate = dueDate;
	}
	public String getNote() {
		return note;
	}
	public void setNote(String note) {
		this.note = note;
	}
	public String getTransferDestType() {
		return transferDestType;
	}
	public void setTransferDestType(String transferDestType) {
		this.transferDestType = transferDestType;
	}
	public String getTransferSubject() {
		return transferSubject;
	}
	public void setTransferSubject(String transferSubject) {
		this.transferSubject = transferSubject;
	}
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
	public String getPriorityId() {
		return priorityId;
	}
	public void setPriorityId(String priorityId) {
		this.priorityId = priorityId;
	}
	@JsonProperty("isTransferredToContact")
    private Boolean isTransferredToContact ;
	
	
	@JsonProperty("contactId")
    private String contactId ;
	
	@JsonProperty("departmentId")
    private String departmentId ;
	
	@JsonProperty("secLevel")
    private String secLevel ;
	
	
    public String getDelegateGctId() {
		return delegateGctId;
	}
	public void setDelegateGctId(String delegateGctId) {
		this.delegateGctId = delegateGctId;
	}
	public String getLanguage() {
		return language;
	}
	public void setLanguage(String language) {
		this.language = language;
	}
	public Boolean getIsTransferredToContact() {
		return isTransferredToContact;
	}
	public void setIsTransferredToContact(Boolean isTransferredToContact) {
		this.isTransferredToContact = isTransferredToContact;
	}
	
	public String getToken()
	{
		return Token;
	}
	public void setToken(String token)
	{
		Token = token;
	}
	public String getCorrespondenceId()
	{
		return CorrespondenceId;
	}
	public void setCorrespondenceId(String correspondenceId)
	{
		CorrespondenceId = correspondenceId;
	}
	public String getTransferId()
	{
		return TransferId;
	}
	public void setTransferId(String transferId)
	{
		TransferId = transferId;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getContactId() {
		return contactId;
	}
	public void setContactId(String contactId) {
		this.contactId = contactId;
	}
	public String getDepartmentId() {
		return departmentId;
	}
	public void setDepartmentId(String departmentId) {
		this.departmentId = departmentId;
	}
	public String getSecLevel() {
		return secLevel;
	}
	public void setSecLevel(String secLevel) {
		this.secLevel = secLevel;
	}
	
}
