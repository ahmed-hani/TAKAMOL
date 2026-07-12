package es.ipadCts.login.loginResultBO;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;

import org.jdom.Element;
import org.jdom.JDOMException;
import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.ais.universalviewer.signature.SignatureDBObj;
import es.cls.ais.universalviewer.signature.SignatureDBStore;
import es.cls.constants.CtsStaticData;
import es.cls.constants.LookupBean;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.MenuAPI;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.xml.clsJDOM;
import es.cls.ctsc.objects.OrganizationSendingRules;
import es.cls.ctsc.objects.RoleOrg;
import es.cls.ctsc.objects.TransferPurpose;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.services.CTSCService;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.login.LoginVO;
import es.java.util.Base64;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

public class LoginResultBO extends BaseAction
{
	public static ArrayList<HashMap<String, String>> quickActionsIcon = new ArrayList<HashMap<String, String>>();
	public static ArrayList<HashMap<String, String>> actionsIcon = new ArrayList<HashMap<String, String>>();
	public static ArrayList<HashMap<String, String>> inboxesIcon = new ArrayList<HashMap<String, String>>();
	//changed by mahmoud abdelsattar for new IPAD
	@SuppressWarnings("rawtypes")
	public List<HashMap> treeStructure(String sUserCode, Boolean includeIcons, String language, HttpServletRequest request) throws JDOMException, IOException, Exception
	{
		List<HashMap> listTree  		 = new ArrayList<HashMap>();
		HashMap inboxTreeType   		 = null;
//		HashtableParams ht				 = new HashtableParams();
	
		String inboxMobile 				 = clsStaticData.getServiceParamValue("ctsc", "CTSTreeMobile", "");
		List<Element> eltRoot 			 = new clsJDOM(inboxMobile).getRootElement().getChildren(); 
//		List<Element> eltChildName		 = null;
//		BufferedImage iconTablet 		 = null;
//		BufferedImage iconTabletClicked  = null;
//		String iconTabEncode 		     = null;
//		String iconTabClEncode           = null;
//		String inboxItemsName            = null; 
		int total = 0;
//		String name  = null;
//		String id = null;
//		Boolean visibility ;
		Map<String,String> typeMap = null;
		
		for (Element eltInbox : eltRoot)
		{
			if(!eltInbox.getAttribute("visible").getBooleanValue())
			{
				continue;
			}
			
//			if(includeIcons)
//			{
//				iconTabletClicked  = ImageIO.read(new File(request.getSession().getServletContext().getRealPath(eltInbox.getAttribute("iconTabletClicked").getValue())));
//				iconTablet		   = ImageIO.read(new File(request.getSession().getServletContext().getRealPath(eltInbox.getAttribute("icon").getValue())));
//				iconTabClEncode    = encodeToString(iconTabletClicked, "png");
//				iconTabEncode      = encodeToString(iconTablet,        "png");
//			}
			System.out.println("id["+eltInbox.getAttribute("id").getValue()+"]");
			typeMap = getType(eltInbox.getAttribute("id").getValue());
			total   = getTotal(sUserCode,typeMap,true);
			inboxTreeType          = new HashMap();
//			inboxItemsName = getInboxItemsName(eltTree.get(i).getAttribute("id").getValue(), sUserCode);
//			total = getTotalCorrespondences(sUserCode, inboxItemsName);
 			inboxTreeType.put("CategoryName", clsStaticData.transKeyWord(eltInbox.getAttribute("name").getValue(),"EN"));
			inboxTreeType.put("CategoryNameAr",  clsStaticData.transKeyWord(eltInbox.getAttribute("name").getValue(),"AR"));
			inboxTreeType.put("ImageName", eltInbox.getAttribute("icon").getValue());
			inboxTreeType.put("InboxId", Integer.parseInt(eltInbox.getAttribute("id").getValue()));
			inboxTreeType.put("Total",total);
			String contextUrl = clsStaticData.getServiceParamValue("ctsc", "RootDirectoryPath", "");
			String url = "";
			String base64Image = "";
			url = contextUrl+eltInbox.getAttribute("icon").getValue();
			url = url.replace("ctsext", "ipdaCts");
		 	File file = new File(url);
		 	try (FileInputStream imageInFile = new FileInputStream(file)) {
		 	    // Reading a Image file from file system
		 	    byte imageData[] = new byte[(int) file.length()];
		 	    imageInFile.read(imageData);
		 	    BASE64Encoder encoder  =new BASE64Encoder();
		 	    base64Image = encoder.encode(imageData);
		 	} catch (Exception e) {
		 		e.printStackTrace();
		 	}
		 	inboxTreeType.put("ImageUrl",base64Image);
			
			listTree.add(inboxTreeType);
		}
		
		
		//Param XML
		/*for (int i = 0; i < eltTree.size(); i++)
		{
			if(includeIcons)
			{
				iconTabletClicked  = ImageIO.read(new File(request.getSession().getServletContext().getRealPath(eltTree.get(i).getAttribute("iconTabletClicked").getValue())));
				iconTablet		   = ImageIO.read(new File(request.getSession().getServletContext().getRealPath(eltTree.get(i).getAttribute("icon").getValue())));
				iconTabClEncode    = encodeToString(iconTabletClicked, "png");
				iconTabEncode      = encodeToString(iconTablet,        "png");
			}
			inboxTreeType          = new HashMap();
			inboxItemsName = getInboxItemsName(eltTree.get(i).getAttribute("id").getValue(), sUserCode);
			total = getTotalCorrespondences(sUserCode, inboxItemsName);
 			inboxTreeType.put("ClickedIcon", iconTabClEncode);
			inboxTreeType.put("Icon",        iconTabEncode);
			inboxTreeType.put("InboxId", Integer.parseInt(eltTree.get(i).getAttribute("id").getValue()));
			inboxTreeType.put("Total", total);
			inboxTreeType.put("Name", clsStaticData.transKeyWord(eltTree.get(i).getAttribute("name").getValue(),language.toUpperCase()));
			listTree.add(inboxTreeType);
		}*/
		return listTree;
	}
	public void getSignature (LoginVO loginVO,String sUserCode) throws Exception
	{
		try 
		{
	        SignatureDBStore dbStore = new SignatureDBStore();
	        List<SignatureDBObj> signatures = dbStore.getUserSignatures(sUserCode);
	        String dkey = null;
	        SignatureDBObj tmpDBObj = null;;
	        String imgStr = null;
//			SignatureDBObj tmpDBObj = signatures.get(1);
	        if(!signatures.isEmpty())
	        {
	        	
	        	ArrayList<Object> list = new ArrayList();
	        	for(SignatureDBObj sign : signatures) {
	        		HashMap<String, String> sin =new HashMap<String, String>();
	        		 tmpDBObj = sign;
	        		 File file = new File(tmpDBObj.getImageURI().getFileObject().getAbsolutePath().toString());
	        		 if (!file.exists())
	        			 continue;
		        	 byte[] retVal = getBytesOfFile(file);
		        	 sun.misc.BASE64Encoder encoder = new BASE64Encoder();
		        	 imgStr  = encoder.encode(retVal);
	        		dkey = tmpDBObj.getName();
	        		
	        		sin.put("signatureImage","data:image/png;base64,"+imgStr);
	        		sin.put("signatureName",dkey);
	        		list.add(sin);
	        	}
	        	loginVO.setSignatures(list);
//	        	 tmpDBObj = signatures.get(signatures.size()-1);
//	        	 File file = new File(tmpDBObj.getImageURI().getFileObject().getAbsolutePath().toString());
//	        	 byte[] retVal = getBytesOfFile(file);
//	        	 imgStr  = Base64.encodeBase64String(retVal);
//        		dkey = tmpDBObj.getdKey();
//    			loginVO.setSignature("data:image/png;base64,"+imgStr);
//    			loginVO.setSignatureId(dkey);
	        }
	        else
	        {
	        	// return empty image
	        	loginVO.setSignature("data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8/u17PQAJNQNljvq2TwAAAABJRU5ErkJggg==");
    			loginVO.setSignatureId("-1");
	        }
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}
	public String encodeToString(BufferedImage image, String type)
	{
        String imageString 		  = null;
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try 
        {
            ImageIO.write(image, type, bos);
            byte[] imageBytes 	  = bos.toByteArray();
            BASE64Encoder encoder = new BASE64Encoder();
            imageString           = encoder.encode(imageBytes);
            bos.close();
        } 
        catch (IOException e) 
        {
            e.printStackTrace();
        }
        return imageString;
    }
    public BufferedImage decodeToImage(String imageString)
    {
        BufferedImage image = null;
        byte[] imageByte;
        try 
        {
            BASE64Decoder decoder    = new BASE64Decoder();
            imageByte 			     = decoder.decodeBuffer(imageString);
            ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
            image					 = ImageIO.read(bis);
            bis.close();
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        return image;
    }
	public List<HashMap<String, String>> transferPurpose(String language) throws Exception
	{
		List<HashMap<String, String>> lisTransferPurpose = new ArrayList<HashMap<String, String>>();
		HashMap<String, String> transferPurpo  		     = null;
		Map<String, List<LookupBean>> ctsLookupMap = CtsStaticData.getInstance().getCtsLookupMap();
		if (ctsLookupMap != null && ctsLookupMap.get("TRANSFER_PURPOSE") != null) 
		{
			List<LookupBean> cachedLst = ctsLookupMap.get("TRANSFER_PURPOSE");
			for (LookupBean lookupBean : cachedLst) {

				transferPurpo     = new HashMap<String, String>();
				transferPurpo.put("Id"   , String.valueOf(lookupBean.getId()));
				transferPurpo.put("Value", lookupBean.getDescriptionAr());
				lisTransferPurpose.add(transferPurpo);
			}
		}
		else
		{
			List<TransferPurpose> listTransferPurpose  = TransferPurpose.getAllPurposes();
			String Dkey	 		= null;
			String PurposeName  = null;
			for(int i = 0; i < listTransferPurpose.size() ; i++)
			{
				TransferPurpose transferP = listTransferPurpose.get(i);
				transferPurpo     = new HashMap<String, String>();
				Dkey 			  = transferP.getStringAttribute(TransferPurpose.Table.DKEY, "");
				if(language.toUpperCase().equals("EN"))
				{
					PurposeName 	  = transferP.getStringAttribute(TransferPurpose.Table.PURPOSE_NAME_EN, "");
				}
				else
				{
					PurposeName 	  = transferP.getStringAttribute(TransferPurpose.Table.PURPOSE_NAME_AR, "");
				}
				transferPurpo.put("Id"   , Dkey);
				transferPurpo.put("Value", PurposeName);
				lisTransferPurpose.add(transferPurpo);
			}
		}
		
		
		
		return lisTransferPurpose;
	}

	public List<HashMap<String, Object>> sections(String language) throws Exception
	{
		List<HashMap<String, Object>> listSections = new ArrayList<HashMap<String, Object>>();
		HashMap<String, Object> sectionContacts    = new HashMap<String, Object>();
		HashMap<String, Object> sectionStructures  = new HashMap<String, Object>();
		ArrayList<String> arrayDestination  	   = new ArrayList<String>();
		sectionContacts.put("Destination", arrayDestination);
		sectionContacts.put("Id", "0");
		sectionContacts.put("Value",clsStaticData.transKeyWord("contact",language.toUpperCase()) );
		sectionContacts.put("Value_ar",clsStaticData.transKeyWord("contact",language.toUpperCase()) );
		listSections.add(sectionContacts);
		sectionStructures.put("Destination", arrayDestination);
		sectionStructures.put("Id", "1");
		sectionStructures.put("Value",clsStaticData.transKeyWord("structure",language.toUpperCase()) );
		sectionStructures.put("Value_ar",clsStaticData.transKeyWord("structure",language.toUpperCase()) );
		listSections.add(sectionStructures);
		return listSections;
	}
	
	public List<HashMap<String, Object>> recipients(String usercode) throws Exception
    {
	    List<HashMap<String, Object>> listRecipients = new ArrayList<HashMap<String, Object>>();
	    List<RoleAPI> listRoles = RoleOrg.getRolesList();//new UserAPI(usercode).getRoles();
	    String dep, dep_ar;
	    Integer roleID;
	    for(RoleAPI role: listRoles)
        {
            dep 	= role.getRole().getRoleDescr();
            dep_ar 	= role.getRole().getRoleDescr();
            roleID 	= (int) role.getRole().getRoleID();
            HashMap<String, Object> recipients    = new HashMap<String, Object>();
            recipients.put("Id", roleID);
            recipients.put("Value",dep);
            recipients.put("Value_ar",dep_ar);
            listRecipients.add(recipients);
        }
        return listRecipients;
    }
	
	public List<HashMap<String, Object>> contactsRecipients(String usercode) throws Exception
    {
		Integer userID,depID;
		String userName,userName_ar,dep,dep_ar;
	    List<HashMap<String, Object>> listUsersRecipients = new ArrayList<HashMap<String, Object>>();
	    
	    
		List<RoleAPI> listRoles =  RoleOrg.getRolesList();
		for(RoleAPI role: listRoles)
		{
			for(UserAPI user: role.getUsersRole())
			{
				userID 		= (int) user.getUser().getUserID();
				userName 	= user.getUser().getUserFirstName() +""+user.getUser().getUserLastName();
				userName_ar = user.getUser().getUserFirstName() +""+user.getUser().getUserLastName();
	            HashMap<String, Object> recipients    = new HashMap<String, Object>();
	            recipients.put("Id", userID);
	            recipients.put("Value",userName);
	            recipients.put("Value_ar",userName_ar);
	            listUsersRecipients.add(recipients);
//				jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(user, String.valueOf(role.getRole().getRoleID()))));
			} 
		}
		
//	    List<RoleAPI> listUsers = new UserAPI(usercode).getRoles();
//	    String dep, dep_ar;
//	    Integer roleID;
//	    for(RoleAPI role: listRoles)
//        {
//            dep 	= role.getRole().getRoleDescr();
//            dep_ar 	= role.getRole().getRoleDescr();
//            roleID 	= (int) role.getRole().getRoleID();
//            HashMap<String, Object> recipients    = new HashMap<String, Object>();
//            recipients.put("Id", roleID);
//            recipients.put("Value",dep);
//            recipients.put("Value_ar",dep_ar);
//            listUsersRecipients.add(recipients);
//        }
        return listUsersRecipients;
    }
	
	public void fillCustomAction(ArrayList listCustom, String language, HttpServletRequest request)
	{
		
		File[] 					files 					= new File(request.getSession().getServletContext().getRealPath("apps/ctsext/images/ipad/custom_actions")).listFiles();
		List <String>			nameList				= new ArrayList();
		List <String>			encodedImageList		= new ArrayList();
		String tmpName = null;
		String tmpPath = null;
		ByteArrayOutputStream 	bos 			= new ByteArrayOutputStream();
		Map 					customActions	= null;
		try {
		for (File file : files)
		{
			
			tmpPath = file.getPath();
			tmpName = file.getName();
			if(tmpName.endsWith(".jpg") || tmpName.endsWith(".jpeg") || tmpName.endsWith(".gif") || tmpName.endsWith(".bmp") || tmpName.endsWith(".png")|| tmpName.endsWith(".tiff"))
			{
				customActions = new HashMap();
				bos 			= new ByteArrayOutputStream();
				ImageIO.write(ImageIO.read(new File(tmpPath)),"png",bos);
				byte[] imageBytes 	  = bos.toByteArray();
				BASE64Encoder encoder = new BASE64Encoder();
				customActions.put("Name", tmpName.substring(0,tmpName.indexOf(".")));
				customActions.put("Icon", encoder.encode(imageBytes));
				listCustom.add(customActions);
			}
		}
		}catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	
	public static byte[] getBytesOfFile(File file) {
		FileInputStream fileInputStream = null;

		byte[] bFile = new byte[(int) file.length()];

		try {
			// convert file into array of bytes
			fileInputStream = new FileInputStream(file);
			fileInputStream.read(bFile);
			fileInputStream.close();

			/*for (int i = 0; i < bFile.length; i++) {
				System.out.print((char) bFile[i]);
			}

			System.out.println("Done");*/
		} catch (Exception e) {
			e.printStackTrace();
		}

		return bFile;
	}
	
	private static boolean checkUserHasSendingRules() {
		Boolean result = Boolean.valueOf(false);
		DBUtil dbUtil = null;
		CTSCService ctscService = null;
		ResultSet rs = null;
		try {
			dbUtil = new DBUtil("CTS");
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
	public  List<HashMap<String, Object>> getTransferGroups() {
		List<HashMap<String, Object>> lisTransferGroups = new ArrayList<HashMap<String, Object>>();
		
		DBUtil dbUtil = null;
		
		ResultSet rs = null;
		try {
			dbUtil = new DBUtil("CTS");
			StringBuilder  sql = new StringBuilder();
			sql.append("SELECT * FROM ( ").append("select distinct CC.DKEY,CC.NAME_EN,CC.NAME_AR,CC.IMAGE from TAKAMOL_CTS..CTS_ROLECATEGORIES CC");
			sql.append(" , TAKAMOL_CTS..CTS_USER_FAVORITE CU WHERE CC.DKEY = CU.GROUP_ID AND CU.USER_CODE LIKE ").append("'"+CurrentESSession.getUserCode()+"'");
			
			if("mbayssari".equalsIgnoreCase(CurrentESSession.getUserCode()) || "hsheikh".equalsIgnoreCase(CurrentESSession.getUserCode()))
			{
				sql.append(" UNION ALL select CC.DKEY,CC.NAME_EN,CC.NAME_AR,CC.IMAGE from TAKAMOL_CTS..CTS_ROLECATEGORIES CC where cc.DKEY = 2 ");
			}
			
			sql.append(" )ss order by dkey asc ");
			rs = dbUtil.execQuery(sql.toString());
			while (rs.next()) {
			String DKEY= 	rs.getString("DKEY");
			String NAME_EN= 	rs.getString("NAME_EN");
			String NAME_AR= 	rs.getString("NAME_AR");
			String IMAGE= 	rs.getString("IMAGE");
			
			
			String base64Image = "";
			BASE64Encoder encoder =new BASE64Encoder();
			String url = clsStaticData.getServiceParamValue("ctsc", "RootDirectoryPath", "");
			url = url+IMAGE;
		 	File file = new File(url);
		 	try (FileInputStream imageInFile = new FileInputStream(file)) {
		 	    // Reading a Image file from file system
		 	    byte imageData[] = new byte[(int) file.length()];
		 	    imageInFile.read(imageData);
		 	    base64Image = new String(encoder.encode(imageData));
		 	} catch (Exception e) {
		 	}	
			
			HashMap<String, Object> groupHashTable = new HashMap<String, Object>();
			groupHashTable.put("Id", DKEY);
			groupHashTable.put("Value_ar", NAME_AR);
			groupHashTable.put("Value", NAME_EN);
			groupHashTable.put("base64Image", base64Image);
			lisTransferGroups.add(groupHashTable);
			
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(dbUtil);
			DBUtil.closeRS(rs);
		}
		return lisTransferGroups;
	}
	
	public List<HashMap<String, Object>> getTransferGroupRoles() {
		List<HashMap<String, Object>> lisTransferGroupRoles = new ArrayList<HashMap<String, Object>>();
		
		DBUtil dbUtil = null;
		
		ResultSet rs = null;
		try {
			dbUtil = new DBUtil("CTS");
			String sql = "  SELECT GROUP_KEY,ROLE_KEY,ROLENAME_AR ,ROLENAME_EN FROM TAKAMOL_CTS..IPad_FAV WHERE USER_CODE LIKE '"+CurrentESSession.getUserCode()+"'";
			/*if("mbayssari".equalsIgnoreCase(CurrentESSession.getUserCode()) || "hsheikh".equalsIgnoreCase(CurrentESSession.getUserCode()))
			{
				sql += "union all " + 
						"select cc.dkey GROUP_KEY ,to_char(cu.userkey+'_'+cu.rolekey) ROLE_KEY, " + 
						"cs.FIRSTNAME_AR+' '+ cs.LASTNAME_AR ROLENAME_AR , cs.FIRSTNAME_AR+' '+cs.LASTNAME_AR ROLENAME_EN  " + 
						"from TAKAMOL_PORTAL..csuser cs , TAKAMOL_PORTAL..csrole cr, TAKAMOL_PORTAL..csuserroles cu " + 
						"left join TAKAMOL_CTS..CTS_ROLECATEGORIES cc on cc.dkey = 2 " + 
						"where cs.dkey = cu.userkey " + 
						"and cr.dkey = cu.rolekey " + 
						"and cr.dkey  = 4483   and cu.userkey not in (179650,327185,184030,327320,342295,312185,225315,210695) " ;
			}*/
			rs = dbUtil.execQuery(sql);
			while (rs.next()) {
			String GROUP_KEY= 	rs.getString("GROUP_KEY");
			String ROLE_KEY= 	rs.getString("ROLE_KEY");
			String ROLENAME_AR= 	rs.getString("ROLENAME_AR");
			String ROLENAME_EN= 	rs.getString("ROLENAME_EN");
			
			HashMap<String, Object> groupHashTable = new HashMap<String, Object>();
			groupHashTable.put("GROUP_KEY", GROUP_KEY);
			groupHashTable.put("Id", ROLE_KEY);
			groupHashTable.put("Value_ar", ROLENAME_AR);
			groupHashTable.put("Value", ROLENAME_EN);
			lisTransferGroupRoles.add(groupHashTable);
			
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(dbUtil);
			DBUtil.closeRS(rs);
		}
		return lisTransferGroupRoles;
	}
	
	public void fillOrganizationsAndContacts(List<HashMap<String, Object>> listDep,
			List<HashMap<String, Object>> listUsers, String language, String currentDep, String sUserCode,Integer userId){
		DBUtil dbUtil = null;
		String department = "";
		String ISEXTERNAL = "";
		String UserRoleVariable = "";
		DBUtil dbUtil2 = null;
		ResultSet rs = null;
		ResultSet rs2= null;
		int department_id = 0;
		DBUtil dbUtil3 = null;
	    ResultSet rs3 = null;
		String isSender = "";
		String isSendAllEmp = "" ;
		long roleId = 0L;
		CTSCService ctscService = null;
		StringBuilder sqlQuery = new StringBuilder();
		String minister=" and u.USERCODE <>'m.alhogail' ";
		if(sUserCode.equalsIgnoreCase("aalsaaker")) {
			minister=" and 1=1 ";
		}
		try{
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			if(checkUserHasSendingRules(sUserCode))
			{
				department = sUserCode;
				UserRoleVariable = "1";
			}
			else
			{
//				Preference 	 preference  = ;   
//				currentDep =   preference.;
				department = CurrentCTSPreferences.getDefaultDepartmentByUser(userId+"");
				UserRoleVariable = "-1";
			}
			dbUtil3 = new DBUtil("dPortal");
			String strSQL = "SELECT * From CSUSERROLES WHERE USERKEY = " + userId;

		      roleId = new RoleAPI(department).getRole().getRoleID();
		      if (roleId != 0L) {
		        strSQL = strSQL + " AND ROLEKEY = " + roleId;
		      }
			rs3 = dbUtil3.execQuery(strSQL);
			if (rs3.next()){
				isSender = rs3.getString("STRUC_SENDER");
				isSendAllEmp = null;//rs3.getString("SEND_ALL_EMP");
			}
			
			
			dbUtil = new DBUtil("dPortal");
			
			
			System.out.println("department ==> "+department);
			
			System.out.println("isSender ==> "+isSender);
			System.out.println("isSendAllEmp=====> "+isSendAllEmp);
			
//			if (checkUserHasSendingRules()) {
//				department = userCode;
//				UserRoleVariable = "1";
//			} else {
//				if( !(ISEXTERNAL == null || ISEXTERNAL == "0") || department ==  null || department.trim().equalsIgnoreCase("")){
//					department = CurrentCTSPreferences.getUserDepartement();
//					System.out.println("department===> "+department);
//				}
// 				UserRoleVariable = "-1";
//			}
			
			
			
			
			RoleAPI rapi = new RoleAPI(department);
			if(rapi!=null  && rapi.getRole() != null ){
			department_id =(int) rapi.getRole().getRoleID();     //department_id====> 2634
			}
			
			
			if ("true".equals(isSender)) {
			/*sqlQuery.append("SELECT  RO.DKEY ROLEORGID, RO.ROLE_NAME ROLE_NAME, CSR.DESCRIPTION_AR ||'/' ||LB.BRANCH_NAME FULL_NAME_AR ,CSR.BRANCH_ID,CSR.AGENCY_CODE, RO.PARENT_ROLE PARENT_ROLE , "
					+ " CSR2.DKEY PARENT_ROLE_ID ,  NVL(SR.REC_DEPART_ID , CSR.DKEY) REC_DEPART_ID ,SR.REC_ORG_ID, NVL(SR.REC_DEPART_NAME , CSR.NAME) REC_DEPART_NAME , NVL2(SR.REC_DEPART_NAME, 'false' , 'true') DISABLE "
					+ " ,NVL(RO3.NODES , 0)NODES  FROM " + schema
					+ ".CTS_ROLE_ORG RO INNER JOIN "+schemaportal+ ".CSROLE CSR ON (RO.ROLE_NAME = CSR.NAME and ro.IS_DISABLE='false') INNER JOIN "+schema+".CTS_LOOKUP_BRANCH LB ON(CSR.BRANCH_ID = LB.BRANCH_ID) "
					+ "LEFT JOIN "+schemaportal+ ".CSROLE CSR2 ON(RO.PARENT_ROLE = CSR2.NAME) " + "INNER JOIN " + schema
					+ ".CTS_SEND_RULES SR ON(SR.REC_DEPART_NAME = CSR.NAME AND SR.SEND_DEPART_NAME = '" + department
					+ "')" + " LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM  " + schema
					+ ".CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 ON(RO3.ROLE_NAME = RO.ROLE_NAME) ");*/
			
			sqlQuery.append("SELECT  RO.DKEY ROLEORGID, RO.ROLE_NAME ROLE_NAME, CONCAT(CSR.DESCRIPTION_AR, '/', LB.BRANCH_NAME) as FULL_NAME_AR ,CSR.BRANCH_ID, RO.PARENT_ROLE PARENT_ROLE , "
					+ " CSR2.DKEY PARENT_ROLE_ID ,  ISNULL(SR.REC_DEPART_ID , CSR.DKEY) REC_DEPART_ID ,SR.REC_ORG_ID, ISNULL(SR.REC_DEPART_NAME , CSR.NAME) REC_DEPART_NAME , "
					+ " case when SR.REC_DEPART_NAME is null then 'false' else 'true' end as DISABLE "
					+ " ,0 NODES,CSR.ROLE_NUMBER  FROM " + schema
					+ ".CTS_ROLE_ORG RO INNER JOIN "+schemaportal+ ".CSROLE CSR ON (RO.ROLE_NAME = CSR.NAME and ro.IS_DISABLE='false') INNER JOIN "+schema+".CTS_LOOKUP_BRANCH LB ON(CSR.BRANCH_ID = LB.BRANCH_ID) "
					+ "LEFT JOIN "+schemaportal+ ".CSROLE CSR2 ON(RO.PARENT_ROLE = CSR2.NAME) " + "INNER JOIN " + schema
					+ ".CTS_SEND_RULES SR ON(SR.REC_DEPART_NAME = CSR.NAME AND SR.SEND_DEPART_NAME = '" + department
					+ "')" + " LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM  " + schema
					+ ".CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 ON(RO3.ROLE_NAME = RO.ROLE_NAME) ");
			}else
			{
				/*sqlQuery.append("select subtbl.*, csr.DESCRIPTION_AR ||'/' ||  LB.BRANCH_NAME  FULL_NAME_AR,csr.BRANCH_ID ,csrP.dkey PARENT_ROLE_ID  from ("+
						"SELECT RO.DKEY AS ROLEORGID, SR.REC_DEPART_NAME,  SR.REC_ORG_ID, SR.REC_DEPART_ID, RO.PARENT_ROLE FROM "+schema+".CTS_SEND_RULES SR INNER JOIN "+schema+".CTS_ROLE_ORG RO ON RO.ROLE_NAME = SR.REC_DEPART_NAME WHERE SEND_DEPART_NAME IN ('"
						+ department + "') AND " + "REC_DEPART_NAME" + " IN ('" + department + "') AND "
						+ "FLAG_RECEIVE" + " = 0 AND " + "SEND_ORG_ID" + " <> " + UserRoleVariable+
						" ) subtbl left join "+schemaportal+".CSROLE csrP on subtbl.PARENT_ROLE = csrP.name , "+schemaportal+".CSROLE csr  "
								+ " INNER JOIN "+schema+".CTS_LOOKUP_BRANCH LB ON (csr.BRANCH_ID = LB.BRANCH_ID) " + 
						"where csr.DKEY = subtbl.REC_DEPART_ID");*/
				
				
				sqlQuery.append("select CR.DKEY AS REC_DEPART_ID , CR.NAME AS REC_DEPART_NAME ,SR.REC_ORG_ID, cro.DKEY AS ROLEORGID ,"
			                + " '1' AS REC_ORG_ID ,cro.PARENT_ROLE AS PARENT_ROLE , CR.DESCRIPTION_AR  AS FULL_NAME_AR ,CR.BRANCH_ID AS BRANCH_ID , cro.PARENT_ROLE AS PARENT_ROLE_ID ,CR.ROLE_NUMBER "
			                + "from "+schemaportal+".CSROLE cr  , "+schema+".CTS_ROLE_ORG cro where CR.NAME = CRO.ROLE_NAME AND CR.NAME='"+department+"' ");
				
			}
			rs = dbUtil.execQuery(sqlQuery.toString());
			while (rs.next()){
				String receivingDep = rs.getString("REC_DEPART_NAME");
				if(!rs.getString("REC_ORG_ID").equalsIgnoreCase("-1"))
				{
					RoleAPI roleRec = new RoleAPI(receivingDep);
		            HashMap<String, Object> recipients    = new HashMap<String, Object>();
		            recipients.put("Id",  roleRec.getRole().getRoleID());
		            recipients.put("Value",CTSUtilities.getRoleFullName("en", roleRec.getRole())+" - "+roleRec.getRole().getRoleDescr());
		            recipients.put("Value_ar",CTSUtilities.getRoleFullName("ar", roleRec.getRole())+" - "+roleRec.getRole().getRoleName());
		            listDep.add(recipients);
				}
			}
			
			
			String sqlUserRole = "";
			
			if(isSendAllEmp != null && "true".equalsIgnoreCase(isSendAllEmp)){
				
				sqlUserRole = " SELECT u.dkey dkey, u.USERCODE USERCODE,  u.FIRSTNAME_AR FIRSTNAME_AR, (select cl.DESCRIPTION  from "+schemaportal+".csrole cl where cl.dkey = ur.rolekey) as NAME,   u.FIRSTNAME_AR||' '|| u.LASTNAME_AR FULL_NAME_AR,   ur.STRUC_RECEIVER STRUC_RECEIVER,   ur.STRUC_SENDER STRUC_SENDER,   ur.PRIVACY PRIVACY,   ur.ROLEKEY ROLEKEY , CR.DESCRIPTION_AR ROLE_NAME "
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
						+ "  where csr.DKEY = subtbl.REC_DEPART_ID))  ORDER BY u.dkey DESC ";
				

			}else{
				if ("true".equals(isSender)) {
			 /*
				sqlUserRole = " SELECT u.dkey dkey, u.USERCODE USERCODE,  u.FIRSTNAME_AR FIRSTNAME_AR, cr.NAME NAME, u.FIRSTNAME_AR||' '|| u.LASTNAME_AR FULL_NAME_AR,   ur.STRUC_RECEIVER STRUC_RECEIVER,   ur.STRUC_SENDER STRUC_SENDER,   ur.PRIVACY PRIVACY,   ur.ROLEKEY ROLEKEY, CR.DESCRIPTION_AR ROLE_NAME  "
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
					+ department_id + minister+"  ORDER BY u.dkey DESC ";*/

				
				sqlUserRole = " SELECT top 30 u.dkey dkey, u.USERCODE USERCODE, (select cl.DESCRIPTION  from "+schemaportal+".csrole cl where cl.dkey = ur.rolekey) as NAME, CONCAT(u.FIRSTNAME_AR, ' ', u.LASTNAME_AR) FULL_NAME_AR,   ur.STRUC_RECEIVER STRUC_RECEIVER,   ur.STRUC_SENDER STRUC_SENDER,   ur.PRIVACY PRIVACY,   ur.ROLEKEY ROLEKEY, CR.DESCRIPTION_AR ROLE_NAME  "
						+ " FROM "+schemaportal+ ".CSUSERROLES ur, "+schemaportal+ ".CSUSER u, "+schemaportal+ ".CSROLE CR  WHERE ur.USERKEY = u.dkey and ur.ROLEKEY = CR.DKEY and (ur.active = 'true' OR ur.active = '1')  "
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
						+ "  where csr.DKEY = subtbl.REC_DEPART_ID) TMP )  and ur.rolekey = "
						+ department_id +"  ORDER BY u.dkey DESC ";
				
				}else
				{
					
					  sqlUserRole = "select top 30 cu.dkey as dkey , cu.usercode as usercode , (select cl.DESCRIPTION  from "+schemaportal+".csrole cl where cl.dkey = cr.rolekey) as NAME, CONCAT(cu.FIRSTNAME_AR, ' ', cu.LASTNAME_AR) as  FULL_NAME_AR,"
			                    +" cr.struc_receiver , cr.struc_sender , cr.privacy , cr.rolekey  ,(select cl.DESCRIPTION_AR  from "+schemaportal+".csrole cl where cl.dkey = cr.rolekey)as role_name "
			                    +" from "+schemaportal+".csuser cu , "+schemaportal+".csuserroles cr  where cu.dkey = cr.userkey  and cr.ROLEKEY = "+rapi.getRole().getRoleID();
				}
			}
			dbUtil2 = new DBUtil("dPortal");

			rs2 = dbUtil2.execQuery(sqlUserRole);
			while(rs2.next())
			{
				HashMap<String, Object> recipientsContact    = new HashMap<String, Object>();
				recipientsContact.put("Id", rs2.getInt("DKEY")+"_"+rs2.getInt("ROLEKEY"));
				 recipientsContact.put("Value",rs2.getString("FULL_NAME_AR") + " - " + rs2.getString("NAME"));
				 recipientsContact.put("Value_ar",rs2.getString("FULL_NAME_AR") + " - " + rs2.getString("ROLE_NAME"));
		            listUsers.add(recipientsContact);
				
			}
			
			

		}catch(Exception e){
			e.printStackTrace();
		}
		
		finally{
			DBUtil.close(dbUtil);
			DBUtil.close(dbUtil2);
			DBUtil.closeRS(rs);
			DBUtil.closeRS(rs2);
			DBUtil.close(dbUtil3);
			DBUtil.closeRS(rs3);
		}
		
	}
	
	
	public void fillOrganizationsAndContactsold(List<HashMap<String, Object>> listDep,
			List<HashMap<String, Object>> listUsers, String language, String currentDep, String sUserCode,Integer userId) 
	{
		CTSCService ctscService = null;
		DBUtil dbUtil = null;
		DBUtil dbUtil2 = null;
		DBUtil dbUtil3 = null;
		ResultSet rs = null;
		ResultSet rs2 = null;
		ResultSet rs3 = null;
		String department = "";
		String roleIds = "";
		String UserRoleVariable = "";
		String isSender = "";
		String sqlQuery = "";
		try{
			dbUtil = new DBUtil("CTS");
			if(checkUserHasSendingRules())
			{
				department = CurrentESSession.getUserCode();
				UserRoleVariable = "1";
			}
			else
			{
//				Preference 	 preference  = ;
//				currentDep =   preference.;
				department = CurrentCTSPreferences.getDefaultDepartmentByUser(userId+"");
				UserRoleVariable = "-1";
			}
			isSender = CurrentESSession.getAttributeString("cts_user_is_sender", "false");
			System.out.println("isSender===> "+isSender);
//			if("true".equals(isSender))
//			{
			System.out.println("department ==> "+department);
			isSender = CurrentESSession.getAttributeString("cts_user_is_sender", "false");
			
			
			if(sUserCode.equalsIgnoreCase("m.alhogail")) {
				sqlQuery="SELECT 2638 AS ROLEORGID, '7' as REC_DEPART_NAME, 2638 as REC_ORG_ID, 2638 as REC_DEPART_ID, '7'as PARENT_ROLE FROM dual";
				
			}else {
				 sqlQuery = "SELECT RO." + RoleOrg.Table.DKEY + " AS ROLEORGID, SR."+OrganizationSendingRules.Table.REC_DEPART_NAME+", "
						+ " SR."+OrganizationSendingRules.Table.REC_ORG_ID + ", SR."+OrganizationSendingRules.Table.REC_DEPART_ID +", RO." + RoleOrg.Table.PARENT_ROLE 
						+ " FROM "+OrganizationSendingRules.Table.TableName+" SR INNER JOIN "
						+ RoleOrg.Table.TableName + " RO ON RO." +RoleOrg.Table.ROLE_NAME+" = SR."+OrganizationSendingRules.Table.REC_DEPART_NAME
						+ " WHERE "+OrganizationSendingRules.Table.SEND_DEPART_NAME+" IN ('" + department + "') AND "
						+ OrganizationSendingRules.Table.FLAG_RECEIVE+" = 0 AND " + OrganizationSendingRules.Table.SEND_ORG_ID + " <> " + UserRoleVariable 
						+ " UNION "
						+ "SELECT  SR."+OrganizationSendingRules.Table.DKEY+" AS ROLEORGID, SR."+OrganizationSendingRules.Table.REC_DEPART_NAME+", "
						+ " SR."+OrganizationSendingRules.Table.REC_ORG_ID + ", SR."+OrganizationSendingRules.Table.REC_DEPART_ID + ", SR."+OrganizationSendingRules.Table.REC_DEPART_NAME+" AS PARENT_ROLE"
						+ " FROM "+OrganizationSendingRules.Table.TableName + " SR"
						+ " WHERE "+OrganizationSendingRules.Table.SEND_DEPART_NAME+" IN ('" + department + "') AND "
						+ OrganizationSendingRules.Table.FLAG_RECEIVE+" = 0 "
						+ "AND SR."+OrganizationSendingRules.Table.REC_ORG_NAME+" ='-1' AND " + OrganizationSendingRules.Table.SEND_ORG_ID + " <> " + UserRoleVariable 
						+ "	UNION "
						+ "SELECT RO." + RoleOrg.Table.DKEY + " AS ROLEORGID, SR."+OrganizationSendingRules.Table.REC_DEPART_NAME+", "
						+ " SR."+OrganizationSendingRules.Table.REC_ORG_ID + ", SR."+OrganizationSendingRules.Table.REC_DEPART_ID +", RO." + RoleOrg.Table.PARENT_ROLE 
						+ " FROM "+OrganizationSendingRules.Table.TableName+" SR INNER JOIN "
						+ RoleOrg.Table.TableName + " RO ON RO." +RoleOrg.Table.ROLE_NAME+" = SR."+OrganizationSendingRules.Table.REC_DEPART_NAME
						+ " WHERE RO."+RoleOrg.Table.ROLE_NAME+" IN ('" + department + "')  AND " + OrganizationSendingRules.Table.SEND_ORG_ID + " <> " + UserRoleVariable ;
			}
		
			
			rs = dbUtil.execQuery(sqlQuery); 
			while(rs.next())
			{
				String receivingDep = rs.getString("REC_DEPART_NAME");
				if(!rs.getString("REC_ORG_ID").equalsIgnoreCase("-1"))
				{
					roleIds = roleIds + "" + rs.getString("ROLEORGID") + ",";
					RoleAPI roleRec = new RoleAPI(receivingDep);
					
		            HashMap<String, Object> recipients    = new HashMap<String, Object>();
		            recipients.put("Id",  roleRec.getRole().getRoleID());
		            recipients.put("Value",CTSUtilities.getRoleFullName("en", roleRec.getRole())+" - "+roleRec.getRole().getRoleDescr());
		            recipients.put("Value_ar",CTSUtilities.getRoleFullName("ar", roleRec.getRole())+" - "+roleRec.getRole().getRoleName());
		            listDep.add(recipients);
		            HashMap<String, Object> recipientsContact    = null;
		            
		            if(sUserCode.equalsIgnoreCase("m.alhogail")) {
		            	dbUtil3 = new DBUtil("dPortal");
		            	String sql="select  u.dkey,u.usercode,U.FIRSTNAME_AR,CR.ROLEKEY,R.NAME,R.DESCRIPTION_AR,R.DESCRIPTION from csuser u  ,csrole r, CSUSERROLES cr where r.dkey=CR.ROLEKEY and CR.USERKEY = u.dkey and CR.MINISTER_RECEIVER=1";
		            	rs3 = dbUtil3.execQuery(sql); 
		    			while(rs3.next())
		    			{
		    				recipientsContact    = new HashMap<String, Object>();
		    				recipientsContact.put("Id", rs3.getInt("DKEY")+"_"+rs3.getInt("ROLEKEY"));
							 recipientsContact.put("Value",rs3.getString("FIRSTNAME_AR") + " - " + rs3.getString("DESCRIPTION"));
							 recipientsContact.put("Value_ar",rs3.getString("FIRSTNAME_AR") + " - " + rs3.getString("DESCRIPTION_AR"));
					            listUsers.add(recipientsContact);
		    				
		    			}
		            }
		            else 
		            	if(roleRec.getRole().getRoleName().equals(department))
		            {
						for(UserAPI user: roleRec.getUsers())
						{
							if(!user.getUser().getUserCode().equalsIgnoreCase(CurrentESSession.getUserCode()) && !user.getUser().getUserCode().equalsIgnoreCase("guest"))
							{
								recipientsContact    = new HashMap<String, Object>();
								 recipientsContact.put("Id", (int) user.getUser().getUserID()+"_"+recipients.get("Id"));
								 recipientsContact.put("Value",user.getUser().getUserFirstName() + " - " + recipients.get("Value"));
								 recipientsContact.put("Value_ar",user.getUser().getUserFirstName() + " - " + recipients.get("Value_ar"));
						            listUsers.add(recipientsContact);
							}
						} 
		            }
				}
			}
			
			roleIds = roleIds.substring(0, roleIds.length() -1);
			String sqlQuery2 = "";
			if(sUserCode.equalsIgnoreCase("m.alhogail")) {
				sqlQuery2 = "";
			}else {
			sqlQuery2 = "SELECT * from "+RoleOrg.Table.TableName+ " WHERE "+RoleOrg.Table.DKEY+" NOT IN ("+ roleIds + ")";
			}
			dbUtil2 = new DBUtil(dbUtil.getDBName());
			rs2 = dbUtil2.execQuery(sqlQuery2);
			while(rs2.next())
			{
				String roleName    = rs2.getString("ROLE_NAME");
				RoleAPI roleRec = new RoleAPI(roleName);
				
				HashMap<String, Object> recipientsRole2    = new HashMap<String, Object>();
				recipientsRole2.put("Id", (int) roleRec.getRole().getRoleID());
				recipientsRole2.put("Value",CTSUtilities.getRoleFullName("en", roleRec.getRole())+" - "+roleRec.getRole().getRoleDescr());
				recipientsRole2.put("Value_ar",CTSUtilities.getRoleFullName("ar", roleRec.getRole())+" - "+roleRec.getRole().getRoleName());
	            listDep.add(recipientsRole2);
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		finally{
			DBUtil.close(dbUtil);
			DBUtil.close(dbUtil2);
			DBUtil.close(dbUtil3);
			DBUtil.closeRS(rs);
			DBUtil.closeRS(rs2);
			DBUtil.closeRS(rs3);
		}
	}
	//changed by mahmoud abdelsattar for new IPAD
	public static void getoolbarItemsIcons() throws Exception{
		quickActionsIcon = new ArrayList<HashMap<String, String>>();
		actionsIcon = new ArrayList<HashMap<String, String>>();
		inboxesIcon = new ArrayList<HashMap<String, String>>();
		List<HashMap>  toolbarItemsList    = new ArrayList<HashMap>();
		HashMap        toolbarHashMap      = null;
		List<HashMap>  toolbarItemsListChi = new ArrayList<HashMap>();
		HashMap        toolbarHashMapChi   = null;
		HashMap		   controlHashMap	   = null;
			
		//XML CTSMobileConfig Param
		String param 				       = clsStaticData.getServiceParamValue("ctsc", "CTSMobileConfig", "");
//		Template template			       = new Template();
//			param 							   = template.fillESVariables(param);
		List<Element> eltRoot 			   = new clsJDOM(param).getRootElement().getChildren(); 
		List<Element> eltChildName		   = null;
		String name					       = null;
		String children					   = null;
	    String label					   = null;
		HashMap childrenInput	           = null;
		String nameChildren				   = null;
		Boolean	display;
		Boolean	quickAction;
		Boolean showInOfflineMode;
		try{
			HashMap<String, String> actionIcon = new HashMap<String, String>();
			for (Element eltAction : eltRoot){
				
				childrenInput  = null;
				toolbarHashMap = new HashMap();
				name	  	   = eltAction.getAttributeValue("Name");
				children  	   = eltAction.getAttributeValue("Children");
				if(children.equals("true")){
					controlHashMap	  = new HashMap();
					controlHashMap.put("CustomToolbarItems", null);
				    eltChildName 	  = eltAction.getChildren("NODE");
					for(Element eltNames : eltChildName){
						quickAction       = Boolean.valueOf(eltNames.getAttributeValue("QuickAction"));
						
						String base64Image = "";
						BASE64Encoder encoder =new BASE64Encoder();
						String url = clsStaticData.getServiceParamValue("ctsc", "RootDirectoryPath", "");
						if(eltNames.getAttribute("icon")!=null){
						url = url+eltNames.getAttribute("icon").getValue();
						url = url.replace("ctsext", "ipdaCts");
					 	File file = new File(url);
					 	try (FileInputStream imageInFile = new FileInputStream(file)) {
					 	    // Reading a Image file from file system
					 	    byte imageData[] = new byte[(int) file.length()];
					 	    imageInFile.read(imageData);
					 	    base64Image = new String(encoder.encode(imageData));
					 	} catch (Exception e) {
					 		e.printStackTrace();
					 	}	
						}
						actionIcon = new HashMap<String, String>();
						actionIcon.put("Name", eltNames.getAttribute("Name").getValue());
						actionIcon.put("ImageUrl", base64Image);
						if(eltNames.getAttribute("icon")==null){
							actionIcon.put("ImageUrl2", "");
						}
						else{
							actionIcon.put("ImageUrl2", eltNames.getAttribute("icon").getValue().replace("ctsext", "ipdaCts"));
						}
					
					
						actionsIcon.add(actionIcon);
						if(quickAction) {
							quickActionsIcon.add(actionIcon);
						}
					}
				}
				quickAction    = Boolean.valueOf(eltAction.getAttributeValue("QuickAction"));
				
				String base64Image = "";
				BASE64Encoder encoder = new BASE64Encoder();
				String url = clsStaticData.getServiceParamValue("ctsc", "RootDirectoryPath", "");
				if(eltAction.getAttribute("icon")!=null){
				url = url+eltAction.getAttribute("icon").getValue();
				url = url.replace("ctsext", "ipdaCts");
			 	File file = new File(url);
			 	try (FileInputStream imageInFile = new FileInputStream(file)) {
			 	    // Reading a Image file from file system
			 	    byte imageData[] = new byte[(int) file.length()];
			 	    imageInFile.read(imageData);
			 	    base64Image = encoder.encode(imageData);
			 	} catch (Exception e) {
			 		e.printStackTrace();
			 	}	
				}
				actionIcon = new HashMap<String, String>();
				actionIcon.put("Name", eltAction.getAttribute("Name").getValue());
				actionIcon.put("ImageUrl", base64Image);
				if(eltAction.getAttribute("icon")==null){
					actionIcon.put("ImageUrl2", "");
				}else{
				actionIcon.put("ImageUrl2", eltAction.getAttribute("icon").getValue().replace("ctsext", "ipdaCts"));
				}
				actionsIcon.add(actionIcon);
				if(quickAction) {
					quickActionsIcon.add(actionIcon);
				}
			}
		} 
			catch (Exception e)
		{
			e.printStackTrace();
		}
		
		String inboxParam 				       = clsStaticData.getServiceParamValue("ctsc", "CTSTreeMobile", "");
		List<Element> inboxRoot 			   = new clsJDOM(inboxParam).getRootElement().getChildren();
		String categoryName = "";
		String imageUrl = "";
		String ImageUrl2 ="";
		try{
		for (Element inbox : inboxRoot){
			HashMap<String, String> inboxElem = new HashMap<String, String>();
			inboxElem.put("CategoryName", inbox.getAttribute("name").getValue());
			inboxElem.put("ImageUrl2", inbox.getAttribute("icon").getValue());
			String inboxId = inbox.getAttribute("id").getValue();
			String contextUrl = clsStaticData.getServiceParamValue("ctsc", "RootDirectoryPath", "");
			String url = "";
			String base64Image = "";
			BASE64Encoder encder = new BASE64Encoder();
			url = contextUrl+inbox.getAttribute("icon").getValue();
			url = url.replace("ctsext", "ipdaCts");
		 	File file = new File(url);
		 	try (FileInputStream imageInFile = new FileInputStream(file)) {
		 	    // Reading a Image file from file system
		 	    byte imageData[] = new byte[(int) file.length()];
		 	    imageInFile.read(imageData);
		 	    base64Image =encder.encode(imageData);
		 	} catch (Exception e) {
		 		e.printStackTrace();
		 	}
		 	inboxElem.put("ImageUrl",base64Image);
		 	inboxElem.put("InboxId",inboxId);
		 	inboxesIcon.add(inboxElem);
		}
		}catch (Exception e){
			e.printStackTrace();
		}
	}
	
	private static boolean checkUserHasSendingRules(String sUserCode) {
		Boolean result = Boolean.valueOf(false);
		DBUtil dbUtil = null;
		CTSCService ctscService = null;
		ResultSet rs = null;
		try {
			dbUtil = new DBUtil("CTS");
			String sql = "select count(1) depCount from CTS_SEND_RULES_LAN where SEND_ORG_ID = -1 AND SEND_DEPART_NAME = '"
					+ sUserCode + "'";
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
	
}
