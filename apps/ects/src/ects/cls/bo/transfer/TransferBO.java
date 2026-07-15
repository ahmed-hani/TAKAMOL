package ects.cls.bo.transfer;

import org.json.JSONObject;

public interface TransferBO  
{
	
	 String CreateMultiTransfer(String data) throws Exception;
	 JSONObject CreateMultiTransfer(String data , String transferIds) throws Exception;
	 int CreateOneTransfer(String data) throws Exception;
	 boolean checkUserTransferPermission(String transferId);
}
