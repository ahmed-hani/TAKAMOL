package es.ws.schedules;

import java.io.File;
import java.nio.file.Files;
import java.rmi.RemoteException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import javax.xml.rpc.ServiceException;

import org.tempuri.AmarahServiceLocator;
import org.tempuri.IncomingDocumentInfo;

import es.cls.core.db.DBUtil;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocRecord;
import es.ws.Attachment;
import es.ws.ServiceResponse;

public class JeddahDocumentSubmitter extends DocumentSubmitterBase {
	private static final String ORGANIZATION_ID = "15380";

	String userName;
	String password;

	public JeddahDocumentSubmitter( ) {
 
	}

	public void submitDocument(Document document) {
		JeddahDocument doc = (JeddahDocument)document;
		AmarahServiceLocator loc = new AmarahServiceLocator();
		try {
			System.out.println("    JeddahDocumentSubmitter  WEBSERVICE  begin  " );

			ServiceResponse sr = loc.getAmarahServiceSoap().incomingDocument("momra", "QAm65NVA",
					doc.getDocInfo(), doc.getAttachments());
			System.out.println("    JeddahDocumentSubmitter  WEBSERVICE  begin sr.isSuccess()  "+sr.isSuccess()  );
			System.out.println("    JeddahDocumentSubmitter  WEBSERVICE  begin sr.toString()  "+sr.toString()  );
			System.out.println("    JeddahDocumentSubmitter  WEBSERVICE  begin sr.isSuccess()  "+sr.getDocument().getDocumentNumber()  );

			if (sr.isSuccess()) {
				String version = ""+sr.getDocument().getCopyNumber();
				String ex_ref=""+ sr.getDocument().getDocumentNumber();
				if( ex_ref != null && !ex_ref.trim().equalsIgnoreCase("") && version != null && !version.trim().equalsIgnoreCase("")){
					ex_ref +="/"+version;
				}
				updateDocument(doc.getTransferID(),ex_ref,"");
				System.out.println(
						"Document (" + doc.getDocInfo().getRecivedDocumentNumber() + ") has been submitted successfully  DocumentNumber: "+sr.getDocument().getDocumentNumber());
			} else {
				System.out.println("Failed to submit document (" + doc.getDocInfo().getRecivedDocumentNumber()
						+ ") to Jeddah due to the following:");
				System.out.println(
						"Error code: " + sr.getError_code() + "Error description: " + sr.getError_description());
			}
		} catch (RemoteException e) {
			e.printStackTrace();
			System.out.println("Failed to connect  Jeddah  to remote server due to the following error: " + e.getMessage());
		} catch (ServiceException e) {
			e.printStackTrace();
			System.out.println(
					"Failed to communicate with Jeddah Web Service due to the following error: " + e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("Failed to send document Jeddah  due to the following error: " + e.getMessage());
		}
	}

	/**
	 * Return the query that selects the requied documents to be submitted
	 */
	protected String getQuery() {
		StringBuilder query = new StringBuilder(1000);
		query.append("SELECT f.dkey as folder_id, t.dkey as transfer_ID ,f.Target,\n");
		query.append("f.EXTERNAL_REFERENCE DOCUMENT_NUMBER, \n");
 		query.append("f.PRIVACY SECURITY_LEVEL,\n");
		query.append("f.Priority Priority,\n");
		query.append("f.REFERENCE_NUMBER RECEIVED_DOCUMENT_NUMBER,\n");
		query.append("RECEIVE_DATE INCOMING_DATE,\n");
		query.append("f.LABEL SUBJECT,\n");
		query.append("'Private Note' PRIVATE_NOTE,\n");
		query.append("'Public Note' PUBLIC_NOTE\n");
 		query.append("FROM CSFOLDER f      join     Cts_Transfer  t  on t.Folder_Id = f.dkey  and PARENT_TRANSFER is  not null     \n");
 		query.append("WHERE  YEAR  >=1441 and   t.EXTERNAL_REFERENCE is null  AND TYPE = 'Outgoing'   AND  Privacy <= 2   AND  trunc(to_date(creation_date,'dd/mm/yyyy')) "
				+ "  >=  trunc(to_date('22/03/2020','dd/mm/yyyy'))   AND    Transfer_To_Dept = '7497' AND  f.dkey =14069855  and  Isexternal =1 AND REFERENCE_NUMBER IS NOT NULL");
  		System.out.println("jeddi  query "+query.toString());

		return query.toString();
	}

	/**
	 * Brings the list of the document to be submitted through WS
	 * 
	 * @return ArrayList of the candidate documents
	 */
	protected ArrayList<Document> getDocumentsToSubmit() {
		ArrayList<Document> docs = new ArrayList<Document>();
		DBUtil db = null;
		ResultSet rs = null;

		try {
			db = new DBUtil("CTS");
			try {
				rs = db.execQuery(getQuery());
			} catch (Exception e) {
				System.out.println("Failed to execute query due to the following error: " + e.getMessage());
			}
			while (rs.next()) {
				String folderId = rs.getString("folder_id");
				String transferID = rs.getString("transfer_ID");
				String Target = rs.getString("Target");
 				String name = rs.getString("DOCUMENT_NUMBER");
				String securityLevel = rs.getString("SECURITY_LEVEL");
				String Priority = rs.getString("Priority");
				String receivedDocumentNumber = rs.getString("RECEIVED_DOCUMENT_NUMBER");
				String incomingDate = rs.getString("INCOMING_DATE");
				String subject = rs.getString("SUBJECT");
				String privateNote = rs.getString("PRIVATE_NOTE");
				String publicNote = rs.getString("PUBLIC_NOTE");
  				String copynumber = null;
				String documentNumber = null;
		 		if (name != null && name.contains("/")   && Target != null  && Target.equalsIgnoreCase("7497")) {
					int l = name.lastIndexOf('/');
					copynumber = name.substring(l + 1);
					documentNumber = name.substring(0, l );
				
				if (copynumber == null || copynumber.trim().equalsIgnoreCase("")) {
					copynumber = "0";
				}
				if (documentNumber == null || documentNumber.trim().equalsIgnoreCase("")) {
					documentNumber = null;
					copynumber = null;
				}
				}
		 		 if(Priority  != null  && !Priority.trim().equalsIgnoreCase("")){
		 			 
		 			  switch(Priority) {
		 	         case "1" :
		 	        	Priority  = "0"; 
		 	            break;
 		 	         case "2" :
 		 	        	Priority  = "1"; 
		 	            break;
		 	         case "3" :
			 	        Priority  = "2"; 
			 	        break;
		 	         case "4":
			 	        Priority  = "2"; 
		 	            break;
		 	         default :
		 	        	Priority  = "0"; 
		 	      }
		 		 }else{
		 			Priority ="0";
		 		 }

				IncomingDocumentInfo doc = new IncomingDocumentInfo(documentNumber, copynumber, securityLevel,Priority ,
						receivedDocumentNumber, incomingDate, ORGANIZATION_ID, subject, publicNote, privateNote);

				;
				Attachment[] attachmentsArray  =getDocumentAttachments(folderId);
				System.out.println(" receivedDocumentNumber : " + receivedDocumentNumber +"      documentNumber : " + documentNumber +"    copynumber:  "+copynumber);
				int numAttachments = 0;
				if (attachmentsArray != null) {
					numAttachments = attachmentsArray.length;
					if (numAttachments > 0) {
						docs.add(new JeddahDocument(folderId,transferID, doc, attachmentsArray));
					}
				}
			}
		} catch (Exception e) {
			System.out.println(
					"Failed to fetch data for Jeddah integration due to the following error: " + e.getMessage());
			e.printStackTrace();
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(rs);
			return docs;
		}
	}

	/**
	 * Wrapper class to wrap up the IncomingDocumentInfo object along with the attachments array and folder ID
	 * @author user
	 *
	 */
	class JeddahDocument extends Document {
		private IncomingDocumentInfo docInfo;
		private Attachment[] attachments;

		 

		public IncomingDocumentInfo getDocInfo() {
			return docInfo;
		}

		public Attachment[] getAttachments() {
			return attachments;
		}

		public JeddahDocument() {
		}

		public JeddahDocument(String folderId,String transferId, IncomingDocumentInfo docInfo, Attachment[] attachments) {
 			this.setFolderID(folderId);
			this.setTransferID(transferId);
			this.docInfo = docInfo;
			this.attachments = attachments;
		}

	}

	protected Attachment[] getDocumentAttachments(String folderId) {

		List<Attachment> attachmentsList = new ArrayList<Attachment>();
		Attachment[] attachmentsArray = null;
		try {
			ESDocAPI esdoc = null;
			ESDoc documentESDoc = null;
			List<es.cls.ctsc.objects.Attachment> listAttachment = new es.cls.ctsc.objects.Attachment()
					.getExistAttachementByFolderIdOnly(folderId);

			for (int i = 0; i < listAttachment.size(); i++) {
				ESDocRecord record = new ESDocRecord("CTS", "CTS_ATTACHMENT", listAttachment.get(i).getID());
				ESDoc[] docs = ESDoc.fromRecord(record);

				for (int j = 0; j < docs.length; j++) {
					documentESDoc = docs[j];
					
					esdoc = new ESDocAPI(
							"getdocs:///DocMapCSDOCS.dPortal/" + documentESDoc.getLatestRevision().getId());
					File f = esdoc.getFile();
			 		System.out.println("jeddi  query  getAbsolutePath "+f.getAbsolutePath());

                    if(f.exists()){
                    	Attachment a = new Attachment();
    					a.setFileName(documentESDoc.getDocName());
					byte[] fileBytes = Files.readAllBytes(f.toPath());
					a.setAttachmentBytes(fileBytes);
					attachmentsList.add(a);
                    }
				}
			}			
			attachmentsArray = new Attachment[attachmentsList.size()];
			attachmentsArray = attachmentsList.toArray(attachmentsArray);
		} catch (Exception e) {
			System.out.println("Failed to prcocess resultset data due to the following error: " + e.getMessage());
		}
		return attachmentsArray;
	}

}
