package ects.srv.util;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileUploadException;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.json.JSONException;
import org.json.JSONObject;

import ects.srv.audit.Audit;
import es.cls.core.HashtableParams;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.CTSConnectorActions;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.CTSConfig;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.config.Configuration;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.doc.ESDocParams;
import es.cls.services.CTSCService;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.srv.core.ESServlet;

/**
 * Servlet implementation class FileUploadServlet
 */

public class FileUploadServlet extends ESServlet {

	private static final long serialVersionUID = 1L;

	// location to store file uploaded
	private static final String UPLOAD_DIRECTORY = "tmp";

	// upload settings
	private static final int MEMORY_THRESHOLD = 1024 * 1024 * 3; // 3MB
	private static final int MAX_FILE_SIZE = getUploadMaxSize();// 1024 * 1024 * 1000; // 40MB
	private static final int MAX_REQUEST_SIZE = getUploadMaxSize();// 1024 * 1024 * 1000; // 50MB

	/**
	 * Upon receiving file upload submission, parses the request to read upload data
	 * and saves the file on disk.
	 * 
	 * @throws IOException
	 */
	public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
		System.out.println("FileUploadServlet - Starting...." + Calendar.getInstance().getTimeInMillis());

		clsParams params = null;
		DiskFileItemFactory factory = new DiskFileItemFactory();
		// sets memory threshold - beyond which files are stored in disk
		factory.setSizeThreshold(MEMORY_THRESHOLD);
		// sets temporary location to store files
		factory.setRepository(new File(System.getProperty("java.io.tmpdir")));
		ServletFileUpload upload = new ServletFileUpload(factory);
		// sets maximum size of upload file
		upload.setFileSizeMax(MAX_FILE_SIZE);
		// sets maximum size of request (include file + form data)
		upload.setSizeMax(MAX_REQUEST_SIZE);

		List<FileItem> formItems = null;
		try {
			formItems = upload.parseRequest(request);
		} catch (FileUploadException e2) {
			// TODO Auto-generated catch block
			e2.printStackTrace();
		}
		params = new clsParams(request, response, getServletContext());
		if (params != null && params.checkTemplate() && params.initParams() && params.checkParams()) {

			// checks if the request actually contains upload file
			if (!ServletFileUpload.isMultipartContent(request)) {
				// if not, we stop here
				PrintWriter writer = response.getWriter();
				writer.println("Error: Form must has enctype=multipart/form-data.");
				writer.flush();
				return;
			}

			String token = "";
			String folderName = "";
			String folderId = "";
			String AttId = "";
			String Reupload = "";
			String DocIdTask = "";
			String transferId = "";
			String delegatedUserGctId = "";
			String fromWhere = "";
			String roleName = "";
			String documentCategory = "";
			String archiveConfirm = "";
			String attachmentCategory = "";
			String privacyId = "";

			// token = request.getParameter("token");
			// folderName = request.getParameter("folderId");
			// folderId = request.getParameter("documentId");
			// AttId = request.getParameter("AttId");
			// Reupload = request.getParameter("Reupload");
			// DocIdTask = request.getParameter("DocumentIdTask");
			// transferId = request.getParameter("TransferId");
			// delegatedUserGctId = request.getParameter("delegatedUserGctId");
			// fromWhere = request.getParameter("fromWhere");
			// roleName = request.getParameter("departmentInput");
			// documentCategory=request.getParameter("documentCategory");
			// archiveConfirm = request.getParameter("archiveConfirm");
			// privacyId = request.getParameter("privacyId");
			//
			// token = params.getRequestParam("token" , "");
			// folderName = params.getRequestParam("folderId" , "");
			// folderId = params.getRequestParam("documentId" , "");
			// AttId = params.getRequestParam("AttId" , "");
			// Reupload = params.getRequestParam("Reupload" , "");
			// DocIdTask = params.getRequestParam("DocumentIdTask" , "");
			// transferId = params.getRequestParam("TransferId" , "");
			// delegatedUserGctId = params.getRequestParam("delegatedUserGctId" , "");
			// fromWhere = params.getRequestParam("fromWhere" , "");
			// roleName = params.getRequestParam("departmentInput" , "");
			// documentCategory=params.getRequestParam("documentCategory" , "");
			// archiveConfirm = params.getRequestParam("archiveConfirm" , "");
			// privacyId = params.getRequestParam("privacyId" , "");

			String uploadPath = getServletContext().getRealPath("") + File.separator + UPLOAD_DIRECTORY
					+ File.separator;

			org.json.JSONObject jsonRet = new org.json.JSONObject();

			String sUserCodedd = CurrentESSession.getUserCode();
			// sUserCodedd=CurrentESSession.getAttributeString("ctsuser", "ds");

			// // configures upload settings
			// DiskFileItemFactory factory = new DiskFileItemFactory();
			// // sets memory threshold - beyond which files are stored in disk
			// factory.setSizeThreshold(MEMORY_THRESHOLD);
			// // sets temporary location to store files
			// factory.setRepository(new File(System.getProperty("java.io.tmpdir")));
			//
			// ServletFileUpload upload = new ServletFileUpload(factory);

			// sets maximum size of upload file
			// upload.setFileSizeMax(MAX_FILE_SIZE);

			// sets maximum size of request (include file + form data)
			// upload.setSizeMax(MAX_REQUEST_SIZE);

			File f = null;
			String fileEx = null;
			String filename = null;
			try {
				// List<FileItem> formItems = upload.parseRequest(request);
				if (formItems != null && formItems.size() > 0) {
					// iterates over form's fields
					for (FileItem item : formItems) {
						// processes only fields that are not form fields
						if (!item.isFormField()) {
							String fileName = new File(item.getName()).getName();
							fileEx = fileName.substring(fileName.lastIndexOf("."));

							String contentType = item.getContentType();

							AllowedFileContentTypes allowedFileContentTypes = new AllowedFileContentTypes(contentType);

							/*
							 * if (fileName.split("\\.").length > 2 && !fileEx.equalsIgnoreCase(".enc")) {
							 * System.out.println("Double Extension Not allowed");
							 * response.setStatus(HttpServletResponse.SC_FORBIDDEN); return; } else
							 */
								if (allowedFileContentTypes.isInvalid() && !fileEx.equalsIgnoreCase(".enc")) {
								System.out.println("allowedFileContentTypes.isInvalid() ==");
								response.setStatus(HttpServletResponse.SC_FORBIDDEN);
								return;
							}

							String roleId = CurrentESSession.getAttributeString("ctsDepartmentID", "");
							String ctsUserId = CurrentESSession.getAttributeString("ctsUserId", "");
							String random5Digts = UUID.randomUUID().toString().substring(0, 5);
							random5Digts = random5Digts.replaceAll("[a-zA-Z]", "0");
							fileName = roleId + "_" + ctsUserId + "_" + random5Digts + fileEx;
							String filePath = uploadPath + File.separator + fileName;
							f = new File(filePath);
							filename = f.getName();
							item.write(f);
						} else {
							if ("token".equalsIgnoreCase(item.getFieldName()))
								token = item.getString();
							else if ("folderId".equalsIgnoreCase(item.getFieldName()))
								folderName = item.getString();
							else if ("documentId".equalsIgnoreCase(item.getFieldName()))
								folderId = item.getString();
							else if ("AttId".equalsIgnoreCase(item.getFieldName()))
								AttId = item.getString();
							else if ("Reupload".equalsIgnoreCase(item.getFieldName()))
								Reupload = item.getString();
							else if ("DocumentIdTask".equalsIgnoreCase(item.getFieldName()))
								DocIdTask = item.getString();
							else if ("TransferId".equalsIgnoreCase(item.getFieldName()))
								transferId = item.getString();
							else if ("delegatedUserGctId".equalsIgnoreCase(item.getFieldName()))
								delegatedUserGctId = item.getString();
							else if ("fromWhere".equalsIgnoreCase(item.getFieldName()))
								fromWhere = item.getString();
							else if ("departmentInput".equalsIgnoreCase(item.getFieldName()))
								roleName = item.getString();
							else if ("archiveConfirm".equalsIgnoreCase(item.getFieldName()))
								archiveConfirm = item.getString();
							else if ("documentCategory".equalsIgnoreCase(item.getFieldName()))
								documentCategory = item.getString();
							else if ("attachmentCategory".equalsIgnoreCase(item.getFieldName()))
								attachmentCategory = item.getString();
							else if ("privacyId".equalsIgnoreCase(item.getFieldName()))
								privacyId = item.getString();
						}
					}
					String attachtype;
					if (folderName.equalsIgnoreCase("1S")) {
						//gazar
						int attachNum = SqlTool.selectOneInteger("CTS", "SELECT COUNT(*) FROM CTS_ATTACHMENT WHERE FOLDER_ID = " + folderId + " AND TAG = '1S' AND DELETED_DATE IS NULL AND DELETED_BY IS NULL");
						if(attachNum > 0) {
							jsonRet.put("isOriginalMailEmpty", "false");
							processJsonO(jsonRet, response);
							return;
						}
						
						attachtype = "C";
					} else {
						attachtype = "A";
					}
				}
			} catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
			}

			String attachtype;
			if (folderName.equalsIgnoreCase("1S")) {
				attachtype = "C";
			} else {
				attachtype = "A";
			}

			String branchName = (String) CurrentESSession.getAttribute("P_BRANCH_NAME");
			String nameAR = (String) CurrentESSession.getAttribute("ctsDepartment_ar");
			// String bName = CurrentCTSPreferences.getc ;

			// System.out.println("bName :: : : : : "+branchName);
			try {
				// check if the document is private before uploading
				// if(privacyId != null && !privacyId.isEmpty() && Integer.valueOf(privacyId) ==
				// 4) {
				// jsonRet.put("CreateFromFile", "false");
				// jsonRet.put("isPrivateDocument", "true");
				// processJsonO(jsonRet,response);
				// return;
				// }
				// MBA make it client side
				// if(folderName.equalsIgnoreCase("1S") && !isOriginalMailEmpty(folderId)) {
				//
				// String createdByDept = SqlTool.selectOneString("CTS", "select decode(type,
				// 'Incoming', target, source) as created_by_dept from csfolder where dkey = " +
				// folderId);
				// String currentDept =
				// CurrentESSession.getAttributeString(CurrentCTSPreferences.P_CTSDEPARTMENT_ID,
				// "");
				// boolean isOwner = (createdByDept != null &&
				// createdByDept.equalsIgnoreCase(currentDept));
				// boolean hasRightsAddMoreOrginAttach = isOwner;
				// if(!hasRightsAddMoreOrginAttach)
				// {
				// jsonRet.put("isOriginalMailEmpty", "false");
				// processJsonO(jsonRet,response);
				// return;
				// }
				// }

				// String filename =null;
				SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy_HH:mm:ss");
				Date date = new Date();
				// filename =branchName +"-" + roleName+"-"+formatter.format(date);
				// StringBuilder strBuilder = new StringBuilder();

				// strBuilder.append(branchName);
				// strBuilder.append("_");
				// strBuilder.append(nameAR);
				// strBuilder.append("_");
				// strBuilder.append(formatter.format(date));

				// filename = strBuilder.toString().replaceAll("\\s+","_") ;

				ESDocParams esParams = new ESDocParams(f);
				if ((folderId.length() == 0) && (!DocIdTask.equalsIgnoreCase(""))) {
					String result;
					result = Correspondence.NewCorrespondenceByTemplate(token, "Outgoing", transferId,
							delegatedUserGctId);

					folderName = "1S";
					attachtype = "C";
					Attachment attach = new Attachment();
					// String referenceNumber = SqlTool.selectOneString("CTS", "SELECT TRANSFER_ID
					// FROM CSFOLDER WHERE SOURCE = '" + source + "' AND EXTERNAL_REFERENCE = '" +
					// externalReference + "' AND EXTERNAL_REF_DATE = '" + externalReferenceDate +
					// "'");
					FolderTransfer ft = new FolderTransfer().getFolderTransferFromDocIdWithCreated(result);
					String transId = ft.getStringAttribute("TRANSFER_ID", "");
					attach.addFile(token, folderName, filename, result, esParams, attachtype, Boolean.valueOf(false),
							attachmentCategory, transferId);
					jsonRet.put("CreateFromFile", "OutgoingFromIncByFile");
					jsonRet.put("TransferId", transId);
					
					processJsonO(jsonRet, response);
					return;
				}
				if ((folderId.length() != 0) && (DocIdTask != null && DocIdTask.equalsIgnoreCase("fromInbox"))) {
					String result = "";
					if ("Internal".equals(fromWhere)) {
						result = Correspondence.NewCorrespondenceByTemplate(token, "Outgoing", transferId,
								delegatedUserGctId, fromWhere);
					} else {
						result = Correspondence.NewCorrespondenceByTemplate(token, "Outgoing", transferId,
								delegatedUserGctId);
					}
					folderName = "1S";
					attachtype = "C";
					Attachment attach = new Attachment();

					Transfer transfer = new Transfer(transferId);
					if (archiveConfirm.equalsIgnoreCase("true")) {
						transfer.changeStatus("Closed", "Create Outgoing From Incoming", token);
					}
					if (Correspondence.completeMainCorrespondence(transfer.getFolderID())) {
						CTSMail.sendMailForComplete(transferId);
					}
					FolderTransfer ft = new FolderTransfer().getFolderTransferFromDocIdWithCreated(result);
					String transId = ft.getStringAttribute("TRANSFER_ID", "");
					attach.addFile(token, folderName, filename, result, esParams, attachtype, Boolean.valueOf(false),
							attachmentCategory, transferId);
					jsonRet.put("CreateFromFile", "true");
					jsonRet.put("TransferId", transId);
					jsonRet.put("documentID", result);
					String language = CurrentESSession.getPreferedUserLanguage().toUpperCase();
					jsonRet.put("FolderView", "CSFOLDER_OUTGOING_" + language);
					processJsonO(jsonRet, response);
					return;
				}
				if (Reupload != null && Reupload.equalsIgnoreCase("true")) {
					Attachment attach = new Attachment(AttId);
					attach.reuploadFile(filename, esParams);
					CTSConnectorActions.callAuditTrail(folderId, transferId, filename, "", "SEND", "reuploaddocument");
					processJsonO(jsonRet, response);
				} else if (folderId.contains(",")) {
					String[] ids = folderId.split(",");
					jsonRet.put("CreateFromFile", "false");
					for (int i = 0; i < ids.length; i++) {
						Attachment attach = new Attachment();
						attach.addFile(token, folderName, filename, ids[i], esParams, attachtype,
								Boolean.valueOf(false), attachmentCategory, transferId);
					}
					processJsonO(jsonRet, response);
				} else {
					if ((folderId.length() == 0) && (DocIdTask.equalsIgnoreCase(""))) {
						jsonRet = cmd_createdocumentwithfile(token, documentCategory, delegatedUserGctId, transferId,
								folderId, response);
						folderName = "1S";
						attachtype = "C";
						jsonRet.put("CreateFromFile", "true");
						folderId = jsonRet.getString("documentID");
					} else {
						jsonRet.put("CreateFromFile", "false");
					}
					Attachment attach = new Attachment();
					attach.addFile(token, folderName, filename, folderId, esParams, attachtype, Boolean.valueOf(false),
							attachmentCategory, transferId);
					// CTSConnectorActions.callAuditTrail(folderId, transferId, filename, "",
					// "ADDATTACHMENT", "attachdocument");

					String documentId = SqlTool.selectOneString("dPortal",
							"SELECT max(dkey) as DKEY FROM CSDOCS WHERE RECORDKEY='" + attach.getID()
									+ "' and tablename = 'CTS_ATTACHMENT' ");
					/* start >> for Audit **/

					String ip = request.getRemoteAddr();
					String machineName = request.getRemoteHost();

					String userCode = (String) request.getSession().getAttribute("ctsActiveUser");
					String userKey = (String) request.getSession().getAttribute("ctsUserId");
					String department = (String) request.getSession().getAttribute("ctsDepartment");

					BlockingQueue<Audit> queue = (BlockingQueue<Audit>) request.getServletContext()
							.getAttribute("auditQueue");
					String comment = "{FileName:" + filename + " , FolderName:" + folderName + " , AttachType:"
							+ attachtype + " , AttachmentCategory:" + attachmentCategory + "}";
					queue.put(Audit.getAudit(folderId, transferId, "ADDATTACHMENT", userCode, userKey, department,
							comment, ip, machineName));

					/* End audit **/

					jsonRet.put("attachmentID", attach.getID());
					jsonRet.put("documentID", documentId);
					jsonRet.put("error", "");
				}
			} catch (Exception e) {
				try {
					jsonRet.put("error", e.getMessage());
				} catch (JSONException e1) {
					e1.printStackTrace();
				}
				e.printStackTrace();
			} finally {
				if (params != null)
					params.close();
			}
			processJsonO(jsonRet, response);
		}
	}

	public org.json.JSONObject cmd_createdocumentwithfile(String token, String documentCategory,
			String delegatedUserGctId, String transferId, String folderId, HttpServletResponse response)
			throws Exception {

		org.json.JSONObject jsonRet = null;
		try {
			jsonRet = new org.json.JSONObject();
			List<ESDocParams> lstuploadedfiles = new ArrayList();
			Configuration conf = CTSConfig.getConfigurationForAuser(new HashtableParams(),
					CurrentESSession.getUserCode());
			String itemtablebame = conf.getNode(documentCategory).getAttributes().getString("DETAILS_TABLE");
			String folderView = conf.getNode(documentCategory).getAttributes().getString("folderView", "CSFOLDER");
			if ((itemtablebame == null) || (itemtablebame.length() == 0)) {
				itemtablebame = "OTHERS";
			}
			CTSCService service = (CTSCService) clsStaticData.getService("ctsc");
			ESURI dest = URISolver.resolve(ESDB.toURI(service.getDBName(), itemtablebame, ""));
			HashMap<String, Object> htfolderdata = new HashMap();
			htfolderdata.put("TYPE", documentCategory);

			String roleName = CurrentCTSPreferences.getUserDepartement();
			RoleAPI rapi = new RoleAPI(roleName);
			String orgId = String.valueOf(rapi.getRole().getRoleID());
			if ((orgId != null) && (orgId.length() > 0)) {
				if (documentCategory.equalsIgnoreCase("incoming")) {
					htfolderdata.put("TARGET_NAME", roleName);
					htfolderdata.put("TARGET", orgId);
				} else if (documentCategory.equalsIgnoreCase("outgoing")) {
					htfolderdata.put("SOURCE_NAME", roleName);
					htfolderdata.put("SOURCE", orgId);
				} else {
					htfolderdata.put("SOURCE", orgId);
					htfolderdata.put("SOURCE_NAME", roleName);
				}
				if ((delegatedUserGctId != "0") && (delegatedUserGctId != "")) {
					htfolderdata.put("DELEGATE_FOR", delegatedUserGctId);
				}
				Calendar cal = Calendar.getInstance();
				SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
				String gregorianDate = dateFormat.format(cal.getTime());
				String hijriDate = CTSUtilities.convertDateToHijri(gregorianDate);
				htfolderdata.put("CREATION_DATE", gregorianDate);
				htfolderdata.put("CREATION_DATE_HIJRI", hijriDate);

				Correspondence c = new Correspondence(htfolderdata);
				transferId = c.createDraft(dest, htfolderdata,
						(ESDocParams[]) lstuploadedfiles.toArray(new ESDocParams[lstuploadedfiles.size()]), "", "");
				jsonRet.put("FolderId", String.valueOf(c.getId()));
				jsonRet.put("TransferId", transferId);
				jsonRet.put("documentID", String.valueOf(c.getId()));
				jsonRet.put("FolderView", folderView);
				folderId = String.valueOf(c.getId());
				// callAuditTrail(String.valueOf(c.getId()), transferId, "", "",
				// "CREATECORRESPONDENCE", "createcorrespondencebyscanning");

				return jsonRet;
			}
		} catch (Exception e) {
			e.printStackTrace();
			jsonRet.put("Error", e.getMessage());

			processJsonO(jsonRet, response);
		}
		return jsonRet;
	}

	private void processJsonO(JSONObject jsonRet, HttpServletResponse response) throws IOException {
		// TODO Auto-generated method stub
		PrintWriter out = response.getWriter();
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		out.print(jsonRet);
		out.flush();
	}

	private boolean isOriginalMailEmpty(String documentId) {
		try {
			CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
			String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + documentId + "' and TAG = '1S'";
			List<Attachment> att = fct.list(sql);
			if (att.size() == 0) {
				return true;
			}
			return false;
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return false;
	}

	public static int getUploadMaxSize() {

		String UploadMaxSize = clsStaticData.getCoreParamString("UploadMaxSize", "524288000");
		return Integer.valueOf(UploadMaxSize);
	}
}