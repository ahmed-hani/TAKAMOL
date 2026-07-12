package es.cls.ctsc.objects.model.sms.dto;

public class SmsMessage {

	private String messageText;
	private String senderName;
	private String messageType;
	private String recipients;

	public SmsMessage(String messageText, String senderName, String messageType, String recipients) {
		super();
		this.messageText = messageText;
		this.senderName = senderName;
		this.messageType = messageType;
		this.recipients = recipients;
	}

	public String getMessageText() {
		return messageText;
	}

	public void setMessageText(String messageText) {
		this.messageText = messageText;
	}

	public String getSenderName() {
		return senderName;
	}

	public void setSenderName(String senderName) {
		this.senderName = senderName;
	}

	public String getMessageType() {
		return messageType;
	}

	public void setMessageType(String messageType) {
		this.messageType = messageType;
	}

	public String getRecipients() {
		return recipients;
	}

	public void setRecipients(String recipients) {
		this.recipients = recipients;
	}

}
