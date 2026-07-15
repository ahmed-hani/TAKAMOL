package es.rest.requestObjects;

public class DocumentDetailsPortalRequest {
	private String referenceNumber;
	private String year;
	private String type;
	private String phoneNumber;
	private String external_ref;
	private String source;
	
	
	
	
	public String getReferenceNumber() {
		return referenceNumber;
	}
	public void setReferenceNumber(String referenceNumber) {
		this.referenceNumber = referenceNumber;
	}
	public String getYear() {
		return year;
	}
	public void setYear(String year) {
		this.year = year;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	public String getExternal_ref() {
		return external_ref;
	}
	public void setExternal_ref(String external_ref) {
		this.external_ref = external_ref;
	}
	public String getSource() {
		return source;
	}
	public void setSource(String source) {
		this.source = source;
	}
	
	
}
