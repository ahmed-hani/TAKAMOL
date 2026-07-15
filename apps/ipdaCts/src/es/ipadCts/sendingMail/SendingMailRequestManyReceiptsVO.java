package es.ipadCts.sendingMail;

import javax.xml.bind.annotation.XmlElement;
//edited by mahmoud abdelsattar
public class SendingMailRequestManyReceiptsVO {

	@XmlElement
    private String attachmentIds;
	@XmlElement
	private String body;
	@XmlElement
	private String[] ccEmail;
	@XmlElement
	private String subject;
	@XmlElement
	private String[] toEmail;
	@XmlElement
	private String token;
	@XmlElement
	private String transferId;
	public String getAttachmentIds() {
		return attachmentIds;
	}
	public void setAttachmentIds(String attachmentIds) {
		this.attachmentIds = attachmentIds;
	}
	public String getBody() {
		return body;
	}
	public void setBody(String body) {
		this.body = body;
	}
	public String[] getCcEmail() {
		return ccEmail;
	}
	public void setCcEmail(String[] ccEmail) {
		this.ccEmail = ccEmail;
	}
	public String getSubject() {
		return subject;
	}
	public void setSubject(String subject) {
		this.subject = subject;
	}
	public String[] getToEmail() {
		return toEmail;
	}
	public void setToEmail(String[] toEmail) {
		this.toEmail = toEmail;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getTransferId() {
		return transferId;
	}
	public void setTransferId(String transferId) {
		this.transferId = transferId;
	}
	
}
