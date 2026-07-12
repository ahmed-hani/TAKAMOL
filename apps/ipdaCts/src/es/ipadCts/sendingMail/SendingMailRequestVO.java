package es.ipadCts.sendingMail;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
// request object for sending mail one receipt one cc array of attachments
//edited by mahmoud abdelsattar
@XmlRootElement
public class SendingMailRequestVO 
{
	@XmlElement
    private String attachmentIds;
	@XmlElement
	private String body;
	@XmlElement
	private String ccEmail;
	@XmlElement
	private String subject;
	@XmlElement
	private String toEmail;
	@XmlElement
	private String Token;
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
	public String getCcEmail() {
		return ccEmail;
	}
	public void setCcEmail(String ccEmail) {
		this.ccEmail = ccEmail;
	}
	public String getSubject() {
		return subject;
	}
	public void setSubject(String subject) {
		this.subject = subject;
	}
	public String getToEmail() {
		return toEmail;
	}
	public void setToEmail(String toEmail) {
		this.toEmail = toEmail;
	}
	public String getToken() {
		return Token;
	}
	public void setToken(String token) {
		this.Token = token;
	}
	public String getTransferId() {
		return transferId;
	}
	public void setTransferId(String transferId) {
		this.transferId = transferId;
	}
	
	
}

