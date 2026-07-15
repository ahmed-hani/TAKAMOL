package es.cls.ctsc;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;

import javax.imageio.ImageIO;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.simple.parser.JSONParser;

import com.aspose.pdf.ImageStamp;
import com.aspose.pdf.MarginInfo;
import com.aspose.pdf.Page;
import com.aspose.words.Bookmark;
import com.aspose.words.BookmarkCollection;
import com.google.common.base.Strings;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.sybase.jdbc2.jdbc.Convert;

import ects.cls.history.SentHistory;
import es.cls.constants.CtsStaticData;
import es.cls.core.CoreService;
import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.list.ESList;
import es.cls.core.security.password.PassConfig;
import es.cls.core.security.password.Password;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.template.Template;
import es.cls.core.tools.ESException;
import es.cls.core.tools.MultiValue;
import es.cls.core.tools.SqlTool;
import es.cls.coreext.definitions.DBObject;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.bam.Audit;
import es.cls.ctsc.bam.EnumCTSAuditOperations;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.notificationservice.CTSNotificationService;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.AttachmentTags;
import es.cls.ctsc.objects.CTSArchiveStructure;
import es.cls.ctsc.objects.CTSAuditOperations;
import es.cls.ctsc.objects.CTSCarbonCopy;
import es.cls.ctsc.objects.CTSConfig;
import es.cls.ctsc.objects.CTSExternalOrganization;
import es.cls.ctsc.objects.CTSExternalUser;
import es.cls.ctsc.objects.CTSGroupDetails;
import es.cls.ctsc.objects.CTSNonArchivedAttachment;
import es.cls.ctsc.objects.CTSOtherAttachmentTypes;
import es.cls.ctsc.objects.CTSPendingNotifications;
import es.cls.ctsc.objects.CTSQueries;
import es.cls.ctsc.objects.CTSTags;
import es.cls.ctsc.objects.CTSTemplate;
import es.cls.ctsc.objects.CTS_Notifications;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.FavoriteUser;
import es.cls.ctsc.objects.FolderLink;
import es.cls.ctsc.objects.FolderLinkView;
import es.cls.ctsc.objects.FolderLock;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.FollowUp;
import es.cls.ctsc.objects.Instructions;
import es.cls.ctsc.objects.Preference;
import es.cls.ctsc.objects.RoleOrg;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.TransferHistory;
import es.cls.ctsc.objects.TransferPurpose;
import es.cls.ctsc.objects.UserDelegation;
import es.cls.ctsc.objects.config.Configuration;
import es.cls.ctsc.objects.lock.LockManager;
import es.cls.ctsc.objects.model.CTSAction;
import es.cls.ctsc.objects.model.CTSAttributes;
import es.cls.ctsc.objects.model.CTSBaseDocument;
import es.cls.ctsc.objects.model.CTSDocumentAttachment;
import es.cls.ctsc.objects.model.CTSDocumentCategory;
import es.cls.ctsc.objects.model.CTSFilingPlan;
import es.cls.ctsc.objects.model.CTSFollowUps;
import es.cls.ctsc.objects.model.CTSGridRecord;
import es.cls.ctsc.objects.model.CTSLdap;
import es.cls.ctsc.objects.model.CTSLinkedMail;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.ctsc.objects.model.CTSNode;
import es.cls.ctsc.objects.model.CTSNotes;
import es.cls.ctsc.objects.model.CTSTracker;
import es.cls.ctsc.objects.model.CTSTracking;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.objects.model.CTSValues;
import es.cls.ctsc.organization.OrganizationSendingRules;
import es.cls.ctsc.organization.Organizations;
import es.cls.ctsc.organization.UserSearch;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.data.core.CoreDao;
import es.cls.data.core.CsRoleObject;
import es.cls.data.core.CsUserObject;
import es.cls.dbo.mapping.CtsMenu;
/*import es.cls.data.core.CoreDao;
import es.cls.data.ctsc.BAMDao;*/
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRevision;
import es.cls.fld.Folder;
import es.cls.pool.TmpFile;
import es.cls.reports.AReportObject;
import es.cls.reports.ReportsAPI;
import es.cls.reports.ReportsService;
import es.cls.services.CTSCService;
import es.cls.tree.JsTreeModel;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.cls.yesserintegration.manager.YesserManager;
import es.ipadCts.attachment.attachmentBO.GetAttachmentBO;
import es.srv.core.ESServlet;

public class CTSConnectorActions extends BaseDispatcher {
	private static final String dPortalDBName = "dPortal";
	private static final String ctsDBName = "CTS";
	private CTSCService service;

	protected String folderId;
	protected String transferId;
	protected String token;
	protected String comments;

	public CTSConnectorActions() {
		this.service = ((CTSCService) clsStaticData.getService("ctsc"));
		folderId = "";
		transferId = "";
		token = "";
		comments = "";
	}

	public void cmd_usernodes() throws Exception {
		String token = getParamS("token", "");
		String delegatedGctId = "";
		String delegatedDepartment = "";
		String delegatedName = "";
		String delegatedDepartmentName = "";
		UserAPI user = new UserAPI(Long.valueOf(token));
		CurrentCTSPreferences.getUserDefaultDepartmentPrivacy(user.getUser().getUserCode(), null);
		JSONArray jArr = new JSONArray();
		JSONArray nodeArray = new JSONArray();
		JSONObject nodeObject = new JSONObject();
		nodeObject.put("text",
				clsStaticData.transKeyWord("myCorrespondences", CurrentESSession.getPreferedUserLanguage()));
		nodeObject.put("id", token);
		nodeObject.put("department", delegatedDepartment);
		nodeObject.put("departmentName", delegatedDepartmentName);
		nodeObject.put("parent", "#");
		nodeObject.put("clickable", "false");
		JSONObject nodeObjectState = new JSONObject();
		nodeObjectState.put("opened", true);
		nodeObject.put("state", nodeObjectState);
		nodeArray = new CTSNode().getUserNodes(token);
		nodeArray.put(nodeObject);
		String usercodeDelegate = "0";
		// String usercodeDelegate = UserDelegation.getDelegationForUser(token);
		List<String> userDelegationArray = new ArrayList<String>();
		if (!usercodeDelegate.equalsIgnoreCase("0")) {
			String[] userCodeDelegateList = usercodeDelegate.split(",");
			for (int i = 0; i < userCodeDelegateList.length; i++) {
				if (userCodeDelegateList[i].contains("//")) {
					delegatedGctId = userCodeDelegateList[i].split("//")[0];
					delegatedDepartment = userCodeDelegateList[i].split("//")[1];
				} else {
					delegatedGctId = userCodeDelegateList[i];
					HashMap<String, String> delegatedDep = CurrentCTSPreferences
							.getUserDepartementsRoleAPI(delegatedGctId);
					delegatedDepartment = delegatedDep.entrySet().iterator().next().getValue();
				}
				CsUserObject delegatedUser = new CoreDao().getUserByUserCode(delegatedGctId);
				CsRoleObject delegatedDepartmentObj = new CoreDao().getRoleByName(delegatedDepartment);
				if (CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {
					delegatedName = delegatedUser.getFirstnameAr() + " " + delegatedUser.getLastnameAr();
					delegatedDepartmentName = delegatedDepartmentObj.getDescriptionAr();
				} else {
					delegatedName = delegatedUser.getFirstname() + " " + delegatedUser.getLastname();
					delegatedDepartmentName = delegatedDepartmentObj.getDescription();
				}
				delegatedGctId = String.valueOf(delegatedUser.getDkey());

				if (!userDelegationArray.contains(delegatedGctId)) {
					nodeObject = new JSONObject();
					nodeObject.put("text", delegatedName);
					nodeObject.put("id", delegatedGctId);
					nodeObject.put("parent", "#");
					nodeArray.put(nodeObject);
					userDelegationArray.add(delegatedGctId);
				}

				nodeObject = new JSONObject();
				nodeObject.put("text", delegatedDepartmentName);
				nodeObject.put("id", delegatedDepartment + "_" + delegatedGctId);
				nodeObject.put("department", delegatedDepartment);
				nodeObject.put("departmentName", delegatedDepartmentName);
				nodeObject.put("parent", delegatedGctId);
				nodeArray = new CTSNode().getUserNodesDelegation(delegatedGctId, delegatedDepartment, nodeArray);
				nodeArray.put(nodeObject);
			}
		}

		JSONObject data = new org.json.JSONObject();
		data.put("UserNodesResult", nodeArray);

		processJsonO(data);

	}

	public void cmd_contactsthosedelegateyou() throws Exception {
		token = getParamS("token", "");
		org.json.JSONArray jsonRet = new org.json.JSONArray();
		String usercodeDelegate = UserDelegation.getDelegationForUser(token);
		if (!usercodeDelegate.equalsIgnoreCase("0")) {
			String[] userCodeDelegateList = usercodeDelegate.split(",");
			for (int i = 0; i < userCodeDelegateList.length; i++) {
				jsonRet.put(CTSUtilities
						.getJsonObjectData(new CTSTransferEntity(new UserAPI(userCodeDelegateList[i]), "")));
			}
		}
		processJsonA(jsonRet);
	}

	public void cmd_getextracorrespondencedata() throws IOException {
		token = getParamS("token", "");
		folderId = getParamS("folderId", "");
		processJsonO(new CTSGridRecord().getExtraCorrespondenceData(folderId));
	}

	@SuppressWarnings("unused")
	public void cmd_delegatedusernodes() throws Exception {
		token = getParamS("token", "");
		String delegatedGctId = getParamS("delegatedGctId", "");
		String delegatedDepartment = getParamS("delegatedDepartment", "");
		if (delegatedDepartment == "") {
			HashMap<String, String> delegatedDep = CurrentCTSPreferences.getUserDepartementsRoleAPI(delegatedGctId);
			delegatedDepartment = delegatedDep.entrySet().iterator().next().getValue();
		}
		processJsonA(new CTSNode().getUserNodesDelegation(delegatedGctId, CTSUtilities.getTreeStructure(delegatedGctId),
				delegatedDepartment));
	}

	public void cmd_menuitemslist() throws Exception {
		token = getParamS("token", "");
		boolean ctsDelegationMode = Boolean.valueOf(CurrentESSession.getAttributeString("ctsDelegationMode", "false"));
		if (!ctsDelegationMode) {
			processJsonA(new CTSAction().getMenuItemsList(token));
		}
	}

	public void cmd_inboxnode() throws Exception {
		token = getParamS("token", "");
		String nodeId = getParamS("nodeId", "");
		String recordNumber = getParamS("recordNumber", "");
		String pageSize = getParamS("pageSize", "");
		processJsonO(new org.json.JSONObject().put("InboxNodeResult",
				new CTSGridRecord().getInboxNode(token, nodeId, recordNumber, pageSize)));
	}

	public void cmd_delegatedinboxnode() throws Exception {
		token = getParamS("token", "");
		String nodeId = getParamS("nodeId", "");
		String delegatedGctId = getParamS("delegatedGctId", "");
		String recordNumber = getParamS("recordNumber", "");
		String pageSize = getParamS("pageSize", "");
		processJsonO(new org.json.JSONObject().put("DelegatedInboxNodeResult",
				new CTSGridRecord().getInboxNode(delegatedGctId, nodeId, recordNumber, pageSize)));
	}

	public void cmd_viewactions() throws Exception {
		token = getParamS("token", "");
		String viewName = getParamS("viewName", "");
		String pageName = getParamS("viewName", "");
		if (!getParamS("pageName", "").equals("")) {
			pageName = getParamS("pageName", "");
		}
		String categoryId = getParamS("categoryId", "");
		String statusId = getParamS("statusId", "");
		String nodeId = getParamS("nodeId", "");
		String nodeName = getParamS("nodeName", "");
		if (categoryId.equals("") && !nodeName.equals("")) {
			categoryId = String.valueOf(
					CtsStaticData.getInstance().getCtsMenusMapNAME().get(nodeName).getMenu().getMenu().getMenuID());
		}
		if (!nodeId.equals("") && !nodeId.equals(categoryId)) {
			viewName = CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_WORKSPACE;
			categoryId = nodeId;
		}
		processJsonA(new CTSAction().getViewActions(token, viewName, categoryId, statusId, pageName));
	}

	public void cmd_fillhiddenvalues() throws Exception {
		String token = getParamS("token", "");
		String nodeId = getParamS("nodeId", "");
		String nodeName = getParamS("nodeName", "");
		processJsonA(new CTSNode().getHiddenValues(nodeId, nodeName));
	}

	// public void cmd_checkdocumentuserpermission() throws Exception {
	// token = getParamS("token", "");
	// String mode = getParamS("mode", "");
	// String delegatedUserGctId = getParamS("delegatedUserGctId", "");
	// transferId = getParamS("transferId", "");
	// folderId = getParamS("documentId", "");
	// DBUtil dbUtil = null;
	// ResultSet rs = null;
	// String canOpen = "false";
	// try {
	// dbUtil = new DBUtil("CTS");
	//
	// String accessAll = (String) CurrentESSession.getAttribute("ACCESS_ALL");
	// String userAccessAll = (String)
	// CurrentESSession.getAttribute("USER_ACCESS_ALL");
	// String branchId = (String) CurrentESSession.getAttribute("branch_id");
	// if (accessAll != null && accessAll.equals("1")) {
	// canOpen = "true";
	// } else {
	// JSONArray deps = CTSTransferEntity.getAllRolesByUserId(token);
	// List<String> depsLst = new ArrayList<String>();
	// for (int i = 0; i < deps.length(); i++) {
	// JSONObject dep = (JSONObject) deps.get(i);
	// String depName = dep.getString("RoleKey");
	// depsLst.add("'" + depName + "'");
	// }
	//
	// String depCommSep = StringUtils.join(depsLst, ',');
	// StringBuffer sb = new StringBuffer();
	// sb.append("select * From csfolder where dkey = " + folderId);
	// sb.append("and ( ");
	// sb.append("dkey in (select folder_id from cts_transfer where folder_id = " +
	// folderId);
	// sb.append(" and (transfer_from_dept in (" + depCommSep + ") or
	// transfer_to_dept in (" + depCommSep+"))) ");
	// if("true".equals(userAccessAll))
	// {
	// sb.append(" or dkey in (select folder_id from cts_transfer where folder_id =
	// "+folderId+" and (transfer_from_dept in (select name from portal_momra.csrole
	// where branch_id = "+branchId+") or transfer_to_dept in (select name from
	// portal_momra.csrole where branch_id = "+branchId+")))");
	// }
	// sb.append(" )");
	//
	// rs = dbUtil.execQuery(sb.toString());
	// canOpen = rs.next() ? "true" : "false";
	// }
	//
	// if (canOpen.equals("true")) {
	// if ("Inbox".equals(mode)) {
	// Transfer transfer = new Transfer(transferId);
	// transfer.updateOpenedBy(transferId, CurrentESSession.getUserCode(),
	// delegatedUserGctId);
	// }
	// }
	//
	// processString(canOpen);
	// } finally {
	// DBUtil.closeRS(rs);
	// DBUtil.close(dbUtil);
	// }
	// }

	public void cmd_checklockcorrespondence() throws Exception {
		folderId = getParamS("documentId", "");
		transferId = getParamS("transferId", "");
		FolderLock lock = new FolderLock();
		lock.setAttribute("TRANSFER_ID", transferId);
		lock.setAttribute("FOLDER_ID", folderId);
		int count = lock.checkExisitingLock();
		processString(String.valueOf(count));
	}

	// public void cmd_gettransferbyid() throws Exception {
	// String token = getParamS("token", "");
	// String transferId = getParamS("transferId", "");
	// String documentId = getParamS("documentId", "");
	//
	// processJsonO(new CTSGridRecord().getTransferById(transferId));
	// callAuditTrail(documentId, transferId, "", "", "SEND", "loadmytask");
	// }

	public void cmd_indexes() throws Exception {
		token = getParamS("token", "");

		transferId = getParamS("transferId", "");
		String fromInternal = getParamS("fromInternal", "");
		String toInternal = getParamS("toInternal", "");
		String showContacts = getParamS("showContacts", "");
		processJsonO(new CTSAttributes().getAttributes(transferId, fromInternal, toInternal));
	}

	public void cmd_getentities() throws Exception {
		String internal = getParamS("IsInternal", "");
		String entityId = getParamS("EntityId", "");
		String isCC = getParamS("IsCC", "");

		org.json.JSONObject jsonRet = new org.json.JSONObject();

		jsonRet.put("Entity", CTSTransferEntity.getEntities(internal));
		jsonRet.put("Recipient", CTSTransferEntity.getSelectedRecipients(entityId, internal, isCC));

		processJsonO(jsonRet);
	}

	public void cmd_documenttracking() throws Exception {
		token = getParamS("token", "");
		folderId = getParamS("documentId", "");
		String delegatedId = getParamS("delegatedId", "");
		processJsonA(new CTSTracking().getTracking(folderId));
	}

	public void cmd_linkedmailslist() throws Exception {
		token = getParamS("token", "");
		folderId = getParamS("documentId", "");
		processJsonO(new org.json.JSONObject().put("LinkedMailsListResult",
				new CTSLinkedMail().getLinkedMailList(folderId)));
		// callAuditTrail(folderId, "", "", "", "SEND", "linkedmailslist");
	}

	public void cmd_getnotes() throws Exception {
		token = getParamS("token", "");
		folderId = getParamS("docId", "");
		processJsonA(new CTSNotes().getNotes(folderId));
		// callAuditTrail(folderId, "", "", "", "SEND", "loadnoteslist");
	}

	public void cmd_saveentitiestogroup() throws Exception {
		org.json.JSONObject ret = new org.json.JSONObject();
		String groupId = getParamS("groupId", "");
		String entityType = getParamS("entityType", "");
		String selectedEntities = getParamS("selectedEntities", "");
		try {
			String[] entities = selectedEntities.split(",");
			for (int i = 0; i < entities.length; i++) {
				new CTSGroupDetails().saveGroupDetails(groupId, entityType, entities[i]);
			}
			ret.put("STATUS", "OK");
		} catch (Exception e) {
			e.printStackTrace();
			ret.put("STATUS", "ERROR");
			ret.put("MESSAGE", e.getMessage());
		}
		processJsonO(ret);
	}

	public void cmd_getdocumentattachements() throws Exception {
		token = getParamS("token", "");
		folderId = getParamS("documentId", "");

		// callAuditTrail(folderId, "", "", "", "SEND", "getdocumentattachements");
		processJsonO(new org.json.JSONObject().put("GetDocumentAttachementsResult",
				CTSDocumentAttachment.getFolders(folderId)));
	}

	public void cmd_addressbookalliexternalstructures() throws Exception {
		processJsonA(CTSTransferEntity.getAllExternalOrganizations());
	}

	public void cmd_addressbookallinternalstructuresandcontactsforjstree() throws Exception {

		String id = getParamS("id", "");
		String privacy = getParamS("privacy", "");
		CTSCService ctscService = null;
		DBUtil dbUtil = null;
		DBUtil dbUtil3 = null;
		ResultSet rs = null;
		ResultSet rs3 = null;
		JSONArray jsonRet = null;
		String department = "";
		String isSender = "";
		String sqlQuery = "";
		String sqlQueryFilter = "";
		String parentRoleId = "";
		String roleId = "";
		String fullNameAr = "";
		String receivingDep = "";
		String isSendAllEmp = "";

		Gson gson = new GsonBuilder().serializeNulls().create();

		try {
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			department = CurrentCTSPreferences.getUserDepartement();
			dbUtil = new DBUtil();
			jsonRet = new JSONArray();
			org.json.JSONObject object = null;
			org.json.JSONObject object2 = null;
			String deptName = "";
			String deptId = "";
			boolean isEnabled = false;

			isSender = CurrentESSession.getAttributeString("cts_user_is_sender", "false");
			isSendAllEmp = (String) CurrentESSession.getAttribute("cts_send_all_emp");

			if ("true".equals(isSender)) {
				sqlQuery = "SELECT  RO.DKEY ROLEORGID, RO.ROLE_NAME ROLE_NAME, CSR.DESCRIPTION_AR FULL_NAME_AR , RO.PARENT_ROLE PARENT_ROLE , "
						+ " CSR2.DKEY PARENT_ROLE_ID ,  NVL(SR.REC_DEPART_ID , CSR.DKEY) REC_DEPART_ID , NVL(SR.REC_DEPART_NAME , CSR.NAME) REC_DEPART_NAME , NVL2(SR.REC_DEPART_NAME, 'false' , 'true') DISABLE "
						+ " ,NVL(RO3.NODES , 0)NODES  FROM " + ctsSchema + ".CTS_ROLE_ORG RO INNER JOIN " + schema
						+ ".CSROLE CSR ON (RO.ROLE_NAME = CSR.NAME) " + "LEFT JOIN " + schema
						+ ".CSROLE CSR2 ON(RO.PARENT_ROLE = CSR2.NAME) " + "LEFT JOIN " + ctsSchema
						+ ".CTS_SEND_RULES SR ON(SR.REC_DEPART_NAME = CSR.NAME AND SR.SEND_DEPART_NAME = '" + department
						+ "')" + " LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM  " + ctsSchema
						+ ".CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 ON(RO3.ROLE_NAME = RO.ROLE_NAME) ";
				if (id != null) {
					if (id.equals("#") || id.isEmpty())
						sqlQuery += " WHERE RO.PARENT_ROLE IS NULL ";
					else
						sqlQuery += " WHERE RO.PARENT_ROLE = '" + id + "'";
				}

				sqlQuery += " ORDER BY REC_DEPART_ID ";

				rs = dbUtil.execQuery(sqlQuery + sqlQueryFilter);

				while (rs.next()) {

					object2 = new JSONObject();
					object2.put("Name", rs.getString("FULL_NAME_AR") + "-" + rs.getString("ROLE_NAME"));
					object2.put("IsContact", "false");
					object2.put("Type", "Role");
					object2.put("StructureReceiver", "false");
					object2.put("StructureSender", "false");
					object2.put("Code", rs.getString("ROLEORGID"));
					object2.put("GctId", rs.getString("REC_DEPART_ID"));
					object2.put("Id", rs.getString("ROLEORGID"));
					object2.put("parent", rs.getString("PARENT_ROLE") == null ? "#" : rs.getString("PARENT_ROLE"));

					JSONObject object3 = new JSONObject();
					if (rs.getString("DISABLE").equalsIgnoreCase("true")) {
						object3.put("disabled", true);
					} else {
						object3.put("disabled", false);
						deptId = rs.getString("PARENT_ROLE_ID");
						deptName = rs.getString("PARENT_ROLE");
						isEnabled = true;
					}

					object2.put("IsCustomStructure", "");
					object2.put("IsDefaultSender", "");
					object2.put("roleNumber", rs.getString("ROLE_NAME"));
					object2.put("PrivacyLevel", "");

					object = new JSONObject();
					object.put("id", rs.getString("ROLE_NAME"));
					object.put("children", rs.getLong("NODES") > 0 || isEnabled ? true : false);
					object.put("text", rs.getString("FULL_NAME_AR") + "-" + rs.getString("ROLE_NAME"));
					object.put("icon", "apps/ctsc/images/Resources/organisation.png");
					object.put("state", object3);
					object.put("data", object2);

					jsonRet.put(object);
				}
			}

			if (isSendAllEmp != null && "true".equals(isSendAllEmp)) {

				if ((!isEnabled && department.equalsIgnoreCase(id)) || jsonRet.length() == 0) {
					isEnabled = true;
					deptName = id;
					if (department.equalsIgnoreCase(id)) {
						deptId = CurrentESSession.getAttributeString("ctsDepartmentID", "");
					} else {
						deptId = " (SELECT DKEY FROM " + schema + ".CSROLE WHERE NAME = '" + deptName + "') ";
					}
				}

				if (isEnabled) {

					dbUtil3 = new DBUtil(ctscService.getDBName());

					String sqlUserRole = " SELECT u.dkey USERKEY, u.USERCODE USERCODE,   u.FIRSTNAME_AR||' '|| u.LASTNAME_AR FULL_NAME_AR,   ur.STRUC_RECEIVER STRUC_RECEIVER,   ur.STRUC_SENDER STRUC_SENDER,   ur.PRIVACY PRIVACY,   ur.ROLEKEY ROLEKEY  , cr.NAME "
							+ " FROM " + schema + ".CSUSERROLES ur, " + schema + ".CSUSER u , " + schema
							+ ".CSROLE  cr WHERE ur.USERKEY = u.dkey and ur.active = 'true' "
							+ " and ur.rolekey = cr.DKEY and ur.rolekey in (select REC_DEPART_ID from (select subtbl.*, csr.DESCRIPTION_AR FULL_NAME_AR, csrP.dkey PARENT_ROLE_ID   "
							+ " from (SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,  SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE "
							+ " FROM " + ctsSchema + ".CTS_SEND_RULES SR INNER JOIN " + ctsSchema
							+ ".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME WHERE SEND_DEPART_NAME IN ('"
							+ deptName + "') "
							+ " AND FLAG_RECEIVE = 0 AND SEND_ORG_ID <> -1 UNION SELECT  SR.DKEY AS ROLEORGID, SR.REC_DEPART_NAME, "
							+ " SR.REC_ORG_ID, SR.REC_DEPART_ID, SR.REC_DEPART_NAME AS PARENT_ROLE FROM " + ctsSchema
							+ ".CTS_SEND_RULES SR WHERE SEND_DEPART_NAME IN ('" + deptName + "')  "
							+ " AND FLAG_RECEIVE = 0 AND SR.REC_ORG_NAME ='-1' AND SEND_ORG_ID <> -1 UNION SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,   "
							+ " SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE FROM " + ctsSchema
							+ ".CTS_SEND_RULES SR INNER JOIN " + ctsSchema
							+ ".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME " + " WHERE RO.ROLE_NAME IN ('"
							+ deptName + "')  AND SEND_ORG_ID <> -1 ) subtbl left join " + schema
							+ ".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , " + schema + ".CSROLE csr  "
							+ "  where csr.DKEY = subtbl.REC_DEPART_ID))  and ur.rolekey = " + deptId
							+ " ORDER BY u.dkey DESC ";

					rs3 = dbUtil3.execQuery(sqlUserRole);

					while (rs3.next()) {
						if (rs3.getString("USERCODE") != "admin" && rs3.getString("USERCODE") != "guest") {

							String parentId = rs3.getString("ROLEKEY");
							String uId = rs3.getString("USERKEY");
							Long userPrivacy = rs3.getLong("PRIVACY");

							if (userPrivacy >= Long.parseLong(privacy)) {
								object2 = new JSONObject();
								object2.put("Code", rs3.getString("USERCODE"));
								object2.put("ForGrouping", "false");
								object2.put("Name", rs3.getString("FULL_NAME_AR") + " - " + deptName);
								object2.put("IsContact", "true");
								object2.put("IsCustomStructure", "false");
								object2.put("IsDefaultSender", "");
								object2.put("PrivacyLevel", rs3.getString("PRIVACY"));
								object2.put("StructureReceiver", rs3.getString("STRUC_RECEIVER"));
								object2.put("StructureSender", rs3.getString("STRUC_SENDER"));
								object2.put("Type", "User");
								if (!parentId.isEmpty()) {
									id = parentId + "_" + uId;
									object2.put("Id", id);
								}
								object2.put("roleNumber", rs3.getString("NAME"));
								object2.put("state", "");
								object2.put("GctId", uId);
								object2.put("parent", deptName);

								object = new JSONObject();
								object.put("id", uId);
								object.put("text", rs3.getString("FULL_NAME_AR") + " - " + deptName);
								object.put("icon", "apps/ctsc/images/Resources/business-contact.png");
								object.put("data", object2);

								jsonRet.put(object);
							}
						}
					}

					isEnabled = false;
					deptId = "";
					deptName = "";
				}
			} else {

				if (department.equalsIgnoreCase(id)) {

					dbUtil3 = new DBUtil(ctscService.getDBName());

					String sqlUserRole = " SELECT u.dkey USERKEY, u.USERCODE USERCODE,   u.FIRSTNAME_AR||' '|| u.LASTNAME_AR FULL_NAME_AR,   ur.STRUC_RECEIVER STRUC_RECEIVER,   ur.STRUC_SENDER STRUC_SENDER,   ur.PRIVACY PRIVACY,   ur.ROLEKEY ROLEKEY "
							+ " FROM " + schema + ".CSUSERROLES ur, " + schema
							+ ".CSUSER u WHERE ur.USERKEY = u.dkey and ur.active = 'true' "
							+ " and ur.rolekey in (select REC_DEPART_ID from (select subtbl.*, csr.DESCRIPTION_AR FULL_NAME_AR, csrP.dkey PARENT_ROLE_ID   "
							+ " from (SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,  SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE "
							+ " FROM " + ctsSchema + ".CTS_SEND_RULES SR INNER JOIN " + ctsSchema
							+ ".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME WHERE SEND_DEPART_NAME IN ('"
							+ department + "') "
							+ " AND FLAG_RECEIVE = 0 AND SEND_ORG_ID <> -1 UNION SELECT  SR.DKEY AS ROLEORGID, SR.REC_DEPART_NAME, "
							+ " SR.REC_ORG_ID, SR.REC_DEPART_ID, SR.REC_DEPART_NAME AS PARENT_ROLE FROM " + ctsSchema
							+ ".CTS_SEND_RULES SR WHERE SEND_DEPART_NAME IN ('" + department + "')  "
							+ " AND FLAG_RECEIVE = 0 AND SR.REC_ORG_NAME ='-1' AND SEND_ORG_ID <> -1 UNION SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,   "
							+ " SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE FROM " + ctsSchema
							+ ".CTS_SEND_RULES SR INNER JOIN " + ctsSchema
							+ ".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME " + " WHERE RO.ROLE_NAME IN ('"
							+ department + "')  AND SEND_ORG_ID <> -1 ) subtbl left join " + schema
							+ ".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , " + schema + ".CSROLE csr  "
							+ "  where csr.DKEY = subtbl.REC_DEPART_ID))  and ur.rolekey = "
							+ CurrentESSession.getAttributeString("ctsDepartmentID", "") + " ORDER BY u.dkey DESC ";

					rs3 = dbUtil3.execQuery(sqlUserRole);

					while (rs3.next()) {
						if (rs3.getString("USERCODE") != "admin" && rs3.getString("USERCODE") != "guest") {

							String parentId = rs3.getString("ROLEKEY");
							String uId = rs3.getString("USERKEY");
							Long userPrivacy = rs3.getLong("PRIVACY");

							if (userPrivacy >= Long.parseLong(privacy)) {
								object2 = new JSONObject();
								object2.put("Code", rs3.getString("USERCODE"));
								object2.put("ForGrouping", "false");
								object2.put("Name", rs3.getString("FULL_NAME_AR") + " - "
										+ CurrentESSession.getAttributeString("ctsDepartment_ar", ""));
								object2.put("IsContact", "true");
								object2.put("IsCustomStructure", "false");
								object2.put("IsDefaultSender", "");
								object2.put("parent", department);
								object2.put("PrivacyLevel", rs3.getString("PRIVACY"));
								object2.put("StructureReceiver", rs3.getString("STRUC_RECEIVER"));
								object2.put("StructureSender", rs3.getString("STRUC_SENDER"));
								object2.put("Type", "User");
								if (!parentId.isEmpty()) {
									id = parentId + "_" + uId;
									object2.put("Id", id);
								}
								object2.put("roleNumber", CurrentESSession.getAttributeString("ctsDepartment_ar", ""));
								object2.put("state", "");
								object2.put("GctId", uId);
								object2.put("parent", department);

								object = new JSONObject();
								object.put("id", uId);
								object.put("text", rs3.getString("FULL_NAME_AR") + " - "
										+ CurrentESSession.getAttributeString("ctsDepartment_ar", ""));
								object.put("icon", "apps/ctsc/images/Resources/business-contact.png");
								object.put("data", object2);

								jsonRet.put(object);
							}
						}
					}
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(dbUtil);
			DBUtil.close(dbUtil3);
			DBUtil.closeRS(rs);
			DBUtil.closeRS(rs3);
		}

		String res = gson.toJson(jsonRet);
		int len = jsonRet.length();
		processJsonA(jsonRet);
	}

	public void cmd_addressbookallinternalstructuresandcontactsforjstreebysearch() throws Exception {

		String id = getParamS("id", "");
		String privacy = getParamS("privacy", "");
		CTSCService ctscService = null;
		DBUtil dbUtil = null;
		DBUtil dbUtil3 = null;
		ResultSet rs = null;
		ResultSet rs3 = null;
		JSONArray jsonRet = null;
		String department = "";
		String isSender = "";
		String sqlQuery = "";
		String sqlQueryFilter = "";
		String parentRoleId = "";
		String roleId = "";
		String fullNameAr = "";
		String receivingDep = "";

		Gson gson = new GsonBuilder().serializeNulls().create();

		try {
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			department = CurrentCTSPreferences.getUserDepartement();
			dbUtil = new DBUtil();
			jsonRet = new JSONArray();
			org.json.JSONObject object = null;
			org.json.JSONObject object2 = null;

			isSender = CurrentESSession.getAttributeString("cts_user_is_sender", "false");
			if ("true".equals(isSender)) {
				sqlQuery = "SELECT  RO.DKEY ROLEORGID, RO.ROLE_NAME ROLE_NAME, CSR.DESCRIPTION_AR FULL_NAME_AR , RO.PARENT_ROLE PARENT_ROLE , "
						+ " CSR2.DKEY PARENT_ROLE_ID ,  NVL(SR.REC_DEPART_ID , CSR.DKEY) REC_DEPART_ID , NVL(SR.REC_DEPART_NAME , CSR.NAME) REC_DEPART_NAME , NVL2(SR.REC_DEPART_NAME, 'false' , 'true') DISABLE "
						+ " ,NVL(RO3.NODES , 0)NODES  FROM " + schema + ".CTS_ROLE_ORG RO INNER JOIN " + schemaportal
						+ ".CSROLE CSR ON (RO.ROLE_NAME = CSR.NAME) " + "LEFT JOIN " + schemaportal
						+ ".CSROLE CSR2 ON(RO.PARENT_ROLE = CSR2.NAME) " + "INNER JOIN " + schema
						+ ".CTS_SEND_RULES SR ON(SR.REC_DEPART_NAME = CSR.NAME AND SR.SEND_DEPART_NAME = '" + department
						+ "')" + " LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM  " + schema
						+ ".CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 ON(RO3.ROLE_NAME = RO.ROLE_NAME) "
						+ " WHERE RO.ROLE_NAME LIKE '%" + id + "%' OR CSR.DESCRIPTION_AR LIKE '%" + id
						+ "%'  ORDER BY REC_DEPART_ID ";

				rs = dbUtil.execQuery(sqlQuery + sqlQueryFilter);

				while (rs.next()) {

					object2 = new JSONObject();
					object2.put("Name", rs.getString("FULL_NAME_AR") + "-" + rs.getString("ROLE_NAME"));
					object2.put("IsContact", "false");
					object2.put("Type", "Role");
					object2.put("StructureReceiver", "false");
					object2.put("StructureSender", "false");
					object2.put("Code", rs.getString("ROLEORGID"));
					object2.put("Id", rs.getString("ROLEORGID"));
					object2.put("GctId", rs.getString("REC_DEPART_ID"));
					object2.put("parent", rs.getString("PARENT_ROLE") == null ? "#" : rs.getString("PARENT_ROLE"));

					object2.put("IsCustomStructure", "");
					object2.put("IsDefaultSender", "");
					object2.put("roleNumber", rs.getString("ROLE_NAME"));
					object2.put("PrivacyLevel", "");

					object = new JSONObject();
					object.put("id", rs.getString("ROLE_NAME"));
					object.put("children", rs.getLong("NODES") > 0 ? true : false);
					object.put("text", rs.getString("FULL_NAME_AR") + "-" + rs.getString("ROLE_NAME"));
					object.put("icon", "apps/ctsc/images/Resources/organisation.png");
					object.put("data", object2);

					jsonRet.put(object);
				}
			}

			dbUtil3 = new DBUtil(ctscService.getDBName());

			String sqlUserRole = " SELECT u.dkey USERKEY, u.USERCODE USERCODE,   u.FIRSTNAME_AR||' '|| u.LASTNAME_AR FULL_NAME_AR,   ur.STRUC_RECEIVER STRUC_RECEIVER,   ur.STRUC_SENDER STRUC_SENDER,   ur.PRIVACY PRIVACY,   ur.ROLEKEY ROLEKEY "
					+ " FROM " + schemaportal + ".CSUSERROLES ur, " + schemaportal
					+ ".CSUSER u WHERE ur.USERKEY = u.dkey and ur.active = 'true' "
					+ " and ur.rolekey in (select REC_DEPART_ID from (select subtbl.*, csr.DESCRIPTION_AR FULL_NAME_AR, csrP.dkey PARENT_ROLE_ID   "
					+ " from (SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,  SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE "
					+ " FROM " + schema + ".CTS_SEND_RULES SR INNER JOIN " + schema
					+ ".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME WHERE SEND_DEPART_NAME IN ('" + department
					+ "')  AND FLAG_RECEIVE = 0 AND SEND_ORG_ID <> -1 UNION SELECT  SR.DKEY AS ROLEORGID, SR.REC_DEPART_NAME, "
					+ " SR.REC_ORG_ID, SR.REC_DEPART_ID, SR.REC_DEPART_NAME AS PARENT_ROLE FROM " + schema
					+ ".CTS_SEND_RULES SR WHERE SEND_DEPART_NAME IN ('" + department + "')  "
					+ " AND FLAG_RECEIVE = 0 AND SR.REC_ORG_NAME ='-1' AND SEND_ORG_ID <> -1 UNION SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,   "
					+ " SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE FROM " + schema
					+ ".CTS_SEND_RULES SR INNER JOIN " + schema
					+ ".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME " + " WHERE RO.ROLE_NAME IN ('"
					+ department + "')  AND SEND_ORG_ID <> -1 ) subtbl left join " + schemaportal
					+ ".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , " + schemaportal + ".CSROLE csr  "
					+ "  where csr.DKEY = subtbl.REC_DEPART_ID))  and ur.rolekey = "
					+ CurrentESSession.getAttributeString("ctsDepartmentID", "") + " AND (u.FIRSTNAME_AR LIKE '%" + id
					+ "%' OR u.LASTNAME_AR LIKE '%" + id + "%')  ORDER BY u.dkey DESC ";

			rs3 = dbUtil3.execQuery(sqlUserRole);

			while (rs3.next()) {
				if (rs3.getString("USERCODE") != "admin" && rs3.getString("USERCODE") != "guest") {

					String parentId = rs3.getString("ROLEKEY");
					String uId = rs3.getString("USERKEY");
					Long userPrivacy = rs3.getLong("PRIVACY");

					if (userPrivacy >= Long.parseLong(privacy)) {
						object2 = new JSONObject();
						object2.put("Code", rs3.getString("USERCODE"));
						object2.put("ForGrouping", "false");
						object2.put("Name", rs3.getString("FULL_NAME_AR") + " - "
								+ CurrentESSession.getAttributeString("ctsDepartment_ar", ""));
						object2.put("IsContact", "true");
						object2.put("IsCustomStructure", "false");
						object2.put("IsDefaultSender", "");
						object2.put("parent", department);
						object2.put("PrivacyLevel", rs3.getString("PRIVACY"));
						object2.put("StructureReceiver", rs3.getString("STRUC_RECEIVER"));
						object2.put("StructureSender", rs3.getString("STRUC_SENDER"));
						object2.put("Type", "User");
						if (!parentId.isEmpty()) {
							id = parentId + "_" + uId;
							object2.put("Id", id);
						}
						object2.put("roleNumber", CurrentESSession.getAttributeString("ctsDepartment_ar", ""));
						object2.put("state", "");
						object2.put("GctId", uId);
						object2.put("parent", department);

						object = new JSONObject();
						object.put("id", uId);
						object.put("text", rs3.getString("FULL_NAME_AR") + " - "
								+ CurrentESSession.getAttributeString("ctsDepartment_ar", ""));
						object.put("icon", "apps/ctsc/images/Resources/business-contact.png");
						object.put("data", object2);

						jsonRet.put(object);
					}
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(dbUtil);
			DBUtil.close(dbUtil3);
			DBUtil.closeRS(rs);
			DBUtil.closeRS(rs3);
		}

		String res = gson.toJson(jsonRet);
		int len = jsonRet.length();
		processJsonA(jsonRet);
	}

	public void cmd_addressbookallinternalstructuresandcontacts() throws Exception {
		processJsonA(CTSTransferEntity.getAllOrganizationsAndContactsBySendingRules(getParamS("search", ""),
				getParamS("search", ""), getParamS("transferIds", ""), false));
	}

	public void cmd_addressbookallinternalstructuresonly() throws Exception {
		processJsonA(CTSTransferEntity.getAllOrganizationsAndContactsBySendingRules(getParamS("search", ""),
				getParamS("search", ""), getParamS("transferIds", ""), true));
	}

	public void cmd_deletegroup() throws Exception {
		String groupId = getParamS("groupId", "");
		DBUtil db = null;
		try {
			db = new DBUtil("CTS");
			org.json.JSONArray jArray = new org.json.JSONArray();
			String sql = "DELETE FROM CTS_GROUP_DETAILS WHERE GROUP_ID = ('" + groupId + "')";
			db.executeUpdate(sql);
			sql = "DELETE FROM CTS_GROUP WHERE DKEY = ('" + groupId + "')";
			db.executeUpdate(sql);
			comments = "Deleted Group ID: " + groupId;
			processJsonA(jArray);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(db);
		}
	}

	public void cmd_deletestructure() throws Exception {
		String structureId = getParamS("structureId", "");
		String roleID = getParamS("roleID", "");
		DBUtil db = null;
		try {
			db = new DBUtil("CTS");

			long lRoleId = Long.parseLong(structureId);
			RoleAPI rapi = new RoleAPI(Integer.parseInt(roleID));

			FolderTransfer folderTransfer = new FolderTransfer();

			ObjectList<FolderTransfer> structureTransfers = folderTransfer
					.getFolderTransferListByStructure(rapi.getRole().getRoleName());
			if (structureTransfers.size() > 0) {
				org.json.JSONArray jArray = new org.json.JSONArray();
				org.json.JSONObject jObject = new org.json.JSONObject();
				jObject.put("ERROR", "Please complete the pending correspondences before deleting this structure !!");
				jArray.put(jObject);
				processJsonA(jArray);
			} else {
				org.json.JSONArray jArray = new org.json.JSONArray();
				String sql = "DELETE FROM CTS_ROLE_ORG WHERE DKEY = ('" + structureId + "')";
				db.executeUpdate(sql);
				comments = "Deleted structure ID '" + structureId + "' for Role with ID '" + roleID + "'.";
				processJsonA(jArray);
			}
		} finally {
			DBUtil.close(db);
		}
	}

	public void cmd_savetreestructure() throws Exception {
		org.json.JSONObject ret = new org.json.JSONObject();
		DBUtil db = new DBUtil("CTS");
		String parentRole = getParamS("parentRole", "");
		String entityType = getParamS("entityType", "");
		String selectedEntities = getParamS("selectedstructure", "");
		try {
			String[] entities = selectedEntities.split(",");
			String sql = "";
			for (int i = 0; i < entities.length; i++) {
				RoleOrg role = new RoleOrg();
				role.setAttribute("ROLE_NAME", entities[i]);
				role.setAttribute("PARENT_ROLE", parentRole);
				role.setAttribute("IS_DISABLE", "false");
				role.setAttribute("ORG_NAME", "Ever Team");
				role.setAttribute("IS_LEAF", "");
				role.save();
				addSendRole(parentRole, entities[i]);
			}
			comments = "Tree structure saved for the following entities: " + selectedEntities;
			ret.put("STATUS", "OK");
		} catch (Exception e) {
			e.printStackTrace();
			ret.put("STATUS", "ERROR");
			ret.put("MESSAGE", e.getMessage());
		} finally {
			DBUtil.close(db);
		}
		processJsonO(ret);
	}

	public void addSendRole(String parentrole, String rolename) throws SQLException {
		DBUtil db = null;
		java.sql.Connection conn = null;
		try {
			db = new DBUtil("CTS");
			CallableStatement cs = null;
			conn = db.getDBConnection();
			String roleKey = SqlTool.selectOneString("dPortal",
					" select dkey from csrole where name = '" + rolename + "'  ");
			String CTS_SENDING_RULES_AS_REC = "{ call CTS_SENDING_RULES_SEND_REC('" + parentrole + "', '" + rolename
					+ "', '" + roleKey + "') }";
			cs = conn.prepareCall(CTS_SENDING_RULES_AS_REC);
			cs.execute();

		} catch (SQLException | ESException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			conn.close();
			DBUtil.close(db);
		}

	}

	public void cmd_createorupdateuser() throws Exception {
		String user = getParamS("user", "");
		org.json.JSONObject jsonObject = new org.json.JSONObject(user);
		org.json.JSONArray jsonArray = jsonObject.getJSONArray("user");
		org.json.JSONObject userObject = jsonArray.getJSONObject(0);

		String FirstName = (String) userObject.get("FirstName");
		String LastName = (String) userObject.get("LastName");
		String FirstNameAr = (String) userObject.get("FirstNameAr");
		String LastNameAr = " ";// (String) userObject.get("LastNameAr");
		String UserCode = (String) userObject.get("UserCode");
		String Email = (String) userObject.get("Email");
		String Phone = (String) userObject.get("Phone");
		String ContactPrivacyLevel = (String) userObject.get("ContactPrivacyLevel");
		String Language = (String) userObject.get("Language");
		String OtherStructureSearch = String.valueOf(userObject.get("OtherStructureSearch"));
		String ShowHijriCalendar = String.valueOf(userObject.get("ShowHijriCalendar"));
		String ShowGregorianCalendar = String.valueOf(userObject.get("ShowGregorianCalendar"));
		String StructureReceiver = String.valueOf(userObject.get("StructureReceiver"));
		String StructureSender = String.valueOf(userObject.get("StructureSender"));
		String DesignatedPerson = String.valueOf(userObject.get("DesignatedPerson"));
		String Password = userObject.has("Password") ? (String) userObject.get("Password") : "";
		String userId = (String) userObject.get("CntId");
		String deptId = (String) userObject.get("deptId");

		String inboxType = (String) userObject.get("InboxType");
		DBUtil db = null;
		try {
			db = new DBUtil("dPortal");
			org.json.JSONArray jArray = new org.json.JSONArray();
			String sql = "";
			if ((userId == null) || ("".equals(userId))) {
				String trans = null;

				Password storepsw = new Password(Password, trans);
				try {
					storepsw.convert(PassConfig.getPassTransforms("CSUSER"));
				} catch (Exception e) {
					clsStaticData.tra.info("NormalizePasswordFieldsToStore : " + e.getMessage());
				}
				Password = storepsw.toString();
				trans = storepsw.getPassTransforms().toString();

				sql = "INSERT INTO CSUSER (USERCODE,PASSWORD,LASTNAME,FIRSTNAME,ROLE,MOBILE,EMAIL,LANGUAGE,FIRSTMENU,STYLESHEET,DCHARSET,APPNAME,USRSTATUS,PASSTRANS,HOMEPAGE,LASTNAME_AR,FIRSTNAME_AR,SHOWHIJRI,ONE_INBOX) values ('"
						+

						UserCode + "'," + "'" + Password + "'," + "'" + LastName + "'," + "'" + FirstName + "'," + "'"
						+ deptId + "'," + "'" + Phone + "'," + "'" + Email + "'," + "'" + Language + "'," + "'CTS',"
						+ "'default.css'," + "'utf-8'," + "'CTS'," + "'VALID'," + "'" + trans + "'," + "'home'," + "'"
						+ LastNameAr + "'," + "'" + FirstNameAr + "'," + "'" + ShowHijriCalendar + "'," + "'"
						+ inboxType + "')";

				db.executeUpdate(sql);

				sql = "INSERT INTO CSUSERROLES (USERKEY,ROLEKEY,PERM,PRIVACY,STRUC_RECEIVER,STRUC_SENDER,DESIGNATED_PERSON,OTHER_STRUC_SEARCH) values ((select max(DKEY) from CSUSER),'"
						+

						deptId + "'," + "'yes', '" + ContactPrivacyLevel + "'," + "'" + StructureReceiver + "'," + "'"
						+ StructureSender + "'," + "'" + DesignatedPerson + "'," + "'" + OtherStructureSearch + "')";

				db.executeUpdate(sql);
				comments = "Inserted user: " + UserCode;
			} else {
				sql =

						"UPDATE CSUSER SET LASTNAME = '" + LastName + "', " + "FIRSTNAME = '" + FirstName + "', "
								+ "PHONENBR = '" + Phone + "', " + "MOBILE = '" + Phone + "', " + "EMAIL = '" + Email
								+ "', " + "LANGUAGE = '" + Language + "', " + "LASTNAME_AR = '" + LastNameAr + "', "
								+ "FIRSTNAME_AR = '" + FirstNameAr + "', " + "SHOWHIJRI = '" + ShowHijriCalendar + "', "
								+ "ONE_INBOX = '" + inboxType + "' " + "WHERE DKEY = " + userId;

				db.executeUpdate(sql);

				sql = "UPDATE CSUSERROLES SET PRIVACY = '" + ContactPrivacyLevel + "', " + "STRUC_RECEIVER = '"
						+ StructureReceiver + "', " + "STRUC_SENDER = '" + StructureSender + "', "
						+ "DESIGNATED_PERSON = '" + DesignatedPerson + "', " + "OTHER_STRUC_SEARCH = '"
						+ OtherStructureSearch + "' " + "WHERE USERKEY = " + userId + " AND ROLEKEY = " + deptId;

				db.executeUpdate(sql);
				comments = "Updated user: " + UserCode;
			}
			processJsonA(jArray);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(db);
		}
	}

	public void cmd_deleteuser() throws Exception {
		String userId = getParamS("userId", "");
		String deptId = getParamS("deptId", "");
		DBUtil db = null;
		try {
			db = new DBUtil("dPortal");
			org.json.JSONArray jArray = new org.json.JSONArray();
			String sql = "DELETE FROM CSUSERROLES WHERE USERKEY = " + userId + " AND ROLEKEY = " + deptId;
			db.executeUpdate(sql);
			sql = "DELETE FROM CSUSER WHERE DKEY = " + userId;
			db.executeUpdate(sql);
			comments = "Deleted user ID: " + userId;
			processJsonA(jArray);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(db);
		}
	}

	public void cmd_getuserinfobyid() throws Exception {
		String userId = getParamS("userId", "");
		String deptId = getParamS("deptId", "");
		String userCode = getParamS("userCode", "");
		CTSLdap ldap = new CTSLdap(userCode);
		processJsonO(ldap.getjObjldap());
		String roleId = getParamS("roleId", "");
		DBUtil db = new DBUtil("dPortal");
		org.json.JSONArray jArray = new org.json.JSONArray();
		org.json.JSONObject jObj = new org.json.JSONObject();
		ResultSet res = null;
		String sql = "";
		try {
			sql = "SELECT * from CSUSER INNER JOIN CSUSERROLES ON CSUSER.DKEY = CSUSERROLES.USERKEY  and  CSUSERROLES.ROLEKEY = "
					+ roleId;
			if ("".equals(userCode)) {
				sql = sql + " AND CSUSER.DKEY = " + userId;
			} else {
				sql = sql + " AND CSUSER.USERCODE = '" + userCode + "'";
			}
			res = db.execQuery(sql);
			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("UserCode", res.getString("USERCODE"));
				jObj.put("FirstName", res.getString("FIRSTNAME"));
				jObj.put("LastName", res.getString("LASTNAME"));
				jObj.put("FirstNameAr", res.getString("FIRSTNAME_AR"));
				jObj.put("LastNameAr", res.getString("LASTNAME_AR"));
				jObj.put("Email", res.getString("EMAIL"));
				jObj.put("Phone", res.getString("MOBILE"));
				jObj.put("Fax", res.getString("FAXNBR"));
				jObj.put("Fax", res.getString("FAXNBR"));
				jObj.put("IsManager", res.getString("IS_MANAGER"));
				jObj.put("CntId", res.getString("DKEY"));
				jObj.put("ProfessionId", res.getString("POSITION"));
				jObj.put("ContactPrivacyLevel", res.getString("PRIVACY"));

				jObj.put("InboxType", res.getString("ONE_INBOX"));

				jObj.put("Language", res.getString("LANGUAGE"));
				if ((res.getString("OTHER_STRUC_SEARCH") == null)
						|| (res.getString("OTHER_STRUC_SEARCH").equalsIgnoreCase("false"))) {
					jObj.put("OtherStructureSearch", false);
				} else {
					jObj.put("OtherStructureSearch", true);
				}
				if ((res.getString("SHOWHIJRI") == null) || (res.getString("SHOWHIJRI").equalsIgnoreCase("false"))) {
					jObj.put("ShowHijriCalendar", false);
				} else {
					jObj.put("ShowHijriCalendar", true);
				}
				if ((res.getString("SHOWHIJRI") == null) || (res.getString("SHOWHIJRI").equalsIgnoreCase("false"))) {
					jObj.put("ShowGregorianCalendar", true);
				} else {
					jObj.put("ShowGregorianCalendar", false);
				}
				if ((res.getString("STRUC_RECEIVER") == null)
						|| (res.getString("STRUC_RECEIVER").equalsIgnoreCase("false"))) {
					jObj.put("StructureReceiver", false);
				} else {
					jObj.put("StructureReceiver", true);
				}
				if ((res.getString("STRUC_SENDER") == null)
						|| (res.getString("STRUC_SENDER").equalsIgnoreCase("false"))) {
					jObj.put("StructureSender", false);
				} else {
					jObj.put("StructureSender", true);
				}
				if ((res.getString("DESIGNATED_PERSON") == null)
						|| (res.getString("DESIGNATED_PERSON").equalsIgnoreCase("false"))) {
					jObj.put("DesignatedPerson", false);
				} else {
					jObj.put("DesignatedPerson", true);
				}
				jArray.put(jObj);
				comments = "Returned info for user: " + userCode;
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		processJsonA(jArray);
	}

	public void cmd_getuserinfobyidldap() throws Exception {
		org.json.JSONArray jArray = new org.json.JSONArray();
		String userCode = getParamS("userCode", "");
		CTSLdap ldap = new CTSLdap(userCode);
		jArray.put(ldap.getjObjldap());
		// processJsonO(ldap.getjObjldap());
		processJsonA(jArray);

	}

	public void cmd_getdepartmentuserstree() throws Exception {
		String defaultDept = getParamS("defaultDepartment", "");
		String parentId = getParamS("parentId", "");
		String roleId = getParamS("roleId", "");
		DBUtil db = new DBUtil("dPortal");
		org.json.JSONArray jArray = new org.json.JSONArray();
		org.json.JSONObject jObj = new org.json.JSONObject();
		ResultSet res = null;
		try {
			// String sql = "SELECT * FROM CSUSERROLEVIEW WHERE DKEY IN (SELECT
			// MIN(DKEY) FROM CSUSERROLEVIEW GROUP BY USERDKEY) AND USERCODE NOT
			// IN('anonymous')";
			String sql = "SELECT * FROM  CSUSERROLEVIEW  where  ROLEKEY =" + roleId;

			res = db.execQuery(sql);
			String language = CurrentESSession.getPreferedUserLanguage();
			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("id", res.getString("USERDKEY"));
				jObj.put("parent", parentId);
				if ("AR".equalsIgnoreCase(language)) {
					jObj.put("text", res.getString("FIRSTNAME_AR") + " " + res.getString("LASTNAME_AR"));
				} else {
					jObj.put("text", res.getString("FIRSTNAME") + " " + res.getString("LASTNAME"));
				}
				jArray.put(jObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		processJsonA(jArray);
	}

	public void cmd_getorgagnizationtreenode() throws Exception {

		String id = getParamS("id", "");
		String isFilltered = getParamS("isFilltered", "");
		Gson gson = new GsonBuilder().serializeNulls().create();

		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;

		List<JsTreeModel> list = new ArrayList<JsTreeModel>();
		JsTreeModel node = null;

		try {
			String sql = "SELECT RO.ROLE_NAME , RO.ROLE_ID , RO.PARENT_ROLE , RO.PARENT_ROLE_ID , RO.ROLENAME_AR  ,  NVL(RO3.NODES , 0)NODES "
					+ " FROM CTS_ROLE_ORG_LAN RO  LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 "
					+ " ON(RO3.ROLE_NAME = RO.ROLE_NAME) WHERE ";

			if (id.equals("#") || id.isEmpty())
				sql += " RO.PARENT_ROLE IS NULL ";
			else
				sql += " RO.PARENT_ROLE = '" + id + "'";

			sql += " ORDER BY RO.ROLE_ID ";

			res = db.execQuery(sql);
			String language = CurrentESSession.getPreferedUserLanguage();
			while (res.next()) {
				node = new JsTreeModel();
				node.setChildren(res.getLong("NODES") == 0 ? false : true);
				node.setId(res.getString("ROLE_NAME"));
				node.setParent(res.getString("PARENT_ROLE") == null ? "#" : res.getString("PARENT_ROLE"));
				node.setText(res.getString("ROLENAME_AR") + "-" + res.getString("ROLE_NAME"));
				node.setDkey(res.getString("ROLE_ID"));
				node.setIcon("apps/ctsc/images/Resources/organisation.png");
				node.setStructureId(res.getString("ROLE_ID"));

				list.add(node);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		String result = gson.toJson(list);
		processJson(result);
	}

	public void cmd_getorgagnizationtreenodebysearch() throws Exception {

		long index = 0;
		String id = getParamS("id", "");
		Gson gson = new GsonBuilder().serializeNulls().create();

		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;

		List<JsTreeModel> list = new ArrayList<JsTreeModel>();
		JsTreeModel node = null;
		String sql = "";
		String branch_id = CurrentESSession.getAttributeString("branch_id", "");

		try {

			if (CurrentESSession.getUserCode().equals("admin")) { // if the user is admin

				sql = " SELECT RO.ROLE_NAME , RO.ROLE_ID , RO.ROLENAME_AR  "
						+ " FROM CTS_ROLE_ORG_LAN RO where RO.ROLE_NAME LIKE '%" + id + "%' OR RO.ROLENAME_AR LIKE '%"
						+ id + "%'";

			} else { // if the user not admin

				sql = " SELECT RO.ROLE_NAME , RO.ROLE_ID , RO.ROLENAME_AR  " + " FROM CTS_ROLE_ORG_LAN RO "
						+ "where ( RO.ROLE_NAME LIKE '%" + id + "%' OR RO.ROLENAME_AR LIKE '%" + id
						+ "%' ) and ro.branch_id = " + branch_id;
			}

			res = db.execQuery(sql);
			String language = CurrentESSession.getPreferedUserLanguage();
			while (res.next()) {
				node = new JsTreeModel();
				node.setChildren(false);
				node.setId(res.getString("ROLE_NAME"));
				node.setParent("search");
				node.setText(res.getString("ROLENAME_AR") + "-" + res.getString("ROLE_NAME"));
				node.setDkey(res.getString("ROLE_ID"));
				node.setIcon("apps/ctsc/images/Resources/organisation.png");
				node.setStructureId(res.getString("ROLE_ID"));
				index++;

				list.add(node);
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		String result = gson.toJson(list);
		processJson(result);
	}

	public void cmd_getrolesfiltered() throws Exception {
		DBUtil db = new DBUtil();
		org.json.JSONArray jArray = new org.json.JSONArray();
		org.json.JSONObject jObj = new org.json.JSONObject();
		String filter = getParamS("filter", "");
		ResultSet res = null;
		try {
			String sql = "SELECT * FROM CSROLE WHERE DESCRIPTION_AR LIKE '%" + filter + "%'";
			res = db.execQuery(sql);
			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("id", res.getString("DKEY"));
				jObj.put("name", res.getString("NAME"));
				jObj.put("desc", res.getString("DESCRIPTION"));
				jObj.put("descAR", res.getString("DESCRIPTION_AR"));

				jArray.put(jObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		processJsonA(jArray);
	}

	public void cmd_getsearchrulestreenode() throws Exception {
		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;
		org.json.JSONArray jArray = new org.json.JSONArray();
		org.json.JSONObject jObj = new org.json.JSONObject();
		org.json.JSONObject jObj1 = new org.json.JSONObject();
		String userId = getParamS("userId", "");
		String branchId = CurrentESSession.getAttributeString("branch_id", "");
		try {
			StringBuffer sb = new StringBuffer();
			sb.append(
					"SELECT ROLE_NAME , PARENT_ROLE , ROLENAME_EN , ROLENAME_AR, ROLE_ID  , (select 1 from  cts_user_search us where us.role_id = ol.role_id and us.user_id = "
							+ userId
							+ ") isChecked , 'ORGANIZATION'TYPE FROM CTS_ROLE_ORG_LAN OL where OL.BRANCH_ID = '"
							+ branchId + "' or OL.role_name = 'CTS_ROLE'");

			res = db.execQuery(sb.toString());
			String language = CurrentESSession.getPreferedUserLanguage();
			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj1 = new org.json.JSONObject();
				jObj1.put("selected", "true");
				jObj.put("id", res.getString("ROLE_NAME"));
				jObj.put("parent", res.getString("PARENT_ROLE") == null ? "#" : res.getString("PARENT_ROLE"));
				jObj.put("text", res.getString("ROLENAME_" + language));
				jObj.put("icon", "apps/ctsc/images/Resources/organisation.png");
				jObj.put("type", "organization");
				jObj.put("dkey", res.getString("ROLE_ID"));
				String isChecked = res.getString("isChecked");
				if ("1".equals(isChecked)) {
					jObj.put("state", jObj1);
				}
				jArray.put(jObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		processJsonA(jArray);
	}

	public void cmd_getsendingrulestreenode() throws Exception {
		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;
		org.json.JSONArray jArray = new org.json.JSONArray();
		org.json.JSONObject jObj = new org.json.JSONObject();
		org.json.JSONObject jObj1 = new org.json.JSONObject();
		String departId = getParamS("roleId", "");
		String branchId = CurrentESSession.getAttributeString("branch_id", "");
		String ctsDepartment = CurrentESSession.getAttributeString("ctsDepartment", "");
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		try {

			String sql = "SELECT ROLE_NAME , PARENT_ROLE , ROLENAME_EN , ROLENAME_AR, ROLE_ID , BRANCH_ID , RULESTAB.STATUS isChecked , 'ORGANIZATION'TYPE FROM "
					+ ctsSchema
					+ ".CTS_ROLE_ORG_LAN OL LEFT JOIN (SELECT 1 STATUS  , sr.REC_DEPART_NAME REC_DEPART_NAME FROM "
					+ ctsSchema + ".CTS_SEND_RULES sr where sr.SEND_DEPART_ID = " + departId
					+ " and rec_org_name = 'Ever Team') RULESTAB ON( OL.Role_Name = RULESTAB.REC_DEPART_NAME)";

			if (!ctsDepartment.equals("CTS_ROLE"))
				sql += "where  ( ROLE_NAME ='CTS_ROLE'  or BRANCH_ID = " + branchId + ")  ";

			sql += "  order by OL.ROLE_ID ";
			res = db.execQuery(sql);
			String language = CurrentESSession.getPreferedUserLanguage();
			while (res.next()) {
				boolean add = false;
				jObj = new org.json.JSONObject();
				jObj1 = new org.json.JSONObject();
				jObj1.put("selected", "true");
				jObj.put("id", res.getString("ROLE_NAME"));
				jObj.put("branch", res.getString("BRANCH_ID"));
				jObj.put("parent", res.getString("PARENT_ROLE") == null ? "#" : res.getString("PARENT_ROLE"));
				jObj.put("text", res.getString("ROLENAME_" + language) + "-" + res.getString("ROLE_NAME"));
				String type = res.getString("TYPE");
				if ("ORGANIZATION".equals(type)) {
					jObj.put("icon", "apps/ctsc/images/Resources/organisation.png");
					jObj.put("type", "organization");
				} else {
					jObj.put("icon", "apps/ctsc/images/Resources/folderTree.png");
					jObj.put("type", "group");
				}
				jObj.put("dkey", res.getString("ROLE_ID"));
				String isChecked = res.getString("isChecked");
				if ("1".equals(isChecked)) {
					jObj.put("state", jObj1);
				}
				jArray.put(jObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		processJsonA(jArray);
	}

	public void cmd_deleteroleuser() throws Exception {
		org.json.JSONObject ret = new org.json.JSONObject();
		String roleId = getParamS("roleId", "");
		String selectedUsers = getParamS("selectedUsers", "");
		try {
			long lRoleId = Long.parseLong(roleId);
			RoleAPI rapi = new RoleAPI(lRoleId);

			String[] users = selectedUsers.split(",");
			for (int i = 0; i < users.length; i++) {
				long lUserId = Long.parseLong(users[i]);
				UserAPI uapi = new UserAPI(lUserId);

				/*
				 * Vector<RoleAPI> roles = uapi.getRoles(); if (roles.size() > 1) {
				 * uapi.removeRole(rapi); } else { ObjectList<FolderTransfer> userTransfers =
				 * folderTransfer .getFolderTransferList(uapi.getUser().getUserCode());
				 * ObjectList<FolderTransfer> userTransfers =
				 * this.getFolderTransferList(uapi.getUser().getUserCode()
				 * ,uapi.getRoleNames().getName() ); if (userTransfers.size() > 0) {
				 * ret.put("STATUS", "ERROR"); ret.put("MESSAGE",
				 * "User has personal pending correspondence, please let him complete them before trying to moving him from the organization !!"
				 * ); processJsonO(ret); return; } uapi.removeRole(rapi); }
				 */

				ObjectList<FolderTransfer> userTransfers = this.getFolderTransferList(uapi.getUser().getUserCode(),
						rapi.getRole().getRoleName());
				if (userTransfers.size() > 0) {
					ret.put("STATUS", "ERROR");
					ret.put("MESSAGE",
							"User has personal pending correspondence, please let him complete them before trying to moving him from the organization !!");
					processJsonO(ret);
					return;
				}
				uapi.removeRole(rapi);
			}
			ret.put("STATUS", "OK");
			comments = "Deleted users: '" + selectedUsers + "' out of Role: '" + rapi.getRole().getRoleName() + "'.";
		} catch (Exception e) {
			e.printStackTrace();
			ret.put("STATUS", "ERROR");
			ret.put("MESSAGE", e.getMessage());
		}
		processJsonO(ret);
	}

	public void cmd_savesendingroles() throws Exception {
		String SendindOrgName = getParamS("sendingOrgName", "");
		String SendingDepName = getParamS("sendingDepName", "");
		String sendingDepartment = getParamS("sendingDepartment", "");
		String branchId = CurrentESSession.getAttributeString("branch_id", "");

		JSONParser jsonParser = new JSONParser();
		org.json.JSONObject ret = new org.json.JSONObject();
		String ReceivingDepID = null;
		String ReceivingOrgName = null;
		String ReceivingDepName = null;
		String ReceivingEntityType = null;
		String type = null;
		String dkey = null;
		String branch = null;

		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;
		java.sql.Connection conn = null;
		Statement stmt = null;

		String query = "";

		try {
			RoleAPI rapi = new RoleAPI(SendingDepName);
			String SendingDepID = String.valueOf(rapi.getRole().getRoleID());
			OrganizationSendingRules orgSending = new OrganizationSendingRules();

			String ctsDepartment = CurrentESSession.getAttributeString("ctsDepartment", "");

			conn = db.getDBConnection();
			stmt = conn.createStatement();

			org.json.simple.JSONArray jar = (org.json.simple.JSONArray) jsonParser.parse(sendingDepartment.toString());
			for (int i = 0; i < jar.size(); i++) {
				org.json.simple.JSONObject jsonObj = (org.json.simple.JSONObject) jar.get(i);
				ReceivingDepName = (String) jsonObj.get("id");
				type = (String) jsonObj.get("type");
				dkey = (String) jsonObj.get("dkey");
				branch = (String) jsonObj.get("branch");
				if ("organization".equals(type)) {
					ReceivingDepID = dkey;
					ReceivingOrgName = "'Ever Team'";
				} else {
					ReceivingDepID = dkey;
					ReceivingOrgName = "-1";
				}

				query = "INSERT INTO CTS_SEND_RULES (DKEY , SEND_ORG_ID , SEND_ORG_NAME , SEND_DEPART_ID , SEND_DEPART_NAME , REC_ORG_ID , REC_ORG_NAME ,"
						+ " REC_DEPART_ID , REC_DEPART_NAME  , FLAG_RECEIVE ,REC_BRANCH_ID )values( CTS_SEND_RULES_SEQ.NEXTVAL , '1' , "
						+ ReceivingOrgName + " , " + SendingDepID + " , '" + SendingDepName + "' , " + " 1 , "
						+ ReceivingOrgName + " , '" + ReceivingDepID + "' , '" + ReceivingDepName + "' , 0  , '"
						+ branch + "' )";
				stmt.addBatch(query);

			}

			deleteSendingRules(SendingDepID);
			stmt.executeBatch();
			conn.commit();
			ret.put("success", "true");
			comments = "Saved Role: " + SendingDepName;
		} catch (Exception e) {
			e.printStackTrace();
			ret.put("success", "false");
			ret.put("ERROR", e.getMessage());
			conn.rollback();
		} finally {
			DBUtil.closeStatement(stmt);
			conn.close();
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		processJsonO(ret);
	}

	public void deleteSendingRules(String SendingDepID) {
		DBUtil db = null;

		try {
			CTSCService ctscService = null;
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String ctsDepartment = CurrentESSession.getAttributeString("ctsDepartment", "");
			String branchId = CurrentESSession.getAttributeString("branch_id", "");

			String sql = "";
			db = new DBUtil("CTS");
			if (!ctsDepartment.equals("CTS_ROLE"))
				sql = "delete from " + OrganizationSendingRules.Table.TableName + " where "
						+ OrganizationSendingRules.Table.SEND_DEPART_ID + " =" + SendingDepID + " AND REC_BRANCH_ID ="
						+ branchId;
			else
				sql = "delete from " + OrganizationSendingRules.Table.TableName + " where "
						+ OrganizationSendingRules.Table.SEND_DEPART_ID + " =" + SendingDepID;
			db.executeUpdate(sql);

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(db);
		}
	}

	public void cmd_saveusersearchstructure() throws Exception {
		String usereRoleObj = getParamS("userRole", "");
		String RoleID = null;
		String RoleName = null;
		String userName = null;
		String userId = null;
		JSONParser jsonParser = new JSONParser();
		org.json.JSONObject ret = new org.json.JSONObject();
		UserSearch userSearch = new UserSearch();
		try {
			org.json.simple.JSONArray jar = (org.json.simple.JSONArray) jsonParser.parse(usereRoleObj.toString());
			for (int i = 0; i < jar.size(); i++) {
				org.json.simple.JSONObject jsonObj = (org.json.simple.JSONObject) jar.get(i);
				RoleName = (String) jsonObj.get("roleName");
				RoleID = (String) jsonObj.get("roleId");
				userName = (String) jsonObj.get("userName");
				userId = (String) jsonObj.get("userId");
				if (i == 0) {
					userSearch.deleteusersearch(userId);
				}
				userSearch.inserusersearchstructure(userName, userId, RoleName, RoleID);
			}
			ret.put("success", "true");
			comments = "Saved user structure: " + usereRoleObj;
		} catch (Exception e) {
			e.printStackTrace();
			ret.put("success", "false");
			ret.put("ERROR", e.getMessage());
		}
		processJsonO(ret);
	}

	public void cmd_saveusertorolebysendingroleid() throws Exception {
		DBUtil db = null;
		CTSCService ctscService = null;
		String userKey = "";
		String userRoleKey = "";
		org.json.JSONObject ret = new org.json.JSONObject();
		String roleId = getParamS("roleId", "");
		String selectedUsers = getParamS("selectedUsers", "");

		try {
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			db = new DBUtil();
			RoleAPI rapi = new RoleAPI(Long.parseLong(roleId));
			String[] users = selectedUsers.split(",");
			for (int i = 0; i < users.length; i++) {
				long l_user = Long.parseLong(users[i]);
				UserAPI uapi = new UserAPI(l_user);
				uapi.assignRole(rapi);
				org.json.JSONArray jArray = new org.json.JSONArray();
				// add default privilages when adding new user on CS User Roles table
				String sql = "UPDATE " + schemaportal
						+ ".CSUSERROLES SET ACTIVE = 'true'  , PRIVACY = 1 , VIEW_ATTACHMENT = 'true' WHERE USERKEY = "
						+ l_user + "AND ROLEKEY =" + roleId;
				db.executeUpdate(sql);
				processJsonA(jArray);
			}
			ret.put("STATUS", "OK");
			db.commit();
			comments = "Role '" + rapi.getRole().getRoleName() + "' is granted to users: " + selectedUsers;
		} catch (Exception e) {
			e.printStackTrace();
			ret.put("STATUS", "ERROR");
			ret.put("MESSAGE", e.getMessage());
		} finally {
			DBUtil.close(db);
		}
		processJsonO(ret);
	}

	public void cmd_getgrouptreenode() throws Exception {
		DBUtil db = null;
		org.json.JSONArray jArray = null;
		ResultSet res = null;
		try {
			db = new DBUtil("CTS");
			jArray = new org.json.JSONArray();
			org.json.JSONObject jObj = new org.json.JSONObject();
			String strUserCode = CurrentESSession.getUserCode();
			String sql = "SELECT * FROM CTS_GROUP where user_code ='" + strUserCode + "' ORDER BY DKEY";
			res = db.execQuery(sql);
			jObj.put("id", "0");
			jObj.put("parent", "#");
			jObj.put("text", "���������");
			jObj.put("icon", "apps/ctsc/images/Resources/folderTree.png");
			jObj.put("disabled", "true");
			jArray.put(jObj);

			String language = (String) CurrentESSession.getAttribute("language");
			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("id", res.getString("DKEY"));
				jObj.put("parent", "0");
				if (language.equals("EN")) {
					jObj.put("text", res.getString("GROUP_NAME"));
				} else {
					jObj.put("text", res.getString("GROUP_NAME_" + language));
				}
				jObj.put("icon", "apps/ctsc/images/Resources/folderTree.png");
				jArray.put(jObj);
			}
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(res);
		}
		processJsonA(jArray);
	}

	public void cmd_exportattachmenttoonepdf() throws Exception {
		String token = getParamS("token", "");
		String attachmentItems = getParamS("attachmentItems", "");
		String documentId = getParamS("documentId", "");
		String strUserCode = CurrentESSession.getUserCode();
		UserAPI user = new UserAPI(strUserCode);
		String userId = user.getUser().getUserCode();
		String isWithoutWaterMark = CurrentESSession.getAttributeString("WITHOUT_PRINT_WATERMARK", "");
		ImageStamp imageStamp = null;

		org.json.JSONArray attachments = new org.json.JSONArray(attachmentItems);
		org.json.JSONObject att = null;

		GetAttachmentBO x = new GetAttachmentBO();
		com.aspose.pdf.Document outputPdf = new com.aspose.pdf.Document();

		double Pageheight = 1000;
		double Pagewidth = 1000.0;
		double PureHeight = 0.0;

		int size = outputPdf.getPages().size();

		for (int index = 1; index <= size; index++) {
			Page originalPage = outputPdf.getPages().get_Item(index);

			if (originalPage.getPageInfo().getPureHeight() > PureHeight)
				PureHeight = originalPage.getPageInfo().getPureHeight();

			double currentHeightt = originalPage.getPageInfo().getHeight();
			double currentWidthh = originalPage.getPageInfo().getWidth();
			MarginInfo marginInfo = originalPage.getPageInfo().getMargin();
			double left = marginInfo.getLeft();
			double rightt = marginInfo.getRight();
			double topp = marginInfo.getTop();
			double bottomm = marginInfo.getBottom();

			currentHeightt = currentHeightt + topp + bottomm;
			if (currentHeightt > Pageheight)
				Pageheight = currentHeightt;

			currentWidthh = currentWidthh + left + rightt;
			if (currentWidthh > Pagewidth)
				Pagewidth = currentWidthh;

		}

		if (isWithoutWaterMark.equalsIgnoreCase("null") || isWithoutWaterMark.equalsIgnoreCase("false")) {
			byte[] imageBytee = x.createWatermarkImage(userId, (int) Pagewidth, (int) Pageheight);

			BufferedImage image = null;

			ByteArrayInputStream bis = new ByteArrayInputStream(imageBytee);
			image = ImageIO.read(bis);
			bis.close();
			// String url = clsStaticData.getServiceParamValue(DocJAIPrefix,
			// "RootDirectoryPath", "");//clsStaticData.getCoreParamString("DocJAIPrefix",
			// "");

			String watermarkimage = UUID.randomUUID().toString();
			TmpFile tmpImage = TmpFile.createNew(watermarkimage, "png", true);
			ImageIO.write(image, "png", tmpImage.getFileObject());

			imageStamp = new ImageStamp(tmpImage.getFileObject().getCanonicalPath());
			imageStamp.setOpacity((float) 0.3);

		}

		for (int i = 0; i < attachments.length(); i++) {
			att = attachments.getJSONObject(i);
			if (att.getBoolean("IsFile")) {
				ESDocAPI[] esdoc = new Attachment(att.getString("Id")).getAttachedFiles();
				InputStream file1 = new FileInputStream(esdoc[0].getFile());
				if (att.getString("Name").endsWith(".pdf")) {
					com.aspose.pdf.Document pdfDocument2 = new com.aspose.pdf.Document(file1);
					outputPdf.getPages().add(pdfDocument2.getPages());

					/**
					 * 
					 */

					size = outputPdf.getPages().size();

					for (int rr = 1; rr <= size; rr++) {
						Page originalPage = outputPdf.getPages().get_Item(rr);

						if (originalPage.getPageInfo().getPureHeight() > PureHeight)
							PureHeight = originalPage.getPageInfo().getPureHeight();

						double currentHeightt = originalPage.getPageInfo().getHeight();
						double currentWidthh = originalPage.getPageInfo().getWidth();
						MarginInfo sdfds = originalPage.getPageInfo().getMargin();
						double leftt = sdfds.getLeft();
						double rightt = sdfds.getRight();
						double topp = sdfds.getTop();
						double bottomm = sdfds.getBottom();

						currentHeightt = currentHeightt + topp + bottomm;
						if (currentHeightt > Pageheight)
							Pageheight = currentHeightt;

						currentWidthh = currentWidthh + leftt + rightt;
						if (currentWidthh > Pagewidth)
							Pagewidth = currentWidthh;

						if (isWithoutWaterMark.equalsIgnoreCase("null") || isWithoutWaterMark.equalsIgnoreCase("false"))
							outputPdf.getPages().get_Item(rr).addStamp(imageStamp);
					}

				} else {
					com.aspose.words.Document Document1 = new com.aspose.words.Document(file1);
					ByteArrayOutputStream pdfSream = new ByteArrayOutputStream();
					Document1.save(pdfSream, 40);
					byte[] pdfbytes = pdfSream.toByteArray();
					InputStream is = new ByteArrayInputStream(pdfbytes);

					com.aspose.pdf.Document pdfDocument1 = new com.aspose.pdf.Document(is);
					if (isWithoutWaterMark.equalsIgnoreCase("null") || isWithoutWaterMark.equalsIgnoreCase("false"))
						outputPdf.getPages().get_Item(i + 1).addStamp(imageStamp);

					outputPdf.getPages().add(pdfDocument1.getPages());
				}
			}
			callAuditTrail(documentId, "", att.getString("Name"), "", "SEND", "printdocument");
		}
		File newfile = new File("outPut.pdf");
		OutputStream foos = new FileOutputStream(newfile);
		outputPdf.save(foos);
		foos.flush();
		foos.close();
		processFile(newfile);
	}

	public void cmd_getstructurecontacts() throws Exception {
		String currUserId = CurrentCTSPreferences.getCtsUserId();
		String usercode = CurrentESSession.getUserCode();
		String fromWhere = getParamS("fromWhere", "");

		org.json.JSONArray jsonRet = new org.json.JSONArray();

		String department = CurrentCTSPreferences.getUserDepartement();
		RoleAPI rapi = new RoleAPI(department);
		for (UserAPI user : getUsersRole(rapi.getRole().getRoleID())) {
			System.out.println("\n\n\n :" + user.getUser().getUserCode());
			if (!currUserId.equalsIgnoreCase(Long.toString(user.getUser().getUserID()))) {
				jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(user, "")));
			}
		}
		processJsonA(jsonRet);
		if ("delegationForm".equals(fromWhere)) {
			callAuditTrail("", "", "", "", "SEND", "loaddelegation");
		}
	}

	public void cmd_getstructurecontactsdepartment() throws Exception {
		String currUserId = CurrentCTSPreferences.getCtsUserId();
		String usercode = CurrentESSession.getUserCode();
		String fromWhere = getParamS("fromWhere", "");
		String ctsDepartmentID = getParamS("ctsDepartmentID", "");

		org.json.JSONArray jsonRet = new org.json.JSONArray();

		String department = CurrentCTSPreferences.getUserDepartement();
		RoleAPI rapi = new RoleAPI(ctsDepartmentID);
		for (UserAPI user : getUsersRole(rapi.getRole().getRoleID())) {
			if (!currUserId.equalsIgnoreCase(Long.toString(user.getUser().getUserID()))) {
				jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(user, "")));
			}
		}
		processJsonA(jsonRet);
		if ("delegationForm".equals(fromWhere)) {
			callAuditTrail("", "", "", "", "SEND", "loaddelegation");
		}
	}

	public Vector<UserAPI> getUsersRole(long roleId) {
		List<DBUtil.Field> vFieldsRS = new ArrayList();
		vFieldsRS.add(new DBUtil.Field("USERKEY"));
		List<DBUtil.Field> vFieldsWhere = new ArrayList();
		vFieldsWhere.add(new DBUtil.Field("ROLEKEY", Long.valueOf(roleId), -5));
		Vector<UserAPI> vectReturn = new Vector();
		ResultSet rsUsers = null;
		DBUtil dbCnx = null;
		try {
			dbCnx = new DBUtil("dPortal");
			rsUsers = dbCnx.execQueryPrepareStatement("CSUSERROLES", vFieldsRS, vFieldsWhere);
			if (rsUsers != null) {
				while (rsUsers.next()) {
					UserAPI objUsr = new UserAPI(rsUsers.getLong(1));
					vectReturn.add(objUsr);
				}
			}
		} catch (Exception e) {
			clsStaticData.tra.error(e.getMessage(), e);
		} finally {
			DBUtil.closeRS(rsUsers);
			DBUtil.close(dbCnx);
		}
		return vectReturn;
	}

	public void cmd_loadstructures() throws Exception {
		String GctIds = getParamS("GctIds", "");
		String from = getParamS("From", "");
		String category = getParamS("DocumentCategory", "");

		processJsonA(CTSTransferEntity.getSelectedOrganizations(GctIds, from, category));
	}

	public void cmd_designatedpersonlist() throws Exception {
		String structureGctId = getParamS("structureGctId", "");
		String from = getParamS("From", "");
		String category = getParamS("DocumentCategory", "");

		processJsonA(CTSTransferEntity.getDesignatedPersonsList(structureGctId, from, category));
	}

	public void cmd_deletemultiplecorrespondences() throws Exception {
		MultiValue<Object> documentIds = this.params.getParamMultiValue("documentIds[]");
		for (Object id : documentIds) {
			new FolderLinkView().deleteLinkedDocument(String.valueOf(id));
		}
		comments = "Deleted correspondences: " + documentIds.toString();
		processJsonO(new org.json.JSONObject().put("DeleteMultipleCorrespondencesResult",
				Correspondence.deleteMultipleCorrespondences(documentIds)));
	}

	public void cmd_createdocumentwithoutfile() throws Exception {
		token = getParamS("token", "");
		String documentCategory = getParamS("documentCategory", "");
		org.json.JSONObject jsonRet = null;
		String C = getParamS("C", "");
		try {
			jsonRet = new org.json.JSONObject();
			List<ESDocParams> lstuploadedfiles = new ArrayList();
			Configuration conf = CTSConfig.getConfigurationForAuser(new HashtableParams(),
					CurrentESSession.getUserCode());
			String itemtablebame = conf.getNode(documentCategory).getAttributes().getString("DETAILS_TABLE", "OTHERS");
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
				jsonRet.put("TransferId", String.valueOf(transferId));
				jsonRet.put("FolderView", folderView);

				// callAuditTrail(String.valueOf(c.getId()), transferId, "", "",
				// "CREATECORRESPONDENCE",
				// "createcorrespondence");
			}
		} catch (Exception e) {
			e.printStackTrace();
			jsonRet.put("Error", e.getMessage());
		}
		processJsonO(jsonRet);
	}

	public org.json.JSONObject cmd_createdocumentwithfile() throws Exception {
		token = getParamS("token", "");
		String documentCategory = getParamS("documentCategory", "");
		String delegatedUserGctId = getParamS("delegatedUserGctId", "");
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

			processJsonO(jsonRet);
		}
		return jsonRet;
	}

	public void cmd_createcorrespondencebytemplate() throws Exception {
		token = getParamS("TokenHidden", "");
		String documentCategory = getParamS("documentCategory", "");
		String templatePath = getParamS("templatePath", "");
		String fileName = getParamS("FileName", "");
		transferId = getParamS("TransferId", "");
		String delegatedUserGctId = getParamS("delegatedUserGctId", "");
		folderId = "";
		String folderName = "";
		String attachtype = "";

		String fromWhere = getParamS("fromWhere", "");
		String result = "";

		File f = new File(templatePath);
		if (fileName.equalsIgnoreCase("")) {
			fileName = f.getName();
		}
		ESDocParams esParams = new ESDocParams(f);
		org.json.JSONObject Jobj = null;
		if (transferId == "") {
			Jobj = cmd_createdocumentwithfile();
			folderName = "1S";
			attachtype = "C";
			Jobj.put("CreateFromFile", "true");

			folderId = Jobj.getString("documentID");

			Attachment attach = new Attachment();
			attach.addFile(token, folderName, fileName, folderId, esParams, attachtype, Boolean.valueOf(true));
			processJsonO(Jobj);
		} else {
			if ("Internal".equals(fromWhere)) {
				result = Correspondence.NewCorrespondenceByTemplate(token, documentCategory, transferId,
						delegatedUserGctId, fromWhere);
			} else {
				result = Correspondence.NewCorrespondenceByTemplate(token, documentCategory, transferId,
						delegatedUserGctId);
			}
			// callAuditTrail(folderId, transferId, "", "", "CREATECORRESPONDENCE",
			// "createcorrespondencebytemplate");

			Attachment attach = new Attachment();
			folderName = "1S";
			attachtype = "C";
			attach.addFile(token, folderName, fileName, result, esParams, attachtype, Boolean.valueOf(true));
			processString(result);
		}
	}

	public void cmd_getdocumentbyid() throws Exception {
		folderId = getParamS("documentId", "");
		transferId = getParamS("transferId", "");
		// if (!MOMRAUtils.isAllowed(folderId, transferId))
		// return;
		if ((folderId.isEmpty()) && (!transferId.isEmpty())) {
			folderId = new Transfer(transferId).getFolderID();
		}
		processJsonO(new org.json.JSONObject().put("GetDocumentByIdResult", CTSBaseDocument.getDocumentById(folderId)));
	}

	public void cmd_getoriginalmail() throws IOException, JSONException, Exception {
		folderId = getParamS("documentId", "");
		processJsonO(CTSDocumentAttachment.getOriginalMail(folderId));
	}

	public void cmd_savedocument() throws Exception {
		String data = getParamS("data", "");
		Correspondence.saveCorrespondenceHTML(data, "");
		CTSTemplate.UpdateTemplates(data);
		comments = "Saved document data: " + data.toString();
		processJsonO(new org.json.JSONObject());
	}

	public void cmd_adddesignatedperson() throws Exception {
		token = getParamS("token", "");
		String from = getParamS("From", "");
		String documentCategory = getParamS("DocumentCategory", "");
		String structureGctId = getParamS("structureGctId", "");
		String firstName = new String(getParamS("firstName", "").getBytes("ISO-8859-1"), "UTF-8");
		String lastName = new String(getParamS("lastName", "").getBytes("ISO-8859-1"), "UTF-8");
		String firstNameAr = new String(getParamS("firstNameAr", "").getBytes("ISO-8859-1"), "UTF-8");
		String lastNameAr = new String(getParamS("lastNameAr", "").getBytes("ISO-8859-1"), "UTF-8");
		String title = new String(getParamS("title", "").getBytes("ISO-8859-1"), "UTF-8");
		String titleAr = new String(getParamS("titleAr", "").getBytes("ISO-8859-1"), "UTF-8");
		String profession = new String(getParamS("firstNameAr", "").getBytes("ISO-8859-1"), "UTF-8");
		String professionAr = new String(getParamS("professionAr", "").getBytes("ISO-8859-1"), "UTF-8");
		if (CTSUtilities.isExternalOrg(from, documentCategory)) {
			new CTSExternalUser().saveUser(token, structureGctId, firstName, lastName, firstNameAr, lastNameAr, title,
					titleAr, profession, professionAr);
			comments = "Saved user: " + structureGctId;
		}
	}

	public void cmd_filingplanlist() throws Exception {
		processJsonA(CTSFilingPlan.getFilingPlan());
	}

	public void cmd_deletefilingplan() throws Exception {
		String id = getParamS("id", "");
		new CTSArchiveStructure(id).delete();
		comments = "Deleted filing plan ID: " + id;
		processJsonA(CTSFilingPlan.getFilingPlan());
	}

	public void cmd_getfilingplan() throws Exception {
		String id = getParamS("id", "");
		processJsonO(CTSFilingPlan.getFile(new CTSArchiveStructure(id)));
	}

	public void cmd_editfilingplan() throws Exception {
		String id = getParamS("id", "");
		String name = URLDecoder.decode(getParamS("name", ""), "UTF-8");
		String description = URLDecoder.decode(getParamS("description", ""), "UTF-8");
		String order = getParamS("order", "");
		CTSArchiveStructure ctsArchiveStructure = new CTSArchiveStructure(id);
		ctsArchiveStructure.editFilingPlan(name, description, order);
		comments = "Edited file plan with ID '" + id + "' Name: '" + name + "', Description: '" + description
				+ "', Order: '" + order + "'.";
		processJsonA(CTSFilingPlan.getFilingPlan());
	}

	public void cmd_addfilingplan() throws Exception {
		String id = getParamS("id", "");
		String name = URLDecoder.decode(getParamS("name", ""), "UTF-8");
		String description = URLDecoder.decode(getParamS("description", ""), "UTF-8");
		String parent = getParamS("parent", "");
		String order = getParamS("order", "");
		String type = getParamS("type", "");
		new CTSArchiveStructure().addFilingPlan(name, description, parent, order, type);
		comments = "Added file plan with ID '" + id + "' Name: '" + name + "', Description: '" + description
				+ "', Order: '" + order + "', Type: '" + type + "'.";
		processJsonA(CTSFilingPlan.getFilingPlan());
	}

	public void cmd_registerdocument() throws Exception {
		folderId = getParamS("FolderId", "");
		String referenceNumber = getParamS("referenceNumber", "");
		String ISCEDA = getParamS("ISCEDA", "");
		String linkTypeFolderId = getParamS("linkType", "");
		String linkReferenceNumber = getParamS("linkReferenceNumber", "");
		String linkTypeCombo = getParamS("linkTypeCombo", "");

		try {

			if (linkTypeCombo.equals("1") && !linkTypeFolderId.isEmpty()
					&& (referenceNumber.isEmpty() || referenceNumber == null)) {

				referenceNumber = linkReferenceNumber;
				Correspondence.saveRegistrationDataCustom(folderId, linkTypeFolderId, ISCEDA);
				// callAuditTrail(folderId, "", referenceNumber, "", "SEND",
				// "registerdocument");
				processString("Success");
			} else {

				Correspondence.saveRegistrationData(folderId, referenceNumber, ISCEDA);
				// callAuditTrail(folderId, "", referenceNumber, "", "SEND",
				// "registerdocument");
				processString("Success");

			}

		} catch (Exception e) {
			processString("Error");
			e.printStackTrace();
		}
	}

	public void cmd_getpurposes() throws Exception {
		processJsonA(CTSValues.getAllPurposes());
	}

	public void cmd_getnonarchived() throws Exception {

		String folderId = getParamS("documentId", "");
		org.json.JSONArray arr = new org.json.JSONArray();
		int nonAtt = SqlTool.selectOneInteger("CTS",
				"select count(1)  from CTS_NONARCHIVEDATTACHMENTS where FOLDER_ID=" + folderId + "  ");
		arr.put(nonAtt);
		processJsonA(arr);

	}

	public void cmd_getnonconfidantialusers() throws Exception {
		String data = getParamS("data", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject();

		jsonRet.put("getnonconfidantialusersnames", Transfer.getLowerPrivacyUsersNames(data));
		processJsonO(jsonRet);
	}

	public void cmd_multitransferswithmovingfillingplan() throws Exception {
		String data = getParamS("data", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		jsonRet.put("MultiTransfersWithMovingFillingPlanResult", Transfer.createMultiTransfers(data));
		CTSMail.sendMailForTransfer(data);
		comments = "Created transfer based on data: " + data.toString();
		processJsonO(jsonRet);
	}

	public void cmd_changelanguage() throws Exception {
		String lang = getParamS("UserLanguage", "EN");
		CurrentESSession.setAttribute("language1", lang);
		CurrentESSession.setAttribute(CurrentCTSPreferences.P_USERLANGUAGE, lang);
		this.params.setUserLang(lang);
		comments = "Change language to: " + lang;
		processJsonO(new org.json.JSONObject());
		CurrentCTSPreferences.process();
	}

	public void cmd_compeletdraftcorrespondence() throws Exception {
		token = getParamS("token", "");
		folderId = getParamS("documentId", "");
		transferId = getParamS("transferId", "");
		String note = getParamS("note", "");
		String delegatedUserGctId = getParamS("delegatedUserGctId", "");

		Transfer transfer = new Transfer(transferId);
		if ((!delegatedUserGctId.equals("")) && (!delegatedUserGctId.equals("0"))) {
			String userId = String.valueOf(new UserAPI(delegatedUserGctId).getUser().getUserID());
			transfer.changeStatus("Closed", note, userId);
		} else {
			transfer.changeStatus("Closed", note, token);
		}
		boolean result = Correspondence.completeMainCorrespondence(folderId);
		FolderLock lock = new FolderLock();
		lock.setAttribute("TRANSFER_ID", transferId);
		lock.setAttribute("FOLDER_ID", folderId);
		lock.deleteLock();
		String enotification = CurrentESSession.getAttribute("e_notification") != null
				? CurrentESSession.getAttribute("e_notification").toString()
				: "null";
		System.out.println("");
		if (enotification.equals("true")) {
			JSONObject obj = getManagerInfoByEmpId(transferId);
			CTSMail.sendMailToManagerWhenClose(obj);
		}

		if (result) {
			CTSMail.sendMailForComplete(transferId);
		}
		if (!delegatedUserGctId.equalsIgnoreCase("0")) {
			transfer.setAttribute("DELEGATE_FOR", delegatedUserGctId);
			transfer.save();
		}
		String referenceNumber = new Folder(folderId).getStringAttribute("REFERENCE_NUMBER");
		// callAuditTrail(folderId, transferId, referenceNumber, "", "COMPLETETRANSFER",
		// "compeletdraftcorrespondence");
		processString("true");
	}

	/**
	 * Created to get employee manager by manager id created at : 2019-09-15
	 * 
	 * @throws SQLException
	 * 
	 */
	private JSONObject getManagerInfoByEmpId(String token) throws SQLException {
		JSONObject jsonData = new JSONObject();
		DBUtil db = null;
		ResultSet res = null;
		try {
			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String DportalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			db = new DBUtil("dPortal");
			res = null;
			res = db.execQuery(
					" SELECT F.LABEL LABEL , F.REFERENCE_NUMBER REFERENCE_NUMBER ,R.DESCRIPTION DESCRIPTION, "
							+ " CS.EMAIL EMAIL , EMP.FIRSTNAME ||' '|| EMP.LASTNAME EMPLOYEE_NAME ,CS.FIRSTNAME ||' '|| CS.LASTNAME MANAGER_NAME "
							+ " FROM " + ctsSchema + ".CTS_TRANSFER TR INNER JOIN " + ctsSchema
							+ ".CSFOLDER F ON (TR.FOLDER_ID = F.DKEY)  " + " INNER JOIN  " + DportalSchema
							+ ".CSROLE R ON(R.NAME = TR.TRANSFER_TO_DEPT)INNER JOIN " + DportalSchema
							+ ".CSUSERROLES CR ON (R.DKEY = CR.ROLEKEY) " + " INNER JOIN " + DportalSchema
							+ ".CSUSER CS ON (CS.DKEY = CR.USERKEY) LEFT JOIN " + DportalSchema
							+ ".CSUSER EMP ON (EMP.USERCODE = TR.TRANSFER_TO) "
							+ " WHERE CR.IS_MANAGER IS NOT NULL AND TR.DKEY =  '" + token + "' AND ROWNUM = 1");
			if (res.next()) {
				jsonData.put("label", res.getString("label"));
				jsonData.put("reference_number", res.getString("reference_number"));
				jsonData.put("description", res.getString("description"));
				jsonData.put("email", res.getString("email"));
				jsonData.put("employee_name", res.getString("employee_name"));
				jsonData.put("manager_name", res.getString("manager_name"));
			}

		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(res);

		}
		comments = "Returned manager info: " + jsonData;
		return jsonData;

	}

	public void cmd_reactivatecorrespondence() throws Exception {
		token = getParamS("token", "");
		String reactivateGridList = getParamS("reactivateGridList", "");

		boolean isDocumentLinked = checkdocumentislinked(reactivateGridList);

		if (isDocumentLinked) {
			processString("false");
		} else {
			Correspondence.reactivateCorrespondence(token, reactivateGridList);
			comments = "Reactivated correspondences list: " + reactivateGridList;
			processString("true");
		}

	}

	public boolean checkdocumentislinked(String reactivateGridList) throws Exception {
		String documnetIdLst = "";
		JSONObject jsnobject = new JSONObject(reactivateGridList);

		JSONArray jsonArray = jsnobject.getJSONArray("reactivateGridList");
		JSONObject explrObject = null;

		int ii = 0;
		for (int i = 0; i < jsonArray.length(); i++) {
			explrObject = jsonArray.getJSONObject(i);
			String documentId = (String) explrObject.get("documentId");

			if (ii == 0) {
				documnetIdLst += documentId;
			} else {
				documnetIdLst = documnetIdLst + "," + documentId;
			}
		}

		DBUtil db = null;
		ResultSet rs = null;
		try {
			db = new DBUtil("CTS");
			String sql = "select * from cts_folder_link where linked_folder_id in (" + documnetIdLst
					+ ") and islinked = 1";
			rs = db.execQuery(sql);
			return rs.next();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
	}

	public void cmd_sendtoreceivingenities() throws Exception {
		token = getParamS("token", "");
		folderId = getParamS("documentId", "");
		transferId = getParamS("transferId", "");
		String note = getParamS("note", "");
		String delegatedUserGctId = getParamS("delegatedUserGctId", "");
		String delegatedDeptId = getParamS("delegatedDeptId", "");

		Transfer.sendToReceivingEntities(transferId, note, folderId, delegatedUserGctId, delegatedDeptId);
		Transfer transfer = new Transfer(transferId);
		if (!delegatedUserGctId.equalsIgnoreCase("0")) {
			transfer.setAttribute("DELEGATE_FOR", delegatedUserGctId);
		}
		// callAuditTrail(folderId, transferId, token, "", "SEND",
		// "sendtoreceivingenities");
		processString("");
	}

	public void cmd_addfolder() throws Exception {
		token = getParamS("token", "");
		String parentFolder = getParamS("parentFolder", "");
		String name = getParamS("name", "");
		folderId = getParamS("documentId", "");

		new AttachmentTags().addFolder(token, parentFolder, name, folderId);
		// callAuditTrail(folderId, "", name, "", "SEND", "addfolder");

		processJsonO(new org.json.JSONObject());
	}

	public void cmd_addlinkedmail() throws Exception {
		String data = getParamS("data", "");
		if (!data.equalsIgnoreCase("")) {
			org.json.JSONObject jsonOb = new org.json.JSONObject(data);
			String currentDocumentId = jsonOb.getString("currentDocumentId");
			String token = jsonOb.getString("token");
			String delegateFor = jsonOb.getString("delegateFor");
			org.json.JSONArray linkedDocumentId = jsonOb.getJSONArray("linkedDocumentIds");
			processJsonO(new org.json.JSONObject().put("AddLinkedMail",
					new FolderLink().addLinkedMail(token, currentDocumentId, linkedDocumentId, delegateFor)));
			for (int i = 0; i < linkedDocumentId.length(); i++) {
				callAuditTrail(currentDocumentId, "", linkedDocumentId.getString(i), "", "SEND", "addlinkedmail");
			}
		}
	}

	public void cmd_deletelinkedmail() throws Exception {
		String listFolderIds = getParamS("listFolderIds", "");

		String listLinkedFolderIds = getParamS("listLinkedFolderIds", "");

		new FolderLink().deletelinkfolder(listFolderIds, listLinkedFolderIds);

		String[] FolderIdList = listFolderIds.split(",");
		String[] referenceList = listLinkedFolderIds.split(",");
		for (int i = 0; i < FolderIdList.length; i++) {
			callAuditTrail(FolderIdList[i], "", referenceList[i], "", "SEND", "deletelinkedmail");
		}
		processString("true");
	}

	public void cmd_addnote() throws Exception {
		String data = getParamS("data", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		jsonRet.put("", CTSNotes.addNote(data));
		org.json.JSONObject jsonData = new org.json.JSONObject(data);
		transferId = jsonData.get("transferId").toString();
		folderId = jsonData.get("documentId").toString();

		// callAuditTrail(folderId, transferId, "", "", "ADDNOTE", "addnotemultiple");
		processJsonO(jsonRet);
	}

	public void cmd_addnotemultiple() throws Exception {
		String data = getParamS("data", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		jsonRet.put("", CTSNotes.addMultiNotes(data));

		org.json.JSONObject jsonData = new org.json.JSONObject(data);
		org.json.JSONArray transferIds = jsonData.getJSONArray("transferIds");
		org.json.JSONArray documentIds = jsonData.getJSONArray("documentIds");

		transferId = transferIds.getString(0);
		folderId = documentIds.getString(0);
		token = jsonData.get("token").toString();

		// callAuditTrail(folderId, transferId, "", "", "ADDNOTE", "addnotemultiple");

		processJsonO(jsonRet);
	}

	public void cmd_getnote() throws Exception {
		token = getParamS("token", "");
		String noteId = getParamS("noteId", "");
		folderId = getParamS("documentId", "");
		transferId = getParamS("transferId", "");

		processJsonO(new CTSNotes().getNote(token, noteId));
		// callAuditTrail(folderId, transferId, "", "", "SEND", "loadaddnewnote");
	}

	public void cmd_editnote() throws Exception {
		String data = getParamS("data", "");
		org.json.JSONObject jsonData = new org.json.JSONObject(data);
		folderId = jsonData.getString("documentId");

		new CTSNotes().editnote(data);
		// callAuditTrail(folderId, "", "", "", "SEND", "editnote");
		processString("true");
	}

	public void cmd_deletenote() throws Exception {
		String noteId = getParamS("noteId", "");
		token = getParamS("token", "");
		folderId = getParamS("documentId", "");
		transferId = getParamS("transferId", "");
		new CTSNotes().delete(noteId);
		// callAuditTrail(folderId, transferId, "", "", "SEND", "deletenote");
		processString("true");
	}

	public void cmd_gettrackinghistory() throws Exception {
		org.json.JSONObject obj = null;
		try {
			token = getParamS("token", "");
			folderId = getParamS("DKey", "");
			transferId = getParamS("transferId", "");
			if ((folderId.length() == 0) || (folderId.equalsIgnoreCase("undefined"))) {
				throw new Exception(
						clsStaticData.transKeyWord("FolderIdIsEmpty", CurrentESSession.getPreferedUserLanguage()));
			}
			CTSTracker tracker = new CTSTracker(folderId);
			obj = tracker.getJsonData();
			// Folder folder = new Folder(folderId);

			// callAuditTrail(documentId, transferId, "", "", "SEND",
			// "loadtransfervisualtracking");
		} catch (Exception e) {
			obj = new org.json.JSONObject();
			obj.put("ERROR", e.getMessage());
			e.printStackTrace();
		}
		processJsonO(obj);
	}

	public void cmd_lockunlocktransfer() throws Exception {
		try {
			token = getParamS("token", "");
			transferId = getParamS("transferId", "");
			String lockTransfer = getParamS("lockTransfer", "");
			String lockedBy = getParamS("lockedBy", "");
			String delegatedUserGctId = getParamS("delegatedUserGctId", "");
			folderId = getParamS("documentId", "");

			Transfer transfer = new Transfer(transferId);
			LockManager.get().lockCorrespondence(transfer, delegatedUserGctId, lockedBy);

			// callAuditTrail(folderId, transferId, "", "", "true".equals(lockTransfer) ?
			// "LOCK" : "UNLOCK",
			// "true".equals(lockTransfer) ? "locktransfer" : "unlocktransfer");
			processString("true");
		} catch (Exception e) {
			processString(e.getMessage());
		}
	}

	public void cmd_dismisscopy() throws Exception {
		try {

			JsonArray arr = new JsonParser().parse(getParamS("jsonList", "")).getAsJsonArray();

			for (int index = 0; index < arr.size(); index++) {
				String transferId = arr.get(index).getAsJsonObject().get("transferId").toString();
				String documentId = arr.get(index).getAsJsonObject().get("documentId").toString();

				Transfer transfer = new Transfer(transferId);
				// transfer.updateStatus(transferId, "Dismissed");
				transfer.setAttribute("TRANSFER_STATUS", "Dismissed");
				transfer.setAttribute("REJECTED", 1);
				transfer.save();

				String referenceNumber = new Folder(documentId).getStringAttribute("REFERENCE_NUMBER");
				callAuditTrail(documentId, transferId, referenceNumber, "", "DISMISSCOPY", "dismisscopy");
				processString("true");
			}

		} catch (Exception e) {
			processString(e.getMessage());
			e.printStackTrace();
		}
	}

	public void cmd_dismisssent() throws Exception {
		String token = getParamS("token", "");
		String dismissSentList = getParamS("dismissSentList", "");

		String transferId = "";

		org.json.JSONObject jsnobject = new org.json.JSONObject(dismissSentList);

		org.json.JSONArray jsonArray = jsnobject.getJSONArray("dismissSentList");

		org.json.JSONObject explrObject = null;
		for (int i = 0; i < jsonArray.length(); i++) {
			explrObject = jsonArray.getJSONObject(i);
			transferId = (String) explrObject.get("transferId");

			Transfer transfer = new Transfer(transferId);
			transfer.changeStatus("Deactivated", "", token);
			CTSUtilities.auditTrail(null, transfer, "DISMISSSENT");
		}
		processString("true");
	}

	public void cmd_getdocumentfiles() throws Exception {
		try {
			token = getParamS("token", "");
			folderId = getParamS("documentId", "");

			processJsonA(CTSDocumentAttachment.getFiles(folderId));
		} catch (Exception e) {
			processString(e.getMessage());
		}
	}

	public void cmd_getemail() throws Exception {
		try {
			token = getParamS("token", "");
			processJsonO(new org.json.JSONObject().put("GetEmail", CTSDocumentAttachment.getEmailFromId(token)));
		} catch (Exception e) {
			processString(e.getMessage());
		}
	}

	public void cmd_sendmail() throws Exception {
		String data = getParamS("data", "");
		String attachmentsIds = "";
		org.json.JSONObject jsonData = new org.json.JSONObject(data);
		token = jsonData.get("token").toString();
		String subject = jsonData.get("subject").toString();
		String body = jsonData.get("body").toString();
		String from = jsonData.get("from").toString();
		transferId = jsonData.get("transferId").toString();
		folderId = jsonData.get("documentId").toString();

		org.json.JSONArray jsonTo = jsonData.getJSONArray("to");
		org.json.JSONArray jsonCc = jsonData.getJSONArray("cc");
		org.json.JSONArray jsonAttachments = new JSONArray();
		// = jsonData.has("attachments") ? jsonData.getJSONArray("attachments") : new
		// JSONArray();
		if (jsonData.has("attachments")) {
			try {
				Object attachments = jsonData.get("attachments");
				if (attachments instanceof org.json.JSONArray) {
					jsonAttachments = jsonData.getJSONArray("attachments");
				} else {
					jsonAttachments = new org.json.JSONArray().put(attachments);
				}
			} catch (JSONException e) {
				e.printStackTrace();
			}
		}
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		ArrayList<ESURI> uriArray = new ArrayList<ESURI>();
		for (int i = 0; i < jsonAttachments.length(); i++) {
			org.json.JSONObject jsonOb = (org.json.JSONObject) jsonAttachments.get(i);
			String itemId = jsonOb.get("Id").toString();

			if (i == 0)
				attachmentsIds = itemId;
			else
				attachmentsIds += "," + itemId;

			if ((!itemId.equals("")) && (itemId != null)) {
				Attachment att = new Attachment(itemId);
				ESDocAPI[] esdocs = att.getAttachedFiles();
				String printWithoutWatermark = CurrentESSession.getAttributeString("cts_without_print_watermark", "");
				ESURI uri = null;
				if (printWithoutWatermark == null || !printWithoutWatermark.equals("true")) {
					uri = URISolver.resolve(esdocs[0].getURI());
				} else {
					ESDocAPI esdoc = esdocs[0];
					Vector<ESDocRevision> revisions = (Vector<ESDocRevision>) esdoc.getRevisions();
					ESDocRevision prerev = revisions.get(revisions.size() - 1);
					uri = prerev.getDocURI(null, null);
				}
				uriArray.add(uri);
			}
		}
		List<Object> list1 = new ArrayList();
		for (int i = 0; i < jsonTo.length(); i++) {

			list1.add(jsonTo.get(i));
		}
		String too = StringUtils.join(list1, ";");

		List<Object> list2 = new ArrayList();
		for (int i = 0; i < jsonCc.length(); i++) {
			list2.add(jsonCc.get(i));
		}
		String ccc = StringUtils.join(list2, ";");
		CTSMail ctsMail = new CTSMail(from, too, ccc, subject, body, uriArray);
		ctsMail.send();

		SentHistory history = new SentHistory();
		history.InsertHistory(folderId, transferId, from, too, ccc, subject, attachmentsIds, body, "Email");
		// callAuditTrail(folderId, transferId, "", "", "SEND", "sendmail");
		processJsonO(new org.json.JSONObject().put("SendMailResult", true));
	}

	public void cmd_recalltransfer() throws Exception {
		TransferHistory transferHistory = new TransferHistory();
		Attachment attachment = new Attachment();
		Transfer transfer = new Transfer();
		String parentTransfer = null;
		String transferStatus = null;
		folderId = null;
		transferId = null;
		String referenceNumber = null;
		token = null;
		try {
			token = getParamS("token", "");
			folderId = getParamS("documentId", "");
			transferId = getParamS("transferId", "");
			referenceNumber = getParamS("referenceNumber", "");
			parentTransfer = transfer.getParentTransfer(transferId);
			boolean size = transfer.checkControleRecall(parentTransfer).booleanValue();
			if (!size) {
				transferStatus = transferHistory.getFirstParentTransferStatus(parentTransfer);
				List<Transfer> transf = transfer.getTransferChild(parentTransfer);
				if (transf.size() <= 1) {
					transfer.updateStatus(parentTransfer, transferStatus);
					transferHistory.deleteParentTranferHistory(parentTransfer);
					for (int i = 0; i < transf.size(); i++) {
						Transfer tr = (Transfer) transf.get(i);
						List<Attachment> attRec = attachment.getAttachementRecByTransfer(folderId, tr.getID());
						for (int j = 0; j < attRec.size(); j++) {
							Attachment a = new Attachment();
							a = (Attachment) attRec.get(j);
							a.deleteAttachedFiles();
							a.delete();
						}
						transferHistory.deleteParentTranferHistory(tr.getID());
						tr.delete();
					}
				} else {
					transfer = new Transfer(transferId);
					List<Attachment> attRec = attachment.getAttachementRecByTransfer(folderId, transfer.getID());
					for (int j = 0; j < attRec.size(); j++) {
						Attachment a = new Attachment();
						a = (Attachment) attRec.get(j);
						a.deleteAttachedFiles();
						a.delete();
					}
					transferHistory.deleteParentTranferHistory(transfer.getID());
					transfer.delete();
				}
				// callAuditTrail(folderId, transferId, "", "", "SEND", "recalltransfer");

				ConcurrentHashMap<String, Vector<String>> activeUserIds = CTSNotificationService.getActiveUserIds();
				org.json.JSONArray sessionIdArr = new org.json.JSONArray();

				CTSObjectsFactory<CTSPendingNotifications> ctsPendingNotifications = new CTSObjectsFactory(
						CTSPendingNotifications.class, "CTS_PENDING_NOTIFICATIONS");

				ObjectList<CTSPendingNotifications> ctsPendingNotificationList = ctsPendingNotifications
						.listWhere("FOLDER_ID =" + folderId + " AND TRANSFER_ID =" + transferId);

				CTSNotificationService.prepareRecallSessionIdList(folderId, transferId, ctsPendingNotificationList,
						activeUserIds, sessionIdArr);

				processString("true");
			} else {
				processString("false");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void cmd_reply() throws Exception {
		try {
			token = getParamS("token", "");
			transferId = getParamS("transferId", "");

			String instruction = getParamS("instruction", "");

			byte[] bytes = instruction.getBytes(StandardCharsets.ISO_8859_1);
			instruction = new String(bytes, StandardCharsets.UTF_8);

			String delegatedUserGctId = getParamS("delegatedUserGctId", "");
			String delegatedDeptId = getParamS("delegatedDeptId", "");
			String publicInstruction = getParamS("publicInstruction", "");
			Transfer trans = new Transfer();
			trans.replyToUser(transferId, instruction, delegatedUserGctId, delegatedDeptId);
			processString("true");
			// CTSUtilities.auditTrail(null, trans, "REPLYPREVUSER");
		} catch (Exception e) {
			processString("false");
		}
	}

	public void cmd_replytostructure() throws Exception {
		try {
			token = getParamS("token", "");
			transferId = getParamS("transferId", "");
			String instruction = getParamS("instruction", "");

			byte[] bytes = instruction.getBytes(StandardCharsets.ISO_8859_1);
			instruction = new String(bytes, StandardCharsets.UTF_8);

			String delegatedUserGctId = getParamS("delegatedUserGctId", "");
			String delegatedDeptId = getParamS("delegatedDeptId", "");
			String publicInstruction = getParamS("publicInstruction", "");
			Transfer trans = new Transfer();
			trans.replyToStructure(transferId, instruction, delegatedUserGctId, delegatedDeptId);
			comments = "Replied to user '" + delegatedUserGctId + "' of department/role '" + delegatedDeptId
					+ "' with instructions: '" + publicInstruction + "'.";
			processString("true");
			// CTSUtilities.auditTrail(null, trans, "REPLYPREVSTRUCT");
		} catch (Exception e) {
			processString("false");
		}
	}

	public void cmd_replyall() throws Exception {
		try {
			token = getParamS("token", "");
			transferId = getParamS("transferId", "");
			String instruction = getParamS("instruction", "");

			byte[] bytes = instruction.getBytes(StandardCharsets.ISO_8859_1);
			instruction = new String(bytes, StandardCharsets.UTF_8);

			String delegatedUserGctId = getParamS("delegatedUserGctId", "");
			String delegatedDeptId = getParamS("delegatedDeptId", "");
			String publicInstruction = getParamS("publicInstruction", "");
			Transfer trans = new Transfer();
			trans.replyToAll(transferId, instruction, delegatedUserGctId, delegatedDeptId);
			comments = "Replied to user '" + delegatedUserGctId + "' of department/role '" + delegatedDeptId
					+ "' with instructions: '" + publicInstruction + "'.";
			processString("true");
			// CTSUtilities.auditTrail(null, trans, "REPLYALL");
		} catch (Exception e) {
			processString("false");
		}
	}

	public void cmd_completedocumentortask() throws Exception {
		token = getParamS("token", "");
		transferId = getParamS("transferId", "");
		String delegatedUserGctId = getParamS("delegatedUserGctId", "");
		String closureComments = getParamS("closureComments", "");
		Audit auditTransfer = null;
		Audit auditFolder = null;
		Transfer transfer = new Transfer(transferId);
		transfer.changeStatus("Closed", closureComments, token);
		auditTransfer = CTSUtilities.auditTrail(null, transfer, "COMPLETETRANSFER");

		folderId = transfer.getFolderID();
		boolean result = Correspondence.completeMainCorrespondence(folderId);
		if (result) {
			auditFolder = CTSUtilities.auditTrail(transfer.getFolder(), null, "COMPLETE");
			CTSMail.sendMailForComplete(transferId);
		}
		if (!delegatedUserGctId.equalsIgnoreCase("0")) {
			auditTransfer.setAttribute(Audit.Table.DELEGATE_FOR, delegatedUserGctId);
			transfer.setAttribute("DELEGATE_FOR", delegatedUserGctId);
			if (auditFolder != null) {
				auditFolder.setAttribute(Audit.Table.DELEGATE_FOR, delegatedUserGctId);
			}
		}
	}

	public void cmd_simplesearch() throws Exception {
		token = getParamS("token", "");
		String filter = getParamS("filter", "");
		String recordNumber = getParamS("recordNumber", "");
		String pageSize = getParamS("pageSize", "");

		processJsonA(new CTSGridRecord().getRecords(token, filter, this.params));
		// callAuditTrail("", "", filter, "", "SEND", "simplesearch");
	}

	public void cmd_advancesearchinterface() throws Exception {
		token = getParamS("token", "");

		processJsonO(new CTSAttributes().getAllAttributes(token));
		// callAuditTrail("", "", "", "", "SEND", "loadadvancedsearch");
	}

	public void cmd_advancedsearchglobal() throws Exception {
		token = getParamS("token", "");
		String delegatedUserGctId = getParamS("delegatedUserGctId", "");
		String where = getParamS("where", "");
		String recordNumber = getParamS("recordNumber", "");
		String pageSize = getParamS("pageSize", "");
		if (delegatedUserGctId.equalsIgnoreCase("0")) {
			processJsonO(new org.json.JSONObject().put("AdvancedSearchGlobalResult",
					new CTSGridRecord().getAdvancedRecords(where, this.params, token)));
		} else {
			processJsonO(new org.json.JSONObject().put("AdvancedSearchGlobalResult",
					new CTSGridRecord().getAdvancedRecords(where, this.params, delegatedUserGctId)));
		}
	}

	public void cmd_getcategories() throws Exception {
		token = getParamS("token", "");

		processJsonO(new org.json.JSONObject().put("Categories", CTSDocumentCategory.getAllCategories(token)));
	}

	public void cmd_getctsreports() throws Exception {
		token = getParamS("token", "");

		processJsonA(new CTSAction().getReportsList(token));
	}

	public void cmd_getcorrespondencebystructure() throws Exception {
		token = getParamS("token", "");
		String category = getParamS("Category", "");

		processJsonA(new CTSGridRecord().getCorrespByStruct(token));
	}

	public void cmd_getcorrespondencesnotread() throws Exception {
		token = getParamS("token", "");
		String department = getParamS("Department", "");
		String user = getParamS("User", "");
		processJsonA(new CTSGridRecord().getCorrespNotRead(token, department, user));
	}

	public void cmd_getcorrespondencebystatus() throws Exception {
		token = getParamS("token", "");
		String category = getParamS("Category", "");
		String fromDate = getParamS("fromDate", "");
		String toDate = getParamS("toDate", "");
		String Department = getParamS("Department", "");
		String User = getParamS("User", "");
		processJsonA(new CTSGridRecord().getCorrespPercentage(token, category, fromDate, toDate, Department, User));
	}

	public void cmd_getcorrespondencebymonth() throws Exception {
		token = getParamS("token", "");
		String Department = getParamS("Department", "");
		String User = getParamS("User", "");
		String Year = getParamS("Year", "");

		processJsonA(new CTSGridRecord().getCorrespByMonth(token, Department, User, Year));
	}

	public void cmd_getdepartments() throws Exception {
		token = getParamS("token", "");

		processJsonA(CTSTransferEntity.getAllRoles());
	}

	public void cmd_getctsdepartments() throws Exception {
		UserAPI userAPI = new UserAPI(CurrentESSession.getUserCode());
		token = String.valueOf(userAPI.getUser().getUserID());
		new CTSTransferEntity();
		processJsonO(new org.json.JSONObject().put("userDepartment", CTSTransferEntity.getAllRolesByUserId(token)));
	}

	public void cmd_getusers() throws Exception {
		token = getParamS("token", "");

		processJsonA(CTSTransferEntity.getAllContacts());
	}

	public void cmd_getcorrespondencebyoverdue() throws Exception {
		token = getParamS("token", "");
		String Department = getParamS("Department", "");
		String User = getParamS("User", "");

		processJsonA(new CTSGridRecord().getCorrespByOverdueDocuments(token, Department, User));
	}

	public void cmd_getcorrespondencebyoverduetransfers() throws Exception {
		token = getParamS("token", "");
		String Department = getParamS("Department", "");
		String User = getParamS("User", "");
		String type = getParamS("type", "");

		processJsonA(new CTSGridRecord().getCorrespByOverdueTransfers(token, type, Department, User));
	}

	public void cmd_saveuserinfo() throws Exception {
		DBUtil db = null;
		ResultSet rs = null;
		try {
			String data = getParamS("data", "");
			JSONObject jsonObject = new JSONObject(data);
			org.json.JSONObject jsonRet = new org.json.JSONObject();
			String dept = CurrentESSession.getAttributeString("ctsDepartmentID", "");
			String userToken = jsonObject.getString("token");
			String eNotifi = jsonObject.getString("E_notifications");
			String attachOrder = jsonObject.getString("ATTACHMENT_ORDER");
			db = new DBUtil("dPortal");
			jsonRet.put("UserInfo", CTSUtilities.saveInfo(data));
			db.executeUpdate("UPDATE CSUSERROLES  SET E_NOTIFICATIONS='" + eNotifi + "' where USERKEY= '" + userToken
					+ "' and rolekey='" + dept + "' ");
			db.executeUpdate(
					"UPDATE CSUSER  SET ATTACHMENT_ORDER='" + attachOrder + "' where DKEY= '" + userToken + "'  ");
			comments = "E_NOTIFICATIONS is set to '" + eNotifi + "' for user '" + userToken + "' and role '" + dept
					+ "'.";
			processJsonO(jsonRet);
			CurrentCTSPreferences.process();
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		} finally {
			if (db != null) {
				DBUtil.close(db);
			}
		}

	}

	public void cmd_saveusernamear() throws Exception {
		String data = getParamS("data", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		jsonRet.put("UserInfo", CTSUtilities.saveUserNameArAdminConsole(data));
		comments = "Saved user data: " + data.toString();
		processJsonO(jsonRet);
		CurrentCTSPreferences.process();
	}

	public void cmd_saverolenamear() throws Exception {
		String data = getParamS("data", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		jsonRet.put("UserInfo", CTSUtilities.saveRoleNameArAdminConsole(data));
		comments = "Saved role data: " + data.toString();
		processJsonO(jsonRet);
		CurrentCTSPreferences.process();
	}

	public void cmd_addquery() throws Exception {
		token = getParamS("token", "");
		String name = getParamS("name", "");
		String query = getParamS("query", "");
		boolean success = new CTSQueries().saveQueries(token, name, query);
		if (success) {
			processString("success");
			// callAuditTrail("", "", name, "", "SEND", "savequery");
			comments = "Added name: '" + name + "', query '" + query + "'.";
		} else {
			processString("failure");
		}
	}

	public void cmd_savedqueries() throws Exception {
		String token = getParamS("token", "");
		processJsonO(new org.json.JSONObject().put("SavedQueriesResult", new CTSQueries().getQueries(token)));
	}

	public void cmd_getuserquery() throws Exception {
		token = getParamS("token", "");
		String id = getParamS("id", "");
		processJsonO(new org.json.JSONObject().put("GetUserQueryResult", new CTSQueries().getUserQueries(token, id)));
	}

	public void cmd_deletequery() throws Exception {
		token = getParamS("token", "");
		String id = getParamS("id", "");
		comments = "Deleted query ID: " + id;
		processJsonO(new org.json.JSONObject().put("DeleteCommentResult", new CTSQueries().deleteQueries(token, id)));
	}

	public void cmd_privacylist() throws Exception {

		JSONArray array = new JSONArray();

		CtsStaticData.getInstance().getCtsLookupMap().get("PRIVACY").forEach(lookupBean -> {
			try {
				JSONObject obj = new JSONObject();
				obj.put("Value", String.valueOf(lookupBean.getId()));
				obj.put("Text", lookupBean.getDescriptionEn());
				obj.put("TextAr", lookupBean.getDescriptionAr());
				array.put(obj);
			} catch (JSONException e) {
				e.printStackTrace();
			}
		});

		processJsonA(array);
	}

	public void cmd_getpriorties() throws Exception {
		processJsonA(CTSValues.getAllPriorities());
	}

	public void cmd_getfollowupstatus() throws Exception {
		processJsonA(CTSValues.getAllFollowUpStatusses());
	}

	public void cmd_getinstructionsbyuserid() throws Exception {
		String userkey = getParamS("userId", "");
		Long token = Long.valueOf(getParamL("token", 1L));

		processJsonA(CTSValues.getInstructionsByUserId(token));
	}

	public void cmd_followuplist() throws Exception {
		String delegationGctId = getParamS("delegationGctId", "");
		token = getParamS("token", "");
		String nodeId = getParamS("nodeId", "");
		String recordNumber = getParamS("recordNumber", "");
		String pageSize = getParamS("pageSize", "");
		processJsonO(new org.json.JSONObject().put("FollowupListResult",
				new CTSFollowUps().getFollowUpInbox(token, nodeId, recordNumber, pageSize)));
	}

	public void cmd_addfollowup() throws Exception {
		String delegationGctId = getParamS("delegationGctId", "");
		String endDate = getParamS("endDate", "");
		String instruction = getParamS("instruction", "");
		String priority = getParamS("priority", "");
		String privacy = getParamS("privacy", "");
		String startDate = getParamS("startDate", "");
		String subject = getParamS("subject", "");
		String token = getParamS("token", "");

		String folderIds = getParamS("folderIds", "");
		String transferIds = getParamS("transferIds", "");

		String[] folderIdsList = folderIds.split(",");
		String[] transferIdsList = transferIds.split(",");

		String correspondenceType = getParamS("correspondenceType", "");
		for (int i = 0; i < folderIdsList.length; i++) {
			callAuditTrail(folderIdsList[i], transferIdsList[i], subject, "", "SEND", "addfollowup");
		}
		processJsonO(new org.json.JSONObject().put("AddFollowupResult",
				new CTSFollowUps().addFollowUp(delegationGctId, endDate, instruction, priority, privacy, startDate,
						subject, token, folderIds, transferIds, correspondenceType)));
	}

	public void cmd_getfollowup() throws Exception {
		String followupId = getParamS("followupId", "");
		String token = getParamS("token", "");

		String folderIds = getParamS("folderIds", "");
		String[] folderIdsList = folderIds.split(",");

		String subject = new FollowUp(followupId).getStringAttribute("FU_SUBJECT", "");

		processJsonO(
				new org.json.JSONObject().put("GetFollowupResult", new CTSFollowUps().getFollowUp(token, followupId)));
		for (int i = 0; i < folderIdsList.length; i++) {
			callAuditTrail(folderIdsList[i], "", subject, "", "SEND", "loadfollowupmanagement");
			callAuditTrail(folderIdsList[i], "", subject, "", "SEND", "ownersmanagement");
		}
	}

	public void cmd_updatefollowup() throws Exception {
		String followupId = getParamS("followupId", "");
		String instruction = getParamS("instruction", "");
		String priority = getParamS("priority", "");
		String privacy = getParamS("privacy", "");
		String subject = getParamS("subject", "");
		token = getParamS("token", "");
		folderId = getParamS("folderId", "");

		processJsonO(new org.json.JSONObject().put("UpdateFollowupResult",
				new CTSFollowUps().updateFollowUp(followupId, instruction, priority, privacy, subject, token)));
		callAuditTrail(folderId, "", subject, "", "SEND", "updatefollowup");
	}

	public void cmd_postpone() throws Exception {
		String endDate = getParamS("endDate", "");
		String followupId = getParamS("followupId", "");
		String startDate = getParamS("startDate", "");
		token = getParamS("token", "");
		comments = "Postponed followup id '" + followupId + "' to Start Date: '" + startDate + "', End Date: '"
				+ endDate + "'.";
		processJsonO(new org.json.JSONObject().put("PostPoneResult",
				new CTSFollowUps().postponeFollowUp(followupId, startDate, endDate, token)));
		// callAuditTrail("", "", "", "", "SEND", "postponefollowup");
	}

	public void cmd_complete() throws Exception {
		String followupId = getParamS("followupId", "");
		String delegationGctId = getParamS("delegationGctId", "");
		token = getParamS("token", "");
		FollowUp fu = new FollowUp(followupId);
		String subject = fu.getStringAttribute("FU_SUBJECT", "");
		processJsonO(new org.json.JSONObject().put("CompleteResult",
				new CTSFollowUps().completeFollowUp(followupId, token)));
		// callAuditTrail("", "", subject, "", "SEND", "completefollowup");
	}

	public void cmd_cancel() throws Exception {
		String followupId = getParamS("followupId", "");
		token = getParamS("token", "");
		FollowUp fu = new FollowUp(followupId);
		String subject = fu.getStringAttribute("FU_SUBJECT", "");
		comments = "Canceled follow-up ID: " + followupId;
		processJsonO(
				new org.json.JSONObject().put("CancelResult", new CTSFollowUps().cancelFollowUp(followupId, token)));
		// callAuditTrail("", "", subject, "", "SEND", "cancelfollowup");
	}

	public void cmd_availableowers() throws Exception {
		String followupId = getParamS("followupId", "");
		token = getParamS("token", "");
		processJsonO(new org.json.JSONObject().put("AvailableOwersResult",
				new CTSFollowUps().availableOwners(followupId, token)));
	}

	public void cmd_addowner() throws Exception {
		String followupId = getParamS("followupId", "");
		String ownerGctId = getParamS("ownerGctId", "");
		token = getParamS("token", "");
		folderId = getParamS("folderId ", "");
		comments = "Follow-up ID: '" + followupId + "', Owner ID: '" + ownerGctId + "'.";
		processJsonO(new org.json.JSONObject().put("AddOwnerResult",
				new CTSFollowUps().addOwner(followupId, ownerGctId, token)));
		// callAuditTrail(folderId, "", "", "", "SEND", "addowner");
	}

	public void cmd_saveinstructions() throws Exception {
		String description = getParamS("description", "");
		byte[] bytes = description.getBytes(StandardCharsets.ISO_8859_1);
		description = new String(bytes, StandardCharsets.UTF_8);
		String userId = getParamS("userId", "");
		Long token = Long.valueOf(getParamL("token", -1L));
		Long instructionId = Long.valueOf(getParamL("instructionId", -1L));
		comments = "User ID: '" + userId + "', Instruction ID: " + instructionId + "', Description: " + description;
		processJsonO(new org.json.JSONObject().put("InstructionsResult",
				new Instructions().saveinstructions(token, description, instructionId)));
	}

	public void cmd_removeowner() throws Exception {
		String followupId = getParamS("followupId", "");
		String ownerId = getParamS("ownerId", "");
		token = getParamS("token", "");
		folderId = getParamS("folderId", "");
		comments = "Follow-up ID: '" + followupId + "', Owner ID: '" + ownerId + "'.";
		processJsonO(new org.json.JSONObject().put("RemoveOwnerResult",
				new CTSFollowUps().removeOwner(followupId, ownerId, token)));
		// callAuditTrail(folderId, "", "", "", "SEND", "removeowner");
	}

	public void cmd_savecomment() throws Exception {
		String comment = getParamS("comment", "");
		String commentId = getParamS("commentId", "");
		String delegatedUserGctId = getParamS("delegatedUserGctId", "");
		String followupId = getParamS("followupId", "");
		token = getParamS("token", "");
		folderId = getParamS("folderId", "");
		comments = "Follow-up ID: '" + followupId + "', Comment ID: '" + commentId + "'.";
		processJsonO(new org.json.JSONObject().put("SaveCommentResult",
				new CTSFollowUps().saveComment(token, followupId, comment, commentId, delegatedUserGctId)));
		// callAuditTrail(folderId, "", comment, "", "SEND", "savecomment");
	}

	public void cmd_deletecomment() throws Exception {
		String commentId = getParamS("commentId", "");
		String delegatedUserGctId = getParamS("delegatedUserGctId", "");
		String followupId = getParamS("followupId", "");
		token = getParamS("token", "");
		comments = "Deleted comment ID: '" + commentId + "', Follow-up ID: '" + followupId + "'.";
		processJsonO(new org.json.JSONObject().put("DeleteCommentResult",
				new CTSFollowUps().deleteComment(token, followupId, commentId, delegatedUserGctId)));
	}

	public void cmd_getownersdata() throws Exception {
		token = getParamS("token", "");
		processJsonO(new org.json.JSONObject().put("GetOwnersDataResult", new CTSAttributes().getOwnersData(token)));
	}

	public void cmd_followupsearch() throws Exception {
		String pageSize = getParamS("pageSize", "");
		String recordNumber = getParamS("recordNumber", "");
		token = getParamS("token", "");
		String where = getParamS("where", "");
		processJsonO(new org.json.JSONObject().put("FollowupSearchResult",
				new CTSFollowUps().getFollowUps(token, where, pageSize, recordNumber)));
	}

	public void cmd_sendnotificationtoowners() throws Exception {
		String followupId = getParamS("followupId", "");
		token = getParamS("token", "");
		comments = "Notification on follow-up ID '" + followupId + "' sent to '" + token + "'.";
		processJsonO(CTS_Notifications.sendNotifications(followupId, token));
	}

	public void cmd_usernotificationscount() throws Exception {
		token = getParamS("token", "");
		processString(CTS_Notifications.countNotifications(token));
	}

	public void cmd_usernotifications() throws Exception {
		token = getParamS("token", "");
		processJsonA(CTS_Notifications.getUserNotifications(token));
	}

	public void cmd_deletenotifications() throws Exception {
		token = getParamS("token", "");
		String id = getParamS("id", "");
		comments = "Deleted notification ID '" + id + "' for User ID '" + token + "'.";
		processJsonA(CTS_Notifications.deleteNotification(token, id));
	}

	public void cmd_admindeleterecord() throws Exception {
		token = getParamS("token", "");
		MultiValue<Object> Ids = this.params.getParamMultiValue("Ids[]");
		String dbName = getParamS("dbName", "");
		String tableName = getParamS("tableName", "");
		for (Object id : Ids) {
			DBObject db = new DBObject(dbName, tableName, String.valueOf(id), false);
			db.delete();
		}
		comments = "User ID: '" + token + "', Record ID's: '" + Ids + "', DB Name: " + dbName + "', Table Name: '"
				+ tableName + "'.";
		processJsonO(new org.json.JSONObject());
	}

	public void cmd_restorecorrespondences() throws Exception {
		String token = getParamS("token", "");
		MultiValue<Object> Ids = this.params.getParamMultiValue("Ids[]");
		for (Object id : Ids) {
			TransferHistory transferHistory = new TransferHistory(String.valueOf(id));
			String transferId = transferHistory.getStringAttribute("TRANSFER_ID", "");
			String folderId = transferHistory.getStringAttribute("FOLDER_ID", "");
			Transfer transfer = new Transfer(transferId);
			String sql = "select TRANSFER_STATUS FROM CTS_TRANSFER_HISTORY WHERE TRANSFER_STATUS!='Closed' and TRANSFER_ID="
					+ transferId + " and " + "FOLDER_ID" + "=" + folderId + " order by " + "DKEY" + " desc";
			String prevStatus = SqlTool.selectFirstColumnToString("CTS", sql, "");
			transfer.setAttribute("TRANSFER_STATUS", prevStatus);
			transfer.save();
			transferHistory.setAttribute("TRANSFER_STATUS", prevStatus);
			transferHistory.save();
			callAuditTrail(folderId, transferId, token, "", "", "cmd_restorecorrespondences");
		}
		processJsonO(new org.json.JSONObject());
	}

	public void cmd_getdmschildelement() throws Exception {
	}

	public void cmd_getdmschildelementbyid() throws Exception {
	}

	public void cmd_completeandarchivedocument() throws Exception {
	}

	public void cmd_uploadfromdms() throws Exception {
	}

	public void cmd_deactivate() throws Exception {
		token = getParamS("token", "");
		folderId = getParamS("documentId", "");
		transferId = getParamS("transferId", "");

		Transfer transfer = new Transfer(transferId);
		transfer.updateStatus(transferId, "Deactivated");
	}

	public void cmd_saveuserdepartment() throws Exception {
		String data = getParamS("data", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		jsonRet.put("UserInfo", CTSUtilities.saveDepartment(data));
		comments = "Data: " + data.toString();
		processJsonO(jsonRet);
	}

	public void cmd_prepareforsignature() throws Exception {
		folderId = getParamS("documentId", "");
		String generateMultiple = getParamS("generateMultiple", "");
		Attachment originalMail = new Attachment().getOriginalMailAttByFolderId(folderId);
		originalMail.prepareToSignature(folderId, generateMultiple);
		// CTSUtilities.auditTrail(new Folder(folderId), null, "PREPAREFORSIGN");
		processJsonO(new org.json.JSONObject());
	}

	public void cmd_addexternalstructure() throws Exception {
		token = getParamS("token", "");
		String Name = new String(getParamS("Name", "").getBytes("ISO-8859-1"), "UTF-8");
		String NameAr = new String(getParamS("NameAr", "").getBytes("ISO-8859-1"), "UTF-8");
		String Address = getParamS("Address", "");
		String Email = getParamS("Email", "");
		String Telephone = getParamS("Telephone", "");
		comments = "Added organization: " + Name;
		CTSExternalOrganization.AddExternalOrganization(token, Name, NameAr, Address, Email, Telephone);
	}

	public void cmd_getfavorites() throws Exception {
		processJsonA(CTSTransferEntity.getAllFavorites());
	}

	public void cmd_addtofavorites() throws Exception {
		token = getParamS("token", "");
		String favoritesGridList = getParamS("favoritesGridList", "");
		comments = "User: '" + token + "', favorites: '" + favoritesGridList + "'.";
		FavoriteUser.addFavorite(token, favoritesGridList);
	}

	public void cmd_deletefavorite() throws Exception {
		token = getParamS("token", "");
		String favoritesGridList = getParamS("favoritesGridList", "");
		comments = "User: '" + token + "', favorites: '" + favoritesGridList + "'.";
		FavoriteUser.deleteFavorite(token, favoritesGridList);
	}

	public void cmd_getusercheckedorganizations() throws Exception {
		String sendingUserID = getParamS("sendingUserID", "");
		String user = CurrentESSession.getUserCode();
		processXML(new Organizations(user, false, false).toJdomCheck(sendingUserID, "false", "true"));
	}

	public void cmd_saveusersendingroles() throws Exception {
		String checked = getParamS("checkedSend", "");
		String unChecked = getParamS("uncheckedsend", "");
		String sendingUserID = getParamS("sendingUserID", "");

		JSONParser jsonParser = new JSONParser();
		org.json.JSONObject ret = new org.json.JSONObject();
		String ReceivingDepID = null;
		String ReceivingOrgName = null;
		String ReceivingDepName = null;
		String ReceivingEntityType = null;
		UserAPI uApi = new UserAPI(Long.valueOf(sendingUserID).longValue());

		OrganizationSendingRules orgSending = new OrganizationSendingRules();
		org.json.simple.JSONArray jsonCheckedObject = (org.json.simple.JSONArray) jsonParser.parse(checked);
		org.json.simple.JSONArray jsonUnCheckedObject = (org.json.simple.JSONArray) jsonParser.parse(unChecked);
		try {
			if (jsonCheckedObject.size() > 0) {
				for (int i = 0; i < jsonCheckedObject.size(); i++) {
					Object object = jsonCheckedObject.get(i);
					org.json.simple.JSONObject checkedObject = (org.json.simple.JSONObject) jsonParser
							.parse(object.toString());
					ReceivingEntityType = (String) checkedObject.get("TYPE");
					if (ReceivingEntityType.equalsIgnoreCase("group")) {
						ReceivingDepName = (String) checkedObject.get("NAME");
						ReceivingDepID = (String) checkedObject.get("DKEY");
						ReceivingOrgName = "-1";
					} else {
						ReceivingDepName = (String) checkedObject.get("NAME");
						RoleAPI roleapi = new RoleAPI(ReceivingDepName);
						ReceivingDepID = String.valueOf(roleapi.getRole().getRoleID());
						ReceivingOrgName = (String) checkedObject.get("ORG_NAME");
					}
					orgSending.insertUserSendingRules(checkedObject, "User", uApi.getUser().getUserCode(),
							sendingUserID, ReceivingDepID, ReceivingOrgName, "0");
				}
			}
			if (jsonUnCheckedObject.size() > 0) {
				for (int j = 0; j < jsonUnCheckedObject.size(); j++) {
					Object uncheckedObject = jsonUnCheckedObject.get(j);
					org.json.simple.JSONObject unCheckedObject = (org.json.simple.JSONObject) jsonParser
							.parse(uncheckedObject.toString());
					ReceivingEntityType = (String) unCheckedObject.get("TYPE");
					if (ReceivingEntityType.equalsIgnoreCase("group")) {
						ReceivingDepID = (String) unCheckedObject.get("DKEY");
					} else {
						ReceivingDepName = (String) unCheckedObject.get("NAME");
						RoleAPI roleapi = new RoleAPI(ReceivingDepName);
						ReceivingDepID = String.valueOf(roleapi.getRole().getRoleID());
					}
					orgSending.deleteUserSendingRules(ReceivingDepID, sendingUserID, "0");
				}
			}
			comments = "Sending User: '" + uApi.getUser().getUserCode() + "', Checked: '" + checked + "', Un-Checked: '"
					+ unChecked + "'.";
			ret.put("success", "true");
		} catch (Exception e) {
			ret.put("success", "false");
			ret.put("ERROR", e.getMessage());
		}
		processJsonO(ret);
	}

	public void cmd_getdocumentfilesbyuser() throws Exception {
		try {
			token = getParamS("token", "");
			transferId = getParamS("transferId", "");
			Transfer t = new Transfer(transferId);
			folderId = t.getFolderID();

			processJsonA(CTSDocumentAttachment.getFilesByUser(folderId));
		} catch (Exception e) {
			processString(e.getMessage());
		}
	}

	public void cmd_getcurrentattachmentsids() throws Exception {
		org.json.JSONObject jsonObject = null;
		try {
			jsonObject = new org.json.JSONObject();
			String data = getParamS("data", "");
			org.json.JSONObject jsonOb = new org.json.JSONObject(data);
			String token = jsonOb.getString("token");
			transferId = jsonOb.getString("transferId");
			folderId = jsonOb.getString("documentId");
			org.json.JSONArray transfersIds = jsonOb.getJSONArray("transferIds");
			org.json.JSONArray documentIds = jsonOb.getJSONArray("documentIds");
			if (folderId.equalsIgnoreCase("")) {
				List<Object> list = new ArrayList();
				for (int i = 0; i < documentIds.length(); i++) {
					list.add(documentIds.getString(i));
				}
				String ids = StringUtils.join(list, ",");
				jsonObject.put("CurrentAttachments", CTSDocumentAttachment.getFilesForCorrespondences(ids));
			} else {
				jsonObject.put("CurrentAttachments", CTSDocumentAttachment.getFiles(folderId));
			}
			processJsonO(jsonObject);
		} catch (Exception e) {
			processString(e.getMessage());
		}
	}

	public void cmd_gettransferattachments() throws Exception {
		org.json.JSONArray jsonAr = null;
		try {
			jsonAr = new org.json.JSONArray();
			String data = getParamS("data", "");
			org.json.JSONObject jsonOb = new org.json.JSONObject(data);
			token = jsonOb.getString("token");
			folderId = jsonOb.getString("documentId");

			org.json.JSONArray currentAttachments = jsonOb.getJSONArray("currentAttachments");

			List<Object> list = new ArrayList();
			for (int i = 0; i < currentAttachments.length(); i++) {
				list.add(currentAttachments.getJSONObject(i).getString("Id"));
			}
			String ids = StringUtils.join(list, ",");

			jsonAr = CTSDocumentAttachment.getTransferAttachments(folderId, ids);

			processJsonA(jsonAr);
		} catch (Exception e) {
			processString(e.getMessage());
		}
	}

	public void cmd_getdocumentbookmarks() throws Exception {
		token = getParamS("token", "");
		String filePath = getParamS("filePath", "");
		filePath = URLDecoder.decode(filePath, "UTF-8");
		org.json.JSONArray jsonNames = new org.json.JSONArray();
		org.json.JSONArray jsonId = new org.json.JSONArray();
		org.json.JSONObject jsonOb = new org.json.JSONObject();
		com.aspose.words.Document doc = null;
		File f = new File(filePath);
		doc = new com.aspose.words.Document(f.getPath());
		BookmarkCollection bookmarks = doc.getRange().getBookmarks();
		if (bookmarks.getCount() > 0) {
			for (Bookmark bookmark : bookmarks) {
				String name = bookmark.getName();
				if (!name.equalsIgnoreCase("_GoBack")) {
					jsonNames.put(clsStaticData.transKeyWord(name, CurrentESSession.getPreferedUserLanguage()));
					jsonId.put(name);
				}
			}
		}
		jsonOb.put("TranslatedNames", jsonNames);
		jsonOb.put("IdNames", jsonId);
		processJsonO(jsonOb);
	}

	public void cmd_fillmanualbookmarks() throws Exception {
		String data = getParamS("data", "");
		org.json.JSONObject jsonOb = new org.json.JSONObject(data);
		token = jsonOb.getString("token");
		folderId = jsonOb.getString("documentId");
		org.json.JSONArray keys = jsonOb.getJSONArray("keys");
		org.json.JSONArray values = jsonOb.getJSONArray("values");
		String attachmentIds = jsonOb.getString("attachmentIds");
		if ((attachmentIds.equalsIgnoreCase("")) || (attachmentIds.length() == 2)) {
			CTSTemplate.UpdateTemplatesManually(folderId, keys, values);
		} else if (folderId.indexOf(",") > -1) {
			String[] docIds = folderId.split(",");
			String[] attachmentId = attachmentIds.split(",");
			for (int i = 0; i < docIds.length; i++) {
				Attachment attachment = new Attachment(attachmentId[i]);
				CTSTemplate.UpdateTemplatesManuallyFromTransfer(docIds[i], keys, values, attachment);
			}
		} else {
			Attachment attachment = new Attachment(attachmentIds);
			CTSTemplate.UpdateTemplatesManuallyFromTransfer(folderId, keys, values, attachment);
		}
		processString("True");
	}

	public void cmd_attachtemplate() throws Exception {
		token = getParamS("token", "");
		String templatePath = getParamS("templatePath", "");
		String DocumentId = getParamS("DocumentId", "");

		String templateName = getParamS("templateName", "");

		org.json.JSONArray jsonAr = new org.json.JSONArray();

		File file = new File(templatePath);

		String filename = file.getName();
		ESDocParams esParams = new ESDocParams(file);

		String folderId = "2S";
		String attachtype = "A";
		if (DocumentId.indexOf(',') > -1) {
			String[] docIds = DocumentId.split(",");
			for (int i = 0; i < docIds.length; i++) {
				Attachment attach = new Attachment();

				attach.addFile(token, folderId, templateName, docIds[i], esParams, attachtype, Boolean.valueOf(true));
				jsonAr.put(attach.getStringAttribute("DKEY", ""));
				callAuditTrail(docIds[i], "", token, "", "", "cmd_attachtemplate");
			}
		} else {
			Attachment attach = new Attachment();

			attach.addFile(token, folderId, templateName, DocumentId, esParams, attachtype, Boolean.valueOf(true));
			jsonAr.put(attach.getStringAttribute("DKEY", ""));
			callAuditTrail(DocumentId, "", token, "", "", "cmd_attachtemplate");
		}
		processJsonA(jsonAr);
	}

	public void cmd_addtags() throws Exception {
		String tag = getParamS("tag", "");
		new CTSTags().addTag(tag);
		comments = "Tag to add: " + tag;
		processJsonA(CTSAttributes.getTags());
	}

	public void cmd_prepareforsignaturewithsave() throws Exception {
		folderId = getParamS("documentId", "");
		String generateMultiple = getParamS("generateMultiple", "");
		Attachment originalMail = new Attachment().getOriginalMailAttByFolderId(folderId);
		originalMail.prepareToSignature(folderId, generateMultiple);
		// CTSUtilities.auditTrail(new Folder(documentId), null, "PREPAREFORSIGN");
		processJsonO(new org.json.JSONObject());
	}

	public void cmd_templates() throws IOException, Exception {
		String documentCategory = getParamS("documentCategory", "");
		folderId = getParamS("documentId", "");
		transferId = getParamS("transferId", "");
		processJsonA(CTSTemplate.getTemplatesforAType(documentCategory));
		// callAuditTrail(folderId, transferId, "", "", "SEND",
		// "loadcorrespondencebytemplatetree");
	}

	public void cmd_renameattachement() throws Exception {
		String AttId = getParamS("attachementId", "");
		String Attname = getParamS("name", "");

		byte[] bytes = Attname.getBytes(StandardCharsets.ISO_8859_1);
		Attname = new String(bytes, StandardCharsets.UTF_8);
		if (Attname.length() > 40) {
			Attname = Attname.substring(0, 39);
		}
		Attachment attach = new Attachment(AttId);
		ESDocAPI[] docApi = attach.getAttachedFiles();

		String noExtfileName = docApi[0].getLatestRevision().getDocName().substring(0,
				docApi[0].getLatestRevision().getDocName().lastIndexOf("."));
		String ExtfileName = docApi[0].getLatestRevision().getDocName().substring(
				docApi[0].getLatestRevision().getDocName().lastIndexOf(".") + 1,
				docApi[0].getLatestRevision().getDocName().length());
		String sourceuri = docApi[0].getLatestRevision().getDocURI().toString();

		ESDocParams docParams = new ESDocParams(sourceuri);
		docParams.setDocName(Attname + "." + ExtfileName);
		attach.setAttribute("ATTACH_NAME", Attname + "." + ExtfileName);
		docApi[0].lock();
		docApi[0].addRevision(docParams);
		docApi[0].unlock();
		attach.save();

		folderId = attach.getStringAttribute("FOLDER_ID", "");
		transferId = attach.getStringAttribute("TRANSFER_ID", "");
		comments = "New attachment name: " + Attname + "." + ExtfileName;
		// callAuditTrail(folderId, transferId, Attname + "." + ExtfileName, "", "SEND",
		// "renameattachement");
		processJsonO(new org.json.JSONObject());
	}

	public void cmd_restoreoriginalmail() throws Exception {
		folderId = getParamS("documentId", "");
		String categoryId = getParamS("categoryId", "");
		org.json.JSONObject JO = new org.json.JSONObject(new Attachment().restoreAttach(folderId));

		processString(JO.getString("text"));
	}

	public void cmd_attachementhistory() throws IOException, Exception {
		String attachmentId = getParamS("attachmentId", "");
		folderId = getParamS("documentId", "");

		processJsonA(new Attachment().getRevisions(attachmentId));
		// callAuditTrail(folderId, "", "", "", "SEND", "loadversionshistory");
	}

	public void cmd_deletefileversion() throws IOException, Exception {
		String attachmentId = getParamS("attachmentId", "");
		String version = getParamS("versionName", "");
		String revName = new Attachment().deleteFileVersion(attachmentId, version);

		Attachment attach = new Attachment(attachmentId);
		folderId = attach.getStringAttribute("FOLDER_ID", "");
		transferId = attach.getStringAttribute("TRANSFER_ID", "");

		// callAuditTrail(folderId, transferId, revName, "", "SEND",
		// "deletefileversion");
		processJsonO(new org.json.JSONObject());
	}

	public void cmd_restorefileversion() throws Exception {
		String attachmentId = getParamS("attachmentId", "");
		String version = getParamS("versionName", "");
		new Attachment().restoreFileVersion(attachmentId, version);

		Attachment attach = new Attachment(attachmentId);
		folderId = attach.getStringAttribute("FOLDER_ID", "");
		transferId = attach.getStringAttribute("TRANSFER_ID", "");
		String attachName = attach.getStringAttribute("ATTACH_NAME", "");

		// callAuditTrail(folderId, transferId, attachName, "", "SEND",
		// "restorefileversion");
		processJsonO(new org.json.JSONObject());
	}

	public void cmd_upload() throws Exception {
		token = getParamS("token", "");
		String folderName = getParamS("folderId", "");
		folderId = getParamS("documentId", "");
		String AttId = getParamS("AttId", "");
		String Reupload = getParamS("Reupload", "");
		String DocIdTask = getParamS("DocumentIdTask", "");
		transferId = getParamS("TransferId", "");
		String delegatedUserGctId = getParamS("delegatedUserGctId", "");
		String fromWhere = getParamS("fromWhere", "");
		String roleName = getParamS("departmentInput", "");
		String serviceType = getParamS("servicetype", "") == null ? "10" : getParamS("servicetype", "");
		String archiveConfirm = getParamS("archiveConfirm", "");
		String isScan = getParamS("scan", "");

		org.json.JSONObject jsonRet = new org.json.JSONObject();
		String attachtype;
		if (folderName.equalsIgnoreCase("1S")) {
			attachtype = "C";
		} else {
			attachtype = "A";
		}
		File f = null;
		String fileEx = null;
		try {
			f = new File(ESServlet.getUploadedFilePath(this.params, ""));
			fileEx = f.getName();
			fileEx = fileEx.substring(fileEx.lastIndexOf("."));

		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();

		}

		String branchName = (String) CurrentESSession.getAttribute("P_BRANCH_NAME");
		String nameAR = (String) CurrentESSession.getAttribute("ctsDepartment_ar");
		// String bName = CurrentCTSPreferences.getc ;

		// System.out.println("bName :: : : : : "+branchName);

		String filename = null;
		SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy_HH:mm:ss");
		Date date = new Date();
		filename = f.getName();
		if (isScan != null && isScan.equalsIgnoreCase("true")) {
			String strUserCode = CurrentESSession.getUserCode();
			filename = branchName + "-" + roleName + "-" + formatter.format(date);
			StringBuilder strBuilder = new StringBuilder();
			filename = f.getName();
			strBuilder.append(branchName);
			strBuilder.append("_");
			// strBuilder.append(nameAR);
			strBuilder.append(strUserCode);
			strBuilder.append("_");
			strBuilder.append(formatter.format(date));

			filename = strBuilder.toString().replaceAll("\\s+", "_");
		}

		ESDocParams esParams = new ESDocParams(f);
		if ((folderId.length() == 0) && (!DocIdTask.equalsIgnoreCase(""))) {
			String result = Correspondence.NewCorrespondenceByTemplate(token, "Outgoing", transferId,
					delegatedUserGctId);
			folderName = "1S";
			attachtype = "C";
			Attachment attach = new Attachment();
			FolderTransfer ft = new FolderTransfer().getFolderTransferFromDocIdWithCreated(result);
			String transId = ft.getStringAttribute("TRANSFER_ID", "");
			attach.addFile(token, folderName, filename, result, esParams, attachtype, Boolean.valueOf(false));
			jsonRet.put("CreateFromFile", "OutgoingFromIncByFile");
			jsonRet.put("TransferId", transId);
			processJsonO(jsonRet);
			return;
		}
		if ((folderId.length() != 0) && (DocIdTask.equalsIgnoreCase("fromInbox"))) {
			String result = "";
			if ("Internal".equals(fromWhere)) {
				result = Correspondence.NewCorrespondenceByTemplate(token, "Outgoing", transferId, delegatedUserGctId,
						fromWhere);
			} else {
				result = Correspondence.NewCorrespondenceByTemplate(token, "Outgoing", transferId, delegatedUserGctId);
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
					serviceType, transferId);
			jsonRet.put("CreateFromFile", "true");
			jsonRet.put("TransferId", transId);
			jsonRet.put("documentID", result);
			String language = CurrentESSession.getPreferedUserLanguage().toUpperCase();
			jsonRet.put("FolderView", "CSFOLDER_OUTGOING_" + language);
			processJsonO(jsonRet);
			return;
		}
		if (Reupload.equalsIgnoreCase("true")) {
			Attachment attach = new Attachment(AttId);
			attach.reuploadFile(filename, esParams);
			callAuditTrail(folderId, transferId, filename, "", "SEND", "reuploaddocument");
			processJsonO(jsonRet);
		} else if (folderId.contains(",")) {
			String[] ids = folderId.split(",");
			jsonRet.put("CreateFromFile", "false");
			for (int i = 0; i < ids.length; i++) {
				Attachment attach = new Attachment();
				attach.addFile(token, folderName, filename, ids[i], esParams, attachtype, Boolean.valueOf(false),
						serviceType, transferId);
			}
			processJsonO(jsonRet);
		} else {
			if ((folderId.length() == 0) && (DocIdTask.equalsIgnoreCase(""))) {
				jsonRet = cmd_createdocumentwithfile();
				folderName = "1S";
				attachtype = "C";
				jsonRet.put("CreateFromFile", "true");
				folderId = jsonRet.getString("documentID");
			} else {
				jsonRet.put("CreateFromFile", "false");
			}
			Attachment attach = new Attachment();
			attach.addFile(token, folderName, filename, folderId, esParams, attachtype, Boolean.valueOf(false),
					serviceType, transferId);
			callAuditTrail(folderId, transferId, filename, "", "ADDATTACHMENT", "attachdocument");
			jsonRet.put("uploadedAttachmentId", attach.getID());
			processJsonO(jsonRet);
		}
	}

	public void cmd_getcombodata() throws Exception {
		DBUtil db = null;
		ResultSet rs = null;

		String dbName = getParamS("DBName", "");
		String tableName = getParamS("TableName", "");
		String where = getParamS("Where", "");

		String displayField = getParamS("DisplayField", "");
		String valueField = getParamS("ValueField", "");
		try {
			String strSQL = "SELECT * FROM " + tableName;
			if ((where != null) && (where.length() > 0)) {
				strSQL = strSQL + " WHERE " + where;
			}
			db = new DBUtil(dbName);
			rs = db.execQuery(strSQL);
			org.json.JSONArray arr = new org.json.JSONArray();
			while (rs.next()) {
				org.json.JSONObject returnObj = new org.json.JSONObject();
				returnObj.put(valueField, rs.getString(valueField));
				returnObj.put(displayField, rs.getString(displayField));
				arr.put(returnObj);
			}
			processJsonA(arr);
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
	}

	public void cmd_showreport() throws Exception {
		String dkey = getParamS("Dkey", "");
		String code = getParamS("code", "");
		if (code.equalsIgnoreCase("Barcode_Main_Search")) {
			if (CurrentESSession.getPreferedUserLanguage().equals("EN")) {
				code = code + "_En";
			} else {
				code = code + "_Ar";

			}

		}
		String output = getParamS("output", "Pdf");
		boolean signatureInfo = getParamB("SignatureInfo", false);
		boolean addUserInfo = getParamB("UserInfo", false);
		boolean imagePath = getParamB("ImagePath", false);
		boolean showDeptDesc = getParamB("showDeptDesc", false);

		AReportObject rep = null;
		ReportsAPI reportAPI = null;
		if ((dkey != null) && (!dkey.equalsIgnoreCase(""))) {
			reportAPI = new ReportsAPI(Convert.objectToInt(dkey).intValue());
		} else if (!code.equalsIgnoreCase("")) {
			reportAPI = new ReportsAPI(code);
		}
		rep = reportAPI.GetInstance();
		ReportsService rptService = (ReportsService) clsStaticData.getService("rpt");
		if (signatureInfo) {
			String strSignInfo = rptService.getParamValue("SignatureInfo", "");
			String strSignName = rptService.getParamValue("SignatureName", "");
			String paramNames = getParamS("paramNames", "");
			String paramValues = getParamS("paramValues", "");
			if ((paramNames != null) && (paramNames.length() > 0)) {
				paramNames = paramNames + ",Default_SignatureInfo,Default_SignatureName";
				paramValues = paramValues + "~~" + strSignInfo + "~~" + strSignName;
			} else {
				paramNames = "Default_SignatureInfo,Default_SignatureName";
				paramValues = strSignInfo + "~~" + strSignName;
			}

			this.params.setParam("paramNames", paramNames);
			this.params.setParam("paramValues", paramValues);
		}
		if (addUserInfo) {
			String strUserCode = CurrentESSession.getUserCode();
			UserAPI user = new UserAPI(strUserCode);
			String strUserName = user.getUser().getUserFirstName();
			String paramNames = getParamS("paramNames", "");
			String paramValues = getParamS("paramValues", "");
			if ((paramNames != null) && (paramNames.length() > 0)) {
				paramNames = paramNames + ",Default_UserCode,Default_UserName";
				paramValues = paramValues + "~~" + strUserCode + "~~" + strUserName;
			} else {
				paramNames = "Default_UserCode,Default_UserName";
				paramValues = strUserCode + "~~" + strUserName;
			}
			this.params.setParam("paramNames", paramNames);
			this.params.setParam("paramValues", paramValues);
		}
		if (imagePath) {
			String image = "images/login/CTSLoginLogoEN.png";
			// CoreService coreService = (CoreService) clsStaticData.getService("core");
			// String mainPath = coreService.getParamValue("core-contexturl", "");
			String mainPath = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath",
					"");
			if (CurrentESSession.getPreferedUserLanguage().equals("AR")) {
				image = "images/login/CTSLoginLogoAR.png";
			}
			String fullPath = mainPath.replace("\\", "/") /* + "/" */ + image;
			fullPath = fullPath.replace("/", "//");
			String paramNames = getParamS("paramNames", "");
			String paramValues = getParamS("paramValues", "");
			if ((paramNames != null) && (paramNames.length() > 0)) {
				paramNames = paramNames + ",Default_imagePath";
				paramValues = paramValues + "~~" + fullPath;
			} else {
				paramNames = "Default_imagePath";
				paramValues = fullPath;
			}
			this.params.setParam("paramNames", paramNames);
			this.params.setParam("paramValues", paramValues);
		}

		if (showDeptDesc) {
			String paramNames = getParamS("paramNames", "");
			String paramValues = getParamS("paramValues", "");

			JSONObject generalDeptObj = CurrentCTSPreferences.getGeneralDeptOfCurrentDept();
			if (generalDeptObj != null) {
				paramNames += ",GENERAL_DEPT";
				paramValues += "~~" + generalDeptObj.getString("description");
			}

			String currentDept = CurrentESSession.getAttributeString(CurrentCTSPreferences.P_CTSDEPARTMENT_AR, "");
			paramNames += ",CURRENT_DEPT";
			paramValues += "~~" + currentDept;

			this.params.setParam("paramNames", paramNames);
			this.params.setParam("paramValues", paramValues);
		}
	//	if (code.equalsIgnoreCase("Barcode_Main_Search_Ar") || code.equalsIgnoreCase("Barcode_Main_Search_En")) {
			String paramNames = getParamS("paramNames", "");
			String paramValues = getParamS("paramValues", "");
			// String link="D:\\Workspaces\\TAKAMOL_WS\\TAKAMOL\\";
			String link = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");

			paramNames = paramNames + ",link";
			paramValues = paramValues + "~~" + link;
			this.params.setParam("paramNames", paramNames);
			this.params.setParam("paramValues", paramValues);
//		}
		File exportFile = null;
		if ((output != null) && (output.length() > 0)) {
			Hashtable<String, Object> htParams = ((HashtableParams) this.params.getVector().firstElement())
					.toHashTable();
			if (output.equalsIgnoreCase(AReportObject.ExportTypes.PDF.name())) {
				// this.params.getRespObj().setContentType("application/pdf");
				exportFile = rep.ExportToPdf(htParams);
			} else if (output.equalsIgnoreCase(AReportObject.ExportTypes.HTML.name())) {
				exportFile = rep.ExportToHtml(htParams, this.params.getReqObj(), this.params.getRespObj(), output);
			} else if (output.equalsIgnoreCase(AReportObject.ExportTypes.XLS.name())) {
				this.params.getRespObj().setContentType("application/vnd.ms-excel");
				exportFile = rep.ExportToXls(htParams, this.params.getRespObj().getOutputStream());
			} else if (output.equalsIgnoreCase(AReportObject.ExportTypes.DOC.name())) {
				this.params.getRespObj().setContentType("application/msword");
				exportFile = rep.ExportToDoc(htParams, this.params.getRespObj().getOutputStream());
			}
		}

		//
		// if ((output != null) && (output.length() > 0)) {
		// Hashtable<String, Object> htParams = ((HashtableParams)
		// this.params.getVector().firstElement())
		// .toHashTable();
		//
		// if (output.equalsIgnoreCase(AReportObject.ExportTypes.PDF.name())) {
		// this.params.getRespObj().setContentType("application/pdf");
		// exportFile = rep.ExportToPdf(htParams);
		// } else if (output.equalsIgnoreCase(AReportObject.ExportTypes.HTML.name())) {
		// exportFile = rep.ExportToHtml(htParams, this.params.getReqObj(),
		// this.params.getRespObj(), output);
		// } else if (output.equalsIgnoreCase(AReportObject.ExportTypes.XLS.name())) {
		// this.params.getRespObj().setContentType("application/vnd.ms-excel");
		// exportFile = rep.ExportToXls(htParams,
		// this.params.getRespObj().getOutputStream());
		// } else if (output.equalsIgnoreCase(AReportObject.ExportTypes.DOC.name())) {
		// this.params.getRespObj().setContentType("application/msword");
		// exportFile = rep.ExportToDoc(htParams,
		// this.params.getRespObj().getOutputStream());
		// }
		// }

		String name = exportFile.getName();

		// Extract the file name with extension
		// String fileNameWithExt = exportFile.get;
		// ESDMS

		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String hostName = ctscService.getParam("HostName").getValue();

		String pdfUrl = hostName + "tmp/" + name; // Adjust to your file's location
		String tabTitle = clsStaticData.transKeyWord("ESDMS", CurrentESSession.getPreferedUserLanguage().toUpperCase()); // Tab
																															// name
																															// you
																															// want
																															// to
																															// display

		// Set the response content type to HTML
		this.params.getRespObj().setContentType("text/html");

		// Write an HTML wrapper that includes the PDF in an <iframe> or <embed>
		this.params.getRespObj().getWriter().println("<!DOCTYPE html>");
		this.params.getRespObj().getWriter().println("<html>");
		this.params.getRespObj().getWriter().println("<head>");
		this.params.getRespObj().getWriter().println("<title>" + tabTitle + "</title>");
		this.params.getRespObj().getWriter().println("<style>");
		this.params.getRespObj().getWriter()
				.println("  html, body { margin: 0; padding: 0; height: 100%; overflow: hidden; }");
		this.params.getRespObj().getWriter().println("  iframe { width: 100%; height: 100%; border: none; }");
		this.params.getRespObj().getWriter().println("</style>");
		this.params.getRespObj().getWriter().println("</head>");
		this.params.getRespObj().getWriter().println("<body>");
		this.params.getRespObj().getWriter().println("  <iframe src='" + pdfUrl + "'></iframe>");
		this.params.getRespObj().getWriter().println("</body>");
		this.params.getRespObj().getWriter().println("</html>");
	}

	public void cmd_deletefolder() throws Exception {
		String TagId = getParamS("folderId", "");
		AttachmentTags tag = new AttachmentTags(TagId);
		folderId = tag.getStringAttribute("FOLDER_ID", "");
		transferId = tag.getStringAttribute("TRANSFER_ID", "");
		String folderName = tag.getStringAttribute("TAG_NAME", "");

		new AttachmentTags().deleteFolder(TagId);

		// callAuditTrail(folderId, transferId, folderName, "", "SEND", "deletefolder");

		processJsonO(new org.json.JSONObject());
	}

	public void cmd_deleteattachement() throws Exception {
		String attachmentID = getParamS("attachementId", "");
		try {
			Attachment obj = new Attachment(attachmentID);
			folderId = obj.getStringAttribute("FOLDER_ID", "");
			transferId = obj.getStringAttribute("TRANSFER_ID", "");
			String fileName = obj.getStringAttribute("ATTACH_NAME", "");
			obj.setAttribute("TAG", "99S");
			obj.save();
			// db = new DBUtil("CTS");
			// String sql = "UPDATE CTS_ATTACHMENT SET TAG='99S' WHERE DKEY =
			// "+attachmentID+"";
			// db.executeUpdate(sql);
			//// obj.deleteAttachedFiles();
			// obj.delete();

			// callAuditTrail(folderId, transferId, fileName, "", "SEND",
			// "DeleteAttachmentFile");
		} catch (Exception e) {
			e.printStackTrace();
		}
		processJsonO(new org.json.JSONObject());
	}

	public void cmd_multitransferswithstringdocumentids() throws Exception {
		String data = getParamS("data", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		org.json.JSONObject jsonData = new org.json.JSONObject(data);
		folderId = jsonData.getString("document");
		transferId = jsonData.getString("parentTransfer");
		String refNumber = new Folder(folderId).getStringAttribute("REFERENCE_NUMBER");

		jsonRet.put("MultiTransfersWithStringDocumentIdsResult", Transfer.createMultiTransfers(data));
		CTSMail.sendMailForTransfer(data);
		processJsonO(jsonRet);
		// callAuditTrail(folderId, transferId, refNumber, "", "SEND",
		// "transfercorrespondence");
	}

	public void cmd_validatemultitransferpossibility() throws Exception {
		processJsonO(new org.json.JSONObject().put("ValidateMultiTransferPossibilityResult", ""));
	}

	public void cmd_getalltags() throws Exception {
		processJsonO(new org.json.JSONObject().put("Tags", CTSAttributes.getTags()));
	}

	public void cmd_savecarboncopy() throws Exception {
		String ccIds = getParamS("EntityIds", "");
		String ccIsContact = getParamS("IsContact", "");
		comments = "Saved CC ID's: '" + ccIds + "'.";
		try {
			processString(CTSCarbonCopy.saveCarbonCopyControl(ccIds, ccIsContact));
		} catch (Exception e) {
			processString(e.getMessage());
			e.printStackTrace();
		}
	}

	public void cmd_gettypes() throws Exception {
		try {
			processJsonA(CTSValues.getAllAttachmentTypes());
		} catch (Exception e) {
			processJsonA(new org.json.JSONArray().put(e.getMessage()));
			e.printStackTrace();
		}
	}

	public void cmd_addotherattachment() throws Exception {
		token = getParamS("token", "");
		String quantity = getParamS("quantity", "");
		String description = getParamS("description", "");
		folderId = getParamS("docId", "");
		transferId = getParamS("transferId", "");
		String type = getParamS("type", "");
		try {
			new CTSNonArchivedAttachment().saveAttachmentType(folderId, transferId, description, type, quantity);

			// callAuditTrail(folderId, transferId, description, "", "SEND",
			// "addotherattachment");
			processJsonO(new org.json.JSONObject());
		} catch (Exception e) {
			processJsonA(new org.json.JSONArray().put(e.getMessage()));
			e.printStackTrace();
		}
	}

	public void cmd_editotherattachment() throws Exception {
		token = getParamS("token", "");
		String quantity = getParamS("quantity", "");
		String description = getParamS("description", "");
		folderId = getParamS("docId", "");
		transferId = getParamS("transferId", "");
		String type = getParamS("type", "");
		String id = getParamS("id", "");
		try {
			new CTSNonArchivedAttachment(id).saveAttachmentType(folderId, transferId, description, type, quantity);
			// callAuditTrail(folderId, transferId, description, "", "SEND",
			// "editotherattachment");
			processJsonO(new org.json.JSONObject());
		} catch (Exception e) {
			processJsonA(new org.json.JSONArray().put(e.getMessage()));
			e.printStackTrace();
		}
	}

	public void cmd_getotherattachments() throws Exception {
		folderId = getParamS("docId", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		org.json.JSONObject jsonAttObj = null;
		org.json.JSONArray jsonAttArray = null;
		try {
			jsonAttArray = new org.json.JSONArray();
			List<CTSNonArchivedAttachment> listAttachments = CTSNonArchivedAttachment
					.getAllAttachmentForAFolder(folderId);
			for (CTSNonArchivedAttachment attachment : listAttachments) {
				jsonAttObj = new org.json.JSONObject();
				jsonAttObj.put("CreatedBy", attachment.getAttCreatedBy());
				jsonAttObj.put("Description", attachment.getAttDesc());
				jsonAttObj.put("Id", attachment.getAttId());
				jsonAttObj.put("Quantity", attachment.getAttQuantity());
				jsonAttObj.put("Type", CTSUtilities
						.getJsonObjectData(new CTSValues(new CTSOtherAttachmentTypes(attachment.getAttType()))));
				jsonAttArray.put(jsonAttObj);
			}
			jsonRet.put("GetOtherAttachmentsResult", jsonAttArray);
			processJsonO(jsonRet);
		} catch (Exception e) {
			processJsonA(new org.json.JSONArray().put(e.getMessage()));
			e.printStackTrace();
		}
	}

	public void cmd_getotherattachment() throws Exception {
		String attachId = getParamS("id", "");
		org.json.JSONObject jsonAttObj = null;
		try {
			CTSNonArchivedAttachment attachment = new CTSNonArchivedAttachment(attachId);
			jsonAttObj = new org.json.JSONObject();
			jsonAttObj.put("CreatedBy", attachment.getAttCreatedBy());
			jsonAttObj.put("Description", attachment.getAttDesc());
			jsonAttObj.put("Id", attachment.getAttId());
			jsonAttObj.put("Quantity", attachment.getAttQuantity());
			jsonAttObj.put("Type", CTSUtilities
					.getJsonObjectData(new CTSValues(new CTSOtherAttachmentTypes(attachment.getAttType()))));

			processJsonO(new org.json.JSONObject().put("GetOtherAttachmentResult", jsonAttObj));
		} catch (Exception e) {
			processJsonA(new org.json.JSONArray().put(e.getMessage()));
			e.printStackTrace();
		}
	}

	public void cmd_deleteotherattachment() throws Exception {
		token = getParamS("token", "");
		String attachId = getParamS("id", "");
		try {
			String[] arrayAttachId = attachId.split(",", -1);
			for (int i = 0; i <= arrayAttachId.length; i++) {
				CTSNonArchivedAttachment attach = new CTSNonArchivedAttachment(arrayAttachId[i]);

				String folderId = attach.getStringAttribute("FOLDER_ID", "");
				String transferId = attach.getStringAttribute("TRANSFER_ID", "");
				String attachName = attach.getStringAttribute("ATT_DESCRIPTION", "");

				new CTSNonArchivedAttachment(arrayAttachId[i]).delete();

				// callAuditTrail(folderId, transferId, attachName, "", "SEND",
				// "deleteotherattachment");
				processJsonO(new org.json.JSONObject().put("DeleteOtherAttachmentResult", true));
			}
			comments = "Deleted Attachment ID's: " + arrayAttachId;
		} catch (Exception e) {
			processJsonO(new org.json.JSONObject().put("DeleteOtherAttachmentResult", e.getMessage()));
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
		// if (checkIfOperationExists(sCmdLower)) {
		String operationId = "";
		try {
			EnumCTSAuditOperations eao = EnumCTSAuditOperations.valueOf(sCmdLower);
			if (eao != null) {
				String operationName = eao.getOperation().toString();
				CTSAuditOperations auditOperationObj = (CTSAuditOperations) ctscService.getOperationsHmList()
						.get(operationName);

				operationId = auditOperationObj.getStringAttribute("DKEY", "0");
			}
		} catch (Exception e) {

		}
		String userCode = CurrentESSession.getUserCode();

		Calendar cal = Calendar.getInstance();
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:MM:ss a");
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
				sb.append(
						String.format("%02X%s", new Object[] { Byte.valueOf(mac[i]), i < mac.length - 1 ? "-" : "" }));
			}
		String macAddress = sb.toString();
		try {
			Record rec = new Record("CTS", "CTS_AUDIT");
			Hashtable ht = new Hashtable<>();
			ht.put("FOLDER_ID", documentId != null ? documentId : "");
			ht.put("TRANSFER_ID", transferId != null ? transferId : "");
			ht.put("USER_CODE", userCode);
			ht.put("DEPARTEMENT", CurrentCTSPreferences.getUserDepartement());
			ht.put("MACHINE_NAME", machineName);
			ht.put("ACTION_DATE", gregorianOperationTime);
			ht.put("ACTION_DATE_HIJRI", hijriOperationTime);
			ht.put("TOKEN", token);
			ht.put("MAC_ADDRESS", macAddress);
			ht.put("COMMENTS", comments);
			ht.put("ACTION", methodName);
			ht.put("FULLNAME", CurrentESSession.getAttributeString("ctsUserFullName", ""));
			rec.addRecord(ht, new UpdateLinksAndFT());
			rec.execute(new UpdateLinksAndFT());
			// Audit audit = new Audit(operationId, userCode, gregorianOperationTime,
			// ipAddress, documentId,
			// transferId, machineName, macAddress, token, comments, methodName,
			// hijriOperationTime);
			// CTSUtilities.auditTrail(audit);
		} catch (Exception e) {
			e.printStackTrace();
		}
		// }
	}

	public static boolean checkIfOperationExists(String str) {
		for (EnumCTSAuditOperations me : EnumCTSAuditOperations.values()) {
			if (me.name().equalsIgnoreCase(str))
				return true;
		}
		return false;
	}

	public void cmd_uploadformtrail() throws Exception {
		String documentId = getParamS("documentId", "");
		String transferId = getParamS("transferId", "");
		// if (!MOMRAUtils.isAllowed(documentId, transferId))
		// return;
		String fromWhere = getParamS("fromWhere", "");
		if ("uploadForm".equals(fromWhere)) {
			callAuditTrail(documentId, "", "", "", "SEND", "uploadformtrail");
		} else if ("multipleUploadForm".equals(fromWhere)) {
			callAuditTrail(documentId, "", "", "", "SEND", "multipleuploadformtrail");
		} else if ("searchLinkedMail".equals(fromWhere)) {
			callAuditTrail(documentId, "", "", "", "SEND", "searchlinkedmail");
		} else if ("followUpPostpone".equals(fromWhere)) {
			callAuditTrail(documentId, "", "", "", "SEND", "postponefollowupform");
		} else if ("reminderForm".equals(fromWhere)) {
			callAuditTrail(documentId, "", "", "", "SEND", "reminderform");
		} else if ("multipleTransfer".equals(fromWhere)) {
			callAuditTrail(documentId, transferId, "", "", "SEND", "loadmultipletransfers");
		} else if ("indexesDynamic".equals(fromWhere)) {
			callAuditTrail(documentId, transferId, "", "", "SEND", "loadsecondaryindexes");
		} else if ("documentMainPage".equals(fromWhere)) {
			callAuditTrail(documentId, transferId, "", "", "SEND", "loaddocumentmainpage");
		} else if ("userProfile".equals(fromWhere)) {
			callAuditTrail("", "", "", "", "SEND", "loadmyprofile");
		} else if ("saveToDraft".equals(fromWhere)) {
			callAuditTrail(documentId, transferId, "", "", "SEND", "savetodraft");
		} else if ("gdtFunctions".equals(fromWhere)) {
			String operation = getParamS("auditOperation", "");
			callAuditTrail("", "", "", "", "SEND", operation);
		}
	}

	public void cmd_getalldelegateddepartments() throws Exception {
		String userDelegatedId = getParamS("userDelegatedId", "");
		processJsonO(new org.json.JSONObject().put("Departments", CTSValues.getDepartmentsForUser(userDelegatedId)));
	}

	public void cmd_clearallnotifications() throws Exception {
		CTSPendingNotifications ctsPendingNotificationToDelete = new CTSPendingNotifications();
		ctsPendingNotificationToDelete.deleteWhere("TRANSFER_TO ='" + CurrentCTSPreferences.getCtsUserId() + "'");
		comments = "Deleted notifications transfered to user: " + CurrentCTSPreferences.getCtsUserId();
	}

	public void cmd_getdocumentinfofornotifications() throws Exception {
		folderId = getParamS("documentId", "");
		transferId = getParamS("transferId", "");

		org.json.JSONObject jsonRet = new org.json.JSONObject();

		Transfer transfer = new Transfer(transferId);

		FolderLock lock = new FolderLock();
		lock.setAttribute("TRANSFER_ID", transferId);
		lock.setAttribute("FOLDER_ID", folderId);
		String lockedBy = lock.getLockedByUserCode();

		jsonRet.put("transferStatus", transfer.getStringAttribute("TRANSFER_STATUS", ""));
		jsonRet.put("transferTo", transfer.getStringAttribute("TRANSFER_TO", ""));

		jsonRet.put("lockedBy", lockedBy);

		String transferPurpose = transfer.getStringAttribute("TRANSFER_PURPOSE", "");
		TransferPurpose purpose = new TransferPurpose(transferPurpose);

		jsonRet.put("purposeId", transferPurpose);
		jsonRet.put("isRead", transfer.getStringAttribute("IS_NEW", ""));
		jsonRet.put("transferType", transfer.getStringAttribute("TRANSFER_TYPE", ""));
		jsonRet.put("transferFrom", transfer.getStringAttribute("TRANSFER_FROM", ""));
		jsonRet.put("transferPurpose", purpose.getStringAttribute("PURPOSE_NAME", ""));

		processJsonO(jsonRet);
	}

	protected Element buildDefaultRootElement() {
		return new Element("CTSC");
	}

	protected String getFMRoot() {
		return "CTSDOM";
	}

	public void cmd_clearnotificationbyid() throws Exception {
		String notificationId = getParamS("notificationId", "");
		CTSPendingNotifications ctsPendingNotificationToDelete = new CTSPendingNotifications();

		ctsPendingNotificationToDelete.deleteWhere(
				"TRANSFER_TO ='" + CurrentCTSPreferences.getCtsUserId() + "' AND DKEY = " + notificationId);
		comments = " Deleted notification with ID '" + notificationId + "' for user '"
				+ CurrentCTSPreferences.getCtsUserId() + "'.";
	}

	public void cmd_ishijriselectedforuser() throws Exception {
		String userId = getParamS("userID", "");
		DBUtil db = new DBUtil();
		org.json.JSONArray jArray = new org.json.JSONArray();
		org.json.JSONObject jObj = new org.json.JSONObject();
		ResultSet res = null;
		try {
			String sql = "Select SHOWHIJRI From CSUSER Where DKEY = " + userId;
			res = db.execQuery(sql);
			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("showHijri", res.getString("SHOWHIJRI"));
				jArray.put(jObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		processJsonA(jArray);
	}

	public void cmd_softdeletebranchprocedure() throws Exception {

		JSONObject ret = new JSONObject();
		String dKeys = getParamS("dKeys", "");

		DBUtil dbUtil = null;

		try {

			dbUtil = new DBUtil("CTS");

			String query = "UPDATE BRANCH_PROCSDURE SET IS_DELETED = 1 WHERE DKEY IN ( " + dKeys + " )";
			dbUtil.executeUpdate(query);

			String query2 = "UPDATE CTS_BRANCH_ESCLATION SET IS_DELETED = 1 WHERE PROCEDURE_ID IN ( " + dKeys + " )";
			dbUtil.executeUpdate(query2);

			ret.put("STATUS", "OK");
			comments = "Barnch ID's: '" + dKeys + "'.";
		} catch (Exception e) {
			e.printStackTrace();
			ret.put("STATUS", "ERROR");
			ret.put("MESSAGE", e.getMessage());
		} finally {
			DBUtil.close(dbUtil);
		}
		processJsonO(ret);
	}

	public void cmd_softdeleteesclation() throws Exception {

		JSONObject ret = new JSONObject();
		String dKeys = getParamS("dKeys", "");

		DBUtil dbUtil = null;

		try {

			dbUtil = new DBUtil("CTS");
			String query = "UPDATE CTS_BRANCH_ESCLATION SET IS_DELETED = 1 WHERE DKEY IN ( " + dKeys + " )";
			dbUtil.executeUpdate(query);
			ret.put("STATUS", "OK");
			comments = "Deleted escalation ID's: '" + dKeys + "'.";
		} catch (Exception e) {
			e.printStackTrace();
			ret.put("STATUS", "ERROR");
			ret.put("MESSAGE", e.getMessage());
		} finally {
			DBUtil.close(dbUtil);
		}
		processJsonO(ret);
	}
	/*
	 * public void cmd_changeusersbystructure() throws Exception { String
	 * structureGctId = getParamS("structureGctId", ""); org.json.JSONArray jArray =
	 * new org.json.JSONArray(); org.json.JSONArray jObj =
	 * CoreDao.getUserNamesFromCSUserRoleView(structureGctId); jArray.put(jObj);
	 * processJsonA(jObj); }
	 * 
	 * public void cmd_getcorrespondencebystatusforbam() throws Exception { String
	 * token = getParamS("token", ""); String category = getParamS("Category", "");
	 * String fromDate = getParamS("fromDate", ""); String toDate =
	 * getParamS("toDate", ""); String Department = getParamS("Department", "");
	 * String User = getParamS("User", ""); processJsonA(new
	 * BAMDao().getCorrespPercentage(token, category, fromDate, toDate, Department,
	 * User)); }
	 * 
	 * public void cmd_getcorrespondencebymonthforbam() throws Exception { String
	 * token = getParamS("token", ""); String Department = getParamS("Department",
	 * ""); String User = getParamS("User", ""); String Year = getParamS("Year",
	 * ""); String category = getParamS("Category", ""); String fromDate =
	 * getParamS("fromDate", ""); String toDate = getParamS("toDate", "");
	 * 
	 * processJsonA(new BAMDao().getCorrespByMonth(token, Department, category,
	 * toDate, fromDate, User, Year)); }
	 * 
	 * public void cmd_getcorrespondencebyoverdueforbam() throws Exception { String
	 * token = getParamS("token", ""); String Department = getParamS("Department",
	 * ""); String User = getParamS("User", ""); String category =
	 * getParamS("Category", ""); String fromDate = getParamS("fromDate", "");
	 * String toDate = getParamS("toDate", ""); if (User.equals("")) { User = "0"; }
	 * if (Department.equals("")) { Department = "0"; } if (category.equals("")) {
	 * category = "0"; } processJsonA(new
	 * BAMDao().getCorrespByOverdueDocuments(token, Department, User, category,
	 * fromDate, toDate)); }
	 * 
	 * public void cmd_getcorrespondencebyoverduetransfersforbam() throws Exception
	 * { String token = getParamS("token", ""); String department =
	 * getParamS("Department", ""); String user = getParamS("User", ""); String
	 * category = getParamS("Category", ""); String fromDate = getParamS("fromDate",
	 * ""); String toDate = getParamS("toDate", ""); if (user.equals("")) { user =
	 * "0"; } if (department.equals("")) { department = "0"; } if
	 * (category.equals("")) { category = "0"; } processJsonA(new
	 * BAMDao().getCorrespByOverdueTransfers(token, department, user, category,
	 * fromDate, toDate)); }
	 */

	public static void main(String[] args) {

		File folder = new File("C:\\Users\\user\\Desktop\\attachments");
		for (final File fileEntry : folder.listFiles()) {
			String fileNameWithOutExt = FilenameUtils.removeExtension(fileEntry.getName());
			String year = fileNameWithOutExt.substring(0, 4);
			String number = fileNameWithOutExt.substring(4);
			number = number.replaceFirst("^0+(?!$)", "");

			String referenceNumber = year + "/" + number;

			DBUtil dbUtil = null;
			ResultSet rs = null;
			try {
				dbUtil = new DBUtil();
				String query = "select dkey from csfolder where reference_number = '" + referenceNumber + "'";
				rs = dbUtil.execQuery(query);
				if (rs.next()) {
					String folderId = rs.getString("dkey");

					ESDocParams esParams = new ESDocParams(fileEntry);
					Attachment attach = new Attachment();
					attach.addFile("admin", "2S", fileEntry.getName(), folderId, esParams, "A", Boolean.valueOf(false));
				} else {
					throw new Exception("Reference number " + referenceNumber + " is not found");
				}
			} catch (Exception ex) {
				ex.printStackTrace();
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(dbUtil);
			}
		}
	}

	public void cmd_getreplyes() throws Exception {

		ESList list = clsStaticData.getList("dPortal", "TransferReplyList");
		LinkedHashMap map = list.getItems();

		JSONArray jsonRet = new JSONArray();

		for (Object key : map.keySet()) {
			String label = clsStaticData.transKeyWord(list.get((String) key).getLabel().toString(),
					CurrentESSession.getAttributeString("language1", "AR"));

			JSONObject obj = new JSONObject();
			obj.put("Text", label);

			jsonRet.put(obj);
		}

		processJsonA(jsonRet);
	}

	public void cmd_acceptincomingyesser() throws Exception {

		token = getParamS("token", "");
		folderId = getParamS("documentId", "");
		String reactivateGridList = getParamS("reactivateGridList", "");

		YesserManager yesserManager = new YesserManager();
		yesserManager.acceptIncoming(folderId);
		// yesserManager.checkOutgoingStatus(folderId);

		JSONArray jsonRet = new JSONArray();
		System.out.println("==========================cmd_acceptIncomingYesser=================================");

		processJsonA(jsonRet);
	}

	public void cmd_rejectincomingyesser() throws Exception {

		token = getParamS("token", "");
		folderId = getParamS("documentId", "");
		String rejectedReason = getParamS("rejectedReason", "");

		YesserManager yesserManager = new YesserManager();
		yesserManager.rejectIncoming(folderId, rejectedReason);
		System.out.println("********************cmd_rejectincomingyesser********************");
		JSONArray jsonRet = new JSONArray();

		processJsonA(jsonRet);
	}

	public void cmd_editoutgoingyesser() throws Exception {

	}

	public void cmd_sendoutgoingyesser() throws Exception {
		token = getParamS("token", "");
		folderId = getParamS("documentId", "");
		String rejectedReason = getParamS("rejectedReason", "");
		System.out.println("folderId ===> " + folderId);
		YesserManager yesserManager = new YesserManager();
		yesserManager.sendOutgoing(folderId);
		System.out.println("********************cmd_sendoutgoingyesser********************");
		JSONArray jsonRet = new JSONArray();

		processJsonA(jsonRet);
	}

	public void cmd_loaddata() throws IOException {
		JSONObject jRet = new JSONObject();
		token = getParamS("token", "");
		transferId = getParamS("transferId", "");
		String nodeId = getParamS("nodeId", "");
		String nodeName = getParamS("nodeName", "");
		String delegationGctId = getParamS("delegationGctId", "");
		String dbName = "";
		String tableName = "";
		String folderView = "";
		String menuId = "";
		String documentCatgeory = "";
		String status = "";
		Template tmp = new Template();
		Map<String, String> mdata = new HashMap<>();
		try {
			String sql = "SELECT FOLDER_ID,TRANSFER_STATUS,TYPE FROM CTS_FOLDER_TRANSFER where TRANSFER_ID = '"
					+ transferId + "'";
			SqlTool.selectOneRecordToMap("CTS", sql, mdata);
			status = mdata.get("TRANSFER_STATUS");
			documentCatgeory = mdata.get("TYPE");
			if (CtsStaticData.getInstance().getCtsTreeMenusMapID().get(nodeId) != null) {
				dbName = CtsStaticData.getInstance().getCtsTreeMenusMapID().get(nodeId).getConfig()
						.get(CtsStaticData.CTS_MENU_CONFIG.MENU_DBNAME);
				tableName = CtsStaticData.getInstance().getCtsTreeMenusMapID().get(nodeId).getConfig()
						.get(CtsStaticData.CTS_MENU_CONFIG.MENU_TABLE_NAME);
				if (tableName.contains("$")) {
					tableName = tmp.fillParamsSession(tableName);
				}
				if (CtsStaticData.getInstance().getCtsTreeMenusMapID().get(nodeId).getConfig()
						.get(CtsStaticData.CTS_MENU_CONFIG.MENU_INBOX_TYPE).equalsIgnoreCase("detailed")) {
					folderView = CtsStaticData.getInstance().getCtsTreeMenusMapID().get(nodeId).getConfig()
							.get(CtsStaticData.CTS_MENU_CONFIG.MENU_FOLDER_VIEW);
					if (folderView.contains("$")) {
						folderView = tmp.fillParamsSession(folderView);
					}
					status = CtsStaticData.getInstance().getCtsTreeMenusMapID().get(nodeId).getConfig()
							.get(CtsStaticData.CTS_MENU_CONFIG.MENU_STATUS);
					documentCatgeory = CtsStaticData.getInstance().getCtsTreeMenusMapID().get(nodeId).getConfig()
							.get(CtsStaticData.CTS_MENU_CONFIG.MENU_CATEGORY);
				} else {
					LinkedHashMap<String, CtsMenu> treeMenus = null;
					CtsMenu menu = null;
					treeMenus = CtsStaticData.getInstance().getFilteredMenus(CurrentCTSPreferences.getCtsUserMenus(),
							CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_TREE);
					for (String i : treeMenus.keySet()) {
						menu = treeMenus.get(i);
						menuId = String.valueOf(menu.getMenu().getMenu().getMenuID());
						if (CtsStaticData.getInstance().getCtsTreeMenusMapID().get(menuId).getConfig()
								.get(CtsStaticData.CTS_MENU_CONFIG.MENU_CATEGORY) != null
								&& CtsStaticData.getInstance().getCtsTreeMenusMapID().get(menuId).getConfig()
										.get(CtsStaticData.CTS_MENU_CONFIG.MENU_STATUS) != null) {
							if (CtsStaticData.getInstance().getCtsTreeMenusMapID().get(menuId).getConfig()
									.get(CtsStaticData.CTS_MENU_CONFIG.MENU_CATEGORY).equalsIgnoreCase(documentCatgeory)
									&& CtsStaticData.getInstance().getCtsTreeMenusMapID().get(menuId).getConfig()
											.get(CtsStaticData.CTS_MENU_CONFIG.MENU_STATUS).equalsIgnoreCase(status)) {
								folderView = CtsStaticData.getInstance().getCtsTreeMenusMapID().get(menuId).getConfig()
										.get(CtsStaticData.CTS_MENU_CONFIG.MENU_FOLDER_VIEW);
								if (folderView.contains("$")) {
									folderView = tmp.fillParamsSession(folderView);
								}
								jRet.put("NodeId", menuId);
								break;
							}
						}
					}
				}
			} else {
				if (Strings.isNullOrEmpty(nodeId) && !Strings.isNullOrEmpty(nodeName)) {
					dbName = CtsStaticData.getInstance().getCtsMenusMapNAME().get(nodeName).getConfig()
							.get(CtsStaticData.CTS_MENU_CONFIG.MENU_DBNAME);
				} else {
					if (!Strings.isNullOrEmpty(nodeId)) {
						dbName = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig()
								.get(CtsStaticData.CTS_MENU_CONFIG.MENU_DBNAME);
					}
				}
				LinkedHashMap<String, CtsMenu> treeMenus = null;
				CtsMenu menu = null;
				treeMenus = CtsStaticData.getInstance().getFilteredMenus(CurrentCTSPreferences.getCtsUserMenus(),
						CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_TREE);
				for (String i : treeMenus.keySet()) {
					menu = treeMenus.get(i);
					menuId = String.valueOf(menu.getMenu().getMenu().getMenuID());
					if (CtsStaticData.getInstance().getCtsTreeMenusMapID().get(menuId).getConfig()
							.get(CtsStaticData.CTS_MENU_CONFIG.MENU_CATEGORY) != null
							&& CtsStaticData.getInstance().getCtsTreeMenusMapID().get(menuId).getConfig()
									.get(CtsStaticData.CTS_MENU_CONFIG.MENU_STATUS) != null) {
						if (CtsStaticData.getInstance().getCtsTreeMenusMapID().get(menuId).getConfig()
								.get(CtsStaticData.CTS_MENU_CONFIG.MENU_CATEGORY).equalsIgnoreCase(documentCatgeory)
								&& CtsStaticData.getInstance().getCtsTreeMenusMapID().get(menuId).getConfig()
										.get(CtsStaticData.CTS_MENU_CONFIG.MENU_STATUS).equalsIgnoreCase(status)) {
							folderView = CtsStaticData.getInstance().getCtsTreeMenusMapID().get(menuId).getConfig()
									.get(CtsStaticData.CTS_MENU_CONFIG.MENU_FOLDER_VIEW);
							if (folderView.contains("$")) {
								folderView = tmp.fillParamsSession(folderView);
							}
							if (Strings.isNullOrEmpty(nodeId) && !Strings.isNullOrEmpty(nodeName)) {
								menuId = String.valueOf(CtsStaticData.getInstance().getCtsMenusMapNAME().get(nodeName)
										.getMenu().getMenu().getMenuID());
							} else {
								menuId = nodeId;
							}
							jRet.put("NodeId", menuId);
							break;
						}
					}
				}
			}
			if ("Inbox".equals(status)) {
				Transfer transfer = new Transfer(transferId);
				transfer.updateOpenedBy(transferId, CurrentESSession.getUserCode(), delegationGctId);
			}
			folderId = mdata.get("FOLDER_ID");
			jRet.put("DocumentId", mdata.get("FOLDER_ID"));
			jRet.put("FolderView", folderView);
			jRet.put("Status", status);
			jRet.put("DocumentCatgeory", documentCatgeory);
		} catch (Exception e) {
			e.printStackTrace();
		}
		processJsonO(jRet);
	}

	private ObjectList<FolderTransfer> getFolderTransferList(String sUserCode, String rolename) throws Exception {
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class,
				FolderTransfer.Table.TableName);
		return fct
				.list("SELECT * FROM " + FolderTransfer.Table.TableName + " WHERE  " + FolderTransfer.Table.TRANSFER_TO
						+ " = '" + sUserCode + "'  and  " + FolderTransfer.Table.TRANSFER_TO_DEPT + " = '" + rolename
						+ "'  and  " + FolderTransfer.Table.TRANSFER_STATUS + " = 'Inbox' ");
	}

	/***
	 * 
	 * 
	 * 
	 */

	public void cmd_delegationlist() throws Exception {
		Preference pre = new Preference();
		String toDepartmentIds = pre.getDefaultDepartment(CurrentCTSPreferences.getCtsUser());

		org.json.JSONArray jarr = new org.json.JSONArray();

		List<UserDelegation> lst = new UserDelegation().getUserDelegated(CurrentCTSPreferences.getCtsUser());
		for (UserDelegation usr : lst) {
			String delegatedDepartment = usr.getStringAttribute("DELEGATED_DEPARTMENTS", "");
			if (toDepartmentIds.equals(delegatedDepartment)) {
				org.json.JSONObject delegationObj = new org.json.JSONObject();
				delegationObj.put("ToContact", CTSUtilities.getJsonObjectData(
						new CTSTransferEntity(new UserAPI(usr.getStringAttribute("DELEGATE_ID", "")), "")));
				delegationObj.put("FromContact", CTSUtilities.getJsonObjectData(
						new CTSTransferEntity(new UserAPI(usr.getStringAttribute("USER_ID", "")), "")));
				delegationObj.put("FromDate", CTSUtilities.convertDateFormat(usr.getStringAttribute("START_DATE", "")));
				delegationObj.put("ToDate", CTSUtilities.convertDateFormat(usr.getStringAttribute("END_DATE", "")));
				delegationObj.put("Id", usr.getStringAttribute("DKEY", ""));
				delegationObj.put("CanSign", Boolean.valueOf(usr.getStringAttribute("CANSIGN", "")));
				delegationObj.put("DraftEnabled", Boolean.valueOf(usr.getStringAttribute("DRAFT_ENABLED", "")));
				// delegationObj.put("FollowUpEnabled",
				// Boolean.valueOf(usr.getStringAttribute("FOLLOWUP_ENABLED", "")));
				delegationObj.put("CC_Enabled", Boolean.valueOf(usr.getStringAttribute("CC_ENABLED", "")));
				delegationObj.put("MyInbox_Enabled", Boolean.valueOf(usr.getStringAttribute("MYINBOX", "")));
				delegationObj.put("AllEnabled", Boolean.valueOf(usr.getStringAttribute("ALL_ENABLED", "")));
				delegationObj.put("InboxEnabled", Boolean.valueOf(usr.getStringAttribute("INBOX_ENABLED", "")));
				delegationObj.put("SentEnabled", Boolean.valueOf(usr.getStringAttribute("SENT_ENABLED", "")));
				delegationObj.put("Structure", usr.getStringAttribute("DELEGATED_DEPARTMENTS", ""));
				delegationObj.put("RequiredPrivacyStr", usr.getStringAttribute("REQUIRED_PRIVACY", ""));
				delegationObj.put("DelegationReason", usr.getStringAttribute("DELEGATION_REASON", ""));
				delegationObj.put("isAccepted", usr.getStringAttribute("IS_ACCEPTED", ""));
				delegationObj.put("RequiredPrivacy",
						CTSValues.getRequiredPrivacyNames(usr.getStringAttribute("REQUIRED_PRIVACY", "")));
				jarr.put(delegationObj);
			}
		}
		processJsonA(jarr);
	}

	public void cmd_admindelegationlist() throws Exception {
		Preference pre = new Preference();
		String toDepartmentIds = pre.getDefaultDepartment(CurrentCTSPreferences.getCtsUser());

		org.json.JSONArray jarr = new org.json.JSONArray();

		List<UserDelegation> lst = new UserDelegation().getAdminDelegations();
		for (UserDelegation usr : lst) {
			String delegatedDepartment = usr.getStringAttribute("DELEGATED_DEPARTMENTS", "");
			if (toDepartmentIds.equals(delegatedDepartment)) {
				org.json.JSONObject delegationObj = new org.json.JSONObject();
				delegationObj.put("ToContact", CTSUtilities.getJsonObjectData(
						new CTSTransferEntity(new UserAPI(usr.getStringAttribute("DELEGATE_ID", "")), "")));
				delegationObj.put("FromContact", CTSUtilities.getJsonObjectData(
						new CTSTransferEntity(new UserAPI(usr.getStringAttribute("USER_ID", "")), "")));
				delegationObj.put("FromDate", CTSUtilities.convertDateFormat(usr.getStringAttribute("START_DATE", "")));
				delegationObj.put("ToDate", CTSUtilities.convertDateFormat(usr.getStringAttribute("END_DATE", "")));
				delegationObj.put("Id", usr.getStringAttribute("DKEY", ""));
				delegationObj.put("CanSign", Boolean.valueOf(usr.getStringAttribute("CANSIGN", "")));
				delegationObj.put("DraftEnabled", Boolean.valueOf(usr.getStringAttribute("DRAFT_ENABLED", "")));
				// delegationObj.put("FollowUpEnabled",
				// Boolean.valueOf(usr.getStringAttribute("FOLLOWUP_ENABLED", "")));
				delegationObj.put("CC_Enabled", Boolean.valueOf(usr.getStringAttribute("CC_ENABLED", "")));
				delegationObj.put("MyInbox_Enabled", Boolean.valueOf(usr.getStringAttribute("MYINBOX", "")));
				delegationObj.put("AllEnabled", Boolean.valueOf(usr.getStringAttribute("ALL_ENABLED", "")));
				delegationObj.put("InboxEnabled", Boolean.valueOf(usr.getStringAttribute("INBOX_ENABLED", "")));
				delegationObj.put("SentEnabled", Boolean.valueOf(usr.getStringAttribute("SENT_ENABLED", "")));
				delegationObj.put("Structure", usr.getStringAttribute("DELEGATED_DEPARTMENTS", ""));
				delegationObj.put("RequiredPrivacyStr", usr.getStringAttribute("REQUIRED_PRIVACY", ""));
				delegationObj.put("RequiredPrivacy",
						CTSValues.getRequiredPrivacyNames(usr.getStringAttribute("REQUIRED_PRIVACY", "")));
				jarr.put(delegationObj);
			}
		}
		processJsonA(jarr);
	}

	public void cmd_departmentsdelegationlist() throws Exception {
		String delegateToId = getParamS("delegateToId", "");
		processJsonA(CTSValues.getDepartmentsForUser(delegateToId));
	}

	public void cmd_calldelegation() throws Exception {
		token = getParamS("token", "");

		String delegationId = getParamS("delegationId", "");
		String toContactGctId = getParamS("toContactGctId", "");
		String fromDate = getParamS("fromDate", "");
		String toDate = getParamS("toDate", "");
		String canSign = getParamS("canSign", "");
		String allEnabled = getParamS("allEnabled", "");
		String draftEnabled = getParamS("draftEnabled", "");
		String inboxEnabled = getParamS("inboxEnabled", "");
		String sentEnabled = getParamS("sentEnabled", "");
		String followUpEnabled = getParamS("followUpEnabled", "");
		String requiredPrivacy = getParamS("requiredPrivacy", "");

		String tokenCode = new UserAPI(Long.valueOf(token).longValue()).getUser().getUserCode();

		String userCode = new UserAPI(Long.valueOf(toContactGctId).longValue()).getUser().getUserCode();

		// focus here
		String CC_Enabled = getParamS("CC_Enabled", "");
		String MYINBOX = getParamS("MYINBOX", "");

		Preference pre = new Preference();
		String toDepartmentIds = pre.getDefaultDepartment(tokenCode);

		// callAuditTrail("", "", userCode, "", "SEND", "calldelegation");

		processJsonO(new UserDelegation().saveDelegation(toContactGctId, fromDate, toDate, canSign, draftEnabled,
				inboxEnabled, sentEnabled, requiredPrivacy, toDepartmentIds, false, CC_Enabled, MYINBOX));

		// processJsonO(new UserDelegation().saveDelegation(toContactGctId, fromDate,
		// toDate, canSign, draftEnabled,
		// inboxEnabled, sentEnabled, followUpEnabled, requiredPrivacy, toDepartmentIds,
		// false));

		ConcurrentHashMap<String, Vector<String>> activeUserIds = CTSNotificationService.getActiveUserIds();
		org.json.JSONArray sessionIdArr = new org.json.JSONArray();
		org.json.JSONObject delegationDataObj = new org.json.JSONObject();
		String delegationFromDate = CTSUtilities.convertDateFormatTime(fromDate);
		String delegationToDate = CTSUtilities.convertDateFormatTime(toDate);

		delegationDataObj.put("DelegateFrom", CurrentCTSPreferences.getCtsUserId());
		delegationDataObj.put("DelegateFromUserCode", CurrentCTSPreferences.getCtsUser());
		delegationDataObj.put("FromDate", delegationFromDate);
		delegationDataObj.put("ToDate", delegationToDate);
		delegationDataObj.put("DelegateTo", toContactGctId);

		comments = "Called delegation: " + delegationDataObj.toString();

		CTSNotificationService.prepareDelegationSessionIdList(delegationDataObj, activeUserIds, sessionIdArr);
	}

	public void cmd_editdelegation() throws Exception {
		String token = getParamS("token", "");

		String delegationId = getParamS("delegationId", "");
		String toContactGctId = getParamS("toContactGctId", "");
		String fromDate = getParamS("fromDate", "");
		String toDate = getParamS("toDate", "");
		String canSign = getParamS("canSign", "");
		String allEnabled = getParamS("allEnabled", "");
		String draftEnabled = getParamS("draftEnabled", "");
		String inboxEnabled = getParamS("inboxEnabled", "");
		String sentEnabled = getParamS("sentEnabled", "");
		// String followUpEnabled = getParamS("followUpEnabled", "");
		String requiredPrivacy = getParamS("requiredPrivacy", "");
		// MYINBOX AND CC_ENABLED
		// String CC_Enabled = getParamS("CC_Enabled", "");
		String CC_Enabled = getParamS("CC_ENABLED", "");
		// String MYINBOX = getParamS("MYINBOX", "");
		String MYINBOX = getParamS("myInboxEnabled", "");
		String tokenCode = new UserAPI(Long.valueOf(token).longValue()).getUser().getUserCode();

		String userCode = new UserAPI(Long.valueOf(toContactGctId).longValue()).getUser().getUserCode();

		Preference pre = new Preference();
		String toDepartmentIds = pre.getDefaultDepartment(tokenCode);

		callAuditTrail("", "", userCode, "", "SEND", "editdelegation");

		// processJsonO(new UserDelegation(delegationId).saveDelegation(toContactGctId,
		// fromDate, toDate, canSign,
		// draftEnabled, inboxEnabled, sentEnabled, followUpEnabled, requiredPrivacy,
		// toDepartmentIds, true));
		//
		// processJsonO(new UserDelegation(delegationId).saveDelegation(toContactGctId,
		// fromDate, toDate, canSign,
		// draftEnabled, inboxEnabled, sentEnabled, requiredPrivacy, toDepartmentIds,
		// true));
		/*
		 * (String toContactGctId, String fromDate, String toDate, String canSign,
		 * String draftEnabled, String inboxEnabled, String sentEnabled, String
		 * CC_Enabled, String requiredPrivacy, String toDepartmentIds, boolean isEdit,
		 * String canSearch,String myInbox)
		 */
		processJsonO(new UserDelegation(delegationId).saveDelegation(toContactGctId, fromDate, toDate, canSign,
				draftEnabled, inboxEnabled, sentEnabled, CC_Enabled, requiredPrivacy, toDepartmentIds, true, MYINBOX));

	}

	public void cmd_stopdelegation() throws Exception {
		String delegationId = getParamS("delegationId", "");
		String delegateTo = getParamS("delegateTo", "");
		new UserDelegation(delegationId).delete();
		processJsonO(new org.json.JSONObject());
		callAuditTrail("", "", delegateTo, "", "SEND", "stopdelegate");
	}

	public void cmd_userdelegationlist() throws Exception {
		Preference pre = new Preference();
		String toDepartmentIds = pre.getDefaultDepartment(CurrentCTSPreferences.getCtsUser());

		org.json.JSONArray jarr = new org.json.JSONArray();

		List<UserDelegation> lst = new UserDelegation().getDelegations(CurrentCTSPreferences.getCtsUser());
		for (UserDelegation usr : lst) {
			String delegatedDepartment = usr.getStringAttribute("DELEGATED_DEPARTMENTS", "");
			if (toDepartmentIds.equals(delegatedDepartment)) {
				org.json.JSONObject delegationObj = new org.json.JSONObject();
				delegationObj.put("ToContact", CTSUtilities.getJsonObjectData(
						new CTSTransferEntity(new UserAPI(usr.getStringAttribute("DELEGATE_ID", "")), "")));
				delegationObj.put("FromContact", CTSUtilities.getJsonObjectData(
						new CTSTransferEntity(new UserAPI(usr.getStringAttribute("USER_ID", "")), "")));
				delegationObj.put("FromDate", CTSUtilities.convertDateFormat(usr.getStringAttribute("START_DATE", "")));
				delegationObj.put("ToDate", CTSUtilities.convertDateFormat(usr.getStringAttribute("END_DATE", "")));
				delegationObj.put("Id", usr.getStringAttribute("DKEY", ""));
				delegationObj.put("CanSign", Boolean.valueOf(usr.getStringAttribute("CANSIGN", "")));
				delegationObj.put("DraftEnabled", Boolean.valueOf(usr.getStringAttribute("DRAFT_ENABLED", "")));
				// delegationObj.put("FollowUpEnabled",
				// Boolean.valueOf(usr.getStringAttribute("FOLLOWUP_ENABLED", "")));
				delegationObj.put("CC_Enabled", Boolean.valueOf(usr.getStringAttribute("CC_ENABLED", "")));
				delegationObj.put("MyInbox_Enabled", Boolean.valueOf(usr.getStringAttribute("MYINBOX", "")));
				delegationObj.put("AllEnabled", Boolean.valueOf(usr.getStringAttribute("All_ENABLED", "")));
				delegationObj.put("InboxEnabled", Boolean.valueOf(usr.getStringAttribute("INBOX_ENABLED", "")));
				delegationObj.put("SentEnabled", Boolean.valueOf(usr.getStringAttribute("SENT_ENABLED", "")));
				delegationObj.put("Structure", usr.getStringAttribute("DELEGATED_DEPARTMENTS", ""));
				delegationObj.put("RequiredPrivacyStr", usr.getStringAttribute("REQUIRED_PRIVACY", ""));
				delegationObj.put("RequiredPrivacy",
						CTSValues.getRequiredPrivacyNames(usr.getStringAttribute("REQUIRED_PRIVACY", "")));
				jarr.put(delegationObj);
			}
		}
		processJsonA(jarr);
	}

	public void cmd_getsecrecies() throws Exception {
		// processJsonA(CTSValues.getAllSecrecies());
	}

	public void cmd_showreportparam() throws Exception {
		String dkey = getParamS("Dkey", "");
		String code = getParamS("code", "");
		String language = getParamS("language", "");
		String output = getParamS("output", "Pdf");
		boolean signatureInfo = getParamB("SignatureInfo", false);
		boolean addUserInfo = getParamB("UserInfo", false);
		boolean imagePath = getParamB("ImagePath", false);
		if (language.equalsIgnoreCase("true")) {
			code = code + "_" + CurrentESSession.getPreferedUserLanguage();
		}

		AReportObject rep = null;
		ReportsAPI reportAPI = null;
		if ((dkey != null) && (!dkey.equalsIgnoreCase(""))) {
			reportAPI = new ReportsAPI(Convert.objectToInt(dkey).intValue());
		} else if (!code.equalsIgnoreCase("")) {
			reportAPI = new ReportsAPI(code);
		}
		rep = reportAPI.GetInstance();
		ReportsService rptService = (ReportsService) clsStaticData.getService("rpt");
		String paramNames = getParamS("paramNames", "");
		String paramValues = getParamS("paramValues", "");
		String[] paramValuesArray = paramValues.split("~~", -1);
		String generatedParamValues = "";
		if (paramValues.length() > 0) {
			for (int i = 0; i < paramValuesArray.length; i++) {
				String value = paramValuesArray[i];
				if (value.startsWith("SE_")) {
					String key = value.replace("SE_", "");
					if (CurrentESSession.getAttribute(key) != null) {
						value = CurrentESSession.getAttribute(key).toString();
					} else {
						switch (key) {
						default:
							value = " ";
						}
					}
				} else {
					if (value.startsWith("privacy(")) {
						value = value.replace("privacy(", "").replace(")", "");
						if (value.equals("0")) {
							value = "PRIVACY > 0";
						} else {
							// value = value.replaceAll(",", "','");
							// value = "'" + value + "'";
							value = "PRIVACY IN (" + value + ")";
						}
					}
				}
				generatedParamValues += value + "~~";
			}
			paramNames += ",link,deptName";
			generatedParamValues += clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC,
					"RootDirectoryPath", "") + "~~" + CurrentESSession.getAttributeString("ctsDepartment_ar", "");
		} else {
			paramNames = "link,deptName";
			generatedParamValues = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC,
					"RootDirectoryPath", "") + "~~" + CurrentESSession.getAttributeString("ctsDepartment_ar", "");
		}
		this.params.setParam("paramNames", paramNames);
		this.params.setParam("paramValues", generatedParamValues);
		if (signatureInfo) {
			String strSignInfo = rptService.getParamValue("SignatureInfo", "");
			String strSignName = rptService.getParamValue("SignatureName", "");
			paramNames = getParamS("paramNames", "");
			paramValues = getParamS("paramValues", "");
			if ((paramNames != null) && (paramNames.length() > 0)) {
				paramNames = paramNames + ",Default_SignatureInfo,Default_SignatureName";
				paramValues = paramValues + "~~" + strSignInfo + "~~" + strSignName;
			} else {
				paramNames = "Default_SignatureInfo,Default_SignatureName";
				paramValues = strSignInfo + "~~" + strSignName;
			}
			this.params.setParam("paramNames", paramNames);
			this.params.setParam("paramValues", paramValues);
		}
		if (addUserInfo) {
			String strUserCode = CurrentESSession.getUserCode();
			UserAPI user = new UserAPI(strUserCode);
			String strUserName = user.getUser().getUserFirstName();
			paramNames = getParamS("paramNames", "");
			paramValues = getParamS("paramValues", "");
			if ((paramNames != null) && (paramNames.length() > 0)) {
				paramNames = paramNames + ",Default_UserCode,Default_UserName";
				paramValues = paramValues + "~~" + strUserCode + "~~" + strUserName;
			} else {
				paramNames = "Default_UserCode,Default_UserName";
				paramValues = strUserCode + "~~" + strUserName;
			}
			this.params.setParam("paramNames", paramNames);
			this.params.setParam("paramValues", paramValues);
		}
		if (imagePath) {
			String image = "images/login/CTSLoginLogoEN.png";
			CoreService coreService = (CoreService) clsStaticData.getService("core");
			String mainPath = coreService.getParamValue("core-contexturl", "");
			if (CurrentESSession.getPreferedUserLanguage().equals("AR")) {
				image = "images/login/CTSLoginLogoAR.png";
			}
			String fullPath = mainPath + "/" + image;
			paramNames = getParamS("paramNames", "");
			paramValues = getParamS("paramValues", "");
			if ((paramNames != null) && (paramNames.length() > 0)) {
				paramNames = paramNames + ",Default_imagePath";
				paramValues = paramValues + "~~" + fullPath;
			} else {
				paramNames = "Default_imagePath";
				paramValues = fullPath;
			}
			this.params.setParam("paramNames", paramNames);
			this.params.setParam("paramValues", paramValues);
		}
		File exportFile = null;
		if ((output != null) && (output.length() > 0)) {
			Hashtable<String, Object> htParams = ((HashtableParams) this.params.getVector().firstElement())
					.toHashTable();
			if (output.equalsIgnoreCase(AReportObject.ExportTypes.PDF.name())) {
				// this.params.getRespObj().setContentType("application/pdf");
				exportFile = rep.ExportToPdf(htParams);
			} else if (output.equalsIgnoreCase(AReportObject.ExportTypes.HTML.name())) {
				exportFile = rep.ExportToHtml(htParams, this.params.getReqObj(), this.params.getRespObj(), output);
			} else if (output.equalsIgnoreCase(AReportObject.ExportTypes.XLS.name())) {
				this.params.getRespObj().setContentType("application/vnd.ms-excel");
				exportFile = rep.ExportToXls(htParams, this.params.getRespObj().getOutputStream());
			} else if (output.equalsIgnoreCase(AReportObject.ExportTypes.DOC.name())) {
				this.params.getRespObj().setContentType("application/msword");
				exportFile = rep.ExportToDoc(htParams, this.params.getRespObj().getOutputStream());
			}
		}

		//
		// if ((output != null) && (output.length() > 0)) {
		// Hashtable<String, Object> htParams = ((HashtableParams)
		// this.params.getVector().firstElement())
		// .toHashTable();
		//
		// if (output.equalsIgnoreCase(AReportObject.ExportTypes.PDF.name())) {
		// this.params.getRespObj().setContentType("application/pdf");
		// exportFile = rep.ExportToPdf(htParams);
		// } else if (output.equalsIgnoreCase(AReportObject.ExportTypes.HTML.name())) {
		// exportFile = rep.ExportToHtml(htParams, this.params.getReqObj(),
		// this.params.getRespObj(), output);
		// } else if (output.equalsIgnoreCase(AReportObject.ExportTypes.XLS.name())) {
		// this.params.getRespObj().setContentType("application/vnd.ms-excel");
		// exportFile = rep.ExportToXls(htParams,
		// this.params.getRespObj().getOutputStream());
		// } else if (output.equalsIgnoreCase(AReportObject.ExportTypes.DOC.name())) {
		// this.params.getRespObj().setContentType("application/msword");
		// exportFile = rep.ExportToDoc(htParams,
		// this.params.getRespObj().getOutputStream());
		// }
		// }

		String name = exportFile.getName();

		// Extract the file name with extension
		// String fileNameWithExt = exportFile.get;
		// ESDMS

		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String hostName = ctscService.getParam("HostName").getValue();

		String pdfUrl = hostName + "tmp/" + name;

		String tabTitle = clsStaticData.transKeyWord("ESDMS", CurrentESSession.getPreferedUserLanguage().toUpperCase()); // Tab
																															// name
																															// you
																															// want
																															// to
																															// display

		// Set the response content type to HTML
		this.params.getRespObj().setContentType("text/html");

		// Write an HTML wrapper that includes the PDF in an <iframe> or <embed>
		this.params.getRespObj().getWriter().println("<!DOCTYPE html>");
		this.params.getRespObj().getWriter().println("<html>");
		this.params.getRespObj().getWriter().println("<head>");
		this.params.getRespObj().getWriter().println("<title>" + tabTitle + "</title>");
		this.params.getRespObj().getWriter().println("<style>");
		this.params.getRespObj().getWriter()
				.println("  html, body { margin: 0; padding: 0; height: 100%; overflow: hidden; }");
		this.params.getRespObj().getWriter().println("  iframe { width: 100%; height: 100%; border: none; }");
		this.params.getRespObj().getWriter().println("</style>");
		this.params.getRespObj().getWriter().println("</head>");
		this.params.getRespObj().getWriter().println("<body>");
		this.params.getRespObj().getWriter().println("  <iframe src='" + pdfUrl + "'></iframe>");
		this.params.getRespObj().getWriter().println("</body>");
		this.params.getRespObj().getWriter().println("</html>");
	}

	public void cmd_updateuserdata() throws Exception {
		// /CTSC?C=updateuserdata&userFrom=cts1&userTo=cts&t=1
		JSONObject data = new org.json.JSONObject();
		String userFrom = getParamS("userFrom", "");
		String userTo = getParamS("userTo", "");

		int fromUserExist = SqlTool.selectOneInteger("dPortal",
				"select count(1) from csuser where usercode = '" + userFrom + "'");

		if (fromUserExist == 0) {
			data.put("Exception", "From User does not exist");
			processJsonO(data);
		}

		if (fromUserExist > 0) {
			SqlTool.execute("CTS",
					"update csfolder set CREATED_BY = '" + userTo + "' where CREATED_BY = '" + userFrom + "'");
			SqlTool.execute("CTS",
					"update csfolder set MODIFIED_BY = '" + userTo + "' where MODIFIED_BY = '" + userFrom + "'");
			SqlTool.execute("CTS",
					"update csfolder set REGISTERED_BY = '" + userTo + "' where REGISTERED_BY = '" + userFrom + "'");

			SqlTool.execute("CTS", "update cts_transfer set TRANSFER_FROM = '" + userTo + "' where TRANSFER_FROM = '"
					+ userFrom + "'");
			SqlTool.execute("CTS",
					"update cts_transfer set transfer_to = '" + userTo + "' where transfer_to = '" + userFrom + "'");
			SqlTool.execute("CTS",
					"update cts_transfer set transfer_by = '" + userTo + "' where transfer_by = '" + userFrom + "'");
			SqlTool.execute("CTS",
					"update cts_transfer set ACCEPTED_BY = '" + userTo + "' where ACCEPTED_BY = '" + userFrom + "'");

			SqlTool.execute("CTS",
					"update CTS_ATTACHMENT set PERSON = '" + userTo + "' where PERSON = '" + userFrom + "'");
			SqlTool.execute("CTS",
					"update CTS_ATTACHMENT set DELETED_BY = '" + userTo + "' where DELETED_BY = '" + userFrom + "'");

			SqlTool.execute("dPortal",
					"update CSUSER set USERCODE = '" + userTo + "' where USERCODE = '" + userFrom + "'");

			data.put("Message", "Updates done");
			processJsonO(data);
		}
	}

	public void cmd_systemupdateslist() throws Exception {
		DBUtil dbUtil = null;
		ResultSet rs = null;
		org.json.JSONArray jarr = new org.json.JSONArray();

		try {
			String userId = CurrentESSession.getAttributeString("ctsUserId", "");
			String sql = "";
			dbUtil = new DBUtil("CTS");

			sql = "select * from CTS_SYSTEM_UPDATES  order by dkey desc";

			rs = dbUtil.execQuery(sql);
			while (rs.next()) {
				org.json.JSONObject object = new org.json.JSONObject();
				object.put("Id", rs.getString("DKEY"));
				object.put("updateName", rs.getString("UPDATE_NAME"));
				object.put("updateDetails", rs.getString("UPDATE_DETAILS"));
				object.put("updateDate", rs.getString("UPDATE_DATE"));
				jarr.put(object);
			}
			processJsonA(jarr);
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
	}

	public void cmd_addsystemupdate() throws Exception {
		String result = "fail";

		String updateName = getParamS("updateName", "");
		String updateDetails = getParamS("updateDetails", "");

		Calendar cal = Calendar.getInstance();
		java.util.Date date = cal.getTime();
		DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		String updateDate = dateFormat.format(date);
		SqlTool.execute("CTS", "delete CTS_SYSTEM_UPDATES_USERS_READ ");
		Record rec = new Record("CTS", "CTS_SYSTEM_UPDATES");
		Hashtable ht = new Hashtable<>();
		ht.put("UPDATE_NAME", updateName);
		ht.put("UPDATE_DETAILS", updateDetails);
		ht.put("UPDATE_DATE", updateDate);
		rec.addRecord(ht, new UpdateLinksAndFT());
		rec.execute(new UpdateLinksAndFT());
		result = "success";

		processString(result);
	}

	public void cmd_editsystemupdate() throws Exception {
		String result = "fail";

		String updateId = getParamS("updateId", "");
		String updateName = getParamS("updateName", "");
		String updateDetails = getParamS("updateDetails", "");
		DBUtil dbUtil = null;
		PreparedStatement preparedStatement = null;
		boolean success = false;
		try {
			dbUtil = new DBUtil("CTS");
			String query = "UPDATE CTS_SYSTEM_UPDATES SET UPDATE_NAME=?, UPDATE_DETAILS=? WHERE DKEY=?";
			preparedStatement = dbUtil.getConnection().prepareStatement(query);
			preparedStatement.setString(1, updateName);
			preparedStatement.setString(2, updateDetails);
			preparedStatement.setString(3, updateId);
			preparedStatement.executeUpdate();
			result = "success";
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			preparedStatement.close();
			DBUtil.close(dbUtil);
		}
		processString(result);
	}

	public void cmd_deletesystemupdate() throws Exception {
		String updateId = getParamS("updateId", "");
		SqlTool.execute("CTS", "delete from cts_system_updates where dkey = " + updateId);
		processJsonO(new org.json.JSONObject());
	}

	public void cmd_showbarcodewithimage() throws Exception {
		String dkey = getParamS("Dkey", "");
		String code = getParamS("code", "");
		String output = getParamS("output", "Pdf");
		boolean signatureInfo = getParamB("SignatureInfo", false);
		boolean addUserInfo = getParamB("UserInfo", false);
		boolean imagePath = getParamB("ImagePath", false);
		boolean showDeptDesc = getParamB("showDeptDesc", false);

		AReportObject rep = null;
		ReportsAPI reportAPI = null;
		if ((dkey != null) && (!dkey.equalsIgnoreCase(""))) {
			reportAPI = new ReportsAPI(Convert.objectToInt(dkey).intValue());
		} else if (!code.equalsIgnoreCase("")) {
			reportAPI = new ReportsAPI(code);
		}

		rep = reportAPI.GetInstance();
		ReportsService rptService = (ReportsService) clsStaticData.getService("rpt");

		// Handle Signature Info
		if (signatureInfo) {
			String strSignInfo = rptService.getParamValue("SignatureInfo", "");
			String strSignName = rptService.getParamValue("SignatureName", "");
			String paramNames = getParamS("paramNames", "");
			String paramValues = getParamS("paramValues", "");
			if ((paramNames != null) && (paramNames.length() > 0)) {
				paramNames = paramNames + ",Default_SignatureInfo,Default_SignatureName";
				paramValues = paramValues + "~~" + strSignInfo + "~~" + strSignName;
			} else {
				paramNames = "Default_SignatureInfo,Default_SignatureName";
				paramValues = strSignInfo + "~~" + strSignName;
			}
			this.params.setParam("paramNames", paramNames);
			this.params.setParam("paramValues", paramValues);
		}

		// Handle User Info
		if (addUserInfo) {
			String strUserCode = CurrentESSession.getUserCode();
			UserAPI user = new UserAPI(strUserCode);
			String strUserName = user.getUser().getUserFirstName();
			String paramNames = getParamS("paramNames", "");
			String paramValues = getParamS("paramValues", "");
			if ((paramNames != null) && (paramNames.length() > 0)) {
				paramNames = paramNames + ",Default_UserCode,Default_UserName";
				paramValues = paramValues + "~~" + strUserCode + "~~" + strUserName;
			} else {
				paramNames = "Default_UserCode,Default_UserName";
				paramValues = strUserCode + "~~" + strUserName;
			}
			this.params.setParam("paramNames", paramNames);
			this.params.setParam("paramValues", paramValues);
		}

		// Handle Image Path
		if (imagePath) {
			String image = "images/login/CTSLoginLogoEN.png";
			String mainPath = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath",
					"");
			if (CurrentESSession.getPreferedUserLanguage().equals("AR")) {
				image = "images/login/CTSLoginLogoAR.png";
			}
			String fullPath = mainPath.replace("\\", "/") + image;
			fullPath = fullPath.replace("/", "//");
			String paramNames = getParamS("paramNames", "");
			String paramValues = getParamS("paramValues", "");
			if ((paramNames != null) && (paramNames.length() > 0)) {
				paramNames = paramNames + ",Default_imagePath";
				paramValues = paramValues + "~~" + fullPath;
			} else {
				paramNames = "Default_imagePath";
				paramValues = fullPath;
			}
			this.params.setParam("paramNames", paramNames);
			this.params.setParam("paramValues", paramValues);
		}

		// Handle Link and Department Name Parameters
		String paramNames = getParamS("paramNames", "");
		String paramValues = getParamS("paramValues", "");
		if (paramValues.length() > 0) {
			paramNames += ",link,deptName";
			paramValues += "~~"
					+ clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "") + "~~"
					+ CurrentESSession.getAttributeString("ctsDepartment_ar", "");
		} else {
			paramNames = "link,deptName";
			paramValues = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "")
					+ "~~" + CurrentESSession.getAttributeString("ctsDepartment_ar", "");
		}
		this.params.setParam("paramNames", paramNames);
		this.params.setParam("paramValues", paramValues);

		// Handle Department Description
		if (showDeptDesc) {
			JSONObject generalDeptObj = CurrentCTSPreferences.getGeneralDeptOfCurrentDept();
			if (generalDeptObj != null) {
				paramNames += ",GENERAL_DEPT";
				paramValues += "~~" + generalDeptObj.getString("description");
			}
			String currentDept = CurrentESSession.getAttributeString(CurrentCTSPreferences.P_CTSDEPARTMENT_AR, "");
			paramNames += ",CURRENT_DEPT";
			paramValues += "~~" + currentDept;
			this.params.setParam("paramNames", paramNames);
			this.params.setParam("paramValues", paramValues);
		}

		// Export Report
		File exportFile = null;
		if ((output != null) && (output.length() > 0)) {
			Hashtable<String, Object> htParams = ((HashtableParams) this.params.getVector().firstElement())
					.toHashTable();
			if (output.equalsIgnoreCase(AReportObject.ExportTypes.PDF.name())) {
				// this.params.getRespObj().setContentType("application/pdf");
				exportFile = rep.ExportToPdf(htParams);
			} else if (output.equalsIgnoreCase(AReportObject.ExportTypes.HTML.name())) {
				exportFile = rep.ExportToHtml(htParams, this.params.getReqObj(), this.params.getRespObj(), output);
			} else if (output.equalsIgnoreCase(AReportObject.ExportTypes.XLS.name())) {
				this.params.getRespObj().setContentType("application/vnd.ms-excel");
				exportFile = rep.ExportToXls(htParams, this.params.getRespObj().getOutputStream());
			} else if (output.equalsIgnoreCase(AReportObject.ExportTypes.DOC.name())) {
				this.params.getRespObj().setContentType("application/msword");
				exportFile = rep.ExportToDoc(htParams, this.params.getRespObj().getOutputStream());
			}
		}

		//
		// if ((output != null) && (output.length() > 0)) {
		// Hashtable<String, Object> htParams = ((HashtableParams)
		// this.params.getVector().firstElement())
		// .toHashTable();
		//
		// if (output.equalsIgnoreCase(AReportObject.ExportTypes.PDF.name())) {
		// this.params.getRespObj().setContentType("application/pdf");
		// exportFile = rep.ExportToPdf(htParams);
		// } else if (output.equalsIgnoreCase(AReportObject.ExportTypes.HTML.name())) {
		// exportFile = rep.ExportToHtml(htParams, this.params.getReqObj(),
		// this.params.getRespObj(), output);
		// } else if (output.equalsIgnoreCase(AReportObject.ExportTypes.XLS.name())) {
		// this.params.getRespObj().setContentType("application/vnd.ms-excel");
		// exportFile = rep.ExportToXls(htParams,
		// this.params.getRespObj().getOutputStream());
		// } else if (output.equalsIgnoreCase(AReportObject.ExportTypes.DOC.name())) {
		// this.params.getRespObj().setContentType("application/msword");
		// exportFile = rep.ExportToDoc(htParams,
		// this.params.getRespObj().getOutputStream());
		// }
		// }

		String name = exportFile.getName();

		// Extract the file name with extension
		// String fileNameWithExt = exportFile.get;
		// ESDMS

		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String hostName = ctscService.getParam("HostName").getValue();

		String pdfUrl = hostName + "tmp/" + name; // Adjust to your file's location
		String tabTitle = clsStaticData.transKeyWord("ESDMS", CurrentESSession.getPreferedUserLanguage().toUpperCase()); // Tab
																															// name
																															// you
																															// want
																															// to
																															// display

		// Set the response content type to HTML
		this.params.getRespObj().setContentType("text/html");

		// Write an HTML wrapper that includes the PDF in an <iframe> or <embed>
		this.params.getRespObj().getWriter().println("<!DOCTYPE html>");
		this.params.getRespObj().getWriter().println("<html>");
		this.params.getRespObj().getWriter().println("<head>");
		this.params.getRespObj().getWriter().println("<title>" + tabTitle + "</title>");
		this.params.getRespObj().getWriter().println("<style>");
		this.params.getRespObj().getWriter()
				.println("  html, body { margin: 0; padding: 0; height: 100%; overflow: hidden; }");
		this.params.getRespObj().getWriter().println("  iframe { width: 100%; height: 100%; border: none; }");
		this.params.getRespObj().getWriter().println("</style>");
		this.params.getRespObj().getWriter().println("</head>");
		this.params.getRespObj().getWriter().println("<body>");
		this.params.getRespObj().getWriter().println("  <iframe src='" + pdfUrl + "'></iframe>");
		this.params.getRespObj().getWriter().println("</body>");
		this.params.getRespObj().getWriter().println("</html>");
	}

}
