package es.ws.schedules;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.rmi.RemoteException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringEscapeUtils;
import org.codehaus.jackson.map.ObjectMapper;
import org.json.JSONObject;

import com.sun.jersey.api.client.Client;
import com.sun.jersey.api.client.ClientResponse;

import es.cls.core.db.DBUtil;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocRecord;
 
public class AlriyadDocumentSubmitter extends DocumentSubmitterBase {

	private static final String url = "http://10.120.26.4:8088/RM/RestWS/CTS/InitiateIncomingDocument";

	public AlriyadDocumentSubmitter() {
	}

	public void submitDocument(Document document) {
		AlriyadDocument  doc = null;
		try {
			 doc = (AlriyadDocument) document;
			JSONObject data = new JSONObject();
			ObjectMapper mapper = new ObjectMapper();
			String jsonString = mapper.writeValueAsString(doc.getWsincomingDocumentInfo());
			//System.out.println("jsonString()    ---------input \n" + jsonString);

			JSONObject IncomingDocumentInfo = new JSONObject(StringEscapeUtils.unescapeJava(jsonString));
			//System.out.println("IncomingDocumentInfo    ---------input \n" + IncomingDocumentInfo);
			String jsonStringat = null;
			jsonStringat = mapper.writeValueAsString(doc.getAttachments());

			 
		//	System.out.println("jsonStringat    ---------input \n" + jsonStringat);
			JSONObject attachmObj = new JSONObject(jsonStringat);
			//System.out.println("attachmObj    ---------input \n" + attachmObj);

			data.put("IncomingDocumentInfo", IncomingDocumentInfo);
			data.put("PublicNote", doc.getPublicNote());
			data.put("PrivateNote", doc.getPrivateNote());
			data.put("Attachments", attachmObj);
			String input = data.toString();
			//System.out.println("response.getStatus()    ---------input \n" + input);

			Client client = Client.create();// hostIgnoringClient();
			String userName = "MOMRA";
			String Password = "M0m3@";
			ClientResponse response = client.resource(url).type("application/json;").header("UserName", userName)
					.header("Password", Password).post(ClientResponse.class, input);

			// if (response.getStatus() != 201) {
			// throw new RuntimeException("Failed : HTTP error code : "
			// + response.getStatus());
			// }
			System.out.println("response.getStatus()    ---------" + response.getStatus());

			System.out.println("Output from Server .... \n");
			String output = response.getEntity(String.class);
			System.out.println("output   ---------" + output);

			JSONObject jsonObj = new JSONObject(output);

			boolean success = (boolean) jsonObj.get("success");
			if (success == true) {
				JSONObject pilot = jsonObj.getJSONObject("document");

				String version = pilot.getString("copyNumber");
				;
				String ex_ref = pilot.getString("documentNumber");
				if (ex_ref != null && !ex_ref.trim().equalsIgnoreCase("") && version != null
						&& !version.trim().equalsIgnoreCase("")) {
					ex_ref += "/" + version;
				}
				System.out.println("Document " + ex_ref);
				updateDocument(doc.getTransferID(), ex_ref, "");
				System.out.println(" AlriyadDocumentSubmitter  WEBSERVICE Document (" + doc.getTransferID() + " )  has been submitted successfully    CODE " + ex_ref);

			} else {
				System.out.println("   AlriyadDocumentSubmitter   WEBSERVICE Document (" + doc.getTransferID()+ " )not has been submitted successfully    CODE " + output);

			}

		} catch (RemoteException e) {
			 e.printStackTrace();
			System.out.println(" AlriyadDocumentSubmitter Failed to submit document " + doc.getFolderId()+ " due to the following error: " + e.getMessage());
		} catch (ConnectException e) {
			 e.printStackTrace();
			System.out.println(" AlriyadDocumentSubmitter Failed to submit document " + doc.getFolderId()+ " due to the following error: " + e.getMessage());
		}catch (Exception e) {
			 e.printStackTrace();
			System.out.println(" AlriyadDocumentSubmitter Failed to submit document " + doc.getFolderId()+ " due to the following error: " + e.getMessage());
		}

	}

	protected String getQuery() {
		StringBuilder query = new StringBuilder(1000);
		query.append("SELECT  Label,Privacy,Priority,Phone_Number,\n");
		query.append(" Service_Type,Reference_Number,Creation_Date,Creation_Date_Hijri , f.dkey as folder_id, t.dkey as transfer_ID\n");
		query.append("FROM CSFOLDER  f    join     Cts_Transfer  t  on t.Folder_Id = f.dkey  and PARENT_TRANSFER is  not null \n");
 			query.append( "WHERE YEAR  >=1441 and   t.EXTERNAL_REFERENCE is null   AND TYPE = 'Outgoing' AND Privacy <= 2  AND trunc(to_date(creation_date,'dd/mm/yyyy')) "
					+ "  >=  trunc(to_date('22/03/2020','dd/mm/yyyy'))   AND  Transfer_To_Dept = '7424'  and  Isexternal =1 AND REFERENCE_NUMBER IS NOT NULL");
  		System.out.println("Alriyad  query "+query.toString());
		return query.toString();
	}

	protected List<Attachment> getDocumentAttachments(String folderId) {

		ArrayList<Attachment> attachs = new ArrayList<Attachment>();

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
			 		System.out.println("Alriyad  query  getAbsolutePath "+f.getAbsolutePath());

                     if(f.exists()){

     					Attachment attachment = new Attachment();
     					attachment.setAttachBase64(encodeFileToBase64Binary(f));
     					// attachment.setAttachBase64("");
     					attachment.setDescription(documentESDoc.getDocName());
     					attachment.setFileName(documentESDoc.getDocName());
     					attachs.add(attachment);
                     }
				}
			}
		} catch (Exception e) {
			System.out.println("Failed to prcocess resultset data due to the following error: " + e.getMessage());
		}
		return attachs;

	}

	/**
	 * Brings the list of the document to be submitted through WS
	 * 
	 * @return ArrayList of the candidate documents
	 */
	@Override
	protected ArrayList<Document> getDocumentsToSubmit() {

		ArrayList<Document> docs = new ArrayList<Document>();
		DBUtil db = null;
		ResultSet rs = null;

		try {
			db = new DBUtil("CTS");
			rs = db.execQuery(getQuery());

			while (rs.next()) {
				AlriyadDocument correspondence = new AlriyadDocument();
				String folderId = rs.getString("folder_id");
				String transferID = rs.getString("transfer_ID");
				WsincomingDocumentInfo documentInfo = new WsincomingDocumentInfo();
				Attachments  attachments = new Attachments();
				documentInfo.setSubject(rs.getString("Label"));
				documentInfo.setSideMobile(rs.getString("Phone_Number"));
				documentInfo.setDeliveryMode("29");
				documentInfo.setServiceType("58");
				documentInfo.setDocumentSecurityLevel(rs.getString("Privacy"));
				documentInfo.setRecivedDocumentNumber(rs.getString("Reference_Number"));
				documentInfo.setIncomingDateHijri(rs.getString("Creation_Date_Hijri"));
				documentInfo.setIncomingDateGregorian(rs.getString("Creation_Date"));
				String Priority = rs.getString("Priority");
				String Privacy = rs.getString("Privacy");

				 if(Priority  != null  && !Priority.trim().equalsIgnoreCase("")){
		 			 
		 			  switch(Priority) {
		 	         case "1" :
		 	        	Priority  = "0"; 
		 	            break;
		 	         case "2" :
		 	        	Priority  = "2"; 
		 	            break;
		 	         case "3" :
			 	        Priority  = "3"; 
			 	        break;
		 	         case "4":
			 	        Priority  = "1"; 
		 	            break;
		 	         default :
		 	        	Priority  = "0"; 
		 	      }
		 		 }else{
		 			Priority ="0";
		 		 }
				 String departmentId ="30";
				 if(Privacy  != null  && !Privacy.trim().equalsIgnoreCase("")){
					 departmentId = (Privacy.equalsIgnoreCase("1"))?"30":"1";	 
 		 		 } 
					documentInfo.setDocumentImportance(Priority);
					documentInfo.setDepartmentId(departmentId);

				correspondence.setFolderID(folderId);
				  correspondence.setTransferID(transferID);
				correspondence.setWsincomingDocumentInfo(documentInfo);
				correspondence.setPublicNote("--"); 
				correspondence.setPrivateNote(rs.getString("Label"));
				attachments.setAttachs(getDocumentAttachments(folderId));
				correspondence.setAttachments(attachments);

				
				int numAttachments = 0;
				if (attachments.getAttachs() != null) {
					numAttachments = attachments.getAttachs().size();
					if (numAttachments > 0) {
						docs.add(correspondence);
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
		}
		return docs;

	}

	private static String encodeFileToBase64Binary(File file) {
		byte[] encoded;
		String name = null;
		try {
			encoded = Base64.encodeBase64(FileUtils.readFileToByteArray(file));
			name = new String(encoded, StandardCharsets.US_ASCII);

		} catch (IOException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return name;
	}

	public class AlriyadDocument extends Document {

		private WsincomingDocumentInfo WsincomingDocumentInfo;

		private String PublicNote;

		private String PrivateNote;

		private Attachments attachments;

		public WsincomingDocumentInfo getWsincomingDocumentInfo() {
			return WsincomingDocumentInfo;
		}

		public void setWsincomingDocumentInfo(WsincomingDocumentInfo wsincomingDocumentInfo) {
			WsincomingDocumentInfo = wsincomingDocumentInfo;
		}

		public String getPublicNote() {
			return PublicNote;
		}

		public void setPublicNote(String publicNote) {
			PublicNote = publicNote;
		}

		public String getPrivateNote() {
			return PrivateNote;
		}

		public void setPrivateNote(String privateNote) {
			PrivateNote = privateNote;
		}

		public Attachments getAttachments() {
			return attachments;
		}

		public void setAttachments(Attachments attachments) {
			this.attachments = attachments;
		}

		 

	}

	class Attachment {

		private String FileName;

		private String Description;

		private String AttachBase64;

		private byte[] attachmentBytes;

		public String getAttachBase64() {
			return AttachBase64;
		}

		public void setAttachBase64(String attachBase64) {
			AttachBase64 = attachBase64;
		}

		public String getFileName() {
			return FileName;
		}

		public void setFileName(String fileName) {
			FileName = fileName;
		}

		public String getDescription() {
			return Description;
		}

		public void setDescription(String description) {
			Description = description;
		}

		public byte[] getAttachmentBytes() {
			return attachmentBytes;
		}

		public void setAttachmentBytes(byte[] attachmentBytes) {
			this.attachmentBytes = attachmentBytes;
		}

	}

	class Attachments {
		List<Attachment> attachs;

		public List<Attachment> getAttachs() {
			return attachs;
		}

		public void setAttachs(List<Attachment> attachs) {
			this.attachs = attachs;
		}

	}
}
