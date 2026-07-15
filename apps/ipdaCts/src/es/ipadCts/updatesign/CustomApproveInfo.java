package es.ipadCts.updatesign;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class CustomApproveInfo 
{
	@XmlElement
    private String transferId ;
	
	@XmlElement
    private String documentId ;
	
	@XmlElement
	private String attachmentId ;
	
	@XmlElement
	private String CsDocId ;
	
	@XmlElement
	private String password ;
	
	
	public String getCsDocId() {
		return CsDocId;
	}
	public void setCsDocId(String csDocId) {
		CsDocId = csDocId;
	}
	public String getTransferId() {
		return transferId;
	}
	public void setTransferId(String transferId) {
		this.transferId = transferId;
	}
	public String getDocumentId() {
		return documentId;
	}
	public void setDocumentId(String documentId) {
		this.documentId = documentId;
	}
	public String getAttachmentId() {
		return attachmentId;
	}
	public void setAttachmentId(String attachmentId) {
		this.attachmentId = attachmentId;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	
	
	
}
