package es.ipadCts.printattachments;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class PrintAttachmentVo {
	@XmlElement
	private String AttachmentId ;
	@XmlElement
	private String TransferId ;
	@XmlElement
	private int FolderId ;
	@XmlElement
	private String CsDocId ;
	
	
	public String getAttachmentId() {
		return AttachmentId;
	}
	public void setAttachmentId(String attachmentId) {
		AttachmentId = attachmentId;
	}
	public String getTransferId() {
		return TransferId;
	}
	public void setTransferId(String transferId) {
		TransferId = transferId;
	}
	public int getFolderId() {
		return FolderId;
	}
	public void setFolderId(int folderId) {
		FolderId = folderId;
	}
	public String getCsDocId() {
		return CsDocId;
	}
	public void setCsDocId(String csDocId) {
		CsDocId = csDocId;
	}
	
	
	
	
}
