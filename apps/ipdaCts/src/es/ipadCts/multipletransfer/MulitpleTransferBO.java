package es.ipadCts.multipletransfer;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import ects.cls.bo.transfer.impl.TransferBOImpl;
import es.cls.core.clsStaticData;
import es.cls.core.control.impl.ControlDateHijri;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.MOE.apps.MOMRA.src.es.cls.ctsc.objects.transfer.TransferData;
import es.cls.ctsc.objects.Preference;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.fld.Folder;
import es.cls.services.CTSCService;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.result.ResultVO;

public class MulitpleTransferBO extends BaseAction {
	String userCode = null;

	// public Object sendTransfers(MultipleTransfers transfers) throws Exception
	//changed by mahmoud abdelsattar for new IPAD
	//new modify
	public ResultVO sendTransfers(MultiTransfersReqVO multiTransfersReqVO, String typeOfTransfer) throws Exception {
		
		
		TransferData transferData = null;
		DBUtil db = null;
		String transferId = null;
		PreparedStatement ps = null;
		String sql = "";
		ResultSet rs = null;
		ResultSet res = null;
		String folderId = null;
		StringBuffer buffer = new StringBuffer();
		TransferNode tmpNode = new TransferNode();
		Folder folder = null;
		TransferNode[] transfers;
		Transfer parentTransfer = null;
		// String userId = null;
		// String userName = null;
		String tmpId = null;
		String tmpName = null;
		String type = "";
		boolean isUser = Boolean.TRUE;
		Preference preference = null;
		String defaultDepart = null;
		ResultVO resultVO = new ResultVO();
		String tmpDate = null;
		DateFormat format = new SimpleDateFormat("MM/dd/yyyy");
		DateFormat hijriFormat = new SimpleDateFormat("MM-dd-yyyy");
		SimpleDateFormat dueDateFormat = new SimpleDateFormat("yyyyMMdd");
		Date date = null;
		String hijriDueDate = "";
		userCode = multiTransfersReqVO.getToken();
//		userCode = CTSServiceUtil.validate(multiTransfersReqVO.getToken());
//		userCode = multiTransfersReqVO.getToken();
		CTSCService ctscService = null;
		RoleAPI toDept = null;
		String toRoleName = "";
		try {
			// ObjectMapper objectMapper = new ObjectMapper();
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			// MultipleTransfers multipleTransfers =
			// objectMapper.readValue(json.toString(), MultipleTransfers.class);

			folderId = multiTransfersReqVO.getCorrespondenceId();
			transferId = multiTransfersReqVO.getTransferId();
			transfers = multiTransfersReqVO.getTransfers();
			//Mahmoud
//			if (!validStringWithDigitData(folderId) || !validStringWithDigitData(transferId) ){
//				resultVO.setErrorMessage("invalid input values");
//				resultVO.setStatus(0);
//				return resultVO;
//			}
			
			for (int i = 0; i<transfers.length; i++){
				String destId = transfers[i].getDestinationId();
//				if (!validStringWithDigitData(destId)){
//					resultVO.setErrorMessage("invalid input values");
//					resultVO.setStatus(0);
//					return resultVO;
//				}
			}
			
			folder = new Folder(folderId);
			folder.setId(folderId);
			parentTransfer = new Transfer(transferId);
			db = new DBUtil();

			preference = CurrentCTSPreferences.getCTSUserPreference(userCode);
			defaultDepart = preference.getDefaultDepartment();
			sql = "SELECT TRANSFER_TYPE type from " + schema + ".CTS_TRANSFER where DKEY = ?";
			
			//Mahmoud
			
			ps =  db.getConnection().prepareStatement(sql);
			ps.setString(1, transferId);
		
			res = ps.executeQuery();
			while (res != null && res.next()) {
				type = res.getString("type");
			}
			long userDept = 0;
			
			JSONObject mainObj = new JSONObject();
		
			mainObj.put("token", CurrentESSession.getUserCode());
			mainObj.put("document", folderId);
			mainObj.put("parentTransfer", transferId);
			mainObj.put("CConly", "false");
			mainObj.put("menuMode", "Inbox");
			
			JSONArray arr = new JSONArray();
			for (int i = 0; i < transfers.length; i++)
			{
				JSONObject tranObj = new JSONObject();
				tmpNode = new TransferNode();
				tmpNode = transfers[i];
				if(tmpNode.getDestinationId()!=null && !tmpNode.getDestinationId().isEmpty())
				{
				tmpId = tmpNode.getDestinationId();
			
				if(tmpId.indexOf("_") > 0)
				{
					tranObj.put("RecipientIsContact", "true");
					String [] tm = tmpId.split("_");
					tmpId = tm[1]+"_"+tm[0];
				}
				else
				{
					tranObj.put("RecipientIsContact", "false");
				}
				
				if (tmpNode.getNote() != null && tmpNode.getNote().length() > 1) 
				{
					tranObj.put("Comments", tmpNode.getNote());
				}
				else
				{
					tranObj.put("Comments", "");
				}
				tranObj.put("CCed", "false");
				tranObj.put("PublicComment", "");
				
				tranObj.put("Purpose", tmpNode.getPurposeId());
				tranObj.put("Priority",1);
				tranObj.put("RecipientIsGroup", "");
				tranObj.put("RecipientGctId", tmpId);
				tranObj.put("genericId", tmpId);
				tranObj.put("isExternal", "false");
				tranObj.put("menuMode", "Inbox");
				tranObj.put("isFollowUp", "false");
				arr.put(tranObj);
				}
				if(tmpNode.getCcIds()!=null && tmpNode.getCcIds() != "")
				{
					String[] CCInternal = tmpNode.getCcIds().split(",");
					for(int j=0;j<CCInternal.length;j++)
					{
						tmpId = CCInternal[j];
						tranObj = new JSONObject();
						if(CCInternal[j].indexOf("_") > 0)
						{
							tranObj.put("RecipientIsContact", "true");
							String [] tm = CCInternal[j].split("_");
							tmpId = tm[1]+"_"+tm[0];
						}
						else
						{
							tranObj.put("RecipientIsContact", "false");
						}
						
						if (tmpNode.getNote() != null && tmpNode.getNote().length() > 1) 
						{
							tranObj.put("Comments", tmpNode.getNote());
						}
						else
						{
							tranObj.put("Comments", "");
						}
						tranObj.put("CCed", "true");
						tranObj.put("PublicComment", "");
						
						tranObj.put("Purpose", tmpNode.getPurposeId());
						tranObj.put("Priority",1);
						tranObj.put("RecipientIsGroup", "");
						tranObj.put("RecipientGctId", tmpId);
						tranObj.put("genericId", tmpId);
						tranObj.put("isExternal", "false");
						tranObj.put("menuMode", "Inbox");
						tranObj.put("isFollowUp", "false");
						arr.put(tranObj);
					}
				}
			}
			
//				if(ccinternal!= null)
//				{
//					String [] CCInternal = ccinternal.split(",");
//					for(int i = 0 ; i < CCInternal.length;i++)
//					{
//						tranObj = new JSONObject();
//						tranObj.put("CCed", "true");
//						tranObj.put("PublicComment", "");
//						tranObj.put("Comments", "");
//						tranObj.put("Purpose", 1);
//						tranObj.put("Priority",1);
//						tranObj.put("RecipientIsContact", "false");
//						tranObj.put("RecipientIsGroup", "");
//						tranObj.put("RecipientGctId", CCInternal[i]);
//						tranObj.put("genericId", CCInternal[i]);
//						tranObj.put("menuMode", "Inbox");
//						tranObj.put("isFollowUp", "false");
//						tranObj.put("isExternal", "false");
//						arr.put(tranObj);
//					}
//				}
			 
				TransferBOImpl theBO = new TransferBOImpl();
				mainObj.put("transfers", arr);
					String result = theBO.CreateMultiTransfer(mainObj.toString(),false);
			
			
//			for (int i = 0; i < transfers.length; i++) {
//				userDept = 0;
//				transferData = null;
//
//				tmpNode = new TransferNode();
//				tmpNode = transfers[i];
//				tmpId = "";
//
//				if (tmpNode.getDestinationId() != null || tmpNode.getDestinationId() != null) {
//					buffer = new StringBuffer();
//					tmpId = tmpNode.getDestinationId();
//					if (tmpId.indexOf("_") > 0) {
//						userDept = Long.parseLong(tmpId.substring(tmpId.indexOf("_") + 1));
//						tmpId = tmpId.substring(0, tmpId.indexOf("_"));
//						toDept = new RoleAPI(userDept);
//						toRoleName = toDept.getRole().getRoleName();
//						isUser = true;
//					} else {
//						isUser = false;
//					}
//					if (isUser == true) {
//						sql = "SELECT * from  " + db.getDBShema() + ".CSUSER where DKEY = " + tmpId;
//						res = db.execQuery(sql);
//						while (res != null && res.next()) {
//							tmpName = res.getString("usercode");
//						}
//					} else {
//						sql = "SELECT * from  " + db.getDBShema() + ".CSROLE where dkey = " + tmpId;
//						rs = db.execQuery(sql);
//						while (rs != null && rs.next()) {
//							tmpName = rs.getString("name");
//						}
//					}
//
//					buffer.append("<TRANSFER>\n");
//					if (type.equals("TO")) {
//						if (isUser) {
//							buffer.append("  <TO> \n <USER><![CDATA[" + tmpName + "]]></USER>\n");
//							buffer.append("  </TO> \n");
//						} else {
//							buffer.append("  <TO> \n <ROLE><![CDATA[" + tmpName + "]]></ROLE>\n");
//							buffer.append("  </TO> \n");
//						}
//						buffer.append("<CC> \n");
//						buffer.append("  </CC> \n");
//					}
//					if (type.equals("CC")) {
//						buffer.append("<TO> \n");
//						buffer.append("  </TO> \n");
//						if (isUser) {
//							buffer.append("  <CC> \n <USER><![CDATA[" + tmpName + "]]></USER>\n");
//							buffer.append("  </CC> \n");
//						} else {
//							buffer.append("  <CC> \n <ROLE><![CDATA[" + tmpName + "]]></ROLE>\n");
//							buffer.append("  </CC> \n");
//						}
//					}
//
//					buffer.append("  <HIDEATTS> \n");
//					buffer.append("  </HIDEATTS> \n");
//					buffer.append("  <ATTS> \n");
//					buffer.append("  </ATTS> \n");
//					buffer.append("  <PURPOSE><![CDATA[" + tmpNode.getPurposeId() + "]]></PURPOSE>\n");
//					// tmpDate = formatedDate(tmpNode.getDueDate());
//
//					tmpDate = dueDateFormat.format(format.parse(tmpNode.getDueDate()));
//
//					buffer.append("  <DUEDATE><![CDATA[" + tmpDate + "]]></DUEDATE>");
//					buffer.append(
//							"  <CREATED_BY_ORGANIZATION><![CDATA[" + defaultDepart + "]]></CREATED_BY_ORGANIZATION>");
//					String testt = arabicToDecimal(tmpNode.getDueDate());
//					// if(tmpNode.)
//					String test = formatedDate(testt);
//					date = hijriFormat.parse(test);
//
//					hijriDueDate = ControlDateHijri.getHijriDate(date, "MM-dd-yyyy");
//					buffer.append("  <HIJRIDUEDATE><![CDATA[" + hijriDueDate + "]]></HIJRIDUEDATE>");
//
//					buffer.append("	 <PRIORITY><![CDATA[1]]></PRIORITY>"); // Default
//																			// value
//					if (tmpNode.getNote() != null && tmpNode.getNote().length() > 1) {
//						buffer.append("        <SUBJECT><![CDATA[ " + tmpNode.getNote() + " ]]></SUBJECT>\n"); // Should
//																												// be
//																												// tmpNode.getTransferSubject()
//					}
//					buffer.append("        <TRANSFERDESTTYPE><![CDATA[ " + tmpNode.getTransferDestType()
//							+ " ]]></TRANSFERDESTTYPE>\n");
//					/*
//					 * buffer.append("        <NOTES><![CDATA[ "+
//					 * tmpNode.getNote() +" ]]></NOTES>\n");
//					 */
//					buffer.append("     </TRANSFER>\n");
//					// MBA
//					// if (isUser)
//					// transferData = new TransferData(parentTransfer,
//					// buffer.toString(),userDept);
//					// else
//					transferData = new TransferData(parentTransfer, buffer.toString());
//					System.out
//							.println("defaultDepart ---" + defaultDepart + "---------Mohalab------------" + toRoleName);
//					if (typeOfTransfer.equalsIgnoreCase("directTransfer"))
//						transferData.createTransfersTablet(userCode, defaultDepart, toRoleName);
//					else
//						transferData.createRedirectTransfersTablet(userCode, defaultDepart, toRoleName);
//				}
//				if (tmpNode.getCcIds() != "") {
//					// buffer = new StringBuffer();
//					tmpId = tmpNode.getCcIds();
//					tmpNode.getCcIds().split(",");
//					String[] tmpIdCC = tmpNode.getCcIds().split(",");
//					for (int j = 0; j < tmpIdCC.length; j++) {
//						buffer = new StringBuffer();
//						if (tmpIdCC[j].split("_").length != 1) {
//							userDept = 0;
//							tmpId = "";
//							userDept = Long
//									.parseLong(tmpIdCC[j].toString().substring(tmpIdCC[j].toString().indexOf("_") + 1));
//							tmpId = tmpIdCC[j].toString().substring(0, tmpIdCC[j].toString().indexOf("_"));
//							isUser = true;
//						} else {
//							// tmpId="";
//							tmpId = tmpIdCC[j].toString();
//							isUser = false;
//						}
//						if (isUser == true) {
//							sql = "SELECT * from  " + db.getDBShema() + ".CSUSER where DKEY = " + tmpId;
//							res = db.execQuery(sql);
//							while (res != null && res.next()) {
//								tmpName = res.getString("usercode");
//							}
//						} else {
//							sql = "SELECT * from  " + db.getDBShema() + ".CSROLE where dkey = " + tmpId;
//							rs = db.execQuery(sql);
//							while (rs != null && rs.next()) {
//								tmpName = rs.getString("name");
//							}
//						}
//
//						buffer.append("<TRANSFER>\n");
//						if (isUser) {
//							buffer.append("  <CC> \n <USER><![CDATA[" + tmpName + "]]></USER>\n");
//							buffer.append("  </CC> \n");
//						} else {
//							buffer.append("  <CC> \n <ROLE><![CDATA[" + tmpName + "]]></ROLE>\n");
//							buffer.append("  </CC> \n");
//						}
//						buffer.append("<TO> \n");
//						buffer.append("  </TO> \n");
//						buffer.append("  <HIDEATTS> \n");
//						buffer.append("  </HIDEATTS> \n");
//						buffer.append("  <ATTS> \n");
//						buffer.append("  </ATTS> \n");
//						buffer.append("  <PURPOSE><![CDATA[" + tmpNode.getPurposeId() + "]]></PURPOSE>\n");
//						// tmpDate = formatedDate(tmpNode.getDueDate());
//
//						tmpDate = dueDateFormat.format(format.parse(tmpNode.getDueDate()));
//
//						buffer.append("  <DUEDATE><![CDATA[" + tmpDate + "]]></DUEDATE>");
//						buffer.append("  <CREATED_BY_ORGANIZATION><![CDATA[" + defaultDepart
//								+ "]]></CREATED_BY_ORGANIZATION>");
//						String testt = arabicToDecimal(tmpNode.getDueDate());
//						// if(tmpNode.)
//						String test = formatedDate(testt);
//						date = hijriFormat.parse(test);
//
//						hijriDueDate = ControlDateHijri.getHijriDate(date, "MM-dd-yyyy");
//						buffer.append("  <HIJRIDUEDATE><![CDATA[" + hijriDueDate + "]]></HIJRIDUEDATE>");
//
//						buffer.append("	 <PRIORITY><![CDATA[1]]></PRIORITY>"); // Default
//																				// value
//						if (tmpNode.getNote() != null && tmpNode.getNote().length() > 1) {
//							buffer.append("        <SUBJECT><![CDATA[ " + tmpNode.getNote() + " ]]></SUBJECT>\n"); // Should
//																													// be
//																													// tmpNode.getTransferSubject()
//						}
//						buffer.append("        <TRANSFERDESTTYPE><![CDATA[ " + tmpNode.getTransferDestType()
//								+ " ]]></TRANSFERDESTTYPE>\n");
//						/*
//						 * buffer.append("        <NOTES><![CDATA[ "+
//						 * tmpNode.getNote() +" ]]></NOTES>\n");
//						 */
//						buffer.append("     </TRANSFER>\n");
//						// MBA
//						// if (isUser)
//						// transferData = new TransferData(parentTransfer,
//						// buffer.toString(),userDept);
//						// else
//						transferData = new TransferData(parentTransfer, buffer.toString());
//						if (typeOfTransfer.equalsIgnoreCase("directTransfer"))
//							transferData.createTransfersTablet(userCode, defaultDepart, toRoleName);
//						else
//							transferData.createRedirectTransfersTablet(userCode, defaultDepart, toRoleName);
//
//					}
//				}
//
//			}

			resultVO.setErrorMessage(null);
			resultVO.setStatus(1);
		} catch (Exception e) {
			resultVO.setErrorMessage("Error while sending the transfer");
			resultVO.setStatus(0);
			e.printStackTrace();
		} finally {
			DBUtil.closePrepareStatement(ps);
			DBUtil.closeRS(rs);
			DBUtil.closeRS(res);
			// rs.close();
			// res.close();
			DBUtil.close(db);
		}
	
		return resultVO;
	}
//edited by mahmoud abdelsattar
	public ResultVO redirectTransfers(MultiTransfersReqVO multiTransfersReqVO, String typeOfTransfer) throws Exception {
		ResultVO resultVO = new ResultVO();

		Map<String, String> transferData = new HashMap<String, String>();
		String folderId = multiTransfersReqVO.getCorrespondenceId();
		String transferId = multiTransfersReqVO.getTransferId();
		String sql = "SELECT * FROM CTS_FOLDER_TRANSFER WHERE FOLDER_ID = " + folderId + " AND TRANSFER_ID = "
				+ transferId;
		SqlTool.selectOneRecordToMap("CTS", sql, transferData);
		String ISEXTERNAL = transferData.get("transferData");
		String TRANSFER_TO_DEPT = transferData.get("TRANSFER_TO_DEPT");
		String TYPE = transferData.get("TYPE");
		String ACCEPTED = transferData.get("ACCEPTED");
		String TRANSFER_STATUS = transferData.get("TRANSFER_STATUS");
		String TRANSFER_PURPOSE = transferData.get("TRANSFER_PURPOSE");
		String TRANSFER_TYPE = transferData.get("TRANSFER_TYPE");

		if (ISEXTERNAL != null && ISEXTERNAL.equalsIgnoreCase("1")
				&& !isSendtoInetgeratedamanat(TRANSFER_TO_DEPT).equalsIgnoreCase("")) {
			resultVO.setErrorMessage(
					"\u0644\u0627 \u064A\u0645\u0643\u0646\u0643 \u062A\u0639\u062F\u064A\u0644 \u0627\u0644\u0645\u0639\u0627\u0645\u0644\u0629");
			resultVO.setStatus(0);
			return resultVO;
		}
		if (!TYPE.equals("Outgoing"))
			if ((!ACCEPTED.equals("0") && TRANSFER_STATUS.equals("Inbox"))) {
				resultVO.setErrorMessage(
						"\u0627\u0644\u0625\u062D\u0627\u0644\u0627\u062A \u0645\u0633\u062A\u0644\u0645\u0629 \u0645\u0633\u0628\u0642\u0627\u064B");
				resultVO.setStatus(0);
				return resultVO;
			}
		if (!ischeckedout(folderId)) {
			resultVO.setErrorMessage(
					"\u0644\u0627 \u064A\u0645\u0643\u0646\u0643 \u0625\u062D\u0627\u0644\u0629 \u0647\u0630\u0647 \u0627\u0644\u0645\u0631\u0627\u0633\u0644\u0629 \u0628\u0633\u0628\u0628 \u0633\u062D\u0628 \u0627\u0644\u0645\u0644\u0641. \u0639\u0644\u064A\u0643 \u0625\u0645\u0627 \u062A\u062D\u0631\u064A\u0631 \u0627\u0644\u0645\u0644\u0641 \u0623\u0648 \u062A\u062C\u0627\u0647\u0644 \u0627\u0644\u0633\u062D\u0628");
			resultVO.setStatus(0);
			return resultVO;
		}
		if (!TRANSFER_PURPOSE.equals("29") && !TRANSFER_TYPE.equals("CC")) {
			resultVO =  sendTransfers(multiTransfersReqVO, typeOfTransfer);
			
		} else {
			resultVO.setErrorMessage(
					"\u0644\u0627 \u064A\u0645\u0643\u0646\u0643 \u0625\u0643\u0645\u0627\u0644 \u0647\u0630\u0647 \u0627\u0644\u0625\u062D\u0627\u0644\u0629 \u0644\u0623\u0646\u0647\u0627 \u0646\u0633\u062E\u0629");
			resultVO.setStatus(0);
		}

		return resultVO;
	}

	private String isSendtoInetgeratedamanat(String deptId) {
		final String alriyad_val = "7424";
		final String jeddi_val = "7497";
		final String maka_val = "7568";
		final String dmam_val = "7730";
		final String aseer_val = "7980";
		final String alhasa_val = "8020";
		String inputValue_val = "";
		if (deptId != null) {
			switch (deptId) {
			case alriyad_val:
				inputValue_val = "Ø§Ù…Ø§Ù†Ø© Ù…Ù†Ø·Ù‚Ø© Ø§Ù„Ø±ÙŠØ§Ø¶";
				break;
			case jeddi_val:
				inputValue_val = "Ø§Ù…Ø§Ù†Ù‡ Ù…Ø­Ø§Ù�Ø¸Ø© Ø¬Ø¯Ù‡";
				break;
			case maka_val:
				inputValue_val = "Ø§Ù…Ø§Ù†Ù‡ Ø§Ù„Ø¹Ø§ØµÙ…Ù‡ Ø§Ù„Ù…Ù‚Ø¯Ø³Ù‡";
				break;
			case dmam_val:
				inputValue_val = "Ø§Ù…Ø§Ù†Ø© Ø§Ù„Ù…Ù†Ø·Ù‚Ø© Ø§Ù„Ø´Ø±Ù‚ÙŠØ©";
				break;
			case aseer_val:
				inputValue_val = "Ø§Ù…Ø§Ù†Ø© Ù…Ù†Ø·Ù‚Ø© Ø¹Ø³ÙŠØ±";
				break;
			case alhasa_val:
				inputValue_val = "Ø£Ù…Ø§Ù†Ø© Ù…Ø­Ø§Ù�Ø¸Ù‡ Ø§Ù„Ø§Ø­Ø³Ø§Ø¡";
				break;
			}
		}
		return inputValue_val;
	}

	public boolean ischeckedout(String folderId) throws Exception {
		String transferId = "";
		transferId = SqlTool.selectOneString("CTS", "select GET_DOCUMENT_LAST_TRANSFER(" + folderId + ") from dual");
		Transfer transfer = new Transfer(transferId);
		String toDept = transfer.getStringAttribute("TRANSFER_TO_DEPT", "");
		String status = transfer.getStringAttribute("TRANSFER_STATUS", "");
	
		boolean result = true;
		if (status.equalsIgnoreCase("Inbox")  ){
			String ctsDepartments = CurrentESSession.getAttributeString("ctsDepartments", "");
			
			if (ctsDepartments != null) {
				String[] departs = ctsDepartments.split(",");
				if (departs != null) {
					for (String name : departs) {
						if (name.equalsIgnoreCase("'" + toDept + "'")) {
							result = false;
							break;
						}
					}
				}
			}
		}

		return result;
	}

	public String formatedDate(String str) {
		// String str = "08/23/2015";
		String time = "";
		String[] ar;
		int i = 0;

		for (String retval : str.indexOf("/") > 0 ? str.split("/")
				: str.indexOf("\\") > 0 ? str.split("\\") : str.indexOf("-") > 0 ? str.split("-") : null) {
			if (i == 0) {
				time = retval;
			} else {
				time = time + "-" + retval;
			}
			i++;
		}
		return time;
	}
	private boolean validStringWithDigitData(String str){
		boolean res = true;
		if (StringUtils.isBlank(str) || !str.matches("[0-9]+"))
			return false;
		return res;
	}
	
	
	public ResultVO sendTransfersNewDes(MultiTransfersReqVO multiTransfersReqVO, String typeOfTransfer) throws Exception {
		
		
		TransferData transferData = null;
		DBUtil db = null;
		String transferId = null;
		PreparedStatement ps = null;
		String sql = "";
		ResultSet rs = null;
		ResultSet res = null;
		String folderId = null;
		StringBuffer buffer = new StringBuffer();
		TransferNode tmpNode = new TransferNode();
		Folder folder = null;
		TransferNode[] transfers;
		Transfer parentTransfer = null;
		// String userId = null;
		// String userName = null;
		String tmpId = null;
		String tmpName = null;
		String type = "";
		boolean isUser = Boolean.TRUE;
		Preference preference = null;
		String defaultDepart = null;
		ResultVO resultVO = new ResultVO();
		String tmpDate = null;
		DateFormat format = new SimpleDateFormat("MM/dd/yyyy");
		DateFormat hijriFormat = new SimpleDateFormat("MM-dd-yyyy");
		SimpleDateFormat dueDateFormat = new SimpleDateFormat("yyyyMMdd");
		Date date = null;
		String hijriDueDate = "";
		userCode = multiTransfersReqVO.getToken();
//		userCode = CTSServiceUtil.validate(multiTransfersReqVO.getToken());
//		userCode = multiTransfersReqVO.getToken();
		CTSCService ctscService = null;
		RoleAPI toDept = null;
		String toRoleName = "";
		try {
			// ObjectMapper objectMapper = new ObjectMapper();
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			// MultipleTransfers multipleTransfers =
			// objectMapper.readValue(json.toString(), MultipleTransfers.class);

			folderId = multiTransfersReqVO.getCorrespondenceId();
			transferId = multiTransfersReqVO.getTransferId();
			transfers = multiTransfersReqVO.getTransfers();
			//Mahmoud
//			if (!validStringWithDigitData(folderId) || !validStringWithDigitData(transferId) ){
//				resultVO.setErrorMessage("invalid input values");
//				resultVO.setStatus(0);
//				return resultVO;
//			}
			
			for (int i = 0; i<transfers.length; i++){
				String destId = transfers[i].getDestinationId();
//				if (!validStringWithDigitData(destId)){
//					resultVO.setErrorMessage("invalid input values");
//					resultVO.setStatus(0);
//					return resultVO;
//				}
			}
			
			folder = new Folder(folderId);
			folder.setId(folderId);
			parentTransfer = new Transfer(transferId);
			db = new DBUtil();

			preference = CurrentCTSPreferences.getCTSUserPreference(userCode);
			defaultDepart = preference.getDefaultDepartment();
			sql = "SELECT TRANSFER_TYPE type from " + schema + ".CTS_TRANSFER where DKEY = ?";
			
			//Mahmoud
			
			ps =  db.getConnection().prepareStatement(sql);
			ps.setString(1, transferId);
		
			res = ps.executeQuery();
			while (res != null && res.next()) {
				type = res.getString("type");
			}
			long userDept = 0;
			
			JSONObject mainObj = new JSONObject();
		
			mainObj.put("token", CurrentESSession.getUserCode());
			mainObj.put("document", folderId);
			mainObj.put("parentTransfer", transferId);
			mainObj.put("CConly", "false");
			mainObj.put("menuMode", "Inbox");
			
			JSONArray arr = new JSONArray();
			for (int i = 0; i < transfers.length; i++)
			{
				JSONObject tranObj = new JSONObject();
				tmpNode = new TransferNode();
				tmpNode = transfers[i];
				if(tmpNode.getDestinationId()!=null && !tmpNode.getDestinationId().isEmpty())
				{
				tmpId = tmpNode.getDestinationId();
			
				if(tmpId.indexOf("_") > 0)
				{
					tranObj.put("RecipientIsContact", "true");
					String [] tm = tmpId.split("_");
					tmpId = tm[1]+"_"+tm[0];
				}
				else
				{
					tranObj.put("RecipientIsContact", "false");
				}
				
				if (tmpNode.getNote() != null && tmpNode.getNote().length() > 1) 
				{
					tranObj.put("Comments", tmpNode.getNote());
				}
				else
				{
					tranObj.put("Comments", "");
				}
				tranObj.put("CCed", tmpNode.getIsCC());
				tranObj.put("PublicComment", "");
				
				tranObj.put("Purpose", tmpNode.getPurposeId());
				tranObj.put("Priority",tmpNode.getPriorityId());
				tranObj.put("RecipientIsGroup", "");
				tranObj.put("RecipientGctId", tmpId);
				tranObj.put("genericId", tmpId);
				tranObj.put("isExternal", "false");
				tranObj.put("menuMode", "Inbox");
				tranObj.put("isFollowUp", "false");
				arr.put(tranObj);
				}
				if(tmpNode.getCcIds()!=null && tmpNode.getCcIds() != "")
				{
					String[] CCInternal = tmpNode.getCcIds().split(",");
					for(int j=0;j<CCInternal.length;j++)
					{
						tmpId = CCInternal[j];
						tranObj = new JSONObject();
						if(CCInternal[j].indexOf("_") > 0)
						{
							tranObj.put("RecipientIsContact", "true");
							String [] tm = CCInternal[j].split("_");
							tmpId = tm[1]+"_"+tm[0];
						}
						else
						{
							tranObj.put("RecipientIsContact", "false");
						}
						
						if (tmpNode.getNote() != null && tmpNode.getNote().length() > 1) 
						{
							tranObj.put("Comments", tmpNode.getNote());
						}
						else
						{
							tranObj.put("Comments", "");
						}
						tranObj.put("CCed", "true");
						tranObj.put("PublicComment", "");
						
						tranObj.put("Purpose", tmpNode.getPurposeId());
						tranObj.put("Priority",1);
						tranObj.put("RecipientIsGroup", "");
						tranObj.put("RecipientGctId", tmpId);
						tranObj.put("genericId", tmpId);
						tranObj.put("isExternal", "false");
						tranObj.put("menuMode", "Inbox");
						tranObj.put("isFollowUp", "false");
						arr.put(tranObj);
					}
				}
			}
			
				TransferBOImpl theBO = new TransferBOImpl();
				mainObj.put("transfers", arr);
					String result = theBO.CreateMultiTransfer(mainObj.toString(),false);
			
			resultVO.setErrorMessage(null);
			resultVO.setStatus(1);
		} catch (Exception e) {
			resultVO.setErrorMessage("Error while sending the transfer");
			resultVO.setStatus(0);
			e.printStackTrace();
		} finally {
			DBUtil.closePrepareStatement(ps);
			DBUtil.closeRS(rs);
			DBUtil.closeRS(res);
			// rs.close();
			// res.close();
			DBUtil.close(db);
		}
	
		return resultVO;
	}
	
}