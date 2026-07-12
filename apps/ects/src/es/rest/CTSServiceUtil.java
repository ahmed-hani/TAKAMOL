package es.rest;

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
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;


import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;


import ects.cls.bo.correspondence.CorrespondenceBO;
import ects.cls.bo.transfer.impl.TransferBOImpl;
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
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.CTSAuditOperations;
import es.cls.ctsc.objects.CTSConfig;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.UserAPI;
import es.cls.ctsc.objects.config.Configuration;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.doc.ESDocParams;
import es.cls.services.CTSCService;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.rest.IncomingCorrespondence.Person;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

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
			
			System.out.println("\n\n usercode -- : "+usercode);

		} catch (Exception e) {
			e.printStackTrace();
			object.put("isSuccess", "false");
			object.put("errorDescription", "Invalid Token.Please generate a new token");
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
    
	
	
	  public static int getbranchUser(String userName)
			    throws Exception
		{
		  DBUtil dbUtil = null;
			ResultSet rs = null;
			PreparedStatement preparedStatement = null;

			int branch =0 ;
			try {				
				dbUtil = new DBUtil();
				String strSQL = "SELECT  BRANCH_ID From CSUSER WHERE   USERCODE = ?";
				
				
				preparedStatement = dbUtil.getConnection().prepareStatement(strSQL);
				preparedStatement.setString(1, userName);
				
				rs = preparedStatement.executeQuery();

				//rs = dbUtil.execQuery(strSQL);
				while (rs.next()) {
					branch = rs.getInt("BRANCH_ID");
				}


			} catch (Exception e) {
				e.printStackTrace();
			} finally {
	 			DBUtil.closePrepareStatement(preparedStatement);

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
			PreparedStatement preparedStatement = null;

			int dkey =0 ;

			try {				
				dbUtil = new DBUtil();
				String strSQL = "SELECT  dkey  From PORTAL_MOMRA.Csuser WHERE     (  USERCODE = ?  or  Employee_ID = ?  ) and  BRANCH_ID = ?";
			//	rs = dbUtil.execQuery(strSQL);
				
				

				preparedStatement = dbUtil.getConnection().prepareStatement(strSQL);
					preparedStatement.setString(1, usercode);
					preparedStatement.setString(2, usernumber);
					preparedStatement.setInt(3, branch);
					
					rs = preparedStatement.executeQuery();

				//	rs = preparedStatement.executeQuery();

				while (rs.next()) {
					dkey = rs.getInt("dkey");
				}


			} catch (Exception e) {
				e.printStackTrace();
			} finally {
	 			DBUtil.closePrepareStatement(preparedStatement);
				DBUtil.closeRS(rs);
				DBUtil.close(dbUtil);
			}

			return dkey;
		}
	  
	  
		public static JSONObject createOutgoingDocumentwithoutfile(IncomingCorrespondence incomingCorrespondence,String usercode, String linkedFolderId, String linkedTransferId, boolean isLinkedFolderAccepted  ) throws Exception {
	    	//	String token = getParamS("token", "");
			
			//MBA
	    		String documentCategory ="Outgoing";
	    		org.json.JSONObject jsonRet = null;
	     		try {
	    			jsonRet = new org.json.JSONObject();
	    			CorrespondenceBO correspondenceManager = new CorrespondenceBO();
	    				List<ESDocParams> lstuploadedfiles = new ArrayList();
	    				Map<String, String> htfolderdata = new HashMap();
	    				htfolderdata.put("TYPE", documentCategory);
	    				htfolderdata.put("STATUS", "Created");
	    				int roleId = incomingCorrespondence.getSendingEntity();
	    				RoleAPI rapi = new RoleAPI(roleId);
	    				String roleName = String.valueOf(rapi.getRole().getRoleName());
	    				
	    				if ((roleName != null) && (roleName.length() > 0)) {
	    					if (documentCategory.equalsIgnoreCase("Outgoing")) {
	    						htfolderdata.put("TARGET_NAME",incomingCorrespondence.getReceivingEntity()+"" );
	    						htfolderdata.put("TARGET", incomingCorrespondence.getReceivingEntity()+"");
	    						htfolderdata.put("SOURCE_NAME",roleName );
	    						htfolderdata.put("SOURCE",roleId+"" );
	    					}  
	    					Calendar cal = Calendar.getInstance();
	    					SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
	    					String gregorianDate = dateFormat.format(cal.getTime());
	    					String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
	    					htfolderdata.put("CREATION_DATE", gregorianDate);
	    					htfolderdata.put("CREATION_DATE_HIJRI", hijriDate);
	    					
	    					// Set the service type by default to "KHITAB"
	    					htfolderdata.put("LABEL",incomingCorrespondence.getSubject());
	    					htfolderdata.put("BODY",incomingCorrespondence.getBody());
	    					htfolderdata.put("SERVICE_TYPE",incomingCorrespondence.getServiceType()+"");
	    				 	htfolderdata.put("PRIVACY",incomingCorrespondence.getPrivacy()+"");
	    					htfolderdata.put("Priority",incomingCorrespondence.getPriority()+"");
	    					htfolderdata.put("CLASSIFICATION",incomingCorrespondence.getClassification()+"");
	    					if(incomingCorrespondence.getNumberOfAttachment()==null)
	    					{
	    						htfolderdata.put("ATTACHMENT_DESCRIPTION","");
	    					}
	    					else
	    					{
	    						htfolderdata.put("ATTACHMENT_DESCRIPTION",incomingCorrespondence.getNumberOfAttachment());
	    					}
	    					if(incomingCorrespondence.getNote()==null)
	    					{
	    						htfolderdata.put("REMARK","");
	    					}
	    					else
	    					{
	    						htfolderdata.put("REMARK",incomingCorrespondence.getNote());
	    					}
	    					if(incomingCorrespondence.getIdentityNumber()==null)
	    					{
	    						htfolderdata.put("NATIONAL_ID","");
	    					}
	    					else
	    					{
	    						htfolderdata.put("NATIONAL_ID",incomingCorrespondence.getIdentityNumber());    
    						}
	    					if(incomingCorrespondence.getPhoneNumber()==null)
	    					{
	    						htfolderdata.put("PHONE_NUMBER","");
	    					}
	    					else
	    					{
	    						htfolderdata.put("PHONE_NUMBER",incomingCorrespondence.getPhoneNumber());
	    					}
	    					if(incomingCorrespondence.getCCExternal() != null && !incomingCorrespondence.getCCExternal().isEmpty())
	    					{
	    						htfolderdata.put("CCExternal", incomingCorrespondence.getCCExternal() );
	    					}
	    					if(incomingCorrespondence.getCCInternal() != null && !incomingCorrespondence.getCCInternal().isEmpty())
	    					{
	    						htfolderdata.put("CCInternal", incomingCorrespondence.getCCInternal());
	    					}
	    					htfolderdata.put("MAIN_SUBJECT",incomingCorrespondence.getMainSubject()+"");
	    					htfolderdata.put("SUB_SUBJECT",incomingCorrespondence.getSubSubject()+"");
	    					
	    					String linkReferenceNumber =  incomingCorrespondence.getLinkedReferenceNumber();
							HashMap<String, String> attCategories = new HashMap<String, String>();
							ArrayList<String> mainMailAtts = new ArrayList<String>();
							
	    					if(incomingCorrespondence.getAttachments() != null &&  !incomingCorrespondence.getAttachments().isEmpty()){
	    						for(int  i=0 ;  i<  incomingCorrespondence.getAttachments().size() ;i++){
	    							es.rest.IncomingCorrespondence.Attachment attachment	  =  incomingCorrespondence.getAttachments().get(i);
	    							String property = "java.io.tmpdir";
	    							String tempDir = System.getProperty(property);
	    							File dir = new File(tempDir);
	    							
	    							if (attachment.getFileName().substring(0, attachment.getFileName().lastIndexOf(".")).length() < 3 ) {
	    								attachment.setFileName("doc_"+i+attachment.getFileName().substring(attachment.getFileName().lastIndexOf("."),attachment.getFileName().length()));
	    							}
	    							
	    							String str=URLEncoder.encode( attachment.getFileName(), "utf-8") ; 
	    							File filename = File.createTempFile(attachment.getFileName().substring(0, attachment.getFileName().lastIndexOf(".")),".pdf", dir);
	    							FileOutputStream fos = new FileOutputStream(filename); //change path of image according to you
	    							byte  byteArray[]  = decodeImage(attachment.getContent());
	    							fos.write(byteArray);
	    							fos.flush();
	    							fos.close();
	    							ESDocParams esParams = new ESDocParams(filename);
	    							esParams.setDocName(attachment.getFileName());
	    							
	    							if (StringUtils.isNotBlank(attachment.getIsInMainMail()) && attachment.getIsInMainMail().toLowerCase().equals("true")) {
	    								mainMailAtts.add(esParams.getSourceuri());
	    							}
	    							String doctype = "";
	     							lstuploadedfiles.add(esParams);
	    							filename.deleteOnExit();
	    						}
	    					}
	    					
	    					
	    					JSONArray personarray = new JSONArray();
	    					if(incomingCorrespondence.getPersons() !=null)
	    					{
	    						for(int i=0 ; i< incomingCorrespondence.getPersons().size();i++)
	    						{
	    							Person pers = incomingCorrespondence.getPersons().get(i);
	    							JSONObject personObj = new JSONObject();
	    							personObj.put("ID", pers.getCitizenId());
	    							personObj.put("NAME", pers.getCitizenName());
	    							personObj.put("NUMBER", pers.getCitizenNumber());
	    							personarray.put(personObj);
	    						}
	    					}
	    					
	    					
	    					
	    					
	    					
	    					boolean acceptOriginal = false;
	    					
	    					if (StringUtils.isNotBlank( incomingCorrespondence.getAcceptOriginal()) && incomingCorrespondence.getAcceptOriginal().toLowerCase().equals("true")) {
	    						acceptOriginal = true;
	    					}
//	    					Correspondence c = new Correspondence(htfolderdata);
	    					JSONObject documentMetadata = correspondenceManager.createOutgoingCorrespondenceFromWS(htfolderdata,(ESDocParams[]) lstuploadedfiles.toArray(new ESDocParams[lstuploadedfiles.size()]) , roleId,personarray);
	    					
	    					
	    					if (StringUtils.isNotBlank(incomingCorrespondence.getIsDraft()) && incomingCorrespondence.getIsDraft().toLowerCase().equals("true") ) {
	    						jsonRet.put("folder_id",documentMetadata.getString("documentId"));
	    					}else {
	    				jsonRet.put("reference_number",documentMetadata.get("REFERENCE_NUMBER"));
	    				jsonRet.put("HIJRI_DATE",documentMetadata.get("HIJRI_DATE"));
						jsonRet.put("YEAR",documentMetadata.get("YEAR"));
	    					}

//	    				CTSConnectorActions.callAuditTrail(String.valueOf(c.getId()), transferid, "", "", "CREATECORRESPONDENCE",
//	    						"createcorrespondence");
	    			}
	    		
	    		} catch (Exception e) {
	    			e.printStackTrace();
	    			jsonRet.put("Error", e.getMessage());
	    			throw e;
	    		}
	    		//processJsonO(jsonRet);
				return jsonRet;

	    }
		
		private static byte[] decodeImage(String content) {
			// TODO Auto-generated method stub
			return null;
		}



		public static JSONObject AttachDocumentOnDraft(IncomingCorrespondence incomingCorrespondence,String usercode ) throws Exception {
			
			//MBA
	    		org.json.JSONObject jsonRet = null;
	     		try {
	    			jsonRet = new org.json.JSONObject();
	    			CorrespondenceBO correspondenceManager = new CorrespondenceBO();
	    				List<ESDocParams> lstuploadedfiles = new ArrayList();
	    				if(incomingCorrespondence.getAttachments() != null &&  !incomingCorrespondence.getAttachments().isEmpty())
	    				{
    						for(int  i=0 ;  i<  incomingCorrespondence.getAttachments().size() ;i++){
    							es.rest.IncomingCorrespondence.Attachment attachment	  =  incomingCorrespondence.getAttachments().get(i);
    							String property = "java.io.tmpdir";
    							String tempDir = System.getProperty(property);
    							File dir = new File(tempDir);
    							
    							if (attachment.getFileName().substring(0, attachment.getFileName().lastIndexOf(".")).length() < 3 ) {
    								attachment.setFileName("doc_"+i+attachment.getFileName().substring(attachment.getFileName().lastIndexOf("."),attachment.getFileName().length()));
    							}
    							
    							String str=URLEncoder.encode( attachment.getFileName(), "utf-8") ; 
    							File filename = File.createTempFile(attachment.getFileName().substring(0, attachment.getFileName().lastIndexOf(".")),".pdf", dir);
    							FileOutputStream fos = new FileOutputStream(filename); //change path of image according to you
    							byte  byteArray[]  = decodeImageByte(attachment.getContent());
    							fos.write(byteArray);
    							fos.flush();
    							fos.close();
    							ESDocParams esParams = new ESDocParams(filename);
    							esParams.setDocName(attachment.getFileName());
    							String doctype = "";
     							lstuploadedfiles.add(esParams);
    							filename.deleteOnExit();
    						}
    					}	    					
	    					
	    					
	    					String result = attachTransfer((ESDocParams[]) lstuploadedfiles.toArray(new ESDocParams[lstuploadedfiles.size()]),incomingCorrespondence.getReferenceNumber(),usercode,jsonRet);
	    					
	    		
	    		} catch (Exception e) {
	    			e.printStackTrace();
	    			jsonRet.put("Error", e.getMessage());
	    			throw e;
	    		}
	    		//processJsonO(jsonRet);
				return jsonRet;
	    }



public static String attachTransfer(ESDocParams[] lstuploadedfiles ,String referenceNumber,String userCode,JSONObject jret) throws Exception
{
	
	    DBUtil db = null;
		String documentId = "";
		String transferId = "";
		String type = "";
		String target = "";
		String ccinternal="";
		String ccexternal="";
		String source    ="";
		ResultSet res = null;
		JSONObject mainObj = new JSONObject();
		JSONObject tranObj = new JSONObject();
		PreparedStatement preparedStatement = null;
		String result = "";
		
		try
		{
			db = new DBUtil("CTS");
			String sqlQuery= "SELECT cf.dkey as FOLDERID ,cf.type TYPE , ct.dkey as TRANSFERID , cf.target as TARGET , cf.ccexternal CCEXTERNAL , cf.ccinternal CCINTERNAL,cf.source SOURCE FROM CSFOLDER CF , CTS_TRANSFER CT WHERE CF.DKEY = CT.FOLDER_ID AND  CF.REFERENCE_NUMBER LIKE ? AND CF.CREATED_BY = ? AND CT.TRANSFER_STATUS = 'Created' AND CT.PARENT_TRANSFER IS NULL ";
			preparedStatement = db.getConnection().prepareStatement(sqlQuery);
			preparedStatement.setString(1, referenceNumber);
			preparedStatement.setString(2, userCode);
			
			res = preparedStatement.executeQuery();
			while (res.next())
			{
				documentId  = res.getString("FOLDERID");
				transferId  = res.getString("TRANSFERID");
				ccinternal  = res.getString("CCINTERNAL");
				ccexternal  = res.getString("CCEXTERNAL");
				target      = res.getString("TARGET");
				type        = res.getString("TYPE");
				source      = res.getString("SOURCE");
			}
			if(documentId == null || documentId.isEmpty())
			{
				jret.put("ERROR", "555");
				return result;
				
			}
			
			 for (ESDocParams esdocparam : lstuploadedfiles) 
			 {
			      Attachment obj = new Attachment();
			      obj.setAttribute("FOLDER_ID", String.valueOf(documentId));
			      obj.setAttribute("ATTACH_NAME", esdocparam.getDocName());
			      obj.setAttribute("ATTACH_TYPE", "C");
			      obj.setAttribute("ATTACH_OWNER",CurrentESSession.getUserCode());
			      obj.setAttribute("TRANSFER_ID", transferId);
			      obj.setAttribute("PERSON", CurrentESSession.getUserCode());
			      obj.setAttribute("TAG","1S");
			      obj.save();
			      obj.attach(esdocparam);
			      try
			      {
			        File f = new File(esdocparam.getSourceuri());
			        f.delete();
			      }
			      catch (Exception e)
			      {
			        throw new Exception();
			      }
			 }
			 
			 mainObj = new JSONObject();
			 tranObj = new JSONObject();
			mainObj.put("token", CurrentESSession.getUserCode());
			mainObj.put("document", documentId);
			mainObj.put("parentTransfer", transferId);
			mainObj.put("CConly", "false");
			mainObj.put("FromDep", source);
			mainObj.put("menuMode", "Inbox");
			JSONArray arr = new JSONArray();
			tranObj.put("CCed", "false");
			tranObj.put("PublicComment", "");
			tranObj.put("Comments", "");
			tranObj.put("Purpose", 1);
			tranObj.put("Priority",1);
			tranObj.put("RecipientIsContact", "false");
			tranObj.put("RecipientIsGroup", "");
			tranObj.put("RecipientGctId", target);
			tranObj.put("genericId", target);
			tranObj.put("isExternal", "Outgoing".equals(type)?"true":"false");
			tranObj.put("menuMode", "Inbox");
			tranObj.put("isFollowUp", "false");
			arr.put(tranObj);
				if(ccexternal!= null)
				{
					String [] CCExternal = ccexternal.split(",");
					for(int i = 0 ; i < CCExternal.length;i++)
					{
						tranObj = new JSONObject();
						tranObj.put("CCed", "true");
						tranObj.put("PublicComment", "");
						tranObj.put("Comments", "");
						tranObj.put("Purpose", 1);
						tranObj.put("Priority",1);
						tranObj.put("RecipientIsContact", "false");
						tranObj.put("RecipientIsGroup", "");
						tranObj.put("RecipientGctId", CCExternal[i]);
						tranObj.put("genericId", CCExternal[i]);
						tranObj.put("menuMode", "Inbox");
						tranObj.put("isFollowUp", "false");
						tranObj.put("isExternal", "true");
						arr.put(tranObj);
					}
					
				}
				if(ccinternal!= null)
				{
					String [] CCInternal = ccinternal.split(",");
					for(int i = 0 ; i < CCInternal.length;i++)
					{
						tranObj = new JSONObject();
						tranObj.put("CCed", "true");
						tranObj.put("PublicComment", "");
						tranObj.put("Comments", "");
						tranObj.put("Purpose", 1);
						tranObj.put("Priority",1);
						tranObj.put("RecipientIsContact", "false");
						tranObj.put("RecipientIsGroup", "");
						tranObj.put("RecipientGctId", CCInternal[i]);
						tranObj.put("genericId", CCInternal[i]);
						tranObj.put("menuMode", "Inbox");
						tranObj.put("isFollowUp", "false");
						tranObj.put("isExternal", "false");
						arr.put(tranObj);
					}
				}
			 
				TransferBOImpl theBO = new TransferBOImpl();
				mainObj.put("transfers", arr);
				if("acc".equals(CurrentESSession.getUserCode()))
				{
					result = theBO.CreateMultiTransfer(mainObj.toString(),true);
				}
				else
				{
					result = theBO.CreateMultiTransfer(mainObj.toString(),false);
				}
			
			
			
		}
		finally
		{
			DBUtil.closeRS(res);
			DBUtil.closePrepareStatement(preparedStatement);
			DBUtil.close(db);
		}
		return result;
	
	
	
}
		

		public static JSONObject createInterdocumentwithoutfile(IncomingCorrespondence correspondence,String usercode  ) throws Exception {
	    	//	String token = getParamS("token", "");
	    		String documentCategory ="Internal";
	    		org.json.JSONObject jsonRet = null;
	     		try {
	    			jsonRet = new org.json.JSONObject();
	    			CorrespondenceBO correspondenceManager = new CorrespondenceBO();
	    			 
	    				
	    				List<ESDocParams> lstuploadedfiles = new ArrayList();
	    				Map<String, String> htfolderdata = new HashMap();
	    				htfolderdata.put("TYPE", documentCategory);
	    				htfolderdata.put("STATUS", "Created");
	    				int roleId = correspondence.getReceivingEntity();
	    				RoleAPI rapi = new RoleAPI(roleId);
	    				String roleName = String.valueOf(rapi.getRole().getRoleName());
	    				
	    				int sendroleId = correspondence.getSendingEntity();
	    				rapi = new RoleAPI(sendroleId);
	    				String sendroleName = String.valueOf(rapi.getRole().getRoleName());
	    				
	    				
	    				if ((roleName != null) && (roleName.length() > 0)) {
	     						htfolderdata.put("TARGET_NAME", roleName);
	    						htfolderdata.put("TARGET", roleId+"");
	    						htfolderdata.put("SOURCE_NAME", sendroleName);
	    						htfolderdata.put("SOURCE", sendroleId+"");
	    					  
	    					Calendar cal = Calendar.getInstance();
	    					SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
	    					String gregorianDate = dateFormat.format(cal.getTime());
	    					String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
	    					htfolderdata.put("CREATION_DATE", gregorianDate);
	    					htfolderdata.put("CREATION_DATE_HIJRI", hijriDate);
	    					
	    					// Set the service type by default to "KHITAB"
	    					htfolderdata.put("LABEL",correspondence.getSubject());
	    					htfolderdata.put("BODY",correspondence.getBody());
	    					htfolderdata.put("SERVICE_TYPE",correspondence.getServiceType()+"");
	    					String version = correspondence.getVersionNumber();
	    					String ex_ref= correspondence.getExternal_Reference_Number();
	    					if( ex_ref != null && !ex_ref.trim().equalsIgnoreCase("") && version != null && !version.trim().equalsIgnoreCase("")){
	    						ex_ref +="/"+version;
	    					}
//	    					htfolderdata.put("EXTERNAL_REFERENCE",ex_ref);
//	    					htfolderdata.put("EXTERNAL_REF_DATE",incomingCorrespondence.getExternal_reference_date_greg());
//	    					htfolderdata.put("EXTERNAL_REF_DATE_HIJRI",incomingCorrespondence.getExternal_reference_date_hijri());
	    					htfolderdata.put("PRIVACY",correspondence.getPrivacy()+"");
	    					htfolderdata.put("Priority",correspondence.getPriority()+"");
	    					htfolderdata.put("CLASSIFICATION",correspondence.getClassification()+"");
	    					if(correspondence.getNumberOfAttachment()==null)
	    					{
	    						htfolderdata.put("ATTACHMENT_DESCRIPTION","");
	    						
	    					}
	    					else
	    					{
	    						htfolderdata.put("ATTACHMENT_DESCRIPTION",correspondence.getNumberOfAttachment());
	    						
	    					}
	    					if(correspondence.getNote()==null)
	    					{
	    						htfolderdata.put("NOTE","");
	    					}
	    					else
	    					{
	    						htfolderdata.put("NOTE",correspondence.getNote());
	    						htfolderdata.put("REMARK",correspondence.getNote());
	    					}
	    					
	    					if(correspondence.getCCExternal()!= null && !correspondence.getCCExternal().isEmpty())
	    					{
	    						htfolderdata.put("CCExternal", correspondence.getCCExternal());
	    					}
	    					if(correspondence.getCCInternal() != null && !correspondence.getCCInternal().isEmpty())
	    					{
	    						htfolderdata.put("CCInternal", correspondence.getCCInternal());
	    					}
	    					if(correspondence.getIdentityNumber()==null)
	    					{
	    						htfolderdata.put("NATIONAL_ID","");
	    					}
	    					else
	    					{
	    						htfolderdata.put("NATIONAL_ID",correspondence.getIdentityNumber());    
	    						}    				
	    					
	    					
	    					if(correspondence.getPhoneNumber()==null)
	    					{
	    						htfolderdata.put("PHONE_NUMBER","");
	    					}
	    					else
	    					{
	    						htfolderdata.put("PHONE_NUMBER",correspondence.getPhoneNumber());
	    					}
	    					
	    					String linkReferenceNumber =  correspondence.getLinkedReferenceNumber();
	    					
							ArrayList<String> mainMailAtts = new ArrayList<String>();

							
	    					if(correspondence.getAttachments() != null &&  !correspondence.getAttachments().isEmpty()){
	    						for(int  i=0 ;  i<  correspondence.getAttachments().size() ;i++){
	    							es.rest.IncomingCorrespondence.Attachment attachment	  =  correspondence.getAttachments().get(i);
	    							String property = "java.io.tmpdir";
	    							String tempDir = System.getProperty(property);
	    							File dir = new File(tempDir);
	    							String str=URLEncoder.encode( attachment.getFileName(), "utf-8") ; 
	    							File filename = File.createTempFile(attachment.getFileName().substring(0, attachment.getFileName().lastIndexOf(".")),".pdf", dir);
	    							FileOutputStream fos = new FileOutputStream(filename); //change path of image according to you
	    							byte  byteArray[]  = decodeImageByte(attachment.getContent());
	    							fos.write(byteArray);
	    							fos.flush();
	    							fos.close();
	    							ESDocParams esParams = new ESDocParams(filename);
	    							esParams.setDocName(attachment.getFileName());
	    							lstuploadedfiles.add(esParams);
	    							filename.deleteOnExit();
	    							
	    							if (StringUtils.isNotBlank(attachment.getIsInMainMail()) && attachment.getIsInMainMail().toLowerCase().equals("true")) {
	    								mainMailAtts.add(esParams.getSourceuri());
	    							}
	    						}
	    					}
	    					
	    					JSONArray personarray = new JSONArray();
	    					if(correspondence.getPersons() !=null)
	    					{
	    						for(int i=0 ; i< correspondence.getPersons().size();i++)
	    						{
	    							Person pers = correspondence.getPersons().get(i);
	    							JSONObject personObj = new JSONObject();
	    							personObj.put("ID", pers.getCitizenId());
	    							personObj.put("NAME", pers.getCitizenName());
	    							personObj.put("NUMBER", pers.getCitizenNumber());
	    							personarray.put(personObj);
	    						}
	    					}
	    					
	    					
	    					
//	    					Correspondence c = new Correspondence(htfolderdata);
	    					
	    					String actionUser = usercode;
	    					
	    					if (StringUtils.isNotBlank(correspondence.getActionByUser())) {
	    						actionUser = correspondence.getActionByUser();
	    					}
	    					boolean acceptOriginal = false;
	    					
	    					if (StringUtils.isNotBlank( correspondence.getAcceptOriginal()) && correspondence.getAcceptOriginal().toLowerCase().equals("true")) {
	    						acceptOriginal = true;
	    					}
	    						
	    					boolean isDraft = false;
	    					
	    					if (StringUtils.isNotBlank( correspondence.getIsDraft()) && correspondence.getIsDraft().toLowerCase().equals("true")) {
	    						isDraft = true;
	    					}
	    					
	    					JSONObject documentMetadata = correspondenceManager.createInternalCorrespondenceFromWS(htfolderdata,(ESDocParams[]) lstuploadedfiles.toArray(new ESDocParams[lstuploadedfiles.size()]) , sendroleId,roleId,personarray);
	    					
//	    					String transferid = c.createInternalDraftFromWebService(actionUser,  sendroleName ,roleName,dest, htfolderdata,
//	    							(ESDocParams[]) lstuploadedfiles.toArray(new ESDocParams[lstuploadedfiles.size()]), "", "",linkReferenceNumber,acceptOriginal,mainMailAtts,isDraft);
//	    					FolderTransfer foldTrans = new FolderTransfer().getFolderTransferFromDoc(c.getId());
//	    					String refNumber = foldTrans.getStringAttribute("REFERENCE_NUMBER", "");
//	    				jsonRet.put("FolderId", String.valueOf(c.getId()));
//	    				jsonRet.put("TransferId", String.valueOf(transferid));
//	    				jsonRet.put("FolderView", folderView);
	    					
	    					if (StringUtils.isNotBlank(correspondence.getIsDraft()) && correspondence.getIsDraft().toLowerCase().equals("true") ) {
	    						jsonRet.put("folder_id",documentMetadata.getString("documentId"));
	    					}else {
	    				jsonRet.put("reference_number",documentMetadata.get("REFERENCE_NUMBER"));
	    				jsonRet.put("HIJRI_DATE",documentMetadata.get("HIJRI_DATE"));
						jsonRet.put("YEAR",documentMetadata.get("YEAR"));
	    					}

//	    				CTSConnectorActions.callAuditTrail(String.valueOf(c.getId()), transferid, "", "", "CREATECORRESPONDENCE",
//	    						"createcorrespondence");
	    			}
	    		
	    		} catch (Exception e) {
	    			e.printStackTrace();
	    			jsonRet.put("Error", e.getMessage());
	    			throw e;
	    		}
	    		//processJsonO(jsonRet);
				return jsonRet;

	    }
		
		
		
		public static JSONObject createInternalDraft(IncomingCorrespondence correspondence,String usercode  ) throws Exception {
	    		String documentCategory ="Internal";
	    		org.json.JSONObject jsonRet = null;
	     		try {
	    			jsonRet = new org.json.JSONObject();
	    			CorrespondenceBO correspondenceManager = new CorrespondenceBO();
	    			 
	    				
	    				List<ESDocParams> lstuploadedfiles = new ArrayList();
	    				Map<String, String> htfolderdata = new HashMap();
	    				htfolderdata.put("TYPE", documentCategory);
	    				htfolderdata.put("STATUS", "Created");
	    				int roleId = correspondence.getReceivingEntity();
	    				RoleAPI rapi = new RoleAPI(roleId);
	    				String roleName = String.valueOf(rapi.getRole().getRoleName());
	    				int sendroleId = correspondence.getSendingEntity();
	    				rapi = new RoleAPI(sendroleId);
	    				String sendroleName = String.valueOf(rapi.getRole().getRoleName());
	    				
	    				
	    				if ((roleName != null) && (roleName.length() > 0)) {
	     						htfolderdata.put("TARGET_NAME", roleName);
	    						htfolderdata.put("TARGET", roleId+"");
	    						htfolderdata.put("SOURCE_NAME", sendroleName);
	    						htfolderdata.put("SOURCE", sendroleId+"");
	    					  
	    					Calendar cal = Calendar.getInstance();
	    					SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
	    					String gregorianDate = dateFormat.format(cal.getTime());
	    					String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
	    					htfolderdata.put("CREATION_DATE", gregorianDate);
	    					htfolderdata.put("CREATION_DATE_HIJRI", hijriDate);
	    					
	    					// Set the service type by default to "KHITAB"
	    					htfolderdata.put("LABEL",correspondence.getSubject());
	    					htfolderdata.put("BODY",correspondence.getBody());
	    					htfolderdata.put("SERVICE_TYPE",correspondence.getServiceType()+"");
	    					String version = correspondence.getVersionNumber();
	    					String ex_ref= correspondence.getExternal_Reference_Number();
	    					if( ex_ref != null && !ex_ref.trim().equalsIgnoreCase("") && version != null && !version.trim().equalsIgnoreCase("")){
	    						ex_ref +="/"+version;
	    					}
	    					htfolderdata.put("PRIVACY",correspondence.getPrivacy()+"");
	    					htfolderdata.put("Priority",correspondence.getPriority()+"");
	    					htfolderdata.put("CLASSIFICATION",correspondence.getClassification()+"");
	    					if(correspondence.getNumberOfAttachment()==null)
	    					{
	    						htfolderdata.put("ATTACHMENT_DESCRIPTION","");
	    						
	    					}
	    					else
	    					{
	    						htfolderdata.put("ATTACHMENT_DESCRIPTION",correspondence.getNumberOfAttachment());
	    						
	    					}
	    					if(correspondence.getNote()==null)
	    					{
	    						htfolderdata.put("NOTE","");
	    					}
	    					else
	    					{
	    						htfolderdata.put("NOTE",correspondence.getNote());
	    						htfolderdata.put("REMARK",correspondence.getNote());
	    					}
	    					if(correspondence.getIdentityNumber()==null)
	    					{
	    						htfolderdata.put("NATIONAL_ID","");
	    					}
	    					else
	    					{
	    						htfolderdata.put("NATIONAL_ID",correspondence.getIdentityNumber());    
	    					}    				
	    					
	    					
	    					if(correspondence.getPhoneNumber()==null)
	    					{
	    						htfolderdata.put("PHONE_NUMBER","");
	    					}
	    					else
	    					{
	    						htfolderdata.put("PHONE_NUMBER",correspondence.getPhoneNumber());
	    					}
	    					
	    					
	    					if(correspondence.getCCExternal() != null)
	    					{
	    						htfolderdata.put("CCExternal", correspondence.getCCExternal());
	    					}
	    					if(correspondence.getCCInternal() != null)
	    					{
	    						htfolderdata.put("CCInternal", correspondence.getCCInternal());
	    					}
	    					
	    					String linkReferenceNumber =  correspondence.getLinkedReferenceNumber();
	    					
							ArrayList<String> mainMailAtts = new ArrayList<String>();

							
	    					JSONArray personarray = new JSONArray();
	    					if(correspondence.getPersons() !=null)
	    					{
	    						for(int i=0 ; i< correspondence.getPersons().size();i++)
	    						{
	    							Person pers = correspondence.getPersons().get(i);
	    							JSONObject personObj = new JSONObject();
	    							personObj.put("ID", pers.getCitizenId());
	    							personObj.put("NAME", pers.getCitizenName());
	    							personObj.put("NUMBER", pers.getCitizenNumber());
	    							personarray.put(personObj);
	    						}
	    					}
	    					String actionUser = usercode;
	    					
	    					if (StringUtils.isNotBlank(correspondence.getActionByUser())) {
	    						actionUser = correspondence.getActionByUser();
	    					}
	    					
	    					
	    					boolean acceptOriginal = false;
	    					
	    					if (StringUtils.isNotBlank( correspondence.getAcceptOriginal()) && correspondence.getAcceptOriginal().toLowerCase().equals("true")) {
	    						acceptOriginal = true;
	    					}
	    						
	    					boolean isDraft = false;
	    					
	    					if (StringUtils.isNotBlank( correspondence.getIsDraft()) && correspondence.getIsDraft().toLowerCase().equals("true")) {
	    						isDraft = true;
	    					}
	    					
	    					JSONObject documentMetadata = correspondenceManager.createDraftFromWS(htfolderdata, sendroleId,roleId,personarray);
	    					
	    					
	    					if (StringUtils.isNotBlank(correspondence.getIsDraft()) && correspondence.getIsDraft().toLowerCase().equals("true") ) {
	    						jsonRet.put("folder_id",documentMetadata.getString("documentId"));
	    					}else {
	    						jsonRet.put("reference_number",documentMetadata.get("REFERENCE_NUMBER"));
	    						jsonRet.put("HIJRI_DATE",documentMetadata.get("HIJRI_DATE"));
	    						jsonRet.put("YEAR",documentMetadata.get("YEAR"));
	    					}

	    			}
	    		
	    		} catch (Exception e) {
	    			e.printStackTrace();
	    			jsonRet.put("Error", e.getMessage());
	    			throw e;
	    		}
	    		//processJsonO(jsonRet);
				return jsonRet;

	    }
	
		
		
		
		public static JSONObject createOutgoingDraft(IncomingCorrespondence correspondence,String usercode  ) throws Exception {
    		String documentCategory ="Outgoing";
    		org.json.JSONObject jsonRet = null;
     		try {
    			jsonRet = new org.json.JSONObject();
    			CorrespondenceBO correspondenceManager = new CorrespondenceBO();
    			 
    				
    				List<ESDocParams> lstuploadedfiles = new ArrayList();
    				Map<String, String> htfolderdata = new HashMap();
    				htfolderdata.put("TYPE", documentCategory);
    				htfolderdata.put("STATUS", "Created");
    				int roleId = correspondence.getSendingEntity();
    				RoleAPI rapi = new RoleAPI(roleId);
    				String roleName = String.valueOf(rapi.getRole().getRoleName());
    				int sendroleId = correspondence.getSendingEntity();
    				rapi = new RoleAPI(sendroleId);
    				String sendroleName = String.valueOf(rapi.getRole().getRoleName());
    				
    				
    				if ((roleName != null) && (roleName.length() > 0)) {
    					if (documentCategory.equalsIgnoreCase("Outgoing")) {
    						htfolderdata.put("TARGET_NAME",correspondence.getReceivingEntity()+"" );
    						htfolderdata.put("TARGET", correspondence.getReceivingEntity()+"");
    						htfolderdata.put("SOURCE_NAME",roleName );
    						htfolderdata.put("SOURCE",roleId+"" );
    					}
    					Calendar cal = Calendar.getInstance();
    					SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    					String gregorianDate = dateFormat.format(cal.getTime());
    					String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
    					htfolderdata.put("CREATION_DATE", gregorianDate);
    					htfolderdata.put("CREATION_DATE_HIJRI", hijriDate);
    					
    					// Set the service type by default to "KHITAB"
    					htfolderdata.put("LABEL",correspondence.getSubject());
    					htfolderdata.put("BODY",correspondence.getBody());
    					htfolderdata.put("SERVICE_TYPE",correspondence.getServiceType()+"");
    					String version = correspondence.getVersionNumber();
    					String ex_ref= correspondence.getExternal_Reference_Number();
    					if( ex_ref != null && !ex_ref.trim().equalsIgnoreCase("") && version != null && !version.trim().equalsIgnoreCase("")){
    						ex_ref +="/"+version;
    					}
    					htfolderdata.put("PRIVACY",correspondence.getPrivacy()+"");
    					htfolderdata.put("Priority",correspondence.getPriority()+"");
    					htfolderdata.put("CLASSIFICATION",correspondence.getClassification()+"");
    					if(correspondence.getNumberOfAttachment()==null)
    					{
    						htfolderdata.put("ATTACHMENT_DESCRIPTION","");
    						
    					}
    					else
    					{
    						htfolderdata.put("ATTACHMENT_DESCRIPTION",correspondence.getNumberOfAttachment());
    						
    					}
    					if(correspondence.getNote()==null)
    					{
    						htfolderdata.put("NOTE","");
    					}
    					else
    					{
    						htfolderdata.put("NOTE",correspondence.getNote());
    						htfolderdata.put("REMARK",correspondence.getNote());
    					}
    					if(correspondence.getIdentityNumber()==null)
    					{
    						htfolderdata.put("NATIONAL_ID","");
    					}
    					else
    					{
    						htfolderdata.put("NATIONAL_ID",correspondence.getIdentityNumber());    
    					}    				
    					
    					
    					if(correspondence.getPhoneNumber()==null)
    					{
    						htfolderdata.put("PHONE_NUMBER","");
    					}
    					else
    					{
    						htfolderdata.put("PHONE_NUMBER",correspondence.getPhoneNumber());
    					}
    					if(correspondence.getCCExternal()!= null)
    					{
    						htfolderdata.put("CCExternal", correspondence.getCCExternal());
    					}
    					if(correspondence.getCCInternal()!= null)
    					{
    						htfolderdata.put("CCInternal", correspondence.getCCInternal());
    					}
    					
    					String linkReferenceNumber =  correspondence.getLinkedReferenceNumber();
    					
						ArrayList<String> mainMailAtts = new ArrayList<String>();

						
    					JSONArray personarray = new JSONArray();
    					if(correspondence.getPersons() !=null)
    					{
    						for(int i=0 ; i< correspondence.getPersons().size();i++)
    						{
    							Person pers = correspondence.getPersons().get(i);
    							JSONObject personObj = new JSONObject();
    							personObj.put("ID", pers.getCitizenId());
    							personObj.put("NAME", pers.getCitizenName());
    							personObj.put("NUMBER", pers.getCitizenNumber());
    							personarray.put(personObj);
    						}
    					}
    					String actionUser = usercode;
    					
    					if (StringUtils.isNotBlank(correspondence.getActionByUser())) {
    						actionUser = correspondence.getActionByUser();
    					}
    					
    					
    					boolean acceptOriginal = false;
    					
    					if (StringUtils.isNotBlank( correspondence.getAcceptOriginal()) && correspondence.getAcceptOriginal().toLowerCase().equals("true")) {
    						acceptOriginal = true;
    					}
    						
    					boolean isDraft = false;
    					
    					if (StringUtils.isNotBlank( correspondence.getIsDraft()) && correspondence.getIsDraft().toLowerCase().equals("true")) {
    						isDraft = true;
    					}
    					
    					JSONObject documentMetadata = correspondenceManager.createDraftFromWS(htfolderdata, sendroleId,roleId,personarray);
    					
    					
    					if (StringUtils.isNotBlank(correspondence.getIsDraft()) && correspondence.getIsDraft().toLowerCase().equals("true") ) {
    						jsonRet.put("folder_id",documentMetadata.getString("documentId"));
    					}else {
    				jsonRet.put("reference_number",documentMetadata.get("REFERENCE_NUMBER"));
    				jsonRet.put("HIJRI_DATE",documentMetadata.get("HIJRI_DATE"));
					jsonRet.put("YEAR",documentMetadata.get("YEAR"));
    					}

    			}
    		
    		} catch (Exception e) {
    			e.printStackTrace();
    			jsonRet.put("Error", e.getMessage());
    			throw e;
    		}
    		//processJsonO(jsonRet);
			return jsonRet;

    }		
		
		
		 static  String GetFodlerID(String  referenceNumber )
	   	{

	   		DBUtil db = null;
	   		String FodlerID = "";
	   		ResultSet res = null;
	   		PreparedStatement preparedStatement = null;

	   		try {
	   			db = new DBUtil("CTS");
	   			try {
	   				String sql =  "SELECT DKEY  ,REFERENCE_NUMBER   from CSFOLDER_AUTOCOMPLETE WHERE REFERENCE_NUMBER = ? and TYPE = 'Outgoing' ";
	   				
	   				
	   				
	   				preparedStatement = db.getConnection().prepareStatement(sql);
	   				preparedStatement.setString(1, referenceNumber);
	   				
	   				
	   				 res = preparedStatement.executeQuery();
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
	 			DBUtil.closePrepareStatement(preparedStatement);

	   			DBUtil.closeRS(res);
	   			DBUtil.close(db);
	   		}
	   		return FodlerID;
	   	}  
	    
	    
	    
	    static String getIfDocumentExist(IncomingCorrespondence incomingCorrespondence)
			    throws Exception
		{
			DBUtil db = null;
			ResultSet rs = null;
			String ExtRefNb = incomingCorrespondence.getExternal_Reference_Number();
			Integer source = incomingCorrespondence.getSendingEntity();
			String ExtRefDateHijri = incomingCorrespondence.getExternal_reference_date_hijri();
			String count = "";
			PreparedStatement preparedStatement = null;

			try {
				
				db = new DBUtil("CTS");
				JSONArray metadataArray = new JSONArray();
				String version = incomingCorrespondence.getVersionNumber();
				String ex_ref= incomingCorrespondence.getExternal_Reference_Number();
				if( ex_ref != null && !ex_ref.trim().equalsIgnoreCase("") && version != null && !version.trim().equalsIgnoreCase("")){
					ExtRefNb= 	ex_ref +"/"+version;
				}
				String sqlQuery = "select count(1) cnt from csfolder c where c.REFERENCE_NUMBER  is  not  null and  c.EXTERNAL_REFERENCE =? and c.SOURCE=? and c.EXTERNAL_REF_DATE_HIJRI=?";
			
				preparedStatement = db.getConnection().prepareStatement(sqlQuery);
				preparedStatement.setString(1, ExtRefNb);
				preparedStatement.setInt(2, source);
				preparedStatement.setString(3, ExtRefDateHijri);

				
				rs = preparedStatement.executeQuery();
				
			//	rs = db.execQuery(sqlQuery);
				while (rs.next()) {
					count = rs.getString("cnt");
				}

			} catch (Exception e) {
				throw e;
			} finally {
	 			DBUtil.closePrepareStatement(preparedStatement);

				DBUtil.closeRS(rs);
				DBUtil.close(db);
			}

			return count;
		}
	    
	    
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
	    
	    
	    
	    
		public static JSONObject createdocumentwithoutfile(IncomingCorrespondence incomingCorrespondence,String usercode  ) throws Exception {
	    	//	String token = getParamS("token", "");
	    		String documentCategory ="Incoming";
	    		org.json.JSONObject jsonRet = null;
	     		try {
	    			jsonRet = new org.json.JSONObject();
	    			CorrespondenceBO correspondenceManager = new CorrespondenceBO();
	    			 
	    				
	    				List<ESDocParams> lstuploadedfiles = new ArrayList();
	    				Map<String, String> htfolderdata = new HashMap();
	    				htfolderdata.put("TYPE", documentCategory);
	     				
	    				int roleId = incomingCorrespondence.getReceivingEntity();
	    				RoleAPI rapi = new RoleAPI(roleId);
	    				String roleName = String.valueOf(rapi.getRole().getRoleName());
	    				
	    				if ((roleName != null) && (roleName.length() > 0)) {
	    					if (documentCategory.equalsIgnoreCase("incoming")) {
	    						htfolderdata.put("TARGET_NAME", roleName);
	    						htfolderdata.put("TARGET", roleId+"");
	    						htfolderdata.put("SOURCE_NAME", incomingCorrespondence.getSendingEntity()+"");
	    						htfolderdata.put("SOURCE", incomingCorrespondence.getSendingEntity()+"");
	    					}  
	    					Calendar cal = Calendar.getInstance();
	    					SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
	    					String gregorianDate = dateFormat.format(cal.getTime());
	    					String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
	    					htfolderdata.put("CREATION_DATE", gregorianDate);
	    					htfolderdata.put("CREATION_DATE_HIJRI", hijriDate);
	    					
	    					// Set the service type by default to "KHITAB"
	    					htfolderdata.put("LABEL",incomingCorrespondence.getSubject());
	    					htfolderdata.put("BODY",incomingCorrespondence.getBody());
	    					htfolderdata.put("SERVICE_TYPE",incomingCorrespondence.getServiceType()+"");
	    					String version = incomingCorrespondence.getVersionNumber();
	    					String ex_ref= incomingCorrespondence.getExternal_Reference_Number();
	    					if( ex_ref != null && !ex_ref.trim().equalsIgnoreCase("") && version != null && !version.trim().equalsIgnoreCase("")){
	    						ex_ref +="/"+version;
	    					}
	    					htfolderdata.put("EXTERNAL_REFERENCE",ex_ref);
	    					htfolderdata.put("EXTERNAL_REF_DATE",incomingCorrespondence.getExternal_reference_date_greg());
	    					htfolderdata.put("EXTERNAL_REF_DATE_HIJRI",incomingCorrespondence.getExternal_reference_date_hijri());
	    					htfolderdata.put("PRIVACY",incomingCorrespondence.getPrivacy()+"");
	    					htfolderdata.put("Priority",incomingCorrespondence.getPriority()+"");
	    					htfolderdata.put("CLASSIFICATION",incomingCorrespondence.getClassification()+"");
	    					if(incomingCorrespondence.getNumberOfAttachment()==null)
	    					{
	    						htfolderdata.put("ATTACHMENT_DESCRIPTION","");
	    						
	    					}
	    					else
	    					{
	    						htfolderdata.put("ATTACHMENT_DESCRIPTION",incomingCorrespondence.getNumberOfAttachment());
	    						
	    					}
	    					if(incomingCorrespondence.getNote()==null)
	    					{
	    						htfolderdata.put("REMARK","");
	    					}
	    					else
	    					{
	    						htfolderdata.put("REMARK",incomingCorrespondence.getNote());
	    					}
	    					
	    				
	    					if(incomingCorrespondence.getIdentityNumber()==null)
	    					{
	    						htfolderdata.put("NATIONAL_ID","");
	    					}
	    					else
	    					{
	    						htfolderdata.put("NATIONAL_ID",incomingCorrespondence.getIdentityNumber());    
	    						}
	    					
	    					
	    					if(incomingCorrespondence.getPhoneNumber()==null)
	    					{
	    						htfolderdata.put("PHONE_NUMBER","");
	    					}
	    					else
	    					{
	    						htfolderdata.put("PHONE_NUMBER",incomingCorrespondence.getPhoneNumber());
	    					}
	    					
	    					if(incomingCorrespondence.getCCExternal().length()>0)
	    					{
	    						htfolderdata.put("CCExternal", incomingCorrespondence.getCCExternal());
	    					}
	    					if(incomingCorrespondence.getCCInternal().length()>0)
	    					{
	    						htfolderdata.put("CCInternal", incomingCorrespondence.getCCInternal());
	    					}
	    					
	    					htfolderdata.put("MAIN_SUBJECT",incomingCorrespondence.getMainSubject()+"");
	    					htfolderdata.put("SUB_SUBJECT",incomingCorrespondence.getSubSubject()+"");
	    					
	    					String linkReferenceNumber =  incomingCorrespondence.getLinkedReferenceNumber();
							HashMap<String, String> attCategories = new HashMap<String, String>();
							ArrayList<String> mainMailAtts = new ArrayList<String>();
							
	    					if(incomingCorrespondence.getAttachments() != null &&  !incomingCorrespondence.getAttachments().isEmpty()){
	    						for(int  i=0 ;  i<  incomingCorrespondence.getAttachments().size() ;i++){
	    							es.rest.IncomingCorrespondence.Attachment attachment	  =  incomingCorrespondence.getAttachments().get(i);
	    							String property = "java.io.tmpdir";
	    							String tempDir = System.getProperty(property);
	    							File dir = new File(tempDir);
	    							
	    							if (attachment.getFileName().substring(0, attachment.getFileName().lastIndexOf(".")).length() < 3 ) {
	    								attachment.setFileName("doc_"+i+attachment.getFileName().substring(attachment.getFileName().lastIndexOf("."),attachment.getFileName().length()));
	    							}
	    							
	    							if (attachment.getFileName().substring(0, attachment.getFileName().lastIndexOf(".")).length() > 230 ) {
	    								String ext = attachment.getFileName().substring(attachment.getFileName().lastIndexOf("."));
										String fileName = attachment.getFileName().substring(0,attachment.getFileName().lastIndexOf("."));
										
										
										attachment.setFileName(fileName.substring(0, 230)+ext);
	    							}
	    							
	    							
			 
	    							String str=URLEncoder.encode( attachment.getFileName(), "utf-8") ; 
	    							File filename = File.createTempFile(attachment.getFileName().substring(0, attachment.getFileName().lastIndexOf(".")),".pdf", dir);
	    							FileOutputStream fos = new FileOutputStream(filename); //change path of image according to you
	    							byte  byteArray[]  = decodeImageByte(attachment.getContent());
	    							fos.write(byteArray);
	    							fos.flush();
	    							fos.close();
	    							ESDocParams esParams = new ESDocParams(filename);
	    							esParams.setDocName(attachment.getFileName());
	    							
	    							if (StringUtils.isNotBlank(attachment.getIsInMainMail()) && attachment.getIsInMainMail().toLowerCase().equals("true")) {
	    								mainMailAtts.add(esParams.getSourceuri());
	    							}
	    							String doctype = "";
	    							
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
	    							
	    							
	        						
									ArrayList<String> linkedAmanatUsers = new ArrayList<String>();
									linkedAmanatUsers.add("amjeddah");
									linkedAmanatUsers.add("amalriyadh");
									linkedAmanatUsers.add("amaseer");
									linkedAmanatUsers.add("amalhasa");
									linkedAmanatUsers.add("amdammam");
									linkedAmanatUsers.add("ammaka");

 									if (linkedAmanatUsers.contains(usercode) && ! esParams.getDocName().contains(clsStaticData.transKeyWord(usercode, "AR") + "_")  ) {
										esParams.setDocName(
												clsStaticData.transKeyWord(usercode, "AR") + "_" + esParams.getDocName());
									}
						
									String ext = esParams.getDocName().substring(esParams.getDocName().lastIndexOf("."));
									String fileName = esParams.getDocName().substring(0,esParams.getDocName().lastIndexOf("."));
 									if (fileName.length() > 230) {
										
										esParams.setDocName(fileName.substring(0, 230)+ext);
									}
 									
	     							lstuploadedfiles.add(esParams);
	    							filename.deleteOnExit();
	    						}
	    					}
	    					
	    					
	    					boolean acceptOriginal = false;
	    					
	    					if (StringUtils.isNotBlank( incomingCorrespondence.getAcceptOriginal()) && incomingCorrespondence.getAcceptOriginal().toLowerCase().equals("true")) {
	    						acceptOriginal = true;
	    					}
	    					
	    					
	    					boolean isDraft =  false;
	    					
	    					if (StringUtils.isNotBlank( incomingCorrespondence.getIsDraft()) && incomingCorrespondence.getIsDraft().toLowerCase().equals("true")) {
	    						isDraft = true;
	    					}
	    					
//	    					Correspondence c = new Correspondence(htfolderdata);
	    					String actionUser = usercode;
	    					
	    					if (StringUtils.isNotBlank(incomingCorrespondence.getActionByUser())) {
	    						actionUser = incomingCorrespondence.getActionByUser();
	    					}
	    					JSONObject documentMetadata = correspondenceManager.createIncomingCorrespondenceFromWS(htfolderdata,(ESDocParams[]) lstuploadedfiles.toArray(new ESDocParams[lstuploadedfiles.size()]) ,roleId);
	    					
//	    					String transferid = c.createInternalDraftFromWebService(actionUser,  sendroleName ,roleName,dest, htfolderdata,
//	    							(ESDocParams[]) lstuploadedfiles.toArray(new ESDocParams[lstuploadedfiles.size()]), "", "",linkReferenceNumber,acceptOriginal,mainMailAtts,isDraft);
//	    					FolderTransfer foldTrans = new FolderTransfer().getFolderTransferFromDoc(c.getId());
//	    					String refNumber = foldTrans.getStringAttribute("REFERENCE_NUMBER", "");
//	    				jsonRet.put("FolderId", String.valueOf(c.getId()));
//	    				jsonRet.put("TransferId", String.valueOf(transferid));
//	    				jsonRet.put("FolderView", folderView);
	    					
	    					if (StringUtils.isNotBlank(incomingCorrespondence.getIsDraft()) && incomingCorrespondence.getIsDraft().toLowerCase().equals("true") ) {
	    						jsonRet.put("folder_id",documentMetadata.getString("documentId"));
	    					}else {
	    				jsonRet.put("reference_number",documentMetadata.get("REFERENCE_NUMBER"));
	    				jsonRet.put("HIJRI_DATE",documentMetadata.get("HIJRI_DATE"));
						jsonRet.put("YEAR",documentMetadata.get("YEAR"));
	    					}
	    				

//	    				CTSConnectorActions.callAuditTrail(String.valueOf(c.getId()), transferid, "", "", "CREATECORRESPONDENCE",
//	    						"createcorrespondence");
	    			}
	    		
	    		} catch (Exception e) {
	    			e.printStackTrace();
	    			jsonRet.put("Error", e.getMessage());
	    			throw e;
	    		}
	    		//processJsonO(jsonRet);
				return jsonRet;

	    }
		
		
		static String validateAttachments (List<es.rest.IncomingCorrespondence.Attachment> attachments) throws Exception {
			

			DBUtil db = null;
			ResultSet rs = null;
			String valid = "true";
			
	 		try {
	 			if (attachments!= null) {
	 				db = new DBUtil("CTS");
	 				
	 				ArrayList<Integer> docTypes = new ArrayList<Integer>();
	 				String sqlQuery = "SELECT DOCTYPE_ID FROM CTS_ATT_DOCTYPE ";  
	 				//rs = db.execQuery(sqlQuery);
	 				
	 				
	 				String fileFormatList = CoreService.getInstance().getParamValue("FileFormatList").toLowerCase();
	 				
//	 				while (rs.next()) {
//	 					docTypes.add(rs.getInt("DOCTYPE_ID"));
//	 				}
	 				
	 		    	for (es.rest.IncomingCorrespondence.Attachment attachment : attachments) {
	 		    		
	 		    		String fileExt = attachment.getFileName().substring(attachment.getFileName().lastIndexOf(".")+1,attachment.getFileName().length()).toLowerCase();
	 					String fileExtComp = "<extension>"+fileExt+"</extension>";
	 		    		
	 		    		
	 		    		 if (!fileFormatList.contains(fileExtComp)) {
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

		static boolean validateLinkedReferenceNumber(IncomingCorrespondence incomingCorrespondence) throws Exception {

			DBUtil db = null;
			ResultSet rs = null;
			boolean valid = false;
			PreparedStatement preparedStatement = null;

			try {
				if (StringUtils.isNotBlank(incomingCorrespondence.getLinkedReferenceNumber())) {
					db = new DBUtil("CTS");

					String sqlQuery = "select 1 from IOMS_MOMRA.CSFOLDER F"
							+ "  inner join IOMS_MOMRA.CTS_TRANSFER t on T.FOLDER_ID = F.DKEY\r\n "   
						 
							+ " where  ((SOURCE = ? AND TYPE = 'Incoming') "
									+ " OR ( (TARGET = ? or T.TRANSFER_TO_DEPT_ID =  ? ) "
									+ "AND TYPE = 'Outgoing')) and  REFERENCE_NUMBER  =  ?";
			//		rs = db.execQuery(sqlQuery);

					
					preparedStatement = db.getConnection().prepareStatement(sqlQuery);
					preparedStatement.setInt(1, incomingCorrespondence.getSendingEntity());
					preparedStatement.setInt(2, incomingCorrespondence.getSendingEntity());
					preparedStatement.setInt(3, incomingCorrespondence.getSendingEntity());
					preparedStatement.setString(4, incomingCorrespondence.getLinkedReferenceNumber());

					
					rs = preparedStatement.executeQuery();

					 
					if (rs.next()) {
						valid = true;
					}

				}

			} catch (Exception e) {
				valid = false;
				throw e;
			} finally {
	 			DBUtil.closePrepareStatement(preparedStatement);
 
				DBUtil.closeRS(rs);
				DBUtil.close(db);
			}

			return valid;
		}

		static boolean validateExternalEntity(int sendingEntity) throws Exception {

			DBUtil db = null;
			ResultSet rs = null;
			boolean valid = false;
			PreparedStatement preparedStatement = null;

			try {
				if (sendingEntity > 0) {
					db = new DBUtil("CTS");

					String sqlQuery = "select 1 from TAKAMOL_CTS..CTS_EXT_ORGANIZATION ext where EXT.DKEY =  ?  and EXT.IS_INTERNAL = 0";
					//rs = db.execQuery(sqlQuery);

					

					preparedStatement = db.getConnection().prepareStatement(sqlQuery);
						preparedStatement.setInt(1,sendingEntity);
						
						
						rs = preparedStatement.executeQuery();
						 
						 
					if (rs.next()) {
						valid = true;
					}

				}

			} catch (Exception e) {
				valid = false;
				throw e;
			} finally {
	 			DBUtil.closePrepareStatement(preparedStatement);

				DBUtil.closeRS(rs);
				DBUtil.close(db);
			}

			return valid;
		}

		static boolean validateInternalEntity(int receivingEntity) throws Exception 
		{
			if(1==1)
				return true;
			DBUtil db = null;
			ResultSet rs = null;
			boolean valid = false;
			PreparedStatement preparedStatement = null;

			try {
				if (receivingEntity > 0) {
					db = new DBUtil("CTS");

					String sqlQuery = "select 1 from TAKAMOL_CTS..CTS_ROLE_ORG_LAN org where ORG.ROLE_ID = ? and ORG.IS_DISABLE ='false'";
					//rs = db.execQuery(sqlQuery);

					
					preparedStatement = db.getConnection().prepareStatement(sqlQuery);
					preparedStatement.setInt(1, receivingEntity);
					
					
					rs = preparedStatement.executeQuery();
					 
					 
					if (rs.next()) {
						valid = true;
					}

				}

			} catch (Exception e) {
				valid = false;
				throw e;
			} finally {
	 			DBUtil.closePrepareStatement(preparedStatement);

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
			if(1==1)
			return true;

			DBUtil db = null;
			ResultSet rs = null;
			boolean valid = false;
			PreparedStatement preparedStatement = null;

			try {
				if (receivingEntity > 0) {
					db = new DBUtil("CTS");

					String sqlQuery = "SELECT 1 FROM TAKAMOL_CTS..CTS_SEND_RULES R WHERE R.SEND_DEPART_ID = ? AND R.REC_DEPART_ID = ? ";
				//	rs = db.execQuery(sqlQuery);

					preparedStatement = db.getConnection().prepareStatement(sqlQuery);
					preparedStatement.setInt(1, sendingEntity);
					preparedStatement.setInt(2, receivingEntity);
					
					
					rs = preparedStatement.executeQuery();
					 
					if (rs.next()) {
						valid = true;
					}

				}

			} catch (Exception e) {
				valid = false;
				throw e;
			} finally {
	 			DBUtil.closePrepareStatement(preparedStatement);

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
	
	
	  static String encodeFileToBase64Binary(String fileName ) {
		byte[] encoded;
		String name = null;
		 BASE64Encoder encoder  =new BASE64Encoder();
		try {
		    File file = new File(fileName);
		  String image =  encoder.encode(FileUtils.readFileToByteArray(file));
			name = new String(image.getBytes(), StandardCharsets.US_ASCII);

		} catch (IOException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return name;
	}
	  
	  
	  static byte[] decodeImageByte(String image) throws IOException
	  {
		  BASE64Decoder decoder = new BASE64Decoder();
		  return decoder.decodeBuffer(image);
	  }
	  
	  
		
}
