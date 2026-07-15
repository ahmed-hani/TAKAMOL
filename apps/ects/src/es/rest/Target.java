package es.rest;

import javax.xml.bind.annotation.XmlElement;

public class Target {
	@XmlElement
	private int ReceivingEntity;
	@XmlElement
	private String isContact;
	@XmlElement
	private String TransferType;
	
	
	public int getReceivingEntity() {
		return ReceivingEntity;
	}
	public void setReceivingEntity(int receivingEntity) {
		ReceivingEntity = receivingEntity;
	}
 
	public String getTransferType() {
		return TransferType;
	}
	public void setTransferType(String transferType) {
		TransferType = transferType;
	}
	public String getIsContact() {
		return isContact;
	}
	public void setIsContact(String isContact) {
		this.isContact = isContact;
	}


}
