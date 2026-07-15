package es.rest;

import java.io.File;
import java.net.InetAddress;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.XML;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.jersey.multipart.BodyPartEntity;
import com.sun.jersey.multipart.FormDataBodyPart;
import com.sun.jersey.multipart.FormDataParam;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESACommons;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.token.es.ESToken;
import es.cls.dms.baseclass.DMSWSManager;
import es.cls.dms.constants.DmsStaticData;
import es.cls.doc.ESDocAPI;
import es.cls.pool.TmpFile;
import es.rest.request.Attachment;
import es.rest.request.Attributes;
import es.rest.request.RecordAndAttachObj;
import es.rest.request.WsValidator;

/**
 * 
 * @author rbe
 * @CTSService:Authenticate
 *
 */

@Path("DMSRestService")
public class DMSRestService {

	@GET
	@Path("Authenticate")
	// public String Authenticate(@HeaderParam("Authorization") String
	// Authorization) throws JSONException {
 	public Response  Authenticate(@QueryParam("sUserCode") String sUserCode, @QueryParam("sPassWord") String sPassWord)
			throws JSONException {
		String id = WsUtils.insertToWSLogsReq("Authenticate", sUserCode,sUserCode,"","","")	;

	/// String sUserCode = "";
		// String sPassWord = "";
		String tokenId = "";
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		response.put("isSuccess", "true");
		mainObj.put("response", response);
		try {
			// String decodedText = Authorization.substring(5);
			// byte[] decodedBytes = Base64.getMimeDecoder().decode(decodedText);
			// String credentials = new String(decodedBytes);
			// int p = credentials.indexOf(":");
			// if (p > -1) {
			// sUserCode = credentials.substring(0, p);
			// sPassWord = credentials.substring(p + 1);

			CheckUserConnect.Authenticate(sUserCode, sPassWord);

			ESToken token = new ESToken(sUserCode, -1, 20, true, null);
			tokenId = token.toString();
			mainObj.put("tokenId", tokenId);
			// } else {
			// throw new RuntimeException("Error in decoding");
			// }

		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "User name or password is incorrect");
			WsUtils.insertToWSLogsRes(id, "User name or password is incorrect", "FAILED","Authenticate");

		}finally {
			CurrentESSession.dispose();

		}
		
		System.out.println( mainObj.toString());
		WsUtils.insertToWSLogsRes(id, mainObj.toString(), "SUCCESS","Authenticate");
        return Response.ok(mainObj.toString(), MediaType.TEXT_PLAIN).build();
        
	//    return Response.ok(mainObj.toString(), MediaType.TEXT_PLAIN).build();

 
 	}

	@POST
	@Path("GetUserDepartments")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public Response getUserDepartments(@HeaderParam("Token") String Token) throws Exception {

		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");

		String usercode = "";
		WsUtils wsUtils = new WsUtils();
		try {

			ESACommons esaCommons = new ESACommons();

			usercode = WsUtils.validateToken(Token, response);

			if (StringUtils.isEmpty(usercode)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Invalid Token.Please generate a new token");
				mainObj.put("response", response);
			} else {

				// CurrentESSession.loadUserInfo(usercode);
				// CurrentESSession.setAttribute("dmsUserDefaultDepartment", "213");
				// CurrentESSession.setAttribute("dmsUserDefaultDepartmentId",
				// (new RoleAPI(Long.parseLong("213"))).getRole().getRoleID());

				Element eltReturn = wsUtils.JDOMgetUserDepartments(usercode);
				JSONObject xmlJSONObj = XML.toJSONObject(esaCommons.jdomToXmlString(eltReturn, false));

				response.put("isSuccess", "true");
				mainObj.put("Metadata", xmlJSONObj);
			}

		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.close(db);
			CurrentESSession.dispose();

		}
        return Response.ok(mainObj.toString(), MediaType.TEXT_PLAIN).build();

 	}

	@POST
	@Path("BuildTree")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public Response buildTree(@HeaderParam("Token") String Token, @QueryParam("sDepartmentId") String sDepartmentId, @Context HttpServletRequest request)
			throws Exception {

		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		org.json.JSONObject jsonRet = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");

		String usercode = "";
		try {

			ESACommons esaCommons = new ESACommons();
			Element eltReturn = esaCommons.getRoot();
			HashMap<String, String> hshmParams = new HashMap<String, String>();

			usercode = WsUtils.validateToken(Token, response);

			if (StringUtils.isEmpty(usercode)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Invalid Token.Please generate a new token");
				mainObj.put("response", response);
			} else {
				
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_WEBSERVICE, ESSession.RUNMODE_INTERACTIVE,
						request.getSession());
				CurrentESSession.set(ess);
				CurrentESSession.loadUserInfo(usercode);

				HashMap<String, String> validationResp = WsValidator.validateBuildTree(sDepartmentId);

				if (validationResp.get("isSuccess").equals("false")) {
					mainObj.put("response", validationResp);
				    return Response.ok(mainObj.toString(), MediaType.TEXT_PLAIN).build();
				}

				DMSWSManager dMSWSManager = new DMSWSManager();

				eltReturn.addContent(dMSWSManager.buildNodes(true));

				JSONObject xmlJSONObj = XML.toJSONObject(esaCommons.jdomToXmlString(eltReturn, false));

				response.put("isSuccess", "true");
				//mainObj.put("Metadata", xmlJSONObj.toString());
				mainObj.put("Metadata", xmlJSONObj);

			}

		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.close(db);
			CurrentESSession.dispose();

		}
	    return Response.ok(mainObj.toString(), MediaType.TEXT_PLAIN).build();
	}

	@POST
	@Path("CreateRecord")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public String createRecord(RecordAndAttachObj recordCreationObj, @HeaderParam("Token") String Token, @Context HttpServletRequest request)
			throws Exception {

		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String id ="";
		String usercode = "";
		WsUtils wsUtils = new WsUtils();
		try {

			JSONArray jsonArray = new JSONArray(recordCreationObj.getsAttributes()); 
			JSONObject jsonObject = jsonArray.getJSONObject(0);
			Map<String, String> attributtesMap = new HashMap<String, String>();
			
			Iterator<String> keys = jsonObject.keys();
			while(keys.hasNext()) {
			    String key = keys.next();
			    if (jsonObject.has(key)) {
			    	attributtesMap.put(key, jsonObject.getString(key));
			    }
			}
			
			Attributes attr = new Attributes();
			attr.setAttributes(attributtesMap);
			recordCreationObj.setsJsonAttributes(attr);
			
			ESACommons esaCommons = new ESACommons();

			usercode = WsUtils.validateToken(Token, response);

			if (StringUtils.isEmpty(usercode)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Invalid Token.Please generate a new token");
				mainObj.put("response", response);
			} else {
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_WEBSERVICE, ESSession.RUNMODE_INTERACTIVE,
						request.getSession());
				CurrentESSession.set(ess);
				CurrentESSession.loadUserInfo(usercode);
				if (StringUtils.isNotBlank(recordCreationObj.getsDepartmentId())) {
					CurrentESSession.setAttribute("dmsUserDefaultDepartmentId",recordCreationObj.getsDepartmentId() );

				}

				HashMap<String, String> validationResp = WsValidator.validateCreateRecord(recordCreationObj);

				if (validationResp.get("isSuccess").equals("false")) {
					mainObj.put("response", validationResp);
					return mainObj.toString();
				}
				
				  Gson gson 	= new GsonBuilder().serializeNulls().create();
			 	Attributes  attributeswwww  =recordCreationObj.getsJsonAttributes();
		 	 	  String jsones = gson.toJson(attributeswwww);
		        JSONObject jsoned = new JSONObject(jsones);
		 		String xmlAttributes = XML.toString(jsoned);
		 		
		 		
				 id = WsUtils.insertToWSLogsReq("CreateRecord", usercode,jsones,recordCreationObj.getsNodeId(),recordCreationObj.getsProfileURI(),"")	;

				System.out.println(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap());
				Element eltReturn = wsUtils.JDOMCreateRecord(recordCreationObj.getsProfileURI(), xmlAttributes,
						recordCreationObj.getsNodeId(), usercode,id);
				JSONObject xmlJSONObj = XML.toJSONObject(esaCommons.jdomToXmlString(eltReturn, false));

				response.put("isSuccess", "true");
				mainObj.put("Metadata", xmlJSONObj.toString());
				
 			}

		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
			WsUtils.insertToWSLogsRes(id, e.getMessage(), "FAILED","CreateRecord");

		} finally {
			DBUtil.close(db);
			CurrentESSession.dispose();

		}
 		WsUtils.insertToWSLogsRes(id, "SUCCESS", "SUCCESS","CreateRecord");

		return mainObj.toString();
	}
    public boolean isEncoded(String text){

	    Charset charset = Charset.forName("US-ASCII");
	    String checked=new String(text.getBytes(charset),charset);
	    return !checked.equals(text);

	}

	
	
	@POST
	@Path("InsertRecordAndAttachBase64")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public String insertRecordAndAttachBase64(

			RecordAndAttachObj insertRecordAndAttachObj, @HeaderParam("Token") String Token , @Context HttpServletRequest request) throws Exception {

		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
			String id = "";
		String usercode = "";
		WsUtils wsUtils = new WsUtils();
		Element eltReturn =null;
		String xx = "";
		try {

			JSONArray jsonArray = new JSONArray(insertRecordAndAttachObj.getsAttributes()); 
			JSONObject jsonObject = jsonArray.getJSONObject(0);
			Map<String, String> attributtesMap = new HashMap<String, String>();
			
			Iterator<String> keys = jsonObject.keys();
			while(keys.hasNext()) {
			    String key = keys.next();
			    if (jsonObject.has(key)) {
			    	attributtesMap.put(key, jsonObject.getString(key));
			    }
			}
			
			Attributes attr = new Attributes();
			attr.setAttributes(attributtesMap);
			insertRecordAndAttachObj.setsJsonAttributes(attr);
			
			
			ESACommons esaCommons = new ESACommons();

			usercode = WsUtils.validateToken(Token, response);

			if (StringUtils.isEmpty(usercode)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Invalid Token.Please generate a new token");
				mainObj.put("response", response);
			} else {


				ESSession ess = CurrentESSession.create(ESSession.RUNAS_WEBSERVICE, ESSession.RUNMODE_INTERACTIVE,
						request.getSession());
				CurrentESSession.set(ess);
				CurrentESSession.loadUserInfo(usercode);
				CurrentESSession.getUserCode();
				
				if (StringUtils.isNotBlank(insertRecordAndAttachObj.getsDepartmentId())) {
					CurrentESSession.setAttribute("dmsUserDefaultDepartmentId",insertRecordAndAttachObj.getsDepartmentId() );

				}
				
				HashMap<String, String> validationResp = WsValidator
						.validateInsertRecordAndAttachObj(insertRecordAndAttachObj);

				
				  Gson gson 	= new GsonBuilder().serializeNulls().create();
				  
			 	Attributes  attributeswwww  =insertRecordAndAttachObj.getsJsonAttributes();
		 	 	  String jsones = gson.toJson(attributeswwww);
		 	 	  
				  System.out.println("insertRecordAndAttachObj.getsJsonAttributes() -- " + jsones);
					 id = WsUtils.insertToWSLogsReq("InsertRecordAndAttachBase64", usercode,jsones,insertRecordAndAttachObj.getsNodeId(),insertRecordAndAttachObj.getsProfileURI(),"")	;

					 
				if (validationResp.get("isSuccess").equals("false")) {
					mainObj.put("response", validationResp);
					//WsUtils.insertToWSLogsRes(id, mainObj.toString(), "FAILED","InsertRecordAndAttachBase64");

					return mainObj.toString();
				}

				 

		        JSONObject jsoned = new JSONObject(jsones);
		 		String xmlAttributes = XML.toString(jsoned);

		 		List<Attachment> att = insertRecordAndAttachObj.getAttachments();
		 		int i =1;
		 			for (Attachment attachment : att) {
						if (isEncoded(attachment.getsDocName())) {
							
						 	String docExt = attachment.getsDocName().substring(attachment.getsDocName().lastIndexOf("."));
 
							attachment.setsDocName("document_"+i+docExt);
							i++;
						}
					}
				  eltReturn = wsUtils.JDOMInsertRecordAndAttachBase64(insertRecordAndAttachObj.getsProfileURI(),
						xmlAttributes, insertRecordAndAttachObj.getsNodeId(), att,
						usercode,request,id);
				
		
				
				  xx = esaCommons.jdomToXmlString(eltReturn, false);
				System.out.println(xx);
				
				JSONObject xmlJSONObj = XML.toJSONObject(xx.replaceFirst("<Document>", "<Document></Document><Document>"));
 			
				response.put("isSuccess", "true");
				mainObj.put("Metadata", xmlJSONObj.toString().replace("[\"\",","[ "));
				

				  
			}

		} catch (Exception e) {
			if (e.getMessage().contains("ORA-00001")) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Duplicate Record");
			}else if (e.getMessage().contains("Empty file size")) {
				response.put("isSuccess", "false");
				response.put("errorDescription","Empty file size");
			}
			else {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Error occured when trying to Retrieve Data");
			}
			e.printStackTrace();

			WsUtils.insertToWSLogsRes(id, e.getMessage(), "FAILED","InsertRecordAndAttachBase64");

		} finally {
			DBUtil.close(db);
			CurrentESSession.dispose();
 		}
 		WsUtils.insertToWSLogsRes(id, "SUCCESS", "SUCCESS","InsertRecordAndAttachBase64");

		return  mainObj.toString();
	}


	@POST
	@Path("insertRecordAndAttachFilePart")
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public Response insertRecordAndAttachFilePart(@FormDataParam("files") List<FormDataBodyPart> bodyParts,
			@FormDataParam("insertRecordAndAttachObj") RecordAndAttachObj insertRecordAndAttachObj,
			@HeaderParam("Token") String Token, @Context HttpServletRequest request) throws Exception {

		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
			String id = "";
		String usercode = "";
		WsUtils wsUtils = new WsUtils();
		try {

			JSONArray jsonArray = new JSONArray(insertRecordAndAttachObj.getsAttributes()); 
			JSONObject jsonObject = jsonArray.getJSONObject(0);
			Map<String, String> attributtesMap = new HashMap<String, String>();
			
			Iterator<String> keys = jsonObject.keys();
			while(keys.hasNext()) {
			    String key = keys.next();
			    if (jsonObject.has(key)) {
			    	attributtesMap.put(key, jsonObject.getString(key));
			    }
			}
			
			Attributes attr = new Attributes();
			attr.setAttributes(attributtesMap);
			insertRecordAndAttachObj.setsJsonAttributes(attr);
			
			
			  Gson gson1 	= new GsonBuilder().serializeNulls().create();
			 	Attributes  attributeswwww1  =insertRecordAndAttachObj.getsJsonAttributes();
		 	 	  String jsones1 = gson1.toJson(attributeswwww1);
		        JSONObject jsoned1 = new JSONObject(jsones1);
		 		String xmlAttributes1 = XML.toString(jsoned1);
		 		
			ESACommons esaCommons = new ESACommons();

			usercode = WsUtils.validateToken(Token, response);

			if (StringUtils.isEmpty(usercode)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Invalid Token.Please generate a new token");
				mainObj.put("response", response);
			} else {
				
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_WEBSERVICE, ESSession.RUNMODE_INTERACTIVE,
						request.getSession());
				CurrentESSession.set(ess);
				CurrentESSession.loadUserInfo(usercode);

				
				if (StringUtils.isNotBlank(insertRecordAndAttachObj.getsDepartmentId())) {
					CurrentESSession.setAttribute("dmsUserDefaultDepartmentId",insertRecordAndAttachObj.getsDepartmentId() );

				}
				
				HashMap<String, String> validationResp = WsValidator
						.validateInsertRecordAndAttachObj(insertRecordAndAttachObj);

				
				  Gson gson 	= new GsonBuilder().serializeNulls().create();
				 	Attributes  attributeswwww  =insertRecordAndAttachObj.getsJsonAttributes();
			 	 	  String jsones = gson.toJson(attributeswwww);
						 id = WsUtils.insertToWSLogsReq("insertRecordAndAttachFilePart", usercode,jsones,insertRecordAndAttachObj.getsNodeId(),insertRecordAndAttachObj.getsProfileURI(),"")	;

						 
				if (validationResp.get("isSuccess").equals("false")) {
					mainObj.put("response", validationResp);
					WsUtils.insertToWSLogsRes(id, mainObj.toString(), "FAILED","InsertRecordAndAttachBase64");

				    return Response.ok(mainObj.toString(), MediaType.TEXT_PLAIN).build();
				}

				 
				
			
			        JSONObject jsoned = new JSONObject(jsones);
			 		String xmlAttributes = XML.toString(jsoned);

				List<Attachment> attachments = new ArrayList<Attachment>();

				for (FormDataBodyPart bodyPart : bodyParts) {
					Attachment a = new Attachment();

					BodyPartEntity bodyPartEntity = (BodyPartEntity) bodyPart.getEntity();
					String fileName = bodyPart.getContentDisposition().getFileName();

					byte[] bytes = IOUtils.toByteArray(bodyPartEntity.getInputStream());

					String fileStr = Base64.getEncoder().encodeToString(bytes);

					a.setsBase64Content(fileStr);
					
					String docExt = fileName.substring(fileName.lastIndexOf("."));

					if (isEncoded(fileName)) {
						a.setsDocName("doc"+docExt);
					}else {
						a.setsDocName(fileName);
					}
					

					attachments.add(a);
				}

				
				
				//insertRecordAndAttachObj.setAttachments(attachments);
				Element eltReturn = wsUtils.JDOMInsertRecordAndAttachBase64(insertRecordAndAttachObj.getsProfileURI(),
						xmlAttributes, insertRecordAndAttachObj.getsNodeId(), attachments,
						usercode,request,id);

				
				
				
				
				  String xx = esaCommons.jdomToXmlString(eltReturn, false);
				System.out.println(xx);
				
				JSONObject xmlJSONObj = XML.toJSONObject(xx.replaceFirst("<Document>", "<Document></Document><Document>"));
			
				response.put("isSuccess", "true");
				mainObj.put("Metadata", xmlJSONObj.toString().replace("[\"\",","[ "));
 
			}

		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
			WsUtils.insertToWSLogsRes(id, e.getMessage(), "FAILED","insertRecordAndAttachFilePart");

		} finally {
			DBUtil.close(db);
			CurrentESSession.dispose();

		}
		WsUtils.insertToWSLogsRes(id, "", "SUCCESS","insertRecordAndAttachFilePart");

	    return Response.ok(mainObj.toString(), MediaType.TEXT_PLAIN).build();
	}

	@POST
	@Path("AddAttachmentBase64")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public String addAttachmentBase64(RecordAndAttachObj recordAndAttachObj, @HeaderParam("Token") String Token, @Context HttpServletRequest request)
			throws Exception {

		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String id = "";

		String usercode = "";
		WsUtils wsUtils = new WsUtils();
		 id = WsUtils.insertToWSLogsReq("AddAttachmentBase64", usercode,recordAndAttachObj.getsProfileURI(),recordAndAttachObj.getsNodeId(),recordAndAttachObj.getsProfileURI(),"")	;

		try {
			ESACommons esaCommons = new ESACommons();

			usercode = WsUtils.validateToken(Token, response);

			if (StringUtils.isEmpty(usercode)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Invalid Token.Please generate a new token");
				mainObj.put("response", response);
			} else {
				
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_WEBSERVICE, ESSession.RUNMODE_INTERACTIVE,
						request.getSession());
				CurrentESSession.set(ess);
				CurrentESSession.loadUserInfo(usercode);

				HashMap<String, String> validationResp = WsValidator.validateAddAttachmentBase64(recordAndAttachObj);

				if (validationResp.get("isSuccess").equals("false")) {
					mainObj.put("response", validationResp);
					WsUtils.insertToWSLogsRes(id,mainObj.toString(), "FAILED","AddAttachmentBase64");

					return mainObj.toString();
				}
		 		List<Attachment> att = recordAndAttachObj.getAttachments();
		 		int i =1;
		 			for (Attachment attachment : att) {
						if (isEncoded(attachment.getsDocName())) {
							
						 	String docExt = attachment.getsDocName().substring(attachment.getsDocName().lastIndexOf("."));
 
							attachment.setsDocName("document_"+i+docExt);
							i++;
						}
					}
				Element eltReturn = wsUtils.JDOMAddAttachmentBase64(recordAndAttachObj.getsProfileURI(),
						att, usercode,id);
				
				
				
				  String xx = esaCommons.jdomToXmlString(eltReturn, false);
				
				JSONObject xmlJSONObj = XML.toJSONObject(xx.replaceFirst("<attachmentsURIs>", "<attachmentsURIs></attachmentsURIs><attachmentsURIs>"));
			
				response.put("isSuccess", "true");
				mainObj.put("Metadata", xmlJSONObj.toString().replace("[\"\",","[ "));
				
				
 
 				
			}

		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
			WsUtils.insertToWSLogsRes(id, e.getMessage(), "FAILED","AddAttachmentBase64");

		} finally {
			DBUtil.close(db);
			CurrentESSession.dispose();

		}
		WsUtils.insertToWSLogsRes(id, mainObj.toString(), "SUCCESS","AddAttachmentBase64");

		return mainObj.toString();
	}

	@POST
	@Path("addAttachmentFilePart")
	@Consumes(MediaType.MULTIPART_FORM_DATA)
//	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
//	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public String addAttachmentFilePart(@FormDataParam("files") List<FormDataBodyPart> bodyParts,
			@FormDataParam("recordAndAttachObj") RecordAndAttachObj recordAndAttachObj,
			@HeaderParam("Token") String Token, @Context HttpServletRequest request) throws Exception {

		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");
		String id = "";
		String usercode = "";
		WsUtils wsUtils = new WsUtils();
		 id = WsUtils.insertToWSLogsReq("addAttachmentFilePart", usercode,recordAndAttachObj.getsProfileURI(),recordAndAttachObj.getsNodeId(),recordAndAttachObj.getsProfileURI(),"")	;

		try {
			
			ESACommons esaCommons = new ESACommons();

			usercode = WsUtils.validateToken(Token, response);

			if (StringUtils.isEmpty(usercode)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Invalid Token.Please generate a new token");
				mainObj.put("response", response);
			} else {
				
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_WEBSERVICE, ESSession.RUNMODE_INTERACTIVE,
						request.getSession());
				CurrentESSession.set(ess);
				CurrentESSession.loadUserInfo(usercode);

				HashMap<String, String> validationResp = WsValidator.validateAddAttachmentBase64(recordAndAttachObj);

				if (validationResp.get("isSuccess").equals("false")) {
					mainObj.put("response", validationResp);
					WsUtils.insertToWSLogsRes(id,mainObj.toString(), "FAILED","AddAttachmentBase64");

					return mainObj.toString();
				}

				List<Attachment> attachments = new ArrayList<Attachment>();

				for (FormDataBodyPart bodyPart : bodyParts) {
					Attachment a = new Attachment();

					BodyPartEntity bodyPartEntity = (BodyPartEntity) bodyPart.getEntity();
					String fileName = bodyPart.getContentDisposition().getFileName();

					byte[] bytes = IOUtils.toByteArray(bodyPartEntity.getInputStream());

					String fileStr = Base64.getEncoder().encodeToString(bytes);

					a.setsBase64Content(fileStr);
					
					
					String docExt = fileName.substring(fileName.lastIndexOf("."));

					if (isEncoded(fileName)) {
						a.setsDocName("doc"+docExt);
					}else {
						a.setsDocName(fileName);
					}
				//	a.setsDocName(fileName);

					attachments.add(a);
				}

			//	recordAndAttachObj.setAttachments(attachments);

				Element eltReturn = wsUtils.JDOMAddAttachmentBase64(recordAndAttachObj.getsProfileURI(),
						attachments, usercode,id);
				
				  String xx = esaCommons.jdomToXmlString(eltReturn, false);
					
				JSONObject xmlJSONObj = XML.toJSONObject(xx.replaceFirst("<attachmentsURIs>", "<attachmentsURIs></attachmentsURIs><attachmentsURIs>"));
			
				response.put("isSuccess", "true");
				mainObj.put("Metadata", xmlJSONObj.toString().replace("[\"\",","[ "));

				
				
	
			}

		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
			WsUtils.insertToWSLogsRes(id, e.getMessage(), "FAILED","addAttachmentFilePart");

		} finally {
			DBUtil.close(db);
			CurrentESSession.dispose();

		}
		WsUtils.insertToWSLogsRes(id, mainObj.toString(), "SUCCESS","addAttachmentFilePart");

		return mainObj.toString();
	}

	@POST
	@Path("addVersionFilePart")
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	// @Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
//	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public String addVersionFilePart(@FormDataParam("file") FormDataBodyPart bodyPart,
			@FormDataParam("sProfileURI") String sProfileURI, @HeaderParam("Token") String Token, @Context HttpServletRequest request) throws Exception {

		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");

		String usercode = "";
		WsUtils wsUtils = new WsUtils();
		try {
			ESACommons esaCommons = new ESACommons();

			usercode = WsUtils.validateToken(Token, response);

			if (StringUtils.isEmpty(usercode)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Invalid Token.Please generate a new token");
				mainObj.put("response", response);
			} else {
				
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_WEBSERVICE, ESSession.RUNMODE_INTERACTIVE,
						request.getSession());
				CurrentESSession.set(ess);
				CurrentESSession.loadUserInfo(usercode);

				BodyPartEntity bodyPartEntity = (BodyPartEntity) bodyPart.getEntity();
				String fileName = bodyPart.getContentDisposition().getFileName();

				byte[] bytes = IOUtils.toByteArray(bodyPartEntity.getInputStream());

				String fileStr = Base64.getEncoder().encodeToString(bytes);

				Element eltReturn = wsUtils.JDOMAddVersionBase64(sProfileURI, fileStr, fileName, "", usercode);
				JSONObject xmlJSONObj = XML.toJSONObject(esaCommons.jdomToXmlString(eltReturn, false));

				response.put("isSuccess", "true");
				mainObj.put("Metadata", xmlJSONObj.toString());
			}

		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.close(db);
			CurrentESSession.dispose();

		}
		return mainObj.toString();
	}

	@POST
	@Path("AddVersionBase64")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public String addVersionBase64(Attachment att, @HeaderParam("Token") String Token, @Context HttpServletRequest request) throws Exception {

		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");

		String usercode = "";
		WsUtils wsUtils = new WsUtils();
		try {
			ESACommons esaCommons = new ESACommons();

			usercode = WsUtils.validateToken(Token, response);

			if (StringUtils.isEmpty(usercode)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Invalid Token.Please generate a new token");
				mainObj.put("response", response);
			} else {
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_WEBSERVICE, ESSession.RUNMODE_INTERACTIVE,
						request.getSession());
				CurrentESSession.set(ess);
				CurrentESSession.loadUserInfo(usercode);

				Element eltReturn = wsUtils.JDOMAddVersionBase64(att.getsProfileURI(), att.getsBase64Content(),
						att.getsDocName(), att.getsDescription(), usercode);
				JSONObject xmlJSONObj = XML.toJSONObject(esaCommons.jdomToXmlString(eltReturn, false));

				response.put("isSuccess", "true");
				mainObj.put("Metadata", xmlJSONObj.toString());
			}

		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.close(db);
			CurrentESSession.dispose();

		}
		return mainObj.toString();
	}

	@POST
	@Path("DeleteAttachment")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public String deleteAttachment(@QueryParam("sProfileURI") String sProfileURI, @HeaderParam("Token") String Token, @Context HttpServletRequest request)
			throws Exception {

		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");

		String usercode = "";
		WsUtils wsUtils = new WsUtils();
		try {
			ESACommons esaCommons = new ESACommons();

			usercode = WsUtils.validateToken(Token, response);

			if (StringUtils.isEmpty(usercode)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Invalid Token.Please generate a new token");
				mainObj.put("response", response);
			} else {
				
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_WEBSERVICE, ESSession.RUNMODE_INTERACTIVE,
						request.getSession());
				CurrentESSession.set(ess);
				CurrentESSession.loadUserInfo(usercode);
				Element eltReturn = wsUtils.JDOMdeleteAttachment(sProfileURI, usercode);
				JSONObject xmlJSONObj = XML.toJSONObject(esaCommons.jdomToXmlString(eltReturn, false));

				response.put("isSuccess", "true");
				mainObj.put("Metadata", xmlJSONObj.toString());
			}

		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.close(db);
			CurrentESSession.dispose();

		}
		return mainObj.toString();
	}

	@POST
	@Path("DeleteRecord")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public String deleteRecord(@QueryParam("sProfileURI") String sProfileURI, @HeaderParam("Token") String Token, @Context HttpServletRequest request)
			throws Exception {

		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");

		String usercode = "";
		WsUtils wsUtils = new WsUtils();
		try {
			ESACommons esaCommons = new ESACommons();

			usercode = WsUtils.validateToken(Token, response);

			if (StringUtils.isEmpty(usercode)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Invalid Token.Please generate a new token");
				mainObj.put("response", response);
			} else {
				
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_WEBSERVICE, ESSession.RUNMODE_INTERACTIVE,
						request.getSession());
				CurrentESSession.set(ess);
				CurrentESSession.loadUserInfo(usercode);

				HashMap<String, String> validationResp = WsValidator.validateDeleteRecord(sProfileURI);

				if (validationResp.get("isSuccess").equals("false")) {
					mainObj.put("response", validationResp);
					return mainObj.toString();
				}

				Element eltReturn = wsUtils.JDOMdeleteRecord(sProfileURI, usercode);
				JSONObject xmlJSONObj = XML.toJSONObject(esaCommons.jdomToXmlString(eltReturn, false));

				response.put("isSuccess", "true");
				mainObj.put("Metadata", xmlJSONObj.toString());
			}

		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.close(db);
			CurrentESSession.dispose();

		}
		return mainObj.toString();
	}

	
	@POST
	@Path("GetAttachmentBase64S")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public String getAttachmentBase64S(@QueryParam("sProfileURI") String sProfileURI, @HeaderParam("Token") String Token, @Context HttpServletRequest request)
			throws Exception {
		System.out.println("GetAttachmentBase64S -- start -- sProfileURI:"+sProfileURI);

		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");

		String usercode = "";
		WsUtils wsUtils = new WsUtils();
		String id = "";
		try {
			ESACommons esaCommons = new ESACommons();

			usercode = WsUtils.validateToken(Token, response);
			   id = WsUtils.insertToWSLogsReq("GetAttachmentBase64S", usercode,sProfileURI,"",sProfileURI,"")	;

			if (StringUtils.isEmpty(usercode)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Invalid Token.Please generate a new token");
				mainObj.put("response", response);
			}else if (StringUtils.isEmpty(sProfileURI)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "sProfileURI cannot be null");
				mainObj.put("response", response);
			} else {
				
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_WEBSERVICE, ESSession.RUNMODE_INTERACTIVE,
						request.getSession());
				CurrentESSession.set(ess);
				CurrentESSession.loadUserInfo(usercode);
				Element eltReturn = wsUtils.JDOMgetAttachmentBase64(sProfileURI, usercode,id);
				JSONObject xmlJSONObj = XML.toJSONObject(esaCommons.jdomToXmlString(eltReturn, false));

				response.put("isSuccess", "true");
				mainObj.put("Metadata", xmlJSONObj.toString());
			}

		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("GetAttachmentBase64S -- sProfileURI:"+sProfileURI+" -- Error occured when trying to Retrieve Data " + e.getMessage());
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
			wsUtils.insertToWSLogsRes(id, e.getMessage(), "FAILED","GetAttachmentBase64S");

		} finally {
			DBUtil.close(db);
			CurrentESSession.dispose();

		}
		wsUtils.insertToWSLogsRes(id, "SUCCESS", "SUCCESS","GetAttachmentBase64S");
		return mainObj.toString();
	}
	
	
	@POST
	@Path("GetAttachmentBase64")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public Response getAttachmentBase64(@QueryParam("sProfileURI") String sProfileURI, @HeaderParam("Token") String Token, @Context HttpServletRequest request)
			throws Exception {
		System.out.println("GetAttachmentBase64 -- start -- sProfileURI:"+sProfileURI);

		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");

		String usercode = "";
		WsUtils wsUtils = new WsUtils();
		String id = "";
		try {
			ESACommons esaCommons = new ESACommons();

			usercode = WsUtils.validateToken(Token, response);
			   id = WsUtils.insertToWSLogsReq("GetAttachmentBase64", usercode,sProfileURI,"",sProfileURI,"")	;

			if (StringUtils.isEmpty(usercode)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Invalid Token.Please generate a new token");
				mainObj.put("response", response);
			} else if (StringUtils.isEmpty(sProfileURI)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "sProfileURI cannot be null");
				mainObj.put("response", response);
			}else {
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_WEBSERVICE, ESSession.RUNMODE_INTERACTIVE,
						request.getSession());
				CurrentESSession.set(ess);
				CurrentESSession.loadUserInfo(usercode);
//				Element eltReturn = wsUtils.JDOMgetAttachmentBase64(sProfileURI, usercode);
//				JSONObject xmlJSONObj = XML.toJSONObject(esaCommons.jdomToXmlString(eltReturn, false));
//				
				
				ESDocAPI docAPI = new ESDocAPI(sProfileURI);
				File attachment = docAPI.getFile();
				 String ext = FilenameUtils.getExtension(attachment.getAbsolutePath()) ;
				 if(ext == null  || ext.trim().equalsIgnoreCase("")){
					 ext ="pdf";
				 }
				 ext=new String(".").concat(ext);
				
				TmpFile tmpfile = TmpFile.createNew(FilenameUtils.getBaseName(attachment.getName()), ext, true);
				FileUtils.copyFile(attachment, tmpfile.getFileObject());
				
				String ip 		= InetAddress.getLocalHost().getHostAddress();
				
				int port;
				String ctxtPath;
				ip 				= InetAddress.getLocalHost().getHostAddress();
				port 			= request.getServerPort();
				ctxtPath 		= request.getContextPath();
		//		String tmpUrl 	= "https://dms.momra.gov.sa/tmp/"+ tmpfile.getFileObject().getName();

				
				String DMSAppLink = clsStaticData.getParamString("DMSAppLink");
				
				String tmpUrl 	= "http://" + ip + ":" + port + "" + ctxtPath + "/tmp/"+ tmpfile.getFileObject().getName();

				
				if (StringUtils.isNotBlank(DMSAppLink)) {
					  tmpUrl 	= DMSAppLink+ "" + ctxtPath + "/tmp/"+ tmpfile.getFileObject().getName();

				}
				
				JSONObject attachmentObj = new JSONObject();
				attachmentObj.put("url", tmpUrl);
				
				response.put("isSuccess", "true");
				//mainObj.put("Metadata", xmlJSONObj.toString());
				mainObj.put("Attachment", attachmentObj);
			}

		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("GetAttachmentBase64  -- sProfileURI:"+sProfileURI+"-- Error occured when trying to Retrieve Data " + e.getMessage());

			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
			wsUtils.insertToWSLogsRes(id, e.getMessage(), "FAILED","GetAttachmentBase64");

		} finally {
			DBUtil.close(db);
			CurrentESSession.dispose();

		}
		wsUtils.insertToWSLogsRes(id,  "SUCCESS", "SUCCESS","GetAttachmentBase64");

	    return Response.ok(mainObj.toString(), MediaType.TEXT_PLAIN).build();
	}

	@POST
	@Path("GetRecord")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public String getRecord(@QueryParam("sProfileURI") String sProfileURI, @HeaderParam("Token") String Token, @Context HttpServletRequest request)
			throws Exception {

		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");

		String usercode = "";
		WsUtils wsUtils = new WsUtils();
		try {
			ESACommons esaCommons = new ESACommons();

			usercode = WsUtils.validateToken(Token, response);

			if (StringUtils.isEmpty(usercode)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Invalid Token.Please generate a new token");
				mainObj.put("response", response);
			} else {
				
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_WEBSERVICE, ESSession.RUNMODE_INTERACTIVE,
						request.getSession());
				CurrentESSession.set(ess);
				CurrentESSession.loadUserInfo(usercode);

				HashMap<String, String> validationResp = WsValidator.validateGetRecord(sProfileURI);

				if (validationResp.get("isSuccess").equals("false")) {
					mainObj.put("response", validationResp);
					return mainObj.toString();
				}

				Element eltReturn = wsUtils.JDOMGetRecord(sProfileURI, usercode);
				JSONObject xmlJSONObj = XML.toJSONObject(esaCommons.jdomToXmlString(eltReturn, false));

				response.put("isSuccess", "true");
				mainObj.put("Metadata", xmlJSONObj.toString());
			}

		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.close(db);
			CurrentESSession.dispose();

		}
		return mainObj.toString();
	}

	@POST
	@Path("ModifyRecord")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public String modifyRecord(RecordAndAttachObj recordAndAttachObj, @HeaderParam("Token") String Token, @Context HttpServletRequest request)
			throws Exception {

		DBUtil db = null;
		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");

		String usercode = "";
		WsUtils wsUtils = new WsUtils();
		try {
			ESACommons esaCommons = new ESACommons();

			usercode = WsUtils.validateToken(Token, response);

			if (StringUtils.isEmpty(usercode)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Invalid Token.Please generate a new token");
				mainObj.put("response", response);
			} else {
				
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_WEBSERVICE, ESSession.RUNMODE_INTERACTIVE,
						request.getSession());
				CurrentESSession.set(ess);
				CurrentESSession.loadUserInfo(usercode);

				HashMap<String, String> validationResp = WsValidator.validateModifyRecord(recordAndAttachObj);

				if (validationResp.get("isSuccess").equals("false")) {
					mainObj.put("response", validationResp);
					return mainObj.toString();
				}
 
				  Gson gson 	= new GsonBuilder().serializeNulls().create();
				 	Attributes  attributeswwww  =recordAndAttachObj.getsJsonAttributes();
			 	 	  String jsones = gson.toJson(attributeswwww);
			        JSONObject jsoned = new JSONObject(jsones);
			 		String xmlAttributes = XML.toString(jsoned);

				Element eltReturn = wsUtils.JDOMModifyRecord(recordAndAttachObj.getsProfileURI(), xmlAttributes,
						usercode);
				JSONObject xmlJSONObj = XML.toJSONObject(esaCommons.jdomToXmlString(eltReturn, false));

				response.put("isSuccess", "true");
				mainObj.put("Metadata", xmlJSONObj.toString());
			}

		} catch (Exception e) {
			e.printStackTrace();
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
		} finally {
			DBUtil.close(db);
			CurrentESSession.dispose();

		}
		return mainObj.toString();
	}
	
	
	
	
	@POST
	@Path("getRecordsByFieldsSearch")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public String getRecordsByFieldsSearch (RecordAndAttachObj recordSearchObj, @HeaderParam("Token") String Token, @Context HttpServletRequest request)
			throws Exception {

 		JSONObject mainObj = new JSONObject();
		JSONObject response = new JSONObject();
		mainObj.put("response", response);
		response.put("isSuccess", "true");

		String usercode = "";
		WsUtils wsUtils = new WsUtils();
		 String id = WsUtils.insertToWSLogsReq("getRecordsByFieldsSearch", usercode,recordSearchObj.getCriteria().replaceAll("'", ""),recordSearchObj.getsNodeId(),recordSearchObj.getsProfileURI(),"")	;

		try {

			ESACommons esaCommons = new ESACommons();

			usercode = WsUtils.validateToken(Token, response);

			if (StringUtils.isEmpty(usercode)) {
				response.put("isSuccess", "false");
				response.put("errorDescription", "Invalid Token.Please generate a new token");
				mainObj.put("response", response);
			} else {
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_WEBSERVICE, ESSession.RUNMODE_INTERACTIVE,
						request.getSession());
				CurrentESSession.set(ess);
				CurrentESSession.loadUserInfo(usercode);
				HashMap<String, String> validationResp = WsValidator.validategetRecordsByFieldsSearch(recordSearchObj);

				if (validationResp.get("isSuccess").equals("false")) {
					mainObj.put("response", validationResp);
					wsUtils.insertToWSLogsRes(id, mainObj.toString(), "FAILED","getRecordsByFieldsSearch");
					return mainObj.toString();
				}

				Element eltReturn = wsUtils.JDOMgetrecordsByFieldsSearch(recordSearchObj,id);

				JSONObject xmlJSONObj = XML.toJSONObject(esaCommons.jdomToXmlString(eltReturn, false));

				response.put("isSuccess", "true");
				mainObj.put("Metadata", xmlJSONObj.toString());
			}

		} catch (Exception e) {
			e.printStackTrace();
			
			System.out.println(" -- getRecordsByFieldsSearch -- Error occured when trying to Retrieve Data");
			System.out.println(" -- recordSearchObj.getCriteria() :  " + recordSearchObj.getCriteria());
			System.out.println(" -- recordSearchObj.getsNodeId() :  " + recordSearchObj.getsNodeId());
			System.out.println(" -- recordSearchObj.getsProfileURI() :  " + recordSearchObj.getsProfileURI());
			System.out.println(" -- ERROR -- : " + e.getMessage() );

			
			
			response.put("isSuccess", "false");
			response.put("errorDescription", "Error occured when trying to Retrieve Data");
			wsUtils.insertToWSLogsRes(id, e.getMessage(), "FAILED","getRecordsByFieldsSearch");

		}finally {
			CurrentESSession.dispose();

		}
		wsUtils.insertToWSLogsRes(id, "SUCCESS", "SUCCESS","getRecordsByFieldsSearch");
		return mainObj.toString();
	}
}
