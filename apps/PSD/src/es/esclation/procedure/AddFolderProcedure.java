package es.esclation.procedure;

import java.sql.ResultSet;
import java.sql.Statement;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Hashtable;

import org.json.JSONException;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.ctsc.objects.Correspondence.CSFOLDER_CTSC;
import es.cls.fld.Folder;
import es.cls.services.CTSCService;

public class AddFolderProcedure {

	private DBUtil dbUtil;
	private ResultSet res;
	private java.sql.Connection conn;
	private Statement stmt;
	private CTSCService ctscService;
	private String ctsSchema;
	private String dportalSchema;

	public AddFolderProcedure() {
		try {
			this.dbUtil = new DBUtil("CTS");
			this.ctscService = (CTSCService) clsStaticData.getService("ctsc");
			this.ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
			this.dportalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public AddFolderProcedure(DBUtil dbUtil) {
		this.dbUtil = dbUtil;
		this.ctscService = (CTSCService) clsStaticData.getService("ctsc");
		this.ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		this.dportalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
	}

	public org.json.JSONObject checkFolderEsclation(Folder folder , long priority , String userBranchId) throws Exception {

		String type = (String) folder.getAttribute("TYPE");
		String mainSubject = (String) folder.getAttribute("MAIN_SUBJECT");
		String source = (String) folder.getAttribute("SOURCE");
		String folderId = (String) folder.getAttribute("DKEY");

		return checkFolderEsclation(folderId , type, mainSubject, source, priority, userBranchId);
	}

	public org.json.JSONObject checkFolderEsclation(JSONObject formObj , String userBranchId) throws Exception {

		String type =  (String) formObj.get(CSFOLDER_CTSC.TYPE);
		String mainSubject = (String) formObj.get(CSFOLDER_CTSC.MAIN_SUBJECT);
		String source = (String) formObj.get(CSFOLDER_CTSC.SOURCE);
		String priority = (String) formObj.get(CSFOLDER_CTSC.PRIORITY);
		String folderId = (String) formObj.get("folderId");
		
		

		return checkFolderEsclation(folderId , type, mainSubject, source, Long.parseLong(priority) , userBranchId);
	}

	private org.json.JSONObject checkFolderEsclation(String folderId , String type, String mainSubject, String source,
			long priority , String branchId) {

		try {

			StringBuilder query1 = new StringBuilder();
			query1.append(" SELECT * FROM ( SELECT * FROM ( ");

			// if ((source == null && "Internal".equalsIgnoreCase(type))
			// && (mainSubject == null ||
			// mainSubject.equalsIgnoreCase(subSubject))) {
			query1.append(" SELECT * FROM " + ctsSchema + ".BRANCH_PROCSDURE ");
			query1.append(" WHERE BRANCH_ID = " + branchId + " AND PRIORITY  = " + priority);
			query1.append(" AND SOURCE_ID is null AND MAIN_SUBJECT is null AND IS_DELETED IS NULL ");
			// }

			// if (source != null && (mainSubject == null ||
			// mainSubject.equalsIgnoreCase(subSubject))) {
			query1.append(" union SELECT * FROM " + ctsSchema + ".BRANCH_PROCSDURE ");
			query1.append(" WHERE  BRANCH_ID = " + branchId + " AND PRIORITY  = " + priority);
			query1.append(" AND SOURCE_ID = '" + source + "' AND MAIN_SUBJECT is null  AND IS_DELETED IS NULL ");
			// }

			// if ((source == null && "Internal".equalsIgnoreCase(type))
			// && (mainSubject != null &&
			// !mainSubject.equalsIgnoreCase(subSubject))) {
			query1.append(" union SELECT * FROM " + ctsSchema + ".BRANCH_PROCSDURE ");
			query1.append(" WHERE  BRANCH_ID = " + branchId + " AND  PRIORITY  = " + priority);
			query1.append(" AND SOURCE_ID is null AND MAIN_SUBJECT =  '" + mainSubject + "'  AND IS_DELETED IS NULL ");
			// }

			// if (source != null && (mainSubject != null &&
			// !mainSubject.equalsIgnoreCase(subSubject))) {
			query1.append(" union SELECT * FROM " + ctsSchema + ".BRANCH_PROCSDURE ");
			query1.append(" WHERE  BRANCH_ID = " + branchId + " AND  PRIORITY  = " + priority);
			query1.append(" AND SOURCE_ID =' " + source + "' AND MAIN_SUBJECT = ' " + mainSubject + "'  AND IS_DELETED IS NULL ");
			// }

			query1.append(" )C  ORDER BY C.PRIORITY , C.SOURCE_ID , C.MAIN_SUBJECT ) WHERE ROWNUM = 1 ");
			
//			if(folderId != null ){				
//				query1.append(" AND NOT EXISTS (SELECT * FROM " + ctsSchema + ".CTS_FOLDER_ESCLATION WHERE FOLDER_ID = " +Long.parseLong(folderId) + ") ");
//			}

			res = dbUtil.execQuery(query1.toString());

			if (res.next()) {
				org.json.JSONObject obj = new org.json.JSONObject();
				obj.put("id", res.getLong("DKEY"));
				obj.put("period", res.getInt("PERIOD"));
				return obj;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	public String addEvent(long branchProcedureId, long folderId, int period,  String creationDate) throws Exception {

		String folderDueDate = "";

		try {

			conn = dbUtil.getDBConnection();
			stmt = conn.createStatement();
		
			stmt.addBatch("DELETE FROM " + ctsSchema + ".CTS_FOLDER_ESCLATION FE WHERE FE.FOLDER_ID = " + folderId);			

			DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

//			if (extRefDate == null || extRefDate.isEmpty()) {
				if(creationDate == null){
					Calendar cal = Calendar.getInstance();
					cal.add(Calendar.DATE, period);
					folderDueDate = dateFormat.format(cal.getTime());					
				}else{
					Calendar cal2 = Calendar.getInstance();
					cal2.setTime(dateFormat.parse(creationDate));
					cal2.add(Calendar.DATE, period);
					folderDueDate = dateFormat.format(cal2.getTime());
				}
//			} else {
//				Calendar cal2 = Calendar.getInstance();
//				cal2.setTime(dateFormat.parse(extRefDate));
//				cal2.add(Calendar.DATE, period);
//				folderDueDate = dateFormat.format(cal2.getTime());
//			}

			String query2 = " SELECT * FROM " + ctsSchema + ".CTS_BRANCH_ESCLATION BE WHERE BE.PROCEDURE_ID = "
					+ branchProcedureId + " AND BE.IS_DELETED IS NULL ";

			res = dbUtil.execQuery(query2);

			while (res.next()) {

				StringBuilder sql = new StringBuilder();
				sql.append("INSERT INTO " + ctsSchema
						+ ".CTS_FOLDER_ESCLATION (DKEY , FOLDER_ID , BRANCH_ESCLATION_ID ) ");
				sql.append(" VALUES (" + ctsSchema + ".CTS_FOLDER_ESCLATION_SEQ.NEXTVAL ,");
				sql.append(folderId);
				sql.append(" , ");
				sql.append(res.getLong("DKEY"));
				sql.append(" )");

				stmt.addBatch(sql.toString());
			}

			stmt.executeBatch();
			conn.commit();

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeStatement(stmt);
			conn.close();
			DBUtil.closeRS(res);
			DBUtil.close(dbUtil);
		}

		return folderDueDate;
	}

	public void deleteEvent(long folderId) throws Exception {

		try {

			conn = dbUtil.getDBConnection();
			stmt = conn.createStatement();
		
			stmt.addBatch("DELETE FROM " + ctsSchema + ".CTS_FOLDER_ESCLATION FE WHERE FE.FOLDER_ID = " + folderId);			

			stmt.executeBatch();
			conn.commit();

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeStatement(stmt);
			conn.close();
			DBUtil.closeRS(res);
			DBUtil.close(dbUtil);
		}
	}
	
	public String addEvent(long branchProcedureId, long folderId, int period, String creationDate, String extRefDate,
			java.sql.Connection conn, Statement stmt) throws Exception {

		String folderDueDate = "";

		DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

		if (extRefDate == null || extRefDate.isEmpty()) {
			Calendar cal = Calendar.getInstance();
			cal.setTime(dateFormat.parse(creationDate));
			cal.add(Calendar.DATE, period);
			folderDueDate = dateFormat.format(cal.getTime());
		} else {
			Calendar cal2 = Calendar.getInstance();
			cal2.setTime(dateFormat.parse(extRefDate));
			cal2.add(Calendar.DATE, period);
			folderDueDate = dateFormat.format(cal2.getTime());
		}

		String query2 = " SELECT * FROM " + ctsSchema + ".CTS_BRANCH_ESCLATION BE WHERE BE.PROCEDURE_ID = "
				+ branchProcedureId + " AND BE.IS_DELETED IS NULL ";

		res = dbUtil.execQuery(query2);

		while (res.next()) {

			StringBuilder sql = new StringBuilder();
			sql.append("INSERT INTO " + ctsSchema + ".CTS_FOLDER_ESCLATION (DKEY , FOLDER_ID , BRANCH_ESCLATION_ID ) ");
			sql.append(" VALUES (" + ctsSchema + ".CTS_FOLDER_ESCLATION_SEQ.NEXTVAL ,");
			sql.append(folderId);
			sql.append(" , ");
			sql.append(res.getLong("DKEY"));
			sql.append(" )");

			stmt.addBatch(sql.toString());
		}

		return folderDueDate;
	}
}
