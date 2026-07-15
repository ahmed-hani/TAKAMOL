package es.cls.ctsc.originals;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.chrono.HijrahChronology;
import java.time.chrono.HijrahDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import es.cls.core.db.DBUtil;


public class OriginalFolderRequest {
	
	public enum Status {
		PENDING_APPROVAL,
		APPROVED,
		CLOSED,
		REJECTED;
	};
	
	private int requestId;
	private String folderId;
	private String transferId;
	private String requester;
	private String approver;
	private Date requestedDate;
	private Date approvedDate;
	private HijrahDate requestedDateHijri;
	private HijrahDate approvedDateHijri;
	private Date closureDate;
	private HijrahDate closureDateHijri;
	private Status status;
	private int period;
	private int isPermanent;
	private String departmentId;
	private String requestReason;
	private String approveReason;
	private String rejectReason;
	
	public OriginalFolderRequest(
			String folderId, 
			String transferId, 
			String requestor, 
			int period, 
			Status status, 
			String departmentId2, 
			boolean isPermanent, 
			String requestReason) {
		
		this(folderId, transferId);
		this.requester = requestor;
		this.period = period;
		this.status = status;
		this.departmentId = departmentId2;
		this.setPermanent(isPermanent);
		this.setRequestReason(requestReason);
		requestedDate = new Date();
		requestedDateHijri = HijrahDate.now();
	}

	public OriginalFolderRequest(String folderId, String transferId) {
		this.folderId = folderId;
		this.transferId = transferId;
	}
	
	public OriginalFolderRequest(ResultSet rs) {
		try {
			this.requestId = rs.getInt("DKEY");
			this.folderId = rs.getString("FOLDER_ID");
			this.transferId = rs.getString("TRANSFER_ID");
			this.approvedDate = rs.getDate("APPROVED_DATE");
			this.approvedDateHijri = getHijriDate(rs.getString("APPROVED_DATE_HIJRI"));
			this.approver = rs.getString("APPROVED_USER_CODE");
			this.closureDate = rs.getDate("CLOSURE_DATE");
			this.closureDateHijri = getHijriDate(rs.getString("CLOSURE_DATE_HIJRI"));
			this.period = rs.getInt("PERIOD");
			this.setPermanent((rs.getInt("IS_PERMANENT") == 1 ? true : false));
			this.requestedDate = rs.getDate("CREATED_DATE");
			this.requestedDateHijri = getHijriDate(rs.getString("CREATED_DATE_HIJRI"));
			this.setRequestReason((rs.getString("REQUEST_REASON")));
			this.requester = rs.getString("REQUESTED_USER_CODE");
			this.status = Status.valueOf(rs.getString("STATUS"));
			this.departmentId = rs.getString("DEPARTMENT_ID");
		} catch (SQLException e) {
			System.out.println("Failed to create Original Folder Request from passed result set due to the following error: " + e.getMessage());
		}
	}
	
	private HijrahDate getHijriDate(String stringDate) {
		if (stringDate == null || stringDate.isEmpty()) {
			return null;
		}
		int year = Integer.parseInt(stringDate.substring(0, 4));
		int month = Integer.parseInt(stringDate.substring(4, 6));
		int day = Integer.parseInt(stringDate.substring(6));
		return HijrahChronology.INSTANCE.date(year, month, day);
	}
	
	private String getHijriDateString(HijrahDate date) {
		return date.toString().replaceAll("[^\\d]", "");
	}
	
	public static OriginalFolderRequest getOriginalFolderRequestById(int requestId) {
		DBUtil db = null;
		String sql = null;
		ResultSet rs = null;
		OriginalFolderRequest request = null;
		try {
			db = new DBUtil("CTS");
			sql = "SELECT * FROM CTS_ORIGINAL_FOLDER_REQUEST WHERE DKEY = " + requestId;
			rs = db.execQuery(sql);
			if (rs.next()) {
				request = new OriginalFolderRequest(rs);
			}
		} catch (SQLException e) {
			System.out.println("Failed to get Original Folder Request with id " + requestId + " due to the following error: " + e.getMessage());
		} catch (Exception e) {
			System.out.println("Failed to execute the statement:\n " + sql + " due to the following error: " + e.getMessage() );
		} finally {
			if (rs != null) {
				DBUtil.closeRS(rs);
			}
			if (db != null) {
				DBUtil.close(db);
			}
		}
		return request;
	}
	
	public static List<OriginalFolderRequest> getRequests(String folderId) {
		return getRequests(folderId, null);
	}	
	
	private static List<OriginalFolderRequest> getRequests(String folderId, String transferId) {
		return getRequests(folderId, transferId, null);
	}

	public static List<OriginalFolderRequest> getRequests(String folderId, String transferId, Status status) {
		List<OriginalFolderRequest> requests = new ArrayList<OriginalFolderRequest>();
		DBUtil db = null;
		StringBuilder sql = new StringBuilder(100);
		sql.append("SELECT * FROM CTS_ORIGINAL_FOLDER_REQUEST WHERE FOLDER_ID = " + folderId);
		ResultSet rs = null;
		if (transferId != null) {
			sql.append(" AND TRANSFER_ID = " + transferId);
		}
		
		if (status != null) {
			sql.append(" AND STATUS = '" + status.name() + "'");
		}
		
		try {
			db = new DBUtil("CTS");
			rs = db.execQuery(sql.toString());
			while (rs.next()) {
				OriginalFolderRequest r = new OriginalFolderRequest(rs);
				requests.add(r);
			}
		} catch (SQLException e) {
			System.out.println("Failed to load Original Folder Request for Folder " + folderId + " due to the following error: " + e.getMessage());
		} catch (Exception e) {
			System.out.println("Failed to execute the statement:\n" + sql.toString() + "; due to the following error: " + e.getMessage() );
		} finally {
			if (rs != null) {
				DBUtil.closeRS(rs);
			}
			if (db != null) {
				DBUtil.close(db);
			}
		}		
		return requests;
	}
	
	public String getApproveReason() {
		return approveReason;
	}

	public void setApproveReason(String approveReason) {
		this.approveReason = approveReason;
	}

	public String getRejectReason() {
		return rejectReason;
	}

	public void setRejectReason(String rejectReason) {
		this.rejectReason = rejectReason;
	}
	
	public int getRequestId() {
		return requestId;
	}
	public String getFolderId() {
		return folderId;
	}

	public String getTransferId() {
		return transferId;
	}

	public String getRequestor() {
		return requester;
	}
	
	public void setRequester(String requester) {
		this.requester = requester;
	}

	public String getApprover() {
		return approver;
	}

	public void setApprover(String approver) {
		this.approver = approver;
	}

	public Date getRequestedDate() {
		return requestedDate;
	}

	public Date getApprovedDate() {
		return approvedDate;
	}

	public HijrahDate getRequestedDateHijri() {
		return requestedDateHijri;
	}

	public HijrahDate getApprovedDateHijri() {
		return approvedDateHijri;
	}

	public Date getClosureDate() {
		return closureDate;
	}

	public Status getStatus() {
		return status;
	}

	public int getPeriod() {
		return period;
	}

	public void setPeriod(int period) {
		this.period = period;
	}

	public String getDepartmentId() {
		return departmentId;
	}
	
	public void setDepartmentId(String departmentId) {
		this.departmentId = departmentId;
	}

	public boolean isPermanent() {
		return isPermanent == 1;
	}

	public void setPermanent(boolean isPermanent) {
		this.isPermanent = (isPermanent ? 1 : 0);
	}

	public String getRequestReason() {
		return requestReason;
	}

	public void setRequestReason(String requestReason) {
		this.requestReason = requestReason;
	}
	
	public void save(boolean isNew) {
		DBUtil db = null;
		try {
			db = new DBUtil("CTS");
			if (isNew) {
				db.execInsert(getInsertStatement());
			} else {
				db.executeUpdate(getUpdateStatement());
			}
			db.commit();		
		} catch (SQLException e) {
			System.out.println("Failed to save Original Folder Request for Folder " + folderId + " due to the following error: " + e.getMessage());
		} catch (Exception e) {
			System.out.println("Failed to execute the statement:\n " + getInsertStatement() + " due to the following error: " + e.getMessage() );
		} finally {
			if (db != null) {
				DBUtil.close(db);
			}
		}
	}
	
	public void loadPendingRequest() {
		loadRequest(Status.PENDING_APPROVAL);
	}
	
	public void loadRequest(Status status) {
		DBUtil db = null;
		ResultSet rs = null;
		try {
			db = new DBUtil("CTS");
			rs = db.execQuery("SELECT * FROM CTS_ORIGINAL_FOLDER_REQUEST WHERE FOLDER_ID = " + this.folderId + " AND TRANSFER_ID = " + this.transferId + " AND STATUS = '" + status.name() + "'");
			if (rs.next()) {
				this.requestId = rs.getInt("DKEY");
				this.approvedDate = rs.getDate("APPROVED_DATE");
				this.approvedDateHijri = getHijriDate(rs.getString("APPROVED_DATE_HIJRI"));
				this.approver = rs.getString("APPROVED_USER_CODE");
				this.closureDate = rs.getDate("CLOSURE_DATE");
				this.closureDateHijri = getHijriDate(rs.getString("CLOSURE_DATE_HIJRI"));
				this.period = rs.getInt("PERIOD");
				this.requestedDate = rs.getDate("CREATED_DATE");
				this.requestedDateHijri = getHijriDate(rs.getString("REQUESTED_DATE_HIJRI"));
				this.requester = rs.getString("REQUESTED_USER_CODE");
				this.status = Status.valueOf(rs.getString("STATUS"));
				this.setRequestReason((rs.getString("REQUEST_REASON")));
				this.setPermanent((rs.getInt("IS_PERMANENT") == 1 ? true : false));
			}
		} catch (SQLException e) {
			System.out.println("Failed to load Original Folder Request for Folder " + folderId + " due to the following error: " + e.getMessage());
		} catch (Exception e) {
			System.out.println("Failed to execute the statement:\n " + getInsertStatement() + " due to the following error: " + e.getMessage() );
		} finally {
			if (rs != null) {
				DBUtil.closeRS(rs);
			}
			if (db != null) {
				DBUtil.close(db);
			}
		}
	}
	
	public void approve() {
		this.status = Status.APPROVED;
		this.approvedDate = new Date(Calendar.getInstance().getTimeInMillis());
		this.approvedDateHijri = HijrahDate.now();
		save(false);
		moveToDepartment();
	}
	
	public void reject() {
		this.status = Status.REJECTED;
		this.closureDate = new Date(Calendar.getInstance().getTimeInMillis());
		this.closureDateHijri = HijrahDate.now();
		save(false);
	}
	
	public void close() {
		this.status = Status.CLOSED;
		this.closureDate = new Date(Calendar.getInstance().getTimeInMillis());
		this.closureDateHijri = HijrahDate.now();
		save(false);
	}
	
	private String getUpdateStatement() {
		StringBuilder sql = new StringBuilder(200);
		sql.append("UPDATE CTS_ORIGINAL_FOLDER_REQUEST\n");
		sql.append("SET STATUS = '" + status.name() + "'");
		
		if (approver != null) {
			sql.append(",\nAPPROVED_USER_CODE = '" + approver + "'");
		}
		
		if (approvedDate != null) {
			DateFormat df = new SimpleDateFormat("yyyy/MM/dd hh:mm:ss");
			String date = df.format(approvedDate);
			sql.append(",\nAPPROVED_DATE = TO_DATE('" + date + "','yyyy/mm/dd hh:mi:ss')");
		}
		
		if (approvedDateHijri != null) {
			String hijriDate = getHijriDateString(approvedDateHijri);
			sql.append(",\nAPPROVED_DATE_HIJRI = '" + hijriDate + "'");
		}
		
		if (closureDate != null) {
			DateFormat df = new SimpleDateFormat("yyyy/MM/dd hh:mm:ss");
			String date = df.format(closureDate);
			sql.append(",\nCLOSURE_DATE = TO_DATE('" + date + "','yyyy/mm/dd hh:mi:ss')");
		}
		
		if (closureDateHijri != null) {
			String hijriDate = getHijriDateString(closureDateHijri);
			sql.append(",\nCLOSURE_DATE_HIJRI = '" + hijriDate + "'");
		}
		
		if (this.isPermanent()) {
			this.period = 0;
			sql.append(",\nPERIOD = 0,\nIS_PERMANENT = 1");
		} else {
			sql.append(",\nPERIOD = " + this.period + ",\nIS_PERMANENT = 0");
		}
		
		if (this.requestReason != null) {
			sql.append(",\nREQUEST_REASON = '" + this.requestReason + "'");
		}
		
		if (this.approveReason != null) {
			sql.append(",\nAPPROVE_REASON = '" + this.approveReason + "'");
		}
		
		if (this.rejectReason != null) {
			sql.append(",\nREJECT_REASON = '" + this.rejectReason + "'");
		}
		
		sql.append("\nWHERE DKEY = " + requestId);
		return sql.toString();
	}
	
	private String getInsertStatement() {
		StringBuilder sql = new StringBuilder(200);
		sql.append("INSERT INTO CTS_ORIGINAL_FOLDER_REQUEST "
				+ "(DKEY, FOLDER_ID, TRANSFER_ID, CREATED_DATE, CREATED_DATE_HIJRI, "
				+ "REQUESTED_USER_CODE, STATUS, PERIOD, DEPARTMENT_ID, IS_PERMANENT, REQUEST_REASON) VALUES (");
		DateFormat df = new SimpleDateFormat("yyyy/MM/dd hh:mm:ss");
		String date = df.format(this.requestedDate);
		sql.append("CTS_ORIGINAL_FOLDER_SEQ.NEXTVAL, " 
				+ this.folderId + ", " 
				+ this.transferId + ", TO_DATE('" + date + "','yyyy/mm/dd hh:mi:ss'), '" 
				+ getHijriDateString(this.requestedDateHijri) + "', '"
				+ this.requester + "', '" 
				+ this.status.name() + "'," 
				+ this.period + ", '" 
				+ this.departmentId + "'," 
				+ this.isPermanent + ",'" 
				+ this.requestReason + "')");
		return sql.toString();
	}
	
	public boolean equals(OriginalFolderRequest request) {
		return (this.getRequestId() == request.getRequestId());
	}

	public void moveToDepartment() {
		
		DBUtil dportalDB = null;
		DBUtil ctsDB = null;
		ResultSet rs = null;
		String departmentName = null;
		try {
			dportalDB = new DBUtil("dPortal");
			rs = dportalDB.execQuery("SELECT NAME, DESCRIPTION FROM CSROLE WHERE DKEY = " + this.departmentId);
			if (rs.next()) {
				String name = rs.getString("NAME");
				if (name == null) {
					return;
				}
				
				String description = rs.getString("DESCRIPTION");
				if (description != null) {
					departmentName = name + " " + description;
				} else {
					departmentName = name;
				}
			}
		} catch (SQLException e) {
			System.out.println("Failed to run script [SELECT NAME, DESCRIPTION FROM CSROLE WHERE DKEY = " + this.departmentId  + "] on database due to the following error: " + e.getMessage());
		} catch (Exception e) {
			System.out.println("Failed to run script [SELECT NAME, DESCRIPTION FROM CSROLE WHERE DKEY = " + this.departmentId  + "] on database due to the following error: " + e.getMessage());
		} finally {
			if (rs != null) {
				DBUtil.closeRS(rs);
			}
			if (dportalDB != null) {
				DBUtil.close(dportalDB);
			}
		}
		
		StringBuilder sql = new StringBuilder(100);
		try {
			ctsDB = new DBUtil("CTS");
			sql.append("UPDATE CSFOLDER SET FILLING_PLAN = ");
			if (departmentName != null) {
				sql.append("'" + departmentName + "'");
			} else {
				sql.append("null");
			}
			sql.append(", FILING_PLAN_ID = (SELECT DKEY FROM CTS_ARCH_STRUCT WHERE PARENT_KEY IS NULL AND DEPARTMENT_KEY = '" + this.departmentId + "')");
			sql.append(" WHERE DKEY = " + this.folderId);
			ctsDB.executeUpdate(sql.toString());
		} catch (SQLException e) {
			System.out.println("Failed to run script below on database due to the following error: " + e.getMessage() + "\n" + sql.toString());
		} catch (Exception e) {
			System.out.println("Failed to run script below on database due to the following error: " + e.getMessage() + "\n" + sql.toString());
		} finally {
			if (ctsDB != null) {
				DBUtil.close(ctsDB);
			}
		}
	}
	
}
