package es.cls.yesserintegration.utilities;

import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import es.cls.core.db.DBUtil;

public class YesserLog {

	public YesserLog() {
		// TODO Auto-generated constructor stub
	}

	public void addToLog(String status, String errorCode, String errorMessage, String documentId, String correspondenceType){
		DBUtil dbUtil = null;
		ResultSet rs = null;
		Calendar  calendar = Calendar.getInstance();
		SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
		String currentDateTime = sdf.format(calendar.getTime());
		try{
			String sql = "insert into YESSER_LOG (STATUS, ERROR_CODE, ERROR_MESSAGE, DOCUMENT_ID, ACTION_DATE, CORRESPONDENCE_TYPE) "
					+ "values('" + status == null ? "" : status + "' , '" + errorCode +  "' , '" + errorMessage +  "' , '" + documentId + "' , '"+currentDateTime + "','" +correspondenceType+"')";
			int insertStatus = dbUtil.executeUpdate(sql);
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
}
