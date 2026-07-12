package es.cls.data.ctsc;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
// mfd - change hashmap import statements
//import com.google.gwt.dev.util.collect.HashMap;
import java.util.HashMap;
import java.util.List;

import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.DBNames;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.CTSExternalOrganization;
import es.cls.ctsc.objects.CTSExternalUser;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.data.CommonData;
import es.cls.data.core.CoreDao;
import es.cls.services.CTSCService;
/**
 * 
 * @author Bayan El Ameen
 * 
 * The purpose of this class is to handle the db calls of the CTS
 *
 */
public class CTSCDao {
	
	/**
	 * @author Bayan El Ameen
	 * 
	 * @param userCode
	 * @return
	 */
	public static List<CtsPreferencesObject> getCtsPreferncesByUserCode(String userCode) {
		List<CtsPreferencesObject> preferencesList = new ArrayList<CtsPreferencesObject>();
		String query = "SELECT DKEY, USER_NAME, DEFAULT_DEPARTMENT, STYLE_SHEET, DEFAULT_INBOX, STYLESHEET "
				+ "FROM CTS_PREFERENCES WHERE USER_NAME = ? ";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			CTSCService ctscService = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
			dbUtil = new DBUtil(ctscService.getDBName());
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setString(1, userCode);
			rs = ps.executeQuery();
			while (rs.next()) {
				CtsPreferencesObject preferences = getCtsPreferencesFromResultSet(rs);
				preferencesList.add(preferences);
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
		return preferencesList;
	}
	
	/**
	 * @author Bayan El Ameen
	 * 
	 * @param rs
	 * @return
	 * @throws SQLException
	 */
	public static CtsPreferencesObject getCtsPreferencesFromResultSet(ResultSet rs) throws SQLException{
		CtsPreferencesObject preferences = new CtsPreferencesObject();
		preferences.setDkey(CommonData.getResultSetStringParam("DKEY", rs));
		preferences.setUserName(CommonData.getResultSetStringParam("USER_NAME", rs));
		preferences.setDefaultDepartment(CommonData.getResultSetStringParam("DEFAULT_DEPARTMENT", rs));
		preferences.setStyle_sheet(CommonData.getResultSetStringParam("STYLE_SHEET", rs));
		preferences.setDefaultInbox(CommonData.getResultSetStringParam("DEFAULT_INBOX", rs));
		preferences.setStylesheet(CommonData.getResultSetStringParam("STYLESHEET", rs));
		return preferences;
	}
	/**
	 * @author Bayan El Ameen
	 * 
	 * 
	 * @param status: Created | Closed | Inbox - Case is ignored here
	 * @return
	 */
	public static List<CTSTransferObject> getCtsTransfersByStatus(String status) {
		status = status.toLowerCase();
		List<CTSTransferObject> transfers = new ArrayList<CTSTransferObject>();
		String query = "SELECT DKEY, FOLDER_ID, TRANSFER_FROM, TRANSFER_TO, TRANSFER_DATE, TRANSFER_NOTE, TRANSFER_PRIORITY, TRANSFER_TYPE, TRANSFER_BY, "
				+ "DELEGATE_FOR, TRANSFER_FROM_DEPT, TRANSFER_TO_DEPT, TRANSFER_SUBJECT, DUEDATE, TRANSFER_STATUS, PARENT_TRANSFER, TRANSFER_PURPOSE, "
				+ "TRANSFER_FOLLOWUP, DUEDATE_HIJRI, TRANSFER_HIJRI_DATE, IS_NEW, TRANSFER_FROM_DEPT_ID, CLOSEDBY_ID, TRANSFER_TIME "
				+ "FROM CTS_TRANSFER "
				+ "WHERE LOWER(TRANSFER_STATUS) = ? ";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			CTSCService ctscService = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
			dbUtil = new DBUtil(ctscService.getDBName());
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setString(1, status);
			rs = ps.executeQuery();
			while (rs.next()) {
				CTSTransferObject transfer = getCTSTransferFromResultSet(rs);
				transfers.add(transfer);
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
		return transfers;
	}
	
	/**
	 * 
	 * @author Bayan El Ameen
	 * @param rs
	 * @return
	 * @throws SQLException
	 */
	public static CTSTransferObject getCTSTransferFromResultSet(ResultSet rs) throws SQLException {
		CTSTransferObject transfer = new CTSTransferObject();
		transfer.setDkey(rs.getInt("DKEY"));
		transfer.setFolderId(rs.getInt("FOLDER_ID"));
		transfer.setTransferFrom(rs.getString("TRANSFER_FROM"));
		transfer.setTransferTo(rs.getString("TRANSFER_TO"));
		transfer.setTransferDate(rs.getDate("TRANSFER_DATE"));
		transfer.setTransferNote(rs.getString("TRANSFER_NOTE"));
		transfer.setTransferPriority(rs.getString("TRANSFER_PRIORITY"));
		transfer.setTransferType(rs.getString("TRANSFER_TYPE"));
		transfer.setTransferBy(rs.getString("TRANSFER_BY"));
		transfer.setDelegateFor(rs.getString("DELEGATE_FOR"));
		transfer.setTransferFromDept(rs.getString("TRANSFER_FROM_DEPT"));
		transfer.setTransferToDept(rs.getString("TRANSFER_TO_DEPT"));
		transfer.setTransferSubject(rs.getString("TRANSFER_SUBJECT"));
		transfer.setDuedate(rs.getDate("DUEDATE"));
		transfer.setTransferStatus(rs.getString("TRANSFER_STATUS"));
		transfer.setParentTransfer(rs.getInt("PARENT_TRANSFER"));
		transfer.setTransferPurpose(rs.getString("TRANSFER_PURPOSE"));
		transfer.setTransferFollowup(rs.getString("TRANSFER_FOLLOWUP"));
		transfer.setDuedateHijri(rs.getString("DUEDATE_HIJRI"));
		transfer.setTransferHijriDate(rs.getString("TRANSFER_HIJRI_DATE"));
		transfer.setIsNew(rs.getString("IS_NEW"));
		transfer.setTransferFromDeptId(rs.getInt("TRANSFER_FROM_DEPT_ID"));
		transfer.setClosedbyId(rs.getString("CLOSEDBY_ID"));
		transfer.setTransferTime(rs.getString("TRANSFER_TIME"));
		return transfer;
	}
	
	// mfd - PI issue Advance Search >
	public static JSONArray getCtsFolderTransfersForAdvanceSearch(String where,String userId) throws Exception {
		fillTree();
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		// mfd -  advance seach vip with search rules
		String userSearchDepartment = CurrentESSession.getAttributeString("ctsUserSearchDepart", "");
		userSearchDepartment = userSearchDepartment.replace(",", "),(1, ");
		userSearchDepartment = "(1, " + userSearchDepartment + ")";
		// mfd -  advance seach vip with search rules
		String user = CoreDao.getUserByDkey(Long.parseLong(userId)).getUsercode();
		String defaulDepartment = CurrentCTSPreferences.getUserDefaultDepartmentPrivacy(user,null);
		JSONArray transfers = new JSONArray();
		/*String query = "SELECT t.FOLDER_ID, t.REFERENCE_NUMBER, t.LABEL, t.SERVICE_TYPE, t.NOTE, t.CREATION_DATE, t.TYPE,"
				+ "t.STATUS, t.CREATED_BY, t.CREATED_BY_ID, t.TARGET, t.PRIVACY, t.PRIORITY, t.RECEIVE_DATE, t.SOURCE,"
				+ "t.FOLDER_DUEDATE, t.TRANSFER_ID, t.TRANSFER_FROM, t.TRANSFER_FROM_DEPT, t.TRANSFER_FROM_DEPT_ID,"
				+ "t.TRANSFER_TO, t.TRANSFER_TO_DEPT, t.TRANSFER_RECIPIENT_EN, t.TRANSFER_RECIPIENT_AR, t.TRANSFER_NOTE,"
				+ "t.TRANSFER_DATE, t.TRANSFER_SUBJECT, t.TRANSFER_STATUS, t.TRANSFER_TYPE, t.TRANSFER_PURPOSE, t.DUEDATE,"
				+ "t.TRANSFER_PRIORITY, t.TRANSFER_FOLLOWUP, t.DELEGATE_FOR, t.ON_BEHALF, t.SOURCE_NAME, t.TARGET_NAME,"
				+ "t.IS_NEW, t.REGISTERED_DATE, t.CLASSIFICATION, t.POSITION, t.CLASSIFICATION_EN, t.CLASSIFICATION_AR,"
				+ "t.EXTERNAL_REF_DATE, t.OPENED_BY, t.OPENED_BY_DATE, t.LOCKEDBY, t.LOCKED_BY_DATE, t.TRANSFER_FROM_DEPT_AR,"
				+ "t.TRANSFER_TO_DEPT_AR, t.TRANSFER_FROM_AR, t.LOCKEDNAME_EN, t.LOCKEDNAME_AR, t.LOCK_DELEGATE_BY_EN,"
				+ "t.LOCK_DELEGATE_BY_AR, t.LOCKEDBY_ID, t.OPENED_BY_NAME_EN, t.OPENED_BY_NAME_AR, t.OPENED_BY_ID,"
				+ "t.OPENED_BY_DELEGATE_BY_EN, t.OPENED_BY_DELEGATE_BY_AR, t.CLOSEDBY_ID, t.DOCCOUNT, "
				+ "t.HAS_LINKED_CORRESPONDENCE, "
				+ "sentByUser.DKEY as SENT_USER_DKEY, sentByUser.FIRSTNAME SENT_USER_FIRSTNAME_EN, sentByUser.LASTNAME SENT_USER_LASTNAME_EN, "
				+ "sentByUser.FIRSTNAME_AR as SENT_USER_FIRSTNAME_AR, sentByUser.LASTNAME_AR as SENT_USER_LASTNAME_AR, "
				+ "sentByUser.USRSTATUS as SENT_USER_STATUS,"
				+ "receiveByUser.DKEY as RECEIVE_USER_DKEY,receiveByUser.FIRSTNAME as RECEIVE_USER_FIRSTNAME_EN, "
				+ "receiveByUser.LASTNAME as RECEIVE_USER_LASTNAME_EN, receiveByUser.FIRSTNAME_AR as RECEIVE_USER_FIRSTNAME_AR, "
				+ "receiveByUser.LASTNAME_AR as RECEIVE_USER_LASTNAME_AR, receiveByUser.USRSTATUS as RECEIVE_USER_STATUS, "
				+ "p.PURPOSE_NAME_AR, p.PURPOSE_NAME_EN, p.DKEY as PURPOSE_ID, "
				+ "receiveByStructure.ROLENAME_EN as RECEIVE_ROLE_NAME_EN, receiveByStructure.ROLENAME_AR as RECEIVE_ROLE_NAME_AR, "
				+ "receiveByStructure.PARENT_ROLE_ID as RECEIVE_ROLE_PARENT_ID, receiveByStructure.ROLE_ID as RECEIVE_ROLE_ID, "
				+ "receiveByStructure.IS_DISABLE as RECEIVE_ROLE_DISABLE, "
				+ "sentByStructure.ROLENAME_EN as SENT_ROLE_NAME_EN, sentByStructure.ROLENAME_AR as SENT_ROLE_NAME_AR, "
				+ "sentByStructure.PARENT_ROLE_ID as SENT_ROLE_PARENT_ID, sentByStructure.ROLE_ID as SENT_ROLE_ID, "
				+ "sentByStructure.IS_DISABLE as SENT_ROLE_DISABLE "
				+ "FROM CTS_FOLDER_TRANSFER t "
				+ "left join portal_momra.CSUSER sentByUser "
				+ "on sentByUser.USERCODE = t.TRANSFER_FROM "
				+ "left join portal_momra.CSUSER receiveByUser "
				+ "on receiveByUser.USERCODE = t.LOCKEDBY "
				+ "inner join CTS_TRANSFER_PURPOSE p "
				+ "on p.DKEY = t.TRANSFER_PURPOSE "
				+ "left join CTS_ROLE_ORG_LAN receiveByStructure "
				+ "on receiveByStructure.ROLE_NAME = t.TRANSFER_FROM_DEPT "
				+ "left join CTS_ROLE_ORG_LAN sentByStructure "
				+ "on sentByStructure.ROLE_NAME = t.TRANSFER_FROM_DEPT "
				// mfd -  advance seach vip with search rules
				//+ "WHERE t.TRANSFER_STATUS NOT IN ('Created') and "+where;
				// mfd -  advance seach vip with search rules
				//+ "WHERE t.TRANSFER_STATUS NOT IN ('Created') and ( TRANSFER_TO_DEPT IN ("+userSearchDepartment+")) and "+where;
				+ "WHERE (((t.TRANSFER_TO = '"+user+"' AND COALESCE(privacy,'0') <= '"+CurrentCTSPreferences.getMaxUserPrivacy(user)+"') "
				+"OR ("+CurrentCTSPreferences.getUserDefaultDepartmentPrivacy(user,null)+")) "
				+ " OR "
				+" (t.TRANSFER_FROM = '"+user+"' and t.TRANSFER_FROM_DEPT in ("+userSearchDepartment+") and (t.TRANSFER_TO "
				+ "not in ('"+user+"')  or t.TRANSFER_TO is null)) "
				+ " OR "
				+" (t.TRANSFER_TO_DEPT in ("+userSearchDepartment+") and (t.TRANSFER_TO "
				+ "not in ('"+user+"')  or t.TRANSFER_TO is null)) "
				+ "And (t.TRANSFER_STATUS  in ('Inbox') or (t.TRANSFER_STATUS in ('Closed') and t.CLOSEDBY_ID is not null))) "
				+ "and "+where;*/
		String query = "SELECT t.FOLDER_ID, t.REFERENCE_NUMBER, t.LABEL, t.SERVICE_TYPE, t.NOTE, t.CREATION_DATE, t.TYPE,"
				+ "t.STATUS, t.CREATED_BY, t.CREATED_BY_ID, t.TARGET, t.PRIVACY, t.PRIORITY, t.RECEIVE_DATE, t.SOURCE,"
				+ "t.FOLDER_DUEDATE, t.TRANSFER_ID, t.TRANSFER_FROM, t.TRANSFER_FROM_DEPT, t.TRANSFER_FROM_DEPT_ID,"
				+ "t.TRANSFER_TO, t.TRANSFER_TO_DEPT, t.TRANSFER_RECIPIENT_EN, t.TRANSFER_RECIPIENT_AR, t.TRANSFER_NOTE,"
				+ "t.TRANSFER_DATE, t.TRANSFER_SUBJECT, t.TRANSFER_STATUS, t.TRANSFER_TYPE, t.TRANSFER_PURPOSE, t.DUEDATE,"
				+ "t.TRANSFER_PRIORITY, t.TRANSFER_FOLLOWUP, t.DELEGATE_FOR, t.ON_BEHALF, t.SOURCE_NAME, t.TARGET_NAME,"
				+ "t.IS_NEW, t.REGISTERED_DATE, t.CLASSIFICATION, t.POSITION, t.CLASSIFICATION_EN, t.CLASSIFICATION_AR,"
				+ "t.EXTERNAL_REF_DATE, t.OPENED_BY, t.OPENED_BY_DATE, t.LOCKEDBY, t.LOCKED_BY_DATE, t.TRANSFER_FROM_DEPT_AR,"
				+ "t.TRANSFER_TO_DEPT_AR, t.TRANSFER_FROM_AR, t.LOCKEDNAME_EN, t.LOCKEDNAME_AR, t.LOCK_DELEGATE_BY_EN,"
				+ "t.LOCK_DELEGATE_BY_AR, t.LOCKEDBY_ID, t.OPENED_BY_NAME_EN, t.OPENED_BY_NAME_AR, t.OPENED_BY_ID,"
				+ "t.OPENED_BY_DELEGATE_BY_EN, t.OPENED_BY_DELEGATE_BY_AR, t.CLOSEDBY_ID, t.DOCCOUNT, "
				+ "t.HAS_LINKED_CORRESPONDENCE, "
				+ "sentByUser.DKEY as SENT_USER_DKEY, sentByUser.FIRSTNAME SENT_USER_FIRSTNAME_EN, sentByUser.LASTNAME SENT_USER_LASTNAME_EN, "
				+ "sentByUser.FIRSTNAME_AR as SENT_USER_FIRSTNAME_AR, sentByUser.LASTNAME_AR as SENT_USER_LASTNAME_AR, "
				+ "sentByUser.USRSTATUS as SENT_USER_STATUS,"
				+ "receiveByUser.DKEY as RECEIVE_USER_DKEY,receiveByUser.FIRSTNAME as RECEIVE_USER_FIRSTNAME_EN, "
				+ "receiveByUser.LASTNAME as RECEIVE_USER_LASTNAME_EN, receiveByUser.FIRSTNAME_AR as RECEIVE_USER_FIRSTNAME_AR, "
				+ "receiveByUser.LASTNAME_AR as RECEIVE_USER_LASTNAME_AR, receiveByUser.USRSTATUS as RECEIVE_USER_STATUS, "
				+ "p.PURPOSE_NAME_AR, p.PURPOSE_NAME_EN, p.DKEY as PURPOSE_ID, "
				+ "receiveByStructure.ROLENAME_EN as RECEIVE_ROLE_NAME_EN, receiveByStructure.ROLENAME_AR as RECEIVE_ROLE_NAME_AR, "
				+ "receiveByStructure.PARENT_ROLE_ID as RECEIVE_ROLE_PARENT_ID, receiveByStructure.ROLE_ID as RECEIVE_ROLE_ID, "
				+ "receiveByStructure.IS_DISABLE as RECEIVE_ROLE_DISABLE, "
				+ "sentByStructure.ROLENAME_EN as SENT_ROLE_NAME_EN, sentByStructure.ROLENAME_AR as SENT_ROLE_NAME_AR, "
				+ "sentByStructure.PARENT_ROLE_ID as SENT_ROLE_PARENT_ID, sentByStructure.ROLE_ID as SENT_ROLE_ID, "
				+ "sentByStructure.IS_DISABLE as SENT_ROLE_DISABLE "
				+ "FROM CTS_FOLDER_TRANSFER_INBOX t "
//				+ "inner join portal_momra.CSUSER sentByUser "
//				+ "on sentByUser.USERCODE = t.TRANSFER_FROM "
//				+ "inner join portal_momra.CSUSER receiveByUser "
//				+ "on receiveByUser.USERCODE = t.LOCKEDBY "
//				+ "inner join CTS_TRANSFER_PURPOSE p "
//				+ "on p.DKEY = t.TRANSFER_PURPOSE "
//				+ "inner join CTS_ROLE_ORG_LAN receiveByStructure "
//				+ "on receiveByStructure.ROLE_NAME = t.TRANSFER_FROM_DEPT "
//				+ "inner join CTS_ROLE_ORG_LAN sentByStructure "
//				+ "on sentByStructure.ROLE_NAME = t.TRANSFER_FROM_DEPT "
//				+ "WHERE (((t.TRANSFER_TO = '"+user+"' AND COALESCE(privacy,'0') <= '"+CurrentCTSPreferences.getMaxUserPrivacy(user)+"') "
//				+"OR ("+defaulDepartment+")) "
//				+ " OR "
//				//+" (t.TRANSFER_FROM = '"+user+"' and t.TRANSFER_FROM_DEPT in ("+userSearchDepartment+",'"+CurrentCTSPreferences.getDefaultDepartmentByUser(userId)+"') and (t.TRANSFER_TO "
//				+" (t.TRANSFER_FROM = '"+user+"' and (1, t.TRANSFER_FROM_DEPT) in ("+userSearchDepartment+",(1, '"+CurrentCTSPreferences.getDefaultDepartmentByUser(userId)+"')) and (t.TRANSFER_TO "
//				+ "not in ('"+user+"')  or t.TRANSFER_TO is null)) "
//				+ " or "
//				//+" (t.TRANSFER_TO_DEPT in ("+userSearchDepartment+",'"+CurrentCTSPreferences.getDefaultDepartmentByUser(userId)+"') and (t.TRANSFER_TO "
//				+" ((1, t.TRANSFER_FROM_DEPT) in ("+userSearchDepartment+",(1, '"+CurrentCTSPreferences.getDefaultDepartmentByUser(userId)+"')) and (t.TRANSFER_TO "
//				+ "not in ('"+user+"')  or t.TRANSFER_TO is null)) "
//				+ "And (t.TRANSFER_STATUS  in ('Inbox') or (t.TRANSFER_STATUS in ('Closed') and t.CLOSEDBY_ID is not null))) "
//				+ "and "+where;
				+ "left join "+portalSchema+".CSUSER sentByUser "
				+ "on sentByUser.USERCODE = t.TRANSFER_FROM "
				+ "left join "+portalSchema+".CSUSER receiveByUser "
				+ "on receiveByUser.USERCODE = t.LOCKEDBY "
				+ "left join CTS_TRANSFER_PURPOSE p "
				+ "on p.DKEY = t.TRANSFER_PURPOSE "
				+ "left join CTS_ROLE_ORG_LAN receiveByStructure "
				+ "on receiveByStructure.ROLE_NAME = t.TRANSFER_FROM_DEPT "
				+ "left join CTS_ROLE_ORG_LAN sentByStructure "
				+ "on sentByStructure.ROLE_NAME = t.TRANSFER_FROM_DEPT "
				+"WHERE (((((t.TRANSFER_TO = '"+user+"' AND COALESCE(privacy,'0') <= '"+CurrentCTSPreferences.getMaxUserPrivacy(user)+"') "
				+"OR ("+defaulDepartment+"))) "
				+ " OR "
				+" (t.TRANSFER_FROM = '"+user+"' and (1, t.TRANSFER_FROM_DEPT) in ("+userSearchDepartment+",(1, '"+CurrentCTSPreferences.getDefaultDepartmentByUser(userId)+"')) and (t.TRANSFER_TO "
				+ "not in ('"+user+"')  or t.TRANSFER_TO is null)) "
				+ " or "
				+" ((1, t.TRANSFER_TO_DEPT) in ("+userSearchDepartment+",(1, '"+CurrentCTSPreferences.getDefaultDepartmentByUser(userId)+"')) and (t.TRANSFER_TO "
				+ "not in ('"+user+"')  or t.TRANSFER_TO is null))) "
				+ "And (t.TRANSFER_STATUS  in ('Inbox') or (t.TRANSFER_STATUS in ('Closed') and t.CLOSEDBY_ID is not null))) "
				+ "and "+where;
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil(ctscService.getDBName());
			ps = dbUtil.getConnection().prepareStatement(query);
			rs = ps.executeQuery();
			while (rs.next()) {
				JSONObject transfer = getCTSFolderTransferObjFromResultSet(rs);
				transfers.put(transfer);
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
		return transfers;
	}
	
	public static JSONObject getCTSFolderTransferObjFromResultSet(ResultSet rs) throws Exception {
		JSONObject folderTransferObj = new JSONObject();
		folderTransferObj.put("ClosureDate", "null");
		folderTransferObj.put("ActionDate", "null");
		folderTransferObj.put("IsLocked", rs.getString("LOCKEDBY") != null?"true":"false");
		folderTransferObj.put("IsRead", rs.getString("IS_NEW").equalsIgnoreCase("0")?"true":"false");
		folderTransferObj.put("IsTransferClosed", rs.getString("TRANSFER_STATUS").equalsIgnoreCase("Closed")?"true":"false");
		//folderTransferObj.put("ReadDate", (rs.getString("OPENED_BY_DATE") != null?rs.getString("OPENED_BY_DATE"):""));
		folderTransferObj.put("ParentTransferDate", "null");
		folderTransferObj.put("ParentTransferId", "null");
		folderTransferObj.put("TransferId", rs.getString("TRANSFER_ID"));
		folderTransferObj.put("TransferStatusId", rs.getString("TRANSFER_STATUS"));
		folderTransferObj.put("TransferDueDate", rs.getString("DUEDATE"));
		folderTransferObj.put("TransferTime", "null");
		folderTransferObj.put("TransferType", rs.getString("TRANSFER_TYPE"));
		folderTransferObj.put("TransferDate", rs.getString("TRANSFER_DATE"));
		folderTransferObj.put("TransferDescription", rs.getString("TRANSFER_SUBJECT"));
		String transferTo = rs.getString("TRANSFER_TO");
		String transferToContact = "true";
		if(transferTo == null)
			transferToContact = "false";
		folderTransferObj.put("TransferredToContact", transferToContact);
		JSONObject transferSentByUser = getSenderReceiverObj(rs,"User",true);
		folderTransferObj.put("TransferSentByUser", transferSentByUser);
		JSONObject transferSentByStructure = getSenderReceiverObj(rs,"Role",true);
		folderTransferObj.put("TransferSentByStructure", transferSentByStructure);
		JSONObject transferReceivedByUser = getSenderReceiverObj(rs,"User",false);
		folderTransferObj.put("TransferReceivedByUser", transferReceivedByUser);
		JSONObject transferReceivedByStructure = getSenderReceiverObj(rs,"Role",false);
		folderTransferObj.put("TransferReceivedByStructure", transferReceivedByStructure);
		JSONObject purpose = new JSONObject();
		purpose.put("Value", rs.getString("PURPOSE_ID"));
		purpose.put("Text", rs.getString("PURPOSE_NAME_EN"));
		purpose.put("TextAr", rs.getString("PURPOSE_NAME_AR"));
		folderTransferObj.put("Purpose", purpose);
		JSONObject baseDocument = new JSONObject();
		baseDocument.put("DocumentId", rs.getString("FOLDER_ID"));
		baseDocument.put("DocumentDate", rs.getString("CREATION_DATE"));
		baseDocument.put("PrivacyLevel", rs.getString("PRIVACY"));
		baseDocument.put("PriorityId", rs.getString("PRIORITY"));
		baseDocument.put("Subject", rs.getString("LABEL"));
		baseDocument.put("ReferenceNumber", rs.getString("REFERENCE_NUMBER"));
		baseDocument.put("RegisterDate", rs.getString("REGISTERED_DATE"));
		baseDocument.put("DueDate", rs.getString("DUEDATE"));
		baseDocument.put("Category", rs.getString("TYPE"));
		baseDocument.put("Status", rs.getString("STATUS"));
		baseDocument.put("SubjectAr", rs.getString("LABEL"));
		// mfd - filter
		baseDocument.put("DocCount", rs.getString("DOCCOUNT"));
		JSONObject documentCategory = new JSONObject();
		String categoryId = rs.getString("TYPE");
		documentCategory.put("Id", categoryId);
		documentCategory.put("Name", nodeTree.get(categoryId));
		documentCategory.put("NameAr", nodeTree.get(categoryId));
		baseDocument.put("DocumentCategory", documentCategory);
		folderTransferObj.put("BaseDocument", baseDocument);
		return folderTransferObj;
	}
	public static JSONObject getSenderReceiverObj(ResultSet rs, String type, Boolean isSender) throws Exception {
		JSONObject senderReceiverObj = new JSONObject();
		String userType = "RECEIVE";
		if(isSender==true){
			userType = "SENT";
		}
		senderReceiverObj.put("StructureSender", "null");
		senderReceiverObj.put("IsCustomStructure", "null");
		senderReceiverObj.put("StructureReceiver", "null");
		senderReceiverObj.put("Id", "");
		senderReceiverObj.put("IsDefaultSender", "null");
		senderReceiverObj.put("PrivacyLevel", "");
		if(type.equalsIgnoreCase("User")){
			senderReceiverObj.put("ParentId", "null");
			senderReceiverObj.put("Type", "User");
			senderReceiverObj.put("Code", "null");
			senderReceiverObj.put("ForGrouping", "null");
			senderReceiverObj.put("GctId", rs.getString(userType+"_USER_DKEY"));
			senderReceiverObj.put("FullNameAr", rs.getString(userType+"_USER_FIRSTNAME_AR")+" "+(rs.getString(userType+"_USER_LASTNAME_AR")==null?"":rs.getString(userType+"_USER_LASTNAME_AR")));
			senderReceiverObj.put("FullName", rs.getString(userType+"_USER_FIRSTNAME_EN")+" "+(rs.getString(userType+"_USER_LASTNAME_EN")==null?"":rs.getString(userType+"_USER_LASTNAME_EN")));
			senderReceiverObj.put("Disabled", rs.getString(userType+"_USER_STATUS"));
			senderReceiverObj.put("IsContact", "true");
		}else if(type.equalsIgnoreCase("Role")){
			senderReceiverObj.put("ParentId", rs.getString(userType+"_ROLE_PARENT_ID"));
			senderReceiverObj.put("Type", "Role");
			senderReceiverObj.put("Code", "null");
			senderReceiverObj.put("ForGrouping", "null");
			senderReceiverObj.put("GctId", rs.getString(userType+"_ROLE_ID"));
			senderReceiverObj.put("FullNameAr", rs.getString(userType+"_ROLE_NAME_AR"));
			senderReceiverObj.put("FullName", rs.getString(userType+"_ROLE_NAME_EN"));
			senderReceiverObj.put("Disabled", rs.getString(userType+"_ROLE_DISABLE"));
			senderReceiverObj.put("IsContact", "false");
		}
		return senderReceiverObj;
	}
	static HashMap<String, String> nodeTree = new HashMap<String, String>();
	public static void fillTree(){
		Element tree = CTSUtilities.getTreeStructure(CoreDao.getUserByUserCode(CurrentESSession.getUserCode()).getDkey().toString());
		Element gChild = null;
		List<Element> children = tree.getChildren();
		for(int i=0;i<children.size();i++){
			gChild = children.get(i);
			String nodeName = gChild.getAttributeValue("name");
			String nodeText = gChild.getAttributeValue("label");
			nodeTree.put(nodeName,nodeText);
		}
	}
	// mfd - PI issue Advance Search <
	
	/**
	 * Issue 670
	 * @author Bayan El Ameen
	 * @return List<CTSExternalOrganization>
	 */
	public static List<CTSExternalOrganization> getAllExternalOrganizations() {
		List<CTSExternalOrganization> organziations = new ArrayList<CTSExternalOrganization>();
		String query = "SELECT DKEY, ORG_NAME, ORG_ADR, ORG_EMAIL, ORG_TEL, IS_INTERNAL, ORG_NAME_AR"
				+ " FROM CTS_EXT_ORGANIZATION WHERE IS_INTERNAL <> 1";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil(DBNames.CTS_DB_NAME);
			ps = dbUtil.getConnection().prepareStatement(query);
			rs = ps.executeQuery();
			while (rs.next()) {
				CTSExternalOrganization org = new CTSExternalOrganization();
				org.setAttribute("DKEY", rs.getLong("DKEY"));
				org.setAttribute("ORG_NAME", rs.getString("ORG_NAME"));
				org.setAttribute("ORG_ADR", rs.getString("ORG_ADR"));
				org.setAttribute("ORG_EMAIL", rs.getString("ORG_EMAIL"));
				org.setAttribute("ORG_TEL", rs.getString("ORG_TEL"));
				org.setAttribute("IS_INTERNAL", rs.getLong("IS_INTERNAL"));
				org.setAttribute("ORG_NAME_AR", rs.getString("ORG_NAME_AR"));
				org.setID(rs.getString("DKEY"));
				organziations.add(org);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(dbUtil);
			DBUtil.closePrepareStatement(ps);
			DBUtil.closeRS(rs);
		}
		return organziations;
	}
	/**
	 * Issue 670
	 * @author Bayan El Ameen
	 * @param orgId
	 * @return List<CTSExternalUser>
	 */
	public static List<CTSExternalUser> getExternalOrganizationUsers(int orgId) {
		List<CTSExternalUser> users = new ArrayList<CTSExternalUser>();
		String query = "SELECT * FROM CTS_EXT_USER WHERE ORG_ID=?";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil(DBNames.CTS_DB_NAME);
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setInt(1, orgId);
			rs = ps.executeQuery();
			while (rs.next()) {
				CTSExternalUser user = new CTSExternalUser();
				user.setAttribute("DKEY", rs.getString("DKEY"));
				user.setAttribute("FIRSTNAME_EN", rs.getString("FIRSTNAME_EN"));
				user.setAttribute("LASTNAME_EN", rs.getString("LASTNAME_EN"));
				user.setAttribute("FIRSTNAME_AR", rs.getString("FIRSTNAME_AR"));
				user.setAttribute("LASTNAME_AR", rs.getString("LASTNAME_AR"));
				user.setAttribute("ORG_ID", rs.getString("ORG_ID"));
				user.setAttribute("ORG_NAME", rs.getString("ORG_NAME"));
				user.setAttribute("PHONENUMBER", rs.getString("PHONENUMBER"));
				user.setAttribute("MOBILE", rs.getString("MOBILE"));
				user.setAttribute("EMAIL", rs.getString("EMAIL"));
				user.setAttribute("POSITION_EN", rs.getString("POSITION_EN"));
				user.setAttribute("POSITION_AR", rs.getString("POSITION_AR"));
				user.setAttribute("TITLE_EN", rs.getString("TITLE_EN"));
				user.setAttribute("TITLE_AR", rs.getString("TITLE_AR"));
				user.setAttribute("CREATED_BY", rs.getString("CREATED_BY"));

				users.add(user);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(dbUtil);
			DBUtil.closePrepareStatement(ps);
			DBUtil.closeRS(rs);
		}
		return users;
	}
	/**
	 * mfd m545
	 * @param documentId,folderId,name
	 * @return
	 */
	public static List<Attachment> getAttachement(String documentId, String folderId,String name) {
		List<Attachment> attachments = new ArrayList<Attachment>();
		String query = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = ? and "+Attachment.Table.TAG+" = ? and "+Attachment.Table.ATTACH_NAME+"=?";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil(DBNames.CTS_DB_NAME);
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setString(1, documentId);
			ps.setString(2, folderId);
			ps.setString(3, name);
			rs = ps.executeQuery();
			while (rs.next()) {
				Attachment attachment = new Attachment();
				attachment.setAttribute("DKEY", rs.getString("DKEY"));
				attachment.setAttribute("FOLDER_ID", rs.getString("FOLDER_ID"));
				attachment.setAttribute("TRANSFER_ID", rs.getString("TRANSFER_ID"));
				attachment.setAttribute("SERIAL", rs.getString("SERIAL"));
				attachment.setAttribute("CREATION_DATE", rs.getString("CREATION_DATE"));
				attachment.setAttribute("DATEHIJRI", rs.getString("DATEHIJRI"));
				attachment.setAttribute("Source", rs.getString("Source"));
				attachment.setAttribute("PERSON", rs.getString("PERSON"));
				attachment.setAttribute("NOTES", rs.getString("NOTES"));
				attachment.setAttribute("TAG", rs.getString("TAG"));
				attachment.setAttribute("TAG_TYPE", rs.getString("TAG_TYPE"));
				attachment.setAttribute("TEMPLATE_URI", rs.getString("TEMPLATE_URI"));
				attachment.setAttribute("ATTACH_TYPE", rs.getString("ATTACH_TYPE"));
				attachment.setAttribute("ATTACH_OWNER", rs.getString("ATTACH_OWNER"));
				attachment.setAttribute("ATTACH_NAME", rs.getString("ATTACH_NAME"));
				attachment.setAttribute("UPDATABLE", rs.getString("UPDATABLE"));
				attachments.add(attachment);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(dbUtil);
			DBUtil.closePrepareStatement(ps);
			DBUtil.closeRS(rs);
		}
		return attachments;
	}
	public static JSONArray getCtsFolderTransfersByWhereCondition(String where) throws Exception {
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		JSONArray transfers = new JSONArray();
		String query = "SELECT t.FOLDER_ID, t.REFERENCE_NUMBER, t.LABEL, t.SERVICE_TYPE, t.NOTE, t.CREATION_DATE, t.TYPE,"
				+ "t.STATUS, t.CREATED_BY, t.CREATED_BY_ID, t.TARGET, t.PRIVACY, t.PRIORITY, t.RECEIVE_DATE, t.SOURCE,"
				+ "t.FOLDER_DUEDATE, t.TRANSFER_ID, t.TRANSFER_FROM, t.TRANSFER_FROM_DEPT, t.TRANSFER_FROM_DEPT_ID,"
				+ "t.TRANSFER_TO, t.TRANSFER_TO_DEPT, t.TRANSFER_RECIPIENT_EN, t.TRANSFER_RECIPIENT_AR, t.TRANSFER_NOTE,"
				+ "t.TRANSFER_DATE, t.TRANSFER_SUBJECT, t.TRANSFER_STATUS, t.TRANSFER_TYPE, t.TRANSFER_PURPOSE, t.DUEDATE,"
				+ "t.TRANSFER_PRIORITY, t.TRANSFER_FOLLOWUP, t.DELEGATE_FOR, t.ON_BEHALF, t.SOURCE_NAME, t.TARGET_NAME,"
				+ "t.IS_NEW, t.REGISTERED_DATE, t.CLASSIFICATION, t.POSITION, t.CLASSIFICATION_EN, t.CLASSIFICATION_AR,"
				+ "t.EXTERNAL_REF_DATE, t.OPENED_BY, t.OPENED_BY_DATE, t.LOCKEDBY, t.LOCKED_BY_DATE, t.TRANSFER_FROM_DEPT_AR,"
				+ "t.TRANSFER_TO_DEPT_AR, t.TRANSFER_FROM_AR, t.LOCKEDNAME_EN, t.LOCKEDNAME_AR, t.LOCK_DELEGATE_BY_EN,"
				+ "t.LOCK_DELEGATE_BY_AR, t.LOCKEDBY_ID, t.OPENED_BY_NAME_EN, t.OPENED_BY_NAME_AR, t.OPENED_BY_ID,"
				+ "t.OPENED_BY_DELEGATE_BY_EN, t.OPENED_BY_DELEGATE_BY_AR, t.CLOSEDBY_ID, t.DOCCOUNT, "
				+ "t.HAS_LINKED_CORRESPONDENCE, "
				+ "sentByUser.DKEY as SENT_USER_DKEY, sentByUser.FIRSTNAME SENT_USER_FIRSTNAME_EN, sentByUser.LASTNAME SENT_USER_LASTNAME_EN, "
				+ "sentByUser.FIRSTNAME_AR as SENT_USER_FIRSTNAME_AR, sentByUser.LASTNAME_AR as SENT_USER_LASTNAME_AR, "
				+ "sentByUser.USRSTATUS as SENT_USER_STATUS,"
				+ "receiveByUser.DKEY as RECEIVE_USER_DKEY,receiveByUser.FIRSTNAME as RECEIVE_USER_FIRSTNAME_EN, "
				+ "receiveByUser.LASTNAME as RECEIVE_USER_LASTNAME_EN, receiveByUser.FIRSTNAME_AR as RECEIVE_USER_FIRSTNAME_AR, "
				+ "receiveByUser.LASTNAME_AR as RECEIVE_USER_LASTNAME_AR, receiveByUser.USRSTATUS as RECEIVE_USER_STATUS, "
				+ "p.PURPOSE_NAME_AR, p.PURPOSE_NAME_EN, p.DKEY as PURPOSE_ID, "
				+ "receiveByStructure.ROLENAME_EN as RECEIVE_ROLE_NAME_EN, receiveByStructure.ROLENAME_AR as RECEIVE_ROLE_NAME_AR, "
				+ "receiveByStructure.PARENT_ROLE_ID as RECEIVE_ROLE_PARENT_ID, receiveByStructure.ROLE_ID as RECEIVE_ROLE_ID, "
				+ "receiveByStructure.IS_DISABLE as RECEIVE_ROLE_DISABLE, "
				+ "sentByStructure.ROLENAME_EN as SENT_ROLE_NAME_EN, sentByStructure.ROLENAME_AR as SENT_ROLE_NAME_AR, "
				+ "sentByStructure.PARENT_ROLE_ID as SENT_ROLE_PARENT_ID, sentByStructure.ROLE_ID as SENT_ROLE_ID, "
				+ "sentByStructure.IS_DISABLE as SENT_ROLE_DISABLE "
				+ "FROM CTS_FOLDER_TRANSFER_INBOX t "
				+ "left join "+portalSchema+".CSUSER sentByUser "
				+ "on sentByUser.USERCODE = t.TRANSFER_FROM "
				+ "left join "+portalSchema+".CSUSER receiveByUser "
				+ "on receiveByUser.USERCODE = t.LOCKEDBY "
				+ "left join CTS_TRANSFER_PURPOSE p "
				+ "on p.DKEY = t.TRANSFER_PURPOSE "
				+ "left join CTS_ROLE_ORG_LAN receiveByStructure "
				+ "on receiveByStructure.ROLE_NAME = t.TRANSFER_FROM_DEPT "
				+ "left join CTS_ROLE_ORG_LAN sentByStructure "
				+ "on sentByStructure.ROLE_NAME = t.TRANSFER_FROM_DEPT "
				+"WHERE " + where;
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil(ctscService.getDBName());
			ps = dbUtil.getConnection().prepareStatement(query);
			rs = ps.executeQuery();
			while (rs.next()) {
				JSONObject transfer = getCTSFolderTransferObjFromResultSet(rs);
				transfers.put(transfer);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			ps.close();
			DBUtil.close(dbUtil);
			DBUtil.closePrepareStatement(ps);
			DBUtil.closeRS(rs);
		}
		return transfers;
	}
	public static JSONArray getCtsFolderTransfersByWhereConditionWithLimit(String where,String start,String end) throws Exception {
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		JSONArray transfers = new JSONArray();
		String query = "SELECT t.FOLDER_ID, t.REFERENCE_NUMBER, t.LABEL, t.SERVICE_TYPE, t.NOTE, t.CREATION_DATE, t.TYPE,"
				+ "t.STATUS, t.CREATED_BY, t.CREATED_BY_ID, t.TARGET, t.PRIVACY, t.PRIORITY, t.RECEIVE_DATE, t.SOURCE,"
				+ "t.FOLDER_DUEDATE, t.TRANSFER_ID, t.TRANSFER_FROM, t.TRANSFER_FROM_DEPT, t.TRANSFER_FROM_DEPT_ID,"
				+ "t.TRANSFER_TO, t.TRANSFER_TO_DEPT, t.TRANSFER_RECIPIENT_EN, t.TRANSFER_RECIPIENT_AR, t.TRANSFER_NOTE,"
				+ "t.TRANSFER_DATE, t.TRANSFER_SUBJECT, t.TRANSFER_STATUS, t.TRANSFER_TYPE, t.TRANSFER_PURPOSE, t.DUEDATE,"
				+ "t.TRANSFER_PRIORITY, t.TRANSFER_FOLLOWUP, t.DELEGATE_FOR, t.ON_BEHALF, t.SOURCE_NAME, t.TARGET_NAME,"
				+ "t.IS_NEW, t.REGISTERED_DATE, t.CLASSIFICATION, t.POSITION, t.CLASSIFICATION_EN, t.CLASSIFICATION_AR,"
				+ "t.EXTERNAL_REF_DATE, t.OPENED_BY, t.OPENED_BY_DATE, t.LOCKEDBY, t.LOCKED_BY_DATE, t.TRANSFER_FROM_DEPT_AR,"
				+ "t.TRANSFER_TO_DEPT_AR, t.TRANSFER_FROM_AR, t.LOCKEDNAME_EN, t.LOCKEDNAME_AR, t.LOCK_DELEGATE_BY_EN,"
				+ "t.LOCK_DELEGATE_BY_AR, t.LOCKEDBY_ID, t.OPENED_BY_NAME_EN, t.OPENED_BY_NAME_AR, t.OPENED_BY_ID,"
				+ "t.OPENED_BY_DELEGATE_BY_EN, t.OPENED_BY_DELEGATE_BY_AR, t.CLOSEDBY_ID, t.DOCCOUNT, "
				+ "t.HAS_LINKED_CORRESPONDENCE, "
				+ "sentByUser.DKEY as SENT_USER_DKEY, sentByUser.FIRSTNAME SENT_USER_FIRSTNAME_EN, sentByUser.LASTNAME SENT_USER_LASTNAME_EN, "
				+ "sentByUser.FIRSTNAME_AR as SENT_USER_FIRSTNAME_AR, sentByUser.LASTNAME_AR as SENT_USER_LASTNAME_AR, "
				+ "sentByUser.USRSTATUS as SENT_USER_STATUS,"
				+ "receiveByUser.DKEY as RECEIVE_USER_DKEY,receiveByUser.FIRSTNAME as RECEIVE_USER_FIRSTNAME_EN, "
				+ "receiveByUser.LASTNAME as RECEIVE_USER_LASTNAME_EN, receiveByUser.FIRSTNAME_AR as RECEIVE_USER_FIRSTNAME_AR, "
				+ "receiveByUser.LASTNAME_AR as RECEIVE_USER_LASTNAME_AR, receiveByUser.USRSTATUS as RECEIVE_USER_STATUS, "
				+ "p.PURPOSE_NAME_AR, p.PURPOSE_NAME_EN, p.DKEY as PURPOSE_ID, "
				+ "receiveByStructure.ROLENAME_EN as RECEIVE_ROLE_NAME_EN, receiveByStructure.ROLENAME_AR as RECEIVE_ROLE_NAME_AR, "
				+ "receiveByStructure.PARENT_ROLE_ID as RECEIVE_ROLE_PARENT_ID, receiveByStructure.ROLE_ID as RECEIVE_ROLE_ID, "
				+ "receiveByStructure.IS_DISABLE as RECEIVE_ROLE_DISABLE, "
				+ "sentByStructure.ROLENAME_EN as SENT_ROLE_NAME_EN, sentByStructure.ROLENAME_AR as SENT_ROLE_NAME_AR, "
				+ "sentByStructure.PARENT_ROLE_ID as SENT_ROLE_PARENT_ID, sentByStructure.ROLE_ID as SENT_ROLE_ID, "
				+ "sentByStructure.IS_DISABLE as SENT_ROLE_DISABLE "
				+ "FROM CTS_FOLDER_TRANSFER_INBOX t "
				+ "left join "+portalSchema+".CSUSER sentByUser "
				+ "on sentByUser.USERCODE = t.TRANSFER_FROM "
				+ "left join "+portalSchema+".CSUSER receiveByUser "
				+ "on receiveByUser.USERCODE = t.TRANSFER_TO "
				+ "left join CTS_TRANSFER_PURPOSE p "
				+ "on p.DKEY = t.TRANSFER_PURPOSE "
				+ "left join CTS_ROLE_ORG_LAN receiveByStructure "
				+ "on receiveByStructure.ROLE_NAME = t.TRANSFER_FROM_DEPT "
				+ "left join CTS_ROLE_ORG_LAN sentByStructure "
				+ "on sentByStructure.ROLE_NAME = t.TRANSFER_FROM_DEPT "
				+"WHERE " + where;
		// SAUUPDATE20032018 >
		if(where.toLowerCase().contains("order by transfer_date asc")){
			query = "SELECT A.* FROM (select ROW_NUMBER() OVER (ORDER BY t.TRANSFER_DATE asc) as rnum,"+ query.replaceFirst("SELECT", "") + ") A where rnum >= "+start+" AND rnum <= "+end;
		}else{
			query = "SELECT A.* FROM (select ROW_NUMBER() OVER (ORDER BY t.TRANSFER_DATE desc) as rnum,"+ query.replaceFirst("SELECT", "") + ") A where rnum >= "+start+" AND rnum <= "+end;
		}
		// SAUUPDATE20032018 <
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil(ctscService.getDBName());
			ps = dbUtil.getConnection().prepareStatement(query);
			rs = ps.executeQuery();
			while (rs.next()) {
				JSONObject transfer = getCTSFolderTransferObjFromResultSet(rs);
				transfers.put(transfer);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			ps.close();
			DBUtil.close(dbUtil);
			DBUtil.closePrepareStatement(ps);
			DBUtil.closeRS(rs);
		}
		return transfers;
	}
	public static String getCtsFolderTransfersByWhereConditionCount(String where) throws Exception {
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		String query = "select count(*) as COUNT from (SELECT t.FOLDER_ID, t.REFERENCE_NUMBER, t.LABEL, t.SERVICE_TYPE, t.NOTE, t.CREATION_DATE, t.TYPE,"
				+ "t.STATUS, t.CREATED_BY, t.CREATED_BY_ID, t.TARGET, t.PRIVACY, t.PRIORITY, t.RECEIVE_DATE, t.SOURCE,"
				+ "t.FOLDER_DUEDATE, t.TRANSFER_ID, t.TRANSFER_FROM, t.TRANSFER_FROM_DEPT, t.TRANSFER_FROM_DEPT_ID,"
				+ "t.TRANSFER_TO, t.TRANSFER_TO_DEPT, t.TRANSFER_RECIPIENT_EN, t.TRANSFER_RECIPIENT_AR, t.TRANSFER_NOTE,"
				+ "t.TRANSFER_DATE, t.TRANSFER_SUBJECT, t.TRANSFER_STATUS, t.TRANSFER_TYPE, t.TRANSFER_PURPOSE, t.DUEDATE,"
				+ "t.TRANSFER_PRIORITY, t.TRANSFER_FOLLOWUP, t.DELEGATE_FOR, t.ON_BEHALF, t.SOURCE_NAME, t.TARGET_NAME,"
				+ "t.IS_NEW, t.REGISTERED_DATE, t.CLASSIFICATION, t.POSITION, t.CLASSIFICATION_EN, t.CLASSIFICATION_AR,"
				+ "t.EXTERNAL_REF_DATE, t.OPENED_BY, t.OPENED_BY_DATE, t.LOCKEDBY, t.LOCKED_BY_DATE, t.TRANSFER_FROM_DEPT_AR,"
				+ "t.TRANSFER_TO_DEPT_AR, t.TRANSFER_FROM_AR, t.LOCKEDNAME_EN, t.LOCKEDNAME_AR, t.LOCK_DELEGATE_BY_EN,"
				+ "t.LOCK_DELEGATE_BY_AR, t.LOCKEDBY_ID, t.OPENED_BY_NAME_EN, t.OPENED_BY_NAME_AR, t.OPENED_BY_ID,"
				+ "t.OPENED_BY_DELEGATE_BY_EN, t.OPENED_BY_DELEGATE_BY_AR, t.CLOSEDBY_ID, t.DOCCOUNT, "
				+ "t.HAS_LINKED_CORRESPONDENCE, "
				+ "sentByUser.DKEY as SENT_USER_DKEY, sentByUser.FIRSTNAME SENT_USER_FIRSTNAME_EN, sentByUser.LASTNAME SENT_USER_LASTNAME_EN, "
				+ "sentByUser.FIRSTNAME_AR as SENT_USER_FIRSTNAME_AR, sentByUser.LASTNAME_AR as SENT_USER_LASTNAME_AR, "
				+ "sentByUser.USRSTATUS as SENT_USER_STATUS,"
				+ "receiveByUser.DKEY as RECEIVE_USER_DKEY,receiveByUser.FIRSTNAME as RECEIVE_USER_FIRSTNAME_EN, "
				+ "receiveByUser.LASTNAME as RECEIVE_USER_LASTNAME_EN, receiveByUser.FIRSTNAME_AR as RECEIVE_USER_FIRSTNAME_AR, "
				+ "receiveByUser.LASTNAME_AR as RECEIVE_USER_LASTNAME_AR, receiveByUser.USRSTATUS as RECEIVE_USER_STATUS, "
				+ "p.PURPOSE_NAME_AR, p.PURPOSE_NAME_EN, p.DKEY as PURPOSE_ID, "
				+ "receiveByStructure.ROLENAME_EN as RECEIVE_ROLE_NAME_EN, receiveByStructure.ROLENAME_AR as RECEIVE_ROLE_NAME_AR, "
				+ "receiveByStructure.PARENT_ROLE_ID as RECEIVE_ROLE_PARENT_ID, receiveByStructure.ROLE_ID as RECEIVE_ROLE_ID, "
				+ "receiveByStructure.IS_DISABLE as RECEIVE_ROLE_DISABLE, "
				+ "sentByStructure.ROLENAME_EN as SENT_ROLE_NAME_EN, sentByStructure.ROLENAME_AR as SENT_ROLE_NAME_AR, "
				+ "sentByStructure.PARENT_ROLE_ID as SENT_ROLE_PARENT_ID, sentByStructure.ROLE_ID as SENT_ROLE_ID, "
				+ "sentByStructure.IS_DISABLE as SENT_ROLE_DISABLE "
				+ "FROM CTS_FOLDER_TRANSFER_INBOX t "
				+ "left join "+portalSchema+".CSUSER sentByUser "
				+ "on sentByUser.USERCODE = t.TRANSFER_FROM "
				+ "left join "+portalSchema+".CSUSER receiveByUser "
				+ "on receiveByUser.USERCODE = t.LOCKEDBY "
				+ "left join CTS_TRANSFER_PURPOSE p "
				+ "on p.DKEY = t.TRANSFER_PURPOSE "
				+ "left join CTS_ROLE_ORG_LAN receiveByStructure "
				+ "on receiveByStructure.ROLE_NAME = t.TRANSFER_FROM_DEPT "
				+ "left join CTS_ROLE_ORG_LAN sentByStructure "
				+ "on sentByStructure.ROLE_NAME = t.TRANSFER_FROM_DEPT "
				+"WHERE " + where + ")";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil(ctscService.getDBName());
			ps = dbUtil.getConnection().prepareStatement(query);
			rs = ps.executeQuery();
			if(rs.next()){
				return rs.getString("COUNT");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			ps.close();
			DBUtil.close(dbUtil);
			DBUtil.closePrepareStatement(ps);
			DBUtil.closeRS(rs);
		}
		return "0";
	}
	
	public static JSONArray getCtsTransfersByWhereCondition(String where, String userId)
		    throws Exception
		  {
		    fillTree();
		    CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		    String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		    String userSearchDepartment = CurrentESSession.getAttributeString("ctsUserSearchDepart", "");
		    userSearchDepartment = userSearchDepartment.replace(",", "),(1, ");
		    userSearchDepartment = "(1, " + userSearchDepartment + ")";
		    
		    String user = CoreDao.getUserByDkey(Long.valueOf(Long.parseLong(userId))).getUsercode();
		    String defaulDepartment = CurrentCTSPreferences.getUserDefaultDepartmentPrivacy(user, null);
		    JSONArray transfers = new JSONArray();
		    String query = "SELECT t.FOLDER_ID, t.REFERENCE_NUMBER, t.LABEL, t.SERVICE_TYPE, t.NOTE, t.CREATION_DATE, t.TYPE,t.STATUS, t.CREATED_BY, t.CREATED_BY_ID, t.TARGET, t.PRIVACY, t.PRIORITY, t.RECEIVE_DATE, t.SOURCE,t.FOLDER_DUEDATE, t.TRANSFER_ID, t.TRANSFER_FROM, t.TRANSFER_FROM_DEPT, t.TRANSFER_FROM_DEPT_ID,t.TRANSFER_TO, t.TRANSFER_TO_DEPT, t.TRANSFER_RECIPIENT_EN, t.TRANSFER_RECIPIENT_AR, t.TRANSFER_NOTE,t.TRANSFER_DATE, t.TRANSFER_SUBJECT, t.TRANSFER_STATUS, t.TRANSFER_TYPE, t.TRANSFER_PURPOSE, t.DUEDATE,t.TRANSFER_PRIORITY, t.TRANSFER_FOLLOWUP, t.DELEGATE_FOR, t.ON_BEHALF, t.SOURCE_NAME, t.TARGET_NAME,t.IS_NEW, t.REGISTERED_DATE, t.CLASSIFICATION, t.POSITION, t.CLASSIFICATION_EN, t.CLASSIFICATION_AR,t.EXTERNAL_REF_DATE, t.LOCKEDBY, t.TRANSFER_FROM_DEPT_AR,t.TRANSFER_TO_DEPT_AR, t.TRANSFER_FROM_AR, t.LOCKEDBY_ID, t.CLOSEDBY_ID, t.DOCCOUNT, t.HAS_LINKED_CORRESPONDENCE, sentByUser.DKEY as SENT_USER_DKEY, sentByUser.FIRSTNAME SENT_USER_FIRSTNAME_EN, sentByUser.LASTNAME SENT_USER_LASTNAME_EN, sentByUser.FIRSTNAME_AR as SENT_USER_FIRSTNAME_AR, sentByUser.LASTNAME_AR as SENT_USER_LASTNAME_AR, sentByUser.USRSTATUS as SENT_USER_STATUS,receiveByUser.DKEY as RECEIVE_USER_DKEY,receiveByUser.FIRSTNAME as RECEIVE_USER_FIRSTNAME_EN, receiveByUser.LASTNAME as RECEIVE_USER_LASTNAME_EN, receiveByUser.FIRSTNAME_AR as RECEIVE_USER_FIRSTNAME_AR, receiveByUser.LASTNAME_AR as RECEIVE_USER_LASTNAME_AR, receiveByUser.USRSTATUS as RECEIVE_USER_STATUS, p.PURPOSE_NAME_AR, p.PURPOSE_NAME_EN, p.DKEY as PURPOSE_ID, receiveByStructure.ROLENAME_EN as RECEIVE_ROLE_NAME_EN, receiveByStructure.ROLENAME_AR as RECEIVE_ROLE_NAME_AR, receiveByStructure.PARENT_ROLE_ID as RECEIVE_ROLE_PARENT_ID, receiveByStructure.ROLE_ID as RECEIVE_ROLE_ID, receiveByStructure.IS_DISABLE as RECEIVE_ROLE_DISABLE, sentByStructure.ROLENAME_EN as SENT_ROLE_NAME_EN, sentByStructure.ROLENAME_AR as SENT_ROLE_NAME_AR, sentByStructure.PARENT_ROLE_ID as SENT_ROLE_PARENT_ID, sentByStructure.ROLE_ID as SENT_ROLE_ID, sentByStructure.IS_DISABLE as SENT_ROLE_DISABLE FROM CTS_FOLDER_TRANSFER_INBOX t left join "+portalSchema+".CSUSER sentByUser on sentByUser.USERCODE = t.TRANSFER_FROM left join "+portalSchema+".CSUSER receiveByUser on receiveByUser.USERCODE = t.LOCKEDBY left join CTS_TRANSFER_PURPOSE p on p.DKEY = t.TRANSFER_PURPOSE left join CTS_ROLE_ORG_LAN receiveByStructure on receiveByStructure.ROLE_NAME = t.TRANSFER_FROM_DEPT left join CTS_ROLE_ORG_LAN sentByStructure on sentByStructure.ROLE_NAME = t.TRANSFER_FROM_DEPT WHERE (((((t.TRANSFER_TO = '" + 
		      user + "' AND COALESCE(privacy,'0') <= '" + CurrentCTSPreferences.getMaxUserPrivacy(user) + "') " + 
		      "OR (" + defaulDepartment + "))) " + 
		      " OR " + 
		      " (t.TRANSFER_FROM = '" + user + "' and (1, t.TRANSFER_FROM_DEPT) in (" + userSearchDepartment + ",(1, '" + CurrentCTSPreferences.getDefaultDepartmentByUser(userId) + "')) and (t.TRANSFER_TO " + 
		      "not in ('" + user + "')  or t.TRANSFER_TO is null)) " + 
		      " or " + 
		      " ((1, t.TRANSFER_TO_DEPT) in (" + userSearchDepartment + ",(1, '" + CurrentCTSPreferences.getDefaultDepartmentByUser(userId) + "')) and (t.TRANSFER_TO " + 
		      "not in ('" + user + "')  or t.TRANSFER_TO is null))) " + 
		      "And (t.TRANSFER_STATUS  in ('Inbox') or (t.TRANSFER_STATUS in ('Closed') and t.CLOSEDBY_ID is not null))) " + 
		      "and " + where;
		    PreparedStatement ps = null;
		    ResultSet rs = null;
		    DBUtil dbUtil = null;
		    try
		    {
		      dbUtil = new DBUtil(ctscService.getDBName());
		      ps = dbUtil.getConnection().prepareStatement(query);
		      rs = ps.executeQuery();
		      while (rs.next())
		      {
		        JSONObject transfer = getCTSFolderTransferObjFromResultSet(rs);
		        transfers.put(transfer);
		      }
		    }
		    catch (SQLException e)
		    {
		      e.printStackTrace();
		      try
		      {
		        DBUtil.close(dbUtil);
		        if (ps != null) {
		          ps.close();
		        }
		        if (rs != null) {
		          rs.close();
		        }
		      }
		      catch (SQLException ex)
		      {
		        ex.printStackTrace();
		      }
		    }
		    finally
		    {
		      try
		      {
		        DBUtil.close(dbUtil);
		        if (ps != null) {
		          ps.close();
		        }
		        if (rs != null) {
		          rs.close();
		        }
		      }
		      catch (SQLException e)
		      {
		        e.printStackTrace();
		      }
		    }
		    return transfers;
		  }
}
