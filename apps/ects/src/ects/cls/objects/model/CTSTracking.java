package ects.cls.objects.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import org.apache.commons.lang.StringUtils;

import org.json.JSONArray;

import ects.srv.util.Utility;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.model.CTSUtilities;

import org.json.JSONArray;

public class CTSTracking
{
    private String Date;
    private String FromUser;
    private String FromUserAr;
    private String Instruction;
    private String ToUser;
    private String ToUserAr;
    private String DelegateFor;
    private String Purpose;
    private String PurposeAr;
    private String Type;
    private String CorresPlace;
	private String subject;
    private String isPrivate;
    private String rejectReason;
    private String closedReason;
    private String closedDate;
    private String transferStatus;
    private String WORKFLOW_ID;
     
    public String getRejectReason() {
		return rejectReason;
	}

	public void setRejectReason(String rejectReason) {
		this.rejectReason = rejectReason;
	}

	public String getClosedReason() {
		return closedReason;
	}

	public void setClosedReason(String closedReason) {
		this.closedReason = closedReason;
	}

	public String getClosedDate() {
		return closedDate;
	}

	public void setClosedDate(String closedDate) {
		this.closedDate = closedDate;
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getIsPrivate() {
		return isPrivate;
	}

	public void setIsPrivate(String isPrivate) {
		this.isPrivate = isPrivate;
	}
    public String getDate() {
        return this.Date;
    }
    
    public void setDate(final String date) {
        this.Date = date;
    }
    
    public String getFromUser() {
        return this.FromUser;
    }
    
    public void setFromUser(final String fromUser) {
        this.FromUser = fromUser;
    }
    
    public String getFromUserAr() {
        return this.FromUserAr;
    }
    
    public void setFromUserAr(final String fromUserAr) {
        this.FromUserAr = fromUserAr;
    }
    
    public String getInstruction() {
        return this.Instruction;
    }
    
    public void setInstruction(final String instruction) {
        this.Instruction = instruction;
    }
    
    public String getToUser() {
        return this.ToUser;
    }
    
    public void setToUser(final String toUser) {
        this.ToUser = toUser;
    }
    
    public String getToUserAr() {
        return this.ToUserAr;
    }
    
    public void setToUserAr(final String toUserAr) {
        this.ToUserAr = toUserAr;
    }
    
    public String getDelegateFor() {
        return this.DelegateFor;
    }
    
    public void setDelegateFor(final String Delegate) {
        this.DelegateFor = Delegate;
    }
    public String getWORKFLOW_ID() {
        return this.WORKFLOW_ID;
    }
    
    public void setWORKFLOW_ID(final String WORKFLOW_id) {
        this.WORKFLOW_ID = WORKFLOW_id;
    }
    
    public String getPurpose() {
        return this.Purpose;
    }
    
    public void setPurpose(final String Purposee) {
        this.Purpose = Purposee;
    }
    
    public String getPurposeAr() {
        return this.PurposeAr;
    }
    
    public void setPurposeAr(final String Purposee) {
        this.PurposeAr = Purposee;
    }
    
    public String getType() {
    	return this.Type;
    }
    
    public void setType(final String Type) {
    	this.Type = Type;
    }
    	
	public String getCorresPlace() {
		return CorresPlace;
	}

	public void setCorresPlace(String corresPlace) {
		CorresPlace = corresPlace;
	}

	public String getTransferStatus() {
		return transferStatus;
	}

	public void setTransferStatus(String transferStatus) {
		this.transferStatus = transferStatus;
	}
	
	public CTSTracking() {
    }
    
    public JSONArray getTracking(final String folderId) throws Exception {
        JSONArray jsonRet = new JSONArray();
        DBUtil dbUtil = null;
		ResultSet rs = null;
		PreparedStatement ps = null;
		org.json.JSONObject jsonTransfer = new org.json.JSONObject();
		try {
			dbUtil = new DBUtil("CTS");
			String sql="";
			if( checkMigration(folderId) ) 
				sql="select * from CTS_TRANSFER_TRACKING where FOLDER_ID = ? ORDER BY TRANSFER_DATE ASC";
			else 
				sql="select * from CTS_TRANSFER_TRACKING where FOLDER_ID = ? ORDER BY DKEY ASC";
				
// 			sql = "select * from CTS_TRANSFER_TRACKING where FOLDER_ID = ? ORDER BY (CASE WHEN IS_MIGRATED IS NOT NULL THEN TRANSFER_DATE ELSE DKEY END) ASC ";
			System.out.println("CTSTracking - getTracking ----- : "+sql+" : "+folderId);
			ps = dbUtil.getConnection().prepareStatement(sql);
			ps.setString(1, folderId);
			rs = ps.executeQuery();
			ResultSetMetaData md = rs.getMetaData();
			int columns = md.getColumnCount();
			while (rs.next()) {
				for (int i = 1; i <= columns; ++i) {
					jsonTransfer.put(md.getColumnName(i), rs.getObject(i)!=null?rs.getObject(i):"");
				}
			//	System.out.print("\n\n\n jsonTransfer"+jsonTransfer.toString());
				jsonRet.put((Object)CTSUtilities.getJsonObjectData(new CTSTracking(jsonTransfer)));
			}
			if(jsonRet.length() == 0) {
				throw new Exception("No transfers for this folder");
			}
		}
		catch(Exception ex) {
			ex.printStackTrace();
		}
		finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
        return jsonRet;
    }
    
    public JSONArray getQuickTracking(final String folderId) throws Exception {
    	JSONArray jsonRet = new JSONArray();
        DBUtil dbUtil = null;
		ResultSet rs = null;
		PreparedStatement ps = null;
		org.json.JSONObject jsonTransfer = new org.json.JSONObject();
		try {
			dbUtil = new DBUtil("CTS");
			String sql="";
			if(checkMigration(folderId))
			 sql = "select * from CTS_TRANSFER_TRACKING where FOLDER_ID = ? AND TRANSFER_STATUS in('Inbox', 'Withdrawn') ORDER BY TRANSFER_DATE ASC";
			else
			 sql = "select * from CTS_TRANSFER_TRACKING where FOLDER_ID = ? AND TRANSFER_STATUS in('Inbox', 'Withdrawn') ORDER BY DKEY ASC";
			//String sql = "select * from CTS_TRANSFER_TRACKING where FOLDER_ID = ? AND TRANSFER_STATUS = 'Inbox' ORDER BY (CASE WHEN IS_MIGRATED IS NOT NULL THEN TRANSFER_DATE ELSE DKEY END) ASC ";
			ps = dbUtil.getConnection().prepareStatement(sql);
			ps.setString(1, folderId);
			rs = ps.executeQuery();
			ResultSetMetaData md = rs.getMetaData();
			int columns = md.getColumnCount();
			while (rs.next()) {
				for (int i = 1; i <= columns; ++i) {
					jsonTransfer.put(md.getColumnName(i), rs.getObject(i));
				}
				jsonRet.put((Object)CTSUtilities.getJsonObjectData(new CTSTracking(jsonTransfer)));
			}
			if(jsonRet.length() == 0) {
				throw new Exception("No transfers for this folder");
			}
		}
		catch(Exception ex) {
			ex.printStackTrace();
		}
		finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
        return jsonRet;
    }
    
    public CTSTracking(final Transfer transfer) throws Exception {
        String roleDescEn = "";
        String roleDescAr = "";
        String toUserAr = "";
        String toUserEn = "";
        final String fromUser = transfer.getStringAttribute("TRANSFER_FROM", "");
        final String toUser = transfer.getStringAttribute("TRANSFER_TO", "");
        final String type = transfer.getStringAttribute("TRANSFER_TYPE", "");
        final UserAPI userFrom = new UserAPI(fromUser);
        String isExternal = transfer.getStringAttribute("ISEXTERNAL", "");
       
        String delegateId = "";
        UserAPI uAPI = null;
        String delegateName = "";
        RoleAPI.candidateRole role = null;
        if (toUser.equalsIgnoreCase("") || toUser == null) {
            final String toDep = transfer.getStringAttribute("TRANSFER_TO_DEPT", "");
            try {
            	if(isExternal.equals("1")) {
            		String[] depInfo =  SqlTool.selectOneRecordToStringArray("CTS", "SELECT ORG_NAME, ORG_NAME_AR From CTS_EXT_ORGANIZATION WHERE DKEY = " + toDep, 2);
            		toUserEn = depInfo[0];
	                toUserAr = depInfo[1];
            	}
            	else {
	                role = new RoleAPI(toDep).getRole();
	                roleDescAr = role.getSuppField("DESCRIPTION_AR");
	                roleDescEn = role.getSuppField("DESCRIPTION");
	                toUserEn = ((roleDescEn.isEmpty() || roleDescEn == null) ? role.getRoleName() : roleDescEn);
	                toUserAr = ((roleDescAr.isEmpty() || roleDescAr == null) ? role.getRoleName() : roleDescAr);
            	}
            }
            catch (Exception e) {
                toUserEn = toDep;
                toUserAr = roleDescAr;
            }
        }
        else {
            try {
                final UserAPI.candidateUser userTo = new UserAPI(toUser).getUser();
                final RoleAPI.candidateRole toRole = new RoleAPI(transfer.getStringAttribute("TRANSFER_TO_DEPT", "")).getRole();
                toUserEn = CTSUtilities.getUserFullName("EN", userTo) + " - " + toRole.getRoleDescr();
                toUserAr = CTSUtilities.getUserFullName("AR", userTo) + " - " + toRole.getRoleDescr();
            }
            catch (Exception e2) {
                toUserEn = toUser;
                toUserAr = toUser;
            }
        }
        
        String time = transfer.getTransferTime();
        String transferHijriDate = transfer.getStringAttribute("TRANSFER_HIJRI_DATE", "");
        String[] hijriDateSplit = transferHijriDate.split("-");
        transferHijriDate = hijriDateSplit[2] + "-" + hijriDateSplit[1] + "-" + hijriDateSplit[0];
        
        this.Date = time + " | " + transferHijriDate;
        this.FromUser = CTSUtilities.getUserFullName("EN", userFrom.getUser());
        this.FromUserAr = CTSUtilities.getUserFullName("AR", userFrom.getUser());
        this.Instruction = transfer.getStringAttribute("TRANSFER_SUBJECT", "");
        this.ToUser = toUserEn;
        this.ToUserAr = toUserAr;
        this.Type = type;
        delegateId = transfer.getStringAttribute("DELEGATE_FOR", "");
        if (!delegateId.equalsIgnoreCase("")) {
            uAPI = new UserAPI(Long.parseLong(delegateId));
            delegateName = uAPI.getUser().getUserFirstName();
            this.DelegateFor = delegateName;
        }
        if (!transfer.getStringAttribute("TRANSFER_PURPOSE", "").equalsIgnoreCase("")) {
        	String purposeDesc = SqlTool.selectOneString("CTS", "select purpose_name_ar from cts_transfer_purpose where dkey = " + transfer.getStringAttribute("TRANSFER_PURPOSE", ""));
            this.Purpose = purposeDesc;
            this.PurposeAr = purposeDesc;
        }
    }
    
    public CTSTracking(org.json.JSONObject jsonTransfer) throws Exception {
    	String usercode = CurrentESSession.getUserCode();
    	String currentDept= CurrentESSession.getAttributeString("ctsDepartmentID", "");
    	String structReceive=CurrentESSession.getAttributeString("cts_user_is_receiver", "false");
    	String toDeptId=jsonTransfer.getString("TRANSFER_TO_DEPT");
    	String fromDeptId=jsonTransfer.getString("TRANSFER_FROM_DEPT");
        String roleDescAr = "";
        String toUserAr = "";
        String toUserEn = "";
		String subject = jsonTransfer.has("TRANSFER_SUBJECT") ? jsonTransfer.getString("TRANSFER_SUBJECT") : "";
        String isPrivate =jsonTransfer.has("ISPRIVATE") ? jsonTransfer.getString("ISPRIVATE") : "";
        String rejectReason =jsonTransfer.has("REJECTION_REASON") ? jsonTransfer.getString("REJECTION_REASON") : "";
        String toUser = jsonTransfer.has("TRANSFER_TO") ? jsonTransfer.getString("TRANSFER_TO") : "";
        String fromUser = jsonTransfer.has("TRANSFER_FROM") ? jsonTransfer.getString("TRANSFER_FROM") : "";
        String type = jsonTransfer.getString("TRANSFER_TYPE");
        String isExternal = jsonTransfer.getString("ISEXTERNAL");
        String fromRole = jsonTransfer.has("TRANSFER_FROM_ROLE_NAME_EN") ? jsonTransfer.getString("TRANSFER_FROM_ROLE_NAME_EN") : "";
        String closedReason = jsonTransfer.has("CLOSE_REASON") ? jsonTransfer.getString("CLOSE_REASON") : "";
        String closedDate = jsonTransfer.has("CLOSED_DATE") ? jsonTransfer.getString("CLOSED_DATE") : "";
        String WORKFLOW_ID = jsonTransfer.has("WORKFLOW_ID") ? jsonTransfer.getString("WORKFLOW_ID") : "";
        String transferStatus = jsonTransfer.getString("TRANSFER_STATUS");
        String delegateId = "";
        if (toUser.isEmpty()) {
            String toDep = jsonTransfer.getString("TRANSFER_TO_DEPT");
            try {
            	if(isExternal.equals("1")) {
            		toUserEn = jsonTransfer.getString("ORG_NAME");
	                toUserAr = jsonTransfer.getString("ORG_NAME_AR");
            	}
            	else {
            		toUserAr = jsonTransfer.getString("TRANSFER_TO_ROLE_NAME_AR");
            		toUserEn = jsonTransfer.getString("TRANSFER_TO_ROLE_NAME_EN");       		
            	}
            }
            catch (Exception e) {
            	e.printStackTrace();
                toUserEn = toDep;
                toUserAr = roleDescAr;
            }
        }
        else {
            try {
                toUserEn = jsonTransfer.getString("TO_USER_FULLNAME_EN") + " - " + jsonTransfer.getString("TRANSFER_TO_ROLE_NAME_EN");
                toUserAr = jsonTransfer.getString("TO_USER_FULLNAME_AR") + " - " + jsonTransfer.getString("TRANSFER_TO_ROLE_NAME_AR");
            }
            catch (Exception e2) {
            	e2.printStackTrace();
                toUserEn = toUser;
                toUserAr = toUser;
            }
        }
        
        String time = jsonTransfer.getString("TRANSFER_TIME");
        String transferHijriDate = jsonTransfer.getString("TRANSFER_HIJRI_DATE");
        String[] hijriDateSplit = transferHijriDate.split("-");
        transferHijriDate = hijriDateSplit[2] + "-" + hijriDateSplit[1] + "-" + hijriDateSplit[0];
                
        this.Date = time + " | " + transferHijriDate;
        this.FromUser = jsonTransfer.getString("FROM_USER_FULLNAME_EN") + " - " + fromRole;
        this.FromUserAr = jsonTransfer.getString("FROM_USER_FULLNAME_AR") + " - " + jsonTransfer.getString("TRANSFER_FROM_ROLE_NAME_AR");
        this.Instruction = jsonTransfer.has("TRANSFER_SUBJECT") ? jsonTransfer.getString("TRANSFER_SUBJECT") : "";
        this.ToUser = toUserEn;
        this.ToUserAr = toUserAr;
        this.Type = type;
        this.CorresPlace = Utility.getCorrespondencePlace(jsonTransfer);
		this.isPrivate=isPrivate;
		this.rejectReason=rejectReason;
		this.closedDate = closedDate;
		this.closedReason = closedReason;
		this.transferStatus = transferStatus;
		this.WORKFLOW_ID =WORKFLOW_ID;
		if (isPrivate.isEmpty() || "0".equals(isPrivate) ||usercode.equals(toUser) || (usercode.equals(fromUser) && currentDept.equalsIgnoreCase(fromDeptId) ) || (currentDept.equalsIgnoreCase(toDeptId) && structReceive.equalsIgnoreCase("true"))) 
		{
        	this.subject=subject;
        }else {
        	this.subject="--";
        }
        delegateId = jsonTransfer.has("DELEGATE_FOR") ? jsonTransfer.getString("DELEGATE_FOR") : "";
        if (!delegateId.isEmpty()) {
            this.DelegateFor = jsonTransfer.getString("DELEGATE_FOR_FIRSTNAME_AR");
        }
        if (jsonTransfer.getString("TRANSFER_PURPOSE") != null && !jsonTransfer.getString("TRANSFER_PURPOSE").isEmpty()) {
            this.Purpose = jsonTransfer.getString("PURPOSE_NAME_EN");
            this.PurposeAr = jsonTransfer.getString("PURPOSE_NAME_AR");
        }
    }
    
	public boolean checkMigration(final String folderId) throws Exception {
		boolean bolIsMigration = false;
		if (folderId != null && StringUtils.isNotEmpty(folderId) && StringUtils.isNotBlank(folderId)) {
			String strIsMIGRATION = "";
			DBUtil dbUtil = null;
			ResultSet rs = null;
			PreparedStatement ps = null;
			try {
				dbUtil = new DBUtil("CTS");
				String sql = "SELECT IS_MIGRATION FROM CSFOLDER WHERE DKEY = ? ";
				ps = dbUtil.getConnection().prepareStatement(sql);
				ps.setString(1, folderId);
				rs = ps.executeQuery();
				while (rs.next()) {
					strIsMIGRATION = rs.getString("IS_MIGRATION");
				}
				
				if (strIsMIGRATION != null && StringUtils.isNotEmpty(strIsMIGRATION)
						&& StringUtils.isNotBlank(strIsMIGRATION))
					bolIsMigration = true;

				System.out.println("CTSTracking - checkMigration - "+folderId+" - "+strIsMIGRATION);
				
			} catch (Exception ex) {
				ex.printStackTrace();
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(dbUtil);
			} 
		} 
		return bolIsMigration;
	}
}
