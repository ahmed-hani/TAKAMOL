package es.cls.ctsc.scheduler;

import java.sql.ResultSet;
import java.util.HashMap;

import org.json.JSONObject;

import es.cls.core.db.DBUtil;
import es.cls.core.schedule.ITask;
import es.cls.ctsc.objects.model.CTSMailTask;
import es.cls.ctsc.objects.model.CTSSMSTask;
import es.cts.CTSService;

public class DailySMSScheduler implements ITask {

	@Override
	public void callFromScheduler(String[] arg0) {
		try {
			sendSMSToManagers();
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void sendSMSToManagers() throws Exception {
		DBUtil dbUtil = null;
		ResultSet rs = null;
		HashMap<String, String> roleList = new HashMap<String, String>();
		try {
			dbUtil = new DBUtil("CTS");
			String query = "select T.TRANSFER_TO_DEPT,count(*) numberOfNonAccepted from CTS_TRANSFER T where T.TRANSFER_STATUS = 'Inbox' and T.ACCEPTED =0 and T.HIJRI_YEAR>=1440 group by T.TRANSFER_TO_DEPT having count(*)>=50";

			rs = dbUtil.execQuery(query);
			while (rs.next()) {
				roleList.put(rs.getString("TRANSFER_TO_DEPT"), rs.getString("numberOfNonAccepted"));
			}
			JSONObject data = new JSONObject();
			data.put("roles", roleList);

			CTSSMSTask smsTask = new CTSSMSTask(data.toString(), "Managers");
			CTSService.smsExecutor.submit(smsTask);
			
			CTSMailTask mailTask = new CTSMailTask(data.toString(), "Managers");
			CTSService.mailExecutor.submit(mailTask);

		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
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
