package es.ipadCts.recall;

import javax.xml.bind.annotation.XmlElement;
//changed by mahmoud abdelsattar for new IPAD
public class RecallReq {
	@XmlElement
	String docId;
	@XmlElement
	String transferId;
	@XmlElement
	String Token;

	public String getDocId() {
		return docId;
	}
	public String getTransferId() {
		return transferId;
	}
	public String getToken() {
		return Token;
	}
	public void setDocId(String docId) {
		this.docId = docId;
	}
	public void setTransferId(String transferId) {
		this.transferId = transferId;
	}
	public void setToken(String token) {
		Token = token;
	}
	
}
