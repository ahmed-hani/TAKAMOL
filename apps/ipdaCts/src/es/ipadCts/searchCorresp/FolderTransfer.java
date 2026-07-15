package es.ipadCts.searchCorresp;

import java.sql.ResultSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.json.JSONArray;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.coreext.definitions.DBObject;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.RoleOrg;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.services.CTSCService;

public class FolderTransfer  extends ACTSDBObject 
{
	public static final class Table 
	{
		public static final String TableName 			= "CTS_FOLDER_TRANSFER";
		public static final String FOLDERCODE 			= "FOLDER_ID";
		public static final String REFERENCE_NUMBER 	= "REFERENCE_NUMBER";
		public static final String LABEL 				= "LABEL";
		public static final String SERVICE_TYPE 		= "SERVICE_TYPE";
		public static final String NOTE 		        = "NOTE";
		public static final String DATECRE 				= "CREATION_DATE";
		public static final String TYPE 				= "TYPE";
		public static final String STATUS		 		= "STATUS";
		public static final String CREATED_BY		 	= "CREATED_BY";
		public static final String TARGET 				= "TARGET";
		public static final String PRIVACY   			= "PRIVACY";
		public static final String PRIORITY   			= "PRIORITY";
		public static final String RECEIVE_DATE   		= "RECEIVE_DATE";
		public static final String SOURCE   		    = "SOURCE";
		public static final String FOLDER_DUEDATE       = "FOLDER_DUEDATE";
		public static final String TRASNFERCODE 	    = "TRANSFER_ID";
		public static final String TRANSFER_FROM 		= "TRANSFER_FROM";
		public static final String TRANSFER_FROM_DEPT   = "TRANSFER_FROM_DEPT";
		public static final String TRANSFER_TO 			= "TRANSFER_TO";
		public static final String TRANSFER_TO_DEPT 	= "TRANSFER_TO_DEPT";
		public static final String TRANSFER_NOTE 		= "TRANSFER_NOTE";
		public static final String TRANSFER_DATE 		= "TRANSFER_DATE";
		public static final String TRANSFER_TIME		= "TRANSFER_TIME";
		public static final String TRANSFER_SUBJECT 	= "TRANSFER_SUBJECT";
		public static final String TRANSFER_STATUS 	    = "TRANSFER_STATUS";
		public static final String TRANSFER_TYPE 		= "TRANSFER_TYPE";
		public static final String TRANSFER_PURPOSE 	= "TRANSFER_PURPOSE";
		public static final String DUEDATE 		        = "DUEDATE";
		public static final String TRANSFER_PRIORITY    = "TRANSFER_PRIORITY";
		public static final String TRANSFER_FOLLOWUP    = "TRANSFER_FOLLOWUP";
		public static final String DELEGATE_FOR    		= "DELEGATE_FOR";
		public static final String SOURCE_NAME    		= "SOURCE_NAME";
		public static final String TARGET_NAME    		= "TARGET_NAME";
		public static final String IS_NEW    			= "IS_NEW";
		public static final String CLOSEDBY_ID 			= "CLOSEDBY_ID";
		public static final String LOCKEDBY_ID 		    = "LOCKEDBY_ID";
		public static final String Position             = "POSITION";
		//bea - these fields are used in old ctsvip
		public static final String TRANSFER_RECIPIENT_AR = "TRANSFER_RECIPIENT_AR";
		public static final String TRANSFER_RECIPIENT_EN = "TRANSFER_RECIPIENT_EN";
		public static final String DocCount             = "DOCCOUNT";
		// mfd - public comment
		public static final String TRANSFER_PUBLIC_COMMENT             = "TRANSFER_PUBLIC_COMMENT";
	}

	public FolderTransfer() throws Exception
	{
		super(Table.TableName);
	} 
	
	/*MHA*/
	public FolderTransfer getFolderTransferFromTrans(String transferId) throws Exception
	{
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		ObjectList<FolderTransfer> foldTransfer = fct.list("SELECT * FROM " + FolderTransfer.Table.TableName + " WHERE " + FolderTransfer.Table.TRASNFERCODE + " = " + transferId);
		FolderTransfer record = foldTransfer.get(0);
		return record;
	}

/*	MHA
	public Transfer getTransferFromFolderTransfer() throws Exception
	{
		getStringAttribute(FolderTransfer.Table.TRASNFERCODE, "");
	}*/
	
	public FolderTransfer getFolderTransferFromDoc(String folderId) throws Exception
	{
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		ObjectList<FolderTransfer> foldTransfer = fct.list("SELECT * FROM " + FolderTransfer.Table.TableName + " WHERE " + FolderTransfer.Table.FOLDERCODE + " = " + folderId);
		FolderTransfer record = foldTransfer.get(0);
		return record;
	}
	
	//daf
	public FolderTransfer getFolderTransferFromDocId(String folderId) throws Exception
	{
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		ObjectList<FolderTransfer> foldTransfer = fct.list("SELECT * FROM " + FolderTransfer.Table.TableName + " WHERE " + FolderTransfer.Table.FOLDERCODE + " = " + folderId + " AND " + FolderTransfer.Table.TRANSFER_STATUS + " != 'Created' ");
		FolderTransfer record = foldTransfer.get(0);
		return record;
	}
	
	//daf
	public FolderTransfer getFolderTransferFromDocIdWithCreated(String folderId) throws Exception
	{
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		ObjectList<FolderTransfer> foldTransfer = fct.list("SELECT * FROM " + FolderTransfer.Table.TableName + " WHERE " + FolderTransfer.Table.FOLDERCODE + " = " + folderId );
		FolderTransfer record = foldTransfer.get(0);
		return record;
	}
	//daf
	public FolderTransfer getLatestFolderTransferFromDocId(String folderId) throws Exception
	{
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		ObjectList<FolderTransfer> foldTransfer = fct.list("SELECT * FROM " + FolderTransfer.Table.TableName + " WHERE " + FolderTransfer.Table.FOLDERCODE + " = " + folderId + " order by " + FolderTransfer.Table.TRASNFERCODE + " desc ");
		FolderTransfer record = foldTransfer.get(0);
		return record;
	}
	
	public List<FolderTransfer> getFolderTransfersFromDoc(String folderId) throws Exception
	{
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		List<FolderTransfer> foldTransfer = fct.list("SELECT * FROM " + FolderTransfer.Table.TableName + " WHERE " + FolderTransfer.Table.FOLDERCODE + " = " + folderId);
		
		return foldTransfer;
	}
	
	public ObjectList<FolderTransfer> getInboxNodeRecords(String filter)
	{
		ObjectList<FolderTransfer> objList = null;
		try 
		{
			CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
			objList =  fct.list("SELECT * FROM " + FolderTransfer.Table.TableName + " WHERE  "+filter + " order by " + FolderTransfer.Table.TRASNFERCODE + " desc ");
		} 
		catch (Exception e) 
		{
			e.printStackTrace();
		}
		return objList;
		
	}
	
		public ObjectList<FolderTransfer> getInboxNodeRecordsWithPaging(String filter,String From,String To)
	{
		ObjectList<FolderTransfer> objList = null;
		try 
		{
			CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
			String selectQuery="SELECT * FROM " + FolderTransfer.Table.TableName + " WHERE  "+filter +"order by "+FolderTransfer.Table.FOLDERCODE+" desc";
			String pagingQuery= "SELECT A.* FROM ";
			pagingQuery +=" ( ";
			pagingQuery +="select ROW_NUMBER() OVER (ORDER BY FOLDER_ID desc) rnum, ";
			
			//bea - old CTVIP issue in query >
			//pagingQuery +=" * FROM "+ FolderTransfer.Table.TableName;
			pagingQuery +=" f.* FROM "+ FolderTransfer.Table.TableName + " f ";
			//bea - end of issue <
			
			pagingQuery +=" WHERE "+filter ;
			pagingQuery +=" ) A where rnum <= "+To+" AND rnum >= "+From;
			//String pagingQuery="select * from ( select rownum rnum, a.* from ("+selectQuery
			//+") a where rownum <= "+To+" ) where rnum >= "+From;
			objList =  fct.list(pagingQuery);

		} 
		catch (Exception e) 
		{
			e.printStackTrace();
		}
		return objList;
		
	}
	
	public String getInboxNodeRecordsCount(String filter)
	{
		ObjectList<FolderTransfer> objList = null;
		try 
		{

			CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
			objList =  fct.list("SELECT count(*) as COUNT FROM " + FolderTransfer.Table.TableName + " WHERE  "+filter);
			
			
		} 
		catch (Exception e) 
		{
			e.printStackTrace();
		}
		return objList.get(0).getStringAttribute("COUNT", "");
		
	}
	public ObjectList<FolderTransfer> getSearchTransferListString (String sUserCode,String criteria) throws Exception  // used for tablet
	{
		String sqlQuery = null;
		StringBuffer strBufRoles = new StringBuffer();
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		ObjectList<RoleOrg> departments = CurrentCTSPreferences.getUserReceiverDepartements(sUserCode);
		for(int i =0;i<departments.size();i++)
		{
			strBufRoles.append("'");
			strBufRoles.append(departments.get(i).getRoleName().toString());
			strBufRoles.append("'");
			if(i!=departments.size()-1)
			{
				strBufRoles.append(",");
			}
		}
		sqlQuery  = "select *";
		sqlQuery += " from "+FolderTransfer.Table.TableName;
		sqlQuery +=" WHERE " + FolderTransfer.Table.TRANSFER_STATUS+" = 'Inbox' and ("+FolderTransfer.Table.TRANSFER_TO+" = '"+sUserCode+"' or "+FolderTransfer.Table.TRANSFER_TO_DEPT+" in("+strBufRoles.toString()+"))";
		sqlQuery +="and (LOWER("+FolderTransfer.Table.REFERENCE_NUMBER +") like'%"+criteria+"%' or LOWER("+FolderTransfer.Table.LABEL+") like '%"+criteria+"%' or LOWER("+ FolderTransfer.Table.TRANSFER_FROM+") like '%"+criteria+"%'or LOWER("+ FolderTransfer.Table.TRANSFER_SUBJECT+") like '%"+criteria +"%')" ; 
		return fct.list(sqlQuery); 
	}
	public ObjectList<FolderTransfer> getFolderTransferList(String inboxItemsName, String sUserCode,String index,String pageSize) throws Exception  // used for tablet
    {
		   StringBuffer strBufRoles = new StringBuffer();
           CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
           ObjectList<RoleOrg> departments = CurrentCTSPreferences.getUserReceiverDepartements(sUserCode);
           for(int i =0;i<departments.size();i++)
           {
        	   strBufRoles.append("'");
        	   strBufRoles.append(departments.get(i).getRoleName().toString());
        	   strBufRoles.append("'");
        	   if(i!=departments.size()-1)
        	   {
        		   strBufRoles.append(",");
        	   }
           }
           int intIndex = Integer.parseInt(index);
           int intPageSize = Integer.parseInt(pageSize);
           intPageSize = intIndex+intPageSize;
           intIndex++;
           if(intPageSize ==0)
           {
        	   intPageSize++;
           }
           return fct.list("SELECT * FROM  (select rownum as rn,"+FolderTransfer.Table.TRANSFER_TYPE+","+FolderTransfer.Table.FOLDERCODE+","+FolderTransfer.Table.TRASNFERCODE+","+FolderTransfer.Table.LABEL+","+FolderTransfer.Table.TRANSFER_SUBJECT+","+FolderTransfer.Table.TRANSFER_FROM+","+FolderTransfer.Table.REFERENCE_NUMBER+" from " + FolderTransfer.Table.TableName + " WHERE " + FolderTransfer.Table.TYPE + " = '"+inboxItemsName+"' and "+FolderTransfer.Table.TRANSFER_STATUS+" = 'Inbox' and ((("+FolderTransfer.Table.TRANSFER_TO+" = '"+sUserCode+"' and COALESCE(privacy,'0') <	= '"+CurrentCTSPreferences.getMaxUserPrivacy(sUserCode)+"')) or ("+CurrentCTSPreferences.getUserDepartmentPrivacy(sUserCode,null)+") )order by rownum,"+FolderTransfer.Table.REFERENCE_NUMBER+" desc ) where rn between "+intIndex+" and "+intPageSize);
    }
	public ObjectList<FolderTransfer> getFolderTransferList(String sUserCode) throws Exception 
	{
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		return fct.list("SELECT * FROM " + FolderTransfer.Table.TableName + " WHERE  "+FolderTransfer.Table.TRANSFER_TO+" = '"+sUserCode+"'    ");
	}
	
	public ObjectList<FolderTransfer> getFolderTransferListByStructure(String structure) throws Exception 
	{
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		return fct.list("SELECT * FROM " + FolderTransfer.Table.TableName + " WHERE  "+FolderTransfer.Table.TRANSFER_TO_DEPT+" = '"+structure+"'    ");
	}
	public int getFolderTransferCnt() throws Exception
	{
		DBUtil db 	 		  = null;
		ResultSet rs 		  = null;
		CTSCService service = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
		String dbname 		  = service.getDBName();
		int result			  = 0;
		try 
		{
			db 		   = new DBUtil(dbname);
			String sql = "SELECT COUNT(1) cnt FROM " + Table.TableName;
			rs 		   = db.execQuery(sql);
            while (rs.next ())
            {
            	result = rs.getInt("cnt");
            }
		} 
		catch (Exception e) 
		{
			e.printStackTrace();
		} 
		finally 
		{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return result;
	}
	
	

	public ObjectList<FolderTransfer> getAttchmentsList(String docId) throws Exception
	{
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		return fct.list("SELECT * FROM " + FolderTransfer.Table.TableName + " WHERE " + FolderTransfer.Table.FOLDERCODE + "=" + docId);
	}

	public ObjectList<FolderTransfer> getSearchCorrespondences(String referenceNumber,  String subject, String txtStartDate, String txtEndDate) throws Exception
	{
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		return fct.list("SELECT * FROM  "+ FolderTransfer.Table.TableName + " WHERE " + FolderTransfer.Table.REFERENCE_NUMBER +
				" LIKE '" + referenceNumber +'%'+"'" + " OR " + FolderTransfer.Table.NOTE + 
				" LIKE '" + subject +'%'+"'" + " OR " + FolderTransfer.Table.DATECRE + 
				" BETWEEN '" + txtStartDate +"'" + " AND '" + txtEndDate +"'");
		
	}
	
	public ObjectList<FolderTransfer> getFolderTransferList() throws Exception 
	{
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		return fct.list("SELECT * FROM " + FolderTransfer.Table.TableName);
	}
	
	public ObjectList<FolderTransfer> getCorreRecord(String refNum) throws Exception
	{
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		return fct.list("select f.FOLDER_ID, max(f.TRANSFER_ID) TRANSFER_ID from "+ FolderTransfer.Table.TableName + " f where f.REFERENCE_NUMBER='"+refNum+"' and (f.TRANSFER_TO='"+CurrentCTSPreferences.getCtsUser()+"' or f.TRANSFER_TO_DEPT='"+CurrentCTSPreferences.getUserDepartement()+"') group by f.FOLDER_ID");
	}
	
	public ObjectList<FolderTransfer> getCorresInfo(String linkedFolder) throws Exception
	{
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		return fct.list("select f.FOLDER_ID, max(f.TRANSFER_ID) TRANSFER_ID from "+ FolderTransfer.Table.TableName + " f where f.FOLDER_ID='"+linkedFolder+"' and (f.TRANSFER_TO='"+CurrentCTSPreferences.getCtsUser()+"' or f.TRANSFER_TO_DEPT='"+CurrentCTSPreferences.getUserDepartement()+"') group by f.FOLDER_ID");
	}
	
	public void changeFollowUp(String folderId, String transferId , String number) throws Exception
	{
		DBUtil db 	 		  = null;
		CTSCService service = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
		String dbname 		  = service.getDBName();
		try 
		{
			db 		   = new DBUtil(dbname);
			String sql = "UPDATE " + FolderTransfer.Table.TableName + " set " + FolderTransfer.Table.TRANSFER_FOLLOWUP + " = " + number +" Where " + FolderTransfer.Table.FOLDERCODE + " = " + folderId + " and " + FolderTransfer.Table.TRASNFERCODE + " = " + transferId  ;
			db.execQuery(sql);
			 
		} 
		catch (Exception e) 
		{
			e.printStackTrace();
		} 
		finally 
		{
			DBUtil.close(db);
		}
	}
	
	public JSONArray getTasks() throws Exception
	{
		JSONArray arr 		   = new JSONArray();
		DBUtil db 	 		   = null;
		ResultSet rs 		   = null;
		CTSCService service  = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
		StringBuffer strB	   = new StringBuffer();
		String dbname 		   = service.getDBName();
		String ctsUser		   = CurrentESSession.getAttributeString(CurrentCTSPreferences.P_CTSACTIVEUSER, CurrentESSession.getUserCode());
		String userDepartments = CurrentCTSPreferences.getUserDepartments();
		
		String userDepartment  = CurrentESSession.getAttributeString(CurrentCTSPreferences.P_CTSDEPARTMENT, "");
		String userPrivacy     = CurrentESSession.getAttributeString(CurrentCTSPreferences.P_USERPRIVACYLEVEL, "");

		try 
		{
			db 		   = new DBUtil(dbname);
			if(db.getJDBCDriverInfo().isSqlServer())
			{
				strB.append("select * from (")
			    .append(" select * from (select 0 ord,'NoDates' groupName, r.* from cts_folder_transfer r where DUEDATE is null) as a")
				.append(" union all")
				.append(" (select 1 ord, 'today' groupName, r.* from cts_folder_transfer r	where DUEDATE <= GETDATE())")
				.append(" union all")
				.append(" (select 2 ord,'tomorrow' groupName, r.* from cts_folder_transfer r where DUEDATE between GETDATE() and (GETDATE() + 1))")
				.append(" union all")
				.append(" (select 3 ord,'thisWeek' groupName, r.* from cts_folder_transfer r where CONVERT(nvarchar(20),DATEPART(wk,DUEDATE)) = CONVERT(nvarchar(20),DATEPART(wk,GETDATE())) and CONVERT(nvarchar(20),DATEPART(yyyy,DUEDATE))= CONVERT(nvarchar(20),DATEPART(yyyy,GETDATE())) and r.Folder_id not in (select Folder_id from cts_folder_transfer where (DUEDATE <= GETDATE()) or (DUEDATE between GETDATE() and (GETDATE() + 1))))")
				.append(" union all")
				.append(" (select 4 ord,'nextWeek' groupName, r.* from cts_folder_transfer r where CONVERT(nvarchar(20),DATEPART(wk,DUEDATE)) = CONVERT(nvarchar(20),DATEPART(wk,GETDATE())+1) and CONVERT(nvarchar(20),DATEPART(yyyy,DUEDATE)) = CONVERT(nvarchar(20),DATEPART(yyyy,GETDATE())))")
				.append(" union all")
				.append(" (select 5 ord,'thisMonth' groupName, r.* from cts_folder_transfer r where CONVERT(nvarchar(20),DATEPART(mm,DUEDATE)) = CONVERT(nvarchar(20),DATEPART(mm,GETDATE())) and CONVERT(nvarchar(20),DATEPART(yyyy,DUEDATE))  = CONVERT(nvarchar(20),DATEPART(yyyy,GETDATE())) and DUEDATE > ( select max(DUEDATE) from cts_folder_transfer r where CONVERT(nvarchar(20),DATEPART(wk,DUEDATE)) = CONVERT(nvarchar(20),DATEPART(wk,GETDATE())+1) and CONVERT(nvarchar(20),DATEPART(yyyy,DUEDATE)) = CONVERT(nvarchar(20),DATEPART(yyyy,GETDATE()))))")
				.append(" union all")
				.append(" (select 6 ord,'nextMonth' groupName, r.* from cts_folder_transfer r where CONVERT(nvarchar(20),DATEPART(mm,DUEDATE)) = CONVERT(nvarchar(20),DATEPART(mm,GETDATE())+1) and CONVERT(nvarchar(20),DATEPART(yyyy,DUEDATE)) = CONVERT(nvarchar(20),DATEPART(yyyy,GETDATE())))")
				.append(" union all")
				.append(" (select 7 ord,'later' groupName, r.* from cts_folder_transfer r where CONVERT(nvarchar(20),DATEPART(mm,DUEDATE)) > CONVERT(nvarchar(20),DATEPART(mm,GETDATE())+1) and CONVERT(nvarchar(20),DATEPART(yyyy,DUEDATE)) >= CONVERT(nvarchar(20),DATEPART(yyyy,GETDATE())))")
			    .append(" ) as b where (( TRANSFER_STATUS = 'Received' and (TRANSFER_TO = '"+ctsUser +"' or TRANSFER_TO_DEPT in ("+ userDepartments +")) and COALESCE(privacy,0) <= '"+userPrivacy+"' and transfer_followup = 1)")
			    .append(" or ( TRANSFER_STATUS = 'Hold' and TRANSFER_FROM_DEPT = '"+userDepartment+"' and TRANSFER_TO = '"+ctsUser +"' and COALESCE(privacy,0) <= '"+userPrivacy+"' and transfer_followup = 1)")
			    .append(" or ( TRANSFER_STATUS = 'Created' and TRANSFER_FROM_DEPT = '"+userDepartment+"' and TRANSFER_FROM = '"+ctsUser +"' and COALESCE(privacy,0) <= '"+userPrivacy+"' and transfer_followup = 1)")
			    .append(" or ( TRANSFER_FROM = 'admin' and TRANSFER_FROM_DEPT = '"+userDepartment+"' and (TRANSFER_TO not in('"+ctsUser +"') or TRANSFER_TO is null) and COALESCE(privacy,0) <= '"+userPrivacy+"' and transfer_followup = 1)")
			    .append(" or ( TRANSFER_STATUS = 'Inbox' and (TRANSFER_TO = '"+ctsUser +"' or TRANSFER_TO_DEPT in ("+ userDepartments +")) and COALESCE(privacy,0) <= '"+userPrivacy+"' and transfer_followup = 1) ")
			    .append(" or ( TRANSFER_STATUS = 'Closed' and TRANSFER_TO = '"+ctsUser +"' and COALESCE(privacy,0) <= '"+userPrivacy+"' and transfer_followup = 1)) order by ord asc");
			}
			else
			{
				strB.append("select * from (")
			    .append("select * from (select 0 ord,'NoDates' groupName, r.* from cts_folder_transfer r where DUEDATE is null)")
				.append(" union all")
				.append(" select 1 ord, 'today' groupName, r.* from cts_folder_transfer r	where DUEDATE <= sysdate ")
				.append(" union all")
				.append(" select 2 ord,'tomorrow' groupName, r.* from cts_folder_transfer r where DUEDATE between sysdate and (sysdate + 1) ")
				.append(" union all")
				.append(" select 3 ord,'thisWeek' groupName, r.* from cts_folder_transfer r where to_char(DUEDATE,'IW') = to_char(sysdate,'IW') and to_char(DUEDATE,'yyyy') = to_char(sysdate,'yyyy') and r.Folder_id not in (select Folder_id from cts_folder_transfer where (DUEDATE <= sysdate) or (DUEDATE between sysdate and (sysdate + 1)))")
				.append(" union all")
				.append(" select 4 ord,'nextWeek' groupName, r.* from cts_folder_transfer r where to_char(DUEDATE,'IW') = (to_char(sysdate,'IW') + 1) and to_char(DUEDATE,'yyyy') = to_char(sysdate,'yyyy')")
				.append(" union all")
				.append(" select 5 ord,'thisMonth' groupName, r.* from cts_folder_transfer r where to_char(DUEDATE,'mm') = to_char(sysdate,'mm') and to_char(DUEDATE,'yyyy') = to_char(sysdate,'yyyy')")
				.append(" and DUEDATE > ( select max(DUEDATE) from cts_folder_transfer r where to_char(DUEDATE,'IW') = (to_char(sysdate,'IW') + 1) and to_char(DUEDATE,'yyyy') = to_char(sysdate,'yyyy'))")
				.append(" union all")
				.append(" select 6 ord,'nextMonth' groupName, r.* from cts_folder_transfer r where to_char(DUEDATE,'mm') = to_char(sysdate,'mm') + 1 and to_char(DUEDATE,'yyyy') = to_char(sysdate,'yyyy')")
				.append(" union all")
				.append(" select 7 ord,'later' groupName, r.* from cts_folder_transfer r where to_char(DUEDATE,'mm') > to_char(sysdate,'mm') + 1 and to_char(DUEDATE,'yyyy') >= to_char(sysdate,'yyyy') order by ord asc")
			    .append(" ) where (( TRANSFER_STATUS = 'Received' and (TRANSFER_TO = '"+ctsUser +"' or TRANSFER_TO_DEPT in ("+ userDepartments +")) and nvl(privacy,0) <= '"+userPrivacy+"' and transfer_followup = 1)")
			    .append(" or ( TRANSFER_STATUS = 'Hold' and TRANSFER_FROM_DEPT = '"+userDepartment+"' and TRANSFER_TO = '"+ctsUser +"' and nvl(privacy,0) <= '"+userPrivacy+"' and transfer_followup = 1)")
			    .append(" or ( TRANSFER_STATUS = 'Created' and TRANSFER_FROM_DEPT = '"+userDepartment+"' and TRANSFER_FROM = '"+ctsUser +"' and nvl(privacy,0) <= '"+userPrivacy+"' and transfer_followup = 1)")
			    .append(" or ( TRANSFER_FROM = 'admin' and TRANSFER_FROM_DEPT = '"+userDepartment+"' and (TRANSFER_TO not in '"+ctsUser +"' or TRANSFER_TO is null) and nvl(privacy,0) <= '"+userPrivacy+"' and transfer_followup = 1)")
			    .append(" or ( TRANSFER_STATUS = 'Inbox' and (TRANSFER_TO = '"+ctsUser +"' or TRANSFER_TO_DEPT in ("+ userDepartments +")) and nvl(privacy,0) <= '"+userPrivacy+"' and transfer_followup = 1) ")
			    .append(" or ( TRANSFER_STATUS = 'Closed' and TRANSFER_TO = '"+ctsUser +"' and nvl(privacy,0) <= '"+userPrivacy+"' and transfer_followup = 1))");
			}
				
			String sql =  strB.toString();
			rs 		   = db.execQuery(sql);
			while(rs.next())
			{
				JSONArray array = new JSONArray(); 
				String transRef = "";
				String grpName = rs.getString("GROUPNAME");
				String transGrpName = clsStaticData.transKeyWord(grpName, CurrentESSession.getPreferedUserLanguage());
				String refNumb = rs.getString("REFERENCE_NUMBER");  
				String transSub = rs.getString("TRANSFER_SUBJECT");  
				if(transSub == null)
				{
					transRef = refNumb;
				}
				else
				{
					transRef = refNumb + "/" + transSub;
				}
				String dueDate = rs.getString("DUEDATE");
				String status = rs.getString("TRANSFER_STATUS");
				String foldId  = rs.getString("FOLDER_ID");
				String transId = rs.getString("TRANSFER_ID");
				array.put(transGrpName)
					 .put(transRef)
					 .put(dueDate)
					 .put(status)
					 .put(foldId)
					 .put(transId);
				arr.put(array);
			}
		} 
		catch (Exception e) 
		{
			e.printStackTrace();
		} 
		finally 
		{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return arr;
	}
	
	public String getFolderCode(String transferId) throws Exception
	{
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		ObjectList<FolderTransfer> foldTransfer = fct.list("SELECT "+  FolderTransfer.Table.FOLDERCODE+" FROM " + FolderTransfer.Table.TableName + " WHERE " + FolderTransfer.Table.TRASNFERCODE + " = " + transferId);
		FolderTransfer record = foldTransfer.get(0);
		return String.valueOf(record.getAttribute(FolderTransfer.Table.FOLDERCODE));
	}

	public ObjectList<FolderTransfer> getSearchCorrespondencesAdv(Map searchMap, String token) throws Exception
	{
		Iterator iterator = null;
		iterator 		  = 	searchMap.entrySet().iterator();
		String condQuery  = "";
		String sqlQuery = null;
		Map.Entry 	entryMap  ;
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		StringBuffer strBufRoles = new StringBuffer();
		try
		{
			while (iterator.hasNext())
			{
				entryMap = (Map.Entry) iterator.next();
				condQuery += " and " + entryMap.getKey() + " like '%" + entryMap.getValue()+"%'";
			}
			ObjectList<RoleOrg> departments = CurrentCTSPreferences.getUserReceiverDepartements(token);
			for (int i = 0; i < departments.size(); i++)
			{
				strBufRoles.append("'");
				strBufRoles.append(departments.get(i).getRoleName().toString());
				strBufRoles.append("'");
				if (i != departments.size() - 1)
				{
					strBufRoles.append(",");
				}
			}

			sqlQuery  = "select *";
			sqlQuery += " from " + FolderTransfer.Table.TableName;
			sqlQuery += " WHERE " + FolderTransfer.Table.TRANSFER_STATUS + " = 'Inbox' and (" + FolderTransfer.Table.TRANSFER_TO + " = '" + token + "' or "+ FolderTransfer.Table.TRANSFER_TO_DEPT + " in(" + strBufRoles.toString() + "))";
			sqlQuery += condQuery;
		} catch (Exception e)
		{
			e.printStackTrace();
		}
		return fct.list(sqlQuery);  
	} 
	
	//Filter the linked mails
	public List<FolderTransfer> getLinkedMails(String documentId,String filter,String token) throws Exception
	{
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		token = new UserAPI(Long.parseLong(token)).getUser().getUserCode();
		String sql = "SELECT * FROM  "+ FolderTransfer.Table.TableName 
				+ " WHERE " + FolderTransfer.Table.FOLDERCODE + " <> '" + documentId + "'"
				+ " and (LOWER(" + FolderTransfer.Table.LABEL + ")" + " LIKE LOWER( '%" + filter +"%')" 
				+ " OR LOWER(" + FolderTransfer.Table.REFERENCE_NUMBER + ")" + " LIKE LOWER( '%" + filter +"%'))"
				+ " and "+FolderTransfer.Table.TRANSFER_STATUS+" like 'Inbox'"
				+ " and (("+FolderTransfer.Table.TRANSFER_TO+" = '"+token+"' "
				+ " and COALESCE(privacy,'0') <= '"+CurrentCTSPreferences.getMaxUserPrivacy(token)+"') "
				+ " or ("+CurrentCTSPreferences.getUserDefaultDepartmentPrivacy(token,null)+")) ";
		List<FolderTransfer> link = fct.list(sql);
		return link;
		
	}
    public JSONArray getCorrespondancesForReportByCategory(String category) throws Exception
	{		
		
		
		if(category.equals("0"))
		category="";

			CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
			

			CTSCService service  = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
			StringBuffer strB	   = new StringBuffer();
			String dbname 		   = service.getDBName();
		
			String ctsUser=CurrentCTSPreferences.getCtsUser();
		
		String userDepartments = 	CurrentCTSPreferences.getUserDepartments();
			String userDepartment  =CurrentCTSPreferences.getUserDepartement();
			String userPrivacy     = CurrentESSession.getAttributeString(CurrentCTSPreferences.P_USERPRIVACYLEVEL, "");
		
			DBUtil db 	 		   = new DBUtil(service.getDBName());
			ResultSet rs 		   = null;
			JSONArray jar=null;
			JSONObject JSon=new JSONObject();
			
			
			
			String sql=" select sum(cnt) cnt, Type from"
					+" ("
					+" select count(1) cnt, type from CTS_FOLDER_TRANSFER where TRANSFER_STATUS = 'Inbox'"
					+" and ( TRANSFER_TO = '"+CurrentCTSPreferences.getCtsUser()+"'  and COALESCE(privacy,'0') <= '"+CurrentCTSPreferences.getMaxUserPrivacy(CurrentCTSPreferences.getCtsUser())+"') "
					+ "or  ("+CurrentCTSPreferences.getUserDepartmentPrivacy(CurrentCTSPreferences.getCtsUser(),null)+")"
					+" and TYPE like '%"+category+"%'"
					+" group by type"
					+" union all"
					+" select count(1) cnt, type"
					+" from CTS_FOLDER_TRANSFER where"
					//+" where TRANSFER_STATUS = 'Created'"
					+" TRANSFER_FROM = '"+ctsUser+"'"
					+ " and "+FolderTransfer.Table.TRANSFER_FROM_DEPT+" in ("+userDepartments+")"
					+ " and ("+FolderTransfer.Table.TRANSFER_TO+" not in ('"+ctsUser+"')"
					+ " or "+FolderTransfer.Table.TRANSFER_TO+" is null) "
					+" group by type"
					+" union all"
					+" select count(1) cnt, type"
					+" from CTS_FOLDER_TRANSFER"
					+" where TRANSFER_STATUS = 'Created'"
					+" and TRANSFER_FROM = '"+ctsUser+"'"
					+" and TRANSFER_FROM_DEPT = '"+userDepartment+"'" 
					+" and TYPE like '%"+category+"%'"
					+" group by type" 
					+")"
					+" group by type ";


			
			rs 		   = db.execQuery(sql);
			jar=new JSONArray();
			while(rs.next())
			{
				JSONObject job = new JSONObject(); 
				job.put("label", rs.getString("TYPE"));
				job.put("value", rs.getString("CNT"));

	
				jar.put(job);
			}
			db.close();			
			return jar;}
	
	public JSONArray getCorrespondancesForReportByStatus(String category) throws Exception
	{		
		
		
		if(category.equals("0"))
		category="";

			CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
			

			CTSCService service  = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
			StringBuffer strB	   = new StringBuffer();
			String dbname 		   = service.getDBName();
		
			String ctsUser=CurrentCTSPreferences.getCtsUser();
		
		String userDepartments = 	CurrentCTSPreferences.getUserDepartments();
			String userDepartment  =CurrentCTSPreferences.getUserDepartement();
			String userPrivacy     = CurrentESSession.getAttributeString(CurrentCTSPreferences.P_USERPRIVACYLEVEL, "");
		
			DBUtil db 	 		   = new DBUtil(service.getDBName());
			ResultSet rs 		   = null;
			JSONArray jar=null;
			JSONObject JSon=new JSONObject();
			
			
			String sql2="select count(1) cnt, transfer_status"
					+" from CTS_FOLDER_TRANSFER"
					+" where TRANSFER_STATUS = 'Inbox' "
					+" and ( TRANSFER_TO = '"+ctsUser+"' or  TRANSFER_TO_DEPT in ("+userDepartments+")  )"
					+" and TYPE like '%"+category+"%'"
					+" group by transfer_status"
					+" union"
					+" select sum(count(1)) cnt, 'Sent' transfer_status "
					+" from CTS_FOLDER_TRANSFER"
					+" where TRANSFER_FROM = '"+ctsUser+"' "
					+" and TRANSFER_FROM_DEPT = '"+userDepartment+"' "
					+" and (TRANSFER_TO not in '"+ctsUser+"' "
					+" or TRANSFER_TO is null)"
					+" and TYPE like '%"+category+"%'"
					+" group by transfer_status"
					+" union"
					+" select count(1) cnt, transfer_status "
					+" from CTS_FOLDER_TRANSFER"
					+" where TRANSFER_STATUS = 'Created' and TRANSFER_FROM = '"+ctsUser+"'"
					+" and TRANSFER_FROM_DEPT = '"+userDepartment+"'"
					+" and TYPE like '%"+category+"%'"
					+" group by transfer_status";

			rs 		   = db.execQuery(sql2);
		
			jar=new JSONArray();
			while(rs.next())
			{
				JSONObject job = new JSONObject(); 
				job.put("label", rs.getString("TRANSFER_STATUS"));
				job.put("value", rs.getString("CNT"));

	
				jar.put(job);
			}
		//	JSon.put("pieByStat", jar);
 db.close();
       return jar;
		
		
	}
	
	public ObjectList<FolderTransfer> getSearchCorrespondencesAdvIpad(String filter, String token) throws Exception
	{
//		Iterator iterator = null;
//		iterator 		  = 	searchMap.entrySet().iterator();
		String sqlQuery = null;
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
		StringBuffer strBufRoles = new StringBuffer();
		try
		{
//			while (iterator.hasNext())
//			{
//				entryMap = (Map.Entry) iterator.next();
//				condQuery += " and " + entryMap.getKey() + " like '%" + entryMap.getValue()+"%'";
//			}
			ObjectList<RoleOrg> departments = CurrentCTSPreferences.getUserReceiverDepartements(token);
			for (int i = 0; i < departments.size(); i++)
			{
				strBufRoles.append("'");
				strBufRoles.append(departments.get(i).getRoleName().toString());
				strBufRoles.append("'");
				if (i != departments.size() - 1)
				{
					strBufRoles.append(",");
				}
			}

			sqlQuery  = "select *";
			sqlQuery += " from " + FolderTransfer.Table.TableName;
			sqlQuery += " WHERE " + FolderTransfer.Table.TRANSFER_STATUS + " = 'Inbox' and (" + FolderTransfer.Table.TRANSFER_TO + " = '" + token + "' or "+ FolderTransfer.Table.TRANSFER_TO_DEPT + " in(" + strBufRoles.toString() + "))";
			sqlQuery += "and "+filter;
		} catch (Exception e)
		{
			e.printStackTrace();
		}
		return fct.list(sqlQuery);  
	} 
}

