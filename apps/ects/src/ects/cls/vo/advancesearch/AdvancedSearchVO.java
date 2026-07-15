package ects.cls.vo.advancesearch;

import java.io.Serializable;

import ects.cls.util.SearchFields;

public class AdvancedSearchVO extends SearchFields implements Serializable {

	private String referenceNumber;
	private String label;
	private String externalReference;
	private String fromDate;
	private String toDate;
	private Long source;
	private Long target;
	private Long fromInternal;
	private Long toInternal;
	private Long privacy;
	private Long year;
	private String accessAll;
	private String transferType;
	private String type;
	private String nationalId;
	private String personNationalId;
	private String personName;
	private String personMobile;
	private String nationality;
	private Long mainSubject;
	private Long secrecy;
	private Long priority;
	private Long importance;
	private String decisionReferenceNumber;
	private String exactRefNum;
	private String userDepts;
	private String caseNumber;
	private String caseDate;
	private String caseSubject;
	private String createdBy;
	private String raselNationalId;
	private String attachmentContent;
	private Long serviceType; 
	
	
	
	


	public String getAttachmentContent() {
		return attachmentContent;
	}

	public void setAttachmentContent(String attachmentContent) {
		this.attachmentContent = attachmentContent;
	}

	public String getReferenceNumber() {
		return referenceNumber;
	}

	public void setReferenceNumber(String referenceNumber) {
		this.referenceNumber = referenceNumber;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public String getExternalReference() {
		return externalReference;
	}

	public void setExternalReference(String externalReference) {
		this.externalReference = externalReference;
	}

	public String getFromDate() {
		return fromDate;
	}

	public void setFromDate(String fromDate) {
		this.fromDate = fromDate;
	}

	public String getToDate() {
		return toDate;
	}

	public void setToDate(String toDate) {
		this.toDate = toDate;
	}

	public Long getSource() {
		return source;
	}

	public void setSource(Long source) {
		this.source = source;
	}

	public Long getTarget() {
		return target;
	}

	public void setTarget(Long target) {
		this.target = target;
	}

	public Long getFromInternal() {
		return fromInternal;
	}

	public void setFromInternal(Long fromInternal) {
		this.fromInternal = fromInternal;
	}

	public Long getToInternal() {
		return toInternal;
	}

	public void setToInternal(Long toInternal) {
		this.toInternal = toInternal;
	}

	public Long getPrivacy() {
		return privacy;
	}

	public void setPrivacy(Long privacy) {
		this.privacy = privacy;
	}

	public Long getYear() {
		return year;
	}

	public void setYear(Long year) {
		this.year = year;
	}

	public String getAccessAll() {
		return accessAll;
	}

	public void setAccessAll(String accessAll) {
		this.accessAll = accessAll;
	}

	public String getTransferType() {
		return transferType;
	}

	public void setTransferType(String transferType) {
		this.transferType = transferType;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getNationalId() {
		return nationalId;
	}

	public void setNationalId(String nationalId) {
		this.nationalId = nationalId;
	}
	
	public String getPersonNationalId() {
		return personNationalId;
	}
	
	public void setPersonNationalId(String personNationalId) {
		this.personNationalId = personNationalId;
	}

	public Long getMainSubject() {
		return mainSubject;
	}

	public void setMainSubject(Long mainSubject) {
		this.mainSubject = mainSubject;
	}

	public Long getSecrecy() {
		return secrecy;
	}

	public void setSecrecy(Long secrecy) {
		this.secrecy = secrecy;
	}

	public Long getPriority() {
		return priority;
	}

	public void setPriority(Long priority) {
		this.priority = priority;
	}

	public Long getImportance() {
		return importance;
	}

	public void setImportance(Long importance) {
		this.importance = importance;
	}

	public String getPersonName() {
		return personName;
	}

	public void setPersonName(String personName) {
		this.personName = personName;
	}

	public String getPersonMobile() {
		return personMobile;
	}

	public void setPersonMobile(String personMobile) {
		this.personMobile = personMobile;
	}

	public String getDecisionReferenceNumber() {
		return decisionReferenceNumber;
	}

	public void setDecisionReferenceNumber(String decisionReferenceNumber) {
		this.decisionReferenceNumber = decisionReferenceNumber;
	}

	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
	}

	public String getExactRefNum() {
		return exactRefNum;
	}

	public void setExactRefNum(String exactRefNum) {
		this.exactRefNum = exactRefNum;

		// edit refNum if true

		if ("true".equalsIgnoreCase(exactRefNum) && referenceNumber != null && !referenceNumber.isEmpty()) {

			String actualRefNum = "";
			String year = String.valueOf(this.year).substring(2, 4);

			int refNumLen = referenceNumber.length();

			if ((!referenceNumber.contains("/") && referenceNumber.length() >= 10)
					|| (referenceNumber.contains("/") && referenceNumber.indexOf("/") >= 10)) {
			
				actualRefNum = referenceNumber;
			
			} else {

				if (referenceNumber.contains("/")) {
					refNumLen = referenceNumber.indexOf("/");
				}
				actualRefNum = year + "00000000".substring(0, 8 - refNumLen) + referenceNumber;
			}

			setReferenceNumber(actualRefNum);
		}
	}

	public String getUserDepts() {
		return userDepts;
	}

	public void setUserDepts(String userDepts) {
		this.userDepts = userDepts;
	}
	
	public String getCaseNumber() {
		return caseNumber;
	}

	public void setCaseNumber(String caseNumber) {
		this.caseNumber = caseNumber;
	}

	public String getCaseDate() {
		return caseDate;
	}

	public void setCaseDate(String caseDate) {
		this.caseDate = caseDate;
	}

	public String getCaseSubject() {
		return caseSubject;
	}

	public void setCaseSubject(String caseSubject) {
		this.caseSubject = caseSubject;
	}
	
	public String getCreatedBy() {
		return createdBy;
	}
	
	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public String getRaselNationalId() {
		return raselNationalId;
	}

	public void setRaselNationalId(String raselNationalId) {
		this.raselNationalId = raselNationalId;
	}
	 
	 
	public Long getServiceType() {
		return serviceType;
	}

	public void setServiceType(Long serviceType) {
		this.serviceType = serviceType;
	}
	
}
