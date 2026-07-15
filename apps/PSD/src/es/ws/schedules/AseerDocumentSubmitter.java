package es.ws.schedules;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.net.ssl.HttpsURLConnection;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;
import org.json.JSONObject;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import es.cls.core.db.DBUtil;
import es.cls.ctsc.objects.Attachment;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocRecord;
import es.ws.schedules.DocumentSubmitterBase.Document;
  
public class AseerDocumentSubmitter extends   DocumentSubmitterBase {
  
	final String urlUpload ="http://172.25.25.151/MOMRA_Services_v1.1/api/Receiver/createIncomingCorrespondence" ;
	final String urlLogin ="http://172.25.25.151/MOMRA_Services_v1.1/api/Receiver/Login" ;
	private  String UserName ="momra" ;
	private  String Password ="P@ssw0rd" ;
	private  String token   ;

 
	
	public AseerDocumentSubmitter() {
		try {
			 callToken();
		} catch (Exception e) {
 			e.printStackTrace();
		}
	}

	private  void  callToken( ) throws Exception{
	  	  
	  	  try {

	  		 
	  		    URL url = new URL(urlLogin);
	  	 
	   		HttpURLConnection conn = (HttpURLConnection) url.openConnection();
	   			conn.setRequestMethod("GET");
	   			conn.setRequestProperty("Accept", "application/json");
	   			conn.setRequestProperty("UserName",UserName );
	   			conn.setRequestProperty("Password",Password );
 	 			if (conn.getResponseCode() != 200) {
	 				throw new RuntimeException("Failed : HTTP error code : "
	 						+ conn.getResponseCode());
	 			}

	 			BufferedReader br = new BufferedReader(new InputStreamReader((conn.getInputStream())));
				String output;
				String reponsedata = "";
				while ((output = br.readLine()) != null) {
					reponsedata=reponsedata.concat(output);
				}
				conn.disconnect();
 
 				JSONObject jsonObj = new JSONObject(reponsedata);
				JSONObject response = jsonObj.getJSONObject("response");
				boolean success = (boolean) response.get("isSuccess");

				

		      if(  success == true){
		    	      token =  (String) jsonObj.get("Token"); 

		      }

	  		  } catch (Exception e) {

		  			e.printStackTrace();

		  		 }

	    }
		
 
	
		
 	
	public void submitDocument(Document document) {
    	  
    	  try {
    		  AseerCorrespondence doc = (AseerCorrespondence) document;
    			Gson gson 	= new GsonBuilder().serializeNulls().create();
     			String json = gson.toJson(doc);
 
      	 	  // URL url = new URL("http://62.149.72.241:8090/MOMRA_Services_v1.0/api/Receiver/createIncomingCorrespondence");
      		  //   URL url = new URL("http://10.5.0.10/MOMRA_Services_v1.1/api/Receiver/createIncomingCorrespondence");
       		     URL url = new URL(urlUpload);
   		 	    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
     			conn.setConnectTimeout(20000);
    			conn.setDoOutput(true);
    			conn.setRequestMethod("POST");
    			conn.setRequestProperty("User-Agent", "Mozilla/5.0");
    			conn.setRequestProperty("Content-Type", "application/json");
    			
    			conn.setRequestProperty("Token", token );
   	
    			System.out.println("   aseerDocument  WEBSERVICE doc.getTransferID  "+doc.getTransferID() +"   doc.getSubject() "+doc.getSubject()  );

    			DataOutputStream wr = new DataOutputStream(conn.getOutputStream());
    			BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(wr, "UTF-8"));
    			writer.write(json);
    			writer.flush();
    			
    			

//    			if (conn.getResponseCode() != HttpURLConnection.HTTP_CREATED) {
//    				throw new RuntimeException("Failed : HTTP error code : "
//    					+ conn.getResponseCode());
//    			}

    			BufferedReader br = new BufferedReader(new InputStreamReader((conn.getInputStream())));
     			String output;
      			String reponsedata = "";
    			System.out.println("Output from Server .... \n");
    			while ((output = br.readLine()) != null) {
    				System.out.println("aseer WEBSERVICE Document     output "+output);

    				reponsedata=reponsedata.concat(output);
    			}
    			conn.disconnect();
				System.out.println(" aseer WEBSERVICE Document     reponsedata "+reponsedata);

				JSONObject jsonObj = new JSONObject(reponsedata);
				JSONObject response = jsonObj.getJSONObject("response");
				boolean success = (boolean) response.get("isSuccess");
 
				
  
 	 	      if(  success == true){
					JSONObject Metadata = jsonObj.getJSONObject("Metadata");
					String External_Reference =  (String) Metadata.get("reference_number"); 

	 	    	    updateDocument(doc.getTransferID(),External_Reference,"");
					System.out.println(" aseer WEBSERVICE Document (" + doc.getTransferID() + " )  has been submitted successfully    CODE "+reponsedata);
	 	      }else{
					System.out.println("   aseer WEBSERVICE Document (" + doc.getTransferID() + " )not has been submitted successfully    CODE "+reponsedata);

	 	      }
    	 	      
    	 	      
				

		} catch (Exception e) {
			e.printStackTrace();
			System.out.println(" aseer Failed to submit document " + document.getTransferID()	+ "' due to the following error: " + e.getMessage());
		}

      }
	
 

	/**
	 * Return the query that selects the requied documents to be submitted
	 */
	protected String getQuery() {
		StringBuilder query = new StringBuilder(1000);
		query.append("SELECT f.LABEL ,f.Body ,f.note  ,f.TARGET ,f.SOURCE,f.Service_Type,f.Reference_Number,f.Creation_Date,f.Creation_Date_Hijri  \n");
		query.append(" ,f.Privacy,f.Priority,f.Classification,f.Attachment_Description,f.National_Id ,f.Phone_Number,f.Main_Subject , f.EXTERNAL_REFERENCE as F_EXTERNAL_REFERENCE , f.dkey as folder_id, t.dkey as transfer_ID    \n");
		query.append("FROM CSFOLDER f join     Cts_Transfer  t  on t.Folder_Id = f.dkey  and PARENT_TRANSFER is  not null  \n");
 		query.append("WHERE YEAR  >=1441  and   t.EXTERNAL_REFERENCE   is  null AND TYPE = 'Outgoing' and    Privacy <= 2  AND trunc(to_date(creation_date,'dd/mm/yyyy'))  >=  trunc(to_date('22/03/2020','dd/mm/yyyy')) "
 				+ " AND  Transfer_To_Dept = '7980' AND    Isexternal =1 AND REFERENCE_NUMBER IS NOT NULL");
  		System.out.println("aseer  query "+query.toString());

 		return query.toString();
	}

	protected List<Attachment> getDocumentAttachments(String folderId) {
		
		
  		List<Attachment> attachmentsList = new ArrayList<Attachment>();
		 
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
					esdoc = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+documentESDoc.getLatestRevision().getId());	
					File f = esdoc.getFile();
			 		System.out.println("aseer  query  getAbsolutePath "+f.getAbsolutePath());

					if(f.exists()){
					Attachment a = new Attachment();
					a.setFileName(documentESDoc.getDocName());
   					a.setContent(encodeFileToBase64Binary(f.getAbsolutePath()));
   	 				attachmentsList.add(a);}
				}
			}
			

 

			
		} catch (Exception e) {
			System.out.println("Failed to  aseer prcocess resultset data due to the following error: " + e.getMessage());
		}  
		return attachmentsList;

 	}

	/**
	 * Brings the list of the document to be submitted through WS
	 * @return ArrayList of the candidate documents
	 */
	@Override	
	protected ArrayList<Document> getDocumentsToSubmit() {
		
		ArrayList<Document> docs = new ArrayList<Document>();
		DBUtil db = null;
		ResultSet rs = null;
		
		try {
			db = new DBUtil("CTS");
			try {
				rs = db.execQuery(getQuery());
			} catch (Exception e) {
				System.out.println("Failed aseer to execute query due to the following error: " + e.getMessage());
			}
			while (rs.next()) {
				String folderId = rs.getString("folder_id");
				String transferID = rs.getString("transfer_ID");

				AseerCorrespondence correspondence  = new AseerCorrespondence();
				  correspondence.setSubject(rs.getString("LABEL"));
				 String  body = rs.getString("Body");
				 if(body ==  null  || body.trim().equalsIgnoreCase("")){
					 body="..";
				 }
	    		  correspondence.setBody(body);
	    		  correspondence.setReceivingEntity(rs.getInt("TARGET"));
	    		  correspondence.setSendingEntity(rs.getInt("SOURCE"));
	    		  correspondence.setServiceType(rs.getInt("Service_Type"));
	    		  correspondence.setExternal_Reference_Number(rs.getString("Reference_Number"));
	    		  String  Creation_Date = rs.getString("Creation_Date");
	    		  Creation_Date= getDate(Creation_Date);
				  correspondence.setExternal_reference_date_greg(Creation_Date);
				  String  Creation_Date_Hijri = rs.getString("Creation_Date_Hijri");
				  Creation_Date_Hijri= getDate(Creation_Date_Hijri);
		 		  correspondence.setExternal_reference_date_hijri(Creation_Date_Hijri);
		 		  correspondence.setPrivacy(rs.getInt("Privacy"));
				  correspondence.setPriority(rs.getInt("Priority"));
				  correspondence.setClassification(rs.getInt("Classification"));
				  correspondence.setNumberOfAttachment(rs.getString("Attachment_Description"));
	    		  correspondence.setNote(rs.getString("note"));
				  correspondence.setCorrespondenceType(3);
				  correspondence.setIdentityNumber(rs.getString("National_Id"));
				  correspondence.setPhoneNumber(rs.getString("Phone_Number"));
				  correspondence.setMainSubject(rs.getInt("Main_Subject"));
				  correspondence.setFolderID(folderId);
				  correspondence.setTransferID(transferID);
				   
				correspondence.setAttachments(getDocumentAttachments(folderId));
				
 				int numAttachments =0;
				if (correspondence.getAttachments() != null) {
					numAttachments = correspondence.getAttachments().size();
					correspondence.setNumberOfAttachment(String.valueOf(numAttachments));
					if(numAttachments >0){
						docs.add(correspondence);
					}

				}

				
			}
		} catch (SQLException e) {
			System.out.println("Failed to fetch data for aseer integration due to the following error: " + e.getMessage());
			e.printStackTrace();
		}catch (Exception e) {
			System.out.println("Failed to fetch data for aseer integration due to the following error: " + e.getMessage());
			e.printStackTrace();
		} 
		finally {
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
		  		return docs;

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
	    	    correspondenceDate= nam.concat(t+"/") .concat(s+"/") .concat(f) ;
	      }
		return correspondenceDate;
		
	}
	
	 
	private static String encodeFileToBase64Binary(String fileName ) {
		byte[] encoded;
		String name = null;
		try {
		    File file = new File(fileName);
			encoded = Base64.encodeBase64(FileUtils.readFileToByteArray(file));
			name = new String(encoded, StandardCharsets.US_ASCII);

		} catch (IOException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return name;
	}
	
	  public String getToken() {
		return token;
	}





	public void setToken(String token) {
		this.token = token;
	}





	public String getUrlUpload() {
		return urlUpload;
	}





	public String getUrlLogin() {
		return urlLogin;
	}

	class AseerCorrespondence extends Document  {

		
		private String Token;
		
		private String Subject;
		
		private String Body;
		
		private int ReceivingEntity;
		
		private int SendingEntity;
		
		private int ServiceType;
		
		private String External_Reference_Number;
		
		private String External_reference_date_greg;
		
		private String External_reference_date_hijri;
		
		private int Privacy;
		
		private int Priority;
		
		private int Classification;
		
		private String NumberOfAttachment;
		
		private String Note;
		
		private int CorrespondenceType;
		
		private String identityNumber;
		
		private String phoneNumber;
		
		private int MainSubject;
		
		private int SubSubject;
		
		private List<Attachment> attachments;
		
		private String ReferenceNumber;
		
		private String LinkedReferenceNumber;
		
		private String VersionNumber;
		
 		 

	



		public String getToken() {
			return Token;
		}



		public void setToken(String token) {
			Token = token;
		}



		public String getSubject() {
			return Subject;
		}



		public void setSubject(String subject) {
			Subject = subject;
		}



		public String getBody() {
			return Body;
		}



		public void setBody(String body) {
			Body = body;
		}



		public int getReceivingEntity() {
			return ReceivingEntity;
		}



		public void setReceivingEntity(int receivingEntity) {
			ReceivingEntity = receivingEntity;
		}



		public int getSendingEntity() {
			return SendingEntity;
		}



		public void setSendingEntity(int sendingEntity) {
			SendingEntity = sendingEntity;
		}



		public int getServiceType() {
			return ServiceType;
		}



		public void setServiceType(int serviceType) {
			ServiceType = serviceType;
		}



		public String getExternal_Reference_Number() {
			return External_Reference_Number;
		}



		public void setExternal_Reference_Number(String external_Reference_Number) {
			External_Reference_Number = external_Reference_Number;
		}



		public String getExternal_reference_date_greg() {
			return External_reference_date_greg;
		}



		public void setExternal_reference_date_greg(String external_reference_date_greg) {
			External_reference_date_greg = external_reference_date_greg;
		}



		public String getExternal_reference_date_hijri() {
			return External_reference_date_hijri;
		}



		public void setExternal_reference_date_hijri(String external_reference_date_hijri) {
			External_reference_date_hijri = external_reference_date_hijri;
		}



		public int getPrivacy() {
			return Privacy;
		}



		public void setPrivacy(int privacy) {
			Privacy = privacy;
		}



		public int getPriority() {
			return Priority;
		}



		public void setPriority(int priority) {
			Priority = priority;
		}



		public int getClassification() {
			return Classification;
		}



		public void setClassification(int classification) {
			Classification = classification;
		}



		public String getNumberOfAttachment() {
			return NumberOfAttachment;
		}



		public void setNumberOfAttachment(String numberOfAttachment) {
			NumberOfAttachment = numberOfAttachment;
		}



		public String getNote() {
			return Note;
		}



		public void setNote(String note) {
			Note = note;
		}



		public int getCorrespondenceType() {
			return CorrespondenceType;
		}



		public void setCorrespondenceType(int correspondenceType) {
			CorrespondenceType = correspondenceType;
		}



		public String getIdentityNumber() {
			return identityNumber;
		}



		public void setIdentityNumber(String identityNumber) {
			this.identityNumber = identityNumber;
		}



		public String getPhoneNumber() {
			return phoneNumber;
		}



		public void setPhoneNumber(String phoneNumber) {
			this.phoneNumber = phoneNumber;
		}



		public int getMainSubject() {
			return MainSubject;
		}



		public void setMainSubject(int mainSubject) {
			MainSubject = mainSubject;
		}



		public int getSubSubject() {
			return SubSubject;
		}



		public void setSubSubject(int subSubject) {
			SubSubject = subSubject;
		}



		public List<Attachment> getAttachments() {
			return attachments;
		}



		public void setAttachments(List<Attachment> attachments) {
			this.attachments = attachments;
		}



		public String getReferenceNumber() {
			return ReferenceNumber;
		}



		public void setReferenceNumber(String referenceNumber) {
			ReferenceNumber = referenceNumber;
		}

	 
	 
		public String getLinkedReferenceNumber() {
			return LinkedReferenceNumber;
		}



		public void setLinkedReferenceNumber(String linkedReferenceNumber) {
			LinkedReferenceNumber = linkedReferenceNumber;
		}
		
		public String getVersionNumber() {
			return VersionNumber;
		}



		public void setVersionNumber(String versionNumber) {
			VersionNumber = versionNumber;
		}



		 
	
	 }

	  public	 class Attachment { 
			
			
			private String FileName;
			
			private String content;
			
			public String getFileName() {
				return FileName;
			}
			public void setFileName(String fileName) {
				FileName = fileName;
			}
			public String getContent() {
				return content;
			}
			public void setContent(String content) {
				this.content = content;
			}
			}

}
