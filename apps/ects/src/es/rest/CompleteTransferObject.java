package es.rest;

import java.util.List;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.codehaus.jackson.annotate.JsonProperty;

import es.ipadCts.annotations.AnnotationsReqVO.Notes;

@XmlRootElement
public class CompleteTransferObject {

	@XmlElement
	private String ReferenceNumber;
	
	@XmlElement
 	private String Note;
	
	@XmlElement
 	private int Department;
	
	@XmlElement
	private String ActionByUser; 
	
	
 	public String getReferenceNumber() {
		return ReferenceNumber;
	}
	public void setReferenceNumber(String referenceNumber) {
		ReferenceNumber = referenceNumber;
	}
	public String getNote() {
		return Note;
	}
	public void setNote(String note) {
		Note = note;
	}
	public int getDepartment() {
		return Department;
	}
	public void setDepartment(int department) {
		Department = department;
	}
	public String getActionByUser() {
		return ActionByUser;
	}
	public void setActionByUser(String actionByUser) {
		ActionByUser = actionByUser;
	}


	
	 
	
	
	
	
	
 }
