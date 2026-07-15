package ects.cls.followup;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

import org.apache.tools.ant.taskdefs.optional.extension.JarLibResolveTask;
import org.json.JSONArray;
import org.json.JSONObject;

import ects.cls.dao.FolderDAO;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.fld.Folder;

public class FollowUp extends ACTSDBObject{
	
	private static final String dPortalDBName = "dPortal";
	private static final String ctsDBName = "CTS";
	
	public static final class Table{
		public static final String TableName = "CTS_FOLLOWUP";
	    public static final String DKEY = "DKEY";
	    public static final String TRANSFER_ID = "TRANSFER_ID";
	    public static final String USER_ID = "USER_ID";
	    public static final String DEPT_ID = "DEPT_ID";
	    public static final String FOLLOWUP_END_DATE = "FOLLOWUP_END_DATE";
	    public static final String FOLLOWUP_END_DATE_HIJRI = "FOLLOWUP_END_DATE_HIJRI";
	    public static final String FOLLOWUP_FINISH_DATE = "FOLLOWUP_FINISH_DATE";
	    public static final String FOLLOWUP_FINISH_DATE_HIJRI = "FOLLOWUP_FINISH_DATE_HIJRI";
	    public static final String IS_NEW = "IS_NEW";
	    
	}
	
	public FollowUp() throws Exception{
	    super("CTS_FOLLOWUP");
	}
	
	public void InsertFollowUp(String parentTransferIds) {
		
		new Thread(new Runnable() {
			@Override
			public void run() {
					
					DBUtil db = null;
				try {
					 int parentTransferId=0;
		                if(parentTransferIds!=null && !parentTransferIds.isEmpty()){
		                	parentTransferId=Integer.parseInt(parentTransferIds);
		                  }
					db = new DBUtil("CTS");
					FolderDAO folderDao = new FolderDAO(db);
					CTSObjectsFactory<Transfer> fct = new CTSObjectsFactory(Transfer.class, "CTS_TRANSFER");
					List<Transfer> transferList =  fct.list("select * from CTS_TRANSFER where PARENT_TRANSFER=" + parentTransferId + " and TRANSFER_FOLLOWUP = '1' order by " + "DKEY");
				    for (int i = 0; i < transferList.size(); i++){
				    	Transfer transfer = (Transfer)transferList.get(i);
				    	String transferId = transfer.getStringAttribute("DKEY", "");
				    	String dueDate = transfer.getStringAttribute("DUEDATE", "");
				    	String deptId = transfer.getStringAttribute("TRANSFER_FROM_DEPT_ID", "");
				    	String userId = transfer.getStringAttribute("TRANSFER_FROM_ID", "");
				    	
				    	FollowUp fu = new FollowUp();
						java.sql.Date followUpEndDate= new java.sql.Date(CTSUtilities.converStringDate(dueDate).getTime());
						String followUpEndDateHijri = PSDManager.getHijriDate(followUpEndDate, "dd-mm-yyyy");
						
						fu.setAttribute(FollowUp.Table.TRANSFER_ID , transferId);
						fu.setAttribute(FollowUp.Table.USER_ID , userId);		    	
						fu.setAttribute(FollowUp.Table.DEPT_ID , deptId);
						fu.setAttribute(FollowUp.Table.FOLLOWUP_END_DATE , followUpEndDate);
						fu.setAttribute(FollowUp.Table.FOLLOWUP_END_DATE_HIJRI , followUpEndDateHijri);
						fu.setAttribute(FollowUp.Table.IS_NEW , "true");
						fu.save();
			        }
					fct = new CTSObjectsFactory(Transfer.class, "CTS_TRANSFER");
				    transferList =  fct.list("select * from CTS_TRANSFER "
				    		+ "where PARENT_TRANSFER=" + parentTransferId + " "
				    		+ "order by DKEY");
				    for (int i = 0; i < transferList.size(); i++){
				    	Transfer transfer = (Transfer)transferList.get(i);
				    	String transferId = transfer.getStringAttribute("DKEY", "");
				    	String folderId = transfer.getStringAttribute("FOLDER_ID", "");
				    	String dueDate = transfer.getStringAttribute("DUEDATE", "");
				    	String transferPriority = transfer.getStringAttribute("TRANSFER_PRIORITY", "");
				    	String transferFromDeptId = transfer.getStringAttribute("TRANSFER_FROM_DEPT_ID", "");
				    	String transferToDeptId = transfer.getStringAttribute("TRANSFER_TO_DEPT_ID", "");
				    	HashMap<String, Object> cls = new HashMap<>();
				    	folderDao.getFolderDetails(cls, Integer.valueOf(folderId));
//				    	Folder folder = new Folder(folderId);
				    	
				    	String privacy = (String) cls.get("PRIVACY") ;//folder.getStringAttribute("PRIVACY");
				    	String correspondenceType = (String) cls.get("TYPE");
				    	String source = (String) cls.get("SOURCE");
				    	JSONArray followUpRules = new JSONArray();
				    	followUpRules = new FollowUpRules().getOutputByFollowUpRules(transferFromDeptId, transferToDeptId, privacy, transferPriority, parentTransferId, correspondenceType, source);
				    	for(int j=0; j< followUpRules.length(); j++) {
				    		JSONObject followUpRule = new JSONObject();
				    		followUpRule = followUpRules.getJSONObject(j);
				    		FollowUp fu = new FollowUp();
							java.sql.Date followUpEndDate= new java.sql.Date(CTSUtilities.converStringDate(dueDate).getTime());
							String followUpEndDateHijri = PSDManager.getHijriDate(followUpEndDate, "dd-mm-yyyy");
							
							fu.setAttribute(FollowUp.Table.TRANSFER_ID , transferId);
		//					fu.setAttribute(FollowUp.Table.USER_ID , followUpRule.get("UserId"));		    	
							fu.setAttribute(FollowUp.Table.DEPT_ID , followUpRule.get("DeptId"));
							fu.setAttribute(FollowUp.Table.FOLLOWUP_END_DATE , followUpEndDate.toString());
							fu.setAttribute(FollowUp.Table.FOLLOWUP_END_DATE_HIJRI , followUpEndDateHijri);
							fu.setAttribute(FollowUp.Table.IS_NEW , "true");
							fu.save();
							transfer.setAttribute("TRANSFER_FOLLOWUP", "1");
							transfer.save();
				    	}
			        }
				} 
				catch (Exception e) {
					e.printStackTrace();
				}
				finally
				{
					DBUtil.close(db);
				}
		
			}
		}).start();
	}
	
	public void changeFollowUpEndDate(String transferIds, String endDate,DBUtil db)throws Exception{
		 int transferId=0;
         if(transferIds!=null && !transferIds.isEmpty()){
        	 transferId=Integer.parseInt(transferIds);
           }
		java.util.Date date= new SimpleDateFormat("dd-MM-yyyy").parse(endDate);  
		java.sql.Date followUpEndDate = new java.sql.Date(date.getTime());
		String endDateHijri = PSDManager.getHijriDate(followUpEndDate, "dd-mm-yyyy");
		db.executeUpdate("update cts_followup set FOLLOWUP_END_DATE = TO_DATE('"+followUpEndDate+"', 'yyyy-MM-dd'), "
        		+ "FOLLOWUP_END_DATE_HIJRI = '"+endDateHijri+"' where transfer_id = '"+transferId+"'");
		db.executeUpdate("update cts_transfer set duedate = TO_DATE('"+followUpEndDate+"', 'yyyy-MM-dd'), "
        		+ "duedate_hijri  = '"+endDateHijri+"' where dkey = '"+transferId+"'");
	}
	
	
	public void closeFollowUp(String transferIds,DBUtil db)throws Exception{
		int transferId=0;
        if(transferIds!=null && !transferIds.isEmpty()){
       	 transferId=Integer.parseInt(transferIds);
          }
    	Calendar cal1 = Calendar.getInstance();
		String dateString = new SimpleDateFormat("dd/MM/yyyy").format(cal1.getTime());
		CTSUtilities.convertDateFormatTime(dateString);
		java.sql.Date followUpFinishDate = new java.sql.Date(CTSUtilities.converStringDate(dateString).getTime());
		String followUpFinishDateHijri = PSDManager.getHijriDate(followUpFinishDate, "dd-mm-yyyy");
		db.executeUpdate("update cts_followup set FOLLOWUP_FINISH_DATE = TO_DATE('"+followUpFinishDate+"', 'yyyy-MM-dd'), "
        		+ "FOLLOWUP_FINISH_DATE_HIJRI = '"+followUpFinishDateHijri+"' where transfer_id = '"+transferId+"'");
	}
	

	
	public void openFollowUp(String transferIds,DBUtil db)throws Exception{
		int transferId=0;
        if(transferIds!=null && !transferIds.isEmpty()){
       	 transferId=Integer.parseInt(transferIds);
          }
		db.executeUpdate("update cts_followup set FOLLOWUP_FINISH_DATE = null, "
        		+ "FOLLOWUP_FINISH_DATE_HIJRI = null where transfer_id = '"+transferId+"'");
	}

	public void updateFollowUpExtensionRequest(String transferIds, String extensionRequest,DBUtil db)throws Exception{
		int transferId=0;
        if(transferIds!=null && !transferIds.isEmpty()){
       	 transferId=Integer.parseInt(transferIds);
          }
		db.executeUpdate( "update cts_followup set EXTENSION_REQUEST = '"+extensionRequest+"' where transfer_id = '"+transferId+"'");
	}
	public void updateFollowUpStatementRequest(String transferIds, String statementRequest,DBUtil db)throws Exception{
    
		int transferId=0;
        if(transferIds!=null && !transferIds.isEmpty()){
       	 transferId=Integer.parseInt(transferIds);
          }
		db.executeUpdate( "update cts_followup set STATEMENT_REQUEST = '"+statementRequest+"' where transfer_id = '"+transferId+"'");

	
	}
	public void updateFollowUpFinishRequest(String transferIds, String finishRequest,DBUtil db)throws Exception{
		int transferId=0;
        if(transferIds!=null && !transferIds.isEmpty()){
       	 transferId=Integer.parseInt(transferIds);
          }
		db.executeUpdate("update cts_followup set FINISH_REQUEST = '"+finishRequest+"' where transfer_id = '"+transferId+"'");
	}
}
