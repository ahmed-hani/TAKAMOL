package es.cls.core.webservice;

import java.io.IOException;
import java.sql.ResultSet;

import org.jdom.CDATA;
import org.jdom.Element;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.services.CTSCService;
import es.ws.WSESCommon;

public class GetDocumentDetailsPortal extends WSESCommon
{
	
	public GetDocumentDetailsPortal(){
		super();
	}
	
	@SuppressWarnings("deprecation")
	public String getDocumentDetails(String referenceNumber, String year, String type,String phoneNumber,String external_ref  ,String source) throws IOException
	{
		DBUtil db = null;
		ResultSet resultset = null;	
        Element eltRoot = getTools().getRoot(); 
        CTSCService ctscService = null;
        String fullRefNumber = year + "/" + referenceNumber;
        
        String typeStr = type.equals("1") ? "Incoming" : type.equals("2") ? "Internal" : "Outgoing";
        
		try {
			
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			db = new DBUtil("CTS");
			resultset = db.execQuery("SELECT p.privacy_name_ar AS privacy, " + 
					"  tp.priority_name_ar    AS priority, " + 
					"  CASE f.STATUS WHEN 'Created' THEN 'قيد المعالجه'  ELSE 'منجزه' END    as status  ,  " + 
					"  decode(f.TYPE,'Internal',(select E.DESCRIPTION_AR  from "+schema+".CSROLE E where E.DKEY = f.source), " + 
					"(select cts_ext_organization.ORG_NAME_AR  from cts_ext_organization where f.source = cts_ext_organization.dkey)) as source, " + 
					"  f.CREATION_DATE_HIJRI, " + 
					"  f.external_ref_date, " + 
					"  f.label, " + 
					"  f.external_reference, " + 
					"  f.reference_number, " + 
					"  f2.reference_number as outgoing_number, " + 
					"  nvl(ext.org_name_ar , (select  GET_DOCUMENT_FINAL_DESTINATION(f.dkey) from dual)) as outgoing_target " + 
					"FROM csfolder f " + 
					"left JOIN cts_privacy p " + 
					"ON p.dkey = f.privacy " + 
					"left JOIN CTS_TRANSFER_PRIORITY tp " + 
					"ON tp.dkey = f.priority " + 
					"left join cts_folder_link fl on fl.linked_folder_id = f.dkey and fl.islinked = 1 " + 
					"left join csfolder f2 on f2.dkey = fl.folder_id and f2.type = 'Outgoing' " + 
					"left join cts_ext_organization ext on f2.target = ext.dkey " + 
					"where ((f.EXTERNAL_REFERENCE = '"+external_ref+"' and ( f.Phone_Number ='"+phoneNumber+"' or f.SOURCE ='"+source+"'  ) )  or (  f.Reference_Number ='"+fullRefNumber+"' or f.Reference_Number ='"+referenceNumber+"'   )  and f.type = '"+typeStr+"' ) and f.year = '"+year+"' and f.privacy = 1");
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
		        	
		        	Element eltTags7 = new Element("privacy");
		        	CDATA privacy = new CDATA(resultset.getString("privacy"));
		        	eltTags7.addContent(privacy);
		        	
		        	Element eltTags8 = new Element("priority");
		        	CDATA priority = new CDATA(resultset.getString("priority"));
		        	eltTags8.addContent(priority);

		        	Element eltTags11 = new Element("status");
		        	CDATA status = new CDATA(resultset.getString("status"));
		        	eltTags11.addContent(status);
		        	
		        	Element eltTags9 = new Element("outgoing_number");
		        	CDATA outgoingNumber = new CDATA(resultset.getString("outgoing_number"));
		        	eltTags9.addContent(outgoingNumber);
		        	
		        	Element eltTags10 = new Element("outgoing_target");
		        	CDATA outgoingTarget = new CDATA(resultset.getString("outgoing_target"));
		        	eltTags10.addContent(outgoingTarget);
		        	
		        	Folder.addContent(eltTags1);
		        	Folder.addContent(eltTags2);
		        	Folder.addContent(eltTags3);
		        	Folder.addContent(eltTags4);
		        	Folder.addContent(eltTags5);
		        	Folder.addContent(eltTags6);
		        	Folder.addContent(eltTags7);
		        	Folder.addContent(eltTags8);
		        	Folder.addContent(eltTags9);
		        	Folder.addContent(eltTags10);
		        	Folder.addContent(eltTags11);
    	
		        	eltRoot.addContent(Folder);	
		         }
	 
	        } catch (Exception e) { 
				e.printStackTrace();
	        }
		finally {
			db.close();
		}
		return ESATools.jdomToXmlString(eltRoot, true);	
	}
}