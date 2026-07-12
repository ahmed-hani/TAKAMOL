package es.cls.ctsc.scheduler;

import java.sql.ResultSet;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.schedule.ITask;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.services.CTSCService;

public class DailyEmailScheduler implements ITask {

	@Override
	public void callFromScheduler(String[] arg0) {
		try {
			sendEmailToEmployeeWithDialyTransferInfo();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void sendEmailToEmployeeWithDialyTransferInfo() throws Exception {

		DBUtil db = new DBUtil("dPortal");
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		org.json.JSONArray jArray = null;
		org.json.JSONObject jEmpInfo = null;
		ResultSet res = null;

		String sql = " SELECT U.USERCODE USERCODE , U.FIRSTNAME FIRSTNAME , U.LASTNAME LASTNAME , U.EMAIL EMAIL "
				+ " FROM "+portalSchema+".CSUSER U WHERE U.USERCODE IN (SELECT DISTINCT T.TRANSFER_TO FROM "+ctsSchema+".CTS_TRANSFER T WHERE T.TRANSFER_TO IS NOT NULL "
				+ " AND T.TRANSFER_DATE >= sysdate - 6 AND T.TRANSFER_DATE <= sysdate "
				+ " UNION SELECT DISTINCT T2.TRANSFER_FROM FROM "+ctsSchema+".CTS_TRANSFER T2 WHERE T2.TRANSFER_FROM IS NOT NULL "
				+ " AND T2.TRANSFER_DATE >= sysdate - 6 AND T2.TRANSFER_DATE <= sysdate) ";
		try {

			res = db.execQuery(sql);

			while (res.next()) {

				// employee inf
				jEmpInfo = new org.json.JSONObject();
				jEmpInfo.put("userCode", res.getString("USERCODE"));
				jEmpInfo.put("firstName", res.getString("FIRSTNAME"));
				jEmpInfo.put("lastName", res.getString("LASTNAME"));
				jEmpInfo.put("email", res.getString("EMAIL"));

				// get transfers info for each emp
				DBUtil db2 = new DBUtil("CTS");
				ResultSet res2 = null;
				String sql2 = "SELECT DISTINCT  T.TRANSFER_DATE TRANSFER_DATE , 'Closed' TYPE, F.LABEL LABEL , F.REFERENCE_NUMBER REFERENCE_NUMBER FROM CTS_TRANSFER T , CSFOLDER F "
						+ "WHERE T.FOLDER_ID = F.DKEY AND  T.TRANSFER_STATUS = 'Closed' AND T.TRANSFER_TYPE != 'CC'  "
						+ " AND T.TRANSFER_TO = '" + res.getString("USERCODE")
						+ "' AND T.TRANSFER_DATE >= sysdate - 6 AND T.TRANSFER_DATE <= sysdate UNION "
						+ " SELECT DISTINCT  T2.TRANSFER_DATE TRANSFER_DATE , 'Inbox' TYPE ,F2.LABEL LABEL , F2.REFERENCE_NUMBER REFERENCE_NUMBER FROM CTS_TRANSFER T2 , CSFOLDER F2  "
						+ " WHERE T2.FOLDER_ID = F2.DKEY AND  T2.TRANSFER_STATUS = 'Inbox' AND T2.TRANSFER_TYPE != 'CC'  "
						+ " AND T2.TRANSFER_FROM = '" + res.getString("USERCODE")
						+ "' AND T2.TRANSFER_DATE >= sysdate - 6 AND T2.TRANSFER_DATE <= sysdate ";

				res2 = db2.execQuery(sql2);

				jArray = new org.json.JSONArray();

				while (res2.next()) {
					org.json.JSONObject jTransferInfo = new org.json.JSONObject();
					jTransferInfo.put("transferDate", res2.getDate("TRANSFER_DATE"));
					jTransferInfo.put("type", res2.getString("TYPE"));
					jTransferInfo.put("label", res2.getString("LABEL"));
					jTransferInfo.put("transferNo", res2.getString("REFERENCE_NUMBER"));

					jArray.put(jTransferInfo);
				}

				res2.close();
				db2.close();

				// send email method
				if (jArray != null && jArray.length() > 0)
					CTSMail.sendMailToEmployee(jEmpInfo, jArray);
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			res.close();
			db.close();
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
