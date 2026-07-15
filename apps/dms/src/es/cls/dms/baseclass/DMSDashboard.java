package es.cls.dms.baseclass;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Vector;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;

public class DMSDashboard {
	public String getAllDocCountByUserCode(String usercode, Boolean dfltDoc, boolean pagesCount) {
		String count = "0";
		//in Case more than one view was created on the same table
		//String query = "select count(1) as Count FROM HDSDATALST T1,DMS_CTTYPE2 T2, {0}.CSTABLES T3, {1}.CSDOCS T4, {2}.CSTABLES T5 WHERE T1.OBJ_TABLENAME = T2.HDSPROFILE AND T2.TYPE = ''R'' AND T2.TABLE_ID = T3.DKEY AND T3.DBTABLE = T5.DBTABLE AND T4.TABLENAME = T5.TABLENAME AND T1.OBJ_DKEY = T4.RECORDKEY AND T4.CURRENT_VERSION = ''true'' AND T4.CREUSER = ?";
	
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		DBUtil dbUtilSys = null;
		String dPortalSchema = "";
		String countStr = "";
		try {
			dbUtil = new DBUtil("DMS");
			dbUtilSys = new DBUtil();
			boolean isSqlServer = dbUtil.getJDBCDriverInfo().isSqlServer();
			if(isSqlServer){
				dPortalSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "")+".";
				countStr = " CAST(DOCS.NB_PAGES as int) ";
			}
			else{ 
				dPortalSchema = dbUtilSys.getDBShema();
				countStr = " DOCS.NB_PAGES ";
			}
			//osaid
			//	  String query = "select count(1) as Count FROM HDSDATALST T1,DMS_CTTYPE2 T2, {0}.CSTABLES T3, {1}.CSDOCS T4 WHERE T1.OBJ_TABLENAME = T2.HDSPROFILE AND T2.TYPE = ''R'' AND T2.TABLE_ID = T3.DKEY AND T3.DBTABLE = T4.TABLENAME AND T1.OBJ_DKEY = T4.RECORDKEY AND T4.CURRENT_VERSION = ''true'' AND T4.CREUSER = ?";
			String query = "select count(DISTINCT T4.DKEY) as Count FROM HDSDATALST T1,DMS_CTTYPE2 T2, {0}.CSTABLES T3, {1}.CSDOCS T4 WHERE T1.OBJ_TABLENAME = T2.HDSPROFILE AND T2.TYPE = ''R'' AND T2.TABLE_ID = T3.DKEY AND T3.DBTABLE = T4.TABLENAME AND T1.OBJ_DKEY = T4.RECORDKEY AND T4.CURRENT_VERSION = ''true'' AND T4.CREUSER = ?";

			
			if(dfltDoc==false) {
				query = "select COUNT(1) as Count FROM HDSDATALST T1,DMS_CTTYPE2 T2 WHERE T1.OBJ_TABLENAME = T2.HDSPROFILE AND T2.TYPE = 'R' AND USERCREAT = ?";
			}
			
			
			if(pagesCount) {
				  query = "SELECT SUM ("+countStr+") as Count FROM {0}.CSDOCS DOCS WHERE DKEY IN (select  DISTINCT T4.DKEY  as Count FROM HDSDATALST T1,DMS_CTTYPE2 T2, {0}.CSTABLES T3, {1}.CSDOCS T4 WHERE T1.OBJ_TABLENAME = T2.HDSPROFILE AND T2.TYPE = ''R'' AND T2.TABLE_ID = T3.DKEY AND T3.DBTABLE = T4.TABLENAME AND T1.OBJ_DKEY = T4.RECORDKEY AND T4.CURRENT_VERSION = ''true'' AND T4.CREUSER = ?)";
			}
			
			if(dfltDoc || pagesCount)
			{
				query = MessageFormat.format(query, dPortalSchema, dPortalSchema);
			}
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setString(1, usercode);
			rs = ps.executeQuery();
			if(rs.next()){
//				count = rs.getString("Count");
				count = rs.getString("Count") == null? "0": rs.getString("Count");
			}
		} catch (SQLException e) {
			clsStaticData.tra.fatal(e.getMessage(),e);
		} catch (ESException e) {
			clsStaticData.tra.fatal(e.getMessage(),e);
		} finally {
			try {
				DBUtil.close(dbUtil);
				DBUtil.close(dbUtilSys);
				if (ps != null) {
					ps.close();
				}
				if (rs != null) {
					rs.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return count;
	}
	public JSONArray getAllDocCountByUserCodeAndMonth(String usercode, Boolean dfltDoc, boolean pagesCount) throws JSONException {
		JSONArray jArr = new JSONArray();
		JSONObject jObj = null;
		String language = CurrentESSession.getAttributeString("language1", "");
		String query = "";
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		DBUtil dbUtilSys = null;
		String dPortalSchema = "";
		try {
			dbUtil = new DBUtil("DMS");
			dbUtilSys = new DBUtil();
			boolean isSqlServer = dbUtil.getJDBCDriverInfo().isSqlServer();
			if(isSqlServer)
				dPortalSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "");
			else 
				dPortalSchema = dbUtilSys.getDBShema();
			
			if(isSqlServer){
				query = " SELECT ISNULL(tbl.COUNT,0) COUNT, PREVIOUSMONTHES.MONTHYEAR, PREVIOUSMONTHES.MONTH "
						+ " FROM  (select left(format(dateadd(m, -ID, sysdatetime()),''yyyyMMddHHmmssfff''),6) MONTHYEAR,"
						+ " DATENAME(MONTH,DATEADD(MONTH,-ID,cast(substring (format(sysdatetime(),''yyyyMMddHHmmssfff''),5,2) as numeric))) MONTH " 
						+ " FROM ( SELECT number as ID FROM master..spt_values WHERE type = ''P'' AND number <= 5 ) MONTH_COUNTER ) PREVIOUSMONTHES " 
						+ " left outer join ("
						+ " SELECT COUNT(DISTINCT T4.DKEY) AS COUNT,  left(T4.CREDATE,6)  AS MONTHYEAR,DATENAME(MONTH,DATEADD(MONTH,cast (substring (T4.CREDATE,5,2) as numeric) ,-1)) as  month"
						+ " FROM HDSDATALST T1,  DMS_CTTYPE2 T2,  {0}..CSTABLES T3,  {0}..CSDOCS T4"
						+ " WHERE T1.OBJ_TABLENAME = T2.HDSPROFILE AND T2.TYPE= ''R''"
						+ " AND T2.TABLE_ID= T3.DKEY AND T3.DBTABLE = T4.TABLENAME"
						+ " AND T1.OBJ_DKEY = T4.RECORDKEY AND T4.CURRENT_VERSION  = ''true'' AND T4.CREUSER = ? "
						+ " AND T4.CREDATE > format(dateadd(m, -6, sysdatetime()),''yyyyMMddHHmmssfff'')"
						+ " GROUP BY left(T4.CREDATE,6) , DATENAME(MONTH,DATEADD(MONTH,cast (substring (T4.CREDATE,5,2) as numeric) ,-1)) " //ORDER BY MONTHYEAR ASC
						+ " ) tbl on tbl.MONTHYEAR = PREVIOUSMONTHES.MONTHYEAR  order by PREVIOUSMONTHES.MONTHYEAR asc";

				if(dfltDoc==false) {
					query = " SELECT ISNULL(tbl.COUNT,0) COUNT, PREVIOUSMONTHES.MONTHYEAR, PREVIOUSMONTHES.MONTH "
							+ " FROM  (select left(format(dateadd(m, -ID, sysdatetime()),'yyyyMMddHHmmssfff'),6) MONTHYEAR,"
							+ " DATENAME(MONTH,DATEADD(MONTH,-ID,cast(substring (format(sysdatetime(),'yyyyMMddHHmmssfff'),5,2) as numeric))) MONTH " 
							+ " FROM ( SELECT number as ID FROM master..spt_values WHERE type = 'P' AND number <= 5 ) MONTH_COUNTER ) PREVIOUSMONTHES " 
							+ " left outer join ("
							+ " SELECT count_big(1) AS COUNT,  left(T1.DATECREAT,6)  AS MONTHYEAR,  DATENAME(MONTH,DATEADD(MONTH,cast (substring (T1.DATECREAT,5,2) as numeric) ,-1)) AS MONTH"
					    	+ " FROM dbo.HDSDATALST  AS T1, dbo.DMS_CTTYPE2  AS T2 WHERE "
					    	+ " T1.OBJ_TABLENAME = T2.HDSPROFILE AND "
					    	+ " T2.TYPE = 'R' AND T1.USERCREAT = ?  AND "
					    	+ "  T1.DATECREAT > format(dateadd(m, -6, sysdatetime()),'yyyyMMddHHmmssfff') AND "
					    	+ "  T1.DATECREAT <=      format(GETDATE(),'yyyyMMddHHmmssfff')"
					    	+ "  GROUP BY left(T1.DATECREAT,6),  DATENAME(MONTH,DATEADD(MONTH,cast (substring (T1.DATECREAT,5,2) as numeric) ,-1))"
					    	+ " ) tbl on tbl.MONTHYEAR = PREVIOUSMONTHES.MONTHYEAR  order by PREVIOUSMONTHES.MONTHYEAR asc";
				}
				
				if(pagesCount) {
					query = " SELECT ISNULL(tbl.COUNT,0) COUNT, PREVIOUSMONTHES.MONTHYEAR, PREVIOUSMONTHES.MONTH "
							+ " FROM  (select left(format(dateadd(m, -ID, sysdatetime()),''yyyyMMddHHmmssfff''),6) MONTHYEAR,"
							+ " DATENAME(MONTH,DATEADD(MONTH,-ID,cast(substring (format(sysdatetime(),''yyyyMMddHHmmssfff''),5,2) as numeric))) MONTH " 
							+ " FROM ( SELECT number as ID FROM master..spt_values WHERE type = ''P'' AND number <= 5 ) MONTH_COUNTER ) PREVIOUSMONTHES " 
							+ " left outer join ("
							+ " SELECT SUM (cast (DOCS.NB_PAGES as numeric)) as Count,"
					  		+ " left(DOCS.CREDATE,6)  AS MONTHYEAR,"
					  		+ " DATENAME(MONTH,DATEADD(MONTH,cast (substring (docs.CREDATE,5,2) as numeric) ,-1)) as  month"
					  		+ " FROM {0}..CSDOCS DOCS WHERE DKEY IN (select  DISTINCT T4.DKEY  as Count"
					  		+ " FROM HDSDATALST T1,DMS_CTTYPE2 T2, {0}..CSTABLES T3, {0}..CSDOCS T4 WHERE"
					  		+ " T1.OBJ_TABLENAME = T2.HDSPROFILE AND T2.TYPE = ''R'' AND T2.TABLE_ID = T3.DKEY "
					  		+ " AND T3.DBTABLE = T4.TABLENAME AND T1.OBJ_DKEY = T4.RECORDKEY AND T4.CURRENT_VERSION = ''true'' AND T4.CREUSER = ? )"
					  		+ " and docs.CREDATE >  format(dateadd(m, -6, sysdatetime()),''yyyyMMddHHmmssfff'')"
					  		+ " GROUP BY  (left(DOCS.CREDATE,6)), DATENAME(MONTH,DATEADD(MONTH,cast (substring (docs.CREDATE,5,2) as numeric) ,-1))"
					  		+ " ) tbl on tbl.MONTHYEAR = PREVIOUSMONTHES.MONTHYEAR  order by PREVIOUSMONTHES.MONTHYEAR asc";
				}
			}
			else{
				query = "SELECT NVL(tbl.COUNT,0) COUNT, PREVIOUSMONTHES.MONTHYEAR, PREVIOUSMONTHES.MONTH FROM ( " 
						+ "select COUNT(DISTINCT T4.DKEY) as Count, TO_CHAR(TO_TIMESTAMP(T4.CREDATE,''YYYYMMDDHH24MISSFF3''),''YYYYMM'') MONTHYEAR, "
						+ " TO_CHAR(TO_TIMESTAMP(T4.CREDATE,''YYYYMMDDHH24MISSFF3''),''Month'') MONTH FROM HDSDATALST T1,DMS_CTTYPE2 T2, {0}.CSTABLES T3, {0}.CSDOCS T4 "
						+ " WHERE T1.OBJ_TABLENAME = T2.HDSPROFILE AND T2.TYPE = ''R'' AND T2.TABLE_ID = T3.DKEY AND T3.DBTABLE = T4.TABLENAME AND T1.OBJ_DKEY = T4.RECORDKEY "
						+ " AND T4.CURRENT_VERSION = ''true'' AND T4.CREUSER = ? and TO_TIMESTAMP(T4.CREDATE,''YYYYMMDDHH24MISSFF3'') > add_months( sysdate, -6 ) "
						+ " GROUP BY TO_CHAR(TO_TIMESTAMP(T4.CREDATE,''YYYYMMDDHH24MISSFF3''),''YYYYMM''),TO_CHAR(TO_TIMESTAMP(T4.CREDATE,''YYYYMMDDHH24MISSFF3''),''Month'') "
						+ " ORDER BY MONTHYEAR ASC"
						+ " ) tbl,   ( SELECT TO_CHAR(ADD_MONTHS(sysdate, -ID),''yyyymm'') MONTHYEAR,TO_CHAR(ADD_MONTHS(sysdate, -ID),''MONTH'') MONTH "
						+ " FROM ( select LEVEL-1 AS ID  FROM DUAL  CONNECT BY LEVEL <= 6) MONTH_COUNTER ) PREVIOUSMONTHES where tbl.MONTHYEAR (+)= PREVIOUSMONTHES.MONTHYEAR "
						+ " order by PREVIOUSMONTHES.MONTHYEAR asc";

				if(dfltDoc==false) {
					query = "SELECT NVL(tbl.COUNT,0) COUNT, PREVIOUSMONTHES.MONTHYEAR, PREVIOUSMONTHES.MONTH FROM ( " 
							+ "select COUNT(1) as Count, TO_CHAR(TO_DATE(T1.DATECREAT,'YYYYMMDD'),'YYYYMM') MONTHYEAR, TO_CHAR(TO_DATE(T1.DATECREAT,'YYYYMMDD'),'Month') MONTH "
							+ "FROM HDSDATALST T1,DMS_CTTYPE2 T2 WHERE T1.OBJ_TABLENAME = T2.HDSPROFILE AND T2.TYPE = 'R' AND T1.USERCREAT = ? "
							+ "and to_date(T1.DATECREAT,'YYYYMMDD') > add_months( sysdate, -6 )\r\n and to_date(T1.DATECREAT,'YYYYMMDD') <= sysdate "
							+ "GROUP BY TO_CHAR(TO_DATE(T1.DATECREAT,'YYYYMMDD'),'YYYYMM'),TO_CHAR(TO_DATE(T1.DATECREAT,'YYYYMMDD'),'Month') ORDER BY MONTHYEAR ASC"
							+ " ) tbl,   ( SELECT TO_CHAR(ADD_MONTHS(sysdate, -ID),'yyyymm') MONTHYEAR,TO_CHAR(ADD_MONTHS(sysdate, -ID),'MONTH') MONTH "
							+ " FROM ( select LEVEL-1 AS ID  FROM DUAL  CONNECT BY LEVEL <= 6) MONTH_COUNTER ) PREVIOUSMONTHES where tbl.MONTHYEAR (+)= PREVIOUSMONTHES.MONTHYEAR "
							+ " order by PREVIOUSMONTHES.MONTHYEAR asc";
				}
				
				if(pagesCount) {
					query = "SELECT NVL(tbl.COUNT,0) COUNT, PREVIOUSMONTHES.MONTHYEAR, PREVIOUSMONTHES.MONTH FROM ( "  
							+ "SELECT SUM (DOCS.NB_PAGES ) as Count, TO_CHAR (TO_TIMESTAMP (docs.CREDATE, ''YYYYMMDDHH24MISSFF3''), ''YYYYMM'') MONTHYEAR, " 
						    + " TO_CHAR (TO_TIMESTAMP (docs.CREDATE, ''YYYYMMDDHH24MISSFF3''), ''Month'') MONTH"
					  		+ " FROM {0}.CSDOCS DOCS WHERE DKEY IN (select  DISTINCT T4.DKEY  as Count FROM HDSDATALST T1,DMS_CTTYPE2 T2, {0}.CSTABLES T3, {1}.CSDOCS T4 "
					  		+ " WHERE T1.OBJ_TABLENAME = T2.HDSPROFILE AND T2.TYPE = ''R'' AND T2.TABLE_ID = T3.DKEY AND T3.DBTABLE = T4.TABLENAME AND T1.OBJ_DKEY = T4.RECORDKEY "
					  		+ " AND T4.CURRENT_VERSION = ''true'' AND T4.CREUSER = ?)"
					  		+ " and TO_TIMESTAMP (docs.CREDATE, ''YYYYMMDDHH24MISSFF3'') > ADD_MONTHS (SYSDATE, -6) " 
					  		+ " GROUP BY TO_CHAR (TO_TIMESTAMP (docs.CREDATE, ''YYYYMMDDHH24MISSFF3''), ''YYYYMM''), TO_CHAR (TO_TIMESTAMP (docs.CREDATE, ''YYYYMMDDHH24MISSFF3''), ''Month'')" 
					  		+ " ORDER BY MONTHYEAR ASC"
							+ " ) tbl,   ( SELECT TO_CHAR(ADD_MONTHS(sysdate, -ID),''yyyymm'') MONTHYEAR,TO_CHAR(ADD_MONTHS(sysdate, -ID),''MONTH'') MONTH "
							+ " FROM ( select LEVEL-1 AS ID  FROM DUAL  CONNECT BY LEVEL <= 6) MONTH_COUNTER ) PREVIOUSMONTHES where tbl.MONTHYEAR (+)= PREVIOUSMONTHES.MONTHYEAR "
							+ " order by PREVIOUSMONTHES.MONTHYEAR asc";
				}
			}
			
			if(dfltDoc || pagesCount)
			{
				query = MessageFormat.format(query, dPortalSchema, dPortalSchema);
			}
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setString(1, usercode);
			rs = ps.executeQuery();
			while(rs.next()){
				jObj = new JSONObject();
				jObj.put("Count", rs.getString("Count"));
				jObj.put("Title", clsStaticData.transKeyWord(rs.getString("MONTH").trim(), language));
				jArr.put(jObj);
			}
			if(jObj == null)
			{
				jObj = new JSONObject();
				jObj.put("Title","");
				jObj.put("Count","0");
				jArr.put(jObj);
			}
		} catch (SQLException e) {
			clsStaticData.tra.fatal(e.getMessage(),e);
		} catch (ESException e) {
			// TODO Auto-generated catch block
			clsStaticData.tra.fatal(e.getMessage(),e);
		} finally {
			try {
				if(dbUtil != null)
					DBUtil.close(dbUtil);
				if(dbUtilSys != null)
					DBUtil.close(dbUtilSys);
				if (ps != null) {
					ps.close();
				}
				if (rs != null) {
					rs.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return jArr;
	}
	
	public JSONArray getRecentFilesData(DBUtil dbUtil, String fileStr) throws JSONException, ESException
	{
		String strQuery = "select ";
		String limitOracle = "";
		String creationDate = "";
		String extensionDoc = "";
		JSONArray jFiles = new JSONArray();
		JSONObject FilesJSON = new JSONObject();
		Map<String, Vector<String>> resultFilesMap = new HashMap<String, Vector<String>>();
		
		if(dbUtil.getJDBCDriverInfo().isSqlServer()){
			strQuery += " top 10 ";
			extensionDoc = "REVERSE(SUBSTRING(REVERSE(c.DOCNAME),1,CHARINDEX('.',REVERSE(c.DOCNAME),1)-1)) EXTENSION ";
			creationDate = " ,convert(varchar, CAST(CONCAT(SUBSTRING(CREDATE, 0,5),'/',SUBSTRING(CREDATE, 5,2),'/',SUBSTRING(CREDATE, 7,2),' ',"
					+"SUBSTRING(CREDATE, 9,2),':',SUBSTRING(CREDATE, 11,2),':',SUBSTRING(CREDATE, 13,2),'.',SUBSTRING(CREDATE, 15,3) )AS DATETIME) , 0)";
		}
		else
		{
			limitOracle = " rownum <= 11 ";
			creationDate = " ,TO_CHAR(TO_DATE(SUBSTR(CREDATE,0,14),'yyyymmddHH24MISS'),'dd/mm/yyyy HH:MI:SS AM') CREDATE ";
			extensionDoc = "(SUBSTR(c.DOCNAME, INSTR(c.DOCNAME, '.', -1)+1)) EXTENSION ";
		}
		
		
		if("RecentFiles".equals(fileStr)){
			strQuery += "c.DOCNAME, c.VERSION_MAJ, c.VERSION_MIN, c.VERSION_MDF,  u.FIRSTNAME USERNAME, c.FILESIZE," + extensionDoc + creationDate + ", c.DKEY "
					+ "from csdocs c, csuser u where c.creuser = u.usercode and  c.CREUSER = '" + CurrentESSession.getUserCode() + "' and c.CURRENT_VERSION = 'true' and c.DBNAME = 'DMS' "
					+ " order by c.dkey desc";
			
			if(!dbUtil.getJDBCDriverInfo().isSqlServer()){
				strQuery = " select * from ("+ strQuery +") where " + limitOracle;
			}
			resultFilesMap = SqlTool.selectToMapOfVectors("dPortal", strQuery, resultFilesMap);
			
			for(Entry<String , Vector<String> > object : resultFilesMap.entrySet())
			{
				FilesJSON = new JSONObject();
				FilesJSON.put("DOCNAME", object.getValue().get(0));
				FilesJSON.put("VERSION_MAJ", object.getValue().get(1));
				FilesJSON.put("VERSION_MIN", object.getValue().get(2));
				FilesJSON.put("VERSION_MDF", object.getValue().get(3));
				FilesJSON.put("USERNAME", object.getValue().get(4));
				FilesJSON.put("FILESIZE", object.getValue().get(5));
				FilesJSON.put("EXTENSION", object.getValue().get(6).toLowerCase());
				FilesJSON.put("CREDATE", object.getValue().get(7));
				FilesJSON.put("DKEY", object.getValue().get(8));
				jFiles.put(FilesJSON);
			}
		}
		else
		{
			String dmsSchema = "";
			String opendFIleStr = "";
			String actionDate = "";
			String actionDateOrder = "";
			strQuery = "select ";
			if(dbUtil.getJDBCDriverInfo().isSqlServer()){
				strQuery += " top 10 ";
				dmsSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dmsSchema", "")+".";
				opendFIleStr = " and at.att_uri = CONCAT('getdocs:///DocMapCSDOCS.dPortal/',c.dkey) ";
				actionDate = ",convert(varchar,CAST(CONCAT(SUBSTRING(ACTION_DATE, 9,2),'-',UPPER(SUBSTRING(ACTION_DATE, 5,3)),'-',SUBSTRING(ACTION_DATE, 25,4),' '"
					+ ", SUBSTRING(ACTION_DATE, 11,9))  AS DATETIME) , 0) ACTIONDATE";
				actionDateOrder = " CAST(CONCAT(SUBSTRING(ACTION_DATE, 9,2),'-',UPPER(SUBSTRING(ACTION_DATE, 5,3)),'-',SUBSTRING(ACTION_DATE, 25,4),' ',SUBSTRING(ACTION_DATE, 11,9)) AS DATETIME) ";
			}
			else
			{
				dmsSchema = dbUtil.getDBShema();
				opendFIleStr = " and at.att_uri = 'getdocs:///DocMapCSDOCS.dPortal/'||c.dkey ";
				actionDate = ",TO_CHAR(TO_DATE(SUBSTR(ACTION_DATE, 0, 18),'dd-Mon-yy HH24.MI.SS'),'dd/mm/yyyy HH:MI:SS AM') ACTIONDATE ";
				actionDateOrder = " TO_DATE(SUBSTR(ACTION_DATE, 0, 18),'dd-Mon-yy HH24.MI.SS') ";
			}
			
			strQuery += "c.DOCNAME, c.VERSION_MAJ, c.VERSION_MIN, c.VERSION_MDF,  u.FIRSTNAME USERNAME, c.FILESIZE," + extensionDoc + creationDate + ", c.DKEY "
					+ actionDate + " , at.DKEY AUDITDKEY"
					+ " from "+  dmsSchema +".DMS_AUDITTRAIL at, csdocs c, csuser u where c.creuser = u.usercode  "
					+ " and at.ACTION_NAME = 'openviewer' "
					+ opendFIleStr
					+ " and action_user = " + CurrentESSession.getAttribute("userkey")
					+ " order by " + actionDateOrder + " desc ";
			
			if(!dbUtil.getJDBCDriverInfo().isSqlServer()){
				strQuery = " select * from ("+ strQuery +") where " + limitOracle;
			}
			resultFilesMap = new HashMap<String, Vector<String>>();
			resultFilesMap = SqlTool.selectToMapOfVectors("dPortal", strQuery, resultFilesMap);
			jFiles = new JSONArray();
			for(Entry<String , Vector<String> > object : resultFilesMap.entrySet())
			{
				FilesJSON = new JSONObject();
				FilesJSON.put("DOCNAME", object.getValue().get(0));
				FilesJSON.put("VERSION_MAJ", object.getValue().get(1));
				FilesJSON.put("VERSION_MIN", object.getValue().get(2));
				FilesJSON.put("VERSION_MDF", object.getValue().get(3));
				FilesJSON.put("USERNAME", object.getValue().get(4));
				FilesJSON.put("FILESIZE", object.getValue().get(5));
				FilesJSON.put("EXTENSION", object.getValue().get(6).toLowerCase());
				FilesJSON.put("CREDATE", object.getValue().get(7));
				FilesJSON.put("DKEY", object.getValue().get(8));
				FilesJSON.put("ACTIONDATE", object.getValue().get(9));
				FilesJSON.put("AUDITDKEY", object.getValue().get(10));
				jFiles.put(FilesJSON);
			}
		}
		return jFiles;
	}
}
