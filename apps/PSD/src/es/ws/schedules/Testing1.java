package es.ws.schedules;

import org.tempuri.IncomingDocumentInfo;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

import javax.xml.rpc.ServiceException;

import org.tempuri.AmarahServiceLocator;

import es.ws.Attachment;
import es.ws.ServiceResponse;

import es.ws.ServiceResponse;

public class Testing1 {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		AmarahServiceLocator loc = new AmarahServiceLocator();
		Attachment[] attachmentsArray = null;
		List<Attachment> attachmentsList = new ArrayList<Attachment>();
		
		Attachment a = new Attachment();
		a.setFileName("Print.pdf");
		String filename = "C:/Users/user/Desktop/jaddi/Print.pdf";
		try {
			File file = new File(filename);
			byte[] fileBytes = Files.readAllBytes(file.toPath()); 
			a.setAttachmentBytes(fileBytes);
		} catch (IOException e) {
			System.out.println("Failed to get the attachment file due to the following error: " + e.getMessage() + ". File URI: " + filename);
		} catch (Exception e) {
			System.out.println("Failed to get the attachment file due to the following error: " + e.getMessage() + ". File URI: " + filename);
		}
		
		a.setDescription("aaa");
		attachmentsList.add(a);
		attachmentsArray = new Attachment[attachmentsList.size()];
		attachmentsArray = attachmentsList.toArray(attachmentsArray);
		IncomingDocumentInfo doc = new IncomingDocumentInfo(null, null, "1", "333333333", "333333333", "11/06/2018", "15380", "test   jaddi subject", "PublicNote", "privateNote");
		
		try {
			ServiceResponse sr = loc.getAmarahServiceSoap().incomingDocument("momra", "momratest", doc, attachmentsArray);
			sr.isSuccess();
			sr.getContents();
			String version = ""+sr.getDocument().getCopyNumber();
			String ex_ref=""+ sr.getDocument().getDocumentNumber();
			if( ex_ref != null && !ex_ref.trim().equalsIgnoreCase("") && version != null && !version.trim().equalsIgnoreCase("")){
				ex_ref +="/"+version;
			}
			System.out.println(version);;
			System.out.println(ex_ref);;
		} catch (RemoteException e) {
			System.out.println("Failed to connect to remote server due to the following error: " + e.getMessage());
			e.printStackTrace();
		} catch (ServiceException e) {
			System.out.println(
					"Failed to communicate with Jeddah Web Service due to the following error: " + e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			System.out.println("Failed to send document due to the following error: " + e.getMessage());
		}

		
		
	}

}
