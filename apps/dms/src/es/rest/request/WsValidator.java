package es.rest.request;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import org.apache.commons.lang.StringUtils;

import es.cls.DmsMenuHelper;
import es.cls.core.CoreService;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.MenuAPI;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.dms.baseclass.DMSFolderObjects;
import es.cls.dms.baseclass.DMSWSManager;
import es.cls.dms.baseclass.DmsContentTypeManager;
import es.cls.dms.baseclass.DmsHdsRightManager;
import es.cls.dms.baseclass.DmsMenuManager;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.ViewList;
import es.cls.dms.coreext.definitions.ViewObject;
import es.cls.dms.dbo.NodePropertiesDBObject;
import es.cls.dms.dbo.mappings.DmsMenu;
import es.cls.dms.exception.DMSException;
import es.cls.dms.service.DMSService;
import es.cls.uri.ESURIException;
import es.cls.uri.driver.ESPRF;

public class WsValidator {

	public static HashMap<String, String> validateBuildTree(String sDepartmentId) {
		HashMap<String, String> result = new HashMap<String, String>();

		result.put("isSuccess", "true");
		result.put("ErrorDesc", "Error");
		if (StringUtils.isNotEmpty(sDepartmentId)) {

			UserAPI userAPI;
			try {
				userAPI = new UserAPI(CurrentESSession.getAttribute("usercode").toString());

				RoleAPI dep = new RoleAPI(Long.parseLong(sDepartmentId));

				if (dep.getRole().getRoleAppName() == null || !userAPI.hasRole(dep)
						|| !dep.getRole().getRoleAppName().equals("DMS")) {
					result.put("isSuccess", "false");
					result.put("ErrorDesc", "Invalid Department");
					return result;
				} else {

					CurrentESSession.setAttribute("dmsUserDefaultDepartment", sDepartmentId);
					CurrentESSession.setAttribute("dmsUserDefaultDepartmentId",
							(new RoleAPI(Long.parseLong(sDepartmentId))).getRole().getRoleID());

				}

			} catch (ESException e) {
				e.printStackTrace();
				if (e.getMessage().contains("InexistantRole")) {
					result.put("isSuccess", "false");
					result.put("ErrorDesc", "Invalid Department");
					return result;
				}
			}

		}

		return result;

	}

	public static HashMap<String, String> validateCreateRecord(RecordAndAttachObj recordCreationObj) {
		HashMap<String, String> result = new HashMap<String, String>();

		result.put("isSuccess", "true");
		result.put("ErrorDesc", "Error");

		if (recordCreationObj != null) {

			// Validate Department Id
			if (StringUtils.isNotEmpty(recordCreationObj.getsDepartmentId())) {

				UserAPI userAPI;
				try {
					userAPI = new UserAPI(CurrentESSession.getAttribute("usercode").toString());

					RoleAPI dep = new RoleAPI(Long.parseLong(recordCreationObj.getsDepartmentId()));
					//TODO validate dept
//					if (dep.getRole().getRoleAppName() == null || !userAPI.hasRole(dep)
//							|| !dep.getRole().getRoleAppName().equals("DMS")) {
//						result.put("isSuccess", "false");
//						result.put("ErrorDesc", "Invalid Department");
//						return result;
//					} else {

						CurrentESSession.setAttribute("dmsUserDefaultDepartment", recordCreationObj.getsDepartmentId());
						CurrentESSession.setAttribute("dmsUserDefaultDepartmentId",
								(new RoleAPI(Long.parseLong(recordCreationObj.getsDepartmentId()))).getRole()
										.getRoleID());

//					}

				} catch (ESException e) {
					e.printStackTrace();
					if (e.getMessage().contains("InexistantRole")) {
						result.put("isSuccess", "false");
						result.put("ErrorDesc", "Invalid Department");
						return result;
					}
				}

			}

			// Validate sProfileURI is not null
			if (StringUtils.isEmpty(recordCreationObj.getsProfileURI())) {
				result.put("isSuccess", "false");
				result.put("ErrorDesc", "sProfileURI Must Not Be Empty");
				return result;
			} else {
				try {
					ESPRF esprf = new ESPRF(recordCreationObj.getsProfileURI());
					String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);

					if (!(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(prfCode)
							&& DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getType()
									.equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD))) {
						
						
						
						result.put("isSuccess", "false");
						result.put("ErrorDesc", "Invalid sProfileURI");
						return result;
					}

				} catch (Exception e) {
					e.printStackTrace();
					result.put("isSuccess", "false");
					result.put("ErrorDesc", "Invalid sProfileURI");
					return result;
				}
			}

			// Validate Node Id
			if (StringUtils.isEmpty(recordCreationObj.getsNodeId())) {
				result.put("isSuccess", "false");
				result.put("ErrorDesc", "NodeId Must Not Be Empty");
				return result;
			} else {
				DMSWSManager dMSWSManager = new DMSWSManager();
				try {
					ViewList<ViewObject> nodeLists = dMSWSManager.executeQuery();
					boolean found = false;
					for (ViewObject viewObject : nodeLists) {
						if (viewObject.getAttributes().get("DKEY").equals(recordCreationObj.getsNodeId())) {
							found = true;
							continue;
						}
						;
					}

					// check add record permission:
					boolean hasWritePriv = false;
					DmsHdsRightManager hdsRight = new DmsHdsRightManager(DMSService.DBName);
					Set<String> allowedMenus = DmsMenuHelper
							.getMenuAllowedMenuList(hdsRight.getNodePermissionLevel(recordCreationObj.getsNodeId()));
 
				
					// TODO check menu api
					MenuAPI newRecordMenue = new MenuAPI("ES-DMS-G-NewRecord");	
					if (allowedMenus.contains(String.valueOf(newRecordMenue.getMenu().getMenuID()))) {
						hasWritePriv =true;
					}
					hasWritePriv =true;

					if (!(found & hasWritePriv)) {
						result.put("isSuccess", "false");
						result.put("ErrorDesc", "user does not have privileges for the selected node");
						return result;
					}

				} catch (Exception e) {
					e.printStackTrace();
					result.put("isSuccess", "false");
					result.put("ErrorDesc", "General Error Occured");
					return result;
				}

			}

			// Validate sJsonAttributes
			if (recordCreationObj.getsJsonAttributes() ==null) {
				result.put("isSuccess", "false");
				result.put("ErrorDesc", "sJsonAttributes Must Not Be Empty");
				return result;
			}

		} else {

			result.put("isSuccess", "false");
			result.put("ErrorDesc", "recordCreationObj Must Not Be Empty");
			return result;
		}

		return result;
	}
	
	
	
	
	public static HashMap<String, String> validategetRecordsByFieldsSearch(RecordAndAttachObj recordSearchObj) {
		HashMap<String, String> result = new HashMap<String, String>();

		result.put("isSuccess", "true");
		result.put("ErrorDesc", "Error");

		if (recordSearchObj != null) {

			// Validate Department Id
			if (StringUtils.isNotEmpty(recordSearchObj.getsDepartmentId())) {

				UserAPI userAPI;
				try {
					userAPI = new UserAPI(CurrentESSession.getAttribute("usercode").toString());

					RoleAPI dep = new RoleAPI(Long.parseLong(recordSearchObj.getsDepartmentId()));

					if (dep.getRole().getRoleAppName() == null || !userAPI.hasRole(dep)
							|| !dep.getRole().getRoleAppName().equals("DMS")) {
						result.put("isSuccess", "false");
						result.put("ErrorDesc", "Invalid Department");
						return result;
					} else {

						CurrentESSession.setAttribute("dmsUserDefaultDepartment", recordSearchObj.getsDepartmentId());
						CurrentESSession.setAttribute("dmsUserDefaultDepartmentId",
								(new RoleAPI(Long.parseLong(recordSearchObj.getsDepartmentId()))).getRole()
										.getRoleID());

					}

				} catch (ESException e) {
					e.printStackTrace();
					if (e.getMessage().contains("InexistantRole")) {
						result.put("isSuccess", "false");
						result.put("ErrorDesc", "Invalid Department");
						return result;
					}
				}

			}

			// Validate sProfileURI is not null
			if (StringUtils.isEmpty(recordSearchObj.getsProfileURI())) {
				result.put("isSuccess", "false");
				result.put("ErrorDesc", "sProfileURI Must Not Be Empty");
				return result;
			} else {
				try {
					ESPRF esprf = new ESPRF(recordSearchObj.getsProfileURI());
					String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);

					if (!(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(prfCode)
							&& DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getType()
									.equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD))) {

						result.put("isSuccess", "false");
						result.put("ErrorDesc", "Invalid sProfileURI");
						return result;
					}

				} catch (Exception e) {
					e.printStackTrace();
					result.put("isSuccess", "false");
					result.put("ErrorDesc", "Invalid sProfileURI");
					return result;
				}
			}

			// Validate Node Id
			if (StringUtils.isEmpty(recordSearchObj.getsNodeId())) {
				result.put("isSuccess", "false");
				result.put("ErrorDesc", "NodeId Must Not Be Empty");
				return result;
			} else {
				DMSWSManager dMSWSManager = new DMSWSManager();
				try {
					ViewList<ViewObject> nodeLists = dMSWSManager.executeQuery();
					boolean found = false;
					for (ViewObject viewObject : nodeLists) {
						if (viewObject.getAttributes().get("DKEY").equals(recordSearchObj.getsNodeId())) {
							found = true;
							continue;
						}
						;
					}

					// check add record permission:
					boolean hasWritePriv = false;
					DmsHdsRightManager hdsRight = new DmsHdsRightManager(DMSService.DBName);
					Set<String> allowedMenus = DmsMenuHelper
							.getMenuAllowedMenuList(hdsRight.getNodePermissionLevel(recordSearchObj.getsNodeId()));

					MenuAPI newRecordMenue = new MenuAPI("ES-DMS-G-NewRecord");
					if (allowedMenus.contains(String.valueOf(newRecordMenue.getMenu().getMenuID()))) {
						hasWritePriv = true;
					}

					if (!(found & hasWritePriv)) {
						result.put("isSuccess", "false");
						result.put("ErrorDesc", "user does not have privileges for the selected node");
						return result;
					}

				} catch (Exception e) {
					e.printStackTrace();
					result.put("isSuccess", "false");
					result.put("ErrorDesc", "General Error Occured");
					System.out.println("validategetRecordsByFieldsSearch -- General Error Occured -- " + e.getMessage());
					return result;
				}

			}

			// Validate sJsonAttributes
			if (StringUtils.isBlank(recordSearchObj.getCriteria())) {
				result.put("isSuccess", "false");
				result.put("ErrorDesc", "criteria Must Not Be Empty");
				return result;
			}

		} else {

			result.put("isSuccess", "false");
			result.put("ErrorDesc", "recordCreationObj Must Not Be Empty");
			return result;
		}

		return result;
	}

	public static HashMap<String, String> validateInsertRecordAndAttachObj(
			RecordAndAttachObj insertRecordAndAttachObj) {
		HashMap<String, String> result = new HashMap<String, String>();

		result.put("isSuccess", "true");
		result.put("ErrorDesc", "Error");

		if (insertRecordAndAttachObj != null) {

			// Validate Department Id
			if (StringUtils.isNotEmpty(insertRecordAndAttachObj.getsDepartmentId())) {

				UserAPI userAPI;
				try {
					userAPI = new UserAPI(CurrentESSession.getAttribute("usercode").toString());

					RoleAPI dep = new RoleAPI(Long.parseLong(insertRecordAndAttachObj.getsDepartmentId()));
					// TODO validate dept
//					if (dep.getRole().getRoleAppName() == null || !userAPI.hasRole(dep)
//							|| !dep.getRole().getRoleAppName().equals("DMS")) {
//						result.put("isSuccess", "false");
//						result.put("ErrorDesc", "Invalid Department");
//						return result;
//					} else {

						CurrentESSession.setAttribute("dmsUserDefaultDepartment",
								insertRecordAndAttachObj.getsDepartmentId());
						CurrentESSession.setAttribute("dmsUserDefaultDepartmentId",
								(new RoleAPI(Long.parseLong(insertRecordAndAttachObj.getsDepartmentId()))).getRole()
										.getRoleID());

//					}

				} catch (ESException e) {
					e.printStackTrace();
					if (e.getMessage().contains("InexistantRole")) {
						result.put("isSuccess", "false");
						result.put("ErrorDesc", "Invalid Department");
						return result;
					}
				}

			}

			// Validate sProfileURI is not null
			if (StringUtils.isEmpty(insertRecordAndAttachObj.getsProfileURI())) {
				result.put("isSuccess", "false");
				result.put("ErrorDesc", "sProfileURI Must Not Be Empty");
				return result;
			} else {
				try {
					System.out.println("-----------osaid");
					System.out.println(insertRecordAndAttachObj.getsProfileURI());
					ESPRF esprf = new ESPRF(insertRecordAndAttachObj.getsProfileURI());
					
					String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);

					if (!(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(prfCode)
							&& DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getType()
									.equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD))) {
						result.put("isSuccess", "false");
						result.put("ErrorDesc", "Invalid sProfileURI");
						return result;
					}

				} catch (Exception e) {
					e.printStackTrace();
					result.put("isSuccess", "false");
					result.put("ErrorDesc", "Invalid sProfileURI");
					return result;
				}
			}

			// Validate Node Id
			if (StringUtils.isEmpty(insertRecordAndAttachObj.getsNodeId())) {
				result.put("isSuccess", "false");
				result.put("ErrorDesc", "NodeId Must Not Be Empty");
				return result;
			} else {
				DMSWSManager dMSWSManager = new DMSWSManager();
				try {
					ViewList<ViewObject> nodeLists = dMSWSManager.executeQuery();
					boolean found = false;
					for (ViewObject viewObject : nodeLists) {
						if (viewObject.getAttributes().get("DKEY").equals(insertRecordAndAttachObj.getsNodeId())) {
							found = true;
							continue;
						}
						;
					}

					// check add record permission:
					boolean hasWritePriv = false;
					DmsHdsRightManager hdsRight = new DmsHdsRightManager(DMSService.DBName);
					Set<String> allowedMenus = DmsMenuHelper.getMenuAllowedMenuList(
							hdsRight.getNodePermissionLevel(insertRecordAndAttachObj.getsNodeId()));
					
					// TODO check menu api
					MenuAPI newRecordMenue = new MenuAPI("ES-DMS-G-NewRecord");
					if (allowedMenus.contains(String.valueOf(newRecordMenue.getMenu().getMenuID()))) {
						hasWritePriv = true;
					}
					hasWritePriv = true;

					if (!(found & hasWritePriv)) {
						result.put("isSuccess", "false");
						result.put("ErrorDesc", "user does not have privileges for the selected node");
						return result;
					}
				} catch (Exception e) {
					e.printStackTrace();
					result.put("isSuccess", "false");
					result.put("ErrorDesc", "General Error Occured");
					return result;
				}

			}

			// Validate sJsonAttributes  
			if (insertRecordAndAttachObj.getsJsonAttributes() ==null) {
				result.put("isSuccess", "false");
				result.put("ErrorDesc", "sJsonAttributes Must Not Be Empty");
				return result;
			}
			
			List<Attachment> atts = insertRecordAndAttachObj.getAttachments();
			String AttValid;
			try {
				AttValid = validateAttachments (atts);
		
				if (! AttValid.equals("true") ) {
					result.put("isSuccess", "false");
					result.put("ErrorDesc", AttValid);
					return result;
				}
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		} else {

			result.put("isSuccess", "false");
			result.put("ErrorDesc", "recordCreationObj Must Not Be Empty");
			return result;
		}

		return result;
	}

	public static HashMap<String, String> validateAddAttachmentBase64(RecordAndAttachObj recordAndAttachObj) throws Exception {
		HashMap<String, String> result = new HashMap<String, String>();

		result.put("isSuccess", "true");
		result.put("ErrorDesc", "Error");

		if (validateRecodURI(recordAndAttachObj.getsProfileURI()).equals("false")) {
			result.put("isSuccess", "false");
			result.put("ErrorDesc", "user does not have privileges for the selected profile");
			return result;
		}

		
		List<Attachment> atts = recordAndAttachObj.getAttachments();
		String AttValid = "true";//validateAttachments (atts);
			if (! AttValid.equals("true") ) {
				result.put("isSuccess", "false");
				result.put("ErrorDesc", AttValid);
				return result;
			}
		return result;
	}

	
	
	static String validateAttachments (List<Attachment> attachments) throws Exception {
		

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
 				
 		    	for (Attachment attachment : attachments) {
 		    		
 		    		String fileExt = attachment.getsDocName().substring(attachment.getsDocName().lastIndexOf(".")+1,attachment.getsDocName().length()).toLowerCase();
 					String fileExtComp = "<extension>"+fileExt+"</extension>";
 		    		
 		    		
 					if (!fileFormatList.contains(fileExtComp)) {
 						 valid = "Invalid_Att_Ext_"+attachment.getsDocName() ;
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
	
	private static String validateRecodURI(String sProfileURI) {

		String result = "false";

		DMSWSManager dMSWSManager = new DMSWSManager();
		try {
			ViewList<ViewObject> nodeLists = dMSWSManager.executeQuery();

			ESPRF esprf = new ESPRF(sProfileURI);
			String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);
			for (ViewObject viewObject : nodeLists) {
				if (viewObject.getAttributes().get("HDSPROFILE").equals(prfCode)) {
					result = viewObject.getAttributes().get("DKEY").toString();
					return result;
				}
				;
			}

		} catch (DMSException | ESURIException e) {
			e.printStackTrace();

			return result;
		}

		return result;

	}

	public static HashMap<String, String> validateDeleteRecord(String sProfileURI) {
		HashMap<String, String> result = new HashMap<String, String>();

		result.put("isSuccess", "true");
		result.put("ErrorDesc", "Error");

		if (validateRecodURI(sProfileURI).equals("false")) {
			result.put("isSuccess", "false");
			result.put("ErrorDesc", "user does not have privileges for the selected profile");
			return result;
		}

		return result;
	}

	public static HashMap<String, String> validateGetRecord(String sProfileURI) {
		HashMap<String, String> result = new HashMap<String, String>();

		result.put("isSuccess", "true");
		result.put("ErrorDesc", "Error");

		if (validateRecodURI(sProfileURI).equals("false")) {
			result.put("isSuccess", "false");
			result.put("ErrorDesc", "user does not have privileges for the selected profile");
			return result;
		}

		return result;
	}

	public static HashMap<String, String> validateModifyRecord(RecordAndAttachObj recordAndAttachObj) {
		HashMap<String, String> result = new HashMap<String, String>();

		result.put("isSuccess", "true");
		result.put("ErrorDesc", "Error");
		
		
		
		
		
		// Validate Department Id
		if (StringUtils.isNotEmpty(recordAndAttachObj.getsDepartmentId())) {

			UserAPI userAPI;
			try {
				userAPI = new UserAPI(CurrentESSession.getAttribute("usercode").toString());

				RoleAPI dep = new RoleAPI(Long.parseLong(recordAndAttachObj.getsDepartmentId()));

				if (dep.getRole().getRoleAppName() == null || !userAPI.hasRole(dep)
						|| !dep.getRole().getRoleAppName().equals("DMS")) {
					result.put("isSuccess", "false");
					result.put("ErrorDesc", "Invalid Department");
					return result;
				} else {

					CurrentESSession.setAttribute("dmsUserDefaultDepartment", recordAndAttachObj.getsDepartmentId());
					CurrentESSession.setAttribute("dmsUserDefaultDepartmentId",
							(new RoleAPI(Long.parseLong(recordAndAttachObj.getsDepartmentId()))).getRole()
									.getRoleID());

				}

			} catch (ESException e) {
				e.printStackTrace();
				if (e.getMessage().contains("InexistantRole")) {
					result.put("isSuccess", "false");
					result.put("ErrorDesc", "Invalid Department");
					return result;
				}
			}

		}
		
		
		String validateRcUri = validateRecodURI(recordAndAttachObj.getsProfileURI());
		if (validateRcUri.equals("false")) {
			result.put("isSuccess", "false");
			result.put("ErrorDesc", "user does not have privileges for the selected profile");
			return result;
		}else {
			
 				try {
					// check modify record permission:
					boolean hasWritePriv = false;
					DmsHdsRightManager hdsRight = new DmsHdsRightManager(DMSService.DBName);
					Set<String> allowedMenus = DmsMenuHelper
							.getMenuAllowedMenuList(hdsRight.getNodePermissionLevel(validateRcUri));
 
				
   
					MenuAPI newRecordMenue = new MenuAPI("ES-DMS-G-MultipleEditR");						 
					if (allowedMenus.contains(String.valueOf(newRecordMenue.getMenu().getMenuID()))) {
						hasWritePriv =true;
					}

					if (! hasWritePriv) {
						result.put("isSuccess", "false");
						result.put("ErrorDesc", "user does not have Modify privilege for the selected Record");
						return result;
					}

				} catch (Exception e) {
					e.printStackTrace();
					result.put("isSuccess", "false");
					result.put("ErrorDesc", "General Error Occured");
					return result;
				}

		 
			
		}

		return result;
	}
}
