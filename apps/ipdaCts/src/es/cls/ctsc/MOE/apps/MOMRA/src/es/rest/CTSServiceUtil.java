package es.cls.ctsc.MOE.apps.MOMRA.src.es.rest;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.CoreService;
import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.token.es.ESToken;
import es.cls.core.tools.HexString;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.bam.Audit;
import es.cls.ctsc.bam.EnumCTSAuditOperations;
//import es.cls.ctsc.manager.MOMRAManager;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.CTSAuditOperations;
import es.cls.ctsc.objects.CTSConfig;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.UserAPI;
import es.cls.ctsc.objects.config.Configuration;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.doc.ESDocParams;
import es.cls.services.CTSCService;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;

public class CTSServiceUtil {
	/**
	 * Validate Token
	 * 
	 * @param token
	 * @param object
	 * @return usercode
	 * @throws Exception
	 */
	public static String validate(String token, JSONObject object) throws Exception {
		ESToken esToken = null;
		String usercode = null;
		try {
			esToken = new ESToken(new HexString(token));
			usercode = esToken.getUsercode();

		} catch (Exception e) {
			e.printStackTrace();
			object.put("isSuccess", "false");
			object.put("errorDescription", "Invalid Token.Please generate a new token");
		}
		return usercode;
	}
	
	//mahmoud
	public static String validate(String token) throws Exception {
		ESToken esToken = null;
		String usercode = "";
		try {
			System.out.println("Token==> "+token);
			esToken = new ESToken(new HexString(token));
			usercode = esToken.getUsercode();

		} catch (Exception e) {
			e.printStackTrace();
		}
		return usercode;
	}
	
	
	
	static  void insertToWSLogs(String functionName ,String userCode,String status, String response)   {
		DBUtil db = null;
		try {
			db = new DBUtil("CTS");
 			db.execInsert(String.format("INSERT INTO WS_INCOMING_REQUESTS_LOGS (FUNCTION_NAME,USERCODE,SUCCESS_STATUS,RESPONSE) values ('%s','%s','%s','%s')", functionName,userCode,status,response));
			db.commit();
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("Failed to execute insert log statement due to the following error: " + e.getMessage());
 
		}finally {
			DBUtil.close(db);
		} 
		
	}
	
	
    public static String getClientIp(HttpServletRequest request) {

        String remoteAddr = "";

        if (request != null) {
            remoteAddr = request.getHeader("X-FORWARDED-FOR");
            if (remoteAddr == null || "".equals(remoteAddr)) {
                remoteAddr = request.getRemoteAddr();
            }
        }

        return remoteAddr;
    }
    
	
	
	static String callAseerToken() throws Exception {
		String urlLogin = "https://aes.ars.gov.sa/MOMRA_Services_v1.1/api/Receiver/Login";
		// String urlLogin
		// ="https://aes.ars.gov.sa/MOMRA_Services_v1.1/api/Receiver/Login";
		String UserName = "momra";
		String Password = "P@ssw0rd";
		String token = null;
		try {

			URL url = new URL(urlLogin);

			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setRequestMethod("GET");
			conn.setRequestProperty("Accept", "application/json");
			conn.setRequestProperty("UserName", UserName);
			conn.setRequestProperty("Password", Password);
			if (conn.getResponseCode() != 200) {
				throw new RuntimeException("Failed : HTTP error code : " + conn.getResponseCode());
			}

			BufferedReader br = new BufferedReader(new InputStreamReader((conn.getInputStream())));
			String output;
			String reponsedata = "";
			while ((output = br.readLine()) != null) {
				reponsedata = reponsedata.concat(output);
			}
			conn.disconnect();

			JSONObject jsonObj = new JSONObject(reponsedata);
			JSONObject response = jsonObj.getJSONObject("response");
			boolean success = (boolean) response.get("isSuccess");

			if (success == true) {
				token = (String) jsonObj.get("Token");

			}

		} catch (Exception e) {

			e.printStackTrace();

		}
		return token;

	}
	
	
	  public static int getbranchUser(String userName)
			    throws Exception
		{
		  DBUtil dbUtil = null;
			ResultSet rs = null;
			int branch =0 ;
			try {				
				dbUtil = new DBUtil();
				String strSQL = "SELECT  BRANCH_ID From CSUSER WHERE   USERCODE = '"+userName+"'";
				rs = dbUtil.execQuery(strSQL);
				while (rs.next()) {
					branch = rs.getInt("BRANCH_ID");
				}


			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(dbUtil);
			}

			return branch;
		}
	  
	  
	  public static int getUserNumber(String usercode,String usernumber ,int branch )
			    throws Exception
		{
		  DBUtil dbUtil = null;
			ResultSet rs = null;
			int dkey =0 ;

			try {				
				dbUtil = new DBUtil();
				String strSQL = "SELECT  dkey  From PORTAL_MOMRA.Csuser WHERE     (  USERCODE = '"+usercode+"'  or  Employee_ID = '"+usernumber+"'  ) and  BRANCH_ID = "+branch;
				rs = dbUtil.execQuery(strSQL);
				while (rs.next()) {
					dkey = rs.getInt("dkey");
				}


			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(dbUtil);
			}

			return dkey;
		}
	  
	  
//		public static JSONObject createOutgoingDocumentwithoutfile(IncomingCorrespondence incomingCorrespondence,String usercode, String linkedFolderId, String linkedTransferId, boolean isLinkedFolderAccepted  ) throws Exception {
//	    	//	String token = getParamS("token", "");
//	    		String documentCategory ="Outgoing";
//	    		org.json.JSONObject jsonRet = null;
//	     		try {
//	    			jsonRet = new org.json.JSONObject();
//	    			 
//	    				
//	    				List<ESDocParams> lstuploadedfiles = new ArrayList();
//	    				Configuration conf = CTSConfig.getConfigurationForAuser(new HashtableParams(),
//	    						usercode);
//	    				String itemtablebame = conf.getNode(documentCategory).getAttributes().getString("DETAILS_TABLE", "OTHERS");
//	    				String folderView = conf.getNode(documentCategory).getAttributes().getString("folderView", "CSFOLDER");
//	    				if ((itemtablebame == null) || (itemtablebame.length() == 0)) {
//	    					itemtablebame = "OTHERS";
//	    				}
//	    				CTSCService service = (CTSCService) clsStaticData.getService("ctsc");
//	    				ESURI dest = URISolver.resolve(ESDB.toURI(service.getDBName(), itemtablebame, ""));
//	    				HashMap<String, Object> htfolderdata = new HashMap();
//	    				htfolderdata.put("TYPE", documentCategory);
//	     				
//	    				int roleId = incomingCorrespondence.getSendingEntity();
//	    				RoleAPI rapi = new RoleAPI(roleId);
//	    				String roleName = String.valueOf(rapi.getRole().getRoleName());
//	    				
//	    				if ((roleName != null) && (roleName.length() > 0)) {
//	    					if (documentCategory.equalsIgnoreCase("Outgoing")) {
//	    						htfolderdata.put("TARGET_NAME",incomingCorrespondence.getReceivingEntity() );
//	    						htfolderdata.put("TARGET", incomingCorrespondence.getReceivingEntity());
//	    						htfolderdata.put("SOURCE_NAME",roleName );
//	    						htfolderdata.put("SOURCE",roleId );
//	    					}  
//	    					Calendar cal = Calendar.getInstance();
//	    					SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
//	    					String gregorianDate = dateFormat.format(cal.getTime());
//	    					String hijriDate = MOMRAManager.convertDateToHijri(gregorianDate);
//	    					htfolderdata.put("CREATION_DATE", gregorianDate);
//	    					htfolderdata.put("CREATION_DATE_HIJRI", hijriDate);
//	    					
//	    					// Set the service type by default to "KHITAB"
//	    					htfolderdata.put("LABEL",incomingCorrespondence.getSubject());
//	    					htfolderdata.put("BODY",incomingCorrespondence.getBody());
//	    					htfolderdata.put("SERVICE_TYPE",incomingCorrespondence.getServiceType());
//	    				 	htfolderdata.put("PRIVACY",incomingCorrespondence.getPrivacy());
//	    					htfolderdata.put("Priority",incomingCorrespondence.getPriority());
//	    					htfolderdata.put("CLASSIFICATION",incomingCorrespondence.getClassification());
//	    					if(incomingCorrespondence.getNumberOfAttachment()==null)
//	    					{
//	    						htfolderdata.put("ATTACHMENT_DESCRIPTION","");
//	    						
//	    					}
//	    					else
//	    					{
//	    						htfolderdata.put("ATTACHMENT_DESCRIPTION",incomingCorrespondence.getNumberOfAttachment());
//	    						
//	    					}
//	    					if(incomingCorrespondence.getNote()==null)
//	    					{
//	    						htfolderdata.put("REMARK","");
//	    					}
//	    					else
//	    					{
//	    						htfolderdata.put("REMARK",incomingCorrespondence.getNote());
//	    					}
//	    					if(incomingCorrespondence.getIdentityNumber()==null)
//	    					{
//	    						htfolderdata.put("NATIONAL_ID","");
//	    					}
//	    					else
//	    					{
//	    						htfolderdata.put("NATIONAL_ID",incomingCorrespondence.getIdentityNumber());    
//	    						}
//	    					if(incomingCorrespondence.getPhoneNumber()==null)
//	    					{
//	    						htfolderdata.put("PHONE_NUMBER","");
//	    					}
//	    					else
//	    					{
//	    						htfolderdata.put("PHONE_NUMBER",incomingCorrespondence.getPhoneNumber());
//	    					}
//	    					htfolderdata.put("MAIN_SUBJECT",incomingCorrespondence.getMainSubject());
//	    					htfolderdata.put("SUB_SUBJECT",incomingCorrespondence.getSubSubject());
//	    					
//	    					String linkReferenceNumber =  incomingCorrespondence.getLinkedReferenceNumber();
//							HashMap<String, String> attCategories = new HashMap<String, String>();
//							ArrayList<String> mainMailAtts = new ArrayList<String>();
//							
//	    					if(incomingCorrespondence.getAttachments() != null &&  !incomingCorrespondence.getAttachments().isEmpty()){
//	    						for(int  i=0 ;  i<  incomingCorrespondence.getAttachments().size() ;i++){
//	    							es.rest.IncomingCorrespondence.Attachment attachment	  =  incomingCorrespondence.getAttachments().get(i);
//	    							String property = "java.io.tmpdir";
//	    							String tempDir = System.getProperty(property);
//	    							File dir = new File(tempDir);
//	    							
//	    							if (attachment.getFileName().substring(0, attachment.getFileName().lastIndexOf(".")).length() < 3 ) {
//	    								attachment.setFileName("doc_"+i+attachment.getFileName().substring(attachment.getFileName().lastIndexOf("."),attachment.getFileName().length()));
//	    							}
//	    							
//	    							String str=URLEncoder.encode( attachment.getFileName(), "utf-8") ; 
//	    							File filename = File.createTempFile(attachment.getFileName().substring(0, attachment.getFileName().lastIndexOf(".")),".pdf", dir);
//	    							FileOutputStream fos = new FileOutputStream(filename); //change path of image according to you
//	    							byte  byteArray[]  = org.apache.commons.codec.binary.Base64.decodeBase64(attachment.getContent());
//	    							fos.write(byteArray);
//	    							fos.flush();
//	    							fos.close();
//	    							ESDocParams esParams = new ESDocParams(filename);
//	    							esParams.setDocName(attachment.getFileName());
//	    							
//	    							if (StringUtils.isNotBlank(attachment.getIsInMainMail()) && attachment.getIsInMainMail().toLowerCase().equals("true")) {
//	    								mainMailAtts.add(esParams.getSourceuri());
//	    							}
//	    							String doctype = "";
//	    							
//	    							if (StringUtils.isNotBlank(attachment.getDocTypeId())) {
//	    								attCategories.put(esParams.getSourceuri(), attachment.getDocTypeId());
//	    								
//	    							 
//	    								doctype = SqlTool.selectOneString("CTS", "SELECT NAME_AR FROM CTS_ATT_DOCTYPE  where doctype_id =  "+attachment.getDocTypeId());
//	        							 if (StringUtils.isNotBlank(doctype)) {
//	     								
//	        								esParams.setDocName(doctype+"_"+attachment.getFileName());
//	        							}
//	    							}
//	     							lstuploadedfiles.add(esParams);
//	    							filename.deleteOnExit();
//	    						}
//	    					}
//	    					
//	    					
//	    					boolean acceptOriginal = false;
//	    					
//	    					if (StringUtils.isNotBlank( incomingCorrespondence.getAcceptOriginal()) && incomingCorrespondence.getAcceptOriginal().toLowerCase().equals("true")) {
//	    						acceptOriginal = true;
//	    					}
//	    					Correspondence c = new Correspondence(htfolderdata);
//	    					String transferid = c.createOutgoingDraftFromWebService(usercode, roleName,dest, htfolderdata,
//	    							(ESDocParams[]) lstuploadedfiles.toArray(new ESDocParams[lstuploadedfiles.size()]), "", "",linkReferenceNumber,acceptOriginal,attCategories,mainMailAtts,linkedFolderId,linkedTransferId,isLinkedFolderAccepted);
//	    					FolderTransfer foldTrans = new FolderTransfer().getFolderTransferFromDoc(c.getId());
//	    					String refNumber = foldTrans.getStringAttribute("REFERENCE_NUMBER", "");
//	 
//	    				jsonRet.put("reference_number",refNumber);
//
////	    				CTSConnectorActions.callAuditTrail(String.valueOf(c.getId()), transferid, "", "", "CREATECORRESPONDENCE",
////	    						"createcorrespondence");
//	    			}
//	    		
//	    		} catch (Exception e) {
//	    			e.printStackTrace();
//	    			jsonRet.put("Error", e.getMessage());
//	    			throw e;
//	    		}
//	    		//processJsonO(jsonRet);
//				return jsonRet;
//
//	    }
		
		
		

//		public static JSONObject createInterdocumentwithoutfile(IncomingCorrespondence correspondence,String usercode  ) throws Exception {
//	    	//	String token = getParamS("token", "");
//	    		String documentCategory ="Internal";
//	    		org.json.JSONObject jsonRet = null;
//	     		try {
//	    			jsonRet = new org.json.JSONObject();
//	    			 
//	    				
//	    				List<ESDocParams> lstuploadedfiles = new ArrayList();
//	    				Configuration conf = CTSConfig.getConfigurationForAuser(new HashtableParams(),
//	    						usercode);
//	    				String itemtablebame = conf.getNode(documentCategory).getAttributes().getString("DETAILS_TABLE", "OTHERS");
//	    				String folderView = conf.getNode(documentCategory).getAttributes().getString("folderView", "CSFOLDER");
//	    				if ((itemtablebame == null) || (itemtablebame.length() == 0)) {
//	    					itemtablebame = "OTHERS";
//	    				}
//	    				CTSCService service = (CTSCService) clsStaticData.getService("ctsc");
//	    				ESURI dest = URISolver.resolve(ESDB.toURI(service.getDBName(), itemtablebame, ""));
//	    				HashMap<String, Object> htfolderdata = new HashMap();
//	    				htfolderdata.put("TYPE", documentCategory);
//	     				
//	    				int roleId = correspondence.getReceivingEntity();
//	    				RoleAPI rapi = new RoleAPI(roleId);
//	    				String roleName = String.valueOf(rapi.getRole().getRoleName());
//	    				
//	    				int sendroleId = correspondence.getSendingEntity();
//	    				rapi = new RoleAPI(sendroleId);
//	    				String sendroleName = String.valueOf(rapi.getRole().getRoleName());
//	    				
//	    				
//	    				if ((roleName != null) && (roleName.length() > 0)) {
//	     						htfolderdata.put("TARGET_NAME", roleName);
//	    						htfolderdata.put("TARGET", roleId);
//	    						htfolderdata.put("SOURCE_NAME", sendroleName);
//	    						htfolderdata.put("SOURCE", sendroleId);
//	    					  
//	    					Calendar cal = Calendar.getInstance();
//	    					SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
//	    					String gregorianDate = dateFormat.format(cal.getTime());
//	    					String hijriDate = MOMRAManager.convertDateToHijri(gregorianDate);
//	    					htfolderdata.put("CREATION_DATE", gregorianDate);
//	    					htfolderdata.put("CREATION_DATE_HIJRI", hijriDate);
//	    					
//	    					// Set the service type by default to "KHITAB"
//	    					htfolderdata.put("LABEL",correspondence.getSubject());
//	    					htfolderdata.put("BODY",correspondence.getBody());
//	    					htfolderdata.put("SERVICE_TYPE",correspondence.getServiceType());
//	    					String version = correspondence.getVersionNumber();
//	    					String ex_ref= correspondence.getExternal_Reference_Number();
//	    					if( ex_ref != null && !ex_ref.trim().equalsIgnoreCase("") && version != null && !version.trim().equalsIgnoreCase("")){
//	    						ex_ref +="/"+version;
//	    					}
////	    					htfolderdata.put("EXTERNAL_REFERENCE",ex_ref);
////	    					htfolderdata.put("EXTERNAL_REF_DATE",incomingCorrespondence.getExternal_reference_date_greg());
////	    					htfolderdata.put("EXTERNAL_REF_DATE_HIJRI",incomingCorrespondence.getExternal_reference_date_hijri());
//	    					htfolderdata.put("PRIVACY",correspondence.getPrivacy());
//	    					htfolderdata.put("Priority",correspondence.getPriority());
//	    					htfolderdata.put("CLASSIFICATION",correspondence.getClassification());
//	    					if(correspondence.getNumberOfAttachment()==null)
//	    					{
//	    						htfolderdata.put("ATTACHMENT_DESCRIPTION","");
//	    						
//	    					}
//	    					else
//	    					{
//	    						htfolderdata.put("ATTACHMENT_DESCRIPTION",correspondence.getNumberOfAttachment());
//	    						
//	    					}
//	    					if(correspondence.getNote()==null)
//	    					{
//	    						htfolderdata.put("NOTE","");
//	    					}
//	    					else
//	    					{
//	    						htfolderdata.put("NOTE",correspondence.getNote());
//	    						htfolderdata.put("REMARK",correspondence.getNote());
//	    					}
//	    					if(correspondence.getIdentityNumber()==null)
//	    					{
//	    						htfolderdata.put("NATIONAL_ID","");
//	    					}
//	    					else
//	    					{
//	    						htfolderdata.put("NATIONAL_ID",correspondence.getIdentityNumber());    
//	    						}    				
//	    					
//	    					
//	    					if(correspondence.getPhoneNumber()==null)
//	    					{
//	    						htfolderdata.put("PHONE_NUMBER","");
//	    					}
//	    					else
//	    					{
//	    						htfolderdata.put("PHONE_NUMBER",correspondence.getPhoneNumber());
//	    					}
//	    					htfolderdata.put("MAIN_SUBJECT",correspondence.getMainSubject());
//	    					htfolderdata.put("SUB_SUBJECT",correspondence.getSubSubject());
//	    					
//	    					String linkReferenceNumber =  correspondence.getLinkedReferenceNumber();
//	    					
//							ArrayList<String> mainMailAtts = new ArrayList<String>();
//
//							
//	    					if(correspondence.getAttachments() != null &&  !correspondence.getAttachments().isEmpty()){
//	    						for(int  i=0 ;  i<  correspondence.getAttachments().size() ;i++){
//	    							es.rest.IncomingCorrespondence.Attachment attachment	  =  correspondence.getAttachments().get(i);
//	    							String property = "java.io.tmpdir";
//	    							String tempDir = System.getProperty(property);
//	    							File dir = new File(tempDir);
//	    							String str=URLEncoder.encode( attachment.getFileName(), "utf-8") ; 
//	    							File filename = File.createTempFile(attachment.getFileName().substring(0, attachment.getFileName().lastIndexOf(".")),".pdf", dir);
//	    							FileOutputStream fos = new FileOutputStream(filename); //change path of image according to you
//	    							byte  byteArray[]  = org.apache.commons.codec.binary.Base64.decodeBase64(attachment.getContent());
//	    							fos.write(byteArray);
//	    							fos.flush();
//	    							fos.close();
//	    							ESDocParams esParams = new ESDocParams(filename);
//	    							esParams.setDocName(attachment.getFileName());
//	    							lstuploadedfiles.add(esParams);
//	    							filename.deleteOnExit();
//	    							
//	    							if (StringUtils.isNotBlank(attachment.getIsInMainMail()) && attachment.getIsInMainMail().toLowerCase().equals("true")) {
//	    								mainMailAtts.add(esParams.getSourceuri());
//	    							}
//	    						}
//	    					}
//	    					
//	    					
//	    					
//	    					Correspondence c = new Correspondence(htfolderdata);
//	    					
//	    					String actionUser = usercode;
//	    					
//	    					if (StringUtils.isNotBlank(correspondence.getActionByUser())) {
//	    						actionUser = correspondence.getActionByUser();
//	    					}
//	    					
//	    					
//	    					boolean acceptOriginal = false;
//	    					
//	    					if (StringUtils.isNotBlank( correspondence.getAcceptOriginal()) && correspondence.getAcceptOriginal().toLowerCase().equals("true")) {
//	    						acceptOriginal = true;
//	    					}
//	    						
//	    					boolean isDraft = false;
//	    					
//	    					if (StringUtils.isNotBlank( correspondence.getIsDraft()) && correspondence.getIsDraft().toLowerCase().equals("true")) {
//	    						isDraft = true;
//	    					}
//	    					
//	    					String transferid = c.createInternalDraftFromWebService(actionUser,  sendroleName ,roleName,dest, htfolderdata,
//	    							(ESDocParams[]) lstuploadedfiles.toArray(new ESDocParams[lstuploadedfiles.size()]), "", "",linkReferenceNumber,acceptOriginal,mainMailAtts,isDraft);
//	    					FolderTransfer foldTrans = new FolderTransfer().getFolderTransferFromDoc(c.getId());
//	    					String refNumber = foldTrans.getStringAttribute("REFERENCE_NUMBER", "");
////	    				jsonRet.put("FolderId", String.valueOf(c.getId()));
////	    				jsonRet.put("TransferId", String.valueOf(transferid));
////	    				jsonRet.put("FolderView", folderView);
//	    					
//	    					if (StringUtils.isNotBlank(correspondence.getIsDraft()) && correspondence.getIsDraft().toLowerCase().equals("true") ) {
//	    						jsonRet.put("folder_id",foldTrans.getID());
//	    					}else {
//	    				jsonRet.put("reference_number",refNumber);
//	    					}
//
////	    				CTSConnectorActions.callAuditTrail(String.valueOf(c.getId()), transferid, "", "", "CREATECORRESPONDENCE",
////	    						"createcorrespondence");
//	    			}
//	    		
//	    		} catch (Exception e) {
//	    			e.printStackTrace();
//	    			jsonRet.put("Error", e.getMessage());
//	    			throw e;
//	    		}
//	    		//processJsonO(jsonRet);
//				return jsonRet;
//
//	    }
		 static  String GetFodlerID(String  referenceNumber )
	   	{

	   		DBUtil db = null;
	   		String FodlerID = "";
	   		ResultSet res = null;

	   		try {
	   			db = new DBUtil("CTS");
	   			try {
	   				res = db.execQuery("SELECT DKEY  ,REFERENCE_NUMBER   from CSFOLDER_AUTOCOMPLETE WHERE REFERENCE_NUMBER = '" + referenceNumber
	   						+ "' and TYPE = 'Outgoing' ");
	   			} catch (Exception e) {
	   				// TODO Auto-generated catch block
	   				e.printStackTrace();
	   			}
	   			String lastestDkey = "";
	   			while (res.next()) {
	   				FodlerID = res.getString("dkey");
	   			}

	   		} catch (SQLException e) {
	   			e.printStackTrace();
	   		} finally {
	   			DBUtil.closeRS(res);
	   			DBUtil.close(db);
	   		}
	   		return FodlerID;
	   	}  
	    
	    
//	    static String getIfDocumentExistjaddah_dammam_alahsaa(IncomingCorrespondence incomingCorrespondence)
//			    throws Exception
//		{
//			DBUtil db = null;
//			ResultSet rs = null;
//			String ExtRefNb = incomingCorrespondence.getExternal_Reference_Number();
//			Integer source = incomingCorrespondence.getSendingEntity();
//			String ExtRefDateHijri = incomingCorrespondence.getExternal_reference_date_hijri();
//			String linkReferenceNumber =  incomingCorrespondence.getLinkedReferenceNumber();
//
//			String count = "";
//			try {
//				
//				db = new DBUtil("CTS");
//				JSONArray metadataArray = new JSONArray();
//				String version = incomingCorrespondence.getVersionNumber();
//				String ex_ref= incomingCorrespondence.getExternal_Reference_Number();
//				if( ex_ref != null && !ex_ref.trim().equalsIgnoreCase("") && version != null && !version.trim().equalsIgnoreCase("")){
//					ExtRefNb= 	ex_ref +"/"+version;
//				}
//				String sqlQuery = "select count(1) cnt from csfolder c JOIN CTS_FOLDER_LINK  L  ON L.Folder_Id =c.Dkey"
//						+ " JOIN csfolder  f  ON L.Linked_Folder_Id =F.Dkey  where f.REFERENCE_NUMBER  is  not  null and    f.REFERENCE_NUMBER = '" + linkReferenceNumber + "' AND   f.TYPE = 'Outgoing' and   c.EXTERNAL_REFERENCE ='" + ExtRefNb
//						+ "' and c.SOURCE='" + source + "' and c.EXTERNAL_REF_DATE_HIJRI='" + ExtRefDateHijri + "'";
//				rs = db.execQuery(sqlQuery);
//				while (rs.next()) {
//					count = rs.getString("cnt");
//				}
//
//			} catch (Exception e) {
//				throw e;
//			} finally {
//				DBUtil.closeRS(rs);
//				DBUtil.close(db);
//			}
//
//			return count;
//		}
//	    
//	    static String getIfDocumentExist(IncomingCorrespondence incomingCorrespondence)
//			    throws Exception
//		{
//			DBUtil db = null;
//			ResultSet rs = null;
//			String ExtRefNb = incomingCorrespondence.getExternal_Reference_Number();
//			Integer source = incomingCorrespondence.getSendingEntity();
//			String ExtRefDateHijri = incomingCorrespondence.getExternal_reference_date_hijri();
//			String count = "";
//			try {
//				
//				db = new DBUtil("CTS");
//				JSONArray metadataArray = new JSONArray();
//				String version = incomingCorrespondence.getVersionNumber();
//				String ex_ref= incomingCorrespondence.getExternal_Reference_Number();
//				if( ex_ref != null && !ex_ref.trim().equalsIgnoreCase("") && version != null && !version.trim().equalsIgnoreCase("")){
//					ExtRefNb= 	ex_ref +"/"+version;
//				}
//				String sqlQuery = "select count(1) cnt from csfolder c where c.REFERENCE_NUMBER  is  not  null and  c.EXTERNAL_REFERENCE ='" + ExtRefNb
//						+ "' and c.SOURCE='" + source + "' and c.EXTERNAL_REF_DATE_HIJRI='" + ExtRefDateHijri + "'";
//				rs = db.execQuery(sqlQuery);
//				while (rs.next()) {
//					count = rs.getString("cnt");
//				}
//
//			} catch (Exception e) {
//				throw e;
//			} finally {
//				DBUtil.closeRS(rs);
//				DBUtil.close(db);
//			}
//
//			return count;
//		}
	    
	    
	    static  void writeToFile(String pFilename, StringBuffer  string)
		        throws IOException {

		    String property = "java.io.tmpdir";
		    String tempDir = System.getProperty(property);
		    File dir = new File(tempDir);
		    File filename = File.createTempFile(pFilename, ".tmp", dir);
		    FileWriter fileWriter = new FileWriter(filename.getName(), true);
		    System.out.println(filename.getAbsolutePath());
		    System.out.println(dir.getAbsolutePath());
	 	    System.out.println(filename.getName());
		    BufferedWriter bw = new BufferedWriter(fileWriter);
		    bw.write(string.toString());
		    bw.close();
		    filename.deleteOnExit();
		    
		}
	    
	    
	    
	    
//		public static JSONObject createdocumentwithoutfile(IncomingCorrespondence incomingCorrespondence,String usercode  ) throws Exception {
//	    	//	String token = getParamS("token", "");
//	    		String documentCategory ="Incoming";
//	    		org.json.JSONObject jsonRet = null;
//	     		try {
//	    			jsonRet = new org.json.JSONObject();
//	    			 
//	    				
//	    				List<ESDocParams> lstuploadedfiles = new ArrayList();
//	    				Configuration conf = CTSConfig.getConfigurationForAuser(new HashtableParams(),
//	    						usercode);
//	    				String itemtablebame = conf.getNode(documentCategory).getAttributes().getString("DETAILS_TABLE", "OTHERS");
//	    				String folderView = conf.getNode(documentCategory).getAttributes().getString("folderView", "CSFOLDER");
//	    				if ((itemtablebame == null) || (itemtablebame.length() == 0)) {
//	    					itemtablebame = "OTHERS";
//	    				}
//	    				CTSCService service = (CTSCService) clsStaticData.getService("ctsc");
//	    				ESURI dest = URISolver.resolve(ESDB.toURI(service.getDBName(), itemtablebame, ""));
//	    				HashMap<String, Object> htfolderdata = new HashMap();
//	    				htfolderdata.put("TYPE", documentCategory);
//	     				
//	    				int roleId = incomingCorrespondence.getReceivingEntity();
//	    				RoleAPI rapi = new RoleAPI(roleId);
//	    				String roleName = String.valueOf(rapi.getRole().getRoleName());
//	    				
//	    				if ((roleName != null) && (roleName.length() > 0)) {
//	    					if (documentCategory.equalsIgnoreCase("incoming")) {
//	    						htfolderdata.put("TARGET_NAME", roleName);
//	    						htfolderdata.put("TARGET", roleId);
//	    						htfolderdata.put("SOURCE_NAME", incomingCorrespondence.getSendingEntity());
//	    						htfolderdata.put("SOURCE", incomingCorrespondence.getSendingEntity());
//	    					}  
//	    					Calendar cal = Calendar.getInstance();
//	    					SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
//	    					String gregorianDate = dateFormat.format(cal.getTime());
//	    					String hijriDate = MOMRAManager.convertDateToHijri(gregorianDate);
//	    					htfolderdata.put("CREATION_DATE", gregorianDate);
//	    					htfolderdata.put("CREATION_DATE_HIJRI", hijriDate);
//	    					
//	    					// Set the service type by default to "KHITAB"
//	    					htfolderdata.put("LABEL",incomingCorrespondence.getSubject());
//	    					htfolderdata.put("BODY",incomingCorrespondence.getBody());
//	    					htfolderdata.put("SERVICE_TYPE",incomingCorrespondence.getServiceType());
//	    					String version = incomingCorrespondence.getVersionNumber();
//	    					String ex_ref= incomingCorrespondence.getExternal_Reference_Number();
//	    					if( ex_ref != null && !ex_ref.trim().equalsIgnoreCase("") && version != null && !version.trim().equalsIgnoreCase("")){
//	    						ex_ref +="/"+version;
//	    					}
//	    					htfolderdata.put("EXTERNAL_REFERENCE",ex_ref);
//	    					htfolderdata.put("EXTERNAL_REF_DATE",incomingCorrespondence.getExternal_reference_date_greg());
//	    					htfolderdata.put("EXTERNAL_REF_DATE_HIJRI",incomingCorrespondence.getExternal_reference_date_hijri());
//	    					htfolderdata.put("PRIVACY",incomingCorrespondence.getPrivacy());
//	    					htfolderdata.put("Priority",incomingCorrespondence.getPriority());
//	    					htfolderdata.put("CLASSIFICATION",incomingCorrespondence.getClassification());
//	    					if(incomingCorrespondence.getNumberOfAttachment()==null)
//	    					{
//	    						htfolderdata.put("ATTACHMENT_DESCRIPTION","");
//	    						
//	    					}
//	    					else
//	    					{
//	    						htfolderdata.put("ATTACHMENT_DESCRIPTION",incomingCorrespondence.getNumberOfAttachment());
//	    						
//	    					}
//	    					if(incomingCorrespondence.getNote()==null)
//	    					{
//	    						htfolderdata.put("REMARK","");
//	    					}
//	    					else
//	    					{
//	    						htfolderdata.put("REMARK",incomingCorrespondence.getNote());
//	    					}
//	    					
//	    				
//	    					if(incomingCorrespondence.getIdentityNumber()==null)
//	    					{
//	    						htfolderdata.put("NATIONAL_ID","");
//	    					}
//	    					else
//	    					{
//	    						htfolderdata.put("NATIONAL_ID",incomingCorrespondence.getIdentityNumber());    
//	    						}
//	    					
//	    					
//	    					if(incomingCorrespondence.getPhoneNumber()==null)
//	    					{
//	    						htfolderdata.put("PHONE_NUMBER","");
//	    					}
//	    					else
//	    					{
//	    						htfolderdata.put("PHONE_NUMBER",incomingCorrespondence.getPhoneNumber());
//	    					}
//	    					htfolderdata.put("MAIN_SUBJECT",incomingCorrespondence.getMainSubject());
//	    					htfolderdata.put("SUB_SUBJECT",incomingCorrespondence.getSubSubject());
//	    					
//	    					String linkReferenceNumber =  incomingCorrespondence.getLinkedReferenceNumber();
//							HashMap<String, String> attCategories = new HashMap<String, String>();
//							ArrayList<String> mainMailAtts = new ArrayList<String>();
//							
//	    					if(incomingCorrespondence.getAttachments() != null &&  !incomingCorrespondence.getAttachments().isEmpty()){
//	    						for(int  i=0 ;  i<  incomingCorrespondence.getAttachments().size() ;i++){
//	    							es.rest.IncomingCorrespondence.Attachment attachment	  =  incomingCorrespondence.getAttachments().get(i);
//	    							String property = "java.io.tmpdir";
//	    							String tempDir = System.getProperty(property);
//	    							File dir = new File(tempDir);
//	    							
//	    							if (attachment.getFileName().substring(0, attachment.getFileName().lastIndexOf(".")).length() < 3 ) {
//	    								attachment.setFileName("doc_"+i+attachment.getFileName().substring(attachment.getFileName().lastIndexOf("."),attachment.getFileName().length()));
//	    							}
//	    							
//	    							if (attachment.getFileName().substring(0, attachment.getFileName().lastIndexOf(".")).length() > 230 ) {
//	    								String ext = attachment.getFileName().substring(attachment.getFileName().lastIndexOf("."));
//										String fileName = attachment.getFileName().substring(0,attachment.getFileName().lastIndexOf("."));
//										
//										
//										attachment.setFileName(fileName.substring(0, 230)+ext);
//	    							}
//	    							
//	    							
//			 
//	    							String str=URLEncoder.encode( attachment.getFileName(), "utf-8") ; 
//	    							File filename = File.createTempFile(attachment.getFileName().substring(0, attachment.getFileName().lastIndexOf(".")),".pdf", dir);
//	    							FileOutputStream fos = new FileOutputStream(filename); //change path of image according to you
//	    							byte  byteArray[]  = org.apache.commons.codec.binary.Base64.decodeBase64(attachment.getContent());
//	    							fos.write(byteArray);
//	    							fos.flush();
//	    							fos.close();
//	    							ESDocParams esParams = new ESDocParams(filename);
//	    							esParams.setDocName(attachment.getFileName());
//	    							
//	    							if (StringUtils.isNotBlank(attachment.getIsInMainMail()) && attachment.getIsInMainMail().toLowerCase().equals("true")) {
//	    								mainMailAtts.add(esParams.getSourceuri());
//	    							}
//	    							String doctype = "";
//	    							
//	    							if (StringUtils.isNotBlank(attachment.getDocTypeId())) {
//	    								attCategories.put(esParams.getSourceuri(), attachment.getDocTypeId());
//	    								
//	    							 
//	    								doctype = SqlTool.selectOneString("CTS", "SELECT NAME_AR FROM CTS_ATT_DOCTYPE  where doctype_id =  "+attachment.getDocTypeId());
//	        							 if (StringUtils.isNotBlank(doctype) && !attachment.getFileName().contains(doctype+"_") ) {
//	     								
//	        								esParams.setDocName(doctype+"_"+attachment.getFileName());
//	        							}
//
//	        							 
//	        							
//	        							 
//	    							}
//	    							
//	    							
//	        						
//									ArrayList<String> linkedAmanatUsers = new ArrayList<String>();
//									linkedAmanatUsers.add("amjeddah");
//									linkedAmanatUsers.add("amalriyadh");
//									linkedAmanatUsers.add("amaseer");
//									linkedAmanatUsers.add("amalhasa");
//									linkedAmanatUsers.add("amdammam");
//									linkedAmanatUsers.add("ammaka");
//
// 									if (linkedAmanatUsers.contains(usercode) && ! esParams.getDocName().contains(clsStaticData.transKeyWord(usercode, "AR") + "_")  ) {
//										esParams.setDocName(
//												clsStaticData.transKeyWord(usercode, "AR") + "_" + esParams.getDocName());
//									}
//						
//									String ext = esParams.getDocName().substring(esParams.getDocName().lastIndexOf("."));
//									String fileName = esParams.getDocName().substring(0,esParams.getDocName().lastIndexOf("."));
// 									if (fileName.length() > 230) {
//										
//										esParams.setDocName(fileName.substring(0, 230)+ext);
//									}
// 									
//	     							lstuploadedfiles.add(esParams);
//	    							filename.deleteOnExit();
//	    						}
//	    					}
//	    					
//	    					
//	    					boolean acceptOriginal = false;
//	    					
//	    					if (StringUtils.isNotBlank( incomingCorrespondence.getAcceptOriginal()) && incomingCorrespondence.getAcceptOriginal().toLowerCase().equals("true")) {
//	    						acceptOriginal = true;
//	    					}
//	    					
//	    					
//	    					boolean isDraft =  false;
//	    					
//	    					if (StringUtils.isNotBlank( incomingCorrespondence.getIsDraft()) && incomingCorrespondence.getIsDraft().toLowerCase().equals("true")) {
//	    						isDraft = true;
//	    					}
//	    					
//	    					Correspondence c = new Correspondence(htfolderdata);
//	    					String actionUser = usercode;
//	    					
//	    					if (StringUtils.isNotBlank(incomingCorrespondence.getActionByUser())) {
//	    						actionUser = incomingCorrespondence.getActionByUser();
//	    					}
//	    					String transferid = c.createDraftFromWebService(actionUser, roleName,dest, htfolderdata,
//	    							(ESDocParams[]) lstuploadedfiles.toArray(new ESDocParams[lstuploadedfiles.size()]), "", "",linkReferenceNumber,acceptOriginal,attCategories,mainMailAtts,isDraft);
//	    					FolderTransfer foldTrans = new FolderTransfer().getFolderTransferFromDoc(c.getId());
//	    					String refNumber = foldTrans.getStringAttribute("REFERENCE_NUMBER", "");
////	    				jsonRet.put("FolderId", String.valueOf(c.getId()));
////	    				jsonRet.put("TransferId", String.valueOf(transferid));
////	    				jsonRet.put("FolderView", folderView);
//	    					
//	    					if (StringUtils.isNotBlank(incomingCorrespondence.getIsDraft()) && incomingCorrespondence.getIsDraft().toLowerCase().equals("true") ) {
//	    						jsonRet.put("folder_id",foldTrans.getID());
//	    					}else {
//	    						jsonRet.put("reference_number",refNumber);
//	    					}
//	    				
//
////	    				CTSConnectorActions.callAuditTrail(String.valueOf(c.getId()), transferid, "", "", "CREATECORRESPONDENCE",
////	    						"createcorrespondence");
//	    			}
//	    		
//	    		} catch (Exception e) {
//	    			e.printStackTrace();
//	    			jsonRet.put("Error", e.getMessage());
//	    			throw e;
//	    		}
//	    		//processJsonO(jsonRet);
//				return jsonRet;
//
//	    }
		
		
		static String validateAttachments (List<es.rest.IncomingCorrespondence.Attachment> attachments) throws Exception {
			

			DBUtil db = null;
			ResultSet rs = null;
			String valid = "true";
			
	 		try {
	 			if (attachments!= null) {
	 				db = new DBUtil("CTS");
	 				
	 				ArrayList<Integer> docTypes = new ArrayList<Integer>();
	 				String sqlQuery = "SELECT DOCTYPE_ID FROM CTS_ATT_DOCTYPE ";  
	 				rs = db.execQuery(sqlQuery);
	 				
	 				
	 				String fileFormatList = CoreService.getInstance().getParamValue("FileFormatList").toLowerCase();
	 				
	 				while (rs.next()) {
	 					docTypes.add(rs.getInt("DOCTYPE_ID"));
	 				}
	 				
	 		    	for (es.rest.IncomingCorrespondence.Attachment attachment : attachments) {
	 		    		
	 		    		String fileExt = attachment.getFileName().substring(attachment.getFileName().lastIndexOf(".")+1,attachment.getFileName().length()).toLowerCase();
	 					String fileExtComp = "<extension>"+fileExt+"</extension>";
	 		    		
	 		    		
	 		    		if (attachment.getDocTypeId() != null && !docTypes.contains(Integer.parseInt(attachment.getDocTypeId()) )) {
	 						 valid = "Invalid_Att_Doctype_"+attachment.getDocTypeId() ;
	 						continue;
	 					}else if (!fileFormatList.contains(fileExtComp)) {
	 						 valid = "Invalid_Att_Ext_"+attachment.getFileName() ;
	 						 continue;
	 					}
	 		    		
	 				}
	 			}

		    	


			} catch (Exception e) {
				valid = "false";
				throw e;
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(db);
			}

		 
	    	

			return valid;
		}
		
		
	    
	     
		static boolean validatePhoneNumber(String phoneNumber) {
			boolean valid = false;
			
			
		      Pattern pattern = Pattern.compile("\\d{10}");
		      Matcher matcher = pattern.matcher(phoneNumber);
		      
		      if (matcher.matches()) {
		    	  valid = true;
		      }
			return valid;
		}

//		static boolean validateLinkedReferenceNumber(IncomingCorrespondence incomingCorrespondence) throws Exception {
//
//			DBUtil db = null;
//			ResultSet rs = null;
//			boolean valid = false;
//
//			try {
//				if (StringUtils.isNotBlank(incomingCorrespondence.getLinkedReferenceNumber())) {
//					db = new DBUtil("CTS");
//
//					String sqlQuery = "select 1 from IOMS_MOMRA.CSFOLDER F"
//							+ "  inner join IOMS_MOMRA.CTS_TRANSFER t on T.FOLDER_ID = F.DKEY\r\n "   
//						 
//							+ " where  ((SOURCE = "+incomingCorrespondence.getSendingEntity()+" AND TYPE = 'Incoming') "
//									+ " OR ( (TARGET = "+incomingCorrespondence.getSendingEntity()+" or T.TRANSFER_TO_DEPT_ID =  "+incomingCorrespondence.getSendingEntity()+ " ) "
//									+ "AND TYPE = 'Outgoing')) and  REFERENCE_NUMBER  =  '" + incomingCorrespondence.getLinkedReferenceNumber()+"'";
//					rs = db.execQuery(sqlQuery);
//
//					if (rs.next()) {
//						valid = true;
//					}
//
//				}
//
//			} catch (Exception e) {
//				valid = false;
//				throw e;
//			} finally {
//				DBUtil.closeRS(rs);
//				DBUtil.close(db);
//			}
//
//			return valid;
//		}

		static boolean validateExternalEntity(int sendingEntity) throws Exception {

			DBUtil db = null;
			ResultSet rs = null;
			boolean valid = false;

			try {
				if (sendingEntity > 0) {
					db = new DBUtil("CTS");

					String sqlQuery = "select 1 from IOMS_MOMRA.CTS_EXT_ORGANIZATION ext where EXT.DKEY =  " + sendingEntity
							+ "  and EXT.IS_INTERNAL = 0";
					rs = db.execQuery(sqlQuery);

					if (rs.next()) {
						valid = true;
					}

				}

			} catch (Exception e) {
				valid = false;
				throw e;
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(db);
			}

			return valid;
		}

		static boolean validateInternalEntity(int receivingEntity) throws Exception {

			DBUtil db = null;
			ResultSet rs = null;
			boolean valid = false;

			try {
				if (receivingEntity > 0) {
					db = new DBUtil("CTS");

					String sqlQuery = "select 1 from IOMS_MOMRA.CTS_ROLE_ORG_LAN org where ORG.ROLE_ID = " + receivingEntity
							+ " and ORG.IS_DISABLE ='false'";
					rs = db.execQuery(sqlQuery);

					if (rs.next()) {
						valid = true;
					}

				}

			} catch (Exception e) {
				valid = false;
				throw e;
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(db);
			}

			return valid;
		}

		
		
		static boolean validateUserDepartment(int receivingEntity, int userId) throws Exception {

	 
			boolean valid = false;

			try {

				UserAPI u = new UserAPI(userId);
				Vector<RoleAPI> userRoles = u.getRoles();

				for (RoleAPI roleAPI : userRoles) {
					if (roleAPI.getRole().getRoleID() == receivingEntity) {
						valid = true;
					}

				}

			} catch (Exception e) {
				valid = false;
				throw e;
			}  

			return valid;
		}
		
		static boolean validateInternalSendingRules(int sendingEntity, int receivingEntity) throws Exception {

			DBUtil db = null;
			ResultSet rs = null;
			boolean valid = false;

			try {
				if (receivingEntity > 0) {
					db = new DBUtil("CTS");

					String sqlQuery = "SELECT 1 FROM IOMS_MOMRA.CTS_SEND_RULES R WHERE R.SEND_DEPART_ID = " + sendingEntity
							+ " AND R.REC_DEPART_ID = " + receivingEntity;
					rs = db.execQuery(sqlQuery);

					if (rs.next()) {
						valid = true;
					}

				}

			} catch (Exception e) {
				valid = false;
				throw e;
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(db);
			}

			return valid;
		}
	
		

		static void cmd_upload(String usercode, String dkey, String fileName, File f) {
			ESDocParams esParams = new ESDocParams(f);
			Attachment attach;
			try {
				attach = new Attachment();
				attach.addFile(usercode, "2S", fileName, dkey, esParams, "C", Boolean.valueOf(false));
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		public static void callAuditTrail(String documentId, String transferId, String token, String comments,
				String action, String methodName) throws Exception {
			String sCmd = "";
			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			if (methodName.startsWith("cmd_")) {
				sCmd = methodName.substring(4);
			} else {
				sCmd = methodName;
			}
			String sCmdLower = sCmd.toLowerCase();
			if (checkIfOperationExists(sCmdLower)) {
				String operationName = EnumCTSAuditOperations.valueOf(sCmdLower).getOperation().toString();
				CTSAuditOperations auditOperationObj = (CTSAuditOperations) ctscService.getOperationsHmList()
						.get(operationName);

				String operationId = auditOperationObj.getStringAttribute("DKEY", "0");

				String userCode = CurrentESSession.getUserCode();

				Calendar cal = Calendar.getInstance();
				SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:MM:ss");
				String gregorianOperationTime = dateFormat.format(cal.getTime());
				String hijriOperationTime = CTSUtilities.convertDateToHijri(gregorianOperationTime);

				InetAddress ip = InetAddress.getLocalHost();
				String ipAddress = ip.getHostAddress();

				String machineName = InetAddress.getLocalHost().getHostName();

				NetworkInterface network = NetworkInterface.getByInetAddress(ip);
				byte[] mac = network.getHardwareAddress();
				StringBuilder sb = new StringBuilder();
				if (mac != null)
					for (int i = 0; i < mac.length; i++) {
						sb.append(String.format("%02X%s",
								new Object[] { Byte.valueOf(mac[i]), i < mac.length - 1 ? "-" : "" }));
					}
				String macAddress = sb.toString();
				try {
					Audit audit = new Audit(operationId, userCode, gregorianOperationTime, ipAddress, documentId,
							transferId, machineName, macAddress, token, comments, action, hijriOperationTime);
					CTSUtilities.auditTrail(audit);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}

		public static boolean checkIfOperationExists(String str) {
			for (EnumCTSAuditOperations me : EnumCTSAuditOperations.values()) {
				if (me.name().equalsIgnoreCase(str))
					return true;
			}
			return false;
		}
		
		
		static void saveFile(InputStream file, String name) {
			try {
				/* Change directory path */
				java.nio.file.Path path = FileSystems.getDefault().getPath(name);
				/* Save InputStream as file */
				Files.copy(file, path);
			} catch (IOException ie) {
				ie.printStackTrace();
			}
		}



		 static boolean validateCorrespondenceType(String type) {
			ArrayList<String> validValues = new ArrayList<String>();
			validValues.add("1");
			validValues.add("2");
			validValues.add("3");
 
			
			if (validValues.contains(type)) {
				return true;
			}

			
			
			return false;
		}



		public static boolean validateYear(String year) {
			try {
				int y = Integer.parseInt(year);
				
				if (y<1300 || y > 1900) {
					return false;
				}
			}catch (Exception e) {
				return false;
			}
			return true;
		}
		
		
	static boolean validateReferenceNumber(String refNo) {
		try {
				Long.parseLong(refNo.replaceAll("/", ""));
			return true;
		} catch (Exception e) {
			return false;
		}
	}
		
}
