package es.rest;

import java.util.HashMap;
import java.util.List;

import org.json.JSONObject;

public class ResponseVO {
	
	private boolean isSuccess;
	private String errorDescription;
	private String errorCode;
	private HashMap<String, Object> metaData;
	
	
	public boolean isSuccess() {
		return isSuccess;
	}
	public void setSuccess(boolean isSuccess) {
		this.isSuccess = isSuccess;
	}
	public String getErrorDescription() {
		return errorDescription;
	}
	public void setErrorDescription(String errorDescription) {
		this.errorDescription = errorDescription;
	}
	public String getErrorCode() {
		return errorCode;
	}
	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}
	public HashMap<String, Object> getMetaData() {
		return metaData;
	}
	public void setMetaData(HashMap<String, Object> metaData) {
		this.metaData = metaData;
	}
	 
	
	
	
	

}
