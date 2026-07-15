package ects.cls.followup;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import org.codehaus.jettison.json.JSONException;
import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.constants.CtsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.search.sql.ESASQL;
import es.cls.core.session.CurrentESSession;
import es.cls.core.template.Template;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;

public class FollowUpHistory {
	int dkey;
	String transferId;
	String actionKeyword;
	int actionId;
	String comment;
	String fromUsercode;
	String toUsercode;
	String delegateFor;
	String fuCloseReason;
	Date actionDate;
	String actionDateHijri;
	String actionTime;
	
	public FollowUpHistory(String transferId, String actionKeyword, String comment, String fromUsercode, String toUsercode,
			String delegateFor, String fuCloseReason,DBUtil db) {
		super();
		this.transferId = transferId;
		this.actionKeyword = actionKeyword;
		String actionIdd="0";
		ResultSet rs = null;
		try{
			
			String sql ="SELECT DKEY  FROM  CTS_FOLLOWUP_ACTION_LKP WHERE ACTION_KEYWORD = '" + this.actionKeyword + "'";
			rs = db.execQuery(sql);
			while (rs.next()) {
				actionIdd=rs.getString("DKEY");
			}
			DBUtil.closeRS(rs);
		}	catch (Exception e) {
			e.printStackTrace();
		}finally {
			if(rs!=null)
			DBUtil.closeRS(rs);
		}
		
	
		this.actionId = Integer.parseInt(actionIdd);
		this.comment = comment;
		this.fromUsercode = fromUsercode;
		this.toUsercode = toUsercode;
		this.delegateFor = delegateFor;//.equals("0")? "" : delegateFor;
		this.fuCloseReason = fuCloseReason;
		Calendar cal1 = Calendar.getInstance();
		String dateString = new SimpleDateFormat("dd/MM/yyyy").format(cal1.getTime());
		CTSUtilities.convertDateFormatTime(dateString);
		java.sql.Date actionDate = new java.sql.Date(CTSUtilities.converStringDate(dateString).getTime());
		this.actionDate = actionDate;
		this.actionDateHijri = PSDManager.getHijriDate(actionDate, "dd-mm-yyyy");
		DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
		this.actionTime = dateFormat.format(cal1.getTime());
		
	
	}
	
	public FollowUpHistory(String transferId) {
		super();
		this.transferId = transferId;
	}
	
	public org.codehaus.jettison.json.JSONObject insertFollowUpHistory(DBUtil db) {
		org.codehaus.jettison.json.JSONObject obj=new org.codehaus.jettison.json.JSONObject();
		Boolean recordInserted = true;
		PreparedStatement  pre  = null;
		ResultSet res = null;
		String sql = "insert into CTS_FOLLOWUP_HISTORY (FU_ACTION_ID, TRANSFER_ID, ACTION_COMMENT, FROM_USERCODE, TO_USERCODE, DELEGATE_FOR, FU_CLOSE_REASON, ACTION_DATE, ACTION_DATE_HIJRI, ACTION_TIME) "
				+ "values ("+this.actionId+",?,?,'"
				+this.fromUsercode+"','"+this.toUsercode+"','"+this.delegateFor+"','"+this.fuCloseReason+"',TO_DATE('"+this.actionDate+"', 'yyyy-mm-dd'),'"
				+this.actionDateHijri+"','"+this.actionTime+"')";
		try {
		
			String generatedColumns[] = { "DKEY" };
			pre = db.getConnection().prepareStatement(sql,generatedColumns); 	
			pre.setString(1, this.transferId);
			pre.setString(2, this.comment);
			pre.executeUpdate();
	            res = pre.getGeneratedKeys();
	            if(res != null && res.next()){
	                System.out.println("Generated Emp Id: "+res.getInt(1));
	            	obj.put("DKEY", ""+res.getInt(1));
	            }
			
		}catch (Exception e) {
			recordInserted = false;
			e.printStackTrace();
		}finally{ 
			if(res != null)
				DBUtil.closeRS(res);
        if(pre != null)
        	DBUtil.closePrepareStatement(pre);
			
			
		}
		try {
			obj.put("recordInserted", recordInserted);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return obj;
	}
	
	public JSONArray getFollowUpHistory(String nodeId) {
		JSONArray historyArray = new JSONArray();
		String currUserId = CurrentCTSPreferences.getCtsUserId();
		String dbName;
		ResultSet rs = null;
		DBUtil db  = null;
		try {
			dbName = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_DBNAME);
			String tableName = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_TABLE_NAME);Template tmp = new Template();
			if(tableName.contains("$")) {
	    		tableName = tmp.fillParamsSession(tableName);
			}
			TableDesc tdesc = new TableDesc(dbName, tableName);
			String filter = ESASQL.getFilteredSQLQuery(null,
	  	    			tdesc.getDBName(),
	  	                tdesc.getTableName(),
	  	                String.format("select * from %s", tdesc.getDBTable(), tdesc.getDBTable()),
	  	                null,
	  	                null);
			if(filter.contains("where"))
			{
				filter += " and TRANSFER_ID = '"+this.transferId+"'";
			}
			else
			{
				filter += " where TRANSFER_ID = '"+this.transferId+"'";
			}
			db = new DBUtil("CTS");
			rs = db.execQuery(filter);
			if(rs.next()){
				String sqlQuery = "SELECT * FROM CTS_FOLLOWUP_HISTORY_VIEW WHERE TRANSFER_ID = '"+this.transferId+"' "
						+ "order by ACTION_DATE DESC, TO_DATE(ACTION_TIME, 'hh24:MI:SS') DESC";
				
				rs = db.execQuery(sqlQuery);
				while(rs.next()){
					JSONObject historyObject = new JSONObject();
					if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {						
						historyObject.put("Action", rs.getString("ACTION_NAME_AR"));
					}else {				
						historyObject.put("Action", rs.getString("ACTION_NAME_EN"));
					}
					historyObject.put("ActionFrom", rs.getString("FROM_USER"));
					historyObject.put("ActionDate", rs.getString("ACTION_DATE"));
					historyObject.put("ActionDateHijri", rs.getString("ACTION_DATE_HIJRI"));
					historyObject.put("ActionComment", rs.getString("ACTION_COMMENT"));
					historyObject.put("ActionTime", rs.getString("ACTION_TIME"));
					historyObject.put("ActionIcon", rs.getString("ACTION_ICON"));
					historyObject.put("ActionColor", rs.getString("ACTION_COLOR"));
					if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar")) {						
						historyObject.put("CloseReason", rs.getString("CLOSE_REASON_AR"));
					}else {				
						historyObject.put("CloseReason", rs.getString("CLOSE_REASON_EN"));
					}
					historyArray.put(historyObject);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return historyArray;
	}
}
