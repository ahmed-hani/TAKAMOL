package es.cls.ctsc.scheduler;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.schedule.ITask;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.services.CTSCService;
import es.srv.sms.IService;
import es.srv.sms.ServiceLocator;

public class EsclationScheduler implements ITask {

	@Override
	public void callFromScheduler(String[] arg0) {

		try {
			sendEscaltionEmailAndSms();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void sendEscaltionEmailAndSms() throws Exception {

		DBUtil db = null;
		org.json.JSONObject jEsclationInfo = null;
		ResultSet res = null;

		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		String DportalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

		String sql = " SELECT * FROM ( SELECT F.LABEL , F.REFERENCE_NUMBER  REFERENCE_NUMBER , F.FOLDER_DUEDATE FOLDER_DUEDATE, BA.ACTION_NAME  ACTION_NAME , "
				+ " TRUNC(SYSDATE - (TO_DATE(F.FOLDER_DUEDATE , 'dd/MM/yyyy') + NVL(F.PERIOD , BP.PERIOD))) DAYS, R.DESCRIPTION ||' - ' || R.NAME  ROLE_NAME, CASE BA.ACTION_NAME  "
				+ " WHEN 'AFTER' THEN TO_DATE(F.FOLDER_DUEDATE , 'dd/MM/yyyy') + BP.PERIOD WHEN 'BEFORE' THEN TO_DATE(F.FOLDER_DUEDATE , 'dd/MM/yyyy') - BP.PERIOD WHEN 'BEFORE_60%' THEN TO_DATE(F.FOLDER_DUEDATE , 'dd/MM/yyyy') - (NVL(F.PERIOD ,BP.PERIOD) - NVL(F.PERIOD ,BP.PERIOD)/100*60)"
				+ " WHEN 'BEFORE_70%' THEN TO_DATE(F.FOLDER_DUEDATE , 'dd/MM/yyyy') - (NVL(F.PERIOD ,BP.PERIOD) - NVL(F.PERIOD ,BP.PERIOD)/100*70) WHEN 'BEFORE_80%' THEN TO_DATE(F.FOLDER_DUEDATE , 'dd/MM/yyyy') - (NVL(F.PERIOD ,BP.PERIOD) - NVL(F.PERIOD ,BP.PERIOD)/100*80) "
				+ " WHEN 'BEFORE_90%' THEN TO_DATE(F.FOLDER_DUEDATE , 'dd/MM/yyyy') - (NVL(F.PERIOD ,BP.PERIOD) - NVL(F.PERIOD ,BP.PERIOD)/100*90) ELSE TO_DATE(F.FOLDER_DUEDATE , 'dd/MM/yyyy') END AS FIRE_DATE , "
				+ " CASE BE.EMAIL_EMPLOYEE WHEN 'true' THEN EMP.EMAIL END AS EMPLYEE_EMAIL , CASE BE.SMS_EMPLOYEE   WHEN 'true' THEN EMP.MOBILE END AS EMPLOYEE_MOBILE , CASE BE.EMAIL_MANAGER WHEN 'true' THEN CS.EMAIL  END AS MANAGER_EMAIL , "
				+ " CASE BE.SMS_MANAGER WHEN 'true' THEN CS.MOBILE END AS MANAGER_MOBIL , CASE BE.EAMIL_MANAGER_MANAGER WHEN 'true' THEN U.EMAIL  END AS MANAGER_MANAGER_EMAIL , CASE BE.SMS_MANAGER_MANAGER WHEN 'true' THEN U.MOBILE END AS MANAGER_MANAGER_MOBIL ,  "
				+ " CASE BE.EAMIL_AGENT WHEN 'true' THEN U2.EMAIL  END AS AGENT_EMAIL , CASE BE.SMS_AGENT WHEN 'true' THEN U2.MOBILE END AS AGENT_MOBIL , "
				+ " EMP.FIRSTNAME ||' '|| EMP.LASTNAME EMPLOYEE_NAME ,CS.FIRSTNAME ||' '|| CS.LASTNAME MANAGER_NAME , U.FIRSTNAME ||' '|| U.LASTNAME MANAGER_MANAGER_NAME  , U2.FIRSTNAME ||' '|| U2.LASTNAME AGENT_NAME "
				+ " FROM " + ctsSchema + ".CTS_TRANSFER TR INNER JOIN " + ctsSchema + ".CSFOLDER F ON (TR.FOLDER_ID = F.DKEY) INNER JOIN " + ctsSchema + ".CTS_FOLDER_ESCLATION TE ON (F.DKEY = TE.FOLDER_ID) "
				+ " INNER JOIN " + ctsSchema + ".CTS_BRANCH_ESCLATION BE ON (TE.BRANCH_ESCLATION_ID = BE.DKEY ) INNER JOIN " + ctsSchema + ".BRANCH_PROCSDURE BP ON (BP.DKEY = BE.PROCEDURE_ID) "
				+ " INNER JOIN " + ctsSchema + ".CTS_BRANCH_ACTION BA ON (BA.DKEY = BE.ACTION_ID) INNER JOIN " + DportalSchema + ".CSROLE R ON(R.NAME = TR.TRANSFER_TO_DEPT) INNER JOIN " + DportalSchema + ".CSUSERROLES CR ON (R.DKEY = CR.ROLEKEY AND CR.IS_MANAGER IS NOT NULL ) "
				+ " LEFT JOIN " + DportalSchema + ".CSUSER CS ON (CS.DKEY = CR.USERKEY) LEFT JOIN " + ctsSchema + ".CTS_ROLE_ORG ORG ON (ORG.ROLE_NAME = R.NAME) LEFT JOIN " + DportalSchema + ".CSROLE R2 ON(ORG.PARENT_ROLE = R2.NAME AND ORG.ROLE_NAME = TR.TRANSFER_TO_DEPT) "
				+ " LEFT JOIN " + DportalSchema + ".CSUSERROLES RUL ON (RUL.ROLEKEY = R2.DKEY  AND RUL.IS_MANAGER IS NOT NULL) LEFT JOIN " + DportalSchema + ".CSUSER U ON(U.DKEY = RUL.USERKEY) "
				+ " LEFT JOIN " + DportalSchema + ".CSROLE R3 ON(R3.NAME = TR.TRANSFER_TO_DEPT) LEFT JOIN " + DportalSchema + ".CSUSERROLES RUL2 ON (RUL2.ROLEKEY = R3.DKEY  AND RUL2.IS_MANAGER IS NOT NULL) "
				+ " LEFT JOIN " + DportalSchema + ".CSUSER U2 ON(U2.DKEY = RUL2.USERKEY) LEFT JOIN " + DportalSchema + ".CSUSER EMP ON (EMP.USERCODE = TR.TRANSFER_TO) WHERE F.STATUS = 'Created' AND TR.TRANSFER_STATUS = 'Inbox' "
				+ " ) WHERE TO_CHAR(FIRE_DATE , 'dd/MM/yyyy') = TO_CHAR(SYSDATE , 'dd/MM/yyyy')  ";
				
		try {

			db = new DBUtil();
			res = db.execQuery(sql);

			ServiceLocator locator = new ServiceLocator();
			IService service = locator.getBasicHttpBinding_IService(new URL("http://10.108.102.40:2020/SMSNEW/Service.svc?wsdl"));

			String employeeEmail  = null;
			String employeeMobile = null;
			String managerEmail = null;
			String managerMobile = null;
			String employeeName = null;
			
			while (res.next()) {
				
				employeeEmail = res.getString("EMPLYEE_EMAIL");
				employeeMobile = res.getString("EMPLOYEE_MOBILE");
				managerEmail = res.getString("MANAGER_EMAIL");
				managerMobile = res.getString("MANAGER_MOBIL");
				employeeName = res.getString("EMPLOYEE_NAME");
				
				jEsclationInfo = new org.json.JSONObject();
				jEsclationInfo.put("label", res.getString("LABEL"));
				jEsclationInfo.put("action", res.getString("ACTION_NAME"));
				jEsclationInfo.put("refNum", res.getString("REFERENCE_NUMBER"));
				jEsclationInfo.put("dueDate", res.getString("FOLDER_DUEDATE"));
				jEsclationInfo.put("employeeEmail", employeeEmail);
				jEsclationInfo.put("employeeMobil", employeeMobile);
				jEsclationInfo.put("managerEmail", managerEmail);
				jEsclationInfo.put("managerMobil", managerMobile);
				jEsclationInfo.put("days", res.getInt("DAYS"));
				jEsclationInfo.put("managerName", res.getString("MANAGER_NAME"));
				jEsclationInfo.put("employeeName", employeeName != null ? employeeName : " ");

				// send Email
				if (employeeEmail != null) {
					CTSMail.sendEsclationMailToEmployee(jEsclationInfo);
				}

				if (managerEmail != null) {
					CTSMail.sendEsclationMailToManager(jEsclationInfo);
				}

				if (employeeMobile != null) {
					String smsText = clsStaticData.transKeyWord("SMSText", "AR");
					smsText = smsText.replaceAll("<reference_number>", (String) jEsclationInfo.get("refNum"));
					smsText = smsText.replaceAll("<transfer_date>", (String) jEsclationInfo.get("transferDate"));					
					service.sendSMS((String) jEsclationInfo.get("employeeMobil"), smsText, 38, "user");
				}

				if (managerMobile != null) {
					String smsText = clsStaticData.transKeyWord("SMSText", "AR");
					smsText = smsText.replaceAll("<reference_number>", (String) jEsclationInfo.get("refNum"));
					smsText = smsText.replaceAll("<transfer_date>", (String) jEsclationInfo.get("transferDate"));					
					service.sendSMS((String) jEsclationInfo.get("managerMobil"), smsText, 38, "user");
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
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


