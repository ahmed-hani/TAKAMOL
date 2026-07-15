package es.cls.yesserintegration.entities;

public class RecieveIncomingAttachment {

	private byte[] attachment_64;
	private String attachmentType;
	private String attachmentFileName;
	private String attachment_URL;
	private String attachmentContentType;

	public RecieveIncomingAttachment() {
		// TODO Auto-generated constructor stub
	}

	/**
	 * @return the attachment_64
	 */
	public byte[] getAttachment_64() {
		return attachment_64;
	}

	/**
	 * @param attachment_64
	 *            the attachment_64 to set
	 */
	public void setAttachment_64(byte[] attachment_64) {
		this.attachment_64 = attachment_64;
	}

	/**
	 * @return the attachmentType
	 */
	public String getAttachmentType() {
		return attachmentType;
	}

	/**
	 * @param attachmentType
	 *            the attachmentType to set
	 */
	public void setAttachmentType(String attachmentType) {
		this.attachmentType = attachmentType;
	}

	/**
	 * @return the attachmentFileName
	 */
	public String getAttachmentFileName() {
		return attachmentFileName;
	}

	/**
	 * @param attachmentFileName
	 *            the attachmentFileName to set
	 */
	public void setAttachmentFileName(String attachmentFileName) {
		this.attachmentFileName = attachmentFileName;
	}

	/**
	 * @return the attachment_URL
	 */
	public String getAttachment_URL() {
		return attachment_URL;
	}

	/**
	 * @param attachment_URL
	 *            the attachment_URL to set
	 */
	public void setAttachment_URL(String attachment_URL) {
		this.attachment_URL = attachment_URL;
	}

	/**
	 * @return the attachmentContentType
	 */
	public String getAttachmentContentType() {
		return attachmentContentType;
	}

	/**
	 * @param attachmentContentType
	 *            the attachmentContentType to set
	 */
	public void setAttachmentContentType(String attachmentContentType) {
		this.attachmentContentType = attachmentContentType;
	}

}
