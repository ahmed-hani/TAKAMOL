package es.ipadCts.folderattachment.objects;
import javax.xml.bind.annotation.XmlElement;
public class ChangeAttachmentFolderReq
{
	@XmlElement
    private String Token;
	@XmlElement
	private String attachmentId;
	@XmlElement
	private String folderId;
	public String getToken() {
		return Token;
	}
	public String getAttachmentId() {
		return attachmentId;
	}
	public String getFolderId() {
		return folderId;
	}
	public void setToken(String token) {
		Token = token;
	}
	public void setAttachmentId(String attachmentId) {
		this.attachmentId = attachmentId;
	}
	public void setFolderId(String folderId) {
		this.folderId = folderId;
	}
	
	
}
