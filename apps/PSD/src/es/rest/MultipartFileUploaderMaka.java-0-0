package es.rest;


import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import es.rest.IncomingCorrespondence.Attachment;

public class MultipartFileUploaderMaka {

	public static void main(String[] args) {
			  call_RecieveAttachmentFiles();
	}
	
	
	
	public static void call_RecieveAttachmentFiles() {
		//File uploadFile = new File("C:\\Users\\user\\Desktop\\jaddi\\output1234243.pdf");
		File uploadFile2 = new File("C:\\Users\\user\\Desktop\\jaddi\\output12342.pdf");
		 	String requestURL = "https://ctstest.momra.gov.sa:8443/es/rest/CTSService/IncomingCorrespondenceNew";
 
		// 	String requestURL = "https://10.80.120.165:8443/es/rest/CTSService/IncomingCorrespondenceNew";

 
		try {
			IncomingCorrespondence correspondence  = new IncomingCorrespondence()  ;
			  
			  correspondence.setSubject("test   jaddi subject");
			  correspondence.setBody("111");
			  correspondence.setReceivingEntity(3033);
			  correspondence.setSendingEntity(7497);
			  correspondence.setServiceType(0);
			  correspondence.setExternal_Reference_Number("41000151111");
	 		  correspondence.setExternal_reference_date_greg("19/01/2019");
	 		  correspondence.setExternal_reference_date_hijri("19/01/1441");
			  correspondence.setPrivacy(2);
			  correspondence.setPriority(0);
			  correspondence.setClassification(0);
			  correspondence.setNumberOfAttachment(null);
			  correspondence.setNote("sss");
			  correspondence.setCorrespondenceType(0);
			  correspondence.setIdentityNumber("");
			  correspondence.setPhoneNumber("1");
			  correspondence.setMainSubject(0);
			  correspondence.setSubSubject(0);
	 		  correspondence.setLinkedReferenceNumber("1440/3/7");
	      MultipartUtility multipart = new MultipartUtility(requestURL, "UTF-8");
		    multipart.addFormFieldObject("IncomingCorrespondence", correspondence);
			//multipart.addFilePart("files", uploadFile);
			multipart.addFilePart("files", uploadFile2);
			List<String> response = multipart.finish();
			System.out.println("SERVER REPLIED:");
			for (String line : response) {
				System.out.println(line);
			}
		} catch (IOException ex) {
			System.out.println(ex);
		}
	}
}