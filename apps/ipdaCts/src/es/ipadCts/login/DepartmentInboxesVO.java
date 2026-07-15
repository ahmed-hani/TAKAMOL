package es.ipadCts.login;

import es.ipadCts.transfer.TransferVO;

public class DepartmentInboxesVO {
	private String     		   DepartmentId;
	private String     		   DepartmentName;
	private String     		   DepartmentName_ar;
	private CorrespondenceVO   Inbox;
	private String     		   Purposes;
	private TransferVO     	   TransferData; 
	private int     		   Status;
	
	public int getStatus() {
		return Status;
	}
	public void setStatus(int status) {
		Status = status;
	}
	public String getDepartmentId() {
		return DepartmentId;
	}
	public void setDepartmentId(String departmentId) {
		DepartmentId = departmentId;
	}
	public String getDepartmentName() {
		return DepartmentName;
	}
	public void setDepartmentName(String departmentName) {
		DepartmentName = departmentName;
	}
	public String getDepartmentName_ar() {
		return DepartmentName_ar;
	}
	public void setDepartmentName_ar(String departmentName_ar) {
		DepartmentName_ar = departmentName_ar;
	}
	public String getPurposes() {
		return Purposes;
	}
	public void setPurposes(String purposes) {
		Purposes = purposes;
	}
	public CorrespondenceVO getInbox() {
		return Inbox;
	}
	public void setInbox(CorrespondenceVO inbox) {
		Inbox = inbox;
	}
	public TransferVO getTransferData() {
		return TransferData;
	}
	public void setTransferData(TransferVO transferData) {
		TransferData = transferData;
	}
	
	
	

}
