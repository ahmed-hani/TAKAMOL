package es.cls.ctsc.objects.model;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.WordUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import com.aspose.email.system.collections.Hashtable;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.objects.CTSCarbonCopy;
import es.cls.ctsc.objects.CTSExternalOrganization;
import es.cls.ctsc.objects.CTSExternalUser;
import es.cls.ctsc.objects.CTSGroups;
import es.cls.ctsc.objects.FavoriteUserView;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.RoleOrg;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.services.CTSCService;

public class CTSTransferEntity {
	private String Code;
	private String ForGrouping;
	private String FullName;
	private String FullNameAr;
	private String GctId;
	private String Id;
	private String IsContact;
	private String IsCustomStructure;
	private String IsDefaultSender;
	private String ParentId;
	private String PrivacyLevel;
	private String StructureReceiver;
	private String StructureSender; 
	private String Type;
	private String Disabled;
	private String roleNumber;
	private String branch_id;
	
	public String getCode() {
		return this.Code;
	}

	public void setCode(String code) {
		this.Code = code;
	}

	public String getForGrouping() {
		return this.ForGrouping;
	}

	public void setForGrouping(String forGrouping) {
		this.ForGrouping = forGrouping;
	}

	public String getFullName() {
		return this.FullName;
	}

	public void setFullName(String fullName) {
		this.FullName = fullName;
	}

	public String getFullNameAr() {
		return this.FullNameAr;
	}

	public void setFullNameAr(String fullNameAr) {
		this.FullNameAr = fullNameAr;
	}

	public String getGctId() {
		return this.GctId;
	}

	public void setGctId(String gctId) {
		this.GctId = gctId;
	}

	public String getId() {
		return this.Id;
	}

	public void setId(String id) {
		this.Id = id;
	}

	public String getIsContact() {
		return this.IsContact;
	}

	public void setIsContact(String isContact) {
		this.IsContact = isContact;
	}

	public String getIsCustomStructure() {
		return this.IsCustomStructure;
	}

	public void setIsCustomStructure(String isCustomStructure) {
		this.IsCustomStructure = isCustomStructure;
	}

	public String getIsDefaultSender() {
		return this.IsDefaultSender;
	}

	public void setIsDefaultSender(String isDefaultSender) {
		this.IsDefaultSender = isDefaultSender;
	}

	public String getParentId() {
		return this.ParentId;
	}

	public void setParentId(String parentId) {
		this.ParentId = parentId;
	}

	public String getPrivacyLevel() {
		return this.PrivacyLevel;
	}

	public void setPrivacyLevel(String privacyLevel) {
		this.PrivacyLevel = privacyLevel;
	}

	public String getStructureReceiver() {
		return this.StructureReceiver;
	}

	public void setStructureReceiver(String structureReceiver) {
		this.StructureReceiver = structureReceiver;
	}

	public String getStructureSender() {
		return this.StructureSender;
	}

	public void setStructureSender(String structureSender) {
		this.StructureSender = structureSender;
	}

	public String getType() {
		return this.Type;
	}

	public void setType(String type) {
		this.Type = type;
	}

	public CTSTransferEntity() {
	}
	
	public CTSTransferEntity(String roleId, String roleName, String fullNameAr, String parentRoleId, String disabled) throws ESException {
		this.Code = String.valueOf(roleId);
		this.ForGrouping = null;
		this.FullName = String.valueOf(roleName);
		this.FullNameAr = String.valueOf(fullNameAr);
		this.GctId = String.valueOf(roleId);
		this.Id = String.valueOf(roleName);
		this.IsContact = "false";
		this.IsCustomStructure = null;
		this.IsDefaultSender = null;
		if (parentRoleId != null) {
			this.ParentId = parentRoleId;
		} else {
			this.ParentId = null;
		}
		this.PrivacyLevel = null;
		this.StructureReceiver = "false";
		this.StructureSender = "false";
		this.Type = "Role";
		this.Disabled = disabled;
	}

	
	public CTSTransferEntity(String entityName, String entityType) throws Exception {
		UserAPI user = null;
		RoleAPI role = null;
		String entityFullname = "";
		String entityFullnameAr = "";
		String gctId = "";
		String isContact = "";
		if (entityType.equalsIgnoreCase("externalUser")) {
			entityFullname = entityName;
			gctId = "EU";
			isContact = "true";
		} else if (entityType.equalsIgnoreCase("externalOrg")) {
			entityFullname = entityName;
			gctId = "EO";
			isContact = "false";
		} else if (entityType.equalsIgnoreCase("user")) {
			user = new UserAPI(entityName);
			entityFullname = user.getUser().getUserFirstName();

			entityFullnameAr = CTSUtilities.getUserFullName("ar", user.getUser());
			gctId = String.valueOf(user.getUser().getUserID());
			isContact = "true";
		} else {
			role = new RoleAPI(entityName);
			gctId = String.valueOf(role.getRole().getRoleID());
			entityFullnameAr = SqlTool.selectOneString("dPortal",
					"SELECT DESCRIPTION_AR FROM CSROLE WHERE DKEY='" + gctId + "'");
			entityFullname = (role.getRole().getRoleDescr() == null) || (role.getRole().getRoleDescr().isEmpty())
					? role.getRole().getRoleName()
					: role.getRole().getRoleDescr();
			isContact = "false";
		}
		this.Code = null;
		this.ForGrouping = null;
		this.FullName = entityFullname;
		this.FullNameAr = entityFullnameAr;
		this.GctId = gctId;
		this.Id = "";
		this.IsContact = isContact;
		this.IsCustomStructure = null;
		this.IsDefaultSender = null;
		this.ParentId = null;
		this.PrivacyLevel = null;
		this.StructureReceiver = null;
		this.StructureSender = null;
		this.Type = WordUtils.capitalize(entityType);
	}

	public static JSONArray getAllExternalOrganizations() throws Exception {
		JSONArray jsonRet = new JSONArray();
		List<CTSExternalOrganization> listExternalOrganzations = CTSExternalOrganization.getAllExternalOrganizations();
		for (CTSExternalOrganization extOrg : listExternalOrganzations) {
			jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(extOrg)));

			/*for (CTSExternalUser user : CTSExternalUser.getUsersOfOrganization(extOrg.getID())) {
				jsonRet.put(
						CTSUtilities.getJsonObjectData(new CTSTransferEntity(user, String.valueOf(extOrg.getID()))));
			}*/
		}
		return jsonRet;
	}

	public static JSONArray getAllExternalOrganizationsWithoutContacts() throws Exception {
		JSONArray jsonRet = new JSONArray();
		List<CTSExternalOrganization> listExternalOrganzations = CTSExternalOrganization.getAllExternalOrganizations();
		for (CTSExternalOrganization extOrg : listExternalOrganzations) {
			jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(extOrg)));
		}
		return jsonRet;
	}
	
	
	public static JSONArray getAllExternalOrganizationsWithoutContacts(String filter) throws Exception {
		JSONArray jsonRet = new JSONArray();
		List<CTSExternalOrganization> listExternalOrganzations = CTSExternalOrganization.getAllExternalOrganizations(filter);
		for (CTSExternalOrganization extOrg : listExternalOrganzations) {
			jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(extOrg)));
		}
		return jsonRet;
	}

	public static JSONArray getAllOrganizations() throws Exception {
		JSONArray jsonRet = new JSONArray();
		List<CTSExternalOrganization> listExternalOrganzations = CTSExternalOrganization.getAllExternalOrganizations();
		for (CTSExternalOrganization extOrg : listExternalOrganzations) {
			jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(extOrg)));
		}
		List<RoleAPI> listRoles = RoleOrg.getRolesList();
		for (RoleAPI role : listRoles) {
			jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(role)));
		}
		return jsonRet;
	}

	public static JSONArray getAllOrganizationsAndContacts() throws Exception
	{
		JSONArray jsonRet = new JSONArray();
		List<RoleAPI> listRoles =  RoleOrg.getRolesList();
		for(RoleAPI role: listRoles)
		{
			jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(role)));
			for(UserAPI user: role.getUsersRole())
			{
				jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(user, String.valueOf(role.getRole().getRoleID()))));
			} 
		}
		return jsonRet;
	}
	
	public static JSONArray getAllInternalOrganizations() throws Exception
	{
		JSONArray jsonRet = new JSONArray();
		List<RoleAPI> listRoles =  RoleOrg.getRolesList();
		for(RoleAPI role: listRoles)
		{
			jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(role)));
		}
		return jsonRet;
	}

//	public static JSONArray getAllOrganizationsAndContactsBySendingRules(String filter) throws Exception {
//		CTSCService ctscService = null;
//		DBUtil dbUtil = null;
//		DBUtil dbUtil2 = null;
//		DBUtil dbUtil3 = null;
//		ResultSet rs = null;
//		ResultSet rs2 = null;
//		ResultSet rs3 = null;
//		JSONArray jsonRet = null;
//		String department = "";
//		boolean parentGroup = true;
//		String UserRoleVariable = "";
//		String isSender = "";
//		String sqlQuery = "";
//		String sqlQueryFilter = "";
//		String parentRoleId = "";
//		String roleId = "";
//		String fullNameAr = "";
//		String receivingDep = "";
//		try {
//			ctscService = (CTSCService) clsStaticData.getService("ctsc");
//			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
//			String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
//			dbUtil = new DBUtil();
//			jsonRet = new JSONArray();
//			if (checkUserHasSendingRules()) {
//				department = CurrentESSession.getUserCode();
//				UserRoleVariable = "1";
//			} else {
//				department = CurrentCTSPreferences.getUserDepartement();
//				UserRoleVariable = "-1";
//			}
//			isSender = CurrentESSession.getAttributeString("cts_user_is_sender", "false");
//			if ("true".equals(isSender)) {
//				sqlQuery =
//						"select subtbl.*, csr.DESCRIPTION_AR FULL_NAME_AR, csrP.dkey PARENT_ROLE_ID  from ("+
//						"SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,  SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE FROM "+schema+".CTS_SEND_RULES SR INNER JOIN "+schema+".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME WHERE SEND_DEPART_NAME IN ('"
//								+ department + "') AND " + "FLAG_RECEIVE" + " = 0 AND " + "SEND_ORG_ID" + " <> "
//								+ UserRoleVariable + " UNION " + "SELECT  SR." + "DKEY" + " AS ROLEORGID, SR."
//								+ "REC_DEPART_NAME" + ", " + " SR." + "REC_ORG_ID" + ", SR." + "REC_DEPART_ID" + ", SR."
//								+ "REC_DEPART_NAME" + " AS PARENT_ROLE" + " FROM " + schema + ".CTS_SEND_RULES" + " SR"
//								+ " WHERE " + "SEND_DEPART_NAME" + " IN ('" + department + "') AND " + "FLAG_RECEIVE"
//								+ " = 0 " + "AND SR." + "REC_ORG_NAME" + " ='-1' AND " + "SEND_ORG_ID" + " <> "
//								+ UserRoleVariable + " UNION " + "SELECT RO." + "DKEY" + " AS ROLEORGID, SR."
//								+ "REC_DEPART_NAME" + ", " + " SR." + "REC_ORG_ID" + ", SR." + "REC_DEPART_ID" + ", RO."
//								+ "PARENT_ROLE" + " FROM " + schema + ".CTS_SEND_RULES" + " SR INNER JOIN " + schema + ".CTS_ROLE_ORG"
//								+ " RO ON RO." + "ROLE_NAME" + " = SR." + "REC_DEPART_NAME" + " WHERE RO." + "ROLE_NAME"
//								+ " IN ('" + department + "')  AND " + "SEND_ORG_ID" + " <> " + UserRoleVariable+
//								" ) subtbl left join "+schemaportal+".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+schemaportal+".CSROLE csr  " + 
//								"where csr.DKEY = subtbl.REC_DEPART_ID";
//			} else {
//				sqlQuery = "select subtbl.*, csr.DESCRIPTION_AR FULL_NAME_AR, csrP.dkey PARENT_ROLE_ID  from ("+
//								"SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,  SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE FROM "+schema+".CTS_SEND_RULES SR INNER JOIN "+schema+".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME WHERE SEND_DEPART_NAME IN ('"
//								+ department + "') AND " + "REC_DEPART_NAME" + " IN ('" + department + "') AND "
//								+ "FLAG_RECEIVE" + " = 0 AND " + "SEND_ORG_ID" + " <> " + UserRoleVariable+
//								" ) subtbl left join "+schemaportal+".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+schemaportal+".CSROLE csr  " + 
//								"where csr.DKEY = subtbl.REC_DEPART_ID";
//			}
//			if(!filter.isEmpty()) {
//				sqlQueryFilter = " and (upper(csr.DESCRIPTION_AR) like upper('%"+filter+"%') "
//						+ "or (upper(csr.NAME) like upper('%"+filter+"%') and LENGTH(csr.NAME)>5)"
//						+ "or upper(csr.DESCRIPTION) like upper('%"+filter+"%') or upper(csr.ROLE_NUMBER) like upper('%"+filter+"%')) ";
//			}
//			
//			rs = dbUtil.execQuery(sqlQuery + sqlQueryFilter);
//			
//			dbUtil3   = new DBUtil();
//			String sqlUserRole = "SELECT u.dkey USERKEY, u.USERCODE, " + 
//					"  u.FIRSTNAME_AR||' '|| u.LASTNAME_AR FULL_NAME_AR, " + 
//					"  u.FIRSTNAME||' '|| u.LASTNAME FULL_NAME_EN, " + 
//					"  ur.STRUC_RECEIVER, " + 
//					"  ur.STRUC_SENDER, " + 
//					"  ur.PRIVACY, " + 
//					"  ur.ROLEKEY " + 
//					"FROM "+dbUtil3.getDBShema()+".CSUSERROLES ur, "+dbUtil3.getDBShema()+".CSUSER u " + 
//					//"WHERE ur.USERKEY = u.dkey and ur.active = 'true' and ur.rolekey in (select REC_DEPART_ID from ("+sqlQuery+"))";
//			"WHERE ur.USERKEY = u.dkey and ur.active = 'true' and ur.rolekey in (select REC_DEPART_ID from ("+sqlQuery+"))  and ur.rolekey = "+CurrentESSession.getAttributeString("ctsDepartmentID", "");
//			if(!filter.isEmpty()) {
//				sqlUserRole += " and (upper(u.USERCODE) like upper('%"+filter+"%') "
//						+ "or upper(u.LASTNAME) like upper('%"+filter+"%') "
//						+ "or upper(u.LASTNAME_AR) like upper('%"+filter+"%') "
//						+ "or upper(u.FIRSTNAME) like upper('%"+filter+"%') "
//						+ "or upper(u.FIRSTNAME_AR) like upper('%"+filter+"%')) ";
//			}
//			
//			DBUtil.close(dbUtil3);
//			
//			dbUtil3 = new DBUtil(ctscService.getDBName());
//			rs3 = dbUtil3.execQuery(sqlUserRole); 
//			
//			while (rs.next()) {
//				receivingDep = rs.getString("REC_DEPART_NAME");
//				if (rs.getString("REC_ORG_ID").equalsIgnoreCase("-1")) {
//					if (parentGroup) {
//						jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(new CTSGroups(), "parentgroup")));
//					}
//					parentGroup = false;
//					String groupId = rs.getString("REC_DEPART_ID");
//					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(new CTSGroups(groupId), "group")));
//				} else {
//					parentRoleId = rs.getString("PARENT_ROLE_ID");
//					roleId = rs.getString("REC_DEPART_ID");
//					fullNameAr = rs.getString("FULL_NAME_AR");
//					RoleAPI roleRec = new RoleAPI(Long.valueOf(roleId));
//					String roleNumber = roleRec.getRole().getSuppField("ROLE_NUMBER");
//					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(roleId, receivingDep, fullNameAr , parentRoleId, "false", roleNumber)));
//				}
//			}
//			while (rs3.next()) {
//				if(rs3.getString("USERCODE")!="admin" && rs3.getString("USERCODE")!="guest") {
//					jsonRet.put(CTSUtilities.getJsonObjectData(
//							new CTSTransferEntity(rs3)));
//				}
//			}
//
//			dbUtil2 = new DBUtil(ctscService.getDBName());
//			String sqlQuery2 = "select subtbl.*, csr.DESCRIPTION_AR FULL_NAME_AR, csrP.dkey PARENT_ROLE_ID,csr.dkey ROLEKEY   from ("
//					+ "SELECT * from "+schema+".CTS_ROLE_ORG WHERE ROLE_NAME NOT IN (select REC_DEPART_NAME from ("+sqlQuery+"))"+
//					" ) subtbl left join "+schemaportal+".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+schemaportal+".CSROLE csr  " + 
//					"where csr.name = subtbl.ROLE_NAME and subtbl.ROLE_NAME <> 'CTS_ROLE'";
//			
//			rs2 = dbUtil2.execQuery(sqlQuery2);
//			while (rs2.next()) {
//				parentRoleId = rs2.getString("PARENT_ROLE_ID");
//				roleId = rs2.getString("ROLEKEY");
//				fullNameAr = rs2.getString("FULL_NAME_AR");
//				receivingDep = rs2.getString("ROLE_NAME");
//				RoleAPI roleRec = new RoleAPI(receivingDep);
//				String roleNumber = roleRec.getRole().getSuppField("ROLE_NUMBER");
//				jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(roleId, receivingDep, fullNameAr , parentRoleId, "true", roleNumber)));
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		} finally {
//			DBUtil.close(dbUtil);
//			DBUtil.close(dbUtil2);
//			DBUtil.close(dbUtil3);
//			DBUtil.closeRS(rs);
//			DBUtil.closeRS(rs2);
//			DBUtil.closeRS(rs3);
//		}
//		return jsonRet;
//	}
	
	public static JSONArray getAllOrganizationsWithAgenciesReports(String filter) throws Exception {

		CTSCService ctscService = null;
		DBUtil dbUtil = null;
	 
		ResultSet rs = null;
 		JSONArray jsonRet = null;

		String parentRoleId = "";
		String roleId = "";
		String fullNameAr = "";
		String receivingDep = "";
		String branchId ="";
		try {
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String dportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		String user_id=	CurrentESSession.getAttributeString("userkey", "");
			dbUtil = new DBUtil();
			jsonRet = new JSONArray();
			 
 			 
			 String    query ="select r.dkey,r.name,r.DESCRIPTION,r.BRANCH_ID  from "+dportal+".Csuserroles  us join "+dportal+".Csrole   r  on r.DKEY = us.ROLEKEY where  us.USERKEY ="+user_id;
			 if(!filter.isEmpty()) {
				 query += " and (upper(r.dkey) like upper('%"+filter+"%') "
  							+ "or upper(r.name) like upper('%"+filter+"%') "
							+ "or upper(r.DESCRIPTION) like upper('%"+filter+"%')) ";
				}
			
			rs = dbUtil.execQuery(query);
			while (rs.next()) {
 				roleId = rs.getString("dkey");
				fullNameAr = rs.getString("DESCRIPTION");
 				String roleNumber =  rs.getString("name");
 				branchId =  rs.getString("BRANCH_ID");
				jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(roleId, receivingDep, fullNameAr , parentRoleId, "false", roleNumber,branchId)));
			}
 			
			 
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
 			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
 		}
		return jsonRet;
	
	}

	public static JSONArray getAllOrganizationsWithAgenciesReportsAmanat(String filter) throws Exception {
		CTSCService ctscService = null;
		DBUtil dbUtil = null;
		ResultSet rs = null;
		JSONArray jsonRet = null;
		String parentRoleId = "";
		String roleId = "";
		String fullNameAr = "";
		String receivingDep = "";
		try {
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String dportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			String user_id = CurrentESSession.getAttributeString("userkey", "");
			String branch_id = CurrentESSession.getAttributeString("branch_id", "");
			dbUtil = new DBUtil();
			jsonRet = new JSONArray();
			String query = "select r.dkey,r.name,r.DESCRIPTION ,r.BRANCH_ID from  " + dportal + ".Csrole   r   where  r.BRANCH_ID ="
					+ branch_id;
			if (!filter.isEmpty()) {
				query += " and (upper(r.dkey) like upper('%" + filter + "%') " + "or upper(r.name) like upper('%"
						+ filter + "%') " + "or upper(r.DESCRIPTION) like upper('%" + filter + "%')) ";
			}
			rs = dbUtil.execQuery(query);
			while (rs.next()) {
				roleId = rs.getString("dkey");
				fullNameAr = rs.getString("DESCRIPTION");
				String roleNumber = rs.getString("name");
				String branchId =  rs.getString("BRANCH_ID");
				jsonRet.put(CTSUtilities.getJsonObjectData(
						new CTSTransferEntity(roleId, receivingDep, fullNameAr, parentRoleId, "false", roleNumber,branchId)));
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		return jsonRet;
	}
	
	public static JSONArray getAllOrganizationsAndContactsBySendingRules(String filter) throws Exception 
	{
		
		CTSCService ctscService = null;
		DBUtil dbUtil = null;
		DBUtil dbUtil3 = null;
		ResultSet rs = null;
		ResultSet rs3 = null;
		JSONArray jsonRet = null;
		String department = "";
		boolean parentGroup = true;
		String UserRoleVariable = "";
		String isSender = "";
		String sqlQuery = "";
		String sqlQueryFilter = "";
		String parentRoleId = "";
		String roleId = "";
		String fullNameAr = "";
		String receivingDep = "";
		String isSendAllEmp = "" ;
		String branchId ="";
		
		try {
			
			isSendAllEmp =	(String) CurrentESSession.getAttribute("cts_send_all_emp");
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			dbUtil = new DBUtil();
			jsonRet = new JSONArray();

			if (checkUserHasSendingRules()) {
				department = CurrentESSession.getUserCode();
				UserRoleVariable = "1";
			} else {
				department = CurrentCTSPreferences.getUserDepartement();
				UserRoleVariable = "-1";
			}
			isSender = CurrentESSession.getAttributeString("cts_user_is_sender", "");
			if ("true".equals(isSender)) {
			sqlQuery = "SELECT  RO.DKEY ROLEORGID, RO.ROLE_NAME ROLE_NAME, CSR.DESCRIPTION_AR ||'/' ||LB.BRANCH_NAME FULL_NAME_AR ,CSR.BRANCH_ID, RO.PARENT_ROLE PARENT_ROLE , "
					+ " CSR2.DKEY PARENT_ROLE_ID ,  NVL(SR.REC_DEPART_ID , CSR.DKEY) REC_DEPART_ID , NVL(SR.REC_DEPART_NAME , CSR.NAME) REC_DEPART_NAME , NVL2(SR.REC_DEPART_NAME, 'false' , 'true') DISABLE "
					+ " ,NVL(RO3.NODES , 0)NODES  FROM " + schema
					+ ".CTS_ROLE_ORG RO INNER JOIN "+schemaportal+ ".CSROLE CSR ON (RO.ROLE_NAME = CSR.NAME and ro.IS_DISABLE='false') INNER JOIN "+schema+".CTS_LOOKUP_BRANCH LB ON(CSR.BRANCH_ID = LB.BRANCH_ID) "
					+ "LEFT JOIN "+schemaportal+ ".CSROLE CSR2 ON(RO.PARENT_ROLE = CSR2.NAME) " + "INNER JOIN " + schema
					+ ".CTS_SEND_RULES SR ON(SR.REC_DEPART_NAME = CSR.NAME AND SR.SEND_DEPART_NAME = '" + department
					+ "')" + " LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM  " + schema
					+ ".CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 ON(RO3.ROLE_NAME = RO.ROLE_NAME) "
					+ " WHERE RO.ROLE_NAME LIKE '%" + filter + "%' OR CSR.DESCRIPTION_AR LIKE N'%" + filter
					+ "%'  ORDER BY length(RO.ROLE_NAME) ";
			}else
			{
				sqlQuery = "select subtbl.*, csr.DESCRIPTION_AR ||'/' ||  LB.BRANCH_NAME  FULL_NAME_AR,LB.BRANCH_ID, csrP.dkey PARENT_ROLE_ID  from ("+
						"SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,  SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE FROM "+schema+".CTS_SEND_RULES SR INNER JOIN "+schema+".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME WHERE SEND_DEPART_NAME IN ('"
						+ department + "') AND " + "REC_DEPART_NAME" + " IN ('" + department + "') AND "
						+ "FLAG_RECEIVE" + " = 0 AND " + "SEND_ORG_ID" + " <> " + UserRoleVariable+
						" ) subtbl left join "+schemaportal+".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+schemaportal+".CSROLE csr  "
								+ " INNER JOIN "+schema+".CTS_LOOKUP_BRANCH LB ON (csr.BRANCH_ID = LB.BRANCH_ID) " + 
						"where csr.DKEY = subtbl.REC_DEPART_ID";
				
			}
			// System.out.println("CTSTransferEntity - getAllOrganizationsAndContactsBySendingRules - 01-Execution : "+java.util.Calendar.getInstance().getTimeInMillis());
			rs = dbUtil.execQuery(sqlQuery);
			
			String sqlUserRole = "";
			
			if(isSendAllEmp != null && "true".equalsIgnoreCase(isSendAllEmp)){
				
				sqlUserRole = " SELECT u.dkey USERKEY, u.USERCODE USERCODE,   u.FIRSTNAME_AR||' '|| u.LASTNAME_AR FULL_NAME_AR,   ur.STRUC_RECEIVER STRUC_RECEIVER,   ur.STRUC_SENDER STRUC_SENDER,   ur.PRIVACY PRIVACY,   ur.ROLEKEY ROLEKEY , CR.DESCRIPTION_AR ROLE_NAME "
						+ " FROM "+schemaportal+ ".CSUSERROLES ur, "+schemaportal+ ".CSUSER u , "+schemaportal+ ".CSROLE CR WHERE ur.USERKEY = u.dkey and ur.ROLEKEY = CR.DKEY and ur.active = 'true' "
						+ " and ur.rolekey in (select REC_DEPART_ID from (select subtbl.*, csr.DESCRIPTION_AR FULL_NAME_AR, csrP.dkey PARENT_ROLE_ID   "
						+ " from (SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,  SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE "
						+ " FROM " + schema + ".CTS_SEND_RULES SR INNER JOIN " + schema
						+ ".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME WHERE SEND_DEPART_NAME = '" + department + "' AND FLAG_RECEIVE = 0 AND SEND_ORG_ID <> -1 UNION SELECT  SR.DKEY AS ROLEORGID, SR.REC_DEPART_NAME, "
						+ " SR.REC_ORG_ID, SR.REC_DEPART_ID, SR.REC_DEPART_NAME AS PARENT_ROLE FROM " + schema
						+ ".CTS_SEND_RULES SR WHERE SEND_DEPART_NAME IN ( SELECT REC_DEPART_NAME FROM " + schema + ".CTS_SEND_RULES WHERE SEND_DEPART_NAME = '" + department + "' )  "
						+ " AND FLAG_RECEIVE = 0 AND SR.REC_ORG_NAME ='-1' AND SEND_ORG_ID <> -1 UNION SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,   "
						+ " SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE FROM " + schema
						+ ".CTS_SEND_RULES SR INNER JOIN " + schema
						+ ".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME " + " WHERE RO.ROLE_NAME = '" + department + "'  AND SEND_ORG_ID <> -1 ) subtbl left join "+schemaportal+ ".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+schemaportal+ ".CSROLE csr  "
						+ "  where csr.DKEY = subtbl.REC_DEPART_ID)) AND (u.FIRSTNAME_AR LIKE '%"
						+ filter + "%' OR u.LASTNAME_AR LIKE '%" + filter + "%') ORDER BY u.dkey DESC ";
				

			}else{
			 
				sqlUserRole = " SELECT u.dkey USERKEY, u.USERCODE USERCODE,   u.FIRSTNAME_AR||' '|| u.LASTNAME_AR FULL_NAME_AR,   ur.STRUC_RECEIVER STRUC_RECEIVER,   ur.STRUC_SENDER STRUC_SENDER,   ur.PRIVACY PRIVACY,   ur.ROLEKEY ROLEKEY, CR.DESCRIPTION_AR ROLE_NAME  "
					+ " FROM "+schemaportal+ ".CSUSERROLES ur, "+schemaportal+ ".CSUSER u, "+schemaportal+ ".CSROLE CR  WHERE ur.USERKEY = u.dkey and ur.ROLEKEY = CR.DKEY and ur.active = 'true'  "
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
					+ department
					+ "')  AND SEND_ORG_ID <> -1 ) subtbl left join "+schemaportal+ ".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+schemaportal+ ".CSROLE csr  "
					+ "  where csr.DKEY = subtbl.REC_DEPART_ID))  and ur.rolekey = "
					+ CurrentESSession.getAttributeString("ctsDepartmentID", "") + " AND (u.FIRSTNAME_AR LIKE '%"
					+ filter + "%' OR u.LASTNAME_AR LIKE '%" + filter + "%') ORDER BY u.dkey DESC ";

			}
			dbUtil3 = new DBUtil(ctscService.getDBName());

			rs3 = dbUtil3.execQuery(sqlUserRole);

			while (rs.next()) {
				receivingDep = rs.getString("REC_DEPART_NAME");
				parentRoleId = rs.getString("PARENT_ROLE_ID");
				roleId = rs.getString("REC_DEPART_ID");
				fullNameAr = rs.getString("FULL_NAME_AR");
				RoleAPI roleRec = new RoleAPI(Long.valueOf(roleId));
				String roleNumber = roleRec.getRole().getSuppField("ROLE_NUMBER");
				branchId = rs.getString("BRANCH_ID");
				jsonRet.put(CTSUtilities.getJsonObjectData(
						new CTSTransferEntity(roleId, receivingDep, fullNameAr, parentRoleId, "false", roleNumber,branchId)));

			}
			
			while (rs3.next()) {
				if (rs3.getString("USERCODE") != "admin" && rs3.getString("USERCODE") != "guest") {
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(rs3)));
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.closeRS(rs3);
			DBUtil.close(dbUtil);
			DBUtil.close(dbUtil3);
		}

		return jsonRet;
	}
	
	public static JSONArray getAllOrganizationsAndContactsBySendingRules(String filter,String fromWhere,String transferIds,boolean deptsOnly) throws Exception 
	{
		
		CTSCService ctscService = null;
		DBUtil dbUtil = null;
		DBUtil dbUtil3 = null;
		DBUtil dbUtil4 = null;
		ResultSet rs = null;
		ResultSet rs3 = null;
		ResultSet rs4 = null;
		JSONArray jsonRet = null;
		String department = "";
		String ISEXTERNAL = "";
		int department_id = 0;
		boolean parentGroup = true;
		String UserRoleVariable = "";
		String isSender = "";
		String sqlQuery = "";
		String sqlQueryFilter = "";
		String parentRoleId = "";
		String roleId = "";
		String fullNameAr = "";
		String receivingDep = "";
		String isSendAllEmp = "" ;
		String branchId ="";
		String langStr = CurrentESSession.getAttribute("ctsUserLanguageForm")+"";
		
		// TODO Check if draft, then show recipients based on routing table 
		
		try {
			
			
			
			 if( (filter.toUpperCase().contains("FROM") && filter.toUpperCase().contains("SELECT")) || (filter.toUpperCase().contains("WHERE")&& filter.toUpperCase().contains("AND"))
 					||	 (filter.toUpperCase().contains("WHERE") && filter.toUpperCase().contains("=")) || (filter.toUpperCase().contains("AND") && filter.toUpperCase().contains("=")) 
 					|| filter.toUpperCase().contains("UPDATE") || filter.toUpperCase().contains("DELETE"))
 				 {
 					 
 						throw new Exception();
 					
 				 }
			
			
			
			if( fromWhere.trim().equalsIgnoreCase("Search") && transferIds !=  null  &&  !transferIds.trim().equalsIgnoreCase("")){
			try{
				 FolderTransfer folderTransfer = new FolderTransfer().getFolderTransferFromTrans(transferIds);
				  department    = folderTransfer.getStringAttribute("TRANSFER_TO_DEPT", "");
				  ISEXTERNAL    = folderTransfer.getStringAttribute("ISEXTERNAL", "");
			}catch (Exception e) {
				e.printStackTrace();
			}
			}
			isSendAllEmp =	(String) CurrentESSession.getAttribute("cts_send_all_emp");
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			dbUtil = new DBUtil();
			jsonRet = new JSONArray();

			if (checkUserHasSendingRules()) {
				department = CurrentESSession.getUserCode();
				UserRoleVariable = "1";
			} else {
				if( !(ISEXTERNAL == null || ISEXTERNAL == "0") || department ==  null || department.trim().equalsIgnoreCase("")){
					department = CurrentCTSPreferences.getUserDepartement();

				}
 				UserRoleVariable = "-1";
			}
			  
				RoleAPI rapi = new RoleAPI(department);
				if(rapi!=null  && rapi.getRole() != null ){
				department_id =(int) rapi.getRole().getRoleID();
				}
			 
			isSender = CurrentESSession.getAttributeString("cts_user_is_sender", "");
			if ("true".equals(isSender)) { 
				if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
					sqlQuery = "SELECT TOP 30 RO.DKEY ROLEORGID, RO.ROLE_NAME ROLE_NAME, CONCAT(CSR.DESCRIPTION"+langStr+", '/', LB.BRANCH_NAME) as FULL_NAME_AR ,CSR.BRANCH_ID, RO.PARENT_ROLE PARENT_ROLE , "
							+ " CSR2.DKEY PARENT_ROLE_ID ,  ISNULL(SR.REC_DEPART_ID , CSR.DKEY) REC_DEPART_ID , ISNULL(SR.REC_DEPART_NAME , CSR.NAME) REC_DEPART_NAME , "
							+ " case when SR.REC_DEPART_NAME is null then 'false' else 'true' end as DISABLE "
							+ " ,0 NODES,CSR.ROLE_NUMBER  FROM " + schema
							+ ".CTS_ROLE_ORG RO INNER JOIN "+schemaportal+ ".CSROLE CSR ON (RO.ROLE_NAME = CSR.NAME and ro.IS_DISABLE='false') INNER JOIN "+schema+".CTS_LOOKUP_BRANCH LB ON(CSR.BRANCH_ID = LB.BRANCH_ID) "
							+ "LEFT JOIN "+schemaportal+ ".CSROLE CSR2 ON(RO.PARENT_ROLE = CSR2.NAME) " + "INNER JOIN " + schema
							+ ".CTS_SEND_RULES SR ON(SR.REC_DEPART_NAME = CSR.NAME AND SR.SEND_DEPART_NAME = '" + department
							+ "')  WHERE ( RO.ROLE_NAME LIKE '%" + filter + "%' OR CSR.DESCRIPTION"+langStr+" LIKE N'%" + filter + "%' OR CSR.CODE LIKE N'%" + filter + "%' ) ";
				}else {
					sqlQuery = "SELECT  RO.DKEY ROLEORGID, RO.ROLE_NAME ROLE_NAME, CSR.DESCRIPTION"+langStr+" ||'/' ||LB.BRANCH_NAME FULL_NAME_AR ,CSR.BRANCH_ID, RO.PARENT_ROLE PARENT_ROLE , "
							+ " CSR2.DKEY PARENT_ROLE_ID ,  NVL(SR.REC_DEPART_ID , CSR.DKEY) REC_DEPART_ID , NVL(SR.REC_DEPART_NAME , CSR.NAME) REC_DEPART_NAME , NVL2(SR.REC_DEPART_NAME, 'false' , 'true') DISABLE "
							+ " ,0 NODES,CSR.ROLE_NUMBER  FROM " + schema
							+ ".CTS_ROLE_ORG RO INNER JOIN "+schemaportal+ ".CSROLE CSR ON (RO.ROLE_NAME = CSR.NAME and ro.IS_DISABLE='false') INNER JOIN "+schema+".CTS_LOOKUP_BRANCH LB ON(CSR.BRANCH_ID = LB.BRANCH_ID) "
							+ "LEFT JOIN "+schemaportal+ ".CSROLE CSR2 ON(RO.PARENT_ROLE = CSR2.NAME) " + "INNER JOIN " + schema
							+ ".CTS_SEND_RULES SR ON(SR.REC_DEPART_NAME = CSR.NAME AND SR.SEND_DEPART_NAME = '" + department
							+ "')  WHERE ( RO.ROLE_NAME LIKE '%" + filter + "%' OR CSR.DESCRIPTION"+langStr+" LIKE N'%" + filter + "%' OR CSR.CODE LIKE N'%" + filter + "%' ) "
							+ " AND rownum < 30  ";
				}
			}else
			{
				if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
	                sqlQuery = "select CR.DKEY AS REC_DEPART_ID , CR.NAME AS REC_DEPART_NAME , cro.DKEY AS ROLEORGID ,"
	                + " '1' AS REC_ORG_ID ,cro.PARENT_ROLE AS PARENT_ROLE , CR.DESCRIPTION"+langStr+"  AS FULL_NAME_AR ,CR.BRANCH_ID AS BRANCH_ID , cro.PARENT_ROLE AS PARENT_ROLE_ID ,CR.ROLE_NUMBER "
	                + "from "+schemaportal+".CSROLE cr  , "+schema+".CTS_ROLE_ORG cro "
            		+ " where CR.NAME = CRO.ROLE_NAME AND (CR.NAME LIKE '%"+filter+"%' OR CR.DESCRIPTION"+langStr+" LIKE N'%"+filter+"%' OR CR.CODE like N'%"+filter+"%') "
    				+ " AND CR.NAME='"+department+"' ";
				}else {
					sqlQuery = "select CR.DKEY AS REC_DEPART_ID , CR.NAME AS REC_DEPART_NAME , cro.DKEY AS ROLEORGID ,"
					+ " '1' AS REC_ORG_ID ,cro.PARENT_ROLE AS PARENT_ROLE , CR.DESCRIPTION"+langStr+"  AS FULL_NAME_AR ,CR.BRANCH_ID AS BRANCH_ID , cro.PARENT_ROLE AS PARENT_ROLE_ID ,CR.ROLE_NUMBER "
					+ "from "+schemaportal+".CSROLE cr  , "+schema+".CTS_ROLE_ORG cro "
					+ " where CR.NAME = CRO.ROLE_NAME AND (CR.NAME LIKE '%"+filter+"%' OR CR.DESCRIPTION"+langStr+" LIKE N'%"+filter+"%' OR CR.CODE like N'%"+filter+"%') "
					+ " AND CR.NAME='"+department+"' AND rownum < 30 ";
				}
			}
			
			
			//Temporary method
			/*if( 1 == 1)
			{
				boolean enable = false;
				boolean allow = false;
				boolean permitted = false;
				boolean accessible = false;
				String departmentId = CurrentESSession.getAttributeString("ctsDepartmentID", "");
				if("86".equals(departmentId))
				{
					enable = true;
				}
				if("250".equals(departmentId) || "86".equals(departmentId) ||  "14674".equals(departmentId) || "14686".equals(departmentId) || "14779".equals(departmentId))
				{
					allow = true;
				}
				if("250".equals(departmentId) || "14621".equals(departmentId) ||  "14674".equals(departmentId) || "86".equals(departmentId) || "80".equals(departmentId))
				{
					permitted = true;
				}
				
				if("250".equals(departmentId) || "14621".equals(departmentId) ||  "14779".equals(departmentId) || "86".equals(departmentId) || "14624".equals(departmentId))
				{
					accessible = true;
				}
				
				if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
					sqlQuery = "select top 30 CR.DKEY AS REC_DEPART_ID , CR.NAME AS REC_DEPART_NAME , cro.DKEY AS ROLEORGID ,"
			                + " '1' AS REC_ORG_ID ,cro.PARENT_ROLE AS PARENT_ROLE , CR.DESCRIPTION_AR  AS FULL_NAME_AR ,CR.BRANCH_ID AS BRANCH_ID , cro.PARENT_ROLE AS PARENT_ROLE_ID ,CR.ROLE_NUMBER "
			                + "from "+schemaportal+".CSROLE cr  , "+schema+".CTS_ROLE_ORG cro where CR.NAME = CRO.ROLE_NAME AND (CR.NAME LIKE '%"+filter+"%' OR CR.DESCRIPTION_AR LIKE N'%"+filter+"%') AND CR.IS_ACTIVE = 1";
				}
				else {
					sqlQuery = "select * from (select CR.DKEY AS REC_DEPART_ID , CR.NAME AS REC_DEPART_NAME , cro.DKEY AS ROLEORGID ,"
			                + " '1' AS REC_ORG_ID ,cro.PARENT_ROLE AS PARENT_ROLE , CR.DESCRIPTION_AR  AS FULL_NAME_AR ,CR.BRANCH_ID AS BRANCH_ID , cro.PARENT_ROLE AS PARENT_ROLE_ID ,CR.ROLE_NUMBER "
			                + "from "+schemaportal+".CSROLE cr  , "+schema+".CTS_ROLE_ORG cro where CR.NAME = CRO.ROLE_NAME AND (CR.NAME LIKE '%"+filter+"%' OR CR.DESCRIPTION_AR LIKE N'%"+filter+"%') AND CR.IS_ACTIVE = 1";
				}
				  if(!enable)
				 {
					 sqlQuery += " AND CR.DKEY != 250 ";
				 }
				 if(!allow)
				 {
					 sqlQuery += " AND CR.DKEY != 14621 ";
				 }
				 if(!permitted)
				 {
					 sqlQuery += " AND CR.DKEY != 14779 ";
				 }
				 if(!accessible)
				 {
					 sqlQuery += " AND CR.DKEY != 14674 ";
				 }
				 if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
					 sqlQuery += " AND CR.NAME !='CTS_ROLE' ORDER BY LEN(cr.name)";
				 }
				 else {
					 sqlQuery += " AND CR.NAME !='CTS_ROLE' ORDER BY length(cr.name)) where rownum < 30 ";
				 }
			}*/
			
			
			
			// System.out.println("CTSTransferEntity - getAllOrganizationsAndContactsBySendingRules - 02-Execution : "+java.util.Calendar.getInstance().getTimeInMillis());
			rs = dbUtil.execQuery(sqlQuery);
			
			while (rs.next()) {
				receivingDep = rs.getString("REC_DEPART_NAME");
				parentRoleId = rs.getString("PARENT_ROLE_ID");
				roleId = rs.getString("REC_DEPART_ID");
				fullNameAr = rs.getString("FULL_NAME_AR");
				branchId = rs.getString("BRANCH_ID");
				//RoleAPI roleRec = new RoleAPI(Long.valueOf(roleId));
				String roleNumber = rs.getString("ROLE_NUMBER");//roleRec.getRole().getSuppField("ROLE_NUMBER");
				jsonRet.put(CTSUtilities.getJsonObjectData(
						new CTSTransferEntity(roleId, receivingDep, fullNameAr, parentRoleId, "false", roleNumber,branchId)));

			}
			
			if(!deptsOnly){
			String sqlUserRole = "";
			
			if(isSendAllEmp != null && "true".equalsIgnoreCase(isSendAllEmp)){
				if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
					sqlUserRole = " SELECT top 30 u.dkey USERKEY, u.USERCODE USERCODE,   CONCAT(u.FIRSTNAME_AR, ' ', u.LASTNAME_AR) FULL_NAME_AR,   ur.STRUC_RECEIVER STRUC_RECEIVER,   ur.STRUC_SENDER STRUC_SENDER,   ur.PRIVACY PRIVACY,   ur.ROLEKEY ROLEKEY , CR.DESCRIPTION"+langStr+" ROLE_NAME "
							+ " FROM "+schemaportal+ ".CSUSERROLES ur, "+schemaportal+ ".CSUSER u , "+schemaportal+ ".CSROLE CR WHERE ur.USERKEY = u.dkey and ur.ROLEKEY = CR.DKEY and (ur.active = 'true' OR ur.active = '1') "
							+ " and ur.rolekey in (select REC_DEPART_ID from (select subtbl.*, csr.DESCRIPTION"+langStr+" FULL_NAME_AR, csrP.dkey PARENT_ROLE_ID   "
							+ " from (SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,  SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE "
							+ " FROM " + schema + ".CTS_SEND_RULES SR INNER JOIN " + schema
							+ ".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME WHERE SEND_DEPART_NAME = '" + department + "' AND FLAG_RECEIVE = 0 AND SEND_ORG_ID <> -1 UNION SELECT  SR.DKEY AS ROLEORGID, SR.REC_DEPART_NAME, "
							+ " SR.REC_ORG_ID, SR.REC_DEPART_ID, SR.REC_DEPART_NAME AS PARENT_ROLE FROM " + schema
							+ ".CTS_SEND_RULES SR WHERE SEND_DEPART_NAME IN ( SELECT REC_DEPART_NAME FROM " + schema + ".CTS_SEND_RULES WHERE SEND_DEPART_NAME = '" + department + "' )  "
							+ " AND FLAG_RECEIVE = 0 AND SR.REC_ORG_NAME ='-1' AND SEND_ORG_ID <> -1 UNION SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,   "
							+ " SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE FROM " + schema
							+ ".CTS_SEND_RULES SR INNER JOIN " + schema
							+ ".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME " + " WHERE RO.ROLE_NAME = '" + department + "'  AND SEND_ORG_ID <> -1 ) subtbl left join "+schemaportal+ ".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+schemaportal+ ".CSROLE csr  "
							+ "  where csr.DKEY = subtbl.REC_DEPART_ID) TMP ) AND (u.FIRSTNAME_AR LIKE '%"+ filter + "%' OR u.USERCODE LIKE '%"
							+ filter + "%' OR u.LASTNAME_AR LIKE '%" + filter + "%' OR u.FIRSTNAME LIKE '%" + filter.toLowerCase() +"%' OR u.LASTNAME LIKE '%" + filter.toLowerCase() + "%'"
							+ " OR replace(CONCAT(u.FIRSTNAME_AR, u.LASTNAME_AR), ' ', '') LIKE '%"+filter.replaceAll(" ", "") +"%' OR replace(LOWER(CONCAT(u.FIRSTNAME||u.LASTNAME)), ' ', '') LIKE '%"+filter.replaceAll(" ", "").toLowerCase() +"%')";
				}
				else {
					sqlUserRole = " SELECT u.dkey USERKEY, u.USERCODE USERCODE,   u.FIRSTNAME_AR||' '|| u.LASTNAME_AR FULL_NAME_AR,   ur.STRUC_RECEIVER STRUC_RECEIVER,   ur.STRUC_SENDER STRUC_SENDER,   ur.PRIVACY PRIVACY,   ur.ROLEKEY ROLEKEY , CR.DESCRIPTION"+langStr+" ROLE_NAME "
							+ " FROM "+schemaportal+ ".CSUSERROLES ur, "+schemaportal+ ".CSUSER u , "+schemaportal+ ".CSROLE CR WHERE ur.USERKEY = u.dkey and ur.ROLEKEY = CR.DKEY and (ur.active = 'true' OR ur.active = '1') "
							+ " and ur.rolekey in (select REC_DEPART_ID from (select subtbl.*, csr.DESCRIPTION"+langStr+" FULL_NAME_AR, csrP.dkey PARENT_ROLE_ID   "
							+ " from (SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,  SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE "
							+ " FROM " + schema + ".CTS_SEND_RULES SR INNER JOIN " + schema
							+ ".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME WHERE SEND_DEPART_NAME = '" + department + "' AND FLAG_RECEIVE = 0 AND SEND_ORG_ID <> -1 UNION SELECT  SR.DKEY AS ROLEORGID, SR.REC_DEPART_NAME, "
							+ " SR.REC_ORG_ID, SR.REC_DEPART_ID, SR.REC_DEPART_NAME AS PARENT_ROLE FROM " + schema
							+ ".CTS_SEND_RULES SR WHERE SEND_DEPART_NAME IN ( SELECT REC_DEPART_NAME FROM " + schema + ".CTS_SEND_RULES WHERE SEND_DEPART_NAME = '" + department + "' )  "
							+ " AND FLAG_RECEIVE = 0 AND SR.REC_ORG_NAME ='-1' AND SEND_ORG_ID <> -1 UNION SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,   "
							+ " SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE FROM " + schema
							+ ".CTS_SEND_RULES SR INNER JOIN " + schema
							+ ".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME " + " WHERE RO.ROLE_NAME = '" + department + "'  AND SEND_ORG_ID <> -1 ) subtbl left join "+schemaportal+ ".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+schemaportal+ ".CSROLE csr  "
							+ "  where csr.DKEY = subtbl.REC_DEPART_ID)) AND (u.FIRSTNAME_AR LIKE '%"+ filter + "%' OR u.USERCODE LIKE '%"
							+ filter + "%' OR u.LASTNAME_AR LIKE '%" + filter + "%' OR u.FIRSTNAME LIKE '%" + filter.toLowerCase() +"%' OR u.LASTNAME LIKE '%" + filter.toLowerCase() + "%'"
							+ " OR replace (u.FIRSTNAME_AR||u.LASTNAME_AR, ' ', '') LIKE '%"+filter.replaceAll(" ", "") +"%' OR replace (LOWER(u.FIRSTNAME||u.LASTNAME), ' ', '') LIKE '%"+filter.replaceAll(" ", "").toLowerCase() +"%') AND rownum < 30 ";
				}

			}else{
				
				if ("true".equals(isSender)) {
					if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
						sqlUserRole = " SELECT top 30 u.dkey USERKEY, u.USERCODE USERCODE, CONCAT(u.FIRSTNAME_AR, ' ', u.LASTNAME_AR) FULL_NAME_AR,   ur.STRUC_RECEIVER STRUC_RECEIVER,   ur.STRUC_SENDER STRUC_SENDER,   ur.PRIVACY PRIVACY,   ur.ROLEKEY ROLEKEY, CR.DESCRIPTION"+langStr+" ROLE_NAME  "
								+ " FROM "+schemaportal+ ".CSUSERROLES ur, "+schemaportal+ ".CSUSER u, "+schemaportal+ ".CSROLE CR  WHERE ur.USERKEY = u.dkey and ur.ROLEKEY = CR.DKEY and (ur.active = 'true' OR ur.active = '1')  "
								+ " and ur.rolekey in (select REC_DEPART_ID from (select subtbl.*, csr.DESCRIPTION"+langStr+" FULL_NAME_AR, csrP.dkey PARENT_ROLE_ID   "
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
								+ department
								+ "')  AND SEND_ORG_ID <> -1 ) subtbl left join "+schemaportal+ ".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+schemaportal+ ".CSROLE csr  "
								+ "  where csr.DKEY = subtbl.REC_DEPART_ID) TMP )  and ur.rolekey = "
								+ department_id + " AND (u.FIRSTNAME_AR LIKE '%"+ filter + "%' OR u.USERCODE LIKE '%"
								+ filter + "%' OR u.LASTNAME_AR LIKE '%" + filter + "%' OR u.FIRSTNAME LIKE '%" + filter.toLowerCase() +"%' OR u.LASTNAME LIKE '%" + filter.toLowerCase() + "%'"
								+ " OR replace(CONCAT(u.FIRSTNAME_AR,u.LASTNAME_AR), ' ', '') LIKE '%"+filter.replaceAll(" ", "") +"%' OR replace(LOWER(CONCAT(u.FIRSTNAME,u.LASTNAME)), ' ', '') LIKE '%"+filter.replaceAll(" ", "").toLowerCase() +"%')";
					}
					else {
						sqlUserRole = " SELECT u.dkey USERKEY, u.USERCODE USERCODE,   u.FIRSTNAME_AR||' '|| u.LASTNAME_AR FULL_NAME_AR,   ur.STRUC_RECEIVER STRUC_RECEIVER,   ur.STRUC_SENDER STRUC_SENDER,   ur.PRIVACY PRIVACY,   ur.ROLEKEY ROLEKEY, CR.DESCRIPTION"+langStr+" ROLE_NAME  "
								+ " FROM "+schemaportal+ ".CSUSERROLES ur, "+schemaportal+ ".CSUSER u, "+schemaportal+ ".CSROLE CR  WHERE ur.USERKEY = u.dkey and ur.ROLEKEY = CR.DKEY and (ur.active = 'true' OR ur.active = '1')  "
								+ " and ur.rolekey in (select REC_DEPART_ID from (select subtbl.*, csr.DESCRIPTION"+langStr+" FULL_NAME_AR, csrP.dkey PARENT_ROLE_ID   "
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
								+ department
								+ "')  AND SEND_ORG_ID <> -1 ) subtbl left join "+schemaportal+ ".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+schemaportal+ ".CSROLE csr  "
								+ "  where csr.DKEY = subtbl.REC_DEPART_ID))  and ur.rolekey = "
								+ department_id + " AND (u.FIRSTNAME_AR LIKE '%"+ filter + "%' OR u.USERCODE LIKE '%"
								+ filter + "%' OR u.LASTNAME_AR LIKE '%" + filter + "%' OR u.FIRSTNAME LIKE '%" + filter.toLowerCase() +"%' OR u.LASTNAME LIKE '%" + filter.toLowerCase() + "%'"
								+ " OR replace (u.FIRSTNAME_AR||u.LASTNAME_AR, ' ', '') LIKE '%"+filter.replaceAll(" ", "") +"%' OR replace (LOWER(u.FIRSTNAME||u.LASTNAME), ' ', '') LIKE '%"+filter.replaceAll(" ", "").toLowerCase() +"%') AND rownum < 30 ";
					}
				}
				else {
					if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
	                    sqlUserRole = "select top 30 cu.dkey as userkey , cu.usercode as usercode , CONCAT(cu.FIRSTNAME_AR, ' ', cu.LASTNAME_AR) as  FULL_NAME_AR,"
			                    +" cr.struc_receiver , cr.struc_sender , cr.privacy , cr.rolekey  ,(select cl.DESCRIPTION"+langStr+"  from "+schemaportal+".csrole cl where cl.dkey = cr.rolekey)as role_name "
			                    +" from "+schemaportal+".csuser cu , "+schemaportal+".csuserroles cr  where cu.dkey = cr.userkey and (cu.FIRSTNAME_AR LIKE '%"+ filter + "%' OR cu.USERCODE LIKE '%"
								+ filter + "%' OR cu.LASTNAME_AR LIKE '%" + filter + "%' OR cu.FIRSTNAME LIKE '%" + filter.toLowerCase() +"%' OR cu.LASTNAME LIKE '%" + filter.toLowerCase() + "%'"
								+ " OR replace(CONCAT(cu.FIRSTNAME_AR, cu.LASTNAME_AR), ' ', '') LIKE '%"+filter.replaceAll(" ", "") +"%' OR replace(LOWER(CONCAT(cu.FIRSTNAME, cu.LASTNAME)), ' ', '') LIKE '%"+filter.replaceAll(" ", "").toLowerCase() +"%')  and cr.ROLEKEY = "+rapi.getRole().getRoleID();
					}else {
						sqlUserRole = "select cu.dkey as userkey , cu.usercode as usercode , cu.FIRSTNAME_AR || ' ' || cu.LASTNAME_AR as  FULL_NAME_AR,"
			                    +" cr.struc_receiver , cr.struc_sender , cr.privacy , cr.rolekey  ,(select cl.DESCRIPTION"+langStr+"  from "+schemaportal+".csrole cl where cl.dkey = cr.rolekey)as role_name "
			                    +" from "+schemaportal+".csuser cu , "+schemaportal+".csuserroles cr  where cu.dkey = cr.userkey and (cu.FIRSTNAME_AR LIKE '%"+ filter + "%' OR cu.USERCODE LIKE '%"
								+ filter + "%' OR cu.LASTNAME_AR LIKE '%" + filter + "%' OR cu.FIRSTNAME LIKE '%" + filter.toLowerCase() +"%' OR cu.LASTNAME LIKE '%" + filter.toLowerCase() + "%'"
								+ " OR replace(cu.FIRSTNAME_AR || cu.LASTNAME_AR, ' ', '') LIKE '%"+filter.replaceAll(" ", "") +"%' "
								+ " OR replace(LOWER(cu.FIRSTNAME || cu.LASTNAME), ' ', '') LIKE '%"+filter.replaceAll(" ", "").toLowerCase() +"%')  "
								+ " and cr.ROLEKEY = "+rapi.getRole().getRoleID() + " AND rownum < 30 ";
					}
	            }
				
				
				

			}
			dbUtil3 = new DBUtil(ctscService.getDBName());

			rs3 = dbUtil3.execQuery(sqlUserRole);

			
			
			while (rs3.next()) {
				if (rs3.getString("USERCODE") != "admin" && rs3.getString("USERCODE") != "guest") {
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(rs3)));
				}
			}
			
			dbUtil4 = new DBUtil(ctscService.getDBName());

			String groupQuery="Select GROUP_ID  From CTS_GROUP_DETAILS_V Where user_code= '"+CurrentESSession.getUserCode()+"'"
					+ " and (GROUP_NAME LIKE '%" + filter + "%'  OR GROUP_NAME_AR LIKE '%" + filter + "%' OR GROUP_NAME_EN LIKE '%" + filter + "%' )  group by group_id";
			rs4 = dbUtil4.execQuery(groupQuery);
			

			while (rs4.next()) {
				parentGroup = false;
				String groupId = rs4.getString("GROUP_ID");
				jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(new CTSGroups(groupId), "group")));
			}
			
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(dbUtil);
			DBUtil.close(dbUtil3);
			DBUtil.close(dbUtil4);
			DBUtil.closeRS(rs);
			DBUtil.closeRS(rs3);
			DBUtil.closeRS(rs4);
		}

		return jsonRet;
	}
	
	public static String getQueryforAllInternalDeptsBySendingRules(String filter) throws Exception 
	{
		
		CTSCService ctscService = null;
	
	
		String department = "";
		String ISEXTERNAL = "";
		
		String UserRoleVariable = "";
		String isSender = "";
		String sqlQuery = "";
		String descriptionLang = "AR".equals(CurrentESSession.getAttributeString("language1", "AR")+"")?"DESCRIPTION_AR":"DESCRIPTION";
	
		try {
		
			
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			

			if (checkUserHasSendingRules()) {
				department = CurrentESSession.getUserCode();
				UserRoleVariable = "1";
			} else {
				if( !(ISEXTERNAL == null || ISEXTERNAL == "0") || department ==  null || department.trim().equalsIgnoreCase("")){
					department = CurrentCTSPreferences.getUserDepartement();

				}
 				UserRoleVariable = "-1";
			}
			  
			
			isSender = CurrentESSession.getAttributeString("cts_user_is_sender", "");
			if ("true".equals(isSender)) {
				if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
					sqlQuery = "SELECT  ISNULL(SR.REC_DEPART_ID , CSR.DKEY) rtrnfld,CONCAT(CSR."+descriptionLang+", '/', LB.BRANCH_NAME) srcfld   FROM " + schema
							+ ".CTS_ROLE_ORG RO INNER JOIN "+schemaportal+ ".CSROLE CSR ON (RO.ROLE_NAME = CSR.NAME and ro.IS_DISABLE='false') INNER JOIN "+schema+".CTS_LOOKUP_BRANCH LB ON(CSR.BRANCH_ID = LB.BRANCH_ID) "
							+ "LEFT JOIN "+schemaportal+ ".CSROLE CSR2 ON(RO.PARENT_ROLE = CSR2.NAME) " + "INNER JOIN " + schema
							+ ".CTS_SEND_RULES SR ON(SR.REC_DEPART_NAME = CSR.NAME AND SR.SEND_DEPART_NAME = '" + department
							+ "')" + " LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM  " + schema
							+ ".CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 ON(RO3.ROLE_NAME = RO.ROLE_NAME) "
							+ " WHERE RO.ROLE_NAME LIKE '%" + filter + "%' OR CSR."+descriptionLang+" LIKE N'%" + filter
							+ "%' OR LB.BRANCH_NAME  like '%"+filter+"%'  ORDER BY LEN(RO.ROLE_NAME) ";
				}
				else {
					sqlQuery = "SELECT  NVL(SR.REC_DEPART_ID , CSR.DKEY) rtrnfld,CSR."+descriptionLang+" ||'/' ||LB.BRANCH_NAME srcfld   FROM " + schema
							+ ".CTS_ROLE_ORG RO INNER JOIN "+schemaportal+ ".CSROLE CSR ON (RO.ROLE_NAME = CSR.NAME and ro.IS_DISABLE='false') INNER JOIN "+schema+".CTS_LOOKUP_BRANCH LB ON(CSR.BRANCH_ID = LB.BRANCH_ID) "
							+ "LEFT JOIN "+schemaportal+ ".CSROLE CSR2 ON(RO.PARENT_ROLE = CSR2.NAME) " + "INNER JOIN " + schema
							+ ".CTS_SEND_RULES SR ON(SR.REC_DEPART_NAME = CSR.NAME AND SR.SEND_DEPART_NAME = '" + department
							+ "')" + " LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM  " + schema
							+ ".CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 ON(RO3.ROLE_NAME = RO.ROLE_NAME) "
							+ " WHERE RO.ROLE_NAME LIKE '%" + filter + "%' OR CSR."+descriptionLang+" LIKE N'%" + filter
							+ "%' OR LB.BRANCH_NAME  like '%"+filter+"%'  ORDER BY length(RO.ROLE_NAME) ";
				}
			}else
			{
				if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
					sqlQuery = "select subtbl.*, CONCAT(csr."+descriptionLang+", '/', LB.BRANCH_NAME) srcfld,csr.BRANCH_ID, csrP.dkey PARENT_ROLE_ID  from ("+
							"SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,  SR.REC_ORG_ID, SR.REC_DEPART_ID, SR.REC_DEPART_ID rtrnfld, RO.PARENT_ROLE FROM "+schema+".CTS_SEND_RULES SR INNER JOIN "+schema+".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME WHERE SEND_DEPART_NAME IN ('"
							+ department + "') AND " + "REC_DEPART_NAME" + " IN ('" + department + "') AND "
							+ "FLAG_RECEIVE" + " = 0 AND " + "SEND_ORG_ID" + " <> " + UserRoleVariable+
							" ) subtbl left join "+schemaportal+".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+schemaportal+".CSROLE csr  "
									+ " INNER JOIN "+schema+".CTS_LOOKUP_BRANCH LB ON (csr.BRANCH_ID = LB.BRANCH_ID) " + 
							"where csr.DKEY = subtbl.REC_DEPART_ID";
				}
				else {
					sqlQuery = "select subtbl.*, csr."+descriptionLang+" ||'/' ||  LB.BRANCH_NAME  srcfld,csr.BRANCH_ID, csrP.dkey PARENT_ROLE_ID  from ("+
							"SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,  SR.REC_ORG_ID, SR.REC_DEPART_ID, SR.REC_DEPART_ID rtrnfld, RO.PARENT_ROLE FROM "+schema+".CTS_SEND_RULES SR INNER JOIN "+schema+".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME WHERE SEND_DEPART_NAME IN ('"
							+ department + "') AND " + "REC_DEPART_NAME" + " IN ('" + department + "') AND "
							+ "FLAG_RECEIVE" + " = 0 AND " + "SEND_ORG_ID" + " <> " + UserRoleVariable+
							" ) subtbl left join "+schemaportal+".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+schemaportal+".CSROLE csr  "
									+ " INNER JOIN "+schema+".CTS_LOOKUP_BRANCH LB ON (csr.BRANCH_ID = LB.BRANCH_ID) " + 
							"where csr.DKEY = subtbl.REC_DEPART_ID";
				}
				
			}
			// System.out.println("CTSTransferEntity - getQueryforAllInternalDeptsBySendingRules - Execution :	"+java.util.Calendar.getInstance().getTimeInMillis());
			
			
			
			
		} catch (Exception e) {
			e.printStackTrace();
		} 
		

		return sqlQuery;
	}
	
	
	public static JSONArray getAllOrganizationsAndContactsBySendingRules(String filter,String showContacts) throws Exception 
	{
		
		CTSCService ctscService = null;
		DBUtil dbUtil = null;
		DBUtil dbUtil3 = null;
		ResultSet rs = null;
		ResultSet rs3 = null;
		JSONArray jsonRet = null;
		String department = "";
		boolean parentGroup = true;
		String UserRoleVariable = "";
		String isSender = "";
		String sqlQuery = "";
		String sqlQueryFilter = "";
		String parentRoleId = "";
		String roleId = "";
		String fullNameAr = "";
		String receivingDep = "";
		String isSendAllEmp = "" ;
		String branchId="";
		
		try {
			
			isSendAllEmp =	(String) CurrentESSession.getAttribute("cts_send_all_emp");
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			String descriptionLang = "AR".equals(CurrentESSession.getAttributeString("language1", "AR")+"")?"DESCRIPTION_AR":"DESCRIPTION";

			dbUtil = new DBUtil();
			jsonRet = new JSONArray();

			if (checkUserHasSendingRules()) {
				department = CurrentESSession.getUserCode();
				UserRoleVariable = "1";
			} else {
				department = CurrentCTSPreferences.getUserDepartement();
				UserRoleVariable = "-1";
			}
			isSender = CurrentESSession.getAttributeString("cts_user_is_sender", "");
			if ("true".equals(isSender)) {
			sqlQuery = "SELECT  RO.DKEY ROLEORGID, RO.ROLE_NAME ROLE_NAME, CSR."+descriptionLang+" FULL_NAME_AR , RO.PARENT_ROLE PARENT_ROLE , "
					+ " CSR2.DKEY PARENT_ROLE_ID ,  NVL(SR.REC_DEPART_ID , CSR.DKEY) REC_DEPART_ID , NVL(SR.REC_DEPART_NAME , CSR.NAME) REC_DEPART_NAME , NVL2(SR.REC_DEPART_NAME, 'false' , 'true') DISABLE "
					+ " ,NVL(RO3.NODES , 0)NODES  FROM " + schema
					+ ".CTS_ROLE_ORG RO INNER JOIN "+schemaportal+ ".CSROLE CSR ON (RO.ROLE_NAME = CSR.NAME) "
					+ "LEFT JOIN "+schemaportal+ ".CSROLE CSR2 ON(RO.PARENT_ROLE = CSR2.NAME) " + "INNER JOIN " + schema
					+ ".CTS_SEND_RULES SR ON(SR.REC_DEPART_NAME = CSR.NAME AND SR.SEND_DEPART_NAME = '" + department
					+ "')" + " LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM  " + schema
					+ ".CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 ON(RO3.ROLE_NAME = RO.ROLE_NAME) "
					+ " WHERE ROWNUM <= 60 AND RO.ROLE_NAME LIKE '%" + filter + "%' OR CSR."+descriptionLang+" LIKE N'%" + filter
					+ "%'  ORDER BY length(RO.ROLE_NAME) ";
			}else
			{
				sqlQuery = "select subtbl.*, csr."+descriptionLang+" FULL_NAME_AR, csrP.dkey PARENT_ROLE_ID  from ("+
						"SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,  SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE FROM "+schema+".CTS_SEND_RULES SR INNER JOIN "+schema+".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME WHERE SEND_DEPART_NAME IN ('"
						+ department + "') AND " + "REC_DEPART_NAME" + " IN ('" + department + "') AND "
						+ "FLAG_RECEIVE" + " = 0 AND " + "SEND_ORG_ID" + " <> " + UserRoleVariable+
						" ) subtbl left join "+schemaportal+".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+schemaportal+".CSROLE csr  " + 
						"where csr.DKEY = subtbl.REC_DEPART_ID";
				
			}
			/// System.out.println("CTSTransferEntity - getAllOrganizationsAndContactsBySendingRules - 03-Execution ::	"+java.util.Calendar.getInstance().getTimeInMillis());
			rs = dbUtil.execQuery(sqlQuery);
			
			String sqlUserRole = "";
			while (rs.next()) {
				receivingDep = rs.getString("REC_DEPART_NAME");
				parentRoleId = rs.getString("PARENT_ROLE_ID");
				roleId = rs.getString("REC_DEPART_ID");
				fullNameAr = rs.getString("FULL_NAME_AR");
				RoleAPI roleRec = new RoleAPI(Long.valueOf(roleId));
				String roleNumber = roleRec.getRole().getSuppField("ROLE_NUMBER");
			    branchId = roleRec.getRole().getSuppField("BRANCH_ID");
				jsonRet.put(CTSUtilities.getJsonObjectData(
						new CTSTransferEntity(roleId, receivingDep, fullNameAr, parentRoleId, "false", roleNumber,branchId)));

			}
			
			if(!"false".equalsIgnoreCase(showContacts))
			{
				
			if(isSendAllEmp != null && "true".equalsIgnoreCase(isSendAllEmp )){
				
				sqlUserRole = " SELECT u.dkey USERKEY, u.USERCODE USERCODE,   u.FIRSTNAME_AR||' '|| u.LASTNAME_AR FULL_NAME_AR,   ur.STRUC_RECEIVER STRUC_RECEIVER,   ur.STRUC_SENDER STRUC_SENDER,   ur.PRIVACY PRIVACY,   ur.ROLEKEY ROLEKEY , CR.DESCRIPTION_AR ROLE_NAME "
						+ " FROM "+schemaportal+ ".CSUSERROLES ur, "+schemaportal+ ".CSUSER u , "+schemaportal+ ".CSROLE CR WHERE ur.USERKEY = u.dkey and ur.ROLEKEY = CR.DKEY and ur.active = 'true' "
						+ " and ur.rolekey in (select REC_DEPART_ID from (select subtbl.*, csr.DESCRIPTION_AR FULL_NAME_AR, csrP.dkey PARENT_ROLE_ID   "
						+ " from (SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,  SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE "
						+ " FROM " + schema + ".CTS_SEND_RULES SR INNER JOIN " + schema
						+ ".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME WHERE SEND_DEPART_NAME = '" + department + "' AND FLAG_RECEIVE = 0 AND SEND_ORG_ID <> -1 UNION SELECT  SR.DKEY AS ROLEORGID, SR.REC_DEPART_NAME, "
						+ " SR.REC_ORG_ID, SR.REC_DEPART_ID, SR.REC_DEPART_NAME AS PARENT_ROLE FROM " + schema
						+ ".CTS_SEND_RULES SR WHERE SEND_DEPART_NAME IN ( SELECT REC_DEPART_NAME FROM " + schema + ".CTS_SEND_RULES WHERE SEND_DEPART_NAME = '" + department + "' )  "
						+ " AND FLAG_RECEIVE = 0 AND SR.REC_ORG_NAME ='-1' AND SEND_ORG_ID <> -1 UNION SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,   "
						+ " SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE FROM " + schema
						+ ".CTS_SEND_RULES SR INNER JOIN " + schema
						+ ".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME " + " WHERE RO.ROLE_NAME = '" + department + "'  AND SEND_ORG_ID <> -1 ) subtbl left join "+schemaportal+ ".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+schemaportal+ ".CSROLE csr  "
						+ "  where csr.DKEY = subtbl.REC_DEPART_ID)) AND (u.FIRSTNAME_AR LIKE '%"
						+ filter + "%' OR u.LASTNAME_AR LIKE '%" + filter + "%') AND ROWNUM <= 60 ORDER BY u.dkey DESC ";
				

			}else{
			 
				sqlUserRole = " SELECT u.dkey USERKEY, u.USERCODE USERCODE,   u.FIRSTNAME_AR||' '|| u.LASTNAME_AR FULL_NAME_AR,   ur.STRUC_RECEIVER STRUC_RECEIVER,   ur.STRUC_SENDER STRUC_SENDER,   ur.PRIVACY PRIVACY,   ur.ROLEKEY ROLEKEY, CR.DESCRIPTION_AR ROLE_NAME  "
					+ " FROM "+schemaportal+ ".CSUSERROLES ur, "+schemaportal+ ".CSUSER u, "+schemaportal+ ".CSROLE CR WHERE ur.USERKEY = u.dkey and ur.ROLEKEY = CR.DKEY and ur.active = 'true' "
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
					+ department
					+ "')  AND SEND_ORG_ID <> -1 ) subtbl left join "+schemaportal+ ".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+schemaportal+ ".CSROLE csr  "
					+ "  where csr.DKEY = subtbl.REC_DEPART_ID))  and ur.rolekey = "
					+ CurrentESSession.getAttributeString("ctsDepartmentID", "") + " AND (u.FIRSTNAME_AR LIKE '%"
					+ filter + "%' OR u.LASTNAME_AR LIKE '%" + filter + "%') AND ROWNUM <= 60 ORDER BY u.dkey DESC ";

			}
			
			dbUtil3 = new DBUtil(ctscService.getDBName());

			rs3 = dbUtil3.execQuery(sqlUserRole);
			
			while (rs3.next()) {
				if (rs3.getString("USERCODE") != "admin" && rs3.getString("USERCODE") != "guest") {
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(rs3)));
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

		return jsonRet;
	}
	
	
	public static JSONArray getAllOrganizationsWithUser(String filter ,String department) throws Exception {
		CTSCService ctscService = null;
 		DBUtil dbUtil3 = null;
 		ResultSet rs3 = null;
		JSONArray jsonRet = null;
		 
		try {
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
   			jsonRet = new JSONArray();
		 
			 
			dbUtil3 = new DBUtil();
			String sqlUserRole = "SELECT ur.dkey USERROLESKEY, u.dkey USERKEY, u.USERCODE, " + 
					"  u.FIRSTNAME_AR||' '|| u.LASTNAME_AR FULL_NAME_AR, " + 
					"  u.FIRSTNAME||' '|| u.LASTNAME FULL_NAME_EN, " + 
					"  ur.STRUC_RECEIVER, " + 
					"  ur.STRUC_SENDER, " + 
					"  ur.PRIVACY, " + 
					"  ur.ROLEKEY, " + 
					"  r.description_ar as role_description ,'' as ROLE_NAME " +
					"FROM "+dbUtil3.getDBShema()+".CSUSERROLES ur, "+dbUtil3.getDBShema()+".CSUSER u, " + dbUtil3.getDBShema()+".CSROLE r " +
					"WHERE ur.USERKEY = u.dkey and ur.rolekey = r.dkey and r.name = '"+department+"' ";
			if(!filter.isEmpty()) {
				sqlUserRole += " and (upper(u.USERCODE) like upper('%"+filter+"%') "
						+ "or upper(u.LASTNAME) like upper('%"+filter+"%') "
						+ "or upper(u.LASTNAME_AR) like upper('%"+filter+"%') "
						+ "or upper(u.FIRSTNAME) like upper('%"+filter+"%') "
						+ "or upper(u.FIRSTNAME_AR) like upper('%"+filter+"%')) ";
			}
			
			//DBUtil.close(dbUtil3);
			
			dbUtil3 = new DBUtil(ctscService.getDBName());
			rs3 = dbUtil3.execQuery(sqlUserRole);
			
 			while (rs3.next()) {
				if(rs3.getString("USERCODE")!="admin" && rs3.getString("USERCODE")!="guest") {
					jsonRet.put(CTSUtilities.getJsonObjectData(
							new CTSTransferEntity(rs3)));
				}
			}
			
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
 			DBUtil.close(dbUtil3);
		
		}
		return jsonRet;
	}

	public static JSONArray getAllOrganizationsWithUserBranch(String filter ,String branchid) throws Exception {
		CTSCService ctscService = null;
 		DBUtil dbUtil3 = null;
 		ResultSet rs3 = null;
		JSONArray jsonRet = null;
		 
		try {
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
   			jsonRet = new JSONArray();
		 
			 String branchFilter =" 1=1 ";
			 
			 if(!branchid.equalsIgnoreCase("1")) {
				 branchFilter="u.BRANCH_ID = '"+branchid+"'";
			 }
			dbUtil3 = new DBUtil();
			String sqlUserRole = "SELECT  u.dkey USERKEY, u.USERCODE, " + 
					"  u.FIRSTNAME_AR||' '|| u.LASTNAME_AR FULL_NAME_AR, " + 
					"  u.FIRSTNAME||' '|| u.LASTNAME FULL_NAME_EN " +
					"FROM "+dbUtil3.getDBShema()+".CSUSER u "
							+ 
					"WHERE  "+branchFilter+" ";
			if(!filter.isEmpty()) {
				sqlUserRole += " and (upper(u.USERCODE) like upper('%"+filter+"%') "
						+ "or upper(u.LASTNAME) like upper('%"+filter+"%') "
						+ "or upper(u.LASTNAME_AR) like upper('%"+filter+"%') "
						+ "or upper(u.FIRSTNAME) like upper('%"+filter+"%') "
						+ "or upper(u.FIRSTNAME_AR) like upper('%"+filter+"%')) ";
			}
			
			//DBUtil.close(dbUtil3);
			
			dbUtil3 = new DBUtil(ctscService.getDBName());
			rs3 = dbUtil3.execQuery(sqlUserRole);
			
 			while (rs3.next()) {
				if(rs3.getString("USERCODE")!="admin" && rs3.getString("USERCODE")!="guest") {
					jsonRet.put(CTSUtilities.getJsonObjectData(
							new CTSTransferEntity(rs3,filter)));
				}
			}
			
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs3);
 			DBUtil.close(dbUtil3);
		
		}
		return jsonRet;
	}
	
	public static JSONArray getAllOrganizationsWithAgencies(String filter) throws Exception {
		CTSCService ctscService = null;
		DBUtil dbUtil = null;
		DBUtil dbUtil2 = null;
		DBUtil dbUtil3 = null;
		ResultSet rs = null;
		ResultSet rs2 = null;
		ResultSet rs3 = null;
		JSONArray jsonRet = null;
		String department = "";
		boolean parentGroup = true;
		String UserRoleVariable = "";
		String isSender = "";
		String sqlQuery = "";
		String sqlQueryFilter = "";
		String parentRoleId = "";
		String roleId = "";
		String fullNameAr = "";
		String receivingDep = "";
		String	branchId ="";
		try {
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String dportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			dbUtil = new DBUtil();
			jsonRet = new JSONArray();
			if (checkUserHasSendingRules()) {
				department = CurrentESSession.getUserCode();
				UserRoleVariable = "1";
			} else {
				department = CurrentCTSPreferences.getUserDepartement();
				UserRoleVariable = "-1";
			}
			isSender = CurrentESSession.getAttributeString("cts_user_is_sender", "false");
			if ("true".equals(isSender)) {
				sqlQuery =
						"select subtbl.*, nvl(agency.DESCRIPTION_AR, '') || ' - ' || csr.DESCRIPTION_AR as FULL_NAME_AR,LB.BRANCH_ID, csrP.dkey PARENT_ROLE_ID from ("+
								"SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,  SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE FROM "+schema+".CTS_SEND_RULES SR INNER JOIN "+schema+".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME WHERE SEND_DEPART_NAME IN ('"
								+ department + "') AND " + "FLAG_RECEIVE" + " = 0 AND " + "SEND_ORG_ID" + " <> "
								+ UserRoleVariable + " UNION " + "SELECT  SR." + "DKEY" + " AS ROLEORGID, SR."
								+ "REC_DEPART_NAME" + ", " + " SR." + "REC_ORG_ID" + ", SR." + "REC_DEPART_ID" + ", SR."
								+ "REC_DEPART_NAME" + " AS PARENT_ROLE" + " FROM " + schema + ".CTS_SEND_RULES" + " SR"
								+ " WHERE " + "SEND_DEPART_NAME" + " IN ('" + department + "') AND " + "FLAG_RECEIVE"
								+ " = 0 " + "AND SR." + "REC_ORG_NAME" + " ='-1' AND " + "SEND_ORG_ID" + " <> "
								+ UserRoleVariable + " UNION " + "SELECT RO." + "DKEY" + " AS ROLEORGID, SR."
								+ "REC_DEPART_NAME" + ", " + " SR." + "REC_ORG_ID" + ", SR." + "REC_DEPART_ID" + ", RO."
								+ "PARENT_ROLE" + " FROM " + schema + ".CTS_SEND_RULES" + " SR INNER JOIN " + schema + ".CTS_ROLE_ORG"
								+ " RO ON RO." + "ROLE_NAME" + " = SR." + "REC_DEPART_NAME" + " WHERE RO." + "ROLE_NAME"
								+ " IN ('" + department + "')  AND " + "SEND_ORG_ID" + " <> " + UserRoleVariable+
								" ) subtbl left join "+dportal+".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name INNER JOIN "+schema+".CTS_LOOKUP_BRANCH LB ON(csrP.BRANCH_ID = LB.BRANCH_ID)"
								+ " LEFT JOIN "+dportal+".CSROLE agency " + 
								" ON agency.name = csrP.agency_code"
								+ " , "+dportal+".CSROLE csr  " + 
								"where csr.DKEY = subtbl.REC_DEPART_ID";
			} else {
				sqlQuery = "select subtbl.*, csr.DESCRIPTION_AR FULL_NAME_AR, csrP.dkey PARENT_ROLE_ID  from ("+
						"SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,  SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE FROM "+schema+".CTS_SEND_RULES SR INNER JOIN "+schema+".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME WHERE SEND_DEPART_NAME IN ('"
						+ department + "') AND " + "REC_DEPART_NAME" + " IN ('" + department + "') AND "
						+ "FLAG_RECEIVE" + " = 0 AND " + "SEND_ORG_ID" + " <> " + UserRoleVariable+
						" ) subtbl left join "+dportal+".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+dportal+".CSROLE csr  " + 
						"where csr.DKEY = subtbl.REC_DEPART_ID";
			}
			if(!filter.isEmpty()) {
				sqlQueryFilter = " and (upper(csr.DESCRIPTION_AR) like upper('%"+filter+"%') "
						+ "or (upper(csr.NAME) like upper('%"+filter+"%') and LENGTH(csr.NAME)>5)"
						+ "or upper(csr.DESCRIPTION) like upper('%"+filter+"%') or upper(csr.ROLE_NUMBER) = upper('"+filter+"')) ";
			}

			
			rs = dbUtil.execQuery(sqlQuery + sqlQueryFilter);
			
			dbUtil3 = new DBUtil();
			String sqlUserRole = "SELECT ur.dkey USERROLESKEY, u.dkey USERKEY, u.USERCODE, " + 
					"  u.FIRSTNAME_AR||' '|| u.LASTNAME_AR FULL_NAME_AR, " + 
					"  u.FIRSTNAME||' '|| u.LASTNAME FULL_NAME_EN, " + 
					"  ur.STRUC_RECEIVER, " + 
					"  ur.STRUC_SENDER, " + 
					"  ur.PRIVACY, " + 
					"  ur.ROLEKEY, " + 
					"  r.description_ar as role_description  ,'' as ROLE_NAME  " + 
					"FROM "+dbUtil3.getDBShema()+".CSUSERROLES ur, "+dbUtil3.getDBShema()+".CSUSER u, " + dbUtil3.getDBShema()+".CSROLE r " +
					"WHERE ur.USERKEY = u.dkey and ur.rolekey = r.dkey and ur.active = 'true' and ur.rolekey in (select REC_DEPART_ID from ("+sqlQuery+"))";
			if(!filter.isEmpty()) {
				sqlUserRole += " and (upper(u.USERCODE) like upper('%"+filter+"%') "
						+ "or upper(u.LASTNAME) like upper('%"+filter+"%') "
						+ "or upper(u.LASTNAME_AR) like upper('%"+filter+"%') "
						+ "or upper(u.FIRSTNAME) like upper('%"+filter+"%') "
						+ "or upper(u.FIRSTNAME_AR) like upper('%"+filter+"%')) ";
			}
			
			
			
			//dbUtil3 = new DBUtil(ctscService.getDBName());
			rs3 = dbUtil3.execQuery(sqlUserRole);
			
			while (rs.next()) {
				receivingDep = rs.getString("REC_DEPART_NAME");
				if (rs.getString("REC_ORG_ID").equalsIgnoreCase("-1")) {
					if (parentGroup) {
						jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(new CTSGroups(), "parentgroup")));
					}
					parentGroup = false;
					String groupId = rs.getString("REC_DEPART_ID");
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(new CTSGroups(groupId), "group")));
				} else {
					parentRoleId = rs.getString("PARENT_ROLE_ID");
					roleId = rs.getString("REC_DEPART_ID");
					fullNameAr = rs.getString("FULL_NAME_AR");
					RoleAPI roleRec = new RoleAPI(Long.valueOf(roleId));
					String roleNumber = roleRec.getRole().getSuppField("ROLE_NUMBER");
				    branchId=rs.getString("BRANCH_ID");
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(roleId, receivingDep, fullNameAr , parentRoleId, "false", roleNumber,branchId)));
				}
			}
			while (rs3.next()) {
				if(rs3.getString("USERCODE")!="admin" && rs3.getString("USERCODE")!="guest") {
					jsonRet.put(CTSUtilities.getJsonObjectData(
							new CTSTransferEntity(rs3)));
				}
			}
			
			dbUtil2 = new DBUtil(ctscService.getDBName());
			String sqlQuery2 = "select subtbl.*, csr.DESCRIPTION_AR FULL_NAME_AR, csrP.dkey PARENT_ROLE_ID,csr.dkey,csr.branch_id ROLEKEY ,csr.BRANCH_ID  from ("
					+ "SELECT * from "+schema+".CTS_ROLE_ORG WHERE ROLE_NAME NOT IN (select REC_DEPART_NAME from ("+sqlQuery+"))"+
					" ) subtbl left join "+dportal+".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+dportal+".CSROLE csr  " + 
					"where csr.name = subtbl.ROLE_NAME and subtbl.ROLE_NAME <> 'CTS_ROLE'";
			rs2 = dbUtil2.execQuery(sqlQuery2);
			while (rs2.next()) {
				parentRoleId = rs2.getString("PARENT_ROLE_ID");
				roleId = rs2.getString("ROLEKEY");
				fullNameAr = rs2.getString("FULL_NAME_AR");
				receivingDep = rs2.getString("ROLE_NAME");
				branchId=rs2.getString("BRANCH_ID");
				RoleAPI roleRec = new RoleAPI(receivingDep);
				String roleNumber = roleRec.getRole().getSuppField("ROLE_NUMBER");
				jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(roleId, receivingDep, fullNameAr , parentRoleId, "true", roleNumber,branchId)));
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(dbUtil);
			DBUtil.close(dbUtil2);
			DBUtil.close(dbUtil3);
			DBUtil.closeRS(rs);
			DBUtil.closeRS(rs2);
			DBUtil.closeRS(rs3);
		}
		return jsonRet;
	}

	private static boolean checkUserHasSendingRules() {
		Boolean result = Boolean.valueOf(false);
		DBUtil dbUtil = null;
		CTSCService ctscService = null;
		ResultSet rs = null;
		try {
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			dbUtil = new DBUtil(ctscService.getDBName());
			String sql = "select count(1) depCount from CTS_SEND_RULES_LAN where SEND_ORG_ID = -1 AND SEND_DEPART_NAME = '"
					+ CurrentESSession.getUserCode() + "'";
			rs = dbUtil.execQuery(sql);
			while (rs.next()) {
				if (!rs.getString("depCount").equalsIgnoreCase("0")) {
					result = Boolean.valueOf(true);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(dbUtil);
			DBUtil.closeRS(rs);
		}
		return result.booleanValue();
	}

	public static List<String> getStructReceiversForStructure(String structId) throws Exception {
		String query = "";
		List<String> list = new ArrayList();
		DBUtil dbUtil = new DBUtil();
		ResultSet rs = null;
		try {
			query = "SELECT * from csuserroles where struc_receiver = 'true' and rolekey = " + structId;
			rs = dbUtil.execQuery(query);
			while (rs.next()) {
				list.add(rs.getString("USERKEY"));
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			dbUtil.close();
			DBUtil.closeRS(rs);
		}
		return list;
	}

	public static JSONArray getAllRoles() throws Exception {
		JSONArray jsonRet = new JSONArray();
		List<RoleAPI> listRoles = new UserAPI(CurrentESSession.getUserCode()).getRoles();
		for (RoleAPI role : listRoles) {
			jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(role)));
		}
		return jsonRet;
	}
	
	public static JSONArray getEntitiesFiltered(String internal, String filter) {
		  JSONArray jsonRet = null;
		  try {
		   if (!internal.equalsIgnoreCase("true")) {
		    jsonRet = getAllExternalOrganizationsWithoutContacts(filter);
		   } else {
		    jsonRet = getAllOrganizationsAndContactsBySendingRules(filter);
		   }
		  } catch (Exception e) {
		   e.printStackTrace();
		  }
		  return jsonRet;
		 }

	public static JSONArray getAllContacts() throws Exception {
		JSONArray jsonRet = new JSONArray();
		List<RoleAPI> listRoles = RoleOrg.getRolesList();
		Iterator localIterator2;
		for (Iterator localIterator1 = listRoles.iterator(); localIterator1.hasNext(); localIterator2.hasNext()) {
			RoleAPI role = (RoleAPI) localIterator1.next();

			localIterator2 = role.getUsersRole().iterator();
			if(localIterator2.hasNext())
			{
				UserAPI user = (UserAPI) localIterator2.next();
				jsonRet.put(CTSUtilities
						.getJsonObjectData(new CTSTransferEntity(user, String.valueOf(role.getRole().getRoleID()))));
			}
		}
		return jsonRet;
	}

	public static JSONArray getAllContactsWithoutCreator(String creatorId) throws Exception
	{
		JSONArray jsonRet = new JSONArray();
		List<RoleAPI> listRoles =  RoleOrg.getRolesList();
		for(RoleAPI role: listRoles)
		{
			for(UserAPI user: role.getUsersRole())
			{
				if(!String.valueOf(user.getUser().getUserID()).equalsIgnoreCase(creatorId)){
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(user, String.valueOf(role.getRole().getRoleID()))));
				}
			} 
		}
		return jsonRet;
	}

	public CTSTransferEntity(CTSExternalOrganization externalOrg) {
		this.Code = externalOrg.getStringAttribute("DKEY", "");
		this.roleNumber = externalOrg.getStringAttribute("DKEY", "");
		this.ForGrouping = null;
		this.FullName = externalOrg.getStringAttribute("ORG_NAME", "");
		this.FullNameAr = externalOrg.getStringAttribute("ORG_NAME_AR", "");
		if ((this.FullNameAr == null) || (this.FullNameAr.equalsIgnoreCase(""))) {
			this.FullNameAr = externalOrg.getStringAttribute("ORG_NAME", "");
		}
		this.GctId = externalOrg.getStringAttribute("DKEY", "");
		this.Id = externalOrg.getStringAttribute("DKEY", "");
		this.IsContact = "false";
		this.IsCustomStructure = null;
		this.IsDefaultSender = null;
		this.ParentId = null;
		this.PrivacyLevel = null;
		this.StructureReceiver = "false";
		this.StructureSender = "false";
	}

	public CTSTransferEntity(RoleAPI role) {
		this.Code = String.valueOf(role.getRole().getRoleID());
		this.ForGrouping = null;
		this.FullName = CTSUtilities.getRoleFullName("en", role.getRole());
		this.FullNameAr = CTSUtilities.getRoleFullName("ar", role.getRole());
		this.GctId = String.valueOf(role.getRole().getRoleID());
		this.Id = role.getRole().getRoleName();
		this.IsContact = "false";
		this.IsCustomStructure = null;
		this.IsDefaultSender = null;
		this.ParentId = null;
		this.PrivacyLevel = null;
		this.StructureReceiver = "false";
		this.StructureSender = "false";
		this.Type = "Role";
	}

	public static JSONArray getMultipleTransferEntities(String entitiesId) {
		JSONArray jsonRet = null;
		RoleAPI role = null;
		String[] listIds = null;
		try {
			jsonRet = new JSONArray();
			listIds = entitiesId.split(",");
			for (String id : listIds) {
				role = new RoleAPI(Long.valueOf(id).longValue());
				jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(role)));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRet;
	}

	public CTSTransferEntity(CTSGroups ctsGroup, String nodeType) {
		this.Code = " ";
		this.ForGrouping = "true";
		if (nodeType.equalsIgnoreCase("group")) {
			this.FullName = ctsGroup.getStringAttribute("GROUP_NAME_EN", ctsGroup.getStringAttribute("GROUP_NAME", ""));
			this.FullNameAr = ctsGroup.getStringAttribute("GROUP_NAME_AR",
					ctsGroup.getStringAttribute("GROUP_NAME", ""));
			this.GctId = ctsGroup.getStringAttribute("DKEY", "");
			this.Id = ctsGroup.getStringAttribute("DKEY", "");
			this.ParentId = "0012345";
		} else {
			this.FullName = clsStaticData.transKeyWord("Groups", "EN");
			this.FullNameAr = clsStaticData.transKeyWord("Groups", "AR");
			this.GctId = "0012345";
			this.Id = "0012345";
			this.ParentId = null;
		}
		this.IsContact = "false";
		this.IsCustomStructure = null;
		this.IsDefaultSender = null;
		this.PrivacyLevel = null;
		this.StructureReceiver = null;
		this.StructureSender = null;
		this.Type = "Group";
	}

	public CTSTransferEntity(CTSExternalUser ctsExternalUser, String parentId) {
		this.Code = " ";
		this.ForGrouping = null;
		this.FullName = ctsExternalUser.getFullNameEn();
		this.FullNameAr = ctsExternalUser.getFullNameAr();
		this.GctId = ctsExternalUser.getStringAttribute("DKEY", "");
		this.Id = ctsExternalUser.getStringAttribute("DKEY", "");
		this.IsContact = "true";
		this.IsCustomStructure = null;
		this.IsDefaultSender = null;
		this.ParentId = parentId;
		this.PrivacyLevel = null;
		this.StructureReceiver = null;
		this.StructureSender = null;
	}

	public CTSTransferEntity(UserAPI userAPI, String parentId) {
		DBUtil dbUtil = null;
		ResultSet rs = null;
		String structReceiver = "";
		String structSender = "";
		String privacyLevel = "";
		String id = "";
		try {
			dbUtil = new DBUtil();
			String strSQL = "SELECT * From CSUSERROLES WHERE USERKEY = "
					+ String.valueOf(userAPI.getUser().getUserID());
			id = String.valueOf(userAPI.getUser().getUserID());
			if (!parentId.isEmpty()) {
				strSQL = strSQL + " AND ROLEKEY = " + parentId;
				id = parentId + "_" + id;
			}
			rs = dbUtil.execQuery(strSQL);
			while (rs.next()) {
				structReceiver = rs.getString("STRUC_RECEIVER");
				structSender = rs.getString("STRUC_SENDER");
				privacyLevel = rs.getString("PRIVACY");
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		this.Code = String.valueOf(userAPI.getUser().getUserCode());
		this.ForGrouping = "false";
		this.FullName = CTSUtilities.getUserFullName("en", userAPI.getUser());
		this.FullNameAr = CTSUtilities.getUserFullName("ar", userAPI.getUser());
		this.GctId = String.valueOf(userAPI.getUser().getUserID());
		this.Id = id;
		this.IsContact = "true";
		this.IsCustomStructure = "false";
		this.IsDefaultSender = null;
		this.ParentId = parentId;
		this.PrivacyLevel = privacyLevel;
		this.StructureReceiver = structReceiver;
		this.StructureSender = structSender;
		this.Type = "User";
	}
	
	public CTSTransferEntity(ResultSet rs) throws SQLException {
		
		String parentId = rs.getString("ROLEKEY");
		String id = rs.getString("USERKEY");
		if (!parentId.isEmpty()) {
			id = parentId + "_" + id;
		}
		String roleName = rs.getString("ROLE_NAME");
		this.Code = rs.getString("USERCODE");
		this.ForGrouping = "false";
		this.FullName = rs.getString("FULL_NAME_AR");
		this.FullNameAr = rs.getString("FULL_NAME_AR");
	    this.GctId = rs.getString("USERKEY");
		this.Id = id;
		this.IsContact = "true";
		this.IsCustomStructure = "false";
		this.IsDefaultSender = null;
		this.ParentId = parentId;
		this.PrivacyLevel = rs.getString("PRIVACY");
		this.StructureReceiver = rs.getString("STRUC_RECEIVER");
		this.StructureSender = rs.getString("STRUC_SENDER");
		this.Type = "User";
		if(roleName != null){
			this.roleNumber = rs.getString("ROLE_NAME");
		}else{			
			this.roleNumber = CurrentESSession.getAttributeString("ctsDepartment_ar", "");
		}
		
	}
	
	

public CTSTransferEntity(ResultSet rs, String forUsersOnly) throws SQLException {
		
		String parentId = "";//rs.getString("ROLEKEY");
		String id = rs.getString("USERKEY");
		if (!parentId.isEmpty()) {
			id = parentId + "_" + id;
		}
		this.Code = rs.getString("USERCODE");
		this.ForGrouping = "false";
		this.FullName = rs.getString("FULL_NAME_EN");
		this.FullNameAr = rs.getString("FULL_NAME_AR");
//		this.GctId = rs.getString("USERROLESKEY");
		this.GctId = rs.getString("USERKEY");
		this.Id = id;
		this.IsContact = "true";
		this.IsCustomStructure = "false";
		this.IsDefaultSender = null;
		this.ParentId = parentId;
		//this.PrivacyLevel = rs.getString("PRIVACY");
	//	this.StructureReceiver = rs.getString("STRUC_RECEIVER");
	//	this.StructureSender = rs.getString("STRUC_SENDER");
		this.Type = "User";
	//	this.roleNumber = rs.getString("ROLE_DESCRIPTION");
	}
	public static JSONArray getReceivingSendingEntities(String from, String fromInternal, String toInternal) {
		String category = "";
		JSONArray jsonRet = null;
		try {
			category = CTSUtilities.getCategory(fromInternal, toInternal);
			if (CTSUtilities.isExternalOrg(from, category)) {
				jsonRet = getAllExternalOrganizationsWithoutContacts();
			} else {
				jsonRet = getAllOrganizationsAndContactsBySendingRules("");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRet;
	}

	public static JSONArray getSelectedOrganizations(String gctIds, String from, String category) {
		JSONArray jsonRet = null;
		CTSExternalOrganization extOrg = null;
		RoleAPI roleapi = null;
		try {
			jsonRet = new JSONArray();
			String[] ids = gctIds.split(",");
			if (CTSUtilities.isExternalOrg(from, category)) {
				for (int i = 0; i < ids.length; i++) {
					if (!ids[i].equalsIgnoreCase("")) {
						extOrg = new CTSExternalOrganization(ids[i]);
						jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(extOrg)));
					}
				}
			} else {
				for (int i = 0; i < ids.length; i++) {
					if (!ids[i].equalsIgnoreCase("")) {
						roleapi = new RoleAPI(Long.valueOf(ids[i]).longValue());
						jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(roleapi)));
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRet;
	}

	public static JSONArray getSelectedUsers(String gctIds, String from, String category) {
		JSONArray jsonRet = null;
		CTSExternalUser extUser = null;
		UserAPI userapi = null;
		try {
			jsonRet = new JSONArray();
			String[] ids = gctIds.split(",");
			if (CTSUtilities.isExternalOrg(from, category)) {
				for (int i = 0; i < ids.length; i++) {
					extUser = new CTSExternalUser(ids[i]);
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(extUser, "")));
				}
			} else {
				for (int i = 0; i < ids.length; i++) {
					try {
						userapi = new UserAPI(Long.valueOf(ids[i]).longValue());
					} catch (Exception e) {
						userapi = new UserAPI(ids[i]);
					}
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(userapi, "")));
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRet;
	}

	public static JSONObject getSelectedUser(String gctIds, String from, String category) {
		JSONObject jsonRet = null;
		CTSExternalUser extUser = null;
		UserAPI userapi = null;
		try {
			jsonRet = new JSONObject();
			if (CTSUtilities.isExternalOrg(from, category)) {
				extUser = new CTSExternalUser(gctIds);
				jsonRet = CTSUtilities.getJsonObjectData(new CTSTransferEntity(extUser, ""));
			} else {
				userapi = new UserAPI(Long.valueOf(gctIds).longValue());
				jsonRet = CTSUtilities.getJsonObjectData(new CTSTransferEntity(userapi, ""));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRet;
	}

	public static JSONObject getSelectedOrganization(String gctId, String from, String category) {
		JSONObject jsonRet = null;
		CTSExternalOrganization extOrg = null;
		RoleAPI roleapi = null;
		try {
			jsonRet = new JSONObject();
			if (CTSUtilities.isExternalOrg(from, category)) {
				extOrg = new CTSExternalOrganization(gctId);
				jsonRet = CTSUtilities.getJsonObjectData(new CTSTransferEntity(extOrg));
			} else {
				roleapi = new RoleAPI(Long.valueOf(gctId).longValue());
				jsonRet = CTSUtilities.getJsonObjectData(new CTSTransferEntity(roleapi));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRet;
	}

	public static JSONArray getDesignatedPersonsList(String structureGctId, String from, String category) {
		JSONArray jsonRet = null;
		RoleAPI roleapi = null;
		List<CTSExternalUser> extusers = null;
		try {
			jsonRet = new JSONArray();
			if (CTSUtilities.isExternalOrg(from, category)) {
				extusers = CTSExternalUser.getUsersOfOrganization(structureGctId);
				for (int i = 0; i < extusers.size(); i++) {
					jsonRet.put(CTSUtilities.getJsonObjectData(
							new CTSTransferEntity((CTSExternalUser) extusers.get(i), structureGctId)));
				}
			} else {
				roleapi = new RoleAPI(Long.valueOf(structureGctId).longValue());
				for (int i = 0; i < roleapi.getUsersRole().size(); i++) {
					jsonRet.put(CTSUtilities.getJsonObjectData(
							new CTSTransferEntity((UserAPI) roleapi.getUsersRole().get(i), structureGctId)));
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRet;
	}

	public static JSONArray getAllFavorites() throws Exception {
		JSONArray jsonRet = new JSONArray();
		List<FavoriteUserView> listFavorites = FavoriteUserView.getAllFavorites();
		for (int i = 0; i < listFavorites.size(); i++) {
			jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity((FavoriteUserView) listFavorites.get(i),
					((FavoriteUserView) listFavorites.get(i)).getStringAttribute("FAVORITE_TYPE", ""))));
		}
		return jsonRet;
	}

	public CTSTransferEntity(FavoriteUserView favUser, String entityType) throws Exception {
		UserAPI user = null;
		RoleAPI role = null;
		String entityName = favUser.getStringAttribute("FAVORITE_NAME", "");
		String entityFullname = "";
		String isGroup = "false";
		String gctId = "";
		String isContact = "";
		if (entityType.equalsIgnoreCase("user")) {
			user = new UserAPI(entityName);
			entityFullname = user.getUser().getUserFirstName();
			gctId = String.valueOf(user.getUser().getUserID());
			isContact = "true";
		} else if (entityType.equalsIgnoreCase("role")) {
			role = new RoleAPI(entityName);
			entityFullname = (role.getRole().getRoleDescr() == null) || (role.getRole().getRoleDescr().isEmpty())
					? role.getRole().getRoleName()
					: role.getRole().getRoleDescr();
			gctId = String.valueOf(role.getRole().getRoleID());
			isContact = "false";
		} else if (entityType.equalsIgnoreCase("group")) {
			gctId = new CTSGroups().getGroupId(entityName);
			CTSGroups group = new CTSGroups(gctId);
			entityFullname = favUser.getStringAttribute("FAVORITE_LABEL_EN", "");
			isContact = "false";
			isGroup = "true";
		}
		this.Code = null;
		this.ForGrouping = isGroup;
		this.FullName = entityFullname;
		this.FullNameAr = favUser.getStringAttribute("FAVORITE_LABEL_AR", "");
		this.GctId = gctId;
		this.Id = "";
		this.IsContact = isContact;
		this.IsCustomStructure = null;
		this.IsDefaultSender = null;
		this.ParentId = null;
		this.PrivacyLevel = null;
		this.StructureReceiver = null;
		this.StructureSender = null;
		this.Type = WordUtils.capitalize(entityType);
	}

	public CTSTransferEntity(RoleAPI role, String parentRole, String disabled) throws ESException {
		this.Code = String.valueOf(role.getRole().getRoleID());
		this.ForGrouping = null;
		this.FullName = CTSUtilities.getRoleFullName("en", role.getRole());
		this.FullNameAr = CTSUtilities.getRoleFullName("ar", role.getRole());
		this.GctId = String.valueOf(role.getRole().getRoleID());
		this.Id = role.getRole().getRoleName();
		this.IsContact = "false";
		this.IsCustomStructure = null;
		this.IsDefaultSender = null;
		if (parentRole != null) {
			this.ParentId = String.valueOf(new RoleAPI(parentRole).getRole().getRoleID());
		} else {
			this.ParentId = null;
		}
		this.PrivacyLevel = null;
		this.StructureReceiver = "false";
		this.StructureSender = "false";
		this.Type = "Role";
		this.Disabled = disabled;
	}
	
	public CTSTransferEntity(String roleId, String roleName, String fullNameAr, String parentRoleId, String disabled, String roleNumber , String branchId) throws ESException {
		this.Code = String.valueOf(roleId);
		this.ForGrouping = null;
		this.FullName = String.valueOf(roleName);
		this.FullNameAr = String.valueOf(fullNameAr);
		this.GctId = String.valueOf(roleId);
		this.Id = String.valueOf(roleName);
		this.IsContact = "false";
		this.IsCustomStructure = null;
		this.IsDefaultSender = null;
		if (parentRoleId != null) {
			this.ParentId = parentRoleId;
		} else {
			this.ParentId = null;
		}
		this.PrivacyLevel = null;
		this.StructureReceiver = "false";
		this.StructureSender = "false";
		this.Type = "Role";
		this.Disabled = disabled;
		this.roleNumber = roleNumber;
		this.branch_id=branchId;
	}



	public static JSONArray getEntities(String internal) {
		JSONArray jsonRet = null;
		try {
			if (!internal.equalsIgnoreCase("true")) {
				jsonRet = getAllExternalOrganizationsWithoutContacts();
			} else {
				jsonRet = getAllOrganizationsAndContactsBySendingRules("");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRet;
	}

	public static JSONArray getSelectedRecipients(String gctIds, String internal, String isCC) {
		JSONArray jsonRet = null;
		CTSExternalOrganization extOrg = null;
		RoleAPI roleapi = null;
		try {
			jsonRet = new JSONArray();
			String[] ids = gctIds.split(",");
			if (isCC.equalsIgnoreCase("true")) {
				jsonRet = CTSCarbonCopy.getCarbonCopy(gctIds);
			} else if (internal.equalsIgnoreCase("true")) {
				for (int i = 0; i < ids.length; i++) {
					if (!ids[i].equalsIgnoreCase("")) {
						roleapi = new RoleAPI(Long.valueOf(ids[i]).longValue());
						jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(roleapi)));
					}
				}
			} else {
				for (int i = 0; i < ids.length; i++) {
					if (!ids[i].equalsIgnoreCase("")) {
						extOrg = new CTSExternalOrganization(ids[i]);
						jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(extOrg)));
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRet;
	}

	
	public static JSONArray getAllRolesByUserId(String token) throws Exception {
		JSONArray jsonRet = new JSONArray();
		DBUtil db = null;
		ResultSet rs = null;
		CTSCService ctscService = null;
		try {
			db = new DBUtil("dPortal");
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			//schema = "CTS";
			String strSQL = "SELECT "+schema+".CTS_ROLE_ORG"
					+ ".*, roleT.DESCRIPTION as DESCRIPTION_EN, roleT.DESCRIPTION_AR"
					+ " FROM CSROLE roleT, CSUSERROLES usrrole, "+schema+".CTS_ROLE_ORG"
					+ " WHERE usrrole.USERKEY='" + token + "' " + "AND roleT.DKEY = usrrole.ROLEKEY "
					+ "AND usrrole.PERM='yes' " + "AND "+schema+".CTS_ROLE_ORG"
					+ ".ROLE_NAME = roleT.NAME";
			rs = db.execQuery(strSQL);
			while (rs.next()) {
				Hashtable roles = new Hashtable();
				roles.put("RoleKey", rs.getString("ROLE_NAME"));
				roles.put("RoleNameAR", rs.getString("DESCRIPTION_AR"));
				roles.put("RoleNameEN", rs.getString("DESCRIPTION_En"));
				jsonRet.put(roles);
			}
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
		return jsonRet;
	}
	
	public static JSONArray getAllRolesByUserCode(String token) throws Exception {
		JSONArray jsonRet = new JSONArray();
		DBUtil db = null;
		ResultSet rs = null;
		CTSCService ctscService = null;
		try {
			db = new DBUtil("dPortal");
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			//schema = "CTS";
			String strSQL = "SELECT "+schema+".CTS_ROLE_ORG"
					+ ".*, roleT.DESCRIPTION as DESCRIPTION_EN, roleT.DESCRIPTION_AR"
					+ " FROM CSROLE roleT, CSUSERROLES usrrole,csuser u, "+schema+".CTS_ROLE_ORG"
					+ " WHERE u.USERCODE='" + token + "' " + "AND roleT.DKEY = usrrole.ROLEKEY "
					+ "AND usrrole.PERM='yes' " + "AND "+schema+".CTS_ROLE_ORG "
					+ ".ROLE_NAME = roleT.NAME and u.dkey = usrrole.userkey";
			rs = db.execQuery(strSQL);
			while (rs.next()) {
				Hashtable roles = new Hashtable();
				roles.put("RoleKey", rs.getString("ROLE_NAME"));
				roles.put("RoleNameAR", rs.getString("DESCRIPTION_AR"));
				roles.put("RoleNameEN", rs.getString("DESCRIPTION_En"));
				jsonRet.put(roles);
			}
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
		return jsonRet;
	}
	
	public static JSONArray getAllFavoritesVIP() throws Exception {
		JSONArray jsonRet = new JSONArray();
		List<FavoriteUserView> listFavorites = FavoriteUserView.getAllFavorites();
		CTSTransferEntity transferEntity;
		for (int i = 0; i < listFavorites.size(); i++) 
		{
			if(((FavoriteUserView) listFavorites.get(i)).getStringAttribute("FAVORITE_TYPE", "") != null 
			    && "role".contentEquals(((FavoriteUserView) listFavorites.get(i)).getStringAttribute("FAVORITE_TYPE", "").toString().toLowerCase()))
			{
				transferEntity = new CTSTransferEntity((FavoriteUserView) listFavorites.get(i),
						((FavoriteUserView) listFavorites.get(i)).getStringAttribute("FAVORITE_TYPE", ""));
				jsonRet.put(CTSUtilities.getJsonObjectData(transferEntity));
			}
		}
		return jsonRet;
	}
}
