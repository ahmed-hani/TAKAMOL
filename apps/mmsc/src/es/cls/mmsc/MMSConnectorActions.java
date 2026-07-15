package es.cls.mmsc;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.google.common.base.Strings;
import com.google.gson.Gson;

import ects.cls.bo.correspondence.CorrespondenceBO;
import ects.pdfjs.doc.ESDocAPI;
import es.cls.core.HashtableParams;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.CTSConnectorActions;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.CTSTemplate;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.config.Configuration;
import es.cls.ctsc.objects.model.CTSAction;
import es.cls.ctsc.objects.model.CTSDocumentAttachment;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.ctsc.objects.model.CTSNode;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.data.core.CoreDao;
import es.cls.data.core.CsUserObject;
import es.cls.doc.ESDocParams;
import es.cls.fld.Folder;
import es.cls.mmsc.objects.MMSConfig;
import es.cls.mmsc.objects.model.Agenda;
import es.cls.mmsc.objects.model.Attendance;
import es.cls.mmsc.objects.model.MMSAction;
import es.cls.mmsc.objects.model.MMSFolder;
import es.cls.mmsc.objects.model.MMSGroup;
import es.cls.mmsc.objects.model.MMSGroupDetails;
import es.cls.mmsc.objects.model.MMSMeetingMail;
import es.cls.mmsc.objects.model.MMSNode;
import es.cls.mmsc.objects.model.MMSTransfer;
import es.cls.mmsc.objects.model.MMSUtilities;
import es.cls.mmsc.objects.model.MMSVote;
import es.cls.mmsc.objects.model.MeetingAgendaVote;
import es.cls.services.MMSCService;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;

public class MMSConnectorActions extends CTSConnectorActions{
	private static final String dPortalDBName = "dPortal";
	private static final String ctsDBName = "CTS";
	private MMSCService service;

	public MMSConnectorActions() {
		this.service = ((MMSCService) clsStaticData.getService("mmsc"));
	}
	protected Element buildDefaultRootElement() {
		return new Element("MMSC");
	}
	protected String getFMRoot() {
		return "MMSDOM";
	}	
	public void cmd_usernodes() throws Exception {
		String token = getParamS("token", "");
		processJsonO(new org.json.JSONObject().put("UserNodesResult",
				new CTSNode().getUserNodesMMS(token, MMSUtilities.getTreeStructure(token))));
	}
	public void cmd_changelanguage() throws Exception {
		String lang = getParamS("UserLanguage", "EN");
		CurrentESSession.setAttribute("language1", lang);
		CurrentESSession.setAttribute(CurrentCTSPreferences.P_USERLANGUAGE, lang);
		this.params.setUserLang(lang);
		processJsonO(new org.json.JSONObject());
		CurrentCTSPreferences.process();
	}
	public void cmd_menuitemslist() throws Exception {
		String token = getParamS("token", "");
		processJsonA(new MMSAction().getMenuItemsList(token, MMSUtilities.getTreeStructure(token)));
	}
	public void cmd_createdocumentwithoutfile() throws Exception {
		String token = getParamS("token", "");
		String documentCategory = getParamS("documentCategory", "");
		org.json.JSONObject jsonRet = null;
		String C = getParamS("C", "");
		try {
			jsonRet = new org.json.JSONObject();
			List<ESDocParams> lstuploadedfiles = new ArrayList();
			Configuration conf = MMSConfig.getConfigurationForAuser(new HashtableParams(),
					CurrentESSession.getUserCode());
			String itemtablebame = conf.getNode(documentCategory).getAttributes().getString("DETAILS_TABLE", "OTHERS");
			String folderView = conf.getNode(documentCategory).getAttributes().getString("folderView", "CSFOLDER");
			folderView = folderView.replace("${se.language1}", CurrentESSession.getPreferedUserLanguage());
//			if ((itemtablebame == null) || (itemtablebame.length() == 0)) {
				itemtablebame = "OTHERS";
//			}
			MMSCService  service = (MMSCService ) clsStaticData.getService("mmsc");
			ESURI dest = URISolver.resolve(ESDB.toURI(service.getDBName(), itemtablebame, ""));
			HashMap<String, String> htfolderdata = new HashMap();
			htfolderdata.put("TYPE", documentCategory);

			String roleName = CurrentCTSPreferences.getUserDepartement();
			roleName = "MMSRole";
			RoleAPI rapi = new RoleAPI(roleName);
			String orgId = String.valueOf(rapi.getRole().getRoleID());
			if ((orgId != null) && (orgId.length() > 0)) {
				htfolderdata.put("SOURCE", orgId);
				htfolderdata.put("SOURCE_NAME", roleName);
				Calendar cal = Calendar.getInstance();
				SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
				String gregorianDate = dateFormat.format(cal.getTime());
				String hijriDate = CTSUtilities.convertDateToHijri(gregorianDate);
				htfolderdata.put("CREATION_DATE", gregorianDate);
				htfolderdata.put("CREATION_DATE_HIJRI", hijriDate);
				htfolderdata.put("RECEIVE_DATE_HIJRI", hijriDate);
				htfolderdata.put("BEGIN_TIME", "7:00AM");
				htfolderdata.put("END_TIME", "7:30AM");
				htfolderdata.put("STATUS", "Created");


		        CorrespondenceBO correspondenceManager = new CorrespondenceBO();
				JSONObject documentMetadata = correspondenceManager.createDraftCorrespondence(htfolderdata);
				jsonRet.put("FolderId", documentMetadata.getString("documentId"));
				jsonRet.put("TransferId", documentMetadata.getString("transferId"));
//				Correspondence c = new Correspondence(htfolderdata);
//				String transferid = c.createDraft(dest, htfolderdata,
//						(ESDocParams[]) lstuploadedfiles.toArray(new ESDocParams[lstuploadedfiles.size()]), "", "");
//				jsonRet.put("FolderId", String.valueOf(c.getId()));
//				jsonRet.put("TransferId", String.valueOf(transferid));
				jsonRet.put("FolderView", folderView);
//				callAuditTrail(String.valueOf(c.getId()), transferid, "", "", "CREATECORRESPONDENCE","createcorrespondence");
			}
		} catch (Exception e) {
			e.printStackTrace();
			jsonRet.put("Error", e.getMessage());
		}
		processJsonO(jsonRet);
	}

	public void cmd_createdocumentwithoutfilewithreceivedate() throws Exception {
		String token = getParamS("token", "");
		String documentCategory = getParamS("documentCategory", "");
		String receiveDate=getParamS("receiveDate", "");
		org.json.JSONObject jsonRet = null;
		String C = getParamS("C", "");
		try {
			jsonRet = new org.json.JSONObject();
			List<ESDocParams> lstuploadedfiles = new ArrayList();
			Configuration conf = MMSConfig.getConfigurationForAuser(new HashtableParams(),
					CurrentESSession.getUserCode());
			String itemtablebame = conf.getNode(documentCategory).getAttributes().getString("DETAILS_TABLE", "OTHERS");
			String folderView = conf.getNode(documentCategory).getAttributes().getString("folderView", "CSFOLDER");
			folderView = folderView.replace("${se.language1}", CurrentESSession.getPreferedUserLanguage());
//			if ((itemtablebame == null) || (itemtablebame.length() == 0)) {
				itemtablebame = "OTHERS";
//			}
			MMSCService  service = (MMSCService ) clsStaticData.getService("mmsc");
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
				Calendar cal = Calendar.getInstance();
				SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
				String gregorianDate = dateFormat.format(cal.getTime());
				String hijriDate = CTSUtilities.convertDateToHijri(gregorianDate);
				htfolderdata.put("CREATION_DATE", gregorianDate);
				htfolderdata.put("CREATION_DATE_HIJRI", hijriDate);
				

				SimpleDateFormat dateFormatReceive = new SimpleDateFormat("yyyy-MM-dd");
				Date date = dateFormatReceive.parse(receiveDate);
				gregorianDate = dateFormat.format(date.getTime());
				hijriDate = CTSUtilities.convertDateToHijri(gregorianDate);
				htfolderdata.put("RECEIVE_DATE", gregorianDate);
				htfolderdata.put("RECEIVE_DATE_HIJRI", hijriDate);

				Correspondence c = new Correspondence(htfolderdata);
				
				String transferid = c.createDraft(dest, htfolderdata,
						(ESDocParams[]) lstuploadedfiles.toArray(new ESDocParams[lstuploadedfiles.size()]), "", "");
				jsonRet.put("FolderId", String.valueOf(c.getId()));
				jsonRet.put("TransferId", String.valueOf(transferid));
				jsonRet.put("FolderView", folderView);
				
				SqlTool.execute("CTS", "update csfolder set RECEIVE_DATE = '"+gregorianDate+"' where dkey = '"+String.valueOf(c.getId())+"'");
				callAuditTrail(String.valueOf(c.getId()), transferid, "", "", "CREATECORRESPONDENCE","createcorrespondence");
			}
		} catch (Exception e) {
			e.printStackTrace();
			jsonRet.put("Error", e.getMessage());
		}
		processJsonO(jsonRet);
	}
	public void cmd_fillhiddenvalues() throws Exception {
		String token = getParamS("token", "");
		String nodeId = getParamS("nodeId", "");
		processJsonA(new MMSNode().getHiddenValues(nodeId, MMSUtilities.getTreeStructure(token)));
	}
	public void cmd_getattendancebydocumentid() throws Exception {
		String token = getParamS("token", "");
		int documentId = Integer.parseInt(getParamS("documentId", ""));
		String delegatedId = getParamS("delegatedId", "");
		List<Attendance> attendanceArray = new ArrayList<Attendance>();
		attendanceArray = new Attendance().getAllAttendanceByDocumentId(documentId);
		processJson(new Gson().toJson(attendanceArray));
	}
	public void cmd_addattendance() throws Exception {
		int attendanceId = Integer.parseInt(getParamS("attendanceId", ""));
		int documentId = Integer.parseInt(getParamS("documentId", ""));
		String forGrouping = getParamS("forGrouping", "");
		int attendance = Integer.parseInt(getParamS("attendance", ""));
		int needConfirmation = Integer.parseInt(getParamS("needConfirmation", ""));
		String role = getParamS("role", "");
		int confirmed = 0;
		Attendance attendanceObj = null;
		if(forGrouping.equalsIgnoreCase("true")) {
			MMSGroupDetails groupDetail = new MMSGroupDetails();
			List<MMSGroupDetails> entityList = new ArrayList<MMSGroupDetails>();
			entityList = groupDetail.getGroupDetails(String.valueOf(attendance));
			for(int i=0; i<entityList.size(); i++) {
				if(attendanceId==0){
					attendanceObj = new Attendance(Integer.parseInt(entityList.get(i).getAttribute("ENTITY_ID").toString()), documentId, role, needConfirmation);
					attendanceObj.addAttendance();
				}
			}
			processJson("true");
		}else {
			attendanceObj = new Attendance(attendance, documentId, role, needConfirmation);
			if(attendanceId==0){
				processJson(attendanceObj.addAttendance());
			}else{
				processJson(attendanceObj.editAttendance(attendanceId));
			}
		}
		
	}
	public void cmd_deleteattendance() throws Exception {
		int attendanceId = Integer.parseInt(getParamS("attendanceId", ""));
		Attendance attendance = new Attendance();
		processJson(attendance.deleteAttendance(attendanceId));		
	}
	public void cmd_addagenda() throws Exception {
		int agendaId = Integer.parseInt(getParamS("agendaId", ""));
		String subject = getParamS("subject", "");
		int duration = Integer.parseInt(getParamS("duration", ""));
		int voteId = Integer.parseInt(getParamS("voteId", ""));
		int documentId = Integer.parseInt(getParamS("documentId", ""));
		if(agendaId==0){
			Agenda agenda = new Agenda(subject, duration, voteId, documentId);
			processJson(agenda.addAgenda());
		}else{
			Agenda agenda = new Agenda(subject, duration, voteId, documentId);
			processJson(agenda.editAgneda(agendaId));
		}
		
	}
	public void cmd_getagendabydocumentid() throws Exception {
		String token = getParamS("token", "");
		int documentId = Integer.parseInt(getParamS("documentId", ""));
		String delegatedId = getParamS("delegatedId", "");
		List<Agenda> agendaArray = new ArrayList<Agenda>();
		agendaArray = new Agenda().getAllAgendaByDocumentId(documentId);
		processJson(new Gson().toJson(agendaArray));
	}
	public void cmd_deleteagenda() throws Exception {
		int agendaId = Integer.parseInt(getParamS("agendaId", ""));
		Agenda agenda = new Agenda();

		String createdBy = SqlTool.selectOneString("CTS", "select created_by from csfolder where dkey = (" + 
				"select document_id from meeting_agenda where dkey = '"+agendaId+"') and type = 'Meeting'");
		
		if(createdBy.equalsIgnoreCase(CurrentESSession.getUserCode())) {
			String  itemId = SqlTool.selectOneString("dPortal", "SELECT DKEY FROM CSDOCS "
					+ " WHERE TABLENAME='MEETING_AGENDA' AND RECORDKEY = '"+agendaId+"' "
					+ " AND CURRENT_VERSION = 'true'");
			
			ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+itemId+"");
			docApi.delete(true);
			processJson(agenda.deleteAgneda(agendaId));
		}else {
			processJson("false");
		}		
	}
	public void cmd_transfermeeting() throws Exception{
		JSONObject jsonRet = new JSONObject();
		JSONObject jObj = new JSONObject();
		JSONObject jsonData = new JSONObject();
		JSONArray jsonTransfers = new JSONArray();
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		String transferId  = getParamS("transferId", ""); 
		String recipient = "";
		try {
			Folder folder = new Folder(String.valueOf(documentId));
			Attendance attendance = new Attendance();
			List<Agenda> agendaList = new Agenda().getAllAgendaByDocumentId(documentId);
			int templateVersion = new MMSTransfer().getMaxTemplateVersion(documentId,false);
			if(attendance.hasAttendance(documentId)==true && agendaList.size()>0){
				jsonData.put("document", documentId);
				jsonData.put("parentTransfer", transferId);
				jsonData.put("token", CurrentCTSPreferences.getCtsUserId());
				jsonData.put("delegateUserGctId", "");
				jsonData.put("delegateStructureGctId", "");
				List<Attendance> attendanceList = new ArrayList<Attendance>();
				attendanceList = attendance.getAllAttendanceByDocumentId(documentId);
				String noConfirmationNeededUserId = "";
				String noConfirmationNeededUserCode = "";
				boolean meetingCreatorInAttendance = false;
				for(int i=0;i<attendanceList.size();i++){
					jObj = new JSONObject();
					jObj.put("CCed", "false");
					jObj.put("PublicComment", "");
					jObj.put("Comments", "");
					jObj.put("Purpose", "");
					jObj.put("Priority", "1");
					jObj.put("correspPrivacyLevel", folder.getStringAttribute("PRIVACY"));	
					jObj.put("RecipientIsContact", "true");		
					jObj.put("RecipientGctId", attendanceList.get(i).getUserId());
					jObj.put("RecipientIsGroup", "");
					if(folder.getStringAttribute("FOLDER_DUEDATE")==null){
						jObj.put("TransferDueDate", "");
					}else{
						jObj.put("TransferDueDate", folder.getStringAttribute("FOLDER_DUEDATE"));
					}	
					jsonTransfers.put(jObj);
					jsonData.put("transfers", jsonTransfers);
					if(i==attendanceList.size()-1){
						recipient += attendanceList.get(i).getUserId();
					}else{
						recipient += attendanceList.get(i).getUserId()+",";						
					}
					if(String.valueOf(attendanceList.get(i).getUserId()).equals(CurrentCTSPreferences.getCtsUserId())){
						meetingCreatorInAttendance = true;
					}
					if(attendanceList.get(i).getNeedConfirmation()==0){
						String usercode = CoreDao.getUserByDkey(Long.parseLong(String.valueOf(attendanceList.get(i).getUserId()))).getUsercode();
						noConfirmationNeededUserId += attendanceList.get(i).getUserId()+",";		
						noConfirmationNeededUserCode += "'"+usercode+"',";		
					}
				}
				if(meetingCreatorInAttendance==false){
					jObj = new JSONObject();
					jObj.put("CCed", "false");
					jObj.put("PublicComment", "");
					jObj.put("Comments", "");
					jObj.put("Purpose", "");
					jObj.put("Priority", "1");
					jObj.put("correspPrivacyLevel", folder.getStringAttribute("PRIVACY"));	
					jObj.put("RecipientIsContact", "true");		
					jObj.put("RecipientGctId", CurrentCTSPreferences.getCtsUserId());
					jObj.put("RecipientIsGroup", "");
					if(folder.getStringAttribute("FOLDER_DUEDATE")==null){
						jObj.put("TransferDueDate", "");
					}else{
						jObj.put("TransferDueDate", folder.getStringAttribute("FOLDER_DUEDATE"));
					}
					recipient += ","+CurrentCTSPreferences.getCtsUserId();
					jsonTransfers.put(jObj);
					jsonData.put("transfers", jsonTransfers);
//					noConfirmationNeededUserId += CurrentCTSPreferences.getCtsUserId()+",";		
//					noConfirmationNeededUserCode += "'"+CurrentCTSPreferences.getCtsUser()+"',";	
				}
				SqlTool.execute("CTS", "update csfolder set target = '"+recipient+"' where dkey = '"+documentId+"'");
				jsonRet.put("MultiTransfersWithStringDocumentIdsResult", Transfer.createMultiTransfers(jsonData.toString()));
				SqlTool.execute("CTS", "update cts_transfer set TEMPLATE_VERSION='"+templateVersion+"' where FOLDER_ID = '"+documentId+"' and TRANSFER_STATUS IN ('Inbox')");
				
				if(noConfirmationNeededUserId.length()>0){
					noConfirmationNeededUserId = noConfirmationNeededUserId.substring(0, noConfirmationNeededUserId.length()-1);
					noConfirmationNeededUserCode = noConfirmationNeededUserCode.substring(0, noConfirmationNeededUserCode.length()-1);
					String[] userIds = noConfirmationNeededUserId.split(",");
					int userIndex = 0;
					String query = "select * from cts_transfer WHERE folder_id = "+documentId+" and TRANSFER_TO in ("+noConfirmationNeededUserCode+") and TRANSFER_STATUS = 'Inbox'";
					PreparedStatement ps = null;
					ResultSet rs = null;
					DBUtil dbUtil = null;
					try {
						dbUtil = new DBUtil("CTS");
						ps = dbUtil.getConnection().prepareStatement(query);
						rs = ps.executeQuery();
						while(rs.next()){
							String selectedTransferId = String.valueOf(rs.getInt("DKEY"));
							Transfer transfer = new Transfer(selectedTransferId);
							transfer.changeStatus("Pending", "", userIds[userIndex]);
							
							boolean result = MMSFolder.completeMainMeeting(String.valueOf(documentId));
							userIndex++;
						}
//						JSONObject mailDetail = new MMSMeetingMail().getMeetingMail(String.valueOf(documentId));
//						new CTSMail().sendMeeting(mailDetail);
					} catch (SQLException e) {
						e.printStackTrace();
					} finally {
						try {
							DBUtil.close(dbUtil);
							if (ps != null) {
								ps.close();
							}
							if (rs != null) {
								rs.close();
							}
						} catch (SQLException e) {
							e.printStackTrace();
						}
					}
				}
				//CTSMail.sendMailForTransfer(jsonData.toString());
			}else{
				if(attendance.hasAttendance(documentId)==false){
					jsonRet.put("AttendanceRequired", true);
				}
				if(agendaList.size()==0){
					jsonRet.put("AgendaRequired", true);
				}
			}
//			callAuditTrail(transfer.getFolderID(), transferId, transfer.getFolder().getStringAttribute("REFERENCE_NUMBER"), "", BamActionsCTSC.CTSCActions.SEND, "transfercorrespondence");
		}catch (Exception e ){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	
	public void cmd_transfermeetinganddirectapprove() throws Exception {
		JSONObject jsonRet = new JSONObject();
		JSONObject jObj = new JSONObject();
		JSONObject jsonData = new JSONObject();
		JSONArray jsonTransfers = new JSONArray();
		int documentId = Integer.parseInt(getParamS("documentId", ""));
		String transferId = getParamS("transferId", "");
		String recipient = "";
		try {
			Folder folder = new Folder(String.valueOf(documentId));
			Attendance attendance = new Attendance();
			List<Agenda> agendaList = new Agenda().getAllAgendaByDocumentId(documentId);
			int templateVersion = new MMSTransfer().getMaxTemplateVersion(documentId, false);
			if (attendance.hasAttendance(documentId) == true && agendaList.size() > 0) {
				jsonData.put("document", documentId);
				jsonData.put("parentTransfer", transferId);
				jsonData.put("token", CurrentCTSPreferences.getCtsUserId());
				jsonData.put("delegateUserGctId", "");
				jsonData.put("delegateStructureGctId", "");
				List<Attendance> attendanceList = new ArrayList<Attendance>();
				attendanceList = attendance.getAllAttendanceByDocumentId(documentId);
				boolean meetingCreatorInAttendance = false;
				for (int i = 0; i < attendanceList.size(); i++) {
					jObj = new JSONObject();
					jObj.put("CCed", "false");
					jObj.put("PublicComment", "");
					jObj.put("Comments", "");
					jObj.put("Purpose", "");
					jObj.put("Priority", "1");
					jObj.put("correspPrivacyLevel", folder.getStringAttribute("PRIVACY"));
					jObj.put("RecipientIsContact", "true");
					jObj.put("RecipientGctId", attendanceList.get(i).getUserId());
					jObj.put("RecipientIsGroup", "");
					if (folder.getStringAttribute("FOLDER_DUEDATE") == null) {
						jObj.put("TransferDueDate", "");
					} else {
						jObj.put("TransferDueDate", folder.getStringAttribute("FOLDER_DUEDATE"));
					}
					jsonTransfers.put(jObj);
					jsonData.put("transfers", jsonTransfers);
					if (i == attendanceList.size() - 1) {
						recipient += attendanceList.get(i).getUserId();
					} else {
						recipient += attendanceList.get(i).getUserId() + ",";
					}
					if (String.valueOf(attendanceList.get(i).getUserId())
							.equals(CurrentCTSPreferences.getCtsUserId())) {
						meetingCreatorInAttendance = true;
					}
				}
				if (meetingCreatorInAttendance == false) {
					jObj = new JSONObject();
					jObj.put("CCed", "false");
					jObj.put("PublicComment", "");
					jObj.put("Comments", "");
					jObj.put("Purpose", "");
					jObj.put("Priority", "1");
					jObj.put("correspPrivacyLevel", folder.getStringAttribute("PRIVACY"));
					jObj.put("RecipientIsContact", "true");
					jObj.put("RecipientGctId", CurrentCTSPreferences.getCtsUserId());
					jObj.put("RecipientIsGroup", "");
					if (folder.getStringAttribute("FOLDER_DUEDATE") == null) {
						jObj.put("TransferDueDate", "");
					} else {
						jObj.put("TransferDueDate", folder.getStringAttribute("FOLDER_DUEDATE"));
					}
					recipient += "," + CurrentCTSPreferences.getCtsUserId();
					jsonTransfers.put(jObj);
					jsonData.put("transfers", jsonTransfers);
				}
				SqlTool.execute("CTS","update csfolder set target = '" + recipient + "' where dkey = '" + documentId + "'");
				jsonRet.put("MultiTransfersWithStringDocumentIdsResult", Transfer.createMultiTransfers(jsonData.toString()));
				SqlTool.execute("CTS", "update cts_transfer set TEMPLATE_VERSION='" + templateVersion + "' , TRANSFER_STATUS = 'Pending' where FOLDER_ID = '" + documentId + "' and TRANSFER_STATUS IN ('Inbox')");

				boolean result = MMSFolder.completeMainMeeting(String.valueOf(documentId));
			//	JSONObject mailDetail = new MMSMeetingMail().getMeetingMail(String.valueOf(documentId));
//				new CTSMail().sendMeeting(mailDetail);
			} else {
				if (attendance.hasAttendance(documentId) == false) {
					jsonRet.put("AttendanceRequired", true);
				}
				if (agendaList.size() == 0) {
					jsonRet.put("AgendaRequired", true);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	
	public void cmd_retransfermeeting() throws Exception{
		JSONObject jsonRet = new JSONObject();
		JSONObject jObj = new JSONObject();
		JSONObject jsonData = new JSONObject();
		JSONArray jsonTransfers = new JSONArray();
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		String transferId  = getParamS("transferId", ""); 
		String comment  = getParamS("comment", ""); 
		String recipient = "";
		try {
			Folder folder = new Folder(String.valueOf(documentId));
			Attendance attendance = new Attendance();
			List<Agenda> agendaList = new Agenda().getAllAgendaByDocumentId(documentId);
			int templateVersion = new MMSTransfer().getMaxTemplateVersion(documentId,false);
			if(attendance.hasAttendance(documentId)==true && agendaList.size()>0){
				jsonData.put("document", documentId);
				jsonData.put("parentTransfer", transferId);
				jsonData.put("token", CurrentCTSPreferences.getCtsUserId());
				jsonData.put("delegateUserGctId", "");
				jsonData.put("delegateStructureGctId", "");
				List<Attendance> attendanceList = new ArrayList<Attendance>();
				attendanceList = attendance.getAllAttendanceNeedConfirmationByDocumentId(documentId);
				boolean meetingCreatorInAttendance = false;
				for(int i=0;i<attendanceList.size();i++){
					jObj = new JSONObject();
					jObj.put("CCed", "false");
					jObj.put("PublicComment", "");
					jObj.put("Comments", "");
					jObj.put("Purpose", "");
					jObj.put("Priority", "1");
					jObj.put("correspPrivacyLevel", folder.getStringAttribute("PRIVACY"));	
					jObj.put("RecipientIsContact", "true");		
					jObj.put("RecipientGctId", attendanceList.get(i).getUserId());
					jObj.put("RecipientIsGroup", "");
					if(folder.getStringAttribute("FOLDER_DUEDATE")==null){
						jObj.put("TransferDueDate", "");
					}else{
						jObj.put("TransferDueDate", folder.getStringAttribute("FOLDER_DUEDATE"));
					}	
					jsonTransfers.put(jObj);
					jsonData.put("transfers", jsonTransfers);
					if(i==attendanceList.size()-1){
						recipient += attendanceList.get(i).getUserId();
					}else{
						recipient += attendanceList.get(i).getUserId()+",";						
					}
					if(String.valueOf(attendanceList.get(i).getUserId()).equals(CurrentCTSPreferences.getCtsUserId())){
						meetingCreatorInAttendance = true;
					}
				}
				if(meetingCreatorInAttendance==false){
					jObj = new JSONObject();
					jObj.put("CCed", "false");
					jObj.put("PublicComment", "");
					jObj.put("Comments", "");
					jObj.put("Purpose", "");
					jObj.put("Priority", "1");
					jObj.put("correspPrivacyLevel", folder.getStringAttribute("PRIVACY"));	
					jObj.put("RecipientIsContact", "true");		
					jObj.put("RecipientGctId", CurrentCTSPreferences.getCtsUserId());
					jObj.put("RecipientIsGroup", "");
					if(folder.getStringAttribute("FOLDER_DUEDATE")==null){
						jObj.put("TransferDueDate", "");
					}else{
						jObj.put("TransferDueDate", folder.getStringAttribute("FOLDER_DUEDATE"));
					}
					recipient += ","+CurrentCTSPreferences.getCtsUserId();
					jsonTransfers.put(jObj);
					jsonData.put("transfers", jsonTransfers);
				}
				SqlTool.execute("CTS", "update csfolder set target = '"+recipient+"' where dkey = '"+documentId+"'");	
				SqlTool.execute("CTS", "update cts_transfer set TRANSFER_STATUS = 'Closed' where FOLDER_ID = '"+documentId+"' and TRANSFER_STATUS IN ('Inbox')");
				jsonRet.put("MultiTransfersWithStringDocumentIdsResult", Transfer.createMultiTransfers(jsonData.toString()));
				SqlTool.execute("CTS", "update cts_transfer set TEMPLATE_VERSION='"+templateVersion+"', RETRANSFER_COMMENT = '"+comment+"' where FOLDER_ID = '"+documentId+"' and TRANSFER_STATUS IN ('Inbox')");
				CTSMail.sendMailForTransfer(jsonData.toString());
			}else{
				if(attendance.hasAttendance(documentId)==false){
					jsonRet.put("AttendanceRequired", true);
				}
				if(agendaList.size()==0){
					jsonRet.put("AgendaRequired", true);
				}
			}
		}catch (Exception e ){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	public void cmd_getmeetingpermissionbydocumentid() throws Exception{
		JSONObject jsonRet = new JSONObject();
		JSONObject jsonAttendance = new JSONObject();
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		try {
			MMSFolder folder = new MMSFolder();
			JSONObject folderObj = folder.getFolderById(documentId);
			jsonAttendance.put("MeetingStatus", folderObj.getString("status"));
			Attendance attendance = new Attendance();
			if(folderObj.getString("created_by").equalsIgnoreCase(CurrentCTSPreferences.getCtsUser())){
				jsonAttendance.put("MeetingOwner", true);
			}else{
				jsonAttendance.put("MeetingOwner", false);
			}
			if(attendance.userCanConfirmMeeting(Integer.parseInt(CurrentCTSPreferences.getCtsUserId()),documentId)==true){
				jsonAttendance.put("CanConfirm", true);
			}else{
				jsonAttendance.put("CanConfirm", false);
			}
			/*if(folderObj.has("started")){
				if(folderObj.getString("started").equals("1")){
					jsonAttendance.put("MeetingStarted", true);
				}else{
					jsonAttendance.put("MeetingStarted", false);
				}
				jsonAttendance.put("MeetingDelayed", false);
			}else{
				jsonAttendance.put("MeetingStarted", false);
				DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mma");
				Date dateNow = new Date();
				Date meetingDate = dateFormat.parse(folderObj.getString("folder_duedate")+" "+folderObj.getString("end_time"));
				if(dateNow.after(meetingDate)){
					jsonAttendance.put("MeetingDelayed", true);
				}else{
					jsonAttendance.put("MeetingDelayed", false);
				}
			}*/
			jsonRet.put("Attendance", jsonAttendance);
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	public void cmd_confirmmeeting() throws Exception{
		JSONObject jsonRet = new JSONObject();
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		String transferId  = getParamS("transferId", ""); 
		String confirmWithConflict  = getParamS("confirmWithConflict", ""); 
		String usercode = CurrentESSession.getUserCode();
		try {
			Folder folder = new Folder(String.valueOf(documentId));
			if(folder.getAttribute("STARTED")!=null && folder.getAttribute("STARTED").toString().equalsIgnoreCase("1")){
				jsonRet.put("Started", true);
			}else{
				JSONObject jRet = new JSONObject();
				boolean conflict = false;
				jsonRet.put("Started", false);
				if(confirmWithConflict.equalsIgnoreCase("false")){
					jRet = new MMSFolder().checkConflictMeetingByUserCodeAndFolderId(documentId, usercode);
					conflict = jRet.getBoolean("Conflict");
					jsonRet.put("ConflictData", jRet);
				}
				jsonRet.put("Conflict", conflict);
				if(!conflict){
					SqlTool.execute("CTS", "update CTS_TRANSFER set TRANSFER_STATUS = 'Closed' where FOLDER_ID = '"+documentId+"' and TRANSFER_TO = '"+CurrentCTSPreferences.getCtsUser()+"'");
					SqlTool.execute("CTS", "update MEETING_ATTENDANCE set CONFIRMED = '1' where DOCUMENT_ID = '"+documentId+"' and USERID = '"+CurrentCTSPreferences.getCtsUserId()+"'");
					Transfer transfer = new Transfer(transferId);
					transfer.changeStatus("Pending", "", CurrentCTSPreferences.getCtsUserId());
					boolean result = MMSFolder.completeMainMeeting(String.valueOf(documentId));
					if(result) {
						JSONObject mailDetail = new MMSMeetingMail().getMeetingMail(String.valueOf(documentId));
//						new CTSMail().sendMeeting(mailDetail);
					}
				}
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	public void cmd_rejectmeeting() throws Exception{
//		JSONObject jsonRet = new JSONObject();
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		String rejectCause  = java.net.URLDecoder.decode(getParamS("rejectCause", ""), "UTF-8"); 
		String transferId = getParamS("transferId", "");
		SqlTool.execute("CTS", "update cts_transfer set TRANSFER_SUBJECT = '"+rejectCause+"' where dkey = '"+transferId+"'");
		Transfer trans = new Transfer();
		trans.replyToUser(transferId, rejectCause, "", "");
		processString("true");
		
//		try {
//			Folder folder = new Folder(String.valueOf(documentId));
//			JSONObject folder;
//			folder = new MMSFolder().getFolderById(documentId);
//			if(folder.has("started")){
//				if(folder.getAttribute("STARTED").toString().equalsIgnoreCase("1")){
//				if(folder.get("STARTED").toString().equalsIgnoreCase("1")){
//					jsonRet.put("Reject", false);
//				}else{
//					SqlTool.execute("CTS", "update MEETING_ATTENDANCE set CONFIRMED = '0' where DOCUMENT_ID = '"+documentId+"' and USERID = '"+CurrentCTSPreferences.getCtsUserId()+"'");
//					jsonRet.put("Reject", true);
//				}
//			}			
//		}catch(Exception e){
//			e.printStackTrace();
//		}
//		processJsonO(jsonRet);
	}
	
	public void cmd_startmeeting() throws Exception{
		JSONObject jsonRet = new JSONObject();
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		Attendance attendance = new Attendance();
		List<Agenda> agendaList = new Agenda().getAllAgendaByDocumentId(documentId);
		try {
			if(attendance.checkAllConfirmedByDocumentId(documentId) && agendaList.size()>0){
				SqlTool.execute("CTS", "update csfolder set STARTED = '1' where DKEY = '"+documentId+"'");
				jsonRet.put("Started", true);
			}else{
				jsonRet.put("Started", false);
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	/*public void cmd_agendavote() throws Exception{
		JSONObject jsonRet = new JSONObject();
		String documentId  = getParamS("documentId", ""); 
		String agendaId  = getParamS("agendaId", ""); 
		String selectedVote  = getParamS("selectedVote", ""); 
		String userId = CurrentCTSPreferences.getCtsUserId();
		try {
			Agenda agenda = new Agenda();
			if(agenda.canVote(agendaId, documentId)){
				MeetingAgendaVote agendaVote = new MeetingAgendaVote();
				agendaVote.vote(agendaId, userId, documentId, selectedVote);
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}*/
	public void cmd_startagendatask() throws Exception{
		JSONObject jsonRet = new JSONObject();
		String documentId  = getParamS("documentId", ""); 
		String agendaId  = getParamS("agendaId", ""); 
		try {
			Agenda agenda = new Agenda();
			agenda.updateStartDate(agendaId, documentId);
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	public void cmd_endagendatask() throws Exception{
		JSONObject jsonRet = new JSONObject();
		String documentId  = getParamS("documentId", ""); 
		String agendaId  = getParamS("agendaId", ""); 
		try {
			Agenda agenda = new Agenda();
			agenda.updateEndDate(agendaId, documentId);
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	public void cmd_getagendanote() throws Exception{
		JSONObject jsonRet = new JSONObject();
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		int agendaId  = Integer.parseInt(getParamS("agendaId", "")); 
		try {
			Agenda agenda = new Agenda();
			jsonRet.put("AgendaDetail", new Gson().toJson(agenda.getAgendaById(documentId, agendaId)));
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	public void cmd_addagendanote() throws Exception{
		JSONObject jsonRet = new JSONObject();
		String data  = getParamS("data", ""); 
		JSONObject jsonData = new JSONObject(data);
		int documentId = jsonData.getInt("documentId");
		int agendaId = jsonData.getInt("agendaId");
		String note  = jsonData.getString("note"); 
		try {
			Agenda agenda = new Agenda();
			agenda.saveAgendaNote(documentId, agendaId, note);
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	public void cmd_getmeetingdetailbydocumentid() throws Exception{
		JSONObject jsonRet = new JSONObject();
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		try {
			MMSFolder folder = new MMSFolder();
			boolean meetingStarted = folder.checkMeetingStartedById(documentId);
			jsonRet.put("MeetingStarted",meetingStarted);
			if(meetingStarted==true){
				List<Agenda> agendaList = new ArrayList<Agenda>();
				agendaList = new Agenda().getAllAgendaByDocumentId(documentId);
				jsonRet.put("AgendaList",new Gson().toJson(agendaList));
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	public void cmd_getmeetingvotescount() throws Exception{
		JSONArray jsonRet = new JSONArray();
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		String detailVote  = getParamS("detailVote", ""); 
		JSONObject voteObj = new JSONObject();
		JSONObject agendaObj = new JSONObject();
		try {
			List<Agenda> agendaList = new ArrayList<Agenda>();
			MeetingAgendaVote agendaVote = new MeetingAgendaVote();
			if(detailVote.equalsIgnoreCase("true")) {
				jsonRet = agendaVote.getAgendaDetailedVote(String.valueOf(documentId));
			}else {
				agendaList = new Agenda().getAllAgendaByDocumentId(documentId);
				for(int i=0; i<agendaList.size();i++){
					agendaObj.put("AgendaId", agendaList.get(i).getDkey());
					if(detailVote.equalsIgnoreCase("true")) {
					}else {
						voteObj = agendaVote.getAgendaVote(String.valueOf(agendaList.get(i).getDkey()), String.valueOf(documentId));
					}
					agendaObj.put("AgendaVote", voteObj);
					jsonRet.put(agendaObj);
				}
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonA(jsonRet);
	}
	public void cmd_getmeetingvotescountbyagendaid() throws Exception{
		JSONObject jsonRet = new JSONObject();
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		int agendaId  = Integer.parseInt(getParamS("agendaId", "")); 
		try {
			Agenda agenda = new Agenda();
			agenda = new Agenda().getAgendaById(documentId, agendaId);
			MeetingAgendaVote agendaVote = new MeetingAgendaVote();
			JSONObject agendaObj = new JSONObject();
			agendaObj.put("AgendaId", agenda.getDkey());
			JSONObject voteObj = new JSONObject();
			voteObj = agendaVote.getAgendaVote(String.valueOf(agenda.getDkey()), String.valueOf(documentId));
			agendaObj.put("AgendaVote", voteObj);
			jsonRet.put("Agenda",agendaObj);
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	public void cmd_getagendavotesdetailbyagendaid() throws Exception{
		JSONObject jsonRet = new JSONObject();
		String documentId  = getParamS("documentId", ""); 
		String agendaId  = getParamS("agendaId", ""); 
		try {
			List<MeetingAgendaVote> meetingAgendaVoteList = new MeetingAgendaVote().getAgendaVoteList(agendaId, documentId);
			jsonRet.put("Agenda",new Gson().toJson(meetingAgendaVoteList));
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	public void cmd_generatemeetingreportbydocumentid() throws Exception{
		JSONObject jsonRet = new JSONObject();
		String documentId  = getParamS("documentId", ""); 
		String transferId  = getParamS("transferId", ""); 
		generateMeetingReport(documentId, transferId);
		processJsonO(jsonRet);
	}
	public void cmd_getrejectedinsturction() throws Exception{
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		JSONArray mmsTransferArray = new MMSTransfer().getRejectedTransferByDocumentId(documentId);
		processJsonA(mmsTransferArray);
	}
	public void cmd_getmeetingforcalendarbyuserid() throws Exception{
		String userCode = CurrentCTSPreferences.getCtsUser();
		JSONArray mmsTransferArray = new MMSTransfer().getMeetingTransferByUserCode(userCode);
		processJsonA(mmsTransferArray);
	}
	/*public void cmd_getclosedmeetingforcalendarbyuserid() throws Exception{
		String userCode = CurrentCTSPreferences.getCtsUser();
		JSONArray mmsTransferArray = new MMSTransfer().getClosedMeetingTransferByUserCode(userCode);
		processJsonA(mmsTransferArray);
	}
	public void cmd_getacceptedmeetingforcalendarbyuserid() throws Exception{
		String userCode = CurrentCTSPreferences.getCtsUser();
		JSONArray mmsTransferArray = new MMSTransfer().getAcceptedMeetingTransferByUserCode(userCode);
		processJsonA(mmsTransferArray);
	}
	public void cmd_getrejectedmeetingforcalendarbyuserid() throws Exception{
		String userCode = CurrentCTSPreferences.getCtsUser();
		JSONArray mmsTransferArray = new MMSTransfer().getRejectedMeetingTransferByUserCode(userCode);
		processJsonA(mmsTransferArray);
	}*/
	public void cmd_getmeetingforcalendarbyuseridandstatus() throws Exception{
		String userCode = CurrentCTSPreferences.getCtsUser();
		String status  = getParamS("status", ""); 
		JSONArray mmsTransferArray = new MMSTransfer().getMeetingTransferByUserCodeAndStatus(userCode, status);
		processJsonA(mmsTransferArray);
	}
	public void cmd_stopmeeting() throws Exception{
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		Date date = new Date();
		String dateNow = dateFormat.format(date);
		SqlTool.execute("CTS", "update MEETING_AGENDA set END_DATE = '"+dateNow+"',START_DATE = '"+dateNow+"' where DOCUMENT_ID = '"+documentId+"'");
	}
	public void cmd_skipmeetingtask() throws Exception{
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		int agendaId  = Integer.parseInt(getParamS("agendaId", "")); 
		DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		Date date = new Date();
		String dateNow = dateFormat.format(date);
		SqlTool.execute("CTS", "update MEETING_AGENDA set END_DATE = '"+dateNow+"' where DOCUMENT_ID = '"+documentId+"' and DKEY = '"+agendaId+"'");
	}
	public void cmd_pausemeeting() throws Exception{
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		int agendaId  = Integer.parseInt(getParamS("agendaId", "")); 
		DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		Date date = new Date();
		String dateNow = dateFormat.format(date);
		SqlTool.execute("CTS", "update MEETING_AGENDA set IS_PAUSED = '1', PAUSE_DATE = '" + dateNow + "' where DOCUMENT_ID = '"+documentId+"' and DKEY = '"+agendaId+"'");
	}
	public void cmd_resumemeeting() throws Exception{
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		int agendaId  = Integer.parseInt(getParamS("agendaId", "")); 
		DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		Date date = new Date();
		Agenda agenda = new Agenda().getAgendaById(documentId, agendaId);
		String agendaPauseDate = agenda.getPauseDate();
		Date pauseDate = dateFormat.parse(agendaPauseDate);
		int pausedTime = Integer.parseInt(String.valueOf(Math.abs(date.getTime() - pauseDate.getTime())));
		if(agenda.getPausedTime() != null && !agenda.getPausedTime().isEmpty()){
			pausedTime += Integer.parseInt(agenda.getPausedTime());
		}
		SqlTool.execute("CTS", "update MEETING_AGENDA set IS_PAUSED = '0', PAUSE_DATE = null, PAUSED_TIME = '"+pausedTime+"'  where DOCUMENT_ID = '"+documentId+"' and DKEY = '"+agendaId+"'");
	}
	public void cmd_getmeetingvotebyuserid() throws Exception{
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		List<MeetingAgendaVote> meetingAgendaVoteList = new MeetingAgendaVote().getAgendaVoteListByUserId(String.valueOf(documentId), CurrentCTSPreferences.getCtsUserId());
		processJson(new Gson().toJson(meetingAgendaVoteList));
	}
	public void cmd_transfermeetingforapproval() throws Exception{
		JSONObject jsonRet = new JSONObject();
		JSONObject jObj = new JSONObject();
		JSONObject jsonData = new JSONObject();
		JSONArray jsonTransfers = new JSONArray();
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		String transferId  = getParamS("transferId", ""); 
		try {
			int meetingSummaryCount = SqlTool.selectOneInteger("CTS", "select count(1) "
					+ "from cts_attachment where folder_id = '"+documentId+"' and template_uri is not null");
			if(meetingSummaryCount > 0) {	
				Folder folder = new Folder(String.valueOf(documentId));
				Attendance attendance = new Attendance();
				List<Agenda> agendaList = new Agenda().getAllAgendaByDocumentId(documentId);
				int templateVersion = new MMSTransfer().getMaxTemplateVersion(documentId,true);
				if(attendance.hasAttendance(documentId)==true && agendaList.size()>0){
					jsonData.put("document", documentId);
					jsonData.put("parentTransfer", transferId);
					jsonData.put("token", CurrentCTSPreferences.getCtsUserId());
					jsonData.put("delegateUserGctId", "");
					jsonData.put("delegateStructureGctId", "");
					List<Attendance> attendanceList = new ArrayList<Attendance>();
					attendanceList = attendance.getAllAttendanceByDocumentId(documentId);
					boolean meetingCreatorInAttendance = false;
					for(int i=0;i<attendanceList.size();i++){
						jObj = new JSONObject();
						jObj.put("CCed", "false");
						jObj.put("PublicComment", "");
						jObj.put("Comments", "");
						jObj.put("Purpose", "");
						jObj.put("Priority", "1");
						jObj.put("correspPrivacyLevel", folder.getStringAttribute("PRIVACY"));	
						jObj.put("RecipientIsContact", "true");		
						jObj.put("RecipientGctId", attendanceList.get(i).getUserId());
						jObj.put("RecipientIsGroup", "");
						if(folder.getStringAttribute("FOLDER_DUEDATE")==null){
							jObj.put("TransferDueDate", "");
						}else{
							jObj.put("TransferDueDate", folder.getStringAttribute("FOLDER_DUEDATE"));
						}	
						jsonTransfers.put(jObj);
						jsonData.put("transfers", jsonTransfers);
						if(String.valueOf(attendanceList.get(i).getUserId()).equals(CurrentCTSPreferences.getCtsUserId())){
							meetingCreatorInAttendance = true;
						}
					}
					if(meetingCreatorInAttendance==false){
						jObj = new JSONObject();
						jObj.put("CCed", "false");
						jObj.put("PublicComment", "");
						jObj.put("Comments", "");
						jObj.put("Purpose", "");
						jObj.put("Priority", "1");
						jObj.put("correspPrivacyLevel", folder.getStringAttribute("PRIVACY"));	
						jObj.put("RecipientIsContact", "true");		
						jObj.put("RecipientGctId", CurrentCTSPreferences.getCtsUserId());
						jObj.put("RecipientIsGroup", "");
						if(folder.getStringAttribute("FOLDER_DUEDATE")==null){
							jObj.put("TransferDueDate", "");
						}else{
							jObj.put("TransferDueDate", folder.getStringAttribute("FOLDER_DUEDATE"));
						}
						jsonTransfers.put(jObj);
						jsonData.put("transfers", jsonTransfers);
					}
					SqlTool.execute("CTS", "update csfolder set FOR_APPROVAL = '1' where dkey = '"+documentId+"'");
					SqlTool.execute("CTS", "update cts_transfer set TRANSFER_STATUS = 'Closed' where FOLDER_ID = '"+documentId+"' and TRANSFER_STATUS IN ('Inbox') and FOR_APPROVAL = '1'");
					jsonRet.put("MultiTransfersWithStringDocumentIdsResult", Transfer.createMultiTransfers(jsonData.toString()));
					SqlTool.execute("CTS", "update cts_transfer set FOR_APPROVAL = '1', TEMPLATE_VERSION='"+templateVersion+"' where FOLDER_ID = '"+documentId+"' and TRANSFER_STATUS IN ('Inbox')");
					CTSMail.sendMailForTransfer(jsonData.toString());
				}else{
					if(attendance.hasAttendance(documentId)==false){
						jsonRet.put("AttendanceRequired", true);
					}
					if(agendaList.size()==0){
						jsonRet.put("AgendaRequired", true);
					}
				}
			}else {
				jsonRet.put("MeetingSummaryRequired", true);
			}
		}catch (Exception e ){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	public void cmd_approvereport() throws Exception{
		JSONObject jsonRet = new JSONObject();
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		String transferId  = getParamS("transferId", ""); 
		String comment  = getParamS("comment", ""); 
		try {
			SqlTool.execute("CTS", "update CTS_TRANSFER set TRANSFER_STATUS='Closed', FOR_APPROVAL = '2', APPROVAL_COMMENT = '"+comment+"' where DKEY = '"+transferId+"' and FOLDER_ID = '"+documentId+"' and TRANSFER_TO = '"+CurrentCTSPreferences.getCtsUser()+"'");
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	public void cmd_getapprovalcomments() throws Exception{
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		JSONObject jsonRet = new JSONObject();
		jsonRet.put("AllApproved", new MMSTransfer().checkAllApproveReport(documentId));
		jsonRet.put("ApprovalComments", new MMSTransfer().getApprovalCommentsByDocumentId(documentId));
		processJsonO(jsonRet);
	}
	public void cmd_generatefinalmeetingreportbydocumentid() throws Exception{
		JSONObject jsonRet = new JSONObject();
		String documentId  = getParamS("documentId", ""); 
		JSONObject jObj = new JSONObject();
		JSONObject jsonData = new JSONObject();
		JSONArray jsonTransfers = new JSONArray();
		String transferId  = getParamS("transferId", ""); 
		try {
			Folder folder = new Folder(String.valueOf(documentId));
			Attendance attendance = new Attendance();
			List<Agenda> agendaList = new Agenda().getAllAgendaByDocumentId(Integer.parseInt(documentId));
			int templateVersion = new MMSTransfer().getMaxTemplateVersion(Integer.parseInt(documentId),true);
			if(attendance.hasAttendance(Integer.parseInt(documentId))==true && agendaList.size()>0){
				jsonData.put("document", documentId);
				jsonData.put("parentTransfer", transferId);
				jsonData.put("token", CurrentCTSPreferences.getCtsUserId());
				jsonData.put("delegateUserGctId", "");
				jsonData.put("delegateStructureGctId", "");
				List<Attendance> attendanceList = new ArrayList<Attendance>();
				attendanceList = attendance.getAllAttendanceByDocumentId(Integer.parseInt(documentId));
				boolean meetingCreatorInAttendance = false;
				for(int i=0;i<attendanceList.size();i++){
					jObj = new JSONObject();
					jObj.put("CCed", "false");
					jObj.put("PublicComment", "");
					jObj.put("Comments", "");
					jObj.put("Purpose", "");
					jObj.put("Priority", "1");
					jObj.put("correspPrivacyLevel", folder.getStringAttribute("PRIVACY"));	
					jObj.put("RecipientIsContact", "true");		
					jObj.put("RecipientGctId", attendanceList.get(i).getUserId());
					jObj.put("RecipientIsGroup", "");
					if(folder.getStringAttribute("FOLDER_DUEDATE")==null){
						jObj.put("TransferDueDate", "");
					}else{
						jObj.put("TransferDueDate", folder.getStringAttribute("FOLDER_DUEDATE"));
					}	
					jsonTransfers.put(jObj);
					jsonData.put("transfers", jsonTransfers);
					if(String.valueOf(attendanceList.get(i).getUserId()).equals(CurrentCTSPreferences.getCtsUserId())){
						meetingCreatorInAttendance = true;
					}
				}
				if(meetingCreatorInAttendance==false){
					jObj = new JSONObject();
					jObj.put("CCed", "false");
					jObj.put("PublicComment", "");
					jObj.put("Comments", "");
					jObj.put("Purpose", "");
					jObj.put("Priority", "1");
					jObj.put("correspPrivacyLevel", folder.getStringAttribute("PRIVACY"));	
					jObj.put("RecipientIsContact", "true");		
					jObj.put("RecipientGctId", CurrentCTSPreferences.getCtsUserId());
					jObj.put("RecipientIsGroup", "");
					if(folder.getStringAttribute("FOLDER_DUEDATE")==null){
						jObj.put("TransferDueDate", "");
					}else{
						jObj.put("TransferDueDate", folder.getStringAttribute("FOLDER_DUEDATE"));
					}
					jsonTransfers.put(jObj);
					jsonData.put("transfers", jsonTransfers);
				}
				SqlTool.execute("CTS", "update csfolder set FOR_APPROVAL = '1' where dkey = '"+documentId+"'");
				SqlTool.execute("CTS", "update cts_transfer set TRANSFER_STATUS = 'Closed' where FOLDER_ID = '"+documentId+"' and TRANSFER_STATUS IN ('Inbox') and FOR_APPROVAL = '1'");
				jsonRet.put("MultiTransfersWithStringDocumentIdsResult", Transfer.createMultiTransfers(jsonData.toString()));
				SqlTool.execute("CTS", "update cts_transfer set FOR_APPROVAL = '1', TEMPLATE_VERSION='"+templateVersion+"' where FOLDER_ID = '"+documentId+"' and TRANSFER_STATUS IN ('Inbox')");
				CTSMail.sendMailForTransfer(jsonData.toString());
			}else{
				if(attendance.hasAttendance(Integer.parseInt(documentId))==false){
					jsonRet.put("AttendanceRequired", true);
				}
				if(agendaList.size()==0){
					jsonRet.put("AgendaRequired", true);
				}
			}
		}catch (Exception e ){
			e.printStackTrace();
		}
		generateMeetingReport(documentId, transferId);
//		SqlTool.execute("CTS", "update CTS_TRANSFER set FOR_APPROVAL = '2' where FOLDER_ID = '"+documentId+"'");
		SqlTool.execute("CTS", "update CSFOLDER set FOR_APPROVAL = '2' where DKEY = '"+documentId+"'");
		processJsonO(jsonRet);
	}
	public void generateMeetingReport(String documentId, String transferId){
		String templateId = "";
		try {
			String query = "select * from CTS_DOCUMENT_CATEGORY WHERE CATEGORY_NAME = 'Meeting Summary'";
			PreparedStatement ps = null;
			ResultSet rs = null;
			DBUtil dbUtil = null;
			try {
				dbUtil = new DBUtil("CTS");
				ps = dbUtil.getConnection().prepareStatement(query);
				rs = ps.executeQuery();
				if(rs.next()){
					templateId = String.valueOf(rs.getInt("DKEY"));
				}
			} catch (SQLException e) {
				e.printStackTrace();
			} finally {
				try {
					DBUtil.close(dbUtil);
					if (ps != null) {
						ps.close();
					}
					if (rs != null) {
						rs.close();
					}
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
			JSONObject meetingTemplate = CTSTemplate.getTemplatesByID(templateId).getJSONObject(0);
			String templatePath = meetingTemplate.getString("Path");
			String templateName = meetingTemplate.getString("Name");
			File file = new File(templatePath);
			ESDocParams esParams = new ESDocParams(file);
			String folderId = "1S";
			String attachtype = "A";
			JSONArray keys = new JSONArray();
			JSONArray values = new JSONArray();
			JSONObject mmsfolder = new MMSFolder().getFolderById(Integer.parseInt(documentId));
			String meetingOwnerUserCode = mmsfolder.getString("created_by");
			CsUserObject meetingOwner = CoreDao.getUserByUserCode(meetingOwnerUserCode);
			String meetingOwnerName = meetingOwner.getFirstnameAr()+" "+meetingOwner.getLastnameAr();
			String meetingTime = " \u0645\u0646 "+mmsfolder.getString("begin_time")+" \u0625\u0644\u0649 "+mmsfolder.getString("end_time");
			String attendanceTable = "<ul style='width:100%;'>";
			if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")){
				attendanceTable = "<div style='width:100%;direction:rtl'>";
			}
			List<Attendance> attendanceList = new Attendance().getAllAttendanceByDocumentId(Integer.parseInt(documentId));
			for(int i=0;i<attendanceList.size();i++){
				attendanceTable += attendanceList.get(i).getUserName() + " - " + attendanceList.get(i).getRole() +"</br>";
			}
			attendanceTable = attendanceTable + "</div>";
			String agendaListDiscussion = "";
			String agendaListReport = "&nbsp;<table style='width:102.5%;font-size:14px;border: 1px solid #f6921e'>";
			if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")){
				agendaListReport = "&nbsp;<table style='width:102.5%;direction:rtl;font-size:14px;border: 1px solid #f6921e'>";
			}
			agendaListReport += "<tr style='background:#f6921e'>"
					+ "<td style='font-weight:bold; font-size:16px;color: #ffffff;'>&nbsp;&nbsp;\u062c\u062f\u0648\u0644 \u0627\u0644\u0623\u0639\u0645\u0627\u0644\u003a</td>";
			agendaListReport += "<td style='font-weight:bold;text-align:center;font-size:16px;color: #ffffff;'>\u0646\u062a\u064a\u062c\u0629 \u0627\u0644\u062a\u0635\u0648\u064a\u062a</td></tr>";
			List<Agenda> agendaList = new Agenda().getAllAgendaByDocumentId(Integer.parseInt(documentId));
			for(int i=0;i<agendaList.size();i++){
				agendaListReport += "<tr><td>&nbsp;&nbsp;"+agendaList.get(i).getSubject()+"</td>";
				String voteString = agendaList.get(i).getFinalVoteName();
//				if(agendaList.get(i).getWithVote()==1){
//					JSONObject voteObj = new JSONObject();
//					voteObj = new MeetingAgendaVote().getAgendaVote(String.valueOf(agendaList.get(i).getDkey()), documentId);
//					voteString += "\u0646\u0639\u0645 \u003a "+voteObj.getString("yes")+"<br>";
//					voteString += "\u0643\u0644\u0627 \u003a "+voteObj.getString("no")+"<br>";
//					voteString += "\u0645\u062a\u062d\u0641\u0638 \u003a "+voteObj.getString("reserved");
//				}
				agendaListReport += "<td style='text-align:center'>"+voteString+"</td></tr>";
				if(agendaList.get(i).getNotes()!=null){
					agendaListDiscussion +=  "<ul><b>"+agendaList.get(i).getSubject()+" : </b>";
					agendaListDiscussion +=  "<div style='margin-right:20px;'>"+agendaList.get(i).getNotes() + "</div>";
//					agendaListDiscussion += "</ul><br>";
					agendaListDiscussion += "</ul>";
				}else{
					agendaListDiscussion +=  "<b>"+agendaList.get(i).getSubject()+"</b><br>";
				}
			}
			agendaListReport += "</table>";
			DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
			Date date = new Date();
			keys.put("MEETING_OWNER");
			keys.put("MEETING_DATE");
			keys.put("REPORT_DATE");
			keys.put("ATTENDENCE");
			keys.put("AGENDA");
			keys.put("AGENDA_VOTE");
			values.put(meetingOwnerName);
			values.put(meetingTime);
			values.put(dateFormat.format(date));
			values.put(attendanceTable);
			values.put(agendaListDiscussion);
			values.put(agendaListReport);
			Attachment attach = new Attachment();
			attach.addFile(CurrentCTSPreferences.getCtsUserId(), folderId, templateName, documentId, esParams,	attachtype, true, templateId, transferId);
			CTSTemplate.UpdateTemplatesManually(documentId, keys, values);
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	public void cmd_cancelmeeting() throws Exception{
		JSONObject jsonRet = new JSONObject();
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		String transferId  = getParamS("transferId", ""); 
		try {
			SqlTool.execute("CTS", "update CTS_TRANSFER set TRANSFER_STATUS = 'Closed' where FOLDER_ID = '"+documentId+"'");
			Transfer transfer = new Transfer(transferId);
			transfer.changeStatus("Canceled", "", CurrentCTSPreferences.getCtsUserId());
			SqlTool.execute("CTS", "update CSFOLDER set STATUS = 'Canceled' where dkey = '"+documentId+"'");
			jsonRet.put("Cancel", true);
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	public void cmd_directapprovemeeting() throws Exception{
		JSONObject jsonRet = new JSONObject();
		int documentId  = Integer.parseInt(getParamS("documentId", "")); 
		String transferId  = getParamS("transferId", ""); 
		try {
//			SqlTool.execute("CTS", "update CTS_TRANSFER set TRANSFER_STATUS = 'Pending' where FOLDER_ID = '"+documentId+"' and TRANSFER_STATUS='Inbox'");
			SqlTool.execute("CTS", "update CTS_TRANSFER set TRANSFER_STATUS = 'Pending' "
					+ "where FOLDER_ID = '"+documentId+"' and "
					+ "template_version in (select max(distinct(template_version)) from cts_transfer where folder_id = '"+documentId+"' and for_approval is null)");
			SqlTool.execute("CTS", "update CTS_TRANSFER set TRANSFER_STATUS = 'Closed' "
					+ "where FOLDER_ID = '"+documentId+"' and TRANSFER_STATUS = 'Inbox' and for_approval is null");
			boolean result = MMSFolder.completeMainMeeting(String.valueOf(documentId));
			Transfer transfer = new Transfer(transferId);
			transfer.changeStatus("Pending", "", CurrentCTSPreferences.getCtsUserId());
			jsonRet.put("Approved", true);
//			JSONObject mailDetail = new MMSMeetingMail().getMeetingMail(String.valueOf(documentId));
//			new CTSMail().sendMeeting(mailDetail);
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	public void cmd_checkconflictwithmeetingandappointment() throws Exception{
		JSONObject jsonRet = new JSONObject();
		String date  = getParamS("Date", ""); 
		String beginTime  = getParamS("BeginTime", ""); 
		String endTime  = getParamS("EndTime", ""); 
		String transferId  = getParamS("TransferId", ""); 
		String usercode = CurrentESSession.getUserCode();
		try {
			jsonRet = new MMSFolder().checkConflictMeetingByUserCodeAndDateAndBeginTimeAndEndTime(date, beginTime, endTime, usercode, transferId);
			boolean conflict = jsonRet.getBoolean("Conflict");
			if(!conflict){
				Transfer transfer = new Transfer(transferId);
				transfer.changeStatus("Pending", "", String.valueOf(CoreDao.getUserByUserCode(usercode).getDkey()));
			}
			jsonRet.put("Conflict", conflict);
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	public void cmd_saveconflictwithmeetingandappointment() throws Exception{
		JSONObject jsonRet = new JSONObject();
		String transferId  = getParamS("TransferId", ""); 
		String usercode = CurrentESSession.getUserCode();
		try {
			Transfer transfer = new Transfer(transferId);
			transfer.changeStatus("Pending", "", String.valueOf(CoreDao.getUserByUserCode(usercode).getDkey()));
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	public void cmd_completeappointment() throws Exception{
		JSONObject jsonRet = new JSONObject();
		String transferId  = getParamS("TransferId", ""); 
		String usercode = CurrentESSession.getUserCode();
		try {
			Transfer transfer = new Transfer(transferId);
			transfer.changeStatus("Completed", "", String.valueOf(CoreDao.getUserByUserCode(usercode).getDkey()));
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	public void cmd_deleteappointment() throws Exception{
		JSONObject jsonRet = new JSONObject();
		String documentId  = getParamS("DocumentId", ""); 
		new Correspondence(String.valueOf(documentId)).delete(true);
		processJsonO(jsonRet);
	}
	public void cmd_checkdocumentuserpermission() throws Exception {
		String token = getParamS("token", "");
		String transferId = getParamS("transferId", "");
		String canOpen = "true";
		String mode = getParamS("mode", "");
		String delegatedUserGctId = getParamS("delegatedUserGctId", "");
		Transfer transfer = new Transfer(transferId);
		if (!transfer.canOpenHTML()) {
			canOpen = "false";
		} else if ("Inbox".equals(mode)) {
			transfer.updateOpenedBy(transferId, CurrentESSession.getUserCode(), delegatedUserGctId);
		}
		processString(canOpen);
	}
	public void cmd_viewactions() throws Exception {
		String token = getParamS("token", "");
		String viewName = getParamS("viewName", "");
		String categoryId = getParamS("categoryId", "");
		String statusId = getParamS("statusId", "");
		processJsonA(new CTSAction().getViewActionsOld(token, viewName, categoryId, statusId));
	}
	
	public void cmd_getgrouplist() throws Exception {
		processJsonA(new MMSGroup().getGroupList());
	}
	public void cmd_addgroup() throws Exception {
		String nameAr = getParamS("group_name_ar", "");
		String nameEn = getParamS("group_name_en", "");
		processString(new MMSGroup().addGroup(nameEn, nameAr).toString());
	}
	public void cmd_saveassigntogroup() throws Exception {
		JSONObject jsonRet = new JSONObject();
		JSONObject data = new JSONObject(getParamS("data",""));
		String groupId = data.getString("groupId");
		String entityType = data.getString("entityType");
		JSONArray selectedEntities = data.getJSONArray("selectedEntities");
		try {
			for (int i = 0; i < selectedEntities.length(); i++) {
				new MMSGroupDetails().saveGroupDetails(groupId, entityType, selectedEntities.getString(i));
			}
			jsonRet.put("STATUS", "OK");
		} catch (Exception e) {
			e.printStackTrace();
			jsonRet.put("STATUS", "ERROR");
		}
		processJsonO(jsonRet);
	}
	public void cmd_editgroup() throws Exception {
		String groupId = getParamS("DKEY", "");
		String nameAr = getParamS("group_name_ar", "");
		String nameEn = getParamS("group_name_en", "");
		processString(new MMSGroup().editGroup(groupId, nameEn, nameAr).toString());
	}
	public void cmd_deletegroup() throws Exception {
		JSONObject data = new JSONObject(getParamS("data",""));
		String groupId = data.getString("groupId");
		processString(new MMSGroup().deleteGroup(groupId).toString());
	}
	public void cmd_deletegroupitem() throws Exception {
		JSONObject data = new JSONObject(getParamS("data",""));
		String groupId = data.getString("groupId");
		String entityId = data.getString("Ids");
		new MMSGroupDetails().deleteGroupDetailsEntity(groupId, entityId);
		processString("true");
	}
	public void cmd_getstructurecontactsandgroups() throws Exception {
		String currUserId = CurrentCTSPreferences.getCtsUserId();
		String currUserCode = CurrentCTSPreferences.getCtsUser();
		String filter = getParamS("search", "");
		org.json.JSONArray jsonRet = new org.json.JSONArray();
		RoleAPI mmsRole = new RoleAPI("MMSRole");
		String department = String.valueOf(mmsRole.getRole().getRoleID());
		ResultSet rs = null;
		DBUtil    db = null;
		DBUtil    dbCTS = null;
		String sqlUsersQuery = "select cs.dkey dkey , cs.usercode usercode, cs.FIRSTNAME_AR || CS.LASTNAME_AR NAME  from csuser cs, csuserroles cr where cr.userkey = cs.dkey and rolekey = "+department;
		sqlUsersQuery += " and (cs.usercode like '%"+filter+"%' or cs.FIRSTNAME_AR LIKe '%"+filter+"%') and userkey <> "+currUserId+"";
		String sqlGroupsQuery = "select distinct group_name_ar, group_name_en, group_id from mms_group_details_v where user_code = '"+currUserCode+"'";
		try{
			db = new DBUtil("dPortal");
			rs = db.execQuery(sqlUsersQuery);
			while(rs.next()){
				JSONObject obj = new JSONObject();
				obj.put("Id", rs.getString("dkey"));
				obj.put("FullNameAr", rs.getString("NAME"));
				obj.put("IsContact", "true");
				obj.put("ForGrouping", "");
				obj.put("parentId", "");
				jsonRet.put(obj);
			}
			dbCTS = new DBUtil("CTS");
			rs = dbCTS.execQuery(sqlGroupsQuery);
			while(rs.next()){
				JSONObject obj = new JSONObject();
				obj.put("Id", rs.getString("group_id"));
				obj.put("GctId", rs.getString("group_id"));
				if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {
					obj.put("FullNameAr", rs.getString("GROUP_NAME_AR"));
				}else {
					obj.put("FullNameAr", rs.getString("GROUP_NAME_EN"));
				}
				obj.put("IsContact", "false");
				obj.put("ForGrouping", "true");
				obj.put("parentId", "");
				obj.put("Code", " ");
				jsonRet.put(obj);
			}
		}
		finally{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
			DBUtil.close(dbCTS);
		}
		processJsonA(jsonRet);
	}
	public void cmd_getvotelist() throws Exception{
		JSONArray jsonRet = new JSONArray();
		String active = getParamS("active", "");
		if(Strings.isNullOrEmpty(active)) {
			active = "true";
		}
		System.out.println("\n\n\n\n\n VOTE \n\n\n\n\n");
		try {
			jsonRet = new MMSVote().getVoteList(active); 
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonA(jsonRet);
	}
	public void cmd_getvoteoptions() throws Exception{
		JSONArray jsonRet = new JSONArray();
		String active = getParamS("active", "");
		if(Strings.isNullOrEmpty(active)) {
			active = "true";
		}
		try {
			jsonRet = new MMSVote().getVoteList(active); 
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonA(jsonRet);
	}
	public void cmd_selectfinalvote() throws Exception{
		JSONObject jsonRet = new JSONObject();
		String documentId  = getParamS("documentId", ""); 
		String agendaId  = getParamS("agendaId", ""); 
		String voteId  = getParamS("voteId", ""); 
		try {
			Agenda agenda = new Agenda();
			agenda.selectFinalVote(Integer.parseInt(documentId), Integer.parseInt(agendaId), Integer.parseInt(voteId));
		}catch(Exception e){
			e.printStackTrace();
		}
		processJsonO(jsonRet);
	}
	
	public void cmd_getattendaceinfobyid() throws Exception {
		String userId = getParamS("userId", "");
		DBUtil db = new DBUtil("dPortal");
		org.json.JSONObject jObj = new org.json.JSONObject();
		ResultSet res = null;
		String sql = "";
		try {
			sql = "SELECT * from CSUSER WHERE DKEY = " + userId ;
					
			res = db.execQuery(sql);
			
			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("NameAr", res.getString("FIRSTNAME_AR") +" "+ (res.getString("LASTNAME_AR") != null ? res.getString("LASTNAME_AR") : " "));
				jObj.put("Email", res.getString("EMAIL"));
				jObj.put("Phone", res.getString("PHONENBR") != null ? res.getString("PHONENBR") : " ");
				jObj.put("Mobile", res.getString("MOBILE") != null ? res.getString("MOBILE") : " ");
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		processJsonO(jObj);
	}

	public void cmd_checkisattendancesneedconfrimbydocumentid() throws Exception {
		
		int documentId  = Integer.parseInt(getParamS("documentId", ""));
		
		Attendance attendance = new Attendance();
		List<Attendance> attendanceList = new ArrayList<Attendance>();
		attendanceList = attendance.getAllAttendanceNeedConfirmationByDocumentId(documentId);
		processJson(attendanceList.size() > 0 ? "true" : "false");
	}
	
	public void cmd_transfertemplateversionandretransfercomment() throws Exception {
		
		String transferId  = getParamS("transferId", "");
		DBUtil db = new DBUtil("CTS");
		org.json.JSONObject jObj = new org.json.JSONObject();
		ResultSet res = null;
		String sql = "";
		try {
			sql = " SELECT TEMPLATE_VERSION ,  RETRANSFER_COMMENT FROM CTS_TRANSFER WHERE TRANSFER_STATUS = 'Inbox' AND TRANSFER_TO != TRANSFER_FROM AND  DKEY = " + transferId  + " AND TRANSFER_TO = '" +CurrentESSession.getUserCode()+ "' ";
					
			res = db.execQuery(sql);
			
			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("TEMPLATE_VERSION", res.getString("TEMPLATE_VERSION"));
				jObj.put("RETRANSFER_COMMENT", res.getString("RETRANSFER_COMMENT"));
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		processJsonO(jObj);
		
	}

	public void cmd_getattendancechbydocumentid() throws Exception {
		String token = getParamS("token", "");
		int documentId = Integer.parseInt(getParamS("documentId", ""));
		String delegatedId = getParamS("delegatedId", "");
		List<Attendance> attendanceArray = new ArrayList<Attendance>();
		attendanceArray = new Attendance().getAllAttendanceByDocumentId(documentId);
		
		boolean isOwnerInGroup = false;

		Folder folder = new Folder(String.valueOf(documentId));
		String createdBy = (String) folder.getAttribute("CREATED_BY");
		
		if(createdBy != null && createdBy != ""){
			
			CsUserObject user = CoreDao.getUserByUserCode((String) folder.getAttribute("CREATED_BY"));		
			int userDkey = user.getDkey().intValue();
			
			for(Attendance attendance : attendanceArray){
				
				if(attendance.getUserId() == userDkey){
					isOwnerInGroup = true;
					break;
				}				
			}			
			
			if(!isOwnerInGroup){			
				Attendance attendance = new Attendance();
				attendance.setUserId(user.getDkey().intValue());
				attendance.setUserName(user.getFirstnameAr() + " " + user.getLastnameAr());
				attendanceArray.add(attendance);
			}
		}
		
		processJson(new Gson().toJson(attendanceArray));
	}

	
	public void cmd_getextrameetingedata() throws Exception {
		
		org.json.JSONObject result = new org.json.JSONObject();
		
		int documentId = Integer.parseInt(getParamS("folderId", ""));
		List<Attendance> attendanceArray = new ArrayList<Attendance>();
		attendanceArray = new Attendance().getAllAttendanceByDocumentId(documentId);
		
		List<Agenda> agendaList = new ArrayList<Agenda>();
		agendaList = new Agenda().getAllAgendaByDocumentId(documentId);

		String note = SqlTool.selectOneString("CTS", "SELECT NOTE FROM CSFOLDER WHERE DKEY = '"+documentId+"'");
		
		result.put("AttendanceList", new Gson().toJson(attendanceArray));
		result.put("AgendaList",new Gson().toJson(agendaList));
		result.put("Notes",note);
		processJsonO(result);
	}
	
	public void cmd_checkagendaattachment() throws Exception {
		org.json.JSONObject jObj = new org.json.JSONObject();

		String agendId = getParamS("agendaId", "");

//		String createdBy = SqlTool.selectOneString("CTS", "select created_by from csfolder where dkey = (" + 
//				"select document_id from meeting_agenda where dkey = '"+agendId+"') and type = 'Meeting'");
		
//		if(createdBy.equalsIgnoreCase(CurrentESSession.getUserCode())) {
		String  itemId = SqlTool.selectOneString("dPortal", "SELECT DKEY FROM CSDOCS "
				+ " WHERE TABLENAME='MEETING_AGENDA' AND RECORDKEY = '"+agendId+"' "
				+ " AND CURRENT_VERSION = 'true'");
		jObj.put("itemId", itemId);
		jObj.put("attachId", agendId);
//		}
		processJsonO(jObj);
	}
	
	public void cmd_getsharedattachementsbyrecordid() throws Exception {
		JSONArray jArr = new JSONArray();
		JSONObject jObj = null;
		String recordId = getParamS("RecordId", "");

		Map<String, String> docs = SqlTool.selectFirstAndSecondColumnToMap("dPortal", "SELECT DKEY, DOCNAME FROM CSDOCS "
				+ " WHERE TABLENAME = 'MMS_STORAGE_ATTACHMENT' AND RECORDKEY = '"+recordId+"' "
				+ " AND CURRENT_VERSION = 'true'");
		if(docs != null) {
			for (Map.Entry<String, String> entry : docs.entrySet()) {
				jObj = new JSONObject();
				jObj.put("Key", entry.getKey());
				jObj.put("Name", entry.getValue());
				jArr.put(jObj);
		    }
		}
		processJsonA(jArr);
	}
	
	public void cmd_deleteagendaattachment() throws Exception {
		org.json.JSONObject jObj = new org.json.JSONObject();

		String agendId = getParamS("agendaId", "");

		String createdBy = SqlTool.selectOneString("CTS", "select created_by from csfolder where dkey = (" + 
				"select document_id from meeting_agenda where dkey = '"+agendId+"') and type = 'Meeting'");
		
		if(createdBy.equalsIgnoreCase(CurrentESSession.getUserCode())) {
			String  itemId = SqlTool.selectOneString("dPortal", "SELECT DKEY FROM CSDOCS "
					+ " WHERE TABLENAME='MEETING_AGENDA' AND RECORDKEY = '"+agendId+"' "
					+ " AND CURRENT_VERSION = 'true'");
			
			ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+itemId+"");
			docApi.delete(true);
			jObj.put("success", true);
		}else {
			jObj.put("success", false);
		}

		
		processJsonO(jObj);
	}
	
	public void cmd_viewagendaattachment() throws Exception {
		org.json.JSONObject jObj = new org.json.JSONObject();

		String agendId = getParamS("agendaId", "");
		
		String itemId = SqlTool.selectOneString("dPortal", "SELECT DKEY FROM CSDOCS "
				+ " WHERE TABLENAME='MEETING_AGENDA' AND RECORDKEY = '"+agendId+"' "
				+ " AND CURRENT_VERSION = 'true'");
		jObj.put("itemId", itemId);
		jObj.put("attachId", agendId);
		
		processJsonO(jObj);
	}
	
	public void cmd_getoriginalmail() throws IOException, JSONException, Exception {
		folderId = getParamS("documentId", "");
		processJsonO(CTSDocumentAttachment.getOriginalMail(folderId));
	}
	


	public boolean executeTask(clsParams params) {
		boolean bret = false;
		this.params = params;
		String sCmd = getParamS("C", null);
		try {
			if (sCmd == null || sCmd.length() == 0) {
				processError("no command was passed to dispatcher. add a C parameter");
			} else {
				if (CurrentESSession.isGuestUser()) {
					throw new ESException("AuthenticationFailed", null);
				}
			}
			clsStaticData.tra.debug(">> Executing " + "cmd_" + sCmd.toLowerCase());
//			Method mMeth = getClass().getDeclaredMethod("cmd_" + sCmd.toLowerCase());
			Method mMeth = getClass().getMethod("cmd_" + sCmd.toLowerCase(), (Class[]) null);
			mMeth.invoke(this, (Object[]) null);
			bret = true;

		} catch (NoSuchMethodException nsme) {
			// unknown command
			processError("The '" + sCmd + "' action is not defined yet");

		} catch (SecurityException se) {
			// command unaccessible (should not happen since we have all rights
			// on this class)
			processError("The '" + sCmd + "' action is not available");

		} catch (IllegalAccessException iae) {
			// illegal access to command (should not happen)
			processError("The '" + sCmd + "' action is unaccessible");

		} catch (IllegalArgumentException iae) {
			// my mistake in that case
			processError("The developper made a mistake in his coding");

		} catch (InvocationTargetException ite) {
			// command generated an exception
			Throwable e = ite.getTargetException();
			String sEMessage = "";

			e.printStackTrace();

			sEMessage = e.getMessage();
			if (sEMessage == null || sEMessage.length() == 0) {
				sEMessage = clsStaticData.transKeyWord("UnkownError", CurrentESSession.getPreferedUserLanguage());
			}

			processError(sEMessage);
		} catch (Exception e) {
			processError(e.getMessage());
		}
		if (getResponseType() == ResponseType.none) {
			clsStaticData.tra.warn(
					"Command " + sCmd + " in Service " + getClass().getName() + " did not return anything to client");
		}
		return bret;
	}
}
