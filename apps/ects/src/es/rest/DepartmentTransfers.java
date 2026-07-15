package es.rest;

import java.util.List;

 

public class DepartmentTransfers{
	private boolean scucess;
	private String  Count;
	private String  Message;
	List<Transfer> transfers;
	
	

 
   public List<Transfer> getTransfers() {
		return transfers;
	}




	public void setTransfers(List<Transfer> transfers) {
		this.transfers = transfers;
	}




public boolean isScucess() {
		return scucess;
	}




	public void setScucess(boolean scucess) {
		this.scucess = scucess;
	}




	public String getCount() {
		return Count;
	}




	public void setCount(String count) {
		Count = count;
	}




	public String getMessage() {
		return Message;
	}




	public void setMessage(String message) {
		Message = message;
	}




 




class Transfer {
	private String transfer_Id;
	private String TRANSFER_TYPE;		
	private String TRANSFER_FROM_DEPT;
	private String TRANSFER_TO_DEPT;
	private String TRANSFER_SUBJECT;
	private String TRANSFER_STATUS;
	private String ACCEPTED;
	private String PARENT_TRANSFER;
	private String TRANSFER_FROM;
	private String TRANSFER_TO;
	private String TRANSFER_DATE;
	private String TRANSFER_HIJRI_DATE;
	private String EXTERNAL_REFERENCE;
	
	public String getTransfer_Id() {
		return transfer_Id;
	}
	public void setTransfer_Id(String transfer_Id) {
		this.transfer_Id = transfer_Id;
	}
	public String getTRANSFER_TYPE() {
		return TRANSFER_TYPE;
	}
	public void setTRANSFER_TYPE(String tRANSFER_TYPE) {
		TRANSFER_TYPE = tRANSFER_TYPE;
	}
	public String getTRANSFER_FROM_DEPT() {
		return TRANSFER_FROM_DEPT;
	}
	public void setTRANSFER_FROM_DEPT(String tRANSFER_FROM_DEPT) {
		TRANSFER_FROM_DEPT = tRANSFER_FROM_DEPT;
	}
	public String getTRANSFER_TO_DEPT() {
		return TRANSFER_TO_DEPT;
	}
	public void setTRANSFER_TO_DEPT(String tRANSFER_TO_DEPT) {
		TRANSFER_TO_DEPT = tRANSFER_TO_DEPT;
	}
	public String getTRANSFER_SUBJECT() {
		return TRANSFER_SUBJECT;
	}
	public void setTRANSFER_SUBJECT(String tRANSFER_SUBJECT) {
		TRANSFER_SUBJECT = tRANSFER_SUBJECT;
	}
	public String getTRANSFER_STATUS() {
		return TRANSFER_STATUS;
	}
	public void setTRANSFER_STATUS(String tRANSFER_STATUS) {
		TRANSFER_STATUS = tRANSFER_STATUS;
	}
	public String getACCEPTED() {
		return ACCEPTED;
	}
	public void setACCEPTED(String aCCEPTED) {
		ACCEPTED = aCCEPTED;
	}
	public String getPARENT_TRANSFER() {
		return PARENT_TRANSFER;
	}
	public void setPARENT_TRANSFER(String pARENT_TRANSFER) {
		PARENT_TRANSFER = pARENT_TRANSFER;
	}
	public String getTRANSFER_FROM() {
		return TRANSFER_FROM;
	}
	public void setTRANSFER_FROM(String tRANSFER_FROM) {
		TRANSFER_FROM = tRANSFER_FROM;
	}
	public String getTRANSFER_TO() {
		return TRANSFER_TO;
	}
	public void setTRANSFER_TO(String tRANSFER_TO) {
		TRANSFER_TO = tRANSFER_TO;
	}
	public String getTRANSFER_DATE() {
		return TRANSFER_DATE;
	}
	public void setTRANSFER_DATE(String tRANSFER_DATE) {
		TRANSFER_DATE = tRANSFER_DATE;
	}
	public String getTRANSFER_HIJRI_DATE() {
		return TRANSFER_HIJRI_DATE;
	}
	public void setTRANSFER_HIJRI_DATE(String tRANSFER_HIJRI_DATE) {
		TRANSFER_HIJRI_DATE = tRANSFER_HIJRI_DATE;
	}
	public String getEXTERNAL_REFERENCE() {
		return EXTERNAL_REFERENCE;
	}
	public void setEXTERNAL_REFERENCE(String eXTERNAL_REFERENCE) {
		EXTERNAL_REFERENCE = eXTERNAL_REFERENCE;
	}

} 
 


}

