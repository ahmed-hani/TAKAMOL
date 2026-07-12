package ects.cls.notifications;


import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.services.CTSCService;




public class CTSNotificationsCenter extends ACTSDBObject
{

	public static final class Table {   
		public static final String TableName    		= "CTS_NOTIFICATIONS_CENTER";
		public static final String DKEY         		= "DKEY";
		public static final String RECORDKEY     		= "RECORDKEY";
		public static final String TABLE_NAME 			= "TABLENAME";
		public static final String CREATEDATE    		= "CREATEDATE";
		public static final String DATE_HIJRI    		= "DATE_HIJRI";
		public static final String NOTIF_TIME    		= "NOTIF_TIME";
		public static final String FOLDER_ID  			= "FOLDER_ID";
		public static final String TRANSFER_ID    		= "TRANSFER_ID";
		public static final String TEXT         		= "TEXT";
		public static final String FROM_USERID     		= "FROM_USERID";
		public static final String DELEGATE_FOR 	    = "DELEGATE_FOR";
		public static final String TO_USERID    		= "TO_USERID";
		public static final String FROM_DEPTID  		= "FROM_DEPTID";
		public static final String TO_DEPTID  		    = "TO_DEPTID";
		public static final String TYPE  		        = "TYPE";
		public static final String IS_READ  		    = "IS_READ";
	}

	public static CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
	
	public CTSNotificationsCenter() throws Exception {
		super(Table.TableName);
	}
	
	public CTSNotificationsCenter(String id) throws Exception {
		super(Table.TableName,id);
	}
	
	public static List<CTSNotificationsCenter> getAllNotifications() throws Exception {
		CTSObjectsFactory<CTSNotificationsCenter> fct = new CTSObjectsFactory<CTSNotificationsCenter>(CTSNotificationsCenter.class, CTSNotificationsCenter.Table.TableName);
		return fct.list("select * from " + CTSNotificationsCenter.Table.TableName);
	}
	
	public static CTSNotificationsCenter getNotificationById(String id) throws Exception {
		CTSObjectsFactory<CTSNotificationsCenter> fct = new CTSObjectsFactory<CTSNotificationsCenter>(CTSNotificationsCenter.class, CTSNotificationsCenter.Table.TableName);
		CTSNotificationsCenter Notification = fct.list("select * from " + CTSNotificationsCenter.Table.TableName + " where " + CTSNotificationsCenter.Table.DKEY + " = '" + id + "'").get(0);
		
		return Notification;
	}

	public static JSONObject saveNotification(String recordKey, String tableName,String type,String transferId,String folderId,String fromUserId,
			String toUserId,String fromDeptId,String toDeptId,String text,String delegeteUserId,DBUtil db) throws Exception {
		        
		        JSONObject	jsonOb = new JSONObject();
		
				Boolean recordInserted = true;
				PreparedStatement  pre  = null;
				ResultSet res = null;
				Calendar cal1 = Calendar.getInstance();
				String dateString = new SimpleDateFormat("dd/MM/yyyy").format(cal1.getTime());
				CTSUtilities.convertDateFormatTime(dateString);
				java.sql.Date actionDate = new java.sql.Date(CTSUtilities.converStringDate(dateString).getTime());
				
				String actionDateHijri = PSDManager.getHijriDate(actionDate, "dd-mm-yyyy");
				DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
				String actionTime = dateFormat.format(cal1.getTime());
				String sql = "insert into "+CTSNotificationsCenter.Table.TableName+" ("+CTSNotificationsCenter.Table.RECORDKEY+","
			+ CTSNotificationsCenter.Table.TABLE_NAME+" , "+CTSNotificationsCenter.Table.TYPE+", "+CTSNotificationsCenter.Table.TRANSFER_ID+","
			+ CTSNotificationsCenter.Table.FOLDER_ID+" , "+CTSNotificationsCenter.Table.FROM_USERID+", "+CTSNotificationsCenter.Table.TO_USERID+","
			+ CTSNotificationsCenter.Table.FROM_DEPTID+" , "+CTSNotificationsCenter.Table.TO_DEPTID+", "+CTSNotificationsCenter.Table.TEXT+","
			+ CTSNotificationsCenter.Table.CREATEDATE+" , "+CTSNotificationsCenter.Table.DATE_HIJRI+", "+CTSNotificationsCenter.Table.NOTIF_TIME+","
			+ CTSNotificationsCenter.Table.DELEGATE_FOR+" , "+CTSNotificationsCenter.Table.IS_READ+ ") "
			+ "values (?,'"+tableName+"','"+type+"',"
						+"?,?,?,?,?"
						+",?,?,TO_DATE('"+actionDate+"', 'yyyy-mm-dd'),"
						+"'"+actionDateHijri+"','"+actionTime+"',"
						+"?,0)";
					
					try {
						System.out.print("QQ: "+sql);
						String generatedColumns[] = { "DKEY" };
						pre = db.getConnection().prepareStatement(sql,generatedColumns); 	
						pre.setString(1, recordKey);
						pre.setString(2, transferId);
						pre.setString(3, folderId);
						pre.setString(4, fromUserId);
						pre.setString(5, toUserId);
						pre.setString(6, fromDeptId);
						pre.setString(7, toDeptId);
						pre.setString(8, text);
						pre.setString(9, delegeteUserId);
						
						
						pre.executeUpdate();
				            res = pre.getGeneratedKeys();
				            if(res != null && res.next()){
				                System.out.println("Generated Notification Id: "+res.getInt(1));
				                jsonOb.put("DKEY", res.getInt(1));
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
					jsonOb.put("recordInserted",recordInserted);
		return jsonOb;
	}

	public static String countNotifications(String userId,DBUtil dbUtil) throws Exception {
		String count = "0";
		ResultSet rs = null;
		String Query = "";
		try{
			if(userId.equalsIgnoreCase(""))
			userId = CurrentCTSPreferences.getCtsUserId();
			String departmentId = CurrentESSession.getAttributeString("ctsDepartmentID", "");
			String cts_user_is_receiver=CurrentESSession.getAttributeString("cts_user_is_receiver", "");
			
			Query = "SELECT COUNT(DKEY) as COUNT FROM " + CTSNotificationsCenter.Table.TableName + " WHERE " 
					+CTSNotificationsCenter.Table.FROM_USERID+"!="+userId+" and ("+CTSNotificationsCenter.Table.TO_USERID+"="+userId
			 		+" or ("+CTSNotificationsCenter.Table.TO_USERID+" is null and "+CTSNotificationsCenter.Table.TO_DEPTID+"="+departmentId+"  and '"+cts_user_is_receiver+"'='true')   ) "
			 		+" and "+CTSNotificationsCenter.Table.IS_READ +"=0"; 
			rs = dbUtil.execQuery(Query);
			while(rs.next())
				count = rs.getString("COUNT");
		}
		catch(Exception e){
			e.printStackTrace();
		}
		finally{
			if(rs!= null)
				rs.close();
		}
		return count;
	}

	public static JSONArray getUserNotifications(String userId) {
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();			
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		
		JSONArray notificationsArr  = new JSONArray();
			ResultSet rs = null;
			DBUtil db  = null;
			PreparedStatement ps = null;
			StringBuffer query = new StringBuffer();
			if(userId.equalsIgnoreCase(""))
			userId = CurrentCTSPreferences.getCtsUserId();
			String departmentId = CurrentESSession.getAttributeString("ctsDepartmentID", "");
			String cts_user_is_receiver=CurrentESSession.getAttributeString("cts_user_is_receiver", "");
			query.append(" SELECT cnc.DKEY,cnc.DATE_HIJRI,cnc.NOTIF_TIME,cnc.TEXT,cnc.TYPE,cnc.TRANSFER_ID,cnc.FOLDER_ID,"
					+ "cu.FIRSTNAME_AR,cu.LASTNAME_AR  ");
			query.append(" FROM "+ CTSNotificationsCenter.Table.TableName+" cnc join " + portalSchema + ".CSUSER cu on cnc.FROM_USERID=cu.DKEY WHERE ");
			query.append(CTSNotificationsCenter.Table.FROM_USERID+"!="+userId+" and ("+CTSNotificationsCenter.Table.TO_USERID+"="+userId 
			 		+" or ("+CTSNotificationsCenter.Table.TO_USERID+" is null and "+CTSNotificationsCenter.Table.TO_DEPTID+"="+departmentId+"  and '"+cts_user_is_receiver+"'='true')   ) "
			 				+ "and "+CTSNotificationsCenter.Table.IS_READ +"=0 order by dkey desc");
			
			
			
		
			try
			{
				db = new DBUtil("CTS");
				ps = db.getConnection().prepareStatement(query.toString());
				rs = ps.executeQuery();
				ResultSetMetaData rsMetaData = rs.getMetaData();
				 int numberOfColumns = rsMetaData.getColumnCount();
				while(rs.next())
				{
					JSONObject obj = new JSONObject();
					 for (int k = 1; k <=numberOfColumns ; k++)
				        {
				          String fieldName = rsMetaData.getColumnName(k);
				          obj.put(fieldName, rs.getString(fieldName));
				        }
					 
					 
						 notificationsArr.put(obj);
				}
				
				
			} catch (SQLException | JSONException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			finally
			{
				DBUtil.closeRS(rs);
				DBUtil.closePrepareStatement(ps);
				DBUtil.close(db);
			}
			return notificationsArr;
			
		
	}


	public static void deleteNotificationofTransfer(String transferIds,DBUtil db) throws Exception {
		int transferId=0;
        if(transferIds!=null && !transferIds.isEmpty()){
        	transferId=Integer.parseInt(transferIds);
          }
		String 	userId = CurrentCTSPreferences.getCtsUserId();
		String departmentId = CurrentESSession.getAttributeString("ctsDepartmentID", "");
		String cts_user_is_receiver=CurrentESSession.getAttributeString("cts_user_is_receiver", "");
			 db.executeUpdate("Update "+CTSNotificationsCenter.Table.TableName+" set "+CTSNotificationsCenter.Table.IS_READ+"=1 where "
			 		+ CTSNotificationsCenter.Table.TRANSFER_ID+"="+transferId +" and "+CTSNotificationsCenter.Table.FROM_USERID+"!="+userId
			 		+" and ("+CTSNotificationsCenter.Table.TO_USERID+"="+userId
			 		+" or ("+CTSNotificationsCenter.Table.TO_USERID+" is null and "+CTSNotificationsCenter.Table.TO_DEPTID+"="+departmentId+"  and '"+cts_user_is_receiver+"'='true')   )");
		
	}
	
}
