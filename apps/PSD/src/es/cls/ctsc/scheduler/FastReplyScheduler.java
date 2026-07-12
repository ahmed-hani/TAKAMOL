package es.cls.ctsc.scheduler;

import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.schedule.ITask;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.objects.model.CTSMailTask;
import es.cls.ctsc.objects.model.CTSSMSTask;
import es.cls.services.CTSCService;
import es.cts.CTSService;

public class FastReplyScheduler implements ITask{
	
	
	@Override
	public void callFromScheduler(String[] arg0) {
		try {
			this.sendEmailAndSms();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void sendEmailAndSms() throws Exception {
		DBUtil dbUtil = null;
		ResultSet rs = null;
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		try
		{
			// Sending first notification 
			dbUtil = new DBUtil("CTS");
			String query = "select t.dkey as transfer_id, f.reference_number, f.label as subject, r.description_ar as to_dept, r.dkey as to_dept_id, u.dkey as to_user_id, u.firstname_ar || u.lastname_ar as to_user " + 
					"From "+ctsSchema+".csfolder f " + 
					"join "+ctsSchema+".cts_transfer t on t.folder_id = f.dkey " + 
					"join "+portalSchema+".csrole r on r.name = t.transfer_to_dept " + 
					"left join "+portalSchema+".csuser u on u.usercode = t.transfer_to " + 
					"where f.type = 'Incoming' and f.source in (8545,8534,8526,8542,10473,8539,8537,8538) and f.priority <> 1 " + 
					"and t.transfer_status = 'Inbox' and floor((24 * (sysdate - t.transfer_date))) > 12 and fast_reply_notif = 0 and is_reply_required = 1";
			
			rs = dbUtil.execQuery(query);
			
			String referenceNumber = "";
			String subject = "";
			String transferToDept = "";
			String transferToUser = "";
			String transferToDeptId = "";
			String transferToUserId = "";
			String transferId = "";
			while(rs.next())
			{
				transferId = rs.getString("TRANSFER_ID");
				referenceNumber = rs.getString("REFERENCE_NUMBER");
				subject = rs.getString("SUBJECT");
				transferToDept = rs.getString("TO_DEPT");
				transferToUser = rs.getString("TO_USER");
				transferToDeptId = rs.getString("TO_DEPT_ID");
				transferToUserId = rs.getString("TO_USER_ID");
				
				JSONObject data = new JSONObject();
				data.put("REFERENCE_NUMBER", referenceNumber);
				data.put("SUBJECT", subject);
				data.put("TRANSFER_TO_DEPT", transferToDept);
				data.put("TRANSFER_TO_USER", transferToUser);
				data.put("TRANSFER_TO_USER_ID", transferToUserId);
				data.put("TRANSFER_TO_DEPT_ID", transferToDeptId);
				
				Calendar cal = Calendar.getInstance();
				SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
				String gregorianDate = dateFormat.format(cal.getTime());
				
				SqlTool.execute("CTS", "update cts_transfer set FAST_REPLY_NOTIF = 1, LAST_FAST_REPLY_NOTIF = '" + gregorianDate + "' where dkey = " + transferId);
				
				CTSMailTask mailTask = new CTSMailTask(data.toString(), "FastReply");
				CTSService.mailExecutor.submit(mailTask);

				CTSSMSTask smsTask = new CTSSMSTask(data.toString(), "FastReply");
				CTSService.smsExecutor.submit(smsTask);
			}
			
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
			
			// Sending notifications every 6 hours
			query = "select t.dkey as transfer_id, f.reference_number, f.label as subject, r.description_ar as to_dept, r.dkey as to_dept_id, u.dkey as to_user_id, u.firstname_ar || u.lastname_ar as to_user  " + 
					" From "+ctsSchema+".csfolder f  " + 
					" join "+ctsSchema+".cts_transfer t on t.folder_id = f.dkey  " + 
					" join "+portalSchema+".csrole r on r.name = t.transfer_to_dept  " + 
					" left join "+portalSchema+".csuser u on u.usercode = t.transfer_to  " + 
					" where f.type = 'Incoming' and f.source in (8545,8534,8526,8542,10473,8539,8537,8538) and f.priority <> 1  " + 
					" and t.transfer_status = 'Inbox' and floor((24 * (SYSDATE - to_date(last_fast_reply_notif,'dd/MM/yyyy HH24:MI')))) > 6 and fast_reply_notif = 1 and is_reply_required = 1";
			
			dbUtil = new DBUtil("CTS");
			rs = dbUtil.execQuery(query);
			while(rs.next())
			{
				transferId = rs.getString("TRANSFER_ID");
				referenceNumber = rs.getString("REFERENCE_NUMBER");
				subject = rs.getString("SUBJECT");
				transferToDept = rs.getString("TO_DEPT");
				transferToUser = rs.getString("TO_USER");
				transferToDeptId = rs.getString("TO_DEPT_ID");
				transferToUserId = rs.getString("TO_USER_ID");
				
				JSONObject data = new JSONObject();
				data.put("REFERENCE_NUMBER", referenceNumber);
				data.put("SUBJECT", subject);
				data.put("TRANSFER_TO_DEPT", transferToDept);
				data.put("TRANSFER_TO_USER", transferToUser);
				data.put("TRANSFER_TO_USER_ID", transferToUserId);
				data.put("TRANSFER_TO_DEPT_ID", transferToDeptId);

				Calendar cal = Calendar.getInstance();
				SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
				String gregorianDate = dateFormat.format(cal.getTime());
				
				SqlTool.execute("CTS", "update cts_transfer set LAST_FAST_REPLY_NOTIF = '" + gregorianDate + "' where dkey = " + transferId);
				
				CTSMailTask mailTask = new CTSMailTask(data.toString(), "FastReply");
				CTSService.mailExecutor.submit(mailTask);

				CTSSMSTask smsTask = new CTSSMSTask(data.toString(), "FastReply");
				CTSService.smsExecutor.submit(smsTask);
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally
		{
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
