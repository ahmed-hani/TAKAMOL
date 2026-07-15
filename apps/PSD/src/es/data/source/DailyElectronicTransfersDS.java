package es.data.source;

import java.io.Serializable;

public class DailyElectronicTransfersDS implements Serializable {

	private String fromDeptName;
	private String toDeptName ;
	private String fromDate;
	private String toDate;
	private String electronicAccepted = "0";
	private String electronicNotAccepted = "0";
	private String paperAccepted = "0";
	private String paperNotAccepted = "0";
	private String totalElectronic = "0" ;
	private String totalpaper = "0";

	public String getFromDeptName() {
		return fromDeptName;
	}

	public void setFromDeptName(String fromDeptName) {
		this.fromDeptName = fromDeptName;
	}

	public String getToDeptName() {
		return toDeptName;
	}

	public void setToDeptName(String toDeptName) {
		this.toDeptName = toDeptName;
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

	public String getElectronicAccepted() {
		return electronicAccepted;
	}

	public void setElectronicAccepted(String electronicAccepted) {
		this.electronicAccepted = electronicAccepted;
	}

	public String getElectronicNotAccepted() {
		return electronicNotAccepted;
	}

	public void setElectronicNotAccepted(String electronicNotAccepted) {
		this.electronicNotAccepted = electronicNotAccepted;
	}

	public String getPaperAccepted() {
		return paperAccepted;
	}

	public void setPaperAccepted(String paperAccepted) {
		this.paperAccepted = paperAccepted;
	}

	public String getPaperNotAccepted() {
		return paperNotAccepted;
	}

	public void setPaperNotAccepted(String paperNotAccepted) {
		this.paperNotAccepted = paperNotAccepted;
	}

	public String getTotalElectronic() {
		return totalElectronic;
	}

	public void setTotalElectronic(String totalElectronic) {
		this.totalElectronic = totalElectronic;
	}

	public String getTotalpaper() {
		return totalpaper;
	}

	public void setTotalpaper(String totalpaper) {
		this.totalpaper = totalpaper;
	}

}
