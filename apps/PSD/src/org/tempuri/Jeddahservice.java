package org.tempuri;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import javax.xml.rpc.ServiceException;

import org.apache.commons.lang.SerializationUtils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import es.rest.IncomingCorrespondence;
import es.ws.Attachment;

public class Jeddahservice {

	public static void main(String[] args) throws ServiceException {
		AmarahServiceLocator locator = new AmarahServiceLocator();
		AmarahServiceSoapStub stub = (AmarahServiceSoapStub)locator.getAmarahServiceSoap();
		
		IncomingDocumentInfo docinfo = new IncomingDocumentInfo("","","","","","","","","","");
		byte[] amanah =  "Amanat Jeddah".getBytes();
		Attachment attach = new  Attachment(amanah, null, null, null, null, null, null, null);
		
		
		
		
		IncomingCorrespondence es = new IncomingCorrespondence();
		es.setBody("dasdsad");
		es.setExternal_reference_date_greg("");
		es.setSubject("Subject");
		es.setSendingEntity(7980);
		es.setReceivingEntity(3924);
		es.setClassification(1);
		es.setNote("test ribal");
		List<es.rest.IncomingCorrespondence.Attachment> attList = new ArrayList<>();
		
	//	es.rest.IncomingCorrespondence.Attachment att = new es.rest.IncomingCorrespondence.Attachment();
				
//		att.setFileName("miled.pdf");
//		att.setContent("");
//		attList.add(att);
		es.setAttachments(attList);
		
		 Gson gson 	= new GsonBuilder().serializeNulls().create();
		  gson.toJson(es);
//			stub.incomingDocument("momra", "momratest", docinfo,  attach);
		
	}
}
