package es.data.source;

import java.io.Serializable;

public class TransactionStatusDS implements Serializable {

	private String typeName;
	private String completedType;
	private String underWorkType;
	private String latedType;
	private String ministryOffice;
	private String ministryAssistant;
	private String planningPrograms;
	private String landArea;
	private String municipalAffairs;
	private String technicalAffairs;
	private String contractorsClassification;
	private String cityPlanning;
	private String hr;
	private String villageAffairs;
	private String customerService;
	private String finance;
	private String totalTrx;

	public String getTypeName() {
		setCompletedType(typeName);
		setUnderWorkType(typeName);
		setLatedType(typeName);
		return typeName;
	}

	public void setTypeName(String typeName) {
		this.typeName = typeName;
	}

	public String getMinistryOffice() {
		return ministryOffice;
	}

	public void setMinistryOffice(String ministryOffice) {
		this.ministryOffice = ministryOffice;
	}

	public String getMinistryAssistant() {
		return ministryAssistant;
	}

	public void setMinistryAssistant(String ministryAssistant) {
		this.ministryAssistant = ministryAssistant;
	}

	public String getPlanningPrograms() {
		return planningPrograms;
	}

	public void setPlanningPrograms(String planningPrograms) {
		this.planningPrograms = planningPrograms;
	}

	public String getLandArea() {
		return landArea;
	}

	public void setLandArea(String landArea) {
		this.landArea = landArea;
	}

	public String getMunicipalAffairs() {
		return municipalAffairs;
	}

	public void setMunicipalAffairs(String municipalAffairs) {
		this.municipalAffairs = municipalAffairs;
	}

	public String getTechnicalAffairs() {
		return technicalAffairs;
	}

	public void setTechnicalAffairs(String technicalAffairs) {
		this.technicalAffairs = technicalAffairs;
	}

	public String getContractorsClassification() {
		return contractorsClassification;
	}

	public void setContractorsClassification(String contractorsClassification) {
		this.contractorsClassification = contractorsClassification;
	}

	public String getCityPlanning() {
		return cityPlanning;
	}

	public void setCityPlanning(String cityPlanning) {
		this.cityPlanning = cityPlanning;
	}

	public String getHr() {
		return hr;
	}

	public void setHr(String hr) {
		this.hr = hr;
	}

	public String getVillageAffairs() {
		return villageAffairs;
	}

	public void setVillageAffairs(String villageAffairs) {
		this.villageAffairs = villageAffairs;
	}

	public String getCustomerService() {
		return customerService;
	}

	public void setCustomerService(String customerService) {
		this.customerService = customerService;
	}

	public String getFinance() {
		return finance;
	}

	public void setFinance(String finance) {
		this.finance = finance;
	}

	public String getTotalTrx() {
		return totalTrx;
	}

	public void setTotalTrx(String totalTrx) {
		this.totalTrx = totalTrx;
	}

	public String getCompletedType() {
		return completedType;
	}

	public void setCompletedType(String completedType) {
		this.completedType = completedType;
	}

	public String getUnderWorkType() {
		return underWorkType;
	}

	public void setUnderWorkType(String underWorkType) {
		this.underWorkType = underWorkType;
	}

	public String getLatedType() {
		return latedType;
	}

	public void setLatedType(String latedType) {
		this.latedType = latedType;
	}

}
