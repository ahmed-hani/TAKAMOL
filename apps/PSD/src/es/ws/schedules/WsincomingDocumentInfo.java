package es.ws.schedules;



import java.util.List;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

 
@XmlRootElement
public class WsincomingDocumentInfo {

	 
	@XmlElement
	private String Subject;
	@XmlElement
	private String documentImportance;
	@XmlElement
	private String sideMobile;
	@XmlElement
	private String serviceType;
	@XmlElement
	private String documentSecurityLevel;
	@XmlElement
	private String recivedDocumentNumber;
	@XmlElement
	private String incomingDateHijri;
	@XmlElement
	private String incomingDateGregorian;
	@XmlElement
	private String deliveryMode;
	@XmlElement
	private String departmentId ;
	

	




	public String getDepartmentId() {
		return departmentId;
	}




	public void setDepartmentId(String departmentId) {
		this.departmentId = departmentId;
	}




	public String getSubject() {
		return Subject;
	}




	public void setSubject(String subject) {
		Subject = subject;
	}




	public String getDocumentImportance() {
		return documentImportance;
	}




	public void setDocumentImportance(String documentImportance) {
		this.documentImportance = documentImportance;
	}




	public String getSideMobile() {
		return sideMobile;
	}




	public void setSideMobile(String sideMobile) {
		this.sideMobile = sideMobile;
	}




	public String getServiceType() {
		return serviceType;
	}




	public void setServiceType(String serviceType) {
		this.serviceType = serviceType;
	}




	public String getDocumentSecurityLevel() {
		return documentSecurityLevel;
	}




	public void setDocumentSecurityLevel(String documentSecurityLevel) {
		this.documentSecurityLevel = documentSecurityLevel;
	}




	public String getRecivedDocumentNumber() {
		return recivedDocumentNumber;
	}




	public void setRecivedDocumentNumber(String recivedDocumentNumber) {
		this.recivedDocumentNumber = recivedDocumentNumber;
	}




	public String getIncomingDateHijri() {
		return incomingDateHijri;
	}




	public void setIncomingDateHijri(String incomingDateHijri) {
		this.incomingDateHijri = incomingDateHijri;
	}




	public String getIncomingDateGregorian() {
		return incomingDateGregorian;
	}




	public void setIncomingDateGregorian(String incomingDateGregorian) {
		this.incomingDateGregorian = incomingDateGregorian;
	}




	public String getDeliveryMode() {
		return deliveryMode;
	}




	public void setDeliveryMode(String deliveryMode) {
		this.deliveryMode = deliveryMode;
	}

 
 
 }
