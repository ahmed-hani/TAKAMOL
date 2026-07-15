package es.cls.ctsc.scheduler;

import java.net.URL;
import java.sql.ResultSet;

import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.schedule.ITask;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.services.CTSCService;
import es.srv.sms.IService;
import es.srv.sms.ServiceLocator;

public class NotAcceptCorrScheduler implements ITask{
	
	
	@Override
	public void callFromScheduler(String[] arg0) {
		try {
			
			this.sendEmailAndSms();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void sendEmailAndSms() throws Exception {
		DBUtil db = null;
		ResultSet rs = null;
		JSONObject correspondenceMailData = null;

		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		String dPortalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		StringBuffer sb = new StringBuffer();
		
		sb.append("SELECT DISTINCT f.label LABEL,r.name NAME,r.description transfer_to_dept,u.usercode USERCODE,u.firstname FIRSTNAME, ");
		sb.append("u.lastname LASTNAME,u.email email,u.mobile MOBILE,f.reference_number REFERENCE_NUMBER,f.type TYPE,t.transfer_hijri_date TRANSFER_HIJRI_DATE, ");
		sb.append("fromDept.description_ar transfer_from_dept ");
		sb.append("FROM "+ctsSchema+".csfolder f ");
		sb.append("INNER JOIN "+ctsSchema+".cts_transfer t ON ( f.dkey = t.folder_id ) ");
		sb.append("INNER JOIN "+dPortalSchema+".csrole r ON ( t.transfer_to_dept = r.name ) ");
		sb.append("INNER JOIN "+dPortalSchema+".csuserroles ur ON ( r.dkey = ur.rolekey ) ");
		sb.append("INNER JOIN "+dPortalSchema+".csuser u ON ( ur.userkey = u.dkey ");
		sb.append("AND u.srv_email = 'true' ");
		sb.append("AND u.email IS NOT NULL ) ");
		sb.append("INNER JOIN "+dPortalSchema+".csrole fromDept ON ( t.transfer_from_dept = fromDept.name ) ");
		sb.append("WHERE ");
		sb.append("t.transfer_date >= TO_DATE(SYSDATE, 'dd-mm-yy') ");
		sb.append("AND t.accepted IS NOT NULL ");
		sb.append("AND ( f.type IN ( ");
		sb.append("'Incoming','Internal') ) ");
		sb.append("AND ( ur.is_manager IS NOT NULL ");
		sb.append("AND ur.is_manager = 'true' ");
		sb.append("AND ur.active = 'true' ) ");
		
		try {

			db = new DBUtil();
			rs = db.execQuery(sb.toString());

			ServiceLocator locator = new ServiceLocator();
			IService service = locator.getBasicHttpBinding_IService(new URL("http://10.108.102.40:2020/SMSNEW/Service.svc?wsdl"));

			String deptId = "";
			String transferToDept = "";
			String userId = "";
			String userFirstName = "";
			String userLastName = "";
			String mobileNo = "";
			String referenceNo = "";
			String type = "";
			String transferHijriDate = "";
			String transferFromDept = "";
			String email = "";
			
			while (rs.next()) {
				mobileNo = rs.getString("MOBILE");
				email = rs.getString("email");
				
				correspondenceMailData = new JSONObject();
				correspondenceMailData.put("deptId", rs.getString("NAME"));
				correspondenceMailData.put("transferToDept", rs.getString("transfer_to_dept"));
				correspondenceMailData.put("userId", rs.getString("USERCODE"));
				correspondenceMailData.put("userFirstName", rs.getString("FIRSTNAME"));
				correspondenceMailData.put("userLastName", rs.getString("LASTNAME"));
				correspondenceMailData.put("email", rs.getString("EMAIL"));
				correspondenceMailData.put("referenceNo", rs.getString("REFERENCE_NUMBER"));
				correspondenceMailData.put("type", rs.getString("TYPE"));
				correspondenceMailData.put("transferHijriDate", rs.getString("TRANSFER_HIJRI_DATE"));
				correspondenceMailData.put("transferFromDept", rs.getString("transfer_from_dept"));
				correspondenceMailData.put("label", rs.getString("LABEL"));
				
				// send Email
				if (email != null) {
					CTSMail.sendMailToManagerNotAcceptCorr(correspondenceMailData);
				}

				// send SMS
				if (mobileNo != null) {
					String smsText = clsStaticData.transKeyWord("SMSText", "AR");
					
					smsText = smsText.replaceAll("<reference_number>", (String) correspondenceMailData.get("referenceNo"));
					smsText = smsText.replaceAll("<transfer_from_dept>", (String) correspondenceMailData.get("transferFromDept"));
					smsText = smsText.replaceAll("<transfer_to_dept>", (String) correspondenceMailData.get("transferToDept"));
					smsText = smsText.replaceAll("<transfer_date>", (String) correspondenceMailData.get("transferHijriDate"));
					
					service.sendSMS(mobileNo, smsText, 38, "user");
				}
			}
			
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
	}
	
	
	@Override
	public void cancel() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String getIdentity() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getName() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getResult() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setArguments(String[] arg0) {
		// TODO Auto-generated method stub
		
	}
}
