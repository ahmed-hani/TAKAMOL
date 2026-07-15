package es.cls.ctsc.originals;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import es.cls.core.db.DBUtil;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.fld.Folder;
import es.cls.uri.ESURI;

public class OriginalFoldersHanlder {
	
    private static OriginalFoldersHanlder HANDLER = null;
    
    private OriginalFoldersHanlder() {}
    
    public static OriginalFoldersHanlder getInstance() {
        if (HANDLER == null) {
            synchronized (OriginalFoldersHanlder.class) {
                if (HANDLER == null) {
                	HANDLER = new OriginalFoldersHanlder();
                }
            }
        }
        return HANDLER;
    }
    
    public OriginalFolderRequest createRequest(
    		String folderId, 
    		String transferId, 
    		String userId, 
    		int period, 
    		String departmentId, 
    		boolean isPermanent, 
    		String reason) {
    	
    	OriginalFolderRequest request = new OriginalFolderRequest(
    			folderId, 
    			transferId, 
    			userId, 
    			period, 
    			OriginalFolderRequest.Status.PENDING_APPROVAL, 
    			departmentId,
    			isPermanent,
    			reason);
    	
    	request.save(true);
    	notifyApprovers(request);
    	return request;
    }
    
    private void notifyApprovers(OriginalFolderRequest request) {
		List<String> approversEmails = getApproversEmails(request.getDepartmentId());
		if (approversEmails.isEmpty()) {
			return;
		}
		String from = CurrentCTSPreferences.P_SRV_EMAIL;
		String to = StringUtils.join(approversEmails, ";");
		String cc = CurrentCTSPreferences.P_USEREMAIL;
		String subject = "��� ��� ������";
		String body = getEmailBody(request);
		ArrayList<ESURI> uriArray = new ArrayList();
		CTSMail ctsMail = new CTSMail(from, to, cc, subject, body, uriArray);
		try {
			ctsMail.send();
		} catch (Exception e) {
			System.out.println("Failed to send notification email to approver(s) due to the following error: " + e.getMessage());
		}
	}
    
    private void notifyRequestor(OriginalFolderRequest request) {
    	try {
			UserAPI requestor = new UserAPI(request.getRequestor());
			String to = requestor.getUser().getUserEMail();
			List<String> approversEmails = getApproversEmails(request.getDepartmentId());
			String from = CurrentCTSPreferences.P_SRV_EMAIL;
			approversEmails.remove(from);
			String cc = StringUtils.join(approversEmails, ";");
			String subject = null;
			if (request.getStatus().equals(OriginalFolderRequest.Status.APPROVED)) {
				subject = "�� �������� ��� ��� ��� ��������";
			} else if (request.getStatus().equals(OriginalFolderRequest.Status.REJECTED)) {
				subject = "�� ��� ��� ��� ��������";
			} else if (request.getStatus().equals(OriginalFolderRequest.Status.CLOSED)) {
				subject = "�� ������� ��� ��������";
			}
			String body = getEmailBody(request);
			ArrayList<ESURI> attachments = new ArrayList();
			CTSMail ctsMail = new CTSMail(from, to, cc, subject, body, attachments);
			ctsMail.send();
		} catch (ESException e) {
			System.out.println("Failed to instanciate requestor user due to the following error: " + e.getMessage());
		} catch (Exception e) {
			System.out.println("Failed to send notification email to requestor due to the following error: " + e.getMessage());
		}    	
    }

	private String getEmailBody(OriginalFolderRequest request) {
		StringBuilder body = new StringBuilder(1000);
		String dear = "";
		String note = "";
		if (request.getStatus().equals(OriginalFolderRequest.Status.PENDING_APPROVAL)) {
			RoleAPI dept;
			try {
				dept = new RoleAPI(request.getDepartmentId());
				dear = " ������ ����� ����� " + dept.getRole().getRoleName();
				note = "��� ������� ����� ������ ��� ��� ������ ������ ���� ��������� ��������";
			} catch (ESException e) {
				System.out.println("Failed to get request department/role due to the following error: " + e.getMessage());
			}
		} else {
			UserAPI user;
			try {
				user = new UserAPI(request.getRequestor());
				dear = " ����� �������� " + user.getUser().getUserFirstName();
				if (request.getStatus().equals(OriginalFolderRequest.Status.APPROVED)) {
					note = "��� ������ ���� �� �� �������� ��� ��� ��� ��������";
				} else if (request.getStatus().equals(OriginalFolderRequest.Status.REJECTED)) {
					note = "��� ������ ���� �� �� ��� ��� ��� ��������";
				} else if (request.getStatus().equals(OriginalFolderRequest.Status.CLOSED)) {
					note = "��� ������ ���� �� �� ������� ��� ��������";
				}
			} catch (ESException e) {
				System.out.println("Failed to get requestor name due to the following error: " + e.getMessage());
			}
		}
		
		String referenceNumber = "";
		try {
			referenceNumber = new Folder(request.getFolderId()).getStringAttribute("REFERENCE_NUMBER");
		} catch (Exception e) {
			System.out.println("Failed to get folder due to the following error: " + e.getMessage());
		}
		
		body.append("<html lang='ar' dir='rtl'>" + "<head>" + "<title></title> " + "</head> " + "<body>");
		body.append("<table border= '0' cellspacing= '0' cellpadding= '0' style= 'width: 100%; font-family: Calibri;font-size: 18px' >");	
		body.append("<tr><td></td></tr><tr><td style= 'padding: 10px 10px 10px 10px; text-align: justify;' >" + dear);
		body.append("<br/>������ ����� � ���� ���� � ������<br/>");
		body.append(note);
		body.append("</td></tr><tr><td style= 'padding: 10px 20px 10px 20px; text-align: right;' >");
		body.append("<table border= '0' style= ' width: 100%; font-family:Calibri;font-size: 16px' >");
		body.append(" <tbody style= 'background-color: #efefef; line-height: 30px;' ><tr>");
		body.append("<td style= 'background-color: #efefef;width:100px;padding: 0px 20px' ><b>��� ��������</b></td>");
		body.append("<td style= 'padding: 0px 20px'>" + referenceNumber + "</td></tr><tr>");
		body.append("<td style= 'background-color: #efefef;width:100px;padding: 0px 20px' >");
		body.append("</td></tr></tbody></table></td></tr><tr>");
		body.append("<td style= 'padding: 10px 10px 20px 10px; text-align: justify;' >");
		body.append("<a href= 'http://cts.momra.gov.sa' target= _blank>");
		body.append("������ ������ ��������");
		body.append("</a><br/><br />������ ���� ��������</td></tr></table></body></html>");
		
		return body.toString();
	}

	private List<String> getApproversEmails(String string) {
		List<String> emails = new ArrayList<String>();
		DBUtil db = null;
		ResultSet rs = null;
		try {
			StringBuilder sql = new StringBuilder(200);
			sql.append("SELECT CSUSER.EMAIL EMAIL FROM CSUSER CSUSER\n");
			sql.append("JOIN CSUSERROLES USERROLES ON (CSUSER.DKEY = USERROLES.USERKEY)\n");
			sql.append("JOIN CSROLE CSROLE ON (USERROLES.ROLEKEY = CSROLE.DKEY)\n");
			sql.append("WHERE CSROLE.NAME = '" + string + "' AND USERROLES.IS_MANAGER = 'true'");
			db = new DBUtil("dPortal");
			rs = db.execQuery(sql.toString());
			while (rs.next()) {
				emails.add(rs.getString("EMAIL"));
			}			
		} catch (SQLException e) {
			System.out.println("Failed to get approvers emails due to the following error: " + e.getMessage());
		} catch (Exception e) {
			System.out.println("Failed to get approvers emails due to the following error: " + e.getMessage());
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return emails;
	}

	public void approveRequest(int requestId, String approver, String departmentId, String departmentName, boolean isPermanent, int period, String reason) {
    	OriginalFolderRequest request = OriginalFolderRequest.getOriginalFolderRequestById(requestId);
    	request.loadPendingRequest();
    	request.setApprover(approver);
    	request.setPermanent(isPermanent);
    	request.setPeriod(period);
    	request.setApproveReason(reason);
    	updateFolderForApprovedRequest(request.getFolderId(), departmentId, departmentName);
    	request.approve();
    	notifyRequestor(request);
    }
    
    private void updateFolderForApprovedRequest(String folderId, String departmentId, String departmentName) {
		DBUtil db = null;
		StringBuilder sql = new StringBuilder(100);
		try {
			db = new DBUtil("CTS");
			sql.append("UPDATE CSFOLDER  SET FILLING_PLAN = '" + departmentName + "', ");
			sql.append("FILING_PLAN_ID = (SELECT DKEY FROM CTS_ARCH_STRUCT WHERE DEPARTMENT_KEY = " + departmentId + " AND PARENT_DKEY IS NULL) ");
			sql.append("WHERE DKEY = " + folderId);
			int result = db.executeUpdate(sql.toString());
		} catch(SQLException e) {
			System.out.println("Failed to execute update on database due to the following error: " + e.getMessage());
			System.out.println("Failed statement:\n" + sql.toString());
		} catch (ESException e) {
			System.out.println("Failed to execute update on database due to the following error: " + e.getMessage());
			System.out.println("Failed statement:\n" + sql.toString());
		} catch (Exception e) {
			System.out.println("Failed to execute update on database due to the following error: " + e.getMessage());
			System.out.println("Failed statement:\n" + sql.toString());
		} finally {
			if (db != null) {
				DBUtil.close(db);
			}
		}
		
	}

	public void rejectRequest(int requestId, String reason) {
    	OriginalFolderRequest request = OriginalFolderRequest.getOriginalFolderRequestById(requestId);
    	request.loadPendingRequest();
    	request.setRejectReason(reason);
    	request.reject();
    	notifyRequestor(request);
    }
    
    public void closeRequest(String requestId, String nodeId, String names) {
    	OriginalFolderRequest request = OriginalFolderRequest.getOriginalFolderRequestById(Integer.parseInt(requestId));
    	request.loadPendingRequest();
    	request.close();
    	updateFolderForClosedRequest(request.getFolderId(), nodeId, names);
    	notifyRequestor(request);
    }
    
    private void updateFolderForClosedRequest(String folderId, String nodeId, String names) {
		DBUtil db = null;
		StringBuilder sql = new StringBuilder(100);
		try {
			db = new DBUtil("CTS");
			sql.append("UPDATE CSFOLDER  SET FILLING_PLAN = '" + names + "', ");
			sql.append("FILING_PLAN_ID = " + nodeId);
			sql.append("WHERE DKEY = " + folderId);
			int result = db.executeUpdate(sql.toString());
		} catch(SQLException e) {
			System.out.println("Failed to execute update on database due to the following error: " + e.getMessage());
			System.out.println("Failed statement:\n" + sql.toString());
		} catch (ESException e) {
			System.out.println("Failed to execute update on database due to the following error: " + e.getMessage());
			System.out.println("Failed statement:\n" + sql.toString());
		} catch (Exception e) {
			System.out.println("Failed to execute update on database due to the following error: " + e.getMessage());
			System.out.println("Failed statement:\n" + sql.toString());
		} finally {
			if (db != null) {
				DBUtil.close(db);
			}
		}		
	}

	public OriginalFolderRequest getApprovedRequest(String folderId, String transferId) {
    	OriginalFolderRequest request = new OriginalFolderRequest(folderId, transferId);
    	request.loadPendingRequest();
    	return request;
    }
    
}
