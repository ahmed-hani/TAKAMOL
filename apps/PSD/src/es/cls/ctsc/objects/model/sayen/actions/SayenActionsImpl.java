package es.cls.ctsc.objects.model.sayen.actions;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.ResultSet;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.codehaus.jackson.JsonNode;
import org.codehaus.jackson.map.ObjectMapper;
import org.jdom.Element;
import org.json.JSONObject;

import org.json.JSONArray;

import ects.pdfjs.annotations.AnnotationsBO;
import ects.pdfjs.doc.ESDocAPI;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.cls.ctsc.objects.model.http.HttpRequestUtil;
import es.cls.ctsc.objects.model.sayen.dto.SignRequest;
import es.cls.ctsc.objects.model.sayen.dto.Stamp;
import es.cls.ctsc.objects.model.sayen.dto.VerifyRequest;
import es.cls.ctsc.objects.model.sms.SmsService;
import es.cls.doc.ESDocParams;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;

public class SayenActionsImpl extends BaseDispatcher {
/*	
	http://127.0.0.1:8091/api/stc-sayen/otp/sign
		http://127.0.0.1:8091/api/stc-sayen/otp/verify
		http://127.0.0.1:8091/api/stc-sayen/otp/resend/33149b53-dd26-4f7b-9d32-0687f7a90d06
		http://127.0.0.1:8091/api/stc-sayen/register
			
			
*/
	//private final String BASE_URL = "http://127.0.0.1:8091/api/stc-sayen";
	private final String BASE_URL = "http://localhost:8091/api/stc-sayen";
	
	@Override
	protected Element buildDefaultRootElement() {
		return null;
	}

	@Override
	protected String getFMRoot() {
		return null;
	}

	public void cmd_checkemailstatus() throws Exception {
		String email = getParamS("email", "");
		String documentId = getParamS("documentId", "");
		// System.err.println("Received email: " + email);
	
		if(checkSignatureforDoc(documentId).equalsIgnoreCase("SAYEN_DOC")) {
			processJsonO(new JSONObject().put("data", "Signed"));
		}else {
		
		// Create URL
		String url = String.format("%s/%s/%s", BASE_URL, "checkEmailStatus", email);
		
		// Perform Get Request
		String responseBody = HttpRequestUtil.performGetRequest(url);

		// Return JSON
		processJsonO(new JSONObject().put("data", responseBody));
		}
	}
	
	public void cmd_resetotp() throws Exception {
		String transactionId = getParamS("transactionId", "");
		// System.err.println("Received transactionId: " + transactionId);
		
		// Create URL
		String url = String.format("%s/%s/%s", BASE_URL, "otp/resend/", transactionId);
		
		// Perform Get Request
		String responseBody = HttpRequestUtil.performGetRequest(url);

		// Return JSON
		processJsonO(new JSONObject().put("data", responseBody));
	}
	   
	public void cmd_signdocument() throws Exception {
		String jsonString = getParamS("jsonString", "");
		org.codehaus.jettison.json.JSONObject json = new org.codehaus.jettison.json.JSONObject(jsonString);
		
		org.codehaus.jettison.json.JSONObject jsonresponse= AnnotationsBO.getStcSignPosition(json);
		float pdfSignatureHeight=Float.parseFloat(jsonresponse.getString("pdfSignatureHeight"));
		float pdfSignatureWidth=Float.parseFloat(jsonresponse.getString("pdfSignatureWidth"));
		float pdfSignatureY=Float.parseFloat(jsonresponse.getString("pdfSignatureY"));
		float pdfSignatureX=Float.parseFloat(jsonresponse.getString("pdfSignatureX"));
		int page=jsonresponse.getInt("page");
		String imageBytess=jsonresponse.getString("imageBytess");
		String documentId = getParamS("documentId", "");
		String pw = getParamS("p_key", "");
		String firstName = getParamS("firstName", "");
		String lastName = getParamS("lastName", "");
		String email = getParamS("email", "");

		// System.err.println("Received documentId: " + documentId);
		// System.err.println("Received pw: " + pw);
		// System.err.println("Received firstName: " + firstName);
		// System.err.println("Received lastName: " + lastName);
		// System.err.println("Received email: " + email);
		if(checkSignatureforDoc(documentId).equalsIgnoreCase("SAYEN_DOC")) {
			processJsonO(new JSONObject().put("data", "Signed"));
		}else {
			
	
		String	csDocIdS = "getdocs:///DocMapCSDOCS.dPortal/" + documentId;
		ESDocAPI docAPI = new ESDocAPI(csDocIdS);

		File file = docAPI.getLatestRevision().getFile();
		System.err.println("Latest Revision: " + docAPI.getLatestRevision());
		
		String fileDocBase64 = convertFileToBase64(file);
	//	System.err.println("Latest Revision: fileDocBase64: " + fileDocBase64);

		// Create URL
		String url = String.format("%s/%s/", BASE_URL, "otp/sign");
		
		  String fileName = file.getName().toLowerCase();
		    if (!fileName.endsWith(".pdf")) {
		        System.err.println("WARNING: File is not a PDF! FileName: " + fileName);
		        // لو محتاج تحول صورة لـ PDF حطها هنا
		    }
		
		
		
		//String stampurl = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
		//File barcodeImgFile=new File(stampurl+"apps/ects/pdfjs/web/AnnotationImages/stc-sign-stamp.png");
		
		String stampDocBase64 = imageBytess;//convertFileToBase64(barcodeImgFile);
		// Create the JSON Payload
		Stamp stamp=new Stamp();
		stamp.setImageBase64(stampDocBase64);
		stamp.setUpperRightX(pdfSignatureX+pdfSignatureWidth);
		stamp.setUpperRightY(pdfSignatureY+pdfSignatureHeight);
		stamp.setPageNo(page);
		
		stamp.setLowerLeftX(pdfSignatureX);
		stamp.setLowerLeftY(pdfSignatureY);
		
		
        SignRequest signRequest = new SignRequest(email, pw, firstName, lastName, fileDocBase64,stamp);
        String jsonPayload = HttpRequestUtil.convertObjectToJson(signRequest);
        
        // Perform Post Request
        String responseBody = HttpRequestUtil.performPostRequest(url, jsonPayload, null);

        // Return JSON
		processJsonO(new JSONObject().put("data", responseBody));
		}
	}

	
	public void cmd_verifydocument() throws Exception {
		String pw = getParamS("p_key", "");
		String email = getParamS("email", "");
		 String documentId = getParamS("documentId", "");
		 String attachmentId=getParamS("attachmentId", "");
		 String userCode = getParamS("userCode", "");
		String transactionId = getParamS("transactionId", "");
		String verificationCode = getParamS("verificationCode", "");

		// System.err.println("Received pw: " + pw);
		// System.err.println("Received email: " + email);
		// System.err.println("Received transactionId: " + transactionId);
		// System.err.println("Received verificationCode: " + verificationCode);
		// System.err.println("Received documentId: " + documentId);
		// System.err.println("Received userCode: " + userCode);
		
		// Create URL
		String url = String.format("%s/%s/", BASE_URL, "otp/verify");
		
		// Create the JSON Payload
		VerifyRequest verifyRequest = new VerifyRequest(email, pw, transactionId, verificationCode);
        String jsonPayload = HttpRequestUtil.convertObjectToJson(verifyRequest);
        
        // Perform Post Request
        String responseBody = HttpRequestUtil.performPostRequest(url, jsonPayload, null);

		Map<String, Object> dataFromJson = extractDataFromJsonVerifyDocument(responseBody);
		String finalDoc = (String) dataFromJson.get("SignedFileBytes");
		System.out.println("finalDoc >>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>");
		System.out.println(finalDoc);
		System.out.println("finalDoc >>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>");

		TmpFile f = TmpFile.createNew(UUID.randomUUID().toString(), ".pdf", true);
		
		
		byte[] decodedBytes = Base64.getDecoder().decode(finalDoc);    
		//gazar change should delete after test
		/*
		 * try (FileOutputStream fos = new
		 * FileOutputStream("D:/TAKAMOL_WS/signed_file-"+UUID.randomUUID().toString()+
		 * ".pdf")) { fos.write(decodedBytes);
		 * System.out.println("save file in  C:/Project/signed_file-"+UUID.randomUUID().
		 * toString()+".pdf"); } catch (Exception e) {
		 * System.err.println("fail to save file   : " + e.getMessage()); }
		 */
		// last line for delete
		
		try(FileOutputStream fileOutputStream =	new	FileOutputStream(f.getFileObject())) 
		{ fileOutputStream.write(decodedBytes); }
		
		String csDocIdS = "getdocs:///DocMapCSDOCS.dPortal/" + documentId;
		ESDocAPI docAPI = new ESDocAPI(csDocIdS);
//		docAPI.addRevision(null);
////
//
		ESDocParams docParams = new ESDocParams(f.getFileObject());
		docParams.setDocName(docAPI.getDocName());
		docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
		docParams.setUser(userCode);
		docParams.setDescription("SAYEN_DOC");
//		// docParams.set
//
		String lastestDkey = "";
		try {
			docAPI.lock();
			docAPI.addRevision(docParams);
			docAPI.unlock();
			SqlTool.execute("CTS", "update CTS_ATTACHMENT set IS_STC_SIGNED = 'true' "
					+ "where dkey = " +attachmentId );
			
			DBUtil db = null;
			ResultSet res = null;
			try
			{
				db = new DBUtil("dPortal");
				res = db.execQuery("select top 1 dkey from csdocs where recordkey = " + attachmentId +" and tablename = 'CTS_ATTACHMENT' and current_version = 'true'");
				
				while(res.next())
				{
					lastestDkey = res.getString("dkey");
				}
				DBUtil.closeRS(res);
				
				 db.executeUpdate( "update csviewer_annots  set CSDOCID="+lastestDkey +",docuri='getdocs:///DocMapCSDOCS.dPortal/" + lastestDkey + "'  where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + documentId + "'");
				
				
			} catch (Exception e) {
				e.printStackTrace();
			}finally
			{
				DBUtil.closeRS(res);
				DBUtil.close(db);
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			docAPI.unlock();
		}
		
        // Return JSON
		//processJsonO(new JSONObject().put("data", responseBody));
		JSONObject obj=	new JSONObject();
		obj.put("responsedata",new JSONObject(responseBody));
		obj.put("lastestDkey", lastestDkey);
		
		processJsonO(obj);
		
	//	SmsService.sendSms("The SMS API has called from verify", "966564609868");
		
	} 
	
	private Map<String, Object> extractDataFromJsonVerifyDocument(String jsonString) {
		Map<String, Object> result = new HashMap<>();
		try {
			ObjectMapper objectMapper = new ObjectMapper();
			JsonNode rootNode = objectMapper.readTree(jsonString);
			JsonNode dataNode = rootNode.get("data");
			if (dataNode != null) {
				boolean completed = dataNode.get("Completed").getBooleanValue();
				String signedFileBytes = dataNode.get("SignedFileBytes").getTextValue();

				result.put("Completed", completed);
				result.put("SignedFileBytes", signedFileBytes);
			} else {
				System.out.println("Data node is missing in the JSON response.");
			}
		} catch (Exception e) {
			System.out.println("An error occurred while parsing the JSON: " + e.getMessage());
			e.printStackTrace();
		}

		return result;
	}
	
    private String convertFileToBase64(File file) throws IOException {
        byte[] fileContent = Files.readAllBytes(file.toPath());
        String base64String = Base64.getEncoder().encodeToString(fileContent);
        return base64String;
    }
    
    private String checkSignatureforDoc(String documentId) {
    	String DESCRIPTION = SqlTool.selectOneString("dPortal", "SELECT DESCRIPTION FROM CSDOCS WHERE DKEY = "+documentId);
    	return DESCRIPTION;
    }

    
    public void cmd_register() throws Exception {
		DBUtil db = null;
		ResultSet rs = null;
		try {
			db = new DBUtil("dPortal");
			JSONObject jsonObject = new JSONObject();
			rs=db.execQuery("select EMAIL,FIRSTNAME,LASTNAME,MOBILE,IDENTITY_NUMBER from CSUSER where usercode ='"+CurrentESSession.getUserCode()+"';");
			while(rs.next()) {			
				jsonObject.put("email", rs.getString("EMAIL") == null?"No EMAIL":rs.getString("EMAIL"));
				jsonObject.put("firstName", rs.getString("FIRSTNAME") == null?"No FIRSTNAME":rs.getString("FIRSTNAME"));
				jsonObject.put("lastName", rs.getString("LASTNAME") == null?"No LASTNAME":rs.getString("LASTNAME"));
				jsonObject.put("mobileNumber", rs.getString("MOBILE") == null?"No MOBILE":"+"+rs.getString("MOBILE"));
				jsonObject.put("identityNumber", rs.getString("IDENTITY_NUMBER") == null?"No IDENTITY_NUMBER":rs.getString("IDENTITY_NUMBER"));
			}
			String url = String.format("%s/%s/", BASE_URL, "register");
	        // Perform Post Request
	        String responseBody = HttpRequestUtil.performPostRequest(url, jsonObject.toString(), null);
	        // Return JSON
			processJsonO(new JSONObject().put("data", responseBody));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
    
    
}
