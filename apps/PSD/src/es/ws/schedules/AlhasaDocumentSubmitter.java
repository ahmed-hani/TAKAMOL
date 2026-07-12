package es.ws.schedules;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.rmi.RemoteException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.xml.rpc.ServiceException;

import org.apache.commons.io.FilenameUtils;
import org.datacontract.schemas._2004._07.DocSystem_Bll.AttachmentInfo;
import org.datacontract.schemas._2004._07.DocSystem_Bll.DocWebNewReuest;
import org.datacontract.schemas._2004._07.DocSystem_Bll.DocWebResponse;
import org.tempuri.CreateNewDocWebLocator;
import es.cls.core.db.DBUtil;
import es.cls.ctsc.objects.Attachment;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocRecord;

public class AlhasaDocumentSubmitter extends DocumentSubmitterBase {

	@Override
	public void submitDocument(Document document) {
		AlhasaDocument  doc = null;
		try {
 
			doc = (AlhasaDocument) document;
 			CreateNewDocWebLocator sl = new CreateNewDocWebLocator();
 			DocWebNewReuest  docaa  =  doc.getDocInfo();

 	 		DocWebResponse sr =sl.getBasicHttpBinding_ICreateNewDocWeb().insertNewDocWeb(docaa);
  	 		
 	 		if (sr != null && sr.getStats().trim().equalsIgnoreCase( "OK")) {
 				String ex_ref=""+ sr.getV_doc();

				updateDocument(doc.getTransferID(),ex_ref,"");
				System.out.println( " AlhasaDocumentSubmitter   Document (" + doc.getDocInfo().getIn_ltrno() + ") has been submitted successfully  DocumentNumber: "+sr.getV_doc()+"  "+ doc.getTransferID());
			} else {
				System.out.println("Failed to submit document (" +doc.getDocInfo().getIn_ltrno() + ") to AlhasaDocument due to the following:" + doc.getTransferID());
			 
			}
 	 		
 		} catch (ServiceException e) {
			e.printStackTrace();
			System.out.println(" Alhasa Failed to submit document " + doc.getTransferID() + " '" + doc.getDocInfo().getIn_SUBJECT()+ "' due to the following error: " + e.getMessage());
		} catch (RemoteException e) {
			e.printStackTrace();
			System.out.println(" Alhasa Failed to submit document " + doc.getTransferID() + " '" + doc.getDocInfo().getIn_SUBJECT() + "' due to the following error: " + e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println(" Alhasa Failed to submit document " + doc.getTransferID() + " '" + doc.getDocInfo().getIn_SUBJECT() + "' due to the following error: " + e.getMessage());
		}
	}

	@Override
	protected ArrayList<Document> getDocumentsToSubmit() {
		ArrayList<Document> docs = new ArrayList<Document>();
		DBUtil db = null;
		ResultSet rs = null;
		try {
			db = new DBUtil("CTS");
			rs = db.execQuery(getQuery());
			while (rs.next()) {
				AlhasaDocument  alhasaDocument  =  new   AlhasaDocument();
	 			DocWebNewReuest  doc  =  new   DocWebNewReuest();

 				String correspondenceDateHijri = rs.getString("Creation_Date_Hijri");
 				correspondenceDateHijri  =getDate(correspondenceDateHijri);			
				BigDecimal privacy = rs.getBigDecimal("Privacy");
   				String subject = rs.getString("Label");
				String note = rs.getString("NOTE");
				String National_Id = rs.getString("National_Id");
				String Attachment_Description = rs.getString("Attachment_Description");
				String EXTERNAL_REFERENC = rs.getString("EXTERNAL_REFERENCE");
 				String REFERENCE_NUMBER = rs.getString("Reference_Number");
				Attachment_Description = Attachment_Description ==  null ? " no " :Attachment_Description;
				note = note ==  null ? " no " :note;
				National_Id = National_Id ==  null ? " no " :National_Id;
  				 
  				doc.setIn_DOCNAT(0);
  				doc.setIn_SUBJECT(subject);
  				doc.setIn_NOTES(note);
  				doc.setIn_FROM_DEPT(910000122);
  				doc.setIn_DEPT(910000122);
  				doc.setIn_CARDNO(National_Id);
  				doc.setIn_LTRTYP(1);
  				doc.setIn_REFTYPN(Attachment_Description);
  				doc.setIn_ltrno(REFERENCE_NUMBER);
  				doc.setIn_ltrdat(correspondenceDateHijri);
				try {
					String Target = rs.getString("Target");

					if (EXTERNAL_REFERENC != null && Target != null  && Target.equalsIgnoreCase("8020")) {
						int EXTERNAL_REFERENC_in = Integer.parseInt(EXTERNAL_REFERENC);
						doc.setIn_olddoc(EXTERNAL_REFERENC_in);
					}
				}catch(Exception e){
  					e.printStackTrace();
  				}
  				
  				 
				String folderId = rs.getString("folder_id");
				String transferID = rs.getString("transfer_ID");

				doc.setAttachmentsInfo(getDocumentAttachments(folderId));
				 
				alhasaDocument.setFolderID(folderId);
				alhasaDocument.setTransferID(transferID);
				alhasaDocument.setDocInfo(doc);
				int numAttachments =0;
				if (doc.getAttachmentsInfo() != null) {
					numAttachments = doc.getAttachmentsInfo().length;
 					if(numAttachments >0){
 						docs.add(alhasaDocument);
					}

				}

			}
		} catch (SQLException e) {
			e.printStackTrace();
			System.out.println("Failed to get docuents to submit to Alhasa due to the following error: " + e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("Failed to get docuents to submit to Alhasa due to the following error: " + e.getMessage());
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
		return docs;
	}
	
 
 
	
	protected String getQuery() {
		StringBuilder query = new StringBuilder(1000);
		query.append("SELECT  f.Label,f.Privacy,f.Priority,f.Phone_Number,f.EXTERNAL_REFERENCE,f.Target, t.EXTERNAL_REFERENCE T_EXTERNAL_REFERENCE, \n");
		query.append(" f.Service_Type,f.Reference_Number,f.Creation_Date,f.Creation_Date_Hijri \n");
		query.append(" ,f.Note,f.National_Id,f.Attachment_Description, f.dkey as folder_id, t.dkey as transfer_ID \n");
		query.append("FROM CSFOLDER   f    join     Cts_Transfer  t  on t.Folder_Id = f.dkey  and PARENT_TRANSFER is  not null   \n");
 		query.append("WHERE  YEAR  >=1441 and t.EXTERNAL_REFERENCE is null  AND TYPE = 'Outgoing'    AND  Privacy <= 2  AND trunc(to_date(creation_date,'dd/mm/yyyy'))   >=  trunc(to_date('22/03/2020','dd/mm/yyyy')) "
 				+ " AND   Transfer_To_Dept = '8020' AND   Isexternal =1 AND REFERENCE_NUMBER IS NOT NULL");
  		System.out.println("Alhasa  query "+query.toString());
		return query.toString();
	}

	protected AttachmentInfo[] getDocumentAttachments(String folderId) {

		List<AttachmentInfo> attachmentsList = new ArrayList<AttachmentInfo>();
		AttachmentInfo[] attachmentsArray = null;
		try {
			ESDocAPI esdoc = null;
			ESDoc documentESDoc = null;
			List<Attachment> listAttachment = new es.cls.ctsc.objects.Attachment().getExistAttachementByFolderIdOnly(folderId);

			for (int i = 0; i < listAttachment.size(); i++) {
				ESDocRecord record = new ESDocRecord("CTS", "CTS_ATTACHMENT", listAttachment.get(i).getID());
				ESDoc[] docs = ESDoc.fromRecord(record);

				for (int j = 0; j < docs.length; j++) {
					documentESDoc = docs[j];
					
					esdoc = new ESDocAPI(
							"getdocs:///DocMapCSDOCS.dPortal/" + documentESDoc.getLatestRevision().getId());
					File f = esdoc.getFile();
			 		System.out.println("AttachmentInfo  query  getAbsolutePath "+f.getAbsolutePath());

					if(f.exists()){
						AttachmentInfo a = new AttachmentInfo();
						 String ext = FilenameUtils.getExtension(f.getAbsolutePath()) ;
						    ext=new String(".").concat(ext);
							a.setFileExt(ext);
 						byte[] fileBytes = Files.readAllBytes(f.toPath());
						a.setAtachmentByte(fileBytes);
						attachmentsList.add(a);
					}
				}
			}			
			attachmentsArray = new AttachmentInfo[attachmentsList.size()];
			attachmentsArray = attachmentsList.toArray(attachmentsArray);
		} catch (Exception e) {
			System.out.println("Failed to prcocess resultset data due to the following error: " + e.getMessage());
		}
		return attachmentsArray;
	}
	private String getDate(String correspondenceDate){
		String  nam = "";
	      if(correspondenceDate  != null || !correspondenceDate.equalsIgnoreCase("")){
	    	   String [] names =  correspondenceDate.split("/") ;
	    	    String  f=names[2];
	    	    String  s=names[1];
	    	    if(s.length()<2)
	    	    	 s=   ("0").concat(s);
	    	    String  t=names[0];
	    	    if(t.length()<2)
	    	    	t=  ("0").concat(t);
	    	    correspondenceDate=  nam.concat(f) .concat(s) .concat(t) ;
	      }
		return correspondenceDate;
		
	}
	
	private class AlhasaDocument extends Document { 
		
		private DocWebNewReuest docInfo;

		public DocWebNewReuest getDocInfo() {
			return docInfo;
		}

		public void setDocInfo(DocWebNewReuest docInfo) {
			this.docInfo = docInfo;
		}
		

	}
	
}
