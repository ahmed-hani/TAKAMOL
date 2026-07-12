package es.ipadCts.correspondence;

import java.util.List;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import es.ipadCts.uploadAttachment.AttachmentInfo;

@XmlRootElement
public class CorrespondenceReqOCVO {

	@XmlElement
    private String documentId;
	@XmlElement
    private String transferId;
	@XmlElement
    private String correspondenceType;
	@XmlElement
    private String label;
	@XmlElement
    private String body;
	@XmlElement
    private String token ;

	@XmlElement
    private List<AttachmentInfo> atachmentList ;

	public String getDocumentId() {
		return documentId;
	}

	public void setDocumentId(String documentId) {
		this.documentId = documentId;
	}

	public String getTransferId() {
		return transferId;
	}

	public void setTransferId(String transferId) {
		this.transferId = transferId;
	}

	public String getCorrespondenceType() {
		return correspondenceType;
	}

	public void setCorrespondenceType(String correspondenceType) {
		this.correspondenceType = correspondenceType;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public String getBody() {
		return body;
	}

	public void setBody(String body) {
		this.body = body;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public List<AttachmentInfo> getAtachmentList() {
		return atachmentList;
	}

	public void setAtachmentList(List<AttachmentInfo> atachmentList) {
		this.atachmentList = atachmentList;
	}
	
}

