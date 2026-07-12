package es.rest;


import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;

import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;
import org.json.simple.parser.JSONParser;

public class MultipartFileUploader {

	public static void main(String[] args) {
		//call_RecieveAttachments();
			//  call_RecieveAttachmentFiles();
		backdata();
	}
	
	public static void call_RecieveAttachments() {
	  //  String requestURL = "http://localhost:9090/es/rest/CTSServiceDetails2/recieveAttachmentsIncob2";
	   String requestURL = "http://localhost:9090/es/rest/CTSServiceDetails2/recieveAttachmentsIncob";
		//String requestURL = "https://ctstest.momra.gov.sa:8443/es/rest/CTSServiceDetails2/recieveAttachments";

		try {
			MultipartUtility multipart = new MultipartUtility(requestURL, "UTF-8");
			
			
			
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
	 
			 
 	 	  
	 		   // multipart.addFormFieldObjectbytes("IncomingCorrespondence", correspondence);
			      multipart.addFormFieldObject("IncomingCorrespondence", correspondence);
			multipart.addFormField("Token", "admin1");
 		multipart.addFormField("userId", "2");
			multipart.addFormField("docId", "3213");
			multipart.addFormField("transferId", "10284");
			multipart.addFormField("language", "EN");
			List<String> response = multipart.finish();
			System.out.println("SERVER REPLIED:");
			for (String line : response) {
				System.out.println(line);
			}
		} catch (IOException ex) {
			ex.printStackTrace();
		}
	}
	
	public static void call_RecieveAttachmentFiles() {
		File uploadFile = new File("C:\\Users\\user\\Desktop\\jaddi\\PrintwithAnnottaion11.jpg");
		File uploadFile2 = new File("C:\\Users\\user\\Desktop\\jaddi\\output12342.pdf");
		//String requestURL = "http://localhost:9090/es/rest/CTSServiceDetails2/recieveAttachmentFiles";
	 	String requestURL = "http://localhost:9090/es/rest/CTSService/IncomingCorrespondenceNew";
		//String requestURL = "https://ctstest.momra.gov.sa:8443/es/rest/CTSService/IncomingCorrespondenceNew";
		//String requestURL = "https://ctstest.momra.gov.sa:8443/es/rest/CTSServiceDetails2/recieveAttachmentFiles";


 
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
	 
			 
	 	  
	 		   // multipart.addFormFieldObjectbytes("IncomingCorrespondence", correspondence);
			      
			MultipartUtility multipart = new MultipartUtility(requestURL, "UTF-8");
//			multipart.addFormField("Token", "admin1");
		      multipart.addFormFieldObject("IncomingCorrespondence", correspondence);

//			multipart.addFormField("userId", "2");
//			multipart.addFormField("docId", "3213");
//			multipart.addFormField("transferId", "10284");
//			multipart.addFormField("language", "EN");
			multipart.addFilePart("files", uploadFile);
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
	public static void backdata() {
		try {
			
  		   	URL url = new URL("http://10.15.0.148/corr_integ/integ/default/SearchCorr?makkah_ref=410000262");
		 	HttpURLConnection conn = (HttpURLConnection) url.openConnection();
  			String encoded = java.util.Base64.getEncoder().encodeToString(("momracorr:corrmom").getBytes(StandardCharsets.UTF_8));  //Java 8
  			conn.setRequestProperty("Authorization", "Basic "+encoded);
  			BufferedReader br = new BufferedReader(new InputStreamReader((conn.getInputStream())));
  			String output ="";
  			String output12 = "";
  			System.out.println("Output from Server .... \n");
  			while ((output = br.readLine()) != null) {
  				System.out.println(output);
  				output12=output12.concat(output);
  			}
  			conn.disconnect();
  			 Object obj = new JSONParser().parse(output12);   			 
  	        org.json.simple.JSONObject jo =   (org.json.simple.JSONObject) obj; 
  	          
  	        // getting firstName and lastName 
  	      org.json.simple.JSONObject    firstName =  (org.json.simple.JSONObject) jo.get("return_value"); 
  	        String lastName = (String) firstName.get("SendingEntity"); 
  	          
  	        System.out.println(firstName); 
  	        System.out.println(lastName); 
  	          

  		  } catch (MalformedURLException e) {

  			e.printStackTrace();

  		  } catch (IOException e) {

  			e.printStackTrace();

  		 } catch (Exception e) {

   			e.printStackTrace();

   		 }

    
		
	}
	
	public static void mainss( ) { 
		  try {

			  
 			DefaultHttpClient httpClient = new DefaultHttpClient();
			HttpGet getRequest = new HttpGet("http://10.15.0.148/corr_integ/integ/default/SearchCorr?makkah_ref=410000262");
			String encoded = java.util.Base64.getEncoder().encodeToString(("momracorr:corrmom").getBytes(StandardCharsets.UTF_8));  //Java 8
			getRequest.setHeader(HttpHeaders.AUTHORIZATION, "Basic " + encoded);
			
		 
			HttpResponse response = httpClient.execute(getRequest);
 			response.addHeader("Content-Type", MediaType.APPLICATION_JSON + ";charset=utf-8");
  			if (response.getStatusLine().getStatusCode() != 200) {
				throw new RuntimeException("Failed : HTTP error code : "
				   + response.getStatusLine().getStatusCode());
			}
 			 
			BufferedReader br = new BufferedReader(
	                         new InputStreamReader((response.getEntity().getContent())));

			String output;
			System.out.println("Output from Server .... \n");
			while ((output = br.readLine()) != null) {
				System.out.println(output);
			}

			httpClient.getConnectionManager().shutdown();

		  } catch (ClientProtocolException e) {
		
			e.printStackTrace();

		  } catch (IOException e) {
		
			e.printStackTrace();
		  }

		}
}