package es.cls.core.webservice;

import java.io.IOException;
import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import org.jdom.CDATA;
import org.jdom.Element;

import backport.api.edu.emory.mathcs.backport.java.util.Arrays;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
 import es.cls.services.CTSCService;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocRecord;
import es.cls.pool.TmpFile;
import es.ws.WSESCommon;

public class GetDocumentDetailsTaskService extends WSESCommon
{
	
	public GetDocumentDetailsTaskService(){
		super();
	}
	
	@SuppressWarnings("deprecation")
	public String getDocumentDetails(String documentId) throws IOException
	{
		DBUtil db = null;
		ResultSet resultset = null;	
        Element eltRoot = getTools().getRoot(); 
        CTSCService ctscService = null;
        
		try {
			
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

			db = new DBUtil("CTS");
			resultset = db.execQuery("select decode(f.TYPE,'Internal',(select E.DESCRIPTION_AR  from "+schema+".CSROLE E where E.DKEY = f.source),"
					+ "(select cts_ext_organization.ORG_NAME_AR  from cts_ext_organization where f.source = cts_ext_organization.dkey)) as source, f.CREATION_DATE_HIJRI, f.external_ref_date, f.label, f.external_reference,f.reference_number, "
					+ " (select (REGEXP_SUBSTR (REFERENCE_NUMBER, '[^/]+', 1, 2)  || '/' || REGEXP_SUBSTR (REFERENCE_NUMBER, '[^/]+', 1, 1)) as REFERENCE_NUMBER from csfolder where dkey = GET_DOCUMENT_LAST_OUT_TASDEED(f.dkey)) as outgoing_number,"
					+ " (select (REGEXP_SUBSTR (creation_date_hijri, '[^/]+', 1, 1)  || '-' || REGEXP_SUBSTR (creation_date_hijri, '[^/]+', 1, 2) || '-' || REGEXP_SUBSTR (creation_date_hijri, '[^/]+', 1, 3)) as creation_date_hijri  from csfolder where dkey = GET_DOCUMENT_LAST_OUT_TASDEED(f.dkey)) as outgoing_date,"
					+ " (select ext.org_name_ar from csfolder f2 join cts_ext_organization ext on ext.dkey = f2.target where f2.dkey = GET_DOCUMENT_LAST_OUT_TASDEED(f.dkey)) as outgoing_target "
					+ "from csfolder f  " +  
					"where f.dkey = '"+documentId + "'");
		        while (resultset.next()) 
		        {
		        	Element Folder = new Element("Folder");
		        	
		        	Element eltTags1 = new Element("SOURCE");
		        	CDATA SOURCE = new CDATA(resultset.getString("SOURCE"));
		        	eltTags1.addContent(SOURCE);
		        
		        	Element eltTags2 = new Element("EXTERNAL_REF_DATE");
		        	CDATA ERD = new CDATA(resultset.getString("EXTERNAL_REF_DATE"));
		        	eltTags2.addContent(ERD);
		        
		        	Element eltTags3 = new Element("LABEL");
		        	CDATA mainSubject = new CDATA(resultset.getString("LABEL"));
		        	eltTags3.addContent(mainSubject);
		        	
		        	Element eltTags4 = new Element("EXTERNAL_REFERENCE");
		        	CDATA externalReference = new CDATA(resultset.getString("EXTERNAL_REFERENCE"));
		        	eltTags4.addContent(externalReference); 
		        	
		        	Element eltTags5 = new Element("REFERENCE_NUMBER");
		        	CDATA referenceNumb = new CDATA(resultset.getString("REFERENCE_NUMBER"));
		        	eltTags5.addContent(referenceNumb);
		        	
		        	Element eltTags6 = new Element("CREATION_DATE_HIJRI");
		        	CDATA creationDate = new CDATA(resultset.getString("CREATION_DATE_HIJRI"));
		        	eltTags6.addContent(creationDate);
		        	
		        	Element eltTags7 = new Element("outgoing_number");
		        	CDATA outgoingNumber = new CDATA(resultset.getString("outgoing_number"));
		        	eltTags7.addContent(outgoingNumber);
		        	
		        	Element eltTags8 = new Element("outgoing_date");
		        	CDATA outgoingDate = new CDATA(resultset.getString("outgoing_date"));
		        	eltTags8.addContent(outgoingDate);
		        	
		        	Element eltTags9 = new Element("outgoing_target");
		        	CDATA outgoingTarget = new CDATA(resultset.getString("outgoing_target"));
		        	eltTags9.addContent(outgoingTarget);
		        	
		        	Folder.addContent(eltTags1);
		        	Folder.addContent(eltTags2);
		        	Folder.addContent(eltTags3);
		        	Folder.addContent(eltTags4);
		        	Folder.addContent(eltTags5);
		        	Folder.addContent(eltTags6);
		        	Folder.addContent(eltTags7);
		        	Folder.addContent(eltTags8);
		        	Folder.addContent(eltTags9);
    	
		        	eltRoot.addContent(Folder);	
		         }
	 
	        } catch (Exception e) { 
				e.printStackTrace();
	        }
		finally {
			DBUtil.closeRS(resultset);
			DBUtil.close(db);
		}
		return ESATools.jdomToXmlString(eltRoot, true);	
	}
	
	public String getAttachments(String documentId)
	{
		DBUtil db = null;
		ResultSet resultset = null;	
		Element eltRoot = getTools().getRoot();
		try
		{
			db = new DBUtil("CTS");
			String query = "select * From cts_attachment where folder_id = " + documentId;
			resultset = db.execQuery(query);
			List<ESDoc> docs = new ArrayList<ESDoc>();
			 while (resultset.next())
			 {
				String attachmentId = resultset.getString("DKEY");
				
				ESDocRecord  docRec = new ESDocRecord("CTS","CTS_ATTACHMENT",attachmentId);
				docs.addAll(Arrays.asList(ESDoc.fromRecord(docRec)));
			 }
			 
			 String ip = InetAddress.getLocalHost().getHostAddress();
			 
			Element filesElement = new Element("FILES");
			for(int i =0 ; i<docs.size(); i++)
			{
				ESDoc doc = docs.get(i);
				String filename = "FILE" + (i+1);
				TmpFile tmp = TmpFile.createNew(filename, "pdf", true);
				
				Files.copy(doc.getFile().toPath(), tmp.getFileObject().toPath(), StandardCopyOption.REPLACE_EXISTING);
				String tmpUrl = "http://"+ip+":8085/tmp/"+ tmp.getFileObject().getName();
	             
	            Element element = new Element("FILE");
	        	CDATA fileData = new CDATA(tmpUrl);
	        	element.addContent(fileData);
	        	
	        	filesElement.addContent(element);
			}
			
			eltRoot.addContent(filesElement);
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally
		{
			DBUtil.closeRS(resultset);
			DBUtil.close(db);
		}
		return ESATools.jdomToXmlString(eltRoot, true);
	}
}