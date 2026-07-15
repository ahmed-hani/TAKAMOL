package ects.cls.bo.transfer.impl;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.chrono.HijrahChronology;
import java.time.chrono.HijrahDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.Map;
import javax.net.ssl.HttpsURLConnection;
import es.cls.ctsc.objects.Transfer;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import com.google.common.base.Strings;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import ects.cls.bo.transfer.TransferBO;
import ects.cls.dao.TransferDAO;
import ects.cls.followup.FollowUp;
import ects.cls.vo.transfer.TransferInsertVO;
import ects.pdfjs.doc.ESDocAPI;
import ects.srv.util.Utility;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.db.transaction.RecordSet;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.token.es.ESToken;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.CTSExternalOrganization;
import es.cls.ctsc.objects.UserAPI;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.objects.model.SmsAttribute;
import es.cls.ctsc.utilities.PSDUtils;
import es.cls.dms.baseclass.DmsContentTypeManager;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.dms.coreext.definitions.HdsTrVwExt;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.doc.ESDocRecordExt;
import es.cls.dms.service.DMSService;
import es.cls.doc.ESDocParams;
import es.cls.hds.HDSService;
import es.cls.hds.hdsNode;
import es.cls.services.CTSCService;
import es.cls.uri.driver.ESDB;
import es.cls.uri.driver.ESPRF;
import es.face.record.ESAMngRecords;
import es.face.record.ESARecord;
import es.rest.CTSServiceUtil;
import sun.misc.BASE64Encoder;

public class TransferBOImpl implements TransferBO {
	public String CreateMultiTransfer(String data) throws Exception {
		DBUtil db = null;
		ResultSet rs = null;
		try {
			boolean finalResult = true;
			JSONObject mainObj = new JSONObject(data);
			String FOLDER_ID = mainObj.getString("document");
			String PARENT_TRANSFER = mainObj.getString("parentTransfer");
			String CConly = !mainObj.isNull("CConly") ? mainObj.getString("CConly") : StringUtils.EMPTY;
			JSONArray transferArray = mainObj.getJSONArray("transfers");
			String menuMode = !mainObj.isNull("menuMode") ? mainObj.getString("menuMode") : StringUtils.EMPTY;

			db = new DBUtil("CTS");
			db.setAutoCommit(false);
			TransferDAO dao = new TransferDAO(db);
			String parentTransferArray[] = PARENT_TRANSFER.split(",");
			String folderidArray[] = FOLDER_ID.split(",");

			for (int y = 0; y < parentTransferArray.length; y++) {

				List<TransferInsertVO> transfers = new ArrayList<TransferInsertVO>();

				for (int i = 0; i < transferArray.length(); i++) {
					JSONObject transferObj = transferArray.getJSONObject(i);
					String isContact = transferObj.getString("RecipientIsContact");
					String isGroup = transferObj.getString("RecipientIsGroup");
					String isFollowup = transferObj.getString("isFollowUp");
					TransferInsertVO theVO = new TransferInsertVO();

					theVO.setFOLDER_ID(Integer.valueOf(folderidArray[y]));
					theVO.setPARENT_TRANSFER(parentTransferArray[y]);
					theVO.setIS_ELECTRONIC("0");
					// theVO.setHIJRI_YEAR(hIJRI_YEAR);

					boolean nonArchivedStatus = checkNonArchivedStatus(folderidArray[y]);
					if (nonArchivedStatus) {
						theVO.setACCEPT_ORIGINAL(1);
					} else {
						theVO.setACCEPT_ORIGINAL(0);
					}

					if ("true".equalsIgnoreCase(isFollowup)) {
						theVO.setTRANSFER_FOLLOWUP("1");
					} else {
						theVO.setTRANSFER_FOLLOWUP("0");
					}

					theVO = FillAdditionFields(theVO, transferObj);

					if (!"true".equalsIgnoreCase(isGroup)) {
						if ("true".equalsIgnoreCase(isContact)) {
							FillContactTransfer(theVO, transferObj);
						} else {
							FillDepartmentTransfer(theVO, transferObj);
						}
						transfers.add(theVO);
					} else {
						try {
							// Group Transfer
							String groupId = transferObj.getString("RecipientGctId");
							String sql = " SELECT ENTITY_ID FROM CTS_GROUP_DETAILS WHERE GROUP_ID =" + groupId;
							rs = db.execQuery(sql);

							while (rs.next()) {

								String entityId = rs.getString("ENTITY_ID");
								transferObj.put("RecipientGctId", entityId); // DepartmentId
								transferObj.put("genericId", entityId);

								TransferInsertVO tmpVO = new TransferInsertVO();
								tmpVO.setFOLDER_ID(theVO.getFOLDER_ID());
								tmpVO.setPARENT_TRANSFER(theVO.getPARENT_TRANSFER());
								tmpVO.setIS_ELECTRONIC(theVO.getIS_ELECTRONIC());
								tmpVO.setACCEPT_ORIGINAL(theVO.getACCEPT_ORIGINAL());

								tmpVO = FillAdditionFields(tmpVO, transferObj);

								FillDepartmentTransfer(tmpVO, transferObj);
								transfers.add(tmpVO);
							}
						} finally {
							DBUtil.closeRS(rs);
						}
					}
				}

				boolean result = dao.createTransfers(transfers, CConly, menuMode);
				if (!result) {
					finalResult = false;
					break;
				}

			}

			return finalResult ? "" : "Error";
		} catch (Exception e) {
			db.getConnection().rollback();
			throw new Exception();
		} finally {
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
	}

	private TransferInsertVO FillAdditionFields(TransferInsertVO theVO, JSONObject transferObj) throws Exception {
		DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
		Calendar cal = Calendar.getInstance();
		Date sysdate = new Date(cal.getTimeInMillis());
		String hijri_date = PSDManager.getHijriDate(sysdate, "dd-mm-yyyy");
		theVO.setTRANSFER_TIME(dateFormat.format(cal.getTime()));
		theVO.setTRANSFER_HIJRI_DATE(hijri_date);
		theVO.setHIJRI_YEAR(
				Integer.valueOf(hijri_date.substring(hijri_date.lastIndexOf("-") + 1, hijri_date.length())));
		theVO.setIS_NEW("1");
		theVO.setTRANSFER_STATUS(
				!transferObj.isNull("TRANSFER_STATUS") ? transferObj.getString("TRANSFER_STATUS") : "Inbox");
		theVO.setTRANSFER_TYPE("false".equals(transferObj.getString("CCed")) ? "TO" : "CC");
		theVO.setTRANSFER_SUBJECT(transferObj.getString("Comments"));

		if (!transferObj.isNull("TransferDueDate")) {
			CTSUtilities.convertDateFormatTime(transferObj.getString("TransferDueDate"));
			java.sql.Date date = new java.sql.Date(
					CTSUtilities.converStringDate(transferObj.getString("TransferDueDate")).getTime());

			theVO.setDUEDATE(date);
		}

		theVO.setTRANSFER_PURPOSE(transferObj.getString("Purpose"));
		theVO.setTRANSFER_PRIORITY(transferObj.getString("Priority"));

		return theVO;
	}

	private void FillContactTransfer(TransferInsertVO theVO, JSONObject transferObj)
			throws JSONException, NumberFormatException, ESException {
		theVO.setISCONTACT(1);
		String genericId = transferObj.getString("genericId");
		String[] userrole = genericId.split("_");
		String roleKey = userrole[0];
		String userkey = userrole[1];

		// <To be Deleted>
		RoleAPI toDept = new RoleAPI(Long.valueOf(roleKey));
		UserAPI userApi = new UserAPI(Long.valueOf(userkey));
		theVO.setTRANSFER_TO(userApi.getUser().getUserCode());
		theVO.setTRANSFER_TO_ID(userApi.getUser().getUserID() + "");
		theVO.setTRANSFER_TO_DEPT(toDept.getRole().getRoleName());
		// <To be Deleted>

		// <To be Deleted>
		theVO.setTRANSFER_FROM(CurrentESSession.getUserCode());
		theVO.setTRANSFER_FROM_DEPT(CurrentESSession.getAttributeString("ctsDepartment", ""));
		// </To be Deleted>

		theVO.setTRANSFER_FROM_ID(Integer.valueOf(CurrentESSession.getAttributeString("userkey", "")));
		theVO.setTRANSFER_FROM_DEPT_ID(Integer.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", "")));
		theVO.setTRANSFER_FROM_BRANCH_ID(Integer.valueOf(CurrentESSession.getAttributeString("branch_id", "")));

		theVO.setTRANSFER_TO_DEPT_ID(Integer.valueOf(toDept.getRole().getRoleID() + ""));
		theVO.setTRANSFER_TO_BRANCH_ID(Integer.valueOf(toDept.getRole().getsRoleBranchID() + ""));
		theVO.setTRANSFER_BY(CurrentESSession.getUserCode());
		theVO.setISEXTERNAL(0);
	}

	private void FillDepartmentTransfer(TransferInsertVO theVO, JSONObject transferObj) throws Exception {
		theVO.setISCONTACT(0);
		String genericId = transferObj.getString("genericId");
		String isExternal = !transferObj.isNull("isExternal") ? transferObj.getString("isExternal") : "";

		if ("true".equals(isExternal)) {
			isExternal = "1";
			// <To be Deleted>

			String extDeptId = new CTSExternalOrganization(genericId).getStringAttribute("DKEY", "");
			theVO.setTRANSFER_TO_DEPT(extDeptId);
			// <To be Deleted>
			theVO.setTRANSFER_TO("");
			theVO.setTRANSFER_TO_ID("");

			theVO.setTRANSFER_TO_DEPT_ID(Integer.valueOf(extDeptId));
			theVO.setTRANSFER_TO_BRANCH_ID(0);
		} else {
			isExternal = "0";
			// <To be Deleted>
			RoleAPI toDept = new RoleAPI(Long.valueOf(genericId));
			theVO.setTRANSFER_TO_DEPT(toDept.getRole().getRoleName());
			// <To be Deleted>
			theVO.setTRANSFER_TO("");
			theVO.setTRANSFER_TO_ID("");

			theVO.setTRANSFER_TO_DEPT_ID(Integer.valueOf(toDept.getRole().getRoleID() + ""));
			theVO.setTRANSFER_TO_BRANCH_ID(Integer.valueOf(toDept.getRole().getsRoleBranchID() + ""));
		}

		theVO.setTRANSFER_FROM(CurrentESSession.getUserCode());
		theVO.setTRANSFER_FROM_DEPT(CurrentESSession.getAttributeString("ctsDepartment", ""));
		// </To be Deleted>

		theVO.setTRANSFER_FROM_ID(Integer.valueOf(CurrentESSession.getAttributeString("userkey", "")));
		theVO.setTRANSFER_FROM_DEPT_ID(Integer.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", "")));
		theVO.setTRANSFER_FROM_BRANCH_ID(Integer.valueOf(CurrentESSession.getAttributeString("branch_id", "")));

		if (transferObj.has("FromDept")) {
			RoleAPI toDept = new RoleAPI(Long.valueOf(transferObj.getString("FromDept")));
			theVO.setTRANSFER_FROM_DEPT(toDept.getRole().getRoleName());
			theVO.setTRANSFER_FROM_DEPT_ID(Integer.valueOf(toDept.getRole().getRoleID() + ""));

		}

		theVO.setTRANSFER_BY(CurrentESSession.getUserCode());
		theVO.setISEXTERNAL(Integer.valueOf(isExternal));
	}

	public int CreateOneTransfer(String data) throws Exception {
		int transferId = 0;
		DBUtil db = null;

		try {
			JSONObject mainObj = new JSONObject(data);
			String FOLDER_ID = mainObj.getString("document");
			String DELEGATE_FOR = !mainObj.isNull("delegateUserGctId") ? mainObj.getString("delegateUserGctId")
					: StringUtils.EMPTY;
			String TRANSFER_BY = mainObj.getString("token");
			String PARENT_TRANSFER = mainObj.getString("parentTransfer");

			JSONArray transferArray = mainObj.getJSONArray("transfers");
			List<TransferInsertVO> transfers = new ArrayList<TransferInsertVO>();
			HashMap<String, Object> map = new HashMap<String, Object>();
			for (int i = 0; i < transferArray.length(); i++) {
				JSONObject transferObj = transferArray.getJSONObject(i);
				String isContact = transferObj.getString("RecipientIsContact");
				String isGroup = transferObj.getString("RecipientIsGroup");
				TransferInsertVO theVO = new TransferInsertVO();

				theVO.setFOLDER_ID(Integer.valueOf(FOLDER_ID));
				theVO.setPARENT_TRANSFER(PARENT_TRANSFER);
				theVO.setIS_ELECTRONIC("0");

				theVO = FillAdditionFields(theVO, transferObj);

				if ("true".equalsIgnoreCase(isContact) && !"true".equalsIgnoreCase(isGroup)) {
					FillContactTransfer(theVO, transferObj);
				} else if ("false".equalsIgnoreCase(isContact) && !"true".equalsIgnoreCase(isGroup)) {
					FillDepartmentTransfer(theVO, transferObj);
				} else {
					// to be implemented
				}
				transfers.add(theVO);
			}
			db = new DBUtil("CTS");
			db.setAutoCommit(false);
			TransferDAO dao = new TransferDAO(db);
			transferId = dao.createOneTransfers(transfers);
			return transferId;
		} catch (Exception e) {
			db.getConnection().rollback();
			db.setAutoCommit(true);
			throw new Exception();
		} finally {
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
	}

	public boolean isWorkflowTransfer(ResultSet rs) throws SQLException {
		boolean isworkflow = false;
		int columnCount = rs.getMetaData().getColumnCount();
        for (int i = 1; i <= columnCount; i++) {
            if ((rs.getMetaData().getColumnLabel(i).equals("WORKFLOW_ID") && !StringUtils.isBlank(rs.getString("WORKFLOW_ID"))) ||
            		(rs.getMetaData().getColumnLabel(i).equals("T_RESOURCES_WORKFLOW_STATUS_EN") && !StringUtils.isBlank(rs.getString("T_RESOURCES_WORKFLOW_STATUS_EN")))) {
            	isworkflow = true;
                break; // Exit loop if found
            }
        }
        return isworkflow;
	}
	public JSONArray getTransferandFolderObjectsforTransfer(String folderIds, String transferIds,
			String documentCatgeory, String language) throws Exception {

		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		int folderId = 0;
		int transferId = 0;
		if (folderIds != null && !folderIds.isEmpty()) {
			folderId = Integer.parseInt(folderIds);
		}
		if (transferIds != null && !transferIds.isEmpty()) {
			transferId = Integer.parseInt(transferIds);
		}
		JSONArray jArray = new JSONArray();
		JSONArray transferArray = new JSONArray();
		JSONArray folderArray = new JSONArray();
		JSONArray extraArray = new JSONArray();
		JSONObject transferObj = new JSONObject();
		JSONObject folderObj = new JSONObject();
		JSONObject extraObj = new JSONObject();
		JSONArray personArray = new JSONArray();
		JSONObject attachDetails = new JSONObject();
		boolean completeRetrieve = false;

		DBUtil db = null;
		String ps = null;
		ResultSet res = null;
		ResultSetMetaData rsMetaData = null;
		int numberOfColumns = 0;
		ResultSet res2 = null;
		ResultSet res3 = null;
		try {
			db = new DBUtil("CTS");
			String viewName = "FOLDER_TRANSFER_VIEW_" + documentCatgeory;
			if (documentCatgeory.equalsIgnoreCase("Internal_Draft")) {
				viewName = "FOLDER_TRANSFER_VIEW_DRAFT";
			}
			ps = "SELECT * FROM " + viewName + " WHERE DKEY in (" + transferId + ")";
			res = db.execQuery(ps);
			rsMetaData = res.getMetaData();
			numberOfColumns = rsMetaData.getColumnCount();
			if (res.next()) {
				for (int i = 1; i <= numberOfColumns; i++) {
					transferObj = new org.json.JSONObject();
					folderObj = new org.json.JSONObject();
					extraObj = new org.json.JSONObject();

					String fieldName = rsMetaData.getColumnName(i);
					String fieldNameString = fieldName;
					if (fieldName.endsWith("_AR") || fieldName.endsWith("_EN")) {
						if (!fieldName.endsWith("_" + language.toUpperCase())) {
							continue;
						}
						fieldNameString = fieldNameString.replace("_" + language.toUpperCase(), "");
					}
					if (fieldName != null || !fieldName.isEmpty() || !StringUtils.isBlank(fieldName)) {
						String dataTable = !StringUtils.isBlank(res.getString(fieldName)) ? res.getString(fieldName)
								: "";

						if (fieldName.startsWith("T_")) {
							fieldNameString = fieldNameString.substring(2);
							if (!isWorkflowTransfer(res)&& fieldNameString.equalsIgnoreCase("RESOURCES_WORKFLOW_STATUS")) {
								continue;
							}
							if (dataTable != "") {
								if(fieldNameString.equalsIgnoreCase("TRANSFER_TO")){
									String valuee=dataTable;
									if(valuee.endsWith("-  ")){
										valuee=valuee.replaceAll("-  ", "");
									}
									
									transferObj.put(clsStaticData.transKeyWord(fieldNameString, language), valuee);
								}else{
								
								transferObj.put(clsStaticData.transKeyWord(fieldNameString, language),clsStaticData.transKeyWord(dataTable, language) );
								}
							
							
							} else {
								if (fieldName.equals("T_CLOSE_REASON") || fieldName.equals("T_REJECTION_REASON"))
									continue;
								transferObj.put(clsStaticData.transKeyWord(fieldNameString, language), "-----");
							}
							transferArray.put(transferObj);
						} else if (fieldName.startsWith("F_")) {
							fieldNameString = fieldNameString.substring(2);
							
							if (dataTable != "") {
								
								
								if(fieldNameString.equalsIgnoreCase("FOLDER_DUE_DATE")) {
									String normalized = dataTable.replace('/', '-');
								    DateTimeFormatter gregorianFormatter = DateTimeFormatter.ofPattern("d-M-yyyy");

							        LocalDate gregorianDate = LocalDate.parse(normalized, gregorianFormatter);

							        HijrahDate hijriDate = HijrahDate.from(gregorianDate);

							        DateTimeFormatter hijriFormatter = DateTimeFormatter.ofPattern("d-M-yyyy");
							        String hijriDateStr = hijriDate.format(hijriFormatter);
							      
							        folderObj.put(clsStaticData.transKeyWord("FOLDER_DUE_DATE", language), hijriDateStr +"  _  "+dataTable);
								}else if(fieldNameString.equalsIgnoreCase("FOLDER_HIJRI_DUEDATE")) {
									
								}else
								folderObj.put(clsStaticData.transKeyWord(fieldNameString, language), dataTable);
							} else {
								folderObj.put(clsStaticData.transKeyWord(fieldNameString, language), "-----");
							}
							folderArray.put(folderObj);
						} else {
							if (dataTable != "") {
								extraObj.put(fieldName, dataTable);
							}
							extraArray.put(extraObj);
						}
					}
				}

				String sql = "select C.DKEY AS CITIZEN_ID, C.CITIZEN_NAME, C.CITIZEN_NATIONAL_ID, C.CITIZEN_NATIONALITY, C.CITIZEN_MOBILE_NUM from CTS_PERSONS P join CTS_CITIZENS C on P.CITIZEN_ID = C.DKEY where P.folder_id = "
						+ folderId;
				res2 = db.execQuery(sql);
				JSONObject result = null;
				ResultSetMetaData md = res2.getMetaData();
				int columns = md.getColumnCount();
				while (res2.next()) {
					result = new JSONObject();
					for (int i = 1; i <= columns; ++i) {
						result.put(md.getColumnName(i), res2.getObject(i));
					}
					personArray.put(result);
				}

				jArray.put(transferArray);
				jArray.put(folderArray);
				jArray.put(extraArray);
				jArray.put(personArray);

				completeRetrieve = true;
			}

			// M3amer get attachmentDetails
			if (completeRetrieve) {
				String attachmentId = "";
				String approvalStatus = "";
				String serial = "";
				String isApproveRequired = "false";
				String itemId = "";

				String transfersQuery = null;
				PreparedStatement transfersSt = null;
				ResultSet transfersRes = null;
				ArrayList<String> transfersIdsArray = new ArrayList<>();
				String transfersIds = null;

				StringBuilder query1 = new StringBuilder();

				if (CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
					transfersQuery = "WITH RESULT (DKEY, PARENT_TRANSFER) AS ( "
							+ "SELECT DKEY, PARENT_TRANSFER FROM CTS_TRANSFER WHERE DKEY = ? " + "UNION ALL "
							+ "SELECT T.DKEY, T.PARENT_TRANSFER FROM CTS_TRANSFER AS T JOIN RESULT ON RESULT.PARENT_TRANSFER = T.DKEY ) "
							+ "SELECT * FROM RESULT ";

					transfersSt = db.getConnection().prepareStatement(transfersQuery.toString());
					transfersSt.setInt(1, transferId);
					transfersRes = transfersSt.executeQuery();

					while (transfersRes.next()) {
						transfersIdsArray.add(transfersRes.getString("DKEY"));
					}

					transfersIds = String.join(",", transfersIdsArray);

					query1.append(" SELECT top 1 dkey,APPROVAL_STATUS,SERIAL FROM CTS_ATTACHMENT WHERE TAG <> '99S' ");
					query1.append(" AND FOLDER_ID =" + folderId + "  ");
					// if( folderId <= 165422 && folderId >= 1540214 ){
					query1.append(" AND TRANSFER_ID IN (" + transfersIds + ") ");
					// }
					query1.append(" ORDER BY document_category_id,dkey DESC");
				} else {
					query1.append(
							" SELECT dkey,APPROVAL_STATUS,SERIAL FROM (SELECT dkey,APPROVAL_STATUS,SERIAL FROM CTS_ATTACHMENT WHERE TAG <> '99S' ");
					query1.append(
							" AND FOLDER_ID    =" + folderId + " AND TRANSFER_ID IN (SELECT DKEY FROM CTS_TRANSFER ");
					query1.append(" START WITH dkey = " + transferId + " CONNECT BY PRIOR PARENT_TRANSFER = DKEY ) ");
					query1.append(" ORDER BY document_category_id,dkey DESC nulls last )WHERE rownum = 1 ");
				}
				res3 = db.execQuery(query1.toString());

				// System.out.println("TransferBOImpl - getTransferandFolderObjectsforTransfer -
				// query1 : \n"+query1.toString());

				while (res3.next()) {
					attachmentId = res3.getString("DKEY");
					approvalStatus = res3.getString("APPROVAL_STATUS");
					serial = res3.getString("SERIAL");
				}
				DBUtil.closeRS(res3);
				if (!attachmentId.isEmpty()) {
					StringBuilder query = new StringBuilder();
					query.append(" SELECT MAX(DKEY) as itemId , RECORDKEY  as attachmentId  FROM " + portalSchema
							+ ".CSDOCS WHERE TABLENAME = 'CTS_ATTACHMENT' AND CURRENT_VERSION = 'true' AND ");
					query.append(" RECORDKEY = (" + attachmentId + ") GROUP BY RECORDKEY ");

					res = db.execQuery(query.toString());
					rsMetaData = res.getMetaData();
					numberOfColumns = rsMetaData.getColumnCount();

					if (res.next()) {
						itemId = res.getString("itemId");

					}
				}

				if (serial != null && !serial.isEmpty()
						&& (approvalStatus == null || (approvalStatus != null && approvalStatus.equals("false")))) {
					isApproveRequired = "true";
				}
				attachDetails.put("itemId", itemId);
				attachDetails.put("attachmentId", attachmentId);
				attachDetails.put("isApproveRequired", isApproveRequired);
				jArray.put(attachDetails);
			}

		} catch (Exception e) {
			e.printStackTrace();

		} finally {

			DBUtil.closeRS(res);
			DBUtil.closeRS(res2);
			DBUtil.closeRS(res3);
			DBUtil.close(db);
		}

		return jArray;
	}

	public JSONObject getFolderDetails(String folderIds) throws Exception {

		DBUtil db = null;
		ResultSet rc = null;
		JSONObject obj = new JSONObject();

		String TransferId = "";
		String Type = "";
		String SOURCE_DESC = "";

		try {
			int folderId = 0;
			if (folderIds != null && !folderIds.isEmpty()) {
				folderId = Integer.parseInt(folderIds);
			}
			db = new DBUtil("CTS");
			String cts_user_is_receiver = (String) CurrentESSession.getAttribute("cts_user_is_receiver");
			String user = CurrentESSession.getUserCode();
			JSONArray deps = CTSTransferEntity.getAllRolesByUserCode(user);
			List<String> depsLst = new ArrayList<String>();
			for (int i = 0; i < deps.length(); i++) {
				JSONObject dep = (JSONObject) deps.get(i);
				String depName = dep.getString("RoleKey");
				depsLst.add("'" + depName + "'");
			}

			String depCommSep = StringUtils.join(depsLst, ',');

			String queryy = null;
			if (CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				queryy = "select top 1 type,transfer_id,SOURCE_DESC  from cts_folder_transfer_inbox where folder_id="
						+ folderId + " and ( " + "( ('" + cts_user_is_receiver + "'='true' and transfer_to_dept in ("
						+ depCommSep + ") ) or ( transfer_to = '" + user + "' and transfer_from !='" + user + "' ) ) "
						+ "or ( " + " (TRANSFER_FROM = '" + user + "') and (TRANSFER_TO not in ('" + user
						+ "') or TRANSFER_TO is null) )" + " )" + " order by transfer_id desc";
			} else {
				queryy = "select * from (select type,transfer_id,SOURCE_DESC  from cts_folder_transfer_inbox where folder_id="
						+ folderId + " and ( " + "( ('" + cts_user_is_receiver + "'='true' and transfer_to_dept in ("
						+ depCommSep + ") ) or ( transfer_to = '" + user + "' and transfer_from !='" + user + "' ) ) "
						+ "or ( " + " (TRANSFER_FROM = '" + user + "') and (TRANSFER_TO not in ('" + user
						+ "') or TRANSFER_TO is null) )" + " )" + " order by transfer_id desc) where rownum=1";
			}

			rc = db.execQuery(queryy);

			while (rc.next()) {
				TransferId = rc.getString("TRANSFER_ID");
				Type = rc.getString("TYPE");
				SOURCE_DESC = rc.getString("SOURCE_DESC");

			}

			obj.put("TransferId", TransferId);
			obj.put("Type", Type);
			obj.put("SOURCE_DESC", SOURCE_DESC);

		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(rc);
		}

		return obj;

	}

	public JSONObject getLastFolderDetailsByUserAndFolderId(String folderIds) throws Exception {

		DBUtil db = null;
		ResultSet rs = null;
		JSONObject obj = new JSONObject();
		try {
			int folderId = 0;
			if (folderIds != null && !folderIds.isEmpty()) {
				folderId = Integer.parseInt(folderIds);
			}
			db = new DBUtil("CTS");
			String userAccessAll = (String) CurrentESSession.getAttribute("USER_ACCESS_ALL");
			String roleid = (String) CurrentESSession.getAttributeString("ctsDepartmentID", "");
			String query = "";
			if ("true".equals(userAccessAll)) {
				if (CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
					query = "select top 1 type,transfer_id as transfer_id,SOURCE AS SOURCE_DESC from cts_folder_transfer_inbox where folder_id ="
							+ folderId + " order by transfer_id desc";
				} else {
					query = "select * from (select type,transfer_id as transfer_id,SOURCE AS SOURCE_DESC from cts_folder_transfer_inbox where folder_id ="
							+ folderId + " order by transfer_id desc) where rownum = 1";
				}
			} else {
				if (CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
					query = " select top 1 type,transfer_id as transfer_id,SOURCE AS SOURCE_DESC from cts_folder_transfer_inbox where folder_id = "
							+ folderId + " and (transfer_to_dept_id =" + roleid + " or transfer_from_dept_id = "
							+ roleid + ")";
					query += " ORDER BY transfer_id DESC";
				} else {
					query = "select * from (select type,transfer_id as transfer_id,SOURCE AS SOURCE_DESC from cts_folder_transfer_inbox where folder_id = "
							+ folderId + " and (transfer_to_dept_id =" + roleid + " or transfer_from_dept_id = "
							+ roleid + ")";
					query += " ORDER BY transfer_id DESC) WHERE rownum=1 ";
				}
			}
			rs = db.execQuery(query);

			String TransferId = "";
			String Type = "";
			String SOURCE_DESC = "";
			while (rs.next()) {
				TransferId = rs.getString("TRANSFER_ID");
				Type = rs.getString("TYPE");
				SOURCE_DESC = rs.getString("SOURCE_DESC");
			}

			obj.put("TransferId", TransferId);
			obj.put("Type", Type);
			obj.put("SOURCE_DESC", SOURCE_DESC);
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}

		return obj;
	}

	public boolean checkNonArchivedStatus(String folderIds) throws Exception {

		DBUtil db = null;
		ResultSet rs = null;
		boolean response = false;

		try {
			db = new DBUtil("CTS");
			int folderId = 0;
			if (folderIds != null && !folderIds.isEmpty()) {
				folderId = Integer.parseInt(folderIds);
			}
			if (CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				rs = db.execQuery("select TOP 1 dkey from CTS_NONARCHIVEDATTACHMENTS where folder_id = " + folderId);
			} else {
				rs = db.execQuery(
						"select dkey  from CTS_NONARCHIVEDATTACHMENTS where folder_id=" + folderId + " and rownum=1 ");
			}
			response = rs.next();

		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}

		return response;

	}

	@Override
	public boolean checkUserTransferPermission(String transferIds) {

		String currentUserId = CurrentESSession.getAttributeString("ctsUserId", "");
		String currentRoleId = CurrentESSession.getAttributeString("ctsDepartmentID", "");
		String isManager = CurrentESSession.getAttributeString("cts_user_is_manager", "");
		String strucReceiver = CurrentESSession.getAttributeString("cts_user_is_receiver", "");

		StringBuilder query = new StringBuilder();
		int transferId = 0;
		if (transferIds != null && !transferIds.isEmpty()) {
			transferId = Integer.parseInt(transferIds);
		}
		query.append(" SELECT  * FROM CSFOLDER F INNER JOIN CTS_TRANSFER T ON (F.DKEY = T.FOLDER_ID ) ");
		query.append(" WHERE T.TRANSFER_STATUS = 'Inbox'  AND T.TRANSFER_TO_DEPT_ID = " + currentRoleId);
		query.append(" AND T.DKEY = " + transferId);

		if (!"true".equalsIgnoreCase(isManager) && !"1".equalsIgnoreCase(isManager)) {

			if ("true".equalsIgnoreCase(strucReceiver) || "1".equalsIgnoreCase(strucReceiver)) {
				query.append(" AND T.TRANSFER_TO_ID IS NULL ");
			} else {
				query.append(" AND T.TRANSFER_TO_ID = " + currentUserId);
			}
		}

		boolean result = false;

		DBUtil db = null;
		ResultSet rs = null;

		try {

			db = new DBUtil("CTS");
			rs = db.execQuery(query.toString());

			if (rs != null && rs.next())
				result = true;

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}

		return result;
	}

	public JSONObject CreateMultiTransfer(String data, String transferIds) throws Exception {
		DBUtil db = null;
		ResultSet rs = null;
		JSONObject result = new JSONObject();
		Map<String, List<TransferInsertVO>> transfersMap = new HashMap<String, List<TransferInsertVO>>();

		try {
			boolean finalResult = true;
			JSONObject mainObj = new JSONObject(data);
			String FOLDER_ID = mainObj.getString("document");
			String PARENT_TRANSFER = mainObj.getString("parentTransfer");
			String type = !mainObj.isNull("type") ? mainObj.getString("type") : StringUtils.EMPTY;
			String CConly = !mainObj.isNull("CConly") ? mainObj.getString("CConly") : StringUtils.EMPTY;
			JSONArray transferArray = mainObj.getJSONArray("transfers");
			String menuMode = mainObj.getString("menuMode");

			db = new DBUtil("CTS");
			db.setAutoCommit(false);

			// M3amer check is transfer is not closed by anther user before process transfer
			// correspondence
			String closedTransfers = "";
			String checkAllTransfers = " SELECT DKEY as REFERENCE_NUMBER FROM CTS_TRANSFER T  WHERE T.TRANSFER_STATUS = 'Closed' AND T.DKEY IN ( "
					+ transferIds + ")";
			if (!"Sent".equals(menuMode)) {
				rs = db.execQuery(checkAllTransfers);
				while (rs.next()) {

					closedTransfers += rs.getString("REFERENCE_NUMBER");
				}

				rs.close();
			}

			if (!closedTransfers.isEmpty()) {
				result.put("error", "Closed");
				result.put("RefNums", closedTransfers);
			} else {

				TransferDAO dao = new TransferDAO(db);
				String parentTransferArray[] = PARENT_TRANSFER.split(",");
				String folderidArray[] = FOLDER_ID.split(",");

				for (int y = 0; y < parentTransferArray.length; y++) {

					List<TransferInsertVO> transfers = new ArrayList<TransferInsertVO>();

					String sParentTransfer = "";
					for (int i = 0; i < transferArray.length(); i++) {
						sParentTransfer = parentTransferArray[y];
						if ("Sent".equalsIgnoreCase(menuMode) && CConly.equals("true")) {
							sParentTransfer = new Transfer(sParentTransfer).getParentID();
							if (Strings.isNullOrEmpty(sParentTransfer) || sParentTransfer.equals("-1")) {
								sParentTransfer = parentTransferArray[y];
							}
						}

						JSONObject transferObj = transferArray.getJSONObject(i);
						String isContact = transferObj.getString("RecipientIsContact");
						String isGroup = transferObj.getString("RecipientIsGroup");
						String isFollowup = (String) (!transferObj.isNull("isFollowUp")
								? transferObj.getString("isFollowUp")
								: "false");
						String isPrivate = (String) (!transferObj.isNull("isPrivate")
								? transferObj.getString("isPrivate")
								: "0");
						String NonArchived = (String) (!transferObj.isNull("NonArchived")
								? transferObj.getString("NonArchived")
								: "0");
						TransferInsertVO theVO = new TransferInsertVO();

						theVO.setFOLDER_ID(Integer.valueOf(folderidArray[y]));
						theVO.setPARENT_TRANSFER(sParentTransfer);
						theVO.setIS_ELECTRONIC("0");
						// theVO.setHIJRI_YEAR(hIJRI_YEAR);

						boolean nonArchivedStatus = checkNonArchivedStatus(folderidArray[y]);
						if ("true".equalsIgnoreCase(NonArchived)) {
							theVO.setACCEPT_ORIGINAL(1);
						} else {
							theVO.setACCEPT_ORIGINAL(0);
						}

						if ("true".equalsIgnoreCase(isFollowup)) {
							theVO.setTRANSFER_FOLLOWUP("1");
						} else {
							theVO.setTRANSFER_FOLLOWUP("0");
						}

						if ("true".equalsIgnoreCase(isPrivate)) {
							theVO.setISPRIVATE("1");
						} else {
							theVO.setISPRIVATE("0");
						}

						theVO = FillAdditionFields(theVO, transferObj);

						if (!"true".equalsIgnoreCase(isGroup)) {
							if ("true".equalsIgnoreCase(isContact)) {
								FillContactTransfer(theVO, transferObj);
							} else {
								FillDepartmentTransfer(theVO, transferObj);
							}
							transfers.add(theVO);
						} else {
							try {
								// Group Transfer
								String groupId = transferObj.getString("RecipientGctId");
								String sql = " SELECT ENTITY_ID FROM CTS_GROUP_DETAILS WHERE GROUP_ID =" + groupId;
								rs = db.execQuery(sql);

								while (rs.next()) {

									String entityId = rs.getString("ENTITY_ID");
									transferObj.put("RecipientGctId", entityId); // DepartmentId
									transferObj.put("genericId", entityId);

									TransferInsertVO tmpVO = new TransferInsertVO();
									if ("true".equalsIgnoreCase(isPrivate)) {
										tmpVO.setISPRIVATE("1");
									} else {
										tmpVO.setISPRIVATE("0");
									}
									tmpVO.setFOLDER_ID(theVO.getFOLDER_ID());
									tmpVO.setPARENT_TRANSFER(theVO.getPARENT_TRANSFER());
									tmpVO.setIS_ELECTRONIC(theVO.getIS_ELECTRONIC());
									tmpVO.setACCEPT_ORIGINAL(theVO.getACCEPT_ORIGINAL());
									tmpVO.setTRANSFER_FOLLOWUP("0");

									if ("true".equalsIgnoreCase(NonArchived)) {
										tmpVO.setACCEPT_ORIGINAL(1);
									} else {
										tmpVO.setACCEPT_ORIGINAL(0);
									}

									tmpVO = FillAdditionFields(tmpVO, transferObj);

									FillDepartmentTransfer(tmpVO, transferObj);
									transfers.add(tmpVO);
								}
							} finally {
								DBUtil.closeRS(rs);
							}
						}
					}

					boolean result2 = dao.createTransfers(transfers, CConly, menuMode);
					transfersMap.putIfAbsent(sParentTransfer, transfers);

					try {
						TransferDAO transferDao = new TransferDAO(db);
						transferDao.sendNotifications(transfersMap);
					} catch (Exception e) {
						e.printStackTrace();
					}

					if (menuMode != null && "created".equalsIgnoreCase(menuMode) && "Incoming".equals(type)) {
						sendIncomingSMS(FOLDER_ID);
					}

					if (result2) {
						new FollowUp().InsertFollowUp(parentTransferArray[y]);
					}
					if (!result2) {
						finalResult = false;
						break;
					}

				}

				if (!finalResult)
					result.put("error", "Error");
			}

			return result;
		} catch (Exception e) {
			db.getConnection().rollback();
			throw new Exception();
		} finally {
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
	}

	public String CreateMultiTransfer(String data, boolean from) throws Exception {
		DBUtil db = null;
		ResultSet rs = null;
		JSONObject result = new JSONObject();

		try {
			boolean finalResult = true;
			String fromDepart = "";
			JSONObject mainObj = new JSONObject(data);
			String FOLDER_ID = mainObj.getString("document");
			String PARENT_TRANSFER = mainObj.getString("parentTransfer");
			String CConly = !mainObj.isNull("CConly") ? mainObj.getString("CConly") : StringUtils.EMPTY;
			JSONArray transferArray = mainObj.getJSONArray("transfers");
			if (from) {
				fromDepart = !mainObj.isNull("FromDep") ? mainObj.getString("FromDep") : StringUtils.EMPTY;
			}

			String menuMode = !mainObj.isNull("menuMode") ? mainObj.getString("menuMode") : StringUtils.EMPTY;

			db = new DBUtil("CTS");
			db.setAutoCommit(false);

			TransferDAO dao = new TransferDAO(db);
			String parentTransferArray[] = PARENT_TRANSFER.split(",");
			String folderidArray[] = FOLDER_ID.split(",");

			for (int y = 0; y < parentTransferArray.length; y++) {

				List<TransferInsertVO> transfers = new ArrayList<TransferInsertVO>();

				for (int i = 0; i < transferArray.length(); i++) {
					JSONObject transferObj = transferArray.getJSONObject(i);
					String isContact = transferObj.getString("RecipientIsContact");
					String isGroup = transferObj.getString("RecipientIsGroup");
					String isFollowup = transferObj.getString("isFollowUp");
					TransferInsertVO theVO = new TransferInsertVO();

					theVO.setFOLDER_ID(Integer.valueOf(folderidArray[y]));
					theVO.setPARENT_TRANSFER(parentTransferArray[y]);
					theVO.setIS_ELECTRONIC("0");
					// theVO.setHIJRI_YEAR(hIJRI_YEAR);

					boolean nonArchivedStatus = checkNonArchivedStatus(folderidArray[y]);
					if (nonArchivedStatus) {
						theVO.setACCEPT_ORIGINAL(1);
					} else {
						theVO.setACCEPT_ORIGINAL(0);
					}

					if ("true".equalsIgnoreCase(isFollowup)) {
						theVO.setTRANSFER_FOLLOWUP("1");
					} else {
						theVO.setTRANSFER_FOLLOWUP("0");
					}

					theVO = FillAdditionFields(theVO, transferObj);

					if (!"true".equalsIgnoreCase(isGroup)) {
						if ("true".equalsIgnoreCase(isContact)) {
							FillContactTransfer(theVO, transferObj);
						} else {
							if (from) {
								transferObj.put("FromDept", fromDepart);
							}
							FillDepartmentTransfer(theVO, transferObj);
						}
						transfers.add(theVO);
					} else {
						try {
							// Group Transfer
							String groupId = transferObj.getString("RecipientGctId");
							String sql = " SELECT ENTITY_ID FROM CTS_GROUP_DETAILS WHERE GROUP_ID =" + groupId;
							rs = db.execQuery(sql);

							while (rs.next()) {

								String entityId = rs.getString("ENTITY_ID");
								transferObj.put("RecipientGctId", entityId); // DepartmentId
								transferObj.put("genericId", entityId);

								TransferInsertVO tmpVO = new TransferInsertVO();
								tmpVO.setFOLDER_ID(theVO.getFOLDER_ID());
								tmpVO.setPARENT_TRANSFER(theVO.getPARENT_TRANSFER());
								tmpVO.setIS_ELECTRONIC(theVO.getIS_ELECTRONIC());
								tmpVO.setACCEPT_ORIGINAL(theVO.getACCEPT_ORIGINAL());

								tmpVO = FillAdditionFields(tmpVO, transferObj);

								FillDepartmentTransfer(tmpVO, transferObj);
								transfers.add(tmpVO);
							}
						} finally {
							DBUtil.closeRS(rs);
						}
					}
				}

				boolean result2 = dao.createTransfers(transfers, CConly, menuMode);
				if (!result2) {
					finalResult = false;
					break;
				}

			}

			return finalResult ? "" : "Error";
		} catch (Exception e) {
			db.getConnection().rollback();
			throw new Exception();
		} finally {
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
	}

	public String SendTransfer(String transferId, String documentId, String userCode, String from) throws Exception {

		DBUtil db = null;
		JSONObject jret;
		String type = "";
		String target = "";
		String ccinternal = "";
		String ccexternal = "";
		String source = "";
		ResultSet res = null;
		JSONObject mainObj = new JSONObject();
		JSONObject tranObj = new JSONObject();
		PreparedStatement preparedStatement = null;
		String result = "";

		try {
			db = new DBUtil("CTS");
			String sqlQuery = "SELECT cf.dkey as FOLDERID ,cf.type TYPE , ct.dkey as TRANSFERID , cf.target as TARGET , cf.ccexternal CCEXTERNAL , cf.ccinternal CCINTERNAL,cf.source SOURCE FROM CSFOLDER CF , CTS_TRANSFER CT WHERE CF.DKEY = CT.FOLDER_ID AND  CF.DKEY = ? AND CT.DKEY = ?   ";
			preparedStatement = db.getConnection().prepareStatement(sqlQuery);
			preparedStatement.setString(1, documentId);
			preparedStatement.setString(2, transferId);

			res = preparedStatement.executeQuery();
			while (res.next()) {
				documentId = res.getString("FOLDERID");
				transferId = res.getString("TRANSFERID");
				ccinternal = res.getString("CCINTERNAL");
				ccexternal = res.getString("CCEXTERNAL");
				target = res.getString("TARGET");
				type = res.getString("TYPE");
				source = res.getString("SOURCE");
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
			tranObj.put("Priority", 1);
			tranObj.put("RecipientIsContact", "false");
			tranObj.put("RecipientIsGroup", "");
			tranObj.put("RecipientGctId", target);
			tranObj.put("genericId", target);
			tranObj.put("isExternal", "Outgoing".equals(type) ? "true" : "false");
			tranObj.put("menuMode", "Inbox");
			tranObj.put("isFollowUp", "false");
			arr.put(tranObj);
			if (ccexternal != null) {
				String[] CCExternal = ccexternal.split(",");
				for (int i = 0; i < CCExternal.length; i++) {
					tranObj = new JSONObject();
					tranObj.put("CCed", "true");
					tranObj.put("PublicComment", "");
					tranObj.put("Comments", "");
					tranObj.put("Purpose", 1);
					tranObj.put("Priority", 1);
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
			if (ccinternal != null) {
				String[] CCInternal = ccinternal.split(",");
				for (int i = 0; i < CCInternal.length; i++) {
					tranObj = new JSONObject();
					tranObj.put("CCed", "true");
					tranObj.put("PublicComment", "");
					tranObj.put("Comments", "");
					tranObj.put("Purpose", 1);
					tranObj.put("Priority", 1);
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
			if ("acc".equals(CurrentESSession.getUserCode())) {
				result = theBO.CreateMultiTransfer(mainObj.toString(), true);
			} else {
				result = theBO.CreateMultiTransfer(mainObj.toString(), false);
			}

			// MBA
			if ("Outgoing".equals(type)) {

				sendOutgoingSMS(documentId);
			}

		} finally {
			DBUtil.closeRS(res);
			DBUtil.closePrepareStatement(preparedStatement);
			DBUtil.close(db);
		}
		return result;
	}

	public void sendIncomingSMS(String documentIds) {
		ScheduledThreadPoolExecutor exec = new ScheduledThreadPoolExecutor(1);
		exec.schedule(new Runnable() {
			public void run() {

				DBUtil db = null;
				ResultSet rs = null;
				JSONArray arr = null;
				HashMap map = new HashMap();
				Utility ut = new Utility();
				try {
					int documentId = 0;
					if (documentIds != null && !documentIds.isEmpty()) {
						documentId = Integer.parseInt(documentIds);
					}
					db = new DBUtil("CTS");
					arr = new JSONArray();

					CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
					String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
					String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

					HashMap<String, String> outgoingMeta = new HashMap<String, String>();
					StringBuffer sb = new StringBuffer();
					sb.append(
							"select cs.REFERENCE_NUMBER ,cs.CREATION_DATE_HIJRI, cz.CITIZEN_MOBILE_NUM , co.ORG_NAME_AR  From "
									+ ctsSchema + ".csfolder cs ");
					sb.append("left join " + ctsSchema + ".cts_persons cp on cs.dkey = cp.FOLDER_ID left join "
							+ ctsSchema + ".cts_citizens cz on cp.CITIZEN_ID = cz.dkey join " + ctsSchema
							+ ".CTS_EXT_ORGANIZATION co on cs.source = co.DKEY ");
					sb.append("where cs.dkey = ").append(documentId).append(" and TYPE = 'Incoming'");
					rs = db.execQuery(sb.toString());
					while (rs.next()) {
						String REFERENCE_NUMBER = rs.getString("REFERENCE_NUMBER");
						String CITIZEN_MOBILE_NUM = rs.getString("CITIZEN_MOBILE_NUM");
						String ORG_NAME_AR = rs.getString("ORG_NAME_AR");
						String CREATION_DATE_HIJRI = rs.getString("CREATION_DATE_HIJRI");

						map.put("REFERENCE_NUMBER", REFERENCE_NUMBER);
						map.put("ORG_NAME_AR", ORG_NAME_AR);
						map.put("CREATION_DATE_HIJRI", CREATION_DATE_HIJRI);
						if (!StringUtils.isEmpty(CITIZEN_MOBILE_NUM)) {
							arr.put(CITIZEN_MOBILE_NUM);
						}

					}
					if (arr.length() > 0) {
						String smsText = clsStaticData.transKeyWord("SMSINCOMING", "AR");
						smsText = smsText.replaceAll("<reference_number>", (String) map.get("REFERENCE_NUMBER"));
						smsText = smsText.replaceAll("<creation_date_h>", (String) map.get("CREATION_DATE_HIJRI"));
						for (int i = 0; i < arr.length(); i++) {

							ut.sendSMS(smsText, arr.getString(i));
						}
					}
				} catch (Exception ex) {
					ex.printStackTrace();
				} finally {
					DBUtil.closeRS(rs);
					DBUtil.close(db);
				}
			}
		}, 1, TimeUnit.SECONDS);
	}

	public void sendOutgoingSMS(String documentIds) {
		ScheduledThreadPoolExecutor exec = new ScheduledThreadPoolExecutor(1);
		exec.schedule(new Runnable() {
			public void run() {

				DBUtil db = null;
				ResultSet rs = null;
				ResultSet rs2 = null;
				JSONArray arr = null;
				HashMap map = new HashMap();
				boolean Incoming = false;
				Utility ut = new Utility();
				try {

					CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
					String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
					String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

					int documentId = 0;
					if (documentIds != null && !documentIds.isEmpty()) {
						documentId = Integer.parseInt(documentIds);
					}
					db = new DBUtil("CTS");
					arr = new JSONArray();
					HashMap<String, String> outgoingMeta = new HashMap<String, String>();
					StringBuffer sb = new StringBuffer();
					sb.append(
							"select cs.REFERENCE_NUMBER ,cs.CREATION_DATE_HIJRI, cz.CITIZEN_MOBILE_NUM , co.ORG_NAME_AR  From "
									+ ctsSchema + ".csfolder cs ");
					sb.append("left join " + ctsSchema + ".cts_persons cp on cs.dkey = cp.FOLDER_ID left join "
							+ ctsSchema + ".cts_citizens cz on cp.CITIZEN_ID = cz.dkey join " + ctsSchema
							+ ".CTS_EXT_ORGANIZATION co on cs.target = co.DKEY ");
					sb.append("where cs.dkey = ").append(documentId);
					rs = db.execQuery(sb.toString());
					while (rs.next()) {
						String REFERENCE_NUMBER = rs.getString("REFERENCE_NUMBER");
						String CITIZEN_MOBILE_NUM = rs.getString("CITIZEN_MOBILE_NUM");
						String ORG_NAME_AR = rs.getString("ORG_NAME_AR");
						String CREATION_DATE_HIJRI = rs.getString("CREATION_DATE_HIJRI");
						String EXTERNAL_REFERENCE = rs.getString("EXTERNAL_REFERENCE");

						map.put("REFERENCE_NUMBER", REFERENCE_NUMBER);
						map.put("ORG_NAME_AR", ORG_NAME_AR);
						map.put("CREATION_DATE_HIJRI", CREATION_DATE_HIJRI);
						if (!StringUtils.isEmpty(CITIZEN_MOBILE_NUM)) {
							arr.put(CITIZEN_MOBILE_NUM);
						}

					}

					if (arr.length() == 0) {
						sb = new StringBuffer();
						sb.append("select cs.REFERENCE_NUMBER , cz.CITIZEN_MOBILE_NUM  From " + ctsSchema
								+ ".csfolder cs   left join " + ctsSchema
								+ ".cts_persons cp on cs.dkey = cp.FOLDER_ID     left join " + ctsSchema
								+ ".cts_citizens cz on cp.CITIZEN_ID = cz.dkey  ");
						sb.append("join " + ctsSchema
								+ ".cts_folder_link cl on cl.LINKED_FOLDER_ID = cs.DKEY and cl.folder_id= ")
								.append(documentId);
						rs2 = db.execQuery(sb.toString());
						while (rs2.next()) {

							String INC_REFERENCE_NUMBER = rs2.getString("REFERENCE_NUMBER");
							map.put("INC_REFERENCE_NUMBER", INC_REFERENCE_NUMBER);
							String CITIZEN_MOBILE_NUM = rs2.getString("CITIZEN_MOBILE_NUM");
							if (!StringUtils.isEmpty(CITIZEN_MOBILE_NUM)) {
								arr.put(CITIZEN_MOBILE_NUM);
								Incoming = true;
							}
						}

					}

					if (arr.length() > 0) {
						if (!Incoming) {

							System.out.println("Outgoing ---------");
							String smsText = clsStaticData.transKeyWord("SMSOutgoingText", "AR");
							smsText = smsText.replaceAll("<reference_number>", (String) map.get("REFERENCE_NUMBER"));
							smsText = smsText.replaceAll("<ext_org>", (String) map.get("ORG_NAME_AR"));
							smsText = smsText.replaceAll("<creation_date_h>", (String) map.get("CREATION_DATE_HIJRI"));

							System.out.println("smsText ---------" + smsText);

							try {
								for (int i = 0; i < arr.length(); i++) {

									ut.sendSMS(smsText, arr.getString(i));
								}
							} catch (Exception e) {
								e.printStackTrace();
							}

						}

						/*
						 * else { System.out.println("Incoming ---------"); String smsText =
						 * clsStaticData.transKeyWord("SMSIncomingOutText", "AR"); smsText =
						 * smsText.replaceAll("<reference_number>",(String)
						 * map.get("INC_REFERENCE_NUMBER")); smsText =
						 * smsText.replaceAll("<outgoing_number>", (String)
						 * map.get("REFERENCE_NUMBER")); smsText =
						 * smsText.replaceAll("<transfer_to_dept>", (String) map.get("ORG_NAME_AR"));
						 * for(int i=0;i<arr.length();i++){
						 * 
						 * ut.sendSMS(smsText, arr.getString(i)); } }
						 */
					}
				} catch (Exception ex) {
					ex.printStackTrace();
				} finally {
					DBUtil.closeRS(rs);
					DBUtil.closeRS(rs2);
					DBUtil.close(db);
				}
			}
		}, 1, TimeUnit.SECONDS);
	}

	public String SendTransfer(String transferId, String documentId, String userCode) throws Exception {

		DBUtil db = null;
		JSONObject jret;
		String type = "";
		String target = "";
		String ccinternal = "";
		String ccexternal = "";
		String source = "";
		ResultSet res = null;
		JSONObject mainObj = new JSONObject();
		JSONObject tranObj = new JSONObject();
		PreparedStatement preparedStatement = null;
		String result = "";

		try {
			db = new DBUtil("CTS");
			String sqlQuery = "SELECT cf.dkey as FOLDERID ,cf.type TYPE , ct.dkey as TRANSFERID , cf.target as TARGET , cf.ccexternal CCEXTERNAL , cf.ccinternal CCINTERNAL,cf.source SOURCE FROM CSFOLDER CF , CTS_TRANSFER CT WHERE CF.DKEY = CT.FOLDER_ID AND  CF.DKEY = ? AND CT.DKEY = ?  AND CT.PARENT_TRANSFER IS NULL ";
			preparedStatement = db.getConnection().prepareStatement(sqlQuery);
			preparedStatement.setString(1, documentId);
			preparedStatement.setString(2, transferId);

			res = preparedStatement.executeQuery();
			while (res.next()) {
				documentId = res.getString("FOLDERID");
				transferId = res.getString("TRANSFERID");
				ccinternal = res.getString("CCINTERNAL");
				ccexternal = res.getString("CCEXTERNAL");
				target = res.getString("TARGET");
				type = res.getString("TYPE");
				source = res.getString("SOURCE");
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
			tranObj.put("Priority", 1);
			tranObj.put("RecipientIsContact", "false");
			tranObj.put("RecipientIsGroup", "");
			tranObj.put("RecipientGctId", target);
			tranObj.put("genericId", target);
			tranObj.put("isExternal", "Outgoing".equals(type) ? "true" : "false");
			tranObj.put("menuMode", "Inbox");
			tranObj.put("isFollowUp", "false");
			arr.put(tranObj);
			if (ccexternal != null) {
				String[] CCExternal = ccexternal.split(",");
				for (int i = 0; i < CCExternal.length; i++) {
					tranObj = new JSONObject();
					tranObj.put("CCed", "true");
					tranObj.put("PublicComment", "");
					tranObj.put("Comments", "");
					tranObj.put("Purpose", 1);
					tranObj.put("Priority", 1);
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
			if (ccinternal != null) {
				String[] CCInternal = ccinternal.split(",");
				for (int i = 0; i < CCInternal.length; i++) {
					tranObj = new JSONObject();
					tranObj.put("CCed", "true");
					tranObj.put("PublicComment", "");
					tranObj.put("Comments", "");
					tranObj.put("Purpose", 1);
					tranObj.put("Priority", 1);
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
			if ("acc".equals(CurrentESSession.getUserCode())) {
				result = theBO.CreateMultiTransfer(mainObj.toString(), true);
			} else {
				result = theBO.CreateMultiTransfer(mainObj.toString(), false);
			}

			// MBA
			if ("Outgoing".equals(type)) {

				System.out.println("Send Sms");
				sendOutgoingSMS(documentId);

			}

		} finally {
			DBUtil.closeRS(res);
			DBUtil.closePrepareStatement(preparedStatement);
			DBUtil.close(db);
		}
		return result;
	}

	public String ArchiveTransfer(String Label, String H_date, String G_date, String Notes, String transferId)
			throws Exception {
		String apiUrl = "http://10.60.25.39:8085/rest/DMSRestService/"; // Stage
		//String apiUrl = "http://10.60.21.70:8080/rest/DMSRestService/"; // Production
		String InsertAction = "InsertRecordAndAttachBase64";
		String AuthAction = "Authenticate";
		StringBuilder response = new StringBuilder();
		try {
			String userdkey = CurrentESSession.getAttributeString("userkey", "");
			String dept = CurrentESSession.getAttributeString("ctsDepartment", "");
			String AuthToken = getDMSToken(apiUrl + AuthAction);
			// Create a URL object
			URL url = new URL(apiUrl + InsertAction);
			// Open a connection
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			// Set the request method
			conn.setRequestMethod("POST");
			conn.setDoOutput(true);
			// Set request headers if needed
			conn.setRequestProperty("Content-Type", "application/json");
			conn.setRequestProperty("Accept", "application/json");
			conn.setRequestProperty("Token", AuthToken);
			String body = "{" + "    \"sProfileURI\": \"esprf:///DMS/CTSINT/\","
					+ "    \"sAttributes\": \"[{'DOCUMENT_SUBJECT':'" + Label + "','DOCUMENT_H_DATE':'" + H_date + "',"
					+ "'DOCUMENT_G_DATE':'" + G_date + "','USER_NAME':'" + userdkey + "','DEPT_NAME':'" + dept
					+ "'}]\"," + "    \"sDepartmentId\": \"" + dept + "\"," + "    \"sNodeId\": \"" + dept + "\","
					+ "    \"attachments\": " + getTransferDocs(transferId) + "}";
			try (OutputStream os = conn.getOutputStream()) {
				byte[] input = body.getBytes("utf-8");
				os.write(input, 0, input.length);
			}

			// TKAMOL
			// Get the response code
			int responseCode = conn.getResponseCode();
			System.out.println("Response Code: " + responseCode);

			// Read the response
			if (responseCode == HttpURLConnection.HTTP_OK) { // success
				BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
				String inputLine;

				while ((inputLine = in.readLine()) != null) {
					response.append(inputLine);
				}
				in.close();
				try {
					// Parse the outer JSON
					JSONObject outerJson = new JSONObject(response);

					// Extract the Metadata as a string
					String metadata = outerJson.getString("Metadata");

					// Parse the inner JSON (Metadata)
					JSONObject innerJson = new JSONObject(metadata);

					// Display the parsed JSON objects
					System.out.println("Outer JSON: " + outerJson.toString(2)); // Pretty print with indent
					System.out.println("Inner JSON (Metadata): " + innerJson.toString(2)); // Pretty print with indent

					String regex = "esprf:///DMS/TKAMOL/(\\d+)";
					java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(regex);
					java.util.regex.Matcher matcher = pattern.matcher(metadata);

					if (matcher.find()) {
						// Group 1 will contain the number after 'esprf:///DMS/TKAMOL/'
						String number = matcher.group(1);
						System.out.println("Extracted Number: " + number);
					} else {
						System.out.println("Number not found.");
					}

				} catch (org.json.JSONException e) {
					System.out.println("JSON parsing error: " + e.getMessage());
				}

				System.out.println("Response: " + response);
			} else {
				System.out.println("GET request not worked");
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return response.toString();
	}

	public String getTransferDocs(String transferID) {
		String docs = "";
		String sql = "select cd.DKEY, cd.DESCRIPTION,cd.DOCNAME   from csdocs cd "
				+ "left join TAKAMOL_CTS..CTS_ATTACHMENT cta on cta.DKEY = cd.RECORDKEY  "
				+ "where cd.TABLENAME = 'CTS_ATTACHMENT' and cta.FOLDER_ID = " + transferID;
		JSONArray jsonArr = new JSONArray();
		DBUtil db = null;
		ResultSet rs = null;
		try {
			db = new DBUtil("dPortal");
			rs = db.execQuery(sql);

			while (rs.next()) {
				if (rs.getString("DOCNAME").contains(".pdf")) {

					File f = null;
					ESDocAPI esDoc = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/" + rs.getString("DKEY"));
					f = esDoc.getFile();
					String fileas64Content = convertToBase46(f.getAbsolutePath());
					JSONObject jsonObject = new JSONObject();
					jsonObject.put("sDocName", rs.getString("DOCNAME"));
					jsonObject.put("sDescription", rs.getString("DESCRIPTION"));
					jsonObject.put("sBase64Content", fileas64Content);
					jsonArr.put(jsonObject);
				}
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		return jsonArr.toString();
	}

	public String convertToBase46(String fileName) {
		byte[] encoded;
		String name = null;
		BASE64Encoder encoder = new BASE64Encoder();
		try {
			File file = new File(fileName);
			String image = encoder.encode(FileUtils.readFileToByteArray(file));
			name = new String(image.getBytes(), StandardCharsets.US_ASCII);
		} catch (IOException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return name;
	}

	public String getDMSToken(String URL) {
		String Token = "";

		String userdkey = CurrentESSession.getAttributeString("userkey", "");

		try {

			String Password = SqlTool.selectOneString("dPortal",
					"SELECT PASSWORD FROM CSUSER WHERE DKEY =" + CurrentESSession.getAttributeString("userkey", ""));
			URL url = new URL(URL + "?sUserCode=" + CurrentESSession.getUserCode() + "&sPassWord=" + Password);
			// Open a connection
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			// Set the request method
			conn.setRequestMethod("GET");
			// Set request headers if needed
			conn.setRequestProperty("Accept", "application/json");

			// Get the response code
			int responseCode = conn.getResponseCode();
			System.out.println("Response Code: " + responseCode);

			// Read the response
			if (responseCode == HttpURLConnection.HTTP_OK) { // success
				BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
				String inputLine;
				StringBuilder response = new StringBuilder();

				while ((inputLine = in.readLine()) != null) {
					response.append(inputLine);
				}
				in.close();
				JSONObject jsonObject = new JSONObject(response.toString());

				// Extract the tokenId
				Token = jsonObject.getString("tokenId");
				// Print the response
				System.out.println("Response: " + Token);
			} else {
				System.out.println("GET request not worked");
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return Token;
	}
	
	
	
	
	public String getDMSNode(String URL, String Token, String Dept) {
		String NodeId = "";
		try {
			String DeptNameAr = SqlTool.selectOneString("dPortal",
					"SELECT DESCRIPTION_AR FROM CSROLE WHERE DKEY =" + Dept);

			// Create JSON object for the request body
			JSONObject jsonInput = new JSONObject();
			jsonInput.put("sNodeName_AR", DeptNameAr);
			jsonInput.put("sNodeName_EN", DeptNameAr);
			jsonInput.put("sContentType", "esprf:///DMS/CTSINTEG/");
			jsonInput.put("sNodeID",
					SqlTool.selectOneString("DMS", "select DKEY from HDSNODE where NAME='CTS Documents' and FATHER_ID=2"));

			// Open a connection
			URL url = new URL(URL);
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setRequestMethod("POST");
			conn.setDoOutput(true);

			// Set request headers
			conn.setRequestProperty("Content-Type", "application/json");
			conn.setRequestProperty("Token", Token);

			// Send the request body
			try (OutputStream os = conn.getOutputStream()) {
				byte[] input = jsonInput.toString().getBytes("utf-8");
				os.write(input, 0, input.length);
			}

			// Get the response code
			int responseCode = conn.getResponseCode();
			System.out.println("Response Code: " + responseCode);

			// Read the response
			if (responseCode == HttpURLConnection.HTTP_OK) { // success
				BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
				String inputLine;
				StringBuilder response = new StringBuilder();

				while ((inputLine = in.readLine()) != null) {
					response.append(inputLine);
				}
				in.close();
				JSONObject jsonObject = new JSONObject(response.toString());
				JSONObject responseObject = jsonObject.getJSONObject("response");

				// Get the Node_ID // Extract the Node ID
				NodeId = responseObject.getString("Node_ID");
				// Print the response
				System.out.println("Response: " + NodeId);
			} else {
				System.out.println("POST request not worked");
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return NodeId;
	}
	public String archiveOldClosedTransfers(String folderId) { // Only for integrate the old closed data in CTS
		String docs = "";
		String sql = "select  f.TYPE,f.YEAR,t.DKEY,f.LABEL,f.REFERENCE_NUMBER,t.CLOSE_REASON,t.FOLDER_ID,t.TRANSFER_TO_DEPT_ID,t.TRANSFER_FROM_DEPT_ID,t.TRANSFER_HIJRI_DATE,"
				+ "			t.TRANSFER_DATE,t.CLOSEDBY_ID from CTS_TRANSFER t  "
				+ "			left join CSFOLDER f on f.DKEY = t.FOLDER_ID "
				+ "			where t.TRANSFER_STATUS='Closed' and t.CLOSEDBY_ID IS NOT NULL and t.CLOSEDBY_ID!=''  AND t.TRANSFER_TYPE = 'TO' "
				+ "			 AND f.IS_ARCHIVED IS NULL AND t.TRANSFER_TO_DEPT_ID IS NOT NULL ";
		if (!folderId.equalsIgnoreCase("") || !folderId.isEmpty()) {
			sql = sql + " and f.dkey=" + folderId;

		}

		sql = sql + "		order by t.dkey desc";

		DBUtil db = null;
		ResultSet rs = null;
		String currentUserId = CurrentESSession.getAttributeString("ctsUserId", "");
		try {
			db = new DBUtil("CTS");
			rs = db.execQuery(sql);
			while (rs.next()) {
				String folder_id = rs.getString("FOLDER_ID");
				String hDate = rs.getString("TRANSFER_HIJRI_DATE");
				String gDate = rs.getString("TRANSFER_DATE");
				String CloseReason = rs.getString("CLOSE_REASON");
				String Transfer_to_dept = rs.getString("TRANSFER_TO_DEPT_ID");
				//String closed_by = rs.getString("CLOSEDBY_ID");
				String closed_by = "link".equals(rs.getString("CLOSEDBY_ID")) ? currentUserId : rs.getString("CLOSEDBY_ID");
				String Label = rs.getString("LABEL");
				String type = rs.getString("TYPE");
				String ref_number = rs.getString("REFERENCE_NUMBER");
				String transfer_year = rs.getString("YEAR");
				String transfer_condition = "1";
				String Transfer_from_dept_id = rs.getString("TRANSFER_FROM_DEPT_ID");
				String isOk = ArchiveOldTransfer(Label, hDate, gDate, CloseReason, folder_id, Transfer_to_dept,
						ref_number, closed_by, type, transfer_year, transfer_condition, Transfer_from_dept_id);
				if (isOk.equalsIgnoreCase("true"))
					SqlTool.execute("CTS", "update CSFOLDER set IS_ARCHIVED = 1 where dkey=" + folder_id);
			}

		} catch (Exception e) {
			// TODO: handle exception
		}
		return "Done";
	}

	public String archiveOutGoingTransfers(String folderId) { // Only for integrate the outgoing data in CTS
		String docs = "";
		String sql = "select f.YEAR,f.TYPE,t.DKEY,f.LABEL,t.TRANSFER_FROM_ID,f.REFERENCE_NUMBER,t.CLOSE_REASON,t.FOLDER_ID,t.TRANSFER_TO_DEPT_ID,t.TRANSFER_FROM_DEPT_ID,t.TRANSFER_HIJRI_DATE,"
				+ "			t.TRANSFER_DATE,t.CLOSEDBY_ID from CTS_TRANSFER t  "
				+ "			left join CSFOLDER f on f.DKEY = t.FOLDER_ID "
				+ "			where t.TRANSFER_STATUS='Closed'  AND t.TRANSFER_TYPE = 'TO' "
				+ "			 AND f.IS_ARCHIVED IS NULL AND t.TRANSFER_TO_DEPT_ID IS NOT NULL AND f.TYPE='Outgoing'";
		if (!folderId.equalsIgnoreCase("") || !folderId.isEmpty()) {
			sql = sql + " and f.dkey=" + folderId;

		}

		sql = sql + "		order by t.dkey desc";

		DBUtil db = null;
		ResultSet rs = null;
		try {
			db = new DBUtil("CTS");
			rs = db.execQuery(sql);
			while (rs.next()) {
				String folder_id = rs.getString("FOLDER_ID");
				String hDate = rs.getString("TRANSFER_HIJRI_DATE");
				String gDate = rs.getString("TRANSFER_DATE");
				String CloseReason = rs.getString("CLOSE_REASON");
				String Transfer_to_dept = rs.getString("TRANSFER_TO_DEPT_ID");
				String closed_by = rs.getString("TRANSFER_FROM_ID");
				String Label = rs.getString("LABEL");
				String type = rs.getString("TYPE");
				String ref_number = rs.getString("REFERENCE_NUMBER");
				String transfer_year = rs.getString("YEAR");
				String transfer_condition = "Integration";
				String Transfer_from_dept_id = rs.getString("TRANSFER_FROM_DEPT_ID");
				String isOk = ArchiveOldTransfer(Label, hDate, gDate, CloseReason, folder_id, Transfer_to_dept,
						ref_number, closed_by, type, transfer_year, transfer_condition, Transfer_from_dept_id);

				if (isOk.equalsIgnoreCase("true"))
					SqlTool.execute("CTS", "update CSFOLDER set IS_ARCHIVED = 1 where dkey=" + folder_id);
			}

		} catch (Exception e) {
			// TODO: handle exception
		}
		return "Done";
	}

	public String ArchiveOldTransfers(String Label, String H_date, String G_date, String Notes, String transferId,
			String Transfer_to_dept_id, String ref_number, String closed_by) throws Exception {
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String apiUrl = ctscService.getParam("DMS_INTEGRATION_URL").getValue() + "/rest/DMSRestService/"; // LOCAL

		String InsertAction = "InsertRecordAndAttachBase64";
		String AuthAction = "Authenticate";
		String createFolder = "AddCabinet";

		StringBuilder response = new StringBuilder();
		try {
			String userdkey = closed_by;
			if (closed_by.equalsIgnoreCase("link")) {
				userdkey = "53";
			}
			String dept = Transfer_to_dept_id;// SqlTool.selectOneString("dPortal", "select DESCRIPTION_AR from CSROLE
												// where dkey ="+Transfer_to_dept_id);

			ESToken token = new ESToken("admin", -1, 20, true, null);
			String AuthToken = token.toString(); // getDMSToken(apiUrl + AuthAction); // Create a URL object
			URL url = new URL(apiUrl + InsertAction);

			String NodeId = getDMSNode(apiUrl + createFolder, AuthToken, dept);// getDMSNodeLocal(Transfer_to_dept_id);//

			// Open a connection
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			// Set the request method
			conn.setRequestMethod("POST");
			conn.setDoOutput(true);
			// Set request headers if needed
			conn.setRequestProperty("Content-Type", "application/json");
			conn.setRequestProperty("Accept", "application/json");
			conn.setRequestProperty("Token", AuthToken);

			String body = "{" + "    \"sProfileURI\": \"esprf:///DMS/CTSINTEG/\","
					+ "    \"sAttributes\": \"[{'DOCUMENT_SUBJECT':'" + Label + "','DOCUMENT_NUMBER':'" + ref_number
					+ "','DOCUMENT_DATE_HIJRI':'" + H_date + "'" + ",'ARCHIVED_BY':" + userdkey
					+ ",'COMMING_FROM_DEPT':" + dept + ",'DOCUMENT_DEPT':'" + dept + "'}]\","
					+ "    \"sDepartmentId\": \"" + dept + "\"," + "    \"sNodeId\": \"" + NodeId + "\","
					+ "    \"attachments\": " + getTransferDocs(transferId) + "}";
			try (OutputStream os = conn.getOutputStream()) {
				byte[] input = body.getBytes("utf-8");
				os.write(input, 0, input.length);
			} catch (Exception ex) {

			}
			// Get the response code
			int responseCode = conn.getResponseCode();
			System.out.println("Response Code: " + responseCode);

			// Read the response
			if (responseCode == HttpURLConnection.HTTP_OK) { // success
				BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
				String inputLine;

				while ((inputLine = in.readLine()) != null) {
					response.append(inputLine);
				}
				in.close();
				// SqlTool.execute("DMS", "update HDSDATALST set
				// USERCREAT='"+SqlTool.selectOneString("dPortal", "select USERCODE from CSUSER
				// where dkey ="+userdkey)+"',CREATED_BY_DEPT="+Transfer_to_dept_id+" where
				// OBJ_DKEY = "+SqlTool.selectOneString("DMS", "select max(dkey) from
				// CTS_INTEGRATION")+" and OBJ_TABLENAME = 'CTSINTEG'");

				System.out.println("Response: " + response);
			} else {
				System.out.println("GET request not worked");
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return response.toString();
	}

	public String ArchiveOldTransfer(String Label, String H_date, String G_date, String Notes, String folderId,
			String Transfer_to_dept_id, String ref_number, String closed_by, String type, String transfer_year,
			String transfer_condition, String Transfer_from_dept_id) throws Exception {
		String isOk = "false";
		DMSModifyFcts modify = null;
		DBUtil dbSys = null;
		DBUtil dbData = null;
		boolean bAutoCommitData = true;
		boolean bAutoCommitSys = true;
		HdsTrVwExt hdsTreeView = null;
		DmsContentTypeObject contentType = null;
		String tableNameURI = StringUtils.EMPTY;
		TableDesc tdesc = null;
		hdsNode node = null;
		ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
		try {
			String userdkey = closed_by;
			if (closed_by.equalsIgnoreCase("link")) {
				userdkey = "53";
			}
			String dept = Transfer_to_dept_id;// SqlTool.selectOneString("dPortal", "select DESCRIPTION_AR from CSROLE
												// where dkey ="+Transfer_to_dept_id);

			String DeptNameAr = SqlTool.selectOneString("dPortal",
					"SELECT DESCRIPTION_AR FROM CSROLE WHERE DKEY =" + dept);
			String DeptNameEN = SqlTool.selectOneString("dPortal",
					"SELECT TRIM(DESCRIPTION) FROM CSROLE WHERE DKEY =" + dept);

			String sNodeID = SqlTool.selectOneString("DMS",
					"select DKEY from HDSNODE where NAME='CTS Documents' and FATHER_ID=2");
			System.out.print("\n\n Adding Cabinet for Folder   " + folderId + "\n\n\n");
			String NodeId = addcabinet(DeptNameAr, DeptNameEN, "esprf:///DMS/CTSINT/", sNodeID, dept);

			String currentUser = CurrentESSession.getUserCode();
			String dbName = StringUtils.EMPTY;

			modify = new DMSModifyFcts(arrerr);
			ESPRF esprf = new ESPRF("esprf:///DMS/CTSINT/");
			HDSService hdsService = (HDSService) clsStaticData.getService(serviceList.STR_HDS);
			dbName = hdsService.getHdsDBName();
			dbData = modify.getFromDBUtilPool(dbName);
			dbSys = modify.getFromDBUtilPool(DMSService.DBdPortalName);

			bAutoCommitData = dbData.getAutoCommit();
			dbData.setAutoCommit(false);
			bAutoCommitSys = dbSys.getAutoCommit();
			dbSys.setAutoCommit(false);

			hdsTreeView = new HdsTrVwExt(currentUser, dbName);
			String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);

			if (DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(prfCode)
					&& DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getType()
							.equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD)) {
				contentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode);
				tdesc = new TableDesc(contentType.getTableId());
				tableNameURI = ESDB.toURI(tdesc.getDBName(), tdesc.getTableName(), StringUtils.EMPTY);
				node = new hdsNode(new Long(NodeId), dbSys, dbData, currentUser);

				String documentUri = "";
				
				
				
				DateTimeFormatter inputFormatter =
		                DateTimeFormatter.ofPattern("d-M-yyyy");
				 DateTimeFormatter inputFormatterG = new DateTimeFormatterBuilder()
			                .appendPattern("yyyy-MM-dd HH:mm:ss")
			                .optionalStart()
			                .appendFraction(ChronoField.MILLI_OF_SECOND, 0, 3, true)
			                .optionalEnd()
			                .toFormatter();

		        DateTimeFormatter outputFormatter =
		                DateTimeFormatter.ofPattern("dd/MM/yyyy");

		    

		        LocalDate date = LocalDate.parse(H_date, inputFormatter);
		        LocalDateTime  dateG = LocalDateTime.parse(G_date, inputFormatterG);

		        // تحويل LocalDate إلى النص بالصيغة الجديدة
		        H_date = date.format(outputFormatter);
		        G_date = dateG.format(outputFormatter);

				// if (node.get().getAttr().NodeID() != -1) {
				System.out.print("\n\n Adding Record in DMS   " + folderId + "\n\n\n");
				ESAMngRecords objMngRcds = new ESAMngRecords(tableNameURI, "esprf:///DMS/CTSINT/");
				objMngRcds.setAttribute("DOCUMENT_SUBJECT", Label);
				objMngRcds.setAttribute("DOCUMENT_NUMBER", ref_number);
				objMngRcds.setAttribute("DOCUMENT_DATE_HIJRI", H_date);
				objMngRcds.setAttribute("DOCUMENT_DATE", G_date);
				objMngRcds.setAttribute("ARCHIVED_BY", userdkey);
				objMngRcds.setAttribute("COMMING_FROM_DEPT", dept);
				objMngRcds.setAttribute("DOCUMENT_DEPT", dept);
				// objMngRcds.setAttribute("DOCUMENT_TYPE", type);
				objMngRcds.setAttribute("DOCUMENT_YEAR", transfer_year);
				objMngRcds.setAttribute("DOCUMENT_CONDITION_STATUS", transfer_condition);

				CurrentESSession.setAttribute("dmsUserDefaultDepartmentId", dept);
				ESARecord objRecord = objMngRcds.addRecord();

				hdsTreeView.addObjToNode(new Long(NodeId), objRecord.esdbURI().toString(),
						objRecord.esprfURI().toString(), objRecord.code(), false, modify);
				String newsProfileURI = ESPRF.toURI(dbName, prfCode, objRecord.code());
				System.out.print("\n\n Adding Record Done  newsProfileURI  " + newsProfileURI + "\n\n\n");

				String sql = "select cd.DKEY, cd.DESCRIPTION,cd.DOCNAME   from csdocs cd "
						+ " join TAKAMOL_CTS..CTS_ATTACHMENT cta on cta.DKEY = cd.RECORDKEY  "
						+ "where cd.TABLENAME = 'CTS_ATTACHMENT' and cd.CURRENT_VERSION='true' and cta.FOLDER_ID = "
						+ folderId;

				DBUtil db = null;
				ResultSet rs = null;

				try {
					db = new DBUtil("dPortal");
//					String isLive = SqlTool.selectOneString("DMS",
//							"select PARAM_VALUE from  CONFIG_PARAMS" + " where PARAM_KEY='isLive'");
//					if (isLive.equals("1")) {
						rs = db.execQuery(sql);

						while (rs.next()) {
							int pc = 1;
							String docName = rs.getString("DOCNAME");
							try {
								System.out.print("\n\n Adding Attachment Id " + rs.getString("DKEY") + "\n\n\n");
								File f = null;
								ESDocAPI esDoc = new ESDocAPI(
										"getdocs:///DocMapCSDOCS.dPortal/" + rs.getString("DKEY"));
								f = esDoc.getFile();
								// String fileExt =
								// f.getAbsolutePath().substring(f.getAbsolutePath().lastIndexOf(".")).toLowerCase();
								//
								Hashtable<String, String> metadata = new Hashtable<String, String>();

								metadata.put("NB_PAGES", new Integer(pc).toString());

								ESDocParams docParams = new ESDocParams(f);
								docParams.setMetadata(metadata);

								docParams.setDescription(rs.getString("DESCRIPTION"));
								docParams.setDocName(docName);

								ESDocRecordExt esdocRecord = new ESDocRecordExt(objRecord.dbname(),
										objRecord.tablename(), objRecord.code(), false, dbSys, dbData);
								esdocRecord.attachDoc(docParams);

								dbData.commit();
								dbSys.commit();

								System.out
										.print("\n\n Done----Adding Attachment Id " + rs.getString("DKEY") + "\n\n\n");
							} catch (Exception e) {
								e.printStackTrace();
							}

						}
//					}
				} catch (Exception e) {
					// TODO: handle exception
				} finally {
					DBUtil.closeRS(rs);
					DBUtil.close(db);
				}

				// }else{
				// throw new IllegalArgumentException();
				//
				// }
				//

			} else {
				throw new IllegalArgumentException();

			}

			isOk = "true";
			dbData.commit();
			dbSys.commit();

		} catch (Exception e) {
			e.printStackTrace();
			if (modify != null) {
				try {
					modify.rollBackDBUtilPool();
				} catch (SQLException e1) {

					e1.printStackTrace();
				}
			}
		} finally {

			if (null != hdsTreeView)
				hdsTreeView.close();
			if (node != null) {
				node.close();
			}
			if (modify != null) {
				try {
					modify.close();
					modify.closeDBUtilPool();
				} catch (Exception e) {
					e.printStackTrace();

				}

			}

		}

		System.out.print("\n\n Done----Adding Folder isOk: " + isOk + "\n\n\n");
		return isOk;
	}
	
	public String addcabinet(String sNodeName_AR, String sNodeName_EN, String sContentType, String sNodeID,
			String roleId) throws JSONException, SQLException {
		DBUtil dbconn = null;
		String nodeId = "";
		try {
			dbconn = new DBUtil("DMS");
			String Dept_ID = SqlTool.selectOneString("dPortal",
					"select DKEY from CSROLE where DESCRIPTION_AR = N'" + sNodeName_AR + "'");
			int nodeDkey = SqlTool.selectOneInteger(dbconn, "select DKEY from hdsnode where NAME=N'" + sNodeName_EN
					+ "' and NAME_AR=N'" + sNodeName_AR + "' and FATHER_ID =" + sNodeID);
			if (nodeDkey > 1) {

				nodeId = nodeDkey + "";
				int perm = SqlTool.selectOneInteger(dbconn,
						"select HNR_DKEY from HDSNODERIGHT where HNR_ACTORID=" + roleId + " and HNR_NODEID=" + nodeId);
				if (perm == 0) {
					String qry4 = "insert into HDSNODERIGHT (HNR_ACTORTYPE,HNR_ACTORID,HNR_NODEID,HNR_RIGHT0,HNR_RIGHT1,HNR_RIGHT2,HNR_RIGHT3,HNR_RIGHT4,HNR_RIGHT5,HNR_RIGHT6,HNR_RIGHT7,HNR_RIGHT8,HNR_RIGHT9)\r\n"
							+ "values(1," + roleId + "," + nodeId + ",1,0,1,1,1,1,1,1,1,0);";
					dbconn.executeUpdate(qry4);
					System.out.print(
							"\n\n Permission Added to node : " + nodeId + "  And RoleId : " + roleId + " \n\n\n");

				}

				System.out.print("\n\n Node Already Exists  " + nodeId + "\n\n\n");

			} else {
				
				String qry1 = "INSERT INTO HDSNODE (FATHER_ID,NAME,NAME_AR,DFLTASSOCTYPE,NODE_TYPE,SKELETON,TEMPLATE,NODEREFID,RETENTIONID)"
						+ "VALUES(" + sNodeID + ",N'" + sNodeName_EN + "',N'" + sNodeName_AR + "',-1,-1,1,-1,-9,0);";
				dbconn.executeUpdate(qry1);
				int newNode = SqlTool.selectOneInteger("DMS", "select DKEY from hdsnode where NAME=N'" + sNodeName_EN
						+ "' and NAME_AR=N'" + sNodeName_AR + "' and FATHER_ID =" + sNodeID);
				ESPRF esprf = new ESPRF(sContentType);
				String PRfCode = esprf.getPart(ESPRF.PART_PRFCODE);
				String prfAr = SqlTool.selectOneString("DMS",
						"select CT_DESCRIPTION from DMS_CTTYPE2 where CT_NAME = '" + PRfCode + "'");
				String prfdkey = SqlTool.selectOneString("DMS",
						"select DKEY from DMS_CTTYPE2 where CT_NAME = '" + PRfCode + "'");

				String qry2 = "INSERT INTO DMSNODE_CTTYPE2 (DKEY,NODE_ID,CONTENTTYPE_ID,CT_ORDER,DESCRITION,VISIBLE)"
						+ "VALUES((SELECT ISNULL(MAX(DKEY), 0) + 1 FROM DMSNODE_CTTYPE2)," + newNode
						+ ",1,2,'Folder Content Type',1);";
				String qry3 = "INSERT INTO DMSNODE_CTTYPE2 (DKEY,NODE_ID,CONTENTTYPE_ID,CT_ORDER,DESCRITION,VISIBLE)"
						+ "VALUES((SELECT ISNULL(MAX(DKEY), 0) + 1 FROM DMSNODE_CTTYPE2)," + newNode + "," + prfdkey
						+ ",1,N'" + prfAr + "',1);";
				dbconn.executeUpdate(qry2);
				dbconn.executeUpdate(qry3);
				String sql_3 = "update TAKAMOL_PORTAL..CSCOUNT  set MAXKEY =(select MAX(DKEY)from DMSNODE_CTTYPE2) where TABLENAME='DMSNODE_CTTYPE2' and DBNAME='DMS';";
				dbconn.executeUpdate(sql_3);
				String qry4 = "insert into HDSNODERIGHT (HNR_ACTORTYPE,HNR_ACTORID,HNR_NODEID,HNR_RIGHT0,HNR_RIGHT1,HNR_RIGHT2,HNR_RIGHT3,HNR_RIGHT4,HNR_RIGHT5,HNR_RIGHT6,HNR_RIGHT7,HNR_RIGHT8,HNR_RIGHT9)\r\n"
						+ "values(1," + roleId + "," + newNode + ",1,1,1,1,1,1,1,1,1,1);";
				// String qry5 = "insert into HDSNODERIGHT
				// (HNR_ACTORTYPE,HNR_ACTORID,HNR_NODEID,HNR_RIGHT0,HNR_RIGHT1,HNR_RIGHT2,HNR_RIGHT3,HNR_RIGHT4,HNR_RIGHT5,HNR_RIGHT6,HNR_RIGHT7,HNR_RIGHT8,HNR_RIGHT9)\r\n"
				// + "values(0,53," + newNode + ",1,1,1,1,1,1,1,1,1,1);";
				String qry_898 = "insert into HDSNODERIGHT (HNR_ACTORTYPE,HNR_ACTORID,HNR_NODEID,HNR_RIGHT0,HNR_RIGHT1,HNR_RIGHT2,HNR_RIGHT3,HNR_RIGHT4,HNR_RIGHT5,HNR_RIGHT6,HNR_RIGHT7,HNR_RIGHT8,HNR_RIGHT9)\r\n"
						+ "values(1,52," + newNode + ",1,1,1,1,1,1,1,1,1,1);";
//				String qry_899 = "insert into HDSNODERIGHT (HNR_ACTORTYPE,HNR_ACTORID,HNR_NODEID,HNR_RIGHT0,HNR_RIGHT1,HNR_RIGHT2,HNR_RIGHT3,HNR_RIGHT4,HNR_RIGHT5,HNR_RIGHT6,HNR_RIGHT7,HNR_RIGHT8,HNR_RIGHT9)\r\n"
//						+ "values(1,50," + newNode + ",1,1,1,1,1,1,1,1,1,1);";

				String sql_4 = "insert into DMSFOLDER_CTTYPE (dkey,NODE_ID,CONTENT_TYPE,RECORD_KEY)values((SELECT ISNULL(MAX(DKEY), 0) + 1 FROM DMSFOLDER_CTTYPE),"
						+ newNode + ",1,(1+(SELECT top 1 RECORD_KEY FROM DMSFOLDER_CTTYPE order by dkey desc)))";
				dbconn.executeUpdate(sql_4);

				String sql_5 = "update TAKAMOL_PORTAL..CSCOUNT  set MAXKEY =(select MAX(DKEY)from DMSFOLDER_CTTYPE) where TABLENAME='DMSFOLDER_CTTYPE' and DBNAME='DMS';";
				dbconn.executeUpdate(sql_5);

				dbconn.executeUpdate(qry4);
				// dbconn.executeUpdate (qry5);
				dbconn.executeUpdate(qry_898);
//				dbconn.executeUpdate(qry_899);

				String sql_6 = "insert into DMSFOLDER (DKEY,NAME,NODEID)values((SELECT ISNULL(MAX(DKEY), 0) + 1 FROM DMSFOLDER),'"
						+ sNodeName_EN + "'," + newNode + ")";
				dbconn.executeUpdate(sql_6);

				String sql_7 = "update TAKAMOL_PORTAL..CSCOUNT  set MAXKEY =(select MAX(DKEY)from DMSFOLDER) where TABLENAME='DMSFOLDER' and DBNAME='DMS';";
				dbconn.executeUpdate(sql_7);
				String sql_8 = "  insert into DMSNDPROP(DKEY,NODEID,VERSIONING,CONTENTTYPES,DEFAULTVIEW,ISADOCUMENT,NODETYPE,ISCONTENT,REQUIRECHECKOUT)"
						+ "  select (select max(DKEY)+1 from DMSNDPROP)," + newNode
						+ ",VERSIONING,CONTENTTYPES,DEFAULTVIEW,ISADOCUMENT,NODETYPE,ISCONTENT,'No' from DMSNDPROP where NODEID=(select DKEY from HDSNODE where NAME='CTS Documents' and FATHER_ID=2)";
				dbconn.executeUpdate(sql_8);
				String sql_9 = "update TAKAMOL_PORTAL..CSCOUNT  set MAXKEY =(select MAX(DKEY)from DMSNDPROP) where TABLENAME='DMSNDPROP' and DBNAME='DMS';";
				dbconn.executeUpdate(sql_9);

				nodeId = newNode + "";

				String ClearQry = "WITH CTE AS ( SELECT  NODE_ID, CONTENTTYPE_ID, CT_ORDER, ROW_NUMBER() OVER ( "
						+ "            PARTITION BY NODE_ID, CONTENTTYPE_ID, CT_ORDER ORDER BY (SELECT NULL) ) AS rn "
						+ "    FROM DMSNODE_CTTYPE2 WHERE NODE_ID = "+nodeId+" ) " + "DELETE FROM CTE WHERE rn > 1;";
				dbconn.executeUpdate(ClearQry);
				
				System.out.print("\n\nNew Node Added  " + nodeId + "\n\n\n");

			}

		} catch (Exception e) {
			e.printStackTrace();

		} finally {
			DBUtil.close(dbconn);

		}
		return nodeId;
	}
	
	
	
	
	
	
}
