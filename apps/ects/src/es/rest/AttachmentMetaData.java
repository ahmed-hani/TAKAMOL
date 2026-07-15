package es.rest;

public class AttachmentMetaData {
	
	private String AttachmentId;
	private String NAME;
	private String BYTES;
	public String getBYTES() {
		return BYTES;
	}
	public void setBYTES(String bYTES) {
		BYTES = bYTES;
	}
	public String getAttachmentId() {
		return AttachmentId;
	}
	public void setAttachmentId(String attachmentId) {
		AttachmentId = attachmentId;
	}
	public String getNAME() {
		return NAME;
	}
	public void setNAME(String nAME) {
		NAME = nAME;
	}
	
	
}
