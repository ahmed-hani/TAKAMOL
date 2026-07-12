package es.cls.ctsc.scheduler;

import java.io.File;
import java.io.IOException;
import java.sql.ResultSet;
import org.apache.commons.io.FileDeleteStrategy;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.schedule.ITask;
import es.cls.core.tools.SqlTool;

public class DeleteTempFilesScheduler implements ITask {

	@Override
	public void callFromScheduler(String[] args) {
		try {
			deletetempfilesmorethanSixtyDays(args);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public void deletetempfilesmorethanSixtyDays(String[] args) throws Exception {
		ResultSet res = null;
		String sharedUrlurl = clsStaticData.getCoreParamString("DocJAIPrefix", "");
		String isOracle  = (args[0].split("="))[1];
		String tblSchema = (args[1].split("="))[1];
		String tblName   = (args[2].split("="))[1];
		String nbDays    = (args[3].split("="))[1];
		DBUtil db = new DBUtil(tblSchema);
	/*	String sql =  "select * from " + tblName + " where";
		if("true".equals(isOracle)){
			sql += " trunc(sysdate - to_date( substr ( CREATION_DATE, 1, instr ( CREATION_DATE, ' ' ) - 1 ),'dd/MM/yyyy')) > " + nbDays ;
		}
		else{
			sql += "  DATEDIFF(day, CONVERT(DATETIME,SUBSTRING(CREATION_DATE, 1, 10),103), GETDATE()) > " + nbDays ;
		}*/
		String sql = "select * from " + tblName + " where";

		if("true".equals(isOracle)){
		    sql += " trunc(sysdate - to_date(substr(CREATION_DATE,1,instr(CREATION_DATE,' ')-1),'dd/MM/yyyy')) > " + nbDays;
		    sql += " AND FILE_NAME NOT LIKE '%image.png%' ";
		}
		else{
		    sql += " DATEDIFF(day, CONVERT(DATETIME,SUBSTRING(CREATION_DATE, 1, 10),103), GETDATE()) > " + nbDays;
		    sql += " AND FILE_NAME NOT LIKE '%image.png%' ";
		}
		
		try 
		{
			res = db.execQuery(sql);
			while (res.next()) 
			{
				String FILE_NAME=res.getString("FILE_NAME");
		        String TEMP_PATH=res.getString("TEMP_PATH"); 
		        String filePath=sharedUrlurl+TEMP_PATH+FILE_NAME;
		        File file = new File(filePath); 

		        if(file.exists() && file.isFile()){
		        try 
		        {
		        	FileDeleteStrategy.FORCE.delete(file);
		        } 
				catch (IOException e) {
					e.printStackTrace();
				}
		        }
			}
			
		/*	sql = "Delete from " + tblName + " where";
			if("true".equals(isOracle)){
				sql += " trunc(sysdate - to_date( substr ( CREATION_DATE, 1, instr ( CREATION_DATE, ' ' ) - 1 ),'dd/MM/yyyy')) > " + nbDays;
			}
			else{
				sql += " DATEDIFF(day, CONVERT(DATETIME,SUBSTRING(CREATION_DATE, 1, 10),103), GETDATE()) > " + nbDays;
			}*/
			sql = "Delete from " + tblName + " where";

			if("true".equals(isOracle)){
			    sql += " trunc(sysdate - to_date(substr(CREATION_DATE,1,instr(CREATION_DATE,' ')-1),'dd/MM/yyyy')) > " + nbDays;
			    sql += " AND FILE_NAME NOT LIKE '%image.png%' ";
			}
			else{
			    sql += " DATEDIFF(day, CONVERT(DATETIME,SUBSTRING(CREATION_DATE, 1, 10),103), GETDATE()) > " + nbDays;
			    sql += " AND FILE_NAME NOT LIKE '%image.png%' ";
			}
			SqlTool.execute(tblSchema,sql);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(res);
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