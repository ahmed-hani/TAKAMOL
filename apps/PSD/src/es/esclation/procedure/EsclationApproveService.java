package es.esclation.procedure;

import java.sql.ResultSet;
import java.sql.Statement;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.fld.Folder;
import es.cls.services.CTSCService;

public class EsclationApproveService {

	private DBUtil dbUtil;
	private java.sql.Connection conn;
	private Statement stmt;
	private ResultSet res;
	private CTSCService ctscService;
	private String ctsSchema;

	public EsclationApproveService() {

		this.ctscService = (CTSCService) clsStaticData.getService("ctsc");
		this.ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
	}

	public boolean checkOpenedEsclationApproveByFolderId(long folderId) {

		boolean result = true;
		String query = " SELECT COUNT(*) COUNT FROM " + ctsSchema + ".CTS_ESCLATION_APPROVE WHERE FOLDER_ID = " + folderId + " AND APPROVAL_STATUS IS NULL ";

		try {
			
			dbUtil = new DBUtil();
			res = dbUtil.execQuery(query);

			while (res.next()) {
				result = res.getLong("COUNT") > 0 ? true : false;
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(dbUtil);
		}

		return result;
	}

	public boolean addEsclationApproveRecord(long folderId, String userCode, Integer period, Integer isReplyRequired,
			long priority, String approvalDept) {

		String query = " INSERT INTO " + ctsSchema + ".CTS_ESCLATION_APPROVE (DKEY , FOLDER_ID , REQUIRED_USER_CODE , PERIOD , IS_REPLY_REQUIRED  , PRIORITY, APPROVAL_DEPT) VALUES("
				+ ctsSchema + ".CTS_ESCLATION_APPROVE_SEQ.NEXTVAL , " + folderId + " , '" + userCode + "' , " + period
				+ " , " + isReplyRequired + " , " + priority + " , '" + approvalDept + "' )";

		try {
			dbUtil = new DBUtil("CTS");
			dbUtil.executeUpdate(query);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(dbUtil);
		}

		return false;
	}

	public boolean updateEsclationApproveStatus(long dkey, String approvalUser, String status , String userBranchId) throws Exception {

		long folderId = 0;
		int period = 0;
		int isReplyRequired = 0;
		int priority = 0;
		boolean result = false;

		try {

			String query = " SELECT * FROM " + ctsSchema + ".CTS_ESCLATION_APPROVE WHERE DKEY = " + dkey;

			dbUtil = new DBUtil();
			res = dbUtil.execQuery(query);

			while (res.next()) {
				folderId = res.getLong("FOLDER_ID");
				period = res.getInt("PERIOD");
				isReplyRequired = res.getInt("IS_REPLY_REQUIRED");
				priority = res.getInt("PRIORITY");
				result = true;
			}

			if (result) {

				conn = dbUtil.getDBConnection();
				stmt = conn.createStatement();

				stmt.addBatch(" UPDATE " + ctsSchema + ".CTS_ESCLATION_APPROVE SET APPROVAL_STATUS = '" + status + "' , APPROVAL_USER_CODE = '" + approvalUser + "' " + " WHERE DKEY = " + dkey);

				if (status.equalsIgnoreCase("ACCEPT")) {

					StringBuilder stringBuilder = new StringBuilder();

					Folder folder = new Folder(String.valueOf(folderId));

					String folderDueDate = (String) folder.getAttribute("FOLDER_DUEDATE");
					String sPeriod2 = (String) folder.getAttribute("PERIOD");
					String sReplyRequired = (String) folder.getAttribute("IS_REPLY_REQUIRED");
					Integer period2 = sPeriod2 != null ? Integer.parseInt(sPeriod2) : 0;
					Integer isReplyRequired2 = sReplyRequired != null ? Integer.parseInt(sReplyRequired) : 0 ;
					String creationDate = (String) folder.getAttribute("CREATION_DATE");
					String extRefDate = (String) folder.getAttribute("EXTERNAL_REF_DATE");
					int priority2 = Integer.parseInt((String) folder.getAttribute("PRIORITY"));

					if (period > 0)
						period2 = period;
					
					if(priority > 0)
						priority2 = priority;

					if (isReplyRequired > 0) {

						isReplyRequired2 = isReplyRequired;

						if (isReplyRequired == 0) {
							stmt.addBatch(" DELETE FROM " + ctsSchema + ".CTS_FOLDER_ESCLATION WHERE FOLDER_ID = " + folderId);
							folderDueDate = null;
						} else {
							AddFolderProcedure addFolderProcedure = new AddFolderProcedure(dbUtil);
							org.json.JSONObject obj = addFolderProcedure.checkFolderEsclation(folder , priority , userBranchId);

							if (obj != null) {
								// add esclation
								period2 = period2 != null && period2 > 0 ? period2 : obj.getInt("period");
								folderDueDate = addFolderProcedure.addEvent(obj.getLong("id"), folderId, period2, creationDate, extRefDate, conn, stmt);
							}
						}
					}

					stmt.addBatch(" UPDATE " + ctsSchema + ".CSFOLDER SET PERIOD = " + period2
							+ "  , IS_REPLY_REQUIRED = " + isReplyRequired2 + "  , PRIORITY = " + priority + " , FOLDER_DUEDATE = '" + folderDueDate + "' WHERE DKEY = " + folderId);
				}

				stmt.executeBatch();
				conn.commit();
				return true;
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeStatement(stmt);
			DBUtil.closeRS(res);
			conn.close();
			DBUtil.close(dbUtil);
		}
		return false;
	}
}
