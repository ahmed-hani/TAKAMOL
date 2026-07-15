package es.rest;

import java.util.List;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.codehaus.jackson.annotate.JsonProperty;

import es.ipadCts.annotations.AnnotationsReqVO.Notes;

@XmlRootElement
public class TransferObject {

	@XmlElement
	private String Token;
	@XmlElement
	private String TransferId;
	@XmlElement
	private String folderID;
	@XmlElement
	private String ReferenceNumber;
	@XmlElement
	private String Purpose;
	@XmlElement
	private int SendingEntity;
	@XmlElement
	private String ActionByUser;
	@XmlElement
	private List<Target> targets;	 
	@XmlElement
	private int Priority;
	@XmlElement
	private String AcceptOriginal;
	
	
	
	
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
	public String getFolderID() {
		return folderID;
	}
	public void setFolderID(String folderID) {
		this.folderID = folderID;
	}
	public String getPurpose() {
		return Purpose;
	}
	public void setPurpose(String purpose) {
		Purpose = purpose;
	}
	public int getSendingEntity() {
		return SendingEntity;
	}
	public void setSendingEntity(int sendingEntity) {
		SendingEntity = sendingEntity;
	}
	public List<Target> getTargets() {
		return targets;
	}
	public void setTargets(List<Target> targets) {
		this.targets = targets;
	}
	public int getPriority() {
		return Priority;
	}
	public void setPriority(int priority) {
		Priority = priority;
	}
	public String getReferenceNumber() {
		return ReferenceNumber;
	}
	public void setReferenceNumber(String referenceNumber) {
		ReferenceNumber = referenceNumber;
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
	
	
	
	
	
	
 }
