package es.ipadCts.attachment.attachmentBO;

public class GetFileAttachmentVO {

	private String 		  ErrorMessage;
	private int   		  Status;
	private AttachmentVO  Attachment;
	public String getErrorMessage() {
		return ErrorMessage;
	}
	public void setErrorMessage(String errorMessage) {
		ErrorMessage = errorMessage;
	}
	public int getStatus() {
		return Status;
	}
	public void setStatus(int status) {
		Status = status;
	}
	public AttachmentVO getAttachment() {
		return Attachment;
	}
	public void setAttachment(AttachmentVO attachment) {
		Attachment = attachment;
	}
	
	
}
