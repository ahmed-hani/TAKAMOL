package es.cls.ctsc.scheduler;

import java.sql.ResultSet;
import java.sql.SQLException;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.schedule.ITask;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.services.CTSCService;

public class WeeklyEmailScheduler implements ITask{

	@Override
	public void callFromScheduler(String[] arg0) {

		try {
			sendEmailToManagerWithWeeklyTransferInfo();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void sendEmailToManagerWithWeeklyTransferInfo() throws Exception{
		
	    DBUtil db = new DBUtil("dPortal");
	    org.json.JSONArray jArray = null;
	    org.json.JSONObject jDetpInfo = null;
	    ResultSet res = null;

	    CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
	    String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
	    
	    String sql = "SELECT DISTINCT R.NAME NAME , R.DESCRIPTION DESCRIPTION , U.USERCODE USERCODE , U.FIRSTNAME FIRSTNAME , U.LASTNAME LASTNAME , U.EMAIL EMAIL FROM CSROLE R , CSUSERROLES UR , CSUSER U"
	    		+ " WHERE R.ROLE_NUMBER IN (SELECT DISTINCT T.TRANSFER_TO_DEPT FROM "+ctscService+".CTS_TRANSFER T WHERE T.TRANSFER_TO_DEPT IS NOT NULL AND T.TRANSFER_DATE >= sysdate - 6 AND T.TRANSFER_DATE <= sysdate"
	    		+ " UNION SELECT DISTINCT T2.TRANSFER_FROM_DEPT FROM "+ctscService+".CTS_TRANSFER T2 WHERE T2.TRANSFER_FROM_DEPT IS NOT NULL AND T2.TRANSFER_DATE >= sysdate - 6 AND T2.TRANSFER_DATE <= sysdate) "
	    		+ "AND R.DKEY = UR.ROLEKEY AND UR.IS_MANAGER IS NOT NULL AND UR.USERKEY = U.DKEY ";
	    
	    
	    try{
	    	 res = db.execQuery(sql);
	    	 
	    	 while(res.next()){
	    		 // dept & manager Info
	    		 jDetpInfo = new org.json.JSONObject();
	    		 jDetpInfo.put("dName", res.getString("NAME"));
	    		 jDetpInfo.put("dDescription", res.getString("DESCRIPTION"));
	    		 jDetpInfo.put("uCode", res.getString("USERCODE"));
	    		 jDetpInfo.put("uFirstName", res.getString("FIRSTNAME"));
	    		 jDetpInfo.put("uLastName", res.getString("LASTNAME"));
	    		 jDetpInfo.put("uEmail", res.getString("EMAIL"));
	    		 
	    		 // get transfers info for each dept
	    		 DBUtil db2 = new DBUtil("CTS");
	    		    ResultSet res2 = null;
	    		    String sql2 = " SELECT DISTINCT T.TRANSFER_DATE TRANSFER_DATE , 'Closed' TYPE, F.LABEL LABEL , F.REFERENCE_NUMBER REFERENCE_NUMBER FROM CTS_TRANSFER T , CSFOLDER F WHERE T.FOLDER_ID = F.DKEY AND  T.TRANSFER_STATUS = 'Closed' AND T.TRANSFER_TYPE != 'CC' "
	    		    		+ " AND T.TRANSFER_TO_DEPT = '" + res.getString("NAME") + "' AND T.TRANSFER_DATE >= sysdate - 6 AND T.TRANSFER_DATE <= sysdate UNION "
	    		    		+ " SELECT DISTINCT  T2.TRANSFER_DATE TRANSFER_DATE , 'Inbox' TYPE ,F2.LABEL LABEL , F2.REFERENCE_NUMBER REFERENCE_NUMBER FROM CTS_TRANSFER T2 , CSFOLDER F2 WHERE T2.FOLDER_ID = F2.DKEY AND  T2.TRANSFER_STATUS = 'Inbox' AND T2.TRANSFER_TYPE != 'CC' "
	    		    		+ "AND T2.TRANSFER_FROM_DEPT = '" + res.getString("NAME") + "' AND T2.TRANSFER_DATE >= sysdate - 6 AND T2.TRANSFER_DATE <= sysdate ";
	    		    
	    		    res2 = db2.execQuery(sql2);
	    		    
	    		    jArray = new org.json.JSONArray();
	    		    
	    		    while(res2.next()){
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
					CTSMail.sendMailToManager(jDetpInfo, jArray);
			}
	    }catch (Exception e) {
			e.printStackTrace();
		}finally {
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
